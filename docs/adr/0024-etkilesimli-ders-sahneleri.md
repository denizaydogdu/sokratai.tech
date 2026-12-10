# ADR-0024: Etkileşimli ders sahneleri (```sahne) ve sıcaklık oyun alanı (```sicaklik): pilot

- **Durum:** Kabul edildi (pilot)
- **Tarih:** 2026-12-10
- **Bağlam sahibi:** kullanıcı isteği (adım adım ilerleyen diyagram + yan anlatım; sıcaklık oyun alanı; iki sahne ve bir
  oyun alanıyla pilot) + uygulayıcı kararları (aşağıda *uygulayıcı kararı* diye işaretli)
- **İlişkili kararlar:** ADR-0002 (markdown içerik deposu), ADR-0019 (GA4, CSP), ADR-0020 (JS'siz herkese açık sayfalar,
  `SvgSuzgeci`, llms-full.txt), ADR-0021 (Playwright davranış testleri)

## Bağlam

Derslerdeki diyagramlar tek parça durağan resimdir. RAG boru hattı ya da inceleme döngüsü gibi **sırası olan** bir
süreçte okur bütün resmi bir anda görür ve "önce ne oluyor?" sorusunu metinle diyagram arasında gidip gelerek kendisi
çözer. Etkili bir öğretim deseni, diyagramı adım adım kurmaktır: her "İleri" diyagrama tek bir şey ekler, yanındaki kısa
metin yalnız o adımı anlatır. Sıcaklık (temperature) ise okunarak değil denenerek anlaşılır: kaydırıcıyı oynatıp
olasılıkların keskinleştiğini ve düzleştiğini görmek tek cümlelik tanımdan daha öğreticidir.

