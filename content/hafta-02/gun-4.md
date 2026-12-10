---
hafta: 2
gun: 4
baslik: "Kademeli Açma (Progressive disclosure) pratiği"
---

## Ders

### Bugün ne öğreneceksin?
Üç gündür parçaları kurdun: harita (Gün 1), ağaç (Gün 2), karar kayıtları (Gün 3). Bugün bunların birlikte oluşturduğu tekniğin adını ve tekniğin **çalıştığını nasıl sınayacağını** öğreneceksin: kademeli açma (progressive disclosure).

### Temel kavramlar
- **Kademeli açma (progressive disclosure):** bilgiyi baştan yüklemek yerine **ihtiyaç anına ertelemek**. Benzetme: havaalanı. Girişte sana 400 sayfalık el kitabı vermezler; **tabela** koyarlar: *"Gidiş ▲ 2. kat"*. 2. katta yeni bir tabela: *"Check-in D kontuarları →"*. Her adımda yalnız bir sonraki adım kadar bilgi alırsın, yine de doğru kapıya varırsın.
- **Katman 1 (her zaman okunan; küçük, sabit):** `AGENTS.md`. Her oturumda bağlama girer, bu yüzden kısa tutulur (bu depoda bu ders yazılırken yaklaşık 100 satırdı; güncelini kendin ölç: `wc -l AGENTS.md`).
- **Katman 2 (işaretçinin gösterdiği; orta):** `ARCHITECTURE.md`, `docs/adr/`, `docs/exec-plans/`, `docs/tech-debt-tracker.md`. Yalnız o görev gerektirince açılır.
- **Katman 3 (kodun kendisi; büyük):** ilgili sınıf ve test dosyaları. En sona kalır, çünkü en çok yer kaplayan ve göreve en özgü olan budur.

Gün 1'de bağlamın **kıt** olduğunu gördün. Kademeli açma bu kıtlığın çözümüdür: bilgiyi silmezsin, **ertelersin**.

### Somut örnek
Bu projede gerçek bir soru: *"Cevap önbelleği için Redis ekleyelim mi?"*
- **Adım 1 (Katman 1):** Ajan `AGENTS.md`'yi okur. Sınırlar bölümünde şu satırı bulur: **"ASK FIRST: yeni bağımlılık (önce docs/adr/'ye ADR)."** Bu satır cevabı vermez, **kapıyı gösterir.**
- **Adım 2 (Katman 2):** İşaretçiyi izler, `docs/adr/` dizinini açar. `0001-spring-boot-spring-ai.md` ve `0004-openrouter-saglayici.md` dosyalarını görür; bağımlılık kararlarının bu depoda nasıl gerekçelendirildiğini (Durum / Bağlam / Karar / Alternatifler / Sonuçlar) oradan öğrenir.
- **Adım 3 (Katman 3):** Ancak bundan sonra koda iner ve gerçekten bir önbellek katmanı gerekip gerekmediğine bakar.
- **Sonuç:** Ajan **kod yazmaya başlamadan** durur ve *"Bu yeni bir bağımlılık; önce sıradaki ADR numarasıyla bir taslak yazayım, onaylar mısın?"* der. Toplam okuduğu: kısa AGENTS.md artı 1-2 ADR. Ansiklopedi yaklaşımında bütün ADR'lerin ve tüm mimari metnin tamamı baştan yüklenecek, valizde koda yer kalmayacaktı.

Sistemin çalıştığının kanıtı şu testtir: ajan **bilmediği** bir şeyi, **nerede arayacağını bilerek** bulabiliyor mu? AGENTS.md'yi okuduktan sonra "bilmiyorum" diyorsa harita eksiktir; her şeyi baştan okuyorsa harita ansiklopedileşmiştir. Doğru davranış: **kısa okuma → doğru sıçrama → derin okuma.**

Redis sorusunu adım adım izle: ajan hangi katmanı ne zaman açıyor ve bağlamı ne kadar doluyor?

