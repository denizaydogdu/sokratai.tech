package tr.velzon.aiogretmen.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import tr.velzon.aiogretmen.ai.JsonCevapParser;
import tr.velzon.aiogretmen.ai.OgretmenAiClient;
import tr.velzon.aiogretmen.ai.OgretmenAiClient.AiIstek;
import tr.velzon.aiogretmen.ai.OgretmenAiClient.Islem;
import tr.velzon.aiogretmen.ai.OgretmenAiClient.ModelTuru;
import tr.velzon.aiogretmen.ai.PromptFactory;
import tr.velzon.aiogretmen.config.KullaniciBaglami;
import tr.velzon.aiogretmen.repo.SohbetRepo;
import tr.velzon.aiogretmen.types.SohbetMesaji;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Öğretmenin sohbet davranışını gerçek modelle ölçer (Faz 26, ADR-0025 eki). Para harcar, bu yüzden yalnız
 * açıkça istenince koşar:
 * <pre>
 * DAVRANIS_EVAL=1 OPENROUTER_API_KEY=... [EVAL_TEKRAR=3] [EVAL_VAKA=canli-borsa,moral] [EVAL_ETIKET=once] \
 *   [APP_AI_MODEL_GUCLU=<model>] ./mvnw -Dtest=OgretmenDavranisEvalTest test
 * </pre>
 * Vakalar gerçek yoldan ({@link SohbetService}) geçer. Cevabı önce {@link DavranisDenetimi}, sonra hakem model
 * denetler. Hakem HIZLI yuvasındadır ve sabittir: ölçülen model değişse de ölçü değişmez.
 * Kalan vaka testi KIRMIZI YAPMAZ (model çıktısı gürültülüdür); sonuç
 * {@code target/davranis-eval/<etiket>-<model>.json} raporundadır. Prompt değişikliği önce/sonra iki koşuyla,
 * {@code EVAL_TEKRAR} en az 3 iken karşılaştırılır.
 */
@EnabledIfEnvironmentVariable(named = "DAVRANIS_EVAL", matches = "1")
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:davraniseval;DB_CLOSE_DELAY=-1",
        "app.hafiza-dir=target/davranis-eval/hafiza",
        "app.rapor-dir=target/davranis-eval/raporlar",
        "app.vektor-dosyasi=target/davranis-eval/vektor.json",
        "app.ai.model.hizli=${EVAL_HAKEM_MODEL:anthropic/claude-sonnet-4.6}"
})
class OgretmenDavranisEvalTest {

    static final String VAKALAR = "src/test/resources/eval/ogretmen-davranis.json";
    /** Hafta 2 Gün 3: ilk ADR. Sokratik vakalar bu günün konusuna dayanır. */
    static final int HAFTA = 2;
    static final int GUN = 3;
    /** Geçersiz anahtar, bitmiş kredi ya da biçim bozan hakem: kalan vakalar için boşuna para harcama. */
    static final int EN_COK_USTUSTE_OLCULEMEYEN = 3;

    record Vaka(String id, String mesaj, String olcut, List<String> yasak, List<Mesaj> gecmis) {
    }

    record Mesaj(String rol, String icerik) {
    }

    record HakemKarari(String gerekce, Boolean gecti) {
    }

    @Autowired
    SohbetService sohbetService;
    @Autowired
    SohbetRepo sohbetRepo;
    @Autowired
    OgretmenAiClient aiClient;
    @Autowired
    JsonCevapParser parser;

    @Value("${app.ai.model.guclu}")
    String model;
    @Value("${app.ai.model.hizli}")
    String hakemModel;
    @Value("${EVAL_TEKRAR:1}")
    int tekrar;
    @Value("${EVAL_VAKA:}")
    List<String> secilen;
    @Value("${EVAL_ETIKET:kosu}")
    String etiket;

    private final PromptFactory hakemPrompt = new PromptFactory(Path.of("src/test/resources/eval"));

