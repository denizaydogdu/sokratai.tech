package tr.velzon.aiogretmen.web;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tr.velzon.aiogretmen.config.ZiyaretciCerezi;
import tr.velzon.aiogretmen.service.AcikDersService;
import tr.velzon.aiogretmen.service.KutuphaneService;
import tr.velzon.aiogretmen.types.KutuphaneBolumu;
import tr.velzon.aiogretmen.types.Gun;
import tr.velzon.aiogretmen.types.Hafta;
import tr.velzon.aiogretmen.types.Kaynak;
import tr.velzon.aiogretmen.types.MulakatAlan;
import tr.velzon.aiogretmen.types.MulakatKonu;
import tr.velzon.aiogretmen.types.MulakatSoru;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.head;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Faz 12 (ADR-0020): herkese açık, JS'siz ders sayfaları, genişletilmiş site haritası, llms.txt — temel URL'li site.
 * Gerçek {@code content/} ile çalışır (12 hafta, tüm kaynaklar).
 */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:siteacikders;DB_CLOSE_DELAY=-1",
        "spring.ai.openai.api-key=",
        "app.hafiza-dir=target/test-hafiza-siteacikders",
        "app.rapor-dir=target/test-raporlar-siteacikders",
        "app.site.temel-url=https://ornek.example"
})
@ActiveProfiles("site")
@AutoConfigureMockMvc
class SiteAcikDersSayfalariTest {

    private static final String KOK = "https://ornek.example";
    private static final String CEREZ = "AAAAAAAAAAAAAAAAAAAAAa";
    private static final ObjectMapper JSON = new ObjectMapper();

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    AcikDersService icerik;

    @Autowired
    KutuphaneService kutuphane;

    private MvcResult sayfa(String yol) throws Exception {
        MvcResult r = mvc.perform(get(yol).accept("text/html")).andExpect(status().isOk()).andReturn();
        assertThat(r.getResponse().getContentType()).as(yol).startsWith("text/html");
        assertThat(r.getResponse().getCharacterEncoding()).isEqualToIgnoringCase("UTF-8");
        return r;
    }

    /** Sayfadaki tüm JSON-LD blokları (Faz 17.4: sayfa nesnesi + BreadcrumbList). */
    private static List<JsonNode> jsonLdHepsi(String html) throws Exception {
        Matcher m = Pattern.compile("<script type=\"application/ld\\+json\">(.*?)</script>", Pattern.DOTALL)
                .matcher(html);
        List<JsonNode> l = new java.util.ArrayList<>();
        while (m.find()) {
            l.add(JSON.readTree(m.group(1)));
        }
        return l;
    }

    private static JsonNode jsonLd(String html) throws Exception {
        Matcher m = Pattern.compile("<script type=\"application/ld\\+json\">(.*?)</script>", Pattern.DOTALL)
                .matcher(html);
        assertThat(m.find()).as("JSON-LD bloğu").isTrue();
        return JSON.readTree(m.group(1));
    }

    @Test
    void gunSayfasiDersMetniGorevlerBaslikCanonicalVeJsonLdTasir() throws Exception {
        Hafta h = icerik.hafta(1).orElseThrow();
        Gun g = h.gunler().get(0);
        String html = sayfa("/hafta/1/gun/1").getResponse().getContentAsString();

        assertThat(html).contains("<html lang=\"tr\">")
                .containsPattern("<title>[^<]*Hafta 1, Gün 1 \\| SokratAI</title>")
                .containsPattern("<meta name=\"description\" content=\"[^\"]{40,260}\">")
                .contains("<link rel=\"canonical\" href=\"" + KOK + "/hafta/1/gun/1\">")
                .contains("<meta property=\"og:url\" content=\"" + KOK + "/hafta/1/gun/1\">")
                .contains("<meta property=\"og:type\" content=\"article\">")
                .contains("<link rel=\"stylesheet\" href=\"/style.css\">")
                .contains("href=\"/?hafta=1&amp;gun=1\"").contains("Bu dersi etkileşimli çalış →")
                .contains("<nav class=\"acik-yol\"").contains("href=\"/dersler\"").contains("href=\"/hafta/1\"")
                .contains("<h2>Görevler</h2>")
                .contains(AcikSayfa.kac(g.gorevler().get(0)))
                .contains("href=\"/hafta/1/gun/2\"");
        // ders metni sunucuda çizilmiş (JS yok): gün dosyasının ilk alt başlığı HTML'de
        // Faz 17.4: h1'den sonra h3'e atlanmaz; dersin ilk alt başlığı h2 olur (içerik dosyası değişmeden)
        assertThat(html).contains("<h2 id=\"b-bugun-ne-ogreneceksin\">Bugün ne öğreneceksin?</h2>");
        // satır içi çalıştırılabilir betik yok
        Matcher m = Pattern.compile("<script([^>]*)>").matcher(html);
        while (m.find()) {
            assertThat(m.group(1)).isEqualTo(" type=\"application/ld+json\"");
        }
        assertThat(html).contains("script-src 'none'");

        JsonNode ld = jsonLd(html);
        assertThat(ld.path("@context").asText()).isEqualTo("https://schema.org");
        assertThat(ld.path("@type").asText()).isEqualTo("LearningResource");
        assertThat(ld.path("inLanguage").asText()).isEqualTo("tr");
        assertThat(ld.path("isAccessibleForFree").asBoolean()).isTrue();
        assertThat(ld.path("url").asText()).isEqualTo(KOK + "/hafta/1/gun/1");
        assertThat(ld.path("isPartOf").path("@type").asText()).isEqualTo("Course");
        assertThat(ld.path("isPartOf").path("url").asText()).isEqualTo(KOK + "/dersler");
        // ders dosyasının içerik tarihi yok → tarih alanı uydurulmaz
        assertThat(ld.has("dateModified")).isFalse();
        assertThat(ld.has("datePublished")).isFalse();
    }

