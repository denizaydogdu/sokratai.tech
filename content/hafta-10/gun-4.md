---
hafta: 10
gun: 4
baslik: "Technology Radar: teknoloji kararlarını sosyalleştirme"
---

## Ders

### Bugün ne öğreneceksin?
Bugüne kadar tek tek kararları konuştuk. Peki "biz bu ekipte hangi teknolojileri kullanıyoruz?" sorusuna kim cevap verecek? Bugün Technology Radar'ı (Teknoloji Radarı) öğreneceksin: merkezî bir onaycı olmadan ekibi aynı hizada tutan basit bir araç. Günün sonunda kendi ekibinin radarını çizebilecek durumda olacaksın.

### Temel kavramlar
- **Technology Radar:** ThoughtWorks kökenli, kullanılan ve düşünülen teknolojileri dört halkaya (ring) yerleştiren tek sayfalık bir görsel. Harmel-Law bunu merkeziyetsiz yönetişimde (governance) kullanır.
- **Halka (ring):** bir teknolojinin ekipteki **duruşu**. Dört tanedir:
  - **Adopt (benimse):** güvenli, varsayılan seçim. Yeni işte bunu kullan.
  - **Trial (dene):** umut verici. Riski göze alınabilecek gerçek bir işte, sınırlı biçimde dene.
  - **Assess (araştır):** ilginç. Okuyup deneyerek öğren, ama henüz üretime koyma.
  - **Caution (dikkat; eski adıyla Hold, beklet):** **yeni yerde kullanma.** Thoughtworks bu halkanın adını Nisan 2026'daki 34. sayıda Hold'dan Caution'a çevirdi; eski radarlarda ve bu günün görevlerinde Hold adıyla geçer. Bu halka "yasak" ya da "hemen sök" demek değildir; mevcut kullanım devam edebilir, yenisi eklenmez.
- **Yönetişim (governance):** kararların nasıl verildiğini düzenleyen çerçeve. Radar, yönetişimi bir onay makamına değil, ortak bir tabloya bağlar.

Radarın gücü şuradan gelir: bir teknolojiyi tartışmak yerine **konumunu** tartışırsın. "Kafka iyi mi kötü mü" sonu gelmez bir sohbettir; "Kafka'yı Trial'dan Adopt'a alalım mı?" ise cevaplanabilir bir sorudur, çünkü hangi kanıtın gerektiğini herkes bilir.

Radar, Gün 1'deki Advice Process'in teknoloji seçimindeki karşılığıdır: merkezî bir "onaylayıcı" yoktur, ekip halkaları birlikte günceller, karar yine kullanacak kişinindir, ama artık ortak bir zemin üstünde verilir.

### Somut örnek (bu proje)
Bu projenin ADR'lerini okursan radarın zaten örtük olarak var olduğunu görürsün. Spring Boot + Spring AI (ADR-0001) ve sağlayıcı olarak OpenRouter (ADR-0004) fiilen **Adopt** halkasındadır: yeni iş bunların üstüne kurulur. Bellek-içi `SimpleVectorStore` (ADR-0005) tipik bir **Trial**'dır: bilinçli olarak küçük ölçek için seçilmiştir ve pgvector'a geçilirse yeni kaydın bu kaydın yerine geçeceği (supersede) baştan yazılmıştır. `docs/tech-debt-tracker.md` ise **Caution** (Hold) listesine biraz benzer: orada bilerek ertelenmiş kısayollar, ertelenme nedenleri ve riskleri yazılıdır; yeni kodda bu kalıpları çoğaltmamak gerekir. Bir de projenin bağlayıcı kuralı radarın disiplinini gösterir: yeni bağımlılık eklemeden önce ADR açılır. Yani bir şeyin halkasını değiştirmek, bir yazı yazmayı gerektirir.

### Sık yapılan hata
En yaygın hata radarı **onay listesine** çevirmektir: "Adopt'ta olmayanı kullanamazsın." O an merkezî mimara geri dönmüş olursun; radar bir duruş beyanıdır, izin belgesi değil. İkinci hata Caution'ı "yasak" sanmak. Caution yeni kullanımları durdurur, çalışan sistemi söktürmez. Üçüncüsü, radarı bir kez çizip unutmak; güncellenmeyen radar altı ay içinde yalan söylemeye başlar. Dördüncüsü, her şeyi Adopt'a doldurmak: her teknolojinin varsayılan olduğu bir listede hiçbir teknoloji varsayılan değildir.

### Görevlere geçmeden önce
Sekiz-on teknolojiyi yerleştirirken adil ol: bir-iki tanesi Caution'a düşmüyorsa muhtemelen dürüst davranmıyorsundur. Her yerleştirmeyi tek cümlelik gerekçeyle yaz, çünkü asıl değer halkada değil gerekçededir. İkinci görevde Hold (bugünkü adıyla Caution) ve Trial kararlarını yazarken şu iki soruyu cevapla: Caution için "bunu bir daha seçersem hangi bedeli ödeyeceğim?", Trial için "bu denemenin başarılı sayılması için ne görmem gerekir ve ne zaman karar vereceğim?" Tarihsiz bir Trial, Trial değil sadece bir umuttur.

## Görevler
- [ ] Ekibinin kullandığı 8-10 teknolojiyi 4 halkaya yerleştir
  > Adopt: Spring Boot, PostgreSQL, Flyway, Testcontainers (yeni iş bunların üstüne kurulur)
  > Trial: Resilience4j devre kesici, yalnız ödeme çağrısında
  > Assess: Redis önbellek, OpenTelemetry izleme (okuyup deniyoruz, üretimde yok)
  > Caution (Hold): JPA entity'lerinde Lombok @Data, elle çalıştırılan SQL betikleri (mevcut kalır, yenisi eklenmez)
- [ ] 1 'Hold' ve 1 'Trial' kararını gerekçesiyle yaz
  > Hold (Caution): elle çalıştırılan SQL betikleri; bedeli ortamlar arası şema sapması (drift)
  > Mevcut betikler kalır, yeni şema değişikliği yalnız Flyway migration'ı olarak girer
  > Trial: Resilience4j devre kesici, yalnız ödeme çağrısında
  > Başarı ölçütü: sağlayıcı yavaşladığında sipariş uçlarının p99'u bozulmuyor; karar tarihi 3 ay sonra
