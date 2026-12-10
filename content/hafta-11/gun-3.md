---
hafta: 11
gun: 3
baslik: "Replikasyon"
---

## Ders

### Bugün ne öğreneceksin?
Bugün aynı veriyi birden çok makinede tutmayı (**replikasyon**), bunun kaçınılmaz yan etkisi olan **gecikmeyi** ve bu gecikmenin kullanıcıya nasıl "sistem bozuk" gibi göründüğünü öğreneceksin. Sonunda şu cümleyi kurabileceksin: "Bu ekranda şu tutarlılık garantisini veriyorum, şunu vermiyorum."

### Temel kavramlar
**Replikasyon**, bir muhasebe defterinin **birden çok kopyasını** tutmaya benzer. Ortada bir **ANA DEFTER** (leader / lider) vardır; yeni kayıtlar yalnız oraya yazılır. Yanında **KOPYA DEFTERLER** (follower / replika) durur; bir kâtip, ana deftere düşen her satırı kopyalara geçirir. Neden? (a) Ana defter yanarsa veri kaybolmasın, (b) "bakiyem ne?" diye soran yüzlerce kişi ana deftere üşüşmesin, okumalar kopyalardan yapılsın.

Can alıcı nokta: **kâtip anında yetişemez.** Satırın kopyaya geçmesi 5 milisaniye de sürebilir, 5 saniye de. Bu gecikmeye **replikasyon gecikmesi (replication lag)** denir. Bu gecikme bir hata değil, **fiziğin faturasıdır**, çünkü kopyalar başka makinede, hatta başka şehirdedir.

Üç replikasyon modeli:

| Model | Kim yazabilir? | Ne zaman? | Ana bedeli |
|---|---|---|---|
| **Single-leader** (tek lider) | Tek düğüm. Kopyalar salt okunur. | Varsayılan seçim; klasik PostgreSQL/MySQL. | Lider darboğaz ve tek arıza noktası; çökerse yeni lider seçilene (failover) kadar yazma durur. |
| **Multi-leader** (çok lider) | Birden çok düğüm; sonra birbirlerine kopyalarlar. | Ayrı veri merkezleri; çevrimdışı çalışan istemciler (takvim uygulaması). | **Yazma çakışması:** iki lider aynı satırı farklı değiştirirse biri kazanmalı. Çakışma çözümü, çoğu ekibin başını yaktığı yerdir. |
| **Leaderless** (lidersiz) | Herhangi bir düğüm; istemci birden çok düğüme yazar. | Kullanılabilirlik (availability) şartsa; Dynamo tarzı (Cassandra, Riak). | Tutarlılığı **istemci** hesaplar: toplam n kopyadan kaçına yaz (w), kaçından oku (r)? `w + r > n` ise güncel veriyi görme ihtimalin yüksektir. Eskimiş düğümü onarmak (read repair) sana kalır. |

**Pratik kural:** Emin değilsen single-leader ile başla. Diğer ikisi sana kullanılabilirlik verir, karşılığında **çakışma çözümünü** sırtına yükler. Üstelik bunlar kod değil, iş kuralı kararlarıdır ("aynı anda iki şehirden değişen adres alanında hangisi kazanır?").

### Somut örnek
Bir alışveriş sitesinde ürünün altına **yorum yazıyorsun**. Yazma ANA DEFTERE gider; sayfayı yenilediğinde okuma **rastgele bir KOPYAdan** gelir.