    @Test
    void davranisiOlcer() throws Exception {
        ObjectMapper mapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
        List<Vaka> vakalar = List.of(mapper.readValue(Path.of(VAKALAR).toFile(), Vaka[].class)).stream()
                .filter(v -> secilen.isEmpty() || secilen.contains(v.id())).toList();
        assertThat(vakalar).extracting(Vaka::id).as("EVAL_VAKA içinde bilinmeyen id var").containsAll(secilen);

        assertThat(tekrar).as("EVAL_TEKRAR en az 1 olmalı").isPositive();

        List<Map<String, Object>> sonuclar = new ArrayList<>();
        int gecen = 0;
        int olculemeyen = 0;
        int ustUsteOlculemeyen = 0;
        kosu:
        for (Vaka v : vakalar) {
            for (int i = 1; i <= tekrar; i++) {
                String cevap = null;
                HakemKarari karar = null;
                String hata = null;
                try {
                    cevap = sor(v);
                    if (cevap == null) {
                        throw new IllegalStateException("öğretmenden cevap gelmedi");
                    }
                    karar = hakemeSor(v, cevap);
                } catch (RuntimeException e) { // tek sağlayıcı hatası parası ödenmiş koşuyu çöpe atmasın
                    hata = e.toString();
                }
                List<String> kusurlar = cevap == null ? List.of() : DavranisDenetimi.kusurlar(cevap, v.yasak());
                boolean olculdu = karar != null && karar.gecti() != null;
                boolean gecti = olculdu && karar.gecti() && kusurlar.isEmpty();
                gecen += gecti ? 1 : 0;
                olculemeyen += olculdu ? 0 : 1;
                ustUsteOlculemeyen = olculdu ? 0 : ustUsteOlculemeyen + 1;

                Map<String, Object> s = new LinkedHashMap<>();
                s.put("id", v.id());
                s.put("tur", i);
                s.put("gecti", gecti);
                s.put("kusurlar", kusurlar);
                s.put("hakem", karar);
                s.put("hata", hata);
                s.put("cevap", cevap);
                sonuclar.add(s);
                System.out.printf("EVAL %s %s#%d %s %s%n", gecti ? "GEÇTİ" : olculdu ? "KALDI" : "ÖLÇÜLEMEDİ", v.id(), i, kusurlar,
                        olculdu ? karar.gerekce() : hata != null ? hata : "hakem cevabı okunamadı");
                if (ustUsteOlculemeyen >= EN_COK_USTUSTE_OLCULEMEYEN) {
                    System.out.println("EVAL DURDU: art arda " + ustUsteOlculemeyen + " tur ölçülemedi");
                    break kosu;
                }
            }
        }

        Map<String, Object> rapor = new LinkedHashMap<>();
        rapor.put("model", model);
        rapor.put("hakem_model", hakemModel);
        rapor.put("tekrar", tekrar);
        rapor.put("gecen", gecen);
        rapor.put("olculemeyen", olculemeyen);
        rapor.put("toplam", sonuclar.size());
        rapor.put("sonuclar", sonuclar);
        Path dosya = Path.of("target/davranis-eval", (etiket + "-" + model).replaceAll("[^A-Za-z0-9.-]+", "_") + ".json");
        Files.createDirectories(dosya.getParent());
        Files.writeString(dosya, mapper.writeValueAsString(rapor));
        System.out.printf("EVAL TOPLAM %d/%d rapor=%s%n", gecen, sonuclar.size(), dosya.toAbsolutePath());
        assertThat(olculemeyen).as("ölçülemeyen tur sayısı (sağlayıcı hatası ya da okunamayan hakem cevabı)").isZero();
    }

    /** Her tur temiz geçmişle başlar; böylece vakalar birbirini ve hafıza güncelleme sayacını etkilemez. */
    private String sor(Vaka v) {
        sohbetRepo.deleteAll();
        for (Mesaj m : v.gecmis()) {
            sohbetRepo.save("USER".equals(m.rol())
                    ? SohbetMesaji.kullanici(KullaniciBaglami.YEREL, HAFTA, m.icerik())
                    : SohbetMesaji.asistan(KullaniciBaglami.YEREL, HAFTA, m.icerik()));
        }
        return sohbetService.mesajGonder(HAFTA, GUN, v.mesaj()).icerik();
    }

    /** Cevap, veri etiketini kapatıp hakeme talimat veremesin diye {@code <} kaçırılır. */
    private static String veri(String metin) {
        return metin.replace("<", "&lt;");
    }

    private HakemKarari hakemeSor(Vaka v, String cevap) {
        String istek = "<ogrenci_mesaji>\n" + veri(v.mesaj()) + "\n</ogrenci_mesaji>\n<ogretmen_cevabi>\n" + veri(cevap)
                + "\n</ogretmen_cevabi>";
        return parser.parse(aiClient.cagir(AiIstek.tekSeferlik(Islem.DEGERLENDIRME, ModelTuru.HIZLI,
                hakemPrompt.doldur("hakem", Map.of("olcut", v.olcut())), istek, 400)).metin(), HakemKarari.class)
                .orElse(null);
    }
}
