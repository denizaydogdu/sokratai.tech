package tr.velzon.aiogretmen.web;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Dialog;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.Request;
import com.microsoft.playwright.Route;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.LoadState;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Pattern;

import static com.microsoft.playwright.options.WaitForSelectorState.ATTACHED;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.fail;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Ön yüz DAVRANIŞ testleri (ADR-0021): gerçek Chromium (Playwright) girişsiz site profiline (H2) karşı koşar.
 * Kaynak-metin bekçilerinin yakalayamadığı davranışı doğrular: konsol hatası, sol menü, görev kalıcılığı, ilerleme
 * kodu, anahtar kartı, GA yokluğu, "OpenRouter ile bağlan" (PKCE; openrouter.ai {@code page.route} ile taklit —
 * gerçek ağ YOK) ve XSS dumanı.
 *
 * <p>Tarayıcı kurulu değilse / başlatılamazsa testler JUnit varsayımıyla ATLANIR, derleme kırılmaz — ortamda
 * {@code CI} değişkeni varsa ATLAMA yerine HATA verir. Bir kez kur: {@code ./mvnw exec:java -e -Dexec.mainClass=com.microsoft.playwright.CLI
 * -Dexec.args="install chromium" -Dexec.classpathScope=test}.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.datasource.url=jdbc:h2:mem:onyuzdavranis;DB_CLOSE_DELAY=-1",
        "spring.ai.openai.api-key=",
        "app.site.guvenli-cerez=false",
        "app.site.hiz.yeni-ziyaretci-saat=1000",
        "app.site.hiz.yazma-dakika=1000",
        "app.hafiza-dir=target/test-hafiza-onyuzdavranis",
        "app.rapor-dir=target/test-raporlar-onyuzdavranis"
})
@ActiveProfiles("site")
class OnYuzDavranisTest {

    static final String KURULUM = "./mvnw exec:java -e -Dexec.mainClass=com.microsoft.playwright.CLI "
            + "-Dexec.args=\"install chromium\" -Dexec.classpathScope=test";
    static final int MASAUSTU_GENISLIK = 1280;
    static final int DAR_GENISLIK = 600;
    /** Tek kırılım (Faz 17.2): ≤ 860 px tek sütun; 861 px ve üstünde sol menü yanda ve varsayılan açık. */
    static final int ESIK_USTU_GENISLIK = 880;
    static final int MOBIL_GENISLIK = 390;
    /** 861-1200 px: sol menü yanda ama sohbet paneli dersin ALTINA iner (style.css ≤ 1200 px kuralı). */
    static final int TABLET_GENISLIK = 1024;
    static final String TEST_ANAHTARI = "sk-or-v1-" + "0123456789abcdef".repeat(4);

    private static Playwright playwright;
    private static Browser tarayici;
    private static String atlamaNedeni;

    @LocalServerPort
    int port;

    private BrowserContext baglam;
    private Page sayfa;
    private final List<String> konsolHatalari = Collections.synchronizedList(new ArrayList<>());
    private final List<String> konsolMesajlari = Collections.synchronizedList(new ArrayList<>());
    private final List<String> disIstekler = Collections.synchronizedList(new ArrayList<>());
    private final List<Request> yerelIstekler = Collections.synchronizedList(new ArrayList<>());

    @BeforeAll
    static void tarayiciyiBaslat() {
        String neden = null;
        try {
            // Tarayıcıları kendiliğinden İNDİRME (3 tarayıcı, yüzlerce MB): yalnız kurulu Chromium kullanılır.
            playwright = Playwright.create(new Playwright.CreateOptions()
                    .setEnv(Map.of("PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD", "1")));
            tarayici = playwright.chromium().launch();
        } catch (RuntimeException e) {
            String m = String.valueOf(e.getMessage()).replaceAll("\\s+", " ").strip();
            neden = m.length() > 300 ? m.substring(0, 300) + "…" : m;
            tarayiciyiKapat();
        }
        atlamaNedeni = neden;
    }

    @AfterAll
    static void tarayiciyiKapat() {
        if (tarayici != null) {
            tarayici.close();
            tarayici = null;
        }
        if (playwright != null) {
            playwright.close();
            playwright = null;
        }
    }

    @BeforeEach
    void baglamHazirla() {
        // Varsayım @BeforeAll'da değil burada: surefire raporunda her test tek tek "skipped" (mesajıyla) görünsün.
        // CI'da tarayıcı yokluğu sessiz atlama değil HATA (inceleme M4): orada davranış testleri koşmak zorunda.
        String ci = System.getenv("CI");
        if (tarayici == null && ci != null && !ci.isBlank() && !"false".equalsIgnoreCase(ci) && !"0".equals(ci)) {
            fail("CI ortamında Playwright Chromium zorunlu (ön yüz davranış testleri atlanamaz). Kur: " + KURULUM
                    + " | Neden: " + atlamaNedeni);
        }
        assumeTrue(tarayici != null, () -> "Playwright Chromium kurulu değil ya da başlatılamadı — ön yüz davranış "
                + "testleri ATLANDI (derleme kırılmaz). Bir kez kur: " + KURULUM + " | Neden: " + atlamaNedeni);
        sayfaAc(MASAUSTU_GENISLIK);
    }

    @AfterEach
    void baglamKapat() {
        if (baglam != null) {
            baglam.close();
        }
    }

    /** Yeni ziyaretçi (yeni çerezler/depo, ilerlemesi yok) + verilen genişlikte sayfa. */
    private void sayfaAc(int genislik) {
        if (baglam != null) {
            baglam.close();
        }
        baglam = tarayici.newContext(new Browser.NewContextOptions().setViewportSize(genislik, 900));
        // Gerçek ağ YOK: kendi sunucumuz dışındaki her istek kaydedilir ve kesilir (özel route'lar sonra eklenir,
        // Playwright son ekleneni önce dener).
        baglam.route(u -> !u.startsWith(taban()), r -> {
            disIstekler.add(r.request().method() + " " + r.request().url());
            r.abort();
        });
        baglam.setDefaultTimeout(10_000); // asılı bir bekleme derlemeyi uzun süre tutmasın
        sayfa = baglam.newPage();
        sayfa.onConsoleMessage(m -> {
            konsolMesajlari.add(m.text());
            if ("error".equals(m.type())) {
                konsolHatalari.add(m.text());
            }
        });
        sayfa.onPageError(h -> konsolHatalari.add("pageerror: " + h));
        sayfa.onRequest(r -> {
            if (r.url().startsWith(taban())) {
                yerelIstekler.add(r);
            }
        });
    }

    private String taban() {
        return "http://127.0.0.1:" + port;
    }

    /** Ana sayfayı açar ve uygulamanın açılışını (sol harita çizildi, sohbet paneli kuruldu) bekler. */
    private void anaSayfa(String yol) {
        sayfa.navigate(taban() + yol);
        haritaCizildi();
        sayfa.waitForLoadState(LoadState.NETWORKIDLE);
    }

    /** Harita çizildi (menü kapalıysa görünmez — yalnız DOM'da olması beklenir). */
    private void haritaCizildi() {
        sayfa.waitForSelector("#katman-haritasi .layer", new Page.WaitForSelectorOptions().setState(ATTACHED));
    }

    private Object depo(String tur, String ad) {
        return sayfa.evaluate("([t, a]) => window[t].getItem(a)", List.of(tur, ad));
    }

    private boolean menuAcik() {
        return (Boolean) sayfa.evaluate("() => document.getElementById('egitim-menu').open");
    }

    // ---------- açılış ----------

    @Test
    void sayfaKonsolHatasizYuklenirVeDisariIstekYok() {
        anaSayfa("/");
        assertThat(sayfa.locator("#katman-haritasi .layer").count()).isGreaterThan(2);
        assertThat(sayfa.locator(".anahtar-kart").isVisible()).isTrue();
        assertThat(konsolHatalari).as("konsol hataları (CSP ihlali dahil)").isEmpty();
        assertThat(disIstekler).as("dışarı giden istek").isEmpty();
    }

    @Test
    void gaKimligiYoksaAnalitikYuklenmez() {
        anaSayfa("/");
        assertThat(sayfa.evaluate("() => document.querySelector('script[src*=\"googletagmanager\"]') === null"))
                .isEqualTo(true);
        assertThat(sayfa.evaluate("() => typeof window.gtag")).isEqualTo("undefined");
        assertThat(sayfa.evaluate("() => typeof window.dataLayer")).isEqualTo("undefined");
        assertThat(disIstekler).isEmpty();
    }

    /**
     * Borç #19 (ADR-0018 eki 2026-12-03): bu bağlam {@code guvenli-cerez=false} (http) → sunucu eski adı
     * ({@code XSRF-TOKEN}) yazar ve ön yüz onu okur. Canlıdaki {@code __Host-XSRF-TOKEN} http'de yazılamadığından
     * seçim sırası {@code document.cookie} taklidiyle denetlenir: önce önekli ad, yoksa eski ad, hiçbiri yoksa "".
     */
    @Test
    void csrfTokeniOnceHostOnekliCereztenOkunur() {
        anaSayfa("/");
        assertThat(sayfa.evaluate("() => /(?:^|;\\s*)XSRF-TOKEN=/.test(document.cookie)")).isEqualTo(true);
        assertThat(sayfa.evaluate("() => csrfToken().length > 0")).isEqualTo(true);

        Object sonuc = sayfa.evaluate("() => {"
                + " const oku = (c) => { Object.defineProperty(document, 'cookie', { get: () => c, configurable: true });"
                + " return csrfToken(); };"
                + " return [oku('XSRF-TOKEN=eski; __Host-XSRF-TOKEN=yeni%3D'), oku('a=1; XSRF-TOKEN=eski'),"
                + " oku('a=1'), oku('x__Host-XSRF-TOKEN=sahte')]; }");
        assertThat(sonuc).isEqualTo(List.of("yeni=", "eski", "", ""));
    }

    // ---------- sol menü (Faz 13) ----------

    @Test
    void masaustundeMenuVarsayilanAcikVeKapatmaHatirlanir() {
        anaSayfa("/");
        assertThat(menuAcik()).as("> 860 px: varsayılan açık").isTrue();
        sayfa.click("#egitim-menu > summary");
        assertThat(menuAcik()).isFalse();
        sayfa.reload();
        haritaCizildi();
        assertThat(menuAcik()).as("kullanıcının kapatması hatırlanır").isFalse();
        assertThat(konsolHatalari).isEmpty();
    }

    @Test
    void darEkrandaMenuVarsayilanKapaliVeAcmaHatirlanir() {
        sayfaAc(DAR_GENISLIK);
        anaSayfa("/");
        assertThat(menuAcik()).as("≤ 860 px: varsayılan kapalı").isFalse();
        sayfa.click("#egitim-menu > summary");
        assertThat(menuAcik()).isTrue();
        sayfa.reload();
        haritaCizildi();
        assertThat(menuAcik()).as("kullanıcının açması hatırlanır").isTrue();
        assertThat(konsolHatalari).isEmpty();
    }

    /** Faz 17.2: JS menü eşiği CSS yerleşim kırılımıyla aynı (860 px); arada menü yanda durur ve açık başlar. */
    @Test
    void kirilimUstundeMenuAcikVeYandadir() {
        sayfaAc(ESIK_USTU_GENISLIK);
        anaSayfa("/");
        assertThat(menuAcik()).as("880 px: sol menü yanda, varsayılan açık").isTrue();
        assertThat(sayfa.evaluate("() => getComputedStyle(document.querySelector('.layout')).gridTemplateColumns"
                + ".trim().split(/\\s+/).length")).as("iki sütun").isEqualTo(2);
        assertThat(konsolHatalari).isEmpty();
    }

    // ---------- klavye ve odak (Faz 17.2) ----------

    /** Belgedeki odaklı öğe verilen seçiciye uyuyor mu. */
    private boolean odakta(String secici) {
        return (Boolean) sayfa.evaluate("(s) => !!document.activeElement && document.activeElement.matches(s)", secici);
    }

    /** Odaklı öğenin görünür odak halkası: en az 2 px, "none" olmayan outline. */
    private void odakHalkasiGorunur(String neden) {
        Object genislik = sayfa.evaluate("() => { const s = getComputedStyle(document.activeElement);"
                + " return s.outlineStyle === 'none' ? 0 : parseFloat(s.outlineWidth); }");
        assertThat(((Number) genislik).doubleValue()).as(neden + ": görünür odak halkası (≥ 2 px)").isGreaterThanOrEqualTo(2.0);
    }

    @Test
    void klavyeIleHaftaSecilirVeOdakHalkasiGorunur() {
        anaSayfa("/");
        sayfa.focus("#egitim-menu > summary");
        sayfa.keyboard().press("Tab");
        assertThat(odakta("#katman-haritasi .layer.anasayfa")).as("Tab → Ana sayfa satırı (Faz 24)").isTrue();
        sayfa.keyboard().press("Tab");
        assertThat(odakta("#katman-haritasi .layer.baslangic")).as("Tab → Başlangıç Kılavuzu satırı").isTrue();
        odakHalkasiGorunur("menü satırı");
        sayfa.keyboard().press("Tab");
        assertThat(odakta("#katman-haritasi .layer.atolye")).as("Tab → Prompt Atölyesi satırı").isTrue();
        sayfa.keyboard().press("Tab");
        assertThat(odakta("#katman-haritasi .layer.kutuphane")).as("Tab → Mimarın Kütüphanesi satırı (Faz 16)").isTrue();
        sayfa.keyboard().press("Tab");
        assertThat(odakta("#katman-haritasi .layer:not(.anasayfa):not(.baslangic):not(.atolye):not(.kutuphane)")).as("Tab → Hafta 1")
                .isTrue();
        sayfa.keyboard().press("Enter");
        sayfa.waitForSelector(".day[data-gun=\"1\"] .day-head");
        assertThat(sayfa.locator(".week-head h2").textContent()).isNotBlank();
        // Kilitli hafta erişilebilir adla "kilitli" der (yalnız kilit simgesine güvenilmez).
        var kilitli = sayfa.locator("#katman-haritasi .layer.kilitli").first();
        assertThat(kilitli.evaluate("(e) => e.textContent")).asString().contains("kilitli");
        assertThat(kilitli.evaluate("(e) => getComputedStyle(e).opacity")).isEqualTo("1");
        assertThat(konsolHatalari).isEmpty();
    }

    @Test
    void klavyeIleGunAcilir() {
        anaSayfa("/?hafta=1");
        var bas = sayfa.locator(".day[data-gun=\"1\"] .day-head");
        bas.focus();
        assertThat(odakta(".day[data-gun=\"1\"] .day-head")).as("gün başlığı odaklanabilir").isTrue();
        assertThat(bas.getAttribute("aria-expanded")).isEqualTo("false");
        sayfa.keyboard().press("Enter");
        assertThat(sayfa.locator(".day[data-gun=\"1\"].open").count()).as("Enter → gün açıldı").isEqualTo(1);
        assertThat(bas.getAttribute("aria-expanded")).isEqualTo("true");
        sayfa.keyboard().press("Space");
        assertThat(sayfa.locator(".day[data-gun=\"1\"].open").count()).as("Boşluk → gün kapandı").isZero();
        assertThat(konsolHatalari).isEmpty();
    }

    @Test
    void klavyeIleQuizSikkiSecilir() {
        // Quiz yalnız günler bitince açılır: hafta yanıtında tüm görevler tamam gösterilir (gerçek veri değişmez).
        baglam.route(taban() + "/api/hafta/1", r -> {
            var yanit = r.fetch();
            try {
                var json = new com.fasterxml.jackson.databind.ObjectMapper().readTree(yanit.text());
                json.get("gunler").forEach(g -> g.get("gorevler").forEach(t ->
                        ((com.fasterxml.jackson.databind.node.ObjectNode) t).put("tamamlandi", true)));
                r.fulfill(new Route.FulfillOptions().setResponse(yanit).setBody(json.toString()));
            } catch (Exception e) {
                throw new IllegalStateException(e);
            }
        });
        anaSayfa("/?hafta=1");
        var sik = sayfa.locator(".quiz .q").first().locator(".opt").nth(1);
        sik.waitFor();
        sik.focus();
        assertThat(odakta(".quiz .opt")).as("quiz şıkkı odaklanabilir").isTrue();
        odakHalkasiGorunur("quiz şıkkı");
        sayfa.keyboard().press("Enter");
        assertThat(sik.getAttribute("class")).contains("secili");
        assertThat(sik.getAttribute("aria-pressed")).isEqualTo("true");
        var ilk = sayfa.locator(".quiz .q").first().locator(".opt").first();
        ilk.focus();
        sayfa.keyboard().press("Space");
        assertThat(ilk.getAttribute("aria-pressed")).isEqualTo("true");
        assertThat(sik.getAttribute("aria-pressed")).isEqualTo("false");
        assertThat(konsolHatalari).isEmpty();
    }

