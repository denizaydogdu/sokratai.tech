---
baslik: "Veri Tutarlılığı ve Idempotency: Outbox, Inbox ve Saga"
yazar: "AI Öğretmen ek okuma metni: veri ve dağıtık sistemler konusu"
tarih: "2026-12-03"
dil: "Türkçe kavram özeti (diyagramlı)"
etiketler: 6,11
kutuphane: veri-dagitik
---

### Bu metin ne anlatıyor?
Tek bir uygulama tek bir veritabanına yazarken tutarlılığı veritabanı sağlar: ya her şey kaydedilir ya
hiçbir şey. İş birden çok sisteme yayıldığında (veritabanı + mesaj aracısı, iki servis, bir servis + dış
API) bu güvence ortadan kalkar. Bu metin, o noktada pratikte kullanılan desenleri **hangi sorunu
çözdükleri** sırasıyla anlatıyor: çift yazma sorunu, **transactional outbox** (polling ve CDC, yani değişiklik verisi yakalama ile),
**en az bir kez teslim** ve tekrarın neden normal olduğu, **inbox** ya da **idempotent tüketici**,
"tam bir kez"in neden bir broker özelliği değil uçtan uca bir özellik olduğu, **saga** ve telafi
işlemleri. Sonra bu desenlerin gündelik koda dokunduğu yerlere iniyor: uzak çağrıyı transaction'ın
dışında tutmak, zaman aşımı + yeniden deneme + devre kesiciyi idempotentlikle birlikte tasarlamak,
servisler arası hata sözleşmesinde "tekrar denenebilir mi?" sorusu ve ORM'in (nesne-ilişkisel eşleme
çatısı, örneğin Hibernate) birkaç sessiz tuzağı.

Hedef okur Java ve Spring bilen, ama dağıtık sistemle yeni karşılaşan geliştiricidir. Her kavram aynı
sırayla gelir: sorun, nasıl çalıştığı, gündelik bir örnek, İngilizce adı.

### Bu metinde geçen temel terimler
- **Transaction (işlem bütünlüğü):** veritabanında birden çok değişikliğin "ya hepsi ya hiçbiri"
  kuralıyla tek birim olarak kaydedilmesi.
- **Mesaj aracısı (message broker):** servislerin birbirine mesaj bıraktığı ara sistem; Kafka ve
  RabbitMQ en bilinenleri.
- **Üretici / tüketici (producer / consumer):** mesajı gönderen servis / mesajı alıp işleyen servis.
- **İdempotent:** aynı işlemi N kez yapmanın etkisi, bir kez yapmanın etkisiyle aynıdır. Özelliğin adı
  **idempotentlik** (idempotency).
- **Telafi işlemi (compensating action):** daha önce kaydedilmiş bir adımın etkisini iş diliyle geri
  alan yeni bir adım ("siparişi iptal et", "stoğu serbest bırak").

## Neden bu özet
Programda bu konunun parçaları farklı metinlere dağılmış durumda. [DDIA özeti](hafta11-ddia-veri-yogun.md)
çift yazmanın sessiz tutarsızlık ürettiğini ve CDC'yi anlatır. [Araç çağrısı güvenilirliği](arac-cagrisi-guvenilirligi.md)
outbox'ı ve idempotentlik anahtarını bir AI ajanının araç çağrısı açısından ele alır.
[Önce sözleşme](api-sozlesme-once.md) idempotentliği HTTP API düzeyinde (yöntemler, `Idempotency-Key`)
işler. [Mikroservis hataları](mikroservis-monolit-hatalar.md) saga'yı tek paragrafta anar.
[DDD stratejik tasarım](ddd-stratejik-tasarim.md) bir işin tek transaction'da kalması gerekiyorsa
verisinin aynı servis sınırında kalacağını söyler.

Eksik olan, bu parçaları **servisler arası veri akışı** açısından bir araya getiren metindi: mesaj
gönderen taraf (outbox), mesaj alan taraf (inbox), birden çok adımlı iş (saga) ve hepsini bağlayan
idempotentlik. Bu metin o boşluğu doldurur; yukarıdaki metinlerin anlattığını tekrar etmez, bağlantı
verir.

AI açısından da güncel bir konu. Bir ajanın (agent) çağırdığı araç çoğu zaman bir servisin yazma ucudur;
ajan zaman aşımı alınca aynı aracı ikinci kez çağırır. Arkadaki servis bu tekrara hazır değilse çift
kayıt, çift e-posta, çift ödeme oluşur. Bu metindeki desenler o tekrarı zararsız kılar.

## Türkçe çalışma metni

### 1. Çift yazma sorunu (dual write)
**Sorun.** Sipariş servisi yeni bir siparişi veritabanına kaydediyor ve ardından kargo servisine haber
vermek için Kafka'ya `SiparisOlusturuldu` mesajı gönderiyor. Kod iki satırdır: `repo.save(siparis)` ve
`kafka.send(mesaj)`. İki satırın ikisi de tek başına doğrudur, ama arada üç kötü senaryo vardır:

1. Veritabanı commit olur, uygulama mesajı göndermeden çöker. Sipariş var, kargo hiç duymaz.
2. Mesaj gider, sonra veritabanı transaction'ı geri alınır (rollback). Kargo, var olmayan bir siparişi
   paketler.
3. Mesaj gönderimi zaman aşımına uğrar. Gitti mi gitmedi mi bilinmez; yeniden gönderirsen belki iki kez
   gider.

