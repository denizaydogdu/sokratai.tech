---
hafta: 11
gun: 2
baslik: "Depolama motorları"
---

## Ders

### Bugün ne öğreneceksin?
Veritabanı "veriyi saklayan kutu" değildir. İçinde, veriyi diske **nasıl** yazacağına karar veren bir motor vardır ve bu motorun seçimi, sisteminin hangi işte hızlı hangi işte yavaş olacağını belirler. Bugün iki büyük motor ailesini (**B-tree** ve **LSM-tree**) ve iki iş yükü tipini (**OLTP** ve **OLAP**) sıfırdan öğreneceksin.

### Temel kavramlar
- **Depolama motoru (storage engine):** Veritabanının, veriyi diske yazma ve bulma işini yapan iç parçası. PostgreSQL'in, MySQL'in, Cassandra'nın hepsinde vardır; farkları buradadır.
- **İndeks (index):** Kitabın arkasındaki dizin gibi. "Ahmet" kaydını bulmak için tüm sayfaları taramak yerine dizine bakarsın. **Bedeli var:** her yeni kayıt eklendiğinde dizini de güncellemek gerekir. Yani her indeks **okumayı hızlandırır, yazmayı yavaşlatır**. Hafta 5'in birinci yasası burada da geçerlidir: her şey bir ödünleşimdir (trade-off).
- **B-tree:** Veriyi diskte sabit boyutlu sayfalarda, **sıralı** tutar ve bir kayıt değişince onu **yerinde günceller**. Kütüphanedeki rafa gidip kitabı çıkarıp yerine yenisini koymak gibi. Okuma öngörülebilir ve hızlıdır; yazma, disk üzerinde gidip yer bulmayı gerektirdiği için pahalıdır. PostgreSQL/MySQL'in varsayılanıdır.
- **LSM-tree (Log-Structured Merge-tree):** Yazmayı **yerinde yapmaz**. Önce belleğe alır, dolunca diske **ardışık** (baştan sona, hiç geri dönmeden) tek parça hâlinde döker. Masaya not kâğıdı üstüne kâğıt biriktirip, sonra oturup hepsini temize çekmek gibi. Bu "temize çekme" işine **compaction (birleştirme)** denir.
- **Bloom filtresi:** LSM'de veri birden çok katmana dağıldığı için okuma zorlaşır. Bloom filtresi, "bu anahtar bu dosyada **kesinlikle yok**" diye ucuz cevap veren küçük bir yapıdır; gereksiz disk okumasını engeller.
- **OLTP (anlık işlem):** Çok sayıda, çok küçük okuma/yazma. "Şu siparişi kaydet", "şu kullanıcıyı getir." Kullanıcının beklediği yer burasıdır.
- **OLAP (analitik):** Az sayıda, çok büyük tarama. "Son 3 ayın ciro raporu." Kimse milisaniye beklemez ama milyonlarca satır okunur.

LSM-tree'nin yazma ve okuma yolunu birkaç sipariş kaydıyla adım adım izle.

