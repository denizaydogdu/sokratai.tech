---
baslik: "Harness Bakımı: Ölç, Tek Kesinti Yap, Doğrula"
yazar: "AI Öğretmen çalışma metni: açık kaynak Harness Doctor aracının belgelerinden ve deney raporundan yola çıkan özgün özet"
tarih: "2026-12-10"
url: "https://github.com/demirelo/harness-doctor"
dil: "Türkçe kavram özeti (diyagramlı)"
etiketler: 1,8
---

### Bu metin ne anlatıyor?
Hafta 1'in son halkası "yük taşımayan parça sökülür" der. Bu metin o cümlenin pratik tarafını anlatıyor:
bir harness (koşum takımı) parçasının yük taşıyıp taşımadığını **nasıl bilirsin**, sökerken neyi bozmazsın
ve söktükten sonra gerçekten bir şeyin iyileştiğini nasıl kanıtlarsın? Vaka olarak küçük, açık kaynak bir
ölçüm aracını kullanıyoruz: Harness Doctor. Araç yalnız bir örnek; asıl konu aracın arkasındaki disiplin:
**ölç → teşhis et → tek ve geri alınabilir bir kesinti yap → doğrula.** Metnin en öğretici kısmı, aracın
yazarının yayımladığı bir deney: hiçbir şey değiştirilmediği hâlde bazı ölçümler bir haftadan ötekine
belirgin biçimde oynuyor. "Ayarı değiştirdim, düzeldi" demeden önce neden durman gerektiğini o deney gösterir.

### Bu metinde geçen temel terimler
- **Harness (koşum takımı):** ajanın etrafına kurduğun ortamın tamamı: kural dosyaları, skill'ler, hook'lar,
  MCP sunucuları, pluginler. Ayrıntı: [`harness-mekanigi.md`](harness-mekanigi.md).
- **Açılış bağlamı (cold start):** yeni bir oturumun ilk turunda, sen daha tek kelime yazmadan modelin önüne
  konan metin. Sistem talimatı, kural dosyaları, skill açıklamaları ve araç tanımları buradadır.
- **Eklemeci eğilim (additive bias):** bir şeyi eklemenin kolay, çıkarmanın zor gelmesi. Harness'a giren
  parça, artık işe yaramasa bile kalır.
- **Kesinti (cut):** harness'tan tek bir parçayı çıkarmak ya da kapatmak. Bu metinde kesinti her zaman
  **geri alınabilir** olmalı: silinmez, yedeklenip kenara konur.
- **Sürtünme (friction):** ajanın işini değil, harness'ın kendisinin çıkardığı engeller. Örnek: bir hook'un
  zararsız bir komutu yanlışlıkla engellemesi.
- **A/A karşılaştırması:** iki dönemi, arada **hiçbir değişiklik yapmadan** karşılaştırmak. Amacı
  gürültünün (rastgele dalgalanmanın) ne kadar büyük olduğunu görmektir.

## Neden bu özet
Programda harness'ın ne olduğunu anlatan metinler var ([`harness-mekanigi.md`](harness-mekanigi.md),
[`harness-karsilastirma.md`](harness-karsilastirma.md)), bir parçanın neden sökülmesi gerektiğini anlatan
ilke de var ([`hafta01-harness-temelleri.md`](hafta01-harness-temelleri.md) §5). Eksik olan, ikisinin
arasındaki köprü: **elindeki kurulumu ölçüp kanıtla budamak.** Bu boşluk gerçek, çünkü harness'lar
genellikle büyür ama kendiliğinden küçülmez. Her yeni skill, her yeni MCP sunucusu bir sorunu çözmek için
eklenir. Sorun gider, parça kalır. Bir gün yeni bir oturum açarsın ve model, sen ilk cümleni yazmadan
on binlerce token okumuş olur.

Seçtiğimiz araç bu döngüyü küçük ve okunur biçimde uyguluyor: yalnız Python standart kütüphanesiyle
yazılmış, internete bağlanmıyor, varsayılan olarak hiçbir dosyaya yazmıyor ve hiçbir ayarı kendisi
değiştirmiyor. Claude Code, Codex ve Antigravity'nin yerel oturum kayıtlarını okuyup sayılar çıkarıyor.
Aracı kurman gerekmiyor; metindeki yöntem her harness'ta elle de uygulanabilir.

---

## Türkçe çalışma metni

### 1. Sorun: harness kendiliğinden şişer
Bir yazılım projesinde kullanılmayan bağımlılık (dependency) en azından derleme süresinde ya da güvenlik
taramasında görünür. Harness parçaları böyle görünmez. Kullanılmayan bir skill hata vermez; yalnız açıklaması
her oturumun başında bağlama girer. Hiç çağrılmayan bir MCP sunucusu da araç tanımlarını her seferinde modele
gösterir. Hiçbir şeyi engellemeyen bir hook her tur çalışıp gecikme (latency) ekler.

Aracın yazarı bu birikmeyi **eklemeci eğilim** diye adlandırıyor ve sonuçlarını üç başlıkta topluyor:

- **Açılış bağlamı balonlaşır:** her yeni oturum daha pahalı başlar.
- **Önbellek (cache) zorlanır:** bağlam büyüdükçe her turda okunan önbellek de büyür. Önbellekten okunan
  token ucuzdur ama bedava değildir ve bağlam penceresinde yer kaplar.
- **Kabuk koruyucuları işi yavaşlatır:** hook'lar ve izin kuralları arttıkça, ajanın sıradan bir komutu
  takılır ya da bekler.

