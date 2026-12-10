# Faz 21: Etkileşimli ders sahneleri (pilot)

- **Durum:** uygulandı (2026-12-10), pilot ölçümü sürüyor. Karar: ADR-0024.
- **İstek (kullanıcı):** her "İleri"de diyagramda tek bir şeyin değiştiği, yanında kısa anlatımı olan adım adım ders
  sahneleri ve bir sıcaklık (temperature) oyun alanı. Görsel dil sitenin kendi `style.css`'i; başka bir sitenin görünümü
  taklit edilmez.

## Kapsam

- [x] 21.0 ADR-0024: çit biçimi, kimlik deseni, ilerleyici geliştirme, `SvgSuzgeci`'nin neden değişmediği, ölçüm,
  genişletme ölçütleri
- [x] 21.1 Biçim ve çizim: `repo/SahneBicimi` (çözüm, adım sayısı kuralı, softmax, düz metin hâli),
  `service/SahneCizici` (HTML), `MarkdownCizici` entegrasyonu; AI bağlamı / MCP / llms-full.txt düz metin alır
- [x] 21.2 `app.js` `etkilesimliIcerikKur`: Geri/İleri, ←/→, `aria-live`, `prefers-reduced-motion`, container query
  yerleşimi; oyun alanında kaydırıcı, çubuklar, "Örnekle"; `sahne_tamamlandi` olayı (yalnız GA açıksa)
- [x] 21.3 İçerik: Hafta 3 Gün 4 (inceleme döngüsü, 7 adım), Hafta 8 Gün 1 (RAG hattı, 6 adım), Hafta 7 Gün 3
  (sıcaklık oyun alanı, 7 aday)
- [x] 21.4 Testler: `SahneBicimiTest`, `SahneCiziciTest`, `SahneIcerikTest` (içerik bekçisi), `OnYuzDavranisTest`
  (İleri/Geri, ok tuşları, iki sahnenin bağımsızlığı, kaydırıcı, JS'siz sayfa)
- [ ] 21.5 Pilot değerlendirmesi: birkaç hafta sonra GA'da `sahne_tamamlandi` / gün görüntülenmesi oranı ve hata
  bildirimleri; ADR-0024 "Genişletme ölçütleri"ne göre yay ya da geri çek

## Doğrulama

`./mvnw -Dtest='Sahne*Test' test` (biçim + içerik), `./mvnw -Dtest='OnYuzDavranisTest' test` (tarayıcı), push öncesi
tek tam tur `./mvnw verify`.
