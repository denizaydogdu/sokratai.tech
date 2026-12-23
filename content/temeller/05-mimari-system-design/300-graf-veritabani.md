---
slug: graf-veritabani
baslik: "Graf Veritabanı: Neo4j, Cypher, Özyinelemeli SQL ve Ne Zaman Gerekir?"
kademe: İleri
sira: 300
etiketler: 12
---

## Konu anlatımı

### Bu ne işe yarar?

Dolandırıcılık ekibi şunu soruyor: "Hesap 1'den çıkan para, birkaç hesaptan geçip yine Hesap 1'e dönüyor mu?" Burada tek tek hesaplar değil, **aralarındaki yol** önemlidir. Kaç adım süreceği de baştan belli değildir.

İlişkisel veritabanında bir adım bir `JOIN` demektir. "Belirsiz sayıda `JOIN`" yazmak zordur. **Graf veritabanı** (graph database) bu tür sorular için tasarlanmıştır: ilişkiyi, sorgu anında hesaplanan bir eşleşme olarak değil, kaydın kendisi olarak saklar. En bilinen örneği **Neo4j**'dir.

145 numaralı konuda graf, veri modeli ailelerinden biri olarak geçiyordu. Burada iki sorunun cevabı var: graf sorgusu nasıl yazılır ve ne zaman gerçekten gerekir?

### Temel kavramlar

- **Düğüm (node)**: Bir varlık. Hesap, kişi, telefon, cihaz.
- **İlişki (relationship)**: İki düğümü bağlayan, yönü ve türü olan kayıt. `GONDERDI`, `KULLANIYOR`.
- **Etiket (label)**: Düğümün türü. `:Hesap`.
- **Özellik (property)**: Düğümün ya da ilişkinin taşıdığı değer. `tutar`, `tarih`.
- **Adım (hop)**: Bir ilişkiden geçip komşu düğüme varmak.
- **Cypher**: Neo4j'nin sorgu dili. Deseni çizer gibi yazarsın: `(a)-[:GONDERDI]->(b)`.
- **Süper düğüm (supernode)**: Milyonlarca ilişkisi olan düğüm. Herkesin para yatırdığı fatura kurumu gibi.

```svg
<svg viewBox="0 0 660 250" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Aynı veri tabloda ve grafta">
  <defs>
    <marker id="grafmodel-ok" markerWidth="8" markerHeight="8" refX="6" refY="3" orient="auto">
      <path d="M0 0 L6 3 L0 6 Z" fill="#5D7789"/>
    </marker>
  </defs>
  <text x="330" y="20" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">Aynı bilgi: tabloda ve grafta</text>
  <rect x="12" y="38" width="300" height="150" rx="9" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
  <text x="162" y="57" text-anchor="middle" font-size="11.5" font-weight="700" fill="#186399" font-family="system-ui">İlişkisel tablo: transfer</text>
  <text x="162" y="75" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">kaynak | hedef | tutar</text>
  <text x="162" y="91" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">1 | 2 | 500</text>
  <text x="162" y="107" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">2 | 3 | 480</text>
  <text x="162" y="123" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">3 | 1 | 460</text>
  <text x="162" y="139" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">İlişki, sorgu anında</text>
  <text x="162" y="155" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">satırlar eşleştirilerek bulunur</text>
  <rect x="336" y="38" width="312" height="150" rx="9" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
  <text x="492" y="57" text-anchor="middle" font-size="11.5" font-weight="700" fill="#25804C" font-family="system-ui">Graf: düğüm ve ilişki</text>
  <rect x="362" y="85" width="76" height="30" rx="15" fill="#FFFFFF" stroke="#25804C" stroke-width="1.4"/>
  <text x="400" y="104" text-anchor="middle" font-size="10.5" font-weight="700" fill="#1C3247" font-family="system-ui">Hesap 1</text>
  <rect x="546" y="85" width="76" height="30" rx="15" fill="#FFFFFF" stroke="#25804C" stroke-width="1.4"/>
  <text x="584" y="104" text-anchor="middle" font-size="10.5" font-weight="700" fill="#1C3247" font-family="system-ui">Hesap 2</text>
  <rect x="454" y="147" width="76" height="30" rx="15" fill="#FFFFFF" stroke="#25804C" stroke-width="1.4"/>
  <text x="492" y="166" text-anchor="middle" font-size="10.5" font-weight="700" fill="#1C3247" font-family="system-ui">Hesap 3</text>
  <path d="M438 100 L544 100" stroke="#5D7789" stroke-width="1.6" fill="none" marker-end="url(#grafmodel-ok)"/>
  <path d="M570 116 L526 146" stroke="#5D7789" stroke-width="1.6" fill="none" marker-end="url(#grafmodel-ok)"/>
  <path d="M458 146 L414 117" stroke="#5D7789" stroke-width="1.6" fill="none" marker-end="url(#grafmodel-ok)"/>
  <text x="491" y="92" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">GONDERDI</text>
  <rect x="12" y="200" width="636" height="40" rx="9" fill="#FFFFFF" stroke="#5D7789" stroke-width="1.5"/>
  <text x="330" y="219" text-anchor="middle" font-size="11.5" font-weight="700" fill="#5D7789" font-family="system-ui">Grafta ilişki, kendi türü ve özellikleri olan kayıtlı bir veridir.</text>
</svg>
```

