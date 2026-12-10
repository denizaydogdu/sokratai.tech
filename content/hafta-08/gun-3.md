---
hafta: 8
gun: 3
baslik: "Evaluation: AI-as-judge"
---

## Ders

### Bugün ne öğreneceksin?
Kod için testin ne olduğunu biliyorsun: kırmızı yanar ve neyin yanlış olduğunu söyler. Peki bir **özetin** ya da bir açıklamanın doğru olduğunu makine nasıl söyler? Bugün açık uçlu AI çıktısının nasıl ölçüldüğünü öğreniyorsun: altın küme, rubrik ve bir modelin başka bir modelin çıktısını puanlaması.

### Temel kavramlar
- **Değerlendirme (evaluation):** Bir AI çıktısının ne kadar iyi olduğunu **tekrarlanabilir** biçimde ölçmek. "İzlenimim iyi" ölçüm değildir; ölçüm, aynı girdiyle yeniden çalıştırılabilen şeydir.
- **Altın küme (golden set):** Beklenen cevabı elle onaylanmış, sabit kalan örnek listesi (20-50 örnek yeter). Prompt'u, modeli ya da parçalama ayarını değiştirdiğinde aynı kümeyi koşturup **önce/sonra** karşılaştırırsın. Küme değişirse karşılaştırma anlamını kaybeder.
- **Rubrik (rubric):** Puanlama ölçütleri cetveli: maddeler, puan aralıkları ve "tam puan neye denir" tanımı.
- **AI-as-judge (yargılayan model):** Bir çıktıyı, **ikinci bir modelin** rubriğe göre puanlaması. Kritik olan model değil, **rubriktir**: rubrik yoksa judge (hakem model) yalnız kanaat bildirir.
- **Yayın öncesi (offline) ölçüm:** Altın küme üzerinde, kullanıcıya çıkmadan yapılan ölçüm. **Canlı (online) ölçüm:** gerçek kullanıcı davranışından gelen sinyal: cevap kopyalandı mı, kullanıcı soruyu tekrar sordu mu, başparmak yukarı/aşağı. İkisi birbirinin yerine geçmez: offline hızlı ve kontrollüdür ama gerçek kullanımı temsil etmeyebilir; online gerçektir ama yavaş, gürültülü ve zarar oluştuktan sonra gelir.

Sınav kâğıdını öğrencinin kendisi okumaz. Kâğıdı, elinde rubrik olan **başka biri** okur. "Bu cevap iyi mi?" diye sorarsan herkes kendi cevabına iyi der; "gerekçe var mı, 0-20 puan" diye sorarsan cevap ölçülebilir hâle gelir.

Judge kurulumunun dört parçası var: **girdi** (değerlendirilecek çıktı + görev), **rubrik**, **judge** (üreten modelden bağımsız bir çağrı, ideal olarak farklı model), **çıktı** (madde madde puan + **gerekçe**; yalnız sayı isteme).

### Somut örnek
Örnek: AI Öğretmen'den sohbette bir günün dersini özetlemesini istediğini düşün. Bu "gün özeti" için 5 maddelik rubrik (her biri 0-20, toplam 100):
- **Doğruluk:** Olgusal hata var mı? Tam puan = tek bir yanlış ifade yok.
- **Eksiksizlik:** Günün ana kavramı ve alt maddeleri kapsandı mı? Tam puan = kilit kavram atlanmamış.
- **Gerekçe:** "Şöyledir" demekle kalmayıp **neden** öyle olduğunu açıklıyor mu?
- **Örnek:** Somut, projeden ya da gerçek hayattan bir örnek var mı?
- **Netlik:** Jargon açıklanmış mı, taranabilir mi? Tam puan = yeni başlayan okur takılmadan anlıyor.

