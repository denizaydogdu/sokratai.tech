package tr.velzon.aiogretmen.web;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import tr.velzon.aiogretmen.config.ZiyaretciCerezi;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/**
 * Faz 19 (ADR-0022): sitede "Yaz" görevinin cevabı sunucuda, ziyaretçi kimliğine bağlı saklanır; kendi anahtarı olan
 * ziyaretçi cevabını AI'a değerlendirtebilir. OpenRouter yerine yerel sahte HTTP sunucusu (yeni bağımlılık yok).
 *
 * <p>Sunucu anahtarı BİLEREK dolu verilir: değerlendirme yalnız ziyaretçinin {@code X-OpenRouter-Anahtar} başlığıyla
 * çalışır, sunucu anahtarı hiçbir istekte görünmez. Hız sınırları bu sınıfta küçük tutulur (değerlendirme 2/dk,
 * cevap kaydı 3/dk; ziyaretçi başına); her test kendi IP'sini ve çerezini kullanır.
 */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:sitegorevcevap;DB_CLOSE_DELAY=-1",
        "spring.ai.openai.api-key=" + SiteGorevCevapTest.SUNUCU_ANAHTARI,
        "app.ai.model.guclu=guclu-test",
        "app.ai.model.hizli=hizli-test",
        "app.rapor-dir=target/test-raporlar-sitegorevcevap",
        "APP_SITE_HIZ_DEGERLENDIRME_DAKIKA=2", // ortam adı → application-site.yml → app.site.hiz.*
        "APP_SITE_HIZ_CEVAP_DAKIKA=3"
})
@ActiveProfiles("site")
@AutoConfigureMockMvc
@ExtendWith(OutputCaptureExtension.class)
class SiteGorevCevapTest {

    static final String SUNUCU_ANAHTARI = "sk-or-v1-test-sunucu-asla-kullanilmaz";
    private static final String ANAHTAR = "sk-or-v1-test-ziyaretci-gorev-aaaa";
    /** Hafta 1, gün 1, görev 1: "Kendi cümlelerinle 5 maddede 'benim yeni rolüm ne?' yaz" (yaz görevi). */
    private static final String GOREV_PARCASI = "Kendi cümlelerinle 5 maddede";
    private static final ObjectMapper JSON = new ObjectMapper();

    record Giden(String yetki, String govde) {
    }

    static final ConcurrentLinkedQueue<Giden> GIDENLER = new ConcurrentLinkedQueue<>();
    static volatile int durum = 200;
    static final HttpServer SUNUCU;
    static final ExecutorService SUNUCU_HAVUZU = Executors.newCachedThreadPool();
    static final Path HAFIZA;