### Nasıl çalışır?

**Aynı soru iki dilde.** "Hesap 1'den en fazla 4 adımda kaç farklı hesaba ulaşılır?"

```text
MATCH (:Hesap {id: 1})-[:GONDERDI*1..4]->(b)
RETURN count(DISTINCT b)
```

SQL'de bunun karşılığı özyinelemeli sorgudur (recursive query): kendi sonucunu girdi olarak yeniden kullanan sorgu.

```sql
WITH RECURSIVE ulasilan(hesap, adim) AS (
    SELECT 1, 0
    UNION
    SELECT t.hedef, u.adim + 1
    FROM ulasilan u JOIN transfer t ON t.kaynak = u.hesap
    WHERE u.adim < 4
)
SELECT count(DISTINCT hesap) FROM ulasilan WHERE adim > 0;
```

Demek ki PostgreSQL de bu soruyu cevaplayabilir. Fark önce **okunabilirliktedir**: soru büyüdükçe SQL uzar, Cypher ise deseni göstermeyi sürdürür. Örneğin para halkası sorusu:

```text
MATCH yol = (a:Hesap {id: 900001})-[:GONDERDI*2..6]->(a)
RETURN [h IN nodes(yol) | h.id]
```

Üç hesaplık küçük bir halkada çalıştırdık, cevap `[900001, 900002, 900003, 900001]` oldu.

**Hız farkı gerçekten ne kadar?** "İlişkisel veritabanı üç adımdan sonra çöker" sözünü sık duyarsın. Ölçtük: 100.000 hesap, 1 milyon rastgele transfer, PostgreSQL 16 (`(kaynak, hedef)` indeksiyle) ve Neo4j 5.26. Süreler, veri belleğe alındıktan sonraki tekrarlardan.

| Soru | Ulaşılan hesap | PostgreSQL | Neo4j |
|---|---|---|---|
| 1-3 adım | 10 / 110 / 1.105 | 2 ms'nin altında | yaklaşık 2 ms |
| 4 adım | 10.442 | 6-8 ms | 5-6 ms |
| 5 adım | 64.809 | 63-123 ms | 30-41 ms |
| Kaç transfer var, kaç farklı hesap göndermiş? | (1 milyon kayıt) | 57-69 ms | yaklaşık 240 ms |

Son satırın sorguları şunlardı: SQL'de `SELECT count(*), count(DISTINCT kaynak) FROM transfer`, Cypher'da `MATCH (a:Hesap)-[:GONDERDI]->() RETURN count(*), count(DISTINCT a)`.

Tabloyu dikkatle oku. Bu kesin bir yarışma değil: tek makine, küçük ve düzgün dağılmış veri. PostgreSQL konteynerde, Neo4j doğrudan bilgisayarda çalıştı, yani koşullar eşit değildi. Yine de üç şey görünüyor:

1. Doğru indeks varken az adımlı sorularda PostgreSQL gayet hızlıdır.
2. Bu denemede 4 adımda süreler yakındı, 5 adımda Neo4j daha kısa sürdü. Koşullar eşit olmadığı için farkın ne kadarının graf modelinden geldiğini bu ölçüm söylemez.
3. Bütün transferleri dolaşan sayım PostgreSQL'de daha kısa sürdü. Graf veritabanı rapor sorguları için tasarlanmamıştır.

```svg
<svg viewBox="0 0 660 226" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Her adımda ulaşılan hesap sayısı hızla büyür">
  <defs>
    <marker id="grafadim-ok" markerWidth="8" markerHeight="8" refX="6" refY="3" orient="auto">
      <path d="M0 0 L6 3 L0 6 Z" fill="#5D7789"/>
    </marker>
  </defs>
  <text x="330" y="20" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">Adım arttıkça iş neden büyür?</text>
  <rect x="12" y="44" width="112" height="64" rx="9" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
  <text x="68" y="63" text-anchor="middle" font-size="11.5" font-weight="700" fill="#25804C" font-family="system-ui">1 adım</text>
  <text x="68" y="81" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">10 hesap</text>
  <path d="M124 76 L140 76" stroke="#5D7789" stroke-width="1.6" fill="none" marker-end="url(#grafadim-ok)"/>
  <rect x="142" y="44" width="112" height="64" rx="9" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
  <text x="198" y="63" text-anchor="middle" font-size="11.5" font-weight="700" fill="#25804C" font-family="system-ui">2 adım</text>
  <text x="198" y="81" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">110 hesap</text>
  <path d="M254 76 L270 76" stroke="#5D7789" stroke-width="1.6" fill="none" marker-end="url(#grafadim-ok)"/>
  <rect x="272" y="44" width="112" height="64" rx="9" fill="#FDF3E0" stroke="#B07D20" stroke-width="1.5"/>
  <text x="328" y="63" text-anchor="middle" font-size="11.5" font-weight="700" fill="#B07D20" font-family="system-ui">3 adım</text>
  <text x="328" y="81" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">1.105 hesap</text>
  <path d="M384 76 L400 76" stroke="#5D7789" stroke-width="1.6" fill="none" marker-end="url(#grafadim-ok)"/>
  <rect x="402" y="44" width="112" height="64" rx="9" fill="#FDF3E0" stroke="#B07D20" stroke-width="1.5"/>
  <text x="458" y="63" text-anchor="middle" font-size="11.5" font-weight="700" fill="#B07D20" font-family="system-ui">4 adım</text>
  <text x="458" y="81" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">10.442 hesap</text>
  <path d="M514 76 L530 76" stroke="#5D7789" stroke-width="1.6" fill="none" marker-end="url(#grafadim-ok)"/>
  <rect x="532" y="44" width="112" height="64" rx="9" fill="#FBE9E9" stroke="#B23B3B" stroke-width="1.5"/>
  <text x="588" y="63" text-anchor="middle" font-size="11.5" font-weight="700" fill="#B23B3B" font-family="system-ui">5 adım</text>
  <text x="588" y="81" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">64.809 hesap</text>
  <text x="330" y="130" text-anchor="middle" font-size="10.5" fill="#5D7789" font-family="system-ui">Her hesabın 10 transfer yaptığı 100.000 hesaplık deneme verisi</text>
  <rect x="12" y="144" width="636" height="66" rx="9" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
  <text x="330" y="163" text-anchor="middle" font-size="11.5" font-weight="700" fill="#186399" font-family="system-ui">Asıl maliyet dolaşılan kayıt sayısıdır</text>
  <text x="330" y="181" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">Graf veritabanı bir adımı ucuzlatır, ama gezilecek kayıt sayısını azaltmaz.</text>
  <text x="330" y="197" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">Bu yüzden her graf sorgusuna bir adım sınırı konur.</text>
</svg>
```

**Neden adım ucuz?** Neo4j her düğümün ilişkilerine doğrudan işaret eden adresler saklar. Komşuya geçmek için bütün tablonun indeksine bakmaz. Buna **indekssiz komşuluk** (index-free adjacency) denir. Başlangıç düğümünü bulmak için ise yine indeks gerekir; `Hesap.id` üzerinde benzersizlik kuralı bu işi görür.

