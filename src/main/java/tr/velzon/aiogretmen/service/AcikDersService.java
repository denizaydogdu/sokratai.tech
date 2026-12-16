package tr.velzon.aiogretmen.service;

import org.commonmark.Extension;
import org.commonmark.ext.gfm.tables.TablesExtension;
import org.commonmark.node.Node;
import org.commonmark.node.Paragraph;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.text.TextContentRenderer;
import org.springframework.stereotype.Service;
import tr.velzon.aiogretmen.repo.ContentRepo;
import tr.velzon.aiogretmen.repo.KaynakRepo;
import tr.velzon.aiogretmen.repo.SahneBicimi;
import tr.velzon.aiogretmen.repo.SayfaRepo;
import tr.velzon.aiogretmen.repo.TemellerRepo;
import tr.velzon.aiogretmen.types.BilgiSayfasi;
import tr.velzon.aiogretmen.types.Gun;
import tr.velzon.aiogretmen.types.Hafta;
import tr.velzon.aiogretmen.types.Kaynak;
import tr.velzon.aiogretmen.types.Kutuphane;
import tr.velzon.aiogretmen.types.KutuphaneGrubu;
import tr.velzon.aiogretmen.types.MulakatAlan;
import tr.velzon.aiogretmen.types.MulakatKonu;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Herkese açık, salt okunur ders içeriği (Faz 12, ADR-0020): JS çalıştırmayan arama motoru ve AI tarayıcıları için
 * sunucuda çizilen sayfaların verisi. Yalnız müfredat haftaları ({@code content/hafta-NN}) ve Türkçe kaynak metinleri
 * ({@code content/kaynaklar}); mülakat içeriği (ADR-0011) ve atölye bu servise HİÇ bağlanmaz. "Java ve Backend
 * Temelleri" dersi (Faz 25, ADR-0026) yalnız {@code content/temeller}'den ({@link TemellerRepo}) gelir; sorular
 * doğru cevap ve açıklamasıyla yayımlanır (cevap kaydı ve AI açıklaması yok).
 *
 * <p>Ziyaretçi/ilerleme bilgisi YOK: haftalık kilit, görev durumu, quiz puanı uygulanmaz — her şey okunur. Quiz
 * cevapları yayımlanmaz (yalnız ders metni + görev metni).
 *
 * <p>Güven sayfaları (Faz 17.3: Hakkında, Gizlilik) {@code content/sayfalar}'dan gelir; yalnız {@link #BILGI_SAYFALARI}.
 *
 * <p>Markdown güvenliği ve bağlantı çözümü {@link MarkdownCizici}'de (uygulamadaki okuma paneli ve ders metniyle ortak).
 */
@Service
public class AcikDersService {

    /** Herkese açık URL'de kullanılabilen slug (dosya adı bu biçimde değilse sayfa/site haritası dışında kalır). */
    private static final Pattern SLUG = MarkdownCizici.SLUG;
    private static final Pattern ISO_TARIH = Pattern.compile("^\\d{4}-\\d{2}-\\d{2}$");

    private static final List<Extension> MD_EKLENTILER = List.of(TablesExtension.create());
    private final Parser mdParser = Parser.builder().extensions(MD_EKLENTILER).build();
    /** İçerikteki repo-göreli bağlantıların gittiği yer (kaynak kodun herkese açık deposu). */
    public static final String DEPO_URL = MarkdownCizici.DEPO_URL;
    private final TextContentRenderer metinRenderer = TextContentRenderer.builder().build();

    private final ContentRepo contentRepo;
    private final KaynakRepo kaynakRepo;
    private final MarkdownCizici cizici;

    /**
     * Yayımlanan güven sayfaları (Faz 17.3), bu sırayla: {@code content/sayfalar/<ad>.md} → {@code /<ad>}. Liste
     * sabittir: dizine düşen başka bir dosya kendiliğinden sayfa olmaz (rotası {@code web/AcikDersController}'da
     * tek tek tanımlı, çerezsiz yolu {@code config/TaramaYolu}'nda).
     */
    public static final List<String> BILGI_SAYFALARI = List.of("hakkinda", "gizlilik");
    private final SayfaRepo sayfaRepo;

    /** Mimarın Kütüphanesi (Faz 16): {@code /kutuphane} dizini yalnız üyesi varsa yayımlanır. */
    private final KutuphaneService kutuphaneService;

    /** Java ve Backend Temelleri (Faz 25, ADR-0026). */
    private final TemellerRepo temellerRepo;
    /** {@link #temelAlanlari()} açılışta bir kez süzülür (içerik çalışırken değişmez). */
    private final List<MulakatAlan> temelAlanlari;

