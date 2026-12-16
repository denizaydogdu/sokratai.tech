# Tech Debt Tracker

Küçük, sürekli ödemeler ilkesi: borç birikmeden hafta kapanışlarında 1 kalem ele al.

| # | Borç | Neden ertelendi | Faiz (risk) | Plan |
|---|---|---|---|---|
| 1 | Java 17 → 21 yükseltme | Makinede 17 kuruluydu, kurulum istenmedi | Düşük — record patterns / virtual threads kullanılamıyor | İstenirse `java.version` + JDK kurulumu |
| 2 | Frontmatter parser elle yazıldı (YAML kütüphanesi yok) | Bağımlılık eklememek (ADR gerektirir) | Düşük — format bizim kontrolümüzde | Format karmaşıklaşırsa snakeyaml ADR'si aç |
| 3 | Haiku'nun quiz üretim kalitesi izlenmedi | Faz 3'te ölçülecek | Orta — kötü quiz öğrenmeyi bozar | Faz 3'te 2 hafta örneklem karşılaştır (ADR-0003) |
| 4 | content/ hot-reload yok (restart gerekir) | Basitlik (ADR-0002) | Düşük | İhtiyaç doğarsa dosya izleyici ekle |
| 6 | Rapor cache'i el ile yenileniyor (hafta verisi değişince otomatik düşmez) | Basitlik | Düşük — "Yenile" düğmesi var | Gerekirse gonderim/quiz yazımlarında cache dosyasını sil |


