# Faz 25: Java ve Backend Temelleri dersi (mülakat içeriğinin genel kısmı sitede)

- **Durum:** KAPANDI (2026-12-26 arşivlendi; bütün adımlar canlıda). 25.0-25.7 bitti (2026-12-17): yedi bölüm, 240 konu açık, uygulama içinde de (sol menü bölümü); cevaplar kalıcı, soru başına AI açıklaması ziyaretçi anahtarıyla (25.7). 25.8 insan gözü okuması bitti (iki tur, 240 dosya). Karar: ADR-0026 ve ekleri.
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
- [x] 25.5 Kalan bölümler (2026-12-16, kullanıcı "devam" dedi): 01, 02, 04, 05, 06 ve 07 `content/temeller/` altına
      taşındı (`76ea76e`); işe alıma özgü 3 dosya (`257-online-kodlama-testleri`, `220-cicd-pipeline-banka`,
      `256-mulakat-anlatim-teknikleri`) mülakatta kaldı. 203 dosya 20 paralel ajanla ders diline çevrildi, her bölüm ayrı
      commit (`918002f`, `8991946`, `957b8b7`, `a6eee3b`, `3002bfc`, `56fda7d`). Brife ek kural: iş arama ve kişisel
      izler genelleştirildi (örnek vaka projesi "örnek test projesi", şirket adı geçen kod adları `CustomWorld`,
      `TEST_PHONE`; `tr.velzon` paketi ve `velzon.test` alanı `tr.ornek`/`ornek.test`). Ardından 88 dosyada tutarlılık
      turu: "siz" hitabı "sen" oldu (alıntılanan arayüz metni ve başkasının sözü aynen kaldı), "jeton" yerine "token",
      "ödünleşme" yerine "ödünleşim" (kılavuz sözlüğü), konu anlatımında "Doğru cevap" ifadesi "Doğru yanıt" (cevap gizleme
      denetimi yalnız `<details>` içinde "Doğru cevap" bekler). Sonuç: 7 alan, 240 konu, 1.449 soru; uzun çizgi, yasak
      iz, şık ve soru kimliği değişimi sıfır. Bir ajan 121'deki SVG alt yazısının metinle çeliştiğini bulup düzeltti
      (prefetch açlığı: mesajlar yavaş işçide birikir). Mülakat sızıntı testinin nöbetçi başlığı, artık bilerek açık olan
      Java konusundan kapalı kalan iki konuya taşındı.