    public AcikDersService(ContentRepo contentRepo, KaynakRepo kaynakRepo, SayfaRepo sayfaRepo,
                           KutuphaneService kutuphaneService, TemellerRepo temellerRepo) {
        this.temellerRepo = temellerRepo;
        this.contentRepo = contentRepo;
        this.kaynakRepo = kaynakRepo;
        this.sayfaRepo = sayfaRepo;
        this.kutuphaneService = kutuphaneService;
        this.cizici = new MarkdownCizici(kaynakRepo);
        this.temelAlanlari = temelAlanlariniDenetle(temellerRepo.alanlar());
    }

    /**
     * Temeller içeriği açılışta denetlenir (fail-fast): sitede ve uygulamanın alt bilgisinde {@code /temeller}
     * bağlantısı koşulsuz durur; içerik boşsa ya da bir slug URL'ye uygun değilse sessizce süzmek o bağlantıyı
     * 404'e çevirirdi (Faz 25 inceleme bulgusu). Geçersiz slug bir içerik hatasıdır.
     */
    private static List<MulakatAlan> temelAlanlariniDenetle(List<MulakatAlan> alanlar) {
        if (alanlar.isEmpty()) {
            throw new IllegalStateException("content/temeller içinde hiç alan yok");
        }
        for (MulakatAlan a : alanlar) {
            if (!slugMu(a.slug())) {
                throw new IllegalStateException("Temeller alan slug'ı URL'ye uygun değil: '" + a.slug() + "'");
            }
            if (a.konular().isEmpty()) {
                throw new IllegalStateException("Temeller alanında konu yok: '" + a.slug() + "'");
            }
            for (MulakatKonu k : a.konular()) {
                if (!slugMu(k.slug())) {
                    throw new IllegalStateException("Temeller konu slug'ı URL'ye uygun değil: '" + a.slug() + "/"
                            + k.slug() + "'");
                }
            }
        }
        return List.copyOf(alanlar);
    }

    /** @return dosyası olan güven sayfaları, {@link #BILGI_SAYFALARI} sırasıyla. */
    public List<BilgiSayfasi> bilgiSayfalari() {
        return BILGI_SAYFALARI.stream().map(sayfaRepo::bul).flatMap(Optional::stream).toList();
    }

    /** @return yalnız {@link #BILGI_SAYFALARI}'ndaki ad için (dosyası varsa) sayfa. */
    public Optional<BilgiSayfasi> bilgiSayfasi(String ad) {
        return BILGI_SAYFALARI.contains(ad) ? sayfaRepo.bul(ad) : Optional.empty();
    }

    public static String bilgiSayfasiYolu(String ad) {
        return "/" + ad;
    }

    /** Mimarın Kütüphanesi dizininin yolu (Faz 16): çerezsiz tarama yolu listesindekiyle aynı sabit. */
    public static final String KUTUPHANE_YOLU = tr.velzon.aiogretmen.config.TaramaYolu.KUTUPHANE;

    /** @return Mimarın Kütüphanesi (Faz 16); üyesi yoksa {@link Kutuphane#bosMu()} ve sayfa yayımlanmaz. */
    public Kutuphane kutuphane() {
        return kutuphaneService.kutuphane();
    }

    /** @return metnin kütüphane grubu (kaynak sayfasındaki "Mimarın Kütüphanesi: grup" bağlantısı için); yoksa boş. */
    public Optional<KutuphaneGrubu> kutuphaneGrubu(Kaynak k) {
        return kutuphaneService.grup(k.kutuphane());
    }

    /** "Java ve Backend Temelleri" dizininin yolu (Faz 25): çerezsiz tarama yolu listesindekiyle aynı sabit. */
    public static final String TEMELLER_YOLU = tr.velzon.aiogretmen.config.TaramaYolu.TEMELLER;

    /**
     * @return URL'ye uygun slug'lı alanlar, her birinde yalnız URL'ye uygun slug'lı konular; konusu kalmayan alan
     *         listede yok (kaynak metinlerindeki slug kuralıyla aynı)
     */
    public List<MulakatAlan> temelAlanlari() {
        return temelAlanlari;
    }

    /** @return slug biçimsizse ya da yoksa boş (dışarıdan gelen metin yalnız biçim denetiminden sonra aranır). */
    public Optional<MulakatAlan> temelAlani(String alanSlug) {
        if (!slugMu(alanSlug)) {
            return Optional.empty();
        }
        return temelAlanlari().stream().filter(a -> a.slug().equals(alanSlug)).findFirst();
    }

