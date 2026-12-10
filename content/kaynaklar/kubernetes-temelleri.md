---
baslik: "Konteyner Orkestrasyonu ve Kubernetes Temelleri"
yazar: "AI Öğretmen ek okuma metni: teslimat ve işletim konusu"
tarih: "2026-12-03"
dil: "Türkçe kavram özeti (diyagramlı)"
etiketler: 8,11
kutuphane: teslimat-isletim
---

### Bu metin ne anlatıyor?
Bir Spring Boot uygulamasını Docker imajına koyup tek bir sunucuda çalıştırmak kolaydır. Zorluk, aynı
uygulamadan birkaç kopya çalıştırman gerektiğinde başlar: kopyalardan biri çökünce kim yenisini açacak, yeni
sürüm çıkarken trafik nereye gidecek, gece çalışan bir iş üç kopyada üç kez mi çalışacak, veritabanı kaç
bağlantıya dayanacak? Bu soruları otomatik cevaplayan sisteme **konteyner orkestrasyonu** (container
orchestration) denir; bugün en yaygın örneği **Kubernetes**'tir.

Metin önce Kubernetes'in temel fikrini (istenen durum ve uzlaştırma döngüsü) ve temel nesnelerini anlatıyor.
Sonra Java geliştiricisinin canlıda en çok canını yakan konulara iniyor: bellek sınırı ve `OOMKilled`,
yoklamaların pratikteki ayarı, zarif kapanma, birden çok kopyada zamanlanmış iş, şema değişikliğinin sırası ve
bağlantı havuzu bütçesi. Son bölüm SokratAI'ın bugün Kubernetes kullanmadığını, neden tek kopya çalıştığını
ve iki kopyaya çıksa nelerin bozulacağını gösteriyor.

## Neden bu özet
[`teslimat-hatti-gozlemlenebilirlik.md`](teslimat-hatti-gozlemlenebilirlik.md) sağlık yoklamalarını (probe)
ve yayın stratejilerini (kademeli güncelleme, mavi-yeşil, kanarya) kavram düzeyinde anlattı ve "ayrı bir
Kubernetes metni sonra gelecek" dedi. Bu metin o sözü tutuyor. Orada anlatılanı tekrar etmiyoruz: üç yoklama
türünün tanımı, canlılık yoklamasının neden veritabanına bağlanmaması gerektiği ve yayın stratejilerinin
karşılaştırması o metinde. Burada aynı konuların **ayarlarına** ve tuzaklarına iniyoruz.

Bulutun kendisi (IaaS, PaaS, paylaşılan sorumluluk) [`cloud-saglayici-turu.md`](cloud-saglayici-turu.md)'de;
replikasyon ve transaction (işlem bütünlüğü) gibi veri tarafı [`hafta11-ddia-veri-yogun.md`](hafta11-ddia-veri-yogun.md)'de;
en az bir kez teslim ve idempotent iş (aynı işi iki kez yapmanın zarar vermemesi)
[`veri-tutarliligi-idempotency.md`](veri-tutarliligi-idempotency.md)'de. API'nin geriye uyumluluğu
[`api-sozlesme-once.md`](api-sozlesme-once.md)'de; burada şemanın geriye uyumluluğunu konuşacağız.

> **Tek cümle:** Kubernetes sana "3 kopya çalışsın" deme imkânı verir ve bunu sürekli gerçekleştirmeye
> çalışır; ama kopyaların aynı anda çalışabileceği bir uygulama yazmak hâlâ senin işindir.

## Türkçe çalışma metni

### 1. Neden orkestrasyon: istenen durum ve uzlaştırma döngüsü
**Sorun.** Tek sunucuda `docker run` ile çalışan bir uygulama düşünelim. Süreç bellek yetmediği için
çökerse biri onu yeniden başlatmalı. Sunucunun diski arızalanırsa uygulama başka bir makinede açılmalı. Trafik
artarsa iki kopya daha eklenmeli ve yük dağıtıcı bu yeni kopyaları tanımalı. Yeni sürüm çıkarken eski kopyalar
sırayla kapanmalı. Bunları elle ya da betikle yapmak, kopya ve sunucu sayısı arttıkça yönetilemez hâle gelir.

**Nasıl çalışır.** Kubernetes'te ne yapılacağını adım adım söylemezsin; **ne istediğini** yazarsın: "bu
imajdan 3 kopya çalışsın, her biri en az 512 MB bellek alsın." Bu tanıma **istenen durum** (desired state)
denir. Kümedeki **denetleyiciler** (controller) sürekli dönen bir döngü çalıştırır: gerçek durumu gözler,
istenen durumla karşılaştırır, aradaki farkı kapatmak için bir adım atar. Kubernetes belgesi bu döngüyü bir
termostata benzetir. Kopyalardan biri ölürse denetleyici "2 var, 3 istenmiş" görür ve yenisini açar. Bu
davranışa **kendi kendini onarma** (self-healing) denir.

**Gündelik örnek.** Termostatı 22 dereceye ayarlarsın; kaloriferi ne zaman açacağını söylemezsin. Termostat
ölçer, düşükse ısıtır. Pencereyi açıp odayı soğutsan da yeniden 22'ye çekmeye çalışır.

**İngilizce adı.** Bu döngüye **uzlaştırma döngüsü** (reconciliation loop ya da control loop) denir. Bu döngünün önemli
bir sonucu var: Kubernetes'e verdiğin her şey bir **hedef**tir, anlık bir komut değildir. `kubectl apply` "tamam"
dediğinde kopyalar henüz çalışmıyor olabilir; yalnız istek kaydedilmiştir. Bu yüzden dağıtım betiklerinde
"uygulandı" ile "hazır" ayrı adımlardır (`kubectl rollout status`). İstenen durum, kümenin merkezindeki **API
sunucusunda** saklanır; API sunucusu da veriyi **etcd** adlı dağıtık anahtar-değer deposuna yazar.

### 2. Temel nesneler: Pod, ReplicaSet, Deployment
**Pod.** Kubernetes konteyneri tek başına çalıştırmaz; onu bir **Pod**'un içine koyar. Pod, aynı ağ adresini ve
depolama alanını paylaşan bir ya da birkaç konteynerden oluşan, Kubernetes'in yönettiği en küçük birimdir.
Çoğu Java uygulamasında bir Pod içinde tek konteyner olur. Pod'lar geçicidir: ölen Pod onarılmaz, yerine yeni
bir Pod (yeni ad, yeni IP adresiyle) açılır. Bu yüzden bir Pod'un IP adresini hiçbir yere yazmazsın.

**ReplicaSet.** Belirli sayıda aynı Pod'un çalışır durumda kalmasını sağlayan denetleyicidir. "Bu etiketi
taşıyan 3 Pod olsun" der; 2 görürse bir tane açar, 4 görürse birini siler.

**Deployment.** ReplicaSet'in üstünde duran ve sürüm değişikliğini yöneten nesnedir. İmajı `v1`'den `v2`'ye
değiştirdiğinde Deployment `v2` için yeni bir ReplicaSet açar, yenisini adım adım büyütürken eskisini adım
adım küçültür. Eski ReplicaSet sıfır kopyayla saklanır; geri alma (rollback) ona geri dönmektir. Kubernetes
belgesi ReplicaSet'i doğrudan kullanmak yerine Deployment kullanmayı önerir. Durum tutmayan (stateless) bir
Spring Boot servisi için doğru nesne Deployment'tır. Veritabanı gibi her kopyanın kalıcı kimliği ve diski olan
uygulamalar için **StatefulSet** vardır. Java'ya benzetirsek: Deployment bir **sınıf tanımı**, Pod onun bir
**örneği**dir (instance); örnekler gelir gider, tanım kalır.

### 3. Trafik: Service, Ingress ve Gateway API
**Sorun.** Pod'lar ölüp yeniden doğdukça IP adresleri değişir. Uygulamayı çağıran istemci hangi adrese
gidecek?

**Service.** Bir grup Pod'un önünde duran **sabit bir ad ve sanal adres**tir. Service, etiket seçicisiyle
(`app: ai-ogretmen` gibi) hangi Pod'lara trafik göndereceğini bulur ve isteği aralarında dağıtır. Kritik
ayrıntı: Service yalnız **hazırlık yoklamasını** (readiness probe) geçen Pod'ları uç nokta listesine
(EndpointSlice) koyar. Açılmakta ya da kapanmakta olan Pod listede "hazır değil" diye işaretlenir ve trafik
almaz. Küme içindeki başka bir servis seni `http://ai-ogretmen:8090` gibi bir adla çağırır; ad küme içi DNS ile çözülür.

**Ingress.** Kümenin dışından, tipik olarak HTTP ve HTTPS ile gelen trafiği alan adına ve yola göre doğru
Service'e yönlendiren kurallar bütünüdür. Ingress nesnesi tek başına bir şey yapmaz; kuralları uygulayan bir
**Ingress denetleyicisi** (Ingress controller) kurman gerekir. Traefik, NGINX tabanlı denetleyiciler ve bulut
sağlayıcılarının yük dengeleyicileri bu rolü oynar. Topluluğun ingress-nginx projesinin bakımı Mart 2026'da
sona erdi (Kubernetes blogu, 11 Kasım 2025); yeni kurulumda başka bir denetleyici ya da Gateway API seç. TLS
şifrelemesi de genellikle bu katmanda sonlandırılır (sertifika burada durur).

**Gateway API.** Kubernetes belgesi Ingress API'sinin dondurulduğunu yazar: kaldırılmayacak ama yeni özellik
almayacak; yeni işler için **Gateway API** önerilir. Gateway API işi rollere böler: altyapı ekibi
`GatewayClass` ve `Gateway` nesneleriyle "kapıyı" kurar, uygulama ekibi `HTTPRoute` ile kendi yollarını
tanımlar. Var olan Ingress tanımları çalışmaya devam eder.

## Diyagram 1: İstenen durum, nesneler ve trafik
Üstte istenen durumun yolu: sen YAML yazarsın, API sunucusu saklar, Deployment bir ReplicaSet açar, ReplicaSet
de Pod'ları açar. Ortada denetleyici döngüsü çöken Pod'un yerine yenisini açar. Altta trafiğin yolu: istemci,
Ingress ya da Gateway, Service ve yalnız hazır Pod'lar.

