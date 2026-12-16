package tr.velzon.aiogretmen.mcp;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.modelcontextprotocol.spec.McpSchema.CallToolResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.TransientDataAccessException;
import tr.velzon.aiogretmen.types.BulunamadiException;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * MCP araçlarının kategorili hata sözleşmesi (içerik: {@code content/kaynaklar/mcp-adapter.md} §7 tablosu).
 *
 * <p>Uygulama hatası protokol hatası olarak değil, normal araç sonucunun içinde {@code isError: true} ile döner.
 * Metin içeriği bir JSON nesnesidir: {@code error_category}, {@code retryable}, {@code mesaj},
 * {@code sonraki_adim}. Böylece istemcideki model tahmin etmez: düzeltip yeniden mi denesin, sorsun mu, dursun mu?
 *
 * <p>Yeniden deneme kuralı: geçici altyapı hatasında ({@link TransientDataAccessException}) araç okuma ya da
 * idempotent yazmaysa İÇERİDE bir kez yeniden denenir (model ilk başarısız denemeyi görmez). İdempotent olmayan
 * yazmada yeniden deneme YOKTUR ve doğrulama dışı her hata {@code belirsiz_yazma} sayılır: kayıt yapılmış olabilir,
 * körlemesine tekrar mükerrer kayıt üretir.
 */
final class McpHata {

    private static final Logger log = LoggerFactory.getLogger(McpHata.class);
    private static final ObjectMapper OM = new ObjectMapper();

    private McpHata() {
    }

    /** Aracın yan etki türü: yeniden denemenin güvenli olup olmadığına bu karar verir (ipucu değil, sözleşme). */
    enum AracTuru {
        OKUMA, IDEMPOTENT_YAZMA, YAZMA;

        boolean yenidenDenemeGuvenli() {
            return this != YAZMA;
        }
    }

    enum Kategori {
        GECERSIZ_ARGUMAN("gecersiz_arguman", false),
        BULUNAMADI("bulunamadi", false),
        GECICI_ALTYAPI("gecici_altyapi", true),
        BELIRSIZ_YAZMA("belirsiz_yazma", false),
        SUNUCU_HATASI("sunucu_hatasi", false);

        final String kod;
        final boolean yenidenDenenebilir;

        Kategori(String kod, boolean yenidenDenenebilir) {
            this.kod = kod;
            this.yenidenDenenebilir = yenidenDenenebilir;
        }
    }

    /**
     * Araç gövdesini sözleşmeye göre çalıştırır.
     *
     * @param kurtarma bulunamadı/geçersiz argümanda modele gösterilecek kurtarma yolu (ör. hangi araçla
     *                 geçerli değerleri öğrenir)
     * @param belirsizKontrol belirsiz yazmada sonucu doğrulamanın yolu (yalnız {@link AracTuru#YAZMA})
     */
    static CallToolResult calistir(String arac, AracTuru tur, String kurtarma, String belirsizKontrol,
                                   Supplier<CallToolResult> govde) {
        try {
            try {
                return govde.get();
            } catch (TransientDataAccessException ilk) {
                if (!tur.yenidenDenemeGuvenli()) {
                    throw ilk;
                }
                log.info("MCP aracı {} geçici hata ({}), bir kez yeniden deneniyor", arac, ilk.getClass().getSimpleName());
                return govde.get();
            }
        } catch (BulunamadiException e) {
            return sonuc(Kategori.BULUNAMADI, e.getMessage(), kurtarma);
        } catch (IllegalArgumentException e) {
            // doğrulama: yazmadan ÖNCE atılır, yazma aracında da yan etki yoktur
            return sonuc(Kategori.GECERSIZ_ARGUMAN, "Geçersiz argüman: " + e.getMessage(), kurtarma);
        } catch (TransientDataAccessException e) {
            log.warn("MCP aracı {} geçici hata: {}", arac, e.getClass().getSimpleName());
            if (tur == AracTuru.YAZMA) {
                return belirsizYazma(belirsizKontrol);
            }
            return sonuc(Kategori.GECICI_ALTYAPI, "Veritabanı geçici olarak yanıt vermedi.",
                    "Biraz bekleyip aynı çağrıyı bir kez daha yap.");
        } catch (RuntimeException e) {
            log.error("MCP aracı {} beklenmeyen hata", arac, e);
            if (tur == AracTuru.YAZMA) {
                return belirsizYazma(belirsizKontrol);
            }
            // iç ayrıntı (istisna mesajı, bağlantı adresi) istemciye sızmaz
            return sonuc(Kategori.SUNUCU_HATASI, "Sunucuda beklenmeyen bir hata oluştu.",
                    "Aynı çağrıyı tekrarlama; durumu kullanıcıya bildir.");
        }
    }

    private static CallToolResult belirsizYazma(String kontrol) {
        return sonuc(Kategori.BELIRSIZ_YAZMA, "Kayıt sırasında hata oluştu; kayıt yapılmış da olabilir, yapılmamış da.",
                "Otomatik yeniden deneme yapma (mükerrer kayıt riski). " + kontrol);
    }

    static CallToolResult sonuc(Kategori kategori, String mesaj, String sonrakiAdim) {
        Map<String, Object> govde = new LinkedHashMap<>();
        govde.put("error_category", kategori.kod);
        govde.put("retryable", kategori.yenidenDenenebilir);
        govde.put("mesaj", mesaj == null ? "" : mesaj);
        govde.put("sonraki_adim", sonrakiAdim == null ? "" : sonrakiAdim);
        String metin;
        try {
            metin = OM.writeValueAsString(govde);
        } catch (JsonProcessingException e) {
            metin = "{\"error_category\":\"sunucu_hatasi\",\"retryable\":false}"; // Map<String,String|Boolean> için olmaz
        }
        return CallToolResult.builder().addTextContent(metin).isError(true).build();
    }
}
