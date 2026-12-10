---
hafta: 5
gun: 4
baslik: "Mimari fitness fonksiyonları"
---

## Ders

### Bugün ne öğreneceksin?
Bugün bir mimari kuralı **dilekten kontrole** çevirmeyi öğreneceksin. Gün 2'de nitelikleri adlandırdın, Gün 3'te bağları adlandırdın; bugün bunları **her derlemede kendiliğinden sınanan** koda dönüştürüyorsun.

### Temel kavramlar
- **Fitness function (uygunluk fonksiyonu):** Bir mimari niteliği **sürekli ve mekanik** biçimde ölçen otomatik kontrol. Kilit sözcük "sürekli": tek seferlik denetim değil, her derlemede koşan bir sınamadır.
- **Neden bu ad?** Terim evrimsel hesaplamadan gelir: bir adayın hedefe ne kadar "uygun" olduğunu ölçen fonksiyon. Mimaride hedef, seçtiğin niteliğin **bozulmadan kalmasıdır**.
- **Guardrail (koruma kuralı):** Kelime, yol kenarındaki bariyerden gelir. Bariyer sana nereye gideceğini söylemez; **uçuruma gitmeni engeller.** Fitness function da tasarım yapmaz, tasarımın bozulmasını engeller.
- **Aynı fikrin üç adı:** Hafta 1'de **"Sensor"**, Hafta 4'te **"guardrail / mimari test"**, bugün **"fitness function"**. Üçü de aynı ailedendir; kitap kavramı ile kendi harness pratiğini birleştir.
- **Atomik / bütünsel ayrımı:** *Atomik* fitness function tek bir kuralı sınar (ör. "web katmanı repo'ya erişemez"). *Bütünsel* olan birden çok niteliğin birlikte davranışını sınar (ör. şifreleme açıkken yanıt süresi hâlâ eşiğin altında mı).

Bir kural üç durumdan birindedir: **kafada** (kimse bilmez), **belgede** (bilinir, unutulur), **testte** (bozulunca kırmızı yanar). Yalnız üçüncüsü mimaridir; ilk ikisi temennidir.

### Somut örnek (bu projeden)
`src/test/java/tr/velzon/aiogretmen/MimariTestleri.java` dosyasının tamamı fitness function'lardan oluşur. Her kuralın koruduğu bir nitelik vardır:

| Kural | Koruduğu nitelik |
|---|---|
| `katman_kurali`: `types → config → repo → ai → service → web` yönü | **maintainability**: bağımlılık tek yöne akar, döngü oluşmaz |
| `claude_yalniz_ai_paketinden`: LLM çağrısı yalnız `ai/` paketinden | **değiştirilebilirlik + maliyet denetimi**: sağlayıcı değişince tek paket değişir |
| `types_bagimsiz`: `types` hiçbir üst katmana bağlanamaz | **testability**: en alt katman tek başına test edilebilir |
| `mcp_llmsiz`: MCP adaptörü (uygulamanın derslerini Claude gibi dış AI araçlarına sunan arayüz; Model Context Protocol, yalnız yerelde) Spring AI'yı çağıramaz | **öngörülebilirlik**: dış istemci, sunucuda gizli LLM maliyeti doğuramaz |

Dikkat et: bu kurallar Gün 3'ün diliyle **statik connascence'ı sabitler**: bağın *yönünü* kodda görünür kılar. Yani mimari test bağı yok etmez; onu **her `./mvnw verify` çalışmasında koşan bir testle görünür ve denetlenebilir** hâle getirir.

Bir de karşı örnek: "Yanıt 200 ms'de dönsün" bir nitelik hedefidir ama bu projede onu koruyan bir fitness function **yoktur**. Yani o hedef bugün yalnızca temennidir. Eksik olanı görmek de bu dersin parçasıdır.

Bir niteliğin kafadan teste, testten de her derlemedeki yeşil ya da kırmızı ışığa nasıl gittiğini adım adım izle.

