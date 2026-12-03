package tr.velzon.aiogretmen.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.jdbc.DataJdbcTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tr.velzon.aiogretmen.repo.GonderimRepo;
import tr.velzon.aiogretmen.types.Degerlendirme;
import tr.velzon.aiogretmen.types.Gonderim;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Faz 19 (ADR-0022): görev cevabının sürümü ({@code gonderim.surum}). Her metin kaydı sürümü veritabanında atomik
 * karşılaştır-ve-artır ile bir artırır; değerlendirme yalnız değerlendirilen sürüm hâlâ kayıtlıysa yazılır. Saat
 * (aynı mikrosaniye, geri giden saat) ve iç içe geçen eşzamanlı kayıtlar sürümü paylaştıramaz.
 */
@DataJdbcTest
@Import({GorevCevapService.class, IlerlemeService.class, TestIcerikYapilandirma.class})
class GorevCevapServiceTest {

    @Autowired
    GorevCevapService servis;
    @Autowired
    GonderimRepo gonderimRepo;

    private static Degerlendirme degerlendirme(int puan) {
        return new Degerlendirme(puan, "özet", List.of(), List.of(), List.of(), "adım", null);
    }

    @Test
    void ilkKayitSurum1HerYeniMetinBirArtar() {
        Gonderim ilk = servis.kaydet("z-surum", 1, 1, 1, "ilk");
        Gonderim ikinci = servis.kaydet("z-surum", 1, 1, 1, "ikinci");
        Gonderim ucuncu = servis.kaydet("z-surum", 1, 1, 1, "üçüncü");

        assertThat(ilk.surum()).isEqualTo(1L);
        assertThat(ikinci.surum()).isEqualTo(2L);
        assertThat(ucuncu.surum()).isEqualTo(3L);
        assertThat(ucuncu.id()).isEqualTo(ilk.id()); // görev başına tek satır
        assertThat(gonderimRepo.findById(ilk.id()).orElseThrow().surum()).isEqualTo(3L);
    }

    @Test
    void yeniMetneEskiSurumunDegerlendirmesiYazilmaz() {
        Gonderim eski = servis.kaydet("z-eski", 1, 1, 1, "eski metin");
        Gonderim yeni = servis.kaydet("z-eski", 1, 1, 1, "yeni metin");

        assertThat(servis.degerlendirmeYaz(eski, degerlendirme(70))).isFalse();
        var kayit = servis.oku("z-eski", 1, 1, 1).orElseThrow();
        assertThat(kayit.icerik()).isEqualTo("yeni metin");
        assertThat(kayit.degerlendirme()).isNull();

        assertThat(servis.degerlendirmeYaz(yeni, degerlendirme(90))).isTrue();
        assertThat(servis.oku("z-eski", 1, 1, 1).orElseThrow().degerlendirme().puan()).isEqualTo(90);
    }

    /**
     * İç içe geçen iki kayıt: A ve B satırı İKİSİ DE yazmadan önce okur (aynı sürüm). A'nın koşullu yazımı geçer;
     * B'ninki eski okumayla 0 satır günceller (aynı sürümü alamaz), {@code kaydet} yeniden okuyup bir sonraki sürümü
     * alır. A'nın değerlendirmesi B'nin metninin yanına yazılmaz.
     */
    @Test
    void icIceGecenIkiKayitAyniSurumuAlamaz() {
        servis.kaydet("z-yaris", 1, 1, 0, "başlangıç");
        Gonderim okunanA = gonderimRepo.findById(servis.kaydet("z-yaris", 1, 1, 0, "başlangıç 2").id()).orElseThrow();
        Gonderim okunanB = gonderimRepo.findById(okunanA.id()).orElseThrow();
        assertThat(okunanB.surum()).isEqualTo(okunanA.surum());

        var yazilanA = servis.metniKosulluYaz(okunanA, "A metni");
        var yazilanB = servis.metniKosulluYaz(okunanB, "B metni");
        assertThat(yazilanA).hasValueSatisfying(a -> assertThat(a.surum()).isEqualTo(okunanA.surum() + 1));
        assertThat(yazilanB).isEmpty(); // eski okuma: sürüm çoktan ilerledi

        Gonderim b = servis.kaydet("z-yaris", 1, 1, 0, "B metni"); // kaydet'in yeniden deneme yolu
        assertThat(b.surum()).isEqualTo(yazilanA.orElseThrow().surum() + 1);
        assertThat(servis.degerlendirmeYaz(yazilanA.orElseThrow(), degerlendirme(40))).isFalse();
        var kayit = servis.oku("z-yaris", 1, 1, 0).orElseThrow();
        assertThat(kayit.icerik()).isEqualTo("B metni");
        assertThat(kayit.degerlendirme()).isNull();
    }

    /**
     * İlk kayıt yarışı (Codex P2): iki istek de "satır yok" görür ve İKİSİ DE ekler. Benzersiz dizin ikinci eklemeyi
     * reddeder; {@code kaydet} yeniden okuyup koşullu güncellemeye geçer: tek satır, ikinci kayıt sürüm 2. Test işlemi
     * kapalı (NOT_SUPPORTED): PostgreSQL'deki gibi her ekleme kendi işleminde koşar.
     */
    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void ikiIlkKayitYarisindaTekSatirIkinciSurum2() {
        String kimlik = "z-ilk-yaris-" + System.nanoTime();
        try {
            var birinci = servis.ilkKaydiEkle(kimlik, 1, 1, 1, "birinci");
            var ikinci = servis.ilkKaydiEkle(kimlik, 1, 1, 1, "ikinci"); // o da "satır yok" görmüştü
            assertThat(birinci).hasValueSatisfying(g -> assertThat(g.surum()).isEqualTo(1L));
            assertThat(ikinci).isEmpty();

            Gonderim son = servis.kaydet(kimlik, 1, 1, 1, "ikinci");
            assertThat(son.surum()).isEqualTo(2L);
            assertThat(son.id()).isEqualTo(birinci.orElseThrow().id());
            assertThat(gonderimRepo.findAll().stream().filter(g -> kimlik.equals(g.kullaniciId()))).hasSize(1);
            assertThat(servis.oku(kimlik, 1, 1, 1).orElseThrow().icerik()).isEqualTo("ikinci");
        } finally {
            gonderimRepo.deleteByKullaniciId(kimlik);
        }
    }

    @Test
    void baskaKullanicininSatiriSurumleGuncellenemez() {
        Gonderim benim = servis.kaydet("z-sahip", 1, 1, 1, "benim metnim");
        Gonderim sahte = new Gonderim(benim.id(), "z-baskasi", 1, 1, GorevCevapService.TUR, "x", null, null,
                benim.tarih(), 1, benim.surum());
        assertThat(servis.metniKosulluYaz(sahte, "ele geçirme")).isEmpty();
        assertThat(servis.degerlendirmeYaz(sahte, degerlendirme(10))).isFalse();
        assertThat(servis.oku("z-sahip", 1, 1, 1).orElseThrow().icerik()).isEqualTo("benim metnim");
    }
}