```sahne
baslik: LSM-tree: yazma belleğe, okuma katmanlara nasıl gider?
onek: lsm
---
<svg viewBox="0 0 640 315" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="LSM-tree: yeni siparişler bellekte birikir, bellek dolunca diske ardışık bir dosya olarak dökülür, güncelleme yeni dosyaya gider, okuma önce belleğe sonra dosyalara bakar, Bloom filtresi gereksiz dosyayı atlatır, compaction dosyaları birleştirip eski kaydı atar">
  <defs>
    <marker id="lsm-ok" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#5D7789"/></marker>
    <marker id="lsm-ok-k" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#BE4433"/></marker>
    <marker id="lsm-ok-y" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#25804C"/></marker>
  </defs>
  <text x="320" y="24" text-anchor="middle" font-size="13" font-weight="700" fill="#1C3247" font-family="system-ui">LSM-tree: yazma belleğe, okuma katmanlara</text>

  <rect x="200" y="44" width="200" height="80" rx="9" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.5"/>
  <text x="300" y="64" text-anchor="middle" font-size="11" font-weight="700" fill="#4F46E5" font-family="system-ui">Bellek</text>
  <line x1="20" y1="142" x2="620" y2="142" stroke="#9DB4C6" stroke-width="1.5" stroke-dasharray="6 4"/>
  <text x="24" y="162" text-anchor="start" font-size="11" font-weight="700" fill="#186399" font-family="system-ui">Disk</text>

  <g id="lsm-adim-1">
    <rect x="20" y="50" width="150" height="60" rx="8" fill="#FFFFFF" stroke="#1C3247" stroke-width="1.5"/>
    <text x="95" y="74" text-anchor="middle" font-size="10.5" font-weight="700" fill="#1C3247" font-family="system-ui">Yeni siparişler</text>
    <text x="95" y="92" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">saniyede binlerce</text>
    <line x1="172" y1="80" x2="196" y2="80" stroke="#5D7789" stroke-width="1.6" marker-end="url(#lsm-ok)"/>
    <text x="300" y="84" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">yazmalar burada birikir</text>
    <rect x="216" y="94" width="168" height="14" rx="3" fill="#FFFFFF" stroke="#4F46E5" stroke-width="1"/>
    <rect x="216" y="94" width="150" height="14" rx="3" fill="#4F46E5" fill-opacity="0.35"/>
  </g>

  <g id="lsm-adim-2">
    <line x1="220" y1="126" x2="220" y2="172" stroke="#5D7789" stroke-width="1.6" marker-end="url(#lsm-ok)"/>
    <text x="212" y="160" text-anchor="end" font-size="9.5" fill="#5D7789" font-family="system-ui">dolunca ardışık döküm</text>
    <rect x="160" y="176" width="120" height="64" rx="8" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
    <text x="220" y="194" text-anchor="middle" font-size="10.5" font-weight="700" fill="#186399" font-family="system-ui">Dosya 1</text>
    <text x="220" y="212" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="ui-monospace, monospace">101: sepet</text>
    <text x="220" y="228" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="ui-monospace, monospace">102: ödendi</text>
  </g>

  <g id="lsm-adim-3">
    <line x1="340" y1="126" x2="340" y2="172" stroke="#5D7789" stroke-width="1.6" marker-end="url(#lsm-ok)"/>
    <rect x="310" y="176" width="120" height="64" rx="8" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
    <text x="370" y="194" text-anchor="middle" font-size="10.5" font-weight="700" fill="#186399" font-family="system-ui">Dosya 2</text>
    <text x="370" y="212" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="ui-monospace, monospace">101: ödendi</text>
    <text x="370" y="228" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="ui-monospace, monospace">205: sepet</text>
    <text x="370" y="256" text-anchor="middle" font-size="9" font-style="italic" fill="#5D7789" font-family="system-ui">101'in eski hâli Dosya 1'de</text>
  </g>

  <g id="lsm-adim-4">
    <rect x="440" y="44" width="180" height="52" rx="8" fill="#FFFFFF" stroke="#1C3247" stroke-width="1.5"/>
    <text x="530" y="64" text-anchor="middle" font-size="10.5" font-weight="700" fill="#1C3247" font-family="system-ui">Okuma: sipariş 102</text>
    <text x="530" y="82" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">önce en yeni katman</text>
    <line x1="438" y1="70" x2="404" y2="70" stroke="#BE4433" stroke-width="1.6" stroke-dasharray="4 3" marker-end="url(#lsm-ok-k)"/>
    <text x="421" y="62" text-anchor="middle" font-size="9.5" font-weight="700" fill="#BE4433" font-family="system-ui">yok</text>
  </g>

  <g id="lsm-adim-5">
    <rect x="360" y="148" width="96" height="22" rx="11" fill="#FBE9E6" stroke="#BE4433" stroke-width="1.5"/>
    <text x="408" y="163" text-anchor="middle" font-size="9" font-weight="700" fill="#BE4433" font-family="system-ui">Bloom: kesin yok</text>
    <rect x="155" y="171" width="130" height="74" rx="10" fill="none" stroke="#25804C" stroke-width="2"/>
    <text x="150" y="212" text-anchor="end" font-size="9.5" font-weight="700" fill="#25804C" font-family="system-ui">102 burada</text>
  </g>

  <g id="lsm-adim-6">
    <line x1="432" y1="208" x2="466" y2="208" stroke="#25804C" stroke-width="1.6" marker-end="url(#lsm-ok-y)"/>
    <path d="M220,247 L220,298 L545,298 L545,286" fill="none" stroke="#25804C" stroke-width="1.6" marker-end="url(#lsm-ok-y)"/>
    <rect x="470" y="170" width="150" height="112" rx="9" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
    <text x="545" y="190" text-anchor="middle" font-size="10.5" font-weight="700" fill="#25804C" font-family="system-ui">Compaction</text>
    <text x="545" y="210" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="ui-monospace, monospace">101: ödendi</text>
    <text x="545" y="226" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="ui-monospace, monospace">102: ödendi</text>
    <text x="545" y="242" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="ui-monospace, monospace">205: sepet</text>
    <text x="545" y="260" text-anchor="middle" font-size="9" font-style="italic" fill="#25804C" font-family="system-ui">eski 101 atıldı</text>
    <text x="545" y="274" text-anchor="middle" font-size="8.5" fill="#5D7789" font-family="system-ui">arka planda disk ve CPU</text>
  </g>
</svg>
---
1. **Yazma önce belleğe gider:** Yeni siparişler diske yazılmaz, bellekte birikir. Diskte yer arayıp kaydı yerinde güncellemek gerekmediği için yazma hızlıdır.
2. **Dolunca diske ardışık dökülür:** Bellek dolunca içindekiler diske tek parça hâlinde, baştan sona hiç geri dönmeden yazılır. Böylece Dosya 1 oluşur.
3. **Yerinde güncelleme yok:** Sipariş 101 ödenince yeni hâli bir sonraki dökümle Dosya 2'ye gider. Eski hâli Dosya 1'de durmaya devam eder.
4. **Okuma katmanlara bakar:** "Sipariş 102 nerede?" sorusu önce en yeni yere, belleğe bakar. Orada yoksa disk dosyalarına tek tek bakmak gerekir; LSM'de okumayı zorlaştıran şey budur.
5. **Bloom filtresi gereksiz okumayı keser:** Dosya 2'nin Bloom filtresi "102 bu dosyada kesinlikle yok" der ve dosya hiç okunmaz. Kayıt Dosya 1'de bulunur.
6. **Compaction (birleştirme) temize çeker:** Arka planda iki dosya tek dosyada birleşir ve 101'in eski hâli atılır. Bu iş disk ve CPU harcar; LSM'nin yazma avantajının bedelinin bir parçası budur.
```

