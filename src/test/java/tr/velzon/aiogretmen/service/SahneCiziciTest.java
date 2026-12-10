package tr.velzon.aiogretmen.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tr.velzon.aiogretmen.repo.KaynakRepo;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

/** ADR-0024: sahne ve sıcaklık çitlerinin HTML çizimi (MarkdownCizici üzerinden, gerçek commonmark çıktısıyla). */
class SahneCiziciTest {

    @TempDir
    Path kok;

    static final String SVG = "<svg viewBox=\"0 0 10 10\" role=\"img\" aria-label=\"deneme\">"
            + "<g id=\"dn-adim-1\"><rect width=\"1\" height=\"1\"/></g>"
            + "<g id=\"dn-adim-2\"><rect width=\"2\" height=\"2\"/></g></svg>";

    private MarkdownCizici cizici() throws IOException {
        return new MarkdownCizici(new KaynakRepo(Files.createDirectories(kok.resolve("kaynaklar"))));
    }

    private static String sahne(String svg, String adimlar) {
        return "Önce.\n\n```sahne\nbaslik: Deneme <b>sahnesi</b>\nonek: dn\n---\n" + svg + "\n---\n" + adimlar + "```\n\nSonra.\n";
    }

    @Test
    void gecerliSahneSarmalayiciSvgVeAdimListesiOlarakCizilir() throws IOException {
        String html = cizici().html(sahne(SVG, "1. **Parçala:** belge bölünür\n2. `kod` ve [bağ](https://ornek.tr)\n"),
                "content/hafta-01");
        assertThat(html).contains("<figure class=\"sahne\" data-sahne=\"dn\" data-adim-sayisi=\"2\">")
                .contains("<div class=\"sahne-tuval\">" + SVG + "</div>")
                .contains("<ol class=\"sahne-adimlar\">")
                .contains("<li><strong>Parçala:</strong> belge bölünür</li>")
                .contains("<li><code>kod</code> ve <a rel=\"nofollow\" href=\"https://ornek.tr\">bağ</a></li>")
                .contains("Deneme &lt;b&gt;sahnesi&lt;/b&gt;") // başlık kaçışlı
                .doesNotContain("language-sahne").doesNotContain("<p><li>");
        // okuma çizimi (herkese açık sayfa) de aynı sahneyi açar
        assertThat(cizici().okumaCizimi(sahne(SVG, "1. a\n2. b\n"), "content/hafta-01").html())
                .contains("<figure class=\"sahne\"");
    }

    @Test
    void adimMetnindekiHtmlKacisliGuvensizBaglantiAtilir() throws IOException {
        String html = cizici().html(sahne(SVG, "1. <script>alert(1)</script>\n2. [x](javascript:alert(1))\n"),
                "content/hafta-01");
        assertThat(html).contains("&lt;script&gt;alert(1)&lt;/script&gt;").doesNotContain("<script>")
                .doesNotContain("javascript:");
    }

    @Test
    void svgIzinListesindenGecmezseKodBloguKalir() throws IOException {
        String kotu = SVG.replace("<rect width=\"1\"", "<rect onclick=\"alert(1)\" width=\"1\"");
        String html = cizici().html(sahne(kotu, "1. a\n2. b\n"), "content/hafta-01");
        assertThat(html).contains("<pre><code class=\"language-sahne\">").doesNotContain("<figure")
                .doesNotContain("<rect onclick"); // kaçışlı metin olarak görünür, çalışmaz
    }

    @Test
    void bozukSahneKacisliKodBloguOlarakGorunur() throws IOException {
        // adım sayısı SVG ile uyuşmuyor (3 adım, SVG'de 2)
        String html = cizici().html(sahne(SVG, "1. a\n2. b\n3. c\n"), "content/hafta-01");
        assertThat(html).contains("<pre><code class=\"language-sahne\">").contains("&lt;svg")
                .doesNotContain("<figure");
    }

    @Test
    void sicaklikTablosuSicaklikBirOlasiliklariylaCizilir() throws IOException {
        String md = "```sicaklik\nbaslik: Oyun\nistem: Bugün hava <çok>\n---\ngüzel: 2\nsıcak: 1\nsoğuk: 0\n```\n";
        String html = cizici().html(md, "content/hafta-07");
        assertThat(html).contains("<figure class=\"sicaklik\">")
                .contains("<q>Bugün hava &lt;çok&gt; …</q>")
                .contains("<tr data-logit=\"2.0\"><td>güzel</td><td>2</td><td>%66,5</td></tr>")
                .contains("<tr data-logit=\"1.0\"><td>sıcak</td><td>1</td><td>%24,5</td></tr>")
                .contains("<tr data-logit=\"0.0\"><td>soğuk</td><td>0</td><td>%9,0</td></tr>")
                .doesNotContain("language-sicaklik");
    }

    @Test
    void bozukSicaklikKodBloguKalir() throws IOException {
        String html = cizici().html("```sicaklik\nbaslik: Oyun\n---\na: 1\nb: 2\n```\n", "content/hafta-07");
        assertThat(html).contains("<pre><code class=\"language-sicaklik\">").doesNotContain("<table");
    }

    @Test
    void satirIciDisParagrafiAtar() {
        assertThat(MarkdownCizici.satirIci("<p>a <em>b</em></p>\n")).isEqualTo("a <em>b</em>");
        assertThat(MarkdownCizici.satirIci("<p>a</p>\n<p>b</p>")).isNull();
        assertThat(MarkdownCizici.satirIci("<h1>a</h1>")).isNull();
    }

    /** İnceleme bulgusu: adım satır içi metin değilse (başlık, alıntı, liste) sahne açılmaz, kod bloğu görünür. */
    @Test
    void blokAdimliSahneAcilmaz() throws IOException {
        for (String adim : new String[]{"# Başlık", "> alıntı", "- madde"}) {
            String html = cizici().okumaCizimi(sahne(SVG, "1. a\n2. " + adim + "\n"), "content/hafta-01").html();
            assertThat(html).as(adim).contains("<pre><code class=\"language-sahne\">").doesNotContain("<figure")
                    .doesNotContain("<h1");
        }
    }
}
