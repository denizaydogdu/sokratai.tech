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

Bu dosya varken oturum çökse bile kayıp yoktur: yeni ajan dosyayı okur, **Adım 3'ten** devam eder, Adım 1-2'yi tekrar yapmaz ve karar notu sayesinde hesabı yanlışlıkla web katmanına taşımaz. Bu projede işin bilgisini oturumlar arasında taşıyan ikinci bir yer daha var: `thoughts/ledgers/` altındaki oturum defterleri. Defterler sunucu ayrıntısı içerdiği için git dışında tutulur; herkese açık depoda bu dosyaları göremezsin, defterlerle ilgili kuralı ise `AGENTS.md`'de okuyabilirsin. Plan "ne yapılacak"ı, defter "şu an neredeyiz"i tutar.

Aynı işi plan modundan oturumun çöktüğü ana kadar adım adım izle.

```sahne
baslik: Plan modundan ExecPlan'e: iş oturum çökse de nasıl devam eder?
onek: plan
---
<svg viewBox="0 0 640 296" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Plan modu ve ExecPlan: ajan plan modunda kod yazmadan araştırır, planı docs/exec-plans/active/ altına yazar, sen onaylarsın, Adım 1 ve 2 doğrulanarak biter, durum ve karar notu plana yazılır, oturum çöker, yeni ajan yalnız planı okuyup Adım 3'ten devam eder">
  <defs>
    <marker id="plan-ok" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#4F46E5"/></marker>
    <marker id="plan-ok-y" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#25804C"/></marker>
  </defs>
  <text x="320" y="24" text-anchor="middle" font-size="13" font-weight="700" fill="#1C3247" font-family="system-ui">Plan modu ve ExecPlan: iş oturumdan bağımsız</text>

  <rect x="16" y="44" width="196" height="236" rx="10" fill="#FFFFFF" stroke="#9DB4C6" stroke-width="1.5"/>
  <text x="114" y="62" text-anchor="middle" font-size="10.5" font-weight="700" fill="#5D7789" font-family="system-ui">Oturum 1</text>
  <rect x="36" y="74" width="156" height="40" rx="8" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.5"/>
  <text x="114" y="98" text-anchor="middle" font-size="11" font-weight="700" fill="#4F46E5" font-family="system-ui">Ajan</text>

  <rect x="240" y="44" width="210" height="236" rx="8" fill="none" stroke="#9DB4C6" stroke-width="1.5" stroke-dasharray="5 4"/>
  <text x="345" y="62" text-anchor="middle" font-size="9" fill="#5D7789" font-family="ui-monospace, monospace">docs/exec-plans/active/</text>

  <g id="plan-adim-1">
    <rect x="36" y="124" width="156" height="24" rx="12" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.5"/>
    <text x="114" y="140" text-anchor="middle" font-size="9.5" fill="#4F46E5" font-family="system-ui">plan modu (shift+tab)</text>
    <text x="114" y="166" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">okur, araştırır</text>
    <text x="114" y="181" text-anchor="middle" font-size="9.5" font-weight="700" fill="#4F46E5" font-family="system-ui">kod yazmaz</text>
  </g>

  <g id="plan-adim-2">
    <line x1="194" y1="94" x2="244" y2="94" stroke="#4F46E5" stroke-width="1.6" marker-end="url(#plan-ok)"/>
    <rect x="248" y="70" width="194" height="202" rx="6" fill="#FFFFFF" stroke="#186399" stroke-width="1.5"/>
    <text x="345" y="88" text-anchor="middle" font-size="10" font-weight="700" fill="#186399" font-family="ui-monospace, monospace">ilerleme-yuzdesi.md</text>
    <text x="258" y="128" text-anchor="start" font-size="9.5" fill="#1C3247" font-family="system-ui">Adım 1: yuzde() + test</text>
    <text x="258" y="154" text-anchor="start" font-size="9.5" fill="#1C3247" font-family="system-ui">Adım 2: yanıta yuzde</text>
    <text x="258" y="180" text-anchor="start" font-size="9.5" fill="#1C3247" font-family="system-ui">Adım 3: gün kartı</text>
  </g>

  <g id="plan-adim-3">
    <rect x="36" y="196" width="156" height="40" rx="8" fill="#1C3247"/>
    <text x="114" y="214" text-anchor="middle" font-size="10.5" font-weight="700" fill="#FFFFFF" font-family="system-ui">Sen</text>
    <text x="114" y="229" text-anchor="middle" font-size="9" fill="#EAF1F7" font-family="system-ui">planı okur, onaylar</text>
    <text x="114" y="258" text-anchor="middle" font-size="9" font-style="italic" fill="#5D7789" font-family="system-ui">düzeltme: tek cümle</text>
    <line x1="194" y1="216" x2="244" y2="216" stroke="#25804C" stroke-width="1.6" marker-end="url(#plan-ok-y)"/>
    <text x="258" y="262" text-anchor="start" font-size="9.5" font-weight="700" fill="#25804C" font-family="system-ui">✓ plan onaylandı</text>
  </g>

  <g id="plan-adim-4">
    <rect x="396" y="117" width="42" height="16" rx="8" fill="#E9F4EE" stroke="#25804C" stroke-width="1.2"/>
    <text x="417" y="128" text-anchor="middle" font-size="8.5" font-weight="700" fill="#25804C" font-family="system-ui">BİTTİ</text>
    <text x="258" y="140" text-anchor="start" font-size="8.5" fill="#25804C" font-family="system-ui">./mvnw test yeşil</text>
    <rect x="396" y="143" width="42" height="16" rx="8" fill="#E9F4EE" stroke="#25804C" stroke-width="1.2"/>
    <text x="417" y="154" text-anchor="middle" font-size="8.5" font-weight="700" fill="#25804C" font-family="system-ui">BİTTİ</text>
    <text x="258" y="166" text-anchor="start" font-size="8.5" fill="#25804C" font-family="system-ui">./mvnw verify yeşil</text>
    <rect x="396" y="169" width="42" height="16" rx="8" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.2"/>
    <text x="417" y="180" text-anchor="middle" font-size="8" font-weight="700" fill="#A86300" font-family="system-ui">SIRADA</text>
  </g>

  <g id="plan-adim-5">
    <text x="258" y="108" text-anchor="start" font-size="9.5" font-weight="700" fill="#1C3247" font-family="system-ui">Durum: Adım 3 sırada</text>
    <rect x="256" y="194" width="178" height="50" rx="6" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.5"/>
    <text x="266" y="210" text-anchor="start" font-size="9.5" font-weight="700" fill="#A86300" font-family="system-ui">Karar notu</text>
    <text x="266" y="224" text-anchor="start" font-size="9" fill="#1C3247" font-family="system-ui">yüzde service'te hesaplanır:</text>
    <text x="266" y="237" text-anchor="start" font-size="9" fill="#1C3247" font-family="system-ui">web, repo'ya erişemez</text>
  </g>

  <g id="plan-adim-6">
    <rect x="30" y="120" width="168" height="70" rx="8" fill="#FBE9E6" stroke="#BE4433" stroke-width="1.5"/>
    <text x="114" y="150" text-anchor="middle" font-size="10.5" font-weight="700" fill="#BE4433" font-family="system-ui">Oturum çöktü</text>
    <text x="114" y="168" text-anchor="middle" font-size="9" fill="#BE4433" font-family="system-ui">sohbet geçmişi gitti</text>
  </g>

  <g id="plan-adim-7">
    <rect x="470" y="44" width="154" height="236" rx="10" fill="#FFFFFF" stroke="#25804C" stroke-width="1.5"/>
    <text x="547" y="62" text-anchor="middle" font-size="10.5" font-weight="700" fill="#25804C" font-family="system-ui">Oturum 2</text>
    <rect x="486" y="74" width="122" height="40" rx="8" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.5"/>
    <text x="547" y="92" text-anchor="middle" font-size="10.5" font-weight="700" fill="#4F46E5" font-family="system-ui">Yeni ajan</text>
    <text x="547" y="106" text-anchor="middle" font-size="8.5" fill="#5D7789" font-family="system-ui">hiçbir şey hatırlamaz</text>
    <line x1="444" y1="178" x2="482" y2="178" stroke="#25804C" stroke-width="1.6" marker-end="url(#plan-ok-y)"/>
    <rect x="486" y="150" width="122" height="56" rx="8" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
    <text x="547" y="174" text-anchor="middle" font-size="10" font-weight="700" fill="#25804C" font-family="system-ui">Adım 3'ten</text>
    <text x="547" y="190" text-anchor="middle" font-size="10" font-weight="700" fill="#25804C" font-family="system-ui">devam eder</text>
    <text x="547" y="230" text-anchor="middle" font-size="9" fill="#1C3247" font-family="system-ui">Adım 1-2 tekrar yok</text>
    <text x="547" y="246" text-anchor="middle" font-size="9" fill="#1C3247" font-family="system-ui">hesap web'e taşınmaz</text>
  </g>
</svg>
---
1. **Araştır (plan modu):** `shift+tab` ile plan moduna geçersin. Ajan dosyaları okur ve araştırır, ama tek satır kod yazmaz.
2. **Planla:** Ajan önerisini bir ExecPlan (yürütme planı) olarak `docs/exec-plans/active/ilerleme-yuzdesi.md` dosyasına yazar: üç adım, her biri doğrulamasıyla.
3. **Onayla:** Planı sen okursun. Yanlış yol burada, kod yazılmadan yakalanır; düzeltmenin maliyeti bir PR değil, tek cümledir. Uygulama ancak onaydan sonra başlar.
4. **Uygula:** Adım 1 (`./mvnw test` yeşil) ve Adım 2 (`./mvnw verify` yeşil) biter; Adım 3 sıradadır. Her adım bitince plandaki işareti de değişir.
5. **Yaşayan belge:** Ajan Durum satırını günceller ve karar notunu yazar: yüzde service'te hesaplanır, çünkü web katmanı repo'ya doğrudan erişemez.
6. **Oturum çöker:** Sohbet geçmişi gider. ExecPlan ise diskte bir dosya olduğu için olduğu gibi kalır.
7. **Amnezi testi:** Hiçbir şey hatırlamayan yeni bir ajan yalnız planı okur, Adım 3'ten devam eder, Adım 1-2'yi tekrarlamaz ve karar notu sayesinde hesabı web katmanına taşımaz.
```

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
