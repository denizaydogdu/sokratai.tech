---
baslik: "Testler Neden Yetmez? AI Çağında Biçimsel Doğrulama"
yazar: "AI Öğretmen ek okuma metni: test ve doğrulama konusu"
tarih: "2026-12-23"
dil: "Türkçe kavram özeti (diyagramlı)"
etiketler: 3,4
kutuphane: temeller
---

### Bu metin ne anlatıyor?
Bir test, senin aklına gelen durumu dener. Aklına gelmeyen durum denenmeden canlıya çıkar. Bu metin o boşluğa
bakan bir yöntem ailesini tanıtıyor: **biçimsel doğrulama** (formal verification). Kuralı matematiksel
kesinlikte yazarsın, bir araç da kuralın bozulduğu bir durum arar.

İki örneği baştan sona izleyeceksin. İlkinde bir atölyenin son koltuğu iki kişiye birden satılıyor ve TLA+ adlı
araç hatanın adım adım nasıl oluştuğunu gösteriyor. İkincisinde tek tek mantıklı duran iade kuralları
birbiriyle çelişiyor ve Z3 adlı araç çelişkiyi kod yazılmadan buluyor. Üçüncü araç olan Lean'i yalnız
tanıyacaksın.

Hedef okur Java bilen ama bu araçları hiç görmemiş geliştiricidir. Matematik bilgisi gerekmez. Metindeki araç
çıktıları gerçek koşulardan alındı; aynı dosyalarla kendin de üretebilirsin.

### Bu metinde geçen temel terimler
- **Değişmez (invariant):** sistem hangi durumda olursa olsun doğru kalması gereken kural. Örnek: "onaylı kişi
  sayısı kontenjanı aşmaz".
- **Durum (state):** sistemin belli bir andaki fotoğrafı; bütün değişkenlerin o anki değerleri.
- **Model:** sistemin yalnız seni ilgilendiren kısmını anlatan küçük ve kesin tarif. Çalışan kod değildir.
- **Karşı örnek (counterexample):** kuralın bozulduğu somut durum ya da adım dizisi.

## Neden bu özet
[`test-kalitesi-ai-cagi.md`](test-kalitesi-ai-cagi.md) "yeşil test neyi kanıtlıyor?" diye sorar ve testin kalitesini
ölçmeyi öğretir. [`hafta03-spec-driven-akis.md`](hafta03-spec-driven-akis.md) işe spec (spesifikasyon) ile
başlamayı anlatır. İkisinin arasında cevapsız iki soru kalıyor:

1. İyi yazılmış testler bile hangi hataları kaçırır?
2. Spec'in kendisi yanlışsa ya da kendisiyle çelişiyorsa bunu kim fark eder?

Bu sorular ajanlarla (agent: verilen işi adım adım kendisi yürüten yapay zekâ programı) çalışırken ağırlaşır.
Ajan çelişkili bir spec'i görünce çoğu zaman durmaz; bir yorum seçer ve onu kodlar. Kod çalışır, ajanın yazdığı
testler geçer, çelişki de içeride kalır.

## Türkçe çalışma metni

### 1. Örnek testin göremediği yer
**Sorun.** Bir atölye kaydı yazıyorsun. Kural basit: kontenjan dolunca kayıt alınmaz.

```java
int dolu = repo.doluSayisi(atolyeId);      // 1. oku
if (dolu >= kontenjan) {
    throw new KontenjanDoluException();
}
repo.kayitEkle(atolyeId, kisiId);          // 2. yaz
repo.doluSayisiniArtir(atolyeId);          // UPDATE ... SET dolu = dolu + 1
```

İki test yazarsın: "yer varken kayıt olur" ve "doluyken reddedilir". İkisi de geçer. Satır kapsamı da yüzde
yüzdür. Oysa kodda ciddi bir hata var: iki istek aynı anda gelirse ikisi de 1. adımda "yer var" cevabını alır.

**Neden test bunu yakalamaz?** Hata bir girdide değil, adımların **sırasında** gizli. Testin istekleri art arda
gönderir, bu yüzden kötü sıra hiç oluşmaz. İki istek ikişer adım atıyorsa olası sıra sayısı 6'dır. Üç istekte
90, dört istekte 2.520 olur. Araya ağ hatası ve yeniden deneme (retry) girince bunları elle saymak imkânsızlaşır.

**Gündelik örnek.** Telefonla ve kapıdan bilet satan iki gişe görevlisi düşün. İkisi de aynı deftere bakar, son
koltuğun boş olduğunu görür ve ikisi de satar. Görevlilerin hiçbiri kuralı çiğnememiştir. Hata, bakmak ile
yazmak arasındaki boşluktadır.

### 2. Dört yöntem, artan güvence
Bu boşluğu kapatmak için elindeki yöntemler, neyi denediklerine göre sıralanır.

İlk basamak, §1'deki gibi örnek testtir.

**Özellik tabanlı test (property-based testing)** ikinci basamaktır. Tek tek örnek yazmak yerine "toplam, satırların
toplamına eşittir" gibi bir özellik yazarsın; araç yüzlerce rastgele girdi üretir. Java'da `jqwik` bunu
yapar. Yazılım Temelleri bölümündeki "Rastgele ve Keşifsel Test" konusu bunu anlatır. Hesaplama kodunda çok
işe yarar, ama eşzamanlı adımların bütün sıralarını tek başına gezmez.

