---
baslik: "Hafta 2 Görsel Özet: Repo Bilgi Sistemi (Harita, Raf, Karar Kaydı, Bakım)"
yazar: "AI Öğretmen ek okuma metni: Hafta 2 görsel özeti"
tarih: "2026-12-02"
dil: "Türkçe kavram özeti (diyagramlı)"
etiketler: 2
---

### Bu metin ne anlatıyor?
Hafta 1 "repoda yazılı olmayan bilgi ajan için yoktur" dedi. Hafta 2 bu cümlenin pratiğini kuruyor:
bilgiyi repoda **nereye** ve **nasıl** yazacağını. Bu metin haftanın beş gününü tek yaprakta
topluyor. Dört parça var: her oturumda okunan kısa bir harita (`AGENTS.md`), haritanın gösterdiği
düzenli bir raf (`docs/`), kararların gerekçesini saklayan kayıtlar (ADR) ve bütün bunları bayatlamaktan
koruyan düzenli bakım. Bu dört parça birlikte, ajana bilgiyi ihtiyaç anında veren bir sistem kurar.
Yeni bilgi eklemiyor; haftanın derslerini ve kaynak metinlerini özetleyip üç diyagramla gösteriyor.

### Bu metinde geçen temel terimler
- **AGENTS.md:** deponun kökünde duran, ajanın her oturumda okuduğu yönlendirme dosyası. Anthropic'in kodlama ajanı Claude Code
  aynı içeriği `CLAUDE.md` adıyla arar.
- **İşaretçi (pointer):** cevabın kendisi değil, cevabın adresi. "Kararlar: docs/adr/" bir işaretçidir.
- **ADR (Mimari Karar Kaydı / Architecture Decision Record):** tek bir kararı bağlamı, gerekçesi ve
  sonuçlarıyla belgeleyen kısa, numaralı markdown dosyası.
- **Kademeli açma (progressive disclosure):** bilgiyi baştan yüklemek yerine ihtiyaç anına ertelemek.
- **Talimat şişmesi (instruction bloat):** kural dosyasının sürekli büyümesi; sonunda ajan uzun
  metindeki kuralı fiilen görmez. Bu sonuca **bağlam çürümesi (context rot)** denir.
- **Bayat belge (stale doc):** kod değişmiş ama belge eski hâlini anlatıyor.
- **Doküman bahçıvanlığı (doc-gardening):** belgeleri düzenli aralıklarla tarayıp bayatlayanları
  düzelten bakım ritüeli.

## Neden bu özet
Programın her haftası için bir görsel özet var; bu metin Hafta 2'nin özetidir. Hafta 2'nin
parçaları ayrı ayrı küçük görünür: bir dosyayı kısa tutmak, birkaç klasör açmak, bir şablon
doldurmak. Asıl değer, bu parçaların **birlikte** çalışmasındadır. Harita rafı göstermezse raf
görünmez; raf yoksa harita şişer; kayıtlar güncel tutulmazsa ajan yanlış bilgiye güvenir. Haftanın
hedef cümlesi de bunu söyler: repoyu bilginin tek doğru kaynağı, yani bir **kayıt sistemi** yap.

1. **Harita (Gün 1):** `AGENTS.md` ansiklopedi değil, içindekiler tablosudur.
2. **Raf (Gün 2):** her bilgi türüne `docs/` altında önceden bir ev ver.
3. **Karar kaydı (Gün 3):** kararın kendisini değil, gerekçesini kalıcı kıl.
4. **Kademeli açma (Gün 4):** kısa okuma, doğru sıçrama, derin okuma.
5. **Bakım (Gün 5):** bayat belge boşluktan kötüdür; bakımı ritüele çevir.

Haftanın ana kaynağı [`harness-engineering-openai.md`](harness-engineering-openai.md) §4 ve §4.1'dir.
Burada tekrar edilmez; burada haftanın **görsel özetini** görürsün.

---

## Görsel özet

### 1. Harita: AGENTS.md ansiklopedi değil, içindekiler tablosudur
Gün 1'in benzetmesi valizdir. Ajanın bağlamı büyük olabilir ama sonsuz değildir: kışlık montu
koyarsan diş fırçasına yer kalmaz. Bağlam kıtlığının iki yüzü vardır ve ikisi karıştırılmamalı:

- **Fiziksel sınır (yer bitiyor):** modelin alabildiği metin miktarı sabittir. Dolarsa taşan kısım
  kırpılır ya da özetlenir; özetlenirken hangi ayrıntının önemli olduğu bilinemez.
- **Dikkat sınırı (yer var ama gözden kaçıyor):** 100 satırlık metindeki kritik cümleyi bulmak, 2000
  satırlıktakinden çok daha kolaydır. *"Yer var, hepsini koyalım"* savunması bu yüzden yanlıştır.

OpenAI ekibi "tek dev AGENTS.md" yaklaşımını denedi ve başarısız oldu: dev dosya görevi ve kodu
bağlamın dışına itti, her şey "önemli" olunca hiçbir şey önemli olmadı ve tek parça metin hızla
eskidi. Çözüm, `AGENTS.md`'yi yaklaşık 100 satırlık bir içindekiler tablosuna indirmek ve ayrıntıyı
`docs/` altına koymaktı.

Bu deponun `AGENTS.md`'si de böyledir: **Komutlar** (nasıl doğrularım?), **Sınırlar** (hangi kural,
hangi yasak?) ve **Nerede ne var** (mimari, kararlar, planlar nerede?). Sınırlar bölümünde kural
vardır, kuralın gerekçesi yoktur; gerekçe işaretçinin gösterdiği yerdedir. Ajan "OpenRouter'ı neden
seçmişiz?" diye merak ederse cevabı haritada bulamaz, ama `docs/adr/0004-openrouter-saglayici.md`
dosyasına gitmesi gerektiğini öğrenir. Bu bir eksiklik değil, tasarımdır.