- [x] 25.5b (2026-12-17) Çatı adı "Yazılım Temelleri" (ileride .NET, Rust; ADR-0026 eki), sol menüde `/temeller`
      bağlantı satırı (25.6'da uygulama içi görünümle değişti); 207 numaralı konu ödev metni
      dilinden ekip kod inceleme pratiğine çevrildi (%15 ağırlık ve "demo" çıktı; 195, 141, 260 zaten iş ortamı dilinde).
- [x] 25.6 (2026-12-17) Uygulama içi görünüm (ADR-0026 eki): sol menüde ayrı bölüm, orta panelde konu akordeonu ve
      etkileşimli sorular (cevap kaydı yok), `GET /api/temeller[/<alan>/<konu>]`, derin bağ, arama ve karşılama kartı;
      JS'siz sayfalarda "uygulamada çalış" bağlantısı ve site renginde bağlantılar. İlk denemedeki "sol menüden JS'siz
      sayfaya bağlantı" kullanıcı tarafından reddedildi (uygulamadan çıkılıyordu).
- [x] 25.7 (2026-12-17) Kalıcı cevap ve AI açıklaması (ADR-0026 eki): `temel_cevap` tablosu ((kullanıcı, soru) başına
      tek satır, benzersiz dizin; çift tıkta UPDATE, INSERT, çakışmada UPDATE), `GET /api/temeller/cevaplar`,
      `POST /api/temeller/cevap`, `DELETE /api/temeller/cevap/<soruId>` (kimlik `KullaniciBaglami`'ndan, doğru şık
      sunucuda); Sıfırla ve 180 gün temizliği siler, gizlilik sayfası güncellendi. `POST /api/temeller/acikla`
      (`TemelAciklamaService`, `prompts/temel-acikla.st`, `Islem.TEMEL_ACIKLAMA`): sitede yalnız ziyaretçi anahtarıyla
      (yoksa 400 `ANAHTAR_GEREKLI`). Sitede hız sınırı: yazmalar "cevap", açıklama "degerlendir" kovasında. Ön yüz:
      açılışta kayıtlı cevaplar yüklenir, seçim ve "yeniden çöz" sunucuya sırayla yazılır (ekran önce yerelde güncellenir),
      "🤖 AI ile açıkla" düğmesi, AI metni yalnız `textContent` ile. Testler: `TemelCevapServiceTest`,
      `TemelAciklamaServiceTest`, `SiteTemelCevapTest`, `OnYuzDavranisTest` (yeniden yüklemede kalır, AI düğmesi).
- [x] 25.8 İnsan gözüyle okuma, 238 dosyanın TAMAMI (kullanıcı 2026-12-17: "tüm yazılımları bir insan gibi yazılmış
      olduğunu tek tek kontrol et"). Yöntem Faz 22'nin aynısı (`completed/faz-22-insan-gozuyle-dil-okumasi.md`
      "Okuma kuralları"), dosyalar boyuta göre 22 pakete bölünür, her paket bir okuyucu ajan; ek kurallar aşağıda.
      Özellikle bakılacaklar (eski not): `195-tech-lead-davranissal`, `207-ai-hesap-verebilirligi-code-review`,
      `260-bulut-temelleri` "dürüst köprü" bölümü, `141-system-design-iskelet`.
      SONUÇ (2026-12-17): iki tur. Tur 1: 22 okuyucu ajan, ~2.000 dil düzeltmesi (çeviri kokusu, yüklemsiz/kopuk
      cümle, yanlış kelime, mülakat kalıntısı, SVG'de İngilizce kalan metin). Tur 2: 4 ajan, bölümler arası terim birliği
      (iplik→thread, tireli tamlama→tiresiz, takas→ödünleşim, availability→kullanılabilirlik, coupling→bağlaşım,
      production "üretim"→canlı ortam, failover→yedeğe geçiş, hash slot, strangler fig/ACL, graceful shutdown, rolling
      update; kılavuz §3'e eklendi), küçük harfle başlayan ~480 🤖 notu büyütüldü, raporlardaki teknik şüpheler doğrulanıp
      kesin olanlar düzeltildi (ör. 117 Avro BACKWARD/FORWARD yönü, 108 unclean leader election, 74 Boot 2 tabanı Java 8,
      232 ETag+If-Match, 188 Mockito 5 inline, 58 StructuredTaskScope Java 25 API, 61 nesilsiz ZGC JDK 24'te çıktı,
      60/61 kaçış analizi = skaler değişim, 98 dört çağrı biçimi gRPC'nin, 153 SVG sayım hatası, 06 String iç tamponu).
      Doğru harfi, şık sırası, kod bloğu, yapı satırı değişmedi (betikle HEAD'e karşı denetlendi); metni değişen ~230
      şıkta kayıtlı cevaplar bilerek sıfırlandı (25.7 aynı gün yayına girdi). 240 dosya, ~3.800 satır.
      Kullanıcı kararına bırakılan içerik soruları: 196-207 okurun göremediği örnek projeye (REVIEW.md, ödev gereksinim
      kodları) yaslanıyor; 195 baştan sona davranışsal mülakat kurgusunda; 261 "TDD yapıyor musun?" bölümü; 141 dakika
      bütçeleri; 260 "dürüst köprü"; 185 "bu projede (ADR-0004)" atfı; 102 config önceliği uzman doğrulaması.
      KARAR (2026-12-17, `d221222`): kullanıcı kararı uygulayıcıya bıraktı, hepsi kapandı.
- [x] Sonraki eklemeler (2026-12-23, `3194318`): 297-301 numaralı beş konu ve 186 akış işleme eki; toplam 245 konu.

### 25.8 okuma kuralları (temeller dosyalarına özgü, Faz 22 kurallarına EK)

1. **Ölçüt:** metin, konuyu bilen bir Türk mühendisin bir meslektaşına yazdığı gibi okunmalı. Düzeltilen şeyler:
   çeviri kokusu ve İngilizce söz dizimi; yapay zekâ kokan kalıplar (her paragrafı "Kısacası/Özetle" ile bağlamak,
   art arda aynı kalıpla açılan maddeler, gereksiz kalın yazı yağmuru, içi boş abartı: "kritik öneme sahiptir",
   "oyunun kurallarını değiştirir", "güçlü bir araçtır"); yarım, devrik, yüklemsiz cümle; yanlış ek ve yazım;
   kalıntı mülakat çerçevesi ("mülakatta", "görüşmeci", "kıdem göstergesi"); hitap tutarsızlığı (metin okura "sen"
   diye seslenir).
2. **En küçük düzeltme:** teknik iddia, sayı, kod, doğru cevap DEĞİŞMEZ; üslup baştan yazılmaz. Emin olunmayan teknik
   nokta düzeltilmez, raporda "şüpheli" olur.
3. **Yapı satırlarına dokunulmaz:** frontmatter, `# <soru-id> | <Zorluk>` satırları, `## Soru`, `## A`..`## D`,
   `## Doğru` ve altındaki harf, `## Açıklama`, `### ...` bölüm başlıkları (metni düzeltilebilir, sırası ve düzeyi
   değişmez), kod blokları, satır içi kod, SVG yapısı (yalnız `<text>` içeriği düzeltilebilir), bağlantı adresleri.
4. **Şık metni:** yalnız gerçekten bozuksa düzeltilir (şık metni değişince o soruya kayıtlı cevaplar sıfırlanır, 25.7
   `soru_imza`). Şıklar yeniden sıralanmaz; bir şık doğru cevabı ele veren bir ipucuna dönüşmez. `🤖` notları
   düzeltilebilir (imzaya girmez).
5. **Rapor:** dosya başına düzeltme sayısı ve en temsilî birkaç "önce → sonra"; ayrı listede "şüpheli, dokunmadım"
   (teknik doğruluk sorusu) ve kullanıcının karar vermesi gereken gerçek içerik sorunları.

## Doğrulama

- `./mvnw -Dtest=IcerikYazimKurallariTest test` (`content/temeller` kapsamda)
- Temeller sayfa testleri; `MimariTestleri`; tam `./mvnw verify` push öncesi bir kez
