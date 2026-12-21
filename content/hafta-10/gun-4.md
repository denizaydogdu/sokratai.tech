---
hafta: 10
gun: 4
baslik: "Technology Radar: teknoloji kararlarını sosyalleştirme"
---

## Ders

### Bugün ne öğreneceksin?
Bugüne kadar tek tek kararları konuştuk. Peki "biz bu ekipte hangi teknolojileri kullanıyoruz?" sorusuna kim cevap verecek? Bugün Technology Radar'ı (Teknoloji Radarı) öğreneceksin: merkezî bir onaycı olmadan ekibi aynı hizada tutan basit bir araç. Günün sonunda kendi ekibinin radarını çizebilecek durumda olacaksın.

### Temel kavramlar
- **Technology Radar:** Thoughtworks kökenli, kullanılan ve düşünülen teknolojileri dört halkaya (ring) yerleştiren tek sayfalık bir görsel. Harmel-Law bunu merkeziyetsiz yönetişimde (governance) kullanır.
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

Radarın dört halkasını ve karar akışını izle:

```sahne
baslik: Technology Radar: teknoloji kararları onaycı olmadan nasıl sosyalleşir?
onek: radar
---
<svg viewBox="0 0 640 542" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Technology Radar altı adımda: radar onay listesi değil duruş beyanıdır, merkezî onaycı yoktur; teknolojiler dört halkaya yerleşir: Adopt benimse, Trial sınırlı dene, Assess araştır, Caution yeni yerde kullanma; her yerleştirme tek cümlelik gerekçeyle yazılır; Trial tarih ve başarı ölçütüyle bağlanır; Caution halkasının bedeli yazılır; halkayı değiştirmek yazı ister ve yeni bağımlılık önce ADR açar" font-family="system-ui">
  <defs>
    <marker id="radar-ok" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#5D7789"/></marker>
  </defs>
  <text x="320" y="22" text-anchor="middle" font-size="12.5" font-weight="700" fill="#1C3247">Technology Radar: teknoloji kararları onaycı olmadan nasıl sosyalleşir?</text>
  <text x="320" y="40" text-anchor="middle" font-size="8.8" fill="#5D7789">"Kafka iyi mi kötü mü?" değil, "Kafka hangi halkada?" sorusunu tartış: cevaplanabilir soru.</text>

  <g id="radar-adim-1">
    <rect x="20" y="56" width="600" height="58" rx="9" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.5"/>
    <circle cx="42" cy="75" r="10" fill="#4F46E5"/>
    <text x="42" y="79" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">1</text>
    <text x="60" y="78" font-size="9.3" font-weight="700" fill="#1C3247">Radar bir onay listesi değildir</text>
    <text x="36" y="95" font-size="8.2" fill="#1C3247">bir duruş beyanıdır, izin belgesi değil; merkezî bir onaycı yoktur</text>
    <text x="36" y="109" font-size="8.2" fill="#5D7789">"Adopt'ta olmayanı kullanamazsın" dersen merkezî mimara dönmüş olursun</text>
  </g>

  <g id="radar-adim-2">
    <line x1="320" y1="114" x2="320" y2="126" stroke="#5D7789" stroke-width="1.6" marker-end="url(#radar-ok)"/>
    <rect x="20" y="128" width="600" height="108" rx="9" fill="#FFFFFF" stroke="#5D7789" stroke-width="1.5"/>
    <circle cx="42" cy="147" r="10" fill="#5D7789"/>
    <text x="42" y="151" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">2</text>
    <text x="60" y="150" font-size="9.3" font-weight="700" fill="#1C3247">Teknolojiyi dört halkadan birine koy</text>
    <text x="36" y="168" font-size="8.2" fill="#5D7789">halka, teknolojinin ekipteki duruşudur: "iyi mi kötü mü" değil, "hangi halkada" diye tartış</text>
    <rect x="40" y="178" width="133" height="44" rx="7" fill="#E9F4EE" stroke="#25804C" stroke-width="1.3"/>
    <text x="48" y="193" font-size="8.2" font-weight="700" fill="#1C3247">Adopt</text>
    <text x="48" y="206" font-size="7.2" fill="#1C3247">benimse: güvenli</text>
    <text x="48" y="218" font-size="7.2" fill="#5D7789">varsayılan seçim</text>
    <rect x="181" y="178" width="133" height="44" rx="7" fill="#EAF1F7" stroke="#186399" stroke-width="1.3"/>
    <text x="189" y="193" font-size="8.2" font-weight="700" fill="#1C3247">Trial</text>
    <text x="189" y="206" font-size="7.2" fill="#1C3247">dene: gerçek işte</text>
    <text x="189" y="218" font-size="7.2" fill="#5D7789">sınırlı dene</text>
    <rect x="322" y="178" width="133" height="44" rx="7" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.3"/>
    <text x="330" y="193" font-size="8.2" font-weight="700" fill="#1C3247">Assess</text>
    <text x="330" y="206" font-size="7.2" fill="#1C3247">araştır: oku, dene</text>
    <text x="330" y="218" font-size="7.2" fill="#5D7789">üretime koyma</text>
    <rect x="463" y="178" width="137" height="44" rx="7" fill="#FBEDEA" stroke="#BE4433" stroke-width="1.3"/>
    <text x="471" y="193" font-size="8.2" font-weight="700" fill="#1C3247">Caution (Hold)</text>
    <text x="471" y="206" font-size="7.2" fill="#1C3247">yeni yerde kullanma;</text>
    <text x="471" y="218" font-size="7.2" fill="#5D7789">mevcut kullanım sürer</text>
  </g>

  <g id="radar-adim-3">
    <line x1="320" y1="236" x2="320" y2="248" stroke="#5D7789" stroke-width="1.6" marker-end="url(#radar-ok)"/>
    <rect x="20" y="250" width="600" height="58" rx="9" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.5"/>
    <circle cx="42" cy="269" r="10" fill="#C77A17"/>
    <text x="42" y="273" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">3</text>
    <text x="60" y="272" font-size="9.3" font-weight="700" fill="#1C3247">Her halkayı tek cümlelik gerekçeyle yaz</text>
    <text x="36" y="289" font-size="8.2" fill="#1C3247">asıl değer halkada değil gerekçededir; 8-10 teknolojiyi yerleştir</text>
    <text x="36" y="303" font-size="8.2" fill="#5D7789">bir-iki teknoloji Caution'a düşmüyorsa muhtemelen dürüst davranmıyorsundur</text>
  </g>

  <g id="radar-adim-4">
    <line x1="320" y1="308" x2="320" y2="320" stroke="#5D7789" stroke-width="1.6" marker-end="url(#radar-ok)"/>
    <rect x="20" y="322" width="600" height="58" rx="9" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
    <circle cx="42" cy="341" r="10" fill="#186399"/>
    <text x="42" y="345" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">4</text>
    <text x="60" y="344" font-size="9.3" font-weight="700" fill="#1C3247">Trial'ı tarih ve başarı ölçütüyle bağla</text>
    <text x="36" y="361" font-size="8.2" fill="#1C3247">"başarılı sayılırsa ne görürüm, ne zaman karar veririm?"</text>
    <text x="36" y="375" font-size="8.2" fill="#5D7789">Resilience4j yalnız ödeme çağrısında; p99 bozulmuyor; karar tarihi 3 ay sonra</text>
  </g>

  <g id="radar-adim-5">
    <line x1="320" y1="380" x2="320" y2="392" stroke="#5D7789" stroke-width="1.6" marker-end="url(#radar-ok)"/>
    <rect x="20" y="394" width="600" height="58" rx="9" fill="#FBEDEA" stroke="#BE4433" stroke-width="1.5"/>
    <circle cx="42" cy="413" r="10" fill="#BE4433"/>
    <text x="42" y="417" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">5</text>
    <text x="60" y="416" font-size="9.3" font-weight="700" fill="#1C3247">Caution'ın bedelini yaz</text>
    <text x="36" y="433" font-size="8.2" fill="#1C3247">"bunu bir daha seçersem hangi bedeli ödeyeceğim?"</text>
    <text x="36" y="447" font-size="8.2" fill="#5D7789">elle SQL betikleri → şema sapması (drift); yenisi yalnız Flyway migration'ı</text>
  </g>

  <g id="radar-adim-6">
    <line x1="320" y1="452" x2="320" y2="464" stroke="#5D7789" stroke-width="1.6" marker-end="url(#radar-ok)"/>
    <rect x="20" y="466" width="600" height="58" rx="9" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
    <circle cx="42" cy="485" r="10" fill="#25804C"/>
    <text x="42" y="489" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">6</text>
    <text x="60" y="488" font-size="9.3" font-weight="700" fill="#1C3247">Halkayı değiştirmek yazı ister</text>
    <text x="36" y="505" font-size="8.2" fill="#1C3247">yeni bağımlılık önce ADR açar; ekip halkaları birlikte günceller</text>
    <text x="36" y="519" font-size="8.2" fill="#5D7789">güncellenmeyen radar altı ay içinde yalan söylemeye başlar</text>
  </g>
</svg>
---
1. **Radar bir onay listesi değildir:** Radar bir duruş beyanıdır, izin belgesi değil; merkezî onaycı yoktur ve ekip halkaları birlikte günceller. "Adopt'ta olmayanı kullanamazsın" dersen merkezî mimara geri dönmüş olursun.
2. **Teknolojiyi dört halkadan birine koy:** Adopt (benimse: güvenli varsayılan), Trial (dene: gerçek işte sınırlı), Assess (araştır: oku, dene, üretime koyma) ve Caution/Hold (yeni yerde kullanma; mevcut kullanım sürer).
3. **Her halkayı tek cümlelik gerekçeyle yaz:** Asıl değer halkada değil gerekçededir; 8-10 teknolojiyi yerleştir. Bir-iki tanesi Caution'a düşmüyorsa muhtemelen dürüst davranmıyorsundur.
4. **Trial'ı tarih ve başarı ölçütüyle bağla:** "Bu deneme başarılı sayılırsa ne görürüm ve ne zaman karar veririm?" Tarihsiz bir Trial umuttur; örneğin Resilience4j yalnız ödeme çağrısında denenir, p99 bozulmazsa 3 ay sonra karar verilir.
5. **Caution'ın bedelini yaz:** "Bunu bir daha seçersem hangi bedeli ödeyeceğim?" Elle çalıştırılan SQL betikleri ortamlar arası şema sapmasına (drift) yol açar; mevcut betikler kalır, yeni şema değişikliği yalnız Flyway migration'ı olarak girer.
6. **Halkayı değiştirmek yazı ister:** Yeni bağımlılık eklemeden önce ADR açılır; halkalar ekip tarafından birlikte güncellenir. Güncellenmeyen radar altı ay içinde yalan söylemeye başlar.
```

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
