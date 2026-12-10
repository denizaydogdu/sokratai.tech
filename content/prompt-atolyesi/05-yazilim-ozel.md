---
slug: yazilim-ozel
baslik: Yazılım-Özel
aciklama: Kod yazdırma, ajan yönetimi ve mimari bağlamında prompt yazma. Bu kategori tüm programın kalbi: AGENTS.md, spesifikasyona dayalı talimat (spec-driven), testle tanımlanmış görev (test-driven), kod incelemesi (code review).
---

### Bu bölümde ne öğreneceksin?

Buraya kadarki teknikler her işte geçerliydi. Bu bölüm yalnızca yazılım işine özgü: kod yazan bir yapay zekâ ajanını nasıl yöneteceğin. Ajanın projenin kurallarına uymasını sağlamayı, ona reçete yerine sözleşme vermeyi, değişikliği gerçekten uygulatmayı ve kapsamı dar tutmayı öğreneceksin.

**Bu bölümün yeni terimleri:**

- **Kod ajanı** (İng. *coding agent*): projenin dosyalarını okuyup değiştirebilen, komut çalıştırabilen yapay zekâ aracı. Claude Code ve Cursor bunun örnekleri.
- **AGENTS.md / CLAUDE.md**: projenin kökünde duran, ajanın her seferinde okuduğu kural dosyası. "Bu projede şöyle çalışılır" der.
- **PR** (İng. *pull request*): bir kod değişikliğini ekibin onayına sunma paketi.
- **Katman** (İng. *layer*): kodun sorumluluklara göre ayrılmış bölümleri (veri erişimi, iş kuralları, web arayüzü gibi) ve aralarındaki bağımlılık yönü.
- **Deterministik**: aynı girdiye her seferinde aynı çıktıyı veren. Aritmetik deterministiktir; model değildir.

# agents-md | Ajan talimat dosyası (AGENTS.md) | ai:false

## Görev
Bir yapay zekâ kod ajanının projende **tutarlı davranması** için bir talimat dosyasına (AGENTS.md / CLAUDE.md) koyacağın bir kural yaz. Kuralı, ajanın gerçekten uyacağı biçimde ifade et.

## Kötü örnek
`Kod temiz ve iyi olmalı. Best practice'lere uy. Kaliteli kod yaz.`

## İpucu
Muğlak "iyi/temiz" kuralları ajanı yönlendirmez. Kural spesifik olsun ve mümkünse bir örnek göstersin.

## İdeal çözüm
```
## Test
- Bir servis metodu eklerken/değiştirirken aynı PR'da birim testi ekle.
- Test adı davranışı anlatsın:
  ör. `bosListedeVarsayilanDoner()`, `test1()` değil.
```

## Neden
2026'da AGENTS.md (ve Claude Code için CLAUDE.md) kod ajanları için **yaygın bir standart** oldu: ajan her oturumda bu dosyayı okur ve kurallara uymaya çalışır. İyi bir talimat dosyasının üç kuralı var: **kısa tut** (uzun dosya dikkati dağıtır), **kural başına bir örnek koy** ("göster, anlatma") ve **yalnızca varsayılandan sapan kuralları yaz** (ajanın zaten bildiği genel şeyleri değil). "İyi kod yaz" bir kural değil; "servis değişikliğine aynı PR'da (pull request: değişikliği ekibin onayına sunma isteği) test ekle" bir kuraldır.

Şerh: bu dosya bir garanti değil, bir yönlendirmedir. Ajan kuralı kaçırabilir, özellikle dosya uzadıkça. Gerçekten uyulması şart olan kuralları **makineye zorlatmalısın**: derleme, test, mimari kuralı denetleyen otomatik kontroller. Talimat dosyası niyeti taşır; kapıyı kod tutar.

# spec-driven | Hedef + kısıt + çıktı sözleşmesi | ai:false

## Görev
Modele adım adım reçete vermek yerine, **hedefi, kısıtları ve beklenen çıktıyı** verip detayları ona bırakan bir prompt yaz.

## Kötü örnek
`önce ContractRepo class'ı aç, sonra findById metodu ekle, sonra Optional dön, sonra test yaz, sonra...`

## İpucu
Her ara adımı yazmak modeli boğar ve senin işini artırır. Ne istediğini (hedef), sınırları (kısıt) ve nasıl teslim edileceğini (çıktı) söyle; nasıl yapılacağını modele bırak.

