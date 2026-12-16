package tr.velzon.aiogretmen.service;

import tr.velzon.aiogretmen.repo.ContentRepo;
import tr.velzon.aiogretmen.repo.KaynakRepo;
import tr.velzon.aiogretmen.repo.KutuphaneRepo;
import tr.velzon.aiogretmen.repo.SayfaRepo;
import tr.velzon.aiogretmen.repo.TemellerRepo;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Web testleri için en küçük {@link AcikDersService}: tek hafta/gün, boş kaynak ve sayfa dizinleri, {@code kok/temeller}.
 * Repo kurulumu burada (service katmanı) yapılır: web testleri repoya doğrudan erişemez (MimariTestleri).
 */
public final class AcikDersTestServisi {

    private AcikDersTestServisi() {
    }

    public static AcikDersService kur(Path kok) throws IOException {
        Path hafta = Files.createDirectories(kok.resolve("hafta-01"));
        Files.writeString(hafta.resolve("hafta.md"), "---\nhafta: 1\nbaslik: \"H1\"\nhedef: \"Hedef\"\n---\n");
        Files.writeString(hafta.resolve("gun-1.md"), "---\nhafta: 1\ngun: 1\nbaslik: \"G1\"\n---\n\n## Ders\n\nMetin.\n");
        Path kaynaklar = Files.createDirectories(kok.resolve("kaynaklar"));
        Path sayfalar = Files.createDirectories(kok.resolve("sayfalar"));
        return new AcikDersService(new ContentRepo(kok), new KaynakRepo(kaynaklar), new SayfaRepo(sayfalar),
                new KutuphaneService(new KaynakRepo(kaynaklar), new KutuphaneRepo(kok.resolve("kutuphane.md"))),
                new TemellerRepo(kok.resolve("temeller")));
    }
}
