---
hafta: 6
gun: 4
baslik: "Diyagram + ajan sinerjisi"
---

## Ders

### Bugün ne öğreneceksin?
Bugün dünkü diyagramı **repo bilgisine** çevireceksin. Aynı çizimin bir görsel araç dosyasında neden ölü, repoda metin olarak durduğunda ise neden canlı olduğunu ve bunun ajanla çalışırken neyi değiştirdiğini öğreneceksin.

### Temel kavramlar
- **Metin tabanlı diyagram (diagram as code):** Diyagramı sürükle-bırak ile değil, **kod gibi metin yazarak** üretmek. Mermaid'de `A -->|HTTP| B` yazarsın, araç oku çizer. Kaynak dosya düz metindir.
- **Ajan okunabilirliği (agent legibility):** Hafta 1 Gün 3'te öğrendiğin ilke: bilginin, ajanın **okuyabileceği** biçimde durması. Ajan `.png`'yi ancak resim olarak yorumlayabilir; `.drawio` dosyası da çizim aracının uzun ve okunması zor XML'idir. `.md` içindeki mermaid bloğu ise kısa düz metindir: ajan onu satır satır **okur**, değişikliği de diff'te (iki sürüm arasındaki satır farkı) görüp gözden geçirir.
- **Tek doğru kaynak (single source of truth):** Sistemin haritası tek bir yerde olmalı. Bu projede o yer `ARCHITECTURE.md`'dir; `AGENTS.md` ise oraya işaret eden içindekiler tablosudur.
- **Sürümlenebilirlik:** Metin diyagram git ile sürümlenir. Bunun asıl kazancı **diff**'tir (iki sürüm arasındaki fark): bir PR'da "şu ok eklendi" satır satır görülür. İkili (binary) bir görselde diff yoktur; inceleyen kişi iki resmi gözüyle karşılaştırmak zorundadır.

Bunun somut sonucu şudur: metin diyagram aynı anda **iki okuyucuya** hizmet eder: insana ve ajana. Görsel araca hapsolmuş diyagram ise yalnız o aracı açan kişiye hizmet eder, o da genelde onu çizen kişidir.

### Somut örnek (bu projeden)
`ARCHITECTURE.md` içine gömülebilecek bir Container diyagramı (canlı site hâli) şöyle olur:

```mermaid
flowchart LR
  T[Tarayıcı arayüzü] -->|HTTPS/JSON| TR[Traefik<br/>TLS vekili]
  TR -->|HTTP, Docker ağı| S[AI Öğretmen<br/>Spring Boot, site profili<br/>konteyner portu 8090]
  S -->|JDBC| DB[(PostgreSQL)]
  S -->|dosya okuma| C[content/ Markdown]
  S -->|HTTPS, ziyaretçinin anahtarı| OR[OpenRouter API]
```

Yerel modu aynı diyagrama sıkıştırma: orada Traefik yoktur, uygulama 127.0.0.1:8090'a bağlanır ve veritabanı H2 dosyasıdır. Bu fark ayrı küçük bir diyagramda ya da diyagramın altındaki bir notta durur.

Bu blok üç işi aynı anda yapar: (1) sayfada diyagram olarak çizilir (render), (2) git'te satır bazında sürümlenir, (3) ajanın bağlamına düz metin olarak girer. Ajana "sistemin mimarisini anlat" dediğinde cevabında `content/` deposunu ve OpenRouter okunu görüyorsan, haritayı **okumuştur**; yalnızca dosya adlarını sayıyorsa okumamıştır. Bugünün ikinci görevi tam olarak bu deneydir. Bu deney bir **duman testidir** (smoke test: temel işlevin çalışıp çalışmadığına bakan hızlı deneme): haritanın işe yarayıp yaramadığını hızlıca sınarsın.

Haritayı repoda metin olarak tutmak, Hafta 1'deki OpenAI deneyinde (üç mühendisin ajanlarla elle kod yazmadan ürün çıkardığı deney) anlatılan "domain (iş alanı) haritası + katman kuralı" pratiğinin genel hâlidir: ajanın işini kolaylaştıran şey daha uzun bir istem (prompt) değil, **repoda hazır duran doğru harita**dır.

### Sık yapılan hata
- **Diyagramı çizip repo dışında bırakmak.** Sunum dosyasındaki mimari, ne PR'da incelenir ne ajana ulaşır.
- **"Metin diyagram kendini günceller" sanmak.** Güncellemez. Kodla tutarlılığı yine insan sağlar; bu yüzden diyagramı **kodu değiştiren PR'ın içinde** güncelle. Ayrı bir bakım işine bırakılan diyagram ölür.
- **Aynı diyagramı iki yerde tutmak.** İki kopya varsa biri yalandır ve hangisinin yalan olduğunu kimse bilmez.
- **Code seviyesini mermaid'e dökmek.** Dünkü kural burada da geçerli: sınıf seviyesindeki diyagram, bakımı imkânsız bir borçtur.
- **Ajan çıktısını "onaylamak" için soru sormak.** Deneyin amacı ajanı övmek değil; haritanın **eksik yerini** bulmaktır. Ajanın yanlış anlattığı kısım, senin diyagramında etiketsiz kalan oktur.

