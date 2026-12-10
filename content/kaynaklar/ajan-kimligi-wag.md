---
baslik: "Ajanın Kendi Kimliği: Paylaşılan Anahtardan Kısa Ömürlü Yetkiye (WAG)"
yazar: "AI Öğretmen çalışma metni: IETF taslağı 'Workload Authorization Grant' (draft-carleton-workload-authz-grant-02), MCP iş yükü kimliği eklentisi ve Anthropic duyurusundan yola çıkan özgün özet"
tarih: "2026-12-11"
url: "https://datatracker.ietf.org/doc/draft-carleton-workload-authz-grant/"
dil: "Türkçe kavram özeti (diyagramlı)"
etiketler: 4
---

### Bu metin ne anlatıyor?
Bir ajan başka bir sisteme (bir MCP sunucusuna, bir bilet takip sistemine, bir log servisine) bağlanırken
kendini nasıl tanıtır? Bir kullanıcı adına çalışıyorsa cevap bellidir: kullanıcının girişini kullanır. Ama
ajan bir ekip ya da kurum adına, **kendi adına** çalışıyorsa bugün çoğu zaman herkesin ortak kullandığı bir API
anahtarıyla bağlanır. Bu metin o ortak anahtarın neden sorun olduğunu ve önerilen bir çözümü anlatıyor:
**Workload Authorization Grant** (WAG, iş yükü yetki belgesi). WAG'da her ajan kendi kimliğini taşır. Bu kimliği
alıp kısa ömürlü, dar kapsamlı bir erişim izni karşılığında sunar. Hedef sistem de ajanları tek tek değil,
ajanları üreten platformu **bir kez** tanır. Metin ayrıca bir okuma dersi içeriyor: duyuru WAG'a "açık standart"
diyor, taslağın kendisi ise "erken ve keşif amaçlı bir taslak" diyor.

### Bu metinde geçen temel terimler
- **İş yükü (workload):** bir insan değil, bir yazılımın kendisi: bir ajan, bir CI işi, bir servis. "İnsan
  dışı kimlik" (non-human identity) de denir.
- **Yetkilendirme sunucusu (authorization server):** "bu istek şu kaynağa erişebilir mi?" kararını verip
  erişim token'ı (access token) üreten sunucu. OAuth'un merkezindeki parça.
- **Kaynak sunucusu (resource server):** asıl veriyi ya da işlemi sunan sistem; erişim token'ını doğrular.
  Bu metinde örnek: bir MCP sunucusu.
- **JWT (JSON Web Token):** içinde alanlar (claim) bulunan, yayıncısının imzaladığı küçük bir JSON belgesi.
  İmza, belgenin değiştirilmediğini ve kimden geldiğini kanıtlar.
- **Taşıyıcı belge (bearer):** kim elinde tutuyorsa onun kullanabildiği belge. Bir otopark fişi gibi: fişi
  bulan da arabayı çıkarabilir.
- **Kitle (audience, `aud`):** bir token'ın hangi sistem için üretildiği. Kitle bağlama (audience binding) bu
  programda [`mcp-adapter.md`](mcp-adapter.md) §5.1'de geçti.

## Neden bu özet
Programın OWASP ajan riskleri tablosu ([`llm-uygulama-guvenligi.md`](llm-uygulama-guvenligi.md) §7) ASI03
satırında (kimlik ve yetkinin kötüye kullanılması) bir boşluğu adıyla yazıyor: ajanın kendi kimliği, göreve göre
daraltılmış ve süreli kimlik bilgisi ayrı bir başlık olarak işlenmiyor. Programdaki OAuth anlatımı
([`mcp-adapter.md`](mcp-adapter.md) §5.1) hep **kullanıcı adına** erişimi anlatır: kullanıcı onay verir, istemci
onun adına token alır. Ajan kendi adına çalışınca bu akış işlemez, çünkü onay verecek bir insan yoktur.

WAG bu boşluğa iyi bir örnek, çünkü sorunu net tanımlıyor ve çözümü yeni bir şey icat etmeden, var olan OAuth
parçalarıyla kuruyor. Yine de bir standart değil, bir öneri. Metni "nasıl düşünülür" dersi olarak oku,
"yarın bunu kur" talimatı olarak değil.

---

## Türkçe çalışma metni

### 1. Sorun: "kimin adına?" sorusunun ikinci cevabı
Bir ajan başka bir sisteme istek gönderirken karşı taraf iki şeyi bilmek ister: **kim** istiyor ve **ne
yapmasına** izin var. Bunun iki ayrı durumu vardır:

- **Kullanıcı adına:** Ajan senin takvimine bakıyor. Sen giriş yapıp onay verirsin, ajan senin yetkinle iş
  yapar. Bu, OAuth'un bilinen akışıdır.
- **Kendi adına:** Ajan bir Slack kanalını izleyip gelen her hata raporunu bilet sistemine yazıyor. Arkasında
  tek bir kişi yok; bütün ekip için çalışıyor. Onay verecek kimse yok.

İkinci durumda bugün en yaygın çözüm, herkesin kullandığı **ortak bir API anahtarı** ya da bir **servis hesabı**
(insan değil, bir yazılıma açılmış hesap) oluyor. Taslak bunun nedenini açıkça yazıyor: ajan platformları her
müşteri için çok sayıda ajan yaratıp yok ediyor (kanal başına, depo başına, iş hattı başına bir ajan). Her
birini her sisteme ayrı ayrı kaydetmek pratik değil. Sonuçta bir kurulumdaki bütün ajanlar tek bir kimlik
bilgisini paylaşıyor.

Duyuru bu paylaşımın üç sonucunu sayıyor:

1. **Kimin çağırdığı bilinmez.** Karşı sistem yalnız anahtarı görür; hangi ajanın ne yaptığı kayıtlarda ayrılmaz.
2. **Yetki gereğinden geniştir.** Anahtar, en çok yetki isteyen ajana göre açılır; ötekiler de o yetkiyi taşır.
3. **Tek ajanı durdurmak herkesi durdurur.** Bir ajanın erişimini kesmek için anahtarı değiştirmen gerekir;
   aynı anahtarı kullanan bütün ajanlar da etkilenir.

Gündelik bir benzetme: bir şirketin bütün çalışanlarının tek bir kapı kartını paylaştığını düşün. Kayıtlarda
yalnız "kart 17 girdi" yazar. Kart en geniş yetkiyle açılmıştır. Biri işten ayrıldığında kartı değiştirmek, herkesin
yeni kart almasını gerektirir.

```svg
<svg viewBox="0 0 660 320" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Solda paylaşılan anahtar: üç ajan aynı API anahtarıyla bilet sistemine bağlanır. Sistem kimin çağırdığını bilemez, anahtar en geniş yetkiyle açılır, bir ajanı durdurmak herkesin anahtarını değiştirmeyi gerektirir. Sağda ajan başına kimlik: her ajan kendi kısa ömürlü belgesini taşır, kayıtta her istek bir ajana bağlanır, yetki ajana göre verilir, bir ajanın erişimi ötekileri etkilemeden kesilir">
  <defs>
    <marker id="ak1-ok" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#B3402F"/></marker>
    <marker id="ak1-oky" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#25804C"/></marker>
  </defs>
  <text x="330" y="24" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">Ortak anahtar mı, ajan başına kimlik mi?</text>

  <rect x="16" y="42" width="304" height="268" rx="12" fill="#FBF0DE" stroke="#B3402F" stroke-width="1.5"/>
  <text x="168" y="64" text-anchor="middle" font-size="12.5" font-weight="700" fill="#B3402F" font-family="system-ui">Bugün: paylaşılan anahtar</text>
  <rect x="34" y="80" width="70" height="28" rx="6" fill="#FFFFFF" stroke="#1C3247" stroke-width="1.1"/>
  <text x="69" y="99" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">ajan A</text>
  <rect x="34" y="116" width="70" height="28" rx="6" fill="#FFFFFF" stroke="#1C3247" stroke-width="1.1"/>
  <text x="69" y="135" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">ajan B</text>
  <rect x="34" y="152" width="70" height="28" rx="6" fill="#FFFFFF" stroke="#1C3247" stroke-width="1.1"/>
  <text x="69" y="171" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">ajan C</text>
  <rect x="130" y="116" width="66" height="28" rx="6" fill="#F6D7CF" stroke="#B3402F" stroke-width="1.3"/>
  <text x="163" y="135" text-anchor="middle" font-size="10" font-weight="700" fill="#B3402F" font-family="system-ui">anahtar 17</text>
  <line x1="104" y1="94" x2="128" y2="124" stroke="#B3402F" stroke-width="1.2"/>
  <line x1="104" y1="130" x2="128" y2="130" stroke="#B3402F" stroke-width="1.2"/>
  <line x1="104" y1="166" x2="128" y2="136" stroke="#B3402F" stroke-width="1.2"/>
  <rect x="222" y="112" width="84" height="36" rx="8" fill="#FFFFFF" stroke="#1C3247" stroke-width="1.2"/>
  <text x="264" y="134" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">bilet sistemi</text>
  <line x1="196" y1="130" x2="218" y2="130" stroke="#B3402F" stroke-width="1.4" marker-end="url(#ak1-ok)"/>
  <text x="34" y="210" font-size="10.5" fill="#1C3247" font-family="system-ui">✗ kayıtta yalnız "anahtar 17" görünür</text>
  <text x="34" y="234" font-size="10.5" fill="#1C3247" font-family="system-ui">✗ yetki en çok isteyen ajana göre açılır</text>
  <text x="34" y="258" font-size="10.5" fill="#1C3247" font-family="system-ui">✗ B'yi durdurmak = herkesin anahtarı değişir</text>
  <text x="34" y="286" font-size="9.5" fill="#5D7789" font-family="system-ui">uzun ömürlü sır, bir yerde saklanır</text>

  <rect x="340" y="42" width="304" height="268" rx="12" fill="#E9F4EE" stroke="#25804C" stroke-width="1.8"/>
  <text x="492" y="64" text-anchor="middle" font-size="12.5" font-weight="700" fill="#25804C" font-family="system-ui">WAG: ajan başına kimlik</text>
  <rect x="358" y="80" width="96" height="28" rx="6" fill="#FFFFFF" stroke="#1C3247" stroke-width="1.1"/>
  <text x="406" y="99" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">A: belge (5 dk)</text>
  <rect x="358" y="116" width="96" height="28" rx="6" fill="#FFFFFF" stroke="#1C3247" stroke-width="1.1"/>
  <text x="406" y="135" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">B: belge (5 dk)</text>
  <rect x="358" y="152" width="96" height="28" rx="6" fill="#FFFFFF" stroke="#1C3247" stroke-width="1.1"/>
  <text x="406" y="171" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">C: belge (5 dk)</text>
  <rect x="546" y="112" width="84" height="36" rx="8" fill="#FFFFFF" stroke="#1C3247" stroke-width="1.2"/>
  <text x="588" y="134" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">bilet sistemi</text>
  <line x1="454" y1="94" x2="542" y2="122" stroke="#25804C" stroke-width="1.3" marker-end="url(#ak1-oky)"/>
  <line x1="454" y1="130" x2="542" y2="130" stroke="#25804C" stroke-width="1.3" marker-end="url(#ak1-oky)"/>
  <line x1="454" y1="166" x2="542" y2="138" stroke="#25804C" stroke-width="1.3" marker-end="url(#ak1-oky)"/>
  <text x="358" y="210" font-size="10.5" fill="#1C3247" font-family="system-ui">✓ her istek bir ajana bağlanır</text>
  <text x="358" y="234" font-size="10.5" fill="#1C3247" font-family="system-ui">✓ yetkiyi hedef sistem ajana göre verir</text>
  <text x="358" y="258" font-size="10.5" fill="#1C3247" font-family="system-ui">✓ B kesilir, A ve C çalışmaya devam eder</text>
  <text x="358" y="286" font-size="9.5" fill="#5D7789" font-family="system-ui">saklanan uzun ömürlü anahtar yok ("5 dk" örnek)</text>
</svg>
```

