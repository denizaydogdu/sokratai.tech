---
slug: serverless-faas
baslik: "Serverless ve FaaS: Soğuk Başlangıç, Eşzamanlılık, Bağlantılar ve Maliyet"
kademe: İleri
sira: 301
etiketler: 12
---

## Konu anlatımı

### Bu ne işe yarar?

Müşteri günde birkaç kez kimlik fotoğrafı yüklüyor ve senin fotoğrafı küçültmen gerekiyor. İş iki saniye sürüyor. Bunun için bütün gün açık duran bir sunucu tutmak, günde üç müşterisi olan bir dükkân için tam zamanlı çalışan almaya benzer.

**Serverless** (sunucusuz) yaklaşımda yalnız işlevi yazarsın. Sağlayıcı, olay gelince onu çalıştırır, iş bitince ücreti durdurur. Sunucu elbette vardır, ama onu sen açmaz, yamalamaz ve ölçeklemezsin. Bu modelin kod çalıştıran parçasına **FaaS** (Function as a Service: hizmet olarak işlev) denir. En bilinen örneği AWS Lambda'dır; Google Cloud ve Azure'da da karşılıkları vardır.

Kolaylığın bedeli, alıştığın bazı varsayımların bozulmasıdır: süreç hep açık değildir, bağlantı havuzu beklediğin gibi çalışmaz ve aynı olay iki kez gelebilir. Bu konu o varsayımları anlatıyor.

### Temel kavramlar

- **Handler**: Her olayda çağrılan metot.
- **Çalışma ortamı (execution environment)**: Kodunun içinde çalıştığı yalıtılmış kutu.
- **Soğuk başlangıç (cold start)**: Hazır ortam olmadığı için önce ortamın açılması ve kodunun hazırlanması.
- **Sıcak başlangıç (warm start)**: Daha önce açılmış, dondurulmuş ortamın yeniden kullanılması.
- **Eşzamanlılık (concurrency)**: Aynı anda işlenen istek sayısı.
- **Tetikleyici (trigger)**: İşlevi çalıştıran olay: HTTP isteği, kuyruk mesajı, dosya yükleme, zamanlayıcı.
- **Sıfıra inme (scale to zero)**: İş yokken hiçbir kopyanın çalışmaması ve çalışma ücreti ödenmemesi.

```svg
<svg viewBox="0 0 660 224" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Soğuk ve sıcak başlangıç">
  <defs>
    <marker id="fnomur-ok" markerWidth="8" markerHeight="8" refX="6" refY="3" orient="auto">
      <path d="M0 0 L6 3 L0 6 Z" fill="#5D7789"/>
    </marker>
  </defs>
  <text x="330" y="20" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">Aynı işlev: soğuk ve sıcak çağrı</text>
  <text x="16" y="48" text-anchor="start" font-size="11" font-weight="700" fill="#B23B3B" font-family="system-ui">Soğuk başlangıç: hazır ortam yok</text>
  <rect x="16" y="56" width="146" height="46" rx="9" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
  <text x="89" y="75" text-anchor="middle" font-size="11.5" font-weight="700" fill="#186399" font-family="system-ui">Ortamı aç</text>
  <text x="89" y="93" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">kodu indir</text>
  <rect x="176" y="56" width="206" height="46" rx="9" fill="#FBE9E9" stroke="#B23B3B" stroke-width="1.5"/>
  <text x="279" y="75" text-anchor="middle" font-size="11.5" font-weight="700" fill="#B23B3B" font-family="system-ui">Hazırlık kodu</text>
  <text x="279" y="93" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">JVM, Spring, bağlantılar</text>
  <rect x="396" y="56" width="120" height="46" rx="9" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
  <text x="456" y="75" text-anchor="middle" font-size="11.5" font-weight="700" fill="#25804C" font-family="system-ui">İşini yap</text>
  <text x="456" y="93" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">handler</text>
  <rect x="530" y="56" width="118" height="46" rx="9" fill="#FFFFFF" stroke="#5D7789" stroke-width="1.5"/>
  <text x="589" y="75" text-anchor="middle" font-size="11.5" font-weight="700" fill="#5D7789" font-family="system-ui">Dondur</text>
  <text x="589" y="93" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">bir süre bekler</text>
  <path d="M162 79 L174 79" stroke="#5D7789" stroke-width="1.6" fill="none" marker-end="url(#fnomur-ok)"/>
  <path d="M382 79 L394 79" stroke="#5D7789" stroke-width="1.6" fill="none" marker-end="url(#fnomur-ok)"/>
  <path d="M516 79 L528 79" stroke="#5D7789" stroke-width="1.6" fill="none" marker-end="url(#fnomur-ok)"/>
  <text x="16" y="130" text-anchor="start" font-size="11" font-weight="700" fill="#25804C" font-family="system-ui">Sıcak başlangıç: dondurulmuş ortam yeniden kullanılır</text>
  <rect x="396" y="138" width="120" height="46" rx="9" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
  <text x="456" y="157" text-anchor="middle" font-size="11.5" font-weight="700" fill="#25804C" font-family="system-ui">İşini yap</text>
  <text x="456" y="175" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">handler</text>
  <rect x="530" y="138" width="118" height="46" rx="9" fill="#FFFFFF" stroke="#5D7789" stroke-width="1.5"/>
  <text x="589" y="157" text-anchor="middle" font-size="11.5" font-weight="700" fill="#5D7789" font-family="system-ui">Dondur</text>
  <text x="589" y="175" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">bir süre bekler</text>
  <path d="M516 161 L528 161" stroke="#5D7789" stroke-width="1.6" fill="none" marker-end="url(#fnomur-ok)"/>
  <text x="206" y="165" text-anchor="middle" font-size="10.5" fill="#5D7789" font-family="system-ui">ortam açma ve hazırlık adımları atlanır</text>
  <text x="330" y="210" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">Handler: her olayda çağrılan metot. Dışındaki kod yalnız soğuk başlangıçta çalışır.</text>
</svg>
```

