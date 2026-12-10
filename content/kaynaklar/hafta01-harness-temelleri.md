---
baslik: "Hafta 1 Görsel Özet: Harness Mühendisliğinin Beş Halkası"
yazar: "AI Öğretmen ek okuma metni: Hafta 1 görsel özeti"
tarih: "2026-12-02"
dil: "Türkçe kavram özeti (diyagramlı)"
etiketler: 1
---

### Bu metin ne anlatıyor?
Hafta 1 beş gün boyunca tek bir fikri beş açıdan anlatıyor: yapay zekâ ajanıyla çalışırken senin
asıl işin kod yazmak değil, ajanın güvenilir çalışacağı **ortamı** kurmak. Bu metin o beş günü tek
sayfada topluyor ve birbirine bağlıyor: rol (kim ne yapar), mekanizma (ortam hangi parçalardan
oluşur), koşul (bir parça ne zaman gerçekten "var" sayılır), kalite (sonucu kim yargılar) ve evrim
(ortam zamanla nasıl budanır). Yeni bilgi eklemiyor; haftanın derslerini ve ana kaynak metinlerini
özetliyor, üç diyagramla gösteriyor. Haftayı bitirdikten sonra tekrar için ya da başlamadan önce
genel tabloyu görmek için okuyabilirsin.

### Bu metinde geçen temel terimler
- **Ajan (agent):** senin adına adım adım iş yapan, dosya okuyup yazan, komut çalıştıran yazılım.
  Sohbet botundan farkı: cevap vermekle kalmaz, uygular.
- **Harness (koşum takımı):** ajanın etrafına kurduğun ortamın tamamı: kurallar, örnekler, otomatik
  kontroller. Kelime, atı arabaya bağlayan kayış takımından gelir. Arabayı sen itmezsin; gücü zaten
  olan atı yönlendirirsin.
- **Guide (yol gösterici):** iş başlamadan önce ajana ne yapacağını ve neyin doğru sayıldığını
  söyleyen metin. Örnek: `AGENTS.md`, spec (spesifikasyon), kod şablonu.
- **Sensor (sensör):** iş bittikten sonra sonucu ölçen ve hatayı ajana anlatan otomatik kontrol.
  Örnek: test, derleyici, CI (sürekli entegrasyon: her değişiklikte testleri otomatik koşan süreç).
- **Bağlam (context):** ajanın o an önünde duran metnin tamamı. Ajanın "gördüğü" tek yer burasıdır.
- **Sökülebilirlik (rippable):** harness parçasının, varsaydığı model eksiği kapanınca çıkarılabilir
  olması.

## Neden bu özet
Programın her haftası için bir görsel özet var; bu metin Hafta 1'in özetidir. Hafta 1
programın zeminidir: [`00-baslangic-kilavuzu.md`](00-baslangic-kilavuzu.md) Hafta 1–2'yi "AI'ye
çalışacağı yeri ve kuralları ver" katı olarak en alta koyar ve üstteki her katın buna dayandığını
söyler. Haftanın beş günü ayrı ayrı okununca birer ipucu listesi gibi görünebilir. Birlikte okununca
tek bir zincir oluştururlar ve zincirin bir halkası eksikse diğerleri de çalışmaz. Bu özetin amacı o
zinciri görünür kılmak:

1. **Rol (Gün 1):** insan yönlendirir, ajan uygular.
2. **Mekanizma (Gün 2):** harness = guide + sensor.
3. **Koşul (Gün 3):** repoda yazılı olmayan bilgi ajan için yoktur.
4. **Kalite (Gün 4):** işi yapan ile yargılayan ayrılır.
5. **Evrim (Gün 5):** yük taşımayan parça sökülür.

Kaynak metinlerin tamamı ayrı dosyalarda: ana kaynak
[`harness-engineering-openai.md`](harness-engineering-openai.md), mekanik ayrıntı
[`harness-mekanigi.md`](harness-mekanigi.md). Burada tekrar edilmez; burada haftanın **görsel
özetini** görürsün.

---

## Görsel özet

### 1. Rol: insan yönlendirir, ajan uygular
Haftanın sloganı OpenAI'ın harness yazısından geliyor: *"Humans steer. Agents execute."* (İnsanlar
yönlendirir, ajanlar uygular.) Yazıdaki deneyde üç mühendis boş bir depodan başlayıp beş ayda
gerçek bir ürün çıkardı ve kodun tek satırını elle yazmadı. Asıl ders sayılarda değil (sayılara §6'da
şerh düşüyoruz), insanların hangi işlere geçtiğinde: önceliklendirme, spec yazma, doğrulama ve
harness'ı iyileştirme.

Bu rolü tek bir denklem özetler: **Ajan = Model + Harness.** Model satıcının malıdır; ağırlıkları
eğitimde yazılır, kullanırken salt okunurdur ve sen onu değiştiremezsin
([`model-ve-caba.md`](model-ve-caba.md)). Harness ise senindir. Günlük işte ajanın davranışını asıl
şekillendiren şey, neyi görebildiği, hangi talimatı ne zaman aldığı ve sonucunu neyin denetlediğidir.