Gündelik bir benzetme: mutfak tezgâhı. Her yeni alet bir işi kolaylaştırmak için gelir. Bir yıl sonra tezgâhta
yemek yapacak yer kalmaz, ama hangi aletin gerçekten kullanıldığını kimse bilmez. Çözüm "her şeyi at" değildir.
Çözüm bir hafta boyunca neye dokunduğunu not etmek, sonra dokunmadığını dolaba kaldırmaktır. Bu metindeki
yöntem tam olarak budur.

### 2. Döngü: ölç, teşhis et, tek kesinti, doğrula
Yöntem dört adımlık bir döngüdür. Sırayı atlamak, döngünün asıl değerini yok eder.

1. **Ölç:** Önce bugünkü durumu sayıyla yaz. Ortalama ve p95 bağlam boyutu (en ağır yüzde 5'lik dilimin
   sınırı), açılış bağlamı, araç hata oranı, hook gecikmesi. Bu ölçüm senin taban çizginin (baseline) olur.
2. **Teşhis et:** Sayıları bir eşikle karşılaştır ve şüpheli parçaları listele: yedi günde hiç çağrılmamış
   bir MCP sunucusu, çağrılmayan skill'ler, hiç engellemeyen bir hook, uzun bir kural dosyası.
3. **Tek kesinti:** Listeden **bir** parça seç ve onu geri alınabilir biçimde çıkar. Aynı anda iki şey
   değiştirirsen, sonuç iyi de olsa kötü de olsa hangisinin etkisi olduğunu bilemezsin.
4. **Doğrula:** Değişikliği yaptığın günü not et. Önceki ve sonraki yedi günü karşılaştır. Seçtiğin tek ölçüm
   (birincil metrik) gerçekten değişti mi, yoksa değişim olağan dalgalanmanın içinde mi kaldı?

Döngü kapanınca yeni bir taban çizgisi oluşur ve bir sonraki kesintiye geçilir.

```svg
<svg viewBox="0 0 660 330" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Harness bakım döngüsü dört adımdır: ölç, teşhis et, tek ve geri alınabilir kesinti yap, doğrula. Doğrulamadan sonra yeni taban çizgisiyle döngü yeniden başlar. Soldan eklemeci eğilim harness'a sürekli yeni parça ekler; döngü bu birikmeyi kanıtla budar. Kesinti silmek değil, yedekleyip kenara koymaktır">
  <defs>
    <marker id="hb1-ok" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#186399"/></marker>
    <marker id="hb1-okk" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#B3402F"/></marker>
  </defs>
  <text x="330" y="24" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">Harness bakım döngüsü: kanıtla buda</text>

  <rect x="20" y="120" width="130" height="90" rx="12" fill="#FBF0DE" stroke="#B3402F" stroke-width="1.5"/>
  <text x="85" y="144" text-anchor="middle" font-size="12" font-weight="700" fill="#B3402F" font-family="system-ui">Eklemeci eğilim</text>
  <text x="85" y="164" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">yeni skill, hook,</text>
  <text x="85" y="180" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">MCP, kural...</text>
  <text x="85" y="198" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">eklenir, sökülmez</text>
  <line x1="150" y1="165" x2="196" y2="165" stroke="#B3402F" stroke-width="1.6" marker-end="url(#hb1-okk)"/>

  <rect x="290" y="48" width="170" height="60" rx="12" fill="#EAF1F7" stroke="#186399" stroke-width="1.8"/>
  <text x="375" y="72" text-anchor="middle" font-size="13" font-weight="700" fill="#186399" font-family="system-ui">1. Ölç</text>
  <text x="375" y="92" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">bağlam, hata, gecikme</text>

  <rect x="480" y="135" width="165" height="60" rx="12" fill="#EAF1F7" stroke="#186399" stroke-width="1.8"/>
  <text x="562" y="159" text-anchor="middle" font-size="13" font-weight="700" fill="#186399" font-family="system-ui">2. Teşhis et</text>
  <text x="562" y="179" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">eşik aşan, kullanılmayan</text>

  <rect x="290" y="222" width="170" height="60" rx="12" fill="#E9F4EE" stroke="#25804C" stroke-width="1.8"/>
  <text x="375" y="246" text-anchor="middle" font-size="13" font-weight="700" fill="#25804C" font-family="system-ui">3. TEK kesinti</text>
  <text x="375" y="266" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">yedekle, kenara koy, silme</text>

  <rect x="200" y="135" width="150" height="60" rx="12" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.8"/>
  <text x="275" y="159" text-anchor="middle" font-size="13" font-weight="700" fill="#4F46E5" font-family="system-ui">4. Doğrula</text>
  <text x="275" y="179" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">7 gün önce / 7 gün sonra</text>

  <line x1="460" y1="90" x2="530" y2="132" stroke="#186399" stroke-width="1.6" marker-end="url(#hb1-ok)"/>
  <line x1="530" y1="195" x2="462" y2="240" stroke="#186399" stroke-width="1.6" marker-end="url(#hb1-ok)"/>
  <line x1="300" y1="240" x2="275" y2="198" stroke="#186399" stroke-width="1.6" marker-end="url(#hb1-ok)"/>
  <line x1="275" y1="135" x2="300" y2="104" stroke="#186399" stroke-width="1.6" marker-end="url(#hb1-ok)"/>
  <text x="248" y="112" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">yeni taban</text>

  <rect x="20" y="294" width="620" height="28" rx="8" fill="#F2F6F9" stroke="#5D7789" stroke-width="1.2"/>
  <text x="330" y="313" text-anchor="middle" font-size="11" font-weight="700" fill="#1C3247" font-family="system-ui">Aynı anda iki şey değiştirirsen, hangisinin işe yaradığını hiçbir ölçüm söyleyemez.</text>
</svg>
```

