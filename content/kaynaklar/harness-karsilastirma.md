---
baslik: "Harness Karşılaştırması: Aynı Model, Dört Farklı Ajan"
yazar: "AI Öğretmen çalışma metni: Maarten Grootendorst'un 'A Visual Guide to Agent Harnesses' yazısından yola çıkan özgün özet"
tarih: "2026-12-04"
dil: "Türkçe kavram özeti (diyagramlı)"
etiketler: 1,3
---

### Bu metin ne anlatıyor?
Aynı dil modelini dört farklı açık kaynak harness'ın (koşum takımı) içine koyduğunda dört farklı ajan
elde edersin. Bu metin o farkın nereden geldiğini parça parça açıyor. Dört harness'ın adı Pi, OpenCode,
Hermes ve OpenClaw. Hepsinin kalbinde aynı basit döngü dönüyor; farkı döngünün etrafına kurulan
düzenekler yaratıyor: uzayan konuşmayı nasıl sıkıştırdıkları, oturumu nereye kaydettikleri, çalışırken
araya giren mesajı ne yaptıkları, büyük araç çıktısını modele nasıl verdikleri, plan modunu nasıl
kurdukları, hafızayı kimin yazdığı, yeni beceriyi kimin öğrendiği ve ajanın kendi kendine uyanıp
uyanmadığı. Her parçada iki şeyi göreceksin: düzeneğin **mekaniği** (makinede ne oluyor) ve günlük işte
kullandığın **Claude Code'daki karşılığı**. Sonda bir yazılım mimarı olarak kendi harness'ını seçerken
ya da değerlendirirken soracağın soruların listesi var.

### Bu metinde geçen temel terimler
- **Model ağırlıkları (model weights):** eğitimde yazılan, kullanımda değişmeyen sayılar. Modelin
  "bildiği" her şey buradadır.
- **Harness (koşum takımı):** modelin etrafındaki yazılımın tamamı: prompt'u kuran, aracı çalıştıran,
  oturumu saklayan, kuralı uygulayan kod. Ayrıntılı tanım: [`harness-mekanigi.md`](harness-mekanigi.md) §1.
- **Durumsuz (stateless):** bir önceki çağrıyı hatırlamayan. Model durumsuzdur; hatırlama işini harness
  yapar.
- **ReAct döngüsü (Reason + Act):** "düşün, eylemi yap, sonucu gözle" adımlarının tekrarı.
- **Sıkıştırma (compaction):** bağlam penceresi dolmaya yaklaşınca eski konuşmayı özetleyip yer açmak.
- **Yönlendirme mesajı (steering message):** ajan çalışırken araya giren ve bir sonraki model çağrısını
  etkileyen mesaj (routing anlamındaki 'yönlendirme' ile karıştırma: burada çalışan ajanın rotasını
  düzeltmek kastediliyor).
- **Ardıl mesaj (follow-up message):** ajan işini bitirene kadar sırada bekleyen mesaj.
- **Kalp atışı (heartbeat):** ajanı belli aralıklarla kendiliğinden uyandıran zamanlayıcı.

## Neden bu özet
[`harness-mekanigi.md`](harness-mekanigi.md) tek bir harness'ın (Claude Code) içini açtı: rules,
skills, alt ajanlar (subagent), hook'lar. Orada öğrendiğin denklem şuydu: **Ajan = Model + Harness.** Bu metin
aynı denklemi bir karşılaştırma deneyiyle sınıyor. Modeli sabit tutup harness'ı değiştirirsen ne olur?

Bu soru bir mimar için pratik bir sorudur. Ekibine bir kodlama ajanı seçerken çoğu tartışma "hangi model
daha iyi" sorusunda takılır. Oysa uzun bir oturumda ajanın neyi unuttuğu, kapanan bir terminalde işin
kaybolup kaybolmadığı, ajanın kendi hafızasına ne yazdığı modelin değil harness'ın kararıdır. Bu metin o
kararları tek tek görünür kılar ve her birini kullandığın araçla eşler. Claude Code'un skill, subagent ve
hook mekaniğini burada tekrar etmiyoruz; gerektiğinde [`harness-mekanigi.md`](harness-mekanigi.md)'ye
bağlantı veriyoruz.

Kaynak yazının yazarı dört harness'ın kaynak kodunu belirli sürümlerde inceleyip anlattı (sürümler §1'de,
bunlara dair uyarı §12'de). Bu metin o yazının çevirisi değildir: kavramları kendi düzenimiz ve kendi örneklerimizle
anlatır; diyagramlar da bizimdir.

## Türkçe çalışma metni

### 1. Aynı model, dört farklı ajan
Dil modeli tek başına metin alıp metin veren bir makinedir. Okuduğu token'lara bakıp sıradaki token'ı
üretir ve durur. Dosya açamaz, komut çalıştıramaz, dünkü konuşmayı hatırlamaz. Kaynak yazı model ile onun etrafındaki
yazılım arasındaki sınırı iki parçayla çiziyor:

- **Model ağırlıkları:** modelin kendisi. Durumsuzdur, kullanımda değişmez.
- **Harness:** modelin ürettiği token'ları eyleme çeviren her şey. Prompt'u kurar, aracı çalıştırır,
  oturumu saklar, guardrail'leri (koruma kuralı) uygular.

