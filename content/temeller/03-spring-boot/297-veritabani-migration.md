---
slug: veritabani-migration
baslik: "Veritabanı Şema Değişikliği: Flyway, Liquibase ve Kesintisiz Migration"
kademe: İleri
sira: 297
etiketler: 12
---

## Konu anlatımı

### Bu ne işe yarar?

Kodunu Git'te tutuyorsun: hangi satır ne zaman değişti, hangi sürüm nerede çalışıyor, hepsi belli. Peki veritabanı şeması? Geliştirici kendi bilgisayarında `ALTER TABLE` çalıştırır, test ortamına da elle uygular, canlıda ise unutur. Yeni sürüm yayına çıkar ve "column kanal does not exist" hatası gelir.

**Migration** (veritabanı şema değişikliği) bu boşluğu kapatır. Her şema değişikliği, numaralı bir dosya olarak kodla birlikte depoda durur. Bir araç bu dosyaları her ortamda aynı sırayla uygular ve neyi uyguladığını veritabanındaki bir tabloya yazar. Java dünyasında iki yaygın araç vardır: **Flyway** ve **Liquibase**.

Aracı kurmak işin kolay kısmıdır. Zor kısım şudur: canlıda uygulama durmadan çalışırken tabloyu değiştirmek. Bu konunun ağırlığı orada.

### Temel kavramlar

- **Migration dosyası**: Tek bir şema değişikliğini anlatan, sürüm numaralı dosya. Flyway'de adı `V3__kredi_kanal_ekle.sql` gibidir (iki alt çizgi).
- **Geçmiş tablosu**: Hangi dosyanın uygulandığını tutan tablo. Flyway'de `flyway_schema_history`, Liquibase'de `databasechangelog`.
- **Checksum**: Dosya içeriğinden hesaplanan özet değer. Uygulanmış bir dosya sonradan değişirse araç bunu buradan anlar.
- **Backfill**: Yeni sütunu eski satırlar için sonradan doldurma işi.
- **Genişlet, geçir, daralt (expand and contract)**: Kırıcı bir değişikliği, her adımı çalışan kodla uyumlu üç aşamaya bölmek.
- **Kademeli güncelleme (rolling update)**: Eski sürümün kopyalarını tek tek yenisiyle değiştirmek. Bu sırada iki sürüm aynı veritabanını kullanır.

```svg
<svg viewBox="0 0 660 214" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Migration dosyaları sırayla uygulanır ve geçmiş tablosuna yazılır">
  <defs>
    <marker id="gocsema-ok" markerWidth="8" markerHeight="8" refX="6" refY="3" orient="auto">
      <path d="M0 0 L6 3 L0 6 Z" fill="#5D7789"/>
    </marker>
  </defs>
  <text x="330" y="20" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">Uygulama açılırken Flyway ne yapar?</text>
  <rect x="12" y="36" width="196" height="92" rx="9" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
  <text x="110" y="55" text-anchor="middle" font-size="11.5" font-weight="700" fill="#186399" font-family="system-ui">Depodaki dosyalar</text>
  <text x="110" y="73" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">V1__kredi_tablosu.sql</text>
  <text x="110" y="89" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">V2__taksit_tablosu.sql</text>
  <text x="110" y="105" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">V3__kredi_kanal_ekle.sql</text>
  <rect x="232" y="36" width="196" height="92" rx="9" fill="#FDF3E0" stroke="#B07D20" stroke-width="1.5"/>
  <text x="330" y="55" text-anchor="middle" font-size="11.5" font-weight="700" fill="#B07D20" font-family="system-ui">Flyway karşılaştırır</text>
  <text x="330" y="73" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">geçmişte olan: checksum aynı mı?</text>
  <text x="330" y="89" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">geçmişte olmayan: sırayla çalıştır</text>
  <text x="330" y="105" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">checksum farklı: açılışı durdur</text>
  <rect x="452" y="36" width="196" height="92" rx="9" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
  <text x="550" y="55" text-anchor="middle" font-size="11.5" font-weight="700" fill="#25804C" font-family="system-ui">flyway_schema_history</text>
  <text x="550" y="73" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">1 · checksum · başarılı</text>
  <text x="550" y="89" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">2 · checksum · başarılı</text>
  <text x="550" y="105" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">3 · yeni satır eklenir</text>
  <path d="M208 82 L230 82" stroke="#5D7789" stroke-width="1.6" fill="none" marker-end="url(#gocsema-ok)"/>
  <path d="M428 82 L450 82" stroke="#5D7789" stroke-width="1.6" fill="none" marker-end="url(#gocsema-ok)"/>
  <rect x="12" y="146" width="636" height="54" rx="9" fill="#FFFFFF" stroke="#5D7789" stroke-width="1.5"/>
  <text x="330" y="165" text-anchor="middle" font-size="11.5" font-weight="700" fill="#5D7789" font-family="system-ui">Sonuç: her ortam aynı adımlardan geçer</text>
  <text x="330" y="183" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">Test, ön canlı ve canlı ortamda şemanın hangi sürümde olduğu tablodan okunur.</text>
</svg>
```

