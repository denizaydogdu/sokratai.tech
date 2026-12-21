---
hafta: 2
gun: 3
baslik: "ADR yazmayı öğren"
---

## Ders

### Bugün ne öğreneceksin?
Bugün dün açtığın `docs/adr/` klasörünü dolduracak biçimi öğreneceksin: **ADR**. Amaç, kararın kendisini değil, kararın **gerekçesini** kalıcı kılmak. Kod "ne yaptığımızı" söyler; ADR "neden başka türlü yapmadığımızı" söyler. Bu bilgi başka hiçbir yerde bulunmaz.

### Temel kavramlar
- **ADR (Architecture Decision Record / Mimari Karar Kaydı):** tek bir kararı belgeleyen, numaralı, kısa markdown dosyası. **Michael Nygard**'ın önerdiği biçim fiilî standarttır.
- **Klasik dört bölüm:** **Durum (Status):** Proposed / Accepted / Superseded / Rejected (önerildi / kabul edildi / yerini yenisi aldı / reddedildi). **Bağlam (Context):** kararı zorunlu kılan durum. **Karar (Decision):** ne yaptık. **Sonuçlar (Consequences):** artılar ve eksiler, ikisi birden.
- **Alternatifler (Considered Options):** elenen seçenekler ve eleme gerekçesi. Nygard'ın orijinalinde yoktur; MADR (Markdown ADR) gibi sonradan çıkan şablonların eklediği bir bölümdür. Bu programda tutulur, çünkü zamanla kaybolan asıl bilgi budur.
- **Yük taşıyan karar (load-bearing decision):** geri alınması pahalı olan ve üstüne başka kararlar binen karar. Yalnız bunlar ADR'yi hak eder.
- **Supersede etmek (yerine yenisini koymak):** eski kararı silmeden "bu artık geçersiz, yerine ADR-00XX geçti" diye işaretlemek.

### Somut örnek
`docs/adr/0004-openrouter-saglayici.md` dosyasını aç ve bölümleri say:
- **Durum:** Accepted (kabul edildi), 2026-07-03.
- **Bağlam:** Faz 2'ye kadar doğrudan Anthropic API hedefleniyordu; kullanıcı tek anahtarla çok sağlayıcı, kullanım paneli ve harcama limiti istedi.
- **Karar:** OpenAI uyumlu (OpenAI'ın API'siyle aynı istek biçimini kullanan) OpenRouter API'si kullanılır; `base-url` ve model kimlikleri yapılandırma özelliği olarak tanımlanır; model istemcisi yalnızca `ai/` paketinde kurulur.
- **Alternatifler:** doğrudan Anthropic API. Resmi yol buydu ve satıcıya özgü özelliklerin hepsi kullanılabilirdi; ama kullanıcı OpenRouter istedi. Kritik cümle şurada: *"Geri dönüş kolay: bu ADR'yi supersede et, starter'ı ve base-url'ü değiştir."* Yani ADR yalnız kararı değil, **kararı geri almanın maliyetini** de kaydetmiş.
- **Sonuçlar:** Artı: değişiklik yalnız `ai/` paketine ve config'e dokundu. Eksi: satıcıya özgü gelişmiş özellikler sınırlandı, araya bir sağlayıcı daha girdi.

Bu dosyanın değeri şurada: altı ay sonra biri (insan ya da ajan) `base-url` satırını görüp *"yanlışlıkla kalmış"* diye düzeltmeye kalkarsa, ADR onu durdurur. Fikir gerçekten değişirse de yapılacak iş bellidir. Dosyayı düzenlemezsin; sıradaki boş numarayla (diyelim `00XX-...`; `ls docs/adr/` son numarayı gösterir, bir sonrakini al) yeni bir ADR yazar, 0004'ün durumunu *"Superseded by ADR-00XX"* (yerini yeni ADR aldı) yaparsın.

### Sık yapılan hata
- **Kabul edilmiş ADR'yi güncellemek.** En yaygın hata. Fikir değişti diye Karar bölümünü yeniden yazarsan tarihçe yok olur: dosya artık "biz hep böyle düşünmüştük" der ve düşünce değişiminin sebebi kaybolur. Accepted bir ADR **dondurulmuştur**; üstüne yenisi yazılır.
- **Rejected ile Superseded'ı karıştırmak.** Rejected = hiç kabul edilmedi, öneri elendi. Superseded = kabul edildi, uygulandı, sonradan aşıldı. İki farklı hikâye, iki farklı ders.
- **Her şeye ADR yazmak.** Değişken adı, girinti tercihi, sprint sırası ADR değildir. Gürültüden ibaret otuz ADR'nin arasında üç gerçek karar görünmez olur.
- **Sonuçlar bölümüne yalnız artıları yazmak.** Eksiyi yazmayan ADR bir pazarlama metnidir; onu okuyan ajan da riski göremez, dolayısıyla riski yönetemez.

