---
hafta: 2
gun: 1
baslik: "AGENTS.md felsefesi: ansiklopedi değil, içindekiler"
---

## Ders

### Bugün ne öğreneceksin?
Bugün tek bir cümleyi kavrayacaksın: **AGENTS.md bir ansiklopedi değil, içindekiler tablosudur.** Nedenini anlarsan "kural dosyasını büyüterek iyileştirme" refleksinden kurtulursun. Bu refleks, harness mühendisliğinin en yaygın ve en sinsi hatasıdır. Bu haftanın konusu, Hafta 1'de okuduğun harness yazısındaki "repo = kayıt sistemi" (bilginin tek doğru kaynağı repodur) bölümünün doğrudan uygulamasıdır.

### Temel kavramlar
- **AGENTS.md:** deponun kökünde duran, ajanın her oturumda okuduğu yönlendirme dosyası. Yaygın bir konvansiyondur; Claude Code aynı içeriği `CLAUDE.md` adıyla arar.
- **Bağlam (context):** ajanın o an önünde duran metnin tamamı: isteğin, okuduğu dosyalar, kurallar, konuşma. Benzetme: bir **valiz**. Büyük olabilir ama sonsuz değildir; kışlık montu koyarsan diş fırçasına yer kalmaz.
- **İşaretçi (pointer):** cevabın kendisi değil, cevabın **adresi**. "Kararlar: docs/adr/" bir işaretçidir.
- **Talimat şişmesi (instruction bloat) → bağlam çürümesi (context rot):** kural dosyasının sürekli büyümesi ve sonunda ajanın uzun metindeki kuralı fiilen görmemesi.

Bağlam kıtlığının **iki** yüzü var; karıştırma:
1. **Fiziksel sınır (yer bitiyor).** Modelin alabildiği metin miktarı sabittir. Dolarsa taşan kısım kırpılır ya da özetlenir. Özetlenirken de hangi ayrıntının önemli olduğu bilinemez.
2. **Dikkat sınırı (yer var ama gözden kaçıyor).** Valiz yarı doluyken bile, 100 satırlık bir metindeki kritik cümleyi bulmak 2000 satırlıktakinden çok daha kolaydır. Gürültü arttıkça sinyal kaybolur. *"Yer var, hepsini koyalım"* savunması bu yüzden yanlıştır.

### Somut örnek
Bu deponun kendi `AGENTS.md`'si (herkese açık depoda kökte duruyor: [github.com/denizaydogdu/sokratai.tech](https://github.com/denizaydogdu/sokratai.tech)) bu ders yazılırken **yaklaşık 100 satır ve 5 başlıktı**. Güncel sayıyı `wc -l AGENTS.md` ile kendin ölç; neden ölçtüğümüzü Gün 5'te göreceksin. Başlıklardan üçü haritanın iskeletidir:
- **Komutlar:** `./mvnw verify`, `./mvnw -Dtest=MimariTestleri test`. Ajan "nasıl doğrularım?" sorusunu tek satırda çözer; Maven kılavuzunu okumasına gerek kalmaz.
- **Sınırlar:** *"ALWAYS: types → config → repo → service → ai → web katman yönüne uy"*, *"ASK FIRST: yeni bağımlılık (önce docs/adr/'ye ADR)"*. ADR, mimari karar kaydıdır (Architecture Decision Record): bir kararı gerekçesiyle tutan kısa dosya; Gün 3'te ayrıntısıyla göreceksin. Kuralın kendisi burada; kuralın **gerekçesi** burada DEĞİL.
- **Nerede ne var:** *"Mimari: ARCHITECTURE.md · Kararlar: docs/adr/ · Planlar: docs/exec-plans/"* (gerçek satır, o günkü ADR numara aralığını da yazar). Bu satırlar birer işaretçidir: içerik değil, yol tarifi verirler.
- **Sonuç:** Ajan "OpenRouter'ı neden seçmişiz?" diye merak ederse cevabı AGENTS.md'de bulamaz ama `docs/adr/0004-openrouter-saglayici.md`'ye gitmesi gerektiğini öğrenir. Bu bir eksiklik değil, **tasarımdır**: ADR'lerin tamamı (bu ders yazılırken 21 taneydi, sayı büyümeye devam ediyor) valizde değil, **rafta** durur; ajan sadece gerekeni indirir.

