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

Aynı katman kuralını bir değişikliğin başından sonuna adım adım izle: guide ne zaman devreye giriyor, sensor ne zaman?

```sahne
baslik: Guide işten önce, sensor işten sonra: bir değişikliğin yolculuğu
onek: kilavuz
---
<svg viewBox="0 0 640 304" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Guide ve sensor: ajan işten önce AGENTS.md'yi okur, kodu yazar, işten sonra ./mvnw verify çalışır, kırmızı sonuç ajana geri döner, ajan düzeltir, yeşil sonuçla değişiklik ana koda birleşir; tekrar eden hata için yeni sensor eklenir">
  <defs>
    <marker id="kilavuz-ok" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#5D7789"/></marker>
    <marker id="kilavuz-ok-m" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#186399"/></marker>
    <marker id="kilavuz-ok-k" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#BE4433"/></marker>
    <marker id="kilavuz-ok-y" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#25804C"/></marker>
  </defs>
  <text x="320" y="24" text-anchor="middle" font-size="13" font-weight="700" fill="#1C3247" font-family="system-ui">Guide işten önce, sensor işten sonra</text>

  <rect x="236" y="70" width="140" height="48" rx="9" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.5"/>
  <text x="306" y="91" text-anchor="middle" font-size="11" font-weight="700" fill="#4F46E5" font-family="system-ui">Ajan</text>
  <text x="306" y="107" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">işi yapan</text>

  <g id="kilavuz-adim-1">
    <rect x="241" y="38" width="130" height="22" rx="11" fill="#FFFFFF" stroke="#4F46E5" stroke-width="1.2" stroke-dasharray="4 3"/>
    <text x="306" y="53" text-anchor="middle" font-size="9.5" fill="#4F46E5" font-family="system-ui">görev: yeni özellik</text>
  </g>

  <g id="kilavuz-adim-2">
    <rect x="16" y="70" width="150" height="110" rx="9" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
    <text x="91" y="92" text-anchor="middle" font-size="11" font-weight="700" fill="#186399" font-family="system-ui">Guide</text>
    <text x="91" y="107" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">ileri besleme</text>
    <text x="91" y="130" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="ui-monospace, monospace">AGENTS.md</text>
    <text x="91" y="146" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="ui-monospace, monospace">ARCHITECTURE.md</text>
    <text x="91" y="170" text-anchor="middle" font-size="9" font-style="italic" fill="#5D7789" font-family="system-ui">metin: atlanabilir</text>
    <line x1="168" y1="94" x2="232" y2="94" stroke="#186399" stroke-width="1.6" marker-end="url(#kilavuz-ok-m)"/>
    <text x="200" y="86" text-anchor="middle" font-size="9" font-weight="700" fill="#186399" font-family="system-ui">işten ÖNCE</text>
  </g>

  <g id="kilavuz-adim-3">
    <line x1="306" y1="120" x2="306" y2="146" stroke="#5D7789" stroke-width="1.6" marker-end="url(#kilavuz-ok)"/>
    <rect x="236" y="150" width="140" height="48" rx="8" fill="#FFFFFF" stroke="#1C3247" stroke-width="1.5"/>
    <text x="306" y="170" text-anchor="middle" font-size="10.5" font-weight="700" fill="#1C3247" font-family="system-ui">Değişiklik</text>
    <text x="306" y="187" text-anchor="middle" font-size="9.5" fill="#BE4433" font-family="system-ui">web → repo doğrudan</text>
  </g>

  <g id="kilavuz-adim-4">
    <rect x="466" y="70" width="158" height="110" rx="9" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.5"/>
    <text x="545" y="92" text-anchor="middle" font-size="11" font-weight="700" fill="#A86300" font-family="system-ui">Sensor</text>
    <text x="545" y="107" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">geri besleme</text>
    <text x="545" y="130" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="ui-monospace, monospace">./mvnw verify</text>
    <text x="545" y="146" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="ui-monospace, monospace">MimariTestleri</text>
    <text x="545" y="170" text-anchor="middle" font-size="9" font-style="italic" fill="#5D7789" font-family="system-ui">kod: atlanamaz</text>
    <line x1="378" y1="174" x2="462" y2="174" stroke="#5D7789" stroke-width="1.6" marker-end="url(#kilavuz-ok)"/>
    <text x="420" y="166" text-anchor="middle" font-size="9" font-weight="700" fill="#A86300" font-family="system-ui">işten SONRA</text>
  </g>

  <g id="kilavuz-adim-5">
    <rect x="556" y="188" width="68" height="22" rx="11" fill="#FBE9E6" stroke="#BE4433" stroke-width="1.5"/>
    <text x="590" y="203" text-anchor="middle" font-size="10" font-weight="700" fill="#BE4433" font-family="system-ui">KIRMIZI</text>
    <path d="M520,182 L520,230 L206,230 L206,104 L232,104" fill="none" stroke="#BE4433" stroke-width="1.6" marker-end="url(#kilavuz-ok-k)"/>
    <text x="363" y="246" text-anchor="middle" font-size="9.5" fill="#BE4433" font-family="system-ui">hata çıktısı ajana döner</text>
  </g>

  <g id="kilavuz-adim-6">
    <text x="306" y="216" text-anchor="middle" font-size="9.5" fill="#25804C" font-family="system-ui">düzeltme: web → service → repo</text>
    <rect x="556" y="216" width="68" height="22" rx="11" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
    <text x="590" y="231" text-anchor="middle" font-size="10" font-weight="700" fill="#25804C" font-family="system-ui">YEŞİL</text>
    <line x1="590" y1="240" x2="590" y2="252" stroke="#25804C" stroke-width="1.6" marker-end="url(#kilavuz-ok-y)"/>
    <rect x="446" y="256" width="178" height="38" rx="8" fill="#1C3247"/>
    <text x="535" y="272" text-anchor="middle" font-size="10.5" font-weight="700" fill="#FFFFFF" font-family="system-ui">Ana koda birleşir</text>
    <text x="535" y="286" text-anchor="middle" font-size="9" fill="#EAF1F7" font-family="system-ui">CI kapısı açık</text>
  </g>

  <g id="kilavuz-adim-7">
    <rect x="16" y="258" width="400" height="34" rx="8" fill="#FFFFFF" stroke="#C77A17" stroke-width="1.5" stroke-dasharray="5 4"/>
    <text x="216" y="279" text-anchor="middle" font-size="10" font-weight="700" fill="#A86300" font-family="system-ui">Hata tekrar ediyorsa: yeni cümle değil, yeni sensor</text>
  </g>
</svg>
---
1. **Görev gelir:** Ajan bu depoda yeni bir özellik yazacak. Uyması gereken kurallardan biri katman yönü: web katmanı repo'ya doğrudan erişemez.
2. **Guide, işten önce:** Ajan başlamadan `AGENTS.md`'yi ve `ARCHITECTURE.md`'yi okur; katman kuralı orada bir cümledir. Metin olduğu için ajan ona uyabilir de, atlayabilir de.
3. **İş yapılır:** Ajan kodu yazar. Uzun çalışmanın ortasında o cümleyi atlar ve web sınıfından repo'yu doğrudan çağırır. Yalnız guide olsaydı kimse fark etmezdi.
4. **Sensor, işten sonra:** `./mvnw verify` çalışır: derleyici, birim testleri ve ArchUnit `MimariTestleri`. Bunlar kod olduğu için ajan atlayamaz.
5. **Geri besleme:** `katman_kurali` testi kırmızı döner. Hata çıktısı ajana geri gider: hangi kuralın çiğnendiğini artık test söylüyor.
6. **Düzelt ve yeniden ölç:** Ajan çağrıyı service üzerinden geçirir, `./mvnw verify` yeşil döner. CI kapısı açılır ve değişiklik ana koda birleştirilebilir.
7. **Tekrar eden hata:** Aynı hata yeniden çıkıyorsa çözüm `AGENTS.md`'ye bir cümle daha eklemek değil, onu yakalayan yeni bir sensor kurmaktır.
```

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