### 3. Ölç: hangi sayılar, neden ortalama değil oran?
Aracın topladığı ölçümlerin hepsi oturum kayıtlarından çıkar. Claude Code bu kayıtları `~/.claude/projects`
altında, Codex `~/.codex/sessions` altında tutar. Araç bu dosyaları yerelde okur; yazarının ifadesine göre
prompt, cevap ve komut metinlerini yazdırmaz, saklamaz, göndermez. Önemli ölçümler şunlar:

- **Açılış bağlamı:** ana oturumların ilk turundaki token sayısı. Alt ajanların (subagent) açılışları ayrı
  sayılır, çünkü onların bağlamı farklı kurulur. Sıkıştırma (compaction) sonrası devam eden oturumlar bu
  hesaba girmez; onlar "temiz başlangıç" değildir.
- **Ortalama ve p95 bağlam:** her turda modelin önündeki toplam token. Ortalama günlük yükü, p95 ise
  en ağır oturumları gösterir.
- **Araç başına önbellek okuması:** her tamamlanmış araç çağrısına düşen önbellek token'ı. Uzun yaşayan
  oturumların bedelini en iyi bu oran gösterir.
- **Zorlanan oturum oranı:** bağlam penceresinin ortalamada yüzde 65'ini ya da tepede yüzde 85'ini dolduran
  oturumların payı.
- **Hata sınıfları:** araç hataları üç kovaya ayrılır. Harness sürtünmesi (hook'un ya da izin kuralının
  engellemesi), ajan ya da ortam hatası (yanlış komut, eksik dosya) ve işin kendisinden ya da dış bir
  sistemden gelen hata (test gerçekten başarısız oldu, uzak servis cevap vermedi). Payda her zaman **tamamlanmış araç çağrısı** sayısıdır.

Bu son madde önemli bir alışkanlık öğretir: **ham toplam değil, oran.** Bir hafta iki kat fazla çalıştıysan
iki kat fazla hata görmen normaldir. "Hata sayısı arttı" cümlesi bir şey söylemez; "çağrı başına hata oranı
arttı" söyler. Aynı nedenle araç, bir değişikliğin etkisini "toplam token düştü" diye değil, "tur başına" ya
da "araç başına" oranlarla ölçmeni ister.

Bir tuzak daha var. Otomatik çalışan yardımcı betiklerini (örneğin `claude -p` ile çağrılan küçük işler)
oturum kaydı bırakmayacak şekilde ayarlarsan (`--no-session-persistence`), o işler ölçümden kaybolur. Oturum
sayısı düşer ama sen daha az iş yapmış olmazsın; yalnız artık o işi görmüyorsundur. Ölçüm aracının
göremediği yerde "iyileşme" görmek, en sık yapılan okuma hatasıdır.

### 4. Teşhis et: altı aday kesinti ve her birinin uyarısı
Araç yedi günlük bir taramada kanıt bulursa aşağıdaki altı türden kesinti önerir. Her öneri bir **aday**dır,
karar değildir. Araç hiçbir ayarı kendisi değiştirmez. Her satırdaki uyarı, kesintiyi yapmadan önce
bakman gereken yeri söyler.

| Aday kesinti | Ne zaman önerilir | Kesmeden önce bak | Sonra hangi ölçüme bakılır |
|---|---|---|---|
| Kullanılmayan MCP sunucusu | 7 gün boyunca ona atfedilen hiç çağrı yok | Sıfır kullanım yalnız o pencereyi anlatır; sunucunun bağlam maliyetini ve ileride gerekip gerekmeyeceğini söylemez | açılış bağlamı |
| Kullanılmayan skill'ler | 7 günde 10 ya da daha fazla skill hiç çağrılmamış, ya da ilk turda 50'den fazla skill listeleniyor | Skill nereden geliyor: kişisel klasör mü, plugin mi, ortak klasör mü? | açılış bağlamı |
| Hook birleştirme | 4 ya da daha fazla hook komutu var | Yalnız aynı olayı ve aynı eşleşmeyi (matcher) paylaşanlar birleşir; dosya okuma (`Read`) aracına hook bağlanmamalı | hook gecikmesi (p50) |
| Sessiz Stop hook'u | 7 günde 100'den fazla çalışmış, bir kez bile engellememiş | Hiç engellemeyen bir hook yine de bağlama metin ekliyor ya da kayıt yazıyor olabilir | hook gecikmesi (p50) |
| Uzun kural dosyası | `CLAUDE.md` / `AGENTS.md` 100 satırı aşıyor | Nadiren gereken notlar ayrı dosyaya taşınır; o notu gereken turda onu okumak yine token harcar | açılış bağlamı |
| Çok uzamış oturum | En büyük oturum kayıtlarının toplamı 200 MB'ı aşıyor | Biten iş yeni bir oturuma kısa bir devir notuyla (handoff) taşınır; eski oturum silinmez | araç başına önbellek, p95 bağlam |

İki kural tablonun her satırı için geçerlidir:

- **Pencere yedi günden kısaysa** sessiz bir MCP sunucusu "kullanılmıyor" sayılmaz. Bir hafta içinde yalnız
  cuma günleri kullandığın bir araç, üç günlük taramada ölü görünür.
- **Silme yok, kenara koyma var.** Kullanılmayan bir skill klasörü, harness'ın arama yaptığı hiçbir yolun
  altında olmayan özel bir arşiv klasörüne taşınır ve yanına neyin nereden geldiğini yazan bir geri yükleme
  dosyası (`MANIFEST.json`) konur. Ayar dosyası değişmeden önce yedeklenir. Geri almak bir taşıma işlemidir.

