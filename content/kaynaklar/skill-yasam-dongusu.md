---
baslik: "Skill'in Yaşam Döngüsü: Yaz, Ölç, Kes, Emekliye Ayır (Uber'in Ayda 1 Milyon Çağrılık Deneyimi)"
yazar: "AI Öğretmen çalışma metni: Uber mühendislik blogundaki 'How Uber Evals 1 Million Agent Skill Invocations a Month' yazısından yola çıkan özgün özet"
tarih: "2026-12-11"
url: "https://www.uber.com/tr/en/blog/optimizing-ubers-agent-skills/"
dil: "Türkçe kavram özeti (diyagramlı)"
etiketler: 1,8
---

### Bu metin ne anlatıyor?
Bir skill (beceri dosyası), bir AI ajanına tek bir işi iyi yapmayı öğreten Markdown dosyasıdır: pull request
açmak, bir metrik deposunu sorgulamak, haftalık satış sunumunun taslağını çıkarmak gibi. Tek kişinin
bilgisayarında üç beş skill yazmak kolaydır. Binlerce kişinin binlerce skill yazdığı bir şirkette ise yeni sorular
çıkar: hangisi iyi, hangisi gereksiz, hangisi pahalı, hangisi sessizce bozuldu? Bu metin, Uber'in kendi
deneyimini anlattığı bir yazıdan yola çıkarak skill'in yaşam döngüsünü anlatıyor: nasıl dağıtılır, kullanımı
nasıl ölçülür, kalitesi nasıl sınanır (eval), gereksiz olup olmadığı nasıl anlaşılır (ablasyon), maliyeti nasıl
düşürülür ve bozulduğunda ajan bunu nasıl kendisi bildirir. Sayıların hepsi Uber'in kendi iç ölçümüdür; şerhi
buna göre oku.

### Bu metinde geçen temel terimler
- **Skill:** ajana tek bir iş akışını öğreten, adı, açıklaması (description) ve talimat gövdesi olan bir dizin;
  yanında betik ve başvuru dosyaları da olabilir. Ayrıntısı: [`harness-mekanigi.md`](harness-mekanigi.md) §2.
- **Eval (değerlendirme):** bir değişikliğin işi iyileştirip iyileştirmediğini ölçen sınama seti.
- **Yörünge (trajectory):** ajanın bir görevi yaparken attığı adımların dizisi: hangi aracı, hangi sırayla
  çağırdığı. Yörünge eval'i sonuca değil, bu yola bakar.
- **Ablasyon (ablation):** bir parçayı çıkarıp aynı sınamayı yeniden koşarak o parçanın katkısını ölçmek.
- **Gürültü bandı (noise band):** hiçbir şey değiştirmeden iki kez koşulan aynı sınamanın sonuçları arasındaki
  doğal fark. Bu bandın içinde kalan bir iyileşme ölçülmüş sayılmaz
  ([`harness-bakimi-olcum.md`](harness-bakimi-olcum.md) §7).
- **Papercut (kâğıt kesiği):** tek başına küçük ama tekrar ede ede vakit ve token yiyen sürtünme; burada,
  ajanın takıldığı yeri yapılandırılmış bir raporla bildirmesi.

## Neden bu özet
Program skill'in **ne olduğunu** ve **tek bir skill'in nasıl ölçüleceğini** anlatıyor:
[`harness-mekanigi.md`](harness-mekanigi.md) §2'de `description` alanı, skill seçiminin yakın ıskalarla
sınanması ve skill'li/skill'siz eşleştirilmiş koşu var. Code Mode da
[`harness-karsilastirma.md`](harness-karsilastirma.md)'de kısa bir not olarak geçiyor. Eksik olan, **ölçek**
tarafı: binlerce skill'in dağıtılması, eval setinin nasıl karıştırılacağı, yörünge eval'i, skill maliyetinin
nasıl ölçüleceği ve ajanın kendi takıldığı yeri raporlaması. Uber'in yazısı bunların hepsini somut sayılarla
anlatan nadir bir saha raporu. Sayılar bağımsız değil, ama yöntemler herkesin kendi sisteminde tekrar
edebileceği türden.

---

## Türkçe çalışma metni

### 1. Ölçek: bir yılda 1 skill'den 5.000'e
Uber'in ortak skill pazarı Ekim 2025'te 1 skill ile başlamış, bir yılda 5.000'i geçmiş. Binlerce kişi skill
yazmış ve ajanlar tek bir ayda skill'leri 1 milyondan fazla kez çağırmış. Yazar şirket içinde dört ajan
ortamından söz ediyor: Claude Code, Codex, OpenCode ve Uber'in kendi iç ajanı.

Skill'in yükleme düzeni, bu kadar çok skill'in neden taşınabildiğini açıklar. Ajan bir skill'i üç aşamada yükler:

- **Her zaman yüklü:** ad ve açıklama, yaklaşık 100 token. Ajan skill'in o işe uyup uymadığına buna bakarak karar
  verir.
- **Skill çalışınca:** talimat gövdesi; Uber bunu 500 satırın altında tutuyor.
- **İhtiyaç olunca:** betikler ve başvuru dosyaları; yalnız onlara ihtiyaç duyan adım okur.

