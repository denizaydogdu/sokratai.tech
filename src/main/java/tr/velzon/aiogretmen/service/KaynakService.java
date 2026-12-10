package tr.velzon.aiogretmen.service;

import org.springframework.stereotype.Service;
import tr.velzon.aiogretmen.repo.KaynakRepo;
import tr.velzon.aiogretmen.repo.SahneBicimi;
import tr.velzon.aiogretmen.types.BulunamadiException;
import tr.velzon.aiogretmen.types.Kaynak;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Eğitim kaynakları: listeleme, okuma (HTML) ve AI bağlamına enjeksiyon. */
@Service
public class KaynakService {

    /** AI bağlamı toplam üst sınırı (tüm hafta kaynakları). SVG ayıklandıktan sonra saf metin. */
    private static final int BAGLAM_KARAKTER_SINIRI = 14000;
    /** Her kaynaktan alınan ÖZ (baş kısım): tek kaynak bütçeyi yutup diğer konuları aç bırakmasın. */
    private static final int KAYNAK_BASI_SINIR = 3000;
    /**
     * ```svg diyagram blokları — AI bağlamı için markup gürültüsü; okuma sayfasında canlı çizilir.
     * Çitler SATIR BAŞINA sabit (^```svg$ … ^```$): kapanmayan bir svg çiti, sonraki ```java gibi
     * bir bloğun backtick'lerine yanlış eşleşip aradaki metni silmesin (inceleme UYARI'sı).
     */
    static final Pattern SVG_MD_FENCE =
            Pattern.compile("^```svg$.*?^```$", Pattern.DOTALL | Pattern.MULTILINE);

    /** Kaynak metinlerinin repo içindeki yeri: göreli bağlantılar buna göre çözülür ({@link MarkdownCizici}). */
    static final String TABAN_DIZIN = "content/kaynaklar";

    private final KaynakRepo kaynakRepo;
    /** Herkese açık sayfayla ortak çizim: {@code x.md} → {@code /kaynak/x}, güvensiz şema atılır (Faz 17.1). */
    private final MarkdownCizici cizici;

    public KaynakService(KaynakRepo kaynakRepo) {
        this.kaynakRepo = kaynakRepo;
        this.cizici = new MarkdownCizici(kaynakRepo);
    }

    public List<Kaynak> liste() {
        return kaynakRepo.hepsi().stream().map(Kaynak::meta).toList();
    }

    public Map<String, Object> oku(String slug) {
        Kaynak k = kaynakRepo.bul(slug)
                .orElseThrow(() -> new BulunamadiException("Kaynak bulunamadı: " + slug));
        // Faz 17.4: herkese açık kaynak sayfasıyla aynı okuma çizimi (başlık düzeyi + kimlik) ve okuma yardımları
        MarkdownCizici.Cizim cizim = cizici.okumaCizimi(k.govde(), TABAN_DIZIN);
        return Map.of(
                "slug", k.slug(), "baslik", k.baslik(), "yazar", k.yazar(),
                "tarih", k.tarih(), "url", k.url(), "etiketler", k.etiketler(),
                "kutuphane", k.kutuphane(), // Faz 16: grup kodu ya da ""
                "html", cizim.html(),
                "okumaDk", OkumaYardimi.dakika(k.govde()),
                "icindekiler", icindekiler(cizim.basliklar()));
    }

    /** İçindekiler: yalnız h2/h3 (daha derini listeyi kalabalıklaştırır); düzey, düz metin, kimlik. */
    public static List<Map<String, Object>> icindekiler(List<MarkdownCizici.Baslik> basliklar) {
        return basliklar.stream().filter(b -> b.duzey() <= 3)
                .map(b -> Map.<String, Object>of("duzey", b.duzey(), "metin", b.metin(), "kimlik", b.kimlik()))
                .toList();
    }

