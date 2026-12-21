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
Üç tuzak: (1) **Soru sormadan çizmeye başlamak.** Kata'nın asıl sınavı sorulardır, çizim sonra gelir. (2) **Tek atışta bitirmek.** Kata seri hâlinde yapılır; ikinci turda aynı RFP'yi farklı bir kısıtla ("bütçe yarıya indi") çözmek en öğretici andır. (3) **Modaya uymak.** "Mikroservis + Kafka" demek kolaydır; ama 400 şubelik bir eczane zincirinin operasyon ekibi yoksa bu mimari bir yüke dönüşür. Savunamadığın mimari, yanlış mimaridir.

### Görevlere geçmeden önce
Kata'ya girerken tek hedef koy: **kararını değil, kararının gerekçesini savunmak.** Bir junior'a en hızlı öğreteceğin şey doğru cevap değil, doğru soruların sırasıdır.

Kata gününün akışını adım adım izle:

```sahne
baslik: Mimari kata günü: 90 dakikada soru sormaktan savunmaya
onek: kata
---
<svg viewBox="0 0 640 486" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Mimari kata günü yedi adımda: sıfır ile on dakika arasında RFP okunur ve moderatör sorulmayan kısıtı söylemez; on ile otuz dakika arasında gereksinim sorgusu ve kalite senaryoları yazılır; otuz ile altmış dakika arasında iki küçük grup ayrı taslak mimari çizer; altmış ile seksen dakika arasında sunum ve çapraz sorguyla gerekçe savunulur; seksen ile doksan dakika arasında ATAM-lite ile fayda ağacı, riskler ve hassas noktalar çıkarılır; ardından C4 Context ve Container çizimi yapılır; son olarak cevaplanamayan sorular risk kaydına girir ve aynı RFP farklı kısıtla ikinci turda yeniden çözülür" font-family="system-ui">
  <defs>
    <marker id="kata-ok" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#5D7789"/></marker>
  </defs>
  <text x="320" y="22" text-anchor="middle" font-size="12.5" font-weight="700" fill="#1C3247">Mimari kata günü: 90 dakikada soru sormaktan savunmaya</text>
  <text x="320" y="40" text-anchor="middle" font-size="8.8" fill="#5D7789">Hedef doğru cevap değil: doğru sorular, savunulabilir ödünleşim ve kayda geçen riskler.</text>
  <line x1="60" y1="54" x2="60" y2="448" stroke="#9DB4C6" stroke-width="1.4"/>

  <g id="kata-adim-1">
    <circle cx="60" cy="78" r="12" fill="#5D7789"/>
    <text x="60" y="82" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">1</text>
    <text x="60" y="100" text-anchor="middle" font-size="7.2" fill="#5D7789">0-10 dk</text>
    <line x1="73" y1="78" x2="96" y2="78" stroke="#9DB4C6" stroke-width="1.4"/>
    <rect x="100" y="56" width="520" height="54" rx="9" fill="#FFFFFF" stroke="#5D7789" stroke-width="1.5"/>
    <text x="116" y="75" font-size="9.3" font-weight="700" fill="#1C3247">RFP + moderatör: önce sor</text>
    <text x="114" y="91" font-size="8" fill="#1C3247">moderatör sorulmayan hiçbir kısıtı söylemez</text>
    <text x="114" y="104" font-size="8" fill="#5D7789">eksik olanı sormadan kutu çizmeye başlama</text>
  </g>

  <g id="kata-adim-2">
    <circle cx="60" cy="138" r="12" fill="#186399"/>
    <text x="60" y="142" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">2</text>
    <text x="60" y="160" text-anchor="middle" font-size="7.2" fill="#5D7789">10-30 dk</text>
    <line x1="73" y1="138" x2="96" y2="138" stroke="#9DB4C6" stroke-width="1.4"/>
    <rect x="100" y="116" width="520" height="54" rx="9" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
    <text x="116" y="135" font-size="9.3" font-weight="700" fill="#1C3247">Gereksinim sorgusu ve kalite senaryosu</text>
    <text x="114" y="151" font-size="8" fill="#1C3247">internetsiz satış sürecek mi, veri ne kadar saklanacak?</text>
    <text x="114" y="164" font-size="8" fill="#5D7789">senaryo: 2 saat internetsiz satış sürer, 5 dk'da eşitlenir</text>
  </g>

  <g id="kata-adim-3">
    <circle cx="60" cy="198" r="12" fill="#C77A17"/>
    <text x="60" y="202" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">3</text>
    <text x="60" y="220" text-anchor="middle" font-size="7.2" fill="#5D7789">30-60 dk</text>
    <line x1="73" y1="198" x2="96" y2="198" stroke="#9DB4C6" stroke-width="1.4"/>
    <rect x="100" y="176" width="520" height="54" rx="9" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.5"/>
    <text x="116" y="195" font-size="9.3" font-weight="700" fill="#1C3247">İki küçük grup ayrı taslak çizer</text>
    <text x="114" y="211" font-size="8" fill="#1C3247">farklı ödünleşimleri birbirinden bağımsız dene</text>
    <text x="114" y="224" font-size="8" fill="#5D7789">çevrimdışı önce, merkezî, tek lider gibi seçenekler</text>
  </g>

  <g id="kata-adim-4">
    <circle cx="60" cy="258" r="12" fill="#BE4433"/>
    <text x="60" y="262" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">4</text>
    <text x="60" y="280" text-anchor="middle" font-size="7.2" fill="#5D7789">60-80 dk</text>
    <line x1="73" y1="258" x2="96" y2="258" stroke="#9DB4C6" stroke-width="1.4"/>
    <rect x="100" y="236" width="520" height="54" rx="9" fill="#FBEDEA" stroke="#BE4433" stroke-width="1.5"/>
    <text x="116" y="255" font-size="9.3" font-weight="700" fill="#1C3247">Savunma ve çapraz sorgu</text>
    <text x="114" y="271" font-size="8" fill="#1C3247">her grup 10 dk sunar; sorular gerekçeyi yoklar</text>
    <text x="114" y="284" font-size="8" fill="#5D7789">"Tek lider olsa ne kaybederdin?" bir iş kararıdır</text>
  </g>

  <g id="kata-adim-5">
    <circle cx="60" cy="318" r="12" fill="#25804C"/>
    <text x="60" y="322" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">5</text>
    <text x="60" y="340" text-anchor="middle" font-size="7.2" fill="#5D7789">80-90 dk</text>
    <line x1="73" y1="318" x2="96" y2="318" stroke="#9DB4C6" stroke-width="1.4"/>
    <rect x="100" y="296" width="520" height="54" rx="9" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
    <text x="116" y="315" font-size="9.3" font-weight="700" fill="#1C3247">ATAM-lite: fayda ağacı ve riskler</text>
    <text x="114" y="331" font-size="8" fill="#1C3247">kalite hedeflerini önem ve zorluğa göre sırala</text>
    <text x="114" y="344" font-size="8" fill="#5D7789">kalite senaryosu, risk ve hassas noktaları yaz</text>
  </g>

  <g id="kata-adim-6">
    <circle cx="60" cy="378" r="12" fill="#186399"/>
    <text x="60" y="382" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">6</text>
    <text x="60" y="400" text-anchor="middle" font-size="7.2" fill="#5D7789">çizim</text>
    <line x1="73" y1="378" x2="96" y2="378" stroke="#9DB4C6" stroke-width="1.4"/>
    <rect x="100" y="356" width="520" height="54" rx="9" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
    <text x="116" y="375" font-size="9.3" font-weight="700" fill="#1C3247">C4 Context + Container çizimi</text>
    <text x="114" y="391" font-size="8" fill="#1C3247">her kutuda ad, tip ve sorumluluk; her okta protokol</text>
    <text x="114" y="404" font-size="8" fill="#5D7789">junior çizer, sen "bu ok koparsa ne olur?" diye sorarsın</text>
  </g>

  <g id="kata-adim-7">
    <circle cx="60" cy="438" r="12" fill="#4F46E5"/>
    <text x="60" y="442" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">7</text>
    <text x="60" y="460" text-anchor="middle" font-size="7.2" fill="#5D7789">tekrar</text>
    <line x1="73" y1="438" x2="96" y2="438" stroke="#9DB4C6" stroke-width="1.4"/>
    <rect x="100" y="416" width="520" height="54" rx="9" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.5"/>
    <text x="116" y="435" font-size="9.3" font-weight="700" fill="#1C3247">Kayıt ve ikinci tur</text>
    <text x="114" y="451" font-size="8" fill="#1C3247">cevaplanamayan sorular risk kaydına ya da ADR taslağına girer</text>
    <text x="114" y="464" font-size="8" fill="#5D7789">aynı RFP'yi farklı kısıtla (bütçe yarıya) yeniden çöz</text>
  </g>
</svg>
---
1. **RFP ve moderatör (0-10 dk):** Müşteriyi moderatör canlandırır; sorulmayan hiçbir kısıtı söylemez. Mimarın ilk işi kutu çizmek değil, eksik olanı sormaktır.
2. **Gereksinim sorgusu (10-30 dk):** Şube internetsizken satış sürecek mi, reçete verisi ne kadar saklanacak, aynı ilaç iki şubeden düşerse ne olur? Cevaplar kalite senaryolarına yazılır.
3. **İki grup taslak çizer (30-60 dk):** Küçük gruplar farklı ödünleşimleri bağımsız dener; amaç tek "doğru" mimari değil, seçenekler ve bedelleri görmektir.
4. **Savunma ve çapraz sorgu (60-80 dk):** Her grup 10 dakika sunar; sorular gerekçeyi yoklar: "Tek lider olsa ne kaybederdin? Bu karar geri alınabilir mi?" Savunulan şey doğru cevap değil, iş kararıdır.
5. **ATAM-lite (80-90 dk):** Fayda ağacında kalite hedefleri önem ve zorluğa göre dizilir; kalite senaryoları, riskler ve hassas noktalar yazılır.
6. **C4 Context + Container:** Her kutuda ad, tip ve sorumluluk; her okta protokol vardır. Junior çizer, sen "bu ok koparsa ne olur?" diye sorarsın.
7. **Kayıt ve ikinci tur:** Cevaplanamayan sorular risk kaydına ya da ADR taslağına girer; aynı RFP farklı bir kısıtla (örneğin bütçe yarıya) yeniden çözülür.
```

