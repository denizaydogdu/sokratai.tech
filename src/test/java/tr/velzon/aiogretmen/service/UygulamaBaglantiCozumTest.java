package tr.velzon.aiogretmen.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tr.velzon.aiogretmen.repo.ContentRepo;
import tr.velzon.aiogretmen.repo.IlerlemeRepo;
import tr.velzon.aiogretmen.repo.KaynakRepo;
import tr.velzon.aiogretmen.repo.QuizSonucRepo;
import tr.velzon.aiogretmen.types.GunDetay;
import tr.velzon.aiogretmen.types.Hafta;
import tr.velzon.aiogretmen.types.Kaynak;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Faz 17.1: uygulama içi okuma (okuma paneli {@code /api/kaynak/{slug}}, ders {@code /api/hafta/{n}}) repo-göreli
 * bağlantıları herkese açık sayfalarla AYNI kuralla çözer. Göreli {@code href} SPA'da {@code /x.md} olarak 404 verirdi.
 * GERÇEK içerik üzerinde koşar: yeni bir metin göreli bağlantıyla eklenirse kırmızı olur.
 */
class UygulamaBaglantiCozumTest {

    /** {@code SiteAcikDersSayfalariTest#sayfalardaGoreliBaglantiVeBetikYok} ile aynı ölçüt. */
    private static final Pattern GORELI = Pattern.compile("href=\"(?!https?://|/|#)[^\"]*\"");

    private final KaynakRepo kaynakRepo = new KaynakRepo(Path.of("content/kaynaklar"));
    private final KaynakService kaynakService = new KaynakService(kaynakRepo);

    private MufredatService mufredat() {
        IlerlemeRepo ilerleme = mock(IlerlemeRepo.class);
        QuizSonucRepo quiz = mock(QuizSonucRepo.class);
        when(ilerleme.findByKullaniciIdAndHafta(anyString(), anyInt())).thenReturn(List.of());
        when(quiz.findByKullaniciIdAndHaftaOrderByTarihDesc(anyString(), anyInt())).thenReturn(List.of());
        return new MufredatService(new ContentRepo(Path.of("content")), ilerleme, quiz, kaynakRepo);
    }

    private static void goreliYok(String html, String nerede) {
        Matcher m = GORELI.matcher(html);
        boolean var = m.find();
        assertThat(var).as(nerede + (var ? " → " + m.group() : "")).isFalse();
    }

    @Test
    void kaynakMetnindekiKardesMdBaglantisiUygulamaIciYolaCevrilir() {
        String html = (String) kaynakService.oku("harness-engineering-openai").get("html");
        assertThat(html).contains("href=\"/kaynak/harness-mekanigi\"").doesNotContain("href=\"harness-mekanigi.md\"");
    }

    @Test
    void tumKaynakMetinlerindeGoreliBaglantiYok() {
        List<Kaynak> hepsi = kaynakRepo.hepsi();
        assertThat(hepsi).hasSizeGreaterThan(10);
        for (Kaynak k : hepsi) {
            goreliYok((String) kaynakService.oku(k.slug()).get("html"), "/api/kaynak/" + k.slug());
        }
    }

    @Test
    void tumHaftaDerslerindeGoreliBaglantiYok() {
        MufredatService m = mufredat();
        List<Hafta> haftalar = new ContentRepo(Path.of("content")).haftalar();
        assertThat(haftalar).hasSizeGreaterThanOrEqualTo(12);
        for (Hafta h : haftalar) {
            for (GunDetay g : m.haftaDetay("yerel", h.no()).gunler()) {
                goreliYok(g.dersHtml(), "/api/hafta/" + h.no() + " gün " + g.gun());
            }
        }
    }

    @Test
    void kaynakOkumaGuvensizBaglantiSemasiniAtar() {
        // Kaynak metni ve ders, herkese açık sayfa ile aynı güvenlik ayarıyla çizilir (sanitizeUrls).
        String html = new MarkdownCizici(kaynakRepo).html("[x](javascript:alert(1))", "content/kaynaklar");
        assertThat(html).doesNotContain("javascript:");
    }