### 2. Fikir: ajana değil, ajanı üreten platforma güven
WAG'ın ana fikri güvenin kurulduğu yeri değiştirmek. Hedef sistem (bilet sistemi, MCP sunucusu) **ajanları tek
tek tanımaz.** Ajanları üreten platformun **kimlik sağlayıcısını** bir kez tanır. Taslak bu bileşene "iş yükü
kimlik sağlayıcısı" (Workload Identity Provider) diyor. Platform her ajana bir kimlik verir ve ajan adına imzalı
kısa bir belge üretir. Hedef sistem imzayı, önceden tanıdığı sağlayıcının anahtarıyla doğrular.

Kapı kartı benzetmesine dönelim. Bir binanın güvenliği, binaya gelen her şirket çalışanını tek tek kaydetmez.
Şirketin kart basan birimini bir kez tanır. O birimin bastığı, üstünde kişinin adı ve geçerlilik süresi yazan
kartları kabul eder. Kartı bina değil şirket basar. Ama binada hangi kata çıkılabileceğine **bina** karar verir.

Taslak bu işi üç zaman ölçeğine ayırıyor:

1. **Bir kez (sağlayıcı ile yetkilendirme sunucusu arasında):** Yetkilendirme sunucusunun yöneticisi, platformun
   kimlik sağlayıcısını kaydeder: yayıncı adresini (issuer) ve imza anahtarlarının nereden alınacağını. Tek tek
   ajanlar hakkında hiçbir şey alınıp verilmez.
2. **Her ajan için:** Platform yeni bir ajan yaratır ve ona bir kimlik numarası verir. Yetkilendirme sunucusuna da
   kaynak sunucusuna da **hiçbir şey gönderilmez.**
3. **Her erişimde:** Ajan sağlayıcıdan bir WAG alır, bunu sıradan bir OAuth token isteğiyle yetkilendirme
   sunucusuna sunar. Sunucu belgeyi tanıdığı sağlayıcının anahtarıyla doğrular, **daha önce hiç görmediği bir
   ajanı da kabul eder** ve kendi kuralına göre bir erişim token'ı verir. Ajan bu token'la kaynak sunucusuna
   gider.

Üçüncü adımdaki "daha önce görmediği ajanı da kabul eder" cümlesi tasarımın kalbi. Ajan başına kayıt yükünü
kaldıran şey bu. Aynı cümle, §6'da göreceğin bir güvenlik sorusunu da doğuruyor.

```svg
<svg viewBox="0 0 660 340" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="WAG akışı dört katılımcı arasında: iş yükü kimlik sağlayıcısı, ajan, yetkilendirme sunucusu ve kaynak sunucusu. Birinci adım bir kez yapılır: yönetici kimlik sağlayıcıyı yetkilendirme sunucusuna kaydeder. İkinci adım her ajan için: platform ajanı yaratır, kimseye bir şey gönderilmez. Üçüncü adım her erişimde: ajan sağlayıcıdan imzalı WAG alır, yetkilendirme sunucusunun token adresine sunar, kısa ömürlü ve kitlesi daraltılmış erişim token'ı alır, bu token'la kaynak sunucusuna istek gönderir">
  <defs>
    <marker id="ak2-ok" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#186399"/></marker>
  </defs>
  <text x="330" y="24" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">Bir kez tanı, her erişimde doğrula</text>

  <rect x="20" y="40" width="130" height="40" rx="8" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.5"/>
  <text x="85" y="57" text-anchor="middle" font-size="10.5" font-weight="700" fill="#4F46E5" font-family="system-ui">kimlik sağlayıcı</text>
  <text x="85" y="71" text-anchor="middle" font-size="9" fill="#1C3247" font-family="system-ui">(platformun)</text>
  <rect x="180" y="40" width="130" height="40" rx="8" fill="#FFFFFF" stroke="#1C3247" stroke-width="1.5"/>
  <text x="245" y="65" text-anchor="middle" font-size="11" font-weight="700" fill="#1C3247" font-family="system-ui">ajan</text>
  <rect x="340" y="40" width="140" height="40" rx="8" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
  <text x="410" y="57" text-anchor="middle" font-size="10.5" font-weight="700" fill="#186399" font-family="system-ui">yetkilendirme</text>
  <text x="410" y="71" text-anchor="middle" font-size="10.5" font-weight="700" fill="#186399" font-family="system-ui">sunucusu</text>
  <rect x="510" y="40" width="130" height="40" rx="8" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
  <text x="575" y="57" text-anchor="middle" font-size="10.5" font-weight="700" fill="#25804C" font-family="system-ui">kaynak sunucusu</text>
  <text x="575" y="71" text-anchor="middle" font-size="9" fill="#1C3247" font-family="system-ui">(ör. MCP sunucusu)</text>

  <line x1="85" y1="80" x2="85" y2="312" stroke="#9AAAB6" stroke-width="1" stroke-dasharray="3 3"/>
  <line x1="245" y1="80" x2="245" y2="312" stroke="#9AAAB6" stroke-width="1" stroke-dasharray="3 3"/>
  <line x1="410" y1="80" x2="410" y2="312" stroke="#9AAAB6" stroke-width="1" stroke-dasharray="3 3"/>
  <line x1="575" y1="80" x2="575" y2="312" stroke="#9AAAB6" stroke-width="1" stroke-dasharray="3 3"/>

  <rect x="60" y="94" width="376" height="30" rx="6" fill="#FDF3E7" stroke="#D9822B" stroke-width="1.2"/>
  <text x="248" y="113" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui"><tspan font-weight="700" fill="#D9822B">1. Bir kez:</tspan> yönetici sağlayıcıyı kaydeder (yayıncı + anahtarlar)</text>

  <rect x="60" y="136" width="376" height="30" rx="6" fill="#F2F6F9" stroke="#5D7789" stroke-width="1.2"/>
  <text x="248" y="155" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui"><tspan font-weight="700" fill="#5D7789">2. Her ajan:</tspan> platform ajanı yaratır; kimseye bir şey gitmez</text>

  <text x="20" y="190" font-size="10.5" font-weight="700" fill="#186399" font-family="system-ui">3. Her erişim:</text>
  <line x1="85" y1="208" x2="241" y2="208" stroke="#186399" stroke-width="1.5" marker-end="url(#ak2-ok)"/>
  <text x="165" y="202" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">imzalı WAG (JWT)</text>
  <line x1="245" y1="238" x2="406" y2="238" stroke="#186399" stroke-width="1.5" marker-end="url(#ak2-ok)"/>
  <text x="327" y="232" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">POST /token: WAG + resource</text>
  <line x1="410" y1="270" x2="249" y2="270" stroke="#186399" stroke-width="1.5" marker-end="url(#ak2-ok)"/>
  <text x="327" y="264" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">erişim token'ı (kısa, kitlesi dar)</text>
  <line x1="245" y1="302" x2="571" y2="302" stroke="#25804C" stroke-width="1.5" marker-end="url(#ak2-ok)"/>
  <text x="410" y="296" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">istek + erişim token'ı</text>
  <text x="410" y="332" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">yenileme token'ı yok: süre bitince ajan yeni WAG ister</text>
</svg>
```

