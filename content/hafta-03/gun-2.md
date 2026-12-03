---
hafta: 3
gun: 2
baslik: "Plan modu ve ExecPlan"
---

## Ders

### Bugün ne öğreneceksin?
Dün tek bir görevin tarifini yazdın. Bugün **birkaç güne yayılan** işlerde tarifin yetmediğini ve devreye **planın** girdiğini göreceksin: ajan önce planı yazar, sen onaylarsın, uygulama ondan sonra başlar. Amaç şu: oturum kapansa, bilgisayar kapansa, sen tatile çıksan bile iş kaldığı yerden devam edebilsin.

### Temel kavramlar
- **Plan modu (plan mode):** ajanın kod yazmadan önce yalnız araştırıp bir yol haritası önerdiği çalışma kipi. Claude Code'da `shift+tab` ile açılır. Kritik faydası: **yanlış yolu, kod yazılmadan** yakalarsın; düzeltmenin maliyeti bir cümledir, bir PR değil.
- **ExecPlan (yürütme planı):** işin adımlarını, durumunu ve alınan kararları tutan markdown dosyası. Bu projede yeri: `docs/exec-plans/active/`.
- **Yaşayan belge (living document):** bir kez yazılıp unutulan değil, iş ilerledikçe güncellenen belge. Adım bitince plandaki durumu da değişir.
- **Karar notu:** "bunu neden böyle yaptık?" sorusunun cevabı. Planın en kolay atlanan, en değerli parçasıdır.
- **Amnezi testi:** planı hiçbir şey hatırlamayan yeni bir ajana verme denemesi. Kaldığın yerden devam edebiliyorsa plan iyidir.

Altın kural tek cümledir: **yalnızca ExecPlan'e bakarak işi kaldığı yerden sürdürmek mümkün olmalı.** Benzetme: ExecPlan bir **yemek tarifidir**, sohbet geçmişi değil. Tarif kâğıda yazılıysa mutfağa başka bir aşçı girse bile yemek biter. "Dün ne konuşmuştuk?" diye hafızayla çalışıyorsan, aşçı değişince yemek yarım kalır.

### Somut örnek
Dünkü "ilerleme yüzdesi" alıştırması için örnek bir plan. Depoda böyle bir dosya yok; yazılsaydı yeri `docs/exec-plans/active/ilerleme-yuzdesi.md` olurdu (depodaki gerçek planları `docs/exec-plans/completed/` altında okuyabilirsin):

- **Durum:** Adım 2'ye kadar tamam, Adım 3 sırada. *(Bu satır her adım sonunda güncellenir; "yaşayan belge" bu demektir.)*
- **Adım 1 (BİTTİ):** `service/IlerlemeService`'e `yuzde(hafta, gun)` hesabı ve birim testi eklendi. Doğrulama: `./mvnw test` yeşil.
- **Adım 2 (BİTTİ):** `web/ProgramController` yanıtına `yuzde` alanı eklendi, mevcut alanlar korundu. Doğrulama: `./mvnw verify` yeşil.
- **Adım 3 (SIRADA):** `static/app.js` içindeki gün kartına `3/5 görev (%60)` metnini göster.
- **Karar notu:** Yüzde web'de değil service'te hesaplanıyor. Sebep katman kuralı: web, ilerleme verisine (repo) doğrudan erişemez, service üzerinden gider; ArchUnit `MimariTestleri` bu erişim kuralını zorunlu kılar. Hesabın nerede yapıldığını ise test değil kod incelemesi denetler.

Bu dosya varken oturum çökse bile kayıp yoktur: yeni ajan dosyayı okur, **Adım 3'ten** devam eder, Adım 1-2'yi tekrar yapmaz ve karar notu sayesinde hesabı yanlışlıkla web katmanına taşımaz. Bu projede işin bilgisini oturumlar arasında taşıyan ikinci bir yer daha var: `thoughts/ledgers/` altındaki oturum defterleri. Defterler sunucu ayrıntısı içerdiği için git dışında tutulur; herkese açık depoda dosyaları göremezsin, kuralı ise `AGENTS.md`'de okuyabilirsin. Plan "ne yapılacak"ı, defter "şu an neredeyiz"i tutar.

### Sık yapılan hata
En yaygın hata, planı **yalnız adım listesi** sanmaktır. Adımlar yazılır, gerekçeler sohbette bırakılır. Sonuç: yeni oturum adımları uygular ama *neden* öyle yapıldığını bilmediği için ilk fırsatta bozar (örneğin yüzdeyi "daha kolay" diye web katmanına taşır), mimari test kırmızı yanar, iş başa döner. İkinci sık hata, planı yazıp **güncellememektir**: durumu eski kalan plan, güvenilmez olduğu için okunmaz hâle gelir ve kimsenin bakmadığı bir dosyaya dönüşür.

### Görevlere geçmeden önce
Ölçüt basit: **planı okuyan biri sana tek soru sormadan devam edebiliyorsa** plan iyidir. "Bunu neden böyle yapmıştık?" sorusu doğuyorsa, o cevabı plana yaz. Bugün önce plan modunu küçük bir işte dene (kod yazdırmadan, yalnız planı oku), sonra orta boy bir iş için `docs/exec-plans/active/` altına planını yaz.

## Görevler
- [ ] Claude Code'da plan modunu bir görevde kullan (shift+tab)
  > Görev: sipariş iptal edilince stok geri eklensin. Plan modunda yalnız plan istedim, kod yazdırmadım.
  > Ajanın planı: StokService'e stok iadesi, SiparisService'e iptal metodu, controller'a yeni uç.
  > Yakaladığım eksik: ödenmiş siparişte para iadesi planda yoktu; kod yazılmadan tek cümleyle ekledim.
  > Planı onayladıktan sonra uygulama başladı.
- [ ] Orta boy bir iş için docs/exec-plans/active/ altına ExecPlan yaz
  > Dosya: docs/exec-plans/active/siparis-iptali.md · Durum: Adım 1 bitti, Adım 2 sırada
  > Adım 1 (BİTTİ): StokService.iadeEt() ve birim testi. Doğrulama: ./mvnw test yeşil.
  > Adım 2 (SIRADA): SiparisService.iptalEt(); ödenmiş siparişte ödeme sağlayıcısına iade çağrısı.
  > Adım 3: POST /api/v1/siparisler/{id}/iptal ucu ve controller testi.
  > Karar notu: stok iadesi ve durum değişikliği tek transaction'da; para iadesi dış çağrı olduğu için transaction dışında.