### Nasıl çalışır?

Spring Boot, sınıf yolunda Flyway'i bulursa migration'ları **uygulama açılırken** çalıştırır; JPA bundan sonra başlar. Dosyalar varsayılan olarak `src/main/resources/db/migration` altında aranır. Spring Boot 4'te `spring-boot-starter-flyway` bağımlılığı eklenir. PostgreSQL için `org.flywaydb:flyway-database-postgresql` modülü de gerekir.

```sql
-- V3__kredi_kanal_ekle.sql
ALTER TABLE kredi ADD COLUMN kanal text;
```

Hibernate'in `ddl-auto=update` ayarı bu işin yerini tutmaz. Neyi değiştirdiğini kayda geçirmez, sütun adını değiştirdiğini anlamaz (yeni sütun ekler, eskisi kalır) ve veriyi taşımaz. Canlıda yaygın tercih `spring.jpa.hibernate.ddl-auto=validate` olur: Hibernate şemaya dokunmaz, yalnız varlık sınıflarıyla uyuşup uyuşmadığını denetler.

**Uygulanmış dosya değiştirilmez.** Flyway her dosyanın checksum'ını saklar ve açılışta yeniden hesaplar. Uygulanmış `V3` dosyasını düzeltirsen o dosyayı daha önce çalıştırmış her ortamda açılış durur. Doğrusu, düzeltmeyi yeni bir dosyayla (`V4`) yapmaktır. `flyway repair` komutu checksum'ları eşitler, ama değişen SQL'i çalıştırmaz. Yani hatayı susturur, ortamlar arasındaki farkı kapatmaz.

**Çalışan kodla uyum.** Kademeli güncelleme sırasında yeni şemayla eski kod yan yana çalışır. Bu yüzden her migration, **o an canlıda olan kodla** uyumlu olmalıdır. Şunu deneyelim: `kredi` tablosunda `musteri_adi` sütununun adını tek adımda `ad_soyad` yaptık. Eski kodun bir sonraki yazması şu cevabı aldı:

```text
ERROR:  column "musteri_adi" of relation "kredi" does not exist
```

Çözüm, değişikliği üç aşamaya bölmektir.

