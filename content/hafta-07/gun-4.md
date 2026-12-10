---
hafta: 7
gun: 4
baslik: "Halüsinasyon ve savunma hatları"
---

## Ders

### Bugün ne öğreneceksin?
Bugün haftanın en tehlikeli konusundayız: model **emin bir üslupla yanlış** söylediğinde ne olur? Günün sonunda halüsinasyonun neden bir "arıza" değil, modelin çalışma biçiminin doğal sonucu olduğunu anlayacak ve riske göre kaç savunma katmanı koyacağına karar verebileceksin.

### Temel kavramlar
- **Halüsinasyon (uydurma):** Modelin, gerçekte var olmayan bir bilgiyi akıcı ve kendinden emin biçimde üretmesi. Olmayan bir kanun maddesi, var olmayan bir kütüphane fonksiyonu, uydurulmuş bir kaynak.
- **Neden olur:** Bu haftanın ilk günü öğrendiğin cümleyi hatırla: model "doğruyu bulmaya" değil, **"en olası devamı üretmeye"** ayarlıdır. "Bilmiyorum" da olası bir devamdır ama eğitildiği metinlerde akıcı cevaplar daha sık geçtiği için model boşluğu doldurmayı tercih eder. Yani uydurma bir hata değil, **tasarımın yan ürünüdür**. Bu yüzden hiçbir ayar onu sıfırlamaz.
- **Kaynağa dayandırma (grounding):** Cevabı modelin hafızasına değil, prompt'a eklediğin gerçek belgelere dayandırmak. Bu RAG'ın (Hafta 8) temel işlevidir.
- **Çıktı doğrulama:** Modelin verdiği cevabı, bir insan görmeden önce **makineyle** kontrol etmek: JSON şemaya uyuyor mu, verdiği ürün kodu veritabanında var mı, sayılar toplamı tutuyor mu.
- **İnsan onay noktası (human in the loop):** Sonucu geri alınamaz bir eylemden önce insanın onaylaması. Para transferi, e-posta gönderimi, veri silme.

Savunmayı tek bir duvar gibi değil, **katmanlar** hâlinde düşün. Sıra şudur: (1) prompt'ta net kural: "yalnız sana verilen belgelere dayan, belgede yoksa 'bilgi yok' de"; (2) kaynağa dayandırma ve kaynak gösterme; (3) makineyle doğrulama; (4) insan onayı. Her katman bir öncekinin kaçırdığını yakalamak içindir.

Kaç katman koyacağını **yanlış cevabın maliyeti** belirler. Üç kutuya ayır:
- **Düşük:** kullanıcı hatayı hemen görür ve bedeli yok (fikir listesi, taslak metin) → prompt kuralı yeter.
- **Orta:** hata iş yükü ya da itibar kaybı yaratır (müşteriye giden özet) → dayandırma + doğrulama.
- **Felaket:** geri alınamaz (para, hukuk, sağlık, veri silme) → hepsi + zorunlu insan onayı.

Tek bir cevabın bu katmanlardan nasıl geçtiğini adım adım izle: model emin bir üslupla yanlış bir iade tutarı yazıyor.

