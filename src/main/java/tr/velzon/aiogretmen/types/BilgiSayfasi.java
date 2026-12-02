package tr.velzon.aiogretmen.types;

/**
 * Herkese açık güven sayfası (Faz 17.3): {@code content/sayfalar/<ad>.md}. Hakkında ve Gizlilik gibi, ders ya da
 * kaynak olmayan, sabit adresli tek sayfa metinleri.
 *
 * @param ad       dosya adı uzantısız ({@code hakkinda}); adres {@code /<ad>}
 * @param baslik   frontmatter {@code baslik} (sayfanın h1'i ve {@code <title>}'ı)
 * @param aciklama frontmatter {@code aciklama} (meta description; boşsa gövdeden özetlenir)
 * @param tarih    frontmatter {@code tarih} (YYYY-AA-GG; site haritası {@code lastmod})
 * @param govde    frontmatter'sız markdown
 */
public record BilgiSayfasi(String ad, String baslik, String aciklama, String tarih, String govde) {
}
