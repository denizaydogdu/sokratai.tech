package tr.velzon.aiogretmen.web;

import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tr.velzon.aiogretmen.service.HataBildirimService;

import java.util.Map;

/**
 * "Hata bildir" (ADR-0023): {@code POST /api/hata-bildir} {@code {bolum, sayfa, metin, web}} → 202
 * {@code {"durum": "alindi"}}. Yalnız {@code site} profilinde.
 * <ul>
 *   <li>SMTP ayarı yoksa 404 (özellik kapalı; ön yüz bağlantıyı zaten göstermez, bayrak {@link OzellikController}).</li>
 *   <li>Geçersiz girdi 400 (HataYonetimi sözleşmesi {@code {hata, detay}}); bal küpü {@code web} doluysa başarıyla
 *       aynı 202, e-posta gönderilmez.</li>
 *   <li>IP başına saatlik sınır {@link HizSiniriInterceptor}, tüm site günlük sınırı serviste (429); SMTP hatası 503.</li>
 *   <li>CSRF site güvenlik zincirinde (403). Ziyaretçi kimliği istenmez ve kullanılmaz; bu yol ziyaretçi satırı da
 *       açmaz ({@link ZiyaretciDokunmaInterceptor} dışında).</li>
 * </ul>
 */
@RestController
@Profile("site")
public class HataBildirController {

    private final HataBildirimService hataBildirimService;

    public HataBildirController(HataBildirimService hataBildirimService) {
        this.hataBildirimService = hataBildirimService;
    }

    public record HataBildirIstek(String bolum, String sayfa, String metin, String web) {
    }

    @PostMapping(HizSiniriInterceptor.HATA_BILDIR_YOLU)
    @ResponseStatus(HttpStatus.ACCEPTED)
    public Map<String, String> bildir(@RequestBody HataBildirIstek istek) {
        hataBildirimService.bildir(istek.bolum(), istek.sayfa(), istek.metin(), istek.web());
        return Map.of("durum", "alindi");
    }
}
