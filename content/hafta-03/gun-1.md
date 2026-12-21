---
hafta: 3
gun: 1
baslik: "Task spec anatomisi"
---

## Ders

### Bugün ne öğreneceksin?
Bugün bir yapay zekâ ajanına iş verirken kullanılan **görev tarifini** (İngilizcesi: task spec) yazmayı öğreneceksin. Ajan, model ve kod tabanı aynı olsa bile, tarif iyiyse iş bir seferde biter; kötüyse günün düzeltmeyle geçer. Bu haftaki akışın (tarif → plan → yürütme → inceleme) ilk halkası budur.

### Temel kavramlar
- **Ajan (agent):** senin adına kod okuyan, kod yazan ve komut çalıştıran yapay zekâ programı. Claude Code bir ajandır.
- **Task spec (görev tarifi):** ajana verdiğin yazılı iş emri. Sohbette dağınık cümleler değil, dört başlık altında toplanmış bir metin.
- **Goal (hedef):** işin sonunda ortada ne olacağı. Yöntemi değil, **sonucu** yazarsın.
- **Context (bağlam):** ajanın dokunacağı yer: ilgili dosyalar, mevcut yapı, daha önce alınmış kararlar (`docs/adr/`).
- **Constraints (kısıtlar):** yalnız bu göreve ait yasaklar; "şuna dokunma" listesi.
- **Completion Criteria (bitiş kriteri):** "bitti"nin tanımı. **Mekanik** olmalı: çalıştırılabilen bir komut yeşil ya da kırmızı yanmalı.

Benzetme: bir ustaya iş veriyorsun. Kötü emir: *"şu duvarı bir düzelt."* İyi emir: *"Salon duvarını beyaza boya (**hedef**); altında eski yağlı boya var, astar gerekir (**bağlam**); parkeyi örtmeden başlama (**kısıt**); bitti demek = iki kat boya kurumuş ve leke kalmamış olması (**bitiş kriteri**)."* Usta da el de aynı, ama sonuç bambaşka.

Dört unsurun her biri farklı bir kazayı önler: hedef yoksa ajan **yanlış işi kusursuz** yapar; bağlam yoksa var olan kodu bulamaz ve **paralel bir kopyasını** yazar; kısıt yoksa hedefe ulaşırken mimariyi kırar; bitiş kriteri yoksa "bitti" demenin hakemi **sen** olursun; elle doğrulama ise ölçeklenmez.

### Somut örnek
Bu projeye uygun bir alıştırma görevi (depoda yapılmadı: ilerleme yüzdesi bugün yalnız hafta kartlarında görünür, gün kartlarında yok): *"Gün kartlarına ilerleme yüzdesi ekle."*

- **Hedef:** Hafta sayfasındaki her gün kartında tamamlanma oranı görünsün: `3/5 görev (%60)`.
- **Bağlam:** Görev işaretleri `GOREV_ILERLEME` tablosunda `types/GorevIlerlemeKaydi` olarak tutulur; okuma `repo/IlerlemeRepo`, iş kuralı `service/IlerlemeService` üzerinden yapılır. Bir günün toplam görev sayısı içerikten gelir (`types/Gun` kaydındaki `gorevler` listesi). Kartların HTML'i `static/app.js` içinde üretilir, veriyi `web/ProgramController` servis eder.
- **Kısıtlar:** Yüzde hesabı **service katmanında** yapılacak, çünkü `web/` doğrudan `repo/`'ya erişemez (AGENTS.md katman kuralı). Yeni bağımlılık yok. Mevcut API yanıtına alan **eklenir**, var olan alan silinmez. `content/` altındaki müfredat dosyalarına dokunulmaz.
- **Bitiş kriteri:** (1) `./mvnw verify` yeşil. (2) Yeni birim testi geçiyor: 0/5 → %0, 3/5 → %60, 5/5 → %100, hiç görevi olmayan günde sıfıra bölme yok. (3) `./mvnw -Dtest=MimariTestleri test` yeşil. (4) Hafta 3 sayfasındaki kartta `3/5 görev (%60)` yazıyor.

Bu tarifle ajan **kendi kendini denetler**: kodu yazar → `./mvnw verify` çalıştırır → ArchUnit "web repo'ya erişemez" diye hata verirse hesabı `IlerlemeService`'e taşır → tekrar çalıştırır → yeşil. Sen yalnızca sonucu onaylarsın.

