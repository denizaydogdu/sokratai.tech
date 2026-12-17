package tr.velzon.aiogretmen.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tr.velzon.aiogretmen.config.AppProperties;
import tr.velzon.aiogretmen.config.KullaniciBaglami;
import tr.velzon.aiogretmen.repo.GonderimRepo;
import tr.velzon.aiogretmen.repo.IlerlemeRepo;
import tr.velzon.aiogretmen.repo.KullanimRepo;
import tr.velzon.aiogretmen.repo.MulakatCevapRepo;
import tr.velzon.aiogretmen.repo.QuizSonucRepo;
import tr.velzon.aiogretmen.repo.SohbetRepo;
import tr.velzon.aiogretmen.repo.TemelCevapRepo;
import tr.velzon.aiogretmen.repo.ZiyaretciRepo;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

/**
 * "Temiz başlangıç" (kullanıcı eklemesi): öğrenme ilerlemesi + sohbeti + AI'ın yazdığı öğrenci
 * hafızasını + rapor önbelleğini sıfırlar. Kitaplar/RAG(vektor.json)/içerik/müfredat DOKUNULMAZ.
 *
 * <p>Faz 2a-3 (ADR-0008): sıfırlama KULLANICI-İZOLE — yalnız aktif kullanıcının ({@code kullanici_id})
 * satırları silinir, başka kullanıcıların ilerlemesine dokunulmaz.
 *
 * <p>Faz 17.3 (Gizlilik §6): girişsiz {@code site} profilinde Sıfırla bu tarayıcıya bağlı HER ŞEYİ hemen siler:
 * yukarıdakilere ek olarak AI kullanım kaydı ({@code ai_kullanim}) ve ziyaretçi kaydı ({@code ziyaretci}). Çerez
 * aynı kalır; sonraki yazma (web katmanındaki ziyaretçi dokunma interceptor'ı) yeni bir kayıt açar.
 * Kayıt yokken ilerleme kodu başka tarayıcıda geri yüklenemez (kod sıfırlanmış boş ilerlemeyi gösterirdi zaten).
 * Yerel modda ({@link ZiyaretciRepo} yok) AI kullanım kaydı KORUNUR: README "Temiz başlangıç" yalnız öğrenme
 * verisini siler, kullanım ekranı geliştiricinin maliyet görünürlüğüdür.
 */
@Service
public class SifirlamaService {

    private final IlerlemeRepo ilerlemeRepo;
    private final GonderimRepo gonderimRepo;
    private final QuizSonucRepo quizSonucRepo;
    private final SohbetRepo sohbetRepo;
    private final MulakatCevapRepo mulakatCevapRepo;
    /** Faz 25.7: Yazılım Temelleri soru cevapları. */
    private final TemelCevapRepo temelCevapRepo;
    private final HafizaService hafizaService;
    private final RaporService raporService;
    private final KullaniciBaglami kullaniciBaglami;
    private final KullanimRepo kullanimRepo;
    /** Yalnız {@code site} profilinde var (ADR-0017); varsa ziyaretçi kaydı ve AI kullanım kaydı da silinir. */
    private final Optional<ZiyaretciRepo> ziyaretciRepo;
    /** Kişi başına dizin açılan kökler: öğrenci hafızası + rapor önbelleği (servislerle aynı çözüm). */
    private final List<Path> kisiselKokler;

