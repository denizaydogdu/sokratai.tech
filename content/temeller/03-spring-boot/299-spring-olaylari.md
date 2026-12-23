---
slug: spring-olaylari
baslik: "Spring Olayları: @EventListener, @TransactionalEventListener ve Outbox Sınırı"
kademe: İleri
sira: 299
etiketler: 12
---

## Konu anlatımı

### Bu ne işe yarar?

Kredi onaylandığında üç şey daha olmalı: müşteriye SMS gitsin, denetim kaydı yazılsın, rapor sayacı artsın. Hepsini `KrediServisi` içine yazarsan bu sınıf SMS'i, denetimi ve raporu tanımak zorunda kalır. Dördüncü iş gelince yine aynı sınıf değişir.

**Uygulama olayı** (application event) bu bağı gevşetir. Servis yalnız "kredi onaylandı" der. Kimin ilgilendiğini bilmez. İlgilenen sınıflar bu olayı dinler ve kendi işini yapar. Spring bunu hiçbir ek bağımlılık olmadan, **aynı uygulamanın içinde** sağlar. Kafka ya da RabbitMQ gibi bir mesaj sistemi değildir; olay başka bir uygulamaya gitmez.

Kullanması iki satırdır. Hataların çoğu ise tek bir sorudan çıkar: dinleyici, veritabanı değişikliği **kalıcı olmadan önce mi, sonra mı** çalışıyor?

### Temel kavramlar

- **Olay (event)**: Olmuş bir şeyi anlatan nesne. Geçmiş zamanla adlandırılır: `KrediOnaylandi`. Bir `record` olabilir.
- **`ApplicationEventPublisher`**: Olayı yayınlayan Spring arayüzü. Constructor ile alınır.
- **`@EventListener`**: Olay yayınlandığı **anda**, yayınlayan kodla aynı thread'de (iş parçacığı) çalışan dinleyici.
- **`@TransactionalEventListener`**: Olayı transaction'ın (işlem bütünlüğü) bir aşamasına bağlayan dinleyici. Varsayılan aşama `AFTER_COMMIT`, yani commit'ten (değişikliğin kalıcı olmasından) sonrası.
- **`@Async`**: Dinleyiciyi başka bir thread'de çalıştıran işaret (91 numaralı konu).
- **Outbox**: Gönderilecek mesajı iş verisiyle aynı transaction içinde bir tabloya yazma deseni (130 numaralı konu).

```svg
<svg viewBox="0 0 660 226" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Servis olay yayınlar, dinleyiciler onu tanımadan tepki verir">
  <defs>
    <marker id="olaytemel-ok" markerWidth="8" markerHeight="8" refX="6" refY="3" orient="auto">
      <path d="M0 0 L6 3 L0 6 Z" fill="#5D7789"/>
    </marker>
  </defs>
  <text x="330" y="20" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">Servis dinleyicileri tanımaz, yalnız "ne oldu" der</text>
  <rect x="12" y="70" width="180" height="76" rx="9" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
  <text x="102" y="89" text-anchor="middle" font-size="11.5" font-weight="700" fill="#186399" font-family="system-ui">KrediServisi</text>
  <text x="102" y="107" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">krediyi onaylar</text>
  <text x="102" y="123" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">KrediOnaylandi yayınlar</text>
  <rect x="240" y="70" width="160" height="76" rx="9" fill="#FDF3E0" stroke="#B07D20" stroke-width="1.5"/>
  <text x="320" y="89" text-anchor="middle" font-size="11.5" font-weight="700" fill="#B07D20" font-family="system-ui">Spring</text>
  <text x="320" y="107" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">olayın tipine bakar</text>
  <text x="320" y="123" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">dinleyicileri çağırır</text>
  <rect x="452" y="36" width="196" height="44" rx="9" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
  <text x="550" y="55" text-anchor="middle" font-size="11.5" font-weight="700" fill="#25804C" font-family="system-ui">SMS dinleyicisi</text>
  <text x="550" y="73" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">müşteriye haber verir</text>
  <rect x="452" y="88" width="196" height="44" rx="9" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
  <text x="550" y="107" text-anchor="middle" font-size="11.5" font-weight="700" fill="#25804C" font-family="system-ui">Denetim dinleyicisi</text>
  <text x="550" y="125" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">kayıt yazar</text>
  <rect x="452" y="140" width="196" height="44" rx="9" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
  <text x="550" y="159" text-anchor="middle" font-size="11.5" font-weight="700" fill="#25804C" font-family="system-ui">Rapor dinleyicisi</text>
  <text x="550" y="177" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">sayacı artırır</text>
  <path d="M192 108 L238 108" stroke="#5D7789" stroke-width="1.6" fill="none" marker-end="url(#olaytemel-ok)"/>
  <path d="M400 100 L450 60" stroke="#5D7789" stroke-width="1.6" fill="none" marker-end="url(#olaytemel-ok)"/>
  <path d="M400 108 L450 110" stroke="#5D7789" stroke-width="1.6" fill="none" marker-end="url(#olaytemel-ok)"/>
  <path d="M400 116 L450 160" stroke="#5D7789" stroke-width="1.6" fill="none" marker-end="url(#olaytemel-ok)"/>
  <text x="330" y="210" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">Yeni bir tepki eklemek için KrediServisi değişmez, yeni bir dinleyici yazılır.</text>
</svg>
```