    @Test
    void girdilerdeOdakHalkasiGorunur() {
        anaSayfa("/");
        sayfa.focus("#anahtar-girdi");
        odakHalkasiGorunur("anahtar girdisi");
        sayfa.focus("#kilavuz-ac");
        odakHalkasiGorunur("üst bar düğmesi");
    }

    /**
     * İnceleme: mülakat şıkları &lt;button&gt; olunca soru + şık + açıklama sürükleyerek seçilip AI'ya yapıştırılamıyordu
     * (düğme içinde seçim başlamaz). Şık seçilebilir metin (div, role=button) kalır; klavyeyle yine cevaplanır.
     */
    @Test
    void mulakatSikkiSecilebilirMetinVeKlavyeyleCevaplanir() {
        AtomicReference<String> cevap = new AtomicReference<>();
        sayfa.route(Pattern.compile(".*/api/mulakat/cevap$"), r -> {
            cevap.set(r.request().postData());
            r.fulfill(new Route.FulfillOptions().setStatus(200).setContentType("application/json")
                    .setBody("{\"secilenIndex\":1,\"dogru\":true,\"dogruIndex\":1,\"aciklama\":\"çünkü\",\"siklar\":[]}"));
        });
        // cevap sonrası rozet tazelemesi (modül bu profilde kapalı → 404 konsol hatası olmasın)
        sayfa.route(Pattern.compile(".*/api/mulakat(/tekrar|/dogrular)?$"), r -> r.fulfill(new Route.FulfillOptions()
                .setStatus(200).setContentType("application/json").setBody("[]")));
        anaSayfa("/");
        sayfa.evaluate("() => { const s = mulakatSoruCiz({ id: 7, soru: 'Soru metni', secenekler: ['Birinci şık',"
                + " 'İkinci şık'] }, {}, 1); s.open = true; s.id = 'deneme-soru';"
                + " document.getElementById('hafta-paneli').replaceChildren(s); }");
        var siklar = sayfa.locator("#deneme-soru .opt");
        assertThat(siklar.count()).isEqualTo(2);
        assertThat(siklar.first().evaluate("(e) => e.tagName")).isEqualTo("DIV");
        assertThat(siklar.first().getAttribute("role")).isEqualTo("button");
        assertThat(siklar.first().getAttribute("aria-pressed")).isEqualTo("false");

        // sürükleyerek seçim: ilk şıkkın içinden başlayıp ikinci şıkkın sonuna
        var a = siklar.first().boundingBox();
        var b = siklar.nth(1).boundingBox();
        sayfa.mouse().move(a.x + 12, a.y + a.height / 2);
        sayfa.mouse().down();
        sayfa.mouse().move(b.x + b.width - 4, b.y + b.height / 2, new com.microsoft.playwright.Mouse.MoveOptions().setSteps(8));
        sayfa.mouse().up();
        assertThat(String.valueOf(sayfa.evaluate("() => String(window.getSelection())")))
                .as("şık metni sürükleyerek seçilebilir").contains("İkinci şık");
        assertThat(cevap.get()).as("sürükleme cevap göndermez").isNull();

        sayfa.evaluate("() => window.getSelection().removeAllRanges()");
        siklar.nth(1).focus();
        assertThat(odakta("#deneme-soru .opt")).as("şık klavyeyle odaklanır").isTrue();
        sayfa.keyboard().press("Enter");
        sayfa.locator("#deneme-soru .opt.dogru").waitFor();
        assertThat(cevap.get()).contains("\"secilenIndex\":1");
        sayfa.waitForLoadState(LoadState.NETWORKIDLE); // rozet istekleri bitsin, sonra konsola bak
        assertThat(konsolHatalari).isEmpty();
    }

    // ---------- mobilde sohbete geçiş (Faz 17.2) ----------

    @Test
    void mobildeAiOgretmenDugmesiSohbetiGosterir() {
        aiOgretmenDugmesiSohbetiGosterir(MOBIL_GENISLIK);
    }

    /** İnceleme: panel 1200 px altında dersin altına iner; düğme yalnız ≤ 860 px'te çıkıyordu. */
    @Test
    void tablettedeAiOgretmenDugmesiSohbetiGosterir() {
        aiOgretmenDugmesiSohbetiGosterir(TABLET_GENISLIK);
    }

    private void aiOgretmenDugmesiSohbetiGosterir(int genislik) {
        sayfaAc(genislik);
        anaSayfa("/?hafta=1");
        var dugme = sayfa.locator("#ai-git");
        assertThat(dugme.isVisible()).as("dar ekranda AI Öğretmen düğmesi").isTrue();
        assertThat(dugme.getAttribute("aria-label")).contains("AI Öğretmen");
        assertThat(sayfa.evaluate("() => { const r = document.querySelector('.chat-panel').getBoundingClientRect();"
                + " return r.top > innerHeight; }")).as("sohbet önce dersin altında, ekranda değil").isEqualTo(true);
        dugme.click();
        sayfa.waitForFunction("() => { const r = document.querySelector('.chat-panel').getBoundingClientRect();"
                + " const ust = document.querySelector('header').getBoundingClientRect().bottom;"
                + " return r.top >= ust && r.top < innerHeight / 2; }");
        assertThat(odakta(".chat-panel, .chat-panel *")).as("odak sohbet paneline taşındı").isTrue();
        // Panelden derse dönüş
        var don = sayfa.locator("#derse-don");
        assertThat(don.isVisible()).isTrue();
        don.click();
        sayfa.waitForFunction("() => { const r = document.getElementById('icerik').getBoundingClientRect();"
                + " const ust = document.querySelector('header').getBoundingClientRect().bottom;"
                + " return r.top >= ust - 1 && r.top < innerHeight / 2; }");
        assertThat(odakta("#icerik")).isTrue();
        assertThat(konsolHatalari).isEmpty();
    }

    @Test
    void masaustundeAiOgretmenDugmesiGizli() {
        anaSayfa("/");
        assertThat(sayfa.locator("#ai-git").isVisible()).isFalse();
        assertThat(sayfa.locator("#derse-don").isVisible()).isFalse();
    }

    // ---------- karşılama görünümü (Faz 24) ve kullanım penceresi ----------

    private boolean kilavuzAcik() {
        return (Boolean) sayfa.evaluate("() => document.getElementById('kilavuz').open");
    }

    /** Karşılama çizildi: başlık görünür. */
    private void karsilamaCizildi() {
        sayfa.waitForSelector(".karsilama h2.karsilama-baslik");
    }

    /** İlk ziyaret (ilerleme yok, derin bağ yok): orta panelde karşılama, "Ana sayfa" aktif, kullanım penceresi KAPALI. */
    @Test
    void ilkZiyaretteKarsilamaGorunurPencereAcilmaz() {
        anaSayfa("/");
        karsilamaCizildi();
        assertThat(sayfa.locator(".karsilama-baslik").textContent()).isEqualTo("SokratAI'ye hoş geldin");
        assertThat(kilavuzAcik()).as("kullanım penceresi kendiliğinden açılmaz").isFalse();
        var ana = sayfa.locator("#katman-haritasi .layer.anasayfa");
        assertThat(ana.count()).isEqualTo(1);
        assertThat(ana.getAttribute("aria-current")).isEqualTo("true");
        assertThat(sayfa.locator("#katman-haritasi .layer.active").count()).as("yalnız Ana sayfa aktif").isEqualTo(1);
        assertThat(sayfa.evaluate("() => document.querySelector('#katman-haritasi .layer') "
                + "=== document.querySelector('#katman-haritasi .layer.anasayfa')")).as("en üstte").isEqualTo(true);
        // Başlık sırası: h2 → h3 (ana kart, bölüm) → h4 (kartlar)
        assertThat(sayfa.locator(".karsilama-ana h3").textContent()).isEqualTo("Başlangıç Kılavuzu");
        assertThat(sayfa.locator(".karsilama-bolum-baslik").textContent()).isEqualTo("İstediğin zaman, sırasız");
        assertThat(sayfa.locator(".karsilama-kart h4").allTextContents())
                .containsExactly("Prompt Atölyesi", "Mimarın Kütüphanesi", "Yazılım Temelleri");
        assertThat(sayfa.locator(".karsilama-hafta-btn").textContent()).isEqualTo("Hafta 1'e geç");
        // Site modu satırları: hesap/tarayıcı cümlesi, OpenRouter notu, Hakkında bağlantısı
        String metin = sayfa.locator(".karsilama").innerText();
        assertThat(metin).contains("Hesap açman gerekmez.").contains("Kendi OpenRouter anahtarınla bağlanırsın")
                .doesNotContain("—");
        assertThat(sayfa.locator(".karsilama a[href=\"/hakkinda\"]").isVisible()).isTrue();
        assertThat(konsolHatalari).isEmpty();
    }

    /** Görevi bitmiş ziyaretçi karşılamayı görmez: kaldığı hafta açılır; "Ana sayfa" ile karşılamaya döner. */
    @Test
    void ilerlemesiOlanKarsilamaGormezAnaSayfaIleDoner() {
        anaSayfa("/?hafta=1&gun=1");
        gorevuSunucudaTamamla(1, 1, 0);
        sayfa.navigate(taban() + "/");
        sayfa.waitForSelector(".day[data-gun=\"1\"] .day-head");
        sayfa.waitForLoadState(LoadState.NETWORKIDLE);
        assertThat(sayfa.locator(".karsilama").count()).as("ilerlemesi olan karşılamayı görmez").isZero();
        assertThat(sayfa.locator(".week-head .tag").textContent()).isEqualTo("Hafta 1");
        assertThat(kilavuzAcik()).isFalse();

        // "Ana sayfa" satırı (klavyeyle): karşılama açılır, odak satırda kalır, ikincil bağlantı kaldığı haftaya götürür
        sayfa.focus("#katman-haritasi .layer.anasayfa");
        sayfa.keyboard().press("Enter");
        karsilamaCizildi();
        assertThat(odakta("#katman-haritasi .layer.anasayfa")).as("odak Ana sayfa satırında").isTrue();
        assertThat(sayfa.locator("#katman-haritasi .layer.anasayfa").getAttribute("aria-current")).isEqualTo("true");
        var devam = sayfa.locator(".karsilama-hafta-btn");
        assertThat(devam.textContent()).isEqualTo("Hafta 1 ile devam et");
        devam.click();
        sayfa.waitForSelector(".day[data-gun=\"1\"] .day-head");
        assertThat(sayfa.locator(".karsilama").count()).isZero();
        assertThat(sayfa.locator("#katman-haritasi .layer.anasayfa.active").count()).isZero();
        assertThat(konsolHatalari).isEmpty();
    }

    /** Derin bağla gelen ziyaretçi (ilerlemesi olmasa da) karşılamayı da pencereyi de görmez: ders açılır. */
    @Test
    void derinBaglaGelenKarsilamaVePencereGormez() {
        anaSayfa("/?hafta=1");
        sayfa.waitForSelector(".day[data-gun=\"1\"] .day-head");
        // mod metinleri uygulandı = özellik bayrakları geldi (pencere kararı artık yok ama açılış tamamlandı)
        sayfa.waitForFunction("() => document.querySelector('#kilavuz [data-yalniz-yerel]').hidden");
        assertThat(sayfa.locator(".karsilama").count()).isZero();
        assertThat(kilavuzAcik()).as("derin bağla gelen ziyaretçinin dersi kapanmaz").isFalse();
        assertThat(sayfa.locator("#katman-haritasi .layer.anasayfa.active").count()).isZero();
        assertThat(konsolHatalari).isEmpty();
    }

    /** "Kılavuzu aç" Başlangıç Kılavuzu'nu okuma panelinde açar; "Hafta 1'e geç" Hafta 1'i açar. */
    @Test
    void kilavuzuAcOkumaPanelindeBaslangicKilavuzunuAcar() {
        anaSayfa("/");
        karsilamaCizildi();
        sayfa.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Kılavuzu aç")).click();
        sayfa.waitForFunction("() => document.querySelector('#oku-drawer .oku-drawer-baslik').textContent"
                + ".startsWith('Başlangıç Kılavuzu') && !!document.querySelector('#oku-drawer .oku-metin')");
        assertThat(sayfa.locator("#oku-drawer .oku-okudum-btn").count()).as("göreve bağlı değil").isZero();
        sayfa.keyboard().press("Escape");
        sayfa.locator("#oku-drawer").waitFor(new com.microsoft.playwright.Locator.WaitForOptions()
                .setState(com.microsoft.playwright.options.WaitForSelectorState.HIDDEN));
        sayfa.click(".karsilama-hafta-btn");
        sayfa.waitForSelector(".day[data-gun=\"1\"] .day-head");
        assertThat(sayfa.locator(".week-head .tag").textContent()).isEqualTo("Hafta 1");
        assertThat(konsolHatalari).isEmpty();
    }

    /** "Ekran nasıl kullanılır?" kullanım penceresini açar; pencere kapatılınca kapanır (bir sonraki açılışı etkilemez). */
    @Test
    void ekranNasilKullanilirPencereyiAcar() {
        anaSayfa("/");
        karsilamaCizildi();
        sayfa.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Ekran nasıl kullanılır?")).click();
        assertThat(kilavuzAcik()).isTrue();
        // Görünür kısım kısa: 3 adım; ayrıntı katlı.
        assertThat(sayfa.locator("#kilavuz .kilavuz-adimlar > li:visible").count()).isEqualTo(3);
        assertThat(sayfa.locator("#kilavuz details.kilavuz-ayrinti").evaluate("(d) => d.open")).isEqualTo(false);
        sayfa.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Kılavuzu kapat")).click();
        assertThat(kilavuzAcik()).isFalse();
        sayfa.click("#kilavuz-ac"); // üst bardaki düğme de aynı pencereyi açar
        assertThat(kilavuzAcik()).isTrue();
        sayfa.keyboard().press("Escape");
        assertThat(kilavuzAcik()).isFalse();
        assertThat(depo("localStorage", "kilavuzGoruldu")).as("eski 'görüldü' bayrağı artık yazılmaz").isNull();
        assertThat(konsolHatalari).isEmpty();
    }

    /** Sırasız kartlar ilgili görünümü açar (sol menü satırıyla aynı yol). */
    @Test
    void karsilamaKartlariAtolyeVeKutuphaneyiAcar() {
        anaSayfa("/");
        karsilamaCizildi();
        sayfa.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Atölyeyi aç")).click();
        sayfa.locator(".atolye-kart").first().waitFor();
        assertThat(sayfa.locator("#katman-haritasi .layer.atolye.active").count()).isEqualTo(1);
        sayfa.click("#katman-haritasi .layer.anasayfa");
        karsilamaCizildi();
        sayfa.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Kütüphaneyi aç")).click();
        sayfa.waitForSelector(".kutuphane-bolum");
        assertThat(sayfa.locator("#katman-haritasi .layer.kutuphane.active").count()).isEqualTo(1);
        assertThat(konsolHatalari).isEmpty();
    }

    /** Klavyeyle karşılama düğmesine basınca düğme silinir; odak body'ye düşmez, yeni görünümün başlığına geçer. */
    @Test
    void karsilamaDugmesiKlavyeyleOdagiYeniGorunumeTasir() {
        anaSayfa("/");
        karsilamaCizildi();
        sayfa.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Atölyeyi aç")).focus();
        sayfa.keyboard().press("Enter");
        sayfa.locator(".atolye-kart").first().waitFor();
        sayfa.waitForFunction("() => document.activeElement && document.activeElement.matches('#hafta-paneli h2')");
        assertThat(konsolHatalari).isEmpty();
    }

    /** Hafta yanıtı beklenirken "Ana sayfa"ya dönülürse geç gelen yanıt haftayı karşılamanın üstüne basmaz. */
    @Test
    void gecGelenHaftaYanitiKarsilamayiEzmez() {
        anaSayfa("/");
        karsilamaCizildi();
        sayfa.evaluate("() => { const asil = window.fetch; window.fetch = async (u, o) => {"
                + " if (String(u).includes('/api/hafta/')) await new Promise((r) => setTimeout(r, 700));"
                + " return asil(u, o); }; }");
        sayfa.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Hafta 1'e geç")).click();
        sayfa.click("#katman-haritasi .layer.anasayfa");
        sayfa.waitForTimeout(1200);
        assertThat(sayfa.locator("#hafta-paneli .karsilama").count()).as("karşılama yerinde kalır").isEqualTo(1);
        assertThat(sayfa.locator("#katman-haritasi .layer.anasayfa").getAttribute("aria-current")).isEqualTo("true");
        assertThat(konsolHatalari).isEmpty();
    }

