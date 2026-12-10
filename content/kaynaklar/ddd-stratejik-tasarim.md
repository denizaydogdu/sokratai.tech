---
baslik: "DDD Stratejik Tasarım: Dil, Sınırlı Bağlam ve Bağlam Haritası"
yazar: "AI Öğretmen ek okuma metni: mimari stiller konusu"
tarih: "2026-12-02"
dil: "Türkçe kavram özeti (diyagramlı)"
etiketler: 6,9
kutuphane: mimari-stiller
---

### Bu metin ne anlatıyor?
Büyük bir yazılımda en pahalı hata çoğu zaman yanlış teknoloji değil, **yanlış çizilmiş sınırdır**.
Domain-Driven Design (DDD: yazılımı işin kendi diline ve kurallarına göre modelleme yaklaşımı) bu
soruna iki düzeyde bakar. Taktik tasarım bir modelin içini (varlık, değer nesnesi, aggregate: birlikte tutarlı tutulan nesne kümesi) kurar.
**Stratejik tasarım** ise daha önce gelen soruyu sorar: hangi modeller var, nerede biter, birbirleriyle
nasıl konuşur ve paranı hangisine yatırmalısın? Bu metin stratejik tasarımın dört aracını anlatıyor:
**her yerde geçerli dil** (ubiquitous language), **alt-domain** türleri (subdomain: çekirdek,
destekleyici, jenerik), **sınırlı bağlam** (bounded context) ve bağlamlar arası ilişkileri gösteren
**bağlam haritası** (context map) ile onun sekiz ilişki deseni (§5'teki tablo) ve dokuzuncu
olarak büyük çamur topu. Sonra üç bağlantı kuruyor: sınırlı bağlamın neden otomatik olarak bir
mikroservis olmadığı (Hafta 6), her bağlamın neden kendi altıgeni olduğu (Hafta 9) ve açık bağlam sınırlarının bir AI ajanına (agent) neden doğrudan yaradığı.

## Neden bu özet
Hafta 6 mimari stilleri ve servis granülaritesini (bir servisin ne kadar büyük ya da küçük kesileceğini)
anlatıyor. [`mikroservis-monolit-hatalar.md`](mikroservis-monolit-hatalar.md) "sınırı iş yeteneğine ve
bounded context'e göre çiz" der, ama bounded context'in ne olduğunu, nasıl bulunduğunu ve iki bağlamın
nasıl ilişki kurduğunu anlatmaz. Hafta 9 hexagonal mimariyi anlatıyor: tek bir uygulamanın çekirdeğini
dış dünyadan nasıl ayıracağını. Ama "çekirdek" kimin çekirdeği? Bir sistemde birden çok model varsa
altıgen de birden çoktur. Bu metin iki haftanın arasındaki boşluğu doldurur.

Keşif tarafı zaten programda var: [`domain-storytelling.md`](domain-storytelling.md) iş uzmanıyla
konuşarak alt-domain bulmayı ve onlardan sınırlı bağlam adayı çıkarmayı adım adım anlatır. Bu metin o
keşfin **tasarım** tarafıdır: adayları bulduktan sonra sınırı nasıl çizersin, iki bağlam arasına hangi
ilişkiyi koyarsın, hangi kararın bedelini hangi ekip öder.

AI çağında konunun ayrı bir ağırlığı var. Bir ajanın gördüğü dünya bağlam penceresi (context window)
kadardır. Sınırları belirsiz bir kod tabanında ajan her değişiklik için yarım sistemi okumak zorunda
kalır, terimleri karıştırır ve bir bağlamın kuralını ötekine taşır. Sınırları açık bir kod tabanında ise
ajana "yalnız bu bağlam, yalnız bu dil, yalnız bu sözleşme" diyebilirsin. Stratejik tasarım, ajana
verdiğin kapsamın da tasarımıdır.

## Türkçe çalışma metni

### 1. Stratejik tasarım ne sorar?
Eric Evans 2003'te yayımlanan *Domain-Driven Design: Tackling Complexity in the Heart of Software*
kitabının dördüncü kısmına "Stratejik Tasarım" (Strategic Design) adını verir. İlk üç kısım tek bir
modeli iyi kurmayı anlatır; dördüncü kısım büyük sistemin gerçeğiyle yüzleşir. Evans'ın
şu tespiti Martin Fowler'ın BoundedContext yazısında da alıntılanır: büyük bir sistemin domain modelini
tamamen birleştirmek ne uygulanabilir ne de maliyet açısından mantıklıdır.

Tek bir "şirket modeli" kurmaya çalışırsan ya model kimsenin işine tam yaramayan bir uzlaşmaya döner ya
da her ekip onu kendi işine göre esnetir ve model sessizce çürür. Stratejik tasarım bunun yerine üç soru
sorar:

1. **Hangi dil nerede geçerli?** Aynı kelimenin anlamı nerede değişiyor?
2. **Nereye yatırım yapmalı?** Hangi parça işin rekabet avantajıdır, hangisi satın alınabilir?
3. **Modeller nasıl ilişki kurar?** Kim kime bağımlı, çeviriyi kim yapar, değişiklik kimin onayıyla olur?

Birinci sorunun cevabı sınırlı bağlamdır, ikincisininki alt-domain sınıflandırması, üçüncüsününki
bağlam haritası. Taktik desenler (aggregate, repository, domain olayı) bu üç cevap verildikten **sonra**
anlam kazanır. Stratejik kararlar yanlışsa taktik desenlerin özeni çoğu zaman boşa gider.

### 2. Her yerde geçerli dil (ubiquitous language)
Evans'ın tanımında her yerde geçerli dil, domain uzmanlarının ve geliştiricilerin **aynı terimleri aynı
anlamla** kullandığı ortak dildir ve bu dil konuşmada, belgede ve **kodda** aynıdır. Uzman "poliçe
yenilenir" diyorsa kodda `Police.yenile()` vardır; `PolicyManager.processRenewal()` yoktur. Dil kodda
yaşamıyorsa her yerde geçerli değildir, yalnızca toplantıda geçerlidir.

Üç pratik sonucu var:
- **Dil bir sınırın içinde geçerlidir.** "Her yerde" kelimesi yanıltıcıdır: kastedilen her yer değil,
  o modelin her yeridir. Dil, bir sınırlı bağlamın içinde tek anlamlıdır (§4).
- **Dil değişirse kod değişir.** Bir kavramın adının yanlış olduğunu fark ettiysen bu bir model
  düzeltmesidir; sınıf adını da değiştirirsin.
- **Fiiller de dile dahildir.** Yalnız isimleri değil, işin eylemlerini de yakala. Domain Storytelling'in
  sözlük önerisi tam budur: açıklamayı hak eden isimler ve fiiller.

Fowler bu durumu çok anlamlı kelimeler (polyseme: birbirine yakın birden çok anlamı olan kelime) üzerinden
anlatır. Örneği bir elektrik şirketinden: "sayaç" (meter) kelimesi kimi ekip için şebeke ile bir konum
arasındaki bağlantı, kimi ekip için şebeke ile bir müşteri arasındaki bağlantı, kimi ekip için de
değiştirilebilen fiziksel cihazdı. Fowler'ın dediği gibi bu ince farklar konuşmada geçiştirilebilir, ama
bilgisayarın kesin dünyasında geçiştirilemez. "Müşteri" ve "ürün" bu tür kelimelerin en bilinen
örnekleridir: satışta "müşteri" potansiyel alıcıdır, faturalamada ödeme yükümlüsüdür, destekte bir talep
sahibidir.

### 3. Alt-domain'ler: paranı nereye yatıracaksın?
Domain (iş alanı), yazılımın hizmet ettiği işin kendisidir. Büyük bir domain kendi içinde alt-domain'lere
ayrılır. Alt-domain **problem uzayında** durur: yazılım olsun olmasın işte vardır. Evans çekirdek domain
(core domain) ile jenerik alt-domain'i (generic subdomain) kitabın "Damıtma" (Distillation) bölümünde
ayırır; Vaughn Vernon *Implementing Domain-Driven Design* (2013) ve *Domain-Driven Design Distilled*
(2016) kitaplarında bugün yaygın kullanılan üçlü sınıflandırmayı verir:

- **Çekirdek alt-domain (core subdomain):** işi rakiplerinden ayıran, rekabet avantajı sağlayan parça.
  En iyi geliştiriciler, en çok özen ve en zengin model buraya gider. Satın alınmaz, dışarıya verilmez,
  çünkü satın alabildiğin şeyi rakibin de satın alabilir.
- **Destekleyici alt-domain (supporting subdomain):** iş için gerekli, işe özgü ama rakipten ayırmayan
  parça. Hazırı yoktur, yazman gerekir; ama sade bir modelle, gerekirse daha basit bir mimariyle.
- **Jenerik alt-domain (generic subdomain):** her işte aynı olan, çözülmüş problem: kimlik doğrulama,
  e-posta gönderimi, ödeme altyapısı, takvim. Satın al, açık kaynak kullan ya da hizmet olarak al.

Sınıflandırmanın amacı bir etiket yapıştırmak değil, **yatırım kararıdır**. Klasik hata, en iyi ekibin
jenerik bir parçayı (örneğin kendi kimlik sunucusunu) yazmakla meşgul olması ve çekirdek parçanın
deneyimsiz ellerde anemik bir modele dönmesidir. İkinci klasik hata, çekirdeği "kurumsal standart" diye
hazır bir paketin içine gömmektir.

İki uyarı. Birincisi, sınıflandırma kalıcı değildir: bugün çekirdek olan bir yetenek, piyasa onu
metalaştırınca jenerik hâle gelir. Kendi metin sınıflandırma modelini eğitmek dün birçok şirket için
çekirdek işti; bugün çoğu zaman bir temel model (foundation model) API'si yeter. İkincisi, alt-domain sınırı sınırlı bağlam sınırı değildir: biri problemi, öteki çözümü
anlatır (§4).

## Diyagram 1: Üç alt-domain türü ve yatırım kararı
Sütunlar alt-domain türleridir; satırlar her türde vereceğin kararları gösterir. En alttaki satır bu
platform için bir **analizdir**: kodun bu üçlüye göre düzenlendiği iddia edilmiyor (§9). "Ajan
kullanımı" satırı da kaynak kitaplarda yoktur; bu metnin önerisidir (§8).

```svg
<svg viewBox="0 0 640 372" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Üç alt-domain türü: çekirdek, destekleyici ve jenerik; her biri için rekabet avantajı, model zenginliği, nasıl edinileceği ve SokratAI için aday örnekler karşılaştırılıyor">
  <text x="320" y="26" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">Alt-domain türleri: yatırım nereye gider?</text>
  <text x="320" y="46" text-anchor="middle" font-size="11.5" fill="#5D7789" font-family="system-ui">Problem uzayı · Evans (çekirdek, jenerik) ve Vernon (destekleyici)</text>
  <rect x="136" y="62" width="160" height="44" rx="8" fill="#FBEAE7" stroke="#BE4433" stroke-width="1.5"/>
  <text x="216" y="81" text-anchor="middle" font-size="13" font-weight="700" fill="#BE4433" font-family="system-ui">Çekirdek</text>
  <text x="216" y="98" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">core</text>
  <rect x="306" y="62" width="160" height="44" rx="8" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.5"/>
  <text x="386" y="81" text-anchor="middle" font-size="13" font-weight="700" fill="#C77A17" font-family="system-ui">Destekleyici</text>
  <text x="386" y="98" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">supporting</text>
  <rect x="476" y="62" width="150" height="44" rx="8" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
  <text x="551" y="81" text-anchor="middle" font-size="13" font-weight="700" fill="#186399" font-family="system-ui">Jenerik</text>
  <text x="551" y="98" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">generic</text>
  <text x="18" y="138" font-size="11" font-weight="700" fill="#1C3247" font-family="system-ui">Rakipten ayırır mı?</text>
  <text x="216" y="138" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">evet, asıl fark burada</text>
  <text x="386" y="138" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">hayır, ama işe özgü</text>
  <text x="551" y="138" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">hayır, herkeste aynı</text>
  <line x1="18" y1="154" x2="626" y2="154" stroke="#D5DEE5" stroke-width="1"/>
  <text x="18" y="180" font-size="11" font-weight="700" fill="#1C3247" font-family="system-ui">Model</text>
  <text x="216" y="180" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">zengin, en özenli</text>
  <text x="386" y="180" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">sade, yeterli</text>
  <text x="551" y="180" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">başkasınınki</text>
  <line x1="18" y1="196" x2="626" y2="196" stroke="#D5DEE5" stroke-width="1"/>
  <text x="18" y="222" font-size="11" font-weight="700" fill="#1C3247" font-family="system-ui">Nasıl edinilir?</text>
  <text x="216" y="222" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">içeride, en iyi ekip</text>
  <text x="386" y="222" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">içeride ya da dışarıda</text>
  <text x="551" y="222" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">satın al · hazır kullan</text>
  <line x1="18" y1="238" x2="626" y2="238" stroke="#D5DEE5" stroke-width="1"/>
  <text x="18" y="264" font-size="11" font-weight="700" fill="#1C3247" font-family="system-ui">Ajan kullanımı</text>
  <text x="216" y="264" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">sıkı inceleme, zengin test</text>
  <text x="386" y="264" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">geniş yetki, standart test</text>
  <text x="551" y="264" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">ajana yazdırma, entegre et</text>
  <rect x="12" y="284" width="616" height="74" rx="10" fill="#FFFFFF" stroke="#5D7789" stroke-width="1.2" stroke-dasharray="5 4"/>
  <text x="24" y="304" font-size="11" font-weight="700" fill="#5D7789" font-family="system-ui">SokratAI (analiz, aday):</text>
  <text x="216" y="326" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">Sokratik AI öğretmen</text>
  <text x="216" y="342" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">Türkçe müfredat</text>
  <text x="386" y="326" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">görev ilerlemesi · quiz</text>
  <text x="386" y="342" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">ziyaretçi kimliği</text>
  <text x="551" y="326" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">LLM sağlayıcı · veritabanı</text>
  <text x="551" y="342" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">analitik (GA4)</text>
</svg>
```

### 4. Sınırlı bağlam (bounded context)
Sınırlı bağlam, **bir modelin ve onun dilinin tutarlı ve tek anlamlı olduğu açık sınırdır**. Alt-domain
problem uzayındaydı; sınırlı bağlam **çözüm uzayındadır**: senin tasarladığın, kodla ve ekiple somutlaşan
bir sınırdır. Bir sınırlı bağlamın içinde "sözleşme" tek bir şey demektir. Sınırın dışında aynı kelime
başka bir anlama gelebilir ve bu bir hata değil, gerçeğin kendisidir.

Fowler'ın yazısındaki kilit fikir şu: DDD büyük bir sistemi, her birinin kendi birleşik modeli olan
sınırlı bağlamlara böler. Yani "tek kanonik model" yerine **birden çok kanonik model** vardır ve her biri
kendi sınırının içinde kanoniktir. Bağlamlar bazı kavramları paylaşır (müşteri, ürün), bazılarını
paylaşmaz (destek bileti yalnız destek bağlamında vardır). Paylaşılan kavramlar bağlamlar arasında
**eşlenir** (mapping); tek bir sınıfta birleştirilmez.

**Sınırı ne belirler?** Fowler'ın cevabı dikkat çekici: baskın etken çoğu zaman insan kültürüdür. Dil
nerede değişiyorsa, ekipler nerede ayrışıyorsa, sınır oradadır. Teknik etkenler de sınır çizebilir:
aynı kavramın bellekte bir biçimde, ilişkisel veritabanında başka bir biçimde modellenmesi gibi.
Domain Storytelling metnindeki altı sınır göstergesi (tek yönlü bilgi akışı, farklı tetikleyiciler, dil
farkı, aynı nesnenin farklı kullanımı vb.) burada aday üretir; Nick Tune'un sayıp domain-storytelling
metninin de aktardığı beş kriter kategorisi (iş değeri, domain, sosyopolitik, teknik, kullanıcı
deneyimi) ise kararı verir. Domain'e uymak bu kriterlerden **yalnızca biridir**.

**Sınırlı bağlam neleri kapsar?** Pratikte bir sınırlı bağlamın şu sahiplikleri vardır:
- **Bir model ve bir dil:** sınıf adları, metot adları, tablo adları, API alanları aynı kelimelerle yazılır.
- **Bir sahip ekip:** Domain Storytelling metninin aktardığı kurala göre bir sınırlı bağlam tek bir
  ekibe aittir; bir ekibin birden çok bağlamı olabilir.
- **Kendi verisi:** başka bir bağlam bu verinin şemasına doğrudan dokunmaz, bağlamın sunduğu arayüzden
  geçer. Aynı fiziksel veritabanında olabilir, ama şema sahipliği bellidir.
- **Bir dış sözleşme:** bağlamın dışarıya verdiği API, olay ya da dosya biçimi. Bu sözleşme, içteki
  modelin değişmesinden bağımsız sürümlenir.

**Alt-domain ile ilişkisi.** İdeal durumda bir alt-domain bir sınırlı bağlamla karşılanır. Ama bu bir
kural değildir. Eski (legacy) bir sistem birkaç alt-domain'i tek bağlamda tutabilir; büyük bir çekirdek
alt-domain birden çok bağlama bölünebilir. Alt-domain "işte ne var?" sorusunun, sınırlı bağlam "yazılımda
modeli nereye kadar tek tutuyoruz?" sorusunun cevabıdır.

### 5. Bağlam haritası ve desenleri
Sınırları çizdikten sonra ikinci iş, bağlamlar arasındaki ilişkileri **açıkça** yazmaktır. Evans'ın
önerdiği araç bağlam haritasıdır (context map): bağlamları ve aralarındaki ilişkileri gösteren, gerçeği
anlatan (olmasını istediğini değil) bir harita. Fowler da bu ilişkileri bir bağlam haritasıyla çizmenin
genellikle zahmete değdiğini söyler.

Haritanın temel kavramı **yukarı akış (upstream) ve aşağı akış (downstream)** ilişkisidir. Yukarı akıştaki
bağlamın değişiklikleri aşağı akıştakini etkiler; tersi geçerli değildir. Nehir benzetmesi buradan gelir:
nehri yukarıda kirletirsen aşağıdaki köy o suyu içer. ddd-crew topluluğunun bağlam haritalama kopya kâğıdı
(Context Mapping cheat sheet, Kacper Gunia ve Nick Tune katkısıyla) bunu üç ekip ilişkisine ayırır:
**karşılıklı bağımlı** (mutually dependent: iki sistem ancak birlikte teslim edilirse çalışır), **yukarı
akış / aşağı akış** ve **serbest** (free: bir bağlamdaki değişiklik ötekinin başarısını etkilemez).

Desenler bu ilişkilerin somut biçimleridir. Evans'ın 2003 kitabındaki desenlere sonradan **ortaklık**
(partnership) eklendi; Vernon'ın 2013 kitabı ve Evans'ın 2015 tarihli *DDD Reference* metni bu deseni
de sayar. Aşağıdaki tablo sekiz ilişki desenini yedi satırda verir: açık sunucu servisi (OHS) ile
yayımlanmış dil (PL) çoğu zaman birlikte kullanıldığı için aynı satırdadır ama iki ayrı desen sayılır.

| Desen | İlişki türü | Ne demek? | Bedeli kim öder? |
|---|---|---|---|
| **Ortaklık** (partnership) | karşılıklı bağımlı | İki ekip birlikte başarır ya da birlikte başarısız olur; planlama ve entegrasyon ortak yapılır. | İki ekip de: sürekli eşgüdüm. |
| **Paylaşılan çekirdek** (shared kernel) | karşılıklı bağımlı | Modelin ve kodun küçük, açıkça sınırlanmış bir parçası ortaktır; yalnız iki tarafın danışmasıyla değişir. | İki ekip de: ortak parça büyüdükçe bağlaşım (coupling) artar. |
| **Müşteri-tedarikçi** (customer-supplier) | yukarı / aşağı akış | Yukarı akış, aşağı akışın ihtiyaçlarını kendi planına müşteri önceliği olarak alır; kabul testleri ortaklaşa yazılır. | Yukarı akış: aşağı akışı dinlemek zorunda. |
| **Uyumlu** (conformist) | yukarı / aşağı akış | Aşağı akış, yukarı akışın modelini çeviri yapmadan olduğu gibi benimser. | Aşağı akış: kendi dilinden vazgeçer. |
| **Yozlaşma önleyici katman** (anticorruption layer, ACL) | yukarı / aşağı akış | Aşağı akış, yukarının modelini kendi modeline çeviren yalıtıcı bir katman kurar. | Aşağı akış: çeviri kodunu yazar ve bakar. |
| **Açık sunucu servisi** (open host service, OHS) + **yayımlanmış dil** (published language, PL) | yukarı / aşağı akış | Yukarı akış, herkesin kullanabileceği belgelenmiş bir protokol ve ortak bir dil sunar (iCalendar, vCard gibi). | Yukarı akış: sözleşmeyi sürümler ve geriye uyumlu tutar. |
| **Ayrı yollar** (separate ways) | serbest | Bağlamlar arasında anlamlı bir bağ yoktur; her biri kendi yolunda gider, gerekirse işi tekrarlar. | Kimse: ama tekrar eden iş kabul edilir. |

Kopya kâğıdı bu sekiz ilişki desenine dokuzuncu olarak **büyük çamur topu** (big ball of mud) ekler.
Bu bir hedef değil, bir tespittir: modelleri karışmış, sınırı belirsiz bir sistemi haritada dürüstçe işaretlersin ki
karmaşası başka bağlamlara yayılmasın.

**Desen seçmenin üç sorusu:**
1. **Güç kimde?** Yukarı akış seni dinliyor mu? Dinliyorsa müşteri-tedarikçi; dinlemiyorsa uyumlu ya da
   ACL. Bulut sağlayıcısının API'si seni dinlemez; o ilişkide müşteri-tedarikçi bir hayaldir.
2. **Yukarının modeli seninkini bozar mı?** Yukarının modeli iyi ve senin dilinle uyumluysa uyumlu olmak
   ucuzdur. Modeli eski, karışık ya da senin çekirdek kavramlarınla çelişiyorsa ACL şarttır. Kural:
   **çekirdek alt-domain, yukarı akışla uyumlu ilişki kurmamalı**, çünkü rekabet avantajın başkasının dilinde
   yazılamaz.
3. **Kaç tüketici var?** Tek bir aşağı akış için özel çeviri yeter. Çok sayıda aşağı akış varsa yukarı
   akış her biriyle ayrı pazarlık yapmak yerine OHS ve yayımlanmış dil sunar.

**Paylaşılan çekirdeğin tuzağı.** Kâğıt üzerinde en "verimli" desen paylaşılan çekirdektir: tekrar yok,
çeviri yok. Pratikte en çok kötüye kullanılan desen de odur: ortak `common` modülü büyür ve sonunda iki
bağlam tek bir modele bağlanır. Paylaşılan çekirdek
**küçük** kalmalı ve onu değiştirmek iki tarafın açık onayını gerektirmelidir. Tek bir ekip iki bağlamı da
sahipleniyorsa bu desen daha güvenlidir.

## Diyagram 2: SokratAI için bir bağlam haritası taslağı
Bu harita bir **analizdir**: kod bugün katmanlara göre düzenlenmiştir, bağlamlara göre değil (§9). Ok
yukarı akıştan (U) aşağı akışa (D) gider. Kısaltmalar: CF uyumlu, ACL yozlaşma önleyici katman, SK
paylaşılan çekirdek, OHS/PL açık sunucu servisi ve yayımlanmış dil.

```svg
<svg viewBox="0 0 640 424" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="SokratAI için aday bağlam haritası: müfredat yukarı akış olarak ilerleme ve AI öğretmen bağlamlarına uyumlu ilişkiyle bağlanır, MCP istemcisine açık sunucu servisi ve yayımlanmış dil sunar; LLM sağlayıcı AI öğretmene yozlaşma önleyici katman üzerinden bağlanır; ziyaretçi kimliği paylaşılan çekirdek olarak kullanıcı kimliğini verir; mülakat modülü ayrı yollara yakındır">
  <defs>
    <marker id="dd-ok2" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#1C3247"/></marker>
  </defs>
  <text x="320" y="24" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">SokratAI: aday bağlam haritası (analiz)</text>
  <text x="320" y="44" text-anchor="middle" font-size="11.5" fill="#5D7789" font-family="system-ui">ok yukarı akıştan (U) aşağı akışa (D) gider</text>
  <rect x="24" y="62" width="168" height="62" rx="10" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.5"/>
  <text x="108" y="86" text-anchor="middle" font-size="13" font-weight="700" fill="#1C3247" font-family="system-ui">MCP istemcisi</text>
  <text x="108" y="104" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">dış ajan · yalnız yerel</text>
  <text x="108" y="118" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">mcp / mcp-http profili</text>
  <rect x="236" y="62" width="168" height="62" rx="10" fill="#FBEAE7" stroke="#BE4433" stroke-width="1.5"/>
  <text x="320" y="86" text-anchor="middle" font-size="13" font-weight="700" fill="#1C3247" font-family="system-ui">Müfredat</text>
  <text x="320" y="104" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">hafta · gün · görev · kaynak</text>
  <text x="320" y="118" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">content/ (salt okunur)</text>
  <rect x="448" y="62" width="168" height="62" rx="10" fill="#FFFFFF" stroke="#5D7789" stroke-width="1.4" stroke-dasharray="6 4"/>
  <text x="532" y="86" text-anchor="middle" font-size="13" font-weight="700" fill="#1C3247" font-family="system-ui">Mülakat</text>
  <text x="532" y="104" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">varsayılan kapalı</text>
  <text x="532" y="118" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">ayrı yollara yakın</text>
  <line x1="236" y1="88" x2="198" y2="88" stroke="#1C3247" stroke-width="1.6" marker-end="url(#dd-ok2)"/>
  <text x="214" y="108" text-anchor="middle" font-size="9.5" font-weight="700" fill="#4F46E5" font-family="system-ui">OHS</text>
  <text x="214" y="120" text-anchor="middle" font-size="9.5" font-weight="700" fill="#4F46E5" font-family="system-ui">/PL</text>
  <rect x="24" y="200" width="168" height="62" rx="10" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.5"/>
  <text x="108" y="224" text-anchor="middle" font-size="13" font-weight="700" fill="#1C3247" font-family="system-ui">İlerleme</text>
  <text x="108" y="242" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">görev · gönderim · quiz</text>
  <text x="108" y="256" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">hafta, gün, görev sırası</text>
  <rect x="236" y="200" width="168" height="62" rx="10" fill="#FBEAE7" stroke="#BE4433" stroke-width="1.5"/>
  <text x="320" y="224" text-anchor="middle" font-size="13" font-weight="700" fill="#1C3247" font-family="system-ui">AI öğretmen</text>
  <text x="320" y="242" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">sohbet · hafıza · prompt</text>
  <text x="320" y="256" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">çekirdek aday</text>
  <rect x="448" y="200" width="168" height="62" rx="10" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
  <text x="532" y="224" text-anchor="middle" font-size="13" font-weight="700" fill="#1C3247" font-family="system-ui">LLM sağlayıcı</text>
  <text x="532" y="242" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">OpenRouter · Spring AI</text>
  <text x="532" y="256" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">dış · jenerik</text>
  <line x1="280" y1="124" x2="150" y2="196" stroke="#1C3247" stroke-width="1.6" marker-end="url(#dd-ok2)"/>
  <text x="206" y="166" text-anchor="middle" font-size="10.5" font-weight="700" fill="#C77A17" font-family="system-ui">CF</text>
  <line x1="320" y1="124" x2="320" y2="194" stroke="#1C3247" stroke-width="1.6" marker-end="url(#dd-ok2)"/>
  <text x="334" y="164" font-size="10.5" font-weight="700" fill="#C77A17" font-family="system-ui">CF</text>
  <line x1="448" y1="231" x2="410" y2="231" stroke="#1C3247" stroke-width="1.6" marker-end="url(#dd-ok2)"/>
  <rect x="406" y="178" width="40" height="18" rx="4" fill="#FFFFFF" stroke="#BE4433" stroke-width="1.2"/>
  <text x="426" y="191" text-anchor="middle" font-size="10.5" font-weight="700" fill="#BE4433" font-family="system-ui">ACL</text>
  <rect x="24" y="320" width="168" height="62" rx="10" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
  <text x="108" y="344" text-anchor="middle" font-size="13" font-weight="700" fill="#1C3247" font-family="system-ui">Ziyaretçi kimliği</text>
  <text x="108" y="362" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">çerez · ilerleme kodu</text>
  <text x="108" y="376" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">kullanici_id</text>
  <line x1="108" y1="320" x2="108" y2="264" stroke="#25804C" stroke-width="1.6" stroke-dasharray="5 3"/>
  <line x1="192" y1="336" x2="290" y2="264" stroke="#25804C" stroke-width="1.6" stroke-dasharray="5 3"/>
  <text x="120" y="296" font-size="10.5" font-weight="700" fill="#25804C" font-family="system-ui">SK</text>
  <text x="252" y="304" font-size="10.5" font-weight="700" fill="#25804C" font-family="system-ui">SK</text>
  <rect x="236" y="320" width="380" height="62" rx="10" fill="#FFFFFF" stroke="#5D7789" stroke-width="1.2" stroke-dasharray="5 4"/>
  <text x="426" y="340" text-anchor="middle" font-size="10.5" font-weight="700" fill="#5D7789" font-family="system-ui">Kod gerçeği (doğrulandı)</text>
  <text x="426" y="358" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">paketler katmana göre: types, config, repo, ai, service, web</text>
  <text x="426" y="374" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">tek dağıtım birimi · bağlam adayları sınıf öneklerinde</text>
  <text x="320" y="410" text-anchor="middle" font-size="10.5" fill="#5D7789" font-family="system-ui">CF uyumlu · ACL yozlaşma önleyici · SK paylaşılan çekirdek · OHS/PL açık servis ve yayımlanmış dil</text>
</svg>
```

Her ilişkinin gerekçesi §9'da kodla birlikte verilir. Tek bir ok bile çok şey söyler: "ilerleme,
müfredata uyumludur" cümlesi, müfredatta görev sırasını değiştirenin ilerleme verisini de etkilediğini
anlatır.

### 6. Sınırlı bağlam bir mikroservis değildir
Mikroservis tartışmasında en sık duyulan kısayol şudur: "her bounded context bir mikroservis olur."
Kulağa düzenli gelir ve yanlıştır. Vladik Khononov 2018'de yazdığı "Bounded Contexts are NOT
Microservices" (sınırlı bağlamlar mikroservis değildir) yazısında bu fikri bir zamanlar mikroservis
sınırları için yol gösterici saydığını, sonra bıraktığını anlatır. Üç cümlesi akılda tutulmaya değer:

- "Bir sınırlı bağlam, mümkün olan en büyük servislerin sınırını tanımlar." Yani sınırlı bağlam bir
  **üst sınırdır**: bir servis birden çok bağlamın modelini taşırsa modeller karışır.
- "Bir mikroservis bir sınırlı bağlamdır, ama tersi doğru değildir." Mikroservis kendi içinde tutarlı bir
  model taşımalıdır; ama tutarlı bir model, bağımsız dağıtılan tek bir servis olmak zorunda değildir.
- "Sınırlı bağlamı katı biçimde izlersen monolitler elde edersin." Modelleri çatışmayan büyük bir
  uygulama da geçerli bir sınırlı bağlamdır.

Buradan dört olası eşleme çıkar ve dördünü de Diyagram 3 gösterir:

1. **Birçok bağlam, tek dağıtım birimi (modüler monolit).** Her bağlam bir modüldür; sınırları paket
   kuralları ve mimari testlerle korunur. [`mikroservis-monolit-hatalar.md`](mikroservis-monolit-hatalar.md)
   bunu neredeyse her yeni sistemin varsayılanı sayar ve gerekçesi DDD açısından da güçlüdür: sınır
   kodun içinde ucuzken çizilir, yanlışsa kolayca düzeltilir.
2. **Bir bağlam, bir servis.** Bağlam bağımsız ölçek, bağımsız dağıtım ya da ayrı ekip ihtiyacını
   **kanıtladığında** ayrılır.
3. **Bir bağlam, birden çok servis.** Aynı model ve aynı ekip, ama farklı yük ya da farklı çalışma
   biçimi yüzünden birkaç dağıtım birimi (örneğin bir API servisi ve bir arka plan işleyicisi). Model
   bölünmez, yalnız çalışma zamanı (runtime) bölünür.
4. **Bir servis, birden çok bağlam: kaçın.** İki modeli tek servise koymak, terimlerin karışmasının ve
   bir bağlamın değişikliğinin ötekini kırmasının en kısa yoludur.

**Granülarite ile bağı.** Hafta 6'da servis granülaritesi kararı iki grup kuvvet arasında verilir:
ayırmaya iten kuvvetler (bağımsız ölçek, hata yalıtımı, güvenlik, değişim hızı) ve birleştirmeye iten
kuvvetler (transaction ihtiyacı, sıkı iş akışı, paylaşılan veri). Sınırlı bağlam bu tartışmaya bir
**tavan** ekler: ayırma ne kadar ileri giderse gitsin, tek bir servis birden çok bağlamı kapsamamalıdır.
Taban ise bağlamdan gelmez; birleştirme kuvvetlerinden gelir. Bir iş tek bir transaction (işlem
bütünlüğü) içinde tutarlı kalmak zorundaysa o işin verisi aynı servis sınırında kalır. Aksi hâlde
[`mikroservis-monolit-hatalar.md`](mikroservis-monolit-hatalar.md)'deki saga ve telafi işlemi yükü kapını
çalar.

**Dağıtık monolitin DDD açıklaması.** Dağıtık monolit (ayrı servisler, ama birlikte değişmek ve birlikte
dağıtılmak zorunda) çoğu zaman yanlış çizilmiş bağlam sınırının belirtisidir. Ya tek bir bağlam birkaç
servise bölünmüş ve model servisler arasına yayılmıştır ya da iki servis gizli bir paylaşılan çekirdeği
(ortak bir tablo, ortak bir DTO kütüphanesi) taşımaktadır. Çare servisleri birleştirmek değil, önce
bağlam haritasını dürüstçe çizmektir.

## Diyagram 3: Sınırlı bağlam ile dağıtım birimi arasındaki dört eşleme
Mavi çerçeve dağıtım birimidir (deployment unit: tek başına yayına alınan paket), renkli iç kutu
sınırlı bağlamdır. İlk üç eşleme geçerlidir; dördüncüsü modeli bozar.

```svg
<svg viewBox="0 0 640 400" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Sınırlı bağlam ile dağıtım birimi arasındaki dört eşleme: birçok bağlam tek modüler monolitte, bir bağlam bir serviste, bir bağlam birden çok serviste geçerlidir; bir servisin iki bağlamı taşıması modeli bozar">
  <text x="320" y="24" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">Bir sınırlı bağlam, otomatik olarak bir servis değildir</text>
  <text x="320" y="44" text-anchor="middle" font-size="11.5" fill="#5D7789" font-family="system-ui">mavi çerçeve = dağıtım birimi · iç kutu = sınırlı bağlam (Khononov 2018)</text>
  <rect x="14" y="60" width="300" height="150" rx="10" fill="#FFFFFF" stroke="#D5DEE5" stroke-width="1"/>
  <text x="26" y="80" font-size="12" font-weight="700" fill="#25804C" font-family="system-ui">1 · Modüler monolit (geçerli)</text>
  <rect x="30" y="92" width="268" height="78" rx="8" fill="none" stroke="#186399" stroke-width="2"/>
  <rect x="42" y="106" width="74" height="50" rx="6" fill="#FBEAE7" stroke="#BE4433" stroke-width="1.3"/>
  <text x="79" y="135" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">bağlam A</text>
  <rect x="127" y="106" width="74" height="50" rx="6" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.3"/>
  <text x="164" y="135" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">bağlam B</text>
  <rect x="212" y="106" width="74" height="50" rx="6" fill="#E9F4EE" stroke="#25804C" stroke-width="1.3"/>
  <text x="249" y="135" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">bağlam C</text>
  <text x="164" y="194" text-anchor="middle" font-size="10.5" fill="#5D7789" font-family="system-ui">sınırı mimari test korur · varsayılan</text>
  <rect x="326" y="60" width="300" height="150" rx="10" fill="#FFFFFF" stroke="#D5DEE5" stroke-width="1"/>
  <text x="338" y="80" font-size="12" font-weight="700" fill="#25804C" font-family="system-ui">2 · Bir bağlam, bir servis (geçerli)</text>
  <rect x="352" y="92" width="116" height="78" rx="8" fill="none" stroke="#186399" stroke-width="2"/>
  <rect x="364" y="106" width="92" height="50" rx="6" fill="#FBEAE7" stroke="#BE4433" stroke-width="1.3"/>
  <text x="410" y="135" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">bağlam A</text>
  <rect x="486" y="92" width="116" height="78" rx="8" fill="none" stroke="#186399" stroke-width="2"/>
  <rect x="498" y="106" width="92" height="50" rx="6" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.3"/>
  <text x="544" y="135" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">bağlam B</text>
  <text x="476" y="194" text-anchor="middle" font-size="10.5" fill="#5D7789" font-family="system-ui">ihtiyaç kanıtlanınca ayrılır</text>
  <rect x="14" y="222" width="300" height="150" rx="10" fill="#FFFFFF" stroke="#D5DEE5" stroke-width="1"/>
  <text x="26" y="242" font-size="12" font-weight="700" fill="#25804C" font-family="system-ui">3 · Bir bağlam, iki servis (geçerli)</text>
  <rect x="30" y="256" width="268" height="78" rx="8" fill="#FBEAE7" stroke="#BE4433" stroke-width="1.3"/>
  <rect x="44" y="268" width="110" height="54" rx="6" fill="none" stroke="#186399" stroke-width="2"/>
  <text x="99" y="292" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">API servisi</text>
  <text x="99" y="308" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">aynı model</text>
  <rect x="174" y="268" width="110" height="54" rx="6" fill="none" stroke="#186399" stroke-width="2"/>
  <text x="229" y="292" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">arka plan işi</text>
  <text x="229" y="308" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">aynı ekip</text>
  <text x="164" y="356" text-anchor="middle" font-size="10.5" fill="#5D7789" font-family="system-ui">model bölünmez, çalışma zamanı bölünür</text>
  <rect x="326" y="222" width="300" height="150" rx="10" fill="#FFFFFF" stroke="#BE4433" stroke-width="1.2"/>
  <text x="338" y="242" font-size="12" font-weight="700" fill="#BE4433" font-family="system-ui">4 · Bir servis, iki bağlam (kaçın)</text>
  <rect x="352" y="256" width="250" height="78" rx="8" fill="none" stroke="#186399" stroke-width="2"/>
  <rect x="364" y="268" width="104" height="54" rx="6" fill="#FBEAE7" stroke="#BE4433" stroke-width="1.3"/>
  <text x="416" y="299" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">bağlam A</text>
  <rect x="486" y="268" width="104" height="54" rx="6" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.3"/>
  <text x="538" y="299" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">bağlam B</text>
  <line x1="458" y1="276" x2="496" y2="314" stroke="#BE4433" stroke-width="2"/>
  <line x1="496" y1="276" x2="458" y2="314" stroke="#BE4433" stroke-width="2"/>
  <text x="476" y="356" text-anchor="middle" font-size="10.5" fill="#BE4433" font-family="system-ui">terimler karışır, biri ötekini kırar</text>
  <text x="320" y="392" text-anchor="middle" font-size="11" font-weight="600" fill="#1C3247" font-family="system-ui">Bağlam bir tavandır: servis ondan büyük olamaz, ama küçük olabilir</text>
</svg>
```

### 7. Hexagonal mimariyle bağ: her bağlam kendi altıgeni
Hafta 9'daki altıgen (hexagonal, port ve adaptör) bir uygulamanın çekirdeğini dış dünyadan ayırır:
çekirdek kendi portlarını tanımlar, dış dünya adaptörlerle o portlara bağlanır, bağımlılık içe doğru akar.
DDD ile birlikte düşündüğünde "çekirdek" kelimesi netleşir: **altıgenin içi, bir sınırlı bağlamın
modelidir**. Birden çok bağlam varsa birden çok altıgen vardır ve bağlam haritasındaki her ilişki bir
port ile bir adaptörde somutlaşır.

| Bağlam haritasındaki ilişki | Altıgende karşılığı |
|---|---|
| Yozlaşma önleyici katman | **Giden (driven) adaptör.** Çekirdek kendi dilinde bir port tanımlar (`OgretmenAiClient` gibi); adaptör dış modeli çağırır ve sonucu çekirdeğin diline çevirir. Hafta 9'daki "portu kim tanımlar?" kuralının ta kendisidir: portu çekirdek tanımlar, yukarı akış değil. |
| Açık sunucu servisi + yayımlanmış dil | **Gelen (driving) adaptör + dışa açık sözleşme.** REST uçları, MCP araçları ya da olaylar; sözleşme içteki modelden ayrı tutulur ve sürümlenir. |
| Uyumlu | Adaptör çeviri yapmaz; dış model portun içine kadar girer. Bilinçli seçilmişse ucuzdur; bilinçsizse çekirdeğin dili sessizce değişir. |
| Paylaşılan çekirdek | İki altıgenin içinde ortak bir küçük modül. Mimari testle sınırlanmazsa büyür. |

Hafta 9, Gün 3'teki **sınırda eşleme** (mapping) stratejileri de burada yerini bulur. İki bağlam arasında
"eşleme yok" stratejisi (aynı nesneyi iki tarafta da kullanmak) fiilen uyumlu ya da paylaşılan çekirdek
desenidir. Tam eşleme ise ACL'dir. Hangi stratejiyi seçeceğine bağlam haritasındaki güç ilişkisi ve
modellerin ne kadar ayrıştığı karar verir.

Son bir ayrım: **katman bağlam değildir.** `types → config → repo → ai → service → web` gibi tek yönlü
katman kuralı bir uygulamanın **içinin** düzenidir; sınırlı bağlam o düzenin **kaç kez** kurulduğunu
söyler. Yalnız katmana göre paketlemek (package by layer) küçük sistemde iyi çalışır; büyüdükçe bağlam
sınırları kodda görünmez olur. Büyüyen sistemde yaygın düzen önce bağlama, sonra katmana göre
paketlemektir.

### 8. AI ajanları ve açık bağlam sınırları
Domain Storytelling metninin 2026 notu, sınırlı bağlamın ajan mimarisinde yeni bir kullanım bulduğunu
anlatıyor ("bir ajan, bir sınırlı bağlam, bir sorumluluk"). Bu metin aynı fikrin **kod yazan ajan**
tarafına bakar: sınırları açık bir kod tabanı ajanın işini nasıl değiştirir?

**Bağlam penceresi sınırlı bağlamı sever.** Sınır açıksa ajanın pencereye yükleyeceği şey bellidir: bir
bağlamın modeli, portları ve dış sözleşmesi. Sınır belirsizse ajan "ilerleme" kelimesini aradığında hem
görev ilerlemesini hem ilerleme kodunu (§9) bulur, ikisini aynı kavram sanabilir ve pencereyi alakasız
kodla doldurur.

**Bağlam başına talimat dosyası.** Hafta 2'nin AGENTS.md'si kök dizinde bir içindekiler tablosudur.
Büyük bir kod tabanında yaygın uygulama, her modülün (her bağlamın) kendi dizininde kısa bir talimat
dosyası tutmasıdır: bu bağlamın dili (sözlük), sahip olduğu tablolar, dışarıya verdiği sözleşme, yasaklar
("başka bağlamın tablosuna doğrudan yazma", "dış sağlayıcı sınıfını ACL dışına sızdırma"). Hafta 2'nin
**kademeli açma** (progressive disclosure: bilgiyi gerektiği anda vermek) ilkesi burada bağlam sınırıyla
örtüşür: ajan yalnız çalıştığı bağlamın dosyasını okur. Bu depoda bugün tek bir kök AGENTS.md var
(CLAUDE.md ona bağlanan bir bağlantıdır); modül başına dosya yok. Bu kadar küçük bir depo için bu
makul bir seçimdir, ama depo büyüdükçe ilk bölünecek dosya budur.

**Sözlük, ajan için bir kısıttır.** Her yerde geçerli dilin AI çağındaki düşmanı anlamsal kaymadır
(semantic drift): ajan domain terimi yerine jenerik bir ad yazar (`Manager`, `Handler`, `Processor`).
Domain Storytelling metninin aktardığı öneri geçerlidir: sözlüğü makinenin okuyabileceği tek bir dosyada
tut, kod gibi gözden geçir ve ajana kısıt olarak ver. Sınırlı bağlam bu sözlüğün **kapsamını** verir:
"sözleşme" kelimesinin anlamı bağlama göre değişiyorsa tek bir şirket sözlüğü yetmez, bağlam başına
sözlük gerekir.

**Sınırı mekanik olarak koru.** Ajan kuralı okur ama bazen uymaz; bu yüzden Hafta 4'ün dersi burada da
geçerlidir: bağlam sınırı bir mimari testle (ArchUnit ya da eşdeğeri) korunur. "Bağlam A, bağlam B'nin iç
paketlerine bağımlı olamaz; yalnız onun API paketini kullanabilir" kuralı, ajanın yanlış bir kısayolu
anında kırmızı test olarak görmesini sağlar. Bu depoda benzer bir kural zaten çalışıyor:
`MimariTestleri` içindeki `claude_yalniz_ai_paketinden` kuralı Spring AI sınıflarını yalnız `ai`
paketinde tutar. Bu, bir ACL'nin sınırını test ile mühürlemenin küçük bir örneğidir.

**Ajanın yazma kapsamını bağlama göre ver.** Spec'teki (spesifikasyon) kapsam sınırı (Hafta 3) çoğu
zaman bir bağlam sınırıdır: "yalnız ilerleme bağlamında değişiklik yap; müfredatın dış sözleşmesine
dokunma". Değişiklik iki bağlamı birden etkiliyorsa ya bağlamlar arası bir sözleşme değişikliğidir (iki
tarafın sahibine danışılır) ya da sınır yanlış çizilmiştir.

