---
hafta: 7
gun: 3
baslik: "Prompt engineering'in mühendislik hali"
---

## Ders

### Bugün ne öğreneceksin?
"Prompt yazmak" kulağa yazarlık gibi gelir; bugün onu **mühendisliğe** çeviriyoruz. Günün sonunda bir prompt'un hangi parçalardan oluştuğunu, sıcaklık ve bağlam penceresi ayarlarının ne yaptığını bileceksin ve bir prompt'u dosyaya alıp sürümlenir hâle getirmiş olacaksın.

### Temel kavramlar
- **Sistem promptu:** Modele "kim olduğunu ve hangi kurallara uyacağını" söyleyen, kullanıcının görmediği sabit talimat. Rolü, dili, yasakları burada tanımlarsın.
- **Kullanıcı promptu:** O anki soru ya da görev. Değişken olan parça budur.
- **Few-shot (birkaç örnekle yönlendirme):** Prompt'un içine 2-3 tane *girdi → istenen çıktı* örneği koymak. Model, tarif ettiğin kuralı izlemekten çok örneği taklit etmekte iyidir; biçim sorunlarının çoğu örnekle çözülür.
- **Bağlam penceresi (context window):** Modelin tek seferde okuyabildiği toplam token sınırı. Sistem promptu, örnekler, sohbet geçmişi ve eklenen belgelerin hepsi aynı pencereyi paylaşır. Pencereyi aşan istek ya hata verir ya da uygulama göndermeden önce metni kırpar; kırpılan kısmı model hiç görmemiş gibi davranır.
- **Sıcaklık (temperature):** Modelin tahmin ederken ne kadar risk alacağını ayarlayan sayı. Düşük değer (0'a yakın) en olası kelimeyi seçtirir: tekrarlanabilir, tutarlı, sıkıcı. Yüksek değer çeşitlilik getirir: yaratıcı, ama savrulma riski yüksek. Veri çıkarma ve sınıflandırmada düşük, fikir üretmede yüksek tutulur.
- **Modelin hafızası yoktur.** Model her çağrıda her şeyi sıfırdan okur. "Hatırlıyor" gibi görünmesi, geçmiş konuşmanın her seferinde yeniden gönderilmesindendir. Bu da aynı token'lar için her seferinde yeniden ödeme yapman demektir.

Sıcaklığın etkisini kendin dene. Model sonraki token için her adaya bir ham puan (logit) verir. Bu puanlar sıcaklığa bölünür ve olasılığa çevrilir (bu çevirinin adı softmax). Aşağıdaki puanlar örnektir, gerçek bir modelden alınmadı.

```sicaklik
baslik: Sıcaklık oyun alanı: sonraki token nasıl seçilir?
istem: Toplantıdan önce hızlıca bir
---
kahve: 3.2
çay: 2.6
su: 1.5
simit: 1.0
mola: 0.4
şarkı: -0.8
roman: -1.6
```

İyi bir prompt genelde şu sırayla kurulur: **rol → görev → kısıtlar → biçim → örnekler → asıl girdi.** Uzun belgeleri en sona ya da en başa koy; ortaya gömülen talimatların gözden kaçma ihtimali daha yüksektir. Kural sayısı arttıkça netlik düşer: on emir yerine üç net emir daha iyi çalışır.

Asıl mühendislik kısmı şu: prompt **koddur.** Dosyada durur, sürüm kontrolüne girer, incelenir (review) ve değiştiğinde aynı örneklerle yeniden sınanır. "Şurayı biraz düzelttim" diyerek canlıdaki prompt'a dokunmak, teste sokulmadan üretime kod atmakla aynı şeydir.

### Somut örnek
Bu projede tek bir prompt bile Java kodunun içinde yazılı değil; hepsi `prompts/` dizininde ayrı dosyalar hâlinde duruyor: `sistem-kimlik.st` ortak kimliği, `sokratik-sohbet.st` öğretme üslubunu, `quiz-uret.st` soru üretimini, `degerlendirme.st` puanlamayı taşır (son ikisi yalnız yerel modda çalışır; sitede kapalıdır ama dosyaları depoda okuyabilirsin). Dosyaların içinde `{hafta_icerik}`, `{kaynaklar}`, `{hafiza}` gibi yer tutucular var; çalışma anında bunların yerine gerçek metin konur. Böylece prompt bir metin dosyası olarak incelenebilir, git geçmişinde değişimi görülebilir ve düzeltme yapmak için uygulamayı yeniden derlemek gerekmez.

### Sık yapılan hata
- **Prompt'u koda gömmek.** Sürümlenemez, incelenemez, karşılaştırılamaz hâle gelir.
- **"Daha uzun yazarsam daha iyi anlar" sanmak.** Uzun prompt hem pahalıdır hem dikkati dağıtır; ayrıca bağlam penceresini doldurup asıl belgeyi dışarı iter.
- **Sıcaklığı hiç düşünmemek.** Fatura verisi çıkaran bir işi varsayılan ayarla çalıştırıp "bazen farklı sonuç veriyor" diye şaşırmak.
- **Örnek yerine sıfat kullanmak.** "Profesyonel bir üslupla yaz" belirsizdir; iki örnek çıktı göstermek belirsizliği bitirir.
- **İki değişikliği aynı anda yapmak.** Prompt'u ve modeli birlikte değiştirirsen, iyileşmenin hangisinden geldiğini asla bilemezsin.

### Görevlere geçmeden önce
Görevde bir prompt'u dosyaya taşırken şunları da ekle: dosyanın başına **bir satır amaç yorumu**, sonuna **beklenen çıktı biçimi** ve yanına 3-5 örnekten oluşan küçük bir sınama listesi. Prompt'u her değiştirdiğinde bu listeyi yeniden çalıştır. Hafta 8'de bu listeye "altın küme" diyeceğiz.

## Görevler
- [ ] Prompt bölümünü oku
- [ ] Ekipte tekrar kullanılan 1 prompt'u versiyonlanır dosya hâline getir (repoya)
  > Dosya: prompts/iade-siniflandir.st (repoda, değişiklikler PR ile incelenir)
  > İlk satır amaç yorumu: müşterinin iade mesajını 5 kategoriden birine ayırır.
  > Gövde sırası: rol → görev → kısıt (yalnız listedeki kategoriler) → biçim → 2 örnek → {mesaj} yer tutucusu
  > Sonda beklenen biçim: tek satır JSON, kategori ve tek cümlelik gerekçe alanları.
  > Yanında 5 örnek mesaj ve beklenen kategorileri; prompt her değiştiğinde bu liste yeniden koşulur.
