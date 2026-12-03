package tr.velzon.aiogretmen.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.util.List;
import java.util.regex.Pattern;

/**
 * {@code site} profili ayarları (Faz 10, ADR-0017) — {@code app.site.*}. Girişsiz site: kimlik/e-posta ayarı yok.
 *
 * @param izinliOriginler nginx arkasındaki genel adres(ler) (ör. {@code https://egitim.ornek.com});
 *                        {@code web/CsrfKoruma} yerel origin'e EK olarak bunları kabul eder. Boş = yalnız yerel.
 * @param guvenliCerez    ziyaretçi + CSRF çerezlerinde {@code Secure}; yalnız yerel http denemesinde {@code false}.
 * @param hiz             hız sınırları ({@code app.site.hiz.*}; ortamda {@code APP_SITE_HIZ_*}) — pencereler sabit.
 * @param gaOlcumKimligi  Google Analytics 4 ölçüm kimliği ({@code APP_SITE_GA_OLCUM_KIMLIGI}, Faz 12, ADR-0019);
 *                        biçim {@code ^G-[A-Z0-9]{4,20}$}, boş/geçersiz = analitik TAMAMEN kapalı (geçersizde WARN).
 *                        Yalnız {@code site} profilinde ön yüze verilir ({@code web/OzellikController}).
 * @param temelUrl        sitenin genel kök adresi ({@code APP_SITE_TEMEL_URL}, ör. {@code https://egitim.ornek.com});
 *                        canonical, {@code og:url}, {@code robots.txt} Sitemap satırı ve {@code sitemap.xml} için.
 *                        Sondaki {@code /} atılır; boş/geçersiz = bu etiketler/uçlar yok (alan adı koda gömülmez).
 *                        Yalnız {@code https://}; {@code http://} yalnız yerel http denemesinde ({@code guvenliCerez=false}).
 */
