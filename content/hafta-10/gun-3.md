---
hafta: 10
gun: 3
baslik: "ADR: advice process'in omurgası"
---

## Ders

### Bugün ne öğreneceksin?
Danışmayı öğrendin, forumu tasarladın. Peki konuşulan her şey nereye gidiyor? Bugün ADR'yi (Architecture Decision Record: Mimari Karar Kaydı) Advice Process'in omurgası olarak öğreneceksin. Hafta 2'de ADR'nin **biçimini** görmüştün; bugün üzerine **süreç** boyutunu ekliyorsun: alınan danışma ve kararın geri alınabilirliği.

### Temel kavramlar
- **ADR:** tek bir mimari kararı, sebebiyle birlikte anlatan kısa bir metin dosyası. Kod deposunda, koda yakın durur; wiki'de değil.
- **Bağlam (context):** kararı verdiren durum. "O gün ne biliyorduk, hangi kısıtlar vardı?" Bir kararın doğru mu yanlış mı olduğu ancak bağlamıyla anlaşılır.
- **Alınan danışma:** kime danışıldığı, ne söylendiği ve hangi tavsiyenin **neden** alınmadığı. ADR'yi bir karar duyurusundan süreç kaydına çeviren bölüm budur.
- **Superseded (yerine geçildi):** bir kararın iptal edilme biçimi. Eski ADR silinmez; durumu "superseded" yapılır ve yeni ADR'ye işaret eder. Böylece hem eski gerekçe hem yeni gerekçe okunabilir kalır.

Kilit ayrım: ADR burada bir **dayatma** aracı değil, bir **kolaylaştırma** aracıdır. Kimseye "böyle yapacaksın" demez; "böyle karar verildi, sebebi buydu, kime danışıldı" der. Fark önemlidir: dayatan belge okunmaz, açıklayan belge aranır.

Bir de rahatlatıcı taraf: ADR yazmak kararı ağırlaştırmaz, **hafifletir**. Karar geri alınabilir olduğunda insanlar daha hızlı karar verir. Yanlış çıktığında yapılacak şey suçlu aramak değil, yeni bilgiyle yeni bir kayıt açmaktır.

### Somut örnek (bu proje)
`docs/adr/` dizinindeki kayıtlar aynı iskeleti izler: **Durum (Status)**, **Bağlam (Context)**, **Karar (Decision)**, **Sonuçlar (Consequences)**. İlk kayıtlarda dördü de ayrı başlıktır; sonrakiler daha kısa bir biçim kullanır (durum, başlık yerine tek satırlık bir madde olur). Çoğunda bir de **Değerlendirilen alternatifler** bölümü vardır. Alternatifler bölümü, danışmanın yazıya dökülmüş hâlidir: "şunu da düşündük, şu yüzden almadık".

ADR-0005 geri alınabilirliğin ders kitabı örneğidir. Vektör deposu olarak bellek-içi `SimpleVectorStore` seçilir, ama karar kendi ömrünü peşinen ilan eder: not tabanı büyürse pgvector'a geçiş bu ADR'yi **supersede** eder ve `AnlamArama` arayüzü sayesinde service değişmez. Yani karar hem yazılıdır, hem tarihlidir, hem de geri alınması ucuz olacak şekilde tasarlanmıştır (Hafta 9'un port'u burada işe yarar). ADR-0007 ise başka bir kalıbı gösterir: karar aynı kalır, ama fazlar geçtikçe kaydın altına tarihli notlar eklenir.

### Sık yapılan hata
En yaygın hata "ne yaptığımızı" yazıp "neden yaptığımızı" yazmamaktır; o zaman ADR, kodun yavaş bir kopyası olur ve kimse okumaz. İkincisi, alternatifleri gizlemek; o zaman sonraki okuyucu senin zaten elediğin yolu baştan tartışmaya açar. Üçüncüsü, eski kararı **silmek**: kararların geçmişi silinince ekip aynı hatayı iki yıl arayla tekrar yapar; doğrusu superseded işaretlemektir. Dördüncüsü, ADR'yi karardan haftalar sonra yazmak; o noktada gerekçe artık hatırlanan değil, uydurulan bir şeydir.

### Görevlere geçmeden önce
Mevcut bir ADR'yi genişletirken "Alınan danışma" bölümüne üç şey yaz: kime danıştım, ne dediler, hangi tavsiyeyi **neden** almadım. Üçüncüsü en değerlisidir, çünkü kararın sınırlarını gösterir. Ekip anlaşması cümlesini de kısa ve bir kural kadar net yaz; örneğin: "Geri dönmesi pahalı her kararda önce etkilenenlere ve uzmanlara danışılır, sonra karar `docs/adr/` altına bir kayıt olarak açılır; karar değişirse eski kayıt superseded işaretlenir."