### Nasıl çalışır?

```java
public record KrediOnaylandi(long krediId, long musteriId) {}

@Service
class KrediServisi {
    private final KrediRepository repo;
    private final ApplicationEventPublisher olaylar;

    KrediServisi(KrediRepository repo, ApplicationEventPublisher olaylar) {
        this.repo = repo;
        this.olaylar = olaylar;
    }

    @Transactional
    public void onayla(long krediId) {
        Kredi kredi = repo.findById(krediId).orElseThrow();
        kredi.onayla();
        olaylar.publishEvent(new KrediOnaylandi(kredi.getId(), kredi.getMusteriId()));
    }
}

@Component
class SmsDinleyicisi {
    @TransactionalEventListener   // varsayılan aşama: AFTER_COMMIT
    void krediOnaylaninca(KrediOnaylandi olay) {
        // SMS servisini çağır
    }
}
```

Olaya varlığın (entity) kendisini değil, kimliğini koymak daha güvenlidir. Dinleyici commit'ten sonra ya da başka thread'de çalışırsa varlığın tembel yüklenen (lazy) alanlarına erişmek hata verebilir.

**`@EventListener` eşzamanlıdır.** "Olay" sözcüğü arka planda çalışan bir şeyi çağrıştırır, ama burada öyle değildir. Küçük bir programla denedik: dinleyici `main` thread'inde, servis metodu bitmeden çalıştı. Sonuçları şunlardır:

- Dinleyici yavaşsa servis de yavaşlar.
- Dinleyici hata fırlatırsa hata servise çıkar ve transaction geri alınır. Denemede eklenen satır tabloda kalmadı.
- Dinleyici çalıştıktan **sonra** servis hata alırsa veritabanı geri alınır, ama dinleyicinin gönderdiği SMS geri alınmaz.

