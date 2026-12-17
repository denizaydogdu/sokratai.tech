---
baslik: "Gizlilik"
aciklama: "SokratAI hangi verileri tutar, nerede ve ne kadar süre: ziyaretçi çerezi, sunucudaki ilerleme, AI sohbeti, Google Analytics ve verini Sıfırla ile silme."
tarih: "2026-12-17"
---

> Bu metin sitenin verileri nasıl işlediğini anlatır; hukuki danışmanlık değildir.

SokratAI (sokratai.tech), Velzon tarafından geliştirilen bağımsız bir öğretim projesidir. Bu sayfa, siteyi
kullandığında hangi verilerin nerede tutulduğunu ve ne zaman silindiğini sade bir dille anlatır.

Kısaca: sitede hesap yok. Adını, e-posta adresini ya da telefonunu sormuyoruz. Seni yalnız tarayıcına
yazılan rastgele bir kimlikle tanıyoruz.

## 1. Hangi verileri tutuyoruz?

### Ziyaretçi çerezi

Siteyi ilk açtığında tarayıcına `__Host-aio_ziyaretci` adlı bir çerez yazılır. Adındaki `__Host-` öneki, tarayıcıya bu çerezin yalnız sokratai.tech'e ait olduğunu ve başka bir adresin onu değiştiremeyeceğini söyler. İçinde 22 karakterlik, rastgele
üretilmiş bir kimlik vardır. Bu kimlik senin kim olduğunu söylemez; yalnız "bu tarayıcı, daha önce gelen
tarayıcıyla aynı" demeye yarar.

- Çerez `HttpOnly`'dir: sayfadaki betikler (JavaScript) onu okuyamaz.
- Ömrü bir yıldır. Her ziyaretinde bu bir yıl yeniden başlar.
- Siteyi yalnız okuyorsan bu kimlik veritabanına hiç yazılmaz. Kayıt, ilk kez bir şey kaydettiğinde (ör. bir
  görevi işaretlediğinde) açılır.

Site ayrıca `__Host-XSRF-TOKEN` adlı teknik bir çerez yazar. Bu çerez yalnız sahte istekleri engellemek içindir
(CSRF koruması); seninle ilgili bir bilgi taşımaz.

JavaScript olmadan açılan ders sayfaları (`/dersler`, `/hafta/...`, `/kaynak/...`) bu iki çerezi yazmaz.

### Sunucuda kimliğine bağlı tutulanlar

Bir şey kaydettiğin andan itibaren sunucudaki veritabanında, çerezdeki kimliğine bağlı olarak şunlar
tutulur:

- İşaretlediğin görevler ve quiz sonuçların (puan ve verdiğin cevaplar).
- Yaz görevlerinde yazıp kaydettiğin cevaplar. Her görev için son kaydettiğin metin tutulur; böylece görevi
  yeniden açtığında yazdığın yerinde durur. Cevabını AI öğretmene değerlendirttiysen, değerlendirme (puan ve geri
  bildirim) de aynı cevabın yanında saklanır.
- Yazılım Temelleri sorularına verdiğin cevaplar: her soru için seçtiğin son şık ve doğru olup olmadığı. Böylece
  sayfayı yeniden açtığında çözdüğün sorular yerinde durur. "Bu soruyu yeniden çöz" o sorunun kaydını siler.
- AI öğretmenle yaptığın sohbetler: senin mesajların ve AI'ın cevapları, hafta hafta. Bunlar sayfayı yeniden
  açtığında sohbete kaldığın yerden devam edebilmen için saklanır.
- AI öğretmenin senin hakkında tuttuğu kısa notlar. AI, sohbette senin her dört mesajında bir, neyi anladığını ve
  nerede zorlandığını özetleyen notlarını günceller. Bu notlar sunucuda bir dosyada durur ve sonraki
  cevaplarını sana göre ayarlamak için kullanılır.
- AI kullanım kaydı: her AI çağrısında hangi işin yapıldığı (ör. sohbet), hangi modelin kullanıldığı, kaç
  token harcandığı, çağrının ne kadar sürdüğü ve zamanı. Bu kayıtta mesajlarının metni ve anahtarın **yoktur.**
- Kimliğinin ilk ve son görüldüğü tarih. Son görülme tarihi en çok günde bir güncellenir; aşağıdaki 180 gün
  kuralı buna göre işler.

Adın, e-posta adresin, telefonun ya da şifren yoktur, çünkü sitede hesap yoktur.

