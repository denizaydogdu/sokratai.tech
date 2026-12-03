# Faz 19: Sitede "Yaz" görevi ve atölye görünümü

- **Durum:** planlandı (2026-12-03); Faz 16'nın kod hattı bitince başlar (`app.js` ortak dosya).
- **İstek (kullanıcı, 2026-12-03):** "'Yaz' görevi: sitede hâlâ yalnız 'Yaptım ✓' … yap". Dış incelemelerin en çok vurguladığı
  nokta: yazma görevlerinde cevap ne kaydediliyor ne değerlendiriliyor (ADR-0017 §6: sohbet dışı AI uçları sitede kapalı).

## Hedef davranış (site)

1. **Yaz** görevi sitede de çalışma alanını (`calismaGorunumuAc`) açar: ziyaretçi cevabını yazar.
2. **Anahtarsız ziyaretçi:** "Kaydet ve işaretle" → cevap sunucuda saklanır (`gonderim`, ziyaretçi kimliğine bağlı), görev
   tamamlanır. Kayıtlı cevap sonra yeniden açılınca görünür.
3. **Kendi anahtarı olan ziyaretçi:** ek olarak "AI öğretmene değerlendirt" → mevcut değerlendirme akışı
   (`DegerlendirmeService`, `prompts/degerlendirme.st`) **ziyaretçinin kendi anahtarıyla** (sohbetteki
   `X-OpenRouter-Anahtar` / `BaslikAiAnahtarBaglami` yolu) çalışır; maliyet ziyaretçinin. Puan ve geri bildirim
   saklanır; görev değerlendirme sonrası tamamlanır (yerel moddaki kuralla aynı).
4. Yerel mod davranışı değişmez.

## Güvenlik ve kurallar

- Yeni ADR (ADR-0022): ADR-0017 §6'yı daraltır: sitede açılan tek yeni AI ucu değerlendirmedir, yalnız ziyaretçi
  anahtarıyla; sunucu anahtarı sitede hâlâ hiç okunmaz. Örnek cevap, açıklama, AI quiz, rapor, atölye değerlendirmesi
  sitede kapalı kalır (ayrı karar).
- Girdi sınırı (`GirdiSiniri`), hız sınırı (`HizSiniri`: değerlendirme kovası), CSRF, sahiplik (kimlik yalnız çerezden).
- Sıfırla ve 180 gün temizliği `gonderim` satırlarını zaten siler (doğrula; yetim süpürmesi de kapsıyor).
- Gizlilik sayfası güncellenir: yazdığın cevaplar sunucuda saklanır; değerlendirtirsen OpenRouter'a gider.
- AI bildirimi: değerlendirme sonucunun altında "AI değerlendirmesidir, yanılabilir".

## Atölye görünümü (aynı fazda, Faz 18.4 bulguları)

- `app.js` `atolyeMetin` düz metin basıyor: `**kalın**`, `*italik*`, ters tırnak ham görünüyor → sunucuda
  `MarkdownCizici` ile güvenli HTML (escapeHtml + sanitizeUrls) ya da istemcide küçük, güvenli bir biçimlendirme
  (yalnız kalın/italik/kod; `textContent` + öğe oluşturma). Karar uygulamada; XSS testi zorunlu.
- Her kategorinin "Bu bölümde ne öğreneceksin?" girişi ve sözlüğü `AtolyeRepo` tarafından atılıyor → kategori
  sekmesinin üstünde gösterilsin (aynı güvenli çizimle).

## Fazlar

- [ ] 19.0 ADR-0022 + testler önce (site: kayıt, değerlendirme ziyaretçi anahtarıyla, anahtarsız 400/401 davranışı,
  hız sınırı, sahiplik, Sıfırla siler; atölye markdown XSS; giriş bloğu görünür)
- [ ] 19.1 Sunucu: uçların site profili, `gonderim` kaydı/okuma, değerlendirmenin ziyaretçi anahtarı yolu
- [ ] 19.2 Ön yüz: çalışma alanı sitede, kaydet/değerlendir düğmeleri, kayıtlı cevabı gösterme, atölye çizimi
- [ ] 19.3 Gizlilik metni + README/ARCHITECTURE/AGENTS.md; qa-code-reviewer + Codex (güvenlik değişikliği: zorunlu)
- [ ] 19.4 Yayın + canlı kontrol