## Kapanan borçlar
| # | Borç | Nasıl kapandı |
|---|---|---|
| 5 | KitapService/KaynakService'te kopya, blok ortasından kesen bağlam kırpma | Ortak `service/BaglamKirpici` (per-parça + toplam sınır, blok sınırında kesme); iki servis de onu kullanır — `39db3d9`. İki sınıftaki `BAGLAM_KARAKTER_SINIRI` artık bilinçli olarak farklı bütçelerdir (kitap 6000, kaynak 14000), kopya mantık değil. |
| 7 | Kitap notu işlemede hızlı model bazen etiket/kavram alanlarını boş dönüyordu; boş etiket varsayılan Hafta 1'e düşüp notu yanlış haftanın bağlamına sokuyordu | `KitapService.notEkle`: geçerli etiket (1-12) ya da kavram yoksa TEK düzeltme çağrısı (`prompts/kitap-notu-etiketle.st`), yalnız boş alanları doldurur. Düzeltme de boş/bozuksa varsayılan hafta YAZILMAZ: not `etiketler:` satırıyla etiketsiz kaydedilir, hiçbir haftanın bağlamına girmez, anlam aramasıyla (ADR-0005) yine bulunur. `KitapDosyaFormati.etiketleriSinirla` artık boş liste döndürür. Testler: `KitapServiceTest` (4 yeni) (2026-12-16) |
| 8 | `SpringAiAnlamArama` SimpleVectorStore'un iç `store` alanına reflection ile erişiyordu | Kendi id kümesi + `.idler` yan dosyası; reflection kaldırıldı — `c984271` |
| 9 | `gorev_isaretle` / `POST /api/gorev/toggle` toggle semantiği: zaman aşımı + retry işareti geri alıyor, eşzamanlı çağrıda güncelleme kayboluyordu | İdempotent hedef-durum: `IlerlemeService.gorevDurumuAyarla`, `POST /api/gorev/durum` (`tamamlandi` zorunlu), MCP `hedef_durum` (varsayılan `true`); toggle kaldırıldı. Yan bulgu: Spring Data JDBC tekil indeks çakışmasını `DbActionExecutionException`'a sardığı için eski "yakala, yeniden oku" gerçek DB'de hiç tetiklenmiyordu — neden zinciri taranıyor (`IlerlemeServiceEszamanliTest`) — 2026-10-26 |
| 10 | Hata nesnesinde stale-anahtar mesajı ayrılmış DOM düğümüne yazılıyordu (Faz 10) | `app.js` "anahtar nesli": `anahtarDegisti` sayacı artırır, `gonder` gönderim anındaki nesli yakalar; değiştiyse geç cevap/hata yeni panele basılmaz, tek satır "Önceki anahtarla gönderilen mesajın cevabı gösterilmedi." eklenir; karşılaştır-ve-sil (401) aynen — `5a0966d` |
| 11 | Ön yüz testleri yalnız kaynak metin denetimiydi (JS test altyapısı yok) (Faz 10) | ADR-0021 (kullanıcı onayı 2026-11-27): Playwright for Java (`test` kapsamı) — `web/OnYuzDavranisTest` (14 test) `./mvnw verify` içinde gerçek Chromium'la site profiline karşı koşar (konsol/CSP hatası, sol menü, "Okudum ✓" kalıcılığı, ilerleme kodu, anahtar kartı, GA yokluğu, OpenRouter PKCE taklitli, XSS dumanı); tarayıcı kurulu değilse atlanır. Davranışın kapsadığı olumlu dize iddiaları `SiteOnYuzIcerikTest`'ten kaldırıldı (Faz 13) |
| 12 | Bir 402 testinde `resolvedException` boş-değil kontrolü eksikti (Faz 10) | `SiteSohbetAnahtarTest.krediBitti402VeCokIstek429` cause döngüsünden önce `isNotNull()` — `5a0966d` |
| 13 | `sinirla`/`MAX_GIRDI` iki controller'da tekrardı | Ortak `web/GirdiSiniri` (package-private); mesajlar aynı, "Metni bölerek gönder." eki parametre; Ogretmen, OgretmenAiOzellik, Atolye, AtolyeAi onu kullanır; `GirdiSiniriTest` — `5a0966d` |
| 14 | Yerel modda `sunucuAi` için birim testi yoktu (Faz 10) | `OzellikControllerTest`: AI açık/kapalı → `sunucuAi` true/false, `site=false`, `kullanici` alanı yok — `5a0966d` |
| 15 | Reddedilen istek önceki hız kovalarını tüketiyordu; 429'da `Retry-After` yoktu; site testleri 127.0.0.1 kovasını paylaşıyordu (Faz 10) | `HizSiniri.bekleme` (tüketmeden kontrol) + interceptor iki aşamalı (hepsi izin verirse yaz); 429 `Retry-After` (kalan süre, sn, ≥1). Test yalıtımı: her site test sınıfı ayrık H2 URL'siyle kendi bağlamını kurduğundan kova sınıf içinde kalır; `sifirla()` eklenmedi, kural `HizSiniriInterceptor` javadoc'unda ("ayrık remoteAddr") — `5a0966d` |
| 16 | Temizlikte dosya silme hatası yutulunca yetim hafıza dizini kalabiliyordu | Kişisel hafıza/rapor dizini hâlâ duruyorsa istisna → işlem geri alınır, satırlar kalır, sonraki gece yeniden denenir; ADR-0017 sınır cümlesi güncel — `5a0966d` |
| 17 | `ZiyaretciRepo.eskiler` sınırsız listeydi | `eskiler(esik, enCok)` (`ORDER BY son_gorulme, id LIMIT ?`); temizlik 500'lük partilerle, turda başarısız kimlik yeniden denenmez, hiç silme yapamayan parti turu bitirir — `5a0966d` |
| 18 | Faz 10 için bütün dalın son incelemesi (whole-branch review) yapılmamıştı | 2026-11-25 son inceleme: kritik/önemli yok; 9 küçük bulgu bu turda kapandı — `a87528a` (temizlik imleçli/keyset sayfalar, geri dönen ziyaretçi "atlanan" sayılır — `a87528a` sonrası kalıntılar ayrı commit; #17'deki "hiç silme yapamayan parti turu bitirir" kuralı kalktı; silmede yaş yeniden denetlenir; GET `son_gorulme`'yi tazeler; `APP_SITE_HIZ_*` ile ayarlanabilir hız sınırları; belge düzeltmeleri) |
| 19 | `aio_ziyaretci` çerezi `__Host-` önekli değildi (Faz 11, ADR-0018 "Kalan risk"): kardeş alt alan adı tek çerez yerleştirip kimlik sabitleyebilir, CSRF çerezini ezebilirdi | ADR-0018 eki (2026-12-03): çerez adı yalnız ayara bağlı. `APP_SITE_GUVENLI_CEREZ=true` (canlı) → `__Host-aio_ziyaretci` ve `__Host-XSRF-TOKEN` (her zaman `Secure`, `Path=/`, `Domain` yok); `false` (yerel http denemesi) → eski adlar, davranış aynı. Geçiş: geçerli `__Host-` çerezi yoksa tek değerli eski `aio_ziyaretci` kimliği benimsenir, eski çerez `Max-Age=0` ile silinir; yalnız `2027-06-15T00:00:00Z` öncesi (`ZiyaretciCerezi.GOC_BITISI`), sonra eski çerez yok sayılır. `ZiyaretciCereziGecisTest#gecisSuresiDolmadi` o tarihte kırmızı olup geçiş kodunu sildirir. `app.js` önce `__Host-XSRF-TOKEN`'ı okur. Testler: `ZiyaretciCereziGecisTest`, `SiteHostCerezTest` (gerçek Tomcat), `SiteZiyaretciKimlikTest`, `OnYuzDavranisTest.csrfTokeniOnceHostOnekliCereztenOkunur` (2026-12-03) |
| 20 | Site test sınıflarının çoğu Spring'in `csrf()` yardımcısını ayrı ayrı kullanıyordu, ortak yardımcı yoktu (Faz 11) | Ortak test yardımcısı `config/SiteCsrfTestYardimcisi.xsrf()` (gerçek çift gönderim: moda göre CSRF çerezi + aynı değerli `X-XSRF-TOKEN` başlığı; `csrf()` paylaşılan `CsrfFilter`'ı oturum tabanlıya çevirdiği için kullanılmaz). 10 test dosyası (`SiteZiyaretciKimlikTest`'in yerel yardımcısı dahil) bunu kullanır; `SiteZiyaretciCokluCerezTest` token'ı bilerek gerçek `GET /` yanıtından alır; CSRF davranışı değişirse tek yer güncellenir (2026-12-03) |
| — | Sızıntı tarayıcısı boşlukları (Faz 11–13): noktalı/IPv6 adresler, dosya/klasör adları, sembolik bağ hedefleri, ref adları, etiket ve commit üstverisi, ikili dosya izin listesi, noktalama ile başlayan şifre atamaları | `tools/sizinti-tara.sh` + `pre-push` kancası bunların hepsini tarar; ikili izin listesi yayınlanmış sürümden okunur, yeni girdi `SIZINTI_IKILI_ONAY=<uç sha12>` ister; 84+ senaryo testi (`tools/sizinti-tara-test.sh`) `./mvnw verify` içinde koşar. Tek bilinen küçük sınır: uzaktaki sızıntılı bir etiketi silmek kancada `--no-verify` ister (şu an etiket yok) |

## Kararlar (borç değil)
- **Yerel profilde uygulama içi kaynak bağlantısı yeni sekmede 404 verir (Faz 17.1, 2026-12-02).** Okuma panelindeki
  ve ders metnindeki kaynak bağlantıları `/kaynak/<slug>` biçimindedir. Bu sayfa yalnız site profilinde vardır
  (`AcikDersController`, `@Profile("site")`). Yerel profilde sol tık sorun çıkarmaz: `app.js`
  `kaynakBaglantisiTikla` tıklamayı yakalar ve metni aynı panelde açar. "Yeni sekmede aç" (orta tık, Ctrl/⌘ tık,
  sağ tık menüsü) ise tarayıcıyı doğrudan `/kaynak/<slug>` adresine götürür ve yerelde 404 alınır. Bu bir gerileme
  değil: Faz 17.1'den önce aynı bağlantılar göreli `x.md` idi ve her iki profilde de 404 veriyordu. Yeniden bak:
  yerel mod herkese açık ders sayfalarını (ADR-0020) da sunmaya başlarsa ya da yerel kullanım yeniden ana yol olursa.

## MCP araç hata sözleşmesi — kategorili yapıya yükseltme (2026-07-19)
- **Durum:** Araçlar zaten zarif `isError:true` dönüyor (çıplak istisna sızmıyor) — sözleşmenin
  çekirdeği yerinde. Borç: mesajlar düz metin; `error_category`/`retryable`/kurtarma-yolu alanlı
  yapıya yükseltilebilir (bkz. `mcp-adapter.md` §7). Davranış değişikliği → test + ADR notuyla.
  (Aynı bölümdeki `gorev_isaretle` toggle notu kapandı — bkz. "Kapanan borçlar" #9.)
