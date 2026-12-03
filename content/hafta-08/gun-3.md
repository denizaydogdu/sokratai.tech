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

Sınav kağıdını öğrencinin kendisi okumaz. Kağıdı, elinde rubrik olan **başka biri** okur. "Bu cevap iyi mi?" diye sorarsan herkes kendi cevabına iyi der; "gerekçe var mı, 0-20 puan" diye sorarsan cevap ölçülebilir hâle gelir.

Judge kurulumunun dört parçası: **girdi** (değerlendirilecek çıktı + görev), **rubrik**, **judge** (üreten modelden bağımsız bir çağrı, ideal olarak farklı model), **çıktı** (madde madde puan + **gerekçe**; yalnız sayı isteme).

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