    @Test
    void haftaDerslerVeKaynakSayfalari() throws Exception {
        String hafta = sayfa("/hafta/3").getResponse().getContentAsString();
        Hafta h3 = icerik.hafta(3).orElseThrow();
        assertThat(hafta).contains("<title>Hafta 3: " + AcikSayfa.kac(h3.baslik()) + " | SokratAI</title>")
                .contains("<link rel=\"canonical\" href=\"" + KOK + "/hafta/3\">")
                .contains("href=\"/?hafta=3\"");
        for (Gun g : h3.gunler()) {
            assertThat(hafta).contains("href=\"/hafta/3/gun/" + g.gun() + "\"");
        }
        assertThat(jsonLd(hafta).path("hasPart").size()).isEqualTo(h3.gunler().size());

        String dersler = sayfa("/dersler").getResponse().getContentAsString();
        assertThat(dersler).contains("<link rel=\"canonical\" href=\"" + KOK + "/dersler\">");
        for (Hafta h : icerik.haftalar()) {
            assertThat(dersler).contains("href=\"/hafta/" + h.no() + "\"");
        }
        for (Kaynak k : icerik.kaynaklar()) {
            assertThat(dersler).contains("href=\"/kaynak/" + k.slug() + "\"");
        }
        // Faz 24: başta "Nereden başlamalı?" kapıları; Başlangıç Kılavuzu öne çıkar ve atölye/kütüphane bağlantılarından önce
        String kapilar = dersler.substring(dersler.indexOf("<section class=\"acik-kapilar\""),
                dersler.indexOf("</section>", dersler.indexOf("<section class=\"acik-kapilar\"")));
        assertThat(kapilar).contains("<h2 id=\"nereden-basla\">Nereden başlamalı?</h2>")
                .contains("<li class=\"acik-kapi-ana\"><span class=\"eyebrow\">Önce bunu oku</span> "
                        + "<a href=\"/kaynak/00-baslangic-kilavuzu\">Başlangıç Kılavuzu</a></li>")
                .contains("href=\"/?alan=atolye\"").contains("href=\"/kutuphane\"");
        assertThat(dersler.indexOf("acik-kapilar")).as("kapılar haftalardan önce")
                .isLessThan(dersler.indexOf("<h2>Haftalar</h2>"));
        JsonNode kurs = jsonLd(dersler);
        assertThat(kurs.path("@type").asText()).isEqualTo("Course");
        assertThat(kurs.path("hasPart").size()).isEqualTo(icerik.haftalar().size());

        String kaynak = sayfa("/kaynak/00-baslangic-kilavuzu").getResponse().getContentAsString();
        assertThat(kaynak).contains("<link rel=\"canonical\" href=\"" + KOK + "/kaynak/00-baslangic-kilavuzu\">")
                .contains("<figure class=\"oku-sema\"><svg");
        assertThat(jsonLd(kaynak).path("@type").asText()).isEqualTo("LearningResource");
    }

    /** Tüm başlıklar benzersiz (her sayfa ayrı dizinlenir). */
    /** Tüm herkese açık HTML sayfaları: dizin, haftalar, günler, kaynaklar ve güven sayfaları (Faz 17.3). */
    private List<String> tumYollar() {
        List<String> yollar = new java.util.ArrayList<>(List.of("/dersler", "/kutuphane", "/hakkinda", "/gizlilik"));
        for (Hafta h : icerik.haftalar()) {
            yollar.add("/hafta/" + h.no());
            h.gunler().forEach(g -> yollar.add("/hafta/" + h.no() + "/gun/" + g.gun()));
        }
        icerik.kaynaklar().forEach(k -> yollar.add("/kaynak/" + k.slug()));
        yollar.addAll(temelYollari()); // Faz 25: başlık, göreli bağlantı, yol haritası, başlık düzeyi denetimleri
        return yollar;
    }

    /** Faz 25: {@code /temeller}, her alan ve her konu. */
    private List<String> temelYollari() {
        List<String> yollar = new java.util.ArrayList<>();
        if (icerik.temelAlanlari().isEmpty()) {
            return yollar;
        }
        yollar.add("/temeller");
        for (MulakatAlan a : icerik.temelAlanlari()) {
            yollar.add("/temeller/" + a.slug());
            a.konular().forEach(k -> yollar.add("/temeller/" + a.slug() + "/" + k.slug()));
        }
        return yollar;
    }

    @Test
    void basliklarBenzersiz() throws Exception {
        Set<String> basliklar = new HashSet<>();
        List<String> yollar = tumYollar();
        Pattern baslik = Pattern.compile("<title>([^<]+)</title>");
        for (String yol : yollar) {
            Matcher m = baslik.matcher(sayfa(yol).getResponse().getContentAsString());
            assertThat(m.find()).as(yol).isTrue();
            assertThat(basliklar.add(m.group(1))).as("yinelenen başlık: " + m.group(1)).isTrue();
        }
    }

    /** Görevlerin örnek cevapları yalnız uygulamanın yazma ekranında: JS'siz gün sayfasına ve llms metnine girmez. */
    @Test
    void gunSayfasiVeLlmsGorevOrnekCevabiTasimaz() throws Exception {
        Gun g = icerik.hafta(1).orElseThrow().gunler().stream().filter(x -> x.gun() == 2).findFirst().orElseThrow();
        assertThat(g.gorevOrnegi(1)).as("içerikte örnek var (test anlamlı)")
                .contains("CI kapısı: testler kırmızıysa PR birleştirilemiyor");
        String html = sayfa("/hafta/1/gun/2").getResponse().getContentAsString();
        String llms = mvc.perform(get("/llms-full.txt")).andExpect(status().isOk()).andReturn()
                .getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
        assertThat(html).contains(AcikSayfa.kac(g.gorevler().get(1)));
        for (String ornek : g.gorevOrnekleri()) {
            for (String satir : ornek.split("\n")) {
                if (satir.isBlank()) continue;
                assertThat(html).as("gün sayfası").doesNotContain(AcikSayfa.kac(satir));
                assertThat(llms).as("llms-full.txt").doesNotContain(satir);
            }
        }
    }

    @Test
    void acikSayfalarCerezYazmazZiyaretciSatiriAcmazOnbelleklenir() throws Exception {
        int once = jdbc.queryForObject("SELECT COUNT(*) FROM ziyaretci", Integer.class);
        for (String yol : List.of("/dersler", "/hafta/1", "/hafta/1/gun/1", "/kaynak/00-baslangic-kilavuzu",
                "/hakkinda", "/gizlilik", "/kutuphane", "/llms.txt", "/llms-full.txt", "/style.css", "/temeller",
                "/temeller/spring-boot", "/temeller/spring-boot/spring-ioc-di")) {
            MvcResult r = mvc.perform(get(yol).cookie(new Cookie(ZiyaretciCerezi.AD_GUVENLI, CEREZ)))
                    .andExpect(status().isOk()).andReturn();
            assertThat(r.getResponse().getHeaders("Set-Cookie")).as(yol + " çerez yazmaz").isEmpty();
            assertThat(r.getRequest().getAttribute(ZiyaretciCerezi.ISTEK_OZNITELIGI)).as(yol).isNull();
            assertThat(r.getResponse().getHeader("X-Robots-Tag")).as(yol).isNull();
            if (!yol.equals("/style.css")) {
                assertThat(r.getResponse().getHeader("Cache-Control")).as(yol)
                        .isEqualTo("max-age=3600, public");
            }
        }
        MvcResult bas = mvc.perform(head("/hafta/2/gun/3")).andExpect(status().isOk()).andReturn();
        assertThat(bas.getResponse().getHeaders("Set-Cookie")).isEmpty();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM ziyaretci", Integer.class)).isEqualTo(once);
    }