    /** Yerel mod ({@code /api/ozellikler} taklit): site satırları (hesap, OpenRouter, Hakkında) çizilmez. */
    @Test
    void yerelModdaKarsilamaSiteSatirlariniGostermez() {
        sayfa.route(Pattern.compile(".*/api/ozellikler$"), r -> r.fulfill(new Route.FulfillOptions().setStatus(200)
                .setContentType("application/json").setBody("{\"site\":false,\"sunucuAi\":true,\"mulakat\":false}")));
        anaSayfa("/");
        karsilamaCizildi();
        String metin = sayfa.locator(".karsilama").innerText();
        assertThat(metin).contains("İlerlemen kaydedilir; istediğin zaman bırakır")
                .contains("Sağdaki AI öğretmen cevabı hemen vermez, soru sorarak düşündürür.")
                .doesNotContain("Hesap açman gerekmez").doesNotContain("OpenRouter");
        assertThat(sayfa.locator(".karsilama a[href=\"/hakkinda\"]").count()).isZero();
        assertThat(konsolHatalari).isEmpty();
    }

    /**
     * Faz 25.6 (ADR-0026 eki): sol menüde "Yazılım Temelleri" program menüsünden AYRI bölümdür (o menü kapalıyken de
     * görünür), satırları sunucunun bölümleridir. Satır uygulamanın İÇİNDE açılır: adres ve sol menü yerinde kalır, orta
     * panelde konu kartları çizilir. Konu açılınca anlatım ve sorular gelir; şıkka tıklayınca doğru/yanlış, doğru şık ve
     * açıklama görünür, kart başlığındaki sayaç güncellenir; "yeniden çöz" soruyu sıfırlar.
     */
    @Test
    void yazilimTemelleriUygulamaIcindeAcilirSolMenuYerindeKalir() {
        anaSayfa("/");
        sayfa.evaluate("() => { document.getElementById('egitim-menu').open = false; }");
        var menuBasligi = sayfa.locator("#temeller-menu > summary");
        assertThat(menuBasligi.isVisible()).as("program menüsü kapalıyken de görünür").isTrue();
        assertThat(menuBasligi.textContent()).startsWith("Yazılım Temelleri (");
        assertThat(sayfa.evaluate("() => document.getElementById('temeller-menu').compareDocumentPosition("
                + "document.getElementById('egitim-menu')) & Node.DOCUMENT_POSITION_FOLLOWING")).as("program haritasının üstünde")
                .isNotEqualTo(0);
        assertThat(sayfa.evaluate("() => document.getElementById('temeller-menu').open")).as("varsayılan kapalı").isEqualTo(false);
        menuBasligi.click();
        var satirlar = sayfa.locator("#temeller-haritasi button.layer.temel-alan");
        satirlar.first().waitFor();
        Number alanSayisi = (Number) sayfa.evaluate("async () => (await (await fetch('/api/temeller')).json()).length");
        assertThat(satirlar.count()).isEqualTo(alanSayisi.intValue()).isGreaterThan(1);
        String ilkAlan = satirlar.first().locator(".nm").textContent();
        String adres = sayfa.url();

        satirlar.first().focus();
        sayfa.keyboard().press("Enter");
        sayfa.waitForSelector(".temel-konu");
        assertThat(sayfa.url()).as("ayrı sayfaya gidilmez").isEqualTo(adres);
        assertThat(sayfa.locator(".week-head h2").textContent()).isEqualTo(ilkAlan);
        assertThat(sayfa.locator("#temeller-haritasi .layer.active").count()).isEqualTo(1);
        assertThat(sayfa.locator("#temeller-haritasi .layer.active").getAttribute("aria-current")).isEqualTo("true");
        assertThat(sayfa.locator("#katman-haritasi .layer.active").count()).as("hafta/ana sayfa aktif değil").isZero();
        assertThat(odakta("#temeller-haritasi .layer.active")).as("yeniden çizimde odak kaybolmaz").isTrue();
        assertThat(sayfa.locator("#temeller-haritasi").isVisible()).as("sol menü yerinde").isTrue();

        var kart = sayfa.locator(".temel-konu").first();
        kart.locator(".day-head").click();
        sayfa.waitForSelector(".temel-konu.open .tsoru");
        assertThat(kart.locator(".ders").innerText()).isNotBlank();
        String alanSlug = (String) sayfa.evaluate("() => durum.temelAktifAlan");
        String konuSlug = kart.getAttribute("data-konu");
        Number dogru = (Number) sayfa.evaluate("async ([a, k]) => (await (await fetch(`/api/temeller/${a}/${k}`)).json())"
                + ".sorular[0].dogruIndex", List.of(alanSlug, konuSlug));
        int d = dogru.intValue();
        int yanlis = (d + 1) % 4;
        // "Hata bildir" bu görünümü tanır: bölüm Yazılım Temelleri, konum açık bölüm ve konu (derin bağ biçimi)
        assertThat(sayfa.evaluate("() => hataBolumuTahmin()")).isEqualTo("temeller");
        assertThat(sayfa.evaluate("() => hataSayfasi()"))
                .isEqualTo("/?alan=temeller&bolum=" + alanSlug + "&konu=" + konuSlug);
        var soru = kart.locator(".tsoru").first();
        var siklar = soru.locator(".opt");
        assertThat(siklar.count()).isEqualTo(4);
        assertThat(soru.locator(".tsoru-cevap").isVisible()).as("cevap önce gizli").isFalse();

        siklar.nth(yanlis).click();
        assertThat(soru.getAttribute("class")).contains("bitti");
        assertThat(siklar.nth(d).getAttribute("class")).contains("dogru");
        assertThat(siklar.nth(yanlis).getAttribute("class")).contains("yanlis");
        assertThat(soru.locator(".tsoru-cevap").innerText()).contains("✗ Yanlış. Doğru cevap: " + "ABCD".charAt(d));
        assertThat(kart.locator(".dstat").textContent()).startsWith("0/");
        siklar.nth(d).click(); // tek cevap: ikinci tıklama sonucu değiştirmez
        assertThat(siklar.nth(yanlis).getAttribute("class")).contains("yanlis");

        soru.locator(".tsoru-tekrar").click();
        assertThat(soru.getAttribute("class")).doesNotContain("bitti");
        assertThat(soru.locator(".opt.dogru, .opt.yanlis").count()).isZero();
        siklar.nth(d).click();
        assertThat(soru.locator(".tsoru-cevap").innerText()).contains("✓ Doğru.");
        assertThat(kart.locator(".dstat").textContent()).startsWith("1/");
        assertThat(sayfa.locator("#hafta-paneli [style]").count()).as("satır içi stil yok (CSP)").isZero();

        // Başka bölüme geçip dönünce kartlar yeniden çizilir: cevaplanan soru aynı durumla gelir, sayaç onunla tutarlı
        satirlar.nth(1).click();
        sayfa.waitForSelector(".temel-konu");
        sayfa.locator("#temeller-haritasi button.layer.temel-alan").first().click();
        var donus = sayfa.locator(".temel-konu[data-konu=\"" + konuSlug + "\"]");
        donus.waitFor();
        donus.locator(".day-head").click();
        sayfa.waitForSelector(".temel-konu.open .tsoru");
        var ayniSoru = donus.locator(".tsoru").first();
        assertThat(ayniSoru.getAttribute("class")).contains("bitti");
        assertThat(ayniSoru.locator(".opt").nth(d).getAttribute("class")).contains("dogru");
        assertThat(ayniSoru.locator(".tsoru-cevap").innerText()).contains("✓ Doğru.");
        assertThat(donus.locator(".dstat").textContent()).startsWith("1/");
        assertThat(konsolHatalari).isEmpty();
    }

    /** İlk bölümün ilk konusunu açar; döner: o konunun ilk sorusunun doğru şıkkı. */
    private int ilkTemelKonusunuAc() {
        sayfa.evaluate("() => { document.getElementById('temeller-menu').open = true; }"); // tercih yeniden yüklemede kalır
        sayfa.locator("#temeller-haritasi button.layer.temel-alan").first().click();
        var kart = sayfa.locator(".temel-konu").first();
        kart.waitFor();
        kart.locator(".day-head").click();
        sayfa.waitForSelector(".temel-konu.open .tsoru");
        String alanSlug = (String) sayfa.evaluate("() => durum.temelAktifAlan");
        Number dogru = (Number) sayfa.evaluate("async ([a, k]) => (await (await fetch(`/api/temeller/${a}/${k}`)).json())"
                + ".sorular[0].dogruIndex", List.of(alanSlug, kart.getAttribute("data-konu")));
        return dogru.intValue();
    }

    /**
     * Faz 25.7 (ADR-0026 eki): Yazılım Temelleri cevabı sunucuda ziyaretçiye bağlı saklanır. Sayfa yeniden yüklenince
     * cevaplanan soru aynı durumla gelir; "yeniden çöz" kaydı siler, yeniden yüklemede soru cevapsızdır.
     */
    @Test
    void temelCevabiYenidenYuklemedeKalirYenidenCozSiler() {
        anaSayfa("/");
        int d = ilkTemelKonusunuAc();
        int yanlis = (d + 1) % 4;
        var soru = sayfa.locator(".temel-konu.open .tsoru").first();
        String soruId = soru.getAttribute("data-soru");
        assertThat(sayfa.locator(".temel-konu.open .qmeta", new Page.LocatorOptions()
                .setHasText("bu tarayıcıya bağlı saklanır")).count()).isEqualTo(1);
        var kayit = sayfa.waitForResponse(r -> r.url().endsWith("/api/temeller/cevap")
                && "POST".equals(r.request().method()), () -> soru.locator(".opt").nth(yanlis).click());
        assertThat(kayit.status()).isEqualTo(200);
        assertThat(((Number) sayfa.evaluate("async (id) => (await (await fetch('/api/temeller/cevaplar')).json())[id]",
                soruId)).intValue()).isEqualTo(yanlis);

        anaSayfa("/");
        ilkTemelKonusunuAc();
        var ayni = sayfa.locator(".temel-konu.open .tsoru").first();
        assertThat(ayni.getAttribute("class")).as("kayıtlı cevap geri gelir").contains("bitti");
        assertThat(ayni.locator(".opt").nth(yanlis).getAttribute("class")).contains("yanlis");
        assertThat(sayfa.locator(".temel-konu.open .dstat").textContent()).startsWith("0/");

        var silme = sayfa.waitForResponse(r -> r.url().contains("/api/temeller/cevap/")
                && "DELETE".equals(r.request().method()), () -> ayni.locator(".tsoru-tekrar").click());
        assertThat(silme.status()).isEqualTo(200);
        assertThat(sayfa.evaluate("async (id) => id in (await (await fetch('/api/temeller/cevaplar')).json())", soruId))
                .isEqualTo(false);
        anaSayfa("/");
        ilkTemelKonusunuAc();
        assertThat(sayfa.locator(".temel-konu.open .tsoru").first().getAttribute("class")).doesNotContain("bitti");
        assertThat(konsolHatalari).isEmpty();
    }

    /** Faz 25.7 (inceleme bulgusu): cevap yazması düşerse (ör. 429) sessiz kalmaz, kartta not görünür. */
    @Test
    void temelCevapKaydedilemezseKartaNotDuser() {
        anaSayfa("/");
        int d = ilkTemelKonusunuAc();
        sayfa.route(Pattern.compile(".*/api/temeller/cevap$"), r -> r.fulfill(new Route.FulfillOptions().setStatus(429)
                .setContentType("application/json").setBody("{\"hata\":\"Çok fazla istek\"}")));
        var soru = sayfa.locator(".temel-konu.open .tsoru").first();
        soru.locator(".opt").nth(d).click();
        soru.locator(".tsoru-kayit-hata").waitFor();
        assertThat(soru.locator(".tsoru-kayit-hata").textContent()).contains("kaydedilemedi");
        assertThat(soru.getAttribute("class")).as("ekran yine güncel").contains("bitti");
    }

    /**
     * Faz 25.7 (Codex bulgusu): Sıfırla, bekleyen temeller cevap yazmasını bitmeden göndermez; aksi halde sıfırlamadan
     * sonra varan kayıt silinen satırı geri yaratırdı. Cevap yazması askıdayken /api/sifirla isteği çıkmaz.
     */
    @Test
    void sifirlaBekleyenTemelCevapYazmasiniBekler() {
        anaSayfa("/");
        int d = ilkTemelKonusunuAc();
        var askida = new java.util.ArrayList<Route>();
        var sifirlaIstekleri = new java.util.concurrent.atomic.AtomicInteger();
        sayfa.route(Pattern.compile(".*/api/temeller/cevap$"), askida::add); // yanıt verilmez: yazma askıda
        sayfa.route(Pattern.compile(".*/api/sifirla$"), r -> {
            sifirlaIstekleri.incrementAndGet();
            r.fulfill(new Route.FulfillOptions().setStatus(200).setContentType("application/json").setBody("{}"));
        });
        sayfa.onDialog(Dialog::accept);
        sayfa.locator(".temel-konu.open .tsoru").first().locator(".opt").nth(d).click();
        sayfa.waitForCondition(() -> !askida.isEmpty());
        sayfa.locator("#sifirla-ac").click();
        sayfa.waitForTimeout(400);
        assertThat(sifirlaIstekleri.get()).as("cevap yazması bitmeden sıfırlama gitmez").isZero();
        sayfa.waitForRequest(Pattern.compile(".*/api/sifirla$"), () -> askida.get(0).fulfill(new Route.FulfillOptions()
                .setStatus(200).setContentType("application/json").setBody("{\"dogru\":true,\"dogruIndex\":" + d + "}")));
        sayfa.waitForCondition(() -> sifirlaIstekleri.get() == 1); // yazma bitince sıfırlama gider
    }

    /**
     * Faz 25.7: "AI ile açıkla" anahtarsız ziyaretçide istek atmaz, anahtar paneline yönlendiren ipucu gösterir;
     * anahtarlıyken anahtar yalnız bu isteğin başlığında gider ve AI metni HTML olarak değil düz metin olarak basılır.
     */
    @Test
    void temelAiAciklaAnahtarsizIpucuAnahtarliMetin() {
        List<String> aciklaIstekleri = Collections.synchronizedList(new ArrayList<>());
        String saldiri = "Çünkü <img src=x onerror=\"window.__xss=1\"><b>kalin</b>";
        sayfa.route(Pattern.compile(".*/api/temeller/acikla$"), r -> {
            aciklaIstekleri.add(String.valueOf(r.request().headers().get("x-openrouter-anahtar")) + "|"
                    + r.request().postData());
            r.fulfill(new Route.FulfillOptions().setStatus(200).setContentType("application/json")
                    .setBody("{\"aciklama\":" + jsonDizesi(saldiri) + "}"));
        });
        anaSayfa("/");
        int d = ilkTemelKonusunuAc();
        var soru = sayfa.locator(".temel-konu.open .tsoru").first();
        soru.locator(".opt").nth(d).click();
        soru.locator(".tsoru-ai-dugme").click();
        assertThat(soru.locator(".tsoru-ai-ipucu").textContent()).contains("OpenRouter").contains("sohbet panelinden");
        assertThat(aciklaIstekleri).as("anahtarsız istek atılmaz").isEmpty();

        sayfa.evaluate("(a) => sessionStorage.setItem('aio.openrouter', a)", TEST_ANAHTARI);
        soru.locator(".tsoru-ai-dugme").click();
        soru.locator(".tsoru-ai-metin").waitFor();
        assertThat(soru.locator(".tsoru-ai-metin").textContent()).isEqualTo(saldiri);
        assertThat(soru.locator(".tsoru-ai img, .tsoru-ai b").count()).isZero();
        assertThat(sayfa.evaluate("() => typeof window.__xss")).isEqualTo("undefined");
        assertThat(aciklaIstekleri).singleElement().asString().startsWith(TEST_ANAHTARI + "|")
                .contains("\"soruId\":\"" + soru.getAttribute("data-soru") + "\"").contains("\"secilenIndex\":" + d);
        assertThat(sayfa.locator("#hafta-paneli [style]").count()).as("satır içi stil yok (CSP)").isZero();
        assertThat(konsolHatalari).isEmpty();
    }

