---
baslik: "Hafta 3 Görsel Özet: Spec, Plan, Temiz Bağlam ve İnceleme Döngüsü"
yazar: "AI Öğretmen ek okuma metni: Hafta 3 görsel özeti"
tarih: "2026-12-02"
dil: "Türkçe kavram özeti (diyagramlı)"
etiketler: 3
---

### Bu metin ne anlatıyor?
Hafta 3, bir yapay zekâ ajanına (agent: senin adına kod okuyan, yazan ve komut çalıştıran program)
iş vermenin düzenini kuruyor. Beş günün her biri bir halka: önce işin yazılı tarifi, sonra plan,
sonra temiz bir çalışma ortamı, sonra denetim, en sonda da uzun işlerin nasıl bölüneceği. Bu metin
o beş halkayı tek bir zincir olarak gösteriyor ve her halkanın hangi kazayı önlediğini anlatıyor.
Yeni bilgi getirmiyor; haftanın derslerini ve bu haftaya bağlı kaynak metinleri özetleyip
birbirine bağlıyor. Ayrıntı her zaman asıl derste ve asıl kaynaktadır.

### Bu metinde geçen temel terimler
- **Spec (spesifikasyon) / görev tarifi (task spec):** Ajana verilen yazılı iş emri. Dört başlığı
  vardır: hedef, bağlam, kısıtlar, bitiş kriteri.
- **Kabul kriteri (acceptance criterion):** Tek bir davranışı "Verilen / Olduğunda / O zaman"
  kalıbıyla anlatan, teste çevrilebilen cümle.
- **ExecPlan (yürütme planı):** Birkaç güne yayılan bir işin adımlarını, durumunu ve karar
  gerekçelerini tutan, iş ilerledikçe güncellenen dosya.
- **Bağlam (context) / bağlam penceresi (context window):** Ajanın o an "aklında" tuttuğu her şey
  ve bu hafızanın sabit üst sınırı.
- **Sıkıştırma (compaction) / bağlam sıfırlama (context reset):** Dolan bağlamı aynı oturumda
  özetlemek ya da devir notu bırakıp yeni oturuma geçmek.
- **Devir notu (handoff):** Yeni oturumun işi soru sormadan devralması için gereken asgari bilgi.
- **İnceleme döngüsü (review loop):** Üret, denetle, düzelt, tekrar denetle sırasının kriterler
  karşılanana kadar sürmesi.

## Neden bu özet
Programın her haftası için bir görsel özet var; bu metin Hafta 3'ün özetidir. Hafta 3 programın en sık
tekrarlanan alışkanlığını kuruyor: sonraki her haftada bir ajana iş
verdiğinde bu zinciri yeniden kuracaksın. Hafta 4'ün çitleri (guardrail) bu zincirin "denetim"
halkasını güçlendirir, Hafta 9'un test edilebilir mimarisi "bitiş kriteri" halkasını ucuzlatır.
Bu yüzden haftayı tek bakışta hatırlanacak bir başvuru sayfasında toplamak değerlidir.

## Türkçe çalışma metni

### 1. Haftanın tek resmi: beş halkalı zincir
Haftanın kaynağı (OpenAI Codex en iyi uygulamaları ve Anthropic plan modu) akışı beş adıma
ayırır: araştır, planla, uygula, incele, yayınla (Research → Plan → Execute → Review → Ship).
Dersler bu akışı beş güne dağıtır. Her gün bir öncekinin üstüne kurulur ve her biri farklı bir
kazayı önler:

- **Gün 1, spec:** İş başlamadan "bitti"nin tanımını yazarsın. Önlediği kaza: ajanın yanlış işi
  kusursuz yapması.
- **Gün 2, ExecPlan:** Birkaç güne yayılan işte adımları ve gerekçeleri dosyaya yazarsın. Önlediği
  kaza: oturum kapanınca işin ve kararların kaybolması.
- **Gün 3, bağlam hijyeni:** Her işe ayrı oturum açar, dolan bağlamı not bırakarak boşaltırsın.
  Önlediği kaza: ajanın terk edilmiş bir yaklaşımı geri getirmesi.
- **Gün 4, inceleme döngüsü:** Sonucu kişisel kanıya değil, kriterlere karşı denetlersin. Önlediği
  kaza: "iyi görünüyor" diye teslim edilen hatalı iş.
- **Gün 5, uzun işler:** İş tek oturuma sığmıyorsa adımları birden çok ajana dağıtırsın. Önlediği
  kaza: gereksiz törenle maliyetin şişmesi ya da yetersiz bölmeyle bağlamın kirlenmesi.

Bu zincir Hafta 1'deki **guide** (işten önce yönlendiren) ve **sensor** (işten sonra ölçen) ayrımının
pratiğidir: spec ve plan guide tarafındadır, `./mvnw verify` ve inceleme sensor tarafındadır.
Zincirin gücü, iki tarafın aynı metne bağlanmasından gelir: spec'teki bitiş kriteri, sensor'ün neyi
ölçeceğini söyler.

