package tr.velzon.aiogretmen.repo;

import tr.velzon.aiogretmen.types.BilgiSayfasi;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * {@code content/sayfalar/*.md}: herkese açık güven sayfalarının metni (Faz 17.3; Hakkında, Gizlilik). Açılışta bir
 * kez okunur. Hangi sayfanın yayımlandığına bu depo değil servis karar verir (bilinen adlar listesi): dizine
 * düşen başka bir dosya kendiliğinden sayfa olmaz. Dizin yoksa boş (yerel kurulumda isteğe bağlı).
 */
@org.springframework.stereotype.Repository
public class SayfaRepo {

    private final Map<String, BilgiSayfasi> sayfalar;

    @org.springframework.beans.factory.annotation.Autowired
    public SayfaRepo(tr.velzon.aiogretmen.config.AppProperties props) {
        this(Path.of(props.contentDir()).resolve("sayfalar"));
    }

    public SayfaRepo(Path dizin) {
        this.sayfalar = yukle(dizin);
    }

    /** @param ad dosya adı uzantısız ({@code hakkinda}) */
    public Optional<BilgiSayfasi> bul(String ad) {
        return Optional.ofNullable(sayfalar.get(ad));
    }

    private static Map<String, BilgiSayfasi> yukle(Path dizin) {
        if (!Files.isDirectory(dizin)) {
            return Map.of();
        }
        try (Stream<Path> dosyalar = Files.list(dizin)) {
            return dosyalar.filter(f -> f.getFileName().toString().endsWith(".md"))
                    .map(SayfaRepo::oku)
                    .collect(Collectors.toUnmodifiableMap(BilgiSayfasi::ad, s -> s));
        } catch (IOException e) {
            throw new UncheckedIOException("sayfalar dizini okunamadı: " + dizin, e);
        }
    }

    /** Frontmatter biçimi {@link KaynakRepo} ile aynı ({@link Onbilgi}). */
    private static BilgiSayfasi oku(Path dosya) {
        String icerik;
        try {
            icerik = Files.readString(dosya);
        } catch (IOException e) {
            throw new UncheckedIOException("sayfa okunamadı: " + dosya, e);
        }
        Onbilgi.Ayrik ayrik = Onbilgi.ayir(icerik);
        Map<String, String> fm = ayrik.alanlar();
        String ad = dosya.getFileName().toString().replaceFirst("\\.md$", "");
        return new BilgiSayfasi(ad, fm.getOrDefault("baslik", ad), fm.getOrDefault("aciklama", ""),
                fm.getOrDefault("tarih", ""), ayrik.govde());
    }
}
