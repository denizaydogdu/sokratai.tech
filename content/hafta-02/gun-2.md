---
hafta: 2
gun: 2
baslik: "docs/ iskeletini kur"
---

## Ders

### Bugün ne öğreneceksin?
Dün AGENTS.md'yi bir **haritaya** indirgedin. Bugün haritanın işaret ettiği yeri kuracaksın: `docs/` ağacı. Amaç, her bilgi türüne önceden bir **ev** vermek, çünkü evi olmayan bilgi ya AGENTS.md'yi şişirir ya da hiç yazılmaz.

### Temel kavramlar
- **docs/ ağacı:** ayrıntılı bilginin tutulduğu, alt dizinlere ayrılmış klasör. AGENTS.md'nin işaretçileri buraya bakar.
- **ADR (Mimari Karar Kaydı / Architecture Decision Record):** "şunu şu yüzden seçtik" kaydı; yarın ayrıntısına gireceksin. Yeri: `docs/adr/`.
- **ExecPlan (yürütme planı):** birden çok adımlı bir işin planı ve ilerleme günlüğü. Yeri: `docs/exec-plans/`, tercihen `active/` ve `completed/` (etkin ve tamamlanmış) diye ikiye ayrılır. Böylece "hangisi hâlâ geçerli?" sorusunu klasörün adı cevaplar.
- **Design doc (tasarım belgesi):** bir özelliğin nasıl kurulacağının, kod yazılmadan önceki anlatımı.
- **Teknik borç (technical debt):** bilerek ertelenmiş düzeltme. Yazılmazsa unutulur; yazılırsa takip edilebilir bir kaleme dönüşür.
- **İskelet (skeleton):** içi henüz boş ama başlıkları ve dizinleri hazır yapı.

### Somut örnek
OpenAI'ın deneyindeki ağaç şuydu: `design-docs/`, `exec-plans/active` + `exec-plans/completed`, `product-specs/`, `references/`, artı kökte `ARCHITECTURE.md`, `QUALITY_SCORE.md`, `SECURITY.md`. Bu bir **menü**, zorunlu liste değil.

Bu depo aynı fikrin küçük hâlini uyguluyor:
- `ARCHITECTURE.md`: katman tablosu ve tek yönlü bağımlılık kuralları. Kökte durur, çünkü en sık bakılan belgedir.
- `docs/adr/`: numaralı karar kayıtları (`0001-spring-boot-spring-ai.md` ile başlar; güncel listeyi `ls docs/adr/` gösterir).
- `docs/exec-plans/`: faz planları.
- `docs/tech-debt-tracker.md`: bilinen borçlar.
- `docs/SECURITY.md`: güvenlik notları.

Kritik nokta: `AGENTS.md`'nin "Nerede ne var" başlığı bu dosyaların **tam yolunu** vermelidir. Yapı ile harita birbirine bağlıdır: ağaca yeni bir dal eklersen haritaya da bir satır eklersin. Haritada karşılığı olmayan dal ajan için görünmezdir. Bu depoda da kontrol etmesi kolay: yukarıdaki listede `docs/SECURITY.md` var; `AGENTS.md`'nin haritasında da var mı, bak. Yoksa o dosya ajan için görünmez kalır.

Boş dizin bile işe yarar. `docs/exec-plans/` bugün boşsa bile, yarın plan yazman gerektiğinde "bunu nereye koysam?" diye düşünmezsin. Daha da önemlisi, o planı AGENTS.md'nin içine yazma dürtüsüne kapılmazsın. İskeletin asıl işi, yanlış yere yazmayı **zorlaştırmaktır**.

### Sık yapılan hata
İki uç var, ikisi de sık:
- **Kopyala-yapıştır iskelet.** Yukarıdaki yedi başlığı olduğu gibi kurup hiçbirini doldurmamak. Altı ay sonra elinde boş klasörlerden oluşan bir müze olur; ajan `docs/product-specs/` diye bir yer olduğunu görür, açar, boş bulur ve haritaya olan güvenini yitirir. Kural: **doldurmayacağın dalı açma.** Üç dalla başla, ihtiyaç çıkınca ekle.
- **Her şeyi tek dosyaya yığmak.** `docs/notlar.md`. Bu, AGENTS.md şişmesinin kılık değiştirmiş hâlidir: ajan aradığını bulamaz, sen de yeni bilgiyi nereye yazacağını bilemezsin.

Bir de sessiz hata: dizini kurup **AGENTS.md'ye işaretçi eklememek.** Depoda duran ama hiçbir haritada görünmeyen belge, Hafta 1'in diliyle yok hükmündedir.

### Görevlere geçmeden önce
Aşağıdaki üç görevle iskeleti gerçekten kuracaksın: önce dizinleri açacaksın, sonra ARCHITECTURE.md'ye 10 satırlık bir harita çizeceksin (10 satır kısıtı kasıtlı: seni sistemin özünü süzmeye zorlar), en sonda teknik borç dosyasını üç gerçek borçla açacaksın. Boş dosya bırakmamak, bugünkü dersin kendi kuralıdır.