### İlerleme kodu bir şifre gibidir

Üst bardaki **İlerleme kodum** düğmesi, çerezdeki kimliğinin ta kendisini gösterir. Bu kodu bilen herkes
**Geri yükle** ile senin ilerlemeni ve sohbetlerini kendi tarayıcısına getirebilir. Bu yüzden kodu bir şifre
gibi sakla, kimseyle paylaşma, herkese açık bir yere (ör. GitHub) yazma.

### Hata bildirimi

Üst bardaki "Hata bildir" düğmesiyle bize bir hata bildirirsen, yazdığın metin, seçtiğin bölüm, bulunduğun
sayfanın adresi ve gönderim zamanı e-postayla site sorumlusuna (info@velzon.tr) iletilir. E-postayı Google
Workspace (Gmail) hesabımız üzerinden göndeririz; bu yüzden bildirim Google'ın sunucularından geçer (bu sunucular
Türkiye dışında da olabilir) ve posta kutumuzda saklanır. Ziyaretçi kimliğin, IP adresin, çerezlerin ya da tarayıcı
bilgin bildirime eklenmez ve bildirimler sitenin veritabanına yazılmaz; IP adresin yalnız kötüye kullanımı
sınırlamak için kısa süre bellekte sayılır. Lütfen metne adını, e-posta adresini ya da başka kişisel bilgi yazma;
yazarsan o da bize ulaşır. Gönderdiğin bir bildirimin silinmesini istersen info@velzon.tr adresine yazabilirsin.

## 2. Veriler nerede ve ne kadar süre duruyor?

- **Nerede:** Veriler sitenin veritabanında ve sunucunun veri diskinde tutulur. Sunucu, Almanya'daki bir veri
  merkezinde çalışır (Hostinger).
- **Ne kadar:** 180 gün boyunca hiç gelmezsen, kimliğine bağlı **bütün** veriler (ilerleme, quiz, yazdığın
  cevaplar ve değerlendirmeleri, Yazılım Temelleri cevapları, sohbetler, AI notları, AI kullanım kaydı ve ziyaretçi kaydı) silinir. Silme işi her gece otomatik çalışır. Beklemek
  istemiyorsan **Sıfırla** düğmesi aynı verileri hemen siler (bkz. 6. bölüm).
- **Yedekler:** Şu an veritabanının ayrı bir yedeği alınmıyor; veriler yalnız bu sunucuda durur. Bu yüzden
  silinen veri geri getirilemez.