@ConfigurationProperties(prefix = "app.site")
public record SiteAyarlari(@DefaultValue List<String> izinliOriginler,
                           @DefaultValue("true") boolean guvenliCerez,
                           @DefaultValue Hiz hiz,
                           String gaOlcumKimligi,
                           String temelUrl) {

    private static final Logger log = LoggerFactory.getLogger(SiteAyarlari.class);

    /** GA4 web akışı ölçüm kimliği (eski UA-/AW- kimlikleri ve keyfi metin dışarıda kalır). */
    private static final Pattern GA_KIMLIGI = Pattern.compile("^G-[A-Z0-9]{4,20}$");

    /**
     * Kaba biçim: şema + ASCII ana makine (+ isteğe bağlı port, sondaki {@code /}); yol/sorgu/tırnak yok →
     * HTML/XML-güvenli. Ana makine etiketleri ve port aralığı ayrıca {@link #temelUrlGecerli} ile denetlenir.
     */
    private static final Pattern TEMEL_URL = Pattern.compile("^(https?)://([A-Za-z0-9.-]+)(?::([0-9]{1,5}))?/?$");

    /** DNS etiketi: 1-63 karakter, harf/rakam/tire, tireyle başlamaz/bitmez. */
    private static final Pattern ETIKET = Pattern.compile("^[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?$");

    public SiteAyarlari {
        gaOlcumKimligi = gaKimligiNormallestir(gaOlcumKimligi);
        temelUrl = temelUrlNormallestir(temelUrl, !guvenliCerez);
    }

    /** @return kırpılmış geçerli kimlik; boş ya da biçim dışıysa {@code ""} (biçim dışında WARN — değer loglanmaz). */
    public static String gaKimligiNormallestir(String ham) {
        String deger = ham == null ? "" : ham.strip();
        if (deger.isEmpty()) {
            return "";
        }
        if (!GA_KIMLIGI.matcher(deger).matches()) {
            log.warn("APP_SITE_GA_OLCUM_KIMLIGI geçersiz (beklenen biçim G-XXXXXXXX) — analitik KAPALI");
            return "";
        }
        return deger;
    }

    /**
     * @param httpIzinli yalnız yerel http denemesinde ({@code guvenliCerez=false}) {@code true}; canlıda https şart
     * @return sondaki {@code /} atılmış kök adres; boş ya da biçim dışıysa {@code ""} (biçim dışında WARN).
     */
    public static String temelUrlNormallestir(String ham, boolean httpIzinli) {
        String deger = ham == null ? "" : ham.strip();
        if (deger.isEmpty()) {
            return "";
        }
        if (!temelUrlGecerli(deger, httpIzinli)) {
            log.warn("APP_SITE_TEMEL_URL geçersiz (beklenen biçim https://alan-adi, yol yok) — canonical/sitemap KAPALI");
            return "";
        }
        return deger.endsWith("/") ? deger.substring(0, deger.length() - 1) : deger;
    }

    /**
     * Şema https (yerel denemede http de), ana makine boş etiketsiz geçerli DNS etiketlerinden (en çok 253 karakter;
     * {@code https://...}, {@code a..b}, sondaki nokta yok), port yoksa ya da 1-65535; kullanıcı bilgisi, yol, sorgu,
     * parça yok. {@link java.net.URI} çözümlemesiyle de çapraz denetlenir.
     */
    private static boolean temelUrlGecerli(String deger, boolean httpIzinli) {
        java.util.regex.Matcher m = TEMEL_URL.matcher(deger);
        if (!m.matches() || (!httpIzinli && !"https".equals(m.group(1)))) {
            return false;
        }
        String host = m.group(2);
        if (host.length() > 253) {
            return false;
        }
        for (String etiket : host.split("\\.", -1)) {
            if (!ETIKET.matcher(etiket).matches()) {
                return false;
            }
        }
        int port = -1;
        if (m.group(3) != null) {
            port = Integer.parseInt(m.group(3));
            if (port < 1 || port > 65535) {
                return false;
            }
        }
        try {
            java.net.URI uri = new java.net.URI(deger);
            return host.equalsIgnoreCase(uri.getHost()) && uri.getPort() == port && uri.getRawUserInfo() == null
                    && uri.getRawQuery() == null && uri.getRawFragment() == null
                    && (uri.getRawPath() == null || uri.getRawPath().isEmpty() || "/".equals(uri.getRawPath()));
        } catch (java.net.URISyntaxException e) {
            return false;
        }
    }

    /**
     * Ayarlanabilir hız sınırları (son inceleme #4) — tek NAT arkasındaki sınıf/ofis için yükseltilebilir.
     * Varsayılanların TEK kaynağı buradaki {@code @DefaultValue}'lardır: {@code application-site.yml}
     * placeholder'ları ({@code ${APP_SITE_HIZ_…:}}) ortam değişkeni yoksa boş verir, boş değer buraya düşer
     * ({@code Integer}: boş → null → varsayılan; {@code int} boşu bağlayamazdı).
     *
     * @param yazmaDakika        yazan istek ({@code POST/PUT/DELETE /api/**}) / dakika / IP
     * @param sohbetDakika       sohbet mesajı / dakika / ziyaretçi
     * @param geriYukleSaat      ilerleme kodu geri yükleme / saat / IP
     * @param yeniZiyaretciSaat  yeni ziyaretçi satırı / saat / IP
     * @param degerlendirmeDakika yaz görevi AI değerlendirmesi / dakika / ziyaretçi (Faz 19, ADR-0022)
     * @param cevapDakika        yaz görevi cevap kaydı / dakika / ziyaretçi (Faz 19, ADR-0022)
     * @param hataBildirSaat     hata bildirimi / saat / IP (ADR-0023; tüm sitenin günlük üst sınırı ayrıca
     *                           {@link HataBildirAyarlari#gunlukUstSinir()})
     */
    public record Hiz(@DefaultValue("60") Integer yazmaDakika,
                      @DefaultValue("20") Integer sohbetDakika,
                      @DefaultValue("10") Integer geriYukleSaat,
                      @DefaultValue("20") Integer yeniZiyaretciSaat,
                      @DefaultValue("5") Integer degerlendirmeDakika,
                      @DefaultValue("30") Integer cevapDakika,
                      @DefaultValue("5") Integer hataBildirSaat) {

        public Hiz {
            for (Integer deger : new Integer[]{yazmaDakika, sohbetDakika, geriYukleSaat, yeniZiyaretciSaat,
                    degerlendirmeDakika, cevapDakika, hataBildirSaat}) {
                if (deger == null || deger < 1) {
                    throw new IllegalArgumentException("app.site.hiz.* sınırları en az 1 olmalı");
                }
            }
        }
    }
}
