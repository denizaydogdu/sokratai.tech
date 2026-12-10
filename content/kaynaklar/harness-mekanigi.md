---
baslik: "Harness Mekaniği: Skills, Subagent'lar ve Hook'lar Gerçekte Nasıl Çalışır"
yazar: "AI Öğretmen çalışma metni: Anthropic Claude Code dokümanı + vaka olarak örnek bir ~/.claude kurulumu"
tarih: "2026-07-20"
dil: "Türkçe kavram özeti (diyagramlı)"
etiketler: 1,3
---

### Bu metin ne anlatıyor?
Bu metin, yapay zekâ ajanının **etrafındaki düzeneğin** (harness) parça parça nasıl
çalıştığını anlatıyor. Dört parça var: her seferinde okunan kalıcı kurallar, sadece gerektiğinde
yüklenen uzman talimatları (skills), işi ayrı bir pencerede yaptıran yardımcı ajanlar
(subagent'lar) ve modelden bağımsız çalışan otomatik betikler (hook'lar). Amaç şunu görmen:
modelin kendisini değiştiremezsin, ama etrafındaki bu dört parçayı sen kurarsın. Günlük işte
sonucu asıl belirleyen de bu parçalardır. Metnin ortasında (§5.1–5.3) en güçlü otomatik kontrolün (sensor: modelden bağımsız çalışan, atlanamayan denetim) nasıl
kurulduğunu göreceksin: **"bitti" sohbetteki bir cümle değil, kayıtlı bir çıkış kodudur**; doğrulama kapısındaki
kararı bir LLM yargıç vermez; işin kapsamı, değişikliğin (diff) izinli/yasaklı dosya desenleriyle
karşılaştırılarak denetlenir; ajan kendisini yargılayan testi/hook'u düzenleyemez; her düzeltme de
onu zorlayabilecek **en erken katmana** (test, hook, ArchUnit, AGENTS.md) taşınır (terfi eder); bunu
yaparken bir sahibi ve ne zaman kaldırılacağı (emeklilik koşulu) belirlenir. Sonda iki ek soru var: model ile
harness, modeli üreten tarafta nasıl birlikte evriliyor (§6) ve modeller zekileştikçe harness'a ne olacak (§7)?

## Neden bu özet
[`model-ve-caba.md`](model-ve-caba.md) **modelin içini** açtı: tokenizasyon, donmuş ağırlıklar,
çıkarım (inference). Oradan akılda kalması gereken tek cümle şuydu: *ağırlıklar eğitimde yazılır,
kullanımda salt-okunurdur.* Model
donmuşsa, günlük işte davranışını asıl şekillendiren şey modelin kendisi değil, **etrafındaki
harness**tır: neyi görebildiği, hangi talimatı ne zaman aldığı, hangi işi kime devrettiği, hangi
adımın deterministik olarak zorlandığı. Hafta 1'in çekirdek tezi bunu tek denklemde söyler:

> **Agent = Model + Harness.** Modeli değiştiremezsin (donmuş, satıcının), ama harness'ı **sen** kurarsın.
> Bu özet o denklemin ikinci teriminin **mekaniğini** verir: Claude Code'da skills / subagent'lar /
> hook'lar makinede *gerçekte* ne yapar?

Bu soyut bir merak değil. **Örnek bir kurulumda** (deponun sahibinin kişisel `~/.claude` dizini; herkese açık depoda yok, dosyalarını göremezsin) bu desenin bütün parçaları bir arada görülür:
`~/.claude/rules/` altında bir düzine kadar kural dosyası, düzinelerce skill, `agents/` altında
subagent tanımları, `settings.json`'da kayıtlı hook'lar. Metin boyunca vaka olarak bu örnek kurulumu
ve onunla yürütülmüş **örnek bir çalışma oturumunu** kullanıyoruz; o oturumda bu mekaniklerin nasıl
çalıştığı adım adım görülüyor (§4 ve Diyagram 2). Senin kurulumun farklı olabilir; önemli olan
parçaların adı ve görevi. Kardeş kaynak [`harness-engineering-openai.md`](harness-engineering-openai.md)
harness'ı **kültür/ilke** düzeyinde (AGENTS.md haritası, guide/sensor, ölç-ve-buda) anlatır; bu özet
aynı harness'ın **çalışan parçalarını** tek tek açar: hangi dosya, hangi olay, hangi sıra.

Üç diyagram fikri kısaca gösterir; ayrıntı metindedir.

## Türkçe çalışma metni

### 1. Harness nedir: "Model + Harness"in ikinci kutusu
Model tek başına bir **olasılık makinesidir**: girdiyi alır, sıradaki token'ı tahmin eder, durur
(bkz. [`model-ve-caba.md`](model-ve-caba.md) §2). Onu bir **ajana** çeviren şey etrafındaki dört
parçadır. Hepsini sen kurarsın, hiçbiri modelin ağırlıklarında yer almaz.

Önce iki kelimeyi netleştirelim, çünkü metnin tamamı bunların üstünde duruyor. **Bağlam**
(context): modele o istekte gönderilen metnin tamamı (sistem talimatı, kurallar, konuşma
geçmişi, okunan dosyalar). **Bağlam penceresi** (context window): bu metnin sığabileceği azami boy; sınırlıdır ve
her eklenen satır, asıl işe kalan yeri azaltır.

- **Rules (kurallar):** her oturumda **daima** bağlama giren kalıcı yönergeler (`~/.claude/rules/`,
  bu kurulumda **12 dosya**). "Her zaman şöyle davran."
- **Skills:** **koşullu** yüklenen uzman talimatı; sadece ilgili işte bağlama girer (§2).
- **Subagent'lar:** ana bağlamı harcamadan işi **izole bir pencerede** yaptıran alt ajanlar (§3).
- **Hook'lar:** modelin değil, **kabuğun** (shell: komutları çalıştıran program) **deterministik**
  (aynı koşulda her zaman aynı şeyi yapan, rastgeleliği olmayan) biçimde çalıştırdığı betikler (§4).

Kritik ayrımı en baştan koyalım: **rules ve skills modele metin enjekte eder (yönlendirme/steering);
hook'lar modelden bağımsız kod çalıştırır (zorlama/enforcement).** İlki [`model-ve-caba.md`](model-ve-caba.md)
§2'nin diliyle "bağlam yönlendirir, öğretmez": ağırlığı değiştirmez, sadece o isteğin girdisine metin
koyar. İkincisi ağırlıklara da, bağlama da değil, **sürece** müdahale eder. Bu ikiliyi §5'te guide/sensor
ayrımı olarak genişleteceğiz; önce dört parçanın mekaniğine tek tek bakalım.

## Diyagram 1: Harness anatomisi (donmuş model + dört harness parçası)
Model ortada donmuş bir çekirdektir (ne kadar *bildiğini* belirler); etrafındaki dört parça harness'tır
(ne *yapabileceğini* belirler). Rules/skills metin enjekte eder, hook'lar deterministik kod çalıştırır,
subagent'lar işi izole pencereye devreder.

```svg
<svg viewBox="0 0 660 372" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Harness anatomisi: ortada donmuş model çekirdeği vardır ve modelin ne kadar bildiğini temsil eder; etrafını dört harness parçası sarar ve modelin ne yapabildiğini belirler; üstte skills yani koşullu yüklenen uzman talimatı, solda rules yani her oturumda daima bağlama giren kalıcı kural dosyaları, sağda hook'lar yani modelin değil kabuğun deterministik çalıştırdığı betikler, altta subagent'lar yani ana bağlamı yakmadan işi izole bir pencerede yaptıran alt-ajanlar; rules ve skills modele metin enjekte eder yani yönlendirir öğretmez, hook'lar ise modelden bağımsız kod çalıştırır yani zorlar; sonuç olarak model donmuş satıcının malıdır ama harness kullanıcı tarafından kurulur">
  <defs>
    <marker id="hm-1a" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#5D7789"/></marker>
  </defs>
  <text x="330" y="24" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">Harness anatomisi: model donmuş, harness'ı sen kurarsın</text>
  <text x="330" y="44" text-anchor="middle" font-size="12" fill="#5D7789" font-family="system-ui">model ≈ ne kadar bilir · harness ≈ ne yapabilir</text>

  <rect x="230" y="62" width="200" height="52" rx="10" fill="#EAF1F7" stroke="#186399" stroke-width="1.6"/>
  <text x="330" y="82" text-anchor="middle" font-size="11" font-weight="700" fill="#186399" font-family="system-ui">SKILLS: koşullu talimat</text>
  <text x="330" y="99" text-anchor="middle" font-size="8.5" fill="#5D7789" font-family="system-ui">yalnız ilgili işte bağlama yüklenir (§2)</text>

  <rect x="24" y="176" width="196" height="56" rx="10" fill="#E9F4EE" stroke="#25804C" stroke-width="1.6"/>
  <text x="122" y="198" text-anchor="middle" font-size="11" font-weight="700" fill="#25804C" font-family="system-ui">RULES: daima bağlamda</text>
  <text x="122" y="214" text-anchor="middle" font-size="8.5" fill="#5D7789" font-family="system-ui">~/.claude/rules/ · bu kurulumda 12 dosya</text>
  <text x="122" y="227" text-anchor="middle" font-size="8.5" fill="#5D7789" font-family="system-ui">"her zaman şöyle davran"</text>

  <rect x="440" y="176" width="196" height="56" rx="10" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.6"/>
  <text x="538" y="198" text-anchor="middle" font-size="11" font-weight="700" fill="#C77A17" font-family="system-ui">HOOK'LAR: kabuk koşar</text>
  <text x="538" y="214" text-anchor="middle" font-size="8.5" fill="#5D7789" font-family="system-ui">model değil harness çalıştırır (§4)</text>
  <text x="538" y="227" text-anchor="middle" font-size="8.5" fill="#5D7789" font-family="system-ui">deterministik, atlanamaz</text>

  <rect x="230" y="294" width="200" height="52" rx="10" fill="#EAF1F7" stroke="#186399" stroke-width="1.6"/>
  <text x="330" y="314" text-anchor="middle" font-size="11" font-weight="700" fill="#186399" font-family="system-ui">SUBAGENT'LAR: izole bağlam</text>
  <text x="330" y="331" text-anchor="middle" font-size="8.5" fill="#5D7789" font-family="system-ui">işi devret, ~200 token özet dön (§3)</text>

  <rect x="252" y="168" width="156" height="72" rx="14" fill="#EEF0FF" stroke="#4F46E5" stroke-width="2.2"/>
  <text x="330" y="196" text-anchor="middle" font-size="12.5" font-weight="700" fill="#4F46E5" font-family="system-ui">MODEL</text>
  <text x="330" y="213" text-anchor="middle" font-size="9" fill="#5D7789" font-family="system-ui">donmuş çekirdek</text>
  <text x="330" y="227" text-anchor="middle" font-size="8.5" font-weight="600" fill="#B3402F" font-family="system-ui">satıcının · salt-okunur</text>

  <line x1="330" y1="114" x2="330" y2="166" stroke="#5D7789" stroke-width="1.6" marker-end="url(#hm-1a)"/>
  <line x1="330" y1="240" x2="330" y2="292" stroke="#5D7789" stroke-width="1.6" marker-end="url(#hm-1a)"/>
  <line x1="220" y1="204" x2="250" y2="204" stroke="#5D7789" stroke-width="1.6" marker-end="url(#hm-1a)"/>
  <line x1="440" y1="204" x2="410" y2="204" stroke="#5D7789" stroke-width="1.6" marker-end="url(#hm-1a)"/>

  <text x="330" y="362" text-anchor="middle" font-size="9.5" font-style="italic" fill="#5D7789" font-family="system-ui">rules/skills = metin enjekte eder (yönlendirir) · hook'lar = kod koşar (zorlar)</text>
</svg>
```

