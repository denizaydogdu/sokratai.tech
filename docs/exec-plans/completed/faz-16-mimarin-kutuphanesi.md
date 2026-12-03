# Faz 16: Mimarın Kütüphanesi

- **Durum:** bitti (2026-12-03; başlangıç 2026-11-29)
- **İstek (kullanıcı, 2026-11-28):** mimarın bilmesi gereken ana konular (Kubernetes, Kafka vb.) ayrı bir alanda.
  Kararlar: alan adı "Mimarın Kütüphanesi"; başlıklar kavram + ürün ("Olay Akışı ve Kafka"); ilk dalga 4 metin
  (veri tutarlılığı, olay akışı ve Kafka, Kubernetes temelleri, mimari stiller girişi); dil turu ikinci dalga.
- **Ön plan ve uygulayıcı görüşü:** `faz-15-sdlc-bosluk-metinleri.md` "Faz 16" bölümü.

## Veri modeli (karar)

- Üyelik ve grup, metnin kendi frontmatter'ında tek isteğe bağlı alan: `kutuphane: <grup-kodu>`. `etiketler` değişmez,
  metin haftasında da görünür (çoklu üyelik).
- Grup kataloğu `content/kutuphane.md`: frontmatter (`baslik`, `aciklama`) + gövdede `## <kod> | <Ad>` ve bir paragraf
  açıklama. Dosya sırası = grup sırası; kod `^[a-z0-9-]+$`, benzersiz. Grup içi sıra: başlık, Türkçe karşılaştırma.
- Fail-fast: bilinmeyen grup kodu kullanan metin açılışı durdurur (dosya adıyla). Katalog yok ve hiçbir metin alanı
  kullanmıyorsa kütüphane boş, menü satırı gizli.
- Neden: yeni metin = tek frontmatter satırı, yeni grup = katalogda bir başlık; sıra açık; yazım hatası açılışta yakalanır;
  üyelik iki yerde kopyalanmaz. Reddedilen: yalnız frontmatter (grup sırası koda gömülür), yalnız dizin dosyası (üyelik
  metinden kopuk).
- SEO: `/kutuphane/<slug>` sayfası YOK; her metnin tek kanonik adresi `/kaynak/<slug>`. `/kutuphane` yalnız dizin.
  llms-full yalnız dizini ekler, gövdeleri tekrarlamaz.

## Gruplar ve ilk üyeler

| Kod / Ad | Mevcut metinler | Faz 16 metinleri |
|---|---|---|
| `temeller` / Temeller | temel-solid, temel-clean-code, temel-design-patterns, temel-developer-testing, test-kalitesi-ai-cagi | yok |
| `mimari-stiller` / Mimari stiller ve API tasarımı | mikroservis-monolit-hatalar, api-tasarim-grpc, api-sozlesme-once | mimari-stiller-giris |
| `veri-dagitik` / Veri ve dağıtık sistemler | system-design-interview | veri-tutarliligi-idempotency, olay-akisi-kafka |
| `teslimat-isletim` / Teslimat ve işletim | teslimat-hatti-gozlemlenebilirlik, cloud-saglayici-turu | kubernetes-temelleri |
| `guvenlik` / Güvenlik | temel-secure-coding, tehdit-modelleme-stride | yok |