    /**
     * Faz 17.3: JS'siz güven sayfaları. Metin content/sayfalar/*.md'den ortak MarkdownCizici ile çizilir; doğrulama
     * notları (HTML yorumu) yayımlanmaz, yer tutucu kalmaz, işletici yalnız "Velzon" (kişi adı yok).
     */
    @Test
    void hakkindaVeGizlilikSayfalari() throws Exception {
        String hakkinda = sayfa("/hakkinda").getResponse().getContentAsString();
        String gizlilik = sayfa("/gizlilik").getResponse().getContentAsString();

        assertThat(hakkinda).contains("<title>Hakkında | SokratAI</title>")
                .contains("<link rel=\"canonical\" href=\"" + KOK + "/hakkinda\">")
                .contains("<h1>Hakkında</h1>").contains("<nav class=\"acik-yol\"")
                .contains("<li aria-current=\"page\">Hakkında</li>")
                .contains("Velzon").contains("resmî").contains("href=\"/kaynak/temel-solid\"")
                .contains("href=\"https://github.com/denizaydogdu/sokratai.tech/issues\"")
                .contains("Son güncelleme: 2026-12-02");
        assertThat(gizlilik).contains("<title>Gizlilik | SokratAI</title>")
                .contains("<link rel=\"canonical\" href=\"" + KOK + "/gizlilik\">")
                .contains("<h1>Gizlilik</h1>").contains("<li aria-current=\"page\">Gizlilik</li>")
                .contains("hukuki danışmanlık değildir").contains("Almanya").contains("Hostinger")
                .contains("Sıfırla").contains("ziyaretçi kaydın").contains("180 gün")
                .contains("Anthropic").contains("Son güncelleme: 2026-12-17")
                // Faz 19 (ADR-0022): yazılan cevaplar ve değerlendirme isteği
                .contains("Yaz görevlerinde yazıp kaydettiğin cevaplar").contains("Yaz görevini değerlendirtirsen")
                // Faz 25.7 (ADR-0026 eki): Yazılım Temelleri cevapları ve AI açıklaması isteği
                .contains("Yazılım Temelleri sorularına verdiğin cevaplar")
                .contains("Yazılım Temelleri sorusunu AI").contains("açıklatırsan ne gider")
                .contains("<table>");
        for (String html : List.of(hakkinda, gizlilik)) {
            assertThat(html).doesNotContain("DOĞRULAMA NOTLARI").doesNotContain("YAYINLANMAZ")
                    .doesNotContain("&lt;!--").doesNotContain("<!--")
                    .doesNotContainPattern("\\[[A-ZÇĞİÖŞÜ ]{6,}")       // [SUNUCU KONUMU…] gibi yer tutucu
                    .doesNotContain("Deniz").doesNotContain("Aydoğdu")
                    .contains("href=\"/hakkinda\"").contains("href=\"/gizlilik\""); // alt bilgi
        }
        assertThat(jsonLd(hakkinda).path("@type").asText()).isEqualTo("AboutPage");
        assertThat(jsonLd(gizlilik).path("@type").asText()).isEqualTo("WebPage");
        JsonNode ld = jsonLd(gizlilik);
        assertThat(ld.path("url").asText()).isEqualTo(KOK + "/gizlilik");
        assertThat(ld.path("inLanguage").asText()).isEqualTo("tr");
        assertThat(ld.path("dateModified").asText()).isEqualTo("2026-12-17");

        // rota/çerezsiz yol (config/TaramaYolu) ile yayımlanan sayfa listesi (AcikDersService) aynı
        assertThat(AcikDersService.BILGI_SAYFALARI.stream().map(AcikDersService::bilgiSayfasiYolu))
                .containsExactly(tr.velzon.aiogretmen.config.TaramaYolu.HAKKINDA,
                        tr.velzon.aiogretmen.config.TaramaYolu.GIZLILIK);
        // ders sayfalarının alt bilgisinde de bağlantılar var
        assertThat(sayfa("/dersler").getResponse().getContentAsString())
                .contains("<a href=\"/hakkinda\">Hakkında</a>").contains("<a href=\"/gizlilik\">Gizlilik</a>");
    }

    @Test
    void bilinmeyenSayfaHtml404() throws Exception {
        for (String yol : List.of("/hafta/99", "/hafta/0", "/hafta/abc", "/hafta/1/gun/9", "/hafta/99/gun/1",
                "/hafta/1/gun/x", "/kaynak/yok-boyle-kaynak", "/kaynak/ABC", "/hafta/-1", "/temeller/yok",
                "/temeller/ABC", "/temeller/spring-boot/yok", "/temeller/spring-boot/ABC", "/temeller/yok/spring-ioc-di",
                "/temeller/-x", "/temeller/mulakat")) {
            MvcResult r = mvc.perform(get(yol)).andExpect(status().isNotFound()).andReturn();
            assertThat(r.getResponse().getContentType()).as(yol).startsWith("text/html");
            assertThat(r.getResponse().getContentAsString()).as(yol).contains("Sayfa bulunamadı")
                    .doesNotContain("{\"hata\"");
            assertThat(r.getResponse().getHeaders("Set-Cookie")).as(yol).isEmpty();
        }
    }

    @Test
    void mulakatIcerigiHicbirYerdeYok() throws Exception {
        for (String yol : List.of("/sitemap.xml", "/llms.txt", "/llms-full.txt", "/dersler", "/hakkinda",
                "/gizlilik", "/kutuphane", "/api/kutuphane", "/temeller", "/api/temeller")) {
            String govde = mvc.perform(get(yol)).andReturn().getResponse().getContentAsString();
            // mülakat sayfası/URL'si yok (kaynak metni düz yazıda repo yolunu anabilir — bağlantı değil)
            assertThat(govde).as(yol).doesNotContain(KOK + "/mulakat").doesNotContain("href=\"/mulakat")
                    .doesNotContain("](/mulakat").doesNotContain(KOK + "/atolye")
                    .doesNotContain("Mülakat Hazırlığı")
                    .doesNotContain("Kredi Sistemleri Alan Bilgisi") // kapalı kalan banka bölümünden bir konu
                    .doesNotContain("Online Kodlama Testleri"); // temel-java klasöründen mülakatta bırakılan konu (ADR-0026)
        }
        mvc.perform(get("/kaynak/mulakat")).andExpect(status().isNotFound());
        mvc.perform(get("/kaynak/01-temel-java")).andExpect(status().isNotFound());
    }