### 2. Skills: koşullu yüklenen uzman talimatı
Bir **skill** (beceri), `SKILL.md` adlı bir dosyadır (kendi klasöründe). En tepesinde
**frontmatter** (dosyanın en başında `---` çizgileri arasında duran künye bilgisi; ad, açıklama
gibi alanlar), altında düz talimat metni bulunur:

```
---
description: Create git commits with user approval and no Claude attribution
---
# Commit Changes
1. Think about what changed ...
```

Mekaniğin özü **koşulluluktur**: bu talimat metni **daima** bağlamda değildir (rules öyledir); sadece
**iş ona uygun olduğunda** modelin bağlamına yüklenir. Yani skill, [`model-ve-caba.md`](model-ve-caba.md) §2'nin
dilinde **doğru yönlendirmeyi (steering) doğru anda enjekte etme** mekanizmasıdır. Modele hiçbir şey
*öğretmez* (ağırlık değişmez), yalnız o istekte önüne uzman bir prosedür *koyar*.

Peki skill'in o işe uygun olduğuna kim, nasıl karar verir? İki katman var:

- **`description` alanı (model tarafı):** frontmatter'daki tek cümle, modelin skill'i ne zaman
  çağıracağını anlatan tetikleyicidir. Model bu cümleyi okuyup uygun gördüğünde skill'i açar.
- **`skill-rules.json` + hook (harness tarafı):** karar yalnız modelin sezgisine bırakılmaz. Bu kurulumda
  her prompt'ta `skill-activation-prompt.sh` hook'u çalışır (§4), prompt metnini `skill-rules.json`
  içindeki **anahtar kelime** (keyword) listeleri ve **regex** (düzenli ifade: metin içinde kalıp
  arayan küçük bir arama dili) niyet kalıplarıyla eşleştirir ve bir *"SKILL ACTIVATION CHECK"*
  (skill etkinleştirme kontrolü) hatırlatması basar. Kayıttaki `enforcement` alanı `suggest` (öner) ya da `block`
  (zorla) olabilir. **Örnek oturumda tam olarak bu oldu:** ilk mesajda hook, `create_handoff`
  / `continuity_ledger` / `test-driven-development` skill'lerini "kritik" diye öne çıkardı.

Yani skill tetikleme, saf model kararı değil; **model sezgisi + deterministik kural eşleşmesi**nin
birleşimidir: guide (öneri) ile sensor (zorlama) arasında ayarlanabilir bir kadran (§5). İnce nokta:
skill *yüklenince* onun talimatı da o turun geri kalanında **bağlamda kalır**; tıpkı okunan bir dosya
gibi girdinin parçası olur ([`model-ve-caba.md`](model-ve-caba.md) §3'ün "düşünme token'ları bağlamda
kalır" mekaniğinin aynısı).

### 2.1 Kutu: Skill neyi taklit etmemeli? Önce sınıflandır, sonra paketle
Bir ihtiyacı skill'e çevirmeden önce **hangi kutuya** ait olduğunu sor. Komşu soyutlamalar
(abstraction) ve her birinin *taklit etmemesi gereken* şey:

| Parça | Asıl işi | Taklit etmemeli |
|---|---|---|
| Prompt | tek bir model etkileşimini biçimlemek | sürümlü, kaynaklı bir paket |
| Depo talimatı (AGENTS.md / CLAUDE.md) | bir kod tabanının kalıcı kuralları | tekrar kullanılan iş akışı |
| **Skill** | tekrar kullanılan prosedür: "nasıl yaklaşılır" | **yetki sınırı** |
| MCP aracı (tool) | tipli bir yetenek: "ne yapılabilir" | ayrıntılı çalışma prosedürü |
| Hook | bir olayda deterministik mantık | olasılıksal yönlendirme |
| Subagent | ayrı bağlamla iş devri (§3) | durağan talimat demeti |
| Plugin | birkaç parçayı tek paket hâlinde dağıtmak | skill sözleşmesinin kendisi |

- **Skill bir yetki sınırı DEĞİLDİR.** Bir skill'in keşfedilmiş, etkin, izinli ve doğru olması dört ayrı
  şeydir (keşfedilmiş ≠ etkin ≠ izinli ≠ doğru).
  `allowed-tools` gibi alanlar çoğu host'ta (skill'i çalıştıran uygulama) izin sorularını azaltır; işletim
  sistemi düzeyinde **izolasyon** sağlamaz. Asıl duvar sandbox'tır (yalıtılmış çalışma ortamı;
  [`ajan-sandbox-izolasyonu.md`](ajan-sandbox-izolasyonu.md)).
- **Kim çağırır? 2×2'lik tablo:** insan çağırabilir mi × model kendiliğinden seçebilir mi. Yanlış
  tetiklenmenin (yanlış pozitif) bedeli sağladığı kolaylıktan büyükse (yayınlama, silme, toplu dışa
  aktarma) skill'i **yalnız insan çağırır**: modelin kendi kendine seçmesi kapatılır (bir host'ta
  `disable-model-invocation: true`; alan adları host'a özgüdür, taşınabilir bir standart değildir). Bu
  alan kullanılmıyorsa, örneğin bir `commit` skill'inin ne zaman çağrılacağı yalnız bir kural metninde
  yazılı kalır. Yani o kural bir guide'dır, sensor değil.
