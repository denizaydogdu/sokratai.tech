package tr.velzon.aiogretmen.repo;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import tr.velzon.aiogretmen.types.AtolyeAlistirma;
import tr.velzon.aiogretmen.types.AtolyeKategori;

import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Gerçek atölye içeriğini (content/prompt-atolyesi) parse ettiğini doğrular
 * (ContentRepoTest'in prompts/ gibi gerçek dizini kullanma deseni).
 */
class AtolyeRepoTest {

    static AtolyeRepo repo;

    @BeforeAll
    static void yukle() {
        repo = new AtolyeRepo(Path.of("content/prompt-atolyesi"));
    }

    @Test
    void kategorileriDosyaAdiSirasiylaYukler() {
        List<AtolyeKategori> kategoriler = repo.kategoriler();
        // İçerik büyüdükçe kategori sayısı artar; sabit sayıya bağlanma. Sıra (dosya adı öneki) ve
        // uçlar sabittir: 01-temel-yapi ilk, 07-anti-pattern son.
        assertThat(kategoriler).hasSizeGreaterThanOrEqualTo(2);
        assertThat(kategoriler.get(0).slug()).isEqualTo("temel-yapi");
        assertThat(kategoriler.get(0).baslik()).isEqualTo("Temel Yapı");
        assertThat(kategoriler.get(0).aciklama()).isNotBlank();
        assertThat(kategoriler.get(kategoriler.size() - 1).slug()).isEqualTo("anti-pattern");
        // her kategori en az bir alıştırma içermeli
        assertThat(kategoriler).allSatisfy(k -> assertThat(k.alistirmalar()).isNotEmpty());
    }

    @Test
    void temelYapiSekizAlistirmaIcerir() {
        AtolyeKategori temel = repo.kategoriler().get(0);
        assertThat(temel.alistirmalar()).hasSize(8);
        assertThat(temel.alistirmalar())
                .extracting(AtolyeAlistirma::id)
                .containsExactly("net-gorev", "baglam", "rol", "format", "negatif", "few-shot", "bitis-kriteri", "birlestir");
    }

    @Test
    void bolumleriKodFenceDahilTamParseEder() {
        AtolyeAlistirma netGorev = alistirma("net-gorev");
        assertThat(netGorev.teknik()).isEqualTo("Net görev verme");
        assertThat(netGorev.aiDegerlendir()).isFalse();
        assertThat(netGorev.gorev()).contains("kime", "ne uzunlukta");
        assertThat(netGorev.kotuOrnek()).contains("şunu açıkla");
        assertThat(netGorev.ipucu()).isNotBlank();
        // İdeal çözüm çok satırlı + ```java kod fence'i içerir — fence içeriği korunur
        assertThat(netGorev.idealCozum()).contains("```java", "[metodu buraya yapıştır]");
        assertThat(netGorev.neden()).isNotBlank();
    }

    /** Faz 19: ilk alıştırmadan önceki giriş bloğu ("Bu bölümde ne öğreneceksin?" + sözlük) atılmaz. */
    @Test
    void ilkAlistirmadanOncekiGirisBloguKorunur() {
        AtolyeKategori temel = repo.kategoriler().get(0);
        assertThat(temel.giris()).startsWith("### Bu bölümde ne öğreneceksin?")
                .contains("**Önce sözlük.**", "- **Model**", "Bir uyarı:")
                .doesNotContain("# net-gorev", "## Görev");
        // her kategorinin bir girişi var (içerik konvansiyonu)
        assertThat(repo.kategoriler()).allSatisfy(k -> assertThat(k.giris()).isNotBlank());
    }

    @Test
    void girisYoksaBosString(@org.junit.jupiter.api.io.TempDir Path dizin) throws Exception {
        java.nio.file.Files.writeString(dizin.resolve("01-x.md"),
                "---\nslug: x\nbaslik: X\naciklama: a\n---\n# a | A | ai:false\n## Görev\ng\n");
        AtolyeKategori k = new AtolyeRepo(dizin).kategoriler().get(0);
        assertThat(k.giris()).isEmpty();
        assertThat(k.alistirmalar()).hasSize(1);
    }

    @Test
    void birlestirAlistirmasiAiDegerlendirir() {
        AtolyeAlistirma birlestir = alistirma("birlestir");
        assertThat(birlestir.aiDegerlendir()).isTrue();
    }

    @Test
    void kotuOrnekOlmayanAlistirmadaBosString() {
        // "birlestir" alıştırmasında "## Kötü örnek" bölümü YOK → boş string
        AtolyeAlistirma birlestir = alistirma("birlestir");
        assertThat(birlestir.kotuOrnek()).isEmpty();
        // ama diğer bölümleri dolu olmalı
        assertThat(birlestir.gorev()).isNotBlank();
        assertThat(birlestir.idealCozum()).isNotBlank();
    }

    @Test
    void antiPatternKategorisindeAiDegerlendirenAlistirmaVar() {
        List<AtolyeKategori> kategoriler = repo.kategoriler();
        AtolyeKategori anti = kategoriler.get(kategoriler.size() - 1);
        assertThat(anti.slug()).isEqualTo("anti-pattern");
        assertThat(anti.alistirmalar()).isNotEmpty();
        assertThat(anti.alistirmalar()).anyMatch(AtolyeAlistirma::aiDegerlendir);
    }

    /** Codex bulgusu: kapanmayan frontmatter sessizce boş kategori olmaz, dosya adıyla hata verir. */
    @Test
    void kapanmayanFrontmatterNetHataVerir(@org.junit.jupiter.api.io.TempDir Path dizin) throws Exception {
        java.nio.file.Files.writeString(dizin.resolve("01-bozuk.md"),
                "---\nslug: bozuk\nbaslik: Bozuk\n# a | A | ai:false\n## Görev\ng\n");
        assertThatThrownBy(() -> new AtolyeRepo(dizin))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("01-bozuk.md")
                .hasMessageContaining("frontmatter");
    }

    @Test
    void olmayanDizinNetHataVerir() {
        assertThatThrownBy(() -> new AtolyeRepo(Path.of("boyle-bir-dizin-yok")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("atölye");
    }

    private AtolyeAlistirma alistirma(String id) {
        return repo.kategoriler().stream()
                .flatMap(k -> k.alistirmalar().stream())
                .filter(a -> a.id().equals(id))
                .findFirst().orElseThrow();
    }
}