    @Test
    void sitemapTumAcikSayfalariListeler() throws Exception {
        String xml = mvc.perform(get("/sitemap.xml")).andExpect(status().isOk()).andReturn()
                .getResponse().getContentAsString();
        int gunSayisi = icerik.haftalar().stream().mapToInt(h -> h.gunler().size()).sum();
        // ana sayfa + /dersler + /kutuphane (Faz 16) + güven sayfaları (/hakkinda, /gizlilik; Faz 17.3) + haftalar
        // + günler + kaynaklar
        int beklenen = 1 + 1 + 1 + 2 + icerik.haftalar().size() + gunSayisi + icerik.kaynaklar().size()
                + temelYollari().size(); // Faz 25: /temeller + alanlar + konular
        assertThat(temelYollari()).isNotEmpty();
        for (String yol : temelYollari()) {
            assertThat(xml).contains("<loc>" + KOK + yol + "</loc></url>");
        }
        assertThat(xml.split("<loc>", -1)).hasSize(beklenen + 1);
        assertThat(xml).contains("<loc>" + KOK + "/</loc>").contains("<loc>" + KOK + "/dersler</loc>")
                .contains("<loc>" + KOK + "/hafta/12/gun/5</loc>")
                .contains("<loc>" + KOK + "/kaynak/00-baslangic-kilavuzu</loc><lastmod>2026-07-15</lastmod>")
                // ders dosyası zamanı dağıtımda ilerler → ders sayfalarında lastmod YOK
                .contains("<loc>" + KOK + "/hafta/1/gun/1</loc></url>")
                .contains("<loc>" + KOK + "/hafta/1</loc></url>")
                .contains("<loc>" + KOK + "/dersler</loc></url>")
                .contains("<loc>" + KOK + "/kutuphane</loc></url>")
                // güven sayfalarında lastmod = frontmatter tarihi
                .contains("<loc>" + KOK + "/hakkinda</loc><lastmod>2026-12-02</lastmod>")
                .contains("<loc>" + KOK + "/gizlilik</loc><lastmod>2026-12-17</lastmod>");
    }

    @Test
    void llmsTxtBicimi() throws Exception {
        MvcResult r = mvc.perform(get("/llms.txt")).andExpect(status().isOk()).andReturn();
        assertThat(r.getResponse().getContentType()).startsWith("text/plain");
        String t = r.getResponse().getContentAsString();
        assertThat(t).startsWith("# SokratAI\n\n> ");
        assertThat(t).contains("\n## Program\n").contains("\n## Kaynaklar\n").contains("\n## Hakkında\n")
                .contains("OpenRouter").contains("(" + KOK + "/llms-full.txt)");
        // Faz 17.1: ilerleme tarayıcıda değil sunucuda (ADR-0017); çerezle eşleşir, 180 gün gelinmezse silinir.
        assertThat(t).doesNotContain("ilerleme tarayıcıda tutulur")
                .contains("İlerleme sunucuda saklanır").contains("çerez").contains("180 gün");
        assertThat(t.indexOf("## Program")).isLessThan(t.indexOf("## Kaynaklar"));
        for (Hafta h : icerik.haftalar()) {
            assertThat(t).containsPattern("\\n- \\[Hafta " + h.no() + ": [^\\]]+\\]\\(" + Pattern.quote(KOK + "/hafta/" + h.no()) + "\\): .+");
        }
        for (Kaynak k : icerik.kaynaklar()) {
            assertThat(t).contains("](" + KOK + "/kaynak/" + k.slug() + ")");
        }
        assertThat(t).contains("- [Hakkında](" + KOK + "/hakkinda)").contains("- [Gizlilik](" + KOK + "/gizlilik)");
    }

    @Test
    void llmsFullTumMetinleriTasirSvgsiz() throws Exception {
        MvcResult r = mvc.perform(get("/llms-full.txt")).andExpect(status().isOk()).andReturn();
        assertThat(r.getResponse().getContentType()).startsWith("text/plain");
        assertThat(r.getResponse().getCharacterEncoding()).isEqualToIgnoringCase("UTF-8");
        String t = r.getResponse().getContentAsString();
        assertThat(t).startsWith("# SokratAI").doesNotContain("```svg").doesNotContain("<svg");
        assertThat(t).contains("URL: " + KOK + "/hafta/12/gun/5").contains("Bugün ne öğreneceksin?");
        for (Kaynak k : icerik.kaynaklar()) {
            assertThat(t).contains("URL: " + KOK + "/kaynak/" + k.slug());
        }
        // ADR-0024: etkileşimli çitler ham çit/SVG olarak değil, adım metni ve olasılık tablosu olarak girer
        assertThat(t).doesNotContain("```sahne").doesNotContain("```sicaklik")
                .contains("Adım adım: Bir belge ve bir soru RAG hattında nasıl ilerler?")
                .contains("1. **Parçala (chunking):**")
                .contains("Sıcaklık oyun alanı: ").contains("kahve %");
    }

    /** ADR-0024: JS'siz gün sayfasında sahne tam (diyagram + numaralı adımlar), oyun alanı tablo olarak görünür. */
    @Test
    void jssizGunSayfasindaSahneVeOyunAlaniTamCizilir() throws Exception {
        String rag = mvc.perform(get("/hafta/8/gun/1")).andExpect(status().isOk()).andReturn().getResponse()
                .getContentAsString();
        assertThat(rag).contains("<figure class=\"sahne\" data-sahne=\"rag\" data-adim-sayisi=\"6\">")
                .contains("<g id=\"rag-adim-6\">").doesNotContain("language-sahne");
        String sicaklik = mvc.perform(get("/hafta/7/gun/3")).andExpect(status().isOk()).andReturn().getResponse()
                .getContentAsString();
        assertThat(sicaklik).contains("<table class=\"sicaklik-tablo\">").contains("<td>kahve</td>")
                .doesNotContain("language-sicaklik");
    }

    @Test
    void robotsAiBotlarinaAcikIzin() throws Exception {
        String t = mvc.perform(get("/robots.txt")).andReturn().getResponse().getContentAsString();
        assertThat(t).startsWith("User-agent: *\nAllow: /\n").doesNotContain("Disallow");
        for (String bot : List.of("GPTBot", "OAI-SearchBot", "ClaudeBot", "Claude-SearchBot", "PerplexityBot",
                "Google-Extended", "Bingbot", "Applebot")) {
            assertThat(t).contains("User-agent: " + bot + "\nAllow: /\n");
        }
        assertThat(t).contains("Sitemap: " + KOK + "/sitemap.xml");
    }

    @Test
    void anaSayfaDersIcerigineBaglanirNoscriptTasir() throws Exception {
        String html = mvc.perform(get("/")).andReturn().getResponse().getContentAsString();
        assertThat(html).contains("<a class=\"btn btn-ikincil ders-icerik-bag\" href=\"/dersler\">")
                .contains("<noscript>").containsPattern("(?s)<noscript>.*href=\"/dersler\".*</noscript>");
    }