```sahne
baslik: Emin ama yanlış bir cevap savunma katmanlarından nasıl geçer?
onek: savunma
---
<svg viewBox="0 0 640 310" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Savunma katmanları: model emin bir üslupla yanlış iade tutarı yazar, cevap prompt kuralından ve kaynağa dayandırmadan geçer, makine doğrulaması tutarı veritabanıyla karşılaştırıp yanlışı yakalar ve cevabı reddeder, geri alınamaz eylemden önce insan onayı gelir, katman sayısını yanlış cevabın maliyeti belirler">
  <defs>
    <marker id="savunma-ok" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#5D7789"/></marker>
    <marker id="savunma-ok-k" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#BE4433"/></marker>
    <marker id="savunma-ok-y" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#25804C"/></marker>
  </defs>
  <text x="320" y="24" text-anchor="middle" font-size="13" font-weight="700" fill="#1C3247" font-family="system-ui">Savunma katmanları: cevap tek tek denetlenir</text>

  <rect x="16" y="92" width="76" height="56" rx="8" fill="#1C3247"/>
  <text x="54" y="114" text-anchor="middle" font-size="11" font-weight="700" fill="#FFFFFF" font-family="system-ui">Model</text>
  <text x="54" y="129" text-anchor="middle" font-size="8.5" fill="#EAF1F7" font-family="system-ui">en olası</text>
  <text x="54" y="141" text-anchor="middle" font-size="8.5" fill="#EAF1F7" font-family="system-ui">devam</text>
  <rect x="532" y="92" width="96" height="56" rx="8" fill="#FFFFFF" stroke="#1C3247" stroke-width="1.5"/>
  <text x="580" y="114" text-anchor="middle" font-size="10.5" font-weight="700" fill="#1C3247" font-family="system-ui">Kullanıcı</text>
  <text x="580" y="132" text-anchor="middle" font-size="9" fill="#5D7789" font-family="system-ui">ya da eylem</text>

  <g id="savunma-adim-1">
    <line x1="54" y1="150" x2="54" y2="202" stroke="#5D7789" stroke-width="1.2" stroke-dasharray="3 3"/>
    <rect x="16" y="206" width="190" height="44" rx="8" fill="#FFFFFF" stroke="#1C3247" stroke-width="1.5"/>
    <text x="111" y="225" text-anchor="middle" font-size="10" font-weight="700" fill="#1C3247" font-family="system-ui">Cevap: iade tutarı 450 TL</text>
    <text x="111" y="240" text-anchor="middle" font-size="8.5" fill="#5D7789" font-family="system-ui">emin üslup, doğru mu bilinmez</text>
    <line x1="94" y1="120" x2="120" y2="120" stroke="#5D7789" stroke-width="1.6" marker-end="url(#savunma-ok)"/>
  </g>

  <g id="savunma-adim-2">
    <rect x="124" y="60" width="84" height="130" rx="8" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.5"/>
    <text x="166" y="80" text-anchor="middle" font-size="10" font-weight="700" fill="#4F46E5" font-family="system-ui">1. Prompt</text>
    <text x="166" y="93" text-anchor="middle" font-size="10" font-weight="700" fill="#4F46E5" font-family="system-ui">kuralı</text>
    <text x="166" y="146" text-anchor="middle" font-size="8.5" fill="#1C3247" font-family="system-ui">belgede yoksa</text>
    <text x="166" y="158" text-anchor="middle" font-size="8.5" fill="#1C3247" font-family="system-ui">'bilgi yok' de</text>
    <line x1="209" y1="120" x2="220" y2="120" stroke="#5D7789" stroke-width="1.6" marker-end="url(#savunma-ok)"/>
  </g>

  <g id="savunma-adim-3">
    <rect x="224" y="60" width="84" height="130" rx="8" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
    <text x="266" y="80" text-anchor="middle" font-size="10" font-weight="700" fill="#186399" font-family="system-ui">2. Kaynağa</text>
    <text x="266" y="93" text-anchor="middle" font-size="10" font-weight="700" fill="#186399" font-family="system-ui">dayandırma</text>
    <text x="266" y="146" text-anchor="middle" font-size="8.5" fill="#1C3247" font-family="system-ui">kaynağı</text>
    <text x="266" y="158" text-anchor="middle" font-size="8.5" fill="#1C3247" font-family="system-ui">gösterilir</text>
    <text x="266" y="178" text-anchor="middle" font-size="8.5" font-weight="700" fill="#25804C" font-family="system-ui">kaynak: politika</text>
    <line x1="309" y1="120" x2="320" y2="120" stroke="#5D7789" stroke-width="1.6" marker-end="url(#savunma-ok)"/>
  </g>

  <g id="savunma-adim-4">
    <rect x="324" y="60" width="84" height="130" rx="8" fill="#FBF0DE" stroke="#BE4433" stroke-width="2.5"/>
    <text x="366" y="80" text-anchor="middle" font-size="10" font-weight="700" fill="#A86300" font-family="system-ui">3. Makine</text>
    <text x="366" y="93" text-anchor="middle" font-size="10" font-weight="700" fill="#A86300" font-family="system-ui">doğrulaması</text>
    <text x="366" y="146" text-anchor="middle" font-size="8.5" fill="#1C3247" font-family="system-ui">şemaya uyar mı?</text>
    <text x="366" y="158" text-anchor="middle" font-size="8.5" fill="#1C3247" font-family="system-ui">değer doğru mu?</text>
    <text x="366" y="178" text-anchor="middle" font-size="9.5" font-weight="700" fill="#BE4433" font-family="system-ui">450 ≠ 250</text>
    <rect x="324" y="206" width="84" height="44" rx="8" fill="#FFFFFF" stroke="#C77A17" stroke-width="1.5"/>
    <text x="366" y="224" text-anchor="middle" font-size="9.5" font-weight="700" fill="#1C3247" font-family="system-ui">Veritabanı</text>
    <text x="366" y="239" text-anchor="middle" font-size="8.5" fill="#1C3247" font-family="system-ui">tutar: 250 TL</text>
    <line x1="366" y1="204" x2="366" y2="194" stroke="#C77A17" stroke-width="1.4" marker-end="url(#savunma-ok)"/>
  </g>

  <g id="savunma-adim-5">
    <line x1="410" y1="114" x2="422" y2="126" stroke="#BE4433" stroke-width="2.2"/>
    <line x1="422" y1="114" x2="410" y2="126" stroke="#BE4433" stroke-width="2.2"/>
    <line x1="410" y1="186" x2="428" y2="204" stroke="#BE4433" stroke-width="1.6" marker-end="url(#savunma-ok-k)"/>
    <rect x="432" y="206" width="196" height="44" rx="8" fill="#FBE9E6" stroke="#BE4433" stroke-width="1.5"/>
    <text x="530" y="225" text-anchor="middle" font-size="10" font-weight="700" fill="#BE4433" font-family="system-ui">Reddedildi</text>
    <text x="530" y="240" text-anchor="middle" font-size="8.5" fill="#1C3247" font-family="system-ui">kullanıcıya bozuk cevap gitmez</text>
  </g>

  <g id="savunma-adim-6">
    <rect x="424" y="60" width="84" height="130" rx="8" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
    <text x="466" y="80" text-anchor="middle" font-size="10" font-weight="700" fill="#25804C" font-family="system-ui">4. İnsan</text>
    <text x="466" y="93" text-anchor="middle" font-size="10" font-weight="700" fill="#25804C" font-family="system-ui">onayı</text>
    <text x="466" y="146" text-anchor="middle" font-size="8.5" fill="#1C3247" font-family="system-ui">geri alınamaz</text>
    <text x="466" y="158" text-anchor="middle" font-size="8.5" fill="#1C3247" font-family="system-ui">eylemden önce</text>
    <line x1="509" y1="120" x2="528" y2="120" stroke="#25804C" stroke-width="1.6" marker-end="url(#savunma-ok-y)"/>
    <text x="580" y="84" text-anchor="middle" font-size="8.5" font-weight="700" fill="#25804C" font-family="system-ui">onaydan sonra</text>
  </g>

  <g id="savunma-adim-7">
    <line x1="124" y1="266" x2="208" y2="266" stroke="#25804C" stroke-width="3" stroke-linecap="round"/>
    <line x1="124" y1="280" x2="408" y2="280" stroke="#C77A17" stroke-width="3" stroke-linecap="round"/>
    <line x1="124" y1="294" x2="508" y2="294" stroke="#BE4433" stroke-width="3" stroke-linecap="round"/>
    <text x="114" y="269" text-anchor="end" font-size="9" font-weight="700" fill="#25804C" font-family="system-ui">düşük</text>
    <text x="114" y="283" text-anchor="end" font-size="9" font-weight="700" fill="#A86300" font-family="system-ui">orta</text>
    <text x="114" y="297" text-anchor="end" font-size="9" font-weight="700" fill="#BE4433" font-family="system-ui">felaket</text>
    <text x="216" y="269" text-anchor="start" font-size="8.5" fill="#5D7789" font-family="system-ui">prompt kuralı yeter</text>
    <text x="416" y="283" text-anchor="start" font-size="8.5" fill="#5D7789" font-family="system-ui">+ dayandırma + doğrulama</text>
    <text x="516" y="297" text-anchor="start" font-size="8.5" fill="#5D7789" font-family="system-ui">hepsi + insan onayı</text>
  </g>
</svg>
---
1. **Ham cevap:** Model en olası devamı üretir ve emin bir üslupla "iade tutarı 450 TL" yazar. Doğru olup olmadığını model de bilmez.
2. **Katman 1, prompt kuralı:** "Yalnız sana verilen belgelere dayan, belgede yoksa 'bilgi yok' de." Kural uydurmayı azaltır ama tek başına durdurmaz; cevap bir sonraki katmana geçer.
3. **Katman 2, kaynağa dayandırma (grounding):** Cevap iade politikası metnine dayanır ve kaynağını gösterir. Yanlış olsa bile nereden geldiği izlenebilir.
4. **Katman 3, makine doğrulaması:** Cevaptaki tutar veritabanındaki kayıtla karşılaştırılır: 450 TL ile 250 TL tutmuyor. Kontrol modelden değil, dışarıdan gelir.
5. **Reddet:** Doğrulamadan geçemeyen çıktı reddedilir; kullanıcıya bozuk cevap gitmez.
6. **Katman 4, insan onayı (human in the loop):** Cevap para iadesi gibi geri alınamaz bir eylemi tetikleyecekse, insan onaylamadan eylem yapılmaz.
7. **Kaç katman?** Yanlış cevabın maliyeti belirler: düşükte prompt kuralı yeter, ortada dayandırma ve doğrulama eklenir, felakette hepsi ve zorunlu insan onayı gerekir.
```

