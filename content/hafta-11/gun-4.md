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

Ayşe ile Can'ın iki işlemini yan yana, adım adım izle.

```sahne
baslik: Yazma eğriltmesi: iki doğru işlem nasıl bozuk bir sonuç üretir?
onek: bolum
---
<svg viewBox="0 0 640 304" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Yazma eğriltmesi: Ayşe ve Can aynı anda nöbetten çıkmak ister, iki işlem de kendi fotoğrafında öbür doktoru nöbette görüp izin verir, ikisi de yazar ve onaylanır, nöbette kimse kalmaz; serializable seviyesi işlemlerden birini geri alarak bunu engeller">
  <defs>
    <marker id="bolum-ok" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#5D7789"/></marker>
    <marker id="bolum-ok-m" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#4F46E5"/></marker>
  </defs>
  <text x="320" y="24" text-anchor="middle" font-size="13" font-weight="700" fill="#1C3247" font-family="system-ui">Yazma eğriltmesi (write skew)</text>

  <rect x="230" y="50" width="180" height="110" rx="9" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
  <text x="320" y="72" text-anchor="middle" font-size="11" font-weight="700" fill="#186399" font-family="system-ui">Nöbet tablosu</text>
  <text x="250" y="100" text-anchor="start" font-size="10" fill="#1C3247" font-family="ui-monospace, monospace">Ayşe:</text>
  <text x="290" y="100" text-anchor="start" font-size="10" fill="#1C3247" font-family="ui-monospace, monospace">nöbette</text>
  <text x="250" y="124" text-anchor="start" font-size="10" fill="#1C3247" font-family="ui-monospace, monospace">Can:</text>
  <text x="290" y="124" text-anchor="start" font-size="10" fill="#1C3247" font-family="ui-monospace, monospace">nöbette</text>

  <g id="bolum-adim-1">
    <rect x="200" y="168" width="240" height="24" rx="12" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.5"/>
    <text x="320" y="184" text-anchor="middle" font-size="10" font-weight="700" fill="#A86300" font-family="system-ui">Kural: her an en az 1 doktor nöbette</text>
  </g>

  <g id="bolum-adim-2">
    <text x="320" y="43" text-anchor="middle" font-size="9.5" font-style="italic" fill="#5D7789" font-family="system-ui">aynı anda</text>
    <rect x="20" y="50" width="170" height="122" rx="9" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.5"/>
    <text x="105" y="70" text-anchor="middle" font-size="10.5" font-weight="700" fill="#4F46E5" font-family="system-ui">İşlem A: Ayşe</text>
    <text x="105" y="86" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">nöbetten çık</text>
    <text x="105" y="104" text-anchor="middle" font-size="9" font-style="italic" fill="#5D7789" font-family="system-ui">fotoğraf: 2 doktor</text>
    <rect x="450" y="50" width="170" height="122" rx="9" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.5"/>
    <text x="535" y="70" text-anchor="middle" font-size="10.5" font-weight="700" fill="#4F46E5" font-family="system-ui">İşlem B: Can</text>
    <text x="535" y="86" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">nöbetten çık</text>
    <text x="535" y="104" text-anchor="middle" font-size="9" font-style="italic" fill="#5D7789" font-family="system-ui">fotoğraf: 2 doktor</text>
  </g>

  <g id="bolum-adim-3">
    <line x1="228" y1="100" x2="194" y2="100" stroke="#5D7789" stroke-width="1.4" stroke-dasharray="4 3" marker-end="url(#bolum-ok)"/>
    <text x="105" y="124" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">benden başka Can var</text>
    <text x="105" y="142" text-anchor="middle" font-size="10" font-weight="700" fill="#25804C" font-family="system-ui">izin verildi ✓</text>
  </g>

  <g id="bolum-adim-4">
    <line x1="412" y1="124" x2="446" y2="124" stroke="#5D7789" stroke-width="1.4" stroke-dasharray="4 3" marker-end="url(#bolum-ok)"/>
    <text x="535" y="124" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">benden başka Ayşe var</text>
    <text x="535" y="142" text-anchor="middle" font-size="10" font-weight="700" fill="#25804C" font-family="system-ui">izin verildi ✓</text>
  </g>

  <g id="bolum-adim-5">
    <line x1="192" y1="156" x2="226" y2="140" stroke="#4F46E5" stroke-width="1.6" marker-end="url(#bolum-ok-m)"/>
    <line x1="448" y1="156" x2="414" y2="140" stroke="#4F46E5" stroke-width="1.6" marker-end="url(#bolum-ok-m)"/>
    <text x="105" y="162" text-anchor="middle" font-size="9" fill="#4F46E5" font-family="system-ui">yaz, onayla (commit)</text>
    <text x="535" y="162" text-anchor="middle" font-size="9" fill="#4F46E5" font-family="system-ui">yaz, onayla (commit)</text>
    <line x1="288" y1="96.5" x2="334" y2="96.5" stroke="#BE4433" stroke-width="1.5"/>
    <line x1="288" y1="120.5" x2="334" y2="120.5" stroke="#BE4433" stroke-width="1.5"/>
    <text x="342" y="100" text-anchor="start" font-size="10" font-weight="700" fill="#BE4433" font-family="ui-monospace, monospace">çıktı</text>
    <text x="342" y="124" text-anchor="start" font-size="10" font-weight="700" fill="#BE4433" font-family="ui-monospace, monospace">çıktı</text>
  </g>

  <g id="bolum-adim-6">
    <rect x="200" y="202" width="240" height="40" rx="8" fill="#FBE9E6" stroke="#BE4433" stroke-width="1.5"/>
    <text x="320" y="219" text-anchor="middle" font-size="10.5" font-weight="700" fill="#BE4433" font-family="system-ui">Nöbette kimse kalmadı</text>
    <text x="320" y="234" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">her işlem tek başına doğruydu</text>
  </g>

  <g id="bolum-adim-7">
    <rect x="20" y="254" width="600" height="42" rx="8" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
    <text x="320" y="271" text-anchor="middle" font-size="10" font-weight="700" fill="#25804C" font-family="system-ui">Serializable: sonuç, işlemler sırayla çalışmış gibi olur</text>
    <text x="320" y="287" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">İşlemlerden biri geri alınır; yeniden çalışınca "benden başka kimse yok" görür, izin çıkmaz</text>
  </g>
</svg>
---
1. **Kural ve başlangıç:** Hastanede kural şu: her an en az bir doktor nöbette olmalı. Şu an Ayşe ile Can nöbette.
2. **İki işlem aynı anda başlar:** Ayşe ve Can aynı anda "nöbetten çık" düğmesine basar. Snapshot izolasyonunda her işlem tabloyu sabit bir fotoğraf gibi görür: iki doktor nöbette.
3. **Ayşe'nin işlemi kuralı denetler:** "Benden başka Can var" der ve izin verir. Tek başına bakınca bu doğru bir karardır.
4. **Can'ın işlemi de denetler:** Kendi fotoğrafında Ayşe hâlâ nöbettedir, çünkü işlem Ayşe'nin henüz onaylanmamış değişikliğini görmez. "Benden başka Ayşe var" der ve izin verir.
5. **İkisi de yazar ve onaylanır (commit):** Ayşe'nin işlemi kendi satırını, Can'ın işlemi kendi satırını "çıktı" yapar. İki işlem de başarıyla biter.
6. **Kural bozuldu:** Nöbette kimse kalmadı. Her işlem tek başına kurala uydu, ikisi birlikte bozdu. Buna yazma eğriltmesi (write skew) denir ve snapshot izolasyonu bunu engellemez.
7. **Engelleyen seviye serializable:** Bu seviyede sonuç, işlemler sırayla çalışmış gibi olmalıdır. İkinci işlem birinciden sonra çalışsaydı "benden başka kimse yok" görürdü; veritabanı bu yüzden işlemlerden birini geri alır ve ikinci izin çıkmaz.
```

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