- **read-your-writes (kendi yazdığını görebilme):** "Gönder"e bastın, yazma ana deftere düştü. Sayfa yenilendi ama okuma kâtibin yetişemediği kopyaya gitti: **yorumun yok**. Kullanıcı "yorumum kayboldu mu?" deyip **bir daha** yazar; artık iki yorum var. Veri kaybı YOK; kaybolmuş gibi **görünen** şey, geride kalmış bir kopyaydı. Garanti: *kullanıcı KENDİ yazdığını her zaman görmelidir.* Nasıl sağlanır: kullanıcının kendi değiştirdiği veriyi bir süre (örn. 1 dk) doğrudan liderden oku.
- **monotonic reads (okumanın geriye gitmemesi):** Bu kez yorumun göründü. Bir kez daha yeniledin; bu okuma **daha geride kalmış başka bir kopyaya** düştü ve yorumun **yine kayboldu**. Bu daha rahatsız edicidir: kullanıcı veriyi bir kez GÖRDÜ, sonra geri alındı. Garanti: *okumalar zamanda geriye gitmesin* (dikkat: "hep en güncelini görürsün" demek değildir). Nasıl sağlanır: aynı kullanıcı hep aynı kopyadan okusun (kullanıcı kimliğinin hash'ine, yani özet değerine göre kopya seç; böylece aynı kullanıcı hep aynı kopyaya düşer).

İlk sahneyi (read-your-writes) adım adım izle: yorumun nereye yazılıyor, nereden okunuyor?

```sahne
baslik: Yorumun neden kayboldu? Geride kalan kopyadan okuma
onek: replika
---
<svg viewBox="0 0 640 280" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Replikasyon: yorum ana deftere yazılır, kâtip onu Kopya A'ya geçirir ama Kopya B'ye henüz geçirmez, sayfa yenilenince okuma Kopya B'ye düşer ve yorum görünmez, kullanıcı yeniden yazar, çözüm kendi yazdığını bir süre liderden okumaktır">
  <defs>
    <marker id="replika-ok" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#5D7789"/></marker>
    <marker id="replika-ok-m" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#4F46E5"/></marker>
    <marker id="replika-ok-k" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#BE4433"/></marker>
    <marker id="replika-ok-t" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#C77A17"/></marker>
    <marker id="replika-ok-y" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#25804C"/></marker>
  </defs>
  <text x="320" y="24" text-anchor="middle" font-size="13" font-weight="700" fill="#1C3247" font-family="system-ui">Yorumun neden kayboldu?</text>

  <rect x="20" y="110" width="120" height="60" rx="9" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.5"/>
  <text x="80" y="134" text-anchor="middle" font-size="11" font-weight="700" fill="#4F46E5" font-family="system-ui">Sen</text>
  <text x="80" y="152" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">alışveriş sitesi</text>

  <rect x="260" y="44" width="150" height="80" rx="9" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
  <text x="335" y="64" text-anchor="middle" font-size="11" font-weight="700" fill="#186399" font-family="system-ui">Ana defter</text>
  <text x="335" y="80" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">lider (leader)</text>

  <rect x="470" y="44" width="150" height="80" rx="9" fill="#FFFFFF" stroke="#186399" stroke-width="1.5"/>
  <text x="545" y="64" text-anchor="middle" font-size="11" font-weight="700" fill="#186399" font-family="system-ui">Kopya A</text>
  <text x="545" y="80" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">replika</text>

  <rect x="470" y="176" width="150" height="80" rx="9" fill="#FFFFFF" stroke="#186399" stroke-width="1.5"/>
  <text x="545" y="196" text-anchor="middle" font-size="11" font-weight="700" fill="#186399" font-family="system-ui">Kopya B</text>
  <text x="545" y="212" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">replika</text>

  <g id="replika-adim-1">
    <text x="335" y="140" text-anchor="middle" font-size="9.5" fill="#186399" font-family="system-ui">yazmalar yalnız buraya</text>
    <text x="545" y="152" text-anchor="middle" font-size="9.5" fill="#186399" font-family="system-ui">okumalar buradan</text>
    <line x1="412" y1="84" x2="466" y2="84" stroke="#5D7789" stroke-width="1.4" stroke-dasharray="4 3" marker-end="url(#replika-ok)"/>
    <path d="M412,110 L440,110 L440,216 L466,216" fill="none" stroke="#5D7789" stroke-width="1.4" stroke-dasharray="4 3" marker-end="url(#replika-ok)"/>
    <text x="439" y="77" text-anchor="middle" font-size="9" font-style="italic" fill="#5D7789" font-family="system-ui">kâtip</text>
  </g>

  <g id="replika-adim-2">
    <line x1="142" y1="124" x2="256" y2="84" stroke="#4F46E5" stroke-width="1.6" marker-end="url(#replika-ok-m)"/>
    <text x="150" y="92" text-anchor="start" font-size="9.5" fill="#4F46E5" font-family="system-ui">Gönder: yorum</text>
    <rect x="272" y="92" width="60" height="22" rx="4" fill="#E9F4EE" stroke="#25804C" stroke-width="1.2"/>
    <text x="302" y="107" text-anchor="middle" font-size="9.5" fill="#25804C" font-family="system-ui">yorum 1</text>
  </g>

  <g id="replika-adim-3">
    <rect x="515" y="92" width="60" height="22" rx="4" fill="#E9F4EE" stroke="#25804C" stroke-width="1.2"/>
    <text x="545" y="107" text-anchor="middle" font-size="9.5" fill="#25804C" font-family="system-ui">yorum 1</text>
    <rect x="507" y="224" width="76" height="22" rx="4" fill="#FBE9E6" stroke="#BE4433" stroke-width="1.2"/>
    <text x="545" y="239" text-anchor="middle" font-size="9.5" fill="#BE4433" font-family="system-ui">yorum yok</text>
    <text x="434" y="170" text-anchor="end" font-size="9.5" font-weight="700" fill="#A86300" font-family="system-ui">replikasyon gecikmesi</text>
    <text x="434" y="184" text-anchor="end" font-size="9" fill="#5D7789" font-family="system-ui">5 ms de olabilir, 5 sn de</text>
  </g>

  <g id="replika-adim-4">
    <path d="M466,250 L60,250 L60,174" fill="none" stroke="#BE4433" stroke-width="1.6" stroke-dasharray="4 3" marker-end="url(#replika-ok-k)"/>
    <text x="260" y="242" text-anchor="middle" font-size="9.5" font-weight="700" fill="#BE4433" font-family="system-ui">sayfa yenilendi: yorum yok</text>
  </g>

  <g id="replika-adim-5">
    <line x1="142" y1="150" x2="256" y2="110" stroke="#C77A17" stroke-width="1.6" marker-end="url(#replika-ok-t)"/>
    <text x="150" y="168" text-anchor="start" font-size="9.5" fill="#A86300" font-family="system-ui">yeniden gönder</text>
    <rect x="338" y="92" width="60" height="22" rx="4" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.2"/>
    <text x="368" y="107" text-anchor="middle" font-size="9.5" fill="#A86300" font-family="system-ui">yorum 2</text>
  </g>

  <g id="replika-adim-6">
    <path d="M270,126 L270,196 L100,196 L100,174" fill="none" stroke="#25804C" stroke-width="1.6" marker-end="url(#replika-ok-y)"/>
    <text x="185" y="212" text-anchor="middle" font-size="9.5" font-weight="700" fill="#25804C" font-family="system-ui">1 dk liderden oku</text>
  </g>
</svg>
---
1. **Bir ana defter, iki kopya:** Yazmalar yalnız ana deftere (lider) gider, okumalar kopyalardan yapılır. Bir kâtip, ana deftere düşen her satırı kopyalara geçirir.
2. **Yorumu gönderirsin:** "Gönder"e bastığında yazma ana deftere düşer. Yorumun artık sistemde kayıtlı.
3. **Kâtip anında yetişemez:** Satır Kopya A'ya geçti, Kopya B'ye henüz geçmedi. Bu replikasyon gecikmesidir (replication lag); 5 milisaniye de sürebilir, 5 saniye de.
4. **Okuma geride kalan kopyaya düşer:** Sayfayı yenilediğinde okuma rastgele seçilen Kopya B'ye gider ve yorumun görünmez. Veri kaybı yok; geride kalmış bir kopya var.
5. **Aynı yorumu yeniden yazarsın:** "Yorumum kayboldu mu?" diye bir daha gönderirsin. Ana defterde artık iki yorum var.
6. **Garanti, read-your-writes:** Kullanıcının kendi değiştirdiği veri bir süre (örneğin 1 dakika) doğrudan liderden okunur. Böylece kullanıcı kendi yazdığını her zaman görür.
```

### Sık yapılan hata
**"Eventual consistency (nihai tutarlılık) kullanıyoruz" demeyi bir cevap sanmak.** Nihai tutarlılık yalnızca şunu söyler: yazmayı durdurursan kopyalar **eninde sonunda** eşitlenir. "Sonunda ne zaman?" sorusuna cevap vermez; ölçmezsen "sonunda" saatler sürebilir. Bu ifadeyi bir pazarlama lafı olarak değil, bir **mühendislik sözleşmesi** olarak ele almalısın ve sözleşme iki şeyi sayıyla yazmanı ister: (1) kabul edilen gecikme ("replikasyon gecikmesi p99 < 500 ms; 5 sn'yi aşarsa alarm"), (2) verdiğin garanti ("sepette read-your-writes var; yorum listesinde yalnızca nihai tutarlılık, en fazla ~1 sn geride"). Bunu yazabiliyorsan sözleşmen var; yazamıyorsan yalnızca **umudun** var.

### Görevlere geçmeden önce
Yukarıdaki iki durumun (read-your-writes ve monotonic reads) hiçbirinde veri kaybolmadı ve kod hatalı değildi; yine de sistem bozuk göründü. Mimarın işi "gecikme olacak mı?" diye sormak değil (olacak), **"hangi ekranda hangi garantiyi veriyorum?"** diye karar vermektir. Bu bir mimari karardır: bir ADR'ye ve bir danışmaya (Hafta 10, Advice Process) konu olur.

## Görevler
- [ ] Bu haftanın kaynaklarındaki DDIA Türkçe çalışma metnini oku (İngilizce kitabın replikasyon bölümü isteğe bağlı tamamlayıcıdır)
- [ ] Sistemindeki bir sorgu yolunda (veriyi bir kopyadan getiren istek) replikasyon gecikmesinin (replication lag) kullanıcıya etkisini analiz et
