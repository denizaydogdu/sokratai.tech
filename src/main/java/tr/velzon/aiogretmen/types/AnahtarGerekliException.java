package tr.velzon.aiogretmen.types;

/**
 * Sitede AI ziyaretçinin kendi OpenRouter anahtarını ({@code X-OpenRouter-Anahtar}) ister; başlık yoksa
 * fırlatılır → HTTP 400 {@code neden=ANAHTAR_GEREKLI} (Faz 10, ADR-0017; Faz 19 değerlendirme, ADR-0022).
 * Sunucu anahtarına düşülmez; mesaj sabittir, anahtar içermez.
 */
public class AnahtarGerekliException extends RuntimeException {

    public AnahtarGerekliException() {
        super("AI öğretmenle sohbet için kendi OpenRouter anahtarını eklemelisin.");
    }

    /** @param mesaj kullanıcıya gösterilecek sabit Türkçe metin (anahtar İÇERMEZ) */
    public AnahtarGerekliException(String mesaj) {
        super(mesaj);
    }
}
