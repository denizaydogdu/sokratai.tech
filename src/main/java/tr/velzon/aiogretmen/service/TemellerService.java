package tr.velzon.aiogretmen.service;

import org.springframework.stereotype.Service;
import tr.velzon.aiogretmen.types.BulunamadiException;
import tr.velzon.aiogretmen.types.MulakatAlan;
import tr.velzon.aiogretmen.types.MulakatKonu;
import tr.velzon.aiogretmen.types.MulakatSik;
import tr.velzon.aiogretmen.types.MulakatSoru;
import tr.velzon.aiogretmen.types.TemelAlanOzeti;
import tr.velzon.aiogretmen.types.TemelKonuGorunumu;
import tr.velzon.aiogretmen.types.TemelKonuOzeti;
import tr.velzon.aiogretmen.types.TemelSoruGorunumu;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

/**
 * Yazılım Temelleri dersinin uygulama içi görünümü (Faz 25.6, ADR-0026 eki): sol menüdeki alanlar ve orta panelde
 * açılan konu (anlatım + sorular).
 *
 * <p>İçerik {@link AcikDersService}'in açılışta denetlediği alanlardır (JS'siz {@code /temeller} sayfalarıyla aynı
 * küme ve aynı slug kuralı); markdown aynı çiziciyle güvenli HTML olur (ham HTML kaçışlı, URL'ler süzülü, ```svg
 * {@link SvgSuzgeci}'den geçer). Yalnız {@code content/temeller} okunur; kapalı mülakat içeriği (ADR-0011) bu
 * servise hiç bağlanmaz. Kişiye özel durum yoktur: cevap kaydı ve AI açıklaması yok, doğru şık soruyla birlikte gider.
 */
@Service
public class TemellerService {

    /**
     * Her konu dosyası {@code ## Konu anlatımı} başlığıyla açılır; uygulamada anlatım zaten konu kartının içinde durur,
     * kartın üstünde bu başlığı tekrarlamak gürültüdür (JS'siz sayfada başlık kalır).
     */
    private static final Pattern ACILIS_BASLIGI = Pattern.compile("\\A\\s*##\\s+Konu anlatımı\\s*\\R");

    private final AcikDersService icerik;
    private final List<TemelAlanOzeti> alanlar;
    /**
     * Çizilmiş konular. Anahtar yalnız VAR OLAN konulardan oluşur (önce {@link AcikDersService#temelKonusu} bulur), bu
     * yüzden boyut konu sayısıyla sınırlıdır; dışarıdan gelen rastgele slug önbelleği büyütemez.
     */
    private final Map<String, TemelKonuGorunumu> cizilenler = new ConcurrentHashMap<>();

    public TemellerService(AcikDersService icerik) {
        this.icerik = icerik;
        this.alanlar = icerik.temelAlanlari().stream().map(TemellerService::ozet).toList();
    }

    /** @return alanlar dizin sırasıyla, konular {@code sira} sırasıyla (gövdesiz) */
    public List<TemelAlanOzeti> alanlar() {
        return alanlar;
    }

    /**
     * @return konunun okunacak hâli (ilk istekte çizilir, sonra önbellekten)
     * @throws BulunamadiException alan ya da konu yoksa veya slug biçimsizse (web → 404)
     */
    public TemelKonuGorunumu konu(String alanSlug, String konuSlug) {
        MulakatKonu k = icerik.temelKonusu(alanSlug, konuSlug)
                .orElseThrow(() -> new BulunamadiException("Konu bulunamadı"));
        return cizilenler.computeIfAbsent(k.alanSlug() + "/" + k.slug(), anahtar -> ciz(k));
    }

    private TemelKonuGorunumu ciz(MulakatKonu k) {
        String taban = icerik.temelTabanDizini(k.alanSlug());
        List<TemelSoruGorunumu> sorular = k.sorular().stream().map(s -> soru(s, taban)).toList();
        return new TemelKonuGorunumu(k.alanSlug(), k.slug(), k.baslik(), k.kademe().etiket(),
                icerik.html(ACILIS_BASLIGI.matcher(k.konuAnlatimi()).replaceFirst(""), taban), sorular);
    }

    private TemelSoruGorunumu soru(MulakatSoru s, String taban) {
        List<String> siklar = s.siklar().stream().map(MulakatSik::metin).map(m -> icerik.satirIciHtml(m, taban)).toList();
        List<String> notlar = s.siklar().stream().map(MulakatSik::aiNot)
                .map(n -> n == null || n.isBlank() ? "" : icerik.satirIciHtml(n, taban)).toList();
        return new TemelSoruGorunumu(s.id(), s.zorluk().etiket(), icerik.html(s.soru(), taban), siklar, s.dogruIndex(),
                icerik.html(s.aciklama(), taban), notlar);
    }

    private static TemelAlanOzeti ozet(MulakatAlan a) {
        List<TemelKonuOzeti> konular = a.konular().stream()
                .map(k -> new TemelKonuOzeti(k.slug(), k.baslik(), k.kademe().etiket(), k.sira(), k.sorular().size()))
                .toList();
        return new TemelAlanOzeti(a.slug(), a.baslik(), a.aciklama(), konular);
    }
}
