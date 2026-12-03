package tr.velzon.aiogretmen.config;

import jakarta.mail.internet.AddressException;
import jakarta.mail.internet.InternetAddress;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * "Hata bildir" ayarları (ADR-0023): {@code app.hata-bildir.*}; ortamda {@code APP_HATA_BILDIR_*}.
 * SMTP bağlantısı ayrıca Spring'in standart {@code spring.mail.*} ayarlarıdır (ortamda {@code SPRING_MAIL_HOST},
 * {@code SPRING_MAIL_USERNAME}, {@code SPRING_MAIL_PASSWORD}, {@code SPRING_MAIL_PORT}); üçü de doluysa özellik açılır.
 *
 * <p>Varsayılanların TEK kaynağı bu sınıftır: {@code application-site.yml} placeholder'ları
 * ({@code ${APP_HATA_BILDIR_ALICI:}}) ortam değişkeni yoksa boş verir, boş değer burada varsayılana döner.
 * Biçim dışı adres açılışı durdurur (fail-fast): yanlış yazılmış alıcıya giden bildirimler sessizce kaybolmasın.
 *
 * @param alici          bildirimin gideceği adres (varsayılan {@value #VARSAYILAN_ALICI})
 * @param gonderen       {@code From} başlığı (varsayılan {@value #VARSAYILAN_GONDEREN}); SMTP hesabının adresi ya da
 *                       takma adı olmalı (Google Workspace başka adresi reddeder ya da yeniden yazar)
 * @param gunlukUstSinir tüm site için 24 saatte gönderilecek en çok bildirim (ortak posta kotasını korur;
 *                       varsayılan {@value #VARSAYILAN_GUNLUK_UST_SINIR}, en az 1)
 */
@ConfigurationProperties(prefix = "app.hata-bildir")
public record HataBildirAyarlari(String alici, String gonderen, Integer gunlukUstSinir) {

    public static final String VARSAYILAN_ALICI = "info@velzon.tr";
    public static final String VARSAYILAN_GONDEREN = "SokratAI <info@velzon.tr>";
    public static final int VARSAYILAN_GUNLUK_UST_SINIR = 50;

    public HataBildirAyarlari {
        alici = bosIseVarsayilan(alici, VARSAYILAN_ALICI);
        gonderen = bosIseVarsayilan(gonderen, VARSAYILAN_GONDEREN);
        gunlukUstSinir = gunlukUstSinir == null ? VARSAYILAN_GUNLUK_UST_SINIR : gunlukUstSinir;
        if (gunlukUstSinir < 1) {
            throw new IllegalArgumentException("app.hata-bildir.gunluk-ust-sinir en az 1 olmalı");
        }
        adresDogrula("app.hata-bildir.alici", alici);
        adresDogrula("app.hata-bildir.gonderen", gonderen);
    }

    private static String bosIseVarsayilan(String deger, String varsayilan) {
        return deger == null || deger.isBlank() ? varsayilan : deger.strip();
    }

    /** Tek adres, sıkı RFC 822 çözümlemesi; CR/LF ya da virgülle ikinci adres eklenemez. */
    private static void adresDogrula(String ad, String deger) {
        try {
            InternetAddress[] adresler = InternetAddress.parse(deger, true);
            if (adresler.length != 1 || deger.indexOf('\r') >= 0 || deger.indexOf('\n') >= 0) {
                throw new IllegalArgumentException(ad + " tek bir e-posta adresi olmalı");
            }
            adresler[0].validate();
        } catch (AddressException e) {
            throw new IllegalArgumentException(ad + " geçerli bir e-posta adresi değil", e);
        }
    }
}