Yani binlerce skill'in her biri başlangıçta yalnız kısa bir açıklama kadar yer kaplar. Bu açıklamanın neden bu
kadar önemli olduğunu (ajanın skill'i bulup bulmaması ona bağlıdır) [`harness-mekanigi.md`](harness-mekanigi.md)
§2 anlatıyor.

### 2. Dağıtım: tek depo, üç kademe
Uber skill'leri tek bir **Git deposunda** toplamış. Gerekçe sade: sürüm kontrolü her skill'e zaten bir sahip, bir
inceleme ve bir geçmiş verir. Depoda üç kademe var; skill yukarı çıktıkça kalite ve verim beklentisi de artıyor:

| Kademe | Kim yayınlar | Beklenti |
|---|---|---|
| **Alan (domain)** | Her ekip kendi alanını açar, kendi gözden geçiricilerini adlandırır; tek akran onayı ve CI kontrolüyle yayınlar | Merkezi bir ekibi beklemeden hızlı yayın |
| **Çekirdek (core)** | Yaygın kullanılan skill buraya taşınır | Önerilir, test edilir, bir ekip bakımını üstlenir; her değişikliği platform ekibi inceler |
| **Her zaman açık (always-on)** | Herkes için açık yaklaşık 100 skill | Yeni çalışan ilk gün skill'lerle başlar: pull request, kod incelemesi, araç erişimi, veri analizi, sohbet |

Bir skill'in bir üst kademeye geçmesi için eval sisteminden ve kalite/kullanışlılık kontrollerinden geçmesi
gerekiyor. Ayrıca Uber, her ajanın skill'i kendine göre tanımlayıp kurmasından doğan farkları tek bir komut
satırı aracında (`aifx`) topluyor: bir kişi skill'i bir kez kuruyor, araç onu hangi ajan açılırsa onun
yapılandırmasına yazıyor. Yapılandırma katmanlar hâlinde birleşiyor (şirket varsayılanı, ekip, depo, çalışma
dizini, kullanıcı, yerel geçersiz kılma) ve sonraki katmanlar eklenti **ekler, hiç çıkarmaz.** Böylece bir depo,
içinde çalışan herkesin ihtiyaç duyduğu eklentileri ilan edebiliyor.

### 3. Kullanımı ölçmek: istem metni olmadan
Ajanlardan kullanım verisi, hook'lar (kanca: belirli olaylarda kendiliğinden çalışan betik) içinden
OpenTelemetry ile toplanıyor. Hook oturum başlangıcı ya da araç çağrısı gibi olayları gönderiyor. Araç bir
skill ise olay şunları kaydediyor: hangi skill, hangi sürümü ve **onu ajan mı seçti, yoksa kullanıcı komutunu
kendisi mi yazdı.** Olaylar istem metni ve dosya içeriği **taşımıyor.**

Bu olaylardan her skill için 12 ölçü hesaplanıyor; aralarında kullanıcı sayısı, geri dönme oranı (retention),
maliyet, gecikme ve hatalar var. Yazarlar bunları skill'in kendi sayfasında görüyor.

İki ayrıntı bu programın diliyle önemli: "ajan mı seçti, kullanıcı mı çağırdı" ayrımı, skill seçiminin (routing)
ne kadar iyi çalıştığının ham verisidir. İstem metninin toplanmaması ise gözlemlenebilirlikle gizlilik arasındaki
dengenin bilinçli bir seçimidir ([`evals-llm-observability.md`](evals-llm-observability.md) §5).

### 4. Kalite: önce şartname, sonra linter
**Şartname önce.** Modeller ve harness'lar hızla değişiyor; Uber skill'in uygulaması değişse de niyetinin
korunmasını istiyor. Bu yüzden her skill bir şartnameyle (spec) başlıyor: amacı, çıktıları, zorunlu ya da yasak
araç eylemleri, hedeflediği ajanlar ve modeller. Yazma aracı `SKILL.md`'yi ve sınama istemlerini bu şartnameden
üretiyor ve bir model ya da ajan değişince yeniden üretiyor.

**Linter.** İyi skill'i neyin iyi yaptığını, neyin sorun çıkardığını, araştırma makalelerini ve model prompt
rehberlerini geç/kal kontrolleri olan bir linter'a (biçim denetleyicisi) damıtmışlar. En yararlı üç kontrol:

1. Adımlar numaralı; her adımın tek bir amacı ve en azından yumuşak bir doğrulama yolu var.
2. Her adım somut bir komut veriyor ve bir sonraki adıma geçmeden sonucunu kontrol ediyor.
3. Skill'in bir hata kurtarma bölümü var: hataların ve çözümlerinin tablosu. "Tekrar dene" sayılmıyor.

Burada [`harness-anti-desenleri.md`](harness-anti-desenleri.md) ile bir gerilim var: o metin "modele sabit adım
sırası dayatma" diyordu. İkisi farklı şeylerden söz ediyor. Anti-desen, modelin kendi çözebileceği bir işi
insanın adım adım kalıba sokmasıydı. Buradaki skill'ler ise çoğu zaman modelin kendi başına bilemeyeceği bir iç
süreci (bir şirketin dağıtım akışı, bir iç sorgu aracı) anlatıyor. Hangisinin doğru olduğu yine aynı yolla
anlaşılır: ölçerek (§6).

### 5. Eval seti: altın vaka, gerçek istem, yazarın yargısı
Uber kullanıcı geri bildirimine dayanmaktan sistematik sınamaya geçmiş. Bir skill'in eval setine önerdiği karışım:

- **Yaklaşık %5 altın vaka (golden case):** sabit girdi, beklenen çıktı, araçlar taklit (mock) edilmiş.
- **%80 gerçek istem:** kullanıcılardan gelen istemler; **yörüngeye** göre puanlanıyor.
- **%15 yazarın yargısı:** skill yazarının kendi kurduğu ve kendisinin değerlendirdiği vakalar.

**Yörünge eval'i sonuca bakmaz;** ajanın ne yapmaya çalıştığına ve neden yaptığına bakar. Beklenen MCP'yi ya da
akışı kullandı mı? Tabloyu sorguladı mı, belgeyi okudu mu? Hata kurtarma talimatlarına baktı mı? Uber bir
değişikliği hem sonuç hem yörünge puanıyla değerlendiriyor. Gerekçe açık: doğru cevaba yanlış yoldan (yanlış
tablodan, şans eseri) varmış bir ajan bir sonraki sefer aynı şansa sahip olmayabilir.

**Temiz oda.** Eval'ler üç ayrı ortamda koşuyor: arka plan ajan platformu, yönetilen bir ajan sandbox'ı ve uzak
geliştirme makineleri. Temiz oda, yazarın dizüstü bilgisayarına olan gizli bağımlılıkları yakalıyor. Yazarların
deyişiyle "benim makinemde çalışıyor" diyen her geliştirici gibi: bazı skill'ler belirli dosya yollarını, önbelleğe
alınmış belgeleri ya da belirli işletim sistemi araçlarını varsayıyormuş.

**%100'e kuşkuyla bak.** Yazının en öğretici cümlelerinden biri: koşuların %70-90'ını geçen eval'ler, %100 geçenlerden
daha yararlı olabiliyor. Cevaplar değişir, yargıçlar da değişir; %100 geçen bir eval, cevaptaki **anlamlı**
değişiklikleri kaçırıyor olabilir. Bir eval koşusunun geçip geçmediğine karar vermek, neyin önemli olduğuna karar
vermektir: kelimeler birebir mi tutmalı, anlamı değiştirmeden ne değişebilir? Ajanlar bu ayrımı kendi başlarına
tutarlı yapamıyor; önemsiz ayrıntıya takılabiliyor ya da biçimi doğru olan bir cevaptaki ciddi bir uydurmayı
kaçırabiliyor. Bu yüzden LLM yargıç (LLM-as-judge), ancak insanların etiketlediği bir setle birlikte iyi çalışıyor.

```svg
<svg viewBox="0 0 660 330" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Bir skill'in eval seti: yaklaşık yüzde 5 altın vaka, sabit girdi ve beklenen çıktı, araçlar taklit edilmiş; yüzde 80 gerçek istem, yörüngeye göre puanlanır; yüzde 15 yazarın kendi kurup değerlendirdiği vakalar. Altta sonuç puanı ile yörünge puanı ayrımı: sonuç cevabın doğru olup olmadığına, yörünge doğru araçları doğru sırayla kullanıp kullanmadığına bakar. En altta not: koşuların yüzde 70 ile 90'ını geçen eval, yüzde 100 geçenden daha yararlı olabilir">
  <text x="330" y="24" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">Eval seti nasıl karıştırılır?</text>

  <rect x="16" y="46" width="33" height="44" fill="#D9822B"/>
  <rect x="49" y="46" width="502" height="44" fill="#186399"/>
  <rect x="551" y="46" width="93" height="44" fill="#25804C"/>
  <text x="300" y="74" text-anchor="middle" font-size="13" font-weight="700" fill="#FFFFFF" font-family="system-ui">%80 gerçek istem</text>
  <text x="597" y="74" text-anchor="middle" font-size="12" font-weight="700" fill="#FFFFFF" font-family="system-ui">%15</text>

  <text x="20" y="112" font-size="10.5" font-weight="700" fill="#D9822B" font-family="system-ui">%5 altın vaka</text>
  <text x="20" y="128" font-size="9.5" fill="#1C3247" font-family="system-ui">sabit girdi, beklenen çıktı,</text>
  <text x="20" y="142" font-size="9.5" fill="#1C3247" font-family="system-ui">araçlar taklit (mock)</text>
  <text x="300" y="112" text-anchor="middle" font-size="10.5" font-weight="700" fill="#186399" font-family="system-ui">kullanıcılardan gelen istemler</text>
  <text x="300" y="128" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">yörüngeye göre puanlanır</text>
  <text x="640" y="112" text-anchor="end" font-size="10.5" font-weight="700" fill="#25804C" font-family="system-ui">yazarın yargısı</text>
  <text x="640" y="128" text-anchor="end" font-size="9.5" fill="#1C3247" font-family="system-ui">yazar kurar, yazar puanlar</text>

  <rect x="16" y="160" width="304" height="96" rx="10" fill="#F2F6F9" stroke="#5D7789" stroke-width="1.4"/>
  <text x="168" y="184" text-anchor="middle" font-size="12" font-weight="700" fill="#1C3247" font-family="system-ui">Sonuç puanı</text>
  <text x="168" y="206" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">cevap doğru mu?</text>
  <text x="168" y="226" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">yanlış yoldan doğru cevap</text>
  <text x="168" y="242" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">burada fark edilmez</text>

  <rect x="340" y="160" width="304" height="96" rx="10" fill="#EAF1F7" stroke="#186399" stroke-width="1.6"/>
  <text x="492" y="184" text-anchor="middle" font-size="12" font-weight="700" fill="#186399" font-family="system-ui">Yörünge puanı</text>
  <text x="492" y="206" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">doğru araç, doğru sıra, doğru kaynak mı?</text>
  <text x="492" y="226" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">tabloyu sorguladı mı, belgeyi okudu mu,</text>
  <text x="492" y="242" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">hata kurtarma talimatına baktı mı?</text>

  <rect x="16" y="272" width="628" height="46" rx="8" fill="#FBF0DE" stroke="#B3402F" stroke-width="1.3"/>
  <text x="330" y="292" text-anchor="middle" font-size="11" font-weight="700" fill="#B3402F" font-family="system-ui">Koşuların %70-90'ını geçen eval, %100 geçenden daha yararlı olabilir:</text>
  <text x="330" y="309" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">hep geçen bir eval, cevaptaki anlamlı değişiklikleri kaçırıyor olabilir.</text>
</svg>
```

### 6. Ablasyon: skill gerçekten işe yarıyor mu?
Uber, sık kullanılan skill'leri ayrı bir sınama ortamında, aynı gerçek istemlerle **bir kez skill'le, bir kez
skill'siz** yeniden koşuyor; kör bir yargıç (hangi cevabın skill'li olduğunu bilmeyen bir model) daha iyi cevabı
seçiyor. Skill'in yalnız bir parçasıyla da koşuyorlar ve skill'den **kelime çıkarmayı** da deniyorlar: yazarlara
göre modeller iyileştikçe fazla kelime performansı düşürebiliyor. Bu, [`harness-anti-desenleri.md`](harness-anti-desenleri.md)'nin
"modelin yolundan çekil" tezinin skill ölçeğindeki karşılığıdır.

