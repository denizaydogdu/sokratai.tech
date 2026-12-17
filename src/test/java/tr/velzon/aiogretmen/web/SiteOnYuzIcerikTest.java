package tr.velzon.aiogretmen.web;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Faz 10 (ADR-0017) ön yüz sözleşmesi — statik dosyaların içerik iddiaları.
 * Tarayıcı davranışı {@link OnYuzDavranisTest}'te gerçek tarayıcıyla sınanır (ADR-0021; anahtar kartı, "Okudum ✓",
 * ilerleme kodu, OpenRouter ile bağlan, XSS); burada yalnız davranış testinin göremeyeceği kurallar tutulur:
 * ziyaretçi anahtarı TEK çağrı noktasından (sohbet) gider, açılış sunucu kullanım ucuna bağlı değildir,
 * site metinleri nötrdür ve kaldırılan kimlik sistemine ait ölü kalıntı yoktur.
 */
class SiteOnYuzIcerikTest {

    private static final Path STATIK = Path.of("src/main/resources/static");

    private static String oku(String ad) throws IOException {
        return Files.readString(STATIK.resolve(ad));
    }

    private static int say(String metin, String aranan) {
        Matcher m = Pattern.compile(Pattern.quote(aranan)).matcher(metin);
        int n = 0;
        while (m.find()) n++;
        return n;
    }

    /**
     * Anahtar başlığı app.js'te tek yerde ({@code anahtarliBasliklar}) kurulur ve yalnız üç uca gider: sohbet,
     * (Faz 19, ADR-0022) yaz görevi değerlendirmesi ve (Faz 25.7, ADR-0026 eki) Yazılım Temelleri AI açıklaması.
     * Başka bir uca sızmanın en ucuz bekçisi.
     */
    @Test
    void anahtarBasligiTekCagriNoktasinda() throws IOException {
        String app = oku("app.js");
        assertThat(say(app, "X-OpenRouter-Anahtar")).isEqualTo(1);
        int tanim = app.indexOf("function anahtarliBasliklar(");
        assertThat(tanim).isPositive();
        int baslik = app.indexOf("X-OpenRouter-Anahtar");
        assertThat(baslik).isBetween(tanim, app.indexOf("\n}", tanim));
        // tanım + üç çağrı; her çağrı izinli uçlardan birinin hemen yanında
        assertThat(say(app, "anahtarliBasliklar(")).isEqualTo(4);
        int cagri = app.indexOf("anahtarliBasliklar(", tanim + 1);
        int izinli = 0;
        while (cagri >= 0) {
            String once = app.substring(Math.max(0, cagri - 300), cagri);
            if (once.contains("\"/api/sohbet\"") || once.contains("\"/api/gorev/cevap/degerlendir\"")
                    || once.contains("\"/api/temeller/acikla\"")) {
                izinli++;
            }
            cagri = app.indexOf("anahtarliBasliklar(", cagri + 1);
        }
        assertThat(izinli).isEqualTo(3);
        // mülakat modülü anahtarı hiç bilmez
        assertThat(oku("mulakat.js")).doesNotContain("X-OpenRouter-Anahtar").doesNotContain("aio.openrouter");
    }

