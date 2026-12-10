---
baslik: "Olay Akışı ve Kafka: Mesaj Kuyruğundan Farkı, Sıra ve Tüketiciler"
yazar: "AI Öğretmen ek okuma metni: veri ve dağıtık sistemler konusu"
tarih: "2026-12-03"
dil: "Türkçe kavram özeti (diyagramlı)"
etiketler: 6,11
kutuphane: veri-dagitik
---

### Bu metin ne anlatıyor?
Bir serviste bir şey olduğunda (bir sipariş oluştu, bir ödeme alındı) başka servislerin de bundan haberi
olması gerekir. En kolay yol karşı servisi doğrudan çağırmaktır, ama o servis o anda çökmüşse ya da yavaşsa
senin işin de takılır. Bu yüzden ekipler araya bir **mesaj aracısı** (message broker: mesajları alıp saklayan
ve dağıtan ayrı sunucu) koyar. Mesajı gönderen taraf (üretici) mesajı aracıya bırakır ve işine devam eder; mesajı alan taraf (tüketici) onu
kendi hızında alır.

Bu metin iki aracı ailesini karşılaştırıyor: **mesaj kuyruğu** (RabbitMQ gibi) ve **olay günlüğü** (Apache
Kafka gibi). Sonra Kafka'nın temel parçalarını (topic, partition, offset, tüketici grubu) ve Java
geliştiricisinin en çok yanıldığı dört konuyu anlatıyor: sıra, teslim garantisi, tüketici ayarları ve hata
yönetimi. Son bölümler şema değişikliği, adlandırma ve **Kafka'yı ne zaman kullanmaman gerektiği** üzerine.
SokratAI'ın neden bir aracıya ihtiyaç duymadığını da kodu okuyarak göreceğiz.

Hedef okur: Java ve Spring bilen, ama dağıtık sistemlerle (birden çok makinede birlikte çalışan programlar)
yeni tanışan geliştirici.

### Bu metinde geçen temel terimler
- **Üretici** (producer): mesajı aracıya yazan program.
- **Tüketici** (consumer): mesajı aracıdan okuyup işleyen program.
- **Olay** (event): geçmişte olmuş bir şeyin kaydı, örneğin "ödeme alındı". Komuttan farkı şudur: komut
  "bunu yap" der, olay "bu oldu" der.
- **Topic:** Kafka'da aynı türden olayların yazıldığı adlandırılmış akış. Türkçede de "topic" denir.
- **Partition:** bir topic'in sıralı alt parçası. Paralellik ve sıra bu parça üzerinden yönetilir.
- **Offset:** bir partition içindeki kaydın sıra numarası.
- **İdempotent:** aynı işlemi N kez yapmanın etkisi bir kez yapmanın etkisiyle aynıdır.

