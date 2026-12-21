---
hafta: 6
gun: 2
baslik: "Stil kataloğu: dağıtık stiller"
---

## Ders

### Bugün ne öğreneceksin?
Bugün kodun **tek parça olmaktan çıkıp ayrı ayrı çalışan süreçlere** bölündüğü stilleri tanıyacaksın: neyi kazandırdıklarını, karşılığında hangi bedeli ödettiklerini ve bölme kararının neden aynı zamanda bir **ekip** kararı olduğunu.

### Temel kavramlar
- **Dağıtık sistem (distributed system):** Parçaların ayrı süreçlerde, çoğu zaman ayrı makinelerde çalıştığı ve birbirine **ağ üzerinden** konuştuğu sistem. Kritik fark: monolitte iki modül arasındaki çağrı aynı süreçte kalır, yolda kaybolmaz; ağda çağrı **kaybolabilir, gecikebilir, iki kez gidebilir.**
- **Service-based (servis tabanlı):** Uygulama birkaç kaba parçaya (ör. 4–8 servis) bölünür ama genelde **veritabanı ortak kalır**. Mikroservisin faydasının bir kısmını, bedelinin küçük kısmıyla verir; en sık atlanan ara duraktır.
- **Microservices (mikroservis):** Her servis kendi verisiyle, kendi başına dağıtılan küçük birim. **Kazandırdığı:** bağımsız dağıtım, servis başına ölçek, hata izolasyonu, ekip özerkliği. **Ödettiği bedel:** ağ gecikmesi, dağıtık hata ayıklama, veri tutarlılığı (tek bir `commit` yok), izleme/log altyapısı, sürüm uyumu.
- **Event-driven (olay güdümlü):** Parçalar birbirini doğrudan çağırmaz; olan biteni **olay** olarak duyurur, ilgilenen dinler. Postane benzetmesi: gönderen, alıcının o an müsait olmasını beklemez. **Kazandırdığı:** gevşek bağlaşım ve yüksek iş hacmi (throughput). **Bedeli:** akışın izlenmesi zorlaşır ("bu kayıt neden değişti?" sorusunun cevabı artık tek bir yerde yazmaz) ve tutarlılık **eninde sonunda** sağlanır, anında değil (eventual consistency).
- **Space-based (alan tabanlı):** Veritabanını darboğaz olmaktan çıkarmak için veriyi bellekte kopyalayan, aşırı yük altındaki sistemlere özgü stil. Adını bilmen yeter.
- **Conway yasası (1967):** *Bir sistemin yapısı, onu üreten organizasyonun iletişim yapısına benzemeye eğilimlidir.* Üç ayrı ekip varsa sistem er geç üç parçaya ayrılır. Pratik sonucu: **ekip yapısını değiştirmeden yapılan bölme kâğıt üstünde kalır**. Tersi de doğrudur: ekipleri istediğin mimariye göre kurarsan mimari kendiliğinden oraya akar (buna "ters Conway manevrası" denir).

Hafta 5'in birinci yasası burada en net hâlini alır: mikroservis "modern olan" değil, **belirli kazanımlar karşılığında ciddi karmaşıklık satın aldığın** bir takastır (trade-off).

### Somut örnek (bu projeden)
AI Öğretmen'i mikroservise bölmeye kalksan ortaya çıkacak parçalar bellidir: müfredat servisi, ilerleme/hafıza servisi, LLM geçidi (`ai/`). Kâğıt üstünde temiz görünür. Şimdi faturaya bak:
- Bugün müfredat okuma bir **metot çağrısı**dır (mikrosaniye). Bölünmüş hâlde bir **HTTP çağrısı**dır (milisaniye) ve **başarısız olabilir**. Yani her çağrının yapıldığı yere yeniden deneme (retry), zaman aşımı ve hata yolu yazman gerekir.
- Bugün `./mvnw verify` tek komutla her şeyi sınar. Bölünmüş hâlde üç servisi ayağa kaldırmadan uçtan uca test edemezsin.
- Bugün ekip **bir kişi**. Conway yasasının cümlesi acımasızdır: tek kişilik bir iletişim yapısı, üç servisli bir mimariyi taşıyamaz. Üç servisi de aynı kişi dağıtır, izler ve tamir eder. Yani özerklik kazancı **sıfır**, işletme yükü **üç kat**.

