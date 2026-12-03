---
hafta: 5
gun: 2
baslik: "Mimari karakteristikler (-ility'ler)"
---

## Ders

### Bugün ne öğreneceksin?
Bugün bir sistemin "ne yaptığı" ile "nasıl yaptığı"nı ayırmayı, iş biriminin cümlesinin arkasındaki **söylenmemiş** nitelikleri adlandırmayı ve her nitelik için bedelini açıkça ortaya koymayı öğreneceksin.

### Temel kavramlar
- **Fonksiyonel gereksinim (functional requirement):** Sistemin *ne yapacağı*. "Öğrenci quiz çözebilsin." Lokanta benzetmesiyle bunlar menüdeki yemeklerdir; yemeğin kaç dakikada ve ne sıcaklıkta geleceği ise bir sonraki maddedeki niteliklere girer.
- **Mimari nitelik / karakteristik (architecture characteristic):** Sistemin o işi *nasıl* yapacağı. "Quiz 200 milisaniyede açılsın", "veriler sızmasın", "yeni soru tipi eklemek yarım gün sürsün". Türkçede çoğu "-lik/-lık" ile biter, İngilizcede "-ility" ile. Bu yüzden kısaca **"-ility'ler"** denir.
- **Örtük (implicit) nitelik:** İş biriminin **söylemediği ama kastettiği** nitelik. Benzetmesi: müşteri terziye *"düğüne gideceğim"* der; "kumaş şu ağırlıkta olsun" demez. Ama *düğün* sözcüğü bu tür ayrıntıların hepsini ima eder. Terzinin işi, cümlenin arkasındaki gerçek gereksinimi çıkarmaktır.
- **Öncelik ve çatışma:** Nitelikler bir liste değil, bir **sıralamadır**. Hepsini aynı anda en üste çıkaramazsın; birini yükseltmek çoğu zaman ötekini indirmek demektir (Gün 1: her şey bir takastır). Deneyimli mimar en fazla **üç** niteliği "birinci sınıf" ilan eder.

Senin işin üç adımlıdır: **iş cümlesini duy → arkasındaki niteliği adlandır → bedelini söyle.**

### Somut örnek
Aynı üründen dört cümle, dört farklı örtük nitelik:

| İş biriminin cümlesi | Örtük nitelik | Bedeli (feda edilen) |
|---|---|---|
| "Kampanya günü trafik **10x** olur" | **elasticity** (esneklik: ani yüke otomatik uyum) + **availability** (kullanılabilirlik) | **basitlik** ve **maliyet**: tek sunuculu kurulum yetmez; ölçeklenen, dolayısıyla daha karmaşık ve pahalı bir yapı gerekir |
| "Rakip bu özelliği çıkarmadan yetişmeliyiz" | **deployability** (dağıtılabilirlik) + **maintainability** (bakım kolaylığı) | **performans** ve **cilalı tasarım**: hızlı çıkmak için bazı optimizasyonlardan vazgeçilir |
| "Müşteri verisi asla sızmasın" | **security** (güvenlik) | **performans** (şifreleme maliyeti) + **kullanım kolaylığı** (ek doğrulama adımları) |
| "Sistem çökerse hangi işlem kaybolduğunu bilmeliyiz" | **auditability** (denetlenebilirlik) + **recoverability** (kurtarılabilirlik) | **performans** ve **depolama maliyeti** (her işlem kayda geçer) |

- **Dikkat:** Hiçbir cümlede niteliğin **adı geçmiyor**. İş birimi "elasticity istiyorum" demez; **"kampanya günü"** der. Adı sen koyacaksın.
- **Sonuç:** Niteliği adlandırdığın an **bedelini de açıkça söyleyebilirsin**: *"10x trafiği kaldıracaksak basit tek sunuculu kurulumdan vazgeçiyoruz; onayınız var mı?"* İşte bu cümle bir **mimarlık** cümlesidir.
- **Bu projeden:** AI Öğretmen'in birinci sınıf nitelikleri *basitlik*, *maintainability* ve *güvenlik*tir. Güvenlik somut kurallarla korunur: yerel modda uygulama yalnız 127.0.0.1'e bağlanır (ADR-0007); canlı sitede (sokratai.tech) Docker konteynerinin içinde bütün ağ arayüzlerini (0.0.0.0) dinler, ama konteynerin portu sunucu makinesinde dışarıya açılmaz; dışarıdan yalnız Traefik üzerinden erişilir (Traefik: gelen istekleri TLS ile şifreli bağlantıda karşılayıp konteynere ileten sunucu; ADR-0018). Elasticity bilinçli olarak listenin dışındadır. Uygulama başlangıçta tek kişilik yerel bir araçtı; bugün herkese açık bir site olarak da çalışıyor. Yine de tek konteyner yeter: küçük bir eğitim sitesinin trafiğinde kampanya günü gibi ani sıçrama beklenmez, kötüye kullanımı da ölçekleme değil hız sınırları keser (ADR-0017). Hız sınırının bile bellekte tutulması ve uygulamanın tek çalışan kopyası (instance) için yazılması (`HizSiniri`), elasticity'nin feda edildiğinin koddaki izidir.

### Sık yapılan hata
- **Her niteliği "kritik" ilan etmek.** Sekiz niteliğin hepsi birinci sınıfsa hiçbiri birinci sınıf değildir; öncelik listesi ancak kısa olduğunda karar verdirir.
- **Ölçüsüz nitelik yazmak.** "Sistem hızlı olsun" bir gereksinim değildir. "Quiz sayfası 200 ms'de açılsın" gereksinimdir, çünkü sınanabilir.
- **Niteliği adlandırmadan tasarıma atlamak.** "Kuyruk ekleyelim" bir çözümdür; hangi niteliği koruduğunu söyleyemiyorsan hangi bedeli ödediğini de bilmiyorsundur.

### Görevlere geçmeden önce
Adlandırılmamış nitelik = **ölçülemeyen** nitelik = **korunamayan** nitelik. Hafta 4'ün ArchUnit dersinin kuralı burada da geçerli: bir kural ancak otomatik olarak sınanabiliyorsa ayakta kalır (Gün 4'te buna *fitness function* diyeceğiz). Bu yüzden ilk görevde seçtiğin üç nitelik için **nasıl ölçüleceğini** de bir cümleyle yaz. İkinci görevde çatışmayı ararken ipucu: *basitlik* neredeyse her nitelikle çatışır.

## Görevler
- [ ] Kendi ürünün için en kritik 3 karakteristiği seç ve gerekçele
  > Güvenlik (security): ödeme ve müşteri verisi taşıyor. Ölçüm: başkasının siparişine istek atan test 404 almalı.
  > Güvenilirlik (reliability): aynı sipariş iki kez ödenmemeli. Ölçüm: aynı isteği iki kez gönderen test tek ödeme görmeli.
  > Bakım kolaylığı (maintainability): ekip ve kodlama ajanı aynı kodda çalışıyor. Ölçüm: ArchUnit katman testi her derlemede yeşil.
  > Bilinçli olarak dışarıda: elasticity; kampanya günü yok, trafik gün içinde düzenli.
- [ ] Bu 3 nitelikten hangi ikisinin birbiriyle çatıştığını yaz
  > Güvenilirlik ile bakım kolaylığı çatışıyor.
  > Çift ödemeyi önlemek için idempotency anahtarı, yeniden deneme (retry) ve gece mutabakat işi ekledik; her biri yeni kod ve yeni hata yolu.
  > Seçimim: ödeme yolunda güvenilirlik önde; stok raporu gibi kenar işlerde basit kodu koruyoruz.
