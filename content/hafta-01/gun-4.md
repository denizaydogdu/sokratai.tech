---
hafta: 1
gun: 4
baslik: "Kendini değerlendirme tuzağı"
---

## Ders

### Bugün ne öğreneceksin?
Bugün sensor'ların en kırılgan türünü tanıyacaksın: **ajanın kendi işini değerlendirmesi.** Anthropic'in ölçtüğü bir davranış şu: ajan kendi çıktısını kendinden emin bir dille över. Bu yüzden işi YAPAN ile YARGILAYAN ayrılır. Ayrım prompt'ta (modele yazdığın metinde) değil, **oturumda** yapılır: oturum, ajanla açtığın ve kendi geçmişini taşıyan ayrı bir konuşmadır.

### Temel kavramlar
- **Üretici (generator):** işi yapan ajan, yani kodu yazan taraf.
- **Değerlendirici (evaluator / judge):** çıktıyı eleştirel inceleyen AYRI ajan. Ayrı bir oturumda çalışması şarttır.
- **Yanlılık (bias):** rastgele değil, sistematik olarak tek yöne sapan hata. Buradaki sapma olumlu yönedir: "iyi görünüyor", "doğru çalışıyor", "testler yeterli".
- **Bağlam kirlenmesi:** aynı oturumda ajanın önünde kendi gerekçeleri durur. "Bunu neden böyle yaptım"ın cevabı zaten bağlamdadır; ajan o gerekçeleri yeniden okuyup kendini haklı çıkarır. Temiz bir oturumda o gerekçeler yoktur, yalnız **kod** vardır.

### Somut örnek
Aynı 30 satırlık fonksiyonu iki farklı biçimde sorgula:
1. **Aynı oturumda:** ajana fonksiyonu yazdır, hemen ardından "işini değerlendir" de. Tipik cevap: *"Kod temiz, hata yönetimi yerinde, testler yeterli."* Bir onay listesi ve övgü alırsın.
2. **Temiz oturumda:** yeni bir oturum aç, yalnız kodu ver ve *"bu kodu eleştirel incele, 3 somut kusur bul"* de. Tipik cevap: eksik sınır durumu, yanıltıcı isimlendirme, testin gerçekte neyi doğrulamadığı.

Fark, ikinci oturumdaki modelin daha zeki olmasından değil (çoğu zaman aynı modeldir), ikinci oturumda ajanın **savunacak bir geçmişi olmamasından** gelir. OpenAI'ın deneyinde bu bir döngüye dönüşmüştü: kodu yazan ajan, PR'ı (pull request: kod değişikliğini birleştirme isteği) bitirmek için AYRI inceleyici ajanlardan geri bildirim ister, düzeltir, tekrar ister. Bu, bütün inceleyiciler tatmin olana kadar sürer (Gün 1'de gördüğün "Ralph Wiggum döngüsü"). İnsan bu döngüye yalnız yargı gerektiğinde girer.

Önemli bir sınır: ayrı değerlendirici de sonuçta bir modeldir, o da yanılır. En güvenilir sensor hâlâ **fikri olmayan** sensor'dur: derleyici, test, ArchUnit. Değerlendirici ajan, otomatikleştiremediğin yargılar (okunabilirlik, isimlendirme, tasarım kokusu, yani kötü tasarımı ele veren belirtiler) için vardır; testin yerine değil, **yanına** konur.

### Sık yapılan hata
En yaygın yanılgı, sorunu **prompt'a bir cümle ekleyerek** çözdüğünü sanmaktır: *"Yazdıktan sonra kendi kodunu acımasızca incele."* Bu, yanlılığı bir miktar azaltır ama ortadan kaldırmaz, çünkü değerlendirmeyi yapan, kendi gerekçeleri hâlâ önünde duran aynı ajandır. Ayrımı prompt'ta değil, oturumda yap.

İkinci hata, değerlendiriciye **"iyi mi?"** diye sormaktır. Evet/hayır soruları övgü davet eder. Bunun yerine sayı ve biçim dayat: *"3 somut kusur bul"*, *"bu kodun kırılacağı 2 girdi örneği ver"*, *"testin doğrulamadığı bir davranış söyle"*. Cevabın **iddia** değil **kanıt** içermesini iste.

Üçüncü hata: değerlendiriciye kodu değil, işin özetini verip *"az önce yaptığım işi değerlendir"* demek. Özeti yazan da üretici ajandır; özet zaten savunmadır.

### Görevlere geçmeden önce
Aşağıdaki iki görev bu farkı sana **okutmaz, gösterir**: aynı işi bir kez aynı oturumda, bir kez temiz oturumda değerlendirteceksin. İki cevabı yan yana koyduğunda aradaki ton farkını kendin göreceksin. Bu, bir daha unutmayacağın türden bir gözlemdir.

## Görevler
- [ ] Claude Code/Codex'te küçük bir işi yaptır, sonra AYNI oturumda 'işini değerlendir' de ve cevabı gözlemle
- [ ] Aynı işi TEMİZ bir oturumda 'bu kodu eleştirel incele' diye ver ve farkı not al
  > İş: sipariş tutarına indirim kuponu uygulayan 30 satırlık metot.
  > Aynı oturum: "Kod temiz, sınır durumları ele alınmış, testler yeterli." Somut kusur yok, yalnız övgü.
  > Temiz oturum: kupon tutarı sipariş tutarından büyükse toplam eksiye düşüyor; testlerde bu durum yok.
  > Temiz oturum ayrıca: aynı kupon iki kez uygulanabiliyor; metodun adı, kuponu "kullanıldı" işaretleme yan etkisini gizliyor.
  > Fark: temiz oturum kodu kıran girdi örneği verdi, aynı oturum yalnız iddia etti.
