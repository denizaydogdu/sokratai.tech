package tr.velzon.aiogretmen.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;
import tr.velzon.aiogretmen.ai.OgretmenAiClient;
import tr.velzon.aiogretmen.ai.OgretmenAiClient.AiIstek;
import tr.velzon.aiogretmen.ai.OgretmenAiClient.AiYanit;
import tr.velzon.aiogretmen.ai.OgretmenAiClient.Islem;
import tr.velzon.aiogretmen.ai.OgretmenAiClient.ModelTuru;
import tr.velzon.aiogretmen.ai.PromptFactory;
import tr.velzon.aiogretmen.types.AnahtarGerekliException;
import tr.velzon.aiogretmen.types.BulunamadiException;

import java.io.IOException;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Faz 25.7: Yazılım Temelleri AI açıklaması prompt'u SUNUCUDAKİ kanonik soruyla doldurur (doğru şık istemciden
 * gelmez), ucuz modeli kullanır; anahtar yoksa AI çağrılmadan {@link AnahtarGerekliException}. Fixture: {@code ornek-1},
 * doğru şık C ("Üçüncü şık").
 */
class TemelAciklamaServiceTest {

    OgretmenAiClient aiClient = mock(OgretmenAiClient.class);

    @TempDir
    Path kok;

    TemelAciklamaService servis;

    @BeforeEach
    void kur() throws IOException {
        servis = new TemelAciklamaService(aiClient, TemelCevapServiceTest.temellerServisi(kok),
                new PromptFactory(Path.of("prompts")));
    }

    @Test
    void yanlisCevaptaPromptKanonikDogruSikkiVeAciklamayiIcerir() {
        when(aiClient.aktif()).thenReturn(true);
        when(aiClient.cagir(any())).thenReturn(new AiYanit("Seçtiğin şık yanlış çünkü...", 30, 90, "hizli"));

        assertThat(servis.acikla("ornek-1", 0)).startsWith("Seçtiğin şık yanlış");

        ArgumentCaptor<AiIstek> istek = ArgumentCaptor.forClass(AiIstek.class);
        verify(aiClient).cagir(istek.capture());
        AiIstek g = istek.getValue();
        assertThat(g.islem()).isEqualTo(Islem.TEMEL_ACIKLAMA);
        assertThat(g.modelTuru()).isEqualTo(ModelTuru.HIZLI);
        assertThat(g.sistemPrompt())
                .contains("Sonuç: YANLIŞ")
                .contains("Öğrencinin seçtiği şık: Birinci şık")
                .contains("Doğru şık: Üçüncü şık")
                .contains("Doğru şık üçüncüdür çünkü örnek böyle kuruldu.")
                .contains("Örnek sorunun kökü nedir?")
                .doesNotContain("{");
    }

    @Test
    void dogruCevaptaSonucDogru() {
        when(aiClient.aktif()).thenReturn(true);
        when(aiClient.cagir(any())).thenReturn(new AiYanit("Evet.", 1, 1, "hizli"));
        servis.acikla("ornek-1", 2);
        ArgumentCaptor<AiIstek> istek = ArgumentCaptor.forClass(AiIstek.class);
        verify(aiClient).cagir(istek.capture());
        assertThat(istek.getValue().sistemPrompt()).contains("Sonuç: DOĞRU");
    }

    @Test
    void anahtarYoksaAiCagrilmaz() {
        when(aiClient.aktif()).thenReturn(false);
        assertThatThrownBy(() -> servis.acikla("ornek-1", 0)).isInstanceOf(AnahtarGerekliException.class)
                .hasMessageContaining("OpenRouter anahtarını");
        verify(aiClient, never()).cagir(any());
    }

    @Test
    void bilinmeyenSoruVeAralikDisiSikAnahtardanOnceDenetlenir() {
        assertThatThrownBy(() -> servis.acikla("yok-1", 0)).isInstanceOf(BulunamadiException.class);
        assertThatThrownBy(() -> servis.acikla("ornek-1", 4)).isInstanceOf(IllegalArgumentException.class);
        verify(aiClient, never()).aktif();
        verify(aiClient, never()).cagir(any());
    }
}
