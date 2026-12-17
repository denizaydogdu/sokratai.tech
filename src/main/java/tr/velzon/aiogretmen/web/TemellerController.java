package tr.velzon.aiogretmen.web;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tr.velzon.aiogretmen.config.KullaniciBaglami;
import tr.velzon.aiogretmen.service.TemelAciklamaService;
import tr.velzon.aiogretmen.service.TemelCevapService;
import tr.velzon.aiogretmen.service.TemellerService;
import tr.velzon.aiogretmen.types.TemelAlanOzeti;
import tr.velzon.aiogretmen.types.TemelKonuGorunumu;

import java.util.List;
import java.util.Map;

/**
 * Yazılım Temelleri, uygulama içi (Faz 25.6–25.7, ADR-0026 eki). Tüm profillerde açık ({@code /api/kutuphane} gibi).
 * <ul>
 *   <li>{@code GET /api/temeller}: alanlar ve konular (gövdesiz); {@code GET /api/temeller/{alan}/{konu}}: konu
 *       anlatımı ve sorular. Bilinmeyen ya da biçimsiz slug 404.</li>
 *   <li>{@code GET /api/temeller/cevaplar} → {@code {"<soruId>": secilenIndex, ...}} (aktif kullanıcının son
 *       cevapları).</li>
 *   <li>{@code POST /api/temeller/cevap} {@code {soruId, secilenIndex}} → {@code {"dogru": bool, "dogruIndex": n}};
 *       bilinmeyen soru 404, aralık dışı şık 400. AI yok, anahtar gerekmez.</li>
 *   <li>{@code DELETE /api/temeller/cevap/{soruId}} → {@code {"silindi": true}} (eşgüçlü; bilinmeyen soru 404).</li>
 *   <li>{@code POST /api/temeller/acikla} {@code {soruId, secilenIndex}} → {@code {"aciklama": "<düz metin>"}};
 *       sitede YALNIZ ziyaretçinin {@code X-OpenRouter-Anahtar} başlığıyla, yoksa 400 {@code ANAHTAR_GEREKLI}.</li>
 * </ul>
 * Kimlik YALNIZ {@link KullaniciBaglami}'ndan (sitede ziyaretçi çerezi); gövdedeki başka alanlar yok sayılır. Sitede
 * hız sınırı {@link HizSiniriInterceptor} (cevap yazmaları "cevap", açıklama "degerlendir" kovası; 429), CSRF site
 * güvenlik zincirinde (403); yazma ziyaretçi satırını {@link ZiyaretciDokunmaInterceptor} açar.
 */
@RestController
@RequestMapping("/api/temeller")
public class TemellerController {

    private final TemellerService temellerService;
    private final TemelCevapService temelCevapService;
    private final TemelAciklamaService temelAciklamaService;
    private final KullaniciBaglami kullaniciBaglami;

    public TemellerController(TemellerService temellerService, TemelCevapService temelCevapService,
                              TemelAciklamaService temelAciklamaService, KullaniciBaglami kullaniciBaglami) {
        this.temellerService = temellerService;
        this.temelCevapService = temelCevapService;
        this.temelAciklamaService = temelAciklamaService;
        this.kullaniciBaglami = kullaniciBaglami;
    }

    /** Alanlar kutulu: eksik şık sessizce 0'a (A şıkkı) düşmesin, 400 dönsün. */
    public record CevapIstek(String soruId, Integer secilenIndex) {

        int secilen() {
            if (soruId == null || soruId.isBlank() || secilenIndex == null) {
                throw new IllegalArgumentException("soruId ve secilenIndex alanları zorunludur");
            }
            return secilenIndex;
        }
    }

    @GetMapping
    public List<TemelAlanOzeti> alanlar() {
        return temellerService.alanlar();
    }

    @GetMapping("/{alanSlug}/{konuSlug}")
    public TemelKonuGorunumu konu(@PathVariable String alanSlug, @PathVariable String konuSlug) {
        return temellerService.konu(alanSlug, konuSlug);
    }

    @GetMapping("/cevaplar")
    public Map<String, Integer> cevaplar() {
        return temelCevapService.cevaplar(kullaniciBaglami.aktifKullanici());
    }

    @PostMapping("/cevap")
    public Map<String, Object> cevapKaydet(@RequestBody CevapIstek istek) {
        int secilen = istek.secilen();
        var sonuc = temelCevapService.kaydet(kullaniciBaglami.aktifKullanici(), istek.soruId(), secilen);
        return Map.of("dogru", sonuc.dogru(), "dogruIndex", sonuc.dogruIndex());
    }

    /** Gövdeli 200 (204 değil): ön yüzün ortak {@code api()} yardımcısı her başarılı yanıtı JSON okur. */
    @DeleteMapping("/cevap/{soruId}")
    public Map<String, Object> cevapSil(@PathVariable String soruId) {
        temelCevapService.sil(kullaniciBaglami.aktifKullanici(), soruId);
        return Map.of("silindi", true);
    }

    @PostMapping("/acikla")
    public Map<String, String> acikla(@RequestBody CevapIstek istek) {
        int secilen = istek.secilen();
        return Map.of("aciklama", temelAciklamaService.acikla(istek.soruId(), secilen));
    }
}
