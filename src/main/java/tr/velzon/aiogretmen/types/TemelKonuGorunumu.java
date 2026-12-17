package tr.velzon.aiogretmen.types;

import java.util.List;

/**
 * Yazılım Temelleri konusu, uygulamada okunacak hâliyle ({@code GET /api/temeller/<alan>/<konu>}): konu anlatımı ve
 * sorular sunucuda güvenli HTML'e çizilir (JS'siz sayfadakiyle aynı çizici).
 */
public record TemelKonuGorunumu(String alanSlug, String slug, String baslik, String kademe, String dersHtml,
                                List<TemelSoruGorunumu> sorular) {

    public TemelKonuGorunumu {
        sorular = List.copyOf(sorular);
    }
}
