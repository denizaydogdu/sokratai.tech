---
hafta: 9
gun: 2
baslik: "Port ve adapter'lar"
---

## Ders

### Bugün ne öğreneceksin?
Dün "oklar içeri baksın" dedik. Bugün bunun **nasıl** yapıldığını öğreneceksin: port (kapı) ve adapter (bağdaştırıcı). Günün sonunda incoming ile outgoing port'u karıştırmadan ayırabilecek ve "bağımlılığı tersine çevirmek" cümlesinin kodda karşılığını gösterebileceksin.

### Temel kavramlar
Elektrikli tıraş makineni düşün: cihazın tek bir standart fişi vardır, ama priz ülkeye göre değişir. Cihazı değiştirmezsin, araya bir adaptör takarsın.

- **Cihaz = domain.** Değişmemesi gereken değerli kısım.
- **Fiş = PORT = arayüz (interface).** Dış dünyaya sunulan tek, sabit şekil.
- **Priz = dış dünya.** Veritabanı, web çatısı, ödeme sağlayıcısı: hepsi değişken.
- **Adaptör = ADAPTER.** Aradaki şekil farkını kapatan parça.

Kilit fikir: cihaz prizin şeklini **bilmez**, bilmemesi de gerekir. Bilseydi her yeni ülke için cihazı yeniden üretmen gerekirdi.

İki port türü vardır ve yönleri zıttır:

1. **Incoming port (içeri gelen / driving):** bir iş kuralı arayüzüdür ("para transferi yap"). Domain onu **uygular**, dışarıdaki web adapter **çağırır**. Sorusu: "Bu uygulama ne yapabilir?"
2. **Outgoing port (dışarı giden / driven):** bir altyapı ihtiyacı arayüzüdür ("hesabı kaydet"). Domain onu **çağırır**, persistence adapter **uygular**. Sorusu: "Bu uygulamanın dışarıdan neye ihtiyacı var?"

İkisi de domain'in içinde tanımlanır. Outgoing port'un domain'de durması şaşırtıcı gelebilir; işin püf noktası tam da budur.

```java
// INCOMING PORT: domain paketinde. "Uygulama NE yapabilir?"
public interface ParaTransferiUseCase {
    boolean transferEt(Long kaynak, Long hedef, long kurus);
}

// OUTGOING PORT: bu da domain paketinde! İhtiyacı domain tanımlar.
public interface HesapKaydetPort {
    void kaydet(Hesap hesap);
}

// DOMAIN (cihaz): incoming'i UYGULAR, outgoing'i ÇAĞIRIR.
// Ne Spring'i, ne JPA'yı, ne HTTP'yi bilir; hiçbir adapter'ı import etmez.
public class ParaTransferiService implements ParaTransferiUseCase {
    private final HesapKaydetPort port;            // ARAYÜZ, sınıf değil
    public ParaTransferiService(HesapKaydetPort port) { this.port = port; }

    @Override public boolean transferEt(Long kaynak, Long hedef, long kurus) {
        // bakiye yeter mi, limit aşıldı mı: İŞ KURALI burada
        port.kaydet(guncelKaynak);                 // hangi veritabanı? BİLMİYOR
        port.kaydet(guncelHedef);
        return true;
    }
}

// WEB ADAPTER: incoming port'u ÇAĞIRIR (fişi HTTP prizine takar)
@RestController
public class WebAdapter {
    private final ParaTransferiUseCase useCase;    // ARAYÜZ
    public WebAdapter(ParaTransferiUseCase u) { this.useCase = u; }
    @PostMapping("/transfer") public ResponseEntity<Void> transfer(@RequestBody TransferIstegi i) {
        return useCase.transferEt(i.kaynak(), i.hedef(), i.kurus())
                ? ResponseEntity.ok().build() : ResponseEntity.badRequest().build();
    }
}

// PERSISTENCE ADAPTER: outgoing port'u UYGULAR. JPA burada yaşar, domain'e sızmaz.
@Component
public class JpaHesapAdapter implements HesapKaydetPort {
    private final HesapJpaRepository repo;
    public JpaHesapAdapter(HesapJpaRepository repo) { this.repo = repo; }
    @Override public void kaydet(Hesap hesap) { repo.save(HesapJpaEntity.of(hesap)); }
}
```