### Bitiş kriterini keskinleştir: kabul kriterleri (Verilen / Olduğunda / O zaman)
Bitiş kriterinin en işe yarar biçimi **kabul kriterleridir** (acceptance criteria): her biri tek bir davranışı üç parçayla anlatır. Bu kalıp, Gherkin denen yazım biçiminden gelir; İngilizce anahtar kelimeleri **Given** (verilen: başlangıç durumu), **When** (olduğunda: tetikleyen eylem) ve **Then** (o zaman: beklenen sonuç) şeklindedir. Türkçe yazarken "Verilen / Olduğunda / O zaman" demen yeter. Not: Cucumber'ın (Gherkin dosyalarını test olarak çalıştıran araç) resmî Türkçe Gherkin anahtar kelimeleri (dosya başında `# language: tr`) "Diyelim ki / Eğer ki / O zaman" biçimindedir; bu derste "Verilen / Olduğunda / O zaman" çalıştırılacak bir Gherkin dosyası için değil, düz metin olarak kullanılır.

Neden işe yarar? "Düzgün çalışsın" cümlesini ajan kendi kafasına göre yorumlar. Verilen/Olduğunda/O zaman ise yoruma yer bırakmaz: başlangıç durumu kurulur, istek gönderilir, sonuç beklenenle karşılaştırılır. Her satır doğrudan bir teste dönüşür, test de makinenin "bitti" kararını verir. Ajan hangi durumları ele alması gerektiğini de bu satırlardan öğrenir: yazılmayan kenar durumu çoğu zaman kodda da yoktur.

Bu projeden örnek, `POST /api/gorev/durum` (görevi işaretleme ucu):

