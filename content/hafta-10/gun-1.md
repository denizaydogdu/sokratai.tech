---
hafta: 10
gun: 1
baslik: "Advice Process: merkeziyetsiz mimari karar"
---

## Ders

### Bugün ne öğreneceksin?
Hafta 1-9'da sistemleri kurmayı öğrendin; Hafta 10 ve 12 **liderlik** haftalarıdır: kararları nasıl kolaylaştıracağın, insanı ve ajanı nasıl aynı hizada tutacağın. Bugün Harmel-Law'ın Advice Process'ini (Danışma Süreci) öğreneceksin. Günün sonunda "kim karar verir?" sorusuna ekibinde uygulanabilir bir cevabın olacak.

### Temel kavramlar
- **Mimari karar:** geri dönmesi pahalı olan teknik seçim. "Redis ekleyelim mi", "bu iki servisi ayıralım mı" mimari karardır; değişken adı seçmek değildir.
- **Danışma (advice):** bir kararı vermeden önce, o karardan etkilenecek ve o konuyu bilen insanlara sorup gerçekten dinlemek. Onay istemek değildir, oy toplamak hiç değildir.
- **Advice Process:** **Herkes** bir mimari karar verebilir, ama iki gruba danışmak **zorundadır**: (1) karardan anlamlı biçimde **etkilenenler**, (2) o konuda **uzmanlığı** olanlar. Karar veren, gelen tavsiyeyi uygulamak zorunda değildir; samimiyetle danışıp dinlemek zorundadır.
- **Konsensüs (consensus):** herkesin uzlaşması. Advice Process bu **değildir**: tek karar verici vardır, kimsenin veto hakkı yoktur.

En kolay benzetme: **ameliyat kararını cerrah verir.** Ama önce hastaya (etkilenen) ve anestezi uzmanına (uzman) danışmak zorundadır. Ne hasta oylama yapar ne hastane komitesi toplanır. Karar cerrahındır, ama danışmadan bıçağa uzanamaz.

Gerçek bir sahne: **Ayşe** sipariş sorgularının yavaşladığını görüyor ve "önbellek (cache) olarak Redis ekleyelim" diyor.

1. **Kararı Ayşe verir**, yöneticisi ya da baş mimar değil. Sorunu gören, bağlamı taşıyan kişi odur; onay için sıraya girmez.
2. **Etkilenenlere danışır.** Redis'i Ayşe ekleyecek ama gece 03:00'te çöktüğünde ayağa kaldıran o olmayacak. Nöbet ekibi sorar: "Yedeklemesi, izlemesi, alarmı var mı? Nöbet listemize bir bileşen daha ekliyorsun." Diğer geliştiriciler sorar: "Yerel ortamda herkes bir Redis daha kaldıracak mı?"
3. **Uzmana danışır.** Daha önce Redis işletmiş **Mehmet**: "Önbellek geçersizleştirmeye dikkat: sipariş güncellenince eski kaydı silmezsen kullanıcıya eski veri gösterirsin. Bellek dolunca Redis kayıtları silmeye başlar; önbelleği 'kaynak' sanıp veriyi orada tutarsan kaybedersin."
4. **Dinlemek zorunda, uygulamak zorunda değil.** Ayşe uyarıyı tartıp yine Redis'te karar kılabilir ya da "asıl sorun N+1 sorgusuymuş, önce indeks ekleyeyim" deyip kendi fikrinden vazgeçebilir. Sürecin en sık faydası budur: kötü kararların çoğu danışma sırasında kendiliğinden elenir.
5. **Kararı ve aldığı danışmayı ADR'ye yazar:** karar, bağlam, kime danıştım, ne dediler, hangi tavsiyeyi neden almadım.

Ayşe'nin Redis kararını baştan sona adım adım izle.

