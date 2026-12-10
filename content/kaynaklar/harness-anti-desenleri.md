---
baslik: "Harness Anti-Desenleri: Modelin Yolundan Ne Zaman Çekilmeli?"
yazar: "AI Öğretmen çalışma metni: Lance Martin'in (Anthropic) 'Unhobbling agent harnesses' yazısından yola çıkan özgün özet"
tarih: "2026-12-10"
url: "https://claude.dev/blog/unhobbling-agent-harnesses/"
dil: "Türkçe kavram özeti (diyagramlı)"
etiketler: 1,3
---

### Bu metin ne anlatıyor?
Harness'a (koşum takımı) eklediğin her yapı bir zamanlar bir model eksiğini kapatmak içindi: "işini iki kez
kontrol et" talimatı, her adımdan sonra çalışan bir inceleyici, sabit bir adım sırası, büyük harfle yazılmış
"MUTLAKA". Model güçlendikçe bu yapıların bir kısmı yardım etmeyi bırakır ve modeli **engellemeye** başlar.
Bu metin, Anthropic'in bu tür yapılara verdiği adla **anti-desenleri** (anti-pattern: bir zamanlar doğru olan,
artık zarar veren alışkanlık) sekiz başlıkta topluyor. Her biri için şunları görürsün: neden eklenmişti, neden
artık zarar veriyor, yerine ne konuyor ve **hangi yapı mutlaka kalmalı**. Kaynak bir satıcı yazısı; sayıları
satıcının kendi küçük testinden geliyor. Bu yüzden metnin sonunda ağır bir şerh var.

### Bu metinde geçen temel terimler
- **Yapı (structure):** harness'ın modele dışarıdan dayattığı her şey: talimat, iş akışı, araç sınırı, alt ajan
  rolü, bütçe.
- **Anti-desen (anti-pattern):** bir zamanlar işe yarayan, bugün maliyet ekleyip fayda getirmeyen ya da
  sonucu kötüleştiren alışkanlık.
- **Vurgu sözcüğü (booster):** prompt'ta modeli daha çok çabalatmak için kullanılan ÖNEMLİ, MUTLAKA, KRİTİK
  gibi büyük harfli sözcükler.
- **Effort (çaba) parametresi:** modelin ne kadar düşünüp ne kadar iş yapacağını API'den ayarlayan düğme.
  Ayrıntı: [`model-ve-caba.md`](model-ve-caba.md) §3.
- **Eval (değerlendirme testi):** bir değişikliğin sonucu iyileştirip iyileştirmediğini ölçen sabit test kümesi.

## Neden bu özet
Programda "yük taşımayan parça sökülür" ilkesi var ([`hafta01-harness-temelleri.md`](hafta01-harness-temelleri.md)
§5) ve bir parçanın nasıl ölçülüp söküleceğini anlatan metin var
([`harness-bakimi-olcum.md`](harness-bakimi-olcum.md)). Eksik olan şuydu: **hangi parçalar genellikle yük
taşımaz?** İlke "sök" diyor, ölçüm metni "kanıtla sök" diyor, ama elinde aday bir liste yoksa nereden
başlayacağını bilemezsin. Bu yazı, bir model üreticisinin kendi deneyiminden çıkardığı somut bir aday listesi
veriyor.

Bir uyarıyla oku: liste Claude modelleri için yazıldı ve model nesli değiştikçe değişir. Liste "bunları hemen
sil" demek değildir. Liste "önce bunlara bak, sonra ölç" demektir.

---

## Türkçe çalışma metni

### 1. Ana fikir: doğru yapı miktarı modelden modele değişir
Yazının tezi tek cümle: harness, **yapı eklemek** ile **modelin yolundan çekilmek** arasında denge kurmalıdır.

Bunu bir eğriyle düşün. Yatay eksende harness'ın ne kadar yapı dayattığı, dikey eksende ajanın başarısı var.
Hiç yapı yoksa ajan dağılır. Çok fazla yapı varsa ajan, yazarın önceden çizdiği yoldan çıkamaz. Arada bir tepe
noktası vardır. Yazı buna "goldilocks bölgesi" diyor (masaldaki kız gibi: ne çok sıcak, ne çok soğuk, tam
kararında).

Asıl gözlem şu: **yeni modelin eğrisi daha yüksek bir tepeye çıkar ve o tepe daha az yapıda durur.** Eski
modele göre tam ayarlanmış bir harness, yeni modeli fazla kısıtlar. Yani harness'ı değiştirmeden modeli
yükselttiğinde, yeni modelin sunabileceği iyileşmenin bir kısmını harness'ın kendisi yer.

Gündelik bir benzetme: yeni işe giren birine ilk hafta adım adım bir kontrol listesi verirsin. Altı ay sonra
aynı kişiye aynı listeyi vermeye devam edersen, işi senden daha iyi bildiği yerlerde onu yavaşlatırsın. Liste
yanlış değildi; sadece zamanı geçti.