Sonuçlar her skill için bir **kazanma oranı** ve %95 güven aralığıyla gösteriliyor. Grafikte her skill'in bir de
**gürültü bandı** var: aynı koşunun iki kez yapılmasında ne kadar fark çıktığı. Kazanma oranı bu bandın içinde
kalan bir skill, ölçülebilir bir fark yaratmıyor demektir.

Yazarlara göre çoğu durumda skill oturumu hem daha başarılı hem daha ucuz yapmış. En büyük kazanç, ajanın kolayca
bulamayacağı ya da anlayamayacağı bir şeyi veren skill'lerden gelmiş: iç belgelere erişim ya da veri ambarında
sorgu çalıştırma yolu gibi. Veri ambarı sorgusu skill'inin ablasyonunda skill'siz oturumlar:

- %13 daha fazla araç çağrısı yapmış,
- **altı kat** daha fazla araç hatası almış,
- %31 daha uzun sürmüş;
- karşılaştırmaların %87'sinde skill'li cevap kazanmış.

Bu bulgu bir sezgiyi doğruluyor: skill'in değeri, **modelin zaten bildiğini** tekrar etmesinde değil, **modelin
bilemeyeceğini** vermesindedir. Genel bir "iyi kod yaz" skill'i büyük olasılıkla gürültü bandında kalır; şirketin
iç sorgu aracını tarif eden skill ise kalmaz.