```svg
<svg viewBox="0 0 660 236" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="EventListener commit öncesinde, TransactionalEventListener commit sonrasında çalışır">
  <defs>
    <marker id="olayzaman-ok" markerWidth="8" markerHeight="8" refX="6" refY="3" orient="auto">
      <path d="M0 0 L6 3 L0 6 Z" fill="#5D7789"/>
    </marker>
  </defs>
  <text x="330" y="20" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">Dinleyici ne zaman çalışır?</text>
  <rect x="12" y="40" width="150" height="66" rx="9" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
  <text x="87" y="59" text-anchor="middle" font-size="11.5" font-weight="700" fill="#186399" font-family="system-ui">1. UPDATE</text>
  <text x="87" y="77" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">kredi onaylandı</text>
  <text x="87" y="93" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">(henüz kalıcı değil)</text>
  <rect x="178" y="40" width="150" height="66" rx="9" fill="#FBE9E9" stroke="#B23B3B" stroke-width="1.5"/>
  <text x="253" y="59" text-anchor="middle" font-size="11.5" font-weight="700" fill="#B23B3B" font-family="system-ui">2. @EventListener</text>
  <text x="253" y="77" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">yayınlandığı anda</text>
  <text x="253" y="93" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">transaction içinde</text>
  <rect x="344" y="40" width="130" height="66" rx="9" fill="#FDF3E0" stroke="#B07D20" stroke-width="1.5"/>
  <text x="409" y="59" text-anchor="middle" font-size="11.5" font-weight="700" fill="#B07D20" font-family="system-ui">3. COMMIT</text>
  <text x="409" y="77" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">değişiklik</text>
  <text x="409" y="93" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">kalıcı oldu</text>
  <rect x="490" y="40" width="158" height="66" rx="9" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
  <text x="569" y="59" text-anchor="middle" font-size="11.5" font-weight="700" fill="#25804C" font-family="system-ui">4. AFTER_COMMIT</text>
  <text x="569" y="77" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">@Transactional</text>
  <text x="569" y="93" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">EventListener</text>
  <path d="M162 73 L176 73" stroke="#5D7789" stroke-width="1.6" fill="none" marker-end="url(#olayzaman-ok)"/>
  <path d="M328 73 L342 73" stroke="#5D7789" stroke-width="1.6" fill="none" marker-end="url(#olayzaman-ok)"/>
  <path d="M474 73 L488 73" stroke="#5D7789" stroke-width="1.6" fill="none" marker-end="url(#olayzaman-ok)"/>
  <rect x="12" y="124" width="316" height="96" rx="9" fill="#FBE9E9" stroke="#B23B3B" stroke-width="1.5"/>
  <text x="170" y="143" text-anchor="middle" font-size="11.5" font-weight="700" fill="#B23B3B" font-family="system-ui">2. adımda SMS gönderirsen</text>
  <text x="170" y="161" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">Sonra COMMIT başarısız olabilir.</text>
  <text x="170" y="177" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">Müşteri "krediniz onaylandı" mesajını alır,</text>
  <text x="170" y="193" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">veritabanında onay yoktur.</text>
  <rect x="344" y="124" width="304" height="96" rx="9" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
  <text x="496" y="143" text-anchor="middle" font-size="11.5" font-weight="700" fill="#25804C" font-family="system-ui">4. adımda SMS gönderirsen</text>
  <text x="496" y="161" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">Mesaj yalnız kalıcı onaydan sonra gider.</text>
  <text x="496" y="177" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">Ama süreç tam bu arada çökerse</text>
  <text x="496" y="193" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">mesaj hiç gitmez ve iz kalmaz.</text>
</svg>
```

**`@TransactionalEventListener` commit'i bekler.** Transaction geri alınırsa `AFTER_COMMIT` dinleyicisi hiç çalışmaz. Dört aşama vardır:

| Aşama | Ne zaman çalışır? | Tipik kullanım |
|---|---|---|
| `BEFORE_COMMIT` | commit'ten hemen önce, transaction içinde | son denetim; hata commit'i engeller |
| `AFTER_COMMIT` | başarılı commit'ten sonra (varsayılan) | bildirim, önbellek temizleme |
| `AFTER_ROLLBACK` | geri almadan sonra | başarısızlığı bildirme |
| `AFTER_COMPLETION` | iki durumda da | kaynak temizliği |

Güvenli görünen `AFTER_COMMIT`'in dört sessiz tuzağı vardır.

**1. Transaction yoksa dinleyici çalışmaz.** Olay, transaction dışında yayınlanırsa atılır. Hata da uyarı da görmezsin. Denemede `@Transactional` olmayan bir metottan yayınlanan olayı `@EventListener` aldı, `@TransactionalEventListener` almadı. Yine de çalışmasını istiyorsan `fallbackExecution = true` yazılır.

**2. Hata çağırana ulaşmaz.** Commit çoktan olmuştur, geri alınacak bir şey yoktur. Denemede dinleyici hata fırlattı, servis başarıyla döndü ve hata yalnız günlüğe yazıldı. Kullanıcı "başarılı" görür, SMS gitmez.

**3. İçeride yapılan veritabanı yazması kaybolabilir.** Spring belgeleri bu konuda açıkça uyarır: `AFTER_COMMIT` içinde çalışan veri erişim kodu, bitmiş olan eski transaction'a katılır ve yazdıkları **commit edilmez**. Yazman gerekiyorsa yazan metodu ayrı bir bean'e koyup yeni transaction açtırırsın:

```java
@Service
class DenetimYazici {
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void yaz(KrediOnaylandi olay) { /* repo.save(...) */ }
}
```

**4. `REQUIRES_NEW` ikinci bir bağlantı ister.** `AFTER_COMMIT` çalışırken ilk transaction'ın bağlantısı henüz havuza dönmemiştir. Tek bağlantılı bir havuzla denedik: yeni transaction bağlantı bulamadı, denetim satırı yazılmadı, çağıran kod yine **hiçbir hata görmedi**. Havuz 3 bağlantı olunca satır yazıldı. Yoğun yükte küçük bir havuz da aynı duruma düşebilir (298 numaralı konu).

**`@Async` eklemek ne değiştirir?** Dinleyici başka bir thread'de çalışır, kullanıcı beklemez ve yeni thread kendi bağlantısını alır. Ama garanti artmaz: iş bellekteki bir kuyrukta durur, uygulama kapanırsa kaybolabilir. `@Async` ile `@EventListener`'ı transaction içinde birleştirmek ise başka bir hata üretir. Dinleyici commit'ten **önce** çalışıp veritabanında krediyi hâlâ onaysız görebilir. Doğru birleşim `@Async` ile `@TransactionalEventListener`'dır.

**`AFTER_COMMIT` outbox değildir.** Commit ile dinleyicinin çalışması arasında uygulama çökerse ya da yeniden başlatılırsa olay kaybolur, çünkü yalnız bellektedir. Kredi onaylıdır, SMS gitmemiştir ve gitmediğini gösteren bir kayıt da yoktur. Outbox bu boşluğu kapatır: mesaj, krediyle aynı transaction içinde bir tabloya yazılır. Ayrı bir iş tabloyu okuyup gönderir ve başarısız olursa yeniden dener. Bunun da bedeli vardır: aynı mesaj iki kez gidebilir, alıcı buna hazır olmalıdır.

```svg
<svg viewBox="0 0 660 226" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Olay kaybolursa ne olacağına göre seçim">
  <defs>
    <marker id="olaysecim-ok" markerWidth="8" markerHeight="8" refX="6" refY="3" orient="auto">
      <path d="M0 0 L6 3 L0 6 Z" fill="#5D7789"/>
    </marker>
  </defs>
  <text x="330" y="20" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">Olay kaybolursa ne olur? Seçimi bu soru belirler</text>
  <rect x="12" y="38" width="204" height="120" rx="9" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
  <text x="114" y="57" text-anchor="middle" font-size="11.5" font-weight="700" fill="#186399" font-family="system-ui">Birlikte olmalı</text>
  <text x="114" y="75" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">ikisi de aynı veritabanında,</text>
  <text x="114" y="91" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">biri olmazsa öteki de olmasın</text>
  <text x="114" y="107" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">@EventListener</text>
  <text x="114" y="123" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">(aynı transaction)</text>
  <rect x="228" y="38" width="204" height="120" rx="9" fill="#FDF3E0" stroke="#B07D20" stroke-width="1.5"/>
  <text x="330" y="57" text-anchor="middle" font-size="11.5" font-weight="700" fill="#B07D20" font-family="system-ui">Kaybı kabul edilir</text>
  <text x="330" y="75" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">önbellek temizleme,</text>
  <text x="330" y="91" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">bilgilendirme e-postası</text>
  <text x="330" y="107" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">AFTER_COMMIT</text>
  <text x="330" y="123" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">(gerekirse @Async ile)</text>
  <rect x="444" y="38" width="204" height="120" rx="9" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
  <text x="546" y="57" text-anchor="middle" font-size="11.5" font-weight="700" fill="#25804C" font-family="system-ui">Kaybolmamalı</text>
  <text x="546" y="75" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">başka sistem bu işe bağlı,</text>
  <text x="546" y="91" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">para ya da yasal bildirim</text>
  <text x="546" y="107" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">outbox tablosu</text>
  <text x="546" y="123" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">+ ayrı gönderici iş</text>
  <text x="330" y="186" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">Outbox satırı iş verisiyle AYNI transaction içinde yazılır;</text>
  <text x="330" y="204" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">süreç çökse de satır tabloda durur ve sonra gönderilir.</text>
</svg>
```