```svg
<svg viewBox="0 0 660 330" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Goldilocks bölgesi: yatay eksen harness yapısı azdan çoğa, dikey eksen başarı. Eski modelin eğrisi daha fazla yapıda ve daha alçakta tepe yapar. Yeni modelin eğrisi daha yüksek bir tepeye daha az yapıda ulaşır. Eski modele göre ayarlanmış harness noktasında yeni model kendi tepesinin altında kalır: harness yeni modeli fazla kısıtlar">
  <defs>
    <marker id="ha1-ok" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#B3402F"/></marker>
  </defs>
  <text x="330" y="24" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">Goldilocks bölgesi: doğru yapı miktarı model değişince kayar</text>

  <line x1="70" y1="270" x2="600" y2="270" stroke="#1C3247" stroke-width="1.3"/>
  <line x1="70" y1="270" x2="70" y2="50" stroke="#1C3247" stroke-width="1.3"/>
  <text x="335" y="300" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">harness yapısı (talimat, adım sırası, dar araç, sabit rol) → çok</text>
  <text x="40" y="160" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui" transform="rotate(-90 40 160)">başarı</text>
  <text x="80" y="288" font-size="9.5" fill="#5D7789" font-family="system-ui">az</text>

  <path d="M80,255 C200,240 300,140 400,140 C480,140 540,210 600,240" fill="none" stroke="#5D7789" stroke-width="2.2"/>
  <text x="470" y="132" font-size="11" font-weight="700" fill="#5D7789" font-family="system-ui">eski model</text>

  <path d="M80,230 C140,120 200,70 250,70 C330,70 450,170 600,215" fill="none" stroke="#186399" stroke-width="2.6"/>
  <text x="180" y="62" font-size="11" font-weight="700" fill="#186399" font-family="system-ui">yeni model</text>

  <line x1="400" y1="140" x2="400" y2="270" stroke="#B3402F" stroke-width="1.5" stroke-dasharray="5 4"/>
  <circle cx="400" cy="140" r="4.5" fill="#5D7789"/>
  <circle cx="400" cy="126" r="4.5" fill="#186399"/>
  <circle cx="250" cy="70" r="5" fill="#186399"/>

  <rect x="420" y="232" width="190" height="30" rx="6" fill="#FBF0DE" stroke="#B3402F" stroke-width="1.2"/>
  <text x="515" y="251" text-anchor="middle" font-size="10" font-weight="700" fill="#B3402F" font-family="system-ui">eski modele ayarlı harness</text>
  <line x1="420" y1="247" x2="405" y2="247" stroke="#B3402F" stroke-width="1.3" marker-end="url(#ha1-ok)"/>

  <rect x="440" y="52" width="150" height="34" rx="6" fill="#EAF1F7" stroke="#186399" stroke-width="1.2"/>
  <text x="515" y="67" text-anchor="middle" font-size="9.5" fill="#186399" font-family="system-ui">kaybedilen başarı:</text>
  <text x="515" y="80" text-anchor="middle" font-size="9.5" fill="#186399" font-family="system-ui">yapıyı azaltınca gelir</text>
  <line x1="440" y1="76" x2="406" y2="120" stroke="#186399" stroke-width="1.1"/>
</svg>
```

### 2. Birinci grup: modelin artık sahip olmadığı bir eksiği yamamak
Bu gruptaki yapılar, eski modellerin gerçekten yaşadığı bir sorunu çözmek için eklendi. Sorun modelin içinde
çözülünce yapı yalnız maliyet bırakır.

