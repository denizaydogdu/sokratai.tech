package tr.velzon.aiogretmen.types;

import java.util.List;

/**
 * Yazılım Temelleri (Faz 25.6, ADR-0026): uygulamanın sol menüsü ve alan görünümü için bir alan, konuları gövdesiz.
 * {@code GET /api/temeller} bunların listesidir.
 */
public record TemelAlanOzeti(String slug, String baslik, String aciklama, List<TemelKonuOzeti> konular) {

    public TemelAlanOzeti {
        konular = List.copyOf(konular);
    }
}
