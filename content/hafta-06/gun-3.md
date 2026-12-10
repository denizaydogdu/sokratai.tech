---
hafta: 6
gun: 3
baslik: "C4 Modeli"
---

## Ders

### Bugün ne öğreneceksin?
Bugün mimariyi **anlatmayı** öğreneceksin. C4'ün dört yakınlaştırma (zoom) seviyesini, hangi soruya hangi seviyenin cevap verdiğini ve iyi bir diyagramı ölçen tek soruyu göreceksin: *"Dinleyicim bunu tek başına anladı mı?"*

### Temel kavramlar
- **C4 modeli:** Simon Brown'ın önerdiği, sisteme dört farklı zoom düzeyinden bakma yöntemi: **Context → Container → Component → Code**. Benzetmesi **Google Maps**: aynı şehre bakarsın ama zoom'a göre farklı şey görürsün ve **her zoom farklı bir soruya** cevap verir. Dünya haritası = Context, şehir haritası = Container, mahalle = Component, bina planı = Code.
- **Tek kuralı:** **bir diyagram = bir zoom = bir dinleyici.** Dünya haritasına daire planı çizmezsin.
- **Seviye 1 (Context, Bağlam): "Bu sistem kiminle konuşuyor?"** Dinleyici: herkes; teknik bilgi gerektirmez. Gösterdiği: senin sistemin **tek bir kutu**, etrafında kullanıcı tipleri ve dış sistemler. Göstermediği: teknoloji, veritabanı, sınıf. İçini açmazsın.
- **Seviye 2 (Container, Konteyner): "Neyi ayrı ayrı çalıştırıp dağıtıyoruz?"** Dinleyici: geliştiriciler ve operasyon. Kutular **ayrı çalışan birimlerdir** (uygulamalar, veritabanları, dosya depoları); her kutuya teknolojisi, her oka protokolü yazılır. **Uyarı:** buradaki "container" **Docker konteyneri değildir**; kastedilen "kendi başına çalışan şey"dir.
- **Seviye 3 (Component, Bileşen): "Bir konteynerin içinde ne var?"** Dinleyici: yalnız o konteyner üzerinde çalışan geliştiriciler. Gösterdiği: sorumluluk blokları ve aralarındaki bağımlılık okları.
- **Seviye 4 (Code, Kod): "Bir bileşenin içindeki sınıflar."** Dinleyici: neredeyse kimse. **Somut tavsiye: bunu genelde çizme.** Kod her gün değişir, diyagram değişmez → diyagram yanlış bilgi vermeye başlar. Bu seviyeyi IDE'n zaten istediğin an üretir. Yalnızca açıklanması gerçekten zor tek bir algoritma varsa çiz.