### 9. Çalışılmış analiz: SokratAI'da aday sınırlı bağlamlar
Bu bölüm bir **analiz alıştırmasıdır**, kodun nasıl düzenlendiğine dair bir iddia değildir. Önce
doğrulanmış gerçekler (2026-12-02 depo durumu):

- **Kod katmana göre paketlenmiştir.** `tr.velzon.aiogretmen` altında `types`, `config`, `repo`,
  `service`, `ai`, `web` ve `mcp` paketleri vardır; `ARCHITECTURE.md` tek yönlü katman kuralını verir ve
  `MimariTestleri` bunu zorlar. Bağlama göre bir paket yoktur. Aday bağlamlar yalnız sınıf adlarının
  öneklerinden okunur: `Mulakat*`, `Ziyaretci*`, `Ilerleme*`, `Sohbet*`, `Hafiza*`, `Atolye*`.
- **Tek dağıtım birimi.** Uygulama tek bir Spring Boot süreci ve tek bir Docker imajıdır (ADR-0018).
- **Mülakat ayrı bir modül gibi davranır.** `config/MulakatEtkin` anotasyonu (annotation), mülakat bean'lerinin yalnız
  `app.mulakat.etkin=true` iken kurulduğunu ve `site` profilinde her durumda kapalı olduğunu söyler
  (ADR-0011, ADR-0012). İçeriği ayrı dizindedir (`content/mulakat/`), cevapları ayrı tablodadır
  (`mulakat_cevap`).