**Neden olur?** Veritabanı ile mesaj aracısı iki ayrı sistemdir ve ikisini kapsayan ortak bir
transaction yoktur. İki aşamalı commit (two-phase commit, 2PC: bir koordinatörün iki sisteme önce "hazır
mısın?", sonra "kaydet" dediği protokol) teoride bu boşluğu kapatır. Ama Kafka gibi birçok aracı XA (2PC'nin
Java'daki standart arayüzü) desteklemez. Destekleyen ortamlarda da koordinatör çökünce kilitler
bekler ve iki sistem birbirine sıkıca bağlanır. Chris Richardson'ın desen kataloğu da 2PC'yi
seçenek dışı bırakır; gerekçesi, veritabanının ya da mesaj aracısının 2PC'yi desteklemeyebilmesidir.

**Gündelik örnek.** Bir kafede kasiyer siparişi kasaya giriyor, sonra mutfağa bağırıyor. Kasa kaydı
tamam, ama tam o anda telefon çalıyor ve bağırmayı unutuyor. Müşteri ödedi, mutfak hiç duymadı.
Çözüm iki ayrı adım değil, kasa fişinin mutfak yazıcısından **kendiliğinden** çıkmasıdır.

**İngilizce adı:** dual write problem. Kodda tanıma kuralı: aynı metotta bir veritabanı yazması ve bir
başka sisteme (aracı, HTTP, e-posta) yazma varsa, çift yazma vardır.

### 2. Transactional outbox: mesajı da veritabanına yaz
**Sorun.** Bölüm 1'deki iki yazmayı tek yazmaya indirmek istiyoruz, ama mesaj aracısı veritabanının
transaction'ına giremiyor.

**Nasıl çalışır?** Servis mesajı aracıya göndermez; mesajı **aynı veritabanındaki** bir `outbox`
tablosuna, iş değişikliğiyle **aynı transaction'da** yazar. Sipariş satırı ve outbox satırı birlikte
commit olur ya da birlikte geri alınır. Ayrı bir **aktarıcı** (message relay) outbox satırlarını okur,
aracıya gönderir ve gönderildi diye işaretler (ya da siler). Richardson'ın tanımındaki güvence şudur:
mesaj, ancak ve ancak veritabanı transaction'ı commit olursa gönderilir.

```sql
BEGIN;
INSERT INTO siparis (id, musteri_id, tutar, para_birimi, durum)
       VALUES (:id, :musteri, 250.00, 'TRY', 'YENI');
INSERT INTO outbox (id, aggregatetype, aggregateid, type, payload)
       VALUES (:olayId, 'siparis', :id, 'SiparisOlusturuldu', :json);
COMMIT;
```

Aktarıcıyı kurmanın iki yolu var:

| | **Polling (sorgulayan yayıncı)** | **CDC (işlem günlüğünü izleme)** |
|---|---|---|
| Nasıl? | Zamanlanmış bir iş `SELECT ... WHERE gonderildi = false` ile satırları okur, gönderir, işaretler. | Bir araç (örneğin Debezium) veritabanının yazma günlüğünü (PostgreSQL'de WAL: her değişikliğin önce yazıldığı işlem günlüğü) okur; outbox'a eklenen her satırı olay olarak aracıya aktarır. |
| Artısı | Ek altyapı yok; Spring `@Scheduled` ile yazılır, kolay test edilir. | Tabloya sorgu yükü bindirmez, gecikme düşüktür, sıra günlükten gelir. |
| Eksisi | Sorgu aralığı kadar gecikme; tablo büyürse indeks ve temizlik gerekir; birden çok örnek çalışıyorsa satırları paylaştırmak gerekir (`SELECT ... FOR UPDATE SKIP LOCKED` ya da bir kilit). | Ayrı bir çalışan sistem (Kafka Connect + Debezium; Kafka Connect, Kafka'ya veri taşıyan bağlayıcıları çalıştıran sistemdir), replikasyon yetkisi, günlük saklama ayarı ve izleme ister. |
| Ne zaman? | Mesaj hacmi düşük ya da orta, ekip küçük. | Hacim yüksek, zaten Kafka işletiliyor. |

Debezium bu iş için hazır bir dönüştürücü sunar: **Outbox Event Router**. Varsayılan tablo sütunları
`id`, `aggregatetype`, `aggregateid`, `type`, `payload`'dır; olay, `aggregatetype` değerine göre
`outbox.event.<aggregatetype>` adlı topic'e (Kafka'da olayların yazıldığı adlandırılmış akış) yönlendirilir. Belgesi, olayın `id` değerinin
tekrar eden mesajları ayıklamak için kullanılabileceğini de söyler. Bu bir ipucudur: outbox tekrarı
ortadan kaldırmaz (Bölüm 3). Varsayılan topic adı ekip kuralına uymuyorsa `route.by.field` ve
`route.topic.replacement` ayarlarıyla değiştirilir ([olay akışı](olay-akisi-kafka.md) §10).

**Gündelik örnek.** Kafedeki çözüm: kasiyer siparişi girdiğinde fiş mutfak kuyruğuna **aynı tuşla**
düşer. Mutfak görevlisi kuyruğu boşaltır. Kasiyer bağırmayı unutamaz, çünkü bağırmak diye ayrı bir adım
yoktur.

**İngilizce adı:** transactional outbox; aktarıcı türleri polling publisher ve transaction log tailing
(CDC: change data capture, değişiklik verisi yakalama).

**Spring tarafı.** `@TransactionalEventListener(phase = AFTER_COMMIT)` ile transaction commit olduktan
sonra mesaj göndermek outbox **değildir**: commit ile gönderim arasında uygulama çökerse olay kaybolur.
Bu yöntem yalnız olayın kaybolmasının kabul edilebildiği yerlerde (önbellek temizliği, bilgi amaçlı
bildirim) yeterlidir. Spring Modulith'in olay yayın kaydı (event publication registry) ise olayı
aynı transaction içinde bir tabloya yazar; tamamlanmamış yayınlar kayıtta kalır ve yeniden gönderilebilir.
Yeniden başlatmada otomatik gönderim `spring.modulith.events.republish-outstanding-events-on-restart` ile
açılır, açmazsan yeniden gönderimi sen tetiklersin. Yani Spring Modulith outbox mantığını uygulama içinde kurar,
ama yeniden denemenin ne zaman yapılacağı senin kararındır.

## Diyagram 1: Çift yazma ve outbox
Solda iki ayrı yazma vardır ve aralarında boşluk kalır. Sağda tek yazma vardır; mesajı ayrı bir
aktarıcı taşır. Aktarıcı çökebileceği için teslim en az bir kezdir.

```svg
<svg viewBox="0 0 640 380" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Solda çift yazma: servis veritabanına ve mesaj aracısına ayrı ayrı yazar, veritabanı commit olur ama mesaj kaybolabilir. Sağda outbox: servis iş satırını ve outbox satırını tek transaction'da yazar, ayrı bir aktarıcı polling ya da CDC ile mesajı aracıya en az bir kez iletir">
  <defs>
    <marker id="vt-ok1" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#1C3247"/></marker>
  </defs>
  <text x="320" y="24" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">İki yazma mı, tek yazma mı?</text>
  <text x="320" y="44" text-anchor="middle" font-size="11.5" fill="#5D7789" font-family="system-ui">aynı iş: siparişi kaydet ve kargoya haber ver</text>
  <rect x="14" y="58" width="300" height="300" rx="10" fill="#FFFFFF" stroke="#BE4433" stroke-width="1.2"/>
  <text x="164" y="80" text-anchor="middle" font-size="13" font-weight="700" fill="#BE4433" font-family="system-ui">Çift yazma (kaçın)</text>
  <rect x="104" y="94" width="120" height="44" rx="8" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
  <text x="164" y="121" text-anchor="middle" font-size="12" font-weight="700" fill="#1C3247" font-family="system-ui">Sipariş servisi</text>
  <rect x="30" y="200" width="120" height="50" rx="8" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
  <text x="90" y="222" text-anchor="middle" font-size="12" font-weight="700" fill="#1C3247" font-family="system-ui">Veritabanı</text>
  <text x="90" y="240" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">1. commit oldu</text>
  <rect x="178" y="200" width="120" height="50" rx="8" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.5"/>
  <text x="238" y="222" text-anchor="middle" font-size="12" font-weight="700" fill="#1C3247" font-family="system-ui">Mesaj aracısı</text>
  <text x="238" y="240" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">2. gitti mi?</text>
  <line x1="140" y1="138" x2="100" y2="194" stroke="#1C3247" stroke-width="1.6" marker-end="url(#vt-ok1)"/>
  <line x1="188" y1="138" x2="228" y2="194" stroke="#1C3247" stroke-width="1.6" stroke-dasharray="5 4" marker-end="url(#vt-ok1)"/>
  <line x1="198" y1="156" x2="218" y2="176" stroke="#BE4433" stroke-width="2.2"/>
  <line x1="218" y1="156" x2="198" y2="176" stroke="#BE4433" stroke-width="2.2"/>
  <text x="164" y="282" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">arada çökme: sipariş var, mesaj yok</text>
  <text x="164" y="302" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">ya da mesaj var, sipariş geri alındı</text>
  <text x="164" y="334" text-anchor="middle" font-size="11" font-weight="700" fill="#BE4433" font-family="system-ui">ortak transaction yok</text>
  <rect x="326" y="58" width="300" height="300" rx="10" fill="#FFFFFF" stroke="#25804C" stroke-width="1.2"/>
  <text x="476" y="80" text-anchor="middle" font-size="13" font-weight="700" fill="#25804C" font-family="system-ui">Transactional outbox</text>
  <rect x="416" y="94" width="120" height="44" rx="8" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
  <text x="476" y="121" text-anchor="middle" font-size="12" font-weight="700" fill="#1C3247" font-family="system-ui">Sipariş servisi</text>
  <line x1="476" y1="138" x2="476" y2="156" stroke="#1C3247" stroke-width="1.6" marker-end="url(#vt-ok1)"/>
  <rect x="346" y="162" width="260" height="78" rx="8" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
  <text x="476" y="180" text-anchor="middle" font-size="11" font-weight="700" fill="#1C3247" font-family="system-ui">Veritabanı · TEK transaction</text>
  <rect x="360" y="190" width="112" height="38" rx="6" fill="#FFFFFF" stroke="#25804C" stroke-width="1.2"/>
  <text x="416" y="213" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">siparis satırı</text>
  <rect x="480" y="190" width="112" height="38" rx="6" fill="#FFFFFF" stroke="#25804C" stroke-width="1.2"/>
  <text x="536" y="213" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">outbox satırı</text>
  <line x1="536" y1="240" x2="536" y2="258" stroke="#1C3247" stroke-width="1.6" marker-end="url(#vt-ok1)"/>
  <rect x="470" y="264" width="140" height="44" rx="8" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.5"/>
  <text x="540" y="282" text-anchor="middle" font-size="11" font-weight="700" fill="#1C3247" font-family="system-ui">Aktarıcı</text>
  <text x="540" y="298" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">polling ya da CDC</text>
  <line x1="470" y1="286" x2="452" y2="286" stroke="#1C3247" stroke-width="1.6" marker-end="url(#vt-ok1)"/>
  <rect x="340" y="264" width="106" height="44" rx="8" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.5"/>
  <text x="393" y="291" text-anchor="middle" font-size="11" font-weight="700" fill="#1C3247" font-family="system-ui">Mesaj aracısı</text>
  <text x="476" y="334" text-anchor="middle" font-size="11" font-weight="700" fill="#25804C" font-family="system-ui">commit olduysa mesaj en az bir kez gider</text>
  <text x="320" y="374" text-anchor="middle" font-size="10.5" fill="#5D7789" font-family="system-ui">Kaynak: Richardson, Transactional Outbox · Debezium, Outbox Event Router</text>
</svg>
```

### 3. En az bir kez teslim: tekrar bir arıza değil, beklenen durumdur
**Sorun.** Outbox aktarıcısı mesajı gönderdi, ama "gönderildi" işaretini yazamadan çöktü. Yeniden
başlayınca satırı hâlâ gönderilmemiş görür ve **tekrar** gönderir. Tüketici tarafında da benzeri olur:
tüketici mesajı işledi, ama aracıya "aldım" onayını (ack ya da Kafka'da offset commit, yani "buraya kadar okudum" kaydı) gönderemeden
çöktü. Aracı mesajı yeniden teslim eder.

**Nasıl çalışır?** Mesajlaşmada üç teslim garantisi konuşulur:
- **En çok bir kez (at-most-once):** önce onayla, sonra işle. Çökersen mesaj kaybolur, ama asla iki kez
  işlenmez.
- **En az bir kez (at-least-once):** önce işle, sonra onayla. Çökersen mesaj yeniden gelir; kaybolmaz,
  ama iki kez gelebilir.
- **Tam bir kez (exactly-once):** her mesajın etkisi tam bir kez oluşur. Bölüm 5'te bunun neyi
  kapsadığını ayrıca konuşacağız.

Kaybetmeyi göze alamayan her sistem pratikte en az bir kezi seçer. O zaman tekrar **bir hata durumu
değil, tasarımın bilinen sonucudur.** Richardson'ın outbox sayfası bunu açıkça yazar: aktarıcı bir
mesajı birden fazla kez yayımlayabilir, bu yüzden tüketici idempotent olmalıdır.

Tekrarın kaynakları çoktur: aktarıcının yeniden gönderimi, üreticinin zaman aşımı sonrası denemesi,
tüketicinin onaydan önce çökmesi, tüketici grubunun yeniden dengelenmesi (rebalance: partition'ların
tüketiciler arasında yeniden dağıtılması), hatalı mesajların elle yeniden oynatılması. Doğru soru "tekrar
gelirse ne olur?" sorusudur.

**Gündelik örnek.** Kargo görevlisi kapını çalıyor, cevap yok, notu bırakıp ertesi gün yine geliyor.
Sen aslında paketi komşudan almıştın. İkinci ziyaret bir arıza değil, "teslim edemedim, tekrar
deneyeceğim" kuralının doğal sonucudur. Önemli olan, aynı paketi iki kez ödememendir.

**İngilizce adı:** at-least-once delivery; tekrar eden mesaj duplicate message.

### 4. Inbox ya da idempotent tüketici
**Sorun.** Tekrar gelecekse tüketici aynı mesajı iki kez işlediğinde zarar oluşmamalı. Richardson'ın
örneği açıktır: `HesaptanDusuldu` (AccountDebited) mesajını her gelişinde bakiyeden düşen tüketici, tekrar
geldiğinde yanlış bakiye üretir.

**Nasıl çalışır?** Üç yol var; çoğu sistemde birlikte kullanılırlar.

**(a) İşlenmiş mesaj tablosu (inbox).** Tüketici transaction'ı açar, önce mesajın kimliğini bir
tabloya ekler, sonra işi yapar, sonra commit eder. Tablonun birincil anahtarı `(tuketici, mesaj_id)`
olduğu için aynı mesaj ikinci kez geldiğinde INSERT çakışır; tüketici transaction'ı geri alır, mesajı
yok sayar ve onaylar. Kritik nokta: **kimlik kaydı ile iş değişikliği aynı transaction'dadır.** Ayrı
transaction'larda olsalar, ikisinin arasında çökme yine tekrar ya da kayıp üretir.

```sql
BEGIN;
INSERT INTO islenmis_mesaj (tuketici, mesaj_id) VALUES ('kargo', :mesajId);
-- birincil anahtar çakışırsa: ROLLBACK, mesajı onayla ve geç
INSERT INTO gonderi (siparis_id, durum) VALUES (:siparisId, 'HAZIRLANIYOR');
COMMIT;
-- ancak bundan sonra aracıya onay (ack / offset commit)
```

**Neden "önce oku, yoksa işle" yetmez?** `SELECT` ile "bu mesajı gördüm mü?" diye bakıp sonra işlemek
iki eşzamanlı teslimde yarışa açıktır: ikisi de "görmedim" okur. Tekrarı engelleyen şey okuma değil,
veritabanının **tekillik kısıtıdır** (unique constraint). Kural: tekrar kontrolünü kısıta yaptır.

**(b) Doğal anahtar.** Bazen ayrı bir tabloya gerek yoktur, çünkü iş verisinin kendisi tekildir. "Bir
siparişin tek bir gönderisi olur" kuralı `UNIQUE(siparis_id)` ile yazılırsa ikinci `SiparisOlusturuldu`
mesajı çift gönderi açamaz. Richardson da işlenmiş kimliklerin ayrı tablo yerine iş varlıklarının
içinde tutulabileceğini söyler.

**(c) Mutlak komut.** "Bakiyeden 100 düş" göreli bir komuttur ve tekrar zarar verir. "Siparişin durumu
ÖDENDİ olsun" mutlak bir komuttur; iki kez uygulamak bir kez uygulamakla aynıdır. Mesaj tasarımını
"şunu ekle" yerine "şu duruma getir" yönüne çekmek çoğu zaman en ucuz idempotentliktir.
[`api-sozlesme-once.md`](api-sozlesme-once.md) §6 aynı fikri HTTP uçları için "çevir değil ayarla" diye
anlatır.

**Inbox tablosunun bakımı.** Tablo sonsuza kadar büyümez: tutma süresi, aracının bir mesajı yeniden
teslim edebileceği en uzun süreden uzun seçilir, eski satırlar zamanlanmış bir işle silinir. Bu süre
bir karardır ve yazılı olmalıdır.

**Gündelik örnek.** Muhasebeci faturaları işlerken her faturanın numarasını bir deftere yazar. Aynı
fatura ikinci kez gelirse numara defterde vardır, ödemez. Defter ile ödemenin aynı anda kayda geçmesi
şarttır: önce ödeyip deftere yazmayı unutursa, ertesi gün aynı faturayı yine öder.

**İngilizce adı:** idempotent consumer; işlenmiş mesaj tablosuna çoğu zaman inbox (gelen kutusu) denir.

### 5. "Tam bir kez" uçtan uca bir özelliktir, broker özelliği değil
**Sorun.** Satıcı belgelerinde "exactly-once" ifadesi sık geçer ve okuyan geliştirici "o zaman
tekrar meselesi bitti" diye düşünür. Bitmez; ifadenin kapsamını okumak gerekir.

**Nasıl çalışır?** Kafka örneğine bakalım. Kafka'nın idempotent üreticisi, üreticinin ağ hatası
sonrası yeniden gönderdiği mesajın aynı partition'a (topic'in sıralı alt parçası) iki kez yazılmasını engeller. Kafka
transaction'ları ise "Kafka'dan oku, işle, Kafka'ya yaz" döngüsünde çıktı mesajlarını ve tüketicinin
offset'ini (okuduğu konum) birlikte commit eder. Kafka Streams bu ikisini `processing.guarantee=exactly_once_v2`
ayarıyla kullanır. Bu güvence gerçektir, ama **Kafka'nın içinde** geçerlidir. Tüketici mesajı alıp
PostgreSQL'e yazıyor, e-posta gönderiyor ya da bir ödeme API'sini çağırıyorsa bu yan etkiler Kafka
transaction'ının dışındadır. Kafka belgeleri de dış sistemlere yazarken o sistemle iş birliği
gerektiğini söyler: örneğin çıktıyı ve offset'i aynı yerde, aynı transaction'da saklamak.

Martin Kleppmann *Designing Data-Intensive Applications* kitabında aynı soruna **uçtan uca argüman**
(end-to-end argument; Saltzer, Reed ve Clark, 1984) ile bakar: bir özelliği tam olarak sağlamanın tek
yolu onu iletişimin iki ucundaki uygulamada sağlamaktır. Alt katmanlar (TCP, aracı, veritabanı) yardım
eder, ama tek başına yetmez. Kleppmann'ın önerisi, isteğin başından sonuna taşınan bir **işlem
kimliği** (operation identifier) üretmek ve bu kimlikle son yazma noktasında tekrarı ayıklamaktır.

Kısacası: **tam bir kez = en az bir kez teslim + her yan etki noktasında idempotentlik.** Bu
denklemin ikinci yarısı senin kodundadır. [`arac-cagrisi-guvenilirligi.md`](arac-cagrisi-guvenilirligi.md)
aynı sonuca "etkin-tek-sefer" (exactly-once effective) adıyla varır.

**Gündelik örnek.** Postane "mektubunuz alıcının posta kutusuna tam bir kez ulaşır" diye garanti
verebilir. Ama alıcı mektubu iki kez okuyup faturayı iki kez öderse, postanenin garantisi bunu
engellemez. Ödeme kararının tekrar kontrolü alıcının masasındadır.

**İngilizce adı:** exactly-once semantics; uygulamadaki karşılığı effectively-once processing.

## Diyagram 2: Tekrar nereden gelir, inbox nerede durdurur?
Mesaj üreticiden tüketiciye en az bir kez gider. Onay kaybolursa aracı aynı mesajı yeniden verir.
Tüketicinin transaction'ı kimlik kaydını ve iş değişikliğini birlikte yazar; ikinci gelişte birincil
anahtar çakışır.

```svg
<svg viewBox="0 0 640 400" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Üretici, mesaj aracısı ve tüketici; tüketici tek transaction'da işlenmiş mesaj kimliğini ve iş değişikliğini yazar, sonra onay gönderir. Onay kaybolursa aracı mesajı yeniden teslim eder; ikinci gelişte birincil anahtar çakışır, tüketici işi atlar ve onaylar">
  <defs>
    <marker id="vt-ok2" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#1C3247"/></marker>
    <marker id="vt-ok2k" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#BE4433"/></marker>
  </defs>
  <text x="320" y="24" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">En az bir kez teslim + idempotent tüketici</text>
  <text x="320" y="44" text-anchor="middle" font-size="11.5" fill="#5D7789" font-family="system-ui">tekrar normaldir; zararı tüketicinin transaction'ı önler</text>
  <rect x="14" y="70" width="130" height="56" rx="8" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
  <text x="79" y="94" text-anchor="middle" font-size="12" font-weight="700" fill="#1C3247" font-family="system-ui">Üretici</text>
  <text x="79" y="112" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">outbox + aktarıcı</text>
  <rect x="190" y="70" width="130" height="56" rx="8" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.5"/>
  <text x="255" y="94" text-anchor="middle" font-size="12" font-weight="700" fill="#1C3247" font-family="system-ui">Mesaj aracısı</text>
  <text x="255" y="112" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">mesaj_id = m-42</text>
  <line x1="144" y1="98" x2="184" y2="98" stroke="#1C3247" stroke-width="1.6" marker-end="url(#vt-ok2)"/>
  <text x="164" y="146" text-anchor="middle" font-size="9.5" fill="#BE4433" font-family="system-ui">yeniden</text>
  <text x="164" y="158" text-anchor="middle" font-size="9.5" fill="#BE4433" font-family="system-ui">gönderim</text>
  <line x1="320" y1="98" x2="362" y2="98" stroke="#1C3247" stroke-width="1.6" marker-end="url(#vt-ok2)"/>
  <text x="341" y="88" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">1. gelir</text>
  <rect x="368" y="60" width="258" height="210" rx="10" fill="#FFFFFF" stroke="#25804C" stroke-width="1.5"/>
  <text x="497" y="80" text-anchor="middle" font-size="12" font-weight="700" fill="#25804C" font-family="system-ui">Tüketici · TEK transaction</text>
  <text x="384" y="106" font-size="11" fill="#1C3247" font-family="system-ui">a. BEGIN</text>
  <text x="384" y="128" font-size="11" fill="#1C3247" font-family="system-ui">b. INSERT islenmis_mesaj (m-42)</text>
  <text x="384" y="150" font-size="11" fill="#1C3247" font-family="system-ui">c. iş değişikliği (gönderi aç)</text>
  <text x="384" y="172" font-size="11" fill="#1C3247" font-family="system-ui">d. COMMIT</text>
  <line x1="378" y1="186" x2="616" y2="186" stroke="#D5DEE5" stroke-width="1"/>
  <text x="384" y="208" font-size="11" font-weight="700" fill="#1C3247" font-family="system-ui">e. aracıya onay (ack)</text>
  <text x="384" y="230" font-size="10.5" fill="#5D7789" font-family="system-ui">onay commit'ten SONRA gider</text>
  <text x="384" y="252" font-size="10.5" fill="#5D7789" font-family="system-ui">commit yoksa onay da yok</text>
  <line x1="368" y1="214" x2="326" y2="122" stroke="#BE4433" stroke-width="1.6" stroke-dasharray="5 4" marker-end="url(#vt-ok2k)"/>
  <text x="300" y="186" text-anchor="end" font-size="10.5" font-weight="700" fill="#BE4433" font-family="system-ui">2. onay kayboldu</text>
  <text x="300" y="202" text-anchor="end" font-size="10.5" fill="#BE4433" font-family="system-ui">aracı m-42'yi yeniden verir</text>
  <rect x="14" y="290" width="300" height="92" rx="10" fill="#FBEAE7" stroke="#BE4433" stroke-width="1.3"/>
  <text x="164" y="312" text-anchor="middle" font-size="12" font-weight="700" fill="#BE4433" font-family="system-ui">Inbox yoksa</text>
  <text x="164" y="334" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">ikinci gönderi açılır</text>
  <text x="164" y="352" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">bakiyeden iki kez düşülür</text>
  <text x="164" y="370" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">müşteriye iki e-posta gider</text>
  <rect x="326" y="290" width="300" height="92" rx="10" fill="#E9F4EE" stroke="#25804C" stroke-width="1.3"/>
  <text x="476" y="312" text-anchor="middle" font-size="12" font-weight="700" fill="#25804C" font-family="system-ui">Inbox varsa</text>
  <text x="476" y="334" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">b. adımında birincil anahtar çakışır</text>
  <text x="476" y="352" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">ROLLBACK, işi atla, yine de onayla</text>
  <text x="476" y="370" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">sonuç: etki tam bir kez</text>
</svg>
```

### 6. Saga: tek transaction'a sığmayan iş
**Sorun.** Bir sipariş üç servise dokunuyor: sipariş servisi siparişi açar, stok servisi ürünü ayırır,
ödeme servisi kartı çeker. Her servisin kendi veritabanı var, ortak transaction yok. Ödeme reddedilirse
açılan sipariş ve ayrılan stok ne olacak?

**Nasıl çalışır?** Saga, büyük işi her biri **kendi servisinde yerel bir transaction** olan adımlara
böler. Her adım commit olur ve bir sonraki adımı tetikler. Bir adım iş kuralı yüzünden başarısız
olursa saga, daha önce commit olmuş adımları **telafi işlemleriyle** ters sırada geri alır. Kavram
Hector Garcia-Molina ve Kenneth Salem'in 1987 tarihli "Sagas" makalesinden gelir; o makalede amaç tek
veritabanındaki uzun süren transaction'ların kilitleri uzun süre tutmasını önlemekti. Mikroservislerde
aynı fikir servisler arası işe uygulanır.

Telafi, veritabanı rollback'i değildir. Rollback "hiç olmamış gibi" yapar; telafi ise **olmuş bir şeyi
iş diliyle geri alan yeni bir kayıttır**: "ödeme iadesi", "stok serbest bırakıldı", "sipariş iptal
edildi". Bu yüzden her telafi de idempotent olmalıdır (iki kez gelen "iade et" iki iade yapmamalı) ve
başarısız olursa yeniden denenebilmelidir.

Richardson adımları üç türe ayırır:
- **Telafi edilebilir adım** (compensatable): sonradan geri alınabilir (siparişi aç, stoğu ayır).
- **Dönüm adımı** (pivot): saga'nın "geri dönüşü olmayan" noktası; başarılı olursa saga sonuna kadar
  gider (ödemeyi çek).
- **Yeniden denenebilir adım** (retriable): dönüm adımından sonra gelir; iş kuralı yüzünden reddedilmez,
  teknik bir hata alırsa başarılı olana kadar yeniden denenir (siparişi onayla).

Bu sıralama bir tasarım kuralı verir: geri alması pahalı ya da imkânsız olan adımı (e-posta göndermek,
kargoya vermek) dönüm adımından **sonraya** koy.

**İki koordinasyon biçimi:**

| | **Orkestrasyon** (orchestration) | **Koreografi** (choreography) |
|---|---|---|
| Kim yönetir? | Bir orkestratör (çoğu zaman sipariş servisi içinde bir saga sınıfı) her adıma komut gönderir, cevabına göre sonrakini seçer. | Merkez yok; her servis bir olayı dinler, kendi işini yapar, yeni bir olay yayımlar. |
| Akış nerede okunur? | Tek bir sınıfta, açıkça. | Servislere dağılmış dinleyicilerde. |
| Artısı | Akış ve telafi sırası tek yerde; test ve izleme kolay. | Az sayıda adımda basit; servisler birbirini tanımaz. |
| Eksisi | Orkestratör fazla iş mantığı toplarsa servisler "aptal" kalır. | Adım sayısı arttıkça kimin neyi tetiklediğini izlemek zorlaşır, döngüsel bağımlılık riski doğar. |

**Saga'da izolasyon yoktur.** ACID (transaction'ın dört güvencesi) içindeki I, yani izolasyon
(eşzamanlı işlemlerin birbirinin yarım sonucunu görmemesi), saga'da kaybolur: bir adım commit olduğu anda
başka işlemler onun ara sonucunu görür. Örneğin stok ayrılmış ama ödeme henüz reddedilmemiş bir anda
başka bir müşteri "stok tükendi" görebilir. Richardson bunun için karşı önlemler sayar; en yaygını
**anlamsal kilit**tir (semantic lock): sipariş `ONAY_BEKLIYOR` durumunda açılır ve başka işlemler bu
durumu görünce ona göre davranır. Saga'yı "dağıtık transaction" sanmak bu yüzden tehlikelidir.

**Gündelik örnek.** Tatil planı: önce otel rezervasyonu, sonra uçak bileti, sonra araç kiralama. Araç
kiralama başarısız olursa bileti ve oteli iptal edersin. İptal "hiç rezervasyon yapılmamış" demek
değildir: otelin defterinde bir rezervasyon ve bir iptal kaydı vardır, bazen de iptal ücreti.

**İngilizce adı:** saga pattern; telafi işlemi compensating transaction.

**Ne zaman gerekmez?** En iyi saga, hiç gerekmeyen saga'dır. İş tek transaction'da tutarlı kalmak
zorundaysa ve bu üç adım aynı ekibin elindeyse, verisini aynı servis sınırında tutmak çoğu zaman
daha ucuzdur ([`ddd-stratejik-tasarim.md`](ddd-stratejik-tasarim.md) §6,
[`mikroservis-monolit-hatalar.md`](mikroservis-monolit-hatalar.md)).

## Diyagram 3: Orkestrasyonlu saga ve telafi
Üst sıra ileri adımlardır; her biri kendi servisinde yerel bir transaction'dır. Ödeme reddedilince
orkestratör alt sıradaki telafileri ters sırada çalıştırır.

```svg
<svg viewBox="0 0 640 372" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Orkestrasyonlu saga: orkestratör sırayla siparişi açar, stoğu ayırır ve ödemeyi çeker. Ödeme reddedilince stoğu serbest bırakır ve siparişi iptal eder; telafiler ters sırada çalışır ve her biri idempotenttir">
  <defs>
    <marker id="vt-ok3" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#1C3247"/></marker>
    <marker id="vt-ok3k" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#BE4433"/></marker>
  </defs>
  <text x="320" y="24" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">Saga: ileri adımlar ve telafi</text>
  <text x="320" y="44" text-anchor="middle" font-size="11.5" fill="#5D7789" font-family="system-ui">her kutu kendi servisinde yerel bir transaction</text>
  <rect x="190" y="58" width="260" height="40" rx="8" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.5"/>
  <text x="320" y="83" text-anchor="middle" font-size="12" font-weight="700" fill="#1C3247" font-family="system-ui">Orkestratör (sipariş saga'sı)</text>
  <rect x="30" y="130" width="160" height="58" rx="8" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
  <text x="110" y="153" text-anchor="middle" font-size="12" font-weight="700" fill="#1C3247" font-family="system-ui">T1 · Sipariş aç</text>
  <text x="110" y="172" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">ONAY_BEKLIYOR</text>
  <rect x="240" y="130" width="160" height="58" rx="8" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
  <text x="320" y="153" text-anchor="middle" font-size="12" font-weight="700" fill="#1C3247" font-family="system-ui">T2 · Stok ayır</text>
  <text x="320" y="172" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">telafi edilebilir</text>
  <rect x="450" y="130" width="160" height="58" rx="8" fill="#FBEAE7" stroke="#BE4433" stroke-width="1.5"/>
  <text x="530" y="153" text-anchor="middle" font-size="12" font-weight="700" fill="#1C3247" font-family="system-ui">T3 · Ödeme çek</text>
  <text x="530" y="172" text-anchor="middle" font-size="10" fill="#BE4433" font-family="system-ui">dönüm adımı · REDDEDİLDİ</text>
  <line x1="190" y1="159" x2="234" y2="159" stroke="#1C3247" stroke-width="1.6" marker-end="url(#vt-ok3)"/>
  <line x1="400" y1="159" x2="444" y2="159" stroke="#1C3247" stroke-width="1.6" marker-end="url(#vt-ok3)"/>
  <line x1="280" y1="98" x2="140" y2="126" stroke="#4F46E5" stroke-width="1.2" stroke-dasharray="4 3"/>
  <line x1="320" y1="98" x2="320" y2="126" stroke="#4F46E5" stroke-width="1.2" stroke-dasharray="4 3"/>
  <line x1="360" y1="98" x2="500" y2="126" stroke="#4F46E5" stroke-width="1.2" stroke-dasharray="4 3"/>
  <rect x="30" y="236" width="160" height="58" rx="8" fill="#FFFFFF" stroke="#BE4433" stroke-width="1.5" stroke-dasharray="5 3"/>
  <text x="110" y="259" text-anchor="middle" font-size="12" font-weight="700" fill="#1C3247" font-family="system-ui">C1 · Sipariş iptal</text>
  <text x="110" y="278" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">durum: IPTAL</text>
  <rect x="240" y="236" width="160" height="58" rx="8" fill="#FFFFFF" stroke="#BE4433" stroke-width="1.5" stroke-dasharray="5 3"/>
  <text x="320" y="259" text-anchor="middle" font-size="12" font-weight="700" fill="#1C3247" font-family="system-ui">C2 · Stoğu bırak</text>
  <text x="320" y="278" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">ayrım kaydını kapat</text>
  <line x1="530" y1="188" x2="404" y2="258" stroke="#BE4433" stroke-width="1.6" marker-end="url(#vt-ok3k)"/>
  <line x1="240" y1="265" x2="196" y2="265" stroke="#BE4433" stroke-width="1.6" marker-end="url(#vt-ok3k)"/>
  <text x="520" y="236" font-size="10.5" font-weight="700" fill="#BE4433" font-family="system-ui">telafi</text>
  <text x="520" y="250" font-size="10.5" font-weight="700" fill="#BE4433" font-family="system-ui">ters sırada</text>
  <text x="110" y="218" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">T1'in telafisi</text>
  <text x="320" y="218" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">T2'nin telafisi</text>
  <rect x="14" y="312" width="612" height="48" rx="8" fill="#FFFFFF" stroke="#5D7789" stroke-width="1.2"/>
  <text x="320" y="332" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">Telafi rollback değildir: olmuş bir şeyi iş diliyle geri alan YENİ bir kayıttır.</text>
  <text x="320" y="350" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">Her telafi idempotent olmalı ve başarısız olursa yeniden denenebilmelidir.</text>
</svg>
```

### 7. Uzak çağrıyı transaction'ın ve kilidin dışında tut
**Sorun.** Spring'de en kolay yazılan kod şudur: `@Transactional` bir servis metodu sipariş satırını
günceller, sonra aynı metodun içinde ödeme API'sine HTTP isteği atar, sonra sonucu kaydeder. Kod
doğru görünür ama üç sorun taşır:

1. **Bağlantı havuzu tükenir.** Transaction açık olduğu sürece bir veritabanı bağlantısı meşguldür. Dış
   API 5 saniye cevap vermezse bağlantı 5 saniye boyunca hiçbir iş yapmadan tutulur. Yük arttığında
   havuz (HikariCP gibi) dolar ve dış API ile hiç ilgisi olmayan istekler de bağlantı bekler.
2. **Kilitler uzar.** Güncellenen satırın kilidi commit'e kadar tutulur. Aynı satıra dokunan başka
   istekler dış API'nin hızında sıraya girer.
3. **Tutarlılık yine bozulur.** Ödeme API'si başarılı döner, sonra commit başarısız olur (kısıt
   ihlali, bağlantı kopması). Para çekilmiştir, veritabanında iz yoktur. Bu, kılık değiştirmiş bir
   çift yazmadır.