    /**
     * Faz 25.6: JS'siz konu sayfasındaki "Bu konuyu uygulamada çalış" bağlantısı (?alan=temeller&bolum=…&konu=…) o
     * bölümü ve konuyu açar; bilinmeyen değer DOM'a yazılmaz, ilk bölüme düşer. Uygulama içi arama konuları bulur.
     */
    @Test
    void temellerDerinBagVeAramadanAcilir() {
        anaSayfa("/?alan=temeller&bolum=spring-boot&konu=spring-ioc-di");
        sayfa.waitForSelector(".temel-konu.open .tsoru");
        assertThat(sayfa.locator(".temel-konu.open").getAttribute("data-konu")).isEqualTo("spring-ioc-di");
        assertThat(sayfa.locator("#temeller-haritasi .layer.active").getAttribute("data-anahtar"))
                .isEqualTo("temel-spring-boot");

        anaSayfa("/?alan=temeller&bolum=%3Cimg%20src%3Dx%3E&konu=yok");
        sayfa.waitForSelector(".temel-konu");
        assertThat(sayfa.locator("#temeller-haritasi .layer.active").getAttribute("data-anahtar"))
                .isEqualTo(sayfa.locator("#temeller-haritasi .layer").first().getAttribute("data-anahtar"));
        assertThat(sayfa.locator(".temel-konu.open").count()).isZero();
        assertThat(sayfa.content()).doesNotContain("<img src=\"x\">");

        // temeller sonuçları listenin sonunda: bölüm adıyla eşleşen onlarca konu hafta sonuçlarını dışarı itmez
        sayfa.fill("#arama-girdi", "sistem");
        sayfa.waitForSelector("#arama-sonuc .arama-satir");
        assertThat(sayfa.locator("#arama-sonuc .arama-tur").first().textContent()).isNotEqualTo("temel");
        assertThat(sayfa.locator("#arama-sonuc .arama-tur").allTextContents()).contains("hafta");
        sayfa.fill("#arama-girdi", "IoC");
        var sonuc = sayfa.locator("#arama-sonuc .arama-satir", new Page.LocatorOptions().setHasText("temel")).first();
        sonuc.click();
        sayfa.waitForSelector(".temel-konu.open .tsoru");
        assertThat(sayfa.locator(".week-head h2").textContent()).isNotBlank();
        assertThat(konsolHatalari).isEmpty();
    }

    /** Mobilde kartlar alt alta, birincil düğme kaydırmadan görünür; satır içi stil yok (CSP). */
    @Test
    void mobildeKarsilamaKartlariAltAltaDugmeKaydirmadanGorunur() {
        sayfaAc(MOBIL_GENISLIK);
        anaSayfa("/");
        karsilamaCizildi();
        var dugmeKutusu = sayfa.locator(".karsilama-kilavuz-btn").boundingBox();
        assertThat(dugmeKutusu.y + dugmeKutusu.height).as("Kılavuzu aç ilk ekranda").isLessThanOrEqualTo(844); // 844 px: yaygın telefon görünüm yüksekliği
        var kartlar = sayfa.locator(".karsilama-kart");
        assertThat(kartlar.nth(1).boundingBox().y).as("kartlar alt alta")
                .isGreaterThan(kartlar.nth(0).boundingBox().y + kartlar.nth(0).boundingBox().height - 1);
        assertThat(sayfa.locator(".karsilama [style]").count()).isZero();
        assertThat(konsolHatalari).isEmpty();
    }

    // ---------- görevler ve ilerleme kodu ----------

    @Test
    void okudumIleIsaretlenenGorevYenidenYuklemedeKalir() {
        anaSayfa("/?hafta=1&gun=1");
        var gun = sayfa.locator(".day[data-gun=\"1\"]");
        assertThat(gun.locator(".task.checked").count()).isZero();
        gun.locator("button.task-isaretle", new com.microsoft.playwright.Locator.LocatorOptions()
                .setHasText("Okudum ✓")).click();
        gun.locator(".task.checked").first().waitFor();
        sayfa.reload();
        sayfa.waitForSelector(".day[data-gun=\"1\"] .task");
        gun = sayfa.locator(".day[data-gun=\"1\"]");
        assertThat(gun.locator(".task.checked").count()).isEqualTo(1);
        assertThat(gun.locator(".task input[type=checkbox]").first().isChecked()).isTrue();
        assertThat(konsolHatalari).isEmpty();
    }

    @Test
    void ilerlemeKoduDiyaloguKodGosterir() {
        anaSayfa("/");
        sayfa.click("#kod-ac");
        sayfa.waitForFunction("() => { const v = document.getElementById('kod-deger').value;"
                + " return v && v !== 'yükleniyor…'; }");
        assertThat(sayfa.locator("#kod-dialog").isVisible()).isTrue();
        assertThat(sayfa.inputValue("#kod-deger")).matches("[A-Za-z0-9_-]{16,}");
        assertThat(sayfa.locator("#kod-mesaj").isHidden()).isTrue();
    }

    // ---------- okuma paneli bağlantıları (Faz 17.1) ----------

    /** Kaynak metnindeki başka bir kaynağa bağlantı aynı panelde açılır; sayfa adresi değişmez (önceden 404). */
    @Test
    void okumaPanelindekiKaynakBaglantisiAyniPaneldeAcilir() {
        anaSayfa("/");
        String adres = sayfa.url();
        sayfa.evaluate("() => { durum.okunanGorev = null; kaynakDrawerYukle(durum.kaynaklar.find("
                + "(k) => k.slug === 'ajan-mimarisi-desenleri')); }");
        var bag = sayfa.locator("#oku-drawer .oku-metin a[href=\"/kaynak/harness-mekanigi\"]").first();
        bag.waitFor();
        // Dış bağlantılar yeni sekmede ve opener'sız açılır.
        var dis = sayfa.locator("#oku-drawer .oku-metin a[href^=\"https://\"]").first();
        assertThat(dis.getAttribute("target")).isEqualTo("_blank");
        assertThat(dis.getAttribute("rel")).contains("noopener");

        bag.click();
        sayfa.waitForFunction("() => document.querySelector('#oku-drawer .oku-drawer-baslik').textContent"
                + ".startsWith('Harness Mekaniği') && !!document.querySelector('#oku-drawer .oku-metin')");
        assertThat(sayfa.url()).as("sayfa değişmedi").isEqualTo(adres);
        assertThat(sayfa.locator("#oku-drawer").isVisible()).isTrue();
        assertThat(sayfa.locator("#oku-drawer .oku-metin").innerText()).contains("Skill");
        assertThat(konsolHatalari).isEmpty();
    }

    /**
     * Görevden açılan okumada metindeki bağlantı izlenince görev bağlamı kaybolmaz: "← önceki" ile dönülür, başlık ve
     * "✓ Okudum" geri gelir. Panel kapanınca geçmiş silinir (yeniden açılışta geri düğmesi yok).
     */
    @Test
    void gorevOkumasindanBaglantiyaGidipGeriDonunceOkudumKalir() {
        // Görevin açtığı metin sabit bir /kaynak bağlantısı taşısın: test içerik değişikliğinden bağımsız.
        // Bağlantının hedefi (harness-mekanigi) gerçek sunucudan gelir.
        baglam.route(taban() + "/api/kaynak/**", r -> {
            if (r.request().url().endsWith("/api/kaynak/harness-mekanigi")) {
                r.resume();
                return;
            }
            String slug = r.request().url().replaceAll("^.*/api/kaynak/", "");
            r.fulfill(new Route.FulfillOptions().setStatus(200).setContentType("application/json")
                    .setBody("{\"slug\":\"" + slug + "\",\"baslik\":\"x\",\"yazar\":\"y\",\"tarih\":\"2026-01-01\","
                            + "\"url\":\"\",\"etiketler\":[1],\"html\":\"<p>Bkz. "
                            + "<a href=\\\"/kaynak/harness-mekanigi\\\">Harness Mekaniği</a></p>\"}"));
        });
        anaSayfa("/?hafta=1&gun=1");
        String okuDugmesi = ".day[data-gun=\"1\"] .task button.task-aksiyon.tip-oku:not(.task-isaretle)";
        sayfa.locator(okuDugmesi).first().click();
        sayfa.waitForSelector("#oku-drawer .oku-metin, #oku-drawer .oku-secim-liste");
        if (sayfa.locator("#oku-drawer .oku-secim-liste").count() > 0) { // eşleşme yoksa listeden seçtirir
            sayfa.locator("#oku-drawer .oku-secim-liste .kaynak-satir").first().click();
        }
        var okudum = sayfa.locator("#oku-drawer .oku-okudum-btn");
        okudum.waitFor();
        var baslik = sayfa.locator("#oku-drawer .oku-drawer-baslik");
        String ilkBaslik = baslik.textContent();
        var geri = sayfa.locator("#oku-drawer .oku-drawer-geri");
        assertThat(geri.isVisible()).as("geçmiş yokken geri düğmesi yok").isFalse();

        sayfa.locator("#oku-drawer .oku-metin a[href=\"/kaynak/harness-mekanigi\"]").click();
        sayfa.waitForFunction("() => document.querySelector('#oku-drawer .oku-drawer-baslik').textContent"
                + ".startsWith('Harness Mekaniği') && !!document.querySelector('#oku-drawer .oku-metin')");
        assertThat(okudum.count()).as("bağlantıyla açılan metin göreve bağlı değil").isZero();
        assertThat(geri.isVisible()).isTrue();
        assertThat(geri.textContent()).isEqualTo("← " + ilkBaslik);

        geri.click();
        okudum.waitFor();
        assertThat(baslik.textContent()).isEqualTo(ilkBaslik);
        assertThat(geri.isVisible()).as("geçmiş boşaldı").isFalse();

        // Kapanınca geçmiş silinir: bağlantıya git, kapat, görevden yeniden aç → geri düğmesi yok.
        sayfa.locator("#oku-drawer .oku-metin a[href=\"/kaynak/harness-mekanigi\"]").click();
        geri.waitFor();
        sayfa.keyboard().press("Escape");
        sayfa.locator("#oku-drawer").waitFor(new com.microsoft.playwright.Locator.WaitForOptions()
                .setState(com.microsoft.playwright.options.WaitForSelectorState.HIDDEN));
        sayfa.locator(okuDugmesi).first().click();
        sayfa.waitForSelector("#oku-drawer .oku-metin, #oku-drawer .oku-secim-liste");
        assertThat(geri.isVisible()).as("panel kapanınca geçmiş silinir").isFalse();
        assertThat(konsolHatalari).isEmpty();
    }

    // ---------- kaldığın yerden devam (Faz 17.1, Faz 24) ----------

    /** Görevleri bitmiş ama quiz'i geçilmemiş hafta "bitmiş" sayılmaz: açılış kilitli sonraki haftaya götürmez. */
    @Test
    void devamQuiziGecilmemisHaftayaGotururKilitliyeDegil() {
        baglam.route(taban() + "/api/program", r -> r.fulfill(new Route.FulfillOptions().setStatus(200)
                .setContentType("application/json").setBody("["
                        + "{\"no\":1,\"baslik\":\"H1\",\"hedef\":\"h\",\"toplamGorev\":2,\"tamamlananGorev\":2,"
                        + "\"ilerlemeYuzde\":100,\"sonQuizPuan\":40},"
                        + "{\"no\":2,\"baslik\":\"H2\",\"hedef\":\"h\",\"toplamGorev\":2,\"tamamlananGorev\":0,"
                        + "\"ilerlemeYuzde\":0,\"sonQuizPuan\":null}]")));
        anaSayfa("/");
        sayfa.waitForSelector(".week-head .tag");
        assertThat(sayfa.locator(".karsilama").count()).as("ilerleme var: karşılama yok").isZero();
        assertThat(sayfa.locator(".week-head .tag").textContent()).isEqualTo("Hafta 1");
        sayfa.click("#katman-haritasi .layer.anasayfa");
        var devam = sayfa.locator(".karsilama-hafta-btn");
        devam.waitFor();
        assertThat(devam.textContent()).isEqualTo("Hafta 1 ile devam et");
        assertThat(konsolHatalari).isEmpty();
    }

    // ---------- anahtar kartı ----------

    @Test
    void anahtarKaydedilirVeKaldirilir() {
        anaSayfa("/");
        assertThat(sayfa.locator("#chat-girdi").isHidden()).isTrue();
        sayfa.fill("#anahtar-girdi", "yanlis-anahtar");
        sayfa.click(".anahtar-kaydet");
        assertThat(sayfa.locator(".anahtar-hata").textContent()).contains("sk-or-");

        sayfa.fill("#anahtar-girdi", TEST_ANAHTARI);
        sayfa.click(".anahtar-kaydet");
        sayfa.locator("#chat-girdi").waitFor();
        assertThat(sayfa.locator("#chat-girdi").isEnabled()).isTrue();
        assertThat(sayfa.locator(".anahtar-kart").count()).isZero();
        assertThat(sayfa.locator("#anahtar-kaldir").isVisible()).isTrue();
        assertThat(depo("sessionStorage", "aio.openrouter")).isEqualTo(TEST_ANAHTARI);
        assertThat(depo("localStorage", "aio.openrouter")).as("hatırla işaretsiz → kalıcı depoya yazılmaz").isNull();

        sayfa.click("#anahtar-kaldir");
        sayfa.locator(".anahtar-kart").waitFor();
        assertThat(depo("sessionStorage", "aio.openrouter")).isNull();
        assertThat(sayfa.locator("#chat-girdi").isHidden()).isTrue();
        assertThat(konsolHatalari).isEmpty();
    }

    @Test
    void sohbetHataMetniHtmlOlarakDegilMetinOlarakBasilir() {
        baglam.addInitScript("try { sessionStorage.setItem('aio.openrouter', '" + TEST_ANAHTARI + "'); } catch (e) {}");
        String saldiri = "<img src=x onerror=\"window.__xss=1\"><b>kalin</b>";
        sayfa.route(Pattern.compile(".*/api/sohbet$"), r -> {
            if (!"POST".equals(r.request().method())) {
                r.fallback();
                return;
            }
            r.fulfill(new Route.FulfillOptions().setStatus(500).setContentType("application/json")
                    .setBody("{\"detay\":" + jsonDizesi(saldiri) + "}"));
        });
        anaSayfa("/");
        sayfa.fill("#chat-girdi", "merhaba öğretmen");
        sayfa.click("#chat-gonder");
        var hata = sayfa.locator(".msg.asistan", new Page.LocatorOptions().setHasText("Hata:"));
        hata.waitFor();
        assertThat(hata.textContent()).contains(saldiri);
        assertThat(sayfa.locator("#chat-mesajlar img").count()).isZero();
        assertThat(sayfa.locator("#chat-mesajlar b").count()).isZero();
        assertThat(sayfa.evaluate("() => typeof window.__xss")).isEqualTo("undefined");
    }

    // ---------- "OpenRouter ile bağlan" (OAuth PKCE, Faz 13) ----------

    /** openrouter.ai taklidi: yetkilendirme sayfası callback'e kod + state ile döner; anahtar ucu {@code key} verir. */
    private Map<String, String> openRouterTaklidi(int anahtarDurumu, String anahtarGovdesi,
                                                  AtomicReference<String> anahtarIstegi) {
        Map<String, String> yetki = new HashMap<>();
        baglam.route(Pattern.compile("^https://openrouter\\.ai/auth\\?.*"), r -> {
            yetki.putAll(sorgu(r.request().url()));
            String donus = yetki.get("callback_url") + "?code=TEST-KOD-123&state="
                    + java.net.URLEncoder.encode(yetki.getOrDefault("state", ""), StandardCharsets.UTF_8);
            r.fulfill(new Route.FulfillOptions().setStatus(302).setHeaders(Map.of("Location", donus)));
        });
        baglam.route("https://openrouter.ai/api/v1/auth/keys", r -> {
            Map<String, String> cors = Map.of("Access-Control-Allow-Origin", taban(),
                    "Access-Control-Allow-Methods", "POST", "Access-Control-Allow-Headers", "content-type");
            if ("OPTIONS".equals(r.request().method())) {
                r.fulfill(new Route.FulfillOptions().setStatus(204).setHeaders(cors));
                return;
            }
            anahtarIstegi.set(r.request().postData());
            r.fulfill(new Route.FulfillOptions().setStatus(anahtarDurumu).setHeaders(cors)
                    .setContentType("application/json").setBody(anahtarGovdesi));
        });
        return yetki;
    }