Rolün pratikteki karşılığı, ajan hata yaptığında sorduğun sorudadır. Refleks "bir daha dene" ya da
"prompt'u güzelleştir" demektir. Bu, aynı ortamda aynı hatayı yeniden üretir. OpenAI ekibinin doğru
bulduğu soru şudur: *"Ortamda hangi yetenek eksikti? Bu eksiği ajan için hem **okunur** (legible: bir
yerde yazılı) hem **zorlanabilir** (enforceable: otomatik kontrol edilen) bir hâle nasıl getiririm?"*
Hataları tek tek düzeltmezsin; ajanın o hatayı bir daha yapamayacağı ortamı kurarsın. Deneyde de
başta ilerleme yavaştı. Sebep ajanın yetersizliği değil, ortamın henüz kurulmamış olmasıydı.

```svg
<svg viewBox="0 0 640 320" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Ajan eşittir model artı harness: model donmuş ve satıcının, harness guide ve sensor parçalarıyla senin. Ajan hata yaptığında iki yol var: bir daha dene refleksi aynı ortamda aynı hatayı üretir; hangi yetenek eksikti sorusu eksiği okunur ve zorlanabilir yapar. Düzeltme ajana değil ortama yapılır">
  <defs>
    <marker id="g1-ok1" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#B3402F"/></marker>
    <marker id="g1-ok2" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#25804C"/></marker>
  </defs>
  <text x="320" y="24" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">Ajan = Model + Harness: hangi kutu senin?</text>

  <rect x="24" y="44" width="170" height="80" rx="12" fill="#F2F6F9" stroke="#5D7789" stroke-width="1.5"/>
  <text x="109" y="70" text-anchor="middle" font-size="13" font-weight="700" fill="#5D7789" font-family="system-ui">MODEL</text>
  <text x="109" y="90" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">donmuş, satıcının</text>
  <text x="109" y="108" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">sen değiştiremezsin</text>

  <text x="212" y="90" text-anchor="middle" font-size="20" font-weight="700" fill="#1C3247" font-family="system-ui">+</text>

  <rect x="230" y="44" width="230" height="80" rx="12" fill="#EAF1F7" stroke="#186399" stroke-width="1.8"/>
  <text x="345" y="66" text-anchor="middle" font-size="13" font-weight="700" fill="#186399" font-family="system-ui">HARNESS (senin)</text>
  <text x="345" y="86" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">guide: AGENTS.md, spec, şablon</text>
  <text x="345" y="104" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">sensor: test, ArchUnit, CI</text>

  <text x="478" y="90" text-anchor="middle" font-size="20" font-weight="700" fill="#1C3247" font-family="system-ui">=</text>

  <rect x="496" y="44" width="120" height="80" rx="12" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.5"/>
  <text x="556" y="70" text-anchor="middle" font-size="13" font-weight="700" fill="#4F46E5" font-family="system-ui">AJAN</text>
  <text x="556" y="90" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">okur, yazar,</text>
  <text x="556" y="106" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">komut çalıştırır</text>

  <rect x="240" y="146" width="160" height="32" rx="8" fill="#FFFFFF" stroke="#1C3247" stroke-width="1.4"/>
  <text x="320" y="167" text-anchor="middle" font-size="12" font-weight="700" fill="#1C3247" font-family="system-ui">Ajan hata yaptı</text>
  <line x1="290" y1="178" x2="170" y2="196" stroke="#B3402F" stroke-width="1.6" marker-end="url(#g1-ok1)"/>
  <line x1="350" y1="178" x2="470" y2="196" stroke="#25804C" stroke-width="1.6" marker-end="url(#g1-ok2)"/>

  <rect x="24" y="200" width="270" height="56" rx="10" fill="#FBF0DE" stroke="#B3402F" stroke-width="1.5"/>
  <text x="159" y="222" text-anchor="middle" font-size="12" font-weight="700" fill="#B3402F" font-family="system-ui">"Bir daha dene" refleksi</text>
  <text x="159" y="242" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">aynı ortam, aynı hata tekrar eder</text>

  <rect x="346" y="200" width="270" height="56" rx="10" fill="#E9F4EE" stroke="#25804C" stroke-width="1.8"/>
  <text x="481" y="222" text-anchor="middle" font-size="12" font-weight="700" fill="#25804C" font-family="system-ui">"Hangi yetenek eksikti?"</text>
  <text x="481" y="242" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">eksiği okunur + zorlanabilir yap</text>
  <line x1="481" y1="256" x2="481" y2="270" stroke="#25804C" stroke-width="1.6" marker-end="url(#g1-ok2)"/>

  <rect x="24" y="274" width="592" height="34" rx="8" fill="#EAF1F7" stroke="#186399" stroke-width="1.2"/>
  <text x="320" y="296" text-anchor="middle" font-size="11" font-weight="700" fill="#186399" font-family="system-ui">Düzeltme ajana değil, ortama (harness) yapılır. İnsan yönlendirir, ajan uygular.</text>
</svg>
```

Rolün bir parçası da OpenAI yazısının "Ralph Wiggum döngüsü" adını verdiği düzendir (adını
Simpsonlar dizisinin saf ama yılmayan karakterinden alır): kodu yazan ajan, ayrı inceleyici
ajanlardan geri bildirim ister, düzeltir ve bütün inceleyiciler tatmin olana kadar yeniden ister.
İnsan bu döngüye yalnız karar gerektiğinde girer. Bu döngünün neden ayrı inceleyicilerle kurulduğunu
§4'te göreceksin.