```svg
<svg viewBox="0 0 660 262" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Sütun adını genişlet, geçir, daralt adımlarıyla değiştirme">
  <defs>
    <marker id="gocesne-ok" markerWidth="8" markerHeight="8" refX="6" refY="3" orient="auto">
      <path d="M0 0 L6 3 L0 6 Z" fill="#5D7789"/>
    </marker>
  </defs>
  <text x="330" y="20" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">musteri_adi sütunu ad_soyad oluyor: genişlet, geçir, daralt</text>
  <rect x="12" y="36" width="200" height="112" rx="9" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
  <text x="112" y="55" text-anchor="middle" font-size="11.5" font-weight="700" fill="#186399" font-family="system-ui">1. GENİŞLET</text>
  <text x="112" y="73" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">ad_soyad sütununu ekle</text>
  <text x="112" y="89" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">(boş olabilir)</text>
  <text x="112" y="105" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">eski kod bundan etkilenmez</text>
  <text x="112" y="121" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">musteri_adi yerinde durur</text>
  <rect x="230" y="36" width="200" height="112" rx="9" fill="#FDF3E0" stroke="#B07D20" stroke-width="1.5"/>
  <text x="330" y="55" text-anchor="middle" font-size="11.5" font-weight="700" fill="#B07D20" font-family="system-ui">2. GEÇİR</text>
  <text x="330" y="73" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">yeni kod iki sütuna da yazar</text>
  <text x="330" y="89" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">eski satırlar parça parça dolar</text>
  <text x="330" y="105" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">sonraki sürüm ad_soyad okur</text>
  <text x="330" y="121" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">ama ikisine de yazmayı sürdürür</text>
  <rect x="448" y="36" width="200" height="112" rx="9" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
  <text x="548" y="55" text-anchor="middle" font-size="11.5" font-weight="700" fill="#25804C" font-family="system-ui">3. DARALT</text>
  <text x="548" y="73" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">eski sütuna yazan kod kalmadı</text>
  <text x="548" y="89" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">geri dönüş süresi de doldu</text>
  <text x="548" y="105" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">ancak şimdi musteri_adi silinir</text>
  <text x="548" y="121" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">ayrı bir sürümde</text>
  <path d="M212 92 L228 92" stroke="#5D7789" stroke-width="1.6" fill="none" marker-end="url(#gocesne-ok)"/>
  <path d="M430 92 L446 92" stroke="#5D7789" stroke-width="1.6" fill="none" marker-end="url(#gocesne-ok)"/>
  <rect x="12" y="166" width="636" height="80" rx="9" fill="#FBE9E9" stroke="#B23B3B" stroke-width="1.5"/>
  <text x="330" y="185" text-anchor="middle" font-size="11.5" font-weight="700" fill="#B23B3B" font-family="system-ui">Tek adımda RENAME yapılırsa</text>
  <text x="330" y="203" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">Kademeli güncellemede eski ve yeni sürüm bir süre birlikte çalışır.</text>
  <text x="330" y="219" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">Eski sürüm hâlâ musteri_adi sütununa yazar ve her yazma hata alır.</text>
</svg>
```

Eski satırları doldurmaya, yalnız `musteri_adi` yazan kopyaların tamamı kapandıktan sonra başla. Yoksa o kopyaların sonradan yazdığı satırlarda `ad_soyad` boş ya da eski kalır.

Bu yöntem daha çok sürüm ister ama karşılığında daralt aşamasına kadar her adımda eski sürüme dönebilirsin. Yeni sürüm sorunlu çıkarsa eski sürümü geri yüklersin; ihtiyaç duyduğu sütun hâlâ yerindedir ve günceldir.

**Dolu tabloya zorunlu sütun eklemek.** Doğrudan `ADD COLUMN kanal text NOT NULL` yazarsan PostgreSQL reddeder: `column "kanal" of relation "kredi" contains null values`. Güvenli sıra şöyledir:

1. Sütunu boş olabilir biçimde ekle.
2. Bu sütunu dolduran kodu yayınla ve eski kopyaların tamamının kapandığından emin ol.
3. Eski satırları **küçük parçalar hâlinde** doldur (backfill). Tek bir dev `UPDATE`, dokunduğu bütün satırları işlem bitene kadar kilitli tutar.
4. Kuralı önce yalnız yeni yazmalar için koy, sonra eski satırları doğrulat, en son `NOT NULL` yap.

```sql
ALTER TABLE kredi ADD CONSTRAINT kredi_kanal_dolu CHECK (kanal IS NOT NULL) NOT VALID;
-- ayrı bir migration'da:
ALTER TABLE kredi VALIDATE CONSTRAINT kredi_kanal_dolu;
ALTER TABLE kredi ALTER COLUMN kanal SET NOT NULL;
ALTER TABLE kredi DROP CONSTRAINT kredi_kanal_dolu;
```