Buna karşılık olay güdümlü yaklaşımın küçük bir dozu bu projede zaten mantıklıdır: "öğrenci bir görevi tamamladı" olayı, ilerleme kaydı ile bildirim/özet üretimini birbirinden ayırabilir. Stil satın almak zorunda değilsin; **fikri ödünç almak** da bir seçenektir.

### Deney: aynı sipariş, iki mimari
Adımları sırayla izleyerek iki sipariş akışını karşılaştır. Uygulamada "Sipariş ver" iki akışı birlikte açar; ödeme kesintisi ve yük artışı düğmeleriyle ilgili adıma geçebilirsin. Bunlar ölçülmüş süreler değil, mimari sınırları gösteren örnek senaryolardır.

```sahne
baslik: Sipariş akışı: monolit ile mikroservis hangi bedelleri getirir?
onek: mimarisiparis
---
<svg viewBox="0 0 640 410" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Aynı sipariş için solda tek uygulamalı monolit, sağda ayrı sipariş ve ödeme servisleri; arıza ve yük senaryolarının farklı etkileri">
  <defs><marker id="mimarisiparis-ok" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#5D7789"/></marker></defs>
  <rect x="8" y="8" width="304" height="394" rx="12" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.5"/>
  <rect x="328" y="8" width="304" height="394" rx="12" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
  <text x="160" y="34" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">Modüler monolit</text>
  <text x="480" y="34" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">Mikroservisler</text>
  <g id="mimarisiparis-adim-1">
    <rect x="30" y="56" width="102" height="40" rx="7" fill="#FFFFFF" stroke="#C77A17"/><text x="81" y="81" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">Sipariş</text>
    <rect x="188" y="56" width="102" height="40" rx="7" fill="#FFFFFF" stroke="#C77A17"/><text x="239" y="81" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">Ödeme</text>
    <text x="160" y="122" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">Tek dağıtım birimi, aynı süreç</text>
    <rect x="350" y="56" width="102" height="40" rx="7" fill="#FFFFFF" stroke="#186399"/><text x="401" y="81" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">Sipariş</text>
    <rect x="508" y="56" width="102" height="40" rx="7" fill="#FFFFFF" stroke="#186399"/><text x="559" y="81" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">Ödeme</text>
    <text x="480" y="122" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">Ayrı süreçler, ayrı dağıtım</text>
  </g>
  <g id="mimarisiparis-adim-2">
    <line x1="134" y1="76" x2="183" y2="76" stroke="#C77A17" stroke-width="3" marker-end="url(#mimarisiparis-ok)"/>
    <text x="160" y="151" text-anchor="middle" font-size="11" font-weight="700" fill="#1C3247" font-family="system-ui">Modül çağrısı: ağ sınırı yok</text>
  </g>
  <g id="mimarisiparis-adim-3">
    <line x1="454" y1="76" x2="503" y2="76" stroke="#186399" stroke-width="3" marker-end="url(#mimarisiparis-ok)"/>
    <text x="480" y="151" text-anchor="middle" font-size="11" font-weight="700" fill="#1C3247" font-family="system-ui">Servis çağrısı: ağ sınırı var</text>
  </g>
  <g id="mimarisiparis-adim-4">
    <text x="160" y="190" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">Ödeme modülü hata verirse</text>
    <text x="160" y="210" text-anchor="middle" font-size="10" fill="#C77A17" font-family="system-ui">işlem başarısız olabilir</text>
    <text x="480" y="190" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">Ödeme servisi yanıt vermezse</text>
    <text x="480" y="210" text-anchor="middle" font-size="10" fill="#186399" font-family="system-ui">zaman aşımı, belirsiz sonuç</text>
  </g>
  <g id="mimarisiparis-adim-5">
    <text x="160" y="259" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">Yük artarsa</text>
    <text x="160" y="279" text-anchor="middle" font-size="10" fill="#C77A17" font-family="system-ui">uygulama birlikte ölçeklenir</text>
    <text x="480" y="259" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">Yük artarsa</text>
    <text x="480" y="279" text-anchor="middle" font-size="10" fill="#186399" font-family="system-ui">ilgili servis bağımsız ölçeklenebilir</text>
  </g>
  <g id="mimarisiparis-adim-6">
    <rect x="64" y="318" width="512" height="66" rx="10" fill="#FFFFFF" stroke="#5D7789"/>
    <text x="320" y="348" text-anchor="middle" font-size="12" font-weight="700" fill="#1C3247" font-family="system-ui">Kazanç ve bedel, ekibin koşullarına göre değişir.</text>
    <text x="320" y="370" text-anchor="middle" font-size="11" fill="#5D7789" font-family="system-ui">Tek bir doğru mimari yok.</text>
  </g>
</svg>
---
1. **Başlangıç:** Sipariş ve ödeme iki mimaride de ayrı sorumluluklardır; monolitte aynı süreçte, mikroservislerde ayrı süreçlerde çalışırlar.
2. **Sipariş ver, monolit:** Sipariş modülü ödeme modülünü aynı süreç içinde çağırır. Bu iç çağrıda ağ sınırı yoktur; veritabanı erişimi yine ayrı bir maliyet olabilir.
3. **Sipariş ver, mikroservis:** Sipariş servisi ödeme servisini ağ üzerinden çağırır. Gecikme ve hata ihtimali vardır; bağımsız dağıtım da mümkündür.
4. **Ödeme kesintisi:** Monolitte ödeme hatası siparişi başarısız kılabilir. Mikroserviste sipariş ile ödeme arasındaki ağ çağrısı zaman aşımı verebilir; ödemenin gerçekleşip gerçekleşmediği belirsiz kalabilir. Dış ödeme sağlayıcısı iki mimaride de ayrı bir ağ sınırıdır ve aynı belirsizlik orada da yaşanabilir. Yeniden deneme ve uzlaştırma tasarımı gerekir.
5. **Yük artışı:** Monolitte uygulamayı birlikte ölçeklersin. Mikroservislerde yoğunlaşan servisi bağımsız ölçekleyebilirsin; bunun izleme ve işletme bedeli vardır.
6. **Karar:** Üç kişilik ekip ve düşük trafikte hangi mimariyi seçerdin, neden? Birden çok ekip bağımsız dağıtım istediğinde kararın değişir mi? Tek bir kazanan yoktur.
```