- **Verilen** isteğin gövdesinde `hafta` alanı yok, **olduğunda** istek gönderilir, **o zaman** yanıt `400` olur ve hiçbir kayıt yazılmaz.
- **Verilen** müfredatta olmayan bir görev (Hafta 3 Gün 1'de 9. görev), **olduğunda** istek gönderilir, **o zaman** yanıt `404` olur ve kayıt oluşmaz.
- **Verilen** görev zaten tamamlandı olarak işaretli, **olduğunda** aynı istek (`tamamlandi: true`) ikinci kez gönderilir, **o zaman** durum değişmez, yanıt yine `tamamlandi: true` olur. Yani tekrar denenen istek işareti geri almaz (idempotent: aynı isteği tekrarlamak sonucu değiştirmez).

Kuralı spec'e yaz: **her kabul kriteri bir teste dönüşür**; testi olmayan kriter henüz kriter değildir, dilektir. Bu depoda bu ucun 400 senaryoları `ProgramControllerTest`'te gerçekten böyle test edilir. Testin kriteri gerçekten yakalayıp yakalamadığını kaynaklardaki `test-kalitesi-ai-cagi` metni, hata kodlarının (400/404) sözleşmede önceden tanımlanmasını da `api-sozlesme-once` metni anlatır.

### Sık yapılan hata
- **Ölçülemez bitiş kriteri.** *"İlerleme yüzdesi düzgün görünsün, çalışsın."* Bu cümlede "düzgün"ü ölçen bir komut yok, hakem sensin. Doğrusu: *"`./mvnw verify` yeşil ve 3/5 senaryosunu doğrulayan yeni test geçiyor."* Hakem makine olunca, sen başında olmasan bile ajan haksız yere "bitti" diyemez; test kırmızıysa iş bitmemiştir.
- **Kalıcı kuralı prompt'a doldurmak.** *"Katman yönüne uy"* her görevde geçerlidir; yeri `AGENTS.md`'dir (Hafta 2). *"content/'e dokunma"* yalnız bu göreve aittir; yeri spec'tir. Kalıcı kuralları her prompt'a kopyalamak, kıt olan bağlamı israf eder.

### Görevlere geçmeden önce
Spec, Hafta 1'deki **Guide** fikrinin en somut hâlidir: iş başlamadan yönlendirir. Şimdi kendi şablonunu kur ve gerçek bir işte dene. Yazarken kendine tek soru sor: *"Bu tarifi hiç tanımadığım bir ajana versem, 'bitti' dediğinde ona inanabilir miyim?"* Cevabın dayanağı çalıştırılabilir bir komutsa, tarifin hazırdır.

Spec'ten ajanın kendi kendini denetlemesine giden döngüyü izle:

```sahne
baslik: Görev tarifi (task spec) ajana nasıl verilir ve ajan kendini nasıl denetler?
onek: taskspec
---
<svg viewBox="0 0 640 538" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Görev tarifi ve ajan döngüsü altı adımda: hedefi sonuç olarak yaz; bağlamda dokunulacak dosya ve ADR'leri ver; yalnız bu göreve ait kısıtları yaz; bitiş kriterini çalıştırılabilir komutla mekanikleştir; kabul kriterlerini Verilen Olduğunda O zaman biçiminde yaz; ajana ver, kod yazma, verify çalıştırma, kırmızıda düzeltme ve yeşilde durma döngüsünü makineye bırak" font-family="system-ui">
  <defs>
    <marker id="taskspec-ok" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#5D7789"/></marker>
  </defs>
  <text x="320" y="22" text-anchor="middle" font-size="12.5" font-weight="700" fill="#1C3247">Görev tarifi ajana nasıl verilir, ajan kendini nasıl denetler?</text>
  <text x="320" y="40" text-anchor="middle" font-size="8.8" fill="#5D7789">Dört unsur + kabul kriteri + test döngüsü: "bitti" kararını makine verir.</text>

  <g id="taskspec-adim-1">
    <rect x="20" y="56" width="600" height="66" rx="9" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
    <circle cx="42" cy="77" r="10" fill="#186399"/>
    <text x="42" y="81" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">1</text>
    <text x="60" y="80" font-size="9.3" font-weight="700" fill="#1C3247">Hedef: sonucu yaz, yöntemi değil</text>
    <text x="36" y="97" font-size="8.2" fill="#1C3247">işin sonunda ortada ne olacak: gün kartında 3/5 görev (%60)</text>
    <text x="36" y="112" font-size="8.2" fill="#5D7789">hedef yoksa ajan yanlış işi kusursuz yapar</text>
  </g>

  <g id="taskspec-adim-2">
    <line x1="320" y1="122" x2="320" y2="134" stroke="#5D7789" stroke-width="1.6" marker-end="url(#taskspec-ok)"/>
    <rect x="20" y="136" width="600" height="66" rx="9" fill="#FFFFFF" stroke="#5D7789" stroke-width="1.5"/>
    <circle cx="42" cy="157" r="10" fill="#5D7789"/>
    <text x="42" y="161" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">2</text>
    <text x="60" y="160" font-size="9.3" font-weight="700" fill="#1C3247">Bağlam: dokunulacak yerleri ver</text>
    <text x="36" y="177" font-size="8.2" fill="#1C3247">IlerlemeRepo, IlerlemeService, app.js ve ilgili ADR'ler</text>
    <text x="36" y="192" font-size="8.2" fill="#5D7789">bağlam yoksa ajan var olan kodun paralel kopyasını yazar</text>
  </g>

  <g id="taskspec-adim-3">
    <line x1="320" y1="202" x2="320" y2="214" stroke="#5D7789" stroke-width="1.6" marker-end="url(#taskspec-ok)"/>
    <rect x="20" y="216" width="600" height="66" rx="9" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.5"/>
    <circle cx="42" cy="237" r="10" fill="#C77A17"/>
    <text x="42" y="241" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">3</text>
    <text x="60" y="240" font-size="9.3" font-weight="700" fill="#1C3247">Kısıtlar: yalnız bu görevin yasakları</text>
    <text x="36" y="257" font-size="8.2" fill="#1C3247">yüzde service'te; yeni bağımlılık yok; content/ dosyalarına dokunma</text>
    <text x="36" y="272" font-size="8.2" fill="#5D7789">kalıcı kurallar AGENTS.md'de kalır, her spec'e kopyalanmaz</text>
  </g>

  <g id="taskspec-adim-4">
    <line x1="320" y1="282" x2="320" y2="294" stroke="#5D7789" stroke-width="1.6" marker-end="url(#taskspec-ok)"/>
    <rect x="20" y="296" width="600" height="66" rx="9" fill="#FBEDEA" stroke="#BE4433" stroke-width="1.5"/>
    <circle cx="42" cy="317" r="10" fill="#BE4433"/>
    <text x="42" y="321" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">4</text>
    <text x="60" y="320" font-size="9.3" font-weight="700" fill="#1C3247">Bitiş kriteri: çalıştırılabilir komut</text>
    <text x="36" y="337" font-size="8.2" fill="#1C3247">./mvnw verify yeşil; MimariTestleri yeşil; 3/5 senaryosunun testi geçiyor</text>
    <text x="36" y="352" font-size="8.2" fill="#5D7789">"düzgün çalışsın" değil: kriter yoksa "bitti" demenin hakemi sen olursun</text>
  </g>

  <g id="taskspec-adim-5">
    <line x1="320" y1="362" x2="320" y2="374" stroke="#5D7789" stroke-width="1.6" marker-end="url(#taskspec-ok)"/>
    <rect x="20" y="376" width="600" height="66" rx="9" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.5"/>
    <circle cx="42" cy="397" r="10" fill="#4F46E5"/>
    <text x="42" y="401" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">5</text>
    <text x="60" y="400" font-size="9.3" font-weight="700" fill="#1C3247">Kabul kriteri: Verilen / Olduğunda / O zaman</text>
    <text x="36" y="417" font-size="8.2" fill="#1C3247">her satır tek davranış: Verilen ... olduğunda ... o zaman ...</text>
    <text x="36" y="432" font-size="8.2" fill="#5D7789">her kabul kriteri bir teste dönüşür; testi olmayan kriter dilektir</text>
  </g>

  <g id="taskspec-adim-6">
    <line x1="320" y1="442" x2="320" y2="454" stroke="#5D7789" stroke-width="1.6" marker-end="url(#taskspec-ok)"/>
    <rect x="20" y="456" width="600" height="66" rx="9" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
    <circle cx="42" cy="477" r="10" fill="#25804C"/>
    <text x="42" y="481" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">6</text>
    <text x="60" y="480" font-size="9.3" font-weight="700" fill="#1C3247">Ajana ver, döngüyü makineye bırak</text>
    <text x="36" y="497" font-size="8.2" fill="#1C3247">kod yaz → ./mvnw verify → kırmızıysa düzelt → yeşil olunca dur</text>
    <text x="36" y="512" font-size="8.2" fill="#5D7789">sen yalnız sonucu onaylarsın; "bitti" kararını artık test söyler</text>
  </g>
</svg>
---
1. **Hedefi yaz:** İşin sonunda ortada ne olacağını yaz; yöntemi değil sonucu (örnek: gün kartında `3/5 görev (%60)`). Hedef yoksa ajan yanlış işi kusursuz yapar.
2. **Bağlamı topla:** Dokunulacak sınıfları, dosyaları ve ilgili ADR'leri ver: `IlerlemeRepo`, `IlerlemeService`, `app.js`, ADR-0001. Bağlam yoksa ajan var olan kodun paralel kopyasını yazar.
3. **Kısıtları yaz:** Yalnız bu göreve ait yasakları yaz: yüzde `service/` katmanında, yeni bağımlılık yok, `content/` dosyalarına dokunulmaz. Kalıcı kurallar `AGENTS.md`'de kalır, her spec'e kopyalanmaz.
4. **Bitiş kriterini mekanikleştir:** `./mvnw verify` yeşil, `MimariTestleri` yeşil ve 3/5 senaryosunun testi geçiyor. "Düzgün çalışsın" yerine çalıştırılabilir komut yaz; yoksa "bitti" demenin hakemi sen olursun.
5. **Kabul kriterlerini Verilen / Olduğunda / O zaman yaz:** Her satır tek bir davranışı anlatsın: Verilen ... olduğunda ... o zaman ... Her kabul kriteri bir teste dönüşür; testi olmayan kriter dilektir.
6. **Ajana ver, döngüyü izle:** Ajan kodu yazar → `./mvnw verify` çalıştırır → kırmızıysa hatayı düzeltir → yeşil olunca durur. Sen yalnız sonucu onaylarsın; "bitti" kararını makine verir.
```

## Görevler
- [ ] Spec çatısını (Goal/Context/Constraints/Completion) bir şablon dosyası olarak repoya koy, ekibine uyarla
  > Dosya: docs/spec-sablonu.md; dört başlık, her birinin altında tek satır yönerge
  > Hedef: işin sonunda ne olacak (yöntem değil, sonuç). Bağlam: dokunulacak sınıflar ve ilgili ADR.
  > Kısıtlar: yalnız bu göreve ait yasaklar; kalıcı kurallar AGENTS.md'de kalır.
  > Bitiş kriteri: çalıştırılabilir komut ve Verilen / Olduğunda / O zaman satırları.
  > Ekibe uyarlama: "Veritabanı şeması değişiyor mu?" sorusu eklendi.
- [ ] Gerçek bir görevi bu şablonla yaz
  > Hedef: stokta olmayan ürün içeren sipariş reddedilsin, stok ve ödeme hiç değişmesin.
  > Bağlam: SiparisService.siparisOlustur(), StokService; tek transaction kararı docs/adr/0001'de.
  > Kısıtlar: yeni bağımlılık yok; yanıttaki mevcut alanlar silinmez; ödeme çağrısı stok kontrolünden önce yapılmaz.
  > Kabul: Verilen ürünün stoğu 0, olduğunda POST /api/v1/siparisler gönderilir, o zaman 422 döner ve stok değişmez.
  > Bitiş: ./mvnw verify yeşil ve bu kabul kriterinin testi geçiyor.