İskeleti kurarken sırayı izle:

```sahne
baslik: docs/ iskeletini kurmak: üç dalla başla, haritaya bağla, boş bırakma
onek: iskelet
---
<svg viewBox="0 0 640 538" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="docs iskeleti altı adımda kurulur: dolduracağın dalları seç, boş kalacak dalları açma; dizinleri .gitkeep ile ve kökte ARCHITECTURE.md ile oluştur; AGENTS.md haritasına her dalın tam yolunu ekle; ARCHITECTURE.md'ye on satırlık katman haritası çiz; docs/tech-debt-tracker.md dosyasını üç gerçek borçla ve tarih ile erteleme nedeniyle aç; yapı ile haritayı aynı PR'da büyüt" font-family="system-ui">
  <defs>
    <marker id="iskelet-ok" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#5D7789"/></marker>
  </defs>
  <text x="320" y="22" text-anchor="middle" font-size="12.5" font-weight="700" fill="#1C3247">docs/ iskeletini kurmak: üç dalla başla, haritaya bağla, boş bırakma</text>
  <text x="320" y="40" text-anchor="middle" font-size="8.8" fill="#5D7789">Her bilgi türüne önceden bir ev aç; evi olmayan bilgi AGENTS.md'yi şişirir ya da hiç yazılmaz.</text>

  <g id="iskelet-adim-1">
    <rect x="20" y="56" width="600" height="66" rx="9" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
    <circle cx="42" cy="77" r="10" fill="#186399"/>
    <text x="42" y="81" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">1</text>
    <text x="60" y="80" font-size="9.3" font-weight="700" fill="#1C3247">Dolduracağın dalları seç</text>
    <text x="36" y="97" font-size="8.2" fill="#1C3247">üç ev aç: docs/adr/, docs/exec-plans/active ve completed, docs/tech-debt-tracker.md</text>
    <text x="36" y="112" font-size="8.2" fill="#5D7789">boş kalacak product-specs/ ve references/ dallarını hiç açma</text>
  </g>

  <g id="iskelet-adim-2">
    <line x1="320" y1="122" x2="320" y2="134" stroke="#5D7789" stroke-width="1.6" marker-end="url(#iskelet-ok)"/>
    <rect x="20" y="136" width="600" height="66" rx="9" fill="#FFFFFF" stroke="#5D7789" stroke-width="1.5"/>
    <circle cx="42" cy="157" r="10" fill="#5D7789"/>
    <text x="42" y="161" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">2</text>
    <text x="60" y="160" font-size="9.3" font-weight="700" fill="#1C3247">Dizinleri aç, boş bırakma</text>
    <text x="36" y="177" font-size="8.2" fill="#1C3247">dizinlere .gitkeep ekle, kökte ARCHITECTURE.md dosyasını oluştur</text>
    <text x="36" y="192" font-size="8.2" fill="#5D7789">amaç boş klasör müzesi değil, yarın dolacağını bildiğin ev</text>
  </g>

  <g id="iskelet-adim-3">
    <line x1="320" y1="202" x2="320" y2="214" stroke="#5D7789" stroke-width="1.6" marker-end="url(#iskelet-ok)"/>
    <rect x="20" y="216" width="600" height="66" rx="9" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.5"/>
    <circle cx="42" cy="237" r="10" fill="#C77A17"/>
    <text x="42" y="241" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">3</text>
    <text x="60" y="240" font-size="9.3" font-weight="700" fill="#1C3247">Haritaya her dalı yaz</text>
    <text x="36" y="257" font-size="8.2" fill="#1C3247">AGENTS.md "Nerede ne var" başlığına her yeni dalın tam yolunu ekle</text>
    <text x="36" y="272" font-size="8.2" fill="#5D7789">haritada karşılığı olmayan dal ajan için yok hükmündedir</text>
  </g>

  <g id="iskelet-adim-4">
    <line x1="320" y1="282" x2="320" y2="294" stroke="#5D7789" stroke-width="1.6" marker-end="url(#iskelet-ok)"/>
    <rect x="20" y="296" width="600" height="66" rx="9" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
    <circle cx="42" cy="317" r="10" fill="#25804C"/>
    <text x="42" y="321" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">4</text>
    <text x="60" y="320" font-size="9.3" font-weight="700" fill="#1C3247">ARCHITECTURE.md: 10 satırlık harita</text>
    <text x="36" y="337" font-size="8.2" fill="#1C3247">istemci → SiparisController → SiparisService → repository → PostgreSQL</text>
    <text x="36" y="352" font-size="8.2" fill="#5D7789">kural: controller repo'ya doğrudan gitmez; dış çağrı yalnız OdemeIstemcisi'nden çıkar</text>
  </g>

  <g id="iskelet-adim-5">
    <line x1="320" y1="362" x2="320" y2="374" stroke="#5D7789" stroke-width="1.6" marker-end="url(#iskelet-ok)"/>
    <rect x="20" y="376" width="600" height="66" rx="9" fill="#FBEDEA" stroke="#BE4433" stroke-width="1.5"/>
    <circle cx="42" cy="397" r="10" fill="#BE4433"/>
    <text x="42" y="401" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">5</text>
    <text x="60" y="400" font-size="9.3" font-weight="700" fill="#1C3247">Teknik borcu üç gerçek kalemle aç</text>
    <text x="36" y="417" font-size="8.2" fill="#1C3247">zaman aşımı olmayan ödeme çağrısı · eşzamanlı stok testi yok · indirim controller'da</text>
    <text x="36" y="432" font-size="8.2" fill="#5D7789">her satıra eklenme tarihini ve neden ertelendiğini yaz</text>
  </g>

  <g id="iskelet-adim-6">
    <line x1="320" y1="442" x2="320" y2="454" stroke="#5D7789" stroke-width="1.6" marker-end="url(#iskelet-ok)"/>
    <rect x="20" y="456" width="600" height="66" rx="9" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.5"/>
    <circle cx="42" cy="477" r="10" fill="#4F46E5"/>
    <text x="42" y="481" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">6</text>
    <text x="60" y="480" font-size="9.3" font-weight="700" fill="#1C3247">Yapı ile haritayı birlikte büyüt</text>
    <text x="36" y="497" font-size="8.2" fill="#1C3247">yeni dal ve AGENTS.md işaretçisi aynı PR'da eklenir; biri eksikse harita yalan söyler</text>
    <text x="36" y="512" font-size="8.2" fill="#5D7789">ihtiyaç çıkınca dal aç; boş kalan dal ajanın haritaya güvenini sarsar</text>
  </g>
</svg>
---
1. **Dolduracağın dalları seç:** Bugün dolduracağın üç yeri belirle: `docs/adr/`, `docs/exec-plans/active` + `completed` ve `docs/tech-debt-tracker.md`. Boş kalacak `product-specs/` ve `references/` dallarını hiç açma.
2. **Dizinleri aç, boş bırakma:** Dizinleri `.gitkeep` ile repoya ekle, kökte `ARCHITECTURE.md` dosyasını oluştur. Amaç boş klasör müzesi değil, yarın dolacağını bildiğin evdir.
3. **Haritaya her dalı yaz:** `AGENTS.md` dosyasının "Nerede ne var" başlığına her yeni dalın tam yolunu ekle; haritada karşılığı olmayan dal ajan için görünmezdir.
4. **ARCHITECTURE.md'ye 10 satırlık harita çiz:** İstemci → `SiparisController` → `SiparisService` → repository → PostgreSQL. Kural: controller repository'ye doğrudan gitmez; dış çağrı yalnız `OdemeIstemcisi`'nden çıkar.
5. **Teknik borcu üç gerçek kalemle aç:** `docs/tech-debt-tracker.md` dosyasına bilinen üç borcu yaz: zaman aşımı ayarlı olmayan ödeme çağrısı, eşzamanlı siparişte stok testinin yokluğu ve controller içindeki indirim hesabı; her satıra tarih ve erteleme nedenini ekle.
6. **Yapı ile haritayı birlikte büyüt:** Yeni dal ve `AGENTS.md` işaretçisi aynı PR'da eklenir; biri eksikse harita yalan söyler. İhtiyaç çıkınca dal aç, kullanmadığın boş klasörü açma.
```