Buradaki disiplin yeni değil: Hafta 4'te öğrendiğin "sunucu tarafı girdi doğrulama" kuralının (dışarıdan gelen veriyi sunucuda kontrol et) AI çıktısına uygulanmış hâli. Hafta 1'deki OpenAI kaynağı aynı fikri "veriyi sınırda parse et" diye söyler. Model çıktısı, dışarıdan gelen bir kullanıcı girdisiyle aynı güven seviyesinde, yani **güvenilmez** kabul edilir. "Parse, don't validate" (doğrulamakla yetinme, ayrıştır) ilkesi de burada işler: gelen metni sınırda güvenli bir tipe dönüştür, sisteme serbest metin olarak sızmasın.

### Somut örnek
Bu projede AI Öğretmen sana ders anlatırken modelin eğitimde öğrendiklerinden değil, `content/` altındaki hafta metinlerinden ve `content/kaynaklar/` altındaki Türkçe çalışma notlarından besleniyor: bu metinler prompt'a eklenir ve sistem kimliğinde "bu kaynaklara dayan" talimatı vardır. Bir de sistemin doğrulama katmanı var (yerel modda; sitede AI ile quiz üretimi kapalı): üretilen quiz serbest metin olarak kabul edilmez, beklenen biçimde ayrıştırılır. Biçim tutmazsa çıktı reddedilir ve öğrenciye bozuk soru gitmez.

