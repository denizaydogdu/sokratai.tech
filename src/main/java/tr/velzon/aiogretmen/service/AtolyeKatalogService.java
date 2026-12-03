package tr.velzon.aiogretmen.service;

import org.springframework.stereotype.Service;
import tr.velzon.aiogretmen.repo.AtolyeRepo;
import tr.velzon.aiogretmen.repo.KaynakRepo;
import tr.velzon.aiogretmen.types.AtolyeAlistirma;
import tr.velzon.aiogretmen.types.AtolyeAlistirmaGorunumu;
import tr.velzon.aiogretmen.types.AtolyeKategori;
import tr.velzon.aiogretmen.types.AtolyeKategoriGorunumu;

import java.util.List;

/**
 * Prompt Atölyesi kategori ağacının TOKEN-SIZ okuma seam'i (ADR-0009). {@link AtolyeService}
 * hem statik katalogu hem de LLM'li değerlendirmeyi taşıdığı için {@code @LlmKullanan}'dır;
 * {@code mcp/} paketi LLM-mühürü gereği ona bağımlı olamaz. mcp katalogu bu işaretsiz servisten
 * alır — böylece MCP hiçbir token üreten koda bağlanmaz (muhakeme bağlanan istemcide, ADR-0007).
 *
 * <p>Faz 19: ön yüz için çizilmiş görünüm ({@link #gorunum()}): giriş bloğu ve alıştırma bölümleri
 * {@link MarkdownCizici} ile güvenli HTML'e çevrilir (ham HTML kaçışlı, {@code javascript:} gibi şemalar atılır).
 * İçerik açılışta yüklenip değişmediğinden görünüm bir kez çizilir. MCP ham {@link #kategoriler()}'i kullanır.
 */
@Service
public class AtolyeKatalogService {

    /** Atölye içeriğindeki repo-göreli bağlantıların çözüldüğü dizin. */
    static final String TABAN_DIZIN = "content/prompt-atolyesi";

    private final AtolyeRepo atolyeRepo;
    private final List<AtolyeKategoriGorunumu> gorunum;

    public AtolyeKatalogService(AtolyeRepo atolyeRepo, KaynakRepo kaynakRepo) {
        this.atolyeRepo = atolyeRepo;
        MarkdownCizici cizici = new MarkdownCizici(kaynakRepo);
        this.gorunum = atolyeRepo.kategoriler().stream().map(k -> ciz(k, cizici)).toList();
    }

    public List<AtolyeKategori> kategoriler() {
        return atolyeRepo.kategoriler();
    }

    /** Ön yüz görünümü: metinler güvenli HTML (bkz. sınıf açıklaması). */
    public List<AtolyeKategoriGorunumu> gorunum() {
        return gorunum;
    }

    private static AtolyeKategoriGorunumu ciz(AtolyeKategori k, MarkdownCizici cizici) {
        return new AtolyeKategoriGorunumu(k.slug(), k.baslik(), k.aciklama(), html(cizici, k.giris()),
                k.alistirmalar().stream().map(a -> ciz(a, cizici)).toList());
    }

    private static AtolyeAlistirmaGorunumu ciz(AtolyeAlistirma a, MarkdownCizici cizici) {
        return new AtolyeAlistirmaGorunumu(a.id(), a.teknik(), a.kotuOrnek(), a.aiDegerlendir(),
                html(cizici, a.gorev()), html(cizici, a.ipucu()), html(cizici, a.idealCozum()), html(cizici, a.neden()));
    }

    private static String html(MarkdownCizici cizici, String md) {
        return md == null || md.isBlank() ? "" : cizici.html(md, TABAN_DIZIN);
    }
}