**Döngü tuzağı.** Para halkasında 1 → 2 → 3 → 1 diye sonsuza kadar dönebilirsin. Üç satırlık böyle bir tabloda denedik: `UNION ALL` ile yazılmış özyinelemeli sorgu bitmedi, zaman aşımına düştü. Üç çare vardır:

- Adım sınırı koymak: `WHERE adim < 4`.
- Yalnız hesap numarasını tutup `UNION` kullanmak. Tekrar eden satır atılır, sorgu biter. Satırda adım sayısı da varsa bu tek başına yetmez, çünkü her turda sayı değişir ve satır yeni görünür.
- PostgreSQL 14 ve sonrasında `CYCLE` yan tümcesi. Döngüyü işaretler ve o yolda durur.

Cypher aynı yolda bir ilişkiden iki kez geçmez, bu yüzden sorgu sonsuza gitmez. Ama `*` işaretini sınırsız bırakırsan olası yol sayısı patlar ve sorgu pratikte bitmeyebilir. Üst sınırı (`*1..4`) her zaman yaz.

**Süper düğüm.** Deneme verimizde her hesabın 10 transferi vardı. Gerçek hayatta bir elektrik şirketinin hesabına milyonlarca kişi para yatırır. "Bu iki kişi bağlı mı?" sorusunu yön belirtmeden sorarsan (`-[:GONDERDI]-`, ok işareti yok) o düğümden geçen her yol milyonlarca komşuya açılır. Aynı kuruma ödeme yapan herkes de birbirine "iki adım uzakta" görünür. Çözüm, böyle düğümleri sorgudan çıkarmak ya da ilişkiyi tarih ve türle daraltmaktır.

**Modelleme.** Tabloyu olduğu gibi grafa taşımak yetmez. Şu soruya bak: "Hangi değeri paylaşanları bulmak istiyorum?" Dolandırıcılıkta aynı telefonu ya da cihazı kullanan hesaplar önemlidir. Telefonu özellik olarak yazarsan hesaplar arasında bağ oluşmaz. Ayrı düğüm yaparsan bağ kendiliğinden görünür: `(Hesap)-[:KULLANIYOR]->(Telefon)<-[:KULLANIYOR]-(Hesap)`.

**Sisteme nasıl eklenir?** Hesap ve transfer kayıtları çoğu projede ilişkisel veritabanında kalır. İlişkiler oradan grafa **kopyalanır**: olay akışıyla ya da belirli aralıklarla. Bunun bedeli açıktır: iki depo vardır, graf biraz geriden gelir ve işletilecek bir sistem daha eklenir. Bu yüzden "bu hesaba para gönderilebilir mi?" kararı graftaki kopyaya değil, asıl kayda sorulur.

```svg
<svg viewBox="0 0 660 222" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Graf veritabanı ne zaman gerekir">
  <defs>
    <marker id="grafsecim-ok" markerWidth="8" markerHeight="8" refX="6" refY="3" orient="auto">
      <path d="M0 0 L6 3 L0 6 Z" fill="#5D7789"/>
    </marker>
  </defs>
  <text x="330" y="20" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">Hangi soruyu soruyorsun?</text>
  <rect x="12" y="38" width="204" height="108" rx="9" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
  <text x="114" y="57" text-anchor="middle" font-size="11.5" font-weight="700" fill="#186399" font-family="system-ui">İlişkisel yeter</text>
  <text x="114" y="75" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">"Bu ayın toplamı kaç?"</text>
  <text x="114" y="91" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">"Müşterinin hesapları?"</text>
  <text x="114" y="107" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">adım sayısı az ve belli</text>
  <text x="114" y="123" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">toplam, liste, rapor</text>
  <rect x="228" y="38" width="204" height="108" rx="9" fill="#FDF3E0" stroke="#B07D20" stroke-width="1.5"/>
  <text x="330" y="57" text-anchor="middle" font-size="11.5" font-weight="700" fill="#B07D20" font-family="system-ui">Önce SQL ile dene</text>
  <text x="330" y="75" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">"Yöneticinin yöneticisi?"</text>
  <text x="330" y="91" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">"Kategori ağacı?"</text>
  <text x="330" y="107" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">ağaç, az adım</text>
  <text x="330" y="123" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">WITH RECURSIVE</text>
  <rect x="444" y="38" width="204" height="108" rx="9" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
  <text x="546" y="57" text-anchor="middle" font-size="11.5" font-weight="700" fill="#25804C" font-family="system-ui">Graf düşün</text>
  <text x="546" y="75" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">"Bu iki hesap nasıl bağlı?"</text>
  <text x="546" y="91" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">"Para halkası var mı?"</text>
  <text x="546" y="107" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">adım sayısı belirsiz</text>
  <text x="546" y="123" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">sorunun kendisi yoldur</text>
  <rect x="12" y="160" width="636" height="48" rx="9" fill="#FFFFFF" stroke="#5D7789" stroke-width="1.5"/>
  <text x="330" y="179" text-anchor="middle" font-size="11.5" font-weight="700" fill="#5D7789" font-family="system-ui">Graf çoğu zaman ikinci depodur</text>
  <text x="330" y="197" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">Asıl kayıt ilişkisel veritabanında durur, ilişkiler grafa kopyalanır.</text>
</svg>
```

