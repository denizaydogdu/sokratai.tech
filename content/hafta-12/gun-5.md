---
hafta: 12
gun: 5
baslik: "Capstone + final quiz"
---

## Ders

### Bugün ne öğreneceksin?
Bugün 12 haftanın tüm ipliklerini tek bir projede toplamayı ve son bir liderlik becerisini öğreneceksin: **teknik olanı iş diline çevirmek**. Capstone bir bitirme ödevi değil, artık böyle çalıştığının kanıtıdır.

### Temel kavramlar
- **Capstone:** Ayrı ayrı öğrenilen becerilerin tek bir gerçek problem üzerinde birleştirildiği bitirme projesi. Yeni bir konu öğretmez; öğrendiklerinin **birlikte** çalıştığını gösterir.
- **Zincir:** Gerçek bir iş problemi al ve şu adımları sırayla işlet: **spec yaz** (Hafta 3 + Spesifikasyon Şablonu) → **mimari karar ver ve ADR yaz** (Hafta 2 + Hafta 5 trade-off dili) → **ajanla uygula** (sen yönlendirirsin, ajan uygular; Hafta 1) → **incele ve mühürle**: Code-Review Kontrol Listesi + fitness function/ArchUnit (Gün 3 + Hafta 4, 5 ve 9) → **docs/'u güncelle** (Hafta 2).
- **Teknik borç (technical debt):** Bugün hızlı gitmek için bilinçli seçilen kısayolun, ileride faiziyle ödenmesi. Krediye benzer: borç almak kötü değildir, **faizini görmemek** kötüdür. Faiz burada "her yeni özellik biraz daha yavaş çıkıyor" şeklinde ödenir.
- **İş etkisine tercüme:** Yöneticiler "kod karmaşık" cümlesiyle karar veremez. Aynı gerçeği ölçülebilir sonuçlara çevirmek gerekir: teslim süresi, arıza sıklığı, arızadan dönüş süresi, harcanan adam-gün, kaybedilen gelir. Teknik borcu **sayıyla** anlatamıyorsan, o borç bütçe almaz.
- **Kararın geri alınabilirliği:** Kolay geri alınan kararı hızlı ver; geri alınamayan kararı yavaşlat, danış (Hafta 10) ve yaz. Capstone sunumunda bu ayrımı gösterebilmek, kıdemli mimarı acemiden ayıran şeydir.
- **Geri getirme pratiği (retrieval practice):** Bilgiyi tekrar **okumak** değil, kapalı kitap **hatırlamaya çalışmak**. Kalıcılığı sağlayan budur; final tekrarını bu yüzden AI öğretmenden karma sorular hâlinde isteyeceksin.

### Somut örnek
Capstone sunumunda aynı gerçeğin iki anlatımı:

- **Tercüme edilmemiş:** "Sipariş modülü çok bağlı (coupled), testler kırılgan, refactor lazım." Yöneticinin duyduğu: mühendis kodu beğenmemiş. Sonuç: bütçe yok.
- **Tercüme edilmiş:** "Sipariş modülündeki her değişiklik 3 ayrı yeri kırıyor. Son çeyrekte bu alanda 6 üretim hatası çıktı, her biri ortalama 4 saat kesinti demek. Küçük bir özellik 2 gün yerine 5 gün sürüyor. 8 günlük bir ayrıştırma çalışması bu maliyeti ortadan kaldırır; ayrıca geri alınabilir bir adım: beğenmezsek eski yapıya dönebiliriz." Sonuç: bu artık bir mühendis şikâyeti değil, **yatırım teklifidir**.

Fark cümlenin uzunluğunda değil: ikincisi maliyeti, faydayı ve **geri dönüş riskini** birlikte veriyor.

### Sık yapılan hata
İki tuzak: (1) **Capstone'u demo sanmak.** Değerlendirilen şey çalışan ekran değil, **karar zinciridir**: spec var mı, ADR'de reddedilen alternatif yazılı mı, inceleme mühürlü mü, dokümantasyon güncel mi? (2) **Teknik borcu ahlaki bir mesele yapmak.** "Doğru olan bu" demek karar aldırmaz; borcu iş etkisine çevirmek aldırır. Ve unutma: bilinçli alınmış, yazılı ve ölçülen borç bir hata değil, **bir karardır**.

### Değerlendirme rubriği (puanlı)
Capstone'u bu tabloyla puanla. Her kriter 0-3 puan alır; toplam 15 puan. **Geçme koşulu: en az 10 puan ve hiçbir kriterde 0 yok.** 13 ve üstü, işi bir mülakatta ya da ekip içi mimari incelemede savunabileceğin düzeydedir.

