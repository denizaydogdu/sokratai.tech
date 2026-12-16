package tr.velzon.aiogretmen.service;

import org.junit.jupiter.api.Test;
import tr.velzon.aiogretmen.types.UretilenQuiz.Soru;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class QuizKaliteDenetimiTest {

    static final List<String> STATIK = List.of("İki kere iki kaç eder?");

    static Soru soru(String metin, List<String> secenekler, Integer dogru, String aciklama) {
        return new Soru(metin, secenekler, dogru, aciklama);
    }

    @Test
    void saglamSorudaKusurYok() {
        assertThat(QuizKaliteDenetimi.kusurlar(
                soru("Port nedir?", List.of("a", "b", "c", "d"), 1, "Çünkü."), STATIK)).isEmpty();
    }

    @Test
    void yapisalKusurlariAdlandirir() {
        assertThat(QuizKaliteDenetimi.kusurlar(soru(" ", List.of("a", "b", "c"), 5, null), STATIK))
                .contains(QuizKaliteDenetimi.Kusur.BOS_SORU, QuizKaliteDenetimi.Kusur.SECENEK_SAYISI,
                        QuizKaliteDenetimi.Kusur.GECERSIZ_DOGRU_INDEX, QuizKaliteDenetimi.Kusur.ACIKLAMA_YOK);
        assertThat(QuizKaliteDenetimi.kusurlar(soru("S?", List.of("a", "b", "c", "d"), null, "x"), STATIK))
                .containsExactly(QuizKaliteDenetimi.Kusur.GECERSIZ_DOGRU_INDEX);
    }

    @Test
    void bosVeTekrarlananSecenegiYakalar() {
        assertThat(QuizKaliteDenetimi.kusurlar(soru("S?", List.of("Port", " port ", "c", ""), 0, "x"), STATIK))
                .containsExactlyInAnyOrder(QuizKaliteDenetimi.Kusur.BOS_SECENEK, QuizKaliteDenetimi.Kusur.TEKRARLANAN_SECENEK);
    }

    @Test
    void statikSorununAynisiniYakalar_buyukKucukHarfVeNoktalamaFarkinaRagmen() {
        assertThat(QuizKaliteDenetimi.kusurlar(soru("iki kere İKİ kaç eder", List.of("a", "b", "c", "d"), 0, "x"), STATIK))
                .containsExactly(QuizKaliteDenetimi.Kusur.STATIK_SORU_TEKRARI);
    }

    @Test
    void uzunCizgiYazimKusurudur() {
        assertThat(QuizKaliteDenetimi.kusurlar(soru("Port — nedir?", List.of("a", "b", "c", "d"), 0, "x"), STATIK))
                .containsExactly(QuizKaliteDenetimi.Kusur.UZUN_CIZGI);
    }
}