### 5. Açılış bağlamı neden açıklanamaz kalır?
Yazar kendi makinesinde 24 saatlik bir tarama yapıp sonuçlarını yayımlamış. Bu deney, ölçmenin neden kural
dosyasını kısaltmaktan daha önce geldiğini çok iyi gösteriyor.

Claude Code'da ana oturumlar ortalama **67.796 token** ile açılıyor. Aracın varsayılan eşiği 45.000. Araç,
kullanıcının kendi yazdığı dosyaları saymış:

- kural dosyaları: yaklaşık 1.701 token,
- kişisel skill açıklamaları: yaklaşık 2.681 token,
- ortak klasördeki skill açıklamaları: yaklaşık 3.845 token.

Toplam yaklaşık 8.200 token, yani açılış bağlamının yalnız **yüzde 12'si.** Kalan yüzde 88'in nereden
geldiğini bu sayım açıklamıyor. Adaylar araç tanımları (tool schemas), MCP sunucularının şemaları,
pluginler ve proje düzeyindeki ayarlar. Araç bu durumda dürüst bir şey yapıyor: kullanıcı dosyaları açılış
bağlamının dörtte birinden azını açıklıyorsa, kural dosyasını kısaltmayı değil, **kural dosyası dışındaki
kaynaklara bakmayı** öneriyor.

Ders şu: bir kural dosyası 100 satırı aştı diye onu kısaltmak, sezgiyle doğru görünür. Ama bağlamın büyük
kısmı başka yerden geliyorsa, o kısaltma ölçülebilir bir fark yaratmaz. Önce payları ölçersin, sonra en büyük
pay üzerinde çalışırsın.

```svg
<svg viewBox="0 0 660 270" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Claude Code ana oturumunun ortalama açılış bağlamı 67.796 token. Kullanıcının yazdığı dosyalar bunun yalnız yüzde 12'sini açıklıyor: kural dosyaları yaklaşık 1.701, kişisel skill açıklamaları yaklaşık 2.681, ortak skill açıklamaları yaklaşık 3.845 token. Kalan yüzde 88 bu sayımla açıklanamıyor; adaylar araç tanımları, MCP şemaları, pluginler ve proje ayarları. Eşik 45.000 token">
  <defs>
    <marker id="hb2-ok" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#5D7789"/></marker>
  </defs>
  <text x="330" y="24" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">Açılış bağlamı: 67.796 token nereden geliyor?</text>
  <text x="330" y="44" text-anchor="middle" font-size="10.5" fill="#5D7789" font-family="system-ui">yazarın 24 saatlik taraması, Claude Code ana oturumları (ortalama)</text>

  <rect x="40" y="90" width="14" height="44" fill="#B3402F"/>
  <rect x="54" y="90" width="22" height="44" fill="#D9822B"/>
  <rect x="76" y="90" width="32" height="44" fill="#25804C"/>
  <rect x="108" y="90" width="492" height="44" fill="#E3E8EE" stroke="#5D7789" stroke-width="1.2"/>
  <text x="250" y="111" text-anchor="middle" font-size="12" font-weight="700" fill="#1C3247" font-family="system-ui">yüzde 88: bu sayımla açıklanamayan kısım</text>
  <text x="250" y="127" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">araç tanımları, MCP şemaları, pluginler, proje ayarları</text>

  <line x1="412" y1="78" x2="412" y2="146" stroke="#4F46E5" stroke-width="1.8" stroke-dasharray="5 4"/>
  <text x="412" y="72" text-anchor="middle" font-size="10" font-weight="700" fill="#4F46E5" font-family="system-ui">eşik 45.000</text>

  <line x1="47" y1="134" x2="60" y2="176" stroke="#5D7789" stroke-width="1.2" marker-end="url(#hb2-ok)"/>
  <line x1="65" y1="134" x2="200" y2="176" stroke="#5D7789" stroke-width="1.2" marker-end="url(#hb2-ok)"/>
  <line x1="92" y1="134" x2="345" y2="176" stroke="#5D7789" stroke-width="1.2" marker-end="url(#hb2-ok)"/>

  <rect x="20" y="180" width="130" height="40" rx="8" fill="#FBF0DE" stroke="#B3402F" stroke-width="1.3"/>
  <text x="85" y="198" text-anchor="middle" font-size="10.5" font-weight="700" fill="#B3402F" font-family="system-ui">kural dosyaları</text>
  <text x="85" y="213" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">~1.701 token</text>

  <rect x="160" y="180" width="150" height="40" rx="8" fill="#FDF3E7" stroke="#D9822B" stroke-width="1.3"/>
  <text x="235" y="198" text-anchor="middle" font-size="10.5" font-weight="700" fill="#D9822B" font-family="system-ui">kişisel skill'ler</text>
  <text x="235" y="213" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">~2.681 token</text>

  <rect x="320" y="180" width="150" height="40" rx="8" fill="#E9F4EE" stroke="#25804C" stroke-width="1.3"/>
  <text x="395" y="198" text-anchor="middle" font-size="10.5" font-weight="700" fill="#25804C" font-family="system-ui">ortak skill'ler</text>
  <text x="395" y="213" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">~3.845 token</text>

  <rect x="480" y="180" width="160" height="40" rx="8" fill="#F2F6F9" stroke="#5D7789" stroke-width="1.3"/>
  <text x="560" y="198" text-anchor="middle" font-size="10.5" font-weight="700" fill="#1C3247" font-family="system-ui">üçü birlikte</text>
  <text x="560" y="213" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">~8.200 token = yüzde 12</text>

  <rect x="20" y="234" width="620" height="28" rx="8" fill="#EAF1F7" stroke="#186399" stroke-width="1.2"/>
  <text x="330" y="253" text-anchor="middle" font-size="11" font-weight="700" fill="#186399" font-family="system-ui">Önce payları ölç, sonra en büyük paya odaklan: kural dosyası burada küçük bir pay.</text>
</svg>
```

