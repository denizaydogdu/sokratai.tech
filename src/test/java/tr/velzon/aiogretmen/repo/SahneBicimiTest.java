package tr.velzon.aiogretmen.repo;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

/** ADR-0024: ```sahne ve ```sicaklik çitlerinin biçimi (çözüm, ret kuralları, olasılık hesabı, düz metin hâli). */
class SahneBicimiTest {

    static final String SVG = "<svg viewBox=\"0 0 10 10\"><rect id=\"dn-taban\" width=\"1\" height=\"1\"/>"
            + "<g id=\"dn-adim-1\"><rect width=\"1\" height=\"1\"/></g>"
            + "<g id=\"dn-adim-2\"><rect width=\"2\" height=\"2\"/></g>"
            + "<line id=\"dn-adim-2-ok\" x1=\"0\" y1=\"0\" x2=\"1\" y2=\"1\"/>"
            + "<g id=\"dn-adim-3\"><rect width=\"3\" height=\"3\"/></g></svg>";

    static String sahne(String baslik, String svg, String adimlar) {
        return baslik + "\n---\n" + svg + "\n---\n" + adimlar;
    }

    static final String GECERLI = sahne("baslik: Deneme sahnesi\nonek: dn", SVG,
            "1. **Bir:** ilk adım\n2. İkinci adım\n\n3. Üçüncü adım\n");

    @Test
    void gecerliSahneCozulur() {
        var s = SahneBicimi.sahne(GECERLI).orElseThrow();
        assertThat(s.baslik()).isEqualTo("Deneme sahnesi");
        assertThat(s.onek()).isEqualTo("dn");
        assertThat(s.adimlar()).containsExactly("**Bir:** ilk adım", "İkinci adım", "Üçüncü adım");
        assertThat(s.svg()).startsWith("<svg").endsWith("</svg>");
    }

    @Test
    void adimKimligiEkliOlabilirOnekBaskaysaSayilmaz() {
        assertThat(SahneBicimi.svgAdimlari(SVG, "dn")).containsExactly(1, 2, 3);
        assertThat(SahneBicimi.adimDeseni("dn").matcher("dn-adim-2-ok-uc").matches()).isTrue();
        assertThat(SahneBicimi.adimDeseni("dn").matcher("dn-adim-02").matches()).isFalse();
        assertThat(SahneBicimi.adimDeseni("dn").matcher("dnx-adim-2").matches()).isFalse();
        assertThat(SahneBicimi.adimDeseni("dn").matcher("dn-adim-2-").matches()).isFalse();
        assertThat(SahneBicimi.adimDeseni("dn").matcher("dn-adim-2-OK").matches()).isFalse();
    }

    @Test
    void adimSayisiSvgIleUyusmazsaReddedilir() {
        // SVG'de 3 adım var, listede 2: en büyük adim-N adım sayısına eşit değil
        assertThat(SahneBicimi.sahne(sahne("baslik: X\nonek: dn", SVG, "1. a\n2. b\n"))).isEmpty();
        // listede 4 adım: 4. adımın SVG'de öğesi yok (İleri hiçbir şeyi değiştirmezdi)
        assertThat(SahneBicimi.sahne(sahne("baslik: X\nonek: dn", SVG, "1. a\n2. b\n3. c\n4. d\n"))).isEmpty();
        // aradaki adımın öğesi yok
        String bosluklu = SVG.replace("dn-adim-2\"", "dn-taban2\"").replace("dn-adim-2-ok", "dn-ok");
        assertThat(SahneBicimi.sahne(sahne("baslik: X\nonek: dn", bosluklu, "1. a\n2. b\n3. c\n"))).isEmpty();
    }

