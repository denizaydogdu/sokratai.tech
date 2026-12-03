package tr.velzon.aiogretmen.types;

import java.util.List;

/**
 * Eğitim kaynağı (content/kaynaklar/*.md): kullanıcının verdiği makalelerin
 * Türkçe çalışma metinleri. Etiketler hangi haftalarla ilgili olduğunu söyler.
 *
 * @param kutuphane Mimarın Kütüphanesi grup kodu (Faz 16, frontmatter {@code kutuphane:}); metin kütüphanede değilse
 *                  boş dize (asla {@code null}). Grup kodunun katalogda ({@code content/kutuphane.md}) olduğu
 *                  açılışta denetlenir ({@code service/KutuphaneService}).
 */
public record Kaynak(String slug, String baslik, String yazar, String tarih,
                     String url, List<Integer> etiketler, String kutuphane, String govde) {

    public Kaynak {
        kutuphane = kutuphane == null ? "" : kutuphane.strip();
    }

    /** Kütüphane alanı olmayan metin (Faz 16 öncesi çağıranlar ve testler için). */
    public Kaynak(String slug, String baslik, String yazar, String tarih,
                  String url, List<Integer> etiketler, String govde) {
        this(slug, baslik, yazar, tarih, url, etiketler, "", govde);
    }

    /** Liste görünümü için gövdesiz kopya. */
    public Kaynak meta() {
        return new Kaynak(slug, baslik, yazar, tarih, url, etiketler, kutuphane, null);
    }
}