## Neden bu özet
[Hafta 6'nın mimari stiller metni](hafta06-mimari-stiller-c4.md) olay güdümlü (event-driven) stili bir
paragrafta anlattı: parçalar birbirini doğrudan çağırmaz, olay yazar; bedeli de "olayın iki kez gelmesi ve
sıranın bozulması normal kabul edilmeli" diye not edildi. Bu metin o cümlenin **neden** doğru olduğunu ve
Kafka'da bunun somut olarak nerede ortaya çıktığını gösteriyor.

[Hafta 11'in DDIA özeti](hafta11-ddia-veri-yogun.md) bölümleme (partitioning), replikasyon (replication) ve
değişiklik verisi yakalamayı (CDC) anlattı. Kafka'nın partition'ı bu bölümlemenin akış dünyasındaki
karşılığıdır; burada tekrar anlatılmıyor, yalnız Kafka'ya özgü sonuçlar ele alınıyor.
[Mikroservis hataları](mikroservis-monolit-hatalar.md) metni ise dağıtık veri tutarlılığını ve saga'yı
"bilinçli seç" diye bıraktı. Olayın veritabanıyla tutarlı yayımlanması (outbox), tüketicinin tekrar gelen
olayı ayıklaması (inbox) ve saga ayrıntısı [veri tutarlılığı ve idempotentlik](veri-tutarliligi-idempotency.md)
metninde; bu metin onlara yalnız bağlantı veriyor.

Üç diyagram fikri kısaca gösterir; ayrıntı metindedir.

## Türkçe çalışma metni

### 1. Sorun: haber vermek ile beklemek arasındaki fark
Bir e-ticaret uygulaması düşün. Ödeme alındığında üç şey olmalı: fatura kesilmeli, depo hazırlığa başlamalı,
müşteriye e-posta gitmeli. Ödeme servisi bu üç servisi sırayla HTTP ile çağırırsa üç sorun çıkar. Birincisi,
e-posta servisi yavaşsa ödeme isteği de yavaşlar. İkincisi, depo servisi o anda çökmüşse ödeme servisi ne
yapacağını bilmez: hata mı dönsün, sonra mı denesin? Üçüncüsü, yarın dördüncü bir servis (sadakat puanı)
eklenirse ödeme servisinin kodu yine değişir.

Bir mesaj aracısı bu üç sorunu şöyle çözer: ödeme servisi "ödeme alındı" olayını aracıya yazar ve
cevabı beklemeden devam eder. Fatura, depo ve e-posta servisleri olayı kendi hızlarında okur. Biri çökmüşse
olay aracıda bekler; ayağa kalkınca kaldığı yerden okur. Yeni bir servis eklemek, ödeme servisine
dokunmadan yeni bir okuyucu eklemektir.

Gündelik örnek: telefonla aramak ile mektup kutusuna not bırakmak. Aradığında karşı taraf açmazsa iş durur.
Not bıraktığında karşı taraf eve gelince okur; sen o sırada başka işe geçmişsindir. Bu "bırak ve devam et"
iletişiminin adı **asenkron mesajlaşma**dır (asynchronous messaging).

Bu kolaylığın bedeli de baştan bilinmeli. Ödeme servisi artık işin bitip bitmediğini anında bilmez: sistemin
parçaları bir süre farklı durum görür, sonunda aynı duruma gelir. Buna **nihai tutarlılık** (eventual
consistency) denir. Ayrıca bir olay iki kez gelebilir ve olaylar yazıldıkları sırayla işlenmeyebilir. Metnin
geri kalanı bu bedellerin nerede ve nasıl ortaya çıktığını anlatıyor.

### 2. Mesaj kuyruğu ile olay günlüğü: RabbitMQ ve Kafka
İki aracı ailesi "okunan mesaja ne olur?" sorusuna farklı cevap verir. Bu fark, hangisini seçeceğini de
belirler.

**Mesaj kuyruğu (message queue).** RabbitMQ'nun klasik kuyruğunda mesaj bir kuyruğa girer, tüketicilerden
**biri** alır, işler ve onay (acknowledgement, kısaca ack) gönderir. Onaylanan mesaj kuyruktan silinir. Aynı
kuyruğa beş tüketici bağlarsan mesajlar aralarında paylaştırılır; her mesajı yalnız biri işler. Bu desenin
adı **yarışan tüketiciler**dir (competing consumers). Gündelik karşılığı bir bankadaki sıra numarasıdır: sıradaki
müşteriyi boş olan gişe alır, işi bitince müşteri sıradan çıkar. Kuyruk "yapılacak işleri dağıt" için
biçilmiş kaftandır: resim küçültme, e-posta gönderme, rapor üretme.

Aynı mesajı birden çok servis isterse RabbitMQ'da her servis için ayrı bir kuyruk kurulur ve mesaj bir
**exchange** (mesajı kurallara göre kuyruklara dağıtan yönlendirici) üzerinden hepsine kopyalanır. Her kuyruk
yine kendi mesajını tüketip siler.

**Olay günlüğü (log).** Kafka'da mesaj bir dosyanın sonuna eklenir ve okunduğunda **silinmez**. Silinme
zamanı okunmaya değil, **saklama süresine** (retention) bağlıdır: Kafka'nın varsayılanı yedi gündür
(`log.retention.hours=168`), ama topic bazında süreye ya da boyuta göre değiştirilebilir. Her okuyucu grubu
dosyada nerede kaldığını kendisi tutar: bu konum numarasına **offset** denir. Fatura servisi offset 1.200'de,
rapor servisi offset 900'de olabilir; birbirlerini etkilemezler.

Gündelik karşılığı bir gemi seyir defteridir: kaptan her olayı sona yazar, sayfa koparılmaz. Denetçi de, yeni
gelen ikinci kaptan da defteri istediği sayfadan okumaya başlayabilir.

Bu tasarımın iki sonucu vardır:

- **Yeniden oynatma (replay):** Bir tüketicinin hatalı çalıştığını fark ettin. Kodu düzeltip offset'i geriye
  sararsın ve aynı olayları yeniden işletirsin. Kuyrukta bu mümkün değildir, çünkü onaylanan mesaj gitmiştir.
- **Yeni okuyucu geçmişi görür:** Bugün eklenen bir analitik servisi, saklama süresi içindeki bütün olayları
  baştan okuyabilir.

Kleppmann DDIA'nın 11. bölümünde bu iki aileyi "AMQP/JMS tarzı aracı" ve "günlük tabanlı aracı" (log-based
message broker) diye ayırır ve şu ölçütü verir: mesaj işlemesi pahalıysa, işi mesaj başına paralelleştirmek
istiyorsan ve sıra önemli değilse kuyruk tarzı uygundur; mesaj hacmi yüksekse, her mesajın işlenmesi hızlıysa
ve sıra önemliyse günlük tarzı iyi çalışır.

Sınırlar bulanıklaşıyor, bunu da bil. RabbitMQ, 3.9 sürümüyle **Streams** adında günlük tarzı, yeniden okunabilen bir
yapı ekledi. Kafka tarafında da kuyruk tarzı okuma için **share group** (KIP-932, "Queues for Kafka") Kafka
4.0'da erken erişim olarak geldi ve Kafka 4.2'de üretimde kullanıma hazır ilan edildi. Yani soru artık "hangi ürün?" değil, "bu iş için kuyruk mu, günlük mü?"
sorusudur.

## Diyagram 1: Kuyruk ile günlük
Solda kuyruk: her mesajı tek tüketici alır, onaylanan mesaj silinir. Sağda günlük: kayıtlar yalnız sona
eklenir, her grup kendi offset'ini tutar.

```svg
<svg viewBox="0 0 640 340" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Solda mesaj kuyruğu: üretici mesajları kuyruğa koyar, iki tüketici mesajları paylaşır ve onaylanan mesaj silinir. Sağda olay günlüğü: kayıtlar sona eklenir, iki tüketici grubu farklı offsetlerden okur ve kayıt silinmez">
  <defs>
    <marker id="ok-d1a" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#C77A17"/></marker>
    <marker id="ok-d1b" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#186399"/></marker>
  </defs>
  <text x="320" y="24" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">Kuyruk ile günlük: okunan mesaja ne olur?</text>
  <text x="320" y="44" text-anchor="middle" font-size="11.5" fill="#5D7789" font-family="system-ui">Aynı üretici, iki farklı saklama modeli</text>
  <rect x="12" y="58" width="300" height="236" rx="10" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.5"/>
  <text x="162" y="80" text-anchor="middle" font-size="13" font-weight="700" fill="#C77A17" font-family="system-ui">Mesaj kuyruğu (RabbitMQ)</text>
  <rect x="112" y="94" width="100" height="30" rx="6" fill="#FFFFFF" stroke="#C77A17" stroke-width="1.2"/>
  <text x="162" y="113" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">Üretici</text>
  <line x1="162" y1="124" x2="162" y2="144" stroke="#C77A17" stroke-width="1.5" marker-end="url(#ok-d1a)"/>
  <rect x="80" y="148" width="164" height="34" rx="6" fill="#FFFFFF" stroke="#C77A17" stroke-width="1.2"/>
  <rect x="90" y="154" width="40" height="22" rx="4" fill="#FBF0DE" stroke="#C77A17" stroke-width="1"/>
  <rect x="142" y="154" width="40" height="22" rx="4" fill="#FBF0DE" stroke="#C77A17" stroke-width="1"/>
  <rect x="194" y="154" width="40" height="22" rx="4" fill="#FBF0DE" stroke="#C77A17" stroke-width="1"/>
  <text x="110" y="169" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">m3</text>
  <text x="162" y="169" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">m2</text>
  <text x="214" y="169" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">m1</text>
  <line x1="130" y1="182" x2="98" y2="212" stroke="#C77A17" stroke-width="1.5" marker-end="url(#ok-d1a)"/>
  <line x1="194" y1="182" x2="226" y2="212" stroke="#C77A17" stroke-width="1.5" marker-end="url(#ok-d1a)"/>
  <rect x="30" y="216" width="124" height="30" rx="6" fill="#FFFFFF" stroke="#C77A17" stroke-width="1.2"/>
  <text x="92" y="235" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">Tüketici A: m1</text>
  <rect x="170" y="216" width="124" height="30" rx="6" fill="#FFFFFF" stroke="#C77A17" stroke-width="1.2"/>
  <text x="232" y="235" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">Tüketici B: m2</text>
  <text x="162" y="266" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">Her mesajı tek tüketici alır.</text>
  <text x="162" y="283" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">Onaylanan (ack) mesaj silinir.</text>
  <rect x="328" y="58" width="300" height="236" rx="10" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
  <text x="478" y="80" text-anchor="middle" font-size="13" font-weight="700" fill="#186399" font-family="system-ui">Olay günlüğü (Kafka)</text>
  <text x="440" y="113" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">yalnız sona eklenir</text>
  <rect x="528" y="94" width="88" height="30" rx="6" fill="#FFFFFF" stroke="#186399" stroke-width="1.2"/>
  <text x="572" y="113" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">Üretici</text>
  <line x1="598" y1="124" x2="598" y2="144" stroke="#186399" stroke-width="1.5" marker-end="url(#ok-d1b)"/>
  <rect x="340" y="148" width="36" height="34" rx="4" fill="#FFFFFF" stroke="#186399" stroke-width="1"/>
  <rect x="380" y="148" width="36" height="34" rx="4" fill="#FFFFFF" stroke="#186399" stroke-width="1"/>
  <rect x="420" y="148" width="36" height="34" rx="4" fill="#FFFFFF" stroke="#186399" stroke-width="1"/>
  <rect x="460" y="148" width="36" height="34" rx="4" fill="#FFFFFF" stroke="#186399" stroke-width="1"/>
  <rect x="500" y="148" width="36" height="34" rx="4" fill="#FFFFFF" stroke="#186399" stroke-width="1"/>
  <rect x="540" y="148" width="36" height="34" rx="4" fill="#FFFFFF" stroke="#186399" stroke-width="1"/>
  <rect x="580" y="148" width="36" height="34" rx="4" fill="#D9E8F4" stroke="#186399" stroke-width="1.5"/>
  <text x="358" y="169" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">0</text>
  <text x="398" y="169" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">1</text>
  <text x="438" y="169" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">2</text>
  <text x="478" y="169" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">3</text>
  <text x="518" y="169" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">4</text>
  <text x="558" y="169" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">5</text>
  <text x="598" y="169" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">6</text>
  <line x1="405" y1="214" x2="434" y2="186" stroke="#186399" stroke-width="1.5" marker-end="url(#ok-d1b)"/>
  <line x1="551" y1="214" x2="557" y2="186" stroke="#186399" stroke-width="1.5" marker-end="url(#ok-d1b)"/>
  <rect x="340" y="216" width="130" height="30" rx="6" fill="#FFFFFF" stroke="#186399" stroke-width="1.2"/>
  <text x="405" y="235" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">Grup A: offset 2</text>
  <rect x="486" y="216" width="130" height="30" rx="6" fill="#FFFFFF" stroke="#186399" stroke-width="1.2"/>
  <text x="551" y="235" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">Grup B: offset 5</text>
  <text x="478" y="266" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">Okunan kayıt silinmez; her grup</text>
  <text x="478" y="283" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">kendi offset'ini tutar, geri sarabilir.</text>
  <text x="320" y="320" text-anchor="middle" font-size="11" fill="#5D7789" font-family="system-ui">Kuyruk: işi dağıtır. Günlük: kalıcı ve yeniden okunabilir olay geçmişi tutar.</text>
</svg>
```

### 3. Topic, partition ve offset
Kafka'da olaylar **topic** adı verilen adlandırılmış akışlara yazılır: `odeme.alindi.v1` gibi. Tek bir topic
tek bir dosya olsaydı iki sorun çıkardı: dosya tek makinenin diskine sığmak zorunda kalırdı ve onu aynı anda
yalnız bir okuyucu sırayla işleyebilirdi. Kafka bu yüzden her topic'i **partition** adı verilen parçalara
böler. Her partition kendi başına sıralı, yalnız sona eklenen bir günlüktür ve kümedeki farklı sunuculara
(broker) dağıtılabilir. Partition'ların başka sunuculara kopyalanması, yani replikasyon, bir sunucu
çöktüğünde verinin kaybolmamasını sağlar; mantığı [Hafta 11 özetinde](hafta11-ddia-veri-yogun.md) anlatılan
lider ve takipçi modelinin aynısıdır.

**Offset** bir partition içindeki kaydın sıra numarasıdır. Önemli bir ayrıntı: offset partition'a özgüdür.
"Offset 42" tek başına bir şey söylemez; "`odeme.alindi.v1` topic'inin 3 numaralı partition'ında offset 42"
bir kaydı tam olarak gösterir.

Üretici bir kaydı yazarken hangi partition'a gideceğine **anahtar** (key) karar verir. Kafka'nın varsayılan
partition seçicisi anahtarın hash'ini (özet değerini) alır ve partition sayısına göre bir partition seçer.
Sonuç: **aynı anahtar her zaman aynı partition'a gider** (partition sayısı değişmediği sürece). Anahtarsız
kayıtlar ise partition'lara yük dengesi gözetilerek dağıtılır; hangisine gideceklerine güvenemezsin.

Gündelik örnek: bir kargo şirketinin ayrım merkezi. Paketler posta koduna göre bantlara ayrılır. Aynı posta
koduna giden paketler hep aynı bantta ve geldikleri sırayla ilerler. Bantlar paralel çalışır, ama iki bant
arasında "hangisi önce geldi" sorusunun anlamı yoktur.

### 4. Tüketici grupları ve yeniden dengeleme (rebalance)
Bir topic'i paralel okumak istiyorsan aynı programın birden çok kopyasını (pod: Kubernetes'te çalışan bir
uygulama kopyası) çalıştırırsın. Kafka bu
kopyaları bir **tüketici grubu** (consumer group) altında toplar. Kural basittir: grup içinde **her partition'ı
aynı anda tek bir tüketici okur**. Bir tüketici birden çok partition okuyabilir, ama bir partition iki
tüketiciye bölünmez.