    /**
     * Faz 19 QA bulguları: (1) yanıt geldiğinde başka haftaya geçilmişse yanlış haftanın görevi işaretlenmesin:
     * hafta istek anında alınır ve {@code gorevYereldeTamamlandi}'ye verilir; (2) "Cevabın kaydedildi" ancak 401'de
     * söylenir (ANAHTAR_GEREKLI/BICIMI'de sunucu hiçbir şey yazmaz); (3) değerlendirme sürerken kaydet düğmesi kilitli.
     */
    @Test
    void yazGoreviYanitiIstekHaftasinaVeGercegeGoreIsler() throws IOException {
        String app = oku("app.js");
        assertThat(app).contains("async function gorevYereldeTamamlandi(hafta, gun, gorevIndex)");
        assertThat(say(app, "gorevYereldeTamamlandi(hafta, gv.gun, gv.index)")).isEqualTo(2);
        int fn = app.indexOf("async function gorevYereldeTamamlandi(");
        assertThat(app.substring(fn, app.indexOf("\n}", fn))).doesNotContain("sohbetHaftasi()");
        assertThat(app).contains("(h.status === 401 ? \" Cevabın kaydedildi;")
                .doesNotContain("(anahtarHatasi ? \" Cevabın kaydedildi");
        int deg = app.indexOf("async function siteCalismaDegerlendir(");
        String govde = app.substring(deg, app.indexOf("\n}", deg));
        assertThat(govde).contains("kaydetBtn.disabled = true").contains("kaydetBtn.disabled = false");
    }

    /**
     * Geç dönen 401 (eski anahtarla gönderilmiş istek) bu arada kaydedilmiş YENİ anahtarı silmez:
     * silme, gönderim anındaki anahtar hâlâ kayıtlıysa yapılır (compare-and-clear).
     */
    @Test
    void gecDonen401YeniAnahtariSilmez() throws IOException {
        String app = oku("app.js");
        // her anahtar hatası dalı (sohbet + Faz 19 değerlendirme + Faz 25.7 AI açıklaması) aynı kurala uyar
        assertThat(say(app, "h.status === 401 ||")).isEqualTo(3);
        for (int hataDali = app.indexOf("h.status === 401 ||"); hataDali >= 0;
             hataDali = app.indexOf("h.status === 401 ||", hataDali + 1)) {
            int karsilastir = app.indexOf("if (anahtarOku() === anahtar)", hataDali);
            int sil = app.indexOf("anahtarSil();", hataDali);
            assertThat(karsilastir).isPositive();
            assertThat(karsilastir).isLessThan(sil); // silme yalnız karşılaştırmanın içinde
        }
    }

    /**
     * Tech-debt #10: istek sürerken anahtar değişirse ({@code anahtarDegisti} paneli yeniden çizer, "düşünüyor…"
     * düğümü ayrılır) geç gelen cevap/hata eski düğüme yazılmaz ve panele eklenmez; "anahtar nesli" karşılaştırılır,
     * yerine tek satırlık görünür bilgi eklenir.
     */
    @Test
    void eskiAnahtarinCevabiYeniPaneleEklenmez() throws IOException {
        String app = oku("app.js");
        int degisti = app.indexOf("function anahtarDegisti(");
        assertThat(degisti).isPositive();
        assertThat(app.substring(degisti, app.indexOf("\n}", degisti))).contains("anahtarNesli++");

        int gonder = app.indexOf("async function gonder(");
        String govde = app.substring(gonder, app.indexOf("\n}", gonder));
        assertThat(govde).contains("const anahtarNesil = anahtarNesli;");
        int basariKontrol = govde.indexOf("anahtarNesil !== anahtarNesli");
        assertThat(basariKontrol).as("başarı yolunda nesil kontrolü").isPositive()
                .isLessThan(govde.indexOf("mesajEkle(\"asistan\", yanit.icerik)"));
        int hataDali = govde.indexOf("} catch (h) {");
        assertThat(govde.indexOf("anahtarNesil !== anahtarNesli", hataDali)).as("hata yolunda nesil kontrolü")
                .isGreaterThan(hataDali);
        assertThat(govde).doesNotContain("Hata (önceki anahtarla gönderilen mesaj)");
        // son inceleme #8: başarılı cevap sunucuda kaydedildi → "sohbet geçmişinde görünecek"; hata yolunda değil
        assertThat(govde.indexOf("eskiAnahtarBilgisi(true)")).as("başarı yolu").isPositive().isLessThan(hataDali);
        assertThat(govde.indexOf("eskiAnahtarBilgisi(false)", hataDali)).as("hata yolu").isGreaterThan(hataDali);
        int bilgi = app.indexOf("function eskiAnahtarBilgisi(");
        assertThat(bilgi).isPositive();
        assertThat(app.substring(bilgi, app.indexOf("\n}", bilgi)))
                .contains("Önceki anahtarla gönderilen mesajın cevabı burada gösterilmedi; sohbet geçmişinde görünecek.")
                .contains("Önceki anahtarla gönderilen mesajın cevabı gösterilmedi.");
    }

