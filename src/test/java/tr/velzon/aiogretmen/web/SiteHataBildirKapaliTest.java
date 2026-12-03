package tr.velzon.aiogretmen.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static tr.velzon.aiogretmen.config.SiteCsrfTestYardimcisi.xsrf;

/**
 * "Hata bildir" kapalıyken (ADR-0023): SMTP ayarı yok → site yine açılır, gönderici kurulmaz, bayrak {@code false},
 * uç 404. Şifresi eksik ayar da kapalı sayılır (host + kullanıcı var, şifre yok).
 */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:sitehatabildirkapali;DB_CLOSE_DELAY=-1",
        "spring.ai.openai.api-key=",
        "app.hafiza-dir=target/test-hafiza-sitehatabildirkapali",
        "app.rapor-dir=target/test-raporlar-sitehatabildirkapali",
        "spring.mail.host=smtp.ornek.test",
        "spring.mail.username=bildirim@ornek.test"
})
@ActiveProfiles("site")
@AutoConfigureMockMvc
class SiteHataBildirKapaliTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    ApplicationContext baglam;

    @Test
    void bayrakKapaliVeUc404() throws Exception {
        // host verildiği için Boot göndericiyi kurar; şifre yok → yine kapalı
        assertThat(baglam.getBeanNamesForType(JavaMailSender.class)).isNotEmpty();
        mvc.perform(get("/api/ozellikler")).andExpect(status().isOk())
                .andExpect(jsonPath("$.hataBildir").value(false));
        MvcResult r = mvc.perform(SiteHataBildirTest.istek("10.24.0.1",
                SiteHataBildirTest.govde("ders", "/", SiteHataBildirTest.METIN, "")).with(xsrf())).andReturn();
        assertThat(r.getResponse().getStatus()).isEqualTo(404);
    }
}
