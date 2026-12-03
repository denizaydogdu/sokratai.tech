# Faz 17: Dış incelemelerin süzülmesi ve düzeltmeler

- **Durum:** bitti (2026-12-02). Faz 16 BEKLEMEDE (kullanıcı kararı).

## Context

Kullanıcı sokratai.tech'i dört ayrı araca/kişiye taratıp rapor aldı; bir kullanıcı da okuma panelinde `.md`
bağlantılarının açılmadığını ekran görüntüsüyle bildirdi. Raporlardaki iddiaların hepsi doğru değil ("hepsini
yapacağız diye bir şey yok"). Üç Explore ajanı her iddiayı koda ve canlı siteye karşı doğruladı. Bu plan yalnız
**doğrulanmış** sorunları fazlara böler; yanlış ya da bilinçli kararla çelişen öneriler gerekçesiyle elenir.
Faz 16 (Mimarın Kütüphanesi) kullanıcı kararıyla BEKLEMEDE kalır; bu plan ona dokunmaz.

## Doğrulama özeti (iddia → gerçek)

**Yanlış iddialar (yapılmayacak, yalnız yanıltan metin düzeltilecek):**
- "İlerleme yalnız tarayıcıda": YANLIŞ, sunucuda `aio_ziyaretci` çereziyle (ADR-0017) + ilerleme kodu. Ama kılavuz
  ve `llms.txt` (`AcikDersController.java:311`) "tarayıcıda tutulur" diyor; inceleyicileri bu yanıltmış → metin düzelir.
- "JS kapalıyken yalnız Yükleniyor…": YANLIŞ (`<noscript>` + "📚 Ders içeriği" → `/dersler` var).
- "Anahtarsız görev işaretlenemiyor": YANLIŞ (`ISARETLE_METNI`, `app.js:262`).
- "Sitemap/robots/meta/canonical/Course şeması yok": YANLIŞ (hepsi var; `Course` + `LearningResource` JSON-LD).
- "Kapalı ai.velzon.tr'ye yönlendiriyor": YANLIŞ (yalnız geçmiş zaman + kapanış notu).
- "Faz 0 önkoşul": metinler var ama haritada önkoşul olarak anılmıyor (kısmen doğru).

**Bilinçli kararlarla çelişen öneriler (yapılmayacak, gerekçe ADR'de):** hesap/bulut senkron (ADR-0017: girişsiz;
ilerleme zaten sunucuda), anahtarsız ücretsiz AI (maliyet site sahibine düşer; ADR-0017), topluluk/forum, sertifika,
portföy, adaptif AI, beceri analitiği, sosyal kanıt, fiyatlandırma sayfası (ücretsiz ve girişsiz). Araç kullanım
dersleri ve Kubernetes laboratuvarı zaten ertelendi.

**Doğrulanmış sorunlar:** aşağıdaki fazlar.

## Fazlar (her faz ayrı commit; kod ve içerik ayrı commit; her fazdan sonra verify → onayla yayın)

### 17.1 Hatalar (P0, kod + test, TDD)
1. **Okuma panelinde `.md` bağlantıları 404** (23 metin / 273 bağlantı). Neden: `KaynakService.oku`
   (`service/KaynakService.java:36-55`) düz commonmark render eder; bağlantı çevirisi yalnız herkese açık sayfadaki
   `AcikDersService.html`/`baglantiCoz` (`service/AcikDersService.java:93-141`) içinde. Düzeltme:
   - Ortak bileşen: `baglantiCoz` + `sanitizeUrls` mantığını service katmanında küçük bir sınıfa çıkar (ör.
     `service/MarkdownBaglantiCozucu`), hem `AcikDersService.html` hem `KaynakService.oku` hem `MufredatService:98`
     (`dersHtml`) kullansın → `href="/kaynak/<slug>"`.
   - `app.js`: `okumaDraweriAl` (459-491) içinde gövdeye tek delege `click` dinleyicisi; `a[href^="/kaynak/"]` →
     `preventDefault`, slug'ı `durum.kaynaklar`'da bul, `kaynakDrawerYukle(...)` (516) ile aynı panelde aç; dış
     `https:` bağlantılarına `target="_blank" rel="noopener"`.
   - Test önce: `/api/kaynak/{slug}` `html` ve `/api/hafta/{n}` `dersHtml` için "göreli href yok" testi
     (`SiteAcikDersSayfalariTest:281-300` regex'i yeniden kullan, tüm kaynaklar üzerinde); Playwright: drawer'da
     bağlantıya tıkla → hedef metin aynı panelde açılır, sayfa değişmez.
2. **"Hafta N ile devam et" kilitli haftaya götürebiliyor**: `ilkAcik` (`app.js:2153`) quiz'i yok sayar; haftanın
   bitme kuralını (`app.js:324-330`: görev %100 VE quiz ≥ 60) kullanacak biçimde düzelt + Playwright/kaynak testi.
3. **Yanıltıcı depolama metni**: kılavuz §5 ve `llms.txt` "ilerleme bu tarayıcıda tutulur" → "ilerlemen sunucuda,
   bu tarayıcıdaki çerezle eşleşir; başka cihaza ilerleme koduyla taşırsın; 180 gün gelmezsen silinir".

### 17.2 Erişilebilirlik ve mobil (kod)
- Klavye: sol menü `.layer`, gün başlığı `.day-head`, quiz `.opt` → `button` öğesi (ya da `role`+`tabindex`+
  Enter/Space); görünür odak halkası (`style.css:21` değeri çok soluk); `outline:none` olan girdilere `:focus-visible`.
- Kırılım uyumu: JS menü kapama eşiği 900px ↔ CSS 860px (`app.js:91`, `style.css:52-65`) tek değer.
- Mobilde sohbet: dersin altına düşen panel için sabit "AI Öğretmen" düğmesi (panele kaydırır/açar).
- İlk açılış kılavuzu: üstte kapatma düğmesi; "görüldü" bayrağı kapanınca yazılır; derin bağla (`?hafta=`) gelene
  açılmaz; metin kısaltılır (3 adım + "ayrıntı" katlı).
- Kilitli hafta karşıtlığı (`opacity:.45`) AA'ya çekilir.
- Testler: Playwright klavye ile hafta seç / gün aç / quiz şıkkı seç; mobil genişlikte sohbet düğmesi.

### 17.3 Güven sayfaları ve AI bildirimi (kod + içerik; metin kullanıcı onaylı)
- JS'siz `/hakkinda` (kim yaptı, amaç, ücretsiz/girişsiz, kaynak kodun herkese açık deposu, geri bildirim yolu) ve
  `/gizlilik` (olgusal: çerez + sunucuda ilerleme, 180 gün silme, GA4 ve ne gönderilmediği, anahtarın tarayıcıda
  kalması ve ADR-0019 riski, AI'ın yapay zekâ olduğu ve hata yapabileceği). `TaramaYolu`'na ekle (çerezsiz),
  sitemap, alt bilgi bağlantıları (`AcikSayfa.java:96-99`) + uygulamaya küçük alt bilgi.
- Sohbet paneline sabit not: "AI Öğretmen bir yapay zekâdır, hata yapabilir"; `prompts/sistem-kimlik.st`'ye
  sorulduğunda yapay zekâ olduğunu söyleme kuralı.
- Testler: sayfalar 200 + çerezsiz + başlık benzersiz + mülakat yok.

### 17.4 SEO ve okuma deneyimi (kod)
- JSON-LD `dateModified` (kaynak `tarih`; ders sayfaları için içerik tarihi yoksa yok), `BreadcrumbList`; gün ve
  kaynak sayfalarında h1→h3 atlaması düzeltilir.
- Kaynak metinlerinde tahmini okuma süresi + başlıklardan içindekiler (drawer ve `/kaynak/<slug>`).
- `/dersler`'den Prompt Atölyesi'ne bağlantı (uygulamada `?alan=atolye` derin bağı).
- Uygulama içi basit arama: kaynak ve gün başlıklarında süzme (istemci tarafı, mevcut `durum.kaynaklar`).
- `og:image` yalnız kullanıcı isterse (ikili dosya → sızıntı tarayıcısı izin listesi onayı gerekir).

### 17.5 İçerik düzeltmeleri (içerik, paralel ajan + olgu kontrolü)
- Hafta 10 kimliği: `program.md:46` ve `program-2026-guncelleme-raporu.md:171-173` "The Hard Parts" → gerçek hafta
  (Advice Process); `fosa-tartisma-sorulari.md` FoSA 14–18 etiketleri; saga/veri sahipliği boşluğu Faz 16 "veri
  tutarlılığı" metnine yönlendirilir (not olarak).
- Tarihi geçmiş mevzuat: `ai-yonetisim-uyum.md` (27-28, 224-235, 248, 455-458, 496) ve rapor (146-147, 222-233):
  güncel durum web'den doğrulanıp geçmiş zamana çevrilir (AI Act Md. 50, GPAI, Omnibus, CRA).
- Herkese açık okura kafa karıştıran izler: `harness-mekanigi.md:3,35-37` yazarın kendi kurulumu → genelleştir;
  depo dosyası anan derslere (ör. `hafta-01/gun-1`) depo bağlantısı `github.com/denizaydogdu/sokratai.tech`;
  `hafta-04/gun-3` "senin projende ArchUnit zaten var" varsayımı; `hafta-02` sabit sayılar ("0001–0021", "~100 satır").
- Başlangıç Kılavuzu'na "Temeller Tazeleme" önkoşul notu; rapordaki "KRİTİK BOŞLUK" sırası (kapandı notu üstte).
- Bitirme projesi: `hafta-12/gun-5` için puanlı rubrik (tek kişilik program, "ekibe sun" → "kayıt al/yaz").
- Atıf: Görsel Özet metinleri ve `domain-storytelling.md`'ye "Kaynak ve lisans" bölümü (eser, yazar, bağlantı,
  "özet/çalışma metni, çeviri değil"); C4 için Simon Brown atfı.
- `fosa-tartisma-sorulari.md`: 144 çeviri soru → bölüm konularına bağlı özgün sorular (kitaptan alıntı yok),
  "çevrildi" ifadesi kalkar, kitaba atıf + bağlantı kalır; hafta etiketleri gerçek haftalara göre.
- Sonra: `IcerikYazimKurallariTest`, doğrulama betiği, bağımsız olgu kontrolü.

### 17.6 İçerik boşlukları (kullanıcı dördünü de seçti)
- Hafta 1–4 görsel özetleri: `hafta01-…` … `hafta04-…` (4 metin, kaynak konvansiyonu: 3 SVG, öz-sınav, şerh;
  mevcut `hafta05-nitelikler-modularlik.md` biçimini örnek al).
- Ajan güvenliği: `hafta-04/gun-4` dersine prompt injection ve ajan riskleri bölümü (görev listesi/sırası/türü
  değişmez); `llm-uygulama-guvenligi.md`'ye OWASP Agentic ASI01–10 eşleme tablosu (güncel liste web'den doğrulanır).
- DDD / stratejik tasarım: yeni kaynak metni `ddd-stratejik-tasarim.md` (bounded context, context map, ubiquitous
  language, alt alan türleri; etiket 6,9; `domain-storytelling.md`'ye bağlanır). Faz 16 açılırsa kütüphaneye üye olur.
- Öğrenci sözlüğü: kaynak metni `terim-sozlugu.md` (etiket 1–12; `docs/yazim-kilavuzu.md` §3 + derslerde geçen
  terimler; diyagramsız: AGENTS.md'deki "soru bankası/rapor türü" istisnası gibi, frontmatter'da not) + Başlangıç
  Kılavuzu'ndan bağlantı.

## Kararlar (kullanıcı, 2026-12-02)
- 17.3: Hakkında + Gizlilik (olgusal), geri bildirim = herkese açık deponun GitHub Issues sayfası; Kullanım koşulları
  YOK. Metin yayından önce kullanıcıya gösterilir, onaysız yayınlanmaz.
- FoSA soruları: kitaptan alıntı olmayan özgün sorularla yeniden yazılır (17.5); atıf ve bağlantı kalır.
- Sitede "Yaz" görevi: şimdilik olduğu gibi (ADR-0017); ayrı faz olarak sonra. `docs/tech-debt-tracker.md`'ye karar
  notu ("inceleme önerisi, ertelendi, neden").
- 17.6'nın dört maddesi de bu plana dahil.

## İş parçacıkları (paralellik)
- Kod hattı (sıralı, `app.js` ortak dosya): 17.1 → 17.2 → 17.3 → 17.4. Her biri ana oturumda ya da tek uygulayıcı
  ajanla; `./mvnw` yalnız bu hatta koşar.
- İçerik hattı (paralel, yalnız `content/`; ajanlar `./mvnw` çalıştırmaz, her biri kendi dosyalarına dokunur):
  A) 17.5 düzeltmeleri (program.md, rapor, ai-yonetisim-uyum, harness-mekanigi, hafta-01/02/04/12 dersleri, atıf
  bölümleri); B) FoSA soruları yeniden yazımı; C) 4 görsel özet (2 ajan × 2); D) ajan güvenliği (hafta-04/gun-4 +
  llm-uygulama-guvenligi); E) DDD metni; F) sözlük. A ile D aynı dosyaya (`hafta-04`) dokunmaz: A yalnız `gun-3`.
