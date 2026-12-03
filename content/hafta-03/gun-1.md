---
hafta: 3
gun: 1
baslik: "Task spec anatomisi"
---

## Ders

### Bugün ne öğreneceksin?
Bugün bir yapay zekâ ajanına iş verirken kullanılan **görev tarifini** (İngilizcesi: task spec) yazmayı öğreneceksin. Ajan, model ve kod tabanı aynı olsa bile, tarif iyiyse iş bir seferde biter; kötüyse günün düzeltmeyle geçer. Bu haftaki akışın (tarif → plan → yürütme → inceleme) ilk halkası budur.

### Temel kavramlar
- **Ajan (agent):** senin adına kod okuyan, kod yazan ve komut çalıştıran yapay zekâ programı. Claude Code bir ajandır.
- **Task spec (görev tarifi):** ajana verdiğin yazılı iş emri. Sohbette dağınık cümleler değil, dört başlık altında toplanmış bir metin.
- **Goal (hedef):** işin sonunda ortada ne olacağı. Yöntemi değil, **sonucu** yazarsın.
- **Context (bağlam):** ajanın dokunacağı yer: ilgili dosyalar, mevcut yapı, daha önce alınmış kararlar (`docs/adr/`).
- **Constraints (kısıtlar):** yalnız bu göreve ait yasaklar; "şuna dokunma" listesi.
- **Completion Criteria (bitiş kriteri):** "bitti"nin tanımı. **Mekanik** olmalı: çalıştırılabilen bir komut yeşil ya da kırmızı yanmalı.

Benzetme: bir ustaya iş veriyorsun. Kötü emir: *"şu duvarı bir düzelt."* İyi emir: *"Salon duvarını beyaza boya (**hedef**); altında eski yağlı boya var, astar gerekir (**bağlam**); parkeyi örtmeden başlama (**kısıt**); bitti demek = iki kat boya kurumuş ve leke kalmamış olması (**bitiş kriteri**)."* Usta da el de aynı, ama sonuç bambaşka.

Dört unsurun her biri farklı bir kazayı önler: hedef yoksa ajan **yanlış işi kusursuz** yapar; bağlam yoksa var olan kodu bulamaz ve **paralel bir kopyasını** yazar; kısıt yoksa hedefe ulaşırken mimariyi kırar; bitiş kriteri yoksa "bitti" demenin hakemi **sen** olursun; elle doğrulama ise ölçeklenmez.

### Somut örnek
Bu projeye uygun bir alıştırma görevi (depoda yapılmadı: ilerleme yüzdesi bugün yalnız hafta kartlarında görünür, gün kartlarında yok): *"Gün kartlarına ilerleme yüzdesi ekle."*

- **Hedef:** Hafta sayfasındaki her gün kartında tamamlanma oranı görünsün: `3/5 görev (%60)`.
- **Bağlam:** Görev işaretleri `GOREV_ILERLEME` tablosunda `types/GorevIlerlemeKaydi` olarak tutulur; okuma `repo/IlerlemeRepo`, iş kuralı `service/IlerlemeService` üzerinden yapılır. Bir günün toplam görev sayısı içerikten gelir (`types/Gun` kaydındaki `gorevler` listesi). Kartların HTML'i `static/app.js` içinde üretilir, veriyi `web/ProgramController` servis eder.
- **Kısıtlar:** Yüzde hesabı **service katmanında** yapılacak, çünkü `web/` doğrudan `repo/`'ya erişemez (AGENTS.md katman kuralı). Yeni bağımlılık yok. Mevcut API yanıtına alan **eklenir**, var olan alan silinmez. `content/` altındaki müfredat dosyalarına dokunulmaz.
- **Bitiş kriteri:** (1) `./mvnw verify` yeşil. (2) Yeni birim testi geçiyor: 0/5 → %0, 3/5 → %60, 5/5 → %100, hiç görevi olmayan günde sıfıra bölme yok. (3) `./mvnw -Dtest=MimariTestleri test` yeşil. (4) Hafta 3 sayfasındaki kartta `3/5 görev (%60)` yazıyor.

Bu tarifle ajan **kendi kendini denetler**: kodu yazar → `./mvnw verify` çalıştırır → ArchUnit "web repo'ya erişemez" diye hata verirse hesabı `IlerlemeService`'e taşır → tekrar çalıştırır → yeşil. Sen yalnızca sonucu onaylarsın.

### Bitiş kriterini keskinleştir: kabul kriterleri (Verilen / Olduğunda / O zaman)
Bitiş kriterinin en işe yarar biçimi **kabul kriterleridir** (acceptance criteria): her biri tek bir davranışı üç parçayla anlatır. Bu kalıp, Gherkin denen yazım biçiminden gelir; İngilizce anahtar kelimeleri **Given** (verilen: başlangıç durumu), **When** (olduğunda: tetikleyen eylem) ve **Then** (o zaman: beklenen sonuç) şeklindedir. Türkçe yazarken "Verilen / Olduğunda / O zaman" demen yeter. Not: Cucumber'ın (Gherkin dosyalarını test olarak çalıştıran araç) resmî Türkçe Gherkin anahtar kelimeleri (dosya başında `# language: tr`) "Diyelim ki / Eğer ki / O zaman" biçimindedir; bu derste "Verilen / Olduğunda / O zaman" çalıştırılacak bir Gherkin dosyası için değil, düz metin olarak kullanılır.

