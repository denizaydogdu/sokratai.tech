package tr.velzon.aiogretmen.types;

/**
 * Ön yüze giden tek alıştırma (Faz 19). {@code ...Html} alanları sunucuda güvenli HTML'e çizilmiştir.
 *
 * @param kotuOrnek bilerek HAM metin: öğrencinin göreceği "kötü prompt" örneği; ön yüz {@code textContent} ile basar
 */
public record AtolyeAlistirmaGorunumu(String id, String teknik, String kotuOrnek, boolean aiDegerlendir,
                                      String gorevHtml, String ipucuHtml, String idealCozumHtml, String nedenHtml) {
}
