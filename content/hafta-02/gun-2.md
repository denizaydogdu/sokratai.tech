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
