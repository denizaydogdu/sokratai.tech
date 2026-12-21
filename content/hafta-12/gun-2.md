---
hafta: 12
gun: 2
baslik: "Ekip AI anlaşmasını yayınla"
---

## Ders

### Bugün ne öğreneceksin?
Bir ekipte AI kullanımını yöneten şey yasak listesi değil, **birlikte yazılmış bir anlaşmadır**. Bugün bu anlaşmanın hangi maddelerden oluştuğunu ve neden "dayatma" ile "anlaşma" arasındaki farkın sonucu belirlediğini öğreneceksin.

### Temel kavramlar
- **Ekip anlaşması (team agreement):** Ekibin, nasıl çalışacağına dair birlikte karar verip **yazıya döktüğü** kurallar. Yöneticinin tek başına yazdığı belge kural olur; ekibin birlikte yazdığı belge **norm** olur. Kurallara uyulur ya da uyulmaz; normları ise ekip üyeleri birbirine hatırlatarak yaşatır.
- **Sorumluluk maddesi ("commit eden sahiptir"):** Kodu gönderen kişi, üreteni AI olsa bile sonucun sahibidir. "AI yazdı" bir savunma değildir.
- **Doğrulama zinciri:** AI çıktısının hangi adımlardan geçtikten sonra kabul edildiği: derleniyor mu → testler var mı → gerçekten çalıştırıldı mı → insan okudu mu. Zincirin her halkası ayrı ayrı yazılır, "dikkatli olalım" denmez.
- **Şeffaflık:** AI'ın anlamlı katkı yaptığı yerin saklanmaması. Amaç etiketleme değil, ekibin **neyin nasıl üretildiğini** konuşabilmesi.
- **Bağlam hijyeni (Hafta 3):** Modele verilecek bağlamın bilinçli seçilmesi: gereksiz dosya, eski karar, çelişkili talimat vermemek.
- **KVKK / kişisel veri:** Gerçek müşteri verisi, kimlik bilgisi, sağlık verisi ve **sır** (şifre, token, anahtar) modele gönderilmez. Bu madde tartışmaya açılmaz; anlaşmanın sert sınırıdır.
- **Prompt/skill kütüphanesi:** İyi çalışan yönergelerin kişisel not defterlerinde değil, **repoda** durması. Böylece bilgi kişiye değil ekibe ait olur.

### Somut örnek
Bu proje bir örnektir: kök dizindeki `AGENTS.md` (`CLAUDE.md` ona yönlenen bir kısayoldur, yani symlink) tam olarak böyle bir anlaşmadır. İçindeki maddeler ALWAYS / ASK FIRST / NEVER (her zaman / önce sor / asla) etiketleriyle başlar: "Claude çağrısı yalnız `ai/` paketinden", "yeni bağımlılık için önce ADR", "API anahtarını koda/git'e koymak yasak". Dikkat et: bu maddeler ne belirsizdir ne de temenni; her biri **denetlenebilir**. Kimisini ArchUnit testi zorlar, kimisini insan gözden geçirir. Bir anlaşma maddesi, "nasıl kontrol edeceğiz?" sorusuna cevap veremiyorsa, o madde bir dilektir.

### Sık yapılan hata
Üç tuzak: (1) **Anlaşmayı tek kişinin yazıp duyurması.** Tartışılmadan gelen belge ilk sıkışık günde ihlal edilir; birlikte yazılan belge hatırlatılır. (2) **Yasak listesi yapmak.** "AI'la şunu yapmayın" listesi eskir ve insanları gizli kullanıma iter; bunun yerine **hangi doğrulamadan sonra kabul edilir** diye yaz. (3) **v1'i mükemmelleştirmeye çalışmak.** Anlaşma yaşayan bir belgedir; eksik ama yayınlanmış bir v1, mükemmel ama yayınlanmamış bir taslaktan iyidir. Tarih koy, üç ay sonra gözden geçir.