ADR'nin Advice Process omurgasını izle:

```sahne
baslik: ADR'nin advice process omurgası: danış, yaz, geri alınabilir kıl, supersede et
onek: adrsurec
---
<svg viewBox="0 0 640 400" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="ADR ve advice process altı adımda: geri dönmesi pahalı ve üstüne karar binen kararda advice process devreye girer; kararı verecek kişi etkilenenlere ve uzmana danışır; bağlamı ve elenen alternatifleri gerekçesiyle yazar; karar sahibi kararı docs/adr altına numaralı dosya olarak yazar; geri alma yolunu ve kararın ömrünü baştan kaydeder; yeni bilgi çıkınca eski ADR silinmez, durumu superseded yapılır ve yeni kayda işaret eder" font-family="system-ui">
  <defs>
    <marker id="adrsurec-ok" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#5D7789"/></marker>
  </defs>
  <text x="320" y="22" text-anchor="middle" font-size="12.5" font-weight="700" fill="#1C3247">ADR'nin advice process omurgası: danış, yaz, geri alınabilir kıl, supersede et</text>
  <text x="320" y="40" text-anchor="middle" font-size="8.8" fill="#5D7789">ADR dayatma değil kolaylaştırma aracıdır: bağlamı, danışmayı ve geri alma yolunu kaydeder.</text>

  <g id="adrsurec-adim-1">
    <rect x="20" y="58" width="190" height="140" rx="9" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
    <circle cx="42" cy="80" r="10" fill="#186399"/>
    <text x="42" y="84" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">1</text>
    <text x="60" y="83" font-size="9.0" font-weight="700" fill="#1C3247">Karar ağır mı?</text>
    <text x="36" y="102" font-size="8.1" fill="#1C3247">geri dönmesi pahalı,</text>
    <text x="36" y="118" font-size="8.1" fill="#1C3247">üstüne karar biniyorsa</text>
    <text x="36" y="134" font-size="8.1" fill="#1C3247">advice process devreye girer</text>
    <text x="36" y="150" font-size="8.1" fill="#5D7789">hafif karar sahibinde kalır</text>
  </g>

  <g id="adrsurec-adim-2">
    <line x1="210" y1="128" x2="223" y2="128" stroke="#5D7789" stroke-width="1.6" marker-end="url(#adrsurec-ok)"/>
    <rect x="225" y="58" width="190" height="140" rx="9" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.5"/>
    <circle cx="247" cy="80" r="10" fill="#C77A17"/>
    <text x="247" y="84" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">2</text>
    <text x="265" y="83" font-size="9.0" font-weight="700" fill="#1C3247">Önce danış</text>
    <text x="241" y="102" font-size="8.1" fill="#1C3247">etkilenenlere ve uzmana sor:</text>
    <text x="241" y="118" font-size="8.1" fill="#1C3247">kime danıştın, ne dediler,</text>
    <text x="241" y="134" font-size="8.1" fill="#1C3247">hangi tavsiyeyi neden</text>
    <text x="241" y="150" font-size="8.1" fill="#5D7789">almadın?</text>
  </g>

  <g id="adrsurec-adim-3">
    <line x1="415" y1="128" x2="428" y2="128" stroke="#5D7789" stroke-width="1.6" marker-end="url(#adrsurec-ok)"/>
    <rect x="430" y="58" width="190" height="140" rx="9" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.5"/>
    <circle cx="452" cy="80" r="10" fill="#4F46E5"/>
    <text x="452" y="84" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">3</text>
    <text x="470" y="83" font-size="9.0" font-weight="700" fill="#1C3247">Bağlamı ve alternatifleri yaz</text>
    <text x="446" y="102" font-size="8.1" fill="#1C3247">kararı verdiren durum;</text>
    <text x="446" y="118" font-size="8.1" fill="#1C3247">elenen seçenekler ve</text>
    <text x="446" y="134" font-size="8.1" fill="#1C3247">eleme gerekçesi ADR'de</text>
    <text x="446" y="150" font-size="8.1" fill="#5D7789">kayda geçer</text>
  </g>

  <g id="adrsurec-adim-4">
    <line x1="525" y1="198" x2="525" y2="236" stroke="#5D7789" stroke-width="1.6" marker-end="url(#adrsurec-ok)"/>
    <rect x="430" y="238" width="190" height="140" rx="9" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
    <circle cx="452" cy="260" r="10" fill="#25804C"/>
    <text x="452" y="264" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">4</text>
    <text x="470" y="263" font-size="9.0" font-weight="700" fill="#1C3247">Karar sahibi yazar</text>
    <text x="446" y="282" font-size="8.1" fill="#1C3247">karar sahibinde kalır;</text>
    <text x="446" y="298" font-size="8.1" fill="#1C3247">docs/adr/ altına numaralı</text>
    <text x="446" y="314" font-size="8.1" fill="#1C3247">dosya olarak yazar:</text>
    <text x="446" y="330" font-size="8.1" fill="#5D7789">dayatma değil açıklama</text>
  </g>

  <g id="adrsurec-adim-5">
    <line x1="430" y1="308" x2="417" y2="308" stroke="#5D7789" stroke-width="1.6" marker-end="url(#adrsurec-ok)"/>
    <rect x="225" y="238" width="190" height="140" rx="9" fill="#FFFFFF" stroke="#5D7789" stroke-width="1.5"/>
    <circle cx="247" cy="260" r="10" fill="#5D7789"/>
    <text x="247" y="264" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">5</text>
    <text x="265" y="263" font-size="9.0" font-weight="700" fill="#1C3247">Geri alınabilirliği yaz</text>
    <text x="241" y="282" font-size="8.1" fill="#1C3247">kararın ömrünü ve geri</text>
    <text x="241" y="298" font-size="8.1" fill="#1C3247">alma yolunu baştan yaz:</text>
    <text x="241" y="314" font-size="8.1" fill="#1C3247">SimpleVectorStore → pgvector</text>
    <text x="241" y="330" font-size="8.1" fill="#5D7789">service değişmez (AnlamArama)</text>
  </g>

  <g id="adrsurec-adim-6">
    <line x1="225" y1="308" x2="212" y2="308" stroke="#5D7789" stroke-width="1.6" marker-end="url(#adrsurec-ok)"/>
    <rect x="20" y="238" width="190" height="140" rx="9" fill="#FBEDEA" stroke="#BE4433" stroke-width="1.5"/>
    <circle cx="42" cy="260" r="10" fill="#BE4433"/>
    <text x="42" y="264" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">6</text>
    <text x="60" y="263" font-size="9.0" font-weight="700" fill="#1C3247">Değişince supersede et</text>
    <text x="36" y="282" font-size="8.1" fill="#1C3247">eski ADR silinmez;</text>
    <text x="36" y="298" font-size="8.1" fill="#1C3247">durumu Superseded olur</text>
    <text x="36" y="314" font-size="8.1" fill="#1C3247">ve yeni kayda işaret eder;</text>
    <text x="36" y="330" font-size="8.1" fill="#5D7789">suçlu değil yeni kayıt açılır</text>
  </g>
</svg>
---
1. **Karar ağır mı?** Geri dönmesi pahalıysa ve üstüne kararlar biniyorsa Advice Process devreye girer; hafif kararın sahibi kendisidir.
2. **Önce danış:** Kararı verecek kişi etkilenenlere ve uzmanlara danışır; kime danıştığını, ne dendiğini ve hangi tavsiyeyi neden almadığını kayda geçirir.
3. **Bağlamı ve alternatifleri yaz:** Kararı verdiren durumu, elenen seçenekleri ve eleme gerekçesini ADR'ye yaz. ADR burada dayatma değil, kararı açıklayan bir kolaylaştırma aracıdır.
4. **Karar sahibi yazar:** Karar sahibinde kalır ve `docs/adr/` altına numaralı bir dosya olarak yazılır: "böyle yapacaksın" değil, "şu bağlamda şöyle karar verildi, sebebi buydu, kime danışıldı".
5. **Geri alınabilirliği baştan yaz:** Kararın ömrünü ve geri alma yolunu kaydet. ADR-0005'te `SimpleVectorStore` seçilir; not tabanı büyürse pgvector'a geçişin bu ADR'yi supersede edeceği ve `AnlamArama` arayüzü sayesinde service'in değişmeyeceği baştan yazılıdır.
6. **Değişince silme, supersede et:** Yeni bilgi çıkınca eski ADR silinmez ya da düzenlenmez; durumu `Superseded` yapılır ve yeni kayda işaret eder. Yanlışta suçlu aranmaz, yeni bilgiyle yeni kayıt açılır.
```

## Görevler
- [ ] Bir ADR'yi 'alınan danışma' bölümü ekleyerek genişlet
  > ADR-0003 (sipariş numarası PostgreSQL sequence ile üretilir) için "Alınan danışma" bölümü:
  > Raporlama ekibi: numaralar boşluksuz mu olmalı diye sordu; boşluk olabileceğini kabul ettiler
  > Veritabanı uzmanı: sequence geri alınan işlemlerde boşluk bırakır, iş kuralı buna dayanmasın dedi
  > Almadığım tavsiye: UUID kullanmak; müşteri numarayı telefonda okuyabilmeli
- [ ] Advice Process + ADR'yi ekip anlaşmasına bir cümleyle yaz
  > Geri dönmesi pahalı kararı onu gören verir, önce etkilenene ve uzmana danışır, kararı docs/adr/ altına yazar; değişirse eskisi superseded olur.
