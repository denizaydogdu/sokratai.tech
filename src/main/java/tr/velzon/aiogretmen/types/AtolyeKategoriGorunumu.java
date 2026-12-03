package tr.velzon.aiogretmen.types;

import java.util.List;

/**
 * Ön yüze giden atölye kategorisi (Faz 19): metinler sunucuda güvenli HTML'e çizilmiş hâlde
 * ({@code service/MarkdownCizici}: ham HTML kaçışlı, tehlikeli bağlantı şemaları atılır). Ham markdown'lı
 * {@link AtolyeKategori} MCP gibi token-SIZ okuyucular için aynen kalır.
 *
 * @param girisHtml ilk alıştırmadan önceki giriş bloğu (sözlük dahil); giriş yoksa boş string
 */
public record AtolyeKategoriGorunumu(String slug, String baslik, String aciklama, String girisHtml,
                                     List<AtolyeAlistirmaGorunumu> alistirmalar) {
}
