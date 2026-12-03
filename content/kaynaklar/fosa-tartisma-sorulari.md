---
baslik: "FoSA Bölümlerine Göre Çalışma Soruları: Bölüm Bölüm Öz-Sınav"
yazar: "SokratAI'ın kendi çalışma soruları; bölüm konuları: Mark Richards & Neal Ford, Fundamentals of Software Architecture (O'Reilly, 2. baskı, 2025)"
dil: "Türkçe özgün soru bankası (diyagramsız)"
tarih: "2026-12-02"
url: "https://fundamentalsofsoftwarearchitecture.com"
etiketler: 2,4,5,6,9,10,11,12
---

### Bu metin ne anlatıyor?
Bu bir anlatım metni değil, bir **soru bankasıdır**. Sorular, Mark Richards ile Neal Ford'un
*Fundamentals of Software Architecture* (Yazılım Mimarisinin Temelleri, O'Reilly, 2. baskı, 2025)
kitabının bölüm sırasını izler. Ama soruların hiçbiri kitaptan çevrilmedi: her bölümün **konusundan**
yola çıkarak bizim yazdığımız özgün çalışma sorularıdır. Kitabın kendi bölüm sonu soruları için
kitaba bak (kitabın sitesi: fundamentalsofsoftwarearchitecture.com).

Soruların çoğu bir senaryo kurar ve senden karar ister: "şu durumda ne yaparsın, neden?" Tek doğru
cevap yoktur; iyi cevap, seçtiğin yolu ve vazgeçtiğin şeyi açıkça söyleyen cevaptır. Cevaplar
bilerek verilmedi.

Bu yüzden burada diyagram yok: anlatılan bir konu değil, sınanan bir düşünme biçimi var.

**Nasıl kullanılır:** İlgili bölümü ya da haftanın dersini çalıştıktan sonra soruları **kaynağa
bakmadan** yanıtlamayı dene; cevabını sohbet paneline yazıp öğretmenle tartış (yerel modda Değerlendir'e yazıp puanlatabilirsin; sitede bu özellik kapalı). Cevabı
hemen aramak yerine önce zorlanmak, öğrenmeyi kalıcı kılan şeyin ta kendisidir (buna *geri getirme
pratiği*, retrieval practice denir). Her başlıktaki hafta numarası, konunun programda işlendiği
haftayı gösterir.

### Sorularda geçen kısaltmalar ve terimler
- **FoSA**: *Fundamentals of Software Architecture*, yani soruların konu sırasını aldığı kitap.
- **Anti-desen** (anti-pattern): İlk bakışta makul görünen ama tekrar tekrar zarar verdiği
  görülmüş yaygın çözüm. Yani "yapılmaması gereken kalıp".
- **Karakteristik / "-ility"**: Sistemin kalite özelliği: ölçeklenebilirlik, güvenilirlik,
  test edilebilirlik gibi. İngilizcede çoğu `-ility` ile bittiği için toplu olarak böyle anılır.
- **Domain** (iş alanı): İşin kendisi: sipariş, ödeme, stok gibi. Teknik katmanın karşıtı.
- **Quantum** (mimari kuantum): Kendi başına yayına alınabilen, çalışması için başka bir
  parçaya muhtaç olmayan en küçük bağımsız birim.
- **Ödünleşim** (trade-off): Bir şeyi kazanırken başka bir şeyden vazgeçmek.

## Bölüm 1: Giriş (Hafta 5)
- Bir arkadaşın "mimari, projenin başında çizilen kutu diyagramıdır" diyor. SokratAI'dan bir
  örnek vererek bu tanımın neyi eksik bıraktığını anlat.
- Son bir ayda verdiğin üç teknik kararı yaz. Hangisini mimari, hangisini tasarım kararı
  sayarsın? Ayrımı yaparken neye baktın?
- "Her şey bir ödünleşimdir" sözünü, ödünleşimi olmadığını düşündüğün bir kararla sına: o
  kararın gerçekten bir bedeli yok mu, yoksa bedeli henüz görmedin mi?
- Bir ekipte mimar rolü olmasaydı hangi işler sahipsiz kalırdı? Tek kişilik bir projede bu
  işleri kim üstlenir?

## Bölüm 2: Mimari Düşünme (Hafta 5)
- Ekipte biri, sadece bir servisin kendi içini ilgilendirdiğini düşündüğü bir kütüphane
  değişikliği yapıyor. Bu değişikliğin aslında mimari bir etkisi olduğunu hangi işaretlerden
  anlarsın?
- Teknik bilgini üç kümeye ayır: iyi bildiklerin, var olduğunu bilip içini bilmediklerin,
  adını bile duymadıkların. Üçüncü kümeyi küçültmek için bu hafta ne yapabilirsin?
- Bir yapay zekâ kodlama ajanı (agent) her gün kodun büyük kısmını yazıyorsa, kod yazma
  becerini korumak için hangi alışkanlıkları sürdürürsün?
- Bir teknolojiyi derinlemesine öğrenmek ile beş alternatifini yüzeysel tanımak arasında
  seçim yapman gerekiyor. Hangi durumda hangisini seçersin?

## Bölüm 3: Modülerlik (Hafta 5, 9)
- SokratAI'daki bir paketi (örneğin `service` ya da `ai`) seç. İçindeki sınıfların birbirine
  ne kadar ait olduğunu, yani uyumunu (cohesion), nasıl değerlendirirsin? Bir sınıfın yanlış
  yerde durduğunu gösteren işaret ne olurdu?
- İki modül aynı JSON alan adlarına güveniyor. Bir alanın adını değiştirdiğinde ne bozulur?
  Bu bağlaşımı (coupling) nasıl daha zayıf hâle getirirsin?
- Bir metodun parametre sırasına bağımlı kod ile parametre adına bağımlı kod arasında, ileride
  değişiklik maliyeti açısından ne fark vardır?
- Derleyicinin yakalayamadığı, yalnız program çalışırken ortaya çıkan bir bağımlılığa kendi
  kodundan örnek ver. Bunu derleme anında görünür hâle getirmenin bir yolunu öner.
- Bir ajanın yazdığı kodda modül sınırlarını aşan çağrıları nasıl fark edersin? İnsan gözüne
  güvenmek yerine hangi otomatik kontrolü koyarsın?

## Bölüm 4: Mimari Karakteristikler (Hafta 5)
- SokratAI gibi tek kişilik, girişsiz bir eğitim sitesinde en çok hangi üç karakteristik öne
  çıkar? Hangisini bilerek ikinci plana atarsın?
- Bir müşterinin hiç söylemediği ama yokluğunda sistemi kesinlikle reddedeceği bir kalite
  özelliğine örnek ver. Bunu gereksinim listesine nasıl taşırsın?
- "Kod okunabilir olsun" isteği bir mimari karakteristik midir, yoksa iyi bir tasarım
  alışkanlığı mı? Kararını gerekçelendir.
- Aynı karakteristik (örneğin "güvenlik") bir bankacılık uygulamasında ve bir blog platformunda
  ne kadar farklı anlamlara gelir? Bu farkı somut bir gereksinimle göster.

## Bölüm 5: Karakteristikleri Belirlemek (Hafta 5)
- Bir paydaş size on iki karakteristiğin hepsinin "kritik" olduğunu söylüyor. Listeyi üçe
  indirmek için ona hangi soruları sorarsın?
- Bir kampanya sitesinin trafiği yılda iki gün yirmi katına çıkıyor, diğer günler sakin.
  Burada asıl ihtiyaç ölçeklenebilirlik mi, yük artışına hızla uyum sağlayabilme mi? Seçimin
  maliyeti nasıl etkiler?
- "Kullanıcılar hızlı yanıt istiyor" cümlesini ölçülebilir bir karakteristiğe dönüştür. Hangi
  sayıyı, hangi koşulda ölçersin?
- Kullanıcı hikâyelerinde hiç geçmeyen ama alan bilgisinden çıkardığın bir karakteristiğe
  örnek ver. Bunu paydaşa nasıl doğrulatırsın?

## Bölüm 6: Ölçüm ve Yönetişim (Hafta 4, 5)
- SokratAI'da ArchUnit ile korunan katman yönü kuralı bir uygunluk fonksiyonu (fitness
  function) örneğidir. Projede henüz korunmayan bir karakteristik seç ve onu koruyacak bir
  otomatik kontrol tasarla.
- Karmaşıklığı yüksek bir metodun bir ajan tarafından yazıldığını fark ettin. Bunu her
  derlemede yakalayacak bir eşik koymanın artısı ve eksisi ne olur?
- "Sistem güvenilir olmalı" gibi ölçülemeyen bir hedefi, CI hattında (sürekli entegrasyon)
  koşturulabilir bir teste nasıl dönüştürürsün?
- Bir uygunluk fonksiyonu sürekli yanlış alarm veriyor ve ekip onu kapatmak istiyor. Ne
  yaparsın?

## Bölüm 7: Karakteristiklerin Kapsamı (Hafta 5, 6)
- Bir e-ticaret sisteminde ödeme kısmı yüksek tutarlılık, ürün arama kısmı yüksek hız istiyor.
  Bu iki ihtiyacı aynı dağıtım (deployment) biriminde tutmanın bedeli nedir?
- Beş ayrı servisin hepsi tek bir ortak veritabanına yazıyorsa, bu sistemi bağımsız
  parçalardan oluşmuş sayabilir misin? Gerekçelendir.
- Bir servis, yanıt veremeyen başka bir servisi senkron olarak bekliyor. Bu durumun
  ölçeklenebilirlik ve kullanılabilirlik üzerindeki etkisini somut olarak anlat.
- SokratAI'ın OpenRouter'a yaptığı çağrıyı düşün. Bu dış bağımlılık sitenin hangi
  karakteristiklerini doğrudan etkiliyor ve etkiyi nasıl sınırlarsın?

## Bölüm 8: Bileşen Tabanlı Düşünme (Hafta 6, 9)
- Bir okul yönetim sistemini önce teknik katmanlara (arayüz, iş kuralı, veri), sonra iş
  alanlarına (öğrenci, ders, not) göre böl. "Not hesaplama kuralını değiştir" isteği her iki
  yapıda kaç yere dokunur?
- Veritabanı tablolarına bakarak her tabloya bir bileşen açan bir tasarım gördün. Bu yaklaşım
  ileride hangi sorunları doğurur?
- Yeni bir projede ilk bileşen listesini çıkarırken nereden başlarsın: kullanıcıların
  yaptığı işlerden mi, sistemin içinden akan süreçlerden mi? Bir örnekle karşılaştır.
- Bir bileşenin fazla büyüdüğünü ve bölünmesi gerektiğini gösteren üç işaret yaz.

## Bölüm 9: Stillerin Temelleri (Hafta 6)
- Yerelde sorunsuz çalışan bir servis çağrısı canlıda ara ara zaman aşımına uğruyor. Ağ
  hakkında hangi yanlış varsayımlar bu hatayı gizlemiş olabilir?
- Bir monoliti iki servise böldüğünde ortaya çıkan, eskiden hiç düşünmediğin üç yeni işi say
  (örneğin hata ayıklama ya da veri tutarlılığı).
- Bir servis, karşı tarafın yalnız iki alanını kullandığı halde her çağrıda kırk alanlık
  büyük bir nesne gönderiyor. Bunun sakıncası nedir, nasıl düzeltirsin?
- "Katmanlı mimari" ile "CQRS" aynı düzeyde kavramlar mıdır? Bir mimari stili, tek bir
  sorunu çözen bir desenden nasıl ayırırsın?

## Bölüm 10: Katmanlı Mimari (Hafta 6, 9)
- SokratAI'da `web` katmanındaki bir sınıf `repo` katmanına doğrudan erişmek istiyor. Buna izin
  vermenin kısa ve uzun vadeli sonuçları nedir?
- İsteklerin büyük çoğunluğu iş mantığı eklemeden katmanlardan aynen geçip veritabanına
  ulaşıyor. Bu bir sorun mudur? Hangi oranda endişelenmeye başlarsın?
- Küçük bir ekip, kısa sürede bir iç yönetim paneli yazacak. Katmanlı mimariyi seçmeleri için
  hangi gerekçeler yeterlidir?
- Katmanlı bir yapıda tek bir iş kuralını değiştirmek neden birden fazla katmana dokunmayı
  gerektirebilir? Bu, Hafta 9'daki hexagonal yaklaşımla nasıl karşılaştırılır?

## Bölüm 11: Modüler Monolit (Hafta 6, 9)
- SokratAI tek bir dağıtım birimi olarak çalışıyor. Onu bir modüler monolite dönüştürmek
  isteseydin hangi modülleri çıkarırdın ve sınırlarını nasıl korurdun?
- İki modül birbirine doğrudan çağrı yapıyor. Araya bir aracı koymak ile doğrudan çağrıyı
  korumak arasında nasıl seçim yaparsın?
- Modüler monolitte modül sınırlarının zamanla aşınmasını hangi otomatik kontrollerle
  önlersin?
- Bir modül diğerlerinden çok daha fazla yük alıyor. Modüler monolitte bu sorunu çözmek neden
  zordur ve hangi noktada modülü ayırmayı düşünürsün?

## Bölüm 12: Pipeline Mimarisi (Hafta 6)
- SokratAI'ın içerik dosyalarını işleyip HTML üreten bir akışı boru hattı (pipeline) olarak
  tasarla. Hangi adımlar olur, her adım neyi alır, neyi verir?
- Boru hattındaki adımlardan biri yavaş. Bu tek adımı hızlandırmak için bütün hattı
  değiştirmen gerekir mi? Gerekçelendir.
- Bir adım hem sonucu bir sonraki adıma iletmek hem de ayrı bir denetim kaydı üretmek
  istiyor. Bunu hattın sadeliğini bozmadan nasıl kurarsın?
- Kullanıcıyla anlık etkileşim gerektiren bir sistem için boru hattı neden kötü bir
  seçim olabilir?

## Bölüm 13: Mikrokernel (Hafta 6)
- Bir kod düzenleyicinin (editor) eklenti sistemini düşün. Çekirdekte ne kalmalı, eklentiye ne
  bırakılmalı? Sınırı nasıl çizersin?
- Farklı müşterilere farklı vergi kuralları uygulayan bir fatura sistemi, sabit çekirdek ve
  takılabilir eklenti yapısıyla nasıl kurulur?
- İki eklenti birbirinin verisine ihtiyaç duymaya başladı. Bunu çekirdek üzerinden mi çözersin,
  eklentiler arası doğrudan bağla mı? Riskleri karşılaştır.
- Üçüncü bir tarafın yazdığı eklenti senin arayüzüne uymuyor. Çekirdeği değiştirmeden onu
  sisteme nasıl katarsın?

## Bölüm 14: Servis Tabanlı Mimari (Hafta 6)
- Bir monoliti dört-beş büyük iş servisine ayırmaya karar verdin ve veritabanı şimdilik ortak
  kalacak. Bu ara adımın en büyük riski nedir, nasıl yönetirsin?
- Ortak veritabanında bir tablonun yapısını değiştirmek, onu kullanan tüm servisleri nasıl
  etkiler? Etkiyi daraltmak için ne yaparsın?
- Servis tabanlı bir sistemde servislerden biri diğerlerinden çok daha sık değişiyor. Bu
  servisi ayrı bir veritabanına taşımak için hangi kanıtı ararsın?
- Mikroservislere geçmek yerine bu stilde kalmanın daha akıllıca olduğu bir durum tarif et.

## Bölüm 15: Event-Driven Mimari (Hafta 6, 11)
- Bir sipariş verildiğinde stok düşülmeli, fatura kesilmeli ve kargo hazırlanmalı. Bunu olay
  güdümlü (event-driven) kurduğunda, adımlardan biri başarısız olursa ne olur?
- Kuyruktaki bir mesaj her işlenişte hata verip arkadakileri bekletiyor. Bu durumu fark etmek
  ve sistemi açık tutmak için ne kurarsın?
- Bir olay yayınlanıyor ama şu an onu dinleyen hiçbir servis yok. Bu olayı yayınlamayı
  sürdürmenin artısı ve eksisi nedir?
- Bir sistemde olay türleri o kadar çoğaldı ki hangi olayın neyi tetiklediğini kimse
  izleyemiyor. Bunu nasıl toparlarsın?
- SokratAI'da mesaj kuyruğu (broker) yok. Arka planda yapılması gereken bir iş çıksa, kuyruk
  kurmadan bunu nasıl güvenilir biçimde yaparsın?

## Bölüm 16: Space-Based Mimari (Hafta 6, 11)
- Bir bilet satış sitesine satış açıldığı anda milyonlarca istek geliyor. Veritabanını
  isteklerin yolundan çıkarıp veriyi bellekte tutmak bu sorunu nasıl hafifletir, yeni hangi
  sorunu doğurur?
- Bellekteki veri birkaç sunucu arasında kopyalanıyorsa, aynı koltuk iki kişiye satılabilir
  mi? Bu riski nasıl azaltırsın?
- Bellekteki değişiklikler veritabanına geç yazılıyor. Bu gecikme sırasında sistem çökerse ne
  kaybedilir, kaybı nasıl sınırlarsın?
- Bu tür bir sistemi test etmek neden zordur? Canlıya çıkmadan önce hangi testleri şart
  koşarsın?

## Bölüm 17: Orkestrasyon Güdümlü SOA (Hafta 6)
- Bir kurum, her işi yeniden kullanılabilir küçük servislere bölüp merkezî bir akış motoruyla
  yönetmeye karar veriyor. Bu kararın beş yıl sonra nasıl bir bakım yüküne dönüşebileceğini
  anlat.
- "Her şeyi yeniden kullanılabilir yap" hedefi neden bağlaşımı artırabilir? Kendi kodundan bir
  örnekle göster.
- Bugün ayakta olan eski bir merkezî entegrasyon sistemine yeni bir özellik eklemen gerekiyor.
  Değişikliği nasıl sınırlarsın?

## Bölüm 18: Mikroservisler (Hafta 6, 11)
- Bir ekip, beş kişiyle on beş mikroservis yönetiyor ve her sürüm bir haftasını alıyor. Bu
  tablodan hangi sonuçları çıkarırsın?
- "Müşteri" kelimesi satış ekibinde ve muhasebe ekibinde farklı anlamlara geliyor. Bu farkı
  servis sınırlarına nasıl yansıtırsın?
- İki servis aynı veritabanı tablosunu paylaşmaya başladı. Bu durum mikroservisin hangi
  vaadini bozar, nasıl çözersin?
- Sipariş akışını merkezî bir yöneticiyle mi, olaylarla birbirini tetikleyen servislerle mi
  kurarsın? Hata yönetimi ve görünürlük açısından karşılaştır.
- Bir kullanıcı isteği yanıtlanmadan önce altı servise uğruyor. Gecikme (latency) sorununu
  nerede ararsın ve hangi çözümleri değerlendirirsin?

## Bölüm 19: Stil Seçimi (Hafta 5, 6)
- SokratAI tek kişilik bir proje ve tek bir dağıtım birimi olarak çalışıyor. Hangi değişiklik
  olsaydı dağıtık bir stile geçmeyi ciddi olarak düşünürdün?
- Bir girişim, ilk ürününü üç ayda çıkarmak istiyor ve ekibi dört kişi. Stil seçiminde hangi
  karakteristikleri ön plana koyarsın, neden?
- Verinin nerede durduğu ve kimin sahibi olduğu, stil seçimini nasıl daraltır? Bir örnekle
  açıkla.
- Seçtiğin stilin yanlış olduğunu bir yıl sonra fark ettin. Geri dönüşü kolaylaştırmak için en
  baştan hangi kararları alırdın?

## Bölüm 20: Mimari Desenler (Hafta 6, 9)
- SokratAI'da okuma istekleri yazma isteklerinden çok daha fazla. Okuma ve yazma modellerini
  ayırmak bu projede değer üretir mi, yoksa gereksiz karmaşıklık mı olur?
- Kayıt tutma, yetkilendirme ve izleme gibi teknik işleri iş kodundan ayırmak için hangi
  yolları kullanırsın? Hafta 9'daki port ve adapter fikriyle ilişkilendir.
- Tüm servislerin mesajlarını tek bir merkezî aracıdan geçirmek ile her alan için ayrı aracı
  kurmak arasında nasıl seçim yaparsın?
- Bir iş akışının adımlarını kimin yönettiği belli değilse, hata olduğunda ne olur? Akışın
  sahibini açık hâle getirmenin bir yolunu öner.

## Bölüm 21: Mimari Kararlar / ADR (Hafta 2, 10)
- SokratAI'da OpenRouter'ı sağlayıcı olarak seçme kararını bir ADR (Architecture Decision
  Record: mimari karar kaydı) olarak yeniden yaz. Hangi alternatifleri, hangi gerekçeyle
  elediğini mutlaka ekle.
- Bir karar yalnız bir sohbet kanalında konuşulmuş ve kayda geçmemiş. Altı ay sonra bu kararın
  neden alındığını soran yeni bir geliştiriciye ne olur? Bunu önleyen alışkanlığı tarif et.
- Kararı vermekten kaçınıp sorumluluğu belirsiz bırakan bir ADR taslağı nasıl görünür? Böyle
  bir taslağı nasıl düzeltirsin?
- Bir ADR kabul edildikten sonra koşullar değişti. Eski kaydı düzenler misin, yeni bir kayıt mı
  açarsın? Neden?
- Hangi kararlar ADR yazmayı hak etmez? Sınırı nerede çizersin?

## Bölüm 22: Risk Analizi (Hafta 5, 10)
- SokratAI için en büyük üç riski yaz. Her birini olasılık ve etki açısından puanla, en önce
  hangisiyle ilgileneceğini gerekçelendir.
- Ekipçe bir mimariyi risk açısından tararken herkes aynı riski farklı puanlıyor. Bu
  farklılık bir sorun mudur, yoksa değerli bir bilgi mi?
- Ekibin hiç kullanmadığı yeni bir veritabanını seçmek istiyorsun. Bu riski nasıl görünür
  kılar ve küçültürsün?
- Risk değerlendirmesini tek seferlik bir toplantı olarak mı, düzenli bir alışkanlık olarak
  mı yaparsın? Hangi olay yeni bir değerlendirmeyi tetiklemeli?

## Bölüm 23: Diyagramlama (Hafta 6)
- SokratAI için C4 modelinin bağlam (context) düzeyinde bir diyagram çiz. Kullanıcı,
  OpenRouter ve veritabanı nerede durur?
- Uzun süre emek verdiğin bir diyagramı, tasarım değiştiği halde silmek istemiyorsun. Bu
  isteksizliğin ekibe maliyeti nedir, nasıl kaçınırsın?
- Bir diyagramda okların ve çizgi türlerinin anlamı yazılmamış. Okuyucu hangi yanlış
  sonuçlara varabilir?
- Diyagramı bir yapay zekâ ajanına bağlam olarak vereceksen, insan için çizdiğin diyagramdan
  neyi farklı yaparsın?

## Bölüm 24: Ekipleri Etkili Kılmak (Hafta 12)
- Bir mimar ekibin her kararını kendisi vermek istiyor; bir başkası ise hiç karışmıyor. Her
  iki tutumun ekibe zararını somut bir örnekle anlat.
- Yeni kurulmuş, deneyimi az bir ekiple mi, uzun süredir birlikte çalışan bir ekiple mi daha
  yakından çalışırsın? Kararını hangi etkenlere göre verirsin?
- Bir ekipte toplantılar uzuyor, kararlar gecikiyor, kimin neden sorumlu olduğu belirsiz.
  Ekip büyüklüğü sorunu olabilir mi? Bunu nasıl anlarsın?
- Ajanlarla çalışan bir ekip için kod gözden geçirme öncesinde kullanılacak kısa bir kontrol
  listesi yaz.

## Bölüm 25: Müzakere ve Liderlik (Hafta 12)
- Bir paydaş, kesintisiz çalışma için çok yüksek bir hedef istiyor ama bütçe sınırlı. Ona
  gerçek ihtiyacını nasıl buldurursun?
- Ekipteki bir geliştirici önerdiğin tasarıma karşı çıkıyor. Tartışmayı uzatmak yerine
  görüşünü kanıtla göstermenin bir yolunu tarif et.
- Bir paydaş "bu iş acil" diyor. Bu cümlenin arkasındaki gerçek kısıtı ortaya çıkarmak için
  hangi soruları sorarsın?
- Takvimin toplantılarla doldu ve teknik işe vakit kalmıyor. Hangi toplantılara katılmayı
  bırakırsın, kararını nasıl açıklarsın?
- Geleceğe dair bir vizyon kurmak ile bugünün işini teslim etmek arasındaki dengeyi kendi
  projende nasıl kuruyorsun?

## Bölüm 26: Mimarinin Kesişimleri (Hafta 4, 6, 12)
- Diyagramda çizdiğin mimari ile koddaki gerçek yapı zamanla birbirinden uzaklaşıyor. Bu
  sapmayı (drift) erkenden yakalamak için ne kurarsın?
- SokratAI Dokploy üzerinde tek konteynerle çalışıyor. Altyapıdaki bu seçim mimari kararlarını
  nasıl sınırlıyor ya da kolaylaştırıyor?
- Ekipler katmana göre bölünmüş (ön yüz ekibi, arka uç ekibi, veritabanı ekibi) ama mimari iş
  alanlarına göre bölünmüş. Bu uyumsuzluk günlük işte nasıl bir sürtünme yaratır?
- İşin doğal yapısı ile sistemin yapısı birbirine benzemediğinde neler yaşanır? Kendi
  deneyiminden ya da SokratAI'dan bir örnek ver.

## Bölüm 27: Yasalar, Yeniden (Hafta 5, 10)
- Birden fazla servisin kullandığı bir doğrulama mantığını ortak kütüphane olarak mı, ayrı bir
  servis olarak mı paylaşırsın? Sürüm yönetimi, gecikme ve hata yayılımı açısından
  karşılaştır.
- Bir yıl önce verdiğin bir kararı bugün yeniden değerlendir. Hangi koşul değişti ve karar hâlâ
  geçerli mi?
- "Bu teknoloji her zaman daha iyidir" diyen birine, durumun koşullara bağlı olduğunu
  gösterecek bir karşı örnek ver.
- Bir kararı "yapalım ya da yapmayalım" diye değil, bir yelpazede bir nokta seçmek olarak ele
  aldığın bir örnek yaz. Hangi noktayı neden seçtin?
