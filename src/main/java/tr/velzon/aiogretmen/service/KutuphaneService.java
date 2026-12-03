package tr.velzon.aiogretmen.service;

import org.springframework.stereotype.Service;
import tr.velzon.aiogretmen.repo.KaynakRepo;
import tr.velzon.aiogretmen.repo.KutuphaneRepo;
import tr.velzon.aiogretmen.types.Kaynak;
import tr.velzon.aiogretmen.types.Kutuphane;
import tr.velzon.aiogretmen.types.KutuphaneBolumu;
import tr.velzon.aiogretmen.types.KutuphaneGrubu;
import tr.velzon.aiogretmen.types.KutuphaneKatalogu;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Mimarın Kütüphanesi (Faz 16): mimarın bilmesi gereken ana konuların kaynak metinleri, gruplu tek dizin.
 *
 * <p>Üyelik metnin kendi frontmatter'ında ({@code kutuphane: <grup-kodu>}); gruplar ve sıraları
 * {@code content/kutuphane.md} kataloğunda ({@link KutuphaneRepo}). Kütüphane açılışta bir kez kurulur:
 * <ul>
 *   <li>Fail-fast: katalogda olmayan grup kodu kullanan metin açılışı dosya adıyla durdurur (yazım hatası canlıya
 *       çıkmaz; katalog hiç yokken alanı kullanan metin de).</li>
 *   <li>Grup sırası = katalog dosya sırası; grup içi sıra = başlık, Türkçe karşılaştırma ({@link Collator}, tr).</li>
 *   <li>Üyesiz grup bölüm olmaz; hiç üye yoksa kütüphane boştur (menü satırı ve {@code /kutuphane} sayfası yok).</li>
 *   <li>Yalnız URL'ye uygun slug'lı metinler ({@link MarkdownCizici#SLUG}): her üyenin tek kanonik adresi
 *       {@code /kaynak/<slug>}.</li>
 * </ul>
 * Üyelik etiketleri değiştirmez: metin haftasında da görünür.
 */
@Service
public class KutuphaneService {

    /** Katalog frontmatter'ında {@code baslik} yoksa kullanılan ad. */
    public static final String VARSAYILAN_BASLIK = "Mimarın Kütüphanesi";

    private final KutuphaneKatalogu katalog;
    private final Kutuphane kutuphane;

    public KutuphaneService(KaynakRepo kaynakRepo, KutuphaneRepo kutuphaneRepo) {
        this.katalog = kutuphaneRepo.katalog();
        this.kutuphane = kur(katalog, kaynakRepo.hepsi());
    }

    /** @return açılışta kurulmuş kütüphane (gövdesiz metinler); üye yoksa {@link Kutuphane#bosMu()}. */
    public Kutuphane kutuphane() {
        return kutuphane;
    }

    /** @return koddaki katalog grubu (üyesi olmasa da); kod boş ya da bilinmiyorsa boş. */
    public Optional<KutuphaneGrubu> grup(String kod) {
        if (kod == null || kod.isEmpty()) {
            return Optional.empty();
        }
        return katalog.gruplar().stream().filter(g -> g.kod().equals(kod)).findFirst();
    }

    private static Kutuphane kur(KutuphaneKatalogu katalog, List<Kaynak> kaynaklar) {
        List<String> kodlar = katalog.gruplar().stream().map(KutuphaneGrubu::kod).toList();
        for (Kaynak k : kaynaklar) {
            if (!k.kutuphane().isEmpty() && !kodlar.contains(k.kutuphane())) {
                throw new IllegalStateException("content/kaynaklar/" + k.slug() + ".md: bilinmeyen kütüphane grubu '"
                        + k.kutuphane() + "' (content/kutuphane.md'de '## " + k.kutuphane()
                        + " | <Ad>' başlığı yok)");
            }
        }
        Collator turkce = Collator.getInstance(Locale.forLanguageTag("tr-TR"));
        Comparator<Kaynak> sira = Comparator.comparing(Kaynak::baslik, turkce).thenComparing(Kaynak::slug);
        List<KutuphaneBolumu> bolumler = new ArrayList<>();
        for (KutuphaneGrubu g : katalog.gruplar()) {
            List<Kaynak> uyeler = kaynaklar.stream()
                    .filter(k -> g.kod().equals(k.kutuphane()))
                    .filter(k -> MarkdownCizici.SLUG.matcher(k.slug()).matches())
                    .sorted(sira)
                    .map(Kaynak::meta)
                    .toList();
            if (!uyeler.isEmpty()) {
                bolumler.add(new KutuphaneBolumu(g.kod(), g.ad(), g.aciklama(), uyeler));
            }
        }
        String baslik = katalog.baslik().isBlank() ? VARSAYILAN_BASLIK : katalog.baslik();
        return new Kutuphane(baslik, katalog.aciklama(), bolumler);
    }
}