`NOT VALID` "bu kural geçersiz" demek değildir; "eski satırları şimdi tarama" demektir. Yeni yazmalara kural **hemen** uygulanır. 2. adımı atlarsan eski kodun yazmaları bu anda hata almaya başlar. `VALIDATE` tabloyu tarar ama okuma ve yazmayı durdurmayan daha hafif bir kilitle yapar. Geçerli kural hazır olduğu için `SET NOT NULL` tabloyu yeniden taramaz (PostgreSQL 12 ve sonrası).

**Hangi değişiklik pahalı?** 2 milyon satırlık bir tabloda, bir dizüstü bilgisayarda PostgreSQL 14 ile ölçtük. Tek ölçümdür; sayılara değil aralarındaki farka bak:

| İşlem | Süre |
|---|---|
| Boş olabilir sütun eklemek | 0,5 ms |
| `NOT NULL DEFAULT 'SUBE'` ile sütun eklemek (sabit değer) | 0,5 ms |
| `DEFAULT clock_timestamp()` ile sütun eklemek | 2.451 ms |
| Sıradan `CREATE INDEX` | 3.573 ms |
| Bütün satırları tek `UPDATE` ile doldurmak | 24.822 ms |

Sabit varsayılan değer yalnız tablonun tanımına yazılır, bu yüzden hızlıdır. Her satır için yeniden hesaplanan bir değer ise tabloyu baştan yazdırır ve bu süre boyunca tablo kapalı kalır.

**Hızlı komut da siteyi durdurabilir.** `ALTER TABLE` çoğu biçiminde tablonun en katı kilidini ister. Tabloda uzun süren bir sorgu varsa `ALTER` onu bekler. Asıl sorun bundan sonra başlar: `ALTER`'dan sonra gelen sıradan `SELECT`'ler de onun arkasında kuyruğa girer.

```svg
<svg viewBox="0 0 660 236" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Bekleyen ALTER TABLE arkasındaki sorguları da bekletir">
  <defs>
    <marker id="gockuyruk-ok" markerWidth="8" markerHeight="8" refX="6" refY="3" orient="auto">
      <path d="M0 0 L6 3 L0 6 Z" fill="#5D7789"/>
    </marker>
  </defs>
  <text x="330" y="20" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">Hızlı bir ALTER TABLE siteyi nasıl durdurur?</text>
  <rect x="12" y="40" width="196" height="84" rx="9" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
  <text x="110" y="59" text-anchor="middle" font-size="11.5" font-weight="700" fill="#186399" font-family="system-ui">1. Uzun rapor sorgusu</text>
  <text x="110" y="77" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">SELECT ... (dakikalarca)</text>
  <text x="110" y="93" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">tabloda okuma kilidi tutar</text>
  <text x="110" y="109" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">kendi başına zararsız</text>
  <rect x="232" y="40" width="196" height="84" rx="9" fill="#FDF3E0" stroke="#B07D20" stroke-width="1.5"/>
  <text x="330" y="59" text-anchor="middle" font-size="11.5" font-weight="700" fill="#B07D20" font-family="system-ui">2. ALTER TABLE</text>
  <text x="330" y="77" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">en katı kilidi ister</text>
  <text x="330" y="93" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">raporun bitmesini bekler</text>
  <text x="330" y="109" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">kilit kuyruğuna girer</text>
  <rect x="452" y="40" width="196" height="84" rx="9" fill="#FBE9E9" stroke="#B23B3B" stroke-width="1.5"/>
  <text x="550" y="59" text-anchor="middle" font-size="11.5" font-weight="700" fill="#B23B3B" font-family="system-ui">3. Sıradan SELECT’ler</text>
  <text x="550" y="77" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">ALTER’ın arkasında kuyrukta</text>
  <text x="550" y="93" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">hepsi bekler</text>
  <text x="550" y="109" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">havuz tükenir, site durur</text>
  <path d="M232 82 L210 82" stroke="#5D7789" stroke-width="1.6" fill="none" marker-end="url(#gockuyruk-ok)"/>
  <path d="M452 82 L430 82" stroke="#5D7789" stroke-width="1.6" fill="none" marker-end="url(#gockuyruk-ok)"/>
  <text x="330" y="142" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">oklar "kimi bekliyor" sorusunun cevabını gösterir</text>
  <rect x="12" y="156" width="636" height="64" rx="9" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
  <text x="330" y="175" text-anchor="middle" font-size="11.5" font-weight="700" fill="#25804C" font-family="system-ui">Çözüm: SET LOCAL lock_timeout = '1s'</text>
  <text x="330" y="193" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">ALTER kilidi bir saniyede alamazsa vazgeçer, kuyruk dağılır, sorgular devam eder.</text>
  <text x="330" y="209" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">Migration başarısız olur; sakin bir anda yeniden denersin.</text>
</svg>
```