    @Test
    void bicimeUymayanSahneReddedilir() {
        List<String> bozuklar = List.of(
                "baslik: X\nonek: dn\n---\n" + SVG,                                          // adım bölümü yok
                sahne("baslik: X", SVG, "1. a\n2. b\n3. c"),                                // onek yok
                sahne("onek: dn", SVG, "1. a\n2. b\n3. c"),                                 // başlık yok
                sahne("baslik: X\nonek: dn\nrenk: mavi", SVG, "1. a\n2. b\n3. c"),          // bilinmeyen anahtar
                sahne("baslik: X\nonek: dn\nonek: dn", SVG, "1. a\n2. b\n3. c"),            // yinelenen anahtar
                sahne("baslik: X\nonek: Dn-1", SVG, "1. a\n2. b\n3. c"),                    // önek biçimsiz
                sahne("baslik: X\nonek: dn", SVG, "1. a\n3. b\n2. c"),                      // sıra bozuk
                sahne("baslik: X\nonek: dn", SVG, "1. a\n- b\n3. c"),                       // liste dışı satır
                sahne("baslik: X\nonek: dn", "<g id=\"dn-adim-1\"/>", "1. a\n2. b"),        // svg değil
                sahne("baslik: X\nonek: dn", SVG, "1. a\n2. b\n3. c") + "\n---\nfazla",    // fazla bölüm
                sahne("baslik: " + "u".repeat(121) + "\nonek: dn", SVG, "1. a\n2. b\n3. c"));
        for (String b : bozuklar) {
            assertThat(SahneBicimi.sahne(b)).as(b).isEmpty();
        }
        assertThat(SahneBicimi.sahne(null)).isEmpty();
    }

    @Test
    void svgYorumuSilinirYorumdakiKimlikAdimSayilmaz() {
        String yorumlu = SVG.replace("</svg>", "<!-- <g id=\"dn-adim-4\"/> --></svg>");
        var s = SahneBicimi.sahne(sahne("baslik: X\nonek: dn", yorumlu, "1. a\n2. b\n3. c")).orElseThrow();
        assertThat(s.svg()).doesNotContain("<!--").doesNotContain("dn-adim-4");
    }

    /** İnceleme bulgusu: {@code <text>} içindeki "id=…" yazısı adım öğesi sayılmaz. */
    @Test
    void metinIcindekiKimlikYazisiAdimSayilmaz() {
        String sahte = SVG.replace("<g id=\"dn-adim-3\"><rect width=\"3\" height=\"3\"/></g>",
                "<text x=\"1\" y=\"1\"> id=\"dn-adim-3\"</text>");
        assertThat(SahneBicimi.svgAdimlari(sahte, "dn")).containsExactly(1, 2);
        assertThat(SahneBicimi.sahne(sahne("baslik: X\nonek: dn", sahte, "1. a\n2. b\n3. c\n"))).isEmpty();
    }

    /** İnceleme bulgusu: CRLF dosyada da çit düz metne iner (SVG AI bağlamına sızmaz). */
    @Test
    void metinHaliCrlfDosyadaDaCalisir() {
        String md = ("Önce.\n\n```sahne\n" + GECERLI + "```\n\nSonra.").replace("\n", "\r\n");
        assertThat(SahneBicimi.metinHali(md)).doesNotContain("<svg").contains("Adım adım: Deneme sahnesi");
    }

    @Test
    void crlfSatirSonlariDaCozulur() {
        assertThat(SahneBicimi.sahne(GECERLI.replace("\n", "\r\n"))).isPresent();
    }

    static final String SICAKLIK = "baslik: Oyun\nistem: Bugün hava çok\n---\ngüzel: 2\nsıcak: 1\nsoğuk: 0\n";

    @Test
    void sicaklikCozulurVeOlasiliklarSoftmaxtir() {
        var s = SahneBicimi.sicaklik(SICAKLIK).orElseThrow();
        assertThat(s.istem()).isEqualTo("Bugün hava çok");
        assertThat(s.adaylar()).extracting(SahneBicimi.Aday::metin).containsExactly("güzel", "sıcak", "soğuk");
        double[] p = s.olasiliklar(1.0);
        assertThat(p[0]).isCloseTo(0.6652, within(1e-4));
        assertThat(p[1]).isCloseTo(0.2447, within(1e-4));
        assertThat(p[2]).isCloseTo(0.0900, within(1e-4));
        assertThat(p[0] + p[1] + p[2]).isCloseTo(1.0, within(1e-12));
        // düşük sıcaklık en olası adayı keskinleştirir, yüksek sıcaklık dağılımı düzleştirir
        assertThat(s.olasiliklar(0.1)[0]).isGreaterThan(0.9999);
        assertThat(s.olasiliklar(2.0)[0]).isCloseTo(0.5065, within(1e-4));
    }