### Görevlere geçmeden önce
Aşağıdaki iki görev ADR'yi alışkanlığa çevirir. İlki kasıtlı olarak **geriye dönüktür**: zaten verilmiş bir kararı yazmak, biçimi öğrenmenin en ucuz yoludur, çünkü sonucu zaten biliyorsun; tek işin, gerekçeyi unutulmadan önce kayda geçirmek. İkincisi bağı ters yönde kurar: koddan ADR'ye yorum bırakırsan, kararı okumadan kodu değiştirmek zorlaşır.

ADR yazarken ve dondururken sırayı izle:

```sahne
baslik: Bir ADR nasıl yazılır ve kabul edildikten sonra nasıl dondurulur?
onek: adryaz
---
<svg viewBox="0 0 640 538" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="ADR yazma ve dondurma altı adımda: kararın ADR'yi hak edip etmediğini sor, yalnız geri alınması pahalı karar ADR olur; docs/adr altındaki son numaraya bakıp sıradaki numarayla dosyayı aç; bağlamı yaz; kararı ve elenen alternatifleri yaz; sonuçları artı ve eksi olarak, geri alma maliyetiyle birlikte yaz; kabul edilen ADR'yi dondur, koddan yorumla bağla ve fikir değişince eskiyi düzenlemek yerine yeni ADR yazıp eskisini superseded işaretle" font-family="system-ui">
  <defs>
    <marker id="adryaz-ok" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#5D7789"/></marker>
  </defs>
  <text x="320" y="22" text-anchor="middle" font-size="12.5" font-weight="700" fill="#1C3247">Bir ADR nasıl yazılır ve kabul edildikten sonra nasıl dondurulur?</text>
  <text x="320" y="40" text-anchor="middle" font-size="8.8" fill="#5D7789">ADR kararı değil, kararın gerekçesini ve geri alma maliyetini kalıcı kılar.</text>

  <g id="adryaz-adim-1">
    <rect x="20" y="56" width="600" height="66" rx="9" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
    <circle cx="42" cy="77" r="10" fill="#186399"/>
    <text x="42" y="81" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">1</text>
    <text x="60" y="80" font-size="9.3" font-weight="700" fill="#1C3247">ADR'yi hak ediyor mu?</text>
    <text x="36" y="97" font-size="8.2" fill="#1C3247">yalnız geri alınması pahalı, üstüne başka kararlar binen karar ADR olur</text>
    <text x="36" y="112" font-size="8.2" fill="#5D7789">değişken adı, girinti tercihi, sprint sırası ADR değildir</text>
  </g>

  <g id="adryaz-adim-2">
    <line x1="320" y1="122" x2="320" y2="134" stroke="#5D7789" stroke-width="1.6" marker-end="url(#adryaz-ok)"/>
    <rect x="20" y="136" width="600" height="66" rx="9" fill="#FFFFFF" stroke="#5D7789" stroke-width="1.5"/>
    <circle cx="42" cy="157" r="10" fill="#5D7789"/>
    <text x="42" y="161" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">2</text>
    <text x="60" y="160" font-size="9.3" font-weight="700" fill="#1C3247">Numarayı al ve dosyayı aç</text>
    <text x="36" y="177" font-size="8.2" fill="#1C3247">ls docs/adr/ son numarayı gösterir; sıradaki boş numarayı kullan</text>
    <text x="36" y="192" font-size="8.2" fill="#5D7789">dosya adı: 0005-openrouter-saglayici.md gibi numara + kısa başlık</text>
  </g>

  <g id="adryaz-adim-3">
    <line x1="320" y1="202" x2="320" y2="214" stroke="#5D7789" stroke-width="1.6" marker-end="url(#adryaz-ok)"/>
    <rect x="20" y="216" width="600" height="66" rx="9" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.5"/>
    <circle cx="42" cy="237" r="10" fill="#C77A17"/>
    <text x="42" y="241" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">3</text>
    <text x="60" y="240" font-size="9.3" font-weight="700" fill="#1C3247">Bağlamı yaz</text>
    <text x="36" y="257" font-size="8.2" fill="#1C3247">kararı zorunlu kılan durum: o gün ne biliyorduk, hangi kısıt vardı?</text>
    <text x="36" y="272" font-size="8.2" fill="#5D7789">altı ay sonraki okuyucu bağlamı ancak bu bölümden öğrenir</text>
  </g>

  <g id="adryaz-adim-4">
    <line x1="320" y1="282" x2="320" y2="294" stroke="#5D7789" stroke-width="1.6" marker-end="url(#adryaz-ok)"/>
    <rect x="20" y="296" width="600" height="66" rx="9" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.5"/>
    <circle cx="42" cy="317" r="10" fill="#4F46E5"/>
    <text x="42" y="321" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">4</text>
    <text x="60" y="320" font-size="9.3" font-weight="700" fill="#1C3247">Kararı ve alternatifleri yaz</text>
    <text x="36" y="337" font-size="8.2" fill="#1C3247">ne yaptık + hangi seçenekleri neden eledik</text>
    <text x="36" y="352" font-size="8.2" fill="#5D7789">alternatifler bölümü, zamanla kaybolan asıl bilgiyi tutar</text>
  </g>

  <g id="adryaz-adim-5">
    <line x1="320" y1="362" x2="320" y2="374" stroke="#5D7789" stroke-width="1.6" marker-end="url(#adryaz-ok)"/>
    <rect x="20" y="376" width="600" height="66" rx="9" fill="#FBEDEA" stroke="#BE4433" stroke-width="1.5"/>
    <circle cx="42" cy="397" r="10" fill="#BE4433"/>
    <text x="42" y="401" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">5</text>
    <text x="60" y="400" font-size="9.3" font-weight="700" fill="#1C3247">Sonuçları iki yönlü yaz</text>
    <text x="36" y="417" font-size="8.2" fill="#1C3247">artılar ve eksiler birlikte: eksisiz ADR bir pazarlama metnidir</text>
    <text x="36" y="432" font-size="8.2" fill="#5D7789">geri alma maliyetini de kaydet: geri dönüş kolay mı, ne değişir?</text>
  </g>

  <g id="adryaz-adim-6">
    <line x1="320" y1="442" x2="320" y2="454" stroke="#5D7789" stroke-width="1.6" marker-end="url(#adryaz-ok)"/>
    <rect x="20" y="456" width="600" height="66" rx="9" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
    <circle cx="42" cy="477" r="10" fill="#25804C"/>
    <text x="42" y="481" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">6</text>
    <text x="60" y="480" font-size="9.3" font-weight="700" fill="#1C3247">Dondur, bağla, supersede et</text>
    <text x="36" y="497" font-size="8.2" fill="#1C3247">Accepted ADR dondurulur; koda // bkz docs/adr/0001 yorum bağı koy</text>
    <text x="36" y="512" font-size="8.2" fill="#5D7789">fikir değişirse eskiyi düzenleme: yeni ADR yaz, eskisini Superseded işaretle</text>
  </g>
</svg>
---
1. **ADR'yi hak ediyor mu:** Yalnız geri alınması pahalı, üstüne başka kararlar binen karar ADR'yi hak eder. Değişken adı, girinti tercihi ya da sprint sırası ADR değildir; gürültü gerçek kararları görünmez kılar.
2. **Numarayı al ve dosyayı aç:** `ls docs/adr/` son numarayı gösterir; sıradaki boş numarayla (`0005-openrouter-saglayici.md` gibi) dosyayı aç.
3. **Bağlamı yaz:** Kararı zorunlu kılan durumu yaz: o gün ne biliyorduk, hangi kısıt vardı? Altı ay sonraki okuyucu bağlamı ancak buradan öğrenir.
4. **Kararı ve alternatifleri yaz:** Ne yaptığını ve hangi seçenekleri neden elediğini yaz. Alternatifler bölümü, zamanla kaybolan asıl bilgiyi tutar.
5. **Sonuçları iki yönlü yaz:** Artıları ve eksileri birlikte yaz; eksisiz ADR pazarlama metnidir. Kararı geri almanın maliyetini de kaydet: geri dönüş kolay mı, ne değişir?
6. **Dondur, bağla, supersede et:** `Accepted` ADR dondurulur; koda `// bkz docs/adr/0001` yorum bağı koy. Fikir değişirse eskiyi düzenleme: yeni numarayla ADR yaz, eskisinin durumunu `Superseded by ADR-00XX` yap.
```

## Görevler
- [ ] Kendi projende (ya da bildiğin bir projede) geçmişte alınmış 1 önemli kararı geriye dönük ADR-0001 olarak yaz
  > ADR-0001: Veritabanı olarak PostgreSQL · Durum: Accepted (kabul edildi)
  > Bağlam: sipariş, sipariş kalemleri ve stok birbirine bağlı; stok düşme ile sipariş kaydı aynı transaction'da tutarlı kalmalı.
  > Karar: PostgreSQL kullanılır; şema değişiklikleri sürümlenen migration dosyalarıyla yapılır.
  > Alternatifler: MongoDB elendi; veri ilişkisel, ekip de ilişkisel veritabanında deneyimli.
  > Sonuçlar: artı: güçlü tutarlılık, bilinen araçlar. Eksi: şema değişiklikleri planlama ister, yatay ölçekleme zor.
- [ ] Koddan ADR'ye yorum bağı ekle (// bkz docs/adr/0001)
  > SiparisService.siparisOlustur() üstüne: // bkz docs/adr/0001 (stok düşme ve sipariş kaydı tek transaction'da)
  > Amaç: @Transactional'ı "gereksiz" sanıp kaldırmak isteyen ajan, önce kararı okusun.
