package tr.velzon.aiogretmen.service;

import org.commonmark.Extension;
import org.commonmark.ext.gfm.tables.TablesExtension;
import org.commonmark.node.AbstractVisitor;
import org.commonmark.node.Code;
import org.commonmark.node.HardLineBreak;
import org.commonmark.node.Heading;
import org.commonmark.node.Link;
import org.commonmark.node.Node;
import org.commonmark.node.SoftLineBreak;
import org.commonmark.node.Text;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;
import tr.velzon.aiogretmen.repo.KaynakRepo;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * İçerik markdown'ını güvenli HTML'e çizen TEK yer (Faz 17.1): herkese açık sayfalar ({@link AcikDersService}),
 * uygulamadaki okuma paneli ({@link KaynakService#oku}) ve ders metni ({@link MufredatService}) aynı kuralı kullanır.
 *
 * <p>Güvenlik: {@code escapeHtml(true)} (içerikteki ham HTML kaçışlı metin olur) + {@code sanitizeUrls(true)}
 * ({@code javascript:} gibi bağlantı şemaları atılır); yalnız {@link SvgSuzgeci} izin listesine uyan ```svg
 * diyagramları canlı açılır ({@link KaynakService#semalariAc}). Etkileşimli ```sahne ve ```sicaklik çitleri
 * {@link SahneCizici} ile açılır (ADR-0024).
 *
 * <p>Bağlantılar: repo-göreli bağlantı {@code tabanDizin}'e (ör. {@code content/kaynaklar}) göre çözülür. Başka bir
 * kaynak metnine giden ({@code x.md}) → {@code /kaynak/x}; repodaki diğer dosyalar → {@link #DEPO_URL}.
 * {@code http(s):}, {@code #…}, {@code /…} ve başka şemalar dokunulmaz. Böylece çıktıda göreli {@code href} kalmaz.
 *
 * <p>Okuma çizimi (Faz 17.4, {@link #okumaCizimi}): başlık düzeyleri belge ağacına göre düzeltilir (sayfanın h1'inden
 * sonra h3'e atlanmaz; içerik dosyası değişmez) ve her başlık içindekiler için kararlı, benzersiz bir {@code id}
 * ({@code b-} önekli) alır. Uygulamadaki ders kartı ham {@link #html} kullanır: oradaki h3 görünümü değişmez.
 */
public final class MarkdownCizici {

    /** İçerikteki repo-göreli bağlantıların gittiği yer (kaynak kodun herkese açık deposu). */
    public static final String DEPO_URL = "https://github.com/denizaydogdu/sokratai.tech/blob/main/";
    /** Herkese açık URL'de kullanılabilen kaynak slug'ı. */
    static final Pattern SLUG = Pattern.compile("^[a-z0-9][a-z0-9-]{0,99}$");
    private static final Pattern SEMA = Pattern.compile("^[a-zA-Z][a-zA-Z0-9+.-]*:");
    private static final Pattern KAYNAK_DOSYASI = Pattern.compile("^content/kaynaklar/([a-z0-9][a-z0-9-]{0,99})\\.md$");
    private static final List<Extension> MD_EKLENTILER = List.of(TablesExtension.create());

    private final Parser mdParser = Parser.builder().extensions(MD_EKLENTILER).build();
    private final KaynakRepo kaynakRepo;

    public MarkdownCizici(KaynakRepo kaynakRepo) {
        this.kaynakRepo = kaynakRepo;
    }

    /** Başlık kimliği öneki: kimlik uygulamadaki sabit öğe kimlikleriyle ({@code icerik} vb.) çakışmasın. */
    static final String KIMLIK_ONEKI = "b-";

    /** İçindekiler girdisi: düzeltilmiş düzey (2…6), düz metin ve {@code id}. */
    public record Baslik(int duzey, String metin, String kimlik) {
    }

    /** Okuma çizimi: güvenli HTML + belge sırasıyla başlıklar. */
    public record Cizim(String html, List<Baslik> basliklar) {
    }

    /** Markdown → güvenli HTML parçası; bağlantılar {@code tabanDizin}'e göre çözülür (bkz. sınıf açıklaması). */
    public String html(String md, String tabanDizin) {
        return ciz(md, tabanDizin, false).html();
    }

    /**
     * Okunacak sayfa çizimi (Faz 17.4): {@link #html} kuralları + başlık düzeyi düzeltmesi + başlık kimlikleri.
     * Düzeltme belge ağacına göredir: bir başlık, kendinden önceki daha üst (daha küçük {@code #}) başlığın bir alt
     * düzeyi olur; üstü yoksa h2. Böylece ders günündeki {@code ###} başlıklar h2, kaynaktaki öndeki
     * {@code ### Bu metin ne anlatıyor?} h2 olur; düzgün belge ({@code ## → ###}) değişmez, h1 hiç üretilmez.
     */
    public Cizim okumaCizimi(String md, String tabanDizin) {
        return ciz(md, tabanDizin, true);
    }

    private Cizim ciz(String md, String tabanDizin, boolean okuma) {
        Node belge = mdParser.parse(md == null ? "" : md);
        Map<Node, String> kimlikler = new IdentityHashMap<>();
        List<Baslik> basliklar = new ArrayList<>();
        if (okuma) {
            basliklariDuzenle(belge, kimlikler, basliklar);
        }
        HtmlRenderer renderer = HtmlRenderer.builder()
                .extensions(MD_EKLENTILER).escapeHtml(true).sanitizeUrls(true)
                .attributeProviderFactory(c -> (node, etiket, oznitelikler) -> {
                    if (node instanceof Link && oznitelikler.containsKey("href")) {
                        oznitelikler.put("href", baglantiCoz(oznitelikler.get("href"), tabanDizin));
                    } else if (node instanceof Heading && kimlikler.containsKey(node)) {
                        oznitelikler.put("id", kimlikler.get(node));
                    }
                })
                .build();
        String govde = KaynakService.semalariAc(renderer.render(belge));
        // ADR-0024: ```sahne / ```sicaklik çitleri; adım metni aynı kurallı çizicinin satır içi çıktısıdır
        govde = SahneCizici.ac(govde, adim -> satirIci(renderer.render(mdParser.parse(adim))));
        return new Cizim(govde, List.copyOf(basliklar));
    }

    /**
     * Tek paragraflık çizimin dış {@code <p>…</p>} sarmalını atar (adım metni {@code <li>} içine girer). Çizim tek
     * paragraf değilse (başlık, alıntı, liste) {@code null}: adım satır içi metin olmalı, sahne açılmaz.
     */
    static String satirIci(String html) {
        String s = html.strip();
        if (s.startsWith("<p>") && s.endsWith("</p>") && s.indexOf("<p>", 3) < 0) {
            return s.substring(3, s.length() - 4);
        }
        return null;
    }

    /** Başlık düzeylerini ağaca göre düzeltir (bkz. {@link #okumaCizimi}), benzersiz kimlik verir. */
    private static void basliklariDuzenle(Node belge, Map<Node, String> kimlikler, List<Baslik> basliklar) {
        List<Heading> hepsi = new ArrayList<>();
        belge.accept(new AbstractVisitor() {
            @Override
            public void visit(Heading heading) {
                hepsi.add(heading);
            }
        });
        Deque<int[]> yigin = new ArrayDeque<>(); // {özgün düzey, yeni düzey}
        Set<String> kullanilan = new HashSet<>();
        for (Heading h : hepsi) {
            int ozgun = h.getLevel();
            while (!yigin.isEmpty() && yigin.peekLast()[0] >= ozgun) {
                yigin.removeLast();
            }
            int yeni = Math.min(6, yigin.isEmpty() ? 2 : yigin.peekLast()[1] + 1);
            yigin.addLast(new int[]{ozgun, yeni});
            h.setLevel(yeni);

            String metin = duzMetin(h).replaceAll("\\s+", " ").strip();
            String taban = KIMLIK_ONEKI + OkumaYardimi.kimlik(metin);
            String kimlik = taban;
            for (int i = 2; !kullanilan.add(kimlik); i++) {
                kimlik = taban + "-" + i;
            }
            kimlikler.put(h, kimlik);
            basliklar.add(new Baslik(yeni, metin, kimlik));
        }
    }

    /** Başlığın biçimsiz metni (vurgu/kod işaretleri olmadan). */
    private static String duzMetin(Node dugum) {
        StringBuilder sb = new StringBuilder();
        dugum.accept(new AbstractVisitor() {
            @Override
            public void visit(Text text) {
                sb.append(text.getLiteral());
            }

            @Override
            public void visit(Code code) {
                sb.append(code.getLiteral());
            }

            @Override
            public void visit(SoftLineBreak softLineBreak) {
                sb.append(' ');
            }

            @Override
            public void visit(HardLineBreak hardLineBreak) {
                sb.append(' ');
            }
        });
        return sb.toString();
    }

    /** Repo-göreli bağlantıyı sitede çalışan mutlak adrese çevirir (bkz. sınıf açıklaması). */
    public String baglantiCoz(String href, String tabanDizin) {
        if (href == null || href.isEmpty() || href.startsWith("#") || href.startsWith("/")
                || SEMA.matcher(href).find()) {
            return href;
        }
        int kes = href.length();
        for (char c : new char[]{'#', '?'}) {
            int i = href.indexOf(c);
            if (i >= 0 && i < kes) {
                kes = i;
            }
        }
        String yol = href.substring(0, kes);
        String ek = href.substring(kes);
        Deque<String> parcalar = new ArrayDeque<>();
        for (String p : (tabanDizin + "/" + yol).split("/")) {
            if (p.isEmpty() || p.equals(".")) {
                continue;
            }
            if (p.equals("..")) {
                if (parcalar.isEmpty()) {
                    return href; // repo kökünün dışına çıkıyor: dokunma
                }
                parcalar.removeLast();
            } else {
                parcalar.addLast(p);
            }
        }
        String cozulen = String.join("/", parcalar);
        Matcher m = KAYNAK_DOSYASI.matcher(cozulen);
        if (m.matches() && SLUG.matcher(m.group(1)).matches() && kaynakRepo.bul(m.group(1)).isPresent()) {
            int parca = ek.indexOf('#'); // sorgu atılır, parça (sorgudan sonra gelse de) korunur
            return AcikDersService.kaynakYolu(m.group(1)) + (parca >= 0 ? ek.substring(parca) : "");
        }
        return DEPO_URL + cozulen.replace(" ", "%20") + ek;
    }
}
