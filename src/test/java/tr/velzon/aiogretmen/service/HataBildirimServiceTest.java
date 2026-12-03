package tr.velzon.aiogretmen.service;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mock.env.MockEnvironment;
import tr.velzon.aiogretmen.config.HataBildirAyarlari;
import tr.velzon.aiogretmen.types.BildirimGonderilemediException;
import tr.velzon.aiogretmen.types.BulunamadiException;
import tr.velzon.aiogretmen.types.HizSiniriAsildiException;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/** "Hata bildir" servisi (ADR-0023): doğrulama, e-posta içeriği, gizlilik, bal küpü, günlük sınır, SMTP hatası. */
class HataBildirimServiceTest {

    private static final Instant ZAMAN = Instant.parse("2026-12-03T10:15:30.123Z");
    private static final String METIN = "Hafta 3 Gün 2'deki ikinci paragrafta komutun adı yanlış yazılmış.";

    private final JavaMailSender gonderici = mock(JavaMailSender.class);

    private static MockEnvironment smtpOrtami() {
        return new MockEnvironment()
                .withProperty("spring.mail.host", "smtp.ornek.test")
                .withProperty("spring.mail.username", "bildirim@ornek.test")
                .withProperty("spring.mail.password", "deneme");
    }

    private static ObjectProvider<JavaMailSender> saglayici(JavaMailSender g) {
        DefaultListableBeanFactory fabrika = new DefaultListableBeanFactory();
        if (g != null) {
            fabrika.registerSingleton("mailSender", g);
        }
        return fabrika.getBeanProvider(JavaMailSender.class);
    }

    private HataBildirimService servis(MockEnvironment ortam, JavaMailSender g, int gunluk) {
        return new HataBildirimService(saglayici(g), ortam, new HataBildirAyarlari(null, null, gunluk),
                Clock.fixed(ZAMAN, ZoneOffset.UTC));
    }

    private HataBildirimService servis() {
        return servis(smtpOrtami(), gonderici, 50);
    }

    private SimpleMailMessage giden() {
        ArgumentCaptor<SimpleMailMessage> yakala = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(gonderici).send(yakala.capture());
        return yakala.getValue();
    }

    // ---------- açık / kapalı ----------

    @Test
    void smtpAyarlariTamsaEtkin() {
        assertThat(servis().etkin()).isTrue();
    }