```sahne
baslik: Danışma süreci: Ayşe kime danışır, kararı kim verir?
onek: danisma
---
<svg viewBox="0 0 640 290" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Danışma süreci: Ayşe yavaş sorgular için Redis önerir, etkilenenlere ve uzmana danışır, tavsiyeleri dinleyip tartar, kararı kendisi verir ve ADR'ye yazar">
  <defs>
    <marker id="danisma-ok" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#5D7789"/></marker>
    <marker id="danisma-ok-t" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#C77A17"/></marker>
    <marker id="danisma-ok-m" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#4F46E5"/></marker>
    <marker id="danisma-ok-y" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#25804C"/></marker>
  </defs>
  <text x="320" y="24" text-anchor="middle" font-size="13" font-weight="700" fill="#1C3247" font-family="system-ui">Danışma süreci: kime danışılır, kim karar verir?</text>

  <rect x="250" y="118" width="140" height="56" rx="9" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
  <text x="320" y="142" text-anchor="middle" font-size="11" font-weight="700" fill="#186399" font-family="system-ui">Ayşe</text>
  <text x="320" y="160" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">karar sahibi</text>

  <g id="danisma-adim-1">
    <rect x="240" y="44" width="160" height="50" rx="8" fill="#FFFFFF" stroke="#1C3247" stroke-width="1.5"/>
    <text x="320" y="64" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">Sorun: sorgular yavaş</text>
    <text x="320" y="82" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">Öneri: Redis önbellek</text>
    <line x1="320" y1="96" x2="320" y2="114" stroke="#5D7789" stroke-width="1.6" marker-end="url(#danisma-ok)"/>
  </g>

  <g id="danisma-adim-2">
    <rect x="20" y="44" width="190" height="92" rx="9" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.5"/>
    <text x="115" y="64" text-anchor="middle" font-size="11" font-weight="700" fill="#A86300" font-family="system-ui">Etkilenenler</text>
    <text x="115" y="82" text-anchor="middle" font-size="9.5" font-weight="700" fill="#1C3247" font-family="system-ui">Nöbet ekibi:</text>
    <text x="115" y="96" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">yedek, izleme, alarm var mı?</text>
    <text x="115" y="112" text-anchor="middle" font-size="9.5" font-weight="700" fill="#1C3247" font-family="system-ui">Geliştiriciler:</text>
    <text x="115" y="126" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">yerelde bir Redis daha mı?</text>
    <line x1="248" y1="130" x2="214" y2="100" stroke="#C77A17" stroke-width="1.6" marker-end="url(#danisma-ok-t)"/>
  </g>

  <g id="danisma-adim-3">
    <rect x="20" y="180" width="190" height="92" rx="9" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.5"/>
    <text x="115" y="200" text-anchor="middle" font-size="11" font-weight="700" fill="#4F46E5" font-family="system-ui">Uzman: Mehmet</text>
    <text x="115" y="220" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">Güncellemede eski kaydı sil.</text>
    <text x="115" y="236" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">Bellek dolunca Redis siler:</text>
    <text x="115" y="252" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">önbellek kaynak değildir.</text>
    <line x1="248" y1="158" x2="214" y2="188" stroke="#4F46E5" stroke-width="1.6" marker-end="url(#danisma-ok-m)"/>
  </g>

  <g id="danisma-adim-4">
    <line x1="214" y1="118" x2="246" y2="146" stroke="#5D7789" stroke-width="1.4" stroke-dasharray="4 3" marker-end="url(#danisma-ok)"/>
    <line x1="214" y1="206" x2="246" y2="172" stroke="#5D7789" stroke-width="1.4" stroke-dasharray="4 3" marker-end="url(#danisma-ok)"/>
    <rect x="240" y="206" width="160" height="50" rx="8" fill="#FFFFFF" stroke="#5D7789" stroke-width="1.5" stroke-dasharray="5 4"/>
    <text x="320" y="226" text-anchor="middle" font-size="10" font-weight="700" fill="#1C3247" font-family="system-ui">Dinler ve tartar</text>
    <text x="320" y="242" text-anchor="middle" font-size="9" fill="#5D7789" font-family="system-ui">uymak zorunda değil, veto yok</text>
    <line x1="320" y1="204" x2="320" y2="178" stroke="#5D7789" stroke-width="1.4" marker-end="url(#danisma-ok)"/>
  </g>

  <g id="danisma-adim-5">
    <line x1="392" y1="146" x2="426" y2="146" stroke="#25804C" stroke-width="1.6" marker-end="url(#danisma-ok-y)"/>
    <rect x="430" y="110" width="190" height="72" rx="9" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
    <text x="525" y="132" text-anchor="middle" font-size="11" font-weight="700" fill="#25804C" font-family="system-ui">Karar: Ayşe verir</text>
    <text x="525" y="150" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">Redis mi, önce indeks mi?</text>
    <text x="525" y="166" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">seçim de sorumluluk da onun</text>
  </g>

  <g id="danisma-adim-6">
    <line x1="525" y1="184" x2="525" y2="206" stroke="#5D7789" stroke-width="1.6" marker-end="url(#danisma-ok)"/>
    <rect x="430" y="210" width="190" height="70" rx="8" fill="#1C3247"/>
    <text x="525" y="230" text-anchor="middle" font-size="11" font-weight="700" fill="#FFFFFF" font-family="system-ui">ADR</text>
    <text x="525" y="248" text-anchor="middle" font-size="9.5" fill="#EAF1F7" font-family="system-ui">karar, bağlam, kime danıştı,</text>
    <text x="525" y="264" text-anchor="middle" font-size="9.5" fill="#EAF1F7" font-family="system-ui">ne dediler, neyi neden almadı</text>
  </g>
</svg>
---
1. **Sorun ve karar sahibi:** Ayşe sipariş sorgularının yavaşladığını görür ve önbellek olarak Redis önerir. Kararı o verir; yöneticisinin ya da baş mimarın onayı için sıraya girmez.
2. **Etkilenenlere danışır:** Nöbet ekibi yedekleme, izleme ve alarmı sorar; diğer geliştiriciler yerel ortamda herkesin bir Redis daha kaldırıp kaldırmayacağını sorar.
3. **Uzmana danışır:** Redis'i daha önce işletmiş Mehmet iki uyarı yapar: sipariş güncellenince eski kaydı silmezsen kullanıcı eski veriyi görür; bellek dolunca Redis kayıt siler, bu yüzden önbellek verinin kaynağı olamaz.
4. **Dinler ve tartar:** Tavsiyeler Ayşe'ye döner. Onları samimiyetle dinlemek zorundadır ama uygulamak zorunda değildir. Kimsenin veto hakkı yoktur, oylama da yapılmaz.
5. **Kararı tek kişi verir:** Ayşe uyarıları tartıp yine Redis'i seçebilir ya da asıl sorunun N+1 sorgusu olduğunu görüp önce indeks ekleyebilir. Kötü kararların çoğu danışma sırasında kendiliğinden elenir.
6. **ADR'ye yazar:** Karar, bağlam, kime danıştığı, ne dedikleri ve hangi tavsiyeyi neden almadığı kayda geçer.
```