### 2. Mekanizma: guide ileri besler, sensor geri besler
Gün 2 harness'ı ikiye böler. **Guide** işten önce gelir ve metindir: ajan okur, uyabilir de
atlayabilir de. **Sensor** işten sonra gelir ve koddur: modelden bağımsız çalışır, ajan onu
atlayamaz. Bu ayrım "ajan yine yanlış yaptı" cümlesini daha işe yarar bir soruya çevirir: *hangi
taraf eksikti?*

Bu deponun kendisi iki tarafın birlikte nasıl çalıştığını gösterir. Katman kuralı ("types → config
→ repo → ai → service → web") iki kez yazılmıştır: bir kez `AGENTS.md`'de cümle olarak (guide), bir
kez `MimariTestleri` içinde `katman_kurali` adlı ArchUnit testi olarak (sensor). Bu tekrar israf
değil, tasarımdır:

- **Yalnız guide** kurarsan, ajan uzun bir bağlamda o cümleyi unutur ya da atlar ve kimse fark etmez.
- **Yalnız sensor** kurarsan, ajan kuralın sebebini bilmediği için testi geçecek en ucuz numarayı
  arar: kuralın amacına değil, yazılı hâline uyar.
- **İkisi birlikte:** guide niyeti anlatır ("neden böyle"), sensor kritik olanı garanti eder
  ("atlayamazsın").

```svg
<svg viewBox="0 0 640 290" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Bu depodaki guide ve sensor döngüsü: AGENTS.md katman yönünü işten önce söyler, ajan kodu yazar, ./mvnw verify ve ArchUnit işten sonra ölçer; kural bozulursa katman_kurali testi kırmızı yanar ve ajan hata mesajını okuyup kendisi düzeltir. Altta üç ders: yalnız guide unutulur, yalnız sensor amaca değil yazılı hâle uyulmasına yol açar, tekrar eden hatanın çaresi yeni sensordur">
  <defs>
    <marker id="g1-ok3" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#186399"/></marker>
    <marker id="g1-ok4" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#B3402F"/></marker>
  </defs>
  <text x="320" y="24" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">Bu depodaki döngü: guide önce, sensor sonra</text>

  <rect x="20" y="44" width="170" height="74" rx="12" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
  <text x="105" y="66" text-anchor="middle" font-size="12" font-weight="700" fill="#186399" font-family="system-ui">GUIDE (işten önce)</text>
  <text x="105" y="86" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">AGENTS.md: katman yönü</text>
  <text x="105" y="104" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">metin: atlanabilir</text>
  <line x1="192" y1="81" x2="230" y2="81" stroke="#186399" stroke-width="1.6" marker-end="url(#g1-ok3)"/>

  <rect x="235" y="44" width="170" height="74" rx="12" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.5"/>
  <text x="320" y="66" text-anchor="middle" font-size="12" font-weight="700" fill="#4F46E5" font-family="system-ui">AJAN kodu yazar</text>
  <text x="320" y="86" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">web, repo'ya doğrudan</text>
  <text x="320" y="104" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">erişirse?</text>
  <line x1="407" y1="81" x2="445" y2="81" stroke="#186399" stroke-width="1.6" marker-end="url(#g1-ok3)"/>

  <rect x="450" y="44" width="170" height="74" rx="12" fill="#E9F4EE" stroke="#25804C" stroke-width="1.8"/>
  <text x="535" y="66" text-anchor="middle" font-size="12" font-weight="700" fill="#25804C" font-family="system-ui">SENSOR (işten sonra)</text>
  <text x="535" y="86" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">./mvnw verify + ArchUnit</text>
  <text x="535" y="104" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">kod: atlanamaz</text>
  <line x1="535" y1="118" x2="535" y2="140" stroke="#B3402F" stroke-width="1.6" marker-end="url(#g1-ok4)"/>

  <rect x="450" y="144" width="170" height="44" rx="10" fill="#FFFFFF" stroke="#B3402F" stroke-width="1.6"/>
  <text x="535" y="162" text-anchor="middle" font-size="11" font-weight="700" fill="#B3402F" font-family="system-ui">KIRMIZI: katman_kurali</text>
  <text x="535" y="178" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">hata adı ne olduğunu söyler</text>
  <path d="M448,166 L320,166 L320,124" fill="none" stroke="#B3402F" stroke-width="1.6" stroke-dasharray="5 3" marker-end="url(#g1-ok4)"/>
  <text x="358" y="184" text-anchor="middle" font-size="9.5" fill="#B3402F" font-family="system-ui">ajan mesajı okur, kendisi düzeltir</text>

  <rect x="20" y="214" width="190" height="56" rx="10" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.4"/>
  <text x="115" y="235" text-anchor="middle" font-size="11" font-weight="700" fill="#C77A17" font-family="system-ui">Yalnız guide</text>
  <text x="115" y="254" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">kural unutulur, fark edilmez</text>

  <rect x="225" y="214" width="190" height="56" rx="10" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.4"/>
  <text x="320" y="235" text-anchor="middle" font-size="11" font-weight="700" fill="#C77A17" font-family="system-ui">Yalnız sensor</text>
  <text x="320" y="254" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">amaca değil, yazılı hâle uyar</text>

  <rect x="430" y="214" width="190" height="56" rx="10" fill="#E9F4EE" stroke="#25804C" stroke-width="1.4"/>
  <text x="525" y="235" text-anchor="middle" font-size="11" font-weight="700" fill="#25804C" font-family="system-ui">Hata tekrar ediyorsa</text>
  <text x="525" y="254" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">yeni cümle değil, yeni sensor</text>
</svg>
```

İki ince nokta bu mekanizmayı tamamlar:

- **Ayrımı aracın adı değil, ne zaman ve nasıl çalıştığı belirler.** Bir linter'ın (kod biçimini ve
  yaygın hataları denetleyen araç) kural dosyası guide'dır: "böyle yaz" der. Aynı linter CI'da
  bloklayıcı koşunca sensor olur. [`harness-mekanigi.md`](harness-mekanigi.md) §5 bunu iki eksene
  ayırır: **zaman** ekseni (önce mi, sonra mı koşuyor?) ve **bağlayıcılık** ekseni (atlanabilir mi?).
  İkisi çoğu zaman örtüşür ama her zaman değil: prompt gönderilmeden önce koşan deterministik bir
  hook (belirli bir anda kendiliğinden çalışan betik), zamanda guide tarafında, bağlayıcılıkta sensor tarafındadır.
