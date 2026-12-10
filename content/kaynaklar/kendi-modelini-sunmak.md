---
baslik: "Kendi Modelini Sunmak: LLM Sunucusunun İçi"
yazar: "AI Öğretmen özgün çalışma metni. Dayanak: vLLM ve llama.cpp belgeleri, PagedAttention (Kwon vd., 2023), GQA, AWQ, GPTQ ve speculative decoding makaleleri, NVIDIA GPU veri sayfaları; Türkçe token ölçümü bu metin için yapıldı"
tarih: "2026-12-10"
url: "https://docs.vllm.ai"
dil: "Türkçe özgün metin (diyagramlı, etkileşimli sahneli)"
etiketler: 7,8
---

### Bu metin ne anlatıyor?
Programın geri kalanı modeli bir API'den çağırmayı anlatır: gecikme hedefi, gateway, yedek model, maliyet.
Bu metin perdenin arkasına geçer. Bir modeli **kendi sunucunda** çalıştırdığında GPU'nun içinde ne olur,
model belleğe sığar mı, aynı GPU kaç kullanıcıya yeter, modeli küçültmek neye mal olur, hangi yazılımı
seçersin? Kod yazdırmaz; bir mimarın "self-host edelim mi?" toplantısına hesabıyla girmesini sağlar.

Okuduktan sonra şunları yapabilmelisin:
- Bir isteğin **prefill** ve **decode** aşamalarını ve bunların TTFT ile token arası gecikmeye etkisini anlatmak.
- Bir modelin hangi GPU'ya, hangi bağlam uzunluğu ve kaç eşzamanlı kullanıcıyla sığacağını kâğıt üstünde hesaplamak.
- Nicemlemenin (quantization) neyi kazandırıp neyi riske attığını ölçerek konuşmak.
- vLLM, llama.cpp, Ollama gibi motorlar arasında gerekçeli seçim yapmak.

## Neden bu metin
API ile çalışırken bu konuların hepsi sağlayıcının sorunudur; sen yalnız faturayı ve gecikmeyi görürsün.
Ama üç durumda masaya gelirler:
- **Veri dışarı çıkamıyordur.** KVKK, sözleşme ya da kurum politikası müşteri verisinin bir yabancı
  sağlayıcıya gitmesine izin vermez. Seçenek kendi sunucundaki açık ağırlıklı (open-weight) modeldir.
- **Hacim çok büyüktür.** Günde milyarlarca token işleyen bir sistemde GPU kiralamak API faturasından ucuza
  gelebilir. "Gelebilir" kelimesi önemli: §9'da hesabını yapacağız.
- **Gecikme ya da çevrimdışı çalışma şarttır.** Fabrika sahası, saha cihazı, internetsiz ortam.

Bu durumlarda karşına çıkan soruların çoğu yazılım mimarisi değil, donanım ve bellek hesabıdır. İyi haber:
hesap basittir ve birkaç formülle biter.

## 1. Sunucu yığını: ağırlıktan uygulamaya
Kendi sunucunda bir model çalıştırmak tek bir program değil, üst üste beş katmandır:

1. **Model ağırlıkları:** Eğitilmiş modelin sayıları. Diskte birkaç GB ile yüzlerce GB arasında yer tutar.
2. **Çıkarım motoru (inference engine):** Ağırlıkları GPU'ya yükleyen, istekleri sıraya koyan, toplu işleyen
   ve token üreten yazılım. vLLM, llama.cpp, SGLang gibi.
3. **OpenAI uyumlu API:** Motorların çoğu `/v1/chat/completions` gibi uçları OpenAI'nin biçimiyle sunar.
   Bunun pratik değeri büyüktür: uygulamandaki istemci kütüphanesi değişmez, yalnız adres (base URL) değişir.
4. **Gateway:** Kimlik doğrulama, kullanıcı başına kota, hız sınırı, yedek modele düşme. Bunu
  [`llm-uretim-yolu.md`](llm-uretim-yolu.md) §4'te gördük; self-host'ta da aynı yerde durur.
5. **Uygulama:** Senin servisin. Modelin nerede çalıştığını bilmemesi iyi bir tasarımdır.

```svg
<svg viewBox="0 0 640 260" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="LLM sunucu yığını soldan sağa: uygulama, gateway, OpenAI uyumlu API, çıkarım motoru, model ağırlıkları ve GPU. API ile çalışırken son üç katman sağlayıcının işidir, self-host edince beşi de senin">
  <defs>
    <marker id="ks1-ok" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#5D7789"/></marker>
  </defs>
  <text x="320" y="24" text-anchor="middle" font-size="13" font-weight="700" fill="#1C3247" font-family="system-ui">Bir LLM servisinin beş katmanı</text>
  <rect x="16" y="56" width="112" height="72" rx="8" fill="#FFFFFF" stroke="#1C3247" stroke-width="1.5"/>
  <text x="72" y="86" text-anchor="middle" font-size="11" font-weight="700" fill="#1C3247" font-family="system-ui">Uygulama</text>
  <text x="72" y="104" text-anchor="middle" font-size="9" fill="#5D7789" font-family="system-ui">senin servisin</text>
  <line x1="129" y1="92" x2="139" y2="92" stroke="#5D7789" stroke-width="1.5" marker-end="url(#ks1-ok)"/>
  <rect x="140" y="56" width="112" height="72" rx="8" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.5"/>
  <text x="196" y="86" text-anchor="middle" font-size="11" font-weight="700" fill="#A86300" font-family="system-ui">Gateway</text>
  <text x="196" y="104" text-anchor="middle" font-size="9" fill="#1C3247" font-family="system-ui">kimlik, kota, yedek</text>
  <line x1="253" y1="92" x2="263" y2="92" stroke="#5D7789" stroke-width="1.5" marker-end="url(#ks1-ok)"/>
  <rect x="264" y="56" width="112" height="72" rx="8" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
  <text x="320" y="80" text-anchor="middle" font-size="11" font-weight="700" fill="#186399" font-family="system-ui">OpenAI uyumlu</text>
  <text x="320" y="95" text-anchor="middle" font-size="11" font-weight="700" fill="#186399" font-family="system-ui">API</text>
  <text x="320" y="113" text-anchor="middle" font-size="9" fill="#1C3247" font-family="system-ui">/v1/chat/completions</text>
  <line x1="377" y1="92" x2="387" y2="92" stroke="#5D7789" stroke-width="1.5" marker-end="url(#ks1-ok)"/>
  <rect x="388" y="56" width="112" height="72" rx="8" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
  <text x="444" y="80" text-anchor="middle" font-size="11" font-weight="700" fill="#186399" font-family="system-ui">Çıkarım motoru</text>
  <text x="444" y="98" text-anchor="middle" font-size="9" fill="#1C3247" font-family="system-ui">toplu işleme,</text>
  <text x="444" y="111" text-anchor="middle" font-size="9" fill="#1C3247" font-family="system-ui">KV önbelleği</text>
  <line x1="501" y1="92" x2="511" y2="92" stroke="#5D7789" stroke-width="1.5" marker-end="url(#ks1-ok)"/>
  <rect x="512" y="56" width="112" height="72" rx="8" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
  <text x="568" y="80" text-anchor="middle" font-size="11" font-weight="700" fill="#25804C" font-family="system-ui">Ağırlıklar</text>
  <text x="568" y="95" text-anchor="middle" font-size="11" font-weight="700" fill="#25804C" font-family="system-ui">+ GPU</text>
  <text x="568" y="113" text-anchor="middle" font-size="9" fill="#1C3247" font-family="system-ui">bellek ve bant</text>
  <rect x="264" y="150" width="360" height="40" rx="8" fill="#FFFFFF" stroke="#186399" stroke-width="1.5" stroke-dasharray="5 3"/>
  <text x="444" y="168" text-anchor="middle" font-size="10" font-weight="700" fill="#186399" font-family="system-ui">API kullanınca: sağlayıcının işi</text>
  <text x="444" y="182" text-anchor="middle" font-size="9" fill="#1C3247" font-family="system-ui">sen yalnız gecikmeyi ve faturayı görürsün</text>
  <rect x="16" y="150" width="236" height="40" rx="8" fill="#FFFFFF" stroke="#1C3247" stroke-width="1.5" stroke-dasharray="5 3"/>
  <text x="134" y="168" text-anchor="middle" font-size="10" font-weight="700" fill="#1C3247" font-family="system-ui">Her durumda senin işin</text>
  <text x="134" y="182" text-anchor="middle" font-size="9" fill="#1C3247" font-family="system-ui">bu program bu kısmı anlatır</text>
  <rect x="16" y="206" width="608" height="36" rx="8" fill="#FBE9E6" stroke="#BE4433" stroke-width="1.5"/>
  <text x="320" y="229" text-anchor="middle" font-size="10.5" font-weight="700" fill="#BE4433" font-family="system-ui">Self-host edince beş katmanın beşi de senin: nöbet, güncelleme, kapasite, arıza</text>
</svg>
```

