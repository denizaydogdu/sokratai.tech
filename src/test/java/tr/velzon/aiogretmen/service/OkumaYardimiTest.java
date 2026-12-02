package tr.velzon.aiogretmen.service;

import org.junit.jupiter.api.Test;
import tr.velzon.aiogretmen.repo.KaynakRepo;

import java.nio.file.Path;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Faz 17.4: okuma yardımları. Başlık kimliği (Türkçe güvenli, kararlı, benzersiz), tahmini okuma süresi (kod ve şema
 * hariç ~200 kelime/dk) ve herkese açık sayfada başlık düzeyi düzeltmesi (h1'den sonra h3'e atlanmaz).
 */
class OkumaYardimiTest {

    private final MarkdownCizici cizici = new MarkdownCizici(new KaynakRepo(Path.of("src/test/resources/test-content/kaynaklar")));

    @Test
    void kimlikTurkceHarfleriSadelestirir() {
        assertThat(OkumaYardimi.kimlik("Bu metin ne anlatıyor?")).isEqualTo("bu-metin-ne-anlatiyor");
        assertThat(OkumaYardimi.kimlik("İÇERİK ve IŞIK")).isEqualTo("icerik-ve-isik");
        assertThat(OkumaYardimi.kimlik("Öz-sınav (kendini test et)")).isEqualTo("oz-sinav-kendini-test-et");
        assertThat(OkumaYardimi.kimlik("Yol haritası: 12 hafta, 6 faz")).isEqualTo("yol-haritasi-12-hafta-6-faz");
        assertThat(OkumaYardimi.kimlik("Çağ, Güç, Şema, Ölçü, Ünite, Kâr")).isEqualTo("cag-guc-sema-olcu-unite-kar");
        assertThat(OkumaYardimi.kimlik("  ??? ")).isEqualTo("bolum");
        assertThat(OkumaYardimi.kimlik(null)).isEqualTo("bolum");
        assertThat(OkumaYardimi.kimlik("a".repeat(200))).hasSizeLessThanOrEqualTo(60);
    }

    @Test
    void okumaSuresiKodVeSemayiSaymaz() {
        String kelime200 = "kelime ".repeat(200);
        assertThat(OkumaYardimi.dakika(kelime200)).isEqualTo(1);
        assertThat(OkumaYardimi.dakika(kelime200 + kelime200 + "son")).isEqualTo(3); // 401 kelime → yukarı yuvarla
        String kod = "```java\n" + "kod ".repeat(5000) + "\n```\n";
        String sema = "```svg\n<svg>" + "<text>yazi</text> ".repeat(5000) + "</svg>\n```\n";
        assertThat(OkumaYardimi.dakika(kelime200 + "\n" + kod + sema)).isEqualTo(1);
        assertThat(OkumaYardimi.dakika("")).isEqualTo(1);
        assertThat(OkumaYardimi.dakika(null)).isEqualTo(1);
        assertThat(OkumaYardimi.dakika("## Başlık\n\n| a | b |\n|---|---|\n| - | - |\n")).isEqualTo(1);
    }

    private static List<String> duzeyler(String html) {
        Matcher m = Pattern.compile("<h([1-6])").matcher(html);
        List<String> l = new java.util.ArrayList<>();
        while (m.find()) {
            l.add(m.group(1));
        }
        return l;
    }

    @Test
    void duzenliCizimBaslikDuzeyiniAtlatmaz() {
        // ders günü: hepsi ### → h2, altındaki #### → h3
        assertThat(duzeyler(cizici.okumaCizimi("### a\n\n### b\n\n#### c\n\n### d", "content/kaynaklar").html()))
                .containsExactly("2", "2", "3", "2");
        // kaynak: önce "### Bu metin ne anlatıyor?" sonra ## bölümler
        assertThat(duzeyler(cizici.okumaCizimi("### a\n\n### b\n\n## c\n\n### d\n\n## e", "content/kaynaklar").html()))
                .containsExactly("2", "2", "2", "3", "2");
        // gövdedeki # başlık h1 olmaz (sayfanın h1'i başlıktır)
        assertThat(duzeyler(cizici.okumaCizimi("# t\n\n### a\n\n## b", "content/kaynaklar").html()))
                .containsExactly("2", "3", "3");
        // düzgün belge değişmez
        assertThat(duzeyler(cizici.okumaCizimi("## a\n\n### b\n\n## c", "content/kaynaklar").html()))
                .containsExactly("2", "3", "2");
    }

    @Test
    void uygulamaDersCizimiBaslikDuzeyineDokunmaz() {
        // SPA ders kartının görünümü (h3 stilleri) değişmesin: ham html() düzey kaydırmaz, kimlik eklemez
        assertThat(cizici.html("### a", "content/kaynaklar")).isEqualTo("<h3>a</h3>\n");
    }

    @Test
    void okumaCizimiBasliklaraBenzersizKimlikVerirIcindekileriDondurur() {
        MarkdownCizici.Cizim c = cizici.okumaCizimi(
                "### Bu metin *ne* anlatıyor?\n\n## Giriş\n\n### `Kod` örneği\n\n## Giriş\n\n#### Derin\n",
                "content/kaynaklar");
        assertThat(c.html()).contains("<h2 id=\"b-bu-metin-ne-anlatiyor\">Bu metin <em>ne</em> anlatıyor?</h2>")
                .contains("<h2 id=\"b-giris\">Giriş</h2>")
                .contains("<h3 id=\"b-kod-ornegi\"><code>Kod</code> örneği</h3>")
                .contains("<h2 id=\"b-giris-2\">Giriş</h2>")
                .contains("<h3 id=\"b-derin\">Derin</h3>");
        assertThat(c.basliklar()).extracting(MarkdownCizici.Baslik::kimlik)
                .containsExactly("b-bu-metin-ne-anlatiyor", "b-giris", "b-kod-ornegi", "b-giris-2", "b-derin");
        assertThat(c.basliklar()).extracting(MarkdownCizici.Baslik::metin)
                .containsExactly("Bu metin ne anlatıyor?", "Giriş", "Kod örneği", "Giriş", "Derin");
        assertThat(c.basliklar()).extracting(MarkdownCizici.Baslik::duzey).containsExactly(2, 2, 3, 2, 3);
    }
}