Aynı bilgi ansiklopedi tarzında yazılsaydı, AGENTS.md'nin içinde bütün ADR'lerin, mimari tablosunun ve borç listesinin **tam metni** olurdu. Ajan her küçük görevde bu yükü taşırdı, asıl kodu okuyacak yeri kalmazdı.

### Sık yapılan hata
Her aksilikten sonra AGENTS.md'ye "makul" bir kural daha eklemek. Tek tek hepsi haklıdır; toplamı zehirdir. **Bu depoda gerçekten yaşandı:** `AGENTS.md` bir günden kısa sürede (yaklaşık 16 saatte, iki takvim gününe yayılan üç commit'le) 29 satırdan 85 satıra çıktı. Yani ilkeyi öğreten metin ile o ilkeyi çiğneyen davranış aynı depoda, aynı günlerde yan yana duruyordu. (Bu commit'ler deponun herkese açık sürümünden önceki eski geçmişte kaldı; bugünkü geçmişte göremezsin.) Talimat şişmesi kötü niyetten değil, **iyi niyetin birikiminden** doğar ve ancak ölçülürse fark edilir: `wc -l AGENTS.md`.

İkinci hata: ajanın zaten bildiği genel iyi pratikleri yazmak ("okunaklı kod yaz", "önce düşün"). Süzgeç şudur: *bu satır, ajanın **varsayılan** davranışından sapmayı mı anlatıyor?* Sapmıyorsa sil, çünkü ajan onu zaten biliyor. Sapıyorsa kalsın, ama tek satır artı tek işaretçi olsun.

> Ölçüt cümlesi: AGENTS.md'ye eklemek istediğin satır bir **cevap** mı, yoksa **cevabın adresi** mi? Cevaplar docs/'a, adresler AGENTS.md'ye.

### Görevlere geçmeden önce
Aşağıdaki görevler sırasıyla: örneği incele, kendi haritanı yaz (satır sınırı kasıtlıdır: kısıt olmazsa ansiklopedi yazarsın), sonra symlink ile CLAUDE.md'yi aynı dosyaya bağla. Üçüncüsü küçük görünür ama iki dosyanın zamanla birbirinden sapmasını (drift) fiziksel olarak imkânsız kılar.

## Görevler
- [ ] AGENTS.md şablonunu incele: ~100 satır, yalnızca 'içindekiler' (komutlar, sınırlar, nerede-ne-var)
  > Komutlar: derleme ve test tek satırda (./mvnw verify); ajan "nasıl doğrularım?" sorusunu buradan çözüyor.
  > Sınırlar: ALWAYS / ASK FIRST / NEVER diye ayrılmış; kuralın kendisi burada, gerekçesi docs/adr/ altında.
  > Nerede ne var: her satır bir adres (Kararlar: docs/adr/), içerik değil.
  > Çıkarımım: eklemek istediğim her satıra "bu bir cevap mı, adres mi?" diye soracağım.
- [ ] Kendi projen için taslak AGENTS.md yaz (<120 satır)
  > Komutlar: ./mvnw verify (derleme + test), ./mvnw spring-boot:run (yerelde çalıştır)
  > ALWAYS: controller → service → repository yönüne uy. NEVER: ödeme sağlayıcısının anahtarını koda ya da git'e yazma.
  > ASK FIRST: yeni bağımlılık ve veritabanı şema değişikliği (migration)
  > Nerede ne var: Mimari: ARCHITECTURE.md · Kararlar: docs/adr/ · Ödeme akışı: docs/odeme-akisi.md
  > Toplam 40 satır; ödeme akışının ayrıntısı burada değil, kendi belgesinde.
- [ ] ln -s AGENTS.md CLAUDE.md symlink'ini kur
  > Depo kökünde: ln -s AGENTS.md CLAUDE.md
  > Kontrol: ls -l CLAUDE.md çıktısında "CLAUDE.md -> AGENTS.md" görünüyor.
  > İkisi de commit'lendi; artık yalnız AGENTS.md düzenleniyor, iki dosya birbirinden sapamaz.