```svg
<svg viewBox="0 0 640 372" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Kubernetes nesneleri: geliştirici istenen durumu YAML ile API sunucusuna verir, Deployment bir ReplicaSet, ReplicaSet üç Pod oluşturur; denetleyici döngüsü çöken Pod'un yerine yenisini açar; trafik istemciden Ingress ya da Gateway ve Service üzerinden yalnız hazır Pod'lara gider">
  <defs>
    <marker id="k8-d1-ok" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#5D7789"/></marker>
    <marker id="k8-d1-yesil" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#25804C"/></marker>
  </defs>
  <text x="320" y="24" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">İstenen durumdan çalışan Pod'a, istemciden Pod'a</text>
  <text x="320" y="44" text-anchor="middle" font-size="12" fill="#5D7789" font-family="system-ui">Sen hedefi yazarsın; denetleyiciler gerçeği hedefe yaklaştırır</text>
  <rect x="16" y="62" width="134" height="48" rx="9" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
  <text x="83" y="82" text-anchor="middle" font-size="11" font-weight="700" fill="#186399" font-family="system-ui">Sen: YAML</text>
  <text x="83" y="99" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">kubectl apply</text>
  <rect x="172" y="62" width="134" height="48" rx="9" fill="#FFFFFF" stroke="#1C3247" stroke-width="1.5"/>
  <text x="239" y="82" text-anchor="middle" font-size="11" font-weight="700" fill="#1C3247" font-family="system-ui">API sunucusu</text>
  <text x="239" y="99" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">istenen durum etcd'de</text>
  <rect x="328" y="62" width="134" height="48" rx="9" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
  <text x="395" y="82" text-anchor="middle" font-size="11" font-weight="700" fill="#186399" font-family="system-ui">Deployment</text>
  <text x="395" y="99" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">replicas: 3 · imaj v2</text>
  <rect x="484" y="62" width="140" height="48" rx="9" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
  <text x="554" y="82" text-anchor="middle" font-size="11" font-weight="700" fill="#186399" font-family="system-ui">ReplicaSet (v2)</text>
  <text x="554" y="99" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">3 Pod olsun</text>
  <line x1="150" y1="86" x2="168" y2="86" stroke="#5D7789" stroke-width="1.8" marker-end="url(#k8-d1-ok)"/>
  <line x1="306" y1="86" x2="324" y2="86" stroke="#5D7789" stroke-width="1.8" marker-end="url(#k8-d1-ok)"/>
  <line x1="462" y1="86" x2="480" y2="86" stroke="#5D7789" stroke-width="1.8" marker-end="url(#k8-d1-ok)"/>
  <rect x="300" y="152" width="104" height="44" rx="8" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
  <text x="352" y="171" text-anchor="middle" font-size="10.5" font-weight="700" fill="#25804C" font-family="system-ui">Pod a</text>
  <text x="352" y="187" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">hazır</text>
  <rect x="412" y="152" width="104" height="44" rx="8" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
  <text x="464" y="171" text-anchor="middle" font-size="10.5" font-weight="700" fill="#25804C" font-family="system-ui">Pod b</text>
  <text x="464" y="187" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">hazır</text>
  <rect x="524" y="152" width="100" height="44" rx="8" fill="#FBEAE7" stroke="#BE4433" stroke-width="1.5"/>
  <text x="574" y="171" text-anchor="middle" font-size="10.5" font-weight="700" fill="#BE4433" font-family="system-ui">Pod c</text>
  <text x="574" y="187" text-anchor="middle" font-size="9.5" fill="#BE4433" font-family="system-ui">çöktü → yenisi</text>
  <line x1="530" y1="110" x2="360" y2="148" stroke="#5D7789" stroke-width="1.4" marker-end="url(#k8-d1-ok)"/>
  <line x1="548" y1="110" x2="468" y2="148" stroke="#5D7789" stroke-width="1.4" marker-end="url(#k8-d1-ok)"/>
  <line x1="566" y1="110" x2="572" y2="148" stroke="#5D7789" stroke-width="1.4" marker-end="url(#k8-d1-ok)"/>
  <rect x="16" y="130" width="262" height="96" rx="10" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.5"/>
  <text x="147" y="150" text-anchor="middle" font-size="11.5" font-weight="700" fill="#C77A17" font-family="system-ui">Uzlaştırma döngüsü</text>
  <text x="30" y="170" font-size="10" fill="#1C3247" font-family="system-ui">1. Gerçek durumu gözle: 2 Pod hazır</text>
  <text x="30" y="188" font-size="10" fill="#1C3247" font-family="system-ui">2. İstenenle karşılaştır: 3 isteniyor</text>
  <text x="30" y="206" font-size="10" fill="#1C3247" font-family="system-ui">3. Farkı kapat: yeni Pod aç, tekrar gözle</text>
  <line x1="16" y1="250" x2="624" y2="250" stroke="#5D7789" stroke-width="1" stroke-dasharray="4 4"/>
  <text x="16" y="272" font-size="11.5" font-weight="700" fill="#1C3247" font-family="system-ui">Trafiğin yolu</text>
  <rect x="16" y="284" width="96" height="44" rx="8" fill="#FFFFFF" stroke="#1C3247" stroke-width="1.5"/>
  <text x="64" y="310" text-anchor="middle" font-size="10.5" font-weight="700" fill="#1C3247" font-family="system-ui">İstemci</text>
  <rect x="130" y="284" width="150" height="44" rx="8" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.5"/>
  <text x="205" y="303" text-anchor="middle" font-size="10.5" font-weight="700" fill="#4F46E5" font-family="system-ui">Ingress / Gateway</text>
  <text x="205" y="319" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">alan adı · TLS · yol</text>
  <rect x="300" y="284" width="150" height="44" rx="8" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.5"/>
  <text x="375" y="303" text-anchor="middle" font-size="10.5" font-weight="700" fill="#4F46E5" font-family="system-ui">Service</text>
  <text x="375" y="319" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">sabit ad · yükü dağıtır</text>
  <line x1="112" y1="306" x2="126" y2="306" stroke="#5D7789" stroke-width="1.8" marker-end="url(#k8-d1-ok)"/>
  <line x1="280" y1="306" x2="296" y2="306" stroke="#5D7789" stroke-width="1.8" marker-end="url(#k8-d1-ok)"/>
  <line x1="360" y1="284" x2="352" y2="200" stroke="#25804C" stroke-width="1.8" marker-end="url(#k8-d1-yesil)"/>
  <line x1="400" y1="284" x2="458" y2="200" stroke="#25804C" stroke-width="1.8" marker-end="url(#k8-d1-yesil)"/>
  <text x="468" y="300" font-size="10" fill="#BE4433" font-family="system-ui">Pod c listede yok:</text>
  <text x="468" y="316" font-size="10" fill="#BE4433" font-family="system-ui">hazır olmayana trafik yok</text>
  <text x="320" y="356" text-anchor="middle" font-size="10.5" fill="#1C3247" font-family="system-ui">Service yalnız hazırlık yoklamasını geçen Pod'ları uç nokta listesine koyar.</text>
</svg>
```

### 4. Yapılandırma: ConfigMap ve Secret
**Sorun.** Aynı imaj hem hazırlık ortamında hem canlıda çalışmalı; aradaki fark (veritabanı adresi, özellik
bayrakları, parolalar) imaja gömülmemeli.

**ConfigMap.** Gizli olmayan yapılandırmayı anahtar-değer çiftleri olarak tutar. Pod onu iki yolla alır:
**ortam değişkeni** olarak ya da bir dizine **dosya** olarak bağlanmış (mount) biçimde. Spring Boot ikisini de
okur (`SPRING_DATASOURCE_URL` doğrudan özelliğe dönüşür). Ortam değişkeni konteyner açılırken bir kez okunur.
ConfigMap değişince çalışan Pod yeni değeri görmez; Kubernetes onu kendiliğinden yeniden başlatmaz, Pod'u sen
yeniden başlatırsın (`kubectl rollout restart`). Dosya olarak bağlanan ConfigMap belgeye göre bir süre sonra kendiliğinden
güncellenir (`subPath` ile bağlananlar hariç), ama uygulamanın dosyayı yeniden okuması ayrı bir iştir.

**Secret.** Parola, token, anahtar gibi gizli değerler içindir. İlk öğrenilmesi gereken şey bir yanılgının
düzeltilmesidir: **Secret'taki değerler base64 ile kodlanır, şifrelenmez.** base64, ikili veriyi metin olarak
taşımaya yarayan bir kodlamadır; `echo c2lmcmU= | base64 -d` komutu herkese değeri geri verir. Kubernetes
belgesi açıkça uyarır: Secret'lar varsayılan olarak API sunucusunun veri deposunda (etcd) **şifrelenmeden**
saklanır. API'de okuma yetkisi olan ya da etcd'ye erişebilen herkes değeri görür. Bir isim alanında
(namespace) Pod oluşturabilen kişi de o isim alanındaki Secret'ı bir Pod'a bağlayıp okuyabilir.

Belgenin önerdiği önlemler: etcd için **durağan veri şifrelemesi** (encryption at rest) açmak, Secret'lara
erişimi rol tabanlı yetkiyle (RBAC) en aza indirmek, mümkünse harici bir sır deposu kullanmak. Ayrıca Secret'ı
YAML dosyası olarak Git'e koymak, base64 "şifre gibi göründüğü" için sık yapılan bir hatadır. Bu depoda sır
taraması push'tan önce çalışır; base64'lü bir parola da sızıntıdır.

### 5. Kaynak istekleri, sınırlar ve OOMKilled
**Sorun.** Bir düğümde (node: Pod'ların çalıştığı makine) birçok Pod yan yana çalışır. Biri bütün belleği
yerse ötekiler ölür; zamanlayıcı da hangi Pod'un hangi düğüme sığacağını bilmek ister.

**Nasıl çalışır.** Her konteyner için iki sayı yazarsın:

- **İstek (request):** "En az bu kadar ayır." Zamanlayıcı (scheduler) Pod'u yalnız isteklerini karşılayabilen
  bir düğüme yerleştirir. İstek, bir garanti ve bir yer ayırmadır.
- **Sınır (limit):** "En fazla bu kadar." İşlemci (CPU) sınırını aşmaya çalışan konteyner **yavaşlatılır**
  (throttling); öldürülmez. Bellek sınırını aşan konteyneri ise çekirdek (kernel) **öldürür**. `kubectl describe
  pod` çıktısında son durum `OOMKilled`, çıkış kodu genellikle 137 görünür.

**Java'ya özgü tuzak.** JVM'in kullandığı bellek yalnız yığın (heap) değildir: metaspace, iş parçacığı
yığınları (thread stack), doğrudan tamponlar (direct buffer), JIT derleyicisinin kod önbelleği de bellektir.
Konteyner bellek sınırı 1 GB iken yığını da 1 GB'a ayarlarsan, yığın dolmadan önce toplam kullanım sınırı aşar
ve çekirdek süreci uyarısız öldürür. Güncel JVM'ler konteyner sınırını görür; yığını sınırın bir yüzdesi olarak
vermek (`-XX:MaxRAMPercentage`) yaygın çözümdür. İki farklı ölümü ayırt et:

| Belirti | Kim öldürdü | Nerede görürsün |
|---|---|---|
| `java.lang.OutOfMemoryError: Java heap space` | JVM'in kendisi (yığın doldu) | Uygulama günlüğü |
| `OOMKilled`, çıkış kodu 137 | Çekirdek (konteynerin toplam belleği sınırı aştı) | Pod durumu; günlükte iz kalmayabilir |

**İşlemci sınırı ve yavaş açılış.** Spring Boot açılışta işlemciyi yoğun kullanır (sınıf yükleme, bean
oluşturma, JIT). Düşük bir CPU sınırı açılışı birkaç kat uzatabilir; açılış da yoklama sürelerini aşarsa
konteyner daha açılmadan yeniden başlatılır. Bu yüzden bazı ekipler CPU için yalnız istek yazar, bellek için
sınır koyar; doğru seçim kümenin politikasına bağlıdır.

**Yatay otomatik ölçekleme (HorizontalPodAutoscaler, HPA).** HPA, ölçümlere (çoğunlukla işlemci kullanımına)
bakıp kopya sayısını otomatik değiştirir. Belgeye göre kullanım oranı konteynerin **isteğine** göre hesaplanır;
istek yazılmamışsa HPA oranı hesaplayamaz. HPA kopya sayısını artırdığında veritabanı bağlantısı ve zamanlanmış
iş sorunları da büyür (§9 ve §11).

**SokratAI'da durum.** `Dockerfile` JVM'e `-XX:MaxRAMPercentage=75 -XX:+ExitOnOutOfMemoryError` verir.
`docs/kurulum-site.md` §10.4 Dokploy'daki bellek sınırını 768 MB ile 1 GB arası önerir. Yığın sınırın yüzde
75'i olur, geri kalan çeyrek yığın dışı bellek içindir. İkinci bayrak, yığın dolduğunda JVM'in yarı bozuk
çalışmaya devam etmek yerine kapanmasını sağlar; platform da onu yeniden başlatır.

### 6. Yoklamalar pratikte: varsayılanlar seni yanıltır
Yoklamaların ne işe yaradığını teslimat metni anlattı. Burada canlıda sık yaşanan ayar hatalarına bakıyoruz.

**1) Varsayılan zaman aşımı 1 saniyedir.** Kubernetes'te bir HTTP yoklamasının `timeoutSeconds` değeri
varsayılan olarak 1, `periodSeconds` 10, `failureThreshold` 3'tür. SokratAI'ın `/api/saglik` ucu veritabanı
tamamen düşükken yaklaşık 7 saniyede 503 döner (havuz bekleme süresi 5 sn + sorgu zaman aşımı 2 sn). Bu uç
varsayılan ayarlarla hazırlık yoklaması olarak kullanılsaydı, veritabanı yavaşladığı anda bile yoklama "zaman aşımı"
diye başarısız sayılırdı. Kural: yoklamanın zaman aşımı, ucun en kötü durumdaki cevap süresinden uzun olmalı.

