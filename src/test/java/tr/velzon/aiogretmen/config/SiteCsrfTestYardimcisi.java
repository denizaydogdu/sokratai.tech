package tr.velzon.aiogretmen.config;

import jakarta.servlet.http.Cookie;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.util.Arrays;

/**
 * Site testlerinin ORTAK CSRF yardımcısı (borç #20): CSRF davranışı değişirse yalnız burası güncellenir.
 *
 * <p>Sitenin gerçek CSRF yolu: çerezdeki token başlıkta aynen geri gelir (düz işleyici,
 * {@code CookieCsrfTokenRepository}, {@link SiteGuvenlikYapilandirma}). spring-security-test'in {@code csrf()}
 * yardımcısı KULLANILMAZ: paylaşılan {@code CsrfFilter}'ın deposunu kalıcı olarak oturum tabanlı
 * {@code HttpSessionCsrfTokenRepository}'ye çevirir; bağlam önbellekte yaşadığı için aynı bağlamdaki sonraki
 * testlerde (sıraya bağlı) oturum açılır, CSRF çerezi yazılmaz (Faz 11).
 *
 * <p>Çerez adı moda bağlı: {@code app.site.guvenli-cerez=true} (varsayılan, MockMvc testlerinin çoğu) →
 * {@value SiteGuvenlikYapilandirma#CSRF_CEREZ_GUVENLI}; {@code false} (yerel http denemesi) → {@value #CSRF_CEREZ_YEREL}.
 */
public final class SiteCsrfTestYardimcisi {

    /** Yerel http denemesindeki (guvenli-cerez=false) CSRF çerezi adı: Spring'in varsayılanı. */
    public static final String CSRF_CEREZ_YEREL = "XSRF-TOKEN";

    /** CSRF başlığı (iki modda da aynı). */
    public static final String CSRF_BASLIK = "X-XSRF-TOKEN";

    /** Testlerde kullanılan sabit token (çerez ve başlıkta aynı değer). */
    public static final String TOKEN = "test-xsrf-token-0123456789";

    private SiteCsrfTestYardimcisi() {
    }

    /** @return bu moddaki CSRF çerezi adı. */
    public static String csrfCerezAdi(boolean guvenliCerez) {
        return guvenliCerez ? SiteGuvenlikYapilandirma.CSRF_CEREZ_GUVENLI : CSRF_CEREZ_YEREL;
    }

    /** Varsayılan mod ({@code guvenli-cerez=true}) için çift gönderim: {@code __Host-XSRF-TOKEN} çerezi + başlık. */
    public static RequestPostProcessor xsrf() {
        return xsrf(true);
    }

    /** Verilen mod için çift gönderim: CSRF çerezi + aynı değerli {@value #CSRF_BASLIK} başlığı. */
    public static RequestPostProcessor xsrf(boolean guvenliCerez) {
        String ad = csrfCerezAdi(guvenliCerez);
        return r -> {
            Cookie[] eski = r.getCookies() == null ? new Cookie[0] : r.getCookies();
            Cookie[] yeni = Arrays.copyOf(eski, eski.length + 1);
            yeni[eski.length] = new Cookie(ad, TOKEN);
            r.setCookies(yeni);
            r.addHeader(CSRF_BASLIK, TOKEN);
            return r;
        };
    }
}
