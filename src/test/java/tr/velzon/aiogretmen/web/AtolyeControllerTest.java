package tr.velzon.aiogretmen.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import tr.velzon.aiogretmen.config.VarsayilanGuvenlikYapilandirma;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tr.velzon.aiogretmen.service.AtolyeKatalogService;
import tr.velzon.aiogretmen.service.AtolyeService;
import tr.velzon.aiogretmen.types.AtolyeAlistirmaGorunumu;
import tr.velzon.aiogretmen.types.AtolyeDegerlendirme;
import tr.velzon.aiogretmen.types.AtolyeKategoriGorunumu;
import tr.velzon.aiogretmen.types.AiDevreDisiException;

import java.util.List;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Import(VarsayilanGuvenlikYapilandirma.class)
@WebMvcTest({AtolyeController.class, AtolyeAiController.class})
class AtolyeControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    AtolyeService atolyeService;

    @MockitoBean
    AtolyeKatalogService atolyeKatalogService;

    /** Faz 19: ön yüz güvenli HTML alır (giriş bloğu + bölümler); ham markdown alanları gitmez (kötü örnek hariç). */
    @Test
    void kategorileriCizilmisHalleriyleDoner() throws Exception {
        when(atolyeKatalogService.gorunum()).thenReturn(List.of(
                new AtolyeKategoriGorunumu("temel-yapi", "Temel Yapı", "İskelet", "<h3>Bu bölümde</h3>",
                        List.of(new AtolyeAlistirmaGorunumu("net-gorev", "Net görev", "kötü", false,
                                "<p><strong>Görev</strong></p>", "<p>ipucu</p>", "<p>ideal</p>", "<p>neden</p>")))));

        mvc.perform(get("/api/atolye"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].slug").value("temel-yapi"))
                .andExpect(jsonPath("$[0].girisHtml").value("<h3>Bu bölümde</h3>"))
                .andExpect(jsonPath("$[0].alistirmalar[0].id").value("net-gorev"))
                .andExpect(jsonPath("$[0].alistirmalar[0].gorevHtml").value("<p><strong>Görev</strong></p>"))
                .andExpect(jsonPath("$[0].alistirmalar[0].kotuOrnek").value("kötü"))
                .andExpect(jsonPath("$[0].alistirmalar[0].gorev").doesNotExist())
                .andExpect(jsonPath("$[0].alistirmalar[0].aiDegerlendir").value(false));
    }

    @Test
    void degerlendirSonucDoner() throws Exception {
        when(atolyeService.degerlendir(eq("birlestir"), anyString()))
                .thenReturn(new AtolyeDegerlendirme(80, "İyi prompt.", "Format ekle."));

        mvc.perform(post("/api/atolye/degerlendir")
                        .contentType("application/json")
                        .content("{\"alistirmaId\":\"birlestir\",\"ogrenciPrompt\":\"benim prompt'um\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.puan").value(80))
                .andExpect(jsonPath("$.geriBildirim").value("İyi prompt."))
                .andExpect(jsonPath("$.iyilestirme").value("Format ekle."));
    }

    @Test
    void bosPromptta400() throws Exception {
        mvc.perform(post("/api/atolye/degerlendir")
                        .contentType("application/json")
                        .content("{\"alistirmaId\":\"birlestir\",\"ogrenciPrompt\":\"  \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.hata").value("Geçersiz istek"));
    }

    @Test
    void anahtarYoksa503VeSozlesmeliHata() throws Exception {
        when(atolyeService.degerlendir(anyString(), anyString()))
                .thenThrow(new AiDevreDisiException());

        mvc.perform(post("/api/atolye/degerlendir")
                        .contentType("application/json")
                        .content("{\"alistirmaId\":\"birlestir\",\"ogrenciPrompt\":\"prompt\"}"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.hata").value("AI özellikleri devre dışı"))
                .andExpect(jsonPath("$.detay").exists());
    }

    @Test
    void aiKapaliAlistirmada400VeTurkceDetay() throws Exception {
        String mesaj = "Bu alıştırma AI ile değerlendirilmiyor; kendi prompt'unu ideal çözümle karşılaştır.";
        when(atolyeService.degerlendir(eq("net-gorev"), anyString()))
                .thenThrow(new IllegalArgumentException(mesaj));

        mvc.perform(post("/api/atolye/degerlendir")
                        .contentType("application/json")
                        .content("{\"alistirmaId\":\"net-gorev\",\"ogrenciPrompt\":\"prompt\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.hata").value("Geçersiz istek"))
                .andExpect(jsonPath("$.detay").value(mesaj));
    }
}