Haftanın ölçüt cümlesi tek satırdır:

> `AGENTS.md`'ye eklemek istediğin satır bir **cevap** mı, yoksa **cevabın adresi** mi? Cevaplar
> `docs/`'a, adresler `AGENTS.md`'ye.

İkinci süzgeç Hafta 1'den gelir: *bu satır, ajanın varsayılan davranışından sapmayı mı anlatıyor?*
Sapmıyorsa (örneğin "okunaklı kod yaz") sil, çünkü ajan bunu zaten biliyor. Sapıyorsa kalsın, ama
tek satır artı tek işaretçi olsun.

Bu ilkeyi çiğnemek kolaydır, çünkü her ihlal o an iyi bir fikir gibi görünür. Bu depoda gerçekten
yaşandı: `AGENTS.md` bir günden kısa sürede (yaklaşık 16 saatte, iki takvim gününe yayılan üç
commit'le) 29 satırdan 85 satıra çıktı. (Bu commit'ler deponun herkese açık sürümünden önceki eski
geçmişte kaldı; bugünkü geçmişte göremezsin.) Tek tek her
ekleme makuldü; toplamı zehirdi. Talimat şişmesi kötü niyetten değil, iyi niyetin birikiminden
doğar ve ancak ölçülürse fark edilir: `wc -l AGENTS.md`.

Gün 1'in son görevi küçük görünür ama önemlidir: `ln -s AGENTS.md CLAUDE.md`. İki ayrı dosya
zamanla birbirinden sapar (drift); sembolik bağ bu sapmayı fiziksel olarak imkânsız kılar. Bu
depoda `CLAUDE.md` tam olarak böyle bir bağdır.

`AGENTS.md` ajanın okuduğu tek talimat da değildir; talimat katmanlar hâlinde gelir. **Kullanıcı
katmanı** senin bütün projelerinde geçerlidir: Claude Code'da ev dizinindeki `~/.claude/CLAUDE.md`,
sohbet uygulamalarında ayarlardaki profil ya da kişisel tercihler alanı. **Proje katmanı** depodaki
`AGENTS.md`'dir ve ekiple paylaşılır. Hangi bilginin hangi katmana gideceği bir tasarım kararıdır.
Kişisel tercih (yanıt dili, üslup, "varsayımlarımı sorgula") kullanıcı katmanına gider. Projenin kuralı
(katman yönü, test komutu) depoya gider. Yanlış katman iki ayrı kaza doğurur: projenin kuralını kendi
kullanıcı dosyana yazarsan ekip arkadaşının ajanı ve CI'daki ajan onu hiç görmez; kişisel tercihini
depoya yazarsan herkese dayatmış olursun.

### 2. Raf: docs/ iskeleti, her bilgi türüne bir ev
Harita bir yeri göstermelidir. Gün 2 o yeri kurar: `docs/` ağacı. Amaç, her bilgi türüne önceden bir
ev vermektir, çünkü evi olmayan bilgi ya `AGENTS.md`'yi şişirir ya da hiç yazılmaz.

OpenAI deneyindeki ağaç bir **menüdür**, zorunlu liste değil: `design-docs/`, `exec-plans/active` ve
`exec-plans/completed`, `product-specs/`, `references/`, kökte de mimari, kalite ve güvenlik
belgeleri. Bu depo aynı fikrin küçük hâlini uygular:

| Bilgi türü | Evi (bu depoda) | Neden ayrı? |
|---|---|---|
| Katman haritası | `ARCHITECTURE.md` (kökte) | en sık bakılan belge |
| Kararlar ve gerekçeleri | `docs/adr/` | gerekçe kodda yazmaz |
| Çok adımlı işlerin planı | `docs/exec-plans/active/`, `completed/` | "hangisi geçerli?" sorusunu klasör adı cevaplar |
| Bilerek ertelenmiş düzeltmeler | `docs/tech-debt-tracker.md` | yazılmayan borç unutulur |
| Güvenlik notları | `docs/SECURITY.md` | ayrı okuyucu, ayrı gözden geçirme |

Yapı ile harita birbirine bağlıdır. Ağaca yeni bir dal eklersen haritaya da bir satır eklersin.
Depoda duran ama hiçbir haritada görünmeyen belge, Hafta 1'in diliyle yok hükmündedir.

Gün 2 iki uca karşı uyarır. Birincisi **kopyala-yapıştır iskelet**: menüdeki bütün dalları açıp
hiçbirini doldurmamak. Ajan boş bir klasör açar, boş bulur ve haritaya güvenini yitirir. Kural:
doldurmayacağın dalı açma, üç dalla başla, ihtiyaç çıkınca ekle. (Yakında dolduracağın bir dal ise
boşken de işe yarar: plan yazman gerektiğinde "nereye koysam?" diye düşünmezsin ve planı
`AGENTS.md`'ye yazma dürtüsüne kapılmazsın.) İkincisi **her şeyi tek dosyaya yığmak**:
`docs/notlar.md`. Bu, şişmenin kılık değiştirmiş hâlidir.

### 3. Karar kaydı: ADR, gerekçeyi kalıcı kılar
Kod "ne yaptığımızı" söyler; ADR "neden başka türlü yapmadığımızı" söyler. Bu bilgi başka hiçbir
yerde bulunmaz. Biçim Michael Nygard'ın önerisidir ve fiilî standarttır: **Durum** (Status),
**Bağlam** (Context), **Karar** (Decision), **Sonuçlar** (Consequences). Bu program buna bir bölüm
daha ekler: **Alternatifler** (Considered Options). Nygard'ın orijinalinde yoktur, MADR (Markdown
ADR) gibi sonraki şablonlar eklemiştir. Programda tutulur, çünkü zamanla kaybolan asıl bilgi elenen
seçeneklerin neden elendiğidir.

