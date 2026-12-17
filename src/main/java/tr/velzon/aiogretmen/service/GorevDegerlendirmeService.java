package tr.velzon.aiogretmen.service;

import org.springframework.stereotype.Service;
import tr.velzon.aiogretmen.ai.OgretmenAiClient;
import tr.velzon.aiogretmen.config.KullaniciBaglami;
import tr.velzon.aiogretmen.config.LlmKullanan;
import tr.velzon.aiogretmen.types.AnahtarGerekliException;
import tr.velzon.aiogretmen.types.Degerlendirme;
import tr.velzon.aiogretmen.types.Gonderim;

/**
 * "Yaz" görevinin cevabını AI öğretmene değerlendirtir (Faz 19, ADR-0022). Sitede açılan iki sohbet dışı AI yolundan
 * biri (öteki {@link TemelAciklamaService}, Faz 25.7):
 * çağrı {@link OgretmenAiClient} üzerinden, yani sitede YALNIZ ziyaretçinin bu istekteki
 * {@code X-OpenRouter-Anahtar} başlığıyla (sunucu anahtarı sitede hiç okunmaz, ADR-0017 §3).
 *
 * <p>Sıra: görev müfredatta mı (404) → anahtar var mı (yoksa 400 {@code ANAHTAR_GEREKLI}, hiçbir şey yazılmaz) →
 * cevap kaydedilir (AI düşse de yazılan metin kaybolmaz) → değerlendirme ({@link DegerlendirmeService} rubriği,
 * {@code prompts/degerlendirme.st}) → değerlendirme aynı satıra yazılır → öğrenci hafızası (aynı anahtarla) → görev
 * tamamlanır (yerel moddaki kural: değerlendirme sonrası). AI hatasında görev açık kalır.
 */
@Service
@LlmKullanan
public class GorevDegerlendirmeService {

    static final String ANAHTAR_GEREKLI_MESAJI = "AI değerlendirmesi için kendi OpenRouter anahtarını eklemelisin. "
            + "Anahtarın yoksa cevabını \"Kaydet ve işaretle\" ile kaydedebilirsin.";

    private final OgretmenAiClient aiClient;
    private final DegerlendirmeService degerlendirmeService;
    private final GorevCevapService gorevCevapService;
    private final IlerlemeService ilerlemeService;
    private final KullaniciBaglami kullaniciBaglami;

    public GorevDegerlendirmeService(OgretmenAiClient aiClient, DegerlendirmeService degerlendirmeService,
                                     GorevCevapService gorevCevapService, IlerlemeService ilerlemeService,
                                     KullaniciBaglami kullaniciBaglami) {
        this.aiClient = aiClient;
        this.degerlendirmeService = degerlendirmeService;
        this.gorevCevapService = gorevCevapService;
        this.ilerlemeService = ilerlemeService;
        this.kullaniciBaglami = kullaniciBaglami;
    }

    public record Sonuc(Degerlendirme degerlendirme, boolean tamamlandi) {
    }

    public Sonuc degerlendir(int hafta, int gun, int gorevIndex, String icerik) {
        String kullaniciId = kullaniciBaglami.aktifKullanici();
        String gorevMetni = gorevCevapService.gorevMetni(hafta, gun, gorevIndex);
        if (!aiClient.aktif()) { // sitede: bu istekte geçerli ziyaretçi anahtarı yok (biçimsizse 400 ANAHTAR_BICIMI)
            throw new AnahtarGerekliException(ANAHTAR_GEREKLI_MESAJI);
        }
        Gonderim kayit = gorevCevapService.kaydet(kullaniciId, hafta, gun, gorevIndex, icerik);
        Degerlendirme d = degerlendirmeService.rubrikleDegerlendir(hafta, gun, GorevCevapService.TUR, icerik, gorevMetni);
        gorevCevapService.degerlendirmeYaz(kayit, d);
        degerlendirmeService.hafizayaIsle(hafta, GorevCevapService.TUR, icerik, d);
        boolean tamamlandi = ilerlemeService.gorevDurumuAyarla(kullaniciId, hafta, gun, gorevIndex, true);
        return new Sonuc(d, tamamlandi);
    }
}