Bunu da denedik. Uzun bir sorgu açıkken gelen `ALTER TABLE`, normalde anında dönen bir `SELECT`'i iki saniyelik zaman aşımına düşürdü. Aynı denemeyi `SET lock_timeout = '1s'` ile yapınca `ALTER` bir saniye sonra vazgeçti; uzun sorgu hâlâ sürerken ardından gelen `SELECT` hemen cevap aldı. O bir saniye içinde gelen okumalar yine bekler.

Migration dosyasında `SET LOCAL` yaz. `LOCAL`, ayarı yalnız o transaction'da geçerli kılar. Yazmazsan ayar havuza dönen bağlantıda kalır ve uygulamanın sıradan sorguları da bir saniyelik sınıra takılabilir.

**Büyük tabloya indeks.** PostgreSQL'de sıradan `CREATE INDEX` bitene kadar tabloya yazmayı engeller. `CREATE INDEX CONCURRENTLY` yazmaya izin verir, ama daha uzun sürer ve **bir transaction (işlem) içinde çalışmaz**. Bu yüzden kendi dosyasında, transaction dışında çalıştırılır. Flyway'de bir ayar daha gerekir: `spring.flyway.postgresql.transactional-lock=false`. Varsayılan ayarda Flyway kendi kilidini açık bir transaction'da tutar. İndeks komutu onun bitmesini, Flyway da indeksin bitmesini bekler ve açılış takılır. İndeks kurulumu yarıda kalırsa geride "invalid" işaretli bir indeks bırakır; onu silip yeniden kurmak gerekir.

**Geri alma.** Sütun silen bir migration'ı geri almak sütunu geri getirir, **içindeki veriyi getirmez**. Flyway'de `undo` komutu ücretli sürümdedir. Liquibase'de her değişikliğe bir `rollback` bloğu yazılabilir. Hangi aracı kullanırsan kullan, asıl güvence geri alma betiği değil, eski kodun yeni şemayla çalışabilmesidir. Böylece yalnız uygulamayı geri alırsın, şemaya dokunmazsın.

**Yarıda kalan migration.** PostgreSQL'de şema komutlarının çoğu transaction içinde çalışır, hata olursa dosyanın tamamı geri alınır. MySQL'de her şema komutu kendi başına kalıcı olur. Dosyada üç komut varsa ve ikincisi hata verirse birincisi yerinde kalır. Bu yüzden bir dosyaya tek değişiklik koymak iyi bir alışkanlıktır.

### Sık karıştırılanlar ve tuzaklar

- **"`V3` dosyasında yazım hatası var, düzeltip gönderdim."** → Dosyayı uygulamış ortamlarda açılış checksum hatasıyla durur. Düzeltme yeni dosyaya yazılır.
- **"Yerelde 5 ms sürdü, canlıda da hızlıdır."** → Yerelde tablo boş, canlıda milyonlarca satır ve açık sorgular var. Süreyi satır sayısı ve kilit bekleme belirler.
- **"Migration'ı ve ona ihtiyaç duyan kodu aynı anda yayınlarım, sorun olmaz."** → Eski kopyalar kapanana kadar yeni şemayı eski kod da kullanır. Sormak gereken soru: "Eski kod bu şemayla çalışır mı?"
- **"`NOT VALID` koydum, kural henüz işlemiyor."** → Yeni yazmalar için hemen işler. Yalnız eski satırların denetimi ertelenir.
- **"Birden çok kopya aynı anda açılırsa migration iki kez mi çalışır?"** → Hayır. Flyway ve Liquibase kilit alır; biri uygular, diğerleri bekler. Ama uzun süren bir migration bütün kopyaların açılışını geciktirir. Uzun işleri (backfill gibi) uygulamanın açılışından ayrı yürütmek bu yüzden daha güvenlidir.
- **"Flyway mi, Liquibase mi?"** → Flyway düz SQL ve sıra numarasıyla çalışır, öğrenmesi kolaydır. Liquibase değişikliği XML, YAML ya da SQL ile tanımlar; geri alma bloğu ve birden çok veritabanı türü için desteği daha geniştir. İkisi de işi görür. Projede hangisi varsa onunla devam et.

