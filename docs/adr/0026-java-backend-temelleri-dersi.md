# ADR-0026: Mülakat içeriğinin genel kısmı sitede "Java ve Backend Temelleri" dersi olur

- **Durum:** Kabul edildi
- **Tarih:** 2026-12-16
- **Bağlam sahibi:** kullanıcı kararı (2026-12-05 "yapılacaklara ekle", 2026-12-16 "başla")

## Bağlam

`content/mulakat/` kullanıcının kendi mülakat hazırlığıydı ve ADR-0011 ile kapalı (varsayılan `app.mulakat.etkin=false`).
İçinde iki tür malzeme var: (1) herkese yararlı genel konular (01 Java, 02 JVM, 03 Spring, 04 mikroservis, 05 mimari,
06 uzmanlık, 07 QA; yaklaşık 250 dosya, çoğunda 3 SVG diyagram ve dörder şıklı sorular), (2) kişiye ya da iş ilanına
özgü bölümler (08 banka, 09 havacılık, 10 ödeme, 11 gerçek mülakat soruları, 12 .NET kartlı ödeme, 14 iş ilanı; 13 test
mühendisi duruma göre). Genel kısım, sitenin 12 haftalık programının önkoşulu olan backend temellerini zaten anlatıyor.
Metin ise mülakat çerçevesiyle yazılmış ("mülakatta ne sorulur?") ve yazım kılavuzuna uymuyor (yalnız Spring
bölümünde ~600 uzun çizgi).

## Karar

1. **Ayrı dizin, ayrı okuyucu.** Açılan bölüm `git mv` ile `content/mulakat/<NN-alan>/` altından
   `content/temeller/<NN-alan>/` altına taşınır. Sitede yalnız `content/temeller/` okunur; `content/mulakat/` (kapalı
   bölümler) sunucuda hiç okunmaz, ADR-0011 aynen geçerli. Tek doğruluk kaynağı: taşınan dosya mülakat dizininde kopya
   olarak kalmaz (mülakat modülü yerelde açılırsa taşınan bölümü göstermez; bilinçli).
2. **Biçim aynı, ayrıştırıcı ortak.** Dosya biçimi mülakat biçimidir (frontmatter + konu anlatımı + `# id | Zorluk`
   soruları); `MulakatRepo`'nun yükleme anı denetimi (4 şık, geçerli doğru şık, benzersiz soru kimliği, fence takibi)
   `content/temeller/` için de çalışır. Yeni bean koşulsuzdur, mülakat bayrağına bağlı değildir.
3. **Ders dili.** Taşınan her dosya yazım kılavuzuna (`docs/yazim-kilavuzu.md`) çevrilir: uzun çizgi yok, "Mülakatta
   ne sorulur?" bölümü "Sık karıştırılanlar ve tuzaklar" olur, "mülakatta şöyle anlat" çerçevesi ders diline döner,
   teknik içerik değişmez. `IcerikYazimKurallariTest` `content/temeller/`i kapsar (yalnız `content/mulakat` dışlanır).
4. **Önce JS'siz sayfalar.** `/temeller` (dizin), `/temeller/<alan>` ve `/temeller/<alan>/<konu>` açılışta üretilen,
   çerezsiz, salt okunur sayfalardır (ADR-0020 deseni); sorular şık listesi + `<details>` içinde doğru cevap ve
   açıklamayla gösterilir, cevap kaydı ve AI açıklaması YOK. Sitemap, `llms.txt` ve `/dersler` bağlantısı genişler.
   Uygulama içi (SPA) görünüm ve ziyaretçi anahtarıyla AI açıklaması ayrı bir adım ve ayrı karar.
5. **Fazlı açılış.** Pilot yalnız `03-spring-boot` (38 dosya). Pilotta dil dönüşümünün maliyeti ölçülür; kalan
   bölümler (01, 02 ve 04 ile 07 arası) aynı yolla, her biri ayrı commit ile açılır. 06 bölümünde kişisel/mülakat odaklı dosyalar
   (ör. `220-cicd-pipeline-banka`, `256-mulakat-anlatim-teknikleri`) taşınmaz.

## Sonuçlar

- (+) Sitenin içeriği yaklaşık 250 konu ve 1500'e yakın soruyla büyür; içerik zaten diyagramlı.
- (+) Kapalı bölümler okunmadığı için kişisel ve ilana özgü malzeme sitede görünemez (dizin düzeyinde ayrım).
- (−) Dil dönüşümü büyük bir el işi (insan gözü denetimi gerekir); pilotla ölçülür.
- (−) Yeni herkese açık rota güvenlik yapılandırmasına dokunur: `qa-code-reviewer` + Codex incelemesi zorunlu
  (AGENTS.md OVERRIDE).

