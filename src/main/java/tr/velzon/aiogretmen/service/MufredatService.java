package tr.velzon.aiogretmen.service;

import org.springframework.stereotype.Service;
import tr.velzon.aiogretmen.repo.ContentRepo;
import tr.velzon.aiogretmen.repo.IlerlemeRepo;
import tr.velzon.aiogretmen.repo.KaynakRepo;
import tr.velzon.aiogretmen.repo.QuizSonucRepo;
import tr.velzon.aiogretmen.types.BulunamadiException;
import tr.velzon.aiogretmen.types.GorevDurum;
import tr.velzon.aiogretmen.types.GorevIlerlemeKaydi;
import tr.velzon.aiogretmen.types.Gun;
import tr.velzon.aiogretmen.types.GunDetay;
import tr.velzon.aiogretmen.types.Hafta;
import tr.velzon.aiogretmen.types.HaftaDetay;
import tr.velzon.aiogretmen.types.HaftaOzeti;
import tr.velzon.aiogretmen.types.QuizSonucKaydi;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class MufredatService {

    private final ContentRepo contentRepo;
    private final IlerlemeRepo ilerlemeRepo;
    private final QuizSonucRepo quizSonucRepo;
    /** Herkese açık ders sayfasıyla ortak çizim (GFM tablo, escapeHtml, güvenli bağlantı çözümü; Faz 17.1). */
    private final MarkdownCizici cizici;

    public MufredatService(ContentRepo contentRepo, IlerlemeRepo ilerlemeRepo, QuizSonucRepo quizSonucRepo,
                           KaynakRepo kaynakRepo) {
        this.contentRepo = contentRepo;
        this.ilerlemeRepo = ilerlemeRepo;
        this.quizSonucRepo = quizSonucRepo;
        this.cizici = new MarkdownCizici(kaynakRepo);
    }

    public List<HaftaOzeti> programOzeti(String kullaniciId) {
        return contentRepo.haftalar().stream().map(h -> ozetle(kullaniciId, h)).toList();
    }

    /**
     * Ham hafta.md içeriği (frontmatter + quiz) — MCP <code>content://hafta/{no}</code> kaynağı için.
     * Muhakeme istemcide olduğundan sunucu yalnız metni sunar, LLM çağırmaz.
     *
     * @throws BulunamadiException hafta yoksa
     */
    public String hamHafta(int no) {
        contentRepo.hafta(no)
                .orElseThrow(() -> new BulunamadiException("Hafta bulunamadı: " + no));
        return contentRepo.hamHafta(no);
    }

    /**
     * Ham gun-N.md içeriği (ders + görevler) — MCP <code>content://hafta/{no}/gun/{gun}</code> kaynağı için.
     *
     * @throws BulunamadiException gün yoksa (boş içerik)
     */
    public String hamGun(int hafta, int gun) {
        String ham = contentRepo.hamGun(hafta, gun);
        if (ham.isBlank()) {
            throw new BulunamadiException("Gün bulunamadı: hafta " + hafta + " gün " + gun);
        }
        return ham;
    }

    /** Uygulamanın (SPA) hafta detayı: görevlerin örnek cevapları dahil. */
    public HaftaDetay haftaDetay(String kullaniciId, int no) {
        return haftaDetay(kullaniciId, no, true);
    }

    /** AI'a giden (MCP) hafta detayı: görevlerin örnek cevapları boş ("") gelir. */
    public HaftaDetay haftaDetayOrnekCevapsiz(String kullaniciId, int no) {
        return haftaDetay(kullaniciId, no, false);
    }

    private HaftaDetay haftaDetay(String kullaniciId, int no, boolean ornekliCevap) {
        Hafta hafta = contentRepo.hafta(no)
                .orElseThrow(() -> new BulunamadiException("Hafta bulunamadı: " + no));

        Set<String> tamamlananlar = tamamlananAnahtarlar(kullaniciId, no);
        List<GunDetay> gunler = hafta.gunler().stream()
                .map(g -> gunDetay(no, g, tamamlananlar, ornekliCevap))
                .toList();

        return new HaftaDetay(hafta.no(), hafta.baslik(), hafta.hedef(), hafta.kaynak(),
                gunler, hafta.quiz(), sonQuizPuan(kullaniciId, no));
    }

    private HaftaOzeti ozetle(String kullaniciId, Hafta hafta) {
        int toplamGorev = hafta.gunler().stream().mapToInt(g -> g.gorevler().size()).sum();
        // Yalnız müfredatta VAR olan görevler sayılır: içerik düzeltmesiyle kaybolan bir görev indeksinin eski kaydı
        // (ör. sarılmış görev metninin eskiden ayrı sayılan devam satırı) yüzdeyi şişirmez.
        Set<String> anahtarlar = tamamlananAnahtarlar(kullaniciId, hafta.no());
        int tamamlanan = (int) hafta.gunler().stream()
                .flatMap(g -> java.util.stream.IntStream.range(0, g.gorevler().size()).mapToObj(i -> g.gun() + ":" + i))
                .filter(anahtarlar::contains)
                .count();
        int yuzde = toplamGorev == 0 ? 0 : Math.round(100f * tamamlanan / toplamGorev);
        return new HaftaOzeti(hafta.no(), hafta.baslik(), hafta.hedef(),
                toplamGorev, tamamlanan, yuzde, sonQuizPuan(kullaniciId, hafta.no()));
    }

    private GunDetay gunDetay(int hafta, Gun gun, Set<String> tamamlananlar, boolean ornekliCevap) {
        List<GorevDurum> gorevler = java.util.stream.IntStream.range(0, gun.gorevler().size())
                .mapToObj(i -> new GorevDurum(i, gun.gorevler().get(i),
                        tamamlananlar.contains(gun.gun() + ":" + i),
                        ornekliCevap ? gun.gorevOrnegi(i) : ""))
                .toList();
        String dersHtml = cizici.html(gun.ders(), String.format("content/hafta-%02d", hafta));
        return new GunDetay(gun.gun(), gun.baslik(), dersHtml, gorevler);
    }

    private Set<String> tamamlananAnahtarlar(String kullaniciId, int hafta) {
        return ilerlemeRepo.findByKullaniciIdAndHafta(kullaniciId, hafta).stream()
                .filter(GorevIlerlemeKaydi::tamamlandi)
                .map(k -> k.gun() + ":" + k.gorevIndex())
                .collect(Collectors.toSet());
    }

    private Integer sonQuizPuan(String kullaniciId, int hafta) {
        return quizSonucRepo.findByKullaniciIdAndHaftaOrderByTarihDesc(kullaniciId, hafta).stream()
                .findFirst()
                .map(QuizSonucKaydi::puan)
                .orElse(null);
    }
}