**Ne zaman olay kullanma?** Akışın devamı sonuca bağlıysa düz metot çağrısı daha iyidir. "Limit yeterli mi?" sorusunu olayla sormak kodu okumayı zorlaştırır. Olay "şu oldu" demek içindir, "şunu yap ve sonucu söyle" demek için değil. Bir işi okurken hangi dinleyicilerin çalıştığı da ilk bakışta görünmez; olay sayısı arttıkça bu bedel büyür.

### Sık karıştırılanlar ve tuzaklar

- **"Olay yayınladım, arka planda çalışıyor."** → Hayır, `@EventListener` aynı thread'de ve hemen çalışır. Arka plan için `@Async` gerekir.
- **"Testte dinleyici çalışmıyor."** → Test metodunda `@Transactional` varsa transaction sonunda geri alınır; commit olmadığı için `AFTER_COMMIT` dinleyicisi çalışmaz. O testte `TestTransaction` ile commit et ya da test metodundan `@Transactional`'ı kaldırıp veriyi kendin temizle.
- **"`AFTER_COMMIT` içinde `repo.save()` çağırdım, hata yok ama satır da yok."** → Biten transaction'a katılmıştır. Yazmayı `REQUIRES_NEW` açan ayrı bir bean'e taşı.
- **"Dinleyicilerin sırası yazdığım sıradır."** → Sıra garanti değildir. Gerekiyorsa `@Order` kullan. Ama sıraya çok bağlıysan belki de olay değil, düz metot çağrısı gerekiyordur.
- **"Spring olayı Kafka'nın küçüğüdür."** → Spring olayı aynı süreçtedir, kalıcı değildir ve yeniden okunamaz. Kafka mesajı diske yazar, başka uygulamalara ulaştırır.

### Tek cümlede

`@EventListener` yayınlandığı anda ve transaction içinde, `@TransactionalEventListener` varsayılan olarak commit'ten sonra çalışır; dışarıya haber vermek için ikincisini kullan, içinde veritabanına yazacaksan yeni transaction aç ve kaybolmaması gereken iş için outbox kur.

# sprolay-1 | Temel
## Soru
`@Transactional` bir metot içinde `publishEvent(...)` çağırdın. Olayı sıradan bir `@EventListener` metodu dinliyor. Dinleyici ne zaman ve nerede çalışır?
## A
Arka planda ayrı bir thread'de, servis metodu bittikten kısa süre sonra.
🤖 Bunun için `@Async` gerekir; varsayılan davranış bu değildir.
## B
Transaction başarıyla commit edildikten sonra, aynı thread'de.
🤖 Bu, `@TransactionalEventListener` davranışıdır.
## C
Bir sonraki HTTP isteği geldiğinde, Spring olay kuyruğunu boşaltırken.
🤖 Spring'de böyle bekleyen bir olay kuyruğu yoktur.
## D
`publishEvent` çağrıldığı anda, aynı thread'de ve transaction hâlâ açıkken.
🤖 Doğru: sıradan dinleyici eşzamanlı çalışır.
## Doğru
D
## Açıklama
`@EventListener` eşzamanlıdır: `publishEvent` satırında dinleyici çağrılır, iş bitince servis kaldığı yerden sürer (D). Bu yüzden dinleyicinin yavaşlığı servisi yavaşlatır, fırlattığı hata servise çıkıp transaction'ı geri aldırır. Arka plan için `@Async` (A), commit sonrası için `@TransactionalEventListener` (B) gerekir. Spring olayları varsayılan olarak bir kuyrukta bekletmez (C).

