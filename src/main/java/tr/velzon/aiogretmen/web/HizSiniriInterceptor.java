package tr.velzon.aiogretmen.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.util.UrlPathHelper;
import tr.velzon.aiogretmen.config.SaglikYolu;
import tr.velzon.aiogretmen.config.SiteAyarlari;
import tr.velzon.aiogretmen.config.ZiyaretciCerezi;
import tr.velzon.aiogretmen.config.ZiyaretciKullaniciBaglami;
import tr.velzon.aiogretmen.service.HizSiniri;
import tr.velzon.aiogretmen.service.ZiyaretciService;
import tr.velzon.aiogretmen.types.HizSiniriAsildiException;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Girişsiz sitede (Faz 10, ADR-0017) kötüye kullanıma karşı IP/ziyaretçi hız sınırları; aşımda
 * {@link HizSiniriAsildiException} → 429. Sınır sayıları (ve varsayılanları) {@link SiteAyarlari.Hiz}'dan.
 * Yalnız YAZAN istekler ({@code POST/PUT/DELETE /api/**}) sayılır; {@code GET /api/saglik} ve {@code /api/saglik/canli} ({@link SaglikYolu},
 * ADR-0018) açıkça atlanır (bugün GET zaten sayılmaz — sağlık kontrolü ileride de kovaya girmesin).
 * İstemci IP'si {@code getRemoteAddr()}'dır ({@code server.forward-headers-strategy: native} nginx'in
 * X-Forwarded-For'unu çözer).
 *
 * <p>Vekil güveni doğrulaması (docs/kurulum-site.md §10.5): {@code tr.velzon.aiogretmen.vekil} logger'ı DEBUG'a
 * alınınca ({@code LOGGING_LEVEL_TR_VELZON_AIOGRETMEN_VEKIL=DEBUG}) her {@code /api/**} isteğinde çözülen istemci
 * IP'si MASKELİ yazılır (IPv4 ilk iki oktet, IPv6 ilk iki grup). Logger adı küçük harfli: Spring ortam değişkenini
 * küçük harfe çevirir, sınıf adlı logger o yolla açılamaz. Varsayılan kapalı; doğrulamadan sonra kapatılır.
 *
 * <p>{@link ZiyaretciDokunmaInterceptor}'dan ÖNCE çalışır ({@code order(-1)}): reddedilen istek ziyaretçi satırı
 * açmamalı. Yeni ziyaretçi sınırı, kaydı henüz olmayan ziyaretçinin ilk yazmalarını IP başına sayar.
 *
 * <p>İki aşama (tech-debt #15): önce isteğe uyan TÜM kovalara tüketmeden bakılır ({@link HizSiniri#bekleme});
 * biri doluysa 429 + {@code Retry-After} (kovaların en uzun kalan süresi, saniye, en az 1) ve HİÇBİR kovaya
 * yazılmaz — reddedilen geri-yükleme yazma kovasını tüketmez. Hepsi izin veriyorsa sırayla yazılır.
 *
 * <p>Testler: sayaçlar uygulama bağlamı boyunca yaşar; önbelleklenmiş Spring bağlamını paylaşan testler aynı
 * {@code HizSiniri}'ni görür (bugün her site test sınıfı ayrık H2 URL'siyle kendi bağlamını kurar, varsayılan
 * 127.0.0.1 kovası sınıf içinde kalır). Prod yüzeyini büyütecek bir {@code sifirla()} YOK; sınıra yaklaşan ya da
 * bağlam paylaşan site testleri kendine ayrık {@code remoteAddr} (ör. 10.0.x.y) ve çerez kimliği kullanmalı.
 */
@Component
@Profile("site")
public class HizSiniriInterceptor implements HandlerInterceptor, WebMvcConfigurer {

    // Sınır sayıları SiteAyarlari.Hiz'dan (app.site.hiz.*, ortamda APP_SITE_HIZ_*); pencereler sabit.
    static final Duration YAZMA_PENCERE = Duration.ofMinutes(1);
    static final Duration SOHBET_PENCERE = Duration.ofMinutes(1);
    static final Duration GERI_YUKLE_PENCERE = Duration.ofHours(1);
    static final Duration YENI_ZIYARETCI_PENCERE = Duration.ofHours(1);
    static final Duration DEGERLENDIRME_PENCERE = Duration.ofMinutes(1);
    static final Duration CEVAP_PENCERE = Duration.ofMinutes(1);
    static final Duration HATA_BILDIR_PENCERE = Duration.ofHours(1);

    /** Faz 19 (ADR-0022): yaz görevi cevap kaydı ve AI değerlendirmesi (ayrı kovalar, ziyaretçi başına). */
    static final String CEVAP_YOLU = "/api/gorev/cevap";
    static final String DEGERLENDIRME_YOLU = "/api/gorev/cevap/degerlendir";

    /**
     * Faz 25.7 (ADR-0026 eki): Yazılım Temelleri cevap yazmaları ({@code POST /api/temeller/cevap},
     * {@code DELETE /api/temeller/cevap/{soruId}}) "cevap" kovasını, AI açıklaması "degerlendir" kovasını paylaşır.
     */
    static final String TEMEL_CEVAP_YOLU = "/api/temeller/cevap";
    static final String TEMEL_ACIKLA_YOLU = "/api/temeller/acikla";

    /** ADR-0023: hata bildirimi IP başına sayılır (ziyaretçi kimliği istenmez); yeni ziyaretçi kovasına girmez. */
    static final String HATA_BILDIR_YOLU = "/api/hata-bildir";

    private static final Set<String> YAZMA_YONTEMLERI = Set.of("POST", "PUT", "DELETE");

    /** Vekil güveni doğrulaması için (yalnız DEBUG; küçük harfli ad — ortam değişkeniyle açılabilsin). */
    private static final Logger VEKIL_LOG = LoggerFactory.getLogger("tr.velzon.aiogretmen.vekil");

    private final HizSiniri hizSiniri;
    private final ZiyaretciService ziyaretciService;
    private final SiteAyarlari.Hiz sinirlar;

    public HizSiniriInterceptor(HizSiniri hizSiniri, ZiyaretciService ziyaretciService, SiteAyarlari ayarlar) {
        this.hizSiniri = hizSiniri;
        this.ziyaretciService = ziyaretciService;
        this.sinirlar = ayarlar.hiz();
    }

    @Override
    public void addInterceptors(InterceptorRegistry kayit) {
        kayit.addInterceptor(this).addPathPatterns("/api/**").order(-1);
    }

    @Override
    public boolean preHandle(HttpServletRequest istek, HttpServletResponse yanit, Object isleyici) {
        if (SaglikYolu.mi(istek)) {
            return true;
        }
        String ip = istek.getRemoteAddr();
        if (VEKIL_LOG.isDebugEnabled()) {
            VEKIL_LOG.debug("istemci IP (maskeli): {}", maskeliIp(ip));
        }
        if (!YAZMA_YONTEMLERI.contains(istek.getMethod())) {
            return true;
        }
        // yönlendirmenin kullandığı ÇÖZÜLMÜŞ yol: "/api/%73ohbet" de /api/sohbet'e gider, sınırı atlayamasın
        String yol = UrlPathHelper.defaultInstance.getLookupPathForRequest(istek);
        boolean post = "POST".equals(istek.getMethod());
        String kimlik = istek.getAttribute(ZiyaretciCerezi.ISTEK_OZNITELIGI) instanceof String k
                && ZiyaretciCerezi.gecerliMi(k) ? k : null;

        List<Kova> kovalar = new ArrayList<>(4);
        kovalar.add(new Kova("yaz|" + ip, sinirlar.yazmaDakika(), YAZMA_PENCERE));
        // Geri yükleme eski kimlik için kayıt açmaz (dokunma interceptor'ı da /api/ziyaretci/**'yi atlar).
        // hata bildirimi ziyaretçi satırı açmaz (ZiyaretciDokunmaInterceptor dışı) → "yeni ziyaretçi" sayılmaz
        if (kimlik != null && !yol.startsWith("/api/ziyaretci/") && !HATA_BILDIR_YOLU.equals(yol)
                && !ziyaretciService.varMi(ZiyaretciKullaniciBaglami.ONEK + kimlik)) {
            kovalar.add(new Kova("yeni|" + ip, sinirlar.yeniZiyaretciSaat(), YENI_ZIYARETCI_PENCERE));
        }
        if (post && "/api/sohbet".equals(yol) && kimlik != null) {
            kovalar.add(new Kova("sohbet|" + ZiyaretciKullaniciBaglami.ONEK + kimlik, sinirlar.sohbetDakika(), SOHBET_PENCERE));
        }
        boolean cevapYazmasi = (post && CEVAP_YOLU.equals(yol))
                || (post && TEMEL_CEVAP_YOLU.equals(yol))
                || ("DELETE".equals(istek.getMethod()) && yol.startsWith(TEMEL_CEVAP_YOLU + "/"));
        if (cevapYazmasi && kimlik != null) {
            kovalar.add(new Kova("cevap|" + ZiyaretciKullaniciBaglami.ONEK + kimlik, sinirlar.cevapDakika(), CEVAP_PENCERE));
        }
        if (post && (DEGERLENDIRME_YOLU.equals(yol) || TEMEL_ACIKLA_YOLU.equals(yol)) && kimlik != null) {
            kovalar.add(new Kova("degerlendir|" + ZiyaretciKullaniciBaglami.ONEK + kimlik,
                    sinirlar.degerlendirmeDakika(), DEGERLENDIRME_PENCERE));
        }
        if (post && HATA_BILDIR_YOLU.equals(yol)) {
            kovalar.add(new Kova("hata|" + ip, sinirlar.hataBildirSaat(), HATA_BILDIR_PENCERE));
        }
        if (post && "/api/ziyaretci/geri-yukle".equals(yol)) {
            kovalar.add(new Kova("geri|" + ip, sinirlar.geriYukleSaat(), GERI_YUKLE_PENCERE));
        }

        // 1) tüketmeden bak: biri doluysa hiçbirine yazma (reddedilen taze kimlik de bellekte iz bırakmaz)
        Duration enUzun = Duration.ZERO;
        for (Kova k : kovalar) {
            Duration bekle = hizSiniri.bekleme(k.anahtar(), k.enCok(), k.pencere());
            if (bekle.compareTo(enUzun) > 0) {
                enUzun = bekle;
            }
        }
        if (!enUzun.isZero()) {
            throw new HizSiniriAsildiException(saniye(enUzun));
        }
        // 2) yaz: izinVer kova başına atomik; eşzamanlı yarışı kaybeden istek burada (nadiren) reddedilir
        for (Kova k : kovalar) {
            if (!hizSiniri.izinVer(k.anahtar(), k.enCok(), k.pencere())) {
                throw new HizSiniriAsildiException(saniye(hizSiniri.bekleme(k.anahtar(), k.enCok(), k.pencere())));
            }
        }
        return true;
    }

    /**
     * Günlük için maskeli IP: IPv4 → ilk iki oktet ({@code a.b.x.x}), IPv6 → ilk iki grup ({@code a:b:…}); başka her
     * şey {@code ?}. Vekil güveni doğrulamasına yeter (kendi ağın mı, Traefik'in iç ağı mı), tam adres günlüğe girmez.
     */
    static String maskeliIp(String ip) {
        if (ip == null) {
            return "?";
        }
        String[] oktetler = ip.split("\\.", -1);
        if (oktetler.length == 4 && ip.matches("[0-9.]+")) {
            return oktetler[0] + "." + oktetler[1] + ".x.x";
        }
        if (ip.indexOf(':') >= 0 && ip.matches("[0-9A-Fa-f:]+")) {
            String[] gruplar = ip.split(":", -1);
            return gruplar[0] + ":" + gruplar[1] + ":…";
        }
        return "?";
    }

    /** Yukarı yuvarlanmış saniye; {@link HizSiniriAsildiException} en az 1'e çeker. */
    private static long saniye(Duration sure) {
        return (sure.toMillis() + 999) / 1000;
    }

    private record Kova(String anahtar, int enCok, Duration pencere) {
    }
}