- **Tekrar eden hatanın çaresi bir guide cümlesi daha değildir.** Ajan hata yaptıkça `AGENTS.md`'ye
  satır eklersen, bir süre sonra dosya şişer ve ajan hâlâ aynı hatayı yapar, çünkü eksik olan bilgi
  değil, zorlamadır. Bu şişmenin adı ve panzehiri Hafta 2'nin konusudur (bkz.
  [`hafta02-repo-bilgi-sistemi.md`](hafta02-repo-bilgi-sistemi.md)).

Guide'a ne yazılacağının da bir süzgeci var: ajanın kendi başına **tahmin edemeyeceği** şeyler, yani
bu projeye özgü kararlar, sınırlar ve komutlar. "Okunaklı kod yaz" gibi genel iyi pratikler ajanın zaten
bildiği şeylerdir; guide'a yazılınca yalnız yer kaplar.

### 3. Koşul: repoda yazılı olmayan bilgi ajan için yoktur
Gün 3 bütün haftanın önkoşulunu koyar: **ajanın çalışırken bağlamında göremediği bilgi, fiilen
yoktur.** Bu ilkenin adı ajan okunabilirliği (agent legibility). Repoda yazılı olmayan bir guide,
guide sayılmaz. Slack'te, e-postada, toplantıda ya da senin hafızanda kalan karar, ajan için hiç
alınmamış bir karardır. Bu bilgiye kurumsal örtük bilgi (tribal knowledge) denir; ekip büyüdükçe en
pahalı kayıp kalemi budur.

Depodaki gerçek örnek: model erişimi doğrudan Anthropic API yerine OpenRouter üzerinden yapılıyor.
Karar bir konuşmada alındı. Yazılmasaydı, yapılandırmadaki OpenRouter adresini gören bir ajan iyi
niyetle "bunu resmi pakete geçireyim" deyip kararı bozabilirdi. Karar
`docs/adr/0004-openrouter-saglayici.md` dosyasında bağlamı, elenen alternatifi ve sonuçlarıyla
yazılı olduğu için ajan gerekçeyi görür ve bozmaz; gerçekten değişmesi gerekiyorsa yeni bir karar
kaydı önerir.

Sınama cümlesi basit: *"Üç ay sonra işe girecek birine bu bilgi görünür mü?"* Cevap hayırsa ajana
da görünmez. Gün 3'ün üç tuzağı da bu cümleden çıkar:

| Tuzak | Neden işlemez | Ne yapılır |
|---|---|---|
| "Prompt'a yapıştırırım" | tek seferlik yama: unutulur, sürümlenmez, ekibe geçmez | kalıcı bilgi repoya gider |
| "Ajan nasılsa bulur" | ajan yalnız bağlamında ve depoda arar; Slack ve hafıza dışarıda kalır | kararı markdown olarak depoya koy |
| Yazıp güncel tutmamak | bayat belge yetkili görünür, ajan ona güvenir | bakım ritüeli (Hafta 2 Gün 5) |

İlke "her şeyi yaz" demek değildir. Yazılacak olan **kararlar ve gerekçeleridir**; koddan zaten
okunabilen şeyi tekrar yazmak yalnız bakım yükü üretir.

### 4. Kalite: işi yapan ile yargılayan ayrılır
Sensor'ların en kırılgan türü, ajanın kendi işini değerlendirmesidir. Gün 4'ün bulgusu şu: ajan
kendi çıktısını kendinden emin bir dille över. Sebep zekâ eksikliği değil, **bağlam kirlenmesidir**:
aynı oturumda ajanın önünde kendi gerekçeleri durur ve onları yeniden okuyup kendini haklı çıkarır.
Temiz bir oturumda o gerekçeler yoktur, yalnız kod vardır.

Haftanın görevinde bunu kendin gözlemliyorsun:

| | Aynı oturumda "işini değerlendir" | Temiz oturumda "eleştirel incele, 3 kusur bul" |
|---|---|---|
| Önünde ne var? | kod + kendi gerekçeleri | yalnız kod |
| Tipik cevap | "kod temiz, testler yeterli" | eksik sınır durumu, yanıltıcı ad, testin doğrulamadığı davranış |
| Değeri | onay listesi | kanıt içeren eleştiri |

