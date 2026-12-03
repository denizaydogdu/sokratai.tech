package tr.velzon.aiogretmen.repo;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tr.velzon.aiogretmen.types.KutuphaneGrubu;
import tr.velzon.aiogretmen.types.KutuphaneKatalogu;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Faz 16: Mimarın Kütüphanesi grup kataloğu ({@code content/kutuphane.md}). */
class KutuphaneRepoTest {

    @TempDir
    Path dizin;

    private KutuphaneKatalogu oku(String icerik) throws IOException {
        Path dosya = dizin.resolve("kutuphane.md");
        Files.writeString(dosya, icerik);
        return new KutuphaneRepo(dosya).katalog();
    }

    @Test
    void katalogDosyaSirasiylaOkunurAciklamaTekParagraf() throws IOException {
        KutuphaneKatalogu k = oku("""
                ---
                baslik: "Mimarın Kütüphanesi"
                aciklama: "Kısa açıklama."
                ---

                Giriş metni başlıktan önce (yok sayılır).

                ## zeta | Son harfle başlayan
                Birinci satır
                ikinci satır.

                ## alfa-2 | Alfa iki
                Alfa açıklaması.
                """);
        assertThat(k.baslik()).isEqualTo("Mimarın Kütüphanesi");
        assertThat(k.aciklama()).isEqualTo("Kısa açıklama.");
        assertThat(k.gruplar()).extracting(KutuphaneGrubu::kod).containsExactly("zeta", "alfa-2");
        assertThat(k.gruplar().get(0).ad()).isEqualTo("Son harfle başlayan");
        assertThat(k.gruplar().get(0).aciklama()).isEqualTo("Birinci satır ikinci satır.");
        assertThat(k.gruplar().get(1).aciklama()).isEqualTo("Alfa açıklaması.");
    }

    @Test
    void dosyaYoksaBosKatalog() {
        KutuphaneKatalogu k = new KutuphaneRepo(dizin.resolve("yok.md")).katalog();
        assertThat(k.gruplar()).isEmpty();
        assertThat(k.baslik()).isEmpty();
    }

    @Test
    void tekrarlananKodAcilisiDurdurur() {
        assertThatThrownBy(() -> oku("## a | A\nx\n\n## a | Yine A\ny\n"))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("kutuphane.md")
                .hasMessageContaining("'a'");
    }

    @Test
    void bicimsizKodVeEksikAdAcilisiDurdurur() {
        assertThatThrownBy(() -> oku("## Buyuk_Harf | Ad\nx\n"))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("Buyuk_Harf");
        assertThatThrownBy(() -> oku("## ayracsiz baslik\nx\n"))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("ayracsiz baslik");
        assertThatThrownBy(() -> oku("## kod |   \nx\n"))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("kod");
    }

    /** HTML yorumu her yerden atılır: yorumdaki başlık grup olmaz, grup altındaki not açıklamaya girmez. */
    @Test
    void htmlYorumlariAyristirilmazYayimlanmaz() throws IOException {
        KutuphaneKatalogu k = oku("""
                <!-- en üstte not
                ## gizli | Yorumdaki grup
                -->
                ## acik | Açık grup
                Görünen metin.
                <!-- grup altındaki iç not: ## ic | İç -->
                Devamı.
                <!--
                ## yorum-grup | Bu da yorum
                Yorum açıklaması.
                -->
                """);
        assertThat(k.gruplar()).extracting(KutuphaneGrubu::kod).containsExactly("acik");
        assertThat(k.gruplar().get(0).aciklama()).isEqualTo("Görünen metin. Devamı.");
    }
}