### Sık karıştırılanlar ve tuzaklar

- **"Verimizde ilişki var, graf veritabanı lazım."** → Her veride ilişki vardır. Ölçüt ilişkinin varlığı değil, sorunun belirsiz sayıda adım istemesidir.
- **"Organizasyon şeması graftır, Neo4j kuralım."** → Birkaç bin kişilik bir ağaç için `WITH RECURSIVE` yeterlidir.
- **"Graf veritabanı her sorguda daha hızlıdır."** → Bütün transferleri dolaşan sayımda, denememizde yavaş kaldı.
- **"Vektör veritabanıyla aynı şey."** → Vektör veritabanı anlamca **benzer** olanı bulur (179 numaralı konu). Graf, açıkça kayıtlı **bağı** izler.
- **"Cypher her yerde geçer."** → Hayır. 2024'te GQL adıyla ISO standardı çıktı, SQL:2023'e de graf desenleri eklendi. Desteği üründen ürüne değişir; seçtiğin sürümün belgesine bak.

### Tek cümlede

Graf veritabanı "kim kime, hangi yoldan bağlı?" sorusu içindir; adım sayısı az ve belliyse indeksli SQL yeter, belirsizse graf sorgusu daha okunur olur, derin sorgularda daha hızlı da olabilir (kendi verinle ölç). Adım sayısı değişken olan her sorguya üst sınır koyarsın.

# grafvt-1 | Temel
## Soru
Aşağıdaki sorulardan hangisi graf veritabanını düşünmek için en güçlü gerekçedir?
## A
Her şubenin bu ayki toplam işlem tutarı nedir?
🤖 Bu bir toplam sorusudur, ilişkisel veritabanı için biçilmiş kaftandır.
## B
Bir müşterinin bütün hesapları hangileridir?
🤖 Tek adımlık bir ilişki, indeksli bir JOIN yeterlidir.
## C
Bu iki hesap, kaç adım süreceği bilinmeyen bir transfer zinciriyle bağlı mı?
🤖 Doğru: adım sayısı belirsiz ve cevabın kendisi bir yoldur.
## D
Son 100 işlem tarih sırasına göre nedir?
🤖 Sıralı liste, tarih indeksiyle kolayca çözülür.
## Doğru
C
## Açıklama
Grafı öne çıkaran şey verinin ilişkili olması değil, **sorunun yol istemesidir** (C). Kaç adım süreceği bilinmiyorsa SQL'de özyinelemeli sorgu gerekir ve soru karmaşıklaştıkça okunması zorlaşır. Toplam (A), tek adımlık ilişki (B) ve sıralı liste (D) ilişkisel veritabanının güçlü olduğu alanlardır.