### Görevlere geçmeden önce
İlk görevde diyagramı olduğu gibi kopyalama; her oka **protokolü** yaz (dünkü kutu-ok tuzağı). İkinci görevde ajanın cevabını okurken şunu not al: hangi bilgiyi doğru verdi, hangisini uydurdu? Uydurduğu her ayrıntı, haritada eksik olan bir satırın adresidir. Haritayı düzelt ve deneyi tekrarla. Yarın (Gün 5) haftayı toparlayıp quiz'i çözeceksin.

Diyagramı ajana okutma döngüsünü izle:

```sahne
baslik: Metin diyagram + ajan: harita nasıl tek doğru kaynak olur?
onek: diyagramajan
---
<svg viewBox="0 0 640 440" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Metin diyagram ve ajan döngüsü altı adımda: Container diyagramını mermaid metnine çevir, her oka protokol yaz; mermaid bloğunu ARCHITECTURE.md dosyasına göm ve eski draw.io dosyasını sil; ajana sistemin mimarisini anlat diye sor; cevabı haritayla karşılaştır, uydurduğu her ayrıntı eksik bir okun adresidir; eksik etiketi haritada düzelt; aynı soruyu tekrar sor ve haritayı kodu değiştiren PR içinde güncelle" font-family="system-ui">
  <defs>
    <marker id="diyagramajan-ok" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#5D7789"/></marker>
  </defs>
  <text x="320" y="22" text-anchor="middle" font-size="12.5" font-weight="700" fill="#1C3247">Metin diyagram + ajan: harita nasıl tek doğru kaynak olur?</text>
  <text x="320" y="40" text-anchor="middle" font-size="8.8" fill="#5D7789">Mermaid metni insana çizilir, ajana satır satır okunur; git diff'i her oku ile konuşur.</text>

  <g id="diyagramajan-adim-1">
    <rect x="20" y="58" width="285" height="108" rx="9" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
    <circle cx="42" cy="79" r="10" fill="#186399"/>
    <text x="42" y="83" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">1</text>
    <text x="60" y="82" font-size="9.3" font-weight="700" fill="#1C3247">Mermaid'e çevir</text>
    <text x="36" y="101" font-size="8.2" fill="#1C3247">Container diyagramını metne dök;</text>
    <text x="36" y="116" font-size="8.2" fill="#1C3247">her oka protokol yaz:</text>
    <text x="36" y="131" font-size="8.2" fill="#5D7789">HTTPS/JSON, JDBC</text>
  </g>

  <g id="diyagramajan-adim-2">
    <line x1="305" y1="112" x2="333" y2="112" stroke="#5D7789" stroke-width="1.6" marker-end="url(#diyagramajan-ok)"/>
    <rect x="335" y="58" width="285" height="108" rx="9" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
    <circle cx="357" cy="79" r="10" fill="#25804C"/>
    <text x="357" y="83" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">2</text>
    <text x="375" y="82" font-size="9.3" font-weight="700" fill="#1C3247">ARCHITECTURE.md'ye göm</text>
    <text x="351" y="101" font-size="8.2" fill="#1C3247">tek kopya burada: mermaid bloğu</text>
    <text x="351" y="116" font-size="8.2" fill="#1C3247">eski draw.io dosyasını sil</text>
    <text x="351" y="131" font-size="8.2" fill="#5D7789">iki kopya varsa biri yalandır</text>
  </g>

  <g id="diyagramajan-adim-3">
    <line x1="477" y1="166" x2="477" y2="184" stroke="#5D7789" stroke-width="1.6" marker-end="url(#diyagramajan-ok)"/>
    <rect x="335" y="186" width="285" height="108" rx="9" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.5"/>
    <circle cx="357" cy="207" r="10" fill="#4F46E5"/>
    <text x="357" y="211" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">3</text>
    <text x="375" y="210" font-size="9.3" font-weight="700" fill="#1C3247">Ajana sor</text>
    <text x="351" y="229" font-size="8.2" fill="#1C3247">"Sistemin mimarisini anlat" de;</text>
    <text x="351" y="244" font-size="8.2" fill="#1C3247">cevabında kutuları, okları</text>
    <text x="351" y="259" font-size="8.2" fill="#5D7789">ve protokolleri ara</text>
  </g>

  <g id="diyagramajan-adim-4">
    <line x1="333" y1="240" x2="307" y2="240" stroke="#5D7789" stroke-width="1.6" marker-end="url(#diyagramajan-ok)"/>
    <rect x="20" y="186" width="285" height="108" rx="9" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.5"/>
    <circle cx="42" cy="207" r="10" fill="#C77A17"/>
    <text x="42" y="211" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">4</text>
    <text x="60" y="210" font-size="9.3" font-weight="700" fill="#1C3247">Cevabı haritayla karşılaştır</text>
    <text x="36" y="229" font-size="8.2" fill="#1C3247">doğru bilgi mi, uydurma mı?</text>
    <text x="36" y="244" font-size="8.2" fill="#1C3247">her uydurma eksik bir okun</text>
    <text x="36" y="259" font-size="8.2" fill="#5D7789">adresidir: haritayı gösterir</text>
  </g>

  <g id="diyagramajan-adim-5">
    <line x1="162" y1="294" x2="162" y2="312" stroke="#5D7789" stroke-width="1.6" marker-end="url(#diyagramajan-ok)"/>
    <rect x="20" y="314" width="285" height="108" rx="9" fill="#FBEDEA" stroke="#BE4433" stroke-width="1.5"/>
    <circle cx="42" cy="335" r="10" fill="#BE4433"/>
    <text x="42" y="339" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">5</text>
    <text x="60" y="338" font-size="9.3" font-weight="700" fill="#1C3247">Haritayı düzelt</text>
    <text x="36" y="357" font-size="8.2" fill="#1C3247">eksik etiketi ekle: PostgreSQL</text>
    <text x="36" y="372" font-size="8.2" fill="#1C3247">kutusuna "siparişler, stok"</text>
    <text x="36" y="387" font-size="8.2" fill="#5D7789">tek kopya olduğu için herkes görür</text>
  </g>

  <g id="diyagramajan-adim-6">
    <line x1="305" y1="368" x2="333" y2="368" stroke="#5D7789" stroke-width="1.6" marker-end="url(#diyagramajan-ok)"/>
    <rect x="335" y="314" width="285" height="108" rx="9" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
    <circle cx="357" cy="335" r="10" fill="#25804C"/>
    <text x="357" y="339" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">6</text>
    <text x="375" y="338" font-size="9.3" font-weight="700" fill="#1C3247">Deneyi tekrarla</text>
    <text x="351" y="357" font-size="8.2" fill="#1C3247">aynı soruyu yeniden sor;</text>
    <text x="351" y="372" font-size="8.2" fill="#1C3247">uydurma kalktı mı bak</text>
    <text x="351" y="387" font-size="8.2" fill="#5D7789">kodu değiştiren PR'da güncelle</text>
  </g>
</svg>
---
1. **Mermaid'e çevir:** Container diyagramını metne dök; her oka protokolünü yaz (`HTTPS/JSON`, `JDBC`). Sürükle-bırak dosya `.drawio` yerine git'te satır satır diff'lenen bir metin olsun.
2. **ARCHITECTURE.md'ye göm:** Mermaid bloğunu `ARCHITECTURE.md` içine yerleştir, eski draw.io dosyasını sil. Tek kopya burasıdır; iki kopya varsa biri yalandır.
3. **Ajana sor:** Ajana "sistemin mimarisini anlat" diye sor; cevabında kutuları, okları ve protokolleri arıyorsun. Yalnız dosya adlarını sayıyorsa haritayı okumamıştır.
4. **Cevabı haritayla karşılaştır:** Hangi bilgiyi doğru verdi, hangisini uydurdu? Uydurduğu her ayrıntı, haritada eksik ya da etiketsiz kalan bir okun adresidir.
5. **Haritayı düzelt:** Eksik etiketi ekle (örnek: PostgreSQL kutusuna "siparişler, stok"). Tek kopya olduğu için düzeltme hem ajanın hem insanın gördüğü yere gider.
6. **Deneyi tekrarla:** Aynı soruyu yeniden sor, uydurmanın kalkıp kalkmadığına bak. Haritayı ayrı bir bakım işine bırakma; kodu değiştiren PR'ın içinde güncelle.
```

## Görevler
- [ ] Container diyagramını mermaid'e çevirip ARCHITECTURE.md'ye göm
  > ARCHITECTURE.md içinde "Container diyagramı" başlığı altında bir mermaid bloğu:
  > I[Web/mobil istemci] -->|HTTPS/JSON| A[Sipariş API, Spring Boot]
  > A -->|JDBC| DB[(PostgreSQL: siparişler, stok)]
  > A -->|HTTPS/JSON, ödeme başlatır| P[Ödeme sağlayıcısı]
  > Eski draw.io dosyası silindi; diyagramın tek kopyası artık burada.
- [ ] Ajana 'sistemin mimarisini anlat' diye sor; diyagramı kullanıp kullanmadığını gözle
  > Doğru: istemci → API → PostgreSQL akışını ve ödeme okunu protokolleriyle anlattı; diyagramı okumuş.
  > Uydurdu: stok için ayrı bir önbellek olduğunu söyledi; diyagramda stok verisinin nerede durduğu yazmıyordu.
  > Düzeltme: PostgreSQL kutusuna "siparişler, stok" etiketi eklendi; deneyi tekrarladım, uydurma kalktı.
