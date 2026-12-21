---
hafta: 12
gun: 3
baslik: "AI-çağı code review kültürü"
---

## Ders

### Bugün ne öğreneceksin?
Kod incelemesinin (code review) merkez sorusu değişti. Bugün yeni soruyu, iyi geri bildirimin nasıl verildiğini, hangi kararların **asla** ajana bırakılmadığını ve iş ters gittiğinde ekibin hatadan öğrenmesini sağlayan aracı (**suçsuz postmortem**) öğreneceksin.

### Temel kavramlar
- **Code review:** Bir değişikliğin, gönderilmeden önce başka bir insan tarafından okunup sorgulanması. Amacı hata yakalamak kadar **bilgiyi yaymaktır**.
- **Değişen soru:** Eskiden "neden böyle yazdın?" sorulurdu. Şimdi asıl soru: **"AI ne uyguladı, sen bunu anlıyor musun?"** İnceleme artık üretimi değil, **kavrayışı ve doğrulamayı** denetler. Mentorluğun ana sahnesi burasıdır.
- **Geri bildirim (feedback):** İyi geri bildirim kişiyi değil davranışı hedefler, somuttur ve bir sonraki adımı söyler. "Bu kod kötü" bilgi taşımaz; "bu retry idempotent olmayan bir çağrıyı sarıyor, çift kayıt riski var; istek anahtarı ekleyelim mi?" hem sorun hem yol gösterir. Soru biçimindeki geri bildirim, junior'ı düşünmeye zorlar; emir biçimindeki geri bildirim yalnızca uygulatır.
- **Geri dönüşü zor karar:** Yapılınca geri alınamayan ya da ancak çok pahalıya geri alınabilen iş: şema göçü (migration), dış sözleşme (API) değişikliği, veri silme, üretim verisine dokunan işlemler. Ölçüt "önemli mi" değil, **geri alınabilir mi**.
- **Suçsuz (blameless) postmortem:** Bir arıza sonrası yapılan, **kişiyi değil sistemi sorgulayan** inceleme. Soru "kim yaptı?" değil, "bu hatayı mümkün kılan neydi ve hangi korkuluğu koyarız?"dır. Suçsuzluk, kimsenin sorumlu olmaması demek değildir; insanlar cezalandırılacağını düşündüğünde bilgi sakladığı ve öğrenmenin durduğu için seçilen bir yöntemdir.

### Somut örnek
Bir junior, AI ile üretilmiş bir göçü (migration) merge ediyor; göç bir sütunu **siliyor** ve üretimde iki saat veri kaybı yaşanıyor.

**Kötü tepki:** "Kim merge etti?" Junior savunmaya geçer, bir daha inisiyatif almaz, ekip hiçbir şey öğrenmez.

**Suçsuz postmortem:** Zaman çizelgesi yazılır, sonra sistem sorgulanır. Bulgular: (a) PR şablonunda "geri dönüşü zor mu?" diye soran bir madde yoktu, (b) göçleri ayrı bir onaya bağlayan kural yoktu, (c) üretim öncesi yedek doğrulanmamıştı. **Aksiyonlar:** PR şablonuna geri-dönülemezlik maddesi, göç dosyalarına zorunlu ikinci onay, yedekten geri dönüş tatbikatı. Dikkat: aksiyonların hiçbiri "daha dikkatli ol" değil; hepsi **sistemi** değiştiriyor. Bu, Hafta 11'deki replikasyon örneğine benzer: orada da sorunu tek bir kişinin hatası değil, sistemin kuruluşu doğuruyordu.

### Sık yapılan hata
İki tuzak: (1) **"Testler yeşil, onaylandı."** Yeşil test, kodun anlaşıldığını göstermez; AI çağında incelemenin işi tam olarak burada başlar. (2) **Suçsuzluğu "kimse hesap vermez" sanmak.** Suçsuz postmortem hesap vermeyi kaldırmaz, hedefini değiştirir: kişiden sisteme. Üçüncü ve sessiz tuzak: olayı hiç yazmamak. O zaman aynı arıza altı ay sonra bir başkasının başına gelir.

