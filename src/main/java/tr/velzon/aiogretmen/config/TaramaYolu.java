package tr.velzon.aiogretmen.config;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.util.UrlPathHelper;

import java.util.Set;

/**
 * Arama motoru / tarayıcı botu yolları (Faz 12, ADR-0019) — tek kaynak. {@code robots.txt}, {@code sitemap.xml} ve
 * {@code favicon.svg} botlar tarafından sık ve çerezsiz çekilir: {@link SaglikYolu} gibi {@link ZiyaretciCerezi} ve
 * {@link SiteGuvenlikYapilandirma} CSRF çerez filtresi bu istekleri ATLAR → çerez yazılmaz, ziyaretçi kimliği
 * üretilmez. ({@code web/} katmanındaki ziyaretçi dokunma / hız sınırı interceptor'ları yalnız {@code /api/**}'ye
 * bağlı; bu yollar oraya hiç girmez.) Yalnız okuyan yöntemler ({@code GET}, {@code HEAD}).
 *
 * <p>Herkese açık, JS'siz ders sayfaları (ADR-0020) da aynı muafiyeti alır: {@value #DERSLER},
 * {@code /hafta/**}, {@code /kaynak/**}, {@value #LLMS}, {@value #LLMS_FULL}, güven sayfaları {@value #HAKKINDA} ve
 * {@value #GIZLILIK} (Faz 17.3), Mimarın Kütüphanesi dizini {@value #KUTUPHANE} (Faz 16), Java ve Backend Temelleri
 * {@value #TEMELLER} ve {@code /temeller/**} (Faz 25, ADR-0026)
 * ve sayfaların kullandığı {@value #STIL}, {@value #BETIK} — salt okunur içerik,
 * kişiye özel durum taşımaz.
 */
public final class TaramaYolu {

    public static final String ROBOTS = "/robots.txt";
    public static final String SITEMAP = "/sitemap.xml";
    public static final String FAVICON = "/favicon.svg";
    public static final String STIL = "/style.css";
    /** Açık sayfaların sayfa görüntüleme betiği (yalnız GA kimliği ayarlıysa sayfaya eklenir). */
    public static final String BETIK = "/s.js";
    public static final String DERSLER = "/dersler";
    public static final String LLMS = "/llms.txt";
    public static final String LLMS_FULL = "/llms-full.txt";
    /** Güven sayfaları (Faz 17.3); {@code service/AcikDersService.BILGI_SAYFALARI} ile aynı adlar. */
    public static final String HAKKINDA = "/hakkinda";
    public static final String GIZLILIK = "/gizlilik";
    /** Mimarın Kütüphanesi dizini (Faz 16); {@code service/AcikDersService.KUTUPHANE_YOLU} bunu kullanır. */
    public static final String KUTUPHANE = "/kutuphane";
    /** Java ve Backend Temelleri dizini (Faz 25); {@code service/AcikDersService.TEMELLER_YOLU} bunu kullanır. */
    public static final String TEMELLER = "/temeller";
    /**
     * Önek yollar: {@code /hafta/{n}}, {@code /hafta/{n}/gun/{g}}, {@code /kaynak/{slug}}, {@code /temeller/{alan}},
     * {@code /temeller/{alan}/{konu}}.
     */
    public static final String HAFTA_ONEKI = "/hafta/";
    public static final String KAYNAK_ONEKI = "/kaynak/";
    public static final String TEMELLER_ONEKI = TEMELLER + "/";

    private static final Set<String> YOLLAR = Set.of(ROBOTS, SITEMAP, FAVICON, STIL, BETIK, DERSLER, LLMS, LLMS_FULL,
            HAKKINDA, GIZLILIK, KUTUPHANE, TEMELLER);

    private TaramaYolu() {
    }

    /** @return istek {@code GET|HEAD} ve ÇÖZÜLMÜŞ yolu bot yollarından biri mi? */
    public static boolean mi(HttpServletRequest istek) {
        String yontem = istek.getMethod();
        if (!"GET".equals(yontem) && !"HEAD".equals(yontem)) {
            return false;
        }
        String yol = UrlPathHelper.defaultInstance.getLookupPathForRequest(istek);
        return YOLLAR.contains(yol) || yol.startsWith(HAFTA_ONEKI) || yol.startsWith(KAYNAK_ONEKI)
                || yol.startsWith(TEMELLER_ONEKI);
    }
}
