package tr.velzon.aiogretmen.service;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import tr.velzon.aiogretmen.ai.JsonCevapParser;
import tr.velzon.aiogretmen.ai.OgretmenAiClient;
import tr.velzon.aiogretmen.ai.OgretmenAiClient.AiIstek;
import tr.velzon.aiogretmen.ai.OgretmenAiClient.AiYanit;
import tr.velzon.aiogretmen.ai.PromptFactory;
import tr.velzon.aiogretmen.repo.ContentRepo;
import tr.velzon.aiogretmen.types.AiCiktisiBozukException;
import tr.velzon.aiogretmen.types.BulunamadiException;
import tr.velzon.aiogretmen.types.UretilenQuiz;

import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class QuizUretimServiceTest {

    OgretmenAiClient aiClient = mock(OgretmenAiClient.class);
    ContentRepo contentRepo = new ContentRepo(Path.of("src/test/resources/test-content"));
    QuizUretimService servis = new QuizUretimService(aiClient, contentRepo,
            new PromptFactory(Path.of("prompts")), new JsonCevapParser());

    @Test
    void gecerliCiktidaSorulariDondurur_veStatikSorulariPromptaKoyar() {
        when(aiClient.cagir(any())).thenReturn(new AiYanit("""
                {"sorular": [
                  {"soru": "Yeni soru?", "secenekler": ["a","b","c","d"], "dogru_index": 2, "aciklama": "çünkü"}
                ]}""", 100, 80, "m"));

        UretilenQuiz quiz = servis.uret(1, 5);

        assertThat(quiz.sorular()).hasSize(1);
        assertThat(quiz.sorular().get(0).dogruIndex()).isEqualTo(2);

        ArgumentCaptor<AiIstek> istek = ArgumentCaptor.forClass(AiIstek.class);
        verify(aiClient).cagir(istek.capture());
        assertThat(istek.getValue().kullaniciMesaji())
                .contains("İki kere iki kaç eder?")   // statik quiz "SORMA" listesinde
                .contains("Bu ders içeriğidir.");     // gün içerikleri bağlamda
        assertThat(istek.getValue().modelTuru()).isEqualTo(OgretmenAiClient.ModelTuru.HIZLI);
    }

    @Test
    void bozukSorulariAyiklar_tumuBozuksa502() {
        when(aiClient.cagir(any())).thenReturn(new AiYanit("""
                {"sorular": [
                  {"soru": "3 seçenekli bozuk", "secenekler": ["a","b","c"], "dogru_index": 0, "aciklama": ""},
                  {"soru": "", "secenekler": ["a","b","c","d"], "dogru_index": 1, "aciklama": ""},
                  {"soru": "indeks taşmış", "secenekler": ["a","b","c","d"], "dogru_index": 7, "aciklama": ""},
                  {"soru": "dogru_index alanı unutulmuş", "secenekler": ["a","b","c","d"], "aciklama": ""}
                ]}""", 1, 1, "m"));

        // inceleme bulgusu: eksik dogru_index eskiden sessizce 0 sayılırdı — artık ayıklanıyor
        assertThatThrownBy(() -> servis.uret(1, 5))
                .isInstanceOf(AiCiktisiBozukException.class);
    }

    @Test
    void dogruIndexSinirlari_0ve3Gecer_eksi1ve4Ayiklanir() {
        // Sınır testi (Faz 15, test kalitesi metni): "< 4" yerine "<= 4" ya da ">= 0" yerine ">= -1" yazılsa yakalanır.
        when(aiClient.cagir(any())).thenReturn(new AiYanit("""
                {"sorular": [
                  {"soru": "üst sınır", "secenekler": ["a","b","c","d"], "dogru_index": 3, "aciklama": "x"},
                  {"soru": "üst sınırın bir fazlası", "secenekler": ["a","b","c","d"], "dogru_index": 4, "aciklama": "x"},
                  {"soru": "alt sınırın bir eksiği", "secenekler": ["a","b","c","d"], "dogru_index": -1, "aciklama": "x"},
                  {"soru": "alt sınır", "secenekler": ["a","b","c","d"], "dogru_index": 0, "aciklama": "x"}
                ]}""", 1, 1, "m"));

        UretilenQuiz quiz = servis.uret(1, 5);

        assertThat(quiz.sorular()).extracting(s -> s.dogruIndex()).containsExactly(3, 0);
    }

    @Test
    void soruListesiYoksaNpeDegilBozukCiktiHatasi() {
        when(aiClient.cagir(any())).thenReturn(new AiYanit("{\"sorular\": null}", 1, 1, "m"));

        assertThatThrownBy(() -> servis.uret(1, 5)).isInstanceOf(AiCiktisiBozukException.class);
    }

    @Test
    void kesilenJsondaDuzeltmeCagrisiYapar() {
        when(aiClient.cagir(any()))
                .thenReturn(new AiYanit("{\"sorular\": [{\"soru\": \"yarıda kes", 1, 1, "m"))
                .thenReturn(new AiYanit("""
                        {"sorular": [{"soru": "Tam soru?", "secenekler": ["a","b","c","d"],
                          "dogru_index": 0, "aciklama": "x"}]}""", 1, 1, "m"));

        UretilenQuiz quiz = servis.uret(1, 5);

        assertThat(quiz.sorular()).hasSize(1);
        verify(aiClient, org.mockito.Mockito.times(2)).cagir(any());
    }

    @Test
    void ikiKezBozuksa502() {
        when(aiClient.cagir(any())).thenReturn(new AiYanit("işte soruların: 1) ...", 1, 1, "m"));

        assertThatThrownBy(() -> servis.uret(1, 5))
                .isInstanceOf(AiCiktisiBozukException.class);
        verify(aiClient, org.mockito.Mockito.times(2)).cagir(any()); // düzeltme de denendi
    }

    @Test
    void olmayanHafta404() {
        assertThatThrownBy(() -> servis.uret(99, 5))
                .isInstanceOf(BulunamadiException.class);
    }

    @Test
    void kaliteDenetimindenGecmeyenSoruElenir_saglamlarKalir() {
        when(aiClient.cagir(any())).thenReturn(new AiYanit("""
                {"sorular": [
                  {"soru": "Sağlam soru?", "secenekler": ["a","b","c","d"], "dogru_index": 1, "aciklama": "çünkü"},
                  {"soru": "Tekrarlı seçenek?", "secenekler": ["a","a","c","d"], "dogru_index": 0, "aciklama": "x"},
                  {"soru": "İki kere iki kaç eder?", "secenekler": ["1","2","3","4"], "dogru_index": 3, "aciklama": "x"},
                  {"soru": "Açıklamasız?", "secenekler": ["a","b","c","d"], "dogru_index": 0, "aciklama": " "}
                ]}""", 1, 1, "m"));

        UretilenQuiz quiz = servis.uret(1, 5);

        assertThat(quiz.sorular()).extracting(UretilenQuiz.Soru::soru).containsExactly("Sağlam soru?");
    }
}
