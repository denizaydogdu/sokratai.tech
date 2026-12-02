package tr.velzon.aiogretmen.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import tr.velzon.aiogretmen.config.ZiyaretciCerezi;
import tr.velzon.aiogretmen.config.ZiyaretciKullaniciBaglami;
import tr.velzon.aiogretmen.repo.KullanimRepo;
import tr.velzon.aiogretmen.repo.ZiyaretciRepo;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

/**
 * Terk edilmiş ziyaretçi verisinin temizliği (Faz 10, ADR-0017): {@value #SAKLAMA_GUN} gündür gelmeyen
 * ziyaretçinin tüm verisi (ilerleme, gönderim, quiz, sohbet, mülakat, ai_kullanim, hafıza/rapor dizinleri) silinir.
 * Ardından yetim taraması: ziyaretçi satırı olmayan {@code "z-"} kimliklerin satırları ve dizinleri (Faz 17.3).
 *
 * <p>ShedLock YOK: tek JVM çalışır ve iş idempotenttir — ziyaretçi başına tüm adımlar TEK işlemde olduğundan
 * ortada çöken bir tur (ya da silinemeyen kişisel dizin) her şeyi geri alır, sonraki gece aynı ziyaretçi yeniden
 * denenir.
 */
@Service
@Profile("site")
public class ZiyaretciTemizlikService {

    static final long SAKLAMA_GUN = 180;
    /** Bir partide okunan en çok ziyaretçi (tech-debt #17: liste sınırsız büyümesin). */
    static final int PARTI = 500;
    private static final Logger log = LoggerFactory.getLogger(ZiyaretciTemizlikService.class);

    private final ZiyaretciRepo ziyaretciRepo;
    private final SifirlamaService sifirlamaService;
    private final KullanimRepo kullanimRepo;
    private final TransactionTemplate islem;
    private final Clock saat;
    private final int parti;

    @Autowired
    public ZiyaretciTemizlikService(ZiyaretciRepo ziyaretciRepo, SifirlamaService sifirlamaService,
                                    KullanimRepo kullanimRepo, PlatformTransactionManager islemYoneticisi) {
        this(ziyaretciRepo, sifirlamaService, kullanimRepo, islemYoneticisi, Clock.systemUTC(), PARTI);
    }

    ZiyaretciTemizlikService(ZiyaretciRepo ziyaretciRepo, SifirlamaService sifirlamaService,
                             KullanimRepo kullanimRepo, PlatformTransactionManager islemYoneticisi,
                             Clock saat, int parti) {
        this.ziyaretciRepo = ziyaretciRepo;
        this.sifirlamaService = sifirlamaService;
        this.kullanimRepo = kullanimRepo;
        // Spring Data JDBC depoları sınıf düzeyinde readOnly=true: deleteBy… yalnız dıştaki OKUMA-YAZMA işleme
        // katılarak çalışır (PostgreSQL salt-okunur işlemde DELETE'i reddeder). Üç adım TEK işlemde.
        this.islem = new TransactionTemplate(islemYoneticisi);
        this.saat = saat;
        this.parti = parti;
    }

    /**
     * Bir turun sonucu: {@code atlanan} = listeleme ile silme arasında geri dönen ziyaretçi (hata DEĞİL, verisi
     * korundu); {@code basarisiz} = silinemeyen, sonraki gece yeniden denenecek ziyaretçi.
     */
    record TemizlikSonucu(int silinen, int atlanan, int basarisiz, int yetim) {
        /** Yetim taramasının sonucunu ekler ({@code basarisiz} toplanır). */
        TemizlikSonucu ile(int yetimSilinen, int yetimBasarisiz) {
            return new TemizlikSonucu(silinen, atlanan, basarisiz + yetimBasarisiz, yetim + yetimSilinen);
        }
    }

    private enum SilmeSonucu { SILINDI, GERI_DONDU, BASARISIZ }

    /** Yaş denetimi tutmadı: işlemi geri aldırmak için fırlatılır, başarısızlık sayılmaz. */
    private static final class GeriDondu extends RuntimeException {
        GeriDondu() {
            super(null, null, false, false);
        }
    }

