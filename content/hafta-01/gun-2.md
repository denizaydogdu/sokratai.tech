---
hafta: 1
gun: 2
baslik: "Yol Göstericiler ve Sensörler (Guides/Sensors) çerçevesi"
---

## Ders

### Bugün ne öğreneceksin?
Dün "harness" diye bir şey olduğunu öğrendin. Bugün onu **ikiye** böleceksin: ajanı işten önce yönlendiren parçalar (guide) ve işten sonra ölçen parçalar (sensor). Bu ayrımı yapabilirsen, "ajan yine yanlış yaptı" cümlesini "hangi taraf eksikti?" sorusuna çevirebilirsin. Bu sorunun cevabı seni doğrudan düzeltmeye götürür.

### Temel kavramlar
- **Guide (yol gösterici) / ileri besleme:** ajanın işe başlamadan ÖNCE okuduğu metin. AGENTS.md, spec, kod şablonu, mimari belgesi. Belirleyici özelliği **metin** olmasıdır: ajan okur, uyabilir de **atlayabilir** de.
- **Sensor (sensör) / geri besleme:** iş BİTTİKTEN sonra çalışan, modelden (ajanın arkasında metin üreten yapay zekâ modelinden) bağımsız otomatik kontrol. Test, derleyici, tip denetimi (type check), mimari test, CI. Belirleyici özelliği **kod** olmasıdır: ajan onu atlayamaz.
- **CI (sürekli entegrasyon / continuous integration):** her değişiklikte testleri otomatik koşturan süreç. "Kapı" (gate): kontrolden geçemeyen değişiklik ana koda birleştirilemez.
- **Tip denetimi (type check):** kodun veri tiplerinin tutarlı olup olmadığını, kodu çalıştırmadan kontrol eden adım.

İnce bir nokta: **linter (kod biçimi ve yaygın hataları denetleyen araç) iki tarafa da düşebilir.** Kural dosyası (ör. checkstyle yapılandırması) bir guide'dır: ajana "böyle yaz" der. Aynı linter'ı CI'da bloklayıcı olarak koşturduğun anda sensor olur. Ayrımı belirleyen aracın adı değil, aracın **ne zaman çalıştığı ve zorlayıcı olup olmadığıdır.**

### Somut örnek
Bu deponun kendi harness'ını iki sütuna ayıralım:
- **Guide tarafı:** `AGENTS.md` (komutlar, sınırlar, "nerede ne var"), `ARCHITECTURE.md` (katman tablosu), `prompts/` altındaki şablonlar, `docs/adr/` altındaki karar kayıtları.
- **Sensor tarafı:** `./mvnw verify` ile koşan birim testleri, ArchUnit `MimariTestleri` (katman yönü ve "Claude çağrısı yalnız ai/ paketinden" kuralı), derleyicinin kendisi.

Dikkat et, katman kuralı **iki kez** yazılmış: hem AGENTS.md'de bir cümle olarak (guide) hem de `katman_kurali` adlı bir testte (sensor). Bu tekrar israf değil, tasarımdır:
- Yalnız **guide** kurarsan, ajan uzun bir çalışmanın ortasında o cümleyi unutur ya da atlar; kimse fark etmez.
- Yalnız **sensor** kurarsan, ajan kuralın *sebebini* bilmediği için testi geçecek en ucuz numarayı arar; kuralın amacına değil, yalnızca yazılı hâline uyar.
- İkisi birlikte: guide niyeti anlatır ("neden böyle"), sensor kritik olanı garanti eder ("atlayamazsın").

### Sık yapılan hata
Yeni başlayan, ajan hata yapınca refleks olarak **guide tarafına bir cümle daha ekler**. Bir hafta sonra AGENTS.md üç yüz satırdır ve ajan hâlâ aynı hatayı yapmaktadır, çünkü sorun bilgi eksikliği değil, **zorlama** eksikliğiydi. Kural şu: bir hata TEKRAR ediyorsa çözüm yeni bir guide cümlesi değil, yeni bir sensor'dur.

İkinci hata, guide'a ajanın zaten bildiği genel iyi pratikleri yazmak ("okunaklı kod yaz", "hata yönetimi ekle"). Guide'a yalnız ajanın kendi başına **tahmin edemeyeceği** şeyi yaz: bu projeye özgü kararlar, sınırlar, komutlar.

### Görevlere geçmeden önce
Aşağıdaki üç görevde bu çerçeveyle kendi projenin envanterini çıkaracaksın: önce guide'ları, sonra sensor'ları listeleyeceksin, en sonda her listedeki **en büyük boşluğu** işaretleyeceksin. Bu iki boşluk, programda kuracağın ilk iki harness parçasının ne olacağını gösterir.

## Görevler
- [ ] Kendi projende (ya da bildiğin bir projede) mevcut guide'ları listele (varsa)
  > README.md: yerelde çalıştırma ve test komutları
  > Şirket wiki'sinde eski bir mimari sayfası (repoda değil, ajan göremez)
  > Yok: AGENTS.md, karar kaydı, kod şablonu ya da örnek spec; ajan her seferinde sıfırdan başlıyor
- [ ] Mevcut sensor'ları listele: test, lint, CI kapıları
  > Birim testleri: sipariş tutarı hesabı ve stok düşme (./mvnw verify)
  > Checkstyle: CI'da çalışıyor ama yalnız uyarı veriyor, birleştirmeyi durdurmuyor; bu hâliyle tam bir sensor değil
  > CI kapısı: testler kırmızıysa PR birleştirilemiyor
  > Yok: katman kuralını ya da ödeme çağrısının zaman aşımını denetleyen test
- [ ] Her listede en büyük 1 boşluğu işaretle
  > Guide boşluğu: ödeme çağrısıyla ilgili kararlar (zaman aşımında ne olacağı) hiçbir yerde yazılı değil.
  > Sensor boşluğu: katman kuralı yalnız kod incelemesinde göze takılırsa yakalanıyor; bunu denetleyen bir test yok.
