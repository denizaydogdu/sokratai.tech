---
hafta: 3
gun: 3
baslik: "Bağlam hijyeni"
---

## Ders

### Bugün ne öğreneceksin?
Bugün ajanın **hafızasını temiz tutmayı** öğreneceksin. Aynı sohbette saatlerce çalışırsan ajan yavaşlar, eski ve alakasız ayrıntılara takılır, hatta daha önce doğru yaptığı şeyi bozar. Sebebi model değil, **dolmuş bağlamdır**. Bunun için üç araç öğreneceksin: yeni oturum (`/clear`), sıkıştırma (compaction) ve devir notu.

### Temel kavramlar
- **Bağlam (context):** ajanın o an "aklında" tuttuğu her şey: talimat dosyaları, açtığı dosyalar, komut çıktıları, senin mesajların, kendi cevapları.
- **Bağlam penceresi (context window):** bu hafızanın üst sınırı. Kullandığın model için **sabittir**: sen büyütemezsin, yalnız içine ne koyduğunu yönetirsin.
- **Bağlam kirliliği:** pencerede işe yaramayan içeriğin birikmesi. Terk edilmiş bir deneme, 500 satırlık hata çıktısı, iptal edilmiş bir yaklaşım... Ajan bunları da "geçerli bilgi" sanar.
- **`/clear`:** oturumu sıfırlayıp bağlamı boşaltan komut. Yeni bir sayfa açmak gibidir.
- **Compaction (sıkıştırma):** **aynı** oturumda kalıp bağlamı yerinde özetleyerek küçültme. Hızlıdır ama özet ayrıntı kaybeder.
- **Context reset (bağlam sıfırlama):** temiz bir **devir notu** bırakıp **yeni** bir oturuma geçme. Temizdir ama notu yazmak sana iş çıkarır.
- **Devir notu (handoff):** yeni oturumun işi devralması için gereken asgari bilgi: hedef, şu ana kadar yapılanlar, sıradaki adım, alınan kararlar, ilgili dosyalar.

Benzetme: bağlam bir **çalışma masasıdır**. Masa büyük olabilir ama sonsuz değildir. Üç ayrı işin kâğıtları üst üste yığıldığında, doğru kâğıdı bulmak zorlaşır, yanlış kâğıda bakma ihtimali de artar. Compaction, masadaki kâğıtları özetleyip tek sayfaya indirmektir. Context reset ise masayı boşaltıp yalnız bir sayfalık notla yeni işe başlamaktır.

### Somut örnek
Bu proje bu iş için bir kural (konvansiyon) koymuş: uzun işlerin durumu `thoughts/ledgers/CONTINUITY_CLAUDE-<is-adi>.md` dosyasında tutulur ve **`/clear` öncesi güncellenir** (bkz. AGENTS.md, "Oturum defterleri"). Defterler git dışında tutulur; herkese açık depoda dosyaları değil, yalnız bu kuralı görürsün. Pratikte akış şudur:

- Sabah "mülakat modülü" üzerinde çalışıyorsun; oturum uzuyor, bağlam doluyor.
- Sonraki adıma geçmeden defteri güncelliyorsun: hedef, biten adımlar, sıradaki adım, kararlar, dokunulan dosyalar.
- `/clear` diyorsun. Yeni oturum defteri okuyor ve **hiçbir şey sormadan** devam ediyor.
- Öğleden sonra bambaşka bir işe (ör. quiz denetimi) geçiyorsun: bu **ayrı** bir oturum olur; mülakat işinin kalıntıları quiz işine karışmaz.

Ölçüt olarak iki pratik kural var: **her göreve tek oturum** ayır; bağlam kabaca **%40'ı geçtiğinde** de özetle ya da devir notuyla yeni oturuma geç (Claude Code'da doluluk oranını `/context` komutu gösterir). Oturum defteri, Gün 2'deki ExecPlan'in tamamlayıcısıdır: plan "ne yapılacak"ı, defter "şu an neredeyiz"i taşır.

Mülakat modülü oturumunun bağlam penceresini adım adım izle: ne birikiyor, ne zaman ve nasıl temizleniyor?

