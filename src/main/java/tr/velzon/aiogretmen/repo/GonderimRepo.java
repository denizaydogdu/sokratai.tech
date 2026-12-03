package tr.velzon.aiogretmen.repo;

import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.ListCrudRepository;
import tr.velzon.aiogretmen.types.Gonderim;

import java.util.List;
import java.util.Optional;

/** Gönderim deposu — TÜM sorgular {@code kullaniciId} ile filtrelenir (Faz 2a-3, ADR-0008). */
public interface GonderimRepo extends ListCrudRepository<Gonderim, Long> {

    List<Gonderim> findByKullaniciIdAndHaftaOrderByTarihDesc(String kullaniciId, int hafta);

    /** Bir görevin en son cevabı (Faz 19, ADR-0022); benzersiz dizin: {@code ux_gonderim_kullanici_gorev}. */
    Optional<Gonderim> findFirstByKullaniciIdAndHaftaAndGunAndGorevIndexOrderByTarihDescIdDesc(
            String kullaniciId, int hafta, Integer gun, Integer gorevIndex);

    /**
     * Görev cevabının yeni metnini atomik karşılaştır-ve-artır ile yazar (Faz 19, ADR-0022): satır hâlâ
     * {@code okunanSurum}'deyse metin değişir, eski değerlendirme düşer ve sürüm bir artar. Tek UPDATE olduğu için
     * iç içe geçen iki kayıttan yalnız biri geçer; öteki 0 satır günceller ve yeniden okur. H2 ve PostgreSQL'de aynı
     * SQL ({@code RETURNING} gerekmez: yeni sürüm {@code okunanSurum + 1}'dir).
     *
     * @return güncellenen satır sayısı (0: satır bu arada başka bir kayıtla ilerledi ya da başka kullanıcının)
     */
    @Modifying
    @Query("UPDATE gonderim SET icerik = :icerik, degerlendirme_json = NULL, puan = NULL, tarih = :tarih, "
            + "surum = COALESCE(surum, 0) + 1 "
            + "WHERE id = :id AND kullanici_id = :kullaniciId AND COALESCE(surum, 0) = :okunanSurum")
    int metniKosulluYaz(Long id, String kullaniciId, long okunanSurum, String icerik, java.time.Instant tarih);

    /**
     * Değerlendirmeyi KOŞULLU yazar (Faz 19): yalnız değerlendirilen metnin sürümü hâlâ kayıtlıysa. AI çağrısı
     * sürerken kaydedilen daha yeni metin böylece eski metnin değerlendirmesiyle eşleşmez.
     *
     * @return güncellenen satır sayısı (0: metin bu arada değişmiş, değerlendirme saklanmadı)
     */
    @Modifying
    @Query("UPDATE gonderim SET degerlendirme_json = :json, puan = :puan "
            + "WHERE id = :id AND kullanici_id = :kullaniciId AND surum = :surum")
    int degerlendirmeyiKosulluYaz(Long id, String kullaniciId, long surum, String json, Integer puan);

    /** Yalnız verilen kullanıcının gönderimlerini siler. */
    void deleteByKullaniciId(String kullaniciId);
}