### Tek cümlede

Şema değişikliğini numaralı ve bir daha değişmeyen dosyalarla yönet; her dosyayı o an canlıda çalışan kodla uyumlu yaz, kırıcı değişikliği "genişlet, geçir, daralt" diye böl ve `ALTER TABLE`'ı kısa bir kilit zaman aşımıyla çalıştır.

# semagoc-1 | Orta
## Soru
Canlıya çıkmış `V7__musteri_tablosu.sql` dosyasında bir sütunun tipi yanlış yazılmış. Bir geliştirici dosyayı düzeltip aynı adla gönderiyor. Canlıda ne olur?
## A
Flyway farkı görür, tabloyu yeni tanıma göre kendisi dönüştürür ve uygulama açılır.
🤖 Flyway şema farkını hesaplamaz; yalnız dosyaları sırayla çalıştırır.
## B
Flyway dosyanın checksum'ının değiştiğini görür ve doğrulama hatasıyla açılışı durdurur.
🤖 Doğru: uygulanmış dosyanın özeti geçmiş tablosundakiyle uyuşmaz.
## C
Flyway dosyayı yeni sayar ve baştan çalıştırır, `CREATE TABLE` ikinci kez işlenir.
🤖 Sürüm 7 zaten uygulanmış görünür, yeniden çalıştırılmaz.
## D
Hiçbir şey olmaz; Flyway uygulanmış dosyalara bir daha bakmadığı için fark gizli kalır.
🤖 Flyway açılışta uygulanmış dosyaların checksum'ını denetler.
## Doğru
B
## Açıklama
Flyway her dosyayı uygularken checksum'ını `flyway_schema_history` tablosuna yazar ve sonraki açılışlarda karşılaştırır. Uygulanmış bir dosya değişirse doğrulama başarısız olur, uygulama açılmaz (B). Bu bilinçli bir korumadır: aynı sürüm numarası iki ortamda farklı şema anlamına gelmemelidir. Flyway tabloyu yeni tanıma göre dönüştürmez (A), dosyayı yeniden çalıştırmaz (C) ve farkı görmezden gelmez (D). Doğru yol, tipi değiştiren yeni bir `V8` dosyası yazmaktır. `repair` komutu yalnız kayıttaki checksum'ı eşitler; canlıdaki sütunun tipi yanlış kalır.

