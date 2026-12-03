---
hafta: 12
gun: 4
baslik: "Mimari kata günü"
---

## Ders

### Bugün ne öğreneceksin?
Bugün mimari düşünme kasını en hızlı büyüten egzersizi tanıyacaksın: **kata**. Eksik bilgiyle karar vermeyi, verdiğin kararı **savunmayı** ve bir mimariyi yapılandırılmış biçimde değerlendirmeyi öğreneceksin. Kod yazmayacaksın; bu bilinçli bir tercih.

### Temel kavramlar
- **Kata:** Dövüş sanatlarından gelen bir kelime: **tekrarlanan alıştırma**. Yazılımda, gerçek olmayan bir problem üzerinde gerçek karar pratiği yapmak demektir. Riski sıfır, öğrenme değeri yüksektir.
- **RFP (Request for Proposal: teklif talebi):** Hayali bir müşterinin "şöyle bir sistem istiyorum" metni. Kasten **eksiktir**; mimarın ilk işi kod tasarlamak değil, **eksik olanı sormaktır**.
- **Moderatör:** Müşteriyi canlandıran kişi. Sorulmayan hiçbir şeyi söylemez. Buradaki ders şudur: gerçek hayatta da kimse sana bilmediğin kısıtı kendiliğinden anlatmaz.
- **Trade-off (ödünleşim):** "En iyi mimari" yoktur; her seçim bir şeyi kazanıp başka bir şeyi kaybeder (Hafta 5'in dili). Kata'nın notu, seçtiğin mimariye değil, **ödünleşimi anlatabilmene** verilir.
- **Savunma:** Kata tek atışla bitmez; teslim, çapraz sorguyla biter ("neden mikroservis? tek servis olsa ne kaybederdin? bu karar geri alınabilir mi?"). Dünya standardı böyledir: O'Reilly katası çok turludur ve jüri geri bildirim verir; iSAQB CPSA-A sınavı yazılı vaka + **sözlü savunma** ister.
- **ATAM-lite:** Bir mimariyi değerlendirmenin kısa yolu: SEI'nin (Carnegie Mellon Yazılım Mühendisliği Enstitüsü) ATAM yönteminin (Architecture Tradeoff Analysis Method: mimari ödünleşim analizi) sadeleştirilmiş hâli. **Fayda ağacı** (utility tree): kalite hedeflerini önem ve zorluk sırasına dizmek. Sonra **senaryolar** ("yük 10 katına çıkarsa?"), **riskler** ve **hassas noktalar** (küçük bir değişikliğin çok şeyi bozduğu yerler).
- **C4:** Mimariyi dört yakınlaştırma (zoom) seviyesinde çizme yöntemi (Hafta 6). Kata çıktısını Context + Container seviyesinde çizmek yeterlidir.

### Somut örnek
RFP: *"Ülke genelinde 400 şubeli bir eczane zinciri için stok ve reçete sistemi istiyoruz."* Acemi refleksi hemen kutu çizmektir. Mimarın refleksi **sormaktır**: Şube internetsiz kalırsa satış durmalı mı, yoksa çevrimdışı devam edip sonra eşitlenmeli mi? Reçete verisi ne kadar süre saklanacak, kim erişecek? Aynı ilacın stoğu iki şubeden aynı anda düşerse hangisi kazanır?

Bu üçüncü soru bir tuzaktır ve **Hafta 11'e** bağlanır: çevrimdışı çalışma istiyorsan çok-liderli (multi-leader) replikasyona ve **yazma çakışması** çözümüne mecbur kalırsın; istemiyorsan tek liderle sadeleşirsin ama şube internetsizken satış yapamaz. İşte savunulacak ödünleşim budur ve cevabı teknik değil, bir **iş kararıdır**.

Yalnız çalışıyorsan **solo kata protokolü**: AI öğretmen önce Moderatör'ü (müşteri) oynar, sonra çapraz sorgucuyu. Beş adım: gereksinim sorgusu → taslak tasarım → AI'a savunma → ATAM-lite (fayda ağacı + riskler) → C4 çizimi. Ayrıntı "Mimari Değerlendirme ve Kata Pratiği" kaynağındadır.

### Sık yapılan hata
Üç tuzak: (1) **Soru sormadan çizmeye başlamak.** Kata'nın asıl sınavı sorulardır, çizim sonra gelir. (2) **Tek atışta bitirmek.** Kata seri hâlinde yapılır; ikinci turda aynı RFP'yi farklı bir kısıtla ("bütçe yarıya indi") çözmek en öğretici andır. (3) **Modaya uymak.** "Mikroservis + Kafka" demek kolaydır; ama 400 şubelik bir eczanenin operasyon ekibi yoksa bu mimari bir yüke dönüşür. Savunamadığın mimari, yanlış mimaridir.

### Görevlere geçmeden önce
Kata'ya girerken tek hedef koy: **kararını değil, kararının gerekçesini savunmak.** Bir junior'a en hızlı öğreteceğin şey doğru cevap değil, doğru soruların sırasıdır.

## Görevler
- [ ] Solo kata protokolüyle (kaynaktaki 5 adım) bugünkü RFP'yi uçtan uca çöz: gereksinim sorgusu → tasarım → AI'a savun → ATAM-lite (fayda ağacı + riskler)
- [ ] Ekiple 90 dk'lık ilk kata seansını planla ve yap
- [ ] Çıkan mimariyi C4 Context+Container ile çizdir (juniorlara)
