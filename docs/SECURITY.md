# SECURITY.md — Tehdit modeli ve alınan önlemler

## Tehdit modeli
Yerel mod (`local`): yerel, tek kullanıcılı eğitim aracı; `127.0.0.1:8090`'a bağlanır, internete açılmaz.
Ağ üzerinden doğrudan saldırı kapsam dışı. GEÇERLİ tehditler: kullanıcının tarayıcısındaki
başka bir sekmenin localhost'a istek göndermesi (CSRF), kullanıcı/AI verisinin arayüzde
işlenmesi (XSS) ve AI çıktılarının kalıcı dosyalara yazılması (hafıza zehirleme).

## Önlemler (2026-07-03 code review döngüsünde eklendi)
| Tehdit | Önlem | Yer |
|---|---|---|
| Siteler-arası istek (CSRF) | `Sec-Fetch-Site: cross-site` ve yabancı `Origin` → 403; izinli origin = `127.0.0.1`/`localhost` + sunucunun soketten okunan gerçek portu (Host başlığı değil) | `web/CsrfKoruma` |
| Stored XSS (kitap adı) | Kullanıcı verisi DOM'a `textContent` ile basılır; CSP `default-src 'self'` | `app.js`, `index.html` |
| Yan etkili GET | Rapor yenileme POST'a taşındı (`/api/rapor/{h}/yenile`) | `OgretmenController` |
| Asılı AI çağrısı | Backend connect 5sn / read 120sn; frontend AbortController 180sn | `AiYapilandirma`, `app.js` |
| Dev girdi → maliyet/context aşımı | Metin girdileri 20K, kitap adı 200 karakter; anlamlı 400 | controller'lar |
| Upload | 10MB sınırı (yml + controller), MIME beyaz listesi | `KitapController` |
| Path traversal | Slug'lama `[^a-z0-9]+`; dosya adları `%02d` formatlı int | `KitapService` vd. |
| SQL injection | Yalnız türetilmiş/parametresiz sorgular | repo katmanı |
| Sır | Anahtar yalnız env→property→bean; değeri asla loglanmaz | `AiYapilandirma` |

