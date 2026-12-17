package tr.velzon.aiogretmen.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.jdbc.DataJdbcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import tr.velzon.aiogretmen.repo.ContentRepo;
import tr.velzon.aiogretmen.repo.KaynakRepo;
import tr.velzon.aiogretmen.repo.KutuphaneRepo;
import tr.velzon.aiogretmen.repo.SayfaRepo;
import tr.velzon.aiogretmen.repo.TemelCevapRepo;
import tr.velzon.aiogretmen.repo.TemellerRepo;
import tr.velzon.aiogretmen.types.BulunamadiException;
import tr.velzon.aiogretmen.types.TemelCevapKaydi;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Faz 25.7 (ADR-0026 eki): Yazılım Temelleri cevabı (kullanıcı, soru) başına tek satırdır, son cevap kalır; doğruluk
 * sunucuda hesaplanır; kullanıcılar birbirinin cevabını görmez. Test içeriği {@code test-content/temeller}: tek soru
 * {@code ornek-1}, dört şık, doğru şık C (indeks 2).
 */
@DataJdbcTest
@Import({TemelCevapService.class, TemelCevapServiceTest.Yapilandirma.class})
class TemelCevapServiceTest {

    @TestConfiguration
    static class Yapilandirma {
        @Bean
        TemellerService temellerService() throws IOException {
            return temellerServisi(Files.createTempDirectory("temelcevap"));
        }
    }

    /** {@link TemellerServiceTest}'teki kurulumun aynısı: boş müfredat, fixture temeller dizini. */
    static TemellerService temellerServisi(Path kok) throws IOException {
        Files.createDirectories(kok.resolve("hafta-01"));
        Files.writeString(kok.resolve("hafta-01/hafta.md"), "---\nhafta: 1\nbaslik: \"H1\"\nhedef: \"Hedef\"\n---\n");
        Path kaynaklar = Files.createDirectories(kok.resolve("kaynaklar"));
        Path sayfalar = Files.createDirectories(kok.resolve("sayfalar"));
        return new TemellerService(new AcikDersService(new ContentRepo(kok), new KaynakRepo(kaynaklar),
                new SayfaRepo(sayfalar),
                new KutuphaneService(new KaynakRepo(kaynaklar), new KutuphaneRepo(kok.resolve("kutuphane.md"))),
                new TemellerRepo(Path.of("src/test/resources/test-content/temeller"))));
    }

    @Autowired
    TemelCevapService servis;
    @Autowired
    TemellerService temellerService;
    @Autowired
    JdbcTemplate jdbc;