```sahne
baslik: Bağlam penceresi nasıl dolar, kirlenir ve temizlenir?
onek: baglam
---
<svg viewBox="0 0 640 336" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Bağlam hijyeni: oturum talimat dosyası ve görevle başlar, dosyalar, çıktılar ve mesajlar birikir, hata çıktısı ve terk edilmiş deneme bağlamı kirletir, yüzde 40 eşiği aşılır, ya aynı oturumda kayıplı bir özetle sıkıştırılır ya da devir notu yazılıp /clear ile yeni oturuma geçilir, başka iş için ayrı oturum açılır">
  <text x="320" y="24" text-anchor="middle" font-size="13" font-weight="700" fill="#1C3247" font-family="system-ui">Bağlam penceresi: dolar, kirlenir, temizlenir</text>

  <text x="16" y="52" text-anchor="start" font-size="10.5" font-weight="700" fill="#1C3247" font-family="system-ui">Oturum 1: mülakat modülü</text>
  <rect x="16" y="60" width="608" height="40" rx="6" fill="#FFFFFF" stroke="#1C3247" stroke-width="1.5"/>
  <text x="16" y="114" text-anchor="start" font-size="9" fill="#5D7789" font-family="system-ui">%0</text>
  <text x="624" y="114" text-anchor="end" font-size="9" fill="#5D7789" font-family="system-ui">%100 (sabit sınır)</text>

  <g id="baglam-adim-1">
    <rect x="18" y="62" width="60" height="36" rx="4" fill="#EAF1F7"/>
    <text x="48" y="84" text-anchor="middle" font-size="8.5" fill="#186399" font-family="ui-monospace, monospace">AGENTS.md</text>
    <rect x="80" y="62" width="50" height="36" rx="4" fill="#EEF0FF"/>
    <text x="105" y="84" text-anchor="middle" font-size="9" fill="#4F46E5" font-family="system-ui">görev</text>
  </g>

  <g id="baglam-adim-2">
    <rect x="132" y="62" width="70" height="36" rx="4" fill="#FBF0DE"/>
    <text x="167" y="84" text-anchor="middle" font-size="9" fill="#A86300" font-family="system-ui">dosyalar</text>
    <rect x="204" y="62" width="60" height="36" rx="4" fill="#FBF0DE"/>
    <text x="234" y="84" text-anchor="middle" font-size="9" fill="#A86300" font-family="system-ui">çıktılar</text>
    <rect x="266" y="62" width="60" height="36" rx="4" fill="#EEF0FF"/>
    <text x="296" y="84" text-anchor="middle" font-size="9" fill="#4F46E5" font-family="system-ui">mesajlar</text>
  </g>

  <g id="baglam-adim-3">
    <rect x="328" y="62" width="110" height="36" rx="4" fill="#FBE9E6" stroke="#BE4433" stroke-width="1.2" stroke-dasharray="4 3"/>
    <text x="383" y="84" text-anchor="middle" font-size="9" fill="#BE4433" font-family="system-ui">500 satır hata</text>
    <rect x="440" y="62" width="90" height="36" rx="4" fill="#FBE9E6" stroke="#BE4433" stroke-width="1.2" stroke-dasharray="4 3"/>
    <text x="485" y="78" text-anchor="middle" font-size="9" fill="#BE4433" font-family="system-ui">terk edilmiş</text>
    <text x="485" y="91" text-anchor="middle" font-size="9" fill="#BE4433" font-family="system-ui">deneme</text>
    <text x="429" y="114" text-anchor="middle" font-size="9" fill="#BE4433" font-family="system-ui">kirlilik: ajan bunları da geçerli sanar</text>
  </g>

  <g id="baglam-adim-4">
    <line x1="259" y1="54" x2="259" y2="106" stroke="#C77A17" stroke-width="2" stroke-dasharray="4 3"/>
    <text x="259" y="118" text-anchor="middle" font-size="9.5" font-weight="700" fill="#A86300" font-family="system-ui">%40</text>
    <text x="259" y="131" text-anchor="middle" font-size="9" fill="#A86300" font-family="ui-monospace, monospace">/context</text>
  </g>

  <g id="baglam-adim-5">
    <text x="16" y="158" text-anchor="start" font-size="10" font-weight="700" fill="#4F46E5" font-family="system-ui">Seçenek A: sıkıştırma (aynı oturum)</text>
    <rect x="16" y="166" width="608" height="34" rx="6" fill="#FFFFFF" stroke="#4F46E5" stroke-width="1.5"/>
    <rect x="18" y="168" width="60" height="30" rx="4" fill="#EAF1F7"/>
    <text x="48" y="187" text-anchor="middle" font-size="8.5" fill="#186399" font-family="ui-monospace, monospace">AGENTS.md</text>
    <rect x="80" y="168" width="110" height="30" rx="4" fill="#EEF0FF"/>
    <text x="135" y="187" text-anchor="middle" font-size="9" fill="#4F46E5" font-family="system-ui">özet (kayıplı)</text>
    <text x="200" y="187" text-anchor="start" font-size="9" font-style="italic" fill="#5D7789" font-family="system-ui">hızlı; dosyaya yazılmayan karar kaybolabilir</text>
  </g>

  <g id="baglam-adim-6">
    <text x="16" y="224" text-anchor="start" font-size="10" font-weight="700" fill="#25804C" font-family="system-ui">Seçenek B: devir notu + /clear (yeni oturum)</text>
    <rect x="16" y="232" width="608" height="34" rx="6" fill="#FFFFFF" stroke="#25804C" stroke-width="1.5"/>
    <rect x="18" y="234" width="60" height="30" rx="4" fill="#EAF1F7"/>
    <text x="48" y="253" text-anchor="middle" font-size="8.5" fill="#186399" font-family="ui-monospace, monospace">AGENTS.md</text>
    <rect x="80" y="234" width="90" height="30" rx="4" fill="#E9F4EE" stroke="#25804C" stroke-width="1.2"/>
    <text x="125" y="253" text-anchor="middle" font-size="9" fill="#25804C" font-family="system-ui">devir notu</text>
    <text x="180" y="253" text-anchor="start" font-size="9" font-style="italic" fill="#5D7789" font-family="system-ui">hedef, biten, sıradaki, kararlar, dosyalar</text>
  </g>

  <g id="baglam-adim-7">
    <text x="16" y="290" text-anchor="start" font-size="10" font-weight="700" fill="#1C3247" font-family="system-ui">Oturum 2: quiz denetimi (ayrı iş, ayrı oturum)</text>
    <rect x="16" y="298" width="608" height="30" rx="6" fill="#FFFFFF" stroke="#1C3247" stroke-width="1.5"/>
    <rect x="18" y="300" width="60" height="26" rx="4" fill="#EAF1F7"/>
    <text x="48" y="317" text-anchor="middle" font-size="8.5" fill="#186399" font-family="ui-monospace, monospace">AGENTS.md</text>
    <rect x="80" y="300" width="80" height="26" rx="4" fill="#EEF0FF"/>
    <text x="120" y="317" text-anchor="middle" font-size="9" fill="#4F46E5" font-family="system-ui">görev: quiz</text>
    <text x="170" y="317" text-anchor="start" font-size="9" font-style="italic" fill="#5D7789" font-family="system-ui">mülakat işinin kalıntısı yok</text>
  </g>
</svg>
---
1. **Oturum başlar:** Bağlam penceresinde (context window) yalnız talimat dosyası (`AGENTS.md`) ve görev var. Pencerenin üst sınırı sabittir; sen büyütemezsin, yalnız içine ne koyduğunu yönetirsin.
2. **İş ilerler:** Açılan dosyalar, komut çıktıları, senin mesajların ve ajanın cevapları birikir. Masa dolmaya başlar.
3. **Kirlilik:** 500 satırlık bir hata çıktısı ve terk edilmiş bir deneme de pencerede durur. Ajan bunları da geçerli bilgi sanar.
4. **Eşik:** `/context` doluluğu gösterir. Bağlam kabaca %40'ı geçti: artık ya özetle ya da devir notuyla yeni oturuma geç.
5. **Seçenek A, sıkıştırma (compaction):** Aynı oturumda kalırsın, bağlam yerinde özetlenir. Hızlıdır ama özet kayıplıdır; dosyaya yazılmamış bir karar özet sırasında kaybolabilir.
6. **Seçenek B, devir notu ve `/clear`:** Defteri güncellersin (hedef, biten adımlar, sıradaki adım, kararlar, dosyalar) ve `/clear` dersin. Yeni oturum yalnız notla başlar ve hiçbir şey sormadan devam eder.
7. **Ayrı iş, ayrı oturum:** Öğleden sonra quiz denetimine geçince ayrı bir oturum açılır. Mülakat işinin kalıntıları quiz işine karışmaz.
```

