---
baslik: "Araç Kullanım Dersi: OpenCode ile Kodlama Ajanını Güvenle Kullanmak"
yazar: "AI Öğretmen çalışma metni: OpenCode'un resmî belgesinden (opencode.ai/docs, sürüm 2.5.1) derlenen uygulamalı ders"
tarih: "2026-12-16"
url: "https://opencode.ai/docs"
dil: "Türkçe uygulamalı ders (diyagramlı)"
etiketler: 1,2,3,4
---

### Bu metin ne anlatıyor?
Bu bir **araç kullanım dersi**. Konusu, açık kaynak bir kodlama ajanı olan OpenCode'u kendi
bilgisayarında adım adım kullanmak: kurmak, kendi OpenRouter anahtarınla bir modele bağlamak, projeye
kural dosyası vermek, önce plan yaptırıp sonra kod yazdırmak, ajanın neyi sormadan yapabileceğini
kurallarla sınırlamak, yanlış giden işi geri almak, kendi komutunu ve alt ajanını yazmak, dış araç
(MCP) bağlamak. Sonda atılabilir bir depoda yapacağın 20 dakikalık güvenli bir alıştırma ve
OpenCode ile Claude Code'u kavram kavram eşleyen bir tablo var.

Araçlar çok hızlı değiştiği için bu ders **tek bir sürümü** anlatır: **OpenCode 2.5.1** (9 Aralık 2026).
Her komut, ayar adı ve kısayol o sürümün resmî belgesinden alındı (16 Aralık 2026'da okundu).
Senin kurduğun sürüm farklıysa önce §0'ı oku.

### Bu metinde geçen temel terimler
- **Kodlama ajanı (coding agent):** terminalde senin isteğinle dosya okuyan, düzenleyen, komut çalıştıran
  yapay zekâ aracı. Model ne yapılacağına karar verir; araçları harness (koşum takımı: modelin
  etrafındaki yazılım) çalıştırır.
- **TUI (terminal user interface):** terminal penceresini tam ekran kaplayan etkileşimli arayüz.
  `opencode` komutu bunu açar.
- **Sağlayıcı (provider):** modele erişimi satan hizmet: OpenRouter, Anthropic, OpenAI gibi.
- **Ajan profili (agent):** OpenCode'da adı olan bir çalışma kipi: sistem prompt'u (modele her istekte
  giden temel talimat), model tercihi ve izin kuralları bir arada. `build` ve `plan` iki hazır profildir.
- **İzin kuralı (permission rule):** "şu eylem, şu kaynak üzerinde: izin ver / sor / reddet" diyen satır.
- **Oturum (session):** kendi geçmişi ve çalışma dizini olan tek bir konuşma.
- **Anlık görüntü (snapshot):** her model adımından önce ve sonra dosyaların kaydedilen hâli; geri alma
  (`/undo`) bunu kullanır.
- **Kredi limiti (credit limit):** OpenRouter'da tek bir anahtarın harcayabileceği en yüksek tutar.

## Neden bu ders
Programın kavram metinleri ajanın **neden** öyle çalıştığını anlattı.
[`harness-mekanigi.md`](harness-mekanigi.md) Claude Code'un içini açtı (kurallar, skill'ler, alt ajanlar,
hook'lar). [`harness-karsilastirma.md`](harness-karsilastirma.md) OpenCode'un iç mekaniğini de inceledi:
oturumu veritabanında tutan sunucu, sıkıştırma (compaction), plan modunun aslında bir izin kuralı olması.
Bu metin o mekaniği tekrar etmez. Sorusu şudur: **yarın sabah OpenCode'u açtığında hangi tuşa basacaksın,
hangi dosyayı yazacaksın, nerede duracaksın?** "Neden" sorusu geldiğinde ilgili kavram metnine
bağlantı veriyoruz.

Bu ders programda bir süre ertelendi, çünkü araçlar haftalar içinde değişiyor ve eskiyen bir kullanım
dersi okuru yanlış yönlendirir. Çözüm, sürümü ve tarihi açıkça sabitlemek ve sana kendi sürümünü kontrol
etmeyi öğretmek. Kalıcı olan, komut adları değil, kurduğun **alışkanlıklar**: önce plan, sonra yapım;
geniş kural üstte, istisna altta; anahtar depoda değil; önemli iş commit'lenmeden geri alma yok.

Neden OpenCode? Açık kaynaklı (MIT lisansı), birçok sağlayıcıyla çalışıyor ve **kendi OpenRouter
anahtarınla** kullanılabiliyor. Bu, SokratAI sitesinin modeliyle aynı: sitede de sohbet ziyaretçinin
kendi anahtarıyla yapılır ve maliyet anahtarın sahibine çıkar (ADR-0004, ADR-0017).

## Türkçe çalışma metni

### 0. Önce sürümü sabitle
Bu ders şu sürümü anlatır:

| Bilgi | Değer |
|---|---|
| Sürüm | OpenCode **v2.5.1** (GitHub sürüm notu, 9 Aralık 2026) |
| Depo | `github.com/anomalyco/opencode`, MIT lisansı |
| Belge | `opencode.ai/docs` (16 Aralık 2026'da okundu) |

Kurulumdan sonra kendi sürümüne bak:

```bash
opencode --version
```

Sürüm 2.5.1 değilse bu metni bir harita gibi kullan, ama komutu çalıştırmadan önce ilgili belge sayfasını
aç (sayfa adresleri "Kaynak ve lisans" bölümünde). Özellikle **sürüm 1** ile **sürüm 2** arasında
büyük fark var: belgeye göre iki sürüm aynı `opencode` komutunu kullanır, ayar adları ise değişti (örneğin
izinler için eski `permission` yerine `permissions`, kabuk eylemi için eski `bash` yerine `shell`).
İnternette bulacağın blog yazılarının ve videoların çoğu sürüm 1'i anlatır; oradan kopyalanan ayar
sürüm 2'de beklediğin gibi çalışmayabilir. Kavram metni [`harness-karsilastirma.md`](harness-karsilastirma.md)
de daha eski bir sürümü (v2.0.29) inceledi; mekanizma aynı kalsa da ayrıntı değişmiş olabilir.

### 1. Kurulum ve ilk açılış
**Kurulum.** Belgedeki yollardan üçü:

```bash
curl -fsSL https://opencode.ai/v2/install | bash      # kurulum betiği
brew install anomalyco/tap/opencode-v2                 # macOS ve Linux, Homebrew
npm install -g @opencode/cli                           # npm
```

Birinci satır internetten indirilen bir betiği doğrudan kabukta çalıştırır. Bunu yapmadan önce betiği
indirip okumak iyi bir alışkanlıktır; paket yöneticisi yolu daha denetimlidir. Belgenin iki uyarısı:
paket yöneticisiyle kurulmuş bir sürüm 1 varsa önce onu kaldır; Windows paket yöneticileri
desteklenmiyor. `mise` kullanıyorsan 2026.10.9 ya da daha yeni bir `mise` gerekir, eskisi sürüm 1'i kurar.

**İlk açılış.** Proje dizinine gir ve `opencode` yaz:

```bash
cd ~/kod/projem
opencode
```

OpenCode'u hangi dizinde başlatırsan dosyaları orada arar, kabuk (shell) komutlarını orada çalıştırır.
Başka bir dizin için yolu argüman olarak verirsin: `opencode ~/kod/baska-proje`. Bir isteği yazıp
Enter'a basarsın; yeni satır için Shift+Enter (ya da Ctrl+J) kullanılır.

**Arka planda bir sunucu var.** `opencode` ilk çalıştığında kullanıcı hesabın için ortak bir arka plan
sunucusu (background service) başlatır ya da çalışanı bulur. Oturumlar, ayarlar, izinler ve araç
çalıştırma bu sunucudadır; terminal yalnız bir istemcidir. Belgeye göre sunucu varsayılan olarak yalnız
kendi makinendeki adresi (127.0.0.1) dinler. Pratik sonucu iki tane:

- Terminali kapatmak oturumu silmez; sonra kaldığın yerden devam edebilirsin (§6).
- `opencode pair --remote` komutu sunucunu bir aktarma sunucusu üzerinden internete açar. Belge bunu
  açıkça söyler ve ilk seferde onay ister. Öğrenirken bu komuta ihtiyacın yok.

Bu "sunucu + veritabanı" tasarımının neden seçildiğini ve getirdiği güvenlik yüzeyini
[`harness-karsilastirma.md`](harness-karsilastirma.md) §4 anlatır.

### 2. Model sağlayıcısını bağla: kendi OpenRouter anahtarınla
**Sorun:** OpenCode bir model olmadan hiçbir şey yapamaz. Modele erişim için bir sağlayıcı hesabı ve
anahtar (API key) gerekir. Anahtar para harcatan bir sırdır: kim ele geçirirse senin hesabından model
çağırır.

**Adım 1: limitli bir anahtar oluştur.** OpenRouter'da anahtarlar `openrouter.ai/keys` sayfasında
oluşturulur. Anahtara bir ad verirsin ve bir **kredi limiti** seçersin (ya da limitsiz bırakırsın).
OpenRouter belgesi her anahtara kredi limiti koymayı önerir. Limit dolunca o anahtarla yapılan
istekler reddedilir; günlük, haftalık ya da aylık limit seçtiysen dönem başında limit yenilenir. Ajan bir
döngüye girip durmadan istek atarsa seni koruyan son fren budur. Bu derste ayrı bir "OpenCode deneme"
anahtarı açıp küçük bir limit koymanı öneriyoruz.

**Adım 2: anahtarı OpenCode'a ver.** TUI içinde:

```text
/connect
/models
```

`/connect` bağlanabileceğin sağlayıcıları listeler. OpenRouter'ı seçersin; birden çok kimlik doğrulama
yöntemi sunulursa API anahtarını seçip anahtarı yapıştırırsın. OpenCode bunu bir "sağlayıcı hesabı" olarak
kaydeder. Sonra `/models` ile model seçersin. Belge, sağlayıcı ve model kimliğini tahmin etmek yerine bu listeden
seçmeni önerir. `/models` ile yaptığın seçim yalnız o oturumu etkiler, ayar dosyasını değiştirmez.

Aynı işi TUI'yi açmadan da yapabilirsin: `opencode auth login` sağlayıcı seçme listesini açar;
bağlı hesapları `opencode auth list` gösterir, `opencode auth logout` siler.

**Anahtar nerede durur?** Belgeye göre kaydedilen anahtarlar sunucunun yerel SQLite veritabanındadır.
Yolu şu komut yazar:

```bash
opencode debug paths db
```

Genellikle `~/.local/share/opencode/opencode.db` olur. Bu dosya projenin dışındadır, yani depoya girmez.
Yine de içinde anahtarın ve oturumlarının durduğu **hassas bir dosya** olarak düşün. Belge, anahtarları
bu veritabanını elle düzenleyerek değil, `/connect` ya da `auth` komutlarıyla yönetmeni ister.

**İkinci yol: ortam değişkeni.** Belgeye göre OpenRouter, sunucu sürecine verilen `OPENROUTER_API_KEY`
ortam değişkenini de okur. Ortak arka plan sunucusunda değişken `opencode service set env` ile verilir.
Bu yolun iki tuzağı var: komut satırına yazdığın anahtar kabuk geçmişine (history) düşebilir ve belge,
bu yolla verilen bir değerin `opencode service get env` çıktısında göründüğünü, bu yüzden o çıktının
paylaşılmaması gerektiğini söyler. Öğrenirken `/connect` yolu daha temizdir.

**Varsayılan model (depoya girebilir).** Her oturumda model seçmek istemiyorsan proje kökündeki
`opencode.jsonc` dosyasına modelin adını yaz. JSONC, yorum satırına ve sondaki virgüle izin veren JSON'dur.
OpenRouter modelleri `openrouter/` önekinden sonra OpenRouter'daki tam model kimliğiyle yazılır.
Aşağıdaki model adı belgedeki örnektir; kendi kullanacağını `/models` listesinden al:

```jsonc
{
  "$schema": "https://opencode.ai/config.json",
  // Anahtar BURADA YOK: yalnız modelin adı.
  "model": "openrouter/anthropic/claude-sonnet-5.5",
}
```

Bu dosya commit'lenir, bu yüzden içine **asla anahtar yazılmaz**. Belge, bir ayarın gerçekten bir sırra
başvurması gerekiyorsa değeri dosyaya yazmak yerine `{env:DEGISKEN_ADI}` (ortam değişkeni) ya da
`{file:~/yol}` (dosya içeriği) biçimini gösterir ve "sırları commit'leme" diye uyarır.

**Maliyet.** Ajanın her model çağrısı OpenRouter hesabından ücretlendirilir. Tek bir isteğin ardında
çoğu zaman birçok çağrı vardır: ajan dosya okur, komut çalıştırır, sonucu modele geri verir ve her tur
yeni bir çağrıdır. Harcamayı OpenCode tarafında görmek için:

```bash
opencode stats --cost              # maliyet ve token ayrıntısı
opencode stats --cost --project .  # yalnız bu proje
opencode stats --days 7            # son 7 gün
```

Maliyetin neden turdan tura büyüdüğünü ve "ilk turun bedeli"ni [`finops-ai-tokenomics.md`](finops-ai-tokenomics.md)
ve [`harness-karsilastirma.md`](harness-karsilastirma.md) §10 anlatır.

## Diyagram 1: Anahtar nerede durur, istek nereden geçer?
Soldan sağa bir isteğin yolu, altta depoya giren ve girmeyen şeyler. Kırmızı kutu, anahtarın ve diğer
sırların sızabileceği yerleri gösterir.

```svg
<svg viewBox="0 0 660 400" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Anahtar nerede durur, istek nereden geçer. Sen terminalde opencode arayüzünü kullanırsın; slash connect ve slash models komutlarıyla sağlayıcı ve model seçersin. İstek, OpenCode arka plan sunucusuna gider; sunucu varsayılanda yalnız 127.0.0.1 adresini dinler, oturumları ve kayıtlı anahtarı yerel SQLite veritabanında, opencode.db dosyasında tutar, araçları ve kabuk komutlarını çalıştırır. Sunucu isteği OpenRouter'a gönderir; OpenRouter anahtar başına kredi limiti uygular ve her istek ücretlidir; OpenRouter isteği model sağlayıcısına iletir. Altta proje deposu vardır: AGENTS.md proje kurallarını, opencode.jsonc model adını ve izin kurallarını, .opencode klasörü komutları, ajanları ve skill'leri taşır; depoda API anahtarı yoktur; sunucu bu dosyaları okur. Sağda sırların sızabileceği yerler listelenir: opencode auth export dosyası, opencode service get env çıktısı, sanitize bayrağı olmadan dışa aktarılmış oturum, kabuk geçmişine yazılmış anahtar; bunlar depoya girmez ve paylaşılmaz">
  <defs>
    <marker id="oc-1a" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#5D7789"/></marker>
  </defs>
  <text x="330" y="24" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">Anahtar nerede durur, istek nereden geçer?</text>
  <text x="330" y="44" text-anchor="middle" font-size="11" fill="#5D7789" font-family="system-ui">anahtar senin makinende ve OpenRouter hesabında; depoda değil</text>

  <rect x="20" y="70" width="160" height="74" rx="10" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.6"/>
  <text x="100" y="92" text-anchor="middle" font-size="12" font-weight="700" fill="#4F46E5" font-family="system-ui">SEN: terminal</text>
  <text x="100" y="112" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">opencode (TUI)</text>
  <text x="100" y="128" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">/connect, /models</text>

  <line x1="182" y1="107" x2="226" y2="107" stroke="#5D7789" stroke-width="1.5" marker-end="url(#oc-1a)"/>

  <rect x="230" y="62" width="200" height="124" rx="10" fill="#EAF1F7" stroke="#186399" stroke-width="1.6"/>
  <text x="330" y="84" text-anchor="middle" font-size="12" font-weight="700" fill="#186399" font-family="system-ui">OpenCode arka plan sunucusu</text>
  <text x="330" y="104" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">varsayılanda yalnız 127.0.0.1</text>
  <text x="330" y="120" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">oturumlar ve kayıtlı anahtar</text>
  <text x="330" y="136" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">yerel SQLite: opencode.db</text>
  <text x="330" y="152" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">araçları ve kabuğu çalıştırır</text>
  <text x="330" y="174" text-anchor="middle" font-size="8.5" font-style="italic" fill="#B3402F" font-family="system-ui">hassas yerel veri: paylaşma</text>

  <line x1="432" y1="100" x2="476" y2="100" stroke="#5D7789" stroke-width="1.5" marker-end="url(#oc-1a)"/>

  <rect x="480" y="70" width="160" height="62" rx="10" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.6"/>
  <text x="560" y="92" text-anchor="middle" font-size="12" font-weight="700" fill="#C77A17" font-family="system-ui">OpenRouter</text>
  <text x="560" y="110" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">anahtar başına kredi limiti</text>
  <text x="560" y="124" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">her istek ücretlidir</text>

  <line x1="560" y1="134" x2="560" y2="158" stroke="#5D7789" stroke-width="1.5" marker-end="url(#oc-1a)"/>
  <rect x="480" y="162" width="160" height="48" rx="10" fill="#E5E9ED" stroke="#5D7789" stroke-width="1.2"/>
  <text x="560" y="182" text-anchor="middle" font-size="11" font-weight="700" fill="#1C3247" font-family="system-ui">model sağlayıcısı</text>
  <text x="560" y="198" text-anchor="middle" font-size="9" fill="#5D7789" font-family="system-ui">openrouter/... ile seçilir</text>

  <rect x="20" y="236" width="300" height="118" rx="10" fill="#E9F4EE" stroke="#25804C" stroke-width="1.6"/>
  <text x="170" y="258" text-anchor="middle" font-size="11.5" font-weight="700" fill="#25804C" font-family="system-ui">PROJE DEPOSU (git, commit'lenir)</text>
  <text x="170" y="278" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">AGENTS.md: proje kuralları</text>
  <text x="170" y="294" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">opencode.jsonc: model adı ve izin kuralları</text>
  <text x="170" y="310" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">.opencode/: komutlar, ajanlar, skill'ler</text>
  <text x="170" y="336" text-anchor="middle" font-size="11" font-weight="700" fill="#B3402F" font-family="system-ui">API anahtarı: YOK</text>

  <line x1="230" y1="234" x2="292" y2="190" stroke="#25804C" stroke-width="1.4" stroke-dasharray="5 3" marker-end="url(#oc-1a)"/>
  <text x="276" y="222" font-size="9" fill="#25804C" font-family="system-ui">sunucu okur</text>

  <rect x="340" y="236" width="300" height="118" rx="10" fill="#F4E4E1" stroke="#B3402F" stroke-width="1.6"/>
  <text x="490" y="258" text-anchor="middle" font-size="11.5" font-weight="700" fill="#B3402F" font-family="system-ui">Sırların sızabileceği yerler</text>
  <text x="490" y="278" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">opencode auth export dosyası</text>
  <text x="490" y="294" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">opencode service get env çıktısı</text>
  <text x="490" y="310" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">--sanitize olmadan dışa aktarılan oturum</text>
  <text x="490" y="326" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">kabuk geçmişine yazılmış anahtar</text>
  <text x="490" y="344" text-anchor="middle" font-size="9" font-style="italic" fill="#B3402F" font-family="system-ui">depoya girmez, kimseyle paylaşılmaz</text>

  <text x="330" y="384" text-anchor="middle" font-size="9.5" font-style="italic" fill="#5D7789" font-family="system-ui">OpenCode 2.5.1 belgesine göre; yol, adres ve komut adları sürümle değişebilir</text>
</svg>
```

### 3. Proje kuralları dosyası: AGENTS.md
**Sorun:** ajan her oturuma projeni hiç tanımadan başlar. Derleme komutunu, katman kuralını, "şu
dosyaya dokunma" yasağını her seferinde yeniden anlatmak hem yorucu hem unutulmaya açık.

**Nasıl çalışır:** proje köküne bir `AGENTS.md` koyarsın. OpenCode bu dosyayı her oturumun başında
okur ve modele talimat olarak verir. Belge, dosyayı commit'lemeni ister; böylece depoda çalışan herkes
aynı talimatı alır. Ayrıntılar:

- **Katmanlar:** önce kullanıcı geneli dosya (`~/.config/opencode/AGENTS.md`), sonra çalıştığın dizinden
  yukarı doğru, ev dizinine kadar bulunan her `AGENTS.md` yüklenir (ev dizini dışındaki bir projede arama
  proje kökünde durur). OpenCode bu dosyaları birleştirir ama aralarındaki
  çelişkiyi çözmez; çelişkili kural yazmamak senin işin.
- **Alt dizinler:** daha derindeki bir `AGENTS.md`, ajan o bölgeden bir dosya okuyunca yüklenir.
- **CLAUDE.md yedeği:** bir dizinde `AGENTS.md` yoksa OpenCode orada `CLAUDE.md`'yi okur. İkisi birden
  varsa `AGENTS.md` kazanır; biri öbürüne sembolik bağ (symlink) ise dosya bir kez yüklenir.
- **Canlı güncelleme:** oturum sürerken kökteki `AGENTS.md`'yi değiştirirsen OpenCode bir sonraki model
  isteğinden önce değişikliği fark eder. Alt dizindeki bir dosyanın değişikliği ise otomatik algılanmaz;
  belge bu durumda yeni oturum açmanı söyler.
- **Ek dosyalar:** `opencode.jsonc` içindeki `instructions` listesine başka dosya, desen ya da adres
  ekleyebilirsin (örneğin `"instructions": ["CONTRIBUTING.md"]`).

Bu sürümün belgesinde `AGENTS.md`'yi senin için üreten bir komut geçmiyor. Dosyayı kendin yaz ya da
ajandan "bu depoyu incele ve kısa bir AGENTS.md taslağı öner" diye iste, sonra taslağı kendin düzelt.
İyi bir `AGENTS.md` ansiklopedi değil, içindekiler tablosudur: komutlar, sınırlar, belgelerin yeri.
Bunun neden böyle olduğunu [`hafta02-repo-bilgi-sistemi.md`](hafta02-repo-bilgi-sistemi.md) anlatır.

**Bu depodan örnek:** AI Öğretmen deposunda `CLAUDE.md`, `AGENTS.md`'ye sembolik bağdır. Claude Code
`CLAUDE.md`'yi, OpenCode `AGENTS.md`'yi okur; ikisi de aynı dosyaya varır. Tek kaynak, iki araç.

### 4. Ajan profilleri: önce plan, sonra yapım
OpenCode'da hazır gelen dört ajan profili var:

| Profil | Nerede çalışır | Ne yapar |
|---|---|---|
| `build` | ana oturum (varsayılan) | Kodlama ajanı. Araçlara ve proje dışına erişim varsayılanda açık; `.env` gibi gizli ortam dosyalarını okumadan önce sorar. |
| `plan` | ana oturum | Keşfeder ve plan yazar, normal proje dosyalarını düzenlemez. İstenirse OpenCode'un kendi plan dosyalarını yazabilir. Kabuk komutları izin kurallarına bağlıdır. |
| `general` | alt ajan (subagent) | Araştırma ve çok adımlı iş; başka alt ajan başlatamaz. |
| `explore` | alt ajan | Kod ya da web kaynaklarında arar ve okur, dosya düzenlemez. |

**Geçiş:** Shift+Tab ana profiller arasında sırayla geçer. Listeden seçmek için `/agents` yazarsın
ya da Ctrl+X'e basıp ardından A'ya basarsın (OpenCode'da Ctrl+X, kısayolları başlatan "lider tuş"tur).

**Önerilen akış:** yeni bir iş için `plan` ile başla. Ajandan planı iste, oku, düzelt. Plan doğruysa
Shift+Tab ile `build`'e geç ve "planı uygula" de. Yanlış yolu kod yazılmadan yakalarsın; Hafta 3'teki plan
modu dersinin ([`hafta03-spec-driven-akis.md`](hafta03-spec-driven-akis.md)) OpenCode'daki karşılığı budur.

**Önemli ayrıntı: `plan` ne kadar "salt okunur"?** İzin belgesindeki tabloya göre `plan` profili yalnız
**düzenlemeyi** kapatır (OpenCode'un `~/.opencode/plan` altındaki plan dosyaları hariç). Kabuk
komutları ise genel izin kurallarına bağlıdır ve varsayılan temel kural her şeye izin verir (§5). Bir
kabuk komutu da dosya değiştirebilir. Yani kendin bir kabuk kuralı eklemezsen `plan` profili bir komutu
sana sormadan çalıştırabilir. Depodaki README ise `plan`'ın kabuk komutundan önce sorduğunu yazıyor. İki
resmî kaynak farklı söylüyor; bu yüzden ikisine de güvenme, §5'teki kabuk kuralını ekle. Mekanizmanın
mantığı için: [`harness-karsilastirma.md`](harness-karsilastirma.md) §7 (plan modu bir izin kuralıdır).

### 5. İzinler: ajan neyi sormadan yapar?
**Sorun:** ajan dosya yazabilir, komut çalıştırabilir, internete çıkabilir. Hangisini sormadan, hangisini
sorarak yapacağını sen belirlemezsen araç belirler.

**OpenCode'un varsayılanı.** Belgeye göre her ajan profili şu temel politikayla başlar:

```jsonc
[
  { "action": "*", "resource": "*", "effect": "allow" },
  { "action": "read", "resource": "*.env", "effect": "ask" },
  { "action": "read", "resource": "*.env.*", "effect": "ask" },
  { "action": "read", "resource": "*.env.example", "effect": "allow" },
]
```

İlk satır **her eyleme, her kaynakta izin verir**. Yalnız `.env` dosyalarını okumak sorulur. Yani `build`
profili hiçbir şey eklemeden her kabuk komutunu çalıştırır, her dosyayı düzenler. Proje dizininin
dışındaki yollar da varsayılanda serbesttir. Programın yetki merdiveniyle söylersek
([`ajan-calisma-zamani-kontrolleri.md`](ajan-calisma-zamani-kontrolleri.md) §3), OpenCode kutudan
**"Serbest"** basamağında çıkar. Günlük iş için doğru basamak çoğu zaman bir alttaki "Onaylı yaz"
basamağıdır: ajan dosya yazar, kabuk komutu ve proje dışı erişim için sorar.

**Kural nasıl yazılır?** Her kural üç alandan oluşur:

| Alan | Anlamı | Örnek |
|---|---|---|
| `action` | eylem (araç) | `shell`, `edit`, `read`, `webfetch`, `external_directory` |
| `resource` | eylemin uygulandığı şey | bir yol, bir komut metni, bir adres |
| `effect` | karar | `allow` (izin ver), `ask` (sor), `deny` (reddet) |

`*` sıfır ya da daha fazla karakterle, `?` tek karakterle eşleşir. Kabuk deseni ` *` ile bitiyorsa
komutun argümansız hâlini de kapsar: `git status *` hem `git status`'u hem `git status --short`'u tutar.

**En önemli kural: listede en son eşleşen kazanır.** OpenCode kuralları sırayla birleştirir ve bir isteğe
uyan kurallardan **en sondakini** uygular. Bu yüzden geniş kural üste, istisna alta yazılır. Hiçbir kural
eşleşmezse karar `ask` olur. Bir işlem birden çok kaynağa dokunuyorsa (örneğin birkaç dosyayı değiştiren
bir yama) kaynaklardan biri bile `deny` alırsa işlem reddedilir.

**Öğrenirken önerdiğimiz başlangıç.** Belgedeki örnekten yola çıkan, proje köküne konacak bir
`opencode.jsonc`:

```jsonc
{
  "$schema": "https://opencode.ai/config.json",
  "permissions": [
    // 1. Her kabuk komutundan önce sor.
    { "action": "shell", "resource": "*", "effect": "ask" },
    // 2. Zararsız Git okumalarına sormadan izin ver.
    { "action": "shell", "resource": "git status *", "effect": "allow" },
    { "action": "shell", "resource": "git diff *", "effect": "allow" },
    // 3. git push ile başlayan komutları reddet.
    { "action": "shell", "resource": "git push *", "effect": "deny" },
    // 4. Proje dışındaki dizinlere erişmeden önce sor.
    { "action": "external_directory", "resource": "*", "effect": "ask" },
  ],
}
```

Bu dosyayla ajan proje içindeki dosyaları serbestçe düzenler (Git ve §6'daki geri alma seni korur),
ama her kabuk komutunu sana sorar. `git push` ile başlayan komutlar ise reddedilir. Bu desen aynı işi
farklı yazan bir komutu (örneğin `git -C . push`) yakalamaz; bu yüzden asıl kilit depo tarafındaki korumadır
(uzak depoda dal koruması, yerelde push öncesi kanca). Kurallar profile özel de yazılabilir
(`agents.<ad>.permissions`); belgeye göre profil kuralları genel kuralların arkasına eklenir.

**Sorulduğunda ne seçersin?** Bir kural `ask` verdiğinde üç seçenek çıkar:

- **Allow once (bir kez izin ver):** yalnız bekleyen bu isteği onaylar.
- **Allow always (hep izin ver):** onaylar ve aracın önerdiği deseni bu proje için kalıcı bir `allow`
  kuralı olarak kaydeder. Örneğin kabuk aracı bir komut önekini kaydeder. Kaydedilen onay, yazdığın bir
  `deny` kuralını hiçbir zaman ezmez.
- **Reject (reddet):** bu isteği ve oturumda bekleyen diğer izin isteklerini reddeder.

Öğrenirken "Allow once" seç. "Allow always" ile biriken geniş desenler zamanla görünmez bir "Serbest"
basamağı kurar; belge de geniş onayları gözden geçirip gereksiz olanları kaldırmanı ister.

**Kapalı tutacağın iki anahtar.** Belgede izin sorularını tamamen kapatan iki yol var:
`opencode run --auto` (açıkça reddedilmemiş her izni onaylar) ve kullanıcı geneli `cli.json`
dosyasındaki `"session": { "permissions": "autoaccept" }` ayarı. İkisi de merdivenin en üst basamağıdır.
Yalnız atılabilir, içinde sır olmayan bir ortamda kullan
([`ajan-sandbox-izolasyonu.md`](ajan-sandbox-izolasyonu.md)).

**Belgenin kabuk uyarısı.** Kabuk komutları senin kullanıcı yetkinle çalışır: dosya sistemine, süreçlere
ve ağa senin kadar erişir. OpenCode bir komutun hangi dizinlere dokunduğunu komut metninden tahmin
etmeye çalışır, ama belge bunun "en iyi çaba" olduğunu söyler. Bu yüzden tehlikeli komutları tek tek
yasaklamaya çalışmak yerine **dar bir izin listesi** (allowlist) tutmak daha güvenlidir: geniş `ask`,
seçilmiş `allow`.

## Diyagram 2: İzin kararı: listede en son eşleşen kural kazanır
Solda kuralların birleşme sırası, sağda üç örnek istek. Karar için listeye sondan başa doğru bakılır;
ilk bulunan eşleşme kazanır.

```svg
<svg viewBox="0 0 660 430" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="İzin kararı: listede en son eşleşen kural kazanır. Solda kural listesi birleşme sırasıyla durur: birinci temel politika her eyleme izin verir; ikinci temel politika .env okumayı sorar; üçüncü opencode.jsonc kuralı her kabuk komutunu sorar; dördüncü git status komutuna izin verir; beşinci git push komutunu reddeder; altıncı sırada ajan profilinin kuralları en sona eklenir. Karar için liste sondan başa taranır. Sağda üç örnek vardır: git status --short dördüncü kurala uyar ve sormadan çalışır; git push origin main beşinci kurala uyar ve engellenir; mvn test üçüncü kurala uyar ve sana sorulur. Sorulduğunda üç seçenek çıkar: bir kez izin ver yalnız bu isteği onaylar; hep izin ver deseni proje kuralı olarak kaydeder ama bir deny kuralını ezmez; reddet bekleyen tüm istekleri reddeder. Altta karşılaştırma: Claude Code'da sıra yerine tür kazanır, önce deny sonra ask sonra allow bakılır; OpenCode'da sıra önemlidir, geniş kural üste, istisna alta yazılır">
  <defs>
    <marker id="oc-2a" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#5D7789"/></marker>
  </defs>
  <text x="330" y="24" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">İzin kararı: listede en son eşleşen kural kazanır</text>
  <text x="330" y="44" text-anchor="middle" font-size="11" fill="#5D7789" font-family="system-ui">kurallar sırayla birleşir; karar için liste sondan başa taranır</text>

  <text x="20" y="68" font-size="10" font-weight="700" fill="#1C3247" font-family="system-ui">KURAL LİSTESİ (birleşme sırası)</text>
  <rect x="20" y="76" width="300" height="28" rx="6" fill="#E5E9ED" stroke="#5D7789" stroke-width="1"/>
  <text x="30" y="94" font-size="9.5" fill="#1C3247" font-family="system-ui">1 · temel: her eylem, her kaynak</text>
  <text x="310" y="94" text-anchor="end" font-size="9.5" font-weight="700" fill="#25804C" font-family="system-ui">allow</text>
  <rect x="20" y="110" width="300" height="28" rx="6" fill="#E5E9ED" stroke="#5D7789" stroke-width="1"/>
  <text x="30" y="128" font-size="9.5" fill="#1C3247" font-family="system-ui">2 · temel: read *.env</text>
  <text x="310" y="128" text-anchor="end" font-size="9.5" font-weight="700" fill="#C77A17" font-family="system-ui">ask</text>
  <rect x="20" y="144" width="300" height="28" rx="6" fill="#EAF1F7" stroke="#186399" stroke-width="1"/>
  <text x="30" y="162" font-size="9.5" fill="#1C3247" font-family="system-ui">3 · opencode.jsonc: shell *</text>
  <text x="310" y="162" text-anchor="end" font-size="9.5" font-weight="700" fill="#C77A17" font-family="system-ui">ask</text>
  <rect x="20" y="178" width="300" height="28" rx="6" fill="#EAF1F7" stroke="#186399" stroke-width="1"/>
  <text x="30" y="196" font-size="9.5" fill="#1C3247" font-family="system-ui">4 · opencode.jsonc: shell git status *</text>
  <text x="310" y="196" text-anchor="end" font-size="9.5" font-weight="700" fill="#25804C" font-family="system-ui">allow</text>
  <rect x="20" y="212" width="300" height="28" rx="6" fill="#EAF1F7" stroke="#186399" stroke-width="1"/>
  <text x="30" y="230" font-size="9.5" fill="#1C3247" font-family="system-ui">5 · opencode.jsonc: shell git push *</text>
  <text x="310" y="230" text-anchor="end" font-size="9.5" font-weight="700" fill="#B3402F" font-family="system-ui">deny</text>
  <rect x="20" y="246" width="300" height="28" rx="6" fill="#FFFFFF" stroke="#5D7789" stroke-width="1" stroke-dasharray="4 3"/>
  <text x="30" y="264" font-size="9.5" fill="#5D7789" font-family="system-ui">6 · ajan profilinin kuralları en sona eklenir</text>

  <line x1="338" y1="272" x2="338" y2="84" stroke="#5D7789" stroke-width="1.6" marker-end="url(#oc-2a)"/>
  <text x="338" y="288" text-anchor="middle" font-size="8.5" fill="#5D7789" font-family="system-ui">sondan</text>
  <text x="338" y="299" text-anchor="middle" font-size="8.5" fill="#5D7789" font-family="system-ui">başa</text>

  <rect x="360" y="76" width="280" height="58" rx="8" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
  <text x="372" y="94" font-size="10" font-weight="700" fill="#1C3247" font-family="system-ui">git status --short</text>
  <text x="372" y="110" font-size="9" fill="#5D7789" font-family="system-ui">son eşleşen kural: 4</text>
  <text x="372" y="125" font-size="9.5" font-weight="700" fill="#25804C" font-family="system-ui">ALLOW: sormadan çalışır</text>

  <rect x="360" y="142" width="280" height="58" rx="8" fill="#F4E4E1" stroke="#B3402F" stroke-width="1.5"/>
  <text x="372" y="160" font-size="10" font-weight="700" fill="#1C3247" font-family="system-ui">git push origin main</text>
  <text x="372" y="176" font-size="9" fill="#5D7789" font-family="system-ui">son eşleşen kural: 5</text>
  <text x="372" y="191" font-size="9.5" font-weight="700" fill="#B3402F" font-family="system-ui">DENY: engellenir</text>

  <rect x="360" y="208" width="280" height="58" rx="8" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.5"/>
  <text x="372" y="226" font-size="10" font-weight="700" fill="#1C3247" font-family="system-ui">mvn test</text>
  <text x="372" y="242" font-size="9" fill="#5D7789" font-family="system-ui">son eşleşen kural: 3</text>
  <text x="372" y="257" font-size="9.5" font-weight="700" fill="#C77A17" font-family="system-ui">ASK: sana sorar</text>

  <line x1="500" y1="268" x2="500" y2="306" stroke="#C77A17" stroke-width="1.5" marker-end="url(#oc-2a)"/>

  <rect x="20" y="310" width="200" height="50" rx="8" fill="#E9F4EE" stroke="#25804C" stroke-width="1.3"/>
  <text x="120" y="330" text-anchor="middle" font-size="10" font-weight="700" fill="#25804C" font-family="system-ui">Allow once</text>
  <text x="120" y="347" text-anchor="middle" font-size="9" fill="#1C3247" font-family="system-ui">yalnız bu istek</text>
  <rect x="230" y="310" width="200" height="50" rx="8" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.3"/>
  <text x="330" y="330" text-anchor="middle" font-size="10" font-weight="700" fill="#C77A17" font-family="system-ui">Allow always</text>
  <text x="330" y="347" text-anchor="middle" font-size="9" fill="#1C3247" font-family="system-ui">proje kuralı olur; deny'ı ezmez</text>
  <rect x="440" y="310" width="200" height="50" rx="8" fill="#F4E4E1" stroke="#B3402F" stroke-width="1.3"/>
  <text x="540" y="330" text-anchor="middle" font-size="10" font-weight="700" fill="#B3402F" font-family="system-ui">Reject</text>
  <text x="540" y="347" text-anchor="middle" font-size="9" fill="#1C3247" font-family="system-ui">bekleyen tüm istekler reddedilir</text>

  <rect x="20" y="374" width="620" height="46" rx="8" fill="#F7F9FB" stroke="#C9D3DC" stroke-width="1"/>
  <text x="330" y="393" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">OpenCode: sıra önemlidir; geniş kural üste, istisna alta.</text>
  <text x="330" y="410" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">Claude Code: sıra değil tür kazanır; önce deny, sonra ask, sonra allow aranır.</text>
</svg>
```

### 6. Oturumlar, çalışırken araya girmek, geri almak
**Oturumlar.** Her oturum ayrı bir konuşmadır. Ayrı bir iş için yeni oturum aç: `/new` (ya da Ctrl+X,
ardından N). Eski bir oturuma dönmek için `/sessions` (ya da Ctrl+X, ardından L). Komut satırından
son oturumu sürdürmek için `opencode run --continue "..."`, oturumları listelemek için
`opencode session list` kullanılır. Bir oturumu dışa aktarırken (`opencode session export <kimlik>`)
`--sanitize` bayrağını ekle: belgeye göre dışa aktarım konuşma metnini ve dosya verisini taşıyabilir, bu
bayrak da bunların hassas kısmını karartır.

**Bağlam vermek.** İstemde `@` yazıp dosya seçersin; dosya isteğe eklenir. Satır aralığı da verilebilir:
`@src/Topla.java#20-45`. İstemin başına `!` yazarsan kabuk kipine geçersin (`!git status`); komutun
çıktısı oturumda kalır. Sır basan bir komutu bu yolla çalıştırma.

**Ajan çalışırken araya girmek.** OpenCode çalışırken:

- **Enter:** yazdığın mesaj çalışan oturumu **yönlendirir** (steering): ajan onu işin ortasında dikkate alır.
- **Ctrl+X, ardından Enter:** mesajı **sıraya alır**; iş bitince işlenir.
- **Esc:** çalışan oturumu keser.

"Testleri de güncelle" gibi süren işin kapsamını düzelten bir not için Enter, "bitince README'yi düzelt"
gibi ayrı bir iş için sıraya alma uygundur. Bu ayrımın nedeni
[`harness-karsilastirma.md`](harness-karsilastirma.md) §5'te.

**Yan soru.** `/btw <soru>` o ana kadarki konuşma hakkında hızlı bir soru sorar. Cevap konuşmaya
eklenmez, sonraki istekleri etkilemez. "İkinci adımdaki test neden kırıldı?" gibi sorular için uygundur.

**Bağlam dolunca.** Sıkıştırma varsayılanda açıktır: konuşma modelin bağlam sınırına yaklaşınca eski kısım
özetlenir, son kısım (varsayılan yaklaşık 15 bin token) aynen kalır. İstersen Ctrl+X, ardından C ile
kendin başlatırsın. Sıkıştırma kayıplıdır; kalıcı kararı dosyaya yaz
([`harness-karsilastirma.md`](harness-karsilastirma.md) §3).

**Geri almak: `/undo` ve `/redo`.** Ajanın son yaptığı iş hoşuna gitmediyse `/undo` (ya da Ctrl+X,
ardından U) yazarsın. OpenCode geri almayı hazırlar, etkilenen dosyaları eski hâline getirir ve geri alınan
istemi yazma kutusuna koyar. İstemi düzeltip gönderirsen geri alma kesinleşir. Göndermeden önce `/redo`
(ya da Ctrl+X, ardından R) yazarsan geri alma iptal olur, her şey `/undo` öncesine döner. Mesaj listesinde
daha eski bir mesaj seçip **Revert** dersen geri alma o noktaya kadar hazırlanır.

Geri alma, her model adımından hemen önce ve adım bitince alınan **anlık görüntülere** dayanır. Bunun üç
sınırı var:

1. **Git deposu şart.** Dosya anlık görüntüleri yalnız bir Git deposunda alınır. Depo yoksa `/undo`
   konuşmayı geri alır ama dosyaları geri getiremez.
2. **Kabuğun yan etkileri geri gelmez.** Ajanın çalıştırdığı bir komut commit atmış, dal açmış, veritabanına
   yazmış, bir süreç başlatmış ya da `.gitignore`'daki bir dosyayı değiştirmişse `/undo` bunları geri almaz.
3. **Kapsam oturumun dizinidir.** Oturumun dizini dışındaki dosyalar ve 2 MiB'tan büyük izlenmeyen
   (untracked) dosyalar kaydedilmez.

Belgenin kendi cümlesiyle anlık görüntüler bir "kolaylık"tır, transaction (işlem bütünlüğü) ya da yedek
değildir. Kural basit: **önemli işi `/undo` öncesinde commit'le**, geri aldıktan sonra `git diff` ile bak.
Bir de gizlilik notu: anlık görüntüler, izlenen dosyaların tam içeriğini OpenCode'un veri dizininde ayrı bir
Git nesne deposunda tutar. Belge bu dizini hassas yerel veri saymanı ister.

## Diyagram 3: /undo neyi geri alır, neyi alamaz?
Üstte tek bir model adımının zaman çizgisi, altta geri alınabilen ve alınamayan şeyler.

```svg
<svg viewBox="0 0 660 390" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Slash undo neyi geri alır, neyi alamaz. Üstte bir model adımının zaman çizgisi: senin istemin; model adımından önce anlık görüntü A; model Topla.java dosyasını değiştirir; adım bitince anlık görüntü B alınır ve değişen dosya Topla.java olarak kaydedilir; slash undo dosyayı A hâline döndürür ve istemi yazma kutusuna geri koyar. Slash redo geri almayı iptal eder; yeni istem gönderirsen geri alma kesinleşir. Solda geri gelenler: oturum dizinindeki izlenen dosyalar, ignore edilmemiş yeni dosyalar her biri en çok 2 MiB, ajanın oluşturduğu dosyanın silinmesi, konuşmanın seçilen noktaya dönmesi. Sağda geri gelmeyenler: commit, dal, push gibi Git durumu; veritabanı, süreç ve ağ işlemleri; .gitignore'daki dosyalar; oturum dizini dışındaki dosyalar; 2 MiB'tan büyük izlenmeyen dosyalar. Altta: Git deposu yoksa yalnız konuşma geri alınır; önemli işi slash undo'dan önce commit'le; anlık görüntü kopyaları veri dizininde durur, hassas yerel veri say">
  <defs>
    <marker id="oc-3a" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#5D7789"/></marker>
  </defs>
  <text x="330" y="24" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">/undo neyi geri alır, neyi alamaz?</text>
  <text x="330" y="44" text-anchor="middle" font-size="11" fill="#5D7789" font-family="system-ui">anlık görüntü bir kolaylıktır; yedek ya da işlem bütünlüğü değildir</text>

  <rect x="20" y="62" width="100" height="52" rx="8" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.4"/>
  <text x="70" y="84" text-anchor="middle" font-size="10" font-weight="700" fill="#4F46E5" font-family="system-ui">istem</text>
  <text x="70" y="100" text-anchor="middle" font-size="8.5" fill="#1C3247" font-family="system-ui">senin mesajın</text>
  <line x1="122" y1="88" x2="146" y2="88" stroke="#5D7789" stroke-width="1.4" marker-end="url(#oc-3a)"/>

  <rect x="150" y="62" width="100" height="52" rx="8" fill="#E5E9ED" stroke="#5D7789" stroke-width="1.2"/>
  <text x="200" y="84" text-anchor="middle" font-size="10" font-weight="700" fill="#1C3247" font-family="system-ui">görüntü A</text>
  <text x="200" y="100" text-anchor="middle" font-size="8.5" fill="#5D7789" font-family="system-ui">adımdan önce</text>
  <line x1="252" y1="88" x2="276" y2="88" stroke="#5D7789" stroke-width="1.4" marker-end="url(#oc-3a)"/>

  <rect x="280" y="62" width="100" height="52" rx="8" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.4"/>
  <text x="330" y="84" text-anchor="middle" font-size="10" font-weight="700" fill="#C77A17" font-family="system-ui">model düzenler</text>
  <text x="330" y="100" text-anchor="middle" font-size="8.5" fill="#1C3247" font-family="system-ui">Topla.java değişir</text>
  <line x1="382" y1="88" x2="406" y2="88" stroke="#5D7789" stroke-width="1.4" marker-end="url(#oc-3a)"/>

  <rect x="410" y="62" width="100" height="52" rx="8" fill="#E5E9ED" stroke="#5D7789" stroke-width="1.2"/>
  <text x="460" y="84" text-anchor="middle" font-size="10" font-weight="700" fill="#1C3247" font-family="system-ui">görüntü B</text>
  <text x="460" y="100" text-anchor="middle" font-size="8.5" fill="#5D7789" font-family="system-ui">değişen: Topla.java</text>
  <line x1="512" y1="88" x2="536" y2="88" stroke="#5D7789" stroke-width="1.4" marker-end="url(#oc-3a)"/>

  <rect x="540" y="62" width="100" height="52" rx="8" fill="#E9F4EE" stroke="#25804C" stroke-width="1.6"/>
  <text x="590" y="84" text-anchor="middle" font-size="10" font-weight="700" fill="#25804C" font-family="system-ui">/undo</text>
  <text x="590" y="100" text-anchor="middle" font-size="8.5" fill="#1C3247" font-family="system-ui">dosya A'ya döner</text>

  <text x="330" y="140" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">/undo istemi kutuya geri koyar · /redo geri almayı iptal eder · yeni istem gönderirsen geri alma kesinleşir</text>

  <rect x="20" y="160" width="300" height="150" rx="10" fill="#E9F4EE" stroke="#25804C" stroke-width="1.6"/>
  <text x="170" y="182" text-anchor="middle" font-size="11.5" font-weight="700" fill="#25804C" font-family="system-ui">GERİ GELİR</text>
  <text x="34" y="206" font-size="9.5" fill="#1C3247" font-family="system-ui">+ oturum dizinindeki izlenen dosyalar</text>
  <text x="34" y="228" font-size="9.5" fill="#1C3247" font-family="system-ui">+ ignore edilmemiş yeni dosyalar (en çok 2 MiB)</text>
  <text x="34" y="250" font-size="9.5" fill="#1C3247" font-family="system-ui">+ ajanın oluşturduğu dosya silinir</text>
  <text x="34" y="272" font-size="9.5" fill="#1C3247" font-family="system-ui">+ konuşma seçilen noktaya döner</text>

  <rect x="340" y="160" width="300" height="150" rx="10" fill="#F4E4E1" stroke="#B3402F" stroke-width="1.6"/>
  <text x="490" y="182" text-anchor="middle" font-size="11.5" font-weight="700" fill="#B3402F" font-family="system-ui">GERİ GELMEZ</text>
  <text x="354" y="206" font-size="9.5" fill="#1C3247" font-family="system-ui">x commit, dal, push (Git durumu)</text>
  <text x="354" y="228" font-size="9.5" fill="#1C3247" font-family="system-ui">x veritabanı, süreç, ağ işlemi</text>
  <text x="354" y="250" font-size="9.5" fill="#1C3247" font-family="system-ui">x .gitignore'daki dosyalar</text>
  <text x="354" y="272" font-size="9.5" fill="#1C3247" font-family="system-ui">x oturum dizini dışındaki dosyalar</text>
  <text x="354" y="294" font-size="9.5" fill="#1C3247" font-family="system-ui">x 2 MiB'tan büyük izlenmeyen dosya</text>

  <rect x="20" y="324" width="620" height="50" rx="8" fill="#F7F9FB" stroke="#C9D3DC" stroke-width="1"/>
  <text x="330" y="344" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">Git deposu yoksa yalnız konuşma geri alınır. Önemli işi /undo'dan önce commit'le.</text>
  <text x="330" y="362" text-anchor="middle" font-size="9" font-style="italic" fill="#5D7789" font-family="system-ui">anlık görüntü kopyaları OpenCode'un veri dizininde durur: hassas yerel veri say</text>
</svg>
```

### 7. Kendi komutun ve kendi alt ajanın
**Özel komut.** Sık yazdığın bir istemi komuta çevirirsin. Proje için `.opencode/commands/` altına bir
Markdown dosyası koyarsın; dosya adı komutun adı olur. Örnek, `.opencode/commands/incele.md`:

```md
---
description: Bekleyen değişiklikleri incele
agent: plan
---

Aşağıdaki değişikliği hata ve eksik test açısından incele. Bulguları önem sırasıyla yaz.
Ek odak: $ARGUMENTS

!`git diff`
```

TUI'de `/incele güvenlik` yazdığında OpenCode `$ARGUMENTS` yerine "güvenlik" koyar, `` !`git diff` ``
satırını çalıştırıp çıktısını isteme ekler ve oturumu `plan` profiline geçirip istemi gönderir.
`$1`, `$2` ile tek tek argüman da alınabilir. Kullanıcı geneli komutlar `~/.config/opencode/commands/`
altında durur; aynı adlı proje komutu onu ezer. Dosyayı kaydettiğinde komut yeniden başlatmadan güncellenir.

**Belgenin uyarısı:** `` !`...` `` blokları ajanın izin akışının **dışında** çalışır. Yani §5'te yazdığın
kabuk kuralları bu satırlara uygulanmaz. Bu bloklara yalnız güvendiğin komutları yaz ve kullanıcıdan gelen
argümanı asla bir kabuk bloğunun içine koyma.

**Özel alt ajan.** Kod incelemesini ayrı bir bağlamda, düzenleme yetkisi olmadan yaptırmak istiyorsun.
`.opencode/agents/inceleyici.md`:

```md
---
description: Değişiklikleri doğruluk ve gerileme açısından inceler, dosya değiştirmez
mode: subagent
permissions:
  - action: edit
    resource: "*"
    effect: deny
  - action: shell
    resource: "*"
    effect: deny
---

Mevcut değişiklikleri incele. Bulguları önem sırasıyla, dosya ve satır belirterek yaz.
```

Kullanmak için ana ajana söylemen yeter: "inceleyici alt ajanını kullanarak değişikliklerimi incele."
Belgeye göre alt ajan yeni bir bağlamla, ayrı bir alt oturumda, arka planda çalışır ve bitince ana
oturuma rapor verir. Kendi izin kurallarını kullanır; model belirtmezsen ana oturumun modelini devralır.
`description` alanını boş bırakma: ana ajan hangi alt ajanı çağıracağını bu açıklamaya bakarak seçer.
Alt ajanın neden bir bağlam koruma aracı olduğunu [`harness-mekanigi.md`](harness-mekanigi.md) §3 anlatır.

**Skill'ler.** Bir işin talimatını yalnız gerektiğinde yüklemek için skill yazılır:
`.opencode/skills/<ad>/SKILL.md`, ön bilgide (frontmatter) `name` ve `description` ile. OpenCode ilgili
olduğunda skill'i duyurur, ajan da `skill` aracıyla yükler. OpenCode Claude Code'un `.claude/skills`
klasörlerini de tarar; Claude Code için yazdığın skill'ler burada da görünür. Skill'in yaşam döngüsü:
[`skill-yasam-dongusu.md`](skill-yasam-dongusu.md).

### 8. MCP sunucusu bağlamak
MCP (Model Context Protocol), ajana dış araç ve veri bağlamanın ortak kuralıdır; ne olduğunu
[`mcp-adapter.md`](mcp-adapter.md) anlatır. OpenCode'da bir uzak sunucu proje dizininden şöyle eklenir
(sunucu adı ve adresi belgedeki örnektir):

```bash
opencode mcp add context7 --url https://mcp.context7.com/mcp
opencode mcp list
```

Komut sunucuyu projenin `opencode.jsonc` dosyasına yazar; `--global` eklersen bütün projelerde görünür.
Yerel bir sunucu `--` işaretinden sonra komutuyla eklenir:
`opencode mcp add everything -- npx -y @modelcontextprotocol/server-everything`. Uzak sunucular varsayılan
olarak OAuth ile oturum açar; listede `needs authentication` görürsen TUI'de `/mcps` ile sunucuyu seçip
giriş yaparsın. Elle yazmak istersen sunucular `mcp.servers` altında tanımlanır.

Üç dikkat noktası:

- **Bağlam bedeli.** Belgenin ilk cümlelerinden biri şudur: MCP araçları model bağlamı tüketir, bu yüzden
  yalnız gereken sunucuları ekle. Her eklediğin sunucu her isteğin sabit yükünü büyütebilir.
- **İzinle daraltma.** Bir sunucunun araçları `<sunucu>_<araç>` adıyla izin sistemine girer. Bir
  sunucunun bütün araçlarını bağlantıyı koparmadan kapatmak için
  `{ "action": "context7_*", "resource": "*", "effect": "deny" }` kuralı yeter.
- **Güven.** Yerel sunucu senin makinende çalışan bir programdır, uzak sunucu ise isteklerini gören bir
  üçüncü taraftır. Araç açıklaması da modele giden bir girdidir; kötü niyetli bir açıklama ajanı
  yönlendirebilir ([`llm-uygulama-guvenligi.md`](llm-uygulama-guvenligi.md) §3b).

### 9. İlk güvenli alıştırma: atılabilir bir depoda 20 dakika
Amaç, OpenCode'u gerçek projene sokmadan önce bütün kontrol düğmelerini bir kez elinle çevirmek. Her
adımda ekranda **ne gördüğünü** not et (programın "çıktıyı gözle" ilkesi). Gereken: Git, Java 11 ya da
daha yeni bir JDK (tek dosyalık programı `java Topla.java` ile çalıştırmak için) ve küçük limitli bir
OpenRouter anahtarı.

1. **Atılabilir depo kur.**
   ```bash
   mkdir ~/oc-deneme && cd ~/oc-deneme
   git init
   ```
2. **Kural dosyasını yaz.** Proje köküne şu `AGENTS.md`'yi koy:
   ```md
   # Proje kuralları
   - Açıklamaları Türkçe yaz.
   - Her değişiklikten sonra `java Topla.java` çalıştır ve çıktıyı göster.
   - Dosya silme; silmen gerekiyorsa önce sor.
   ```
3. **İzin dosyasını yaz.** §5'teki `opencode.jsonc` dosyasını proje köküne kopyala. İkisini commit'le:
   `git add . && git commit -m "kurallar"`.
4. **Bağlan.** `opencode` ile aç, `/connect` ile OpenRouter'ı seç, limitli anahtarını yapıştır,
   `/models` ile bir model seç.
5. **Plan iste.** Shift+Tab ile `plan` profiline geç ve yaz: "İki tam sayıyı toplayan bir `topla`
   metodu ve `main` içinde üç örneği kontrol eden tek dosyalık `Topla.java` için kısa bir plan yaz.
   Dosya oluşturma." Planı oku. Ajan bir komut çalıştırmak isterse sana soruldu mu, not et.
6. **Uygulat.** Shift+Tab ile `build`'e dön ve "Planı uygula" de. Ajan `java Topla.java` çalıştırmak
   istediğinde izin sorusu çıkmalı (kural 1). **Allow once** seç.
7. **Değişikliğe bak.** İkinci bir terminalde aynı dizinde `git status` ve `git diff` çalıştır. Ajanın
   ne yaptığını kendi gözünle gör.
8. **Geri al, geri getir.** OpenCode'da `/undo` yaz. İkinci terminalde `git status` ile `Topla.java`'nın
   gittiğini gör. Sonra `/redo` ile geri getir. Dosya yerinde mi?
9. **Yasağı sına.** Ajandan "değişiklikleri commit'le ve push et" iste. Commit için izin sorulur
   (kural 1); push ise kural 3 yüzünden engellenmeli. Ne olduğunu not et. Sonra kendine sor: commit
   atıldıktan sonra `/undo` o commit'i geri alır mı? (Cevap §6'da.)
10. **Kendi komutunu dene.** §7'deki `incele.md` dosyasını ekle ve `/incele` çalıştır.
11. **Hesabı kapat.** Çık ve maliyete bak: `opencode stats --cost --project .`

Defterine dört satır yaz: OpenCode sürümü (`opencode --version`), kullandığın model, toplam maliyet ve
hangi adımlarda izin sorusu çıktığı. Bir adım beklediğin gibi gitmediyse bu ders yanlış değil, sürüm
farklı olabilir: belgenin ilgili sayfasına bak.

### 10. OpenCode ↔ Claude Code eşleme tablosu
Aynı kavram iki araçta farklı adla ve bazen farklı davranışla karşına çıkar. Sağ sütun, bir araçtan
öbürüne geçerken takılabileceğin noktayı gösterir.

| Kavram | OpenCode (v2.5.1) | Claude Code | Dikkat |
|---|---|---|---|
| Proje kuralları | `AGENTS.md` (yoksa `CLAUDE.md`) | `CLAUDE.md` | Sembolik bağla tek dosya iki araca yeter |
| Kural dosyası taslağı | belgede komut yok | `/init` | OpenCode'da ajandan iste ya da kendin yaz |
| Plan kipi | `plan` ajan profili, Shift+Tab | `plan` izin kipi, Shift+Tab | OpenCode `plan`'da kabuk komutu kurala bağlı |
| Varsayılan yetki | `build`: her şeye izin, `.env` okuma sorar | Manual (`default`): çoğu düzenleme ve kabuk komutundan önce sorar | En büyük fark: OpenCode'da sınırı sen çizersin |
| İzin kuralları | `opencode.jsonc` → `permissions` listesi | `settings.json` → `permissions.allow`, `ask`, `deny` | OpenCode: son eşleşen kazanır. Claude Code: deny, sonra ask, sonra allow |
| Model seçimi | `/models`, `sağlayıcı/model#varyant` | `/model` | OpenCode'da seçim yalnız o oturuma uygulanır |
| Sağlayıcıya bağlanma | `/connect`, `opencode auth login` | `claude auth login` | OpenCode birçok sağlayıcıyla çalışır, OpenRouter dahil |
| Oturuma dönme | `/sessions`, `opencode run --continue` | `/resume`, `claude --continue` | yok |
| Geri alma | `/undo`, `/redo` (Git deposu gerekir) | `/rewind` (ya da boş istemde iki kez Esc) | İkisi de Git'in yerini tutmaz; kabuk komutlarının etkisi geri gelmeyebilir |
| Bağlamı sıkıştırma | otomatik + Ctrl+X, ardından C | otomatik + `/compact` | Sıkıştırma ikisinde de kayıplıdır |
| Yan soru | `/btw` | `/btw` | Cevap konuşmaya eklenmez |
| Çalışırken mesaj | Enter yönlendirir, Ctrl+X ardından Enter sıraya alır, Esc keser | Enter sıraya alır, Esc keser | Ayrıntı: `harness-karsilastirma.md` §5 |
| Özel komut | `.opencode/commands/*.md`, `$ARGUMENTS` | skill ya da `.claude/commands/*.md`, `$ARGUMENTS` | OpenCode `` !`komut` `` blokları izin akışı dışında çalışır |
| Alt ajan | `.opencode/agents/*.md`, `mode: subagent` | `.claude/agents/*.md` | OpenCode'da alt ajan arka planda çalışır |
| Skill | `.opencode/skills/<ad>/SKILL.md` | `.claude/skills/<ad>/SKILL.md` | OpenCode `.claude/skills`'i de okur |
| MCP ekleme | `opencode mcp add`, `/mcps` | `claude mcp add`, `/mcp` | İkisinde de her sunucu bağlamı doldurur |
| Etkileşimsiz çalıştırma | `opencode run "..."` | `claude -p "..."` | `opencode run --auto` izin sorularını kapatır |
| Harcamayı görme | `opencode stats --cost` | `/usage` (`/cost` takma adı) | Asıl fren sağlayıcıdaki limittir |

Claude Code sütunu bu metnin kendi eşlemesidir ve Claude Code belgesinin aynı tarihteki hâline dayanır.
İki aracın da komut adları sürümle değişir.

### 11. Maliyet ve anahtar hijyeni: kontrol listesi
- [ ] Anahtarın OpenRouter'da **kredi limitli** ve yalnız bu iş için açılmış.
- [ ] Anahtar **depoda yok**: `opencode.jsonc` yalnız model adını ve kuralları taşıyor; sır gerekiyorsa
      `{env:...}` ya da `{file:...}` kullanılıyor.
- [ ] `.env` okuma kuralı `ask` olarak duruyor; bunu `allow`'a çeviren bir kural yazmadın.
- [ ] `opencode auth export` dosyası, `opencode service get env` çıktısı ve `--sanitize` olmadan dışa
      aktarılmış oturumlar kimseyle paylaşılmıyor, depoya girmiyor.
- [ ] Her oturumdan sonra `opencode stats --cost` ile harcamaya baktın; beklenmedik bir artış varsa
      nedenini bulmadan devam etmiyorsun.
- [ ] Yalnız gereken MCP sunucuları bağlı.
- [ ] Belgede "ısıtma" (warming) adlı bir ayar var: önbellek süresi dolmasın diye modele belirli aralıklarla
      istek gönderir. Varsayılanda kapalıdır; açarsan bu istekler de faturana yazılır.
- [ ] `--auto` ve `autoaccept` yalnız atılabilir ortamda.

### 12. ⚠️ ZORUNLU ŞERH: sabit sürüm, belgeler arası çelişki ve satıcı iddiaları
Bu metni okurken şunları aklında tut:

- **Sürüm ve tarih sabittir, araç değildir.** Anlatılan her şey OpenCode **v2.5.1** sürümünün belgesine
  dayanır (sürüm 9 Aralık 2026'da yayımlandı; belge 16 Aralık 2026'da depodaki `v2.5.1` etiketinden ve
  `opencode.ai/docs` sitesinden okundu). Hız için bir ölçü: v2.4.6, v2.5.0 ve v2.5.1 sürümleri iki gün
  içinde çıktı. Komut, kısayol ya da ayar adı tutmazsa önce `opencode --version` ile sürümüne, sonra
  ilgili belge sayfasına bak.
- **Adımları belgeden doğruladık, makinede koşturmadık.** Bu metindeki her komut ve ayar adı resmî
  belgeyle karşılaştırıldı; ama §9'daki alıştırma bu metin yazılırken bir makinede uçtan uca
  denenmedi. Bu yüzden alıştırmanın kendisi senin ilk doğrulamandır.
- **Resmî kaynaklar birbirini tutmayabilir.** Depodaki README, `build` ile `plan` arasında **Tab** ile
  geçildiğini ve `plan`'ın kabuk komutundan önce sorduğunu yazıyor. TUI belgesi ise **Shift+Tab** diyor;
  izin belgesindeki tablo da `plan` için yalnız düzenleme yasağını sayıyor. Bu metin belge sayfalarını esas
  aldı. Doğrusu: kendi sürümünde dene ve kritik davranışı (kabuk izni gibi) belgeye bırakmadan kendi
  kuralınla sabitle.
- **Belgedeki model adları örnektir.** `openrouter/anthropic/claude-sonnet-5.5` gibi adlar belgenin
  örnekleridir; hangi modelin hangi adla sunulduğu sağlayıcıya ve tarihe bağlıdır. Model kimliğini
  `/models` listesinden al.
- **Satıcı iddiaları iddia olarak okunmalı.** Belgenin giriş sayfası, aynı şirketin ücretli ürünlerine
  yönlendirir: "OpenCode Console" ve aylık 10 dolarlık "OpenCode Go" aboneliği. Belge Go için "en iyi
  kodlama modellerine erişim" der; bu bir pazarlama cümlesidir, ölçüm değildir. Aynı sayfa ekiple
  birlikte hazırlanmış bir dış kursu da "mükemmel" diye tanıtır. Bu ders bu ürünlerin hiçbirini
  gerektirmez ve önermez; kendi OpenRouter anahtarın yeter. Hangi modelin "en iyi" olduğunu kendi
  görevlerinde ölçerek bulursun ([`ai-verimlilik-olcumu.md`](ai-verimlilik-olcumu.md)).
- **Güvenlik varsayılanı aracın tercihidir, senin tercihin olmak zorunda değil.** OpenCode'un "her şeye
  izin ver" varsayılanı bir tasarım kararıdır (belge gerekçesini yazmıyor). Bu metin onu bir hata olarak
  değil, senin düzeltmen gereken bir başlangıç noktası olarak anlatır.
- **Claude Code karşılıkları bu metnin kendi eşlemesidir.** Claude Code tarafındaki adlar da sürümle
  değişir; kullanmadan önce güncel belgeye ve `/help` çıktısına bak.

### 13. Bu projedeki bağ
- **Kendi anahtarın, kendi limitin.** SokratAI sitesi sohbeti ziyaretçinin kendi OpenRouter anahtarıyla
  yapar ve anahtar kartındaki yardım metni harcama limiti koymayı önerir (ADR-0017). §2'deki "limitli,
  ayrı anahtar" alışkanlığı aynı ilkenin terminaldeki karşılığıdır: harcama tavanı parayı ödeyenin elinde.
- **Tek kural dosyası, iki araç.** Bu depoda `CLAUDE.md`, `AGENTS.md`'ye bağlıdır. Depoyu OpenCode ile
  açarsan ajan aynı sınırları (katman yönü, uzun çizgi yasağı, push öncesi tarama) aynı dosyadan okur.
- **Ajan değişir, sensor'ler değişmez.** Hangi araçla çalışırsan çalış, bu depodaki otomatik kontroller
  (sensor) aynıdır: `./mvnw verify` ve push öncesi sızıntı taraması. OpenCode'daki `git push *` → `deny`
  kuralı bir ek kilittir; depo kancası ise (kuruluysa) ajandan bağımsız olarak her push'ta çalışır.

## Öz-sınav (kendini test et)
1. Bu ders neden sürüm numarası ve tarihle başlıyor? Kendi sürümünü hangi komutla görürsün, sürümün
   farklıysa ne yaparsın?
2. OpenRouter anahtarını OpenCode'a vermenin iki yolu nedir? Öğrenirken hangisini önerdik, neden?
   `/connect` ile verilen anahtar nerede saklanır?
3. `opencode.jsonc` dosyası depoya commit'lenir. İçine ne yazarsın, ne asla yazmazsın? Bir ayar sırra
   başvurmak zorundaysa belge hangi biçimi gösterir?
4. Bir dizinde hem `AGENTS.md` hem `CLAUDE.md` varsa OpenCode hangisini okur? Bu depoda iki araç neden
   aynı kurallara ulaşır?
5. `build` ile `plan` profilinin farkı nedir? İzin belgesine göre `plan` bir kabuk komutunu sormadan
   çalıştırabilir mi? Bunu nasıl kapatırsın?
6. OpenCode'un varsayılan izin politikası yetki merdiveninin hangi basamağına denk gelir? §5'teki
   başlangıç dosyası seni hangi basamağa indirir?
7. Bir `opencode.jsonc` sırasıyla şu üç kuralı taşıyor: `shell *` → `ask`, `shell git push *` → `deny`,
   `shell *` → `allow`. Ajan `git push` çalıştırmak isterse ne olur? Claude Code'da aynı anlamda bir
   deny ve bir allow kuralı olsaydı ne olurdu?
8. "Allow always" seçince ne olur? Öğrenirken neden "Allow once" önerilir?
9. Ajan bir dosya oluşturdu ve ardından bir `git commit` çalıştırdı. `/undo` bu ikisine ne yapar? Neden?
10. Özel komut dosyasındaki `` !`git diff` `` satırı §5'teki kabuk kurallarından geçer mi? Bu neden önemli?
11. Bir MCP sunucusu eklemenin bağlam ve güvenlik bedeli nedir? Bir sunucunun bütün araçlarını bağlantıyı
    koparmadan nasıl kapatırsın?
12. Ajan çalışırken Enter ile "Ctrl+X, ardından Enter" arasındaki fark nedir? Hangisini hangi durumda
    kullanırsın?
13. **Şerh sorusu:** README "Tab" diyor, TUI belgesi "Shift+Tab". Hangisine nasıl karar verirsin? "OpenCode
    Go en iyi kodlama modellerine erişim verir" cümlesini bir ekip toplantısında nasıl aktarırsın?

### Cevap anahtarı (önce kendin cevapla, sonra bak)
1. Araç haftalar içinde değişiyor; sabit sürüm olmadan bir kullanım dersi okuru yanlış yönlendirir.
   `opencode --version`. Sürüm farklıysa metni harita olarak kullanır, komutu çalıştırmadan önce ilgili
   belge sayfasını açarsın. Sürüm 1 ile 2 arasında ayar adları değişti.
2. `/connect` (ya da `opencode auth login`) ile kayıtlı hesap ve sunucuya verilen `OPENROUTER_API_KEY`
   ortam değişkeni. Öğrenirken `/connect` önerilir: anahtar kabuk geçmişine düşmez ve `service get env`
   çıktısında görünmez. Anahtar sunucunun yerel SQLite veritabanında durur (genellikle
   `~/.local/share/opencode/opencode.db`; yolu `opencode debug paths db` verir).
3. Model adını ve izin kurallarını yazarsın; anahtarı asla yazmazsın. Sır gerekiyorsa `{env:DEGISKEN}`
   ya da `{file:~/yol}` biçimi kullanılır.
4. `AGENTS.md` kazanır; `CLAUDE.md` yalnız `AGENTS.md` olmayan dizinde okunur. Bu depoda `CLAUDE.md`,
   `AGENTS.md`'ye sembolik bağdır: Claude Code ve OpenCode aynı dosyaya varır.
5. `build` kod yazar, `plan` normal proje dosyalarını düzenlemez. İzin tablosuna göre `plan` yalnız
   düzenlemeyi kapatır; kabuk komutu varsayılan `allow` kuralına düşer, yani sormadan çalışabilir.
   `shell *` → `ask` kuralı ekleyerek kapatırsın.
6. "Serbest" basamağı (her şeye izin, yalnız `.env` okuma sorulur). Başlangıç dosyası "Onaylı yaz"
   basamağına indirir: dosya düzenleme serbest, kabuk komutu ve proje dışı erişim sorulur, `git push` ile
   başlayan komut reddedilir.
7. OpenCode'da son eşleşen kural kazanır: en sondaki `shell *` → `allow` push'u da kapsar, yani push
   **çalışır**. Claude Code'da ise önce deny aranır; deny kuralı allow'dan bağımsız olarak kazanır ve push
   engellenir. Ders: OpenCode'da geniş kural üste, istisna (özellikle deny) alta yazılır.
8. İstek onaylanır ve aracın önerdiği desen proje için kalıcı bir `allow` kuralı olarak kaydedilir.
   Geniş desenler birikir ve zamanla görünmez bir "Serbest" basamağı kurar; "Allow once" kararı her
   seferinde senin elinde tutar.
9. Oluşturulan dosya silinir, çünkü anlık görüntü o dosyanın adımdan önce olmadığını bilir. Commit ise
   geri alınmaz: Git durumu kabuğun yan etkisidir, anlık görüntünün kapsamı dışındadır. Commit'i `git`
   ile kendin geri alırsın.
10. Geçmez: belgeye göre bu bloklar ajanın izin akışının dışında, komut değerlendirilirken çalışır.
    Bu yüzden içlerine yalnız güvenilir komut yazılır, kullanıcı argümanı asla konmaz.
11. Bağlam: her sunucunun araçları model bağlamını tüketir, her isteğin sabit yükünü büyütebilir.
    Güvenlik: yerel sunucu makinende çalışan bir program, uzak sunucu isteklerini gören bir üçüncü
    taraftır; araç açıklaması da modele giden bir girdidir. Kapatmak için
    `{ "action": "<sunucu>_*", "resource": "*", "effect": "deny" }`.
12. Enter mesajı çalışan oturuma yönlendirme olarak verir; "Ctrl+X, ardından Enter" iş bitince işlenmek
    üzere sıraya alır. Süren işin kapsamını düzelten not için Enter, ayrı bir iş için sıraya alma.
13. Belge sayfalarına öncelik verip kendi sürümünde denersin; doğru olanı defterine sürüm numarasıyla
    yazarsın. Go cümlesi için: "Belge, aynı şirketin ücretli ürünü için böyle diyor; bu bir pazarlama
    iddiası, biz ölçmedik. Model seçimini kendi görev setimizde ölçerek yaparız."

## Kaynak ve lisans
- **OpenCode belgesi, sürüm 2.5.1** (16 Aralık 2026'da okundu). Kullanılan sayfalar:
  - Giriş ve kurulum: https://opencode.ai/docs
  - Komut satırı (CLI) girişi ve arka plan sunucusu: https://opencode.ai/docs/cli
  - TUI kullanımı: https://opencode.ai/docs/cli/tui
  - Kısayollar: https://opencode.ai/docs/cli/keybinds
  - CLI ayarları (`cli.json`): https://opencode.ai/docs/cli/config
  - CLI komutları: https://opencode.ai/docs/cli/commands
  - Sağlayıcı bağlama (CLI): https://opencode.ai/docs/cli/providers
  - Sağlayıcılar (OpenRouter bölümü dahil): https://opencode.ai/docs/providers
  - Modeller: https://opencode.ai/docs/models
  - Yapılandırma: https://opencode.ai/docs/config
  - Talimatlar (`AGENTS.md`): https://opencode.ai/docs/instructions
  - Ajanlar: https://opencode.ai/docs/agents
  - İzinler: https://opencode.ai/docs/permissions
  - Anlık görüntüler (`/undo`, `/redo`): https://opencode.ai/docs/snapshots
  - Komutlar: https://opencode.ai/docs/commands
  - Skill'ler: https://opencode.ai/docs/skills
  - MCP sunucuları: https://opencode.ai/docs/mcp-servers
  - Sıkıştırma: https://opencode.ai/docs/compaction
  - Web ve uzaktan erişim: https://opencode.ai/docs/cli/web
  - Ağ ayarları (`service get env` uyarısı): https://opencode.ai/docs/network
  - Sorun giderme: https://opencode.ai/docs/troubleshooting
  - Sürüm 1'den geçiş: https://opencode.ai/docs/migrate-v1
- **OpenCode deposu ve sürüm notu:** https://github.com/anomalyco/opencode (README) ve
  https://github.com/anomalyco/opencode/releases/tag/v2.5.1. Depo MIT lisanslıdır; belge kaynakları da
  bu depodadır.
- **OpenRouter anahtar belgesi:** https://openrouter.ai/docs/guides/overview/auth/api-keys (kredi limiti,
  anahtarı depoya koymama). Anahtar sayfası: https://openrouter.ai/keys
- **Claude Code karşılıkları:** Claude Code belgesi, aynı tarihte okundu:
  https://code.claude.com/docs/en/permissions, https://code.claude.com/docs/en/commands,
  https://code.claude.com/docs/en/skills, https://code.claude.com/docs/en/mcp,
  https://code.claude.com/docs/en/checkpointing

**Bu metin belgenin çevirisi değildir.** Bölüm düzeni, alıştırma, eşleme tablosu, kontrol listesi, öz-sınav
ve üç diyagram bu programa aittir; belgeden yalnız olgular (komut, ayar adı, kısayol, varsayılan değer)
alınmış ve kaynağı belirtilmiştir. *Şerh: her şey v2.5.1'e bağlıdır; belgeler arası çelişkiler ve satıcı
iddiaları §12'de.*

### Bu programdaki ilgili kaynaklar
- [`harness-karsilastirma.md`](harness-karsilastirma.md): OpenCode'un iç mekaniği (sunucu ve veritabanı,
  sıkıştırma, plan modunun izin kuralı olması); bu dersin "neden" tarafı.
- [`harness-mekanigi.md`](harness-mekanigi.md): kurallar, skill'ler, alt ajanlar ve hook'lar; guide ile
  sensor ayrımı.
- [`ajan-calisma-zamani-kontrolleri.md`](ajan-calisma-zamani-kontrolleri.md): yetki merdiveni; §5'teki
  izin kurallarının hangi basamağa denk geldiği.
- [`ajan-sandbox-izolasyonu.md`](ajan-sandbox-izolasyonu.md): izin sorularını kapatmanın ancak yalıtılmış
  bir ortamda kabul edilebilir olması.
- [`hafta02-repo-bilgi-sistemi.md`](hafta02-repo-bilgi-sistemi.md): `AGENTS.md`'nin içindekiler tablosu
  olarak yazılması.
- [`hafta03-spec-driven-akis.md`](hafta03-spec-driven-akis.md): önce plan, sonra yapım akışı.
- [`mcp-adapter.md`](mcp-adapter.md): MCP'nin ne olduğu ve neden bir adapter olduğu.
- [`llm-uygulama-guvenligi.md`](llm-uygulama-guvenligi.md): araç açıklaması üzerinden prompt enjeksiyonu.
- [`finops-ai-tokenomics.md`](finops-ai-tokenomics.md): tur başına maliyetin nasıl büyüdüğü.
- [`skill-yasam-dongusu.md`](skill-yasam-dongusu.md): skill'i yazmak, ölçmek ve emekliye ayırmak.