    @Test
    void softmaxBuyukLogitteTasmaz() {
        double[] p = SahneBicimi.softmax(new double[]{99, 98}, 0.1);
        assertThat(p[0]).isCloseTo(1.0, within(1e-4));
        assertThat(Double.isNaN(p[1])).isFalse();
    }

    @Test
    void softmaxCokKucukSicaklikta_NaNUretmez() {
        // l / t sonsuza taşacak kadar küçük t: eski sırada (önce böl, sonra çıkar) NaN çıkardı
        double[] p = SahneBicimi.softmax(new double[]{99, 98, -5}, Double.MIN_VALUE);
        assertThat(p).doesNotContain(Double.NaN);
        assertThat(p[0]).isEqualTo(1.0);
        assertThat(p[1]).isEqualTo(0.0);
        assertThat(p[2]).isEqualTo(0.0);
    }

    @Test
    void turkceSayiVeYuzde() {
        assertThat(SahneBicimi.yuzde(0.66524)).isEqualTo("%66,5");
        assertThat(SahneBicimi.sayi(3.1)).isEqualTo("3,1");
        assertThat(SahneBicimi.sayi(2.0)).isEqualTo("2");
        assertThat(SahneBicimi.sayi(-0.5)).isEqualTo("-0,5");
    }

    @Test
    void bicimeUymayanSicaklikReddedilir() {
        List<String> bozuklar = List.of(
                "baslik: Oyun\n---\na: 1\nb: 2",                          // istem yok
                "istem: x\n---\na: 1\nb: 2",                              // başlık yok
                "baslik: Oyun\nistem: x\n---\na: 1",                      // tek aday
                "baslik: Oyun\nistem: x\n---\na: 1\na: 2",                // yinelenen aday
                "baslik: Oyun\nistem: x\n---\na: bir\nb: 2",              // sayı değil
                "baslik: Oyun\nistem: x\n---\na: 100\nb: 2",              // aralık dışı
                "baslik: Oyun\nistem: x\n---\na 1\nb: 2",                 // ayraçsız
                "baslik: Oyun\nistem: x\na: 1\nb: 2",                     // bölüm ayracı yok
                "baslik: Oyun\nistem: x\n---\n" + "u".repeat(31) + ": 1\nb: 2");
        for (String b : bozuklar) {
            assertThat(SahneBicimi.sicaklik(b)).as(b).isEmpty();
        }
    }

    @Test
    void metinHaliSvgyiAtarAdimlariVeOlasiliklariKorur() {
        String md = "Önce.\n\n```sahne\n" + GECERLI + "```\n\nArada.\n\n```sicaklik\n" + SICAKLIK + "```\n\nSonra.";
        String metin = SahneBicimi.metinHali(md);
        assertThat(metin).doesNotContain("<svg").doesNotContain("```")
                .contains("Adım adım: Deneme sahnesi", "1. **Bir:** ilk adım", "3. Üçüncü adım")
                .contains("Sıcaklık oyun alanı: Oyun", "güzel %66,5; sıcak %24,5; soğuk %9,0")
                .startsWith("Önce.").endsWith("Sonra.");
    }

    @Test
    void metinHaliBozukCitiOlduguGibiBirakir() {
        String md = "```sahne\nbaslik: X\n```\n";
        assertThat(SahneBicimi.metinHali(md)).isEqualTo(md);
        assertThat(SahneBicimi.metinHali(null)).isNull();
    }
}
