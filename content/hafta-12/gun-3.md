---
hafta: 12
gun: 3
baslik: "AI-çağı code review kültürü"
---

## Ders

### Bugün ne öğreneceksin?
Kod incelemesinin (code review) merkez sorusu değişti. Bugün yeni soruyu, iyi geri bildirimin nasıl verildiğini, hangi kararların **asla** ajana bırakılmadığını ve iş ters gittiğinde ekibin hatadan öğrenmesini sağlayan aracı (**suçsuz postmortem**) öğreneceksin.

### Temel kavramlar
- **Code review:** Bir değişikliğin, gönderilmeden önce başka bir insan tarafından okunup sorgulanması. Amacı hata yakalamak kadar **bilgiyi yaymaktır**.
- **Değişen soru:** Eskiden "neden böyle yazdın?" sorulurdu. Şimdi asıl soru: **"AI ne uyguladı, sen bunu anlıyor musun?"** İnceleme artık üretimi değil, **kavrayışı ve doğrulamayı** denetler. Mentorluğun ana sahnesi burasıdır.
- **Geri bildirim (feedback):** İyi geri bildirim kişiyi değil davranışı hedefler, somuttur ve bir sonraki adımı söyler. "Bu kod kötü" bilgi taşımaz; "bu retry idempotent olmayan bir çağrıyı sarıyor, çift kayıt riski var; istek anahtarı ekleyelim mi?" hem sorun hem yol gösterir. Soru biçimindeki geri bildirim, junior'ı düşünmeye zorlar; emir biçimindeki geri bildirim yalnızca uygulatır.
- **Geri dönüşü zor karar:** Yapılınca geri alınamayan ya da ancak çok pahalıya geri alınabilen iş: şema göçü (migration), dış sözleşme (API) değişikliği, veri silme, üretim verisine dokunan işlemler. Ölçüt "önemli mi" değil, **geri alınabilir mi**.
- **Suçsuz (blameless) postmortem:** Bir arıza sonrası yapılan, **kişiyi değil sistemi sorgulayan** inceleme. Soru "kim yaptı?" değil, "bu hatayı mümkün kılan neydi ve hangi korkuluğu koyarız?"dır. Suçsuzluk, kimsenin sorumlu olmaması demek değildir; insanlar cezalandırılacağını düşündüğünde bilgi sakladığı ve öğrenmenin durduğu için seçilen bir yöntemdir.

### Somut örnek
Bir junior, AI ile üretilmiş bir göçü (migration) merge ediyor; göç bir sütunu **siliyor** ve üretimde iki saat veri kaybı yaşanıyor.

**Kötü tepki:** "Kim merge etti?" Junior savunmaya geçer, bir daha inisiyatif almaz, ekip hiçbir şey öğrenmez.

**Suçsuz postmortem:** Zaman çizelgesi yazılır, sonra sistem sorgulanır. Bulgular: (a) PR şablonunda "geri dönüşü zor mu?" diye soran bir madde yoktu, (b) göçleri ayrı bir onaya bağlayan kural yoktu, (c) üretim öncesi yedek doğrulanmamıştı. **Aksiyonlar:** PR şablonuna geri-dönülemezlik maddesi, göç dosyalarına zorunlu ikinci onay, yedekten geri dönüş tatbikatı. Dikkat: aksiyonların hiçbiri "daha dikkatli ol" değil; hepsi **sistemi** değiştiriyor. Bu, Hafta 11'deki replikasyon örneğine benzer: orada da sorunu tek bir kişinin hatası değil, sistemin kuruluşu doğuruyordu.

### Sık yapılan hata
İki tuzak: (1) **"Testler yeşil, onaylandı."** Yeşil test, kodun anlaşıldığını göstermez; AI çağında incelemenin işi tam olarak burada başlar. (2) **Suçsuzluğu "kimse hesap vermez" sanmak.** Suçsuz postmortem hesap vermeyi kaldırmaz, hedefini değiştirir: kişiden sisteme. Üçüncü ve sessiz tuzak: olayı hiç yazmamak. O zaman aynı arıza altı ay sonra bir başkasının başına gelir.

### Görevlere geçmeden önce
Kontrol listesini PR şablonuna gömerken iki madde mutlaka bulunsun: **"Bu değişiklik geri alınabilir mi?"** ve **"Gönderen, değişikliği kendi cümleleriyle anlatabiliyor mu?"** İlk 3 PR'da listeyi denetim aracı gibi değil, **mentorluk aracı** gibi kullan: madde okumak yerine soru sor.

## Görevler
- [ ] Kontrol listesini PR şablonuna göm (GitHub PR template)
  > Dosya: .github/pull_request_template.md, her PR açılışında otomatik gelir
  > Madde: Bu değişiklik geri alınabilir mi? Migration varsa geri alma planı nerede?
  > Madde: Gönderen değişikliği kendi cümleleriyle anlatabiliyor ve elenen bir alternatifi söyleyebiliyor mu?
  > Madde: Yeni davranışın testi var mı, test davranışı mı doğruluyor yoksa yalnız yeşil mi?
  > Her zaman insan onayına bağlı: şema değişikliği, sipariş API sözleşmesi değişikliği, veri silme
- [ ] İlk 3 PR'da listeyi mentorluk aracı olarak kullan (juniora sorular sorarak)
  > PR 1 (iptal ucu): "Bu migration'ı geri alman gerekse hangi adımı atarsın?"
  > PR 2 (ödeme retry'ı): "Sağlayıcı isteği aldı ama cevap gelmedi; retry çift tahsilat yapar mı?"
  > PR 3 (stok düşme): "İki sipariş aynı anda gelirse bu kod ne yapar?"
  > Cevaplayamadığı soruyu araştırma görevi olarak bıraktım, cevabı ben vermedim