    /** Anahtar hataları mesaj metniyle değil, sunucunun kararlı {@code neden} koduyla ayırt edilir. */
    @Test
    void anahtarHatasiNedenKoduylaAyirtEdilir() throws IOException {
        String app = oku("app.js");
        assertThat(app).doesNotContain("/anahtar/i");
        assertThat(app).contains("\"ANAHTAR_GEREKLI\"").contains("\"ANAHTAR_BICIMI\"");
    }

    /**
     * Kutucuk yalnız AI kapısının işaretlediği görevde salt-durumdur: oku/tartış sohbet açıkken, yaz yalnız sunucu
     * AI'ında (yerel). Sitede yaz görevi (Faz 19: "Kaydet ve işaretle") anahtar olsa da geri alınabilir.
     */
    @Test
    void kendinIsaretlenenGorevKutusuKilitlenmez() throws IOException {
        String app = oku("app.js");
        assertThat(app).contains("kutu.disabled = haftaKilitli || kilitli || kutuSaltDurum(tip);")
                .doesNotContain("kilitli || durum.sohbetAcik;");
        int tanim = app.indexOf("function kutuSaltDurum(");
        assertThat(app.substring(tanim, app.indexOf("\n}", tanim)))
                .contains("tip === \"yaz\" ? durum.sunucuAi : durum.sohbetAcik");
    }

    /** Anahtar hiçbir zaman konsola yazılmaz (ön yüzde console çağrısı yok). */
    @Test
    void konsolaYazimYok() throws IOException {
        assertThat(oku("app.js")).doesNotContain("console.");
        assertThat(oku("mulakat.js")).doesNotContain("console.");
    }

    /** Eski tek bayrak (sunucu anahtarı → /api/kullanim) kalktı; ikiye ayrıldı: sunucuAi + sohbetAcik. */
    @Test
    void acilisSunucuKullaniminaBagliDegil() throws IOException {
        String app = oku("app.js");
        assertThat(app).doesNotContain("aiAktif").doesNotContain("/api/kullanim");
        assertThat(app).contains("sunucuAi").contains("sohbetAcik");
        assertThat(oku("mulakat.js")).doesNotContain("aiAktif");
    }

    /** Girişsiz site: 401 artık "girişe git" anlamına gelmez; eski "AI henüz açılmadı" metni yok. */
    @Test
    void eskiSiteMetinleriYok() throws IOException {
        String app = oku("app.js");
        assertThat(app).doesNotContain("henüz açılmadı").doesNotContain("giris.html").doesNotContain("/giris");
        // Olumlu metinler OnYuzDavranisTest'te tıklanarak da sınanır; bu ucuz kopya tarayıcı yokken (testler atlanınca)
        // yedek ağdır (inceleme M4).
        assertThat(app).contains("AI öğretmenle sohbet (isteğe bağlı)")
                .contains("Okudum ✓").contains("Yaptım ✓").contains("Tartıştım ✓")
                .contains("İlerleme kodum").contains("Geri yükle").contains("OpenRouter ile bağlan");
    }

