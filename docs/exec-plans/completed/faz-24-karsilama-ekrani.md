# Faz 24: Karşılama ekranı

- **Durum:** bitti (2026-12-11). Commit, push ve dağıtım kullanıcıya bırakıldı.

## Context

İlk kez gelen ziyaretçi `/` adresinde yoğun uygulamayı (sol menü, orta panel, sohbet paneli) ve üstüne kendiliğinden
açılan "Bu sayfa nasıl kullanılır?" penceresini görüyordu. Asıl giriş kapısı olan Başlangıç Kılavuzu yalnız sol
menüde küçük bir satırdı. Eski karşılama paneli (Faz 17.1) herkese gösterilen genel bir "Programa başla" kartıydı.

## Karar

- Orta panelde yeni görünüm `durum.gorunum = "karsilama"` (`karsilamaCiz`, `app.js`). Adres ve rota değişmez.
- **Kendiliğinden yalnız şu durumda açılır:** ziyaretçinin hiç ilerlemesi yok (`ilerlemeVar()`: `/api/program`
  özetlerinde `tamamlananGorev > 0` ya da `sonQuizPuan != null` olan hafta yok) VE adres derin bağ değil
  (`DERIN_BAGLA_ACILDI`: `?hafta`, `?gun`, `?alan`, `?code`, `?state`).
- İlerlemesi olan ziyaretçi ve çözülemeyen derin bağ (bilinmeyen `?alan`, programda olmayan `?hafta`, OpenRouter
  dönüşü) kaldığı haftada açılır: `devamHaftasi()` = bitmemiş ilk hafta (`haftaTamamMi`, kilitli haftaya götürmez).
- Sol menünün en üstünde "Ana sayfa" satırı (`data-anahtar="anasayfa"`, `active` + `aria-current`, klavye odağı
  korunur). Karşılamadaki ikincil bağlantı ilerleme yoksa "Hafta 1'e geç", varsa "Hafta N ile devam et".
- Kullanım penceresi (`#kilavuz`) artık kendiliğinden açılmaz; `kilavuzGoruldu` bayrağı ve onu yazan kod kalktı.
  Pencere ve üst bardaki `#kilavuz-ac` düğmesi kaldı; karşılamadaki "Ekran nasıl kullanılır?" aynı pencereyi açar.
- Moda özgü satırlar (`durum.site`): hesap/tarayıcı cümlesi, OpenRouter notu ve "Hakkında" bağlantısı yalnız sitede.
  Görünüm açılıştan sonra çizildiği için `data-yalniz-*` yerine çizimde seçilir. Kütüphane kartı yalnız
  `kutuphaneVar()`; mülakat kartı yalnız `mulakatEtkin` (ADR-0011 sözü korunur).
- Görsel: 8 px ızgarası, tek köşe yarıçapı (`--radius`), üç yazı kalınlığı; Başlangıç Kılavuzu kartı vurgu
  renginde sol kenar + açık zemin + gölge + dolu düğme; sırasız kartlar masaüstünde iki sütun, hover/odakta hafif
  yükselme (`prefers-reduced-motion` saygılı). ≤ 640 px'te birincil kart görsel olarak başlığın altına alınır
  (`order`), "Kılavuzu aç" kaydırmadan görünür. Satır içi stil yok (CSP).
- JS'siz `/dersler` başına "Nereden başlamalı?" bloğu: Başlangıç Kılavuzu ("Önce bunu oku", öne çıkan),
  Prompt Atölyesi (`/?alan=atolye`), Mimarın Kütüphanesi (`/kutuphane`, yalnız üyesi varsa).

## Adımlar

- [x] 24.1 `app.js`: `karsilamaCiz` yeniden yazıldı, `ilerlemeVar`/`devamHaftasi`/`baslangicKilavuzunuAc`/
  `kilavuzPenceresiniAc`, "Ana sayfa" satırı, açılış kararı, kılavuz penceresinin otomatik açılışı kaldırıldı
- [x] 24.2 `style.css`: karşılama stilleri (eski `.karsilama*` kuralları yerine), `/dersler` kapı bloğu
- [x] 24.3 `AcikDersController.kapilariCiz` (`/dersler`)
- [x] 24.4 Testler: `OnYuzDavranisTest` (ilk ziyaret, ilerleme, derin bağ, Ana sayfa + odak, Kılavuzu aç, Ekran nasıl
  kullanılır, kartlar, yerel mod, mobil yerleşim; eski kılavuz testleri kaldırıldı/uyarlandı),
  `SiteAcikDersSayfalariTest` (`/dersler` kapıları)

## Doğrulama

`./mvnw -Dtest='OnYuzDavranisTest,SiteAcikDersSayfalariTest,IcerikYazimKurallariTest,MimariTestleri' test`, ardından
tek tam `./mvnw verify`.

## Bilinçli sınırlar

- İlerleme ölçütü yalnız program (görev/quiz). Mülakat ilerlemesi ve sohbet geçmişi sayılmaz (mülakat sitede kapalı).
- Eski `kilavuzGoruldu` anahtarı ziyaretçilerin tarayıcısında zararsız kalır; silinmez, okunmaz.
