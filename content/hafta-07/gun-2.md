---
hafta: 7
gun: 2
baslik: "Model seçim çerçevesi"
---

## Ders

### Bugün ne öğreneceksin?
Piyasada onlarca model var ve hepsi "en iyisi" olduğunu söylüyor. Bugün, "hangisi daha zeki?" sorusunu bırakıp mühendisin sorduğu soruya geçiyoruz: **"benim işim için, kabul edilebilir hız ve maliyetle, yeterince iyi olan hangisi?"** Günün sonunda bir model seçimini üç sayı ve bir kanıtla savunabileceksin.

### Temel kavramlar
- **Kapalı (closed) model:** Ağırlıkları sende olmayan, yalnız internet üzerinden bir adrese istek atarak kullandığın model. Kullanması kolaydır ve bakım gerektirmez; ama satıcıya bağımlı olursun ve verin dışarı çıkar.
- **Açık (open) model:** Ağırlıkları indirilebilen model. Kendi sunucunda çalıştırabilirsin: veri içeride kalır, sürüm senin kontrolünde; karşılığında donanım ve işletme yükünü sen taşırsın.
- **Gecikme (latency):** İsteği gönderdikten sonra cevabın gelmesi için geçen süre. İki parçası vardır: ilk kelimenin gelme süresi (kullanıcı "takıldı mı?" diye buna bakar) ve cevabın tamamlanma süresi.
- **Token maliyeti:** Ücret, gönderdiğin ve aldığın token sayısıyla hesaplanır; girdi ve çıktı token'ları genelde farklı fiyatlanır. Bu yüzden maliyet "kaç kullanıcı" değil, **"kaç token"** sorusudur.
- **Benchmark (ölçüt sınavı):** Modelleri ortak sorularla karşılaştıran genel sınavlar ve onlardan çıkan lider tabloları.
- **Kontaminasyon (bulaşma):** Modelin, sınav sorularını eğitim verisinde görmüş olması. O zaman yüksek puan yeteneği değil, ezberi gösterir.

Seçim her zaman bir **üçgen dengesi**dir: kalite ↔ gecikme ↔ maliyet. Üçünü aynı anda en iyi yapamazsın. Hafta 5'in birinci yasası burada da geçerli: her seçim bir ödünleşimdir (trade-off). Bir sohbet ekranında gecikme; gece çalışan toplu bir işte maliyet; hukuki bir özette kalite ağır basar. Önce **hangisinden ödün veremeyeceğini** yaz, sonra modellere bak.

Benchmark'lar büsbütün işe yaramaz değildir: kaba bir eleme yapmanı sağlar ("bu model kod yazabiliyor mu?"). Ama karar mercii değildir, çünkü genel yeteneği ölçerler, senin ürününün başarı ölçütünü değil. Karar, **kendi değerlendirme kümenden** çıkar: 20-50 gerçek örnek, beklenen cevaplarıyla birlikte. Bu küçük kümeyi iki aday modele koşturmak, tüm lider tablolarından daha çok şey söyler.

### Somut örnek
Bu projede model seçimi koda gömülü değil, `application.yml` içinde ayar olarak duruyor ve iki kademe var: **güçlü** model uzun sokratik sohbet (cevabı hazır vermeyip soru sorarak düşündüren öğretme biçimi) için, **hızlı** model kısa yardımcı işler için. Sağlayıcı olarak OpenRouter seçildi (ADR-0004). OpenRouter'da tek bir adres üzerinden farklı satıcıların modellerine erişilebildiği için model değiştirmek kod değişikliği değil, ayar değişikliğidir. Bu, "en iyi model" tartışmasını **geri alınabilir bir karara** çevirmenin mimari yoludur.

### Sık yapılan hata
- **Lider tablosuna bakıp seçmek.** Sınav birincisi senin işinde ikinci olabilir; üstelik soruları görmüş olabilir.
- **Tek çağrının fiyatına bakmak.** "Bin token 0,01 dolar, ucuzmuş" dersin; günde 50 bin çağrıda aynı sayı bambaşka görünür. Maliyeti **aylık toplam** olarak hesapla.
- **Kalite farkını gözle ölçmek.** İki modeli üç soruyla deneyip "bu daha iyiymiş" demek ölçüm değil, izlenimdir. Aynı 30 örneği ikisine de ver, sonuçları yan yana koy.
- **Model kararını geri alınamaz hâle getirmek.** Model adı kodun içinde 12 yere dağılmışsa, seçim değil evlilik yapmışsındır.

### Görevlere geçmeden önce
Karşılaştırma tablonu dört sütunla kur: **kalite (kendi örneklerinde), gecikme, 1000 istekteki maliyet, riskler** (veri nereye gidiyor, satıcı bağımlılığı). Sonuç cümlen şu kalıpta olsun: *"X'i seçiyorum, çünkü kendi 30 örneğimde Y ile aynı kalitede ama iki kat ucuz; kalite düşerse Y'ye geçiş bir ayar değişikliği."*