Depodaki örnek `docs/adr/0004-openrouter-saglayici.md`: bağlamı (tek anahtarla çok sağlayıcı,
kullanım paneli, harcama limiti), kararı (OpenAI uyumlu OpenRouter API'si; model istemcisi yalnız
`ai/` paketinde), elenen alternatifi (doğrudan Anthropic API) ve hem artıyı hem eksiyi yazar. Kritik
cümlesi geri dönüşün maliyetini de kaydeder: *"Geri dönüş kolay: bu ADR'yi supersede et, starter'ı ve
base-url'ü değiştir."*

```svg
<svg viewBox="0 0 640 296" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="ADR yaşam döngüsü: Proposed önerildi, kabul edilirse Accepted olur ve donar; elenirse Rejected olur. Fikir değişince eski kayıt düzenlenmez, yeni bir ADR yazılır ve eski kaydın durumu Superseded olur. Altta ADR bölümleri: Durum, Bağlam, Karar, Alternatifler, Sonuçlar artı ve eksi">
  <defs>
    <marker id="g2-ok1" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#186399"/></marker>
    <marker id="g2-ok2" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#B3402F"/></marker>
    <marker id="g2-ok3" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#25804C"/></marker>
  </defs>
  <text x="320" y="24" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">ADR'nin yaşam döngüsü: kabul edilen karar donar</text>

  <rect x="24" y="46" width="150" height="52" rx="10" fill="#F2F6F9" stroke="#5D7789" stroke-width="1.5"/>
  <text x="99" y="68" text-anchor="middle" font-size="12" font-weight="700" fill="#5D7789" font-family="system-ui">Proposed</text>
  <text x="99" y="87" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">önerildi</text>
  <line x1="176" y1="72" x2="241" y2="72" stroke="#186399" stroke-width="1.6" marker-end="url(#g2-ok1)"/>

  <rect x="245" y="46" width="150" height="52" rx="10" fill="#EAF1F7" stroke="#186399" stroke-width="1.8"/>
  <text x="320" y="68" text-anchor="middle" font-size="12" font-weight="700" fill="#186399" font-family="system-ui">Accepted</text>
  <text x="320" y="87" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">kabul edildi: DONAR</text>
  <line x1="397" y1="72" x2="462" y2="72" stroke="#186399" stroke-width="1.6" marker-end="url(#g2-ok1)"/>

  <rect x="466" y="46" width="150" height="52" rx="10" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.5"/>
  <text x="541" y="68" text-anchor="middle" font-size="12" font-weight="700" fill="#C77A17" font-family="system-ui">Superseded</text>
  <text x="541" y="87" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">aşıldı ama silinmez</text>

  <line x1="99" y1="98" x2="99" y2="128" stroke="#B3402F" stroke-width="1.6" marker-end="url(#g2-ok2)"/>
  <text x="140" y="118" text-anchor="middle" font-size="9.5" fill="#B3402F" font-family="system-ui">elendi</text>
  <rect x="24" y="132" width="150" height="52" rx="10" fill="#FFFFFF" stroke="#B3402F" stroke-width="1.5"/>
  <text x="99" y="154" text-anchor="middle" font-size="12" font-weight="700" fill="#B3402F" font-family="system-ui">Rejected</text>
  <text x="99" y="173" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">hiç kabul edilmedi</text>

  <path d="M320,98 L320,158 L462,158" fill="none" stroke="#25804C" stroke-width="1.6" stroke-dasharray="5 3" marker-end="url(#g2-ok3)"/>
  <text x="392" y="150" text-anchor="middle" font-size="9.5" fill="#25804C" font-family="system-ui">fikir değişti</text>
  <rect x="466" y="132" width="150" height="52" rx="10" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
  <text x="541" y="154" text-anchor="middle" font-size="12" font-weight="700" fill="#25804C" font-family="system-ui">Yeni ADR-00XX</text>
  <text x="541" y="173" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">eskisinin yerine geçer</text>
  <line x1="541" y1="130" x2="541" y2="102" stroke="#25804C" stroke-width="1.6" marker-end="url(#g2-ok3)"/>

  <text x="320" y="210" text-anchor="middle" font-size="11" font-weight="700" fill="#1C3247" font-family="system-ui">Bölümler (Nygard + programın eklediği Alternatifler)</text>
  <rect x="24" y="220" width="112" height="44" rx="8" fill="#EAF1F7" stroke="#186399" stroke-width="1.2"/>
  <text x="80" y="238" text-anchor="middle" font-size="11" font-weight="700" fill="#186399" font-family="system-ui">Durum</text>
  <text x="80" y="254" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">hangi aşamada?</text>
  <rect x="144" y="220" width="112" height="44" rx="8" fill="#EAF1F7" stroke="#186399" stroke-width="1.2"/>
  <text x="200" y="238" text-anchor="middle" font-size="11" font-weight="700" fill="#186399" font-family="system-ui">Bağlam</text>
  <text x="200" y="254" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">neden gerekti?</text>
  <rect x="264" y="220" width="112" height="44" rx="8" fill="#EAF1F7" stroke="#186399" stroke-width="1.2"/>
  <text x="320" y="238" text-anchor="middle" font-size="11" font-weight="700" fill="#186399" font-family="system-ui">Karar</text>
  <text x="320" y="254" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">ne yaptık?</text>
  <rect x="384" y="220" width="112" height="44" rx="8" fill="#E9F4EE" stroke="#25804C" stroke-width="1.4"/>
  <text x="440" y="238" text-anchor="middle" font-size="11" font-weight="700" fill="#25804C" font-family="system-ui">Alternatifler</text>
  <text x="440" y="254" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">neyi neden eledik?</text>
  <rect x="504" y="220" width="112" height="44" rx="8" fill="#EAF1F7" stroke="#186399" stroke-width="1.2"/>
  <text x="560" y="238" text-anchor="middle" font-size="11" font-weight="700" fill="#186399" font-family="system-ui">Sonuçlar</text>
  <text x="560" y="254" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">artı VE eksi</text>

  <text x="320" y="286" text-anchor="middle" font-size="10" fill="#B3402F" font-family="system-ui">Kabul edilmiş ADR'yi düzenlemek tarihçeyi siler. Üstüne yenisi yazılır.</text>
</svg>
```