Bu kuralın üç sonucu var:

1. **Paralelliğin tavanı partition sayısıdır.** Altı partition'lı bir topic için yedinci pod'u açarsan o pod boş
   oturur. Partition sayısını baştan biraz geniş seçmek bu yüzden yaygındır.
2. **Farklı gruplar birbirini etkilemez.** Fatura servisi ile rapor servisi ayrı gruplardır; ikisi de bütün
   olayları alır. RabbitMQ'da bunun için ayrı kuyruk gerekiyordu; Kafka'da yeni bir grup adı yeter.
3. **Grup üyeliği değişince partition'lar yeniden dağıtılır.** Bir pod eklendiğinde, kapandığında ya da
   "öldü" sayıldığında grup **yeniden dengeleme** (rebalance) yapar.

Yeniden dengeleme masum görünür, ama üretimde en sık şikâyet edilen davranışlardan biridir. Klasik
protokolün varsayılan "eager" (hepsini bırak) dengelemesinde, dengeleme sırasında grubun bütün tüketicileri partition'larını bırakır ve yeni dağıtım
gelene kadar o grupta hiçbir şey işlenmez. Bunu yumuşatmak için üç araç var:

- **Kademeli dengeleme** (cooperative rebalancing, `CooperativeStickyAssignor`): yalnız yer değiştirmesi
  gereken partition'lar bırakılır, diğerleri işlenmeye devam eder.
- **Statik üyelik** (static membership, `group.instance.id`): yeniden başlayan pod kısa süre içinde aynı
  kimlikle dönerse dengeleme hiç tetiklenmez. Kubernetes'te sık yeniden başlatılan pod'lar için faydalıdır.
- **Yeni grup protokolü** (KIP-848; KIP, Kafka'da her büyük değişikliğin numaralı tasarım önerisidir): dağıtım kararını istemciden alıp sunucuya taşır ve dengelemeyi
  kademeli yapar. Kafka 4.0'da genel kullanıma açıldı; Java istemcisinde `group.protocol=consumer` ile seçilir.

Rebalance'ı **en çok neyin tetiklediği** §7'de anlatılıyor: çoğu zaman sebep ağ değil, senin kodunun yavaşlığıdır.

### 5. Sıra: yalnız bir partition içinde
Kafka'nın sıra garantisi tek cümledir: **bir partition içindeki kayıtlar yazıldıkları sırayla okunur.** Topic
genelinde, partition'lar arasında bir sıra garantisi yoktur.

Bunun pratik anlamı şu: sırası önemli olan olayları **aynı anahtarla** yazarsın. Bir siparişin "oluşturuldu",
"ödendi", "kargolandı" olaylarını sipariş numarasıyla anahtarlarsan üçü de aynı partition'a düşer ve o
partition'ı okuyan tek tüketici onları doğru sırayla görür. Sipariş 7 ile sipariş 42'nin olayları farklı
partition'larda olabilir ve aralarında sıra yoktur, ama buna genellikle ihtiyacın da yoktur. İhtiyacın olan
**varlık başına sıra**dır (per-entity order). DDD dilinde varlık çoğu zaman bir **aggregate**'tir (birlikte
tutarlı tutulan nesne kümesi): anahtar olarak aggregate kimliğini seçmek bu yüzden varsayılan doğru cevaptır.

Anahtar seçimi iki şeyi birden belirler: sırayı ve yük dağılımını. Çok kaba bir anahtar seçersen (örneğin
ülke kodu) bütün Türkiye siparişleri tek partition'a yığılır. Bu, Hafta 11 özetindeki **sıcak nokta** (hot spot)
sorununun aynısıdır. Çok ince bir anahtar seçersen (örneğin rastgele UUID) yük dağılır ama varlık başına sıra
kaybolur.

#### Sıra hangi durumlarda sessizce bozulur?
"Anahtarı verdim, sıra garanti" demek yetmez. Sıra şu durumlarda bozulur ve hiçbiri hata mesajı vermez:

- **Partition sayısını artırmak.** Varsayılan seçici "hash mod partition sayısı" mantığıyla çalışır. Partition
  sayısı 6'dan 12'ye çıkınca aynı anahtar başka partition'a düşebilir. Geçiş anında sipariş 42'nin eski
  olayları eski partition'da, yenileri yeni partition'da durur ve iki farklı pod onları aynı anda işleyebilir.
- **Anahtarı unutmak ya da değiştirmek.** Bir geliştirici ya da ajan "anahtar ne işe yarıyor ki" diye `null`
  verirse olaylar partition'lara dağılır.
- **Tüketicide paralel işleme.** Dinleyici (listener: Kafka'dan gelen kaydı işleyen metot, Spring'de
  `@KafkaListener`) metodunda kaydı bir iş parçacığı havuzuna (`@Async`, `CompletableFuture`)
  verirsen Kafka'nın sıraladığı kayıtları kendi kodun karıştırır.
- **Bloklamayan yeniden deneme.** Başarısız olayı ayrı bir retry topic'ine taşıyıp sonrakine geçersen, sonraki
  olay öncekinden önce işlenir (§8).
- **Üretici tarafında yeniden gönderim.** İdempotent üretici kapalıyken ve bağlantı başına birden çok istek
  havadayken (`max.in.flight.requests.per.connection` > 1) başarısız bir gönderimin tekrarı sonrakinin arkasına
  düşebilir. İdempotent üretici Kafka 3.2'den beri (3.0.1 ve 3.1.1 yamalarında da) varsayılan olarak açıktır ve bu
  durumu önler. Ama `acks=1` gibi çelişen bir ayar verirsen sessizce kapanır; onu kapatma, çelişen ayar da verme.

#### Global sıraya dayanan tüketici tasarlama
Bütün olayların tek bir sırayla işlenmesi gerekiyorsa topic'i tek partition'lı yaparsın; o zaman da tek
tüketici çalışır ve ölçekleme biter. Gerçek sistemlerde bunun yerine tüketici **sıra bozulmasına dayanıklı**
yazılır. Üç yaygın yol:

- Olaya bir **sürüm numarası** ya da varlık başına sıra numarası koy; tüketici elindekinden eski sürümlü olayı
  atlar.
- Tüketiciyi bir **durum makinesi** gibi yaz: "kargolandı" olayı, sipariş henüz "ödendi" durumunda değilse ya
  bekletilir ya da reddedilir.
- Olayı küçük bir "bu oldu" bildirimi gibi değil, varlığın **son halini** taşıyan bir kayıt gibi tasarla
  (event-carried state transfer). Son hal geldiyse arada kaybolan ara adımların önemi azalır.

Gündelik karşılık: bir kargo takip sayfası "teslim edildi" bilgisini "dağıtıma çıktı" bilgisinden önce
alırsa, akıllı bir sayfa "teslim edildi"yi göstermeye devam eder ve geç gelen eski bilgiyi yok sayar.

## Diyagram 2: Anahtar, partition ve tüketici grubu
Üretici olayları sipariş numarasıyla anahtarlar. Aynı numaranın olayları aynı partition'a düşer ve sırası
korunur. Grupta bir partition'ı tek pod okur.