```svg
<svg viewBox="0 0 660 320" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Ablasyon ve gürültü bandı. Aynı gerçek istemler bir kez skill'le bir kez skill'siz koşulur, kör bir yargıç daha iyi cevabı seçer. Yatay eksen skill'li cevabın kazanma oranı, ortada yüzde 50 eşit çizgisi ve çevresinde gri gürültü bandı. Yazıdaki veri ambarı sorgusu skill'i yüzde 87 ile bandın çok dışında. İki varsayımsal örnek: B skill'i yüzde 56 ile bandın içinde, yani ölçülebilir fark yok; C skill'i yüzde 34 ile bandın altında, yani skill zarar veriyor">
  <text x="330" y="24" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">Skill'li ve skill'siz: kör karşılaştırma</text>
  <text x="330" y="44" text-anchor="middle" font-size="10.5" fill="#5D7789" font-family="system-ui">aynı gerçek istemler iki kez koşulur; hangisinin skill'li olduğunu bilmeyen yargıç birini seçer</text>

  <rect x="260" y="62" width="94" height="186" fill="#E5E9EE"/>
  <line x1="307" y1="62" x2="307" y2="248" stroke="#5D7789" stroke-width="1.2" stroke-dasharray="4 3"/>
  <text x="307" y="262" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">%50 (eşit)</text>
  <text x="307" y="278" text-anchor="middle" font-size="9.5" font-weight="700" fill="#5D7789" font-family="system-ui">gri: gürültü bandı</text>

  <line x1="160" y1="248" x2="600" y2="248" stroke="#5D7789" stroke-width="1"/>
  <text x="160" y="262" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">%25</text>
  <text x="600" y="262" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">%100</text>

  <text x="150" y="100" text-anchor="end" font-size="10.5" font-weight="700" fill="#1C3247" font-family="system-ui">veri ambarı sorgusu</text>
  <text x="150" y="114" text-anchor="end" font-size="9" fill="#5D7789" font-family="system-ui">(yazıdan)</text>
  <rect x="160" y="90" width="364" height="20" rx="3" fill="#25804C"/>
  <text x="532" y="105" font-size="11" font-weight="700" fill="#25804C" font-family="system-ui">%87</text>

  <text x="150" y="160" text-anchor="end" font-size="10.5" font-weight="700" fill="#1C3247" font-family="system-ui">skill B</text>
  <text x="150" y="174" text-anchor="end" font-size="9" fill="#5D7789" font-family="system-ui">(varsayımsal)</text>
  <rect x="160" y="150" width="182" height="20" rx="3" fill="#8A9BA8"/>
  <text x="404" y="165" font-size="10.5" fill="#1C3247" font-family="system-ui">%56: bandın içinde, fark yok</text>

  <text x="150" y="220" text-anchor="end" font-size="10.5" font-weight="700" fill="#1C3247" font-family="system-ui">skill C</text>
  <text x="150" y="234" text-anchor="end" font-size="9" fill="#5D7789" font-family="system-ui">(varsayımsal)</text>
  <rect x="160" y="210" width="53" height="20" rx="3" fill="#B3402F"/>
  <text x="404" y="225" font-size="10.5" fill="#B3402F" font-family="system-ui">%34: bandın altında, zarar veriyor</text>

  <rect x="16" y="288" width="628" height="26" rx="8" fill="#F2F6F9" stroke="#5D7789" stroke-width="1.1"/>
  <text x="330" y="305" text-anchor="middle" font-size="10.5" font-weight="700" fill="#1C3247" font-family="system-ui">Bandın içindeki skill'i silmek bir deneydir: çıkar, yeniden ölç (harness-bakimi-olcum §7).</text>
</svg>
```

### 7. Maliyet: bir skill'in bedeli nasıl ölçülür, nasıl düşürülür?
Cevabı iyileştiren bir skill'in de bedeli var: talimatları, araç çağrıları ve onların sonuçları ajanın bağlamına
girer ve oturumdaki **sonraki her tur** o bağlamın bedelini yeniden öder.

**Ölçme yöntemi.** Ajanlar bir oturumun o ana kadarki toplam maliyetini tutar ve telemetri bu toplamı belli
aralıklarla raporlar. Uber, bir skill çağrısından önce raporlanan son toplamı ve sonra raporlanan ilk toplamı
alıp çıkarıyor; fark o çağrının maliyeti. Skill başına günlük toplam, çağrı sayısına bölünerek "çağrı başına
maliyet" çıkıyor. Bu sayı skill'in okunmasını, sonraki turları ve o pencerede yapılan öteki araç çağrılarını da
içeriyor, yani kaba ama karşılaştırma için yeterli: aynı skill'in değişiklik öncesi ve sonrası.

**Dört kaldıraç:**

1. **Değişmeyen adımlarda LLM yerine kod.** Hiç değişmeyen adımlar betikte koşuyor; model her araç tanımını ve
   her sonucu okumak zorunda kalmıyor (Code Mode, aşağıda).