Okları oku: `WebAdapter` ve `JpaHesapAdapter` domain'i **import eder**; `ParaTransferiService` hiçbir adapter'ı import etmez. Ok hep aynı yönde: **adapter → domain.** Normalde iş mantığı veritabanına bağımlı olurdu (`Service → JpaRepository`); port'u domain'in içine koyup adapter'a uygulattığın an ok **tersine döner**. "Dependency Inversion" (bağımlılığın tersine çevrilmesi, SOLID'in D'si) tam olarak budur.

Yukarıdaki kodda bir transfer isteğinin içeri girip geri dönüşünü adım adım izle:

```sahne
baslik: Bir transfer isteği port ve adapter'lardan nasıl geçer?
onek: port
---
<svg viewBox="0 0 640 272" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Port ve adapter akışı: istemcinin isteği WebAdapter'a gelir, WebAdapter incoming port olan ParaTransferiUseCase arayüzünü çağırır, ParaTransferiService iş kuralını çalıştırır ve outgoing port olan HesapKaydetPort'u çağırır, JpaHesapAdapter bu portu uygulayıp veritabanına yazar, sonuç aynı yoldan 200 OK olarak döner; iki adapter da domain'i import eder">
  <defs>
    <marker id="port-ok" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#5D7789"/></marker>
    <marker id="port-ok-y" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#25804C"/></marker>
    <marker id="port-ok-m" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8 Z" fill="#4F46E5"/></marker>
  </defs>
  <text x="320" y="24" text-anchor="middle" font-size="13" font-weight="700" fill="#1C3247" font-family="system-ui">Port ve adapter'lardan geçen bir transfer isteği</text>

  <rect x="224" y="56" width="192" height="176" rx="12" fill="#E9F4EE" stroke="#25804C" stroke-width="1.5"/>
  <text x="320" y="74" text-anchor="middle" font-size="11" font-weight="700" fill="#25804C" font-family="system-ui">Domain</text>
  <text x="320" y="222" text-anchor="middle" font-size="8.5" fill="#5D7789" font-family="system-ui">Spring, JPA, HTTP bilmez</text>

  <g id="port-adim-1">
    <text x="8" y="94" text-anchor="start" font-size="8" fill="#5D7789" font-family="ui-monospace, monospace">POST /transfer</text>
    <rect x="8" y="100" width="50" height="80" rx="8" fill="#FFFFFF" stroke="#1C3247" stroke-width="1.5"/>
    <text x="33" y="144" text-anchor="middle" font-size="10" font-weight="700" fill="#1C3247" font-family="system-ui">İstemci</text>
    <line x1="60" y1="112" x2="76" y2="112" stroke="#5D7789" stroke-width="1.6" marker-end="url(#port-ok)"/>
    <rect x="80" y="86" width="84" height="108" rx="8" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
    <text x="122" y="132" text-anchor="middle" font-size="9" font-weight="700" fill="#186399" font-family="ui-monospace, monospace">WebAdapter</text>
    <text x="122" y="148" text-anchor="middle" font-size="8.5" fill="#1C3247" font-family="system-ui">adapter (in)</text>
    <text x="122" y="162" text-anchor="middle" font-size="8.5" fill="#1C3247" font-family="system-ui">HTTP burada</text>
  </g>

  <g id="port-adim-2">
    <line x1="166" y1="112" x2="180" y2="112" stroke="#5D7789" stroke-width="1.6" marker-end="url(#port-ok)"/>
    <rect x="184" y="86" width="80" height="108" rx="8" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.5"/>
    <text x="224" y="124" text-anchor="middle" font-size="9.5" font-weight="700" fill="#A86300" font-family="system-ui">Incoming</text>
    <text x="224" y="137" text-anchor="middle" font-size="9.5" font-weight="700" fill="#A86300" font-family="system-ui">port</text>
    <text x="224" y="158" text-anchor="middle" font-size="8" fill="#1C3247" font-family="ui-monospace, monospace">ParaTransferi</text>
    <text x="224" y="169" text-anchor="middle" font-size="8" fill="#1C3247" font-family="ui-monospace, monospace">UseCase</text>
  </g>

  <g id="port-adim-3">
    <line x1="266" y1="112" x2="278" y2="112" stroke="#5D7789" stroke-width="1.6" marker-end="url(#port-ok)"/>
    <rect x="280" y="86" width="80" height="108" rx="8" fill="#FFFFFF" stroke="#25804C" stroke-width="1.5"/>
    <text x="320" y="124" text-anchor="middle" font-size="8" font-weight="700" fill="#25804C" font-family="ui-monospace, monospace">ParaTransferi</text>
    <text x="320" y="135" text-anchor="middle" font-size="8" font-weight="700" fill="#25804C" font-family="ui-monospace, monospace">Service</text>
    <text x="320" y="158" text-anchor="middle" font-size="8.5" fill="#1C3247" font-family="system-ui">iş kuralı:</text>
    <text x="320" y="170" text-anchor="middle" font-size="8.5" fill="#1C3247" font-family="system-ui">bakiye, limit</text>
  </g>

  <g id="port-adim-4">
    <line x1="362" y1="112" x2="374" y2="112" stroke="#5D7789" stroke-width="1.6" marker-end="url(#port-ok)"/>
    <rect x="376" y="86" width="80" height="108" rx="8" fill="#FBF0DE" stroke="#C77A17" stroke-width="1.5"/>
    <text x="416" y="124" text-anchor="middle" font-size="9.5" font-weight="700" fill="#A86300" font-family="system-ui">Outgoing</text>
    <text x="416" y="137" text-anchor="middle" font-size="9.5" font-weight="700" fill="#A86300" font-family="system-ui">port</text>
    <text x="416" y="158" text-anchor="middle" font-size="8" fill="#1C3247" font-family="ui-monospace, monospace">HesapKaydet</text>
    <text x="416" y="169" text-anchor="middle" font-size="8" fill="#1C3247" font-family="ui-monospace, monospace">Port</text>
  </g>

  <g id="port-adim-5">
    <line x1="458" y1="112" x2="472" y2="112" stroke="#5D7789" stroke-width="1.6" marker-end="url(#port-ok)"/>
    <rect x="476" y="86" width="92" height="108" rx="8" fill="#EAF1F7" stroke="#186399" stroke-width="1.5"/>
    <text x="522" y="124" text-anchor="middle" font-size="9" font-weight="700" fill="#186399" font-family="ui-monospace, monospace">JpaHesap</text>
    <text x="522" y="136" text-anchor="middle" font-size="9" font-weight="700" fill="#186399" font-family="ui-monospace, monospace">Adapter</text>
    <text x="522" y="156" text-anchor="middle" font-size="8.5" fill="#1C3247" font-family="system-ui">adapter (out)</text>
    <text x="522" y="170" text-anchor="middle" font-size="8.5" fill="#1C3247" font-family="system-ui">JPA burada</text>
    <line x1="570" y1="140" x2="582" y2="140" stroke="#5D7789" stroke-width="1.6" marker-end="url(#port-ok)"/>
    <rect x="584" y="104" width="48" height="72" rx="6" fill="#FFFFFF" stroke="#5D7789" stroke-width="1.5"/>
    <ellipse cx="608" cy="104" rx="24" ry="6" fill="#EAF1F7" stroke="#5D7789" stroke-width="1.5"/>
    <text x="608" y="146" text-anchor="middle" font-size="8" fill="#1C3247" font-family="system-ui">Veritabanı</text>
  </g>

  <g id="port-adim-6">
    <line x1="278" y1="176" x2="268" y2="176" stroke="#25804C" stroke-width="1.6" stroke-dasharray="3 2" marker-end="url(#port-ok-y)"/>
    <line x1="182" y1="176" x2="168" y2="176" stroke="#25804C" stroke-width="1.6" stroke-dasharray="3 2" marker-end="url(#port-ok-y)"/>
    <line x1="78" y1="176" x2="62" y2="176" stroke="#25804C" stroke-width="1.6" stroke-dasharray="3 2" marker-end="url(#port-ok-y)"/>
    <text x="272" y="208" text-anchor="middle" font-size="8.5" font-weight="700" fill="#25804C" font-family="ui-monospace, monospace">true</text>
    <text x="33" y="206" text-anchor="middle" font-size="9" font-weight="700" fill="#25804C" font-family="ui-monospace, monospace">200 OK</text>
  </g>

  <g id="port-adim-7">
    <path d="M122,84 C122,46 196,40 230,54" fill="none" stroke="#4F46E5" stroke-width="1.6" stroke-dasharray="5 4" marker-end="url(#port-ok-m)"/>
    <path d="M522,84 C522,46 444,40 410,54" fill="none" stroke="#4F46E5" stroke-width="1.6" stroke-dasharray="5 4" marker-end="url(#port-ok-m)"/>
    <text x="150" y="48" text-anchor="middle" font-size="9" fill="#4F46E5" font-family="ui-monospace, monospace">import</text>
    <text x="490" y="48" text-anchor="middle" font-size="9" fill="#4F46E5" font-family="ui-monospace, monospace">import</text>
    <text x="320" y="258" text-anchor="middle" font-size="10" font-weight="700" fill="#4F46E5" font-family="system-ui">Bağımlılık oku hep adapter'dan domain'e</text>
  </g>
</svg>
---
1. **İstek gelir:** İstemcinin `POST /transfer` isteği `WebAdapter`'a ulaşır. HTTP ayrıntısı yalnız bu adapter'da kalır.
2. **Incoming port:** `WebAdapter` bir sınıfı değil, `ParaTransferiUseCase` arayüzünü çağırır. Bu port "Uygulama ne yapabilir?" sorusunun cevabıdır.
3. **Domain uygular:** `ParaTransferiService` bu arayüzü uygular ve iş kuralını çalıştırır: bakiye yeter mi, limit aşıldı mı?
4. **Outgoing port:** Domain, hesabı kaydetmek için kendi içinde tanımlı `HesapKaydetPort` arayüzünü çağırır. Arkada hangi veritabanı olduğunu bilmez.
5. **Adapter uygular:** `JpaHesapAdapter` bu portu uygular ve hesabı JPA ile veritabanına yazar. JPA domain'e sızmaz, bu adapter'da kalır.
6. **Cevap geri döner:** `transferEt` `true` döner; `WebAdapter` bunu `200 OK` cevabına çevirip istemciye yollar.
7. **Okların yönü:** İki adapter da domain'i import eder, domain hiçbir adapter'ı import etmez. Bağımlılık oku hep adapter'dan domain'e bakar: tersine çevirme budur.
```

