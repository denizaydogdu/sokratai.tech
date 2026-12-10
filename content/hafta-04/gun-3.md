---
hafta: 4
gun: 3
baslik: "Katman testinin Python karşılığı: import-linter (kavramsal genişlik dersi)"
---

## Ders

### Bugün ne öğreneceksin?
Bugün bir **genişlik dersi** var: dünkü fikrin (katman kuralını otomatik olarak zorlamak) Java'ya özgü olmadığını göreceksin. Python tarafındaki karşılığı **import-linter**. Bunu öğrenmenin amacı Python yazmak değil; **ilkeyi araçtan ayırmak**. Yarın başka bir dile geçtiğinde arayacağın şeyin adını bileceksin.

### Temel kavramlar
- **import (içe aktarma):** bir Python dosyasının başka bir modülün kodunu kullanmak için yazdığı satır. Bağımlılık burada doğar; kural da burada zorlanır.
- **import-linter:** Python projelerinde modüller arası bağımlılıkları **sözleşmelere** karşı denetleyen araç. ArchUnit'in yaptığını, `import` grafiği üzerinde yapar.
- **Sözleşme (contract):** yazılı kural tanımı. import-linter'ın üç ana türü vardır:
  - **`layers`:** katman sırasını tanımlar; üsttekiler alttakileri kullanabilir, tersi yasaktır. ArchUnit'teki `layeredArchitecture()`'ın karşılığıdır.
  - **`forbidden`:** "şu modül şuna asla bağımlı olamaz" der. ArchUnit'teki `noClasses().should().dependOnClassesThat()`'in karşılığıdır.
  - **`independence`:** birden çok modülün birbirine **hiç** dokunmamasını şart koşar; kardeş modülleri ayrı tutmak için kullanılır.
- **Yapılandırma yeri:** `pyproject.toml` ya da ayrı bir `.importlinter` dosyası.
- **`lint-imports`:** sözleşmeleri denetleyen komut. İhlalde sıfırdan farklı çıkış kodu döner; bu yüzden CI'da **bloklayıcı kapı** olarak kullanılabilir.

### Somut örnek
Bu projenin katman yönü şudur: `types` → `config` → `repo` → `service` → `ai` → `web`. Aynı kuralı Python'da kursaydın, `pyproject.toml` içine kabaca şunu yazardın:

```toml
[[tool.importlinter.contracts]]
name = "Katman yonu"
type = "layers"
layers = ["ai_ogretmen.web", "ai_ogretmen.ai", "ai_ogretmen.service", "ai_ogretmen.repo", "ai_ogretmen.types"]
```

Listede üstte olan alttakini kullanabilir; alttaki üsttekini **kullanamaz**. `web` içinde `from ai_ogretmen.repo import ...` satırı belirdiği an `lint-imports` kırmızı yanar. Bu, `./mvnw verify` sırasında ArchUnit'in *"Layer 'Repo' may only be accessed by ['Service', 'Ai']"* (Repo katmanına yalnız Service ve Ai erişebilir) demesiyle aynı şeydir.

Eşleştirme böylece netleşir: `layers` ↔ `layeredArchitecture()`, `forbidden` ↔ `noClasses()...dependOnClassesThat()`, `independence` ↔ `slices()...should().notDependOnEachOther()` (dilimlerin birbirine hiç bağımlı olmaması; Gün 2'deki döngü yasağından daha katıdır). İki araç da aynı üç şeyi yapar: **kuralı koda çevirir**, **CI'da bloklar**, **ihlali isimle raporlar.**

Bir fark not etmeye değer: ArchUnit derlenmiş sınıfları (bytecode) inceler, import-linter kaynak koddaki `import` satırlarını. Pratik sonuç: import-linter yalnız import ile kurulan bağımlılıkları görür; dinamik yükleme ile bu denetimden kaçmak mümkündür. Yani araç ne kadar iyi olursa olsun, kaçış yolları hep kalır. Bu yüzden mekanik kural, kod incelemesinin yerine değil, **ona ek olarak** kurulur.

### Sık yapılan hata
En sık hata, aracı kurup **bloklayıcı yapmamaktır**. `lint-imports` yerelde çalışır, herkes çıktısını görür, kimse durmaz. Böylece araç yalnızca rapor üreten bir şeye dönüşür ve ihlaller birikir. Kuralın gerçek olması için CI'da işi **durdurması** gerekir (Gün 1: "çiğnendiğini bana kim söyleyecek?"). İkinci hata, sözleşmeleri projenin gerçek yapısına bakmadan yazmaktır: mevcut kodla hiç örtüşmeyen bir katman listesi yüzlerce ihlal üretir, ekip de en kolay yolu seçip sözleşmeyi gevşetir. Bu, Gün 2'deki tuzağın aynısıdır.

### Görevlere geçmeden önce
Bugün bir şey **kurmak zorunda değilsin**; asıl kazanç eşleştirmeyi görmek. Önce üç sözleşme tipini oku ve her birinin ArchUnit karşılığını yaz. Sonra ikisinin CI'da nasıl bloklayıcı kapıya dönüştüğünü karşılaştır. Kendi projende ArchUnit yoksa (ya da projen Java değilse) karşılaştırmayı bu programın deposundaki örnek üzerinden yap: `src/test/java/tr/velzon/aiogretmen/MimariTestleri.java`, herkese açık depoda: [github.com/denizaydogdu/sokratai.tech](https://github.com/denizaydogdu/sokratai.tech). Projen Python ise import-linter'ı doğrudan kendi kodunda deneyebilirsin. İstersen küçük bir Python örneğinde `lint-imports` çalıştırıp kırmızı yanışını kendi gözünle gör.

## Görevler
- [ ] import-linter'ın layers / forbidden / independence sözleşmelerini incele; ArchUnit karşılıklarını eşleştir
  > layers ↔ layeredArchitecture(): katman sırası; alttaki üsttekini kullanamaz.
  > forbidden ↔ noClasses().should().dependOnClassesThat(): şu modül şuna asla bağımlı olamaz.
  > independence ↔ slices().should().notDependOnEachOther(): kardeş modüller birbirine hiç dokunmaz.
  > Fark: ArchUnit derlenmiş sınıfları (bytecode), import-linter kaynak koddaki import satırlarını inceler.
- [ ] ArchUnit ve import-linter'ın CI'da nasıl bloklayıcı kapı olduğunu karşılaştır (projende ArchUnit yoksa bu programın deposundaki örneğe bak); istersen küçük bir Python örneğinde dene
