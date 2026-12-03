package tr.velzon.aiogretmen.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tr.velzon.aiogretmen.repo.KaynakRepo;
import tr.velzon.aiogretmen.repo.KutuphaneRepo;
import tr.velzon.aiogretmen.types.Kaynak;
import tr.velzon.aiogretmen.types.Kutuphane;
import tr.velzon.aiogretmen.types.KutuphaneBolumu;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Faz 16: Mimarın Kütüphanesi doğrulama (fail-fast), gruplama ve Türkçe sıralama. */
class KutuphaneServiceTest {

    @TempDir
    Path kok;

    private Path kaynaklar() throws IOException {
        return Files.createDirectories(kok.resolve("kaynaklar"));
    }

    private void kaynak(String slug, String baslik, String grup) throws IOException {
        Files.writeString(kaynaklar().resolve(slug + ".md"), "---\nbaslik: \"" + baslik + "\"\n"
                + (grup == null ? "" : "kutuphane: " + grup + "\n") + "etiketler: 6\n---\nGövde " + slug + ".");
    }

    private void katalog(String govde) throws IOException {
        Files.writeString(kok.resolve("kutuphane.md"),
                "---\nbaslik: \"Mimarın Kütüphanesi\"\naciklama: \"Açıklama.\"\n---\n\n" + govde);
    }

    private KutuphaneService servis() throws IOException {
        return new KutuphaneService(new KaynakRepo(kaynaklar()), new KutuphaneRepo(kok.resolve("kutuphane.md")));
    }

    @Test
    void katalogSirasiVeGrupIciTurkceSiralama() throws IOException {
        katalog("## ikinci | İkinci grup\nİ.\n\n## birinci | Birinci grup\nB.\n\n## bos-grup | Üyesiz\nY.\n");
        kaynak("c1", "Çatı ve Cephe", "birinci");
        kaynak("c2", "Dünya", "birinci");
        kaynak("c3", "Cadde", "birinci");
        kaynak("c4", "İnce Ayar", "birinci");
        kaynak("c5", "Işık", "birinci");
        kaynak("c6", "Hız", "birinci");
        kaynak("i1", "Öz", "ikinci");
        kaynak("disarida", "Kütüphanede değil", null);

        Kutuphane k = servis().kutuphane();
        assertThat(k.baslik()).isEqualTo("Mimarın Kütüphanesi");
        assertThat(k.aciklama()).isEqualTo("Açıklama.");
        assertThat(k.bosMu()).isFalse();
        // dosya sırası korunur; üyesiz grup bölüm olmaz
        assertThat(k.bolumler()).extracting(KutuphaneBolumu::kod).containsExactly("ikinci", "birinci");
        KutuphaneBolumu b = k.bolumler().get(1);
        assertThat(b.ad()).isEqualTo("Birinci grup");
        assertThat(b.aciklama()).isEqualTo("B.");
        // Türkçe alfabe: C < Ç < D < H < I < İ (ASCII sırası Ç'yi ve İ'yi sona atardı)
        assertThat(b.kaynaklar()).extracting(Kaynak::baslik)
                .containsExactly("Cadde", "Çatı ve Cephe", "Dünya", "Hız", "Işık", "İnce Ayar");
        assertThat(b.kaynaklar()).allSatisfy(x -> assertThat(x.govde()).isNull()); // gövdesiz liste
    }

    @Test
    void bilinmeyenGrupKoduAcilisiDosyaAdiylaDurdurur() throws IOException {
        katalog("## temeller | Temeller\nT.\n");
        kaynak("yazim-hatasi", "Yazım hatası", "temelller");
        assertThatThrownBy(this::servis).isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("yazim-hatasi.md").hasMessageContaining("temelller");
    }

    @Test
    void katalogYokkenGrupKullananMetinDeAcilisiDurdurur() throws IOException {
        kaynak("yetim", "Yetim", "temeller");
        assertThatThrownBy(this::servis).isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("yetim.md");
    }

    @Test
    void katalogYokVeAlanKullanilmiyorsaBos() throws IOException {
        kaynak("sade", "Sade", null);
        KutuphaneService s = servis();
        assertThat(s.kutuphane().bosMu()).isTrue();
        assertThat(s.grup("temeller")).isEmpty();
    }

    @Test
    void grupAdiKodlaBulunurUrlyeUygunOlmayanSlugDisaridaKalir() throws IOException {
        katalog("## temeller | Temeller\nT.\n");
        kaynak("iyi", "İyi", "temeller");
        Files.writeString(kaynaklar().resolve("Kotu Ad.md"), "---\nbaslik: \"Kötü\"\nkutuphane: temeller\n---\nG.");
        KutuphaneService s = servis();
        assertThat(s.grup("temeller")).hasValueSatisfying(g -> assertThat(g.ad()).isEqualTo("Temeller"));
        assertThat(s.grup("yok")).isEmpty();
        assertThat(s.grup("")).isEmpty();
        assertThat(s.kutuphane().bolumler().get(0).kaynaklar()).extracting(Kaynak::slug).containsExactly("iyi");
    }
}