# grafvt-2 | Orta
## Soru
`UNION ALL` ile yazdığın özyinelemeli SQL sorgusu test verisinde çalıştı, canlıda hiç bitmiyor. En olası neden nedir?
## A
Canlı veride bir döngü var; sorgu aynı hesaplara tekrar tekrar uğruyor ve durma koşulu yok.
🤖 Doğru: döngüde her tur yeni satır üretir, sorgu bitmez.
## B
PostgreSQL özyinelemeli sorguları büyük tablolarda desteklemez ve sessizce bekletir.
🤖 Tablo büyüklüğüne bağlı böyle bir yasak yoktur.
## C
`UNION ALL` satırları sıraladığı için büyük veride sıralama belleği dolar.
🤖 `UNION ALL` sıralama ya da tekilleştirme yapmaz.
## D
Özyinelemeli sorgular indeks kullanamaz, bu yüzden her adımda bütün tablo taranır.
🤖 Her adımdaki JOIN uygun indeksi kullanabilir.
## Doğru
A
## Açıklama
Verinin içinde 1 → 2 → 3 → 1 gibi bir halka varsa `UNION ALL` her turda aynı hesapları yeniden ekler ve sorgu hiç bitmez (A). Çareler: adım sınırı, yalnız hesap numarasını tutan `UNION` ya da PostgreSQL 14 ve sonrasındaki `CYCLE` yan tümcesi. Özyinelemeli sorgular büyük tabloda da çalışır (B) ve indeks kullanabilir (D); `UNION ALL` sıralama yapmaz (C).

# grafvt-3 | İleri
## Soru
Ekip, 3.000 kişilik şirketin yönetici ağacını göstermek için Neo4j kurmayı öneriyor. Veri şu an PostgreSQL'de. En iyi değerlendirme hangisidir?
## A
Doğru karar; hiyerarşik veri ilişkisel veritabanında tutulamaz.
🤖 Kendi tablosuna işaret eden `yonetici_id` sütunu bunu rahatça tutar.
## B
Doğru karar; özyinelemeli sorgular üç seviyeden sonra kullanılamaz hâle gelir.
🤖 Uygun indeksle birkaç bin satırlık ağaçta sorun çıkmaz.
## C
Yanlış karar; Neo4j ağaç yapılarını desteklemez, yalnız döngülü grafları tutar.
🤖 Ağaç da bir graftır, Neo4j onu tutabilir.
## D
Büyük olasılıkla gereksiz; `WITH RECURSIVE` bu boyutta yeter, ikinci bir depo ise eşitleme ve işletme yükü getirir.
🤖 Doğru: kazanç küçük, kalıcı yük büyüktür.
## Doğru
D
## Açıklama
Birkaç bin satırlık bir ağaç, `yonetici_id` sütunu ve `WITH RECURSIVE` ile rahatça sorgulanır (D). Neo4j bunu da yapabilir (C yanlış), ama karşılığında ikinci bir depo, veri eşitleme ve işletme yükü gelir. Hiyerarşi ilişkisel veritabanında tutulabilir (A) ve "üç seviyeden sonra çöker" sözü genel bir kural değildir (B): 100.000 hesaplık denememizde indeksli PostgreSQL dört adımı 10 ms'nin altında cevapladı.

# grafvt-4 | İleri
## Soru
Dolandırıcılık analizi için hesapları grafa taşıdın. Amaç, aynı telefonu kullanan hesapları bulmak. Telefon numarasını nasıl modellersin?
## A
Hesap düğümünde `telefon` özelliği olarak; düğüm sayısı artmadığı için sorgu her zaman daha hızlı olur.
🤖 Özellik olarak kalırsa hesaplar arasında izlenecek bir bağ oluşmaz.
## B
Ayrı bir `Telefon` düğümü olarak; onu kullanan hesaplar aynı düğüme bağlanır ve ortaklık yol olarak görünür.
🤖 Doğru: paylaşılan değer düğüm olunca bağ izlenebilir hâle gelir.
## C
İlişkinin türü olarak; her telefon numarası için ayrı bir ilişki türü tanımlanır.
🤖 Milyonlarca ilişki türü oluşur, model yönetilemez.
## D
Hesap düğümünün etiketi olarak; aynı etiketi taşıyan hesaplar kendiliğinden bağlanır.
🤖 Etiket düğümün türünü anlatır, düğümler arasında bağ kurmaz.
## Doğru
B
## Açıklama
Ölçüt şudur: hangi değeri **paylaşanları** arıyorsan o değer düğüm olur. Telefon ayrı düğümken `(Hesap)-[:KULLANIYOR]->(Telefon)<-[:KULLANIYOR]-(Hesap)` deseni ortaklığı doğrudan gösterir (B). Özellik olarak yazılırsa (A) iki hesabı eşleştirmek yine değer karşılaştırmasına döner. Her numara için ilişki türü (C) ya da etiket (D) tanımlamak ise bu kavramların amacına aykırıdır. Dikkat: çağrı merkezi numarası gibi herkesin kullandığı bir değer süper düğüm olur ve ayrıca ele alınmalıdır.