```svg
<svg viewBox="0 0 640 380" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Üretici olayları sipariş numarasıyla anahtarlar; anahtarın hash değeri partition seçer; sipariş 42'nin üç olayı aynı partition'da sırayla durur; tüketici grubunda pod 1 iki partition, pod 2 bir partition okur; partitionlar arasında sıra garantisi yoktur">
  <defs>
    <marker id="ok-d2a" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#186399"/></marker>
  </defs>
  <text x="320" y="24" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">Anahtar aynıysa partition aynı, sıra korunur</text>
  <text x="320" y="44" text-anchor="middle" font-size="11.5" fill="#5D7789" font-family="system-ui">Topic: siparis.durum.v1 · 3 partition · anahtar: sipariş no</text>
  <rect x="12" y="62" width="170" height="150" rx="8" fill="#FFFFFF" stroke="#186399" stroke-width="1.5"/>
  <text x="97" y="82" text-anchor="middle" font-size="12" font-weight="700" fill="#186399" font-family="system-ui">Üretici</text>
  <text x="24" y="104" font-size="10.5" fill="#1C3247" font-family="system-ui">42: oluşturuldu</text>
  <text x="24" y="124" font-size="10.5" fill="#1C3247" font-family="system-ui">7: oluşturuldu</text>
  <text x="24" y="144" font-size="10.5" fill="#1C3247" font-family="system-ui">42: ödendi</text>
  <text x="24" y="164" font-size="10.5" fill="#1C3247" font-family="system-ui">9: oluşturuldu</text>
  <text x="24" y="184" font-size="10.5" fill="#1C3247" font-family="system-ui">42: kargolandı</text>
  <text x="24" y="203" font-size="9.5" fill="#5D7789" font-family="system-ui">(yazılış sırası)</text>
  <line x1="182" y1="140" x2="194" y2="140" stroke="#186399" stroke-width="1.5" marker-end="url(#ok-d2a)"/>
  <rect x="198" y="116" width="94" height="48" rx="8" fill="#EAF1F7" stroke="#186399" stroke-width="1.2"/>
  <text x="245" y="136" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">hash(anahtar)</text>
  <text x="245" y="153" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">mod 3</text>
  <line x1="292" y1="132" x2="304" y2="86" stroke="#186399" stroke-width="1.3" marker-end="url(#ok-d2a)"/>
  <line x1="292" y1="140" x2="304" y2="136" stroke="#186399" stroke-width="1.3" marker-end="url(#ok-d2a)"/>
  <line x1="292" y1="148" x2="304" y2="184" stroke="#186399" stroke-width="1.3" marker-end="url(#ok-d2a)"/>
  <rect x="308" y="68" width="320" height="36" rx="6" fill="#FFFFFF" stroke="#186399" stroke-width="1.2"/>
  <text x="320" y="91" font-size="11" font-weight="700" fill="#186399" font-family="system-ui">P0</text>
  <text x="348" y="91" font-size="10.5" fill="#1C3247" font-family="system-ui">7: oluşturuldu</text>
  <rect x="308" y="118" width="320" height="36" rx="6" fill="#E8F4EC" stroke="#25804C" stroke-width="1.5"/>
  <text x="320" y="141" font-size="11" font-weight="700" fill="#25804C" font-family="system-ui">P1</text>
  <text x="348" y="141" font-size="10.5" fill="#1C3247" font-family="system-ui">42: oluşturuldu · 42: ödendi · 42: kargolandı</text>
  <rect x="308" y="168" width="320" height="36" rx="6" fill="#FFFFFF" stroke="#186399" stroke-width="1.2"/>
  <text x="320" y="191" font-size="11" font-weight="700" fill="#186399" font-family="system-ui">P2</text>
  <text x="348" y="191" font-size="10.5" fill="#1C3247" font-family="system-ui">9: oluşturuldu</text>
  <rect x="308" y="222" width="320" height="96" rx="10" fill="#FFFFFF" stroke="#5D7789" stroke-width="1.2" stroke-dasharray="5 4"/>
  <text x="320" y="241" font-size="11" font-weight="700" fill="#5D7789" font-family="system-ui">Tüketici grubu: fatura-servisi</text>
  <rect x="320" y="252" width="140" height="30" rx="6" fill="#E8F4EC" stroke="#25804C" stroke-width="1.2"/>
  <text x="390" y="271" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">Pod 1: P0 ve P1</text>
  <rect x="476" y="252" width="140" height="30" rx="6" fill="#E8F4EC" stroke="#25804C" stroke-width="1.2"/>
  <text x="546" y="271" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">Pod 2: P2</text>
  <text x="320" y="304" font-size="10.5" fill="#1C3247" font-family="system-ui">Grupta bir partition'ı aynı anda tek pod okur.</text>
  <text x="18" y="246" font-size="11" font-weight="700" fill="#25804C" font-family="system-ui">Garanti:</text>
  <text x="18" y="264" font-size="11" fill="#1C3247" font-family="system-ui">42'nin olayları hep P1'de,</text>
  <text x="18" y="280" font-size="11" fill="#1C3247" font-family="system-ui">yazıldığı sırayla okunur.</text>
  <text x="18" y="306" font-size="11" font-weight="700" fill="#BE4433" font-family="system-ui">Garanti yok:</text>
  <text x="18" y="324" font-size="11" fill="#1C3247" font-family="system-ui">P0'daki 7 ile P1'deki 42</text>
  <text x="18" y="340" font-size="11" fill="#1C3247" font-family="system-ui">arasında sıra yoktur.</text>
  <text x="320" y="368" text-anchor="middle" font-size="11" fill="#5D7789" font-family="system-ui">Partition sayısını artırmak, anahtarın gittiği partition'ı değiştirebilir.</text>
</svg>
```

### 6. Teslim garantileri: en çok bir, en az bir ve "tam bir"
Bir olayın tüketiciye kaç kez ulaşacağı, iki şeyin sırasına bağlıdır: **olayı işlemek** ve Kafka'ya "buraya
kadar okudum" demek. İkincisine **offset'i kaydetmek** (offset commit) denir. Tüketici çöküp yeniden başladığında
son kaydedilmiş offset'ten devam eder.

- **En çok bir kez (at-most-once):** Önce offset'i kaydedersin, sonra olayı işlersin. İşlerken çökersen olay bir daha
  gelmez; kaybolur. Kaybın kabul edilebildiği yerler için uygundur, örneğin tıklama sayacı.
- **En az bir kez (at-least-once):** Önce olayı işlersin, sonra offset'i kaydedersin. İşledikten sonra ama
  offset'i kaydetmeden önce çökersen aynı olay yeniden gelir. Olay kaybolmaz ama **tekrar gelebilir**. Gerçek sistemlerin
  çoğu buradadır ve tüketiciyi **idempotent** yazmak zorunluluk olur.
- **Tam bir kez (exactly-once):** Kafka'nın verdiği bu garanti, adının çağrıştırdığından dardır. Kapsamı aşağıda anlatılıyor.

Gündelik karşılık: kargo görevlisi kapıyı çaldı, paketi bıraktı, tam imza alacakken telefonu kapandı. Sistem
teslimi görmediği için ertesi gün paketi tekrar getirir. Akıllı bir alıcı "bu paketi zaten aldım" der. Bu
akıllı alıcı, idempotent tüketicidir.

**Kafka'nın "exactly-once" dediği şey.** İki yapı taşı var:

1. **İdempotent üretici** (`enable.idempotence=true`; Kafka 3.2'den beri, çelişen ayar yoksa varsayılan): üretici her kayda bir sıra
   numarası koyar, aracı aynı kaydın tekrarını partition düzeyinde ayıklar. Ağ hatası yüzünden yapılan yeniden
   gönderim çift kayıt üretmez. Bu garanti tek bir üretici oturumu için geçerlidir; uygulaman aynı iş
   mantığıyla aynı olayı iki kez **kendisi** gönderirse Kafka bunu iki ayrı olay sayar.
2. **Transaction** (işlem bütünlüğü, `transactional.id`): üretici birden çok partition'a yazmayı ve tüketicinin
   offset'ini **tek bir bütün** olarak kaydedebilir: ya hepsi görünür ya hiçbiri. Okuyan tarafın da
   `isolation.level=read_committed` ayarlaması gerekir; Java istemcisinin varsayılanı `read_uncommitted`'dır.

Bu ikisi birlikte "Kafka'dan oku, işle, Kafka'ya yaz" zincirinde (consume-transform-produce; Kafka Streams adlı
akış işleme kütüphanesinin tipik işi) gerçekten tam bir kez etki sağlar. **Sınırı şurada:** zincirin içinde bir veritabanına yazmak, bir
e-posta göndermek ya da bir HTTP servisini çağırmak varsa, o dış etki Kafka transaction'ının parçası değildir.
Offset kaydedilmeden çökersen olay yeniden gelir ve e-posta ikinci kez gider. Yani Kafka dışına dokunan her
tüketici için pratik formül hâlâ şudur: **en az bir kez teslim + idempotent işleme = etkin-tek-sefer** (effectively-once).

İdempotent işlemenin nasıl kurulacağı (işlenen olay kimliklerini tutan inbox tablosu, benzersiz kısıt,
doğal olarak idempotent güncellemeler) ve olayı veritabanı değişikliğiyle tutarlı yayımlamanın yolu (outbox)
[veri tutarlılığı ve idempotentlik](veri-tutarliligi-idempotency.md) metninde. Buradaki tek kural: Kafka
tüketicisi yazarken "bu olay ikinci kez gelirse ne olur?" sorusunu kod incelemesinin ilk sorusu yap.

### 7. Tüketici ayarları: hangi düğme neyi değiştirir?
Kafka'nın Java tüketicisi tek iş parçacıklı bir döngüyle çalışır: `poll()` ile bir parti kayıt alır, işler,
yine `poll()` çağırır. Grubun "bu tüketici yaşıyor mu?" sorusuna verdiği cevap da bu döngüye bağlıdır. Dört
ayar bu yüzden kritiktir (varsayılanlar Apache Kafka 4.x Java istemcisinin klasik grup protokolü içindir; `group.protocol=consumer`
seçersen oturum süresi ve kalp atışı aralığı istemcide değil, aracıda `group.consumer.session.timeout.ms` ve
`group.consumer.heartbeat.interval.ms` ile ayarlanır):

| Ayar | Varsayılan | Ne anlatır |
|---|---|---|
| `max.poll.interval.ms` | 300000 (5 dk) | İki `poll()` çağrısı arasında geçebilecek en uzun süre. Aşılırsa tüketici gruptan çıkarılır ve rebalance olur. |
| `max.poll.records` | 500 | Tek `poll()` çağrısının döndüğü en fazla kayıt sayısı. |
| `session.timeout.ms` | 45000 (45 sn) | Arka plandaki kalp atışı (heartbeat) bu süre boyunca gelmezse tüketici ölü sayılır. |
| `enable.auto.commit` | `true` (Kafka istemcisi) | Offset'ler arka planda belirli aralıkla (`auto.commit.interval.ms`, 5 sn) otomatik kaydedilir. |

İki farklı "ölü" tanımına dikkat et. **Kalp atışı** ayrı bir arka plan iş parçacığından gider; süreç donmuşsa ya
da ağ kopmuşsa `session.timeout.ms` dolar. **Poll aralığı** ise senin kodunun hızını ölçer: süreç yaşıyor,
kalp atışı gidiyor, ama listener'ın bir partiyi işlemesi beş dakikayı aşıyorsa tüketici yine gruptan atılır.

**Uzun işlem nasıl rebalance fırtınasına dönüşür?** Bir partide 500 kayıt var ve her kayıt yavaş bir dış
servisi çağırıyor: kayıt başına 1 saniye. Parti 500 saniye sürer, sınır 300 saniye. Tüketici gruptan atılır,
partition'ları başka pod'a verilir. Yeni pod aynı partiyi baştan alır (offset kaydedilmemişti) ve aynı nedenle
o da atılır. Bu döngüye **rebalance fırtınası** (rebalance storm) denir: grup sürekli dengeleme yapar, kimse iş
bitiremez, aynı olaylar tekrar tekrar kısmen işlenir. Çareler:

- `max.poll.records` değerini düşür: parti küçülür, döngü sınırın altında kalır.
- Yavaş dış çağrıya **zaman aşımı** (timeout) koy; sonsuz bekleyen bir HTTP çağrısı en sık sebeptir.
- İşlem gerçekten uzunsa (dakikalar) `max.poll.interval.ms`'yi ölçülü artır, ama bu bir tüketicinin gerçekten
  takıldığını fark etme süresini de uzatır. Bu bir ödünleşimdir (trade-off).
- Çok uzun işleri Kafka döngüsünden çıkar: olayı bir iş tablosuna yaz, ayrı bir işçi işlesin.

**Otomatik mi, elle mi kaydetme?** Otomatik kaydetme, offset'i işin bitip bitmediğine bakmadan zamana göre kaydeder.
Kafka belgesi bu modun en az bir kez teslim verdiğini söyler, çünkü offset'ler bir sonraki `poll()` sırasında
ve yalnız dönmüş kayıtlar için kaydedilir; ama listener kaydı başka bir iş parçacığına devrediyorsa işlenmemiş
kayıt "okundu" sayılabilir ve çökmede kaybolur. Spring for Apache Kafka bu yüzden kendi varsayılanını
değiştirir: `enable.auto.commit` kapalıdır ve offset'i **dinleyici kabı** (listener container) kaydeder.
Varsayılan `AckMode.BATCH`, partideki kayıtlar işlendikten sonra offset'i kaydeder; `MANUAL` modlarında listener
`Acknowledgment.acknowledge()` ile kendisi söyler. Kural: offset'i, işin gerçekten bittiği yerde kaydet.

### 8. Hata yönetimi: yeniden deneme, retry topic ve DLT
Tüketici bir olayı işlerken hata aldı. Üç seçenek var: hemen tekrar dene, sonra tekrar dene, ya da bir kenara
park et. Hatanın türü seçimi belirler. **Geçici hata** (veritabanı bir an meşgul, dış servis 503 döndü)
yeniden denemeyle düzelir. **Kalıcı hata** (mesaj bozuk, şema tanınmıyor, iş kuralı ihlali) kaç kez denersen
dene düzelmez; onu yeniden denemek yalnız zaman kaybıdır. Bozuk ve hiç işlenemeyen bu tür mesaja **zehirli
mesaj** (poison pill) denir.

**Bloklayan yeniden deneme (blocking retry).** Spring for Apache Kafka'nın `DefaultErrorHandler`'ı listener
hata fırlattığında partideki başarısız kayıt ve ondan sonra gelen kayıtlar için tüketiciyi geri sarar (seek). Bir sonraki
`poll()` aynı kaydı yeniden getirir. Varsayılan geri çekilme (back-off) 9 yeniden deneme, aralarında bekleme yok,
yani toplam 10 teslimdir. Denemeler tükenince bir **kurtarıcı** (recoverer) çalışır: varsayılanı hatayı
loglayıp kaydı atlamaktır; `DeadLetterPublishingRecoverer` verirsen kayıt DLT'ye yazılır. Deserializasyon
hatası gibi bazı istisnalar varsayılan olarak "kalıcı" sayılır ve hiç yeniden denenmez; listeye kendi kalıcı
istisnalarını ekleyebilirsin (`addNotRetryableExceptions`).

Bu yolun artısı **sıranın korunmasıdır**: kayıt işlenene kadar arkasındakiler bekler. Eksisi de aynı şey:
o partition bekler. Bir de tuzak var. Varsayılan hata işleyici beklerken tüketicinin iş parçacığını uyutur; tek bir
bekleme ile o partinin işlenme süresi birlikte `max.poll.interval.ms`'yi aşarsa §7'deki rebalance tetiklenir. Spring belgesi bekleme aralıklarının bu sınırla birlikte düşünülmesini ister; yeni
sürümlerde bekleme sırasında tüketiciyi duraklatan seçenekler de var, ama kendi sürümünün varsayılanını
belgeden doğrula.

**Bloklamayan yeniden deneme (non-blocking retry, retry topic).** `@RetryableTopic` ile başarısız kayıt ayrı
bir **retry topic**'ine yazılır, ana topic'in offset'i ilerler ve ana akış durmaz. Retry topic'leri gecikmeli
okunur: önce 1 saniye, sonra 10 saniye gibi. Denemeler de biterse kayıt **DLT**'ye (dead-letter topic: hiçbir
denemede işlenemeyen mesajların park edildiği topic) gider. Spring'in varsayılan adlandırmasında bu topic'ler
ana topic'in sonuna `-retry` ve `-dlt` eki alır. Bu yolun bedeli **sıranın bozulmasıdır**: sipariş 42'nin
"ödendi" olayı retry topic'inde beklerken "kargolandı" olayı ana topic'te işlenir. Sıranın önemli olduğu
akışlarda bloklamayan yeniden deneme ya kullanılmaz ya da §5'teki sıra bozulmasına dayanıklı tüketici ile
birlikte kullanılır.

**DLT bir çöp kutusu değil, bir iş listesidir.** DLT'ye düşen mesajın bir sahibi, bir alarmı ve bir geri gönderme
yolu olmalı. Kimsenin bakmadığı bir DLT, veri kaybının kayıt altına alınmış hâlidir.

## Diyagram 3: Hata olunca üç yol
Bloklayan deneme sırayı korur ama partition'ı bekletir. Bloklamayan deneme akışı sürdürür ama sırayı bozar.
İkisinin sonunda da işlenemeyen mesaj DLT'ye park edilir.

