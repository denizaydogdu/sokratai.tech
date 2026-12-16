# Faz 25: Java ve Backend Temelleri dersi (mülakat içeriğinin genel kısmı sitede)

- **Durum:** pilot bitti (2026-12-16; `e94503e`, `99d30ed`, `3026fa1`), push ve dağıtım kullanıcıda; kalan bölümler 25.5. Karar: ADR-0026.
- **İstek (kullanıcı):** 2026-12-05 "Mülakat modülünün genel kısmını Java/Spring/Backend temelleri dersine çevirip sitede
  aç, yapılacaklara ekle"; 2026-12-16 "başla, adım adım".

## Kapsam

- **Açılacak:** 01 temel Java, 02 ileri Java/JVM, 03 Spring, 04 mikroservis, 05 mimari/system design, 06 uzmanlık
  (dosya dosya bakılır), 07 QA. Toplam yaklaşık 250 dosya.
- **Kapalı kalır (taşınmaz, sunucuda okunmaz):** 08 banka, 09 havacılık, 10 ödeme, 11 gerçek mülakat soruları,
  12 .NET kartlı ödeme, 14 iş ilanı; 13 test mühendisi duruma göre; 06'dan kişisel/mülakat odaklılar
  (`220-cicd-pipeline-banka`, `256-mulakat-anlatim-teknikleri` vb.).

## Dil dönüşümü kuralları (her dosya)

1. Uzun çizgi (—) kalmaz: yazım kılavuzu §'e göre iki nokta, yeni cümle, virgül ya da parantez.
2. `### Mülakatta ne sorulur?` (ve `### Mülakatta ne sorulur / tuzaklar`) → `### Sık karıştırılanlar ve tuzaklar`.
3. "Mülakatta şöyle anlat", "mülakatta en çok sorulan", "kıdem göstergesi" çerçevesi ders diline döner ("en sık
   karıştırılan nokta", "işte ayırt edici nokta"); soru metinlerindeki "Bir mülakatta ... soruluyor" sahnesi iş
   sahnesine döner ("Bir kod incelemesinde ...", "Ekip arkadaşın soruyor ..."). Teknik içerik, şıklar ve doğru cevap
   DEĞİŞMEZ.
4. Çeviri kokan cümle düzeltilir; terimler kılavuz sözlüğüyle tutarlı. SVG'ler CSP-temiz kalır (`<style>`/`class` yok).
5. `alan.md`: başlıktan "Kademe N ·" öneki kalkar.

## Adımlar

- [x] 25.0 ADR-0026 + bu plan; `03-spring-boot` → `content/temeller/03-spring-boot` (`git mv`)
- [x] 25.1 Pilot dil dönüşümü: `content/temeller/03-spring-boot` (38 dosya, ~110 bin kelime). Sonuç (2026-12-16): 599 uzun
      çizgi, 37 "Mülakatta ne sorulur?" başlığı ve ~95 mülakat çerçevesi cümlesi ders diline döndü; birkaç küçük teknik düzeltme
      (71 `@Qualifier`/`@Primary` sırası tutarlı, 86 "şifrelenmiş" → "hash'lenmiş parola", 72 AOP terimi). Doğru şık,
      soru kimliği ve şık başlığı satırlarında değişiklik yok. Süre: 4 paralel ajan, ~4 dk; insan gözü okuması kullanıcıda.
      Bilinçli: 92, 93, 94 iki diyagramlı kalır (3 diyagram kuralı `content/kaynaklar/` içindir)
- [x] 25.2 Kod: koşulsuz `TemellerRepo` (MulakatRepo ayrıştırıcısıyla `content/temeller/`), JS'siz `/temeller`,
      `/temeller/<alan>`, `/temeller/<alan>/<konu>` sayfaları (çerezsiz, açılışta üretilir), sitemap, `llms.txt`,
      `/dersler` ve uygulamadaki giriş bağlantısı, güvenlik yapılandırması; testler
- [x] 25.3 İnceleme (2026-12-16): Codex bulgu yok; `qa-code-reviewer` 2 küçük bulgu, ikisi de kapandı: (1) boş ya da
      geçersiz slug'lı temeller içeriği artık açılışı durdurur (eskiden sessizce süzülüyordu, alt bilgideki `/temeller`
      bağlantısı 404'e gidebilirdi), (2) belgelerdeki eski test ve sitemap sayıları. Önerilen test boşlukları da kapandı:
      kötü niyetli işaretleme kaçışı ve alanlar arası gezinme (`TemellerSayfalariTest`). `./mvnw verify`: 790 test, 0 hata,
      6 atlanan, 67 Playwright
- [x] 25.4 Pilot ölçümü (2026-12-16): 38 dosya, 4 paralel ajanla yaklaşık 4 dakika, ajan başına 9-10 dosya. Her
      düzeltme bağlama bakılarak tek tek yazıldı, tam eşleşme şartıyla uygulandı. Yapısal denetim (doğru şık, soru kimliği,
      şık başlıkları değişmedi; uzun çizgi, "mülakat", `<style>`/`class` sıfır) makinece yapılır. Kalan iş insan gözü
      okumasıdır. **Kalan bölümlerin planı:** her bölüm ayrı commit, aynı brif (`git mv` + 4 ajan + makine denetimi):
      01 temel Java, 02 ileri Java/JVM, 04 mikroservis, 05 mimari, 07 QA; 06 önce dosya dosya ayıklanır (kişisel ve
      mülakat odaklı dosyalar taşınmaz). 13 test mühendisi kullanıcı kararına bağlı.
- [ ] 25.5 (kullanıcının pilotu okuması ve "devam" demesinden sonra) Kalan bölümler, sonra uygulama içi görünüm ve ziyaretçi anahtarıyla AI açıklaması (ayrı karar)

## Doğrulama

- `./mvnw -Dtest=IcerikYazimKurallariTest test` (`content/temeller` kapsamda)
- Temeller sayfa testleri; `MimariTestleri`; tam `./mvnw verify` push öncesi bir kez
