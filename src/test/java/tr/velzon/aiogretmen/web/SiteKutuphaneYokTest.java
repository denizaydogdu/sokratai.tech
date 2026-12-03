package tr.velzon.aiogretmen.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.util.FileSystemUtils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Faz 16: katalog ({@code content/kutuphane.md}) yok ve hiçbir metin {@code kutuphane:} kullanmıyor → kütüphane boş.
 * {@code /kutuphane} 404, hiçbir açık sayfa (alt bilgi dahil) oraya bağlanmaz, llms dosyalarında satırı yok, site
 * haritasında yok. Geçici içerik dizini: {@code src/test/resources/test-content} kopyası + atölye kopyası + bir
 * güven sayfası.
 */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:sitekutuphaneyok;DB_CLOSE_DELAY=-1",
        "spring.ai.openai.api-key=",
        "app.hafiza-dir=target/test-hafiza-sitekutuphaneyok",
        "app.rapor-dir=target/test-raporlar-sitekutuphaneyok",
        "app.site.temel-url=https://ornek.example"
})
@ActiveProfiles("site")
@AutoConfigureMockMvc
class SiteKutuphaneYokTest {

    private static final Path ICERIK = Path.of("target/test-icerik-kutuphane-yok");

    @DynamicPropertySource
    static void icerik(DynamicPropertyRegistry kayit) throws IOException {
        FileSystemUtils.deleteRecursively(ICERIK);
        FileSystemUtils.copyRecursively(Path.of("src/test/resources/test-content"), ICERIK);
        // atölye dizini açılışta zorunlu (AtolyeRepo): gerçek atölye içeriğinin kopyası
        FileSystemUtils.copyRecursively(Path.of("content/prompt-atolyesi"), ICERIK.resolve("prompt-atolyesi"));
        Path sayfalar = Files.createDirectories(ICERIK.resolve("sayfalar"));
        Files.writeString(sayfalar.resolve("hakkinda.md"),
                "---\nbaslik: \"Hakkında\"\naciklama: \"Test hakkında sayfası.\"\n---\nGövde.");
        kayit.add("app.content-dir", ICERIK::toString);
    }

    @Autowired
    MockMvc mvc;

    private String govde(String yol) throws Exception {
        return mvc.perform(get(yol)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
    }

    @Test
    void kutuphaneSayfasiYokVeHicbirYerdeBaglantisiYok() throws Exception {
        assertThat(Files.exists(ICERIK.resolve("kutuphane.md"))).isFalse();
        mvc.perform(get("/kutuphane")).andExpect(status().isNotFound());
        for (String yol : List.of("/dersler", "/hakkinda", "/hafta/1", "/kaynak/test-kaynagi")) {
            assertThat(govde(yol)).as(yol).contains("href=\"/hakkinda\"") // alt bilgi çizildi
                    .doesNotContain("href=\"/kutuphane").doesNotContain("Mimarın Kütüphanesi");
        }
        for (String yol : List.of("/llms.txt", "/llms-full.txt", "/sitemap.xml")) {
            assertThat(govde(yol)).as(yol).doesNotContain("/kutuphane").doesNotContain("Mimarın Kütüphanesi");
        }
        String api = govde("/api/kutuphane");
        assertThat(api).contains("\"bolumler\":[]");
    }
}