    @Test
    void openRouterIleBaglanPkceAkisiAnahtariYalnizTarayicidaSaklar() throws Exception {
        AtomicReference<String> anahtarIstegi = new AtomicReference<>();
        Map<String, String> yetki = openRouterTaklidi(200, "{\"key\":\"" + TEST_ANAHTARI + "\"}", anahtarIstegi);
        anaSayfa("/");
        sayfa.check("#anahtar-hatirla-kutu"); // "Bu cihazda hatırla" yönlendirmeden ÖNCE seçilir
        sayfa.click("#openrouter-baglan");
        sayfa.waitForSelector("#chat-girdi:not([hidden])");
        sayfa.waitForLoadState(LoadState.NETWORKIDLE);

        // yetkilendirme isteği: S256 meydan okuması + state + kök callback
        assertThat(yetki.get("callback_url")).isEqualTo(taban() + "/");
        assertThat(yetki.get("code_challenge_method")).isEqualTo("S256");
        assertThat(yetki.get("state")).matches("[A-Za-z0-9_-]{16,}");
        // anahtar değişimi: code + code_verifier + S256; meydan = base64url(SHA-256(doğrulayıcı))
        assertThat(anahtarIstegi.get()).as("anahtar ucuna POST gitti").isNotNull();
        var govde = new com.fasterxml.jackson.databind.ObjectMapper().readTree(anahtarIstegi.get());
        assertThat(govde.get("code").asText()).isEqualTo("TEST-KOD-123");
        assertThat(govde.get("code_challenge_method").asText()).isEqualTo("S256");
        String dogrulayici = govde.get("code_verifier").asText();
        assertThat(dogrulayici).matches("[A-Za-z0-9_-]{43,128}");
        byte[] ozet = MessageDigest.getInstance("SHA-256").digest(dogrulayici.getBytes(StandardCharsets.US_ASCII));
        assertThat(yetki.get("code_challenge"))
                .isEqualTo(Base64.getUrlEncoder().withoutPadding().encodeToString(ozet));

        // anahtar "hatırla" seçimine göre kalıcı depoda; doğrulayıcı/state temizlendi; URL'den kod silindi
        assertThat(depo("localStorage", "aio.openrouter")).isEqualTo(TEST_ANAHTARI);
        assertThat(depo("sessionStorage", "aio.openrouter")).isNull();
        assertThat(sayfa.evaluate("() => Object.keys(sessionStorage).filter(k => k.startsWith('aio.oauth')).length"))
                .isEqualTo(0);
        assertThat(sayfa.url()).isEqualTo(taban() + "/");
        assertThat(sayfa.locator("#chat-girdi").isEnabled()).isTrue();

        // anahtar sunucumuza hiçbir istekte gitmedi; konsola yazılmadı; gerçek ağa çıkılmadı
        synchronized (yerelIstekler) {
            for (Request r : yerelIstekler) {
                assertThat(r.url()).doesNotContain(TEST_ANAHTARI);
                assertThat(r.headers().toString()).as(r.url()).doesNotContain(TEST_ANAHTARI);
                assertThat(String.valueOf(r.postData())).as(r.url()).doesNotContain(TEST_ANAHTARI);
            }
        }
        assertThat(konsolMesajlari).noneMatch(m -> m.contains(TEST_ANAHTARI));
        assertThat(konsolHatalari).as("konsol hataları (connect-src CSP dahil)").isEmpty();
        assertThat(disIstekler).isEmpty();
    }

    @Test
    void openRouterAnahtarVermezseKartTurkceHataGosterir() {
        AtomicReference<String> anahtarIstegi = new AtomicReference<>();
        openRouterTaklidi(403, "{\"error\":\"invalid code\"}", anahtarIstegi);
        anaSayfa("/");
        sayfa.click("#openrouter-baglan");
        sayfa.waitForSelector(".anahtar-hata");
        assertThat(sayfa.locator(".anahtar-hata").textContent()).contains("OpenRouter");
        assertThat(anahtarIstegi.get()).isNotNull();
        assertThat(depo("sessionStorage", "aio.openrouter")).isNull();
        assertThat(depo("localStorage", "aio.openrouter")).isNull();
        assertThat(sayfa.url()).isEqualTo(taban() + "/");
        assertThat(disIstekler).isEmpty();
    }

    @Test
    void stateUyusmazsaAnahtarIstenmez() {
        AtomicReference<String> anahtarIstegi = new AtomicReference<>();
        openRouterTaklidi(200, "{\"key\":\"" + TEST_ANAHTARI + "\"}", anahtarIstegi);
        anaSayfa("/");
        sayfa.evaluate("() => { sessionStorage.setItem('aio.oauth.dogrulayici', 'x'.repeat(64));"
                + " sessionStorage.setItem('aio.oauth.durum', 'beklenen-durum-degeri'); }");
        anaSayfa("/?code=SALDIRGAN-KODU&state=baska-durum");
        assertThat(sayfa.locator(".anahtar-hata").textContent()).contains("doğrulanamadı");
        assertThat(anahtarIstegi.get()).as("state uyuşmazken anahtar ucu çağrılmaz").isNull();
        assertThat(depo("sessionStorage", "aio.openrouter")).isNull();
        assertThat(sayfa.url()).isEqualTo(taban() + "/");
    }

    /** İnceleme M1: doğrulayıcı yokken (başka sekmede başlatılmış) gelen kod URL'de kalmaz, kart uyarır. */
    @Test
    void dogrulayiciYokkenGelenKodUrldenSilinirVeUyarilir() {
        AtomicReference<String> anahtarIstegi = new AtomicReference<>();
        openRouterTaklidi(200, "{\"key\":\"" + TEST_ANAHTARI + "\"}", anahtarIstegi);
        anaSayfa("/?code=BASKA-SEKME-KODU&state=bir-durum&hafta=1");
        assertThat(sayfa.locator(".anahtar-hata").textContent()).contains("başka sekmede");
        assertThat(sayfa.url()).as("code/state silinir, diğer parametreler kalır").isEqualTo(taban() + "/?hafta=1");
        assertThat(anahtarIstegi.get()).isNull();
        assertThat(depo("sessionStorage", "aio.openrouter")).isNull();
    }

    /** İnceleme M3: /api/ozellikler alınamazsa (site bilinemez) OAuth dönüşü sessiz kalmaz, kod da URL'de kalmaz. */
    @Test
    void ozelliklerAlinamazsaOauthDonusuUyarir() {
        AtomicReference<String> anahtarIstegi = new AtomicReference<>();
        openRouterTaklidi(200, "{\"key\":\"" + TEST_ANAHTARI + "\"}", anahtarIstegi);
        anaSayfa("/");
        sayfa.evaluate("() => { sessionStorage.setItem('aio.oauth.dogrulayici', 'x'.repeat(64));"
                + " sessionStorage.setItem('aio.oauth.durum', 'durum-1'); }");
        sayfa.route(Pattern.compile(".*/api/ozellikler$"), r -> r.fulfill(new Route.FulfillOptions().setStatus(500)
                .setContentType("application/json").setBody("{}")));
        anaSayfa("/?code=GECERLI-KOD&state=durum-1");
        sayfa.locator("#chat-mesajlar .msg.sistem", new Page.LocatorOptions().setHasText("başka sekmede")).waitFor();
        assertThat(sayfa.url()).isEqualTo(taban() + "/");
        assertThat(anahtarIstegi.get()).isNull();
        assertThat(sayfa.evaluate("() => Object.keys(sessionStorage).filter(k => k.startsWith('aio.oauth')).length"))
                .isEqualTo(0);
    }

    /**
     * İnceleme M2: OpenRouter'dan "Geri" ile dönülünce sayfa bfcache'ten gelir, tıklanmış bağlan düğmesi pasif kalırdı.
     * Playwright bfcache'i kapattığından olay doğrudan tetiklenir ({@code pageshow}, {@code persisted: true}).
     */
    @Test
    void geriIleDonulunceBaglanDugmesiYenidenAcilir() {
        anaSayfa("/");
        sayfa.evaluate("() => { document.getElementById('openrouter-baglan').disabled = true; }");
        sayfa.evaluate("() => window.dispatchEvent(new PageTransitionEvent('pageshow', { persisted: true }))");
        assertThat(sayfa.locator("#openrouter-baglan").isEnabled()).isTrue();
        assertThat(konsolHatalari).isEmpty();
    }

    // ---------- Prompt Atölyesi: ai:true/false bayrağı ----------

    /** Sol menüden atölyeyi açar ve seçili bölümün kartlarını bekler. */
    private void atolyeAc() {
        sayfa.click("#katman-haritasi .layer.atolye");
        sayfa.locator(".atolye-kart").first().waitFor();
    }

    /** Sitede (sunucuAi=false) davranış değişmez: hiçbir kartta değerlendir düğmesi de not da yok. */
    @Test
    void sitedeAtolyedeAiDegerlendirDugmesiVeNotuYok() {
        anaSayfa("/");
        atolyeAc();
        assertThat(sayfa.locator(".week-goal").textContent()).contains("son \"birleştir\" alıştırmasını");
        assertThat(sayfa.locator(".atolye-ai-btn").count()).isZero();
        assertThat(sayfa.locator(".atolye-ai-not").count()).isZero();
        assertThat(konsolHatalari).isEmpty();
    }

    /**
     * Yerel mod (sunucuAi=true; {@code /api/ozellikler} taklit edilir): düğme yalnız ai:true alıştırmada (bölümün son
     * "birleştir"i), ai:false alıştırmalarda düğme yerine kısa not.
     */
    @Test
    void yerelModdaDegerlendirDugmesiYalnizAiAcikAlistirmada() {
        sayfa.route(Pattern.compile(".*/api/ozellikler$"), r -> r.fulfill(new Route.FulfillOptions().setStatus(200)
                .setContentType("application/json").setBody("{\"site\":false,\"sunucuAi\":true,\"mulakat\":false}")));
        anaSayfa("/");
        atolyeAc();
        var kartlar = sayfa.locator(".atolye-kart");
        int adet = kartlar.count();
        assertThat(adet).isGreaterThan(1);
        assertThat(sayfa.locator(".atolye-ai-btn").count()).isEqualTo(1);
        assertThat(kartlar.nth(adet - 1).locator(".atolye-ai-btn").count()).as("son kartta düğme").isEqualTo(1);
        assertThat(kartlar.nth(0).locator(".atolye-ai-btn").count()).as("ilk kartta düğme yok").isZero();
        assertThat(sayfa.locator(".atolye-ai-not").count()).isEqualTo(adet - 1);
        assertThat(kartlar.nth(0).locator(".atolye-ai-not").textContent()).contains("bölümün son alıştırmasını");
    }

    // ---------- güven sayfaları ve AI bildirimi (Faz 17.3) ----------

    static final String AI_NOTU = "AI Öğretmen bir yapay zekâdır, yanılabilir. Yalnız bu programın konularında yardım eder; borsa, haber gibi güncel bilgiye erişimi yoktur. Önemli bilgiyi ders metinleriyle doğrula.";

    /** Sohbet panelinde anahtar olsun olmasın her zaman görünen kısa not; sitede alt bilgide Hakkında + Gizlilik. */
    @Test
    void sohbetPanelindeAiNotuVeSitedeAltBilgiBaglantilari() {
        anaSayfa("/");
        var not = sayfa.locator(".chat-panel .ai-not");
        assertThat(not.isVisible()).as("anahtarsız panelde AI notu görünür").isTrue();
        assertThat(not.textContent().strip()).isEqualTo(AI_NOTU);
        var alt = sayfa.locator("footer.uygulama-alt");
        assertThat(alt.isVisible()).as("sitede alt bilgi görünür").isTrue();
        assertThat(alt.locator("a[href='/hakkinda']").textContent()).isEqualTo("Hakkında");
        assertThat(alt.locator("a[href='/gizlilik']").textContent()).isEqualTo("Gizlilik");

        // anahtar eklenince (sohbet açık) not yerinde kalır
        sayfa.fill("#anahtar-girdi", TEST_ANAHTARI);
        sayfa.click(".anahtar-kaydet");
        sayfa.locator("#chat-girdi").waitFor();
        assertThat(not.isVisible()).as("sohbet açıkken de AI notu görünür").isTrue();
        assertThat(konsolHatalari).isEmpty();
    }

    /** Yerel modda /hakkinda ve /gizlilik yok (yalnız site profili): alt bilgi gizli, AI notu yine görünür. */
    @Test
    void yerelModdaAltBilgiGizliAiNotuGorunur() {
        sayfa.route(Pattern.compile(".*/api/ozellikler$"), r -> r.fulfill(new Route.FulfillOptions().setStatus(200)
                .setContentType("application/json").setBody("{\"site\":false,\"sunucuAi\":true,\"mulakat\":false}")));
        anaSayfa("/");
        assertThat(sayfa.locator(".chat-panel .ai-not").isVisible()).isTrue();
        assertThat(sayfa.locator("footer.uygulama-alt").isVisible()).as("yerelde alt bilgi gizli").isFalse();
    }

    // ---------- Faz 17.4: okuma yardımları, atölye derin bağı, uygulama içi arama ----------

    private static final String GOVDE = "#oku-drawer .oku-drawer-govde";

    /** Başlık okuma panelinin görünür alanında mı (panel kaydırıldı, sayfa değil). */
    private boolean paneldeGorunur(String kimlik) {
        return (Boolean) sayfa.evaluate("(k) => { const g = document.querySelector('" + GOVDE + "');"
                + " const h = document.getElementById(k); const a = g.getBoundingClientRect();"
                + " const b = h.getBoundingClientRect(); return b.top >= a.top - 2 && b.top < a.bottom; }", kimlik);
    }

    /** İçindekiler bağlantısı ve metindeki #parça bağlantısı panel İÇİNDE kaydırır; sayfa adresi değişmez. */
    @Test
    void okumaPanelindeIcindekilerPanelIcindeKaydirirAdresDegismez() {
        anaSayfa("/");
        String adres = sayfa.url();
        sayfa.click("#katman-haritasi .layer.baslangic");
        sayfa.waitForSelector(GOVDE + " .oku-metin h2[id]");
        assertThat(sayfa.locator(GOVDE + " .okuma-sure").textContent()).matches("Tahmini okuma: [0-9]+ dk");
        var icindekiler = sayfa.locator(GOVDE + " details.icindekiler");
        assertThat(icindekiler.evaluate("(d) => d.open")).as("varsayılan katlı").isEqualTo(false);
        sayfa.click(GOVDE + " details.icindekiler > summary");
        sayfa.click(GOVDE + " details.icindekiler a[href=\"#b-baslamadan-once-kucuk-bir-anlasma\"]");
        sayfa.waitForFunction("() => document.querySelector('" + GOVDE + "').scrollTop > 200");
        sayfa.waitForFunction("(k) => { const g = document.querySelector('" + GOVDE + "');"
                + " return Math.abs(document.getElementById(k).getBoundingClientRect().top - g.getBoundingClientRect().top) < 40; }",
                "b-baslamadan-once-kucuk-bir-anlasma");
        assertThat(paneldeGorunur("b-baslamadan-once-kucuk-bir-anlasma")).isTrue();
        assertThat(sayfa.url()).as("adres (hash dahil) değişmedi").isEqualTo(adres);
        assertThat(sayfa.evaluate("() => window.scrollY")).as("arka sayfa kaymadı").isEqualTo(0);
        assertThat(odakta("#b-baslamadan-once-kucuk-bir-anlasma")).as("odak hedef başlıkta").isTrue();

        // metnin içindeki #parça bağlantısı da (yazarın iç bağlantısı) aynı yoldan
        sayfa.evaluate("() => { document.querySelector('" + GOVDE + "').scrollTop = 0;"
                + " const a = document.createElement('a'); a.href = '#b-oz-sinav-kendini-test-et'; a.id = 'test-parca';"
                + " a.textContent = 'öz-sınava git'; document.querySelector('" + GOVDE + " .oku-metin').prepend(a); }");
        sayfa.click("#test-parca");
        sayfa.waitForFunction("(k) => { const g = document.querySelector('" + GOVDE + "');"
                + " return Math.abs(document.getElementById(k).getBoundingClientRect().top - g.getBoundingClientRect().top) < 40; }",
                "b-oz-sinav-kendini-test-et");
        assertThat(sayfa.url()).isEqualTo(adres);
        assertThat(konsolHatalari).isEmpty();
    }