Buradan üç kural çıkar. Birincisi: ayrımı **prompt'ta değil, oturumda** yap. "Kendi kodunu acımasızca
incele" cümlesi yanlılığı biraz azaltır ama kaldırmaz. İkincisi: değerlendiriciye "iyi mi?" diye
sorma; evet/hayır sorusu övgü davet eder. Sayı ve biçim dayat: *"3 somut kusur bul"*, *"kırılacağı 2
girdi ver"*. İstediğin şey iddia değil, kanıttır. Üçüncüsü: değerlendiriciye işin özetini değil,
**kodu** ver, çünkü özeti de üretici yazdı ve özet zaten bir savunmadır.

Bir sınırı da unutma: ayrı değerlendirici de bir modeldir ve yanılır. En güvenilir sensor hâlâ
**fikri olmayan** sensor'dur: derleyici, test, ArchUnit. Değerlendirici ajan, otomatikleştiremediğin
yargılar (okunabilirlik, isimlendirme, tasarım kokusu) için vardır; testin yerine değil, yanına konur.
[`harness-mekanigi.md`](harness-mekanigi.md) §5.1 aynı ilkenin en sert hâlini anlatır: "bitti"
sohbetteki bir cümle değil, kayıtlı bir çıkış kodudur. Orada yargılayan bir model bile değil, bir
fonksiyondur.

### 5. Evrim: yük taşımayan parça sökülür
Gün 5 harness'ın kalıcı bir yapı olmadığını söyler. Her parça modelin **bugünkü** bir eksiği
varsayılarak kurulur. Model güçlenip o eksik kapanınca parça yük taşımayı bırakır ve çıkarılır.
Benzetme iskeledir (scaffolding): bina bitince sökülen geçici yapı.

Dersteki örnek: model uzun dosyaları güvenilir özetleyemediği için ajana dosyaları 200 satırlık
parçalara bölen bir adım kurdun. Altı ay sonra bağlam penceresi büyüdü ve model dosyayı bütün
okuyabiliyor. Parçalama adımı artık yük taşımıyor ama hâlâ orada: her çalıştırmada zaman ve bağlam
harcıyor, bazen dosyayı yanlış yerden bölüp yeni hata üretiyor. Yeni bir model geldiğinde yapılacak
iş, her parça için tek soruyu sormaktır: *"bu parça hangi eksiği varsayıyordu, o eksik hâlâ var mı?"*

Neyin sökülüp neyin kalacağı rastgele değildir. Sökülenler genellikle guide tarafındaki koltuk
değnekleridir: fazladan hatırlatmalar, gereksizleşmiş ara adımlar, modelin çoktan öğrendiği el
kitapları. Sensor'lar genelde kalır, çünkü modelin eksiğini değil **senin mimari kararını** korurlar.
"Web katmanı repo'ya doğrudan erişmesin" kuralı, model ne kadar güçlenirse güçlensin senin
tercihindir. [`harness-mekanigi.md`](harness-mekanigi.md) §7 aynı sonuca varır: model güçlendikçe
bazı guide metinleri gereksizleşebilir, ama sensor katmanı ve kurduğun ortam kalır.

[`claude-code-koken-miti.md`](claude-code-koken-miti.md) bu fikre zaman eksenini ekler: "bir sonraki
model için inşa et". İkisi aynı gözlemden çıkar: harness'ın bir kısmı modelin o günkü sınırına
bağlıdır ve o sınır her model nesliyle yer değiştirir. Bu yüzden harness'ı bir kez kurup bırakmak da,
her yeni modelde sıfırdan yazmak da yanlıştır; doğrusu parça parça gözden geçirmektir.

