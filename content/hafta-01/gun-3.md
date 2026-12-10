---
hafta: 1
gun: 3
baslik: "Ajan okunabilirliği (agent legibility)"
---

## Ders

### Bugün ne öğreneceksin?
Bugün tek bir cümleyi kavrayacaksın: **ajanın çalışırken önündeki metinde (bağlamında) göremediği bilgi, fiilen yoktur.** Bu ilke, dün öğrendiğin guide ve sensor'ların önkoşuludur: repoda yazılı olmayan bir guide, guide sayılmaz. Kavramın adı **ajan okunabilirliği**.

### Temel kavramlar
- **Bağlam (context):** ajanın o an önünde duran metnin tamamı: senin isteğin, okuduğu dosyalar, kurallar, buraya kadarki konuşma. Ajanın "gördüğü" tek yer burasıdır; bağlamın dışı onun için karanlıktır.
- **Ajan okunabilirliği (agent legibility):** bir bilginin ajan tarafından bulunabilir ve okunabilir olması. Ölçüsü basit: bilgi depoda, düz metin/markdown olarak duruyor mu?
- **Artefakt (artifact):** repoya kaydedilmiş (commit edilmiş), sürüm takibi yapılan somut dosya. Konuşma artefakt değildir; markdown dosyası artefakttır.
- **Kurumsal örtük bilgi (tribal knowledge):** yalnız insanların kafasında ve sohbetlerde yaşayan, hiçbir yere yazılmamış bilgi. Ekip büyüdükçe en pahalı kayıp kalemi budur.

### Somut örnek
Bu depoda gerçek bir karar var: model erişimi, Claude modellerini üreten Anthropic'in kendi API'si yerine **OpenRouter** üzerinden yapılıyor. OpenRouter, birçok model sağlayıcısına tek anahtarla erişim veren aracı bir servistir. Karar bir konuşmada alındı. İki senaryoyu karşılaştır:
- **Yazılmasaydı:** Ajan yapılandırmada `base-url: https://openrouter.ai/api` satırını görür, "bu garip, resmi Anthropic başlangıç paketine (starter) geçireyim" der ve **iyi niyetle** kararı bozar. Sen fark edene kadar karar bozuk kalır; fark edince ajana yeniden anlatırsın, ama sonraki oturumda yine bozar.
- **Yazıldığı için:** Karar `docs/adr/0004-openrouter-saglayici.md` dosyasında yazılı duruyor: bağlamı ("tek anahtarla çok sağlayıcı, harcama limiti"), kararın kendisi, elenen alternatif ve artı/eksi sonuçlarıyla birlikte. Ajan dosyayı okur, kararın **gerekçesini** görür ve bozmaz; gerçekten değişmesi gerekiyorsa yeni bir karar kaydı önerir.

Sınama cümlesi şu: *"Üç ay sonra işe girecek birine bu bilgi görünür mü?"* Cevap hayırsa ajana da görünmez. Bu deponun `AGENTS.md` dosyası da aynı ölçütü kural olarak kullanır: anlamlı bir iş bitince geliştirici o işi not olarak yazar. Neyin yazmaya değer olduğunu şu soru belirler: *"3 ay sonraki okuyucu bunu bilmek ister mi?"* Bir farka dikkat et: bu kural, notun geliştiricinin git dışındaki kişisel not kasasına (Obsidian adlı not uygulamasına) yazılmasını ister. O not geliştiricinin kendi hafızası içindir; ajanın bilmesi gereken kural ve kararlar yine repoya (`AGENTS.md`, `docs/adr/`) yazılır.

### Sık yapılan hata
Üç tuzak var, üçü de yaygın:
- **"Prompt'a yapıştırırım."** Bilgiyi her seferinde isteğin içine kopyalamak tek seferlik bir yamadır: unutulur, sürümlenmez, ekip arkadaşına geçmez, ölçeklenmez. Kalıcı bilgi prompt'a değil **repoya** gider.
- **"Ajan nasılsa bulur."** Ajan yalnız kendisine verilen ya da depoda arayabildiği yerlerde arar. Slack, e-posta, toplantı kaydı ve senin hafızan bu yerlerin dışındadır.
- **Yazmak ama yanlış yazmak.** Bayat bir belge hiç olmamasından kötüdür, çünkü ajan ona güvenir ve yanlış bilgiyi yetkili sanır. (Bu tuzağın panzehri Hafta 2'nin son gününde.)

Bir de tersi: bu ilke "her şeyi yaz" demek değildir. Yazılacak olan **kararlar ve gerekçeleri**dir; kodun kendisinden okunabilen şeyi tekrar yazmak yalnızca bakım yükü üretir.

### Görevlere geçmeden önce
Aşağıdaki iki görev ilkeyi doğrudan uygulatır: önce yalnız insanların aklında ya da sohbetlerde kalan üç kritik bilgiyi bulacaksın (bunları bulmanın en kolay yolu, yeni gelen birine ilk hafta ne anlattığını hatırlamaktır), sonra bir tanesini gerçekten markdown'a çevirip repoya koyacaksın. Yazma alışkanlığı, bunu bir kez gerçekten yapınca başlar.

## Görevler
- [ ] Kendi ekibinde (ya da bildiğin bir projede) 'sadece Slack/kafalarda yaşayan' 3 kritik bilgiyi tespit et
  > Ödeme sağlayıcısı zaman aşımına düşerse sipariş "ödendi" sayılmaz; durum sonradan sorgulanır. Yalnız ödeme işini yazan kişi biliyor.
  > Stok düşme ve sipariş kaydı aynı transaction (işlem bütünlüğü) içinde olmalı; bir kez Slack'te konuşuldu.
  > Yerelde ödeme sağlayıcısının test hesabı kullanılır; hangi ortam değişkeninin ayarlanacağını yalnız iki kişi biliyor.
- [ ] Bunlardan 1 tanesini markdown'a çevirip repoya koy
  > Dosya: docs/odeme-akisi.md
  > Durum: ödeme sağlayıcısı bazen cevap vermeden bağlantıyı kesiyor.
  > Kural: zaman aşımında sipariş "ödeme bekliyor" durumunda kalır, sonuç sağlayıcıdan sonradan sorgulanır.
  > Gerekçe: körlemesine yeniden deneme müşteriden iki kez para çekebilir.
  > README.md'ye tek satır bağ eklendi: "Ödeme akışını değiştirmeden önce docs/odeme-akisi.md'yi oku"
