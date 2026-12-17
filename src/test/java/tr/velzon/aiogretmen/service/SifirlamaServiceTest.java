package tr.velzon.aiogretmen.service;

import org.junit.jupiter.api.Test;
import tr.velzon.aiogretmen.repo.GonderimRepo;
import tr.velzon.aiogretmen.repo.IlerlemeRepo;
import tr.velzon.aiogretmen.repo.KullanimRepo;
import tr.velzon.aiogretmen.repo.MulakatCevapRepo;
import tr.velzon.aiogretmen.repo.QuizSonucRepo;
import tr.velzon.aiogretmen.repo.SohbetRepo;
import tr.velzon.aiogretmen.repo.TemelCevapRepo;
import tr.velzon.aiogretmen.repo.ZiyaretciRepo;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class SifirlamaServiceTest {

    IlerlemeRepo ilerlemeRepo = mock(IlerlemeRepo.class);
    GonderimRepo gonderimRepo = mock(GonderimRepo.class);
    QuizSonucRepo quizSonucRepo = mock(QuizSonucRepo.class);
    SohbetRepo sohbetRepo = mock(SohbetRepo.class);
    MulakatCevapRepo mulakatCevapRepo = mock(MulakatCevapRepo.class);
    TemelCevapRepo temelCevapRepo = mock(TemelCevapRepo.class);
    HafizaService hafizaService = mock(HafizaService.class);
    RaporService raporService = mock(RaporService.class);
    KullanimRepo kullanimRepo = mock(KullanimRepo.class);
    ZiyaretciRepo ziyaretciRepo = mock(ZiyaretciRepo.class);
    /** Yerel mod: ziyaretçi kaydı yok (ZiyaretciRepo yalnız site profilinde). */
    SifirlamaService servis = new SifirlamaService(
            ilerlemeRepo, gonderimRepo, quizSonucRepo, sohbetRepo, mulakatCevapRepo, temelCevapRepo,
            hafizaService, raporService, () -> "yerel", kullanimRepo, Optional.empty(), props());

    /** Var olmayan geçici kökler: kişisel dizin denetimi "silindi" görür. */
    private static tr.velzon.aiogretmen.config.AppProperties props() {
        return new tr.velzon.aiogretmen.config.AppProperties("./content", "prompts",
                "target/sifirlama-test-yok/hafiza", "target/sifirlama-test-yok/raporlar", null, null, null);
    }

    @Test
    void yalnizAktifKullanicininTumTablolariniTemizler() {
        servis.sifirla();
        verify(ilerlemeRepo).deleteByKullaniciId("yerel");
        verify(gonderimRepo).deleteByKullaniciId("yerel");
        verify(quizSonucRepo).deleteByKullaniciId("yerel");
        verify(sohbetRepo).deleteByKullaniciId("yerel");
    }

    @Test
    void mulakatCevaplariniDaTemizler() {
        servis.sifirla();
        verify(mulakatCevapRepo).deleteByKullaniciId("yerel"); // Mülakat modülü izole sıfırlama
    }

    /** Faz 25.7: Yazılım Temelleri cevapları da bu kullanıcıya bağlı veridir; Sıfırla (ve 180 gün temizliği) siler. */
    @Test
    void temelCevaplariniDaTemizler() {
        servis.sifirla();
        verify(temelCevapRepo).deleteByKullaniciId("yerel");
    }

    @Test
    void ogrenciHafizasiniDaTemizler() {
        servis.sifirla();
        verify(hafizaService).ogrenciNotlariniSil("yerel"); // AI eski öğrenciyi hatırlamasın (inceleme bulgusu)
    }

    @Test
    void raporOnbeleginiDeTemizler() {
        servis.sifirla();
        verify(raporService).raporOnbeleginiSil("yerel"); // eski ilerlemenin raporu yeni başlangıçta görünmesin
    }

    @Test
    void acikKimlikleYalnizOKullaniciyiTemizler() {
        servis.sifirla("a@ornek.com");
        verify(ilerlemeRepo).deleteByKullaniciId("a@ornek.com");
        verify(hafizaService).ogrenciNotlariniSil("a@ornek.com");
        verify(raporService).raporOnbeleginiSil("a@ornek.com");
    }

    /** Yerel "temiz başlangıç" (README): AI kullanım ekranının verisi (ai_kullanim) korunur. */
    @Test
    void yereldeAiKullanimKaydiKorunur() {
        servis.sifirla();
        verify(kullanimRepo, never()).deleteByKullaniciId(anyString());
    }

    /**
     * Faz 17.3 (Gizlilik §6): sitede Sıfırla bu tarayıcıya bağlı HER ŞEYİ siler: AI kullanım kaydı ve ziyaretçi
     * kaydı dahil. Sonraki yazma yeni bir ziyaretçi kaydı açar.
     */
    @Test
    void sitedeAiKullanimVeZiyaretciKaydiDaSilinir() {
        SifirlamaService site = new SifirlamaService(ilerlemeRepo, gonderimRepo, quizSonucRepo, sohbetRepo,
                mulakatCevapRepo, temelCevapRepo, hafizaService, raporService, () -> "z-AAAAAAAAAAAAAAAAAAAAAa", kullanimRepo,
                Optional.of(ziyaretciRepo), props());
        site.sifirla();
        verify(ilerlemeRepo).deleteByKullaniciId("z-AAAAAAAAAAAAAAAAAAAAAa");
        verify(sohbetRepo).deleteByKullaniciId("z-AAAAAAAAAAAAAAAAAAAAAa");
        verify(temelCevapRepo).deleteByKullaniciId("z-AAAAAAAAAAAAAAAAAAAAAa");
        verify(kullanimRepo).deleteByKullaniciId("z-AAAAAAAAAAAAAAAAAAAAAa");
        verify(ziyaretciRepo).kaldir("z-AAAAAAAAAAAAAAAAAAAAAa");
        // dosya silme (hata yutan) DB silmelerinden SONRA kalır
        var sira = inOrder(ziyaretciRepo, hafizaService);
        sira.verify(ziyaretciRepo).kaldir("z-AAAAAAAAAAAAAAAAAAAAAa");
        sira.verify(hafizaService).ogrenciNotlariniSil("z-AAAAAAAAAAAAAAAAAAAAAa");
    }
}
