---
slug: baglanti-havuzu-hikaricp
baslik: "Bağlantı Havuzu: HikariCP, Havuz Boyutu ve Havuz Tükenmesi"
kademe: İleri
sira: 298
etiketler: 12
---

## Konu anlatımı

### Bu ne işe yarar?

Bir kütüphane düşün: okuma salonunda 10 masa var. Gelen kişi boş masaya oturur, işi bitince kalkar. Masalar doluysa kapıda bekler. Masa sayısını 200'e çıkarmak salonu hızlandırmaz, yalnız kalabalıklaştırır. Asıl fark, insanların masada ne kadar **oturduğundadır**: kitabını okuyup kalkan mı, yoksa masayı tutup öğle yemeğine giden mi?

**Bağlantı havuzu** (connection pool) bu salondur. Veritabanına bağlantı açmak pahalıdır, bu yüzden uygulama birkaç bağlantıyı açık tutar ve isteklere ödünç verir. Spring Boot'un varsayılan havuzu **HikariCP**'dir ve en fazla **10 bağlantı** açar. Havuzun temelini 30 numaralı JDBC konusunda görmüştün. Burada canlı ortamdaki yüzünü ele alıyoruz: havuz neden tükenir, boyutu nasıl seçilir ve şu hata geldiğinde nereye bakılır?

```text
HikariPool-1 - Connection is not available, request timed out after 30000ms
```

### Temel kavramlar

- **Ödünç alma ve iade**: Kod bağlantıyı havuzdan alır; `close()` çağrısı onu kapatmaz, havuza geri verir. Spring'de bunu `@Transactional` ve `JdbcTemplate` senin yerine yapar.
- **`maximumPoolSize`**: Havuzun açacağı en fazla bağlantı sayısı. Varsayılan 10.
- **`connectionTimeout`**: Boş bağlantı yokken bir isteğin en fazla ne kadar bekleyeceği. Varsayılan 30 saniye.
- **`maxLifetime`**: Bir bağlantının en uzun ömrü. Varsayılan 30 dakika.
- **Havuz tükenmesi**: Bütün bağlantıların ödünçte olması ve yeni isteklerin beklemesi.
- **Bağlantı sızıntısı (leak)**: Alınan bağlantının hiç geri verilmemesi.
- **Tutma süresi**: Bir isteğin bağlantıyı elinde tuttuğu süre. Havuz hesabının en önemli sayısı budur.

```svg
<svg viewBox="0 0 660 214" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="İstekler havuzdan bağlantı ödünç alır, havuz doluysa bekler">
  <defs>
    <marker id="havuzyol-ok" markerWidth="8" markerHeight="8" refX="6" refY="3" orient="auto">
      <path d="M0 0 L6 3 L0 6 Z" fill="#5D7789"/>
    </marker>
  </defs>
  <text x="330" y="20" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">Bağlantı havuzu nasıl çalışır?</text>
  <rect x="12" y="38" width="180" height="92" rx="9" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
  <text x="102" y="57" text-anchor="middle" font-size="11.5" font-weight="700" fill="#186399" font-family="system-ui">İstekler (thread)</text>
  <text x="102" y="75" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">200 thread aynı anda</text>
  <text x="102" y="91" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">çalışabilir</text>
  <text x="102" y="107" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">her biri bağlantı ister</text>
  <rect x="240" y="38" width="180" height="92" rx="9" fill="#FDF3E0" stroke="#B07D20" stroke-width="1.5"/>
  <text x="330" y="57" text-anchor="middle" font-size="11.5" font-weight="700" fill="#B07D20" font-family="system-ui">Havuz: 10 bağlantı</text>
  <text x="330" y="75" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">boş varsa hemen verir</text>
  <text x="330" y="91" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">yoksa bekletir</text>
  <text x="330" y="107" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">iş bitince geri alır</text>
  <rect x="468" y="38" width="180" height="92" rx="9" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
  <text x="558" y="57" text-anchor="middle" font-size="11.5" font-weight="700" fill="#25804C" font-family="system-ui">Veritabanı</text>
  <text x="558" y="75" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">10 açık bağlantı görür</text>
  <text x="558" y="91" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">bağlantı açıp kapatmakla</text>
  <text x="558" y="107" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">uğraşmaz</text>
  <path d="M192 84 L238 84" stroke="#5D7789" stroke-width="1.6" fill="none" marker-end="url(#havuzyol-ok)"/>
  <path d="M420 84 L466 84" stroke="#5D7789" stroke-width="1.6" fill="none" marker-end="url(#havuzyol-ok)"/>
  <rect x="12" y="146" width="636" height="54" rx="9" fill="#FBE9E9" stroke="#B23B3B" stroke-width="1.5"/>
  <text x="330" y="165" text-anchor="middle" font-size="11.5" font-weight="700" fill="#B23B3B" font-family="system-ui">Bekleme süresi dolarsa (varsayılan 30 saniye)</text>
  <text x="330" y="183" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">Connection is not available, request timed out after 30000ms</text>
</svg>
```

