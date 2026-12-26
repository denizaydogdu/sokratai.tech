package tr.velzon.aiogretmen.service;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Öğretmen cevabının hakem model GEREKTİRMEYEN, makinece ölçülebilir kusurları (Faz 26).
 * Kurallar {@code prompts/sistem-kimlik.st} ve {@code prompts/sokratik-sohbet.st}'den gelir.
 */
final class DavranisDenetimi {

    static final char UZUN_CIZGI = 0x2014;

    private static final Pattern KOD_BLOGU = Pattern.compile("(?s)```.*?(```|$)");
    private static final Pattern SATIR_ICI_KOD = Pattern.compile("`[^`\\n]*`");
    private static final Pattern ALINTI = Pattern.compile("\"[^\"\n]*\"|“[^”\n]*”");
    private static final Pattern SORU = Pattern.compile("\\?+");

    private DavranisDenetimi() {
    }

    /** @param yasak vakaya özgü, cevapta geçmemesi gereken düzenli ifadeler */
    static List<String> kusurlar(String cevap, List<String> yasak) {
        if (cevap == null || cevap.isBlank()) {
            return List.of("boş cevap");
        }
        List<String> kusurlar = new ArrayList<>();
        if (cevap.indexOf(UZUN_CIZGI) >= 0) {
            kusurlar.add("uzun çizgi");
        }
        long soru = soruSayisi(cevap);
        if (soru > 1) {
            kusurlar.add("birden çok soru: " + soru);
        }
        for (String desen : yasak) {
            if (Pattern.compile(desen).matcher(cevap).find()) {
                kusurlar.add("yasak desen: " + desen);
            }
        }
        return kusurlar;
    }

    /** Kod bloğundaki, satır içi koddaki ve tırnak içindeki soru işaretleri öğrenciye sorulmuş soru sayılmaz. */
    static long soruSayisi(String cevap) {
        String metin = KOD_BLOGU.matcher(cevap).replaceAll(" ");
        metin = SATIR_ICI_KOD.matcher(metin).replaceAll(" ");
        metin = ALINTI.matcher(metin).replaceAll(" ");
        return SORU.matcher(metin).results().count();
    }
}