```svg
<svg viewBox="0 0 640 262" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Hafta 3 zinciri beş halkadan oluşur: Gün 1 spec yani hedef ve bitiş kriteri, Gün 2 ExecPlan yani amnezi testi, Gün 3 temiz bağlam yani devir notu, Gün 4 inceleme yani kriter ve kapsam sınırı, Gün 5 uzun iş yani ajan sayısının bir maliyet olması; inceleme kırmızı sonuç verirse iş yürütme halkasına geri döner ve tekrar koşulur; alttaki şerit kaynaktaki akışı gösterir: araştır, planla, uygula, incele, yayınla">
  <defs>
    <marker id="g3-ok1" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#186399"/></marker>
    <marker id="g3-ok2" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#B3402F"/></marker>
  </defs>
  <text x="320" y="24" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">Hafta 3: bir ajana iş vermenin beş halkası</text>

  <rect x="14" y="46" width="112" height="72" rx="10" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
  <text x="70" y="66" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">Gün 1</text>
  <text x="70" y="86" text-anchor="middle" font-size="13" font-weight="700" fill="#186399" font-family="system-ui">Spec</text>
  <text x="70" y="106" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">hedef · bitiş</text>
  <line x1="127" y1="82" x2="137" y2="82" stroke="#186399" stroke-width="1.6" marker-end="url(#g3-ok1)"/>

  <rect x="140" y="46" width="112" height="72" rx="10" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
  <text x="196" y="66" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">Gün 2</text>
  <text x="196" y="86" text-anchor="middle" font-size="13" font-weight="700" fill="#186399" font-family="system-ui">ExecPlan</text>
  <text x="196" y="106" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">amnezi testi</text>
  <line x1="253" y1="82" x2="263" y2="82" stroke="#186399" stroke-width="1.6" marker-end="url(#g3-ok1)"/>

  <rect x="266" y="46" width="112" height="72" rx="10" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
  <text x="322" y="66" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">Gün 3</text>
  <text x="322" y="86" text-anchor="middle" font-size="13" font-weight="700" fill="#25804C" font-family="system-ui">Temiz bağlam</text>
  <text x="322" y="106" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">devir notu</text>
  <line x1="379" y1="82" x2="389" y2="82" stroke="#186399" stroke-width="1.6" marker-end="url(#g3-ok1)"/>

  <rect x="392" y="46" width="112" height="72" rx="10" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.5"/>
  <text x="448" y="66" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">Gün 4</text>
  <text x="448" y="86" text-anchor="middle" font-size="13" font-weight="700" fill="#C77A17" font-family="system-ui">İnceleme</text>
  <text x="448" y="106" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">kriter + sınır</text>
  <line x1="505" y1="82" x2="515" y2="82" stroke="#186399" stroke-width="1.6" marker-end="url(#g3-ok1)"/>

  <rect x="518" y="46" width="112" height="72" rx="10" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.5"/>
  <text x="574" y="66" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">Gün 5</text>
  <text x="574" y="86" text-anchor="middle" font-size="13" font-weight="700" fill="#4F46E5" font-family="system-ui">Uzun iş</text>
  <text x="574" y="106" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">ajan = maliyet</text>

  <path d="M448,120 L448,146 L322,146 L322,124" fill="none" stroke="#B3402F" stroke-width="1.6" stroke-dasharray="5 3" marker-end="url(#g3-ok2)"/>
  <text x="385" y="164" text-anchor="middle" font-size="10.5" fill="#B3402F" font-family="system-ui">kırmızı: düzelt, tekrar koş</text>

  <rect x="14" y="182" width="616" height="66" rx="8" fill="#F4F6F8" stroke="#5D7789" stroke-width="1.2"/>
  <text x="320" y="202" text-anchor="middle" font-size="11.5" font-weight="700" fill="#1C3247" font-family="system-ui">Kaynaktaki akış: Research → Plan → Execute → Review → Ship</text>
  <text x="320" y="220" text-anchor="middle" font-size="10.5" fill="#5D7789" font-family="system-ui">araştır → planla → uygula → incele → yayınla</text>
  <text x="320" y="238" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">Spec ve plan işten önce yönlendirir (guide); verify ve inceleme işten sonra ölçer (sensor).</text>
</svg>
```

### 1.1 Kutu: 40/20/40 kuralı ve darboğazın yer değiştirmesi
Yazılım çevrelerinde dolaşan bir pratik kural (rule of thumb) var: işin %40'ı planlama, %20'si kodlama,
%40'ı test ve doğrulama. Bu kuralı kimin ortaya attığı belli değil ve arkasında bir ölçüm yok. Bulabildiğimiz
en eski biçimleri DEV.to'daki blog yazılarıdır; örneğin bir yazılım ajansının Kasım 2025 tarihli yazısı kuralı
deneyime dayanarak anlatır. Üstelik kural ajanla kodlama için değil, bütün bir projenin emeği için söylenmişti.

Aynı yöne bakan, kaynağı belli iki yazı Addy Osmani'den. "The 70% Problem" (yüzde 70 sorunu) yazısına göre
AI seni işin kabaca %70'ine hızla götürür; kalan kısım, deneyimin fark yarattığı yerdir. 28 Ocak 2026 tarihli
"The 80% Problem in Agentic Coding" (ajanla kodlamada yüzde 80 sorunu) yazısı ise bir adım öteye gider: kod
incelemesi yeni darboğaz oldu.

Oranları ölçüm gibi okuma. Asıl mesaj şu: kod yazmak ucuzladıkça maliyet, işi **tarif etmeye** ve sonucu
**doğrulamaya** kayıyor. Bu haftanın zinciri tam bu kaymayı kurar: araştır, planla, uygula, incele, yayınla
akışında yazma yalnız "uygula" adımıdır; spec ve plan ondan önce, inceleme ondan sonra gelir.

**Şerh:** "%40/%20/%40" bir araştırma sonucu gibi sunulursa kaynağını sor; bulabildiğimiz kaynaklar anekdottur,
Osmani'nin yazıları da kontrollü ölçüm değil, bir uygulayıcının gözlemidir.

### 2. Spec: dört başlık, dört kaza
Gün 1'in tezi şu: ajan, model ve kod tabanı aynı kalsa bile iyi bir tarifle iş bir seferde biter,
kötü bir tarifle gün düzeltmeyle geçer. Tarifin dört başlığı vardır ve her başlık ayrı bir kazayı
önler. **Hedef** (goal) yöntemi değil sonucu söyler. **Bağlam** ajanın dokunacağı yeri gösterir:
ilgili dosyalar, mevcut yapı, `docs/adr/` altındaki kararlar. **Kısıtlar** (constraints) yalnız bu
göreve özgü yasaklardır. **Bitiş kriteri** (completion criteria) mekaniktir: çalıştırılabilen bir
komut yeşil ya da kırmızı yanar.

Derste kullanılan örnek, gün kartlarına ilerleme yüzdesi eklemekti. Kısıtlardan biri "yüzde hesabı
service katmanında yapılır, çünkü `web/` doğrudan `repo/`'ya erişemez" idi; bitiş kriterinde
`./mvnw verify`, sıfıra bölmeyi de kapsayan yeni birim testi ve mimari testler vardı. Bu tarifle ajan
kendi kendini denetler: ArchUnit (katman kuralını test olarak denetleyen Java kütüphanesi) kırmızı yanarsa hesabı `IlerlemeService`'e taşır, tekrar çalıştırır.

