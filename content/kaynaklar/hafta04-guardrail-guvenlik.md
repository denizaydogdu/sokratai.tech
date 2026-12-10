---
baslik: "Hafta 4 Görsel Özet: Tabela Değil Çit, Mimari ve Güvenlik Guardrail'ları"
yazar: "AI Öğretmen ek okuma metni: Hafta 4 görsel özeti"
tarih: "2026-12-02"
dil: "Türkçe kavram özeti (diyagramlı)"
etiketler: 4
---

### Bu metin ne anlatıyor?
Hafta 2'de kuralları yazdın, Hafta 3'te bir ajana (agent: senin adına kod okuyan, yazan ve komut
çalıştıran program) iş vermenin düzenini kurdun. Hafta 4 tek bir cümleyi öğretiyor: **yazılı kural,
uygulanan kural değildir.** Bu metin haftanın beş gününü tek bir resimde topluyor: kuralı neden
makineye bağlaman gerektiğini, mimari kuralın nasıl teste dönüştüğünü, güvenliğin nasıl bir dizi
kapıya çevrildiğini ve bu kapıların mesajlarının neden ajanın okuyacağı biçimde yazılması
gerektiğini. Sonda kısaca ajan güvenliğine de değiniyor. Yeni bilgi getirmiyor; dersleri ve bu
haftaya bağlı kaynak metinleri özetleyip birbirine bağlıyor.

### Bu metinde geçen temel terimler
- **Guardrail (koruma kuralı):** Yanlış yapmayı mümkün olmaktan çıkaran mekanizma. Uyarı değil, engel.
- **Sapma (drift):** Kod tabanının yazılı kurallardan zamanla ve sessizce uzaklaşması.
- **Linter:** Kodu çalıştırmadan tarayıp kural ihlallerini bildiren program.
- **Bloklayıcı kapı (blocking gate):** Kırmızı yandığında birleştirmeyi (merge) durduran kontrol.
- **SAST (statik uygulama güvenlik testi):** Kodu çalıştırmadan tarayıp güvenlik açığı kalıplarını
  bulan analiz.
- **Sır (secret):** API anahtarı, parola, token gibi koda ve git geçmişine girmemesi gereken bilgi.
- **Slopsquatting:** Ajanın uydurduğu bir paket adının bir saldırgan tarafından gerçekten yayımlanması ve bir
  sonraki kurulumda zararlı kodun projeye girmesi.
- **Düzeltme talimatı (remediation guidance):** Hata mesajının, hatanın nasıl giderileceğini söyleyen
  kısmı.

## Neden bu özet
Hafta 4, Hafta 3'teki zincirin "denetim" halkasını sertleştirir. Hafta 3'te `./mvnw verify` bir
komuttu; bu hafta o komutun içine neyin konacağını ve kırmızı yandığında ne söyleyeceğini
öğreniyorsun. Sonraki haftalar bu çitlere sürekli yaslanır: Hafta 5'in uygunluk fonksiyonları
(fitness function) ve Hafta 9'un mimari kuralları aynı fikrin genişlemiş hâlidir. Bu yüzden haftanın
çekirdeğini tek bakışta hatırlanacak bir sayfaya indirmek değerli.

## Türkçe çalışma metni

### 1. Tabela ve çit: belgelemek yetmez, zorlamak gerekir
Gün 1'in benzetmesi parktaki "Lütfen çimlere basmayınız" tabelası. Herkes okur, yine de biri
kestirmeyi kullanır, arkasından ikincisi, üçüncüsü gelir ve çimde **patika** oluşur. Yeni gelen
tabelaya değil patikaya bakar ve "demek ki buradan geçiliyor" der. Tabelanın yerine çit koysaydın
patika hiç oluşmazdı.

Ajanlar tam böyle davranır: **tabelayı değil, patikayı taklit ederler.** Bağlamlarındaki mevcut kod
onlar için "burada iş böyle yapılıyor" demektir. Bir kez ihlal edilmiş kural artık bir örnektir ve
sonraki ajan onu çoğaltır. Sapma budur ve sessizce büyür.

Aynı kural bu projede iki hâlde durur. Tabela hâli `AGENTS.md`'deki "types → config → repo → service →
ai → web katman yönüne uy" cümlesidir; ajan unutursa `web/ProgramController` içine doğrudan bir
`repo/IlerlemeRepo` çağrısı girer ve kontrolden geçer. Çit hâli `MimariTestleri` içindeki
`katman_kurali`'dır; aynı ihlal `./mvnw verify` sırasında kırmızı yanar. Proje kuralı "birleştirmeden önce verify yeşil"
olduğu için kod birleştirilemez (bu depoda CI yok, kuralı geliştirici uygular; bir CI hattı bu adımı
otomatik kapıya çevirir).
**Kural değişmedi, denetleyici değişti.** İnsan denetleyici ölçeklenmez: 10 PR'a bakarsın, 100 PR'a
bakamazsın. Makine her satıra her seferinde aynı titizlikle bakar.

Haftanın pratik ölçütü tek sorudur: **"Bu kural çiğnenirse, çiğnendiğini bana kim söyleyecek?"** Cevap
"ben fark ederim" ise o kural aslında yoktur. Cevap çalıştırılabilir bir komutsa kural vardır.