**2) Yavaş açılışı `initialDelaySeconds` ile değil, başlangıç yoklamasıyla çöz.** Sabit bir bekleme, uygulama
hızlı açıldığında boşa zaman harcatır, yavaş açıldığında yetmez. Başlangıç yoklaması (startup probe) ise
`failureThreshold × periodSeconds` kadar bir üst süre tanır ve başarılı olduğu an diğer yoklamaları başlatır.

**3) Hazırlık yoklaması geçici sorunlar içindir.** Pod'un trafiği geçici olarak reddetmesi gereken durumları
bildirir: açılış sürüyor, önbellek ısınıyor, uygulama kapanıyor. Paylaşılan bir bağımlılığı (veritabanı)
hazırlığa koymanın bedeli, o bağımlılık düşünce bütün Pod'ların aynı anda trafikten çekilmesidir; bu ödünleşim
(trade-off) teslimat metninin §8'inde tartışıldı.

**4) Yoklama ucu ucuz olmalı.** Ağır sorgu çalıştırmamalı, çerez yazmamalı, hız sınırı (rate limit) sayacını
tüketmemelidir. SokratAI'ın iki sağlık ucu (`/api/saglik/canli` ve `/api/saglik`) bu kurallara uyar. Spring Boot Actuator hazır uçlar sunar
(`/actuator/health/liveness`, `/actuator/health/readiness`); ADR-0018 onu tek bir `SELECT 1` için gereksiz
bir bağımlılık sayıp kendi `SaglikController`'ını seçti.

### 7. Kademeli güncellemenin ayarları ve PodDisruptionBudget
**maxSurge ve maxUnavailable.** Deployment'ın varsayılan stratejisi kademeli güncellemedir (rolling update).
İki ayar güncellemenin hızını ve güvenliğini belirler:

- `maxSurge`: güncelleme sırasında istenen kopya sayısının **en fazla kaç fazlası** çalışabilir.
- `maxUnavailable`: güncelleme sırasında istenen sayının **en fazla kaç eksiği** hazır olmayabilir.

İkisi de sayı ya da yüzde olabilir, varsayılanları yüzde 25'tir. Belgeye göre yüzde, `maxSurge` için yukarı,
`maxUnavailable` için aşağı yuvarlanır; ikisi birden sıfır olamaz. 4 kopyalı bir Deployment varsayılanlarla en
fazla 5 Pod'a çıkar ve en az 3 hazır Pod'u korur. Az kopyalı servislerde sık kullanılan güvenli ayar
`maxUnavailable: 0`, `maxSurge: 1`'dir: önce yeni Pod açılır, hazır olunca eskisi kapanır. Bedeli, kısa süre
için bir Pod'luk fazla kaynak ve **bir Pod'luk fazla veritabanı bağlantısıdır** (§11).

```yaml
# Varsayımsal Deployment parçası (bu depoda Kubernetes yok)
spec:
  replicas: 2
  revisionHistoryLimit: 10
  strategy:
    type: RollingUpdate
    rollingUpdate:
      maxSurge: 1
      maxUnavailable: 0
  template:
    spec:
      terminationGracePeriodSeconds: 45
      containers:
        - name: uygulama
          image: kayit-defteri.ornek/ai-ogretmen@sha256:...   # etiket değil digest
          resources:
            requests: { cpu: "500m", memory: "768Mi" }
            limits:   { memory: "1Gi" }
          lifecycle:
            preStop:
              sleep: { seconds: 5 }    # §8: uç nokta listesinden çıkmaya zaman tanı
```

**Takılan güncelleme ve geri alma.** Yeni Pod'lar hazırlık yoklamasını hiç geçemezse güncelleme ilerlemez;
`maxUnavailable: 0` sayesinde eski Pod'lar trafiği taşımaya devam eder. Deployment, `progressDeadlineSeconds`
(varsayılan 600 saniye) içinde ilerleme olmazsa durumunu "ilerlemiyor" diye işaretler. Ama Kubernetes
**kendiliğinden geri almaz**; geri almayı sen ya da dağıtım aracın başlatır: `kubectl rollout undo
deployment/ai-ogretmen`. Geri alınan şey Pod şablonudur, veritabanı değildir (§10).

**PodDisruptionBudget (PDB).** Düğümler de bakıma girer: işletim sistemi güncellenir, küme küçültülür. Bu
**gönüllü kesintilerde** (voluntary disruption) bir düğümdeki Pod'lar tahliye edilir. PDB, "bu uygulamadan aynı
anda en fazla şu kadarı gönüllü kesintiyle düşebilir" (`maxUnavailable`) ya da "en az şu kadarı ayakta
kalmalı" (`minAvailable`) kuralını koyar. Belgedeki üç sınır önemli:

1. PDB yalnız **tahliye API'sini** (Eviction API) kullanan işlemleri sınırlar. Deployment'ı ya da Pod'u
   doğrudan silmek PDB'yi atlar.
2. Donanım arızası gibi **gönüllü olmayan kesintileri** PDB önleyemez; bunlar yalnız bütçeden düşülür.
3. Deployment'ın kendi kademeli güncellemesi PDB ile sınırlanmaz; onu `maxUnavailable` ve `maxSurge` yönetir.

Tek kopyalı bir uygulamaya `minAvailable: 1` yazarsan düğüm tahliyesi, sen PDB'yi değiştirene ya da Pod'u elle
silene kadar ilerlemez. PDB'nin anlamlı
olması için en az iki kopya gerekir.

### 8. Zarif kapanma: SIGTERM, preStop ve Spring Boot
**Sorun.** Kademeli güncellemenin, ölçek küçültmenin ve düğüm bakımının üçü de Pod kapatır. Kapanan Pod'da o anda
süren istekler varsa ve süreç aniden öldürülürse kullanıcı hata görür. Daha sinsi bir sorun da var: Pod
kapanırken bir süre daha ona yeni istek gelebilir.

**Kubernetes'te kapanma sırası.** Pod silinmek üzere işaretlenince iki şey **paralel** başlar:

- Pod, Service'lerin uç nokta listelerinden çıkarılır. Bu değişikliğin bütün düğümlere ve yük dengeleyicilere
  yayılması biraz zaman alır; o arada bazı istekler hâlâ kapanan Pod'a gelir.
- Kubelet (düğümdeki Kubernetes bileşeni) konteyneri durdurmaya başlar. Tanımlıysa önce **preStop kancası**
  çalışır. Belgeye göre kanca bitmeden TERM sinyali (SIGTERM) gönderilmez. Sonra konteynere SIGTERM gider.
  `terminationGracePeriodSeconds` (varsayılan 30 saniye) dolduğunda süreç hâlâ yaşıyorsa SIGKILL ile öldürülür.
  Bu süre preStop kancasını **da kapsar**: kanca 25 saniye sürerse uygulamaya yalnız 5 saniye kalır.

**preStop neden sık "uyku" olur?** Çünkü uç nokta listesinin güncellenmesi ile SIGTERM yarışır. Uygulama SIGTERM
alır almaz yeni bağlantı kabul etmeyi bırakırsa, listesi henüz güncellenmemiş yük dengeleyiciden gelen
istekler reddedilir. preStop'ta birkaç saniye beklemek, trafiğin önce başka Pod'lara kaymasına zaman tanır.
Bunun için Kubernetes'te 1.30'dan beri varsayılan olarak açık olan (1.34'te kararlı sürüme geçen) bir `sleep`
eylemi var (yukarıdaki YAML). Daha eski sürümlerde imajdaki `sleep` komutu `exec` ile çalıştırılırdı.

**Spring Boot tarafı.** SIGTERM'i alan JVM kapanma kancalarını çalıştırır; Spring uygulama bağlamını kapatır.
Spring Boot belgesine göre zarif kapanma (graceful shutdown) gömülü Tomcat, Jetty ve Reactor Netty için
**varsayılan olarak açıktır**. Açıkken sunucu ağ katmanında yeni istek almayı bırakır, süren isteklerin bitmesini
bekler. Bekleme üst sınırı `spring.lifecycle.timeout-per-shutdown-phase` ile ayarlanır (varsayılanı 30
saniye). Kapatmak için `server.shutdown=immediate` yazılır. Eski Spring Boot sürümlerinde varsayılan anında
kapanmaydı ve `server.shutdown=graceful` açıkça yazılırdı; sürümüne bak.

**Gündelik örnek.** Kapanış saatindeki bir dükkân: kapıya "kapalı" levhası asılır (uç nokta listesinden çık),
kapıdan girmekte olan son müşteriye birkaç saniye tanınır (preStop), içeridekilerin alışverişi beklenir (zarif
kapanma), ışıklar en geç belli bir saatte söner (SIGKILL).

**Süreleri sırala.** Üç süre şu sırada olmalı:

> preStop süresi + Spring'in kapanma bekleme süresi < `terminationGracePeriodSeconds`

Yukarıdaki YAML'da 5 + 30 = 35 < 45. Akış (streaming) yapan uzun istekler (örneğin bir LLM cevabını parça
parça gönderen sohbet ucu) bu bütçeyi zorlar; ya bütçe büyür ya da istemci yarıda kalan akışı yeniden
başlatabilmelidir.

