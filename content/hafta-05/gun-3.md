---
hafta: 5
gun: 3
baslik: "Modülerlik: cohesion, coupling, connascence"
---

## Ders

### Bugün ne öğreneceksin?
Bugün "bu kodu değiştirmek korkutucu" duygusunun teknik adını koyacaksın. İki parçanın **neden** birbirine bağlı olduğunu adlandırmayı ve o bağı **zayıflatmayı** öğreneceksin. Hedef, aşağıda göreceğin dokuz bağ türünü ezberlemek değil; bir bağa bakıp "bu ucuz mu, pahalı mı?" diyebilmek.

### Temel kavramlar
- **Modül (module):** Birlikte duran kod parçası: bir sınıf, bir paket ya da bir servis. Bu projede `service`, `repo`, `ai` birer modüldür.
- **Cohesion (uyum, iç tutarlılık):** Bir modülün parçalarının **aynı işe** hizmet etmesi. Yüksek cohesion iyidir. Benzetmesi: mutfak çekmecesinde yalnız çatal-bıçak olması.
- **Coupling (bağlaşım):** İki modülün birbirine bağlılığı. Düşük coupling iyidir; çünkü iki modül sıkı bağlıysa birini değiştirirken ötekini de değiştirmek zorunda kalırsın.
- **Connascence (birlikte-değişim):** Latince *con* ("birlikte") + *nasci* ("doğmak"). Benzetmesi: **üç ayak yarışı**. İki kişinin birer bacağı bağlıdır; biri adımını değiştirirse öteki de **aynı anda** değiştirmek zorundadır, yoksa ikisi de yere kapaklanır. Kodda karşılığı: *iki parçadan birini değiştirdiğinde ötekini de değiştirmek zorundaysan, aralarında connascence vardır.*

> **Coupling ile farkı:** coupling sadece "bağlılar mı?" der (var/yok). Connascence "**nasıl** bağlılar ve bu bağ **ne kadar tehlikeli**?" der. Yani connascence, coupling'in ölçü birimidir.

Bir bağı değerlendirirken sorman gereken **üç soru**:
1. **Güç (strength): bağı kırmak ne kadar zor?** Ad (Name) bağını kırmak kolaydır (yeniden adlandır, derleyici bulur). Yürütme sırası (Execution) bağını kırmak zordur (hiçbir araç uyarmaz, hata canlı ortamda ortaya çıkar).
2. **Derece (degree): kaç yeri etkiliyor?** 2 sınıfı mı, 40 sınıfı mı?
3. **Yerellik (locality): taraflar birbirine ne kadar yakın?** Aynı sınıf içindeki güçlü bir bağ **çoğu zaman sorun değildir**; farklı paketler arasındaki *aynı* bağ **pahalıdır**, çünkü değişiklik birçok dosyaya yayılır.

Connascence kavramını ortaya atan yazılımcı Meilir Page-Jones'un tanımladığı dokuz tür ikiye ayrılır. Ezberlemen gereken tek şey bu ayrımdır:
- **Statik** (kodda görülür): Ad (Name), Tip (Type), Anlam/Uzlaşı (Meaning), Konum (Position), Algoritma (Algorithm). Kodu okuyarak ya da araçla (derleyici, IDE, ArchUnit) **bulunabilirler**; Ad ya da Tip bağını bozarsan çoğu zaman derleme ya da test kırmızı yanar → *ucuz hata.* Ama her statik bağı derleyici yakalamaz: aşağıdaki Konum örneğinde aynı tipteki iki parametrenin yeri değişir ve kod sessizce yanlış hesaplar.
- **Dinamik** (yalnız çalışma anında ortaya çıkar): Yürütme sırası (Execution), Zamanlama (Timing), Değer (Value), Kimlik (Identity). Derleyici susar, IDE susar; hata **canlı ortamda, günler sonra** ortaya çıkar → *pahalı hata.*

Kural hep aynı: **bağı zayıflat ve yerelleştir; dinamik bağı statik bağa çevir.**

### Somut örnek
**1) Konum (Position) bağını Ad (Name) bağına çevirmek (statik ama gereksiz güçlü bir bağ):**