**Doğrulama ritüelleri.** Eski modeller işi kontrol etmeden "bitti" diyebiliyordu. Harness'lar buna
"işini iki kez kontrol et" talimatıyla cevap verdi. Yazıya göre Opus 5 neslinden itibaren model, istenmeden
de kendi işini kontrol ediyor. Anthropic şimdi bu tür talimatları kaldırmayı öneriyor. Ölçüm: destek masası
testinde (aşağıda §6'da anlatılıyor) "her iade ya da üst birime aktarma sonrası siparişi yeniden sorgula"
talimatı, 44 biletin ortalamasında bilet başına maliyeti 1,59 sentten 1,95 sente çıkardı (yaklaşık %23).
Başarı değişmedi. Talimat, gereksiz sorgular ekledi.

**Gereksiz ara incelemeler.** Eski modeller uzun işlerde tutarlılığı kaybediyordu. Harness'lar her ara
aşamadan sonra bir inceleyici çalıştırdı. Anthropic'in kendi örneği: Opus 4.5 ile bir oyun yapıcı uygulama
geliştirirken her derleme aşamasından sonra uygulamayı test eden ayrı bir değerlendirici ajan kullandılar.
Opus 4.6 ile bu değerlendiriciyi ara aşamalardan alıp **bitmiş uygulamanın tek bir son kontrolüne**
taşıdılar. Ölçüm: her araç çağrısını denetleyen bir inceleyici modeli maliyeti 1,81 sentten 3,42 sente çıkardı
(yaklaşık %89). Doğruluk iyileşmedi.

Bu madde programdaki bir ilkeyle çelişmiyor, onu inceltiyor.
[`hafta01-harness-temelleri.md`](hafta01-harness-temelleri.md) §4 "işi yapan ile yargılayan ayrılır" der. O
ilke yerinde kalır. Değişen şey yargılamanın **zamanıdır**: her adımda değil, iş bitince ve açık bir bitiş
ölçütüne göre.

**Akıl yürütme iskeleleri.** Model eskiden yalnız görünür çıktısında düşünebiliyordu. Harness'lar
"önce sesli düşün" ya da "`<brainstorm>` etiketleri içinde fikir üret" gibi talimatlar ekledi; sonra da araç
çağrıları arasında düşünmek için ayrı bir "think" aracı geldi. Claude 4 neslinden itibaren model araç çağrıları
arasında kendiliğinden düşünebiliyor (interleaved thinking: araç çağrılarının arasına serpiştirilmiş düşünme).
Bu yüzden ayrı think aracı çoğu durumda gereksiz. Yazıya göre Opus 5.5'te "düşünceni yaz" türü talimatlar
isteğin reddedilmesine bile yol açabiliyor. Bu madde için sayı verilmemiş.

```svg
<svg viewBox="0 0 660 320" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Solda eski düzen: ajan her araç çağrısını yapmadan önce bir inceleyici modelden geçirir; destek masası testinde maliyet bilet başına 1,81 sentten 3,42 sente çıktı, yaklaşık yüzde 89, doğruluk iyileşmedi. Sağda önerilen düzen: ajan işi kendi döngüsünde bitirir, bitmiş iş açık bitiş ölçütüne göre bir kez denetlenir, somut hata ajana geri gönderilir ve yeniden deneme sayısı sınırlıdır. İşi yapan ile yargılayan yine ayrıdır, yalnız yargılama sona taşınmıştır">
  <defs>
    <marker id="ha2-ok" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#1C3247"/></marker>
    <marker id="ha2-okk" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#B3402F"/></marker>
    <marker id="ha2-oky" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#25804C"/></marker>
  </defs>
  <text x="330" y="24" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">Yargılamanın zamanı: her adımda değil, iş bitince</text>

  <rect x="16" y="44" width="300" height="230" rx="12" fill="#FBF0DE" stroke="#B3402F" stroke-width="1.5"/>
  <text x="166" y="66" text-anchor="middle" font-size="12.5" font-weight="700" fill="#B3402F" font-family="system-ui">Eski: adım başına inceleme</text>
  <rect x="36" y="86" width="80" height="36" rx="8" fill="#FFFFFF" stroke="#1C3247" stroke-width="1.2"/>
  <text x="76" y="109" text-anchor="middle" font-size="11" font-weight="700" fill="#1C3247" font-family="system-ui">ajan</text>
  <rect x="136" y="86" width="80" height="36" rx="8" fill="#FFFFFF" stroke="#B3402F" stroke-width="1.4"/>
  <text x="176" y="109" text-anchor="middle" font-size="11" font-weight="700" fill="#B3402F" font-family="system-ui">inceleyici</text>
  <rect x="236" y="86" width="64" height="36" rx="8" fill="#FFFFFF" stroke="#1C3247" stroke-width="1.2"/>
  <text x="268" y="109" text-anchor="middle" font-size="11" font-weight="700" fill="#1C3247" font-family="system-ui">araç</text>
  <line x1="116" y1="104" x2="132" y2="104" stroke="#1C3247" stroke-width="1.4" marker-end="url(#ha2-ok)"/>
  <line x1="216" y1="104" x2="232" y2="104" stroke="#1C3247" stroke-width="1.4" marker-end="url(#ha2-ok)"/>
  <path d="M268,122 C268,150 76,150 76,126" fill="none" stroke="#1C3247" stroke-width="1.3" marker-end="url(#ha2-ok)"/>
  <text x="172" y="166" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">her araç çağrısında tekrar</text>
  <text x="166" y="200" text-anchor="middle" font-size="12" font-weight="700" fill="#B3402F" font-family="system-ui">maliyet 1,81 → 3,42 sent (~%89)</text>
  <text x="166" y="220" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">doğruluk: iyileşmedi</text>
  <text x="166" y="252" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">eski modellerde uzun işte tutarlılığı korumak içindi</text>

  <rect x="344" y="44" width="300" height="230" rx="12" fill="#E9F4EE" stroke="#25804C" stroke-width="1.8"/>
  <text x="494" y="66" text-anchor="middle" font-size="12.5" font-weight="700" fill="#25804C" font-family="system-ui">Önerilen: bitmiş işe tek denetim</text>
  <rect x="364" y="86" width="110" height="36" rx="8" fill="#FFFFFF" stroke="#1C3247" stroke-width="1.2"/>
  <text x="419" y="109" text-anchor="middle" font-size="11" font-weight="700" fill="#1C3247" font-family="system-ui">ajan ⇄ araçlar</text>
  <rect x="510" y="86" width="116" height="36" rx="8" fill="#FFFFFF" stroke="#25804C" stroke-width="1.5"/>
  <text x="568" y="103" text-anchor="middle" font-size="10.5" font-weight="700" fill="#25804C" font-family="system-ui">son denetim</text>
  <text x="568" y="116" text-anchor="middle" font-size="9" fill="#1C3247" font-family="system-ui">açık bitiş ölçütü</text>
  <line x1="474" y1="104" x2="506" y2="104" stroke="#25804C" stroke-width="1.5" marker-end="url(#ha2-oky)"/>
  <path d="M568,122 C568,160 419,160 419,126" fill="none" stroke="#B3402F" stroke-width="1.3" stroke-dasharray="4 3" marker-end="url(#ha2-okk)"/>
  <text x="494" y="176" text-anchor="middle" font-size="10" fill="#B3402F" font-family="system-ui">somut hata geri döner, deneme sayısı sınırlı</text>
  <text x="494" y="208" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">işi yapan ile yargılayan yine ayrı</text>
  <text x="494" y="228" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">yalnız yargılama sona taşındı</text>
  <text x="494" y="252" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">bu depoda: ./mvnw verify = bitiş ölçütü</text>

  <rect x="16" y="284" width="628" height="28" rx="8" fill="#F2F6F9" stroke="#5D7789" stroke-width="1.2"/>
  <text x="330" y="303" text-anchor="middle" font-size="11" font-weight="700" fill="#1C3247" font-family="system-ui">Sayılar satıcının oyuncak testinden; senin harness'ında önce ve sonra eval koşmadan karar verme.</text>
</svg>
```

### 3. İkinci grup: modele problemi nasıl çözeceğini söylemek
Bu gruptaki yapılar sonucu değil **yolu** dayatır. Yol yazıldığı günün en iyi yoluydu; model artık kendi
yolunu bulabildiğinde yazılmış yol bir tavana dönüşür.

**Sabit süreç talimatı.** Eski modeller bir işi nasıl yapacakları konusunda yönlendirmeye ihtiyaç duyuyordu.
Harness'lar bu yönlendirmeyi kodda sabit sıralı bir iş akışı (workflow) ya da kural listesi olarak ekledi.
Yazıya göre Claude Code, Opus 5 ve Fable 5 gibi modeller için sistem prompt'unun %80'inden fazlasını sildi; içinde
pek çok sabit kural vardı. Kodlama eval'lerinde ölçülebilir bir kayıp olmamış. Yazının verdiği örnek öğretici:
eski prompt "varsayılan olarak yorum yazma" diyordu. Bu kural önceden verilmiş bir karardı ve ayrıntılı
belgeleme yorumları olan bir kod tabanında yanlıştı. Yerine gelen talimat "çevredeki kodun yorum yoğunluğuna,
adlandırmasına ve deyişine uy" diyor. Karar prompt'tan modele geçti; model kararı kod tabanına bakarak veriyor.

**Dar araçlar.** Tek bir işi yapan dar araç (örneğin yalnız mesaj gönderen bir araç), zayıf bir modelin o
eylemi bulmasını kolaylaştırır. Ama aracı yazan kişi aracın neler yapabileceğine önceden karar verdiği için,
güçlü bir model için dar araç bir **tavan** olur. Genel araçlar (kabuk, SQL veritabanı) modelin iyi bildiği
basit bir arayüzü geniş bir kullanım alanıyla birleştirir. Yazının örneği bir matematik ispatı projesi
(Fermat'nın Son Teoremi'nin bilgisayarla doğrulanabilir hâle getirilmesi): ajanlara bir mesajlaşma aracı
yerine ortak bir SQL veritabanı verildi ve tabloları ajanların lideri kendisi kurdu (duyurular, görev atamaları,
notlar, alt görevler, biten işler). 1.000 ajanlık ekip 30 saatte bu tablolara 36.612 kez yazdı ve 311.734 kez
okudu. Bu fikir programa yabancı değil: [`claude-code-koken-miti.md`](claude-code-koken-miti.md) §2'deki
"oku, düzenle, kabuk çalıştır" primitif minimalizmi aynı yöne bakıyor.

**Yanlış ayarlanmış alt ajanlar.** Eski harness'lar işi önceden tanımlanmış alt ajan rollerine bölüyor ve
"bu işi şu uzmana devret" kararını zorunlu tutuyordu. Yazıya göre model artık bağlamını daha iyi yönetiyor ve
gerektiğinde kendiliğinden alt ajana iş veriyor. Anthropic birkaç kurumsal kurulumda, bağlamını skill'lerle
yöneten tek bir ajanın, önceden tanımlanmış uzman alt ajan ekibinden çoğu zaman daha iyi sonuç verdiğini
gözlemlemiş (bu iddia için sayı verilmemiş). Ölçüm: bilgi toplamayı bir uzmana **devretmeyi zorunlu tutmak**
(uzmanı yalnız kullanılabilir bırakmak yerine) maliyeti 1,63 sentten 2,52 sente çıkardı (yaklaşık %55). Uzman
kendi sorgularını yaptı, ana ajan da çoğu zaman aynı siparişi yeniden sorguladı.

### 4. Üçüncü grup: kaynak sinyallerini gizlemek ya da bozmak
Bir işin nasıl yapılacağına karar verirken model, ne kadar zamanı olduğunu, ne kadar harcayabileceğini ve ne
kadar uğraşması gerektiğini bilmekten fayda görür. Harness bu sinyalleri gizlediğinde ya da yanlış verdiğinde
model yanlış plan yapar.

**Çok küçük token bütçesi.** Modelden modele token kullanımı değişir: yazıya göre düşünme özelliği Opus 4.8'e
kadar varsayılan olarak kapalıydı, Opus 5.5'te hep açık. Bir model için yeterli olan bütçe ötekine küçük gelir.
Deney: 12 biletlik bir vardiya için 6.000 token bütçe verildi ve modele bir geri sayım gösterildi. **Sınırı
hiçbir şey zorlamıyordu.** Yine de geri sayım azaldıkça model durdu ve devir notları (handoff) yazdı; o notları
alacak kimse yoktu. Her vardiyanın son beş biletinde çözüm oranı %41'de kaldı (90 biletten 37'si). Aynı geri
sayım 40.000 token'dan başladığında oran %100 oldu (90'da 90).