Tuzaklar, hepsi somut:
- **Pozisyon yanlılığı:** İki cevabı yan yana verirsen judge çoğu zaman cevabın sıradaki konumuna göre birini (genelde **önce geleni**) kayırır. *Çözüm:* aynı çifti sırayı ters çevirip ikinci kez sor; kazanan değişiyorsa sonuç güvenilmezdir.
- **Kendine benzeyeni kayırma:** Judge kendi ürettiğine ya da kendi üslubuna benzeyene yüksek puan verir. Bu, Hafta 1, Gün 4'te gördüğün eğilimin (ajan kendi çıktısını kendinden emin bir dille över) judge'daki karşılığıdır. *Çözüm:* üreten ve yargılayan ayrı çağrılar, tercihen ayrı modeller.
- **Uzunluk yanlılığı:** Uzun cevap "daha çalışılmış" görünür. *Çözüm:* rubrikte uzunluk maddesi **yok**; kısa ve eksiksiz cevap tam puan alır.
- **Gerekçesiz puan:** Yalnız "78/100" isteyen judge tutarsızdır. *Çözüm:* her madde için 1 cümle gerekçe zorunlu.
- **Judge'ın sınırı:** Judge nihai hakem değildir. Öznel ve yüksek riskli kararlarda, rastgele seçilmiş örnekleri bir insanın denetlemesi şarttır; judge puanlarını arada bir insan puanlarıyla karşılaştırıp kalibre et.

Gün özeti örneğini girdiden insan denetimine kadar adım adım izle:

