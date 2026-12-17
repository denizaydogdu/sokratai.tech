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
import tr.velzon.aiogretmen.service.TemellerService;
import tr.velzon.aiogretmen.types.TemelAlanOzeti;
import tr.velzon.aiogretmen.types.TemelSoruGorunumu;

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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static tr.velzon.aiogretmen.config.SiteCsrfTestYardimcisi.xsrf;

/**
 * Faz 25.7 (ADR-0026 eki): sitede Yazılım Temelleri cevapları ziyaretçi kimliğine bağlı saklanır; AI açıklaması yalnız
 * ziyaretçinin kendi anahtarıyla. OpenRouter yerine yerel sahte HTTP sunucusu. Sunucu anahtarı BİLEREK dolu: açıklama
 * yalnız {@code X-OpenRouter-Anahtar} başlığıyla çalışır. Hız sınırları küçük (cevap 3/dk, açıklama 2/dk; ziyaretçi
 * başına); her test kendi IP'sini ve çerezini kullanır. Soru gerçek içerikten seçilir (ilk bölümün ilk konusunun ilk
 * sorusu), kimliği ve doğru şıkkı koda gömülmez.
 */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:sitetemelcevap;DB_CLOSE_DELAY=-1",
        "spring.ai.openai.api-key=" + SiteTemelCevapTest.SUNUCU_ANAHTARI,
        "app.ai.model.guclu=guclu-test",
        "app.ai.model.hizli=hizli-test",
        "app.rapor-dir=target/test-raporlar-sitetemelcevap",
        "APP_SITE_HIZ_DEGERLENDIRME_DAKIKA=2",
        "APP_SITE_HIZ_CEVAP_DAKIKA=3"
})
@ActiveProfiles("site")
@AutoConfigureMockMvc
@ExtendWith(OutputCaptureExtension.class)
class SiteTemelCevapTest {

    static final String SUNUCU_ANAHTARI = "sk-or-v1-test-sunucu-temel-asla";
    private static final String ANAHTAR = "sk-or-v1-test-ziyaretci-temel-bbbb";
    private static final String AI_METNI = "Seçtiğin şık yanlış, çünkü örnek böyle kuruldu.";
    private static final ObjectMapper JSON = new ObjectMapper();

    record Giden(String yetki, String govde) {
    }

    static final ConcurrentLinkedQueue<Giden> GIDENLER = new ConcurrentLinkedQueue<>();
    static final HttpServer SUNUCU;
    static final ExecutorService SUNUCU_HAVUZU = Executors.newCachedThreadPool();
    static final Path HAFIZA;