    /** Derin bağlantı (?hafta=N&gun=G) yalnız tam sayı kabul eder ve değeri DOM'a metin olarak yazmaz. */
    @Test
    void appJsDerinBagYalnizTamSayi() throws Exception {
        String app = new org.springframework.core.io.ClassPathResource("static/app.js")
                .getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
        int bas = app.indexOf("function derinBag()");
        assertThat(bas).isPositive();
        String islev = app.substring(bas, app.indexOf("\n}\n", bas));
        assertThat(islev).contains("/^[0-9]{1,2}$/.test(h)").contains("/^[0-9]{1,2}$/.test(g)")
                .contains("durum.ozetler.some((o) => o.no === hafta)").doesNotContain("innerHTML");
        assertThat(app).contains("const bag = derinBag();");
    }

    /** Repo-göreli bağlantılar sitede kırık kalmaz: kaynak→kaynak {@code /kaynak/x}, diğerleri GitHub; ölçüm yoksa betik yok. */
    @Test
    void sayfalardaGoreliBaglantiVeBetikYok() throws Exception {
        List<String> yollar = tumYollar();
        Pattern goreli = Pattern.compile("href=\"(?!https?://|/|#)[^\"]*\"");
        for (String yol : yollar) {
            String html = sayfa(yol).getResponse().getContentAsString();
            Matcher m = goreli.matcher(html);
            boolean var = m.find();
            assertThat(var).as(yol + (var ? " → " + m.group() : "")).isFalse();
            assertThat(html).as(yol).doesNotContain("/s.js").contains("script-src 'none'");
        }
        String html = sayfa("/kaynak/model-ve-caba").getResponse().getContentAsString();
        assertThat(html).containsPattern("href=\"/kaynak/[a-z0-9-]+(#[^\"]*)?\"");
    }

    // ---------- Faz 17.4: SEO ve okuma deneyimi ----------

    /** Kaynak sayfasında tarih frontmatter'dan (dateModified + datePublished); güven sayfalarında dateModified. */
    @Test
    void jsonLdTarihleri() throws Exception {
        Kaynak k = icerik.kaynak("00-baslangic-kilavuzu").orElseThrow();
        JsonNode ld = jsonLd(sayfa("/kaynak/" + k.slug()).getResponse().getContentAsString());
        assertThat(ld.path("dateModified").asText()).isEqualTo(k.tarih()).isEqualTo("2026-07-15");
        assertThat(ld.path("datePublished").asText()).isEqualTo("2026-07-15");
        assertThat(jsonLd(sayfa("/hakkinda").getResponse().getContentAsString()).path("dateModified").asText())
                .isEqualTo("2026-12-02");
        for (String yol : List.of("/hafta/1", "/dersler")) {
            JsonNode d = jsonLd(sayfa(yol).getResponse().getContentAsString());
            assertThat(d.has("dateModified")).as(yol).isFalse();
        }
    }

    /** Her sayfada HTML sayfa yolunun (nav.acik-yol) birebir aynısı BreadcrumbList olarak JSON-LD'de. */
    @Test
    void breadcrumbListHtmlSayfaYoluylaAyni() throws Exception {
        Pattern adim = Pattern.compile("<li><a href=\"([^\"]+)\">([^<]+)</a></li>|<li aria-current=\"page\">([^<]+)</li>");
        for (String yol : tumYollar()) {
            String html = sayfa(yol).getResponse().getContentAsString();
            String nav = html.substring(html.indexOf("<nav class=\"acik-yol\""), html.indexOf("</nav>",
                    html.indexOf("<nav class=\"acik-yol\"")));
            List<String[]> beklenen = new java.util.ArrayList<>();
            Matcher m = adim.matcher(nav);
            while (m.find()) {
                beklenen.add(m.group(3) != null ? new String[]{m.group(3), yol} : new String[]{m.group(2), m.group(1)});
            }
            assertThat(beklenen).as(yol).hasSizeGreaterThanOrEqualTo(2);
            JsonNode bc = jsonLdHepsi(html).stream().filter(n -> "BreadcrumbList".equals(n.path("@type").asText()))
                    .findFirst().orElseThrow(() -> new AssertionError(yol + ": BreadcrumbList yok"));
            assertThat(bc.path("@context").asText()).isEqualTo("https://schema.org");
            JsonNode ogeler = bc.path("itemListElement");
            assertThat(ogeler.size()).as(yol).isEqualTo(beklenen.size());
            for (int i = 0; i < beklenen.size(); i++) {
                JsonNode o = ogeler.get(i);
                assertThat(o.path("@type").asText()).isEqualTo("ListItem");
                assertThat(o.path("position").asInt()).isEqualTo(i + 1);
                assertThat(AcikSayfa.kac(o.path("name").asText())).as(yol).isEqualTo(beklenen.get(i)[0]);
                assertThat(o.path("item").asText()).as(yol).isEqualTo(KOK + beklenen.get(i)[1].replace("&amp;", "&"));
            }
        }
    }

    /** Hiçbir sayfada başlık düzeyi atlanmaz (h1 → h3 yok); tek h1 en başta. */
    @Test
    void baslikDuzeyiAtlanmaz() throws Exception {
        Pattern baslik = Pattern.compile("<h([1-6])[ >]");
        for (String yol : tumYollar()) {
            String html = sayfa(yol).getResponse().getContentAsString();
            String ana = html.substring(html.indexOf("<main"), html.indexOf("</main>"));
            Matcher m = baslik.matcher(ana);
            int onceki = 0;
            int h1 = 0;
            while (m.find()) {
                int d = Integer.parseInt(m.group(1));
                if (d == 1) {
                    h1++;
                }
                assertThat(d).as(yol + ": h" + onceki + " → h" + d + " atlaması").isLessThanOrEqualTo(onceki + 1);
                onceki = d;
            }
            assertThat(h1).as(yol + ": tek h1").isEqualTo(1);
        }
    }