### Somut örnek (bu proje)
- **Port:** `ai/AnlamArama` arayüzü: `indexle`, `benzerleri(sorgu, k)`, `temizle`, `sayac`. "Anlam araması" ihtiyacının şekli budur.
- **Adapter:** `ai/SpringAiAnlamArama implements AnlamArama`. Spring AI'nın `VectorStore`, `EmbeddingModel`, `Document` tipleri **yalnız burada** yaşar.
- **Cihaz:** `service/KitapService` sadece `AnlamArama` arayüzünü ve `NotParcasi`/`BenzerNot` tiplerini görür; anlam vektörlerinin saklandığı vektör deposunun `SimpleVectorStore` mu yoksa yarın pgvector mı olduğunu bilmez. ADR-0005 bunu açıkça yazar: depo değişirse "`AnlamArama` arayüzü sayesinde service değişmez". Prizi değiştirmek = yeni adapter yazmak. Dürüst bir not: bu projede `AnlamArama` portu domain'de değil, adapter'la aynı `ai/` paketinde durur ve `service` bu pakete bağımlıdır; yani tersine çevirme arayüz düzeyinde vardır (service Spring AI tiplerini görmez), paket düzeyinde yoktur. Aşağıdaki "sık yapılan hata"nın küçük bir örneği budur; tam biçimde port, onu kullanan `service` tarafında tanımlanırdı.

