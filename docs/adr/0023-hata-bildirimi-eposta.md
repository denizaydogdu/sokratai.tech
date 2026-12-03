# ADR-0023: Sitede "Hata bildir": düz metin e-posta, `spring-boot-starter-mail`

- **Durum:** Kabul edildi
- **Tarih:** 2026-12-03
- **Bağlam sahibi:** kullanıcı kararı (bağımlılık onayı, Google Workspace SMTP, alıcı/gönderen, sınırlar, form metinleri;
  2026-12-03) + uygulayıcı kararları (aşağıda *uygulayıcı kararı* diye işaretli)
- **İlişkili kararlar:** ADR-0013 (eski SMTP, geçersiz; bağımlılık ADR-0017 ile kaldırılmıştı, burada başka bir amaçla
  geri gelir), ADR-0017 (girişsiz site: kimlik, hız sınırları, CSRF aynen geçerli).

## Bağlam

Site herkese açık ve girişsiz (ADR-0017). Ziyaretçi ders metninde yanlış bir bilgi, bozuk bir bağlantı ya da çalışmayan
bir düğme gördüğünde bunu bildirecek bir yol yoktu; tek seçenek siteyi bırakmaktı. İçerik tek elden düzeltiliyor ve
sorunları en hızlı görenler okuyanlar.

Başarısızlık ölçütleri: bildirimle ziyaretçi kimliğinin, IP'sinin ya da başka kişisel verisinin site sahibine gitmesi;
formun spam kanalına ya da başlık enjeksiyonuyla açık posta aktarıcısına dönmesi; ortak Google Workspace gönderim
kotasının tükenmesi; SMTP ayarı olmadan sitenin açılmaması; şifrenin bir dosyaya ya da loga düşmesi.

## Karar

### 1. Bağımlılık ve SMTP
- `org.springframework.boot:spring-boot-starter-mail` (sürüm Spring Boot parent'tan). Jakarta Mail + `JavaMailSender`
  getirir; başka yeni bağımlılık yok.
- SMTP: Google Workspace, `smtp.gmail.com:587`, STARTTLS, kimlik doğrulamalı, hesap `info@velzon.tr`, **uygulama
  şifresi**. Bağlantı bilgileri YALNIZ ortamdan, Spring'in standart adlarıyla: `SPRING_MAIL_HOST`, `SPRING_MAIL_PORT`,
  `SPRING_MAIL_USERNAME`, `SPRING_MAIL_PASSWORD`. Şifre hiçbir dosyada, logda, vault'ta yer almaz.
- `application-site.yml`: `mail.smtp.auth=true`, `starttls.enable=true`, `starttls.required=true` (TLS'siz bağlantıda
  şifre gitmez), bağlantı/okuma/yazma zaman aşımı 5000/5000/5000 ms (en kötü durum ≈ 45 sn, istemci 60 sn bekler: yinelenen bildirim olmaz). `spring.mail.host` dosyada **tanımlanmaz**
  *(uygulayıcı kararı)*: boş bir değer bile Boot'un göndericiyi kurmasına yeterdi.

### 2. Açık/kapalı
- Özellik yalnız `spring.mail.host`, `spring.mail.username` ve `spring.mail.password` üçü de doluysa ve Boot bir
  `JavaMailSender` kurduysa açıktır. Gönderici `ObjectProvider` ile alınır: SMTP ayarsız açılış etkilenmez.
- Kapalıyken `POST /api/hata-bildir` 404 döner, `/api/ozellikler` `hataBildir: false` verir ve ön yüz düğmeyi göstermez.
  Bayrak, diğer site bayraklarıyla aynı uçtan gelir (`OzellikController`); yerel modda her zaman `false`.
- Uç ve servis yalnız `site` profilindedir *(uygulayıcı kararı)*: hız sınırı ve CSRF zinciri yalnız orada var, yerel
  mod tek kullanıcılıdır.

### 3. Uç ve doğrulama
- `POST /api/hata-bildir` `{bolum, sayfa, metin, web}` → 202 `{"durum": "alindi"}`.
- `bolum`: sabit izin listesi `ders, gorev, quiz, kaynak, atolye, kutuphane, arayuz, diger` (`types.HataBolumu`).
  `sayfa`: uygulamadaki konum (ör. `/?hafta=3&gun=2`), `/` ile başlar, en çok 300 karakter; satır sonu ve kontrol
  karakterleri boşluğa çevrilir. `metin`: kırpıldıktan sonra 10-2000 karakter. Geçersiz girdi 400, mevcut hata
  sözleşmesiyle (`{hata, detay}`).
- `web`: bal küpü (ekranda yok, klavyeyle odaklanmaz). Doluysa yanıt başarıyla aynı 202'dir ama e-posta gönderilmez ve
  günlük sınırdan düşülmez. Bal küpü doğrulamadan SONRA bakılır *(uygulayıcı kararı)*: aynı girdi için bota ve insana
  aynı yanıt.
- CSRF diğer site POST'larıyla aynı (`__Host-XSRF-TOKEN` + `X-XSRF-TOKEN`; yoksa 403).
- SMTP hatası 503 "Bildirim şu an gönderilemedi, biraz sonra yeniden dene."; log yalnız bölüm kodu + istisna, metin yok.

### 4. E-posta
- Düz metin (`SimpleMailMessage`), HTML yok. Konu sabit: `[SokratAI] Hata bildirimi: <bölüm adı>`; ad yalnız izin
  listesinden gelir, istemci metni başlığa hiç girmez (başlık enjeksiyonu yok). Alıcı (`APP_HATA_BILDIR_ALICI`, varsayılan
  `info@velzon.tr`) ve gönderen (`APP_HATA_BILDIR_GONDEREN`, varsayılan `SokratAI <info@velzon.tr>`) yalnız ayardan;
  açılışta tek ve geçerli adres olarak doğrulanır, değilse uygulama açılmaz *(uygulayıcı kararı)*.
- Gövde: bölüm, sayfa, UTC zaman (saniyeye kırpılmış), ardından metin. **Ziyaretçi kimliği, IP, çerez, tarayıcı bilgisi
  YOK.** Uç ziyaretçi satırı da açmaz (`ZiyaretciDokunmaInterceptor` dışında) ve "yeni ziyaretçi" kovasına girmez
  *(uygulayıcı kararı)*: bildirim bir kimliğe bağlanmaz.
- Gönderim istek içinde, senkron *(uygulayıcı kararı)*: kullanıcı başarıyı ya da hatayı dürüstçe görür; SMTP zaman aşımları
  asılı isteği sınırlar, ön yüz de 30 sn sonra vazgeçer. Kuyruk/yeniden deneme yok (ADR-0013'teki kuyruk burada gereksiz: hesap varlığı sızdırma
  derdi yok).

### 5. Sınırlar
- IP başına 5/saat (`APP_SITE_HIZ_HATA_BILDIR_SAAT`), `HizSiniriInterceptor`'da; IP başına 60/dk yazma kovası da geçerli.
- Tüm site için 24 saatte en çok 50 bildirim (`APP_HATA_BILDIR_GUNLUK_UST_SINIR`), serviste aynı bellek içi `HizSiniri`
  ile (kayan 24 saatlik pencere). Aşımda 429 + `Retry-After` + "Bugün çok sayıda hata bildirimi geldi. Lütfen yarın
  yeniden dene." Amaç ortak Gmail gönderim kotasını korumaktır. Sayaçlar yeniden başlatmada sıfırlanır (ADR-0017 ile aynı
  kabul).