```sahne
baslik: Bir nitelik nasıl her derlemede sınanan bir kurala dönüşür?
onek: uygunluk
---
<svg viewBox="0 0 640 332" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Fitness function: bakım kolaylığı niteliği ölçülebilir bir kurala, kural da katman_kurali testine çevrilir; mvnw verify her derlemede onu sınar: ilk derleme yeşil, web'den repo'ya çağrı eklenince kırmızı, iş service katmanına taşınınca yeniden yeşil; 200 ms hedefinin testi olmadığı için ışığı hiç yanmaz">
  <defs>
    <marker id="uygunluk-ok" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#5D7789"/></marker>
  </defs>
  <text x="320" y="24" text-anchor="middle" font-size="13" font-weight="700" fill="#1C3247" font-family="system-ui">Fitness function: nitelik, kural, ölçüm, sonuç</text>

  <g id="uygunluk-adim-1">
    <rect x="16" y="46" width="170" height="66" rx="8" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.5"/>
    <text x="101" y="64" text-anchor="middle" font-size="9" fill="#5D7789" font-family="system-ui">Nitelik</text>
    <text x="101" y="82" text-anchor="middle" font-size="11" font-weight="700" fill="#4F46E5" font-family="system-ui">Bakım kolaylığı</text>
    <text x="101" y="98" text-anchor="middle" font-size="9" fill="#1C3247" font-family="system-ui">(maintainability)</text>
  </g>

  <g id="uygunluk-adim-2">
    <line x1="188" y1="79" x2="206" y2="79" stroke="#5D7789" stroke-width="1.6" marker-end="url(#uygunluk-ok)"/>
    <rect x="210" y="46" width="200" height="66" rx="8" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.5"/>
    <text x="310" y="64" text-anchor="middle" font-size="9" fill="#5D7789" font-family="system-ui">Ölçülebilir kural</text>
    <text x="310" y="82" text-anchor="middle" font-size="10" font-weight="700" fill="#1C3247" font-family="system-ui">Web katmanı repo'ya</text>
    <text x="310" y="97" text-anchor="middle" font-size="10" font-weight="700" fill="#1C3247" font-family="system-ui">erişemez</text>
  </g>

  <g id="uygunluk-adim-3">
    <line x1="412" y1="79" x2="430" y2="79" stroke="#5D7789" stroke-width="1.6" marker-end="url(#uygunluk-ok)"/>
    <rect x="434" y="46" width="190" height="66" rx="8" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
    <text x="529" y="64" text-anchor="middle" font-size="9" fill="#5D7789" font-family="system-ui">Test (ArchUnit)</text>
    <text x="529" y="82" text-anchor="middle" font-size="10.5" font-weight="700" fill="#186399" font-family="ui-monospace, monospace">katman_kurali</text>
    <text x="529" y="98" text-anchor="middle" font-size="9" fill="#1C3247" font-family="ui-monospace, monospace">MimariTestleri.java</text>
  </g>

  <g id="uygunluk-adim-4">
    <line x1="529" y1="114" x2="529" y2="140" stroke="#5D7789" stroke-width="1.6" marker-end="url(#uygunluk-ok)"/>
    <rect x="16" y="144" width="608" height="34" rx="8" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
    <text x="320" y="166" text-anchor="middle" font-size="10.5" font-weight="700" fill="#186399" font-family="system-ui">Her derlemede kendiliğinden koşar: ./mvnw verify</text>
    <rect x="30" y="192" width="180" height="72" rx="8" fill="#FFFFFF" stroke="#5D7789" stroke-width="1.2"/>
    <text x="120" y="209" text-anchor="middle" font-size="9" font-weight="700" fill="#5D7789" font-family="system-ui">Derleme 1</text>
    <text x="120" y="225" text-anchor="middle" font-size="9" fill="#1C3247" font-family="system-ui">bağımlılık tek yönde</text>
    <rect x="75" y="236" width="90" height="20" rx="10" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
    <text x="120" y="250" text-anchor="middle" font-size="9.5" font-weight="700" fill="#25804C" font-family="system-ui">YEŞİL</text>
  </g>

  <g id="uygunluk-adim-5">
    <line x1="212" y1="228" x2="226" y2="228" stroke="#5D7789" stroke-width="1.4" marker-end="url(#uygunluk-ok)"/>
    <rect x="230" y="192" width="180" height="72" rx="8" fill="#FFFFFF" stroke="#BE4433" stroke-width="1.5"/>
    <text x="320" y="209" text-anchor="middle" font-size="9" font-weight="700" fill="#5D7789" font-family="system-ui">Derleme 2</text>
    <text x="320" y="225" text-anchor="middle" font-size="9" fill="#1C3247" font-family="system-ui">web → repo çağrısı eklendi</text>
    <rect x="275" y="236" width="90" height="20" rx="10" fill="#FBE9E6" stroke="#BE4433" stroke-width="1.5"/>
    <text x="320" y="250" text-anchor="middle" font-size="9.5" font-weight="700" fill="#BE4433" font-family="system-ui">KIRMIZI</text>
  </g>

  <g id="uygunluk-adim-6">
    <line x1="412" y1="228" x2="426" y2="228" stroke="#5D7789" stroke-width="1.4" marker-end="url(#uygunluk-ok)"/>
    <rect x="430" y="192" width="180" height="72" rx="8" fill="#FFFFFF" stroke="#25804C" stroke-width="1.5"/>
    <text x="520" y="209" text-anchor="middle" font-size="9" font-weight="700" fill="#5D7789" font-family="system-ui">Derleme 3</text>
    <text x="520" y="225" text-anchor="middle" font-size="9" fill="#1C3247" font-family="system-ui">iş service katmanına taşındı</text>
    <rect x="475" y="236" width="90" height="20" rx="10" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
    <text x="520" y="250" text-anchor="middle" font-size="9.5" font-weight="700" fill="#25804C" font-family="system-ui">YEŞİL</text>
  </g>

  <g id="uygunluk-adim-7">
    <rect x="30" y="280" width="580" height="42" rx="8" fill="#FFFFFF" stroke="#5D7789" stroke-width="1.3" stroke-dasharray="5 4"/>
    <circle cx="54" cy="301" r="9" fill="none" stroke="#5D7789" stroke-width="1.5" stroke-dasharray="3 2"/>
    <text x="74" y="297" text-anchor="start" font-size="10" font-weight="700" fill="#1C3247" font-family="system-ui">Nitelik hedefi: yanıt 200 ms'de dönsün</text>
    <text x="74" y="313" text-anchor="start" font-size="9" fill="#5D7789" font-family="system-ui">Onu sınayan fitness function yok: derlemede ışığı hiç yanmaz, yalnız temenni</text>
  </g>
</svg>
---
1. **Nitelik seç:** Korumak istediğin nitelik bakım kolaylığı (maintainability). Şimdilik yalnız kafada duruyor, yani kimse bilmiyor.
2. **Ölçülebilir cümleye çevir:** "Web katmanı repo'ya erişemez." Bu cümle sınanabilir; "kod temiz olsun" sınanamaz.
3. **Teste dönüştür:** Cümle, `MimariTestleri.java` içinde `katman_kurali` adlı ArchUnit testi olur. Kural artık belgede değil, testte.
4. **Her derlemede ölç:** `./mvnw verify` her çalıştığında kural kendiliğinden sınanır. Bağımlılık tek yöne akıyor, sonuç yeşil.
5. **Bozulunca kırmızı:** Biri web katmanından repo'ya doğrudan bir çağrı ekler. Sonraki derleme kırmızı yanar; bozulma sessizce geçemez.
6. **Kırmızı bir bilgidir:** Kural gevşetilmez, iş doğru katmana (service) taşınır ve derleme yeniden yeşile döner. Gerçekten yeni bir katman gerekiyorsa önce ADR açılır.
7. **Karşı örnek:** "Yanıt 200 ms'de dönsün" de bir nitelik hedefi, ama bu projede onu sınayan bir fitness function yok. Derlemede ışığı hiç yanmaz; bugün yalnız temennidir.
```