### Nasıl çalışır?

**Kaç bağlantı gerekir?** Kaba hesap basittir:

```text
gereken bağlantı = saniyedeki istek × bağlantıyı tutma süresi (saniye)
```

Saniyede 200 istek geliyor ve her biri bağlantıyı 20 ms tutuyorsa ortalama 200 × 0,02 = **4 bağlantı** kullanılır. Dalgalanmalara pay bırakınca 10 yeterlidir. Şimdi aynı isteğin içinde, transaction (işlem bütünlüğü) açıkken 2 saniye süren bir dış servis çağrısı olsun: 200 × 2,02 = **404 bağlantı**. Hiçbir makul havuz bunu karşılamaz. Sorun havuzun boyutu değil, bağlantının boş yere tutulmasıdır.

```svg
<svg viewBox="0 0 660 228" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Dış servis çağrısı transaction içindeyken bağlantı boş yere tutulur">
  <defs>
    <marker id="havuztut-ok" markerWidth="8" markerHeight="8" refX="6" refY="3" orient="auto">
      <path d="M0 0 L6 3 L0 6 Z" fill="#5D7789"/>
    </marker>
  </defs>
  <text x="330" y="20" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">Bağlantıyı iş değil, bekleme tüketir</text>
  <text x="16" y="48" text-anchor="start" font-size="11" font-weight="700" fill="#B23B3B" font-family="system-ui">Dış çağrı transaction İÇİNDE: bağlantı 2.020 ms tutulur</text>
  <rect x="16" y="58" width="40" height="34" rx="4" fill="#EAF1F7" stroke="#186399" stroke-width="1.4"/>
  <text x="36" y="79" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">SQL</text>
  <rect x="56" y="58" width="540" height="34" rx="4" fill="#FBE9E9" stroke="#B23B3B" stroke-width="1.4"/>
  <text x="326" y="79" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">dış servis cevabı bekleniyor (2.000 ms), bağlantı boşta ama ödünçte</text>
  <rect x="596" y="58" width="40" height="34" rx="4" fill="#EAF1F7" stroke="#186399" stroke-width="1.4"/>
  <text x="616" y="79" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">SQL</text>
  <text x="16" y="122" text-anchor="start" font-size="11" font-weight="700" fill="#25804C" font-family="system-ui">Dış çağrı transaction DIŞINDA: bağlantı 20 ms tutulur</text>
  <rect x="16" y="132" width="540" height="34" rx="4" fill="#FFFFFF" stroke="#5D7789" stroke-width="1.4" stroke-dasharray="5 4"/>
  <text x="286" y="153" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">dış servis cevabı bekleniyor, bağlantı havuzda</text>
  <rect x="556" y="132" width="80" height="34" rx="4" fill="#E9F4EE" stroke="#25804C" stroke-width="1.4"/>
  <text x="596" y="153" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">SQL + SQL</text>
  <text x="330" y="192" text-anchor="middle" font-size="11.5" font-weight="700" fill="#1C3247" font-family="system-ui">Saniyede 200 istek: 200 × 2,02 sn = 404 bağlantı gerekir, 200 × 0,02 sn = 4 bağlantı yeter.</text>
  <text x="330" y="212" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">Çizim ölçekli değildir.</text>
</svg>
```

Hatalı ve düzeltilmiş hâli kodda şöyle görünür:

```java
// Yanlış: dış servis cevap verene kadar bağlantı ödünçte kalır
@Transactional
public void odemeAl(long krediId, BigDecimal tutar) {
    Kredi kredi = krediRepo.findById(krediId).orElseThrow();
    Onay onay = bankaIstemcisi.tahsilEt(kredi.hesapNo(), tutar); // 2 saniye
    kredi.odemeIsle(onay, tutar);
}
```