### 6. Arayüz
- Üst barda küçük "🐞 Hata bildir" düğmesi (yapışkan üst bar: her görünümde erişilir; diğer site düğmeleriyle aynı stil)
  ve okuma panelinin başlığında aynı düğme (panel açıkken üst bar arkada kalır). Yalnız bayrak açıkken eklenir.
- Doğal `<dialog>` (Escape kapatır, odak içeride kalır, `aria-labelledby`). "Nerede?" görünüme göre ön seçilir (okuma
  paneli → kaynak, atölye, kütüphane, yazma ekranı → görev, ekranda quiz → quiz, hafta görünümü → ders, yoksa diğer).
  Gönderilen `sayfa`: adres yolu + uygulamanın o anki görünümü (`?hafta=N&gun=G`, `?alan=…`, okuma panelinde
  `?kaynak=<slug>`); OAuth parametreleri asla gönderilmez.
- Metinler kullanıcının verdiği taslaklardır (onaya açık). İstemci en az 10 karakteri kendisi denetler; sunucu hatası
  pencerede gösterilir, gönderim sürerken "Gönder" kilitlidir.

## Değerlendirilen alternatifler
- **`mailto:` bağlantısı:** bağımlılık yok, ama ziyaretçinin e-posta adresi ve istemcisi gerekir (çoğu mobil tarayıcıda
  yok), adresi site sahibine açar ve sayfa bilgisini taşımaz. Reddedildi.
- **Veritabanına yazıp panelden okumak:** yönetim paneli yok, yeni tablo + temizlik gerekir; bildirim fark edilmez.
  Reddedildi.
- **Harici form hizmeti (Formspree vb.) ya da GitHub Issues API:** üçüncü taraf veri işleyen, CSP genişlemesi ya da
  sunucuda token; repo herkese açık olduğundan bildirimler de herkese açılırdı. Reddedildi.
- **Elle `jakarta.mail` (starter'sız):** aynı kütüphane, Boot'un ayar bağlamasını yeniden yazmak. Reddedildi.
- **CAPTCHA:** üçüncü taraf betik ve CSP genişlemesi; bal küpü + IP + günlük sınır bu ölçekte yeterli. Gerekirse yeniden
  açılır.

## Sonuçlar
- (+) Okurlar hatayı uygulamadan çıkmadan bildirir; bildirim konum bilgisiyle gelir.
- (+) SMTP ayarı yoksa hiçbir şey değişmez (uç 404, düğme yok, açılış normal).
- (+) Testler gerçek ağa çıkmaz: `@MockitoBean JavaMailSender` ve sahte gönderici; GreenMail eklenmedi.
- (−) Günlük sınırı dolduran biri o gün gerçek bildirimleri de engeller (kota korunur, kanal geçici kapanır). Kabul.
- (−) Tek NAT arkasındaki sınıf IP başına 5/saat'i paylaşır; gerekirse `APP_SITE_HIZ_HATA_BILDIR_SAAT` yükseltilir.
- (−) Gizlilik sayfası bu yeni veri akışını anlatmalı (metin kullanıcı onayıyla güncellenir; `content/sayfalar/`).
- Geri dönüş: SMTP değişkenlerini kaldırmak özelliği kapatır; kodu kaldırmak şema değişikliği gerektirmez.