**Model denetimi (model checking)** girdileri değil, sistemin bütün durumlarını gezer. Bunu yapabilmek için sistemin
küçük bir modelini ister. **Matematiksel ispat** ise durumları gezmez; kuralın her durumda geçerli olduğunu
mantık adımlarıyla gösterir.

## Diyagram 1: Hangi yöntem neyi dener?
Soldan sağa gidildikçe güvence de harcanan emek de artar. Her sütunun göremediği bir şey vardır.

```svg
<svg viewBox="0 0 640 308" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Dört yöntemin karşılaştırması: örnek test senin seçtiğin birkaç girdiyi, özellik tabanlı test yüzlerce rastgele girdiyi, model denetimi küçük modelin bütün durumlarını, matematiksel ispat modelin bütün girdilerini kapsar; emek soldan sağa artar">
  <text x="320" y="24" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">Hangi yöntem neyi dener?</text>
  <text x="320" y="44" text-anchor="middle" font-size="11.5" fill="#5D7789" font-family="system-ui">soldan sağa: güvence ve emek artar</text>
  <rect x="12" y="58" width="148" height="214" rx="8" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
  <text x="86" y="82" text-anchor="middle" font-size="12.5" font-weight="700" fill="#186399" font-family="system-ui">Örnek test</text>
  <text x="86" y="99" text-anchor="middle" font-size="10.5" fill="#5D7789" font-family="system-ui">JUnit</text>
  <text x="86" y="126" text-anchor="middle" font-size="10.5" fill="#5D7789" font-family="system-ui">neyi dener?</text>
  <text x="86" y="143" text-anchor="middle" font-size="11.5" fill="#1C3247" font-family="system-ui">senin seçtiğin</text>
  <text x="86" y="158" text-anchor="middle" font-size="11.5" fill="#1C3247" font-family="system-ui">birkaç girdi</text>
  <text x="86" y="186" text-anchor="middle" font-size="10.5" fill="#5D7789" font-family="system-ui">neyi göremez?</text>
  <text x="86" y="203" text-anchor="middle" font-size="11.5" fill="#1C3247" font-family="system-ui">unuttuğun durum</text>
  <text x="86" y="232" text-anchor="middle" font-size="10.5" fill="#5D7789" font-family="system-ui">emek</text>
  <text x="86" y="249" text-anchor="middle" font-size="11.5" font-weight="700" fill="#1C3247" font-family="system-ui">düşük</text>
  <rect x="168" y="58" width="148" height="214" rx="8" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
  <text x="242" y="82" text-anchor="middle" font-size="12.5" font-weight="700" fill="#25804C" font-family="system-ui">Özellik tabanlı</text>
  <text x="242" y="99" text-anchor="middle" font-size="10.5" fill="#5D7789" font-family="system-ui">jqwik</text>
  <text x="242" y="126" text-anchor="middle" font-size="10.5" fill="#5D7789" font-family="system-ui">neyi dener?</text>
  <text x="242" y="143" text-anchor="middle" font-size="11.5" fill="#1C3247" font-family="system-ui">yüzlerce rastgele</text>
  <text x="242" y="158" text-anchor="middle" font-size="11.5" fill="#1C3247" font-family="system-ui">girdi</text>
  <text x="242" y="186" text-anchor="middle" font-size="10.5" fill="#5D7789" font-family="system-ui">neyi göremez?</text>
  <text x="242" y="203" text-anchor="middle" font-size="11.5" fill="#1C3247" font-family="system-ui">nadir girdi, sıralama</text>
  <text x="242" y="232" text-anchor="middle" font-size="10.5" fill="#5D7789" font-family="system-ui">emek</text>
  <text x="242" y="249" text-anchor="middle" font-size="11.5" font-weight="700" fill="#1C3247" font-family="system-ui">düşük, orta</text>
  <rect x="324" y="58" width="148" height="214" rx="8" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.5"/>
  <text x="398" y="82" text-anchor="middle" font-size="12.5" font-weight="700" fill="#C77A17" font-family="system-ui">Model denetimi</text>
  <text x="398" y="99" text-anchor="middle" font-size="10.5" fill="#5D7789" font-family="system-ui">TLA+ ve TLC</text>
  <text x="398" y="126" text-anchor="middle" font-size="10.5" fill="#5D7789" font-family="system-ui">neyi dener?</text>
  <text x="398" y="143" text-anchor="middle" font-size="11.5" fill="#1C3247" font-family="system-ui">küçük modelin</text>
  <text x="398" y="158" text-anchor="middle" font-size="11.5" fill="#1C3247" font-family="system-ui">bütün durumları</text>
  <text x="398" y="186" text-anchor="middle" font-size="10.5" fill="#5D7789" font-family="system-ui">neyi göremez?</text>
  <text x="398" y="203" text-anchor="middle" font-size="11.5" fill="#1C3247" font-family="system-ui">kod, büyük boyut</text>
  <text x="398" y="232" text-anchor="middle" font-size="10.5" fill="#5D7789" font-family="system-ui">emek</text>
  <text x="398" y="249" text-anchor="middle" font-size="11.5" font-weight="700" fill="#1C3247" font-family="system-ui">orta</text>
  <rect x="480" y="58" width="148" height="214" rx="8" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.5"/>
  <text x="554" y="82" text-anchor="middle" font-size="12.5" font-weight="700" fill="#4F46E5" font-family="system-ui">Matematiksel ispat</text>
  <text x="554" y="99" text-anchor="middle" font-size="10.5" fill="#5D7789" font-family="system-ui">Lean</text>
  <text x="554" y="126" text-anchor="middle" font-size="10.5" fill="#5D7789" font-family="system-ui">neyi dener?</text>
  <text x="554" y="143" text-anchor="middle" font-size="11.5" fill="#1C3247" font-family="system-ui">modelin bütün</text>
  <text x="554" y="158" text-anchor="middle" font-size="11.5" fill="#1C3247" font-family="system-ui">girdileri</text>
  <text x="554" y="186" text-anchor="middle" font-size="10.5" fill="#5D7789" font-family="system-ui">neyi göremez?</text>
  <text x="554" y="203" text-anchor="middle" font-size="11.5" fill="#1C3247" font-family="system-ui">ispatlanmayan kod</text>
  <text x="554" y="232" text-anchor="middle" font-size="10.5" fill="#5D7789" font-family="system-ui">emek</text>
  <text x="554" y="249" text-anchor="middle" font-size="11.5" font-weight="700" fill="#1C3247" font-family="system-ui">yüksek</text>
  <text x="320" y="294" text-anchor="middle" font-size="11.5" font-weight="700" fill="#1C3247" font-family="system-ui">Biri diğerinin yerini tutmaz: ispatın yanında da test gerekir.</text>
</svg>
```