### Sık yapılan hata
Outgoing port'u adapter paketine koymak: o an ok tersine döner ve tersine çevirme (inversion) kaybolur. Port **domain'in içinde** durmalıdır. İkinci hata: her sınıfa arayüz üretip "port yaptım" sanmak; port bir sınırdır, süs değil. Üçüncüsü: domain sınıfına `@Entity` ya da `@RestController` iliştirmek; o zaman cihaz prizin şeklini öğrenmiş olur.

### Görevlere geçmeden önce
Şunu aklında tut: port varsa test bedavadır. Gerçek veritabanı yerine `class SahteHesapAdapter implements HesapKaydetPort` yazıp içine bir `Map` koyarsın; testler milisaniyede koşar ve iş kuralını ölçer, altyapıyı değil. Kâğıt üstünde bölerken her kutunun altına "bunu kim çağırıyor, kim uyguluyor?" diye yaz.

**Derinleşmek istersen:** "Bu haftanın kaynakları" kutusundaki **Canlıda LLM** metninin §4 "AI gateway: giden port'un adaptörü" bölümü, bugünkü outgoing port'un bu projedeki bir başka örneğini gösterir: servisler yalnız `ai/OgretmenAiClient` arayüzünü görür, Spring AI ve sağlayıcı ayrıntısı ise adaptörde (`ai/SpringAiOgretmenClient`) kalır. Aynı kutudaki **Araç Çağrısı Güvenilirliği** metninin §3 "Yeniden deneme sınıfları: önce sınıflandır, sonra dene" bölümü de adaptör sınırında hata alınınca ne olacağını anlatır: dışarı giden bir çağrıyı yeniden denemeden (retry) önce onun güvenli bir okuma mı, idempotency anahtarlı (idempotency key: "aynı iş iki kez yapılmaz" güvencesi) bir yazma mı, yoksa güvensiz bir yazma mı olduğunu bilmen gerekir. İkisi de isteğe bağlıdır; kâğıt üstünde bölerken "bu adaptör hata alırsa ne olur?" diye de sormak istersen işine yarar.

## Görevler
- [ ] Kitabın örnek yapısını (buckpal) incele
  > adapter/in/web: SendMoneyController, SendMoneyUseCase arayüzünü çağırıyor (incoming port'un kullanıcısı)
  > port/out: LoadAccountPort ve UpdateAccountStatePort, domain'in dışarıdan ihtiyacını tanımlıyor
  > adapter/out/persistence: AccountPersistenceAdapter iki outgoing port'u da uyguluyor, JPA yalnız burada
  > Sipariş servisime çıkarım: SiparisOlusturUseCase, StokSorgulaPort ve OdemeAlPort aynı kalıba oturur
- [ ] Küçük bir modülü port/adapter yapısına taslak olarak böl (kâğıt üstünde)
  > Modül: sipariş oluşturma
  > Incoming port: SiparisOlusturUseCase; SiparisController çağırır, domain uygular
  > Outgoing port'lar (domain'de): SiparisKaydetPort, StokSorgulaPort, OdemeAlPort
  > Adapter'lar: JpaSiparisAdapter, StokRestAdapter, OdemeSaglayiciAdapter; her biri bir outgoing port'u uygular
  > Test: OdemeAlPort için Map tabanlı sahte adapter, iş kuralı veritabanı olmadan koşar
