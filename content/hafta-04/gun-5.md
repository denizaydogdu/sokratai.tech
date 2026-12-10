---
hafta: 4
gun: 5
baslik: "LLM dostu hata mesajları + quiz"
---

## Ders

### Bugün ne öğreneceksin?
Bu hafta çitleri kurdun: mekanik zorlama (Gün 1), ArchUnit (Gün 2), import-linter (Gün 3), güvenlik kapıları (Gün 4). Bugün son adımı atacaksın: bu çitlerin mesajlarını **ajanın okuyup anlayacağı** hâle getirmek. Çünkü kırmızı yanan ama ne yapılacağını söylemeyen bir kontrol, ajanı düzeltmeye değil **tahmine** iter. Haftayı quizle kapatacaksın.

### Temel kavramlar
- **Hata mesajı = arayüz:** ihlal anında ajanın gördüğü tek şey mesajdır. Mesaj neyse, ajanın bildiği odur.
- **Remediation guidance (düzeltme talimatı):** hatanın **nasıl** giderileceğini söyleyen kısım. İyi mesajın ayırt edici parçası budur.
- **Kör mesaj:** yalnız "bir şey bozuldu" diyen mesaj. Kural adı ve satır numarası verir, çıkış yolu vermez.
- **`.because(...)`:** ArchUnit'te kuralın gerekçesini **ihlal çıktısına yazdıran** cümle. Javadoc yorumundan farkı: yorumu ajan ancak dosyayı açarsa görür, `.because(...)` metni **hata çıktısına** girer.
- **Kapanan döngü:** ajanın kırmızıyı görüp kendi kendine düzeltmesi ve sana hiç sormaması.

Benzetme: **yazıcı.** Kâğıdı bitmiş bir yazıcı ekrana `Error 0x8007000E` yazarsa arama motoruna koşarsın. **"Kâğıt bitti: 2. çekmeceye A4 koyun"** yazarsa 20 saniyede halledersin. Hata aynı hatadır; fark, mesajın **ne yapacağını söylemesidir**.

Ajan için de böyledir, ama bir farkla: **ajan takıldığında çoğu zaman dışarıda arama yapmaz; elindeki ipuçları hata mesajı ve senin repondur.** Mesaj körse tahmine başlar; en sık seçtiği yol kuralı gevşetmek ya da testi devre dışı bırakmaktır. Bu da çiti kesip patikayı açmak demektir (Gün 1).

İyi mesajın üç parçası vardır:
- **NE bozuldu:** ihlal edilen kural, insan diliyle (yalnız kural adıyla değil).
- **NEDEN yanlış:** hangi ilke veya karar çiğnendi. Ajanın "kuralı silerim" refleksini kesen kısım budur.
- **NASIL düzeltilir:** somut adım ve **nereye bakacağı**. Mesajın içine ansiklopedi koyma, **adres** koy (Hafta 2'deki işaretçi mantığı).

### Somut örnek
Bu projede `web` katmanı `repo`'ya doğrudan eriştiğinde:

- **Kör mesaj (kötü):** `ERROR: layer violation in MimariTestleri.katman_kurali` (katman ihlali). Ajanın anladığı: "bir şey kırıldı." Muhtemel tepkisi: testi devre dışı bırakmak ya da katman tanımını değiştirmek.
- **Yol gösteren mesaj (iyi):**
  `ERROR: web katmanı repo'ya doğrudan erişemez (ProgramController → IlerlemeRepo).`
  `[Neden: katman yönü types → config → repo → service → ai → web tek yönlüdür; web yalnız service'i çağırır.]`
  `[Düzeltme: Çağrıyı service/IlerlemeService üzerinden yap. Kuralı gevşetme. Gerçekten yeni bir katman gerekiyorsa önce docs/adr/ altına ADR aç; bkz. AGENTS.md katman kuralı.]`

Döngü artık insanı beklemeden kapanır: ajan kodu yazar → `./mvnw verify` → **kırmızı** → mesajı okur → çağrıyı `IlerlemeService`'e taşır → tekrar çalıştırır → **yeşil**. Sen bu döngünün hiçbir adımında yoksun.

Uygulama ayrıntısı: `MimariTestleri` içindeki `[Guidance: ...]` notları şu an **Javadoc yorumunda** duruyor: ajan bunları dosyayı açarsa görür, hata çıktısında **görmez**. Talimatı çıktıya taşımanın yolu, kurala `.because(...)` eklemektir: `.because("web yalnız service'i çağırır; çağrıyı IlerlemeService'e taşıyın (bkz. AGENTS.md)")`. Kural aynı kalır; **ajana ulaşan bilgi** değişir.

### Sık yapılan hata
İki uçtan birine düşmek: mesajı **çok kısa** bırakmak (yalnız kural adı) ya da **çok uzun** yazmak (mesaja üç paragraf mimari felsefesi doldurmak). İkincisi de zarar verir; her ihlalde o metin bağlamı işgal eder. Doğru denge: kısa gerekçe + tek somut adım + bir **adres**. Üçüncü hata, "neden" kısmını atlamaktır. Gerekçesiz bir yasak, ajanın gözünde gevşetilebilecek keyfî bir engeldir.

### Görevlere geçmeden önce
Ölçüt şu: hata mesajını, kod tabanını hiç tanımayan birine göster. *"Şimdi ne yapmalıyım?"* sorusuna mesajın kendisi cevap veriyorsa mesaj LLM (büyük dil modeli) dostudur; cevap için başka yere bakması gerekiyorsa **o adresi mesaja ekle**. Bugün bir özel lint kuralını seçip mesajını üç parçalı hâle getir, sonra haftalık quizi çöz.

## Görevler
- [ ] 1 özel lint kuralına düzeltme talimatı (remediation guidance) ekle
  > Kural: katman_kurali (ArchUnit). Önce çıktı yalnız kural adını ve ihlal eden sınıfları veriyordu.
  > Eklenen: .because("controller yalnız service'i çağırır; çağrıyı SiparisService üzerinden yap, kuralı gevşetme (bkz. AGENTS.md)")
  > Ne bozuldu: ArchUnit çıktısında zaten var. Neden ve nasıl düzeltileceği artık mesajda.
  > Deneme: bilerek ihlal yazdım; ajan mesajı okudu, çağrıyı service'e taşıdı, bana soru sormadı.
- [ ] Haftalık quiz'i çöz
  > Her soru için: seçtiğin şık ve tek cümle gerekçe (ör. "Kör mesaj ajanı tahmine iter; neden ve nasıl kısmı eksik").
  > Yanlış yaptığın soru için: dönüp okuyacağın gün (ör. "forbidden ile independence'ı karıştırdım: Gün 3").
