package tr.velzon.aiogretmen.types;

/**
 * Mimarın Kütüphanesi kataloğunda bir grup (Faz 16): {@code content/kutuphane.md} gövdesindeki
 * {@code ## <kod> | <Ad>} başlığı ve altındaki açıklama paragrafı.
 *
 * @param kod      {@code ^[a-z0-9-]+$}, katalogda benzersiz; metnin frontmatter'ındaki {@code kutuphane:} değeri
 *                 ve herkese açık sayfadaki çapa ({@code /kutuphane#kod})
 * @param ad       görünen ad
 * @param aciklama tek paragraf düz metin (boş olabilir)
 */
public record KutuphaneGrubu(String kod, String ad, String aciklama) {
}
