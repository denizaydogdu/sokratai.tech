package tr.velzon.aiogretmen.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tr.velzon.aiogretmen.service.KutuphaneService;
import tr.velzon.aiogretmen.types.Kutuphane;

/**
 * {@code GET /api/kutuphane} (Faz 16): Mimarın Kütüphanesi, katalog sırasıyla gruplar ve gövdesiz üye metinleri.
 * Uygulamadaki (SPA) kütüphane görünümü bunu çizer; metin {@code GET /api/kaynak/{slug}} ile okunur. Salt okunur,
 * kişiye özel durum taşımaz; tüm profillerde açık.
 */
@RestController
@RequestMapping("/api")
public class KutuphaneController {

    private final KutuphaneService kutuphaneService;

    public KutuphaneController(KutuphaneService kutuphaneService) {
        this.kutuphaneService = kutuphaneService;
    }

    @GetMapping("/kutuphane")
    public Kutuphane kutuphane() {
        return kutuphaneService.kutuphane();
    }
}
