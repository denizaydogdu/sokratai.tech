package tr.velzon.aiogretmen.types;

/** Yazılım Temelleri konusu, gövdesiz (sol menü ve konu kartının başlığı); {@code kademe} Türkçe etikettir. */
public record TemelKonuOzeti(String slug, String baslik, String kademe, int sira, int soruSayisi) {
}
