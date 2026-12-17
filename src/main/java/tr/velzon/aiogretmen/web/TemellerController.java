package tr.velzon.aiogretmen.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tr.velzon.aiogretmen.service.TemellerService;
import tr.velzon.aiogretmen.types.TemelAlanOzeti;
import tr.velzon.aiogretmen.types.TemelKonuGorunumu;

import java.util.List;

/**
 * Yazılım Temelleri, uygulama içi (Faz 25.6, ADR-0026 eki): {@code GET /api/temeller} alanlar ve konular (gövdesiz),
 * {@code GET /api/temeller/{alan}/{konu}} konu anlatımı ve sorular. Salt okunur, kişiye özel durum taşımaz; tüm
 * profillerde açık ({@code /api/kutuphane} gibi). Bilinmeyen ya da biçimsiz slug 404.
 */
@RestController
@RequestMapping("/api/temeller")
public class TemellerController {

    private final TemellerService temellerService;

    public TemellerController(TemellerService temellerService) {
        this.temellerService = temellerService;
    }

    @GetMapping
    public List<TemelAlanOzeti> alanlar() {
        return temellerService.alanlar();
    }

    @GetMapping("/{alanSlug}/{konuSlug}")
    public TemelKonuGorunumu konu(@PathVariable String alanSlug, @PathVariable String konuSlug) {
        return temellerService.konu(alanSlug, konuSlug);
    }
}
