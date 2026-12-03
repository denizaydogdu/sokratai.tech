package tr.velzon.aiogretmen.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static tr.velzon.aiogretmen.config.SiteCsrfTestYardimcisi.xsrf;

/**
 * "Hata bildir" tüm site günlük üst sınırı (ADR-0023): farklı IP'lerden gelse de 24 saatte en çok N e-posta; aşımda
 * 429 + Türkçe mesaj + {@code Retry-After}, e-posta gönderilmez. Sınır bu sınıfta 2 (ortam adıyla verilir).
 */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:sitehatabildirgunluk;DB_CLOSE_DELAY=-1",
        "spring.ai.openai.api-key=",
        "app.hafiza-dir=target/test-hafiza-sitehatabildirgunluk",
        "app.rapor-dir=target/test-raporlar-sitehatabildirgunluk",
        "spring.mail.host=smtp.ornek.test",
        "spring.mail.username=bildirim@ornek.test",
        "spring.mail.password=deneme",
        "APP_HATA_BILDIR_GUNLUK_UST_SINIR=2"
})
@ActiveProfiles("site")
@AutoConfigureMockMvc
class SiteHataBildirGunlukSinirTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    JavaMailSender gonderici;

    private MvcResult gonder(String ip) throws Exception {
        return mvc.perform(SiteHataBildirTest.istek(ip,
                SiteHataBildirTest.govde("diger", "/", SiteHataBildirTest.METIN, "")).with(xsrf())).andReturn();
    }

    @Test
    void gunlukUstSinirTumSiteIcin() throws Exception {
        assertThat(gonder("10.25.0.1").getResponse().getStatus()).isEqualTo(202);
        assertThat(gonder("10.25.0.2").getResponse().getStatus()).isEqualTo(202);
        MvcResult r = gonder("10.25.0.3");
        assertThat(r.getResponse().getStatus()).isEqualTo(429);
        assertThat(r.getResponse().getContentAsString(StandardCharsets.UTF_8))
                .contains("Bugün çok sayıda hata bildirimi geldi. Lütfen yarın yeniden dene.");
        assertThat(Long.parseLong(r.getResponse().getHeader("Retry-After"))).isBetween(1L, 86_400L);
        verify(gonderici, times(2)).send(any(SimpleMailMessage.class));
    }
}