## Değerlendirilen alternatifler

- **Mülakat modülünü sitede bölüm izin listesiyle açmak:** kapalı bölümler yine sunucuda okunurdu (izin listesi
  hatası = sızıntı); cevap kaydı ve AI açıklama uçları da siteye taşınırdı. Reddedildi.
- **Dosyaları kopyalamak (mülakatta da kalsın):** iki kopya ayrışır, düzeltme iki yerde yapılır. Reddedildi.
- **Yeni ayrıştırıcı yazmak:** aynı biçim için ikinci kod; denetim kuralları ayrışır. Reddedildi.

## Ek (2026-12-16): yedi bölüm açıldı

Pilottan sonra 01, 02, 04, 05, 06 ve 07 de `content/temeller/` altına taşındı: toplam 7 alan, 240 konu, 1.449 soru.
İşe alıma özgü üç dosya mülakatta kaldı: `01-temel-java/257-online-kodlama-testleri`, `06-uzmanlik-guncel/220-cicd-pipeline-banka`,
`06-uzmanlik-guncel/256-mulakat-anlatim-teknikleri`. Dönüşüm kuralına bir madde eklendi: iş arama ve kişisel izler
(örnek vaka projesinin şirket adı, kod adlarında geçen şirket adı, "Kademe N" göndermeleri) genel örneğe çevrilir. Ardından
tutarlılık turu yapıldı: "sen" hitabı, kılavuz sözlüğüne göre "token" ve "ödünleşim". Mülakat sızıntı testi kapalı kalan
iki konunun başlığını nöbetçi olarak kullanır (açılan Java başlığı artık nöbetçi olamaz). Kalan adım (uygulama içi görünüm,
ziyaretçi anahtarıyla AI açıklaması) ayrı karardır.

## Ek (2026-12-17): çatı adı "Yazılım Temelleri", sol menüde bağlantı

Kullanıcı kararı: ileride .NET, Rust gibi başka diller de eklenecek, bu yüzden çatı adı tek dile bağlı olmamalı.
`/temeller` dizininin adı "Java ve Backend Temelleri"nden **"Yazılım Temelleri"**ne çevrildi (tek sabit:
`AcikDersController.TEMELLER_ADI`; sayfa başlığı, kırıntı, schema.org, llms.txt ve alt bilgi buradan beslenir). Yol
(`/temeller`) ve içerik dizini değişmedi. Yeni dil eklemek = `content/temeller/` altına yeni alan dizini.

## Ek (2026-12-17): uygulama içi görünüm (25.6)

İlk deneme sol menüye JS'siz `/temeller` sayfasına giden bir bağlantı koymaktı; kullanıcı denedi ve reddetti: tıklayınca
uygulamadan çıkılıyor, sol menü kayboluyor, sayfa uygulamanın görünümünü taşımıyor. Karar: Yazılım Temelleri, mülakat
modülünün deseniyle uygulamanın İÇİNDE açılır.

- **Sol menü:** program menüsünden ayrı, katlanabilir "Yazılım Temelleri" bölümü (`#temeller-menu`); satırlar bölümlerdir.
  Program menüsü kapalıyken de görünür. Her profilde açık (içerik zaten herkese açık).
- **Orta panel:** bölüm başlığı, konu akordeonu; konu açılınca anlatım ve sorular. Şıkka tıklayınca doğru/yanlış, doğru şık,
  açıklama ve şık notları açılır; "yeniden çöz" sıfırlar. **Cevap kaydı yok**: sonuç yalnız sekmenin belleğinde.
