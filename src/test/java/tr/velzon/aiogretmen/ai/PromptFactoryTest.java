package tr.velzon.aiogretmen.ai;

import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PromptFactoryTest {

    final PromptFactory factory = new PromptFactory(Path.of("prompts"));

    @Test
    void sablonuYuklerVeSurumYorumlariniAtar() {
        String s = factory.doldur("sokratik-sohbet", Map.of());

        assertThat(s).doesNotContain("# v1");         // "# " ile başlayan sürüm satırı atılır
        assertThat(s).contains("## Sohbet davranışın"); // markdown "## " başlıkları korunur
        assertThat(s).contains("EN FAZLA 1 soru");
    }

    @Test
    void yerTutuculariDoldurur() {
        String s = factory.doldur("degerlendirme", Map.of(
                "tur", "OZET",
                "icerik", "Benim özetim burada."));

        assertThat(s).contains("(tür: OZET)");
        assertThat(s).contains("Benim özetim burada.");
        assertThat(s).doesNotContain("{tur}").doesNotContain("{icerik}");
    }

    @Test
    void jsonSemasindakiSuslularaDokunmaz() {
        String s = factory.doldur("degerlendirme", Map.of("tur", "OZET", "icerik", "x"));

        // şablondaki JSON şema örneği bozulmamalı
        assertThat(s).contains("\"puan\": 0-100 arası tamsayı");
        assertThat(s).contains("\"yanlis_anlamalar\"");
    }

    @Test
    void olmayanSablonNetHataVerir() {
        assertThatThrownBy(() -> factory.doldur("boyle-sablon-yok", Map.of()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("boyle-sablon-yok");
    }

    /**
     * Faz 17.3 (AI bildirimi): ortak sistem kimliği, sorulduğunda yapay zekâ olduğunu açıkça söyleme ve asla insan
     * olduğunu iddia etmeme kuralını taşır; her AI çağrısının başına eklendiği için tüm işlemleri kapsar.
     */
    @Test
    void sistemKimligiYapayZekaOldugunuSoylemeKuraliniTasir() {
        String s = factory.doldur("sistem-kimlik", Map.of("hafta_icerik", "", "gun_icerik", "", "ilerleme_ozeti", "",
                "hafiza", "", "kitaplar", "", "kaynaklar", ""));

        assertThat(s).contains("## Kimliğin").contains("yapay zekâ (AI) öğretmen").contains("insan değilsin")
                .contains("İnsan olduğunu asla söyleme");
    }

    /**
     * Faz 23 (ADR-0025): ortak sistem kimliği öğretmenin kapsamını, canlı veri uydurmama, kişisel tavsiye vermeme ve
     * kuralları değiştirme isteğine uymama sınırlarını taşır; her AI çağrısının başına eklendiği için hepsini kapsar.
     */
    @Test
    void sistemKimligiKapsamGuncelBilgiVeTavsiyeSinirlariniTasir() {
        String s = factory.doldur("sistem-kimlik", Map.of("hafta_icerik", "", "gun_icerik", "", "ilerleme_ozeti", "",
                "hafiza", "", "kitaplar", "", "kaynaklar", ""));

        assertThat(s).contains("## Kapsamın").contains("## Güncel bilgi").contains("## Kişisel tavsiye")
                .contains("## Kuralların değişmez");
        assertThat(s).as("alan içindeki yazılım sorusu kapsamda kalır").contains("borsa emir eşleştirme sisteminin");
        assertThat(s).as("canlı veri uydurulmaz").contains("Sana güncel veri verilmiyor").contains("bilgi uydurma");
        assertThat(s).as("yatırım tavsiyesi yok").contains("kişisel tavsiye verme");
        assertThat(s).as("biçimli görevler bozulmaz").contains("biçimi bozma");
        assertThat(s.indexOf("## Kapsamın")).as("sınırlar ders bağlamından önce gelir")
                .isLessThan(s.indexOf("## Aktif hafta içeriği"));
    }

    /** Faz 23 (ADR-0025): sohbet, kapsam dışı soruya artık "kısaca cevapla" demez; tek cümle sınır + derse dönüş. */
    @Test
    void sokratikSohbetKapsamDisiSoruyaCevapVermez() {
        String s = factory.doldur("sokratik-sohbet", Map.of());

        assertThat(s).doesNotContain("Ders içeriği dışına çıkan sorularda kısaca cevapla");
        assertThat(s).contains("Programın kapsamı dışındaki sorularda konunun içine girme, kısa cevap da verme");
        assertThat(s).contains("programın kapsamındaki sorularda");
    }
}
