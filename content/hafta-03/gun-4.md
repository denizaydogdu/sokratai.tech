---
hafta: 3
gun: 4
baslik: "Öz denetimli inceleme döngüsü (kaynaktaki adıyla Ralph Wiggum döngüsü): ajandan ajana"
---

## Ders

### Bugün ne öğreneceksin?
Bugün ajanın işini **teslim etmeden önce denetlenmesini** sağlayan döngüyü kuracaksın. Amaç, hataları senin gözünle değil, **kriterlerle** yakalamak: ajan üretir, sonuç somut bir listeye karşı denetlenir, eksikler ajana geri bildirilir ve bu döngü kriterler karşılanana kadar sürer. Sen döngünün her turunda değil, yalnız sonunda varsın.

### Temel kavramlar
- **İnceleme döngüsü (review loop):** üret → denetle → düzelt → tekrar denetle sırasının, kriterler yeşile dönene kadar tekrarlanması.
- **Öz denetim (self-review):** ajanın kendi çıktısını denetlemesi. Yalnız **nesnel** bir listeye karşı yapılırsa işe yarar.
- **İnceleyici ajan (reviewer agent):** işi yapan ajandan **ayrı** çalışan, tek görevi denetlemek olan ikinci ajan. Başlıktaki "ajandan ajana" ifadesi bunu anlatır.
- **Nesnel kriter:** "iyi görünüyor" değil, tek tek işaretlenebilen madde: doğruluk, güvenlik, dış sözleşme, test kapsamı.
- **Aşırı mühendislik (over-engineering):** gerekmediği hâlde soyutlama, katman ve seçenek ekleyerek işi büyütmek.
- **Kapsam sınırı (scope boundary):** inceleyiciye "neyi rapor etmeyeceğini" söyleyen cümle.

Bu, Hafta 1 Gün 4'teki **"yapan ≠ yargılayan"** ilkesinin pratik hâlidir. Görünürde bir çelişki var: "işi yapan ajan kendi işini yargılamasın" demiştik, şimdi kendi işini denetlettiriyoruz. Aslında çelişki yok: orada yasaklanan, ajanın **kendi işini öznel olarak övmesiydi** ("bence çok iyi oldu"). Burada denetim **dışarıdan verilmiş nesnel kriterlere** (ya da ayrı bir ajana) karşı yapılıyor. Ölçüt ajanın kendi kanısı değil, listenin kendisi.

### Somut örnek
Bu projede döngünün nesnel ayağı hazır: `./mvnw verify` hem birim testleri hem `MimariTestleri`'ni çalıştırır. Yani "katman kuralı çiğnendi mi?" sorusunun cevabını **kimse yorumlamaz**, komut söyler. İnceleme döngüsü bunun üstüne kurulur:

- **Tur 1:** Ajan `yuzde` alanını ekler, `./mvnw verify` çalıştırır → ArchUnit kırmızı: `web/ProgramController` görev sayılarını okumak için doğrudan `repo/IlerlemeRepo`'ya erişmiş, oysa katman kuralı web'in repo'ya erişmesini yasaklar.
- **Tur 2:** Hesabı `service/IlerlemeService`'e taşır, tekrar çalıştırır → yeşil.
- **Tur 3:** Şimdi *makinenin göremediği* kısım gelir. Ayrı bir inceleyici ajana PR'ı verirsin ve şu listeye karşı denetletirsin: **doğruluk** (0 görevli günde sıfıra bölme var mı?), **güvenlik** (yanıtta sızan bilgi var mı?), **dış sözleşme** (var olan bir API alanı silinmiş veya adı değişmiş mi?), **test** (yeni davranışın testi var mı?).
- İnceleyicinin prompt'unda tek satırlık sınır bulunur: *"Yalnız doğruluğu, güvenliği veya gereksinimleri etkileyen bulguları işaretle. Stil ve tercih meselelerini raporlama."*

Aynı üç turu adım adım izle: hangi kararı makine, hangisini inceleyici ajan, hangisini sen veriyorsun?