Model seçimini adım adım kur:

```sahne
baslik: Model seçimi: lider tablosundan değil, kendi ölçümünden ve ayardan karar çıkar
onek: modelsec
---
<svg viewBox="0 0 640 538" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Model seçimi altı adımda: önce kalite gecikme maliyet üçgeninde ödün veremeyeceğini yaz; benchmark'ları yalnız kaba eleme için kullan, kontaminasyona dikkat et; yirmi ile elli arası gerçek örnekten kendi değerlendirme kümeni kur; aynı kümeyi adaylara koşturup kalite, gecikme, bin istekte maliyet ve risklerden oluşan dört sütunlu tabloyu doldur; modeli application.yml ayarına koyarak geri alınabilir karar ver; kararı tek cümleyle, X'i seçiyorum çünkü diye savun" font-family="system-ui">
  <defs>
    <marker id="modelsec-ok" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#5D7789"/></marker>
  </defs>
  <text x="320" y="22" text-anchor="middle" font-size="12.5" font-weight="700" fill="#1C3247">Model seçimi: lider tablosundan değil, kendi ölçümünden ve ayardan karar çıkar</text>
  <text x="320" y="40" text-anchor="middle" font-size="8.8" fill="#5D7789">"En iyi model" yok: işin için kabul edilebilir hız ve maliyetle yeterince iyi olan var.</text>

  <g id="modelsec-adim-1">
    <rect x="20" y="56" width="600" height="66" rx="9" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
    <circle cx="42" cy="77" r="10" fill="#186399"/>
    <text x="42" y="81" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">1</text>
    <text x="60" y="80" font-size="9.3" font-weight="700" fill="#1C3247">Önce ödün veremeyeceğini yaz</text>
    <text x="36" y="97" font-size="8.2" fill="#1C3247">üçgen: kalite ↔ gecikme ↔ maliyet; üçü birden en iyi olmaz</text>
    <text x="36" y="112" font-size="8.2" fill="#5D7789">iade örneği: müşteri metni dışarı çıkmamalı, kalite yüksek, gecikme ikinci plan</text>
  </g>

  <g id="modelsec-adim-2">
    <line x1="320" y1="122" x2="320" y2="134" stroke="#5D7789" stroke-width="1.6" marker-end="url(#modelsec-ok)"/>
    <rect x="20" y="136" width="600" height="66" rx="9" fill="#FFFFFF" stroke="#5D7789" stroke-width="1.5"/>
    <circle cx="42" cy="157" r="10" fill="#5D7789"/>
    <text x="42" y="161" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">2</text>
    <text x="60" y="160" font-size="9.3" font-weight="700" fill="#1C3247">Benchmark'ları kaba eleme için kullan</text>
    <text x="36" y="177" font-size="8.2" fill="#1C3247">lider tablosu "kod yazabiliyor mu?" eler; kontaminasyon puanı şişirir</text>
    <text x="36" y="192" font-size="8.2" fill="#5D7789">karar mercii değil: genel yeteneği ölçer, senin ürününün başarısını değil</text>
  </g>

  <g id="modelsec-adim-3">
    <line x1="320" y1="202" x2="320" y2="214" stroke="#5D7789" stroke-width="1.6" marker-end="url(#modelsec-ok)"/>
    <rect x="20" y="216" width="600" height="66" rx="9" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.5"/>
    <circle cx="42" cy="237" r="10" fill="#C77A17"/>
    <text x="42" y="241" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">3</text>
    <text x="60" y="240" font-size="9.3" font-weight="700" fill="#1C3247">Kendi değerlendirme kümeni kur</text>
    <text x="36" y="257" font-size="8.2" fill="#1C3247">20-50 gerçek örnek + beklenen cevap: ürününün başarı ölçütü</text>
    <text x="36" y="272" font-size="8.2" fill="#5D7789">üç soruyla "daha iyi" demek izlenimdir; aynı kümeyi her adaya koştur</text>
  </g>

  <g id="modelsec-adim-4">
    <line x1="320" y1="282" x2="320" y2="294" stroke="#5D7789" stroke-width="1.6" marker-end="url(#modelsec-ok)"/>
    <rect x="20" y="296" width="600" height="66" rx="9" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.5"/>
    <circle cx="42" cy="317" r="10" fill="#4F46E5"/>
    <text x="42" y="321" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">4</text>
    <text x="60" y="320" font-size="9.3" font-weight="700" fill="#1C3247">Dört sütunlu tabloyu doldur</text>
    <text x="36" y="337" font-size="8.2" fill="#1C3247">kalite (kendi 30 örneğinde) · gecikme · 1000 istekte maliyet · riskler</text>
    <text x="36" y="352" font-size="8.2" fill="#5D7789">maliyeti aylık toplam hesapla; tek çağrının fiyatı yanıltır</text>
  </g>

  <g id="modelsec-adim-5">
    <line x1="320" y1="362" x2="320" y2="374" stroke="#5D7789" stroke-width="1.6" marker-end="url(#modelsec-ok)"/>
    <rect x="20" y="376" width="600" height="66" rx="9" fill="#FBEDEA" stroke="#BE4433" stroke-width="1.5"/>
    <circle cx="42" cy="397" r="10" fill="#BE4433"/>
    <text x="42" y="401" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">5</text>
    <text x="60" y="400" font-size="9.3" font-weight="700" fill="#1C3247">Geri alınabilir karar ver</text>
    <text x="36" y="417" font-size="8.2" fill="#1C3247">model adını koda değil application.yml ayarına koy: güçlü ve hızlı kademe</text>
    <text x="36" y="432" font-size="8.2" fill="#5D7789">OpenRouter tek adres: model değişikliği bir ayar değişikliği olsun</text>
  </g>

  <g id="modelsec-adim-6">
    <line x1="320" y1="442" x2="320" y2="454" stroke="#5D7789" stroke-width="1.6" marker-end="url(#modelsec-ok)"/>
    <rect x="20" y="456" width="600" height="66" rx="9" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
    <circle cx="42" cy="477" r="10" fill="#25804C"/>
    <text x="42" y="481" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">6</text>
    <text x="60" y="480" font-size="9.3" font-weight="700" fill="#1C3247">Kararı bir cümleyle savun</text>
    <text x="36" y="497" font-size="8.2" fill="#1C3247">"X'i seçiyorum, çünkü kendi 30 örneğimde Y ile aynı kalitede ve iki kat ucuz"</text>
    <text x="36" y="512" font-size="8.2" fill="#5D7789">kalite düşerse Y'ye geçiş bir ayar değişikliği; seçim geri alınabilir kalır</text>
  </g>
</svg>
---
1. **Önce ödün veremeyeceğini yaz:** Kalite ↔ gecikme ↔ maliyet üçgeninde hepsi birden en iyi olmaz. İade örneğinde müşteri metni dışarı çıkmamalı, kalite yüksek kalmalı, gecikme ikinci planda.
2. **Benchmark'ları kaba eleme için kullan:** Lider tablosu "bu model kod yazabiliyor mu?" sorusunu eler; kontaminasyon puanı şişirebilir. Karar mercii değildir, çünkü genel yeteneği ölçer, senin ürününün başarı ölçütünü değil.
3. **Kendi değerlendirme kümeni kur:** 20-50 gerçek örnek ve beklenen cevaplarıyla ürününün başarı ölçütünü kur. Üç soruyla "daha iyi" demek izlenimdir; aynı kümeyi her adaya koştur.
4. **Dört sütunlu tabloyu doldur:** Kalite (kendi 30 örneğinde), gecikme (ilk kelime + tamamlanma), 1000 istekteki maliyet ve riskler (veri nereye gidiyor, satıcı bağımlılığı). Maliyeti aylık toplam hesapla; tek çağrının fiyatı yanıltır.
5. **Geri alınabilir karar ver:** Model adını koda 12 yere dağıtma; `application.yml` ayarına koy (güçlü ve hızlı kademe). OpenRouter tek adres olduğu için model değişikliği bir ayar değişikliğidir.
6. **Kararı bir cümleyle savun:** "X'i seçiyorum, çünkü kendi 30 örneğimde Y ile aynı kalitede ama iki kat ucuz; kalite düşerse Y'ye geçiş bir ayar değişikliği." Seçim geri alınabilir kalır.
```

## Görevler
- [ ] İlgili bölümü oku
- [ ] Bir iş senaryon için 2 model adayını maliyet/gecikme/kalite tablosuyla karşılaştır
  > Senaryo: iade mesajını 5 kategoriye ayırmak. Ödün veremeyeceğim şey müşteri metninin dışarı çıkmaması; kalite yüksek kalmalı, gecikme ikinci planda.
  > Model A (büyük, kapalı): kendi 30 örneğimde 28 doğru, ~2 sn; 1000 istekte B'den pahalı; risk: müşteri metni dışarı çıkar.
  > Model B (küçük, açık, kendi sunucumuzda): 27 doğru, ~1 sn; istek başı ucuz; risk: sunucu ve sürüm bakımı bizde.
  > B'yi seçiyorum, çünkü kendi 30 örneğimde A ile neredeyse aynı kalitede ve veri içeride kalıyor; A'ya geçiş bir ayar değişikliği.