# grafvt-5 | İleri
## Soru
İki hesap arasındaki bağı **yön belirtmeden** (`-[:GONDERDI]-`) arayan graf sorgun test verisinde hızlı. Canlıda ise neredeyse bütün hesaplar birbirine "iki adım uzakta" çıkıyor ve sorgu çok yavaş. En olası neden nedir?
## A
Başlangıç düğümünde indeks yok; indeks eklenirse sonuçlar da doğrulanır.
🤖 İndeks başlangıcı hızlandırır, yanlış görünen yakınlığı değiştirmez.
## B
Neo4j canlıda ilişkilerin yönünü yok sayar, bu yüzden herkes bağlı görünür.
🤖 Yön sorguda nasıl yazıldıysa öyle uygulanır.
## C
Herkesin para yatırdığı bir kurum süper düğüm olmuş; yolların çoğu onun üzerinden geçiyor.
🤖 Doğru: ortak düğüm herkesi yakın gösterir ve yol sayısını patlatır.
## D
Adım sınırı fazla küçük; sınır artırılırsa gereksiz bağlar kendiliğinden elenir.
🤖 Sınırı artırmak daha çok yol üretir, sorunu büyütür.
## Doğru
C
## Açıklama
Fatura kurumu gibi bir hesaba milyonlarca kişi para gönderir. Bu **süper düğüm** üzerinden iki alakasız kişi iki adımda bağlanır; hem sonuç anlamsızlaşır hem gezilecek komşu sayısı patlar (C). Çare, böyle düğümleri dışarıda bırakmak ya da ilişkiyi tarih, tutar ve türle daraltmaktır. İndeks yalnız başlangıç düğümünü bulmayı hızlandırır (A). Yön kuralı ortama göre değişmez (B), adım sınırını artırmak durumu kötüleştirir (D).

# grafvt-6 | Uzman
## Soru
Hesaplar PostgreSQL'de, transfer ilişkileri birkaç saniye gecikmeyle Neo4j'ye kopyalanıyor. "Bu hesap bloke mi?" kontrolünün de Neo4j'den yapılması öneriliyor. Neden risklidir?
## A
Neo4j tek düğüm okumada PostgreSQL'den her zaman yavaştır, ödeme akışı gecikir.
🤖 İndeksli tek düğüm okuma hızlıdır; sorun hız değildir.
## B
Graftaki kopya geriden gelir; az önce bloke edilen hesap orada hâlâ açık görünebilir ve para çıkar.
🤖 Doğru: anlık karar asıl kayda sorulmalıdır.
## C
Graf veritabanları mantıksal (doğru/yanlış) özellik tutamaz, bloke bilgisi saklanamaz.
🤖 Özellikler mantıksal değer de tutabilir.
## D
Neo4j transaction desteklemediği için okunan değer yarım yazılmış olabilir.
🤖 Neo4j transaction destekler; sorun kopyanın gecikmesidir.
## Doğru
B
## Açıklama
İkinci depo bir **kopyadır** ve birkaç saniye geriden gelir. Bloke bilgisi PostgreSQL'de değişmiş, grafa henüz ulaşmamış olabilir; bu arada para çıkar (B). Kural: kesin karar asıl kayda, ilişki analizi kopyaya sorulur. Neo4j tek düğümü hızlı okur (A), mantıksal özellik tutar (C) ve transaction destekler (D). Gecikmeyi kabul edilebilir kılan şey sorunun türüdür: "bu hesap şüpheli bir halkada mı?" sorusu birkaç saniyelik gecikmeyi kaldırır.