```sahne
baslik: Bir gün özeti judge ile nasıl puanlanır?
onek: hakem
---
<svg viewBox="0 0 640 316" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="AI-as-judge kurulumu: görev ve üretilen özet girdi olur, beş maddelik rubrikle birlikte ayrı bir judge çağrısına gider, judge her madde için puan ve gerekçe döndürür, aynı kurulum altın kümenin her örneğinde koşar, bir insan rastgele örnekleri puanlar ve iki puan karşılaştırılır">
  <defs>
    <marker id="hakem-ok" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#5D7789"/></marker>
    <marker id="hakem-ok-y" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#25804C"/></marker>
  </defs>
  <text x="320" y="24" text-anchor="middle" font-size="13" font-weight="700" fill="#1C3247" font-family="system-ui">Bir gün özeti judge ile nasıl puanlanır?</text>

  <rect x="24" y="114" width="128" height="48" rx="6" fill="#FFFFFF" stroke="#1C3247" stroke-width="1.5"/>
  <text x="88" y="134" text-anchor="middle" font-size="10" font-weight="700" fill="#1C3247" font-family="system-ui">Özet</text>
  <text x="88" y="150" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">üretilen çıktı</text>

  <g id="hakem-adim-1">
    <rect x="12" y="40" width="152" height="132" rx="8" fill="none" stroke="#186399" stroke-width="1.5" stroke-dasharray="5 4"/>
    <text x="88" y="58" text-anchor="middle" font-size="11" font-weight="700" fill="#186399" font-family="system-ui">Girdi</text>
    <rect x="24" y="66" width="128" height="40" rx="6" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
    <text x="88" y="82" text-anchor="middle" font-size="10" font-weight="700" fill="#186399" font-family="system-ui">Görev</text>
    <text x="88" y="97" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">günün dersini özetle</text>
  </g>

  <g id="hakem-adim-2">
    <rect x="12" y="184" width="152" height="110" rx="8" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.5"/>
    <text x="88" y="202" text-anchor="middle" font-size="10" font-weight="700" fill="#A86300" font-family="system-ui">Rubrik: 5 madde × 0-20</text>
    <text x="26" y="220" text-anchor="start" font-size="10" fill="#1C3247" font-family="system-ui">Doğruluk</text>
    <text x="26" y="234" text-anchor="start" font-size="10" fill="#1C3247" font-family="system-ui">Eksiksizlik</text>
    <text x="26" y="248" text-anchor="start" font-size="10" fill="#1C3247" font-family="system-ui">Gerekçe</text>
    <text x="26" y="262" text-anchor="start" font-size="10" fill="#1C3247" font-family="system-ui">Örnek</text>
    <text x="26" y="276" text-anchor="start" font-size="10" fill="#1C3247" font-family="system-ui">Netlik</text>
  </g>

  <g id="hakem-adim-3">
    <line x1="166" y1="128" x2="204" y2="128" stroke="#5D7789" stroke-width="1.6" marker-end="url(#hakem-ok)"/>
    <path d="M166,240 L186,240 L186,160 L204,160" fill="none" stroke="#5D7789" stroke-width="1.6" marker-end="url(#hakem-ok)"/>
    <rect x="208" y="108" width="136" height="70" rx="8" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.5"/>
    <text x="276" y="132" text-anchor="middle" font-size="10.5" font-weight="700" fill="#4F46E5" font-family="system-ui">Judge (hakem model)</text>
    <text x="276" y="150" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">ayrı çağrı,</text>
    <text x="276" y="164" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">tercihen farklı model</text>
  </g>

  <g id="hakem-adim-4">
    <line x1="346" y1="140" x2="368" y2="140" stroke="#5D7789" stroke-width="1.6" marker-end="url(#hakem-ok)"/>
    <rect x="372" y="52" width="184" height="116" rx="8" fill="#FFFFFF" stroke="#4F46E5" stroke-width="1.5"/>
    <text x="464" y="72" text-anchor="middle" font-size="10.5" font-weight="700" fill="#4F46E5" font-family="system-ui">Puan + gerekçe</text>
    <text x="384" y="92" text-anchor="start" font-size="9.5" fill="#1C3247" font-family="system-ui">Doğruluk 20: yanlış ifade yok</text>
    <text x="384" y="108" text-anchor="start" font-size="9.5" fill="#1C3247" font-family="system-ui">Eksiksizlik 14: kavram eksik</text>
    <text x="384" y="124" text-anchor="start" font-size="9.5" fill="#1C3247" font-family="system-ui">Gerekçe 18: nedeni açık</text>
    <text x="384" y="140" text-anchor="start" font-size="9.5" fill="#1C3247" font-family="system-ui">Örnek 6: somut örnek yok</text>
    <text x="384" y="156" text-anchor="start" font-size="9.5" fill="#1C3247" font-family="system-ui">Netlik 18: jargon açıklanmış</text>
  </g>

  <g id="hakem-adim-5">
    <rect x="208" y="208" width="136" height="46" rx="8" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
    <text x="276" y="226" text-anchor="middle" font-size="10" font-weight="700" fill="#186399" font-family="system-ui">Altın küme</text>
    <text x="276" y="242" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">20-50 örnek, sabit</text>
    <line x1="276" y1="206" x2="276" y2="182" stroke="#5D7789" stroke-width="1.6" marker-end="url(#hakem-ok)"/>
    <text x="284" y="198" text-anchor="start" font-size="9" fill="#5D7789" font-family="system-ui">her örnek koşulur</text>
  </g>

  <g id="hakem-adim-6">
    <line x1="464" y1="170" x2="464" y2="192" stroke="#25804C" stroke-width="1.6" stroke-dasharray="4 3" marker-end="url(#hakem-ok-y)"/>
    <text x="472" y="186" text-anchor="start" font-size="9" fill="#25804C" font-family="system-ui">rastgele örnek</text>
    <rect x="388" y="196" width="152" height="48" rx="8" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
    <text x="464" y="216" text-anchor="middle" font-size="10.5" font-weight="700" fill="#25804C" font-family="system-ui">İnsan denetimi</text>
    <text x="464" y="232" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">rastgele örnekleri puanlar</text>
  </g>

  <g id="hakem-adim-7">
    <line x1="464" y1="246" x2="464" y2="258" stroke="#25804C" stroke-width="1.6" marker-end="url(#hakem-ok-y)"/>
    <rect x="372" y="262" width="256" height="44" rx="8" fill="#1C3247"/>
    <text x="500" y="280" text-anchor="middle" font-size="10" font-weight="700" fill="#FFFFFF" font-family="system-ui">Judge puanı insan puanına yakın mı?</text>
    <text x="500" y="296" text-anchor="middle" font-size="9.5" fill="#EAF1F7" font-family="system-ui">Uzaksa rubrik net değil: maddeyi düzelt</text>
  </g>
</svg>
---
1. **Girdi:** Değerlendirilecek girdi iki parçadır: görev ("günün dersini özetle") ve AI Öğretmen'in ürettiği özet.
2. **Rubrik:** Beş madde (doğruluk, eksiksizlik, gerekçe, örnek, netlik), her biri 0-20 puan; her maddenin "tam puan neye denir" cümlesi yazılıdır.
3. **Judge (hakem model):** Girdi ile rubrik, özeti üreten çağrıdan bağımsız bir çağrıya, tercihen farklı bir modele gider. Böylece judge'ın kendine benzeyeni kayırma riski azalır.
4. **Puan ve gerekçe:** Judge her madde için bir puan ve bir cümle gerekçe döndürür. Yalnız "78/100" gibi tek bir sayı isteyen judge tutarsızdır.
5. **Altın küme:** Aynı kurulum, 20-50 örnekten oluşan sabit kümenin her örneğinde koşar. Prompt ya da model değişince önce/sonra puanları bu kümede karşılaştırılır.
6. **İnsan denetimi:** Judge nihai hakem değildir. Bir insan, rastgele seçilmiş örnekleri aynı rubrikle kendisi puanlar.
7. **Kalibrasyon:** Judge puanı ile insan puanı karşılaştırılır. Birbirine yakın çıkmıyorsa rubrik yeterince net değildir ve maddeler düzeltilir.
```