    /** {@code ?alan=atolye}: Prompt Atölyesi açılır, derin bağ sayılır (karşılama da kullanım penceresi de açılmaz). */
    @Test
    void alanAtolyeDerinBagiAtolyeyiAcarKilavuzAcilmaz() {
        sayfaAc(MASAUSTU_GENISLIK);
        anaSayfa("/?alan=atolye");
        sayfa.waitForSelector(".atolye-sekmeler");
        assertThat(sayfa.locator(".week-head h2").textContent()).isEqualTo("Prompt Atölyesi");
        assertThat(sayfa.locator("#katman-haritasi .layer.atolye.active").count()).isEqualTo(1);
        sayfa.waitForFunction("() => document.querySelector('#kilavuz [data-yalniz-yerel]').hidden");
        assertThat(kilavuzAcik()).as("derin bağla gelen ziyaretçiye kılavuz açılmaz").isFalse();
        assertThat(konsolHatalari).isEmpty();

        // bilinmeyen alan değeri: derin bağ sayılır, kaldığın hafta açılır (değer DOM'a yazılmaz)
        sayfaAc(MASAUSTU_GENISLIK);
        anaSayfa("/?alan=%3Cimg%20src%3Dx%3E");
        sayfa.waitForSelector(".day[data-gun=\"1\"] .day-head");
        assertThat(sayfa.locator(".atolye-sekmeler").count()).isZero();
        assertThat(sayfa.content()).doesNotContain("<img src=\"x\">");
        assertThat(konsolHatalari).isEmpty();
    }

    /** Arama: Türkçe büyük/küçük harf (İ → i) doğru eşleşir, sonuç sayısı duyurulur, sonuç okuma panelinde açılır. */
    @Test
    void aramaTurkceBuyukHarfleKaynakBulurVePaneldeAcar() {
        anaSayfa("/");
        assertThat(sayfa.locator("label[for=\"arama-girdi\"]").count()).as("etiketli girdi").isEqualTo(1);
        assertThat(sayfa.locator("#arama-durum").getAttribute("aria-live")).isEqualTo("polite");
        sayfa.fill("#arama-girdi", "GÜVENLİK");
        var sonuc = sayfa.locator("#arama-sonuc button", new Page.LocatorOptions().setHasText("Görsel Özet: Tabela"));
        sonuc.first().waitFor();
        assertThat(sayfa.locator("#arama-durum").textContent()).matches("[0-9]+ sonuç.*");
        // yazar adıyla da bulunur, hafta başlıkları da listelenir
        sayfa.fill("#arama-girdi", "hafta 4");
        sayfa.locator("#arama-sonuc button", new Page.LocatorOptions().setHasText("Hafta 4")).first().waitFor();
        sayfa.fill("#arama-girdi", "zzqqxx-yok");
        sayfa.waitForFunction("() => document.getElementById('arama-durum').textContent.startsWith('Sonuç yok')");
        assertThat(sayfa.locator("#arama-sonuc li").count()).isZero();

        sayfa.fill("#arama-girdi", "güvenlik");
        sonuc.first().waitFor();
        sonuc.first().focus();
        sayfa.keyboard().press("Enter");
        sayfa.waitForFunction("() => document.querySelector('#oku-drawer .oku-drawer-baslik').textContent"
                + ".startsWith('Hafta 4 Görsel Özet') && !!document.querySelector('#oku-drawer .oku-metin')");
        assertThat(konsolHatalari).isEmpty();
    }

    /**
     * Arama ASCII küçük harfle yazılan sorguda Türkçe büyük harfli başlığı bulur: "ai" → "AI …", "api" → "API …",
     * "kilavuz" → "Kılavuzu" (I/ı/i ve işaretler katlanır; yalnız tr küçük harf "AI"yı "aı" yapıp kaçırırdı).
     */
    @Test
    void aramaAsciiKucukHarfleTurkceBasliklariBulur() {
        anaSayfa("/");
        Map<String, String> beklenen = new java.util.LinkedHashMap<>();
        beklenen.put("ai", "AI Yönetişimi ve Uyum");
        beklenen.put("api", "API Tasarımı: REST ve gRPC");
        beklenen.put("kilavuz", "Başlangıç Kılavuzu");
        beklenen.put("KILAVUZ", "Başlangıç Kılavuzu");
        beklenen.put("yonetisim", "AI Yönetişimi ve Uyum");
        beklenen.put("GÜVENLİK", "Görsel Özet: Tabela");
        beklenen.forEach((sorgu, baslik) -> {
            sayfa.fill("#arama-girdi", sorgu);
            sayfa.locator("#arama-sonuc button", new Page.LocatorOptions().setHasText(baslik)).first()
                    .waitFor(new com.microsoft.playwright.Locator.WaitForOptions().setTimeout(3000));
        });
        assertThat(konsolHatalari).isEmpty();
    }

    /** Arama, yüklü haftanın gün başlıklarını da bulur; sonuç o günü açar. */
    @Test
    void aramaGunBasliginiBulurVeGunuAcar() {
        anaSayfa("/?hafta=1");
        sayfa.waitForSelector(".day[data-gun=\"1\"] .day-head");
        String baslik = sayfa.locator(".day[data-gun=\"1\"] .dtitle").textContent();
        String parca = baslik.substring(0, Math.min(12, baslik.length())).toUpperCase(new java.util.Locale("tr"));
        sayfa.fill("#arama-girdi", parca);
        var sonuc = sayfa.locator("#arama-sonuc button", new Page.LocatorOptions().setHasText("Gün 1:"));
        sonuc.first().waitFor();
        sonuc.first().click();
        sayfa.waitForSelector(".day[data-gun=\"1\"].open");
        assertThat(konsolHatalari).isEmpty();
    }

    // ---------- Faz 16: Mimarın Kütüphanesi ----------

    @SuppressWarnings("unchecked")
    private List<String> apiKutuphaneKodlari() {
        return (List<String>) sayfa.evaluate(
                "async () => (await (await fetch('/api/kutuphane')).json()).bolumler.map((b) => b.kod)");
    }

    /**
     * Sol menüdeki "Mimarın Kütüphanesi" satırı gerçek düğmedir (klavyeyle Enter); gruplar sunucunun sırasıyla
     * (content/kutuphane.md) çizilir, üye okuma panelinde açılır, satır etkin görünür.
     */
    @Test
    void kutuphaneMenudenKlavyeyleAcilirGruplarSiraylaUyeOkumaPanelindeAcilir() {
        anaSayfa("/");
        var satir = sayfa.locator("#katman-haritasi button.layer.kutuphane");
        assertThat(satir.count()).isEqualTo(1);
        assertThat(satir.textContent()).contains("Mimarın Kütüphanesi");
        satir.focus();
        sayfa.keyboard().press("Enter");
        sayfa.waitForSelector(".kutuphane-bolum");
        assertThat(sayfa.locator(".week-head h2").textContent()).isEqualTo("Mimarın Kütüphanesi");
        assertThat(sayfa.locator("#katman-haritasi .layer.kutuphane.active").count()).isEqualTo(1);
        assertThat(sayfa.locator("#katman-haritasi .layer.kutuphane").getAttribute("aria-current")).isEqualTo("true");
        // menü yeniden çizilse de klavye odağı kaybolmaz: yeni (etkin) kütüphane satırında
        assertThat(odakta("#katman-haritasi .layer.kutuphane")).as("odak kütüphane satırında").isTrue();
        @SuppressWarnings("unchecked")
        List<String> dom = (List<String>) sayfa.evaluate(
                "() => [...document.querySelectorAll('.kutuphane-bolum')].map((b) => b.dataset.kod)");
        assertThat(dom).isNotEmpty().isEqualTo(apiKutuphaneKodlari());

        var uye = sayfa.locator(".kutuphane-bolum[data-kod=\"temeller\"] button.kutuphane-uye",
                new Page.LocatorOptions().setHasText("SOLID"));
        uye.first().focus();
        sayfa.keyboard().press("Enter");
        sayfa.waitForFunction("() => document.querySelector('#oku-drawer .oku-drawer-baslik').textContent"
                + ".includes('SOLID') && !!document.querySelector('#oku-drawer .oku-metin')");
        assertThat(konsolHatalari).isEmpty();
    }

    /**
     * Satırın görünürlüğü sunucunun kurduğu kütüphaneden gelir ({@code /api/kutuphane} boş bölümle taklit edilir):
     * kaynak listesinde {@code kutuphane} alanı dolu olsa bile sunucu kütüphanesi boşsa satır yok.
     */
    @Test
    void uyeYoksaKutuphaneSatiriGizli() {
        baglam.route(u -> u.startsWith(taban() + "/api/kutuphane"), r -> r.fulfill(new Route.FulfillOptions()
                .setStatus(200).setContentType("application/json")
                .setBody("{\"baslik\":\"Mimarın Kütüphanesi\",\"aciklama\":\"\",\"bolumler\":[]}")));
        anaSayfa("/");
        assertThat(sayfa.locator("#katman-haritasi .layer.atolye").count()).isEqualTo(1);
        assertThat(sayfa.locator("#katman-haritasi .layer.kutuphane").count()).isZero();
        assertThat(konsolHatalari).isEmpty();
    }

    /** Atölye satırı da klavyeyle açılınca odak yeniden çizilen menüde, atölye satırında kalır (body'ye düşmez). */
    @Test
    void atolyeSatiriKlavyeyleAcilincaOdakKorunur() {
        anaSayfa("/");
        sayfa.focus("#katman-haritasi .layer.atolye");
        sayfa.keyboard().press("Enter");
        sayfa.waitForSelector("#katman-haritasi .layer.atolye.active");
        sayfa.locator(".atolye-kart").first().waitFor();
        assertThat(odakta("#katman-haritasi .layer.atolye")).as("odak atölye satırında").isTrue();
        assertThat(sayfa.evaluate("() => document.activeElement === document.body")).isEqualTo(false);
        assertThat(konsolHatalari).isEmpty();
    }

    /** İzin listesi dışındaki {@code ?alan} değeri (mülakat, HTML) hiçbir özel görünüm açmaz: kaldığın hafta (Hafta 1)
     *  açılır. Adres derin bağ biçiminde olduğu için karşılama da gösterilmez (Faz 24). */
    @Test
    void bilinmeyenAlanDerinBagiOzelGorunumAcmaz() {
        for (String alan : List.of("mulakat", "%3Cx%3E", "KUTUPHANE")) {
            sayfaAc(MASAUSTU_GENISLIK);
            anaSayfa("/?alan=" + alan);
            sayfa.waitForSelector(".day[data-gun=\"1\"] .day-head");
            assertThat(sayfa.locator(".kutuphane-bolum").count()).as(alan).isZero();
            assertThat(sayfa.locator(".atolye-sekmeler").count()).as(alan).isZero();
            assertThat(sayfa.locator(".karsilama").count()).as(alan).isZero();
            assertThat(sayfa.locator("#katman-haritasi .layer.active.atolye, #katman-haritasi .layer.active.kutuphane")
                    .count()).as(alan).isZero();
            assertThat(sayfa.content()).as(alan).doesNotContain("<x>");
            assertThat(konsolHatalari).as(alan).isEmpty();
        }
    }

    /** Üyelik haftayı değiştirmez: kütüphanedeki metin kendi haftasının kaynak listesinde de durur. */
    @Test
    void kutuphaneUyesiHaftasindaDaGorunur() {
        anaSayfa("/?hafta=5");
        sayfa.waitForSelector(".kaynak-blok .kaynak-katli-baslik");
        sayfa.click(".kaynak-blok .kaynak-katli-baslik");
        sayfa.locator(".kaynak-liste button.kaynak-satir", new Page.LocatorOptions().setHasText("SOLID")).first()
                .waitFor();
        assertThat(konsolHatalari).isEmpty();
    }

    /** {@code ?alan=kutuphane}: kütüphane açılır, derin bağ sayılır (karşılama da kullanım penceresi de açılmaz). */
    @Test
    void alanKutuphaneDerinBagiKutuphaneyiAcarKilavuzAcilmaz() {
        sayfaAc(MASAUSTU_GENISLIK);
        anaSayfa("/?alan=kutuphane");
        sayfa.waitForSelector(".kutuphane-bolum");
        assertThat(sayfa.locator(".week-head h2").textContent()).isEqualTo("Mimarın Kütüphanesi");
        sayfa.waitForFunction("() => document.querySelector('#kilavuz [data-yalniz-yerel]').hidden");
        assertThat(kilavuzAcik()).as("derin bağla gelen ziyaretçiye kılavuz açılmaz").isFalse();
        assertThat(konsolHatalari).isEmpty();
    }

    /** Arama: kütüphane üyesi "kütüphane" türüyle listelenir ve okuma panelinde açılır. */
    @Test
    void aramaKutuphaneUyesiniTuruyleGosterir() {
        anaSayfa("/");
        sayfa.fill("#arama-girdi", "solid");
        var sonuc = sayfa.locator("#arama-sonuc button", new Page.LocatorOptions().setHasText("SOLID"));
        sonuc.first().waitFor();
        assertThat(sonuc.first().locator(".arama-tur").textContent()).isEqualTo("kütüphane");
        sonuc.first().click();
        sayfa.waitForFunction("() => document.querySelector('#oku-drawer .oku-drawer-baslik').textContent"
                + ".includes('SOLID')");
        assertThat(konsolHatalari).isEmpty();
    }

    // ---------- Faz 19: sitede "Yaz" görevi ve atölye çizimi ----------

    static final String AI_DEGERLENDIRME_NOTU = "Bu bir AI değerlendirmesidir, yanılabilir.";

    /** Görevi sunucuda tamamlar (sayfanın kendi çerezleri + CSRF başlığıyla), sonra sayfayı yeniler. */
    private void gorevuSunucudaTamamla(int hafta, int gun, int index) {
        Object kod = sayfa.evaluate("async ([h, g, i]) => {"
                + " const m = document.cookie.match(/(?:^|;\\s*)XSRF-TOKEN=([^;]+)/);"
                + " const r = await fetch('/api/gorev/durum', { method: 'POST', headers: { 'Content-Type': 'application/json',"
                + " 'X-XSRF-TOKEN': m ? decodeURIComponent(m[1]) : '' },"
                + " body: JSON.stringify({ hafta: h, gun: g, gorevIndex: i, tamamlandi: true }) });"
                + " return r.status; }", List.of(hafta, gun, index));
        assertThat(((Number) kod).intValue()).isEqualTo(200);
        sayfa.reload();
        sayfa.waitForSelector(".day[data-gun=\"" + gun + "\"] .task");
    }

    /** Hafta 1, gün 1: görev 0 "oku", görev 1 "yaz" (5 madde). Görev 0 bitince görev 1'in düğmesine basar. */
    private void birinciGunYazGoreviniAc() {
        anaSayfa("/?hafta=1&gun=1");
        gorevuSunucudaTamamla(1, 1, 0);
        var yaz = sayfa.locator(".day[data-gun=\"1\"] .task").nth(1).locator("button.task-aksiyon");
        assertThat(yaz.textContent()).contains("Yaz");
        yaz.click();
        sayfa.locator(".calisma-kart").waitFor();
    }

    /** Yazma ekranı yazmaya odaklı: ne yazılacağı söylenir, ders yeniden basılmaz (kapalı, en altta, istenirse açılır). */
    @Test
    void yazGoreviEkraniYonergeGosterirDersKapaliVeEnAltta() {
        birinciGunYazGoreviniAc();
        assertThat(sayfa.locator(".calisma-yonerge").textContent()).contains("Ne yazacaksın?");
        var ders = sayfa.locator(".calisma-baglam");
        assertThat(ders.count()).isEqualTo(1);
        assertThat(ders.getAttribute("open")).as("ders kapalı gelir").isNull();
        assertThat(sayfa.locator(".calisma-baglam-ic").isVisible()).isFalse();
        Object sonda = sayfa.evaluate("() => document.querySelector('.calisma-kart').lastElementChild"
                + ".classList.contains('calisma-baglam')");
        assertThat(sonda).as("ders, yazma alanından ve düğmelerden sonra gelir").isEqualTo(true);
        ders.locator("summary").click();
        assertThat(sayfa.locator(".calisma-baglam-ic").isVisible()).as("istenirse açılır").isTrue();
    }

