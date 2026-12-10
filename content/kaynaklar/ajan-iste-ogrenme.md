---
baslik: "Ajan İşte Nasıl Öğrenir? Not Yığını mı, Sıkıştırılmış Dünya Modeli mi?"
yazar: "AI Öğretmen çalışma metni: NeoCognition'ın 'Continual learning is world modeling' yazısından yola çıkan özgün özet"
tarih: "2026-12-11"
url: "https://neocognition.io/blog/continual-learning-is-world-modeling"
dil: "Türkçe kavram özeti (diyagramlı)"
etiketler: 8
---

### Bu metin ne anlatıyor?
Yeni işe giren bir muhasebeci ilk hafta yavaş ve sakardır, üçüncü ayda hızlı ve güvenilirdir. Ne iş değişmiştir
ne de kişinin zekâsı; değişen, **o işe dair uzmanlığıdır.** Bugünkü yapay zekâ ajanları böyle öğrenmez: her
oturuma neredeyse sıfırdan başlarlar. Bu metin, ajanın bir işi yaparken o işi nasıl öğrenebileceğine dair bir
öneriyi anlatıyor. Önerinin ana ayrımı şu: ajanın öğrendiklerini Markdown notlarına **eklemek** (genişleyen
öğrenme) ile öğrendiklerini bir harita, iş kuralları ve çalıştırılabilir programlar hâlinde **sıkıştırmak**
(sıkıştıran öğrenme). Ayrıca bir güvenilirlik ölçüsü öğreneceksin: pass@1 ile pass^k arasındaki fark. Kaynak
bir girişimin kendi blog yazısı; sayıların hepsi şirketin kendi deneylerinden geliyor ve yazı bir satış
çağrısıyla bitiyor. Şerhi buna göre okumalısın.

### Bu metinde geçen temel terimler
- **Sürekli öğrenme (continual learning):** bir sistemin, işi yaparken karşılaştığı deneyimlerden öğrenmeyi
  sürdürmesi; eğitimin bir kez yapılıp bitmemesi.
- **Dünya modeli (world model):** bir ortamın nasıl işlediğine dair, tahmin yapmaya yarayan iç model. Usta bir
  çalışanın "bu faturayı bu tedarikçiye böyle girersem şu olur" diye önceden bilmesi.
- **Örtük bilgi (tacit knowledge):** hiçbir kılavuzda yazmayan, deneyimle edinilen bilgi. "Bu kalemi kim onaylar"
  gibi.
- **İnce ayar (fine-tuning):** modelin ağırlıklarını ek veriyle yeniden eğitmek. İki türü bu metinde geçiyor:
  gözetimli ince ayar (SFT: uzman örneklerinden öğrenme) ve pekiştirmeli öğrenme (RL: deneme yanılma ve ödül).
- **pass@1 ve pass^k:** pass@1, tek denemede başarı oranının ortalaması; pass^k, aynı görevin k bağımsız
  denemesinin **hepsini** geçme oranı. Aradaki fark güvenilirliği gösterir (§4).