### Sık yapılan hata
En sık hata, **her şeyi tek sohbette sürdürmektir**: "nasılsa geçmişi hatırlıyor" diye üç ayrı iş aynı oturuma yığılır. Ajan bir süre sonra terk edilmiş bir yaklaşımı geri getirir, düzelttiğin hatayı tekrar yapar. İkinci hata, **not bırakmadan `/clear` demektir**. Bu bağlam hijyeni değil, hafıza kaybıdır: yeni oturum sıfırdan başlar ve sen aynı şeyleri baştan anlatırsın. Üçüncüsü, compaction'ı sihir sanmaktır: özet **kayıplıdır**, kritik kararlar dosyaya yazılmadıysa özet sırasında kaybolabilir.

### Görevlere geçmeden önce
Bugün iki şeyi bilerek yapacaksın: her işe ayrı oturum açacaksın ve bir işi kasten ikiye böleceksin (devir notu yaz, `/clear` de, ikinci oturumda devam et). İkinci oturum sana **soru sorduysa** notun eksiktir; eksik olan bilgiyi nota ekle. Bu, Gün 2'deki "amnezi testi"nin canlı provasıdır.

## Görevler
- [ ] Bugünkü işinde görev başına ayrı oturum kuralını uygula
  > Oturum 1: sipariş iptali Adım 2. Bitince ExecPlan güncellendi, oturum kapandı.
  > Oturum 2: ödeme istemcisine zaman aşımı ekleme. Yeni oturum; iptal işinden kalan deneme ve çıktılar yok.
  > Gözlem: ikinci oturumda ajan iptal işindeki terk edilmiş yaklaşımı geri getirmedi.
- [ ] Bir işi bilerek /clear + devir notu ile ikinci oturumda sürdür, deneyimi not al
  > Devir notu: hedef (sipariş iptali), biten (Adım 1-2), sıradaki (Adım 3: iptal ucu), karar notu, dokunulan dosyalar.
  > /clear sonrası yeni oturum notu okudu ve Adım 3'ten başladı.
  > Sorduğu tek soru: "Hangi durumdaki sipariş iptal edilemez?" Notta yoktu; ekledim (kargoya verilmiş sipariş).
  > Ders: kararı yazmıştım ama kabul kriterini yazmamıştım.
