# ARCHITECTURE.md — AI Öğretmen

## Katman haritası (tek yönlü, ArchUnit ile zorlanır)

```
types → config → repo → ai → service → web
```

| Katman | Paket | İçerik | Erişebilir |
|---|---|---|---|
| Types | `tr.velzon.aiogretmen.types` | record'lar, enum'lar, DTO'lar | (hiçbir şey) |
| Config | `..config` | AppProperties, model adları, content yolu | types |
| Repo | `..repo` | H2/PostgreSQL erişimi (Spring Data JDBC) + ContentRepo (markdown okuyucu) | types, config |
| Service | `..service` | MufredatService, IlerlemeService, (Faz 2: Degerlendirme/Quiz/Rapor) | types, config, repo, ai |
| AI (runtime) | `..ai` | Claude entegrasyonu — Spring AI ChatClient BURADA yaşar, tek çıkış noktası | types, config |
| Web (UI) | `..web` | REST controller'lar + static/ frontend — SADECE service'i çağırır | types, service |

## Kurallar
- `types` hiçbir katmana bağımlı olamaz.
- `web` doğrudan `repo` veya `ai`'a erişemez — her şey `service` üzerinden.
- Claude API çağrısı SADECE `ai` paketinde (Spring AI sınıfları başka pakette import edilemez).
- Kesişen kaygılar (ileride: telemetri, feature flag) arayüz üzerinden girer.

## Veri
- H2 file DB: `./data/ogrenme.mv.db` (yerel/mcp); `site` profilinde PostgreSQL (ADR-0014). Şema tek ve
  taşınabilir: `src/main/resources/schema.sql` (H2 + PostgreSQL, idempotent).
- Müfredat: `content/hafta-NN/{hafta.md, gun-N.md}` — frontmatter'lı markdown, açılışta belleğe yüklenir.
- Öğrenci hafızası (Faz 2): `data/hafiza/` markdown ağacı — AI öğretmen yazar, prompt'lara enjekte edilir.

## Çalışma modları (profiller)
- **Yerel** (profil yok): tek kullanıcı (`yerel`), kimlik yok; tüm AI özellikleri sunucu anahtarıyla
  (`OPENROUTER_API_KEY`).
- **`site`** (ADR-0017): girişsiz, çok ziyaretçili. Kimlik = `__Host-aio_ziyaretci` çerezi (yerel http denemesinde `aio_ziyaretci`) → `kullanici_id` `z-<kimlik>`
  (`config.ZiyaretciKullaniciBaglami`, fail-closed); hesap/e-posta yok. AI yalnız sohbet ve **ziyaretçinin kendi
  anahtarıyla** (`X-OpenRouter-Anahtar` → `config.BaslikAiAnahtarBaglami` → `ai.ZiyaretciChatModelKaynagi`,
  istek başına; sunucu anahtarı okunmaz, anahtar hiçbir yerde saklanmaz). Sohbet dışı AI uçları
  `@Profile("!site")`. IP/ziyaretçi hız sınırları (`web.HizSiniriInterceptor`), 180 gün temizliği
  (`service.ZiyaretciTemizlikService`).
- **Sitede "Yaz" görevi (Faz 19, ADR-0022):** `web.GorevCevapController` (yalnız `site`): cevap `gonderim`'de görev
  başına tek satır (`gorev_index`; `service.GorevCevapService`, token-SIZ), "Kaydet ve işaretle" görevi tamamlar.
  Sohbet dışındaki site AI yollarından biri `POST /api/gorev/cevap/degerlendir` (`service.GorevDegerlendirmeService` →
  `DegerlendirmeService` rubriği), yalnız ziyaretçi anahtarıyla. Atölye metni `AtolyeKatalogService.gorunum()` ile
  sunucuda `MarkdownCizici` üzerinden güvenli HTML (giriş bloğu dahil); MCP ham katalogu kullanır.