### 3. TLA+: son koltuğu iki kişiye satmak
**TLA+**, Leslie Lamport'un geliştirdiği bir modelleme dilidir. Lamport onu "kod düzeyinin üstünde" bir dil diye
tanımlar: satır satır kodu değil, tasarımı anlatır. **TLC** de modelin bütün durumlarını gezen araçtır.

Yukarıdaki kaydın modeli şöyle. Söz dizimi yabancı gelecek; önce açıklamaları oku.

```text
---- MODULE SonKoltuk ----
EXTENDS Integers, FiniteSets
CONSTANTS Istekler, Kontenjan, KosulluYaz
VARIABLES dolu, adim, onayli
vars == <<dolu, adim, onayli>>

Init == /\ dolu = 0
        /\ adim = [i \in Istekler |-> "basla"]
        /\ onayli = {}

Oku(i) == /\ adim[i] = "basla"
          /\ adim' = [adim EXCEPT ![i] = IF dolu < Kontenjan THEN "yerVar" ELSE "ret"]
          /\ UNCHANGED <<dolu, onayli>>

Yaz(i) == /\ adim[i] = "yerVar"
          /\ IF KosulluYaz /\ dolu >= Kontenjan
               THEN /\ adim' = [adim EXCEPT ![i] = "ret"]
                    /\ UNCHANGED <<dolu, onayli>>
               ELSE /\ dolu' = dolu + 1
                    /\ onayli' = onayli \cup {i}
                    /\ adim' = [adim EXCEPT ![i] = "tamam"]

Bitti == /\ \A i \in Istekler : adim[i] \in {"tamam", "ret"}
         /\ UNCHANGED vars

Next == (\E i \in Istekler : Oku(i) \/ Yaz(i)) \/ Bitti
Spec == Init /\ [][Next]_vars

KontenjanAsilmaz == Cardinality(onayli) <= Kontenjan
====
```

Modeli dört parçada oku:

- `Init` başlangıç durumudur: kimse kayıtlı değil, bütün istekler `"basla"` adımında.
- `Oku(i)` ve `Yaz(i)` birer adımdır. `/\` işareti "ve" demektir. `dolu'` (kesme işaretli) değişkenin **bir
  sonraki** değeridir. `UNCHANGED` ise "bunlar değişmedi" anlamına gelir.
- `Next`, her anda herhangi bir isteğin adım atabileceğini söyler. Eşzamanlılık burada anlatılır: sırayı
  sen seçmezsin, TLC hepsini dener.
- `KontenjanAsilmaz` değişmezdir. TLC onu ulaştığı her durumda sınar.

Ayar dosyası boyutları verir. İki istek ve bir koltuk yeter:

```text
SPECIFICATION Spec
CONSTANTS
  Istekler = {i1, i2}
  Kontenjan = 1
  KosulluYaz = FALSE
INVARIANT KontenjanAsilmaz
```

`KosulluYaz = FALSE`, §1'deki Java kodunun davranışıdır. TLC'yi çalıştırınca (kısaltılmış çıktı):

```text
Error: Invariant KontenjanAsilmaz is violated.
State 1: dolu = 0, adim = (i1: "basla",  i2: "basla"),  onayli = {}
State 2: dolu = 0, adim = (i1: "yerVar", i2: "basla"),  onayli = {}
State 3: dolu = 0, adim = (i1: "yerVar", i2: "yerVar"), onayli = {}
State 4: dolu = 1, adim = (i1: "tamam",  i2: "yerVar"), onayli = {i1}
State 5: dolu = 2, adim = (i1: "tamam",  i2: "tamam"),  onayli = {i1, i2}
13 states generated, 11 distinct states found
```

Araç yalnız "hata var" demedi, hatanın tarifini verdi. 3. durum kritik andır: iki istek de "yer var" bilgisini
elinde tutuyor ve bu bilgi artık eskimek üzere.

## Diyagram 2: Karşı örneğin zaman çizgisi
TLC'nin bulduğu beş durum, iki istek ile veritabanı arasında dört adıma karşılık gelir.

