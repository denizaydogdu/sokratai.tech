# Faz 18: Anlatım düzeltmesi (kopuk bağlam, açıklanmamış terim, sorunsuz tanım)

- **Durum:** sürüyor (başlangıç 2026-12-03)
- **İstek (kullanıcı):** derslerde bağlamı kopuk, kısa ya da anlamsız kalan cümleler var (örnek: Hafta 8 Gün 1'deki RAG
  tanımı). Karar: dersleri baştan yazmak yerine **kopuk yerleri hedefli düzelt**.
- **Kural kaynağı:** `docs/yazim-kilavuzu.md` §6 Anlatım standardı (7 sorun türü). Hedef okur: Java bilen ama AI ile
  hiç çalışmamış geliştirici. Bu projeye özgü örnekler kalır; okurun erişemediği (yalnız yerel modda olan) etiketlenir.

## Fazlar
- [x] **18.0 Standart + pilot:** §6 yazıldı; Hafta 1 Gün 1'de 7 yer düzeltildi (kullanıcı onaylı, 2026-12-03).
- [x] **18.1 Ölçüm:** 60 ders, 3 ajan: 135 anlatım bulgusu (H1–4: 45, H5–8: 54, H9–12: 36) + 26 olgu hatası; hiçbir ders baştan yazım gerektirmedi.
- [x] **18.2 Düzeltme (2026-12-03):** 31 olgu düzeltmesi (bağımsız doğrulamayla) + 106 anlatım düzeltmesi (betikle, `önce` metni birebir eşleşenler) + inceleme ajanının 9 bulgusu; 58 dosya, yalnız cümle değişimi (görev/quiz/başlık/kod aynı). Açık: Hafta 2 Gün 5 "insan bulur, ajan düzeltir" (yazar niyeti bekleniyor).
  Eski plan: haftalık fazlar, en sorunlu haftalardan başlayarak; her faz olgu kontrolü + yapı denetimi
  (görev listesi, quiz, kod blokları değişmez) + `IcerikYazimKurallariTest`, sonra yayın.
- [ ] **18.3 Kaynak metinleri:** aynı standartla ölçüm; en kötüler düzeltilir (baştan yazım yalnız gerekirse).
- [ ] **18.4 Prompt Atölyesi:** ölçüm + sorunlu alıştırmalar.