    /**
     * "OpenRouter ile bağlan": anahtar YALNIZ OpenRouter'ın anahtar ucundan tarayıcıya gelir; o uç tek yerde çağrılır
     * ve anahtarı taşıyan başka bir fetch yoktur (anahtarın sunucumuza gitmediği OnYuzDavranisTest'te de sınanır).
     */
    @Test
    void openRouterAnahtarUcuTekYerde() throws IOException {
        String app = oku("app.js");
        assertThat(say(app, "https://openrouter.ai/api/v1/auth/keys")).isEqualTo(1);
        assertThat(say(app, "fetch(OPENROUTER_ANAHTAR_UCU")).isEqualTo(1);
        assertThat(app).contains("code_challenge_method=S256").contains("crypto.subtle.digest(\"SHA-256\"");
        assertThat(oku("mulakat.js")).doesNotContain("openrouter.ai");
    }

    /** Ana sayfa nötr; kılavuzda sitede gizlenen yerel-mod paragrafları işaretli. */
    @Test
    void indexNotrVeKilavuzModaGore() throws IOException {
        String index = oku("index.html");
        assertThat(index.toLowerCase()).doesNotContain("pera");
        assertThat(index).contains("data-yalniz-yerel").contains("data-yalniz-site");
    }

    /**
     * Faz 17.1: ilerleme TARAYICIDA tutulmaz (ADR-0017): sunucuda saklanır, bu tarayıcının çereziyle eşleşir, başka
     * cihaza ilerleme koduyla taşınır, 180 gün gelmeyen ziyaretçinin verisi silinir. Kılavuz bunu doğru söyler.
     */
    @Test
    void kilavuzIlerlemeninSunucudaOldugunuSoyler() throws IOException {
        String index = oku("index.html");
        assertThat(index).doesNotContain("ilerlemen bu tarayıcıda tutulur").doesNotContain("İlerlemen bu tarayıcıda<");
        assertThat(index).contains("İlerlemen sunucumuzda saklanır").contains("çerez").contains("180 gün");
    }

    /** Silinen kimlik sayfalarının CSS'i kalmadı; hata sayfalarının kullandığı kart kaldı. */
    @Test
    void oluKimlikCssYok() throws IOException {
        String css = oku("style.css");
        assertThat(css).doesNotContain(".kimlik-kvkk").doesNotContain(".kimlik-form")
                .doesNotContain(".kimlik-mesaj").doesNotContain(".goz-btn");
        assertThat(css).contains(".kimlik-kart");
    }

    /**
     * Faz 17.3: AI bildirimi sohbet panelinin SABİT parçası (index.html, her modda): JS'in her çizimde temizlediği
     * mesaj alanının ({@code #chat-mesajlar}) DIŞINDA, panelin içinde durur. Alt bilgi bağlantıları yalnız sitede
     * açılır ({@code data-yalniz-site}: /hakkinda ve /gizlilik yalnız site profilinde var); JS'siz ziyaretçi için
     * noscript notunda da bağlantı var.
     */
    @Test
    void sohbetPanelindeSabitAiNotuVeSiteAltBilgisi() throws IOException {
        String index = oku("index.html");
        int panel = index.indexOf("id=\"chat-panel\"");
        int not = index.indexOf("class=\"ai-not\"");
        int mesajlar = index.indexOf("id=\"chat-mesajlar\"");
        assertThat(panel).isPositive();
        assertThat(not).as("AI notu sohbet panelinde, mesaj alanından önce").isGreaterThan(panel).isLessThan(mesajlar);
        assertThat(index).contains("AI Öğretmen bir yapay zekâdır, yanılabilir. Yalnız bu programın konularında yardım eder; borsa, haber gibi güncel bilgiye erişimi yoktur. Önemli bilgiyi ders metinleriyle doğrula.");
        assertThat(index).containsPattern("<footer class=\"uygulama-alt\" data-yalniz-site hidden>")
                .containsPattern("(?s)<footer class=\"uygulama-alt\".*href=\"/hakkinda\".*href=\"/gizlilik\".*</footer>")
                // Faz 25: alt bilgi (yalnız sitede açılır) JS'siz Temeller dizinine bağlanır
                .containsPattern("(?s)<footer class=\"uygulama-alt\".*href=\"/temeller\">Yazılım Temelleri</a>.*</footer>")
                .containsPattern("(?s)<noscript>.*href=\"/hakkinda\".*href=\"/gizlilik\".*</noscript>");
    }