```sahne
baslik: Kademeli açma: ajan Redis sorusunda hangi dosyayı ne zaman açar?
onek: acma
---
<svg viewBox="0 0 640 300" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Kademeli açma: ajan önce yalnız AGENTS.md'yi okur, ASK FIRST satırı onu docs/adr/ dizinine yönlendirir, iki ADR'yi açar, ardından ilgili koda iner, kod yazmadan durup ADR taslağı için onay ister; bağlam penceresinde koda yer kalır, ansiklopedi yaklaşımında kalmazdı">
  <defs>
    <marker id="acma-ok" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#5D7789"/></marker>
    <marker id="acma-ok-t" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#C77A17"/></marker>
  </defs>
  <text x="320" y="24" text-anchor="middle" font-size="13" font-weight="700" fill="#1C3247" font-family="system-ui">Kademeli açma: neyi, ne zaman açar?</text>

  <rect x="150" y="50" width="200" height="44" rx="8" fill="#FFFFFF" stroke="#9DB4C6" stroke-width="1.5" stroke-dasharray="5 4"/>
  <text x="250" y="76" text-anchor="middle" font-size="10.5" fill="#9DB4C6" font-family="system-ui">Katman 1: AGENTS.md</text>
  <rect x="150" y="114" width="200" height="60" rx="8" fill="#FFFFFF" stroke="#9DB4C6" stroke-width="1.5" stroke-dasharray="5 4"/>
  <text x="250" y="148" text-anchor="middle" font-size="10.5" fill="#9DB4C6" font-family="system-ui">Katman 2: docs/</text>
  <rect x="150" y="194" width="200" height="80" rx="8" fill="#FFFFFF" stroke="#9DB4C6" stroke-width="1.5" stroke-dasharray="5 4"/>
  <text x="250" y="238" text-anchor="middle" font-size="10.5" fill="#9DB4C6" font-family="system-ui">Katman 3: kod</text>

  <text x="460" y="52" text-anchor="middle" font-size="10.5" font-weight="700" fill="#1C3247" font-family="system-ui">Bağlam penceresi</text>
  <rect x="430" y="60" width="60" height="210" rx="4" fill="#FFFFFF" stroke="#1C3247" stroke-width="1.5"/>

  <g id="acma-adim-1">
    <rect x="16" y="50" width="118" height="50" rx="8" fill="#FFFFFF" stroke="#1C3247" stroke-width="1.5"/>
    <text x="75" y="68" text-anchor="middle" font-size="10.5" font-weight="700" fill="#1C3247" font-family="system-ui">Soru</text>
    <text x="75" y="86" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">Redis ekleyelim mi?</text>
  </g>

  <g id="acma-adim-2">
    <line x1="136" y1="72" x2="146" y2="72" stroke="#5D7789" stroke-width="1.4" marker-end="url(#acma-ok)"/>
    <rect x="150" y="50" width="200" height="44" rx="8" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
    <text x="250" y="70" text-anchor="middle" font-size="10.5" font-weight="700" fill="#186399" font-family="system-ui">Katman 1: AGENTS.md</text>
    <text x="250" y="86" text-anchor="middle" font-size="9" fill="#5D7789" font-family="system-ui">kısa, her oturumda okunur</text>
    <rect x="432" y="250" width="56" height="18" fill="#186399"/>
    <text x="500" y="263" text-anchor="start" font-size="9" fill="#186399" font-family="ui-monospace, monospace">AGENTS.md</text>
  </g>

  <g id="acma-adim-3">
    <rect x="16" y="124" width="118" height="54" rx="8" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.5"/>
    <text x="75" y="142" text-anchor="middle" font-size="10" font-weight="700" fill="#A86300" font-family="system-ui">ASK FIRST:</text>
    <text x="75" y="156" text-anchor="middle" font-size="9" fill="#1C3247" font-family="system-ui">yeni bağımlılık</text>
    <text x="75" y="170" text-anchor="middle" font-size="9" fill="#1C3247" font-family="ui-monospace, monospace">→ docs/adr/</text>
    <path d="M160,96 L160,106 L75,106 L75,120" fill="none" stroke="#C77A17" stroke-width="1.4" marker-end="url(#acma-ok-t)"/>
    <line x1="136" y1="150" x2="146" y2="150" stroke="#C77A17" stroke-width="1.6" marker-end="url(#acma-ok-t)"/>
  </g>

  <g id="acma-adim-4">
    <rect x="150" y="114" width="200" height="60" rx="8" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.5"/>
    <text x="250" y="134" text-anchor="middle" font-size="10.5" font-weight="700" fill="#4F46E5" font-family="system-ui">Katman 2: docs/adr/</text>
    <text x="250" y="150" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">0001 ve 0004 açık</text>
    <text x="250" y="165" text-anchor="middle" font-size="9" font-style="italic" fill="#5D7789" font-family="system-ui">öbür belgeler kapalı</text>
    <rect x="432" y="222" width="56" height="26" fill="#4F46E5"/>
    <text x="500" y="239" text-anchor="start" font-size="9" fill="#4F46E5" font-family="system-ui">2 ADR</text>
  </g>

  <g id="acma-adim-5">
    <line x1="250" y1="176" x2="250" y2="190" stroke="#5D7789" stroke-width="1.4" marker-end="url(#acma-ok)"/>
    <rect x="150" y="194" width="200" height="80" rx="8" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.5"/>
    <text x="250" y="222" text-anchor="middle" font-size="10.5" font-weight="700" fill="#A86300" font-family="system-ui">Katman 3: kod</text>
    <text x="250" y="240" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">ilgili sınıf ve testler</text>
    <text x="250" y="258" text-anchor="middle" font-size="9" font-style="italic" fill="#5D7789" font-family="system-ui">en sona kalır</text>
    <rect x="432" y="180" width="56" height="40" fill="#C77A17"/>
    <text x="500" y="204" text-anchor="start" font-size="9" fill="#A86300" font-family="system-ui">ilgili kod</text>
    <text x="460" y="120" text-anchor="middle" font-size="9" font-weight="700" fill="#25804C" font-family="system-ui">yer var</text>
  </g>

  <g id="acma-adim-6">
    <line x1="148" y1="234" x2="138" y2="234" stroke="#5D7789" stroke-width="1.4" marker-end="url(#acma-ok)"/>
    <rect x="16" y="196" width="118" height="78" rx="8" fill="#1C3247"/>
    <text x="75" y="216" text-anchor="middle" font-size="10" font-weight="700" fill="#FFFFFF" font-family="system-ui">Kod yazmadan</text>
    <text x="75" y="231" text-anchor="middle" font-size="9.5" fill="#EAF1F7" font-family="system-ui">durur ve sorar:</text>
    <text x="75" y="250" text-anchor="middle" font-size="9.5" fill="#EAF1F7" font-family="system-ui">ADR taslağını</text>
    <text x="75" y="264" text-anchor="middle" font-size="9.5" fill="#EAF1F7" font-family="system-ui">onaylar mısın?</text>
  </g>

  <g id="acma-adim-7">
    <text x="591" y="52" text-anchor="middle" font-size="9.5" font-weight="700" fill="#BE4433" font-family="system-ui">Ansiklopedi</text>
    <rect x="566" y="60" width="50" height="210" rx="4" fill="#FBE9E6" stroke="#BE4433" stroke-width="1.5" stroke-dasharray="5 4"/>
    <text x="591" y="100" text-anchor="middle" font-size="9" fill="#BE4433" font-family="system-ui">bütün</text>
    <text x="591" y="114" text-anchor="middle" font-size="9" fill="#BE4433" font-family="system-ui">ADR'ler</text>
    <text x="591" y="128" text-anchor="middle" font-size="9" fill="#BE4433" font-family="system-ui">+ mimari</text>
    <text x="591" y="142" text-anchor="middle" font-size="9" fill="#BE4433" font-family="system-ui">metin</text>
    <text x="591" y="240" text-anchor="middle" font-size="9" fill="#BE4433" font-family="system-ui">koda</text>
    <text x="591" y="254" text-anchor="middle" font-size="9" font-weight="700" fill="#BE4433" font-family="system-ui">yer yok</text>
  </g>
</svg>
---
1. **Soru gelir:** "Cevap önbelleği için Redis ekleyelim mi?" Ajanın bağlam penceresi (context window) bu iş için henüz boş.
2. **Katman 1:** Ajan önce yalnız `AGENTS.md`'yi okur. Dosya kısadır ve her oturumda bağlama girer; pencerede küçük bir yer kaplar.
3. **Tabela:** Sınırlar bölümünde "ASK FIRST: yeni bağımlılık (önce docs/adr/'ye ADR)" satırını bulur. Bu satır cevabı vermez, kapıyı gösterir.
4. **Katman 2:** İşaretçiyi izleyip `docs/adr/` dizinini açar ve yalnız `0001` ile `0004` dosyalarını okur. Öbür belgeler erişilebilir durumda ama kapalı kalır.
5. **Katman 3:** Ancak bundan sonra koda iner ve önbellek katmanının gerçekten gerekip gerekmediğine bakar. Pencerede koda hâlâ yer vardır.
6. **Dur ve sor:** Ajan kod yazmaya başlamadan durur: "Bu yeni bir bağımlılık; önce sıradaki ADR numarasıyla bir taslak yazayım, onaylar mısın?"
7. **Karşılaştır:** Ansiklopedi yaklaşımında bütün ADR'ler ve tüm mimari metin baştan yüklenirdi, koda yer kalmazdı. Kademeli açmada sıra şudur: kısa okuma, doğru sıçrama, derin okuma.
```