Neden işe yarar? "Düzgün çalışsın" cümlesini ajan kendi kafasına göre yorumlar. Verilen/Olduğunda/O zaman ise yoruma yer bırakmaz: başlangıç durumu kurulur, istek gönderilir, sonuç beklenenle karşılaştırılır. Her satır doğrudan bir teste dönüşür, test de makinenin "bitti" kararını verir. Ajan hangi durumları ele alması gerektiğini de bu satırlardan öğrenir: yazılmayan kenar durumu çoğu zaman kodda da yoktur.

Bu projeden örnek, `POST /api/gorev/durum` (görevi işaretleme ucu):

- **Verilen** isteğin gövdesinde `hafta` alanı yok, **olduğunda** istek gönderilir, **o zaman** yanıt `400` olur ve hiçbir kayıt yazılmaz.
- **Verilen** müfredatta olmayan bir görev (Hafta 3 Gün 1'de 9. görev), **olduğunda** istek gönderilir, **o zaman** yanıt `404` olur ve kayıt oluşmaz.
- **Verilen** görev zaten tamamlandı olarak işaretli, **olduğunda** aynı istek (`tamamlandi: true`) ikinci kez gönderilir, **o zaman** durum değişmez, yanıt yine `tamamlandi: true` olur. Yani tekrar denenen istek işareti geri almaz (idempotent: aynı isteği tekrarlamak sonucu değiştirmez).

Kuralı spec'e yaz: **her kabul kriteri bir teste dönüşür**; testi olmayan kriter henüz kriter değildir, dilektir. Bu depoda bu ucun 400 senaryoları `ProgramControllerTest`'te gerçekten böyle test edilir. Testin kriteri gerçekten yakalayıp yakalamadığını kaynaklardaki `test-kalitesi-ai-cagi` metni, hata kodlarının (400/404) sözleşmede önceden tanımlanmasını da `api-sozlesme-once` metni anlatır.

### Sık yapılan hata
- **Ölçülemez bitiş kriteri.** *"İlerleme yüzdesi düzgün görünsün, çalışsın."* Bu cümlede "düzgün"ü ölçen bir komut yok, hakem sensin. Doğrusu: *"`./mvnw verify` yeşil ve 3/5 senaryosunu doğrulayan yeni test geçiyor."* Hakem makine olunca, sen başında olmasan bile ajan haksız yere "bitti" diyemez; test kırmızıysa iş bitmemiştir.
- **Kalıcı kuralı prompt'a doldurmak.** *"Katman yönüne uy"* her görevde geçerlidir; yeri `AGENTS.md`'dir (Hafta 2). *"content/'e dokunma"* yalnız bu göreve aittir; yeri spec'tir. Kalıcı kuralları her prompt'a kopyalamak, kıt olan bağlamı israf eder.

### Görevlere geçmeden önce
Spec, Hafta 1'deki **Guide** fikrinin en somut hâlidir: iş başlamadan yönlendirir. Şimdi kendi şablonunu kur ve gerçek bir işte dene. Yazarken kendine tek soru sor: *"Bu tarifi hiç tanımadığım bir ajana versem, 'bitti' dediğinde ona inanabilir miyim?"* Cevabın dayanağı çalıştırılabilir bir komutsa, tarifin hazırdır.

## Görevler
- [ ] Spec çatısını (Goal/Context/Constraints/Completion) bir şablon dosyası olarak repoya koy, ekibine uyarla
  > Dosya: docs/spec-sablonu.md; dört başlık, her birinin altında tek satır yönerge
  > Hedef: işin sonunda ne olacak (yöntem değil, sonuç). Bağlam: dokunulacak sınıflar ve ilgili ADR.
  > Kısıtlar: yalnız bu göreve ait yasaklar; kalıcı kurallar AGENTS.md'de kalır.
  > Bitiş kriteri: çalıştırılabilir komut ve Verilen / Olduğunda / O zaman satırları.
  > Ekibe uyarlama: "Veritabanı şeması değişiyor mu?" sorusu eklendi.
- [ ] Gerçek bir görevi bu şablonla yaz
  > Hedef: stokta olmayan ürün içeren sipariş reddedilsin, stok ve ödeme hiç değişmesin.
  > Bağlam: SiparisService.siparisOlustur(), StokService; tek transaction kararı docs/adr/0001'de.
  > Kısıtlar: yeni bağımlılık yok; yanıttaki mevcut alanlar silinmez; ödeme çağrısı stok kontrolünden önce yapılmaz.
  > Kabul: Verilen ürünün stoğu 0, olduğunda POST /api/v1/siparisler gönderilir, o zaman 422 döner ve stok değişmez.
  > Bitiş: ./mvnw verify yeşil ve bu kabul kriterinin testi geçiyor.
