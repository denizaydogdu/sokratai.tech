package tr.velzon.aiogretmen.types;

import java.util.List;

/**
 * {@code content/kutuphane.md} (Faz 16): sayfa başlığı ve açıklaması (frontmatter) + grup sırası (dosya sırası).
 * Dosya yoksa {@link #bos()}.
 */
public record KutuphaneKatalogu(String baslik, String aciklama, List<KutuphaneGrubu> gruplar) {

    public KutuphaneKatalogu {
        gruplar = List.copyOf(gruplar);
    }

    public static KutuphaneKatalogu bos() {
        return new KutuphaneKatalogu("", "", List.of());
    }
}