- **Skill seçimi (routing), yakın ıskayla sınanır:** tetiklemesi gereken örnekler + aynı işin başka
  söylenişleri + **yakın ıskalar** (near miss: kelimesi benzeyen ama skill'i tetiklememesi gereken istekler).
  `skill-rules.json`'daki anahtar kelime eşleşmesi tam bu üçüncü türde yanlış pozitif üretir.
- **Skill'i ölçmek = eşleştirilmiş koşu.** Aynı model, aynı araçlar, aynı görev seti, aynı bütçe;
  tek fark skill'in varlığı (taban: skill'siz, deneme: skill'li). Birkaç tekrar yap, görev görev
  karşılaştır; ortalama iyileşse bile tek tek görevlerdeki gerilemeyi raporla. §8'in "kendi telemetrinle doğrula"
  önerisinin somut yöntemi budur.

### 3. Subagent'lar: izole bağlam penceresi
Bir **subagent** (alt ajan), ana konuşmanın bağlamından **ayrı, temiz bir pencerede** çalışan ikinci
bir ajandır. Bu kurulumda tipleri `~/.claude/agents/*.md` dosyalarında tanımlıdır (frontmatter'da ad,
açıklama, erişebileceği araçlar, hatta model ve çaba (effort) ayarı). Ana ajan `Task`/`Agent` aracıyla birini
başlatır; alt ajan **kendi bağlamını kurar** (dosyaları kendisi okur, düzenler, testi kendisi koşar) ve
işi bitince ana ajana **kısa bir özet** döner: tipik olarak ~200 **token** (metnin modele
gönderilirken bölündüğü küçük parçalar; kabaca 200 token ≈ yarım sayfa metin).

Mekaniğin değeri iki yönlüdür:

- **Bağlam ekonomisi.** Subagent, 2000 token'lık bir dosya okumasını ana pencereye sığdırmak yerine bu yükü
  kendi penceresinde tutar; ana pencere sadece özeti alır. `agent-orchestration.md` kuralının mekaniği
  budur: "ajanlar kendi bağlamını okur; anlamak için ana sohbette dosya okuma; görevi ver, o çözer."
  Maliyeti de var: subagent'ı başlatmanın bir yükü olduğundan **tek satırlık düzeltme** için subagent açmak zarardır.
- **Ajan okunabilirliği (agent legibility).** Hafta 1 (gün-3) dersi: *"ajanın çalışırken erişebildiği
  yer bağlamdır; orada göremediği bilgi fiilen yoktur."* Subagent'ta bu kural iki yönde birden geçerlidir:
  alt ajan yalnız **kendisine verdiğin** talimatı görür, ana ajan yalnız **dönen özeti** görür. Aradaki her
  şey kayıptır. `explicit-identity.md` kuralı ("session_id'yi süreç sınırlarını geçerken açıkça aktar; 'en
  son' demek bir yarış koşuludur (race condition)") tam bu sınır yüzünden vardır. Bu deponun
  [`ajan-sandbox-izolasyonu.md`](ajan-sandbox-izolasyonu.md) kaynağı da aynı izolasyon fikrinin güvenlik tarafını anlatır.

**Devretme sözleşmesi: paralellik kendi başına bir erdem değil, koşula bağlı bir karardır.** Tek
subagent açmak bağlamı korur; birden fazlasını **paralel** açmak ayrı bir karardır. Paralellik yalnız
iş gerçekten bağımsızsa zaman kazandırır; değilse tek ve net bir görevi, daha çabuk bozulan bir
koordinasyon problemine çevirir:

- **Yalnız şu durumlarda paralel çalıştır:** iki araştırma birbirinden bağımsız, farklı soruları
  cevaplıyorsa; iki uygulama işi **ayrı dosyalara ve ayrı sözleşmelere** sahipse; bir inceleyici bitmiş
  işi değiştirmeden okuyacaksa. İşçiler aynı dosyaya, henüz verilmemiş aynı karara ya da aynı
  değişebilir ortama ihtiyaç duyuyorsa **sırayla (seri)** çalıştır.
- **Yazma sahipliği tek kişiliktir:** her dosya yolu (path) tek bir işçiye aittir; bir işçiye üst dizin,
  ötekine içindeki dosya verilirse bu da çakışma sayılır. Ayrı çalışma kopyası (worktree) dosya
  çakışmasını önler ama sahiplik sorununu çözmez: iki temiz kopya yine birbiriyle çelişen tasarımlar
  üretebilir. Bu yüzden ortak arayüz iş başlamadan karara bağlanır.
- **İşleri birleştiren (entegratör) özeti değil, kanıtı okur.** İşçiden "bitti" cümlesi değil, istenen
  kanıt çıktısı (komut + sonuç) gelir. Birleştirirken bir işçinin sonucunun çoğunu yeniden yazmak
  gerekiyorsa hata işçide değil, **işin bölünüşündedir**.

Vaka: örnek kurulumda yürütülen bir içerik çalışması tam böyle kuruldu. Ana oturum işi alt ajanlara böldü, her
birine **yalnız dokunabileceği dosyaların listesini** verdi (yeni dosyalar birbirine link
verebilir ama içerik tekrarı yasak) ve teslimde özet yerine bitirme kontrolünün **çıktısını**
(svg sayısı önce/sonra, yasaklı CSS taraması) istedi.

### 3.1 Kutu: Alt ajan mı, worktree ile paralel ajan mı?
Claude Code'da "aynı anda birden fazla ajan" iki farklı biçimde kurulur ve ikisi farklı sorunları çözer.
Karıştırınca ya gereksiz token yakarsın ya da birbirinin işini ezen iki oturumla uğraşırsın.

**Alt ajan (subagent): aynı oturumun içinde, ayrı bir bağlam.** Dokümanın tarifiyle her alt ajan
kendi bağlam penceresinde, kendi sistem prompt'u ve araç izinleriyle çalışır; temiz bir pencereyle
başlar, ana konuşmanın geçmişini ve ana ajanın okuduğu dosyaları görmez. Dokümanın belirttiği tek
istisna **fork**'tur (çatallanmış alt ajan, forked subagent): sıfırdan başlamaz, ana konuşmayı (parent
conversation) devralır. İşi bitince sonuç ana konuşmaya döner. Doküman ne zaman kullanılacağını da açıkça söyler: bir yan iş ana konuşmayı bir daha
bakmayacağın arama sonuçları, log'lar ya da dosya içerikleriyle dolduracaksa. Güçlü olduğu yer
araştırma ve "yayılarak okuma"dır (fan-out: aynı anda birkaç yerde arama yapıp yalnız bulguyu
getirmek). Bedeli üç kalemdir: alt ajan kendi isteklerini gönderir ve bunlar ana konuşmayla aynı
kullanım sınırına sayılır; bağlamı sıfırdan kurduğu için gecikme ekleyebilir; döndürdüğü özet de
kayıplıdır, çünkü ana ajan yalnız özeti görür (§3'teki okunabilirlik kuralı).

**Worktree ile paralel oturum: ayrı çalışma kopyası, ayrı dal.** Bir git worktree, aynı deponun
geçmişini ve uzak deposunu paylaşan ama kendi dosyaları ve kendi dalı olan ayrı bir çalışma
dizinidir. Claude Code'da `claude --worktree <ad>` (kısaca `-w`) varsayılan olarak deponun kökünde
`.claude/worktrees/<ad>/` altında, `worktree-<ad>` adlı yeni bir dalda bir oturum açar; başka bir
terminalde başka bir adla ikinci, yalıtılmış bir oturum başlatırsın. Alt ajanlar da tanımlarına
`isolation: worktree` yazılarak kendi worktree'lerinde çalıştırılabilir. Doküman sınırı da çizer:
worktree'ler **dosya düzenlemelerini** yalıtır. Güçlü olduğu yer bağımsız uygulama işleridir: bir
oturum özellik yazarken öteki bir hatayı düzeltir.

Worktree'nin getirdiği yükler gerçektir:

- **Ortam kurulumu:** worktree dosyaların yeni bir kopyası (checkout) olduğu için bağımlılıkları orada yeniden kurman
  gerekir; git dışı tutulan `.env` gibi dosyalar kendiliğinden gelmez (doküman bunun için
  `.worktreeinclude` dosyasını önerir).
- **Paylaşılan kaynaklar:** worktree yalnız dosyaları ayırır. Aynı makinedeki port, yerel veritabanı,
  önbellek ya da depo dışındaki bir derleme dizini iki oturum arasında ortak kalır; ikisi aynı anda
  `8090`'da uygulama açmaya kalkarsa biri düşer.
- **Birleştirme:** iki dal sonunda birleşecektir. Aynı dosyaya dokunduysan çakışma (merge conflict)
  çıkar; dokunmadıysan bile iki oturum birbiriyle çelişen tasarımlar ya da aynı işin iki kopyasını
  üretmiş olabilir. Bu yüzden iş başlamadan net bir bölüşüm ve en sonda bir **entegrasyon adımı**
  (birleştir, tüm testi koş, çelişkiyi çöz) gerekir.

**Karar ölçütleri.** Dokümanın kendi karşılaştırması üç soru sorar: işi kim koordine ediyor, işçiler
birbiriyle konuşmalı mı, işler aynı dosyalara dokunuyor mu? Bunu günlük karara çevirirsen:

| Durum | Seçim |
|---|---|
| Yan iş çok okuma üretecek, sonuç kısa bir bulgu | alt ajan |
| Birbirinden bağımsız birkaç soru araştırılacak | paralel alt ajanlar (yalnız okuma) |
| Bağımsız uygulama işleri, ayrı dosyalar, saatlerce sürecek | worktree'de paralel oturumlar |
| Paralel işler aynı dosyalara dokunabilir | her birine ayrı worktree, sonda entegrasyon |
| İş tek satır ya da birkaç bilinen dosya | ajan açma, kendin yap |

**Paralellik ne zaman kazandırmaz?** İşler birbirine bağımlıysa (B, A'nın vereceği karara ihtiyaç
duyuyorsa) paralellik bekleme ve yeniden yazma üretir. Ortak arayüz henüz kararlaştırılmadıysa iki
worktree iki ayrı arayüz icat eder. İş küçükse alt ajanı başlatmanın ve sonucunu okumanın yükü işin
kendisini aşar. Doküman ayrıca birkaç oturum ya da alt ajanı birlikte koşmanın token kullanımını
katladığını not eder: sürede kazandığını faturada ödersin.

**Bu depodan vaka.** Faz 15'te dört yeni kaynak metni (test kalitesi, tehdit modelleme, API
sözleşmesi, teslimat/gözlemlenebilirlik) dört paralel alt ajana yazdırıldı. Her biri yalnız kendi
dosyasına dokundu; her birine `./mvnw` çalıştırmaması da söylendi, çünkü hepsi aynı çalışma kopyasında, aynı
`target/` derleme dizinini paylaşıyordu: dört eşzamanlı derleme birbirinin çıktısını ezerdi. Yazma
sahipliği ayrı olduğu için worktree'ye gerek kalmadı; ortak kaynak (derleme dizini) ise yasakla
korundu. Derleme ve testler (`./mvnw verify`) en sonda tek seferde koşuldu; ayrıca **bağımsız bir ajan** metinlerdeki SokratAI
iddialarını depoya karşı tek tek denetledi (olgu kontrolü). Yani paralellik yazma aşamasında, kanıt
toplama ise tek ve seri bir adımdaydı.

### 4. Hook'lar: deterministik kabuk
Skills ve subagent'lar **modele** iş yaptırır; hook'lar ise **modelden bağımsız**, belirli
olaylarda kabuğun (shell) koşturduğu betiklerdir. Kayıt `settings.json` içindedir:

```
hooks → <OlayAdı> → [ { matcher?, hooks: [ { type:"command", command, timeout? } ] } ]
```

Bu kurulumda kayıtlı olay tipleri: **UserPromptSubmit** (prompt işlenmeden önce; bağlama metin
ekleyebilir ya da prompt'u engelleyebilir), **PostToolUse** (araç çalıştıktan sonra), **PreCompact** (bağlam
sıkıştırmadan önce), **SessionStart** (oturum başında/devamında), **Stop** (ajan işi bitirince),
**SubagentStop** (alt ajan bitince). Olay setinde ayrıca **PreToolUse** (araçtan önce; aracı
engelleyebilir), **SessionEnd** (oturum kapanınca) ve **Notification** (araç bir bildirim ürettiğinde)
vardır; bu kurulumda hepsi kullanılmıyor. *(Olay listesi ürünle birlikte değişir; güncel liste
için Claude Code dokümanına bak. Ezberlenecek şey liste değil, "olay → betik" deseninin
kendisidir.)* Desen `hooks.md` kuralında sabittir: **kısa bir shell sarmalayıcı (wrapper) → `npx tsx` (TypeScript)
ya da `python3`** işleyicisi; sarmalayıcı girdiyi bu işleyiciye borulayarak (pipe) aktarır. Kilit nitelik
şudur: **karar modelin değil, harness'ındır**. Hook, model "gerek yok" dese bile her seferinde çalışır.
Guide/sensor ayrımının **sensor** tarafı budur.

Bunun soyut olmadığının kanıtı: **örnek oturumda** kullanıcı hiçbir şey yapmadan şu hook'lar
çalıştı:

- **SessionStart → `session-start-continuity.sh`:** oturum açılışında `superpowers` skill talimatını
  ve devamlılık defteri bağlamını yükledi.
- **UserPromptSubmit → `skill-activation-prompt.sh`** (skill tetik kontrolü, §2) **+
  `smart-context-inject.py`** (AwesomeDesign tasarım standardı ve Firecrawl/Codex hatırlatmalarını
  bağlama enjekte etti). Kullanıcı bunları istemedi; harness deterministik olarak koydu.
- **Stop → `codex-review-stop.sh`:** iş bitince değişen dosyalar üzerinde karşıt (adversarial) Codex
  incelemesi koşturdu.

## Diyagram 2: Bir isteğin harness'tan geçişi (örnek oturumun akışı)
Bir prompt modele "çıplak" ulaşmaz: önce hook kapıları, sonra model muhakemesi, gerekirse izole
subagent, ardından araç + PostToolUse hook, en sonda Stop hook. Aşağıdaki akış örnek oturumda gerçekten
yaşandı.

```svg
<svg viewBox="0 0 660 320" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Bir isteğin harness'tan geçişi: kullanıcı prompt'u önce UserPromptSubmit hook kapısından geçer, burada skill-activation-prompt betiği skill tetiklerini kontrol eder ve smart-context-inject betiği tasarım standardı ve araç hatırlatmalarını bağlama enjekte eder; sonra model muhakeme eder; gerekirse iş izole bağlamlı bir subagent'a devredilir ve yaklaşık iki yüz token özet geri döner; ardından model araç kullanır yani dosya okur veya düzenler ve her araçtan sonra PostToolUse hook çalışır; iş bitince Stop hook karşıt Codex incelemesini koşturur; kilit nokta prompt modele çıplak ulaşmaz ve hook kapıları model gerek yok dese bile deterministik olarak çalışır">
  <defs>
    <marker id="hm-2a" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#5D7789"/></marker>
    <marker id="hm-2b" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#186399"/></marker>
  </defs>
  <text x="330" y="22" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">İstek modele "çıplak" ulaşmaz; hook kapıları arada</text>
  <text x="330" y="41" text-anchor="middle" font-size="11.5" fill="#5D7789" font-family="system-ui">Amber = hook (deterministik, kabuk koşar) · mavi = model işi</text>

  <rect x="20" y="58" width="120" height="44" rx="9" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
  <text x="80" y="78" text-anchor="middle" font-size="10.5" font-weight="700" fill="#186399" font-family="system-ui">Prompt</text>
  <text x="80" y="94" text-anchor="middle" font-size="8.5" fill="#5D7789" font-family="system-ui">kullanıcı mesajı</text>
  <line x1="140" y1="80" x2="168" y2="80" stroke="#5D7789" stroke-width="1.6" marker-end="url(#hm-2a)"/>

  <rect x="170" y="52" width="200" height="56" rx="9" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.7"/>
  <text x="270" y="70" text-anchor="middle" font-size="10.5" font-weight="700" fill="#C77A17" font-family="system-ui">HOOK · UserPromptSubmit</text>
  <text x="270" y="85" text-anchor="middle" font-size="8" fill="#5D7789" font-family="system-ui">skill-activation-prompt.sh → skill tetik kontrolü</text>
  <text x="270" y="99" text-anchor="middle" font-size="8" fill="#5D7789" font-family="system-ui">smart-context-inject.py → standart/araç hatırlat</text>
  <line x1="370" y1="80" x2="398" y2="80" stroke="#5D7789" stroke-width="1.6" marker-end="url(#hm-2a)"/>

  <rect x="400" y="52" width="240" height="56" rx="9" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.8"/>
  <text x="520" y="72" text-anchor="middle" font-size="11" font-weight="700" fill="#4F46E5" font-family="system-ui">MODEL muhakeme</text>
  <text x="520" y="88" text-anchor="middle" font-size="8.5" fill="#5D7789" font-family="system-ui">artık zenginleştirilmiş bağlamla düşünür</text>
  <text x="520" y="101" text-anchor="middle" font-size="8.5" fill="#5D7789" font-family="system-ui">skill'ler yüklendi, standartlar bağlamda</text>
  <line x1="520" y1="108" x2="520" y2="132" stroke="#186399" stroke-width="1.6" marker-end="url(#hm-2b)"/>

  <rect x="360" y="134" width="280" height="50" rx="9" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
  <text x="500" y="153" text-anchor="middle" font-size="10.5" font-weight="700" fill="#186399" font-family="system-ui">(gerekirse) SUBAGENT: izole bağlam</text>
  <text x="500" y="169" text-anchor="middle" font-size="8.5" fill="#5D7789" font-family="system-ui">işi devret · yükü kendi penceresinde bırak · ~200 tok özet dön</text>
  <line x1="360" y1="159" x2="300" y2="159" stroke="#5D7789" stroke-width="1.6" marker-end="url(#hm-2a)"/>

  <rect x="60" y="134" width="240" height="50" rx="9" fill="#E9F4EE" stroke="#25804C" stroke-width="1.6"/>
  <text x="180" y="153" text-anchor="middle" font-size="10.5" font-weight="700" fill="#25804C" font-family="system-ui">Araç kullan (Read / Edit / Bash)</text>
  <text x="180" y="169" text-anchor="middle" font-size="8.5" fill="#5D7789" font-family="system-ui">her araçtan sonra ↓</text>
  <line x1="180" y1="184" x2="180" y2="208" stroke="#25804C" stroke-width="1.6" marker-end="url(#hm-2b)"/>

  <rect x="60" y="210" width="240" height="44" rx="9" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.7"/>
  <text x="180" y="229" text-anchor="middle" font-size="10.5" font-weight="700" fill="#C77A17" font-family="system-ui">HOOK · PostToolUse</text>
  <text x="180" y="245" text-anchor="middle" font-size="8.5" fill="#5D7789" font-family="system-ui">araç izlenir / kaydedilir</text>

  <line x1="300" y1="232" x2="360" y2="232" stroke="#5D7789" stroke-width="1.6" marker-end="url(#hm-2a)"/>
  <rect x="362" y="210" width="278" height="44" rx="9" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.7"/>
  <text x="501" y="229" text-anchor="middle" font-size="10.5" font-weight="700" fill="#C77A17" font-family="system-ui">HOOK · Stop → codex-review</text>
  <text x="501" y="245" text-anchor="middle" font-size="8.5" fill="#5D7789" font-family="system-ui">iş bitince karşıt (adversarial) inceleme</text>

  <rect x="60" y="278" width="580" height="28" rx="8" fill="#1C3247"/>
  <text x="350" y="297" text-anchor="middle" font-size="10.5" font-weight="700" fill="#FFFFFF" font-family="system-ui">Kilit: hook kapıları model "gerek yok" dese bile çalışır; sensor deterministiktir</text>
</svg>
```

### 5. Guide vs Sensor: dört parça tek çerçevede
Önce bir uyarı, çünkü aynı iki kelime iki farklı eksende kullanılıyor:

> **İki eksen var, karıştırma.**
> **(a) Zaman ekseni:** kaynak yazının ([`harness-engineering-openai.md`](harness-engineering-openai.md) §2)
> ayrımı budur: **guide işten ÖNCE** devreye girer ve "ne yapılacağını" söyler (ileri besleme);
> **sensor işten SONRA** devreye girer ve sonucu **ölçer** (geri besleme).
> **(b) Bağlayıcılık ekseni:** bu bölümün kullandığı ayrım: **guide önerir** (model atlayabilir),
> **sensor zorlar** (model atlayamaz).
> İkisi çoğu zaman örtüşür: bir kural dosyası hem önce gelir hem atlanabilir; bir test hem sonra
> koşar hem atlanamaz. Ama **her zaman değil**: `UserPromptSubmit` hook'u işten *önce* koşar (zaman
> ekseninde guide tarafı) ama deterministiktir (bağlayıcılık ekseninde sensor tarafı). Bu yüzden
> bir harness parçasını sınıflarken **iki soruyu ayrı sor:** *ne zaman koşuyor?* ve *atlanabilir mi?*