    public SifirlamaService(IlerlemeRepo ilerlemeRepo, GonderimRepo gonderimRepo,
                            QuizSonucRepo quizSonucRepo, SohbetRepo sohbetRepo,
                            MulakatCevapRepo mulakatCevapRepo, TemelCevapRepo temelCevapRepo,
                            HafizaService hafizaService,
                            RaporService raporService, KullaniciBaglami kullaniciBaglami,
                            KullanimRepo kullanimRepo, Optional<ZiyaretciRepo> ziyaretciRepo,
                            AppProperties props) {
        this.ilerlemeRepo = ilerlemeRepo;
        this.gonderimRepo = gonderimRepo;
        this.quizSonucRepo = quizSonucRepo;
        this.sohbetRepo = sohbetRepo;
        this.mulakatCevapRepo = mulakatCevapRepo;
        this.temelCevapRepo = temelCevapRepo;
        this.hafizaService = hafizaService;
        this.raporService = raporService;
        this.kullaniciBaglami = kullaniciBaglami;
        this.kullanimRepo = kullanimRepo;
        this.ziyaretciRepo = ziyaretciRepo;
        this.kisiselKokler = List.of(Path.of(props.hafizaDir()),
                Path.of(props.raporDir() == null ? RaporService.VARSAYILAN_RAPOR_DIR : props.raporDir()));
    }

    /** Aktif kullanıcı için {@link #sifirla(String)}. */
    @Transactional
    public void sifirla() {
        sifirla(kullaniciBaglami.aktifKullanici());
    }

    /**
     * Verilen kullanıcının görev ilerleme + gönderim + quiz + sohbet + mülakat ve Yazılım Temelleri cevapları (sitede ayrıca AI kullanım
     * kaydı ve ziyaretçi kaydı; DB, atomik) VE öğrenci hafızası + rapor önbelleği (dosya; Faz 9b: yalnız O
     * kullanıcının dizini) temizlenir. Dosya silme DB silmelerinden SONRA ve kendi içinde hata-yutan
     * (best-effort) — DB rollback'i tetiklemez. Terk edilmiş ziyaretçi temizliği ({@link ZiyaretciTemizlikService})
     * ziyaretçi satırını yaş denetimiyle ÖNCE siler; buradaki koşulsuz silme orada 0 satır olur (eşgüçlü).
     * Sitede kişisel dizin silinemezse {@link IllegalStateException} (işlem geri alınır, yetim dizin kalmaz).
     */
    @Transactional
    public void sifirla(String kullaniciId) {
        ilerlemeRepo.deleteByKullaniciId(kullaniciId);
        gonderimRepo.deleteByKullaniciId(kullaniciId);
        quizSonucRepo.deleteByKullaniciId(kullaniciId);
        sohbetRepo.deleteByKullaniciId(kullaniciId);
        mulakatCevapRepo.deleteByKullaniciId(kullaniciId);
        temelCevapRepo.deleteByKullaniciId(kullaniciId);
        ziyaretciRepo.ifPresent(ziyaretciler -> {
            kullanimRepo.deleteByKullaniciId(kullaniciId);
            ziyaretciler.kaldir(kullaniciId);
        });
        hafizaService.ogrenciNotlariniSil(kullaniciId); // AI eski öğrenciyi hatırlamasın (kitaplar/RAG korunur)
        raporService.raporOnbeleginiSil(kullaniciId);   // eski ilerlemenin raporu yeni başlangıçta görünmesin
        if (ziyaretciRepo.isPresent()) {
            kisiselDizinlerSilindi(kullaniciId);
        }
    }

    /**
     * Sitede ziyaretçi satırı da silindiğinden, hata yutan dosya silmesi dizini bırakırsa o dizin YETİM kalırdı
     * (gece temizliği satırdan yola çıkar; ADR-0017 "yetim dizin kalmaz", tech-debt #16). Dizin hâlâ duruyorsa
     * istisna → tüm işlem geri alınır: satırlar kalır, kullanıcı hata görür ve yeniden dener (gece temizliği de
     * sonraki gece yeniden dener).
     */
    private void kisiselDizinlerSilindi(String kullaniciId) {
        for (Path kok : kisiselKokler) {
            if (Files.exists(KisiselDizin.coz(kok, kullaniciId))) {
                throw new IllegalStateException("kişisel dizin silinemedi (" + kok.getFileName() + ")");
            }
        }
    }
}