```svg
<svg viewBox="0 0 640 400" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Ana topicten okuyan tüketici başarılı olunca offset kaydedilir. Hata olunca iki yol var: bloklayan yeniden denemede DefaultErrorHandler seek ile aynı kaydı yeniden okur, sıra korunur ama partition bekler; bloklamayan yeniden denemede kayıt retry topiclerine ve en sonda DLT'ye gider, ana akış devam eder ama sıra bozulur. DLT'deki mesaj izlenir ve geri gönderilir">
  <defs>
    <marker id="ok-d3a" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#1C3247"/></marker>
    <marker id="ok-d3b" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#186399"/></marker>
    <marker id="ok-d3c" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#BE4433"/></marker>
  </defs>
  <text x="320" y="24" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">Hata olunca: beklet, ayrı topic'te dene, park et</text>
  <text x="320" y="44" text-anchor="middle" font-size="11.5" fill="#5D7789" font-family="system-ui">Spring for Apache Kafka · geçici hata yeniden denenir, kalıcı hata denenmez</text>
  <rect x="12" y="62" width="170" height="40" rx="8" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
  <text x="97" y="86" text-anchor="middle" font-size="11.5" fill="#1C3247" font-family="system-ui">odeme.alindi.v1</text>
  <line x1="182" y1="82" x2="228" y2="82" stroke="#1C3247" stroke-width="1.5" marker-end="url(#ok-d3a)"/>
  <rect x="232" y="62" width="150" height="40" rx="8" fill="#FFFFFF" stroke="#1C3247" stroke-width="1.5"/>
  <text x="307" y="86" text-anchor="middle" font-size="11.5" fill="#1C3247" font-family="system-ui">Tüketici (listener)</text>
  <line x1="382" y1="82" x2="428" y2="82" stroke="#25804C" stroke-width="1.5" marker-end="url(#ok-d3a)"/>
  <rect x="432" y="62" width="196" height="40" rx="8" fill="#E8F4EC" stroke="#25804C" stroke-width="1.5"/>
  <text x="530" y="86" text-anchor="middle" font-size="11.5" fill="#1C3247" font-family="system-ui">başarılı: offset kaydedilir</text>
  <text x="307" y="122" text-anchor="middle" font-size="10.5" font-weight="700" fill="#BE4433" font-family="system-ui">hata</text>
  <line x1="290" y1="104" x2="170" y2="138" stroke="#BE4433" stroke-width="1.5" marker-end="url(#ok-d3c)"/>
  <line x1="324" y1="104" x2="470" y2="138" stroke="#BE4433" stroke-width="1.5" marker-end="url(#ok-d3c)"/>
  <rect x="12" y="142" width="300" height="150" rx="10" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.5"/>
  <text x="24" y="164" font-size="12" font-weight="700" fill="#C77A17" font-family="system-ui">A. Bloklayan yeniden deneme</text>
  <text x="24" y="186" font-size="10.5" fill="#1C3247" font-family="system-ui">DefaultErrorHandler, kalan kayıtlar için</text>
  <text x="24" y="204" font-size="10.5" fill="#1C3247" font-family="system-ui">seek yapar; aynı kayıt yeniden okunur.</text>
  <text x="24" y="226" font-size="10.5" font-weight="700" fill="#25804C" font-family="system-ui">Sıra korunur,</text>
  <text x="24" y="244" font-size="10.5" font-weight="700" fill="#BE4433" font-family="system-ui">ama o partition bekler.</text>
  <text x="24" y="266" font-size="10.5" fill="#1C3247" font-family="system-ui">Tek bekleme + işlem max.poll.interval.ms'yi</text>
  <text x="24" y="282" font-size="10.5" fill="#1C3247" font-family="system-ui">aşarsa rebalance olur.</text>
  <rect x="328" y="142" width="300" height="150" rx="10" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
  <text x="340" y="164" font-size="12" font-weight="700" fill="#186399" font-family="system-ui">B. Bloklamayan: retry topic</text>
  <rect x="340" y="176" width="80" height="28" rx="6" fill="#FFFFFF" stroke="#186399" stroke-width="1.2"/>
  <text x="380" y="194" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">-retry-1000</text>
  <line x1="420" y1="190" x2="432" y2="190" stroke="#186399" stroke-width="1.3" marker-end="url(#ok-d3b)"/>
  <rect x="436" y="176" width="80" height="28" rx="6" fill="#FFFFFF" stroke="#186399" stroke-width="1.2"/>
  <text x="476" y="194" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">-retry-10000</text>
  <line x1="516" y1="190" x2="528" y2="190" stroke="#BE4433" stroke-width="1.3" marker-end="url(#ok-d3c)"/>
  <rect x="532" y="176" width="84" height="28" rx="6" fill="#FBEAE7" stroke="#BE4433" stroke-width="1.2"/>
  <text x="574" y="194" text-anchor="middle" font-size="10.5" font-weight="700" fill="#BE4433" font-family="system-ui">-dlt</text>
  <text x="340" y="226" font-size="10.5" font-weight="700" fill="#25804C" font-family="system-ui">Ana topic akmaya devam eder,</text>
  <text x="340" y="244" font-size="10.5" font-weight="700" fill="#BE4433" font-family="system-ui">ama sıra bozulur.</text>
  <text x="340" y="266" font-size="10.5" fill="#1C3247" font-family="system-ui">@RetryableTopic; bekleme her adımda</text>
  <text x="340" y="282" font-size="10.5" fill="#1C3247" font-family="system-ui">artabilir (1 sn, 10 sn, ...).</text>
  <rect x="12" y="308" width="616" height="78" rx="10" fill="#FFFFFF" stroke="#BE4433" stroke-width="1.2" stroke-dasharray="5 4"/>
  <text x="24" y="328" font-size="11.5" font-weight="700" fill="#BE4433" font-family="system-ui">DLT bir çöp kutusu değil, iş listesidir</text>
  <text x="24" y="348" font-size="10.5" fill="#1C3247" font-family="system-ui">Bir sahibi ve alarmı olur; nedeni düzeltilince mesaj ana topic'e geri gönderilir.</text>
  <text x="24" y="368" font-size="10.5" fill="#1C3247" font-family="system-ui">Kalıcı hata (bozuk mesaj, tanınmayan şema) yeniden denenmez: doğrudan DLT'ye gider.</text>
</svg>
```

### 9. Şema evrimi: olayın biçimi değişince
Olay günlüğü olayları günlerce, bazen süresiz saklar. Bu, bugün yazdığın olayı altı ay sonra yazılmış bir
tüketicinin okuyabileceği, ya da altı ay önce yazılmış bir tüketicinin bugünkü olayı okumak zorunda kalacağı
anlamına gelir. Üretici ile tüketici aynı anda dağıtılmaz; bir süre eski ve yeni sürüm yan yana çalışır. Olayın
biçimi değişirse iki yönlü bir uyum sorusu doğar:

- **Geriye uyum (backward compatibility):** **Yeni** şemayla çalışan tüketici, **eski** şemayla yazılmış olayları
  okuyabilir. Önce tüketicileri güncellersin. Örnek: yeni alanı varsayılan değerle eklemek; eski olayda alan
  yoksa varsayılan kullanılır.
- **İleriye uyum (forward compatibility):** **Eski** şemayla çalışan tüketici, **yeni** şemayla yazılmış olayları
  okuyabilir. Önce üreticiyi güncellersin. Örnek: eski tüketici bilmediği yeni alanı yok sayar.
- **Tam uyum (full):** ikisi birden.

Kırıcı değişikliklerin klasik listesi: bir alanı silmek (varsayılanı yoksa eski şemalı okurları kırar), bir alanın adını değiştirmek,
türünü değiştirmek (`int` alanı `string` yapmak), anlamını değiştirmek (`tutar` artık kuruş cinsinden). Sonuncusu
en tehlikelisidir, çünkü hiçbir araç yakalayamaz.

Kafka'nın kendisi mesajın içine bakmaz; ona göre her kayıt bir bayt dizisidir. Şema denetimini bir **şema
kaydı** (schema registry) üstlenir: Confluent Schema Registry yaygın örnektir ve Avro, Protobuf ve JSON Schema
destekler. Üretici bir olayı yazmadan önce şemasını şema kaydına gönderir; şema kaydı, topic için seçilmiş uyum kuralına
(`BACKWARD`, `FORWARD`, `FULL`, `NONE` ve bunların `_TRANSITIVE` türleri) göre yeni şemayı kabul ya da reddeder.
Confluent'in varsayılan kuralı `BACKWARD`'dır. `_TRANSITIVE` türleri yeni şemayı yalnız bir öncekiyle değil,
bütün eski sürümlerle karşılaştırır; uzun saklanan topic'lerde bu fark önemlidir.

Kırıcı bir değişiklik gerçekten gerekiyorsa yeni bir topic açılır (`.v2`) ve bir süre iki sürüm birlikte
yayımlanır; tüketiciler kendi hızlarında geçer. HTTP API'de `/api/v2` ne ise topic adındaki `v2` odur. Sözleşme
mantığı [önce sözleşme](api-sozlesme-once.md) metnindeki sürümleme bölümüyle aynıdır.

### 10. Adlandırma: `<domain>.<event>.v<n>`, anahtar aggregate kimliği
Topic adları zamanla bir kuruluşun ortak dili olur. Rastgele adlar (`test2`, `orders-new`, `ODEME_TOPIC`) kısa
sürede kimin neyi okuduğunu bilinmez hâle getirir. Ekiplerin sık kullandığı bir kural şöyle:

```
<domain>.<event>.v<n>      örnek: odeme.alindi.v1, siparis.iptal-edildi.v2
anahtar: aggregate kimliği  örnek: ödeme kimliği ya da sipariş numarası
```

- **domain:** olayın ait olduğu iş alanı (domain). Hangi ekibin sahip olduğunu da söyler.
- **event:** geçmiş zamanda bir olay adı: `alindi`, `iptal-edildi`. "odeme-al" gibi emir kipi bir komut
  kokusudur; olay "oldu" der.
- **v<n>:** şema sürümü. Kırıcı değişiklikte artar (§9).
- **Anahtar:** aggregate kimliği. §5'teki varlık başına sıra bu seçimle gelir.

Bu bir Kafka zorunluluğu değil, bir ekip kuralıdır; önemli olan bir kuralın olması ve yazılı olmasıdır.
RabbitMQ dünyasında aynı amaçla exchange ve kuyruk adları için benzer bir kalıp (`<domain>.<amaç>.exchange`) kullanılır,
her kuyruğa da ayrı bir ölü mektup kuyruğu (dead letter queue, DLQ) konur.

### 11. Ne zaman Kafka kullanmamalı: SokratAI örneği
Kafka güçlü ama ağır bir araçtır. Onu çalıştırmak bir küme (en az üç broker önerilir), KRaft denetleyicileri
(Kafka 4.0 ile ZooKeeper tamamen kaldırıldı, küme meta verisini Kafka kendisi yönetir), izleme, disk planlaması,
sürüm yükseltme ve çoğu zaman bir şema kaydı demektir. Yönetilen bir hizmet (Confluent Cloud, Amazon MSK) bu
işin bir kısmını alır ama faturası ve öğrenme yükü kalır.

Şu soruların hepsine "hayır" diyorsan bir aracıya muhtemelen ihtiyacın yoktur:

- Aynı olayı birden çok **bağımsız** servis mi okuyor?
- Olay geçmişini **yeniden oynatman** gerekiyor mu?
- Yük, tek bir veritabanının ve tek bir uygulamanın kaldıramayacağı kadar yüksek mi?
- Üretici ile tüketici ayrı ekiplerin, ayrı dağıtım takvimlerinin mi elinde?