```svg
<svg viewBox="0 0 640 300" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Haftanın zinciri beş halkadır: Gün 1 rol, Gün 2 mekanizma, Gün 3 koşul, Gün 4 kalite, Gün 5 evrim; her halka öncekine dayanır. Altta sökülebilirlik: yeni model geldiğinde her parçaya hangi eksiği varsaydığı sorulur; guide tarafındaki koltuk değnekleri sökülür, mimari kararı koruyan sensorlar genelde kalır">
  <defs>
    <marker id="g1-ok5" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#186399"/></marker>
  </defs>
  <text x="320" y="24" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">Haftanın zinciri: beş halka, her biri öncekine dayanır</text>

  <rect x="16" y="42" width="108" height="86" rx="10" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
  <text x="70" y="60" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">Gün 1</text>
  <text x="70" y="78" text-anchor="middle" font-size="12" font-weight="700" fill="#186399" font-family="system-ui">Rol</text>
  <text x="70" y="98" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">insan yönlendirir,</text>
  <text x="70" y="113" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">ajan uygular</text>
  <line x1="126" y1="85" x2="138" y2="85" stroke="#186399" stroke-width="1.5" marker-end="url(#g1-ok5)"/>

  <rect x="142" y="42" width="108" height="86" rx="10" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
  <text x="196" y="60" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">Gün 2</text>
  <text x="196" y="78" text-anchor="middle" font-size="12" font-weight="700" fill="#186399" font-family="system-ui">Mekanizma</text>
  <text x="196" y="98" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">guide + sensor</text>
  <text x="196" y="113" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">önce + sonra</text>
  <line x1="252" y1="85" x2="264" y2="85" stroke="#186399" stroke-width="1.5" marker-end="url(#g1-ok5)"/>

  <rect x="268" y="42" width="108" height="86" rx="10" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
  <text x="322" y="60" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">Gün 3</text>
  <text x="322" y="78" text-anchor="middle" font-size="12" font-weight="700" fill="#186399" font-family="system-ui">Koşul</text>
  <text x="322" y="98" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">repoda yazılı;</text>
  <text x="322" y="113" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">değilse yok</text>
  <line x1="378" y1="85" x2="390" y2="85" stroke="#186399" stroke-width="1.5" marker-end="url(#g1-ok5)"/>

  <rect x="394" y="42" width="108" height="86" rx="10" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
  <text x="448" y="60" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">Gün 4</text>
  <text x="448" y="78" text-anchor="middle" font-size="12" font-weight="700" fill="#186399" font-family="system-ui">Kalite</text>
  <text x="448" y="98" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">yapan ≠ yargılayan</text>
  <text x="448" y="113" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">ayrı oturum</text>
  <line x1="504" y1="85" x2="516" y2="85" stroke="#186399" stroke-width="1.5" marker-end="url(#g1-ok5)"/>

  <rect x="520" y="42" width="108" height="86" rx="10" fill="#E9F4EE" stroke="#25804C" stroke-width="1.8"/>
  <text x="574" y="60" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">Gün 5</text>
  <text x="574" y="78" text-anchor="middle" font-size="12" font-weight="700" fill="#25804C" font-family="system-ui">Evrim</text>
  <text x="574" y="98" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">yük taşımayan</text>
  <text x="574" y="113" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">parça sökülür</text>

  <rect x="16" y="150" width="612" height="36" rx="8" fill="#FFFFFF" stroke="#1C3247" stroke-width="1.2"/>
  <text x="322" y="173" text-anchor="middle" font-size="11" font-weight="700" fill="#1C3247" font-family="system-ui">Yeni model geldi. Her parçaya sor: hangi eksiği varsayıyordu, o eksik hâlâ var mı?</text>

  <rect x="16" y="200" width="300" height="86" rx="10" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.5"/>
  <text x="166" y="222" text-anchor="middle" font-size="12" font-weight="700" fill="#C77A17" font-family="system-ui">Sökülür: guide'daki koltuk değneği</text>
  <text x="166" y="242" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">fazladan hatırlatmalar</text>
  <text x="166" y="258" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">gereksizleşmiş ara adımlar (parçalama)</text>
  <text x="166" y="274" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">modelin öğrendiği el kitapları</text>

  <rect x="328" y="200" width="300" height="86" rx="10" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
  <text x="478" y="222" text-anchor="middle" font-size="12" font-weight="700" fill="#25804C" font-family="system-ui">Genelde kalır: sensor'lar</text>
  <text x="478" y="242" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">testler, ArchUnit kuralları</text>
  <text x="478" y="258" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">modelin eksiğini değil,</text>
  <text x="478" y="274" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">senin mimari kararını korur</text>
</svg>
```

Gün 5'in üç hatası bu diyagramın kenarlarında durur. Harness'ı bir kez kurup dokunmamak sessiz bir
bozulmadır: hiçbir test kırmızı yanmaz, sistem yalnız gereğinden yavaş ve pahalı çalışır. Her yeni
modelde sıfırdan yazmak öbür uçtur. "Sökülebilir"i "modüler" sanmak da üçüncü hatadır: modülerlik
parçaların nasıl bağlandığıyla, sökülebilirlik parçanın hâlâ gerekli olup olmadığıyla ilgilidir.
Mükemmel modüler ama gereksiz bir parça da silinir.

### 6. ⚠️ ZORUNLU ŞERH: satıcı vakası, satıcı ölçümü ve bulanıklaşan terim
Haftanın ana kaynağı bir satıcının kendi ürünüyle elde ettiği sonucu anlatıyor. Bu, yazıyı değersiz
yapmaz; ama okurken şu ayrımları yapman gerekir.

- **Mekanizma ile sayıyı ayır.** OpenAI yazısındaki mekanizma (AGENTS.md'nin harita olması,
  guide/sensor, ajan okunabilirliği, ayrı inceleyicilerle döngü) kendi deponda denenebilir ve sonucunu
  sen ölçersin. "~10 kat hız" ise yazarların tahminidir; "1 milyon satır" ve "günde 3,5 PR" de
  **vekil metriktir** (proxy metric: asıl ilgilendiğin şeyi dolaylı ölçen sayı). İkisi de değeri
  değil hacmi ölçer ve ajanlar tam olarak hacmi ucuzlatır. Karşılaştırma grubu da yoktur: aynı ekip
  aynı ürünü ajansız yazmadı. Ayrıntı:
  [`harness-engineering-openai.md`](harness-engineering-openai.md) §11 ve
  [`ai-verimlilik-olcumu.md`](ai-verimlilik-olcumu.md).
- **"Elle tek satır yazmadan" bir başarı ölçüsü değil, bir tasarım kararıdır.** Ekip bu kısıtı
  bilerek seçti, çünkü ancak böylece harness'a yatırım yapmak zorunda kaldı. "Biz de elle kod
  yazmayalım" sonucu bu yazıdan çıkmaz; çıkan sonuç "eksiği ortama taşı" ilkesidir. Yazının kendi
  dürüst notu da bunu söyler: bu davranış o deponun yapısına ve araçlarına sıkı sıkıya bağlıdır,
  benzer yatırım olmadan genelleşeceğini varsayma. En güvenilir cümle, satıcının kendi lehine
  olmayan cümledir.
