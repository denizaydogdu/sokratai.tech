package tr.velzon.aiogretmen.web;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import tr.velzon.aiogretmen.config.SiteGuvenlikYapilandirma;
import tr.velzon.aiogretmen.config.ZiyaretciCerezi;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Borç #19 (ADR-0018 eki 2026-12-03): canlı mod ({@code guvenli-cerez=true}, varsayılan) GERÇEK Tomcat'te.
 * MockMvc {@code Cookie} başlığını ayrıştırmaz; burada Tomcat'in çerez ayrıştırıcısı {@code __Host-} önekli adları
 * okur: ilk yanıtın iki çereziyle yapılan yazma isteği geçer ve kimlik korunur. Çerezler http'de de {@code Secure}
 * (tarayıcı http'de geri göndermez; istemci burada elle gönderir).
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.datasource.url=jdbc:h2:mem:sitehostcerez;DB_CLOSE_DELAY=-1",
        "spring.ai.openai.api-key=",
        "app.hafiza-dir=target/test-hafiza-sitehostcerez",
        "app.rapor-dir=target/test-raporlar-sitehostcerez"
})
@ActiveProfiles("site")
class SiteHostCerezTest {

    @LocalServerPort
    int port;

    private final HttpClient istemci = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NEVER).build();

    private static String setCookie(HttpResponse<?> yanit, String ad) {
        return yanit.headers().allValues("Set-Cookie").stream().filter(c -> c.startsWith(ad + "="))
                .findFirst().orElseThrow(() -> new AssertionError(ad + " yok: " + yanit.headers()));
    }

    private static String deger(String setCookie) {
        return setCookie.substring(setCookie.indexOf('=') + 1).split(";")[0];
    }

    @Test
    void hostOnekliCerezlerleYazmaGecerKimlikKorunur() throws Exception {
        HttpResponse<String> sayfa = istemci.send(
                HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/")).build(),
                HttpResponse.BodyHandlers.ofString());
        assertThat(sayfa.statusCode()).isEqualTo(200);
        String ziyaretci = setCookie(sayfa, ZiyaretciCerezi.AD_GUVENLI);
        String csrf = setCookie(sayfa, SiteGuvenlikYapilandirma.CSRF_CEREZ_GUVENLI);
        for (String c : new String[]{ziyaretci, csrf}) {
            assertThat(c).contains("Secure").contains("Path=/").containsIgnoringCase("SameSite=Lax")
                    .doesNotContainIgnoringCase("Domain");
        }
        assertThat(sayfa.headers().allValues("Set-Cookie"))
                .noneMatch(c -> c.startsWith("aio_ziyaretci=") || c.startsWith("XSRF-TOKEN="));

        String kimlik = deger(ziyaretci);
        String token = deger(csrf);
        HttpResponse<String> yazma = istemci.send(HttpRequest.newBuilder(
                        URI.create("http://127.0.0.1:" + port + "/api/gorev/durum"))
                .header("Cookie", ZiyaretciCerezi.AD_GUVENLI + "=" + kimlik + "; "
                        + SiteGuvenlikYapilandirma.CSRF_CEREZ_GUVENLI + "=" + token)
                .header("X-XSRF-TOKEN", token)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(
                        "{\"hafta\":1,\"gun\":1,\"gorevIndex\":0,\"tamamlandi\":true}"))
                .build(), HttpResponse.BodyHandlers.ofString());

        assertThat(yazma.statusCode()).as(yazma.body()).isEqualTo(200);
        assertThat(deger(setCookie(yazma, ZiyaretciCerezi.AD_GUVENLI))).isEqualTo(kimlik);
    }
    /** Dağıtım günü yolu, gerçek filtre zinciri ve Tomcat ayrıştırıcısıyla: yalnız eski çerezle gelen ziyaretçinin
     *  kimliği yeni ada taşınır, eski çerez silinir, sonraki yazma aynı kimlikle geçer (GOC_BITISI öncesi). */
    @Test
    void eskiCerezleGelenZiyaretciGercekZincirdeTasinir() throws Exception {
        String eski = ZiyaretciCerezi.yeniKimlik();
        HttpResponse<String> sayfa = istemci.send(HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/"))
                .header("Cookie", ZiyaretciCerezi.AD_YEREL + "=" + eski).build(), HttpResponse.BodyHandlers.ofString());
        assertThat(sayfa.statusCode()).isEqualTo(200);
        assertThat(deger(setCookie(sayfa, ZiyaretciCerezi.AD_GUVENLI))).isEqualTo(eski);
        assertThat(setCookie(sayfa, ZiyaretciCerezi.AD_YEREL)).startsWith(ZiyaretciCerezi.AD_YEREL + "=;")
                .contains("Max-Age=0").contains("Path=/");

        String token = deger(setCookie(sayfa, SiteGuvenlikYapilandirma.CSRF_CEREZ_GUVENLI));
        HttpResponse<String> yazma = istemci.send(HttpRequest.newBuilder(
                        URI.create("http://127.0.0.1:" + port + "/api/gorev/durum"))
                .header("Cookie", ZiyaretciCerezi.AD_GUVENLI + "=" + eski + "; " + ZiyaretciCerezi.AD_YEREL + "=" + eski
                        + "; " + SiteGuvenlikYapilandirma.CSRF_CEREZ_GUVENLI + "=" + token)
                .header("X-XSRF-TOKEN", token)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(
                        "{\"hafta\":1,\"gun\":1,\"gorevIndex\":0,\"tamamlandi\":true}"))
                .build(), HttpResponse.BodyHandlers.ofString());
        assertThat(yazma.statusCode()).as(yazma.body()).isEqualTo(200);
        assertThat(deger(setCookie(yazma, ZiyaretciCerezi.AD_GUVENLI))).isEqualTo(eski);
    }
}