Bu deneyin dersi ince: model sınırı **gördüğü için** erken toparladı. Görünür ama gerçekçi olmayan bir sınır,
hiç sınır olmamasından kötü olabilir.

**Zaman duygusunun olmaması.** Harness bir zaman aşımı (timeout) koyar ama geçen süreyi göstermezse, model ne
kadar çalıştığını yanlış tahmin eder. Bitiremeyeceği bir işe başlar ya da işini kontrol etmeye hâlâ vakti
varken durur. Yazıya göre Opus 5.5 gösterilen geçen süreye çok duyarlı ve bu, alt ajanları yönetirken işe
yarıyor: model zamanını bölüştürüp daha çok alt ajanı paralel çalıştırabiliyor. Bu madde için sayı yok.

**Vurgu sözcükleri.** ÖNEMLİ, MUTLAKA, KRİTİK gibi sözcükler, modellerin talimatlara daha az duyarlı olduğu
dönemden kaldı. Yazıya göre model artık sistem prompt'una daha duyarlı ve modelin ne kadar çabalayacağını
ayarlamanın doğru yolu effort parametresi. Vurgu sözcükleri ise "ikincil ve kalibre edilmemiş bir çaba
sinyali": ne kadar etki edeceğini bilemezsin. Ölçüm: "her bilette ekstra dikkatli ol" cümlesi, iade
biletlerinde müşterinin iade geçmişine fazladan bir bakış ekledi ve maliyeti 1,59 sentten 1,77 sente çıkardı
(yaklaşık %11).

