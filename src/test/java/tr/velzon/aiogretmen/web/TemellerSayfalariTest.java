package tr.velzon.aiogretmen.web;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tr.velzon.aiogretmen.config.SiteAyarlari;
import tr.velzon.aiogretmen.service.AcikDersService;
import tr.velzon.aiogretmen.service.AcikDersTestServisi;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Faz 25 inceleme bulguları: içerikten gelen kötü niyetli işaretleme kaçışlanır; konu gezinmesi alan sınırını aşar;
 * boş ya da geçersiz slug'lı temeller içeriği açılışı durdurur (alt bilgideki /temeller bağlantısı 404'e gitmesin).
 */
class TemellerSayfalariTest {

    @TempDir
    Path kok;

    private static String konu(String slug, String baslik, int sira, String soruId, String kok, String sik, String not) {
        return "---\nslug: " + slug + "\nbaslik: \"" + baslik + "\"\nkademe: Temel\nsira: " + sira + "\netiketler: 1\n---\n\n"
                + "## Konu anlatımı\n\nAnlatım.\n\n# " + soruId + " | Temel\n## Soru\n" + kok + "\n## A\n" + sik + "\n🤖 " + not
                + "\n## B\nb\n## C\nc\n## D\nd\n## Doğru\nA\n## Açıklama\nÇünkü A.\n";
    }

    private void alan(String dizin, String slug, String... konular) throws IOException {
        Path d = Files.createDirectories(kok.resolve("temeller").resolve(dizin));
        Files.writeString(d.resolve("alan.md"), "---\nslug: " + slug + "\nbaslik: \"Alan " + slug + "\"\naciklama: \"A\"\n---\n");
        for (int i = 0; i < konular.length; i++) {
            Files.writeString(d.resolve((i + 1) + "-k.md"), konular[i]);
        }
    }

    private AcikDersService servis() throws IOException {
        return AcikDersTestServisi.kur(kok);
    }

    private AcikDersController controller() throws IOException {
        return new AcikDersController(servis(), new SiteAyarlari(List.of(), true, null, null, "https://ornek.test"));
    }

    @Test
    void icerikten_gelen_isaretleme_kacislanir() throws IOException {
        alan("01-a", "birinci", konu("zararli", "<script>alert(1)</script> Başlık", 1, "z-1",
                "<img src=x onerror=alert(2)> kök", "</details><script>alert(3)</script>", "<script>alert(4)</script> not"));

        String html = controller().temelKonusu("birinci", "zararli").getBody();

        assertThat(html).doesNotContain("<script>alert").doesNotContain("<img src=x").doesNotContain("</details><script>");
        assertThat(html).contains("&lt;script&gt;");
    }

    @Test
    void konu_gezinmesi_alan_sinirini_asar() throws IOException {
        alan("01-a", "birinci", konu("son-konu", "Son", 1, "a-1", "Kök?", "a", "n"));
        alan("02-b", "ikinci", konu("ilk-konu", "İlk", 1, "b-1", "Kök?", "a", "n"));
        AcikDersController c = controller();

        assertThat(c.temelKonusu("birinci", "son-konu").getBody()).contains("/temeller/ikinci/ilk-konu");
        assertThat(c.temelKonusu("ikinci", "ilk-konu").getBody()).contains("/temeller/birinci/son-konu");
        assertThat(c.temelAlani("ikinci").getBody()).contains("/temeller/birinci");
    }

    @Test
    void bos_temeller_icerigi_acilisi_durdurur() throws IOException {
        Files.createDirectories(kok.resolve("temeller"));

        assertThatThrownBy(this::servis).isInstanceOf(IllegalStateException.class).hasMessageContaining("temeller");
    }

    @Test
    void gecersiz_alan_slugu_acilisi_durdurur() throws IOException {
        alan("01-a", "Kotu_Alan", konu("iyi-konu", "K", 1, "a-1", "Kök?", "a", "n"));

        assertThatThrownBy(this::servis).isInstanceOf(IllegalStateException.class).hasMessageContaining("Kotu_Alan");
    }

    @Test
    void gecersiz_konu_slugu_acilisi_durdurur() throws IOException {
        alan("01-a", "birinci", konu("Kotu Konu", "K", 1, "a-1", "Kök?", "a", "n"));

        assertThatThrownBy(this::servis).isInstanceOf(IllegalStateException.class).hasMessageContaining("Kotu Konu");
    }
}
