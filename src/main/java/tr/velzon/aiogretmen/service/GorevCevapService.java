package tr.velzon.aiogretmen.service;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import tr.velzon.aiogretmen.repo.ContentRepo;
import tr.velzon.aiogretmen.repo.GonderimRepo;
import tr.velzon.aiogretmen.types.BulunamadiException;
import tr.velzon.aiogretmen.types.Degerlendirme;
import tr.velzon.aiogretmen.types.Gonderim;

import java.time.Instant;
import java.util.Optional;

/**
 * "Yaz" görevinin cevabı (Faz 19, ADR-0022): sunucuda, kullanıcı kimliğine bağlı, görev başına TEK satır
 * ({@code gonderim}, {@code gorev_index} dolu). AI çağırmaz (token-SIZ); değerlendirme {@link GorevDegerlendirmeService}'te.
 *
 * <p>Kimlik her zaman çağıranın verdiği {@code kullaniciId}'dir; web katmanı onu yalnız {@code KullaniciBaglami}'ndan
 * (sitede çerez) alır, istek gövdesinden asla. Sıfırla ve 180 gün temizliği {@code gonderim} satırlarını kullanıcı
 * kimliğiyle zaten siler ({@link SifirlamaService}, {@code ZiyaretciRepo.KULLANICI_TABLOLARI}).
 *
 * <p>Kaydet + tamamla tek işlem DEĞİL: {@link IlerlemeService#gorevDurumuAyarla} eşzamanlı ilk yazmada benzersiz
 * indeks çakışmasını yeniden deneyerek çözer; PostgreSQL çakışan işlemi geri aldığından bu yeniden deneme bir dış
 * işlemin içinde çalışamaz. Cevap kaydedilip işaretleme düşerse kullanıcı hata görür ve yeniden dener (ikisi de
 * eşgüçlü: aynı görevin satırı güncellenir, işaret hedef duruma ayarlanır).
 */
@Service
public class GorevCevapService {

    /** {@code gonderim.tur}: görev çıktısı (şemadaki OZET | GOREV_CIKTISI | SORU_CEVABI). */
    public static final String TUR = "GOREV_CIKTISI";

    private static final Logger log = LoggerFactory.getLogger(GorevCevapService.class);

    /** Eşzamanlı kayıtta yeniden okuma sınırı; her tur en az bir yarışan kaydın geçtiği anlamına gelir. */
    private static final int AZAMI_DENEME = 5;

    private final GonderimRepo gonderimRepo;
    private final ContentRepo contentRepo;
    private final IlerlemeService ilerlemeService;
    private final ObjectMapper mapper = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    public GorevCevapService(GonderimRepo gonderimRepo, ContentRepo contentRepo, IlerlemeService ilerlemeService) {
        this.gonderimRepo = gonderimRepo;
        this.contentRepo = contentRepo;
        this.ilerlemeService = ilerlemeService;
    }

    /** Kayıtlı cevap ve (varsa) değerlendirmesi. */
    public record KayitliCevap(String icerik, Degerlendirme degerlendirme, java.time.Instant tarih) {
    }

    /**
     * Müfredattaki görev metni; görev yoksa {@link BulunamadiException} (404). Değerlendirme görev metnini İSTEMCİDEN
     * değil buradan alır.
     */
    public String gorevMetni(int hafta, int gun, int gorevIndex) {
        return contentRepo.hafta(hafta)
                .flatMap(h -> h.gunler().stream().filter(g -> g.gun() == gun).findFirst())
                .filter(g -> gorevIndex >= 0 && gorevIndex < g.gorevler().size())
                .map(g -> g.gorevler().get(gorevIndex))
                .orElseThrow(() -> new BulunamadiException(
                        "Görev bulunamadı: hafta " + hafta + ", gün " + gun + ", görev " + gorevIndex));
    }

    /**
     * Cevabı yazar ve yazılan SÜRÜMÜ döner (Faz 19, ADR-0022). Satır yoksa sürüm 1 ile eklenir; varsa aynı satır
     * atomik karşılaştır-ve-artır ile güncellenir (eski değerlendirme düşer, sürüm +1). Eşzamanlı bir kayıt araya
     * girdiyse yeniden okunur ve tekrar denenir. Görev müfredatta yoksa 404, hiçbir satır yazılmaz.
     */
    public Gonderim kaydet(String kullaniciId, int hafta, int gun, int gorevIndex, String icerik) {
        gorevMetni(hafta, gun, gorevIndex);
        for (int deneme = 0; deneme < AZAMI_DENEME; deneme++) {
            Optional<Gonderim> mevcut = enSon(kullaniciId, hafta, gun, gorevIndex);
            Optional<Gonderim> yazilan = mevcut.isEmpty()
                    ? ilkKaydiEkle(kullaniciId, hafta, gun, gorevIndex, icerik)
                    : metniKosulluYaz(mevcut.get(), icerik);
            if (yazilan.isPresent()) {
                return yazilan.get();
            }
        }
        throw new IllegalStateException("Görev cevabı eşzamanlı kayıtlar yüzünden yazılamadı; yeniden dene");
    }