```svg
<svg viewBox="0 0 640 336" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="İki istek arasındaki yarış: ikisi de önce dolu sayısını sıfır okur, sonra ikisi de yazar ve bir kişilik kontenjana iki kişi onaylanır. Düzeltme denetim ile yazmayı tek adımda yapmaktır">
  <defs>
    <marker id="bd-ok2" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#1C3247"/></marker>
  </defs>
  <text x="320" y="24" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">Son koltuk iki kişiye nasıl satılır?</text>
  <text x="320" y="44" text-anchor="middle" font-size="11.5" fill="#5D7789" font-family="system-ui">kontenjan 1, dolu 0: TLC çıktısındaki sıra</text>
  <rect x="20" y="58" width="150" height="30" rx="8" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
  <text x="95" y="78" text-anchor="middle" font-size="12" font-weight="700" fill="#186399" font-family="system-ui">İstek 1</text>
  <rect x="245" y="58" width="150" height="30" rx="8" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
  <text x="320" y="78" text-anchor="middle" font-size="12" font-weight="700" fill="#25804C" font-family="system-ui">Veritabanı</text>
  <rect x="470" y="58" width="150" height="30" rx="8" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.5"/>
  <text x="545" y="78" text-anchor="middle" font-size="12" font-weight="700" fill="#C77A17" font-family="system-ui">İstek 2</text>
  <line x1="95" y1="88" x2="95" y2="300" stroke="#1C3247" stroke-width="1.6"/>
  <line x1="320" y1="88" x2="320" y2="300" stroke="#1C3247" stroke-width="1.6"/>
  <line x1="545" y1="88" x2="545" y2="300" stroke="#1C3247" stroke-width="1.6"/>
  <line x1="95" y1="116" x2="312" y2="116" stroke="#1C3247" stroke-width="1.6" marker-end="url(#bd-ok2)"/>
  <text x="204" y="109" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">1. oku: dolu = 0, yer var</text>
  <line x1="545" y1="158" x2="328" y2="158" stroke="#1C3247" stroke-width="1.6" marker-end="url(#bd-ok2)"/>
  <text x="436" y="151" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">2. oku: dolu = 0, yer var</text>
  <line x1="95" y1="200" x2="312" y2="200" stroke="#1C3247" stroke-width="1.6" marker-end="url(#bd-ok2)"/>
  <text x="204" y="193" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">3. yaz: dolu = 1</text>
  <line x1="545" y1="242" x2="328" y2="242" stroke="#1C3247" stroke-width="1.6" marker-end="url(#bd-ok2)"/>
  <text x="436" y="235" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">4. yaz: dolu = 2</text>
  <rect x="150" y="266" width="340" height="28" rx="8" fill="#FFFFFF" stroke="#BE4433" stroke-width="1.5"/>
  <text x="320" y="284" text-anchor="middle" font-size="12" font-weight="700" fill="#BE4433" font-family="system-ui">onaylı kişi 2, kontenjan 1: kural bozuldu</text>
  <text x="320" y="322" text-anchor="middle" font-size="11.5" font-weight="700" fill="#25804C" font-family="system-ui">Düzeltme: denetim ile yazmayı tek adım yap (koşullu UPDATE).</text>
</svg>
```

**Düzeltme.** Denetim ile yazmayı tek adım yaparız. Modelde `KosulluYaz = TRUE` budur: yazma anında kontenjana
yeniden bakılır. Java ve SQL tarafındaki karşılığı koşullu bir `UPDATE`'tir:

```java
int degisen = jdbc.sql("""
        UPDATE atolye SET dolu = dolu + 1
        WHERE id = :id AND dolu < kontenjan
        """).param("id", atolyeId).update();
if (degisen == 0) {
    throw new KontenjanDoluException();
}
repo.kayitEkle(atolyeId, kisiId);   // aynı transaction içinde
```

Veritabanı bu tek cümleyi satırı kilitleyerek çalıştırır. PostgreSQL'in varsayılan yalıtım düzeyinde (`READ COMMITTED`) ikinci
istek bekler, sonra koşulu güncel değerle yeniden sınar ve 0 satır değiştirir. Daha sıkı düzeylerde bunun yerine hata alabilir; o
zaman işlem yeniden denenir. İyimser ve kötümser kilit gibi diğer seçenekler Yazılım Temelleri'nin Spring
bölümünde ayrıntılı anlatılıyor.

Düzeltilmiş modeli iki boyutta koşturduk:

| İstek | Kontenjan | Farklı durum | Sonuç |
|---|---|---|---|
| 2 | 1 | 10 | hata bulunmadı |
| 4 | 2 | 102 | hata bulunmadı |

Tablo, durum sayısının ne kadar hızlı büyüdüğünü de gösteriyor. Buna **durum patlaması** (state explosion) denir ve
modeli küçük tutmanın asıl nedeni budur.

**Küçük bir tuzak.** Modeldeki `Bitti` adımı gereksiz görünür. Onu silersen TLC `Deadlock reached` hatası verir. Çünkü
bütün istekler bitince atılacak adım kalmaz ve araç bunu varsayılan olarak kilitlenme (deadlock) sayar. Bitişin normal
olduğunu modele açıkça söylemen gerekir. Bir yazıda adımları biten bir
model görürsen `Bitti` gibi bir adımı ya da kilitlenme denetiminin kapatıldığını ara. İkisi de yoksa "hata yok" çıktısının
gerçekten üretilip üretilmediğini sor.

### 4. Z3: kurallar birbiriyle çelişiyor mu?
**Sorun.** Bu kez hata kodda değil, spec'te. Ürün ekibi üç ayrı toplantıda üç kural yazmış:

- **K1:** Kayıttan sonraki 48 saat içinde iptal eden parasını geri alır.
- **K2:** Atölyeye 24 saatten az kala yapılan iptalde iade yoktur.
- **K3:** Kayıt, atölyeye 2 saat kalana kadar açıktır.