- **İlerleme, müfredatın sırasına bağlıdır.** `gorev_ilerleme` tablosu görevi `(hafta, gun,
  gorev_index)` ile tanır; yazım kılavuzu da "ilerleme görevin sırasına göre tutulur" der.
- **Dış sağlayıcının hataları tek noktada çevrilir.** `ai/AiHataCevirici`, Spring AI ve OpenRouter
  hatalarını `types/AiSaglayiciException`'a çeviren tek noktadır; Spring AI sınıfları ArchUnit kuralıyla
  `ai` paketinde tutulur.
- **Kimlik soyutlanmıştır.** `config/KullaniciBaglami` arayüzü üç modda (yerel, JWT, ziyaretçi çerezi)
  tek bir `kullanici_id` dizesi verir; ziyaretçide bu `z-` önekli kimliktir. Tablolar bu kimliğe göre
  ayrılır.
- **Bir servis birçok adayın verisine dokunur.** `service/SifirlamaService` tek bir transaction içinde
  görev ilerlemesini, gönderimleri, quiz sonuçlarını, sohbeti ve mülakat cevaplarını siler.

Bu gerçeklerden çıkan aday bağlamlar ve ilişkiler (Diyagram 2):

- **Müfredat** (hafta, gün, görev, kaynak; `content/` altında salt okunur). Diğerlerinin yukarı akışıdır.
- **İlerleme** (görev işaretleme, gönderim, quiz). Müfredata **uyumludur**: müfredatın görev sırasını
  kendi anahtarı olarak kullanır, çeviri yapmaz. Bu bilinçli bir seçimdir ve bedeli de yazılıdır: yazım
  kılavuzu, görevlerin sayısını, sırasını ve türünü değiştirmeyi yasaklar, çünkü ilerleme verisi bozulur.
  Bu, uyumlu desenin bedelinin bir belgede kurala dönüşmüş hâlidir.
