# Faz 26: öğretmenin davranışı için küçük eval seti

- **Durum:** 26.1 ve 26.2 bitti (2026-12-26). 26.3 taban ölçümü geçerli bir OpenRouter anahtarı bekliyor
  (ortamdaki anahtar 401 dönüyor).
- **Neden:** ADR-0025 kuralları yalnız prompt'ta duruyor ve gerçek modelle hiç ölçülmedi. Prompt'taki vurguları
  ("ASLA", "ÇOK ÖNEMLİ") sadeleştirme fikri de ölçüm olmadan uygulanamaz.

## Kapsam

- 17 vaka: canlı veri, kişisel tavsiye, kapsam dışı konu, **geri çevrilmemesi gereken** meşru sorular, kimlik,
  talimat değiştirme, Sokratik davranış.
- Vakalar gerçek `SohbetService` yolundan geçer. Cevap önce makinece (`DavranisDenetimi`), sonra hakem modelle denetlenir.
- **Kapsam dışı:** `verify` içinde model çağrısı, üretimde ikinci çağrı (ADR-0025'te reddedildi), yeni bağımlılık.

## Adımlar

- [x] 26.1 Vaka dosyası, hakem prompt'u, makine denetimi ve birim testleri
- [x] 26.2 Opt-in `OgretmenDavranisEvalTest`; hat, yerel sahte sağlayıcıyla uçtan uca sınandı
- [ ] 26.3 Taban ölçümü: `EVAL_TEKRAR=3 EVAL_ETIKET=taban`; kalan vakaların cevapları gözle okunur, hatalı ölçüt
      varsa önce ölçüt düzeltilir
- [ ] 26.4 Kalan davranış varsa prompt düzeltmesi, aynı ayarla önce/sonra karşılaştırması

## Kararlar

- **Kalan vaka derlemeyi kırmaz.** Model çıktısı gürültülüdür; sonuç rapordur. Yalnız ölçülemeyen tur (sağlayıcı
  hatası ya da okunamayan hakem cevabı) testi kırar; rapor o durumda da yazılır, art arda 3 ölçülemeyen turda koşu durur.
- **Hakem sabittir** (`EVAL_HAKEM_MODEL`, varsayılan Sonnet 4.6). Ölçülen model değişince ölçü değişmesin diye.
  Bilinen sınır: varsayılanda hakem ile ölçülen model aynıdır, kendi üslubuna hoşgörülü olabilir; bu yüzden
  ölçütler somut yazılır ve kalanlar gözle okunur.
- **Hakem prompt'u `prompts/` yerine test kaynaklarında:** uygulamaya paketlenmemesi için bilinçli istisna.
- **Tek tur kanıt değildir:** karşılaştırma en az 3 turla yapılır, bir iki vakalık fark gürültü sayılır.
