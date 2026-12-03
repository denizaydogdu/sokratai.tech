package tr.velzon.aiogretmen.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import tr.velzon.aiogretmen.config.HataBildirAyarlari;
import tr.velzon.aiogretmen.types.BildirimGonderilemediException;
import tr.velzon.aiogretmen.types.BulunamadiException;
import tr.velzon.aiogretmen.types.HataBolumu;
import tr.velzon.aiogretmen.types.HizSiniriAsildiException;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

/**
 * "Hata bildir" (ADR-0023): ziyaretçinin kısa hata bildirimini düz metin e-postayla site sahibine iletir.
 *
 * <p><b>Açık mı:</b> {@code spring.mail.host}, {@code spring.mail.username} ve {@code spring.mail.password} üçü de
 * doluysa ve Boot bir {@link JavaMailSender} kurduysa. Değilse {@link #etkin()} {@code false}, {@link #bildir} 404
 * ({@link BulunamadiException}) fırlatır ve ön yüz bağlantıyı göstermez. Gönderici {@link ObjectProvider} ile alınır:
 * SMTP ayarı olmadan açılış etkilenmez.
 *
 * <p><b>Gizlilik:</b> e-postaya yalnız bölüm, sayfa, UTC zaman ve ziyaretçinin metni girer. Ziyaretçi kimliği, IP,
 * çerez, tarayıcı bilgisi GİRMEZ (bu sınıf onlara hiç erişmez). Metin loglanmaz; gönderim hatasında yalnız istisna.
 *
 * <p><b>Başlık enjeksiyonu:</b> konu yalnız {@link HataBolumu} izin listesindeki sabit addan kurulur; alıcı ve gönderen
 * ayardan gelir. Sayfa yalnız gövdeye girer ve içindeki satır sonu/kontrol karakterleri atılır.
 *
 * <p><b>Sınırlar:</b> IP başına saatlik kova {@code web/HizSiniriInterceptor}'da; burada tüm site için 24 saatlik
 * üst sınır ({@link HataBildirAyarlari#gunlukUstSinir()}, ortak posta kotasını korur). Bal küpü ({@code web} alanı)
 * doluysa istek başarılı gibi döner ama e-posta gönderilmez ve günlük sınırdan düşülmez.
 */
@Service
@Profile("site")
public class HataBildirimService {

    private static final Logger log = LoggerFactory.getLogger(HataBildirimService.class);

    public static final int METIN_EN_AZ = 10;
    public static final int METIN_EN_COK = 2000;
    public static final int SAYFA_EN_COK = 300;

    static final String GUNLUK_ANAHTAR = "hata-bildir|gunluk";
    static final Duration GUNLUK_PENCERE = Duration.ofDays(1);
    public static final String GUNLUK_SINIR_MESAJI =
            "Bugün çok sayıda hata bildirimi geldi. Lütfen yarın yeniden dene.";

    private final ObjectProvider<JavaMailSender> gondericiSaglayici;
    private final HataBildirAyarlari ayarlar;
    private final HizSiniri hizSiniri;
    private final Clock saat;
    private final boolean ayarlarTam;

    @Autowired
    public HataBildirimService(ObjectProvider<JavaMailSender> gondericiSaglayici, Environment ortam,
                               HataBildirAyarlari ayarlar) {
        this(gondericiSaglayici, ortam, ayarlar, Clock.systemUTC());
    }

    HataBildirimService(ObjectProvider<JavaMailSender> gondericiSaglayici, Environment ortam,
                        HataBildirAyarlari ayarlar, Clock saat) {
        this.gondericiSaglayici = gondericiSaglayici;
        this.ayarlar = ayarlar;
        // Günlük sayaç ÖZEL örnek: paylaşılan HizSiniri bean'ine 1 günlük pencere girerse onun süpürme ufku 24 saate
        // çıkar ve tüm IP/ziyaretçi anahtarları bellekte 24 kat uzun kalır (inceleme bulgusu).
        this.hizSiniri = new HizSiniri(saat);
        this.saat = saat;
        this.ayarlarTam = dolu(ortam, "spring.mail.host") && dolu(ortam, "spring.mail.username")
                && dolu(ortam, "spring.mail.password");
    }

    private static boolean dolu(Environment ortam, String ad) {
        String deger = ortam.getProperty(ad);
        return deger != null && !deger.isBlank();
    }

    /** SMTP ayarları tam ve gönderici kurulu mu (ön yüz bayrağı {@code hataBildir}). */
    public boolean etkin() {
        return ayarlarTam && gondericiSaglayici.getIfAvailable() != null;
    }

