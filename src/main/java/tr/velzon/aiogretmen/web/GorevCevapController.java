package tr.velzon.aiogretmen.web;

import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tr.velzon.aiogretmen.config.KullaniciBaglami;
import tr.velzon.aiogretmen.service.GorevCevapService;
import tr.velzon.aiogretmen.service.GorevDegerlendirmeService;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Sitede "Yaz" görevi (Faz 19, ADR-0022). Yalnız {@code site} profilinde; yerel mod eski akışla
 * ({@code /api/degerlendir}, sunucu anahtarı) değişmeden çalışır.
 * <ul>
 *   <li>{@code GET /api/gorev/cevap/{hafta}/{gun}/{gorevIndex}} → {@code {"kayitli": false}} ya da
 *       {@code {"kayitli": true, "icerik", "tarih", "degerlendirme"?}}</li>
 *   <li>{@code POST /api/gorev/cevap} {@code {hafta, gun, gorevIndex, icerik}} → cevap kaydedilir, görev tamamlanır:
 *       {@code {"kaydedildi": true, "tamamlandi": true}}. AI yok, anahtar gerekmez.</li>
 *   <li>{@code POST /api/gorev/cevap/degerlendir} (aynı gövde) → yalnız ziyaretçinin {@code X-OpenRouter-Anahtar}
 *       başlığıyla; yoksa 400 {@code ANAHTAR_GEREKLI}. {@code {"degerlendirme": {...}, "tamamlandi": true}}</li>
 * </ul>
 * Kimlik YALNIZ {@link KullaniciBaglami}'ndan (sitede ziyaretçi çerezi {@code __Host-aio_ziyaretci}); gövdedeki başka alanlar yok
 * sayılır. Girdi üst sınırı {@link GirdiSiniri} (400), hız sınırı {@link HizSiniriInterceptor} (429), CSRF site
 * güvenlik zincirinde (403).
 */
@RestController
@Profile("site")
@RequestMapping("/api/gorev/cevap")
public class GorevCevapController {

    private final GorevCevapService gorevCevapService;
    private final GorevDegerlendirmeService gorevDegerlendirmeService;
    private final KullaniciBaglami kullaniciBaglami;

    public GorevCevapController(GorevCevapService gorevCevapService,
                                GorevDegerlendirmeService gorevDegerlendirmeService,
                                KullaniciBaglami kullaniciBaglami) {
        this.gorevCevapService = gorevCevapService;
        this.gorevDegerlendirmeService = gorevDegerlendirmeService;
        this.kullaniciBaglami = kullaniciBaglami;
    }

    /** Alanlar kutulu: eksik konum alanı sessizce 0'a düşmesin, 400 dönsün. */
    public record CevapIstek(Integer hafta, Integer gun, Integer gorevIndex, String icerik) {

        void konumGerekli() {
            if (hafta == null || gun == null || gorevIndex == null) {
                throw new IllegalArgumentException("hafta, gun ve gorevIndex alanları zorunludur");
            }
        }
    }

    @GetMapping("/{hafta}/{gun}/{gorevIndex}")
    public Map<String, Object> oku(@PathVariable int hafta, @PathVariable int gun, @PathVariable int gorevIndex) {
        Map<String, Object> yanit = new LinkedHashMap<>();
        gorevCevapService.oku(kullaniciBaglami.aktifKullanici(), hafta, gun, gorevIndex).ifPresentOrElse(c -> {
            yanit.put("kayitli", true);
            yanit.put("icerik", c.icerik());
            yanit.put("tarih", c.tarih());
            if (c.degerlendirme() != null) {
                yanit.put("degerlendirme", c.degerlendirme());
            }
        }, () -> yanit.put("kayitli", false));
        return yanit;
    }

    @PostMapping
    public Map<String, Object> kaydet(@RequestBody CevapIstek istek) {
        istek.konumGerekli();
        String icerik = GirdiSiniri.sinirla("Cevap", istek.icerik());
        boolean tamamlandi = gorevCevapService.kaydetVeTamamla(kullaniciBaglami.aktifKullanici(),
                istek.hafta(), istek.gun(), istek.gorevIndex(), icerik);
        return Map.of("kaydedildi", true, "tamamlandi", tamamlandi);
    }

    @PostMapping("/degerlendir")
    public Map<String, Object> degerlendir(@RequestBody CevapIstek istek) {
        istek.konumGerekli();
        String icerik = GirdiSiniri.sinirla("Cevap", istek.icerik(), GirdiSiniri.BOLEREK_GONDER);
        var sonuc = gorevDegerlendirmeService.degerlendir(istek.hafta(), istek.gun(), istek.gorevIndex(), icerik);
        return Map.of("degerlendirme", sonuc.degerlendirme(), "tamamlandi", sonuc.tamamlandi());
    }
}