    /**
     * Görevin İLK cevabını sürüm 1 ile ekler. Boş: eşzamanlı başka bir ilk kayıt satırı az önce ekledi (benzersiz
     * {@code ux_gonderim_kullanici_gorev} dizini çakıştı); çağıran yeniden okuyup koşullu güncellemeye geçer.
     * Bu sınıf işlem AÇMAZ: ekleme deponun kendi kısa işleminde koşar, çünkü PostgreSQL çakışmadan sonra içinde
     * bulunduğu işlemi geri alır ({@link IlerlemeService}'teki ders). Paket dışına açık değil (yarış testi).
     */
    Optional<Gonderim> ilkKaydiEkle(String kullaniciId, int hafta, int gun, int gorevIndex, String icerik) {
        try {
            return Optional.of(gonderimRepo.save(
                    Gonderim.gorevCevabi(kullaniciId, hafta, gun, gorevIndex, TUR, icerik)));
        } catch (RuntimeException e) {
            if (!tekilCakisma(e)) {
                throw e;
            }
            return Optional.empty();
        }
    }

    /**
     * Benzersiz dizin çakışması mı? Spring Data JDBC {@code save()} onu {@code DbActionExecutionException}'a sarar;
     * neden zincirinde {@code DuplicateKeyException} (bir {@code DataIntegrityViolationException}) aranır.
     */
    private static boolean tekilCakisma(Throwable e) {
        for (Throwable t = e; t != null; t = t.getCause()) {
            if (t instanceof org.springframework.dao.DuplicateKeyException) {
                return true;
            }
        }
        return false;
    }

    /**
     * Okunmuş satırın metnini, satır hâlâ o sürümdeyse yazar. Boş: satır bu arada ilerledi (ya da başka kullanıcının);
     * çağıran yeniden okur. Paket dışına açık değil: iç içe geçen kayıtları sınayan test bu adımı ayrı çağırır.
     */
    Optional<Gonderim> metniKosulluYaz(Gonderim okunan, String icerik) {
        long okunanSurum = okunan.surum() == null ? 0L : okunan.surum();
        Instant simdi = Instant.now();
        int satir = gonderimRepo.metniKosulluYaz(okunan.id(), okunan.kullaniciId(), okunanSurum, icerik, simdi);
        if (satir == 0) {
            return Optional.empty();
        }
        return Optional.of(new Gonderim(okunan.id(), okunan.kullaniciId(), okunan.hafta(), okunan.gun(), okunan.tur(),
                icerik, null, null, simdi, okunan.gorevIndex(), okunanSurum + 1));
    }

    /** "Kaydet ve işaretle": cevabı yazar, sonra görevi tamamlanmış yapar (idempotent). */
    public boolean kaydetVeTamamla(String kullaniciId, int hafta, int gun, int gorevIndex, String icerik) {
        kaydet(kullaniciId, hafta, gun, gorevIndex, icerik);
        return ilerlemeService.gorevDurumuAyarla(kullaniciId, hafta, gun, gorevIndex, true);
    }

    /**
     * Değerlendirmeyi cevabın satırına yazar; ama yalnız değerlendirilen metin hâlâ kayıtlıysa. AI çağrısı sürerken
     * ziyaretçi (aynı ya da başka sekmede) yeni metin kaydettiyse satır EZİLMEZ, değerlendirme saklanmaz (yalnız o
     * istekte döner).
     *
     * @return değerlendirme saklandıysa {@code true}
     */
    public boolean degerlendirmeYaz(Gonderim kayit, Degerlendirme d) {
        if (kayit.surum() == null) {
            return false;
        }
        int satir = gonderimRepo.degerlendirmeyiKosulluYaz(kayit.id(), kayit.kullaniciId(), kayit.surum(), json(d),
                d.puan());
        if (satir == 0) {
            log.info("Görev cevabı değerlendirme sürerken değişti; değerlendirme saklanmadı (hafta {}, gün {}, görev {})",
                    kayit.hafta(), kayit.gun(), kayit.gorevIndex());
        }
        return satir > 0;
    }

    public Optional<KayitliCevap> oku(String kullaniciId, int hafta, int gun, int gorevIndex) {
        return enSon(kullaniciId, hafta, gun, gorevIndex)
                .map(g -> new KayitliCevap(g.icerik(), degerlendirme(g.degerlendirmeJson()), g.tarih()));
    }

    private Optional<Gonderim> enSon(String kullaniciId, int hafta, int gun, int gorevIndex) {
        return gonderimRepo.findFirstByKullaniciIdAndHaftaAndGunAndGorevIndexOrderByTarihDescIdDesc(
                kullaniciId, hafta, gun, gorevIndex);
    }

    private Degerlendirme degerlendirme(String json) {
        if (json == null || json.isBlank()) {
            return null;
        }
        try {
            return mapper.readValue(json, Degerlendirme.class);
        } catch (Exception e) {
            log.warn("Kayıtlı değerlendirme okunamadı, gösterilmiyor: {}", e.getClass().getSimpleName());
            return null;
        }
    }

    private String json(Degerlendirme d) {
        try {
            return mapper.writeValueAsString(d);
        } catch (Exception e) {
            return "{}";
        }
    }
}