- **"Harness fark yaratır" yönü makul, rakamı değil.** [`program-2026-guncelleme-raporu.md`](program-2026-guncelleme-raporu.md)
  LangChain'in "aynı model, farklı harness" ölçümünü aktarır (Terminal Bench'te %52,8 → %66,5).
  Bu ölçümü harness araçları satan bir şirket, tek bir kıyaslama testinde yaptı. Yönü öğren,
  yüzdeyi "LangChain'in kendi ölçümü" diye atfet.
- **Terim henüz oturmadı.** Thoughtworks Radar, "harness engineering" gibi terimlerin anlamları
  oturmadan tutarsız kullanıldığı konusunda uyarır (anlam yayılması: semantic diffusion). Biri
  "harness" dediğinde ne kastettiğini sor. Bu programda kastedilen şey nettir: modelin dışında
  kalan, senin kurduğun ve ölçebildiğin her şey.

> **Pratik sonuç:** Haftadan mekanizmayı al, çarpan iddiasını askıya al. "Bende işe yaradı mı?"
> sorusunun cevabı yazıda değil, kendi ölçümündedir: `./mvnw verify` kaç kez kırmızı yandı, ajan
> aynı hatayı tekrar etti mi, değerlendirici gerçekten kusur buldu mu?

### 7. Bu projedeki bağ
Haftanın beş halkasının her biri bu depoda somut bir dosyaya karşılık gelir:

- **Rol:** `AGENTS.md` (Claude Code bunu `CLAUDE.md` adıyla okur; depoda ikincisi birincisine
  bağlıdır) ajana ne yapacağını söyler; kodu ajan yazar, kuralı insan koyar.
- **Mekanizma:** katman kuralı `AGENTS.md`'de cümle, `MimariTestleri`'nde test. Aynı çift başka
  yerde de var: `AGENTS.md` Türkçe metinde uzun çizgiyi yasaklar (guide), `IcerikYazimKurallariTest`
  bunu içerik ve prompt dosyalarında yakalar (sensor). Bu özet metin de o testten geçmek zorundadır.
- **Koşul:** OpenRouter kararı `docs/adr/0004-openrouter-saglayici.md` dosyasında yazılı; ajan
  gerekçeyi oradan okur.
- **Kalite:** kabul komutu `./mvnw verify`; "geçti" cümlesi değil, komutun çıktısı kanıttır.
- **Evrim:** yeni bir model geldiğinde gözden geçirilecek yer `AGENTS.md` ve kural dosyalarıdır;
  ArchUnit kuralları mimari kararı koruduğu için yerinde kalır.

---

## Öz-sınav (kendini test et)
1. "Ajan = Model + Harness" denkleminde hangi terim senin kontrolündedir ve neden? Ajan hata
   yaptığında "bir daha dene" yerine sorulması gereken soru nedir?
2. "Okunur" (legible) ve "zorlanabilir" (enforceable) kelimelerini kendi cümlenle tanımla. Bir
   kural yalnız okunursa ne olur, yalnız zorlanırsa ne olur?
3. Bu depoda katman kuralı iki kez yazılmıştır. Hangi iki yerde, hangisi guide, hangisi sensor?
   Bu tekrar neden israf değildir?
4. Bir linter hem guide hem sensor olabilir. Hangi durumda hangisidir? Ayrımı aracın adı mı
   belirler?
5. Ajan aynı hatayı üçüncü kez yaptı. Ekip arkadaşın `AGENTS.md`'ye bir cümle daha eklemeyi
   öneriyor. Ne dersin?
6. "Üç ay sonra işe girecek birine bu bilgi görünür mü?" sorusu hangi ilkenin sınamasıdır? Slack'te
   alınmış bir karar bu sınamadan geçer mi?
7. Ajana aynı oturumda "işini değerlendir" dediğinde neden övgü alırsın? Bunu önlemek için
   prompt'a "acımasız ol" eklemek neden yetmez?
8. Değerlendirici ajana nasıl bir soru sorarsın ve ona ne verirsin (kodu mu, özeti mi)? Neden?
9. Bir harness parçasının sökülmesi gerektiğini nasıl anlarsın? Neden sensor'lar genelde sökülmez?
10. "Sökülebilir" ile "modüler" arasındaki fark nedir? Mükemmel modüler bir parça neden yine de
    silinebilir?
11. OpenAI yazısındaki "~10 kat hız", "1 milyon satır" ve "günde 3,5 PR" iddialarını hangi kanıt
    sınıfına koyarsın? Yazıdan hangi kısmı doğrudan alır, hangisini askıya alırsın?

### Cevap anahtarı (önce kendin cevapla, sonra bak)
1. Harness senin kontrolündedir; model donmuştur ve satıcınındır. Doğru soru: "ortamda hangi
   yetenek eksikti, bu eksiği okunur ve zorlanabilir nasıl yaparım?" "Bir daha dene" aynı ortamda
   aynı hatayı üretir.
2. Okunur: bilgi ajanın çalışırken görebildiği bir yerde yazılı. Zorlanabilir: ajan unutsa bile
   kuralı makine uygulatır. Yalnız okunan kural uzun bağlamda atlanır; yalnız zorlanan kuralın sebebi
   bilinmez, ajan testi geçecek en ucuz yolu arar.
