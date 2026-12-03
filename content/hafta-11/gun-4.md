---
hafta: 11
gun: 4
baslik: "Partitioning ve transaction'lar"
---

## Ders

### Bugün ne öğreneceksin?
Bugün ayrı ama birbirini besleyen iki konuyu öğreneceksin: veri tek makineye sığmadığında onu **parçalara bölmeyi** (bölümleme / partitioning) ve birden çok okuma/yazmayı "ya hep ya hiç" kuralıyla bir bütün yapan **işlemleri** (transaction). Özellikle ACID'in gerçekte ne vaat ettiğini göreceksin.

### Temel kavramlar
- **Bölümleme (partitioning / sharding):** Veriyi parçalara ayırıp her parçayı farklı makinede tutmak. Amaç: tek makineye sığmayan veriyi ve tek makinenin kaldıramadığı yükü dağıtmak. (Replikasyondan farkı: replikasyon **aynı** veriyi çoğaltır, bölümleme **farklı** veriyi ayırır. Gerçek sistemlerde ikisi birlikte kullanılır.)
- **Anahtar aralığına göre bölümleme (key-range):** Ansiklopedinin ciltleri gibi: A–F birinci makine, G–M ikinci... Aralık sorguları tek makinede biter, ama dağılım bozulabilir.
- **Hash'e göre bölümleme:** Anahtarı bir özet fonksiyonundan geçirip sonuca göre makine seçmek. Yükü dengeler, ama **komşuluğu yok eder** (sırada yan yana olan anahtarlar farklı makinelere dağılır): "1–31 Ocak siparişleri" artık tüm makinelere sorulur.
- **Sıcak nokta (hot spot):** Yükün tek bir parçaya yığılması. Klasik örnek, anahtar olarak tarih seçmektir: bugünün verisi hep aynı makineye düşer, diğerleri boş durur.
- **İşlem (transaction):** Birden çok okuma/yazmayı **tek bir bütün** sayan mekanizma. Ya hepsi olur, ya hiçbiri.
- **ACID'in gerçek anlamı:** *Atomicity* (bölünmezlik) = "birden çok iş aynı anda çalışır" DEĞİL; "yarıda kalırsa hepsi geri alınır" demektir. *Consistency* (tutarlılık) aslında veritabanının değil, **uygulamanın** sorumluluğudur (kural sende, veritabanı sadece taşır). *Isolation* (yalıtım) = eşzamanlı işlemlerin birbirinin yarım kalmış değişikliklerini görmemesi; ideal hâli, sonucun işlemler sırayla çalışmış gibi olmasıdır. *Durability* (kalıcılık) = veritabanı onayladıysa veri diskte kalır.
- **İzolasyon seviyeleri (zayıftan güçlüye):** **Read committed** (yalnız onaylanmış veriyi okursun), **snapshot/repeatable read** (işlem boyunca dünyayı sabit bir fotoğraf gibi görürsün), **serializable** (sonuç, işlemler sırayla çalışmış gibi olur).
- **Anomaliler:** *Kirli okuma* (dirty read): henüz onaylanmamış veriyi görmek. *Kayıp güncelleme* (lost update): iki kişi aynı veriyi okuyup değiştirince birinin değişikliği kaybolur. *Yazma eğriltmesi* (write skew): her işlem tek başına kurala uyar, ikisi birlikte kuralı bozar.

### Somut örnek
Bir hastanede kural şu: **her an en az bir doktor nöbette olmalı.** Nöbetteki iki doktor, Ayşe ve Can, aynı anda "nöbetten çık" düğmesine basıyor. Ayşe'nin işlemi bakıyor: "benden başka Can var" → izin veriyor. Can'ın işlemi bakıyor: "benden başka Ayşe var" → izin veriyor. Her ikisi de tek başına doğruydu; sonuçta **nöbette kimse kalmadı**. Bu **yazma eğriltmesidir** ve snapshot izolasyonu bunu engellemez; engelleyen tek seviye **serializable**'dır. Aynı sistemde "profil fotoğrafı güncelle" akışı için serializable kullanmak ise gereksiz bir performans faturasıdır.

### Sık yapılan hata
En yaygın yanılgı: **"Veritabanım ACID, o hâlde eşzamanlılık sorunlarım yok."** Yaygın veritabanlarının çoğu varsayılan olarak serializable çalışmaz; örneğin PostgreSQL'in varsayılanı read committed'dır. Yani ACID rozeti sende, ama write skew ve lost update riskleri de sende. İkinci hata: bölümleme anahtarını verinin gerçek dağılımına bakmadan, **yalnız koddaki alanlara bakarak** seçmek; müşteri kimliğine göre bölümlersen ve bir müşteri toplam yükün yarısını üretiyorsa (bir ünlünün hesabı gibi), hash bile seni kurtarmaz.

### Görevlere geçmeden önce
İki cümleyi hazırla: "Veritabanımın varsayılan izolasyon seviyesi şudur" ve "bu seviyede bana açık kalan anomali şudur". Bunu bilmiyorsan sistemin doğruluğu hakkında bir varsayımın var, bilgin yok. Bu tür varsayımlar da üretimde, en yoğun saatte kendini gösterir.

**Derinleşmek istersen:** "Bu haftanın kaynakları" kutusundaki **Araç Çağrısı Güvenilirliği** metninin §8 "Laboratuvar: `gorev_isaretle` tekrar çağrılınca ne olur? (önce / sonra)" bölümü, bugünkü kayıp güncellemenin (lost update) bu projedeki birebir örneğini gösterir: görev işaretleme eskiden "oku–tersine çevir–yaz" yapan bir toggle (durumu tersine çeviren anahtar) idi ve iki eşzamanlı çağrı, iki kez çevirmesi gerekirken net olarak yalnız bir kez çeviriyordu. Düzeltme, "çevir" yerine "şu duruma getir" diyen idempotent (kaç kez çalışırsa çalışsın aynı sonucu veren) bir komuttur. Aynı metnin §2 "Yeni RPC id idempotency değildir: anahtar, parmak izi, atomik sahiplenme" bölümündeki idempotency anahtarı ve outbox deseni de bugünkü transaction'ın sınırını dış dünyaya genişletir: dış etki, iş değişikliğiyle aynı transaction'da bir satır olarak yazılır ve teslimat "en az bir kez + tekrar ayıklama" ile güvenceye alınır. Görev için şart değil; "veritabanım ACID, o hâlde güvendeyim" yanılgısının gerçek bir kodda nasıl göründüğünü görmek istersen oku.

## Görevler
- [ ] Bu haftanın kaynaklarındaki DDIA Türkçe çalışma metnini oku (İngilizce kitabın ilgili bölümleri isteğe bağlı tamamlayıcıdır)
- [ ] Kendi DB'nin izolasyon seviyesini öğren ve 1 potansiyel anomaliyi adlandır
  > Veritabanı: PostgreSQL, varsayılan read committed (SHOW default_transaction_isolation ile doğruladım)
  > Anomali: kayıp güncelleme (lost update)
  > Senaryo: iki sipariş stok=1'i aynı anda okuyor, ikisi de 0 yazıyor; tek kalan ürün iki kez satılıyor
  > Önlem adayı: stoğu tek atomik UPDATE ile düşürmek (adet > 0 koşuluyla) ya da SELECT ... FOR UPDATE