**Bir PID 1 ayrıntısı.** SIGTERM konteynerin ilk sürecine (PID 1) gider. `ENTRYPOINT` kabuk biçiminde
yazılırsa (`ENTRYPOINT java -jar ...`) PID 1 kabuk olur ve sinyal Java'ya ulaşmayabilir; o zaman zarif kapanma
hiç çalışmaz ve süre dolunca SIGKILL gelir. Dizi (exec) biçimi (`ENTRYPOINT ["java", "-jar", ...]`) Java'yı PID
1 yapar. SokratAI'ın `Dockerfile`'ı dizi biçimini kullanır.

## Diyagram 2: Bir Pod'un kapanma zaman çizelgesi
Yatay eksen saniyedir. Uç nokta listesinden çıkma ile preStop aynı anda başlar; SIGTERM preStop bitince gelir;
Spring süren istekleri bitirir; bütün süre `terminationGracePeriodSeconds` içinde kalmalıdır. Alttaki satır
Docker ve Swarm'ın varsayılan 10 saniyesini gösterir.

```svg
<svg viewBox="0 0 640 352" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Pod kapanma zaman çizelgesi: sıfırıncı saniyede Pod uç nokta listesinden çıkarılmaya ve preStop beş saniyelik uykuya başlar; beşinci saniyede SIGTERM gelir; Spring Boot yeni istek almaz, süren istekleri bitirir; kırk beşinci saniyede hâlâ yaşıyorsa SIGKILL gelir. Docker ve Swarm varsayılanında SIGKILL onuncu saniyededir">
  <defs>
    <marker id="k8-d2-ok" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#5D7789"/></marker>
  </defs>
  <text x="320" y="24" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">Zarif kapanma: kim, ne zaman, ne yapar?</text>
  <text x="320" y="44" text-anchor="middle" font-size="12" fill="#5D7789" font-family="system-ui">Örnek: preStop 5 sn, Spring en çok 30 sn, toplam süre 45 sn</text>
  <line x1="60" y1="270" x2="612" y2="270" stroke="#5D7789" stroke-width="1.5" marker-end="url(#k8-d2-ok)"/>
  <line x1="60" y1="264" x2="60" y2="276" stroke="#5D7789" stroke-width="1.5"/>
  <text x="60" y="290" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">0 sn</text>
  <line x1="120" y1="264" x2="120" y2="276" stroke="#5D7789" stroke-width="1.5"/>
  <text x="120" y="290" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">5</text>
  <line x1="180" y1="264" x2="180" y2="276" stroke="#5D7789" stroke-width="1.5"/>
  <text x="180" y="290" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">10</text>
  <line x1="300" y1="264" x2="300" y2="276" stroke="#5D7789" stroke-width="1.5"/>
  <text x="300" y="290" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">20</text>
  <line x1="480" y1="264" x2="480" y2="276" stroke="#5D7789" stroke-width="1.5"/>
  <text x="480" y="290" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">35</text>
  <line x1="600" y1="264" x2="600" y2="276" stroke="#5D7789" stroke-width="1.5"/>
  <text x="600" y="290" text-anchor="middle" font-size="10" fill="#5D7789" font-family="system-ui">45</text>
  <text x="16" y="72" font-size="11" font-weight="700" fill="#4F46E5" font-family="system-ui">Uç noktalar</text>
  <rect x="60" y="80" width="84" height="26" rx="5" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.3"/>
  <text x="102" y="97" text-anchor="middle" font-size="9.5" fill="#4F46E5" font-family="system-ui">listeden çıkış</text>
  <text x="154" y="97" font-size="9.5" fill="#5D7789" font-family="system-ui">yük dengeleyiciler birkaç saniyede öğrenir</text>
  <text x="16" y="128" font-size="11" font-weight="700" fill="#C77A17" font-family="system-ui">Kubelet</text>
  <rect x="60" y="136" width="60" height="26" rx="5" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.3"/>
  <text x="90" y="153" text-anchor="middle" font-size="9.5" fill="#C77A17" font-family="system-ui">preStop</text>
  <line x1="120" y1="130" x2="120" y2="248" stroke="#C77A17" stroke-width="2" stroke-dasharray="4 3"/>
  <text x="126" y="128" font-size="10" font-weight="700" fill="#C77A17" font-family="system-ui">SIGTERM</text>
  <text x="16" y="184" font-size="11" font-weight="700" fill="#25804C" font-family="system-ui">Spring Boot</text>
  <rect x="120" y="192" width="200" height="26" rx="5" fill="#E9F4EE" stroke="#25804C" stroke-width="1.3"/>
  <text x="220" y="209" text-anchor="middle" font-size="9.5" fill="#25804C" font-family="system-ui">yeni istek yok · süren istekler biter</text>
  <rect x="320" y="192" width="160" height="26" rx="5" fill="#FFFFFF" stroke="#25804C" stroke-width="1.3" stroke-dasharray="4 3"/>
  <text x="400" y="209" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">en çok 30 sn bekler</text>
  <text x="16" y="240" font-size="10" fill="#1C3247" font-family="system-ui">Süreç biter, Pod silinir: SIGKILL'e gerek kalmaz</text>
  <line x1="600" y1="56" x2="600" y2="262" stroke="#BE4433" stroke-width="2"/>
  <text x="594" y="72" text-anchor="end" font-size="10" font-weight="700" fill="#BE4433" font-family="system-ui">SIGKILL</text>
  <text x="594" y="86" text-anchor="end" font-size="9.5" fill="#BE4433" font-family="system-ui">terminationGrace...</text>
  <rect x="16" y="304" width="608" height="38" rx="8" fill="#FBEAE7" stroke="#BE4433" stroke-width="1.4"/>
  <text x="320" y="320" text-anchor="middle" font-size="10.5" font-weight="700" fill="#BE4433" font-family="system-ui">Docker ve Swarm varsayılanı: SIGTERM'den 10 sn sonra SIGKILL (stop-grace-period)</text>
  <text x="320" y="335" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">Spring'in 30 saniyelik beklemesi bu süreye sığmaz; uzun istek yarıda kesilir.</text>
</svg>
```

### 9. Birden çok kopyada zamanlanmış iş: kilit ya da claim tablosu
**Sorun.** Spring'de `@Scheduled(cron = "0 30 3 * * *")` yazdığın bir metot, uygulamanın **her kopyasında**
çalışır. Tek kopyada her şey yolundadır. Üç kopyaya çıktığın gün gece 03:30'da aynı iş üç kez başlar: aynı
e-posta üç kez gider, aynı fatura üç kez kesilir ya da üç süreç aynı satırları silmek için birbirini bekler.
Kubernetes bu sorunu senin yerine çözmez; her Pod'a aynı imajı ve aynı kodu verir.

İki yaygın çözüm var. Hangisini seçeceğin işin **şekline** bağlıdır.

**(a) Dağıtık kilit: "bu işi bu turda yalnız bir kopya yapsın."** İş bölünemeyen tek bir parça ise (gece
temizliği, günlük rapor), kopyalar işe başlamadan önce paylaşılan bir yerde kilit almaya çalışır; kilidi alan
kopya işi çalıştırır, ötekiler bu turu atlar. Java dünyasında bunun yaygın kütüphanesi **ShedLock**'tur. Kilit bir veritabanı
tablosunda tutulur; README'ye göre JDBC tablosunun dört sütunu vardır: `name` (birincil anahtar), `lock_until`,
`locked_at`, `locked_by`.

```java
// Varsayımsal örnek (bu depoda ShedLock yok)
// Yapılandırma sınıfında @EnableSchedulerLock(defaultLockAtMostFor = "PT60M") gerekir
@Scheduled(cron = "0 30 3 * * *")
@SchedulerLock(name = "geceTemizligi", lockAtMostFor = "PT60M", lockAtLeastFor = "PT5M")
public void zamanlanmisTemizlik() { ... }

@Bean
LockProvider lockProvider(DataSource dataSource) {
    return new JdbcTemplateLockProvider(JdbcTemplateLockProvider.Configuration.builder()
            .withJdbcTemplate(new JdbcTemplate(dataSource))
            .usingDbTime()          // saat olarak veritabanının saatini kullan
            .build());
}
```

İki süreyi doğru anlamak işin özüdür:

- **`lockAtMostFor`: kilidin en uzun ömrü.** Kilidi alan kopya iş ortasında ölürse kilit sonsuza kadar kalmasın
  diye vardır; bu süre dolunca kilit her durumda serbest kalır. README iki şey söyler: değer **normal çalışma
  süresinden çok daha uzun** olmalıdır; iş bu süreden uzun sürerse sonuç **öngörülemez**, çünkü kilit düşer ve
  başka bir kopya aynı işe başlayabilir. Yani 40 dakika süren bir işe `PT30M` yazmak, kilidi olmayan bir işten
  daha tehlikelidir: güvende olduğunu sanırsın. İşin süresini ölç ve büyüdükçe bu değeri gözden geçir.
- **`lockAtLeastFor`: kilidin en kısa ömrü.** İş çok kısa sürerse (örneğin 200 milisaniye), birinci kopya kilidi
  bıraktıktan sonra saati biraz geride olan ikinci kopya "03:30 oldu" deyip kilidi boş bulabilir ve işi bir daha
  çalıştırır. Kilidi en az birkaç dakika tutmak bunu önler.

README'nin iki uyarısı daha var. Kilitler zamana dayalıdır ve ShedLock **kopyaların saatlerinin eşzamanlı**
olduğunu varsayar; JDBC sağlayıcısında `usingDbTime()` saat olarak veritabanını kullanır ve bu varsayımı
hafifletir. İkincisi: ShedLock tam bir zamanlayıcı değildir, yalnız bir kilittir. Kaçırılan turu sonra
çalıştırmak, işi kopyalara bölmek gibi ihtiyaçlar için README başka araçlara (db-scheduler, JobRunr) yönlendirir.

**(b) Claim tablosu: "işi satır satır böl, her satırı tek kopya alsın."** İş çok sayıda küçük parçadan
oluşuyorsa (gönderilecek 10.000 bildirim, işlenecek kuyruk kayıtları) tek kopyaya kilitlemek israftır; üç kopya
işi paylaşabilir. Her iş bir tablo satırıdır, her kopya bir parti satırı **sahiplenir** (claim), işler ve
sonucunu yazar. PostgreSQL'de bunun aracı `SELECT ... FOR UPDATE SKIP LOCKED`'tır:

```sql
-- Varsayımsal claim sorgusu (PostgreSQL)
WITH secilen AS (
    SELECT id FROM is_kuyrugu
    WHERE durum = 'BEKLIYOR' AND zamani_geldi <= now()
    ORDER BY id
    LIMIT 20
    FOR UPDATE SKIP LOCKED
)
UPDATE is_kuyrugu k
SET durum = 'ISLENIYOR', alan_kopya = :kopyaAdi, alinma = now()
FROM secilen
WHERE k.id = secilen.id
RETURNING k.id;
```

PostgreSQL belgesine göre `SKIP LOCKED`, hemen kilitlenemeyen satırları **beklemeden atlar**. Belge bunun
verinin tutarsız bir görüntüsünü verdiğini, bu yüzden genel amaçlı sorgular için uygun olmadığını, ama birden
çok tüketicinin kuyruk benzeri bir tabloya eriştiği durumda kilit çekişmesini önlemek için kullanılabileceğini
yazar. Pod A ilk 20 satırı kilitlerken Pod B aynı sorguyla sonraki 20 satırı alır; kimse kimseyi beklemez.