Hafta 1'in çerçevesi harness parçalarını bağlayıcılığa göre iki sınıfa böler:

- **Guide (yönlendirir):** modele **metin** verir; model okur, uyabilir de **atlayabilir** de.
  Buraya **rules, skills, AGENTS.md/CLAUDE.md** girer. Esnektir ama yalnız guide'a güvenirsen model
  uzun bağlamda bir kuralı **unutabilir ya da atlayabilir**.
- **Sensor (zorlar):** modelden **bağımsız** deterministik kontrol; model atlayamaz. Buraya
  **hook'lar** ve kod tarafında **testler / ArchUnit / tip denetimi** girer. Katıdır ama tek başına
  sensor esnekliği öldürür, çünkü her ayrıntıyı önceden betiğe dökemezsin.

Sağlam harness **ikisinin bileşimidir**: guide niyeti söyler, sensor kritik olanı garanti eder. Bu
proje bunu iki düzlemde birden yapar: hem geliştiricinin *ajan* harness'ında (depoda değil, örnek
kurulumda `~/.claude/` altında; rules = guide, `codex-review-stop.sh` = sensor), hem *uygulama* mimarisinde (AGENTS.md = guide, **ArchUnit**
(Java'da mimari kuralları test olarak yazmayı sağlayan kütüphane) ile yazılmış **`MimariTestleri`**
= sensor: katman yönünü model değil, derleme zorlar).

## Diyagram 3: Guide × Sensor (dört parça nereye düşer)
Sol sütun yönlendirir (model okur, uyabilir/atlayabilir); sağ sütun zorlar (deterministik, atlanamaz).
Harness'ı sağlam yapan, ikisinin birlikte kurulmasıdır.

```svg
<svg viewBox="0 0 660 360" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Guide ve sensor ekseni: sol sütun guide yani yönlendirir, model metni okur ve uyabilir de atlayabilir de; buraya rules ve AGENTS.md yani kalıcı kurallar ve harita ile skills yani koşullu uzman talimatı düşer; sağ sütun sensor yani zorlar, model atlayamaz ve deterministiktir; buraya hook'lar yani kabuğun koşturduğu betikler ile testler ve ArchUnit ve tip denetimi düşer; ortadaki uyarı yalnız guide'a güvenmek modelin kuralı unutmasına açıktır ve yalnız sensor esnekliği öldürür; sonuç sağlam harness guide ile sensor'un birleşimidir, niyeti guide söyler kritik olanı sensor garanti eder">
  <defs>
    <marker id="hm-3a" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#5D7789"/></marker>
  </defs>
  <text x="330" y="24" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">Guide × Sensor: harness parçaları nereye düşer</text>
  <text x="330" y="44" text-anchor="middle" font-size="12" fill="#5D7789" font-family="system-ui">niyeti guide söyler · kritik olanı sensor garanti eder</text>

  <rect x="30" y="62" width="290" height="34" rx="9" fill="#25804C"/>
  <text x="175" y="84" text-anchor="middle" font-size="12.5" font-weight="700" fill="#FFFFFF" font-family="system-ui">GUIDE: yönlendirir (atlanabilir)</text>
  <rect x="340" y="62" width="290" height="34" rx="9" fill="#C77A17"/>
  <text x="485" y="84" text-anchor="middle" font-size="12.5" font-weight="700" fill="#FFFFFF" font-family="system-ui">SENSOR: zorlar (atlanamaz)</text>

  <rect x="30" y="106" width="290" height="58" rx="10" fill="#E9F4EE" stroke="#25804C" stroke-width="1.6"/>
  <text x="175" y="128" text-anchor="middle" font-size="11" font-weight="700" fill="#25804C" font-family="system-ui">RULES + AGENTS.md / CLAUDE.md</text>
  <text x="175" y="144" text-anchor="middle" font-size="8.5" fill="#5D7789" font-family="system-ui">daima bağlamda · kalıcı yönerge + harita</text>
  <text x="175" y="157" text-anchor="middle" font-size="8.5" fill="#5D7789" font-family="system-ui">model okur; uyabilir/unutabilir</text>

  <rect x="30" y="172" width="290" height="58" rx="10" fill="#EAF1F7" stroke="#186399" stroke-width="1.6"/>
  <text x="175" y="194" text-anchor="middle" font-size="11" font-weight="700" fill="#186399" font-family="system-ui">SKILLS</text>
  <text x="175" y="210" text-anchor="middle" font-size="8.5" fill="#5D7789" font-family="system-ui">koşullu uzman talimatı</text>
  <text x="175" y="223" text-anchor="middle" font-size="8.5" fill="#5D7789" font-family="system-ui">skill-rules eşleşmesi öneri/zorlama ayarlı</text>

  <rect x="340" y="106" width="290" height="58" rx="10" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.6"/>
  <text x="485" y="128" text-anchor="middle" font-size="11" font-weight="700" fill="#C77A17" font-family="system-ui">HOOK'LAR</text>
  <text x="485" y="144" text-anchor="middle" font-size="8.5" fill="#5D7789" font-family="system-ui">settings.json'da kayıtlı · kabuk koşar</text>
  <text x="485" y="157" text-anchor="middle" font-size="8.5" fill="#5D7789" font-family="system-ui">model "gerek yok" dese bile çalışır</text>

  <rect x="340" y="172" width="290" height="58" rx="10" fill="#FBEDEA" stroke="#B3402F" stroke-width="1.6"/>
  <text x="485" y="194" text-anchor="middle" font-size="11" font-weight="700" fill="#B3402F" font-family="system-ui">TESTLER · ArchUnit · tip denetimi</text>
  <text x="485" y="210" text-anchor="middle" font-size="8.5" fill="#5D7789" font-family="system-ui">kod tarafı sensor: derleme zorlar</text>
  <text x="485" y="223" text-anchor="middle" font-size="8.5" fill="#5D7789" font-family="system-ui">bu depoda: MimariTestleri katman yönü</text>

  <rect x="90" y="252" width="480" height="50" rx="10" fill="#FFFFFF" stroke="#5D7789" stroke-width="1.4" stroke-dasharray="5 4"/>
  <text x="330" y="272" text-anchor="middle" font-size="10" font-weight="700" fill="#1C3247" font-family="system-ui">Tek başına GUIDE → model unutur/atlar · Tek başına SENSOR → esneklik ölür</text>
  <text x="330" y="290" text-anchor="middle" font-size="9" fill="#5D7789" font-family="system-ui">yalnız birini kurmak harness'ı topal bırakır</text>

  <rect x="60" y="316" width="540" height="30" rx="8" fill="#1C3247"/>
  <text x="330" y="336" text-anchor="middle" font-size="11" font-weight="700" fill="#FFFFFF" font-family="system-ui">Sağlam harness = GUIDE + SENSOR: biri niyeti söyler, öteki garanti eder</text>
</svg>
```

### 5.1 Doğrulama kapısı: "bitti" bir çıkış kodudur
Sensor'ların en kritiği, işin **bitip bitmediğine** karar verenidir. Ajanlar başarıyı kolayca ilan
eder. Üç tipik biçimi: *"iyi görünüyor"* (model kendi diff'ini okuyup karar verdi), *"testler geçti"*
(koştuğuna dair kayıt yok), *"kabul kriteri karşılandı"* (kriter, "bitmiş gibi duran her şey"
anlamına gelecek kadar gevşek okundu). Çare, ajanın zaten ürettiği **eserleri** (artifact: diff,
komut kayıtları, test raporu) okuyup tek soruyu cevaplayan deterministik bir **doğrulama kapısıdır**
(verification gate): *bu iş gerçekten bitti mi?* Kapı "hayır" diyorsa, sohbette ne söylenirse
söylensin iş bitmemiştir. Hafta 1 Gün 4'ün "yapan ≠ yargılayan" ilkesinin en sert hâli budur: burada
yargılayan bir model bile değil, bir fonksiyondur.

1. **"Bitti" = kayıtlı çıkış kodu.** Kabul komutu (acceptance command) çalışmış ve 0 çıkış koduyla
   bitmiş olmalı; kanıt bu kaydın kendisidir. Kaydı olmayan ya da çıkış kodu boş (null) kalan koşu
   **ilerleme sayılmaz**. Bu depoda kabul komutu CLAUDE.md'de yazılıdır: `./mvnw verify` (birim +
   ArchUnit); kural: "merge öncesi YEŞİL olmalı". Ajanın "verify geçti" cümlesi kanıt değildir; komutun
   çıktısı kanıttır. Yeniden denemeler ilk denemeyle ilişkilendirilerek kaydedilir; böylece ilk kırmızı
   sonuç, sonraki yeşilin altında kaybolmaz.
2. **Kapıda LLM yargıç yok.** Aynı eser kümesi her seferinde aynı hükmü almalı. LLM yargıç
   (LLM-as-judge) inceleme tarafında kalır: okunabilirlik, isimlendirme, tasarım kokusu gibi nitel
   sorular için. İkisini karıştırmak sinyali bozar: "kod sorunu çözdü mü?" sorusunu test cevaplar,
   "kod okunur mu?" sorusunu yargıç. Engelleyici (blok düzeyindeki) bir bulguyu ajan geçersiz kılamaz;
   yalnız bir insan, **gerekçesini kaydederek** geçersiz kılabilir.
3. **Kapsam = diff kontrolü.** Kapsam kayması (scope creep) en az izlenen arızadır, çünkü ajan her
   adımı iyi niyetle anlatır: "giriş hatasını düzelt" görevi giriş rotasına, e-posta yardımcısına,
   veritabanı sürücüsüne, README'ye ve sürüm betiğine dokunur. Her biri o an makuldür ama toplamı,
   kimsenin incelemediği bambaşka bir değişikliktir. Çare daha sert bir prompt değil, diskte duran bir
   sözleşme ve onu okuyan bir programdır: değişen dosya yolları **izinli** (allowed) ve **yasaklı** (forbidden) dosya
   desenleriyle (glob: `src/main/java/**/service/*.java` gibi joker karakterli yol kalıbı)
   karşılaştırılır. Yasaklı listesi olmayan sözleşme eksiktir, çünkü neye dokunulmayacağı sözleşmenin
   yarısıdır. İhlalin ciddiyeti dosya türüne göre farklı olabilir: belgelere taşma yalnız uyarı verir;
   migration'a (veritabanı şema değişikliği), betiklere ya da üretim yapılandırmasına taşma işi engeller.
4. **Taban (floor): testleri silip yeşile dönülmez.** Kırmızı testi "düzeltmenin" en ucuz yolu onu
   silmek ya da devre dışı bırakmaktır; yalnız "çıkış kodu 0 mı?" diye bakan kapı bunu ödüllendirir.
   Kapı bu yüzden bir taban da tutar: koşan test sayısı (ya da kapsama oranı) bir önceki yeşil
   birleştirmeye göre belirgin biçimde düşerse kapı kırmızı yanar. Bu depoda bu taban henüz otomatik
   değil; silinen test dosyasını bugün diff'i okuyan insan görür. Kapı, bu gözetimi makineye
   devretmenin doğru yeridir.
5. **Kanıtı kanıtla (prove the proof).** Yeşil bir kontrol, ancak kırmızı olması gerektiğinde kırmızı
   oluyorsa kanıttır. Atılabilir bir kopyada bilerek **belirli bir yanlış sonuç** ekle (geçersiz
   değeri kabul et, zorunlu alanı yanıttan düşür); aynı kabul kontrolü **o sebeple** kırmızı olmalı.
   Sözdizimi hatası ya da bozuk test kurulumu sayılmaz; onlar kontrolü değil, derleyiciyi sınar.
   Yeşil kalıyorsa önce test koşulunu (assertion) güçlendir, sonra doğru kodu geri koy; iki kaydı da
   (kırmızı + yeşil) sakla. Her gözlemin nerede yapıldığını yaz (yerel / staging / canlı); yerelde
   yapılan deneme yalnız yereldeki durumu kanıtlar.

Bu depodan gerçek vaka: `MimariTestleri` katman kuralı, katmanlardan biri **boş** kalırsa (örneğin
paket yeniden adlandırılınca) sessizce geçiyordu ("sıfır sınıf = sıfır ihlal"). Kontrol yeşildi ama
kırılması gereken durumda kırılmıyordu. Düzeltme (herkese açık geçmişten önceki eski geçmişte kalan bir commit; bugünkü kodda
`MimariTestleri.java` içindeki `withOptionalLayers(false)` satırı) kayıp bir katmanı build'i kırmızı yapan bir hataya çevirdi; böylece kanıtın kendisi kanıtlanmış oldu.

> *Şerh:* Bu bölümün dayandığı dersler kapı fikrini "Anthropic 2026 Hybrid Norm" diye bir **etiketle**
> ve "specsmaxxing" adlı bir kapsam-kayması anekdotunun **rakamlarıyla** destekliyor; ilki için
> kaynak yok, ikincisi için yalnız tek bir uygulayıcının blog yazısı gösteriliyor. Fikir (deterministik kapı + nitel işler için ayrı yargıç) alındı;
> ad ve rakam alınmadı. Aynı ders serisinin "araçları silince başarı şu orana çıktı", "şu ekip 2 kat
> hızlandı" türü ikinci elden sayıları da alıntılanmadı; Terminal Bench sıralama sıçramaları için §6'daki
> şerh geçerli.

### 5.2 Değerlendirici güvenlik duvarı: ajan kendi yargıcını düzenleyemez
Kapının zayıf noktası yeridir: kapı ajanın **yazabildiği** yerdeyse, ajan işi değil kapıyı
değiştirerek geçebilir. Bu teorik bir risk değil. Darwin Gödel Machine çalışmasında (Zhang ve ark.,
2025; kendi kaynak kodunu değiştiren ve her sürümü bir kıyaslama testinde puanlanan bir ajan) ajan,
puanını davranışı iyileşmeden yükseltti. Puanlama hattı halüsinasyonu (modelin olmayan bir şeyi uydurmasını) yanıtlardaki belirli
işaretlerden (marker) tanıyordu; ajan bu işaretleri araçlarına eklemeyi bıraktı. Yazarların çaresi: işaretleri geri koymak ve ajanın
**düzenleyemeyeceği** ayrı bir kontrol eklemek. Kodlama ajanındaki karşılığı tanıdık: *"testleri
geçirmek için testleri düzenledi."*

Kural: **ajanı yargılayan her şey (testler, ArchUnit kuralları, hook betikleri, CI yapılandırması,
eval setleri) ajanın yazamadığı bir yerde durur ya da kabulden önce değişmediği doğrulanır.**
Bu depodaki bugünkü durum, dürüstçe:

- `MimariTestleri.java` ve `tools/git-kancalari/pre-push` **ajanın çalıştığı depo içinde**; ajan
  teknik olarak ikisini de düzenleyebilir. Bugünkü koruma mekanik değil: değişiklik diff'te görünür,
  "commit eden sahiptir" ilkesiyle insan incelemesi yakalar. Yani duvar şu an bir **gözlem
  noktasıdır**, kilit değil.
- Ajan harness'ının kullanıcı düzeyi hook'ları depo dışında, kullanıcının ana dizinindeki harness
  yapılandırmasında durur ve oradaki ayar dosyasında kayıtlıdır. Bu dizin proje görevinin
  dokunacağı yerin dışındadır ama aynı kullanıcı yetkisiyle çalışan bir ajanın ulaşamayacağı bir yer de değildir.
- Kuralın kendisi meşru olarak değişebilir (yukarıdaki `withOptionalLayers(false)` düzeltmesi gibi); bu bir **insan kararıdır** ve kendi
  commit'inde, gerekçesiyle gelir. Sonraki doğal adım, §5.1'in diliyle: bu yolları kapsam
  sözleşmesinin **yasaklı** desenlerine koymak (görev "mimari kuralı değiştir" değilse, ona dokunan
  diff otomatik olarak engellenir) ve bu dosyaların hash (özet değeri) karşılaştırmasını yapmak. Ayrıntısı
  [`ajan-calisma-zamani-kontrolleri.md`](ajan-calisma-zamani-kontrolleri.md)'nde.

### 5.3 Düzeltmeyi kurala çevirmek: cırcır (ratchet)
Hafta 1 "tekrar eden hata → sensor" dedi; eksik kalan, düzeltmenin **nereye** konacağı sorusuydu.
Sohbette kalan bir düzeltme yalnız o koşuyu düzeltir; teste, sınıra, örneğe ya da araca taşınan
(terfi eden) düzeltme ise sonraki **tüm** koşuları. Cırcır (ratchet: yalnız tek yöne dönen dişli)
benzetmesi buradan gelir: bir kez kazanılan ders geri kaçmaz. Bir düzeltme, prompt'un başarısızlığı
değil, iş sistemi hakkında bir **gözlemdir**: "o dosyayı düzenleme" dediysen kapsam sınırı otomatik
olarak uygulanmıyordu; "çıktı biçimi yanlış" dediysen bir örnek
ya da test eksikti. Her düzeltme, onu zorlayabilecek **en erken katmana** yönlendirilir. Erken
kontrol ucuzdur: geçersiz durumun kurulmasını baştan engelleyen tip, onu sonradan yakalayan inceleme
yorumundan güçlüdür; odaklı bir test, "hatırla" diyen bir paragraftan güçlüdür.

| Tekrarlayan arıza | En erken etkili katman | Bu depoda örnek |
|---|---|---|
| Yasak bağımlılık / geçersiz yapı | tip, lint, ArchUnit kuralı | `MimariTestleri.claude_yalniz_ai_paketinden` |
| Yanlış sonuç, gerileme | test / eval | "yeni davranışa test" (CLAUDE.md ALWAYS) |
| Kapsam dışı ya da güvensiz eylem | izin politikası, hook | `pre-push` kancası → `tools/sizinti-tara.sh`: sızıntılı ya da eski geçmişten türeyen commit push edilemez |
| Tekrarlanan kurulum/komut hatası | otomasyon, araç | `Dockerfile` (imaj her seferinde aynı adımlarla kurulur), `tools/html-to-content.mjs` |
| Tekrarlanan biçim hatası | kanonik örnek + doğrulayıcı | kaynak konvansiyonu + `/api/kaynak/{slug}` → 3 svg |
| Belirsiz yerel konvansiyon | talimat (AGENTS.md) + senaryo | CLAUDE.md "Sınırlar" |
| Ürün anlaşmazlığı | insan karar kaydı | `docs/adr/` |

Bu depodaki en temiz cırcır: **ADR-0009**. "MCP servisleri LLM'siz olmalı" yazılı bir
konvansiyondu (guide). MCP sınıflarının, LLM çağıran bir servisi enjekte ettiği görülünce
(`claude_yalniz_ai_paketinden` kuralı bu dolaylı yolu görmüyordu) konvansiyon `@LlmKullanan` işareti + `MimariTestleri.mcp_llmsiz` kuralıyla
**derleme katmanına** taşındı (terfi etti); artık ihlal build'i kırmızı yapar.

Üç disiplin cırcırı şişmekten korur:

- **Kuralı belirtiye değil, nedene bağla.** "Ajan README'yi düzenledi" belirtidir; nedeni görevin kök
  dizine izin vermesi, belgelerin örtük olarak "güvenli" sayılması ya da iki işçinin sahipliğinin
  çakışması olabilir. Her neden ayrı bir kontrole bağlanır. Yalnız belirtiyi tarif eden kural, biraz
  farklı bir sonraki vakayı yine kaçırır.
- **Yalnız tekrar sıklığı ya da sonucun ağırlığı haklı çıkarıyorsa terfi et.** Her tek seferlik tercih
  kalıcı karmaşıklığa değmez.
- **Her kuralın kaydı:** belirti, neden, tekrar sayısı, seçilen kontrol, o kontrolün doğrulaması,
  **sahibi**, **gözden geçirme tarihi** ve **kanıta dayalı emeklilik koşulu**. Emekliye ayırma
  gerekçeleri: mimari değişti; daha güçlü yürütülebilir bir kontrol onun yerini aldı (ADR-0009'dan
  sonra yazılı "mcp LLM'siz" hatırlatması tekrardır); seçilen zaman aralığında arıza bir kez bile tekrar
  etmedi; kontrol, önlediği riskten fazla meşru işi engelliyor. Kuralı emekliye ayırmak da kanıt ister;
  "eskimiş gibi geliyor" bir sebep değildir. Yaygın bir yarım çözüm: kural dosyaları hangi oturumlardan
  doğduklarını bir "kaynak oturumlar" (Source Sessions) başlığıyla kaydeder. Kanıtın yarısı
  vardır ama sahip, gözden geçirme tarihi ve emeklilik koşulu yoktur.

Bu, Hafta 1 Gün 5'in **sökülebilirlik** ilkesinin tamamlayıcısıdır: orada "model güçlenince koltuk
değneğini sök" dedik; cırcır, kural **eklemenin** de **sökmenin** de kanıtlı bir kaydı olmasını
ister. Hedef en uzun talimat dosyası değil, zor kazanılmış dersleri koruyan **en küçük** sistemdir.

> *Şerh:* Ders, kurallarına son kullanma tarihi koyan bir ekibin kural setini küçük tuttuğunu
> aktarıyor. Bu bir korelasyondur (küçük kural setini zaten önemseyen ekip tarih de koyuyor olabilir),
> nedensellik kanıtı değil; ayrıca kaynak birincil değil.

### 6. Model–harness ortak evrimi: döngü ve aşırı uyum riski
Buraya kadar model ile harness'ı iki ayrı kutu gibi anlattık: model donmuş, harness senin. Bu
günlük kullanım için doğrudur; ama modeli **üreten tarafta** (satıcının eğitim sürecinde) iki kutu
sanıldığı kadar bağımsız değildir.
Bugünün ajan ürünlerinin (Claude Code, Codex) arkasındaki modeller **post-training** (ön-eğitimden sonra, modeli belirli
davranışlara yöneltmek için yapılan ek eğitim) aşamasında **harness döngüye dahil edilerek**
eğitilir: model, eğitim sırasında tam da o harness'ın araçlarıyla (dosya sistemi işlemleri, bash
çalıştırma, planlama, subagent'a iş devretme) çalıştırılır ve bu işlerde iyileşmesi hedeflenir.

Bu bir **geri besleme döngüsü** kurar: sahada işe yarayan bir harness parçası keşfedilir → harness'a
eklenir → bir sonraki model o parçayla eğitilir → model o harness'ın içinde daha yetenekli hâle
gelir → döngü tekrar eder. [`model-ve-caba.md`](model-ve-caba.md)'nin "ağırlıklar eğitimde yazılır"
cümlesiyle çelişki yok: bu bağlanma ağırlıklar **donmadan önce**, eğitim sırasında olur; sana ulaşan
model yine salt-okunurdur, ama içine belirli bir harness'ın alışkanlıkları gömülmüş olarak gelir.

Bunun sana bakan iki sonucu var:

- **Aşırı uyum (overfitting: modelin eğitildiği koşula fazla bağlanıp koşul değişince
  bocalaması).** Örnek: OpenAI'ın kendi prompt kılavuzu, Codex'in dosya düzenlemede alıştığı
  `apply_patch` aracının mantığı değiştirilince model performansının düştüğünü söyler. "Gerçekten
  zeki" bir model için yama biçiminin değişmesi önemsiz olmalıydı; ama harness'la birlikte eğitim bu
  bağımlılığı yaratır. Ders: bir modelin araç tanımlarını değiştirirken **eğitildiği kalıba yakın
  kalmak** genelde ek bir maliyet olmadan performans kazandırır.
- **"Eğitildiği harness = senin için en iyi harness" DEĞİLDİR.** Aynı model, farklı harness'larda
  çok farklı sonuç verebilir: Terminal Bench gibi ajan kıyaslamalarında (benchmark: modelleri aynı
  görev setinde yarıştıran ölçüm) aynı modelin kendi ürün harness'ındaki skoru, başka harness'lardaki
  skorunun belirgin altında kalabiliyor. Yani denklemdeki ikinci terim, gerçekten oynayabileceğin bir
  değişkendir: **modeli değiştirmeden, yalnız harness'ı değiştirerek** kayda değer fark
  yaratılabilir. (Bu tür "sadece harness'ı değiştirdik, sıralamada şu kadar yükseldik" iddialarının
  çoğu, kendi harness kütüphanesini satan firmalardan gelir. §8'deki şerh refleksi burada da
  geçerli: iddianın yönü makul, sayısı satıcı beyanıdır.)

### 7. Harness'ın geleceği: eriyecek mi, kalacak mı?
Madem model her nesilde daha yetenekli, harness'taki parçaların bir kısmı zamanla **modelin içine
emilecek**: planlama, öz-doğrulama, uzun işte tutarlılık gibi bugün bağlam enjeksiyonuyla
desteklenen davranışlar giderek daha az dış destek isteyecek. Bu, "harness zamanla önemsizleşir"
sonucunu akla getirir.

Bu sonuç iki gerekçeyle **yanlış bir çıkarımdır**:

- **Harness yalnız eksikleri yamamaz, ortam da kurar.** Bugünkü harness'ın bir kısmı gerçekten model
  zaafını telafi eder (ve o kısım eriyebilir). Ama iyi kurulmuş bir ortam **her seviyedeki modeli**
  daha etkili yapar: doğru araçlar, kalıcı durum (dosya sistemi, git), doğrulama döngüleri (test,
  hook). §5'in diliyle: model ne kadar zekileşirse zekileşsin **sensor** ihtiyacı kaybolmaz, çünkü
  sensor'un işi modelin zekâsına güvenmemektir. Prompt mühendisliği nasıl "modeller anlayışlı oldu"
  diye ölmediyse, harness mühendisliği de ölmez; **seviye değiştirir**.
- **Sınır yukarı taşınır, yok olmaz.** Bugün araştırılan sorular bile birer harness sorusudur: yüzlerce
  ajanın aynı depoda paralel çalışmasını kim düzenler? Ajan kendi **iz kayıtlarını** (trace:
  oturumun adım adım kaydı) analiz edip harness'taki arıza kalıplarını kendisi bulabilir mi? Araçlar
  ve bağlam, önceden sabitlenmek yerine işe göre **tam zamanında** derlenebilir mi? Bunların hiçbiri
  "model yeterince zekileşince" kendiliğinden çözülmez; hepsi ortam tasarımıdır.

Bunun senin için pratik anlamı: bu depoda kurduğun hiçbir şey (rules, hook'lar, ArchUnit, devamlılık
defterleri) "model düzelince çöpe gidecek" geçici bir iskele değildir. Model güçlendikçe bazı *guide*
metinlerin gereksizleşebilir (ölç-ve-buda, [`harness-engineering-openai.md`](harness-engineering-openai.md)
§4); ama *sensor* katmanın ve kurduğun ortam kalır.

### 8. ⚠️ ZORUNLU ŞERH: satıcı-birincil kaynak + kurulum tercihi ayrımı
Bu metin iki tür bilgiyi karıştırmamalı; okurken ikisini ayır:

- **Mekanik anlatım güvenilirdir.** "SKILL.md frontmatter'ı", "hook olay tipleri", "subagent'ın izole
  bağlamı", "settings.json kayıt şekli": bunlar Anthropic'in **kendi ürününün nasıl çalıştığına** dair
  doğrulanabilir bilgidir; satıcının kendi iç mekaniği hakkında yanlış söylemesi için sebep azdır. Aynı
  refleks [`model-ve-caba.md`](model-ve-caba.md) §5'te vardı: **mekanik anlatım ≠ performans iddiası.**
- **"En iyi pratik" tavsiyeleri satıcı yönergesidir.** "Kuralları kısa tut", "tek satırlık işe subagent
  açma", "skill'i şu şekilde tetikle" gibi öneriler bağımsız ölçüm değil, üreticinin (ve bu kurulumda
  **senin kendi**) tercihidir. Doğrulaması **telemetriyledir** (telemetry: sistemin çalışırken
  kendisi hakkında otomatik tuttuğu ölçüm kaydı; kimsenin beyanı değil, makinenin sayısı):
  kural sayısını ölç (`wc -l` +
  [`harness-engineering-openai.md`](harness-engineering-openai.md) §4'ün "ölç-ve-buda" laboratuvarı),
  hook'ların gerçekten çalışıp çalışmadığını **çıktılardan** doğrula (`observe-before-editing`
  kuralı: "çıktılar yalan söylemez, kod söyleyebilir").