2. **Skill'i ucuz modelli bir işçide koşmak.** Skill tek bir alt ajan (subagent) başlatıyor ve modelini çağıran
   seçiyor: arama için küçük model, sonuçları ilişkilendirmek için en yetenekli model. Büyük araç sonucu işçinin
   bağlamında kalıyor, ana oturuma yalnız sınırlı bir özet dönüyor. Bir izleme (tracing) skill'inin çağrı başına
   maliyeti %46 düşmüş. Bir dağıtım skill'inde ise ilk hafta hiç düşüş görülmemiş; yazarlar bu yüzden her skill'i
   değişiklikten sonra ayrıca ölçtüklerini söylüyor.
3. **Skill yüklenirken betiği çalıştırmak.** Sonuç küçük ve her seferinde gerekiyorsa, betik skill yüklenirken
   çalışıyor ve çıktısı doğrudan isteme konuyor; bir model turu ortadan kalkıyor. Bir arama skill'i dört turdan üçe
   inmiş, ortalama maliyeti %32 düşmüş.
4. **Yoklamayı (polling) ana oturumdan çıkarmak.** En çok harcayan 20 oturumda bildirim turları harcamanın
   yaklaşık üçte biriymiş. Pull request izleme skill'inin yoklaması ucuz modelli bir arka plan ajanına taşınmış.

**Code Mode: yapabildiğin yerde kod.** Pek çok token aynı araç çağrılarına gidiyordu: sorgu çalıştır ve cevabı
oku, mesaj oku ve gönder, uzak kodda ara. Ajan yalnız sonucu istiyordu ama her şeyi modelin bağlam penceresinden
geçirmek zorundaydı. Varsayılan MCP kurulumu bunu ağırlaştırıyormuş, çünkü her aracın tam açıklamasını her
çağrıya yüklüyor: 100'den fazla araçla bu tanımlar, **kullanıcı daha bir şey yazmadan 50.000-70.000 token**
tutuyormuş. Uber bu akışları, araçları bir ağ geçidi üzerinden çağıran yardımcı betiklere taşımış; ajan her
sonucun yalnız ihtiyaç duyduğu kısmını okuyor. Bu betikler öteki skill'lerin adıyla başvurduğu paketlere dönüşmüş.
Bir de kural koymuşlar: skill ve eklentilerde araç sunucusu kuran `.mcp.json` dosyaları **engelleniyor.**

Bu son kural [`harness-bakimi-olcum.md`](harness-bakimi-olcum.md)'deki açılış bağlamı hesabının ölçekteki
hâlidir: her kurulu araç, kullanılmasa da her turda yer kaplar.

### 8. Ajan kendi takıldığı yeri bildirir: papercut
Bir skill binlerce sebeple bozulabilir: model güncellemesi talimatların okunuşunu değiştirir, bir araç bayrağını
(flag) değiştirir, harness skill'i çalıştırma biçimini değiştirir. Ajanlar ise **takıldıklarını bilir:** yardım
metninde yazan ama aracın reddettiği bir bayrak, hata olduğu hâlde 0 ile çıkan bir komut, eşleşmesi gerekirken boş
dönen bir sorgu. Bir geçici çözüm bulabilirler ama bunun için çok token ve değerli bağlam harcarlar.

Uber her ajana açık bir skill eklemiş: `log-papercut`. Ajan, sürtünme ya da hata gördüğünde istenmeden yapılandırılmış
bir rapor açıyor: **ne denedi, ne bekliyordu, ne oldu, ne düzeltir.** Raporlar tek bir panoda skill'e göre
gruplanıyor. Rapor gruplanıyor, önceliklendiriliyor, kök nedeni çıkarılıyor, düzeltiliyor, eval'den geçiyor ve
onaylanıyor; düzeltme yayına çıkınca ölçülüyor ve gerileme var mı diye bakılıyor, sonra kayıt kapanıyor. Yazıya
göre döngünün iki adımında bir insan devreye giriyor (hangileri olduğu metinde yazmıyor; onay doğal olarak
bunlardan biri). Yazarlara göre üç ayda binlerce papercut açılmış, yüzlercesi düzeltilmiş.
Örnek düzeltmeler:

- Pull request skill'i commit mesajını **paylaşılan** bir geçici dosyaya yazıyordu; aynı anda çalışan iki oturum
  birbirinin pull request'ini değiştiriyordu.
- Bir dağıtım skill'i ajana, API milisaniye beklerken saniye cinsinden zaman damgası (epoch saniyesi) vermesini
  söylüyordu.
- Bir yapılandırma sorgu skill'i, istenen anahtar yoksa **hata vermeden başka bir değer** döndürüyordu.
- Bir pull request skill'i, hiç CI kontrolü olmayan bir depoda CI'ı bekliyor ve zaman aşımına kadar aynı 404'ü
  tekrarlıyordu.

Dördü de sessiz hatadır: hiçbiri bir istisna fırlatmıyor, hepsi yanlış ya da boşa giden bir sonuç üretiyor. Böyle
hataları en iyi gören, o anda içinde olan ajandır.

**İnsan sinyali de var.** Uber'in otomatik yazılım bakımı platformunda kod bakımı skill'leri pull request açıyor.
Bir pull request çok yorum ve tur alırsa ya da kabul edilmezse, bu sinyal onu açan skill'i iyileştirmek için
kullanılıyor; **engellenen pull request'ler eval setine giriyor.** Bu, [`harness-mekanigi.md`](harness-mekanigi.md)
§5.3'teki cırcırın (bir düzeltmenin kalıcı kurala dönüşmesi) eval'deki karşılığıdır: her hata bir sınama vakası olur.