### 3. Kartın içi: belgede ne yazar, ne yazmaz?
WAG bir JWT'dir. Taslağın verdiği örneğin sadeleştirilmiş hâli şöyle:

```json
{
  "typ": "oauth-wag+jwt",
  "iss": "https://acme.agents.platform.example",
  "sub": "agent/7f3d9as3",
  "nickname": "Database Migration helper",
  "roles": ["databases-team"],
  "aud": "https://as.saas.example",
  "exp": 1785271980,
  "iat": 1785271680,
  "jti": "7d0f5a2b-93c8-4f0e-9c33-1b6a0e6d5f10",
  "scope": "tickets:read comments:write"
}
```

(Gerçekte `typ` belgenin başlık kısmındadır, alanlar gövdededir; burada okunurluk için tek nesnede gösterildi.)

Alanların anlamı ve taslağın koyduğu kurallar:

| Alan | Ne anlatır | Taslağın kuralı |
|---|---|---|
| `typ` | Belgenin türü: bu bir WAG | Değer `oauth-wag+jwt` olmak zorunda; sağlayıcı bu türü başka hiçbir belge için kullanamaz. Başka türdeki bir JWT'yi WAG diye sunmak reddedilir |
| `iss` | Belgeyi kim imzaladı (sağlayıcının adresi) | `https` ile başlayan bir adres. Sunucu imzayı **yalnız** bu yayıncı için kayıtlı anahtarla doğrular, belgenin kendi içinde gösterdiği anahtarla asla |
| `sub` | Ajanın kimliği | Opak (anlam taşımayan), değişmez, aynı sağlayıcı içinde tek; **başka bir ajana asla yeniden verilmez.** Sunucu ajanı her zaman `iss` + `sub` ikilisiyle tanır, yalnız `sub` ile değil |
| `aud` | Belge hangi yetkilendirme sunucusu için | Tek bir değer: o sunucunun adresi |
| `exp`, `iat`, `jti` | Bitiş zamanı, üretim zamanı, belgenin tekil numarası | Zorunlu. Belge kısa ömürlü olmalı |
| `scope` | Sağlayıcının bu istek için önerdiği kapsam | İsteğe bağlı. Son kararı yetkilendirme sunucusu verir, daha azını verebilir |
| `nickname` | İnsanın okuyacağı bir takma ad | Yalnız gösterim için. **Hiçbir yetki kararında ya da kimlik olarak kullanılamaz** |

Örnekteki iki zaman damgası arasında 300 saniye var: belge beş dakika geçerli. Taslak ayrıca üç kural koyuyor:

- **Yenileme token'ı (refresh token) yok.** Yetkilendirme sunucusu bu yolla yenileme token'ı veremez. Erişim
  token'ı da belgeden belirgin biçimde uzun yaşamamalı. Süre bitince ajan, platformdan yeni bir belge ister.
- **Kitle daraltma.** Ajan, isteğinde hangi kaynağa erişeceğini `resource` parametresiyle söylemeli
  (taslakta "önerilir", MCP eklentisinde **zorunlu**). Sunucu da token'ın kitlesini o kaynakla sınırlar. Bu,
  [`mcp-adapter.md`](mcp-adapter.md) §5.1'deki "kitle bağlama" kuralının aynısıdır.
- **Ajan başına istemci kaydı yasak.** Yetkilendirme sunucusu, her ajanın kendini ayrıca bir OAuth istemcisi
  olarak kaydettirmesini isteyemez. Tasarımın bütün amacı bu kaydı kaldırmaktır.

`nickname` kuralı özellikle öğretici. Takma ad platformda serbestçe yazılır: tekil değildir, değişebilir, başka
bir ajanı ya da bir insanı taklit edebilir, benzer görünen karakterlerle bile (Latin "a" yerine Kiril "а"
gibi). Bu, STRIDE'ın ilk harfi olan **kimlik taklidi** (spoofing) tehdidinin ta kendisidir
([`tehdit-modelleme-stride.md`](tehdit-modelleme-stride.md) §3). Taslak bu yüzden takma adı yetki kararından ve
kimlik olarak kullanılmaktan kesin bir dille uzak tutuyor. Kimliği yalnız `iss` + `sub` taşır.