    /** Kaynak sayfası: tahmini okuma süresi + başlıklardan içindekiler; her bağlantının hedefi sayfada, kimlikler benzersiz. */
    @Test
    void kaynakSayfasiOkumaSuresiVeIcindekilerTasir() throws Exception {
        for (Kaynak k : icerik.kaynaklar()) {
            String html = sayfa("/kaynak/" + k.slug()).getResponse().getContentAsString();
            assertThat(html).as(k.slug()).containsPattern("<p class=\"okuma-sure[^\"]*\">Tahmini okuma: [0-9]+ dk</p>");
            Matcher kim = Pattern.compile(" id=\"(b-[a-z0-9-]+)\"").matcher(html);
            Set<String> kimlikler = new HashSet<>();
            while (kim.find()) {
                assertThat(kimlikler.add(kim.group(1))).as(k.slug() + " yinelenen kimlik " + kim.group(1)).isTrue();
            }
            Matcher bag = Pattern.compile("href=\"#(b-[a-z0-9-]+)\"").matcher(html);
            int bagSayisi = 0;
            while (bag.find()) {
                bagSayisi++;
                assertThat(kimlikler).as(k.slug()).contains(bag.group(1));
            }
            if (bagSayisi > 0) {
                assertThat(html).as(k.slug()).contains("<details class=\"icindekiler\">")
                        .contains("<summary>İçindekiler</summary>").contains("<nav aria-label=\"İçindekiler\">");
            }
        }
        String kilavuz = sayfa("/kaynak/00-baslangic-kilavuzu").getResponse().getContentAsString();
        assertThat(kilavuz).contains("<a href=\"#b-yol-haritasi-12-hafta-6-faz\">Yol haritası: 12 hafta, 6 faz</a>")
                .contains("<h2 id=\"b-yol-haritasi-12-hafta-6-faz\">")
                .contains("<h2 id=\"b-bu-metin-ne-anlatiyor\">Bu metin ne anlatıyor?</h2>");
        // içindekiler metnin ÖNÜNDE
        assertThat(kilavuz.indexOf("<details class=\"icindekiler\">")).isLessThan(kilavuz.indexOf("<div class=\"oku-metin\">"));
    }

    /** /dersler ve llms.txt Prompt Atölyesi'ne uygulamadaki derin bağla bağlanır (?alan=atolye). */
    @Test
    void derslerPromptAtolyesineBaglanir() throws Exception {
        assertThat(sayfa("/dersler").getResponse().getContentAsString()).contains("href=\"/?alan=atolye\"")
                .contains("Prompt Atölyesi");
        assertThat(mvc.perform(get("/llms.txt")).andReturn().getResponse().getContentAsString())
                .contains("[Prompt Atölyesi](" + KOK + "/?alan=atolye)");
    }

    // ---------- Faz 16: Mimarın Kütüphanesi ----------

    /**
     * {@code /kutuphane}: JS'siz dizin. Grup sırası katalogdan ({@code content/kutuphane.md}) okunur, başlık sabit
     * değildir; her grup çapalı bir h2, üyeler kanonik {@code /kaynak/<slug>} adresine bağlanır.
     */
    @Test
    void kutuphaneSayfasiGruplariKatalogSirasiylaListeler() throws Exception {
        List<KutuphaneBolumu> bolumler = kutuphane.kutuphane().bolumler();
        assertThat(bolumler).hasSizeGreaterThanOrEqualTo(5);
        String html = sayfa("/kutuphane").getResponse().getContentAsString();
        assertThat(html).contains("<title>Mimarın Kütüphanesi | SokratAI</title>")
                .contains("<link rel=\"canonical\" href=\"" + KOK + "/kutuphane\">")
                .contains("<h1>Mimarın Kütüphanesi</h1>")
                .contains("<li aria-current=\"page\">Mimarın Kütüphanesi</li>")
                .contains("script-src 'none'")
                .containsPattern("<meta name=\"description\" content=\"[^\"]{40,160}\">");
        int onceki = -1;
        int uyeSayisi = 0;
        for (KutuphaneBolumu b : bolumler) {
            String bas = "<h2 id=\"" + b.kod() + "\">" + AcikSayfa.kac(b.ad()) + "</h2>";
            int yer = html.indexOf(bas);
            assertThat(yer).as(b.kod() + " başlığı").isGreaterThan(onceki);
            onceki = yer;
            int uyeOnceki = yer;
            for (Kaynak k : b.kaynaklar()) {
                int u = html.indexOf("<a href=\"/kaynak/" + k.slug() + "\">", uyeOnceki);
                assertThat(u).as(b.kod() + " / " + k.slug() + " sırası").isGreaterThan(uyeOnceki);
                uyeOnceki = u;
                uyeSayisi++;
            }
        }
        // AI'a özgü ya da haftaya bağlı metinler kütüphanede değil
        assertThat(html).doesNotContain("href=\"/kaynak/llm-uygulama-guvenligi\"")
                .doesNotContainPattern("href=\"/kaynak/hafta[0-9]{2}-");
        JsonNode ld = jsonLd(html);
        assertThat(ld.path("@type").asText()).isEqualTo("CollectionPage");
        assertThat(ld.path("url").asText()).isEqualTo(KOK + "/kutuphane");
        assertThat(ld.path("inLanguage").asText()).isEqualTo("tr");
        assertThat(ld.path("hasPart").size()).isEqualTo(uyeSayisi);
        assertThat(ld.path("hasPart").get(0).path("url").asText()).startsWith(KOK + "/kaynak/");
    }

    /** İçerik (16.1): beş grup ve planın ilk üyeleri; metin haftasında da görünür (çoklu üyelik). */
    @Test
    void kutuphaneKataloguVeIlkUyeler() throws Exception {
        assertThat(kutuphane.kutuphane().bolumler()).extracting(KutuphaneBolumu::kod)
                .startsWith("temeller", "mimari-stiller", "veri-dagitik", "teslimat-isletim", "guvenlik");
        java.util.Map<String, String> beklenen = new java.util.LinkedHashMap<>();
        for (String s : List.of("temel-solid", "temel-clean-code", "temel-design-patterns", "temel-developer-testing",
                "test-kalitesi-ai-cagi", "terim-sozlugu", "bicimsel-dogrulama")) {
            beklenen.put(s, "temeller");
        }
        for (String s : List.of("mikroservis-monolit-hatalar", "api-tasarim-grpc", "api-sozlesme-once",
                "ddd-stratejik-tasarim")) {
            beklenen.put(s, "mimari-stiller");
        }
        beklenen.put("system-design-interview", "veri-dagitik");
        beklenen.put("teslimat-hatti-gozlemlenebilirlik", "teslimat-isletim");
        beklenen.put("cloud-saglayici-turu", "teslimat-isletim");
        beklenen.put("temel-secure-coding", "guvenlik");
        beklenen.put("tehdit-modelleme-stride", "guvenlik");
        beklenen.forEach((slug, grup) -> assertThat(icerik.kaynak(slug).orElseThrow().kutuphane()).as(slug)
                .isEqualTo(grup));
        assertThat(icerik.kaynak("llm-uygulama-guvenligi").orElseThrow().kutuphane()).isEmpty();
        // üyelik etiketleri değiştirmez: temel-solid 5. haftanın sayfasında da listelenir
        assertThat(sayfa("/hafta/5").getResponse().getContentAsString()).contains("href=\"/kaynak/temel-solid\"");
    }