- İçerik hattı bitince tek bağımsız olgu kontrolü ajanı, sonra düzeltmeler, sonra içerik commit'i (kod commit'inden ayrı).
- Yayın sırası: 17.1 tek başına önce yayınlanır (kullanıcıya görünen hata); kalanlar fazlar bittikçe.

## Doğrulama

- Her kod fazı: önce kırmızı test, `./mvnw verify` (şu an 542 test) yeşil, `MimariTestleri`; Playwright yeni
  senaryolar; qa-code-reviewer + Codex (güvenlik/yayın değişikliği olanlarda zorunlu, AGENTS.md OVERRIDE).
- 17.1 canlı kontrol: `curl /api/kaynak/harness-engineering-openai | grep 'href="[a-z]'` boş; tarayıcıda drawer
  bağlantısı aynı panelde açılır.
- İçerik fazları: doğrulama betiği + yazım testi + olgu kontrolü ajanı.
- Her faz sonu: commit (kod/içerik ayrı) → push (sızıntı taraması) → Dokploy Redeploy → canlı kontrol → vault.

## İlerleme
- [x] 17.1 (2026-12-02): `88cbb93` canlıda. Drawer bağlantıları `MarkdownCizici` ile `/kaynak/<slug>`, aynı panelde açılır, geri dönüş;
  `javascript:`/güvensiz SVG uygulama içi yolda da temizlenir; devam düğmesi quiz'i sayar; ilerleme metni düzeltildi. 552 test.