**Nasıl çalışır?** İşi üç parçaya böl:
- **Transaction 1:** niyeti kaydet ("ödeme başlatıldı", bir işlem kimliği üret) ve commit et.
- **Uzak çağrı:** transaction dışında, aynı işlem kimliğini idempotentlik anahtarı olarak göndererek.
- **Transaction 2:** sonucu kaydet. Çağrı belirsiz biterse (zaman aşımı) kayıt "belirsiz" kalır ve bir
  mutabakat işi (reconciliation: durumu yetkili kaynaktan yeniden okuyup karşılaştırma) daha sonra
  dış sistemden sonucu sorar.

Dış etkinin mutlaka olması gerekiyorsa ve hemen olması şart değilse daha basit yol outbox'tır: niyet
outbox satırı olarak yazılır, aktarıcı çağrıyı yapar.

**Gündelik örnek.** Bankada gişede sıradasın. Memur senin işlemini açıp, başka bir şubeyi telefonla
arayıp beklemeye başlarsa arkandaki herkes bekler. Doğrusu: memur talebini forma yazıp numara verir,
telefonu ayrıca açar, sonucu forma sonradan işler.

**İngilizce adı:** yerleşik tek bir adı yok; belirsiz sonuç için unknown outcome, mutabakat için
reconciliation denir.

