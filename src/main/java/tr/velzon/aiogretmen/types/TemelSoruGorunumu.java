package tr.velzon.aiogretmen.types;

import java.util.List;

/**
 * Yazılım Temelleri sorusu (Faz 25.6): kök, dört şık, doğru şık, açıklama ve şık notları, hepsi güvenli HTML. Doğru
 * cevap BİLEREK istemciye gider: bu ders herkese açık bir çalışma kaynağıdır, JS'siz sayfası da cevabı aynı sayfada
 * verir (ADR-0026); cevap kaydı ve AI açıklaması yoktur. {@code notlarHtml[i]} boşsa şıkkın notu yoktur.
 */
public record TemelSoruGorunumu(String id, String zorluk, String soruHtml, List<String> siklarHtml, int dogruIndex,
                                String aciklamaHtml, List<String> notlarHtml) {

    public TemelSoruGorunumu {
        siklarHtml = List.copyOf(siklarHtml);
        notlarHtml = List.copyOf(notlarHtml);
    }
}
