package tr.velzon.aiogretmen.repo;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tr.velzon.aiogretmen.MulakatFixture;
import tr.velzon.aiogretmen.config.AppProperties;
import tr.velzon.aiogretmen.types.MulakatAlan;
import tr.velzon.aiogretmen.types.MulakatKonu;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Faz 25 (ADR-0026): {@code content/temeller} koşulsuz okunur, ayrıştırıcı mülakatla ortaktır ve kapalı
 * {@code content/mulakat} hiçbir zaman okunmaz.
 */
class TemellerRepoTest {

    private static AppProperties ayarlar(Path icerik) {
        return new AppProperties(icerik.toString(), "prompts", null, null, null, null, null);
    }

    @Test
    void temellerDiziniOrtakAyristiriciylaYuklenir(@TempDir Path tmp) throws IOException {
        TemellerRepo repo = new TemellerRepo(MulakatFixture.yaz(tmp.resolve("temeller")));

        assertThat(repo.alanlar()).extracting(MulakatAlan::slug).containsExactly(MulakatFixture.ALAN);
        assertThat(repo.alan(MulakatFixture.ALAN).orElseThrow().konular()).extracting(MulakatKonu::slug)
                .containsExactly(MulakatFixture.KONU_BIR, MulakatFixture.KONU_IKI);
        assertThat(repo.konu(MulakatFixture.ALAN, MulakatFixture.KONU_BIR)).isPresent();
        assertThat(repo.konu(MulakatFixture.ALAN, "yok")).isEmpty();
        assertThat(repo.alanDizini(MulakatFixture.ALAN)).contains("01-fixture-alan");
        assertThat(repo.alanDizini("yok")).isEmpty();
    }

    /** İçerik kökünde bozuk bir mülakat dizini olsa da açılış etkilenmez: mülakat dizinine hiç bakılmaz. */
    @Test
    void icerikKokundenYalnizTemelleriOkurMulakatiOkumaz(@TempDir Path tmp) throws IOException {
        MulakatFixture.yaz(tmp.resolve("temeller"));
        MulakatFixture.yazBozuk(tmp.resolve("mulakat"), "bozuk: frontmatter yok");

        TemellerRepo repo = new TemellerRepo(ayarlar(tmp));

        assertThat(repo.alanlar()).extracting(MulakatAlan::slug).containsExactly(MulakatFixture.ALAN);
        assertThat(repo.alan("bozuk")).isEmpty();
    }

    @Test
    void dizinYoksaAcilisDuser(@TempDir Path tmp) {
        assertThatThrownBy(() -> new TemellerRepo(ayarlar(tmp)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Temeller içerik dizini bulunamadı");
    }

    @Test
    void mulakatDiziniVerilirseReddeder(@TempDir Path tmp) throws IOException {
        Path mulakat = MulakatFixture.yaz(tmp.resolve("mulakat"));
        assertThatThrownBy(() -> new TemellerRepo(mulakat))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("mülakat dizinini okuyamaz");
        assertThatThrownBy(() -> new TemellerRepo(mulakat.resolve("..").resolve("mulakat")))
                .isInstanceOf(IllegalStateException.class);
    }

    /** Ortak ayrıştırıcının yükleme anı denetimi temeller için de çalışır (ör. eksik şık). */
    @Test
    void bozukKonuAcilisiDusurur(@TempDir Path tmp) throws IOException {
        Path temeller = MulakatFixture.yazBozuk(tmp.resolve("temeller"), """
                ---
                slug: k
                baslik: "K"
                kademe: Temel
                sira: 1
                ---
                # k-1 | Temel
                ## Soru
                S?
                ## A
                a
                ## Doğru
                A
                ## Açıklama
                X
                """);
        assertThatThrownBy(() -> new TemellerRepo(temeller))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("eksik şık");
    }

    /** Üretim içeriği: açılan ilk bölüm (Spring) yüklenir. */
    @Test
    void uretimIcerigiYuklenir() {
        TemellerRepo repo = new TemellerRepo(Path.of("content/temeller"));
        assertThat(repo.alanlar()).isNotEmpty();
        assertThat(repo.alanlar()).allSatisfy(a -> assertThat(a.konular()).isNotEmpty());
        assertThat(Files.isDirectory(Path.of("content/temeller"))).isTrue();
    }
}