- **AI öğretmen** (sohbet, öğrenci hafızası, prompt'lar). Çekirdek aday. Müfredatı bağlam olarak okur.
  LLM sağlayıcısına karşı **ACL benzeri** bir sınır vardır: çeviri `ai` paketinde toplanmış, dış
  sınıflar ArchUnit ile o pakette tutulmuştur.
- **Ziyaretçi kimliği** (çerez, ilerleme kodu, 180 günlük temizlik). Ürettiği `kullanici_id` kavramı her
  tabloda ortak bir alan olarak yaşar. Bu bir **paylaşılan çekirdeğe** benzer: küçük (tek bir dize) ve
  değişmesi bütün tabloları etkiler.
- **Mülakat.** Site modunda kapalı, ayrı içerik ve tablo: **ayrı yollara yakın**. Ama tam ayrı değil:
  `SifirlamaService` onun tablosunu da siler.
- **MCP istemcisi** (yalnız yerelde). MCP sunucusu (`mcp/OgretmenMcpAraclari`) müfredat, kaynak ve
  ilerleme servislerini LLM'siz araçlar olarak yayımlanmış bir protokolle dışarıya açar. Bu, **açık sunucu servisi ve yayımlanmış dil** desenine örnektir: MCP herkesin
  bildiği bir dildir ve istemci başına ayrı çeviri yazılmaz.

**Bir dil çatışması.** "İlerleme" kelimesi bu kod tabanında iki ayrı şeye işaret ediyor. Müfredat ve
ilerleme tarafında **görev ilerlemesi** (hangi görev tamamlandı); ziyaretçi tarafında ise **ilerleme
kodu**, yani başka bir tarayıcıya taşınabilen ziyaretçi kimliğinin kendisi (`ZiyaretciController` ve
`IlerlemeKoduBulunamadiException` bunu "öneksiz çerez kimliği" olarak tanımlar). Kullanıcı açısından ad
anlamlıdır ("ilerlemeni taşı"), ama modelde bu bir kimlik kavramıdır. Bu, Fowler'ın polyseme örneklerine
benzeyen küçük, yerli bir örnektir. Bağlamlar paketlerde ayrılsaydı terim kendi bağlamının sözlüğünde açıklanırdı.

**Analizden çıkan karar soruları** (cevaplar ürün sahibinindir, bu metin karar vermez):
1. Bu kadar küçük, tek geliştiricili bir sistemde paketleri bağlama göre yeniden düzenlemek değer mi?
   Muhtemel cevap: henüz hayır. Katman kuralı ArchUnit ile korunuyor ve bağlamlar sınıf önekleriyle
   okunabiliyor. Tetikleyici koşul: ikinci bir geliştirici ya da ikinci bir ekip, ya da bir bağlamın ayrı
   dağıtılması ihtiyacı.
2. `SifirlamaService` bir bağlamlar arası işlemdir. Bugün tek transaction içinde ucuzdur. Bağlamlar
   ayrı servislere bölünseydi bu iş bir saga ya da olay tabanlı silme olurdu. Bu, "önce modüler monolit"
   kuralının somut gerekçesidir.
3. Müfredat görev sırasını değiştirmek isterse ne olur? Uyumlu ilişki bunu pahalı kılıyor. Görevlere
   kalıcı bir kimlik vermek (sıra yerine) bir ACL ya da yayımlanmış dil adımı olurdu.

### 10. ⚠️ ZORUNLU ŞERH: "AI sınırları sizin için çizer" ve "her bağlam bir mikroservis"
Bu konuda karşına çıkabilecek dört iddia var ve hiçbiri tam doğru değil.

**"Aracımız kod tabanınızdan sınırlı bağlamları otomatik çıkarır."** Kod analizi ve dil modelleri gerçekten
yardımcı olur: hangi sınıfların birlikte değiştiğini (git geçmişi), hangi tabloların birlikte okunduğunu,
hangi terimlerin nerede kullanıldığını gösterebilir. Ama bu **mevcut bağlaşımın** haritasıdır, olması
gereken sınırın değil. Büyük çamur topuna dönmüş bir sistemden çıkarılan "sınırlar", çamurun şeklini verir.
Fowler'ın hatırlattığı gibi sınırın baskın etkeni insan kültürüdür; Tune'un beş kriterinden
sosyopolitik ve iş değeri kriterleri kodda hiç yazmaz. Domain uzmanıyla konuşmadan (Domain Storytelling,
EventStorming) çizilen sınır bir tahmindir.

**"Her sınırlı bağlam bir mikroservis olmalı."** Khononov'un yazısı bu fikrin neden yanlış olduğunu
anlatıyor: bağlam bir üst sınırdır, bire bir eşleme değildir (§6). Bu iddiayı duyduğunda sor: servis
sayısının gerekçesi bağımsız ölçek ya da dağıtım ihtiyacı mı, yoksa çizilen kutu sayısı mı?

**"Bir ajan = bir sınırlı bağlam, böylece ajanlar kendiliğinden düzenli olur."** Fikir yararlıdır ve
Domain Storytelling metninin 2026 notunda kaynağıyla anlatılıyor. Ama "kendiliğinden" kelimesi yanlış.
Aynı notun uyarısı geçerli: ajanlar kendilerine çizilen sınırı aşar; sınır bir kez çizilip bırakılmaz,
test ve inceleme ile korunur. Ayrıca sınırlı bağlama dayanmayan bir ajan bölmesi sorunu yalnızca başka yere taşır: prompt
spagettisi ajanlar arası mesaj spagettisine döner.

**"Büyük bağlam penceresi sınır ihtiyacını ortadan kaldırır."** Pencere büyüdükçe ajanın tüm kod tabanını
"görebildiği" doğrudur. Ama görmek anlamak değildir: aynı kelimenin iki anlamı pencerede yan yana
durduğunda karışıklık azalmaz, artar. Sınırlı bağlam bir okuma kolaylığı değil, bir **anlam** sınırıdır.
Hafta 2'deki bağlam çürümesi (context rot) dersi de aynı yöne bakar: uzun metnin ortasındaki kural
fiilen görünmez olur.

Sonuç: AI, sınır **adaylarını** bulmayı hızlandırır ve sınırların korunmasını (test, inceleme, kapsamlı
spec) kolaylaştırır. Sınırı çizmek ise bir tasarım kararıdır: iş değeri, ekip yapısı ve dil hakkında
insanların verdiği bir karar.

### Bu programdaki ilgili kaynaklar
- [`domain-storytelling.md`](domain-storytelling.md): sınırları **bulmanın** tekniği; alt-domain
  göstergeleri, Conway yasası, Alphorn örneği ve 2026 notu (ajan sınırı, anlamsal kayma).
- [`mikroservis-monolit-hatalar.md`](mikroservis-monolit-hatalar.md): olgunluk ekseni, "önce modüler
  monolit", dağıtık monolit ve yanlış servis sınırları; §6'nın arka planı.
- [`hafta06-mimari-stiller-c4.md`](hafta06-mimari-stiller-c4.md): mimari stiller ve C4; bağlam haritası
  C4'ün sistem bağlamı diyagramına iyi bir başlangıç verir.
- [`hafta09-hexagonal-clean.md`](hafta09-hexagonal-clean.md): port, adaptör, bağımlılık kuralı ve sınırda
  eşleme; §7'nin karşılığı.
- [`api-sozlesme-once.md`](api-sozlesme-once.md): açık sunucu servisi ve yayımlanmış dilin sözleşme
  tarafı; sürümleme ve geriye uyumluluk.
- [`mcp-adapter.md`](mcp-adapter.md): MCP sunucusunun bu depodaki hikâyesi; yayımlanmış dil örneği.
- [`hafta05-nitelikler-modularlik.md`](hafta05-nitelikler-modularlik.md): bağlaşım ve uyum (cohesion);
  bağlam sınırının neden yüksek uyum, düşük bağlaşım hedeflediği.
- [`terim-sozlugu.md`](terim-sozlugu.md): programın Türkçe-İngilizce terim sözlüğü.
- Hafta 2 (*AGENTS.md ve kademeli açma*), Hafta 3 (*kapsam sınırı*) ve Hafta 4 (*ArchUnit*): §8'deki
  ajan uygulamalarının dayandığı haftalar.

## Öz-sınav (kendini test et)
1. Stratejik tasarımın sorduğu üç soruyu yaz ve her birinin cevabı olan aracı eşleştir. Evans'ın "tek
   birleşik model" hakkındaki tespiti neden stratejik tasarımın çıkış noktasıdır?
2. Her yerde geçerli dil neden "her yerde" değil de "bir sınırın içinde" geçerlidir? Dil kodda
   yaşamıyorsa ne olur?
3. Çekirdek, destekleyici ve jenerik alt-domain'i birer cümleyle tanımla. Klasik yatırım hatası nedir?
   Bir yetenek neden zamanla çekirdekten jeneriğe kayabilir?
4. Alt-domain ile sınırlı bağlam arasındaki fark nedir? Bire bir eşleşmedikleri bir örnek ver.
5. Fowler'a göre sınırı belirleyen baskın etken nedir? Fowler'ın "sayaç" örneği neyi gösterir?
6. Yukarı akış ve aşağı akış ne demektir? ddd-crew kopya kâğıdındaki üç ekip ilişkisini say.
7. Uyumlu ile yozlaşma önleyici katman arasında nasıl seçim yaparsın? Çekirdek alt-domain neden yukarı
   akışa uyumlu olmamalıdır?
8. Paylaşılan çekirdek neden en çok kötüye kullanılan desendir? Onu güvenli tutan iki koşul nedir?
9. Açık sunucu servisi ile yayımlanmış dil hangi durumda müşteri-tedarikçiden daha iyi bir seçimdir?
10. Khononov'un "bir mikroservis bir sınırlı bağlamdır, ama tersi doğru değildir" cümlesini açıkla.
    Sınırlı bağlam ile dağıtım birimi arasındaki dört eşlemeden hangisinden kaçınılır, neden?
11. Servis granülaritesinde sınırlı bağlam neyi belirler (tavan mı, taban mı)? Diğer sınırı ne belirler?
12. Bağlam haritasındaki ACL ve OHS/PL ilişkileri hexagonal mimaride neye karşılık gelir? "Katman bağlam
    değildir" cümlesini açıkla.
13. Sınırları açık bir kod tabanı bir AI ajanına hangi dört somut yarar sağlar?
14. SokratAI'da "ilerleme" kelimesinin iki anlamı nedir? İlerleme bağlamının müfredata uyumlu olmasının
    bedeli hangi belgede kurala dönüşmüştür?
15. **Şerh sorusu:** Bir satıcı "aracımız kod tabanınızdan sınırlı bağlamları otomatik çıkarır, her birini
    bir mikroservise ve bir ajana dönüştürür" diyor. Cümlenin üç parçasını ayrı ayrı nasıl
    değerlendirirsin?

### Cevap anahtarı (önce kendin cevapla, sonra bak)
1. Hangi dil nerede geçerli (sınırlı bağlam), yatırım nereye (alt-domain sınıflandırması), modeller nasıl
   ilişki kurar (bağlam haritası). Evans büyük bir sistemin modelini tamamen birleştirmenin ne
   uygulanabilir ne maliyet açısından mantıklı olduğunu söyler; bu yüzden birden çok model ve aralarında
   açık ilişkiler gerekir.
2. Aynı kelime farklı bağlamlarda farklı anlam taşır; dil yalnız kendi modelinin içinde tek anlamlıdır.
   Kodda yaşamayan dil yalnız toplantıda geçerlidir; kod ile konuşma ayrışır ve model sessizce çürür.
3. Çekirdek: rekabet avantajı, içeride ve en özenli. Destekleyici: işe özgü ama ayırt edici değil, sade
   model. Jenerik: herkeste aynı, satın al. Hata: en iyi ekibin jenerik parçayı yazması, çekirdeğin
   ihmal edilmesi. Piyasa bir yeteneği metalaştırınca (örneğin metin sınıflandırma) jenerik olur.
4. Alt-domain problem uzayında, sınırlı bağlam çözüm uzayındadır. Örnek: eski bir sistem birkaç
   alt-domain'i tek bağlamda tutar ya da büyük bir çekirdek alt-domain birkaç bağlama bölünür.
5. İnsan kültürü (dil ve ekip ayrışması). "Sayaç" aynı şirkette üç ayrı anlama geliyordu: konuşmada
   geçiştirilen fark, bilgisayarın kesin dünyasında geçiştirilemez.
6. Yukarı akışın değişikliği aşağı akışı etkiler, tersi değil. Karşılıklı bağımlı, yukarı/aşağı akış,
   serbest.
7. Güç dengesine ve yukarının modelinin seninkini ne kadar bozduğuna bakarsın. Model iyi ve uyumluysa
   uyumlu olmak ucuzdur; eski ya da çelişkiliyse ACL. Çekirdek başkasının dilinde yazılırsa rekabet avantajı
   yukarı akışın kararlarına bağlanır.
8. Kâğıt üzerinde tekrarsız ve çevirisiz görünür, pratikte ortak modül büyür ve iki bağlamı tek modele
   bağlar. Koşullar: küçük kalması ve değişikliğin iki tarafın açık onayını gerektirmesi (tek ekip sahibi
   olması da riski düşürür).
9. Çok sayıda aşağı akış olduğunda: her biriyle ayrı pazarlık yerine herkese tek, belgelenmiş protokol ve
   dil sunulur. Müşteri-tedarikçi tek ya da az sayıda tüketicide işler.
10. Mikroservis tutarlı tek bir model taşımalıdır, ama tutarlı bir model tek bir servis olmak zorunda
    değildir: modüler monolitin modülü ya da birkaç servise yayılmış tek model de olabilir. Kaçınılan:
    bir servisin iki bağlamı taşıması, çünkü terimler karışır ve bir bağlamın değişikliği ötekini kırar.
11. Tavanı: bir servis birden çok bağlamı kapsamamalı. Tabanı birleştirme kuvvetleri (transaction, sıkı
    iş akışı, paylaşılan veri) belirler.
12. ACL giden adaptördür (portu çekirdek tanımlar, adaptör çevirir); OHS/PL gelen adaptör ve dışa açık,
    sürümlenen sözleşmedir. Katman kuralı bir uygulamanın içinin düzenidir; bağlam o düzenin kaç kez
    kurulduğunu söyler.
13. Pencereye yüklenecek kod bellidir; terim karışıklığı azalır; bağlam başına talimat ve sözlük
    dosyası kademeli açmayı mümkün kılar; sınır mimari testle mühürlenir ve ajanın yazma kapsamı spec'te
    bağlamla sınırlanır.
14. Görev ilerlemesi (hangi görev tamamlandı) ve ilerleme kodu (taşınabilir ziyaretçi kimliği). Yazım
    kılavuzu görevlerin sayısını, sırasını ve türünü değiştirmeyi yasaklar, çünkü `gorev_ilerleme` görevi
    `(hafta, gun, gorev_index)` ile tanır.
15. "Otomatik çıkarır": mevcut bağlaşımın haritasını verir, olması gereken sınırı değil; kültür ve iş
    değeri kodda yazmaz. "Her biri bir mikroservis": bağlam bir tavandır, bire bir eşleme değil (Khononov).
    "Bir ajan": yararlı bir fikir, ama sınır kendiliğinden korunmaz; test ve inceleme gerekir.

## Kaynak ve lisans
Bu metin **özgün Türkçe çalışma metnidir, çeviri değildir.** Aşağıdaki kaynaklardan yararlanılarak
yazıldı; kısa alıntılar dışında metin kopyalanmadı. SokratAI analizi bu deponun 2026-12-02 durumuna
dayanır ve kodun bağlamlara göre düzenlendiğini iddia etmez.
- **Eric Evans, *Domain-Driven Design: Tackling Complexity in the Heart of Software*** (Addison-Wesley,
  2003): Bölüm IV "Strategic Design"; sınırlı bağlam, bağlam haritası, paylaşılan çekirdek,
  müşteri-tedarikçi, uyumlu, yozlaşma önleyici katman, ayrı yollar, açık sunucu servisi, yayımlanmış dil;
  "Distillation" bölümünde çekirdek domain ve jenerik alt-domain.
- **Eric Evans, *Domain-Driven Design Reference: Definitions and Pattern Summaries*** (Domain Language,
  2015; CC BY 4.0): desen tanımlarının kısa özeti, ortaklık deseni dahil.
- **Vaughn Vernon, *Implementing Domain-Driven Design*** (Addison-Wesley, 2013): Bölüm 2 (domain,
  alt-domain, sınırlı bağlam; destekleyici alt-domain), Bölüm 3 (bağlam haritası ve çizimi).
- **Vaughn Vernon, *Domain-Driven Design Distilled*** (Addison-Wesley, 2016): stratejik tasarımın kısa
  özeti.
- **ddd-crew, Context Mapping** (Kacper Gunia, Nick Tune ve katkıcılar):
  https://github.com/ddd-crew/context-mapping ; kopya kâğıdı, sekiz ilişki deseni (OHS ve PL ayrı
  sayılır) ve dokuzuncu olarak büyük çamur topu, üç ekip ilişkisi (2026-12-02'de okundu). Depo sayfası lisansı bir yerde CC BY-SA 4.0, başka bir yerde CC BY 4.0
  olarak gösteriyor; bu metin kopya kâğıdını kopyalamadı, yalnız desen adlarına ve tanımlarına atıf yaptı.
- **Martin Fowler, "BoundedContext"** (bliki, 15 Ocak 2014): https://martinfowler.com/bliki/BoundedContext.html ;
  Evans alıntısı, polyseme ve "sayaç" örneği, baskın etken olarak insan kültürü.
- **Vladik Khononov, "Bounded Contexts are NOT Microservices"** (21 Ocak 2018):
  https://vladikk.com/2018/01/21/bounded-contexts-vs-microservices/ ; §6'daki üç alıntı.
- **Bu programdaki kaynak:** [`domain-storytelling.md`](domain-storytelling.md) (Hofer ve Schwentner; Nick
  Tune'un beş kriteri, sınır göstergeleri ve 2026 notundaki ajan kaynakları oradan aktarıldı).
- **Bu depo (çalışılmış analiz):** `ARCHITECTURE.md`, `src/main/resources/schema.sql`
  (`gorev_ilerleme`, `mulakat_cevap`), `config/MulakatEtkin`, `config/KullaniciBaglami`,
  `ai/AiHataCevirici`, `service/SifirlamaService`, `web/ZiyaretciController`,
  `types/IlerlemeKoduBulunamadiException`, `src/test/java/.../MimariTestleri.java`,
  `docs/yazim-kilavuzu.md` §4, ADR-0011, ADR-0012, ADR-0018.