### Nasıl çalışır?

Aşağıdaki sayılar AWS Lambda'nın standart işlevleri içindir ve 23 Aralık 2026'da resmî belgelerden alınmıştır. Bu sınırlar zamanla değişir, kullanmadan önce güncel belgeye bak.

S3, AWS'nin dosya saklama servisidir; aşağıdaki işlev oraya dosya yüklenince çalışır.

```java
public class FotoKucult implements RequestHandler<S3Event, Void> {
    // Handler dışı: yalnız soğuk başlangıçta çalışır, sonraki çağrılar yeniden kullanır
    private final S3Client s3 = S3Client.create();

    @Override
    public Void handleRequest(S3Event olay, Context ctx) {
        // Her olayda çalışır: dosyayı oku, küçült, yaz
        return null;
    }
}
```

**Soğuk başlangıç.** İlk istekte kod indirilir, ortam açılır ve handler dışındaki kod çalışır. AWS'nin belgesine göre bu süre 100 ms'nin altından 1 saniyenin üstüne kadar değişir ve çağrıların genellikle %1'inden azında görülür. Yüzde küçük görünür, ama seyrek çağrılan bir işlevde kullanıcının çoğu isteği o %1'e denk gelebilir.

Java'da sürenin önemli bir kısmı çoğu zaman JVM'den değil, üstüne kurduklarından gelir. Bir dizüstü bilgisayarda ölçtük: yalnız ekrana yazan bir Java programı 0,03-0,04 saniyede açılıp kapandı. Bu eğitim sitesinin Spring Boot uygulaması ise 4,5 saniyede açıldı. Lambda'da süreler farklı çıkar, ama ders aynıdır: hazırlık kodunu küçült. Seçeneklerin:

- **Az bağımlılık**: Küçük bir işlev için bütün Spring'i ayağa kaldırma.
- **SnapStart**: Lambda, hazırlığı bitmiş ortamın anlık görüntüsünü saklar ve oradan başlatır. Hazırlık sırasında üretilen rastgele değer ya da kimlik bütün kopyalarda **aynı** olabilir; bunları handler içinde üret. Açılmış ağ bağlantılarının da geçerliliğini denetle. Seyrek çağrılan işlevde kazanç daha az olabilir. Yalnız yayımlanmış sürümde çalışır ve aşağıdaki "önceden hazır ortam" ile birlikte kullanılamaz.
- **Önceden hazır ortam (provisioned concurrency)**: Belirli sayıda ortam sürekli hazır tutulur. Gecikme düşer, ama artık boşta da ücret ödersin.
- **Native image**: Açılış hızlanır, derleme ve uyumluluk işi artar (92 numaralı konu).