```svg
<svg viewBox="0 0 660 300" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Kaynak sinyalinin üç yolu. Birinci yol: sınır gizli, model planlayamaz ve iş yarıda kesilir. İkinci yol: sınır görünür ama küçük; destek masası testinde 6.000 token geri sayımla vardiyanın son biletlerinde çözüm oranı yüzde 41 kaldı, model erken toparlayıp kimsenin almadığı devir notu yazdı. Üçüncü yol: sınır görünür ve işe yetecek kadar; 40.000 token geri sayımla oran yüzde 100. Hard limit yine yedek olarak kalır">
  <defs>
    <marker id="ha3-ok" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#1C3247"/></marker>
  </defs>
  <text x="330" y="24" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">Kaynak sinyali: göremediği sınıra göre plan yapamaz</text>

  <rect x="16" y="48" width="90" height="196" rx="12" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.6"/>
  <text x="61" y="140" text-anchor="middle" font-size="13" font-weight="700" fill="#4F46E5" font-family="system-ui">ajan</text>
  <text x="61" y="158" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">plan yapar</text>

  <line x1="106" y1="82" x2="150" y2="82" stroke="#1C3247" stroke-width="1.4" marker-end="url(#ha3-ok)"/>
  <rect x="154" y="56" width="486" height="54" rx="10" fill="#FBF0DE" stroke="#B3402F" stroke-width="1.4"/>
  <text x="168" y="78" font-size="12" font-weight="700" fill="#B3402F" font-family="system-ui">1. Sınır gizli</text>
  <text x="168" y="98" font-size="10.5" fill="#1C3247" font-family="system-ui">model planlayamaz; iş yarıda kesilir, ya da vakit varken durur</text>

  <line x1="106" y1="146" x2="150" y2="146" stroke="#1C3247" stroke-width="1.4" marker-end="url(#ha3-ok)"/>
  <rect x="154" y="120" width="486" height="54" rx="10" fill="#FDF3E7" stroke="#D9822B" stroke-width="1.4"/>
  <text x="168" y="142" font-size="12" font-weight="700" fill="#D9822B" font-family="system-ui">2. Görünür ama küçük: 6.000 token geri sayım</text>
  <text x="168" y="162" font-size="10.5" fill="#1C3247" font-family="system-ui">erken toparlar, kimsenin almadığı devir notu yazar: son biletlerde %41</text>

  <line x1="106" y1="210" x2="150" y2="210" stroke="#1C3247" stroke-width="1.4" marker-end="url(#ha3-ok)"/>
  <rect x="154" y="184" width="486" height="54" rx="10" fill="#E9F4EE" stroke="#25804C" stroke-width="1.8"/>
  <text x="168" y="206" font-size="12" font-weight="700" fill="#25804C" font-family="system-ui">3. Görünür ve işe yetecek kadar: 40.000 token</text>
  <text x="168" y="226" font-size="10.5" fill="#1C3247" font-family="system-ui">temposunu ayarlar, işi bitirir: son biletlerde %100</text>

  <rect x="16" y="258" width="624" height="30" rx="8" fill="#EAF1F7" stroke="#186399" stroke-width="1.2"/>
  <text x="328" y="278" text-anchor="middle" font-size="11" font-weight="700" fill="#186399" font-family="system-ui">Gerçek sınırı göster, işe göre boyutla; hard limit'i yedek olarak tut.</text>
</svg>
```

### 5. Ne kalır? Sökülmemesi gereken yapılar
Bu yazıyı "harness'ı boşalt" diye okumak en tehlikeli yanlış okumadır. Yazının kendi önerileri, birkaç yapıyı
açıkça **korur**:

- **Sınır koyan dar araçlar:** bir sınırı uygulatan ya da testle işe yaradığı gösterilen dar araç kalır. Örnek:
  yalnız okuma yetkisi veren bir veritabanı aracı.
- **Zorunlu onaylar:** model erken duruyorsa hangi tür duruşlardan kaçınması gerektiğini söylersin "ama zorunlu
  onayları korursun".
- **Hard limit'ler:** çok küçük bütçeden kaçınırsın "ama kesin sınırları yedek (backstop) olarak tutarsın".
- **Son denetim:** bitmiş işe açık bir bitiş ölçütüyle denetim kalır; somut hata modele geri gönderilir,
  yeniden deneme sayısı sınırlanır.
- **Gerekçeli kurallar:** eski kuralları silersin; tuttuğun kurallar için "ne zaman geçerli olduklarını ve
  nedenini" yazarsın.

