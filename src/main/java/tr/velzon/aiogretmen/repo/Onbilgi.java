package tr.velzon.aiogretmen.repo;

import java.util.HashMap;
import java.util.Map;

/**
 * Basit frontmatter ayırıcı ({@link KaynakRepo}, {@link SayfaRepo}): dosya {@code ---} ile başlıyorsa ilk
 * {@code \n---}'e kadar olan {@code anahtar: "değer"} satırları okunur, gövde kırpılarak geri kalanıdır.
 * Çift tırnaklı değerin tırnakları atılır. Frontmatter yoksa gövde dosyanın tamamıdır.
 */
final class Onbilgi {

    record Ayrik(Map<String, String> alanlar, String govde) {
    }

    private Onbilgi() {
    }

    static Ayrik ayir(String icerik) {
        Map<String, String> fm = new HashMap<>();
        String govde = icerik;
        if (icerik.startsWith("---")) {
            int kapanis = icerik.indexOf("\n---", 3);
            if (kapanis > 0) {
                for (String satir : icerik.substring(3, kapanis).split("\n")) {
                    int ayrac = satir.indexOf(':');
                    if (ayrac > 0) {
                        String deger = satir.substring(ayrac + 1).strip();
                        if (deger.length() >= 2 && deger.startsWith("\"") && deger.endsWith("\"")) {
                            deger = deger.substring(1, deger.length() - 1);
                        }
                        fm.put(satir.substring(0, ayrac).strip(), deger);
                    }
                }
                govde = icerik.substring(kapanis + 4).strip();
            }
        }
        return new Ayrik(Map.copyOf(fm), govde);
    }
}