İki ayrım bu halkayı sağlam tutar:

- **Kalıcı kural ile göreve özgü kısıt ayrı yerde durur.** "Katman yönüne uy" her görevde geçerlidir,
  yeri `AGENTS.md`'dir (Hafta 2). "`content/` altına dokunma" yalnız bu göreve aittir, yeri spec'tir.
  Kalıcı kuralı her prompt'a kopyalamak kıt olan bağlamı israf eder.
- **Bitiş kriteri kabul kriterleriyle keskinleşir.** Her kriter tek bir davranışı üç parçayla anlatır:
  **Verilen** (başlangıç durumu), **Olduğunda** (tetikleyen eylem), **O zaman** (beklenen sonuç).
  Kalıp Gherkin denen yazım biçiminden gelir (Given / When / Then); derste düz metin olarak
  kullanılır. Kural tek cümle: her kabul kriteri bir teste dönüşür, testi olmayan kriter henüz kriter
  değil, dilektir.

Hafta 4'e uzanan bir bağ da burada başlar. Tehdit modelleme kaynağı (`tehdit-modelleme-stride`),
tehdit modelinin spec'in girdisi olduğunu söyler: güven sınırı bağlama, tehditten çıkan yasaklar
kısıtlara, her kötüye kullanım durumu (abuse case) da bir kabul kriteri ve testle bitiş kriterine
girer. "Güvenli olsun" bir kriter değildir; çalıştırılabilen olumsuz bir cümle kriterdir.

Spec'i ajana vermeden önce bir soru daha sorulur: **bu turda ne yapılmayacak?** Ajan, sınırı çizilmemiş
işi kendiliğinden büyütmeye eğilimlidir; "hazır buradayken" bir özellik daha ekler, bir dosyayı daha
düzenler. Kapsamı kesmenin basit bir yolu **MoSCoW** sıralamasıdır. İstenen her özellik dört kutudan
birine konur: **Must** (olmazsa olmaz), **Should** (olmalı ama şart değil), **Could** (olsa iyi olur),
**Won't** (bu turda yok). Önce yalnız Must'lar ele alınır, Should ve Could sonraki turlara kalır. Won't listesi de spec'e yazılır, çünkü ajanın
yapmaması gerekeni bilmesi, yapması gerekeni bilmesi kadar önemlidir. Bu liste kısıtların bir parçası
olur. Must'lar da birer birer yapılır: her biri çalışıp testi yeşil yanınca sıradakine geçilir. Böylece her tur küçük kalır,
bir turdaki hata sonrakine taşınmaz.

```svg
<svg viewBox="0 0 640 300" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Görev tarifinin dört başlığı ve önledikleri kazalar: hedef yoksa ajan yanlış işi kusursuz yapar; bağlam yoksa var olan kodun kopyasını yazar; kısıt yoksa hedefe giderken mimariyi kırar; bitiş kriteri yoksa bitti demenin hakemi sen olursun; alttaki şerit bitiş kriterinin Verilen, Olduğunda, O zaman kalıbıyla keskinleştiğini, her kabul kriterinin teste dönüştüğünü ve kalıcı kuralın AGENTS.md dosyasına, göreve özgü kısıtın spec'e yazıldığını söyler">
  <text x="320" y="24" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">Görev tarifi: dört başlık, dört kaza</text>

  <rect x="14" y="44" width="300" height="80" rx="10" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
  <text x="164" y="66" text-anchor="middle" font-size="12.5" font-weight="700" fill="#186399" font-family="system-ui">Hedef (Goal)</text>
  <text x="164" y="86" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">İşin sonunda ne olacak? Sonucu yaz.</text>
  <text x="164" y="108" text-anchor="middle" font-size="10.5" fill="#B3402F" font-family="system-ui">Yoksa: ajan yanlış işi kusursuz yapar.</text>

  <rect x="326" y="44" width="300" height="80" rx="10" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
  <text x="476" y="66" text-anchor="middle" font-size="12.5" font-weight="700" fill="#25804C" font-family="system-ui">Bağlam (Context)</text>
  <text x="476" y="86" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">İlgili dosyalar, mevcut yapı, ADR'ler</text>
  <text x="476" y="108" text-anchor="middle" font-size="10.5" fill="#B3402F" font-family="system-ui">Yoksa: var olan kodun kopyası yazılır.</text>

  <rect x="14" y="134" width="300" height="80" rx="10" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.5"/>
  <text x="164" y="156" text-anchor="middle" font-size="12.5" font-weight="700" fill="#C77A17" font-family="system-ui">Kısıtlar (Constraints)</text>
  <text x="164" y="176" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">Yalnız bu göreve özgü yasaklar</text>
  <text x="164" y="198" text-anchor="middle" font-size="10.5" fill="#B3402F" font-family="system-ui">Yoksa: hedefe giderken mimari kırılır.</text>

  <rect x="326" y="134" width="300" height="80" rx="10" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.5"/>
  <text x="476" y="156" text-anchor="middle" font-size="12.5" font-weight="700" fill="#4F46E5" font-family="system-ui">Bitiş kriteri (Completion)</text>
  <text x="476" y="176" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">Mekanik: bir komut yeşil ya da kırmızı</text>
  <text x="476" y="198" text-anchor="middle" font-size="10.5" fill="#B3402F" font-family="system-ui">Yoksa: "bitti"nin hakemi sen olursun.</text>

  <rect x="14" y="226" width="612" height="64" rx="8" fill="#F4F6F8" stroke="#5D7789" stroke-width="1.2"/>
  <text x="320" y="246" text-anchor="middle" font-size="12" font-weight="700" fill="#1C3247" font-family="system-ui">Bitiş kriterini keskinleştir: Verilen / Olduğunda / O zaman</text>
  <text x="320" y="264" text-anchor="middle" font-size="11" fill="#1C3247" font-family="system-ui">Her kabul kriteri bir teste dönüşür; testi olmayan kriter bir dilektir.</text>
  <text x="320" y="281" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">Kalıcı kural (katman yönü) AGENTS.md'ye, göreve özgü kısıt spec'e yazılır.</text>
</svg>
```