Her kural tek başına makul. Peki atölyeye 10 saat kala kayıt olup bir saat sonra iptal eden kişi? K1 "iade et",
K2 "iade etme" der. Spec'i okuyan bir ajan bu iki kuraldan birini sessizce öne alır.

**Nasıl çalışır?** **Z3**, Microsoft Research'ün geliştirdiği bir çözücüdür. Ona değişkenleri ve koşulları verirsin; o da bütün
koşulları aynı anda sağlayan değerler arar. Bulursa `sat` (sağlanabilir), böyle bir değer olmadığını gösterirse
`unsat` (sağlanamaz) der. Karar veremezse `unknown` döner. Bu araç türüne **SMT çözücü** (satisfiability modulo theories) denir.

Soruyu şöyle sorarız: "K1'in ve K2'nin **aynı anda** geçerli olduğu bir iptal var mı?"

```python
from z3 import *

kayit, iptal = Reals("kayit iptal")   # atölyenin başlamasına kaç saat kala
s = Solver()
s.add(kayit >= 2)                     # K3: kayıt son 2 saate kadar açık
s.add(iptal >= 0, iptal <= kayit)     # iptal kayıttan sonra, başlangıçtan önce
iade_var = kayit - iptal <= 48        # K1: kayıttan sonraki 48 saatte iade
iade_yok = iptal < 24                 # K2: son 24 saatte iade yok
s.add(iade_var, iade_yok)             # iki kural aynı anda geçerli olabilir mi?
print(s.check())
if s.check() == sat: print(s.model())
```

Çıktı:

```text
sat
[kayit = 2, iptal = 0]
```

`sat` burada kötü haberdir: çelişen bir durum var. Z3 bir örnek de verdi: 2 saat kala kayıt olan ve tam
başlangıçta iptal eden kişi. K1'e "son 24 saat hariç" istisnasını ekleyip aynı soruyu yeniden sorunca cevap `unsat`
oldu. Artık iki kural aynı iptal için zıt cevap veremez.

**İkinci soru: bu sözleri birlikte tutabilir miyiz?** Ekip K1'i yumuşatmak istemiyor ve yeni bir söz ekliyor.
**K4:** kayıt olan herkes 48 saatlik süresinin tamamını iade yasağı başlamadan kullanabilsin. Listeye ilgisiz bir kural
daha koyuyoruz. **K5:** bir atölyeye en çok 30 kişi alınır.

Sorguda `kapanis`, kaydın atölyeye kaç saat kala kapandığını; `pencere`, iade süresinin kaç saat olduğunu; `son_iade` ise iadenin
atölyeye kaç saat kala bittiğini gösterir. Bu kez her kurala bir ad veriyoruz; böylece Z3 çelişkiye karışanları söyleyebilir:

```python
from z3 import *

kapanis, pencere, son_iade, kontenjan = Ints("kapanis pencere son_iade kontenjan")
s = Solver()
s.assert_and_track(pencere >= 48, "K1_48_saat_cayma")
s.assert_and_track(son_iade >= 24, "K2_son_24_saat_iade_yok")
s.assert_and_track(kapanis <= 2, "K3_kayit_son_2_saate_kadar")
s.assert_and_track(kapanis - pencere >= son_iade, "K4_herkes_tam_pencere_alir")
s.assert_and_track(kontenjan <= 30, "K5_en_cok_30_kisi")
print(s.check())
print(s.unsat_core())
```

```text
unsat
[K1_48_saat_cayma,
 K2_son_24_saat_iade_yok,
 K3_kayit_son_2_saate_kadar,
 K4_herkes_tam_pencere_alir]
```

`unsat` bu sorguda "bu sözlerin hepsi birlikte tutulamaz" demektir. Listeye **çelişki çekirdeği** (unsat core) denir. K5
listede yok, çünkü kişi sayısının bu çelişkiyle ilgisi yok. Elli kurallık bir spec'te bu ayıklama büyük kolaylıktır.
İki uyarı: çekirdeğin **en küçük** küme olduğu garanti değildir, içinde fazladan kural kalabilir. Ayrıca Z3 hangi kuraldan
vazgeçileceğini söylemez. Kaydı 72 saat kala kapatmak da K4'ten vazgeçmek de çelişkiyi çözer; seçimi ürün sahibi yapar.

Dikkat edersen `sat` ilk sorguda kötü, ikinci sorguda iyi haber olurdu. Anlamı veren sorudur. Sonucu
yorumlamadan önce soruyu Türkçe bir cümleyle yaz.

### 5. Lean: her girdi için ispat
TLC küçük bir modeli gezer: iki istek, dört istek. "Kaç istek gelirse gelsin" diyemez. Bunu demek için ispat gerekir.
**Lean**, hem programlama dili hem ispat yardımcısıdır (proof assistant): ispatı sen ya da bir AI yazar, Lean her
adımı denetler ve hatalı adımı reddeder.

AWS'nin açık kaynaklı yetkilendirme dili Cedar iyi bir örnektir. Ekip Cedar'ın modelini Lean'de yazdı ve "bir yasaklama kuralı
eşleşiyorsa sonuç her zaman rettir" gibi özellikleri ispatladı. Canlıda çalışan kod ise Rust ile yazıldı. İkisinin
aynı davrandığını görmek için milyonlarca rastgele girdiyi hem modele hem koda verip sonuçları karşılaştırıyorlar. Yani ispat
yapan ekip bile testten vazgeçmedi.