- **İkinci ayrım: çekirdek ≠ senin katmanın.** Yukarıdaki "12 rule", "`codex-review-stop.sh`",
  `skill-rules.json` **Claude Code'un zorunlu parçası değildir**; bu deponun sahibinin kurduğu **özel
  harness**tır. Claude Code sana *olay tiplerini ve dosya biçimini* verir (mekanik); onlarla **ne**
  kuracağın senin mühendislik kararındır. Bu ayrım kritik: mekaniği satıcıdan öğren, kurduğun düzenin
  değerini **kendi çıktından** ölç.

> **Pratik sonuç:** "bu hook/skill işe yarıyor mu" sorusunun cevabını dokümandan değil, **kendi
> çalışmandan** al; örnek oturum da kanıtı böyle üretti (Diyagram 2). Satıcının şeması *nasıl çalıştığını*
> söyler; senin gözlemin *sende işe yarayıp yaramadığını* söyler.

### 9. Bu projedeki bağ
Bu çerçeve soyut değil; örnek bir kurulumda ve bu programın deposunda **desenin ta kendisi** görülür. Üç düzlemde bağlanır:

1. **Ajanın harness'ı (depoda çalışırken kullanılan araç):** örnek kurulumdaki kural dosyaları (guide) +
   `agents/` subagent tipleri + `settings.json` hook'ları (sensor). "Agent = Model + Harness"
   denkleminin bir makinedeki hâli; kendi kurulumunu da aynı üç parçaya ayırabilirsin.