### 4. Yetkiyi kim verir? Platform "kim" der, sistem "ne" der
WAG'da iki karar iki ayrı yerde verilir. Platform yalnız **kim olduğunu** söyler: "bu, `agent/7f3d9as3`; şu
ekibin ajanı". **Ne yapabileceğine** her hedef sistem kendi kuralıyla karar verir. Taslağın örneği bunu iyi
gösteriyor:

- Platform, veritabanı ekibinin üyelerinin `"roles": ["databases-team"]` alanı taşıyan ajanlar yaratabileceği
  şekilde ayarlanmış.
- **Bilet takip sistemi** bu rolü ekibin kendisinden **daha az** yetkiye eşliyor: yalnız ekibin projelerinde
  bilet okumak ve yorum yazmak.
- **Log servisi** aynı rolü ekibin sahip olduğu yetkinin **tam karşılığına** eşliyor.
- Ekipten biri "Database Migration helper" adlı bir ajan yaratıyor. Ajan iki sisteme ilk kez geldiğinde, başka
  hiçbir kayıt yapılmadan, her sistemde orada eşlenmiş yetkiyle bir erişim token'ı alıyor. Ekipten başka biri
  "Latency optimizer" adlı ikinci bir ajan yaratınca o da aynı şekilde çalışıyor.

Bir uyarı daha: bir sağlayıcının belgeye koyduğu bir alan (örneğin `roles`) **yalnız o sağlayıcının
bağlamında** anlam taşır. Taslak, başka bir sağlayıcıdan gelen aynı adlı bir değerin aynı anlama geldiğini
varsaymayı yasaklıyor. İki ayrı platformun "admin" rolü aynı şey değildir.

Bu ayrım, programın güvenlik metinlerindeki ilkeyle örtüşüyor: **yetkiyi, kuralı gerçekten zorlayabilen katmana
koy** ([`ajan-calisma-zamani-kontrolleri.md`](ajan-calisma-zamani-kontrolleri.md) §3). Ajanın ne yapabileceğine
ajanın kendisi ya da onu üreten platform değil, korunan sistem karar verir.

```svg
<svg viewBox="0 0 660 300" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Aynı ajan, iki sistem, iki ayrı yetki. Platform yalnız kimliği ve rol alanını söyler: ajan 7f3d9as3, rol databases-team. Bilet takip sistemi bu rolü ekipten daha az yetkiye eşler: yalnız bilet okuma ve yorum yazma. Log servisi aynı rolü ekibin tam yetkisine eşler. Takma ad hiçbir yetki kararına girmez">
  <defs>
    <marker id="ak3-ok" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#186399"/></marker>
  </defs>
  <text x="330" y="24" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">Platform "kim" der, her sistem "ne" der</text>

  <rect x="20" y="70" width="200" height="150" rx="12" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.6"/>
  <text x="120" y="94" text-anchor="middle" font-size="12" font-weight="700" fill="#4F46E5" font-family="system-ui">WAG belgesi</text>
  <text x="36" y="120" font-size="10.5" fill="#1C3247" font-family="system-ui">iss: acme platformu</text>
  <text x="36" y="142" font-size="10.5" fill="#1C3247" font-family="system-ui">sub: agent/7f3d9as3</text>
  <text x="36" y="164" font-size="10.5" fill="#1C3247" font-family="system-ui">roles: databases-team</text>
  <text x="36" y="190" font-size="10" fill="#B3402F" font-family="system-ui">nickname: yalnız gösterim,</text>
  <text x="36" y="206" font-size="10" fill="#B3402F" font-family="system-ui">yetki kararına girmez</text>

  <line x1="220" y1="120" x2="306" y2="90" stroke="#186399" stroke-width="1.5" marker-end="url(#ak3-ok)"/>
  <line x1="220" y1="170" x2="306" y2="200" stroke="#186399" stroke-width="1.5" marker-end="url(#ak3-ok)"/>

  <rect x="310" y="48" width="330" height="90" rx="12" fill="#FDF3E7" stroke="#D9822B" stroke-width="1.5"/>
  <text x="326" y="72" font-size="12" font-weight="700" fill="#D9822B" font-family="system-ui">Bilet takip sistemi (kendi kuralı)</text>
  <text x="326" y="96" font-size="10.5" fill="#1C3247" font-family="system-ui">databases-team → ekipten DAHA AZ:</text>
  <text x="326" y="116" font-size="10.5" fill="#1C3247" font-family="system-ui">yalnız bilet oku + yorum yaz, ekibin projelerinde</text>

  <rect x="310" y="156" width="330" height="90" rx="12" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
  <text x="326" y="180" font-size="12" font-weight="700" fill="#25804C" font-family="system-ui">Log servisi (kendi kuralı)</text>
  <text x="326" y="204" font-size="10.5" fill="#1C3247" font-family="system-ui">databases-team → ekibin TAM yetkisi</text>
  <text x="326" y="224" font-size="10.5" fill="#1C3247" font-family="system-ui">ilk gelişte kabul, ek kayıt yok</text>

  <rect x="20" y="262" width="620" height="28" rx="8" fill="#EAF1F7" stroke="#186399" stroke-width="1.2"/>
  <text x="330" y="281" text-anchor="middle" font-size="11" font-weight="700" fill="#186399" font-family="system-ui">Rol adı yalnız onu basan sağlayıcıda anlam taşır; iki platformun "admin"i aynı şey değildir.</text>
</svg>
```