### 8. Zaman aşımı, yeniden deneme ve devre kesici: idempotentlikle birlikte tasarla
**Sorun.** Dayanıklılık (resilience) kütüphaneleri üç aracı ayrı ayrı sunar ve geliştirici çoğu zaman
onları ayrı ayrı ayarlar. Oysa üçü aynı soruya bağlıdır: **bu çağrıyı tekrar yapmak güvenli mi?**

**Zaman aşımı (timeout)** bir çağrıyı sonsuza kadar beklememek içindir. Bağlantı kurma zaman aşımı
(connect timeout) ile okuma zaman aşımını (read timeout) ayrı düşün: bağlantı kurulamadıysa istek
karşıya hiç ulaşmamıştır; okuma zaman aşımında ise istek karşıda **işlenmiş olabilir**. Okuma zaman
aşımı "başarısız oldu" değil, **"sonucu bilinmiyor"** demektir. Bu tek ayrım, yeniden deneme
kararının temelidir.

**Yeniden deneme (retry)** geçici hatayı tolere etmek içindir, ama yalnız iki koşulda güvenlidir: işlem
idempotentse (doğası gereği ya da idempotentlik anahtarıyla) ya da isteğin karşıya ulaşmadığı
kesinse. Üç kural daha eklenir:
- **Geri çekilme ve jitter.** Beklemeler üstel büyür (exponential backoff) ve rastgele bir pay
  (jitter) eklenir; yoksa binlerce istemci aynı anda yeniden saldırır. AWS Builders' Library bu
  konuyu ayrıntılı işler.