    /**
     * Hafta 1 yanıtında gün 1'in görevlerine örnek cevap koyar (gerçek içerik değişmez): {@code ornek} null ise
     * tüm görevlerde "" olur (içerik yazarları örnek eklese de "örneksiz" senaryo sabit kalır).
     */
    private void gun1GorevOrnegiVer(Integer gorevIndex, String ornek) {
        baglam.route(taban() + "/api/hafta/1", r -> {
            var yanit = r.fetch();
            try {
                var json = new com.fasterxml.jackson.databind.ObjectMapper().readTree(yanit.text());
                json.get("gunler").forEach(g -> g.get("gorevler").forEach(t -> {
                    var n = (com.fasterxml.jackson.databind.node.ObjectNode) t;
                    boolean hedef = g.get("gun").asInt() == 1 && gorevIndex != null && t.get("index").asInt() == gorevIndex;
                    n.put("ornek", hedef ? ornek : "");
                }));
                r.fulfill(new Route.FulfillOptions().setResponse(yanit).setBody(json.toString()));
            } catch (Exception e) {
                throw new IllegalStateException(e);
            }
        });
    }

    /** İçerikteki örnek cevap: yönergenin hemen altında, kapalı gelir; açılınca her satır ayrı ve düz metin. */
    @Test
    void yazGoreviOrnekCevabiKapaliGelirAcilincaSatirlariGosterir() {
        gun1GorevOrnegiVer(1, "AGENTS.md: derleme komutları\n<img src=x onerror=\"window.__xss=1\">");
        birinciGunYazGoreviniAc();
        var ornek = sayfa.locator("details.calisma-ornek");
        assertThat(ornek.count()).isEqualTo(1);
        assertThat(ornek.getAttribute("open")).as("örnek kapalı gelir").isNull();
        assertThat(ornek.locator("summary").textContent()).isEqualTo("💡 Örnek bir cevap görmek istersen aç");
        Object yonergedenSonra = sayfa.evaluate("() => document.querySelector('.calisma-yonerge')"
                + ".nextElementSibling.matches('details.calisma-ornek')");
        assertThat(yonergedenSonra).as("yönergenin hemen altında").isEqualTo(true);
        assertThat(ornek.locator(".calisma-ornek-satir").first().isVisible()).isFalse();

        ornek.locator("summary").click();
        assertThat(ornek.locator(".calisma-ornek-not").textContent()).contains("hayali bir sipariş servisi");
        var satirlar = ornek.locator(".calisma-ornek-satir");
        assertThat(satirlar.count()).isEqualTo(2);
        assertThat(satirlar.first().isVisible()).as("açılınca görünür").isTrue();
        assertThat(satirlar.allTextContents()).containsExactly(
                "AGENTS.md: derleme komutları", "<img src=x onerror=\"window.__xss=1\">");
        assertThat(ornek.locator("img").count()).as("düz metin, HTML olarak çizilmez").isZero();
        assertThat(sayfa.evaluate("() => window.__xss === undefined")).isEqualTo(true);
        assertThat(konsolHatalari).isEmpty();
    }

    /** Örneği olmayan görevde örnek kutusu hiç çizilmez. */
    @Test
    void ornegiOlmayanYazGorevindeOrnekKutusuYok() {
        gun1GorevOrnegiVer(null, null);
        birinciGunYazGoreviniAc();
        assertThat(sayfa.locator("details.calisma-ornek").count()).isZero();
        assertThat(konsolHatalari).isEmpty();
    }

    /** Sitede yaz görevi artık "Yaptım ✓" değil: çalışma alanı açılır, cevap sunucuda saklanır ve geri gelir. */
    @Test
    void sitedeYazGoreviCalismaAlaniAcarKaydetIsaretlerKayitliCevapGeriGelir() {
        birinciGunYazGoreviniAc();
        assertThat(sayfa.locator(".calisma-girdi").isVisible()).isTrue();
        assertThat(sayfa.locator(".calisma-kaydet").textContent()).contains("Kaydet ve işaretle");
        assertThat(sayfa.locator(".calisma-degerlendir").count()).as("anahtarsız: değerlendirme düğmesi yok").isZero();
        assertThat(sayfa.locator(".calisma-anahtar-ipucu").textContent()).contains("kendi OpenRouter anahtarını");
        assertThat(sayfa.locator(".calisma-arac").count()).as("sitede kapalı uçlara giden araçlar yok").isZero();

        String cevap = "1. Ortamı tasarlarım.\n2. Niyeti yazarım.";
        sayfa.fill(".calisma-girdi", cevap);
        sayfa.click(".calisma-kaydet");
        sayfa.locator(".calisma-tamam-not").waitFor();

        sayfa.click(".calisma-geri");
        var gun = sayfa.locator(".day[data-gun=\"1\"]");
        gun.locator(".task").nth(1).locator("input[type=checkbox]:checked").waitFor();

        sayfa.reload();
        sayfa.waitForSelector(".day[data-gun=\"1\"] .task");
        sayfa.locator(".day[data-gun=\"1\"] .task").nth(1).locator("button.task-aksiyon").click();
        sayfa.waitForFunction("(m) => document.querySelector('.calisma-girdi')"
                + " && document.querySelector('.calisma-girdi').value === m", cevap);
        assertThat(yerelIstekler).noneMatch(r -> r.headers().containsKey("x-openrouter-anahtar"));
        assertThat(konsolHatalari).isEmpty();
    }

    /** Anahtarlı ziyaretçi: "değerlendirt" düğmesi görünür, anahtar YALNIZ bu istekte gider, sonuçta AI notu var. */
    @Test
    void anahtarlaDegerlendirmeDugmesiAnahtariYalnizBuIstekteGonderirSonuctaAiNotu() {
        baglam.addInitScript("try { sessionStorage.setItem('aio.openrouter', '" + TEST_ANAHTARI + "'); } catch (e) {}");
        AtomicReference<String> giden = new AtomicReference<>();
        sayfa.route(Pattern.compile(".*/api/gorev/cevap/degerlendir$"), r -> {
            giden.set(r.request().headers().get("x-openrouter-anahtar"));
            r.fulfill(new Route.FulfillOptions().setStatus(200).setContentType("application/json")
                    .setBody("{\"tamamlandi\":true,\"degerlendirme\":{\"puan\":81,\"ozet\":"
                            + jsonDizesi("<img src=x onerror=\"window.__xss=1\">İyi") + ",\"dogru_noktalar\":[\"net\"],"
                            + "\"eksikler\":[],\"yanlis_anlamalar\":[]}}"));
        });
        birinciGunYazGoreviniAc();
        assertThat(sayfa.locator(".calisma-kaydet").isVisible()).isTrue();
        assertThat(sayfa.locator(".calisma-degerlendir").isVisible()).isTrue();
        assertThat(sayfa.locator(".calisma-anahtar-ipucu").count()).isZero();

        sayfa.fill(".calisma-girdi", "Benim cevabım.");
        sayfa.click(".calisma-degerlendir");
        sayfa.locator(".calisma-sonuc .dk").waitFor();

        assertThat(giden.get()).isEqualTo(TEST_ANAHTARI);
        assertThat(sayfa.locator(".calisma-sonuc .dk-puan").textContent()).isEqualTo("%81");
        assertThat(sayfa.locator(".calisma-sonuc .ai-degerlendirme-notu").textContent().strip())
                .isEqualTo(AI_DEGERLENDIRME_NOTU);
        assertThat(sayfa.locator(".calisma-sonuc img").count()).isZero();
        assertThat(sayfa.evaluate("() => typeof window.__xss")).isEqualTo("undefined");
        sayfa.locator(".calisma-tamam-not").waitFor();
        // anahtar başlığı yalnız sohbet ve değerlendirme isteklerinde (kayıt/okuma/görev uçlarında asla)
        assertThat(yerelIstekler).filteredOn(r -> r.headers().containsKey("x-openrouter-anahtar"))
                .allSatisfy(r -> assertThat(r.url()).matches(".*/api/(sohbet|gorev/cevap/degerlendir)$"));
        assertThat(konsolHatalari).isEmpty();
    }

    /** Atölye: bölümün giriş bloğu (sözlük) kapalı gelir (alıştırmaları aşağı itmez), açılınca görünür;
     *  ham **kalın** / ters tırnak işaretleri görünmez. */
    @Test
    void atolyeGirisBloguVeVurgularCizilir() {
        anaSayfa("/");
        atolyeAc();
        var giris = sayfa.locator(".atolye-giris");
        assertThat(giris.getAttribute("open")).as("giriş kapalı gelir").isNull();
        assertThat(sayfa.locator(".atolye-giris-ic").isVisible()).isFalse();
        giris.locator("summary").click();
        assertThat(sayfa.locator(".atolye-giris-ic").isVisible()).as("istenirse açılır").isTrue();
        assertThat(giris.textContent()).contains("Bu bölümde ne öğreneceksin?").contains("Önce sözlük.");
        assertThat(giris.locator("strong").count()).isGreaterThan(0);
        var ilkKart = sayfa.locator(".atolye-kart").first();
        assertThat(ilkKart.locator(".atolye-bolum-ic").first().textContent()).doesNotContain("**");
        assertThat(ilkKart.locator(".atolye-bolum-ic strong").count()).isGreaterThan(0);
        assertThat(konsolHatalari).isEmpty();
    }

    // ---------- Hata bildir (ADR-0023) ----------

    static final String HATA_KISA_MESAJ = "Biraz daha ayrıntı yazar mısın? (en az 10 karakter)";
    static final String HATA_TESEKKUR = "Teşekkürler, bildirimin bize ulaştı.";

    /** Sunucuda SMTP ayarlı gibi: yalnız {@code hataBildir} bayrağı taklit edilir (gerçek sitede bayrak false). */
    private void hataBildirAcikTaklit() {
        sayfa.route(Pattern.compile(".*/api/ozellikler$"), r -> r.fulfill(new Route.FulfillOptions().setStatus(200)
                .setContentType("application/json")
                .setBody("{\"site\":true,\"sunucuAi\":false,\"mulakat\":false,\"hataBildir\":true}")));
    }

    private boolean hataPenceresiAcik() {
        return (Boolean) sayfa.evaluate("() => document.getElementById('hata-dialog').open");
    }

    /** Test sunucusunda SMTP ayarı yok → bayrak false → üst barda düğme hiç yok, pencere açılmaz. */
    @Test
    void hataBildirKapaliykenDugmeYok() {
        anaSayfa("/");
        sayfa.waitForSelector("#kod-ac"); // site düğmeleri eklendi (karar verildi)
        assertThat(sayfa.locator("#hata-ac").count()).isZero();
        assertThat(hataPenceresiAcik()).isFalse();
        assertThat(yerelIstekler).noneMatch(r -> r.url().endsWith("/api/hata-bildir"));
        assertThat(konsolHatalari).isEmpty();
    }

    /** Açıkken: gün görünümünde "Ders metni" ön seçili; kısa metin istemcide uyarılır (istek yok); sunucu hatası pencerede
     *  görünür ve Gönder yeniden açılır; başarıda teşekkür metni gelir. Gönderilen sayfa uygulamanın konumudur. */
    @Test
    void hataBildirPenceresiOnSecerUyarirVeGonderir() throws Exception {
        hataBildirAcikTaklit();
        AtomicReference<String> giden = new AtomicReference<>();
        java.util.concurrent.atomic.AtomicInteger istekSayisi = new java.util.concurrent.atomic.AtomicInteger();
        sayfa.route(Pattern.compile(".*/api/hata-bildir$"), r -> {
            int n = istekSayisi.incrementAndGet();
            giden.set(r.request().postData());
            if (n == 1) {
                r.fulfill(new Route.FulfillOptions().setStatus(503).setContentType("application/json").setBody(
                        "{\"hata\":\"Bildirim şu an gönderilemedi, biraz sonra yeniden dene.\","
                                + "\"detay\":\"Bildirim şu an gönderilemedi, biraz sonra yeniden dene.\"}"));
            } else {
                r.fulfill(new Route.FulfillOptions().setStatus(202).setContentType("application/json")
                        .setBody("{\"durum\":\"alindi\"}"));
            }
        });
        anaSayfa("/?hafta=1&gun=1&email=gizli%40ornek.com&token=abc"); // adresteki yabancı parametre e-postaya gitmez
        sayfa.waitForSelector(".day[data-gun=\"1\"].open");
        sayfa.click("#hata-ac");
        assertThat(hataPenceresiAcik()).isTrue();
        assertThat(sayfa.inputValue("#hata-bolum")).isEqualTo("ders");
        assertThat((Boolean) sayfa.evaluate("() => document.activeElement.id === 'hata-metin'")).isTrue();

        sayfa.fill("#hata-metin", "kısa");
        sayfa.click("#hata-gonder");
        assertThat(sayfa.textContent("#hata-mesaj")).isEqualTo(HATA_KISA_MESAJ);
        assertThat(istekSayisi.get()).as("kısa metin sunucuya gitmez").isZero();

        String metin = "Hafta 1 Gün 1'deki ikinci paragrafta komutun adı yanlış yazılmış.";
        sayfa.fill("#hata-metin", metin);
        sayfa.click("#hata-gonder");
        sayfa.waitForFunction("() => document.getElementById('hata-mesaj').textContent.includes('gönderilemedi')");
        assertThat(sayfa.isEnabled("#hata-gonder")).as("hatadan sonra yeniden denenebilir").isTrue();
        assertThat(sayfa.locator("#hata-form").isVisible()).isTrue();

        sayfa.click("#hata-gonder");
        sayfa.locator("#hata-tesekkur").waitFor();
        assertThat(sayfa.textContent("#hata-tesekkur p").strip()).isEqualTo(HATA_TESEKKUR);
        assertThat(sayfa.locator("#hata-form").isVisible()).isFalse();
        Map<String, Object> govde = new com.fasterxml.jackson.databind.ObjectMapper().readValue(giden.get(),
                new com.fasterxml.jackson.core.type.TypeReference<Map<String, Object>>() { });
        assertThat(govde.get("bolum")).isEqualTo("ders");
        assertThat(govde.get("sayfa")).isEqualTo("/?hafta=1&gun=1");
        assertThat(govde.get("metin")).isEqualTo(metin);
        assertThat(govde.get("web")).isEqualTo("");
        assertThat(govde.keySet()).containsExactlyInAnyOrder("bolum", "sayfa", "metin", "web");

        sayfa.click("#hata-tesekkur button");
        assertThat(hataPenceresiAcik()).isFalse();
        // taklit 503'ün tarayıcı kaydı beklenir; başka hata (pageerror dahil) olmamalı
        assertThat(konsolHatalari).allMatch(m -> m.startsWith("Failed to load resource") && m.contains("503"));
    }

    /** Atölye görünümünde "Prompt Atölyesi" ön seçili; Escape pencereyi kapatır; bal küpü klavyeyle odaklanmaz. */
    @Test
    void hataBildirAtolyedeOnSecerVeEscapeIleKapanir() {
        hataBildirAcikTaklit();
        anaSayfa("/");
        atolyeAc();
        sayfa.click("#hata-ac");
        assertThat(hataPenceresiAcik()).isTrue();
        assertThat(sayfa.inputValue("#hata-bolum")).isEqualTo("atolye");
        assertThat(sayfa.getAttribute("#hata-web", "tabindex")).isEqualTo("-1");
        assertThat((Boolean) sayfa.evaluate("() => document.getElementById('hata-web').getBoundingClientRect().right <= 0"))
                .as("bal küpü ekranın dışında").isTrue();
        sayfa.keyboard().press("Escape");
        assertThat(hataPenceresiAcik()).isFalse();
        assertThat(konsolHatalari).isEmpty();
    }

    // ---------- yardımcılar ----------

    private static Map<String, String> sorgu(String url) {
        Map<String, String> m = new HashMap<>();
        String q = URI.create(url).getRawQuery();
        if (q == null) {
            return m;
        }
        for (String parca : q.split("&")) {
            int i = parca.indexOf('=');
            String ad = URLDecoder.decode(i < 0 ? parca : parca.substring(0, i), StandardCharsets.UTF_8);
            m.put(ad, i < 0 ? "" : URLDecoder.decode(parca.substring(i + 1), StandardCharsets.UTF_8));
        }
        return m;
    }

    private static String jsonDizesi(String s) {
        return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }

    // ---------- etkileşimli ders sahneleri ve sıcaklık oyun alanı (ADR-0024) ----------

    private static final String RAG_SAHNESI = ".day[data-gun=\"1\"] .ders figure.sahne[data-sahne=\"rag\"]";
    private static final String SIPARIS_DENEYI = ".day[data-gun=\"2\"] .ders figure.sahne[data-sahne=\"mimarisiparis\"]";