    /**
     * Faz 16: kütüphane görünümü sunucudan gelen başlık/açıklamayı yalnız textContent ile basar (innerHTML'e yalnız
     * boş dize); {@code ?alan} derin bağı izin listesiyle çözülür, değer DOM'a yazılmaz.
     */
    @Test
    void kutuphaneCizimiMetinOlarakVeDerinAlanIzinListesi() throws IOException {
        String app = oku("app.js");
        for (String islev : new String[]{"function kutuphaneCiz(", "async function kutuphaneAc("}) {
            int bas = app.indexOf(islev);
            assertThat(bas).as(islev).isPositive();
            String govde = app.substring(bas, app.indexOf("\n}\n", bas));
            assertThat(govde.replace("innerHTML = \"\"", "")).as(islev).doesNotContain("innerHTML")
                    .doesNotContain("insertAdjacentHTML").doesNotContain("outerHTML");
        }
        int bas = app.indexOf("function derinAlan()");
        String derin = app.substring(bas, app.indexOf("\n}\n", bas));
        assertThat(derin).contains("DERIN_ALANLAR.includes(");
        assertThat(app).contains("const DERIN_ALANLAR = [\"atolye\", \"kutuphane\", \"temeller\"];")
                .contains("derinAlan() === \"kutuphane\"")
                .contains("analitikSayfa(kutuphaneBasligi(), \"/kutuphane\")");
        // menü satırı sunucunun kurduğu kütüphaneden (bölüm sayısı), kaynak listesindeki alandan değil
        assertThat(app).contains("function kutuphaneVar()").doesNotContain("durum.kaynaklar.some((k) => k.kutuphane)");
        // bayat çizim koruması: başka görünüme geçildiyse hata dalı o görünümün panelini silmez
        int atolye = app.indexOf("async function atolyeAc(");
        String atolyeGovde = app.substring(atolye, app.indexOf("\n}\n", atolye));
        String yakala = atolyeGovde.substring(atolyeGovde.indexOf("} catch (h) {"));
        assertThat(yakala).contains("if (durum.gorunum !== \"atolye\") return;");
    }

    /**
     * Faz 25.6: Yazılım Temelleri görünümü innerHTML'e yalnız sunucunun çizdiği güvenli HTML alanlarını yazar (başlık,
     * açıklama, slug textContent ile); derin bağ değerleri yalnız sunucudan gelen slug'larla birebir eşleşince kullanılır.
     */
    @Test
    void temellerGorunumuYalnizSunucuHtmliniInnerHtmlYapar() throws IOException {
        String app = oku("app.js");
        int bas = app.indexOf("// ---------- orta panel: Yazılım Temelleri");
        int son = app.indexOf("// ---------- orta panel: Prompt Atölyesi");
        assertThat(bas).isPositive().isLessThan(son);
        String bolum = app.substring(bas, son);
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("innerHTML = ([^;]+);").matcher(bolum);
        java.util.Set<String> kaynaklar = new java.util.HashSet<>();
        while (m.find()) {
            kaynaklar.add(m.group(1).strip());
        }
        assertThat(kaynaklar).containsExactlyInAnyOrder("\"\"", "konu.dersHtml", "s.soruHtml", "html", "notHtml",
                "s.aciklamaHtml");
        assertThat(bolum).doesNotContain("insertAdjacentHTML").doesNotContain("outerHTML");
        int derin = bolum.indexOf("function temelDerinBag()");
        String d = bolum.substring(derin, bolum.indexOf("\n}\n", derin));
        assertThat(d).contains("a.slug === p.get(\"bolum\")").contains("k.slug === p.get(\"konu\")");
    }
}
