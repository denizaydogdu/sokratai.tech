package tr.velzon.aiogretmen.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import tr.velzon.aiogretmen.config.ZiyaretciCerezi;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static tr.velzon.aiogretmen.config.SiteCsrfTestYardimcisi.xsrf;

/**
 * "Hata bildir" açıkken (ADR-0023): SMTP ayarları verilmiş, gönderici {@code @MockitoBean} (gerçek ağ yok).
 * IP başına sınır bu sınıfta 3/saat; her test kendi IP'sini kullanır (sayaçlar bağlam boyunca yaşar).
 */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:sitehatabildir;DB_CLOSE_DELAY=-1",
        "spring.ai.openai.api-key=",
        "app.hafiza-dir=target/test-hafiza-sitehatabildir",
        "app.rapor-dir=target/test-raporlar-sitehatabildir",
        "spring.mail.host=smtp.ornek.test",
        "spring.mail.username=bildirim@ornek.test",
        "spring.mail.password=deneme",
        "APP_SITE_HIZ_HATA_BILDIR_SAAT=3" // ortam adı → application-site.yml → app.site.hiz.hata-bildir-saat
})
@ActiveProfiles("site")
@AutoConfigureMockMvc
class SiteHataBildirTest {

    static final String YOL = "/api/hata-bildir";
    static final String METIN = "Hafta 3 Gün 2'deki ikinci paragrafta komutun adı yanlış yazılmış.";
    private static final ObjectMapper JSON = new ObjectMapper();

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcTemplate jdbc;

    @MockitoBean
    JavaMailSender gonderici;

    @BeforeEach
    void sifirla() {
        clearInvocations(gonderici);
        doNothing().when(gonderici).send(any(SimpleMailMessage.class));
    }

    static String govde(String bolum, String sayfa, String metin, String web) throws Exception {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("bolum", bolum);
        m.put("sayfa", sayfa);
        m.put("metin", metin);
        if (web != null) {
            m.put("web", web);
        }
        return JSON.writeValueAsString(m);
    }

    static MockHttpServletRequestBuilder istek(String ip, String json) {
        return post(YOL).with(r -> {
            r.setRemoteAddr(ip);
            return r;
        }).contentType(MediaType.APPLICATION_JSON).content(json);
    }

    private MvcResult gonder(String ip, String json) throws Exception {
        return mvc.perform(istek(ip, json).with(xsrf())).andReturn();
    }

    private static String govdeMetni(MvcResult r) throws Exception {
        return r.getResponse().getContentAsString(StandardCharsets.UTF_8);
    }

    @Test
    void bayrakAcik() throws Exception {
        mvc.perform(get("/api/ozellikler")).andExpect(status().isOk())
                .andExpect(jsonPath("$.hataBildir").value(true));
    }

    @Test
    void basarili202VeEpostaGider() throws Exception {
        MvcResult r = gonder("10.23.0.1", govde("ders", "/?hafta=3&gun=2", METIN, ""));
        assertThat(r.getResponse().getStatus()).isEqualTo(202);
        assertThat(govdeMetni(r)).isEqualTo("{\"durum\":\"alindi\"}");
        ArgumentCaptor<SimpleMailMessage> yakala = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(gonderici).send(yakala.capture());
        assertThat(yakala.getValue().getSubject()).isEqualTo("[SokratAI] Hata bildirimi: Ders metni");
        assertThat(yakala.getValue().getTo()).containsExactly("info@velzon.tr");
        assertThat(yakala.getValue().getText()).contains("Sayfa: /?hafta=3&gun=2").endsWith(METIN + "\n");
    }