Mimari açıdan en önemli karar üçüncü katmandadır: **uygulama motoru değil, OpenAI uyumlu sözleşmeyi
tanır.** Böylece bugün bir API sağlayıcısı, yarın kendi vLLM sunucun, öbür gün başka bir motor aynı
sözleşmenin arkasına geçebilir. Bu, Hafta 9'daki port ve adaptör fikrinin LLM'deki karşılığıdır.

## 2. Bir isteğin yolculuğu: prefill ve decode
Bir istek motora geldiğinde iki çok farklı aşamadan geçer. Bu ayrımı anlamak, bu metnin geri kalanını
anlamanın anahtarıdır.

- **Prefill (girdiyi işleme):** Prompt'un tamamı, örneğin 2.000 token, **tek seferde ve paralel** işlenir.
  Model her token için bir ara sonuç hesaplar ve bunu **KV önbelleğine (KV cache)** yazar. Sonunda ilk
  token çıkar. Bu aşama GPU'nun hesaplama gücüyle sınırlıdır (compute-bound): yapılacak çarpma çok, GPU
  dolu dolu çalışır.
- **Decode (token üretme):** Sonra model **her adımda tek bir token** üretir. Her adımda bütün ağırlıkları
  bellekten okumak zorundadır, ama yaptığı hesap azdır. Bu aşama bellek bant genişliğiyle sınırlıdır
  (memory-bandwidth-bound): GPU çoğu zaman veri beklerken boş durur.

Bu iki aşama, [`llm-uretim-yolu.md`](llm-uretim-yolu.md) §1'deki iki ölçüye doğrudan karşılık gelir:
**TTFT (ilk token süresi)** büyük ölçüde prefill'in süresidir; **token arası gecikme (ITL, inter-token
latency)** ise bir decode adımının süresidir. Uzun prompt TTFT'yi büyütür; büyük model ITL'yi büyütür.

Aşağıdaki sahnede bir isteğin yolculuğunu ve aynı GPU'ya ikinci bir istek geldiğinde ne olduğunu adım
adım izle.

```sahne
baslik: Bir isteğin GPU'daki yolculuğu
onek: sunucu
---
<svg viewBox="0 0 640 300" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Zaman çizelgesi: İstek A önce prefill ile işlenir, ilk token TTFT sonunda çıkar, sonra her adımda bir token üretilir ve KV önbelleği büyür. İstek B gelince A'nın üretimiyle aynı adımlarda işlenir; A bitince boşalan bellek sayfalarına İstek C girer">
  <defs>
    <marker id="sunucu-ok" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#5D7789"/></marker>
  </defs>
  <text x="320" y="20" text-anchor="middle" font-size="13" font-weight="700" fill="#1C3247" font-family="system-ui">Zaman soldan sağa akar</text>
  <line x1="90" y1="288" x2="626" y2="288" stroke="#9DB4C6" stroke-width="1.2" marker-end="url(#sunucu-ok)"/>
  <text x="626" y="282" text-anchor="end" font-size="9" fill="#5D7789" font-family="system-ui">zaman</text>

  <g id="sunucu-adim-1">
    <text x="16" y="94" text-anchor="start" font-size="11" font-weight="700" fill="#1C3247" font-family="system-ui">İstek A</text>
    <rect x="90" y="70" width="60" height="40" rx="6" fill="#FFFFFF" stroke="#1C3247" stroke-width="1.5"/>
    <text x="120" y="88" text-anchor="middle" font-size="9" fill="#1C3247" font-family="system-ui">2.000</text>
    <text x="120" y="100" text-anchor="middle" font-size="9" fill="#1C3247" font-family="system-ui">token</text>
  </g>

  <g id="sunucu-adim-2">
    <rect x="154" y="70" width="112" height="40" rx="6" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
    <text x="210" y="94" text-anchor="middle" font-size="11" font-weight="700" fill="#186399" font-family="system-ui">Prefill A</text>
    <text x="264" y="126" text-anchor="end" font-size="9" fill="#186399" font-family="system-ui">tek seferde, hesap sınırlı</text>
  </g>

  <g id="sunucu-adim-3">
    <line x1="92" y1="58" x2="266" y2="58" stroke="#BE4433" stroke-width="1.5" marker-end="url(#sunucu-ok)"/>
    <text x="178" y="50" text-anchor="middle" font-size="10" font-weight="700" fill="#BE4433" font-family="system-ui">TTFT</text>
    <text x="270" y="50" text-anchor="start" font-size="9" fill="#BE4433" font-family="system-ui">ilk token çıktı</text>
  </g>

  <g id="sunucu-adim-4">
    <rect x="270" y="70" width="20" height="40" rx="3" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
    <rect x="294" y="70" width="20" height="40" rx="3" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
    <rect x="318" y="70" width="20" height="40" rx="3" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
    <rect x="342" y="70" width="20" height="40" rx="3" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
    <rect x="366" y="70" width="20" height="40" rx="3" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
    <text x="274" y="126" text-anchor="start" font-size="9" fill="#25804C" font-family="system-ui">decode: adım başına 1 token</text>
    <text x="304" y="66" text-anchor="middle" font-size="9" font-weight="700" fill="#25804C" font-family="system-ui">ITL</text>
  </g>

  <g id="sunucu-adim-5">
    <text x="16" y="244" text-anchor="start" font-size="10" font-weight="700" fill="#1C3247" font-family="system-ui">A'nın KV</text>
    <text x="16" y="257" text-anchor="start" font-size="10" font-weight="700" fill="#1C3247" font-family="system-ui">önbelleği</text>
    <rect x="154" y="230" width="112" height="28" rx="4" fill="#EAF1F7" stroke="#186399" stroke-width="1.2"/>
    <text x="210" y="248" text-anchor="middle" font-size="9" fill="#186399" font-family="system-ui">prompt'un 2.000 satırı</text>
    <rect x="270" y="230" width="116" height="28" rx="4" fill="#E9F4EE" stroke="#25804C" stroke-width="1.2"/>
    <text x="328" y="248" text-anchor="middle" font-size="9" fill="#25804C" font-family="system-ui">her token +1 satır</text>
  </g>

  <g id="sunucu-adim-6">
    <text x="16" y="164" text-anchor="start" font-size="11" font-weight="700" fill="#1C3247" font-family="system-ui">İstek B</text>
    <rect x="390" y="140" width="74" height="40" rx="6" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
    <text x="427" y="164" text-anchor="middle" font-size="10" font-weight="700" fill="#186399" font-family="system-ui">Prefill B</text>
    <rect x="390" y="70" width="20" height="40" rx="3" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
    <rect x="414" y="70" width="20" height="40" rx="3" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
    <rect x="438" y="70" width="20" height="40" rx="3" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
    <rect x="468" y="140" width="20" height="40" rx="3" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
    <rect x="492" y="140" width="20" height="40" rx="3" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
    <rect x="516" y="140" width="20" height="40" rx="3" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
    <rect x="540" y="140" width="20" height="40" rx="3" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
    <rect x="564" y="140" width="20" height="40" rx="3" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
    <text x="500" y="200" text-anchor="middle" font-size="9" fill="#1C3247" font-family="system-ui">A ve B aynı adımlarda birlikte işlenir</text>
  </g>

  <g id="sunucu-adim-7">
    <text x="462" y="64" text-anchor="middle" font-size="9" font-weight="700" fill="#5D7789" font-family="system-ui">A bitti</text>
    <rect x="490" y="70" width="70" height="40" rx="6" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.5"/>
    <text x="525" y="94" text-anchor="middle" font-size="10" font-weight="700" fill="#A86300" font-family="system-ui">Prefill C</text>
    <rect x="390" y="230" width="230" height="28" rx="4" fill="#FFFFFF" stroke="#C77A17" stroke-width="1.2" stroke-dasharray="4 3"/>
    <text x="505" y="248" text-anchor="middle" font-size="9" fill="#A86300" font-family="system-ui">A'nın sayfaları serbest, C'ye verildi</text>
  </g>
</svg>
---
1. **İstek gelir:** İstek A, 2.000 token'lık bir prompt'la motorun kuyruğuna girer. Prompt'un içinde sistem talimatı, sohbet geçmişi ve kullanıcının sorusu vardır.
2. **Prefill:** Motor 2.000 token'ın hepsini tek bir geçişte, paralel işler. Bu aşamada GPU'nun hesap gücü darboğazdır; prompt iki katına çıkarsa bu blok da kabaca iki katına uzar.
3. **İlk token, TTFT:** Prefill biter bitmez ilk token çıkar. Kullanıcının "cevap gelmeye başladı" dediği an budur. Kuyrukta beklenen süre de TTFT'ye eklenir.
4. **Decode, ITL:** Sonrasında model her adımda tek bir token üretir. Her adımda bütün ağırlıkları bellekten okur; darboğaz bellek bant genişliğidir. İki adım arasındaki süre token arası gecikmedir (ITL).
5. **KV önbelleği büyür:** Prefill, prompt'un her token'ı için KV önbelleğine bir satır yazmıştı. Decode'da üretilen her yeni token bir satır daha ekler. Uzun bir sohbet, GPU belleğinde uzun bir KV kuyruğu demektir.
6. **İkinci istek, aynı adımlar:** İstek B gelir. Motor A'nın bitmesini beklemez; B'nin prefill'ini ve sonra decode'unu A'nın decode adımlarıyla aynı geçişlere katar. Ağırlıklar bir kez okunur, iki isteğe birden hizmet eder. Buna sürekli toplu işleme (continuous batching) denir.
7. **Biten çıkar, yenisi girer:** A bitince KV önbelleğindeki sayfaları serbest kalır. Motorun zamanlayıcısı (scheduler) bir sonraki adımda bekleyen İstek C'yi içeri alır ve boşalan sayfaları ona verir. Bunu kolaylaştıran PagedAttention'dır: KV önbelleğini sabit boyutlu sayfalara böler, böylece bellek parçalanmadan yeniden kullanılır.
```