Bedel de aynı yazıda görülüyor: 1.673 satır modele karşılık 5.714 satır ispat yazılmış, en karmaşık ispat 18 adam-gün sürmüş.
Yetki denetimi gibi bir çekirdek için bu değer. Sıradan bir kayıt ekranı için değmez.

### 6. AI bu tabloyu nasıl değiştiriyor?
Martin Kleppmann, Aralık 2025'te yazdığı bir yazıda AI'ın biçimsel doğrulamayı yaygınlaştıracağını öngördü. Gerekçesi şu: ispat
yazmak dil modeline uygun bir iştir, çünkü model saçmalasa bile denetleyici geçersiz ispatı reddeder ve ajan yeniden dener. Bu, Hafta 1'deki sensor (sonucu
otomatik ölçen denetim) fikrinin çok katı bir hâlidir. Bunun bir **öngörü** olduğunu unutma; ölçülmüş bir sonuç değil.

Kleppmann zor kısmın yer değiştireceğini de söylüyor: soru "ispat doğru mu?" olmaktan çıkıp "doğru şeyi mi ispatladık?" olur. Ajanla
çalışırken iş bölümü bu yüzden şöyle olmalı:

| İş | Kim yapar? | Neden? |
|---|---|---|
| Kuralı Türkçe yazmak | insan | niyeti yalnız insan bilir |
| Kuralı modele çevirmek | ajan taslak yazar | söz dizimi ajanın kolay işidir |
| Modelin kuralı doğru anlattığını onaylamak | insan | ajan kuralı sessizce gevşetebilir |
| Modeli sınamak | TLC, Z3 ya da Lean | aynı girdide aynı kuralı uygular |
| Karşı örneği teste çevirmek | ajan yazar, insan inceler | hata kodda bir daha oluşmasın |

Ajana verebileceğin kısa bir tarif:

```text
Aşağıdaki kuralların TLA+ modelini yaz. Her değişmezin yanına hangi kuraldan geldiğini yaz.
Değişmezi zayıflatarak hatayı giderme; hata çıkarsa karşı örneği göster ve dur.
TLC'yi çalıştır, komutu ve ham çıktıyı aynen ekle. Çalıştıramadıysan "çalıştırılmadı" yaz.
```

Son satır önemsiz değildir. Dil modeli inandırıcı bir "No error has been found" çıktısını araç hiç çalışmadan da yazabilir.
Kanıt, çıktının kendisi değil, senin de tekrarlayabildiğin koşudur.

**Yeşil sonucu sına.** Modelin gerçekten bir şey yakaladığını görmek için onu bilerek boz: `KosulluYaz` değerini `FALSE` yap ve kırmızıyı
gör. Hiçbir bozmada kırmızı olmayan bir değişmez, boş bir test kadar değersizdir. Mutasyon testi
(mutation testing: kodu bilerek bozup testin bunu yakalayıp yakalamadığına bakmak) de aynı fikre dayanır.

### 7. ⚠️ ZORUNLU ŞERH: "Model doğrulandı, sistem hatasız"
Bu cümle yanlıştır ve iki ayrı boşluğu gizler.

**Birinci boşluk: niyet ile model.** Araç, yazdığın kuralı sınar; yazmayı unuttuğunu bilmez. §3'teki model tertemiz geçti. Ama
modelde "kişi" kavramı yok. Aynı kişinin çift tıklayıp iki koltuğu birden alması modelin göremediği bir hatadır. Çözümü de ayrı bir
kuraldır: `UNIQUE(atolye_id, kisi_id)`.

**İkinci boşluk: model ile kod.** AWS ekibi, mühendislerin en sık sorduğu soruyu makalesinde aktarır: çalışan kodun
doğrulanan tasarıma uyduğunu nereden biliyoruz? Cevapları kısadır: "Bilmiyoruz." Yine de değerli bulurlar, çünkü tasarım yanlışsa
kodun doğru olma ihtimali çok düşüktür.

## Diyagram 3: İki boşluk
Araç yalnız ortadaki modeli sınar. Niyetten modele ve modelden koda geçiş insan ve test işidir.

