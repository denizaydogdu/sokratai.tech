---
hafta: 9
gun: 4
baslik: "Mimarî mühürleme: ArchUnit ile hexagonal"
---

## Ders

### Bugün ne öğreneceksin?
Üç gündür bir sınır çizdin. Bugün o sınırın **kendi kendini savunmasını** sağlayacaksın. Çünkü yazılı kural unutulur, hatırlatılan kural kişiye bağlıdır; çalışan kural ise herkese (sana, yeni gelen arkadaşına ve kodu senin adına yazan ajana) aynı şekilde uygulanır. Günün sonunda "domain hiçbir adapter'a bağımlı olamaz" cümlesini bir teste dönüştürmüş olacaksın.

### Temel kavramlar
- **ArchUnit:** Java'da yazılmış, kodun kendi yapısını sınayan bir test kütüphanesi. Normal testler "bu fonksiyon doğru sonucu veriyor mu?" diye sorar; ArchUnit "bu paket şu paketi import ediyor mu?" diye sorar. İhlal varsa test kırmızı yanar, tıpkı bozuk bir hesaplama gibi.
- **Fitness function (uygunluk fonksiyonu):** mimari bir niteliği (bağımlılık yönü, döngüsüzlük, performans) sürekli ölçen otomatik kontrol. Belge değil, ölçüm.
- **Bloklayıcı (CI'da):** kural ihlal edilince birleştirmeyi (merge) gerçekten engelleyen kontrol. Uyarı verip geçen kontrol, kısa sürede görmezden gelinir.

Fikir basittir: Hafta 4'te öğrendiğin ArchUnit'i bu haftanın hexagonal kuralına bağlarsın. "Domain, adapter'ı import etmesin" cümlesi artık bir wiki maddesi değil, build'in geçme şartıdır.

### Somut örnek (bu proje)
`src/test/java/tr/velzon/aiogretmen/MimariTestleri.java` bunun canlı hâlidir; beş kural içerir. Hexagonal yapıyla doğrudan ilgili dördü şunlar (beşincisi `mcp_llmsiz`, MCP katmanının LLM çağırmamasını denetler):

- `katman_kurali`: `types → config → repo → ai → service → {web, mcp}` yönünü zorlar. `whereLayer("Web").mayNotBeAccessedByAnyLayer()` satırı, "web'i kimse çağıramaz" der; yani dış halka iç halka tarafından görülemez. Ayrıca `withOptionalLayers(false)` vardır: bir paket yeniden adlandırılırsa katman boşalır ve build **yine** kırmızı olur. Kitabın Bölüm 12'deki uyarısı budur: sessizce geçen bir fitness function işe yaramaz.
- `dongusuz`: paketler arası döngüsel bağımlılığı yasaklar; döngü, sınırın çoktan eridiğinin işaretidir.
- `claude_yalniz_ai_paketinden`: Spring AI/Anthropic tiplerinin `ai/` paketi dışında görünmesini yasaklar. Bu tam olarak bir **outgoing port mührüdür**: satıcı teknolojisi adapter'da kalır.
- `types_bagimsiz`: en içteki halkanın hiçbir üst katmanı tanımamasını garanti eder.

Dikkat et: kuralların Javadoc'unda `[Guidance: ...]` notları var. Test kırmızı yandığında ne yapılacağını da söylerler ("bağımlılığı ters çevir, kuralı gevşetme; gerçekten yeni katman gerekiyorsa önce ADR aç"). Kuralın yanına konan bu cümle, kuralı okuyan insanın ya da ajanın kolay yola sapmasını engeller.

### Sık yapılan hata
En yaygın hata, test kırmızı yanınca **kuralı gevşetmektir**: paketi istisna listesine eklemek, katmanı `optional` yapmak, testi `@Disabled` ile susturmak. Bu, yangın alarmını sökmeye benzer: alarm susar ama yangın sürer. Doğrusu, bağımlılığı tersine çevirmek ya da kodu doğru katmana taşımaktır. İkinci yaygın hata: kuralı yerel makinede çalıştırıp CI'da bloklayıcı yapmamak. O zaman kural yalnızca onu hatırlayanlar için vardır. Üçüncüsü: kuralı çok geç yazmak. Sınır baştan mühürlenmezse, birkaç yüz satır sonra ilk ihlali düzeltmek bile pahalı hâle gelir.

### Görevlere geçmeden önce
Kuralı yazarken en küçük hâliyle başla: tek bir yasak ("domain paketi adapter paketlerini import edemez"). Sonra onu **kasten kır**: domain'e bir `@RestController` import'u ekle, `./mvnw -Dtest=MimariTestleri test` komutunu çalıştır ve testin gerçekten kırmızı yandığını gör. Yanmıyorsa kuralın yanlış yazılmıştır ve seni boş yere rahatlatır. Kırmızıyı gördükten sonra import'u geri al, kuralı CI'da bloklayıcı hâle getir ve Javadoc'una tek cümlelik bir yönlendirme notu bırak.

Kuralı canlı bir sensöre dönüştüren altı adımı izle:

```sahne
baslik: Mimarî mühürleme: ArchUnit kuralı nasıl canlı bir sensöre dönüşür?
onek: muhur
---
<svg viewBox="0 0 640 430" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Hexagonal sınırda domain merkezde durur ve web, JPA, AI ile dış API adapter'ları dışarıdadır. Mühürleme protokolü altı adımdır: en küçük kural domain'in adapter'ları import etmemesidir; kural ArchUnit testine dökülür; domain'e kasten @RestController import'u eklenir; test çalıştırılıp kırmızı yandığı görülür; import geri alınır ve kural CI'da birleştirmeyi engelleyen bir kapıya çevrilir; kırmızı yandığında kural gevşetilmez, bağımlılık ters çevrilir ya da kod doğru katmana taşınır" font-family="system-ui">
  <defs>
    <marker id="muhur-ok" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#5D7789"/></marker>
    <marker id="muhur-ok-k" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#BE4433"/></marker>
  </defs>
  <text x="320" y="22" text-anchor="middle" font-size="12.5" font-weight="700" fill="#1C3247">Mimarî mühürleme: ArchUnit kuralı nasıl canlı bir sensöre dönüşür?</text>
  <text x="320" y="40" text-anchor="middle" font-size="8.8" fill="#5D7789">Kuralı yaz → kasten kır → kırmızıyı gör → geri al → CI'da bloklayıcı yap.</text>

  <text x="163" y="66" text-anchor="middle" font-size="9.5" font-weight="700" fill="#186399">Hexagonal sınır</text>
  <text x="470" y="66" text-anchor="middle" font-size="9.5" font-weight="700" fill="#4F46E5">Mühürleme protokolü</text>

  <rect x="20" y="100" width="82" height="32" rx="7" fill="#FFFFFF" stroke="#186399" stroke-width="1.4"/>
  <text x="61" y="115" text-anchor="middle" font-size="9" font-weight="700" fill="#1C3247">web</text>
  <text x="61" y="126" text-anchor="middle" font-size="7.4" fill="#5D7789">@RestController</text>
  <rect x="224" y="100" width="82" height="32" rx="7" fill="#FFFFFF" stroke="#186399" stroke-width="1.4"/>
  <text x="265" y="115" text-anchor="middle" font-size="9" font-weight="700" fill="#1C3247">JPA</text>
  <text x="265" y="126" text-anchor="middle" font-size="7.4" fill="#5D7789">adapter</text>

  <polygon points="163,135 215,165 215,225 163,255 111,225 111,165" fill="#EAF1F7" stroke="#186399" stroke-width="2"/>
  <text x="163" y="193" text-anchor="middle" font-size="12" font-weight="700" fill="#186399">domain</text>
  <text x="163" y="210" text-anchor="middle" font-size="8" fill="#5D7789">iş kuralları</text>

  <rect x="20" y="258" width="82" height="32" rx="7" fill="#FFFFFF" stroke="#186399" stroke-width="1.4"/>
  <text x="61" y="273" text-anchor="middle" font-size="9" font-weight="700" fill="#1C3247">AI</text>
  <text x="61" y="284" text-anchor="middle" font-size="7.4" fill="#5D7789">adapter</text>
  <rect x="224" y="258" width="82" height="32" rx="7" fill="#FFFFFF" stroke="#186399" stroke-width="1.4"/>
  <text x="265" y="273" text-anchor="middle" font-size="9" font-weight="700" fill="#1C3247">dış API</text>
  <text x="265" y="284" text-anchor="middle" font-size="7.4" fill="#5D7789">adapter</text>

  <g id="muhur-adim-1">
    <rect x="20" y="308" width="286" height="64" rx="9" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
    <circle cx="40" cy="325" r="10" fill="#186399"/>
    <text x="40" y="329" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">1</text>
    <text x="56" y="329" font-size="9.2" font-weight="700" fill="#1C3247">En küçük kuralı yaz</text>
    <text x="32" y="346" font-size="8.1" fill="#1C3247">domain, adapter paketlerini import edemez.</text>
    <text x="32" y="360" font-size="8.1" fill="#5D7789">izin verilen yön: adapter → domain</text>
  </g>

  <g id="muhur-adim-2">
    <rect x="320" y="78" width="300" height="58" rx="9" fill="#FFFFFF" stroke="#5D7789" stroke-width="1.5"/>
    <circle cx="340" cy="95" r="10" fill="#5D7789"/>
    <text x="340" y="99" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">2</text>
    <text x="356" y="99" font-size="9.2" font-weight="700" fill="#1C3247">Kuralı ArchUnit testine dök</text>
    <text x="334" y="115" font-size="8" fill="#1C3247">MimariTestleri: domain adapter'ları import etmesin</text>
    <text x="334" y="129" font-size="8" fill="#5D7789">Javadoc: "Kırmızıysa bağımlılığı ters çevir, gevşetme"</text>
  </g>

  <g id="muhur-adim-3">
    <line x1="470" y1="136" x2="470" y2="145" stroke="#5D7789" stroke-width="1.6" marker-end="url(#muhur-ok)"/>
    <line x1="126" y1="156" x2="104" y2="134" stroke="#BE4433" stroke-width="1.8" stroke-dasharray="4 3" marker-end="url(#muhur-ok-k)"/>
    <text x="62" y="176" text-anchor="middle" font-size="7.8" font-weight="700" fill="#BE4433">@RestController</text>
    <text x="62" y="188" text-anchor="middle" font-size="7.6" fill="#BE4433">kasten eklenir</text>
    <rect x="320" y="147" width="300" height="58" rx="9" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.5"/>
    <circle cx="340" cy="164" r="10" fill="#C77A17"/>
    <text x="340" y="168" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">3</text>
    <text x="356" y="168" font-size="9.2" font-weight="700" fill="#1C3247">Kasten kır: sınırı ihlal et</text>
    <text x="334" y="184" font-size="8" fill="#1C3247">domain'e @RestController import'u ekle</text>
    <text x="334" y="198" font-size="8" fill="#5D7789">kuralın gerçekten yandığını göreceksin</text>
  </g>

  <g id="muhur-adim-4">
    <line x1="470" y1="205" x2="470" y2="214" stroke="#5D7789" stroke-width="1.6" marker-end="url(#muhur-ok)"/>
    <rect x="320" y="216" width="300" height="58" rx="9" fill="#FBEDEA" stroke="#BE4433" stroke-width="1.5"/>
    <circle cx="340" cy="233" r="10" fill="#BE4433"/>
    <text x="340" y="237" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">4</text>
    <text x="356" y="237" font-size="9.2" font-weight="700" fill="#1C3247">Testi koştur, kırmızıyı gör</text>
    <text x="334" y="253" font-size="8" fill="#1C3247">./mvnw -Dtest=MimariTestleri test</text>
    <text x="334" y="267" font-size="8" fill="#5D7789">yanmıyorsa kural sahte güven verir</text>
  </g>

  <g id="muhur-adim-5">
    <line x1="470" y1="274" x2="470" y2="283" stroke="#5D7789" stroke-width="1.6" marker-end="url(#muhur-ok)"/>
    <rect x="320" y="285" width="300" height="58" rx="9" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
    <circle cx="340" cy="302" r="10" fill="#25804C"/>
    <text x="340" y="306" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">5</text>
    <text x="356" y="306" font-size="9.2" font-weight="700" fill="#1C3247">Geri al ve CI'da bloklayıcı yap</text>
    <text x="334" y="322" font-size="8" fill="#1C3247">import'u geri al: yeşil; her PR'da ./mvnw verify</text>
    <text x="334" y="336" font-size="8" fill="#5D7789">kırmızıda merge kapalı; @Disabled/istisna ayrı inceleme</text>
  </g>

  <g id="muhur-adim-6">
    <line x1="470" y1="343" x2="470" y2="352" stroke="#5D7789" stroke-width="1.6" marker-end="url(#muhur-ok)"/>
    <rect x="320" y="354" width="300" height="58" rx="9" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.5"/>
    <circle cx="340" cy="371" r="10" fill="#4F46E5"/>
    <text x="340" y="375" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">6</text>
    <text x="356" y="375" font-size="9.2" font-weight="700" fill="#1C3247">Kırmızı yanınca panzehir</text>
    <text x="334" y="391" font-size="8" fill="#1C3247">bağımlılığı ters çevir ya da kodu doğru katmana taşı</text>
    <text x="334" y="405" font-size="8" fill="#5D7789">istisna listesi, optional katman, @Disabled alarmı söker</text>
  </g>
</svg>
---
1. **En küçük kuralı yaz:** `domain` paketi adapter paketlerindeki hiçbir sınıfı import edemez; izin verilen yön adapter'dan domain'e doğrudur.
2. **ArchUnit testine dök:** `MimariTestleri` kuralı çalıştırılamayan bir belge değil, build'in ölçtüğü bir şarta çevirir. Javadoc'una "kırmızıysa bağımlılığı ters çevir, kuralı gevşetme" notunu bırak.
3. **Kasten kır:** `domain`'e bir `@RestController` import'u ekle. Amaç kuralı bozmak değil, gerçekten çalıştığını kanıtlamaktır.
4. **Kırmızıyı gör:** `./mvnw -Dtest=MimariTestleri test` komutunu çalıştır. Test yanmıyorsa kural yanlış yazılmıştır ve seni boş yere rahatlatır.
5. **Geri al ve bloklayıcı yap:** Import'u kaldır, yeşili doğrula; ardından kuralı CI'da merge'ü engelleyen bir kapıya çevir. `@Disabled` ya da istisna listesi ekleyen değişiklik ayrıca inceleme ister.
6. **Gevşetme, düzelt:** Kırmızı yandığında alarmı sökmek yerine bağımlılığı ters çevir ya da kodu doğru katmana taşı; kural ancak böyle canlı kalır.
```

## Görevler
- [ ] Hexagonal sınırları ArchUnit kuralına dök
  > Kural 1: siparis.domain paketi adapter paketlerindeki hiçbir sınıfa bağımlı olamaz
  > Kural 2: domain paketi org.springframework ve jakarta.persistence tiplerini import edemez
  > Kural 3: paketler arasında döngüsel bağımlılık yok
  > Kasten kırdım: domain'e @RestController import ettim, test kırmızı yandı, import'u geri aldım
  > Javadoc notu: "Kırmızıysa bağımlılığı ters çevir, kuralı gevşetme"
- [ ] CI'da bloklayıcı yap
  > ArchUnit testleri ./mvnw verify içinde koşuyor; CI işi her PR'da bu komutu çalıştırıyor
  > main dalında koruma: CI işi geçmeden merge düğmesi kapalı (zorunlu durum kontrolü)
  > Kontrol: kuralı bilerek ihlal eden bir deneme PR'ı açtım, merge engellendi
  > Testi @Disabled yapan ya da istisna listesi ekleyen değişiklik ayrıca inceleme ister
