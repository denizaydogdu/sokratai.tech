package tr.velzon.aiogretmen.repo;

import tr.velzon.aiogretmen.types.KutuphaneGrubu;
import tr.velzon.aiogretmen.types.KutuphaneKatalogu;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * {@code content/kutuphane.md}: Mimarın Kütüphanesi grup kataloğu (Faz 16). Açılışta bir kez okunur.
 *
 * <p>Biçim: frontmatter ({@code baslik}, {@code aciklama}; {@link Onbilgi}) + gövdede her grup için
 * {@code ## <kod> | <Ad>} başlığı ve altında bir paragraf açıklama. Dosya sırası grup sırasıdır. İlk başlıktan önceki
 * metin yok sayılır. HTML yorumları ({@code <!-- … -->}) her yerden atılır: yorumdaki bir {@code ## x | Y} grup olmaz,
 * grup altındaki bakımcı notu açıklamaya girmez. Kod {@code ^[a-z0-9-]+$} ve benzersiz, ad boş değil; değilse açılış dosya adıyla durur.
 * Dosya yoksa katalog boştur (kütüphane isteğe bağlı; üyelik denetimi {@code service/KutuphaneService}'te).
 */
@org.springframework.stereotype.Repository
public class KutuphaneRepo {

    static final Pattern KOD = Pattern.compile("^[a-z0-9-]+$");
    /** HTML yorumu (çok satırlı da olabilir): ayrıştırmadan ÖNCE gövdenin her yerinden atılır. */
    private static final Pattern YORUM = Pattern.compile("<!--[\\s\\S]*?-->");

    private final KutuphaneKatalogu katalog;

    @org.springframework.beans.factory.annotation.Autowired
    public KutuphaneRepo(tr.velzon.aiogretmen.config.AppProperties props) {
        this(Path.of(props.contentDir()).resolve("kutuphane.md"));
    }

    public KutuphaneRepo(Path dosya) {
        this.katalog = yukle(dosya);
    }

    public KutuphaneKatalogu katalog() {
        return katalog;
    }

    private static KutuphaneKatalogu yukle(Path dosya) {
        if (!Files.isRegularFile(dosya)) {
            return KutuphaneKatalogu.bos();
        }
        String icerik;
        try {
            icerik = Files.readString(dosya);
        } catch (IOException e) {
            throw new UncheckedIOException("kütüphane kataloğu okunamadı: " + dosya, e);
        }
        Onbilgi.Ayrik ayrik = Onbilgi.ayir(icerik);
        Map<String, String> fm = ayrik.alanlar();
        return new KutuphaneKatalogu(fm.getOrDefault("baslik", ""), fm.getOrDefault("aciklama", ""),
                gruplar(YORUM.matcher(ayrik.govde()).replaceAll(""), dosya.getFileName().toString()));
    }

    private static List<KutuphaneGrubu> gruplar(String govde, String dosyaAdi) {
        List<KutuphaneGrubu> gruplar = new ArrayList<>();
        Set<String> kodlar = new HashSet<>();
        String kod = null;
        String ad = null;
        StringBuilder aciklama = new StringBuilder();
        for (String satir : govde.split("\n", -1)) {
            if (satir.startsWith("## ")) {
                if (kod != null) {
                    gruplar.add(new KutuphaneGrubu(kod, ad, tekParagraf(aciklama)));
                }
                String baslik = satir.substring(3).strip();
                int ayrac = baslik.indexOf('|');
                if (ayrac < 0) {
                    throw new IllegalStateException(dosyaAdi + ": grup başlığı '## <kod> | <Ad>' biçiminde olmalı: '"
                            + baslik + "'");
                }
                kod = baslik.substring(0, ayrac).strip();
                ad = baslik.substring(ayrac + 1).strip();
                if (!KOD.matcher(kod).matches()) {
                    throw new IllegalStateException(dosyaAdi + ": grup kodu yalnız küçük harf, rakam ve '-' içerebilir: '"
                            + kod + "'");
                }
                if (ad.isEmpty()) {
                    throw new IllegalStateException(dosyaAdi + ": '" + kod + "' grubunun adı boş");
                }
                if (!kodlar.add(kod)) {
                    throw new IllegalStateException(dosyaAdi + ": grup kodu tekrarlanıyor: '" + kod + "'");
                }
                aciklama.setLength(0);
            } else if (kod != null) {
                aciklama.append(satir).append('\n');
            }
        }
        if (kod != null) {
            gruplar.add(new KutuphaneGrubu(kod, ad, tekParagraf(aciklama)));
        }
        return gruplar;
    }

    /** Açıklama tek paragraftır: satır sonları ve boşluklar tek boşluğa iner. */
    private static String tekParagraf(CharSequence metin) {
        return metin.toString().replaceAll("\\s+", " ").strip();
    }
}