### Görevlere geçmeden önce
Toplantıya "onaylayın" diye değil, **üç soruyla** git: (1) Hangi işlerde AI'a güveniyoruz, hangilerinde güvenmiyoruz? (2) Bir AI çıktısının kabul edilmesi için hangi adımlar zorunlu? (3) Hangi veriler hiçbir koşulda modele gitmez? Bu üç sorunun cevabı, anlaşmanın iskeletidir; gerisi biçimdir.

**Derinleşmek istersen:** "Bu haftanın kaynakları" kutusundaki **Ajan Çalışma Zamanı Kontrolleri** metninin §3 "Görev başına yetki merdiveni" ve §5 "Ajanın uzanamadığı kontroller: kill switch, canary, log" bölümleri, bugünkü ilk soruya ("hangi işlerde AI'a güveniyoruz?") denetlenebilir bir cevap biçimi verir. Yetki merdiveni güveni "evet/hayır" yerine görev başına basamaklara böler (salt-oku, öner, onaylı yaz, serbest); kill switch (acil durdurma anahtarı) ise ajanın okuyabildiği ama değiştiremediği, ancak bir insanın bilinçli eylemiyle yeniden açılabilen bir bayraktır. İkisi de "nasıl kontrol edeceğiz?" sorusuna cevap verebilen anlaşma maddeleri olarak v1'e girebilir. Toplantı için şart değil; maddelerini somutlaştırmak istersen oku.

Anlaşmayı yayınlarken sırayı izle:

```sahne
baslik: Ekip AI anlaşması: üç sorudan yayınlanmış v1'e ve canlı kütüphaneye
onek: anlasma
---
<svg viewBox="0 0 640 436" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Ekip AI anlaşması altı adımda: toplantıya onaylatmaya değil üç soruyla git; anlaşmayı birlikte yaz, tek kişinin duyurduğu belge ilk sıkışık günde ihlal edilir; yasak listesi değil derleme, test, çalıştırma ve insan okumasından oluşan doğrulama zinciri yaz; KVKK verisi ve sırlar için sert sınırı ayrı yaz; eksik ama yayınlanmış v1'i tarih koyup üç ay sonra gözden geçir; iyi prompt ve skill'leri repodaki kütüphaneye taşı" font-family="system-ui">
  <defs>
    <marker id="anlasma-ok" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#5D7789"/></marker>
  </defs>
  <text x="320" y="22" text-anchor="middle" font-size="12.5" font-weight="700" fill="#1C3247">Ekip AI anlaşması: üç sorudan yayınlanmış v1'e ve canlı kütüphaneye</text>
  <text x="320" y="40" text-anchor="middle" font-size="8.8" fill="#5D7789">Kural yöneticinin yazdığı, norm ekibin birlikte yazdığı ve birbirine hatırlattığıdır.</text>

  <g id="anlasma-adim-1">
    <rect x="20" y="58" width="290" height="108" rx="9" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
    <circle cx="42" cy="79" r="10" fill="#186399"/>
    <text x="42" y="83" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">1</text>
    <text x="60" y="82" font-size="9.3" font-weight="700" fill="#1C3247">Üç soruyla toplantıya git</text>
    <text x="36" y="101" font-size="8.1" fill="#1C3247">1) Hangi işlerde AI'a güveniyoruz?</text>
    <text x="36" y="116" font-size="8.1" fill="#1C3247">2) Kabul için hangi doğrulama adımları zorunlu?</text>
    <text x="36" y="131" font-size="8.1" fill="#1C3247">3) Hangi veriler hiçbir koşulda modele gitmez?</text>
    <text x="36" y="146" font-size="8.1" fill="#5D7789">cevaplar iskelet; gerisi biçim</text>
  </g>

  <g id="anlasma-adim-2">
    <line x1="310" y1="112" x2="328" y2="112" stroke="#5D7789" stroke-width="1.6" marker-end="url(#anlasma-ok)"/>
    <rect x="330" y="58" width="290" height="108" rx="9" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
    <circle cx="352" cy="79" r="10" fill="#25804C"/>
    <text x="352" y="83" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">2</text>
    <text x="370" y="82" font-size="9.3" font-weight="700" fill="#1C3247">Birlikte yaz, duyurma</text>
    <text x="346" y="101" font-size="8.1" fill="#1C3247">tek kişinin duyurduğu belge ilk</text>
    <text x="346" y="116" font-size="8.1" fill="#1C3247">sıkışık günde ihlal edilir</text>
    <text x="346" y="131" font-size="8.1" fill="#1C3247">ekibin birlikte yazdığı belge norm olur</text>
    <text x="346" y="146" font-size="8.1" fill="#5D7789">birbirine hatırlatarak yaşatılır</text>
  </g>

  <g id="anlasma-adim-3">
    <line x1="475" y1="166" x2="475" y2="182" stroke="#5D7789" stroke-width="1.6" marker-end="url(#anlasma-ok)"/>
    <rect x="330" y="184" width="290" height="108" rx="9" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.5"/>
    <circle cx="352" cy="205" r="10" fill="#C77A17"/>
    <text x="352" y="209" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">3</text>
    <text x="370" y="208" font-size="9.3" font-weight="700" fill="#1C3247">Yasak listesi değil, doğrulama zinciri</text>
    <text x="346" y="227" font-size="8.1" fill="#1C3247">"AI'la bunu yapmayın" eskir, gizli kullanıma iter</text>
    <text x="346" y="242" font-size="8.1" fill="#1C3247">derlendi mi → test var mı → çalıştı mı → insan okudu mu</text>
    <text x="346" y="257" font-size="8.1" fill="#1C3247">"commit eden sahibidir"; "AI yazdı" savunma değil</text>
    <text x="346" y="272" font-size="8.1" fill="#5D7789">her madde denetlenebilir olmalı</text>
  </g>

  <g id="anlasma-adim-4">
    <line x1="330" y1="238" x2="312" y2="238" stroke="#5D7789" stroke-width="1.6" marker-end="url(#anlasma-ok)"/>
    <rect x="20" y="184" width="290" height="108" rx="9" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.5"/>
    <circle cx="42" cy="205" r="10" fill="#4F46E5"/>
    <text x="42" y="209" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">4</text>
    <text x="60" y="208" font-size="9.3" font-weight="700" fill="#1C3247">Sert sınırı ayrı yaz</text>
    <text x="36" y="227" font-size="8.1" fill="#1C3247">KVKK/kişisel veri ve sır (şifre, token, anahtar)</text>
    <text x="36" y="242" font-size="8.1" fill="#1C3247">hiçbir koşulda modele gitmez; tartışmaya kapalı</text>
    <text x="36" y="257" font-size="8.1" fill="#1C3247">şeffaflık: AI'ın anlamlı katkısı saklanmaz</text>
    <text x="36" y="272" font-size="8.1" fill="#5D7789">amaç etiketlemek değil, üretimi konuşmak</text>
  </g>

  <g id="anlasma-adim-5">
    <line x1="165" y1="292" x2="165" y2="308" stroke="#5D7789" stroke-width="1.6" marker-end="url(#anlasma-ok)"/>
    <rect x="20" y="310" width="290" height="108" rx="9" fill="#FBEDEA" stroke="#BE4433" stroke-width="1.5"/>
    <circle cx="42" cy="331" r="10" fill="#BE4433"/>
    <text x="42" y="335" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">5</text>
    <text x="60" y="334" font-size="9.3" font-weight="700" fill="#1C3247">v1'i yayınla, kusursuzu bekleme</text>
    <text x="36" y="353" font-size="8.1" fill="#1C3247">eksik ama yayınlanmış v1, mükemmel taslaktan iyidir</text>
    <text x="36" y="368" font-size="8.1" fill="#1C3247">tarih koy, üç ay sonra gözden geçir</text>
    <text x="36" y="383" font-size="8.1" fill="#1C3247">"nasıl kontrol edeceğiz?" sorusunu yanıtlamalı</text>
    <text x="36" y="398" font-size="8.1" fill="#5D7789">yanıtlayamıyorsa o madde bir dilektir</text>
  </g>

  <g id="anlasma-adim-6">
    <line x1="310" y1="364" x2="328" y2="364" stroke="#5D7789" stroke-width="1.6" marker-end="url(#anlasma-ok)"/>
    <rect x="330" y="310" width="290" height="108" rx="9" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
    <circle cx="352" cy="331" r="10" fill="#25804C"/>
    <text x="352" y="335" text-anchor="middle" font-size="9.2" font-weight="700" fill="#FFFFFF">6</text>
    <text x="370" y="334" font-size="9.3" font-weight="700" fill="#1C3247">İyi prompt'ları repoya taşı</text>
    <text x="346" y="353" font-size="8.1" fill="#1C3247">.claude/commands/ ya da .agents/skills</text>
    <text x="346" y="368" font-size="8.1" fill="#1C3247">ilk dosyalar: migration-incele.md, yeni-uc-ekle.md</text>
    <text x="346" y="383" font-size="8.1" fill="#1C3247">kural: sahibi ve tarihi yazılır</text>
    <text x="346" y="398" font-size="8.1" fill="#5D7789">gerçek müşteri verisi ve sır girmez</text>
  </g>
</svg>
---
1. **Üç soruyla toplantıya git:** (1) Hangi işlerde AI'a güveniyoruz, hangilerinde güvenmiyoruz? (2) Bir AI çıktısının kabul edilmesi için hangi doğrulama adımları zorunlu? (3) Hangi veriler hiçbir koşulda modele gitmez? Cevaplar iskelettir, gerisi biçimdir.
2. **Birlikte yaz, duyurma:** Tek kişinin yazıp duyurduğu belge ilk sıkışık günde ihlal edilir; ekibin birlikte yazdığı belge norm olur ve birbirine hatırlatarak yaşatılır.
3. **Yasak listesi değil, doğrulama zinciri yaz:** "AI'la şunu yapmayın" listesi eskir ve gizli kullanıma iter. Her maddeyi denetlenebilir yaz: derlendi mi → test var mı → çalıştı mı → insan okudu mu; ayrıca "commit eden sahibidir, AI yazdı savunma değildir" ilkesini ekle.
4. **Sert sınırı ayrı yaz:** KVKK/kişisel veri ve sırlar (şifre, token, anahtar) hiçbir koşulda modele gitmez; bu madde tartışmaya kapalıdır. Şeffaflık maddesiyle AI'ın anlamlı katkısının saklanmamasını yaz.
5. **v1'i yayınla, kusursuzu bekleme:** Eksik ama yayınlanmış v1, mükemmel ama yayınlanmamış taslaktan iyidir; tarih koy ve üç ay sonra gözden geçir. Her madde "nasıl kontrol edeceğiz?" sorusunu yanıtlamalı; yanıtlayamıyorsa o madde bir dilektir.
6. **İyi prompt'ları repoya taşı:** Prompt/skill kütüphanesi kişisel not defterinde değil repoda durur (`.claude/commands/` veya `.agents/skills`); ilk dosyalar `migration-incele.md` ve `yeni-uc-ekle.md` olur, sahibi ve tarihi yazılır, gerçek müşteri verisi ve sır girmez.
```

## Görevler
- [ ] Ekip toplantısında anlaşmayı tartışıp v1'i yayınla
- [ ] Prompt/skill kütüphanesi için repo dizinini aç (.claude/commands veya .agents/skills)
  > Dizin: .claude/commands/ (ekip Claude Code kullanıyor)
  > İlk dosyalar: migration-incele.md (geri alma planı var mı?), yeni-uc-ekle.md (DTO, doğrulama, test)
  > Kural: kişisel not defterindeki iyi prompt buraya PR ile girer; sahibi ve tarihi yazılır
  > Dizindeki ilk not: "Bu prompt'lara gerçek müşteri verisi ve sır yazılmaz"