Düzeltirken metodu üçe bölersin: kısa bir okuma, transaction dışında dış çağrı, kısa bir yazma. Yazma kısmı başka bir bean'de olmalıdır; aynı sınıf içinden çağrılan `@Transactional` metot yeni transaction açmaz (83 numaralı konu). Bu bölmenin bir bedeli vardır: banka tahsil eder ama yazma başarısız olursa ne olacak? Bunun cevabı idempotency anahtarı (aynı isteğin iki kez işlenmesini önleyen kimlik) ve outbox desenidir (gönderilecek mesajı iş verisiyle birlikte tabloya yazmak; 130 numaralı konu).

**`open-in-view` ayarı.** Spring Boot'ta `spring.jpa.open-in-view` varsayılan olarak açıktır ve açılışta bir uyarı yazar. Açıkken Hibernate oturumu HTTP isteğinin sonuna kadar yaşar. İlk sorguda alınan bağlantı da transaction bitse bile istek bitene kadar tutulabilir. JSON üretimi ya da servis katmanı dışındaki bir dış çağrı bu süreye eklenir. REST servislerinde yaygın tercih bu ayarı `false` yapıp gereken veriyi servis katmanında DTO olarak toplamaktır.

**Havuzu büyütmek neden çözmeyebilir?** Veritabanının aynı anda gerçekten çalıştırabildiği sorgu sayısını işlemci çekirdekleri ve disk belirler. Fazla bağlantı bu işi hızlandırmaz; sorgular havuz yerine veritabanının içinde sıra bekler. HikariCP belgelerinin aktardığı başlangıç formülü şudur:

```text
bağlantı = (veritabanı sunucusunun çekirdek sayısı × 2) + etkin disk sayısı
```

Formül PostgreSQL projesinden gelir ve döner diskler döneminde ölçülmüştür; kaynağın kendisi SSD için bir inceleme olmadığını söyler. Yani bir **başlangıç noktasıdır**. Son kararı kendi yükünle yaptığın test verir. "Küçük havuz her zaman daha hızlıdır" da doğru değildir: veritabanında boş kapasite varken istekler havuzda bekliyorsa büyütmek işe yarar.

**Kopya sayısını unutma.** Havuz her uygulama kopyası için ayrı ayrı kurulur. 10 kopya × 20 bağlantı = 200 bağlantı eder. PostgreSQL'in varsayılan sınırı (`max_connections`) ise 100'dür. Kademeli güncelleme sırasında eski ve yeni kopyalar birlikte çalıştığı için sayı geçici olarak daha da artar. Otomatik ölçeklenen bir uygulamada bu hesabı en yüksek kopya sayısıyla yap.

**İki bağlantı isteyen iş.** `REQUIRES_NEW` dıştaki transaction'ı askıya alır ama onun bağlantısını geri vermez; içteki iş için havuzdan **ikinci** bir bağlantı ister. Yoğun anda bütün istekler birinciyi alıp ikinciyi beklerse kimse ilerleyemez.