- **Katmanlar çarpılır.** Ağ geçidi 3 kez, servis 3 kez, HTTP istemcisi 3 kez deniyorsa dipteki
  servis tek bir kullanıcı isteği için 27 çağrı görebilir. Yeniden denemeyi **tek bir katmanda** yap.
- **Toplam süre bütçesi.** Deneme sayısı yerine toplam süreyi sınırla. Kullanıcının tarayıcısı 30
  saniyede vazgeçiyorsa, arka uçta 60 saniye deneme yapmak yalnız kaynak harcar.

**Devre kesici (circuit breaker)** sürekli başarısız olan bir bağımlılığa çağrı yapmayı keser. Üç
durumu vardır: **kapalı** (çağrılar geçer, hatalar sayılır), **açık** (eşik aşılınca çağrılar hiç
yapılmadan hemen başarısız olur), **yarı açık** (bekleme süresinden sonra birkaç deneme çağrısına izin
verilir; başarılıysa kapanır). Açıkken ne döneceğin bir **yedek davranış** (fallback) kararıdır:
önbellekteki son değer, varsayılan cevap ya da açık bir "şu an hizmet yok" hatası. "Yedek davranış
yok" da bir karardır ve yazılmalıdır.

**Birlikte nasıl dizilir?** Resilience4j'nin Spring Boot belgesi, annotation'larla (`@Retry` gibi
işaretler) kullanıldığında varsayılan sırayı dıştan içe şöyle verir: Retry, CircuitBreaker, RateLimiter,
TimeLimiter, Bulkhead, sonra asıl çağrı. Yani her deneme devre kesiciden geçer, devre açıksa deneme
anında düşer ve zaman sınırı her denemeye ayrı uygulanır (`@TimeLimiter` annotation'ı
yalnız `CompletableFuture` gibi asenkron dönüş türü olan metotlarda çalışır). Sırayı değiştirmek davranışı değiştirir;
varsayılanı bilerek kabul et.

**Gündelik örnek.** Bir arkadaşını arıyorsun. Telefon çalmıyorsa (bağlantı yok) hemen yeniden
arayabilirsin, mesaj ona ulaşmadı. Telefonu açtı, "tamam, akşam 8'de" dedi ve hat koptu (okuma zaman
aşımı): yeniden arayıp "akşam 8'e bir buluşma daha ekle" dersen iki buluşma olur; "akşam 8 buluşmamız
geçerli, değil mi?" dersen olmaz. Arkadaşın üç gündür hiç açmıyorsa her saat aramayı bırakırsın
(devre açık), arada bir denersin (yarı açık).

