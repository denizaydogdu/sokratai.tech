package tr.velzon.aiogretmen.types;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;

/**
 * Kullanıcının değerlendirilmek üzere gönderdiği özet/cevap/iş (brief §6 gonderim).
 * {@code kullaniciId} izolasyon anahtarıdır (Faz 2a-3, ADR-0008).
 *
 * @param gorevIndex Faz 19 (ADR-0022): sitede "Yaz" görevine bağlı cevapta görevin indeksi (görev başına tek satır);
 *                   yereldeki serbest gönderimlerde ve eski satırlarda {@code null}
 * @param surum      Faz 19: görev cevabının metin sürümü (ilk kayıt 1, her yeni metin +1; koşullu değerlendirme
 *                   yazımı bununla eşleşir); {@code tarih} yalnız gösterim içindir. Görevsiz satırlarda {@code null}
 */
@Table("GONDERIM")
public record Gonderim(@Id Long id, String kullaniciId, int hafta, Integer gun, String tur,
                       String icerik, String degerlendirmeJson, Integer puan, Instant tarih, Integer gorevIndex,
                       Long surum) {

    /** Görevden bağımsız gönderim (yerel {@code /api/degerlendir}). */
    public static Gonderim yeni(String kullaniciId, int hafta, Integer gun, String tur, String icerik) {
        return new Gonderim(null, kullaniciId, hafta, gun, tur, icerik, null, null, Instant.now(), null, null);
    }

    /** Belirli bir görevin cevabının İLK kaydı (Faz 19): sürüm 1. */
    public static Gonderim gorevCevabi(String kullaniciId, int hafta, int gun, int gorevIndex, String tur,
                                       String icerik) {
        return new Gonderim(null, kullaniciId, hafta, gun, tur, icerik, null, null, Instant.now(), gorevIndex, 1L);
    }

    public Gonderim degerlendirildi(String json, Integer puan) {
        return new Gonderim(id, kullaniciId, hafta, gun, tur, icerik, json, puan, tarih, gorevIndex, surum);
    }
}
