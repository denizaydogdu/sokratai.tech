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
- **Embedding (anlam vektörü):** Metni vektöre çeviren işlem/model. Anlamca yakın metinler **birbirine yakın** koordinatlar alır: "Araba bozuldu" ile "Otomobil arıza yaptı" farklı kelimelerle kurulmuştur ama yakın vektörlerdir; "Faiz oranı arttı" uzakta kalır.
- **Cosine benzerliği:** İki vektörün ne kadar aynı yöne baktığını ölçen sayı. Yakınlık kararı buradan çıkar.

Boru hattının adımları aşağıda. Her birini "açık kitap" benzetmesiyle eşleştir:

1. **Chunking (parçalama)** = *kitabı sayfalara böl.* Uzun belgeyi anlamlı küçük parçalara ayır. Tek parça yaparsan arama işe yaramaz; çok ufak parçalarsan bağlam kopar.
2. **Embedding (vektöre çevirme)** = *her sayfayı anlamını temsil eden vektöre çevir.*
3. **Vektör arama (retrieve)** = *sorunun vektörünü hesapla, en yakın k parçayı bul* (ör. en yakın 6).
4. **Re-ranking (yeniden sıralama)** = *adaylar arasından en alakalıyı öne al.* Vektör araması hızlı ama kabadır; daha titiz bir model adayları tekrar puanlar. **İsteğe bağlıdır**, küçük koleksiyonlarda atlanabilir.
5. **Bağlama yerleştirme (augment) → cevap (generate)** = *sayfaları modelin önüne koy:* "İşte kaynak metinler; cevabını BUNLARA dayandır."

Üstüne iki kritik kural:

- **Embedding modeli tutarlılığı.** Belgeler hangi modelle vektöre çevrildiyse **sorgu da aynı modelle** çevrilmelidir. Farklı modellerin ürettiği sayılar karşılaştırılamaz; karıştırırsan sistem hata vermez, sessizce alakasız sonuç döndürür. Bu yüzden embedding modelini değiştirmek, **tüm koleksiyonu yeniden indekslemek** demektir.
- **Hibrit arama.** Vektör araması anlamı yakalar, kelimeyi kaçırabilir: ürün kodu "XR-4471" ya da nadir bir özel isim aranınca anlam benzerliği işe yaramaz. Çözüm, klasik kelime aramasıyla vektör aramasını birleştirip sonuçları harmanlamaktır.

### Somut örnek
Bu projenin kendi RAG'i (ADR-0005) tam olarak bu boru hattıdır. Yalnız yerel modda çalışır (sitede kitap notları kapalıdır); kodunu ve ADR'yi depoda okuyabilirsin:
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