| Yol | Kim karar verir? | Sorunu |
|---|---|---|
| Klasik (tek mimar onaylar) | Baş mimar | Darboğaz: herkes onun takvimini bekler, o da her sistemi bilemez |
| Konsensüs (herkes uzlaşmalı) | Herkes | Yavaş ve sulandırılmış: tek "hayır" kilitler, sonuç kimsenin inanmadığı orta yol olur |
| Advice Process | Karar sahibi (tek kişi) | Danışma emek ister; karşılığında hız, bağlam ve net sorumluluk |

### Somut örnek (bu proje)
`docs/adr/0004-openrouter-saglayici.md` bu yaklaşımın kayıt tarafının küçük ölçekli bir örneğidir: sağlayıcı seçimi bir kişinin kararıdır ve tek kişilik projede danışılacak bir ekip yoktur, ama bağlamı, alternatifleri ve sonuçları yazılıdır. `docs/adr/0005` ise vektör deposu için aynı şeyi yapar ve peşinen "not tabanı büyürse pgvector'a geçiş bu ADR'yi supersede eder" der, yani yeni karar bu kaydın yerine geçecektir. Karar en baştan **geri alınabilir** ilan edilmiştir.

### Sık yapılan hata
En yaygın hata, danışmayı onaya çevirmektir: "Herkes olur derse yaparım." O an konsensüse geçmişsindir ve süreç durur. İkincisi, gelen her tavsiyeyi uygulamak zorunda olduğunu sanmak; bu da kararı kalabalığa devretmektir. Üçüncüsü, danışmayı kararı verdikten sonra yapmak; buna danışma değil, duyuru denir.

### Görevlere geçmeden önce
Danışmanın iki listesini ayrı tut: **etkilenenler** (bu kararla yaşayacak olanlar: nöbet, test, diğer ekipler) ve **uzmanlar** (bunu daha önce yapmış olanlar). Görevde kendi son kararını incelerken bu iki listeyi isim isim yaz ve şunu sor: bu kişilerle konuşsaydım kararım değişir miydi? Cevap "belki" bile olsa, süreç zaten kazandırmış demektir.

## Görevler
- [ ] Türkçe çalışma metnini oku ("Bu haftanın kaynakları" kutusundan)
- [ ] Son verdiğin bir teknik kararı al; kimlere (etkilenen + uzman) danışman gerekirdi, listele
  > Karar: ödeme sağlayıcı çağrısına 3 denemeli yeniden deneme (retry) ekledim
  > Etkilenenler: nöbet ekibi (alarm ve yük), muhasebe (çift tahsilat riski), mobil ekip (bekleme süresi)
  > Uzmanlar: ödeme entegrasyonunu daha önce yazan arkadaş, sağlayıcının teknik destek ekibi
  > Danışsaydım değişirdi: idempotency anahtarı olmadan retry çift tahsilat yapabilir, bunu sonradan fark ettim
