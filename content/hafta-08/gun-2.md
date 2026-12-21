---
hafta: 8
gun: 2
baslik: "Fine-tune ne zaman?"
---

## Ders

### Bugün ne öğreneceksin?
"Modeli kendi verimizle eğitelim" cümlesi toplantılarda en sık kurulan ve en sık yanlış olan cümledir. Bugün fine-tune'un gerçekte ne yaptığını, ne yapmadığını ve hangi koşullar sağlanmadan ona geçilmeyeceğini öğreneceksin. Günün sonunda bir "fine-tune yapalım" önerisini gerekçeyle kabul ya da reddedebileceksin.

### Temel kavramlar
- **Ağırlıklar (parametreler):** Modelin içindeki milyarlarca sayı. Modelin "bildiği" her şey bu sayılarda kodludur.
- **Fine-tune (ince ayar):** Hazır bir modele, senin hazırladığın *girdi → istenen çıktı* örneklerini göstererek ağırlıklarını **bir miktar değiştirmek**. Model sıfırdan eğitilmez; var olan model senin örneklerine doğru eğilir.
- **Eğitim verisi:** Fine-tune'un yakıtı. Genelde binlerce, en azından yüzlerce **temiz ve tutarlı** örnek gerekir. Örnekler kendi içinde çelişkiliyse model çelişkiyi öğrenir.
- **Karar merdiveni:** Prompt → RAG → fine-tune. En ucuz ve en hızlı geri alınabilenden başla; bir üst basamağa ancak öncekinin yetmediği kanıtlandığında çıkılır.

Ayrımı tek satırda tut: **bilgi eksikse RAG, davranış eksikse fine-tune.** Fine-tune modele "şirketimizin fiyat listesi şudur" diye bilgi yüklemek için kötü bir araçtır: bilgi ağırlıkların içine dağılır, yalnız yeniden eğitimle güncellenir, kaynağı gösterilemez ve model eksik öğrendiği bilgiyi kendinden emin biçimde uydurarak tamamlayabilir. Buna karşılık fine-tune şunlarda gerçekten kazandırır:

- Model biçimi **binde bir bile** bozmasın isteniyorsa (kesintisiz geçerli çıktı üretimi).
- Çok özel bir üslup ya da alan jargonu kalıcı olarak istendiğinde.
- Uzun few-shot örnekler prompt'u şişirip maliyeti yukarı çektiğinde: davranış ağırlıklara girince prompt kısalır, **çağrı başına maliyet düşebilir.**
- Küçük ve ucuz bir modele, büyük modelin belirli bir işteki davranışı öğretilmek istendiğinde.

Karşılığında ödediğin bedel **bakımdır**: temel model yeni sürüme geçtiğinde ince ayarını yeniden yapmak zorunda kalırsın, elinde ayrı bir eğitim verisi hattı ve ayrı bir sürüm yönetimi olur. Yani fine-tune bir seferlik iş değil, **süregiden bir yükümlülüktür.**

Fine-tune'a geçmeden önce üç kapıdan geç: (1) Prompt ve few-shot gerçekten denendi mi, ölçülerek mi elendi? (2) Eksik olan şey bilgi değil, davranış mı (bilgiyse dur, cevap RAG)? (3) Elinde en az birkaç yüz, tercihen binlerce temiz örnek ve bunları güncel tutacak biri var mı? Üçüne de "evet" diyemiyorsan cevap hayırdır.

### Somut örnek
Bu projede AI Öğretmen'in çok belirgin bir üslubu var: Türkçe konuşur, teknik terimlerin İngilizcesini parantezle verir, sokratik sorular sorar. Bu tam da bir "davranış/üslup" ihtiyacı, yani fine-tune adayı gibi görünür. Ama fine-tune yapılmadı; davranış `prompts/sistem-kimlik.st` ve `prompts/sokratik-sohbet.st` dosyalarındaki **düz metin talimatlarla** kuruldu. Sebebi net: üslup henüz oturmadı, prompt dosyaları hâlâ ara ara düzeltiliyor. Prompt'ta düzeltmek bir dosya değişikliği; fine-tune'da düzeltmek yeni bir eğitim turu demek. Öğrencinin kitap notlarına erişimi ise (yalnız yerel modda) bilgi ihtiyacı olduğu için RAG ile çözüldü (ADR-0005).

Karar merdivenini ve üç kapıyı adım adım izle:

```sahne
baslik: Fine-tune ne zaman? Üç kapıyı geçmeyen aday fine-tune değildir.
onek: fineayar
---
<svg viewBox="0 0 640 506" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Fine-tune karar merdiveni yedi adımda: eksik olan bilgi mi davranış mı diye sor; prompt ve few-shot ölçülerek denendi mi; bilgi eksikse kaynaklı cevap veren RAG kullanılır; eksik davranışsa ikinci kapı geçilir; yeterli temiz ve tutarlı örnek var mı diye bakılır; fine-tune süregiden bakım yükümlülüğü getirir; üç kapı da evet ve sabit ölçüm kümesi varsa fine-tune adayıdır, değilse prompt veya RAG'da kalınır" font-family="system-ui">
  <defs>
    <marker id="fineayar-ok" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#5D7789"/></marker>
    <marker id="fineayar-ok-t" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#C77A17"/></marker>
  </defs>
  <text x="320" y="22" text-anchor="middle" font-size="12.5" font-weight="700" fill="#1C3247">Fine-tune ne zaman? Üç kapıyı geçmeyen aday fine-tune değildir.</text>
  <text x="320" y="40" text-anchor="middle" font-size="8.8" fill="#5D7789">Karar merdiveni: Prompt → RAG → fine-tune. En ucuz ve geri alınabilir basamaktan başla.</text>

  <g id="fineayar-adim-1">
    <rect x="190" y="52" width="260" height="50" rx="9" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.5"/>
    <circle cx="210" cy="69" r="10" fill="#4F46E5"/>
    <text x="210" y="73" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">1</text>
    <text x="226" y="72" font-size="9.2" font-weight="700" fill="#1C3247">Eksik olan ne: bilgi mi, davranış mı?</text>
    <text x="204" y="89" font-size="8.2" fill="#5D7789">önce en ucuz ve geri alınabilir aracı dene</text>
    <line x1="320" y1="102" x2="320" y2="112" stroke="#5D7789" stroke-width="1.6" marker-end="url(#fineayar-ok)"/>
  </g>

  <g id="fineayar-adim-2">
    <rect x="190" y="116" width="260" height="58" rx="9" fill="#FFFFFF" stroke="#5D7789" stroke-width="1.5"/>
    <circle cx="210" cy="133" r="10" fill="#5D7789"/>
    <text x="210" y="137" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">2</text>
    <text x="226" y="136" font-size="9.2" font-weight="700" fill="#1C3247">1. Kapı: Prompt + few-shot</text>
    <text x="204" y="152" font-size="8.2" fill="#1C3247">gerçekten denendi ve ölçülerek elendi mi?</text>
    <text x="204" y="167" font-size="8.2" fill="#5D7789">en ucuz ve en hızlı geri alınabilen basamak</text>
    <line x1="190" y1="146" x2="174" y2="146" stroke="#C77A17" stroke-width="1.5" stroke-dasharray="4 3" marker-end="url(#fineayar-ok-t)"/>
    <rect x="16" y="124" width="154" height="44" rx="8" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.4"/>
    <text x="28" y="142" font-size="9" font-weight="700" fill="#A86300">Hayır</text>
    <text x="28" y="157" font-size="8.1" fill="#1C3247">önce bunu dene, dur</text>
    <line x1="320" y1="174" x2="320" y2="210" stroke="#5D7789" stroke-width="1.6" marker-end="url(#fineayar-ok)"/>
  </g>

  <g id="fineayar-adim-3">
    <path d="M320,192 L466,192" fill="none" stroke="#C77A17" stroke-width="1.5" stroke-dasharray="5 3" marker-end="url(#fineayar-ok-t)"/>
    <text x="392" y="186" text-anchor="middle" font-size="7.8" fill="#A86300">bilgi eksikse</text>
    <rect x="470" y="160" width="154" height="64" rx="9" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.5"/>
    <circle cx="487" cy="177" r="10" fill="#C77A17"/>
    <text x="487" y="181" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">3</text>
    <text x="502" y="180" font-size="8.8" font-weight="700" fill="#1C3247">Bilgi eksikse: RAG</text>
    <text x="482" y="198" font-size="8.1" fill="#1C3247">kaynaklı bilgi verir</text>
    <text x="482" y="213" font-size="8.1" fill="#5D7789">fine-tune bilgi yüklemez</text>
  </g>

  <g id="fineayar-adim-4">
    <rect x="190" y="214" width="260" height="58" rx="9" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
    <circle cx="210" cy="231" r="10" fill="#25804C"/>
    <text x="210" y="235" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">4</text>
    <text x="226" y="234" font-size="9.2" font-weight="700" fill="#1C3247">2. Kapı: Eksik davranış mı?</text>
    <text x="204" y="250" font-size="8.2" fill="#1C3247">bilgi değil; üslup, biçim ya da jargon</text>
    <text x="204" y="265" font-size="8.2" fill="#5D7789">hayır → RAG, evet → devam</text>
  </g>

  <g id="fineayar-adim-5">
    <line x1="320" y1="272" x2="320" y2="286" stroke="#5D7789" stroke-width="1.6" marker-end="url(#fineayar-ok)"/>
    <rect x="190" y="290" width="260" height="58" rx="9" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
    <circle cx="210" cy="307" r="10" fill="#186399"/>
    <text x="210" y="311" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">5</text>
    <text x="226" y="310" font-size="9.2" font-weight="700" fill="#1C3247">3. Kapı: Veri hazır mı?</text>
    <text x="204" y="326" font-size="8.2" fill="#1C3247">yüzlerce/binlerce temiz, tutarlı örnek</text>
    <text x="204" y="341" font-size="8.2" fill="#5D7789">örnekleri güncel tutacak biri var mı?</text>
  </g>

  <g id="fineayar-adim-6">
    <line x1="320" y1="348" x2="320" y2="358" stroke="#5D7789" stroke-width="1.6" marker-end="url(#fineayar-ok)"/>
    <rect x="20" y="362" width="600" height="58" rx="9" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.5"/>
    <circle cx="42" cy="379" r="10" fill="#4F46E5"/>
    <text x="42" y="383" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">6</text>
    <text x="58" y="382" font-size="9.2" font-weight="700" fill="#1C3247">Fine-tune bedeli: süregiden yükümlülük</text>
    <text x="34" y="399" font-size="8.2" fill="#1C3247">temel model değişince yeniden eğitim, eğitim verisi hattı ve sürüm yönetimi</text>
    <text x="34" y="414" font-size="8.2" fill="#5D7789">sabit ölçüm kümen yoksa işe yaradığını asla bilemezsin</text>
  </g>

  <g id="fineayar-adim-7">
    <line x1="320" y1="420" x2="320" y2="432" stroke="#5D7789" stroke-width="1.6" marker-end="url(#fineayar-ok)"/>
    <rect x="20" y="436" width="600" height="58" rx="9" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
    <circle cx="42" cy="453" r="10" fill="#25804C"/>
    <text x="42" y="457" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">7</text>
    <text x="58" y="456" font-size="9.2" font-weight="700" fill="#1C3247">Karar: üç kapı da evet mi?</text>
    <text x="34" y="473" font-size="8.2" fill="#1C3247">evet + sabit ölçüm kümesi → fine-tune adayı</text>
    <text x="34" y="488" font-size="8.2" fill="#5D7789">değilse prompt veya RAG'da kal; fine-tune süregiden yükümlülüktür</text>
  </g>
</svg>
---
1. **Soruyu değiştir:** Her ihtiyaçta önce "eksik olan bilgi mi, davranış mı?" diye sor; fine-tune en pahalı ve en az geri alınabilir basamaktır.
2. **1. kapı, prompt:** Prompt ve few-shot gerçekten denendi mi ve ölçülerek elendi mi? Hayırsa önce bu en ucuz basamağı dene; geçemeden üste çıkma.
3. **Bilgi eksikse RAG:** Eksik olan bilgiyse cevap RAG'dır; fine-tune bilgi yüklemek için kötü araçtır, çünkü bilgi ağırlıklara dağılır ve kaynak gösterilemez.
4. **2. kapı, davranış:** Eksik olan davranış mı (üslup, biçim, kalıcı jargon)? Bilgiyse dur ve RAG'a dön; davranışsa üçüncü kapıya geç.
5. **3. kapı, veri:** Elinde en az birkaç yüz, tercihen binlerce temiz ve tutarlı örnek ile bunları güncel tutacak biri var mı? Yoksa fine-tune'a geçme.
6. **Bedeli gör:** Fine-tune bir seferlik iş değil, süregiden yükümlülüktür: temel model her yenilendiğinde yeniden eğitim, ayrı veri hattı, sürüm yönetimi ve sabit bir ölçüm kümesi ister.
7. **Karar:** Üç kapı da "evet" ve sabit ölçüm kümen varsa fine-tune adayıdır; aksi hâlde prompt veya RAG'da kal. "Bilgi eksikse RAG, davranış eksikse fine-tune."
```

