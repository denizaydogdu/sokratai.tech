---
hafta: 8
gun: 1
baslik: "RAG mimarisi"
---

## Ders

### Bugün ne öğreneceksin?
Hafta 7'de RAG'ı bir benzetmeyle tanıdın: model, şirketini tanımayan zeki bir stajyer gibidir; ona belgeleri ezberletmek yerine soru gelince ilgili sayfaları açık kitap gibi önüne koyarsın. Bugün o kitabın nasıl kurulduğunu öğreniyorsun: bir belge yığınından, soruyla ilgili doğru sayfaları saniyeler içinde bulan boru hattı (pipeline). Günün sonunda beş adımı sırayla sayabilecek ve kendi ürünün için bir eskiz çizebileceksin.

### Temel kavramlar
- **RAG (Retrieval-Augmented Generation: "getirmeyle güçlendirilmiş üretim"):** Dil modeli yalnız eğitildiği metinleri bilir; senin belgelerini bilmez. RAG bu boşluğu kapatır: sistem önce belgelerin arasında soruyla ilgili parçaları arar, bulduklarını soruyla birlikte modele verir; model cevabı **onlara bakarak** üretir.
- **Vektör:** Bir metnin anlamını temsil eden sayı dizisi (ör. 768 ya da 1536 sayı). İnsana anlamsız görünür; makine için "anlam haritasındaki koordinat"tır.
- **Embedding (anlam vektörü):** Metni vektöre çeviren işlem/model. Anlamca yakın metinler **birbirine yakın** koordinatlar alır: "Araba bozuldu" ile "Otomobil arıza yaptı" farklı kelimelerle kurulmuştur ama vektörleri yakındır; "Faiz oranı arttı" uzakta kalır.
- **Cosine benzerliği:** İki vektörün ne kadar aynı yöne baktığını ölçen sayı. Yakınlık kararı buradan çıkar.

Boru hattının adımları aşağıda. Her birini "açık kitap" benzetmesiyle eşleştir:

1. **Chunking (parçalama)** = *kitabı sayfalara böl.* Uzun belgeyi anlamlı küçük parçalara ayır. Tek parça yaparsan arama işe yaramaz; çok ufak parçalarsan bağlam kopar.
2. **Embedding (vektöre çevirme)** = *her sayfayı anlamını temsil eden vektöre çevir.*
3. **Vektör arama (retrieve)** = *sorunun vektörünü hesapla, en yakın k parçayı bul* (ör. en yakın 6).
4. **Re-ranking (yeniden sıralama)** = *adaylar arasından en alakalıyı öne al.* Vektör araması hızlı ama kabadır; daha titiz bir model adayları tekrar puanlar. **İsteğe bağlıdır**, küçük koleksiyonlarda atlanabilir.
5. **Bağlama yerleştirme (augment) → cevap (generate)** = *sayfaları modelin önüne koy:* "İşte kaynak metinler; cevabını BUNLARA dayandır."

Aynı hattı bir örnek üstünde adım adım izle: bir iade politikası belgesi ve tek bir soru.