`llm-uygulama-guvenligi` ve hafta özet metinleri (`haftaNN-*`) dışarıda kalır (AI'a özgü / haftaya bağlı).

## Fazlar

- [x] **16.0 Kod (TDD, içerikten ayrı commit):**
  1. types: `Kaynak.kutuphane` (yoksa ""), `KutuphaneGrubu`, `KutuphaneKatalogu`, `KutuphaneBolumu`, `Kutuphane`.
  2. repo: `KaynakRepo` alanı okur; yeni `KutuphaneRepo` (`content/kutuphane.md`). Testler: alan okunur/yoksa boş; katalog
     sırası; eksik dosya = boş; tekrar/biçimsiz kod hata.
  3. service: `KutuphaneService` (doğrulama, gruplama, sıralama); `KaynakService.oku` alanı taşır; `AcikDersService`
     `/kutuphane`'yi sayfa yollarına ve sitemap'e ekler.
  4. web: `TaramaYolu.KUTUPHANE` (çerezsiz tarama listesi), `GET /api/kutuphane`, `AcikDersController` `/kutuphane` sayfası
     (JSON-LD CollectionPage, breadcrumb, benzersiz başlık), `/dersler` ve kaynak sayfasında bağlantı, llms.txt/llms-full dizini,
     alt bilgi bağlantısı.
  5. static: sol menüde `layer kutuphane` satırı (kaynaklardan biri üyeyse), `kutuphaneAc`/`kutuphaneCiz` (yalnız
     `el()`/textContent), `?alan=kutuphane` derin bağı, `analitikSayfa("Mimarın Kütüphanesi", "/kutuphane")`, CSS.
  6. Testler: `SiteAcikDersSayfalariTest` (sayfa, çerezsiz liste, başlık benzersizliği, sitemap formülü, llms, mülakat yok),
     `OnYuzDavranisTest` (menü + grup sırası, drawer açılır, üye haftasında da görünür, derin bağ), `SiteOnYuzIcerikTest`.
- [x] **16.1 Katalog ve etiketleme (içerik):** `content/kutuphane.md` + mevcut 13 metne `kutuphane:` satırı.
- [x] **16.2–16.5 Dört metin (paralel ajanlar, Faz 15 konvansiyonu):** veri-tutarliligi-idempotency (etiket 6,11),
  olay-akisi-kafka (6,11), kubernetes-temelleri (8,11), mimari-stiller-giris (6). Uygulayıcı görüşündeki başlıklar
  (outbox/inbox, sıra ve partition key, tüketici ayarları, retry topic/DLT, ShedLock/claim tablosu, migration geri
  uyumu, ORM tuzakları, bağlantı havuzu bütçesi, graceful shutdown) bu metinlere dağıtılır.
- [x] **16.6 Denetim:** doğrulama betiği, yazım/SVG testleri, bağımsız olgu kontrolü, qa-code-reviewer, `./mvnw verify`.
- [x] **16.7 Belgeler ve yayın:** README (özellik, frontmatter alanı, katalog biçimi, API, ağaç), ARCHITECTURE, AGENTS.md
  (ALWAYS satırı + test sayısı), `docs/kurulum-site.md` sitemap formülü, ADR-0020 "Sonuçlar" notu; commit (kod / içerik
  ayrı), push, Redeploy, canlı kontrol; vault.

## Sonuç (2026-12-03)

- Kod: `/kutuphane` (JS'siz, çerezsiz, JSON-LD CollectionPage + BreadcrumbList), `GET /api/kutuphane`, uygulamada
  "🏛 Mimarın Kütüphanesi" satırı ve `/?alan=kutuphane` derin bağı; katalog bilinmeyen grup kodunda açılışı durdurur;
  HTML yorumları ayrıştırılmaz. 625 test (5 atlanan), 45 Playwright; sitemap 130 adres.
- İçerik: katalog 5 grup; 15 mevcut metin etiketlendi; 4 yeni metin (veri tutarlılığı, olay akışı ve Kafka,
  Kubernetes temelleri, mimari stillere giriş). Kaynak sayısı 53.
- Denetim: iki bağımsız olgu kontrolü (19 olgu + ~40 anlatım düzeltmesi), qa-code-reviewer (9 MINOR, hepsi kapandı),
  Codex (1 bulgu, kapandı). İçerik kodla aynı yayında: kod testleri katalog ve üyelere dayanır, içerik önce commit'lenir.

## Riskler

- ArchUnit katmanları: `KutuphaneRepo` yalnız types/config; erken `./mvnw -Dtest=MimariTestleri test`.
- `TaramaYolu`'na eklenmezse `/kutuphane` ziyaretçi çerezi açar: çerezsiz liste testine eklenir.
- Fail-fast canlıda açılışı durdurabilir: gerçek `content/` ile açılan SpringBoot testleri `verify`'da yakalar.
- Playwright: benzersiz seçici, sıra `content/kutuphane.md`'den okunur (sabit başlık yok), masaüstü genişliği.
