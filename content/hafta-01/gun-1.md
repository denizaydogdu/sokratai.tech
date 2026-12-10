---
hafta: 1
gun: 1
baslik: "İnsan yönlendirir, ajan uygular (Humans steer, agents execute) ilkesi"
---

## Ders

### Bugün ne öğreneceksin?
Bugün tek bir şeyi kavrayacaksın: yazılım mühendisinin işi "kod yazmak"tan "ajanın (senin yerine kod yazıp çalıştıran AI programının) güvenilir çalışacağı ortamı kurmak"a kayıyor. Bu ortamın adı **harness**. Bunu bilmezsen ajanla çalışırken vaktinin çoğu onun çıktısını düzeltmekle geçer. Bilirsen hataları otomatik kontroller yakalar, ajan da onları kendisi düzeltir; sen yalnız karar verirsin. Sloganı ezberle: *"Humans steer. Agents execute."* (İnsanlar yönlendirir, ajanlar uygular.)

### Temel kavramlar
- **Ajan (agent):** senin adına adım adım iş yapan, kendi kararıyla dosya okuyup yazan, komut çalıştıran yazılım. Sohbet botundan farkı: cevap vermekle kalmaz, **uygular**. Örneğin ona "giriş sayfasındaki hatayı düzelt" dersin; ilgili dosyaları kendisi bulur, kodu değiştirir, testleri çalıştırır ve sonucu sana bildirir.
- **Harness (koşum takımı):** ajanın etrafına kurduğun ortam: kurallar, örnekler ve otomatik kontroller. Kelime, atı arabaya bağlayan dizgin ve kayış takımından gelir. Benzetme tam yerinde: **arabayı sen itmezsin, gücü zaten olan atı yönlendirirsin.**
- **Spec (spesifikasyon):** yapılacak işin ve "bitti" sayılma koşulunun yazılı hâli. Örnek: "Kayıt formuna e-posta doğrulaması ekle. Geçersiz adreste alanın altında uyarı çıksın. Mevcut bütün testler geçmeye devam etsin." Son cümle, işin ne zaman bitmiş sayılacağını söyler.
- **Guide (yol gösterici):** iş BAŞLAMADAN önce ajana "ne yapacağını ve neyin doğru sayıldığını" söyleyen metin. Örnek: `AGENTS.md` (deponun kök klasöründe duran ve ajanın her işe başlamadan önce okuduğu kural dosyası), spec, kod şablonu.
- **Sensor (sensör):** iş BİTTİKTEN sonra sonucu ölçen ve hatayı ajana **anlatan** otomatik kontrol. Örnek: test, derleyici, CI (her değişiklikte testleri otomatik çalıştıran sistem; continuous integration).

