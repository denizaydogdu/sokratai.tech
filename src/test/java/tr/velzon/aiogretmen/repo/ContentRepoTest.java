package tr.velzon.aiogretmen.repo;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import tr.velzon.aiogretmen.types.Gun;
import tr.velzon.aiogretmen.types.Hafta;
import tr.velzon.aiogretmen.types.QuizSorusu;

import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ContentRepoTest {

    static ContentRepo repo;

    @BeforeAll
    static void yukle() {
        repo = new ContentRepo(Path.of("src/test/resources/test-content"));
    }

    @Test
    void haftalariYukler() {
        List<Hafta> haftalar = repo.haftalar();
        assertThat(haftalar).hasSize(1);

        Hafta h = haftalar.get(0);
        assertThat(h.no()).isEqualTo(1);
        assertThat(h.baslik()).isEqualTo("Test Haftası \"tırnaklı\"");
        assertThat(h.hedef()).isEqualTo("Parser'ı doğrulamak.");
        assertThat(h.kaynak()).isEqualTo("Kaynak: birim test");
    }

    @Test
    void gunleriSiraliYukler() {
        Hafta h = repo.hafta(1).orElseThrow();
        assertThat(h.gunler()).hasSize(2);

        Gun g1 = h.gunler().get(0);
        assertThat(g1.hafta()).isEqualTo(1);
        assertThat(g1.gun()).isEqualTo(1);
        assertThat(g1.baslik()).isEqualTo("İlk gün dersi");
        assertThat(g1.ders()).isEqualTo("Bu ders içeriğidir.\nİkinci satır da var.");
        assertThat(g1.gorevler()).containsExactly("Birinci görev", "İkinci görev");
        assertThat(g1.gorevOrnekleri())
                .containsExactly("ÖRNEKSATIR bir: sipariş servisi\n  ÖRNEKSATIR iki girintili", "");

        assertThat(h.gunler().get(1).gun()).isEqualTo(2);
        assertThat(h.gunler().get(1).gorevler()).containsExactly("Tek görev");
    }

    @Test
    void quizSorulariniDogruIndexleParseEder() {
        Hafta h = repo.hafta(1).orElseThrow();
        assertThat(h.quiz()).hasSize(2);

        QuizSorusu s1 = h.quiz().get(0);
        assertThat(s1.soru()).isEqualTo("İki kere iki kaç eder?");
        assertThat(s1.secenekler()).containsExactly("Üç", "Dört", "Beş", "Altı");
        assertThat(s1.dogruIndex()).isEqualTo(1);
        assertThat(s1.aciklama()).isEqualTo("Temel aritmetik.");

        assertThat(h.quiz().get(1).dogruIndex()).isEqualTo(0);
    }

    @Test
    void olmayanHaftaBosDoner() {
        assertThat(repo.hafta(99)).isEmpty();
    }

    @Test
    void olmayanDizinNetHataVerir() {
        assertThatThrownBy(() -> new ContentRepo(Path.of("boyle-bir-dizin-yok")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("content");
    }

    /** Ana sayfada sohbet hafta=null → 0 gönderiyordu: 500 + sunucu yolu yerine BulunamadiException (→ 404). */
    @Test
    void olmayanHaftaninHamIcerigiBulunamadiFirlatir() {
        for (int no : new int[] {0, -1, 13}) {
            assertThatThrownBy(() -> repo.hamHafta(no))
                    .isInstanceOf(tr.velzon.aiogretmen.types.BulunamadiException.class)
                    .hasMessage("Hafta bulunamadı: " + no);
            assertThatThrownBy(() -> repo.hamGun(no, 1))
                    .isInstanceOf(tr.velzon.aiogretmen.types.BulunamadiException.class);
        }
        assertThat(repo.hamHafta(1)).contains("hafta:");
        assertThat(repo.hamGun(1, 99)).isEmpty(); // var olan haftada olmayan gün: eski davranış (boş)
    }

    // --- Görev örnek cevapları ("## Görevler" altında görevin hemen altındaki "  > ..." satırları) ---

    private static ContentRepo gecici(Path kok, String gorevlerBolumu) throws Exception {
        Path h = Files.createDirectories(kok.resolve("hafta-01"));
        Files.writeString(h.resolve("hafta.md"), "---\nhafta: 1\nbaslik: \"T\"\n---\n");
        Files.writeString(h.resolve("gun-1.md"), "---\nhafta: 1\ngun: 1\nbaslik: \"G\"\n---\n\n## Ders\n"
                + "Ders metni.\n  > dersteki alıntı kalır\n\n## Görevler\n" + gorevlerBolumu);
        return new ContentRepo(kok);
    }

    @Test
    void ornekSatirlariDogruGoreveBaglanirGorevSayisiDegismez(@TempDir Path kok) throws Exception {
        ContentRepo r = gecici(kok, """
                - [ ] Birinci
                  > AGENTS.md: derleme komutları
                  > docs/adr/: 4 karar kaydı
                - [ ] İkinci (örneksiz)
                - [ ] Üçüncü
                  >tek satır, boşluksuz
                  >
                  > boş satırdan sonra
                """);
        Gun g = r.hafta(1).orElseThrow().gunler().get(0);

        assertThat(g.gorevler()).containsExactly("Birinci", "İkinci (örneksiz)", "Üçüncü");
        assertThat(g.gorevOrnekleri()).containsExactly(
                "AGENTS.md: derleme komutları\ndocs/adr/: 4 karar kaydı",
                "",
                "tek satır, boşluksuz\n\nboş satırdan sonra");
        assertThat(g.gorevOrnegi(1)).isEmpty();
    }

    @Test
    void gorevdenOnceOrnekSatiriAcilistaDurur(@TempDir Path kok) {
        assertThatThrownBy(() -> gecici(kok, "  > sahipsiz örnek\n- [ ] Görev\n"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("gun-1.md");
    }

    /** Ham gün metni AI bağlamına ve MCP'ye gider: örnek cevap satırları çıkarılır, Ders'teki alıntı kalır. */
    @Test
    void hamGunOrnekSatirlariniCikarir(@TempDir Path kok) throws Exception {
        ContentRepo r = gecici(kok, "- [ ] Birinci\n  > GIZLI ÖRNEK\n- [ ] İkinci\n");

        String ham = r.hamGun(1, 1);
        assertThat(ham).doesNotContain("GIZLI ÖRNEK")
                .contains("- [ ] Birinci\n- [ ] İkinci\n")
                .contains("  > dersteki alıntı kalır");
        assertThat(repo.hamGun(1, 1)).doesNotContain("ÖRNEKSATIR").contains("- [ ] İkinci görev");
    }

    // --- Görev metninin girintili devam satırları (örnek satırı olmayan "      ..." satırları) ---

    @Test
    void girintiliDevamSatiriOncekiGoreveEklenirOrnekleriSonraGelir(@TempDir Path kok) throws Exception {
        ContentRepo r = gecici(kok, """
                - [ ] Birinci görev metni uzun (geri getirme
                      pratiği: hatırlama sağlar)
                      üçüncü satır da eklenir
                  > örnek bir
                - [ ] İkinci
                """);
        Gun g = r.hafta(1).orElseThrow().gunler().get(0);

        assertThat(g.gorevler()).containsExactly(
                "Birinci görev metni uzun (geri getirme pratiği: hatırlama sağlar) üçüncü satır da eklenir", "İkinci");
        assertThat(g.gorevOrnekleri()).containsExactly("örnek bir", "");
    }

    @Test
    void ornekSatirindanSonraGirintiliDevamSatiriAcilistaDurur(@TempDir Path kok) {
        assertThatThrownBy(() -> gecici(kok, "- [ ] Görev\n  > örnek\n      sahipsiz devam\n"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("gun-1.md");
    }

    @Test
    void gorevdenOnceGirintiliSatirAcilistaDurur(@TempDir Path kok) {
        assertThatThrownBy(() -> gecici(kok, "      sahipsiz devam\n- [ ] Görev\n"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("gun-1.md");
    }

    /** Gerçek içerik: sarılmış görev metni ayrı sahte görev olmaz (eskiden "pratiği: ..." ayrı görevdi). */
    @Test
    void gercekIcerikteSarilmisGorevMetniTekGorevdir() {
        ContentRepo gercek = new ContentRepo(Path.of("content"));
        Gun h12g5 = gercek.hafta(12).orElseThrow().gunler().stream().filter(g -> g.gun() == 5).findFirst().orElseThrow();
        assertThat(h12g5.gorevler()).hasSize(3);
        assertThat(h12g5.gorevler().get(1)).contains("(geri getirme pratiği:");

        Gun h6g5 = gercek.hafta(6).orElseThrow().gunler().stream().filter(g -> g.gun() == 5).findFirst().orElseThrow();
        assertThat(h6g5.gorevler()).noneMatch(t -> t.startsWith("(") || Character.isWhitespace(t.charAt(0)));
        assertThat(gercek.haftalar()).allSatisfy(h -> h.gunler().forEach(g -> assertThat(g.gorevler())
                .as("hafta %d gün %d", h.no(), g.gun())
                .noneMatch(t -> t.startsWith("(") || Character.isWhitespace(t.charAt(0)))));
    }
}