    /** Gizlilik: çerezli istek ziyaretçi satırı açmaz, e-postada çerez kimliği yok. */
    @Test
    void ziyaretciSatiriAcilmazVeKimlikEpostayaGirmez() throws Exception {
        String cerez = "HHHHHHHHHHHHHHHHHHHHHa";
        MvcResult r = mvc.perform(istek("10.23.0.2", govde("gorev", "/", METIN, null)).with(xsrf())
                .cookie(new Cookie(ZiyaretciCerezi.AD_GUVENLI, cerez))).andReturn();
        assertThat(r.getResponse().getStatus()).isEqualTo(202);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM ziyaretci WHERE id = ?", Integer.class, "z-" + cerez))
                .isZero();
        ArgumentCaptor<SimpleMailMessage> yakala = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(gonderici).send(yakala.capture());
        assertThat(yakala.getValue().getText()).doesNotContain(cerez).doesNotContain("10.23.0.2");
    }

    @Test
    void balKupuDoluysa202AmaEpostaYok() throws Exception {
        MvcResult r = gonder("10.23.0.3", govde("ders", "/", METIN, "https://spam.test"));
        assertThat(r.getResponse().getStatus()).isEqualTo(202);
        assertThat(govdeMetni(r)).isEqualTo("{\"durum\":\"alindi\"}");
        verify(gonderici, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void dogrulamaHatalari400HataSozlesmesiyle() throws Exception {
        String[][] durumlar = {
                {"baska", "/", METIN},
                {"ders", "sayfa", METIN},
                {"ders", "/" + "a".repeat(300), METIN},
                {"ders", "/", "  kısa  "},
                {"ders", "/", "x".repeat(2001)},
        };
        int i = 0;
        for (String[] d : durumlar) {
            // her istek ayrı IP: IP başına 3/saat kovası doğrulama testini kesmesin
            MvcResult r = gonder("10.23.1." + (++i), govde(d[0], d[1], d[2], ""));
            assertThat(r.getResponse().getStatus()).as("durum %s", (Object) d).isEqualTo(400);
            assertThat(govdeMetni(r)).contains("\"hata\":\"Geçersiz istek\"").contains("\"detay\":");
        }
        MvcResult kisa = gonder("10.23.1.9", govde("ders", "/", "kısa", ""));
        assertThat(govdeMetni(kisa)).contains("Biraz daha ayrıntı yazar mısın? (en az 10 karakter)");
        MvcResult bozuk = gonder("10.23.1.10", "{bozuk");
        assertThat(bozuk.getResponse().getStatus()).isEqualTo(400);
        verify(gonderici, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void csrfTokeniYoksa403() throws Exception {
        MvcResult r = mvc.perform(istek("10.23.0.4", govde("ders", "/", METIN, ""))).andReturn();
        assertThat(r.getResponse().getStatus()).isEqualTo(403);
        verify(gonderici, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void ipBasinaSaatlikSinir429() throws Exception {
        for (int i = 1; i <= 3; i++) {
            assertThat(gonder("10.23.0.5", govde("quiz", "/", METIN, "")).getResponse().getStatus())
                    .as("istek " + i).isEqualTo(202);
        }
        MvcResult r = gonder("10.23.0.5", govde("quiz", "/", METIN, ""));
        assertThat(r.getResponse().getStatus()).isEqualTo(429);
        assertThat(govdeMetni(r)).contains("Çok sık istek gönderdin");
        assertThat(Integer.parseInt(r.getResponse().getHeader("Retry-After"))).isBetween(1, 3600);
        verify(gonderici, times(3)).send(any(SimpleMailMessage.class));
        // başka IP etkilenmez
        assertThat(gonder("10.23.0.6", govde("quiz", "/", METIN, "")).getResponse().getStatus()).isEqualTo(202);
    }

    @Test
    void smtpHatasi503TurkceMesaj() throws Exception {
        doThrow(new MailSendException("535 kimlik reddedildi")).when(gonderici).send(any(SimpleMailMessage.class));
        MvcResult r = gonder("10.23.0.7", govde("arayuz", "/", METIN, ""));
        assertThat(r.getResponse().getStatus()).isEqualTo(503);
        assertThat(govdeMetni(r)).contains("Bildirim şu an gönderilemedi, biraz sonra yeniden dene.")
                .doesNotContain("535");
    }
}