# sprolay-2 | Orta
## Soru
Kredi onaylanınca SMS gönderen kod `@EventListener` ile yazılmış. Bazı müşteriler "krediniz onaylandı" mesajı alıyor ama kredileri onaylı görünmüyor. Neden?
## A
SMS commit'ten önce gönderiliyor; sonra transaction geri alınırsa mesaj geri alınamıyor.
🤖 Doğru: dinleyici transaction kapanmadan çalışır.
## B
`@EventListener` olayı iki kez teslim ettiği için ikinci SMS yanlış müşteriye gidiyor.
🤖 Dinleyici olay başına bir kez çağrılır, alıcı karışmaz.
## C
Dinleyici ayrı thread'de çalıştığı için başka bir isteğin verisini okuyor.
🤖 Sıradan dinleyici yayınlayan thread'de çalışır.
## D
Spring olayları kalıcı olmadığı için onay kaydı uygulama yeniden başlayınca siliniyor.
🤖 Onay kaydı veritabanındadır, olayın kalıcı olmamasından etkilenmez.
## Doğru
A
## Açıklama
Sıradan dinleyici olay yayınlandığı anda, yani commit'ten önce çalışır. SMS gider; ardından servis hata alır ya da commit başarısız olursa veritabanı geri alınır ama SMS alınamaz (A). Çözüm, dinleyiciyi `@TransactionalEventListener` yapmaktır; varsayılan `AFTER_COMMIT` aşaması geri alınan transaction'da hiç çalışmaz. Dinleyici olayı iki kez almaz (B), ayrı thread kullanmaz (C) ve onay kaydının kalıcılığı olayla ilgili değildir (D).

# sprolay-3 | İleri
## Soru
`@TransactionalEventListener` metodun içinde `denetimRepo.save(...)` çağırıyorsun. Hata yok, ama tabloda satır da yok. En doğru düzeltme hangisidir?
## A
`fallbackExecution = true` eklemek; böylece dinleyici kendi transaction'ını açar.
🤖 Bu ayar yalnız transaction yokken dinleyicinin çalışmasını sağlar, yeni transaction açmaz.
## B
`save` yerine `saveAndFlush` kullanmak; SQL hemen gönderildiği için satır kalıcı olur.
🤖 SQL'i göndermek commit etmek değildir; bitmiş transaction yeniden commit edilmez.
## C
Yazmayı, `REQUIRES_NEW` ile yeni transaction açan ayrı bir bean'e taşımak.
🤖 Doğru: yazma kendi transaction'ında commit edilir.
## D
Dinleyicinin aşamasını `AFTER_COMPLETION` yapmak; bu aşamada transaction yeniden açılır.
🤖 Bu aşama da transaction bittikten sonradır, aynı sorun sürer.
## Doğru
C
## Açıklama
`AFTER_COMMIT` aşamasında ilk transaction commit edilmiştir ama kaynakları hâlâ thread'e bağlıdır. Spring belgelerinin uyardığı gibi, burada çalışan veri erişim kodu o bitmiş transaction'a katılır ve değişiklikleri commit edilmez. Çözüm, yazmayı `REQUIRES_NEW` ile yeni transaction açan ayrı bir bean'e vermektir (C). Bunun ikinci bir bağlantı istediğini unutma. `fallbackExecution` transaction hiç yokken işe yarar (A), `flush` commit yerine geçmez (B), `AFTER_COMPLETION` da aynı sorunu taşır (D).

# sprolay-4 | Orta
## Soru
`@TransactionalEventListener` ile yazılmış dinleyici, zamanlanmış bir işten yayınlanan olayda hiç çalışmıyor. Günlükte hata da yok. En olası neden nedir?
## A
Zamanlanmış işler ayrı bir thread'de çalışır ve Spring olayları thread'ler arasında iletilemez.
🤖 Olay aynı thread'de yayınlanıp dinlenir; zamanlanmış iş thread'i de olur.
## B
Olayı yayınlayan metotta transaction yok; bu dinleyici türü transaction dışındaki olayı sessizce atar.
🤖 Doğru: bağlanacağı bir commit olmadığı için dinleyici çağrılmaz.
## C
`@Scheduled` metotlar olay yayınlayamaz; `publishEvent` çağrısı yok sayılır.
🤖 Olay her bean'den yayınlanabilir.
## D
Dinleyici önce `@Order` ile sıraya konmalıdır; sırasız dinleyiciler atlanır.
🤖 `@Order` yalnız sırayı belirler, isteğe bağlıdır.
## Doğru
B
## Açıklama
`@TransactionalEventListener` olayı bir transaction'ın aşamasına bağlar. Ortada transaction yoksa bağlanacak bir aşama da yoktur ve olay sessizce atılır (B). İki çözüm vardır: iş gerçekten veri değiştiriyorsa yayınlayan metodu `@Transactional` yapmak ya da dinleyiciye `fallbackExecution = true` vermek. Olaylar zamanlanmış işlerden de yayınlanabilir (A ve C yanlış), `@Order` ise zorunlu değildir (D).