- **API:** `GET /api/temeller` (gövdesiz özet), `GET /api/temeller/{alan}/{konu}` (anlatım ve sorular, JS'siz sayfayla aynı
  güvenli çizici). Doğru şık istemciye bilerek gider (JS'siz sayfa da aynı sayfada veriyor). Yalnız `content/temeller`.
- **Bağlantılar:** JS'siz sayfalarda "uygulamada çalış" bağlantısı (`/?alan=temeller[&bolum=…[&konu=…]]`, değerler yalnız
  sunucunun slug'larıyla eşleşince kullanılır); uygulama içi arama konuları bulur; karşılama ekranında kart.
- **Hata bildir:** "Nerede?" listesinde "Yazılım Temelleri" (`HataBolumu.TEMELLER`); bildirimin konumu açık bölüm ve
  konudur (`/?alan=temeller&bolum=…&konu=…`).
- **Stil:** uygulama içi soru kartı `.tsoru*` sınıflarını kullanır; JS'siz konu sayfasının `.temel-soru` kurallarıyla
  (aynı `style.css`) çakışmasın diye bilerek ayrı.
- **Açık kalan:** ziyaretçinin kendi anahtarıyla soru başına AI açıklaması ve cevapların kalıcı takibi ayrı karardır
  (25.7'de karara bağlandı, aşağıdaki ek).

## Ek (2026-12-17): kalıcı cevap ve AI açıklaması (25.7)

25.6'da cevaplar yalnız sekmenin belleğindeydi: sayfa yenilenince 1.449 sorudaki ilerleme kayboluyordu. Karar:

- **Kalıcı cevap:** yeni `temel_cevap` tablosu, (kullanıcı, soru) başına TEK satır = son cevap (benzersiz dizin
  `ux_temel_cevap_kullanici_soru`). Geçmiş tutulmaz: amaç "kaldığım yer", istatistik değil; tablo kişi başına soru
  sayısıyla sınırlı kalır. Yazma eşgüçlü ve işlemsiz: önce UPDATE, satır yoksa INSERT, eşzamanlı ilk kayıtta (çift tık)
  benzersiz dizin çakışır ve UPDATE'e dönülür (PostgreSQL çakışmadan sonra açık işlemi geri aldığı için dış işlem yok,
  `GorevCevapService` ile aynı ders). Kimlik yalnız `KullaniciBaglami`'ndan (sitede çerez), doğru şık sunucuda hesaplanır.
  Soru kimlikleri açılışta `TemellerService` dizininde toplanır; benzersiz değilse ya da kolona sığmıyorsa açılış düşer.
  İçerikten kaldırılan bir sorunun satırı yanıtta görünmez; Sıfırla ve 180 gün temizliği tabloyu kapsar.
  Alternatif: tarayıcının `localStorage`'ı. Reddedildi: ilerleme kodu ile başka tarayıcıya taşınmaz, Sıfırla'nın
  "bu tarayıcıya bağlı her şey sunucuda" modeline uymaz.
- **AI açıklaması:** `POST /api/temeller/acikla` seçilen şıkka göre "neden doğru, neden yanlış" açıklar
  (`TemelAciklamaService`, `prompts/temel-acikla.st`; mülakat açıklayıcısının deseni ama mülakat bayrağına bağlı değil).
  İstemci yalnız soru kimliği ve seçilen şıkkı gönderir; soru, doğru şık ve yazılı açıklama sunucudan gelir ve AI'a
  dayanak olarak verilir. Düz metin döner, ön yüz onu yalnız `textContent` ile basar.
- **İçerik değişirse (inceleme bulgusu):** satırda `soru_imza` (şık metinleri + doğru şık, SHA-256 ilk 16 hex) tutulur;
  şıklar yeniden sıralanır ya da doğru şık düzeltilirse eski kayıt yok sayılır, soru cevapsız gelir. Yazma kaybı
  sessiz kalmaz (kartta "kaydedilemedi" notu); istemci bu yazmaları zaman aşımıyla iptal etmez (sıra bozulmasın);
  Sıfırla bekleyen yazmaları bitirip yenisini başlatmadan çalışır.
- **ADR-0017'ye ikinci istisna:** ADR-0017 sitede sohbet dışı AI uçlarını kapatır; ADR-0022 yaz görevi değerlendirmesini
  aynı gerekçeyle açmıştı. Bu uç da o gerekçeyle açılır: çağrı yalnız ziyaretçinin bu istekteki kendi anahtarıyla yapılır
  (sunucu anahtarı sitede hiç okunmaz), maliyet ziyaretçinindir; anahtar yoksa 400 `ANAHTAR_GEREKLI` ve hiçbir şey
  çağrılmaz. Kötüye kullanıma karşı ziyaretçi başına "degerlendir" kovası (dakikada 5), cevap yazmaları "cevap" kovası
  (dakikada 30) sayılır; CSRF zinciri aynen geçerli. Gönderilen veri en azdır: ilerleme, sohbet ve öğrenci notları
  gitmez, notlar güncellenmez (gizlilik sayfası §3).
- **Kapsam dışı:** sol menüde bölüm başına "doğru sayısı" (soru kimliklerinin bölüme eşlemesi istemcide yok; konu
  kartındaki sayaç yeterli görüldü).