```svg
<svg viewBox="0 0 660 214" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="İç içe iki bağlantı isteyen işler havuzu kilitler">
  <defs>
    <marker id="havuzkilit-ok" markerWidth="8" markerHeight="8" refX="6" refY="3" orient="auto">
      <path d="M0 0 L6 3 L0 6 Z" fill="#5D7789"/>
    </marker>
  </defs>
  <text x="330" y="20" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">Havuz kilitlenmesi: herkes ikinci bağlantıyı bekliyor</text>
  <rect x="12" y="38" width="200" height="76" rx="9" fill="#FDF3E0" stroke="#B07D20" stroke-width="1.5"/>
  <text x="112" y="57" text-anchor="middle" font-size="11.5" font-weight="700" fill="#B07D20" font-family="system-ui">İstek 1</text>
  <text x="112" y="75" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">elinde: bağlantı A</text>
  <text x="112" y="91" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">bekliyor: ikinci bağlantı</text>
  <rect x="230" y="38" width="200" height="76" rx="9" fill="#FBE9E9" stroke="#B23B3B" stroke-width="1.5"/>
  <text x="330" y="57" text-anchor="middle" font-size="11.5" font-weight="700" fill="#B23B3B" font-family="system-ui">Havuz: 2 bağlantı</text>
  <text x="330" y="75" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">A ve B ödünçte</text>
  <text x="330" y="91" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">boş bağlantı yok</text>
  <rect x="448" y="38" width="200" height="76" rx="9" fill="#FDF3E0" stroke="#B07D20" stroke-width="1.5"/>
  <text x="548" y="57" text-anchor="middle" font-size="11.5" font-weight="700" fill="#B07D20" font-family="system-ui">İstek 2</text>
  <text x="548" y="75" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">elinde: bağlantı B</text>
  <text x="548" y="91" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">bekliyor: ikinci bağlantı</text>
  <path d="M212 76 L228 76" stroke="#5D7789" stroke-width="1.6" fill="none" marker-end="url(#havuzkilit-ok)"/>
  <path d="M448 76 L432 76" stroke="#5D7789" stroke-width="1.6" fill="none" marker-end="url(#havuzkilit-ok)"/>
  <rect x="12" y="132" width="636" height="66" rx="9" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
  <text x="330" y="151" text-anchor="middle" font-size="11.5" font-weight="700" fill="#186399" font-family="system-ui">Kilitlenmeyi önleyen en küçük havuz</text>
  <text x="330" y="169" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">eşzamanlı iş × (iş başına bağlantı - 1) + 1</text>
  <text x="330" y="185" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">8 eşzamanlı iş, iş başına 2 bağlantı: 8 × (2 - 1) + 1 = 9</text>
</svg>
```

Benzer bir durumu tek bağlantılı bir havuzla denedik. Commit sonrasında çalışan bir olay dinleyicisinde (299 numaralı konu) ilk transaction'ın bağlantısı henüz havuza dönmemişti. Dinleyicinin çağırdığı `REQUIRES_NEW` bir saniyelik bekleme sınırına takıldı ve `Connection is not available, request timed out after 1003ms (total=1, active=1, idle=0, waiting=0)` hatasını aldı. Havuz 3 olunca aynı kod sorunsuz çalıştı. Veritabanı burada bir kilitlenme görmez, çünkü bekleme uygulamanın içindedir. Bu yüzden veritabanı günlüklerinde iz bulamazsın.

**Önerilen ayarlar:**

```yaml
spring:
  datasource:
    hikari:
      maximum-pool-size: 10          # ölçerek değiştir
      connection-timeout: 3000       # 30 sn yerine hızlı hata
      max-lifetime: 1740000          # 29 dk: ağın ya da veritabanının sınırından kısa
      leak-detection-threshold: 20000 # 20 sn'den uzun tutulan bağlantıyı günlüğe yaz
```

- `connection-timeout` için 30 saniye çoğu web isteğinde uzundur. Kullanıcı çoktan vazgeçmiştir ama thread (iş parçacığı) beklemeyi sürdürür. Birkaç saniye, sorunu erken gösterir.
- `max-lifetime`, veritabanının ya da aradaki güvenlik duvarının bağlantı kesme süresinden birkaç saniye **kısa** olmalıdır. Yoksa havuz, karşı tarafın çoktan kapattığı bağlantıyı ödünç verebilir.
- `minimum-idle` ayarını HikariCP yazmamanı önerir. Yazmazsan havuz sabit boyutlu çalışır ve ani yükte yeni bağlantı açmakla uğraşmaz.
- `leak-detection-threshold` bağlantıyı geri almaz; yalnız kimin tuttuğunu gösteren bir uyarı yazar. Varsayılan olarak kapalıdır.