    /** /dersler, alt bilgi ve üye kaynak sayfası kütüphaneye bağlanır; üye olmayan kaynakta bağlantı yok. */
    @Test
    void kutuphaneBaglantilari() throws Exception {
        String dersler = sayfa("/dersler").getResponse().getContentAsString();
        assertThat(dersler).contains("<h2>Mimarın Kütüphanesi</h2>").contains("<a class=\"btn\" href=\"/kutuphane\">")
                .contains("<a href=\"/kutuphane\">Mimarın Kütüphanesi</a>"); // alt bilgi
        String ad = kutuphane.grup("temeller").orElseThrow().ad();
        assertThat(sayfa("/kaynak/temel-solid").getResponse().getContentAsString())
                .contains("<a href=\"/kutuphane#temeller\">Mimarın Kütüphanesi: " + AcikSayfa.kac(ad) + "</a>");
        assertThat(sayfa("/kaynak/00-baslangic-kilavuzu").getResponse().getContentAsString())
                .doesNotContain("href=\"/kutuphane#");
    }

    /** llms.txt dizine bağlanır; llms-full yalnız dizini ekler, metin gövdelerini ikinci kez yazmaz. */
    @Test
    void llmsKutuphaneDizini() throws Exception {
        String llms = mvc.perform(get("/llms.txt")).andReturn().getResponse().getContentAsString();
        assertThat(llms).contains("- [Mimarın Kütüphanesi](" + KOK + "/kutuphane): ");
        String full = mvc.perform(get("/llms-full.txt")).andReturn().getResponse().getContentAsString();
        assertThat(full).contains("\n# Mimarın Kütüphanesi\n").contains("URL: " + KOK + "/kutuphane\n");
        for (KutuphaneBolumu b : kutuphane.kutuphane().bolumler()) {
            assertThat(full).contains("\n## " + b.ad() + "\n");
            for (Kaynak k : b.kaynaklar()) {
                assertThat(full).contains("- [" + k.baslik().replace("[", "\\[").replace("]", "\\]") + "]("
                        + KOK + "/kaynak/" + k.slug() + ")");
                assertThat(full.split(Pattern.quote("URL: " + KOK + "/kaynak/" + k.slug() + "\n"), -1))
                        .as(k.slug() + " gövdesi bir kez").hasSize(2);
            }
        }
        assertThat(full.indexOf("# Kaynak metinleri")).isLessThan(full.indexOf("# Mimarın Kütüphanesi"));
    }

    /** {@code GET /api/kutuphane}: SPA'nın kullandığı JSON; sıra sunucudaki kütüphaneyle aynı, gövde taşımaz. */
    @Test
    void apiKutuphaneJson() throws Exception {
        String json = mvc.perform(get("/api/kutuphane")).andExpect(status().isOk()).andReturn().getResponse()
                .getContentAsString();
        JsonNode k = JSON.readTree(json);
        assertThat(k.path("baslik").asText()).isEqualTo("Mimarın Kütüphanesi");
        List<KutuphaneBolumu> bolumler = kutuphane.kutuphane().bolumler();
        assertThat(k.path("bolumler").size()).isEqualTo(bolumler.size());
        for (int i = 0; i < bolumler.size(); i++) {
            JsonNode b = k.path("bolumler").get(i);
            assertThat(b.path("kod").asText()).isEqualTo(bolumler.get(i).kod());
            assertThat(b.path("ad").asText()).isEqualTo(bolumler.get(i).ad());
            assertThat(b.path("kaynaklar").size()).isEqualTo(bolumler.get(i).kaynaklar().size());
            assertThat(b.path("kaynaklar").get(0).path("govde").isNull()).isTrue();
            assertThat(b.path("kaynaklar").get(0).path("kutuphane").asText()).isEqualTo(bolumler.get(i).kod());
        }
        assertThat(json).doesNotContain("mulakat");
    }

    // ---------- Faz 25 (ADR-0026): Yazılım Temelleri ----------

    /** Dizin: başlık, giriş, her alan ve her konu bağlantısı; /dersler'deki kapı ve bölüm /temeller'e bağlanır. */
    @Test
    void temellerDiziniAlanlariVeKonulariListeler() throws Exception {
        String html = sayfa("/temeller").getResponse().getContentAsString();
        assertThat(html).contains("<h1>Yazılım Temelleri</h1>").contains("<title>Yazılım Temelleri | SokratAI</title>")
                .contains("<link rel=\"canonical\" href=\"" + KOK + "/temeller\">");
        for (MulakatAlan a : icerik.temelAlanlari()) {
            assertThat(html).contains("href=\"/temeller/" + a.slug() + "\"");
            for (MulakatKonu k : a.konular()) {
                assertThat(html).contains("href=\"/temeller/" + a.slug() + "/" + k.slug() + "\"");
            }
            String alan = sayfa("/temeller/" + a.slug()).getResponse().getContentAsString();
            assertThat(alan).contains("<h1>" + AcikSayfa.kac(a.baslik()) + "</h1>");
            a.konular().forEach(k -> assertThat(alan).contains(AcikSayfa.kac(k.baslik())));
        }
        assertThat(jsonLd(html).path("@type").asText()).isEqualTo("Course");
        String dersler = sayfa("/dersler").getResponse().getContentAsString();
        String kapilar = dersler.substring(dersler.indexOf("acik-kapilar"), dersler.indexOf("</section>"));
        assertThat(kapilar).contains("<a href=\"/temeller\">Yazılım Temelleri</a>");
        assertThat(dersler).contains("<h2>Yazılım Temelleri</h2>");
    }

