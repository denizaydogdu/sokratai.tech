package tr.velzon.aiogretmen.types;

import java.util.Optional;

/**
 * "Hata bildir" formundaki "Nerede?" seçenekleri (ADR-0023). Sabit izin listesi: e-posta konusuna yalnız buradaki
 * {@link #ad()} girer, istemcinin gönderdiği metin konuya hiç girmez (başlık enjeksiyonu yok).
 */
public enum HataBolumu {
    DERS("ders", "Ders metni"),
    GOREV("gorev", "Görev"),
    QUIZ("quiz", "Quiz"),
    KAYNAK("kaynak", "Kaynak metni"),
    ATOLYE("atolye", "Prompt Atölyesi"),
    KUTUPHANE("kutuphane", "Mimarın Kütüphanesi"),
    TEMELLER("temeller", "Yazılım Temelleri"),
    ARAYUZ("arayuz", "Arayüz ya da teknik sorun"),
    DIGER("diger", "Diğer");

    private final String kod;
    private final String ad;

    HataBolumu(String kod, String ad) {
        this.kod = kod;
        this.ad = ad;
    }

    /** İstemcinin gönderdiği kararlı kod (ör. {@code ders}). */
    public String kod() {
        return kod;
    }

    /** Türkçe görünen ad (e-posta konusu ve gövdesi). */
    public String ad() {
        return ad;
    }

    /** @return koda karşılık gelen bölüm; bilinmeyen ya da {@code null} kod için boş. Büyük-küçük harf duyarlı. */
    public static Optional<HataBolumu> kodla(String kod) {
        if (kod == null) {
            return Optional.empty();
        }
        for (HataBolumu b : values()) {
            if (b.kod.equals(kod)) {
                return Optional.of(b);
            }
        }
        return Optional.empty();
    }
}