    /** @return iki slug da biçimliyse ve konu varsa konu; değilse boş. */
    public Optional<MulakatKonu> temelKonusu(String alanSlug, String konuSlug) {
        if (!slugMu(alanSlug) || !slugMu(konuSlug)) {
            return Optional.empty();
        }
        return temelAlani(alanSlug).flatMap(a -> a.konular().stream()
                .filter(k -> k.slug().equals(konuSlug)).findFirst());
    }

    /** @return alanın içerik dizini ({@code content/temeller/<NN-alan>}): göreli bağlantılar buna göre çözülür. */
    public String temelTabanDizini(String alanSlug) {
        return "content/temeller" + temellerRepo.alanDizini(alanSlug).map(d -> "/" + d).orElse("");
    }

    /** @return herkese açık URL parçası olabilecek slug mı ({@code [a-z0-9][a-z0-9-]*}, en çok 100 karakter). */
    public static boolean slugMu(String s) {
        return s != null && SLUG.matcher(s).matches();
    }

    public List<Hafta> haftalar() {
        return contentRepo.haftalar();
    }

    public Optional<Hafta> hafta(int no) {
        return contentRepo.hafta(no);
    }

    public Optional<Gun> gun(int hafta, int gun) {
        return hafta(hafta).flatMap(h -> h.gunler().stream().filter(g -> g.gun() == gun).findFirst());
    }

    /** @return URL'ye uygun slug'lı tüm kaynak metinleri (gövdeli), dosya adı sırasıyla. */
    public List<Kaynak> kaynaklar() {
        return kaynakRepo.hepsi().stream().filter(k -> SLUG.matcher(k.slug()).matches()).toList();
    }

    /** @return slug biçimsizse ya da yoksa boş (dışarıdan gelen metin yalnız biçim denetiminden sonra aranır). */
    public Optional<Kaynak> kaynak(String slug) {
        if (slug == null || !SLUG.matcher(slug).matches()) {
            return Optional.empty();
        }
        return kaynakRepo.bul(slug);
    }

    public List<Kaynak> haftaninKaynaklari(int hafta) {
        return kaynaklar().stream().filter(k -> k.etiketler().contains(hafta)).toList();
    }

    /** Markdown → güvenli HTML parçası; kural tek yerde: {@link MarkdownCizici#html}. */
    public String html(String md, String tabanDizin) {
        return cizici.html(md, tabanDizin);
    }

    /**
     * Kısa metin (soru şıkkı, AI notu) için {@link #html}: tek paragrafsa dış {@code <p>} sarmalı atılır ({@code <li>}
     * içine satır içi girer); değilse (kod bloğu, liste) blok HTML olduğu gibi döner.
     */
    public String satirIciHtml(String md, String tabanDizin) {
        String h = cizici.html(md, tabanDizin);
        String satir = MarkdownCizici.satirIci(h);
        return satir == null ? h : satir;
    }

    /**
     * Herkese açık sayfa gövdesi (Faz 17.4): {@link #html} kuralları + başlık düzeyi düzeltmesi (h1 → h3 atlanmaz) +
     * içindekiler için başlık kimlikleri: {@link MarkdownCizici#okumaCizimi}.
     */
    public MarkdownCizici.Cizim okumaCizimi(String md, String tabanDizin) {
        return cizici.okumaCizimi(md, tabanDizin);
    }

    /** Repo-göreli bağlantıyı sitede çalışan mutlak adrese çevirir: {@link MarkdownCizici#baglantiCoz}. */
    String baglantiCoz(String href, String tabanDizin) {
        return cizici.baglantiCoz(href, tabanDizin);
    }

    /**
     * @return ```svg blokları tamamen çıkarılmış, ```sahne/```sicaklik çitleri düz metne çevrilmiş markdown
     * (llms-full.txt için; diyagram markup'ı metin değil, adım metni ise öyle: ADR-0024)
     */
    public static String semasiz(String md) {
        return KaynakService.SVG_MD_FENCE.matcher(SahneBicimi.metinHali(md == null ? "" : md)).replaceAll("").replaceAll("\n{3,}", "\n\n")
                .strip();
    }

    /**
     * Sayfa açıklaması (meta description): başlıklar ve diyagramlar atlanır, ilk paragrafların düz metni; boşluklar
     * tek boşluğa iner, {@code sinir} karakteri aşarsa sözcük sınırında kesilip {@code …} eklenir.
     */
    public String ozet(String md, int sinir) {
        Node belge = mdParser.parse(semasiz(md));
        StringBuilder sb = new StringBuilder();
        for (Node n = belge.getFirstChild(); n != null && sb.length() <= sinir; n = n.getNext()) {
            if (n instanceof Paragraph) {
                sb.append(metinRenderer.render(n)).append(' ');
            }
        }
        return kirp(sb.toString(), sinir);
    }