### Görevlere geçmeden önce
Kontrol listesini PR şablonuna gömerken iki madde mutlaka bulunsun: **"Bu değişiklik geri alınabilir mi?"** ve **"Gönderen, değişikliği kendi cümleleriyle anlatabiliyor mu?"** İlk 3 PR'da listeyi denetim aracı gibi değil, **mentorluk aracı** gibi kullan: madde okumak yerine soru sor.

PR'dan postmortem'e giden inceleme akışını izle:

```sahne
baslik: AI çağında code review: kavrayışı denetle, arızada sistemi sorgula
onek: kodinceleme
---
<svg viewBox="0 0 640 522" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="AI çağında code review kültürü altı adımda: yeni merkez sorusu AI ne uyguladı ve sen bunu anlıyor musun; önce değişikliğin geri alınabilirliğini ve migration'ın geri alma planını sor, zor kararlar asla ajana bırakılmaz; gönderen değişikliği kendi cümleleriyle anlatsın ve elenen alternatifi söylesin; davranışı hedefleyen somut geri bildirim ver; arızada kişiyi değil sistemi sorgulayan suçsuz postmortem yap; korkulukları sisteme koy ve olay kaydını paylaş" font-family="system-ui">
  <defs>
    <marker id="kodinceleme-ok" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#5D7789"/></marker>
  </defs>
  <text x="320" y="22" text-anchor="middle" font-size="12.5" font-weight="700" fill="#1C3247">AI çağında code review: kavrayışı denetle, arızada sistemi sorgula</text>
  <text x="320" y="40" text-anchor="middle" font-size="8.8" fill="#5D7789">İnceleme artık üretimi değil kavrayışı denetler; suçsuzluk hesap vermeyi kaldırmaz, hedefini değiştirir.</text>

  <rect x="20" y="58" width="96" height="292" rx="9" fill="#EAF1F7" stroke="#186399" stroke-width="1.3"/>
  <text x="68" y="88" text-anchor="middle" font-size="10.5" font-weight="700" fill="#186399">PR</text>
  <text x="68" y="102" text-anchor="middle" font-size="8.4" font-weight="700" fill="#186399">incelemesi</text>
  <text x="68" y="130" text-anchor="middle" font-size="7.6" fill="#5D7789">kavrayış</text>
  <text x="68" y="147" text-anchor="middle" font-size="7.6" fill="#5D7789">doğrulama</text>
  <text x="68" y="164" text-anchor="middle" font-size="7.6" fill="#5D7789">geri bildirim</text>
  <rect x="20" y="362" width="96" height="140" rx="9" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.3"/>
  <text x="68" y="392" text-anchor="middle" font-size="10.5" font-weight="700" fill="#C77A17">Olay</text>
  <text x="68" y="406" text-anchor="middle" font-size="8.4" font-weight="700" fill="#C77A17">sonrası</text>
  <text x="68" y="434" text-anchor="middle" font-size="7.6" fill="#5D7789">suçsuz</text>
  <text x="68" y="451" text-anchor="middle" font-size="7.6" fill="#5D7789">postmortem</text>
  <text x="68" y="468" text-anchor="middle" font-size="7.6" fill="#5D7789">korkuluk</text>

  <g id="kodinceleme-adim-1">
    <rect x="132" y="58" width="488" height="64" rx="9" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
    <circle cx="154" cy="78" r="10" fill="#186399"/>
    <text x="154" y="82" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">1</text>
    <text x="172" y="81" font-size="9.3" font-weight="700" fill="#1C3247">Yeni merkez sorusunu sor</text>
    <text x="148" y="99" font-size="8.1" fill="#1C3247">"AI ne uyguladı, sen bunu anlıyor musun?"</text>
    <text x="148" y="113" font-size="8.1" fill="#5D7789">yeşil test kavrayışı göstermez; inceleme artık doğrulamayı denetler</text>
  </g>

  <g id="kodinceleme-adim-2">
    <line x1="376" y1="122" x2="376" y2="132" stroke="#5D7789" stroke-width="1.6" marker-end="url(#kodinceleme-ok)"/>
    <rect x="132" y="134" width="488" height="64" rx="9" fill="#FBEDEA" stroke="#BE4433" stroke-width="1.5"/>
    <circle cx="154" cy="154" r="10" fill="#BE4433"/>
    <text x="154" y="158" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">2</text>
    <text x="172" y="157" font-size="9.3" font-weight="700" fill="#1C3247">Önce geri alınabilirliği sor</text>
    <text x="148" y="175" font-size="8.1" fill="#1C3247">bu değişiklik geri alınabilir mi? migration'ın geri alma planı nerede?</text>
    <text x="148" y="189" font-size="8.1" fill="#5D7789">şema migration'ı, dış API sözleşmesi, veri silme: asla ajana bırakılmaz</text>
  </g>

  <g id="kodinceleme-adim-3">
    <line x1="376" y1="198" x2="376" y2="208" stroke="#5D7789" stroke-width="1.6" marker-end="url(#kodinceleme-ok)"/>
    <rect x="132" y="210" width="488" height="64" rx="9" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.5"/>
    <circle cx="154" cy="230" r="10" fill="#4F46E5"/>
    <text x="154" y="234" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">3</text>
    <text x="172" y="233" font-size="9.3" font-weight="700" fill="#1C3247">Gönderen kendi cümleleriyle anlatsın</text>
    <text x="148" y="251" font-size="8.1" fill="#1C3247">değişikliği kendi cümleleriyle anlatabiliyor mu?</text>
    <text x="148" y="265" font-size="8.1" fill="#5D7789">elenen bir alternatifi söyleyebiliyor mu? PR şablonu kavrayışı ölçer</text>
  </g>

  <g id="kodinceleme-adim-4">
    <line x1="376" y1="274" x2="376" y2="284" stroke="#5D7789" stroke-width="1.6" marker-end="url(#kodinceleme-ok)"/>
    <rect x="132" y="286" width="488" height="64" rx="9" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.5"/>
    <circle cx="154" cy="306" r="10" fill="#C77A17"/>
    <text x="154" y="310" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">4</text>
    <text x="172" y="309" font-size="9.3" font-weight="700" fill="#1C3247">Davranışı hedefleyen somut geri bildirim ver</text>
    <text x="148" y="327" font-size="8.1" fill="#1C3247">"Bu kod kötü" bilgi taşımaz; sorunu ve sonraki adımı söyle</text>
    <text x="148" y="341" font-size="8.1" fill="#5D7789">"retry idempotent değil, çift kayıt riski var; istek anahtarı ekleyelim mi?"</text>
  </g>

  <g id="kodinceleme-adim-5">
    <line x1="376" y1="350" x2="376" y2="360" stroke="#5D7789" stroke-width="1.6" marker-end="url(#kodinceleme-ok)"/>
    <rect x="132" y="362" width="488" height="64" rx="9" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.5"/>
    <circle cx="154" cy="382" r="10" fill="#C77A17"/>
    <text x="154" y="386" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">5</text>
    <text x="172" y="385" font-size="9.3" font-weight="700" fill="#1C3247">Arızada kişiyi değil sistemi sorgula</text>
    <text x="148" y="403" font-size="8.1" fill="#1C3247">"kim yaptı?" değil, "bu hatayı mümkün kılan neydi ve hangi korkuluk?"</text>
    <text x="148" y="417" font-size="8.1" fill="#5D7789">örnek: geri dönüş sorusu yoktu; göç ikinci onaya bağlı değildi</text>
  </g>

  <g id="kodinceleme-adim-6">
    <line x1="376" y1="426" x2="376" y2="436" stroke="#5D7789" stroke-width="1.6" marker-end="url(#kodinceleme-ok)"/>
    <rect x="132" y="438" width="488" height="64" rx="9" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
    <circle cx="154" cy="458" r="10" fill="#25804C"/>
    <text x="154" y="462" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">6</text>
    <text x="172" y="461" font-size="9.3" font-weight="700" fill="#1C3247">Korkulukları sisteme koy, kaydı paylaş</text>
    <text x="148" y="479" font-size="8.1" fill="#1C3247">"daha dikkatli ol" aksiyon değildir; PR şablonuna geri dönüş maddesi ekle</text>
    <text x="148" y="493" font-size="8.1" fill="#5D7789">göçe ikinci onay, yedekten dönüş tatbikatı; olayı yaz yoksa arıza tekrarlar</text>
  </g>
</svg>
---
1. **Yeni merkez sorusunu sor:** "AI ne uyguladı, sen bunu anlıyor musun?" Yeşil test kodun anlaşıldığını göstermez; AI çağında inceleme üretimi değil kavrayışı ve doğrulamayı denetler.
2. **Geri alınabilirliği kontrol et:** Bu değişiklik geri alınabilir mi, migration'ın geri alma planı nerede? Şema migration'ı, dış API sözleşmesi değişikliği, veri silme ve üretim verisine dokunan işlemler asla ajana bırakılmaz.
3. **Gönderen kendi cümleleriyle anlatsın:** Değişikliği kendi cümleleriyle anlatabiliyor mu, elenen bir alternatifi söyleyebiliyor mu? PR şablonundaki bu madde kavrayışı ölçer.
4. **Davranışı hedefleyen somut geri bildirim ver:** "Bu kod kötü" bilgi taşımaz; sorunu ve bir sonraki adımı söyle: "Bu retry idempotent olmayan bir çağrıyı sarıyor, çift kayıt riski var; istek anahtarı ekleyelim mi?" İlk 3 PR'da listeyi denetim aracı değil mentorluk aracı gibi kullan.
5. **Arızada kişiyi değil sistemi sorgula:** Suçsuz postmortem'de "kim yaptı?" değil, "bu hatayı mümkün kılan neydi ve hangi korkuluğu koyarız?" diye sor. Örnek bulgular: PR şablonunda geri dönüş sorusu yoktu, göçler ikinci onaya bağlı değildi, yedek doğrulanmamıştı.
6. **Korkulukları sisteme koy, kaydı paylaş:** Aksiyonlar "daha dikkatli ol" değil, sistemi değiştirir: PR şablonuna geri-dönüş maddesi, göçlere zorunlu ikinci onay, yedekten geri dönüş tatbikatı. Olayı yaz; yoksa aynı arıza altı ay sonra bir başkasının başına gelir.
```

## Görevler
- [ ] Kontrol listesini PR şablonuna göm (GitHub PR template)
  > Dosya: .github/pull_request_template.md, her PR açılışında otomatik gelir
  > Madde: Bu değişiklik geri alınabilir mi? Migration varsa geri alma planı nerede?
  > Madde: Gönderen değişikliği kendi cümleleriyle anlatabiliyor ve elenen bir alternatifi söyleyebiliyor mu?
  > Madde: Yeni davranışın testi var mı, test davranışı mı doğruluyor yoksa yalnız yeşil mi?
  > Her zaman insan onayına bağlı: şema değişikliği, sipariş API sözleşmesi değişikliği, veri silme
- [ ] İlk 3 PR'da listeyi mentorluk aracı olarak kullan (juniora sorular sorarak)
  > PR 1 (iptal ucu): "Bu migration'ı geri alman gerekse hangi adımı atarsın?"
  > PR 2 (ödeme retry'ı): "Sağlayıcı isteği aldı ama cevap gelmedi; retry çift tahsilat yapar mı?"
  > PR 3 (stok düşme): "İki sipariş aynı anda gelirse bu kod ne yapar?"
  > Cevaplayamadığı soruyu araştırma görevi olarak bıraktım, cevabı ben vermedim