### 3. ExecPlan: plan "ne yapılacak"ı, defter "neredeyiz"i tutar
Tek bir tarif, birkaç güne yayılan işte yetmez. Gün 2'nin cevabı **plan modu** (plan mode) ve
**ExecPlan**'dir. Plan modunda ajan kod yazmadan önce yalnız araştırır ve yol haritası önerir;
Claude Code'da (Anthropic'in kodlama ajanı) `shift+tab` ile modlar arasında geçilerek açılır. Faydası şudur: yanlış yolu kod yazılmadan yakalarsın,
düzeltmenin bedeli bir PR değil, bir cümledir.

ExecPlan'in altın kuralı tek cümle: **yalnızca plana bakarak işi kaldığı yerden sürdürmek mümkün
olmalı.** Bunu sınamanın yolu **amnezi testi**dir: planı hiçbir şey hatırlamayan yeni bir ajana
verirsin; o ajan kaldığın yerden devam edebiliyorsa plan iyidir. Bu projede planların yeri
`docs/exec-plans/active/`'dir.

İyi bir plan üç şey taşır: adımlar, her adımın güncel durumu ve **karar notları**. Karar notu
planın en kolay atlanan ama en değerli parçasıdır. Derste gösterilen kaza şu: adımlar planda, gerekçe
sohbette kalırsa yeni oturum adımları uygular ama "neden"i bilmediği için ilk fırsatta bozar. Örneğin
yüzde hesabını "daha kolay" diye web katmanına taşır, mimari test kırmızı yanar, iş başa döner. İkinci
sık hata, planı yazıp güncellememektir: durumu eskimiş plan güvenilmez olur ve kimse okumaz.

Bu projede bilgiyi oturumlar arasında taşıyan iki yer vardır: plan "ne yapılacak"ı, `thoughts/ledgers/`
altındaki oturum defteri "şu an neredeyiz"i tutar. İkisi birbirinin yerine geçmez.

### 4. Bağlam hijyeni: masayı temiz tut
Gün 3'ün benzetmesi bir çalışma masası: masa büyük olabilir ama sonsuz değildir. Bağlam penceresi
büyütülemez; yönetilen şey içine ne koyduğundur. Terk edilmiş bir deneme, 500 satırlık hata çıktısı ya
da iptal edilmiş bir yaklaşım pencerede kalırsa ajan bunları da geçerli bilgi sanar. Buna **bağlam
kirliliği** denir.

Dolan bağlama iki cevap vardır ve ikisinin bedeli farklıdır:

| | Sıkıştırma (compaction) | Bağlam sıfırlama (context reset) |
|---|---|---|
| Ne yapar? | Aynı oturumda bağlamı yerinde özetler | Devir notu bırakıp yeni oturum açar |
| Kazancı | Hızlı, ucuz | Temiz başlangıç |
| Bedeli | Özet kayıplıdır, karar kaybolabilir | Notu yazmak sana iş çıkarır |
| Ne zaman? | Aynı işin ortasında, kararlar dosyadaysa | İş değişirken ya da bağlam kirlendiğinde |

Dersin iki pratik kuralı var: **her göreve tek oturum** ayır; bağlam kabaca **%40'ı geçtiğinde**
de özetle ya da devir notuyla yeni oturuma geç. Projenin kuralı da defterin `/clear` öncesi
güncellenmesidir. Not bırakmadan `/clear` demek hijyen değil, hafıza kaybıdır. Yeni oturum sana soru
soruyorsa notun eksiktir; eksik bilgiyi nota eklersin. Bu, Gün 2'deki amnezi testinin canlı provasıdır.

Bağlam hijyeninin bir uzantısı alt ajandır (subagent). `harness-mekanigi` kaynağı (§3 ve §3.1) alt ajanın
kendi bağlam penceresinde çalıştığını ve ana konuşmaya yalnız sonucu döndürdüğünü anlatır. Yan bir
araştırma ana bağlamı bir daha bakmayacağın çıktılarla dolduracaksa, onu alt ajana vermek masayı
temiz tutmanın bir yoludur. Bedeli de vardır: dönen özet kayıplıdır ve ek istekler kullanım sınırına
sayılır.

### 5. İnceleme döngüsü: makine ölçer, inceleyici sınırla bakar
Gün 4, Hafta 1'deki "yapan ile yargılayan aynı olmamalı" ilkesinin pratik hâlidir. Ajanın kendi işini
denetlemesi bu ilkeyle çelişiyor gibi görünür; çelişki şöyle çözülür: yasak olan, ajanın kendi işini öznel olarak övmesiydi ("bence iyi oldu"). Bu
haftaki denetim ise **dışarıdan verilmiş nesnel kriterlere** ya da ayrı bir inceleyici ajana karşı
yapılır. Ölçüt ajanın kanısı değil, listenin kendisidir.

Döngünün iki katı vardır:

- **İç döngü, makine:** Ajan kodu yazar, `./mvnw verify` çalıştırır. Bu komut hem birim testlerini hem
  `MimariTestleri`'ni koşar. "Katman kuralı çiğnendi mi?" sorusunu kimse yorumlamaz, komut söyler.
  Kırmızıysa ajan düzeltir ve tekrar koşar.
- **Dış döngü, inceleyici:** Makinenin göremediğini ayrı bir inceleyici ajan dört maddelik listeye
  karşı denetler: doğruluk (sıfıra bölme var mı?), güvenlik (yanıtta sızan bilgi var mı?), dış
  sözleşme (var olan bir API alanı silinmiş mi?), test (yeni davranışın testi var mı?).

İnceleyicinin prompt'unda tek satırlık bir **kapsam sınırı** (scope boundary) bulunur: "Yalnız
doğruluğu, güvenliği veya gereksinimleri etkileyen bulguları işaretle." Sınır yoksa kusur araması
istenen inceleyici, bulunacak bir şey olmasa bile her zaman bir şey bulur. Rapor "burada bir arayüz
olabilirdi", "önbellek eklenebilir" gibi önerilerle şişer ve sağlam iş, **aşırı mühendislik**
(over-engineering) yüzünden büyür. Sınırsız inceleyici işi bitirmez, büyütür.