### Somut örnek (bu projeden)
- **Context:** `Öğrenci (kullanıcı)` → `AI Öğretmen (sistem, tek kutu)` → `OpenRouter API (dış sistem, LLM sağlayıcı)`. Toplam **3 kutu, 2 ok.** Bitti.
- **Container (4 kutu, canlı site):** (1) `Tarayıcı arayüzü`, (2) `AI Öğretmen uygulaması` *(Spring Boot / Java, `site` profili, önünde Traefik: dışarıdan gelen HTTPS isteklerini karşılayıp uygulamaya ileten sunucu)*, (3) `PostgreSQL veritabanı` (ziyaretçi ilerlemesi), (4) `content/ dosya deposu` *(frontmatter'lı Markdown)*. Oklar: Tarayıcı →(HTTPS/JSON, Traefik üzerinden)→ Spring Boot →(JDBC)→ PostgreSQL; Spring Boot →(dosya okuma)→ content/; Spring Boot →(HTTPS, ziyaretçinin kendi anahtarıyla)→ OpenRouter. Yerel modda kutular aynıdır, yalnız teknolojiler değişir: uygulama 127.0.0.1:8090'da çalışır, veritabanı H2 dosyasıdır, OpenRouter'a sunucunun anahtarıyla gidilir. Bir not: bu projede C4 konteyneri ile Docker konteyneri tesadüfen örtüşür (uygulama canlıda bir Docker konteynerinde çalışır), ama C4 kutusu yine "kendi başına çalışan şey" demektir.
- **Component (Spring Boot konteynerinin içi):** `MufredatService` (müfredat okur), `KaynakService` (kaynak metinleri), `OgretmenAiClient` (`ai/` paketi; LLM'e giden **tek kapı**). Oklar bu projenin katman yönünü izler: `web → service → ai`. Ve diyagramda **`web`'den doğrudan `repo`'ya ok YOKTUR**, çünkü Hafta 4'teki ArchUnit testi (`MimariTestleri`) buna izin vermez. **Diyagram ile kod aynı şeyi söyler; söylemediği an biri yalan söylüyordur.**

Aynı projeye dört zoom seviyesinden sırayla bak: her adım, bir önceki seviyenin tek bir kutusunu açar.

```sahne
baslik: C4: aynı sisteme dört zoom seviyesinden bakmak
onek: cdort
---
<svg viewBox="0 0 640 452" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="C4 modeli: Context seviyesinde öğrenci, AI Öğretmen ve OpenRouter; Container seviyesinde tarayıcı arayüzü, Spring Boot uygulaması, PostgreSQL ve content dosya deposu, oklarda protokol; Component seviyesinde web, MufredatService, KaynakService ve OgretmenAiClient, web'den repo'ya ok yok; Code seviyesi genelde çizilmez">
  <defs>
    <marker id="cdort-ok" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#5D7789"/></marker>
  </defs>
  <text x="320" y="24" text-anchor="middle" font-size="13" font-weight="700" fill="#1C3247" font-family="system-ui">C4: her zoom farklı bir soruya cevap verir</text>

  <g id="cdort-adim-1">
    <rect x="16" y="57" width="84" height="30" rx="15" fill="#1C3247"/>
    <text x="58" y="76" text-anchor="middle" font-size="9.5" font-weight="700" fill="#FFFFFF" font-family="system-ui">1 Context</text>
    <rect x="116" y="50" width="124" height="44" rx="8" fill="#FFFFFF" stroke="#1C3247" stroke-width="1.5"/>
    <text x="178" y="69" text-anchor="middle" font-size="11" font-weight="700" fill="#1C3247" font-family="system-ui">Öğrenci</text>
    <text x="178" y="84" text-anchor="middle" font-size="9" fill="#5D7789" font-family="system-ui">kullanıcı</text>
    <line x1="242" y1="72" x2="284" y2="72" stroke="#5D7789" stroke-width="1.6" marker-end="url(#cdort-ok)"/>
    <rect x="290" y="50" width="130" height="44" rx="8" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.5"/>
    <text x="355" y="69" text-anchor="middle" font-size="11" font-weight="700" fill="#4F46E5" font-family="system-ui">AI Öğretmen</text>
    <text x="355" y="84" text-anchor="middle" font-size="9" fill="#1C3247" font-family="system-ui">sistem, tek kutu</text>
    <line x1="422" y1="72" x2="464" y2="72" stroke="#5D7789" stroke-width="1.6" marker-end="url(#cdort-ok)"/>
    <rect x="470" y="50" width="154" height="44" rx="8" fill="#FFFFFF" stroke="#5D7789" stroke-width="1.5"/>
    <text x="547" y="69" text-anchor="middle" font-size="11" font-weight="700" fill="#1C3247" font-family="system-ui">OpenRouter API</text>
    <text x="547" y="84" text-anchor="middle" font-size="9" fill="#5D7789" font-family="system-ui">dış sistem, LLM sağlayıcı</text>
  </g>

  <g id="cdort-adim-2">
    <line x1="290" y1="95" x2="116" y2="130" stroke="#9DB4C6" stroke-width="1.2" stroke-dasharray="4 3"/>
    <line x1="420" y1="95" x2="624" y2="130" stroke="#9DB4C6" stroke-width="1.2" stroke-dasharray="4 3"/>
    <rect x="116" y="130" width="508" height="112" rx="10" fill="#FFFFFF" stroke="#4F46E5" stroke-width="1.5" stroke-dasharray="6 4"/>
    <text x="126" y="146" text-anchor="start" font-size="9" font-weight="700" fill="#4F46E5" font-family="system-ui">AI Öğretmen içi</text>
    <rect x="16" y="171" width="84" height="30" rx="15" fill="#1C3247"/>
    <text x="58" y="190" text-anchor="middle" font-size="9.5" font-weight="700" fill="#FFFFFF" font-family="system-ui">2 Container</text>
    <rect x="128" y="164" width="104" height="44" rx="8" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
    <text x="180" y="182" text-anchor="middle" font-size="10.5" font-weight="700" fill="#186399" font-family="system-ui">Tarayıcı</text>
    <text x="180" y="197" text-anchor="middle" font-size="9" fill="#1C3247" font-family="system-ui">arayüzü</text>
    <rect x="290" y="164" width="130" height="44" rx="8" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
    <text x="355" y="182" text-anchor="middle" font-size="10.5" font-weight="700" fill="#186399" font-family="system-ui">Uygulama</text>
    <text x="355" y="197" text-anchor="middle" font-size="9" fill="#1C3247" font-family="system-ui">Spring Boot / Java</text>
    <rect x="496" y="140" width="116" height="38" rx="8" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
    <text x="554" y="156" text-anchor="middle" font-size="10" font-weight="700" fill="#186399" font-family="system-ui">PostgreSQL</text>
    <text x="554" y="170" text-anchor="middle" font-size="8.5" fill="#1C3247" font-family="system-ui">ziyaretçi ilerlemesi</text>
    <rect x="496" y="188" width="116" height="38" rx="8" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
    <text x="554" y="204" text-anchor="middle" font-size="10" font-weight="700" fill="#186399" font-family="ui-monospace, monospace">content/</text>
    <text x="554" y="218" text-anchor="middle" font-size="8.5" fill="#1C3247" font-family="system-ui">Markdown dosyaları</text>
  </g>

  <g id="cdort-adim-3">
    <line x1="234" y1="186" x2="286" y2="186" stroke="#5D7789" stroke-width="1.4" marker-end="url(#cdort-ok)"/>
    <text x="260" y="180" text-anchor="middle" font-size="8" fill="#5D7789" font-family="system-ui">HTTPS/JSON</text>
    <line x1="422" y1="178" x2="492" y2="161" stroke="#5D7789" stroke-width="1.4" marker-end="url(#cdort-ok)"/>
    <text x="446" y="162" text-anchor="middle" font-size="8" fill="#5D7789" font-family="system-ui">JDBC</text>
    <line x1="422" y1="200" x2="492" y2="213" stroke="#5D7789" stroke-width="1.4" marker-end="url(#cdort-ok)"/>
    <text x="457" y="199" text-anchor="middle" font-size="8" fill="#5D7789" font-family="system-ui">dosya okuma</text>
  </g>

  <g id="cdort-adim-4">
    <line x1="290" y1="209" x2="116" y2="268" stroke="#9DB4C6" stroke-width="1.2" stroke-dasharray="4 3"/>
    <line x1="420" y1="209" x2="624" y2="268" stroke="#9DB4C6" stroke-width="1.2" stroke-dasharray="4 3"/>
    <rect x="116" y="268" width="508" height="130" rx="10" fill="#FFFFFF" stroke="#186399" stroke-width="1.5" stroke-dasharray="6 4"/>
    <text x="126" y="284" text-anchor="start" font-size="9" font-weight="700" fill="#186399" font-family="system-ui">Uygulama içi, yön: web → service → ai</text>
    <rect x="16" y="315" width="84" height="30" rx="15" fill="#1C3247"/>
    <text x="58" y="334" text-anchor="middle" font-size="9.5" font-weight="700" fill="#FFFFFF" font-family="system-ui">3 Component</text>
    <rect x="128" y="296" width="96" height="36" rx="8" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.5"/>
    <text x="176" y="311" text-anchor="middle" font-size="10" font-weight="700" fill="#1C3247" font-family="ui-monospace, monospace">web</text>
    <text x="176" y="325" text-anchor="middle" font-size="8.5" fill="#5D7789" font-family="system-ui">HTTP uçları</text>
    <rect x="272" y="292" width="132" height="30" rx="6" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.5"/>
    <text x="338" y="311" text-anchor="middle" font-size="9" fill="#1C3247" font-family="ui-monospace, monospace">MufredatService</text>
    <rect x="272" y="330" width="132" height="30" rx="6" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.5"/>
    <text x="338" y="349" text-anchor="middle" font-size="9" fill="#1C3247" font-family="ui-monospace, monospace">KaynakService</text>
    <rect x="452" y="300" width="160" height="44" rx="8" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
    <text x="532" y="318" text-anchor="middle" font-size="9.5" font-weight="700" fill="#25804C" font-family="ui-monospace, monospace">OgretmenAiClient</text>
    <text x="532" y="334" text-anchor="middle" font-size="8.5" fill="#1C3247" font-family="system-ui">ai/, LLM'e tek kapı</text>
    <line x1="226" y1="308" x2="268" y2="307" stroke="#5D7789" stroke-width="1.4" marker-end="url(#cdort-ok)"/>
    <line x1="226" y1="322" x2="268" y2="343" stroke="#5D7789" stroke-width="1.4" marker-end="url(#cdort-ok)"/>
    <line x1="406" y1="307" x2="448" y2="316" stroke="#5D7789" stroke-width="1.4" marker-end="url(#cdort-ok)"/>
    <line x1="406" y1="345" x2="448" y2="329" stroke="#5D7789" stroke-width="1.4" marker-end="url(#cdort-ok)"/>
  </g>

  <g id="cdort-adim-5">
    <rect x="128" y="356" width="96" height="30" rx="6" fill="#FFFFFF" stroke="#5D7789" stroke-width="1.3" stroke-dasharray="4 3"/>
    <text x="176" y="375" text-anchor="middle" font-size="10" fill="#5D7789" font-family="ui-monospace, monospace">repo</text>
    <line x1="176" y1="334" x2="176" y2="354" stroke="#BE4433" stroke-width="1.5" stroke-dasharray="3 3"/>
    <line x1="170" y1="338" x2="182" y2="350" stroke="#BE4433" stroke-width="2"/>
    <line x1="182" y1="338" x2="170" y2="350" stroke="#BE4433" stroke-width="2"/>
    <text x="232" y="380" text-anchor="start" font-size="8.5" font-weight="700" fill="#BE4433" font-family="system-ui">ok yok: ArchUnit izin vermez</text>
  </g>

  <g id="cdort-adim-6">
    <line x1="532" y1="346" x2="532" y2="408" stroke="#9DB4C6" stroke-width="1.2" stroke-dasharray="4 3"/>
    <rect x="16" y="411" width="84" height="30" rx="15" fill="#1C3247"/>
    <text x="58" y="430" text-anchor="middle" font-size="9.5" font-weight="700" fill="#FFFFFF" font-family="system-ui">4 Code</text>
    <rect x="116" y="410" width="508" height="32" rx="8" fill="#FFFFFF" stroke="#5D7789" stroke-width="1.3" stroke-dasharray="5 4"/>
    <text x="320" y="430" text-anchor="middle" font-size="9.5" font-style="italic" fill="#5D7789" font-family="system-ui">Code: bileşenin içindeki sınıflar. Genelde çizilmez, IDE istediğin an üretir.</text>
  </g>
</svg>
---
1. **Context (bağlam):** Sistem tek kutudur: Öğrenci → AI Öğretmen → OpenRouter API. 3 kutu, 2 ok, hiç teknoloji yok. Cevapladığı soru: "Bu sistem kiminle konuşuyor?"
2. **Container'a yakınlaş:** AI Öğretmen kutusu açılır; içinde ayrı çalışan dört birim var: tarayıcı arayüzü, Spring Boot uygulaması, PostgreSQL ve `content/` dosya deposu. Buradaki container Docker konteyneri değil, kendi başına çalışan şeydir.
3. **Oklara protokol yaz:** Tarayıcı → uygulama HTTPS/JSON, uygulama → PostgreSQL JDBC, uygulama → `content/` dosya okuma. Her kutuda teknoloji, her okta protokol durur.
4. **Component'e yakınlaş:** Spring Boot uygulamasının içi açılır: `MufredatService`, `KaynakService` ve LLM'e giden tek kapı `OgretmenAiClient`. Oklar katman yönünü izler: web → service → ai.
5. **Çizilmeyen ok da bilgidir:** web'den doğrudan repo'ya ok yoktur, çünkü Hafta 4'teki ArchUnit testi buna izin vermez. Diyagram ile kod aynı şeyi söyler.
6. **Code (kod):** Bir bileşenin içindeki sınıflar. Bu seviye genelde çizilmez; kod her gün değişir, IDE'n onu istediğin an üretir.
```

Hangi soruya hangi seviye:
- Patron: *"Bu OpenRouter denen şeye ne kadar bağımlıyız?"* → **Context** (tek ok gösterir, biter).
- Yeni geliştirici: *"Uygulamayı çalıştırmak için neyi ayağa kaldırmam lazım?"* → **Container.**
- Ekip arkadaşı: *"LLM çağrısını nereye eklemeliyim?"* → **Component** (cevap diyagramdan okunur: `ai/` paketindeki `OgretmenAiClient`).

Yanlış seviyeyi seçersen ya çok fazla ya çok az anlatırsın; ikisi de iletişimi öldürür.

### Sık yapılan hata
- **Kutu-ok tuzağı:** İsimsiz kutular ve etiketsiz oklar. "Servis A → Servis B" ne anlatır? Ok ne taşıyor: HTTP isteği mi, olay mı, dosya mı? Yönü ne demek: çağıran mı, veri akışı mı? Etiketsiz diyagramı **okuyan herkes farklı anlar**. Yani diyagram tek bir anlam taşımaz ve tartışmayı bitirmez. Kural: her kutu bir **ad + sorumluluk**, her ok bir **fiil + protokol** taşısın.
- **Her şeyi tek diyagrama sığdırmak.** Kullanıcıdan sınıflara kadar her şeyin olduğu diyagram, kimsenin sorusuna cevap vermez.
- **Notasyon takıntısı.** C4'ün değeri katı bir standart olmasında değil, sana "kime, ne kadar zoom?" diye sormasında.
- **Code seviyesini elle çizmek.** Bakımı imkânsızdır; iki ay sonra kod ile diyagram çelişir.

### Görevlere geçmeden önce
Görevde yalnız iki seviye isteniyor: **Context ve Container**. Pratikte en çok işe yarayan ikisi bunlardır. Aracın önemi yok (mermaid, draw.io, Structurizr); ama mermaid seçersen diyagram repoda metin olarak durur, sürümlenir ve yarın (Gün 4) göreceğin gibi ajan da okuyabilir. Çizdikten sonra tek testi uygula: diyagramı hiç açıklama yapmadan birine göster ve ne anladığını sor.

## Görevler
- [ ] Kendi sistemin için Context + Container diyagramı çiz (Structurizr/draw.io/mermaid)
  > Context: Müşteri → Sipariş sistemi (tek kutu) → Ödeme sağlayıcısı (dış sistem). 3 kutu, 2 ok.
  > Container: Web/mobil istemci →(HTTPS/JSON)→ Sipariş API (Spring Boot)
  > Sipariş API →(JDBC)→ PostgreSQL (siparişler, stok); Sipariş API →(HTTPS/JSON, ödeme başlatır)→ Ödeme sağlayıcısı
  > Her kutuda ad + sorumluluk, her okta fiil + protokol var; Component ve Code seviyesi çizilmedi.
- [ ] Diyagramı docs/design-docs/ altına koy ve AGENTS.md'den işaret et
  > Dosya: docs/design-docs/c4-context-container.md (iki mermaid bloğu, altında iki satırlık not)
  > AGENTS.md "Nerede ne var" bölümüne tek satır: Mimari diyagram (Context + Container): docs/design-docs/c4-context-container.md
  > Not: diyagram, ilgili kodu değiştiren PR'ın içinde güncellenir.
