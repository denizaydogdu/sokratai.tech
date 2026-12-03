# ADR-0022: Sitede "Yaz" görevi: cevap kaydı ve ziyaretçi anahtarıyla değerlendirme (Faz 19)

- **Durum:** Kabul edildi (kullanıcı isteği 2026-12-03; ayrıntılar uygulayıcı kararı)
- **Tarih:** 2026-12-03
- **Daralttığı karar:** ADR-0017 §5 ve §6. Diğer bölümler (çerez kimliği, anahtarın saklanmaması, hız sınırları,
  180 gün temizliği, Sıfırla) aynen geçerli.
- **Plan:** `docs/exec-plans/completed/faz-19-sitede-yazma-gorevi.md`

## Bağlam

ADR-0017 §5'e göre sitede "Yaz" görevi herkes için yalnız "Yaptım ✓" idi: cevap ne yazılıyor ne saklanıyor ne de
değerlendiriliyordu. §6 sohbet dışındaki bütün AI uçlarını sitede kapattı (`/api/degerlendir` dahil). Dış incelemelerin
en çok vurguladığı eksik buydu: öğrencinin yazma görevinde emeği kayboluyor, geri bildirim alamıyor.

Başarısızlık ölçütleri ADR-0017'deki gibidir: sitede sunucu anahtarıyla AI çağrısı; ziyaretçi anahtarının kalıcı bir
yere düşmesi; bir ziyaretçinin başkasının cevabını görmesi; yerel modun değişmesi.

## Karar

### 1. Yaz görevi sitede çalışma alanını açar, cevap sunucuda saklanır
- Sitede "✍️ Yaz" düğmesi yereldeki çalışma alanını (`calismaGorunumuAc`) açar. "Soruyu aç" ve "Örnek cevap göster"
  sitede yoktur (sunucu AI'ı ister, §6 aynen).
- **"Kaydet ve işaretle"** (anahtar gerekmez): `POST /api/gorev/cevap {hafta, gun, gorevIndex, icerik}` cevabı
  saklar ve görevi tamamlar. AI çağrılmaz.
- Kayıtlı cevap `GET /api/gorev/cevap/{hafta}/{gun}/{gorevIndex}` ile okunur; çalışma alanı yeniden açılınca metin ve
  (varsa) değerlendirme görünür.
- Depolama: mevcut `gonderim` tablosu, yeni NULL'a izin veren `gorev_index` kolonu (eklemeli şema; eski satırlar ve
  yereldeki serbest gönderimler NULL kalır). **Görev başına tek satır:** yeniden kaydetmek aynı satırı günceller ve
  eski değerlendirmeyi düşürür (artık başka metne ait). Bunu **benzersiz dizin** `ux_gonderim_kullanici_gorev`
  (kullanici_id, hafta, gun, gorev_index) zorlar: iki eşzamanlı ilk kayıttan ikincisi çakışır (`DuplicateKeyException`),
  `kaydet` yeniden okuyup koşullu güncellemeye geçer. Ekleme deponun kendi kısa işleminde koşar (PostgreSQL çakışmadan
  sonra işlemi geri alır; `IlerlemeService`'teki ders). `gorev_index` NULL olan satırlar H2 ve PostgreSQL'de çakışmaz.
- Kimlik yalnız çerezden (`KullaniciBaglami`); gövdedeki başka alanlar yok sayılır. Görev müfredatta yoksa 404, satır
  yazılmaz. Sitedeki checkbox yaz görevinde geri alınabilir kalır (kendin işaretlenen görev, ADR-0017 §5).
- Sıfırla ve 180 gün / yetim temizliği `gonderim`'i zaten kullanıcı kimliğiyle siler (`SifirlamaService`,
  `ZiyaretciRepo.KULLANICI_TABLOLARI`); yeni kod gerekmedi, test eklendi.

### 2. Sitede açılan TEK sohbet dışı AI yolu: yaz görevi değerlendirmesi, yalnız ziyaretçi anahtarıyla
- `POST /api/gorev/cevap/degerlendir {hafta, gun, gorevIndex, icerik}`; yalnız `site` profilinde kayıtlıdır.
  Yereldeki `/api/degerlendir` sitede yine 404'tür (yol ayrı, bilerek).
- Çağrı `OgretmenAiClient` üzerinden gider; sitede bu istemci yalnız istekteki `X-OpenRouter-Anahtar` başlığıyla kurulur
  (`ZiyaretciChatModelKaynagi`, ADR-0017 §3). **Sunucu anahtarı sitede hâlâ hiç okunmaz.** Başlık yoksa 400
  `{"neden": "ANAHTAR_GEREKLI"}`, biçimsizse 400 `ANAHTAR_BICIMI`; ikisinde de AI çağrılmaz ve hiçbir şey yazılmaz.
  OpenRouter hataları sohbetteki gibi 401/402/429'a çevrilir, istisna zinciri anahtarı taşımaz.
- Görev metni istemciden değil müfredattan (`content/`) alınır. Rubrik ve prompt yereldekiyle aynıdır
  (`DegerlendirmeService`, `prompts/degerlendirme.st`).
- Sıra: görev var mı (404) → anahtar var mı (400) → cevap kaydedilir (AI düşse de yazılan metin kaybolmaz) → AI
  değerlendirmesi → değerlendirme aynı satıra yazılır → öğrenci hafızası aynı anahtarla güncellenir (hata yutulur) →
  görev tamamlanır. AI hatasında görev açık kalır (yereldeki kural: değerlendirme sonrası tamamlanır).
