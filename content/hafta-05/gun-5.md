---
hafta: 5
gun: 5
baslik: "Sentez + quiz"
---

## Ders

### Bugün ne öğreneceksin?
Bugün yeni kavram öğrenmiyorsun; dört günün kavramlarını **tek bir zincire** dizip aralarındaki nedensellik bağını kuruyorsun. Gün sonunda haftanın tamamını dört cümlede anlatabilmen gerekir.

### Temel kavramlar
Haftanın zinciri şudur:

**yasalar (Gün 1) → nitelikler (Gün 2) → modülerlik (Gün 3) → fitness function'lar (Gün 4)**

Zincir şöyle okunur (her ok bir "bu yüzden" demektir):
- **Her şey bir takastır** (Gün 1), *bu yüzden* neyi kazanıp neyi feda ettiğini bilmen gerekir.
- Neyi kazandığını **nitelikler** söyler (Gün 2): elasticity mi, basitlik mi, güvenlik mi? Adlandırmazsan seçemezsin.
- Seçtiğin niteliği **modülerlik korunabilir kılar** (Gün 3): bağlar zayıf, az ve yakınsa değişiklik ucuzdur; güçlü, yaygın ve uzak bağ her niteliği zamanla aşındırır.
- Ama insan dikkati kalıcı değildir; bu yüzden kuralı **fitness function** otomatik olarak güvenceye alır (Gün 4). Bu, Hafta 1'deki "Sensor"lar ve Hafta 4'teki ArchUnit testleriyle aynı şeydir.

Zinciri tersten de okuyabilmelisin: *"Bu ArchUnit testi hangi bağı sabitliyor? O bağ hangi niteliği koruyor? O nitelik hangi takasın sonucuydu?"* Tersten okuma mimarlığın asıl sınavıdır, çünkü çalışan bir kod tabanına geldiğinde önünde test vardır, gerekçe yoktur.

### Somut örnek (bu projeden)
Zincirin bu projedeki tam hâli, tek satırda:

`ADR-0004 (OpenRouter takası)` → `değiştirilebilirlik niteliği` → `LLM çağrısı yalnız ai/ paketinde (bağın yerelleştirilmesi)` → `claude_yalniz_ai_paketinden testi`

Dört halka da yerinde. Kavram haritanı çizerken bu satırı iskelet olarak al ve kendi ürününden ikinci bir satır üret. Basit bir mermaid (metinden diyagram üreten araç) taslağı yeter:

```mermaid
flowchart LR
  A[Takas / ADR] --> B[Nitelik]
  B --> C[Modülerlik: bağın yeri]
  C --> D[Fitness function]
  D -.->|kural kırılırsa| A
```

Kesikli ok önemlidir: test kırmızı yandığında ilk gideceğin yer kod değil, **kararın kendisidir**. Ya kural hâlâ geçerlidir (kodu düzelt), ya bağlam değişmiştir (yeni ADR yaz). Üçüncü seçenek olan "testi gevşet", bu haftanın reddettiği şeydir.

### Sık yapılan hata
- **Haritayı sözlük gibi çizmek.** Kutulara terim yazıp okları boş bırakmak hiçbir şey öğretmez; değerli olan okların üstündeki "bu yüzden"lerdir.
- **Quiz'e ezberle girmek.** Sorular tanım değil, ayrım sorar: elasticity mi scalability mi, statik bağ mı dinamik bağ mı. Terimi hatırlaman değil, **ikisini ayırabilmen** ölçülüyor.
- **Zinciri tek yönlü öğrenmek.** Yalnız soldan sağa okuyabiliyorsan gerçek kod tabanında kaybolursun.

### Görevlere geçmeden önce
Haritayı elle çizmen de yeter; mermaid kullanırsan harita repoda metin olarak durur ve ajan da okuyabilir (bu, Hafta 1 Gün 3'te öğrendiğin ajan okunabilirliği ilkesidir; Hafta 6 Gün 4'te onu diyagramlara uygulayacağız). Quiz'i çözerken yanlış yaptığın soruyu, **hangi güne ait olduğuyla** birlikte not al: eksik gün, gelecek haftanın tekrar konusudur. Hafta 6 aynı zincirin üstüne kuruluyor: bu haftanın diliyle söylersek, stil seçmek bir nitelik takasını seçmektir.

## Görevler
- [ ] 1 sayfalık kavram haritası çiz (elle/mermaid)
  > İskelet satır: ADR-0004 (OpenRouter takası) → değiştirilebilirlik → LLM çağrısı yalnız ai/ → claude_yalniz_ai_paketinden testi
  > Kendi satırım: ödeme senkron çağrılır (ADR) → bu yüzden güvenilirlik birinci sınıf nitelik
  > → bu yüzden ödeme istemcisi tek pakette, tek sınıfta (bağ yerelleştirildi)
  > → bu yüzden ArchUnit testi: ödeme istemcisini yalnız odeme paketi çağırabilir
  > Kesikli ok: test kırılırsa önce ADR'ye bakarım; bağlam değiştiyse yeni ADR yazarım, testi gevşetmem.
- [ ] Haftalık quiz'i çöz
  > Yanlış (Gün 3): yürütme sırası (Execution) bağını statik sandım; yalnız çalışma anında ortaya çıktığı için dinamik.
  > Yanlış (Gün 2): elasticity (ani yüke otomatik uyum) ile scalability'yi (büyüyen yükü taşıma) karıştırdım.
  > Gelecek haftanın tekrar konusu: Gün 2 ve Gün 3.
