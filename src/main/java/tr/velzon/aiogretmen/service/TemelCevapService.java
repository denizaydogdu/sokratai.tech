package tr.velzon.aiogretmen.service;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import tr.velzon.aiogretmen.repo.TemelCevapRepo;
import tr.velzon.aiogretmen.types.BulunamadiException;
import tr.velzon.aiogretmen.types.MulakatSoru;
import tr.velzon.aiogretmen.types.TemelCevapKaydi;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Yazılım Temelleri soru cevapları (Faz 25.7, ADR-0026 eki): sunucuda, kullanıcı kimliğine bağlı, (kullanıcı, soru)
 * başına TEK satır = son cevap. AI çağırmaz (token-SIZ).
 *
 * <p>Kimlik her zaman çağıranın verdiği {@code kullaniciId}'dir; web katmanı onu yalnız {@code KullaniciBaglami}'ndan
 * (sitede ziyaretçi çerezi) alır, istek gövdesinden asla. Doğru şık istemciden gelmez: soru {@link TemellerService}
 * dizininden okunur, {@code dogru} burada hesaplanır.
 *
 * <p>Yazma eşgüçlüdür ve işlem AÇMAZ ({@link GorevCevapService} ile aynı ders): önce UPDATE; satır yoksa INSERT; iki
 * eşzamanlı ilk kayıttan (çift tık) ikincisi benzersiz dizinde çakışır ve UPDATE'e döner. PostgreSQL çakışmadan sonra
 * içinde bulunduğu işlemi geri aldığından bu yeniden deneme bir dış işlemin içinde çalışamaz.
 */
@Service
public class TemelCevapService {

    /** Eşzamanlı ilk kayıtta yeniden deneme sınırı (her tur en az bir yarışan yazmanın geçtiği anlamına gelir). */
    private static final int AZAMI_DENEME = 3;

    private final TemellerService temellerService;
    private final TemelCevapRepo repo;

    public TemelCevapService(TemellerService temellerService, TemelCevapRepo repo) {
        this.temellerService = temellerService;
        this.repo = repo;
    }

    /** Kayıt sonucu: istemci ekranını sunucunun hesapladığı doğrulukla eşitleyebilsin. */
    public record Sonuc(boolean dogru, int dogruIndex) {
    }

    /**
     * Cevabı yazar (varsa öncekinin yerine).
     *
     * @throws BulunamadiException soru yoksa (web → 404); hiçbir şey yazılmaz
     * @throws IllegalArgumentException şık aralık dışıysa (web → 400); hiçbir şey yazılmaz
     */
    public Sonuc kaydet(String kullaniciId, String soruId, int secilenIndex) {
        MulakatSoru soru = gecerliSoru(soruId, secilenIndex);
        boolean dogru = secilenIndex == soru.dogruIndex();
        String imza = imza(soru);
        for (int deneme = 0; deneme < AZAMI_DENEME; deneme++) {
            Instant simdi = Instant.now();
            if (repo.guncelle(kullaniciId, soru.id(), secilenIndex, dogru, imza, simdi) > 0) {
                return new Sonuc(dogru, soru.dogruIndex());
            }
            try {
                repo.save(TemelCevapKaydi.yeni(kullaniciId, soru.id(), secilenIndex, dogru, imza, simdi));
                return new Sonuc(dogru, soru.dogruIndex());
            } catch (RuntimeException e) {
                if (!tekilCakisma(e)) {
                    throw e;
                }
                // eşzamanlı ilk kayıt satırı az önce ekledi: döngü başa döner, UPDATE bu kez satırı bulur
            }
        }
        throw new IllegalStateException("Cevap eşzamanlı kayıtlar yüzünden yazılamadı; yeniden dene");
    }

    /**
     * @return soru kimliği → seçilen şık (yalnız içerikte hâlâ var olan ve şık aralığı geçerli sorular; içerikten
     *         kaldırılmış bir sorunun satırı yanıtta görünmez, Sıfırla ya da 180 gün temizliği onu siler; şıkları ya da
     *         doğru şıkkı cevaptan sonra değişen sorunun kaydı da görünmez: soru cevapsız gelir, yeniden çözülür)
     */
    public Map<String, Integer> cevaplar(String kullaniciId) {
        Map<String, Integer> sonuc = new LinkedHashMap<>();
        for (TemelCevapKaydi k : repo.findByKullaniciId(kullaniciId)) {
            if (temellerService.soruVar(k.soruId())
                    && k.secilenIndex() >= 0 && k.secilenIndex() < temellerService.soru(k.soruId()).siklar().size()
                    && imza(temellerService.soru(k.soruId())).equals(k.soruImza())) {
                sonuc.put(k.soruId(), k.secilenIndex());
            }
        }
        return sonuc;
    }

    /**
     * Sorunun kayıtlı cevabını siler ("Bu soruyu yeniden çöz"). Eşgüçlü: satır yoksa da başarılıdır.
     *
     * @throws BulunamadiException soru yoksa (web → 404)
     */
    public void sil(String kullaniciId, String soruId) {
        repo.sil(kullaniciId, temellerService.soru(soruId).id());
    }

    /** Şık metinleri (sırasıyla) + doğru şık indeksinin SHA-256 özetinin ilk 16 hex karakteri. */
    static String imza(MulakatSoru soru) {
        try {
            MessageDigest ozet = MessageDigest.getInstance("SHA-256");
            soru.siklar().forEach(s -> {
                ozet.update(s.metin().getBytes(StandardCharsets.UTF_8));
                ozet.update((byte) 0);
            });
            ozet.update(Integer.toString(soru.dogruIndex()).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(ozet.digest()).substring(0, 16);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 yok", e); // her JDK'da zorunlu algoritma
        }
    }

    private MulakatSoru gecerliSoru(String soruId, int secilenIndex) {
        MulakatSoru soru = temellerService.soru(soruId);
        if (secilenIndex < 0 || secilenIndex >= soru.siklar().size()) {
            throw new IllegalArgumentException(
                    "Seçilen şık aralık dışı: " + secilenIndex + " (0.." + (soru.siklar().size() - 1) + ")");
        }
        return soru;
    }

    /**
     * Benzersiz dizin çakışması mı? Spring Data JDBC {@code save()} onu {@code DbActionExecutionException}'a sarar;
     * neden zincirinde {@link DuplicateKeyException} aranır.
     */
    private static boolean tekilCakisma(Throwable e) {
        for (Throwable t = e; t != null; t = t.getCause()) {
            if (t instanceof DuplicateKeyException) {
                return true;
            }
        }
        return false;
    }
}
