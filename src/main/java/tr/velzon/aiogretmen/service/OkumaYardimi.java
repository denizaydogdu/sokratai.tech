package tr.velzon.aiogretmen.service;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Okuma yardımları (Faz 17.4): başlık kimliği (içindekiler bağlantısının hedefi) ve tahmini okuma süresi.
 * Durumsuz, saf işlevler; herkese açık kaynak sayfası ve uygulamadaki okuma paneli aynı sonucu üretir.
 */
public final class OkumaYardimi {

    /** Dakikada okunan kelime (Türkçe düz metin için yaygın ortalama). */
    static final int DAKIKADA_KELIME = 200;
    private static final int KIMLIK_SINIRI = 60;
    private static final Locale TR = Locale.forLanguageTag("tr");
    private static final Pattern BIRLESIK_ISARET = Pattern.compile("\\p{M}+");
    private static final Pattern AYRAC = Pattern.compile("[^a-z0-9]+");
    /** Çitli kod bloğu (```svg diyagramları dahil): okunan metin sayılmaz. */
    private static final Pattern CIT = Pattern.compile("^ {0,3}(`{3,}|~{3,})[^\\n]*\\n.*?(^ {0,3}\\1[`~]*[ \\t]*$|\\z)",
            Pattern.DOTALL | Pattern.MULTILINE);
    private static final Pattern HTML_YORUMU = Pattern.compile("<!--.*?-->", Pattern.DOTALL);
    private static final Pattern BAGLANTI_ADRESI = Pattern.compile("\\]\\([^)\\s]*\\)");
    private static final Pattern KELIME = Pattern.compile("[\\p{L}\\p{N}]+(?:['’.\\-][\\p{L}\\p{N}]+)*");

    private OkumaYardimi() {
    }

    /**
     * Başlık metninden kararlı, URL'de güvenli kimlik: Türkçe küçük harf (İ → i, I → ı), işaretler sadeleşir
     * (ç → c, ğ → g, ı → i, ö → o, ş → s, ü → u, â → a), harf/rakam dışı her dizi tek tire olur. En çok 60 karakter;
     * boş kalırsa {@code bolum}. Benzersizlik çağıranın işidir ({@link MarkdownCizici}).
     */
    public static String kimlik(String metin) {
        if (metin == null) {
            return "bolum";
        }
        String s = metin.toLowerCase(TR).replace('ı', 'i');
        s = BIRLESIK_ISARET.matcher(Normalizer.normalize(s, Normalizer.Form.NFD)).replaceAll("");
        s = AYRAC.matcher(s).replaceAll("-");
        s = trimTire(s);
        if (s.length() > KIMLIK_SINIRI) {
            s = s.substring(0, KIMLIK_SINIRI);
            int son = s.lastIndexOf('-');
            if (son > KIMLIK_SINIRI / 2) {
                s = s.substring(0, son); // kelime ortasında kesme
            }
            s = trimTire(s);
        }
        return s.isEmpty() ? "bolum" : s;
    }

    /**
     * Markdown metnin tahmini okuma süresi (dakika, en az 1, yukarı yuvarlanır): çitli kod blokları (```svg
     * diyagramları dahil), HTML yorumları ve bağlantı adresleri sayılmaz; tablo/işaret karakterleri kelime değildir.
     */
    public static int dakika(String md) {
        if (md == null || md.isBlank()) {
            return 1;
        }
        String s = CIT.matcher(md).replaceAll(" ");
        s = HTML_YORUMU.matcher(s).replaceAll(" ");
        s = BAGLANTI_ADRESI.matcher(s).replaceAll("] ");
        long kelime = KELIME.matcher(s).results().count();
        return (int) Math.max(1, (kelime + DAKIKADA_KELIME - 1) / DAKIKADA_KELIME);
    }

    private static String trimTire(String s) {
        int b = 0;
        int e = s.length();
        while (b < e && s.charAt(b) == '-') {
            b++;
        }
        while (e > b && s.charAt(e - 1) == '-') {
            e--;
        }
        return s.substring(b, e);
    }
}