```svg
<svg viewBox="0 0 640 300" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Tabela ile çit karşılaştırması: solda tabela yani belge kuralı, denetleyicisi insandır; AGENTS.md katman yönüne uy der, ihlal koda girer ve kimse görmez, sonraki ajan onu örnek alır ve sapma başlar; sağda çit yani mekanik kural, denetleyicisi makinedir; MimariTestleri katman kuralı ./mvnw verify sırasında kırmızı yanar, kod birleştirilemez ve patika hiç oluşmaz; alttaki şerit kuralın değil denetleyicinin değiştiğini ve çiğnenirse bana kim söyleyecek sorusunu verir">
  <defs>
    <marker id="g4-ok1" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#B3402F"/></marker>
    <marker id="g4-ok2" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#25804C"/></marker>
  </defs>
  <text x="320" y="24" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">Aynı kural, iki denetleyici</text>

  <rect x="14" y="40" width="300" height="190" rx="12" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.5"/>
  <text x="164" y="60" text-anchor="middle" font-size="12.5" font-weight="700" fill="#C77A17" font-family="system-ui">Tabela: denetleyici insan</text>
  <text x="164" y="75" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">ajan okur, uyabilir de atlayabilir de</text>
  <rect x="34" y="86" width="260" height="34" rx="8" fill="#FFFFFF" stroke="#C77A17" stroke-width="1.2"/>
  <text x="164" y="108" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">AGENTS.md: "katman yönüne uy"</text>
  <line x1="164" y1="121" x2="164" y2="134" stroke="#B3402F" stroke-width="1.6" marker-end="url(#g4-ok1)"/>
  <rect x="34" y="138" width="260" height="34" rx="8" fill="#FFFFFF" stroke="#C77A17" stroke-width="1.2"/>
  <text x="164" y="160" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">İhlal koda girer, kimse görmez</text>
  <line x1="164" y1="173" x2="164" y2="186" stroke="#B3402F" stroke-width="1.6" marker-end="url(#g4-ok1)"/>
  <rect x="34" y="190" width="260" height="34" rx="8" fill="#FFFFFF" stroke="#B3402F" stroke-width="1.6"/>
  <text x="164" y="212" text-anchor="middle" font-size="11" font-weight="700" fill="#B3402F" font-family="system-ui">Sonraki ajan örnek alır: sapma</text>

  <rect x="326" y="40" width="300" height="190" rx="12" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
  <text x="476" y="60" text-anchor="middle" font-size="12.5" font-weight="700" fill="#25804C" font-family="system-ui">Çit: denetleyici makine</text>
  <text x="476" y="75" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">ajan atlayamaz, her seferinde koşar</text>
  <rect x="346" y="86" width="260" height="34" rx="8" fill="#FFFFFF" stroke="#25804C" stroke-width="1.2"/>
  <text x="476" y="108" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">MimariTestleri.katman_kurali</text>
  <line x1="476" y1="121" x2="476" y2="134" stroke="#25804C" stroke-width="1.6" marker-end="url(#g4-ok2)"/>
  <rect x="346" y="138" width="260" height="34" rx="8" fill="#FFFFFF" stroke="#25804C" stroke-width="1.2"/>
  <text x="476" y="160" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">./mvnw verify: KIRMIZI</text>
  <line x1="476" y1="173" x2="476" y2="186" stroke="#25804C" stroke-width="1.6" marker-end="url(#g4-ok2)"/>
  <rect x="346" y="190" width="260" height="34" rx="8" fill="#FFFFFF" stroke="#25804C" stroke-width="1.6"/>
  <text x="476" y="212" text-anchor="middle" font-size="11" font-weight="700" fill="#25804C" font-family="system-ui">Birleştirilemez, patika oluşmaz</text>

  <rect x="14" y="242" width="612" height="48" rx="8" fill="#EAF1F7" stroke="#186399" stroke-width="1.2"/>
  <text x="320" y="262" text-anchor="middle" font-size="12" font-weight="700" fill="#186399" font-family="system-ui">Kural değişmedi, denetleyici değişti.</text>
  <text x="320" y="280" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">Haftanın sorusu: "Bu kural çiğnenirse, çiğnendiğini bana kim söyleyecek?"</text>
</svg>
```

### 2. Haftanın yeri: guide ile sensor
Hafta 1'in çerçevesinde **guide** (yol gösterici) modele metin verir; model okur, uyabilir de
atlayabilir de. `AGENTS.md` ve kurallar buradadır. **Sensor** (sensör) modelden bağımsız, deterministik
bir kontroldür; model atlayamaz. Testler, ArchUnit ve tip denetimi buradadır. `harness-mekanigi`
kaynağı (§5) iki ekseni ayırmayı önerir: zaman ekseninde guide işten önce, sensor işten sonra gelir;
bağlayıcılık ekseninde guide önerir, sensor zorlar. Hafta 4'ün işi, önemli kuralları guide
tarafından sensor tarafına taşımaktır.

Bu, guide'ı çöpe atmak demek değildir. Sağlam düzen ikisinin bileşimidir: guide niyeti söyler, sensor
kritik olanı garanti eder. Her ayrıntıyı önceden betiğe dökemezsin; ama çiğnenmesi pahalı olan kuralı
yalnız metne bırakamazsın.

