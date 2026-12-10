---
hafta: 4
gun: 2
baslik: "ArchUnit ile katman testi (Java)"
---

## Ders

### Bugün ne öğreneceksin?
Dün "kuralı otomatik denetime bağla" dedik. Bugün bunu Java'da gerçekten yapacaksın: **ArchUnit** ile mimari kuralı normal bir birim testi hâline getireceksin. İş bitince katman diyagramın duvarda asılı bir resim değil, `./mvnw verify` her çalıştığında sınanan bir **çit** olacak.

### Temel kavramlar
- **ArchUnit:** Java kodunun **yapısını** test eden kütüphane. Normal testler davranışı ("2+2=4 mü?") sınar; ArchUnit yapıyı ("web katmanı repo'ya erişiyor mu?") sınar. JUnit ile aynı yerde, test kapsamında (test scope) çalışır.
- **Katman (layer):** benzer sorumluluğu taşıyan paketler kümesi. Bu projede: `types` → `config` → `repo` → `service` → `ai` → `web` / `mcp` (MCP sunucusu: başka ajanların bu uygulamanın araçlarını çağırabilmesi için kurulur; MCP, Model Context Protocol).
- **Katman yönü:** bağımlılığın hangi yöne akabileceği. Üst katman alta bakar; alt katman üstü **tanımaz**.
- **Döngüsel bağımlılık (cycle):** A paketi B'ye, B de A'ya bağımlıysa oluşan halka. Test etmeyi, taşımayı ve anlamayı zorlaştırır; ajanın da bağlamını şişirir.
- **`layeredArchitecture()`:** katman yönünü zorlayan ArchUnit kuralı.
- **`slices().beFreeOfCycles()`:** paketleri dilimlere bölüp aralarındaki bağımlılık grafiğinde döngü arayan kural.
- **Bloklayıcı kapı (blocking gate):** kırmızı yandığında birleştirmeyi (merge) durduran kontrol.

### Somut örnek
Bu projede kural `src/test/java/tr/velzon/aiogretmen/MimariTestleri.java` içinde duruyor. Çekirdeği şudur:

```java
@ArchTest
static final ArchRule katman_kurali = layeredArchitecture()
        .consideringOnlyDependenciesInLayers()
        .withOptionalLayers(false)
        .layer("Types").definedBy("..aiogretmen.types..")
        .layer("Repo").definedBy("..aiogretmen.repo..")
        .layer("Service").definedBy("..aiogretmen.service..")
        .layer("Web").definedBy("..aiogretmen.web..")
        .whereLayer("Web").mayNotBeAccessedByAnyLayer()
        .whereLayer("Repo").mayOnlyBeAccessedByLayers("Service", "Ai");

@ArchTest
static final ArchRule dongusuz = slices()
        .matching("tr.velzon.aiogretmen.(*)..")
        .should().beFreeOfCycles();
```

Okuması sandığından kolay: önce hangi paketin hangi katman olduğunu **tanımlarsın** (`layer(...).definedBy(...)`), sonra kimin kime erişebileceğini **söylersin** (`whereLayer(...)`). `mayNotBeAccessedByAnyLayer()` "bu en üst katmandır, kimse ona bakamaz" demektir.

Kuralın yasak bir bağımlılığı nasıl yakaladığını adım adım izle: Web katmanı Service'i atlayıp doğrudan Repo'ya gidiyor.