Bu liste, programdaki guide ve sensor ayrımıyla örtüşür ([`harness-mekanigi.md`](harness-mekanigi.md) §5).
Sökülenler çoğunlukla **guide** tarafındaki koltuk değnekleridir: "iki kez kontrol et", "sesli düşün",
"MUTLAKA". Kalanlar çoğunlukla **sensor** ve sınırdır: test, onay kapısı, kesin limit, yetki sınırı. Bir
güvenlik yasağı ise hiçbir zaman "modelin artık sahip olmadığı bir eksik" değildir; o senin kararındır.
Yasakların prompt'ta değil yetkide durması gerektiğini [`ajan-sandbox-izolasyonu.md`](ajan-sandbox-izolasyonu.md)
anlatır.

Yazının özet önerileri altı başlıkta toplanıyor:

| Başlık | Yap | Kaçın |
|---|---|---|
| Doğrulama | Bitmiş işi açık bitiş ölçütüne göre denetle; somut hatayı geri gönder, denemeyi sınırla | Tekrarlanan "kontrol et" talimatları, ara kalite incelemeleri |
| Çaba | Çabayı effort parametresiyle ayarla; iş yüzeysel görünüyorsa önce effort'u artır | Vurgu sözcükleri, yazılmış akıl yürütme adımları |
| Süreç | Hedefi, nedenini ve bitiş ölçütünü ver; tuttuğun kuralın ne zaman ve neden geçerli olduğunu yaz | Sırası ya da eksiksizliği önemli değilse adım dayatmak; eskimiş kurallar |
| Araç tasarımı | Basit arayüzlü genel araçlar (kabuk, SQL); sınır koyan dar araçları koru | Birbiriyle örtüşen tek amaçlı araçlar |
| Çok ajan | Alt ajana devretmenin ne zaman değdiğini söyle; işi her parçanın ihtiyaç duyduğu bağlama göre böl | Zorunlu devir; şirket şemasını taklit eden sabit roller |
| Kaynak sinyali | Gerçek zaman ve token sınırlarını göster; hızlı mı bitirsin, kaynağı mı kullansın söyle | İşe yetmeyecek kadar küçük sınırlar (ama hard limit yedek olarak kalır) |

### 6. Kanıtın niteliği: oyuncak test ve "kendimiz yerleştirdik"
Sayıların neredeyse hepsi tek bir testten geliyor: Anthropic'in kendi kurduğu küçük bir **destek masası**
(support desk) testi. Bir ajan müşteri biletlerini çözüyor, sipariş sorguluyor, iade ya da üst birime aktarma
yapıyor. Her deney aynı harness'ı bir kez anti-desensiz, bir kez tek bir anti-desen eklenmiş hâliyle koşuyor ve
bilet başına ortalama maliyeti (sent) ve çözüm ya da doğruluk oranını karşılaştırıyor. Yazar bu testi kendisi
"oyuncak" (toy) diye niteliyor.

Yazının sonunda Anthropic, bu listeyi `claude-api` skill'i içinde iki denetim komutuna (`prompt-audit` ve
`harness-audit`) dönüştürdüğünü söylüyor. Claude Code kullanıcıları için `/doctor prompt-audit`, kendi
harness'ını yazanlar için `/claude-api prompt-audit` ve `/claude-api harness-audit`. Deney: sekiz anti-deseni
(beş prompt, üç harness) teste **tek tek kendileri yerleştirmişler** ve ilgili denetimi koşmuşlar. Ortalamada
maliyet 2,23 sentten 1,72 sente indi (yaklaşık %23), doğruluk %99,1'den %99,9'a çıktı. Yazar bu sonucu
"kendimiz yerleştirdik, örnek olarak okuyun" diye sunuyor.

Yazının kendi kapanış tavsiyesi bu metnin de ana tavsiyesidir: öneriler her harness'a uymayabilir; denetimin
önerdiği değişiklikleri uygulamadan **önce ve sonra eval koş, puanı ve maliyeti karşılaştır.** Ölçmenin nasıl
yapılacağı ve iki dönem arasındaki farkın gürültü mü gerçek mi olduğu
[`harness-bakimi-olcum.md`](harness-bakimi-olcum.md) §7'de.

Bir öneri daha var ve maliyeti düşük: gözetimsiz çalışan ajanlara **sorun bildirme aracı** ver. Eksik bir
dosya, çalışmayan bir kimlik bilgisi, hata vermeden başarısız olan bir araç gibi durumları ajan bu araçla
kaydeder. Bu kayıtlar, başka türlü göremeyeceğin harness sorunlarını ortaya çıkarır.

### 7. ⚠️ ZORUNLU ŞERH: satıcı yazısı, oyuncak test, model nesline bağlı öneriler
- **Satıcı kendi modelini ve kendi aracını anlatıyor.** Yazının bütün deneyleri Anthropic'in kendi modelleriyle
  ve kendi testinde yapıldı. Yazı, kendi denetim komutlarını önererek bitiyor. Başka üreticilerin modelleriyle
  karşılaştırma yok. Mekanik anlatım ile performans iddiasını ayır
  ([`model-ve-caba.md`](model-ve-caba.md) §5): "Opus 5.5'te think aracı gereksiz" bir mekanik bilgidir;
  "bu sekiz anti-desen her harness'ta zarar verir" bir performans iddiasıdır ve senin harness'ında doğrulanmadı.