Sınırlar: içerik `content/` altında markdown'dır; herkese açık ders sayfaları `script-src 'none'` ile JS'sizdir; SVG
yalnız `SvgSuzgeci` izin listesinden geçerse açılır ve liste `class`/`data-*`/`style` kabul etmez; uygulamanın CSP'si
satır içi betik ve satır içi stile izin vermez (`style-src` tanımsız, `default-src 'self'`'e düşer).

## Karar

### 1. Biçim: iki yeni markdown çiti

**Sahne** (satır başında açılır ve kapanır; iki `---` satırıyla üç bölüm):

````
```sahne
baslik: Bir belge ve bir soru RAG hattında nasıl ilerler?
onek: rag
---
<svg viewBox="..." role="img" aria-label="...">
  ...taban öğeler (her adımda görünür)...
  <g id="rag-adim-1">...</g>
  <g id="rag-adim-2">...</g>
  <line id="rag-adim-2-ok" .../>
</svg>
---
1. **Parçala (chunking):** ...
2. **Vektöre çevir (embedding):** ...
```
````

- Başlık bölümünde yalnız `baslik:` (1-120 karakter) ve `onek:` vardır; bilinmeyen ya da yinelenen anahtar = biçim hatası.
- `onek` deseni `^[a-z][a-z0-9]{1,19}$` (tiresiz; böylece `-adim-` ayrımı kesindir).
- **Adım kimliği deseni** (tam hâli, `SahneBicimi.adimDeseni`): `^<onek>-adim-([1-9][0-9]?)(?:-[a-z0-9]+)*$`. Yani
  `rag-adim-3`, `rag-adim-3-ok`, `rag-adim-3-ok-uc` 3. adıma aittir; `rag-adim-03`, `rag-adim-3-`, `rag-adim-3-OK`
  ve başka önekli kimlikler adım değildir. Kimlik herhangi bir izinli SVG öğesinde olabilir (çoğunlukla `<g>`).
- Adım listesi `1. …`, `2. …` satırlarıdır; numaralar 1'den kesintisiz artar, liste dışı satır olmaz, 2-12 adım. Her
  adım tek satırdır ve yalnız satır içi markdown taşır (kalın, kod, bağlantı); başlık, alıntı ya da liste olan
  adım biçim hatasıdır. Kimlikler yalnız açılış etiketlerinden okunur (`<text>` içindeki "id=…" yazısı sayılmaz).
- **Adım sayısı kuralı:** SVG'deki adım numaralarının kümesi tam olarak `{1..N}`'dir (N = liste uzunluğu). En büyük
  `adim-N` adım sayısına eşittir ve her adımın en az bir öğesi vardır (hiçbir "İleri" boşa basılmaz).

**Sıcaklık oyun alanı:**

````
```sicaklik
baslik: Sıcaklık oyun alanı: sonraki token nasıl seçilir?
istem: Toplantıdan önce hızlıca bir
---
kahve: 3.2
çay: 2.6
```
````

- Başlıkta `baslik:` (1-120) ve `istem:` (1-200); ayraçtan sonra `aday: logit` satırları: 2-12 aday, aday metni
  1-30 karakter ve tekil, logit `-?[0-9]{1,2}(\.[0-9]{1,2})?`.

Biçime uymayan çit **açılmaz**, kaçışlı kod bloğu olarak görünür kalır (```svg çitindeki `SvgSuzgeci` felsefesi: sessiz
kayıp yok, çalışan zararlı içerik de yok).

### 2. Sunucu çizimi ve ilerleyici geliştirme (progressive enhancement)

- Biçim `repo/SahneBicimi` (saf metin işlevleri); HTML çizimi `service/SahneCizici`. `MarkdownCizici` (tek çizim
  noktası) commonmark çıktısındaki `language-sahne` / `language-sicaklik` bloklarını `SahneCizici.ac`'a verir. Adım
  metni **aynı** çizicinin satır içi çıktısıdır (`escapeHtml` + `sanitizeUrls` + bağlantı çözümü).
- Sahne çıktısı: `<figure class="sahne" data-sahne="<onek>" data-adim-sayisi="N">` + başlık + izin listesinden geçmiş
  SVG (`.sahne-tuval`) + `<ol class="sahne-adimlar">`. Sıcaklık çıktısı: `<figure class="sicaklik">` + istem + sıcaklık 1
  olasılık tablosu (sunucuda hesaplanır, `%45,2` biçiminde); her satır `data-logit` taşır.
- **JS'siz hâl tam içeriktir:** herkese açık `/hafta/N/gun/G` ve `/kaynak/<slug>` sayfalarında bütün diyagram ve
  numaralı adım listesi, oyun alanında tablo görünür. Bu hâl hem yedek yol hem SEO metnidir.
- **JS'li hâl (`app.js`, yalnız uygulama):** `etkilesimliIcerikKur(kok)` ders kartı, okuma paneli, yazma ekranındaki
  ders ve atölye HTML'i basıldıktan hemen sonra çağrılır. Sahne: Geri/İleri düğmeleri, "Adım n / N", o adımın metni
  (`aria-live="polite"`), sahne odaktayken ←/→, ilk/son adımda düğme devre dışı (odak öbür düğmeye geçer), bütün adımlar
  katlı `<details>`'te. Adım durumu öğeye **çalışma anında** `data-durum="gecmis|simdi|gelecek"` olarak yazılır, CSS
  seçer (gelecek gizli, geçmiş soluk, şimdiki vurgulu). Kimlikler yalnız o sahnenin kendi SVG'sinde aranır; aynı
  sayfadaki sahneler bağımsızdır. `prefers-reduced-motion` geçişleri kapatır. Yerleşim sahnenin kendi genişliğine
  bağlıdır (container query): sahne ≥ 720 px ise anlatım yanda, değilse altta.
- Oyun alanı: kaydırıcı 0,1-2,0 (adım 0,1), çubuklar `softmax(logit / T)` yüzdeleri, "Örnekle" düğmesi
  `Math.random()` ile bir aday seçer, son 12 örnek listelenir (sıcaklık değişince sıfırlanır). Ağ isteği yok, anahtar yok.
- CSP: satır içi stil yok. Çubuk genişliği CSSOM ile (`element.style.width`), sahne durumu öznitelikle verilir.

### 3. Metin hâli (AI bağlamı, MCP, llms-full.txt)

`SahneBicimi.metinHali` çitleri düz metne çevirir: sahne → "Adım adım: <başlık>" + numaralı adımlar; oyun alanı → istem
ve sıcaklık 1 olasılıkları. SVG işaretlemesi hiçbir metin çıktısına girmez. Kullanıldığı yerler: `ContentRepo.hamGun`
(AI sohbet bağlamı, AI quiz, MCP ham gün metni), `McpPromptServisi.quizUret`, `KaynakService.semaSiz` (kaynak AI
bağlamı), `AcikDersService.semasiz` (llms-full.txt ve sayfa açıklaması).

### 4. Ölçüm (pilot)

Uygulama, bir sahnenin son adımına ilk kez gelindiğinde `analitikOlay("sahne_tamamlandi", {hafta, gun, adim_sayisi})`
gönderir (ADR-0019 mekanizması: yalnız GA kimliği ayarlıysa çalışır, parametreler yalnız tam sayı). Okuma panelindeki
sahnede yalnız `adim_sayisi` gider. JS'siz sayfalarda olay yoktur.

### 5. Pilot yerleşimi

- Hafta 3 Gün 4 (inceleme döngüsü), "Somut örnek" bölümü, tur listesinden sonra: `onek: inceleme`, 7 adım.
- Hafta 7 Gün 3 (prompt mühendisliği), "Temel kavramlar" listesinden sonra: sıcaklık oyun alanı, 7 aday.
- Hafta 8 Gün 1 (RAG mimarisi), boru hattı listesinden sonra: `onek: rag`, 6 adım.

### 6. İçerik bekçisi

`SahneIcerikTest` (fail-fast): `content/` altındaki her etkileşimli çit çözülür, SVG izin listesinden geçer, adım sayısı
en büyük `adim-N`'e eşittir, SVG'deki bütün kimlikler sahne önekiyle başlar, önek içerikte tekildir ve başka bir
diyagramda kullanılmaz, `role="img"` + `aria-label` vardır, sayfada canlı açılır. Pilot konvansiyonu: sahne 5-8 adım,
oyun alanı 5-8 aday (biçim 2-12'ye izin verir).

## Değerlendirilen alternatifler

- **`SvgSuzgeci`'ye `data-adim` ya da `class` izni vermek** *(uygulayıcı kararı: reddedildi)*: izin listesini
  genişletmek bir güvenlik değişikliğidir ve her içerik diyagramına yeni bir yüzey açar. Adım üyeliği zaten izinli olan
  `id` ile kodlanabiliyor; çalışma anı durumu (`data-durum`) içerikte değil, `app.js`'te yazılır. Filtre dokunulmadan
  kaldı.
- **Adım başına ayrı SVG (slayt dizisi):** içerik N kat büyür, JS'siz sayfada N resim alt alta görünür, ortak öğeler
  kopyalanır. Tek SVG + kimlikli gruplar hem JS'siz tam resmi hem adım adım kurulumu verir.
- **Bir JS kütüphanesi (Reveal.js, D3, Scrollama vb.):** ASK FIRST (yeni bağımlılık) ve CSP/ağ yükü; ihtiyaç ~250 satır
  vanilla JS ile karşılanıyor. Ön yüz zaten framework'süz.
- **Kaydırmayla ilerleyen anlatım (scrollytelling):** klavye ve ekran okuyucu için düğmeli gezinmeden zayıf; dar
  ekranda diyagram ile metin aynı anda görünmez.
- **Sıcaklık için gerçek model çağrısı:** anahtar ister, ücretlidir, sonuç tekrarlanamaz; öğretilen şey (softmax'in
  sıcaklıkla değişimi) sabit örnek logit'lerle tam olarak gösterilebilir. Metin bunların örnek olduğunu söyler.
- **İstemcide markdown ayrıştırmak:** JS'siz sayfa ve llms-full.txt aynı biçimi ayrıca çözmek zorunda kalırdı; sunucu
  tek doğruluk kaynağıdır.

## Sonuçlar

- Yeni bağımlılık yok. `SvgSuzgeci` değişmedi.
- Sahne kimlikleri sayfa genelinde tekil olmalıdır (aynı gün ve okuma paneli aynı DOM'da); içerik testi bunu önekle
  sağlar.
- Uygulamanın üç sütunlu yerleşiminde orta sütun 720 px'e ulaşmadığı için anlatım pratikte diyagramın altında durur.
  Bu bilinçli: yan yana yerleşim 640 px'lik diyagramı okunmayacak kadar küçültürdü.
- Okuma süresi (`OkumaYardimi.dakika`) çitli blokları saymaz; adım metni süreye eklenmez (pilot için ihmal edilebilir).

### Genişletme ölçütleri

Pilot ancak şu üçü sağlanırsa başka derslere yayılır: (1) GA'da `sahne_tamamlandi` olayının, sahneli günün görüntülenme
sayısına oranı anlamlı (kabaca dörtte bir ve üstü); (2) "Hata bildir" ile sahneye dair bozuk görünüm/anlaşılmazlık
bildirimi gelmemesi; (3) yeni sahne yazmanın maliyeti makul (bir sahne yaklaşık bir saat). Yayılırken önce sırası olan
süreçler seçilir (ajan döngüsü, Research → Plan → Execute → Review → Ship akışı, olay odaklı mimari); durağan kavram
haritaları sahneye çevrilmez.