Claim tablosunun üç kuralı:

1. **Sahiplenme kısa bir transaction'dır.** Satırları `ISLENIYOR` yap, commit et, işi transaction'ın
   **dışında** yap. Uzak çağrı yaparken veritabanı kilidi ve bağlantı tutmak havuzu tüketir (§11).
2. **Takılan satır geri döner.** Sahiplenen kopya iş ortasında ölürse satır `ISLENIYOR`'da kalır. Ayrı bir adım,
   belli bir süreden eski `ISLENIYOR` satırlarını `BEKLIYOR`'a çevirir. Bu süre ShedLock'taki `lockAtMostFor`'un
   karşılığıdır ve aynı kural geçerlidir: işin en uzun süresinden uzun olmalı.
3. **İş idempotent olmalı.** Takılan satırın geri dönmesi, bir işin **en az bir kez** (at-least-once)
   yapılacağı, bazen iki kez yapılabileceği anlamına gelir. İş aynı satır için iki kez çalışsa da zarar
   vermemelidir; ayrıntı [`veri-tutarliligi-idempotency.md`](veri-tutarliligi-idempotency.md)'de.

**Hangisi ne zaman?** Bölünemeyen, kısa, günde birkaç kez çalışan iş: kilit. Çok parçalı, birikebilen,
başka bir sistemin beklediği iş: claim tablosu. Mesaj kuyruğu (broker) olan bir sistemde ikinci tür işler çoğu
zaman kuyruğa gider; kuyruk yoksa claim tablosu, ek altyapı istemeyen yerinde bir çözümdür.

## Diyagram 3: Çok kopyada zamanlanmış iş: kilit ve claim tablosu
Solda üç kopya aynı anda uyanır, yalnız kilidi alan çalışır; altta işin süresi `lockAtMostFor`'dan kısa
kalmalıdır. Sağda iki kopya aynı tablodan farklı satırları sahiplenir; kilitli satır beklenmez, atlanır.

```svg
<svg viewBox="0 0 640 392" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Çok kopyada zamanlanmış iş: solda üç Pod aynı anda ShedLock tablosunda kilit ister, yalnız Pod A alır ve çalışır, işin süresi lockAtMostFor süresinden kısa olmalıdır; sağda iki Pod FOR UPDATE SKIP LOCKED ile iş tablosundan farklı satırları sahiplenir">
  <defs>
    <marker id="k8-d3-ok" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#5D7789"/></marker>
    <marker id="k8-d3-yesil" markerWidth="10" markerHeight="10" refX="7" refY="3" orient="auto"><path d="M0,0 L7,3 L0,6 Z" fill="#25804C"/></marker>
  </defs>
  <text x="320" y="24" text-anchor="middle" font-size="15" font-weight="700" fill="#1C3247" font-family="system-ui">Aynı @Scheduled iş, üç kopya: iki çözüm</text>
  <text x="320" y="44" text-anchor="middle" font-size="12" fill="#5D7789" font-family="system-ui">Kilit işi tek kopyaya verir · claim tablosu işi kopyalara böler</text>
  <rect x="16" y="56" width="296" height="292" rx="10" fill="#F7F9FB" stroke="#5D7789" stroke-width="1.2"/>
  <rect x="328" y="56" width="296" height="292" rx="10" fill="#F7F9FB" stroke="#5D7789" stroke-width="1.2"/>
  <text x="164" y="78" text-anchor="middle" font-size="12" font-weight="700" fill="#186399" font-family="system-ui">A · Dağıtık kilit (ShedLock)</text>
  <rect x="30" y="90" width="82" height="32" rx="6" fill="#E9F4EE" stroke="#25804C" stroke-width="1.4"/>
  <text x="71" y="110" text-anchor="middle" font-size="10" font-weight="700" fill="#25804C" font-family="system-ui">Pod A 03:30</text>
  <rect x="123" y="90" width="82" height="32" rx="6" fill="#FFFFFF" stroke="#5D7789" stroke-width="1.4"/>
  <text x="164" y="110" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">Pod B 03:30</text>
  <rect x="216" y="90" width="82" height="32" rx="6" fill="#FFFFFF" stroke="#5D7789" stroke-width="1.4"/>
  <text x="257" y="110" text-anchor="middle" font-size="10" fill="#1C3247" font-family="system-ui">Pod C 03:30</text>
  <line x1="71" y1="122" x2="110" y2="146" stroke="#25804C" stroke-width="1.6" marker-end="url(#k8-d3-yesil)"/>
  <line x1="164" y1="122" x2="164" y2="146" stroke="#5D7789" stroke-width="1.4" marker-end="url(#k8-d3-ok)"/>
  <line x1="257" y1="122" x2="220" y2="146" stroke="#5D7789" stroke-width="1.4" marker-end="url(#k8-d3-ok)"/>
  <rect x="52" y="150" width="224" height="58" rx="8" fill="#FFFFFF" stroke="#186399" stroke-width="1.5"/>
  <text x="164" y="168" text-anchor="middle" font-size="10.5" font-weight="700" fill="#186399" font-family="system-ui">shedlock tablosu</text>
  <text x="164" y="184" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">name: geceTemizligi</text>
  <text x="164" y="199" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">lock_until: 04:30 · locked_by: A</text>
  <text x="30" y="228" font-size="10" fill="#25804C" font-family="system-ui">A: kilidi aldı, işi çalıştırır</text>
  <text x="30" y="244" font-size="10" fill="#5D7789" font-family="system-ui">B ve C: kilit dolu, bu turu atlar</text>
  <text x="30" y="270" font-size="10" font-weight="700" fill="#1C3247" font-family="system-ui">Süreler (örnek)</text>
  <rect x="30" y="278" width="45" height="14" rx="3" fill="#E9F4EE" stroke="#25804C" stroke-width="1.2"/>
  <text x="81" y="289" font-size="9.5" fill="#1C3247" font-family="system-ui">iş süresi: 10 dk</text>
  <rect x="30" y="298" width="22" height="14" rx="3" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.2"/>
  <text x="58" y="309" font-size="9.5" fill="#1C3247" font-family="system-ui">lockAtLeastFor: 5 dk (kısa işi korur)</text>
  <rect x="30" y="318" width="270" height="14" rx="3" fill="#EAF1F7" stroke="#186399" stroke-width="1.2"/>
  <text x="38" y="329" font-size="9.5" fill="#186399" font-family="system-ui">lockAtMostFor: 60 dk (çökünce kilit düşer)</text>
  <text x="476" y="78" text-anchor="middle" font-size="12" font-weight="700" fill="#186399" font-family="system-ui">B · Claim tablosu (SKIP LOCKED)</text>
  <rect x="342" y="90" width="268" height="132" rx="8" fill="#FFFFFF" stroke="#186399" stroke-width="1.5"/>
  <text x="476" y="108" text-anchor="middle" font-size="10.5" font-weight="700" fill="#186399" font-family="system-ui">is_kuyrugu</text>
  <rect x="354" y="116" width="244" height="18" rx="3" fill="#E9F4EE" stroke="#25804C" stroke-width="1"/>
  <text x="362" y="129" font-size="9.5" fill="#1C3247" font-family="system-ui">iş 1 · ISLENIYOR · Pod A</text>
  <rect x="354" y="136" width="244" height="18" rx="3" fill="#E9F4EE" stroke="#25804C" stroke-width="1"/>
  <text x="362" y="149" font-size="9.5" fill="#1C3247" font-family="system-ui">iş 2 · ISLENIYOR · Pod A</text>
  <rect x="354" y="156" width="244" height="18" rx="3" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1"/>
  <text x="362" y="169" font-size="9.5" fill="#1C3247" font-family="system-ui">iş 3 · ISLENIYOR · Pod B</text>
  <rect x="354" y="176" width="244" height="18" rx="3" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1"/>
  <text x="362" y="189" font-size="9.5" fill="#1C3247" font-family="system-ui">iş 4 · ISLENIYOR · Pod B</text>
  <rect x="354" y="196" width="244" height="18" rx="3" fill="#FFFFFF" stroke="#5D7789" stroke-width="1"/>
  <text x="362" y="209" font-size="9.5" fill="#5D7789" font-family="system-ui">iş 5 · BEKLIYOR · sonraki tur</text>
  <rect x="356" y="244" width="100" height="32" rx="6" fill="#E9F4EE" stroke="#25804C" stroke-width="1.4"/>
  <text x="406" y="264" text-anchor="middle" font-size="10" font-weight="700" fill="#25804C" font-family="system-ui">Pod A</text>
  <rect x="496" y="244" width="100" height="32" rx="6" fill="#EEF0FF" stroke="#4F46E5" stroke-width="1.4"/>
  <text x="546" y="264" text-anchor="middle" font-size="10" font-weight="700" fill="#4F46E5" font-family="system-ui">Pod B</text>
  <line x1="406" y1="244" x2="406" y2="158" stroke="#25804C" stroke-width="1.6" marker-end="url(#k8-d3-yesil)"/>
  <line x1="546" y1="244" x2="546" y2="198" stroke="#4F46E5" stroke-width="1.6" marker-end="url(#k8-d3-ok)"/>
  <text x="476" y="296" text-anchor="middle" font-size="9.5" fill="#1C3247" font-family="system-ui">SELECT ... FOR UPDATE SKIP LOCKED LIMIT 2</text>
  <text x="476" y="314" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">kilitli satır beklenmez, atlanır</text>
  <text x="476" y="332" text-anchor="middle" font-size="9.5" fill="#5D7789" font-family="system-ui">takılan satır süre dolunca geri döner</text>
  <text x="320" y="372" text-anchor="middle" font-size="10.5" fill="#BE4433" font-family="system-ui">İki çözümde de iş idempotent olmalı: kilit düşebilir, satır ikinci kez işlenebilir.</text>
</svg>
```

### 10. Önce migration, sonra imaj: geriye uyumlu şema değişikliği
**Sorun.** Kademeli güncellemede eski ve yeni sürüm bir süre aynı veritabanını birlikte kullanır. Geri alma
yaptığında eski sürüm, yeni sürümün değiştirdiği şemayla çalışmak zorunda kalır. Yeni imajın bir sütunu
sildiğini düşün: eski kopyalar hâlâ o sütunu okuyorsa güncellemenin ortasında hata vermeye başlarlar.

**Kural: migration (veritabanı şema değişikliği) yeni imajdan önce çalışır ve çalışan sürümle uyumlu olmak
zorundadır.** Migration, uygulamanın her kopyasının açılışında değil, dağıtımdan önce bir kez çalışan ayrı bir
adımda koşar (bir CI adımı ya da Kubernetes `Job` nesnesi). Böylece on kopya aynı anda aynı şemayı değiştirmeye
çalışmaz. Geriye uyumlu değişiklik üç adıma bölünür:

1. **Ekle (boş bırakılabilir).** Yeni sütun `NULL` kabul eder; eski kod onu görmez, zarar da görmez.
2. **Doldur ve kullan.** Yeni kod sütuna yazar, okurken boş değeri tolere eder. Eski satırlar küçük partilerle
   doldurulur (backfill); tek bir dev `UPDATE`, tabloyu uzun süre kilitler.
3. **Sıkılaştır.** Bütün kopyalar yeni sürüme geçmiş ve doldurma bitmişken `NOT NULL` ya da kısıt eklenir. Eski yapıyı
   silmek de bu son adımdadır ve ayrı bir yayındır.

```sql
-- Varsayımsal örnek: gonderim tablosuna puan_kaynagi sütunu (PostgreSQL)
SET lock_timeout = '5s';                                   -- kilidi bekleyip herkesi tıkama
ALTER TABLE gonderim ADD COLUMN puan_kaynagi VARCHAR(20);  -- 1. boş bırakılabilir ekle
-- 2. yeni kod yayında; eski satırları partilerle doldur:
UPDATE gonderim SET puan_kaynagi = 'AI'
WHERE id IN (SELECT id FROM gonderim WHERE puan_kaynagi IS NULL LIMIT 1000);
-- 3. sıkılaştır: önce doğrulanmamış kısıt, sonra doğrulama, sonra NOT NULL
ALTER TABLE gonderim ADD CONSTRAINT gonderim_puan_kaynagi_dolu CHECK (puan_kaynagi IS NOT NULL) NOT VALID;
ALTER TABLE gonderim VALIDATE CONSTRAINT gonderim_puan_kaynagi_dolu;
ALTER TABLE gonderim ALTER COLUMN puan_kaynagi SET NOT NULL;
-- Bu indeks "puan_kaynagi'na göre gönderim listele" sorgusu içindir; yazmaları kilitlemeden kurulur:
CREATE INDEX CONCURRENTLY ix_gonderim_puan_kaynagi ON gonderim (puan_kaynagi);
```

Okuma kılavuzu:

- **`SET NOT NULL` neden üç adım?** PostgreSQL `SET NOT NULL` için tabloyu baştan sona tarar ve bu sırada en
  güçlü kilidi tutar. ALTER TABLE belgesine göre geçerli bir `CHECK (... IS NOT NULL)` kısıtı varsa tarama
  atlanır. `NOT VALID` ile eklenen kısıt eski satırları denetlemez; `VALIDATE CONSTRAINT` onları daha hafif bir
  kilitle denetler.
- **`lock_timeout` neden?** `ALTER TABLE` kısa da sürse en güçlü kilidi ister. Tabloda uzun bir sorgu varsa
  ALTER onu bekler, ALTER'in arkasında da o tabloya gelen **bütün** sorgular sıraya girer; bir saniyelik
  değişiklik dakikalık kesintiye dönüşür. `lock_timeout` kilit zamanında alınamazsa ALTER'i iptal eder.
- **`CREATE INDEX CONCURRENTLY`.** Normal `CREATE INDEX` yazmaları indeks bitene kadar engeller,
  `CONCURRENTLY` engellemez. Belgeye göre bedeli daha uzun süre ve iki tablo taramasıdır; transaction bloğu
  içinde çalışamaz ve yarıda kalırsa geride **geçersiz** (INVALID) bir indeks bırakır.