    @Test
    void sifreYoksaKapaliVe404() {
        MockEnvironment ortam = new MockEnvironment()
                .withProperty("spring.mail.host", "smtp.ornek.test")
                .withProperty("spring.mail.username", "bildirim@ornek.test")
                .withProperty("spring.mail.password", "  ");
        HataBildirimService s = servis(ortam, gonderici, 50);
        assertThat(s.etkin()).isFalse();
        assertThatThrownBy(() -> s.bildir("ders", "/", METIN, ""))
                .isInstanceOf(BulunamadiException.class);
        verify(gonderici, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void gondericiKurulmamissaKapali() {
        HataBildirimService s = servis(smtpOrtami(), null, 50);
        assertThat(s.etkin()).isFalse();
        assertThatThrownBy(() -> s.bildir("ders", "/", METIN, "")).isInstanceOf(BulunamadiException.class);
    }

    // ---------- e-posta içeriği ----------

    @Test
    void epostaDuzMetinSabitKonuVeGerekliAlanlar() {
        servis().bildir("ders", "/?hafta=3&gun=2", "  " + METIN + "\n", null);
        SimpleMailMessage e = giden();
        assertThat(e.getSubject()).isEqualTo("[SokratAI] Hata bildirimi: Ders metni");
        assertThat(e.getTo()).containsExactly("info@velzon.tr");
        assertThat(e.getFrom()).isEqualTo("SokratAI <info@velzon.tr>");
        assertThat(e.getText())
                .contains("Bölüm: Ders metni (ders)")
                .contains("Sayfa: /?hafta=3&gun=2")
                .contains("Zaman (UTC): 2026-12-03T10:15:30Z")
                .endsWith("Bildirim:\n" + METIN + "\n");
    }

    @Test
    void ayarlananAliciVeGonderenKullanilir() {
        HataBildirimService s = new HataBildirimService(saglayici(gonderici), smtpOrtami(),
                new HataBildirAyarlari("destek@ornek.test", "Site <bildirim@ornek.test>", 50),
                Clock.fixed(ZAMAN, ZoneOffset.UTC));
        s.bildir("arayuz", "/", METIN, "");
        SimpleMailMessage e = giden();
        assertThat(e.getTo()).containsExactly("destek@ornek.test");
        assertThat(e.getFrom()).isEqualTo("Site <bildirim@ornek.test>");
        assertThat(e.getSubject()).isEqualTo("[SokratAI] Hata bildirimi: Arayüz ya da teknik sorun");
    }

    /** Gizlilik: gövdede yalnız bölüm, sayfa, zaman ve metin satırları; kimlik/IP/çerez/tarayıcı alanı yok. */
    @Test
    void ziyaretciKimligiIpVeTarayiciBilgisiYok() {
        servis().bildir("gorev", "/?hafta=1&gun=1", METIN, "");
        String govde = giden().getText();
        String ust = govde.substring(0, govde.indexOf("\n\nBildirim:\n"));
        assertThat(ust.lines().map(l -> l.substring(0, l.indexOf(':'))).toList())
                .containsExactly("Bölüm", "Sayfa", "Zaman (UTC)");
        assertThat(govde).isEqualTo("Bölüm: Görev (gorev)\nSayfa: /?hafta=1&gun=1\nZaman (UTC): 2026-12-03T10:15:30Z\n"
                + "\nBildirim:\n" + METIN + "\n");
    }

    /** Sayfa yalnız gövdeye girer; içindeki satır sonu (başlık/gövde enjeksiyonu denemesi) tek satıra iner. */
    @Test
    void sayfadakiSatirSonuAtilir() {
        servis().bildir("kaynak", "/?hafta=1\r\nBcc: kotu@ornek.test\n\nSahte", METIN, "");
        SimpleMailMessage e = giden();
        assertThat(e.getText()).contains("Sayfa: /?hafta=1 Bcc: kotu@ornek.test Sahte\n");
        assertThat(e.getBcc()).isNull();
        assertThat(e.getSubject()).doesNotContain("\n").doesNotContain("\r");
    }

    // ---------- doğrulama ----------

    @Test
    void bilinmeyenBolum400() {
        HataBildirimService s = servis();
        for (String kod : new String[]{null, "", "DERS", "ders\r\nBcc: x", "baska"}) {
            assertThatThrownBy(() -> s.bildir(kod, "/", METIN, "")).isInstanceOf(IllegalArgumentException.class);
        }
        verify(gonderici, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void sayfaKurallari() {
        HataBildirimService s = servis();
        assertThatThrownBy(() -> s.bildir("ders", null, METIN, "")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> s.bildir("ders", "https://kotu.test/", METIN, ""))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> s.bildir("ders", "/" + "a".repeat(300), METIN, ""))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("çok uzun");
        s.bildir("ders", "/" + "a".repeat(299), METIN, "");
        verify(gonderici, times(1)).send(any(SimpleMailMessage.class));
    }

    @Test
    void metinUzunlukSinirlariKirpmadanSonra() {
        HataBildirimService s = servis();
        assertThatThrownBy(() -> s.bildir("ders", "/", null, "")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> s.bildir("ders", "/", "   kısa    ", ""))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("en az 10 karakter");
        assertThatThrownBy(() -> s.bildir("ders", "/", "x".repeat(2001), ""))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("çok uzun");
        s.bildir("ders", "/", "  " + "x".repeat(10) + "  ", "");
        s.bildir("ders", "/", "x".repeat(2000), "");
        verify(gonderici, times(2)).send(any(SimpleMailMessage.class));
    }

    // ---------- bal küpü, günlük sınır, SMTP hatası ----------

    @Test
    void balKupuDoluysaGonderilmezVeSinirdanDusulmez() {
        HataBildirimService s = servis(smtpOrtami(), gonderici, 1);
        s.bildir("ders", "/", METIN, "https://spam.test");
        verify(gonderici, never()).send(any(SimpleMailMessage.class));
        s.bildir("ders", "/", METIN, ""); // tek hak bal küpüne harcanmadı
        verify(gonderici, times(1)).send(any(SimpleMailMessage.class));
    }

    @Test
    void gunlukUstSinirDolunca429TurkceMesaj() {
        HataBildirimService s = servis(smtpOrtami(), gonderici, 2);
        s.bildir("ders", "/", METIN, "");
        s.bildir("quiz", "/", METIN, "");
        assertThatThrownBy(() -> s.bildir("diger", "/", METIN, ""))
                .isInstanceOf(HizSiniriAsildiException.class)
                .hasMessage(HataBildirimService.GUNLUK_SINIR_MESAJI)
                .satisfies(h -> assertThat(((HizSiniriAsildiException) h).beklemeSaniye()).isEqualTo(86_400));
        verify(gonderici, times(2)).send(any(SimpleMailMessage.class));
    }

    @Test
    void smtpHatasi503eCevrilir() {
        doThrow(new MailSendException("535 kimlik reddedildi")).when(gonderici).send(any(SimpleMailMessage.class));
        assertThatThrownBy(() -> servis().bildir("ders", "/", METIN, ""))
                .isInstanceOf(BildirimGonderilemediException.class)
                .hasMessage("Bildirim şu an gönderilemedi, biraz sonra yeniden dene.");
    }
}