    // ---------- güvenlik: GERÇEK kablolama üzerinden (servis → MarkdownCizici), geçici içerikle ----------

    /** İzin listesine uyan diyagram: canlı açılmalı (test boşa geçmesin diye yanında güvenli örnek). */
    private static final String GUVENLI_SVG = """
            ```svg
            <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 10 10"><rect x="1" y="1" width="8" height="8" fill="#000"/></svg>
            ```
            """;
    /** İzin listesi DIŞI: olay özniteliği ve betik öğesi. Kaçışlı kod bloğu kalmalı. */
    private static final String GUVENSIZ_SVG = """
            ```svg
            <svg xmlns="http://www.w3.org/2000/svg" onload="alert(1)"><script>alert(2)</script></svg>
            ```
            """;
    private static final String SALDIRGAN_GOVDE = "Metin [tikla](javascript:alert(1)) ve [b](JaVaScRiPt:alert(3)).\n\n"
            + GUVENLI_SVG + "\n" + GUVENSIZ_SVG;

    private static void guvenliCizildi(String html, String nerede) {
        assertThat(html).as(nerede + ": javascript: bağlantısı").doesNotContainIgnoringCase("javascript:");
        assertThat(html).as(nerede + ": canlı betik").doesNotContain("<script");
        assertThat(html).as(nerede + ": canlı olay özniteliği").doesNotContain("onload=\"");
        assertThat(html).as(nerede + ": güvenli diyagram canlı").contains("<figure class=\"oku-sema\"><svg");
        assertThat(html.split("<svg", -1)).as(nerede + ": yalnız güvenli diyagram canlı").hasSize(2);
        assertThat(html).as(nerede + ": güvensiz diyagram kaçışlı kalır").contains("&lt;svg");
    }

    @Test
    void kaynakServisiGuvensizBaglantiVeDiyagramiCanliAcmaz(@TempDir Path dizin) throws IOException {
        Files.writeString(dizin.resolve("saldirgan.md"), """
                ---
                baslik: "Saldırgan"
                yazar: "Test"
                tarih: "2026-01-01"
                url: "https://example.com"
                etiketler: 1
                ---

                """ + SALDIRGAN_GOVDE);
        KaynakService servis = new KaynakService(new KaynakRepo(dizin));
        guvenliCizildi((String) servis.oku("saldirgan").get("html"), "/api/kaynak/saldirgan");
    }

    @Test
    void mufredatServisiDersHtmlindeGuvensizBaglantiVeDiyagramiCanliAcmaz(@TempDir Path dizin) throws IOException {
        Path hafta = Files.createDirectories(dizin.resolve("hafta-01"));
        Files.writeString(hafta.resolve("hafta.md"), """
                ---
                hafta: 1
                baslik: "Güvenlik"
                hedef: "Çizimi sınamak."
                kaynak: "test"
                ---
                """);
        Files.writeString(hafta.resolve("gun-1.md"), """
                ---
                hafta: 1
                gun: 1
                baslik: "Saldırgan ders"
                ---

                ## Ders
                """ + SALDIRGAN_GOVDE + """

                ## Görevler
                - [ ] Görev
                """);
        Path kaynaklar = Files.createDirectories(dizin.resolve("kaynaklar"));
        IlerlemeRepo ilerleme = mock(IlerlemeRepo.class);
        QuizSonucRepo quiz = mock(QuizSonucRepo.class);
        when(ilerleme.findByKullaniciIdAndHafta(anyString(), anyInt())).thenReturn(List.of());
        when(quiz.findByKullaniciIdAndHaftaOrderByTarihDesc(anyString(), anyInt())).thenReturn(List.of());
        MufredatService servis = new MufredatService(new ContentRepo(dizin), ilerleme, quiz, new KaynakRepo(kaynaklar));

        List<GunDetay> gunler = servis.haftaDetay("yerel", 1).gunler();
        assertThat(gunler).hasSize(1);
        guvenliCizildi(gunler.get(0).dersHtml(), "/api/hafta/1 gün 1");
    }
}