## Neden bu özet
Programda ajanın hafızasına dair iki yer var: [`harness-karsilastirma.md`](harness-karsilastirma.md) §8
("Hafıza dosyalarını kim yazıyor?") ve §9 (ajanın kendi yazdığı skill'ler) ile
[`llm-uygulama-guvenligi.md`](llm-uygulama-guvenligi.md) §3c (kalıcı hafıza zehirlenmesi). Hafızanın nasıl
**büyüdüğü** ve büyürken ajanı hızlandırıp hızlandırmadığı ise hiç anlatılmıyor. Dün eklenen
[`harness-bakimi-olcum.md`](harness-bakimi-olcum.md), harness'ın eklemeci eğilimle şiştiğini anlatıyordu. Bu
metin aynı sorunun hafızadaki karşılığına bakıyor: notlar da yığılır.

Bir de güvenilirlik ölçüsü boşluğu var. Programdaki eval metinleri ([`evals-llm-observability.md`](evals-llm-observability.md))
başarı oranını anlatıyor; "aynı işi her seferinde yapıyor mu?" sorusunu ölçen pass^k ise programda geçmiyor.

Kaynağın kendisi zayıf bir kanıttır (§7). Ama ortaya koyduğu ayrım (genişleyen ve sıkıştıran öğrenme) ve
kullandığı ölçü (pass^k), iddialarına inanmasan da işe yarar.

---

## Türkçe çalışma metni

### 1. Sorun: ajan neden "üçüncü ay"a hiç gelmez?
Yazar, bir işi öğrenmiş bir insanın üç özelliğini sayıyor:

- **Bağlama yerleşmiştir (situated):** genel muhasebeyi değil, **bu** şirketin yazılımını, tedarikçilerini,
  politikalarını ve insanlarını bilir.
- **Verimlidir:** rutin iş artık bilinçli düşünme gerektirmez.
- **Güvenilirdir:** istisnaları bilir; onları önler ya da hata olunca düzgünce toparlar.

Bugünkü ajanların bunu öğrenmesinin üç yolu var ve yazara göre hiçbiri canlı bir işe uymuyor:

- **İnce ayar** (SFT ve RL), modelin ağırlıklarını değiştirir. SFT uzman örneklerine, RL ise sıfırlanabilir bir
  deneme ortamına (sandbox) ve binlerce deneme yanılmaya ihtiyaç duyar. Canlı bir iş ikisini de nadiren sunar.
  Ayrıca bir şirketin sık değişen, yazılı olmayan kurallarını ağırlıklara gömmek, hem sonradan değiştirmeyi hem
  de okuyup anlamayı zorlaştırır. Hatırla: model donmuştur, ağırlıkları kullanım sırasında değişmez
  ([`model-ve-caba.md`](model-ve-caba.md)).
- **Markdown hafıza notları ve skill'ler** daha az örnekle öğrenir; yazara göre şaşırtıcı derecede iyi de
  çalışıyor. Ama dosyalar hızla yığılır. Yazarın deyişiyle bu öğrenme "doğası gereği sıkıştıran değil,
  genişleyen" bir süreçtir. Ajan öğrendikçe daha hızlı ya da daha güvenilir olmaz.

Yazarın önerisi bu ikisinin arasında: öğrenilen bilgi ağırlıklarda değil, **ağırlıkların dışında**, ajanın
okuyabildiği, hipotez kurup sınayabildiği ve iş değiştikçe güncelleyebildiği bir modelde durmalı.

### 2. Genişleyen ve sıkıştıran öğrenme
Bu metnin taşıdığı ana fikir bu ayrımdır:

- **Genişleyen öğrenme:** her yeni ders yeni bir not olarak eklenir. Notlar çoğaldıkça her görevde okunacak metin
  de çoğalır. Ajan bir şeyi daha iyi bilir ama aynı işi yapmak için daha çok okur ve daha çok düşünür. Maliyet
  zamanla **artar.**
- **Sıkıştıran öğrenme:** yeni ders, var olan bilgiyle birleştirilip daha kısa ve daha kullanışlı bir biçime
  çevrilir. Tekrar eden bir iş, her seferinde yeniden düşünülecek bir talimat olmaktan çıkar ve tek komutla
  çalışan bir programa dönüşür. Maliyet zamanla **azalır.**

Gündelik bir benzetme: bir öğrencinin ders notları. Her dersten sonra sayfaların arkasına yeni not ekleyen öğrenci
sınav öncesi yüzlerce sayfa okumak zorunda kalır. Notlarını düzenli olarak bir özet şemaya ve birkaç formüle
indiren öğrenci ise her yeni konuda daha az okur.

Yazar bu farkı bir grafikle gösteriyor: öğrenme aşamasında, hafıza notlarıyla öğrenen ajanın görev başına
öğrenme maliyeti zamanla **artıyor**, sıkıştıran yöntemle öğrenen ajanınki **azalıyor.** Yazının animasyonu
aynı şeyi tek tek görevlerde gösteriyor (ajan bir muhasebe yazılımında tedarikçi faturası işliyor):

- **Görev 1:** henüz hiçbir şey öğrenilmemiş. Ajan 74 adımı kendisi atıyor, 5 kez bir skill çalıştırıyor. Görev
  incelemeden geçemiyor, çünkü fatura şirket sahibinin onayını gerektiriyordu. Ajan bunu bilgisine ekliyor.
- **Görev 2:** 3 kendi adımı, 14 skill çalıştırması. Yine geçemiyor (gerekli bir tedarikçi belgesi eksikti); bu
  da bilgiye ekleniyor.
- **Görev 5:** 17 skill çalıştırması, hiç kendi adımı yok. İki incelemeden öğrendiklerini kullanıyor; görev geçiyor.

Bu üç görev, programdaki "düzeltmeyi kurala çevirmek" fikrinin canlı bir hâlidir
([`harness-mekanigi.md`](harness-mekanigi.md) §5.3, cırcır: bir düzeltme bir kez yapılınca kalıcı olur ve geri
kaymaz). Fark, kuralı insanın değil ajanın kendisinin yazmasıdır.

```svg
<svg viewBox="0 0 660 330" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Genişleyen ve sıkıştıran öğrenme. Solda hafıza notları: her görevden sonra yeni bir not eklenir, okunacak metin büyür, görev başına öğrenme maliyeti zamanla artar. Sağda sembolik dünya modeli: öğrenilen bilgi harita, iş bilgisi ve programlaşmış skill'lere sıkıştırılır. Yazının örneğinde görev 1'de ajan 74 adımı kendisi atar ve 5 skill çalıştırır; görev 2'de 3 kendi adımı ve 14 skill; görev 5'te hiç kendi adımı olmadan 17 skill çalıştırması. Maliyet zamanla azalır">
  <text x="330" y="24" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">Genişleyen mi, sıkıştıran mı?</text>

  <rect x="16" y="42" width="304" height="246" rx="12" fill="#FBF0DE" stroke="#B3402F" stroke-width="1.5"/>
  <text x="168" y="64" text-anchor="middle" font-size="12.5" font-weight="700" fill="#B3402F" font-family="system-ui">Hafıza notları: genişler</text>
  <rect x="36" y="196" width="40" height="22" rx="3" fill="#FFFFFF" stroke="#B3402F" stroke-width="1.1"/>
  <rect x="96" y="174" width="40" height="44" rx="3" fill="#FFFFFF" stroke="#B3402F" stroke-width="1.1"/>
  <rect x="156" y="140" width="40" height="78" rx="3" fill="#FFFFFF" stroke="#B3402F" stroke-width="1.1"/>
  <rect x="216" y="96" width="40" height="122" rx="3" fill="#FFFFFF" stroke="#B3402F" stroke-width="1.1"/>
  <line x1="102" y1="186" x2="130" y2="186" stroke="#B3402F" stroke-width="0.8"/>
  <line x1="162" y1="152" x2="190" y2="152" stroke="#B3402F" stroke-width="0.8"/>
  <line x1="162" y1="172" x2="190" y2="172" stroke="#B3402F" stroke-width="0.8"/>
  <line x1="222" y1="108" x2="250" y2="108" stroke="#B3402F" stroke-width="0.8"/>
  <line x1="222" y1="128" x2="250" y2="128" stroke="#B3402F" stroke-width="0.8"/>
  <line x1="222" y1="148" x2="250" y2="148" stroke="#B3402F" stroke-width="0.8"/>
  <line x1="222" y1="168" x2="250" y2="168" stroke="#B3402F" stroke-width="0.8"/>
  <text x="56" y="234" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">görev 1</text>
  <text x="116" y="234" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">10</text>
  <text x="176" y="234" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">50</text>
  <text x="236" y="234" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">100</text>
  <text x="168" y="258" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">her görevde okunacak metin büyür</text>
  <text x="168" y="276" text-anchor="middle" font-size="11" font-weight="700" fill="#B3402F" font-family="system-ui">öğrenme maliyeti zamanla artar</text>

  <rect x="340" y="42" width="304" height="246" rx="12" fill="#E9F4EE" stroke="#25804C" stroke-width="1.8"/>
  <text x="492" y="64" text-anchor="middle" font-size="12.5" font-weight="700" fill="#25804C" font-family="system-ui">Dünya modeli: sıkıştırır</text>
  <text x="360" y="92" font-size="10.5" font-weight="700" fill="#1C3247" font-family="system-ui">yazının örneği (fatura işleme):</text>
  <text x="360" y="116" font-size="10.5" fill="#1C3247" font-family="system-ui">görev 1: 74 kendi adımı + 5 skill · KALDI</text>
  <rect x="360" y="122" width="200" height="7" fill="#B3402F"/>
  <rect x="560" y="122" width="14" height="7" fill="#25804C"/>
  <text x="360" y="150" font-size="10.5" fill="#1C3247" font-family="system-ui">görev 2: 3 kendi adımı + 14 skill · KALDI</text>
  <rect x="360" y="156" width="8" height="7" fill="#B3402F"/>
  <rect x="368" y="156" width="38" height="7" fill="#25804C"/>
  <text x="360" y="184" font-size="10.5" fill="#1C3247" font-family="system-ui">görev 5: 0 kendi adımı + 17 skill · GEÇTİ</text>
  <rect x="360" y="190" width="46" height="7" fill="#25804C"/>
  <text x="360" y="220" font-size="9.5" fill="#B3402F" font-family="system-ui">■ ajanın kendi adımı</text>
  <text x="480" y="220" font-size="9.5" fill="#25804C" font-family="system-ui">■ skill çalıştırması</text>
  <text x="492" y="258" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">her inceleme hatası bilgiye eklenir</text>
  <text x="492" y="276" text-anchor="middle" font-size="11" font-weight="700" fill="#25804C" font-family="system-ui">öğrenme maliyeti zamanla azalır</text>

  <rect x="16" y="296" width="628" height="28" rx="8" fill="#F2F6F9" stroke="#5D7789" stroke-width="1.2"/>
  <text x="330" y="315" text-anchor="middle" font-size="10.5" font-weight="700" fill="#1C3247" font-family="system-ui">Sol sütunlar kavramsal; sağdaki sayılar yazının kendi animasyonundan (şirketin kendi testi).</text>
</svg>
```

### 3. Sembolik dünya modeli: üç parça
Yazar önerdiği yapıya **sembolik dünya modeli** (symbolic world model, SWM) diyor: bir işi tanımlayan derin
bilgi, yapı ve iş akışları; dosya ve kod olarak yazılmış, ajanın işi yaparken kendisinin kurduğu bir "işin dijital
ikizi". "Sembolik" sözcüğü, bilginin modelin ağırlıklarında değil, okunabilir dosya ve kodda durduğunu anlatır.
Yazarın gerekçesi: fiziksel dünyanın modelleri videodan öğrenir, ama dijital dünyanın temeli semboliktir (menüler,
alanlar, kurallar), o yüzden modeli de sembolik olmalıdır.

Bugünkü hâliyle üç parçası var:

1. **Yazılım ortamının haritası.** Her düğmenin ne işe yaradığı, bir eyleme nasıl tepki verdiği, ekranın nasıl
   yerleştiği. Yazar bunu insanların ve hayvanların yeni bir mekânda kurduğu **bilişsel haritaya** benzetiyor.
   Harita, ajanın öteki eylemlerini bağladığı bir referans çerçevesi olur.
2. **İş bilgisi.** Şirketin politikaları ve alışkanlıkları, tedarikçileri ve insanları, işin nasıl
   değerlendirildiği. Bunun çoğu örtük bilgidir: hiçbir kılavuz yazmaz; ajan onu geçmiş kayıtlardan, geri
   bildirimden ve çalışanlardan öğrenmek zorundadır.
3. **Programlaşmış skill'ler.** Yazarın en ilginç iddiası burada. İnsanlar bir beceriyi pratikle kazanır ve
   beceri, bilinçli düşünme gerektiren **bilişsel** aşamadan, kendiliğinden yapılan **prosedürel** aşamaya geçer.
   Yazara göre bugünkü Markdown skill'ler bilişsel aşamadadır: model her seferinde onları okuyup yorumlamak
   zorundadır. Önerilen skill'ler ise çalıştırılabilir programlardır. Bir iş biriminin süreci, istisna
   yönetimi, ön ve son koşulları ve haritaya dayalı işlemler tek bir programda durur. Yazar bunu Kahneman'ın
   "Sistem 2'den Sistem 1'e" geçişine (yavaş ve bilinçli düşünmeden hızlı ve otomatik davranışa) benzetiyor.

Üçüncü parça programda iki yerle bağlanır. [`harness-karsilastirma.md`](harness-karsilastirma.md)'deki Code Mode
notu, modelin araç zincirini tek tek çağırmak yerine kısa bir program yazmasını anlatıyordu.
[`harness-anti-desenleri.md`](harness-anti-desenleri.md) ise "sabit adım sırasını modele dayatma" diyordu.
Burada çelişki yok: dayatılan sıra **insanın önceden yazdığı** bir sıradır; programlaşmış skill ise **ajanın
kendi deneyiminden** çıkardığı ve kendi güncellediği bir sıradır.

Yazının bir iddiası daha var: ajan bu modelle iş yaptıkça modeli sınar ve büyütür, büyüyen model de ajanın işini
kolaylaştırır. Yazar buna "işte özyinelemeli kendini geliştirme" (recursive self-improvement) diyor. İddianın
kanıtı yalnız bu şirketin deneyleri (§7).

```svg
<svg viewBox="0 0 660 300" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Sembolik dünya modelinin üç parçası: yazılım ortamının haritası, iş bilgisi ve programlaşmış skill'ler. Altta bilişselden prosedürele geçiş: Markdown skill her seferinde okunup yorumlanır, yani bilişsel aşamadadır; programlaşmış skill ön ve son koşullarıyla tek komutla çalışır, yani prosedürel aşamadadır. Ajan her eylemde modeli kullanır ve günceller">
  <defs>
    <marker id="ao2-ok" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#186399"/></marker>
  </defs>
  <text x="330" y="24" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">Sembolik dünya modeli: ağırlıkların dışında, okunabilir</text>

  <rect x="16" y="42" width="200" height="104" rx="12" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
  <text x="116" y="66" text-anchor="middle" font-size="12" font-weight="700" fill="#186399" font-family="system-ui">1. Harita</text>
  <text x="116" y="90" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">her düğme ne yapar,</text>
  <text x="116" y="106" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">eyleme nasıl tepki verir</text>
  <text x="116" y="130" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">bilişsel harita benzetmesi</text>

  <rect x="230" y="42" width="200" height="104" rx="12" fill="#FDF3E7" stroke="#D9822B" stroke-width="1.5"/>
  <text x="330" y="66" text-anchor="middle" font-size="12" font-weight="700" fill="#D9822B" font-family="system-ui">2. İş bilgisi</text>
  <text x="330" y="90" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">politikalar, tedarikçiler,</text>
  <text x="330" y="106" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">kim onaylar, iş nasıl yargılanır</text>
  <text x="330" y="130" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">çoğu örtük bilgi</text>

  <rect x="444" y="42" width="200" height="104" rx="12" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
  <text x="544" y="66" text-anchor="middle" font-size="12" font-weight="700" fill="#25804C" font-family="system-ui">3. Programlaşmış skill</text>
  <text x="544" y="90" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">süreç + istisna yönetimi +</text>
  <text x="544" y="106" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">ön ve son koşul, tek program</text>
  <text x="544" y="130" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">ajan kendi deneyiminden yazar</text>

  <rect x="16" y="166" width="290" height="70" rx="10" fill="#FBF0DE" stroke="#B3402F" stroke-width="1.4"/>
  <text x="161" y="188" text-anchor="middle" font-size="11.5" font-weight="700" fill="#B3402F" font-family="system-ui">Markdown skill: bilişsel aşama</text>
  <text x="161" y="208" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">her seferinde okunur ve yorumlanır</text>
  <text x="161" y="225" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">yavaş, bilinçli düşünme (Sistem 2)</text>

  <line x1="306" y1="201" x2="350" y2="201" stroke="#186399" stroke-width="1.8" marker-end="url(#ao2-ok)"/>
  <text x="328" y="192" text-anchor="middle" font-size="9" fill="#186399" font-family="system-ui">pratik</text>

  <rect x="354" y="166" width="290" height="70" rx="10" fill="#E9F4EE" stroke="#25804C" stroke-width="1.6"/>
  <text x="499" y="188" text-anchor="middle" font-size="11.5" font-weight="700" fill="#25804C" font-family="system-ui">Program skill: prosedürel aşama</text>
  <text x="499" y="208" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">tek komutla çalışır, sonucu sınanır</text>
  <text x="499" y="225" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">hızlı, otomatik davranış (Sistem 1)</text>

  <rect x="16" y="254" width="628" height="34" rx="8" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.2"/>
  <text x="330" y="276" text-anchor="middle" font-size="10.5" font-weight="700" fill="#4F46E5" font-family="system-ui">Bilgi dosyada ve kodda: insan okuyup düzeltebilir; ağırlığa gömülen kural böyle denetlenemez.</text>
</svg>
```

### 4. Güvenilirlik: pass@1 ile pass^k arasındaki fark
Bu yazıdan bağımsız olarak her ajan geliştiricisinin bilmesi gereken bir ölçü var. Bir ajanı değerlendirirken
genellikle **başarı oranına** bakarsın: görevlerin yüzde kaçını geçti? Ama aynı görevi dört kez verdiğinde dördünde
de geçiyor mu? İş hayatında asıl önemli olan budur: bir muhasebecinin faturaların %80'ini doğru girmesi, hangi
%80 olacağının her gün değişmesi demekse işe yaramaz.

- **pass@1:** her denemenin başarı oranı, bütün denemelerin ortalaması.
- **pass^k:** aynı görevin k bağımsız denemesinin **hepsinin** geçtiği görevlerin oranı.

Küçük bir örnekle (bu örnek bizim; yazıdan değil): 4 görev, her biri 4 kez deneniyor.

| Görev | Deneme 1 | 2 | 3 | 4 | Dördü de geçti mi? |
|---|---|---|---|---|---|
| A | ✓ | ✓ | ✓ | ✓ | evet |
| B | ✓ | ✗ | ✓ | ✓ | hayır |
| C | ✓ | ✓ | ✗ | ✓ | hayır |
| D | ✗ | ✗ | ✗ | ✗ | hayır |

16 denemenin 11'i geçti: **pass@1 = %69.** Ama dört denemenin hepsini geçen tek görev A: **pass^4 = %25.** İki
sayı arasındaki büyük fark, ajanın B ve C'yi **bazen** yapabildiğini ama **güvenilir biçimde** yapamadığını
söyler. Bu fark ne kadar küçükse ajan o kadar güvenilirdir.

Yazar, öğrendiği modelin bu farkı yarıya indirdiğini söylüyor (Opus 5.5 ve DeepSeek V4.1 Flash için, her görev
4 kez denenmiş). Gerekçesi sezgisel: ajan her şeyi o anda çözmek zorunda kalmazsa daha az hata yapar. Bir de
**düşünme ihtiyacının** azaldığını gösteriyor: modelin düşünme çabası (effort) düşürüldüğünde, öğrenilmiş modelle
çalışan ajanın başarısı yavaşça düşüyor, hafıza notlarıyla çalışanınki ise sertçe düşüyor. Yazarın yorumu: bilinçli
düşünme gerektiren işin bir kısmı harita ve skill'lere taşınmış.

```svg
<svg viewBox="0 0 660 290" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="pass@1 ile pass^4 örneği: dört görev, her biri dört kez denenir. A görevi dördünü de geçer, B ve C birer kez kalır, D hiç geçemez. 16 denemenin 11'i geçtiği için pass@1 yüzde 69, ama dördünü de geçen tek görev A olduğu için pass^4 yüzde 25. Aradaki fark güvenilirlik açığıdır; ne kadar küçükse ajan o kadar güvenilirdir">
  <text x="330" y="24" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">Bazen yapabilmek ile her seferinde yapmak</text>

  <text x="60" y="66" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">görev</text>
  <text x="110" y="66" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">1</text>
  <text x="150" y="66" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">2</text>
  <text x="190" y="66" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">3</text>
  <text x="230" y="66" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">4</text>
  <text x="290" y="66" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">hepsi?</text>

  <text x="60" y="94" text-anchor="middle" font-size="12" font-weight="700" fill="#1C3247" font-family="system-ui">A</text>
  <rect x="96" y="78" width="28" height="24" rx="4" fill="#25804C"/>
  <rect x="136" y="78" width="28" height="24" rx="4" fill="#25804C"/>
  <rect x="176" y="78" width="28" height="24" rx="4" fill="#25804C"/>
  <rect x="216" y="78" width="28" height="24" rx="4" fill="#25804C"/>
  <text x="290" y="95" text-anchor="middle" font-size="11" font-weight="700" fill="#25804C" font-family="system-ui">evet</text>

  <text x="60" y="128" text-anchor="middle" font-size="12" font-weight="700" fill="#1C3247" font-family="system-ui">B</text>
  <rect x="96" y="112" width="28" height="24" rx="4" fill="#25804C"/>
  <rect x="136" y="112" width="28" height="24" rx="4" fill="#F6D7CF" stroke="#B3402F" stroke-width="1.2"/>
  <rect x="176" y="112" width="28" height="24" rx="4" fill="#25804C"/>
  <rect x="216" y="112" width="28" height="24" rx="4" fill="#25804C"/>
  <text x="290" y="129" text-anchor="middle" font-size="11" fill="#B3402F" font-family="system-ui">hayır</text>

  <text x="60" y="162" text-anchor="middle" font-size="12" font-weight="700" fill="#1C3247" font-family="system-ui">C</text>
  <rect x="96" y="146" width="28" height="24" rx="4" fill="#25804C"/>
  <rect x="136" y="146" width="28" height="24" rx="4" fill="#25804C"/>
  <rect x="176" y="146" width="28" height="24" rx="4" fill="#F6D7CF" stroke="#B3402F" stroke-width="1.2"/>
  <rect x="216" y="146" width="28" height="24" rx="4" fill="#25804C"/>
  <text x="290" y="163" text-anchor="middle" font-size="11" fill="#B3402F" font-family="system-ui">hayır</text>

  <text x="60" y="196" text-anchor="middle" font-size="12" font-weight="700" fill="#1C3247" font-family="system-ui">D</text>
  <rect x="96" y="180" width="28" height="24" rx="4" fill="#F6D7CF" stroke="#B3402F" stroke-width="1.2"/>
  <rect x="136" y="180" width="28" height="24" rx="4" fill="#F6D7CF" stroke="#B3402F" stroke-width="1.2"/>
  <rect x="176" y="180" width="28" height="24" rx="4" fill="#F6D7CF" stroke="#B3402F" stroke-width="1.2"/>
  <rect x="216" y="180" width="28" height="24" rx="4" fill="#F6D7CF" stroke="#B3402F" stroke-width="1.2"/>
  <text x="290" y="197" text-anchor="middle" font-size="11" fill="#B3402F" font-family="system-ui">hayır</text>

  <rect x="350" y="70" width="290" height="60" rx="10" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
  <text x="495" y="94" text-anchor="middle" font-size="12.5" font-weight="700" fill="#186399" font-family="system-ui">pass@1 = 11/16 = %69</text>
  <text x="495" y="116" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">bütün denemelerin ortalaması</text>

  <rect x="350" y="144" width="290" height="60" rx="10" fill="#FBF0DE" stroke="#B3402F" stroke-width="1.5"/>
  <text x="495" y="168" text-anchor="middle" font-size="12.5" font-weight="700" fill="#B3402F" font-family="system-ui">pass^4 = 1/4 = %25</text>
  <text x="495" y="190" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">dört denemenin hepsini geçen görevler</text>

  <rect x="16" y="226" width="628" height="52" rx="8" fill="#F2F6F9" stroke="#5D7789" stroke-width="1.2"/>
  <text x="330" y="248" text-anchor="middle" font-size="11" font-weight="700" fill="#1C3247" font-family="system-ui">Aradaki fark güvenilirlik açığıdır: B ve C'yi bazen yapıyor, her seferinde değil.</text>
  <text x="330" y="268" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">Bu örnek programa ait, yazıdan alınmadı.</text>
</svg>
```

### 5. Yazının iddiaları: sayılar ve test düzeneği
Şirket kendi kurduğu bir test kullanıyor: **ApprenticeBench** (çırak testi). Ortam gerçekçi bir muhasebe işi
(şirketin muhasebe yazılımı Odoo). Test iki aşamalı:

- **Çıraklık aşaması:** Mayıs-Ekim 2026 arası işler, 100 görev. Ajan her görevden sonra geri bildirim alıyor
  (sonra aylık) ve modelini kuruyor.
- **Uzmanlık aşaması:** Kasım 2026-Mart 2027 arası işler, 100 görev. Geri bildirim yok; yeni iş akışları ve
  çıraklıkta görülmemiş durumlar var. Bu aşamada **tek bir öğrenilmiş model bütün dil modellerine verilip**
  hepsi aynı modelle sınanıyor.

Yazının öne çıkardığı sonuçlar (uzmanlık aşaması, görev başına):

| Kurulum | Başarı | Görev başına maliyet |
|---|---|---|
| Opus 5.5 + hafıza notları | %88 | 12,29 $ |
| Opus 5.5 + öğrenilmiş model | %91 | 2,81 $ |
| DeepSeek V4.1 Flash + öğrenilmiş model | %86 | 0,14 $ (yaklaşık 90'da 1) |
| Qwen 3.8 27B + hafıza notları | %0 (sürekli dener, token harcar) | yok |
| Qwen 3.8 27B + öğrenilmiş model | %80 | hafıza notlu kurulumun yaklaşık 6'da 1'i |

İnce ayarla karşılaştırma: Qwen 3.8 27B için 312 dolarlık bir işte öğrenme koşusu modeli %80'e çıkarırken,
6.820 dolarlık RL dahil ince ayar yöntemleri modeli %11 ya da altında bırakmış. Yazar bunu "az veriyle öğrenme"
rejiminde ince ayarın zaten zayıf olmasıyla açıklıyor: 100 görevden, seyrek ödülle, gradyanla öğrenmek zordur;
öğrenilmiş model ise her eylemden öğrenir.

Bir de **tahmin sınavı** var: işle ilgili 150 soru (gerçekler, bir sonraki durum, işin nasıl yargılanacağı,
kuralın nedeni, yazılımın davranışı). Opus 5.5 öğrenilmiş modelle 116 soruyu, modelsiz 26 soruyu doğru
cevaplamış; DeepSeek V4.1 Flash 111'e karşı 20. Örnek bir soru: bir siparişin onaylanmış satırı bu şirketin
yazılımında silinebilir mi? Modelsiz cevap genel bilgiye dayanıp "hayır" diyor; modelli cevap "faturalanmadıysa
evet" diyor ve bunun 72. görevde yapıldığını kaynak gösteriyor.

Son olarak yazar yöntemi üç genel teste de uygulamış (OSWorld 2.1, AutomationBench, ServeLearnBench) ve hepsinde
iyileşme, OSWorld 2.1'de ise en iyi sonucu bildiriyor.

### 6. Hafızayı not olarak tutan bir örnek: AvenoxBeyin
Not tabanlı hafızanın kendisi kötü değildir; sorun, kontrolsüz büyümesidir. Türkçe, açık kaynak bir proje olan
**AvenoxBeyin** (MIT lisanslı; Obsidian ve kodlama ajanlarıyla kullanılan yerel bir hafıza sistemi) bu büyümeyi
tasarımla sınırlamaya çalışan bir örnek. README'sine göre:

- Notlar Markdown dosyalarında durur ve bulunan bilgi **kaynağıyla** gelir.
- Sohbet geçmişinin tamamı kendiliğinden bilgiye dönüştürülmez; kalıcı olmasını istediğin şeyi **sen** nota
  yazdırırsın. Yani hafızaya ne gireceğine insan karar verir.
- Hafızadaki bilginin hâlâ doğru olup olmadığını denetleyen ayrı bir skill (`beyin-kontrol`) vardır; yalnız sen
  istediğinde çalışır ve onayın olmadan yazmaz.

Bu üç seçim, genişleyen öğrenmenin iki zararına karşı birer önlemdir: rastgele büyümeye karşı insan seçimi,
eskiyen bilgiye karşı denetim. NeoCognition'ın yaklaşımı ise sıkıştırmayı ajana bırakır. İkisi aynı soruya iki
farklı cevaptır: **hafızaya ne girer, ne zaman çıkar?** (Not: projenin kodunu bu metin için incelemedik; yalnız
README'deki tasarım kararlarını aktardık.)

### 7. ⚠️ ZORUNLU ŞERH: kendi testi, kendi sınavı, satış çağrısı
- **Test de sınav da şirketin.** ApprenticeBench'i şirket kendisi kurmuş; uzmanlık aşamasını sonuçları
  değerlendirmek için kendisi eklemiş. 150 soruluk sınavı da testin tasarımcıları yazmış. Bağımsız bir tekrar yok.
- **İnsan karşılaştırması tahmin.** "Bütün modeller en iyi insan test edicisini geçti" iddiasının dipnotu: insan
  sonucu çıraklık aşamasından **tahmin edilmiş**; uzmanlık aşamasını hiçbir insan çalıştırmamış.
- **İnce ayar karşılaştırması seçilmiş bir rejimde.** Karşılaştırma 100 görevlik, az veri rejiminde yapılmış;
  ince ayarın zaten zayıf olduğu bilinen bir alan. Yazar SFT'ye uzman örnekleri, RL'ye "kusursuz" bir deneme
  ortamı verdiğini söylüyor. Bu ortamları kurmanın ön maliyetleri de hesaba katılmamış (bu, ince ayarı ucuz
  gösterir; yine de daha çok veriyle sonucun ne olacağı belirsiz).
- **Genel testlerde ayrıntı az.** OSWorld 2.1 sonucu testin "çevrimdışı alt kümesi" üzerinde; AutomationBench'te
  600 görevin 200'ü kullanılmış. Hangi sürüm, kaç tekrar, varyans: yazıda yok.
- **Yazı bir satış çağrısıyla bitiyor.** Son bölüm şirketin "tasarım ortağı" programına davet: "ajanlarımız işi
  sizin yazılımınızda öğrensin". Yazı hem araştırma hem pazarlama.
- **Güvenlik hiç geçmiyor.** Kendi kurallarını geri bildirimden yazan bir ajan, yanlış ya da kötü niyetli geri
  bildirimden **yanlış kural** da öğrenir. Bu, kalıcı hafıza zehirlenmesidir
  ([`llm-uygulama-guvenligi.md`](llm-uygulama-guvenligi.md) §3c). Yazının lehine bir nokta: model dosya ve
  koddadır, ekip onu "denetleyip düzeltebilir". Ağırlığa gömülmüş bir kural için bu mümkün olmazdı.

Bu metinden alınacak şey sayılar değil, iki soru: **"Bu ajanın hafızası büyüdükçe iş ucuzluyor mu, pahalılaşıyor
mu?"** ve **"Başarı oranı yüksek ama aynı görevi her seferinde geçiyor mu?"** İkisi de kendi sisteminde
ölçülebilir.

### 8. Bu projedeki bağ: öğrenci hafızası iki stratejiyi birden kullanıyor
AI Öğretmen'in öğrenci hafızası (Faz 2; `HafizaService` ve `prompts/hafiza-guncelle.st`) bu metnin ayrımını kendi
içinde taşıyor. Her etkileşimden sonra hızlı bir model iki dosyayı yeniden yazar:

- **`OGRENCI.md` sıkıştırılır.** Prompt, genel profili "kısa tut (en fazla ~40 satır), eskiyen gözlemleri çıkar"
  diye ister. Bu sıkıştıran öğrenmedir: yeni bilgi eskiyle birleştirilir, eskiyen atılır.
- **Haftanın `notlar.md` dosyası genişler.** Prompt "var olan doğru notları KORU, üzerine ekle" der. Bu genişleyen
  öğrenmedir.
- **Sınırı mekanik bir kırpma tutar.** `HafizaService` profili 4.000, hafta notlarını 6.000 karakterle sınırlar:
  profilde baş tarafı (özet üstte), notlarda **son** kayıtları tutar ve gerisini keser. Kodun yorumu nedenini
  söylüyor: sınırsız büyüyen içerik, güncelleme çıktısına sığmaz olur ve güncellemeler sessizce atlanmaya başlar.

Bu tasarım bilinçli ve işini görüyor, ama metnin ışığında bir soru doğuruyor: mekanik kırpma **sıkıştırma
değildir.** Notlar 6.000 karakteri aşınca en eski notlar, önemli olup olmadıklarına bakılmadan düşer. Haftanın
başında öğrencinin yaptığı kritik bir yanlış anlama, haftanın sonunda kırpılıp gidebilir. Bunun yerine hafta
notlarının da belirli aralıklarla özetlenmesi düşünülebilir. Bu bir öneri, karar değil; ölçmeden değiştirilmez.

---

## Öz-sınav (kendini test et)
1. Yazar, bir işi öğrenmiş insanın hangi üç özelliğini sayıyor? Bugünkü ajanlar neden bu noktaya gelemiyor?
2. İnce ayar canlı bir işte öğrenmek için neden pratik değil? İki gerekçe ver.
3. "Genişleyen" ve "sıkıştıran" öğrenmeyi kendi cümlelerinle tanımla. Hangisinde görev başına maliyet zamanla
   artar ve neden?
4. Sembolik dünya modelinin üç parçası nedir? "Sembolik" sözcüğü neyi anlatır?
5. Markdown skill ile programlaşmış skill arasındaki fark, bilişsel ve prosedürel aşama ayrımıyla nasıl açıklanır?
6. Programlaşmış skill, "modele sabit adım sırası dayatma" uyarısıyla çelişir mi?
7. 4 görev × 4 deneme örneğinde pass@1 neden %69, pass^4 neden %25? İkisi arasındaki fark neyi gösterir?
8. Düşünme çabası düşürüldüğünde iki kurulumun başarısı nasıl değişiyor ve yazar bunu nasıl yorumluyor?
9. "Bütün modeller en iyi insanı geçti" iddiasının dipnotu ne diyor? Bu dipnot iddiayı nasıl etkiler?
10. İnce ayarla karşılaştırma neden "seçilmiş bir rejimde" yapılmış sayılabilir?
11. Kendi kurallarını geri bildirimden yazan bir ajan hangi güvenlik riskini taşır? Kuralların dosyada durması bu
    riske karşı ne kazandırır?
12. AI Öğretmen'in öğrenci hafızasında hangi dosya sıkıştırılıyor, hangisi genişliyor? Mekanik kırpma neden
    sıkıştırma sayılmaz?

### Cevap anahtarı (önce kendin cevapla, sonra bak)
1. Bağlama yerleşmiştir (bu şirketi bilir), verimlidir (rutin iş düşünme gerektirmez), güvenilirdir (istisnaları
   bilir). Ajanlar her oturuma neredeyse sıfırdan başlar ve öğrendiklerini işe yarar biçimde biriktiremez.
2. SFT uzman örneklerine, RL sıfırlanabilir bir deneme ortamına ve binlerce denemeye ihtiyaç duyar; canlı iş
   bunları nadiren sunar. Ayrıca sık değişen yazılı olmayan kuralları ağırlığa gömmek, değiştirmeyi ve okumayı
   zorlaştırır.
3. Genişleyen: her ders yeni bir not olur, okunacak metin büyür. Sıkıştıran: ders var olan bilgiyle birleştirilip
   daha kısa ve kullanışlı bir biçime çevrilir. Genişleyende maliyet artar, çünkü her görevde daha çok okunur ve
   düşünülür.
4. Yazılımın haritası, iş bilgisi ve programlaşmış skill'ler. "Sembolik": bilgi ağırlıklarda değil, okunabilir
   dosya ve kodda durur.
5. Markdown skill her seferinde okunup yorumlanır (bilişsel aşama, yavaş düşünme). Programlaşmış skill tek
   komutla çalışır ve sonucu sınanır (prosedürel aşama, otomatik davranış).
6. Çelişmez. Uyarı, insanın önceden yazıp modele dayattığı sıra içindi. Programlaşmış skill ajanın kendi
   deneyiminden çıkardığı ve kendisinin güncellediği bir sıradır.
7. 16 denemenin 11'i geçtiği için pass@1 %69; dört denemenin hepsini geçen tek görev A olduğu için pass^4 %25.
   Fark, ajanın bazı görevleri bazen yapıp her seferinde yapamadığını, yani güvenilirlik açığını gösterir.
8. Öğrenilmiş modelle başarı yavaşça, hafıza notlarıyla sertçe düşüyor. Yazara göre bilinçli düşünme gerektiren
   işin bir kısmı harita ve skill'lere taşınmış.
9. İnsan sonucu çıraklık aşamasından tahmin edilmiş; uzmanlık aşamasını hiçbir insan çalıştırmamış. Yani
   karşılaştırma aynı görevler üzerinde yapılmamış; iddia zayıflar.
10. Çünkü 100 görevlik, ince ayarın zaten zayıf olduğu bilinen az veri rejiminde yapılmış. Daha çok veriyle
    sonucun ne olacağı bilinmiyor.
11. Yanlış ya da kötü niyetli geri bildirimden yanlış kural öğrenir: kalıcı hafıza zehirlenmesi. Kural dosyada
    durduğu için insan onu okuyup denetleyebilir ve düzeltebilir; ağırlığa gömülmüş kuralda bu mümkün değildir.
12. `OGRENCI.md` sıkıştırılıyor (en fazla ~40 satır, eskiyen çıkar); hafta `notlar.md` genişliyor (üzerine ekle).
    Mekanik kırpma eskiyi önemine bakmadan atar; sıkıştırma ise bilgiyi birleştirip korur.

## Kaynak ve lisans
- **NeoCognition, "Continual learning is world modeling: Symbolic world models enable recursive
  self-improvement on the job"**, NeoCognition blogu, Aralık 2026:
  https://neocognition.io/blog/continual-learning-is-world-modeling
  © 2026 NeoCognition; yazı açık bir lisansla yayımlanmamıştır. Sayfa içeriğini tarayıcıda JavaScript ile
  yükler; bu metin için 11 Aralık 2026'da tam metin okundu.
  **Bu metin yazının çevirisi değildir; kavramları kendi örneklerimizle anlatan özgün bir çalışma metnidir.**
  Bölüm düzeni, ders notu benzetmesi, pass@1 ve pass^4 örneği, bu projeyle bağ, öz-sınav ve üç diyagram bu
  programa aittir; yazıdan yalnız olgular (yöntem, sayılar, test düzeneği) alınmış ve kaynağı belirtilmiştir.
  *Şerh: şirketin kendi testi ve sınavı, insan karşılaştırması tahmin, yazı satış çağrısıyla bitiyor (§7).*
- **AvenoxBeyin** (avenoxai/avenoxbeyin), MIT lisansı: https://github.com/avenoxai/avenoxbeyin
  Yalnız README'deki tasarım kararları aktarıldı (11 Aralık 2026); kod incelenmedi.
- Yazının atıf yaptığı çalışmalar (bilişsel harita, beceri edinimi, Kahneman, pass^k ölçüsünün kaynağı ve üç genel
  test) bu metin için ayrıca okunmadı; yazıda aktarıldığı biçimiyle anıldı.

### Bu programdaki ilgili kaynaklar
- [`harness-karsilastirma.md`](harness-karsilastirma.md) §8 ve §9: hafıza dosyalarını kimin yazdığı, ajanın kendi
  yazdığı skill'ler; Code Mode notu.
- [`harness-bakimi-olcum.md`](harness-bakimi-olcum.md): eklemeci eğilim; notların yığılması aynı sorunun
  hafızadaki hâlidir.
- [`harness-anti-desenleri.md`](harness-anti-desenleri.md): dayatılan adım sırası ile ajanın kendi çıkardığı sıra.
- [`harness-mekanigi.md`](harness-mekanigi.md) §5.3: düzeltmeyi kurala çevirmek (cırcır).
- [`llm-uygulama-guvenligi.md`](llm-uygulama-guvenligi.md) §3c: kalıcı hafıza zehirlenmesi.
- [`evals-llm-observability.md`](evals-llm-observability.md): eval türleri; pass^k bu metinde eklendi.
- [`model-ve-caba.md`](model-ve-caba.md): modelin donmuş olması ve effort.