### Sık yapılan hata
- **Haritayı da varış noktası yapmak.** Ajan bir şeyi bulamayınca cevabı doğrudan AGENTS.md'ye yazarsın. Birkaç hafta sonra harita ansiklopediye döner ve teknik çöker, çünkü Katman 1 artık küçük değildir. Her ekleme öncesi sor: *bu satır bir sıçrama tahtası mı, yoksa varış noktası mı?*
- **İşaretçiyi belirsiz bırakmak.** *"Mimari kararlar belgelenmiştir"* bir işaretçi değildir; *"Kararlar: docs/adr/"* işaretçidir. Ajan tahmin etmez, adres izler.
- **Kademeli açmayı "bilgiyi gizlemek" sanmak.** Hiçbir şey gizlenmiyor; her şey erişilebilir durumda, sadece hepsi aynı anda **açık** değil.
- **"Kademeli"yi zorluk sırası sanmak.** Kademeli olan belgenin zorluğu değil, açılma **anıdır**.

### Görevlere geçmeden önce
Aşağıdaki iki görev sistemi iki yönden sınar: birincisi haritadan ağaca doğru bakar (her başlığın gerçekten bir karşılığı var mı? Kırık işaretçi, hiç olmayan işaretçiden kötüdür), ikincisi ajanın gözünden bakar. İkinci görevde izleyeceğin şey cevabın doğruluğu değil, **ajanın hangi dosyaları açtığıdır**.

## Görevler
- [ ] AGENTS.md'ndeki her başlığın docs/ altında karşılığı olduğunu doğrula
  > Kararlar: docs/adr/ → var, 1 dosya. Tamam.
  > Ödeme akışı: docs/odeme-akisi.md → var. Tamam.
  > Planlar: docs/exec-plans/ → klasör var ama AGENTS.md'de hiç geçmiyordu; işaretçi eklendi.
  > Kırık işaretçi: "Güvenlik: docs/SECURITY.md" yazıyor ama dosya yok; satır silindi.
- [ ] Claude Code/Codex'e repoda bir soru sor; doğru belgeye gidip gitmediğini izle
  > Soru: "Ödeme çağrısı zaman aşımına düşerse neden yeniden denemiyoruz?"
  > Açtığı dosyalar: AGENTS.md → docs/odeme-akisi.md → OdemeIstemcisi.java
  > Sonuç: kodu okumadan önce kararı buldu; cevabı belgedeki gerekçeyle verdi.
  > Gözlem: AGENTS.md'den önce src/ içinde "retry" kelimesini aradı; sıçrama doğru ama ilk adım gereksizdi.