### 2.1 Kâğıt üstünde hız tahmini
Decode bellekle sınırlı olduğu için hızına kaba bir üst sınır koymak kolaydır: **bir decode adımı, en az
ağırlıkların toplam boyutunu bellek bant genişliğine bölmek kadar sürer.**

Örnek: 8 milyar parametreli bir model 16 bitlik (FP16) sayılarla yaklaşık 16 GB tutar. NVIDIA L4 kartının
veri sayfasındaki bellek bant genişliği 300 GB/s'dir. 16 / 300 ≈ 0,053 saniye: tek kullanıcıyla adım
başına **en az 53 ms**, yani saniyede en fazla 19 token civarı. Gerçek sayı bundan biraz daha kötüdür,
çünkü KV önbelleği de her adımda okunur.

Bu basit hesap iki önemli sonuç verir:
- **Toplu işleme neredeyse bedavadır.** 16 kullanıcının token'ını aynı adımda üretmek için ağırlıklar yine
  bir kez okunur. Kullanıcı başına hız biraz düşer, toplam üretim (throughput) birkaç kat artar. Bu yüzden
  bir LLM sunucusunun asıl verimi eşzamanlı kullanıcı sayısından gelir.
- **Modeli küçültmek decode'u da hızlandırır.** Ağırlıkları 4 bite indirirsen (§6) okunacak veri 4 GB'a
  düşer; aynı hesapla üst sınır adım başına 13 ms civarına iner. Nicemleme yalnız bellek kazandırmaz, hız da
  kazandırır.

Prefill için de benzer bir hesap var: bir token'ı işlemek kabaca **2 × parametre sayısı** kadar kayan nokta
işlemi (FLOP) ister. 8B model ve 2.000 token'lık prompt için bu 32 trilyon işlem eder. L4'ün FP16'da
seyreklik (sparsity) kullanmadan verdiği yaklaşık 121 TFLOPS ile teorik alt sınır çeyrek saniyenin biraz
üstündedir; gerçekte daha uzun sürer. Bu sayıların amacı kesin sonuç değil, **büyüklük sırası**dır: "bu kart
bu işe yarım saniyede mi, beş saniyede mi cevap verir?" sorusunu ölçmeden önce cevaplamak.

## 3. Bellek hesabı: model GPU'ya sığar mı?
Self-host kararlarının çoğu tek bir soruda düğümlenir: **GPU belleği yetiyor mu?** Bellek iki büyük kaleme
ayrılır.

**1) Ağırlık belleği:**

```text
ağırlık belleği = parametre sayısı × parametre başına bayt
```

FP16 ve BF16'da parametre başına 2 bayt, FP8 ve INT8'de 1 bayt, INT4'te yarım bayt. 8 milyar parametre
FP16'da yaklaşık 16 GB, INT4'te yaklaşık 4 GB eder (pratikte biraz fazlası, çünkü bazı katmanlar
küçültülmez).

**2) KV önbelleği:**

```text
token başına KV = 2 × katman sayısı × KV head sayısı × head boyutu × bayt
```

Baştaki 2, K (key) ve V (value) için ayrı ayrı saklanan iki tablodan gelir. Bu sayıların hepsi modelin
yapılandırma dosyasında (`config.json`) yazar.

**Çözümlü örnek:** Llama 3.1 8B'nin yapılandırmasında 32 katman, 8 KV head ve 128 head boyutu vardır. FP16 ile:

```text
token başına KV = 2 × 32 × 8 × 128 × 2 bayt = 131.072 bayt = 128 KB
8.192 token'lık bir istek  = 8.192 × 128 KB ≈ 1 GB
128.000 token'lık bir istek ≈ 16 GB
```