### 6. Tek kesinti: neden yalnız bir tane, nasıl geri alınır?
"Tek kesinti" kuralı sabırsızlığa ters gelir. Altı aday bulduysan altısını birden halletmek istersin. Bunu
yapmamanın iki nedeni var:

- **Nedensellik:** Altı değişikliği aynı gün yapıp bir hafta sonra açılış bağlamının düştüğünü görürsen,
  düşüşün hangi değişiklikten geldiğini bilemezsin. Bir şey de bozulursa, hangisini geri alacağını da
  bilemezsin.
- **Gizli bağımlılık:** Hiç çağrılmayan bir hook, başka bir şeyin dayandığı bir kayıt dosyası yazıyor olabilir.
  Yedi gün hiç kullanılmamış bir MCP sunucusu, ayda bir yapılan bir iş için orada olabilir. Tek değişiklikte
  bozulan şey hemen fark edilir; altı değişiklikte kaybolur.

Kesintiden önce üç soru sorulur: **bu parça kimin** (sen mi ekledin, bir plugin mi getirdi), **ona ne dayanıyor**
(başka bir skill, betik ya da ekip arkadaşı) ve **nasıl geri alınır** (yedek nerede, hangi komutla geri
konur). Bu üç sorunun cevabı yoksa kesinti yapılmaz.

Kesintiden sonra da iki kontrol yapılır. Birincisi, etkilenen yeteneği hemen dene: skill'i çağır, hook'u
tetikle, yardımcı betiği çalıştır. İkincisi, yeni bir oturum açıp ilk turu ölç (açılış bağlamı testi).
Bu iki kontrol "hiçbir şey bozulmadı mı?" sorusunu cevaplar. "Bir şey iyileşti mi?" sorusunu ise yalnız
bir sonraki bölümdeki karşılaştırma cevaplar.

### 7. Doğrula: gürültü bandı ve A/A deneyi
Değişikliği yaptığın günden önceki yedi gün ile sonraki yedi günü karşılaştırmak kolay görünür. Zorluk,
iki haftanın zaten birbirinden farklı olmasıdır: bir hafta daha çok kod yazarsın, öbür hafta daha çok belge
okursun. Sayılar sırf bu yüzden oynar.

Yazar bunu göstermek için bir **A/A karşılaştırması** yapmış: 18-25 Kasım ve 25 Kasım-2 Aralık 2026
haftalarını, arada **hiçbir ayar değiştirmeden** karşılaştırmış. Sonuçlar:

- Genel sürtünme oranı yüzde 0,0218'den yüzde 0,0548'e çıkmış. Göreli olarak iki buçuk kattan fazla bir
  artış. Ama bu değer, önceki haftanın günlük dalgalanma bandının (yüzde 0 ile yüzde 0,0703 arası) içinde
  kalıyor. Hüküm: **gürültü.**
- Claude Code'da ortalama bağlam yaklaşık 354 bin token'dan 269 bine düşmüş; sonraki yedi günün dördünde
  bandın dışına çıkmış.
- Claude Code'da p95 araç gecikmesi yaklaşık 7,8 saniyeden 2,7 saniyeye düşmüş; yedi günün altısında bandın
  dışında.
- Codex'te ortanca araç gecikmesi 189,5 milisaniyeden 132,5 milisaniyeye düşmüş; yedi günün yedisinde bandın
  dışında.

Bu son üç değişim, hiçbir müdahale olmadan gerçekleşti. Aynı hafta bir skill'i kaldırmış olsaydın, "bağlamı
yüzde 24 azalttım" diye sevinebilirdin. Oysa düşüş iş yükünün değişmesinden geliyordu.

Araç bu yüzden "değişti" demek için üç koşulu **birlikte** arıyor:

1. **Yeterince büyük:** token ve gecikmede en az yüzde 10, oranlarda en az 2 puan (yüzde puanı) değişim.
2. **Bandın dışında:** yeni değer, önceki haftanın günlük dalgalanma bandını aşıyor.
3. **Çoğu gün tutarlı:** sonraki günlerin yarıdan fazlası bandın aynı kenarını geçiyor.

Veri azsa hüküm vermiyor: bir tarafta 20'den az gözlem varsa, önceki haftada 5'ten az, sonraki haftada 3'ten
az "dolu gün" varsa (dolu gün: en az 20 gözlemi olan tam bir UTC günü), sonuç "yetersiz veri" oluyor.

Bir ayrım daha: değişiklikten önce **tek bir birincil metrik** seçersin (örneğin açılış bağlamı). Araç yalnız
onun için "iyileşti" ya da "kötüleşti" der. Öteki satırlar keşif amaçlıdır; onlarda yalnız "oynadı" yazar.
Önceden seçilmemiş bir metrikte hareket görüp onu başarı diye okumak, A/A deneyinin gösterdiği tuzağın ta
kendisidir.