    static {
        try {
            HAFIZA = Files.createTempDirectory("sitegorevcevap-hafiza");
            SUNUCU = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
        SUNUCU.setExecutor(SUNUCU_HAVUZU);
        SUNUCU.createContext("/", SiteGorevCevapTest::cevapla);
        SUNUCU.start();
    }

    @DynamicPropertySource
    static void ozellikler(DynamicPropertyRegistry r) {
        r.add("spring.ai.openai.base-url", () -> "http://127.0.0.1:" + SUNUCU.getAddress().getPort());
        r.add("app.hafiza-dir", HAFIZA::toString);
    }

    @AfterAll
    static void kapat() {
        SUNUCU.stop(0);
        SUNUCU_HAVUZU.shutdownNow();
    }

    private static void cevapla(HttpExchange x) throws IOException {
        String govde;
        try (InputStream in = x.getRequestBody()) {
            govde = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
        String yetki = x.getRequestHeaders().getFirst("Authorization");
        GIDENLER.add(new Giden(yetki, govde));
        int kod = durum;
        byte[] cevap;
        if (kod != 200) {
            cevap = ("{\"error\":{\"message\":\"User not found: " + yetki + "\",\"code\":" + kod + "}}")
                    .getBytes(StandardCharsets.UTF_8);
        } else {
            String icerik = govde.contains("hizli-test")
                    ? JSON.writeValueAsString(Map.of("ogrenci_profili", "# Öğrenci profili\nRol yazdı.",
                            "hafta_notlari", "- rol görevi"))
                    : JSON.writeValueAsString(Map.of("puan", 77, "ozet", "Yerinde bir cevap.",
                            "dogru_noktalar", List.of("rol net"), "eksikler", List.of("örnek az"),
                            "yanlis_anlamalar", List.of(), "sonraki_adim", "bir örnek ekle"));
            cevap = JSON.writeValueAsBytes(Map.of(
                    "id", "gen-1", "object", "chat.completion", "created", 1, "model", "saglayici-model",
                    "choices", List.of(Map.of("index", 0, "finish_reason", "stop",
                            "message", Map.of("role", "assistant", "content", icerik))),
                    "usage", Map.of("prompt_tokens", 7, "completion_tokens", 3, "total_tokens", 10)));
        }
        x.getResponseHeaders().add("Content-Type", "application/json");
        x.sendResponseHeaders(kod, cevap.length);
        try (OutputStream out = x.getResponseBody()) {
            out.write(cevap);
        }
    }

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcTemplate jdbc;

    @BeforeEach
    void sifirla() {
        GIDENLER.clear();
        durum = 200;
    }

    // ---------- yardımcılar ----------

    private static MockHttpServletRequestBuilder istemci(MockHttpServletRequestBuilder b, String ip, String cerez) {
        return b.with(r -> {
            r.setRemoteAddr(ip);
            return r;
        }).cookie(new Cookie(ZiyaretciCerezi.AD, cerez));
    }

    private static String govde(int gorevIndex, String icerik) throws IOException {
        return JSON.writeValueAsString(Map.of("hafta", 1, "gun", 1, "gorevIndex", gorevIndex, "icerik", icerik));
    }

    private MvcResult kaydet(String ip, String cerez, String json) throws Exception {
        return mvc.perform(istemci(post("/api/gorev/cevap"), ip, cerez).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(json)).andReturn();
    }

    private MvcResult degerlendir(String ip, String cerez, String anahtar, String json) throws Exception {
        var istek = istemci(post("/api/gorev/cevap/degerlendir"), ip, cerez).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(json);
        if (anahtar != null) {
            istek.header("X-OpenRouter-Anahtar", anahtar);
        }
        return mvc.perform(istek).andReturn();
    }

    private JsonNode oku(String ip, String cerez, int gorevIndex) throws Exception {
        MvcResult r = mvc.perform(istemci(get("/api/gorev/cevap/1/1/" + gorevIndex), ip, cerez)).andReturn();
        assertThat(r.getResponse().getStatus()).isEqualTo(200);
        return JSON.readTree(r.getResponse().getContentAsString(StandardCharsets.UTF_8));
    }

    private int gonderimSatiri(String cerez) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM gonderim WHERE kullanici_id = ?", Integer.class, "z-" + cerez);
    }

    private boolean gorevTamam(String cerez, int gorevIndex) {
        List<Boolean> l = jdbc.queryForList("SELECT tamamlandi FROM gorev_ilerleme WHERE kullanici_id = ? AND hafta = 1 "
                + "AND gun = 1 AND gorev_index = ?", Boolean.class, "z-" + cerez, gorevIndex);
        return !l.isEmpty() && l.get(0);
    }

    // ---------- kaydet ve oku ----------

    @Test
    void cevapKaydedilirGorevTamamlanirVeGeriOkunur() throws Exception {
        String cerez = "KKKKKKKKKKKKKKKKKKKKKa";
        assertThat(oku("10.19.0.1", cerez, 1).get("kayitli").asBoolean()).isFalse();

        MvcResult r = kaydet("10.19.0.1", cerez, govde(1, "1. Ortamı tasarlarım.\n2. Niyeti yazarım."));
        assertThat(r.getResponse().getStatus()).isEqualTo(200);
        assertThat(r.getResponse().getContentAsString()).contains("\"tamamlandi\":true");
        assertThat(gorevTamam(cerez, 1)).isTrue();

        JsonNode okunan = oku("10.19.0.1", cerez, 1);
        assertThat(okunan.get("kayitli").asBoolean()).isTrue();
        assertThat(okunan.get("icerik").asText()).isEqualTo("1. Ortamı tasarlarım.\n2. Niyeti yazarım.");
        assertThat(okunan.has("degerlendirme")).isFalse();

        // yeniden kaydetmek aynı satırı günceller (görev başına tek satır), son metin okunur
        assertThat(kaydet("10.19.0.1", cerez, govde(1, "yeni metin")).getResponse().getStatus()).isEqualTo(200);
        assertThat(oku("10.19.0.1", cerez, 1).get("icerik").asText()).isEqualTo("yeni metin");
        assertThat(gonderimSatiri(cerez)).isEqualTo(1);
        assertThat(GIDENLER).as("kaydetmek AI çağırmaz").isEmpty();
    }

    @Test
    void sahiplikYalnizCerezdenGelir() throws Exception {
        String a = "LLLLLLLLLLLLLLLLLLLLLa";
        String b = "LLLLLLLLLLLLLLLLLLLLLb";
        assertThat(kaydet("10.19.0.2", a, govde(1, "A'nın cevabı")).getResponse().getStatus()).isEqualTo(200);

        assertThat(oku("10.19.0.3", b, 1).get("kayitli").asBoolean()).as("B, A'nın cevabını göremez").isFalse();

        // gövdeye başkasının kimliği konsa da yok sayılır: kimlik yalnız çerezden
        String sahte = JSON.writeValueAsString(Map.of("hafta", 1, "gun", 1, "gorevIndex", 1,
                "icerik", "B'nin cevabı", "kullaniciId", "z-" + a));
        assertThat(kaydet("10.19.0.3", b, sahte).getResponse().getStatus()).isEqualTo(200);

        assertThat(oku("10.19.0.2", a, 1).get("icerik").asText()).isEqualTo("A'nın cevabı");
        assertThat(oku("10.19.0.3", b, 1).get("icerik").asText()).isEqualTo("B'nin cevabı");
        assertThat(gonderimSatiri(a)).isEqualTo(1);
        assertThat(gonderimSatiri(b)).isEqualTo(1);
        assertThat(gorevTamam(b, 1)).isTrue();
    }

    @Test
    void girdiSiniriVeBosCevap400() throws Exception {
        String cerez = "MMMMMMMMMMMMMMMMMMMMMa";
        MvcResult uzun = kaydet("10.19.0.4", cerez, govde(1, "x".repeat(GirdiSiniri.MAX_GIRDI + 1)));
        assertThat(uzun.getResponse().getStatus()).isEqualTo(400);
        assertThat(uzun.getResponse().getContentAsString(StandardCharsets.UTF_8)).contains("çok uzun");

        assertThat(kaydet("10.19.0.4", cerez, govde(1, "   ")).getResponse().getStatus()).isEqualTo(400);
        assertThat(kaydet("10.19.0.4", cerez, "{\"hafta\":1,\"gun\":1,\"icerik\":\"x\"}").getResponse().getStatus())
                .as("görev konumu zorunlu").isEqualTo(400);

        MvcResult uzunDeg = degerlendir("10.19.0.4", cerez, ANAHTAR, govde(1, "x".repeat(GirdiSiniri.MAX_GIRDI + 1)));
        assertThat(uzunDeg.getResponse().getStatus()).isEqualTo(400);
        assertThat(GIDENLER).isEmpty();
        assertThat(gonderimSatiri(cerez)).isZero();
        assertThat(gorevTamam(cerez, 1)).isFalse();
    }

    @Test
    void mufredattaOlmayanGorev404() throws Exception {
        String cerez = "NNNNNNNNNNNNNNNNNNNNNa";
        assertThat(kaydet("10.19.0.5", cerez, govde(99, "metin")).getResponse().getStatus()).isEqualTo(404);
        assertThat(degerlendir("10.19.0.5", cerez, ANAHTAR, govde(99, "metin")).getResponse().getStatus())
                .isEqualTo(404);
        assertThat(gonderimSatiri(cerez)).isZero();
        assertThat(GIDENLER).isEmpty();
    }

    @Test
    void csrfOlmadan403() throws Exception {
        String cerez = "OOOOOOOOOOOOOOOOOOOOOa";
        MvcResult r = mvc.perform(istemci(post("/api/gorev/cevap"), "10.19.0.6", cerez)
                .contentType(MediaType.APPLICATION_JSON).content(govde(1, "metin"))).andReturn();
        assertThat(r.getResponse().getStatus()).isEqualTo(403);
        assertThat(gonderimSatiri(cerez)).isZero();
    }

    @Test
    void sifirlaKayitliCevaplariSiler() throws Exception {
        String cerez = "PPPPPPPPPPPPPPPPPPPPPa";
        assertThat(kaydet("10.19.0.7", cerez, govde(1, "silinecek")).getResponse().getStatus()).isEqualTo(200);
        assertThat(gonderimSatiri(cerez)).isEqualTo(1);

        MvcResult r = mvc.perform(istemci(post("/api/sifirla"), "10.19.0.7", cerez).with(csrf())).andReturn();
        assertThat(r.getResponse().getStatus()).isEqualTo(200);

        assertThat(gonderimSatiri(cerez)).isZero();
        assertThat(oku("10.19.0.7", cerez, 1).get("kayitli").asBoolean()).isFalse();
    }

    @Test
    void cevapKaydiHizSiniri429() throws Exception {
        String cerez = "QQQQQQQQQQQQQQQQQQQQQa";
        for (int i = 1; i <= 3; i++) {
            assertThat(kaydet("10.19.0.8", cerez, govde(1, "deneme " + i)).getResponse().getStatus()).as("kayıt " + i)
                    .isEqualTo(200);
        }
        MvcResult r = kaydet("10.19.0.8", cerez, govde(1, "fazla"));
        assertThat(r.getResponse().getStatus()).isEqualTo(429);
        assertThat(r.getResponse().getHeader("Retry-After")).isNotNull();
        assertThat(oku("10.19.0.8", cerez, 1).get("icerik").asText()).isEqualTo("deneme 3");
        // başka bir ziyaretçi aynı IP'den etkilenmez (kova ziyaretçi başına)
        assertThat(kaydet("10.19.0.8", "QQQQQQQQQQQQQQQQQQQQQb", govde(1, "başka")).getResponse().getStatus())
                .isEqualTo(200);
    }

    // ---------- değerlendirme (yalnız ziyaretçi anahtarıyla) ----------

    @Test
    void degerlendirmeZiyaretciAnahtariylaYapilirSunucuAnahtariHicKullanilmaz(CapturedOutput cikti) throws Exception {
        String cerez = "RRRRRRRRRRRRRRRRRRRRRa";
        MvcResult r = degerlendir("10.19.0.9", cerez, ANAHTAR, govde(1, "1. Ortamı tasarlarım."));

        assertThat(r.getResponse().getStatus()).isEqualTo(200);
        JsonNode yanit = JSON.readTree(r.getResponse().getContentAsString(StandardCharsets.UTF_8));
        assertThat(yanit.at("/degerlendirme/puan").asInt()).isEqualTo(77);
        assertThat(yanit.get("tamamlandi").asBoolean()).isTrue();
        assertThat(r.getResponse().getContentAsString()).doesNotContain(ANAHTAR);

        assertThat(GIDENLER).isNotEmpty();
        assertThat(GIDENLER).extracting(Giden::yetki).containsOnly("Bearer " + ANAHTAR);
        // görev metni istemciden değil müfredattan gelir
        assertThat(GIDENLER.peek().govde()).contains("\"guclu-test\"").contains(GOREV_PARCASI);

        assertThat(gorevTamam(cerez, 1)).isTrue();
        JsonNode okunan = oku("10.19.0.9", cerez, 1);
        assertThat(okunan.get("icerik").asText()).isEqualTo("1. Ortamı tasarlarım.");
        assertThat(okunan.at("/degerlendirme/puan").asInt()).isEqualTo(77);
        assertThat(okunan.at("/degerlendirme/ozet").asText()).isEqualTo("Yerinde bir cevap.");
        assertThat(gonderimSatiri(cerez)).isEqualTo(1);

        assertThat(jdbc.queryForList("SELECT * FROM ai_kullanim").toString()).contains("z-" + cerez)
                .doesNotContain(ANAHTAR);
        assertThat(jdbc.queryForList("SELECT * FROM gonderim").toString()).doesNotContain(ANAHTAR);
        assertThat(cikti.getAll()).doesNotContain(ANAHTAR).doesNotContain(SUNUCU_ANAHTARI);

        // yeniden kaydetmek eski (artık başka metne ait) değerlendirmeyi düşürür
        assertThat(kaydet("10.19.0.9", cerez, govde(1, "değişti")).getResponse().getStatus()).isEqualTo(200);
        assertThat(oku("10.19.0.9", cerez, 1).has("degerlendirme")).isFalse();
    }

    @Autowired
    tr.velzon.aiogretmen.service.GorevCevapService gorevCevapService;

    /**
     * QA bulgusu: AI çağrısı sürerken kaydedilen yeni metin, değerlendirme yazılırken eski metinle EZİLMEMELİ.
     * Değerlendirme yalnız değerlendirilen metin hâlâ kayıtlıysa saklanır.
     */
    @Test
    void degerlendirmeSirasindaKaydedilenYeniMetinEzilmez() {
        String kimlik = "z-yaris-" + System.nanoTime();
        tr.velzon.aiogretmen.types.Gonderim eski = gorevCevapService.kaydet(kimlik, 1, 1, 1, "eski metin");
        gorevCevapService.kaydet(kimlik, 1, 1, 1, "AI beklerken yazılan yeni metin");
        boolean yazildi = gorevCevapService.degerlendirmeYaz(eski,
                new tr.velzon.aiogretmen.types.Degerlendirme(80, "özet", List.of("iyi"), List.of(), List.of(), "adım", null));
        var kayit = gorevCevapService.oku(kimlik, 1, 1, 1).orElseThrow();
        assertThat(yazildi).isFalse();
        assertThat(kayit.icerik()).isEqualTo("AI beklerken yazılan yeni metin");
        assertThat(kayit.degerlendirme()).isNull();

        tr.velzon.aiogretmen.types.Gonderim guncel = gorevCevapService.kaydet(kimlik, 1, 1, 1, "son metin");
        assertThat(gorevCevapService.degerlendirmeYaz(guncel,
                new tr.velzon.aiogretmen.types.Degerlendirme(90, "özet", List.of("iyi"), List.of(), List.of(), "adım", null)))
                .isTrue();
        assertThat(gorevCevapService.oku(kimlik, 1, 1, 1).orElseThrow().degerlendirme().puan()).isEqualTo(90);
    }

    @Test
    void anahtarsizDegerlendirme400VeHicbirSeyYazilmaz() throws Exception {
        String cerez = "SSSSSSSSSSSSSSSSSSSSSa";
        MvcResult r = degerlendir("10.19.0.10", cerez, null, govde(1, "cevabım"));

        assertThat(r.getResponse().getStatus()).isEqualTo(400);
        String govde = r.getResponse().getContentAsString(StandardCharsets.UTF_8);
        assertThat(govde).contains("\"neden\":\"ANAHTAR_GEREKLI\"").contains("değerlendirme");
        assertThat(GIDENLER).as("sunucu anahtarına düşülmez, çağrı yok").isEmpty();
        assertThat(gonderimSatiri(cerez)).isZero();
        assertThat(gorevTamam(cerez, 1)).isFalse();
    }

    @Test
    void bicimsizAnahtar400() throws Exception {
        String cerez = "TTTTTTTTTTTTTTTTTTTTTa";
        MvcResult r = degerlendir("10.19.0.11", cerez, "sk-ant-GIZLIBICIMSIZ123456", govde(1, "cevabım"));
        assertThat(r.getResponse().getStatus()).isEqualTo(400);
        assertThat(r.getResponse().getContentAsString()).contains("\"neden\":\"ANAHTAR_BICIMI\"")
                .doesNotContain("GIZLIBICIMSIZ");
        assertThat(GIDENLER).isEmpty();
        assertThat(gonderimSatiri(cerez)).isZero();
    }

    @Test
    void gecersizAnahtar401CevapKorunurGorevTamamlanmaz(CapturedOutput cikti) throws Exception {
        String cerez = "UUUUUUUUUUUUUUUUUUUUUa";
        durum = 401;
        MvcResult r = degerlendir("10.19.0.12", cerez, ANAHTAR, govde(1, "emek verdiğim cevap"));

        assertThat(r.getResponse().getStatus()).isEqualTo(401);
        assertThat(r.getResponse().getContentAsString()).doesNotContain(ANAHTAR).doesNotContain("User not found");
        assertThat(cikti.getAll()).doesNotContain(ANAHTAR);
        // yazılan metin kaybolmaz; değerlendirme yok, görev açık kalır
        JsonNode okunan = oku("10.19.0.12", cerez, 1);
        assertThat(okunan.get("icerik").asText()).isEqualTo("emek verdiğim cevap");
        assertThat(okunan.has("degerlendirme")).isFalse();
        assertThat(gorevTamam(cerez, 1)).isFalse();
    }

    @Test
    void degerlendirmeHizSiniri429VeAiCagrilmaz() throws Exception {
        String cerez = "VVVVVVVVVVVVVVVVVVVVVa";
        for (int i = 1; i <= 2; i++) {
            assertThat(degerlendir("10.19.0.13", cerez, ANAHTAR, govde(1, "deneme " + i)).getResponse().getStatus())
                    .as("değerlendirme " + i).isEqualTo(200);
        }
        int oncekiCagri = GIDENLER.size();
        MvcResult r = degerlendir("10.19.0.13", cerez, ANAHTAR, govde(1, "fazla"));

        assertThat(r.getResponse().getStatus()).isEqualTo(429);
        assertThat(r.getResponse().getHeader("Retry-After")).isNotNull();
        assertThat(GIDENLER).hasSize(oncekiCagri);
        assertThat(oku("10.19.0.13", cerez, 1).get("icerik").asText()).isEqualTo("deneme 2");
        // değerlendirme kovası kaydetme kovasından ayrı: kaydetmek hâlâ serbest
        assertThat(kaydet("10.19.0.13", cerez, govde(1, "elle kaydet")).getResponse().getStatus()).isEqualTo(200);
    }
}