**SokratAI neden aracı kullanmıyor?** Bu metin yazılırken depoya bakıldı: `pom.xml`'de Kafka, RabbitMQ ya da
başka bir mesajlaşma bağımlılığı yok. Uygulama tek bir JVM'dir; `docs/kurulum-site.md` §10'da canlı ortam için
"Replika sayısı 1" yazar. Tek bir arka plan işi vardır: `service/ZiyaretciTemizlikService` her gece sunucu saatiyle 03:30'da
`@Scheduled` ile çalışır ve uzun süredir gelmeyen ziyaretçilerin verisini siler. Zamanlama yalnız `site`
profilinde açılır (`config/SiteZamanlama`). Sınıfın açıklaması neden dağıtık bir kilit (ShedLock: birden çok
pod'da aynı zamanlanmış işin yalnız birinde çalışmasını sağlayan kütüphane) kullanmadığını da yazar: tek JVM
çalışır ve iş idempotenttir; ziyaretçi başına bütün adımlar tek transaction'da olduğu için yarıda çöken bir tur
her şeyi geri alır, ertesi gece aynı ziyaretçi yeniden denenir.

Bu tasarımın dersi şu: "asenkron iş" ile "mesaj aracısı" aynı şey değildir. SokratAI'ın ihtiyacı yalnız bir gece
temizliği; bunun için aracı eklemek, bakım isteyen ve arıza çıkarabilecek yeni bir parça getirmekten öteye geçmezdi. Uygulama bir gün birden çok pod'a
çıkarsa bile sıradaki adım Kafka değildir; sıra şöyledir:

1. `@Scheduled` işlere ShedLock ile bir kilit eklemek, böylece iş tek pod'da çalışır.
2. Başka bir sistemin beklediği işler için veritabanında bir **iş tablosu** (claim table: işçilerin satırı
   "bende" diye kilitleyip işlediği tablo) kurmak.
3. Uygulama içi bildirimler için Spring'in kendi olay mekanizmasını (`ApplicationEventPublisher`,
   `@TransactionalEventListener`) kullanmak; bu olaylar bellektedir ve süreç çökerse kaybolur, bu yüzden yalnız
   kaybın kabul edildiği işlere uygundur.

Bir aracı eklemek bir altyapı kararıdır: ADR ister, onu işletecek bir sahip ister. "Bir gün lazım olur" diye Kafka kurmak,
[mikroservis hataları](mikroservis-monolit-hatalar.md) metnindeki erken dağıtma hatasının mesajlaşma tarafındaki
karşılığıdır.

### 12. Ajanlar tüketici kodu yazarken
Bir kodlama ajanından (agent) "ödeme alındığında fatura kesen bir Kafka listener yaz" diye istediğinde genellikle
derlenen ve mutlu yolda çalışan bir kod gelir. Sorunlar mutlu yolun dışında kalır, çünkü ajan çoğu zaman bu
soruları kendiliğinden sormaz. İncelemede şu dört noktaya bak:

- **Yeniden deneme:** her istisnayı sonsuz ya da çok sayıda yeniden deniyor mu? Kalıcı hatayı (bozuk mesaj)
  ayırıyor mu? Bekleme süreleri `max.poll.interval.ms` ile uyumlu mu?
- **İdempotentlik:** aynı olay iki kez gelirse iki fatura mı kesiliyor? Ajanın kodu çoğu zaman "olay bir kez gelir"
  varsayar.
- **Sıra:** listener kaydı bir iş parçacığı havuzuna mı veriyor? Bloklamayan yeniden deneme sırası önemli bir
  akışta mı kullanılmış? Üretici tarafında anahtar `null` mı?
- **Offset:** offset'i iş bitmeden mi kaydediyor? Hatayı yakalayıp yutuyor (`catch (Exception e) { log... }`) ve
  böylece başarısız olayı "işlendi" mi sayıyor?

Bu noktaları görev tarifine (spec) kabul kriteri olarak yaz ve her biri için bir test iste: "aynı olayı iki kez
gönder, tek fatura bekle"; "ilk iki denemede hata fırlatan sahte servis, üçüncüde başarılı: tek fatura bekle";
"bozuk JSON: DLT'de tek kayıt bekle". Ajan böylece test yeşile dönene kadar çalışır ve dört konuyu sen
hatırlatmadan çözmek zorunda kalır. Bu testler gerçek bir Kafka ister; Testcontainers ya da Spring'in gömülü
Kafka'sı (`@EmbeddedKafka`) bunun için kullanılır.

### 13. ⚠️ ZORUNLU ŞERH: "Kafka ile exactly-once" ve "Kafka her şeyin omurgası"
Bu konuda dört iddiayla sık karşılaşırsın; hiçbiri olduğu gibi doğru değil.

**"Kafka exactly-once garanti eder, tekrar gelen mesajı düşünmene gerek yok."** Kafka'nın exactly-once desteği
gerçektir, ama kapsamı Kafka'nın içidir: Kafka'dan oku, Kafka'ya yaz, offset'i aynı transaction'da kaydet. Veritabanı
yazımı, e-posta, ödeme sağlayıcısı çağrısı bu transaction'a girmez (§6). Kafka belgesi ve Confluent'in yazıları da
dış sistemler için ayrıca idempotent tasarım ya da dış sistemle koordinasyon gerektiğini söyler. Pazarlama
cümlesindeki "exactly-once" kısmı doğru, "düşünmene gerek yok" kısmı yanlıştır.

**"Kafka bir kuyruktur, RabbitMQ'nun daha hızlısıdır."** İkisi farklı saklama modelleridir (§2). Kafka'yı iş kuyruğu
gibi kullanırsan paralellik partition sayısıyla sınırlanır ve tek bir yavaş mesaj arkasındakileri bekletir.
RabbitMQ'yu olay geçmişi gibi kullanırsan klasik kuyrukta yeniden oynatma yoktur. "Hangisi hızlı" değil, "hangi
model bu işe uyar" sorusu sorulur. Kıyaslama grafikleri çoğu zaman ürünü satan firmanın kendi seçtiği yük deseniyle
çizilir.

**"Kafka'yı tek doğruluk kaynağı yap, veritabanına gerek kalmaz."** Olay kaynaklı (event sourcing) sistemler ve
compact edilmiş topic'ler (her anahtarın yalnız son değerini saklayan topic) bu fikri bazı durumlarda mümkün
kılar. Ama "kullanıcının bakiyesi nedir?" gibi bir sorguya Kafka doğrudan cevap vermez; bir yerde bir görünüm
(view) kurman gerekir. Hafta 11 özetindeki kayıt sistemi ve türetilmiş veri ayrımı burada da geçerlidir.

**"Partition'ları sonra artırırız, ölçek sorunu olmaz."** Partition eklemek mümkündür, ama anahtarın partition
eşlemesi değişir ve geçiş anında varlık başına sıra bozulabilir (§5). Partition azaltmak ise desteklenmez; yeni
topic açıp taşımak gerekir. Partition sayısı baştan düşünülmesi gereken bir karardır.

Sonuç: Kafka, çok servisli ve yüksek hacimli sistemlerde olay geçmişini paylaşmak için güçlü bir araçtır.
Garantileri dar ve kesindir; tüketicinin doğruluğu ise her zaman senin kodunun işidir.

### Bu programdaki ilgili kaynaklar
- [`hafta06-mimari-stiller-c4.md`](hafta06-mimari-stiller-c4.md): olay güdümlü stil, neyi kazandırdığı ve
  faturası (tekrar gelen olay, sıra bozulması).
- [`hafta11-ddia-veri-yogun.md`](hafta11-ddia-veri-yogun.md): bölümleme, sıcak nokta, replikasyon, kayıt sistemi
  ve CDC; Kafka partition'ının arka planı.
- [`veri-tutarliligi-idempotency.md`](veri-tutarliligi-idempotency.md): outbox, inbox, saga ve idempotent
  tüketici; §6'nın derinleşmesi.
- [`mikroservis-monolit-hatalar.md`](mikroservis-monolit-hatalar.md): dağıtık veri tutarlılığı, erken dağıtma ve
  "önce modüler monolit"; §11'in arka planı.
- [`api-sozlesme-once.md`](api-sozlesme-once.md): sürümleme, kırıcı değişiklik ve idempotentlik; §9 ve §10'un
  HTTP karşılığı.
- [`ddd-stratejik-tasarim.md`](ddd-stratejik-tasarim.md): sınırlı bağlam ve yayımlanmış dil; topic adındaki
  domain kısmının kaynağı.
- [`terim-sozlugu.md`](terim-sozlugu.md): programın Türkçe-İngilizce terim sözlüğü.

## Öz-sınav (kendini test et)
1. Bir servisi HTTP ile doğrudan çağırmak yerine araya mesaj aracısı koymak hangi üç sorunu çözer, karşılığında
   hangi üç bedeli getirir?
2. Mesaj kuyruğu ile olay günlüğü "okunan mesaja ne olur?" sorusuna nasıl farklı cevap verir? Bu farkın iki
   pratik sonucu nedir?
3. Offset nedir ve neden "offset 42" tek başına bir kaydı göstermez?
4. Altı partition'lı bir topic'i okuyan grupta sekiz pod çalışıyor. Kaç pod iş yapar, neden?
5. Kafka'nın sıra garantisini tek cümleyle yaz. Bir siparişin olaylarının sırayla işlenmesi için üretici ne
   yapmalıdır?