**Hata geldiğinde nereye bakılır?** Hata metnindeki sayılar ilk ipucudur. `active` en büyük değere eşitse bütün bağlantılar ödünçtedir. Actuator (Spring Boot'un sağlık ve ölçüm uçları) açıksa `hikaricp.connections.active`, `hikaricp.connections.pending` (bekleyen istek) ve `hikaricp.connections.usage` (tutma süresi) ölçümlerine bak:

1. Tutma süresi uzunsa: transaction içinde dış çağrı, yavaş sorgu ya da `open-in-view` ara.
2. `active` hiç düşmüyorsa: sızıntı ara, `leak-detection-threshold` aç.
3. Tutma süresi kısa, bekleyen çoksa: yük gerçekten artmıştır. Veritabanında kapasite varsa havuzu büyüt.

### Sık karıştırılanlar ve tuzaklar

- **"Havuz tükendi, 10'u 100 yapalım."** → Önce tutma süresine bak. Bağlantılar dış servisi beklerken tutuluyorsa 100 de tükenir, üstelik veritabanı da zorlanır.
- **"200 Tomcat thread'im var, havuz da 200 olmalı."** → Her istek sürekli veritabanında değildir. Thread'lerin kısa süre havuzda beklemesi normaldir.
- **"Sanal thread'e geçtim, artık havuz sınır değil."** → Tersi olur. Sanal thread'ler eşzamanlı istek sayısını artırır, bağlantı sayısı aynı kalır. Darboğaz daha görünür hâle gelir.
- **"Hata veritabanında."** → "Connection is not available" mesajını uygulamanın havuzu yazar, ama asıl neden veritabanı ya da ağ da olabilir. Önce `total` sayısına ve `Caused by` satırına bak. `total` üst sınırdaysa bağlantılar ödünçtedir. Düşükse havuz yeni bağlantı açamıyordur; nedeni `Caused by` satırında yazar (ör. "too many clients already").
- **"Uzun sorgu bir sızıntıdır."** → Sızıntı, bağlantının hiç dönmemesidir. Uzun sorgu sonunda döner. `leak-detection-threshold` ikisinde de uyarır; ayırmak için uyarıdaki çağrı yığınına bakılır.

### Tek cümlede

Havuzun boyutundan önce bağlantıyı **ne kadar tuttuğuna** bak: transaction'ı kısa tut, dış çağrıyı dışarı al, `REQUIRES_NEW`'in ikinci bağlantı istediğini unutma ve boyutu kopya sayısıyla birlikte hesaplayıp ölçerek seç.

# hikari-1 | Orta
## Soru
Canlıda `Connection is not available, request timed out after 30000ms (total=10, active=10, idle=0, waiting=37)` hatası görüyorsun; havuzun üst sınırı 10. Veritabanının işlemci kullanımı yüzde 5 ve kilit bekleyen sorgu yok. Bunlar birlikte ne anlatır?
## A
Veritabanı bağlantı sınırına ulaşmış ve yeni bağlantıları reddetmektedir; `max_connections` artırılmalıdır.
🤖 O durumda havuz 10 bağlantıya ulaşamazdı; `Caused by` satırında "too many clients" yazardı.
## B
Ağ kopmuştur; uygulama veritabanına erişemediği için bağlantı kuramıyordur.
🤖 10 bağlantı açık ve ödünçte; ağ kopsaydı `Caused by` satırında bağlantı hatası görünürdü.
## C
Bağlantılar ödünçte ama sorgu çalıştırmıyor; büyük olasılıkla transaction açıkken başka bir şey bekleniyor.
🤖 Doğru: veritabanı boşta, bağlantılar uygulama tarafında tutuluyor.
## D
Havuz fazla büyüktür; bağlantılar birbirini yavaşlattığı için istekler zaman aşımına uğruyordur.
🤖 Fazla büyük havuz veritabanını yorardı; burada veritabanı boştadır.
## Doğru
C
## Açıklama
`total=10, active=10` havuzun dolu olduğunu ve bütün bağlantıların ödünçte olduğunu söyler. Veritabanı neredeyse boşta ve kilit bekleyen sorgu olmadığına göre bağlantılar sorgu çalıştırmıyor, yalnız **tutuluyordur** (C). En sık neden, `@Transactional` metot içindeki yavaş dış servis çağrısıdır; bağlantı sızıntısı ve `open-in-view` de aynı tabloyu üretir. Veritabanı sınırı dolsaydı (A) ya da ağ kopsaydı (B) havuz yeni bağlantı açamazdı: aynı hata metni çıkardı, ama `total` düşük kalır ve asıl neden `Caused by` satırında yazardı. Aşırı büyük havuzun belirtisi ise yorgun bir veritabanıdır (D).

# hikari-2 | İleri
## Soru
Bir servis saniyede 100 istek alıyor. Her istek, transaction açıkken 1,5 saniye süren bir dış servisi çağırıyor. Havuzda 10 bağlantı var ve sürekli tükeniyor. En doğru adım hangisidir?
## A
Dış çağrıyı transaction dışına almak; böylece bağlantı yalnız kısa SQL işleri süresince tutulur.
🤖 Doğru: tutma süresi düşünce aynı havuz yeter.
## B
Havuzu 200'e çıkarmak; hesap yaklaşık 150 bağlantı gösterdiği için bu değer rahatça yeter.
🤖 Hesap doğru, ama 150 boşta bekleyen bağlantı tutmak sorunu veritabanına taşır.
## C
`connection-timeout` değerini 60 saniyeye çıkarmak; istekler daha uzun bekleyince bağlantı bulur.
🤖 İstek hızı bağlantı dönüş hızını aştığı için kuyruk yalnız uzar.
## D
Sanal thread'leri açmak; bekleyen istekler ucuzladığı için havuz tükenmesi ortadan kalkar.
🤖 Beklemek ucuzlar ama bağlantı sayısı değişmez, tükenme sürer.
## Doğru
A
## Açıklama
Gereken bağlantı = istek hızı × tutma süresi. Şu an 100 × 1,5 = 150 bağlantı gerekir. Dış çağrı transaction dışına alınır ve SQL işi 20 ms sürerse 100 × 0,02 = 2 bağlantı yeter (A). Havuzu 200 yapmak kâğıt üzerinde yeterlidir ama her kopya 200 bağlantı açar, dış servis biraz daha yavaşlarsa o da tükenir (B). Bekleme süresini uzatmak kuyruğu büyütür (C). Sanal thread'ler bağlantı üretmez (D). Bölmenin bedelini de unutma: dış çağrı başarılı olup yazma başarısız olursa ne yapılacağı ayrıca tasarlanmalıdır.

# hikari-3 | İleri
## Soru
Aynı anda en fazla 8 iş çalışıyor. Her iş bir transaction açıyor ve içinden `REQUIRES_NEW` ile denetim kaydı yazıyor. Havuzun kendi kendini kilitlememesi için en az kaç bağlantı gerekir?
## A
8 bağlantı; içteki iş dıştaki transaction'ın bağlantısını yeniden kullanır.
🤖 `REQUIRES_NEW` ayrı bir bağlantı ister, dıştaki askıda ama ödünçtedir.
## B
16 bağlantı; daha azıyla kilitlenme her zaman kaçınılmazdır.
🤖 16 en rahat değerdir ama kilitlenmeyi önlemek için gereken en küçük sayı değildir.
## C
Sayı önemli değildir; veritabanı kilitlenmeyi fark edip işlerden birini geri alır.
🤖 Bekleme uygulamanın havuzundadır, veritabanı bunu göremez.
## D
9 bağlantı; sekiz iş birincisini alsa bile bir bağlantı boşta kalır ve işler sırayla ilerler.
🤖 Doğru: 8 × (2 - 1) + 1 = 9.
## Doğru
D
## Açıklama
`REQUIRES_NEW` dıştaki transaction'ı askıya alır ama bağlantısını bırakmaz; iş başına iki bağlantı gerekir (A yanlış). Formül: eşzamanlı iş × (iş başına bağlantı - 1) + 1 = 8 × 1 + 1 = **9** (D). Sekiz iş birer bağlantı aldığında dokuzuncu boştadır; biri onu alıp işini bitirir, iki bağlantısını da bırakır ve sıra ilerler. 16 bağlantı beklemeyi de kaldırır ama zorunlu alt sınır değildir (B). Bu en iyi boyut değil, yalnız kilitlenmeyi önleyen en küçük boyuttur. Veritabanı uygulama içindeki bu beklemeyi göremez (C).

# hikari-4 | Orta
## Soru
Uygulaman 12 kopya çalışıyor, her birinde `maximum-pool-size: 20`. PostgreSQL'de `max_connections` varsayılan değerinde (100). Ne beklersin?
## A
Sorun olmaz; havuz ayarı bütün kopyalar için ortaktır, toplam 20 bağlantı açılır.
🤖 Her kopya kendi havuzunu kurar.
## B
Toplam 240 bağlantı istenebilir; sınır dolunca bazı kopyalar veritabanından bağlantı reddi alır.
🤖 Doğru: 12 × 20 = 240, sınır ise 100.
## C
PostgreSQL fazla bağlantıları kuyruğa alır; istekler yavaşlar ama hata oluşmaz.
🤖 PostgreSQL sınırı aşan bağlantıyı bekletmez, reddeder.
## D
HikariCP veritabanının sınırını okuyup her kopyanın havuzunu kendiliğinden küçültür.
🤖 HikariCP böyle bir ayarlama yapmaz.
## Doğru
B
## Açıklama
Havuz her uygulama kopyasında ayrı kurulur: 12 × 20 = 240 bağlantı (B). PostgreSQL sınırı aşan bağlantıyı bekletmez, "too many clients already" hatasıyla reddeder (C yanlış). HikariCP bu sınırı bilmez (D). Hesabı en yüksek kopya sayısıyla yapmalı, kademeli güncellemede eski ve yeni kopyaların birlikte çalıştığını da eklemelisin. Çok sayıda kopya kaçınılmazsa araya PgBouncer gibi bir bağlantı toplayıcı koymak da bir seçenektir.

# hikari-5 | İleri
## Soru
`leak-detection-threshold: 20000` ayarını ekledin ve günlükte "Apparent connection leak detected" uyarısı gördün. Bu ne anlama gelir?
## A
HikariCP sızan bağlantıyı 20 saniye sonunda zorla kapattı ve yerine yenisini açtı.
🤖 Bu ayar bağlantıyı geri almaz, yalnız uyarı yazar.
## B
Bağlantının kesinlikle hiç kapatılmayacağı anlaşıldı; kodda `close()` çağrısı eksiktir.
🤖 Uzun süren ama sonunda biten bir iş de aynı uyarıyı üretir.
## C
Bir bağlantı 20 saniyeden uzun süredir ödünçte; sızıntı da olabilir, uzun süren bir iş de. Çağrı yığınına bakılmalıdır.
🤖 Doğru: uyarı bir şüphe bildirir, kararı sen verirsin.
## D
Veritabanı 20 saniyedir cevap vermiyor; ağ bağlantısı kopmuş kabul edilir.
🤖 Ayar cevap süresini değil, bağlantının havuz dışında kaldığı süreyi ölçer.
## Doğru
C
## Açıklama
`leak-detection-threshold`, bir bağlantı belirtilen süreden uzun havuz dışında kalırsa uyarı yazar (C). Bağlantıyı geri almaz ve kapatmaz (A). Uyarı kesin kanıt değildir: 25 saniye süren bir rapor sorgusu da aynı mesajı üretir (B). Uyarıyla birlikte gelen çağrı yığını, bağlantıyı hangi kodun aldığını gösterir. Ölçülen şey veritabanının cevap süresi değil, ödünçte geçen süredir (D).

# hikari-6 | Uzman
## Soru
Yük testinde havuz 10 iken bekleyen istek (`pending`) sürekli yüksek, bağlantı tutma süresi 5 ms, veritabanının işlemci kullanımı yüzde 25. Ne yaparsın?
## A
Havuzu ölçülü biçimde büyütüp testi yinelerim; tutma süresi kısa ve veritabanında boş kapasite var.
🤖 Doğru: burada sınır gerçekten havuzun boyutudur.
## B
Havuzu küçültürüm; küçük havuz her zaman büyük havuzdan hızlıdır.
🤖 Bu kural mutlak değildir; veritabanı boştayken havuzu küçültmek beklemeyi artırır.
## C
Transaction içindeki dış çağrıları ararım; bekleyen istek varsa neden daima budur.
🤖 Tutma süresi 5 ms olduğuna göre bağlantı boş yere tutulmuyor.
## D
`connection-timeout` değerini artırırım; istekler hata almazsa sorun çözülmüş sayılır.
🤖 Hatayı gizler, bekleme süresini ve kuyruğu değiştirmez.
## Doğru
A
## Açıklama
Önce tutma süresine bakılır: 5 ms kısadır, yani bağlantılar boş yere tutulmuyor (C elenir). Veritabanı yüzde 25 yükte, yani daha fazla eşzamanlı sorguyu kaldırabilir. Bu durumda sınır havuzun kendisidir; ölçülü büyütüp yeniden ölçmek doğrudur (A). "Küçük havuz her zaman hızlıdır" bir ezberdir (B): fazla büyük havuz veritabanını yorar, fazla küçük havuz da istekleri boş yere bekletir. Bekleme sınırını uzatmak belirtiyi gizler (D). Büyütürken toplamı kopya sayısıyla çarpıp veritabanının sınırıyla karşılaştırmayı unutma.
