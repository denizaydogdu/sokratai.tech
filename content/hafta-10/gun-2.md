---
hafta: 10
gun: 2
baslik: "Architecture Advice Forum (Mimari Danışma Forumu)"
---

## Ders

### Bugün ne öğreneceksin?
Dün öğrendiğin Advice Process tek bir kişinin tek bir kararı içindi. Peki ekipte haftada on karar veriliyorsa? Herkes herkese ayrı ayrı mı koşacak? Bugün bu ölçek sorununun cevabını öğreneceksin: Architecture Advice Forum (Mimari Danışma Forumu). Günün sonunda kendi ekibinde böyle bir forumu kurabilecek kadar somut bir şablonun olacak.

### Temel kavramlar
- **Forum:** düzenli aralıklarla (ör. haftada bir, 30-45 dakika) toplanan, katılımı açık bir buluşma. Karar sahibi kararını anlatır, kalanlar dinler ve danışman (advisor) olarak konuşur.
- **Danışman (advisor) rolü:** forumda kimse patron değildir. Katılanlar soru sorar, deneyim aktarır, risk gösterir. Kimse "onaylıyorum/reddediyorum" demez; bu forumda öyle bir cümle yoktur.
- **Şeffaflık (visibility):** kararın ve alınan danışmanın herkese açık olması. Amaç kontrol değil, aynı bağlamı paylaşmaktır.
- **Kurumsal öğrenme:** bir kişinin yaptığı hatanın, forumu dinleyen on kişi tarafından bir daha yapılmaması. Forumun asıl getirisi budur; kararın kendisi çoğu zaman ikinci plandadır.

Forumun akışı sadedir: gündem önceden paylaşılır (hangi kararlar konuşulacak), her karar için sahibi 5 dakikada bağlamı ve önerdiği yolu anlatır, 10 dakika soru-tavsiye alınır, sonunda **karar yine sahibinde kalır**. Toplantıda oy yoktur, kapanışta "karar şu oldu" cümlesi yoktur; sahibi çıkışta kendi kararını yazar.

Forumun akışını adım adım izle:

```sahne
baslik: Architecture Advice Forum: karar nasıl danışılır ve kimde kalır?
onek: forum
---
<svg viewBox="0 0 640 360" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Architecture Advice Forum akışı altı adımda: gündem önceden paylaşılır ve katılım açıktır; karar sahibi beş dakikada bağlamı ve önerdiği yolu anlatır; on dakikada katılanlar deneyim, risk ve soru getirir, onay veya ret cümlesi kurulmaz; oylama yapılmaz ve karar sahibinde kalır; sahibi çıkışta kararını ve aldığı danışmayı herkese açık biçimde yazar; yazılan kayıt sayesinde kurumsal öğrenme oluşur ve üç ay sonra okuyucu bağlamı öğrenir" font-family="system-ui">
  <defs>
    <marker id="forum-ok" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#5D7789"/></marker>
  </defs>
  <text x="320" y="22" text-anchor="middle" font-size="12.5" font-weight="700" fill="#1C3247">Architecture Advice Forum: karar nasıl danışılır ve kimde kalır?</text>
  <text x="320" y="40" text-anchor="middle" font-size="8.8" fill="#5D7789">Her karar için 5 dk anlatım + 10 dk soru-tavsiye; oylama yok, karar sahibinde.</text>

  <g id="forum-adim-1">
    <rect x="20" y="56" width="600" height="60" rx="9" fill="#FFFFFF" stroke="#5D7789" stroke-width="1.5"/>
    <circle cx="42" cy="75" r="10" fill="#5D7789"/>
    <text x="42" y="79" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">1</text>
    <text x="58" y="78" font-size="9.4" font-weight="700" fill="#1C3247">Önce: gündem önceden paylaşılır</text>
    <text x="34" y="96" font-size="8.4" fill="#1C3247">hangi kararlar konuşulacak, herkes önceden görür</text>
    <text x="34" y="110" font-size="8.4" fill="#5D7789">katılım açık: etkilenenler ve uzmanlar zaten oradadır</text>
    <line x1="112" y1="116" x2="112" y2="130" stroke="#5D7789" stroke-width="1.6" marker-end="url(#forum-ok)"/>
  </g>

  <g id="forum-adim-2">
    <rect x="20" y="134" width="184" height="90" rx="9" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.5"/>
    <circle cx="42" cy="155" r="10" fill="#4F46E5"/>
    <text x="42" y="159" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">2</text>
    <text x="58" y="158" font-size="9.1" font-weight="700" fill="#1C3247">5 dk: sahibi anlatır</text>
    <text x="34" y="176" font-size="8.1" fill="#1C3247">bağlamı ve önerdiği yolu</text>
    <text x="34" y="192" font-size="8.1" fill="#1C3247">beş dakikada anlatır</text>
    <text x="34" y="208" font-size="8.1" fill="#5D7789">forum onay kurulu değil</text>
    <line x1="204" y1="179" x2="224" y2="179" stroke="#5D7789" stroke-width="1.6" marker-end="url(#forum-ok)"/>
  </g>

  <g id="forum-adim-3">
    <rect x="228" y="134" width="184" height="90" rx="9" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.5"/>
    <circle cx="250" cy="155" r="10" fill="#C77A17"/>
    <text x="250" y="159" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">3</text>
    <text x="266" y="158" font-size="9.1" font-weight="700" fill="#1C3247">10 dk: soru + tavsiye</text>
    <text x="242" y="176" font-size="8.1" fill="#1C3247">deneyim, risk, soru paylaşılır</text>
    <text x="242" y="192" font-size="8.1" font-weight="700" fill="#BE4433">"onaylıyorum/reddediyorum" yok</text>
    <text x="242" y="208" font-size="8.1" fill="#5D7789">kimse patron değildir</text>
    <line x1="412" y1="179" x2="432" y2="179" stroke="#5D7789" stroke-width="1.6" marker-end="url(#forum-ok)"/>
  </g>

  <g id="forum-adim-4">
    <rect x="436" y="134" width="184" height="90" rx="9" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
    <circle cx="458" cy="155" r="10" fill="#25804C"/>
    <text x="458" y="159" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">4</text>
    <text x="474" y="158" font-size="9.1" font-weight="700" fill="#1C3247">Karar sahibinde kalır</text>
    <text x="450" y="176" font-size="8.1" fill="#1C3247">oylama yok, karar ilanı yok</text>
    <text x="450" y="192" font-size="8.1" fill="#1C3247">kapanışta "karar şu" denmez</text>
    <text x="450" y="208" font-size="8.1" fill="#5D7789">sahibi kendi kararını verir</text>
    <line x1="528" y1="224" x2="528" y2="240" stroke="#5D7789" stroke-width="1.6" marker-end="url(#forum-ok)"/>
  </g>

  <g id="forum-adim-5">
    <rect x="330" y="244" width="290" height="94" rx="9" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
    <circle cx="352" cy="265" r="10" fill="#186399"/>
    <text x="352" y="269" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">5</text>
    <text x="368" y="268" font-size="9.2" font-weight="700" fill="#1C3247">Sonra: karar sahibi yazar</text>
    <text x="344" y="286" font-size="8.2" fill="#1C3247">kararını ve aldığı danışmayı kayda geçirir</text>
    <text x="344" y="302" font-size="8.2" fill="#1C3247">docs/adr/ ya da ortak kayıt</text>
    <text x="344" y="318" font-size="8.2" fill="#5D7789">çıktı herkese açıktır</text>
    <line x1="330" y1="291" x2="314" y2="291" stroke="#5D7789" stroke-width="1.6" marker-end="url(#forum-ok)"/>
  </g>

  <g id="forum-adim-6">
    <rect x="20" y="244" width="290" height="94" rx="9" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
    <circle cx="42" cy="265" r="10" fill="#25804C"/>
    <text x="42" y="269" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">6</text>
    <text x="58" y="268" font-size="9.2" font-weight="700" fill="#1C3247">Yazılmayan forum yoktur</text>
    <text x="34" y="286" font-size="8.2" fill="#1C3247">üç ay sonra okuyucu bağlamı öğrenir</text>
    <text x="34" y="302" font-size="8.2" fill="#1C3247">bir kişinin hatası on kişiye ders olur</text>
    <text x="34" y="318" font-size="8.2" fill="#5D7789">"haberim yoktu" cümlesi kalmaz</text>
  </g>
</svg>
---
1. **Önce gündem paylaşılır:** Hangi kararların konuşulacağı önceden yazılır; katılım açıktır, etkilenenler ve uzmanlar forumda hazır bulunur.
2. **5 dakika sahibi anlatır:** Karar sahibi bağlamı ve önerdiği yolu anlatır. Forum bir onay kurulu değildir; kimse burada karar ilan etmez.
3. **10 dakika soru ve tavsiye:** Katılanlar deneyim, risk ve soru getirir. "Onaylıyorum" ya da "reddediyorum" cümlesi kurulmaz; konuşulan tek şey bağlamdır.
4. **Karar sahibinde kalır:** Oylama yoktur, kapanışta "karar şu oldu" denmez. Karar forumda değil, toplantıdan çıkan sahibinde kalır.
5. **Sahibi yazar:** Karar sahibi çıkışta kararını ve aldığı danışmayı herkese açık biçimde kayda geçirir (`docs/adr/` ya da ortak kayıt).
6. **Yazılmayan forum yoktur:** Kayıt sayesinde üç ay sonraki okuyucu bağlamı öğrenir; bir kişinin hatası on kişiye ders olur ve "haberim yoktu" kalmaz.
```

