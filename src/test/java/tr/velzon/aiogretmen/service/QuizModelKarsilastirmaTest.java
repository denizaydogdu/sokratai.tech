package tr.velzon.aiogretmen.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import tr.velzon.aiogretmen.repo.ContentRepo;
import tr.velzon.aiogretmen.types.QuizSorusu;
import tr.velzon.aiogretmen.types.UretilenQuiz;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Borç #3 (ADR-0003): hızlı modelin quiz kalitesini ölçen ÖRNEKLEM KARŞILAŞTIRMASI. Gerçek API çağrısı
 * yapar (para harcar), bu yüzden yalnız açıkça istenince koşar:
 * <pre>
 * QUIZ_OLCUM=1 OPENROUTER_API_KEY=... ./mvnw -Dtest=QuizModelKarsilastirmaTest test
 * QUIZ_OLCUM=1 OPENROUTER_API_KEY=... APP_AI_MODEL_HIZLI=anthropic/claude-sonnet-4.6 ./mvnw -Dtest=QuizModelKarsilastirmaTest test
 * </pre>
 * Her koşu Hafta 2 ve Hafta 7 için {@value #ADET}'er soru üretir, {@link QuizKaliteDenetimi} ile ölçer ve
 * ham soruları + kusur sayılarını {@code target/quiz-olcum/<model>.json}'a yazar. İki dosya yan yana konur:
 * yapısal kusur oranı makinece, çeldirici kalitesi ve doğruluk insan gözüyle karşılaştırılır.
 */
@EnabledIfEnvironmentVariable(named = "QUIZ_OLCUM", matches = "1")
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:quizolcum;DB_CLOSE_DELAY=-1",
        "app.hafiza-dir=target/quiz-olcum/hafiza",
        "app.rapor-dir=target/quiz-olcum/raporlar"
})
class QuizModelKarsilastirmaTest {

    static final int ADET = 5;
    static final List<Integer> HAFTALAR = List.of(2, 7);

    @Autowired
    QuizUretimService servis;

    @Autowired
    ContentRepo contentRepo;

    @Value("${app.ai.model.hizli}")
    String model;

    @Test
    void ornekleminiUretipOlcer() throws Exception {
        Map<String, Object> rapor = new LinkedHashMap<>();
        rapor.put("model", model);
        int toplamKusurlu = 0;
        int toplam = 0;
        for (int hafta : HAFTALAR) {
            List<String> statik = contentRepo.hafta(hafta).orElseThrow().quiz().stream().map(QuizSorusu::soru).toList();
            // servis kusurlu soruyu zaten eler: ölçüm için elenmeden ÖNCEKİ sayıyı da görmek gerekir,
            // o yüzden kalan soruları yeniden denetler ve eksik kalanı (ADET - kalan) kusurlu sayar
            UretilenQuiz quiz = servis.uret(hafta, ADET);
            long kusurluKalan = quiz.sorular().stream()
                    .filter(s -> !QuizKaliteDenetimi.kusurlar(s, statik).isEmpty()).count();
            int elenen = Math.max(0, ADET - quiz.sorular().size());
            toplam += ADET;
            toplamKusurlu += elenen + (int) kusurluKalan;
            rapor.put("hafta-" + hafta, Map.of("kalan", quiz.sorular().size(), "elenen", elenen,
                    "sorular", quiz.sorular()));
        }
        rapor.put("kusur_orani", toplam == 0 ? 0 : (double) toplamKusurlu / toplam);
        Path dosya = Path.of("target/quiz-olcum", model.replaceAll("[^A-Za-z0-9.-]+", "_") + ".json");
        Files.createDirectories(dosya.getParent());
        Files.writeString(dosya, new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT).writeValueAsString(rapor));
        System.out.println("Quiz ölçümü yazıldı: " + dosya.toAbsolutePath() + " kusur_orani=" + rapor.get("kusur_orani"));
        assertThat(toplam).isPositive();
    }
}