```svg
<svg viewBox="0 0 660 300" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Papercut döngüsü: ajan takılır, ne denedi, ne bekliyordu, ne oldu, ne düzeltir alanlarıyla rapor açar; raporlar skill'e göre gruplanır ve önceliklendirilir; kök neden çıkarılır ve düzeltilir; düzeltme eval'den geçer ve insan onaylar; yayında ölçülür ve gerileme kontrol edilir; kayıt kapanır ve sonraki oturum daha az takılır. Döngüde iki adımda insan devrededir; onay bunlardan biridir. Altta insan sinyali: kabul edilmeyen pull request eval setine girer">
  <defs>
    <marker id="us3-ok" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#186399"/></marker>
  </defs>
  <text x="330" y="24" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">Papercut: ajan kendi takıldığı yeri bildirir</text>

  <rect x="16" y="44" width="190" height="86" rx="10" fill="#FBF0DE" stroke="#B3402F" stroke-width="1.5"/>
  <text x="111" y="66" text-anchor="middle" font-size="11.5" font-weight="700" fill="#B3402F" font-family="system-ui">1. Ajan takılır, rapor açar</text>
  <text x="111" y="86" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">ne denedi · ne bekliyordu</text>
  <text x="111" y="101" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">ne oldu · ne düzeltir</text>
  <text x="111" y="119" text-anchor="middle" font-size="9" fill="#5D7789" font-family="system-ui">istenmeden, her zaman açık skill</text>

  <line x1="206" y1="87" x2="232" y2="87" stroke="#186399" stroke-width="1.6" marker-end="url(#us3-ok)"/>

  <rect x="236" y="44" width="190" height="86" rx="10" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
  <text x="331" y="66" text-anchor="middle" font-size="11.5" font-weight="700" fill="#186399" font-family="system-ui">2. Grupla, önceliklendir</text>
  <text x="331" y="86" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">tek pano, skill'e göre</text>
  <text x="331" y="101" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">aynı sürtünme bir araya</text>

  <line x1="426" y1="87" x2="452" y2="87" stroke="#186399" stroke-width="1.6" marker-end="url(#us3-ok)"/>

  <rect x="456" y="44" width="188" height="86" rx="10" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
  <text x="550" y="66" text-anchor="middle" font-size="11.5" font-weight="700" fill="#186399" font-family="system-ui">3. Kök neden, düzeltme</text>
  <text x="550" y="86" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">skill sahibi düzeltir</text>

  <line x1="550" y1="130" x2="550" y2="156" stroke="#186399" stroke-width="1.6" marker-end="url(#us3-ok)"/>

  <rect x="456" y="160" width="188" height="70" rx="10" fill="#E9F4EE" stroke="#25804C" stroke-width="1.6"/>
  <text x="550" y="182" text-anchor="middle" font-size="11.5" font-weight="700" fill="#25804C" font-family="system-ui">4. Eval + insan onayı</text>
  <text x="550" y="202" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">düzeltme sınamadan geçer</text>
  <text x="550" y="218" text-anchor="middle" font-size="9" font-weight="700" fill="#4F46E5" font-family="system-ui">onaylayan insan</text>

  <line x1="456" y1="195" x2="430" y2="195" stroke="#186399" stroke-width="1.6" marker-end="url(#us3-ok)"/>

  <rect x="236" y="160" width="190" height="70" rx="10" fill="#E9F4EE" stroke="#25804C" stroke-width="1.6"/>
  <text x="331" y="182" text-anchor="middle" font-size="11.5" font-weight="700" fill="#25804C" font-family="system-ui">5. Yayında ölç</text>
  <text x="331" y="202" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">gerileme var mı?</text>
  <text x="331" y="218" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">sonra kayıt kapanır</text>

  <line x1="236" y1="195" x2="210" y2="195" stroke="#186399" stroke-width="1.6" marker-end="url(#us3-ok)"/>

  <rect x="16" y="160" width="190" height="70" rx="10" fill="#F2F6F9" stroke="#5D7789" stroke-width="1.3"/>
  <text x="111" y="182" text-anchor="middle" font-size="11.5" font-weight="700" fill="#1C3247" font-family="system-ui">Sonraki oturum</text>
  <text x="111" y="202" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">aynı yerde takılmaz</text>
  <text x="111" y="218" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">daha az token harcar</text>

  <rect x="16" y="248" width="628" height="40" rx="8" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.2"/>
  <text x="330" y="265" text-anchor="middle" font-size="10.5" font-weight="700" fill="#4F46E5" font-family="system-ui">İnsan sinyali: çok tur alan ya da kabul edilmeyen pull request, onu açan skill'in eval setine girer.</text>
  <text x="330" y="280" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">Her hata bir sınama vakasına dönüşür (cırcır).</text>
</svg>
```

### 9. ⚠️ ZORUNLU ŞERH: iç ölçüm, kör ama model olan yargıç, kullanım kalite değil
- **Sayıların hepsi iç ölçüm.** 5.000 skill, 1 milyon çağrı, %46 ve %32 düşüşler, %87 kazanma oranı: hiçbirinin
  bağımsız bir tekrarı yok, ham verisi de yayımlanmamış. Yazı bir şirketin kendi mühendislik blogu; amacı kısmen
  kurumun teknik itibarını göstermek.
- **"1 milyon çağrı" bir kullanım ölçüsüdür, kalite ölçüsü değil.** Çok çağrılan bir skill, yanlış tetiklendiği
  için de çok çağrılıyor olabilir. Yazarlar bunu kısmen biliyor (ajan mı seçti, kullanıcı mı çağırdı ayrımı), ama
  yanlış tetiklenme oranı yazıda yok.
- **Kör yargıç da bir model.** Ablasyonda "daha iyi cevabı" seçen yargıç bir LLM. Yazının kendisi LLM yargıcın
  ancak insan etiketli bir setle iyi çalıştığını söylüyor; ablasyon grafiğindeki yargıcın böyle bir setle
  ayarlanıp ayarlanmadığı açık değil.
- **Seçilmiş örnekler.** %87 ve "altı kat hata" tek bir skill'den (veri ambarı sorgusu); yazının kendi deyişiyle
  en büyük kazançlar bu türden geliyor. Tüm skill'lerin dağılımı verilmiyor; "çoğu durumda" ifadesinin sayısı
  yok.
