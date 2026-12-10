package tr.velzon.aiogretmen.repo;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Etkileşimli ders çitlerinin BİÇİMİ (ADR-0024): ```sahne (adım adım ilerleyen diyagram) ve ```sicaklik (sıcaklık
 * oyun alanı). Saf metin işlevleri: dosya okumaz, HTML üretmez. HTML çizimi ve SVG izin listesi denetimi servis
 * katmanındadır ({@code service.SahneCizici}); bu sınıf repo katmanında durur, çünkü AI'a giden ham ders metni
 * ({@link ContentRepo#hamGun}) de çitin düz metin hâlini ({@link #metinHali}) kullanır.
 *
 * <p>Sahne çiti, satır başında {@code ---} olan iki ayraçla üç bölümdür: başlık satırları ({@code baslik:},
 * {@code onek:}), tek bir {@code <svg>…</svg>} ve numaralı adım listesi ({@code 1. …}). Adıma ait SVG öğeleri
 * {@code id="<onek>-adim-<n>"} (isteğe bağlı ek: {@code <onek>-adim-<n>-ok}) taşır; tam desen {@link #adimDeseni}.
 * Sıcaklık çiti: başlık satırları ({@code baslik:}, {@code istem:}), ayraç, {@code aday: logit} satırları.
 *
 * <p>Biçime uymayan çit {@link Optional#empty()} döner; çizici onu kaçışlı kod bloğu olarak bırakır (görünür hata).
 */
public final class SahneBicimi {

    /** Sahne öneki: küçük harf + rakam, tiresiz (ör. {@code rag}); tiresiz olması {@code -adim-} ayrımını kesinleştirir. */
    public static final Pattern ONEK = Pattern.compile("^[a-z][a-z0-9]{1,19}$");
    public static final int EN_AZ_ADIM = 2;
    public static final int EN_COK_ADIM = 12;
    public static final int EN_AZ_ADAY = 2;
    public static final int EN_COK_ADAY = 12;
    static final int BASLIK_SINIRI = 120;
    static final int ISTEM_SINIRI = 200;
    static final int ADAY_SINIRI = 30;

    /** Markdown'da çit: satır başında açılır ve kapanır (```svg çitleriyle aynı kural, KaynakService.SVG_MD_FENCE). */
    public static final Pattern SAHNE_MD_CITI =
            Pattern.compile("^```sahne[ \\t]*\\r?\\n(.*?)^```[ \\t]*\\r?$", Pattern.DOTALL | Pattern.MULTILINE);
    public static final Pattern SICAKLIK_MD_CITI =
            Pattern.compile("^```sicaklik[ \\t]*\\r?\\n(.*?)^```[ \\t]*\\r?$", Pattern.DOTALL | Pattern.MULTILINE);

    private static final Pattern AYRAC = Pattern.compile("(?m)^---[ \\t]*$");
    private static final Pattern BASLIK_SATIRI = Pattern.compile("^([a-z]+):[ \\t]*(.*)$");
    private static final Pattern ADIM_SATIRI = Pattern.compile("^([1-9][0-9]?)\\.[ \\t]+(\\S.*)$");
    private static final Pattern ADAY_SATIRI = Pattern.compile("^(.+?):[ \\t]*(-?[0-9]{1,2}(?:\\.[0-9]{1,2})?)$");
    /**
     * SVG'deki çift tırnaklı id değerleri, YALNIZ açılış etiketinin içinden ({@code <text>} içindeki
     * {@code id="…"} yazısı öğe sayılmaz); SvgSuzgeci yalnız çift tırnağa izin verir.
     */
    private static final Pattern ID = Pattern.compile("<[a-zA-Z][^<>]*?\\sid\\s*=\\s*\"([^\"<>]*)\"");
    private static final Pattern YORUM = Pattern.compile("<!--.*?-->", Pattern.DOTALL);
    private static final Locale TR = Locale.forLanguageTag("tr");

    private SahneBicimi() {
    }

    /** Çözülmüş sahne: SVG henüz izin listesinden GEÇMEMİŞTİR (çizici denetler). */
    public record Sahne(String baslik, String onek, String svg, List<String> adimlar) {
        public Sahne {
            adimlar = List.copyOf(adimlar);
        }
    }

    /** Bir aday (sonraki token adayı) ve logit'i (modelin ham puanı). */
    public record Aday(String metin, double logit) {
    }

    /** Çözülmüş sıcaklık oyun alanı. */
    public record Sicaklik(String baslik, String istem, List<Aday> adaylar) {
        public Sicaklik {
            adaylar = List.copyOf(adaylar);
        }

        /** softmax(logit / T): aday sırasıyla olasılıklar (toplam 1). */
        public double[] olasiliklar(double t) {
            return SahneBicimi.softmax(adaylar.stream().mapToDouble(Aday::logit).toArray(), t);
        }
    }

    /**
     * Adım öğesi kimliği deseni: {@code <onek>-adim-<n>} ya da {@code <onek>-adim-<n>-<ek>} ({@code ek} küçük harf/rakam,
     * tireyle birden çok parça olabilir). Grup 1 = adım numarası (1-99, baştaki sıfır yok).
     */
    public static Pattern adimDeseni(String onek) {
        return Pattern.compile("^" + Pattern.quote(onek) + "-adim-([1-9][0-9]?)(?:-[a-z0-9]+)*$");
    }

    /** @return sahne çitinin gövdesi biçime uyuyorsa çözülmüş sahne; uymuyorsa boş */
    public static Optional<Sahne> sahne(String govde) {
        String[] bolumler = bolumle(govde);
        if (bolumler == null || bolumler.length != 3) {
            return Optional.empty();
        }
        Map<String, String> baslik = basliklar(bolumler[0], Set.of("baslik", "onek"));
        if (baslik == null || !baslik.containsKey("baslik") || !baslik.containsKey("onek")) {
            return Optional.empty();
        }
        String ad = baslik.get("baslik");
        String onek = baslik.get("onek");
        if (ad.isEmpty() || ad.length() > BASLIK_SINIRI || !ONEK.matcher(onek).matches()) {
            return Optional.empty();
        }
        // XML yorumları silinir (SvgSuzgeci.yorumsuz ile aynı kural): yorumdaki kimlik adım sayılmasın, yayımlanmasın
        String svg = YORUM.matcher(bolumler[1]).replaceAll("").strip();
        if (!svg.startsWith("<svg") || !svg.endsWith("</svg>")) {
            return Optional.empty();
        }
        List<String> adimlar = new ArrayList<>();
        for (String satir : bolumler[2].split("\n")) {
            if (satir.isBlank()) {
                continue;
            }
            Matcher m = ADIM_SATIRI.matcher(satir.strip());
            if (!m.matches() || Integer.parseInt(m.group(1)) != adimlar.size() + 1) {
                return Optional.empty(); // sıra 1, 2, 3… kesintisiz; liste dışı satır yok
            }
            adimlar.add(m.group(2).strip());
        }
        if (adimlar.size() < EN_AZ_ADIM || adimlar.size() > EN_COK_ADIM) {
            return Optional.empty();
        }
        // Her adımın SVG'de en az bir öğesi olmalı ve en büyük adım numarası adım sayısına eşit olmalı
        if (!svgAdimlari(svg, onek).equals(aralik(adimlar.size()))) {
            return Optional.empty();
        }
        return Optional.of(new Sahne(ad, onek, svg, adimlar));
    }

    /** SVG'deki {@link #adimDeseni} kimliklerinden çıkan adım numaraları (sıralı küme). */
    public static TreeSet<Integer> svgAdimlari(String svg, String onek) {
        Pattern desen = adimDeseni(onek);
        TreeSet<Integer> adimlar = new TreeSet<>();
        for (String kimlik : svgKimlikleri(svg)) {
            Matcher a = desen.matcher(kimlik);
            if (a.matches()) {
                adimlar.add(Integer.parseInt(a.group(1)));
            }
        }
        return adimlar;
    }

    /** SVG'deki bütün {@code id} değerleri (belge sırasıyla). */
    public static List<String> svgKimlikleri(String svg) {
        List<String> kimlikler = new ArrayList<>();
        Matcher m = ID.matcher(svg);
        while (m.find()) {
            kimlikler.add(m.group(1));
        }
        return kimlikler;
    }

    /** @return sıcaklık çitinin gövdesi biçime uyuyorsa çözülmüş oyun alanı; uymuyorsa boş */
    public static Optional<Sicaklik> sicaklik(String govde) {
        String[] bolumler = bolumle(govde);
        if (bolumler == null || bolumler.length != 2) {
            return Optional.empty();
        }
        Map<String, String> baslik = basliklar(bolumler[0], Set.of("baslik", "istem"));
        if (baslik == null || !baslik.containsKey("baslik") || !baslik.containsKey("istem")) {
            return Optional.empty();
        }
        String ad = baslik.get("baslik");
        String istem = baslik.get("istem");
        if (ad.isEmpty() || ad.length() > BASLIK_SINIRI || istem.isEmpty() || istem.length() > ISTEM_SINIRI) {
            return Optional.empty();
        }
        List<Aday> adaylar = new ArrayList<>();
        Set<String> gorulen = new HashSet<>();
        for (String satir : bolumler[1].split("\n")) {
            if (satir.isBlank()) {
                continue;
            }
            Matcher m = ADAY_SATIRI.matcher(satir.strip());
            if (!m.matches()) {
                return Optional.empty();
            }
            String parca = m.group(1).strip();
            if (parca.isEmpty() || parca.length() > ADAY_SINIRI || !gorulen.add(parca)) {
                return Optional.empty();
            }
            adaylar.add(new Aday(parca, Double.parseDouble(m.group(2))));
        }
        if (adaylar.size() < EN_AZ_ADAY || adaylar.size() > EN_COK_ADAY) {
            return Optional.empty();
        }
        return Optional.of(new Sicaklik(ad, istem, adaylar));
    }

    /**
     * Sayısal olarak kararlı softmax: en büyük logit T'ye bölmeden ÖNCE çıkarılır, böylece üsler {@code (l - max) / t <= 0}
     * olur; çok küçük {@code t}'de bile taşma (sonsuz - sonsuz = NaN) olmaz. {@code t > 0}.
     */
    public static double[] softmax(double[] logitler, double t) {
        if (!(t > 0)) {
            throw new IllegalArgumentException("sıcaklık pozitif olmalı: " + t);
        }
        double enBuyuk = Double.NEGATIVE_INFINITY;
        for (double l : logitler) {
            enBuyuk = Math.max(enBuyuk, l);
        }
        double[] sonuc = new double[logitler.length];
        double toplam = 0;
        for (int i = 0; i < logitler.length; i++) {
            sonuc[i] = Math.exp((logitler[i] - enBuyuk) / t);
            toplam += sonuc[i];
        }
        for (int i = 0; i < sonuc.length; i++) {
            sonuc[i] /= toplam;
        }
        return sonuc;
    }

    /** Olasılığı Türkçe yüzde olarak yazar: 0.4523 → {@code %45,2}. */
    public static String yuzde(double olasilik) {
        return "%" + String.format(TR, "%.1f", olasilik * 100);
    }

    /** Ondalık sayıyı Türkçe yazar (gereksiz sıfırsız): 3.1 → {@code 3,1}, 2.0 → {@code 2}, -0.5 → {@code -0,5}. */
    public static String sayi(double d) {
        String s = String.format(Locale.ROOT, "%.2f", d);
        s = s.replaceAll("0+$", "").replaceAll("\\.$", "");
        return s.replace('.', ',');
    }

    /**
     * Markdown içindeki sahne ve sıcaklık çitlerini DÜZ METNE çevirir (AI bağlamı, MCP ham metni, llms-full.txt): SVG
     * işaretlemesi atılır; sahnenin başlığı ve numaralı adımları, oyun alanının istemi ve sıcaklık 1 olasılıkları
     * kalır. Biçime uymayan çit olduğu gibi bırakılır.
     */
    public static String metinHali(String md) {
        if (md == null || !md.contains("```s")) {
            return md;
        }
        String s = cevir(md, SAHNE_MD_CITI, g -> sahne(g).map(SahneBicimi::sahneMetni));
        return cevir(s, SICAKLIK_MD_CITI, g -> sicaklik(g).map(SahneBicimi::sicaklikMetni));
    }

    static String sahneMetni(Sahne s) {
        StringBuilder sb = new StringBuilder("Adım adım: ").append(s.baslik()).append("\n\n");
        for (int i = 0; i < s.adimlar().size(); i++) {
            sb.append(i + 1).append(". ").append(s.adimlar().get(i)).append('\n');
        }
        return sb.toString();
    }

    static String sicaklikMetni(Sicaklik s) {
        double[] p = s.olasiliklar(1.0);
        StringBuilder sb = new StringBuilder("Sıcaklık oyun alanı: ").append(s.baslik()).append("\n\n")
                .append("İstem: \"").append(s.istem()).append(" …\". Sıcaklık 1 iken sonraki token olasılıkları: ");
        for (int i = 0; i < p.length; i++) {
            sb.append(i == 0 ? "" : "; ").append(s.adaylar().get(i).metin()).append(' ').append(yuzde(p[i]));
        }
        return sb.append(".\n").toString();
    }

    private static String cevir(String md, Pattern cit, Function<String, Optional<String>> donusum) {
        Matcher m = cit.matcher(md);
        StringBuilder sb = new StringBuilder();
        while (m.find()) {
            String yerine = donusum.apply(m.group(1)).orElse(m.group());
            m.appendReplacement(sb, Matcher.quoteReplacement(yerine));
        }
        m.appendTail(sb);
        return sb.toString();
    }

    /** Gövdeyi satır başındaki {@code ---} ayraçlarından böler; CRLF tek biçime iner. */
    private static String[] bolumle(String govde) {
        if (govde == null) {
            return null;
        }
        return AYRAC.split(govde.replace("\r\n", "\n"), -1);
    }

    /** {@code anahtar: değer} satırları; bilinmeyen/yinelenen anahtar ya da başka biçimde satır varsa {@code null}. */
    private static Map<String, String> basliklar(String bolum, Set<String> izinli) {
        Map<String, String> sonuc = new LinkedHashMap<>();
        for (String satir : bolum.split("\n")) {
            if (satir.isBlank()) {
                continue;
            }
            Matcher m = BASLIK_SATIRI.matcher(satir.strip());
            if (!m.matches() || !izinli.contains(m.group(1)) || sonuc.put(m.group(1), m.group(2).strip()) != null) {
                return null;
            }
        }
        return sonuc;
    }

    private static TreeSet<Integer> aralik(int n) {
        TreeSet<Integer> s = new TreeSet<>();
        for (int i = 1; i <= n; i++) {
            s.add(i);
        }
        return s;
    }
}
