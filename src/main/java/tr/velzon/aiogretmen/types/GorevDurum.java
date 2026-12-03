package tr.velzon.aiogretmen.types;

/** {@code ornek}: görevin isteğe bağlı örnek cevabı (satırlar "\n" ile birleşik, yoksa ""). */
public record GorevDurum(int index, String metin, boolean tamamlandi, String ornek) {
}
