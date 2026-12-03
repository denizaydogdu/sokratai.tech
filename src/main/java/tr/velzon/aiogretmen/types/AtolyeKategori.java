package tr.velzon.aiogretmen.types;

import java.util.List;

/**
 * Bir prompt tekniği kategorisi (ör. "Temel Yapı") ve içindeki alıştırmalar.
 * Dosya adındaki NN öneki sıraları belirler (01, 07…). frontmatter'dan: slug, baslik, aciklama.
 *
 * @param giris ilk alıştırmadan önceki ham markdown ("Bu bölümde ne öğreneceksin?" + sözlük; Faz 19); yoksa boş string
 */
public record AtolyeKategori(String slug, String baslik, String aciklama, String giris,
                             List<AtolyeAlistirma> alistirmalar) {
}