    /**
     * Konu sayfası: anlatım (diyagramlar canlı SVG) + her soru için A-D şık listesi ve {@code <details>} içinde doğru
     * harf ve açıklama; sorular içerikteki sırayla. Doğru cevap {@code <details>} dışında hiç geçmez.
     */
    @Test
    void temelKonuSayfasiSorulariVeCevaplariDetailsIcindeTasir() throws Exception {
        Pattern dogru = Pattern.compile("<details class=\"temel-cevap\"><summary>Cevabı göster</summary>\n"
                + "<p><strong>Doğru cevap: ([A-D])</strong></p>");
        int svgli = 0;
        for (MulakatAlan a : icerik.temelAlanlari()) {
            for (MulakatKonu k : a.konular()) {
                String yol = "/temeller/" + a.slug() + "/" + k.slug();
                String html = sayfa(yol).getResponse().getContentAsString();
                assertThat(html).as(yol).contains("<h1>" + AcikSayfa.kac(k.baslik()) + "</h1>")
                        .contains("<h2 id=\"temel-sorular\">Sorular</h2>").doesNotContain("```")
                        .doesNotContain("href=\"/mulakat").doesNotContain("/api/mulakat");
                Matcher m = dogru.matcher(html);
                List<String> harfler = new java.util.ArrayList<>();
                while (m.find()) {
                    harfler.add(m.group(1));
                }
                assertThat(harfler).as(yol).containsExactlyElementsOf(k.sorular().stream()
                        .map(s -> String.valueOf("ABCD".charAt(s.dogruIndex()))).toList());
                assertThat(html.split("<ol class=\"temel-siklar\" type=\"A\">", -1)).as(yol)
                        .hasSize(k.sorular().size() + 1);
                // cevap yalnız details içinde: details'ler çıkarılınca "Doğru cevap" kalmaz
                assertThat(html.replaceAll("(?s)<details class=\"temel-cevap\">.*?</details>", "")).as(yol)
                        .doesNotContain("Doğru cevap");
                if (k.sorular().stream().anyMatch(s -> s.siklar().stream().anyMatch(x -> !x.aiNot().isBlank()))) {
                    assertThat(html).as(yol).contains("<ul class=\"temel-notlar\">").contains("🤖");
                }
                if (k.konuAnlatimi().contains("```svg")) {
                    assertThat(html).as(yol).contains("<svg").doesNotContain("&lt;svg");
                    svgli++;
                }
            }
        }
        assertThat(svgli).as("diyagramlı konu var (test anlamlı)").isPositive();
        MulakatAlan ilk = icerik.temelAlanlari().get(0);
        String ilkKonu = sayfa("/temeller/" + ilk.slug() + "/" + ilk.konular().get(0).slug()).getResponse()
                .getContentAsString();
        MulakatKonu ikinci = ilk.konular().get(1);
        assertThat(ilkKonu).doesNotContain("rel=\"prev\"")
                .contains("<a rel=\"next\" href=\"/temeller/" + ilk.slug() + "/" + ikinci.slug() + "\">");
        MulakatSoru s = ilk.konular().get(0).sorular().get(0);
        assertThat(ilkKonu).contains("Doğru cevap: " + "ABCD".charAt(s.dogruIndex()));
    }

    /** Temeller salt okunur: yalnız GET/HEAD; POST (CSRF token'lı da olsa) sayfa döndürmez ve çerezsiz yol HEAD'de de çerezsiz. */
    @Test
    void temellerYalnizOkunur() throws Exception {
        for (String yol : List.of("/temeller", "/temeller/spring-boot", "/temeller/spring-boot/spring-ioc-di")) {
            mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post(yol))
                    .andExpect(status().isForbidden());
            mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post(yol)
                            .with(tr.velzon.aiogretmen.config.SiteCsrfTestYardimcisi.xsrf()))
                    .andExpect(status().isMethodNotAllowed());
            MvcResult bas = mvc.perform(head(yol)).andExpect(status().isOk()).andReturn();
            assertThat(bas.getResponse().getHeaders("Set-Cookie")).as(yol).isEmpty();
        }
    }

    /**
     * Faz 25.6: uygulama içi görünümün verisi. {@code GET /api/temeller} JS'siz dizinle aynı alanlar ve konular
     * (gövdesiz); konu ucu anlatımı ve soruları güvenli HTML olarak verir. Bilinmeyen, biçimsiz ya da mülakatta kalan
     * konu 404 (kapalı içerik bu uçtan okunamaz). JS'siz sayfalar uygulama görünümüne derin bağ verir.
     */
    @Test
    void temellerApiUygulamaGorunumunuBesler() throws Exception {
        JsonNode alanlar = JSON.readTree(mvc.perform(get("/api/temeller")).andExpect(status().isOk()).andReturn()
                .getResponse().getContentAsString());
        assertThat(alanlar.size()).isEqualTo(icerik.temelAlanlari().size());
        for (int i = 0; i < alanlar.size(); i++) {
            MulakatAlan a = icerik.temelAlanlari().get(i);
            assertThat(alanlar.get(i).path("slug").asText()).isEqualTo(a.slug());
            assertThat(alanlar.get(i).path("konular").size()).isEqualTo(a.konular().size());
            assertThat(alanlar.get(i).path("konular").get(0).has("dersHtml")).as("özet gövdesiz").isFalse();
        }
        JsonNode konu = JSON.readTree(mvc.perform(get("/api/temeller/spring-boot/spring-ioc-di"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
        assertThat(konu.path("dersHtml").asText()).contains("<svg").doesNotContain("<script");
        JsonNode soru = konu.path("sorular").get(0);
        assertThat(soru.path("siklarHtml").size()).isEqualTo(4);
        assertThat(soru.path("dogruIndex").asInt()).isBetween(0, 3);
        assertThat(soru.path("aciklamaHtml").asText()).isNotBlank();
        for (String yol : List.of("/api/temeller/spring-boot/yok", "/api/temeller/yok/spring-ioc-di",
                "/api/temeller/temel-java/online-kodlama-testleri", "/api/temeller/Spring-Boot/spring-ioc-di")) {
            mvc.perform(get(yol)).andExpect(status().isNotFound());
        }
        assertThat(sayfa("/temeller").getResponse().getContentAsString()).contains("href=\"/?alan=temeller\"");
        assertThat(sayfa("/temeller/spring-boot").getResponse().getContentAsString())
                .contains("href=\"/?alan=temeller&amp;bolum=spring-boot\"");
        assertThat(sayfa("/temeller/spring-boot/spring-ioc-di").getResponse().getContentAsString())
                .contains("href=\"/?alan=temeller&amp;bolum=spring-boot&amp;konu=spring-ioc-di\"");
    }

    /** llms.txt dizin + her konu bağlantısı; llms-full.txt anlatım (diyagramsız) + sorular ve doğru cevaplar. */
    @Test
    void llmsTemelleriTasir() throws Exception {
        String t = mvc.perform(get("/llms.txt")).andExpect(status().isOk()).andReturn().getResponse()
                .getContentAsString();
        String full = mvc.perform(get("/llms-full.txt")).andExpect(status().isOk()).andReturn().getResponse()
                .getContentAsString();
        assertThat(t).contains("- [Yazılım Temelleri](" + KOK + "/temeller): ")
                .contains("\n## Yazılım Temelleri\n");
        assertThat(full).contains("\n# Yazılım Temelleri\n\nURL: " + KOK + "/temeller\n");
        for (MulakatAlan a : icerik.temelAlanlari()) {
            for (MulakatKonu k : a.konular()) {
                assertThat(t).contains("](" + KOK + "/temeller/" + a.slug() + "/" + k.slug() + ")");
                assertThat(full).contains("URL: " + KOK + "/temeller/" + a.slug() + "/" + k.slug());
            }
        }
        assertThat(full).contains("   Doğru cevap: ").doesNotContain("```svg");
    }
}
