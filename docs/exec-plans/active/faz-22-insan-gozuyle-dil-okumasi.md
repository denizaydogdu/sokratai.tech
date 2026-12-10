# Faz 22: İnsan gözüyle dil okuması

- **Durum:** başladı (2026-12-10).
- **İstek (kullanıcı):** sitede görünen bütün sayfaları bir insan gibi baştan sona oku; eksik, hatalı, devrik,
  anlamsız ya da yarım kalmış cümleleri ve kelimeleri düzelt; işi adım adım, fazlara bölerek yap.
- **Fark (Faz 14'ten):** Faz 14 ağırlıkla mekanik bir taramaydı (uzun çizgi, terim birliği, çeviri kokusu). Bu faz
  cümle cümle okuma: bir okur "bu ne demek?" diye duraksıyorsa orası düzeltilir. Faz 21 sahne metinleri de kapsamda.
- **Kapsam dışı:** `content/mulakat/` (sitede kapalı, Faz 14'teki kullanıcı kararı aynen geçerli).

## Alt fazlar

Her alt faz ayrı commit'tir (`[faz-22] ...`). Her birinin sonunda yazım ve sahne testleri koşar.

- [x] 22.1 Dersler, Hafta 1–6 (`hafta.md` + `gun-1..5.md`), `program.md`
- [x] 22.2 Dersler, Hafta 7–12, `kutuphane.md`
- [x] 22.3 Prompt Atölyesi, `sayfalar/` (Hakkında, Gizlilik), arayüz metinleri (`index.html`, `app.js`'teki kullanıcıya
  görünen dizeler, JS'siz sayfa şablonları)
- [x] 22.4 Kaynak metinleri, 1. çeyrek (dosya adına göre sıralı ilk ~14 dosya)
- [x] 22.5 Kaynak metinleri, 2. çeyrek
- [x] 22.6 Kaynak metinleri, 3. çeyrek
- [x] 22.7 Kaynak metinleri, 4. çeyrek
- [ ] 22.8 Kapanış: tam `./mvnw verify`, push, Dokploy `application.deploy` (redeploy DEĞİL), vault

## Okuma kuralları (okuyan her ajan için bağlayıcı)

1. **Önce oku:** `docs/yazim-kilavuzu.md` tamamı. Terim sözlüğü oradadır; terimleri ona göre bırak.
2. **Cümle cümle, baştan sona oku.** Okur İngilizce bilmiyor ve konuya yeni. Şunları düzelt:
   - eksik öğeli, yarım kalmış, yüklemi kaybolmuş cümle;
   - devrik ya da çeviri kokan söz dizimi ("X'tir, Y'yi yapan" gibi İngilizce sıra);
   - anlamsız, yanlış seçilmiş ya da uydurma kelime; yanlış ek, ünlü uyumu ve yazım hatası; "de/da", "ki", "mi" ayrım
     hataları;
   - çevrilmeden kalmış İngilizce cümle ya da yarım cümle (terimler hariç: ilk geçişte parantezde İngilizcesi kalır);
   - aynı paragrafta kendini tekrar eden ya da birbiriyle çelişen cümle;
   - "bu", "o", "şu" gibi neye işaret ettiği belli olmayan gönderim;
   - Türkçede kurulmayan noktalama (uzun çizgi YOK; kılavuz §1).
3. **En küçük düzeltme:** anlamı ve teknik iddiayı DEĞİŞTİRME. Üslubu baştan yazma; yalnız bozuk olanı onar. Emin
   olmadığın teknik içerik varsa dokunma, raporda "şüpheli" diye yaz.
4. **Dokunulmayacaklar:** frontmatter anahtarları ve değer biçimleri, kod blokları ve satır içi kod, bağlantı
   adresleri, başlık kimlikleri, SVG yapısı (öğe, öznitelik, id). SVG içindeki `<text>` metni ve ` ```sahne ` adım
   satırları okunur ve düzeltilebilir; biçim kuralı ADR-0024'tedir (adım satırı tek satır, numara sırası bozulmaz).
5. **Rapor:** her dosya için yapılan düzeltmeleri "önce → sonra" biçiminde listele (kısa), ayrıca "şüpheli, dokunmadım"
   listesi.

## Doğrulama

Her alt faz sonunda: `./mvnw -Dtest='IcerikYazimKurallariTest,SahneIcerikTest,SiteAcikDersSayfalariTest' test`,
farkın örneklemle gözden geçirilmesi (anlam kayması var mı), sonra commit.

## Kaynak metinleri için ek kurallar (22.4–22.7)

- Metinler çoğunlukla İngilizce kaynaklardan uyarlanmıştır: ```svg diyagramları, öz-sınav, satıcı iddiasına şerh ve
  frontmatter (`kutuphane:`, `etiketler`) olduğu gibi kalır. Yalnız dil düzeltilir; teknik iddia, sayı, alıntının
  anlamı, atıf ve kaynak bağlantısı değişmez.
- Türkçesi verilmemiş İngilizce alıntının altına "(Türkçesi: …)" eklenir (okur İngilizce bilmiyor).
- İç atıflar (§ numarası, başka metin, hafta/gün) hedef dosya açılarak doğrulanır.
- SVG'de yalnız `<text>` içeriği düzeltilebilir; `&` yalnız `&amp; &lt; &gt; &quot; &#39;` biçiminde.
- Rapor sonunda yalnız kullanıcının karar vermesi gereken gerçek içerik tutarsızlıkları listelenir (salt üslup notu değil).