Diyagramla birlikte aklında tutman gereken dört kural, Gün 3'ün "sık yapılan hata" listesinden gelir:

- **Kabul edilmiş ADR düzenlenmez.** Fikir değişti diye Karar bölümünü yeniden yazarsan dosya "biz
  hep böyle düşünmüştük" der ve düşüncenin neden değiştiği kaybolur. Yeni ADR yazılır, eskisinin
  durumu "Superseded by ADR-00XX" olur.
- **Rejected ile Superseded farklı hikâyelerdir.** Rejected: hiç kabul edilmedi. Superseded: kabul
  edildi, uygulandı, sonra aşıldı.
- **Her şeye ADR yazılmaz.** Yalnız **yük taşıyan** kararlar (geri alınması pahalı, üstüne başka
  kararlar binen) ADR'yi hak eder. Otuz gürültü kaydının arasında üç gerçek karar görünmez olur.
- **Sonuçlar bölümü eksiyi de yazar.** Eksisi olmayan ADR bir pazarlama metnidir; onu okuyan ajan
  riski göremez.

Haftanın iki görevi bu alışkanlığı kurar: geçmişte alınmış bir kararı **geriye dönük** ADR olarak
yazmak (sonucu bildiğin için biçimi öğrenmenin en ucuz yolu) ve koddan ADR'ye yorum bağı bırakmak
(`// bkz docs/adr/0001`), böylece kararı okumadan kodu değiştirmek zorlaşır.

### 4. Kademeli açma: kısa okuma, doğru sıçrama, derin okuma
Gün 4, ilk üç günün parçalarının birlikte oluşturduğu tekniğe ad verir. Benzetme havaalanıdır:
girişte sana 400 sayfalık el kitabı vermezler, tabela koyarlar. Her adımda yalnız bir sonraki adım
kadar bilgi alırsın, yine de doğru kapıya varırsın. Bilgi silinmez; **ertelenir**.

```svg
<svg viewBox="0 0 640 320" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Kademeli açmanın üç katmanı: Katman 1 her oturumda okunan kısa AGENTS.md, Katman 2 işaretçinin gösterdiği docs rafı, Katman 3 kodun kendisi. Sağda örnek: Redis ekleyelim mi sorusunda ajan önce AGENTS.md'deki ASK FIRST yeni bağımlılık satırını görür, sonra docs/adr örneklerini okur, ancak sonra koda iner ve kod yazmadan önce ADR taslağı önerir">
  <defs>
    <marker id="g2-ok4" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#186399"/></marker>
    <marker id="g2-ok5" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#25804C"/></marker>
  </defs>
  <text x="320" y="24" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">Kademeli açma: harita, raf, kod</text>
  <text x="214" y="48" text-anchor="middle" font-size="11" font-weight="700" fill="#5D7789" font-family="system-ui">Katmanlar: ne zaman açılır?</text>
  <text x="528" y="48" text-anchor="middle" font-size="11" font-weight="700" fill="#5D7789" font-family="system-ui">Örnek: "Redis ekleyelim mi?"</text>

  <rect x="114" y="60" width="200" height="56" rx="10" fill="#EAF1F7" stroke="#186399" stroke-width="1.8"/>
  <text x="214" y="82" text-anchor="middle" font-size="11.5" font-weight="700" fill="#186399" font-family="system-ui">Katman 1: AGENTS.md</text>
  <text x="214" y="101" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">her oturumda; küçük, sabit</text>

  <rect x="64" y="130" width="300" height="56" rx="10" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.5"/>
  <text x="214" y="152" text-anchor="middle" font-size="11.5" font-weight="700" fill="#4F46E5" font-family="system-ui">Katman 2: docs/ rafı</text>
  <text x="214" y="171" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">ARCHITECTURE · adr/ · exec-plans/ · borç</text>

  <rect x="24" y="200" width="380" height="56" rx="10" fill="#F2F6F9" stroke="#5D7789" stroke-width="1.5"/>
  <text x="214" y="222" text-anchor="middle" font-size="11.5" font-weight="700" fill="#5D7789" font-family="system-ui">Katman 3: kodun kendisi</text>
  <text x="214" y="241" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">ilgili sınıf ve testler: en büyük, en sona kalır</text>

  <line x1="316" y1="88" x2="436" y2="88" stroke="#186399" stroke-width="1.4" stroke-dasharray="4 3" marker-end="url(#g2-ok4)"/>
  <line x1="366" y1="158" x2="436" y2="158" stroke="#186399" stroke-width="1.4" stroke-dasharray="4 3" marker-end="url(#g2-ok4)"/>
  <line x1="406" y1="228" x2="436" y2="228" stroke="#186399" stroke-width="1.4" stroke-dasharray="4 3" marker-end="url(#g2-ok4)"/>

  <rect x="440" y="60" width="176" height="56" rx="10" fill="#FFFFFF" stroke="#186399" stroke-width="1.4"/>
  <text x="528" y="82" text-anchor="middle" font-size="11" font-weight="700" fill="#186399" font-family="system-ui">1. Kapıyı gösterir</text>
  <text x="528" y="101" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">"ASK FIRST: yeni bağımlılık"</text>
  <line x1="528" y1="116" x2="528" y2="128" stroke="#186399" stroke-width="1.4" marker-end="url(#g2-ok4)"/>

  <rect x="440" y="130" width="176" height="56" rx="10" fill="#FFFFFF" stroke="#4F46E5" stroke-width="1.4"/>
  <text x="528" y="152" text-anchor="middle" font-size="11" font-weight="700" fill="#4F46E5" font-family="system-ui">2. İşaretçiyi izler</text>
  <text x="528" y="171" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">docs/adr/ örneklerini okur</text>
  <line x1="528" y1="186" x2="528" y2="198" stroke="#186399" stroke-width="1.4" marker-end="url(#g2-ok4)"/>

  <rect x="440" y="200" width="176" height="56" rx="10" fill="#FFFFFF" stroke="#5D7789" stroke-width="1.4"/>
  <text x="528" y="222" text-anchor="middle" font-size="11" font-weight="700" fill="#5D7789" font-family="system-ui">3. Ancak sonra koda iner</text>
  <text x="528" y="241" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">önbellek gerçekten gerekli mi?</text>
  <line x1="528" y1="256" x2="528" y2="268" stroke="#25804C" stroke-width="1.4" marker-end="url(#g2-ok5)"/>

  <rect x="440" y="272" width="176" height="36" rx="8" fill="#E9F4EE" stroke="#25804C" stroke-width="1.6"/>
  <text x="528" y="294" text-anchor="middle" font-size="10.5" font-weight="700" fill="#25804C" font-family="system-ui">Durur: önce ADR taslağı</text>

  <rect x="24" y="272" width="380" height="36" rx="8" fill="#EAF1F7" stroke="#186399" stroke-width="1.2"/>
  <text x="214" y="294" text-anchor="middle" font-size="11" font-weight="700" fill="#186399" font-family="system-ui">kısa okuma → doğru sıçrama → derin okuma</text>
</svg>
```