    /**
     * Bildirimi doğrular ve gönderir.
     *
     * @param bolumKodu izin listesindeki kod ({@link HataBolumu}); başka her değer 400
     * @param sayfa     uygulamadaki konum, {@code /} ile başlar, en çok {@value #SAYFA_EN_COK} karakter
     * @param metin     kırpıldıktan sonra {@value #METIN_EN_AZ}..{@value #METIN_EN_COK} karakter
     * @param web       bal küpü: dolu ise sessizce düşer (başarılı gibi döner, e-posta yok)
     * @throws BulunamadiException           özellik kapalı (404)
     * @throws IllegalArgumentException      girdi geçersiz (400)
     * @throws HizSiniriAsildiException      tüm sitenin günlük üst sınırı doldu (429)
     * @throws BildirimGonderilemediException SMTP hatası (503)
     */
    public void bildir(String bolumKodu, String sayfa, String metin, String web) {
        JavaMailSender gonderici = ayarlarTam ? gondericiSaglayici.getIfAvailable() : null;
        if (gonderici == null) {
            throw new BulunamadiException("Hata bildirimi bu sitede kapalı.");
        }
        HataBolumu bolum = HataBolumu.kodla(bolumKodu)
                .orElseThrow(() -> new IllegalArgumentException("Bölüm seçimi geçersiz."));
        String temizSayfa = sayfaDogrula(sayfa);
        String temizMetin = metinDogrula(metin);
        if (web != null && !web.isEmpty()) {
            log.info("Hata bildirimi bal küpüne takıldı, gönderilmedi (bölüm {})", bolum.kod());
            return;
        }
        Duration bekle = hizSiniri.bekleme(GUNLUK_ANAHTAR, ayarlar.gunlukUstSinir(), GUNLUK_PENCERE);
        if (!bekle.isZero() || !hizSiniri.izinVer(GUNLUK_ANAHTAR, ayarlar.gunlukUstSinir(), GUNLUK_PENCERE)) {
            Duration kalan = hizSiniri.bekleme(GUNLUK_ANAHTAR, ayarlar.gunlukUstSinir(), GUNLUK_PENCERE);
            log.warn("Hata bildirimi günlük üst sınırı ({}) doldu", ayarlar.gunlukUstSinir());
            throw new HizSiniriAsildiException((kalan.toMillis() + 999) / 1000, GUNLUK_SINIR_MESAJI);
        }
        SimpleMailMessage eposta = new SimpleMailMessage();
        eposta.setFrom(ayarlar.gonderen());
        eposta.setTo(ayarlar.alici());
        eposta.setSubject(konu(bolum));
        eposta.setText(govde(bolum, temizSayfa, temizMetin, saat.instant()));
        try {
            gonderici.send(eposta);
        } catch (MailException e) {
            // Ziyaretçinin metni loglanmaz; yalnız bölüm ve istisna (SMTP yanıtı, sınıf).
            log.error("Hata bildirimi e-postası gönderilemedi (bölüm {})", bolum.kod(), e);
            throw new BildirimGonderilemediException();
        }
    }

    /** Sabit konu: yalnız izin listesindeki ad → istemci metni başlığa giremez. */
    static String konu(HataBolumu bolum) {
        return "[SokratAI] Hata bildirimi: " + bolum.ad();
    }

    static String govde(HataBolumu bolum, String sayfa, String metin, Instant zaman) {
        return "Bölüm: " + bolum.ad() + " (" + bolum.kod() + ")\n"
                + "Sayfa: " + sayfa + "\n"
                + "Zaman (UTC): " + zaman.truncatedTo(ChronoUnit.SECONDS) + "\n"
                + "\n"
                + "Bildirim:\n"
                + metin + "\n";
    }

    /** Satır sonu ve diğer kontrol karakterleri boşluğa çevrilir, kırpılır; {@code /} ile başlamalı. */
    static String sayfaDogrula(String sayfa) {
        if (sayfa == null) {
            throw new IllegalArgumentException("Sayfa bilgisi eksik.");
        }
        if (sayfa.length() > SAYFA_EN_COK) {
            throw new IllegalArgumentException("Sayfa bilgisi çok uzun (en çok " + SAYFA_EN_COK + " karakter).");
        }
        String temiz = sayfa.replaceAll("\\p{Cntrl}+", " ").strip();
        if (!temiz.startsWith("/")) {
            throw new IllegalArgumentException("Sayfa bilgisi geçersiz.");
        }
        return temiz;
    }

    static String metinDogrula(String metin) {
        String temiz = metin == null ? "" : metin.strip();
        if (temiz.length() < METIN_EN_AZ) {
            throw new IllegalArgumentException("Biraz daha ayrıntı yazar mısın? (en az " + METIN_EN_AZ + " karakter)");
        }
        if (temiz.length() > METIN_EN_COK) {
            throw new IllegalArgumentException("Bildirim çok uzun (en çok " + METIN_EN_COK + " karakter).");
        }
        return temiz;
    }
}