- **Teknik loglar (kayıtlar):** Uygulama, çalışırken kısa teknik kayıtlar yazar (ör. "AI çağrısı yapıldı:
  model, token sayısı, süre" ya da bir hata kodu). Bu kayıtlara OpenRouter anahtarın, ilerleme kodun ve
  mesajlarının metni yazılmaz. Kayıtların boyutu sınırlıdır: her hizmet için en çok yaklaşık 30 MB tutulur,
  eskiler kendiliğinden silinir. Bu genellikle birkaç gün ile birkaç hafta içinde olur.
- **Erişim kaydı yok:** Hangi IP adresinden hangi sayfanın açıldığını yazan bir erişim kaydı (access log)
  tutmuyoruz; sunucunun önündeki yönlendiricinin (reverse proxy) erişim kaydı kapalıdır. Hız sınırı için IP
  adresin yalnız bellekte, kısa süre tutulur ve uygulama yeniden başladığında silinir.

## 3. AI öğretmen ile sohbet

AI öğretmeni kullanmak isteğe bağlıdır. Kullanırsan kendi OpenRouter anahtarınla kullanırsın.

**Anahtarın nerede durur?**

- Anahtarın yalnız senin tarayıcında saklanır. **Bu cihazda hatırla** işaretliyse tarayıcı kapanıp açılsa da
  kalır (`localStorage`). İşaretli değilse sekmeyi kapatınca silinir (`sessionStorage`).
- Anahtar yalnız AI öğretmene mesaj gönderdiğinde, bir yaz görevindeki cevabını değerlendirttiğinde ya da bir
  Yazılım Temelleri sorusu için AI açıklaması istediğinde, o isteğin içinde sunucumuza gelir. Sunucu onu o isteği OpenRouter'a iletmek için kullanır ve unutur. Anahtar veritabanına, dosyaya ya da loglara **yazılmaz.**
- **OpenRouter ile bağlan** düğmesini kullanırsan OpenRouter'ın sayfasına gidersin. Dönüşte anahtarı senin
  tarayıcın doğrudan OpenRouter'dan alır; bu adımda anahtar sunucumuzdan geçmez.
- İstediğin an sohbet panelindeki **Anahtarı kaldır** düğmesiyle anahtarı bu tarayıcıdan silebilirsin.

**Mesajların nereye gider?**

Bir mesaj gönderdiğinde sunucumuz şunları senin anahtarınla OpenRouter'a gönderir:

- yazdığın mesaj ve o haftaki son sohbet mesajları,
- o haftanın ve günün ders metni ile ilgili kaynak metinleri,
- o haftadaki ilerlemenin kısa özeti,
- AI öğretmenin senin hakkındaki notları.

OpenRouter bu isteği, seçilen modelin sağlayıcısına (şu an Anthropic) iletir. Bu iki şirketin kendi
gizlilik kuralları geçerlidir; verinin orada nasıl işlendiği ve saklandığı onların politikasına bağlıdır:
[OpenRouter Gizlilik Politikası](https://openrouter.ai/privacy). Sohbete kişisel ya da gizli bilgi yazma.

**Yaz görevini değerlendirtirsen ne gider?**

Cevabını yalnız kaydedersen (**Kaydet ve işaretle**) hiçbir yere gitmez, yalnız sunucumuzda saklanır.
**Cevabımı AI öğretmene değerlendirt** düğmesine basarsan sunucumuz şunları senin anahtarınla OpenRouter'a
gönderir:

- yazdığın cevap ve görevin metni,
- o haftanın ve günün ders metni ile ilgili kaynak metinleri,
- o haftadaki ilerlemenin kısa özeti,
- AI öğretmenin senin hakkındaki notları.

Ardından AI öğretmen, değerlendirmeyi de hesaba katarak senin hakkındaki notlarını günceller; bu ikinci bir
istektir ve o da senin anahtarınla yapılır. Yukarıdaki OpenRouter ve sağlayıcı kuralları burada da geçerlidir.
Cevabına kişisel ya da gizli bilgi yazma.

**Yazılım Temelleri sorusunu AI'a açıklatırsan ne gider?**

Soruyu yalnız çözersen hiçbir yere gitmez. **AI ile açıkla** düğmesine basarsan sunucumuz senin anahtarınla
OpenRouter'a yalnız şunları gönderir: sorunun metni, seçtiğin şık, doğru şık ve sorunun yazılı açıklaması. İlerlemen,
sohbetlerin ve AI öğretmenin senin hakkındaki notları bu istekte gitmez; notların da güncellenmez.

Çerezdeki kimliğin, ilerleme kodun ya da adın OpenRouter'a gönderilmez. Ücret senin OpenRouter hesabına
yazılır.

**AI bir programdır ve yanılabilir.** AI öğretmen insan değildir. Cevaplarını ve verdiği puanları ders
metinleriyle ve kendi aklınla sına.

## 4. Google Analytics

Sitenin kaç kişi tarafından ve hangi sayfalarda kullanıldığını görmek için Google Analytics 4 kullanıyoruz.

**Google'a ne gider?**

- Hangi sayfayı açtığın (ör. `/hafta/3/gun/2`) ve sayfanın başlığı.
- Adı sabit birkaç olay: bir görevi tamamladığın (yalnız hafta ve gün numarası), AI öğretmene mesaj
  gönderdiğin (mesajın kendisi değil, yalnız "mesaj gönderildi" bilgisi) ve bir anahtar eklediğin (anahtarın
  kendisi değil).
- Google'ın betiğinin kendisinin topladığı standart bilgiler: tarayıcı ve cihaz türü, kabaca konum, hangi
  siteden geldiğin. Google bunun için tarayıcına `_ga` ile başlayan çerezler yazar.

**Google'a ne gitmez?**

Ziyaretçi kimliğin, ilerleme kodun, sohbet mesajların ve OpenRouter anahtarın gönderilmez. Google
sinyalleri ve reklam kişiselleştirmesi kapalıdır.

Google Analytics verisi Google'ın altyapısında, Türkiye dışında (ABD'de) işlenebilir. Google'ın kuralları için:
[Google Gizlilik Politikası](https://policies.google.com/privacy).

**Çerez onay penceresi yok.** Sitede "çerezleri kabul ediyor musun?" diye soran bir pencere göstermiyoruz.
Google Analytics çerezleri sayfa açılınca yazılır. Bunu istemiyorsan tarayıcında üçüncü taraf takibini
engelleyebilir ya da bir izleme engelleyici kullanabilirsin. Google'ın betiği engellense de site çalışmaya
devam eder.

**Bilmen gereken bir risk:** Google'ın betiği sayfanın içinde, sitenin kendi koduyla aynı yerde çalışır.
Teknik olarak tarayıcında saklanan OpenRouter anahtarını okuyabilecek durumdadır. Anahtarı Google'a biz
göndermiyoruz; ama anahtarının güvenliği, Google'ın betiğine duyulan güvene de bağlıdır. Bu riski bilerek
kabul ettik. Senin için en iyi koruma: anahtarına düşük bir harcama limiti koymak ve paylaşımlı
bilgisayarda **Bu cihazda hatırla**'yı işaretlememek.

## 5. Tarayıcında tutulanlar

Çerezlerin dışında site, tarayıcının kendi deposuna (`localStorage` ve `sessionStorage`) şunları yazar. Bunlar
sunucuya gönderilmez (anahtar hariç; o yalnız sohbet mesajıyla, değerlendirme isteğiyle ve AI açıklaması
isteğiyle gider).

| Ad | Nerede | Ne için |
|---|---|---|
| `aio.openrouter` | `localStorage` (Bu cihazda hatırla) ya da `sessionStorage` | OpenRouter anahtarın |
| `aio.oauth.dogrulayici`, `aio.oauth.durum`, `aio.oauth.hatirla` | `sessionStorage` | "OpenRouter ile bağlan" sırasında geçici güvenlik bilgisi; dönüşte silinir |
| `aio.menuAcik` | `localStorage` | Sol menünün açık mı kapalı mı olmasını tercih ettiğin |
| `aio.temellerMenuAcik` | `localStorage` | Sol menüdeki Yazılım Temelleri bölümünün açık mı kapalı mı olmasını tercih ettiğin |

## 6. Verilerini nasıl silersin?

- **Sıfırla:** Üst bardaki **Sıfırla** düğmesi bu tarayıcıya bağlı her şeyi sunucudan hemen siler:
  ilerlemeni, quiz sonuçlarını, yazdığın cevapları ve değerlendirmelerini, Yazılım Temelleri cevaplarını, sohbetlerini, AI öğretmenin senin
  hakkındaki notlarını, AI kullanım kaydını ve ziyaretçi kaydını (kimlik ve tarihler). Aynı ilerleme kodunu başka bir tarayıcıda da kullanıyorsan oradaki
  ilerleme de silinir, çünkü ikisi aynı kayda bağlıdır. Çerez tarayıcında kalır: sıfırladıktan sonra ilk kez bir
  şey kaydettiğinde yeni, boş bir kayıt açılır. Yedek alınmadığı için silinen veri geri getirilemez.
- **Anahtarı kaldır:** Sohbet panelindeki düğme, OpenRouter anahtarını bu tarayıcıdan siler.
- **Çerezleri ve site verisini silmek:** Tarayıcının ayarlarından bu sitenin çerezlerini ve site verisini
  silersen tarayıcın yeni bir kimlik alır. Eski kimliğe bağlı veriler sunucuda sahipsiz kalır ve 180 gün sonra
  kendiliğinden silinir. İlerleme kodunu bir yere kaydetmediysen eski ilerlemene bir daha ulaşamazsın. Sunucuda
  bir şey kalmasın istiyorsan çerezleri silmeden önce **Sıfırla**'ya bas.
- **Hemen ve tamamen silmek için:** Ayrı bir silme talebi göndermene gerek yok. **Sıfırla**'ya bas: sunucuda bu
  tarayıcıya bağlı veri kalmaz. İstersen ardından tarayıcının ayarlarından bu sitenin çerezlerini ve site
  verisini de sil; böylece tarayıcındaki kimlik ve (kaydettiysen) OpenRouter anahtarın da gider.

Diğer sorular ve öneriler için GitHub'da bir kayıt (issue) açabilirsin:
<https://github.com/denizaydogdu/sokratai.tech/issues>. Kayıtlar herkese açıktır: oraya **ilerleme kodunu ya da
anahtarını yazma.**

## 7. Değişiklikler

Site değiştikçe bu metin de güncellenir. Önemli bir değişiklik olursa aşağıdaki güncelleme tarihi yenilenir.

Son güncelleme: 2026-12-17