- [x] 17.2 (2026-12-02): klavye (button öğeleri, aria), görünür odak, kırılım 860 tek değer, ≤1200px "AI Öğretmen" düğmesi,
  kılavuz (üstte kapat, kapanınca bayrak, derin bağda açılmaz, kısaltıldı), kilitli öğeler AA. Mülakat şıkları seçilebilir div
  (role=button) kaldı: soru+şık kopyalama iş akışı. qa-code-reviewer: 1 önemli + 4 küçük bulgu kapandı. 564 test, 31 Playwright.
- [x] 17.5 + 17.6 içerik: 6 yeni metin (Hafta 1–4 görsel özet, DDD stratejik tasarım, terim sözlüğü), FoSA soruları özgün,
  ajan güvenliği (Hafta 4 Gün 4 + ASI01–10 tablosu), mevzuat güncel durum (Omnibus 2026/1744), atıflar, rubrik, depo bağlantısı,
  yazarın kişisel izleri ve gerçek adı örnekten çıkarıldı. Bağımsız olgu kontrolü: yüksek önemde hata yok, bulgular düzeltildi.
  Kaynak 43 → 49, sitemap 123.
- [x] 17.3 (2026-12-02): JS'siz `/hakkinda`, `/gizlilik` (`content/sayfalar/`, kullanıcı onaylı metin; işletici yalnız
  "Velzon"; sunucu Almanya, yedek yok, erişim logu kapalı); sohbet panelinde AI bildirimi, sistem prompt'unda kimlik kuralı (v3);
  Sıfırla sitede her şeyi siler (ziyaretçi + ai_kullanim); silinemeyen kişisel dizinde geri alma; gece yetim kimlik
  süpürmesi (yalnız `z-` + 22 karakter, bekçi INSERT ile yarışsız). qa-code-reviewer iki tur + Codex bulguları kapandı.
  582 test, 33 Playwright; PostgreSQL entegrasyonu 5/5.