    /** Her gece 03:30 (sunucu saati). Hata zamanlayıcı iş parçacığını öldürmez; sonraki gece yeniden denenir. */
    @Scheduled(cron = "0 30 3 * * *")
    public void zamanlanmisTemizlik() {
        try {
            TemizlikSonucu s = temizleAyrintili();
            log.info("Ziyaretçi temizliği tamam: {} ziyaretçi silindi, {} geri döndüğü için atlandı, {} başarısız, "
                    + "{} yetim kimlik temizlendi", s.silinen(), s.atlanan(), s.basarisiz(), s.yetim());
        } catch (RuntimeException e) {
            log.error("Ziyaretçi temizliği başarısız: {}", e.toString());
        }
    }

    /** @return verisi tamamen silinen ziyaretçi sayısı — bkz. {@link #temizleAyrintili()}. */
    public int temizle() {
        return temizleAyrintili().silinen();
    }

    /**
     * Eski ziyaretçileri en eskiden başlayarak {@code parti}'lik partiler hâlinde siler (tech-debt #17). Sayfalama
     * imleçlidir (keyset: önceki partinin son {@code (son_gorulme, id)}'sinden sonrası): silinemeyen ya da arada
     * geri dönen kimlik sayfayı kaydırmaz, o turda yeniden denenmez, arkasındaki eskileri de atlatmaz. İmleç her
     * partide kesin ilerlediği için döngü sonludur. Parti {@code parti}'den kısaysa (boş dahil) tur biter.
     */
    TemizlikSonucu temizleAyrintili() {
        Instant esik = saat.instant().minus(Duration.ofDays(SAKLAMA_GUN));
        int silinen = 0;
        int atlanan = 0;
        int basarisiz = 0;
        Instant sonZaman = null;
        String sonId = null;
        while (true) {
            List<ZiyaretciRepo.EskiZiyaretci> sayfa = ziyaretciRepo.eskiler(esik, parti, sonZaman, sonId);
            for (ZiyaretciRepo.EskiZiyaretci z : sayfa) {
                switch (sil(z.id(), esik)) {
                    case SILINDI -> silinen++;
                    case GERI_DONDU -> atlanan++;
                    case BASARISIZ -> basarisiz++;
                }
            }
            if (sayfa.size() < parti) {
                break;
            }
            ZiyaretciRepo.EskiZiyaretci son = sayfa.get(sayfa.size() - 1);
            sonZaman = son.sonGorulme();
            sonId = son.id();
        }
        if (basarisiz > 0) {
            log.warn("Ziyaretçi temizliği: {} silindi, {} başarısız (sonraki turda yeniden denenecek)", silinen,
                    basarisiz);
        }
        return yetimleriTemizle(new TemizlikSonucu(silinen, atlanan, basarisiz, 0));
    }

    /**
     * Yetim taraması (Faz 17.3 incelemesi): Sıfırla ziyaretçi satırını da siler; o commit'ten SONRA biten yavaş bir
     * istek (sohbet, hafıza güncellemesi) satırı olmayan kimliğe yazabilir ve 180 gün turu onu hiç görmez (satırdan
     * yola çıkar). Burada {@link ZiyaretciRepo#yetimKimlikler} ile bu kimlikler imleçli partilerle bulunur ve her
     * biri TEK işlemde silinir: satırlar + hafıza/rapor dizini ({@link SifirlamaService}; dizin silinemezse işlem
     * geri alınır, sonraki gece yeniden denenir). İşlem bir bekçi INSERT'iyle başlar
     * ({@link ZiyaretciRepo#yetimBekcisiEkle}): arada geri dönen (satır açan) ziyaretçide çakışır ve hiçbir şey
     * silinmez; eklenirse satır commit'e kadar kilitlidir, eşzamanlı yazma bekler. Yalnız ziyaretçi kimliği
     * biçimindekiler ({@code "z-"} + 22 karakter; sorguda önek + uzunluk, burada {@link ZiyaretciCerezi#gecerliMi}):
     * {@code yerel} ve eski girişli dönemin kimliklerine ({@code "z-ali@…"} dahil) dokunulmaz. Dizinler kimliğin SHA-256
     * özetiyle adlandığından (geri çevrilemez) dizin listesinden değil, yalnız satırı olan yetimlerden gidilir.
     */
    private TemizlikSonucu yetimleriTemizle(TemizlikSonucu onceki) {
        int silinen = 0;
        int basarisiz = 0;
        String sonId = "";
        while (true) {
            List<String> sayfa = ziyaretciRepo.yetimKimlikler(sonId, parti);
            for (String id : sayfa) {
                if (!ziyaretciKimligiMi(id)) {
                    continue; // "z-" ile başlayan ama ziyaretçi biçiminde olmayan (ör. e-posta) kimliğe dokunma
                }
                switch (yetimSil(id)) {
                    case SILINDI -> silinen++;
                    case GERI_DONDU -> { }
                    case BASARISIZ -> basarisiz++;
                }
            }
            if (sayfa.size() < parti) {
                break;
            }
            sonId = sayfa.get(sayfa.size() - 1);
        }
        if (basarisiz > 0) {
            log.warn("Yetim taraması: {} kimlik temizlendi, {} başarısız (sonraki turda yeniden denenecek)", silinen,
                    basarisiz);
        }
        return onceki.ile(silinen, basarisiz);
    }