    /**
     * ```svg fence'lerini CANLI inline SVG'ye açar. escapeHtml(true) KALIR — yalnız açıkça
     * "svg" olarak işaretlenmiş diyagram blokları açılır (least-privilege). Diyagramlar içerik
     * yazarının (AI) ürettiği artefaktlardır; yine de yalnız {@link SvgSuzgeci} izin listesine uyan blok açılır
     * (olay özniteliği/script/href geçemez) ve CSP (default-src 'self') script'i ayrıca bloke eder.
     */
    static final Pattern SVG_FENCE =
            Pattern.compile("<pre><code class=\"language-svg\">(.*?)</code></pre>", Pattern.DOTALL);

    static String semalariAc(String html) {
        Matcher m = SVG_FENCE.matcher(html);
        StringBuilder sb = new StringBuilder();
        while (m.find()) {
            String svg = m.group(1)
                    .replace("&lt;", "<").replace("&gt;", ">")
                    .replace("&quot;", "\"").replace("&#39;", "'")
                    .replace("&amp;", "&"); // &amp; en SON (çift-çözmeyi önler)
            // izin listesi (SvgSuzgeci, ADR-0020): uymayan blok açılmaz, kaçışlı kod bloğu olarak kalır
            svg = SvgSuzgeci.yorumsuz(svg); // yorumlar doğrulamadan ve çıktıdan önce silinir
            String yerine = SvgSuzgeci.guvenliMi(svg) ? "<figure class=\"oku-sema\">" + svg + "</figure>" : m.group();
            m.appendReplacement(sb, Matcher.quoteReplacement(yerine));
        }
        m.appendTail(sb);
        return sb.toString();
    }

    /**
     * Ham çalışma metni (Türkçe) + meta — MCP <code>kaynak(slug)</code> aracı ve
     * <code>kaynak://{slug}</code> kaynağı için. ```svg diyagram blokları ayıklanır (LLM için gürültü).
     * LLM çağrılmaz: yalnız dosyadaki metin sunulur, muhakeme istemcide kalır.
     *
     * @throws BulunamadiException slug yoksa
     */
    public Map<String, Object> hamKaynak(String slug) {
        Kaynak k = kaynakRepo.bul(slug)
                .orElseThrow(() -> new BulunamadiException("Kaynak bulunamadı: " + slug));
        return Map.of(
                "slug", k.slug(), "baslik", k.baslik(), "yazar", k.yazar(),
                "tarih", k.tarih(), "url", k.url(), "etiketler", k.etiketler(),
                "metin", semaSiz(k.govde()));
    }

    /**
     * Aktif haftayla etiket-eşleşen çalışma metinleri — sistem prompt'una girer. SVG AI bağlamından ayıklanır.
     * Sıra ÖNCELİKLİ, alfabetik değil: bütçe (~4 öz) aşılınca sondakiler kırpılır; alfabetik sırada her
     * haftaya etiketli genel metinler haftanın kendi metnini ({@code haftaNN-…}) dışarıda bırakıyordu.
     */
    public String baglamIcin(int hafta) {
        String haftaOneki = String.format("hafta%02d-", hafta);
        List<String> parcalar = kaynakRepo.haftaninKaynaklari(hafta).stream()
                .sorted(Comparator.comparing((Kaynak k) -> !k.slug().startsWith(haftaOneki)) // haftanın kendisi
                        .thenComparingInt(k -> k.etiketler().size()))                        // özel → genel
                .map(k -> "### " + k.baslik() + " · " + k.yazar() + "\n" + semaSiz(k.govde()))
                .toList();
        return BaglamKirpici.birlestir(parcalar, KAYNAK_BASI_SINIR, BAGLAM_KARAKTER_SINIRI,
                "(Bu haftayla eşleşen kaynak metni yok.)");
    }

    /**
     * ```svg diyagram bloklarını AI bağlamından çıkarır (yerine kısa etiket), ```sahne/```sicaklik çitlerini düz metne
     * çevirir (ADR-0024); okuma render'ı etkilenmez.
     */
    static String semaSiz(String md) {
        return SVG_MD_FENCE.matcher(SahneBicimi.metinHali(md)).replaceAll("(diyagram: görsel özet)");
    }
}
