---
hafta: 8
gun: 4
baslik: "Gecikme ve maliyet mühendisliği"
---

## Ders

### Bugün ne öğreneceksin?
Bir AI özelliği demoda harika, canlıda iflas ettirici olabilir. Bugün faturanın ve bekleme süresinin nereden geldiğini ve ikisini de kaliteyi düşürmeden nasıl aşağı çekeceğini öğreniyorsun. Günün sonunda bir iş akışına bakıp "şu adım ucuz modele inebilir" diyebileceksin.

### Temel kavramlar
- **Token maliyeti:** Ücret token başınadır ve girdi ile çıktı ayrı fiyatlanır; çıktı genelde daha pahalıdır. Bu yüzden maliyet sorusu "kaç kullanıcı?" değil, **"istek başına kaç token?"** sorusudur.
- **Gecikmenin iki yüzü:** İlk kelimenin gelme süresi (kullanıcı "donmuş mu?" diye buna bakar) ve cevabın bitme süresi. Akışlı (streaming) yanıt, cevabın bitme süresini kısaltmaz ama ilk kelimeyi hemen ekrana getirir; algılanan hız böyle kazanılır.
- **Prompt caching (bağlam önbelleği):** İsteklerin başında **değişmeyen** uzun bir bölüm varsa (sistem promptu, kurallar, sabit belgeler), sağlayıcı bunu önbelleğe alabilir (kimi sağlayıcı bunu kendiliğinden yapar, kimisinde istekte işaretlemen gerekir) ve sonraki isteklerde çok daha ucuz ve hızlı işler. Şartı, sabit kısmın **prompt'un başında ve birebir aynı** olmasıdır; tek bir karakter değişirse önbellek tutmaz. Dikkat: bu cevap önbelleği değildir; aynı soruya aynı cevabı garanti etmez.
- **Model kademeleme (cascading):** İşi önce ucuz ve hızlı model dener; sonuç yetersiz ya da iş riskliyse pahalı modele yükseltirsin. Yükseltme kararını bir eşiğe bağlarsın: model "emin değilim" dedi, doğrulama başarısız oldu, girdi çok uzun.
- **Toplu işleme (batch):** Acelesi olmayan işleri (gece raporu, toplu etiketleme) biriktirip indirimli ama yavaş kanaldan geçirmek.

Önbelleğin ne zaman tuttuğunu ve kademelemenin bir isteği nereye yönlendirdiğini adım adım izle:

```sahne
baslik: Önbellek ne zaman tutar, istek hangi modele gider?
onek: maliyet
---
<svg viewBox="0 0 640 336" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Üstte prompt önbelleği: sabit bölüm birebir aynıysa önbellek tutar, başa tarih eklenirse tutmaz. Altta model kademeleme: iş önce ucuz modele gider, eşik aşılmazsa cevap döner, aşılırsa güçlü modele yükselir">
  <defs>
    <marker id="maliyet-ok" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#5D7789"/></marker>
    <marker id="maliyet-ok-y" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#25804C"/></marker>
    <marker id="maliyet-ok-m" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#4F46E5"/></marker>
  </defs>
  <text x="320" y="24" text-anchor="middle" font-size="13" font-weight="700" fill="#1C3247" font-family="system-ui">Önbellek ve kademeleme</text>
  <text x="16" y="50" text-anchor="start" font-size="10" font-weight="700" fill="#5D7789" font-family="system-ui">Prompt önbelleği (prompt caching)</text>
  <line x1="16" y1="172" x2="624" y2="172" stroke="#9DB4C6" stroke-width="1" stroke-dasharray="4 3"/>
  <text x="16" y="192" text-anchor="start" font-size="10" font-weight="700" fill="#5D7789" font-family="system-ui">Model kademeleme (cascading)</text>

  <g id="maliyet-adim-1">
    <rect x="16" y="58" width="180" height="92" rx="8" fill="#FFFFFF" stroke="#1C3247" stroke-width="1.5"/>
    <rect x="26" y="66" width="160" height="40" rx="6" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
    <text x="106" y="82" text-anchor="middle" font-size="10" font-weight="700" fill="#186399" font-family="system-ui">Sabit bölüm (başta)</text>
    <text x="106" y="97" text-anchor="middle" font-size="9" fill="#1C3247" font-family="system-ui">sistem promptu, kurallar</text>
    <rect x="26" y="112" width="160" height="30" rx="6" fill="#FFFFFF" stroke="#9DB4C6" stroke-width="1.5"/>
    <text x="106" y="131" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">Soru: her istekte farklı</text>
  </g>

  <g id="maliyet-adim-2">
    <line x1="198" y1="86" x2="236" y2="86" stroke="#25804C" stroke-width="1.6" marker-end="url(#maliyet-ok-y)"/>
    <rect x="240" y="58" width="160" height="56" rx="8" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
    <text x="320" y="78" text-anchor="middle" font-size="10.5" font-weight="700" fill="#25804C" font-family="system-ui">İsabet (cache hit)</text>
    <text x="320" y="94" text-anchor="middle" font-size="9" fill="#1C3247" font-family="system-ui">önceki istekle birebir aynı</text>
    <text x="320" y="107" text-anchor="middle" font-size="9" fill="#1C3247" font-family="system-ui">ucuz ve hızlı işlenir</text>
  </g>

  <g id="maliyet-adim-3">
    <text x="526" y="50" text-anchor="middle" font-size="9" fill="#5D7789" font-family="system-ui">başına tarih eklenirse</text>
    <rect x="428" y="58" width="196" height="92" rx="8" fill="#FFFFFF" stroke="#BE4433" stroke-width="1.5"/>
    <rect x="438" y="66" width="176" height="22" rx="5" fill="#FBE9E6" stroke="#BE4433" stroke-width="1.5"/>
    <text x="526" y="81" text-anchor="middle" font-size="9.5" fill="#BE4433" font-family="system-ui">Tarih/saat en başta</text>
    <rect x="438" y="92" width="176" height="22" rx="5" fill="#EAF1F7" stroke="#186399" stroke-width="1.5" stroke-dasharray="4 3"/>
    <text x="526" y="107" text-anchor="middle" font-size="9" fill="#1C3247" font-family="system-ui">Sabit bölüm artık aynı değil</text>
    <text x="526" y="136" text-anchor="middle" font-size="10" font-weight="700" fill="#BE4433" font-family="system-ui">Önbellek tutmaz (miss)</text>
  </g>

  <g id="maliyet-adim-4">
    <rect x="16" y="208" width="90" height="48" rx="8" fill="#FFFFFF" stroke="#1C3247" stroke-width="1.5"/>
    <text x="61" y="236" text-anchor="middle" font-size="10.5" font-weight="700" fill="#1C3247" font-family="system-ui">Yeni iş</text>
    <line x1="108" y1="232" x2="126" y2="232" stroke="#5D7789" stroke-width="1.6" marker-end="url(#maliyet-ok)"/>
    <rect x="130" y="202" width="130" height="60" rx="8" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
    <text x="195" y="226" text-anchor="middle" font-size="10.5" font-weight="700" fill="#186399" font-family="system-ui">Ucuz model</text>
    <text x="195" y="244" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">hızlı, düşük fiyat</text>
  </g>

  <g id="maliyet-adim-5">
    <line x1="262" y1="232" x2="292" y2="232" stroke="#5D7789" stroke-width="1.6" marker-end="url(#maliyet-ok)"/>
    <rect x="296" y="202" width="152" height="60" rx="8" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.5"/>
    <text x="372" y="220" text-anchor="middle" font-size="10.5" font-weight="700" fill="#A86300" font-family="system-ui">Eşik aşıldı mı?</text>
    <text x="372" y="236" text-anchor="middle" font-size="9" fill="#1C3247" font-family="system-ui">emin değil, doğrulama</text>
    <text x="372" y="250" text-anchor="middle" font-size="9" fill="#1C3247" font-family="system-ui">başarısız, girdi çok uzun</text>
  </g>

  <g id="maliyet-adim-6">
    <line x1="372" y1="264" x2="372" y2="286" stroke="#25804C" stroke-width="1.6" marker-end="url(#maliyet-ok-y)"/>
    <text x="380" y="279" text-anchor="start" font-size="9" fill="#25804C" font-family="system-ui">hayır</text>
    <rect x="318" y="290" width="108" height="36" rx="8" fill="#1C3247"/>
    <text x="372" y="312" text-anchor="middle" font-size="10.5" font-weight="700" fill="#FFFFFF" font-family="system-ui">Cevap</text>
  </g>

  <g id="maliyet-adim-7">
    <line x1="450" y1="232" x2="482" y2="232" stroke="#4F46E5" stroke-width="1.6" marker-end="url(#maliyet-ok-m)"/>
    <text x="466" y="224" text-anchor="middle" font-size="9" fill="#4F46E5" font-family="system-ui">evet</text>
    <rect x="486" y="202" width="138" height="60" rx="8" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.5"/>
    <text x="555" y="226" text-anchor="middle" font-size="10.5" font-weight="700" fill="#4F46E5" font-family="system-ui">Güçlü model</text>
    <text x="555" y="244" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">pahalı, daha yavaş</text>
    <path d="M555,264 L555,308 L430,308" fill="none" stroke="#4F46E5" stroke-width="1.6" marker-end="url(#maliyet-ok-m)"/>
  </g>
</svg>
---
1. **İsteğin iki parçası:** Prompt'un başında her istekte aynı kalan sabit bölüm (sistem promptu, kurallar), sonunda her istekte değişen soru durur.
2. **Önbellek isabeti (cache hit):** Sabit bölüm bir önceki istekle birebir aynıysa sağlayıcı onu önbellekten çok daha ucuz ve hızlı işler. Bu cevap önbelleği değildir; aynı soruya aynı cevabı garanti etmez.
3. **Önbellek tutmaz (cache miss):** Prompt'un başına tarih/saat ya da kullanıcı adı konursa sabit bölüm her istekte değişir. Tek bir karakter farkı yeter; bölüm her seferinde normal fiyatla işlenir.
4. **Önce ucuz model:** Kademelemede iş önce ucuz ve hızlı modele gider.
5. **Eşik:** Yükseltme kararı ölçülebilir bir eşiğe bağlıdır: model "emin değilim" dedi, doğrulama başarısız oldu ya da girdi çok uzun. Eşik yoksa pratikte her istek büyük modele çıkar.
6. **Eşik aşılmadı:** Ucuz modelin sonucu yeterliyse cevap doğrudan döner; kolay iş ucuz ve hızlı biter.
7. **Eşik aşıldı:** Yalnız sonucu yetersiz ya da riskli işler güçlü (pahalı) modele yükselir. Bu projede eşik yok: model işin türüne göre baştan seçilir (ADR-0003).
```