Neden bu kadar işe yarar? Advice Process'in en pahalı kısmı danışacak insanları bulmaktır. Forum bu maliyeti düşürür, çünkü etkilenenler ve uzmanlar zaten oradadır. Ayrıca "kim neye karar veriyor" bilgisi tek bir yerde toplanır; kimse iki hafta sonra "benim haberim yoktu" demez.

### Somut örnek (bu proje)
Tek kişilik bir projede forum yok gibi görünür, ama işlevi vardır: bu projede `docs/adr/` dizini ve oturum defterleri (`thoughts/ledgers/`; geliştiricinin bilgisayarında durur, herkese açık depoda yoktur) forumun yazılı hâlidir. Bir karar (ör. ADR-0007 MCP sunucusu) yalnız "şunu yaptım" demez; bağlamı, alternatifleri ve sonucu anlatır. Üç ay sonraki okuyucu (çoğu zaman sen ya da senin adına çalışan ajan) forumda oturmuş gibi bağlamı öğrenir. Buradan çıkan sonuç: kararın kendisi kadar, **kararı görülebilir kılan yer** de bir tasarım seçimidir.

### Sık yapılan hata
En yaygın hata forumu bir **onay kapısına** çevirmektir: gündem "onaya sunulacak kararlar" olur, insanlar el kaldırır, üç hafta içinde forum eski merkezî mimarın yeni adı hâline gelir. İkinci hata, forumu yalnız kıdemlilere açmak; o an hem bağlam hem öğrenme kaybolur. Üçüncüsü, sadece "büyük" kararları getirmek. Küçük kararlar forumun yakıtıdır, çünkü asıl öğrenme onlarda olur. Dördüncüsü, konuşulanı yazmamak: yazılmayan forum, üç ay sonra hiç yapılmamış sayılır.

### Görevlere geçmeden önce
Forum tasarımını beş maddede yazarken şu beş soruya cevap ver: (1) ne sıklıkla ve kaç dakika? (2) gündeme kim, nasıl madde ekler? (3) kimler davetli, bir sınır var mı? (4) çıktısı nerede yazılı olacak? (5) hangi cümle **yasak** (ipucu: "onaylıyorum"). İkinci görevde kararını yazarken üç başlık kullan: *Karar / Kime danıştım / Ne dediler ve ben ne yaptım*. Bu üçlü, yarınki ADR gününün taslağıdır.

## Görevler
- [ ] Ekibinde nasıl bir danışma forumu kurulabilir, 5 maddede tasarla
  > 1) Sıklık: her perşembe 40 dakika; gündem boşsa toplantı yapılmaz
  > 2) Gündem: karar sahibi en geç çarşamba ortak sayfaya kararını bir satırla ekler
  > 3) Katılım: açık; juniorlar ve nöbet ekibi de davetli, sınır yok
  > 4) Çıktı: karar sahibi aynı gün docs/adr/ altına kaydı açar
  > 5) Yasak cümle: "onaylıyorum" ve "reddediyorum"; yalnız soru, deneyim ve risk konuşulur
- [ ] Bir kararı forumda sunar gibi 'karar + kime danıştım + ne dediler' formatında yaz
  > Karar: stok kontrolünü senkron REST çağrısıyla yapacağım
  > Kime danıştım: stok servisinin sahibi, nöbet ekibi, ödeme akışını bilen kıdemli geliştirici
  > Ne dediler: stok servisi yavaşlarsa sipariş de yavaşlar; zaman aşımı ve devre kesici (circuit breaker) şart
  > Ne yaptım: 2 sn zaman aşımı ve devre kesici ekledim; kuyruk önerisini ekipte mesaj kuyruğu olmadığı için almadım