## Görevler
- [ ] docs/ iskeletini repoya ekle
  > docs/adr/ (ilk karar kaydı yarın), docs/exec-plans/active/ ve completed/, docs/tech-debt-tracker.md
  > Boş klasörler git'te görünsün diye içlerine .gitkeep konuldu; kökte ARCHITECTURE.md
  > Açmadıklarım: product-specs/, references/; dolduracak içeriğim henüz yok.
  > AGENTS.md "Nerede ne var" başlığına her yeni dal için tek satır yol eklendi.
- [ ] ARCHITECTURE.md'ye mevcut sistemin 10 satırlık haritasını çiz
  > İstemci → SiparisController (REST, /api/v1/siparisler) → SiparisService
  > SiparisService → StokService (stok kontrolü) ve OdemeIstemcisi (dış ödeme sağlayıcısına HTTP çağrısı)
  > SiparisService ve StokService → repository sınıfları → PostgreSQL
  > Kural: controller repository'ye doğrudan gitmez; dış çağrı yalnız OdemeIstemcisi'nden çıkar.
  > Ayrıntı: Kararlar docs/adr/ · Ödeme akışı docs/odeme-akisi.md
- [ ] tech-debt-tracker.md dosyasını başlat, bilinen 3 borcu yaz
  > 1. Ödeme çağrısında zaman aşımı ayarlı değil; sağlayıcı yavaşlarsa istek uzun süre asılı kalıyor.
  > 2. Aynı ürüne eşzamanlı gelen iki siparişte stoğun eksiye düşüp düşmediğini gösteren test yok.
  > 3. İndirim hesabı SiparisController içinde; SiparisService'e taşınacak.
  > Her satırda: eklenme tarihi ve neden ertelendiği.