    @Test
    void siparisDeneyiSenaryolariVeAdimlariGosterir() {
        anaSayfa("/?hafta=6&gun=2");
        sayfa.waitForSelector(SIPARIS_DENEYI + ".sahne-etkin");
        var deney = sayfa.locator(SIPARIS_DENEYI);
        deney.locator(".sahne-siparis").click();
        assertThat(deney.locator(".sahne-sayac").textContent()).isEqualTo("Adım 3 / 6");
        assertThat(durumu("mimarisiparis-adim-2")).isEqualTo("gecmis");
        assertThat(durumu("mimarisiparis-adim-3")).isEqualTo("simdi");
        deney.locator(".sahne-ariza").click();
        assertThat(deney.locator(".sahne-sayac").textContent()).isEqualTo("Adım 4 / 6");
        assertThat(deney.locator(".sahne-metin").textContent()).contains("zaman aşımı");
        deney.locator(".sahne-yuk").click();
        assertThat(deney.locator(".sahne-sayac").textContent()).isEqualTo("Adım 5 / 6");
        assertThat(deney.locator(".sahne-metin").textContent()).contains("sipariş servisi tek kalırken");
        assertThat(deney.locator("#mimarisiparis-adim-5 rect").count()).isEqualTo(9);
        assertThat(svgYaziSayisi(deney, "S + Ö")).isEqualTo(4);
        assertThat(svgYaziSayisi(deney, "Sipariş")).isEqualTo(1);
        assertThat(svgYaziSayisi(deney, "Ödeme")).isEqualTo(4);
        assertThat(deney.locator("#mimarisiparis-adim-5").textContent())
                .contains("DEĞİŞMEZ", "3 uygulama", "3 ödeme");
        sayfa.waitForFunction("() => getComputedStyle(document.getElementById('mimarisiparis-adim-4')).opacity === '0'");
        sayfa.waitForFunction("() => getComputedStyle(document.getElementById('mimarisiparis-adim-1')).opacity === '1'");
        deney.locator(".sahne-ileri").click();
        assertThat(deney.locator(".sahne-metin").textContent()).contains("hangi mimariyi");
    }

    @Test
    void siparisDeneyiJsOlmadanTamAnlatimiGosterir() {
        sayfa.navigate(taban() + "/hafta/6/gun/2");
        var deney = sayfa.locator(SIPARIS_DENEYI.replace(".day[data-gun=\"2\"] .ders ", ""));
        assertThat(deney.locator(".sahne-adimlar li").count()).isEqualTo(6);
        assertThat(deney.locator(".sahne-adimlar").isVisible()).isTrue();
        assertThat(deney.locator(".sahne-siparis").count()).isZero();
    }

    @Test
    void siparisDeneyiMobildeKlavyeIleYatayKaydirilir() {
        sayfa.setViewportSize(MOBIL_GENISLIK, 900);
        anaSayfa("/?hafta=6&gun=2");
        sayfa.waitForSelector(SIPARIS_DENEYI + ".sahne-etkin");
        var deney = sayfa.locator(SIPARIS_DENEYI);
        var tuval = deney.locator(".sahne-tuval");
        assertThat(tuval.getAttribute("tabindex")).isEqualTo("0");
        assertThat(tuval.getAttribute("aria-label")).contains("kaydır");
        tuval.focus();
        sayfa.keyboard().press("ArrowRight");
        sayfa.waitForFunction("() => document.querySelector('figure[data-sahne=\"mimarisiparis\"] .sahne-tuval').scrollLeft > 0");
        assertThat(deney.locator(".sahne-sayac").textContent()).isEqualTo("Adım 1 / 6");
    }

    @Test
    void siparisDeneyiGenisEkrandaTuvalOdaktaykenOkTusuylaIlerler() {
        anaSayfa("/?hafta=6&gun=2");
        sayfa.waitForSelector(SIPARIS_DENEYI + ".sahne-etkin");
        var deney = sayfa.locator(SIPARIS_DENEYI);
        deney.evaluate("(f) => { f.style.width = '960px'; f.style.maxWidth = 'none'; }");
        var tuval = deney.locator(".sahne-tuval");
        tuval.focus();
        assertThat((int) tuval.evaluate("(t) => t.scrollWidth - t.clientWidth")).isZero();
        sayfa.keyboard().press("ArrowRight");
        assertThat(deney.locator(".sahne-sayac").textContent()).isEqualTo("Adım 2 / 6");
    }

    private String durumu(String kimlik) {
        return (String) sayfa.evaluate("(k) => document.getElementById(k).getAttribute('data-durum')", kimlik);
    }

    private int svgYaziSayisi(com.microsoft.playwright.Locator deney, String yazi) {
        return (int) deney.locator("#mimarisiparis-adim-5").evaluate(
                "(g, yazi) => [...g.querySelectorAll('text')].filter(t => t.textContent.trim() === yazi).length", yazi);
    }

    /** Hafta 8 Gün 1 (RAG) derin bağıyla açılır; sahne app.js ile zenginleşir. */
    private void ragSahnesiniAc() {
        anaSayfa("/?hafta=8&gun=1");
        sayfa.waitForSelector(RAG_SAHNESI + ".sahne-etkin");
    }

    @Test
    void sahneIleriGeriAdimMetniniVeGorunurluguDegistirir() {
        ragSahnesiniAc();
        var sahne = sayfa.locator(RAG_SAHNESI);
        var sayac = sahne.locator(".sahne-sayac");
        var metin = sahne.locator(".sahne-metin");
        var geri = sahne.locator(".sahne-geri");
        var ileri = sahne.locator(".sahne-ileri");
        assertThat(sayac.textContent()).isEqualTo("Adım 1 / 6");
        assertThat(metin.textContent()).contains("Parçala");
        assertThat(geri.isDisabled()).as("ilk adımda Geri kapalı").isTrue();
        assertThat(durumu("rag-adim-1")).isEqualTo("simdi");
        assertThat(durumu("rag-adim-2")).isEqualTo("gelecek");
        sayfa.waitForFunction("() => getComputedStyle(document.getElementById('rag-adim-6')).opacity === '0'");
        assertThat(sahne.locator(".sahne-anlatim").getAttribute("aria-live")).isEqualTo("polite");
        assertThat(sahne.locator(".sahne-tum").isVisible()).as("tam liste katlı ayrıntıda").isTrue();
        assertThat(sahne.locator(".sahne-tum ol.sahne-adimlar").isVisible()).as("katlı liste kapalı").isFalse();

        ileri.click();
        assertThat(sayac.textContent()).isEqualTo("Adım 2 / 6");
        assertThat(metin.textContent()).contains("Vektöre çevir");
        assertThat(durumu("rag-adim-1")).isEqualTo("gecmis");
        assertThat(durumu("rag-adim-2")).isEqualTo("simdi");
        assertThat(durumu("rag-adim-3")).isEqualTo("gelecek");
        assertThat(geri.isDisabled()).isFalse();

        geri.click();
        assertThat(sayac.textContent()).isEqualTo("Adım 1 / 6");
        assertThat(durumu("rag-adim-2")).isEqualTo("gelecek");

        for (int i = 0; i < 5; i++) {
            ileri.click();
        }
        assertThat(sayac.textContent()).isEqualTo("Adım 6 / 6");
        assertThat(ileri.isDisabled()).as("son adımda İleri kapalı").isTrue();
        assertThat(odakta(RAG_SAHNESI + " .sahne-geri")).as("odak kaybolmaz, Geri'ye geçer").isTrue();
        assertThat(durumu("rag-adim-6")).isEqualTo("simdi");
        sayfa.waitForFunction("() => getComputedStyle(document.getElementById('rag-adim-6')).opacity === '1'");
        assertThat(konsolHatalari).as("konsol hataları (CSP ihlali dahil)").isEmpty();
    }

    @Test
    void sahneOkTuslariylaGezilirVeGenisEkrandaAnlatimYanda() {
        ragSahnesiniAc();
        var sahne = sayfa.locator(RAG_SAHNESI);
        sahne.focus();
        assertThat(odakta(RAG_SAHNESI)).as("sahne klavyeyle odaklanır").isTrue();
        odakHalkasiGorunur("sahne");
        sayfa.keyboard().press("ArrowRight");
        sayfa.keyboard().press("ArrowRight");
        assertThat(sahne.locator(".sahne-sayac").textContent()).isEqualTo("Adım 3 / 6");
        sayfa.keyboard().press("ArrowLeft");
        assertThat(sahne.locator(".sahne-sayac").textContent()).isEqualTo("Adım 2 / 6");
        sayfa.keyboard().press("ArrowLeft");
        sayfa.keyboard().press("ArrowLeft");
        assertThat(sahne.locator(".sahne-sayac").textContent()).as("ilk adımın gerisine gidilmez").isEqualTo("Adım 1 / 6");
        // düğmeden de ok tuşu çalışır
        sahne.locator(".sahne-ileri").focus();
        sayfa.keyboard().press("ArrowRight");
        assertThat(sahne.locator(".sahne-sayac").textContent()).isEqualTo("Adım 2 / 6");
        // Yerleşim sahnenin KENDİ genişliğine göre (container query, ≥ 720 px): sahne genişse anlatım diyagramın
        // yanında, darsa altında. Üç sütunlu uygulamada orta sütun bu genişliğe ulaşmaz (diyagram küçülüp
        // okunmaz olmasın diye bilinçli): orada anlatım altta.
        assertThat(anlatimYanda(sahne)).as("uygulama orta sütunu (1280 px): anlatım altta").isFalse();
        sahne.evaluate("(f) => { f.style.width = '960px'; f.style.maxWidth = 'none'; }");
        assertThat(anlatimYanda(sahne)).as("geniş sahne: anlatım yanda").isTrue();
        sahne.evaluate("(f) => { f.style.width = ''; f.style.maxWidth = ''; }");
        sayfa.setViewportSize(MOBIL_GENISLIK, 900);
        assertThat(anlatimYanda(sahne)).as("mobil: anlatım altta").isFalse();
        assertThat(konsolHatalari).isEmpty();
    }

    /** Aynı sayfadaki iki sahne birbirinden bağımsızdır (kimlik deseni yalnız kendi SVG'sinde aranır). */
    @Test
    void ikiSahneBirbirindenBagimsiz() {
        baglam.route(taban() + "/api/hafta/8", r -> {
            var yanit = r.fetch();
            try {
                var json = new com.fasterxml.jackson.databind.ObjectMapper().readTree(yanit.text());
                json.get("gunler").forEach(g -> {
                    if (g.get("gun").asInt() == 1) {
                        String html = g.get("dersHtml").asText();
                        int bas = html.indexOf("<figure class=\"sahne\"");
                        String kopya = html.substring(bas, html.indexOf("</figure>", bas) + "</figure>".length())
                                .replace("data-sahne=\"rag\"", "data-sahne=\"ragb\"").replace("id=\"rag-", "id=\"ragb-")
                                .replace("url(#rag-", "url(#ragb-");
                        ((com.fasterxml.jackson.databind.node.ObjectNode) g).put("dersHtml", html + kopya);
                    }
                });
                r.fulfill(new Route.FulfillOptions().setResponse(yanit).setBody(json.toString()));
            } catch (Exception e) {
                throw new IllegalStateException(e);
            }
        });
        anaSayfa("/?hafta=8&gun=1");
        sayfa.waitForSelector(".day[data-gun=\"1\"] figure.sahne[data-sahne=\"ragb\"].sahne-etkin");
        var birinci = sayfa.locator(RAG_SAHNESI);
        var ikinci = sayfa.locator(".day[data-gun=\"1\"] figure.sahne[data-sahne=\"ragb\"]");
        birinci.locator(".sahne-ileri").click();
        birinci.locator(".sahne-ileri").click();
        assertThat(birinci.locator(".sahne-sayac").textContent()).isEqualTo("Adım 3 / 6");
        assertThat(ikinci.locator(".sahne-sayac").textContent()).isEqualTo("Adım 1 / 6");
        assertThat(durumu("rag-adim-3")).isEqualTo("simdi");
        assertThat(durumu("ragb-adim-3")).isEqualTo("gelecek");
        assertThat(konsolHatalari).isEmpty();
    }

    /** Anlatım sütunu diyagramın sağında mı (aynı satır) yoksa altında mı? */
    private boolean anlatimYanda(com.microsoft.playwright.Locator sahne) {
        var tuval = sahne.locator(".sahne-tuval").boundingBox();
        var yan = sahne.locator(".sahne-yan").boundingBox();
        if (yan.x >= tuval.x + tuval.width - 1) {
            return true;
        }
        assertThat(yan.y).as("yanda değilse altta").isGreaterThanOrEqualTo(tuval.y + tuval.height - 1);
        return false;
    }

    private double yuzdeDegeri(String metin) {
        return Double.parseDouble(metin.replace("%", "").replace(',', '.').strip());
    }

    @Test
    void sicaklikKaydiricisiOlasiliklariDegistirirOrnekleSecimGosterir() {
        anaSayfa("/?hafta=7&gun=3");
        String oyun = ".day[data-gun=\"3\"] .ders figure.sicaklik";
        sayfa.waitForSelector(oyun + ".sicaklik-etkin");
        var alan = sayfa.locator(oyun);
        var ilkYuzde = alan.locator(".sicaklik-yuzde").first();
        assertThat(alan.locator(".sicaklik-satir").count()).isEqualTo(7);
        assertThat(alan.locator(".sicaklik-tablo").isVisible()).as("JS'li hâlde tablo yerine çubuklar").isFalse();
        // T = 1: sunucunun JS'siz tablosuyla aynı sayı
        String sunucu = alan.locator(".sicaklik-tablo tbody tr").first().locator("td").nth(2).textContent();
        assertThat(ilkYuzde.textContent()).isEqualTo(sunucu);
        assertThat(alan.locator(".sicaklik-deger").textContent()).isEqualTo("1,0");
        double t1 = yuzdeDegeri(ilkYuzde.textContent());

        alan.locator("input[type=range]").fill("0.1");
        assertThat(alan.locator(".sicaklik-deger").textContent()).isEqualTo("0,1");
        assertThat(yuzdeDegeri(ilkYuzde.textContent())).as("düşük sıcaklık: en olası aday baskın").isGreaterThan(99.0);
        assertThat(yuzdeDegeri(alan.locator(".sicaklik-yuzde").last().textContent())).isLessThan(0.1);

        alan.locator("input[type=range]").fill("2");
        assertThat(yuzdeDegeri(ilkYuzde.textContent())).as("yüksek sıcaklık: dağılım düzleşir").isLessThan(t1);
        // çubuk genişliği CSSOM ile (satır içi style özniteliği CSP'ye takılmaz, yine de yüzdeyle aynı)
        Object genislik = alan.locator(".sicaklik-dolgu").first().evaluate("(e) => e.style.width");
        assertThat(String.valueOf(genislik)).endsWith("%");

        alan.locator(".sicaklik-ornekle").click();
        assertThat(alan.locator(".sicaklik-sonuc").textContent()).contains("seçti");
        assertThat(alan.locator(".sicaklik-satir.secildi").count()).isEqualTo(1);
        assertThat(alan.locator(".sicaklik-gecmis").textContent()).startsWith("Son örnekler (sıcaklık 2,0)");
        assertThat(konsolHatalari).as("konsol hataları (CSP ihlali dahil)").isEmpty();
        assertThat(disIstekler).as("oyun alanı ağ isteği yapmaz").isEmpty();
    }

    /** Herkese açık, JS'siz ders sayfası (script-src 'none'): bütün diyagram ve numaralı adımlar görünür. */
    @Test
    void jssizHerkeseAcikSayfadaSahneTamListeVeTabloGorunur() {
        sayfa.navigate(taban() + "/hafta/8/gun/1");
        var sahne = sayfa.locator("figure.sahne[data-sahne=\"rag\"]");
        assertThat(sahne.getAttribute("class")).doesNotContain("sahne-etkin");
        var maddeler = sahne.locator("ol.sahne-adimlar > li");
        assertThat(maddeler.count()).isEqualTo(6);
        for (int i = 0; i < 6; i++) {
            assertThat(maddeler.nth(i).isVisible()).isTrue();
        }
        assertThat(sahne.locator("#rag-adim-6").isVisible()).as("son adımın öğeleri de çizili").isTrue();
        assertThat(sahne.locator(".sahne-ileri").count()).isZero();

        sayfa.navigate(taban() + "/hafta/7/gun/3");
        var tablo = sayfa.locator("figure.sicaklik table.sicaklik-tablo");
        assertThat(tablo.isVisible()).isTrue();
        assertThat(tablo.locator("tbody tr").count()).isEqualTo(7);
        assertThat(tablo.locator("tbody tr").first().textContent()).contains("kahve").contains("%");
        assertThat(sayfa.locator("input[type=range]").count()).isZero();
    }

}