```sahne
baslik: Bir belge ve bir soru RAG hattında nasıl ilerler?
onek: rag
---
<svg viewBox="0 0 640 290" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="RAG boru hattı: belge parçalanır, parçalar vektöre çevrilir, soru da aynı modelle vektöre çevrilir, en yakın iki parça bulunur, isteğe bağlı yeniden sıralanır, prompt'a konup cevap üretilir">
  <defs>
    <marker id="rag-ok" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#5D7789"/></marker>
    <marker id="rag-ok-y" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#25804C"/></marker>
  </defs>
  <text x="320" y="24" text-anchor="middle" font-size="13" font-weight="700" fill="#1C3247" font-family="system-ui">Bir belge ve bir soru RAG hattında</text>

  <rect x="16" y="56" width="96" height="120" rx="8" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
  <text x="64" y="80" text-anchor="middle" font-size="11" font-weight="700" fill="#186399" font-family="system-ui">Belge</text>
  <text x="64" y="98" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">iade</text>
  <text x="64" y="112" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">politikası</text>
  <line x1="30" y1="132" x2="98" y2="132" stroke="#9DB4C6" stroke-width="2"/>
  <line x1="30" y1="144" x2="98" y2="144" stroke="#9DB4C6" stroke-width="2"/>
  <line x1="30" y1="156" x2="82" y2="156" stroke="#9DB4C6" stroke-width="2"/>

  <g id="rag-adim-1">
    <line x1="114" y1="116" x2="146" y2="116" stroke="#5D7789" stroke-width="1.6" marker-end="url(#rag-ok)"/>
    <rect x="150" y="56" width="86" height="30" rx="6" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.5"/>
    <rect x="150" y="101" width="86" height="30" rx="6" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.5"/>
    <rect x="150" y="146" width="86" height="30" rx="6" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.5"/>
    <text x="193" y="75" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">Parça 1</text>
    <text x="193" y="120" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">Parça 2</text>
    <text x="193" y="165" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">Parça 3</text>
  </g>

  <g id="rag-adim-2">
    <line x1="238" y1="71" x2="262" y2="71" stroke="#5D7789" stroke-width="1.4" marker-end="url(#rag-ok)"/>
    <line x1="238" y1="116" x2="262" y2="116" stroke="#5D7789" stroke-width="1.4" marker-end="url(#rag-ok)"/>
    <line x1="238" y1="161" x2="262" y2="161" stroke="#5D7789" stroke-width="1.4" marker-end="url(#rag-ok)"/>
    <rect x="266" y="56" width="112" height="30" rx="6" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.5"/>
    <rect x="266" y="101" width="112" height="30" rx="6" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.5"/>
    <rect x="266" y="146" width="112" height="30" rx="6" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.5"/>
    <text x="322" y="75" text-anchor="middle" font-size="9.5" fill="#4F46E5" font-family="ui-monospace, monospace">[0,12 · 0,80 · …]</text>
    <text x="322" y="120" text-anchor="middle" font-size="9.5" fill="#4F46E5" font-family="ui-monospace, monospace">[0,91 · 0,05 · …]</text>
    <text x="322" y="165" text-anchor="middle" font-size="9.5" fill="#4F46E5" font-family="ui-monospace, monospace">[0,15 · 0,77 · …]</text>
  </g>

  <g id="rag-adim-3">
    <rect x="16" y="214" width="196" height="40" rx="8" fill="#FFFFFF" stroke="#1C3247" stroke-width="1.5"/>
    <text x="114" y="238" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">Soru: İade süresi kaç gün?</text>
    <line x1="214" y1="234" x2="262" y2="234" stroke="#5D7789" stroke-width="1.6" marker-end="url(#rag-ok)"/>
    <text x="238" y="226" text-anchor="middle" font-size="8.5" fill="#5D7789" font-family="system-ui">aynı model</text>
    <rect x="266" y="219" width="112" height="30" rx="6" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.5" stroke-dasharray="4 3"/>
    <text x="322" y="238" text-anchor="middle" font-size="9.5" fill="#4F46E5" font-family="ui-monospace, monospace">[0,14 · 0,79 · …]</text>
  </g>

  <g id="rag-adim-4">
    <rect x="261" y="51" width="122" height="40" rx="8" fill="none" stroke="#25804C" stroke-width="2"/>
    <rect x="261" y="141" width="122" height="40" rx="8" fill="none" stroke="#25804C" stroke-width="2"/>
    <line x1="322" y1="217" x2="322" y2="185" stroke="#25804C" stroke-width="1.6" stroke-dasharray="4 3" marker-end="url(#rag-ok-y)"/>
    <path d="M380,234 C404,234 404,71 387,71" fill="none" stroke="#25804C" stroke-width="1.6" stroke-dasharray="4 3" marker-end="url(#rag-ok-y)"/>
    <text x="322" y="272" text-anchor="middle" font-size="9.5" font-weight="700" fill="#25804C" font-family="system-ui">en yakın 2 parça (k = 2)</text>
  </g>

  <g id="rag-adim-5">
    <line x1="400" y1="116" x2="414" y2="116" stroke="#5D7789" stroke-width="1.4" marker-end="url(#rag-ok)"/>
    <rect x="418" y="56" width="92" height="120" rx="8" fill="#FFFFFF" stroke="#5D7789" stroke-width="1.5" stroke-dasharray="5 4"/>
    <text x="464" y="78" text-anchor="middle" font-size="10" font-weight="700" fill="#1C3247" font-family="system-ui">Yeniden</text>
    <text x="464" y="92" text-anchor="middle" font-size="10" font-weight="700" fill="#1C3247" font-family="system-ui">sırala</text>
    <text x="464" y="116" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">1. Parça 3</text>
    <text x="464" y="132" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">2. Parça 1</text>
    <text x="464" y="160" text-anchor="middle" font-size="9" font-style="italic" fill="#5D7789" font-family="system-ui">isteğe bağlı</text>
  </g>

  <g id="rag-adim-6">
    <line x1="512" y1="116" x2="526" y2="116" stroke="#5D7789" stroke-width="1.4" marker-end="url(#rag-ok)"/>
    <rect x="530" y="56" width="98" height="120" rx="8" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
    <text x="579" y="78" text-anchor="middle" font-size="10.5" font-weight="700" fill="#25804C" font-family="system-ui">Prompt</text>
    <text x="579" y="98" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">Soru</text>
    <text x="579" y="114" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">+ Parça 3</text>
    <text x="579" y="130" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">+ Parça 1</text>
    <text x="579" y="152" text-anchor="middle" font-size="9" fill="#25804C" font-family="system-ui">Yalnız bunlara</text>
    <text x="579" y="164" text-anchor="middle" font-size="9" fill="#25804C" font-family="system-ui">dayan.</text>
    <line x1="579" y1="178" x2="579" y2="206" stroke="#5D7789" stroke-width="1.6" marker-end="url(#rag-ok)"/>
    <rect x="430" y="210" width="198" height="44" rx="8" fill="#1C3247"/>
    <text x="529" y="229" text-anchor="middle" font-size="10.5" font-weight="700" fill="#FFFFFF" font-family="system-ui">Cevap: 14 gün</text>
    <text x="529" y="245" text-anchor="middle" font-size="9.5" fill="#EAF1F7" font-family="system-ui">kaynak: Parça 3</text>
  </g>
</svg>
---
1. **Parçala (chunking):** Uzun belge, her biri tek bir konuyu anlatan küçük parçalara bölünür. Kitabı sayfalara ayırmak gibi düşün.
2. **Vektöre çevir (embedding):** Her parça aynı embedding modelinden geçer ve anlamını temsil eden bir sayı dizisi alır. Bu iş soru gelmeden önce, bir kez yapılır.
3. **Soruyu da çevir:** Kullanıcının sorusu **aynı modelle** vektöre çevrilir. Başka bir modelin ürettiği sayılar karşılaştırılamaz.
4. **Ara (retrieve):** Soru vektörüne en yakın k parça seçilir; burada k = 2. Yakınlığı cosine benzerliği ölçer: Parça 1 ile Parça 3 iade kuralını anlatıyor, Parça 2 başka bir konuyu anlatıyor.
5. **Yeniden sırala (re-ranking):** Daha titiz bir model adayları yeniden puanlar ve en alakalıyı öne alır. Bu adım isteğe bağlıdır; küçük bir koleksiyonda atlanabilir.
6. **Yerleştir ve cevapla (augment, generate):** Seçilen parçalar soruyla birlikte prompt'a konur: "Cevabını yalnız bu metinlere dayandır." Model cevabı bu parçalara bakarak üretir, kaynağını da gösterebilir.
```

