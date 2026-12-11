package tr.velzon.aiogretmen.web;

import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import tr.velzon.aiogretmen.config.SiteAyarlari;
import tr.velzon.aiogretmen.config.TaramaYolu;
import tr.velzon.aiogretmen.service.AcikDersService;
import tr.velzon.aiogretmen.service.KaynakService;
import tr.velzon.aiogretmen.service.MarkdownCizici;
import tr.velzon.aiogretmen.service.OkumaYardimi;
import tr.velzon.aiogretmen.types.BilgiSayfasi;
import tr.velzon.aiogretmen.types.Gun;
import tr.velzon.aiogretmen.types.Hafta;
import tr.velzon.aiogretmen.types.Kaynak;
import tr.velzon.aiogretmen.types.Kutuphane;
import tr.velzon.aiogretmen.types.KutuphaneBolumu;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Herkese açık, JS'siz, salt okunur ders sayfaları + {@code llms.txt} (Faz 12, ADR-0020) — yalnız {@code site}
 * profili. Arama motoru ve AI tarayıcılarının çoğu (GPTBot, ClaudeBot, PerplexityBot…) JavaScript çalıştırmaz; SPA
 * içeriği onlara görünmez. Bu uçlar aynı içeriği sunucuda HTML olarak verir:
 * <ul>
 *   <li>{@code /dersler} (program dizini), {@code /hafta/{n}}, {@code /hafta/{n}/gun/{g}}, {@code /kaynak/{slug}}</li>
 *   <li>{@code /llms.txt} (llmstxt.org biçimi) ve {@code /llms-full.txt} (tüm ders + kaynak metinleri, markdown)</li>
 *   <li>Güven sayfaları (Faz 17.3): {@code /hakkinda}, {@code /gizlilik} ({@code content/sayfalar/*.md})</li>
 *   <li>Mimarın Kütüphanesi dizini (Faz 16): {@code /kutuphane} (yalnız üyesi varsa); metinlerin kanonik adresi yine
 *       {@code /kaynak/<slug>}, {@code /kutuphane/<slug>} yok</li>
 * </ul>
 * İçerik çalışırken değişmediğinden TÜM sayfalar açılışta bir kez üretilir (istekte yalnız sözlükten sunulur; bozuk
 * içerik açılışı düşürür). {@code APP_SITE_GA_OLCUM_KIMLIGI} ayarlıysa sayfalar harici {@code /s.js} ile sayfa
 * görüntülemesi gönderir (satır içi betik yok); yoksa betik etiketi hiç yok, CSP {@code script-src 'none'}.
 * Haftalık kilit/ilerleme YOK (ziyaretçiye bakılmaz); çerez yazılmaz, ziyaretçi satırı açılmaz, hız kovasına girilmez
 * ({@link TaramaYolu}). Bilinmeyen hafta/gün/slug → Türkçe HTML 404 (JSON değil). Mülakat içeriği hiç bağlanmaz.
 */
@RestController
@Profile("site")
public class AcikDersController {

    private static final MediaType HTML = new MediaType(MediaType.TEXT_HTML, StandardCharsets.UTF_8);
    private static final MediaType METIN = new MediaType(MediaType.TEXT_PLAIN, StandardCharsets.UTF_8);
    private static final CacheControl ONBELLEK = CacheControl.maxAge(Duration.ofHours(1)).cachePublic();
    private static final Pattern SAYI = Pattern.compile("^[0-9]{1,3}$");
    private static final int ACIKLAMA_SINIRI = 155;

    /** Uygulamada Prompt Atölyesi görünümünü açan derin bağ (Faz 17.4; {@code app.js} {@code derinAlan}). */
    static final String ATOLYE_BAGI = "/?alan=atolye";
    /** Başlangıç Kılavuzu'nun slug'ı (/dersler'deki "Önce bunu oku" kapısı, Faz 24). */
    static final String BASLANGIC_KILAVUZU = "00-baslangic-kilavuzu";
    /** Uygulamada Mimarın Kütüphanesi görünümünü açan derin bağ (Faz 16; {@code app.js} {@code derinAlan}). */
    static final String KUTUPHANE_BAGI = "/?alan=kutuphane";
    static final String PROGRAM_ADI = "AI Çağı Yazılım Mimarlığı: 12 Haftalık Yapay Zekâ Mühendisliği Programı";
    static final String PROGRAM_OZETI = "Ücretsiz, Türkçe, 12 haftalık yapay zekâ mühendisliği ve yazılım mimarlığı "
            + "programı: günlük dersler, görevler, Türkçe kaynak metinleri ve Sokratik AI öğretmen.";

    private final AcikDersService icerik;
    private final String temelUrl;
    private final String gaKimligi;
    private final String sayfaYok;
    private final Map<String, String> sayfalar;
    private final String llms;
    private final String llmsFull;

    public AcikDersController(AcikDersService icerik, SiteAyarlari ayarlar) {
        this.icerik = icerik;
        this.temelUrl = ayarlar.temelUrl();
        this.gaKimligi = ayarlar.gaOlcumKimligi(); // SiteAyarlari'nda doğrulanmış ya da boş
        try {
            this.sayfaYok = new ClassPathResource("static/error/404.html").getContentAsString(StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("static/error/404.html okunamadı", e);
        }
        // İçerik açılışta yüklenir ve çalışırken değişmez → metin dosyaları bir kez üretilir.
        this.llms = llmsUret();
        this.llmsFull = llmsFullUret();
        this.sayfalar = sayfalariUret();
    }

    // ---------- HTML sayfaları ----------

    @GetMapping(TaramaYolu.DERSLER)
    public ResponseEntity<String> dersler() {
        return sun(TaramaYolu.DERSLER);
    }

    @GetMapping("/hafta/{n}")
    public ResponseEntity<String> hafta(@PathVariable String n) {
        return sayi(n).map(no -> sun(AcikDersService.haftaYolu(no))).orElseGet(this::yok);
    }

    @GetMapping("/hafta/{n}/gun/{g}")
    public ResponseEntity<String> gun(@PathVariable String n, @PathVariable("g") String gunNo) {
        Optional<Integer> hNo = sayi(n);
        Optional<Integer> gNo = sayi(gunNo);
        if (hNo.isEmpty() || gNo.isEmpty()) {
            return yok();
        }
        return sun(AcikDersService.gunYolu(hNo.get(), gNo.get()));
    }

    @GetMapping("/kaynak/{slug}")
    public ResponseEntity<String> kaynak(@PathVariable String slug) {
        return sun(AcikDersService.kaynakYolu(slug));
    }

    @GetMapping(TaramaYolu.KUTUPHANE)
    public ResponseEntity<String> kutuphane() {
        return sun(TaramaYolu.KUTUPHANE);
    }

    @GetMapping(TaramaYolu.HAKKINDA)
    public ResponseEntity<String> hakkinda() {
        return sun(TaramaYolu.HAKKINDA);
    }

    @GetMapping(TaramaYolu.GIZLILIK)
    public ResponseEntity<String> gizlilik() {
        return sun(TaramaYolu.GIZLILIK);
    }

    /** Açılışta üretilmiş sayfayı sunar; yoksa HTML 404. Yol yalnız sözlük anahtarıdır (dosya/şablon yolu değil). */
    private ResponseEntity<String> sun(String yol) {
        String html = sayfalar.get(yol);
        return html == null ? yok()
                : ResponseEntity.ok().contentType(HTML).cacheControl(ONBELLEK).body(html);
    }

    /** Tüm açık sayfalar (yol → HTML), açılışta bir kez; içerik hatası açılışı düşürür. */
    private Map<String, String> sayfalariUret() {
        Map<String, String> m = new LinkedHashMap<>();
        m.put(TaramaYolu.DERSLER, dersleriCiz());
        if (kutuphaneVar()) {
            m.put(TaramaYolu.KUTUPHANE, kutuphaneCiz(icerik.kutuphane()));
        }
        for (Hafta h : icerik.haftalar()) {
            m.put(AcikDersService.haftaYolu(h.no()), haftaCiz(h));
            for (Gun g : h.gunler()) {
                m.put(AcikDersService.gunYolu(h.no(), g.gun()), gunCiz(h, g));
            }
        }
        for (Kaynak k : icerik.kaynaklar()) {
            m.put(AcikDersService.kaynakYolu(k.slug()), kaynakCiz(k));
        }
        for (BilgiSayfasi b : icerik.bilgiSayfalari()) {
            m.put(AcikDersService.bilgiSayfasiYolu(b.ad()), bilgiSayfasiCiz(b));
        }
        return Map.copyOf(m);
    }

    private String dersleriCiz() {
        StringBuilder g = new StringBuilder();
        g.append("<article class=\"acik-icerik\">\n<h1>").append(AcikSayfa.kac(PROGRAM_ADI)).append("</h1>\n")
                .append("<p class=\"acik-ozet\">").append(AcikSayfa.kac(PROGRAM_OZETI)).append("</p>\n");
        etkilesimliBag(g, "/", "Programı etkileşimli çalış →");
        kapilariCiz(g);
        g.append("<h2>Haftalar</h2>\n<ol class=\"acik-liste\">\n");
        List<Map<String, Object>> parcalar = new ArrayList<>();
        for (Hafta h : icerik.haftalar()) {
            g.append("<li><h3><a href=\"").append(AcikDersService.haftaYolu(h.no())).append("\">Hafta ").append(h.no())
                    .append(": ").append(AcikSayfa.kac(h.baslik())).append("</a></h3>\n<p>")
                    .append(AcikSayfa.kac(h.hedef())).append("</p>\n<ul>\n");
            for (Gun gun : h.gunler()) {
                g.append("<li><a href=\"").append(AcikDersService.gunYolu(h.no(), gun.gun())).append("\">Gün ")
                        .append(gun.gun()).append(": ").append(AcikSayfa.kac(gun.baslik())).append("</a></li>\n");
            }
            g.append("</ul></li>\n");
            parcalar.add(parca("LearningResource", "Hafta " + h.no() + ": " + h.baslik(),
                    AcikDersService.haftaYolu(h.no())));
        }
        g.append("</ol>\n<h2>Kaynak metinleri (Türkçe)</h2>\n<ul class=\"acik-liste\">\n");
        for (Kaynak k : icerik.kaynaklar()) {
            g.append("<li><a href=\"").append(AcikDersService.kaynakYolu(k.slug())).append("\">")
                    .append(AcikSayfa.kac(k.baslik())).append("</a>");
            if (!k.yazar().isBlank()) {
                g.append(" <span class=\"acik-soluk\">· ").append(AcikSayfa.kac(k.yazar())).append("</span>");
            }
            g.append("</li>\n");
        }
        g.append("</ul>\n");
        if (kutuphaneVar()) {
            g.append("<h2>").append(AcikSayfa.kac(icerik.kutuphane().baslik())).append("</h2>\n<p>")
                    .append(AcikSayfa.kac(kutuphaneAciklamasi())).append("</p>\n");
            etkilesimliBag(g, TaramaYolu.KUTUPHANE, "Kütüphaneye git →");
        }
        g.append("<h2>Prompt Atölyesi</h2>\n<p>Prompt (istem) yazma tekniklerini kısa alıştırmalarla dene: ")
                .append("kilit yok, sıra yok. Kendi prompt'unu yaz, ideal çözümle karşılaştır.</p>\n");
        etkilesimliBag(g, ATOLYE_BAGI, "Prompt Atölyesi'ni aç →");
        g.append("</article>\n");

        Map<String, Object> ld = program();
        ld.put("@context", "https://schema.org");
        ld.put("hasPart", parcalar);
        return sayfa(new AcikSayfa.Bilgi("Ders İçeriği: 12 Haftalık Yapay Zekâ Mühendisliği Programı | SokratAI",
                "Ders İçeriği: 12 Haftalık Yapay Zekâ Mühendisliği Programı", PROGRAM_OZETI, TaramaYolu.DERSLER,
                "website", ld, List.of(adim("SokratAI", "/"), adim("Ders içeriği", TaramaYolu.DERSLER)),
                g.toString()));
    }

    /**
     * /dersler başındaki "Nereden başlamalı?" bloğu (Faz 24): uygulamadaki karşılama görünümünün üç kapısı, düz bağlantı.
     * Başlangıç Kılavuzu öne çıkar ("Önce bunu oku"); metin yoksa satır çizilmez, kütüphane yalnız üyesi varsa.
     */
    private void kapilariCiz(StringBuilder g) {
        g.append("<section class=\"acik-kapilar\" aria-labelledby=\"nereden-basla\">\n")
                .append("<h2 id=\"nereden-basla\">Nereden başlamalı?</h2>\n")
                .append("<p>Programa yeni başlıyorsan önce Başlangıç Kılavuzu'nu oku. Diğer bölümlere istediğin zaman, ")
                .append("sırasız girebilirsin.</p>\n<ul class=\"acik-kapi-liste\">\n");
        if (icerik.kaynaklar().stream().anyMatch(k -> BASLANGIC_KILAVUZU.equals(k.slug()))) {
            g.append("<li class=\"acik-kapi-ana\"><span class=\"eyebrow\">Önce bunu oku</span> <a href=\"")
                    .append(AcikDersService.kaynakYolu(BASLANGIC_KILAVUZU)).append("\">Başlangıç Kılavuzu</a></li>\n");
        }
        g.append("<li><a href=\"").append(ATOLYE_BAGI).append("\">Prompt Atölyesi</a></li>\n");
        if (kutuphaneVar()) {
            g.append("<li><a href=\"").append(TaramaYolu.KUTUPHANE).append("\">")
                    .append(AcikSayfa.kac(icerik.kutuphane().baslik())).append("</a></li>\n");
        }
        g.append("</ul>\n</section>\n");
    }

    private String haftaCiz(Hafta h) {
        String ad = "Hafta " + h.no() + ": " + h.baslik();
        StringBuilder g = new StringBuilder();
        g.append("<article class=\"acik-icerik\">\n<h1>").append(AcikSayfa.kac(ad)).append("</h1>\n")
                .append("<p class=\"acik-ozet\"><strong>Hedef:</strong> ").append(AcikSayfa.kac(h.hedef())).append("</p>\n");
        if (!h.kaynak().isBlank()) {
            g.append("<p class=\"acik-soluk\">").append(AcikSayfa.kac(h.kaynak())).append("</p>\n");
        }
        etkilesimliBag(g, "/?hafta=" + h.no(), "Bu haftayı etkileşimli çalış →");
        g.append("<h2>Günler</h2>\n<ol class=\"acik-liste\">\n");
        List<Map<String, Object>> parcalar = new ArrayList<>();
        for (Gun gun : h.gunler()) {
            String yol = AcikDersService.gunYolu(h.no(), gun.gun());
            g.append("<li><a href=\"").append(yol).append("\">Gün ").append(gun.gun()).append(": ")
                    .append(AcikSayfa.kac(gun.baslik())).append("</a> <span class=\"acik-soluk\">· ")
                    .append(AcikSayfa.kac(icerik.ozet(gun.ders(), 140))).append("</span></li>\n");
            parcalar.add(parca("LearningResource", gun.baslik(), yol));
        }
        g.append("</ol>\n");
        kaynakListesi(g, h.no());
        haftaGezinme(g, h.no());
        g.append("</article>\n");

        Map<String, Object> ld = kaynakNesnesi(ad, h.hedef(), AcikDersService.haftaYolu(h.no()));
        ld.put("hasPart", parcalar);
        return sayfa(new AcikSayfa.Bilgi(ad + " | SokratAI", ad, AcikDersService.kirp(h.hedef(), ACIKLAMA_SINIRI),
                AcikDersService.haftaYolu(h.no()), "website", ld,
                List.of(adim("SokratAI", "/"), adim("Ders içeriği", TaramaYolu.DERSLER),
                        adim("Hafta " + h.no(), AcikDersService.haftaYolu(h.no()))),
                g.toString()));
    }

    private String gunCiz(Hafta h, Gun gun) {
        String yol = AcikDersService.gunYolu(h.no(), gun.gun());
        String aciklama = icerik.ozet(gun.ders(), ACIKLAMA_SINIRI);
        StringBuilder g = new StringBuilder();
        g.append("<article class=\"acik-icerik\">\n<p class=\"eyebrow\">Hafta ").append(h.no()).append(" · Gün ")
                .append(gun.gun()).append(" · ").append(AcikSayfa.kac(h.baslik())).append("</p>\n<h1>")
                .append(AcikSayfa.kac(gun.baslik())).append("</h1>\n");
        etkilesimliBag(g, "/?hafta=" + h.no() + "&amp;gun=" + gun.gun(), "Bu dersi etkileşimli çalış →");
        g.append("<div class=\"ders oku-metin\">\n")
                .append(icerik.okumaCizimi(gun.ders(), String.format("content/hafta-%02d", h.no())).html())
                .append("</div>\n");
        if (!gun.gorevler().isEmpty()) {
            g.append("<h2>Görevler</h2>\n<ol class=\"acik-gorevler\">\n");
            for (String gorev : gun.gorevler()) {
                g.append("<li>").append(AcikSayfa.kac(gorev)).append("</li>\n");
            }
            g.append("</ol>\n<p class=\"acik-soluk\">Görevleri işaretlemek, quiz çözmek ve AI öğretmenle sohbet etmek için ")
                    .append("etkileşimli uygulamayı kullan.</p>\n");
        }
        kaynakListesi(g, h.no());
        gunGezinme(g, h, gun.gun());
        g.append("</article>\n");

        Map<String, Object> ld = kaynakNesnesi(gun.baslik(), aciklama, yol);
        ld.put("position", gun.gun());
        return sayfa(new AcikSayfa.Bilgi(gun.baslik() + " · Hafta " + h.no() + ", Gün " + gun.gun() + " | SokratAI",
                gun.baslik() + " · Hafta " + h.no() + ", Gün " + gun.gun(), aciklama, yol, "article", ld,
                List.of(adim("SokratAI", "/"), adim("Ders içeriği", TaramaYolu.DERSLER),
                        adim("Hafta " + h.no(), AcikDersService.haftaYolu(h.no())), adim("Gün " + gun.gun(), yol)),
                g.toString()));
    }

    private String kaynakCiz(Kaynak k) {
        String yol = AcikDersService.kaynakYolu(k.slug());
        String aciklama = icerik.ozet(k.govde(), ACIKLAMA_SINIRI);
        StringBuilder g = new StringBuilder();
        g.append("<article class=\"acik-icerik\">\n<p class=\"eyebrow\">Kaynak metni (Türkçe)</p>\n<h1>")
                .append(AcikSayfa.kac(k.baslik())).append("</h1>\n<p class=\"acik-soluk\">");
        if (!k.yazar().isBlank()) {
            g.append(AcikSayfa.kac(k.yazar()));
        }
        if (!k.tarih().isBlank()) {
            g.append(k.yazar().isBlank() ? "" : " · ").append(AcikSayfa.kac(k.tarih()));
        }
        g.append("</p>\n");
        if (ozgunUrl(k).isPresent()) {
            g.append("<p class=\"acik-soluk\">Özgün kaynak: <a href=\"").append(AcikSayfa.kac(ozgunUrl(k).get()))
                    .append("\" rel=\"nofollow noopener\">").append(AcikSayfa.kac(ozgunUrl(k).get())).append("</a></p>\n");
        }
        if (!k.etiketler().isEmpty()) {
            g.append("<p class=\"acik-soluk\">İlgili haftalar: ");
            String ayrac = "";
            for (int no : k.etiketler()) {
                if (icerik.hafta(no).isEmpty()) {
                    continue;
                }
                g.append(ayrac).append("<a href=\"").append(AcikDersService.haftaYolu(no))
                        .append("\">Hafta ").append(no).append("</a>");
                ayrac = " · ";
            }
            g.append("</p>\n");
        }
        icerik.kutuphaneGrubu(k).ifPresent(grup -> g.append("<p class=\"acik-soluk\"><a href=\"")
                .append(TaramaYolu.KUTUPHANE).append('#').append(AcikSayfa.kac(grup.kod())).append("\">")
                .append(AcikSayfa.kac(icerik.kutuphane().baslik())).append(": ").append(AcikSayfa.kac(grup.ad()))
                .append("</a></p>\n"));
        etkilesimliBag(g, "/", "Programı etkileşimli çalış →");
        MarkdownCizici.Cizim cizim = icerik.okumaCizimi(k.govde(), "content/kaynaklar");
        okumaYardimi(g, OkumaYardimi.dakika(k.govde()), cizim.basliklar());
        g.append("<div class=\"oku-metin\">\n").append(cizim.html()).append("</div>\n</article>\n");

        Map<String, Object> ld = kaynakNesnesi(k.baslik(), aciklama, yol);
        ozgunUrl(k).ifPresent(u -> ld.put("isBasedOn", u));
        // Faz 17.4: kaynağın tek tarihi (yazım/çeviri) hem yayım hem son değişiklik; ders dosyalarında tarih yok
        icerik.kaynakTarihi(k).ifPresent(t -> {
            ld.put("datePublished", t.toString());
            ld.put("dateModified", t.toString());
        });
        return sayfa(new AcikSayfa.Bilgi(k.baslik() + " | SokratAI", k.baslik(), aciklama, yol, "article", ld,
                List.of(adim("SokratAI", "/"), adim("Ders içeriği", TaramaYolu.DERSLER), adim(k.baslik(), yol)),
                g.toString()));
    }

    /**
     * Mimarın Kütüphanesi dizini (Faz 16): katalog sırasıyla gruplar (çapalı h2, açıklama, üye listesi). Üyeler
     * kanonik {@code /kaynak/<slug>} adresine bağlanır; gövdeler burada tekrarlanmaz. schema.org
     * {@code CollectionPage}.
     */
    private String kutuphaneCiz(Kutuphane kut) {
        String yol = TaramaYolu.KUTUPHANE;
        String aciklama = AcikDersService.kirp(kutuphaneAciklamasi(), ACIKLAMA_SINIRI);
        StringBuilder g = new StringBuilder();
        g.append("<article class=\"acik-icerik\">\n<h1>").append(AcikSayfa.kac(kut.baslik())).append("</h1>\n")
                .append("<p class=\"acik-ozet\">").append(AcikSayfa.kac(kutuphaneAciklamasi())).append("</p>\n");
        etkilesimliBag(g, KUTUPHANE_BAGI, "Kütüphaneyi etkileşimli aç →");
        g.append("<nav class=\"kutuphane-gruplar\" aria-label=\"Gruplar\">\n<ul>\n");
        for (KutuphaneBolumu b : kut.bolumler()) {
            g.append("<li><a href=\"#").append(AcikSayfa.kac(b.kod())).append("\">").append(AcikSayfa.kac(b.ad()))
                    .append("</a> <span class=\"acik-soluk\">(").append(b.kaynaklar().size()).append(")</span></li>\n");
        }
        g.append("</ul>\n</nav>\n");
        List<Map<String, Object>> parcalar = new ArrayList<>();
        for (KutuphaneBolumu b : kut.bolumler()) {
            g.append("<section class=\"kutuphane-grup\">\n<h2 id=\"").append(AcikSayfa.kac(b.kod())).append("\">")
                    .append(AcikSayfa.kac(b.ad())).append("</h2>\n");
            if (!b.aciklama().isBlank()) {
                g.append("<p>").append(AcikSayfa.kac(b.aciklama())).append("</p>\n");
            }
            g.append("<ul class=\"acik-liste\">\n");
            for (Kaynak k : b.kaynaklar()) {
                String kYol = AcikDersService.kaynakYolu(k.slug());
                g.append("<li><a href=\"").append(kYol).append("\">").append(AcikSayfa.kac(k.baslik())).append("</a>");
                haftaBaglari(g, k);
                g.append("</li>\n");
                parcalar.add(parca("LearningResource", k.baslik(), kYol));
            }
            g.append("</ul>\n</section>\n");
        }
        g.append("</article>\n");

        Map<String, Object> ld = new LinkedHashMap<>();
        ld.put("@context", "https://schema.org");
        ld.put("@type", "CollectionPage");
        ld.put("name", kut.baslik());
        ld.put("description", aciklama);
        ld.put("inLanguage", "tr");
        if (!temelUrl.isEmpty()) {
            ld.put("url", temelUrl + yol);
        }
        ld.put("isPartOf", Map.of("@type", "WebSite", "name", AcikSayfa.SITE_ADI));
        ld.put("hasPart", parcalar);
        return sayfa(new AcikSayfa.Bilgi(kut.baslik() + " | SokratAI", kut.baslik(), aciklama, yol, "website", ld,
                List.of(adim("SokratAI", "/"), adim("Ders içeriği", TaramaYolu.DERSLER), adim(kut.baslik(), yol)),
                g.toString()));
    }

    /** Üyenin ilgili haftaları (varsa): " · Hafta 5 · Hafta 6", yalnız var olan haftalar. */
    private void haftaBaglari(StringBuilder g, Kaynak k) {
        StringBuilder h = new StringBuilder();
        for (int no : k.etiketler()) {
            if (icerik.hafta(no).isPresent()) {
                h.append(h.isEmpty() ? "" : ", ").append("Hafta ").append(no);
            }
        }
        if (!h.isEmpty()) {
            g.append(" <span class=\"acik-soluk\">· ").append(h).append("</span>");
        }
    }

    private boolean kutuphaneVar() {
        return !icerik.kutuphane().bosMu();
    }

    /** Katalog açıklaması; yoksa sabit tek cümle (sayfa açıklaması ve llms satırı boş kalmasın). */
    private String kutuphaneAciklamasi() {
        String a = icerik.kutuphane().aciklama();
        return a.isBlank() ? "Mimarın bilmesi gereken ana konuların Türkçe kaynak metinleri, konu gruplarına ayrılmış tek "
                + "dizinde." : a;
    }

    /**
     * Güven sayfası (Faz 17.3): başlık frontmatter'dan h1 olur, gövde ortak {@code MarkdownCizici} ile çizilir
     * (ham HTML kaçışlı, bağlantılar çözülür). schema.org: Hakkında {@code AboutPage}, diğerleri {@code WebPage}.
     */
    private String bilgiSayfasiCiz(BilgiSayfasi b) {
        String yol = AcikDersService.bilgiSayfasiYolu(b.ad());
        String aciklama = AcikDersService.kirp(b.aciklama().isBlank() ? icerik.ozet(b.govde(), ACIKLAMA_SINIRI)
                : b.aciklama(), ACIKLAMA_SINIRI);
        String govde = "<article class=\"acik-icerik\">\n<h1>" + AcikSayfa.kac(b.baslik()) + "</h1>\n"
                + "<div class=\"oku-metin\">\n" + icerik.okumaCizimi(b.govde(), "content/sayfalar").html()
                + "</div>\n</article>\n";

        Map<String, Object> ld = new LinkedHashMap<>();
        ld.put("@context", "https://schema.org");
        ld.put("@type", TaramaYolu.HAKKINDA.equals(yol) ? "AboutPage" : "WebPage");
        ld.put("name", b.baslik());
        ld.put("description", aciklama);
        ld.put("inLanguage", "tr");
        if (!temelUrl.isEmpty()) {
            ld.put("url", temelUrl + yol);
        }
        AcikDersService.isoTarih(b.tarih()).ifPresent(t -> ld.put("dateModified", t.toString()));
        ld.put("isPartOf", Map.of("@type", "WebSite", "name", AcikSayfa.SITE_ADI));
        return sayfa(new AcikSayfa.Bilgi(b.baslik() + " | SokratAI", b.baslik(), aciklama, yol, "website", ld,
                List.of(adim("SokratAI", "/"), adim(b.baslik(), yol)), govde));
    }

    // ---------- llms.txt ----------

    @GetMapping(TaramaYolu.LLMS)
    public ResponseEntity<String> llmsTxt() {
        return ResponseEntity.ok().contentType(METIN).cacheControl(ONBELLEK).body(llms);
    }

    @GetMapping(TaramaYolu.LLMS_FULL)
    public ResponseEntity<String> llmsFullTxt() {
        return ResponseEntity.ok().contentType(METIN).cacheControl(ONBELLEK).body(llmsFull);
    }

    private String llmsUret() {
        StringBuilder t = new StringBuilder();
        t.append("# SokratAI\n\n> ").append(PROGRAM_OZETI).append("\n\n")
                .append("SokratAI, Türkçe konuşan yazılımcılar için 12 haftalık bir yapay zekâ mühendisliği ve ")
                .append("yazılım mimarlığı programıdır. Her hafta beş günlük kısa derslere ve uygulamalı görevlere ")
                .append("bölünür; İngilizce kaynaklar Türkçe çalışma metnine çevrilmiştir (teknik terimlerin ")
                .append("İngilizcesi parantez içinde). Tüm dersler ve kaynak metinleri JavaScript gerektirmeyen ")
                .append("HTML sayfaları olarak okunabilir; hepsi tek dosyada: [llms-full.txt](")
                .append(mutlak(TaramaYolu.LLMS_FULL)).append(").\n\n## Program\n\n");
        t.append("- [Ders içeriği (program dizini)](").append(mutlak(TaramaYolu.DERSLER))
                .append("): 12 hafta, günler ve kaynak metinlerinin listesi\n");
        if (kutuphaneVar()) {
            t.append("- [").append(mdBaglantiMetni(icerik.kutuphane().baslik())).append("](")
                    .append(mutlak(TaramaYolu.KUTUPHANE)).append("): ").append(tekSatir(kutuphaneAciklamasi()))
                    .append('\n');
        }
        for (Hafta h : icerik.haftalar()) {
            t.append("- [Hafta ").append(h.no()).append(": ").append(mdBaglantiMetni(h.baslik())).append("](")
                    .append(mutlak(AcikDersService.haftaYolu(h.no()))).append("): ").append(tekSatir(h.hedef()))
                    .append('\n');
        }
        t.append("\n## Kaynaklar\n\n");
        for (Kaynak k : icerik.kaynaklar()) {
            t.append("- [").append(mdBaglantiMetni(k.baslik())).append("](")
                    .append(mutlak(AcikDersService.kaynakYolu(k.slug()))).append(')');
            if (!k.yazar().isBlank()) {
                t.append(": ").append(tekSatir(k.yazar()));
            }
            t.append('\n');
        }
        t.append("\n## Hakkında\n\n")
                .append("- [Etkileşimli uygulama](").append(mutlak("/")).append("): ücretsiz ve Türkçe; giriş/kayıt ")
                .append("yok. İlerleme sunucuda saklanır ve tarayıcıdaki bir çerezle eşleşir; ilerleme koduyla ")
                .append("başka cihaza taşınır, 180 gün hiç gelinmezse silinir. Sokratik AI öğretmen hazır cevap ")
                .append("vermez, sorularla ")
                .append("öğrenciyi cevaba götürür. Sohbet için öğrenci kendi OpenRouter anahtarını kullanır ")
                .append("(bring-your-own key); anahtar sunucuda saklanmaz.\n")
                .append("- [Prompt Atölyesi](").append(mutlak(ATOLYE_BAGI)).append("): prompt (istem) yazma ")
                .append("tekniklerini kilitsiz alıştırmalarla deneme alanı (etkileşimli uygulamada).\n");
        for (BilgiSayfasi b : icerik.bilgiSayfalari()) {
            t.append("- [").append(mdBaglantiMetni(b.baslik())).append("](")
                    .append(mutlak(AcikDersService.bilgiSayfasiYolu(b.ad()))).append("): ")
                    .append(tekSatir(b.aciklama())).append('\n');
        }
        return t.toString();
    }

    private String llmsFullUret() {
        StringBuilder t = new StringBuilder();
        t.append("# SokratAI: tüm ders ve kaynak metinleri\n\n> ").append(PROGRAM_OZETI).append("\n\n")
                .append("Kaynak: ").append(mutlak(TaramaYolu.DERSLER)).append("\n\n# Program\n");
        for (Hafta h : icerik.haftalar()) {
            t.append("\n## Hafta ").append(h.no()).append(": ").append(tekSatir(h.baslik())).append("\n\n")
                    .append("URL: ").append(mutlak(AcikDersService.haftaYolu(h.no()))).append('\n')
                    .append("Hedef: ").append(tekSatir(h.hedef())).append('\n');
            if (!h.kaynak().isBlank()) {
                t.append(tekSatir(h.kaynak())).append('\n');
            }
            for (Gun g : h.gunler()) {
                t.append("\n### Hafta ").append(h.no()).append(" · Gün ").append(g.gun()).append(": ")
                        .append(tekSatir(g.baslik())).append("\n\nURL: ")
                        .append(mutlak(AcikDersService.gunYolu(h.no(), g.gun()))).append("\n\n")
                        .append(AcikDersService.semasiz(g.ders())).append('\n');
                if (!g.gorevler().isEmpty()) {
                    t.append("\n#### Görevler\n\n");
                    g.gorevler().forEach(gr -> t.append("- ").append(tekSatir(gr)).append('\n'));
                }
            }
        }
        t.append("\n# Kaynak metinleri (Türkçe)\n");
        for (Kaynak k : icerik.kaynaklar()) {
            t.append("\n## ").append(tekSatir(k.baslik())).append("\n\nURL: ")
                    .append(mutlak(AcikDersService.kaynakYolu(k.slug()))).append('\n');
            if (!k.yazar().isBlank()) {
                t.append("Yazar: ").append(tekSatir(k.yazar())).append('\n');
            }
            ozgunUrl(k).ifPresent(u -> t.append("Özgün kaynak: ").append(u).append('\n'));
            t.append('\n').append(AcikDersService.semasiz(k.govde())).append('\n');
        }
        if (kutuphaneVar()) { // yalnız dizin: metinlerin gövdesi yukarıda, burada tekrarlanmaz
            Kutuphane kut = icerik.kutuphane();
            t.append("\n# ").append(tekSatir(kut.baslik())).append("\n\nURL: ").append(mutlak(TaramaYolu.KUTUPHANE))
                    .append("\n\n").append(tekSatir(kutuphaneAciklamasi())).append('\n');
            for (KutuphaneBolumu b : kut.bolumler()) {
                t.append("\n## ").append(tekSatir(b.ad())).append("\n\n");
                if (!b.aciklama().isBlank()) {
                    t.append(tekSatir(b.aciklama())).append("\n\n");
                }
                for (Kaynak k : b.kaynaklar()) {
                    t.append("- [").append(mdBaglantiMetni(k.baslik())).append("](")
                            .append(mutlak(AcikDersService.kaynakYolu(k.slug()))).append(")\n");
                }
            }
        }
        return t.toString();
    }

    // ---------- yardımcılar ----------

    private String sayfa(AcikSayfa.Bilgi bilgi) {
        return AcikSayfa.ciz(bilgi, temelUrl, gaKimligi, kutuphaneVar() ? icerik.kutuphane().baslik() : "");
    }

    /** Bilinmeyen hafta/gün/slug: Türkçe HTML 404 (JSON hata sözleşmesi yalnız {@code /api/**} içindir). */
    private ResponseEntity<String> yok() {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).contentType(HTML).cacheControl(CacheControl.noCache())
                .body(sayfaYok);
    }

    private static Optional<Integer> sayi(String s) {
        return s != null && SAYI.matcher(s).matches() ? Optional.of(Integer.parseInt(s)) : Optional.empty();
    }

    private static void etkilesimliBag(StringBuilder g, String hedefHtml, String metin) {
        g.append("<p class=\"acik-cta\"><a class=\"btn\" href=\"").append(hedefHtml).append("\">")
                .append(AcikSayfa.kac(metin)).append("</a></p>\n");
    }

    /**
     * Kaynak sayfasının okuma yardımı (Faz 17.4): tahmini okuma süresi + h2/h3 başlıklarından katlı içindekiler.
     * JS yok: düz {@code <details>} ve sayfa içi {@code #b-…} bağlantıları. h3, önündeki h2'nin alt listesine girer.
     */
    private static void okumaYardimi(StringBuilder g, int dakika, List<MarkdownCizici.Baslik> basliklar) {
        g.append("<div class=\"okuma-yardim\">\n<p class=\"okuma-sure acik-soluk\">Tahmini okuma: ").append(dakika)
                .append(" dk</p>\n");
        List<Map<String, Object>> liste = KaynakService.icindekiler(basliklar);
        if (!liste.isEmpty()) {
            g.append("<details class=\"icindekiler\"><summary>İçindekiler</summary>\n")
                    .append("<nav aria-label=\"İçindekiler\">\n<ol>\n");
            boolean altAcik = false;
            boolean ustVar = false;
            for (Map<String, Object> b : liste) {
                boolean alt = ((Integer) b.get("duzey")) == 3 && ustVar;
                if (alt && !altAcik) {
                    g.append("<ol>\n");
                    altAcik = true;
                } else if (!alt) {
                    if (altAcik) {
                        g.append("</ol>");
                        altAcik = false;
                    }
                    if (ustVar) {
                        g.append("</li>\n");
                    }
                    ustVar = true;
                }
                g.append("<li><a href=\"#").append(AcikSayfa.kac((String) b.get("kimlik"))).append("\">")
                        .append(AcikSayfa.kac((String) b.get("metin"))).append("</a>");
                if (alt) {
                    g.append("</li>\n");
                }
            }
            if (altAcik) {
                g.append("</ol>");
            }
            g.append("</li>\n</ol>\n</nav>\n</details>\n");
        }
        g.append("</div>\n");
    }

    private void kaynakListesi(StringBuilder g, int hafta) {
        List<Kaynak> kaynaklar = icerik.haftaninKaynaklari(hafta);
        if (kaynaklar.isEmpty()) {
            return;
        }
        g.append("<h2>Bu haftanın kaynak metinleri</h2>\n<ul class=\"acik-liste\">\n");
        for (Kaynak k : kaynaklar) {
            g.append("<li><a href=\"").append(AcikDersService.kaynakYolu(k.slug())).append("\">")
                    .append(AcikSayfa.kac(k.baslik())).append("</a></li>\n");
        }
        g.append("</ul>\n");
    }

    private void haftaGezinme(StringBuilder g, int no) {
        g.append("<nav class=\"acik-gezinme\" aria-label=\"Haftalar arası\">\n");
        icerik.hafta(no - 1).ifPresent(o -> g.append("<a rel=\"prev\" href=\"").append(AcikDersService.haftaYolu(o.no()))
                .append("\">← Hafta ").append(o.no()).append("</a>\n"));
        icerik.hafta(no + 1).ifPresent(s -> g.append("<a rel=\"next\" href=\"").append(AcikDersService.haftaYolu(s.no()))
                .append("\">Hafta ").append(s.no()).append(" →</a>\n"));
        g.append("</nav>\n");
    }

    private void gunGezinme(StringBuilder g, Hafta h, int gunNo) {
        g.append("<nav class=\"acik-gezinme\" aria-label=\"Günler arası\">\n");
        List<Gun> gunler = h.gunler();
        for (int i = 0; i < gunler.size(); i++) {
            if (gunler.get(i).gun() != gunNo) {
                continue;
            }
            if (i > 0) {
                g.append("<a rel=\"prev\" href=\"").append(AcikDersService.gunYolu(h.no(), gunler.get(i - 1).gun()))
                        .append("\">← Gün ").append(gunler.get(i - 1).gun()).append("</a>\n");
            }
            g.append("<a href=\"").append(AcikDersService.haftaYolu(h.no())).append("\">Hafta ").append(h.no())
                    .append(" özeti</a>\n");
            if (i < gunler.size() - 1) {
                g.append("<a rel=\"next\" href=\"").append(AcikDersService.gunYolu(h.no(), gunler.get(i + 1).gun()))
                        .append("\">Gün ").append(gunler.get(i + 1).gun()).append(" →</a>\n");
            } else {
                icerik.hafta(h.no() + 1).ifPresent(s -> g.append("<a rel=\"next\" href=\"")
                        .append(AcikDersService.haftaYolu(s.no())).append("\">Hafta ").append(s.no()).append(" →</a>\n"));
            }
        }
        g.append("</nav>\n");
    }

    /** Programın kendisi (schema.org {@code Course}). */
    private Map<String, Object> program() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("@type", "Course");
        m.put("name", PROGRAM_ADI);
        m.put("description", PROGRAM_OZETI);
        m.put("inLanguage", "tr");
        m.put("isAccessibleForFree", true);
        if (!temelUrl.isEmpty()) {
            m.put("url", temelUrl + TaramaYolu.DERSLER);
        }
        m.put("provider", Map.of("@type", "Organization", "name", AcikSayfa.SITE_ADI));
        return m;
    }

    /** Ders/hafta/kaynak sayfası (schema.org {@code LearningResource}, programın parçası). */
    private Map<String, Object> kaynakNesnesi(String ad, String aciklama, String yol) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("@context", "https://schema.org");
        m.put("@type", "LearningResource");
        m.put("name", ad);
        m.put("description", AcikDersService.kirp(aciklama, ACIKLAMA_SINIRI));
        m.put("inLanguage", "tr");
        m.put("isAccessibleForFree", true);
        m.put("learningResourceType", "ders");
        if (!temelUrl.isEmpty()) {
            m.put("url", temelUrl + yol);
        }
        m.put("isPartOf", program());
        return m;
    }

    private Map<String, Object> parca(String tur, String ad, String yol) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("@type", tur);
        m.put("name", ad);
        m.put("url", mutlak(yol));
        return m;
    }

    private String mutlak(String yol) {
        return temelUrl + yol;
    }

    private static String[] adim(String ad, String yol) {
        return new String[]{ad, yol};
    }

    /** Özgün kaynak adresi yalnız {@code http(s)://} ise gösterilir (frontmatter'daki keyfi metin bağlantı olmaz). */
    private static Optional<String> ozgunUrl(Kaynak k) {
        String u = k.url() == null ? "" : k.url().strip();
        return u.matches("^https?://[^\\s\"<>]+$") ? Optional.of(u) : Optional.empty();
    }

    private static String tekSatir(String s) {
        return s == null ? "" : s.replaceAll("\\s+", " ").strip();
    }

    /** Markdown bağlantı metninde köşeli parantez kaçışı. */
    private static String mdBaglantiMetni(String s) {
        return tekSatir(s).replace("[", "\\[").replace("]", "\\]");
    }
}