# semagoc-2 | İleri
## Soru
Uygulaman kademeli güncellemeyle (rolling update) yayınlanıyor. `musteri_adi` sütununun adını `ad_soyad` yapman gerekiyor. Hangi yol kesintisizdir?
## A
`RENAME COLUMN` migration'ını yeni kodla aynı sürüme koymak; ikisi birlikte yayınlandığı için arada uyumsuzluk oluşmaz.
🤖 Eski kopyalar kapanana kadar eski sütun adına yazmaya devam eder.
## B
Önce yeni kodu yayınlamak, bütün kopyalar yenilenince `RENAME COLUMN` çalıştırmak.
🤖 Yeni kod henüz var olmayan `ad_soyad` sütununu arar ve hata alır.
## C
`RENAME COLUMN` komutunu `lock_timeout` ile çalıştırmak; kilit kısa sürdüğü için eski kod etkilenmez.
🤖 Sorun kilidin süresi değil, eski kodun aradığı adın yok olmasıdır.
## D
Yeni sütunu eklemek, iki sütuna da yazan kodu yayınlamak, eski satırları doldurmak, okumayı taşımak, en son eskiyi silmek.
🤖 Doğru: her adım o an çalışan kodla uyumludur.
## Doğru
D
## Açıklama
Kademeli güncellemede eski ve yeni sürüm bir süre aynı veritabanını kullanır. Tek adımda ad değiştirmek mutlaka birini bozar: şema önce değişirse eski kod (A), kod önce değişirse yeni kod (B) var olmayan bir sütunu arar. `lock_timeout` kilit kuyruğunu önler ama ad uyumsuzluğunu çözmez (C). Genişlet, geçir, daralt yöntemi (D) her adımı çalışan kodla uyumlu tutar. İki sütuna yazmayı bir süre sürdürmek de önemlidir: yeni sürümden geri dönmen gerekirse eski kod güncel veriyi bulur.

# semagoc-3 | İleri
## Soru
Milyonlarca satırlık bir tabloya `ALTER TABLE ... ADD COLUMN aciklama text` çalıştırdın. Komut normalde bir milisaniye sürüyor, ama bu kez bütün site durdu. En olası neden nedir?
## A
Uzun süren bir sorgu yüzünden `ALTER` kilit bekledi, ondan sonra gelen sorgular da arkasında kuyruğa girdi.
🤖 Doğru: bekleyen katı kilit isteği, sonraki okumaları da bekletir.
## B
Boş olabilir sütun eklemek bütün satırları yeniden yazdığı için disk doldu ve sorgular yavaşladı.
🤖 Boş olabilir sütun yalnız tablo tanımını değiştirir, satırları yazmaz.
## C
Yeni sütun bütün indeksleri geçersiz kıldı, sorgular tabloyu baştan sona taramaya başladı.
🤖 Sütun eklemek var olan indeksleri geçersiz kılmaz.
## D
Hibernate yeni sütunu tanımadığı için bütün varlık sorguları hata almaya başladı.
🤖 Hibernate varlıkta tanımlı olmayan fazladan sütunu dert etmez.
## Doğru
A
## Açıklama
`ALTER TABLE` en katı tablo kilidini ister. O sırada tabloda uzun süren bir sorgu ya da açık unutulmuş bir transaction varsa `ALTER` bekler. Ondan sonra gelen sıradan `SELECT`'ler de kilit kuyruğunda `ALTER`'ın arkasında kalır (A); bağlantı havuzu hızla tükenir. Çare, migration'ın başına `SET LOCAL lock_timeout = '1s'` gibi bir sınır koymak ve kilidi alamazsa sonra yeniden denemektir. Boş olabilir sütun eklemek satırları yeniden yazmaz (B), indeksleri bozmaz (C) ve Hibernate fazladan sütunu sorun etmez (D).

# semagoc-4 | İleri
## Soru
`ALTER TABLE kredi ADD CONSTRAINT c CHECK (kanal IS NOT NULL) NOT VALID` çalıştırdın. Canlıdaki kod henüz `kanal` alanını doldurmuyor. Ne olur?
## A
Kural `VALIDATE CONSTRAINT` çalıştırılana kadar uygulanmaz; eski kod sorunsuz yazmaya devam eder.
🤖 `NOT VALID` yalnız eski satırların denetimini erteler.
## B
Komut hata verir, çünkü tabloda `kanal` değeri boş olan satırlar vardır.
🤖 `NOT VALID` tam da bu taramayı atladığı için komut başarılı olur.
## C
Komut başarılı olur, ama eski kodun yeni eklediği her satır kurala takılıp hata alır.
🤖 Doğru: kural yeni yazmalara hemen uygulanır.
## D
PostgreSQL boş değerleri kendiliğinden varsayılan değerle doldurur ve kuralı geçerli sayar.
🤖 Kural koymak veriyi doldurmaz; backfill ayrı bir iştir.
## Doğru
C
## Açıklama
`NOT VALID`, "var olan satırları şimdi tarama" demektir. Komut bu yüzden hızlıdır ve boş satırlar varken de başarılı olur (B yanlış). Ama kural eklendiği andan itibaren **yeni yazmalara uygulanır** (C). Bu nedenle sıra önemlidir: önce sütunu dolduran kod yayınlanır, eski kopyalar kapanır, sonra kural eklenir. `VALIDATE CONSTRAINT` yalnız eski satırların denetimini tamamlar (A yanlış). Veriyi doldurmak ise senin işindir (D).