```svg
<svg viewBox="0 0 640 298" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="İnsanın niyeti modele çevrilir, araç modeli sınar. Niyet ile model arasında birinci boşluk, model ile çalışan kod arasında ikinci boşluk vardır; araç bu iki boşluğu kapatmaz">
  <defs>
    <marker id="bd-ok3" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#1C3247"/></marker>
  </defs>
  <text x="320" y="24" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">Doğrulanan model, çalışan kod değildir</text>
  <rect x="20" y="48" width="170" height="58" rx="8" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
  <text x="105" y="73" text-anchor="middle" font-size="12.5" font-weight="700" fill="#186399" font-family="system-ui">Niyet</text>
  <text x="105" y="92" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">insanın istediği kural</text>
  <rect x="235" y="48" width="170" height="58" rx="8" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.5"/>
  <text x="320" y="73" text-anchor="middle" font-size="12.5" font-weight="700" fill="#C77A17" font-family="system-ui">Model ve kural</text>
  <text x="320" y="92" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">TLA+, Z3 ya da Lean</text>
  <rect x="450" y="48" width="170" height="58" rx="8" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
  <text x="535" y="73" text-anchor="middle" font-size="12.5" font-weight="700" fill="#25804C" font-family="system-ui">Araç</text>
  <text x="535" y="92" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">modeli kurala göre sınar</text>
  <line x1="190" y1="77" x2="229" y2="77" stroke="#1C3247" stroke-width="1.6" marker-end="url(#bd-ok3)"/>
  <line x1="405" y1="77" x2="444" y2="77" stroke="#1C3247" stroke-width="1.6" marker-end="url(#bd-ok3)"/>
  <rect x="235" y="196" width="170" height="58" rx="8" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.5"/>
  <text x="320" y="221" text-anchor="middle" font-size="12.5" font-weight="700" fill="#4F46E5" font-family="system-ui">Çalışan kod</text>
  <text x="320" y="240" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">Java, SQL, ayarlar</text>
  <line x1="320" y1="106" x2="320" y2="190" stroke="#1C3247" stroke-width="1.6" stroke-dasharray="5 4" marker-end="url(#bd-ok3)"/>
  <text x="105" y="130" text-anchor="middle" font-size="11" font-weight="700" fill="#BE4433" font-family="system-ui">1. boşluk: doğru kuralı</text>
  <text x="105" y="146" text-anchor="middle" font-size="11" font-weight="700" fill="#BE4433" font-family="system-ui">mı yazdın?</text>
  <text x="105" y="166" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">insan incelemesi daraltır</text>
  <text x="480" y="140" text-anchor="middle" font-size="11" font-weight="700" fill="#BE4433" font-family="system-ui">2. boşluk: kod modele uyuyor mu?</text>
  <text x="480" y="160" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">test, kod incelemesi ve canlı izleme daraltır</text>
  <text x="320" y="284" text-anchor="middle" font-size="11.5" font-weight="700" fill="#1C3247" font-family="system-ui">Aracın yeşil ışığı iki boşluğu da kapatmaz.</text>
</svg>
```

**Kapsam dışı kalanlar.** Aynı AWS makalesi, yeniden denemelerin yükü büyütüp sistemi yavaşlattığı türden performans çöküşleri için bu yöntemi
kullanmadıklarını yazar. Yavaşlık ve kötü arayüz de bu metindeki örneklerin konusu değildir.

**Satıcı iddiasını nasıl okursun?** "Matematiksel olarak doğrulanmış" ifadesini görünce üç soru sor: Hangi özellik doğrulandı? Kod mu, model mi? Modelin
koda uyduğu nasıl denetleniyor? Cedar yazısı bu üç soruyu da cevaplıyor. Cevap veremeyen bir ürün için ifade yalnız reklamdır.

### 8. Ne zaman kullanmalı?
AWS'nin 2014 tarihli makalesine göre ekipler TLA+'ı on büyük sistemde kullandı ve her birinde yarar gördü: ya başka yolla bulamayacakları
ince hataları buldular ya da cesur bir iyileştirmeyi güvenle yapabildiler. DynamoDB'deki bazı hataları göstermek için 35 adımlık bir dizi gerekti.
Elle yazılmış bir testin böyle bir diziyi denemesi pek beklenmez. Mühendisler sıfırdan başlayıp iki üç haftada yararlı sonuç almış. Bu sayılar şirketin kendi deneyimidir.

| Durum | Öneri |
|---|---|
| CRUD ekranı, basit doğrulama | Örnek test yeter; model kurma |
| Fiyat, vergi, indirim hesabı | Özellik tabanlı test |
| Çok kurallı iade, indirim ya da yetki politikası | Z3 ile çelişki sorgusu düşün |
| Kontenjan, stok, para aktarımı, dağıtık kilit, saga (birden çok servise yayılan işi adım adım yürütüp hata olunca geri alan akış) | Küçük bir TLA+ modeli düşün |
| Hatası çok pahalı, küçük ve durağan çekirdek | Lean gibi bir ispat aracı değerlendirilebilir |

Karar için tek soru yeter: **bu hatanın bedeli, modeli kurup güncel tutmanın bedelinden büyük mü?** Güncel tutma kısmını atlama. Tasarım değişip model eski kalırsa model
yanlış güven verir.

Bu sitenin kendisi (SokratAI) TLA+, Z3 ya da Lean kullanmıyor. Tek süreçli bir uygulama olduğu için veritabanı kısıtları ve testler şimdilik yetiyor.

### 9. Kendin dene
1. Java 11 ya da üstü ile TLA+ araçlarının sürüm sayfasından `tla2tools.jar` dosyasını indir.
2. §3'teki modeli `SonKoltuk.tla`, ayarı `SonKoltuk.cfg` adıyla aynı klasöre koy.
3. `java -jar tla2tools.jar SonKoltuk.tla` komutunu çalıştır ve beş durumu gör.
4. `KosulluYaz` değerini `TRUE` yap, yeniden çalıştır.
5. Z3 için bir sanal ortamda `pip install z3-solver` yeter. §4'teki sorguda K3'ü `kayit >= 72` yap ve cevabın nasıl değiştiğine bak.

### Bu programdaki ilgili kaynaklar
- [`test-kalitesi-ai-cagi.md`](test-kalitesi-ai-cagi.md): boş testler ve mutasyon testi; §6'daki "yeşil sonucu sına" adımının kökü.
- [`hafta03-spec-driven-akis.md`](hafta03-spec-driven-akis.md): spec yazmak ve kabul kriterleri; §4'teki gibi kuralların yazıldığı belge türü.
- [`veri-tutarliligi-idempotency.md`](veri-tutarliligi-idempotency.md): tekrar eden istekler, outbox ve saga; TLA+ ile modellemeye değer akışlar.
- [`harness-mekanigi.md`](harness-mekanigi.md): ajanın kendi yargıcını değiştirememesi; değişmezi gevşetme riskinin genel hâli.
- Dersler: Hafta 1 Gün 4 (kendini değerlendirme tuzağı), Hafta 3 (spec), Hafta 4 (kuralı belgelemek yetmez, zorlamak gerekir).

