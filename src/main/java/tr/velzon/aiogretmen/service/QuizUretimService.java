package tr.velzon.aiogretmen.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import tr.velzon.aiogretmen.ai.JsonCevapParser;
import tr.velzon.aiogretmen.ai.OgretmenAiClient;
import tr.velzon.aiogretmen.config.LlmKullanan;
import tr.velzon.aiogretmen.ai.OgretmenAiClient.AiIstek;
import tr.velzon.aiogretmen.ai.OgretmenAiClient.ModelTuru;
import tr.velzon.aiogretmen.ai.OgretmenAiClient.Islem;
import tr.velzon.aiogretmen.ai.PromptFactory;
import tr.velzon.aiogretmen.repo.ContentRepo;
import tr.velzon.aiogretmen.types.AiCiktisiBozukException;
import tr.velzon.aiogretmen.types.BulunamadiException;
import tr.velzon.aiogretmen.types.Hafta;
import tr.velzon.aiogretmen.types.QuizSorusu;
import tr.velzon.aiogretmen.types.UretilenQuiz;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * AI quiz üretimi (brief 7.4): haftanın TÜM gün içeriklerinden, statik quizde
 * OLMAYAN yeni sorular. Hizli model; sonuç frontend'te statik quizle aynı arayüzde.
 */
@Service
@LlmKullanan
public class QuizUretimService {

    private static final Logger log = LoggerFactory.getLogger(QuizUretimService.class);

    static final int MAX_TOKENS = 3000;
    static final int VARSAYILAN_ADET = 5;

    private final OgretmenAiClient aiClient;
    private final ContentRepo contentRepo;
    private final PromptFactory promptFactory;
    private final JsonCevapParser parser;

    public QuizUretimService(OgretmenAiClient aiClient, ContentRepo contentRepo,
                             PromptFactory promptFactory, JsonCevapParser parser) {
        this.aiClient = aiClient;
        this.contentRepo = contentRepo;
        this.promptFactory = promptFactory;
        this.parser = parser;
    }

    public UretilenQuiz uret(int haftaNo, Integer adet) {
        Hafta hafta = contentRepo.hafta(haftaNo)
                .orElseThrow(() -> new BulunamadiException("Hafta bulunamadı: " + haftaNo));

        String tumGunler = IntStream.rangeClosed(1, hafta.gunler().size())
                .mapToObj(g -> contentRepo.hamGun(haftaNo, g))
                .collect(Collectors.joining("\n\n---\n\n"));

        String mevcutSorular = hafta.quiz().stream()
                .map(QuizSorusu::soru)
                .map(s -> "- " + s)
                .collect(Collectors.joining("\n"));

        String prompt = promptFactory.doldur("quiz-uret", Map.of(
                "adet", String.valueOf(adet == null || adet < 1 ? VARSAYILAN_ADET : Math.min(adet, 10)),
                "mevcut_sorular", mevcutSorular,
                "hafta_icerik", tumGunler));

        String sistem = "Sen bir yazılım mimarlığı eğitmenisin. Yalnızca geçerli JSON döndürürsün.";
        var yanit = aiClient.cagir(AiIstek.tekSeferlik(Islem.QUIZ, ModelTuru.HIZLI, sistem, prompt, MAX_TOKENS));

        var sonuc = parser.parse(yanit.metin(), UretilenQuiz.class);
        if (sonuc.isEmpty()) {
            // İnceleme 2. tur: kesilen JSON tüm partiyi çöpe atıyordu — brief 7.2 deseniyle
            // 1 düzeltme çağrısı (DegerlendirmeService ile tutarlı).
            var duzeltme = aiClient.cagir(new AiIstek(Islem.QUIZ, ModelTuru.HIZLI, sistem,
                    List.of(new OgretmenAiClient.GecmisMesaj("USER", prompt),
                            new OgretmenAiClient.GecmisMesaj("ASSISTANT", yanit.metin())),
                    "Cevabın geçerli/tam JSON değildi. Aynı soruları YALNIZCA geçerli JSON olarak, "
                    + "şemaya birebir uyarak yeniden döndür. Gerekirse soru sayısını azalt ama JSON'u tamamla.",
                    MAX_TOKENS));
            sonuc = parser.parse(duzeltme.metin(), UretilenQuiz.class);
        }
        UretilenQuiz quiz = sonuc
                .orElseThrow(() -> new AiCiktisiBozukException("Quiz üretilemedi. Tekrar dene."));

        // "sorular" alanı hiç yoksa ya da null ise NPE değil, aynı "bozuk çıktı" hatası
        if (quiz.sorular() == null) {
            throw new AiCiktisiBozukException("Quiz üretilemedi (soru listesi yok). Tekrar dene.");
        }
        // kalite denetimi (borç #3): kusurlu soru öğrenciye gitmez, kusur sayıları günlüğe yazılır
        List<String> statik = hafta.quiz().stream().map(QuizSorusu::soru).toList();
        Map<QuizKaliteDenetimi.Kusur, Integer> sayac = new EnumMap<>(QuizKaliteDenetimi.Kusur.class);
        List<UretilenQuiz.Soru> gecerli = new ArrayList<>();
        for (UretilenQuiz.Soru s : quiz.sorular()) {
            if (s == null) {
                continue;
            }
            var kusurlar = QuizKaliteDenetimi.kusurlar(s, statik);
            kusurlar.forEach(k -> sayac.merge(k, 1, Integer::sum));
            if (kusurlar.isEmpty()) {
                gecerli.add(s);
            }
        }
        log.info("Quiz üretimi: hafta={} model={} gelen={} kalan={} kusurlar={}",
                haftaNo, yanit.model(), quiz.sorular().size(), gecerli.size(), sayac);
        if (gecerli.isEmpty()) {
            throw new AiCiktisiBozukException("Quiz üretilemedi (geçerli soru yok). Tekrar dene.");
        }
        return new UretilenQuiz(gecerli);
    }
}