# sprolay-5 | İleri
## Soru
Bir onayın yasal olarak başka bir kuruma mutlaka bildirilmesi gerekiyor. Ekip bildirimi `@TransactionalEventListener(phase = AFTER_COMMIT)` içinde göndermeyi öneriyor. Değerlendirmen nedir?
## A
Yeterlidir; dinleyici ancak commit'ten sonra çalıştığı için bildirimin gitmesi garanti altındadır.
🤖 Commit garantidir, bildirimin gönderilmesi değildir.
## B
`@Async` eklenirse yeterlidir; ayrı thread, uygulama kapansa bile işi tamamlar.
🤖 Ayrı thread de aynı süreçtedir, süreç kapanınca iş kaybolabilir.
## C
`BEFORE_COMMIT` aşamasına alınırsa yeterlidir; bildirim gitmezse commit de olmaz.
🤖 Bildirim gidip commit başarısız olursa olmamış bir onay bildirilmiş olur.
## D
Yetersizdir; commit ile gönderim arasında süreç çökerse olay kaybolur. Bildirim aynı transaction'da outbox tablosuna yazılmalıdır.
🤖 Doğru: kalıcı kayıt, yeniden denemeyi mümkün kılar.
## Doğru
D
## Açıklama
Spring olayı yalnız bellektedir. Commit olduktan sonra, gönderimden önce süreç çökerse ya da karşı sistem kapalıysa bildirim kaybolur ve geride iz kalmaz (A yanlış). `@Async` aynı süreçte çalışır, garanti eklemez (B). `BEFORE_COMMIT` ters yönde hata üretir: bildirim gider, commit başarısız olur (C). Kaybolmaması gereken iş, iş verisiyle **aynı transaction içinde** outbox tablosuna yazılır; ayrı bir iş onu gönderir ve başarısız olursa yeniden dener (D). Aynı bildirim iki kez gidebileceği için alıcı tarafın tekrarı ayırt edebilmesi gerekir.

# sprolay-6 | Uzman
## Soru
`AFTER_COMMIT` dinleyicisi, `REQUIRES_NEW` açan bir bean ile denetim kaydı yazıyor. Yoğun saatlerde bazı kayıtlar eksik, ama kullanıcılar hata bildirmiyor. Hangi açıklama bu belirtilere en iyi uyar?
## A
`REQUIRES_NEW` yoğun yükte kendiliğinden `REQUIRED` gibi davranır ve kayıt dış transaction ile geri alınır.
🤖 Yayılım türü yüke göre değişmez; dış transaction da zaten commit edilmiştir.
## B
Veritabanı yoğun saatlerde denetim kayıtlarını bekletir ve daha sonra topluca yazar.
🤖 Commit edilen satır hemen görünür, veritabanı böyle bir erteleme yapmaz.
## C
İlk bağlantı henüz bırakılmadan ikincisi isteniyor; havuz doluyken bu istek zaman aşımına uğruyor ve hata yalnız günlüğe yazılıyor.
🤖 Doğru: havuz tükenmesi, commit sonrası hatanın sessizliğiyle birleşir.
## D
Dinleyiciler yoğun yükte rastgele atlanır; Spring olay teslimini garanti etmez.
🤖 Transaction içinde yayınlanan ve commit edilen olayda dinleyici çağrılır, rastgele atlanmaz.
## Doğru
C
## Açıklama
İki davranış birleşiyor. `AFTER_COMMIT` sırasında ilk transaction'ın bağlantısı hâlâ ödünçtedir; `REQUIRES_NEW` havuzdan ikinci bir bağlantı ister ve havuz doluysa zaman aşımına uğrar. İkincisi, commit sonrası dinleyicide çıkan hata çağırana ulaşmaz, yalnız günlüğe yazılır (C). Bu yüzden kullanıcı başarı görür, kayıt eksiktir. Kaydın eksiksiz olması gerekiyorsa en sağlam çözüm onu asıl iş ile **aynı transaction içinde** yazmaktır; sıradan `@EventListener` bunu sağlar. Yayılım türü yüke göre değişmez (A), veritabanı commit'i ertelemez (B), Spring dinleyiciyi rastgele atlamaz (D).