```sahne
baslik: İnceleme döngüsü: kim, neyi, ne zaman denetler?
onek: inceleme
---
<svg viewBox="0 0 640 310" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="İnceleme döngüsü: ajan değişiklik yapar, verify kırmızı döner, ajan düzeltir ve verify yeşile döner, ayrı inceleyici ajan nesnel listeyle denetler, bulgu ajana döner, liste temiz olunca PR insana gelir">
  <defs>
    <marker id="inceleme-ok" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#4F46E5"/></marker>
    <marker id="inceleme-ok-k" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#BE4433"/></marker>
    <marker id="inceleme-ok-t" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#C77A17"/></marker>
    <marker id="inceleme-ok-y" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#25804C"/></marker>
  </defs>
  <text x="320" y="24" text-anchor="middle" font-size="13" font-weight="700" fill="#1C3247" font-family="system-ui">İnceleme döngüsü: kim, neyi denetler?</text>

  <rect x="20" y="120" width="140" height="56" rx="9" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.5"/>
  <text x="90" y="144" text-anchor="middle" font-size="11" font-weight="700" fill="#4F46E5" font-family="system-ui">Ajan</text>
  <text x="90" y="162" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">işi yapan</text>

  <rect x="250" y="44" width="150" height="56" rx="9" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
  <text x="325" y="68" text-anchor="middle" font-size="11" font-weight="700" fill="#186399" font-family="ui-monospace, monospace">./mvnw verify</text>
  <text x="325" y="86" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">test + ArchUnit</text>

  <g id="inceleme-adim-1">
    <path d="M90,118 L90,72 L246,72" fill="none" stroke="#4F46E5" stroke-width="1.6" marker-end="url(#inceleme-ok)"/>
    <text x="98" y="64" text-anchor="start" font-size="9.5" fill="#4F46E5" font-family="system-ui">değişiklik: yuzde alanı</text>
  </g>

  <g id="inceleme-adim-2">
    <rect x="410" y="44" width="118" height="26" rx="13" fill="#FBE9E6" stroke="#BE4433" stroke-width="1.5"/>
    <text x="469" y="61" text-anchor="middle" font-size="10" font-weight="700" fill="#BE4433" font-family="system-ui">KIRMIZI</text>
    <text x="469" y="86" text-anchor="middle" font-size="9" fill="#BE4433" font-family="system-ui">Tur 1: web → repo</text>
    <path d="M262,102 L262,140 L164,140" fill="none" stroke="#BE4433" stroke-width="1.6" marker-end="url(#inceleme-ok-k)"/>
    <text x="270" y="128" text-anchor="start" font-size="9.5" fill="#BE4433" font-family="system-ui">hata çıktısı</text>
  </g>

  <g id="inceleme-adim-3">
    <rect x="536" y="44" width="88" height="26" rx="13" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
    <text x="580" y="61" text-anchor="middle" font-size="10" font-weight="700" fill="#25804C" font-family="system-ui">YEŞİL</text>
    <text x="580" y="86" text-anchor="middle" font-size="9" fill="#25804C" font-family="system-ui">Tur 2: service'e taşındı</text>
  </g>

  <g id="inceleme-adim-4">
    <line x1="325" y1="102" x2="325" y2="226" stroke="#4F46E5" stroke-width="1.6" marker-end="url(#inceleme-ok)"/>
    <text x="333" y="170" text-anchor="start" font-size="9.5" fill="#4F46E5" font-family="system-ui">PR</text>
    <rect x="250" y="230" width="150" height="56" rx="9" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.5"/>
    <text x="325" y="254" text-anchor="middle" font-size="11" font-weight="700" fill="#A86300" font-family="system-ui">İnceleyici ajan</text>
    <text x="325" y="272" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">ayrı oturum, Tur 3</text>
  </g>

  <g id="inceleme-adim-5">
    <line x1="402" y1="258" x2="418" y2="258" stroke="#5D7789" stroke-width="1.4"/>
    <rect x="420" y="222" width="200" height="76" rx="8" fill="#FFFFFF" stroke="#5D7789" stroke-width="1.5" stroke-dasharray="5 4"/>
    <text x="432" y="241" text-anchor="start" font-size="10" fill="#1C3247" font-family="system-ui">✓ doğruluk   ✓ güvenlik</text>
    <text x="432" y="258" text-anchor="start" font-size="10" fill="#1C3247" font-family="system-ui">✓ dış sözleşme   ✓ test</text>
    <text x="432" y="284" text-anchor="start" font-size="9" font-style="italic" fill="#5D7789" font-family="system-ui">Stil ve tercih raporlanmaz.</text>
  </g>

  <g id="inceleme-adim-6">
    <path d="M248,258 L90,258 L90,180" fill="none" stroke="#C77A17" stroke-width="1.6" marker-end="url(#inceleme-ok-t)"/>
    <text x="100" y="250" text-anchor="start" font-size="9.5" fill="#A86300" font-family="system-ui">bulgu: sıfıra bölme</text>
  </g>

  <g id="inceleme-adim-7">
    <path d="M540,220 L540,192" fill="none" stroke="#25804C" stroke-width="1.6" marker-end="url(#inceleme-ok-y)"/>
    <text x="548" y="210" text-anchor="start" font-size="9" font-weight="700" fill="#25804C" font-family="system-ui">liste temiz</text>
    <rect x="480" y="130" width="140" height="58" rx="9" fill="#1C3247"/>
    <text x="550" y="154" text-anchor="middle" font-size="11" font-weight="700" fill="#FFFFFF" font-family="system-ui">Sen</text>
    <text x="550" y="172" text-anchor="middle" font-size="9.5" fill="#EAF1F7" font-family="system-ui">son kararı verirsin</text>
  </g>
</svg>
---
1. **Tur 1, üret:** Ajan `yuzde` alanını ekler ve `./mvnw verify` komutunu kendisi çalıştırır. Sen henüz devrede değilsin.
2. **Makine denetler:** Mimari test (ArchUnit) kırmızı döner: `web/ProgramController` doğrudan `repo/IlerlemeRepo`'ya erişmiş. Hata çıktısı ajana geri gider. Bu kararı kimse yorumlamaz, komut verir.
3. **Tur 2, düzelt:** Ajan hesabı `service/IlerlemeService`'e taşır, `verify` yeniden çalışır ve yeşil döner. Otomatik ölçülebilen kriterler burada kapanır.
4. **Tur 3, ayrı inceleyici:** PR, işi yapmayan ikinci bir ajana gider. Yapan ile yargılayan ayrı tutulur.
5. **Nesnel liste ve kapsam sınırı:** İnceleyici dört maddeye bakar: doğruluk, güvenlik, dış sözleşme, test. Prompt'taki tek satırlık sınır stil ve tercih bulgularını dışarıda tutar.
6. **Bulgu ajana döner:** Örneğin "0 görevli günde sıfıra bölme var" bulgusu ajana gider. Ajan düzeltir, liste yeniden işaretlenir. Döngü bütün maddeler karşılanana kadar sürer.
7. **Sen yalnız sonda varsın:** Liste temiz olunca PR sana gelir. Senin işin her turu izlemek değil, son kararı vermek.
```