```svg
<svg viewBox="0 0 660 330" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="A/A deneyi: arada hiçbir değişiklik yokken genel sürtünme oranı yüzde 0,0218'den yüzde 0,0548'e çıktı, yani iki buçuk kattan fazla arttı. Ama iki değer de önceki haftanın günlük dalgalanma bandı içinde, yüzde 0 ile yüzde 0,0703 arasında. Hüküm gürültü. Değişim sayılması için üç koşul birlikte gerekir: yeterince büyük, bandın dışında ve günlerin çoğunda tutarlı">
  <text x="330" y="24" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">A/A deneyi: hiçbir şey değişmedi, oran iki buçuk kat arttı</text>

  <rect x="70" y="104" width="300" height="176" fill="#E9F4EE" stroke="#25804C" stroke-width="1" stroke-dasharray="4 3"/>
  <text x="220" y="98" text-anchor="middle" font-size="10" font-weight="700" fill="#25804C" font-family="system-ui">gürültü bandı: yüzde 0 ile 0,0703</text>

  <line x1="70" y1="60" x2="70" y2="280" stroke="#1C3247" stroke-width="1.2"/>
  <line x1="70" y1="280" x2="370" y2="280" stroke="#1C3247" stroke-width="1.2"/>
  <text x="62" y="284" text-anchor="end" font-size="9.5" fill="#5D7789" font-family="system-ui">0</text>
  <text x="62" y="108" text-anchor="end" font-size="9.5" fill="#5D7789" font-family="system-ui">0,07</text>
  <text x="62" y="84" text-anchor="end" font-size="9.5" fill="#5D7789" font-family="system-ui">0,08</text>
  <line x1="66" y1="80" x2="70" y2="80" stroke="#1C3247" stroke-width="1"/>

  <rect x="120" y="226" width="60" height="54" fill="#5D7789"/>
  <text x="150" y="219" text-anchor="middle" font-size="11" font-weight="700" fill="#1C3247" font-family="system-ui">0,0218</text>
  <text x="150" y="298" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">18-25 Kasım</text>

  <rect x="250" y="143" width="60" height="137" fill="#186399"/>
  <text x="280" y="136" text-anchor="middle" font-size="11" font-weight="700" fill="#1C3247" font-family="system-ui">0,0548</text>
  <text x="280" y="298" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">25 Kas.-2 Ara.</text>
  <text x="220" y="318" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">genel sürtünme oranı (yüzde), arada değişiklik YOK</text>

  <rect x="400" y="60" width="240" height="38" rx="8" fill="#FBF0DE" stroke="#B3402F" stroke-width="1.4"/>
  <text x="520" y="84" text-anchor="middle" font-size="12" font-weight="700" fill="#B3402F" font-family="system-ui">Hüküm: gürültü</text>

  <rect x="400" y="110" width="240" height="190" rx="10" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
  <text x="520" y="132" text-anchor="middle" font-size="11.5" font-weight="700" fill="#186399" font-family="system-ui">"Değişti" demek için üçü birden</text>
  <text x="414" y="160" font-size="10.5" font-weight="700" fill="#1C3247" font-family="system-ui">1. Yeterince büyük</text>
  <text x="414" y="176" font-size="9.5" fill="#5D7789" font-family="system-ui">token, gecikme: en az yüzde 10</text>
  <text x="414" y="190" font-size="9.5" fill="#5D7789" font-family="system-ui">oran: en az 2 yüzde puanı</text>
  <text x="414" y="216" font-size="10.5" font-weight="700" fill="#1C3247" font-family="system-ui">2. Bandın dışında</text>
  <text x="414" y="232" font-size="9.5" fill="#5D7789" font-family="system-ui">önceki haftanın günlük aralığını aşar</text>
  <text x="414" y="258" font-size="10.5" font-weight="700" fill="#1C3247" font-family="system-ui">3. Çoğu gün tutarlı</text>
  <text x="414" y="274" font-size="9.5" fill="#5D7789" font-family="system-ui">sonraki günlerin yarıdan fazlası</text>
  <text x="414" y="288" font-size="9.5" fill="#5D7789" font-family="system-ui">aynı kenarı geçer</text>
</svg>
```

### 8. Elle uygulamak: araç olmadan aynı disiplin
Aracı kurmak zorunda değilsin. Aynı döngüyü bir defter ve birkaç komutla da işletebilirsin:

1. **Envanter çıkar:** kaç kural dosyası, kaç skill, kaç hook, kaç MCP sunucusu, kaç plugin var? Bunları
   ayar dosyalarından say. Hangisini neden eklediğini hatırlıyor musun?
2. **Kullanımı not et:** bir hafta boyunca hangi skill'i, hangi MCP aracını gerçekten kullandığını yaz.
   Claude Code'da yeni bir oturumun ilk turunda bağlam kullanımını (`/context` komutu) not et.
3. **Bir aday seç:** en büyük payı tutan ve en az kullanılan parçayı. Yedekle, kenara koy, tarihi yaz.
4. **Etkilenen yeteneği dene, sonra bir hafta bekle:** aynı ölçümleri tekrar al. Değişim önceki haftanın
   günlük aralığının dışında mı?