### Somut örnek
Guide ile sensor'ün birlikte nasıl çalıştığını, şu an kullandığın uygulamanın kendi deposunda görebilirsin. Depo herkese açık: [github.com/denizaydogdu/sokratai.tech](https://github.com/denizaydogdu/sokratai.tech). Aşağıda adı geçen dosyaları orada açıp okuyabilirsin; derslerde "bu depo" ya da "bu proje" dendiğinde kastedilen bu depodur.
- **Guide:** Bu projede kod katmanlara ayrılır: veri tipleri, yapılandırma, veritabanı erişimi (repo), iş mantığı (service), AI çağrısı ve web. Her katman yalnız izin verilen katmanları kullanabilir; örneğin web katmanı veritabanına doğrudan gidemez, iş mantığı katmanından geçmek zorundadır. Depo kökündeki `AGENTS.md` bu kuralı şöyle yazar: *"katman yönü: types → config → repo → ai → service → web"* ve *"Claude çağrısı yalnız ai/ paketinden"*. Ajan kod yazmadan **önce** bu dosyayı okur.
- **Sensor:** `src/test/java/tr/velzon/aiogretmen/MimariTestleri.java` (ArchUnit: Java'da mimari kuralları test olarak yazmaya yarayan kütüphane) aynı kuralı **otomatik** olarak denetler. Ajan web katmanından doğrudan repo katmanına erişirse `./mvnw verify` (projeyi derleyip bütün testleri çalıştıran komut) başarısız olur (kırmızı yanar) ve hatanın ne olduğunu testin adı söyler: `katman_kurali`.
- **Döngü:** ajan kodu yazar → test başarısız olur → ajan hata mesajını okur → hatayı kendisi düzeltir → test geçer. Sen katman kuralını elle kontrol etmezsin; kuralı test korur.

Bu döngünün büyük ölçekte uygulanmış hâli OpenAI'ın deneyidir: üç mühendis boş bir depodan başlayıp beş ayda yaklaşık 1 milyon satırlık gerçek bir ürünü **elle tek satır kod yazmadan** çıkardı. Asıl önemli olan bu sayı değil, insanların hangi işlere geçtiği: önceliklendirme, spec yazma, doğrulama ve harness'ı iyileştirme. Kod incelemesini bile büyük ölçüde ajanlar birbirine yaptı. Yazı buna esprili bir ad veriyor: **"Ralph Wiggum döngüsü"** (adını Simpsonlar dizisinin saf ama yılmayan karakterinden alır). İnceleme ve düzeltme, inceleyen bütün ajanlar tatmin olana kadar sabırla tekrarlanır. İnsan bu döngüye yalnız karar vermek gerektiğinde girer.

### Sık yapılan hata
Ajan yanlış yaptığında refleks olarak **"bir daha dene", "prompt'u güzelleştir"** demek. Bu, aynı ortamda aynı hatayı yeniden üretir. Doğru soru şudur: *"Ortamda hangi yetenek eksikti? Bu eksiği ajan için hem **okunur** (bir yerde yazılı) hem **zorlanabilir** (otomatik kontrol edilen) bir hâle nasıl getiririm?"* Yani hataları tek tek düzeltmezsin; ajanın o hatayı bir daha yapamayacağı ortamı kurarsın. OpenAI deneyinde de başta ilerleme yavaştı. Sebep ajanın yetersizliği değil, ortamın henüz kurulmamış olmasıydı.

### Görevlere geçmeden önce
Aşağıdaki görevler bu kavramı kendi işine uyarlaman için: önce kaynağı okuyacaksın, sonra yeni rolünü kendi cümlelerinle yazacaksın (kavramı gerçekten anlayıp anlamadığın ancak orada belli olur), en sonda hâlâ elle yaptığın işleri listeleyeceksin. O liste, programın geri kalanında kuracağın harness'ın ilk malzemesi olacak.

## Görevler
- [ ] OpenAI Harness Engineering yazısını oku (belgedeki metin sende var)
- [ ] Kendi cümlelerinle 5 maddede 'benim yeni rolüm ne?' yaz
  > 1. Kodu ben yazmıyorum; ajanın güvenilir çalışacağı ortamı (harness) kuruyorum.
  > 2. İşi yazılı tarif ederim: ne yapılacak ve ne zaman "bitti" sayılacak.
  > 3. Ajan yanlış yapınca "bir daha dene" demem; ortamda hangi kuralın ya da kontrolün eksik olduğunu sorarım.
  > 4. Tekrar eden hatayı otomatik kontrole (test, CI) çeviririm; ajan hatayı oradan okuyup kendisi düzeltir.
  > 5. Önceliği ve son kararı ben veririm; doğrulamayı otomatik kontroller yapar.
- [ ] Kendi (ya da bildiğin bir ekibin) iş akışında insanların hâlâ elle yaptığı 3 işi listele
  > Her PR'da controller'ın veritabanına doğrudan gidip gitmediğini gözle kontrol ediyoruz.
  > Ödeme sağlayıcısının yeni hata kodlarını, sağlayıcının belgesine bakıp elle eşliyoruz.
  > Stok kontrolünü denemek için test verisini her seferinde elle hazırlıyoruz.
