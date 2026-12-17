package tr.velzon.aiogretmen.service;

import org.springframework.stereotype.Service;
import tr.velzon.aiogretmen.ai.OgretmenAiClient;
import tr.velzon.aiogretmen.ai.OgretmenAiClient.AiIstek;
import tr.velzon.aiogretmen.ai.OgretmenAiClient.Islem;
import tr.velzon.aiogretmen.ai.OgretmenAiClient.ModelTuru;
import tr.velzon.aiogretmen.ai.PromptFactory;
import tr.velzon.aiogretmen.config.LlmKullanan;
import tr.velzon.aiogretmen.types.AnahtarGerekliException;
import tr.velzon.aiogretmen.types.BulunamadiException;
import tr.velzon.aiogretmen.types.MulakatSoru;

import java.util.Map;

/**
 * Yazılım Temelleri sorusu için AI açıklaması (Faz 25.7, ADR-0026 eki): öğrencinin seçtiği şıkka göre "neden doğru,
 * neden yanlış" açıklar. SOKRATİK DEĞİL, yeni soru sormaz ({@code prompts/temel-acikla.st}). Mülakat
 * açıklayıcısının ({@link MulakatAciklamaService}) deseni, ama mülakat bayrağına bağlı DEĞİL.
 *
 * <p>Kanonik soru SUNUCUDAN ({@link TemellerService#soru}): istemci yalnız {@code soruId} + {@code secilenIndex}
 * gönderir; doğru şık ve yazılı açıklama sunucuda belirlenir ve AI'a dayanak olarak verilir.
 *
 * <p>Çağrı {@link OgretmenAiClient} üzerinden: sitede YALNIZ ziyaretçinin bu istekteki {@code X-OpenRouter-Anahtar}
 * başlığıyla (sunucu anahtarı sitede hiç okunmaz, ADR-0017 §3); anahtar yoksa 400 {@code ANAHTAR_GEREKLI}. Sıra:
 * soru var mı (404) → şık geçerli mi (400) → anahtar var mı (400) → AI. Düz metin döner; ucuz model yeterli.
 */
@Service
@LlmKullanan
public class TemelAciklamaService {

    static final int MAX_TOKENS = 700;

    static final String ANAHTAR_GEREKLI_MESAJI = "AI açıklaması için kendi OpenRouter anahtarını eklemelisin. "
            + "Anahtarını sohbet panelinden ekleyebilirsin; yazılı açıklama anahtarsız da açık.";

    private final OgretmenAiClient aiClient;
    private final TemellerService temellerService;
    private final PromptFactory promptFactory;

    public TemelAciklamaService(OgretmenAiClient aiClient, TemellerService temellerService,
                                PromptFactory promptFactory) {
        this.aiClient = aiClient;
        this.temellerService = temellerService;
        this.promptFactory = promptFactory;
    }

    /**
     * @throws BulunamadiException soru yoksa (web → 404)
     * @throws IllegalArgumentException {@code secilenIndex} aralık dışıysa (web → 400)
     * @throws AnahtarGerekliException AI anahtarı yoksa (web → 400 {@code ANAHTAR_GEREKLI})
     */
    public String acikla(String soruId, int secilenIndex) {
        MulakatSoru soru = temellerService.soru(soruId);
        if (secilenIndex < 0 || secilenIndex >= soru.siklar().size()) {
            throw new IllegalArgumentException(
                    "Seçilen şık aralık dışı: " + secilenIndex + " (0.." + (soru.siklar().size() - 1) + ")");
        }
        if (!aiClient.aktif()) { // sitede: bu istekte geçerli ziyaretçi anahtarı yok (biçimsizse 400 ANAHTAR_BICIMI)
            throw new AnahtarGerekliException(ANAHTAR_GEREKLI_MESAJI);
        }
        boolean dogru = secilenIndex == soru.dogruIndex();
        String sistem = promptFactory.doldur("temel-acikla", Map.of(
                "soru", soru.soru(),
                "secilen", soru.siklar().get(secilenIndex).metin(),
                "dogru", soru.siklar().get(soru.dogruIndex()).metin(),
                "sonuc", dogru ? "DOĞRU" : "YANLIŞ",
                "aciklama", soru.aciklama()));
        return aiClient.cagir(AiIstek.tekSeferlik(Islem.TEMEL_ACIKLAMA, ModelTuru.HIZLI, sistem,
                "Öğrencinin cevabını yukarıdaki kurallara göre açıkla.", MAX_TOKENS)).metin();
    }
}