- [x] 17.4 (2026-12-02): BreadcrumbList + kaynak tarihleri (JSON-LD), başlık düzeyi atlamaz (`b-` kimlikli başlıklar),
  okuma süresi + içindekiler (sayfa ve okuma paneli), `/dersler` → `/?alan=atolye`, uygulama içi arama (Türkçe katlama:
  "ai" → "AI", "kilavuz" → "Kılavuzu"). qa-code-reviewer: 1 önemli + 1 küçük bulgu kapandı. 599 test, 38 Playwright.
  `og:image` bilinçli olarak yok (ikili dosya, sızıntı tarayıcısı onayı gerekir).
- Karar (kullanıcı, 2026-12-03): sitenin yedeği alınmayacak; yedek sunucusu yok. Gizlilik sayfası bunu açıkça yazar ("silinen veri geri getirilemez").

## Sonraki iş (kullanıcı kararı 2026-12-02, ertelendi): depoyu "velzon" GitHub organizasyonuna taşımak
- Neden: herkese açık sayfalarda kişi adı geçmeyecek, işletici yalnız "Velzon"; ama geri bildirim ve depo bağlantılarının
  adresi (`github.com/denizaydogdu/sokratai.tech`) kişisel kullanıcı adını gösteriyor.
- Yapılacaklar: GitHub'da organizasyon + depo aktarımı (GitHub eski adresten yönlendirir); kodda `DEPO_URL`
  (`service/MarkdownCizici`), içerikteki depo bağlantıları (`content/hafta-01/gun-1.md`, `hafta-02/gun-1.md`, `hafta-04/gun-3.md`),
  README/AGENTS.md/ARCHITECTURE, hakkında/gizlilik sayfaları, `llms.txt`; Dokploy'un Git kaynağı.
- Dikkat (AGENTS.md "Repo ve yayın"): yerelde var olan `origin` remote'unun URL'si ÇEVRİLMEZ; yeni adresle YENİ bir remote
  adı eklenir (eski izleme ref'leri sızıntı kancasını yanıltmasın). Sızıntı taraması ve `eski-gecmis` kuralı aynen geçerli.