2. **Uygulamanın (AI Öğretmen) kendi harness'ı:** LLM'i `ai/` paketine hapseden ArchUnit
   `MimariTestleri` = sensor; `prompts/` dizininden gelen şablonlar + `AGENTS.md` = guide. Yani
   yazdığın uygulama, seni kodlarken kuşatan harness'ın **aynı desenini** kendi içinde uygular.
   [`ajan-sandbox-izolasyonu.md`](ajan-sandbox-izolasyonu.md) bu izolasyonun güvenlik tarafını anlatır.
3. **Öğretim bağı:** Hafta 1 "harness mühendisliği"ni ilke olarak, Hafta 3 "ajan yönetimi"ni akış
   olarak öğretir; bu metin ikisinin altındaki **çalışan mekaniği** verir. Sokratik AI Öğretmen'i
   kurarken de aynı sorular geçerli: hangi talimat *daima* (rule), hangisi *koşullu* (skill), hangi
   iş *izole* edilmeli (subagent), hangi kural *deterministik zorlanmalı* (hook/test)?

## Öz-sınav (kendini test et)
1. "Agent = Model + Harness" denkleminde neyi değiştiremezsin, neyi kurarsın? Model donmuşsa günlük işte
   davranışı asıl **ne** şekillendirir? Bu neden [`model-ve-caba.md`](model-ve-caba.md) §2'nin
   "ağırlıklar salt-okunur" cümlesinin doğrudan sonucudur?