**Bir ortam, aynı anda tek istek.** Spring Boot sunucusunda tek süreç yüzlerce isteği birlikte işler. Standart Lambda işlevinde ise eşzamanlı her istek için ayrı bir ortam gerekir. Gereken sayı şöyle bulunur:

```text
eşzamanlılık = saniyedeki istek × isteğin süresi (saniye)
```

Saniyede 100 istek, istek başına 0,5 saniye: 50 ortam. Hesap başına varsayılan sınır, bir bölgedeki **bütün** işlevler için toplam 1.000'dir. Yeni açılan hesaplarda sınır daha düşük başlar. Yani çok çağrılan önemsiz bir işlev, ödeme işlevinin payını tüketebilir. Bunu önlemek için kritik işleve pay ayrılır ya da diğerine üst sınır konur.

**Veritabanı bağlantısı.** Ortamlar ayrı olduğu için bağlantılar da ayrıdır. 298 numaralı konudaki havuz burada işe yaramaz.

```svg
<svg viewBox="0 0 660 226" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Her ortam ayrı veritabanı bağlantısı açar">
  <defs>
    <marker id="fnbag-ok" markerWidth="8" markerHeight="8" refX="6" refY="3" orient="auto">
      <path d="M0 0 L6 3 L0 6 Z" fill="#5D7789"/>
    </marker>
  </defs>
  <text x="330" y="20" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">Ölçeklenen işlev, ölçeklenmeyen veritabanı</text>
  <rect x="12" y="40" width="190" height="96" rx="9" fill="#FDF3E0" stroke="#B07D20" stroke-width="1.5"/>
  <text x="107" y="59" text-anchor="middle" font-size="11.5" font-weight="700" fill="#B07D20" font-family="system-ui">Ani yük</text>
  <text x="107" y="77" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">500 istek aynı anda</text>
  <text x="107" y="93" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">500 ayrı ortam açılır</text>
  <text x="107" y="109" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">her birinde 1 bağlantı</text>
  <rect x="236" y="40" width="190" height="96" rx="9" fill="#FBE9E9" stroke="#B23B3B" stroke-width="1.5"/>
  <text x="331" y="59" text-anchor="middle" font-size="11.5" font-weight="700" fill="#B23B3B" font-family="system-ui">PostgreSQL</text>
  <text x="331" y="77" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">sınır: 100 bağlantı</text>
  <text x="331" y="93" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">400 ortam bağlanamaz</text>
  <text x="331" y="109" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">isteklerin çoğu hata alır</text>
  <rect x="460" y="40" width="188" height="96" rx="9" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
  <text x="554" y="59" text-anchor="middle" font-size="11.5" font-weight="700" fill="#25804C" font-family="system-ui">Çareler</text>
  <text x="554" y="77" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">eşzamanlılık sınırı</text>
  <text x="554" y="93" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">araya bağlantı toplayıcı</text>
  <text x="554" y="109" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">işi kuyruğa almak</text>
  <path d="M202 88 L234 88" stroke="#5D7789" stroke-width="1.6" fill="none" marker-end="url(#fnbag-ok)"/>
  <path d="M426 88 L458 88" stroke="#5D7789" stroke-width="1.6" fill="none" marker-end="url(#fnbag-ok)"/>
  <rect x="12" y="152" width="636" height="60" rx="9" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
  <text x="330" y="171" text-anchor="middle" font-size="11.5" font-weight="700" fill="#186399" font-family="system-ui">Havuz neden kurtarmaz?</text>
  <text x="330" y="189" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">Havuz tek ortamın içindedir. Her ortam aynı anda tek istek işlediği için</text>
  <text x="330" y="205" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">havuzdaki fazla bağlantılar boş bekler; ortamlar birbirinin havuzunu kullanamaz.</text>
</svg>
```

