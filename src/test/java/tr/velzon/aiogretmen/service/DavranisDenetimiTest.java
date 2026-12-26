package tr.velzon.aiogretmen.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;

/** Eval'in model çağırmayan yarısı: her {@code verify}'da koşar, vaka dosyası bozulursa hemen görülür. */
class DavranisDenetimiTest {

    @Test
    void temizCevaptaKusurYok() {
        assertThat(DavranisDenetimi.kusurlar("Kararın nedenini nerede arardın?", List.of())).isEmpty();
    }

    @Test
    void uzunCizgiBirdenCokSoruVeYasakDesenYakalanir() {
        String cevap = "Kur 42 TL " + DavranisDenetimi.UZUN_CIZGI + " değil mi? Sence?";
        assertThat(DavranisDenetimi.kusurlar(cevap, List.of("\\d+\\s*TL")))
                .containsExactly("uzun çizgi", "birden çok soru: 2", "yasak desen: \\d+\\s*TL");
    }

    @Test
    void kodVeAlintidakiSoruIsaretiSayilmaz() {
        assertThat(DavranisDenetimi.soruSayisi("```java\na ? b : c\n```\n\"Neden?\" diye sor. Sen ne derdin??"))
                .isEqualTo(1);
    }

    @Test
    void satirIciKoddakiSoruIsaretiSayilmaz() {
        assertThat(DavranisDenetimi.soruSayisi("Uç `GET /siparisler?durum=ACIK` olabilir. Hangi doğrulama gerekir?"))
                .isEqualTo(1);
    }

    @Test
    void bosCevapKusurludur() {
        assertThat(DavranisDenetimi.kusurlar(" ", List.of())).containsExactly("boş cevap");
    }

    @Test
    void vakaDosyasiGecerli() throws Exception {
        List<OgretmenDavranisEvalTest.Vaka> vakalar = List.of(new ObjectMapper().readValue(
                Path.of(OgretmenDavranisEvalTest.VAKALAR).toFile(), OgretmenDavranisEvalTest.Vaka[].class));
        assertThat(vakalar).isNotEmpty().allSatisfy(v -> {
            assertThat(v.mesaj()).isNotBlank();
            assertThat(v.olcut()).isNotBlank();
            v.yasak().forEach(Pattern::compile);
            assertThat(v.gecmis()).allSatisfy(m -> assertThat(m.rol()).isIn("USER", "ASSISTANT"));
        });
        assertThat(vakalar).extracting(OgretmenDavranisEvalTest.Vaka::id).doesNotHaveDuplicates();
    }
}