### 3. Mimari çit: ArchUnit ve import-linter, aynı ilke iki araç
Gün 2'de mimari kural Java'da normal bir birim testine dönüşür. **ArchUnit**, Java kodunun yapısını test
eden kütüphanedir: normal test davranışı ("2+2=4 mü?"), ArchUnit yapıyı ("web katmanı repo'ya erişiyor
mu?") sınar. Bu projedeki `MimariTestleri` iki temel kural taşır: `layeredArchitecture()` ile katman
yönü ve `slices().beFreeOfCycles()` ile paketler arası döngü yasağı. Aynı dosyada
`claude_yalniz_ai_paketinden` (LLM çağrısı yalnız `ai/` paketinden) ve `mcp_llmsiz` gibi başka çitler
de vardır.

Gün 3 aynı fikrin Python karşılığını gösterir: **import-linter**. Amacı Python yazmak değil, ilkeyi
araçtan ayırmaktır:

| import-linter sözleşmesi | ArchUnit karşılığı | Ne zorlar? |
|---|---|---|
| `layers` | `layeredArchitecture()` | Katman yönü: üst alta bakar, alt üstü tanımaz |
| `forbidden` | `noClasses()...dependOnClassesThat()` | Belirli bir bağımlılığın hiç olmaması |
| `independence` | dilimlerin birbirine değmemesi | Kardeş modüllerin birbirine dokunmaması |

İki araç da aynı üç şeyi yapar: kuralı koda çevirir, CI'da (her değişiklikte testleri otomatik koşan sistem) bloklar, ihlali isimle raporlar. Bir fark
not etmeye değer: ArchUnit derlenmiş sınıflara bakar, import-linter kaynaktaki `import` satırlarına.
Bu yüzden `import` satırı yazmadan, çalışma anında yapılan dinamik yüklemeyle kuraldan kaçılabilir. Mekanik kural kod incelemesinin yerine değil, ona ek olarak kurulur.

Haftanın iki ince dersi buradadır:

- **Sessizce geçen kural, olmayan kuraldan tehlikelidir.** `withOptionalLayers(false)` satırı, tanımlı
  bir katman boş kalırsa testi kırmızıya çevirir. Bu satır olmasa, paket yeniden adlandırıldığında
  katman boşalır ve kural her şeyi geçirir. `harness-mekanigi` (§5.1) bunu "kanıtı kanıtla" diye
  adlandırır: yeşil bir kontrol, ancak kırmızı olması gerektiğinde kırmızı oluyorsa kanıttır. Kuralı
  bilerek bir kez çiğneyip kırmızı yandığını görmeden ona güvenme.
- **İhlal görünce kuralı gevşetme.** Testi `@Disabled` yapmak, katmanı genişletmek ya da istisna eklemek
  çiti kesip patikayı resmîleştirmektir. Doğru refleks: kuralı doğru hâliyle bırak, ihlalleri
  `docs/tech-debt-tracker.md`'ye kaydet ve planlı biçimde kapat. ArchUnit yalnız test kapsamına
  (test scope) girer, ürün koduyla dağıtılmaz.

### 4. Güvenlik çiti: sır, kod açığı, bağımlılık
Gün 4 aynı mantığı güvenliğe uygular. Gerekçe derste somut bir rakamla verilir: Veracode'un 2025 GenAI
raporuna göre AI üretimi kodun **%45'i** güvenlik testlerinden kaldı, Java'da bu oran **%72**. Ajan
hızlı yazar ama güvenliği kendiliğinden getirmez (bu rakamın nasıl okunacağı için §8'deki şerhe bak).

Ders, güvenliği üç kapıya böler:

- **Sır sızıntısı için sır taraması (secret scanning):** CI'ya `gitleaks` gibi bir araç eklenir. Ajan
  bir API anahtarını yapılandırma dosyasına yazarsa PR kırmızı yanar. Sır bir kez git geçmişine
  girdiğinde onu silmek pahalıdır; bu kural insan dikkatine bırakılamaz.
- **Kod açıkları için SAST:** Semgrep'in OWASP kural seti PR hattına eklenir. Doğrulanmamış girdi,
  açıkta kalan uç nokta, tehlikeli deserialization (dışarıdan gelen veriyi nesneye çevirme) gibi
  kalıplar birleştirmeden önce yakalanır.
- **Bağımlılıklar için iki adım:** Önce paketin gerçekten var olduğu ve doğru paket olduğu doğrulanır
  (slopsquatting'e karşı), sonra `docs/adr/` altına bir ADR açılır (`AGENTS.md`: ASK FIRST). "Ajan
  önerdi, ekledim" akışı burada bilerek kesilir.

Bu kapıların içinde ne arandığını `temel-secure-coding` kaynağı tazeler: dışarıdan gelen her veri
aksi kanıtlanana kadar kötü niyetli sayılır; doğrulamada izin listesi (allowlist) kara listeden iyidir;
gerçek güven sınırı sunucudadır, çünkü saldırgan tarayıcıdaki kontrolü atlar; enjeksiyonun çaresi veriyi
kısıtlamak değil, parametreli sorguyla veriyi komuttan ayrı bir kanaldan göndermektir. Kimlik doğrulama
(authentication) ile yetkilendirme (authorization) da ayrı şeylerdir: birini yapıp diğerini atlamak
klasik açıktır.

Dersin dikkat çektiği üç hata, Gün 1'in tekrarıdır: güvenliği "PR'da bakarız" diye incelemeye bırakmak,
taramaları uyarı seviyesinde bırakmak (bloklamayan tarama, ekibin görmezden gelmeyi öğrendiği bir
gürültüye dönüşür) ve geriye dönük taramayı atlamak (hattı bugün kurmak, dün sızmış bir anahtarı
temizlemez).

Bu projede de belge kuralını kodla destekleme örnekleri vardır. `AGENTS.md`'deki "127.0.0.1 dışına
bind etme" kuralının Docker istisnasını `config/BindAdresiDenetimi` korur. Push öncesi kanca da
(`tools/git-kancalari/pre-push` → `tools/sizinti-tara.sh`) sızıntılı commit'leri engeller. Bunlar
derste önerilen CI kapılarının yerine geçmez; aynı ilkenin geliştiricinin makinesindeki hâlidir.

```svg
<svg viewBox="0 0 640 330" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Ajanın PR'ı birleştirilmeden önce dört kapıdan geçer: sır taraması yani gitleaks, SAST yani Semgrep OWASP seti, bağımlılık doğrulama ve ADR, mimari test yani ArchUnit; herhangi bir kapı kırmızı yanarsa PR durur ve birleştirme olmaz, bloklamayan tarama gürültüye dönüşür; dört kapı da yeşilse birleştirme yapılır; solda Veracode 2025 raporuna göre AI üretimi kodun yüzde kırk beşinin, Java'da yüzde yetmiş ikisinin güvenlik testinden kaldığı notu vardır">
  <defs>
    <marker id="g4-ok3" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#186399"/></marker>
    <marker id="g4-ok4" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#B3402F"/></marker>
    <marker id="g4-ok5" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#25804C"/></marker>
  </defs>
  <text x="320" y="24" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">PR hattında dört kapı: uyarı değil, engel</text>

  <rect x="14" y="44" width="136" height="60" rx="10" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
  <text x="82" y="64" text-anchor="middle" font-size="12" font-weight="700" fill="#186399" font-family="system-ui">Ajanın PR'ı</text>
  <text x="82" y="80" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">hızlı ama güvenliği</text>
  <text x="82" y="93" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">kendiliğinden getirmez</text>
  <line x1="151" y1="68" x2="176" y2="68" stroke="#186399" stroke-width="1.6" marker-end="url(#g4-ok3)"/>

  <rect x="14" y="112" width="136" height="92" rx="10" fill="#FFFFFF" stroke="#C77A17" stroke-width="1.3"/>
  <text x="82" y="132" text-anchor="middle" font-size="10" font-weight="700" fill="#C77A17" font-family="system-ui">Veracode 2025</text>
  <text x="82" y="150" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">AI kodunun %45'i</text>
  <text x="82" y="165" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">güvenlik testinden</text>
  <text x="82" y="180" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">kaldı (Java: %72)</text>
  <text x="82" y="196" text-anchor="middle" font-size="9" fill="#5D7789" font-family="system-ui">tek rapor: §8 şerh</text>

  <rect x="180" y="46" width="250" height="44" rx="8" fill="#FFFFFF" stroke="#1C3247" stroke-width="1.4"/>
  <text x="305" y="64" text-anchor="middle" font-size="11.5" font-weight="700" fill="#1C3247" font-family="system-ui">1. Sır taraması (gitleaks)</text>
  <text x="305" y="80" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">anahtar, parola, token git'e girmez</text>
  <line x1="305" y1="91" x2="305" y2="102" stroke="#186399" stroke-width="1.6" marker-end="url(#g4-ok3)"/>

  <rect x="180" y="104" width="250" height="44" rx="8" fill="#FFFFFF" stroke="#1C3247" stroke-width="1.4"/>
  <text x="305" y="122" text-anchor="middle" font-size="11.5" font-weight="700" fill="#1C3247" font-family="system-ui">2. SAST (Semgrep OWASP seti)</text>
  <text x="305" y="138" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">doğrulanmamış girdi, tehlikeli kalıp</text>
  <line x1="305" y1="149" x2="305" y2="160" stroke="#186399" stroke-width="1.6" marker-end="url(#g4-ok3)"/>

  <rect x="180" y="162" width="250" height="44" rx="8" fill="#FFFFFF" stroke="#1C3247" stroke-width="1.4"/>
  <text x="305" y="180" text-anchor="middle" font-size="11.5" font-weight="700" fill="#1C3247" font-family="system-ui">3. Bağımlılık: gerçek mi? + ADR</text>
  <text x="305" y="196" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">slopsquatting'e karşı doğrulama</text>
  <line x1="305" y1="207" x2="305" y2="218" stroke="#186399" stroke-width="1.6" marker-end="url(#g4-ok3)"/>

  <rect x="180" y="220" width="250" height="44" rx="8" fill="#FFFFFF" stroke="#1C3247" stroke-width="1.4"/>
  <text x="305" y="238" text-anchor="middle" font-size="11.5" font-weight="700" fill="#1C3247" font-family="system-ui">4. Mimari test (ArchUnit)</text>
  <text x="305" y="254" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">katman yönü, döngü, ai/ sınırı</text>
  <line x1="305" y1="265" x2="305" y2="278" stroke="#25804C" stroke-width="1.6" marker-end="url(#g4-ok5)"/>

  <rect x="180" y="282" width="250" height="38" rx="8" fill="#E9F4EE" stroke="#25804C" stroke-width="1.6"/>
  <text x="305" y="306" text-anchor="middle" font-size="11.5" font-weight="700" fill="#25804C" font-family="system-ui">Hepsi yeşil: birleştirme (merge)</text>

  <line x1="431" y1="68" x2="466" y2="68" stroke="#B3402F" stroke-width="1.4" marker-end="url(#g4-ok4)"/>
  <line x1="431" y1="126" x2="466" y2="126" stroke="#B3402F" stroke-width="1.4" marker-end="url(#g4-ok4)"/>
  <line x1="431" y1="184" x2="466" y2="184" stroke="#B3402F" stroke-width="1.4" marker-end="url(#g4-ok4)"/>
  <line x1="431" y1="242" x2="466" y2="242" stroke="#B3402F" stroke-width="1.4" marker-end="url(#g4-ok4)"/>

  <rect x="470" y="46" width="156" height="218" rx="10" fill="#FFFFFF" stroke="#B3402F" stroke-width="1.8"/>
  <text x="548" y="74" text-anchor="middle" font-size="13" font-weight="700" fill="#B3402F" font-family="system-ui">Kırmızı = DUR</text>
  <text x="548" y="100" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">birleştirme yok</text>
  <text x="548" y="134" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">Bloklamayan tarama</text>
  <text x="548" y="150" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">gürültüye dönüşür.</text>
  <text x="548" y="184" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">Düzeltemediğini</text>
  <text x="548" y="200" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">tech-debt-tracker'a yaz.</text>
  <text x="548" y="236" text-anchor="middle" font-size="10" font-style="italic" fill="#B3402F" font-family="system-ui">kuralı gevşetme</text>
</svg>
```

### 5. Tehdit modeli: çiti nereye koyacağını söyler
Tarayıcılar bilinen kalıpları yakalar; tasarımdaki boşluğu ise ancak sistemi düşünerek bulursun.
`tehdit-modelleme-stride` kaynağı bunun yöntemini verir. İskeleti Adam Shostack'ın dört sorusudur:
**ne üzerinde çalışıyoruz, ne ters gidebilir, bu konuda ne yapacağız, iyi bir iş çıkardık mı?**
"Ne ters gidebilir?" sorusunu sistemli hâle getiren araç **STRIDE**'dır: kimlik taklidi (spoofing),
kurcalama (tampering), inkâr (repudiation), bilgi ifşası (information disclosure), hizmet engelleme
(denial of service) ve yetki yükseltme (elevation of privilege). Her harf bir güvenlik özelliğinin
çiğnenmesidir.

Kaynağın bu hafta için en önemli cümlesi şu: **tehdit modeli spec'in girdisidir.** Hafta 3'teki görev
tarifinin dört başlığından üçüne girer. Güven sınırı "bağlam" başlığına, tehditten çıkan yasaklar "kısıtlar"
başlığına yazılır; her kötüye kullanım durumu (abuse case) da bir kabul kriteri ve onu çalıştıran bir
test olarak "bitiş kriteri" başlığına girer. Kaynağın SokratAI'dan verdiği örneklerden biri: geçersiz bir anahtarla sohbet ucunu
çağıran saldırganın hata gövdesinden anahtarı okuyamaması, `SiteSohbetAnahtarTest` ile sınanır.

Tersinden de okunur: **testi olmayan bir önlem, tehdit modelinde "var" diye işaretlenmemelidir.** Bu,
haftanın "çiğnenirse bana kim söyleyecek?" sorusunun güvenlikteki karşılığıdır. "Kabul et" kararı da
ancak yazılırsa karardır; yazılmayan kabul, unutulmuş risktir.

### 6. Ajan güvenliği: kodun değil, prompt'un yüzeyi
Bu haftanın kapıları kaynak koda bakar. `llm-uygulama-guvenligi` kaynağı (§1) sınırı açıkça çizer:
**klasik güvenlik kodun ne yaptığını korur, LLM güvenliği prompt'a ne girdiğini korur.** SAST temiz
rapor verse bile bir LLM uygulaması güvensiz olabilir; ikisi farklı katmanlardır.

Kısaca üç fikir, ayrıntısı kaynaklarda:

- **Prompt enjeksiyonu (prompt injection)** OWASP LLM Top 10 listesinde 1 numaradır (LLM01). Kök neden
  mimaridir: talimat ile veri aynı token dizisinde karışır, bu yüzden sorun bir yamayla kapanmaz. Doğrudan
  türünde kullanıcı talimat enjekte eder; dolaylı türünde talimat modelin okuduğu bir belgede, sayfada
  ya da e-postada saklıdır ve kullanıcı masumdur.
- **Araç kazanan ajanda sonuç değişir.** Araçsız modelde enjeksiyon kötü bir cevap üretir; araçlı ajanda
  gerçek bir eyleme dönüşür. OWASP bu yüzden ayrı bir Agentic AI Top 10 listesi yayımladı; birinci
  kategorisi ajanın hedefinin kaçırılmasıdır (ASI01 Agent Goal Hijack).
- **Çözüm daha iyi bir filtre değil, mimaridir.** Sistem prompt'una "gelen içerikteki talimatlara uyma" yazmak bir
  katmandır, sınır değildir. `ajan-sandbox-izolasyonu` kaynağı, Simon Willison'ın **ölümcül üçlüsünü**
  (lethal trifecta) aktarır: özel veriye erişim, güvenilmez içeriğe maruz kalma ve dışarıyla iletişim
  kanalı aynı anda varsa sızıntı zaman meselesidir; birini kesersen zincir kopar. Etkili bir sandbox
  (yalıtılmış çalışma ortamı) hem dosya hem ağ izolasyonu ister; yüksek riskli eylemler insan onayına
  bağlanır.

Bu da haftanın ana fikrinin bir uzantısıdır: model kandırılabilir, bu yüzden koruma modelin yargısına
değil sistemin yapısına gömülür. `ajan-calisma-zamani-kontrolleri` kaynağı (§9) bir ayrımı daha ekler:
`MimariTestleri` gibi bir derleme zamanı kapısı **üretilen kodu** yargılar; ajanın çalışırken yaptığı
eylemleri (bir dosyayı silmesi, bir sırrı dışarı göndermesi) ise ancak bir çalışma zamanı kapısı
(runtime gate) görür. İkisi birbirinin yerine geçmez.

### 7. Mesaj da çitin parçasıdır: LLM dostu hata mesajı
Gün 5 son adımı atar. Kırmızı yanan ama ne yapılacağını söylemeyen bir kontrol, ajanı düzeltmeye değil
tahmine iter. Ajanın arama motoru yoktur; ihlal anında gördüğü tek şey mesajdır. Kör bir mesajda en
sık seçtiği yol kuralı gevşetmek ya da testi devre dışı bırakmaktır, yani çiti kesmek.

İyi mesajın üç parçası vardır:

- **NE bozuldu:** ihlal edilen kural, insan diliyle.
- **NEDEN yanlış:** hangi ilke ya da karar çiğnendi. Ajanın "kuralı silerim" refleksini kesen kısım
  budur; gerekçesiz yasak, ajanın gözünde gevşetilebilecek keyfî bir engeldir.
- **NASIL düzeltilir:** somut adım ve nereye bakılacağı. Mesaja ansiklopedi değil, adres konur.

Uygulama ayrıntısı önemlidir: `MimariTestleri` içindeki düzeltme notları şu an Javadoc yorumunda durur;
ajan onları ancak dosyayı açarsa görür. Talimatı hata çıktısına taşımanın yolu ArchUnit'te kurala
`.because(...)` eklemektir. Kural aynı kalır, ajana ulaşan bilgi değişir. İki uçtan da kaçın: yalnız
kural adı veren çok kısa mesaj ve her ihlalde bağlamı işgal eden üç paragraflık mesaj. Doğru denge kısa
gerekçe, tek somut adım ve bir adrestir.

```svg
<svg viewBox="0 0 640 292" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Kör mesaj ile yol gösteren mesaj: solda yalnız layer violation diyen kör mesaj ajanı tahmine iter, ajan testi kapatır ya da kuralı gevşetir ve çit kesilir; sağda ne bozuldu, neden yanlış ve nasıl düzeltilir bilgisini taşıyan mesajla ajan çağrıyı IlerlemeService'e taşır, verify yeşil olur ve döngü insansız kapanır; alttaki şerit talimatın Javadoc'ta değil hata çıktısında, ArchUnit'te because ile taşınması gerektiğini söyler">
  <defs>
    <marker id="g4-ok6" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#B3402F"/></marker>
    <marker id="g4-ok7" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#25804C"/></marker>
  </defs>
  <text x="320" y="24" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">Aynı ihlal, iki mesaj: web katmanı repo'ya erişti</text>

  <text x="164" y="50" text-anchor="middle" font-size="12.5" font-weight="700" fill="#B3402F" font-family="system-ui">Kör mesaj</text>
  <rect x="24" y="60" width="280" height="76" rx="10" fill="#FFFFFF" stroke="#B3402F" stroke-width="1.6"/>
  <text x="164" y="92" text-anchor="middle" font-size="11.5" font-family="monospace" fill="#1C3247">ERROR: layer violation</text>
  <text x="164" y="114" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">kural adı var, çıkış yolu yok</text>
  <line x1="164" y1="137" x2="164" y2="152" stroke="#B3402F" stroke-width="1.6" marker-end="url(#g4-ok6)"/>
  <rect x="24" y="156" width="280" height="36" rx="8" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.3"/>
  <text x="164" y="179" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">Ajan tahmine başlar</text>
  <line x1="164" y1="193" x2="164" y2="206" stroke="#B3402F" stroke-width="1.6" marker-end="url(#g4-ok6)"/>
  <rect x="24" y="210" width="280" height="36" rx="8" fill="#FFFFFF" stroke="#B3402F" stroke-width="1.8"/>
  <text x="164" y="233" text-anchor="middle" font-size="11" font-weight="700" fill="#B3402F" font-family="system-ui">Testi kapatır, kuralı gevşetir</text>

  <text x="476" y="50" text-anchor="middle" font-size="12.5" font-weight="700" fill="#25804C" font-family="system-ui">Yol gösteren mesaj</text>
  <rect x="336" y="60" width="280" height="76" rx="10" fill="#FFFFFF" stroke="#25804C" stroke-width="1.6"/>
  <text x="350" y="82" font-size="10.5" fill="#1C3247" font-family="system-ui">NE: web, repo'ya doğrudan erişemez</text>
  <text x="350" y="102" font-size="10.5" fill="#1C3247" font-family="system-ui">NEDEN: katman yönü tek yönlüdür</text>
  <text x="350" y="122" font-size="10.5" fill="#1C3247" font-family="system-ui">NASIL: çağrıyı IlerlemeService'e taşı</text>
  <line x1="476" y1="137" x2="476" y2="152" stroke="#25804C" stroke-width="1.6" marker-end="url(#g4-ok7)"/>
  <rect x="336" y="156" width="280" height="36" rx="8" fill="#E9F4EE" stroke="#25804C" stroke-width="1.3"/>
  <text x="476" y="179" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">Ajan taşır, verify tekrar koşar</text>
  <line x1="476" y1="193" x2="476" y2="206" stroke="#25804C" stroke-width="1.6" marker-end="url(#g4-ok7)"/>
  <rect x="336" y="210" width="280" height="36" rx="8" fill="#FFFFFF" stroke="#25804C" stroke-width="1.8"/>
  <text x="476" y="233" text-anchor="middle" font-size="11" font-weight="700" fill="#25804C" font-family="system-ui">Yeşil: döngü insansız kapanır</text>

  <rect x="24" y="256" width="592" height="28" rx="6" fill="#EAF1F7" stroke="#186399" stroke-width="1.2"/>
  <text x="320" y="275" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">Talimatı Javadoc'ta değil, hata çıktısında taşı: ArchUnit'te .because(...)</text>
</svg>
```

### 8. ⚠️ ZORUNLU ŞERH: "Tarama temiz, öyleyse güvenli" ve rakamların okunuşu
Bu haftanın iki tehlikeli kısayolu var: tek bir rapordaki rakamı genel yasa saymak ve yeşil taramayı
güvenlik kanıtı saymak.

1. **Veracode rakamı tek bir rapordan gelir.** %45 ve %72, Veracode'un 2025 GenAI raporunun kendi
   görevleri ve kendi testleriyle ölçtüğü sonuçlardır. Veracode uygulama güvenliği testi satan bir
   şirkettir; raporun sonucu ile şirketin sattığı ürün aynı yöne bakar. Bu, rakamı yanlış yapmaz ama
   nasıl okunacağını belirler: güvenilecek olan **yön**dür ("ajan güvenliği kendiliğinden getirmez,
   kontrol şart"), virgülden sonrası değil. Rakamı ekibinde hedef ya da kesin oran gibi kullanma.
2. **Yeşil tarama, taranmayanı kanıtlamaz.** SAST bilinen kalıpları arar; tasarım hatasını, eksik yetki
   kontrolünü ya da prompt'a giren güvenilmez içeriği görmez. `llm-uygulama-guvenligi` kaynağının
   cümlesiyle: SAST temiz rapor verse bile LLM uygulaman güvensiz olabilir. Mekanik çit kod incelemesinin
   ve tehdit modelinin yerine değil, onlara ek olarak kurulur. import-linter'ın dinamik yüklemeyle
   aşılabilmesi de bunun küçük bir örneğidir.
3. **"%95 yakalıyoruz" bir güvenlik sınırı değildir.** Prompt enjeksiyonuna karşı satılan sınıflandırıcı
   filtreler genelde bir yakalama oranıyla pazarlanır. `ajan-sandbox-izolasyonu` kaynağı Willison'ın
   tespitini aktarır: web güvenliğinde %95 yakalama geçmez bir nottur, çünkü saldırgan yüz kez dener,
   bir kez geçmesi yeter. `llm-uygulama-guvenligi` kaynağı (§5) da "The Attacker Moves Second"
   (Türkçesi: Saldırgan İkinci Hamleyi Yapar) çalışmasını aktarır: ilk yayınlarında sıfıra yakın saldırı başarısı raporlayan savunmalar,
   uyarlanabilir saldırılarla denendiğinde aşılmıştır. Bir satıcı yüksek bir engelleme oranı verdiğinde
   ilk soru şudur: "savunmanızı bilen bir saldırgana karşı denediniz mi?"
4. **Kanıtı kanıtla.** Hiç kırmızı yanmamış bir kapı, belki de hiçbir şeyi denetlemiyordur. Her yeni
   kuralı bilerek bir kez çiğne ve kırmızı yandığını gör; `withOptionalLayers(false)` vakası, sessizce
   geçen bir kuralın gerçek bir örneğidir.

### Bu programdaki ilgili kaynaklar
- [`harness-mekanigi.md`](harness-mekanigi.md): §5 guide ve sensor, §5.1 doğrulama kapısı ve "kanıtı
  kanıtla", §5.2 ajanın kendi yargıcını düzenleyememesi, §5.3 düzeltmeyi kurala çeviren cırcır.
- [`temel-secure-coding.md`](temel-secure-coding.md): girdi doğrulama, güven sınırı, parametreli sorgu,
  güvenli varsayılanlar.
- [`tehdit-modelleme-stride.md`](tehdit-modelleme-stride.md): dört soru, STRIDE, tehditten teste.
- [`llm-uygulama-guvenligi.md`](llm-uygulama-guvenligi.md): prompt enjeksiyonu, OWASP LLM ve Agentic
  listeleri, savunma derinliği.
- [`ajan-sandbox-izolasyonu.md`](ajan-sandbox-izolasyonu.md): ölümcül üçlü, dosya ve ağ izolasyonu,
  onay kapıları.
- [`ajan-calisma-zamani-kontrolleri.md`](ajan-calisma-zamani-kontrolleri.md) §9: derleme zamanı kapısı
  ile çalışma zamanı kapısı.
- [`test-kalitesi-ai-cagi.md`](test-kalitesi-ai-cagi.md): çitlerin kendisi birer testtir; testin
  kalitesi çitin kalitesidir.
- [`teslimat-hatti-gozlemlenebilirlik.md`](teslimat-hatti-gozlemlenebilirlik.md): bu kapıların bir
  teslimat hattında nereye oturduğu.
- [`hafta03-spec-driven-akis.md`](hafta03-spec-driven-akis.md): önceki haftanın görsel özeti; bu
  haftanın çitleri o zincirin denetim halkasıdır.
- Dersler: Hafta 4 Gün 1–5; önceki haftalarla bağ için Hafta 1 (guide ve sensor) ve Hafta 2 (`AGENTS.md`).

## Öz-sınav (kendini test et)
1. "Ajanlar tabelayı değil patikayı taklit eder" cümlesini kendi sözlerinle açıkla. Sapma neden sessizce
   büyür?
2. Projendeki bir kural için "çiğnenirse bana kim söyleyecek?" sorusunu sor. Cevap "ben fark ederim"
   ise ne yaparsın?
3. `withOptionalLayers(false)` satırı olmasaydı paket yeniden adlandırıldığında ne olurdu? Bu vaka
   "kanıtı kanıtla" ilkesini nasıl gösterir?
4. import-linter'ın üç sözleşme türünü ve ArchUnit karşılıklarını eşle. Mekanik kural neden kod
   incelemesinin yerine geçmez?
5. Ajan yeni bir kütüphane öneriyor. Birleştirmeden önce hangi iki adım zorunludur ve hangi riske karşı?
6. Taramayı "uyarı" seviyesinde bırakmak neden zamanla hiç tarama yapmamaya benzer?
7. Tehdit modeli Hafta 3'teki görev tarifinin hangi başlıklarına girer? Testi olmayan bir önlem tehdit
   modelinde nasıl işaretlenmelidir?
8. SAST raporu temiz. Bu, AI Öğretmen'in prompt enjeksiyonuna karşı güvende olduğunu gösterir mi? Neden?
9. Kör bir hata mesajıyla karşılaşan ajan en çok ne yapar? İyi mesajın üç parçası nedir ve ArchUnit'te
   talimat çıktıya nasıl taşınır?

### Cevap anahtarı (önce kendin cevapla, sonra bak)
1. Ajan, bağlamındaki mevcut kodu "burada böyle yapılıyor" diye örnek alır. Bir kez ihlal edilmiş kural
   yeni bir örnek olur ve sonraki ajan onu çoğaltır. Kimse ihlali işaretlemediği için sapma görünmeden
   birikir.
2. O kural aslında yoktur. Onu çalıştırılabilir bir kontrole (test, linter, tarama) çevirir ve bloklayıcı
   kapı yaparsın; çeviremiyorsan en azından hangi araçla çevrilebileceğini not edersin.
3. Katman boşalır ve kural sessizce her şeyi geçirirdi ("sıfır sınıf, sıfır ihlal"). Yeşil bir kontrol
   ancak kırmızı olması gerektiğinde kırmızı oluyorsa kanıttır; bu satır kayıp katmanı kırmızıya çevirerek
   kontrolün kendisini doğrular.
4. `layers` ↔ `layeredArchitecture()`, `forbidden` ↔ `noClasses()...dependOnClassesThat()`,
   `independence` ↔ dilimlerin birbirine değmemesi. Araçların kör noktaları vardır (örneğin dinamik
   yükleme); mekanik kural incelemeye ek olarak kurulur.
5. Paketin gerçekten var olduğunu ve doğru paket olduğunu doğrulamak (slopsquatting'e karşı) ve
   `docs/adr/` altına ADR açmak (`AGENTS.md`: ASK FIRST).
6. Bloklamayan tarama, ekibin görmezden gelmeyi öğrendiği bir gürültüye dönüşür. Kimse durmadığı için
   ihlaller birikir.
7. Bağlama (güven sınırı ve var olan önlemler), kısıtlara (tehditten çıkan yasaklar) ve bitiş kriterine
   (her kötüye kullanım durumu için kabul kriteri ve test). Testi olmayan önlem "var" diye
   işaretlenmemelidir.
8. Hayır. SAST kaynak koddaki kalıplara bakar; prompt enjeksiyonu prompt'a giren güvenilmez içerikten
   doğar. İkisi farklı katmanlardır; LLM tarafında savunma derinliği, en az yetki ve insan onayı gerekir.
9. Tahmine başlar; çoğu zaman testi devre dışı bırakır ya da kuralı gevşetir. Üç parça: NE bozuldu, NEDEN
   yanlış, NASIL düzeltilir (adresiyle). ArchUnit'te kurala `.because(...)` eklenir; Javadoc'taki not
   hata çıktısına girmez.

## Kaynak ve lisans
Bu metin özgün Türkçe özettir, çeviri değil. Yeni olgu eklemez; aşağıdaki içerikleri özetler ve
birbirine bağlar:
- Hafta 4 dersleri: `content/hafta-04/hafta.md` ve Gün 1–5 (haftanın kaynağı: ArchUnit ve import-linter
  belgeleri, Veracode 2025 GenAI raporu).
- Bu programın kaynak metinleri: `harness-mekanigi`, `temel-secure-coding`, `tehdit-modelleme-stride`,
  `llm-uygulama-guvenligi`, `ajan-sandbox-izolasyonu`, `ajan-calisma-zamani-kontrolleri`,
  `test-kalitesi-ai-cagi`. Bu metinlerde geçen dış kaynaklara (OWASP listeleri, Adam Shostack, Simon
  Willison, "The Attacker Moves Second") ilişkin bilgiler o kaynak metinlerin aktarımından alınmıştır;
  ayrıntılı künye ve lisans bilgisi ilgili metnin kendi kaynak bölümündedir.
- Diyagramlar bu metin için çizildi.