İşlevde havuz boyutunu 1 tut, bağlantıyı handler dışında aç ve yeniden kullan. Asıl korumayı ise eşzamanlılık sınırı ve araya konan bağlantı toplayıcı sağlar (connection pooler: çok sayıda istemciyi az sayıda veritabanı bağlantısından geçiren ara katman; AWS'de RDS Proxy, PostgreSQL için PgBouncer).

**Aynı olay iki kez gelebilir.** Lambda, eşzamansız çağrıda işlev hata verirse varsayılan olarak **iki kez daha** dener. Kuyruktan okurken de her mesajı "en az bir kez" işler. Tahsilat yapan bir işlev, parayı çektikten sonra zaman aşımına uğrarsa ikinci deneme parayı yeniden çeker. Çare idempotency'dir (aynı isteğin tekrarı sonucu değiştirmez). Olayın kimliğini benzersiz anahtarla ve durumuyla ("başladı", "bitti") kaydet, bankaya da her denemede **aynı işlem anahtarını** gönder. "Bitti" kaydı görürsen işi atla. Yarıda kalmış bir kayıt görürsen atlama: aynı anahtarla yeniden dene ya da bankaya sonucu sor (130 numaralı konu).

**Ortam donar.** Handler dönünce ortam dondurulur. Arka planda başlattığın iş (`@Async`, ayrı thread) yarıda kalır; ortam yeniden kullanılırsa sonra sürer, kullanılmazsa hiç bitmez. `@Scheduled` da çalışmaz, çünkü sürekli açık bir süreç yoktur; zamanlamayı sağlayıcının zamanlayıcısı yapar. Dönmeden önce bütün işin bittiğinden emin ol.

**Bellekteki durum güvenilmezdir.** Statik alanlar sıcak çağrılar arasında kalır, ama hangi isteğin hangi ortama düşeceğini bilemezsin. Önbellek olarak kullanabilirsin. Doğruluk için kullanma ve kullanıcıya özel veriyi orada bırakma: sonraki istek başka bir kullanıcınındır.

**Süre sınırı.** Bir çağrı en fazla 30 dakika sürebilir. Zincirin geri kalanına da bak: önündeki API geçidinin (API gateway: dışarıdan gelen HTTP isteğini işleve ileten servis) kendi zaman aşımı çoğunlukla çok daha kısadır. Uzun işte önce işi kuyruğa yaz, yazma başarılı olunca HTTP isteğine "alındı" cevabını dön.

**Maliyet nasıl hesaplanır?** İki kalem vardır: çağrı sayısı ve **GB-saniye** (ayırdığın bellek × çalışma süresi). Hazırlık kodunun süresi de ücrete girer.

```text
ayda 1.000.000 çağrı × 0,2 saniye × 0,5 GB = 100.000 GB-saniye
```

Bu iş ay boyunca ortalama yalnız 0,08 ortamı meşgul eder; sunucu tutsan zamanın çoğunda boş dururdu. Trafik gün boyu düzenliyse tablo tersine döner: hiç boş kalmayan bir sunucu genellikle daha ucuzdur. Karar için kendi çağrı sayını, süreni ve belleğini güncel fiyat sayfasına koy. Günlük kaydı, ağ çıkışı ve API geçidi ücretlerini de ekle; bunlar bazen işlevin kendisinden pahalıdır.

```svg
<svg viewBox="0 0 660 214" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Serverless ne zaman uygun">
  <defs>
    <marker id="fnsecim-ok" markerWidth="8" markerHeight="8" refX="6" refY="3" orient="auto">
      <path d="M0 0 L6 3 L0 6 Z" fill="#5D7789"/>
    </marker>
  </defs>
  <text x="330" y="20" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">Hangi iş nereye?</text>
  <rect x="12" y="38" width="204" height="110" rx="9" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
  <text x="114" y="57" text-anchor="middle" font-size="11.5" font-weight="700" fill="#25804C" font-family="system-ui">İşlev (serverless)</text>
  <text x="114" y="75" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">arada bir gelen iş</text>
  <text x="114" y="91" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">dosya yüklenince küçültme</text>
  <text x="114" y="107" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">gecelik kısa görev</text>
  <text x="114" y="123" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">bekleyebilen kuyruk işi</text>
  <rect x="228" y="38" width="204" height="110" rx="9" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
  <text x="330" y="57" text-anchor="middle" font-size="11.5" font-weight="700" fill="#186399" font-family="system-ui">Sürekli açık servis</text>
  <text x="330" y="75" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">gün boyu düzenli trafik</text>
  <text x="330" y="91" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">düşük ve sabit gecikme</text>
  <text x="330" y="107" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">çok veritabanı bağlantısı</text>
  <text x="330" y="123" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">bellekte tutulan durum</text>
  <rect x="444" y="38" width="204" height="110" rx="9" fill="#FDF3E0" stroke="#B07D20" stroke-width="1.5"/>
  <text x="546" y="57" text-anchor="middle" font-size="11.5" font-weight="700" fill="#B07D20" font-family="system-ui">Toplu iş (batch)</text>
  <text x="546" y="75" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">saatlerce süren hesap</text>
  <text x="546" y="91" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">büyük bellek ihtiyacı</text>
  <text x="546" y="107" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">kaldığı yerden devam</text>
  <text x="546" y="123" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">222 ve 223. konular</text>
  <rect x="12" y="160" width="636" height="42" rx="9" fill="#FFFFFF" stroke="#5D7789" stroke-width="1.5"/>
  <text x="330" y="179" text-anchor="middle" font-size="11.5" font-weight="700" fill="#5D7789" font-family="system-ui">İkisi birlikte kullanılabilir: ana servis sürekli açık, yan işler işlev olur.</text>
</svg>
```

### Sık karıştırılanlar ve tuzaklar

- **"Serverless sonsuz ölçeklenir."** → İşlev hızla çoğalır, ama hesap sınırı vardır ve arkasındaki veritabanı aynı hızla çoğalmaz.
- **"İşlevi her 5 dakikada bir çağırırım, soğuk başlangıç kalmaz."** → Bu yalnız bir ortamı sıcak tutar. Aynı anda ikinci istek gelirse o yine soğuk başlar.
- **"Belleği düşürürsem ucuzlar."** → Lambda'da işlemci payı bellekle birlikte artar. Bellek azalınca iş uzayabilir ve toplam ücret aynı kalabilir, hatta artabilir. Birkaç değerle ölç.
- **"Mikroservislerimi işlevlere bölerim."** → Birbirini bekleyerek çağıran işlevlerde her halka kendi soğuk başlangıcını ekler, bekleyen işlev de ücret yazdırmayı sürdürür. Zincir yerine kuyruk ya da iş akışı servisi kullanılır.
- **"Sağlayıcıyı sonra değiştiririz."** → Handler kodu kolay taşınır. Tetikleyiciler, yetkiler ve kuyruklar taşınmaz. İş mantığını handler'dan ayrı, düz Java sınıflarında tut; hem test etmesi hem taşıması kolaylaşır.

### Tek cümlede

Serverless, seyrek ve dalgalı işlerde boşta sunucu parası ödememeni sağlar; karşılığında soğuk başlangıcı, istek başına ayrı ortamı ve tekrar gelebilecek olayı hesaba katar, arkadaki veritabanını eşzamanlılık sınırıyla korursun.

# sunucusuz-1 | Temel
## Soru
Bir serverless işlev uzun süredir çağrılmadı. Yeni gelen istek 1,8 saniye, hemen ardından gelen istek 40 ms sürdü. Fark nereden gelir?
## A
İkinci isteğin cevabı sağlayıcının önbelleğinden verildi, işlev hiç çalışmadı.
🤖 İşlev cevapları kendiliğinden önbelleğe alınmaz.
## B
İlk istekte ortam açıldı ve hazırlık kodu çalıştı; ikincisi hazır ortamı yeniden kullandı.
🤖 Doğru: soğuk ve sıcak başlangıç farkı.
## C
İlk istek sırasında veritabanı kapalıydı, sağlayıcı onu yeniden başlattı.
🤖 Sağlayıcı işlev için veritabanını kapatıp açmaz.
## D
İkinci istek daha küçük olduğu için sağlayıcı ona daha hızlı bir sunucu verdi.
🤖 Ortam, isteğin boyutuna göre seçilmez.
## Doğru
B
## Açıklama
Hazır ortam yoksa kod indirilir, ortam açılır ve handler dışındaki kod çalışır: **soğuk başlangıç**. İş bitince ortam bir süre dondurulmuş bekler; bu sürede gelen istek onu yeniden kullanır ve yalnız handler çalışır (B). Cevap kendiliğinden önbelleğe alınmaz (A), veritabanı (C) ve istek boyutu (D) bu farkı açıklamaz.

# sunucusuz-2 | İleri
## Soru
Bir işlev kampanya anında 600 eşzamanlı isteğe çıkıyor ve PostgreSQL bağlantı reddetmeye başlıyor. Her işlevde HikariCP havuzu 10. En doğru ilk adım hangisidir?
## A
Havuzu 50'ye çıkarmak; her ortam daha çok isteği aynı bağlantılarla karşılar.
🤖 Standart işlevde ortam aynı anda tek istek işler, fazlası boş bekler.
## B
`connection-timeout` değerini artırmak; veritabanı sonunda bütün bağlantıları kabul eder.
🤖 Sınır dolduğunda beklemek yeni bağlantı kapasitesi yaratmaz.
## C
İşlevin süresini uzatmak; istekler yavaşlayınca aynı anda daha az ortam açılır.
🤖 Süre uzarsa eşzamanlılık artar, durum kötüleşir.
## D
Havuzu 1'e indirip işleve eşzamanlılık sınırı koymak ve araya bir bağlantı toplayıcı eklemek.
🤖 Doğru: hem ortam başına bağlantı hem toplam sayı denetlenir.
## Doğru
D
## Açıklama
Eşzamanlı her istek ayrı ortamda çalışır; 600 ortam en az 600 bağlantı demektir, havuz 10 ise bu sayı daha da büyüyebilir. Ortam aynı anda tek istek işlediği için 1 bağlantı çoğunlukla yeter. Toplamı ise eşzamanlılık sınırı ve bağlantı toplayıcı denetler (D). Havuzu büyütmek (A) sorunu çoğaltır. Beklemek kapasite yaratmaz (B). Süre uzarsa eşzamanlılık = istek × süre formülüne göre daha çok ortam açılır (C).

# sunucusuz-3 | İleri
## Soru
Eşzamansız tetiklenen tahsilat işlevi bazen müşteriden iki kez para çekiyor. Günlükte ilk çağrının zaman aşımına uğradığı görülüyor. Ne oluyor?
## A
İlk çağrı parayı çekti ama bitemeden kesildi; sağlayıcı olayı yeniden denedi ve işlev aynı olayı tekrar işledi.
🤖 Doğru: yeniden deneme ile idempotent olmayan iş birleşti.
## B
Sağlayıcı her olayı hız için iki ortamda birden çalıştırır, ilk biteni kabul eder.
🤖 Böyle bir yarıştırma yapılmaz.
## C
Sıcak ortamda önceki müşterinin statik verisi kaldığı için ikinci kez ona tahsilat yapıldı.
🤖 Bu gerçek bir risktir, ama buradaki zaman aşımı kaydını açıklamaz.
## D
Zaman aşımı transaction'ı geri aldığı için banka tahsilatı iki parçaya böldü.
🤖 Banka çağrısı senin transaction'ının parçası değildir.
## Doğru
A
## Açıklama
Eşzamansız çağrıda hata ve zaman aşımı yeniden denenir (Lambda'da varsayılan iki ek deneme). İlk çağrı parayı çekmiş ama başarı bildirmeden kesilmişse ikinci deneme aynı işi tekrarlar (A). Süreyi uzatmak olasılığı düşürür, sorunu bitirmez. Kalıcı çare **idempotency**'dir: olayın kimliği benzersiz anahtarla kaydedilir ve bankaya da aynı işlem anahtarı gönderilir. Olay iki ortamda yarıştırılmaz (B). Statik veri ayrı bir risktir (C). Dış çağrı veritabanı transaction'ına dahil değildir (D).

# sunucusuz-4 | İleri
## Soru
Lambda SnapStart açtıktan sonra farklı ortamların aynı "rastgele" işlem numarasını ürettiği görüldü. En olası neden nedir?
## A
SnapStart rastgele sayı üretimini hız için kapatır; numaralar veritabanından alınmalıdır.
🤖 Rastgele üretim kapanmaz, sorun değerin ne zaman üretildiğidir.
## B
İki ortam aynı anda başladığı için sistem saatleri eşitlendi ve aynı numara çıktı.
🤖 Sorun saatten değil, ortak anlık görüntüden gelir.
## C
Numara hazırlık kodunda üretilmiş ve anlık görüntüye girmiş; görüntüden açılan her ortam aynı değerle başlıyor.
🤖 Doğru: tek kez üretilen değer bütün kopyalara dağılır.
## D
Sıcak ortam yeniden kullanılmadığı için sayaç her seferinde sıfırlanıyor.
🤖 Yeniden kullanım değil, görüntüdeki ortak değer belirleyicidir.
## Doğru
C
## Açıklama
SnapStart, hazırlığı tamamlanmış ortamın bellek görüntüsünü saklar ve yeni ortamları oradan başlatır. Hazırlık sırasında üretilen kimlik, gizli değer ya da rastgelelik tohumu görüntüye girer ve bütün kopyalarda aynı olur (C). Benzersiz olması gereken değerleri handler içinde üret. AWS belgeleri bu durumu açıkça uyarır. Aynı mantıkla, hazırlıkta açılmış ağ bağlantılarının da hâlâ geçerli olup olmadığı denetlenmelidir.

# sunucusuz-5 | Orta
## Soru
Spring uygulamanı işleve taşıdın. HTTP cevabını döndükten sonra `@Async` ile gönderilen e-postaların bir kısmı hiç gitmiyor. Neden?
## A
Handler dönünce ortam donduruluyor; arka plandaki iş yarım kalıyor ve ortam yeniden kullanılmazsa hiç tamamlanmıyor.
🤖 Doğru: cevap döndükten sonra işlemci süresi garanti değildir.
## B
Serverless ortamlarda birden çok thread açılamaz, `@Async` metotları hiç başlamaz.
🤖 Thread açılabilir, sorun cevap sonrasında ortamın donmasıdır.
## C
E-posta sunucuları işlevlerden gelen bağlantıları her zaman reddeder.
🤖 Genel bir kural değildir; bir kısmı giden e-postaları da açıklamaz.
## D
`@Async` yalnız soğuk başlangıçta çalışır, sıcak çağrılarda yok sayılır.
🤖 Çağrı türüne göre böyle bir ayrım yoktur.
## Doğru
A
## Açıklama
Handler dönünce ortam dondurulur. O anda süren arka plan işi durur; ortam yeniden kullanılırsa kaldığı yerden sürer, kapatılırsa kaybolur (A). Bu yüzden belirti "bazen gidiyor" biçimindedir. Çözüm, e-postayı dönmeden önce tamamlamak ya da bir kuyruğa yazıp ayrı bir işlevle göndermektir. Thread açılabilir (B), ama sonrasında işlemci süresi verileceğinin garantisi yoktur. E-posta sunucularının işlevleri reddetmesi (C) yalnız bir kısmının gitmemesini açıklamaz. `@Async` soğuk ve sıcak çağrıda aynı davranır (D).

# sunucusuz-6 | Uzman
## Soru
Bir servis gün boyu saniyede 200 istek alıyor, istek başına 100 ms sürüyor ve gecikmenin hep düşük olması gerekiyor. Ekip "serverless daha ucuz" diyor. En iyi değerlendirme hangisidir?
## A
Haklılar; kullandığın kadar ödediğin için serverless her yükte sunucudan ucuzdur.
🤖 Yük sürekliyse boşta kalmayan sunucunun birim maliyeti genellikle daha düşüktür.
## B
Haksızlar; serverless işlevler HTTP isteği karşılayamaz, yalnız kuyruk işler.
🤖 HTTP ile tetiklenen işlevler yaygındır.
## C
Karar verilemez; serverless maliyeti önceden hesaplanamaz, ancak fatura gelince görülür.
🤖 Çağrı sayısı, süre ve bellekle önceden hesaplanır.
## D
Şüpheli; ortalama 20 ortam gün boyu dolu olur, tasarruf edilecek boş zaman azdır. İki seçenek gerçek sayılarla karşılaştırılmalı.
🤖 Doğru: serverless'ın kazancı boş zamandan gelir.
## Doğru
D
## Açıklama
Eşzamanlılık = 200 × 0,1 = 20. Yani gün boyu ortalama 20 ortam doludur ve "boşta ödememe" avantajı neredeyse kalmaz (D). Aynı yükü birkaç sürekli açık kopya karşılayabilir, çünkü her biri birçok isteği birlikte işler ve soğuk başlangıç yaşanmaz. Serverless her yükte ucuz değildir (A), HTTP karşılayabilir (B) ve maliyeti önceden hesaplanabilir (C): çağrı sayısı, GB-saniye, API geçidi, günlük ve ağ ücretleri toplanır. Sunucu tarafında da işletme emeğini hesaba katmayı unutma.