## Öz-sınav (kendini test et)
1. §1'deki kod iki testten de geçiyor ve satır kapsamı yüzde yüz. Hata neden görünmüyor?
2. Değişmez ile karşı örnek arasındaki farkı atölye örneğiyle anlat.
3. TLC'nin bulduğu 3. durum neden kritik andır?
4. Koşullu `UPDATE` yarışı nasıl kapatır?
5. Dört istek ve iki koltukla temiz çıkan model neyi kanıtlar, neyi kanıtlamaz?
6. Z3'ün `sat` cevabı neden bir sorguda kötü, diğerinde iyi haberdir?
7. Çelişki çekirdeği ne işe yarar? Hangi iki sınırı vardır?
8. Cedar ekibi özellikleri ispatladığı hâlde neden rastgele test de koşuyor?
9. Ajana model yazdırırken hangi iki işi insan yapmalı? Neden?
10. **Şerh sorusu:** Bir satıcı "ürünümüz matematiksel olarak doğrulandı, hatasızdır" diyor. Hangi üç soruyu sorarsın?

### Cevap anahtarı (önce kendin cevapla, sonra bak)
1. Hata bir girdide değil, iki isteğin adım sırasında. Testler istekleri art arda gönderdiği için kötü sıra oluşmaz; kapsam da sırayı ölçmez.
2. Değişmez her durumda doğru kalması gereken kuraldır (onaylı kişi kontenjanı aşmaz). Karşı örnek o kuralın bozulduğu somut dizidir (iki okuma, sonra iki yazma).
3. İki istek de "yer var" bilgisini almıştır. Bundan sonra ilk yazma, diğerinin bilgisini eskitir ama diğeri bunu bilmez.
4. Denetim ile artırma tek cümlede, satır kilidi altında yapılır. PostgreSQL'in varsayılan yalıtım düzeyinde ikinci istek koşulu güncel değerle sınar ve 0 satır değiştirir.
5. O boyuttaki modelin ulaşılabilir hiçbir durumunda kuralın bozulmadığını gösterir. Daha büyük boyutları, modelde olmayan kuralları (aynı kişinin iki kaydı) ve Java kodunun modele uyduğunu kanıtlamaz.
6. Anlamı soru belirler. "Çelişen bir iptal var mı?" sorusunda `sat` çelişki demektir. "Bu sözler birlikte tutulabilir mi?" sorusunda `sat` tutulabilir demektir.
7. Çelişkiye karışan kuralları ayıklar. En küçük küme olduğu garanti değildir ve hangi kuraldan vazgeçileceğini söylemez.
8. İspat Lean'deki model içindir, canlıda çalışan Rust kodu için değil. Rastgele test, ikisinin aynı sonucu verdiğini denetler.
9. Kuralı yazmak ve modelin o kuralı doğru anlattığını onaylamak. Niyeti insan bilir; ajan hatayı gidermek için kuralı gevşetebilir.
10. Hangi özellik doğrulandı? Doğrulanan kod mu, model mi? Modelin koda uyduğu nasıl denetleniyor?

## Kaynak ve lisans
Bu metin **özgün Türkçe çalışma metnidir, çeviri değildir.** Atölye senaryosu, TLA+ modeli ve Z3 sorguları bu metin için yazıldı. Çıktılar 2026-12-23'te TLC 1.8.0 geliştirme
sürümü ve Z3 5.5.0 ile üretildi; TLC çıktısı okunabilirlik için kısaltıldı. Başka sürümde Z3 farklı bir örnek değer verebilir. Lean bu metin için çalıştırılmadı; §5 AWS yazısına dayanır. Java parçaları
örnektir, bu depoda çalıştırılmadı.
- **Chris Newcombe ve ark., "Use of Formal Methods at Amazon Web Services"** (29 Eylül 2014): bulunan hatalar, 35 adımlık dizi, öğrenme süresi, model ile kod arasındaki boşluk ve yöntemin uygun olmadığı işler (şirketin kendi raporu).
  https://lamport.azurewebsites.net/tla/formal-methods-amazon.pdf
- **Leslie Lamport, "A High-Level View of TLA+"**: https://lamport.azurewebsites.net/tla/high-level-view.html
- **TLA+ araçları (MIT lisanslı)**: https://github.com/tlaplus/tlaplus
- **Z3 kılavuzu**: https://microsoft.github.io/z3guide/docs/logic/intro/ ; **Z3 Python API, `Solver.unsat_core`**: https://z3prover.github.io/api/html/classz3py_1_1_solver.html
- **Kesha Hietala ve Emina Torlak, "Lean Into Verified Software Development"**, AWS Open Source Blog (8 Nisan 2024): Cedar'ın modeli, ispat satırları ve rastgele karşılaştırma testi (şirketin kendi raporu).
  https://aws.amazon.com/blogs/opensource/lean-into-verified-software-development/
- **Martin Kleppmann, "Prediction: AI will make formal verification go mainstream"** (8 Aralık 2025): https://martin.kleppmann.com/2025/12/08/ai-formal-verification.html
- **Konu fikri:** Ali Turgut Bozkurt'un SDD ve DDD üzerine Türkçe çevrimiçi kitabının içindekiler listesi, bu konunun programda eksik olduğunu gösterdi. Kitaptan metin, örnek ya da kod alınmadı.
  https://aliturgutbozkurt.github.io/sdd-ddd-talep-teklif-platformu-kitap/