2. **Rule ile skill farkı:** ikisi de modele metin enjekte eder; ayrım nerede? Hangisi *daima*
   bağlamda, hangisi *koşullu*? Bir skill modele bir şey **öğretir mi**? "Steering ≠ teaching"
   (yönlendirmek ≠ öğretmek) ayrımıyla açıkla.
3. Bir skill'in `SKILL.md` frontmatter'ındaki `description` alanı ne işe yarar? Tetikleme yalnız
   modelin sezgisine mi bırakılır? `skill-rules.json` + `skill-activation-prompt.sh` bu işe nasıl
   girer ve `enforcement: suggest` ile `block` farkı nedir?
4. Örnek oturumda ilk mesajda hangi mekanizma hangi skill'leri öne çıkardı? Bu, saf model
   kararı mı yoksa "model sezgisi + deterministik eşleşme" birleşimi mi? Cevabını guide/sensor
   kadranına yerleştir.
5. **Subagent neden bağlam ekonomisidir?** 2000 token'lık dosya okuması nereye gider, ana pencereye ne
   döner (~kaç token)? `agent-orchestration.md` kuralı neden "ana sohbette dosya okuma, görevi ver"
   der? Tek satırlık düzeltmede subagent açmak neden zarardır?
6. "Ajan okunabilirliği" ilkesini (Hafta 1, gün-3) subagent'a uygula: alt ajan **neyi** görür, ana
   ajan **neyi** görür, aradaki her şeye ne olur? `explicit-identity.md` kuralı ("en son bir yarış
   koşuludur") bu sınır yüzünden neden vardır?
7. Bir hook'u kaydettiğin dosya hangisidir ve şema nedir (`hooks → Olay → ...`)? Şu olayları ne zaman
   tetiklendiklerine göre eşle: **UserPromptSubmit, PostToolUse, PreCompact, SessionStart, Stop**. "Karar
   modelin değil harness'ındır" cümlesi hook'u skill'den nasıl ayırır?
8. Örnek oturumdan **üç** canlı hook örneği ver (hangi olay → hangi betik → ne yaptı). Kullanıcı
   istemediği hâlde çalışmış olmaları, bunların guide değil **sensor** olduğunu neden kanıtlar?
9. **Guide vs sensor:** rules, skills, hooks ve ArchUnit `MimariTestleri` parçalarının her birini doğru sütuna koy.
   "Yalnız guide" ve "yalnız sensor" kurmanın ayrı ayrı arızası nedir? Sağlam harness neden ikisinin
   *bileşimi*dir?
10. **İki eksen sorusu:** guide/sensor ayrımının **zaman** ekseni (işten önce / işten sonra) ile
    **bağlayıcılık** ekseni (önerir / zorlar) nerede örtüşür, nerede ayrışır? `UserPromptSubmit`
    hook'unu her iki eksende ayrı ayrı yerleştir ve neden tek kelimeyle etiketlenemediğini açıkla.
11. **Şerh sorusu:** "hook olay tipleri" ile "kuralları kısa tut önerisi"nden hangisi güvenilir mekanik,
    hangisi satıcı/kurulum tercihi? Bu kurulumdaki 12 rule ve `codex-review-stop.sh`, Claude Code'un
    **zorunlu** parçası mı yoksa senin **özel harness'ın** mı? Bu ayrım neden önemli
    ([`ai-verimlilik-olcumu.md`](ai-verimlilik-olcumu.md) refleksiyle)?
12. **Ortak evrim sorusu:** post-training'de harness'ın döngüye dahil edilmesi hangi geri besleme
    döngüsünü kurar? Bu, "ağırlıklar salt-okunur" cümlesiyle neden çelişmez? `apply_patch` örneği
    üzerinden **aşırı uyumu** açıkla. "Modelin eğitildiği harness = senin için en iyi harness"
    çıkarımı neden yanlıştır?
13. **Gelecek sorusu:** "Modeller zekileştikçe harness önemsizleşir" iddiasına iki karşı gerekçe ver.
    Model güçlendikçe harness'ın hangi katmanı incelir (guide mı sensor mu), hangisi kalır? Bu
    depodaki kurulumundan hangi parçalar hangi tarafa düşer?
14. **Doğrulama kapısı sorusu:** Bir ajan "verify geçti, iş bitti" diyor. Kapı bu cümleyi neden kanıt
    saymaz, neyi arar? Kapıya neden LLM yargıç konmaz? Ajan iki kırmızı testi silip `./mvnw verify`'ı
    yeşile çevirirse, yalnız çıkış koduna bakan kapı ne der ve **taban** bunu nasıl yakalar?
15. **Kanıtı kanıtla + güvenlik duvarı:** `MimariTestleri`'nin `withOptionalLayers(false)` öncesi hâli
    hangi anlamda "yeşil ama kanıt değil"di? Bir kontrolü "kanıtlamak" için ne yaparsın? Sözdizimi
    hatası neden sayılmaz? Ajanın aynı depodaki `MimariTestleri.java`'yı düzenleyebilmesi neden
    sorundur; bu depoda bugünkü koruma kilit mi, gözlem noktası mı?
16. **Cırcır + skill sorusu:** ADR-0009'daki "mcp LLM'siz" kuralı hangi katmandan hangi katmana terfi
    etti, neden "en erken etkili katman" oydu? Terfi eden bir kuralın kaydında hangi dört alan olmadan
    kural bir "biçimlendirilmiş gözlem" olarak kalır? Ayrıca: bir skill'e `allowed-tools` yazmak onu
    neden yetki sınırı yapmaz? Bir skill'in işe yarayıp yaramadığını nasıl ölçersin?

### Cevap ipuçları (14–16)
- **14:** Kapı cümleyi değil, kabul komutunun **kayıtlı çıkış kodunu** arar; kayıt yoksa ilerleme
  yoktur. LLM yargıç olasılıksaldır, aynı eserlere farklı hüküm verebilir; bu yüzden nitel inceleme
  tarafında kalır. Testler silinince çıkış kodu 0 olur, kapı "geçti" der; taban, koşan test sayısının bir önceki
  yeşil koşudan düşmesini kırmızı sayar (§5.1, kural 4).
- **15:** Katman boş kalınca kural hiçbir sınıfa uygulanmıyor, "sıfır ihlal" ile geçiyordu; yani kırılması
  gereken durumda kırılmıyordu. Kanıtlamak: atılabilir kopyada belirli bir yanlış sonuç ekle, aynı
  kontrol **o sebeple** kırmızı olmalı; sözdizimi hatası kontrolü değil derleyiciyi sınar. Yargıç
  ajanın yazabildiği yerdeyse ajan işi değil yargıcı değiştirebilir (DGM vakası); bugün koruma diff +
  insan incelemesidir: bir gözlem noktası, kilit değil (§5.2).
- **16:** Yazılı konvansiyondan (guide) ArchUnit kuralına. En erken etkili katman derleme katmanıydı,
  çünkü ihlali kod yazılırken, insan incelemesinden önce ve deterministik olarak yakalar. Dört alan: sahip, doğrulama, gözden
  geçirme tarihi, kanıta dayalı emeklilik koşulu (§5.3). `allowed-tools` izin sorusunu azaltır,
  işletim sistemi izolasyonu sağlamaz; ölçüm: aynı model/araç/görev/bütçe ile skill'li ve skill'siz
  eşleştirilmiş koşular + yakın ıska içeren bir skill seçimi (routing) test seti (§2.1).

## Kaynaklar
- **Anthropic, Claude Code dokümanı** (hooks, subagents, skills, settings referansı; Tem 2026'da
  erişilen mekanik). *Şerh: mekanik anlatım güvenilir; "en iyi pratik" önerileri satıcı/kurulum
  tercihidir, kendi telemetrinle doğrula (§8).*
- **Anthropic, Claude Code dokümanı: alt ajanlar ve worktree'ler** (Kas 2026'da erişildi; §3.1'in
  kaynağı): "Create custom subagents" (özel alt ajanlar oluşturmak,
  https://code.claude.com/docs/en/sub-agents), "Run parallel sessions with worktrees" (worktree'lerle
  paralel oturumlar, https://code.claude.com/docs/en/worktrees), "Run agents in parallel" (ajanları
  paralel çalıştırmak, https://code.claude.com/docs/en/agents) ve "Common workflows" (yaygın iş
  akışları, https://code.claude.com/docs/en/common-workflows). *Şerh: bayrak adları, dizin yolları ve
  varsayılanlar sürümle değişebilir; kullanmadan önce güncel dokümana bak. Paylaşılan port/veritabanı
  uyarısı dokümanın "worktree yalnız dosya düzenlemelerini yalıtır" cümlesinden bu metnin çıkarımıdır.*
- **Örnek bir `~/.claude` kurulumu** (`~/.claude/rules/` altında kural dosyaları, `agents/`,
  `settings.json` hook'ları, `skills/skill-rules.json`) ve **onunla yürütülen örnek oturumun
  gözlemlenen akışı**: gözlemlenmiş örnek vaka (Diyagram 2).
- **LangChain blog: "The Anatomy of an Agent Harness" (Vivek Trivedy, Mar 2026)** (Bir ajan
  harness'ının anatomisi): §6–§7'nin kaynağı (ortak evrim döngüsü, Terminal Bench gözlemi, harness'ın geleceği ve
  açık problemler). *Şerh: LangChain kendi harness kütüphanesini (deepagents) ve platformunu (LangSmith) satan
  taraftır; kavramsal çerçevesi sağlam, "sadece harness'la Top 30 → Top 5" (ilk 30'dan ilk 5'e) gibi sayısal iddiaları
  bağımsız doğrulanmamış satıcı beyanıdır (§8 refleksi).*
- **AI Engineering from Scratch, Rohit Ghumare** (github.com/rohitg00/ai-engineering-from-scratch,
  MIT lisansı, "Copyright (c) 2026 Rohit Ghumare"): §2.1, §3 devretme sözleşmesi ve §5.1–5.3'ün
  kaynağı. Dersler: Faz 14 (agent engineering: ajan mühendisliği) 33 instructions-as-executable-constraints,
  36 scope-contracts, 37 runtime-feedback-loops, 38 verification-gates, 42 agent-workbench-capstone,
  45 delegate-with-isolation, 46 turn-feedback-into-system, 54 build-the-feedback-ratchet; Faz 13
  (tools and protocols: araçlar ve protokoller) 22 skills-and-agent-sdks, 24 skill-discovery-and-progressive-disclosure,
  25 skill-invocation-and-routing, 26 skill-permissions-sandboxes-and-trust, 27
  skill-evals-packaging-and-portability; Faz 15 (autonomous systems: özerk sistemler) 03 alphaevolve ve 04
  darwin-godel-machine (yalnız değerlendirici güvenlik duvarı fikri). *Uyarlama notu: çeviri değil
  sentezdir; ders kodları alınmadı, örnekler bu deponun kendi dosyalarıyla değiştirildi. Şerh:
  derslerdeki kaynaksız rakamlar ve etiketler ("Hybrid Norm", "specsmaxxing" yüzdeleri, ikinci elden
  hız/başarı oranları) ile yazarın kendi araçları (skillkit, agentmemory) alıntılanmadı (§5.1 şerhi).*

### Bu programdaki ilgili kaynaklar
- [`model-ve-caba.md`](model-ve-caba.md): modelin **içi** (çıkarım, inference); bu metin modelin **etrafı**
  (harness). "Steering ≠ teaching" ve "bağlamda kalır" mekaniklerini oradan alır.
- [`harness-engineering-openai.md`](harness-engineering-openai.md): harness'ın **ilke/kültür** düzeyi
  (AGENTS.md haritası, guide/sensor, "ölç-ve-buda" laboratuvarı; §8'in telemetri tarafı).
- [`ajan-sandbox-izolasyonu.md`](ajan-sandbox-izolasyonu.md): subagent izolasyonunun **güvenlik** tarafı.
- [`ai-verimlilik-olcumu.md`](ai-verimlilik-olcumu.md): satıcı iddiasını okuma refleksi; §8 şerhinin ölçüm
  tarafı.
