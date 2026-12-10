package tr.velzon.aiogretmen.service;

import tr.velzon.aiogretmen.repo.SahneBicimi;

import java.util.Optional;
import java.util.function.UnaryOperator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Etkileşimli ders çitlerini HTML'e çizer (ADR-0024): ```sahne → adım listeli diyagram, ```sicaklik → olasılık tablosu.
 * {@link MarkdownCizici} commonmark çıktısındaki kaçışlı kod bloklarını ({@code language-sahne},
 * {@code language-sicaklik}) bu sınıfa verir; biçim {@link SahneBicimi}'nde tanımlıdır.
 *
 * <p>JS'siz çıktı TAMDIR (ilerleyici geliştirme): sahnede bütün diyagram ve numaralı adım listesi, oyun alanında
 * sıcaklık 1 olasılık tablosu görünür. Uygulama ({@code app.js}) aynı işaretlemeyi Geri/İleri düğmeleri ve kaydırıcıyla
 * zenginleştirir; herkese açık sayfalarda ({@code script-src 'none'}) bu çıktı olduğu gibi kalır.
 *
 * <p>Güvenlik: SVG {@link SvgSuzgeci} izin listesinden geçmezse ya da çit biçime uymazsa blok AÇILMAZ, kaçışlı kod
 * bloğu olarak kalır (```svg çitiyle aynı davranış). Sarmalayıcıdaki {@code class} ve {@code data-*} öznitelikleri
 * içerikten değil bu sınıftan gelir; içerikten gelen her metin kaçışlıdır, adım metinleri ise çağıranın verdiği
 * güvenli markdown çizicisinden ({@code escapeHtml} + {@code sanitizeUrls}) geçer.
 */
public final class SahneCizici {

    static final Pattern SAHNE_BLOGU =
            Pattern.compile("<pre><code class=\"language-sahne\">(.*?)</code></pre>", Pattern.DOTALL);
    static final Pattern SICAKLIK_BLOGU =
            Pattern.compile("<pre><code class=\"language-sicaklik\">(.*?)</code></pre>", Pattern.DOTALL);

    private SahneCizici() {
    }

    /**
     * @param html      commonmark çıktısı (escapeHtml açık)
     * @param adimCiz   tek bir adımın markdown metnini satır içi güvenli HTML'e çeviren işlev (dış {@code <p>} yok);
     *                  adım satır içi metin değilse {@code null} döner ve sahne açılmaz
     * @return sahne ve sıcaklık blokları açılmış HTML; uymayan bloklar dokunulmadan kalır
     */
    public static String ac(String html, UnaryOperator<String> adimCiz) {
        if (html == null || !html.contains("language-s")) {
            return html;
        }
        String s = degistir(html, SAHNE_BLOGU, govde -> sahneHtml(govde, adimCiz));
        return degistir(s, SICAKLIK_BLOGU, SahneCizici::sicaklikHtml);
    }

    static Optional<String> sahneHtml(String govde, UnaryOperator<String> adimCiz) {
        return SahneBicimi.sahne(govde).flatMap(s -> {
            String svg = SvgSuzgeci.yorumsuz(s.svg());
            if (!SvgSuzgeci.guvenliMi(svg)) {
                return Optional.empty();
            }
            int n = s.adimlar().size();
            StringBuilder sb = new StringBuilder(svg.length() + 512);
            sb.append("<figure class=\"sahne\" data-sahne=\"").append(s.onek()).append("\" data-adim-sayisi=\"")
                    .append(n).append("\">\n<figcaption class=\"sahne-baslik\">").append(kac(s.baslik()))
                    .append(" <span class=\"sahne-not\">(").append(n).append(" adım)</span></figcaption>\n")
                    .append("<div class=\"sahne-tuval\">").append(svg).append("</div>\n")
                    .append("<ol class=\"sahne-adimlar\">\n");
            for (String adim : s.adimlar()) {
                String li = adimCiz.apply(adim);
                if (li == null) {
                    return Optional.empty(); // adım tek paragraflık satır içi metin değil (başlık, liste, alıntı)
                }
                sb.append("<li>").append(li).append("</li>\n");
            }
            return Optional.of(sb.append("</ol>\n</figure>").toString());
        });
    }

    static Optional<String> sicaklikHtml(String govde) {
        return SahneBicimi.sicaklik(govde).map(s -> {
            double[] p = s.olasiliklar(1.0);
            StringBuilder sb = new StringBuilder(1024);
            sb.append("<figure class=\"sicaklik\">\n<figcaption class=\"sicaklik-baslik\">").append(kac(s.baslik()))
                    .append("</figcaption>\n<p class=\"sicaklik-istem\">Model şu metnin devamını tahmin ediyor: <q>")
                    .append(kac(s.istem())).append(" …</q></p>\n")
                    .append("<table class=\"sicaklik-tablo\">\n<caption>Sıcaklık 1 iken sonraki token olasılıkları</caption>\n")
                    .append("<thead><tr><th scope=\"col\">Sonraki token</th><th scope=\"col\">Logit (ham puan)</th>")
                    .append("<th scope=\"col\">Olasılık</th></tr></thead>\n<tbody>\n");
            for (int i = 0; i < p.length; i++) {
                SahneBicimi.Aday a = s.adaylar().get(i);
                sb.append("<tr data-logit=\"").append(Double.toString(a.logit())).append("\"><td>").append(kac(a.metin()))
                        .append("</td><td>").append(SahneBicimi.sayi(a.logit())).append("</td><td>")
                        .append(SahneBicimi.yuzde(p[i])).append("</td></tr>\n");
            }
            return sb.append("</tbody>\n</table>\n</figure>").toString();
        });
    }

    private static String degistir(String html, Pattern blok, java.util.function.Function<String, Optional<String>> ciz) {
        Matcher m = blok.matcher(html);
        StringBuilder sb = new StringBuilder();
        while (m.find()) {
            String yerine = ciz.apply(kacissiz(m.group(1))).orElse(m.group());
            m.appendReplacement(sb, Matcher.quoteReplacement(yerine));
        }
        m.appendTail(sb);
        return sb.toString();
    }

    /** commonmark kod bloğu kaçışını çözer ({@link KaynakService#semalariAc} ile aynı sıra: {@code &amp;} en son). */
    static String kacissiz(String s) {
        return s.replace("&lt;", "<").replace("&gt;", ">").replace("&quot;", "\"").replace("&#39;", "'")
                .replace("&amp;", "&");
    }

    static String kac(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
