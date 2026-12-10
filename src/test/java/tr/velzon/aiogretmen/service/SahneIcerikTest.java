package tr.velzon.aiogretmen.service;

import org.junit.jupiter.api.Test;
import tr.velzon.aiogretmen.repo.KaynakRepo;
import tr.velzon.aiogretmen.repo.SahneBicimi;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * İçerik bekçisi (ADR-0024, fail-fast): content/ altındaki HER ```sahne ve ```sicaklik çiti biçime uyar, SVG izin
 * listesinden geçer, adım sayısı SVG'deki en büyük {@code <onek>-adim-N} ile aynıdır ve sayfada canlı açılır. Bozuk
 * bir çit sitede kaçışlı kod bloğu olarak görünürdü; bu test onu push'tan önce yakalar.
 */
class SahneIcerikTest {

    /** Satır başında açılan her etkileşimli çit (kapanışı ne olursa olsun): çözülemeyen çit de sayılsın. */
    private static final Pattern ACILIS =
            Pattern.compile("(?m)^ {0,3}(?:`{3,}|~{3,})[ \\t]*(sahne|sicaklik)\\b");
    /** Pilot konvansiyonu (ADR-0024): sahne 5-8 adım, oyun alanı 5-8 aday; biçim 2-12'ye izin verir. */
    private static final int KONV_EN_AZ = 5;
    private static final int KONV_EN_COK = 8;

    private record Cit(Path dosya, String tur, String govde) {
    }

    private static List<Cit> citler() throws IOException {
        List<Cit> sonuc = new java.util.ArrayList<>();
        try (Stream<Path> dosyalar = Files.walk(Path.of("content"))) {
            for (Path dosya : dosyalar.filter(f -> f.toString().endsWith(".md")).sorted().toList()) {
                String md = Files.readString(dosya);
                int acilis = (int) ACILIS.matcher(md).results().count();
                int bulunan = 0;
                for (Pattern cit : List.of(SahneBicimi.SAHNE_MD_CITI, SahneBicimi.SICAKLIK_MD_CITI)) {
                    Matcher m = cit.matcher(md);
                    while (m.find()) {
                        sonuc.add(new Cit(dosya, cit == SahneBicimi.SAHNE_MD_CITI ? "sahne" : "sicaklik", m.group(1)));
                        bulunan++;
                    }
                }
                assertThat(bulunan).as(dosya + ": kapanmamış ya da girintili etkileşimli çit").isEqualTo(acilis);
            }
        }
        return sonuc;
    }

    @Test
    void butunEtkilesimliCitlerGecerliVeCanliAcilir() throws IOException {
        MarkdownCizici cizici = new MarkdownCizici(new KaynakRepo(Path.of("content/kaynaklar")));
        Map<String, Path> onekler = new HashMap<>();
        int sahne = 0;
        int sicaklik = 0;
        for (Cit c : citler()) {
            String ad = c.dosya() + " (" + c.tur() + ")";
            if (c.tur().equals("sahne")) {
                var s = SahneBicimi.sahne(c.govde());
                assertThat(s).as(ad + ": biçime uymuyor ya da adım sayısı SVG'deki adim-N ile uyuşmuyor").isPresent();
                String svg = SvgSuzgeci.yorumsuz(s.get().svg());
                assertThat(SvgSuzgeci.guvenliMi(svg)).as(ad + ": SVG izin listesine uymuyor").isTrue();
                assertThat(SahneBicimi.svgAdimlari(svg, s.get().onek()).last()).as(ad)
                        .isEqualTo(s.get().adimlar().size());
                assertThat(s.get().adimlar().size()).as(ad + ": pilot konvansiyonu 5-8 adım")
                        .isBetween(KONV_EN_AZ, KONV_EN_COK);
                assertThat(svg).as(ad + ": erişilebilirlik (role + aria-label)")
                        .contains("role=\"img\"").contains("aria-label=\"");
                for (String kimlik : SahneBicimi.svgKimlikleri(svg)) {
                    assertThat(kimlik).as(ad + ": SVG kimlikleri sahne önekiyle başlar").startsWith(s.get().onek() + "-");
                }
                Path onceki = onekler.put(s.get().onek(), c.dosya());
                assertThat(onceki).as(ad + ": önek '" + s.get().onek() + "' başka sahnede de var").isNull();
                sahne++;
            } else {
                var s = SahneBicimi.sicaklik(c.govde());
                assertThat(s).as(ad + ": biçime uymuyor").isPresent();
                assertThat(s.get().adaylar().size()).as(ad + ": pilot konvansiyonu 5-8 aday")
                        .isBetween(KONV_EN_AZ, KONV_EN_COK);
                sicaklik++;
            }
            String html = cizici.html("```" + c.tur() + "\n" + c.govde() + "```\n", "content");
            assertThat(html).as(ad + ": canlı açılmalı").doesNotContain("language-" + c.tur())
                    .contains("<figure class=\"" + c.tur() + "\"");
        }
        // Pilot (ADR-0024): iki sahne + bir oyun alanı yerinde
        assertThat(sahne).isGreaterThanOrEqualTo(2);
        assertThat(sicaklik).isGreaterThanOrEqualTo(1);
    }

    /** Sahne önekiyle başlayan kimlik başka bir içerik diyagramında kullanılmaz (aynı sayfada çakışma olmasın). */
    @Test
    void sahneOnekiBaskaDiyagramdaKullanilmaz() throws IOException {
        List<Cit> hepsi = citler();
        for (Cit c : hepsi) {
            if (!c.tur().equals("sahne")) {
                continue;
            }
            String onek = SahneBicimi.sahne(c.govde()).orElseThrow().onek();
            Pattern kimlik = Pattern.compile("id=\"" + Pattern.quote(onek) + "-");
            try (Stream<Path> dosyalar = Files.walk(Path.of("content"))) {
                for (Path dosya : dosyalar.filter(f -> f.toString().endsWith(".md")).toList()) {
                    String md = Files.readString(dosya);
                    for (Cit diger : hepsi) {
                        if (diger.dosya().equals(dosya)) {
                            md = md.replace(diger.govde(), "");
                        }
                    }
                    assertThat(kimlik.matcher(md).find()).as(dosya + ": '" + onek + "-' öneki sahneye ayrılmış").isFalse();
                }
            }
        }
    }

    /** AI'a giden ham gün metni (sohbet bağlamı, AI quiz, MCP) SVG taşımaz; adım metni ve olasılıklar kalır. */
    @Test
    void hamGunMetniSvgsizAdimMetinli() {
        var repo = new tr.velzon.aiogretmen.repo.ContentRepo(Path.of("content"));
        assertThat(repo.hamGun(8, 1)).doesNotContain("<svg").doesNotContain("```sahne")
                .contains("Adım adım: Bir belge ve bir soru RAG hattında nasıl ilerler?");
        assertThat(repo.hamGun(3, 4)).doesNotContain("<svg").contains("7. **Sen yalnız sonda varsın:**");
        assertThat(repo.hamGun(7, 3)).doesNotContain("```sicaklik").contains("kahve %");
    }
}
