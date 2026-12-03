package tr.velzon.aiogretmen.config;

import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Borç #19 (ADR-0018 eki 2026-12-03): ziyaretçi çerezinin {@code __Host-} önekine geçişi. Filtre doğrudan, sabit
 * saatle ({@link Clock}) koşar: canlı modda ({@code guvenliCerez=true}) ad {@value ZiyaretciCerezi#AD_GUVENLI},
 * yerel http denemesinde {@value ZiyaretciCerezi#AD_YEREL}; geçiş penceresinde eski çerezin kimliği benimsenir ve
 * eski çerez silinir, {@link ZiyaretciCerezi#GOC_BITISI} sonrasında eski çerez yok sayılır.
 */
class ZiyaretciCereziGecisTest {

    private static final String ESKI = "EEEEEEEEEEEEEEEEEEEEEa";
    private static final String ESKI_2 = "EEEEEEEEEEEEEEEEEEEEEb";
    private static final String HOST = "HHHHHHHHHHHHHHHHHHHHHa";
    private static final String GERI_YUKLENEN = "GGGGGGGGGGGGGGGGGGGGGa";

    private static final Clock GECIS_ICINDE = Clock.fixed(Instant.parse("2026-12-03T10:00:00Z"), ZoneOffset.UTC);
    private static final Clock BITISTE = Clock.fixed(ZiyaretciCerezi.GOC_BITISI, ZoneOffset.UTC);

    /** Filtreyi bir kez çalıştırır (http istek: {@code isSecure()=false}). */
    private static MockHttpServletResponse calistir(boolean guvenliCerez, Clock saat, MockHttpServletRequest istek)
            throws Exception {
        MockHttpServletResponse yanit = new MockHttpServletResponse();
        new ZiyaretciCerezi(guvenliCerez, saat).doFilter(istek, yanit, new MockFilterChain());
        return yanit;
    }

    private static MockHttpServletRequest istek(Cookie... cerezler) {
        MockHttpServletRequest istek = new MockHttpServletRequest("GET", "/api/program");
        if (cerezler.length > 0) {
            istek.setCookies(cerezler);
        }
        return istek;
    }

    private static List<String> setCookie(MockHttpServletResponse yanit, String ad) {
        return yanit.getHeaders("Set-Cookie").stream().filter(c -> c.startsWith(ad + "=")).toList();
    }

    private static String deger(String setCookie) {
        return setCookie.substring(setCookie.indexOf('=') + 1).split(";")[0];
    }

    private static Object kimlik(MockHttpServletRequest istek) {
        return istek.getAttribute(ZiyaretciCerezi.ISTEK_OZNITELIGI);
    }

    @Test
    void adAyaraBagli() {
        assertThat(ZiyaretciCerezi.ad(true)).isEqualTo("__Host-aio_ziyaretci");
        assertThat(ZiyaretciCerezi.ad(false)).isEqualTo("aio_ziyaretci");
    }

    /** __Host- öneki tarayıcıda Secure + Path=/ + Domain yok şart koşar; http istekte de Secure koşulsuz. */
    @Test
    void guvenliModdaHostOnekliSecurePathKokDomainYok() throws Exception {
        MockHttpServletRequest istek = istek();
        MockHttpServletResponse yanit = calistir(true, GECIS_ICINDE, istek);

        List<String> cerezler = setCookie(yanit, ZiyaretciCerezi.AD_GUVENLI);
        assertThat(cerezler).hasSize(1);
        assertThat(cerezler.get(0)).contains("; Secure").contains("; Path=/").contains("HttpOnly")
                .contains("SameSite=Lax").doesNotContainIgnoringCase("Domain");
        assertThat(deger(cerezler.get(0))).isEqualTo(kimlik(istek));
        assertThat(setCookie(yanit, ZiyaretciCerezi.AD_YEREL)).as("eski çerez yoksa silme başlığı da yok").isEmpty();
    }

    @Test
    void yerelModdaEskiAdSecureIstegeGore() throws Exception {
        MockHttpServletRequest istek = istek(new Cookie(ZiyaretciCerezi.AD_YEREL, ESKI));
        MockHttpServletResponse yanit = calistir(false, GECIS_ICINDE, istek);

        assertThat(kimlik(istek)).isEqualTo(ESKI);
        assertThat(setCookie(yanit, ZiyaretciCerezi.AD_GUVENLI)).isEmpty();
        List<String> cerezler = setCookie(yanit, ZiyaretciCerezi.AD_YEREL);
        assertThat(cerezler).hasSize(1);
        assertThat(cerezler.get(0)).startsWith("aio_ziyaretci=" + ESKI + ";").doesNotContain("Secure")
                .doesNotContain("Max-Age=0");
    }

    /** Geçiş: tek değerli geçerli eski kimlik benimsenir (ilerleme ona bağlı), yeni çerez yazılır, eskisi silinir. */
    @Test
    void gecisteEskiKimlikBenimsenirEskiCerezSilinir() throws Exception {
        MockHttpServletRequest istek = istek(new Cookie(ZiyaretciCerezi.AD_YEREL, ESKI));
        MockHttpServletResponse yanit = calistir(true, GECIS_ICINDE, istek);

        assertThat(kimlik(istek)).isEqualTo(ESKI);
        assertThat(setCookie(yanit, ZiyaretciCerezi.AD_GUVENLI)).singleElement()
                .satisfies(c -> assertThat(c).startsWith("__Host-aio_ziyaretci=" + ESKI + ";").contains("Secure"));
        eskiCerezSilindi(yanit);
    }

    @Test
    void hostCereziEskiCerezeUstunGelirEskisiYineSilinir() throws Exception {
        MockHttpServletRequest istek = istek(new Cookie(ZiyaretciCerezi.AD_YEREL, ESKI),
                new Cookie(ZiyaretciCerezi.AD_GUVENLI, HOST));
        MockHttpServletResponse yanit = calistir(true, GECIS_ICINDE, istek);

        assertThat(kimlik(istek)).isEqualTo(HOST);
        assertThat(setCookie(yanit, ZiyaretciCerezi.AD_GUVENLI)).singleElement()
                .satisfies(c -> assertThat(deger(c)).isEqualTo(HOST));
        eskiCerezSilindi(yanit);
    }

    /** Geçersiz __Host- değeri eski çerezin benimsenmesini engellemez (biçim denetimi her ikisinde de). */
    @Test
    void gecersizHostCereziVarkenEskiKimlikBenimsenir() throws Exception {
        MockHttpServletRequest istek = istek(new Cookie(ZiyaretciCerezi.AD_GUVENLI, "../../x"),
                new Cookie(ZiyaretciCerezi.AD_YEREL, ESKI));
        calistir(true, GECIS_ICINDE, istek);

        assertThat(kimlik(istek)).isEqualTo(ESKI);
    }

    /** Aynı adla farklı değerli birden çok eski çerez: hiçbirine güvenilmez (kimlik sabitleme kuralı), yeni kimlik. */
    @Test
    void ikiFarkliEskiDegerdeYeniKimlik() throws Exception {
        MockHttpServletRequest istek = istek(new Cookie(ZiyaretciCerezi.AD_YEREL, ESKI),
                new Cookie(ZiyaretciCerezi.AD_YEREL, ESKI_2));
        MockHttpServletResponse yanit = calistir(true, GECIS_ICINDE, istek);

        assertThat(kimlik(istek)).isNotIn(ESKI, ESKI_2);
        assertThat(ZiyaretciCerezi.gecerliMi((String) kimlik(istek))).isTrue();
        assertThat(setCookie(yanit, ZiyaretciCerezi.AD_GUVENLI)).singleElement()
                .satisfies(c -> assertThat(deger(c)).isEqualTo(kimlik(istek)));
        eskiCerezSilindi(yanit);
    }

    @Test
    void ayniDegerliTekrarliEskiCerezBenimsenir() throws Exception {
        MockHttpServletRequest istek = istek(new Cookie(ZiyaretciCerezi.AD_YEREL, ESKI),
                new Cookie(ZiyaretciCerezi.AD_YEREL, ESKI));
        calistir(true, GECIS_ICINDE, istek);

        assertThat(kimlik(istek)).isEqualTo(ESKI);
    }

    /** Bitiş anında ve sonrasında eski çerez yok sayılır: kimlik benimsenmez, silme başlığı da gönderilmez. */
    @Test
    void bitistenSonraEskiCerezYokSayilir() throws Exception {
        MockHttpServletRequest istek = istek(new Cookie(ZiyaretciCerezi.AD_YEREL, ESKI));
        MockHttpServletResponse yanit = calistir(true, BITISTE, istek);

        assertThat(kimlik(istek)).isNotEqualTo(ESKI);
        assertThat(ZiyaretciCerezi.gecerliMi((String) kimlik(istek))).isTrue();
        assertThat(setCookie(yanit, ZiyaretciCerezi.AD_YEREL)).isEmpty();
    }

    /** İlerleme kodu geri yükleme geçişle aynı yanıtta: tek __Host- çerezi (geri yüklenen), eski çerezin silinmesi kalır. */
    @Test
    void geriYuklemeGecisteTekZiyaretciCereziBirakir() throws Exception {
        MockHttpServletRequest istek = istek(new Cookie(ZiyaretciCerezi.AD_YEREL, ESKI));
        MockHttpServletResponse yanit = calistir(true, GECIS_ICINDE, istek);

        ZiyaretciCerezi.degistir(istek, yanit, GERI_YUKLENEN, true);

        assertThat(setCookie(yanit, ZiyaretciCerezi.AD_GUVENLI)).singleElement()
                .satisfies(c -> assertThat(deger(c)).isEqualTo(GERI_YUKLENEN));
        eskiCerezSilindi(yanit);
    }

    /** Yerel modda değiştirme eski adlı başlığı hedefler; tek {@code aio_ziyaretci} kalır. */
    @Test
    void yerelModdaGeriYuklemeEskiAdliBasligiDegistirir() throws Exception {
        MockHttpServletRequest istek = istek(new Cookie(ZiyaretciCerezi.AD_YEREL, ESKI));
        MockHttpServletResponse yanit = calistir(false, GECIS_ICINDE, istek);
        yanit.addHeader("Set-Cookie", "XSRF-TOKEN=abc; Path=/");

        ZiyaretciCerezi.degistir(istek, yanit, GERI_YUKLENEN, false);

        assertThat(setCookie(yanit, ZiyaretciCerezi.AD_YEREL)).singleElement()
                .satisfies(c -> assertThat(deger(c)).isEqualTo(GERI_YUKLENEN));
        assertThat(setCookie(yanit, "XSRF-TOKEN")).hasSize(1);
    }

    private static void eskiCerezSilindi(MockHttpServletResponse yanit) {
        assertThat(setCookie(yanit, ZiyaretciCerezi.AD_YEREL)).singleElement()
                .satisfies(c -> assertThat(c).startsWith("aio_ziyaretci=;").contains("Max-Age=0").contains("Path=/")
                        .contains("Secure").contains("HttpOnly").contains("SameSite=Lax"));
    }

    /**
     * HATIRLATICI (sensör): sistem tarihi geçiş bitişini aşınca KIRMIZI olur. Geçiş kodunun ömrü bitti demektir;
     * yapılacaklar test mesajında.
     */
    @Test
    void gecisSuresiDolmadi() {
        assertThat(Instant.now())
                .as("Ziyaretçi çerezi geçiş süresi doldu (%s). ZiyaretciCerezi içindeki eski 'aio_ziyaretci' "
                        + "çerezini benimseme ve silme kodunu (GOC_BITISI, gocAcik, eskiCereziSilMetni) kaldır; bu "
                        + "hatırlatıcı testi ve ZiyaretciCereziGecisTest içindeki geçiş testlerini sil; ADR-0018 "
                        + "ekine geçişin kapandığını yaz.", ZiyaretciCerezi.GOC_BITISI)
                .isBefore(ZiyaretciCerezi.GOC_BITISI);
    }
}
