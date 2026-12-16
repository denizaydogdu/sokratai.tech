package tr.velzon.aiogretmen.service;

import tr.velzon.aiogretmen.types.UretilenQuiz.Soru;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * AI'ın ürettiği quiz sorusu için deterministik kalite denetimi (borç #3, ADR-0003 "kalite izlenmeli").
 * Ölçülebilen kusurlar burada yakalanır; kusurlu soru öğrenciye gitmez, kusur sayıları günlüğe yazılır
 * ve {@code QuizModelKarsilastirmaTest} (isteğe bağlı, anahtarla) iki modeli aynı ölçütle karşılaştırır.
 * Ölçemediği şey: çeldiricinin "makul" olması, doğru cevabın gerçekten doğru olması. Onu insan gözü denetler.
 */
final class QuizKaliteDenetimi {

    private static final Locale TR = Locale.forLanguageTag("tr");

    private QuizKaliteDenetimi() {
    }

    enum Kusur {
        BOS_SORU, SECENEK_SAYISI, BOS_SECENEK, TEKRARLANAN_SECENEK, GECERSIZ_DOGRU_INDEX, ACIKLAMA_YOK,
        STATIK_SORU_TEKRARI, UZUN_CIZGI
    }

    static Set<Kusur> kusurlar(Soru s, List<String> statikSorular) {
        Set<Kusur> k = EnumSet.noneOf(Kusur.class);
        if (bos(s.soru())) {
            k.add(Kusur.BOS_SORU);
        }
        List<String> secenekler = s.secenekler() == null ? List.of() : s.secenekler();
        if (secenekler.size() != 4) {
            k.add(Kusur.SECENEK_SAYISI);
        }
        Set<String> gorulen = new HashSet<>();
        for (String secenek : secenekler) {
            if (bos(secenek)) {
                k.add(Kusur.BOS_SECENEK);
            } else if (!gorulen.add(normal(secenek))) {
                k.add(Kusur.TEKRARLANAN_SECENEK);
            }
        }
        if (s.dogruIndex() == null || s.dogruIndex() < 0 || s.dogruIndex() >= secenekler.size()
                || s.dogruIndex() >= 4) {
            k.add(Kusur.GECERSIZ_DOGRU_INDEX);
        }
        if (bos(s.aciklama())) {
            k.add(Kusur.ACIKLAMA_YOK);
        }
        if (!bos(s.soru()) && statikSorular.stream().anyMatch(st -> normal(st).equals(normal(s.soru())))) {
            k.add(Kusur.STATIK_SORU_TEKRARI);
        }
        String tum = String.join(" ", s.soru() == null ? "" : s.soru(), String.join(" ", secenekler),
                s.aciklama() == null ? "" : s.aciklama());
        if (tum.indexOf('—') >= 0) {
            k.add(Kusur.UZUN_CIZGI);
        }
        return k;
    }

    private static boolean bos(String s) {
        return s == null || s.isBlank();
    }

    /** Karşılaştırma için: Türkçe küçük harf, noktalama ve boşluk farkı yok sayılır. */
    private static String normal(String s) {
        return s.toLowerCase(TR).replaceAll("[\\p{Punct}\\s]+", " ").strip();
    }
}