**SokratAI'da durum.** Migration aracı yok. `application.yml`'deki `spring.sql.init.mode: always` ile
`schema.sql` **her açılışta** çalışır ve yalnız `CREATE TABLE IF NOT EXISTS`, `ADD COLUMN IF NOT EXISTS`,
`CREATE INDEX IF NOT EXISTS` gibi idempotent komutlar içerir (README: "Göç aracı yok"). Tek kopya ve küçük
tablolarla bu savunulabilir bir sadeliktir: şema yalnız eklediği için eski sürüme dönülebilir. Çok kopyalı bir
düzende iki zayıflığı olur: her kopya açılışta aynı DDL'i çalıştırır (aynı anda açılan iki kopyanın `IF NOT
EXISTS` komutları PostgreSQL'de yarışa girip hata verebilir) ve indeksler `CONCURRENTLY` olmadan kurulur.

### 11. Bağlantı havuzu bütçesi ve zaman aşımları
**Sorun.** Her Spring Boot kopyası açılışta veritabanına bir bağlantı havuzu (connection pool) kurar. Kopya
sayısı artınca toplam bağlantı sayısı da artar; ama veritabanının kabul edebileceği bağlantı sayısı sabittir.

**Bütçe denklemi:**

> kopya sayısı × havuz boyutu + diğer istemciler ≤ veritabanının bağlantı sınırı

PostgreSQL'de sınır `max_connections` ayarıdır (belgeye göre tipik değeri 100); bunun küçük bir kısmı süper
kullanıcıya ayrılır (`superuser_reserved_connections`, varsayılanı 3). HikariCP'nin varsayılan havuz boyutu
(`maximumPoolSize`) 10'dur. Örnek hesap:

| Durum | Kopya | Havuz | Toplam |
|---|---|---|---|
| Normal | 4 | 10 | 40 |
| Kademeli güncelleme (`maxSurge: 25%`) | 5 | 10 | 50 |
| HPA en fazla 10 kopyaya çıkarsa | 10 | 10 | 100 |
| Artı migration işi, yönetici bağlantısı, başka bir servis | - | - | 100'ü aşar |

Hesabı **en kötü anda** yap: güncelleme sırasında fazladan açılan kopyalar ve otomatik ölçeklemenin üst sınırı
da bağlantı ister. Sınır aşılınca yeni kopyalar açılışta "çok fazla bağlantı" hatası alır; hazırlık yoklamasını
geçemezler ve güncelleme takılır.

**Havuzu büyütmek çözüm değildir.** HikariCP'nin "About Pool Sizing" yazısı havuzun çoğu zaman sanılandan
**küçük** olması gerektiğini savunur: veritabanının aynı anda gerçekten işleyebildiği sorgu sayısı çekirdek ve
disk sayısıyla sınırlıdır. Yazı başlangıç için `(çekirdek sayısı × 2) + etkin disk sayısı` formülünü verir ve
ölçmeyi önerir. Kopya sayısı çok artarsa havuz küçülür ya da araya PgBouncer gibi bir bağlantı paylaştırıcı girer.

**Zaman aşımları bütçenin parçasıdır.** Bir bağlantı ne kadar uzun tutulursa havuz o kadar çabuk tükenir:

- **Havuzdan bağlantı bekleme** (Hikari `connectionTimeout`, varsayılan 30 saniye): havuz doluysa istek en fazla
  bu kadar bekler; yoklamalar ve kullanıcılar için çoğu zaman çok uzundur.
- **`statement_timeout`** (PostgreSQL): bu süreden uzun süren sorgu iptal edilir.
- **`lock_timeout`**: kilit bekleme üst sınırı (§10).
- **Transaction içinde uzak çağrı yapma.** Bir LLM çağrısı 20 saniye sürebilir. Bu çağrı açık bir transaction'ın
  içindeyse bağlantı da 20 saniye havuzdan çıkar; 10 bağlantılı havuz, aynı anda 10 sohbet isteğiyle dolar.

**SokratAI'da durum.** `application-site.yml` havuzu `APP_SITE_DB_HAVUZ` ile ayarlar (varsayılan 10; yorum:
"60 kişi, tek örnek: 10 bağlantı bol") ve havuz bekleme süresini Boot'un 30 saniyesinden **5 saniyeye** indirir
(`APP_SITE_DB_BAGLANTI_ZAMAN_ASIMI_MS`). Gerekçe dosyada yazılı: veritabanı düştüğünde her istek 30 saniye asılı
kalmasın, sağlık ucu (`/api/saglik`) dış izleme aracının 10 saniyelik zaman aşımına sığsın (kurulum belgesi
§10.4). `repo/SaglikRepo.java` sağlık sorgusuna ayrıca 2 saniyelik sorgu zaman aşımı koyar. Genel bir `statement_timeout` ayarı yapılandırma
dosyalarında yok. Tek kopyada bütçe 10 bağlantıdır; iki kopyada 20 olur, PostgreSQL'in tipik sınırının çok
altında.

### 12. Yerelde öğrenmek: kind
Kubernetes'i öğrenmek için bulutta küme kiralaman gerekmez. **kind** (Kubernetes IN Docker), Docker
konteynerlerini "düğüm" olarak kullanıp bilgisayarında bir Kubernetes kümesi çalıştırır. Belgesine göre esas
olarak Kubernetes'in kendisini test etmek için tasarlanmıştır, ama yerel geliştirme ve CI için de
kullanılabilir. Gerekenler Docker (ya da uyumlu bir konteyner çalıştırıcısı), `kind` ve ayrıca kurulan
`kubectl`'dir.

```bash
kind create cluster --name deneme                      # tek düğümlü küme
docker build -t ai-ogretmen:yerel .                    # imajı yerelde derle
kind load docker-image ai-ogretmen:yerel --name deneme # imajı kümeye yükle (kayıt defteri gerekmez)
kubectl apply -f deployment.yaml                       # kendi yazdığın Deployment ve Service
kubectl rollout status deployment/ai-ogretmen          # "uygulandı" değil, "hazır" mı?
kubectl port-forward service/ai-ogretmen 8090:8090     # yerelden dene
kind delete cluster --name deneme
```

Bu metindeki deneyleri kind'da yapabilirsin: bir Pod'u `kubectl delete pod` ile öldürüp yenisini izle, bellek
sınırını düşürüp `OOMKilled`'i gör, kendi yazdığın (örneğin dakikada bir çalışan) küçük bir `@Scheduled` işin
iki kopyada iki kez çalıştığını günlükte gör. kind kavramları
öğretir; gerçek bulut yük dengeleyicisi ve canlı kümenin disk ve ağ davranışı onda yoktur. SokratAI
imajı kind'da da bir veritabanı adresi ister (`SPRING_DATASOURCE_URL` yoksa site profili açılmaz); deneme için
PostgreSQL ya da bir H2 dosya adresi verilebilir.

### 13. SokratAI'da durum: Kubernetes yok, tek konteyner var
**Bugünkü düzen.** SokratAI Kubernetes kullanmaz. `docs/kurulum-site.md` §10 ve ADR-0018'e göre uygulama bir
sanal sunucuda (VPS) **Dokploy** ile tek Docker konteyneri olarak çalışır. Önünde **Traefik** durur (alan adı,
TLS, yönlendirme); veritabanı Dokploy'un yönettiği bir PostgreSQL servisidir; kalıcı veri `/app/data`
volume'ündedir. Kurulum belgesinin §10.5'ine göre Dokploy uygulamaları perde arkasında **Docker Swarm** servisi
olarak çalışır; belge, Swarm'ın varsayılan VIP uç noktası modunun istemci IP'sini gizlediğini ve servisin `dnsrr`
moduna çevrildiğini anlatır. Swarm da bir orkestratördür: istenen kopya sayısını tutar, sağlıksız görevi
yeniler, kademeli güncelleme ve geri alma seçenekleri sunar. Kubernetes kavramlarıyla kaba bir eşleme:

| Kubernetes | SokratAI'daki karşılığı |
|---|---|
| Deployment, `replicas` | Dokploy uygulaması (Swarm servisi), replika sayısı **1** |
| Ingress denetleyicisi / Gateway | Traefik (Dokploy'un) |
| Canlılık yoklaması | `Dockerfile` HEALTHCHECK → `GET /api/saglik/canli` (veritabanına dokunmaz) |
| Hazırlık yoklaması | `GET /api/saglik` (`SELECT 1`); bugün trafik kapısı değil, dış izlemenin alarm kaynağı |
| Başlangıç yoklaması | HEALTHCHECK'in 90 saniyelik `--start-period` payı |
| Secret / ConfigMap | Dokploy ortam değişkenleri (`SPRING_DATASOURCE_*` vb.) |
| Bellek sınırı | Dokploy kaynak ayarı (768 MB ile 1 GB önerilir), JVM yığını yüzde 75 |
| `kubectl rollout undo` | Dokploy yolu için belgelenmiş adım yok (systemd yolunda §5 önceki jar'a dönüşü anlatır); önceki kodu yeniden yayına almak |

**Kapanma süresine dair bir gözlem.** Spring Boot 3.5 kullanan SokratAI'da zarif kapanma varsayılan olarak açık
ve bekleme süresi 30 saniyedir; yapılandırma dosyaları bunu değiştirmez. Docker'ın `docker service create`
belgesine göre Swarm, SIGTERM'den sonra SIGKILL göndermeden önce varsayılan olarak **10 saniye** bekler
(`--stop-grace-period`). Dokploy bu süreyi ayrıca ayarlamıyorsa (depo belgeleri bunu yazmıyor, doğrulanmadı),
10 saniyeden uzun süren bir sohbet akışı her yeniden dağıtımda kesilir. Kurulum belgesinin §5'i de yeniden başlatmada
"o anda süren bir sohbet isteği yarıda kalabilir" der. Swarm'ın varsayılan güncelleme sırası da
`stop-first`'tür: önce eski görev durur, sonra yenisi açılır; tek kopyada bu, kısa bir kesinti demektir.

**Neden tek kopya?** ADR-0017 §8, ADR-0018 ve README'nin "bilinen sınırlar" bölümü aynı iki gerekçeyi verir: hız
sınırı sayaçları JVM belleğindedir ve gece temizliği kilitsiz çalışır. Çok örnekli dağıtım kapsam dışıdır. İki
kopyaya çıkılsa neler bozulur, koda bakarak sayalım:

1. **Hız sınırları kopya sayısıyla çarpılır.** `service/HizSiniri.java` sayaçları bir `ConcurrentHashMap`'te
   tutar; sınıfın yorumu "bellek içi ve tek örnek için" der. İki kopyada IP başına dakikada 60 yazma sınırı
   fiilen 120'ye yaklaşır. Çözüm, sayaçları paylaşılan bir depoya (veritabanı ya da Redis) taşımaktır.
2. **Gece temizliği iki kez çalışır.** `service/ZiyaretciTemizlikService.java` her gece 03:30'da `@Scheduled`
   ile çalışır ve `@SchedulerLock` taşımaz. ADR-0017 §8 nedenini yazar: tek JVM vardır ve iş idempotenttir (her
   ziyaretçinin silinmesi tek transaction'dır, yaş silmeden önce yeniden denetlenir). İki kopyada ikinci tur
   silinecek satır bulamaz, veri bozulmaz, ama iş ve günlükteki sayılar ikilenir. ADR'nin cümlesi: "Site birden
   çok örneğe çıkarsa bu karar yeniden açılır." Doğru adım §9'daki kilittir.
3. **`/app/data` paylaşılan bir dosya dizini olur.** Ziyaretçilerin AI hafızası ve raporları bu volume'de dosya
   olarak durur (vektör deposu da burada, ama sitede kullanılmıyor). İki kopya aynı volume'ü paylaşırsa aynı dosyaya eşzamanlı yazma riski doğar;
   ayrı volume'ler kullanırsa bir ziyaretçinin hafızası isteğin hangi kopyaya düştüğüne göre değişir. Çok kopya
   için bu verinin veritabanına ya da bir nesne deposuna taşınması gerekir. (Bu madde ADR'lerde sayılmıyor;
   kod düzeninden çıkarılan bir sonuçtur.)
4. **Şema her açılışta çalışır** (§10): aynı anda açılan iki kopya aynı DDL'i çalıştırır.

İyi haber de var: **ziyaretçi kimliği bellekte değildir.** Ziyaretçi `__Host-aio_ziyaretci` çereziyle (yerel http denemesinde `aio_ziyaretci`) tanınır, ilerleme
ve sohbet geçmişi PostgreSQL'dedir (ADR-0017). Yani bir ziyaretçinin hep aynı kopyaya gitmesini sağlayan
"yapışkan oturum" (sticky session) gerekmez. Bağlantı bütçesi de sorun değildir (§11). Bu ayrım önemlidir:
uygulamanın durum tutup tutmadığını, durumun **nerede** tutulduğu belirler.

Bu karar bir eksiklik değil, bir ölçek kararıdır. `application-site.yml`'deki havuz yorumu yükü "60 kişi, tek
örnek" diye anar; tek kopya, tek VPS ve elle yayın bu ölçek için yeterlidir. Kubernetes'e geçmek bu metindeki
her konuyu (yoklama ayarı, kapanma süresi, kilit, migration sırası, bağlantı bütçesi) bir anda önüne koyar.

### 14. ⚠️ ZORUNLU ŞERH: "Kubernetes her projeye gerekir", "Kubernetes'e taşıyınca ölçeklenir"
Bu alanda üç tip iddiayı dikkatle oku:

1. **"Ciddi bir proje Kubernetes'te çalışır."** Kubernetes bir küme işletmeyi gerektirir: sürüm yükseltmeleri,
   ağ eklentisi, Ingress ya da Gateway denetleyicisi, sertifikalar, izleme, yetki kuralları. Yönetilen hizmetler
   bunun bir kısmını üstlenir, hepsini değil. Tek servis, birkaç kopya ve küçük bir ekip için Compose, Swarm,
   Dokploy benzeri bir platform ya da bir PaaS çoğu zaman yeterlidir; SokratAI bunun canlı örneğidir. Doğru soru
   "hangi sorunu çözmek için?" sorusudur; cevap çok sayıda servis, çok ekip ya da otomatik ölçekleme ihtiyacı olabilir.
2. **"Kubernetes'e taşı, uygulama ölçeklensin."** Kubernetes kopya sayısını artırır; uygulamanın birden çok
   kopyada **doğru** çalışmasını sağlamaz. Bellekteki sayaçlar, kilitsiz zamanlanmış işler, yerel dosyalar,
   açılışta çalışan şema betikleri ve bağlantı sınırı taşımadan önce çözülecek uygulama sorunlarıdır. Darboğaz
   veritabanıysa daha fazla kopya onu yalnız daha çok bağlantıyla zorlar.
3. **"Kendi kendini onarır, kesinti olmaz."** Kendi kendini onarma ölen Pod'un yerine yenisini açar, ölümün
   nedenini düzeltmez. Bellek sınırı yanlışsa yeni Pod da `OOMKilled` olur ve `CrashLoopBackOff` (sürekli çöküp
   yeniden başlama) döngüsüne girer. "Sıfır kesinti" de doğru yoklama, zarif kapanma ve geriye uyumlu şemanın
   sonucudur; ölçülerek doğrulanır (teslimat metninin §12'si).

### Bu programdaki ilgili kaynaklar
- [`teslimat-hatti-gozlemlenebilirlik.md`](teslimat-hatti-gozlemlenebilirlik.md): yoklama türleri, yayın
  stratejileri, imajın terfisi, gözlemlenebilirlik; bu metnin kavram tabanı.
- [`cloud-saglayici-turu.md`](cloud-saglayici-turu.md): IaaS, PaaS ve paylaşılan sorumluluk; yönetilen
  Kubernetes hizmetleri bu katmanların üstünde durur.
- [`hafta11-ddia-veri-yogun.md`](hafta11-ddia-veri-yogun.md): transaction, kilitler ve replikasyon; §9 ile §11'in
  veri tarafı.
- [`veri-tutarliligi-idempotency.md`](veri-tutarliligi-idempotency.md): en az bir kez teslim, idempotent iş;
  claim tablosunun tamamlayıcısı.
- [`api-sozlesme-once.md`](api-sozlesme-once.md): API'de geriye uyumluluk ve sürümleme; §10'un sözleşme tarafı.
- [`mikroservis-monolit-hatalar.md`](mikroservis-monolit-hatalar.md): kopya ve servis sayısını artırmadan önce
  sorulacak sorular.
- [`system-design-interview.md`](system-design-interview.md): ölçekleme ve yük dengeleme kavramları.
- Depo belgeleri: `docs/kurulum-site.md` §10, ADR-0017 §8, ADR-0018, `Dockerfile`,
  `src/main/resources/application-site.yml`.

## Öz-sınav (kendini test et)
1. "İstenen durum" ve "uzlaştırma döngüsü" ne demektir? `kubectl apply` başarılı döndüğünde uygulamanın
   çalıştığını söyleyebilir misin?
2. Pod, ReplicaSet ve Deployment arasındaki ilişkiyi anlat. Geri alma hangi nesne üzerinden yapılır?
3. Service bir Pod'a ne zaman trafik gönderir, ne zaman göndermez? Ingress ile Gateway API arasındaki fark ve
   Kubernetes belgesinin bugünkü önerisi nedir?
4. "Secret'ları base64 ile sakladık, güvendeler" cümlesindeki yanlış nedir? Belgenin önerdiği üç önlemi say.
5. Bellek isteği ile bellek sınırı arasındaki fark nedir? `OutOfMemoryError` ile `OOMKilled` arasındaki farkı ve
   her birini nerede göreceğini açıkla.
6. Bir Kubernetes HTTP yoklamasının varsayılan zaman aşımı kaç saniyedir? SokratAI'ın `/api/saglik` ucu bu
   varsayılanla hazırlık yoklaması yapılsa ne olurdu?
7. `maxSurge: 1`, `maxUnavailable: 0` ayarı bir güncellemeyi nasıl yürütür? Bu ayarın veritabanı bağlantıları
   üzerindeki etkisi nedir?
8. PodDisruptionBudget neyi sınırlar, neyi sınırlayamaz? Tek kopyalı bir uygulamaya `minAvailable: 1` yazmanın
   sonucu nedir?
9. Kapanan bir Pod'a neden hâlâ istek gelebilir? preStop, SIGTERM, Spring'in kapanma beklemesi ve
   `terminationGracePeriodSeconds` arasındaki ilişkiyi tek bir eşitsizlikle yaz.
10. ShedLock'ta `lockAtMostFor` ve `lockAtLeastFor` neyi önler? İş 40 dakika sürerken `lockAtMostFor = PT30M`
    yazmak neden tehlikelidir?
11. Claim tablosu hangi işler için kilitten daha uygundur? `FOR UPDATE SKIP LOCKED` ne yapar ve claim tablosunun
    üç kuralı nedir?
12. Bir sütunu `NOT NULL` yapmak isteyen geriye uyumlu migration'ın adımlarını sırala. `lock_timeout` ve
    `CREATE INDEX CONCURRENTLY` neden kullanılır?
13. 6 kopyalı, havuzu 15 olan bir servis, `maxSurge: 25%` ile güncelleniyor; veritabanının bağlantı sınırı 100.
    Bütçe yeter mi? Hangi ek bağlantıları unutmamalısın?
14. **Şerh sorusu:** SokratAI'ı yarın Kubernetes'e taşıyıp replika sayısını 3 yapsak hangi dört şey bozulur,
    hangi şey bozulmaz? "Kubernetes'e taşıyınca ölçeklenir" iddiası bu örnekte neden yanlıştır?

### Cevaplar
1. İstenen durum, sistemin nasıl olmasını istediğinin yazılı tanımıdır; denetleyiciler gerçek durumu gözleyip
   farkı kapatan bir döngü çalıştırır. Hayır: `apply` yalnız hedefi kaydeder; hazır olup olmadığını
   `kubectl rollout status` gibi bir adımla ayrıca doğrularsın.
2. Deployment sürümü yönetir ve her sürüm için bir ReplicaSet açar; ReplicaSet belirli sayıda Pod'u çalışır
   tutar; Pod konteynerleri taşır. Geri alma Deployment üzerinden yapılır: eski ReplicaSet yeniden büyütülür.
3. Pod hazırlık yoklamasını geçiyorsa uç nokta listesine girer ve trafik alır; açılırken, kapanırken ya da
   yoklaması başarısızken almaz. Ingress dışarıdan gelen HTTP trafiğini yönlendiren kurallardır ve API'si
   dondurulmuştur; Gateway API rolleri ayırır (GatewayClass, Gateway, HTTPRoute) ve yeni işler için önerilir.
4. base64 bir kodlamadır, şifreleme değildir; herkes geri çözer. Secret'lar varsayılan olarak etcd'de
   şifrelenmeden durur. Önlemler: etcd'de durağan veri şifrelemesi, RBAC ile en az yetki, harici sır deposu.
5. İstek zamanlayıcının ayırdığı garanti miktardır, sınır tavandır. `OutOfMemoryError` JVM'in yığını
   dolduğunda fırlattığı hatadır, uygulama günlüğünde görünür. `OOMKilled`, konteynerin toplam belleği sınırı
   aştığında çekirdeğin süreci öldürmesidir; Pod durumunda (çıkış kodu genellikle 137) görünür.
6. 1 saniye. Uç, veritabanı düşükken yaklaşık 7 saniyede cevap verdiği için yoklama zaman aşımına uğrardı;
   veritabanı yalnız yavaşladığında bile üst üste üç yoklama 1 saniyeyi aşınca Pod yaklaşık 30 saniye içinde
   trafikten çekilirdi. Zaman aşımı en kötü cevap süresinden uzun olmalı.
7. Önce bir yeni Pod açılır, hazır olunca bir eski Pod kapanır; hazır Pod sayısı hiç düşmez. Güncelleme
   sırasında bir kopya fazla çalıştığı için bir havuz boyutu kadar fazla bağlantı açılır.
8. Tahliye API'siyle yapılan gönüllü kesintileri sınırlar (düğüm bakımı gibi). Pod'u ya da Deployment'ı doğrudan
   silmeyi, donanım arızası gibi gönüllü olmayan kesintileri ve Deployment'ın kendi kademeli güncellemesini
   sınırlamaz. Tek kopyada `minAvailable: 1` yazılırsa düğüm tahliyesi, PDB değiştirilene ya da Pod elle
   silinene kadar ilerlemez.
9. Uç nokta listesinden çıkış ile SIGTERM paralel ilerler; yük dengeleyiciler listeyi birkaç saniyede öğrenir.
   preStop süresi + Spring'in kapanma beklemesi < `terminationGracePeriodSeconds`.
10. `lockAtMostFor`, kilidi alan kopya ölürse kilidin sonsuza kadar kalmasını önler. `lockAtLeastFor`, çok kısa
    süren bir işin saati biraz farklı başka bir kopyada aynı turda tekrar çalışmasını önler. 40 dakikalık işte 30
    dakikalık kilit iş bitmeden düşer, başka bir kopya aynı işi başlatabilir; README bu durumu öngörülemez
    sayar.
11. Çok parçalı, birikebilen, kopyalara bölünebilen işler için. `SKIP LOCKED`, başka bir işlemin kilitlediği
    satırları beklemeden atlar. Kurallar: sahiplenme kısa bir transaction'dır ve iş onun dışında yapılır;
    takılan satır belli bir süre sonra geri döner; iş idempotent olmalıdır.
12. Boş bırakılabilir sütun ekle; yeni kodu yayınla ve eski satırları partilerle doldur; `CHECK ... NOT VALID`
    ekle, `VALIDATE CONSTRAINT` ile doğrula, sonra `SET NOT NULL` yap. `lock_timeout`, ALTER'in uzun bir sorguyu
    beklerken arkasındaki bütün sorguları tıkamasını önler. `CONCURRENTLY`, indeks kurulurken yazmaların
    engellenmemesini sağlar.
13. Normalde 6 × 15 = 90. Güncellemede `maxSurge: 25%` uygulanır: 6'nın yüzde 25'i 1,5'tir ve yukarı
    yuvarlanınca 2 olur. 8 kopya × 15 = 120 bağlantı eder, 100'ü aşar. Ayrıca süper kullanıcıya ayrılan bağlantılar, migration işi, yönetici bağlantıları ve aynı
    veritabanını kullanan başka servisler de bütçeden düşer. Havuz küçültülmeli ya da bağlantı paylaştırıcı
    eklenmelidir.
14. Bozulanlar: bellekteki hız sınırı sayaçları (sınır kopya sayısıyla çarpılır), kilitsiz gece temizliği (her
    kopyada çalışır), `/app/data`'daki dosyalar (paylaşım ya da tutarlılık sorunu), her açılışta çalışan
    `schema.sql`. Bozulmayan: ziyaretçi kimliği ve ilerleme, çünkü çerezde ve PostgreSQL'dedir; yapışkan oturum
    gerekmez. İddia yanlıştır, çünkü Kubernetes kopya sayısını artırır ama uygulamanın kopyalar arasında doğru
    çalışmasını sağlamaz; bu dört sorun uygulama koduyla çözülür.

## Kaynak ve lisans
Bu metin bir çeviri değil, aşağıdaki birincil kaynaklardan yazılmış özgün bir sentezdir. Kod ve YAML parçaları
bu metin için yazılmış örneklerdir ve **denenmemiştir**; bu depoda Kubernetes, ShedLock ya da claim tablosu
yoktur. Kaynaklar 2026-12-03'te okundu.

- Kubernetes belgeleri (CC BY 4.0):
  - Controllers (uzlaştırma döngüsü): <https://kubernetes.io/docs/concepts/architecture/controller/>
  - Pods: <https://kubernetes.io/docs/concepts/workloads/pods/>
  - ReplicaSet: <https://kubernetes.io/docs/concepts/workloads/controllers/replicaset/>
  - Deployments (maxSurge, maxUnavailable, progressDeadlineSeconds, rollout undo):
    <https://kubernetes.io/docs/concepts/workloads/controllers/deployment/>
  - Service: <https://kubernetes.io/docs/concepts/services-networking/service/>
  - Ingress: <https://kubernetes.io/docs/concepts/services-networking/ingress/>
  - Gateway API: <https://kubernetes.io/docs/concepts/services-networking/gateway/>
  - ConfigMaps: <https://kubernetes.io/docs/concepts/configuration/configmap/>
  - Secrets: <https://kubernetes.io/docs/concepts/configuration/secret/>
  - Resource Management for Pods and Containers:
    <https://kubernetes.io/docs/concepts/configuration/manage-resources-containers/>
  - Liveness, Readiness, and Startup Probes:
    <https://kubernetes.io/docs/concepts/configuration/liveness-readiness-startup-probes/>
  - Configure Liveness, Readiness and Startup Probes (varsayılan değerler):
    <https://kubernetes.io/docs/tasks/configure-pod-container/configure-liveness-readiness-startup-probes/>
  - Pod Lifecycle (Pod'un sonlandırılması): <https://kubernetes.io/docs/concepts/workloads/pods/pod-lifecycle/>
  - Container Lifecycle Hooks (preStop): <https://kubernetes.io/docs/concepts/containers/container-lifecycle-hooks/>
  - Disruptions (PodDisruptionBudget): <https://kubernetes.io/docs/concepts/workloads/pods/disruptions/>
  - Horizontal Pod Autoscaling: <https://kubernetes.io/docs/tasks/run-application/horizontal-pod-autoscale/>
- kind: <https://kind.sigs.k8s.io/> ve Quick Start: <https://kind.sigs.k8s.io/docs/user/quick-start/>
- ShedLock README (Apache 2.0): <https://github.com/lukas-krecan/ShedLock>
- PostgreSQL belgeleri (PostgreSQL Lisansı):
  - SELECT, kilitleme yan tümcesi (`SKIP LOCKED`): <https://www.postgresql.org/docs/current/sql-select.html>
  - CREATE INDEX (`CONCURRENTLY`): <https://www.postgresql.org/docs/current/sql-createindex.html>
  - ALTER TABLE (`SET NOT NULL`, `NOT VALID`, `VALIDATE CONSTRAINT`):
    <https://www.postgresql.org/docs/current/sql-altertable.html>
  - İstemci ayarları (`statement_timeout`, `lock_timeout`):
    <https://www.postgresql.org/docs/current/runtime-config-client.html>
  - Bağlantı ayarları (`max_connections`, `superuser_reserved_connections`):
    <https://www.postgresql.org/docs/current/runtime-config-connection.html>
- Spring Boot, Graceful Shutdown: <https://docs.spring.io/spring-boot/reference/web/graceful-shutdown.html>
- Spring Boot, Common Application Properties (`spring.lifecycle.timeout-per-shutdown-phase`, varsayılan 30s):
  <https://docs.spring.io/spring-boot/appendix/application-properties/index.html>
- Kubernetes blogu, Ingress NGINX Retirement (11 Kasım 2025):
  <https://kubernetes.io/blog/2025/11/11/ingress-nginx-retirement/>
- KEP-3960, Pod lifecycle sleep action (1.29 alpha, 1.30 beta, 1.34 kararlı):
  <https://www.kubernetes.dev/resources/keps/3960/>
- HikariCP README (yapılandırma varsayılanları): <https://github.com/brettwooldridge/HikariCP>
- HikariCP, About Pool Sizing: <https://github.com/brettwooldridge/HikariCP/wiki/About-Pool-Sizing>
- Docker, docker service create (`--stop-grace-period`, `--update-order`):
  <https://docs.docker.com/reference/cli/docker/service/create/>
- Bu deponun vakası (2026-12-03'te okundu): `Dockerfile`, `docs/kurulum-site.md` §10, ADR-0017 §8, ADR-0018,
  `README.md` ("Yol haritası ve bilinen sınırlar"), `src/main/resources/application.yml`,
  `src/main/resources/application-site.yml`, `src/main/resources/schema.sql`, `service/HizSiniri.java`,
  `service/ZiyaretciTemizlikService.java`, `config/SiteZamanlama.java`, `repo/SaglikRepo.java`, `pom.xml`
  (Spring Boot 3.5.16).