Maliyeti düşürmenin sırası da bir merdivendir: (1) **daha az token gönder**: prompt'u kısalt, gereksiz belgeyi ekleme, geçmişi sınırla; (2) **tekrar edeni önbelleğe al**; (3) **kolay işleri ucuz modele indir**; (4) **acelesi olmayanı toplu işlemeye ver**. Kaliteyi bozmadan en çok kazandıran neredeyse hep birincisidir, çünkü şişmiş bağlam hem maliyeti artırır hem doğruluğu düşürür.

"Her isteğe en pahalı model" bir anti-pattern'dir (yaygın ama kötü bir uygulama): gereksiz maliyet, gereksiz gecikme ve (kimsenin beklemediği biçimde) bazen daha kötü kullanıcı deneyimi getirir, çünkü kullanıcı yavaş mükemmel cevap yerine hızlı yeterli cevabı tercih eder.

### Somut örnek
Bu projede kademelemenin en basit hâli kurulu: model işin türüne göre baştan seçilir, eşikle büyük modele yükseltme yoktur (ADR-0003). Uzun sokratik sohbet güçlü modelde, kısa yardımcı işler (quiz üretimi, kitap notu işleme ve öğrenci hafızasını güncelleme; ilk ikisi yalnız yerel modda, hafıza güncellemesi sitede de ziyaretçinin kendi anahtarıyla çalışır) hızlı modelde çalışır. RAG tarafında (yerel moddaki kitap notları) da aynı disiplin var: aramadan dönen bloklar doğrudan prompt'a eklenmez, `BaglamKirpici` ile ~6000 karakterlik bir sınıra kırpılır. Bu tek satırlık kural hem token faturasını sabitler hem de bağlam penceresinin dolup asıl talimatı dışarı itmesini engeller. Prompt'ların `prompts/` altında sabit dosyalar hâlinde durması ise önbelleğe uygun bir sıralamadır: değişmeyen kısım hep aynı yerde ve hep başta. Uygun olmak, açık olmak demek değildir: bu proje prompt önbelleğini bugün açmıyor; açılırsa sıralama hazırdır.