    static {
        try {
            HAFIZA = Files.createTempDirectory("sitetemelcevap-hafiza");
            SUNUCU = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
        SUNUCU.setExecutor(SUNUCU_HAVUZU);
        SUNUCU.createContext("/", SiteTemelCevapTest::cevapla);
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
        GIDENLER.add(new Giden(x.getRequestHeaders().getFirst("Authorization"), govde));
        byte[] cevap = JSON.writeValueAsBytes(Map.of(
                "id", "gen-1", "object", "chat.completion", "created", 1, "model", "saglayici-model",
                "choices", List.of(Map.of("index", 0, "finish_reason", "stop",
                        "message", Map.of("role", "assistant", "content", AI_METNI))),
                "usage", Map.of("prompt_tokens", 7, "completion_tokens", 3, "total_tokens", 10)));
        x.getResponseHeaders().add("Content-Type", "application/json");
        x.sendResponseHeaders(200, cevap.length);
        try (OutputStream out = x.getResponseBody()) {
            out.write(cevap);
        }
    }

    @Autowired
    MockMvc mvc;
    @Autowired
    JdbcTemplate jdbc;
    @Autowired
    TemellerService temellerService;

    private String soruId;
    private int dogruIndex;

    @BeforeEach
    void hazirla() {
        GIDENLER.clear();
        TemelAlanOzeti alan = temellerService.alanlar().get(0);
        TemelSoruGorunumu soru = temellerService.konu(alan.slug(), alan.konular().get(0).slug()).sorular().get(0);
        soruId = soru.id();
        dogruIndex = soru.dogruIndex();
    }

    // ---------- yardımcılar ----------

    private static MockHttpServletRequestBuilder istemci(MockHttpServletRequestBuilder b, String ip, String cerez) {
        return b.with(r -> {
            r.setRemoteAddr(ip);
            return r;
        }).cookie(new Cookie(ZiyaretciCerezi.AD_GUVENLI, cerez));
    }

    private String govde(String id, Integer secilen) throws IOException {
        return secilen == null ? JSON.writeValueAsString(Map.of("soruId", id))
                : JSON.writeValueAsString(Map.of("soruId", id, "secilenIndex", secilen));
    }

    private MvcResult kaydet(String ip, String cerez, String json) throws Exception {
        return mvc.perform(istemci(post("/api/temeller/cevap"), ip, cerez).with(xsrf())
                .contentType(MediaType.APPLICATION_JSON).content(json)).andReturn();
    }

    private MvcResult sil(String ip, String cerez, String id) throws Exception {
        return mvc.perform(istemci(delete("/api/temeller/cevap/" + id), ip, cerez).with(xsrf())).andReturn();
    }

    private JsonNode cevaplar(String ip, String cerez) throws Exception {
        MvcResult r = mvc.perform(istemci(get("/api/temeller/cevaplar"), ip, cerez)).andReturn();
        assertThat(r.getResponse().getStatus()).isEqualTo(200);
        return JSON.readTree(r.getResponse().getContentAsString(StandardCharsets.UTF_8));
    }

    private MvcResult acikla(String ip, String cerez, String anahtar, String json) throws Exception {
        var istek = istemci(post("/api/temeller/acikla"), ip, cerez).with(xsrf())
                .contentType(MediaType.APPLICATION_JSON).content(json);
        if (anahtar != null) {
            istek.header("X-OpenRouter-Anahtar", anahtar);
        }
        return mvc.perform(istek).andReturn();
    }

    private int satir(String cerez) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM temel_cevap WHERE kullanici_id = ?", Integer.class,
                "z-" + cerez);
    }

    private int ziyaretciSatiri(String cerez) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM ziyaretci WHERE id = ?", Integer.class, "z-" + cerez);
    }

    private int yanlisIndex() {
        return dogruIndex == 0 ? 1 : 0;
    }

    // ---------- cevap kaydı ----------

    @Test
    void cevapKaydedilirOkunurSilinirZiyaretciAcilir() throws Exception {
        String cerez = "TAAAAAAAAAAAAAAAAAAAAa";
        assertThat(cevaplar("10.25.0.1", cerez).isEmpty()).isTrue();
        assertThat(ziyaretciSatiri(cerez)).as("salt okuma iz bırakmaz").isZero();

        MvcResult r = kaydet("10.25.0.1", cerez, govde(soruId, yanlisIndex()));
        assertThat(r.getResponse().getStatus()).isEqualTo(200);
        JsonNode yanit = JSON.readTree(r.getResponse().getContentAsString());
        assertThat(yanit.get("dogru").asBoolean()).isFalse();
        assertThat(yanit.get("dogruIndex").asInt()).isEqualTo(dogruIndex);
        assertThat(ziyaretciSatiri(cerez)).as("yazma ziyaretçiyi kaydeder").isEqualTo(1);

        assertThat(kaydet("10.25.0.1", cerez, govde(soruId, dogruIndex)).getResponse().getContentAsString())
                .contains("\"dogru\":true");
        assertThat(cevaplar("10.25.0.1", cerez).get(soruId).asInt()).as("son cevap kalır").isEqualTo(dogruIndex);
        assertThat(satir(cerez)).isEqualTo(1);

        assertThat(sil("10.25.0.1", cerez, soruId).getResponse().getStatus()).isEqualTo(200);
        assertThat(cevaplar("10.25.0.1", cerez).isEmpty()).isTrue();
        assertThat(satir(cerez)).isZero();
        assertThat(GIDENLER).as("cevap kaydı AI çağırmaz").isEmpty();
    }

    @Test
    void sahiplikYalnizCerezdenGelir() throws Exception {
        String a = "TBBBBBBBBBBBBBBBBBBBBa";
        String b = "TBBBBBBBBBBBBBBBBBBBBb";
        assertThat(kaydet("10.25.0.2", a, govde(soruId, dogruIndex)).getResponse().getStatus()).isEqualTo(200);
        assertThat(cevaplar("10.25.0.3", b).isEmpty()).as("B, A'nın cevabını göremez").isTrue();

        String sahte = JSON.writeValueAsString(Map.of("soruId", soruId, "secilenIndex", yanlisIndex(),
                "kullaniciId", "z-" + a));
        assertThat(kaydet("10.25.0.3", b, sahte).getResponse().getStatus()).isEqualTo(200);
        assertThat(sil("10.25.0.3", b, soruId).getResponse().getStatus()).isEqualTo(200);

        assertThat(cevaplar("10.25.0.2", a).get(soruId).asInt()).as("B'nin yazması ve silmesi A'ya dokunmaz")
                .isEqualTo(dogruIndex);
        assertThat(satir(b)).isZero();
    }

    @Test
    void gecersizIstekler() throws Exception {
        String cerez = "TCCCCCCCCCCCCCCCCCCCCa";
        assertThat(kaydet("10.25.0.4", cerez, govde("yok-soru-999", 0)).getResponse().getStatus()).isEqualTo(404);
        assertThat(kaydet("10.25.0.4", cerez, govde(soruId, 4)).getResponse().getStatus()).isEqualTo(400);
        assertThat(kaydet("10.25.0.4", cerez, govde(soruId, null)).getResponse().getStatus())
                .as("eksik şık A'ya düşmez").isEqualTo(400);
        // reddedilen istekler de kovayı tüketir (cevap 3/dk): silme denemesi ikinci ziyaretçiyle
        assertThat(sil("10.25.0.4", "TCCCCCCCCCCCCCCCCCCCCb", "yok-soru-999").getResponse().getStatus()).isEqualTo(404);
        assertThat(satir(cerez)).isZero();
    }

    @Test
    void csrfOlmadan403() throws Exception {
        String cerez = "TDDDDDDDDDDDDDDDDDDDDa";
        assertThat(mvc.perform(istemci(post("/api/temeller/cevap"), "10.25.0.5", cerez)
                .contentType(MediaType.APPLICATION_JSON).content(govde(soruId, 0))).andReturn()
                .getResponse().getStatus()).isEqualTo(403);
        assertThat(mvc.perform(istemci(delete("/api/temeller/cevap/" + soruId), "10.25.0.5", cerez)).andReturn()
                .getResponse().getStatus()).isEqualTo(403);
        assertThat(mvc.perform(istemci(post("/api/temeller/acikla"), "10.25.0.5", cerez)
                .header("X-OpenRouter-Anahtar", ANAHTAR)
                .contentType(MediaType.APPLICATION_JSON).content(govde(soruId, 0))).andReturn()
                .getResponse().getStatus()).isEqualTo(403);
        assertThat(satir(cerez)).isZero();
        assertThat(GIDENLER).isEmpty();
    }

    @Test
    void sifirlaTemelCevaplariniSiler() throws Exception {
        String cerez = "TEEEEEEEEEEEEEEEEEEEEa";
        assertThat(kaydet("10.25.0.6", cerez, govde(soruId, 0)).getResponse().getStatus()).isEqualTo(200);
        assertThat(mvc.perform(istemci(post("/api/sifirla"), "10.25.0.6", cerez).with(xsrf())).andReturn()
                .getResponse().getStatus()).isEqualTo(200);
        assertThat(satir(cerez)).isZero();
        assertThat(cevaplar("10.25.0.6", cerez).isEmpty()).isTrue();
    }

    /** Cevap yazmaları (POST ve DELETE) yaz görevi cevabıyla aynı "cevap" kovasını, ziyaretçi başına paylaşır. */
    @Test
    void cevapYazmalariHizSiniri429() throws Exception {
        String cerez = "TFFFFFFFFFFFFFFFFFFFFa";
        assertThat(kaydet("10.25.0.7", cerez, govde(soruId, 0)).getResponse().getStatus()).isEqualTo(200);
        assertThat(sil("10.25.0.7", cerez, soruId).getResponse().getStatus()).isEqualTo(200);
        assertThat(kaydet("10.25.0.7", cerez, govde(soruId, 1)).getResponse().getStatus()).isEqualTo(200);

        MvcResult fazla = sil("10.25.0.7", cerez, soruId);
        assertThat(fazla.getResponse().getStatus()).isEqualTo(429);
        assertThat(fazla.getResponse().getHeader("Retry-After")).isNotNull();
        assertThat(kaydet("10.25.0.7", cerez, govde(soruId, 2)).getResponse().getStatus()).isEqualTo(429);
        assertThat(cevaplar("10.25.0.7", cerez).get(soruId).asInt()).isEqualTo(1);
        // başka ziyaretçi aynı IP'den etkilenmez (kova ziyaretçi başına)
        assertThat(kaydet("10.25.0.7", "TFFFFFFFFFFFFFFFFFFFFb", govde(soruId, 0)).getResponse().getStatus())
                .isEqualTo(200);
    }

    // ---------- AI açıklaması (yalnız ziyaretçi anahtarıyla) ----------

    @Test
    void anahtarsizAciklama400AnahtarGerekliAiCagrilmaz() throws Exception {
        MvcResult r = acikla("10.25.0.8", "TGGGGGGGGGGGGGGGGGGGGa", null, govde(soruId, 0));
        assertThat(r.getResponse().getStatus()).isEqualTo(400);
        assertThat(r.getResponse().getContentAsString(StandardCharsets.UTF_8))
                .contains("\"neden\":\"ANAHTAR_GEREKLI\"").contains("AI açıklaması");
        assertThat(GIDENLER).as("sunucu anahtarına düşülmez").isEmpty();
    }

    @Test
    void aciklamaZiyaretciAnahtariylaSunucuAnahtariHicKullanilmaz(CapturedOutput cikti) throws Exception {
        String cerez = "THHHHHHHHHHHHHHHHHHHHa";
        MvcResult r = acikla("10.25.0.9", cerez, ANAHTAR, govde(soruId, yanlisIndex()));

        assertThat(r.getResponse().getStatus()).isEqualTo(200);
        assertThat(JSON.readTree(r.getResponse().getContentAsString(StandardCharsets.UTF_8)).get("aciklama").asText())
                .isEqualTo(AI_METNI);
        assertThat(GIDENLER).extracting(Giden::yetki).containsExactly("Bearer " + ANAHTAR);
        assertThat(GIDENLER.peek().govde()).contains("\"hizli-test\"").contains("Sonuç: YANLIŞ");
        assertThat(jdbc.queryForList("SELECT islem FROM ai_kullanim WHERE kullanici_id = ?", String.class, "z-" + cerez))
                .containsExactly("TEMEL_ACIKLAMA");
        assertThat(cikti.getAll()).doesNotContain(ANAHTAR).doesNotContain(SUNUCU_ANAHTARI);
        assertThat(satir(cerez)).as("açıklama cevap yazmaz").isZero();
    }

    @Test
    void aciklamaHizSiniri429VeAiCagrilmaz() throws Exception {
        String cerez = "TIIIIIIIIIIIIIIIIIIIIa";
        for (int i = 1; i <= 2; i++) {
            assertThat(acikla("10.25.0.10", cerez, ANAHTAR, govde(soruId, 0)).getResponse().getStatus())
                    .as("açıklama " + i).isEqualTo(200);
        }
        int onceki = GIDENLER.size();
        MvcResult r = acikla("10.25.0.10", cerez, ANAHTAR, govde(soruId, 0));
        assertThat(r.getResponse().getStatus()).isEqualTo(429);
        assertThat(GIDENLER).hasSize(onceki);
        // açıklama kovası cevap kovasından ayrı
        assertThat(kaydet("10.25.0.10", cerez, govde(soruId, 0)).getResponse().getStatus()).isEqualTo(200);
    }
}