### Sık yapılan hata
- **Test yerine belge yazmak.** `ARCHITECTURE.md`'de "web katmanı repo'ya erişmez" yazması hiçbir şeyi engellemez; ArchUnit kuralı engeller.
- **Kural kırılınca kuralı gevşetmek.** Kırmızı yanan test bir engel değil, bir bilgidir: ya bağımlılığı ters çevir ya işi doğru katmana taşı. Gerçekten yeni bir katman gerekiyorsa **önce ADR aç** (bu projedeki yazılı kural budur).
- **Ölçülemeyen niteliğe fitness function aramak.** "Kod temiz olsun" sınanamaz; "hiçbir sınıf 400 satırı geçmesin" sınanır. Önce niteliği ölçülebilir cümleye çevir.
- **Yalnız kurulum anında çalışan kontrol.** Ayda bir elle koşulan denetim fitness function değildir; her derlemede koşmayan kontrol zamanla susar.

### Görevlere geçmeden önce
İlk görevde her mevcut testin yanına tek kelimeyle koruduğu niteliği yaz (yukarıdaki tabloyu şablon olarak kullanabilirsin). İkinci görevde önce **eksik niteliği** seç, sonra onu ölçülebilir bir cümleye çevir, en sonunda testin nasıl olacağını taslakla. Fikir yeter, kodu yazmak zorunda değilsin; ama fikir şu üç boşluğu doldurmalı: **"… niteliğini korumak için, … koşulunu, … anında sınayacağım."**

## Görevler
- [ ] Mevcut mimari testlerini 'hangi karakteristiği koruyor?' diye etiketle
  > katmanKurali (web → service → repo yönü): bakım kolaylığı
  > odemeYalnizOdemePaketinden (ödeme istemcisini yalnız odeme paketi çağırır): değiştirilebilirlik
  > domainSpringdenBagimsiz (domain paketi Spring'e bağlanmaz): test edilebilirlik (testability)
  > Etiketlerken fark ettim: güvenliği koruyan hiçbir mimari test yok.
- [ ] Eksik kalan 1 karakteristik için yeni fitness function fikri yaz
  > Eksik nitelik: güvenlik. Bugün "başkasının siparişini göremezsin" kuralı yalnız kod incelemesine emanet.
  > Güvenlik niteliğini korumak için, "yolunda {id} olan her uç başka kullanıcının kaydına 404 döner" koşulunu, her derlemede sınayacağım.
  > Taslak: test, uygulamadaki uç listesini gezer; her {id} ucuna ikinci bir kullanıcının oturumuyla istek atar.
  > Atomik bir fitness function: tek kuralı sınar, yeni uç eklendiğinde kendiliğinden kapsamına girer.
