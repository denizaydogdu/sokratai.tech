---
hafta: 1
gun: 4
baslik: "Kendini değerlendirme tuzağı"
---

## Ders

### Bugün ne öğreneceksin?
Bugün sensor'ların en kırılgan türünü tanıyacaksın: **ajanın kendi işini değerlendirmesi.** Anthropic'in ölçtüğü bir davranış şu: ajan kendi çıktısını kendinden emin bir dille över. Bu yüzden işi YAPAN ile YARGILAYAN ayrılır. Ayrım prompt'ta (modele yazdığın metinde) değil, **oturumda** yapılır: oturum, ajanla açtığın ve kendi geçmişini taşıyan ayrı bir konuşmadır.

### Temel kavramlar
- **Üretici (generator):** işi yapan ajan, yani kodu yazan taraf.
- **Değerlendirici (evaluator / judge):** çıktıyı eleştirel inceleyen AYRI ajan. Ayrı bir oturumda çalışması şarttır.
- **Yanlılık (bias):** rastgele değil, sistematik olarak tek yöne sapan hata. Buradaki sapma olumlu yönedir: "iyi görünüyor", "doğru çalışıyor", "testler yeterli".
- **Bağlam kirlenmesi:** aynı oturumda ajanın önünde kendi gerekçeleri durur. "Bunu neden böyle yaptım"ın cevabı zaten bağlamdadır; ajan o gerekçeleri yeniden okuyup kendini haklı çıkarır. Temiz bir oturumda o gerekçeler yoktur, yalnız **kod** vardır.

### Somut örnek
Aynı 30 satırlık fonksiyonu iki farklı biçimde sorgula:
1. **Aynı oturumda:** ajana fonksiyonu yazdır, hemen ardından "işini değerlendir" de. Tipik cevap: *"Kod temiz, hata yönetimi yerinde, testler yeterli."* Bir onay listesi ve övgü alırsın.
2. **Temiz oturumda:** yeni bir oturum aç, yalnız kodu ver ve *"bu kodu eleştirel incele, 3 somut kusur bul"* de. Tipik cevap: eksik sınır durumu, yanıltıcı isimlendirme, testin gerçekte neyi doğrulamadığı.

