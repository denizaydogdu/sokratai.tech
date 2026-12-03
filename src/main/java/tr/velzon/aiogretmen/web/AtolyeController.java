package tr.velzon.aiogretmen.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tr.velzon.aiogretmen.service.AtolyeKatalogService;
import tr.velzon.aiogretmen.types.AtolyeKategoriGorunumu;

import java.util.List;

/**
 * Prompt Atölyesi uçları (Faz A):
 *  - GET  /api/atolye            → kategori ağacı (anahtarsız da çalışır, statik akış). Faz 19: metinler sunucuda
 *                                   güvenli HTML'e çizilmiş ({@code girisHtml}, {@code gorevHtml} …).
 *  - POST /api/atolye/degerlendir → {@link AtolyeAiController} (yalnız !site; sitede 404, Faz 10).
 * Boş girdi → 400; alıştırma yok → 404; anahtar yoksa → 503 (HataYonetimi sözleşmesi).
 */
@RestController
@RequestMapping("/api/atolye")
public class AtolyeController {

    private final AtolyeKatalogService atolyeKatalogService;

    public AtolyeController(AtolyeKatalogService atolyeKatalogService) {
        this.atolyeKatalogService = atolyeKatalogService;
    }

    @GetMapping
    public List<AtolyeKategoriGorunumu> kategoriler() {
        return atolyeKatalogService.gorunum();
    }
}
