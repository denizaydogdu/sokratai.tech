---
hafta: 9
gun: 3
baslik: "Sınırda eşleme (mapping) stratejileri"
---

## Ders

### Bugün ne öğreneceksin?
Dün port ve adapter'ı kurduk. Bugün sıra o sınırdan **verinin nasıl geçtiğine** geliyor. Hombergs dört eşleme (mapping) stratejisi anlatır; hiçbiri "doğru cevap" değildir, dördü de bir bedelle gelir. Günün sonunda kendi projendeki eşlemeyi adıyla söyleyebilecek ve bunu tesadüf olmaktan çıkarıp bilinçli bir karara çevirebileceksin.

### Temel kavramlar
- **Eşleme (mapping):** bir verinin bir şekilden başka bir şekle çevrilmesi. Örneğin dışarıdan gelen JSON'daki `{"tutar": "150.75"}` metnini, domain'in beklediği `Para` nesnesine (kuruş cinsinden `15075`) dönüştürmek.
- **Sınır (boundary):** dış dünya ile domain'in temas ettiği yer, yani adapter. Hafta 7'de gördüğün "Parse, don't validate" (doğrulamakla yetinme, ayrıştır) ilkesi (dışarıdan gelen ham veriyi sınırda bir kez güvenli bir tipe çevir) tam olarak burada uygulanır: ham veri buraya kadar gelir, içeri **çevrilmiş** ve doğrulanmış hâlde girer.
- **Model:** veriyi tutan sınıf. Aynı kavramın üç ayrı modeli olabilir: web modeli (JSON'a uygun), domain modeli (iş kurallarına uygun), persistence modeli (tabloya uygun).

Dört strateji, en ucuzdan en pahalıya:

1. **No mapping (eşleme yok):** tek sınıf her katmanda dolaşır. En az kod, en hızlı başlangıç. Bedeli: aynı sınıf hem JSON alanı hem tablo sütunu hem iş kuralı taşır; tabloya bir sütun eklemek API'yi değiştirir. Küçük CRUD işleri için yeterlidir.
2. **One-way mapping (tek yönlü):** her katmanın modeli aynı ortak arayüzü uygular (ör. yalnız okuma metotlarından oluşan bir "durum" arayüzü); katman, gelen nesneyi bu arayüz üzerinden okur ve yalnız kendi modeline doğru, tek yönde çevirir. Orta yol, ama kimin kimi çevirdiği kafa karıştırabilir.
3. **Two-way mapping (çift yönlü):** her adapter kendi modelini domain modeline ve geri çevirir. Domain temiz kalır, çeviri kodu adapter'da toplanır. En sık kullanılan denge budur.
4. **Full mapping (tam eşleme):** her use-case kendi giriş modelini alır. En izole, en açık; ama en çok kod ve en çok tekrar.

Kural şu: **eşleme kodu sıkıcıdır ama sınır oradadır.** Eşlemeyi kaldırdığında kodu değil, sınırı silmiş olursun.

İki yönlü eşlemede (3. strateji) bir siparişin tutarının sınırları geçerken nasıl şekil değiştirdiğini adım adım izle:

```sahne
baslik: İki yönlü eşlemede veri sınırlardan nasıl geçer?
onek: esleme
---
<svg viewBox="0 0 640 280" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="İki yönlü eşleme: ham JSON web adapter'da SiparisIstegi modeline okunur, sınırda doğrulanıp domain'deki Siparis nesnesine çevrilir, iş kuralı yalnız Siparis'i görür, persistence adapter onu SiparisEntity'ye çevirip kaydeder ve okurken geri çevirir; tabloya sütun eklemek API cevabını değiştirmez">
  <defs>
    <marker id="esleme-ok" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#5D7789"/></marker>
    <marker id="esleme-ok-y" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#25804C"/></marker>
  </defs>
  <text x="320" y="24" text-anchor="middle" font-size="13" font-weight="700" fill="#1C3247" font-family="system-ui">İki yönlü eşleme: her sınırda çeviri</text>

  <rect x="12" y="36" width="200" height="222" rx="10" fill="#FFFFFF" stroke="#9DB4C6" stroke-width="1.5"/>
  <text x="112" y="54" text-anchor="middle" font-size="11" font-weight="700" fill="#186399" font-family="system-ui">Web adapter</text>
  <rect x="232" y="36" width="176" height="222" rx="10" fill="#FFFFFF" stroke="#25804C" stroke-width="1.5"/>
  <text x="320" y="54" text-anchor="middle" font-size="11" font-weight="700" fill="#25804C" font-family="system-ui">Domain</text>
  <rect x="428" y="36" width="200" height="222" rx="10" fill="#FFFFFF" stroke="#9DB4C6" stroke-width="1.5"/>
  <text x="528" y="54" text-anchor="middle" font-size="11" font-weight="700" fill="#186399" font-family="system-ui">Persistence adapter</text>
  <line x1="222" y1="36" x2="222" y2="258" stroke="#BE4433" stroke-width="1.5" stroke-dasharray="5 4"/>
  <line x1="418" y1="36" x2="418" y2="258" stroke="#BE4433" stroke-width="1.5" stroke-dasharray="5 4"/>
  <text x="222" y="272" text-anchor="middle" font-size="9" font-weight="700" fill="#BE4433" font-family="system-ui">sınır</text>
  <text x="418" y="272" text-anchor="middle" font-size="9" font-weight="700" fill="#BE4433" font-family="system-ui">sınır</text>

  <g id="esleme-adim-1">
    <rect x="24" y="66" width="176" height="44" rx="6" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.5"/>
    <text x="112" y="82" text-anchor="middle" font-size="9" fill="#A86300" font-family="system-ui">ham JSON: tutar bir metin</text>
    <text x="112" y="100" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="ui-monospace, monospace">{"tutar": "150.75"}</text>
  </g>

  <g id="esleme-adim-2">
    <line x1="112" y1="112" x2="112" y2="128" stroke="#5D7789" stroke-width="1.6" marker-end="url(#esleme-ok)"/>
    <rect x="24" y="132" width="176" height="48" rx="6" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
    <text x="112" y="152" text-anchor="middle" font-size="10" font-weight="700" fill="#186399" font-family="ui-monospace, monospace">SiparisIstegi</text>
    <text x="112" y="170" text-anchor="middle" font-size="9" fill="#1C3247" font-family="ui-monospace, monospace">tutar = "150.75"</text>
    <text x="112" y="196" text-anchor="middle" font-size="9" fill="#5D7789" font-family="system-ui">web modeli: JSON'a uygun</text>
  </g>

  <g id="esleme-adim-3">
    <line x1="202" y1="148" x2="240" y2="148" stroke="#25804C" stroke-width="1.6" marker-end="url(#esleme-ok-y)"/>
    <rect x="244" y="120" width="152" height="74" rx="6" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
    <text x="320" y="140" text-anchor="middle" font-size="10" font-weight="700" fill="#25804C" font-family="ui-monospace, monospace">Siparis</text>
    <text x="320" y="158" text-anchor="middle" font-size="9" fill="#1C3247" font-family="ui-monospace, monospace">tutar = Para(15075)</text>
    <text x="320" y="178" text-anchor="middle" font-size="9" fill="#25804C" font-family="system-ui">kuruş, doğrulanmış</text>
  </g>

  <g id="esleme-adim-4">
    <rect x="244" y="64" width="152" height="38" rx="6" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.5"/>
    <text x="320" y="80" text-anchor="middle" font-size="10" font-weight="700" fill="#4F46E5" font-family="system-ui">İş kuralı</text>
    <text x="320" y="95" text-anchor="middle" font-size="9" fill="#1C3247" font-family="system-ui">yalnız Siparis'i görür</text>
    <line x1="320" y1="104" x2="320" y2="118" stroke="#4F46E5" stroke-width="1.6"/>
  </g>

  <g id="esleme-adim-5">
    <line x1="398" y1="140" x2="436" y2="140" stroke="#5D7789" stroke-width="1.6" marker-end="url(#esleme-ok)"/>
    <rect x="440" y="120" width="176" height="74" rx="6" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
    <text x="528" y="140" text-anchor="middle" font-size="10" font-weight="700" fill="#186399" font-family="ui-monospace, monospace">SiparisEntity</text>
    <text x="528" y="158" text-anchor="middle" font-size="9" fill="#1C3247" font-family="ui-monospace, monospace">tutar_kurus = 15075</text>
    <text x="528" y="178" text-anchor="middle" font-size="9" fill="#5D7789" font-family="system-ui">tabloya uygun</text>
  </g>

  <g id="esleme-adim-6">
    <line x1="438" y1="176" x2="400" y2="176" stroke="#25804C" stroke-width="1.6" stroke-dasharray="4 3" marker-end="url(#esleme-ok-y)"/>
    <text x="364" y="210" text-anchor="middle" font-size="9" fill="#25804C" font-family="system-ui">geri çevirir</text>
  </g>

  <g id="esleme-adim-7">
    <rect x="440" y="214" width="176" height="30" rx="6" fill="#FFFFFF" stroke="#4F46E5" stroke-width="1.5" stroke-dasharray="4 3"/>
    <text x="528" y="233" text-anchor="middle" font-size="9" fill="#4F46E5" font-family="ui-monospace, monospace">+ kargo_notu sütunu</text>
    <rect x="24" y="214" width="176" height="30" rx="6" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
    <text x="112" y="233" text-anchor="middle" font-size="9.5" font-weight="700" fill="#25804C" font-family="system-ui">API cevabı aynı kalır</text>
  </g>
</svg>
---
1. **Ham veri:** İstek web adapter'a JSON olarak gelir: `{"tutar": "150.75"}`. Tutar burada yalnızca bir metindir.
2. **Web modeli:** Web adapter JSON'u kendi modeline, `SiparisIstegi`'ne okur. Bu model JSON'un şekline uyar, iş kuralı taşımaz.
3. **Sınırda çevir:** Web adapter `SiparisIstegi`'ni domain'deki `Siparis` nesnesine çevirir; "150.75" metni burada bir kez doğrulanıp `Para` (15075 kuruş) olur. Geçersiz metin sınırı geçemez.
4. **Domain yalnız kendi modelini görür:** İş kuralı `Siparis` ile çalışır; JSON alanının ya da tablo sütununun adını bilmez.
5. **Persistence sınırı:** Kaydederken persistence adapter `Siparis`'i tabloya uygun `SiparisEntity`'ye çevirir.
6. **Geri yön:** Okurken aynı adapter `SiparisEntity`'yi yeniden `Siparis`'e çevirir. Her adapter'ın kendi modelini domain modeline ve geri çevirmesi, iki yönlü eşlemedir.
7. **Kazanç:** Tabloya `kargo_notu` sütunu eklemek yalnız `SiparisEntity`'yi ve onun eşlemesini değiştirir; API cevabı aynı kalır. Eşleme olmasaydı (no mapping) aynı değişiklik API'yi de değiştirirdi.
```

### Somut örnek (bu proje)
Bu projede `web` katmanı dışarıdan HTTP isteği alır, `service` katmanı iş kuralını çalıştırır, `types` katmanı ise saf veri tiplerini (record'ları) tutar. `MimariTestleri` içindeki `types_bagimsiz` kuralı `types` paketinin herhangi bir üst katmana bağımlı olmasını yasaklar. Yani domain tipleri web ya da persistence şeklini **öğrenemez**. ADR-0005'te de aynı çizgi görülür: `service/KitapService` Spring AI'nın `Document` tipini değil, projenin kendi `NotParcasi`/`BenzerNot` tiplerini görür. Aradaki çeviriyi `SpringAiAnlamArama` adapter'ı yapar. Bu, iki yönlü eşlemenin (3. strateji) canlı örneğidir: satıcının veri şekli sınırda kalır, içeri girmez.

### Sık yapılan hata
En yaygın hata, stratejiyi **seçmeden** kullanmaktır: proje "no mapping" ile başlar çünkü hızlıdır, kimse karar verdiğini fark etmez ve iki yıl sonra JSON alanının adını değiştirmek bir migration (veritabanı şema değişikliği) gerektirir. İkinci hata, tersi: her yere DTO üretip her katmanda çeviri yazmak ve basit bir okuma uç noktasını (endpoint) beş sınıfa yaymak. Üçüncüsü: doğrulamayı (validation) domain'e ertelemek. Ham metin içeri girdikten sonra kim doğrularsa doğrulasın, domain artık kirli veriyi görmüş olur.

### Görevlere geçmeden önce
Kendi kodunda tek bir uç noktayı izle: dışarıdan giren veri kaç kez şekil değiştiriyor? Hiç değiştirmiyorsa "no mapping" yapıyorsun demektir. Bu bir hata değil, yalnızca **bir karardır** ve kayda geçirilmesi gerekir. Görevde bu kararı adlandırırken tek cümlelik bir gerekçe yaz: "Bu modül küçük ve tek okuyucusu var, no mapping bilinçli seçimdir" ya da "Bu sınır dış satıcıya bakıyor, iki yönlü eşleme kullanıyorum". Adını koyduğun bu ödünleşim (trade-off), yarın ArchUnit ile mühürleyeceğin sınırın taslağıdır.

## Görevler
- [ ] Türkçe çalışma metnini/görsel özeti oku ("Bu haftanın kaynakları" kutusundan; kaynak: kitap mapping bölümü)
- [ ] Kendi API→domain eşlemende dört stratejiden hangisini kullandığını adlandır, bilinçli bir karara çevir
  > Şu an: no mapping; SiparisEntity hem JSON'a dönüyor hem iş kuralını taşıyor
  > Bedeli: tabloya kargo_notu sütunu eklenince API cevabı da değişti, mobil istemci etkilendi
  > Karar: sipariş uçlarında iki yönlü eşleme; web adapter SiparisIstegi'ni domain'deki Siparis'e çevirir
  > Yönetim ekranının basit okuma uçları no mapping kalır: küçük, tek okuyucusu var, bilinçli seçim