Bunlara iki kritik kural eklenir:

- **Embedding modeli tutarlılığı.** Belgeler hangi modelle vektöre çevrildiyse **sorgu da aynı modelle** çevrilmelidir. Farklı modellerin ürettiği sayılar karşılaştırılamaz; karıştırırsan sistem hata vermez, sessizce alakasız sonuç döndürür. Bu yüzden embedding modelini değiştirmek, **tüm koleksiyonu yeniden indekslemek** demektir.
- **Hibrit arama.** Vektör araması anlamı yakalar, kelimeyi kaçırabilir: ürün kodu "XR-4471" ya da nadir bir özel isim aranınca anlam benzerliği işe yaramaz. Çözüm, klasik kelime aramasıyla vektör aramasını birleştirip sonuçları harmanlamaktır.

### Somut örnek
Bu projenin kendi RAG'ı (ADR-0005) tam olarak bu boru hattıdır. Yalnız yerel modda çalışır (sitede kitap notları kapalıdır); kodunu ve ADR'yi depoda okuyabilirsin:
- **Chunking:** Kitap notların `data/hafiza/kitaplar/*.md` altında not blokları hâlinde durur (~133 blok). Her blok bir "sayfa"dır. Parça sınırı olarak blok sınırı seçildi, çünkü bir bloğun özeti ve anahtar kavramları tek bir anlam bütünü taşır.
- **Embedding:** Her blok OpenRouter üzerinden `google/gemini-embedding-001` modeline gönderilip vektöre çevrilir. Yeni not eklendiği **an** vektöre çevrilir; açılışta depo boşsa hepsi toplu indekslenir.
- **Arama:** Vektörler `data/hafiza/vektor.json` içinde tutulur (Spring AI `SimpleVectorStore`, düz cosine). Soru sorulunca en yakın 6 blok döner.
- **Re-ranking:** **YOK.** ADR-0005 re-rank için ayrı bir karar yazmaz; gerekçe ölçekten çıkar. ~133 blokta düz cosine her bloğu tek tek karşılaştırır, yani vektörce en yakın blokları yaklaşık değil eksiksiz bulur (ADR-0005'teki "kesin" bu anlamdadır). Re-rank bu adayları alaka açısından daha titiz puanlardı, ama bu küçük koleksiyonda kazancı eklediği gecikme ve maliyete değmeyebilir. Milyonlarca vektörde denge tersine döner.
- **Yerleştirme:** Dönen bloklar ~6000 karakterlik sınıra kırpılıp öğretmenin prompt'una eklenir. Yani yerel modda (sitede kapalı) AI Öğretmen sana cevap verirken senin kendi kitap notlarına bakıyor.
- **Yedek yol (fallback):** Anahtar yoksa veya embedding hata verirse arama boş döner ve sistem hafta etiketine göre eşleştirmeye geçer; bu yedek yol, arama başarısız olsa da uygulamanın çalışmaya devam etmesini sağlar.

### Sık yapılan hata
- **"RAG halüsinasyonu bitirir" sanmak.** Azaltır. Yanlış parça getirilirse model o yanlışa sadık kalır; kazanç, cevabın **kaynağının gösterilebilmesi**dir.
- **Parça boyutunu düşünmeden seçmek.** Çok büyük parça alakasız metni de içeri sokar ve pencereyi doldurur; çok küçük parça cümleyi bağlamından koparır.
- **Embedding modelini sessizce değiştirmek.** Arama hata vermez ama sonuçlar işe yaramaz hâle gelir.
- **k'yı büyütmeyi kalite artışı sanmak.** Daha fazla parça = daha fazla gürültü, daha fazla token, daha yavaş cevap.

### Görevlere geçmeden önce
Eskizini beş kutuyla çiz: kaynak → chunk → embed → ara → cevapla. Her okun üstüne bir karar yaz: parça neye göre bölünüyor, hangi embedding modeli, kaç sonuç (k), re-rank var mı, hiçbir şey bulunamazsa ne oluyor. Son soru en çok atlanan ve canlıda en çok sorun çıkaran sorudur.

## Görevler
- [ ] Türkçe çalışma metnini oku ('Bu haftanın kaynakları' kutusundan; kaynak: kitap RAG bölümü)
- [ ] Kendi ürünün için 1 RAG boru hattı eskizi çiz (kaynak → chunk → embed → ara → cevapla)
  > Kaynak: iade politikası, kargo kuralları ve garanti belgeleri (Markdown). Chunk: başlık bazında, her parça tek bir kural bölümü.
  > Embed: tek embedding modeli; model değişirse bütün belgeler yeniden indekslenir.
  > Ara: en yakın 5 parça; sipariş ve ürün kodları için kelime araması da var (hibrit). Re-rank: yok, koleksiyon küçük.
  > Cevapla: parçalar "yalnız bunlara dayan" kuralıyla prompt'a eklenir, cevapta bölüm başlığı kaynak olarak gösterilir.
  > Hiçbir şey bulunamazsa: model cevap üretmez; "politikada bulunamadı" deyip talebi temsilciye aktarır.