### Sık yapılan hata
- **Rubriksiz "bu iyi mi?" sormak.** Bu, ajanın kendi işini onaylamasından farksızdır.
- **Altın kümeyi büyütmeye çalışmak.** 30 iyi seçilmiş örnek, 500 rastgele örnekten daha faydalıdır ve gerçekten çalıştırılır.
- **Kümeyi sessizce değiştirmek.** Puan yükselince "iyileştik" dersin; oysa sınav kolaylaşmıştır.
- **Yalnız canlı sinyale güvenmek.** Hata kullanıcıya ulaştıktan sonra ölçmüş olursun.

### Görevlere geçmeden önce
Rubriğini yazarken her madde için "tam puan neye denir" cümlesini de yaz. Bu cümle yoksa madde ölçüt değil, temennidir. Sonra rubriği bir tanıdığına ver ve aynı çıktıyı puanlatmayı düşün: iki puan birbirine yakın çıkmıyorsa rubrik yeterince net değildir.

**Derinleşmek istersen:** "Bu haftanın kaynakları" kutusundaki **Değerlendirme-Güdümlü Geliştirme (EDD) ve LLM Gözlemlenebilirliği** metninin §10 "Ölçümü ölçmek: beş ek disiplin (AIEFS ekleri)" bölümü (AIEFS: metnin yararlandığı *AI Engineering from Scratch* ders dizisi), bugünkü judge'ın yanlış şeyi ölçmemesi için somut araçlar verir. Oradaki §10.2 (eşleştirilmiş karşılaştırma + bootstrap, yani yeniden örnekleme), küçük bir altın kümede "A, B'den iyi" demeden önce farkın gürültü mü gerçek mi olduğunu sınar; §10.3 ise bir koruma filtresini iki yönden, eksik ret ve aşırı ret olarak ölçmeyi öğretir, çünkü tek bir sayı iki farklı arızayı birbirine karıştırır. Rubriği yazmak için şart değil; önce/sonra karşılaştırmana güvenmek istersen oku.

## Görevler
- [ ] Evaluation bölümünü oku
- [ ] Kendi AI özelliğin için 5 maddelik bir değerlendirme rubriği yaz
  > Doğruluk (0-20): tam puan = taslaktaki her iade koşulu politika metniyle uyuşuyor.
  > Kaynağa dayanma (0-20): tam puan = her iddianın yanında politikadaki bölüm adı var, uydurma bölüm yok.
  > Eksiksizlik (0-20): tam puan = müşterinin sorduğu her şey (süre, kargo ücreti, para iadesi) cevaplanmış.
  > Sonraki adım (0-20): tam puan = müşteri ne yapacağını tek okumada anlıyor.
  > Üslup (0-20): tam puan = kibar, kısa ve şirket diline uygun; uzunluk tek başına puan getirmez.
