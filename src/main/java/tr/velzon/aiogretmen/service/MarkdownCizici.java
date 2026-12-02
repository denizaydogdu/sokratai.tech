package tr.velzon.aiogretmen.service;

import org.commonmark.Extension;
import org.commonmark.ext.gfm.tables.TablesExtension;
import org.commonmark.node.Link;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;
import tr.velzon.aiogretmen.repo.KaynakRepo;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * İçerik markdown'ını güvenli HTML'e çizen TEK yer (Faz 17.1): herkese açık sayfalar ({@link AcikDersService}),
 * uygulamadaki okuma paneli ({@link KaynakService#oku}) ve ders metni ({@link MufredatService}) aynı kuralı kullanır.
 *
 * <p>Güvenlik: {@code escapeHtml(true)} (içerikteki ham HTML kaçışlı metin olur) + {@code sanitizeUrls(true)}
 * ({@code javascript:} gibi bağlantı şemaları atılır); yalnız {@link SvgSuzgeci} izin listesine uyan ```svg
 * diyagramları canlı açılır ({@link KaynakService#semalariAc}).
 *
 * <p>Bağlantılar: repo-göreli bağlantı {@code tabanDizin}'e (ör. {@code content/kaynaklar}) göre çözülür. Başka bir
 * kaynak metnine giden ({@code x.md}) → {@code /kaynak/x}; repodaki diğer dosyalar → {@link #DEPO_URL}.
 * {@code http(s):}, {@code #…}, {@code /…} ve başka şemalar dokunulmaz. Böylece çıktıda göreli {@code href} kalmaz.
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

    /** Markdown → güvenli HTML parçası; bağlantılar {@code tabanDizin}'e göre çözülür (bkz. sınıf açıklaması). */
    public String html(String md, String tabanDizin) {
        HtmlRenderer renderer = HtmlRenderer.builder()
                .extensions(MD_EKLENTILER).escapeHtml(true).sanitizeUrls(true)
                .attributeProviderFactory(c -> (node, etiket, oznitelikler) -> {
                    if (node instanceof Link && oznitelikler.containsKey("href")) {
                        oznitelikler.put("href", baglantiCoz(oznitelikler.get("href"), tabanDizin));
                    }
                })
                .build();
        return KaynakService.semalariAc(renderer.render(mdParser.parse(md == null ? "" : md)));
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