### Sık yapılan hata
- **Ölçek sorunu olmadan ölçek çözümü almak.** Mikroservisin çözdüğü asıl sorun teknik değil örgütseldir: çok ekibin birbirini beklemeden dağıtım yapması.
- **Dağıtık monolit üretmek.** Servisler ayrıldı ama hepsi aynı veritabanına yazıyor ve birlikte dağıtılıyorsa elinde monolitin bütün bağımlılıkları ve dağıtık sistemin bütün faturası kalır.
- **Ağı görünmez saymak.** "Nasılsa hızlı" varsayımı, ilk kesintiye kadar sürer.
- **Olay güdümlü mimariyi "asenkron yaptık" demekten ibaret sanmak.** İzleme (tracing) ve olay şeması disiplini yoksa hata ayıklama bir dedektiflik işine döner.

### Görevlere geçmeden önce
İkinci görev bilerek tersten kurulmuştur: "neden bölmeliyim" listesini herkes yazabilir; asıl olgunluk **kendi fikrini çürütebilmektir** (şeytanın avukatı). Beş maddeyi yazarken en az birini Conway yasasına, en az birini işletme yüküne (izleme, dağıtım, hata ayıklama), en az birini veri tutarlılığına dayandır. Sonunda şu soruya net bir cevabın olsun: *"Bölmeyi haklı çıkaracak olan koşul ne olurdu?"* Bu sorunun cevabı, gelecekte yazılacak ADR'nin tetikleyicisidir.

## Görevler
- [ ] Dağıtık stiller bölümünü oku
- [ ] 'Sistemimi neden mikroservise BÖLMEMELİYİM' başlıklı 5 maddelik savunma yaz (şeytanın avukatı egzersizi)
  > 1. Conway: ekip üç kişi; sipariş, ödeme ve stok servislerini aynı kişiler dağıtıp izler, özerklik kazancı yok.
  > 2. Veri tutarlılığı: sipariş kaydı ile stok düşümü bugün tek transaction'da; bölünürse tek commit kalmaz, telafi adımı gerekir.
  > 3. İşletme yükü: servis başına log, alarm ve dağıtık izleme (tracing) kurmak gerekir; hata ayıklama ağ üzerinden yapılır.
  > 4. Ağ: stok kontrolü bugün bir metot çağrısı; HTTP'ye dönünce zaman aşımı, yeniden deneme ve hata yolu yazmak gerekir.
  > 5. Ölçek sorunumuz yok. Bölmeyi haklı çıkaracak koşul: ayrı ekiplerin dağıtım için birbirini beklemeye başlaması.