### Sık yapılan hata
- **"RAG halüsinasyonu bitirir" sanmak.** Bitirmez, **azaltır.** Yanlış belge getirilirse model yanlış belgeye sadık kalarak yine yanlış cevap verir; ayrıca doğru belgeyi yanlış yorumlayabilir. RAG'ın asıl kazancı, cevabın **kaynağının gösterilebilmesi** ve hatanın izlenebilir hâle gelmesidir.
- **Daha büyük modele geçerek çözmeye çalışmak.** Oran düşer, sorun kalır.
- **Kullanıcıya "hatalı olabilir" yazıp geçmek.** Bu bir savunma katmanı değil, sorumluluk kaydırmadır.
- **Modelin kendine "emin misin?" diye sordurulması.** Model kendi güvenini güvenilir biçimde ölçemez; sorunca ya aynı yanlışı tekrarlar ya da doğru cevabını bile değiştirebilir. Kontrol dışarıdan gelmeli.

### Görevlere geçmeden önce
Görevde sınıflandırma yaparken şu cümleyi tamamla: *"Bu özellik yanlış cevap verirse, en kötü ihtimalle ______ olur ve bunu ______ fark eder."* İkinci boşluk "hiç kimse" çıkıyorsa, risk düşündüğünden yüksektir ve bir doğrulama katmanı eklemen gerekir.

## Görevler
- [ ] İlgili bölümü oku
- [ ] Kendi AI özelliğinde 'yanlış cevabın maliyeti'ni sınıflandır (düşük/orta/felaket) ve savunma katmanı sayısını buna göre belirle
  > Özellik: iade mesajına yanıt taslağı. Yanlışsa müşteriye yanlış iade koşulu gider; bunu ancak müşteri şikâyet edince fark ederiz.
  > Sınıf: orta (itibar kaybı ve ek destek yükü). Savunma 3 katman:
  > 1) Prompt kuralı: politikada yoksa "bilgi yok" de. 2) İade politikası metnine dayandırma ve kaynak gösterme.
  > 3) Makine doğrulaması: taslaktaki sipariş numarası ve tutar veritabanındakiyle aynı mı?
  > Parayı gerçekten iade eden adım ise felaket sınıfında: bütün katmanlar + zorunlu temsilci onayı.