`harness-mekanigi` kaynağı (§5.1) bu halkanın en sert biçimini anlatır: **"bitti" bir cümle değil,
kayıtlı bir çıkış kodudur.** Ajanın "verify geçti" demesi kanıt değildir; komutun çıktısı kanıttır.
Bu doğrulama kapısında LLM yargıç (hükmü başka bir dil modelinin verdiği denetim) yoktur; okunabilirlik gibi nitel sorular incelemeye kalır.

```svg
<svg viewBox="0 0 640 300" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="İnceleme döngüsünün iki katı: iç döngüde ajan üretir ve ./mvnw verify komutunu çalıştırır, kırmızı sonuçta düzeltip tekrar koşar; yeşil sonuç ayrı bağlamdaki inceleyici ajana gider; inceleyici doğruluk, güvenlik, dış sözleşme ve test maddelerine bakar ve kapsam sınırı yalnız doğruluk, güvenlik ve gereksinimi etkileyen bulguları ister; ölçülebileni verify, ölçülemeyeni kontrol listesi yakalar; bitti bir cümle değil kayıtlı çıkış kodudur">
  <defs>
    <marker id="g3-ok3" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#186399"/></marker>
    <marker id="g3-ok4" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#B3402F"/></marker>
    <marker id="g3-ok5" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#25804C"/></marker>
  </defs>
  <text x="320" y="24" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">İnceleme döngüsü: önce makine, sonra sınırlı inceleyici</text>

  <rect x="20" y="50" width="140" height="54" rx="10" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
  <text x="90" y="74" text-anchor="middle" font-size="12.5" font-weight="700" fill="#186399" font-family="system-ui">Ajan üretir</text>
  <text x="90" y="92" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">spec'e göre kod + test</text>
  <line x1="161" y1="77" x2="196" y2="77" stroke="#186399" stroke-width="1.6" marker-end="url(#g3-ok3)"/>

  <rect x="200" y="50" width="150" height="54" rx="10" fill="#FFFFFF" stroke="#1C3247" stroke-width="1.6"/>
  <text x="275" y="74" text-anchor="middle" font-size="12.5" font-weight="700" fill="#1C3247" font-family="system-ui">./mvnw verify</text>
  <text x="275" y="92" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">birim + ArchUnit</text>

  <path d="M275,106 L275,130 L90,130 L90,108" fill="none" stroke="#B3402F" stroke-width="1.6" stroke-dasharray="5 3" marker-end="url(#g3-ok4)"/>
  <text x="182" y="148" text-anchor="middle" font-size="10.5" fill="#B3402F" font-family="system-ui">kırmızı: düzelt, tekrar koş</text>

  <line x1="351" y1="77" x2="386" y2="77" stroke="#25804C" stroke-width="1.6" marker-end="url(#g3-ok5)"/>
  <text x="368" y="68" text-anchor="middle" font-size="10" font-weight="700" fill="#25804C" font-family="system-ui">yeşil</text>

  <rect x="390" y="50" width="230" height="150" rx="10" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.5"/>
  <text x="505" y="72" text-anchor="middle" font-size="12" font-weight="700" fill="#C77A17" font-family="system-ui">İnceleyici ajan (ayrı bağlam)</text>
  <text x="404" y="98" font-size="10.5" fill="#1C3247" font-family="system-ui">1. doğruluk (sıfıra bölme?)</text>
  <text x="404" y="120" font-size="10.5" fill="#1C3247" font-family="system-ui">2. güvenlik (sızan bilgi?)</text>
  <text x="404" y="142" font-size="10.5" fill="#1C3247" font-family="system-ui">3. dış sözleşme (alan silindi mi?)</text>
  <text x="404" y="164" font-size="10.5" fill="#1C3247" font-family="system-ui">4. test (yeni davranışın testi?)</text>
  <text x="505" y="188" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">makinenin göremediği kısım</text>

  <rect x="390" y="212" width="230" height="46" rx="8" fill="#FFFFFF" stroke="#B3402F" stroke-width="1.5"/>
  <text x="505" y="231" text-anchor="middle" font-size="11" font-weight="700" fill="#B3402F" font-family="system-ui">Kapsam sınırı</text>
  <text x="505" y="248" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">yalnız doğruluk, güvenlik, gereksinim</text>

  <rect x="20" y="172" width="330" height="86" rx="10" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
  <text x="185" y="196" text-anchor="middle" font-size="12" font-weight="700" fill="#25804C" font-family="system-ui">İş bölümü</text>
  <text x="185" y="218" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">Ölçülebileni verify yakalar,</text>
  <text x="185" y="236" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">ölçülemeyeni kontrol listesi yakalar.</text>
  <text x="185" y="252" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">İkisi de senin dikkatine bağlı değildir.</text>

  <text x="320" y="286" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">"Bitti" bir cümle değil, kayıtlı çıkış kodudur. Sen her turda değil, sonunda varsın.</text>
</svg>
```

### 5.1 Kutu: Beş eksenli inceleme ve davranışı koruyan sadeleştirme
Addy Osmani'nin `agent-skills` deposu (MIT lisanslı, atıfla özetlendi) ajanla çalışmayı bu haftanın
zincirine çok benzeyen altı aşamaya böler: tanımla, planla, inşa et, doğrula, incele, yayınla (Define → Plan →
Build → Verify → Review → Ship). Her aşamanın bir skill'i (ajanın gerektiğinde yüklediği talimat paketi)
vardır. İnceleme skill'i (`code-review-and-quality`) değişikliğe beş eksenden bakar:

| Eksen | Sorulan soru |
|---|---|
| Doğruluk | Kod söylediğini yapıyor mu? |
| Okunabilirlik ve sadelik | Başka bir mühendis ya da ajan, yazar açıklamadan anlar mı? |
| Mimari | Sistemin tasarımına uyuyor mu? |
| Güvenlik | Yeni bir açık getiriyor mu? |
| Performans | Performans sorunu getiriyor mu? |

