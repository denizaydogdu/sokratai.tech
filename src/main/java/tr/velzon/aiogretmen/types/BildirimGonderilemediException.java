package tr.velzon.aiogretmen.types;

/**
 * Hata bildirimi e-postası gönderilemedi (ADR-0023): SMTP kapalı, kimlik reddedildi, zaman aşımı… → HTTP 503.
 * Mesaj kullanıcıya yöneliktir ve sabittir; teşhis (istisna zinciri) yalnız logdadır, ziyaretçinin metni loglanmaz.
 */
public class BildirimGonderilemediException extends RuntimeException {

    public static final String MESAJ = "Bildirim şu an gönderilemedi, biraz sonra yeniden dene.";

    public BildirimGonderilemediException() {
        super(MESAJ);
    }
}