- **Hata bildir (ADR-0023, yalnız `site`, isteğe bağlı):** `web.HataBildirController` → `service.HataBildirimService`
  (`JavaMailSender`, `ObjectProvider` ile; Boot yalnız `SPRING_MAIL_HOST` verilince kurar) düz metin e-posta gönderir.
  Host + kullanıcı + şifre tamsa açık, yoksa uç 404 ve `/api/ozellikler` `hataBildir: false`. Konu yalnız
  `types.HataBolumu` izin listesinden; ziyaretçi kimliği/IP e-postaya girmez, uç ziyaretçi satırı açmaz. IP kovası
  `HizSiniriInterceptor`'da, tüm site günlük üst sınırı serviste (`HizSiniri`); ayarlar `config.HataBildirAyarlari`.
- **Dağıtım (Faz 11, ADR-0018):** `site` profili canlıda **sokratai.tech** olarak Hostinger VPS üzerinde Dokploy
  (Docker konteyneri + Traefik/TLS + Dokploy PostgreSQL, kalıcı `/app/data`) ile çalışır; konteyner içinde
  `0.0.0.0:8090`, host portu yayınlanmaz. Canlılık ucu `GET /api/saglik/canli` (Docker `HEALTHCHECK`, DB'siz), hazırlık/izleme
  `GET /api/saglik` (DB). Loopback dışı bind yalnız `site` profiliyle (`config/BindAdresiDenetimi`). Adımlar: `docs/kurulum-site.md` §10.
- **Herkese açık sayfalar ve SEO (Faz 12, ADR-0019/0020, yalnız `site`):** JS'siz, çerezsiz, salt okunur `/dersler`,
  `/hafta/N[/gun/G]`, `/kaynak/<slug>` (mülakat HARİÇ), `/hakkinda`, `/gizlilik` (Faz 17.3), `/kutuphane` (Faz 16), `/temeller[/<alan>[/<konu>]]` (Faz 25, ADR-0026; koşulsuz `repo.TemellerRepo`,
  `content/temeller/`, ayrıştırıcı `MulakatRepo` ile ortak, `content/mulakat/` okunmaz), `/llms.txt`,
  `/llms-full.txt`, `robots.txt`, `sitemap.xml` (her ders, gün, kaynak ve temeller sayfası; adres sayısını `SiteAcikDersSayfalariTest` içerikten hesaplar); sayfalar açılışta üretilir, gzip'lenir. GA4 yalnız `APP_SITE_GA_OLCUM_KIMLIGI` verilirse yüklenir
  (onay bandı yok); canonical/sitemap `APP_SITE_TEMEL_URL` ile; `/api/**` `X-Robots-Tag: noindex`.
- **"OpenRouter ile bağlan" (Faz 13):** OAuth PKCE tamamen tarayıcıda (CSP `connect-src` + `openrouter.ai`); sunucu
  anahtarı görmez, yalnız sohbet isteğinin `X-OpenRouter-Anahtar` başlığında gelir.
- **Prompt Atölyesi AI değerlendirmesi (Faz 14):** yalnız yerel modda ve yalnız `ai:true` alıştırmada (her
  kategorinin son "birleştir" alıştırması); `AtolyeService.degerlendir` `ai:false` için model çağırmadan 400 döner.
- **Mimarın Kütüphanesi (Faz 16):** üyelik kaynak metninin frontmatter'ında (`kutuphane: <grup-kodu>`, `types.Kaynak`),
  grup kataloğu `content/kutuphane.md` (`repo.KutuphaneRepo`, `## <kod> | <Ad>`, dosya sırası). `service.KutuphaneService`
  açılışta doğrular (bilinmeyen kod = açılış durur), katalog sırasıyla gruplar, grup içini Türkçe `Collator` ile sıralar;
  `GET /api/kutuphane` (`web.KutuphaneController`) SPA'ya, `AcikDersService` herkese açık `/kutuphane` dizinine ve site
  haritasına verir. Metinlerin kanonik adresi `/kaynak/<slug>` kalır.
- **Yazılım Temelleri, uygulama içi (Faz 25.6, ADR-0026 eki):** `service.TemellerService` `AcikDersService`'in açılışta
  denetlediği temeller alanlarını gövdesiz özete çevirir (`GET /api/temeller`) ve konuyu aynı `MarkdownCizici` ile güvenli
  HTML'e çizer (`GET /api/temeller/{alan}/{konu}`, `web.TemellerController`; bilinmeyen slug 404, çizilen konu bellekte
  tutulur, boyutu konu sayısıyla sınırlı). Her profilde açık, kişiye özel durum yok; doğru şık soruyla gider. SPA: sol
  menüde ayrı `#temeller-menu` bölümü, `app.js` "Yazılım Temelleri" bölümü (konu akordeonu, istemci tarafı cevap gösterimi).