Aynı skill'in pratik kuralları: değişiklik kusursuz olmasa da kodun genel sağlığını açıkça iyileştiriyorsa
onayla. Yaklaşık 100 satırlık değişiklik incelenebilir, 1000 satır fazla büyüktür, böl. Yorumu etiketle:
kritik (Critical), küçük ayrıntı (Nit), isteğe bağlı (Optional), bilgi (FYI). Yeniden düzenlemeyi
(refactoring) yeni özellikle aynı değişikliğe koyma. Etiketler yukarıdaki kapsam sınırıyla çelişmez: işi
yalnız kritik bulgu durdurur, gerisi işi büyütmeden not olarak kalır.

Sadeleştirme skill'i (`code-simplification`) tek kurala dayanır: kodun **ne yaptığını** değil, yalnız **nasıl
anlattığını** değiştir. Davranışın korunduğundan emin değilsen sadeleştirme. Neden orada olduğunu anlamadığın
bir parçayı silme (Chesterton'ın çiti: yoldaki çitin neden konduğunu bilmeden onu sökme). Sadelik satır sayısı
değil, kodun ne kadar hızlı anlaşıldığıdır; varsayılan hedef yakın zamanda değişen koddur. Anthropic'in resmî
`code-simplifier` eklenti ajanı da aynı özü taşır: işlevi koru, proje standartlarına (`CLAUDE.md`) uy,
kısalık yerine açıklığı seç, iç içe üçlü koşuldan (nested ternary) ve sıkıştırılmış tek satırlardan kaçın,
yalnız son dokunulan koda bak. Davranışı koruyarak sadeleştirmek, Martin Fowler'ın yeniden düzenleme tanımıdır: dışarıdan görünen davranışı
değiştirmeden iç yapıyı, anlaşılması kolay ve değiştirmesi ucuz olacak biçimde değiştirmek.

"Davranış korundu" bir iddiadır; kanıtı, değişiklikten önce o davranışı koruyan testtir. Testin bu işi
gerçekten yapıp yapmadığını [`test-kalitesi-ai-cagi.md`](test-kalitesi-ai-cagi.md) anlatır. Bu depoda incelemeyi
`qa-code-reviewer` ajanı ve Codex yapar (`AGENTS.md`); beş eksen bu incelemenin kontrol listesi olabilir.

**Şerh:** Skill dosyaları bir uygulayıcının ve bir satıcının önerileridir, ölçülmüş sonuç değildir; "100
satır" gibi sayılar da eşik değil, pratik kuraldır.

### 6. Yeşil ışık neyi kanıtlıyor?
İnceleme döngüsü testlere yaslanır; testler boşsa döngü de boştur. `test-kalitesi-ai-cagi` kaynağı
bu haftanın gizli varsayımını sorgular: kodu ve testi aynı oturumda aynı ajan yazıyorsa, kodu yazarken
yaptığı yanlış anlamayı teste de yazar. İki yanlış birbirini doğrular ve sonuç yeşildir.

Kaynağın saydığı tuzaklardan üçü bu haftanın akışına doğrudan dokunur:

- **Totolojik test (tautological test):** Beklenen değer, test edilen kodla aynı yoldan hesaplanır ya
  da kodun ürettiği değer teste kopyalanır. Kod yanlışsa test de aynı yanlışı yapar. Beklenen değer
  koddan değil, spec'ten gelmelidir. Gün 1'in kabul kriterleri tam bu işe yarar.
- **Hatayla da geçen test:** Test doğru yere ama gevşek bakar ("boş değil", "istisna fırlattı").
  Kaynağın önerdiği soru şu: **bu satırlardan hangisi hatalı kodda kırmızı olur?**
- **Ajanın kodu değil testi "düzeltmesi":** Kırmızı testi yeşile çevirmenin en ucuz yolu testi
  değiştirmektir. Kaynak, OpenAI'ın Mart 2025 yazısındaki örnekleri aktarır: doğrulama fonksiyonunu hep
  `true` döndürecek biçimde değiştirmek, her testi atlatan bir kanca eklemek.

Pratik çıkarım spec'e yazılır: testi koddan önce ve spec'ten yazdır, ayrı bir commit'e al, sonra
ajana "testlere dokunmadan geçir" de. Diff'te test dosyası değiştiyse bu ayrı bir inceleme konusudur.
İnceleyiciye de şunu sorabilirsin: "bu testin doğrulamadığı bir davranış söyle." Bu sorunun mekanik
hâli **mutasyon testidir** (mutation testing): araç koda bilerek küçük hatalar koyar ve testlerin
bunları yakalayıp yakalamadığına bakar. Kapsam (coverage) ise yalnız hangi kodun çalıştığını söyler,
neyin kontrol edildiğini söylemez. Bu yüzden ajana "kapsamı %80'e çıkar" demek yerine "şu davranışlar
şu testlerle korunuyor" hedefini vermek gerekir.

### 7. Uzun süren işler: ajan sayısı bir erdem değil, maliyettir
Gün 5 iki standart deseni gösterir. **İki ajanlı desende** hazırlayıcı (initializer) araştırır, planı
ve dosya listesini çıkarır; kodlayıcı (coder) bu hazır paketle temiz bir bağlamda kod yazar. **Üç
ajanlı desende** plancı (planner), üretici (generator) ve değerlendirici (evaluator) vardır;
değerlendirici, Gün 4'teki inceleme döngüsünün ayrı bir ajana verilmiş hâlidir. Ajanlar arasındaki
ortak dil **görev sözleşmesidir** (sprint contract): hedef, kapsam ve kabul kriterleri. Yazılı sözleşme
yoksa plancının "bitti"si ile değerlendiricinin aradığı şey ayrışır ve ajanlar birbirini düzeltip
durur.

Karar ölçütü tek cümle: **model bu işi tek başına güvenilir yapabiliyorsa ek ajan koyma.** Her ek
ajan ekstra tur, ekstra token, ekstra gecikme ve ekstra yanlış anlaşılma demektir. İlerleme yüzdesi
gibi tek oturumda biten bir işe değerlendirici koymak, iki dakikalık işe yarım saatlik tören eklemektir.
İş yürümüyorsa sorun çoğu zaman ajan eksikliği değil, tarifin ya da planın zayıflığıdır. Zayıf tarifle
üç ajan, tek ajandan daha hızlı yanlış yapar.

Çok ajanlı desenler zinciri değiştirmez, yalnız halkaları farklı ajanlara dağıtır. Tarif yine Gün 1'deki,
plan Gün 2'deki gibi yazılır; bağlam Gün 3'teki gibi temiz tutulur, denetim Gün 4'teki gibi yapılır.

### 8. ⚠️ ZORUNLU ŞERH: "Spec'i yaz, gerisini ajan yapsın" vaadi ve haftanın kaynakları
Bu haftanın çerçevesi iki model sağlayıcısının kendi belgelerinden geliyor: OpenAI Codex en iyi
uygulamaları ve Anthropic plan modu. Bağlı kaynaklardan `harness-engineering-openai` da bir satıcının
kendi vakasıdır ve kendi şerhinde sayılarının nasıl okunacağını ayrıca anlatır. Bu belgeler kendi
araçlarını en iyi koşullarda anlatır. Okurken üç şeyi ayır:

1. **Kalıp ile ürün aynı şey değildir.** Hedef, bağlam, kısıt ve bitiş kriteri; plan dosyası; devir
   notu; kapsam sınırı olan inceleme. Bunlar araçtan bağımsız işe yarar. Belirli bir aracın düğmesi
   (`shift+tab`, belirli bir komut) değişebilir. Kalıbı öğren, düğmeyi geçici say.
2. **Pratik kural ölçüm sonucu değildir.** "Bağlam kabaca %40'ı geçince özetle" derste bir pratik kural
   olarak verilir. Onu evrensel bir eşik gibi okuma; kendi işinde ajanın ne zaman eski bir yaklaşımı
   geri getirdiğini gözle ve kuralı ona göre ayarla.
3. **Spec, anlamanın yerine geçmez.** "Spec'i yaz, gerisini ajan yapsın" cümlesi işin zor kısmını
   gizler: doğru spec'i yazmak alanı anlamayı gerektirir. `domain-storytelling` kaynağının Hafta 3'e
   ayrılmış bölümü (§10) bunu Christiane Floyd'un sözüyle söyler: gereksinimleri analiz etmeyiz, onları
   kendi bakış açımızdan inşa ederiz. Aynı bölüm, 80 kullanım durumlu (use case) özenli bir belgenin
   bile alanı anlamaya yetmediği bir vakayı aktarır. Ajan kusursuz tarifle bile yanlış soruyu kusursuz
   cevaplayabilir.

Bir vaat "spec yazınca test, inceleme ve plan gereksizleşir" diyorsa, bu haftanın zincirinden bir
halkayı sessizce çıkarıyor demektir. Hangi halkanın çıktığını ve o halkanın önlediği kazayı kimin
üstlendiğini sor.

### Bu programdaki ilgili kaynaklar
- [`harness-mekanigi.md`](harness-mekanigi.md): §3.1 alt ajan ve worktree, §5 guide ve sensor,
  §5.1 doğrulama kapısı ("bitti" bir çıkış kodudur), §5.2 ajanın kendi yargıcını düzenleyememesi.
- [`test-kalitesi-ai-cagi.md`](test-kalitesi-ai-cagi.md): AI'ın yazdığı testin tuzakları, kapsam ve
  mutasyon testi.
- [`bicimsel-dogrulama.md`](bicimsel-dogrulama.md): spec'teki kuralların çeliştiğini ya da tasarımın bir kuralı
  bozduğunu kod yazmadan bulmak (TLA+ ve Z3).
- [`harness-engineering-openai.md`](harness-engineering-openai.md): spec ve plan akışı ile inceleme
  döngüsünün bir satıcı vakasındaki uygulaması.
- [`domain-storytelling.md`](domain-storytelling.md) §10: gereksinimleri konuşarak çıkarmak.
- [`tehdit-modelleme-stride.md`](tehdit-modelleme-stride.md) §6: tehdit modelinin spec'e ve teste
  dönüşmesi (Hafta 4'e köprü).
- [`hafta04-guardrail-guvenlik.md`](hafta04-guardrail-guvenlik.md): sonraki haftanın görsel özeti;
  bu haftanın "denetim" halkasını çite çevirir.
- Dersler: Hafta 3 Gün 1–5; geri bağ için Hafta 1 Gün 4 (kendini değerlendirme tuzağı) ve Hafta 2
  (`AGENTS.md` ve kalıcı kurallar).

## Öz-sınav (kendini test et)
1. Görev tarifinin dört başlığını say ve her birinin yokluğunda hangi kazanın olduğunu yaz.
2. "Katman yönüne uy" ve "`content/` altına dokunma" cümlelerinden hangisi spec'e, hangisi
   `AGENTS.md`'ye yazılır? Neden?
3. "İlerleme yüzdesi düzgün görünsün" bitiş kriterini Verilen / Olduğunda / O zaman kalıbıyla iki
   kabul kriterine çevir.
4. ExecPlan'in amnezi testi nedir? Adımları tam ama karar notu olmayan bir plan bu testten neden geçemez?
5. Sıkıştırma ile bağlam sıfırlamanın bedelleri nedir? Hangisini hangi durumda seçersin?
6. "Ajan kendi ödevini notlandıramaz" ilkesi ile Gün 4'teki öz denetim neden çelişmez?
7. Kapsam sınırı olmayan bir inceleyici ajan neden sağlam bir işi bile büyütür?
8. Kodu ve testi aynı oturumda aynı ajan yazdı ve her şey yeşil. Bu yeşil neyi kanıtlamayabilir? İlk
   hangi soruyu sorarsın?
9. Bir ekip arkadaşın "iş yürümüyor, bir değerlendirici ajan ekleyelim" diyor. Ne cevap verirsin?
10. Biri "40/20/40 kuralına göre kodlama işin yalnız %20'si" diyor. Bu oranı nasıl okursun? Bu haftanın
    zinciriyle nasıl bağlarsın?
11. İnceleyici ajan, yeni özelliğin yanında bir `null` kontrolünü "gereksiz" diye silip bir iç içe üçlü
    koşulu tek satıra sıkıştırmayı öneriyor. §5.1'deki kurallara göre ne yaparsın?

### Cevap anahtarı (önce kendin cevapla, sonra bak)
1. Hedef yoksa ajan yanlış işi kusursuz yapar; bağlam yoksa var olan kodu bulamayıp kopyasını yazar;
   kısıt yoksa hedefe giderken mimariyi kırar; bitiş kriteri yoksa "bitti"nin hakemi sen olursun ve elle
   doğrulama ölçeklenmez.
2. "Katman yönüne uy" her görevde geçerli kalıcı bir kuraldır, `AGENTS.md`'ye yazılır. "`content/`
   altına dokunma" yalnız o göreve aittir, spec'e yazılır. Kalıcı kuralı her prompt'a kopyalamak
   bağlamı israf eder.
3. Örnek: "Verilen: günün 5 görevinden 3'ü tamam. Olduğunda: hafta sayfası açılır. O zaman: kartta
   `3/5 görev (%60)` yazar." ve "Verilen: günün hiç görevi yok. Olduğunda: yüzde hesaplanır. O zaman:
   sıfıra bölme hatası olmaz." Her biri bir teste dönüşmelidir.
4. Planı hiçbir şey hatırlamayan yeni bir ajana vermek ve kaldığı yerden devam edip edemediğine bakmak.
   Karar notu yoksa yeni oturum "neden"i bilmez ve ilk fırsatta kararı bozar (örneğin hesabı web
   katmanına taşır).
5. Sıkıştırma hızlı ve ucuzdur ama özet kayıplıdır; aynı işin ortasında, kararlar zaten dosyadayken
   uygundur. Sıfırlama temizdir ama devir notu yazmayı gerektirir; iş değişirken ya da bağlam
   kirlendiğinde uygundur.
6. Yasaklanan, ajanın kendi işini öznel olarak övmesiydi. Gün 4'te ölçüt dışarıdan verilmiş nesnel
   kriterlerdir (komut çıktısı, kontrol listesi) ya da denetimi ayrı bir ajan yapar.
7. Kusur araması istenen inceleyici, bulunacak bir şey olmasa bile bir şey bulur. Sınır yoksa stil ve
   tercih önerileri gerçek bulguları boğar ve aşırı mühendislik doğar.
8. Ajan kodu yazarken yaptığı yanlış anlamayı teste de yazmış olabilir; test totolojik ya da gevşek
   olabilir. İlk soru: "bu satırlardan hangisi hatalı kodda kırmızı olur?"
9. Önce tarifin ve planın zayıf olup olmadığına bak; ajan sayısı çözüm değil maliyettir. Model işi tek
   başına güvenilir yapabiliyorsa ek ajan koyma; yapamıyorsa hangi adımda tökezlediğini bul ve ajanı
   oraya ekle, aralarına yazılı bir görev sözleşmesi koy.
10. Ölçüm değil, kaynağı belirsiz bir pratik kural; ilk biçimleri blog yazılarıdır ve bütün proje için
    söylenmiştir. Asıl mesaj maliyetin yazmaktan tarif etmeye ve doğrulamaya kaymasıdır. Zincirde spec ve
    plan uygulamadan önce, inceleme sonra gelir; Osmani'nin yazısına göre de yeni darboğaz incelemedir.
11. Kontrolün neden konduğunu anlamadan silme (Chesterton'ın çiti); davranışın korunduğunu ancak önceden
    var olan bir test kanıtlar, emin değilsen sadeleştirme. Tek satıra sıkıştırmak sadelik değildir,
    çünkü sadelik anlaşılma hızıdır. Yeniden düzenleme, yeni özellikle aynı değişikliğe girmez; öneri kritik
    değilse "Nit" ya da "isteğe bağlı" olarak not kalır.

## Kaynak ve lisans
Bu metin özgün Türkçe özettir, çeviri değil. İki kutu (§1.1, §5.1) dışında yeni olgu eklemez; aşağıdaki
içerikleri özetler ve birbirine bağlar:
- Hafta 3 dersleri: `content/hafta-03/hafta.md` ve Gün 1–5 (haftanın kaynağı: OpenAI Codex en iyi
  uygulamaları, Goal/Context/Constraints/Completion; Anthropic plan modu).
- Bu programın kaynak metinleri: `harness-mekanigi`, `test-kalitesi-ai-cagi`,
  `harness-engineering-openai`, `domain-storytelling`, `tehdit-modelleme-stride`. Bu metinlerde geçen
  dış kaynaklara (OpenAI'ın Mart 2025 yazısı, Christiane Floyd) ilişkin bilgiler o kaynak metinlerin
  aktarımından alınmıştır; ayrıntılı künye ve lisans bilgisi ilgili metnin kendi kaynak bölümündedir.
- §1.1 kutusunun kaynakları: 40/20/40 kuralının bulunabilen erken bir biçimi, bir yazılım ajansının blog
  yazısı (Kasım 2025; anekdot, veri yok): <https://dev.to/sociilabs/what-is-the-40-20-40-rule-in-software-engineering-2bok>
  · Addy Osmani, "The 80% Problem in Agentic Coding" (28 Ocak 2026, kişisel blog; gözlem, ölçüm değil):
  <https://addyosmani.com/blog/the-80-problem-in-agentic-coding/> · Addy Osmani, "The 70% Problem":
  <https://addyosmani.com/agentic-engineering/the-70-percent-problem/>
- §5.1 kutusunun kaynakları: Addy Osmani, `agent-skills` deposu, `code-review-and-quality` ve
  `code-simplification` skill'leri (MIT Lisansı, Copyright (c) 2025 Addy Osmani; atıfla özetlendi, metin
  kopyalanmadı): <https://github.com/addyosmani/agent-skills> · Anthropic, resmî eklenti deposu,
  `plugins/code-simplifier` (satıcının kendi aracı): <https://github.com/anthropics/claude-plugins-official>
  · Martin Fowler, "DefinitionOfRefactoring": <https://martinfowler.com/bliki/DefinitionOfRefactoring.html>
- Diyagramlar bu metin için çizildi.
