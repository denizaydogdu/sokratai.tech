package tr.velzon.aiogretmen.types;

import java.util.List;

/**
 * Bir ders günü. {@code gorevOrnekleri} görevlerle aynı boyda ve aynı sıradadır: i. eleman i. görevin
 * isteğe bağlı örnek cevabıdır (satırlar "\n" ile birleşik, yoksa ""). Örnekler yalnız uygulamanın yazma
 * ekranında gösterilir; JS'siz açık sayfalara, llms metinlerine ve AI'a gitmez.
 */
public record Gun(int hafta, int gun, String baslik, String ders, List<String> gorevler,
                  List<String> gorevOrnekleri) {

    public Gun {
        if (gorevOrnekleri.size() != gorevler.size()) {
            throw new IllegalArgumentException("gorevOrnekleri görev sayısıyla aynı boyda olmalı");
        }
    }

    /** i. görevin örnek cevabı; yoksa "". */
    public String gorevOrnegi(int i) {
        return gorevOrnekleri.get(i);
    }
}
