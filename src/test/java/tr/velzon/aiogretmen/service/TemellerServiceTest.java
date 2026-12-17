package tr.velzon.aiogretmen.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tr.velzon.aiogretmen.repo.ContentRepo;
import tr.velzon.aiogretmen.repo.KaynakRepo;
import tr.velzon.aiogretmen.repo.KutuphaneRepo;
import tr.velzon.aiogretmen.repo.SayfaRepo;
import tr.velzon.aiogretmen.repo.TemellerRepo;
import tr.velzon.aiogretmen.types.BulunamadiException;
import tr.velzon.aiogretmen.types.MulakatAlan;
import tr.velzon.aiogretmen.types.MulakatKonu;
import tr.velzon.aiogretmen.types.MulakatSik;
import tr.velzon.aiogretmen.types.MulakatSoru;
import tr.velzon.aiogretmen.types.MulakatZorluk;
import tr.velzon.aiogretmen.types.TemelAlanOzeti;
import tr.velzon.aiogretmen.types.TemelKonuGorunumu;
import tr.velzon.aiogretmen.types.TemelSoruGorunumu;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Faz 25.6 (ADR-0026 eki): Yazılım Temelleri'nin uygulama içi verisi (sol menü özeti ve çizilmiş konu). */
class TemellerServiceTest {

    private static final Path TEMELLER = Path.of("src/test/resources/test-content/temeller");

    @TempDir
    Path kok;

    private TemellerService servis() throws IOException {
        Files.createDirectories(kok.resolve("hafta-01"));
        Files.writeString(kok.resolve("hafta-01/hafta.md"), "---\nhafta: 1\nbaslik: \"H1\"\nhedef: \"Hedef\"\n---\n");
        Path kaynaklar = Files.createDirectories(kok.resolve("kaynaklar"));
        Path sayfalar = Files.createDirectories(kok.resolve("sayfalar"));
        AcikDersService icerik = new AcikDersService(new ContentRepo(kok), new KaynakRepo(kaynaklar),
                new SayfaRepo(sayfalar),
                new KutuphaneService(new KaynakRepo(kaynaklar), new KutuphaneRepo(kok.resolve("kutuphane.md"))),
                new TemellerRepo(TEMELLER));
        return new TemellerService(icerik);
    }

    @Test
    void alanOzetiGovdesizVeEtiketli() throws IOException {
        TemelAlanOzeti a = servis().alanlar().get(0);
        assertThat(a.slug()).isEqualTo("ornek-alan");
        assertThat(a.baslik()).isEqualTo("Örnek Alan");
        assertThat(a.aciklama()).isEqualTo("Test için tek konulu alan.");
        assertThat(a.konular()).singleElement().satisfies(k -> {
            assertThat(k.slug()).isEqualTo("ornek-konu");
            assertThat(k.kademe()).isEqualTo("Temel");
            assertThat(k.soruSayisi()).isEqualTo(1);
        });
    }

    @Test
    void konuAnlatimVeSorularGuvenliHtmlOlarakCizilir() throws IOException {
        TemelKonuGorunumu k = servis().konu("ornek-alan", "ornek-konu");
        assertThat(k.baslik()).isEqualTo("Örnek Konu");
        assertThat(k.dersHtml()).contains("<p>Örnek konu anlatımının ilk paragrafı.</p>").contains("<pre><code")
                .as("kartın içinde tekrar eden açılış başlığı atılır").doesNotContain("Konu anlatımı");
        TemelSoruGorunumu s = k.sorular().get(0);
        assertThat(s.id()).isEqualTo("ornek-1");
        assertThat(s.zorluk()).isEqualTo("Temel");
        assertThat(s.soruHtml()).contains("Örnek sorunun kökü nedir?");
        assertThat(s.siklarHtml()).containsExactly("Birinci şık", "İkinci şık", "Üçüncü şık", "Dördüncü şık");
        assertThat(s.dogruIndex()).isEqualTo(2);
        assertThat(s.aciklamaHtml()).contains("Doğru şık üçüncüdür");
        // not yalnız A şıkkında; notsuz şıkta boş dize (istemci boşsa çizmez)
        assertThat(s.notlarHtml()).containsExactly("Birinci şık için not.", "", "", "");
    }

    @Test
    void bilinmeyenYaDaBicimsizSlug404() throws IOException {
        TemellerService s = servis();
        for (String[] yol : new String[][]{{"ornek-alan", "yok"}, {"yok", "ornek-konu"}, {"ornek-alan", "../x"},
                {"Ornek-Alan", "ornek-konu"}, {null, "ornek-konu"}}) {
            assertThatThrownBy(() -> s.konu(yol[0], yol[1])).as(String.join("/", String.valueOf(yol[0]), yol[1]))
                    .isInstanceOf(BulunamadiException.class).hasMessage("Konu bulunamadı");
        }
    }

    @Test
    void ayniKonuIkinciIstekteOnbellektenGelir() throws IOException {
        TemellerService s = servis();
        assertThat(s.konu("ornek-alan", "ornek-konu")).isSameAs(s.konu("ornek-alan", "ornek-konu"));
    }

    // ---------- Faz 25.7: soru dizini (kayıtlı cevap ve AI açıklaması kanonik soruyu buradan alır) ----------

    @Test
    void soruKimliktenBulunurBilinmeyen404() throws IOException {
        TemellerService s = servis();
        assertThat(s.soru("ornek-1").dogruIndex()).isEqualTo(2);
        assertThat(s.soruVar("ornek-1")).isTrue();
        assertThat(s.soruVar("yok")).isFalse();
        assertThat(s.soruVar(null)).isFalse();
        for (String id : new String[]{"yok", "", null}) {
            assertThatThrownBy(() -> s.soru(id)).isInstanceOf(BulunamadiException.class).hasMessage("Soru bulunamadı");
        }
    }

    @Test
    void ayniSoruKimligiIkiKonudaVarsaAcilisDuser() {
        List<MulakatAlan> alanlar = List.of(new MulakatAlan("a", "A", "", List.of(
                new MulakatKonu("a", "k1", "K1", MulakatZorluk.TEMEL, 1, "", List.of(soru("ayni-1"))),
                new MulakatKonu("a", "k2", "K2", MulakatZorluk.TEMEL, 2, "", List.of(soru("ayni-1"))))));
        assertThatThrownBy(() -> TemellerService.soruDizini(alanlar)).isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("benzersiz değil").hasMessageContaining("ayni-1");
    }

    @Test
    void kolonaSigmayanSoruKimligiAcilistaDuser() {
        String uzun = "x".repeat(TemellerService.SORU_ID_AZAMI + 1);
        List<MulakatAlan> alanlar = List.of(new MulakatAlan("a", "A", "", List.of(
                new MulakatKonu("a", "k1", "K1", MulakatZorluk.TEMEL, 1, "", List.of(soru(uzun))))));
        assertThatThrownBy(() -> TemellerService.soruDizini(alanlar)).isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("çok uzun");
    }

    private static MulakatSoru soru(String id) {
        return new MulakatSoru(id, "Soru?", List.of(new MulakatSik("a", null), new MulakatSik("b", null),
                new MulakatSik("c", null), new MulakatSik("d", null)), 0, "Açıklama.", MulakatZorluk.TEMEL);
    }
}
