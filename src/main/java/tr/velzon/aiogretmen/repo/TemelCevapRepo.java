package tr.velzon.aiogretmen.repo;

import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.ListCrudRepository;
import tr.velzon.aiogretmen.types.TemelCevapKaydi;

import java.time.Instant;
import java.util.List;

/**
 * Yazılım Temelleri cevap deposu (Faz 25.7). TÜM sorgular {@code kullaniciId} ile filtrelenir (ADR-0008); benzersiz
 * dizin {@code ux_temel_cevap_kullanici_soru} (kullanıcı, soru) başına tek satırı zorlar.
 */
public interface TemelCevapRepo extends ListCrudRepository<TemelCevapKaydi, Long> {

    /** Kullanıcının bütün cevapları (soru sayısıyla sınırlı, ~1300). */
    List<TemelCevapKaydi> findByKullaniciId(String kullaniciId);

    /**
     * Var olan satırı son cevapla günceller. Tek UPDATE: iki eşzamanlı yazmadan sonuncusu kalır.
     *
     * @return güncellenen satır sayısı (0: bu kullanıcının bu soruya henüz satırı yok)
     */
    @Modifying
    @Query("UPDATE temel_cevap SET secilen_index = :secilenIndex, dogru = :dogru, soru_imza = :soruImza, "
            + "tarih = :tarih "
            + "WHERE kullanici_id = :kullaniciId AND soru_id = :soruId")
    int guncelle(String kullaniciId, String soruId, int secilenIndex, boolean dogru, String soruImza, Instant tarih);

    /** @return silinen satır sayısı (0: zaten yoktu) */
    @Modifying
    @Query("DELETE FROM temel_cevap WHERE kullanici_id = :kullaniciId AND soru_id = :soruId")
    int sil(String kullaniciId, String soruId);

    /** Yalnız verilen kullanıcının cevaplarını siler (Sıfırla, 180 gün temizliği). */
    void deleteByKullaniciId(String kullaniciId);
}