- **Maliyet ölçümü kaba.** Çağrı öncesi ve sonrası toplamın farkı, o penceredeki başka araç çağrılarını da içeriyor.
  Aynı skill'in öncesi ve sonrası için yeterli; iki farklı skill'i karşılaştırmak için değil.
- **Ölçek senin ölçeğin değil.** Üç kademe, ayrı bir yazma aracı, 12 ölçülü panolar ve merkezi bir verim ekibi
  binlerce mühendis için. Tek kişilik ya da küçük bir ekipte bu yapının çoğu [`harness-bakimi-olcum.md`](harness-bakimi-olcum.md)'nin
  uyardığı eklemeci eğilimdir. Küçük ölçekte taşınabilir olanlar: eval karışımı, yörüngeye bakmak, skill'siz
  koşu, papercut alışkanlığı.
- **Papercut'ın güvenlik yüzü.** Ajanın açtığı rapor, ajanın o an okuduğu içerikten etkilenebilir. Dolaylı istem
  enjeksiyonu taşıyan bir sayfa, ajana "şu aracı şöyle değiştirin" diyen bir rapor yazdırabilir. Yazıda bu yok;
  raporun insan önceliklendirmesinden geçmesi tek koruma ([`llm-uygulama-guvenligi.md`](llm-uygulama-guvenligi.md) §3).

Bu metinden alınacak şey ölçek değil, üç soru: **Skill'imi skill'siz koştuğumda fark gürültü bandının dışında
mı? Eval'im hep geçiyorsa neyi kaçırıyor? Ajanım takıldığında bunu bana söyleyebiliyor mu?**

### 10. Bu projedeki bağ: `prompts/` bu projenin skill'leri
AI Öğretmen'in skill'i yok, ama işlevce en yakın şey `prompts/` dizinindeki 12 şablon (`sokratik-sohbet.st`,
`degerlendirme.st`, `hafiza-guncelle.st` ve ötekiler). Her biri modele tek bir işi öğretiyor; Uber'in yaşam
döngüsü bu şablonlar için de geçerli.

- **Sürüm ve geçmiş var.** Şablonların başında sürüm yorumları duruyor (`# v2 (faz-14): …`) ve hepsi Git'te.
  Uber'in "tek depo, sahip, inceleme, geçmiş" gerekçesi burada da işliyor.
- **Linter benzeri denetim var.** `PromptFactoryTest` şablonun yüklendiğini, yer tutucuların dolduğunu ve bazı
  kuralların metinde **yazılı olduğunu** sınıyor (örneğin sistem kimliğinin yapay zekâ olduğunu söyleme kuralı).
  `IcerikYazimKurallariTest` de prompt'larda uzun çizgiyi yakalıyor. İkisi de Uber'in linter'ı gibi **biçim**
  denetimidir.
- **Davranış eval'i yok.** Hiçbir test, bir şablonun modele verildiğinde **ne yaptığını** ölçmüyor: Sokratik
  sohbet şablonu gerçekten soru sorarak mı yönlendiriyor, kapsam dışı soruyu gerçekten geri çeviriyor mu? Sitede
  modeli ziyaretçi seçtiği için (OpenRouter), aynı şablonun farklı modellerde farklı davranması da olası. Uber'in
  karışımını küçük ölçekte uygulamak mümkün: birkaç altın vaka, birkaç gerçek soru, birkaç el yazımı uç durum.
  Ama bu bir **öneri**; model çağrısı gerektiren bir eval, `./mvnw verify`'ın her koşusuna konmaz.
- **Ablasyon fırsatı.** [`harness-anti-desenleri.md`](harness-anti-desenleri.md)'nin bağ bölümü, şablonlardaki
  "ÇOK ÖNEMLİ" ve "ASLA" gibi vurguların ölçmeden silinmemesi gerektiğini söylüyordu. Bunu ölçmenin yolu tam
  olarak buradaki ablasyondur: vurgulu ve vurgusuz şablonu aynı sorularla koş, kör karşılaştır, gürültü bandına bak.
- **Papercut'ın insan hâli var.** Sitedeki "Hata bildir" düğmesi (ADR-0023) ziyaretçinin takıldığı yeri bildirmesini
  sağlıyor. Uber'in farkı, raporu **ajanın** açması. Bu projede sohbet ajanı araç kullanmadığı için ajan tarafında
  bir papercut'a henüz yer yok.

---

## Öz-sınav (kendini test et)
1. Bir skill üç aşamada yüklenir. Hangi parça her zaman yüklüdür ve bu, binlerce skill'i nasıl mümkün kılar?
2. Uber skill'leri neden bir Git deposunda topluyor? Üç kademenin her birinde kim yayın yapar?
3. Kullanım olaylarında "ajan mı seçti, kullanıcı mı çağırdı" ayrımı hangi sorunun ham verisidir? Olaylarda neler
   bilerek yok?
4. Uber'in linter'ındaki üç kontrolden ikisini yaz. Bu linter'ın "sabit adım sırası dayatma" anti-deseniyle
   gerilimi nasıl çözülür?
5. Önerilen eval karışımı nedir (üç parça ve oranları)?
6. Yörünge eval'i neye bakar? Doğru cevap veren bir ajanın yörüngesi neden yine de önemli olabilir?
7. Eval'in "temiz oda"da koşması hangi hatayı yakalar?
8. Neden %70-90 geçen bir eval, %100 geçenden daha yararlı olabilir?
9. Ablasyonda gürültü bandı neyi gösterir? Kazanma oranı bandın içinde kalan bir skill için ne söylenebilir?
10. Skill'in çağrı başına maliyeti nasıl ölçülüyor ve bu ölçümün sınırı nedir?
11. Dört maliyet kaldıracından ikisini, yazıdaki sayılarıyla açıkla. Varsayılan MCP kurulumu neden pahalıydı?
12. Papercut raporunun dört alanı nedir? Yazıdaki dört örnek hatanın ortak özelliği ne? AI Öğretmen'de papercut'ın
    karşılığı ne, eksik olan ne?