**İngilizce adları:** timeout, retry with exponential backoff and jitter, circuit breaker, fallback,
retry budget.

### 9. Servisler arası hata sözleşmesi: tekrar denenebilir mi, kalıcı mı?
**Sorun.** İstemci yeniden denemeye karar verebilmek için hatanın türünü bilmelidir. Hata gövdesi her
servis için farklıysa ya da her şey `500` dönüyorsa istemci ya hiç denemez ya her şeyi dener; ikisi de
yanlıştır.

**Nasıl çalışır?** Hata sözleşmesi hataları en az iki sınıfa ayırır:

| Sınıf | Tipik HTTP kodu | İstemci ne yapar? |
|---|---|---|
| **Geçici** (retryable) | 503 (hizmet yok), 502/504 (ağ geçidi), 429 (hız sınırı, `Retry-After` ile), bağlantı hatası | Geri çekilerek ve bütçe içinde yeniden dener; 429'da `Retry-After` süresine uyar. |
| **Kalıcı** (permanent) | 400 (biçim hatası), 401/403 (yetki), 404, 422 (iş kuralı) | Denemez; aynı istek aynı sonucu verir. İsteği ya da durumu değiştirmek gerekir. |
| **Belirsiz** | okuma zaman aşımı, bağlantı cevap ortasında koptu, bazı 500'ler | Yalnız idempotent işlemlerde ya da aynı anahtarla dener; değilse önce mutabakat. |
| **Çakışma** | 409 (ör. aynı anahtar farklı gövdeyle, ya da işlem hâlâ sürüyor) | Duruma bakar: aynı anahtar başka gövdeyle geldiyse istemci hatasıdır; işlem sürüyorsa bekleyip yeniden sorar. |

HTTP kodu tek başına yetmeyebilir: 500 bazen geçici bir arızadır, bazen kalıcı bir hatadır. Bu yüzden
birçok ekip hata gövdesine makinenin okuyacağı bir alan koyar: bir hata kodu (`errorCode`) ve gerekirse
açık bir "tekrar denenebilir" bilgisi. RFC 9457 Problem Details biçimi bu ek alanlara izin verir;
biçimin kendisi [`api-sozlesme-once.md`](api-sozlesme-once.md) §3'te anlatıldı. İki uyarı:
- Var olan bir servisin hata sözleşmesi istemcilerin bağımlı olduğu bir sözleşmedir. Daha iyisini
  gördün diye sessizce değiştirmek, istemcileri (örneğin mobil uygulamaları) kırar; geçiş ayrı ve sürümlenmiş bir iştir.
- "Tekrar denenebilir" bilgisi bir **ipucudur**, karar değil. Asıl karar işlemin idempotent olup
  olmadığına göre istemcide verilir. [`arac-cagrisi-guvenilirligi.md`](arac-cagrisi-guvenilirligi.md)
  §3 aynı uyarıyı AI araçlarının `retryable` alanı için yapar.

**Gündelik örnek.** Kargo takip sayfasındaki iki mesaj: "Şube şu an yoğun, yarın tekrar deneyin"
(geçici) ve "Bu adres sistemimizde yok" (kalıcı). İkincisini her gün tekrar sormak işe yaramaz;
adresi düzeltmen gerekir.

**İngilizce adı:** transient vs permanent errors; retryable error classification.

### 10. ORM tuzakları (kısa)
Bu bölüm JPA ve Hibernate kullanan projeler içindir. Veri tutarlılığı konuşulurken bu tuzaklar,
desenler kadar sık hata üretir.

- **Kalıcılık bağlamı eski veri gösterir.** JPA'nın kalıcılık bağlamı (persistence context: bir
  transaction boyunca yüklenen nesnelerin tutulduğu bellek alanı) aynı kimlikli nesneyi ikinci kez
  veritabanından okumaz, bellekteki kopyayı verir. Aynı transaction içinde bir toplu JPQL
  `UPDATE` ya da yerel SQL ile satırı değiştirirsen, bellekteki nesne eski kalır. Spring Data JPA'da
  `@Modifying(clearAutomatically = true)` bağlamı temizler; ya da `EntityManager.refresh` kullanılır.
  Inbox kontrolünü bu yüzden belleğe değil, veritabanı kısıtına bırak.
- **Atanmış kimlikle `save` beklenmedik `merge` yapar.** Spring Data JPA'nın `save` metodu nesne
  "yeni" ise `persist`, değilse `merge` çağırır. Yeniliği varsayılan olarak şöyle anlar: sarmalayıcı türde
  (`Long` gibi) bir `@Version` alanı varsa onun `null` olmasına, yoksa kimlik alanının `null` olmasına bakar. Kimliği kendin atadıysan (UUID, olay kimliği) nesne yeni sayılmaz; `merge`
  önce bir `SELECT` yapar ve kayıt yoksa ekler. Sonuç: her eklemede gereksiz bir sorgu ve "tekrarsa
  hata versin" beklediğin yerde sessiz bir güncelleme. Çözüm: `Persistable` arayüzünü uygulayıp
  `isNew()` kararını açıkça vermek ya da sarmalayıcı türde bir `@Version` alanı eklemek (ilkel `long` sürüm alanı bu işe
  yaramaz).
- **N+1 sorgu.** Bir listeyi çekip her elemanın tembel (lazy) ilişkisine erişmek, 1 liste sorgusu + N
  ayrı sorgu üretir. Geliştirme verisinde fark edilmez, üretimde gecikmeyi katlar. `JOIN FETCH`,
  `@EntityGraph` ya da toplu getirme (batch fetch) ayarıyla çözülür; testte sorgu sayısını ölçmek
  erken yakalar.
- **Ara flush'lar toplu eklemeyi bozar.** Hibernate'in JDBC toplu yazması (batching) için
  `hibernate.jdbc.batch_size` gerekir, ama tek başına yetmez. Kimlik üretimi `IDENTITY` ise Hibernate
  her satırın kimliğini öğrenmek için hemen INSERT yapar ve ekleme toplu yazılmaz. Döngü içinde bir
  sorgu çalıştırmak da otomatik flush tetikleyip toplu işi böler.

### 11. Bu depoda ne var, ne yok? (SokratAI, doğrulanmış)
Bu bölüm bir **gerçek tespitidir** (2026-12-03 depo durumu): SokratAI küçük, tek süreçli bir uygulamadır
ve yukarıdaki desenlerin çoğuna ihtiyaç duymaz. Aşağıdakiler aynı fikirlerin küçük ölçekteki karşılıklarıdır.

- **Mesaj aracısı yok, outbox ve saga yok.** `pom.xml` içinde Kafka ya da RabbitMQ bağımlılığı yoktur.
  Uygulama tek bir Spring Boot süreci ve tek bir Docker imajıdır (ADR-0018). Veri erişimi JPA değil,
  Spring Data JDBC ve `JdbcTemplate`'tir; bu yüzden §10'daki Hibernate tuzaklarının çoğu bu depoda yoktur.
- **Hedef durumu ayarlayan uç: `POST /api/gorev/durum`.** ADR-0016'ya göre görev işaretleme eskiden
  durumu **tersine çeviriyordu** (toggle): zaman aşımı sonrası tekrar denenen istek işareti geri
  alıyordu. Karar "çevir" yerine "ayarla" oldu: istek `{hafta, gun, gorevIndex, tamamlandi}` taşır ve
  aynı çağrı N kez aynı sonucu bırakır. Bu, §4(c)'deki mutlak komutun ta kendisidir.
  `IlerlemeService.gorevDurumuAyarla` eşzamanlı ilk ayarlamada
  `UNIQUE(kullanici_id, hafta, gun, gorev_index)` çakışmasını yakalar, satırı bir kez yeniden okuyup
  ayarlar. Doğal anahtar (§4b) burada tekrarı veritabanına engelletir.
- **Bilinçli kabul edilen risk.** Aynı ADR, MCP aracı `statik_quiz_kaydet`'in tekrar denenince ikinci
  bir deneme satırı yazacağını kabul eder: tablo bilinçli olarak yalnız-ekle bir deneme günlüğüdür ve
  etki istatistikte bir fazla denemedir. Yeniden açma koşulu da yazılıdır. İdempotentlik her yerde
  zorunlu değildir; nerede vazgeçtiğini yazmak zorunludur.
- **Bekçi INSERT ile yarışsız silme.** `ZiyaretciTemizlikService` her gece sunucu saatiyle 03:30'da (`@Scheduled`)
  çalışır. ADR-0017'nin Faz 17.3 ekine göre yetim taraması, `ziyaretci` satırı olmayan kimliklerin
  verisini siler. Her yetimin transaction'ı bir **okumayla değil, INSERT'le** başlar
  (`ZiyaretciRepo.yetimBekcisiEkle`): ziyaretçi arada geri gelip satır açtıysa birincil anahtar
  çakışır, transaction geri alınır, hiçbir şey silinmez. Eklenirse satır commit'e kadar kilitli kalır ve
  eşzamanlı yazma bekler. §4'teki "tekrar kontrolünü okumaya değil kısıta yaptır" kuralının aynısıdır.
- **Kilit yok, çünkü tek örnek ve idempotent iş.** Çok örnekli sistemlerde zamanlanmış işlerin çoğu aynı
  anda iki örnekte çalışmamalıdır; bunun için ShedLock gibi bir dağıtık kilit kullanılır. ADR-0017 §8 bunu bilinçli olarak uygulamaz: site tek
  JVM'dir ve iş idempotenttir (iki kez çalışsa ikinci tur silinecek satır bulamaz). Site birden çok
  örneğe çıkarsa karar yeniden açılır.