Örnekteki ajan kod yazmaya başlamadan durur ve sıradaki numarayla bir ADR taslağı önerir. Toplam
okuduğu şey kısa harita artı bir iki ADR'dir. Ansiklopedi yaklaşımında bütün ADR'ler ve bütün mimari
metni baştan valize girer, koda yer kalmazdı.

Sistemin çalıştığını sınamanın yolu da Gün 4'te: ajan **bilmediği** bir şeyi, **nerede arayacağını
bilerek** bulabiliyor mu? Haritayı okuduktan sonra "bilmiyorum" diyorsa harita eksiktir; her şeyi
baştan okuyorsa harita ansiklopedileşmiştir. Bu yüzden haftanın görevinde izlediğin şey cevabın
doğruluğu değil, **ajanın hangi dosyaları açtığıdır**.

Dört hata bu tekniği bozar: haritayı varış noktası yapmak (bulunamayan cevabı doğrudan
`AGENTS.md`'ye yazmak), işaretçiyi belirsiz bırakmak ("kararlar belgelenmiştir" bir işaretçi
değildir, "Kararlar: docs/adr/" işaretçidir), kademeli açmayı "bilgiyi gizlemek" sanmak (hiçbir şey
gizlenmez, yalnız hepsi aynı anda açık değildir) ve "kademeli"yi zorluk sırası sanmak (kademeli olan
belgenin zorluğu değil, açılma anıdır).

Aynı fikir harness'ın başka bir parçasında da karşına çıkar. [`harness-mekanigi.md`](harness-mekanigi.md)
§2'nin anlattığı skill'ler, yalnız ilgili işte bağlama giren koşullu talimatlardır.
[`program-2026-guncelleme-raporu.md`](program-2026-guncelleme-raporu.md) bu yüzden haftanın
çerçevesini üç katmana genişletmeyi önerir: her oturumda yüklenen `AGENTS.md`, ayrıntıyı tutan
`docs/` ve isteğe bağlı yüklenen `skills/`. Üçü de aynı ilkenin uygulamasıdır: bilgiyi ihtiyaç anına
ertele.

### 5. Bakım: bayat belge boşluktan kötüdür
Gün 5 sistemin çürüme yasasını koyar: kimse belgeyi bozmaya çalışmaz, ama kod değiştikçe belge
kendiliğinden yanlış hâle gelir (entropi). Bayat belge yalnız işe yaramaz hâle gelmez, aktif olarak
zarar verir. Hukuktan ödünç alınmış terimle bir **çekici tehlikedir** (attractive nuisance): ajan ona
güvenir, çünkü depoda durmaktadır ve depodaki bilgi doğru varsayılır.

Örnek vaka dersin kendisinden: Hafta 2 Gün 1 metni bir dönem "AGENTS.md 30 satır" diyordu; sonra "45
satır" diye düzeltildi, o da bayatladı. Kimse yalan yazmadı; sayılar yazıldığı gün doğruydu. Bu
metni okuyan bir ajan "demek ki şişmemiş, bir kural daha ekleyebilirim" diye akıl yürütebilir. Aynı
bilgi hiç yazılmasaydı, ajan `wc -l AGENTS.md` çalıştırıp gerçeği ölçerdi.

