---
baslik: "SokratAI Deposunda Bir İşin Yolu: Belirsiz İstekten Canlıya ve Geri"
yazar: "AI Öğretmen ek okuma metni: bitirme projesi (capstone) konusu"
tarih: "2026-11-29"
dil: "Türkçe kavram özeti (diyagramlı)"
etiketler: 12
---

### Bu metin ne anlatıyor?
Hafta 12 Gün 5'teki ders, bitirme projesini (capstone) bir demo olarak değil, bir **karar zinciri** olarak
değerlendirir: spec var mı, ADR'de reddedilen seçenek yazılı mı, inceleme yapıldı mı, belgeler güncel mi?
Bu metin o zinciri gerçek bir örnek üzerinde baştan sona yürütüyor. Örnek, bu sitenin kendi deposu
SokratAI'da 28 Kasım 2026'da yapılan **Faz 15** işi: belirsiz bir istekle başlıyor, dört yeni çalışma
metni ve beş küçük hata düzeltmesiyle canlıya çıkıyor, sonra bir sonraki isteği doğuruyor.

Her adımda üç şeyi göreceksin: yazılım geliştirme yaşam döngüsünün (software development life cycle,
SDLC) hangi aşamasındasın, o aşamanın depoda bıraktığı **yapıt** (artifact: dosya, test, commit, karar
kaydı) nedir ve adımın sonundaki **kapı** (geçmeden ilerleyemeyeceğin kontrol) hangisidir. Sonra daha kısa
ikinci bir iplik olarak Faz 14'e bakıyoruz. Metin, kendi bitirme projene uygulayacağın bir kontrol listesiyle
ve bu deponun **kanıtlamadığı** şeylerin dürüst listesiyle bitiyor.

## Neden bu özet
Program boyunca parçaları tek tek gördün. Hafta 2 bağlam dosyasını (AGENTS.md) ve ADR'yi, Hafta 3 spec'i
(spesifikasyon) ve ExecPlan'i (yürütme planı), Hafta 4 mekanik bekçileri, Hafta 12 Gün 3 AI çağında kod
incelemesini anlattı. Faz 15'in dört metni test kalitesini, tehdit modellemeyi, önce sözleşme ile API
tasarımını ve teslimat hattını ekledi. Eksik kalan, bu parçaların **aynı işte, aynı sırayla** nasıl
birleştiğini görmekti. Parçaları bilmek, onları birlikte işletebildiğin anlamına gelmez.

Bitirme projesinde en sık yapılan hata sırayı atlamaktır: plan yazmadan ajana (agent) iş vermek, bulguyu
testsiz düzeltmek, kararı konuşmada bırakıp yazmamak, yayından sonra kontrol etmemek. Bu metindeki her adım
gerçek bir dosyaya ya da commit'e bağlı. Böylece "nasıl yapılır?" sorusunun cevabını soyut bir şemadan değil,
izini sürebileceğin bir geçmişten okursun. Metindeki her depo iddiası ilgili dosya ve `git show` çıktısı
okunarak doğrulandı. Depoda kaydı olmayan şey için "kaydı yok" diye yazıyoruz.

## Türkçe çalışma metni

### 1. Haritanın dili: aşama, yapıt, kapı
SDLC'yi çoğu kaynak bir sıra olarak çizer: gereksinim, analiz, tasarım, geliştirme, test, yayın, işletme.
Gerçek işte bu aşamalar sırayla bir kez geçilmez; iç içe ve tekrar tekrar geçilir. Faz 15'te de test
aşamasında bulunan bir hata seni geliştirmeye, inceleme aşamasında çıkan bir risk seni tasarıma geri
gönderdi. Bu yüzden aşamaları bir takvim gibi değil, bir **soru listesi** gibi kullan:

- **Gereksinim:** ne isteniyor, kim istiyor, "bitti" neye benziyor?
- **Analiz:** elimizde ne var, ne eksik?
- **Tasarım ve planlama:** işi hangi parçalara böleceğiz, hangi kurallara uyacağız, hangi kararı vereceğiz?
- **Geliştirme:** parçaları kim, hangi sınır içinde üretecek?
- **Test ve doğrulama:** ürettiğimiz şeyin doğru olduğunu neyle kanıtlıyoruz?
- **İnceleme:** yazmayan bir göz ne görüyor?
- **Yayın:** değişiklik canlıya hangi kapılardan geçerek çıkıyor?
- **İşletme ve geri besleme:** canlıda gerçekten çalışıyor mu, ne öğrendik, sıradaki iş ne?

Her soru bir yapıt üretmeli. Yapıtı olmayan aşama yapılmamış sayılır, çünkü üç ay sonra ne yapıldığını
kimse kanıtlayamaz. AI ajanıyla çalışırken bu kural daha da sertleşir: ajanın konuşma geçmişi silinir, oturum
kapanır, bağlam (context) sıkıştırılır. Kalıcı olan yalnız depodaki dosyalardır. Hafta 3 Gün 2'deki altın
kural bunu söyler: yalnız ExecPlan'e bakarak işi kaldığı yerden sürdürmek mümkün olmalı.

### 2. İstek: belirsiz bir cümleden yazılı bir isteğe (gereksinim)
Faz 15 bir kullanıcı isteğiyle başladı. Plan dosyasının ilk satırları onu kayda geçirir
(`docs/exec-plans/completed/faz-15-sdlc-bosluk-metinleri.md`, "İstek" satırı, 2026-11-28): dışarıdan gelen bir
eğitim tanıtımının konu listesi müfredatla karşılaştırıldı, kullanıcı "4 metinle başla" ve "işi fazlandır"
dedi, mimarın bilmesi gereken Kubernetes ve Kafka gibi konuların ayrı bir alana gitmesini istedi, araç
kullanım derslerini "sonra bakalım" diye erteledi.

Bu isteğin belirsizliğine dikkat et. "4 metin" hangi dört konu? "Ayrı bir alan" ne demek, sitede bir menü
mü, bir etiket mi? İsteği olduğu gibi ajana verseydin ajan boşlukları kendi tahminiyle doldururdu. Planın
yaptığı ilk iş, istekle birlikte bir **ilke** yazmaktı: o eğitimin içeriği elimizde değil ve kullanılmaz;
konu listesi yalnız bir boşluk kontrol listesidir; metinler birincil kaynaklardan (resmî belge, şartname,
RFC, OWASP) özgün yazılır; eğitimin ya da eğitmenin adı içerikte geçmez.

Bu ilke bir gereksinimdir, ama işlevsel değil, **sınırlayıcı** bir gereksinimdir. Ne yapılacağını değil, ne
yapılmayacağını söyler. Bitirme projende de böyle satırlar olmalı: "üçüncü taraf verisini kopyalamayacağız",
"mevcut API sözleşmesini kırmayacağız". Ajan bu satırları ancak yazılıysa uygular.

Aynı istek bir de **erteleme** içeriyor. Araç dersleri plana "Ertelenen" başlığı altında, gerekçesiyle
girdi: araçlar hızlı değişiyor. Ertelenen iş yazılmazsa iki şeyden biri olur: ya unutulur ya da biri onu
yapılacak iş sanıp başlar. Yazılı erteleme her iki hatayı da önler.

### 3. Boşluk analizi: "ne eksik?" sorusunu tabloya çevirmek (analiz)
İkinci adım, konu listesini mevcut müfredata karşı tek tek denetlemekti. Sonuç plandaki üç satırlık tabloda
duruyor: **Güçlü** (bağlam mühendisliği, spec ve ExecPlan, ADR, AI kod incelemesi...), **Kısmi** (TDD kısa,
GIVEN/WHEN/THEN, OpenAPI bir paragraf, tehdit modelleme yalnız LLM'e özgü...) ve **Yok** (Testcontainers,
mutasyon testi, kapsam sınırları, sistematik hata ayıklama, CI hattı, sağlık yoklaması ve geri alma,
OpenTelemetry...).

Bu tablo üç iş görür. Birincisi, "4 metin" belirsizliğini çözer: dört metin "Yok" ve "Kısmi" satırlarından
çıkar. İkincisi, kapsam dışını görünür kılar: "Güçlü" satırındaki konular için yeni metin yazılmayacağını
herkes görür. Üçüncüsü, işin sonunda ölçüt olur: dört metin yayınlandığında "Yok" satırındaki konuların
kaçının kapandığını sayabilirsin.

Boşluk analizini ajana yaptırabilirsin, ama sonucu körü körüne kabul edemezsin. "Kısmi" ile "Yok" arasındaki
çizgiyi çekmek için mevcut metinleri gerçekten açıp okumak gerekir. Bir ajan bir konunun "var" olduğunu
dosya adından çıkarabilir, oysa metin o konuyu yalnız bir cümleyle geçiyor olabilir. Tabloyu her satırı
için bir dosya göstererek denetle.

### 4. Plan: ExecPlan, alt fazlar ve ilkeler (tasarım ve planlama)
Üçüncü adım, işi alt fazlara bölmekti. Plan dosyası şu parçaları içerir:

- **15.0** boşluk analizi ve plan (belgenin kendisi),
- **15.1–15.4** dört metin, her biri kendi dosyası ve hafta etiketiyle: test kalitesi (3, 4, 9), tehdit
  modelleme (4, 7), önce sözleşme ile API (6, 9), teslimat hattı ve gözlemlenebilirlik (4, 8, 11),
- **15.5** denetim: doğrulama betiği, `IcerikYazimKurallariTest`, `/api/kaynak/{slug}` ile üç SVG kontrolü,
  bağımsız olgu incelemesi, `./mvnw verify`,
- **15.6** yayın,
- **15.7** küçük eklemeler (bu metin de onlardan biri: "Hafta 12'ye SokratAI deposunda bir işin yolu").

Planın **Kurallar** satırı, her alt fazın uyması gereken bağlayıcı belgeleri adıyla sayar: AGENTS.md'deki
kaynak metni konvansiyonu (üç satır içi SVG, öz-sınav, zorunlu şerh), `docs/yazim-kilavuzu.md` ve "depoyla
ilgili her iddia dosya yoluyla doğrulanır, depoda olmayan şey yok diye yazılır" ilkesi. Bu satır bir
ajan için en değerli satırdır, çünkü ajan her şeyi okumaz. Ona neyi okuması gerektiğini sen söylersin.