- Görev cevabının bir **sürümü** vardır (`gonderim.surum`, eklemeli NULL'a izin veren BIGINT; `tarih` yalnız
  gösterim içindir). İlk kayıt 1'dir; her yeni metin tek bir atomik UPDATE ile yazılır
  (`GonderimRepo.metniKosulluYaz`: `surum = COALESCE(surum, 0) + 1 WHERE id, kullanıcı ve COALESCE(surum, 0) =
  okunan`). İç içe geçen iki kayıttan yalnız biri geçer, öteki yeniden okuyup bir sonraki sürümü alır; iki kayıt aynı
  sürümü alamaz (saatten bağımsız). SQL H2 ve PostgreSQL'de aynıdır, `RETURNING` gerekmez (yeni sürüm okunan + 1).
- Değerlendirme satıra **koşullu** yazılır (`degerlendirmeyiKosulluYaz`: id + kullanıcı + sürüm). AI çağrısı
  sürerken aynı görev için yeni metin kaydedildiyse (başka sekme, yarışan istek) yeni metin ezilmez ve eski metnin
  değerlendirmesi onun yanına yazılmaz; değerlendirme yalnız o yanıtta döner. Ön yüz değerlendirme sürerken "Kaydet ve işaretle"yi kilitler.
- Ön yüz anahtarı yalnız sohbet ve bu istekte gönderir; tek kurulum noktası `anahtarliBasliklar` (bekçi:
  `SiteOnYuzIcerikTest`). Sonucun altında "Bu bir AI değerlendirmesidir, yanılabilir." notu vardır.
- Maliyet ziyaretçinindir; bir değerlendirme iki çağrı olabilir (değerlendirme + öğrenci hafızası, sohbetteki gibi).
- Örnek cevap, açıklama, AI quiz, rapor, atölye değerlendirmesi, kitap uçları ve mülakat sitede **kapalı kalır**;
  bunlardan birini açmak ayrı karardır.

### 3. Sınırlar
- Girdi: `GirdiSiniri` (20 000 karakter; boş/uzun → 400). Konum alanları zorunlu (eksikse 400).
- Hız: iki yeni ziyaretçi başına kova, IP başına 60/dk yazma kovasına ek olarak: değerlendirme 5/dk
  (`APP_SITE_HIZ_DEGERLENDIRME_DAKIKA`), cevap kaydı 30/dk (`APP_SITE_HIZ_CEVAP_DAKIKA`). Kova istek işlenmeden
  önce sayılır (anahtarsız reddedilen değerlendirme de sayılır). Aşımda 429 + `Retry-After`, AI çağrılmaz.
- CSRF: diğer site POST'larıyla aynı zincir (`XSRF-TOKEN` + `CsrfKoruma`); token yoksa 403.

### 4. Atölye görünümü (aynı faz)
- Atölye metni (görev, ipucu, ideal çözüm, neden) ve her bölümün giriş bloğu ("Bu bölümde ne öğreneceksin?" + sözlük)
  sunucuda `MarkdownCizici` ile güvenli HTML'e çizilir (`escapeHtml` + `sanitizeUrls`; ders kartıyla aynı kural).
  `GET /api/atolye` artık `girisHtml`, `gorevHtml`, `ipucuHtml`, `idealCozumHtml`, `nedenHtml` döner; ham markdown
  yalnız MCP'nin kullandığı token-SIZ katalogda kalır. "Kötü örnek" bilerek ham metindir (`textContent`).
- Reddedilen: istemcide küçük biçimlendirici. Giriş bloğu liste ve başlık içerdiğinden ikinci bir markdown ayrıştırıcısı
  gerekirdi; sunucudaki tek çizici zaten güvenlik testli.

## Sonuçlar
- Anahtarsız ziyaretçi yazdığını kaybetmez; anahtarlı ziyaretçi geri bildirim alır.
- Sitede sunucuda tutulan veri büyüdü: yazılan cevaplar ve değerlendirmeleri. Gizlilik sayfası buna göre güncellenir
  (yazdığın cevaplar çereze bağlı saklanır, Sıfırla/180 gün siler; değerlendirtirsen cevap anahtarınla OpenRouter'a
  gider).
- Şema değişikliği eklemelidir: `gorev_index` ve `surum` kolonları (NULL'a izin verir) ve benzersiz
  `ux_gonderim_kullanici_gorev` dizini (`IF NOT EXISTS`; canlıda `gorev_index` dolu satır olmadığı için dizin sorunsuz
  kurulur, eski kodun satırları NULL olduğundan çakışmaz). Yayınlanmamış geliştirme sürümündeki benzersiz olmayan
  `ix_gonderim_kullanici_gorev` `DROP INDEX IF EXISTS` ile düşer. Start-first çakışmasında çalışan eski kod etkilenmez.
  Geri dönüş: dizin `DROP INDEX IF EXISTS ux_gonderim_kullanici_gorev`; kolonları kullanan kod kalktıktan sonra
  kolonlar düşürülür; eski kod kolonları görmezden gelir.
- Yerel mod değişmedi: yaz görevi `/api/degerlendir` ile sunucu anahtarıyla değerlendirilir; yeni uçlar yerelde yok.