```svg
<svg viewBox="0 0 640 300" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Repo bilgi sisteminin iki arızası: solda şişme, her aksilikte makul bir kural eklenir, AGENTS.md yaklaşık 16 saatte 29 satırdan 85 satıra çıkar, ortadaki kural görünmez olur; panzehiri cevabı docs klasörüne adresi AGENTS.md'ye koymak, varsayılandan sapma süzgeci ve wc -l ile ölçmek. Sağda bayatlama, kod değişir belge yerinde kalır, ajan belgeye güvenir, yanlış bilgi yanlış karara dönüşür; panzehiri aynı commit'te düzeltmek, sayı yerine ölçme komutu yazmak ve düzenli bahçıvanlık">
  <defs>
    <marker id="g2-ok6" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#B3402F"/></marker>
    <marker id="g2-ok7" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#25804C"/></marker>
  </defs>
  <text x="320" y="24" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">Bilgi sisteminin iki arızası ve panzehirleri</text>

  <text x="169" y="46" text-anchor="middle" font-size="12" font-weight="700" fill="#B3402F" font-family="system-ui">Şişme (instruction bloat)</text>
  <rect x="24" y="56" width="290" height="32" rx="8" fill="#FFFFFF" stroke="#B3402F" stroke-width="1.3"/>
  <text x="169" y="76" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">her aksilikte "makul" bir kural daha</text>
  <line x1="169" y1="88" x2="169" y2="100" stroke="#B3402F" stroke-width="1.4" marker-end="url(#g2-ok6)"/>
  <rect x="24" y="102" width="290" height="32" rx="8" fill="#FFFFFF" stroke="#B3402F" stroke-width="1.3"/>
  <text x="169" y="122" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">bu depoda: ~16 saatte 29 → 85 satır</text>
  <line x1="169" y1="134" x2="169" y2="146" stroke="#B3402F" stroke-width="1.4" marker-end="url(#g2-ok6)"/>
  <rect x="24" y="148" width="290" height="32" rx="8" fill="#FBF0DE" stroke="#B3402F" stroke-width="1.5"/>
  <text x="169" y="168" text-anchor="middle" font-size="10.5" font-weight="700" fill="#B3402F" font-family="system-ui">bağlam çürümesi: kural var ama görünmez</text>

  <text x="471" y="46" text-anchor="middle" font-size="12" font-weight="700" fill="#B3402F" font-family="system-ui">Bayatlama (stale doc)</text>
  <rect x="326" y="56" width="290" height="32" rx="8" fill="#FFFFFF" stroke="#B3402F" stroke-width="1.3"/>
  <text x="471" y="76" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">kod değişir, belge yerinde kalır</text>
  <line x1="471" y1="88" x2="471" y2="100" stroke="#B3402F" stroke-width="1.4" marker-end="url(#g2-ok6)"/>
  <rect x="326" y="102" width="290" height="32" rx="8" fill="#FFFFFF" stroke="#B3402F" stroke-width="1.3"/>
  <text x="471" y="122" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">ajan belgeye güvenir (çekici tehlike)</text>
  <line x1="471" y1="134" x2="471" y2="146" stroke="#B3402F" stroke-width="1.4" marker-end="url(#g2-ok6)"/>
  <rect x="326" y="148" width="290" height="32" rx="8" fill="#FBF0DE" stroke="#B3402F" stroke-width="1.5"/>
  <text x="471" y="168" text-anchor="middle" font-size="10.5" font-weight="700" fill="#B3402F" font-family="system-ui">yanlış bilgi, yanlış karara dönüşür</text>

  <line x1="169" y1="182" x2="169" y2="198" stroke="#25804C" stroke-width="1.6" marker-end="url(#g2-ok7)"/>
  <line x1="471" y1="182" x2="471" y2="198" stroke="#25804C" stroke-width="1.6" marker-end="url(#g2-ok7)"/>

  <rect x="24" y="202" width="290" height="84" rx="10" fill="#E9F4EE" stroke="#25804C" stroke-width="1.6"/>
  <text x="169" y="222" text-anchor="middle" font-size="11.5" font-weight="700" fill="#25804C" font-family="system-ui">Panzehir</text>
  <text x="169" y="241" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">cevap docs/'a, adres AGENTS.md'ye</text>
  <text x="169" y="257" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">süzgeç: varsayılandan sapıyor mu?</text>
  <text x="169" y="273" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">ölç: wc -l AGENTS.md</text>

  <rect x="326" y="202" width="290" height="84" rx="10" fill="#E9F4EE" stroke="#25804C" stroke-width="1.6"/>
  <text x="471" y="222" text-anchor="middle" font-size="11.5" font-weight="700" fill="#25804C" font-family="system-ui">Panzehir</text>
  <text x="471" y="241" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">belgeyi bozan commit'te düzelt</text>
  <text x="471" y="257" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">sayıyı değil, ölçme komutunu yaz</text>
  <text x="471" y="273" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">haftalık bahçıvanlık, otomatik tarama</text>
</svg>
```

Gün 5'in kuralları bu diyagramın sağ alt kutusundadır:

- **Ölçülebilen sayıyı belgeye gömme, ölçme komutunu göm.** "100 satır" bayatlar; `wc -l AGENTS.md`
  bayatlamaz. Aynı mantık sürüm numaraları, dosya sayıları ve dizin listeleri için de geçerlidir. (Bu
  özet de bu kurala uymaya çalışır: ADR sayısını yazmak yerine `ls docs/adr` demek daha güvenlidir.)
- **Belgeyi bozan değişiklikle aynı commit'te düzelt.** Ayrı bir iş olarak planlanan doküman
  güncellemesi hiç yapılmaz.
- **Doğrulayamadığın bayat belgeyi "biraz düzeltme", sil.** Boşluk dürüsttür; yanlış bilgi ise dürüst değildir.
- **Bakımı takvime koy ve otomatikleştir.** Sabit 30 dakikalık haftalık tur, hiç başlamayan "büyük
  temizlik"ten çok daha fazla iş görür. OpenAI deneyinde ekip başta her cumayı elle temizliğe
  ayırmıştı; bu ölçeklenmedi. Sonunda işe yarayan, belgeleri periyodik tarayıp küçük düzeltme PR'ları
  açan bir ajan ve bilgi tabanının tutarlılığını denetleyen linter'lar ile CI işleri oldu. İnsan turu
  sorunu bulur, düzeltmeyi ajan yapar.

### 6. Hafta 1 ile bağ: aynı ilkeler, depo düzeninde
Hafta 2'nin her parçası Hafta 1'in bir ilkesinin uygulamasıdır. Bu bağı görmek, iki haftayı tek bir
zemin olarak okumayı sağlar:

| Hafta 1 ilkesi | Hafta 2'deki karşılığı |
|---|---|
| Ajan okunabilirliği: yazılı değilse yok (Gün 3) | kararlar ADR'ye, planlar `exec-plans/`'a, borçlar takip dosyasına |
| Guide ile sensor ayrımı (Gün 2) | `AGENTS.md` bir guide'dır; şişmesi, eksik denetimi (sensor) guide'a cümle ekleyerek kapatmaya çalışmanın sonucudur |
| Tekrar eden hata → sensor (Gün 2) | bilgi tabanının tutarlılığını linter ve CI işleri denetler |
| Sökülebilirlik (Gün 5) | bahçıvanlık: yük taşımayan satır ve bayat belge budanır |

Son satır özellikle önemlidir. Hafta 1'in sökülebilirlik sorusu ("bu parça hâlâ gerekli mi?") ile
Hafta 2'nin bahçıvanlık sorusu ("bu belge hâlâ doğru mu?") aynı alışkanlığın iki yüzüdür: kurduğun
şey kendiliğinden güncel kalmaz, ona düzenli olarak dokunman gerekir.

### 7. ⚠️ ZORUNLU ŞERH: "~100 satır" bir ölçüm değil, benimseme sayıları da kurum beyanı
Haftanın kuralları güçlüdür ama bazı sayılarını doğru sınıfa koyman gerekir.

- **"~100 satırlık AGENTS.md" bir eşik değil, bir ekibin tercihidir.** Sayı OpenAI'ın kendi
  deposundan gelir; 100 satırın 150 satırdan daha iyi olduğunu gösteren bir ölçüm bu kaynaklarda
  yok. Değişmeyen şey ilkedir: harita küçük kalır, ayrıntı rafa gider. Kendi dosyanın doğru boyunu
  sayı hedefiyle değil, iki süzgeçle bulursun: cevap mı adres mi, varsayılandan sapma mı?
- **"Talimat şişmesi → bağlam çürümesi" bir danışmanlık kanaatidir.** Desene adını Thoughtworks
  Technology Radar verdi ve "dikkat" halkasına koydu. Radar deneyime dayalı bir görüştür, sektör
  istatistiği değil. Mekanizma (uzun metinde kritik cümlenin gözden kaçması) Gün 1'in dikkat sınırı
  açıklamasıyla tutarlıdır; dosyanın hangi boyda çürümeye başladığı ise bu kaynaklarda ölçülmüş
  değildir. Kendi deponda gözlemle: ajan bir kuralı tekrar tekrar atlıyorsa dosyanın boyuna bak.
- **Benimseme sayıları kurum beyanıdır.** [`program-2026-guncelleme-raporu.md`](program-2026-guncelleme-raporu.md)
  `AGENTS.md`'nin bir vakfın yönetimine geçtiğini ve on binlerce projede kullanıldığını aktarır. Bu
  sayılar standardı yöneten tarafın ve web araştırmasının beyanıdır; "yaygın" yönü makul, kesin
  rakam bağımsız ölçüm değildir. Bir pratiğin yaygın olması, senin deponda işe yarayacağını
  kanıtlamaz.
- **ADR biçimi bir sözleşmedir, yasa değil.** Nygard'ın dört bölümü fiilî standarttır; Alternatifler
  bölümü sonraki şablonların ve bu programın eklemesidir. Başka bir ekipte farklı bir şablonla
  karşılaşırsan yanlış değildir; asıl soru gerekçenin ve elenen seçeneklerin yazılı olup olmadığıdır.
- **Bu özet de bayatlayabilir.** Yukarıdaki "29 → 85 satır" bir tarih kaydıdır ve değişmez; ama
  bugünkü satır ya da ADR sayısı gibi değerleri bu metinde arama, komutla ölç.

> **Pratik sonuç:** Haftadan ilkeyi al (harita küçük, raf düzenli, gerekçe yazılı, bakım düzenli),
> sayıları yön olarak oku. Kendi sisteminin çalışıp çalışmadığını ajanın davranışından ölç: doğru
> dosyayı açıyor mu, bayat bilgiye dayanarak karar veriyor mu?

---

## Öz-sınav (kendini test et)
1. Bağlam kıtlığının iki yüzü nedir? "Yer var, hepsini koyalım" savunması hangisini gözden kaçırır?
2. `AGENTS.md`'ye bir satır eklemeden önce hangi iki soruyu sorarsın?
3. Bu depoda `AGENTS.md` bir günden kısa sürede (yaklaşık 16 saatte) 29 satırdan 85 satıra çıktı. Bu neden kötü niyetin değil iyi
   niyetin sonucudur ve şişmeyi hangi komut görünür kılar?
4. `ln -s AGENTS.md CLAUDE.md` neden yalnız bir kolaylık değil, bir sapma önlemidir?
5. `docs/` altında menüdeki bütün dalları açıp boş bırakmak neden zararlıdır? Boş bir dal hangi
   durumda yine de işe yarar?
6. Kabul edilmiş bir ADR'nin kararı artık geçersiz. Dosyayı düzenler misin? Ne yaparsın?
7. Rejected ile Superseded arasındaki fark nedir? Birer cümlelik örnek ver.
8. Hangi kararlar ADR'yi hak eder? Değişken adı seçimi neden etmez?
9. "Redis ekleyelim mi?" sorusunda ajan hangi sırayla hangi dosyaları açmalıdır? Ajan hiçbir dosya
   açmadan "bilmiyorum" derse ne eksiktir; bütün `docs/`'u baştan okursa ne bozulmuştur?
10. Bayat belge neden boşluktan kötüdür? "AGENTS.md 30 satır" örneğiyle açıkla.
11. "Ölçülebilen sayıyı gömme, ölçme komutunu göm" kuralını bir sürüm numarasına uygula.
12. Hafta 1'in sökülebilirlik ilkesi ile Hafta 2'nin bahçıvanlık ritüeli arasındaki ortak alışkanlık
    nedir?

### Cevap anahtarı (önce kendin cevapla, sonra bak)
1. Fiziksel sınır (yer biter, taşan kısım kırpılır ya da özetlenir) ve dikkat sınırı (yer olsa bile
   uzun metinde kritik cümle gözden kaçar). Savunma dikkat sınırını gözden kaçırır.
