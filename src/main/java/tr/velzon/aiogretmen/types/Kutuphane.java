package tr.velzon.aiogretmen.types;

import java.util.List;

/**
 * Mimarın Kütüphanesi (Faz 16): mimarın bilmesi gereken ana konuların metinleri, katalog sırasıyla gruplanmış.
 * Yalnız en az bir üyesi olan gruplar bölüm olur; hiçbiri yoksa {@code bolumler} boştur (menü satırı ve
 * herkese açık sayfa gösterilmez).
 */
public record Kutuphane(String baslik, String aciklama, List<KutuphaneBolumu> bolumler) {

    public Kutuphane {
        bolumler = List.copyOf(bolumler);
    }

    public boolean bosMu() {
        return bolumler.isEmpty();
    }
}