Bu plan bir de **kapsam sınırı** çizer. Kullanıcının "ayrı bir alan" isteği Faz 15'e değil, ayrı bir ön
plana (Faz 16, "Mimarın temel konuları") gitti. O bölüm önce "karar bekliyor" diye yazıldı; kullanıcı alan
adını ve ilk dalgayı seçince "Kararlar (kullanıcı, 2026-11-28)" satırına dönüştü. Böylece büyük bir istek,
küçük ve bitirilebilir bir faza ve ayrı bir karar sürecine bölünmüş oldu. Bitirme projende de "bu ay
yapılacak" ile "sonra karar verilecek" ayrımını planın içinde yap.

Planın bir özelliği daha var: işaret kutuları. `- [x]` biten, `- [ ]` süren alt fazı gösterir. Plan
15.7 açıkken `active/` klasöründeydi; 15.7 bitince `completed/` klasörüne taşındı (kapanış satırı planın
sonunda). Faz 14'ün planı ise iş bittikten sonra doğrudan
`completed/` klasöründe oluşturuldu (`f59b992` ile eklendi, hiç `active/`'de durmadı). Hafta 2 Gün 2 bu ayrımı anlatır: "hangisi hâlâ geçerli?" sorusunu
klasörün adı cevaplar.

## Diyagram 1: Bir işin yolu, on iki adım
Sol sütun yukarıdan aşağı, sağ sütun aşağıdan yukarı okunur. Her kutunun ilk satırı adımı, ikinci satırı
depodaki yapıtı, üçüncü satırı SDLC aşamasını verir. Üstteki kesikli ok döngünün kapandığı yerdir: planda
baştan ertelenen iş (15.7) yayından sonra ele alınır ve yeni bir isteğe dönüşür.

```svg
<svg viewBox="0 0 640 560" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Faz 15 işinin on iki adımı: istek, boşluk analizi, plan, ayrı dosyada üretim, mekanik denetim, olgu kontrolü, önce kırmızı testle düzeltme, inceleme, ADR kaydı, ayrı commit ve tarama, Redeploy ve canlı kontrol, kayıt ve sıradaki iş; ertelenen iş ele alınınca ilk adıma geri dönülür">
  <defs>
    <marker id="bi1-ok" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#1C3247"/></marker>
    <marker id="bi1-ok-geri" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#5D7789"/></marker>
  </defs>
  <text x="320" y="24" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">Faz 15: istekten canlıya ve geri</text>
  <text x="320" y="43" text-anchor="middle" font-size="11.5" fill="#5D7789" font-family="system-ui">her adım depoda bir yapıt bırakır</text>
  <rect x="40" y="60" width="260" height="60" rx="9" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
  <text x="170" y="81" text-anchor="middle" font-size="12" font-weight="700" fill="#186399" font-family="system-ui">1 · Belirsiz istek</text>
  <text x="170" y="98" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">plan: "İstek" ve "İlke" satırları</text>
  <text x="170" y="113" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">gereksinim</text>
  <rect x="40" y="132" width="260" height="60" rx="9" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
  <text x="170" y="153" text-anchor="middle" font-size="12" font-weight="700" fill="#186399" font-family="system-ui">2 · Boşluk analizi</text>
  <text x="170" y="170" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">Güçlü · Kısmi · Yok tablosu</text>
  <text x="170" y="185" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">analiz</text>
  <rect x="40" y="204" width="260" height="60" rx="9" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.5"/>
  <text x="170" y="225" text-anchor="middle" font-size="12" font-weight="700" fill="#C77A17" font-family="system-ui">3 · ExecPlan ve alt fazlar</text>
  <text x="170" y="242" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">docs/exec-plans/ (15.0–15.7)</text>
  <text x="170" y="257" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">tasarım ve planlama</text>
  <rect x="40" y="276" width="260" height="60" rx="9" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
  <text x="170" y="297" text-anchor="middle" font-size="12" font-weight="700" fill="#25804C" font-family="system-ui">4 · Ayrı dosyada üretim</text>
  <text x="170" y="314" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">her metin kendi dosyası</text>
  <text x="170" y="329" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">geliştirme</text>
  <rect x="40" y="348" width="260" height="60" rx="9" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
  <text x="170" y="369" text-anchor="middle" font-size="12" font-weight="700" fill="#25804C" font-family="system-ui">5 · Mekanik denetim</text>
  <text x="170" y="386" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">betik + IcerikYazimKurallariTest</text>
  <text x="170" y="401" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">test ve doğrulama</text>
  <rect x="40" y="420" width="260" height="60" rx="9" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
  <text x="170" y="441" text-anchor="middle" font-size="12" font-weight="700" fill="#25804C" font-family="system-ui">6 · Bağımsız olgu kontrolü</text>
  <text x="170" y="458" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">metindeki iddialar depoya karşı</text>
  <text x="170" y="473" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">test ve doğrulama</text>
  <rect x="340" y="420" width="260" height="60" rx="9" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
  <text x="470" y="441" text-anchor="middle" font-size="12" font-weight="700" fill="#25804C" font-family="system-ui">7 · Bulgu: önce kırmızı test</text>
  <text x="470" y="458" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">400/404 · Locale.ROOT · quiz sınırı</text>
  <text x="470" y="473" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">geliştirme ve test</text>
  <rect x="340" y="348" width="260" height="60" rx="9" fill="#FBEAE7" stroke="#BE4433" stroke-width="1.5"/>
  <text x="470" y="369" text-anchor="middle" font-size="12" font-weight="700" fill="#BE4433" font-family="system-ui">8 · Bağımsız inceleme</text>
  <text x="470" y="386" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">qa-code-reviewer + Codex</text>
  <text x="470" y="401" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">inceleme</text>
  <rect x="340" y="276" width="260" height="60" rx="9" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.5"/>
  <text x="470" y="297" text-anchor="middle" font-size="12" font-weight="700" fill="#C77A17" font-family="system-ui">9 · Kullanıcı kararı</text>
  <text x="470" y="314" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">ADR-0019: GA riski kabul</text>
  <text x="470" y="329" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">tasarım (karar)</text>
  <rect x="340" y="204" width="260" height="60" rx="9" fill="#F1ECF8" stroke="#6B4FA0" stroke-width="1.5"/>
  <text x="470" y="225" text-anchor="middle" font-size="12" font-weight="700" fill="#6B4FA0" font-family="system-ui">10 · Ayrı commit, tarama</text>
  <text x="470" y="242" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">2978fe2 · 01242df · pre-push</text>
  <text x="470" y="257" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">yayın</text>
  <rect x="340" y="132" width="260" height="60" rx="9" fill="#F1ECF8" stroke="#6B4FA0" stroke-width="1.5"/>
  <text x="470" y="153" text-anchor="middle" font-size="12" font-weight="700" fill="#6B4FA0" font-family="system-ui">11 · Redeploy, canlı kontrol</text>
  <text x="470" y="170" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">/api/saglik 200 · sitemap 116</text>
  <text x="470" y="185" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">yayın ve işletme</text>
  <rect x="340" y="60" width="260" height="60" rx="9" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
  <text x="470" y="81" text-anchor="middle" font-size="12" font-weight="700" fill="#186399" font-family="system-ui">12 · Kayıt ve sıradaki iş</text>
  <text x="470" y="98" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">0c1e706 · defter · ertelenen 15.7</text>
  <text x="470" y="113" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">geri besleme</text>
  <line x1="170" y1="120" x2="170" y2="128" stroke="#1C3247" stroke-width="1.6" marker-end="url(#bi1-ok)"/>
  <line x1="170" y1="192" x2="170" y2="200" stroke="#1C3247" stroke-width="1.6" marker-end="url(#bi1-ok)"/>
  <line x1="170" y1="264" x2="170" y2="272" stroke="#1C3247" stroke-width="1.6" marker-end="url(#bi1-ok)"/>
  <line x1="170" y1="336" x2="170" y2="344" stroke="#1C3247" stroke-width="1.6" marker-end="url(#bi1-ok)"/>
  <line x1="170" y1="408" x2="170" y2="416" stroke="#1C3247" stroke-width="1.6" marker-end="url(#bi1-ok)"/>
  <line x1="300" y1="450" x2="334" y2="450" stroke="#1C3247" stroke-width="1.6" marker-end="url(#bi1-ok)"/>
  <line x1="470" y1="420" x2="470" y2="412" stroke="#1C3247" stroke-width="1.6" marker-end="url(#bi1-ok)"/>
  <line x1="470" y1="348" x2="470" y2="340" stroke="#1C3247" stroke-width="1.6" marker-end="url(#bi1-ok)"/>
  <line x1="470" y1="276" x2="470" y2="268" stroke="#1C3247" stroke-width="1.6" marker-end="url(#bi1-ok)"/>
  <line x1="470" y1="204" x2="470" y2="196" stroke="#1C3247" stroke-width="1.6" marker-end="url(#bi1-ok)"/>
  <line x1="470" y1="132" x2="470" y2="124" stroke="#1C3247" stroke-width="1.6" marker-end="url(#bi1-ok)"/>
  <line x1="340" y1="90" x2="306" y2="90" stroke="#5D7789" stroke-width="1.6" stroke-dasharray="4 3" marker-end="url(#bi1-ok-geri)"/>
  <rect x="40" y="500" width="560" height="46" rx="9" fill="#FFFFFF" stroke="#5D7789" stroke-width="1.2" stroke-dasharray="5 4"/>
  <text x="320" y="519" text-anchor="middle" font-size="11" font-weight="600" fill="#1C3247" font-family="system-ui">Renk = SDLC aşaması: mavi istek ve analiz · turuncu plan ve karar</text>
  <text x="320" y="536" text-anchor="middle" font-size="11" fill="#5D7789" font-family="system-ui">yeşil üretim ve test · kırmızı inceleme · mor yayın ve işletme</text>
</svg>
```

### 5. Üretim: ayrı dosya, ayrı ajan, ortak kural (geliştirme)
Planın dört metni dört ayrı dosyadır ve hiçbiri ötekinin dosyasına dokunmaz. Bu ayrım bilinçli bir
tasarım kararıdır, çünkü işi paralel ajanlara bölmeyi güvenli kılar. İki ajan aynı dosyayı düzenlerse biri
ötekinin değişikliğini ezer ya da birleştirme çakışması çıkar. Her ajana tek bir dosya verirsen çakışma
yapısal olarak imkânsızlaşır.

Planın **Yöntem** satırı (15.1–15.4) bu düzeni kayda geçirir: dört metin dört paralel alt ajanla yazıldı,
her ajan yalnız kendi dosyasına dokundu ve ortak `target/` derleme dizini yüzünden `./mvnw` çalıştırmadı;
tam derleme ana oturumda tek sefer koştu. Ardından ayrı bir ajan olguları denetledi (15.5). Yani ajan sayısı
ve derleme yasağı depoda yazılı. Commit geçmişinde ise yalnız sonuç vardır: `2978fe2` beş içerik dosyasını
değiştirdi (dört yeni metin ve `llm-uygulama-guvenligi.md`'de 10 satırlık bir düzeltme). Taslaklar,
reddedilen denemeler ve hangi adımın ne kadar sürdüğü oturum defterinde ve ikinci beyin notlarında (depo
dışında) kalır. Bu, depoyu bir kanıt kaynağı olarak okurken bilmen gereken ilk sınırdır; §14'te bu sınıra yeniden dönüyoruz.

Ajanlara verilen görev tarifi üç parçadan oluşur: hedef (hangi dosya, hangi konu, hangi etiket), bağlayıcı
kurallar (yazım kılavuzu, SVG kuralları, depo iddialarının doğrulanması) ve bitiş kriteri (doğrulama betiği
"temiz" demeli). Bu, Hafta 3 Gün 1'deki spec şablonunun küçük bir uygulamasıdır. Bitiş kriteri
**çalıştırılabilir** olduğu için ajan "bitti" derken bir çıkış koduna dayanır, kendi yargısına değil.
[`harness-mekanigi.md`](harness-mekanigi.md) §5.1 bunu "bitti bir çıkış kodudur" diye özetler.

Paralel üretimin bir bedeli var: her ajan yalnız kendi metnini görür. Dört metin birbirine bağlantı verirken
aynı dosya adını ya da aynı bölüm numarasını kullanıyor mu? Bir metin ötekinin anlattığını tekrar ediyor
mu? Bu sorular ancak bütün metinler bittikten sonra, tek bir göz tarafından sorulabilir. Faz 15'te bu iş
denetim fazına (15.5) bırakıldı. Dört metnin sonundaki "kardeş metinler" bağlantı satırı bu birleştirme
adımının izidir.

### 6. Doğrulama: mekanik denetim ve bağımsız olgu kontrolü (test)
Denetim iki katmanlıdır ve ikisi farklı soruları cevaplar.

**Mekanik katman: biçim doğru mu?** Plan 15.5'e göre bir doğrulama betiği her metinde şunları denetler:
uzun çizgi yokluğu, tam üç SVG bloğu, CSP-temizlik, geçerli XML ve işaretçi (marker) kimliklerinin dosyaya
özgü önekle başlaması. CSP-temizliğin iki kaynağı var: SVG'de `<style>` ve `class` kullanmama yasağı
AGENTS.md'deki kaynak metni kuralıdır; satır içi stili tarayıcıda engelleyen ise sayfanın içerik güvenlik
politikasıdır (Content Security Policy, CSP). Oturum kaydına göre betik ayrıca frontmatter anahtarlarına ve
boşluklu kısa çizgiye bakar; betik depoda olmadığı için bu kısmı dosyadan doğrulayamazsın. Depoda kalıcı
olarak duran bekçi ise `IcerikYazimKurallariTest`'tir (`src/test/java/tr/velzon/aiogretmen/IcerikYazimKurallariTest.java`,
Faz 14'te `f59b992` ile eklendi): içerikte, prompt'larda ve HTML sayfalarında uzun çizgiyi yakalar ve
`./mvnw verify` içinde koşar. Üçüncü mekanik kontrol çalışan uygulamadadır: `/api/kaynak/{slug}` her metin
için üç `svg` döndürmeli. Bu, render (sayfaya basma) sırasında bir SVG'nin sessizce düşmediğini gösterir.

Dikkat: doğrulama betiği depoda değildir. Faz 14 planının son notu aynı durumu açıkça yazar: betikler
oturum için geçiciydi, repoda yoktur. Yani bir sonraki geliştirici `IcerikYazimKurallariTest`'i miras alır
ama SVG ve marker denetimini almaz. Bu bir boşluktur ve listede yerini alır.

**Anlam katmanı: söylenen doğru mu?** Mekanik denetim bir cümlenin doğru olup olmadığını bilemez. Metinler
depoyu çalışan örnek olarak kullandığı için her metinde onlarca depo iddiası vardı: "şu dosyada şu satır
var", "şu uç şu kodu döndürür". Plan 15.5 bunun için **bağımsız bir ajanla olgu kontrolü** yapıldığını
kaydeder. "Bağımsız" burada iki şey demek: denetleyen ajan metni yazmamıştır ve ona metnin vardığı sonuç değil,
iddialar ile depo verilir. Sonuç planda: yüksek önemde hata yok, ama düzeltilen ayrıntılar var. Örneğin ana sayfanın
CSP'si ölçüm kimliği verilmese de GA alanlarını içeriyordu; tehdit metni, ADR-0019, `docs/SECURITY.md` ve
`llm-uygulama-guvenligi.md` buna göre düzeltildi. API metnindeki tablo, Spring sürümü ve OpenAPI sürüm
numarası da bu turda düzeldi.

Yazan ajanın kendi metnini kontrol etmesi neden yetmez? Çünkü yanlış anlamayı metne yazan ajan, kontrolde
de aynı yanlış anlamayla okur. Hafta 1 Gün 4'teki "kendini değerlendirme tuzağı" budur.
[`test-kalitesi-ai-cagi.md`](test-kalitesi-ai-cagi.md) aynı tuzağı test için anlatır: kodu ve testi aynı
ajan yazarsa iki yanlış birbirini doğrular.

### 7. Yazarken çıkan hatalar: her biri önce kırmızı bir testle (test ve geliştirme)
Faz 15'in en öğretici yanı, metinleri yazarken depoda gerçek hatalar bulunmasıdır. Metin yazarı depoyu
örnek olarak kullanmak için dosyaları açtı ve anlattığı ilkeye uymayan yerler gördü. Kural basitti: bulgu
önce bir **kırmızı test** ile kanıtlanır, sonra düzeltilir, sonra test yeşile döner. Uygulama kodu ancak
test kırmızıyken değişir. Dört örnek:

**(a) Görev durumu ucu: 400 ve 404.** API metni yazılırken `POST /api/gorev/durum` ucunun gövdesindeki
konum alanlarının (`hafta`, `gun`, `gorevIndex`) ilkel `int` olduğu görüldü. JSON'da eksik bir alan sessizce
0 sayılıyordu. Ayrıca müfredatta olmayan bir görev için de veritabanına satır yazılıyordu. Düzeltme
`01242df`'de: `ProgramController.GorevDurumIstek` alanları kutulu `Integer` oldu ve eksik alan
`IllegalArgumentException` ile 400 döndürür. `IlerlemeService.gorevMufredattaVar` görevin müfredatta var
olduğunu denetler, yoksa `BulunamadiException` fırlatır; `HataYonetimi` bunu 404'e eşler ve hiçbir satır
yazılmaz. Önemli ayrıntı: denetim servis katmanında, çünkü MCP aracı (`mcp/OgretmenMcpAraclari.java`) da
aynı servisi çağırır. Denetimi controller'a koysaydın MCP yolu açık kalırdı. Testler:
`ProgramControllerTest.gorevDurumundaKonumAlanlariZorunlu_yoksa400` ve
`IlerlemeServiceYarisTest.mufredattaOlmayanGorevIcinKayitYazilmaz` (dört sınır durumu: aralık dışı indeks,
eksi indeks, olmayan gün, olmayan hafta; ardından `verifyNoInteractions(ilerlemeRepo)`).

Bu düzeltmenin bir yan etkisi oldu ve o da öğreticidir. Servis artık müfredatı okuduğu için veritabanı
dilim testleri (`@DataJdbcTest`) bir müfredata ihtiyaç duydu. Gerçek `content/` dizinine bağlamak kolaydı,
ama o dizin elle düzenleniyor: bir gün bir dersten görev silinse ilgisiz kalıcılık testleri kırılırdı.
Çözüm `TestIcerikYapilandirma`: dilim testleri `src/test/resources/test-content` altındaki sabit bir test
müfredatına bağlanır. qa-code-reviewer'ın bulduğu engelleyici bulgu da buydu: `KullaniciIzolasyonTest` bu
yapılandırmayı içe aktarmıyordu (plan 15.5; düzeltme `@Import({IlerlemeService.class, TestIcerikYapilandirma.class})`).

**(b) `Locale.ROOT`: bekçinin kendisi kör.** `SemaTasinabilirlikTest`, `schema.sql`'de PostgreSQL'de
çalışmayan H2'ye özgü sözdizimi olmadığını denetleyen bir bekçidir. Metni büyük harfe çevirip desen arar.
Sorun: `toUpperCase()` yerel ayara bağlıdır ve Maven'ın test koşucusu (surefire) Türkçe yerelle (tr_TR)
çalışıyordu. Türkçede küçük "i" büyük "İ" olur; `"id identity"` → `"İD İDENTİTY"`. Desen `ID IDENTITY`
aradığı için küçük harfle yazılmış H2 sözdizimi sessizce geçerdi. Düzeltme `toUpperCase(Locale.ROOT)`.
Eklenen test `kucukHarfliH2SozdizimiDeYakalanir` bekçinin bekçisidir: bilerek hatalı küçük harfli SQL
verir ve bekçinin onu yakaladığını doğrular. Plan bu düzeltmenin "önce kırmızı, sonra yeşil" yapıldığını ve
uygulama kodunun değişmediğini kaydeder.

**(c) Quiz sınırı: mutantı elle öldürmek.** Test kalitesi metninde mutasyon testi anlatılırken AI'ın ürettiği
quiz sorularında doğru şık indeksinin 0 ile 3 arasında olup olmadığını denetleyen koşula bakıldı. Var olan
testler `< 4` koşulunu `<= 4` yapan bir değişikliği (mutant) yakalamıyordu. PIT bu depoda kurulu değil,
bu yüzden mutant elle denendi. Eklenen `QuizUretimServiceTest.dogruIndexSinirlari_0ve3Gecer_eksi1ve4Ayiklanir`
dört soruyu sınırların iki yanından verir (3, 4, -1, 0) ve yalnız 3 ile 0'ın kaldığını doğrular. Plan:
"mutant elle denendi, artık ölüyor".

**(d) Belge sapması (drift).** Dört belge koddan geride kalmıştı ve hepsi `01242df`'de düzeldi:
- `docs/SECURITY.md`, "500 yanıtında `detay: e.getMessage()`" maddesini bilinçli kabul edilmiş risk olarak
  listeliyordu. Kod çoktan düzelmişti: `HataYonetimi` beklenmeyen hatada sabit bir Türkçe mesaj ve kısa bir
  referans döndürüyor. Madde üstü çizili ve "Faz 15 tehdit modeli yakaladı" notuyla kapatıldı.
- `ARCHITECTURE.md` ArchUnit kurallarının "CI'da bloklayıcı" olduğunu söylüyordu. Depoda sunucu tarafı CI
  yok. Yeni cümle bunu açıkça yazar: kapı, yerelde koşan `./mvnw verify` ve push öncesi tarama kancasıdır.
- `README.md` hata kodu tablosunda 502 ile 503 ayrımı eskiydi; `POST /api/gorev/durum` satırı yeni 400/404
  davranışını yazmıyordu.
- `docs/kurulum-site.md` §10.1 imaj etiketini `17-jre` diye veriyordu; `Dockerfile` sürümü
  `17.0.21_9-jre` olarak sabitliyor.

Belge sapmasının test karşılığı yoktur; bu dört düzeltme kırmızı bir testle değil, okuyarak bulundu. Bu
da önemli bir derstir: kod testle korunur, belgeyi ancak onu okuyan biri korur. Belgeyi koda bağlayan
tek mekanizma bu depoda AGENTS.md'deki "API değişikliğinde bu dosyadaki komutları güncelle" kuralıdır ve o
da bir insan ya da ajan disiplinidir, test değildir.

Bir dürüstlük notu: "önce kırmızı" sırası git geçmişinden kanıtlanamaz. Test ile düzeltme aynı commit'e
(`01242df`) girdi; geçmiş yalnız son hâli gösterir. Sıranın kaydı plan dosyasındaki cümledir ("önce kırmızı,
sonra yeşil") ve o cümleyi işi yapan taraf yazdı. Kendi projende sırayı kanıtlamak istiyorsan kırmızı testi
ayrı bir commit olarak at ya da inceleme notuna testin düzeltmeden önceki çıktısını ekle.

Sonuç sayılarla: `./mvnw verify` 537 testten 542 teste çıktı, 0 hata, 5 atlanan (AGENTS.md ve
`ARCHITECTURE.md`, `01242df`). Beş yeni test yukarıdakilerdir: iki controller testi (biri §8'de), bir
`Locale.ROOT` bekçisi, bir quiz sınırı, bir müfredat denetimi.

## Diyagram 2: Bir bulgu nereye gider?
Her bulgu aynı soruyla başlar: yeniden üretebiliyor musun? Cevap bulgunun hangi yapıta dönüşeceğini
belirler. Alttaki şerit dört yolun ortak kuralıdır.

```svg
<svg viewBox="0 0 640 420" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Bir bulgunun dört yolu: yeniden üretilen kod hatası önce kırmızı testle düzeltilir; üretilemeyen bulgu testle sabitlenir; kod değil bilinçli risk ise kullanıcı karar verir ve ADR'ye yazılır; belge sapması belgenin düzeltilmesiyle kapanır">
  <defs>
    <marker id="bi2-ok" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#1C3247"/></marker>
  </defs>
  <text x="320" y="24" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">Bir bulgu nereye gider?</text>
  <rect x="170" y="44" width="300" height="40" rx="9" fill="#FFFFFF" stroke="#1C3247" stroke-width="1.5"/>
  <text x="320" y="69" text-anchor="middle" font-size="12" font-weight="600" fill="#1C3247" font-family="system-ui">Metin yazılırken bir bulgu çıktı</text>
  <line x1="320" y1="84" x2="320" y2="108" stroke="#1C3247" stroke-width="1.6" marker-end="url(#bi2-ok)"/>
  <rect x="150" y="112" width="340" height="42" rx="21" fill="#F4F6F8" stroke="#5D7789" stroke-width="1.5"/>
  <text x="320" y="131" text-anchor="middle" font-size="12" font-weight="700" fill="#1C3247" font-family="system-ui">Yeniden üretebiliyor musun?</text>
  <text x="320" y="147" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">kod mu, karar mı, belge mi?</text>
  <line x1="200" y1="154" x2="88" y2="206" stroke="#1C3247" stroke-width="1.5" marker-end="url(#bi2-ok)"/>
  <line x1="280" y1="154" x2="244" y2="206" stroke="#1C3247" stroke-width="1.5" marker-end="url(#bi2-ok)"/>
  <line x1="360" y1="154" x2="396" y2="206" stroke="#1C3247" stroke-width="1.5" marker-end="url(#bi2-ok)"/>
  <line x1="440" y1="154" x2="552" y2="206" stroke="#1C3247" stroke-width="1.5" marker-end="url(#bi2-ok)"/>
  <rect x="12" y="210" width="144" height="128" rx="9" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
  <text x="84" y="232" text-anchor="middle" font-size="12" font-weight="700" fill="#25804C" font-family="system-ui">Kod hatası</text>
  <text x="84" y="252" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">önce kırmızı test</text>
  <text x="84" y="268" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">sonra düzeltme</text>
  <text x="84" y="290" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">400/404 görev ucu</text>
  <text x="84" y="305" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">Locale.ROOT</text>
  <text x="84" y="320" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">quiz sınırı</text>
  <rect x="170" y="210" width="144" height="128" rx="9" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
  <text x="242" y="232" text-anchor="middle" font-size="12" font-weight="700" fill="#186399" font-family="system-ui">Üretilemedi</text>
  <text x="242" y="252" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">davranış zaten doğru</text>
  <text x="242" y="268" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">testle sabitle</text>
  <text x="242" y="290" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">JSON null gövde</text>
  <text x="242" y="305" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">zaten 400 dönüyor</text>
  <text x="242" y="320" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">(Codex sorusu)</text>
  <rect x="328" y="210" width="144" height="128" rx="9" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.5"/>
  <text x="400" y="232" text-anchor="middle" font-size="12" font-weight="700" fill="#C77A17" font-family="system-ui">Bilinçli risk</text>
  <text x="400" y="252" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">kullanıcı seçer</text>
  <text x="400" y="268" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">ADR'ye yazılır</text>
  <text x="400" y="290" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">ADR-0019: GA betiği</text>
  <text x="400" y="305" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">reddedilen seçenekler</text>
  <text x="400" y="320" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">yeniden açma koşulu</text>
  <rect x="486" y="210" width="144" height="128" rx="9" fill="#FBEAE7" stroke="#BE4433" stroke-width="1.5"/>
  <text x="558" y="232" text-anchor="middle" font-size="12" font-weight="700" fill="#BE4433" font-family="system-ui">Belge sapması</text>
  <text x="558" y="252" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">belge koddan eski</text>
  <text x="558" y="268" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">belgeyi düzelt</text>
  <text x="558" y="290" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">SECURITY.md</text>
  <text x="558" y="305" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">ARCHITECTURE · README</text>
  <text x="558" y="320" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">kurulum-site §10.1</text>
  <rect x="12" y="356" width="618" height="52" rx="9" fill="#FFFFFF" stroke="#5D7789" stroke-width="1.2" stroke-dasharray="5 4"/>
  <text x="320" y="377" text-anchor="middle" font-size="11" font-weight="600" fill="#1C3247" font-family="system-ui">Ortak kural: kod ve belge düzeltmesi içerikten ayrı commit'e girer (01242df)</text>
  <text x="320" y="395" text-anchor="middle" font-size="10.5" fill="#5D7789" font-family="system-ui">test sayısı 537 → 542 · uygulama kodu yalnız görev ucunda değişti</text>
</svg>
```

### 8. İnceleme: qa-code-reviewer, Codex ve çıkmayan bulgu (inceleme)
AGENTS.md'nin "PR / commit kuralları" bölümünde bir OVERRIDE (genel kuralı bilinçli olarak değiştiren
satır) var: genel ekip standardı güvenlik, dağıtım, Dockerfile ya da migration (veritabanı şema
değişikliği) içeren değişiklikte ikinci bir **insan** gözden geçirici ister. Bu depoda tek geliştirici
olduğu için bunun yerine `qa-code-reviewer` (Claude tabanlı inceleme ajanı) ve Codex (OpenAI'ın kodlama ajanı) incelemesi zorunludur ve bulgular push'tan önce
kapatılır. Gerekçe satırın içinde yazılı. Faz 15'in kod commit'i `docs/SECURITY.md` ve bir ADR'ye
dokunduğu için bu kural devreye girdi.

İki inceleyicinin farklı olması tesadüf değil. qa-code-reviewer işi yapan ajanla aynı aileden bir modeldir;
Codex başka bir sağlayıcının modelidir. [`ajan-mimarisi-desenleri.md`](ajan-mimarisi-desenleri.md) aynı
modelin kopyalarıyla oylamanın neden bağımsız teyit sayılmadığını anlatır: benzer modeller benzer yerde
yanılır. Farklı bir model, en azından farklı bir kör noktaya sahiptir.

qa-code-reviewer'ın bulgusu §7(a)'da geçti: `KullaniciIzolasyonTest` test müfredatını içe aktarmıyordu.
Codex'in bulgusu ise daha ilginçtir, çünkü **çıkmadı**. Codex şunu sordu: gövde JSON'da düz `null` olursa
istek nesnesi null olur ve `istek.hafta()` çağrısı NullPointerException ile 500 döndürür mü? Makul bir soru.
Ama cevap kodu okuyarak değil, çalıştırarak alınır. Spring'de `@RequestBody` varsayılan olarak zorunludur ve boş
ya da null gövdeyi zaten okunamayan istek sayar; `HataYonetimi` bunu 400'e eşler. Yani hata yoktu.

Burada iki kötü refleks var. Birincisi, inceleyiciye güvenip bulguyu "düzeltmek": controller'a bir
`if (istek == null)` satırı eklemek. Bu, var olmayan bir hata için ölü kod yazmaktır. İkincisi, bulguyu
"yanlış alarm" deyip unutmak. Doğru hamle üçüncüsüdür: davranışı bir testle **sabitlemek**.
`ProgramControllerTest.gorevDurumundaNullGovde400_500Degil` gövdeye `null` gönderir, 400 bekler ve servisin
hiç çağrılmadığını doğrular. `01242df`'deki controller farkında null denetimi yoktur; test, var olan
davranışı belgeler. Yarın biri `@RequestBody(required = false)` yazarsa test kırmızıya döner.

Bu örneği kendi projen için kural olarak al: **inceleme bulgusu bir hipotezdir.** Önce yeniden üret.
Üretilirse kırmızı test ve düzeltme; üretilemezse sabitleyen test ve kısa bir not. Her iki durumda da depoda
bir yapıt kalır. [`test-kalitesi-ai-cagi.md`](test-kalitesi-ai-cagi.md) §5 aynı disiplini sistematik hata
ayıklama için anlatır.

### 9. Karar: kullanıcı seçer, ADR kaydeder (tasarım)
Tehdit modelleme metni yazılırken kod hatası olmayan bir bulgu çıktı. Sitede Google Analytics ölçüm
kimliği verilince Google'ın betiği sayfaya yüklenir ve sayfanın kendi betiğiyle aynı origin'de (köken:
aynı protokol, alan adı ve port) çalışır. Ziyaretçinin OpenRouter anahtarı tarayıcıda durur: "Bu cihazda
hatırla" seçiliyse `localStorage`'da, değilse sekme kapanana kadar `sessionStorage`'da (`app.js`). İki depo
da aynı origin'deki betiklerce eşit derecede okunur (ADR-0019), yani bu betik anahtarı her iki durumda da
okuyabilir. Anahtar Google'a gönderilmez; ama anahtarın güvenliği artık
üçüncü taraf bir betiğe duyulan güvene bağlıdır. ADR-0019 (`docs/adr/0019-google-analytics-4-ve-seo.md`)
bu riski kaydetmemişti.

Bu bir mühendislik kararı değil, bir **risk kabulü** kararıdır ve ajanın vereceği bir karar değildir.
Plan 15.5 bulguyu "kullanıcı kararı + ADR/SECURITY kaydı" diye işaretledi; kullanıcı "kabul" seçti. Kayıt
`01242df`'de ADR-0019'un "Sonuçlar" bölümüne girdi ve iyi bir risk kabulünün dört parçasını taşıyor:

1. **Risk:** betik aynı origin'de çalışır, `localStorage` ya da `sessionStorage`'daki anahtarı okuyabilir.
2. **Gerekçe:** tek üçüncü taraf betik Google'ın kendi etiketi; sayfadaki anahtar kartı ziyaretçiye anahtarına harcama limiti koymasını öneriyor.
3. **Reddedilen seçenekler:** sohbet açıkken GA'yı yüklememek (kod değişikliği), GA'yı tamamen kapatmak.
4. **Yeniden açma koşulu:** sayfaya başka bir üçüncü taraf betik (etiket yöneticisi, reklam, sohbet aracı)
   eklenmesi.

Bir de yanlış bir azaltma önerisi açıkça elendi: anahtarı `sessionStorage`'a taşımak riski azaltmaz, çünkü
aynı origin'deki betik onu da okur. Plan bunu not olarak yazar. Kayıt `docs/SECURITY.md`'nin "Bilinçli
kabul edilen riskler" bölümüne de kısa bir madde olarak girdi ve ADR'ye bağlandı.

Bu adımı bitirme projende atlama. Hafta 12 Gün 5 değerlendirilen şeyi açıkça söyler: ADR'de reddedilen
alternatif yazılı mı? "Kabul ettik" demek kolaydır. "Neyi reddettik ve ne olursa bu kararı yeniden açarız"
demek kararı denetlenebilir yapar. [`tehdit-modelleme-stride.md`](tehdit-modelleme-stride.md) aynı ayrımı
yapar: yazılı ve tetik koşullu bir kabul karardır, yazılmamışsa unutulmuş risktir.

### 10. Yayın: ayrı commit, tarama, elle Redeploy, canlı kontrol (yayın ve işletme)
Yayın dört kapıdan geçti.

**Kapı 1: yerel `./mvnw verify` yeşil.** AGENTS.md: "Merge öncesi `./mvnw verify` (birim + ArchUnit) YEŞİL
olmalı." Plan 15.5 sonucu yazar: 542 test, 0 hata, 5 atlanan. Bu kapı geliştiricinin makinesinde koşar.

**Kapı 2: içerik ve kod ayrı commit'lerde.** İki commit bir saniye arayla atıldı: `2978fe2` (20:20:24)
yalnız `content/kaynaklar/` altındaki beş dosyayı, `01242df` (20:20:25) kod, test ve belgeleri değiştirdi.
Mesajlar AGENTS.md'deki `[faz-N] özet` biçimindedir. Ayrımın üç faydası var: inceleme kolaylaşır (içerik
okuyan kişi Java farkı görmez), geri alma kolaylaşır (bir kod hatası içeriği geri almayı gerektirmez) ve
AGENTS.md'nin "content/ altını kod değişikliğiyle aynı PR'da yeniden üretmek" yasağının ruhuna uyulur.

**Kapı 3: push öncesi sızıntı taraması.** Depo herkese açık. `git push` çalışınca
`tools/git-kancalari/pre-push` kancası (hook) devreye girer ve push edilen **her yeni commit'i** (yalnız
ucu değil) `tools/sizinti-tara.sh` ile tarar: ağaç, yol adları, sembolik bağ hedefleri, commit mesajı ve
yazar bilgisi, ref adları, etiket metni. Bir bulgu çıkarsa push durur; tarama hiç yapılamazsa da durur,
çünkü kanca şüphede geçirmek yerine engellemeyi seçer. Kanca, eski ve yayınlanmayacak geçmişten türeyen commit'leri sabit bir kök hash'i
(özet değeri) ile tanır. Kancanın kendi senaryo testi `tools/sizinti-tara-test.sh`'tir ve
`ToolsSizintiTaramaTest` üzerinden `./mvnw verify` içinde koşar. Plan 15.6: "push, sızıntı taraması temiz".

**Kapı 4: elle Redeploy ve canlı doğrulama.** `docs/kurulum-site.md` §10.6 süreci yazar: yerelde
`./mvnw verify` yeşil, depoya gönder, Dokploy'da Redeploy. Otomatik dağıtım (autoDeploy) kapalıdır, yani
push siteyi kendiliğinden güncellemez. Bu bilinçli bir frendir: yayın anı bir insan kararıdır. Redeploy
sonrası plan 15.6 dört kontrolü kaydeder: konteyner sağlıklı, `/api/saglik` 200 (hazırlık yoklaması,
§10.4), dört yeni sayfa 200 ve her birinde üç SVG, site haritasında 116 adres.

Faz 15 yayınındaki sayıyı kendin hesaplayabilirsin ve bu iyi bir alışkanlıktır (sonraki eklemelerle sayı
büyüdü; formül aynı, güncel değer `docs/kurulum-site.md` §10.7'de): ana sayfa (1) + `/dersler` (1) + 12 hafta
+ 60 gün + 42 kaynak = 116. Faz 15'ten önce kaynak sayısı 38 iken harita 112 adresti. `docs/kurulum-site.md`
§10.7 iki sayıyı da yazar: ilk kurulumda 112, Faz 15 yayınında 116 (bu metnin eklenmesiyle 117). Canlı doğrulamada beklenen değeri önceden hesaplamak, "bir sayı
döndü, demek ki çalışıyor" tuzağından korur.

## Diyagram 3: Yayın kapıları ve zayıf halkaları
Üst şerit geliştiricinin makinesinde, alt şerit uzak tarafta olanı gösterir. Her kapının altındaki kırmızı
satır o kapının nasıl aşılabileceğini söyler.

```svg
<svg viewBox="0 0 640 410" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Yayın yolu altı adım: yerel verify, ayrı commitler, pre-push sızıntı taraması, origin main, elle Dokploy Redeploy, canlı doğrulama; zayıf halkalar: kapılar yalnız yerelde koşar, kanca no-verify ile atlanır ve klonla gelmez, Redeploy elle yapılır, sunucu tarafı CI yoktur">
  <defs>
    <marker id="bi3-ok" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#1C3247"/></marker>
  </defs>
  <text x="320" y="24" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">Yayın yolu: dört kapı, dört zayıf halka</text>
  <rect x="10" y="40" width="620" height="140" rx="10" fill="#F4F6F8" stroke="#5D7789" stroke-width="1"/>
  <text x="22" y="58" font-size="11" font-weight="700" fill="#5D7789" font-family="system-ui">Geliştiricinin makinesi</text>
  <rect x="20" y="70" width="180" height="58" rx="9" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
  <text x="110" y="93" text-anchor="middle" font-size="12" font-weight="700" fill="#25804C" font-family="system-ui">1 · ./mvnw verify</text>
  <text x="110" y="112" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">542 test, ArchUnit, yazım</text>
  <rect x="230" y="70" width="180" height="58" rx="9" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.5"/>
  <text x="320" y="93" text-anchor="middle" font-size="12" font-weight="700" fill="#C77A17" font-family="system-ui">2 · Ayrı commit'ler</text>
  <text x="320" y="112" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">içerik 2978fe2, kod 01242df</text>
  <rect x="440" y="70" width="180" height="58" rx="9" fill="#FBEAE7" stroke="#BE4433" stroke-width="1.5"/>
  <text x="530" y="93" text-anchor="middle" font-size="12" font-weight="700" fill="#BE4433" font-family="system-ui">3 · pre-push kancası</text>
  <text x="530" y="112" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">tools/sizinti-tara.sh</text>
  <line x1="200" y1="99" x2="224" y2="99" stroke="#1C3247" stroke-width="1.6" marker-end="url(#bi3-ok)"/>
  <line x1="410" y1="99" x2="434" y2="99" stroke="#1C3247" stroke-width="1.6" marker-end="url(#bi3-ok)"/>
  <text x="110" y="150" text-anchor="middle" font-size="10" fill="#BE4433" font-family="system-ui">yalnız yerelde koşar</text>
  <text x="320" y="150" text-anchor="middle" font-size="10" fill="#BE4433" font-family="system-ui">sıra git'ten kanıtlanmaz</text>
  <text x="530" y="150" text-anchor="middle" font-size="10" fill="#BE4433" font-family="system-ui">--no-verify ile atlanır</text>
  <text x="530" y="166" text-anchor="middle" font-size="10" fill="#BE4433" font-family="system-ui">yeni klonda kendiliğinden yok</text>
  <line x1="530" y1="180" x2="530" y2="210" stroke="#1C3247" stroke-width="1.6" marker-end="url(#bi3-ok)"/>
  <rect x="10" y="196" width="620" height="130" rx="10" fill="#F4F6F8" stroke="#5D7789" stroke-width="1"/>
  <text x="22" y="214" font-size="11" font-weight="700" fill="#5D7789" font-family="system-ui">Uzak taraf</text>
  <rect x="440" y="226" width="180" height="58" rx="9" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
  <text x="530" y="249" text-anchor="middle" font-size="12" font-weight="700" fill="#186399" font-family="system-ui">4 · origin/main</text>
  <text x="530" y="268" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">herkese açık depo</text>
  <rect x="230" y="226" width="180" height="58" rx="9" fill="#F1ECF8" stroke="#6B4FA0" stroke-width="1.5"/>
  <text x="320" y="249" text-anchor="middle" font-size="12" font-weight="700" fill="#6B4FA0" font-family="system-ui">5 · Dokploy Redeploy</text>
  <text x="320" y="268" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">elle; autoDeploy kapalı</text>
  <rect x="20" y="226" width="180" height="58" rx="9" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
  <text x="110" y="249" text-anchor="middle" font-size="12" font-weight="700" fill="#25804C" font-family="system-ui">6 · Canlı doğrulama</text>
  <text x="110" y="268" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">/api/saglik 200, 3 svg</text>
  <line x1="440" y1="255" x2="416" y2="255" stroke="#1C3247" stroke-width="1.6" marker-end="url(#bi3-ok)"/>
  <line x1="230" y1="255" x2="206" y2="255" stroke="#1C3247" stroke-width="1.6" marker-end="url(#bi3-ok)"/>
  <text x="530" y="306" text-anchor="middle" font-size="10" fill="#BE4433" font-family="system-ui">sunucu tarafı CI yok</text>
  <text x="320" y="306" text-anchor="middle" font-size="10" fill="#BE4433" font-family="system-ui">unutulursa site eski kalır</text>
  <text x="110" y="306" text-anchor="middle" font-size="10" fill="#BE4433" font-family="system-ui">elle yapılan bir kontrol</text>
  <rect x="10" y="342" width="620" height="56" rx="10" fill="#FFFFFF" stroke="#BE4433" stroke-width="1.2" stroke-dasharray="5 4"/>
  <text x="320" y="363" text-anchor="middle" font-size="11" font-weight="600" fill="#1C3247" font-family="system-ui">Kapıların hepsi geliştiricinin elinde: ARCHITECTURE.md "Sunucu tarafı CI yok"</text>
  <text x="320" y="382" text-anchor="middle" font-size="10.5" fill="#5D7789" font-family="system-ui">kanca her klonda bir kez açılır: git config core.hooksPath tools/git-kancalari</text>
</svg>
```

### 11. Döngüyü kapatmak: kayıt ve yeni istek (geri besleme)
Yayın işin sonu değildir. Faz 15'te yayından üç dakika sonra üçüncü bir commit geldi: `0c1e706` (20:23:07)
canlıda ölçülen sayıları belgelere yazdı. README'de 38 olan çalışma metni sayısı 42 oldu, `ARCHITECTURE.md`
ve `docs/kurulum-site.md`'de site haritası 112'den 116'ya çıktı, plandaki 15.6 kutusu işaretlendi ve yanına
hangi commit'lerin, hangi kontrollerle yayına çıktığı yazıldı.

Bu commit küçük ama önemlidir, çünkü §7(d)'deki belge sapmasının sebebini ortadan kaldırır. Sapma, kod ya
da içerik değişip belgenin eski kalmasıyla oluşur. Sayıyı yayından hemen sonra, ölçerek güncellemek
sapmayı doğduğu anda yakalar.

Kayıt iki yere daha gider ve ikisi de bilerek depo dışındadır. AGENTS.md, anlamlı bir iş bitince ikinci
beyin notlarına yazmayı ister; eşik sorusu "üç ay sonraki okuyucu bunu bilmek ister mi?" sorusudur. Oturum
defterleri (`thoughts/ledgers/`) sunucu ayrıntısı içerdiği için git dışında tutulur. Herkese açık bir depoda
bu ayrım zorunludur: işin "nasıl"ı ve işletme ayrıntısı depo dışında, "ne" ve "neden"i depoda kalır.

Ve döngü kapanır. Planın 15.7 satırı yayından önce, plan yazılırken ertelenmiş küçük eklemeler olarak
girmişti (§4; `01242df`'deki planda kutusu boş): spec şablonuna GIVEN/WHEN/THEN, `harness-mekanigi`'ne alt
ajan bölümü, `model-ve-caba`'ya yerel model ödünleşimi (trade-off), atölyeye yeni alıştırmalar ve "Hafta
12'ye SokratAI deposunda bir işin yolu". Yayından sonra bu satır ele alınınca bir sonraki işin isteği olur.
Şu an okuduğun metin o satırın ürünüdür; yani Diyagram 1'deki kesikli ok seni burada, bu metnin başına
getiriyor.

### 12. İkinci, kısa bir iplik: Faz 14
Aynı düzenin aynı gün sabahki örneği Faz 14'tür (`docs/exec-plans/completed/faz-14-turkce-dil-duzeltmesi.md`).
İstek kısaydı: tüm yazıları oku, anlam kaybını ve çeviri kokusunu düzelt, cümle içindeki uzun çizgileri
kaldır, adım adım ilerle. Yol şöyle işledi:

- **Ölçüm (analiz):** başlangıçta (HEAD `b6ac8f9`) dersler, kaynak metinleri ve atölye için dosya, kelime ve
  uzun çizgi sayıları tabloya döküldü; kaynak metinlerinde 1.849 uzun çizgi vardı. Mülakat içeriği kapsam
  dışı bırakıldı ve bu yazıldı.
- **Kural (tasarım):** işe başlamadan önce `docs/yazim-kilavuzu.md` yazıldı. Kılavuz yalnız "uzun çizgi
  kullanma" demez; çizginin işlevine göre neyle değiştirileceğini tablo olarak verir. Bağlayıcı bir kural,
  bir ajanın tutarlı karar verebilmesi için gereken şeydir.
- **Yapı bekçisi (test):** bir denetim betiği her düzeltilmiş dosyayı HEAD ile karşılaştırdı: kod ve SVG
  işaretlemesi, bağlantılar, başlık yapısı, quiz'in doğru şıkkı, görev sayısı ve türü değişmemeli. Sebep
  somuttu: ilerleme görev sırasına göre tutulur ve görev türü görev cümlesindeki kelimeden çıkar
  (`app.js` `gorevTipiCikar`). Bir cümleyi güzelleştirirken "oku" fiilini "incele" yapan ajan, öğrencinin
  ilerlemesini bozardı. Kalıcı bekçi olarak `IcerikYazimKurallariTest` eklendi.
- **İnceleme:** Codex iki eski hata buldu: `QuizUretimService`'in null soru listesinde çökmesi ve
  `KitapService`'in ham AI yanıtını log'a yazması. Bir bulgu daha kullanım satırıyla ilgiliydi: boş ya da
  süzülmüş yanıtta kullanım satırı artık hata fırlatılmadan önce yazılıyor (+1 test). Hepsi aynı fazda kapandı.
- **Yayın:** `f3b4fc6` içerik (119 dosya), `f59b992` kod ve belge; aynı ayrım. `./mvnw clean verify` 537
  test yeşil; sızıntı taraması temiz; Redeploy; canlıda `/hafta/1/gun/1` yeni metinle ve uzun çizgisiz.
- **Plan kaydı:** plan dosyası iş bittikten sonra doğrudan `completed/` klasöründe yazıldı (`f59b992`).

Faz 14'ün Faz 15'e öğrettiği tek şey şudur: **kural önce yazılır, sonra uygulanır, sonra testle korunur.**
Faz 15'teki dört metnin uzun çizgisiz yazılabilmesi, birkaç saat önce yazılan kılavuz ve test sayesindedir.
Bir fazın çıktısı, bir sonrakinin harness'ı (koşum takımı) olur.

### 13. Kendi bitirme projen için kontrol listesi
Aşağıdaki listeyi kendi projene kopyala. Her satırın yanına bir dosya yolu ya da commit hash'i yazamıyorsan
o adım yapılmamış sayılır.

1. **İstek yazılı mı?** Kim istedi, ne zaman, hangi sözcüklerle? Sınırlayıcı ilkeler (ne yapılmayacak) ve
   ertelenenler gerekçeleriyle yazıldı mı?
2. **Boşluk analizi var mı?** Mevcut durum "güçlü, kısmi, yok" gibi bir tabloyla, her satır bir dosyaya
   bağlanarak çıkarıldı mı?
3. **Plan dosyası var mı?** Alt fazlar, her fazın bitiş kriteri, bağlayıcı kurallar ve kapsam dışı yazılı
   mı? Plan yalnız ona bakarak işi sürdürmeye yetiyor mu?
4. **Paralel iş yalıtılmış mı?** Her ajan ya da kişi yalnız kendi dosyasında mı çalışıyor? Parçaları
   birleştiren adım planda var mı?
5. **Mekanik denetim kalıcı mı?** Biçim kuralları bir testte mi, yoksa yalnız geçici bir betikte mi?
6. **Bağımsız kontrol yapıldı mı?** Yazmayan bir göz, iddiaları kaynağa karşı denetledi mi?
7. **Her kod bulgusu önce kırmızı bir testle mi kanıtlandı?** Sıranın kanıtı nerede: ayrı commit mi,
   inceleme notu mu?
8. **İnceleme bulguları yeniden üretildi mi?** Üretilemeyen bulgu bir testle sabitlendi mi?
9. **Bilinçli riskler ADR'de mi?** Risk, gerekçe, reddedilen seçenekler ve yeniden açma koşulu yazılı mı?
   Kararı kim verdi?
10. **Belgeler kodla aynı mı?** README, mimari belge ve güvenlik belgesi bu değişiklikten sonra hâlâ doğru mu?
11. **Yayın kapıları hangileri ve hangisi gerçekten koştu?** Testler, tarama, elle adımlar. Atlanabilen
    kapıyı adıyla yaz.
12. **Canlı doğrulamanın beklenen değerleri önceden hesaplandı mı?** "200 döndü" yetmez; ne dönmeliydi?
13. **Ölçülen sonuç belgelere işlendi mi, plan kutuları güncellendi mi?**
14. **Sıradaki istek yazıldı mı?** İş bitince açılan yeni sorular planın açık satırında mı?

Hafta 12 Gün 5'in üç sunum sorusunu bu listenin üstüne koy: ne karar verdim (9. satır), neyi feda ettim
(reddedilen seçenekler, ertelenenler), yanılırsam nasıl geri dönerim (ayrı commit, yeniden açma koşulu).

### 14. Dürüst boşluklar
Bu depo örnek olarak iyi, ama eksiksiz değil. Aşağıdakilerin her biri bir dosyadan doğrulandı:

- **Sunucu tarafı CI yok.** Depoda `.github/` dizini ya da başka bir CI tanımı yok. `ARCHITECTURE.md`
  bunu `01242df`'den beri açıkça yazar. Bütün kapılar geliştiricinin makinesinde koşar.
- **Yerel kancalar atlanabilir.** `git push --no-verify` pre-push kancasını devre dışı bırakır. Kanca klonla
  gelmez: her klonda `git config core.hooksPath tools/git-kancalari` bir kez çalıştırılmalıdır (AGENTS.md
  "Kilit"). `docs/tech-debt-tracker.md` kancanın bir sınırını kendisi de yazar: uzaktaki sızıntılı bir
  etiketi silmek `--no-verify` ister.
- **Tek geliştirici.** AGENTS.md'deki iki OVERRIDE bunu açıkça söyler: ikinci insan gözden geçirici yok,
  yerine iki AI inceleyici var. İki AI inceleyici bir insanın yerini tam tutmaz; bağımsızlıkları sınırlıdır.
- **OpenAPI belgesi yok.** `pom.xml`'de `springdoc` ya da başka bir OpenAPI bağımlılığı yok; uçların
  sözleşmesi README'deki tablodur. [`api-sozlesme-once.md`](api-sozlesme-once.md) bunu "depo ne sözleşme
  önce ne de belge üreten kod önce çalışıyor" diye tespit eder. §7(a)'daki 400/404 değişikliği bu yüzden
  README tablosuna elle yazıldı.
- **Doğrulama betikleri depoda değil.** Faz 14 ve Faz 15'in denetim betikleri oturum için geçiciydi;
  depoda kalan bekçi yalnız `IcerikYazimKurallariTest`'tir. SVG ve marker kuralları için kalıcı bir test yok.
- **"Önce kırmızı" git'ten kanıtlanamaz.** Test ve düzeltme aynı commit'te; sıranın kaydı plandaki cümledir.
- **Redeploy elle yapılır.** autoDeploy kapalı; adım unutulursa depo ile site ayrışır ve bunu bildiren
  bir alarm yok. Canlı doğrulama da elle yapılan bir kontrol listesidir.
- **İş sürecinin kaydı büyük ölçüde depo dışında.** Planın Yöntem satırı ajan sayısını ve derleme yasağını
  yazar; ama hangi bulgu ne zaman çıktı, hangi taslak reddedildi, hangi adım ne kadar sürdü: bunlar oturum
  defterinde ve ikinci beyin notlarındadır, herkese açık depoda değil.

Bu boşlukların bazıları bilinçli kararlardır (elle Redeploy, depo dışı defter), bazıları tek kişilik
projenin doğal sınırıdır (insan inceleyici), bazıları da düpedüz açık iştir (kalıcı SVG testi, CI). Bitirme
projende de bu üç türü ayırarak yaz.

### 15. ⚠️ ZORUNLU ŞERH: kendi başarısını anlatan depo yanlı bir kaynaktır
Bu metin bir deponun kendi geçmişini, o depoyu kuran düzenin içinden anlatıyor. Bunu okurken üç yanlılığı
aklında tut.

**Kendi hikâyesini anlatan kaynak.** Plan dosyası, ADR ve commit mesajları işi yapan taraf tarafından
yazıldı. "Önce kırmızı, sonra yeşil", "yüksek önemde hata yok", "sızıntı taraması temiz" cümleleri doğru
olabilir; ama bu metin onları bağımsız bir kanıtla değil, aynı tarafın kaydıyla doğruluyor. Bir şirketin
kendi ürününü anlatan raporu nasıl okuyorsan bu depoyu da öyle oku: dosya ve kod gibi kontrol
edilebilen iddialara güven, süreç anlatısına temkinle yaklaş.

**Hayatta kalan örnek (survivorship bias).** Burada yalnız yayına çıkan ve iyi biten bir iş anlatılıyor.
Reddedilen taslaklar, yanlış yöne giden ajan çalışmaları, geri alınan değişiklikler commit geçmişinde
görünmez; çoğu hiç commit olmadı. "Bu düzen işe yarıyor" sonucunu tek bir başarılı fazdan çıkarmak, yalnız
dönen uçakların yara izlerine bakarak zırh tasarlamaya benzer. Düzenin değeri, başarısız işlerde ne kadar
erken uyarı verdiğiyle ölçülür ve o veri burada yok.

**Tek kişilik düzen ekip için ne kanıtlamaz.** Bu depoda kararı veren, kodu inceleyen ve yayına çıkaran
aynı kişidir; AI inceleyiciler onun talimatıyla çalışır. Bir ekipte üç zorluk eklenir ve bu depo hiçbirini
sınamaz: aynı dosyaya dokunan iki insan, inceleme bekleyen bir kuyruk ve "bu riski kabul ediyorum" diyecek
yetkinin kimde olduğu. Burada ADR'deki "kullanıcı kararı" satırı tek bir kişinin onayıdır; ekipte aynı
satır bir sahiplik ve yetki sorusudur. Hafta 12 Gün 2'deki ekip AI anlaşması bu boşluğu doldurmak içindir.

Bu üç şerh düzeni geçersiz kılmaz. Sadece neyi kanıtladığını sınırlar: bu depo, tek bir geliştiricinin AI
ajanlarıyla izlenebilir ve geri alınabilir bir iş akışı kurabileceğini gösterir. Aynı akışın bir ekipte,
baskı altında ve başarısız işlerde de dayanacağını göstermez. Onu kendi projende ölçeceksin.

### Bu programdaki ilgili kaynaklar
- Faz 15'in dört metni (bu yolun 4–7. adımlarında üretilen metinler):
  [`test-kalitesi-ai-cagi.md`](test-kalitesi-ai-cagi.md) (önce kırmızı test, bekçinin bekçisi, mutasyon),
  [`tehdit-modelleme-stride.md`](tehdit-modelleme-stride.md) (GA riski bulgusu, kabul kararının biçimi),
  [`api-sozlesme-once.md`](api-sozlesme-once.md) (400 ve 422 ayrımı, OpenAPI yokluğu),
  [`teslimat-hatti-gozlemlenebilirlik.md`](teslimat-hatti-gozlemlenebilirlik.md) (yerel kapılar, CI yokluğu,
  sağlık yoklamaları).
- [`harness-mekanigi.md`](harness-mekanigi.md) §3 (alt ajanlar ve izole bağlam), §5.1–5.3 (doğrulama kapısı,
  ajanın kendi yargıcını düzenleyememesi, düzeltmeyi kurala çeviren cırcır).
- [`hafta12-liderlik-sablonlari.md`](hafta12-liderlik-sablonlari.md): spec taslağı, AI çağında kod incelemesi
  kontrol listesi, ekip AI anlaşması; §13'teki listenin ekip sürümü.
- [`ajan-mimarisi-desenleri.md`](ajan-mimarisi-desenleri.md): aynı modelin kopyalarıyla oylamanın neden
  bağımsız teyit olmadığı; §8'deki iki farklı inceleyicinin gerekçesi.
- [`hafta12-gorsel-ozet.md`](hafta12-gorsel-ozet.md): haftanın görsel özeti.
- Dersler: Hafta 2 Gün 2 (ExecPlan klasörleri), Hafta 3 Gün 1–2 (spec anatomisi, plan modu ve ExecPlan),
  Hafta 1 Gün 4 (kendini değerlendirme tuzağı), Hafta 12 Gün 3 (AI çağında kod incelemesi kültürü),
  Hafta 12 Gün 5 (capstone zinciri).

## Öz-sınav (kendini test et)
1. Bu metinde her SDLC aşaması için sorulan üç soru nedir (aşama, yapıt, kapı)? Yapıtı olmayan bir aşama
   neden "yapılmamış" sayılır ve AI ajanıyla çalışırken bu neden daha da önemlidir?
2. Faz 15 isteğindeki "ilke" satırı ne tür bir gereksinimdir? Kendi projenden bir örnek ver.
3. Boşluk analizi tablosunun üç işlevi nedir? Bir ajanın yaptığı boşluk analizini nasıl denetlersin?
4. Dört metni dört ayrı dosyaya ve ayrı ajanlara vermenin faydası ve bedeli nedir? Bedel planın hangi
   adımında ödendi?
5. Mekanik denetim ile bağımsız olgu kontrolü hangi farklı soruları cevaplar? Yazan ajanın kendi metnini
   kontrol etmesi neden yetmez?
6. `POST /api/gorev/durum` düzeltmesinde müfredat denetimi neden controller'da değil serviste? Bu
   değişiklik neden `TestIcerikYapilandirma`'yı gerektirdi?
7. `SemaTasinabilirlikTest`'teki `Locale.ROOT` hatası neden "bekçinin kendisi kör" diye anlatıldı?
   `kucukHarfliH2SozdizimiDeYakalanir` neyi kanıtlar?
8. Codex'in JSON null gövde sorusu karşısındaki iki kötü refleks ve doğru hamle nedir? Doğru hamle depoda
   hangi yapıtı bıraktı?
9. İyi bir risk kabulü kaydının dört parçasını ADR-0019 üzerinden say. `sessionStorage`'a geçmek neden
   azaltma sayılmadı?
10. Faz 15 yayınında dört kapı hangileridir? İçeriği ve kodu ayrı commit'lere koymanın üç faydasını yaz.
11. Canlı doğrulamada site haritasının 116 adres döndürmesi gerektiğini nasıl önceden hesaplarsın? Bu
    hesap neden önemlidir?
12. `0c1e706` commit'i neyi düzeltir ve belge sapmasıyla ilişkisi nedir?
13. Faz 14'ten Faz 15'e aktarılan ders nedir? Yapı bekçisi görev cümlelerini neden korumak zorundaydı?
14. **Şerh sorusu:** Bu metnin anlattığı akış "AI ajanlarıyla güvenli teslimatın kanıtıdır" diyen birine ne
    cevap verirsin? Üç yanlılığı adlandır ve tek kişilik düzenin ekip için sınamadığı üç zorluğu say.

### Cevap anahtarı (önce kendin cevapla, sonra bak)
1. Hangi aşamadasın, o aşama depoda hangi yapıtı bıraktı, adımın sonundaki kapı nedir? Yapıtı olmayan adımı
   sonradan kimse kanıtlayamaz. Ajanın konuşması silinir, bağlam sıkıştırılır; kalıcı olan yalnız depodaki
   dosyalardır.
2. Sınırlayıcı (ne yapılmayacağını söyleyen) bir gereksinimdir: eğitimin içeriği kullanılmaz, birincil
   kaynaklardan özgün yazılır, ad geçmez. Örnek: "mevcut API sözleşmesini kırmayacağız".
3. Belirsizliği çözer ("4 metin" hangileri), kapsam dışını görünür kılar ("Güçlü" satırı), işin sonunda
   ölçüt olur. Her satır için mevcut dosyayı açıp okuyarak; dosya adından çıkarım yetmez.
4. Fayda: çakışma yapısal olarak imkânsız, iş paralel yürür. Bedel: hiçbir ajan bütünü görmez (tekrar,
   tutarsız bağlantı). 15.5 denetim adımında ve kardeş metin bağlantılarında ödendi.
5. Mekanik denetim biçimi (uzun çizgi, üç SVG, CSP, XML, marker), olgu kontrolü anlamı (iddia depoyla aynı
   mı) denetler. Yanlış anlamayı yazan ajan kontrolde de aynı yanlışla okur.
6. MCP aracı da aynı servisi çağırır; controller'daki denetim MCP yolunu açık bırakırdı. Servis artık
   müfredatı okuduğu için dilim testleri bir müfredat ister; elle düzenlenen gerçek `content/`'e bağlanmak
   ilgisiz testleri kırılgan yapardı, bu yüzden sabit test müfredatı.
7. Bekçi, Türkçe yerelde `toUpperCase()` "i"yi "İ" yaptığı için küçük harfli H2 sözdizimini göremiyordu;
   kural vardı ama hiçbir şeyi yakalamıyordu. Yeni test bilerek hatalı küçük harfli SQL verir ve bekçinin
   onu yakaladığını gösterir: bekçinin bekçisi.
8. Kötü refleksler: var olmayan hata için ölü null denetimi eklemek; "yanlış alarm" deyip unutmak. Doğru
   hamle: davranışı yeniden üretmek ve testle sabitlemek. Yapıt:
   `ProgramControllerTest.gorevDurumundaNullGovde400_500Degil`.
9. Risk (aynı origin'deki betik anahtarı okuyabilir), gerekçe (tek üçüncü taraf betik, harcama limiti
   önerisi), reddedilen seçenekler (sohbette GA'yı yüklememek, GA'yı kapatmak), yeniden açma koşulu (başka
   üçüncü taraf betik). `sessionStorage`'ı da aynı origin'deki betik okur.
10. Yerel `./mvnw verify`, ayrı commit'ler, pre-push sızıntı taraması, elle Redeploy ve canlı doğrulama.
    Faydalar: kolay inceleme, ayrı geri alma, AGENTS.md'nin içerik ile kodu karıştırmama kuralına uyum.
11. Ana sayfa + `/dersler` + 12 hafta + 60 gün + 42 kaynak = 116. Beklenen değer önceden bilinirse "bir sayı
    döndü" yanılgısı ortadan kalkar; eksik bir sayfa hemen görünür.
12. Canlıda ölçülen sayıları (42 metin, 116 adres) README, `ARCHITECTURE.md`, `docs/kurulum-site.md` ve plana
    işler. Sapma belgenin değişiklikten geride kalmasıdır; ölçer ölçmez yazmak sapmayı doğduğu anda kapatır.
13. Kural önce yazılır, sonra uygulanır, sonra testle korunur; bir fazın çıktısı sonrakinin harness'ı olur.
    İlerleme görev sırasına göre tutulur ve görev türü cümledeki fiilden çıkar (`gorevTipiCikar`); cümleyi
    değiştiren ajan öğrencinin ilerlemesini bozabilirdi.
14. Akış izlenebilir ve geri alınabilir bir düzen kurulabildiğini gösterir, güvenliği kanıtlamaz. Yanlılıklar:
    kendi hikâyesini anlatan kaynak, hayatta kalan örnek, tek kişilik düzen. Sınanmayanlar: aynı dosyaya
    dokunan iki insan, inceleme kuyruğu, risk kabul yetkisinin kimde olduğu.

## Kaynaklar
**Depo (SokratAI, herkese açık):**
- `docs/exec-plans/completed/faz-15-sdlc-bosluk-metinleri.md`: istek, ilke, boşluk analizi, alt fazlar 15.0–15.7,
  15.5 bulguları ve kapanışları, 15.6 yayın kaydı.
- `docs/exec-plans/completed/faz-14-turkce-dil-duzeltmesi.md`: ölçüm tablosu, yapı denetimi, Codex bulguları,
  yayın, geçici betik notu.
- Commit'ler: `2978fe2` (Faz 15 içerik), `01242df` (Faz 15 kod, test, belge), `0c1e706` (yayın sonrası
  sayılar), `f3b4fc6` (Faz 14 içerik, 119 dosya), `f59b992` (Faz 14 kod, belge, yazım testi).
- `AGENTS.md`: "Komutlar", "Sınırlar", "Repo ve yayın", "PR / commit kuralları" (iki OVERRIDE).
- `ARCHITECTURE.md` "Doğrulama" (sunucu tarafı CI yok); `README.md` uç tablosu ve hata kodları.
- `docs/adr/0019-google-analytics-4-ve-seo.md` "Sonuçlar" (kabul edilen GA riski); `docs/SECURITY.md`.
- `docs/kurulum-site.md` §10.1, §10.4, §10.6, §10.7; `docs/yazim-kilavuzu.md`; `docs/tech-debt-tracker.md`.
- `tools/git-kancalari/pre-push`, `tools/sizinti-tara.sh`, `tools/sizinti-tara-test.sh`.
- `src/main/java/tr/velzon/aiogretmen/web/ProgramController.java`, `.../service/IlerlemeService.java`,
  `.../web/HataYonetimi.java`, `.../mcp/OgretmenMcpAraclari.java`.
- Testler: `web/ProgramControllerTest`, `service/IlerlemeServiceYarisTest`, `service/TestIcerikYapilandirma`,
  `service/KullaniciIzolasyonTest`, `repo/SemaTasinabilirlikTest`, `service/QuizUretimServiceTest`,
  `IcerikYazimKurallariTest` (hepsi `src/test/java/tr/velzon/aiogretmen/` altında).
- `content/hafta-12/gun-5.md` (capstone zinciri), `content/hafta-03/gun-2.md`, `content/hafta-02/gun-2.md`.

**Dış kaynaklar:**
- **Git belgesi, `git push`:** `--no-verify` seçeneğinin pre-push kancasını atlatması.
  https://git-scm.com/docs/git-push
- **Git belgesi, `githooks`:** `core.hooksPath` ve pre-push kancasının çalışma biçimi.
  https://git-scm.com/docs/githooks
- **Michael Nygard, "Documenting Architecture Decisions"** (Cognitect blogu, 15 Kasım 2011): ADR biçiminin
  ilk tarifi (bağlam, karar, durum, sonuçlar).
  https://cognitect.com/blog/2011/11/15/documenting-architecture-decisions

*Uyarlama notu:* Bu metin bir çeviri değil, SokratAI deposunun kendi kayıtlarından yazılmış bir vaka
çalışmasıdır. Depoya dair her iddia ilgili dosya ve `git show` çıktısı okunarak doğrulandı. Depoda kaydı
olmayan süreç ayrıntıları (taslaklar, reddedilen denemeler, zamanlama) için "kaydı yok" denildi; oturum defteri ve ikinci beyin
notları depo dışındadır ve alıntılanmadı.