2. "Bu satır bir cevap mı, cevabın adresi mi?" (cevaplar `docs/`'a) ve "ajanın varsayılan
   davranışından sapmayı mı anlatıyor?" (sapmıyorsa sil).
3. Her ekleme tek başına makuldü; toplamı dosyayı şişirdi. Şişme ancak ölçülürse fark edilir:
   `wc -l AGENTS.md`.
4. İki ayrı dosya zamanla birbirinden sapar. Sembolik bağla tek bir dosya vardır, sapma fiziksel
   olarak imkânsızdır.
5. Ajan boş dalı açar, boş bulur ve haritaya güvenini yitirir. Yakında dolduracağın dal ise boşken
   de işe yarar: yeni bilginin nereye gideceği bellidir ve `AGENTS.md`'ye yazma dürtüsünü önler.
6. Düzenlemezsin; tarihçe silinir. Yeni bir ADR yazarsın ve eskisinin durumunu "Superseded by
   ADR-00XX" yaparsın.
7. Rejected: öneri hiç kabul edilmedi (örneğin önerilen bir bağımlılık reddedildi). Superseded: karar
   kabul edildi, uygulandı, sonra yenisiyle aşıldı (örneğin sağlayıcı kararı yeni bir ADR ile
   değişti).
8. Yük taşıyan kararlar: geri alınması pahalı, üstüne başka kararlar binen. Değişken adı ucuzca
   değişir ve üstüne karar binmez; ADR'si gürültüdür.
9. `AGENTS.md` (ASK FIRST: yeni bağımlılık) → `docs/adr/` → ilgili kod; sonra kod yazmadan ADR
   taslağı önerir. Hiç sıçramadan "bilmiyorum" diyorsa harita eksiktir; her şeyi baştan okuyorsa
   harita ansiklopedileşmiştir ya da işaretçiler işe yaramıyordur.
10. Ajan bayat belgeye güvenir ve yanlış karar verir ("şişmemiş, kural ekleyebilirim"). Belge hiç
    olmasaydı ajan `wc -l AGENTS.md` ile gerçeği ölçerdi.
11. Belgeye "Java 17 kullanıyoruz" yazmak yerine sürümün okunduğu yeri ya da komutu yaz (örneğin
    derleme dosyasındaki ayar ya da `java -version`).
12. Kurduğun şey kendiliğinden güncel kalmaz. Düzenli aralıklarla her parçaya "hâlâ gerekli mi,
    hâlâ doğru mu?" diye sorup yük taşımayanı ya da yanlış olanı budamak.

## Kaynak ve lisans
Bu metin bir çeviri değil, programın kendi ders ve kaynak metinlerinden yazılmış **özgün Türkçe
özettir**. Yeni bir olgu eklemez; aşağıdaki metinleri özetler ve birbirine bağlar.

- **Hafta 2 dersleri:** `content/hafta-02/` (Gün 1: AGENTS.md felsefesi; Gün 2: docs/ iskeleti;
  Gün 3: ADR yazmak; Gün 4: kademeli açma; Gün 5: doküman bahçıvanlığı).
- **Ryan Lopopolo (OpenAI), "Harness engineering: leveraging Codex in an agent-first world"**,
  openai.com, 11 Şubat 2026, özellikle "AGENTS.md bir harita" ve docs/ yapısı bölümleri:
  https://openai.com/index/harness-engineering-leveraging-codex-in-an-agent-first-world/
  Programdaki Türkçe çalışma metni: [`harness-engineering-openai.md`](harness-engineering-openai.md)
  §4, §4.1 ve §9. *Şerh: satıcının kendi vakası; mekanizma denenebilir, sayılar öz-bildirimdir.*
- **Michael Nygard, "Documenting Architecture Decisions"** (Cognitect blogu, 15 Kasım 2011): ADR
  biçiminin ilk tarifi. https://cognitect.com/blog/2011/11/15/documenting-architecture-decisions
- **Thoughtworks Technology Radar:** "instruction bloat" (talimat şişmesi) uyarısı;
  [`harness-engineering-openai.md`](harness-engineering-openai.md) §4.1 üzerinden. *Şerh: danışmanlık
  şirketinin deneyime dayalı kanaati.*
- **agents.md konvansiyonu ve 2026 ekosistem durumu:**
  [`program-2026-guncelleme-raporu.md`](program-2026-guncelleme-raporu.md) "Hafta 2" bölümü üzerinden.
  *Şerh: benimseme sayıları kurum ve web araştırması beyanıdır (§7).*

### Bu programdaki ilgili kaynaklar
- [`hafta01-harness-temelleri.md`](hafta01-harness-temelleri.md): Hafta 1 görsel özeti; bu haftanın
  dayandığı okunabilirlik, guide/sensor ve sökülebilirlik ilkeleri.
- [`harness-engineering-openai.md`](harness-engineering-openai.md): haftanın ana kaynağı; harita,
  docs/ yapısı, talimat şişmesi ve çöp toplama.
- [`harness-mekanigi.md`](harness-mekanigi.md): skill'lerin koşullu yüklenmesi, yani kademeli açmanın
  harness tarafındaki karşılığı.
- [`fosa-tartisma-sorulari.md`](fosa-tartisma-sorulari.md): Bölüm 21 (Mimari Kararlar / ADR) tartışma
  soruları; ADR'yi Hafta 5 öncesinde derinleştirmek için.
- [`sokratai-bir-isin-yolu.md`](sokratai-bir-isin-yolu.md): bu deponun kayıtlarının (ADR, plan, test)
  gerçek bir işte nasıl birlikte kullanıldığını gösteren vaka.
- [`00-baslangic-kilavuzu.md`](00-baslangic-kilavuzu.md): reponun "kayıt sistemi" olmasının programın
  hedeflerindeki yeri.