### 5. MCP'deki yeri
MCP'nin yetkilendirme eklentileri deposunda **deneysel** bir eklenti var: "Workload Identity Federation" (iş yükü
kimlik federasyonu). Eklenti, iş yükü kimliğinin sektörde bilinen bir kalıp olduğunu ve birçok farklı biçimde
uygulanabildiğini söylüyor; MCP istemcileri ile sunucuları arasında ortak bir yol olsun diye bu kalıbı WAG
üzerine kuruyor. Başka uygulamaları da dışlamıyor. Eklentiye göre:

- **MCP istemcisi** WAG'daki ajandır; kullanıcı adına değil, **kendi adına** çalışır.
- İstemci, istemci kaydı, `client_id` ya da uzun ömürlü bir kimlik bilgisi olmadan token alabilir.
- Token isteğinde `resource` parametresi **zorunludur** ve MCP sunucusunun kanonik adresini taşır. Verilen token'ın
  kitlesi o sunucuyla sınırlı olmak zorundadır.
- Yetkilendirme sunucusu bu yolu desteklediğini üst verisinde (metadata) ilan eder.
- **MCP sunucusuna yeni bir gereksinim eklenmez;** sunucu token'ı her zamanki gibi doğrular.
- İstemcinin WAG'ı nasıl elde ettiği kapsam dışıdır. Eklenti örnek olarak bir Kubernetes servis hesabı
  token'ını ya da SPIFFE kimliğini (iş yüklerine kimlik vermek için kullanılan açık bir standart) sayıyor.

Son madde, MCP sunucusu yazan biri için iyi bir haber: iş yükü kimliğini desteklemek için sunucunun kendisini
değiştirmen gerekmez; işin yükü yetkilendirme sunucusundadır.

### 6. Taslağın kendi saydığı riskler ve açık sorular
Taslak güvenlik bölümünde "farkında olduğumuz noktaları listeliyoruz, daha kapsamlı bir inceleme gelecek" diyor.
Saydıkları, bir tasarımı okurken sorman gereken soruların iyi bir örneği:

- **İlk gelişte kabul büyümeyi kontrolsüz bırakır.** Ajanlar ilk belgelerinde kabul edildiği için kabul edilen
  ajan sayısı platformda büyür, yetkilendirme sunucusunda kimse bir şey yapmaz. Her yeni ajan sunucuda bir kayıt
  oluşturur. Öneri: sağlayıcı başına yeni ajan sayısına tavan koymak.
- **Belge taşıyıcıdır (bearer).** Çalınan bir belgeyi çalan kullanabilir. Zararı kısa ömür, dar kitle ve (sunucu
  uyguluyorsa) `jti` ile tek kullanım sınırlar.
- **Yayıncıyı kontrol eden her şeyi kontrol eder.** Bir yayıncı adresini ya da onun altındaki alan adını
  (DNS) ele geçiren, ona güvenen bütün sunucuların neyi kabul edeceğini belirler.
- **Paylaşılan yayıncı, paylaşılan anahtar demektir.** Birden çok müşteri aynı yayıncı adresini kullanıyorsa
  onları ayıran alan, hepsi adına imza atan taraf kadar güvenilirdir. Ayırıcı alan belirtmeyen bir kayıt, o
  yayıncının altındaki herkese güvenir. Taslak bu yüzden her müşteri için ayrı yayıncı öneriyor.
- **Yanlış kurumun kaydı.** Bir yetkilendirme sunucusu birden çok kuruma hizmet veriyorsa, yanlış kurumun
  oluşturduğu bir kayıt başka bir kurumun ajanlarını oraya yönlendirebilir. Kaydı kimin yapabileceği kapsam
  dışı bırakılmış.
- **Hata mesajı bilgi sızdırır.** Hata cevapları, sunucunun hangi sağlayıcılara güvendiğini herhangi bir
  isteyene söyler.

Açık sorular bölümü üç başlık sayıyor: ajanın **sahipliği** (bir ajanın sahibi kim, sahibi giderse ne olur), belgenin
taşıyıcı olması yerine **elinde tutanı kanıtlaması** (proof of possession) gerekip gerekmediği ve aynı `jti`'nin
ikinci kez kullanılmasını reddetmenin **zorunlu** mu yoksa isteğe bağlı mı olacağı.

Bir de taslağın söylemediği ama okurken fark etmen gereken bir nokta var: duyuru, ortak anahtar olmadığı için
"erişimin diğer kurulumları etkilemeden kolayca geri alınabileceğini" söylüyor. Taslak ise ayrı bir geri alma
(revocation) mekanizması tanımlamıyor; elinde olanlar kısa ömür ve yenileme token'ının olmaması. Bundan çıkan
sonuç (taslağın değil bizim çıkarımımız): bir ajanın erişimi, platform ona yeni belge vermeyi kestiğinde ya da
hedef sistem kuralını değiştirdiğinde, elindeki token'ın kalan ömrü kadar sürer.

### 7. ⚠️ ZORUNLU ŞERH: "açık standart" ile "erken taslak" arasındaki fark
- **Duyuru ile taslak aynı şeyi söylemiyor.** Anthropic'in duyurusu WAG'a "güvenli ajan erişimi için açık bir
  standart" diyor. Taslağın okura notu ise şunu söylüyor: "Bu belge erken, keşif amaçlı, bireysel bir taslaktır;
  tartışma başlatmak için yayımlanmıştır. Bir çalışma grubu belgesi değildir, yayımlanmış ya da taahhüt edilmiş
  bir tasarımı anlatmaz ve editörlerin işverenlerinin tutumunu ya da yol haritasını temsil etmez. Her yönü
  değişebilir ya da geri çekilebilir." IETF'in kendi kuralı da taslakları kaynak olarak göstermeyi uygun
  bulmaz; olsa olsa "çalışma sürüyor" (work in progress) diye anılabilirler. Bu metin de WAG'ı öyle anıyor.
- **Ortak yazarlar rakip şirketlerden.** Taslağın beş yazarı Anthropic, OpenAI, Okta, Defakto Security ve Ping
  Identity'den. Bu, tek bir satıcının icadı olmadığını gösteren iyi bir işaret. Ama hâlâ bir standart olduğunu
  göstermez.