### Somut örnek
Bir e-ticaret sitesinde iki ayrı ihtiyaç yan yana durur. **Sipariş yazma yolu:** saniyede binlerce küçük yazma, hep "en son sipariş" ekleniyor. LSM'nin ardışık yazması burada öne geçer. **Yönetici raporu:** "geçen ayın kategori bazlı cirosu". Bu sorgu 5 milyon satırı taramak zorunda; OLTP veritabanında çalıştırırsan sipariş yolunu da yavaşlatırsın. Çözüm motor değiştirmek değil, **işi ayırmaktır**: raporlar ayrı bir analitik depoya taşınır (kolon tabanlı: veriyi satır satır değil sütun sütun saklayan, büyük taramalarda hızlı bir veritabanı). "Tek bir veritabanı her işe yeter" döneminin kapanma sebebi budur.

### Sık yapılan hata
İki tuzak: (1) **"LSM daha yeni, o hâlde daha iyi."** LSM'nin yazma avantajı, okumada birden çok katmana bakma ve arka planda compaction için disk/CPU harcama bedeliyle gelir. Yoğun okuma yapan bir sistemde B-tree çoğu zaman daha iyidir. (2) **Her sütuna indeks eklemek.** "Ne olur ne olmaz" diye eklenen indeksler yazma yolunu sessizce boğar; indeks bedava değildir, **yazma hızından ödünç alınır**.

### Görevlere geçmeden önce
Şu soruyu cevaplayabiliyor olmalısın: "Benim sistemim ağırlıklı olarak okuyor mu, yazıyor mu; sorgularım küçük ve noktasal mı, büyük ve tarama gerektiren türden mi?" Cevabı bilmeden motor tartışmak, ihtiyacı bilmeden araba seçmektir.

## Görevler
- [ ] Bu haftanın kaynaklarındaki DDIA Türkçe çalışma metnini oku (İngilizce kitabın depolama bölümü isteğe bağlı tamamlayıcıdır)
- [ ] Kullandığın DB'nin motor ailesini ve bunun iş yüküne uygunluğunu değerlendir
