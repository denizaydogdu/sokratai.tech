package tr.velzon.aiogretmen.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Girişsiz {@code site} profilinde ziyaretçi kimliği (Faz 10, ADR-0017): ziyaretçi çerezi.
 *
 * <p><strong>Çerez adı ayara bağlı</strong> ({@link #ad(boolean)}; ADR-0018 eki 2026-12-03, borç #19):
 * {@code guvenliCerez=true} (canlı) → {@value #AD_GUVENLI}: tarayıcı {@code __Host-} önekli çerezi yalnız
 * {@code Secure}, {@code Path=/} ve {@code Domain}'siz kabul eder; kardeş alt alan adı bu adla çerez YERLEŞTİREMEZ
 * (kimlik sabitleme kapanır). {@code guvenliCerez=false} (yalnız yerel http denemesi) → eski ad {@value #AD_YEREL}
 * ({@code __Host-} çerezi http'de yazılamaz).
 *
 * <p>Her istekte çerezi okur; yoksa, biçimi geçersizse ({@code ^[A-Za-z0-9_-]{22}$} dışı) ya da aynı adla farklı
 * değerli birden çok çerez geldiyse yeni rastgele kimlik üretir. Kimliği (öneksiz) {@value #ISTEK_OZNITELIGI} istek
 * özniteliğine koyar → {@link ZiyaretciKullaniciBaglami} okur. Çerez her yanıtta yeniden yazılır (kaydırmalı 1 yıl
 * ömür).
 *
 * <p><strong>Geçiş (yalnız {@code guvenliCerez=true}, {@link #GOC_BITISI} öncesi):</strong> geçerli
 * {@value #AD_GUVENLI} yoksa ama TEK değerli geçerli eski {@value #AD_YEREL} varsa o kimlik benimsenir (ilerleme
 * ona bağlı), yeni çerez yazılır ve eski çerez {@code Max-Age=0} ile silinir. Geçerli {@code __Host-} çerezi varsa
 * o kazanır; kalan eski çerez yine silinir. Bitişten sonra eski çerez yok sayılır: 180 gün gelmeyen ziyaretçi
 * zaten silinir ({@code ZiyaretciTemizlikService}), geçiş kodu ve hatırlatıcı testi
 * ({@code ZiyaretciCereziGecisTest#gecisSuresiDolmadi}) o tarihte kaldırılır.
 *
 * <p><strong>Biçim doğrulaması şart:</strong> çerezle gelen keyfi metin {@code kullanici_id}'ye ya da dosya yoluna
 * ({@code data/hafiza/<id>}) giremez: yalnız URL-güvenli Base64 alfabesi, sabit uzunluk.
 *
 * <p>Çerez: {@code HttpOnly} (JS okuyamaz), {@code SameSite=Lax}, {@code Path=/}, {@code Domain} yok;
 * {@code Secure} kuralı CSRF çereziyle aynı: {@code guvenliCerez=true} → her zaman, değilse isteğe göre (nginx
 * {@code X-Forwarded-Proto=https}).
 *
 * <p>{@code GET /api/saglik} ve {@code /api/saglik/canli} ({@link SaglikYolu}, Faz 11 / ADR-0018) atlanır: dakikada bir gelen sağlık kontrolü
 * kimlik üretmez, çerez yazmaz. Bot yolları ({@code robots.txt}, {@code sitemap.xml}, {@code favicon.svg};
 * {@link TaramaYolu}, Faz 12 / ADR-0019) da atlanır: tarayıcı botu çerez almaz.
 */
public final class ZiyaretciCerezi extends OncePerRequestFilter {

    /** Canlı çerez adı ({@code guvenliCerez=true}): {@code __Host-} önekli. */
    public static final String AD_GUVENLI = "__Host-aio_ziyaretci";

    /** Yerel http denemesi çerez adı ({@code guvenliCerez=false}); canlıda yalnız geçiş için okunan eski ad. */
    public static final String AD_YEREL = "aio_ziyaretci";

    /**
     * Eski {@value #AD_YEREL} çerezinin canlıda benimsendiği son an (hariç). Sonrasında eski çerez yok sayılır;
     * geçiş kodu ve hatırlatıcı testi silinir (ADR-0018 eki 2026-12-03).
     */
    public static final Instant GOC_BITISI = Instant.parse("2027-06-15T00:00:00Z");

    /** İstekteki ziyaretçi kimliğinin (öneksiz) öznitelik adı. */
    public static final String ISTEK_OZNITELIGI = "aio.ziyaretci";

    /** Çerez ömrü (her ziyarette yenilenir). */
    static final Duration OMUR = Duration.ofDays(365);

    /** 16 bayt → URL-güvenli Base64, dolgusuz = 22 karakter. */
    private static final int BAYT = 16;
    private static final Pattern BICIM = Pattern.compile("^[A-Za-z0-9_-]{22}$");
    private static final SecureRandom RASTGELE = new SecureRandom();

    private final boolean guvenliCerez;
    private final Clock saat;

    public ZiyaretciCerezi(boolean guvenliCerez) {
        this(guvenliCerez, Clock.systemUTC());
    }

    /** Test için: geçiş bitişi denetimi bu saate göre yapılır. */
    public ZiyaretciCerezi(boolean guvenliCerez, Clock saat) {
        this.guvenliCerez = guvenliCerez;
        this.saat = saat;
    }

    /** @return bu dağıtımın çerez adı: {@code guvenliCerez=true} → {@value #AD_GUVENLI}, değilse {@value #AD_YEREL}. */
    public static String ad(boolean guvenliCerez) {
        return guvenliCerez ? AD_GUVENLI : AD_YEREL;
    }

    /** @return kimlik beklenen biçimde mi (22 karakter, yalnız {@code A-Z a-z 0-9 _ -})? */
    public static boolean gecerliMi(String kimlik) {
        return kimlik != null && BICIM.matcher(kimlik).matches();
    }

    /** @return 128 bit rastgele, tahmin edilemez yeni kimlik. */
    public static String yeniKimlik() {
        byte[] bayt = new byte[BAYT];
        RASTGELE.nextBytes(bayt);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bayt);
    }

    /** Çerezi bu kimlikle (yeniden) yazar (filtre: her yanıtta, kaydırmalı ömür). */
    public static void yaz(HttpServletRequest istek, HttpServletResponse yanit, String kimlik, boolean guvenliCerez) {
        yanit.addHeader(HttpHeaders.SET_COOKIE, cerezMetni(istek, kimlik, guvenliCerez));
    }

    /**
     * Çerezi BAŞKA bir kimlikle değiştirir (ilerleme kodu geri yükleme). Filtre bu yanıta eski kimliği zaten yazmıştı;
     * aynı adla iki {@code Set-Cookie} göndermemek için o başlık çıkarılır, diğer çerezler (ör. CSRF çerezi, eski
     * adlı çerezin silinmesi) korunur. Yanıt gövdesi yazılmadan (commit öncesi) çağrılmalı.
     */
    public static void degistir(HttpServletRequest istek, HttpServletResponse yanit, String kimlik,
                                boolean guvenliCerez) {
        String yeni = cerezMetni(istek, kimlik, guvenliCerez);
        String onek = ad(guvenliCerez) + "=";
        List<String> korunan = yanit.getHeaders(HttpHeaders.SET_COOKIE).stream()
                .filter(c -> !c.startsWith(onek))
                .toList();
        yanit.setHeader(HttpHeaders.SET_COOKIE, yeni); // aynı adlı TÜM başlıkları tek değerle değiştirir
        korunan.forEach(c -> yanit.addHeader(HttpHeaders.SET_COOKIE, c));
    }

    private static String cerezMetni(HttpServletRequest istek, String kimlik, boolean guvenliCerez) {
        if (!gecerliMi(kimlik)) {
            throw new IllegalArgumentException("ziyaretçi kimliği geçersiz biçimde");
        }
        // guvenliCerez=true → Secure KOŞULSUZ (__Host- öneki bunu şart koşar); Domain hiç verilmez.
        return ResponseCookie.from(ad(guvenliCerez), kimlik)
                .httpOnly(true)
                .secure(guvenliCerez || istek.isSecure())
                .sameSite("Lax")
                .path("/")
                .maxAge(OMUR)
                .build()
                .toString();
    }

    /** Eski adlı ({@value #AD_YEREL}) çerezi tarayıcıdan siler (yalnız canlı modda, geçişte). */
    private static String eskiCereziSilMetni() {
        return ResponseCookie.from(AD_YEREL, "")
                .httpOnly(true)
                .secure(true)
                .sameSite("Lax")
                .path("/")
                .maxAge(0)
                .build()
                .toString();
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest istek) {
        return SaglikYolu.mi(istek) || TaramaYolu.mi(istek);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest istek, HttpServletResponse yanit, FilterChain zincir)
            throws ServletException, IOException {
        String kimlik = cereztenOku(istek, ad(guvenliCerez));
        boolean eskiCerezSilinir = false;
        if (guvenliCerez && gocAcik() && cerezVarMi(istek, AD_YEREL)) {
            eskiCerezSilinir = true;
            if (!gecerliMi(kimlik)) {
                kimlik = cereztenOku(istek, AD_YEREL); // tek değerli geçerli eski kimlik benimsenir
            }
        }
        if (!gecerliMi(kimlik)) {
            kimlik = yeniKimlik();
        }
        istek.setAttribute(ISTEK_OZNITELIGI, kimlik);
        yaz(istek, yanit, kimlik, guvenliCerez);
        if (eskiCerezSilinir) {
            yanit.addHeader(HttpHeaders.SET_COOKIE, eskiCereziSilMetni());
        }
        zincir.doFilter(istek, yanit);
    }

    /** @return geçiş penceresi açık mı (şimdi {@link #GOC_BITISI}'nden önce mi)? */
    private boolean gocAcik() {
        return saat.instant().isBefore(GOC_BITISI);
    }

    private static boolean cerezVarMi(HttpServletRequest istek, String ad) {
        Cookie[] cerezler = istek.getCookies();
        if (cerezler == null) {
            return false;
        }
        for (Cookie c : cerezler) {
            if (ad.equals(c.getName())) {
                return true;
            }
        }
        return false;
    }

    /**
     * @return istekteki {@code ad} adlı çerezin değeri; yoksa ya da aynı adla FARKLI değerli birden çok çerez
     *         geldiyse {@code null} (→ yeni kimlik). Birden çok farklı değer, kardeş alt alan adından ana alan adına
     *         yerleştirilmiş bir çerez olabilir (kimlik sabitleme): hiçbirine güvenilmez. Aynı değerin tekrarı tek
     *         sayılır. {@code __Host-} öneki bu yerleştirmeyi tarayıcıda engeller; kural eski ad ve yerel mod için
     *         de geçerli (ADR-0018 §Güvenlik notu ve 2026-12-03 eki).
     */
    private static String cereztenOku(HttpServletRequest istek, String ad) {
        Cookie[] cerezler = istek.getCookies();
        if (cerezler == null) {
            return null;
        }
        String bulunan = null;
        for (Cookie c : cerezler) {
            if (ad.equals(c.getName())) {
                if (bulunan != null && !bulunan.equals(c.getValue())) {
                    return null;
                }
                bulunan = c.getValue();
            }
        }
        return bulunan;
    }
}
