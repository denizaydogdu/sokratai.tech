package tr.velzon.aiogretmen.types;

import java.util.List;

/**
 * Mimarın Kütüphanesi'nin bir bölümü (Faz 16): katalogdaki grup + o gruba ait metinler (gövdesiz, başlığa göre
 * Türkçe sıralı).
 */
public record KutuphaneBolumu(String kod, String ad, String aciklama, List<Kaynak> kaynaklar) {

    public KutuphaneBolumu {
        kaynaklar = List.copyOf(kaynaklar);
    }
}