- **Geçici ve kalıcı hata ayrımı, süre bütçesiyle.** `ai/AiYapilandirma` LLM sağlayıcısına yapılan
  çağrıda yalnız geçici hataları yeniden dener: 5xx (`TransientAiException`) ve bağlantı ya da zaman
  aşımı hatası (`ResourceAccessException`). 4xx hataları, 429 dahil, bilinçli olarak hiç
  denenmez (`ai/AiYapilandirma`); bu, §9'daki genel tablodan bir sapmadır. Bekleme 1 saniyeden
  başlar, iki katına çıkar, en çok 4 saniyedir; yeni deneme yalnız ilk denemenin başından itibaren 30
  saniye içinde başlar. Bağlantı zaman aşımı 5, okuma zaman aşımı 120 saniyedir ve en kötü durum (30 sn pencere +
  2 sn bekleme + 5 sn bağlantı + 120 sn okuma = 157 sn) ön yüzün 180 saniyelik sınırının altında kalacak biçimde hesaplanmıştır (§8'deki
  toplam süre bütçesi). Okuma zaman aşımı 30 saniyelik pencereyi zaten aştığı için pratikte yeniden
  denenmez; bu da §8'deki "okuma zaman aşımı = sonucu bilinmiyor" kuralına uyar. Hatalar tek bir noktada (`ai/AiHataCevirici`) uygulamanın kendi hata türlerine
  çevrilir. Bu depoda devre kesici **yoktur**; çağrı ziyaretçinin kendi anahtarıyla yapılan bir sohbettir
  ve yedek davranış, kullanıcıya açık bir hata mesajıdır.
- **Kendi hız sınırı `Retry-After` ile.** Sitedeki hız sınırı aşıldığında `web/HizSiniriInterceptor`
  429 ve `Retry-After` başlığı döner: §9'daki geçici hata sözleşmesinin sunucu tarafı.

### 12. ⚠️ ZORUNLU ŞERH: "Kutudan çıktığı gibi tam bir kez" ve benzeri vaatler
Bu konuda satıcı cümleleri teknik olarak doğru bir çekirdek taşır, ama kapsamı genelde söylenmez.

**"Platformumuz exactly-once teslim sağlar."** Çoğu zaman doğru olan şudur: platformun **kendi
sınırları içinde** (aracıya yazma, aracıdan okuyup yine aracıya yazma) tekrar ayıklanır. Senin
veritabanına, e-posta sağlayıcına ya da ödeme API'sine yapılan yan etki bu garantinin dışındadır (§5).
Soru şu olmalı: "Benim tüketicim çökerse, yan etkim iki kez olur mu?" Cevap çoğu zaman "evet, senin
idempotentliğine bağlı"dır.

**"CDC ile sıfır gecikme, sıfır kayıp."** CDC tek yazma noktası sağlar ve kaybı ciddi biçimde azaltır,
ama akış yakın gerçek zamanlıdır, anlık değil. Bağlayıcı (connector) durursa ya da günlük saklama
süresi aşılırsa olay yeniden okunamayabilir; yeniden başlatmada tekrar da olabilir. İzleme ve
idempotent tüketici yine gerekir.

**"Saga kütüphanemizle dağıtık transaction'lar artık kolay."** Kütüphane akışı ve telafi sırasını
yönetir. Ama saga bir transaction değildir: izolasyon yoktur (§6) ve telafi işlemlerinin anlamını,
idempotentliğini ve dönüm adımının yerini kütüphane değil iş tasarımı belirler.

**"Outbox kütüphanesini ekle, tutarlılık sorunu biter."** Outbox yalnız **gönderen** tarafın çift
yazmasını çözer. Teslim yine en az bir kezdir; tüketici idempotent değilse sorun sadece bir sonraki
servise taşınmış olur.

**"AI ajanımız hataları akıllıca yeniden dener."** Ajan, bir aracın idempotent olup olmadığını kodu
okumadan bilemez; araç tanımındaki ipuçları da güvenilir sayılmamalıdır
([`arac-cagrisi-guvenilirligi.md`](arac-cagrisi-guvenilirligi.md) §3). Ajanın yeniden denemesini
güvenli kılan, aracın arkasındaki servisin idempotentliğidir; zekâsı değil.

### Bu programdaki ilgili kaynaklar
- [`hafta11-ddia-veri-yogun.md`](hafta11-ddia-veri-yogun.md): kayıt sistemi, türetilmiş veri, çift yazma
  ve CDC; bu metnin §1 ve §2'sinin arka planı.
- [`arac-cagrisi-guvenilirligi.md`](arac-cagrisi-guvenilirligi.md): AI araç çağrısında idempotentlik
  anahtarı, parmak izi, outbox, yeniden deneme sınıfları ve `gorev_isaretle` laboratuvarı.
- [`api-sozlesme-once.md`](api-sozlesme-once.md): HTTP düzeyinde idempotentlik, `Idempotency-Key`
  taslağı, RFC 9457 hata modeli ve 400/422 ayrımı.
- [`mikroservis-monolit-hatalar.md`](mikroservis-monolit-hatalar.md): paylaşılan veritabanı, dağıtık
  monolit ve saga'nın ne zaman gerektiği.
- [`ddd-stratejik-tasarim.md`](ddd-stratejik-tasarim.md): transaction ihtiyacının servis sınırını nasıl
  belirlediği ve bağlam haritası.
- [`teslimat-hatti-gozlemlenebilirlik.md`](teslimat-hatti-gozlemlenebilirlik.md): tek replika kuralı ve gece
  temizliğinin neden kilitsiz çalışabildiği; §11'deki tek örnek varsayımının dağıtım tarafı.
- [`olay-akisi-kafka.md`](olay-akisi-kafka.md): Kafka'da sıra, teslim garantileri, tüketici ayarları ve retry
  topic; §3 ve §5'in Kafka tarafı.
- [`terim-sozlugu.md`](terim-sozlugu.md): programın Türkçe-İngilizce terim sözlüğü.

## Öz-sınav (kendini test et)
1. Çift yazma sorununu bir sipariş ve bir Kafka mesajı örneğiyle anlat. Hangi üç kötü senaryo oluşur?
   2PC neden çoğu zaman çözüm sayılmaz?
2. Transactional outbox'ın sağladığı güvence nedir? Neden teslim yine de "tam bir kez" değildir?
3. Polling ile CDC aktarıcısını iki artı ve bir eksiyle karşılaştır. Hangisini ne zaman seçersin?
4. `@TransactionalEventListener(phase = AFTER_COMMIT)` neden outbox değildir? Hangi durumda yeterlidir?
5. En çok bir kez ile en az bir kez teslimin farkını "onay işten önce mi sonra mı" sorusuyla açıkla.
   Tekrarın beş kaynağını say.
6. Idempotent tüketicide mesaj kimliği kaydı ile iş değişikliği neden aynı transaction'da olmalı?
   "Önce SELECT ile bak, yoksa işle" neden yetmez?
7. Doğal anahtar ve mutlak komut ile idempotentliğe birer örnek ver.
8. Kafka'nın exactly-once güvencesi neyi kapsar, neyi kapsamaz? Uçtan uca argüman bu konuda ne söyler?
9. Saga'da telafi işlemi ile veritabanı rollback'i arasındaki fark nedir? Dönüm adımı nedir ve geri
   alınması zor adımlar nereye konmalıdır?
10. Orkestrasyon ile koreografiyi karşılaştır. Saga'da izolasyon neden yoktur ve anlamsal kilit bunu
    nasıl hafifletir?
11. `@Transactional` bir metodun içinde dış API çağırmanın üç sorunu nedir? Önerilen üç parçalı akışı
    anlat.
12. Okuma zaman aşımı neden "başarısız oldu" değil "sonucu bilinmiyor" demektir? Katmanlı yeniden
    denemelerin çarpılması ne demektir?
13. Hata sözleşmesinde geçici, kalıcı ve belirsiz hatalara birer HTTP örneği ver. "Tekrar denenebilir"
    alanı neden bir karar değil ipucudur?
14. **Şerh sorusu:** Bir satıcı "kutudan çıktığı gibi exactly-once, outbox ve saga desteği; tutarlılık
    sorunu bitti" diyor. SokratAI gibi aracısız bir uygulamada ve çok servisli bir sistemde bu cümleyi
    nasıl değerlendirirsin?

### Cevap anahtarı (önce kendin cevapla, sonra bak)
1. Sipariş kaydedilip mesaj gönderilmeden çökme (sipariş var, mesaj yok); mesaj gidip transaction'ın
   geri alınması (mesaj var, sipariş yok); gönderimde zaman aşımı (bilinmiyor, tekrar gönderirsen çift).
   2PC: birçok aracı XA desteklemez, koordinatör çökünce kilitler bekler, sistemler sıkı bağlanır.
2. Mesaj ancak ve ancak iş transaction'ı commit olursa gönderilir. Aktarıcı gönderip işaretlemeden
   çökebilir; yeniden başlayınca aynı satırı tekrar gönderir, yani teslim en az bir kezdir.
3. Polling: ek altyapı yok ve kolay test edilir; ama sorgu aralığı kadar gecikme ve tablo bakımı ister.
   CDC: düşük gecikme ve tabloya sorgu yükü yok; ama Kafka Connect, replikasyon yetkisi ve izleme ister.
   Düşük-orta hacim ve küçük ekipte polling, zaten Kafka işletilen yüksek hacimde CDC.