6. Anahtar doğru seçilmiş olsa bile varlık başına sıranın sessizce bozulduğu üç durum say.
7. Global sıraya ihtiyaç duymayan, sıra bozulmasına dayanıklı bir tüketici yazmanın iki yolunu açıkla.
8. En çok bir kez ve en az bir kez teslim, offset'in kaydedilme anına göre nasıl ayrılır? Gerçek sistemlerin
   çoğu neden ikincisini seçer?
9. Kafka'nın exactly-once desteği hangi iki yapı taşına dayanır ve neyi kapsamaz?
10. `max.poll.interval.ms` ile `session.timeout.ms` arasındaki fark nedir? 500 kayıtlık partide kayıt başına
    1 saniye süren bir listener'da ne olur, nasıl düzeltirsin?
11. Spring for Apache Kafka'da bloklayan ve bloklamayan yeniden denemenin sıraya etkisi nedir? Zehirli mesaj
    neden yeniden denenmemelidir?
12. Geriye uyum ile ileriye uyum arasındaki fark nedir? Her birinde önce hangi taraf güncellenir?
13. `odeme.alindi.v1` adının üç parçası neyi anlatır, anahtar olarak neden ödeme kimliği seçilir?
14. **Şerh sorusu:** Bir ekip arkadaşın "SokratAI'ya Kafka ekleyelim, ileride lazım olur" diyor. Depodaki hangi
    olgulara dayanarak itiraz edersin ve uygulama büyürse sıradaki adımlar ne olur?

### Cevap anahtarı (önce kendin cevapla, sonra bak)
1. Çözdükleri: yavaş servis çağıranı yavaşlatmaz; çökmüş servisin olayı kaybolmaz, aracıda bekler; yeni
   tüketici eklemek üreticiyi değiştirmez. Bedeller: nihai tutarlılık, olayın iki kez gelebilmesi, sıranın
   bozulabilmesi (artı işletilecek yeni bir altyapı parçası).
2. Kuyrukta onaylanan mesaj silinir ve her mesajı tek tüketici alır. Günlükte kayıt saklama süresi boyunca
   kalır ve her grup kendi offset'ini tutar. Sonuçlar: offset geri sarılarak yeniden oynatma yapılabilir; yeni
   bir okuyucu geçmiş olayları da okuyabilir.
3. Bir partition içindeki kaydın sıra numarasıdır. Offset partition'a özgüdür; kaydı tam göstermek için topic,
   partition ve offset birlikte gerekir.
4. Altı pod iş yapar, iki pod boş bekler. Grup içinde bir partition'ı aynı anda tek tüketici okur; paralelliğin
   tavanı partition sayısıdır.
5. Bir partition içindeki kayıtlar yazıldıkları sırayla okunur. Üretici siparişin bütün olaylarını aynı anahtarla
   (sipariş numarası, yani aggregate kimliği) yazmalıdır.
6. Partition sayısını artırmak; anahtarı `null` vermek ya da değiştirmek; listener'da kayıtları iş parçacığı
   havuzuna dağıtmak; bloklamayan yeniden deneme; idempotent üretici kapalıyken birden çok istek havadayken
   yeniden gönderim (üçü yeterli).
7. Olaya sürüm ya da sıra numarası koyup eskiyi atlamak; tüketiciyi durum makinesi olarak yazmak; olayın
   varlığın son hâlini taşıması (ikisi yeterli).
8. En çok bir kez: önce offset kaydı, sonra iş; çökmede olay kaybolur. En az bir kez: önce iş, sonra offset kaydı; çökmede
   olay tekrar gelir. Çoğu sistem kaybı kabul edemediği için ikincisini seçer ve tekrarı idempotent işlemeyle
   zararsız yapar.
9. İdempotent üretici (yeniden gönderimde çift kayıt yok) ve transaction (birden çok yazma ve offset kaydı tek bütün;
   okuyan tarafta `read_committed`). Kafka dışındaki etkileri (veritabanı, e-posta, HTTP çağrısı) kapsamaz.
10. Session timeout, arka plan kalp atışıyla sürecin yaşayıp yaşamadığını ölçer; poll aralığı kodun bir partiyi
    ne kadar sürede bitirdiğini ölçer. Parti 500 saniye sürer, 300 saniyelik sınır aşılır, tüketici atılır,
    partition başka pod'a gider, o da aynı nedenle atılır: rebalance fırtınası. Çare: `max.poll.records`'u
    düşürmek, dış çağrıya zaman aşımı koymak, gerekirse sınırı ölçülü artırmak ya da uzun işi iş tablosuna
    taşımak.
11. Bloklayan deneme (seek) sırayı korur ama partition'ı bekletir; bloklamayan deneme (retry topic) akışı
    sürdürür ama sırayı bozar. Zehirli mesaj kalıcı hatadır; kaç kez denense düzelmez, yalnız partition'ı
    bekletir ya da retry topic'lerini doldurur. Doğrudan DLT'ye gitmelidir.
12. Geriye uyum: yeni şemalı tüketici eski olayları okur; önce tüketiciler güncellenir. İleriye uyum: eski
    şemalı tüketici yeni olayları okur; önce üretici güncellenir.
13. `odeme`: olayın ait olduğu domain (ve sahibi ekip); `alindi`: geçmiş zamanda olay adı; `v1`: şema sürümü.
    Ödeme kimliği aggregate kimliğidir; aynı ödemenin bütün olayları aynı partition'a düşer ve sırası korunur.
14. `pom.xml`'de mesajlaşma bağımlılığı yok; uygulama tek JVM ve canlıda replika sayısı 1; tek arka plan işi
    `@Scheduled` gece temizliği ve idempotent olduğu için kilitsiz bile güvenli. Aracı yalnız yeni bir bakım ve
    arıza kaynağı ekler. Büyürse sıra: ShedLock ile kilit, veritabanında iş tablosu, Spring uygulama olayları;
    aracı ancak birden çok bağımsız tüketici, yeniden oynatma ya da tek veritabanının kaldıramayacağı yük
    gerçekten ortaya çıkınca ve bir ADR ile eklenir.

## Kaynak ve lisans
Bu metin **özgün Türkçe çalışma metnidir, çeviri değildir.** Aşağıdaki kaynaklardan yararlanılarak yazıldı;
metin kopyalanmadı. Varsayılan değerler Apache Kafka 4.x Java istemcisi ve Spring for Apache Kafka 3.x ve 4.x
belgelerine göredir; sürüm değiştikçe kendi sürümünün belgesinden doğrula. SokratAI analizi bu deponun
2026-12-03 durumuna dayanır.
- **Apache Kafka belgeleri:** "Design" bölümü (kalıcılık, üretici ve tüketici, mesaj teslim semantiği,
  idempotent üretici ve transaction, log compaction); "Consumer Configs" ve "Producer Configs"
  (`max.poll.interval.ms`, `max.poll.records`, `session.timeout.ms`, `enable.auto.commit`,
  `auto.commit.interval.ms`, `isolation.level`, `enable.idempotence`, `group.protocol`); KIP-848 (yeni tüketici
  grubu protokolü), KIP-345 (statik üyelik), KIP-932 (share group); Kafka 4.0 sürüm notları (ZooKeeper'ın
  kaldırılması). https://kafka.apache.org/documentation/
- **Confluent belgeleri:** Schema Registry uyum türleri (`BACKWARD`, `FORWARD`, `FULL`, `NONE`, `_TRANSITIVE`)
  ve şema evrimi; Kafka'da exactly-once semantiği ve transaction'lar üzerine yazılar.
  https://docs.confluent.io/
- **RabbitMQ belgeleri:** kuyruklar, tüketici onayları (consumer acknowledgements), exchange'ler, ölü mektup
  değişimleri (dead letter exchanges) ve Streams. https://www.rabbitmq.com/docs
- **Martin Kleppmann, *Designing Data-Intensive Applications*** (O'Reilly, 1. baskı 2017): 11. bölüm "Stream
  Processing"; mesajlaşma sistemleri, günlük tabanlı aracılar, offset'ler, yeniden oynatma, kuyruk ve günlük
  karşılaştırması.
- **Spring for Apache Kafka referans belgesi:** "Handling Exceptions" (`DefaultErrorHandler`, back-off,
  kalıcı sayılan istisnalar, `DeadLetterPublishingRecoverer`), "Non-Blocking Retries" (`@RetryableTopic`,
  retry ve DLT topic adlandırması), dinleyici kabı ve `AckMode`.
  https://docs.spring.io/spring-kafka/reference/
- **Gregor Hohpe ve Bobby Woolf, *Enterprise Integration Patterns*** (Addison-Wesley, 2003): yarışan
  tüketiciler (Competing Consumers) ve ölü mektup kanalı (Dead Letter Channel) desenlerinin adları.
- **Bu depo (çalışılmış analiz):** `pom.xml` (mesajlaşma bağımlılığı yok),
  `service/ZiyaretciTemizlikService` (gece temizliği, ShedLock'suz olmasının gerekçesi),
  `config/SiteZamanlama` (zamanlamanın yalnız `site` profilinde açılması), `docs/kurulum-site.md` §10
  (replika sayısı 1).