- **Ürün desteği beta.** Duyuruya göre Claude Tag'de açık beta, Claude Managed Agents'ta kapalı beta.
- **Müşteri ve ortak örnekleri satıcı beyanı.** Datadog, PostHog, CVS Health ve Okta'nın desteği duyuruda
  geçiyor; bağımsız olarak doğrulanmadı.
- **Güvenlik bölümü henüz tamamlanmamış.** Taslak bunu kendisi söylüyor (§6). Taşıyıcı belge ve tekrar kullanım
  soruları açık.

Bu metinden alınacak şey WAG'ın kendisi değil, şu düşünme biçimi: **"Bu ajan kimin adına çalışıyor? Karşı sistem
onu tek başına tanıyabiliyor mu? Erişimini ötekileri etkilemeden kesebilir miyim? Elindeki kimlik bilgisi ne
kadar süre geçerli?"** WAG standartlaşsa da başka bir yol öne çıksa da bu dört soru geçerli kalır.

### 8. Bu projedeki bağ
- **Ziyaretçinin kendi anahtarı WAG değildir.** SokratAI'da sohbeti ziyaretçi kendi OpenRouter anahtarıyla yapar
  (ADR-0017). Bu, "kendi anahtarını getir" (BYOK) modelidir: istek ziyaretçinin adına ve ziyaretçinin yetkisiyle
  gider. WAG'ın konusu bunun tersi: insanın olmadığı, ajanın kendi adına çalıştığı durum.
- **Kitle bağlama aynı fikir.** Bu deponun eski MCP sunucusu (ADR-0007, `mcp-http` profili; canlıda kapatıldı)
  token'daki `aud` değerinin kendi adresi olmasını şart koşuyordu ([`mcp-adapter.md`](mcp-adapter.md) §5.1, kural 1).
  WAG'daki `resource` parametresi ve kitlesi daraltılmış erişim token'ı aynı kuralın iş yükü tarafındaki
  karşılığıdır. Aynı bölümün dürüstçe yazdığı eksik (kapsam ayrımı yoktu, geçerli token sekiz aracın hepsini
  açıyordu) burada da ders: kimlik doğru olsa bile **ne yapabileceği** ayrıca daraltılmalı.
- **Kısa ömürlü jeton zaten programda.** [`ajan-calisma-zamani-kontrolleri.md`](ajan-calisma-zamani-kontrolleri.md)
  §3'teki issue'dan PR'a ajan, kısa ömürlü bir GitHub App jetonuyla çalışır. WAG, aynı "kısa ömür, dar yetki"
  fikrini tek bir sağlayıcıya bağlı olmadan genelleştirmeye çalışıyor.
- **Ölçek sorusu.** Sitenin kendi dış bağlantıları (örneğin "Hata bildir" için kullanılan e-posta hesabı,
  ADR-0023) uzun ömürlü tek bir sırla çalışır. Tek servis, tek amaç olduğu için bu bir sorun değil: WAG'ın
  çözdüğü sorun, **çok sayıda** ajanın aynı sırrı paylaşmasıdır. Bir kimlik çözümünü, çözdüğü ölçek olmadan
  kurmak gereksiz karmaşıklıktır.

---

## Öz-sınav (kendini test et)
1. Bir ajanın bir sisteme "kullanıcı adına" ve "kendi adına" bağlanması arasındaki fark nedir? Bildiğin OAuth
   akışı ikinci durumda neden işlemez?
2. Ekip ajanlarının ortak bir API anahtarını paylaşmasının üç sonucunu say.
3. WAG'da güven nerede kurulur: ajanla mı, platformla mı? Bunu üç zaman ölçeğiyle (bir kez, her ajan, her
   erişim) anlat.
4. "Yetkilendirme sunucusu daha önce hiç görmediği bir ajanı da kabul eder." Bu kural hangi sorunu çözer, hangi
   riski doğurur ve taslak bu riske ne öneriyor?
5. Ajanın kimliğini hangi alan ya da alanlar taşır? `sub` için taslak hangi kuralları koyuyor ve sunucu neden
   ajanı yalnız `sub` ile tanımamalı?
6. `nickname` alanı neden hiçbir yetki kararında kullanılamaz? Bu, STRIDE'ın hangi tehdidine karşılık gelir?
7. WAG'da yenileme token'ı yok. Bunun güvenlik açısından anlamı ne, ajan süre bitince ne yapar?
8. Taslağın rol örneğinde aynı `databases-team` rolü iki sistemde neden farklı yetkiye eşleniyor? Yetki kararını
   kim veriyor?
9. İki farklı platformun gönderdiği `roles: ["admin"]` değerini aynı sayabilir misin? Neden?
10. MCP'nin iş yükü kimliği eklentisi MCP sunucusuna hangi yeni gereksinimi ekliyor? `resource` parametresi
    burada neden zorunlu?
11. Duyuru WAG'a "açık standart" diyor. Taslağın kendi notu ne diyor? Bu farkı neden önemsemelisin?
12. SokratAI'da ziyaretçinin kendi OpenRouter anahtarıyla sohbet etmesi bir iş yükü kimliği örneği midir?

### Cevap anahtarı (önce kendin cevapla, sonra bak)
1. Kullanıcı adına bağlanırken arkada onay veren bir insan vardır ve ajan onun yetkisini kullanır. Kendi adına
   bağlanırken ajan bir ekip ya da kurum için çalışır, onay verecek bir insan yoktur. Kullanıcı onayına dayanan
   akış bu yüzden işlemez.
2. Karşı sistem hangi ajanın çağırdığını bilemez; yetki en çok isteyen ajana göre geniş açılır; tek bir ajanın
   erişimini kesmek için anahtarı değiştirmek gerekir, bu da hepsini etkiler.
