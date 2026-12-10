---
baslik: "Monolit, Modüler Monolit, Mikroservis: Mimari Stillere Giriş"
yazar: "AI Öğretmen ek okuma metni: mimari stiller konusu"
tarih: "2026-12-03"
dil: "Türkçe kavram özeti (diyagramlı)"
etiketler: 6
kutuphane: mimari-stiller
---

### Bu metin ne anlatıyor?
Bir Java uygulaması büyüdükçe iki soru kaçınılmaz olur: kodu hangi parçalara bölmeli ve bu parçalar
nasıl çalıştırılmalı? Bu metin bu sorulara verilen üç yaygın cevabı **basit düzeyde** tanıtır:
**monolit** (monolith), **modüler monolit** (modular monolith) ve **mikroservis** (microservices).
Her biri için üç şeyi söyler: ne olduğu, ne zaman uyduğu ve hangi bedeli ödettiği. Sonra sık görülen
bir tuzağı (dağıtık monolit), kısa bir karar tablosunu ve bir stilden ötekine adım adım geçmenin yolunu
anlatır. Derin anlatım bu programın başka metinlerinde var; bu metin onlara açılan bir giriş kapısıdır.

## Neden bu özet
"Mikroservis mi, monolit mi?" tartışması çoğu zaman iki uçtan yapılır: biri monoliti eski ve hantal,
öteki mikroservisi gereksiz karmaşa sayar. İkisi de eksik. Stil bir moda değil, bir **ödünleşimdir**
(trade-off: bir şeyi kazanırken başka bir şeyden vazgeçmek). Bu metin o ödünleşimi kısa ve sade bir
haritayla verir; ayrıntı için seni doğru metne gönderir:

- Stillerin tam kataloğu ve puan kartları: Hafta 6, Gün 1 (*Stil kataloğu: monolitler*) ve Gün 2
  (*Stil kataloğu: dağıtık stiller*), ayrıca [hafta06-mimari-stiller-c4.md](hafta06-mimari-stiller-c4.md).
- Ne zaman bölmeli, en sık altı hata: [mikroservis-monolit-hatalar.md](mikroservis-monolit-hatalar.md).
- Modül sınırının neye göre çizileceği: [ddd-stratejik-tasarim.md](ddd-stratejik-tasarim.md).

Okuduktan sonra şu cümleyi kendi sistemin için kurabilmelisin: *"Sistemim şu stilde; şu ihtiyaç
kanıtlanırsa şu parçayı ayırırım."*

## Türkçe çalışma metni

### 1. Önce sorun: kodu nasıl bölüp nasıl çalıştıracaksın?
Küçük bir Spring Boot uygulamasında her şey bir arada durur ve bu sorun değildir. Uygulama büyüdükçe
iki ayrı baskı başlar. Birincisi **kod içi** baskıdır: sipariş kodu ödeme kodunun içine uzanır, bir
değişiklik beklenmedik bir yeri kırar. İkincisi **çalıştırma** baskısıdır: bir ekip günde birkaç kez
yayına çıkmak ister ama başka bir ekibin yarım işi yüzünden bekler.

Mimari stil bu iki baskıya verilen cevaptır. Şu iki soruyu birbirinden ayırmak işini çok kolaylaştırır:

1. **Kod nasıl bölünür?** Paketler, modüller, aralarındaki izinli bağımlılıklar. Hedef yüksek
   **uyum** (cohesion: bir parçanın içindekilerin aynı işe hizmet etmesi) ve düşük **bağlaşımdır**
   (coupling: birini değiştirince ötekinin de değişmek zorunda kalması).