## İdeal çözüm
**Hedef:** Sözleşmeleri kimliğine (id) göre getiren bir depo (İng. *repository*: veriye erişimden sorumlu katman) ekle. **Kısıtlar:** mevcut katman yönüne uy (repo yalnızca types'a bağlı), bulunamayan kimlikte boş Optional dön, yeni bağımlılık ekleme. **Çıktı:** repo arayüzü + implementasyon + bir birim testi. Ara adımları bana sormana gerek yok; bu sözleşmeye uyduğun sürece uygulama detayı sana ait.

## Neden
Düşünen modern modeller ayrıntıyı doldurmakta başarılıdır. Onlara her ara adımı dikte etmek (mikro-yönetim) hem zaman kaybıdır hem de modelin kendi iyi çözümünü bulmasını engeller. 2026'da önerilen yol **spesifikasyona dayalı** (spec-driven) çalışmaktır: net bir hedef, güçlü kısıtlar, açık bir çıktı sözleşmesi ver; "nasıl"ı modele bırak. Sen sonucu **sözleşmeye göre** denetlersin. Bu, "önce planla" ile birleşir: büyük işte önce planı onaylat, sonra sözleşmeyle serbest bırak.

Ne zaman ters teper: hedef gerçekten belirsizse ya da doğru çözüm senin bildiğin ama modelin göremeyeceği bir yerel kısıta bağlıysa, serbest bırakmak yanlış yöne hızlı gitmek olur. Böyle durumlarda önce planı gör, sonra serbest bırak.

# emir-kipi | Kod ajanına emir kipi | ai:false

## Görev
Bir kod ajanının bir değişikliği gerçekten **uygulamasını** (sadece önermesini değil) istiyorsun. Doğru kiple bir prompt yaz.

## Kötü örnek
`bu fonksiyonu nasıl daha hızlı yapabiliriz, bir bakar mısın?`

## İpucu
"Bakar mısın / önerir misin" dersen model sadece önerir, dosyaya dokunmaz. Uygulatmak istiyorsan emir ver.

## İdeal çözüm
Aşağıdaki fonksiyonu, gereksiz döngüyü tek geçişe indirerek hızlandır ve **değişikliği doğrudan uygula**. Davranışı ve imzayı koru. Değişiklikten sonra ilgili testi çalıştır.

```
[fonksiyon]
```

## Neden
2026'da modeller talimat kipine çok duyarlı hale geldi. "Bir bakar mısın", "önerir misin", "nasıl yapabiliriz" gibi ifadeler modele **sadece öneri** ürettirir; model dosyaya dokunmaz. Bir değişikliğin gerçekten uygulanmasını istiyorsan **emir kipi** kullan: "değiştir", "uygula", "ekle". Bu ayrım özellikle kod ajanlarında kritik: yanlış kip, "neden hiçbir şey değişmedi?" şaşkınlığının en sık nedenidir.

Ters yönü de bilinçli kullan: henüz karar vermediğin bir konuda emir kipi kullanma. "Bakar mısın" bir hata değil, **danışma kipidir**; keşif aşamasında doğru araçtır. Hata, uygulanmasını isterken danışma kipi kullanmaktır.

# test-driven | Testle tanımlanmış görev | ai:false

## Görev
Modele bir davranışı tarif etmek yerine, o davranışı **bir testle** tanımlayıp koda döktüren bir prompt yaz.

## Kötü örnek
`bir indirim hesaplama fonksiyonu yaz, işte kurallar: [uzun muğlak paragraf]`

## İpucu
Muğlak paragraf yerine, istediğin davranışı somut girdi→çıktı örnekleriyle (test gibi) tanımla; sonra o testleri geçen kodu iste.

## İdeal çözüm
Şu testleri geçen bir indirim fonksiyonu yaz:
- `hesapla(100, "yok") == 100`
- `hesapla(100, "yuzde10") == 90`
- `hesapla(100, "gecersiz")` → hata fırlatır

Önce bu davranışı karşıladığından emin ol, sonra kodu ver.

## Neden
Bir davranışı düzyazıyla tarif etmek belirsizliğe açıktır; aynı paragrafı iki kişi (ve model) farklı yorumlar. Testle tanımlamak (girdi→beklenen çıktı) davranışı **kesin ve doğrulanabilir** kılar: model tam olarak neyi karşılaması gerektiğini görür, sen de sonucu aynı testlerle denetlersin. Bu, hem prompt'u netleştirir hem de çıktıyı otomatik doğrulanabilir yapar. "Kabul kriteri"nin kod dünyasındaki en keskin halidir.

Bir tehlike var: test listesi eksikse model **yalnızca o testleri geçen** ama gerçek işi yapmayan kod yazabilir. En uç örneği, girdiye bakıp sabit değer döndüren bir fonksiyondur. Panzehir: testlerin davranışın sınırlarını (boş girdi, negatif değer, üst sınır) kapsaması ve "testleri geçmek için özel durum kodlaması yazma" kısıtı.

# review-iste | Kod incelemesi (review) isteme | ai:false

## Görev
Modelden bir kod parçasını incelemesini isterken, **neye bakacağını** net bir çerçeveyle söyleyen bir prompt yaz.

## Kötü örnek
`bu koda bir bakar mısın, iyi mi?`

## İpucu
"İyi mi" muğlak; model rastgele yorumlar döker. İnceleme eksenlerini sen belirle.

## İdeal çözüm
Aşağıdaki değişikliği incele ve **yalnızca gerçek sorunları** raporla, şu üç eksende: (1) doğruluk/hata (kenar durumları, null, yarış durumu), (2) güvenlik, (3) mevcut desene uymayan yerler. Her bulgu için: dosya:satır, sorun tek cümle, önerilen düzeltme. Sorun yoksa "temiz" de, sorun uydurma.

```
[diff]
```

## Neden
"Bu iyi mi?" muğlak sorusu, modeli rastgele ve genelde yüzeysel yorumlar dökmeye iter; model olmayan sorunları bile "bulur". İnceleme eksenlerini (doğruluk, güvenlik, desen uyumu) ve çıktı biçimini (dosya:satır, tek cümle, düzeltme) sen belirlersen, model odaklanır. "Sorun yoksa temiz de, uydurma" izni, gereksiz gürültüyü keser. İyi bir review prompt'u, aslında bir rubrik + uydurmayı önleyen kısıtın birleşimidir.

Dikkat edilecek bir ödünleşim (trade-off: bir şeyi kazanırken başka bir şeyden vazgeçmek) de var: "yalnızca gerçek sorunları raporla" gibi bir süzgeç, yeni modellerde **fazla iyi** çalışıyor. Model, emin olmadığı gerçek bir hatayı da eleyip susabilir. Kapsamlı tarama istiyorsan tersini söyle: "emin olmadıklarını da bildir, her bulguya güven düzeyi (yüksek/orta/düşük) ekle". Eleme işini sonra sen yap.

# llm-dostu-hata | LLM-dostu hata mesajı | ai:false

## Görev
Modelden, bir kod ajanının okuyup **kendi başına düzeltebileceği** bir hata mesajı yazmasını iste. Yani mesaj, bir yapay zekânın kök nedene ulaşmasına yetecek bağlamı taşısın. (LLM = büyük dil modeli, bu atölyede kısaca "model" dediğimiz şey.)

## Kötü örnek
`throw new Exception("Hata");`  ← ajan bununla ne yapsın?

## İpucu
"Hata oluştu" bir insana bile yaramaz, bir ajana hiç. İyi bir hata mesajı şunları içerir: ne oldu, hangi girdiyle, ne bekleniyordu.

## İdeal çözüm
Bu doğrulama koduna, bir yapay zekâ ajanının okuyup düzeltebileceği bir hata mesajı ekle. Mesaj şunları içersin: **ne** oldu (hangi kural çiğnendi), **hangi girdiyle** (sorunlu değerin kendisi), **ne bekleniyordu**. Örnek biçim: `"Geçersiz vade: 0 ay geldi; vade 12–60 ay aralığında olmalı."`

```
[doğrulama kodu]
```

## Neden
2026'da kodunun bir kısmını yapay zekâ ajanları okuyup onaracak. "Hata oluştu" ya da `Exception("null")` gibi mesajlar ajana (ve insana) hiçbir ipucu vermez. Ajan kök nedeni bulmak için körlemesine dosya okumak zorunda kalır, token ve zaman harcar, yanlış yeri düzeltir. İyi hata mesajı üç şeyi taşır: **ne** çiğnendi, **hangi değerle**, **ne bekleniyordu**. Bu, hata mesajını bir suçlamadan bir **tanıya** çevirir; böylece hem insan hem ajan doğrudan çözüme gider.

Bir sınır: mesaja her şeyi koymak da doğru değil. Kullanıcıya dönen mesajlarda hassas veri (parola, kişisel bilgi, tam sorgu) **görünmemeli**; ayrıntıyı log'a yaz, kullanıcıya sade mesajı göster.

# hesap-koda | Deterministik işi koda yönlendir | ai:false

## Görev
Modelden bir harcama listesinin analizini istiyorsun: toplamlar, ortalamalar ve anormallikler.
Sayısal kısmın **kesin** olmasını garanti eden bir prompt yaz.

## Kötü örnek
`şu harcama listesinin toplamını, ortalamasını ve dikkat çeken kalemleri söyle: [veri]`

## İpucu
Model olasılıksal bir metin üreticidir (aynı soruya her seferinde aynı cevabı vermeyebilir); aritmetik ise deterministik iş ister (aynı girdiye her seferinde aynı sonuç). Kafadan hesap bazen
tutar, bazen **ikna edici biçimde yanlış** olur. En tehlikelisi de budur. İki işi ayır: hesabı kim
yapmalı, yorumu kim?

## İdeal çözüm
Aşağıdaki harcama listesini analiz et. **Tüm toplam ve ortalamaları kod yazarak hesapla ve kodu
çalıştır; kafadan hesaplama.** Sonra, kodun ürettiği kesin sayılar üzerinden olağandışı görünen
kalemleri gerekçesiyle yorumla. Veri: `[veri]`

## Neden
Modelin iki farklı yeteneğini karıştırmamak, üretimde (canlı ortamda) çalışan yapay zekâ sistemlerinin en önemli mimari derslerinden biridir:
**yorum/muhakeme modele, deterministik hesap koda (araca).** Model aritmetikte yanılabilir ve
yanlış sonucu kendinden emin açıklar. Bu, halüsinasyonun sayısal yüzüdür. "Kod yazarak hesapla ve çalıştır"
talimatı işi deterministik bir yürütücüye devreder; model sonra o **kesin** sonucu yorumlar. Bu,
büyük ölçekte araç çağırmanın (tool calling: modelin bir işi dışarıdaki bir programa yaptırıp sonucu geri alması;
MCP de araçları modele bağlamak için yaygın kullanılan standart protokoldür) varlık nedenidir: araçlar, modelin olasılıksal
dünyasına deterministik adalar açar. Kural: sonucun kesin olması gereken sayı, tarih ve para hesaplarını **kafadan değil, kodla** yaptır.

Şerh: bu, hatayı yok etmez, **yerini değiştirir**. Model yanlış formülü kodlarsa sonuç yine yanlış olur,
ama artık yanlışlık görünür ve denetlenebilir bir yerdedir. Ayrıca araç çağırmanın da bedeli vardır:
her çağrı zaman ve token demek. İki sayıyı toplatmak için kod çalıştırmaya gerek yok. Son olarak, "kodu çalıştır" talimatı
yalnız kod çalıştırma aracı olan bir ortamda (kod ajanı, kod yorumlayıcılı sohbet) anlamlıdır. Aracı olmayan bir sohbette
model kodu çalıştırmış gibi yapıp sonucu yine kafadan yazabilir; orada kodu yazdır, sen çalıştır.

# cerrahi-degisiklik | Cerrahi değişiklik (kapsam sınırlama) | ai:false

## Görev
Bir kod ajanına mevcut bir hatayı düzelttirirken, **yalnızca gerekli satırlara dokunmasını**
garanti eden bir prompt yaz. Senaryo: doğrulama fonksiyonunda boş e-posta çökmeye yol açıyor.

## Kötü örnek
`validator'daki boş email bug'ını düzelt, bu arada kodu da genel olarak toparlayabilirsin`

## İpucu
"Bu arada toparla" daveti, ajanı istenmeyen elden geçirmeye (İng. *drive-by refactoring*) iter: yorumlar
değişir, istenmeyen doğrulamalar eklenir, değişiklik yığını şişer. Kapsamı SEN çiz; ilgisiz bulgular için ayrı
bir kanal tanımla.

## İdeal çözüm
Şu hatayı düzelt: boş e-posta `validate_user`'ı çökertiyor. **Kapsam:** yalnızca bu hatayı gideren
satırlar değişsin. Yorumlara, biçime, komşu koda, başka doğrulamalara DOKUNMA; mevcut stili koru.
Test: **değişen her satırın bu istekten kaynaklandığı gösterilebilmeli.** Düzeltme sırasında ilgisiz bir sorun
(ölü kod, eksik doğrulama) görürsen düzeltme; sonda tek satırlık not olarak bildir.

## Neden
Ajanlar "madem açtım, iyileştireyim" eğilimindedir; sonuç şişmiş bir değişiklik yığını, artan inceleme (review)
yükü ve bulanık bir proje geçmişidir. Kapsam sınırlama
(İng. *scope fencing*) bunu prompt seviyesinde keser: net hedef + dokunulmayacaklar listesi + izlenebilirlik
testi + ilgisiz bulgular için ayrı kanal ("bildir, düzeltme"). Emir kipiyle birleşince,
ajan yönetiminde değişiklikleri en çok küçülten tekniklerden biridir.

Bir şerh de ekleyelim: "en küçük düzeltme" her zaman doğru düzeltme değildir. Bazı hatalar gerçekten yapısaldır ve
yamayla kapatmak borcu büyütür. Kapsam sınırlama, **kararı sana geri getirmek** içindir: ajan sana "burada
asıl sorun şu" diye not bırakır, sen de büyük düzeltmeyi ayrı bir işte, bilerek yaparsın.

# tehdit-modeli | Tehdit modeli iste (STRIDE) | ai:false

## Görev
Ekibin küçük bir özellik ekliyor: kullanıcı profil fotoğrafı yükleyecek, dosya diske yazılacak ve herkese açık bir adresten sunulacak. Bir ajandan bu özellik için tehdit modeli (İng. *threat model*: sistemde neyin ters gidebileceğinin sistemli listesi) iste. Ajan güven sınırlarını (İng. *trust boundary*: verinin güvenilmeyen taraftan güvenilen tarafa geçtiği yer) göstersin ve neyi **değerlendiremediğini** de söylesin.

## Kötü örnek
`bu dosya yükleme özelliği güvenli mi? açıkları söyle`

## İpucu
"Güvenli mi?" sorusu ya rahatlatıcı bir "evet" ya da genel geçer bir açık listesi getirir. Ajana bir çerçeve (STRIDE'ın altı kategorisi), bir harita (veri nereden nereye akıyor, güven nerede değişiyor) ve bir çıktı biçimi ver. Bir de "bilemediklerin" alanı aç: depoda yazmayan bir sunucu ayarını hiçbir model tahmin edemez.

## İdeal çözüm
Profil fotoğrafı yükleme özelliği için STRIDE tehdit modeli çıkar. **Kapsam:** `POST /api/v1/profil/foto` ucu, `FotoService`, diske yazma ve fotoğrafın herkese açık sunulması. **Kaynak:** yalnız `web/ProfilController.java`, `service/FotoService.java`, `config/GuvenlikYapilandirmasi.java` ve `docs/kurulum.md`.

1. Önce veri akışını madde madde çiz (tarayıcı → ters vekil (reverse proxy) → uygulama → disk → herkese açık adres) ve **güven sınırlarını** işaretle.
2. Her sınırda STRIDE'ın altı kategorisini tek tek sor: kimlik taklidi, kurcalama, inkâr, bilgi ifşası, hizmet engelleme, yetki yükseltme.
3. Tablo ver: tehdit | mevcut önlem (dosya:satır) | kalan risk. Önlem yoksa "yok" yaz; önlemi kodda göstermeden "var" deme.
4. Sonda ayrı bir başlık aç: **"Değerlendiremediklerim"**. Depoda görmediğin için yargılayamadığın her şeyi (sunucu ayarları, ters vekil yapılandırması, disk izinleri) buraya yaz.

Kod yazma, düzeltme uygulama; yalnız modeli çıkar.

## Neden
Tehdit modellemenin dört sorusu vardır: ne üzerinde çalışıyoruz, ne ters gidebilir, ne yapacağız, iyi bir iş çıkardık mı? "Güvenli mi?" bu dördünü atlayıp doğrudan hükme gider. STRIDE ikinci soruyu altı kategoriye böler, böylece model (ve sen) aklına ilk geleni söyleyip durmaz; güven sınırı da nereye bakacağını gösterir. "dosya:satır" kuralı ajanın kendinden emin uydurmasına karşıdır: her önlem iddiasını açıp kontrol edebilirsin. "Değerlendiremediklerim" alanı en değerli kısımdır. Kaynaklardaki "Tehdit Modelleme ve STRIDE" metninde en pahalı tehditlerden biri koddan değil, canlı ortamdaki bir platform varsayılanından çıkmıştı.

Şerh: ajanın listesi bir taslaktır. Hangi riskin kabul edileceği bir iş kararıdır ve onu sistemin sahibi verir. Mümkünse taslağı başka bir modele bağımsız çıkart (ona sonucu değil kodu ver) ve iki listenin ayrıştığı yere bak; iki modelin anlaşması doğruluğun kanıtı değildir.

# test-kalitesi | Test kalitesini incelet | ai:false

## Görev
Ajan `IndirimService` için 14 test yazdı; hepsi yeşil, kod kapsamı (coverage: testlerin çalıştırdığı kod satırlarının oranı) %95. Bu testlerin gerçekten hata yakalayıp yakalamadığını bir modele incelet.

## Kötü örnek
`bu testler yeterli mi? eksik varsa birkaç test daha yaz`

## İpucu
"Yeterli mi?" sorusu kapsama bakar. Kapsam kodun çalıştığını söyler, sonucun kontrol edildiğini söylemez. "Birkaç test daha yaz" da sorunu çoğaltır. Modele bilinen tuzakları say ve her test için somut bir soru sor: bu test hangi hatayı yakalar?

## İdeal çözüm
Aşağıdaki testleri **yeni test yazmadan** incele. Her test için şunları cevapla:
1. Beklenen değer nereden geliyor: spec'ten (spesifikasyon) ya da elle yapılmış hesaptan mı, yoksa kodun kendi formülünden mi? İkincisiyse **totolojik test** (İng. *tautological test*) diye işaretle.
2. Sahte nesne (mock) yalnız dış bağımlılıkta mı, yoksa test edilen sınıfın kendisi mi taklit edilmiş?
3. Test dönen sonucu mu doğruluyor, yoksa yalnız "şu metot çağrıldı" mı diyor?
4. Sınır değerleri (0, negatif tutar, %100 indirim, boş sepet, `null` kupon) denenmiş mi?

Sonra kodda üç küçük bozulma (mutant) düşün: `>` yerine `>=`, indirim oranı 0,10 yerine 0,01, bir `if` bloğunun silinmesi. Her biri için **"hangi test kırmızı olur?"** sorusunu cevapla; hiçbiri olmuyorsa **"hayatta kalan mutant"** yaz.
Çıktı: test adı | sorun | hayatta kalan mutant | eklenecek tek doğrulama satırı.

```
[IndirimService.java]
[IndirimServiceTest.java]
```

## Neden
Ajan bir saatte yüzlerce test üretir; inceleyen ise çoğu zaman yalnız test adlarını okur. Kaynaklardaki "AI Çağında Test Kalitesi" metninin saydığı tuzaklar (totolojik test, test edilen sistemi taklit etmek, davranış yerine uygulamayı doğrulamak, eksik sınır değeri) tam da yeşil ama işe yaramaz testler üretir: kapsam %95 olabilir ve testler hiçbir sonucu kontrol etmiyor olabilir. "Hangi mutant hayatta kalır?" sorusu mutasyon testinin (İng. *mutation testing*: kodu bilerek bozup testlerin bunu yakalayıp yakalamadığına bakmak) elle yapılmış küçük hâlidir. "Yeni test yazma" kısıtı da bilinçlidir: zayıf testin ilacı daha çok zayıf test değil, önce teşhistir.

Şerh: modelin "bu mutant yakalanır" yargısı da bir tahmindir. Kesin cevabı bir mutasyon aracı (Java'da PIT) testleri gerçekten çalıştırarak verir; modelin incelemesi o aracın yerine geçmez, nereye bakacağını gösteren ilk süzgeçtir. Beklenen değerin nereden gelmesi gerektiğini ise yalnız amacı bilen insan yargılayabilir.

# sozlesme-once | Önce sözleşme: sözleşmeye dokunma | ai:false

## Görev
Elinde bir OpenAPI parçası (REST uçlarını, alanlarını ve yanıt kodlarını YAML ya da JSON ile tanımlayan standart sözleşme biçimi) ve ekibin hata modeli (hata yanıtlarının ortak gövde biçimi) var. Bir ajandan bu ucun uygulamasını iste. Ajan sözleşmeyi koda uydurmasın, kodu sözleşmeye uydursun.

## Kötü örnek
`sipariş iptal endpoint'ini yaz, dönüş formatını uygun gördüğün gibi ayarla`

## İpucu
"Uygun gördüğün gibi" dersen alan adlarını, durum kodlarını ve hata biçimini ajan seçer; o uca bağlı istemci (ör. mobil uygulama) kırılır. Sözleşmeyi bağlama koy, onu **değişmez** ilan et ve sözleşmeyi değiştirmesi gerekirse durup sormasını söyle.

## İdeal çözüm
Aşağıdaki sözleşmeyi **değiştirmeden** uygula. Sözleşme tek doğruluk kaynağı: alan adları, türler, durum kodları ve hata biçimi aynen kalır.

```yaml
/api/v1/siparisler/{id}/iptal:
  post:
    responses:
      "200":
        description: İptal edildi. Zaten iptalse yine 200 döner, ikinci kez yazılmaz.
      "400":
        description: İstek biçimi bozuk (ör. geçersiz id).
      "404":
        description: Sipariş yok ya da bu kullanıcıya ait değil.
      "422":
        description: Kargoya verilmiş sipariş iptal edilemez.
```

Hata gövdesi RFC 9457 biçiminde (`application/problem+json`): `type`, `title`, `status`, `detail` ve ek alan `errorCode` (ör. `SIPARIS_KARGODA`).
**Kısıtlar:** 400 yalnız istek biçimi bozuksa; 422 veritabanındaki duruma bağlı iş kuralında. Uç idempotent olsun: aynı istek tekrar gelirse ikinci kez yazma. Başkasının siparişine 404 dön. **Sözleşmeyi ya da var olan bir sözleşme testini değiştirmen gerekirse dur ve bana sor.**
**Bitti:** her yanıt kodu için bir controller testi var, hata gövdesi alan alan doğrulanıyor, `./mvnw verify` yeşil.

## Neden
Sözleşme önce (İng. *contract-first*) yaklaşımında doğruluk kaynağı, koddan önce yazılmış belgedir. Ajana sözleşmeyi verip "uygun gördüğün gibi" dersen sözleşme fiilen kodun kendisi olur ve her üretimde biraz kayar. Kaynaklardaki "Önce Sözleşme" metni ajanların bilinen bir kısa yolunu anlatır: test kırmızıysa testi değiştirmek. Sözleşmeyi kilitleyen bir testi değiştirmek gerekiyorsa sözleşme değişiyor demektir; bu bir kırıcı değişiklik (İng. *breaking change*) kararıdır ve insana aittir. Hata modelini (RFC 9457 Problem Details) ve 400/422 ayrımını bir kez açıkça yazmak, ajanın her uçta başka bir hata biçimi icat etmesini önler. İdempotentlik notu da tekrar denenen isteğin zarar vermesini önler.

Şerh: var olan bir servisin kendine ait bir hata biçimi varsa (ör. `{hata, detay}`), yeni uçta RFC 9457'ye geçmek de bir sözleşme değişikliğidir. Ajana "doğrusu bu" diye yeni biçim dayattırma; mevcut biçimi yaz, geçişi ayrı bir iş yap.

# once-kirmizi-test | Hatayı önce kırmızı testle kanıtlat | ai:false

## Görev
Kullanıcılar, ayın son gecesi verilen siparişlerin aylık raporda bir sonraki aya düştüğünü bildiriyor. Bir ajana bu hatayı düzelttir, ama önce hatanın gerçekten var olduğunu bir testle kanıtlat.

## Kötü örnek
`rapordaki ay sonu bug'ını düzelt, testler geçsin`

## İpucu
"Testler geçsin" hedefi ajana en kısa yolu açar: testi değiştirmek ya da belirtiyi gizlemek. Sırayı sen koy: önce yeniden üret, kırmızıyı gör ve sebebini oku, sonra düzelt. Var olan testlere dokunmayı yasakla.

## İdeal çözüm
Bu hatayı şu sırayla ele al ve her adımın çıktısını göster:
1. **Yeniden üret:** hatayı gösteren en küçük testi yaz (ör. 31 Ocak 23:30'da, `Europe/Istanbul` saatinde verilen sipariş Ocak raporunda görünmeli).
2. **Kırmızıyı göster:** testi çalıştır, çıktısını yapıştır. Test **doğru sebeple** kırmızı olmalı: hata mesajı bildirilen belirtiyle örtüşsün. Derleme hatası ya da eksik test verisi sayılmaz. Test yeşil çıkarsa dur: hatayı yeniden üretemedin demektir; düzeltmeye geçme, bana bildir.
3. **Düzelt:** belirtiyi değil nedeni değiştir. Var olan hiçbir teste dokunma, test atlatan işaret (`@Disabled`) ekleme.
4. **Yeşili göster:** önce yeni test, sonra bütün takım.
5. Testin adı davranışı anlatsın; test regresyon testi (İng. *regression test*: düzeltilmiş bir hatanın geri dönmesini yakalayan test) olarak kalsın.

## Neden
Hata raporuna ilk refleks kodu açıp düzeltmektir. Ajanda bu refleks daha güçlüdür ve "testler geçsin" hedefi ona yasak kısa yolları açar. Kaynaklardaki "AI Çağında Test Kalitesi" metninin sistematik hata ayıklama bölümündeki "önce kırmızı test" sırası üç şey kazandırır: hatanın anlaşıldığını kanıtlar (yeniden üretemediğin hatayı düzelttiğini bilemezsin), düzeltmenin işe yaradığını ölçer (kırmızıdan yeşile) ve hatanın geri dönmesini yakalayan bir regresyon testi bırakır. "Test yeşil çıkarsa dur" maddesi kritiktir: yoksa ajan yanlış bir hipotezi "düzeltir" ve gerçek hata yerinde kalır.

Şerh: her hata ucuz bir testle yeniden üretilemez (yarış durumu, yalnız canlıdaki yükte görülen yavaşlık). Orada önce gözlem gerekir: log, iz, ölçüm. Kaynaklardaki "Teslimat Hattı ve Gözlemlenebilirlik" metni bu yüzden hata ayıklamanın öbür yarısıdır. Hedef yine aynı kalır: kök neden bulununca onu bir teste çevir.

# yazilim-birlestir | Yazılım tekniklerini birleştir | ai:true

## Görev
Öğrendiklerini birleştir. Senaryo: bir kod ajanına, mevcut bir servise yeni bir metot ekletmek istiyorsun. Değişiklik projenin kurallarına uygun, test edilmiş ve doğrudan uygulanmış olmalı. En iyi prompt'u yaz. Bu alıştırmayı AI Öğretmen değerlendirir, ama yalnız yerel modda (uygulamayı kendi bilgisayarında kendi API anahtarınla çalıştırdığında). Herkese açık sitede AI değerlendirmesi kapalı; orada prompt'unu ideal çözümle karşılaştır.

## İpucu
Hedef+kısıt+çıktı sözleşmesi ver (spec-driven), emir kipi kullan (uygula, öner değil), davranışı testle tanımla ve projenin talimat dosyasındaki kurala (test ekle) uymasını iste.

## İdeal çözüm
**Hedef:** `RaporService`'e, bir haftanın tamamlanma yüzdesini dönen bir metot ekle. **Kısıtlar:** mevcut katman yönüne uy, yeni bağımlılık ekleme, imzayı `int haftaYuzdesi(int haftaNo)` yap. **Çıktı sözleşmesi:** metot + aynı PR'da davranışını doğrulayan bir birim testi (boş hafta → 0, tam hafta → 100). Değişikliği **doğrudan uygula**, sonra testi çalıştır. Ara adımları sormana gerek yok.

## Neden
Gerçek kod işinde teknikler birlikte çalışır: spec-driven ile hedefi/kısıtı/çıktıyı verirsin (mikro-yönetmeden), emir kipiyle uygulatırsın (öneri değil), testle davranışı kesinleştirirsin ve projenin talimat dosyasındaki kurallara (test ekle, katmana uy) uymasını istersin. Bu birleşim, kod ajanını güvenle yönetmenin özüdür; programda öğrendiğin ajan yönetimi ilkelerinin prompt seviyesindeki karşılığıdır.

Son hatırlatma: bu kalıp iyi bir varsayılan, evrensel bir reçete değil. Keşif işinde (henüz ne istediğini bilmiyorsun) sözleşme yazamazsın; orada önce konuşup öğrenirsin. Kalıbı, **hedefin net olduğu** işlerde kullan.