Son satıra dikkat: bu model 128 bin token'lık bağlamı destekler, ama tek bir kullanıcı o bağlamı tam
doldurursa KV önbelleği **modelin kendisi kadar** yer tutar. "Model 128K bağlam destekliyor" cümlesi
"benim GPU'm 128K bağlamı kaldırır" demek değildir. Motorlarda bu yüzden bağlam üst sınırı ayarı vardır
(vLLM'de `--max-model-len`).

Şimdi 24 GB'lık bir L4 kartına bakalım. vLLM varsayılan olarak GPU belleğinin %90'ını kullanır
(`--gpu-memory-utilization 0.9`), yani 21,6 GB. Ara hesaplar ve çalışma alanı için 1,5 GB ayırdığımızı
varsayalım (gerçek değer modele ve motora göre değişir; motor açılışta kendisi ölçer):

```svg
<svg viewBox="0 0 640 300" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="GPU belleği bütçesi. L4 24 GB üzerinde FP16 8B model: ağırlık 16 GB, KV için yaklaşık 4 GB kalır. Aynı model INT4 ile: ağırlık yaklaşık 5,5 GB, KV için yaklaşık 14,6 GB kalır. T4 16 GB üzerinde FP16 8B model sığmaz">
  <text x="320" y="24" text-anchor="middle" font-size="13" font-weight="700" fill="#1C3247" font-family="system-ui">8B model, GPU belleği bütçesi (1 GB = 20 piksel)</text>
  <text x="16" y="72" text-anchor="start" font-size="10" font-weight="700" fill="#1C3247" font-family="system-ui">L4 24 GB</text>
  <text x="16" y="86" text-anchor="start" font-size="9" fill="#5D7789" font-family="system-ui">FP16 ağırlık</text>
  <rect x="130" y="60" width="322" height="34" rx="4" fill="#EAF1F7" stroke="#186399" stroke-width="1.2"/>
  <text x="291" y="81" text-anchor="middle" font-size="10" fill="#186399" font-family="system-ui">ağırlık 16,1 GB</text>
  <rect x="452" y="60" width="30" height="34" fill="#F3F4F6" stroke="#9CA3AF" stroke-width="1"/>
  <rect x="482" y="60" width="80" height="34" fill="#E9F4EE" stroke="#25804C" stroke-width="1.2"/>
  <text x="522" y="81" text-anchor="middle" font-size="9.5" font-weight="700" fill="#25804C" font-family="system-ui">KV 4 GB</text>
  <rect x="562" y="60" width="48" height="34" rx="4" fill="#FFFFFF" stroke="#9CA3AF" stroke-width="1" stroke-dasharray="3 3"/>
  <text x="586" y="81" text-anchor="middle" font-size="9" fill="#5D7789" font-family="system-ui">%10</text>
  <text x="482" y="110" text-anchor="start" font-size="9" fill="#25804C" font-family="system-ui">8K'lık 3-4 istek</text>

  <text x="16" y="142" text-anchor="start" font-size="10" font-weight="700" fill="#1C3247" font-family="system-ui">L4 24 GB</text>
  <text x="16" y="156" text-anchor="start" font-size="9" fill="#5D7789" font-family="system-ui">INT4 ağırlık</text>
  <rect x="130" y="130" width="110" height="34" rx="4" fill="#EAF1F7" stroke="#186399" stroke-width="1.2"/>
  <text x="185" y="151" text-anchor="middle" font-size="9.5" fill="#186399" font-family="system-ui">ağırlık ~5,5</text>
  <rect x="240" y="130" width="30" height="34" fill="#F3F4F6" stroke="#9CA3AF" stroke-width="1"/>
  <rect x="270" y="130" width="292" height="34" fill="#E9F4EE" stroke="#25804C" stroke-width="1.2"/>
  <text x="416" y="151" text-anchor="middle" font-size="10" font-weight="700" fill="#25804C" font-family="system-ui">KV ~14,6 GB</text>
  <rect x="562" y="130" width="48" height="34" rx="4" fill="#FFFFFF" stroke="#9CA3AF" stroke-width="1" stroke-dasharray="3 3"/>
  <text x="586" y="151" text-anchor="middle" font-size="9" fill="#5D7789" font-family="system-ui">%10</text>
  <text x="270" y="180" text-anchor="start" font-size="9" fill="#25804C" font-family="system-ui">8K'lık yaklaşık 13 istek</text>

  <text x="16" y="212" text-anchor="start" font-size="10" font-weight="700" fill="#1C3247" font-family="system-ui">T4 16 GB</text>
  <text x="16" y="226" text-anchor="start" font-size="9" fill="#5D7789" font-family="system-ui">FP16 ağırlık</text>
  <rect x="130" y="200" width="320" height="34" rx="4" fill="#FFFFFF" stroke="#1C3247" stroke-width="1.5"/>
  <rect x="130" y="206" width="322" height="22" rx="3" fill="#FBE9E6" stroke="#BE4433" stroke-width="1.2"/>
  <text x="291" y="221" text-anchor="middle" font-size="9.5" fill="#BE4433" font-family="system-ui">ağırlık 16,1 GB</text>
  <text x="462" y="221" text-anchor="start" font-size="10" font-weight="700" fill="#BE4433" font-family="system-ui">sığmaz</text>

  <rect x="130" y="258" width="14" height="12" fill="#EAF1F7" stroke="#186399" stroke-width="1"/>
  <text x="150" y="268" text-anchor="start" font-size="9" fill="#1C3247" font-family="system-ui">ağırlık</text>
  <rect x="210" y="258" width="14" height="12" fill="#F3F4F6" stroke="#9CA3AF" stroke-width="1"/>
  <text x="230" y="268" text-anchor="start" font-size="9" fill="#1C3247" font-family="system-ui">çalışma alanı (varsayım 1,5 GB)</text>
  <rect x="400" y="258" width="14" height="12" fill="#E9F4EE" stroke="#25804C" stroke-width="1"/>
  <text x="420" y="268" text-anchor="start" font-size="9" fill="#1C3247" font-family="system-ui">KV önbelleği</text>
  <rect x="500" y="258" width="14" height="12" fill="#FFFFFF" stroke="#9CA3AF" stroke-width="1" stroke-dasharray="3 3"/>
  <text x="520" y="268" text-anchor="start" font-size="9" fill="#1C3247" font-family="system-ui">motorun ayırmadığı</text>
</svg>
```

Tablodan okunacak üç ders:
- **FP16'da L4 dar gelir:** Model sığar ama KV için 4 GB kalır. Her biri 8.192 token'ı tam dolduran
  istekler düşünülürse aynı anda 3-4 tanesi. Gerçek istekler çoğu zaman daha kısa olduğu için pratikte daha
  fazla kullanıcıya yeter, ama uzun belgeli bir RAG sistemi için dardır.
- **INT4 aynı kartı başka bir makineye çevirir:** Ağırlık küçülünce KV'ye üç kat yer açılır. Bellek
  kapasitesi, sunabildiğin eşzamanlı kullanıcı sayısı demektir.
- **T4'te FP16 8B hiç olmaz:** 16 GB'lık karta 16 GB'lık ağırlık sığmaz. Çıkış yolları: modeli nicemlemek
  ya da daha küçük bir model seçmek.

Kartlar hakkında bir not daha: T4 eski (Turing) mimaridir ve **BF16'yı desteklemez**; BF16 için eğitilmiş bir
modeli T4'te FP16'ya çevirerek çalıştırırsın. FP8 ise yalnız yeni nesil kartlarda (L4'ün Ada mimarisi ve
H100 gibi Hopper kartları) donanımla hızlanır. 80 GB'lık bir A100 aynı 8B modeli FP16'da rahatça taşır ve
KV için 50 GB'tan fazla yer bırakır; ama saatlik kirası da buna göredir.

## 4. Model kartını okumak
Açık ağırlıklı bir modelin sayfasında (model card) mimar için önemli olan beş satır vardır:

| Satır | Ne söyler? | Neden önemli? |
|---|---|---|
| Parametre sayısı | Modelin büyüklüğü (8B, 70B) | Ağırlık belleğini ve decode hızını doğrudan belirler |
| Dense mi MoE mi? | Her token'da bütün ağırlıklar mı, bir kısmı mı çalışır | Bellek ile hız farklı hesaplanır (aşağıda) |
| GQA | Kaç sorgu (query) head'inin bir KV head'i paylaştığı | KV önbelleğini küçültür |
| Bağlam penceresi | En fazla kaç token | KV önbelleğinin tavanı, kalite garantisi değil |
| Lisans | Apache 2.0, MIT ya da modele özel lisans | Ticari kullanım hakkı ve koşulları |

**Dense ve MoE:** Dense (yoğun) modelde her token için bütün parametreler çalışır. **MoE (Mixture of
Experts, uzman karışımı)** modelde ise her katmanda birkaç "uzman" vardır ve her token için yalnız birkaçı
seçilir. Örneğin Mixtral 8x7B'nin toplam 46,7 milyar parametresi vardır ama her token için yaklaşık 12,9
milyarı çalışır. Mimar için çeviri şudur: **bellek toplam parametreye göre, hız etkin (aktif) parametreye
göre hesaplanır.** MoE büyük bir modelin kalitesini küçük bir modelin hızına yaklaştırır, ama belleği
küçültmez.

**GQA (Grouped-Query Attention, gruplu sorgu dikkati):** Eski modellerde her sorgu head'inin kendi K ve V
tablosu vardı. GQA'da birkaç sorgu head'i bir KV head'ini paylaşır. Llama 3.1 8B'de 32 sorgu head'ine
karşılık 8 KV head vardır; KV önbelleği bu yüzden eski düzene göre dört kat küçüktür. §3'teki formülde
"KV head sayısı" yazmamızın nedeni budur: sorgu head sayısını yazarsan belleği dört kat fazla bulursun.

**Lisans:** "Açık ağırlıklı" demek "istediğin gibi kullan" demek değildir. Mistral 7B Apache 2.0 ile gelir;
Llama ailesi ise Meta'nın kendi topluluk lisansıyla gelir, indirmeden önce koşulları kabul etmen istenir
(gated model). Ticari bir üründe hangi lisansın ne şart koştuğunu hukuk birimine sormadan model seçme.

## 5. Toplu işleme: aynı GPU'da çok kullanıcı
§2.1'de gördük: decode'da ağırlıkları okumak pahalı, aynı anda birçok isteğe hizmet etmek ucuz. Asıl soru,
istekleri nasıl bir araya getireceğin.

```svg
<svg viewBox="0 0 640 300" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Statik ve sürekli toplu işleme karşılaştırması. Statikte dört istek birlikte başlar, kısa olanlar bitince yerleri en uzun istek bitene kadar boş kalır. Süreklide biten isteğin yerine bir sonraki adımda yeni istek girer, boşluk kalmaz">
  <text x="320" y="22" text-anchor="middle" font-size="13" font-weight="700" fill="#1C3247" font-family="system-ui">Aynı dört satır, iki yöntem</text>
  <text x="16" y="48" text-anchor="start" font-size="10.5" font-weight="700" fill="#BE4433" font-family="system-ui">Statik toplu işleme (static batching)</text>
  <rect x="110" y="58" width="160" height="20" rx="3" fill="#EAF1F7" stroke="#186399" stroke-width="1"/>
  <text x="190" y="72" text-anchor="middle" font-size="9" fill="#186399" font-family="system-ui">A</text>
  <rect x="270" y="58" width="240" height="20" rx="3" fill="#F3F4F6" stroke="#9CA3AF" stroke-width="1" stroke-dasharray="3 3"/>
  <text x="390" y="72" text-anchor="middle" font-size="9" fill="#5D7789" font-family="system-ui">boş bekler</text>
  <rect x="110" y="82" width="400" height="20" rx="3" fill="#EAF1F7" stroke="#186399" stroke-width="1"/>
  <text x="310" y="96" text-anchor="middle" font-size="9" fill="#186399" font-family="system-ui">B (en uzun)</text>
  <rect x="110" y="106" width="240" height="20" rx="3" fill="#EAF1F7" stroke="#186399" stroke-width="1"/>
  <text x="230" y="120" text-anchor="middle" font-size="9" fill="#186399" font-family="system-ui">C</text>
  <rect x="350" y="106" width="160" height="20" rx="3" fill="#F3F4F6" stroke="#9CA3AF" stroke-width="1" stroke-dasharray="3 3"/>
  <text x="430" y="120" text-anchor="middle" font-size="9" fill="#5D7789" font-family="system-ui">boş bekler</text>
  <rect x="110" y="130" width="120" height="20" rx="3" fill="#EAF1F7" stroke="#186399" stroke-width="1"/>
  <text x="170" y="144" text-anchor="middle" font-size="9" fill="#186399" font-family="system-ui">D</text>
  <rect x="230" y="130" width="280" height="20" rx="3" fill="#F3F4F6" stroke="#9CA3AF" stroke-width="1" stroke-dasharray="3 3"/>
  <text x="370" y="144" text-anchor="middle" font-size="9" fill="#5D7789" font-family="system-ui">boş bekler</text>
  <rect x="510" y="58" width="80" height="92" rx="3" fill="#FBF0DE" stroke="#C77A17" stroke-width="1"/>
  <text x="550" y="100" text-anchor="middle" font-size="9" fill="#A86300" font-family="system-ui">yeni toplu</text>
  <text x="550" y="113" text-anchor="middle" font-size="9" fill="#A86300" font-family="system-ui">iş ancak</text>
  <text x="550" y="126" text-anchor="middle" font-size="9" fill="#A86300" font-family="system-ui">şimdi</text>

  <text x="16" y="186" text-anchor="start" font-size="10.5" font-weight="700" fill="#25804C" font-family="system-ui">Sürekli toplu işleme (continuous batching)</text>
  <rect x="110" y="196" width="160" height="20" rx="3" fill="#EAF1F7" stroke="#186399" stroke-width="1"/>
  <text x="190" y="210" text-anchor="middle" font-size="9" fill="#186399" font-family="system-ui">A</text>
  <rect x="270" y="196" width="320" height="20" rx="3" fill="#E9F4EE" stroke="#25804C" stroke-width="1"/>
  <text x="430" y="210" text-anchor="middle" font-size="9" fill="#25804C" font-family="system-ui">E hemen girer</text>
  <rect x="110" y="220" width="400" height="20" rx="3" fill="#EAF1F7" stroke="#186399" stroke-width="1"/>
  <text x="310" y="234" text-anchor="middle" font-size="9" fill="#186399" font-family="system-ui">B</text>
  <rect x="510" y="220" width="80" height="20" rx="3" fill="#E9F4EE" stroke="#25804C" stroke-width="1"/>
  <text x="550" y="234" text-anchor="middle" font-size="9" fill="#25804C" font-family="system-ui">H</text>
  <rect x="110" y="244" width="240" height="20" rx="3" fill="#EAF1F7" stroke="#186399" stroke-width="1"/>
  <text x="230" y="258" text-anchor="middle" font-size="9" fill="#186399" font-family="system-ui">C</text>
  <rect x="350" y="244" width="240" height="20" rx="3" fill="#E9F4EE" stroke="#25804C" stroke-width="1"/>
  <text x="470" y="258" text-anchor="middle" font-size="9" fill="#25804C" font-family="system-ui">G</text>
  <rect x="110" y="268" width="120" height="20" rx="3" fill="#EAF1F7" stroke="#186399" stroke-width="1"/>
  <text x="170" y="282" text-anchor="middle" font-size="9" fill="#186399" font-family="system-ui">D</text>
  <rect x="230" y="268" width="360" height="20" rx="3" fill="#E9F4EE" stroke="#25804C" stroke-width="1"/>
  <text x="410" y="282" text-anchor="middle" font-size="9" fill="#25804C" font-family="system-ui">F</text>
</svg>
```

- **Statik toplu işleme:** Dört istek birlikte başlar ve toplu iş en uzun istek bitene kadar sürer. Kısa
  cevaplar erken biter, yerleri boş kalır, kuyrukta bekleyen yeni istekler de beklemeye devam eder.
- **Sürekli toplu işleme:** Motor her decode adımında toplu işin üyelerini yeniden düzenler. Biten istek
  çıkar, bekleyen istek bir sonraki adımda girebilir. vLLM, SGLang ve TensorRT-LLM gibi sunucu motorlarının hepsi
  bunu yapar; llama.cpp'nin sunucusu da paralel yuvalarla (slot) benzer bir düzen kurar.

Sürekli toplu işlemeyi mümkün kılan birkaç teknik daha var. Adlarını duyduğunda ne olduklarını bil:
- **PagedAttention:** KV önbelleğini işletim sistemindeki sanal bellek gibi sabit boyutlu sayfalara böler.
  Eski yöntemde her isteğe en uzun ihtimale göre tek parça bellek ayrılır, büyük kısmı boşa giderdi.
  Sayfalama bu israfı büyük ölçüde kaldırır ve aynı GPU'ya daha çok istek sığdırır. vLLM bu fikirle doğdu
  (Kwon vd., 2023).
- **Prefix caching (ortak önek önbelleği):** Birçok istek aynı başlangıcı paylaşır: aynı sistem prompt'u,
  aynı belge. Motor bu ortak kısmın KV önbelleğini saklar ve bir dahaki istekte prefill'i yeniden yapmaz.
  TTFT ve hesap birlikte düşer. Şartı, ortak kısmın **prompt'un en başında ve birebir aynı** olmasıdır.
  Hafta 8 Gün 4'teki prompt önbelleği sahnesi bunun API sağlayıcısındaki karşılığıdır.
- **Chunked prefill (parçalı prefill):** Çok uzun bir prompt'un prefill'i tek blok hâlinde çalışırsa, o
  sırada token üretmekte olan diğer kullanıcılar bekler ve ITL'leri sıçrar. Motor uzun prefill'i parçalara
  böler ve decode adımlarının arasına serpiştirir.
- **Speculative decoding (tahminli üretim):** Küçük ve hızlı bir "taslak" model birkaç token önerir, büyük
  model hepsini tek geçişte doğrular; kabul edilenler kalır. Doğru kurulduğunda çıktının dağılımı değişmez,
  yalnız hızlanır (Leviathan vd., 2023). Kazanç, taslağın ne sıklıkla tuttuğuna bağlıdır ve GPU zaten
  kalabalık toplu işlerle doluyken azalır.

**İki ayar, bir ödünleşim:** vLLM'de `--max-num-seqs` aynı anda işlenecek en fazla istek sayısını,
`--max-num-batched-tokens` bir adımda işlenecek en fazla token sayısını sınırlar. Yükseltirsen toplam üretim
artar ama her kullanıcının ITL'si uzar; düşürürsen kullanıcı başına hız artar, kuyruk uzar. Doğru değeri
belge söylemez, **kendi yük profilinle yapılan ölçüm** söyler: [`llm-uretim-yolu.md`](llm-uretim-yolu.md) §3'teki
yük testi kuralları burada da geçerli (tek prompt'u tekrarlama; gerçek uzunluk dağılımını kullan). vLLM'in
`vllm bench serve` komutu ve GuideLLM gibi araçlar, artan yük altında gecikme ile toplam üretimin eğrisini
çıkarır. Karar o eğrinin üzerinde, SLO'nun kırıldığı noktada verilir.

## 6. Nicemleme: modeli küçültmek
Model ağırlıkları normalde 16 bitlik sayılarla saklanır. **Nicemleme (quantization)** bu sayıları daha az
bitle saklamaktır. Kazancı §3 ve §2.1'de gördük: daha az bellek, daha fazla KV yeri, daha hızlı decode.
Bedeli kalitedir ve bu bedel modele, yönteme ve göreve göre değişir.

| Biçim | Bit | Ne zaman? | Not |
|---|---|---|---|
| FP16 / BF16 | 16 | Kalite referansı, yeterli bellek varsa | T4'te BF16 yok |
| FP8 | 8 | Yeni nesil GPU'larda (Ada, Hopper) | Çoğu modelde kayıp küçük; donanım desteği şart |
| INT8 (W8A8) | 8 | Ağırlık ve ara değerler 8 bit | Geniş donanım desteği |
| INT4, yalnız ağırlık (AWQ, GPTQ) | 4 | GPU'da bellek darsa, vLLM ile | Hesap yine 16 bitte yapılır, yalnız ağırlık küçülür |
| GGUF (Q4_K_M, Q8_0 gibi) | 4-8 | llama.cpp, Ollama, CPU ve Apple Silicon | Dosya biçimi; Q4_K_M ağırlık başına yaklaşık 4,5-5 bit |

AWQ ve GPTQ, 4 bite inerken kaliteyi korumak için az bir örnek veriyle hangi ağırlıkların daha önemli
olduğunu ölçen yöntemlerdir (Lin vd., 2023; Frantar vd., 2022). Hazır nicemlenmiş modeller çoğu zaman model
deposunda zaten bulunur; kendin üreteceksen vLLM ekibinin LLM Compressor aracı ya da llama.cpp'nin
`llama-quantize` aracı kullanılır.

**KV önbelleğini de küçültebilirsin.** vLLM'de `--kv-cache-dtype fp8` ile KV önbelleği 8 bitte saklanır;
§3'teki 128 KB'lık token başına KV 64 KB'a iner ve aynı bellekte iki kat uzun bağlam ya da iki kat kullanıcı
sığar. Ağırlık nicemlemesinden bağımsız bir karardır ve kendi ölçümünü ister.

**Kaliteyi nasıl ölçersin?** "Kalite düşmedi" cümlesi bir ölçüm sonucudur, his değil:
1. Önce **nicemlemeden önceki** modelle kendi görevin üzerinde bir taban çizgisi çıkar.
2. Genel yetenek için `lm-evaluation-harness` gibi hazır bir değerlendirme aracı kullanılabilir. Ama bu
   testlerin çoğu İngilizcedir.
3. Asıl önemlisi **kendi Türkçe altın kümendir:** gerçek kullanıcı sorularından seçilmiş, doğru cevabı
   bilinen 50-200 örnek. Nicemlenmiş modeli aynı kümeyle ölç, farkı karşılaştır.
   [`evals-llm-observability.md`](evals-llm-observability.md) bu kümenin nasıl kurulacağını anlatır.
4. Ortalamaya değil, **kırılan örneklere** bak. Nicemleme kaybı ortalamada küçük görünüp belirli bir
   işte (uzun mantık zinciri, sayı, Türkçe ek yapısı) yoğunlaşabilir.

## 7. Türkçe ve tokenizer: aynı cümle, farklı fatura
Modeller metni harf ya da kelime olarak değil, **token** olarak görür. Metni token'lara bölen parçaya
**tokenizer** denir ve her model ailesinin kendi tokenizer'ı vardır. Tokenizer'lar çoğunlukla İngilizce
ağırlıklı verilerle kurulduğu için Türkçe gibi eklemeli dillerde aynı anlam **daha fazla token** tutar.

Bu metin için küçük bir ölçüm yaptık. Aynı anlamdaki iki cümle:

> Siparişiniz kargoya verildi; teslimat süresi iki ile dört iş günü arasında değişebilir. Sorularınız için
> müşteri hizmetlerimize ulaşabilirsiniz.

> Your order has been shipped; delivery may take between two and four business days. For questions, you can
> contact our customer service.

| Tokenizer | Türkçe | İngilizce | Türkçe / İngilizce |
|---|---|---|---|
| OpenAI `cl100k_base` (eski) | 57 token | 26 token | 2,2 kat |
| OpenAI `o200k_base` (yeni) | 34 token | 26 token | 1,3 kat |

Türkçe cümlede 17, İngilizcede 22 kelime var; yani kelime sayısı az olan dil daha çok token tutuyor. Aynı
Türkçe cümle, iki tokenizer arasında da 57'den 34'e iniyor. Tek bir cümleden genel bir oran çıkarılmaz,
ama yön açık ve mimar için üç sonucu var:
- **Maliyet:** API'de token başına ödersin. Türkçe trafiğin faturası, İngilizce örneklerle yapılmış bir
  hesaptan yüksek çıkar.
- **Bağlam ve bellek:** Aynı belge daha çok token, yani daha çok KV önbelleği ve daha uzun prefill demektir.
- **Model seçimi:** İki model arasında karar verirken "1M token fiyatı"nı değil, **kendi Türkçe metninin
  o modelin tokenizer'ında kaç token tuttuğunu** karşılaştır. Açık modellerin tokenizer'ı model deposunda
  durur; birkaç satır kodla kendi metnini ölçebilirsin.

## 8. Motor seçimi
Doğru motor, donanıma ve kullanıcı sayısına göre değişir. Kaba bir harita:

| Motor | Güçlü olduğu yer | Ne zaman seç? |
|---|---|---|
| vLLM | GPU'da çok kullanıcı, sürekli toplu işleme, PagedAttention, OpenAI uyumlu sunucu | Üretimde, NVIDIA (ve giderek diğer) GPU'larda varsayılan aday |
| SGLang | vLLM'e benzer; ortak önekleri paylaşan çok adımlı işlerde güçlü önbellek | Ajan ve çok adımlı prompt yoğun iş yükleri |
| TensorRT-LLM | NVIDIA kartlarında en yüksek verim için derlenmiş model | Tek donanıma bağlanmayı ve derleme adımını göze alan büyük ölçek |
| llama.cpp (llama-server) | CPU, Apple Silicon, küçük GPU; GGUF dosyaları; tek ikili dosya | Uç cihaz, dizüstü, GPU'suz sunucu, düşük kullanıcı sayısı |
| Ollama | Geliştirici makinesinde tek komutla model indirip çalıştırma | Deneme ve geliştirme; üretim yükü için değil |

Bu tabloyu okurken iki şeyi unutma:
- **Hepsi OpenAI uyumlu bir uç sunar.** §1'deki karar doğru verildiyse motoru değiştirmek uygulamanı
  değiştirmez; geliştirmede Ollama, üretimde vLLM kullanmak mümkündür.
- **Motor hızlı değişen bir alandır.** Bu tablodaki güçlü yanlar sürüm sürüm kayar. Seçimi bir blog
  karşılaştırmasıyla değil, kendi modelin ve kendi yük profilinle yapılan kısa bir ölçümle doğrula.
  Ollama hakkında ayrıntı için [`model-ve-caba.md`](model-ve-caba.md) §4.1'e bak.

Sunucuyu işletmenin geri kalanı programdaki bildik konulardır: konteyner, Kubernetes'te sağlık
yoklamaları (model yüklemesi dakikalar sürebildiği için başlangıç yoklaması, startup probe, ayrıca
önemlidir), metrikler ve alarmlar. Bunlar için [`kubernetes-temelleri.md`](kubernetes-temelleri.md) ve
[`teslimat-hatti-gozlemlenebilirlik.md`](teslimat-hatti-gozlemlenebilirlik.md) yeterlidir. LLM'e özgü iki
ek: vLLM ve llama-server `/metrics` ucundan bekleyen istek sayısını ve KV önbelleği doluluğunu verir;
**ölçekleme sinyali olarak CPU kullanımından çok bunlar** anlamlıdır, çünkü darboğaz GPU belleğidir.

## 9. Self-host mu, API mi: hesap
Karar üç eksende verilir: **veri gizliliği, maliyet, işletme yükü.** Gizlilik zorunluysa (veri dışarı
çıkamıyorsa) tartışma kısadır. Değilse maliyet hesabı gerekir:

```text
1M token maliyeti = GPU saatlik ücreti / (saniyedeki toplam token × 3.600 × doluluk) × 1.000.000
```

Varsayımsal bir örnek (sayılar bu metin için seçilmiştir, fiyat değildir): saati 1 dolara kiralanan bir GPU
dolu çalışırken saniyede 1.000 token üretiyor olsun.

- **Doluluk %100:** 1 / (1.000 × 3.600) × 1.000.000 ≈ **0,28 dolar** / 1M token.
- **Doluluk %10:** aynı hesap **2,8 dolar**. GPU'nun gece boş durduğu saatlerin parası da sana yazılır.

Formüldeki en sinsi terim **doluluktur.** API'de yalnız kullandığını ödersin; kendi GPU'nda boşta geçen
saatleri de ödersin. Buna bir de görünmeyen kalemler eklenir: nöbet, model güncellemesi, güvenlik yaması,
kapasite planı. Ayrıntılı başa baş hesabı ve FinOps bakışı için
[`finops-ai-tokenomics.md`](finops-ai-tokenomics.md), gizlilik ve uyum tarafı için
[`ai-yonetisim-uyum.md`](ai-yonetisim-uyum.md).

Akıllıca bir ara yol çoğu zaman mümkündür: hassas veri içeren işi kendi sunucundaki küçük modele,
geri kalanını API'ye gönderen bir gateway. Kendi sunucun dolduğunda ya da düştüğünde gateway bir yedeğe
düşer; ama **yedek bir dış API ise hassas veri oraya gitmemeli.** Yedek zinciri de gizlilik kuralına tabidir.

## 10. ⚠️ ZORUNLU ŞERH: hız, kalite ve maliyet vaatleri
Bu alanda satıcı ve topluluk iddiaları bol, ölçüm koşulları azdır. Dört tipik cümleyi tartalım.

**"Saniyede 10.000 token!"** Hangi sayı bu? Neredeyse her zaman **yüzlerce eşzamanlı isteğin toplam
üretimidir**, tek bir kullanıcının gördüğü hız değil. Toplam üretim arttıkça kullanıcı başına ITL ve TTFT
genelde kötüleşir. Sor: kaç eşzamanlı istek, girdi ve çıktı uzunlukları ne, hangi GPU, TTFT ve ITL'nin p95'i
kaç? Bu soruların cevabı yoksa sayı bir pazarlama sayısıdır.

**"4 bitte kalite kaybı yok."** Kimin testinde? Genellikle İngilizce, kısa cevaplı genel testlerde ve
ortalama olarak. Senin Türkçe, uzun mantık zincirli, sayı içeren işinde kayıp farklı olabilir. §6'daki
kendi altın kümen olmadan bu cümleyi kabul etme; reddetme de: ölç.

**"Self-host her zaman API'den ucuz."** Yalnız GPU dolu çalışırken ve işletme emeği hesaba katılmadığında
doğru olabilir. §9'daki doluluk terimi bu iddiayı çoğu küçük ve orta ölçekli projede tersine çevirir.
Tersi de geçerlidir: "API her zaman ucuz" da çok yüksek ve düzgün yük altında yanlışlanabilir.

**"Model 128K bağlam destekliyor."** Destek, bellekte yer olduğu anlamına gelmez (§3: tek bir 128K istek
8B modelde 16 GB KV). Ayrıca modelin uzun bağlamın ortasındaki bilgiyi iyi kullanacağının garantisi
değildir. Uzun bağlam kalitesini de kendi belgelerinle ölç.

**Bu metnin kendi sayıları için:** GPU bant genişliği ve hesap gücü veri sayfası değerleridir; gerçek
sistemler bu sınırların altında çalışır. Çalışma alanı payı (1,5 GB), saatlik GPU ücreti ve saniyedeki token
sayısı **varsayımdır.** Bu metin büyüklük sırasını öğretir; satın alma ya da kapasite kararını kendi
ölçümün verir.

## 11. Bu projede nerede duruyoruz
AI Öğretmen modeli kendisi sunmaz: modellere OpenRouter üzerinden erişir (ADR-0004), sitede de
ziyaretçinin kendi anahtarıyla. Yani bu metnin beş katmanından ilk ikisi bizde, son üçü sağlayıcıda. Yine
de metnin kavramları her gün işimize yarar:
- **TTFT'nin büyük kısmı prefill'dir.** Her AI çağrısının başına sistem kimliği prompt'u eklenir; uzadıkça
  her isteğin prefill'i ve faturası uzar. Bu yüzden o prompt kısa tutulur.
- **Sağlayıcının prompt önbelleği, prefix caching'in kendisidir.** Sabit kısım prompt'un başında ve birebir
  aynı kaldıkça ucuzlar (Hafta 8 Gün 4).
- **Türkçe token farkı faturamıza yansır.** Model seçerken Türkçe metinle ölçmek bu yüzden önemlidir.
- **Bir gün veri dışarı çıkamazsa** ilk adım bu metindeki bellek hesabıdır: hangi model, hangi kart, kaç
  kullanıcı. Uygulama OpenAI uyumlu bir sözleşmenin arkasında durduğu için geçiş, adres değişikliğiyle başlar.

### Bu programdaki ilgili kaynaklar
- [`llm-uretim-yolu.md`](llm-uretim-yolu.md): TTFT, goodput, yük testi, gateway ve yedek model zinciri;
  bu metnin API tarafındaki eşi.
- [`finops-ai-tokenomics.md`](finops-ai-tokenomics.md): token ekonomisi ve self-host başa baş hesabının
  ayrıntısı.
- [`model-ve-caba.md`](model-ve-caba.md): model seçimi, yerel model (Ollama) ödünleşimi.
- [`evals-llm-observability.md`](evals-llm-observability.md): nicemleme öncesi ve sonrası ölçüm için altın küme.
- [`kubernetes-temelleri.md`](kubernetes-temelleri.md): sağlık yoklamaları, kaynak sınırları, ölçekleme.
- [`ai-yonetisim-uyum.md`](ai-yonetisim-uyum.md): verinin dışarı çıkamadığı durumların uyum tarafı.
- [`llm-uygulama-guvenligi.md`](llm-uygulama-guvenligi.md): kendi sunucunda da geçerli olan prompt
  enjeksiyonu ve kaynak tüketimi riskleri.

## Öz-sınav (kendini test et)
1. Prefill neden hesap gücüyle, decode neden bellek bant genişliğiyle sınırlıdır? Bu fark TTFT ve ITL'ye
   nasıl yansır?
2. 300 GB/s bant genişlikli bir kartta 16 GB'lık bir modelin tek kullanıcıyla saniyede en fazla kaç token
   üretebileceğini kabaca hesapla. Aynı kartta 16 kullanıcıya hizmet etmek toplam üretimi neden artırır?
3. 32 katmanlı, 8 KV head'li, head boyutu 128 olan bir modelde FP16 ile 4.096 token'lık bir isteğin KV
   önbelleği ne kadar tutar?
4. 8B bir model FP16 ile T4 kartına neden sığmaz? İki çıkış yolu söyle.
5. Mixtral 8x7B'nin toplam 46,7, etkin 12,9 milyar parametresi var. Bellek ve hız için hangisine bakarsın?
6. Sürekli toplu işleme statik toplu işlemeden neden daha verimlidir?
7. Prefix caching'in işe yaraması için prompt nasıl kurulmalıdır? Başına tarih ekleyen bir prompt ne olur?
8. Bir satıcı "INT4'te kalite kaybı %1'in altında" diyor. Kabul etmeden önce ne yaparsın?
9. Bir GPU'yu %10 dolulukla kullanıyorsan 1M token maliyetine ne olur?
10. KVKK nedeniyle verinin dışarı çıkamadığı bir Türkçe müşteri destek asistanı için 100 eşzamanlı kullanıcı
    hedefleniyor. Motor seçimi, model boyutu ve ilk ölçüm için yol haritanı üç adımda yaz.
11. "Saniyede 10.000 token" iddiasını sınamak için hangi dört soruyu sorarsın?

### Cevaplar
1. Prefill prompt'un bütün token'larını tek geçişte paralel işler; çok hesap vardır ve GPU'nun hesap
   birimleri dolar. Decode her adımda tek token üretir ama bütün ağırlıkları yine okur; hesap az, okunacak
   veri çoktur, darboğaz bellektir. Uzun prompt TTFT'yi (prefill süresi), büyük model ITL'yi (decode adımı)
   büyütür.
2. 16 / 300 ≈ 0,053 s, yani adım başına en az 53 ms ve saniyede en fazla 19 token civarı (KV okuması
   eklenince biraz daha az). 16 kullanıcıyla ağırlıklar her adımda yine bir kez okunur, ama bu sefer 16
   token üretilir; toplam üretim birkaç kat artar, kullanıcı başına hız biraz düşer.
3. 2 × 32 × 8 × 128 × 2 bayt = 131.072 bayt (128 KB) token başına; × 4.096 = 512 MB.
4. FP16'da 8 milyar × 2 bayt ≈ 16 GB; T4'ün belleği 16 GB ve motorun çalışma alanı da gerekir. Çıkış:
   modeli 8 ya da 4 bite nicemlemek ya da daha küçük bir model seçmek.
5. Bellek için toplam parametreye (46,7 milyar: bütün uzmanlar bellekte durmalı), hız için etkin
   parametreye (12,9 milyar: her token'da çalışan kısım).
6. Statikte toplu iş en uzun istek bitene kadar sürer; kısa isteklerin yeri boş kalır ve yeni istekler
   bekler. Süreklide biten istek her adımda çıkar, bekleyen bir sonraki adımda girebilir; GPU daha dolu
   çalışır ve toplam üretim artar. Yeni isteğin bekleme süresi de genellikle kısalır, ama ne kadar
   kısalacağı yüke bağlıdır.
7. Ortak ve değişmeyen kısım (sistem prompt'u, sabit belge) en başta ve birebir aynı olmalı; değişen kısım
   (soru, tarih, kullanıcı adı) sona gelmeli. Başa tarih eklenirse önek her istekte değişir ve önbellek hiç
   tutmaz.
8. Kendi Türkçe altın kümende önce 16 bitlik modeli, sonra INT4 modeli ölçerim; ortalamaya değil, kırılan
   örneklere bakarım. Satıcının testinin dilini, görevini ve ölçüm koşulunu da sorarım.
9. Formülde doluluk paydada olduğu için maliyet 10 kat artar: %100 dolulukta 0,28 dolarsa %10'da 2,8
   dolar olur. Boşta geçen GPU saatleri de ödenir.
10. Örnek bir yol: (1) Motor olarak GPU üzerinde vLLM, çünkü 100 eşzamanlı kullanıcı sürekli toplu işleme
    ister; llama.cpp ya da Ollama bu yük için değil. (2) Model boyutunu bellek hesabıyla belirle: hedef
    bağlam uzunluğu ve eşzamanlılık için gereken KV'yi hesapla, aday modelleri (örneğin 8B FP8 ya da INT4)
    karta yerleştir. (3) Kendi Türkçe altın kümenle kaliteyi, gerçek uzunluk dağılımlı bir yük testiyle TTFT
    ve ITL'nin p95'ini ölç; SLO'yu tutan en ucuz yapılandırmayı seç. Yedek modelin de veri dışarı çıkmayacak
    şekilde kurulması gerekir.
11. Kaç eşzamanlı istekle ölçüldü? Girdi ve çıktı uzunlukları neydi? Hangi GPU ve hangi nicemleme? Bu yükte
    TTFT ve ITL'nin p95'i kaçtı?

## Kaynak ve lisans
Bu metin AI Öğretmen için yazılmış **özgün bir çalışma metnidir**; herhangi bir kitabın ya da kursun
çevirisi değildir. Konu boşluğu, Türkçe bir LLM servis geliştirme eğitiminin konu başlıklarını bu programın
içeriğiyle karşılaştırırken fark edildi; o eğitimden metin alınmadı. Teknik dayanaklar:

- vLLM belgeleri (`https://docs.vllm.ai`, Apache 2.0): `vllm serve` parametreleri, nicemleme, KV önbelleği
  veri türü, prefix caching ve ölçüm araçları.
- W. Kwon vd., *Efficient Memory Management for Large Language Model Serving with PagedAttention*, SOSP 2023.
- J. Ainslie vd., *GQA: Training Generalized Multi-Query Transformer Models from Multi-Head Checkpoints*, 2023.
- J. Lin vd., *AWQ: Activation-aware Weight Quantization for LLM Compression and Acceleration*, 2023.
- E. Frantar vd., *GPTQ: Accurate Post-Training Quantization for Generative Pre-trained Transformers*, 2022.
- Y. Leviathan vd., *Fast Inference from Transformers via Speculative Decoding*, ICML 2023.
- llama.cpp deposu (`https://github.com/ggml-org/llama.cpp`, MIT): GGUF biçimi, `llama-server`, `llama-quantize`.
- Model yapılandırmaları: Llama 3.1 8B (`config.json`), Mixtral 8x7B model kartı.
- NVIDIA T4, L4 ve A100 veri sayfaları: bellek boyutu, bant genişliği, desteklenen sayı biçimleri.
- Türkçe token ölçümü: OpenAI `tiktoken` kütüphanesi (MIT) ile bu metin için 2026-12-10'da yapıldı; §7'deki iki
  cümle ve sayılar.

Varsayımsal sayılar (çalışma alanı payı, GPU saatlik ücreti, saniyedeki token) metinde açıkça
işaretlenmiştir. Motorların varsayılan ayarları sürüme göre değişir; kullanmadan önce kendi sürümünün
belgesine bak.