2. **Kod nasıl çalıştırılır?** Kaç ayrı **dağıtım birimi** (deployment unit: tek seferde yayına alınan
   paket, Java'da çoğu zaman bir jar ya da bir Docker imajı) var ve bunlar birbirine nasıl ulaşıyor?

Üç stil bu iki soruya farklı cevap verir. Monolit ikisine de "tek parça" der. Modüler monolit birinci
soruya "sıkı bölünmüş", ikincisine "tek parça" der. Mikroservis ikisine de "ayrı ayrı" der.

### 2. Monolit: tek dağıtım birimi
**Sorun:** Yeni bir ürüne başlıyorsun; ne yapacağını, hangi parçaların önemli olacağını henüz tam
bilmiyorsun. En hızlı öğrenme yoluna ihtiyacın var.

**Nasıl çalışır:** Bütün kod tek projede derlenir, tek bir jar olur ve tek süreç olarak çalışır.
Modüller birbirini düz metot çağrısıyla çağırır. Veritabanı tektir; iki tabloyu tek bir `@Transactional`
metotta birlikte güncellersin ve ya ikisi de olur ya hiçbiri.

**Gündelik örnek:** Tek odalı bir atölye. Her alet elinin altında, kimseye haber vermeden işe
başlarsın. Ama atölye kalabalıklaştıkça aletler birbirine karışır.

**Ne zaman uyar:** Küçük ekip, yeni ürün, iş alanının (domain) sınırları henüz belirsiz. Martin Fowler
2015'teki "MonolithFirst" (önce monolit) yazısında şu gözlemi paylaşır: başarılı mikroservis
hikâyelerinin neredeyse hepsi, fazla büyüyüp sonradan bölünen bir monolitle başlamıştır. Fowler bunu
kesin bir kural olarak değil, tecrübeye dayalı bir öneri olarak sunar.

**Bedeli:** Sınırlar kendiliğinden durmaz. Hiçbir şey engellemezse kontrolcü (controller) doğrudan
repository'ye uzanır, modüller birbirinin iç sınıflarını kullanır ve birkaç yılda kod **büyük çamur
topuna** (big ball of mud: iç düzeni kalmamış kod yığını) döner. Ayrıca tek satırlık düzeltme bile bütün
uygulamanın yeniden dağıtılmasını gerektirir ve tek bir parçayı ayrı ölçekleyemezsin.

Dikkat: **monolit "kötü" demek değildir.** Monolit bir olgunluk seviyesi değil, bir dağıtım kararıdır.
Kötü olan, iç sınırları korunmayan monolittir.

### 3. Modüler monolit: tek dağıtım, korunan sınırlar
**Sorun:** Monolitin basitliğini kaybetmek istemiyorsun ama kodun çamur topuna dönmesinden de
korkuyorsun.

**Nasıl çalışır:** Uygulama hâlâ tek jar, tek süreç, çoğu zaman tek veritabanıdır. Fark içeridedir:
kod iş alanına göre modüllere bölünür (`siparis`, `odeme`, `stok`). Her modül dışarıya küçük bir arayüz
(API paketi) açar, geri kalanını gizler. Bir modül ötekinin yalnız bu arayüzünü kullanabilir. En önemli
kısım şu: bu kural yalnız belgede yazılı kalmaz, **bir test onu her derlemede kontrol eder.**

**Gündelik örnek:** Tek bina, ama her dairenin kendi kapısı ve kilidi var. Aynı çatıyı, aynı suyu
paylaşırlar; yine de komşu komşunun evine kapıdan girer, duvarı delerek değil.

**Java'da nasıl kurulur:** İki yaygın yol var.

- **Paketler + ArchUnit:** Modül sınırlarını paket adlarıyla çizer, ArchUnit testiyle (Java
  bağımlılıklarını JUnit testi olarak denetleyen kütüphane) "modül A, modül B'nin iç paketine
  bağımlı olamaz" kuralını yazarsın. Kural çiğnenirse `./mvnw verify` kırmızı yanar.
- **Spring Modulith:** Spring ekibinin modüler monolit projesi. Ana uygulama sınıfının paketindeki
  doğrudan alt paketleri birer **uygulama modülü** (application module) sayar. Bir test içinde
  `ApplicationModules.of(Uygulama.class).verify()` çağrısı modüller arasında döngü olmadığını ve hiçbir
  modülün başkasının iç (internal) paketlerine uzanmadığını denetler; ihlal varsa test başarısız olur.

**Gerçek dünyadan örnek:** Shopify'ın mühendislik blogunda 2019'da yayımlanan yazıya göre şirket, on
yılı aşkın süredir binden fazla geliştiricinin çalıştığı Ruby on Rails monolitini mikroservislere
bölmek yerine **modüler monolite** dönüştürmeyi seçti. Gerekçeleri: mikroservisin ayrı dağıtım hatları,
altyapı yükü, servisler arası ağ gecikmesi, gereken verinin her zaman elde olmaması ve büyük yeniden
düzenlemelerde değişikliği birkaç servis arasında eşgüdümlemek zorunda kalmak. Kodu iş alanına göre
bileşenlere ayırdılar ve bileşenler arası çağrıları izleyen Wedge adlı bir araç yazdılar. (Bu bir
şirketin kendi anlatımıdır; senin bağlamına aynen
uyacağının kanıtı değildir.)

**Bedeli:** Disiplin ister. Sınırı koruyan test yoksa modüler monolit sessizce sıradan monolite döner.
Modüller aynı süreçte çalıştığı için biri bellek sızdırırsa hepsi düşer ve tek bir modülü ayrı
ölçekleyemezsin. Yine de bu bedel çoğu ekip için mikroservisin bedelinden çok daha küçüktür; bu yüzden
[mikroservis-monolit-hatalar.md](mikroservis-monolit-hatalar.md) onu "neredeyse her yeni sistemin
varsayılanı" sayar.

### 4. Mikroservis: bağımsız dağıtım ve faturası
**Sorun:** Birçok ekip aynı uygulamaya çalışıyor. Her yayın günü hepsi birbirini bekliyor; bir
parçanın yükü ötekilerden çok fazla ve onu ayrı büyütmek istiyorsun.

**Nasıl çalışır:** James Lewis ve Martin Fowler'ın 2014'teki tanımına göre mikroservis stili, tek bir
uygulamayı **küçük servislerden oluşan bir takım** olarak geliştirmektir. Her servis kendi sürecinde
çalışır, ötekilerle hafif yollarla (çoğu zaman HTTP, bazen mesaj kuyruğu) konuşur ve bir iş yeteneği
(business capability) etrafında kurulur. Sam Newman'ın vurguladığı anahtar özellik **bağımsız
dağıtılabilirliktir** (independent deployability): bir servisi ötekilere dokunmadan yayına alabilmek.
Bunun önkoşulu, her servisin **kendi verisine** sahip olmasıdır; başka servisin tablosuna doğrudan
yazılmaz, onun API'si çağrılır.

**Gündelik örnek:** Ayrı binalarda çalışan şubeler. Her şube kendi saatinde açılır kapanır, kendi
kasasını tutar. Ama aralarındaki her iş artık telefonla ya da kuryeyle yürür; telefon meşgul olabilir,
kurye gecikebilir.

**Ne kazandırır:** Bağımsız dağıtım, servis başına ölçekleme, ekip özerkliği ve iyi kurulursa hata
yalıtımı (bir servis düşerken ötekiler ayakta kalır).

**Faturası (dört kalem):**

1. **Ağ:** Dün mikrosaniyelik bir metot çağrısı olan iş bugün milisaniyelik bir HTTP çağrısıdır ve
   başarısız olabilir. Her çağrıya zaman aşımı (timeout), yeniden deneme (retry) ve devre kesici
   (circuit breaker) düşünmek zorundasın.
2. **Dağıtık veri:** İki servisin verisini tek bir transaction (işlem bütünlüğü) içinde güncelleyemezsin.
   Yerine saga, telafi işlemi ve nihai tutarlılık (eventual consistency) gelir; bunlar
   [mikroservis-monolit-hatalar.md](mikroservis-monolit-hatalar.md) içinde anlatılıyor.
3. **İşletme:** Her servisin kendi dağıtım hattı, yapılandırması, sürümü ve sağlık kontrolü olur.
   Birinin bunları kurması ve gece arıza gelince bakması gerekir.
4. **Gözlemlenebilirlik** (observability: sistemin içinde ne olduğunu dışarıdan anlayabilmek): Bir istek
   beş servisten geçiyorsa hatayı bulmak için dağıtık iz sürme (distributed tracing) ve merkezi log
   toplamaya ihtiyacın vardır. Tek bir stack trace artık bütün hikâyeyi anlatmaz.

Aşağıdaki diyagram aynı uygulamayı üç stilde yan yana gösterir.

```svg
<svg viewBox="0 0 640 270" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Aynı uygulama üç stilde: solda monolit, tek dağıtım biriminde birbirine karışmış modüller ve tek veritabanı; ortada modüler monolit, tek dağıtım biriminde yalnız api üzerinden konuşan modüller; sağda mikroservis, ağ üzerinden konuşan ve her biri kendi veritabanına sahip üç servis">
  <defs>
    <marker id="ms-ok1" markerWidth="9" markerHeight="9" refX="6.5" refY="3" orient="auto"><path d="M0,0 L6.5,3 L0,6 Z" fill="#25804C"/></marker>
    <marker id="ms-ok2" markerWidth="9" markerHeight="9" refX="6.5" refY="3" orient="auto"><path d="M0,0 L6.5,3 L0,6 Z" fill="#186399"/></marker>
  </defs>
  <text x="320" y="24" text-anchor="middle" font-size="14" font-weight="700" fill="#1C3247" font-family="system-ui">Aynı uygulama, üç stil</text>
  <rect x="12" y="40" width="200" height="200" rx="10" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.5"/>
  <text x="112" y="60" text-anchor="middle" font-size="12.5" font-weight="700" fill="#C77A17" font-family="system-ui">Monolit</text>
  <text x="112" y="76" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">tek dağıtım birimi</text>
  <rect x="30" y="90" width="70" height="30" rx="6" fill="#ffffff" stroke="#C77A17" stroke-width="1.2"/>
  <text x="65" y="109" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">Sipariş</text>
  <rect x="124" y="90" width="70" height="30" rx="6" fill="#ffffff" stroke="#C77A17" stroke-width="1.2"/>
  <text x="159" y="109" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">Ödeme</text>
  <rect x="30" y="140" width="70" height="30" rx="6" fill="#ffffff" stroke="#C77A17" stroke-width="1.2"/>
  <text x="65" y="159" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">Stok</text>
  <rect x="124" y="140" width="70" height="30" rx="6" fill="#ffffff" stroke="#C77A17" stroke-width="1.2"/>
  <text x="159" y="159" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">Müşteri</text>
  <line x1="100" y1="105" x2="124" y2="105" stroke="#C77A17" stroke-width="1.2"/>
  <line x1="65" y1="120" x2="65" y2="140" stroke="#C77A17" stroke-width="1.2"/>
  <line x1="159" y1="120" x2="159" y2="140" stroke="#C77A17" stroke-width="1.2"/>
  <line x1="100" y1="155" x2="124" y2="155" stroke="#C77A17" stroke-width="1.2"/>
  <line x1="100" y1="120" x2="124" y2="140" stroke="#C77A17" stroke-width="1.2"/>
  <line x1="124" y1="120" x2="100" y2="140" stroke="#C77A17" stroke-width="1.2"/>
  <rect x="62" y="186" width="100" height="24" rx="6" fill="#ffffff" stroke="#C77A17" stroke-width="1.2"/>
  <text x="112" y="202" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">tek veritabanı</text>
  <line x1="65" y1="170" x2="90" y2="186" stroke="#C77A17" stroke-width="1"/>
  <line x1="159" y1="170" x2="134" y2="186" stroke="#C77A17" stroke-width="1"/>
  <text x="112" y="228" text-anchor="middle" font-size="10" fill="#C77A17" font-family="system-ui">her modül her yere uzanır</text>
  <rect x="220" y="40" width="200" height="200" rx="10" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
  <text x="320" y="60" text-anchor="middle" font-size="12.5" font-weight="700" fill="#25804C" font-family="system-ui">Modüler monolit</text>
  <text x="320" y="76" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">tek dağıtım birimi</text>
  <rect x="234" y="90" width="52" height="62" rx="6" fill="#ffffff" stroke="#25804C" stroke-width="2"/>
  <text x="260" y="112" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">Sipariş</text>
  <rect x="294" y="90" width="52" height="62" rx="6" fill="#ffffff" stroke="#25804C" stroke-width="2"/>
  <text x="320" y="112" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">Ödeme</text>
  <rect x="354" y="90" width="52" height="62" rx="6" fill="#ffffff" stroke="#25804C" stroke-width="2"/>
  <text x="380" y="112" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">Stok</text>
  <rect x="304" y="134" width="32" height="14" rx="3" fill="#E9F4EE" stroke="#25804C" stroke-width="1"/>
  <text x="320" y="145" text-anchor="middle" font-size="8.5" fill="#25804C" font-family="system-ui">api</text>
  <rect x="364" y="134" width="32" height="14" rx="3" fill="#E9F4EE" stroke="#25804C" stroke-width="1"/>
  <text x="380" y="145" text-anchor="middle" font-size="8.5" fill="#25804C" font-family="system-ui">api</text>
  <line x1="286" y1="120" x2="302" y2="138" stroke="#25804C" stroke-width="1.4" marker-end="url(#ms-ok1)"/>
  <line x1="346" y1="120" x2="362" y2="138" stroke="#25804C" stroke-width="1.4" marker-end="url(#ms-ok1)"/>
  <rect x="250" y="170" width="140" height="28" rx="6" fill="#ffffff" stroke="#25804C" stroke-width="1.2"/>
  <text x="320" y="188" text-anchor="middle" font-size="9" fill="#1C3247" font-family="system-ui">tek DB · ayrı tablolar</text>
  <text x="320" y="228" text-anchor="middle" font-size="10" fill="#25804C" font-family="system-ui">sınırı test korur (ArchUnit)</text>
  <rect x="428" y="40" width="200" height="200" rx="10" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
  <text x="528" y="60" text-anchor="middle" font-size="12.5" font-weight="700" fill="#186399" font-family="system-ui">Mikroservis</text>
  <text x="528" y="76" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">üç ayrı dağıtım birimi</text>
  <rect x="440" y="88" width="46" height="28" rx="6" fill="#ffffff" stroke="#186399" stroke-width="1.3"/>
  <text x="463" y="106" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">Sipariş</text>
  <rect x="505" y="88" width="46" height="28" rx="6" fill="#ffffff" stroke="#186399" stroke-width="1.3"/>
  <text x="528" y="106" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">Ödeme</text>
  <rect x="570" y="88" width="46" height="28" rx="6" fill="#ffffff" stroke="#186399" stroke-width="1.3"/>
  <text x="593" y="106" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">Stok</text>
  <line x1="486" y1="102" x2="503" y2="102" stroke="#186399" stroke-width="1.3" stroke-dasharray="3 2" marker-end="url(#ms-ok2)"/>
  <line x1="551" y1="102" x2="568" y2="102" stroke="#186399" stroke-width="1.3" stroke-dasharray="3 2" marker-end="url(#ms-ok2)"/>
  <rect x="444" y="146" width="38" height="22" rx="5" fill="#ffffff" stroke="#186399" stroke-width="1.1"/>
  <text x="463" y="161" text-anchor="middle" font-size="9" fill="#186399" font-family="system-ui">DB</text>
  <rect x="509" y="146" width="38" height="22" rx="5" fill="#ffffff" stroke="#186399" stroke-width="1.1"/>
  <text x="528" y="161" text-anchor="middle" font-size="9" fill="#186399" font-family="system-ui">DB</text>
  <rect x="574" y="146" width="38" height="22" rx="5" fill="#ffffff" stroke="#186399" stroke-width="1.1"/>
  <text x="593" y="161" text-anchor="middle" font-size="9" fill="#186399" font-family="system-ui">DB</text>
  <line x1="463" y1="116" x2="463" y2="146" stroke="#186399" stroke-width="1"/>
  <line x1="528" y1="116" x2="528" y2="146" stroke="#186399" stroke-width="1"/>
  <line x1="593" y1="116" x2="593" y2="146" stroke="#186399" stroke-width="1"/>
  <text x="528" y="192" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">kesikli ok: ağ çağrısı</text>
  <text x="528" y="206" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">her servisin kendi verisi</text>
  <text x="528" y="228" text-anchor="middle" font-size="10" fill="#186399" font-family="system-ui">bağımsız dağıtım, ağ bedeli</text>
  <text x="320" y="262" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">Soldan sağa: bağımsızlık artar, işletme ve tutarlılık yükü de artar.</text>
</svg>
```

### 5. Dağıtık monolit: iki dünyanın kötüsü
**Sorun:** Ekip mikroservise geçti ama hiçbir şey hızlanmadı; aksine her yayın daha da zorlaştı.

**Nasıl oluşur:** Servisler ayrı süreçlere bölünmüştür ama hâlâ birbirine sıkı bağlıdır. Aynı tablolara
yazarlar, ortak bir DTO kütüphanesini paylaşırlar, bir isteği karşılamak için zincir hâlinde birbirini
senkron çağırırlar. Sonuçta birini değiştirince ötekileri de değiştirmek ve **hepsini birlikte
dağıtmak** zorunda kalırsın. Elinde monolitin bütün bağımlılıkları kalır, üstüne ağın bütün faturası
eklenir. Buna **dağıtık monolit** (distributed monolith) denir.

**Gündelik örnek:** Şubeler ayrı binalara taşınmış ama hâlâ tek bir kasayı paylaşıyor. Her işlem için
kurye kasaya gidip geliyor; hiçbir şube ötekinden bağımsız açılamıyor.

**Basit bir test:** "Bu servisi yarın sabah, öteki servislere dokunmadan tek başına yayına alabilir
miyim?" Cevap çoğu zaman "hayır" ise elindeki şey mikroservis değil, dağıtık monolittir.
[ddd-stratejik-tasarim.md](ddd-stratejik-tasarim.md) dağıtık monolitin çoğu zaman yanlış çizilmiş bir sınırın
belirtisi olduğunu anlatır. O metnin bir uyarısı burada da geçerli: **sınırlı bağlam (bounded context)
otomatik olarak bir mikroservis değildir.** Sınırlı bağlam bir modelin geçerli olduğu alanı çizer ve bir
servisin olabileceği en büyük boyutu belirler; o bağlamın ayrı bir servis mi yoksa modüler monolitin bir
modülü mü olacağı ayrı bir karardır.

### 6. Hangisi ne zaman: karar tablosu
Aşağıdaki tablo kesin bir algoritma değil, tartışmayı başlatan bir kontrol listesidir. Satırlar beş
soruya dayanır: kaç ekip var, bağımsız dağıtım ne kadar gerekli, veri ayrılabiliyor mu, ekip dağıtık
bir sistemi işletebilecek olgunlukta mı ve bir parçanın ayrı ölçeklenmesi gerekiyor mu?

| Soru | Monolit | Modüler monolit | Mikroservis |
|---|---|---|---|
| Ekip yapısı | tek, küçük ekip | bir ya da birkaç ekip, tek depo | birden çok ekip, her biri kendi servisini baştan sona sahipleniyor |
| Bağımsız dağıtım ihtiyacı | yok | düşük: herkes aynı anda yayına çıkabiliyor | yüksek ve kanıtlanmış: ekipler birbirini bekleyerek gerçekten yavaşlıyor |
| Veri sınırları | belirsiz, hâlâ keşfediliyor | modül başına tablo sahipliği, tek veritabanı | net: her servis kendi verisine sahip, servisler arası tek transaction gerekmiyor |
| İşletme olgunluğu | tek uygulamayı izlemek yeter | tek uygulamayı izlemek yeter | otomatik dağıtım hatları, merkezi log, dağıtık iz sürme, nöbet düzeni hazır |
| Ayrı ölçekleme ihtiyacı | yok | yok ya da tüm uygulamayı çoğaltmak yetiyor | bir parçanın yükü ötekilerden çok farklı ve ayrı ölçeklemek ölçülebilir kazanç getiriyor |

Tabloyu okumanın kuralı basittir: **mikroservis sütununa geçmek için satırların çoğunda durumunun o
sütundaki tarife uyması gerekir; tek bir satırın uyması yetmez.** Hafta 6, Gün 1'deki puan kartının
sorusu burada da geçerli: "Bu stilin zayıf olduğu
yerler, benim umursadığım yerler mi?"

Aşağıdaki diyagram aynı kararı üç soruluk bir akış olarak gösterir.

```svg
<svg viewBox="0 0 640 352" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Karar akışı: varsayılan başlangıç modüler monolit; bir modülün kanıtlanmış ayrı ihtiyacı yoksa modüler monolitte kal; ekip servisi uçtan uca işletemiyorsa önce işletme olgunluğu; verisi ayrılamıyorsa ayırma, dağıtık monolit riski; üç cevap da evetse yalnız o modülü strangler fig ile servis olarak kes">
  <defs>
    <marker id="ms-ok3" markerWidth="9" markerHeight="9" refX="6.5" refY="3" orient="auto"><path d="M0,0 L6.5,3 L0,6 Z" fill="#5D7789"/></marker>
  </defs>
  <rect x="20" y="16" width="360" height="34" rx="10" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
  <text x="200" y="38" text-anchor="middle" font-size="11" font-weight="700" fill="#25804C" font-family="system-ui">Başlangıç: modüler monolit (ya da monolit)</text>
  <line x1="200" y1="50" x2="200" y2="74" stroke="#5D7789" stroke-width="1.5" marker-end="url(#ms-ok3)"/>
  <rect x="20" y="76" width="360" height="48" rx="10" fill="#ffffff" stroke="#1C3247" stroke-width="1.3"/>
  <text x="36" y="96" text-anchor="start" font-size="11" font-weight="700" fill="#1C3247" font-family="system-ui">1. Bir modülün kanıtlanmış ayrı ihtiyacı var mı?</text>
  <text x="36" y="114" text-anchor="start" font-size="9.5" fill="#5D7789" font-family="system-ui">ayrı ölçek, çok sık dağıtım ya da ayrı ekip</text>
  <line x1="380" y1="100" x2="418" y2="100" stroke="#5D7789" stroke-width="1.5" marker-end="url(#ms-ok3)"/>
  <text x="399" y="94" text-anchor="middle" font-size="9" fill="#5D7789" font-family="system-ui">hayır</text>
  <rect x="420" y="76" width="200" height="48" rx="10" fill="#E9F4EE" stroke="#25804C" stroke-width="1.3"/>
  <text x="520" y="96" text-anchor="middle" font-size="10.5" font-weight="700" fill="#25804C" font-family="system-ui">Modüler monolitte kal</text>
  <text x="520" y="113" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">sınırları testle koru</text>
  <line x1="200" y1="124" x2="200" y2="148" stroke="#5D7789" stroke-width="1.5" marker-end="url(#ms-ok3)"/>
  <text x="210" y="140" text-anchor="start" font-size="9" fill="#5D7789" font-family="system-ui">evet</text>
  <rect x="20" y="150" width="360" height="48" rx="10" fill="#ffffff" stroke="#1C3247" stroke-width="1.3"/>
  <text x="36" y="170" text-anchor="start" font-size="11" font-weight="700" fill="#1C3247" font-family="system-ui">2. Bir ekip o servisi uçtan uca işletebilir mi?</text>
  <text x="36" y="188" text-anchor="start" font-size="9.5" fill="#5D7789" font-family="system-ui">izleme, dağıtım hattı, nöbet, hata ayıklama</text>
  <line x1="380" y1="174" x2="418" y2="174" stroke="#5D7789" stroke-width="1.5" marker-end="url(#ms-ok3)"/>
  <text x="399" y="168" text-anchor="middle" font-size="9" fill="#5D7789" font-family="system-ui">hayır</text>
  <rect x="420" y="150" width="200" height="48" rx="10" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.3"/>
  <text x="520" y="170" text-anchor="middle" font-size="10.5" font-weight="700" fill="#C77A17" font-family="system-ui">Önce işletme olgunluğu</text>
  <text x="520" y="187" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">yoksa servis yük olur</text>
  <line x1="200" y1="198" x2="200" y2="222" stroke="#5D7789" stroke-width="1.5" marker-end="url(#ms-ok3)"/>
  <text x="210" y="214" text-anchor="start" font-size="9" fill="#5D7789" font-family="system-ui">evet</text>
  <rect x="20" y="224" width="360" height="48" rx="10" fill="#ffffff" stroke="#1C3247" stroke-width="1.3"/>
  <text x="36" y="244" text-anchor="start" font-size="11" font-weight="700" fill="#1C3247" font-family="system-ui">3. Verisi ayrılabiliyor mu?</text>
  <text x="36" y="262" text-anchor="start" font-size="9.5" fill="#5D7789" font-family="system-ui">ortak transaction ya da ortak tablo gerekmiyor</text>
  <line x1="380" y1="248" x2="418" y2="248" stroke="#5D7789" stroke-width="1.5" marker-end="url(#ms-ok3)"/>
  <text x="399" y="242" text-anchor="middle" font-size="9" fill="#5D7789" font-family="system-ui">hayır</text>
  <rect x="420" y="224" width="200" height="48" rx="10" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.3"/>
  <text x="520" y="244" text-anchor="middle" font-size="10.5" font-weight="700" fill="#C77A17" font-family="system-ui">Ayırma: dağıtık monolit</text>
  <text x="520" y="261" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">önce sınırı düzelt</text>
  <line x1="200" y1="272" x2="200" y2="296" stroke="#5D7789" stroke-width="1.5" marker-end="url(#ms-ok3)"/>
  <text x="210" y="288" text-anchor="start" font-size="9" fill="#5D7789" font-family="system-ui">evet</text>
  <rect x="20" y="298" width="360" height="44" rx="10" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
  <text x="200" y="317" text-anchor="middle" font-size="11" font-weight="700" fill="#186399" font-family="system-ui">Yalnız o modülü servis olarak kes</text>
  <text x="200" y="333" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">strangler fig: adım adım, geri dönülebilir</text>
</svg>
```

Akışın önemli bir ayrıntısı var: karar **bütün sistem için değil, tek bir modül için** verilir. "Sistemi
mikroservise taşıyalım" yerine "stok modülünü ayıralım, çünkü şu ölçülmüş ihtiyaç var" cümlesi kurulur.

### 7. Geçiş yolu: strangler fig
**Sorun:** Büyük bir monolitin bir parçasını ayırmak istiyorsun ama "her şeyi baştan yazalım" projeleri
çoğu zaman yıllarca sürer ve yarıda kalır.

**Nasıl çalışır:** Eski sistemin önüne bir **yönlendirici** (router ya da proxy: isteği alıp nereye
gideceğine karar veren ara katman) koyarsın. Başta bütün istekler eski koda gider. Sonra tek bir
yeteneği (örneğin stok) yeni bir serviste yazar ve yalnız o isteklerin yönünü yeni servise çevirirsin.
Bunu yetenek yetenek tekrarlarsın. Eski kod zamanla küçülür; bazen tamamen kalkar, bazen küçük bir
çekirdek olarak kalır. Her adım küçük ve geri alınabilirdir: sorun çıkarsa yönlendiriciyi eski hâline
getirirsin.

**Gündelik örnek ve adı:** Martin Fowler bu yaklaşıma, 2001'de Avustralya'nın Queensland eyaletindeki
yağmur ormanlarında gördüğü **boğucu incir** (strangler fig) ağacından esinlenerek ad verdi. Bu incir, başka bir ağacın kovuğunda filizlenir.
Bir yandan köklerini toprağa, bir yandan dallarını ışığa doğru uzatır; kendi başına yaşayabilir hâle
geldiğinde ev sahibi ağaç ölebilir. Fowler'ın yazısının ilk adı "Strangler Application" idi; "boğma"
çağrışımını yumuşatmak ve bitkiye göndermeyi geri getirmek için adını sonradan "Strangler Fig
Application" yaptı. Sam Newman'ın *Monolith to
Microservices* kitabı bu deseni ve benzer geçiş desenlerini ayrıntılı anlatır.

Geçişten önce bir şey daha: kesmeyi kolaylaştıran şey, modülün **önceden** sınırlı olmasıdır. Modüler
monolitte zaten API'si belli, tabloları ayrı bir modülü servise çıkarmak, çamur topundan bir parça
koparmaktan çok daha ucuzdur. Modüler monolitin bir faydası da budur: ileride kesebileceğin yerler
şimdiden çizilmiş olur.

```svg
<svg viewBox="0 0 640 262" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Strangler fig geçişi üç adımda: önce yönlendirici bütün istekleri monolite gönderir; sonra bir yetenek, stok, yeni servise taşınır ve yönlendirici o istekleri ona çevirir; sonunda yetenekler servislere geçmiş, eski monolitten küçük bir parça kalmıştır">
  <defs>
    <marker id="ms-ok4" markerWidth="9" markerHeight="9" refX="6.5" refY="3" orient="auto"><path d="M0,0 L6.5,3 L0,6 Z" fill="#5D7789"/></marker>
  </defs>
  <rect x="12" y="10" width="196" height="225" rx="10" fill="#F6F8FA" stroke="#5D7789" stroke-width="1.2"/>
  <text x="110" y="30" text-anchor="middle" font-size="12" font-weight="700" fill="#1C3247" font-family="system-ui">1. Başlangıç</text>
  <rect x="32" y="42" width="156" height="26" rx="6" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.2"/>
  <text x="110" y="59" text-anchor="middle" font-size="10" fill="#4F46E5" font-family="system-ui">yönlendirici (proxy)</text>
  <line x1="110" y1="68" x2="110" y2="88" stroke="#5D7789" stroke-width="1.4" marker-end="url(#ms-ok4)"/>
  <rect x="32" y="90" width="156" height="96" rx="8" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.4"/>
  <text x="110" y="142" text-anchor="middle" font-size="12" font-weight="700" fill="#C77A17" font-family="system-ui">Monolit</text>
  <text x="110" y="210" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">her istek eski koda gider</text>
  <rect x="222" y="10" width="196" height="225" rx="10" fill="#F6F8FA" stroke="#5D7789" stroke-width="1.2"/>
  <text x="320" y="30" text-anchor="middle" font-size="12" font-weight="700" fill="#1C3247" font-family="system-ui">2. İlk yetenek taşındı</text>
  <rect x="242" y="42" width="156" height="26" rx="6" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.2"/>
  <text x="320" y="59" text-anchor="middle" font-size="10" fill="#4F46E5" font-family="system-ui">yönlendirici (proxy)</text>
  <line x1="292" y1="68" x2="292" y2="88" stroke="#5D7789" stroke-width="1.4" marker-end="url(#ms-ok4)"/>
  <line x1="380" y1="68" x2="380" y2="88" stroke="#5D7789" stroke-width="1.4" marker-end="url(#ms-ok4)"/>
  <rect x="242" y="90" width="100" height="96" rx="8" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.4"/>
  <text x="292" y="142" text-anchor="middle" font-size="12" font-weight="700" fill="#C77A17" font-family="system-ui">Monolit</text>
  <rect x="352" y="90" width="56" height="44" rx="8" fill="#EAF1F7" stroke="#186399" stroke-width="1.4"/>
  <text x="380" y="109" text-anchor="middle" font-size="10" font-weight="700" fill="#186399" font-family="system-ui">Stok</text>
  <text x="380" y="124" text-anchor="middle" font-size="9" fill="#186399" font-family="system-ui">servisi</text>
  <text x="320" y="210" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">bir yetenek yeni serviste</text>
  <rect x="432" y="10" width="196" height="225" rx="10" fill="#F6F8FA" stroke="#5D7789" stroke-width="1.2"/>
  <text x="530" y="30" text-anchor="middle" font-size="12" font-weight="700" fill="#1C3247" font-family="system-ui">3. Eski kod küçüldü</text>
  <rect x="452" y="42" width="156" height="26" rx="6" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.2"/>
  <text x="530" y="59" text-anchor="middle" font-size="10" fill="#4F46E5" font-family="system-ui">yönlendirici (proxy)</text>
  <line x1="488" y1="68" x2="488" y2="88" stroke="#5D7789" stroke-width="1.4" marker-end="url(#ms-ok4)"/>
  <line x1="572" y1="68" x2="572" y2="88" stroke="#5D7789" stroke-width="1.4" marker-end="url(#ms-ok4)"/>
  <rect x="452" y="90" width="72" height="40" rx="8" fill="#EAF1F7" stroke="#186399" stroke-width="1.4"/>
  <text x="488" y="114" text-anchor="middle" font-size="10" font-weight="700" fill="#186399" font-family="system-ui">Stok</text>
  <rect x="536" y="90" width="72" height="40" rx="8" fill="#EAF1F7" stroke="#186399" stroke-width="1.4"/>
  <text x="572" y="114" text-anchor="middle" font-size="10" font-weight="700" fill="#186399" font-family="system-ui">Ödeme</text>
  <rect x="452" y="142" width="72" height="40" rx="8" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.4" stroke-dasharray="4 3"/>
  <text x="488" y="159" text-anchor="middle" font-size="9.5" fill="#C77A17" font-family="system-ui">kalan</text>
  <text x="488" y="172" text-anchor="middle" font-size="9.5" fill="#C77A17" font-family="system-ui">monolit</text>
  <rect x="536" y="142" width="72" height="40" rx="8" fill="#EAF1F7" stroke="#186399" stroke-width="1.4"/>
  <text x="572" y="166" text-anchor="middle" font-size="10" font-weight="700" fill="#186399" font-family="system-ui">Sipariş</text>
  <text x="530" y="210" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">eski kod küçüldü ya da bitti</text>
  <text x="320" y="254" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">Her adımda sistem çalışır; geri dönmek için yönlendiriciyi eski hâline getirirsin.</text>
</svg>
```

### 8. SokratAI nerede duruyor?
Bu programın kendi uygulaması iyi bir örnek, çünkü stil seçimi kodda ve testte görünüyor.

- **Tek dağıtım birimi.** SokratAI tek bir Spring Boot jar'ı olarak derlenir ve tek bir Docker imajı
  olarak çalışır. Canlıda Hostinger üzerindeki Dokploy bu tek konteyneri Traefik (TLS sonlandıran ters
  vekil sunucu) arkasında çalıştırır; yanında tek bir PostgreSQL veritabanı vardır (ADR-0018). Yani
  dağıtım açısından açıkça bir **monolittir**.
- **Testle korunan sınırlar.** Kod `types → config → repo → ai → service → web` yönünde katmanlara
  ayrılır. `MimariTestleri` sınıfındaki ArchUnit kuralları bu yönü her `./mvnw verify` çalışmasında
  denetler: `katman_kurali` katman yönünü, `dongusuz` paketler arası döngü olmamasını,
  `claude_yalniz_ai_paketinden` yapay zekâ kütüphanesinin yalnız `ai` paketinde kullanılmasını zorlar.
- **Dürüst etiket.** Buradaki modüller **teknik katmanlardır**, iş alanı modülleri değildir. Hafta 6,
  Gün 1'deki ders de projeye "Layered" (katmanlı) monolit der. Terimin yerleşik anlamıyla modüler monolit iş
  alanına göre bölünür (müfredat, ilerleme, sohbet gibi);
  [ddd-stratejik-tasarim.md](ddd-stratejik-tasarim.md) bu depo için aday bağlamları çıkarır ama kodun bu
  bağlamlara göre düzenlendiğini iddia etmez. En doğru tarif şu: **sınırları testle korunan katmanlı bir
  monolit; modüler monolite giden yolun yarısında.**
- **Neden mikroservis değil?** Hafta 6, Gün 2'deki hesap burada da geçerli: geliştirici tek kişi,
  trafik küçük bir eğitim sitesinin trafiği, bağımsız dağıtım ihtiyacı yok. Karar tablosunun hiçbir
  satırında durum mikroservis sütunundaki tarife uymuyor. Bölmek yalnız işletme yükünü artırırdı.

### 9. AI açısı: ajanlar net sınırı sever
Kod yazan bir yapay zekâ ajanı (agent) için mimari stilin doğrudan bir etkisi var. Ajan her işte kod
tabanının ancak bir kısmını bağlam penceresine (context window: modelin bir seferde görebildiği metin
miktarı) alabilir. Sınırları belirsiz bir monolitte ajanın küçük bir değişiklik için bile sistemin yarısını okuması
gerekir; ajan bir modülün kuralını yanlışlıkla ötekine de taşıyabilir. Sınırları net bir modüler monolitte ise ajana "yalnız
bu modül, yalnız bu API" diyebilirsin.

Pratikte üç alışkanlık işe yarar:

1. **Modül başına kısa talimat dosyası.** Kök dizindeki `AGENTS.md` bir içindekiler tablosudur;
   büyüyen bir kod tabanında her modülün kendi dizininde kısa bir talimat dosyası tutması yaygın bir
   uygulamadır: modülün dili, sahip olduğu tablolar, dışarıya açtığı API ve yasaklar. Ajan yalnız
   çalıştığı modülün dosyasını okur. Bu, [hafta02-repo-bilgi-sistemi.md](hafta02-repo-bilgi-sistemi.md)
   içindeki **kademeli açma** (progressive disclosure: bilgiyi gerektiği anda vermek) ilkesinin modül
   düzeyindeki hâlidir. SokratAI bugün tek bir kök `AGENTS.md` kullanıyor; bu boyutta bir depo için bu
   yeterli.
2. **Sınırı test korusun, ajan değil.** Ajan kuralı okur ama bazen uymaz. ArchUnit ya da Spring Modulith
   testi yanlış bir kısayolu anında kırmızı test olarak gösterir ve ajan hatasını kendisi düzeltir.
   [harness-engineering-openai.md](harness-engineering-openai.md) aynı fikri anlatır: OpenAI ekibi her
   iş alanını sabit katmanlara böler ve bağımlılık yönlerini otomatik kontrollerle zorlar.
3. **Ajanın yazma kapsamını modülle sınırla.** Görev tanımında "yalnız stok modülünde değişiklik yap"
   demek, hem incelemeyi kolaylaştırır hem de sınırın yanlış çizildiğini erken gösterir: bir görev sürekli
   iki modüle birden dokunuyorsa sınırı yeniden düşünmen gerekir.

Harness kavramının genel çerçevesi için: [hafta01-harness-temelleri.md](hafta01-harness-temelleri.md).

### 10. ⚠️ ZORUNLU ŞERH: "Mikroservis modern, monolit eski"
Konferans sunumlarında, iş ilanlarında ve bulut ya da araç satıcılarının pazarlama metinlerinde
mikroservis sık sık "modern mimari" diye sunulur; monolit ise "eski sistem" (legacy) ile aynı cümlede
geçer. Bu çerçeve üç yerde yanıltıcıdır.

**Bir: stil bir olgunluk seviyesi değildir.** Monolit, modüler monolit ve mikroservis bir merdivenin
basamakları değil, farklı ihtiyaçlara verilen farklı cevaplardır. Hafta 6'nın ana fikri budur: iyi ya da
kötü stil yoktur, senin niteliklerine uyan ya da uymayan stil vardır.

**İki: anlatılan başarı hikâyeleri seçilmiş hikâyelerdir.** Çok büyük şirketlerin mikroservis
hikâyeleri yüzlerce ekibin birbirini beklemesi sorununu çözer. Senin ekibin beş kişiyse bu sorun sende
yoktur. Fowler'ın "MonolithFirst" gözlemi de bu yöne bakar: Fowler, sıfırdan mikroservis
olarak kurulduğunu duyduğu sistemlerin neredeyse hepsinin ciddi sorun yaşadığını söyler. Bunun kesin bir kanıt değil, tecrübeden çıkan bir
eğilim olduğunu da açıkça belirtir; senin için doğru soru, mikroservisin çözdüğü sorunun sende olup
olmadığıdır.

**Üç: satıcının çıkarı vardır.** Daha çok servis, daha çok konteyner, daha çok izleme aracı ve daha çok
bulut faturası demektir. "Mikroservise geçin, ölçeklenin" cümlesini kuran şirket, çoğu zaman o geçişin
araçlarını da satar. Mikroservis ölçeği garanti etmez; parçaları ayrı ölçekleyebilme **imkânı** verir ve
bunun bedelini ağ, işletme ve tutarlılık olarak ödetir.

Bu şerhin tersi de yanlıştır: "mikroservis hiçbir zaman gerekmez" demek de bir slogandır. Birçok ekibin
birbirini beklediği, parçaların yükünün çok farklı olduğu ve işletme altyapısının hazır olduğu yerde
mikroservis doğru seçim olabilir. Ölçüt modernlik değil, **kanıtlanmış ihtiyaçtır.**

### Bu programdaki ilgili kaynaklar
- Hafta 6, Gün 1 (*Stil kataloğu: monolitler*): katmanlı monolit, modüler monolit, pipeline, microkernel
  ve puan kartı.
- Hafta 6, Gün 2 (*Stil kataloğu: dağıtık stiller*): servis tabanlı, mikroservis, olay güdümlü stil ve
  Conway yasası.
- [hafta06-mimari-stiller-c4.md](hafta06-mimari-stiller-c4.md): altı stilin ayrıntılı anlatımı ve C4 ile
  mimariyi diyagrama dökmek.
- [mikroservis-monolit-hatalar.md](mikroservis-monolit-hatalar.md): olgunluk ekseni, mikroservisin ne zaman
  gerçekten gerektiği, kullanılabilirlik çarpımı ve altı genel hata.
- [ddd-stratejik-tasarim.md](ddd-stratejik-tasarim.md): sınırlı bağlam, bağlam haritası ve "sınırlı bağlam
  bir mikroservis değildir".
- [hafta05-nitelikler-modularlik.md](hafta05-nitelikler-modularlik.md): uyum, bağlaşım ve modülerliğin
  ölçülmesi; uygunluk fonksiyonu (fitness function) olarak mimari testler.
- [hafta09-hexagonal-clean.md](hafta09-hexagonal-clean.md): tek bir modülün ya da servisin içini port ve
  adaptörlerle düzenlemek; ArchUnit ile bağımlılık kuralı.
- [hafta02-repo-bilgi-sistemi.md](hafta02-repo-bilgi-sistemi.md) ve
  [harness-engineering-openai.md](harness-engineering-openai.md): ajanlar için depo düzeni, kademeli açma
  ve kuralları otomatik kontrollerle zorlamak.

## Öz-sınav (kendini test et)
1. Mimari stil hangi iki ayrı soruya cevap verir? Monolit, modüler monolit ve mikroservis bu iki soruya
   nasıl cevap verir?
2. "Monolit kötüdür" cümlesindeki hata nedir? Monolitte asıl risk nedir?
3. Modüler monoliti sıradan monolitten ayıran şey nedir? Java'da bu farkı korumanın iki yolunu say.
4. Spring Modulith'in `verify()` çağrısı hangi iki kuralı denetler?
5. Mikroservisin anahtar özelliği nedir? Bu özelliğin veri açısından önkoşulu ne olmalıdır?
6. Mikroservisin faturasındaki dört kalemi say ve her biri için Java geliştiricisinin günlük işinde neyin
   değiştiğini bir cümleyle söyle.
7. Dağıtık monoliti tek bir soruyla nasıl teşhis edersin? Hangi üç neden onu doğurur?
8. Karar tablosunda mikroservis sütununa geçmek için neden tek bir satırın o sütundaki tarife uyması
   yetmez? Karar neden bütün sistem
   için değil, tek modül için verilir?
9. Strangler fig nasıl çalışır ve neden "her şeyi baştan yazalım" projesinden daha güvenlidir? Modüler
   monolit bu geçişi neden kolaylaştırır?
10. SokratAI'ın stilini dürüstçe nasıl tarif edersin? Neden "modüler monolit" demek tam doğru olmaz?

### Cevap anahtarı (önce kendin cevapla, sonra bak)
1. Kod nasıl bölünür ve kod nasıl çalıştırılır (kaç dağıtım birimi). Monolit: ikisine de tek parça.
   Modüler monolit: kod sıkı bölünmüş, çalıştırma tek parça. Mikroservis: ikisi de ayrı ayrı.
2. Monolit bir olgunluk seviyesi değil, bir dağıtım kararıdır ve yeni, küçük ekipli ürünler için çoğu
   zaman doğru başlangıçtır. Asıl risk iç sınırların korunmaması ve kodun büyük çamur topuna dönmesidir.
3. İş alanına göre çizilmiş modül sınırları ve bu sınırları denetleyen otomatik test. Yollar: paketler +
   ArchUnit kuralları, ya da Spring Modulith ve `ApplicationModules.of(...).verify()`.
4. Modüller arasında döngü olmamasını ve hiçbir modülün başka bir modülün iç (internal) paketine
   uzanmamasını (isteğe bağlı olarak da yalnız açıkça izin verilen modüllere bağımlılık olmasını).
5. Bağımsız dağıtılabilirlik: bir servisi ötekilere dokunmadan yayına alabilmek. Önkoşul: her servisin
   kendi verisine sahip olması; başka servisin verisine yalnız onun API'si üzerinden erişilmesi.
6. Ağ: metot çağrısı yerine başarısız olabilen HTTP çağrısı, zaman aşımı ve yeniden deneme yazmak.
   Dağıtık veri: tek `@Transactional` yerine saga ve telafi. İşletme: servis başına dağıtım hattı,
   yapılandırma ve nöbet. Gözlemlenebilirlik: tek stack trace yerine dağıtık iz sürme ve merkezi log.
7. "Bu servisi ötekilere dokunmadan tek başına yayına alabilir miyim?" Cevap çoğu zaman hayırsa dağıtık
   monolittir. Nedenler: paylaşılan tablolar, paylaşılan DTO kütüphanesi, uzun senkron çağrı zincirleri.
8. Mikroservisin faturası her durumda ödenir; kazanç ise ancak ekip yapısı, dağıtım ihtiyacı, veri
   sınırları ve işletme olgunluğu satırlarının çoğunda durum mikroservis sütunundaki tarife uyduğunda gelir. Ayrı ihtiyaç genelde tek bir parçada ortaya
   çıkar; bütün sistemi bölmek gereksiz faturayı her parçaya yayar.
9. Önüne bir yönlendirici konan eski sistemden yetenekler birer birer yeni servislere taşınır ve
   yönlendirici o istekleri yeni servise çevirir. Her adım küçüktür, sistem hep çalışır ve sorun çıkarsa
   yönlendirici geri alınır. Modüler monolitte API'si ve tabloları belli bir modülü kesmek, çamur topundan
   parça koparmaktan çok daha ucuzdur.
10. Tek jar ve tek Docker imajı olarak Dokploy'da çalışan, katman yönü ArchUnit ile korunan katmanlı bir
    monolit. Modülleri iş alanına göre değil teknik katmana göre bölündüğü için terimin yerleşik anlamıyla modüler
    monolit değildir; o yolun yarısındadır.

## Kaynak ve lisans
Bu metin **özgün Türkçe çalışma metnidir, çeviri değildir.** Aşağıdaki kaynaklardan yararlanılarak
yazıldı; kısa ifadeler dışında metin kopyalanmadı. SokratAI ile ilgili bilgiler bu deponun 2026-12-03
durumuna dayanır (`ARCHITECTURE.md`, `Dockerfile`, `src/test/java/tr/velzon/aiogretmen/MimariTestleri.java`,
ADR-0018).
- **Martin Fowler, "MonolithFirst"** (bliki, 3 Haziran 2015): https://martinfowler.com/bliki/MonolithFirst.html ;
  başarılı mikroservis hikâyelerinin çoğunun bir monolitle başladığı gözlemi ve bunun kesin değil, eğilim
  olarak sunulması.
- **James Lewis ve Martin Fowler, "Microservices: a definition of this new architectural term"**
  (25 Mart 2014): https://martinfowler.com/articles/microservices.html ; mikroservis stilinin tanımı ve
  dokuz ortak özellik (iş yeteneğine göre örgütlenme, merkezi olmayan veri yönetimi, hataya göre tasarım
  dahil).
- **Martin Fowler, "Strangler Fig Application"** (bliki, son hâli 22 Ağustos 2024):
  https://martinfowler.com/bliki/StranglerFigApplication.html ; boğucu incir benzetmesi ve adın
  "Strangler Application"dan değişmesi.
- **Sam Newman, *Monolith to Microservices: Evolutionary Patterns to Transform Your Monolith***
  (O'Reilly, 2019): strangler fig dahil geçiş desenleri, modüler monolitin meşru bir seçenek olması.
- **Sam Newman, *Building Microservices*, 2. baskı** (O'Reilly, 2021): bağımsız dağıtılabilirliğin
  mikroservisin anahtar özelliği olması, servis başına veri sahipliği.
- **Spring Modulith başvuru belgesi**, "Verifying Application Module Structure":
  https://docs.spring.io/spring-modulith/reference/verification.html (2026-12-03'te okundu);
  `ApplicationModules.of(...).verify()`, döngüsüzlük ve iç paket erişimi kuralları. Modüllerin ana paketin
  doğrudan alt paketleri olması için belgenin "Fundamentals" bölümü:
  https://docs.spring.io/spring-modulith/reference/fundamentals.html
- **Kirsten Westeinde, "Deconstructing the Monolith: Designing Software that Maximizes Developer
  Productivity"** (Shopify Engineering, 21 Şubat 2019):
  https://shopify.engineering/deconstructing-monolith-designing-software-maximizes-developer-productivity ;
  modüler monolit kararı ve gerekçeleri (2026-12-03'te okundu). Şirketin kendi anlatımıdır.
- **Bu programdaki kaynaklar:** yukarıdaki "Bu programdaki ilgili kaynaklar" listesi; özellikle
  [mikroservis-monolit-hatalar.md](mikroservis-monolit-hatalar.md) ve
  [ddd-stratejik-tasarim.md](ddd-stratejik-tasarim.md) (Khononov'un "Bounded Contexts are NOT
  Microservices" yazısı oradan aktarıldı).