    /** {@code "z-"} + geçerli çerez kimliği biçimi ({@link ZiyaretciCerezi#gecerliMi}). */
    static boolean ziyaretciKimligiMi(String kullaniciId) {
        return kullaniciId != null && kullaniciId.startsWith(ZiyaretciKullaniciBaglami.ONEK)
                && ZiyaretciCerezi.gecerliMi(kullaniciId.substring(ZiyaretciKullaniciBaglami.ONEK.length()));
    }

    private SilmeSonucu yetimSil(String kullaniciId) {
        try {
            islem.executeWithoutResult(durum -> {
                // Bekçi: okuma değil INSERT. Satır varsa (ziyaretçi geri geldi) çakışır → atla; yoksa satır bu işlemde
                // kilitli kalır, sifirla() içindeki kaldir() onu da siler (eşzamanlı dokun commit'i bekler).
                if (!ziyaretciRepo.yetimBekcisiEkle(kullaniciId, saat.instant())) {
                    throw new GeriDondu();
                }
                sifirlamaService.sifirla(kullaniciId);
                kullanimRepo.deleteByKullaniciId(kullaniciId);
            });
            return SilmeSonucu.SILINDI;
        } catch (GeriDondu e) {
            return SilmeSonucu.GERI_DONDU;
        } catch (RuntimeException e) {
            log.warn("Yetim kimlik silinemedi ({}…): {}", onEk(kullaniciId), e.toString());
            return SilmeSonucu.BASARISIZ;
        }
    }

    /**
     * Tek ziyaretçi, TEK okuma-yazma işlemi. Önce {@code ziyaretci} satırı YAŞ YENİDEN DENETLENEREK silinir
     * (son inceleme #2): {@code eskiler} ile bu an arasında geri dönen (son_gorulme tazelenen) ziyaretçide 0 satır
     * → işlem geri alınır, hiçbir veri ya da dosya silinmez; bu hata değildir (INFO, "atlanan"). Dosya silme
     * {@link SifirlamaService} içinde hata yutar (yerel "temiz başlangıç" için doğru); sitede ise kişisel
     * hafıza/rapor dizini hâlâ duruyorsa {@link SifirlamaService} istisna atar (Faz 17.3'ten beri denetim orada,
     * Sıfırla düğmesiyle ortak) → işlem geri alınır, {@code ziyaretci} satırı kalır ve sonraki gece yeniden
     * denenir (tech-debt #16).
     */
    private SilmeSonucu sil(String kullaniciId, Instant esik) {
        try {
            islem.executeWithoutResult(durum -> {
                if (ziyaretciRepo.sil(kullaniciId, esik) == 0) {
                    throw new GeriDondu();
                }
                sifirlamaService.sifirla(kullaniciId);
                kullanimRepo.deleteByKullaniciId(kullaniciId);
            });
            return SilmeSonucu.SILINDI;
        } catch (GeriDondu e) {
            log.info("Ziyaretçi geri döndü, atlandı ({}…)", onEk(kullaniciId));
            return SilmeSonucu.GERI_DONDU;
        } catch (RuntimeException e) {
            log.warn("Ziyaretçi silinemedi ({}…): {}", onEk(kullaniciId), e.toString());
            return SilmeSonucu.BASARISIZ;
        }
    }

    private static String onEk(String kullaniciId) {
        return kullaniciId.substring(0, Math.min(6, kullaniciId.length()));
    }
}