- **Yazılım Temelleri cevabı ve AI açıklaması (Faz 25.7, ADR-0026 eki):** `service.TemelCevapService` (token-SIZ)
  `temel_cevap`'ta (kullanıcı, soru) başına tek satır tutar; kanonik soru `TemellerService.soru(id)` dizininden, doğru şık
  sunucuda. Uçlar `web.TemellerController`'da, her profilde, kimlik `KullaniciBaglami`'ndan: `GET /api/temeller/cevaplar`,
  `POST /api/temeller/cevap`, `DELETE /api/temeller/cevap/{soruId}`. `service.TemelAciklamaService` (`@LlmKullanan`,
  `prompts/temel-acikla.st`, `Islem.TEMEL_ACIKLAMA`) `POST /api/temeller/acikla`'nın arkasında: sitede sohbet dışındaki
  İKİNCİ AI yolu, yalnız ziyaretçi anahtarıyla. `SifirlamaService` (dolayısıyla 180 gün temizliği) tabloyu siler.
- **Markdown çizimi (Faz 17):** ders, kaynak (uygulama içi okuma paneli) ve herkese açık sayfalar tek
  `service/MarkdownCizici` üzerinden HTML'e çevrilir: `escapeHtml` + `sanitizeUrls`, kardeş `x.md` bağlantısı
  `/kaynak/x`'e, diğer depo yolları GitHub'a, ```svg blokları `SvgSuzgeci` izin listesinden geçer.
  Etkileşimli ```sahne (adım adım diyagram) ve ```sicaklik (sıcaklık oyun alanı) çitleri (ADR-0024): biçim
  `repo/SahneBicimi`, HTML `service/SahneCizici` (JS'siz tam liste/tablo), etkileşim `app.js` `etkilesimliIcerikKur`;
  AI bağlamı, MCP ve llms-full.txt çitin düz metin hâlini (`SahneBicimi.metinHali`) alır.
- **İçerik ve dil (Faz 14):** `content/` tek doğruluk kaynağı (HTML dönüştürücü çalıştırılmaz). Türkçe metin
  `docs/yazim-kilavuzu.md`'ye uyar; `IcerikYazimKurallariTest` içerik, prompt ve HTML'de uzun çizgiyi (—) yakalar.
- **AI öğretmenin kapsamı (ADR-0025):** `prompts/sistem-kimlik.st` (her AI çağrısının başı) kapsamı, canlı veri
  uydurmamayı, kişisel tavsiye yasağını ve kuralların değişmezliğini taşır; `prompts/sokratik-sohbet.st` kapsam dışı
  soruya tek cümle sınır + derse dönüş der. Bir yönlendirmedir, güvenlik sınırı değil (`docs/SECURITY.md`).
- **`mcp` / `mcp-http`** (ADR-0007/0008): MCP sunucusu; `mcp-http` JWT kimlikli.

## Doğrulama
`./mvnw verify`: 748 test (5 atlanan PostgreSQL opt-in; ön yüz için 60 Playwright gerçek tarayıcı testi dahil, ADR-0021).
Bu kurallar `src/test/java/tr/velzon/aiogretmen/MimariTestleri.java` (ArchUnit) ile test edilir; kural ihlali =
build kırmızı. Sunucu tarafı CI yok: kapı, merge/push öncesi yerelde koşan `./mvnw verify` ve push öncesi sızıntı
taraması kancasıdır (AGENTS.md "PR / commit kuralları").