3. Platformla. Bir kez: yönetici platformun kimlik sağlayıcısını yetkilendirme sunucusuna kaydeder. Her ajan:
   platform ajanı yaratır, kimseye bir şey gönderilmez. Her erişim: ajan imzalı belge alır, token adresine
   sunar, kısa ömürlü ve kitlesi dar bir erişim token'ı alır.
4. Ajan başına kayıt yükünü kaldırır. Riski, kabul edilen ajan sayısının yetkilendirme sunucusunda hiçbir işlem
   olmadan büyümesi ve her yeni ajanın orada kayıt oluşturmasıdır. Öneri: sağlayıcı başına yeni ajan sayısına
   tavan koymak.
5. `iss` + `sub` ikilisi. `sub` opak, değişmez, sağlayıcı içinde tektir ve başka ajana asla yeniden verilmez.
   Yalnız `sub` ile tanımak, iki farklı sağlayıcının aynı `sub` değerini karıştırmaya yol açar.
6. Takma ad serbest metindir: tekil değildir, değişebilir, benzer karakterlerle başka bir ajanı ya da insanı
   taklit edebilir. Bu, STRIDE'daki S, yani kimlik taklidi (spoofing).
7. Çalınan bir belgenin ya da token'ın değeri kısa ömürle sınırlı kalır; uzun süre geçerli bir anahtar ortada
   dolaşmaz. Süre bitince ajan platformdan yeni bir belge ister.
8. Çünkü yetki kararını platform değil, her hedef sistem kendi kuralıyla verir. Bilet sistemi rolü ekipten daha
   aza, log servisi ekibin tam yetkisine eşlemiş.
9. Hayır. Bir alan yalnız onu basan sağlayıcının bağlamında anlam taşır; taslak başka bir sağlayıcıdan gelen aynı
   adlı değeri aynı anlamda saymayı yasaklıyor.
10. Hiçbir yeni gereksinim eklemiyor; MCP sunucusu token'ı her zamanki gibi doğruluyor. `resource` zorunlu, çünkü
    token'ın kitlesi o MCP sunucusuyla sınırlanmalı; yoksa başka bir hizmet için alınan token bu sunucuyu da açar.
11. Taslak kendini erken, keşif amaçlı, bireysel bir taslak olarak tanımlıyor: çalışma grubu belgesi değil, her
    yönü değişebilir ya da geri çekilebilir. Satıcı duyurusunun dili, belgenin gerçek olgunluğunu olduğundan
    ileride gösterebilir. Karar verirken birincil kaynağa bakılır.
12. Hayır. Bu, kendi anahtarını getirme (BYOK) modelidir: istek ziyaretçinin adına ve yetkisiyle gider. İş yükü
    kimliği, ortada insan olmadan ajanın kendi adına çalıştığı durumdur.

## Kaynak ve lisans
- **P. Carleton (ed., Anthropic), N. Steele (OpenAI), A. Parecki (Okta), A. Schwenkschuster (Defakto Security),
  B. Campbell (Ping Identity), "Workload Authorization Grant"**, IETF Internet-Draft
  draft-carleton-workload-authz-grant-02, 2 Kasım 2026 (geçerlilik sonu 6 Mayıs 2027), **çalışma sürüyor (work in
  progress)**: https://datatracker.ietf.org/doc/draft-carleton-workload-authz-grant/
  © 2026 IETF Trust ve belge yazarları; IETF Trust yasal hükümlerine (BCP 78) tabidir. Alan tablosu ve rol örneği
  taslağın 4., 5., 6. bölümlerinden, riskler 9. ve 10. bölümlerden özetlendi.
- **P. Carleton (Anthropic), P. Kasselman (Defakto), "Workload Identity Federation"**, MCP yetkilendirme
  eklentileri deposunda deneysel belirtim:
  https://github.com/modelcontextprotocol/ext-auth/blob/main/specification/experimental/workload-identity-federation.mdx
- **Anthropic, "Workload Authorization Grant: an open standard for secure agent access"**, ürün duyurusu,
  8 Aralık 2026: https://claude.com/resources/articles/workload-authorization-grant
  *Şerh: satıcı duyurusu; "açık standart" ifadesi taslağın kendi tanımıyla örtüşmüyor (§7); müşteri ve ortak
  örnekleri satıcı beyanı.*
- **Bu metin hiçbir belgenin çevirisi değildir; kavramları kendi örneklerimizle anlatan özgün bir çalışma
  metnidir.** Bölüm düzeni, kapı kartı benzetmesi, üç diyagram, bu projeyle bağ ve öz-sınav bu programa aittir;
  belgelerden yalnız olgular (mekanizma, alan kuralları, riskler, tarihler) alınmış ve kaynağı belirtilmiştir.
  Taslağın atıf yaptığı RFC'ler (OAuth 2.0, JWT, kaynak göstergeleri) bu metin için ayrıca okunmadı.

### Bu programdaki ilgili kaynaklar
- [`llm-uygulama-guvenligi.md`](llm-uygulama-guvenligi.md) §7: OWASP ASI03 (kimlik ve yetkinin kötüye kullanımı);
  bu metin o satırdaki boşluğun bir kısmını kapatıyor.
- [`mcp-adapter.md`](mcp-adapter.md) §5.1: kullanıcı adına OAuth, kitle bağlama ve token aktarımı yasağı.
- [`tehdit-modelleme-stride.md`](tehdit-modelleme-stride.md): kimlik taklidi (S) ve şaşkın vekil (confused deputy).
- [`ajan-calisma-zamani-kontrolleri.md`](ajan-calisma-zamani-kontrolleri.md) §3: yetki merdiveni ve kısa ömürlü
  GitHub App jetonu.
- [`ajan-sandbox-izolasyonu.md`](ajan-sandbox-izolasyonu.md): ajanı yetkiyle sınırlamak, prompt'la değil.