```sahne
baslik: Yasak bir bağımlılık derlemede nasıl yakalanır?
onek: katman
---
<svg viewBox="0 0 640 320" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="ArchUnit katman testi: Web, Service ve Repo katmanları tanımlanır, izinli yön Web'den Service'e, Service'ten Repo'ya akar, Repo'ya yalnız Service erişebilir, bir denetleyici Repo'yu doğrudan çağırır, mvnw verify bunu ihlal olarak yakalar ve test kırmızı yanar, ihlal borç listesine kaydedilir">
  <defs>
    <marker id="katman-ok" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#5D7789"/></marker>
    <marker id="katman-ok-y" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#25804C"/></marker>
    <marker id="katman-ok-k" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#BE4433"/></marker>
  </defs>
  <text x="320" y="24" text-anchor="middle" font-size="13" font-weight="700" fill="#1C3247" font-family="system-ui">ArchUnit katman testi: Web, Repo'ya doğrudan gidemez</text>

  <g id="katman-adim-1">
    <rect x="70" y="50" width="180" height="50" rx="8" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
    <text x="160" y="71" text-anchor="middle" font-size="11" font-weight="700" fill="#186399" font-family="system-ui">Web</text>
    <text x="160" y="88" text-anchor="middle" font-size="9" fill="#1C3247" font-family="ui-monospace, monospace">..siparis.web..</text>
    <rect x="70" y="130" width="180" height="50" rx="8" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
    <text x="160" y="151" text-anchor="middle" font-size="11" font-weight="700" fill="#186399" font-family="system-ui">Service</text>
    <text x="160" y="168" text-anchor="middle" font-size="9" fill="#1C3247" font-family="ui-monospace, monospace">..siparis.service..</text>
    <rect x="70" y="210" width="180" height="50" rx="8" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
    <text x="160" y="231" text-anchor="middle" font-size="11" font-weight="700" fill="#186399" font-family="system-ui">Repo</text>
    <text x="160" y="248" text-anchor="middle" font-size="9" fill="#1C3247" font-family="ui-monospace, monospace">..siparis.repo..</text>
  </g>

  <g id="katman-adim-2">
    <line x1="160" y1="101" x2="160" y2="126" stroke="#25804C" stroke-width="1.6" marker-end="url(#katman-ok-y)"/>
    <line x1="160" y1="181" x2="160" y2="206" stroke="#25804C" stroke-width="1.6" marker-end="url(#katman-ok-y)"/>
    <text x="170" y="118" text-anchor="start" font-size="9" fill="#25804C" font-family="system-ui">izinli yön</text>
    <text x="170" y="198" text-anchor="start" font-size="9" fill="#25804C" font-family="system-ui">izinli yön</text>
  </g>

  <g id="katman-adim-3">
    <rect x="62" y="203" width="196" height="64" rx="10" fill="none" stroke="#C77A17" stroke-width="1.8" stroke-dasharray="6 4"/>
    <rect x="330" y="44" width="298" height="76" rx="8" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.5"/>
    <text x="344" y="64" text-anchor="start" font-size="9.5" fill="#1C3247" font-family="ui-monospace, monospace">.whereLayer("Repo")</text>
    <text x="344" y="80" text-anchor="start" font-size="9.5" fill="#1C3247" font-family="ui-monospace, monospace">.mayOnlyBeAccessedByLayers("Service")</text>
    <text x="344" y="102" text-anchor="start" font-size="9.5" font-weight="700" fill="#A86300" font-family="system-ui">Repo'ya yalnız Service erişebilir</text>
    <line x1="328" y1="96" x2="262" y2="218" stroke="#C77A17" stroke-width="1.2" stroke-dasharray="3 3"/>
  </g>

  <g id="katman-adim-4">
    <path d="M68,75 C26,75 26,235 64,235" fill="none" stroke="#BE4433" stroke-width="1.8" stroke-dasharray="5 4" marker-end="url(#katman-ok-k)"/>
    <rect x="330" y="132" width="298" height="52" rx="8" fill="#FBE9E6" stroke="#BE4433" stroke-width="1.5"/>
    <text x="344" y="152" text-anchor="start" font-size="9.5" font-weight="700" fill="#BE4433" font-family="system-ui">Yeni kod: SiparisController, iptal ucu</text>
    <text x="344" y="171" text-anchor="start" font-size="9.5" fill="#1C3247" font-family="ui-monospace, monospace">siparisRepository.findById(id)</text>
  </g>

  <g id="katman-adim-5">
    <rect x="330" y="204" width="140" height="56" rx="8" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
    <text x="400" y="227" text-anchor="middle" font-size="10.5" font-weight="700" fill="#186399" font-family="ui-monospace, monospace">./mvnw verify</text>
    <text x="400" y="245" text-anchor="middle" font-size="9" fill="#1C3247" font-family="system-ui">ArchUnit tarar</text>
    <line x1="472" y1="217" x2="482" y2="217" stroke="#BE4433" stroke-width="1.6" marker-end="url(#katman-ok-k)"/>
    <rect x="486" y="204" width="142" height="26" rx="13" fill="#FBE9E6" stroke="#BE4433" stroke-width="1.5"/>
    <text x="557" y="221" text-anchor="middle" font-size="10" font-weight="700" fill="#BE4433" font-family="system-ui">KIRMIZI</text>
    <text x="557" y="246" text-anchor="middle" font-size="9" fill="#BE4433" font-family="system-ui">ihlal: Web → Repo</text>
    <text x="557" y="259" text-anchor="middle" font-size="9" fill="#1C3247" font-family="system-ui">birleştirme durur</text>
  </g>

  <g id="katman-adim-6">
    <rect x="70" y="280" width="558" height="30" rx="8" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
    <text x="349" y="299" text-anchor="middle" font-size="9.5" fill="#25804C" font-family="system-ui">Kural gevşetilmez: ihlal tech-debt-tracker.md'ye yazılır, çağrı SiparisService'e taşınır</text>
  </g>
</svg>
---
1. **Katmanları tanımla:** `layer(...).definedBy(...)` her paketi bir katmana bağlar: `..siparis.web..` Web, `..siparis.service..` Service, `..siparis.repo..` Repo olur.
2. **İzinli yön:** Üst katman alta bakar: Web, Service'i; Service de Repo'yu çağırır. Alt katman üstü tanımaz.
3. **Kuralı söyle:** `whereLayer("Repo").mayOnlyBeAccessedByLayers("Service")` Repo'nun çevresine bir çit çeker; oraya yalnız Service girebilir.
4. **Yasak bağımlılık:** `SiparisController` iptal ucunda Service'i atlar ve `SiparisRepository.findById` çağrısını doğrudan yapar. Derleyici buna itiraz etmez, kod derlenir.
5. **Derleme yakalar:** `./mvnw verify` içindeki ArchUnit testi bağımlılıkları tarar, Web → Repo erişimini ihlal olarak listeler ve kırmızı yanar. Bloklayıcı kapı (blocking gate) birleştirmeyi durdurur.
6. **Kuralı gevşetme:** İhlal `docs/tech-debt-tracker.md`'ye yazılır, çağrı planlı biçimde `SiparisService`'e taşınır. Testi `@Disabled` yapmak, kuralı hiç yazmamakla aynı kapıya çıkar.
```