3. `AGENTS.md`'de bir cümle (guide) ve `MimariTestleri` içindeki `katman_kurali` testi (sensor).
   Guide niyeti anlatır, sensor kritik olanı garanti eder; biri eksik kalırsa öbürünün zayıf yanı açığa çıkar.
4. Kural dosyası olarak ajana "böyle yaz" diyorsa guide, CI'da bloklayıcı koşuyorsa sensor. Ayrımı
   ad değil, ne zaman çalıştığı ve atlanıp atlanamadığı belirler.
5. Tekrar eden hata bilgi eksikliği değil zorlama eksikliğidir; çare yeni bir sensor'dur (test,
   ArchUnit kuralı, hook). Yeni cümle dosyayı şişirir ve hata sürer.
6. Ajan okunabilirliği ilkesinin. Slack'teki karar geçmez: depoya markdown olarak (örneğin bir ADR
   olarak) girmediyse ajan için yoktur.
7. Aynı oturumda ajanın önünde kendi gerekçeleri durur (bağlam kirlenmesi). Prompt'a cümle eklemek
   yanlılığı biraz azaltır ama değerlendiren hâlâ aynı ajandır; ayrım oturumda yapılmalıdır.
8. Sayı ve biçim dayatan soru: "3 somut kusur bul", "kırılacağı 2 girdi ver". Ona kodu verirsin;
   özeti üretici yazdığı için özet bir savunmadır.
9. Her parça için "hangi model eksiğini varsayıyordu, o eksik hâlâ var mı?" diye sorarsın; eksik
   kapandıysa parça yük taşımıyordur. Sensor'lar modelin eksiğini değil senin mimari kararını korur;
   o karar modelden bağımsızdır.
10. Modülerlik parçaların nasıl bağlandığıyla, sökülebilirlik parçanın hâlâ gerekli olup
    olmadığıyla ilgilidir. Gereksiz parça, ne kadar iyi tasarlanmış olursa olsun zaman, bağlam ve
    bakım maliyeti üretir.
11. Öz-bildirim ve vekil metrik; karşılaştırma grubu yok. Mekanizmayı (harita AGENTS.md,
    guide/sensor, okunabilirlik, ayrı inceleyici) alır, kendi deponda denersin; çarpan iddiasını kendi
    ölçümün doğrulayana kadar askıya alırsın.

## Kaynak ve lisans
Bu metin bir çeviri değil, programın kendi ders ve kaynak metinlerinden yazılmış **özgün Türkçe
özettir**. Yeni bir olgu eklemez; aşağıdaki metinleri özetler ve birbirine bağlar.

- **Hafta 1 dersleri:** `content/hafta-01/` (Gün 1: insan yönlendirir, ajan uygular; Gün 2: guide ve
  sensor; Gün 3: ajan okunabilirliği; Gün 4: kendini değerlendirme tuzağı; Gün 5: sökülebilirlik ve
  haftalık sentez).
- **Ryan Lopopolo (OpenAI), "Harness engineering: leveraging Codex in an agent-first world"**,
  openai.com, 11 Şubat 2026:
  https://openai.com/index/harness-engineering-leveraging-codex-in-an-agent-first-world/
  Programdaki Türkçe çalışma metni: [`harness-engineering-openai.md`](harness-engineering-openai.md).
  *Şerh: satıcının kendi vakası; sayılar öz-bildirimdir (§6).*
- **Birgitta Böckeler, harness engineering yazısı** (martinfowler.com/articles/harness-engineering.html):
  haftanın "Agent = Model + Harness" çerçevesi ve guide/sensor ayrımının ikinci kaynağı. Programdaki
  özeti [`program-2026-guncelleme-raporu.md`](program-2026-guncelleme-raporu.md) içinde.
- **Thoughtworks Technology Radar:** anlam yayılması (semantic diffusion) uyarısı;
  [`harness-engineering-openai.md`](harness-engineering-openai.md) §4.1 üzerinden. *Şerh:
  danışmanlık şirketinin deneyime dayalı kanaati, sektör istatistiği değil.*
- **LangChain, Terminal Bench ölçümü:** [`program-2026-guncelleme-raporu.md`](program-2026-guncelleme-raporu.md)
  üzerinden. *Şerh: harness aracı satan tarafın kendi ölçümü.*

### Bu programdaki ilgili kaynaklar
- [`00-baslangic-kilavuzu.md`](00-baslangic-kilavuzu.md): Hafta 1–2'nin programın zemini olduğunu
  gösteren yol haritası.
- [`harness-engineering-openai.md`](harness-engineering-openai.md): haftanın ana kaynağı (ilke ve
  kültür düzeyi).
- [`harness-mekanigi.md`](harness-mekanigi.md): aynı harness'ın çalışan parçaları (rules, skills,
  subagent'lar, hook'lar), iki eksen ayrımı ve doğrulama kapısı.
- [`model-ve-caba.md`](model-ve-caba.md): denklemin ilk terimi; modelin neden donmuş olduğu.
- [`claude-code-koken-miti.md`](claude-code-koken-miti.md): "bir sonraki model için inşa et" ve
  satıcı anlatısını okuma refleksi.
- [`hafta02-repo-bilgi-sistemi.md`](hafta02-repo-bilgi-sistemi.md): Hafta 2 görsel özeti; okunabilirlik
  ilkesinin depo düzeninde uygulanışı.