Bu elle yöntemin zayıf yanı, gürültü bandını kendin hesaplamak zorunda olmandır. Güçlü yanı, aracın
göremediği şeyleri (örneğin bir hook'un ekip arkadaşının betiğine yazdığı kayıt) senin görebilmendir.

### 9. ⚠️ ZORUNLU ŞERH: eşikler sezgi, deney tek makine, cetvel de değişiyor
Bu metindeki sayıları ve eşikleri kural gibi öğrenme. Dört nedeni var:

- **Eşikler ölçüm değil, yazarın sezgisi.** "45.000 token açılış", "10 kullanılmayan skill", "100 satır",
  "200 MB" değerlerini araç kendisi "yerleşik referans sezgileri" (built-in reference heuristics) diye
  adlandırıyor. Bir araştırmadan gelmiyorlar. Araç da bunu biliyor: kendi kullanımına göre kişisel taban
  çizgisi çıkaran bir ayar modu (`--calibrate`) sunuyor. Doğru eşik senin iş yüküne bağlıdır.
- **Deney tek kişinin tek makinesi.** Bütün sayılar yazarın kendi kurulumundan, kendi iş yükünden geliyor.
  Karşılaştırma grubu yok, başka bir kullanıcıda tekrarlanmamış. Gösterdiği şey yöntemin mantığıdır,
  genel bir istatistik değildir.
- **Cetvel de değişiyor.** Aynı raporda, yazar Codex kayıtlarını sayan kodda bir hata düzeltince Codex tur
  sayısı 8.430'dan 6.552'ye, araç başına önbellek okuması yaklaşık 174 binden 129 bine inmiş. Hiçbir
  kullanım değişmedi; yalnız ölçen kod değişti. Araç bu yüzden ölçüm tanımlarına sürüm numarası veriyor ve
  farklı sürümle alınmış ölçümleri karşılaştırmayı reddediyor. Kendi ölçümünde de aynı soruyu sor:
  "sayı mı değişti, sayan mı?"
- **Araç çok yeni ve tek kişinin işi.** Bu metin yazılırken 0.2.2 sürümündeydi (7 Aralık 2026), deposu
  bir hafta önce (2 Aralık 2026) açılmıştı ve tek bir geliştiriciden çıkıyordu. MCP sunucularının şema boyutunu ölçmüyor; kendi
  deneyinde açılış bağlamının yalnız yüzde 12'sini açıklayabiliyor (§5). Ayrıca oturum kayıtlarını okuyor:
  kayıtları yazdırmadığı ve göndermediği yazarın beyanı. Ağ kodu içermemesi kaynak koddan doğrulanabilir;
  kendi makinende çalıştırmadan önce kodu okumak senin işindir.

Bu metinden alınacak şey araç değil, şu dört alışkanlıktır: ham toplam yerine oran, aynı anda tek değişiklik,
silmek yerine kenara koymak ve "değişti" demeden önce gürültü bandına bakmak.

### 10. Bu projedeki bağ
- **Kural dosyası:** Bu deponun `AGENTS.md` dosyası (Claude Code onu `CLAUDE.md` adıyla okur) kendini
  "içindekiler tablosu, ansiklopedi değil" diye tanımlar ve ayrıntıyı `docs/` altına gönderir. Bu metin
  yazılırken 119 satırdı, yani aracın 100 satırlık varsayılan eşiğini aşıyordu. Doğru soru "19 satır nasıl
  silinir?" değil, "hangi satır her oturumda gerekli, hangisi yalnız ilgili işte okunsa yeter?" sorusudur.
  [`hafta02-repo-bilgi-sistemi.md`](hafta02-repo-bilgi-sistemi.md) §7'deki "~100 satır bir ölçüm değil"
  şerhi burada da geçerlidir.
- **Sökülmeyen parça:** `MimariTestleri` (ArchUnit) ve `IcerikYazimKurallariTest` sensor'dür ve senin
  kararını korur. Bunlar açılış bağlamına girmez; çalışma maliyetleri derlemede ödenir. Bu metindeki
  budama yöntemi onlar için değil, bağlama giren guide parçaları için geçerlidir
  ([`hafta01-harness-temelleri.md`](hafta01-harness-temelleri.md) §5).
- **Maliyet:** Açılış bağlamındaki her token, her oturumda yeniden ödenir. Bu da
  [`finops-ai-tokenomics.md`](finops-ai-tokenomics.md)'deki "şişkin içerik önbellekle kurtarılmaz,
  kırpılır" ilkesinin harness tarafındaki karşılığıdır.

---

## Öz-sınav (kendini test et)
1. "Eklemeci eğilim" nedir? Kullanılmayan bir yazılım bağımlılığı ile kullanılmayan bir skill arasında,
   fark edilme açısından ne fark vardır?
2. Döngünün dört adımını sırayla say. Neden "teşhis"ten sonra doğrudan altı kesintinin hepsine birden
   geçilmez?
3. Bir hafta önceki haftadan iki kat fazla araç hatası gördün. Bu bilgi tek başına neden bir şey söylemez?
   Hangi soruyu sorarsın?
4. Yardımcı betiklerini oturum kaydı bırakmayacak şekilde ayarladın ve oturum sayısı yarıya düştü. Bu bir
   iyileşme midir?
5. Üç günlük bir taramada bir MCP sunucusu hiç çağrılmamış. Onu kapatır mısın? Neden?
6. Bir Stop hook'u yedi günde 300 kez çalışmış, bir kez bile engellememiş. Hemen kaldırmadan önce neye
   bakarsın?
7. Yazarın deneyinde kullanıcı dosyaları açılış bağlamının yüzde 12'sini açıklıyor. Kural dosyasını yarıya
   indirmek bu durumda neden iyi bir ilk adım değildir?
8. A/A karşılaştırması nedir ve neden bir değişiklik deneyinden önce değerlidir?
9. A/A deneyinde sürtünme oranı iki buçuk kattan fazla arttı ama hüküm "gürültü" oldu. Neden?
10. "Birincil metrik" neden değişiklikten **önce** seçilir? Sonradan seçilirse ne olur?
11. Ölçüm aracının kendi hatası düzeltilince sayılar değişti. Bu, kendi ölçümlerini okurken sana hangi
    soruyu sordurmalı?
12. Bu depoda `AGENTS.md` 100 satırı aşıyor. Bu satırları kısaltmak için doğru soru nedir? ArchUnit testleri
    neden bu budamanın konusu değildir?

### Cevap anahtarı (önce kendin cevapla, sonra bak)
1. Eklemek kolay, çıkarmak zor geldiği için parçaların birikmesi. Kullanılmayan bağımlılık derleme ya da
   güvenlik taramasında görünür; kullanılmayan skill hata vermez, yalnız her oturumun başında sessizce
   bağlama girer.
2. Ölç, teşhis et, tek kesinti, doğrula. Altısını birden yaparsan hangi değişikliğin etkili olduğunu ve bir
   şey bozulursa hangisini geri alacağını bilemezsin; gizli bağımlılıklar da gözden kaybolur.
3. Çünkü iş miktarı da değişmiş olabilir. "Tamamlanmış çağrı başına hata oranı değişti mi?" diye sorarsın.
4. Hayır, en azından bu bilgiyle değil. O işler hâlâ yapılıyor, yalnız artık ölçülmüyor. Etkiyi tur başına ya
   da araç başına oranlarla, işin kalitesini ve süresini de ayrıca ölçerek değerlendirirsin.
5. Hayır. Yedi günden kısa bir pencere sessiz bir sunucuyu "kullanılmıyor" saymaya yetmez; haftada bir
   kullanılan bir araç üç günde ölü görünür. Sıfır kullanım ayrıca sunucunun bağlam maliyetini de söylemez.
6. Hook'un bağlama metin ekleyip eklemediğine ve bir yere kayıt yazıp yazmadığına; başka bir şeyin o kayda
   dayanıp dayanmadığına. Sonra ayarı yedekler, yalnız o hook'u kapatır, hook gecikmesini ölçersin.
7. Çünkü bağlamın yüzde 88'i başka kaynaklardan (araç tanımları, MCP şemaları, pluginler, proje ayarları)
   geliyor. En küçük payı yarıya indirmek ölçülebilir bir fark yaratmaz; önce en büyük payı bulursun.
8. İki dönemi arada hiçbir şey değiştirmeden karşılaştırmak. Gürültünün büyüklüğünü gösterir; böylece
   gerçek bir değişikliğin etkisini gürültüden ayırabilirsin.
9. Değer önceki haftanın günlük dalgalanma bandı içinde kaldı ve 2 yüzde puanlık en küçük değişim eşiğinin
   çok altındaydı. Çok küçük oranlarda göreli artış büyük görünür ama anlamlı olmayabilir.
10. Çünkü çok sayıda metrik varken bazıları her hafta tesadüfen oynar. Sonradan seçersen, oynayanı seçip başarı
    sanırsın; A/A deneyinde üç metrik müdahalesiz oynadı.
11. "Sayı mı değişti, sayan mı?" Ölçüm tanımı ya da aracın sürümü değiştiyse, önceki ve sonraki sayılar
    karşılaştırılamaz.
12. "Hangi satır her oturumda gerekli, hangisi yalnız ilgili işte okunsa yeter?" ArchUnit testleri bağlama
    girmez ve modelin eksiğini değil mimari kararı korur; budama bağlama giren guide parçaları içindir.

## Kaynak ve lisans
- **Harness Doctor** (demirelo/harness-doctor), açık kaynak, MIT lisansı, © 2026 Harness Doctor
  Contributors: https://github.com/demirelo/harness-doctor
  Kullanılan belgeler: `README.md`, `docs/reference.md` (eşikler, hesaplama ve karşılaştırma kuralları),
  `primitives/README.md` (aday kesintiler), `SKILL.md` ve `experiments/000-baseline-telemetry.md` (24 saatlik
  taban ölçümü ve 7 günlük A/A karşılaştırması). İncelenen sürüm: 0.2.2 (7 Aralık 2026).
  **Bu metin belgelerin çevirisi değildir; yöntemi kendi örneklerimizle anlatan özgün bir çalışma
  metnidir.** Bölüm düzeni, mutfak benzetmesi, elle uygulama adımları, bu projeyle bağ, öz-sınav ve üç
  diyagram bu programa aittir; belgelerden yalnız olgular (eşikler, karşılaştırma kuralları, deney sayıları)
  alınmış ve kaynağı belirtilmiştir. *Şerh: eşikler yazarın sezgisidir, deney tek makinedir, araç bir haftalıktır
  (§9).*
- **Claude Code karşılıkları** (`/context`, `--no-session-persistence`, oturum kayıtlarının yeri): Anthropic'in
  Claude Code belgeleri. *Şerh: komut ve ayar adları sürümle değişir; güncel belgeyle doğrula.*

### Bu programdaki ilgili kaynaklar
- [`harness-anti-desenleri.md`](harness-anti-desenleri.md): hangi parçaların genellikle yük taşımadığına dair
  aday liste (doğrulama ritüeli, ara inceleme, vurgu sözcüğü, zorunlu devir, küçük bütçe); bu metin onları ölçer.
- [`hafta01-harness-temelleri.md`](hafta01-harness-temelleri.md): "yük taşımayan parça sökülür" ilkesi; bu
  metin onun ölçüm tarafı.
- [`harness-mekanigi.md`](harness-mekanigi.md): skill, alt ajan ve hook'un gerçekte nasıl çalıştığı; neyin
  bağlama ne zaman girdiği.
- [`harness-karsilastirma.md`](harness-karsilastirma.md): sıkıştırma, diske alma ve bağlam bütçesi.
- [`hafta02-repo-bilgi-sistemi.md`](hafta02-repo-bilgi-sistemi.md): kural dosyasını içindekiler tablosu olarak
  tutmak ve bakım.
- [`finops-ai-tokenomics.md`](finops-ai-tokenomics.md): token maliyetini mimari karar olarak okumak.
- [`ai-verimlilik-olcumu.md`](ai-verimlilik-olcumu.md): algı ile kanıt arasındaki fark; tek metrik tuzağı.