- **Test küçük ve dağılım verilmemiş.** 44 bilet, 18 vardiya, 8 yerleştirilmiş desen. Tekrar sayısı, varyans ya
  da güven aralığı yok. Yüzde 11'lik bir maliyet farkı, gürültü bandı bilinmeden okunamaz
  ([`harness-bakimi-olcum.md`](harness-bakimi-olcum.md) §7'deki A/A deneyi, hiçbir şey değiştirilmeden bir
  oranın iki buçuk kat oynayabildiğini gösteriyor).
- **"%80'i silindi, kayıp yok" bir öz-bildirimdir.** Hangi eval'ler, kaç görev, hangi eşik: yazıda yok.
- **Fermat örneği temiz bir karşılaştırma değil.** İkinci ekibin "daha hızlı bitirip üçte bir çıktı token'ı
  harcaması", hem farklı bir modelle hem de **ilk ispatın parçalarından başlayarak** elde edildi. Kazancın ne
  kadarının genel araçlardan, ne kadarının yeni modelden ve hazır başlangıçtan geldiği ayrılamıyor.
- **Öneriler model nesline bağlı.** Liste "bugünkü Claude modelleri" için yazıldı. Daha zayıf ya da başka bir
  üreticinin modeli için goldilocks noktası başka yerdedir. Yazının kendi tezi de budur: doğru yapı miktarı
  modelden modele değişir. Bu yüzden bir yapıyı "anti-desen" diye silmeden önce, o harness'ın **hangi modelle**
  çalıştığını sor.

Bu metinden alınacak şey listenin kendisi değil, şu soru: **"Bu yapı hangi model eksiğini varsayıyordu ve o
eksik, bugün kullandığım modelde hâlâ var mı?"** Liste yalnız bu soruyu nereden sormaya başlayacağını söyler.

### 8. Bu projedeki bağ
- **Ürünün prompt'ları:** `prompts/` altındaki şablonlarda yazının saydığı vurgu sözcükleri var:
  `degerlendirme.st` ve `prompt-degerlendirme.st` dosyalarında "ÇOK ÖNEMLİ" başlığı, `aciklama.st` ve
  `ornek.st` dosyalarında büyük harfli "ASLA" ("ASLA reddetme", "REDDETME"). Ama burada önemli bir fark var: sitede sohbeti
  ziyaretçi **kendi anahtarıyla ve kendi seçtiği modelle** yapıyor (OpenRouter). Prompt'lar tek bir modele
  göre ayarlanamaz; zayıf bir model için bu vurgular hâlâ yük taşıyor olabilir. Doğru adım, bu sözcükleri
  körü körüne silmek değil, farklı modellerle önce ve sonra ölçmektir. Bu, ayrı ve eval'li bir iş olarak
  ele alınır.