| Kriter | 1 puan: başlangıç | 2 puan: yeterli | 3 puan: güçlü |
|---|---|---|---|
| **Mimari görünüm (C4)** | Kutu-ok çizimi var ama lejant, kutu tipi ya da ok açıklaması yok | Context + Container diyagramı var, kutularda ad + tip + sorumluluk yazıyor | Diyagram koddaki gerçek yapıyla örtüşüyor, lejantlı; bir yabancı açıklama istemeden okuyabiliyor |
| **Kararlar (ADR)** | Karar yazılmış ama alternatif ya da gerekçe yok | En az iki ADR: bağlam, karar, reddedilen alternatif, sonuç | ADR'ler ödünleşimi açıkça adlandırıyor ve geri alınabilirliği söylüyor (kolay geri alınan mı, kalıcı mı) |
| **Nitelikler ve otomatik denetim** | Nitelikler sayılmış ama sıralanmamış | Fayda ağacı (utility tree) var, en önemli 2-3 nitelik seçilmiş | Seçilen niteliklerden en az biri fitness function ya da ArchUnit testiyle CI'da otomatik denetleniyor |
| **Riskler ve iş diline tercüme** | Riskler genel ifadelerle listelenmiş | Riskler, hassas noktalar ve ödünleşim noktaları ayrılmış | En büyük risk ya da teknik borç sayıyla anlatılmış (süre, hata sayısı, maliyet) ve bir azaltma adımı önerilmiş |
| **AI kullanım kanıtı** | "AI kullandım" deniyor ama iz yok | Spec, ajanla yapılan oturumun özeti ve inceleme notları saklanmış | Ajanın önerip senin reddettiğin en az bir karar gerekçesiyle yazılı; AI'ın ürettiği kod test ve inceleme kapısından geçmiş |

Kriterde hiçbir iz yoksa o kriter 0 puandır. Puanı kendine verirken dürüst olmanın kolay yolu şu: her puan için **kanıtı göster** (dosya yolu, test adı, ADR numarası). Kanıt gösteremediğin puanı alma.

### Görevlere geçmeden önce
Sunumunu 15 dakikaya sığdırmak için üç soruyu cevaplayacak biçimde kur: ne karar verdim, neyi feda ettim, yanılırsam nasıl geri döneceğim? Bu program tek kişilik çalışmaya göre kurulu; sunacağın bir ekip yoksa iki yoldan birini seç: (1) 15 dakikalık bir anlatım kaydı al (ekran kaydı ya da ses), ya da (2) aynı üç soruyu cevaplayan bir sayfalık yazılı özet hazırla. Yazılı özeti ya da kaydının metin dökümünü AI öğretmenin sohbet kutusuna yapıştır (sohbet yalnız metin kabul eder) ya da kaydı güvendiğin bir meslektaşa ver; yukarıdaki rubrikle puanlamasını ve en zayıf kriteri söylemesini iste. Ekibin varsa sunumu canlı yap, rubriği dinleyicilere dağıt. Sonra final quiz'ini çöz ve 1-11. haftalardan karma tekrar iste. Program bittiğinde iş bitmiyor: **harness'ini her yeni modelde yeniden gözden geçir.**

## Görevler
- [ ] Capstone projesini tamamla ve ekibe 15 dk sun
  > Ne karar verdim: sipariş modülünü ödeme ve stoktan port'larla ayırdım (ADR-0007, ADR-0008)
  > Neyi feda ettim: daha fazla kod ve eşleme sınıfı; ilk özellik bir hafta gecikti
  > Yanılırsam nasıl dönerim: port arayüzü sabit, eski adapter'a dönmek tek bir sınıf değişikliği
  > İş diliyle: değişiklik başına kırılan yer sayısı ve bu alandaki üretim hataları, önce ve sonra
  > Rubrik öz-puanı ve en zayıf kriter: AI kullanım kanıtı (reddettiğim ajan kararını yazmamışım)
- [ ] Final quiz'ini çöz + AI öğretmenden 1-11. haftalardan KARMA final tekrarı iste (geri getirme
      pratiği: 12 haftanın kalıcılığını yeniden okuma değil, hatırlama sağlar)
  > Final quiz'inde yanlış yaptığım konu: ATAM'da hassas nokta ile ödünleşim noktası farkı
  > Tekrar isteğim: "1-11. haftalardan karışık 10 soru sor, cevabı ben yazayım, sonra düzelt"
  > Hatırlayamadıklarım: Hafta 5 fitness function, Hafta 7 sınırda ayrıştırma; bunları yeniden soracağım
- [ ] Programı bitirdin. Şimdi harness'ini her yeni modelde gözden geçirmeyi unutma 🏗️
  > Yeni model çıkınca AGENTS.md'deki kuralları tek tek oku, artık gereksiz olanı sil
  > Aynı 3 görevi (sipariş ucu, migration, retry) yeni modelle yeniden yaptır, testlerin sonucunu karşılaştır
  > Model hangi hatayı artık yapmıyor, hangi yeni hatayı yapıyor: sensor'leri buna göre ekle ya da kaldır
  > Bir sonraki gözden geçirme tarihi takvimde