### Sık yapılan hata
- **Bilgi sorununu fine-tune ile çözmeye çalışmak.** En pahalı, en kırılgan yol; belge yarın değişince baştan başlarsın.
- **"Fine-tune halüsinasyonu bitirir" sanmak.** Bitirmez; biçimi sağlamlaştırır, uydurmayı yalnızca dolaylı olarak azaltabilir.
- **Prompt'u ciddi denemeden geçmek.** Prompt'la 5 dakikada çözülecek işi haftalara yaymak.
- **Kirli veriyle eğitmek.** Yüz çelişkili örnek, sıfır örnekten daha zararlıdır, çünkü model kararsızlığı öğrenir.
- **Ölçüm kurmadan başlamak.** "Daha iyi oldu mu?" sorusunu cevaplayacak sabit bir örnek kümen yoksa, fine-tune'un işe yarayıp yaramadığını asla bilemezsin.

### Görevlere geçmeden önce
Görevdeki "fine-tune yapalım" fikrini değerlendirirken üç kapıyı sırayla sor ve cevabı şu kalıpta yaz: *"Eksik olan ______ (bilgi/davranış/talimat). Bu yüzden çözüm ______. Fine-tune'a geçersek yılda ______ kez yeniden eğitmemiz ve ______ kişinin veriyi güncel tutması gerekir."* Son cümleyi yazamıyorsan karar henüz hazır değildir.

## Görevler
- [ ] İlgili bölümü oku
- [ ] Ekipte konuşulan 1 'fine-tune yapalım' fikrini bu çerçeveyle değerlendir: gerçekten gerekli mi?