### Cevap anahtarı (önce kendin cevapla, sonra bak)
1. Ad ve açıklama (yaklaşık 100 token) her zaman yüklüdür; gövde skill çalışınca, betikler ihtiyaç olunca yüklenir.
   Her skill başlangıçta yalnız kısa bir açıklama kadar yer kapladığı için binlercesi taşınabilir.
2. Sürüm kontrolü her skill'e bir sahip, bir inceleme ve bir geçmiş verir. Alan kademesinde her ekip (tek akran
   onayı + CI), çekirdekte platform ekibinin incelemesiyle, her zaman açık kademede herkes için seçilmiş yaklaşık
   100 skill.
3. Skill seçiminin (routing) ne kadar iyi çalıştığının. Olaylarda istem metni ve dosya içeriği yok.
4. Adımlar numaralı ve tek amaçlı, her adım somut bir komut verip sonucunu kontrol ediyor, bir hata kurtarma
   tablosu var. Gerilim: anti-desen modelin kendi çözebileceği işi kalıba sokmaktı; bu skill'ler çoğu zaman
   modelin bilemeyeceği bir iç süreci anlatır. Hangisinin doğru olduğu ölçerek (ablasyon) anlaşılır.
5. Yaklaşık %5 altın vaka (sabit girdi, beklenen çıktı, araç taklidi), %80 yörüngeye göre puanlanan gerçek istem,
   %15 yazarın kurup değerlendirdiği vaka.
6. Ajanın doğru araçları doğru sırayla kullanıp kullanmadığına, doğru kaynağı okuyup okumadığına bakar. Yanlış
   yoldan (yanlış tablodan, şans eseri) doğru cevaba varan ajan bir sonraki sefer yanılabilir.
7. Yazarın bilgisayarına olan gizli bağımlılıkları: belirli dosya yolları, önbelleğe alınmış belgeler, belirli
   işletim sistemi araçları.
8. Cevaplar ve yargıçlar doğal olarak değişir; hep geçen bir eval, cevaptaki anlamlı değişiklikleri fark
   etmeyecek kadar gevşek olabilir.
9. Aynı koşunun iki kez yapılmasındaki doğal farkı. Bandın içinde kalan skill ölçülebilir bir fark yaratmıyor;
   çıkarılması denenebilir (ve yeniden ölçülmelidir).
10. Çağrıdan önceki son ve sonraki ilk toplam maliyetin farkı; skill başına günlük toplam çağrı sayısına bölünür.
    Sınırı: o penceredeki başka araç çağrılarını da içerir; aynı skill'in önce/sonrası için yeterli, iki farklı
    skill'i karşılaştırmak için değil.
11. Örnekler: ucuz modelli işçi alt ajan (izleme skill'i %46 ucuzladı; dağıtım skill'inde ilk hafta düşüş yok),
    yüklenirken betik (arama skill'i dört turdan üçe, %32), yoklamayı ana oturumdan çıkarmak (en pahalı 20
    oturumda bildirim turları harcamanın yaklaşık üçte biri), değişmeyen adımları koda taşımak. Varsayılan MCP
    kurulumu her aracın tam tanımını her çağrıya yüklüyordu: 100'den fazla araçla 50.000-70.000 token.
12. Ne denedi, ne bekliyordu, ne oldu, ne düzeltir. Dördü de sessiz hata: istisna fırlatmadan yanlış ya da boşa
    giden sonuç üretiyor. AI Öğretmen'de karşılığı sitedeki "Hata bildir" düğmesi; eksik olan, raporu ajanın
    açması (sohbet ajanı araç kullanmadığı için henüz yeri de yok).

## Kaynak ve lisans
- **Andrew Mager, Jason Varbedian, Uday Kiran Medisetty, "How Uber Evals 1 Million Agent Skill Invocations a
  Month"**, Uber mühendislik blogu, 23 Kasım 2026:
  https://www.uber.com/tr/en/blog/optimizing-ubers-agent-skills/
  © 2026 Uber Technologies Inc.; yazı açık bir lisansla yayımlanmamıştır. 11 Aralık 2026'da tam metin okundu ve
  bu metindeki sayılar sayfadaki cümlelerle tek tek karşılaştırıldı.
  **Bu metin yazının çevirisi değildir; kavramları kendi örneklerimizle anlatan özgün bir çalışma metnidir.**
  Bölüm düzeni, ablasyon diyagramındaki iki varsayımsal skill, linter ile anti-desen gerilimi, şerh, bu projeyle
  bağ, öz-sınav ve üç diyagram bu programa aittir; yazıdan yalnız olgular (yöntemler, sayılar, örnek hatalar)
  alınmış ve kaynağı belirtilmiştir. Yazıda geçen ürün adları sahiplerinin ticari markalarıdır.
  *Şerh: iç ölçüm, LLM yargıç, kullanım sayısı kalite değil, büyük şirket ölçeği (§9).*

### Bu programdaki ilgili kaynaklar
- [`harness-mekanigi.md`](harness-mekanigi.md) §2: skill'in parçaları, `description` alanı, skill seçiminin yakın
  ıskalarla sınanması, skill'li/skill'siz eşleştirilmiş koşu; §5.3 cırcır.
- [`harness-anti-desenleri.md`](harness-anti-desenleri.md): modelin yolundan çekilmek; fazla kelime zarar verebilir.
- [`harness-bakimi-olcum.md`](harness-bakimi-olcum.md): gürültü bandı ve A/A deneyi; açılış bağlamının payları.
- [`harness-karsilastirma.md`](harness-karsilastirma.md): Code Mode notu.
- [`evals-llm-observability.md`](evals-llm-observability.md): eval türleri, gözlemlenebilirlik, LLM yargıç.
- [`ajan-iste-ogrenme.md`](ajan-iste-ogrenme.md): programlaşmış skill; pass^k.
- [`llm-uygulama-guvenligi.md`](llm-uygulama-guvenligi.md) §3: dolaylı istem enjeksiyonu.