Sonuç: otomatik ölçülebilen kriterleri `verify`, ölçülemeyenleri kontrol listesi yakalar. İkisi de senin dikkatine bağlı değildir.

### Sık yapılan hata
En sık hata, inceleyiciye **sınır koymamaktır**. "Bu kodda eksik ara" diye istenen bir ajan, bulunacak bir şey olmasa bile **her zaman** bir şey bulur. Rapor şişer: "burada bir arayüz olabilirdi", "bu değer yapılandırmadan gelmeli", "önbellek eklenebilir". İş sağlamdır ama artık üç günlük yeni işin vardır; buna aşırı mühendislik denir. İkinci hata, denetimi **öznel** bırakmaktır: "kod kalitesini değerlendir" gibi bir istek, ölçülemediği için her turda farklı cevap üretir ve döngü hiç kapanmaz.

### Görevlere geçmeden önce
Bugün gerçek bir PR üzerinde döngüyü kur. Önce kontrol listesini yaz (doğruluk, güvenlik, dış sözleşme, test), sonra ajana bu listeye karşı incelet. En son, inceleyici prompt'una kapsam sınırını ekle ve **aynı PR'ı** tekrar incelet: bulgu sayısının nasıl düştüğünü ve kalanların gerçekten önemli olduğunu kendi gözünle gör.

## Görevler
- [ ] Bir PR'da ajana kendi işini bir inceleme kontrol listesine (doğruluk, güvenlik, dış sözleşme, test) karşı incelet
  > Doğruluk: aynı iptal isteği iki kez gelirse stok iki kez iade ediliyor. Bulgu.
  > Güvenlik: iptal ucu, siparişin isteği yapan kullanıcıya ait olup olmadığını kontrol etmiyor. Bulgu.
  > Dış sözleşme: mevcut yanıt alanları korunmuş. Sorun yok.
  > Test: kargoya verilmiş siparişin iptal edilemediğini gösteren test yok. Bulgu.
- [ ] İnceleyici (reviewer) prompt'una 'sadece doğruluğu/gereksinimleri etkileyenler' sınırını ekle
  > Eklenen satır: "Yalnız doğruluğu, güvenliği veya gereksinimleri etkileyen bulguları işaretle. Stil ve tercih meselelerini raporlama."
  > Sınırsız inceleme: arayüz çıkar, önbellek ekle, isimlendirme gibi önerilerle uzun bir liste.
  > Aynı PR, sınırlı inceleme: yalnız çift iade, sahiplik kontrolü ve eksik test kaldı; üçü de gerçek sorun.