Fark, ikinci oturumdaki modelin daha zeki olmasından değil (çoğu zaman aynı modeldir), ikinci oturumda ajanın **savunacak bir geçmişi olmamasından** gelir. OpenAI'ın deneyinde bu bir döngüye dönüşmüştü: kodu yazan ajan, PR'ı (pull request: kod değişikliğini birleştirme isteği) bitirmek için AYRI inceleyici ajanlardan geri bildirim ister, düzeltir, tekrar ister. Bu, bütün inceleyiciler tatmin olana kadar sürer (Gün 1'de gördüğün "Ralph Wiggum döngüsü"). İnsan bu döngüye yalnız yargı gerektiğinde girer.

İki oturumun farkını, ayrı değerlendirici döngüsünü ve bu ayrımın sınırını adım adım izle:

```sahne
baslik: Aynı iş, iki oturum: kendi kendini değerlendirmek neden yanıltır?
onek: yargilama
---
<svg viewBox="0 0 640 430" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Aynı kupon fonksiyonu iki oturumda değerlendirilir: aynı oturumda ajan kendi gerekçelerini okur ve yalnız övgü verir; temiz oturumda yalnız kodu gören değerlendirici somut kusurlar bulur. Ayrı değerlendirici ajan döngüsü son yargıyı insana bırakır; en güvenilir sensörler derleyici, test ve ArchUnit gibi fikri olmayan denetimlerdir">
  <defs>
    <marker id="yargilama-ok" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#5D7789"/></marker>
    <marker id="yargilama-ok-t" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#C77A17"/></marker>
    <marker id="yargilama-ok-k" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#BE4433"/></marker>
    <marker id="yargilama-ok-y" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#25804C"/></marker>
  </defs>
  <text x="320" y="24" text-anchor="middle" font-size="13" font-weight="700" fill="#1C3247" font-family="system-ui">Aynı iş, iki oturum: kendi kendini değerlendirmek neden yanıltır?</text>

  <rect x="230" y="40" width="180" height="50" rx="9" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.5"/>
  <text x="320" y="62" text-anchor="middle" font-size="11" font-weight="700" fill="#4F46E5" font-family="system-ui">Üretici ajan</text>
  <text x="320" y="79" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">30 satırlık kupon fonksiyonu</text>

  <rect x="20" y="118" width="288" height="164" rx="10" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.5"/>
  <text x="164" y="140" text-anchor="middle" font-size="11.5" font-weight="700" fill="#A86300" font-family="system-ui">Aynı oturum</text>
  <text x="164" y="156" text-anchor="middle" font-size="9" fill="#5D7789" font-family="system-ui">istek, kod ve gerekçeler aynı bağlamda</text>

  <rect x="332" y="118" width="288" height="164" rx="10" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
  <text x="476" y="140" text-anchor="middle" font-size="11.5" font-weight="700" fill="#25804C" font-family="system-ui">Temiz oturum</text>
  <text x="476" y="156" text-anchor="middle" font-size="9" fill="#5D7789" font-family="system-ui">yalnız kod bağlamda</text>

  <g id="yargilama-adim-1">
    <path d="M270,90 L270,105 L164,105 L164,115" fill="none" stroke="#C77A17" stroke-width="1.6" marker-end="url(#yargilama-ok-t)"/>
    <rect x="34" y="166" width="104" height="58" rx="7" fill="#FFFFFF" stroke="#C77A17" stroke-width="1.5"/>
    <text x="86" y="189" text-anchor="middle" font-size="10.5" font-weight="700" fill="#1C3247" font-family="system-ui">kupon()</text>
    <text x="86" y="204" text-anchor="middle" font-size="9" fill="#5D7789" font-family="system-ui">30 satır kod</text>
    <line x1="48" y1="212" x2="124" y2="212" stroke="#9DB4C6" stroke-width="1.4"/>
    <rect x="150" y="166" width="144" height="58" rx="7" fill="#FFFFFF" stroke="#C77A17" stroke-width="1.5" stroke-dasharray="4 3"/>
    <text x="222" y="185" text-anchor="middle" font-size="9" font-weight="700" fill="#A86300" font-family="system-ui">Bağlamda</text>
    <text x="222" y="199" text-anchor="middle" font-size="8.5" fill="#1C3247" font-family="system-ui">istek + kod + gerekçeler</text>
    <text x="222" y="214" text-anchor="middle" font-size="8.5" fill="#5D7789" font-family="system-ui">hepsi birden durur</text>
  </g>

  <g id="yargilama-adim-2">
    <line x1="164" y1="224" x2="164" y2="234" stroke="#BE4433" stroke-width="1.6" marker-end="url(#yargilama-ok-k)"/>
    <rect x="34" y="236" width="260" height="38" rx="7" fill="#FFFFFF" stroke="#BE4433" stroke-width="1.5"/>
    <text x="164" y="252" text-anchor="middle" font-size="9.5" font-weight="700" fill="#BE4433" font-family="system-ui">“Kod temiz, testler yeterli.”</text>
    <text x="164" y="267" text-anchor="middle" font-size="8.5" fill="#5D7789" font-family="system-ui">Kendi gerekçesini okur, kendini haklı bulur; somut kusur yok.</text>
  </g>

  <g id="yargilama-adim-3">
    <path d="M410,66 L604,66 L604,114" fill="none" stroke="#25804C" stroke-width="1.6" stroke-dasharray="5 4" marker-end="url(#yargilama-ok-y)"/>
    <text x="507" y="58" text-anchor="middle" font-size="8.5" fill="#25804C" font-family="system-ui">yalnız kod kopyalanır</text>
    <rect x="346" y="166" width="104" height="58" rx="7" fill="#FFFFFF" stroke="#25804C" stroke-width="1.5"/>
    <text x="398" y="189" text-anchor="middle" font-size="10.5" font-weight="700" fill="#1C3247" font-family="system-ui">kupon()</text>
    <text x="398" y="204" text-anchor="middle" font-size="9" fill="#5D7789" font-family="system-ui">30 satır kod</text>
    <line x1="360" y1="212" x2="436" y2="212" stroke="#9DB4C6" stroke-width="1.4"/>
    <rect x="462" y="166" width="144" height="58" rx="7" fill="#FFFFFF" stroke="#25804C" stroke-width="1.5" stroke-dasharray="4 3"/>
    <text x="534" y="185" text-anchor="middle" font-size="9" font-weight="700" fill="#25804C" font-family="system-ui">Bağlamda</text>
    <text x="534" y="199" text-anchor="middle" font-size="8.5" fill="#1C3247" font-family="system-ui">yalnız kod var</text>
    <text x="534" y="214" text-anchor="middle" font-size="8.5" fill="#5D7789" font-family="system-ui">önceki gerekçeler yok</text>
  </g>

  <g id="yargilama-adim-4">
    <line x1="476" y1="224" x2="476" y2="234" stroke="#25804C" stroke-width="1.6" marker-end="url(#yargilama-ok-y)"/>
    <rect x="346" y="236" width="260" height="38" rx="7" fill="#FFFFFF" stroke="#25804C" stroke-width="1.5"/>
    <text x="476" y="252" text-anchor="middle" font-size="9.5" font-weight="700" fill="#25804C" font-family="system-ui">3 somut kusur ve kanıt</text>
    <text x="476" y="267" text-anchor="middle" font-size="8.5" fill="#1C3247" font-family="system-ui">negatif toplam, çift kupon, gizli yan etki</text>
  </g>

  <g id="yargilama-adim-5">
    <rect x="20" y="294" width="600" height="58" rx="9" fill="#FFFFFF" stroke="#5D7789" stroke-width="1.5"/>
    <text x="34" y="313" text-anchor="start" font-size="9.5" font-weight="700" fill="#4F46E5" font-family="system-ui">Ayrı değerlendirici döngüsü</text>
    <text x="606" y="313" text-anchor="end" font-size="8.5" fill="#5D7789" font-family="system-ui">son yargı insanda</text>
    <rect x="34" y="322" width="120" height="22" rx="11" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.3"/>
    <text x="94" y="337" text-anchor="middle" font-size="9" fill="#4F46E5" font-family="system-ui">Üretici düzeltir</text>
    <line x1="158" y1="333" x2="176" y2="333" stroke="#5D7789" stroke-width="1.4" marker-end="url(#yargilama-ok)"/>
    <rect x="182" y="322" width="180" height="22" rx="11" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.3"/>
    <text x="272" y="337" text-anchor="middle" font-size="9" fill="#A86300" font-family="system-ui">Ayrı değerlendirici denetler</text>
    <text x="380" y="337" text-anchor="start" font-size="9" font-style="italic" fill="#5D7789" font-family="system-ui">liste temizlenene kadar döner</text>
  </g>

  <g id="yargilama-adim-6">
    <rect x="20" y="360" width="600" height="56" rx="9" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
    <text x="34" y="378" text-anchor="start" font-size="9.5" font-weight="700" fill="#186399" font-family="system-ui">Fikri olmayan sensörler en güvenilirdir</text>
    <rect x="34" y="386" width="272" height="22" rx="6" fill="#FFFFFF" stroke="#186399" stroke-width="1.3"/>
    <text x="170" y="401" text-anchor="middle" font-size="8.8" fill="#1C3247" font-family="system-ui">Derleyici, test, ArchUnit: itiraz etmez, ölçer</text>
    <rect x="320" y="386" width="286" height="22" rx="6" fill="#FFFFFF" stroke="#C77A17" stroke-width="1.3"/>
    <text x="463" y="401" text-anchor="middle" font-size="8.8" fill="#1C3247" font-family="system-ui">Değerlendirici ajan: yanına konur, yerine değil</text>
  </g>
</svg>
---
1. **Üretici aynı oturumda yazar:** Ajana 30 satırlık `kupon()` fonksiyonunu yazdırırsın. İstek, kod ve ajanın kendi gerekçeleri aynı bağlamda durur.
2. **Aynı oturumda değerlendirme:** "İşini değerlendir" dediğinde ajan kendi gerekçelerini yeniden okur ve kendini haklı bulur: "Kod temiz, testler yeterli." Bu bir övgü listesidir; somut kusur içermez.
3. **Temiz oturum:** Yeni bir oturum açıp yalnız kodu verirsin. Önceki konuşma ve gerekçeler bağlamda yoktur; değerlendirici için tek şey koddur.
4. **Temiz oturumda değerlendirme:** "Bu kodu eleştir, 3 somut kusur bul" dersen cevap iddia değil kanıt taşır: sıfırın altına düşen toplam, iki kez uygulanan kupon, gizli yan etki. Fark modelin zekâsı değil, bağlamın temizliğidir.
5. **Ayrı değerlendirici döngüsü:** Kodu yazan ajan PR'ı bitirmek için ayrı oturumdaki inceleyici ajanlardan geri bildirim ister; düzeltir ve yeniden ister. Döngü bütün inceleyiciler tatmin olana kadar sürer, insan yalnız yargı gerektiğinde girer.
6. **Sınır:** Ayrı değerlendirici de bir modeldir, o da yanılır. En güvenilir sensör fikri olmayan derleyici, test ve ArchUnit'dir; değerlendirici ajan ölçülemeyen yargılar için testin yerine değil yanına konur.
```

Önemli bir sınır: ayrı değerlendirici de sonuçta bir modeldir, o da yanılır. En güvenilir sensor hâlâ **fikri olmayan** sensor'dur: derleyici, test, ArchUnit. Değerlendirici ajan, otomatikleştiremediğin yargılar (okunabilirlik, isimlendirme, tasarım kokusu, yani kötü tasarımı ele veren belirtiler) için vardır; testin yerine değil, **yanına** konur.

### Sık yapılan hata
En yaygın yanılgı, sorunu **prompt'a bir cümle ekleyerek** çözdüğünü sanmaktır: *"Yazdıktan sonra kendi kodunu acımasızca incele."* Bu, yanlılığı bir miktar azaltır ama ortadan kaldırmaz, çünkü değerlendirmeyi yapan, kendi gerekçeleri hâlâ önünde duran aynı ajandır. Ayrımı prompt'ta değil, oturumda yap.

İkinci hata, değerlendiriciye **"iyi mi?"** diye sormaktır. Evet/hayır soruları övgü davet eder. Bunun yerine sayı ve biçim dayat: *"3 somut kusur bul"*, *"bu kodun kırılacağı 2 girdi örneği ver"*, *"testin doğrulamadığı bir davranış söyle"*. Cevabın **iddia** değil **kanıt** içermesini iste.

Üçüncü hata: değerlendiriciye kodu değil, işin özetini verip *"az önce yaptığım işi değerlendir"* demek. Özeti yazan da üretici ajandır; özet zaten savunmadır.

### Görevlere geçmeden önce
Aşağıdaki iki görev bu farkı sana **okutmaz, gösterir**: aynı işi bir kez aynı oturumda, bir kez temiz oturumda değerlendirteceksin. İki cevabı yan yana koyduğunda aradaki ton farkını kendin göreceksin. Bu, bir daha unutmayacağın türden bir gözlemdir.

## Görevler
- [ ] Claude Code/Codex'te küçük bir işi yaptır, sonra AYNI oturumda 'işini değerlendir' de ve cevabı gözlemle
- [ ] Aynı işi TEMİZ bir oturumda 'bu kodu eleştirel incele' diye ver ve farkı not al
  > İş: sipariş tutarına indirim kuponu uygulayan 30 satırlık metot.
  > Aynı oturum: "Kod temiz, sınır durumları ele alınmış, testler yeterli." Somut kusur yok, yalnız övgü.
  > Temiz oturum: kupon tutarı sipariş tutarından büyükse toplam eksiye düşüyor; testlerde bu durum yok.
  > Temiz oturum ayrıca: aynı kupon iki kez uygulanabiliyor; metodun adı, kuponu "kullanıldı" işaretleme yan etkisini gizliyor.
  > Fark: temiz oturum kodu kıran girdi örneği verdi, aynı oturum yalnız iddia etti.