### Sık yapılan hata
- **Tek çağrının fiyatına bakıp rahatlamak.** Maliyeti günlük istek sayısıyla çarpıp **aylık** olarak yaz; karar orada değişir.
- **Çıktı token'ını unutmak.** "Ayrıntılı açıkla" diyen bir prompt, faturanın pahalı yarısını büyütür. Uzunluk sınırı koy.
- **Sohbet geçmişini sınırsız göndermek.** Her turda geçmişin tamamı yeniden ödenir; özetleyerek taşı.
- **Önbelleği bozan değişkenler.** Prompt'un başına tarih/saat ya da kullanıcı adı koyarsan sabit bölüm her istekte değişir ve önbellek hiç tutmaz.
- **Kademelemeyi eşiksiz kurmak.** "Gerekirse büyük modele çık" kuralı ölçülebilir bir eşiğe bağlanmazsa, pratikte her istek büyük modele çıkar.
- **Maliyeti, kaliteyi ölçmeden düşürmek.** Ucuz modele inerken altın kümeni (dünkü ders) koşturmazsan, tasarrufun kaliteye ne kadar mal olduğunu bilemezsin.

### Görevlere geçmeden önce
Görevde bir iş akışı seç ve adımlarını tek tek yaz. Her adım için üç soru sor: bu adım **kullanıcıyı bekletiyor mu**, çıktısı **başka bir adım tarafından mı** tüketiliyor ve yanlış olursa **fark edilir mi**? Kullanıcıyı bekletmeyen, çıktısı makineye giden ve hatası sonraki adımda yakalanan adımlar, ucuz modele inmek için en güvenli adaylardır.

**Derinleşmek istersen:** "Bu haftanın kaynakları" kutusundaki **Canlıda LLM** metninin §1 "Gecikmenin anatomisi: TTFT, TPOT, uçtan uca", §2 "Goodput: SLO'yu birden çok kısıtla yazmak" ve §3 "Yük testi: tek prompt'u tekrarlama tuzağı" bölümleri, bugünkü "gecikmenin iki yüzü"nü ölçülebilir hâle getirir: ilk kelimenin gelme süresi TTFT (time to first token), sonraki her kelimenin süresi TPOT (time per output token) olur. Hangisi baskınsa, neye müdahale edeceğini (prompt'u kırpmak mı, çıktıyı sınırlamak mı) o belirler. §3 ise bugünkü önbelleğin yük testinde nasıl yanılttığını anlatır: aynı prompt'u tekrarlayan bir test, önbellek isabeti yüzünden kapasiteyi olduğundan yüksek gösterir. Görev için şart değil; bugünkü kavramların canlıdaki karşılığını merak edersen oku.

## Görevler
- [ ] İlgili bölümü oku
- [ ] Bir AI iş akışında kademeleme fırsatı bul: hangi adım ucuz modele inebilir?
  > Akış: 1) iade mesajını sınıflandır, 2) politikada ara, 3) yanıt taslağı yaz, 4) temsilci onaylar.
  > Sınıflandırma: kullanıcıyı bekletmiyor, çıktısı makineye gidiyor, yanlışsa taslak adımında fark ediliyor; ucuz modele iner.
  > Yanıt taslağı: müşteriye gidiyor, hatası pahalı; güçlü modelde kalır.
  > Eşik: ucuz model listede olmayan bir kategori döndürürse ya da emin olmadığını söylerse istek güçlü modele yükselir.
  > İndirmeden önce altın kümeyi iki modelde de koşturup kalite kaybını ölçeceğim.