    private int satir(String kullaniciId) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM temel_cevap WHERE kullanici_id = ?", Integer.class,
                kullaniciId);
    }

    @Test
    void sonCevapKalirSatirTekVeDogrulukSunucuda() {
        var yanlis = servis.kaydet("z-a", "ornek-1", 0);
        assertThat(yanlis.dogru()).isFalse();
        assertThat(yanlis.dogruIndex()).isEqualTo(2);

        var dogru = servis.kaydet("z-a", "ornek-1", 2);
        assertThat(dogru.dogru()).isTrue();

        assertThat(servis.cevaplar("z-a")).containsExactly(Map.entry("ornek-1", 2));
        assertThat(satir("z-a")).isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT dogru FROM temel_cevap WHERE kullanici_id = 'z-a'", Boolean.class))
                .isTrue();
    }

    @Test
    void kullanicilarBirbirininCevabiniGormez() {
        servis.kaydet("z-a", "ornek-1", 1);
        assertThat(servis.cevaplar("z-b")).isEmpty();
        servis.kaydet("z-b", "ornek-1", 3);
        assertThat(servis.cevaplar("z-a")).containsExactly(Map.entry("ornek-1", 1));
        assertThat(servis.cevaplar("z-b")).containsExactly(Map.entry("ornek-1", 3));
    }

    @Test
    void bilinmeyenSoru404AralikDisiSik400HicbirSeyYazilmaz() {
        assertThatThrownBy(() -> servis.kaydet("z-c", "yok-1", 0)).isInstanceOf(BulunamadiException.class);
        assertThatThrownBy(() -> servis.kaydet("z-c", null, 0)).isInstanceOf(BulunamadiException.class);
        assertThatThrownBy(() -> servis.kaydet("z-c", "ornek-1", 4)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> servis.kaydet("z-c", "ornek-1", -1)).isInstanceOf(IllegalArgumentException.class);
        assertThat(satir("z-c")).isZero();
    }

    @Test
    void silYalnizOSoruyuVeOKullaniciyiSilerEsgucludur() {
        servis.kaydet("z-d", "ornek-1", 2);
        servis.kaydet("z-e", "ornek-1", 2);
        servis.sil("z-d", "ornek-1");
        servis.sil("z-d", "ornek-1"); // ikinci silme de başarılı
        assertThat(servis.cevaplar("z-d")).isEmpty();
        assertThat(servis.cevaplar("z-e")).containsKey("ornek-1");
        assertThatThrownBy(() -> servis.sil("z-d", "yok-1")).isInstanceOf(BulunamadiException.class);
    }

    @Test
    void icerikteOlmayanYaDaAralikDisiSatirCevaplardaGorunmez() {
        jdbc.update("INSERT INTO temel_cevap (kullanici_id, soru_id, secilen_index, dogru, soru_imza) VALUES ('z-f','kaldirildi-1',0,TRUE,'0000000000000000')");
        jdbc.update("INSERT INTO temel_cevap (kullanici_id, soru_id, secilen_index, dogru, soru_imza) VALUES ('z-f','ornek-1',7,FALSE,'0000000000000000')");
        assertThat(servis.cevaplar("z-f")).isEmpty();
    }

    /** İnceleme bulgusu: şıklar ya da doğru şık cevaptan sonra değişirse eski kayıt yeni içerikle eşleşmez. */
    @Test
    void icerikDegisinceEskiCevapYokSayilir() {
        servis.kaydet("z-h", "ornek-1", 2);
        assertThat(servis.cevaplar("z-h")).containsEntry("ornek-1", 2);
        jdbc.update("UPDATE temel_cevap SET soru_imza = 'eskiicerikimzasi' WHERE kullanici_id = 'z-h'");
        assertThat(servis.cevaplar("z-h")).as("imza tutmuyor: soru cevapsız gelir").isEmpty();
        servis.kaydet("z-h", "ornek-1", 1); // yeniden çözünce güncel imzayla yazılır
        assertThat(servis.cevaplar("z-h")).containsEntry("ornek-1", 1);
    }

    @Test
    void ayniSoruyaIkinciSatirBenzersizDizindeCakisir() {
        servis.kaydet("z-g", "ornek-1", 0);
        assertThatThrownBy(() -> jdbc.update(
                "INSERT INTO temel_cevap (kullanici_id, soru_id, secilen_index, dogru, soru_imza) VALUES ('z-g','ornek-1',1,FALSE,'0000000000000000')"))
                .isInstanceOf(DuplicateKeyException.class);
    }

    /**
     * Çift tık: iki istek de UPDATE'te satır bulamaz, ikisi de INSERT eder; ikincisi benzersiz dizinde çakışır.
     * Çakışan istek hata vermez, UPDATE'e döner ve son cevabı yazar.
     */
    @Test
    void esZamanliIlkKayittaCakisanIstekGuncellemeyeDoner() {
        TemelCevapRepo repo = mock(TemelCevapRepo.class);
        when(repo.guncelle(eq("z-h"), eq("ornek-1"), anyInt(), anyBoolean(), anyString(), any())).thenReturn(0, 1);
        when(repo.save(any(TemelCevapKaydi.class))).thenThrow(new RuntimeException("sarılı",
                new DuplicateKeyException("ux_temel_cevap_kullanici_soru")));

        var sonuc = new TemelCevapService(temellerService, repo).kaydet("z-h", "ornek-1", 2);

        assertThat(sonuc.dogru()).isTrue();
        verify(repo, times(2)).guncelle(eq("z-h"), eq("ornek-1"), eq(2), eq(true), anyString(), any());
        verify(repo, times(1)).save(any(TemelCevapKaydi.class));
    }
}