```java
// ÖNCE: anlam SIRAYA gömülmüş
public int kampanyaHesapla(int tutar, int indirimYuzdesi, int taksit) { ... }
kampanyaHesapla(1000, 20, 3);   // "20" ne? indirim mi, taksit mi?
```
Yarın imzada `indirimYuzdesi` ile `taksit` yer değiştirirse çağıran taraf **derlenmeye devam eder** (üçü de `int`) ama **sessizce yanlış hesaplar**. Çözüm, alanları adla taşıyan bir kurucu (builder) kullanmaktır:

```java
kampanyaHesapla(new KampanyaIstegi.Kurucu()
        .indirimYuzdesi(20)   // sırayı bilerek karıştırdım…
        .tutar(1000)
        .taksit(3)
        .yap());              // …sonuç DEĞİŞMEZ. Sıra artık bir bağ değil.
```
Bağ **yok olmadı**: iki taraf hâlâ `indirimYuzdesi` adında uzlaşıyor. Ama artık adı değiştirirsen IDE'nin "rename" (yeniden adlandırma) işlemi **her çağıran yeri** sana gösterir. *(Java'da isimli parametre yoktur; en yakın karşılık bu kurucu desenidir.)*

**2) Yürütme sırası (Execution) bağı (dinamik, yani sessiz):**

```java
// ÖNCE: iki çağrının SIRASI gizli bir sözleşme
ogretmenAi.baglamYukle(ogrenciId);
String cevap = ogretmenAi.soruSor("Connascence nedir?");

// SONRA: sıra bağını İMKÂNSIZ kıl, bağlamı argüman yap
String cevap = ogretmenAi.soruSor(baglam, "Connascence nedir?");
```
Önceki hâlde biri satırların yerini değiştirirse hiçbir şey kırmızı yanmaz; model öğrenciyi tanımadan cevap verir ve hatayı haftalar sonra "AI saçmalıyor" şikâyetiyle bulursun. Sonraki hâlde bağlamı unutmak bir **derleme hatası**dır. Yaptığın şeyin adı: **gizli sözleşmeyi metot imzasına taşımak.**

### Sık yapılan hata
- **Bağı yok etmeye çalışmak.** Amaç bağı silmek değil; **görünür ve ucuz** hâle getirmektir. Sıfır bağlı modüller birbiriyle konuşamaz.
- **Dokuz türü ezberleyip üç soruyu sormamak.** Türün adı önemli değil; güç/derece/yerellik önemli.
- **Uzak bağı normal saymak.** Aynı sınıf içindeki güçlü bağ zararsızdır; paketler arasındaki aynı bağ ise ekibi kilitler.

### Görevlere geçmeden önce
Bu kavramlar Hafta 4'teki ArchUnit testlerinin "neden"idir: `MimariTestleri` aslında paketler arası bağların **yönünü** sabitler. Düşük coupling ajana da öngörülebilir bir yapı verir: bir dosyayı değiştiren ajan, başka nerelerin etkileneceğini kolayca kestirir (Hafta 1'deki katman kuralı bunun örneğiydi). İkinci görevde bir örnek bulurken şu soruyu sor: *"Bu iki dosyadan birini değiştirdiğimde ötekini de açmak zorunda kalıyor muyum? Bunu bana kim söylüyor: derleyici mi, canlı ortam mı?"*

## Görevler
- [ ] Türkçe çalışma metnini oku ("Bu haftanın kaynakları" kutusundan)
- [ ] Kod tabanında 1 yüksek-coupling örneği bul; connascence türünü adlandır (yukarıdaki listeden) ve statik mi dinamik mi olduğunu söyle
  > Örnek: SiparisService durumu "ODENDI" metniyle yazıyor, ayrı paketteki StokService aynı metni karşılaştırıp stoğu düşüyor.
  > Tür: Anlam/Uzlaşı (Meaning); iki taraf "ODENDI" metninin ne demek olduğunda anlaşmak zorunda.
  > Statik: kodu okuyarak bulunur, ama metindeki bir yazım hatasını derleyici yakalamaz. Bağ iki paket arasında, yani uzak.
  > Zayıflatma: durumu ortak bir SiparisDurumu enum'una taşımak; bağ Ad (Name) bağına döner, IDE her kullanımı gösterir.