4. Commit ile gönderim arasında uygulama çökerse olay kaybolur; olay hiçbir tabloya yazılmamıştır.
   Olayın kaybı kabul edilebiliyorsa (önbellek temizliği, bilgi amaçlı bildirim) yeterlidir.
5. Önce onaylayıp sonra işlersen çökme mesajı kaybettirir (en çok bir kez); önce işleyip sonra
   onaylarsan çökme mesajı yeniden getirir (en az bir kez). Kaynaklar: aktarıcının yeniden gönderimi,
   üreticinin zaman aşımı sonrası denemesi, tüketicinin onaydan önce çökmesi, grup yeniden dengelemesi,
   elle yeniden oynatma.
6. Ayrı olurlarsa aralarındaki çökme ya işi yapılmış ama kaydı olmayan (tekrar işlenir) ya da kaydı olup
   işi yapılmamış (kaybolur) bir durum bırakır. SELECT iki eşzamanlı teslimde ikisine de "görmedim"
   der; tekrarı engelleyen tekillik kısıtıdır.
7. Doğal anahtar: `UNIQUE(siparis_id)` ile bir siparişe tek gönderi; SokratAI'da
   `UNIQUE(kullanici_id, hafta, gun, gorev_index)`. Mutlak komut: "durum ÖDENDİ olsun" ya da
   `POST /api/gorev/durum` ile `tamamlandi: true`; "bakiyeden 100 düş" ise göreli ve tehlikelidir.
8. Kapsar: üreticinin aynı partition'a çift yazmaması ve Kafka'dan okuyup Kafka'ya yazma döngüsünde çıktı ile
   offset'in birlikte commit edilmesi. Kapsamaz: veritabanı, e-posta, HTTP gibi dış yan etkiler.
   Uçtan uca argüman: garanti, iletişimin uçlarındaki uygulamada (işlem kimliğiyle tekrar ayıklama)
   sağlanmadıkça alt katmanlar tek başına yetmez.
9. Rollback işlemi hiç olmamış gibi yapar; telafi olmuş bir şeyi iş diliyle geri alan yeni bir kayıttır (iade,
   iptal) ve kendisi de idempotent olmalıdır. Dönüm adımı, başarılı olursa saga'nın sonuna kadar
   gitmesini sağlayan adımdır; geri alınması zor adımlar (e-posta, kargo) ondan sonraya konur.
10. Orkestrasyon: akış tek sınıfta, izlemesi kolay, ama orkestratör fazla mantık toplayabilir.
    Koreografi: merkez yok, az adımda basit, adım arttıkça izlemesi zor. Her yerel adım hemen commit
    olduğu için ara sonuçlar görünür; anlamsal kilit (ör. `ONAY_BEKLIYOR` durumu) başkalarına "bu kayıt
    henüz kesin değil" bilgisini verir.
11. Bağlantı havuzunun tükenmesi, satır kilitlerinin dış API hızında uzaması, dış çağrı başarılıyken
    commit'in başarısız olması. Akış: transaction 1'de niyeti ve işlem kimliğini kaydet; transaction
    dışında aynı kimlikle çağır; transaction 2'de sonucu yaz, belirsizse mutabakata bırak.
12. İstek karşıya ulaşıp işlenmiş, yalnız cevap gelmemiş olabilir. Her katman kendi denemesini yaparsa
    sayılar çarpılır (3 × 3 × 3 = 27 çağrı); yeniden deneme tek katmanda yapılmalıdır.
13. Geçici: 503, 429 (`Retry-After` ile). Kalıcı: 400, 404, 422. Belirsiz: okuma zaman aşımı. Asıl
    karar işlemin idempotent olup olmadığına bağlıdır; "tekrar denenebilir" diyen bir alan idempotent
    olmayan bir yazmayı güvenli kılmaz.
14. Aracısız tek süreçli bir uygulamada outbox ve saga'ya gerek yoktur; asıl iş tek transaction ve
    idempotent uçlardır (SokratAI'da `POST /api/gorev/durum`, bekçi INSERT). Çok servisli sistemde
    "exactly-once" çoğu zaman yalnız aracının içini kapsar; outbox gönderen tarafı çözer, tüketici yine
    idempotent olmalıdır; saga kütüphanesi izolasyon ve telafi anlamını tasarlamaz. Sorun bitmez, sorumluluk
    yer değiştirir.

## Kaynak ve lisans
Bu metin **özgün Türkçe çalışma metnidir, çeviri değildir.** Aşağıdaki kaynaklardan yararlanılarak
yazıldı; kısa ifadeler dışında metin kopyalanmadı. SokratAI bölümü bu deponun 2026-12-03 durumuna
dayanır. Örnek kod parçaları bu metin için yazıldı.
- **Chris Richardson, microservices.io desen kataloğu** (2026-12-03'te okundu):
  - Transactional Outbox: https://microservices.io/patterns/data/transactional-outbox.html ; sorun
    tanımı, 2PC'nin dışlanması, "commit olursa gönderilir" güvencesi, aktarıcının bir mesajı birden
    fazla yayımlayabileceği ve tüketicinin idempotent olması gerektiği.
  - Idempotent Consumer: https://microservices.io/patterns/communication-style/idempotent-consumer.html ;
    `AccountDebited` örneği, `(subscriberId, messageId)` anahtarlı işlenmiş mesaj tablosu ve kimliğin iş
    varlığında tutulabilmesi.
  - Saga: https://microservices.io/patterns/data/saga.html ; orkestrasyon ve koreografi.
  - Polling Publisher: https://microservices.io/patterns/data/polling-publisher.html ve Transaction Log
    Tailing: https://microservices.io/patterns/data/transaction-log-tailing.html .
- **Chris Richardson, *Microservices Patterns*** (Manning, 2018): Bölüm 3 (outbox ve aktarıcılar) ve
  Bölüm 4 (saga; telafi edilebilir, dönüm ve yeniden denenebilir adımlar; izolasyon eksikliği ve
  anlamsal kilit gibi karşı önlemler).
- **Hector Garcia-Molina ve Kenneth Salem, "Sagas"** (ACM SIGMOD, 1987): saga kavramının kaynağı.
- **Martin Kleppmann, *Designing Data-Intensive Applications*** (O'Reilly, 1. baskı 2017): Bölüm 11
  (akış işleme, hata toleransı, idempotentlik) ve Bölüm 12 (uçtan uca argüman, işlem kimlikleri ve
  tekrar ayıklama).
- **J. H. Saltzer, D. P. Reed, D. D. Clark, "End-to-End Arguments in System Design"** (ACM Transactions
  on Computer Systems, 1984).
- **Debezium belgeleri, Outbox Event Router:**
  https://debezium.io/documentation/reference/stable/transformations/outbox-event-router.html ; varsayılan
  sütunlar, `outbox.event.<aggregatetype>` yönlendirmesi, olay kimliğiyle tekrar ayıklama önerisi
  (2026-12-03'te okundu).
- **Apache Kafka belgeleri, mesaj teslim anlamları:** https://kafka.apache.org/documentation/#semantics ;
  idempotent üretici, transaction'lar ve dış sistemlerle iş birliği gereği.
- **Spring Framework belgeleri, transaction'a bağlı olaylar:**
  https://docs.spring.io/spring-framework/reference/data-access/transaction/event.html .
- **Spring Modulith belgeleri, olay yayın kaydı:** https://docs.spring.io/spring-modulith/reference/events.html .
- **Spring Data JPA belgeleri, varlık kaydetme ve yenilik tespiti:**
  https://docs.spring.io/spring-data/jpa/reference/jpa/entity-persistence.html ; `persist` ve `merge`,
  `Persistable`.
- **Hibernate ORM kullanıcı kılavuzu, toplu yazma (batching):** https://docs.jboss.org/hibernate/orm/current/userguide/html_single/Hibernate_User_Guide.html#batch .
- **Resilience4j belgeleri, Spring Boot ile kullanım ve annotation sırası:**
  https://resilience4j.readme.io/docs/getting-started-3 .
- **AWS Builders' Library:** "Timeouts, retries, and backoff with jitter":
  https://aws.amazon.com/builders-library/timeouts-retries-and-backoff-with-jitter/ ve "Making retries
  safe with idempotent APIs": https://aws.amazon.com/builders-library/making-retries-safe-with-idempotent-APIs/ .
- **Microsoft Azure Architecture Center, Compensating Transaction deseni:**
  https://learn.microsoft.com/en-us/azure/architecture/patterns/compensating-transaction .
- **RFC 9457, Problem Details for HTTP APIs:** https://www.rfc-editor.org/rfc/rfc9457 .
- **Bu depo (doğrulanmış gerçekler):** `pom.xml` (aracı bağımlılığı yok, Spring Data JDBC),
  `docs/adr/0016-arac-idempotency-ve-ai-olcum-kararlari.md` (karar 1 ve 2),
  `docs/adr/0017-girissiz-site-ve-kendi-anahtarin.md` (§8 ve Faz 17.3 eki), ADR-0018,
  `src/main/java/tr/velzon/aiogretmen/service/IlerlemeService.java`,
  `src/main/java/tr/velzon/aiogretmen/service/ZiyaretciTemizlikService.java`,
  `src/main/java/tr/velzon/aiogretmen/repo/ZiyaretciRepo.java`,
  `src/main/java/tr/velzon/aiogretmen/ai/AiYapilandirma.java`,
  `src/main/java/tr/velzon/aiogretmen/ai/AiHataCevirici.java`,
  `src/main/java/tr/velzon/aiogretmen/web/HizSiniriInterceptor.java`.