Yazarın iddiası şu: küçük bir model elbette daha zayıf sonuç verir, ama harness'ın çıktıya etkisi modelinki
kadar, belki daha da büyüktür. Bunu bir hipotez olarak oku (şerhi §12'de); yine de iddianın mekanik tarafı
sağlam. Aynı model, kendisine hangi aracın, hangi geçmişin, hangi kuralın verildiğine göre farklı davranır.

Yazar karşılaştırmayı sabit sürümler üzerinden yaptı, çünkü bu projeler hızlı değişiyor. İncelenen
sürümler: **Pi v1.2.0**, **OpenCode v2.0.29**, **Hermes** (`0e427d7` commit'i), **OpenClaw v2026.10.3**.
Bir de yazarın kitabı için yazılmış, yaklaşık 600 satırlık eğitim amaçlı bir taban ajan var (TinyAgent);
onu yalnız "en küçük harness neye benzer" sorusunun cevabı olarak anıyoruz.

Dört harness'ı tek cümleyle tanıyalım:

| Harness | Kısa kimlik | Öne çıkan düzenek |
|---|---|---|
| Pi | Terminalde çalışan sade kodlama ajanı, sunucu yok | Dört varsayılan araç (read, write, edit, bash), dosyada oturum ağacı, çalışırken yönlendirme mesajı |
| OpenCode | Önünde HTTP sunucusu olan kodlama ajanı | Oturum veritabanında; terminal, masaüstü, web aynı oturuma bağlanır; plan modu bir izin kuralı |
| Hermes | Kodlamanın üstüne kişisel asistan katmanı | Ajanın kendi yazdığı hafıza dosyaları ve kendi yazdığı skill'ler, paralel alt ajanlar |
| OpenClaw | Her zaman açık kişisel asistan | Kalp atışıyla uyanma, sıkıştırmadan önce hafızayı diske yazma |

Dördünün ortak bir **kodlama çekirdeği** var: kod okur, düzenler, çalıştırır. Hermes ve OpenClaw bunun
üstüne bir **kişisel asistan katmanı** ekler. O katmandaki sohbet kanalı bağlantıları (Slack gibi) ve
gece hafıza toparlama gibi ayrıntılar bu metnin kapsamı dışında.

### 2. Ortak çekirdek: ReAct döngüsü
Dört harness'ın farkına geçmeden önce ortak noktayı görelim, çünkü fark hep bu çekirdeğin **etrafında**
çıkıyor. Kaynak yazıya göre dördü de 2022'de tanımlanan ReAct döngüsünü kullanıyor. Döngüde model tek
seferde cevap vermez; şu üç adımı tekrar eder:

1. **Düşün:** sıradaki en iyi adım ne?
2. **Eyle:** bir araç çağrısı üret. Aracı model değil, harness çalıştırır.
3. **Gözle:** aracın sonucunu konuşma geçmişine ekle ve başa dön.

Model "yeterince bilgim var" deyip araç çağırmadan cevap verdiğinde döngü biter. Bu döngü yirmi satırdan
kısa bir kodla yazılabilir; programda ayrıntısı [`ajan-mimarisi-desenleri.md`](ajan-mimarisi-desenleri.md)
§2'de. Asıl ilginç olan, gerçek bir harness'ın bu yirmi satırın etrafına neden on binlerce satır
eklediği. Kaynak yazıya göre Pi'nin kod tabanı 100 bin satırın biraz üstünde; OpenClaw ise dördünün en
büyüğü. Eklenen satırlar döngüyü değiştirmez. Döngüye **ne girdiğini**, döngüden **ne çıktığını** ve
döngü **ne zaman başladığını** yönetir. Bu metnin geri kalanı o eklentilerin listesidir.

## Diyagram 1: Aynı model, dört harness
Ortada değişmeyen iki şey var: modelin ağırlıkları ve ReAct döngüsü. Dört köşedeki kutular, aynı
çekirdeği dört farklı ajana çeviren düzenekleri gösterir.

```svg
<svg viewBox="0 0 660 380" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Aynı model, dört harness: ortada değişmeyen model ağırlıkları ve ReAct döngüsü yani düşün, eyle, gözle adımları vardır; dört köşede aynı çekirdeği farklı ajanlara çeviren harness'lar durur. Pi terminalde çalışır, dört aracı ve dosyada oturum ağacı vardır, çalışırken yönlendirilebilir. OpenCode önüne bir HTTP sunucusu koyar, oturumu veritabanında tutar, plan modunu tek bir izin kuralıyla kurar. Hermes kendi hafıza dosyalarını ve kendi skill'lerini yazar, paralel alt ajan çalıştırır. OpenClaw her zaman açıktır, kalp atışıyla uyanır, sıkıştırmadan önce hafızayı diske yazar. Kodlama çekirdeği dördünde ortaktır; Hermes ve OpenClaw kişisel asistan katmanı ekler">
  <defs>
    <marker id="hk-1a" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#5D7789"/></marker>
  </defs>
  <text x="330" y="24" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">Aynı model, dört harness, dört farklı ajan</text>
  <text x="330" y="44" text-anchor="middle" font-size="11" fill="#5D7789" font-family="system-ui">çekirdek değişmez; farkı etrafındaki düzenekler yaratır</text>

  <rect x="20" y="62" width="220" height="92" rx="10" fill="#E9F4EE" stroke="#25804C" stroke-width="1.6"/>
  <text x="130" y="84" text-anchor="middle" font-size="12" font-weight="700" fill="#25804C" font-family="system-ui">Pi: sade terminal ajanı</text>
  <text x="130" y="104" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">4 araç: read, write, edit, bash</text>
  <text x="130" y="120" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">oturum ağacı dosyada (JSONL)</text>
  <text x="130" y="136" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">çalışırken yönlendirme mesajı</text>

  <rect x="420" y="62" width="220" height="92" rx="10" fill="#EAF1F7" stroke="#186399" stroke-width="1.6"/>
  <text x="530" y="84" text-anchor="middle" font-size="12" font-weight="700" fill="#186399" font-family="system-ui">OpenCode: sunucu + veritabanı</text>
  <text x="530" y="104" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">istemciler aynı oturuma bağlanır</text>
  <text x="530" y="120" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">plan modu = tek izin kuralı</text>
  <text x="530" y="136" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">okuma işi alt ajana</text>

  <rect x="20" y="246" width="220" height="92" rx="10" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.6"/>
  <text x="130" y="268" text-anchor="middle" font-size="12" font-weight="700" fill="#C77A17" font-family="system-ui">Hermes: kendini yazan ajan</text>
  <text x="130" y="288" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">MEMORY.md, USER.md: ajan yazar</text>
  <text x="130" y="304" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">yeni skill'i ajan yazar</text>
  <text x="130" y="320" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">paralel alt ajanlar</text>

  <rect x="420" y="246" width="220" height="92" rx="10" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.6"/>
  <text x="530" y="268" text-anchor="middle" font-size="12" font-weight="700" fill="#C77A17" font-family="system-ui">OpenClaw: her zaman açık</text>
  <text x="530" y="288" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">kalp atışı: 30 dakikada bir uyanır</text>
  <text x="530" y="304" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">sıkıştırmadan önce diske yazar</text>
  <text x="530" y="320" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">günlük notlarda arama</text>

  <rect x="250" y="148" width="160" height="104" rx="14" fill="#EEF0FF" stroke="#4F46E5" stroke-width="2.2"/>
  <text x="330" y="170" text-anchor="middle" font-size="12.5" font-weight="700" fill="#4F46E5" font-family="system-ui">AYNI MODEL</text>
  <text x="330" y="186" text-anchor="middle" font-size="9" fill="#5D7789" font-family="system-ui">ağırlıklar donmuş, durumsuz</text>
  <line x1="266" y1="198" x2="394" y2="198" stroke="#4F46E5" stroke-width="0.8"/>
  <text x="330" y="214" text-anchor="middle" font-size="10" font-weight="700" fill="#1C3247" font-family="system-ui">ReAct döngüsü</text>
  <text x="330" y="230" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">düşün → eyle → gözle</text>
  <text x="330" y="244" text-anchor="middle" font-size="8.5" fill="#5D7789" font-family="system-ui">dördünde aynı</text>

  <line x1="250" y1="170" x2="226" y2="156" stroke="#5D7789" stroke-width="1.5" marker-end="url(#hk-1a)"/>
  <line x1="410" y1="170" x2="434" y2="156" stroke="#5D7789" stroke-width="1.5" marker-end="url(#hk-1a)"/>
  <line x1="250" y1="230" x2="226" y2="244" stroke="#5D7789" stroke-width="1.5" marker-end="url(#hk-1a)"/>
  <line x1="410" y1="230" x2="434" y2="244" stroke="#5D7789" stroke-width="1.5" marker-end="url(#hk-1a)"/>

  <text x="120" y="186" text-anchor="middle" font-size="9" font-weight="700" fill="#186399" font-family="system-ui">üst sıra: yalnız kodlama çekirdeği</text>
  <text x="120" y="222" text-anchor="middle" font-size="9" font-weight="700" fill="#C77A17" font-family="system-ui">alt sıra: + kişisel asistan katmanı</text>
  <text x="330" y="364" text-anchor="middle" font-size="9.5" font-style="italic" fill="#5D7789" font-family="system-ui">özellikler yazarın incelediği sürümlere aittir (Pi v1.2.0, OpenCode v2.0.29, Hermes 0e427d7, OpenClaw v2026.10.3)</text>
</svg>
```

### 3. Sıkıştırma: uzayan konuşmaya yer açmak
**Sorun:** bir kodlama oturumu dosya okudukça, test koştukça, kod yazdıkça büyür. Bağlam penceresi
(context window) sınırlıdır. Bir noktada yeni bir satır eklemek için eski bir şeyi çıkarmak gerekir.

**Nasıl çalışır:** en kaba yol en eski turları silmektir; ama o zaman ajan işin başında neye karar
verdiğini unutur. Sıkıştırma (compaction) daha akıllı bir yol izler. Harness bağlamın dolma oranını
izler, bir eşiğe gelince konuşmayı ikiye böler:

- **Eski kısım:** bir model çağrısıyla özetlenir; özet, eski turların yerine geçer.
- **Son kuyruk:** en son turlar **olduğu gibi** kalır. Böylece ajan tam o an ne yaptığını kaybetmez.

Kaynak yazıdaki somut örnek Pi: incelenen sürümde konuşma 184 bin token'a ulaşınca sıkıştırma başlıyor,
son yaklaşık 20 bin token aynen korunuyor. Yazar diğer harness'ların eşiklerini de karşılaştırıyor ve
Hermes'in ötekilerden **daha erken** sıkıştırdığını söylüyor. OpenClaw ise sıkıştırmadan hemen önce ayrı
bir adımla önemli bilgiyi diske not alıyor (yazarın deyişiyle "memory flush", yani hafızayı diske dökme),
böylece özetin kaçırdığı şey dosyada kalıyor.

**Ne kaybolur:** özet bir sıkıştırmadır ve sıkıştırma kayıplıdır. Özete girmeyen ayrıntı geri gelmez:
bir hatanın tam metni, denenip vazgeçilen bir yol, kullanıcının bir saat önce söylediği küçük bir kısıt.
Uzun oturumlarda "ajan az önce konuştuğumuz şeyi unuttu" şikâyetinin çoğu buradan çıkar. Gündelik bir
benzetme: toplantı notu. Son on dakikayı kelimesi kelimesine yazarsın, öncesini maddelere dökersin;
maddelere girmeyen bir cümle ertesi gün kimsenin aklında değildir.

**Claude Code karşılığı:** Claude Code da bağlam dolmaya yaklaşınca konuşmayı kendiliğinden özetler
(otomatik sıkıştırma). İstersen `/compact` komutuyla kendin tetiklersin ve yanına neye odaklanacağını
yazabilirsin ("test hatalarını ve açık kararları koru" gibi). Sıkıştırmadan hemen önce çalışan bir
`PreCompact` hook'u da tanımlanabilir; olay tipleri [`harness-mekanigi.md`](harness-mekanigi.md) §4'te.
Pratik sonuç: kaybolmasını istemediğin karar sohbette değil **dosyada** durmalı (plan dosyası, ADR,
`AGENTS.md`). Kök `CLAUDE.md`/`AGENTS.md` sıkıştırmadan sonra diskten yeniden yüklenir; plan dosyası ve
ADR ise diskte olduğu gibi durur ve ajan onları yeniden okuyabilir. Sohbet ise özetlenir.

### 4. Oturum diskte: yalnız-ekleme kayıt ve dallanma
**Sorun:** oturum yalnız bellekte duruyorsa terminali kapattığın an bütün konuşma gider. Eğitim amaçlı
taban ajan tam olarak böyledir.

**Pi'nin yolu:** her tur, diske **JSONL** biçiminde (her satırı ayrı bir JSON nesnesi olan metin dosyası)
yeni bir satır olarak eklenir. Eski satırlar değişmez; yalnız sona ekleme yapılır (append-only). Her
satırın bir kimliği ve bir **ebeveyn işaretçisi** vardır: "ben şu turdan sonra geldim". Bu küçük ayrıntı
büyük bir kapı açar. Konuşmada geriye, örneğin beşinci tura dönüp oradan farklı bir soru sorarsan yeni
satır beşinci turu ebeveyn gösterir. Eski yol silinmez; konuşma bir **ağaca** dönüşür. Git'te eski bir
commit'ten yeni dal açmaya benzer.

**OpenCode'un yolu:** OpenCode önüne bir HTTP sunucusu koyar ve oturumu bir SQLite veritabanında tutar.
Kaynak yazının anlattığı düzende sunucu hiçbir şeyi bellekte tutmaz: her adımın başında oturumun geçmişini
veritabanından çeker, modele tek bir tur yaptırır, ortaya çıkanı yine veritabanına kaydeder. Bu yüzden
adımı hangi istemcinin başlattığı fark etmez; oturum aynı oturumdur. Terminali
kapatırsın, işe web arayüzünden kaldığın yerden devam edersin.

İki yaklaşımın ödünleşimi (trade-off: bir şeyi kazanırken başka bir şeyden vazgeçmek) bir mimar için
tanıdıktır:

| Ölçüt | Dosyada yalnız-ekleme kayıt (Pi) | Sunucu + veritabanı (OpenCode) |
|---|---|---|
| Kurulum | Yok; tek süreç | Çalışan bir sunucu gerekir |
| Birden çok istemci | Zor | Doğal |
| Dallanma | Ebeveyn işaretçisiyle ucuz | Şemaya bağlı |
| Arıza noktası | Disk | Sunucu ve veritabanı |
| Güvenlik yüzeyi | Yerel dosya izinleri | Bir ağ ucu: kim bağlanabilir? |

**Claude Code karşılığı:** Claude Code da oturumları yerel diskte JSONL dosyaları olarak saklar.
`claude --continue` son oturuma, `claude --resume` seçtiğin bir oturuma döner. Konuşmada daha önceki bir
noktaya geri sarmak için geri alma (rewind) özelliği vardır ve devam ettirilen bir oturumu yeni bir kola
ayırmak da mümkündür. Komut ve bayrak adları sürümle değişebilir; kullanmadan önce `claude --help` ile
doğrula. Bir uyarı: oturum dosyaları okuduğun her dosyanın ve komut çıktısının kopyasını taşır. Sır içeren
bir dosyayı ajana okuttuysan o sır artık oturum kaydında da durur.

### 5. Çalışırken araya girmek: yönlendirme mesajı ve ardıl mesaj
**Sorun:** ajana uzun bir iş verdin, çalışırken bir şeyi unuttuğunu fark ettin. İki kötü seçenek var:
ajanı durdurup baştan anlatmak ya da bitmesini bekleyip yanlış yöne giden işi düzeltmek.

**Pi'nin çözümü** mesajları iki kuyruğa ayırmaktır:

- **Yönlendirme mesajı (steering):** ajan çalışırken gelir ve **bir sonraki model çağrısına** girer.
  Pi'de araçlar bitip sonuçlar modele dönerken, o arada yazdığın not da aynı pakete konur. Böylece bir
  sonraki çağrıda model hem araç sonucunu hem senin düzeltmeni birlikte okur.
- **Ardıl mesaj (follow-up):** ajan duracağı ana kadar sırada bekler. Ajan "bitti" dediğinde kuyruğa
  bakılır; mesaj varsa yeni bir tur başlar.

Kaynak yazı, bu ayrımın Pi'nin döngü kodunda yalnız birkaç satır tuttuğunu gösteriyor. İki ayrı kuyruk
var: yönlendirme kuyruğuna iç döngünün her turunda bakılır, ardıl mesaj kuyruğuna ise ajan durmak
üzereyken. İnce nokta zamanlamadır. Yönlendirme mesajı yarım
kalmış bir işin ortasına girer; bu yüzden "testleri de güncelle" gibi **aynı işin kapsamını** düzelten
notlar için uygundur. "Bitince README'yi de düzelt" gibi **ayrı bir iş** ardıl mesaj olmalıdır; araya
girerse ajan iki işi birbirine karıştırabilir.

**Claude Code karşılığı:** Claude Code'da ajan çalışırken yazıp Enter'a bastığın mesaj sıraya alınır.
Araçlar çalışıyorsa, onlar biter bitmez aynı tur içinde modele verilir; bu Pi'nin yönlendirme mesajının
karşılığıdır. Sıraya aldığın eğik çizgi komutları (`/` ile başlayanlar) ise tur bitince çalışır. Rotayı hemen kesmek istersen `Esc` ile
durdurup yeni talimat verirsin. Bu davranışı kendi kullanımında bir kez dene: uzun bir iş başlat,
araya kısa bir not yaz, notun hangi adımda dikkate alındığına bak (programın "çıktıyı gözle" ilkesi).

## Diyagram 2: Çalışırken araya giren iki tür mesaj
Yatay eksen ajanın tek bir çalışmasıdır. Yönlendirme mesajı bir sonraki model çağrısına girer; ardıl
mesaj ajan durana kadar sırada bekler.

```svg
<svg viewBox="0 0 660 330" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Çalışırken araya giren iki tür mesaj. Ajanın tek bir çalışması soldan sağa ilerler: model çağrısı, paralel araçlar, araç sonuçları modele dönmeden önceki ekleme noktası, ikinci model çağrısı, ajanın durması. Kullanıcının yazdığı yönlendirme mesajı, örneğin testleri de güncelle, ekleme noktasında araç sonuçlarıyla birlikte bir sonraki model çağrısına girer ve aynı işin rotasını düzeltir. Ardıl mesaj, örneğin bitince README'yi düzelt, kuyrukta bekler, ajan durduğunda yeni bir tur başlatır. Aynı işi düzelten not yönlendirme mesajı, ayrı iş ardıl mesaj olmalıdır">
  <defs>
    <marker id="hk-2a" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#5D7789"/></marker>
    <marker id="hk-2b" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#25804C"/></marker>
    <marker id="hk-2c" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#C77A17"/></marker>
  </defs>
  <text x="330" y="24" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">Çalışırken araya giren iki tür mesaj</text>
  <text x="330" y="44" text-anchor="middle" font-size="11" fill="#5D7789" font-family="system-ui">yönlendirme mesajı bir sonraki çağrıya girer · ardıl mesaj ajan durana kadar bekler</text>

  <text x="20" y="74" font-size="10" font-weight="700" fill="#4F46E5" font-family="system-ui">AJANIN ÇALIŞMASI</text>
  <rect x="20" y="84" width="100" height="46" rx="8" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.5"/>
  <text x="70" y="104" text-anchor="middle" font-size="10" font-weight="700" fill="#4F46E5" font-family="system-ui">model</text>
  <text x="70" y="119" text-anchor="middle" font-size="9" fill="#1C3247" font-family="system-ui">çağrısı 1</text>
  <line x1="122" y1="107" x2="142" y2="107" stroke="#5D7789" stroke-width="1.5" marker-end="url(#hk-2a)"/>

  <rect x="146" y="84" width="110" height="46" rx="8" fill="#FFFFFF" stroke="#5D7789" stroke-width="1.3"/>
  <text x="201" y="104" text-anchor="middle" font-size="10" font-weight="700" fill="#1C3247" font-family="system-ui">araçlar</text>
  <text x="201" y="119" text-anchor="middle" font-size="9" fill="#5D7789" font-family="system-ui">paralel çalışır</text>
  <line x1="258" y1="107" x2="278" y2="107" stroke="#5D7789" stroke-width="1.5" marker-end="url(#hk-2a)"/>

  <rect x="282" y="84" width="110" height="46" rx="8" fill="#E9F4EE" stroke="#25804C" stroke-width="2"/>
  <text x="337" y="104" text-anchor="middle" font-size="10" font-weight="700" fill="#25804C" font-family="system-ui">ekleme noktası</text>
  <text x="337" y="119" text-anchor="middle" font-size="9" fill="#1C3247" font-family="system-ui">sonuç + bekleyen not</text>
  <line x1="394" y1="107" x2="414" y2="107" stroke="#5D7789" stroke-width="1.5" marker-end="url(#hk-2a)"/>

  <rect x="418" y="84" width="100" height="46" rx="8" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.5"/>
  <text x="468" y="104" text-anchor="middle" font-size="10" font-weight="700" fill="#4F46E5" font-family="system-ui">model</text>
  <text x="468" y="119" text-anchor="middle" font-size="9" fill="#1C3247" font-family="system-ui">çağrısı 2</text>
  <line x1="520" y1="107" x2="540" y2="107" stroke="#5D7789" stroke-width="1.5" marker-end="url(#hk-2a)"/>

  <rect x="544" y="84" width="96" height="46" rx="8" fill="#F4E4E1" stroke="#B3402F" stroke-width="1.5"/>
  <text x="592" y="104" text-anchor="middle" font-size="10" font-weight="700" fill="#B3402F" font-family="system-ui">ajan durur</text>
  <text x="592" y="119" text-anchor="middle" font-size="9" fill="#1C3247" font-family="system-ui">"bitti"</text>

  <rect x="200" y="176" width="200" height="50" rx="10" fill="#E9F4EE" stroke="#25804C" stroke-width="1.6"/>
  <text x="300" y="196" text-anchor="middle" font-size="10.5" font-weight="700" fill="#25804C" font-family="system-ui">YÖNLENDİRME (steering)</text>
  <text x="300" y="214" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">"testleri de güncelle"</text>
  <line x1="320" y1="174" x2="333" y2="134" stroke="#25804C" stroke-width="1.6" marker-end="url(#hk-2b)"/>
  <text x="300" y="242" text-anchor="middle" font-size="9" fill="#25804C" font-family="system-ui">aynı işin rotasını düzeltir</text>

  <rect x="440" y="176" width="200" height="50" rx="10" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.6"/>
  <text x="540" y="196" text-anchor="middle" font-size="10.5" font-weight="700" fill="#C77A17" font-family="system-ui">ARDIL MESAJ (follow-up)</text>
  <text x="540" y="214" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">"bitince README'yi düzelt"</text>
  <line x1="592" y1="174" x2="592" y2="134" stroke="#C77A17" stroke-width="1.6" stroke-dasharray="5 3" marker-end="url(#hk-2c)"/>
  <text x="540" y="242" text-anchor="middle" font-size="9" fill="#C77A17" font-family="system-ui">kuyrukta bekler, durunca yeni tur açar</text>

  <text x="20" y="196" font-size="10" font-weight="700" fill="#1C3247" font-family="system-ui">KULLANICI</text>
  <text x="20" y="212" font-size="9" fill="#5D7789" font-family="system-ui">ajan çalışırken</text>
  <text x="20" y="226" font-size="9" fill="#5D7789" font-family="system-ui">yazar</text>

  <rect x="20" y="262" width="620" height="44" rx="8" fill="#F7F9FB" stroke="#C9D3DC" stroke-width="1"/>
  <text x="330" y="281" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">Kural: aynı işin kapsamını düzelten not yönlendirme mesajı olur; ayrı bir iş ardıl mesaj olur.</text>
  <text x="330" y="297" text-anchor="middle" font-size="9" fill="#5D7789" font-family="system-ui">Ayrı iş araya girerse ajan iki işi karıştırabilir.</text>
</svg>
```

### 6. Büyük araç çıktısı diske, düzenleme cerrahi
**Sorun 1: dev araç çıktısı.** Bir test koşusu on binlerce satır günlük (log) üretebilir. Hepsini
bağlama koymak pencereyi tek hamlede doldurur.

**Pi'nin yolu:** çıktının tamamı yerel bir dosyaya yazılır; modele yalnız **son 2.000 satır ve dosyanın
yolu** verilir. Kaynak yazının örneğinde 15 bin satırlık bir pytest çıktısı bu yolla işleniyor. Mantık
basit: test hatası çoğunlukla çıktının sonundadır. Model sonu okur; daha fazlası gerekirse dosyayı
kendisi arar. Yazar bunu "Agentic RAG" diye adlandırıyor: modelin ihtiyaç duyduğu parçayı kendi araçlarıyla
bulup getirmesi. Bu bir **harness düzeneğidir**: model istemez, harness her seferinde uygular.

**Sorun 2: tek satır için bütün dosya.** Ajanın elinde yalnız "dosyayı baştan yaz" aracı varsa tek satırlık
düzeltme için bütün dosyayı yeniden üretir. Bu hem token harcar hem de dokunulmaması gereken satırları
bozma riski taşır.

**Pi'nin yolu:** hedefli bir `edit` aracı. Model yalnız değişecek parçayı ve yerini verir. Kaynak yazıya
göre bu üç düzenek (sıkıştırma, hedefli düzenleme, çıktı kırpma) dört üretim harness'ında da var; artık
temel beklenti sayılabilir.

**Claude Code karşılığı:** Claude Code'da da iki ayrı araç var: `Write` dosyayı baştan yazar, `Edit` tam
eşleşen bir metin parçasını değiştirir. Başarılı bir `Bash` komutunun çıktısı yaklaşık 30 bin karakteri
aşarsa bir dosyaya yazılır; modele dosyanın yolu ve çıktının **başından** en fazla 2 bin karakterlik bir
önizleme verilir. Fark dikkat çekici: Pi modele çıktının **sonunu** verir, Claude Code **başını**. Hata
çıktının sonundaysa Claude Code'da modelin dosyada araması gerekir. Kendi işin için
çıkan pratik ders şu: ajana "bütün çıktıyı göster" demek yerine "çıktıyı dosyaya yaz, sonra hatayı ara" demek
bağlamı korur.

## Diyagram 3: Bağlam bütçesi: sıkıştırma ve diske alma
Üstte sıkıştırmadan önceki ve sonraki bağlam, altta büyük araç çıktısının modele nasıl verildiği. Sayılar
Pi'nin incelenen sürümünden örnektir; başka sürümde farklı olabilir.

```svg
<svg viewBox="0 0 660 370" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Bağlam bütçesi iki düzenekle korunur. Birinci düzenek sıkıştırmadır: önce bağlam sistem talimatı ve araç tanımları, eski turlar ve son turlardan oluşur ve eşiğe dayanmıştır; sıkıştırmadan sonra eski turların yerine kısa bir özet geçer, son turlar aynen kalır, boş yer açılır; özete girmeyen ayrıntı geri gelmez. Pi örneğinde eşik 184 bin token, aynen korunan son kısım yaklaşık 20 bin token. İkinci düzenek büyük araç çıktısını diske almaktır: 15 bin satırlık test çıktısının tamamı diske yazılır, modele yalnız son 2 bin satır ve dosya yolu verilir, model gerekirse dosyada arar">
  <defs>
    <marker id="hk-3a" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#5D7789"/></marker>
  </defs>
  <text x="330" y="24" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">Bağlam bütçesi: sıkıştırma ve diske alma</text>

  <text x="20" y="56" font-size="11" font-weight="700" fill="#1C3247" font-family="system-ui">Önce: pencere eşiğe dayandı</text>
  <rect x="20" y="64" width="90" height="34" fill="#E5E9ED" stroke="#5D7789" stroke-width="1"/>
  <text x="65" y="85" text-anchor="middle" font-size="9" fill="#1C3247" font-family="system-ui">talimat + araçlar</text>
  <rect x="110" y="64" width="330" height="34" fill="#FBF0DE" stroke="#C77A17" stroke-width="1"/>
  <text x="275" y="85" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">eski turlar (1 ... 25)</text>
  <rect x="440" y="64" width="130" height="34" fill="#EAF1F7" stroke="#186399" stroke-width="1.4"/>
  <text x="505" y="85" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">son turlar (26, 27)</text>
  <line x1="580" y1="58" x2="580" y2="104" stroke="#B3402F" stroke-width="2" stroke-dasharray="4 3"/>
  <text x="586" y="78" font-size="9" font-weight="700" fill="#B3402F" font-family="system-ui">eşik</text>
  <text x="586" y="92" font-size="8.5" fill="#B3402F" font-family="system-ui">(Pi: 184k)</text>

  <line x1="275" y1="102" x2="160" y2="138" stroke="#5D7789" stroke-width="1.5" marker-end="url(#hk-3a)"/>
  <text x="250" y="126" font-size="9" fill="#5D7789" font-family="system-ui">model özetler</text>
  <line x1="505" y1="102" x2="505" y2="138" stroke="#5D7789" stroke-width="1.5" marker-end="url(#hk-3a)"/>
  <text x="512" y="126" font-size="9" fill="#5D7789" font-family="system-ui">aynen kalır (Pi: ~20k)</text>

  <text x="20" y="134" font-size="11" font-weight="700" fill="#1C3247" font-family="system-ui">Sonra</text>
  <rect x="20" y="142" width="90" height="34" fill="#E5E9ED" stroke="#5D7789" stroke-width="1"/>
  <text x="65" y="163" text-anchor="middle" font-size="9" fill="#1C3247" font-family="system-ui">talimat + araçlar</text>
  <rect x="110" y="142" width="90" height="34" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.4"/>
  <text x="155" y="163" text-anchor="middle" font-size="10" font-weight="700" fill="#C77A17" font-family="system-ui">özet</text>
  <rect x="200" y="142" width="240" height="34" fill="#FFFFFF" stroke="#5D7789" stroke-width="1" stroke-dasharray="4 3"/>
  <text x="320" y="163" text-anchor="middle" font-size="10" fill="#25804C" font-family="system-ui">boş yer: iş devam eder</text>
  <rect x="440" y="142" width="130" height="34" fill="#EAF1F7" stroke="#186399" stroke-width="1.4"/>
  <text x="505" y="163" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">son turlar (26, 27)</text>
  <text x="20" y="198" font-size="9.5" font-style="italic" fill="#B3402F" font-family="system-ui">kayıp: özete girmeyen ayrıntı (tam hata metni, vazgeçilen yol, küçük bir kısıt) geri gelmez</text>

  <line x1="20" y1="214" x2="640" y2="214" stroke="#C9D3DC" stroke-width="1"/>

  <rect x="20" y="232" width="170" height="62" rx="10" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.6"/>
  <text x="105" y="254" text-anchor="middle" font-size="11" font-weight="700" fill="#4F46E5" font-family="system-ui">Araç: test koşusu</text>
  <text x="105" y="272" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">15.000 satır çıktı</text>

  <line x1="192" y1="252" x2="250" y2="244" stroke="#5D7789" stroke-width="1.5" marker-end="url(#hk-3a)"/>
  <line x1="192" y1="276" x2="250" y2="300" stroke="#5D7789" stroke-width="1.5" marker-end="url(#hk-3a)"/>

  <rect x="254" y="224" width="186" height="40" rx="8" fill="#E5E9ED" stroke="#5D7789" stroke-width="1.2"/>
  <text x="347" y="242" text-anchor="middle" font-size="10" font-weight="700" fill="#1C3247" font-family="system-ui">DİSK: çıktının tamamı</text>
  <text x="347" y="256" text-anchor="middle" font-size="9" fill="#5D7789" font-family="system-ui">dosya yolu: test.log</text>

  <rect x="254" y="282" width="186" height="40" rx="8" fill="#EAF1F7" stroke="#186399" stroke-width="1.4"/>
  <text x="347" y="300" text-anchor="middle" font-size="10" font-weight="700" fill="#186399" font-family="system-ui">BAĞLAM: son 2.000 satır</text>
  <text x="347" y="314" text-anchor="middle" font-size="9" fill="#5D7789" font-family="system-ui">+ dosyanın yolu</text>

  <line x1="442" y1="302" x2="486" y2="282" stroke="#5D7789" stroke-width="1.5" marker-end="url(#hk-3a)"/>
  <rect x="490" y="240" width="150" height="70" rx="10" fill="#E9F4EE" stroke="#25804C" stroke-width="1.6"/>
  <text x="565" y="262" text-anchor="middle" font-size="11" font-weight="700" fill="#25804C" font-family="system-ui">Model</text>
  <text x="565" y="280" text-anchor="middle" font-size="9" fill="#1C3247" font-family="system-ui">hata çoğunlukla sondadır</text>
  <text x="565" y="295" text-anchor="middle" font-size="9" fill="#1C3247" font-family="system-ui">gerekirse dosyada arar</text>
  <path d="M565,240 L565,232 L444,236" fill="none" stroke="#25804C" stroke-width="1.3" stroke-dasharray="4 3" marker-end="url(#hk-3a)"/>

  <text x="330" y="350" text-anchor="middle" font-size="9.5" font-style="italic" fill="#5D7789" font-family="system-ui">ikisi de harness kararıdır: model istemez, harness her seferinde uygular</text>
</svg>
```

### 7. Plan modu: ayrı bir mimari değil, tek bir izin kuralı
Kaynak yazının en öğretici gözlemlerinden biri OpenCode'un plan modu. Yazar karmaşık bir planlama
mimarisi beklediğini, bulduğunun ise çok daha sade olduğunu anlatıyor. Döngü aynı kalıyor. Plan moduna
geçince harness **düzenleme aracını** yalnız tek bir dosyada çalışacak şekilde kısıtlıyor: plan dosyası
(`plan.md`). Ajan başka hiçbir dosyayı değiştiremediği için yapabileceği tek iş araştırmak ve plan
yazmak oluyor. Yapım moduna (build mode) dönünce kısıt kalkıyor.

Mimar için ders şu: bir "mod" çoğu zaman yeni bir bileşen değil, **mevcut bir yeteneğin izin
sınırıdır**. Aynı fikir başka yerde de işe yarar. "İnceleme ajanı", düzenleme araçları kapatılmış sıradan
bir ajandır. "Salt-okunur keşif" de yazma yetkisi alınmış sıradan bir ajandır.

**Claude Code karşılığı:** Claude Code'da plan modu bir **izin kipi** (permission mode) olarak
tanımlıdır ve `shift+tab` ile açılır (programdaki dersi: Hafta 3, Gün 2). Bu kipte ajan kaynak kodu
değiştirmez; okur, keşif komutları çalıştırır, bir plan yazar ve sen onaylayınca uygulamaya geçer.
OpenCode'un `plan.md` hilesine benzer biçimde, değişen şey döngü değil izin tablosudur. Bu yüzden plan
modu bir **guide**'dan (modele yalnız metin olarak verilen, atlanabilir talimat) güçlüdür: "önce plan yap" cümlesini model atlayabilir,
düzenleme aracının kapalı olmasını atlayamaz (guide/sensor ayrımı: [`harness-mekanigi.md`](harness-mekanigi.md) §5).

**Kısa not: Code Mode ve CodeAct.** Basit bir harness'ta model her turda bir araç çağırır ve sonucunu
bekler; beş araçlık bir zincir beş tur sürer. OpenCode'un "Code Mode" dediği kipte model bu zinciri kısa
bir betik (script) olarak yazar; harness betiği çalıştırır, model yalnız sonucu görür. Bu, CodeAct adlı
genel desenin bir örneğidir: model araç çağrılarını yürütülebilir kodla düzenler. Kazanç: daha az tur,
ara sonuçlar bağlamı doldurmaz. Bedel: model artık kod çalıştırıyor, yani güvenlik sınırı ajan
sandbox'ına (yalıtılmış çalışma ortamı) kayar; bkz. [`ajan-sandbox-izolasyonu.md`](ajan-sandbox-izolasyonu.md).
Claude Code'da ajan zaten `bash` ile betik yazıp çalıştırabildiği için benzer bir etkiyi elle elde edersin;
ama bu otomatik bir kip değil, ajanın tercihidir.

### 8. Hafıza dosyalarını kim yazıyor?
Kaynak yazı hafızada önemli bir ayrım yapıyor. Kodlama ajanı için çoğunlukla bir `AGENTS.md` yeter:
insanın yazdığı, ajanın okuduğu durağan bir talimat dosyası. Kişisel asistan ise kullanıcının
tercihlerini **öğrenmek** zorunda; bunun için Hermes iki dosyayı **ajanın kendisine** yazdırıyor:

- **`MEMORY.md`:** ajanın çalışırken öğrendiği teknik şeyler: projenin düzeni, bir aracın beklenmedik
  davranışı, bir dahaki sefere işine yarayacak bir ders.
- **`USER.md`:** kişiye dair notlar: nasıl çalışmayı sevdiği, hangi aracı tercih ettiği, nasıl bir dille
  konuşulmak istediği.

Bölmenin faydası: proje bilgisi ile kişi bilgisi karışmaz. OpenClaw da benzer bir `MEMORY.md` tutuyor ve
uzun süren oturumlarda günlük notları diske yazıp gerektiğinde bu notlarda arama yapıyor.

**Riskler.** Ajanın kendi yazdığı hafıza güçlüdür ama iki yeni arıza türü getirir:

- **Hafıza zehirlenmesi (memory poisoning):** ajanın okuduğu bir web sayfasına ya da dosyaya gizlenmiş
  bir talimat, hafıza dosyasına "kalıcı gerçek" olarak yazılabilir. O satır artık her oturumda bağlama
  girer. Tek bir prompt enjeksiyonu (prompt injection: modelin okuduğu metne gizlenmiş talimat) kalıcı
  bir arka kapıya dönüşür. Programdaki karşılığı: [`ajan-mimarisi-desenleri.md`](ajan-mimarisi-desenleri.md)
  §6.4 ve [`llm-uygulama-guvenligi.md`](llm-uygulama-guvenligi.md).
- **Sapma (drift):** ajan bir kez yanlış genelleme yaptığında ("bu projede testler yok") o cümle
  düzeltilmeden kalır ve her oturumda yanlış davranışı besler. Hafıza dosyası büyüdükçe kimse tamamını
  okumaz.

**Programdaki ilkeyle bağ.** Hafta 2'nin tezi şuydu: depo bilginin **kayıt sistemidir** (system of
record); bilgi depoda, sürümlü ve incelenmiş hâlde durur ([`hafta02-repo-bilgi-sistemi.md`](hafta02-repo-bilgi-sistemi.md)).
Ajanın yazdığı hafıza bu ilkeyle gerilim içindedir: kimsenin incelemediği, commit'lenmeyen, kaynağı belli
olmayan bir bilgi deposu. Sağlıklı bir kural şu olabilir: ajanın hafızası **not defteri**dir, karar
kaynağı değildir. Kalıcı olması gereken bir bilgi (bir mimari karar, bir komut, bir yasak) ajanın
hafızasından alınıp insan incelemesinden geçerek `AGENTS.md`'ye ya da bir ADR'ye taşınır.

**Claude Code karşılığı:** `CLAUDE.md` (bu depoda `AGENTS.md`'ye bağlı) insanın yazdığı durağan
talimattır. Claude Code'da da ajanın kendi yazdığı bir otomatik hafıza (auto memory) vardır ve yerel
oturumlarda varsayılan olarak açıktır: proje başına `~/.claude/projects/<proje>/memory/` klasörü, içinde
bir `MEMORY.md` dizini ve not dosyaları. Notların bir türü kullanıcıya dairdir (Hermes'in `USER.md`'sine
benzer). `/memory` ile görür, açar ya da kapatırsın. Bu hafıza da yukarıdaki iki riski taşır.
Bu hafızadaki satırları ara ara oku; doğru olanı depoya taşı, yanlış olanı sil.

### 9. Ajanın kendi yazdığı skill'ler ve alt ajanla bağlam sıkıştırma
**Kendi yazdığı skill.** Hermes bir adım daha ileri gidiyor: tekrar eden bir **yöntemi** de öğreniyor.
Kaynak yazıya göre bir oturum 10'dan fazla araç çağrısı yaptığında, cevap kullanıcıya gittikten sonra arka
planda bir inceleme ajanı çalışıyor. Bu ajan oturumun bütün kaydını okuyor ve "bu iş bir kalıba dönüştürülebilir mi?"
diye soruyor; örneğin on adımda yapılan iş üç adımda yapılabilirdi. Cevap evetse yeni bir `SKILL.md`
yazıyor ya da var olanı güncelliyor. Skill'lerin yüklenişi Claude Code'dakine benzer: başlangıçta yalnız
kısa ad ve açıklama bağlamdadır, tam metin gerektiğinde açılır (kademeli açma, progressive disclosure;
mekaniği [`harness-mekanigi.md`](harness-mekanigi.md) §2). Yazar bu fikri iki araştırma çalışmasına
bağlıyor: büyüyen bir beceri kütüphanesi kuran Voyager ve ajanın kendi davranışı üzerine düşündüğü
Reflexion.

**Riskleri** hafızadakilerle aynı ailedendir, ama daha keskindir. Skill bir **prosedürdür**; yanlış bir
skill yanlış bir bilgiden daha çok iş bozar, çünkü ajan ona güvenip adım adım uygular. Kendini yazan bir
skill kütüphanesinde şu sorular cevapsız kalırsa sorun büyür: Skill'i kim inceledi? İşe yaradığı nasıl
ölçüldü? Eski hâline nasıl dönülür? [`harness-mekanigi.md`](harness-mekanigi.md) §2.1'deki "skill'i
ölçmek = eşleştirilmiş koşu" yöntemi burada da geçerlidir.

**Alt ajan bir sıkıştırma aracıdır.** Sıkıştırma (§3) konuşmayı **sonradan** küçültür. Alt ajan ise
gürültünün ana bağlama **hiç girmemesini** sağlar. Kaynak yazıdaki OpenCode örneğinde okuma türü işler
(dosya okuma, metin arama, dosya adı arama) bir alt ajana verilir; alt ajan kendi penceresinde yaklaşık
40 bin token harcayıp 25 dosya gezer, ana ajana yaklaşık 200 token'lık bir özet döner. Hermes alt
ajanları **paralel** çalıştırır: her biri bir dosyaya ya da klasöre odaklanır, özetler ana ajanda
birleşir.

**Claude Code karşılığı:** Claude Code'da skill'ler kendiliğinden yazılmaz; yeni bir skill'i sen
istersin ya da yazarsın, yani inceleme senin elindedir. Alt ajanlar ise aynı mantıkla çalışır; salt-okunur
keşif için hazır bir alt ajan tipi de bulunur. Mekaniği ve "alt ajan mı, worktree (aynı deponun ayrı bir çalışma kopyası) mı" kararı
[`harness-mekanigi.md`](harness-mekanigi.md) §3 ve §3.1'de.

### 10. Kendiliğinden uyanmak ve ilk turun bedeli
**Kalp atışı (heartbeat).** Kodlama ajanları sen yazınca çalışır. Her zaman açık bir asistan ise
kendiliğinden uyanmalıdır. Kaynak yazıya göre OpenClaw ajanı **30 dakikada bir** uyandırır ve
`HEARTBEAT.md` dosyasındaki kurallara göre "yapmam gereken bir şey var mı?" diye sorar. Bir şey yoksa
sessiz kalır; varsa (örneğin önemli bir e-posta geldiyse) kullanıcıya haber verir. Belirli saatte belirli işi
yapan klasik zamanlanmış görevler (cron, her sabah 08.00'de özet gibi) bunun yanında ayrıca durur.

Mimar gözüyle kalp atışı tanıdık bir desendir: **yoklama** (polling). Bedelleri de tanıdıktır: her uyanış
bir model çağrısıdır, yani para; sessiz kalması gereken bir ajan yanlış alarm üretebilir; ve iki kopya
aynı anda uyanırsa aynı iş iki kez yapılır. Bu sonuncusu, birden çok sunucuda çalışan zamanlanmış
görevlerdeki bilinen sorunun aynısıdır.

**Claude Code karşılığı:** Claude Code bir kodlama ajanıdır; OpenClaw gibi sürekli açık bir kalp atışı
yoktur. Yine de zamanlama yolları vardır: oturum içinde `/loop` (aralık verilmezse bir sonraki uyanışı
Claude kendisi seçer), makinende çalışan masaüstü zamanlanmış görevleri ve makinen kapalıyken bulutta
cron'la başlayan zamanlanmış görevler. İşletim sisteminin zamanlayıcısı ile `claude -p` (etkileşimsiz
kip) de bir seçenektir. Hangisi olursa olsun yukarıdaki üç bedel geçerlidir.

**İlk turun bedeli.** Kaynak yazının karşılaştırma bölümündeki bir gözlem doğrudan cüzdanını ilgilendirir:
sen tek kelime yazmadan önce her harness bağlam penceresinin bir kısmını doldurmuş olur. Sistem talimatı,
çalışma alanı dosyaları ve **araç şemaları** (her aracın adını, açıklamasını, parametrelerini anlatan
tanım) daha ilk turda bağlamdadır. Yazara göre Hermes ile OpenClaw bu ilk turda neredeyse aynı miktarda
token harcıyor ama farklı sebeplerle: Hermes'te ağırlık 21 varsayılan aracın şemalarında, OpenClaw ise
varsayılanda yalnız 7 temel araç açıp ağırlığı çalışma alanı dosyalarına (`SOUL.md`, `MEMORY.md`,
kurallar) veriyor.

Bu sayı neden önemli? Her istek bu sabit yükle başlar. Yük büyükse hem her çağrı pahalanır hem de asıl
işe kalan yer azalır; sıkıştırma da daha erken gelir. Harness'ları karşılaştırırken "kaç aracı var"
yerine "ilk turda kaç token yakıyor ve neye yakıyor" diye sormak daha dürüst bir ölçüdür.

**Claude Code karşılığı:** `/context` komutu o anki bağlamın nereye harcandığını gösterir: sistem
talimatı, araçlar, MCP (ajana dış araç bağlayan protokol) sunucularının araç şemaları, `CLAUDE.md` ve kural dosyaları, konuşma. Her eklediğin
MCP sunucusu ve her "daima yüklenen" kural dosyası bu ilk tur yükünü büyütür. Maliyet tarafı:
[`finops-ai-tokenomics.md`](finops-ai-tokenomics.md).

### 11. Kendi harness'ını seçerken ve değerlendirirken sorulacak sorular
Kaynak yazının karşılaştırma bölümü de bir seçim tablosuyla kapanıyor ve seçimin "ne aradığına bağlı"
olduğunu söylüyor. Aşağıdaki
liste bizim: bir yazılım mimarının bir harness'ı ekibe almadan önce, ya da kullandığı harness'ı denetlerken
sorabileceği sorular. Her sorunun yanında hangi bölümle ilgili olduğu yazıyor.

**Bağlam ve maliyet**
- [ ] İlk turda, ben tek kelime yazmadan, bağlamın ne kadarı dolu ve neyle dolu? Bunu görebiliyor muyum? (§10)
- [ ] Sıkıştırma eşiği nerede, ayarlanabilir mi? Son kuyrukta ne kadar konuşma aynen kalıyor? (§3)
- [ ] Sıkıştırmadan önce önemli bilgi bir dosyaya yazılıyor mu, yoksa yalnız özete mi güveniliyor? (§3)
- [ ] Büyük araç çıktısı bağlama mı dökülüyor, diske mi alınıyor? (§6)
- [ ] Hedefli düzenleme aracı var mı, yoksa her değişiklik dosyanın tamamını mı yeniden yazıyor? (§6)

**Oturum ve süreklilik**
- [ ] Oturum nerede saklanıyor (bellek, dosya, veritabanı)? Terminal kapanınca ne oluyor? (§4)
- [ ] Önceki bir noktaya dönüp yeni bir kol açabiliyor muyum? (§4)
- [ ] Oturum kaydı okunan dosyaların kopyasını taşıyor mu? Bu kayıtlar nerede, kim okuyabilir? (§4)
- [ ] Sunucu varsa hangi adrese bağlanıyor ve kimlik doğrulaması var mı? (§4)

**Kontrol ve güvenlik**
- [ ] Çalışırken araya girebiliyor muyum? Mesajım bir sonraki çağrıya mı giriyor, sıraya mı alınıyor? (§5)
- [ ] Plan modu ve benzeri kipler gerçek bir **izin kısıtı** mı, yoksa yalnız bir prompt cümlesi mi? (§7)
- [ ] Model kod yazıp çalıştırabiliyorsa bu hangi sandbox'ta oluyor? (§7)

**Hafıza ve öğrenme**
- [ ] Hafıza dosyalarını kim yazıyor: insan mı, ajan mı? Ajan yazıyorsa ben bu dosyaları görebiliyor ve
      düzeltebiliyor muyum? (§8)
- [ ] Ajanın yazdığı bilgi depoya (kayıt sistemine) nasıl ve kimin onayıyla taşınıyor? (§8)
- [ ] Ajan kendi skill'ini yazıyorsa bu skill inceleniyor mu, ölçülüyor mu, geri alınabiliyor mu? (§9)
- [ ] Okuma ağırlıklı işler alt ajana devredilebiliyor mu? (§9)

**Zamanlama**
- [ ] Ajan kendiliğinden uyanıyor mu? Uyanıyorsa sıklığı, maliyeti ve "iki kopya aynı anda uyanırsa"
      durumu nasıl yönetiliyor? (§10)

**Kanıt**
- [ ] Bu soruların cevabını belgeden mi aldım, yoksa kendi deneme oturumumda gözlemledim mi? Sürüm
      numarasını not ettim mi? (§12)

### 12. ⚠️ ZORUNLU ŞERH: sabitlenmiş sürümler, kaynak okuması ve kitap tanıtımı
Bu metni okurken üç şeyi aklında tut:

- **Sayılar belirli sürümlere bağlıdır ve değişecektir.** 184 bin token eşiği, 20 bin token'lık aynen
  korunan kuyruk, 2.000 satırlık kırpma, 10 araç çağrısı sonrası inceleme, 30 dakikalık kalp atışı, 21 ve
  7 araçlık şemalar: hepsi yazarın sabitlediği sürümlerde geçerlidir (Pi v1.2.0, OpenCode v2.0.29, Hermes
  `0e427d7`, OpenClaw v2026.10.3). Yazar da bu projelerin hızlı değiştiğini, bu yüzden bir anlık görüntü
  seçtiğini söylüyor. Sayıları ezberleme; **mekanizmayı** öğren, sayıyı kullanacağın sürümde kendin bak.
- **Açık kaynak harness'lar hakkındaki bilgiler yazarın kaynak kodu okumasından gelir.** Bu, belgeden
  alıntıdan daha güçlü bir kanıttır, ama yine de bir kişinin okumasıdır ve görsellerde verilen bazı
  ayrıntıları bağımsız olarak doğrulamadık. Bir mekanizmaya dayanarak karar vereceksen ilgili sürümün
  kodunda ya da belgesinde doğrula.
- **Yazar bir kitabın ortak yazarıdır ve yazı o kitabı tanıtır.** Eğitim amaçlı taban ajan o kitap için
  yazılmıştır; yazının sonu da kitaba yönlendirir. Bu, anlatılan mekaniği geçersiz kılmaz, ama yazının
  hangi örneği neden seçtiğini okurken bunu bil. "Harness'ın etkisi model kadar, belki daha büyük" iddiası
  da bir ölçüm değil, yazarın görüşüdür. Yazının altındaki bir okur yorumu tam tersini savunan bir
  araştırmaya işaret ediyor; o araştırmayı da biz doğrulamadık. Doğru tutum: iki tarafı da hipotez say,
  kendi işinde aynı modeli iki harness'ta aynı görevle dene ([`ai-verimlilik-olcumu.md`](ai-verimlilik-olcumu.md)).
- **Claude Code karşılıkları bu metnin kendi eşlemesidir,** kaynak yazıda geçmez. Claude Code'un komut ve
  özellik adları sürümle değişir; kullanmadan önce güncel belgeye ve `/help` çıktısına bak.

### 13. Bu projedeki bağ
Bu metindeki düzeneklerin çoğu bu depoda çalışırken somut bir karşılık bulur:

- **`AGENTS.md` bir harita, hafıza değil.** Depo kökündeki `AGENTS.md` (Claude Code onu `CLAUDE.md`
  adıyla okur) insanın yazdığı, sürümlü, incelenen bir dosyadır; kendini "içindekiler tablosu, ansiklopedi
  değil" diye tanımlar. §8'deki ayrımın "durağan, insan yazar" tarafındadır. Ajanın oturumda öğrendiği bir
  şey kalıcı olacaksa yeri burası ya da bir ADR'dir (`docs/adr/`).
- **Sıkıştırmaya dayanıklı çalışma.** Uzun işler `docs/exec-plans/` altındaki plan dosyalarıyla yürür.
  Konuşma otomatik sıkıştırmayla özetlense bile plan dosyası diskte olduğu gibi durur ve ajan onu yeniden
  okuyabilir; kök `AGENTS.md` (`CLAUDE.md`) ise sıkıştırmadan sonra diskten yeniden yüklenir (§3).
- **Plan modu bir izin kipi.** Programın Hafta 3, Gün 2 dersi plan modunu kod yazdırmadan yol haritası
  almak için kullanır. §7'nin mekaniği bunun neden güvenilir olduğunu açıklar: kısıt bir cümle değil, araç
  izni.
- **Hook'lar sensor, hafıza değil.** Depodaki push öncesi sızıntı taraması ve yazım kuralı testi
  (`IcerikYazimKurallariTest`, bu metni de denetler) modelin hatırlamasına güvenmez; her seferinde koşar.
  Ajanın hafızasına "uzun çizgi kullanma" yazmak bir guide'dır; testin kırmızı yanması bir sensor'dür.
- **Uygulamanın kendisi de bir harness'tır.** AI Öğretmen modeli `ai/` paketine hapseder, prompt'ları
  `prompts/` dizininden okur. Bu metindeki "ilk turun bedeli" sorusu orada da geçerlidir: her prompt
  şablonu her istekte token harcar.

## Öz-sınav (kendini test et)
1. "Model ağırlıkları" ile "harness" arasındaki sınırı kendi cümlenle çiz. Model durumsuzsa "ajan dünkü
   konuşmayı hatırladı" cümlesindeki hatırlama işini kim yapıyor?
2. Dört harness'ın ortak çekirdeği nedir? Bu çekirdeğe on binlerce satır eklenmesine rağmen neden
   döngünün kendisi değişmez?
3. Sıkıştırmada konuşma hangi iki parçaya ayrılır, her birine ne olur? Sıkıştırmanın kayıplı olduğunu bir
   örnekle göster. Claude Code'da kaybolmasını istemediğin bir kararı nereye yazarsın, neden?
4. Pi oturumu nasıl saklar ve "ebeveyn işaretçisi" hangi yeteneği mümkün kılar? OpenCode'un sunucu +
   veritabanı yaklaşımı ne kazandırır, hangi yeni riski getirir?
5. Ajan çalışırken "testleri de güncelle" ve "bitince README'yi düzelt" notlarını yazacaksın. Hangisi
   yönlendirme mesajı, hangisi ardıl mesaj olmalı? Neden?
6. 15 bin satırlık bir test çıktısını Pi modele nasıl verir? Bu düzenek neden çoğu durumda işe yarar,
   hangi durumda yetersiz kalır?
7. OpenCode'un plan modu neden "ayrı bir mimari değil, tek bir izin kuralı" diye özetlenebilir? Bu
   yaklaşım, "önce plan yap" diye yazılmış bir prompt cümlesinden neden daha güvenilirdir?
8. Code Mode (CodeAct) neyi kazandırır, güvenlik açısından neyi değiştirir?
9. `AGENTS.md` ile ajanın kendi yazdığı `MEMORY.md` arasındaki fark nedir? Hafıza zehirlenmesi ve sapma
   risklerini birer örnekle anlat. "Depo kayıt sistemidir" ilkesi bu dosyalara nasıl bir kural koyar?
10. Hermes yeni bir skill'i ne zaman ve nasıl yazar? Kendi yazdığı bir skill neden kendi yazdığı bir
    hafıza satırından daha tehlikeli olabilir?
11. Alt ajan ile sıkıştırma aynı soruna (dolan bağlam) iki farklı zamanda müdahale eder. Hangisi önce,
    hangisi sonra? Yaklaşık sayılarla açıkla.
12. Kalp atışı hangi tanıdık mimari desenin bir örneğidir? Üç bedelini say.
13. "İlk turun bedeli" ne demek? Hermes ile OpenClaw neredeyse aynı ilk tur maliyetine farklı yollardan
    nasıl varıyor? Claude Code'da bu yükü hangi komutla görürsün ve neler büyütür?
14. **Şerh sorusu:** "Pi 184 bin token'da sıkıştırır" cümlesini bir ekip toplantısında nasıl ifade
    edersin ki yanlış olmasın? "Harness'ın etkisi model kadar büyük" iddiasını hangi kanıt sınıfına
    koyarsın ve nasıl sınarsın?

### Cevap anahtarı (önce kendin cevapla, sonra bak)
1. Ağırlıklar eğitimde yazılır, kullanımda değişmez; harness prompt'u kurar, aracı çalıştırır, oturumu
   saklar, kuralı uygular. Hatırlama işini harness yapar: geçmişi saklar ve sonraki çağrıda bağlama
   geri koyar.
2. ReAct döngüsü: düşün, eyle, gözle. Eklenen kod döngüyü değil, döngüye ne girdiğini (bağlam), ne
   çıktığını (araç sonuçları, kayıt) ve ne zaman başladığını (mesaj kuyrukları, kalp atışı) yönetir.
3. Eski turlar bir model çağrısıyla özetlenir; son turlar aynen kalır. Örnek: bir saat önce verilen "bu
   tabloya dokunma" kısıtı özete girmezse kaybolur. Kalıcı kararı dosyaya yazarsın (plan dosyası, ADR,
   `AGENTS.md`). Kök `CLAUDE.md`/`AGENTS.md` sıkıştırmadan sonra diskten yeniden yüklenir; plan dosyası ve
   ADR diskte olduğu gibi durur, ajan onları yeniden okuyabilir. Sohbet ise özetlenir.
4. Her tur JSONL dosyasına yeni satır olarak eklenir; ebeveyn işaretçisi eski bir turdan yeni kol açmayı
   (dallanmayı) mümkün kılar. Sunucu + veritabanı birden çok istemcinin aynı oturuma bağlanmasını sağlar;
   yeni risk, çalışan bir sunucu ve ağ ucudur (kim bağlanabilir, kimlik doğrulaması var mı).
5. "Testleri de güncelle" yönlendirme mesajıdır, çünkü süren işin kapsamını düzeltir. "Bitince README'yi düzelt"
   ardıl mesajdır, çünkü ayrı bir iştir; araya girerse ajan iki işi karıştırabilir.
6. Tamamını diske yazar, modele son 2.000 satırı ve dosya yolunu verir. İşe yarar, çünkü test hatası
   çoğunlukla sondadır ve model gerekirse dosyada arar. Asıl ipucu çıktının başında ya da ortasındaysa
   (örneğin ilk başarısız kurulum adımı) model onu ancak dosyada aramayı akıl ederse bulur.
7. Döngü aynı kalır; plan modunda yalnız düzenleme aracının izni plan dosyasına daraltılır. Prompt cümlesini
   model atlayabilir; kapalı bir aracı atlayamaz. Biri guide, öbürü zorlamadır.
8. Model araç zincirini tek betikte yazar: daha az tur, ara sonuçlar bağlamı doldurmaz. Model artık kod
   çalıştırdığı için güvenlik sınırı sandbox'a kayar.
9. `AGENTS.md` insanın yazdığı, sürümlü, incelenen durağan talimattır; `MEMORY.md` ajanın yazdığı,
   değişen nottur. Zehirlenme: okunan bir sayfadaki gizli talimat hafızaya "gerçek" olarak yazılır ve her
   oturumda bağlama girer. Sapma: "bu projede test yok" gibi yanlış bir genelleme düzeltilmeden kalır.
   Kural: ajan hafızası not defteridir; kalıcı bilgi insan incelemesiyle depoya (AGENTS.md, ADR) taşınır.
10. Bir oturum 10'dan fazla araç çağrısı yaptığında, cevaptan sonra arka planda bir inceleme ajanı
    oturum kaydını okur ve işi bir kalıba dönüştürmeye değerse `SKILL.md` yazar ya da günceller. Skill bir prosedürdür;
    ajan ona güvenip adım adım uyguladığı için yanlış bir skill yanlış bir bilgiden daha çok iş bozar.
11. Alt ajan önce: gürültünün ana bağlama hiç girmemesini sağlar (örnekte alt ajan yaklaşık 40 bin token
    harcar, ana ajana yaklaşık 200 token döner). Sıkıştırma sonra: zaten dolmuş konuşmayı küçültür.
12. Yoklama (polling). Bedeller: her uyanış bir model çağrısıdır (maliyet); yanlış alarm üretebilir; iki
    kopya aynı anda uyanırsa iş iki kez yapılır.
13. Kullanıcı yazmadan önce sistem talimatı, çalışma alanı dosyaları ve araç şemalarının bağlamda
    kapladığı yer. Hermes ağırlığı 21 araç şemasına, OpenClaw 7 temel araç açıp çalışma alanı dosyalarına
    veriyor. Claude Code'da `/context`; MCP sunucuları ve daima yüklenen kural dosyaları bu yükü büyütür.
14. "Yazarın incelediği Pi v1.2.0 sürümünde sıkıştırma 184 bin token'da başlıyordu; kullandığımız sürümde
    kontrol etmedik." Harness etkisi iddiası bir yazarın görüşüdür, ölçüm değil. Sınamak için aynı modeli
    iki harness'ta aynı görev setiyle, aynı bütçeyle koşturup sonuçları görev görev karşılaştırırsın.

## Kaynak ve lisans
- **Maarten Grootendorst, "A Visual Guide to Agent Harnesses"** (Ajan harness'larına görsel bir rehber),
  *Exploring Language Models* bülteni, 30 Kasım 2026:
  https://newsletter.maartengrootendorst.com/p/a-visual-guide-to-agent-harnesses
  © 2026 Maarten Grootendorst; yazı açık bir lisansla yayımlanmamıştır.
  **Bu metin makalenin çevirisi değildir; kavramları kendi örneklerimizle anlatan özgün bir çalışma
  metnidir.** Bölüm düzeni, örnekler, Claude Code eşlemeleri, seçim soruları ve üç diyagram bu programa
  aittir; yazıdan yalnız olgular (incelenen sürümler, mekanizmalar, sayılar) alınmış ve kaynağı
  belirtilmiştir. *Şerh: sayılar sabitlenmiş sürümlere bağlıdır; yazar bir kitabın ortak yazarıdır ve
  yazı o kitabı tanıtır (§12).*
- **Claude Code karşılıkları:** Anthropic'in Claude Code belgeleri ve bu programdaki
  [`harness-mekanigi.md`](harness-mekanigi.md). *Şerh: komut ve özellik adları sürümle değişir; güncel
  belgeyle doğrula.*

### Bu programdaki ilgili kaynaklar
- [`harness-mekanigi.md`](harness-mekanigi.md): Claude Code'un rules, skills, subagent ve hook mekaniği;
  bu metin onun karşılaştırmalı devamıdır.
- [`arac-kullanimi-opencode.md`](arac-kullanimi-opencode.md): OpenCode'u adım adım kullanma dersi (sürüm
  2.5.1); bu metnin "nasıl" tarafı.
- [`hafta01-harness-temelleri.md`](hafta01-harness-temelleri.md): "Ajan = Model + Harness" ve guide/sensor
  ayrımının haftalık özeti.
- [`harness-engineering-openai.md`](harness-engineering-openai.md): harness'ın ilke ve kültür düzeyi
  (AGENTS.md haritası).
- [`hafta02-repo-bilgi-sistemi.md`](hafta02-repo-bilgi-sistemi.md): depo kayıt sistemidir; §8'deki
  hafıza tartışmasının zemini.
- [`ajan-mimarisi-desenleri.md`](ajan-mimarisi-desenleri.md): ReAct döngüsü, durma koşulları, hafıza
  zehirlenmesi.
- [`ajan-sandbox-izolasyonu.md`](ajan-sandbox-izolasyonu.md): kod çalıştıran ajanın güvenlik sınırı.
- [`finops-ai-tokenomics.md`](finops-ai-tokenomics.md): ilk tur yükünün ve sıkıştırmanın maliyet tarafı.
- [`ai-verimlilik-olcumu.md`](ai-verimlilik-olcumu.md): "harness mı model mi" iddiasını ölçerek sınamak.