# semagoc-5 | Orta
## Soru
Yoğun yazma alan büyük bir PostgreSQL tablosuna indeks ekleyeceksin. `CREATE INDEX CONCURRENTLY` için hangisi doğrudur?
## A
Sıradan `CREATE INDEX`'ten daha hızlıdır, bu yüzden her tabloda varsayılan olarak o kullanılmalıdır.
🤖 Toplamda daha uzun sürer; kazancı hız değil, yazmayı durdurmamasıdır.
## B
Yazmaları durdurmaz, ama transaction içinde çalışmaz; migration'ı transaction dışında ve ayrı bir dosyada çalıştırılmalıdır.
🤖 Doğru: kesintiyi önler, karşılığında transaction koruması yoktur.
## C
Transaction içinde çalışır; yarıda kalırsa bütün etkisi kendiliğinden geri alınır.
🤖 Transaction içinde hata verir ve yarıda kalırsa geçersiz bir indeks bırakabilir.
## D
Yalnız okumaları durdurur; indeks kurulurken yazmalar sürer, okuma sorguları bekler.
🤖 Ne okumaları ne de yazmaları durdurur.
## Doğru
B
## Açıklama
Sıradan `CREATE INDEX` bitene kadar tabloya yazmayı engeller. `CONCURRENTLY` okumaya ve yazmaya izin verir, bunun karşılığında tabloyu iki kez tarar ve daha uzun sürer (A ve D yanlış). Transaction bloğu içinde çalıştırılırsa `cannot run inside a transaction block` hatası verir (C yanlış), bu yüzden kendi dosyasında ve transaction dışında çalıştırılır (B). Yarıda kalırsa "invalid" işaretli bir indeks kalabilir; silinip yeniden kurulmalıdır.

# semagoc-6 | Uzman
## Soru
Yeni sürüm bir sütunu `DROP COLUMN` ile sildi. Yarım saat sonra sürümde ciddi bir hata bulundu ve eski sürüme dönülmek isteniyor. Bu durumu en baştan önleyecek yaklaşım hangisidir?
## A
Her migration'a bir geri alma betiği yazmak; betik sütunu geri eklediği için eski sürüm kaldığı yerden devam eder.
🤖 Betik sütunu geri getirir ama içindeki veriyi getirmez.
## B
Migration'ı uygulama açılışında değil, dağıtım hattında ayrı bir adımda çalıştırmak.
🤖 Nerede çalıştığı değişir, silinen veri yine silinmiş olur.
## C
`DROP COLUMN` komutunu transaction içinde çalıştırmak; böylece gerektiğinde geri alınabilir.
🤖 Commit edilmiş bir transaction yarım saat sonra geri alınamaz.
## D
Silmeyi, sütunu kullanan kod tamamen kalktıktan ve geri dönüş süresi dolduktan sonraki ayrı bir sürüme bırakmak.
🤖 Doğru: o güne kadar eski sürüm güvenle geri yüklenebilir.
## Doğru
D
## Açıklama
Silme, geri dönüşü en zor şema değişikliğidir. Geri alma betiği boş bir sütun ekler, veriyi geri getirmez (A). Migration'ı ayrı adımda çalıştırmak iyi bir alışkanlıktır ama bu sorunu çözmez (B). Transaction yalnız commit'e kadar geri alınabilir (C). Doğru yaklaşım, silmeyi en sona ve ayrı bir sürüme bırakmaktır (D). O zamana kadar şema eski kodla da uyumludur; sorun çıkarsa yalnız uygulamayı geri alırsın, veritabanına dokunmazsın.