## `site` profili (herkese açık, girişsiz — Faz 10, ADR-0017)
Yukarıdaki yerel model `local` için geçerlidir. `site` profili internete (nginx/TLS ya da Dokploy'un Traefik'i + Let's Encrypt arkasında; canlı site sokratai.tech, ADR-0018) açılır; giriş yoktur. Konteynerde `SERVER_ADDRESS=0.0.0.0` yalnız konteyner içindir, host portu yayınlanmaz.
| Tehdit | Önlem | Yer |
|---|---|---|
| Ziyaretçi kimliği | HttpOnly `__Host-aio_ziyaretci` çerezi (22 karakter, 365 gün; `__Host-` öneki: `Secure`, `Path=/`, `Domain` yok, kardeş alt alan adı yerleştiremez; eski `aio_ziyaretci` yalnız yerel http denemesinde ve 2027-06-15'e kadar geçişte, ADR-0018 eki); biçimi geçersiz çerez yok sayılıp yenisi üretilir; `kullanici_id = "z-" + kimlik`, hiçbir uç dışarıdan `kullanici_id` almaz | `ZiyaretciCerezi`, `ZiyaretciKullaniciBaglami` |
| CSRF | Korunur: `__Host-XSRF-TOKEN` çerezi (yerel http denemesinde `XSRF-TOKEN`) + Origin kontrolü; oturum yok (STATELESS, `JSESSIONID` yok) | `SiteGuvenlikYapilandirma` |
| Kötüye kullanım | Bellek içi hız sınırları (tek JVM): yazma 60/dk/IP, sohbet 20/dk/ziyaretçi, geri-yükle 10/saat/IP, yeni ziyaretçi 20/saat/IP, yaz görevi değerlendirmesi 5/dk/ziyaretçi, cevap kaydı 30/dk/ziyaretçi, hata bildirimi 5/saat/IP (varsayılan; `APP_SITE_HIZ_*` ile ayarlanır); 429 + `Retry-After` | `HizSiniriInterceptor` |
| Ziyaretçi anahtarı sızıntısı | Başlık `X-OpenRouter-Anahtar`'ı ön yüz yalnız `/api/sohbet`'e, `/api/gorev/cevap/degerlendir`'e (Faz 19, ADR-0022) ve `/api/temeller/acikla`'ya (Faz 25.7, ADR-0026 eki) gönderir, tek kurulum noktası `anahtarliBasliklar`; sunucu başka hiçbir yerde saklamaz/loglamaz (bozuk biçimli başlık her uçta 400 döner); desen doğrulanır; istek başına ChatModel, önbellek yok; DB/log/istisna/dosyaya yazılmaz, ham sağlayıcı yanıtı istisna cause'unda taşınmaz; sitede sunucu anahtarı hiç okunmaz | `ai/` paketi |
| Maliyet / yetkisiz AI | Sohbet dışı AI uçları sitede 404; iki istisna yaz görevi değerlendirmesi (`POST /api/gorev/cevap/degerlendir`, ADR-0022) ve Yazılım Temelleri AI açıklaması (`POST /api/temeller/acikla`, ADR-0026 eki 25.7), ikisi de yalnız ziyaretçi anahtarıyla (anahtarsız 400, AI çağrılmaz) ve ziyaretçi başına "degerlendir" hız kovasıyla; açıklamada kanonik soru sunucudan, istemci yalnız soru kimliği ve şık gönderir; maliyet ziyaretçinin kendi anahtarına yazılır | `web/` |
| Yazılan cevaplar (Faz 19) | Görev cevabı sunucuda çerez kimliğine bağlı (`gonderim`); kimlik yalnız çerezden, gövdedeki alanlar yok sayılır; 20 000 karakter sınırı (400); Sıfırla ve 180 gün/yetim temizliği siler; değerlendirtilirse cevap ziyaretçinin anahtarıyla OpenRouter'a gider | `GorevCevapController`, `GorevCevapService` |
| Hata bildirimi e-postası (ADR-0023) | `POST /api/hata-bildir` yalnız SMTP ayarları (`SPRING_MAIL_HOST/USERNAME/PASSWORD`) tamsa açık, yoksa 404. **Spam:** CSRF (403), IP başına 5/saat, tüm site 24 saatte 50 (`APP_HATA_BILDIR_GUNLUK_UST_SINIR`; ortak Gmail kotası tükenmesin, aşımda 429), bal küpü `web` alanı doluysa 202 döner ama e-posta gitmez (günlük sınırdan da düşmez); metin 10-2000 karakter. **Başlık enjeksiyonu:** konu yalnız sabit izin listesindeki bölüm adından (`HataBolumu`), alıcı/gönderen yalnız ayardan (açılışta tek adres olarak doğrulanır); istemcinin `sayfa` değeri (`/` ile başlar, en çok 300) yalnız gövdeye girer, satır sonu ve kontrol karakterleri atılır; düz metin (`SimpleMailMessage`), HTML yok. **Gizlilik:** e-postada ziyaretçi kimliği, IP, çerez, tarayıcı bilgisi yok; uç ziyaretçi satırı açmaz; metin loglanmaz. **SMTP:** STARTTLS zorunlu, şifre yalnız ortamdan, zaman aşımı 5/10/10 sn; hata 503 sabit Türkçe metin | `HataBildirimService`, `HataBildirController` |
| Terk edilmiş veri | Her gece 03:30, 180 gün gelmeyen ziyaretçinin tüm verisi silinir | temizlik işi |
| XSS | Güvenilmeyen metin (AI çıktısı, kullanıcı girdisi, kayıtlı cevap) `textContent` ile basılır; içerik markdown'ı (ders, kaynak, atölye, Faz 19) yalnız sunucuda `MarkdownCizici` ile (`escapeHtml` + `sanitizeUrls`) HTML olur; CSP korunur | `app.js`, `MarkdownCizici` |
| OAuth (OpenRouter ile bağlan, Faz 13) | PKCE tamamen tarayıcıda; `state` doğrulanır; anahtar yalnız tarayıcıda durur, sunucu görmez; CSP `connect-src` yalnız `openrouter.ai` ekler | `app.js`, `index.html` |
| Herkese açık ders sayfaları (Faz 12, ADR-0020) | Salt okunur, çerezsiz, mülakat içeriği HARİÇ; SVG yalnız izin listesi süzgecinden geçer; sızıntı taraması her push'ta kancada | `web/`, `tools/sizinti-tara.sh` |
| Analitik (Faz 12, ADR-0019) | GA4 yalnız ölçüm kimliği verilirse; ziyaretçi kimliği, ilerleme kodu, sohbet metni, anahtar gönderilmez; CSP yalnız gerekli Google adreslerine genişler | `app.js`, `index.html` |
- Ziyaretçi kodu (ilerleme kodu) bir sır gibi davranır: bilen, ilerlemeyi geri yükleyebilir; hesap/şifre yoktur.
- Bilinçli sınır: hız sınırları tek JVM'de bellektedir (çok pod'a çıkılırsa paylaşımlı depo gerekir).
- Bilinçli sınır (ADR-0023): hata bildiriminin günlük üst sınırı da bellektedir; yeniden başlatma sıfırlar ve tek NAT
  arkasındaki sınıf IP başına 5/saat'i paylaşır. Sınırı dolduran bir saldırgan o gün gerçek bildirimleri de engeller
  (kota korunur, bildirim kanalı geçici kapanır); kabul edildi, e-posta kanalının amacı kolaylıktır, tek iletişim yolu değildir.

## Bilinçli kabul edilen riskler
- **AI öğretmenin kapsam sınırı yalnız prompt'ta (2026-12-10, ADR-0025):** konu dışı soru, canlı veri uydurmama ve
  kişisel tavsiye yasağı sistem prompt'unda bir yönlendirmedir, güvenlik sınırı değil. Ziyaretçi kendi anahtarıyla
  modeli kuralların dışına çekebilir; sonuç yalnız onun ekranında kalır (modelin aracı ve yazma yetkisi yok). Kabul edildi.
- **Hafıza/kitap notu zehirleme (dolaylı prompt injection):** AI'nin ürettiği hafıza ve
  kitap özetleri sonraki prompt'lara girer. Tek kullanıcı + ayrıcalıksız asistan bağlamında
  zarar sınırlı (yanlış yönlendirme); dosyalar `data/` altında elle düzeltilebilir/silinebilir.
- **MIME magic-byte doğrulaması yok:** Baytlar yerelde parse edilmeden sağlayıcıya gider;
  bilinen image-parsing zafiyet zinciri yok.
- ~~**500 yanıtında `detay: e.getMessage()`**~~ (kapandı): beklenmeyen hatada istemciye istisna mesajı gitmez; sabit
  Türkçe metin + kısa referans döner, aynı referans log satırındadır (`web/HataYonetimi`). Bu madde kod düzeldikten sonra
  da burada kalmıştı; Faz 15 tehdit modeli yakaladı (2026-11-28).
- **Sitede GA betiği ve tarayıcıdaki ziyaretçi anahtarı (2026-11-28, kullanıcı kararı):** GA ölçüm kimliği verilince
  Google'ın betiği sayfaya yüklenir, aynı origin'de çalışır ve tarayıcıda tutulan anahtarı (`localStorage` ya da `sessionStorage`)
  okuyabilir. Anahtar Google'a gönderilmez; risk üçüncü taraf betiğe güvendir. Ana sayfanın CSP'si sabittir ve
  `www.googletagmanager.com`'a kimlik olmasa da izin verir (HTML enjeksiyonunda CSP'yi aşma kapısı; bugün `textContent`
  sayesinde açık değil). Kabul edildi, ayrıntı ve yeniden açma koşulu ADR-0019 "Sonuçlar".