Küçük ama kritik bir ayrıntı: `withOptionalLayers(false)`. Bu satır, tanımlanan bir katman **boş kalırsa** testi kırmızıya çevirir. Neden önemli? Biri paketi yeniden adlandırırsa (`repo` → `repository`), katman boşalır; bu satır olmasa kural sessizce **her şeyi geçirir** ve sen hâlâ korunduğunu sanırsın. Sessizce geçen bir kural, olmayan bir kuraldan daha tehlikelidir.

Bu dosyada başka çitler de var: `claude_yalniz_ai_paketinden` (LLM, yani büyük dil modeli çağrısı yalnız `ai/` paketinden yapılır), `mcp_llmsiz` (MCP katmanı LLM kullanan servislere bağlanamaz, ADR-0009) ve `types_bagimsiz`. Hepsi aynı mantığın farklı kurallara uygulanmış hâlidir.

### Sık yapılan hata
İlk çalıştırmada **kırmızı** almak normaldir; mevcut kodda birikmiş ihlaller vardır. Buradaki tuzak, kuralı ihlallere uydurmaktır: erişimi gevşetmek, katmanı silmek, testi `@Disabled` yapmak. Bu, kuralı yazmamış olmakla aynı kapıya çıkar. Doğru refleks: kuralı **doğru hâliyle bırak**, ihlalleri listele, `docs/tech-debt-tracker.md`'ye kaydet ve planlı biçimde kapat. İkinci tuzak, ArchUnit'i uygulama kapsamına (main scope) eklemektir; ArchUnit yalnız **test** kapsamına girer, ürün koduyla dağıtılmaz.

### Görevlere geçmeden önce
Sırayla git: önce bağımlılığı test kapsamına ekle, sonra kuralı yaz ve çalıştır; ihlaller listelensin. Bugün ihlalleri **düzeltmeyeceksin**, yalnız kaydedeceksin; bunlar sonraki günlerin planlı işidir. Yarın aynı fikrin Python'daki karşılığını (import-linter) göreceksin ve araç değişse bile ilkenin değişmediğini fark edeceksin.

## Görevler
- [ ] ArchUnit bağımlılığını test kapsamına (test scope) ekle
  > Yeni bağımlılık olduğu için önce kısa bir ADR yazıldı: docs/adr/0002-archunit.md
  > pom.xml: groupId com.tngtech.archunit, artifactId archunit-junit5, scope test
  > Kontrol: ./mvnw dependency:tree çıktısında archunit-junit5 yalnız test kapsamında görünüyor.
- [ ] Katman testini yaz ve çalıştır; ihlaller listelensin
  > Katmanlar: Web (..siparis.web..), Service (..siparis.service..), Repo (..siparis.repo..)
  > Kural: Web'e hiçbir katman erişemez; Repo'ya yalnız Service erişebilir. withOptionalLayers(false) ile boş katman da kırmızı.
  > ./mvnw -Dtest=MimariTestleri test: kırmızı, 2 ihlal
  > İhlal 1: SiparisController → SiparisRepository (iptal ucunda findById)
  > İhlal 2: RaporController → StokRepository
- [ ] İhlalleri tech-debt-tracker.md'ye kaydet (henüz düzeltmeden)
  > 4. SiparisController iptal ucunda SiparisRepository'yi doğrudan çağırıyor; çağrı SiparisService'e taşınacak.
  > 5. RaporController stok raporunu StokRepository'den okuyor; StokService'e rapor metodu eklenecek.
  > İkisinde de: bulunduğu tarih, yakalayan test (katman_kurali) ve "kural gevşetilmedi" notu.