- **Ajan talimatları:** Bu deponun `AGENTS.md` dosyası ALWAYS, NEVER ve ASK FIRST başlıklarını kullanıyor.
  Bunlar vurgu sözcüğü gibi görünse de çoğu bir **sınır**dır: API anahtarını git'e koymamak, uygulamayı
  127.0.0.1 dışına bağlamamak. Yazının önerisiyle uyumlu olan, bu kuralların yanında nedenlerinin de yazılı
  olmasıdır (bir kısmında ADR'ye bağlantı var). Gözden geçirilecek olanlar, gerekçesi yazmayan ve yalnız
  "daha çok çabala" diyen satırlardır.
- **Son denetim:** Bu depoda işin bitiş ölçütü `./mvnw verify` komutunun çıktısıdır; ArchUnit ve
  `IcerikYazimKurallariTest` bu ölçütün parçasıdır. Bu, yazının "bitmiş işi açık bitiş ölçütüne göre denetle"
  önerisinin ta kendisidir ve sökülmez.

---

## Öz-sınav (kendini test et)
1. "Goldilocks bölgesi" ne demek? Harness'ı değiştirmeden daha güçlü bir modele geçtiğinde neden yeni modelin
   iyileşmesinin bir kısmını kaybedebilirsin?
2. "İşini iki kez kontrol et" talimatı neden eklenmişti, neden artık maliyet ekliyor? Testteki etkisi neydi?
3. Yazı ara aşama incelemesine karşı çıkıyor. Bu, "işi yapan ile yargılayan ayrılır" ilkesiyle çelişir mi?
4. "Varsayılan olarak yorum yazma" kuralının yerine gelen talimat neydi? İkisi arasındaki fark, kararın nerede
   verildiği açısından nedir?
5. Dar bir araç hangi durumda zayıf modele yardım eder, hangi durumda güçlü modele tavan olur? Hangi dar
   araçlar her durumda kalmalıdır?
6. Bilgi toplamayı bir uzmana devretmeyi zorunlu tutmak maliyeti neden artırdı?
7. 6.000 token deneyinde sınırı hiçbir şey zorlamıyordu. Model neden yine de erken durdu ve bundan ne
   çıkarırsın?
8. Vurgu sözcükleri neden "kalibre edilmemiş" bir çaba sinyalidir? Yerine ne önerilir?
9. Yazının "korunmalı" dediği dört yapıyı say. Bunlar guide mı, sensor mı?
10. Denetim komutları maliyeti %23 düşürdü ve doğruluğu artırdı. Bu sonucu neden "örnek" olarak okumalısın?
11. Fermat örneğindeki "üçte bir token" sonucu neden temiz bir karşılaştırma değildir?
12. Bu projenin `prompts/` şablonlarındaki "ÇOK ÖNEMLİ" ve "ASLA" ifadelerini bu yazıya dayanarak hemen silmek
    neden yanlış olur? Doğru adım nedir?

### Cevap anahtarı (önce kendin cevapla, sonra bak)
1. Başarının en yüksek olduğu yapı miktarı. Yeni modelin tepesi daha yüksektir ve daha az yapıda durur; eski
   modele göre ayarlanmış harness yeni modeli fazla kısıtlar, yani yeni modeli kendi tepesinin altında tutar.
2. Eski modeller işi kontrol etmeden bitirdiği için eklendi. Yeni modeller kendiliğinden kontrol ediyor;
   talimat gereksiz sorgular ekliyor. Testte maliyet yaklaşık %23 arttı (1,59 → 1,95 sent), başarı değişmedi.
3. Çelişmez. Ayrı bir yargılayıcı yine vardır; değişen yargılamanın zamanıdır: her adımda değil, iş bitince ve
   açık bir bitiş ölçütüne göre.
4. "Çevredeki kodun yorum yoğunluğuna, adlandırmasına ve deyişine uy." Eski kural kararı önceden prompt'ta
   veriyordu; yeni talimat kararı modele bırakıyor, model de kod tabanına bakarak karar veriyor.
5. Zayıf modelin bir eylemi bulmasını kolaylaştırdığında yardım eder; aracı yazan kişi neyin yapılabileceğine
   önceden karar verdiği için güçlü modele tavan olur. Bir sınır koyan ya da testle faydası gösterilen dar
   araçlar kalır.
6. Uzman kendi sorgularını yaptı, ana ajan da aynı siparişi çoğu zaman yeniden sorguladı: iş iki kez yapıldı.
7. Sınırı gördüğü için. Geri sayım azalınca model işi bırakıp devir notu yazdı. Görünür ama gerçekçi olmayan
   bir sınır, planı bozar; sınırı işe göre boyutlandırmak gerekir.
8. Ne kadar ek çaba doğuracağı bilinmez ve öngörülemeyen ek işler ekleyebilir (testte iade geçmişine fazladan
   bakış, yaklaşık %11 maliyet). Yerine effort parametresi önerilir.
9. Sınır koyan dar araçlar, zorunlu onaylar, hard limit'ler ve bitmiş işe son denetim. Çoğunlukla sensor ve
   sınırdır; sökülenler çoğunlukla guide tarafındaki koltuk değnekleridir.
10. Çünkü anti-desenleri Anthropic kendisi yerleştirdi ve aynı oyuncak testte ölçtü; varyans verilmedi.
    Denetimin gerçek bir harness'ta ne bulacağı bu deneyden çıkarılamaz.
11. İkinci ekip farklı bir modelle ve ilk ispatın parçalarından başladı. Kazancın genel araçlardan mı,
    modelden mi, hazır başlangıçtan mı geldiği ayrılamaz.
12. Çünkü sitede sohbeti ziyaretçinin seçtiği model yapıyor; zayıf bir model için vurgu hâlâ işe yarıyor
    olabilir ve yazının önerileri yalnız güncel Claude modelleri için ölçüldü. Doğru adım farklı modellerle
    önce ve sonra eval koşmaktır.

## Kaynak ve lisans
- **Lance Martin (Anthropic), "Unhobbling agent harnesses: Common anti-patterns to avoid"**, claude.dev
  blogu, 8 Aralık 2026: https://claude.dev/blog/unhobbling-agent-harnesses/
  © 2026 Anthropic; yazı açık bir lisansla yayımlanmamıştır.
  **Bu metin yazının çevirisi değildir; kavramları kendi örneklerimizle anlatan özgün bir çalışma metnidir.**
  Bölüm düzeni, benzetmeler, guide ve sensor eşlemesi, "ne kalır" bölümü, bu projeyle bağ, öz-sınav ve üç
  diyagram bu programa aittir; yazıdan yalnız olgular (anti-desenler, deney sayıları, öneriler) alınmış ve
  kaynağı belirtilmiştir. *Şerh: satıcının kendi modelleri ve kendi oyuncak testi; denetim deneyi yerleştirilmiş
  desenlerle yapıldı; öneriler model nesline bağlıdır (§7).*
- Yazının dayandığı ve bu metinde adı geçen başka kaynaklar (Anthropic mühendislik yazıları: uzun süreli
  ajanlar için harness tasarımı, think aracı, Fermat'nın Son Teoremi'nin biçimselleştirilmesi) bu metin için
  ayrıca okunmadı; olgular Martin'in yazısında aktarıldığı biçimiyle verildi.

### Bu programdaki ilgili kaynaklar
- [`harness-bakimi-olcum.md`](harness-bakimi-olcum.md): bu listedeki bir adayı nasıl ölçüp geri alınabilir
  biçimde sökeceğin ve farkın gürültü mü gerçek mi olduğunu nasıl anlayacağın.
- [`hafta01-harness-temelleri.md`](hafta01-harness-temelleri.md): "yük taşımayan parça sökülür" ve "işi yapan
  ile yargılayan ayrılır" ilkeleri.
- [`harness-mekanigi.md`](harness-mekanigi.md): guide ve sensor ayrımı (§5) ve harness'ın geleceği (§7).
- [`claude-code-koken-miti.md`](claude-code-koken-miti.md): "bir sonraki model için inşa et" ve primitif
  minimalizmi.
- [`model-ve-caba.md`](model-ve-caba.md): effort parametresi ve satıcı kaynağını okuma refleksi.
- [`ajan-sandbox-izolasyonu.md`](ajan-sandbox-izolasyonu.md): yasakların prompt'ta değil yetkide durması.