    /** Boşlukları sadeleştirir; uzunsa sözcük sınırında keser ve {@code …} ekler. */
    public static String kirp(String metin, int sinir) {
        if (sinir <= 0) {
            return "";
        }
        String s = metin == null ? "" : metin.replaceAll("\\s+", " ").strip();
        if (s.length() <= sinir) {
            return s;
        }
        String kes = s.substring(0, sinir - 1);
        int bosluk = kes.lastIndexOf(' ');
        if (bosluk > sinir / 2) {
            kes = kes.substring(0, bosluk);
        }
        return kes.replaceAll("[\\s,;:.\\-—]+$", "") + "…";
    }

    /** Herkese açık sayfanın kökten yolu ve (biliniyorsa) son değişiklik tarihi — site haritası satırı. */
    public record SayfaYolu(String yol, LocalDate sonDegisiklik) {
    }

    public static String haftaYolu(int hafta) {
        return "/hafta/" + hafta;
    }

    public static String gunYolu(int hafta, int gun) {
        return "/hafta/" + hafta + "/gun/" + gun;
    }

    public static String kaynakYolu(String slug) {
        return "/kaynak/" + slug;
    }

    public static String temelAlanYolu(String alanSlug) {
        return TEMELLER_YOLU + "/" + alanSlug;
    }

    public static String temelKonuYolu(String alanSlug, String konuSlug) {
        return TEMELLER_YOLU + "/" + alanSlug + "/" + konuSlug;
    }

    /**
     * @return {@code /dersler} + (üyesi varsa) {@code /kutuphane} (Faz 16) + her hafta + her gün + her kaynak sayfası +
     *         (konusu varsa) {@code /temeller}, her alanı ve her konusu (Faz 25) + güven sayfaları (Faz 17.3; ana sayfa
     *         HARİÇ — o SPA kabuğudur); mülakat/atölye hiçbir zaman. {@code lastmod} yalnız kaynak metinlerinde ve
     *         güven sayfalarında (frontmatter {@code tarih});
     *         ders dosyalarının zamanı dağıtımda (git checkout / Docker COPY) ilerlediğinden yanıltıcı olurdu.
     */
    public List<SayfaYolu> sayfaYollari() {
        List<SayfaYolu> yollar = new java.util.ArrayList<>();
        yollar.add(new SayfaYolu("/dersler", null));
        if (!kutuphane().bosMu()) {
            yollar.add(new SayfaYolu(KUTUPHANE_YOLU, null));
        }
        for (Hafta h : haftalar()) {
            yollar.add(new SayfaYolu(haftaYolu(h.no()), null));
            for (Gun g : h.gunler()) {
                yollar.add(new SayfaYolu(gunYolu(h.no(), g.gun()), null));
            }
        }
        for (Kaynak k : kaynaklar()) {
            yollar.add(new SayfaYolu(kaynakYolu(k.slug()), kaynakTarihi(k).orElse(null)));
        }
        List<MulakatAlan> temeller = temelAlanlari();
        if (!temeller.isEmpty()) {
            yollar.add(new SayfaYolu(TEMELLER_YOLU, null));
        }
        for (MulakatAlan a : temeller) {
            yollar.add(new SayfaYolu(temelAlanYolu(a.slug()), null));
            for (MulakatKonu k : a.konular()) {
                yollar.add(new SayfaYolu(temelKonuYolu(a.slug(), k.slug()), null));
            }
        }
        for (BilgiSayfasi b : bilgiSayfalari()) {
            yollar.add(new SayfaYolu(bilgiSayfasiYolu(b.ad()), isoTarih(b.tarih()).orElse(null)));
        }
        return List.copyOf(yollar);
    }

    /** Kaynak tarihi: frontmatter {@code tarih} geçerli bir YYYY-AA-GG ise o; değilse yok. */
    public Optional<LocalDate> kaynakTarihi(Kaynak k) {
        return isoTarih(k.tarih());
    }

    /** Frontmatter tarihi geçerli bir YYYY-AA-GG ise o; değilse (boş, biçimsiz, takvimde yok) boş. */
    public static Optional<LocalDate> isoTarih(String tarih) {
        if (tarih != null && ISO_TARIH.matcher(tarih).matches()) {
            try {
                return Optional.of(LocalDate.parse(tarih));
            } catch (DateTimeParseException e) {
                // geçersiz takvim tarihi (ör. 2026-02-31) → lastmod yazılmaz
            }
        }
        return Optional.empty();
    }
}
