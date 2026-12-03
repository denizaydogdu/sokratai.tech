package tr.velzon.aiogretmen.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tr.velzon.aiogretmen.repo.AtolyeRepo;
import tr.velzon.aiogretmen.repo.KaynakRepo;
import tr.velzon.aiogretmen.types.AtolyeAlistirmaGorunumu;
import tr.velzon.aiogretmen.types.AtolyeKategoriGorunumu;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Faz 19: atölye metni ön yüze güvenli HTML olarak gider ({@link MarkdownCizici}: ham HTML kaçışlı, tehlikeli bağlantı
 * şeması atılır). Ham {@code **kalın**} / {@code *italik*} / ters tırnak artık görünmez; her bölümün giriş bloğu
 * (sözlük) de çizilir. İçerik dosyaları değişmez.
 */
class AtolyeKatalogServiceTest {

    private static final KaynakRepo KAYNAKLAR = new KaynakRepo(Path.of("src/test/resources/test-content/kaynaklar"));

    @Test
    void gercekIcerikteGirisVeVurgularCizilir() {
        var servis = new AtolyeKatalogService(new AtolyeRepo(Path.of("content/prompt-atolyesi")), KAYNAKLAR);
        AtolyeKategoriGorunumu temel = servis.gorunum().get(0);

        assertThat(temel.slug()).isEqualTo("temel-yapi");
        assertThat(temel.girisHtml()).contains("Bu bölümde ne öğreneceksin?")
                .contains("<strong>Önce sözlük.</strong>")
                .contains("<li><strong>Model</strong>")
                .contains("<em>model</em>")
                .doesNotContain("**");

        AtolyeAlistirmaGorunumu netGorev = temel.alistirmalar().get(0);
        assertThat(netGorev.id()).isEqualTo("net-gorev");
        assertThat(netGorev.gorevHtml()).contains("<strong>kime</strong>").doesNotContain("**");
        assertThat(netGorev.idealCozumHtml()).contains("<pre><code class=\"language-java\">")
                .contains("[metodu buraya yapıştır]");
        assertThat(netGorev.ipucuHtml()).isNotBlank();
        assertThat(netGorev.nedenHtml()).contains("<code>emin-degilsen-sor</code>").doesNotContain("`");
        // kötü örnek bilerek ham kalır (öğrencinin göreceği "kötü prompt" metni)
        assertThat(netGorev.kotuOrnek()).contains("şunu açıkla");
    }

    @Test
    void xssYukleriEtkisizKalir(@TempDir Path dizin) throws Exception {
        String saldiri = "Metin <script>window.__xss=1</script> <img src=x onerror=\"window.__xss=1\"> "
                + "[tikla](javascript:alert(1)) <a href=\"javascript:alert(1)\">a</a> **kalin**";
        Files.writeString(dizin.resolve("01-saldiri.md"), """
                ---
                slug: saldiri
                baslik: Saldırı
                aciklama: deneme
                ---
                ### Giriş
                %s

                # a | A | ai:false

                ## Görev
                %s

                ## İpucu
                %s

                ## İdeal çözüm
                %s

                ## Neden
                %s
                """.formatted(saldiri, saldiri, saldiri, saldiri, saldiri));

        var servis = new AtolyeKatalogService(new AtolyeRepo(dizin), KAYNAKLAR);
        AtolyeKategoriGorunumu k = servis.gorunum().get(0);
        AtolyeAlistirmaGorunumu a = k.alistirmalar().get(0);

        for (String html : List.of(k.girisHtml(), a.gorevHtml(), a.ipucuHtml(), a.idealCozumHtml(), a.nedenHtml())) {
            // ham HTML yalnız kaçışlı METİN olarak kalır; hiçbir öğe/öznitelik canlı değildir
            assertThat(html).doesNotContain("<script").doesNotContain("<img").doesNotContain("href=\"javascript")
                    .contains("&lt;script&gt;").contains("&lt;img")
                    .contains("<strong>kalin</strong>");
        }
    }

    @Test
    void mcpIcinHamKatalogDegismez() {
        var servis = new AtolyeKatalogService(new AtolyeRepo(Path.of("content/prompt-atolyesi")), KAYNAKLAR);
        // token-SIZ ham katalog (MCP) markdown'ı aynen taşır
        assertThat(servis.kategoriler().get(0).alistirmalar().get(0).gorev()).contains("**kime**");
    }
}
