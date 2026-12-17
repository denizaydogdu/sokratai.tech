package tr.velzon.aiogretmen.repo;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

/**
 * Girişsiz sitenin ziyaretçi kaydı (Faz 10, ADR-0017) — {@code ziyaretci} tablosu; {@code id} = {@code kullanici_id}.
 * Yazma yükü düşük tutulur: {@code son_gorulme} en çok günde bir güncellenir.
 */
@Repository
@Profile("site")
public class ZiyaretciRepo {

    /** {@code son_gorulme} bundan yeni ise yeniden yazılmaz. */
    static final Duration YENILEME_ARALIGI = Duration.ofDays(1);

    private final JdbcTemplate jdbc;

    public ZiyaretciRepo(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * Kayıt yoksa ekler; varsa {@code son_gorulme}'yi yalnız 1 günden eskiyse günceller. Eşzamanlı ilk yazmalara
     * dayanıklı: INSERT birincil anahtarda çakışırsa (başka istek önce ekledi) hata yutulur, koşullu UPDATE denenir.
     * İşlem (transaction) dışında çağrılmalı — PostgreSQL'de başarısız INSERT açık işlemi bozar.
     */
    public void dokun(String kullaniciId, Instant simdi) {
        Timestamp an = Timestamp.from(simdi);
        Timestamp esik = Timestamp.from(simdi.minus(YENILEME_ARALIGI));
        if (eskiyseGuncelle(kullaniciId, an, esik) > 0 || varMi(kullaniciId)) {
            return;
        }
        try {
            jdbc.update("INSERT INTO ziyaretci (id, olusturma, son_gorulme) VALUES (?, ?, ?)", kullaniciId, an, an);
        } catch (DuplicateKeyException yaris) {
            eskiyseGuncelle(kullaniciId, an, esik);
        }
    }

    public boolean varMi(String kullaniciId) {
        Integer adet = jdbc.queryForObject("SELECT COUNT(*) FROM ziyaretci WHERE id = ?", Integer.class, kullaniciId);
        return adet != null && adet > 0;
    }

    /**
     * Satır VARSA {@code son_gorulme}'yi (1 günden eskiyse) tazeler; satır yoksa hiçbir şey yapmaz (insert yok).
     * Salt okuyan (GET) ziyaretçinin "180 gün gelmeyen" sayılmaması için (son inceleme #3).
     */
    public void tazele(String kullaniciId, Instant simdi) {
        eskiyseGuncelle(kullaniciId, Timestamp.from(simdi), Timestamp.from(simdi.minus(YENILEME_ARALIGI)));
    }

    /** Temizlik sayfası satırı: kimlik + sıralama/imleç için {@code son_gorulme}. */
    public record EskiZiyaretci(String id, Instant sonGorulme) {
    }

    /**
     * @return {@code son_gorulme}'si eşikten eski en çok {@code enCok} ziyaretçi, {@code (son_gorulme, id)} sırasıyla,
     *         imleçten ({@code sonZaman, sonId} = önceki partinin son satırı; ilk partide {@code null}) SONRAKİLER
     *         (keyset sayfalama — tech-debt #17, son inceleme). OFFSET yok: arada geri dönen ya da silinemeyen kimlik
     *         sayfayı kaydırmaz. Satır-değeri karşılaştırması yerine açık OR — H2 ve PostgreSQL'de aynı.
     */
    public List<EskiZiyaretci> eskiler(Instant esik, int enCok, Instant sonZaman, String sonId) {
        RowMapper<EskiZiyaretci> eslem = (rs, i) -> new EskiZiyaretci(rs.getString("id"),
                rs.getTimestamp("son_gorulme").toInstant());
        if (sonZaman == null) {
            return jdbc.query("SELECT id, son_gorulme FROM ziyaretci WHERE son_gorulme < ? "
                    + "ORDER BY son_gorulme, id LIMIT ?", eslem, Timestamp.from(esik), enCok);
        }
        Timestamp imlec = Timestamp.from(sonZaman);
        return jdbc.query("SELECT id, son_gorulme FROM ziyaretci WHERE son_gorulme < ? "
                        + "AND (son_gorulme > ? OR (son_gorulme = ? AND id > ?)) ORDER BY son_gorulme, id LIMIT ?",
                eslem, Timestamp.from(esik), imlec, imlec, sonId, enCok);
    }

    /**
     * Satırı yalnız {@code son_gorulme} hâlâ eşikten eskiyse siler (silme anında yaş yeniden denetlenir).
     *
     * @return silinen satır sayısı (0 = arada geri dönmüş ya da zaten yok)
     */
    public int sil(String kullaniciId, Instant esik) {
        return jdbc.update("DELETE FROM ziyaretci WHERE id = ? AND son_gorulme < ?", kullaniciId,
                Timestamp.from(esik));
    }

    /**
     * Satırı yaş denetimi OLMADAN siler: ziyaretçinin kendi isteğiyle "Sıfırla" (Faz 17.3). Çerez kalır; sonraki
     * yazma {@link #dokun} ile yeni satır açar.
     *
     * @return silinen satır sayısı (0 = zaten yok)
     */
    public int kaldir(String kullaniciId) {
        return jdbc.update("DELETE FROM ziyaretci WHERE id = ?", kullaniciId);
    }

    /** {@code "z-"} + 22 karakterlik çerez kimliği ({@code ZiyaretciCerezi}). */
    static final int ZIYARETCI_KIMLIK_UZUNLUGU = 24;

    /** Kullanıcıya ait satır tutan tablolar (yetim taraması; {@code SifirlamaService}'in sildikleriyle aynı). */
    static final List<String> KULLANICI_TABLOLARI = List.of("gorev_ilerleme", "gonderim", "quiz_sonuc",
            "sohbet_mesaj", "mulakat_cevap", "temel_cevap", "ai_kullanim");

    private static final String YETIM_SORGUSU = "SELECT t.k FROM ("
            + String.join(" UNION ", KULLANICI_TABLOLARI.stream()
                    .map(tablo -> "SELECT kullanici_id AS k FROM " + tablo
                            + " WHERE kullanici_id LIKE 'z-%' AND LENGTH(kullanici_id) = " + ZIYARETCI_KIMLIK_UZUNLUGU
                            + " AND kullanici_id > ?")
                    .toList())
            + ") t WHERE NOT EXISTS (SELECT 1 FROM ziyaretci z WHERE z.id = t.k) ORDER BY t.k LIMIT ?";

    /**
     * Yetim ziyaretçi kimlikleri (Faz 17.3 incelemesi): kullanıcı tablolarında satırı olup {@code ziyaretci}
     * satırı OLMAYAN, {@code "z-"} önekli ve 24 karakterlik kimlikler (biçim denetimi ayrıca serviste). Normalde oluşmaz (her yazma önce ziyaretçiyi kaydeder); Sıfırla
     * commit edildikten sonra biten yavaş bir istek bırakabilir. {@code yerel} ve öneksiz (eski girişli dönemin)
     * kimlikleri HİÇ dönmez. İmleçli (keyset): {@code sonId}'den büyükler, sıralı, en çok {@code enCok}; ilk
     * partide {@code ""}. {@code UNION} tekrarları atar; her dal {@code kullanici_id} önekli dizinle daralır. H2 ve
     * PostgreSQL'de aynı sözdizimi.
     */
    public List<String> yetimKimlikler(String sonId, int enCok) {
        Object[] p = new Object[KULLANICI_TABLOLARI.size() + 1];
        java.util.Arrays.fill(p, sonId == null ? "" : sonId);
        p[p.length - 1] = enCok;
        return jdbc.queryForList(YETIM_SORGUSU, String.class, p);
    }

    /**
     * Yetim silmenin bekçisi (ikinci inceleme #2): AÇIK işlemin başında kimlik için {@code ziyaretci} satırı ekler.
     * Satır zaten varsa (ziyaretçi geri geldi) {@code false}: çağıran işlemi geri almalı (PostgreSQL'de başarısız
     * INSERT işlemi bozar). Eklendiyse aynı işlemdeki silme ({@link #kaldir}) onu da siler; commit'e kadar
     * birincil anahtar kilitli kaldığından eşzamanlı bir {@link #dokun} INSERT'i bekler, sonra yeni satırı açar:
     * silme ile yeni yazma iç içe geçmez.
     */
    public boolean yetimBekcisiEkle(String kullaniciId, Instant simdi) {
        Timestamp an = Timestamp.from(simdi);
        try {
            jdbc.update("INSERT INTO ziyaretci (id, olusturma, son_gorulme) VALUES (?, ?, ?)", kullaniciId, an, an);
            return true;
        } catch (org.springframework.dao.DataAccessException e) {
            for (Throwable t = e; t != null; t = t.getCause()) {
                if (t instanceof DuplicateKeyException) {
                    return false;
                }
            }
            throw e;
        }
    }

    private int eskiyseGuncelle(String kullaniciId, Timestamp an, Timestamp esik) {
        return jdbc.update("UPDATE ziyaretci SET son_gorulme = ? WHERE id = ? AND son_gorulme < ?", an, kullaniciId,
                esik);
    }
}
