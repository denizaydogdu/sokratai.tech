package tr.velzon.aiogretmen.repo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import tr.velzon.aiogretmen.config.AppProperties;
import tr.velzon.aiogretmen.types.MulakatAlan;
import tr.velzon.aiogretmen.types.MulakatKonu;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * "Java ve Backend Temelleri" dersinin içeriği (Faz 25, ADR-0026): {@code content/temeller/<NN-alan>/}. Biçim mülakat
 * biçiminin aynısıdır; ayrıştırma ve yükleme anı denetimi (4 şık, geçerli doğru şık, benzersiz soru kimliği, kod çiti
 * takibi) {@link MulakatRepo}'nun dizin kurucusuna devredilir (ikinci ayrıştırıcı yok).
 *
 * <p>Mülakat bayrağına bağlı DEĞİLDİR (her profilde kurulur); dizin yoksa açılış düşer. Yalnız {@code temeller}
 * dizinini okur: kapalı {@code content/mulakat/} (ADR-0011) bu sınıftan hiçbir zaman okunmaz; yanlışlıkla mülakat
 * dizini verilirse de reddedilir.
 */
@Repository
public class TemellerRepo {

    static final String TEMELLER_DIZINI = "temeller";
    private static final String MULAKAT_DIZINI = "mulakat";

    private final MulakatRepo ayristirici;
    /** alan slug'ı → dizin adı ({@code 03-spring-boot}); içerikteki göreli bağlantıların çözümü için. */
    private final Map<String, String> alanDizinleri;

    @Autowired
    public TemellerRepo(AppProperties props) {
        this(Path.of(props.contentDir()).resolve(TEMELLER_DIZINI));
    }

    public TemellerRepo(Path temellerDir) {
        Path ad = temellerDir.toAbsolutePath().normalize().getFileName();
        if (ad != null && MULAKAT_DIZINI.equals(ad.toString())) {
            throw new IllegalStateException("Temeller deposu mülakat dizinini okuyamaz (ADR-0026): " + temellerDir);
        }
        if (!Files.isDirectory(temellerDir)) {
            throw new IllegalStateException("Temeller içerik dizini bulunamadı: " + temellerDir.toAbsolutePath());
        }
        this.ayristirici = new MulakatRepo(temellerDir);
        this.alanDizinleri = alanDizinleri(temellerDir, ayristirici.alanlar());
    }

    /** @return alanlar dizin adı sırasıyla ({@code 01-…}, {@code 03-…}), konular {@code sira} alanına göre */
    public List<MulakatAlan> alanlar() {
        return ayristirici.alanlar();
    }

    public Optional<MulakatAlan> alan(String slug) {
        return ayristirici.alan(slug);
    }

    public Optional<MulakatKonu> konu(String alanSlug, String konuSlug) {
        return ayristirici.konu(alanSlug, konuSlug);
    }

    /** @return alanın {@code content/temeller} altındaki dizin adı (ör. {@code 03-spring-boot}); alan yoksa boş */
    public Optional<String> alanDizini(String alanSlug) {
        return Optional.ofNullable(alanDizinleri.get(alanSlug));
    }

    /**
     * {@link MulakatRepo} alanları alt dizin adına göre sıralı okur; aynı sırayla listelenen dizinler alanlarla
     * birebir eşleşir (dosya içeriği burada yeniden ayrıştırılmaz).
     */
    private static Map<String, String> alanDizinleri(Path dir, List<MulakatAlan> alanlar) {
        List<String> dizinler;
        try (Stream<Path> altlar = Files.list(dir)) {
            dizinler = altlar.filter(Files::isDirectory)
                    .map(p -> p.getFileName().toString())
                    .sorted(Comparator.naturalOrder())
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException("Temeller dizini okunamadı: " + dir, e);
        }
        if (dizinler.size() != alanlar.size()) {
            throw new IllegalStateException("Temeller dizini okunurken değişti: " + dir);
        }
        Map<String, String> m = new HashMap<>();
        for (int i = 0; i < alanlar.size(); i++) {
            m.put(alanlar.get(i).slug(), dizinler.get(i));
        }
        return Map.copyOf(m);
    }
}