## Görevler
- [ ] Solo kata protokolüyle (kaynaktaki 5 adım) bugünkü RFP'yi uçtan uca çöz: gereksinim sorgusu → tasarım → AI'a savun → ATAM-lite (fayda ağacı + riskler)
  > Sorgu: şube internetsizken satış sürmeli mi? Reçete verisi kaç yıl saklanacak, kim erişecek?
  > Kalite senaryosu: şube 2 saat internetsiz kalırsa satış sürer, bağlantı gelince stok 5 dk içinde eşitlenir
  > Tasarım: şubede yerel kayıt, merkezde PostgreSQL; çevrimdışı satışlar sonra eşitlenir, eksi stok uyarı üretir
  > Savunma: "Tek lider olsa ne kaybederdin?" İnternetsiz şubede satışı; bu bir iş kararı
  > ATAM-lite: fayda ağacında kullanılabilirlik ve tutarlılık başta; risk: eşitleme çakışması
- [ ] Ekiple 90 dk'lık ilk kata seansını planla ve yap
  > 0-10 dk: RFP okunur, moderatör rolü bir kıdemliye verilir (sorulmayanı söylemez)
  > 10-30 dk: gereksinim sorgusu, kalite senaryoları tahtaya yazılır
  > 30-60 dk: iki küçük grup ayrı ayrı taslak mimari çizer
  > 60-80 dk: her grup 10 dk sunar ve çapraz sorguya cevap verir
  > 80-90 dk: ATAM-lite özeti; cevaplanamayan sorular risk kaydı olarak ADR taslağına girer
- [ ] Çıkan mimariyi C4 Context+Container ile çizdir (juniorlara)
  > Context: Eczane Stok ve Reçete Sistemi; kullanıcılar eczacı ve merkez ofis; dış sistem: e-reçete sistemi
  > Container: şube uygulaması (yerel kayıtlı), merkez API (Spring Boot), merkez PostgreSQL, eşitleme servisi
  > Her kutuda ad, tip ve sorumluluk; oklarda protokol (HTTPS, toplu eşitleme)
  > Juniora görev: çizimi o yapar, ben "bu ok koparsa ne olur?" diye sorarım
