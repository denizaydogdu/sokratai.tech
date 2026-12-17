package tr.velzon.aiogretmen.types;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;

/**
 * Bir kullanıcının bir Yazılım Temelleri sorusuna verdiği SON cevap (Faz 25.7, ADR-0026 eki): (kullanıcı, soru)
 * başına tek satır. {@code kullaniciId} izolasyon anahtarıdır; {@code dogru} SUNUCUDA hesaplanır, istemci iddiası
 * değildir. {@code soruImza} cevap verildiği andaki şıkların ve doğru şıkkın özetidir: içerikte şıklar yeniden
 * sıralanır ya da doğru şık düzeltilirse eski kayıt yeni içerikle yanlış eşleşmesin diye yok sayılır.
 */
@Table("TEMEL_CEVAP")
public record TemelCevapKaydi(@Id Long id, String kullaniciId, String soruId, int secilenIndex, boolean dogru,
                              String soruImza, Instant tarih) {

    public static TemelCevapKaydi yeni(String kullaniciId, String soruId, int secilenIndex, boolean dogru,
                                       String soruImza, Instant tarih) {
        return new TemelCevapKaydi(null, kullaniciId, soruId, secilenIndex, dogru, soruImza, tarih);
    }
}
