---
baslik: "Terim Sözlüğü: Programın Türkçe ve İngilizce Terimleri"
yazar: "AI Öğretmen ek okuma metni: başvuru sözlüğü"
tarih: "2026-12-02"
dil: "Türkçe başvuru sözlüğü"
etiketler: 1,2,3,4,5,6,7,8,9,10,11,12
kutuphane: temeller
---

### Bu metin ne anlatıyor?
Bu metin bir **başvuru listesidir**, baştan sona okunacak bir ders değildir. Programın derslerinde ve
kaynak metinlerinde geçen terimleri Türkçe alfabe sırasıyla verir. Her satırda dört bilgi var: terimin bu
programda kullanılan biçimi, İngilizcesi, bir cümlelik sade tanımı ve terimin derslerde ilk kez önem
kazandığı hafta. Bir derste takıldığın bir kelimeyi burada bul, tanımını oku, sonra derse dön.

Başvuru metni olduğu için diyagram ve öz-sınav içermez.

## Neden bu sözlük
Program İngilizce kaynaklara dayanıyor, ama metinlerin hepsi Türkçe. Bu yüzden bir terimin hem Türkçesini
hem İngilizcesini tanıman gerekir: Türkçesi dersi anlamanı, İngilizcesi ise bir belgede, bir hata
mesajında ya da bir aracın arayüzünde aynı kavramı tanımanı sağlar. Derslerde İngilizce karşılık yalnız
ilk geçişte parantezle verilir; sonraki derslerde unuttuğun bir terimi bu liste hatırlatır.

Sözlük iki kaynaktan derlendi: yazım kılavuzunun terim tablosu (`docs/yazim-kilavuzu.md` §3) ve
`content/hafta-01` ile `content/hafta-12` arasındaki derslerde gerçekten geçen terimler.

## Nasıl okunur?
- **Terim** sütunu, programda kullanılan biçimdir. Türkçesi yerleşik olan terimler Türkçe yazılır.
  Türkçesi yapay kalan terimler (harness, prompt, token, spec gibi) İngilizce kalır ve parantez içinde kısa
  bir açıklama alır. Sıralama bu sütuna göredir.
- **İlk hafta** sütunu, terimin derslerde ilk kez bir işe yaradığı haftadır; daha önce bir yerde adı
  geçmiş olabilir. Yalnız ek okuma metinlerinde açıklanan birkaç terimde (örneğin "sınırlı bağlam") hafta,
  o metnin bağlı olduğu haftadır.
- Ürün, araç ve dosya adları (ArchUnit, AGENTS.md) çevrilmez.

## Türkçe başvuru listesi

### A
| Terim | İngilizce | Ne demek? | İlk hafta |
|---|---|---|---|
| ADR (mimari karar kaydı) | architecture decision record | Bir mimari kararı, bağlamını, değerlendirilen seçenekleri ve sonuçlarını kısa bir dosyada kayda geçiren belge. | 2 |
| AGENTS.md | AGENTS.md | Ajanın bir depoda çalışırken önce okuduğu, içindekiler tablosu gibi kısa tutulan talimat dosyası. | 2 |
| Ajan | agent | Bir dil modelinin araç çağırarak ve sonucu görerek döngü içinde kendi başına adım attığı program. | 1 |
| Ajan okunabilirliği | agent legibility | Bir kod tabanının bir ajan tarafından ne kadar kolay anlaşılıp doğru biçimde değiştirilebildiği. | 1 |
| Akış | streaming | Modelin cevabı bitirmeyi beklemeden parça parça (token token) göndermesi. | 8 |
| Akış işleme | stream processing | Sürekli gelen olayları biriktirmeden, geldikçe işleyen veri işleme biçimi. | 11 |
| Alt-domain | subdomain | Büyük bir iş alanının kendi içinde ayrılan bölgesi: çekirdek, destekleyici ya da jenerik olabilir. | 6 |
| Altın küme | golden set | Bir AI sisteminin çıktısını ölçmek için kullanılan, doğru cevabı önceden bilinen referans örnekler. | 8 |
| API | application programming interface | İki yazılımın birbirini çağırırken uyduğu tanımlı arayüz. | 1 |
| Araç çağrısı | tool call | Modelin bir işi kendisi yapmak yerine tanımlı bir aracı (fonksiyonu) parametreleriyle çağırması. | 4 |
| ArchUnit | ArchUnit | Java'da mimari kuralları (katman yönü, paket bağımlılığı) birim testi olarak yazmayı sağlayan kütüphane. | 4 |
| Aşırı mühendislik | over-engineering | İhtiyacın gerektirdiğinden büyük ve karmaşık bir çözüm kurmak. | 3 |

### B
| Terim | İngilizce | Ne demek? | İlk hafta |
|---|---|---|---|
| Bağımlılık | dependency | Bir kod parçasının ya da projenin çalışmak için başka bir parçaya veya kütüphaneye ihtiyaç duyması. | 2 |
| Bağımlılık kuralı | dependency rule | Kaynak kod bağımlılıklarının yalnız içe, yani iş mantığına doğru akması gerektiğini söyleyen kural. | 9 |
| Bağlam | context | Modele bir istekte verilen metnin tamamı: talimatlar, belgeler, konuşma geçmişi ve araç sonuçları. | 1 |
| Bağlam çürümesi | context rot | Bağlam uzadıkça modelin bağlamdaki bilgiyi ve kuralları fiilen göremez hâle gelmesi. | 2 |
| Bağlam haritası | context map | Sınırlı bağlamları ve aralarındaki ilişkileri (kim kime uyar, çeviriyi kim yapar) gösteren harita. | 6 |
| Bağlam penceresi | context window | Modelin tek bir istekte okuyabildiği en fazla token miktarı. | 1 |
| Bağlaşım | coupling | İki parçanın birbirine ne kadar bağlı olduğu, yani biri değişince ötekinin de değişmek zorunda kalma derecesi. | 5 |
| Bayat belge | stale doc | Kod değiştiği hâlde güncellenmediği için artık yanlış bilgi veren belge. | 2 |
| Beceri körelmesi | skill atrophy | İşi sürekli AI'a bırakan kişinin o beceriyi zamanla kaybetmesi. | 12 |
| Bloklayıcı kapı | blocking gate | Kontrolden geçemeyen bir değişikliğin birleştirilmesini durduran otomatik denetim. | 4 |
| Boru hattı | pipeline | Bir değişikliğin derleme, test ve dağıtım gibi adımlardan sırayla geçtiği otomatik akış. | 4 |
| Bölümleme | partitioning, sharding | Büyük bir veri kümesini parçalara ayırıp farklı makinelere dağıtmak. | 11 |
| Büyük çamur topu | big ball of mud | Net bir yapısı kalmamış, her parçanın her parçaya bağlı olduğu sistem. | 6 |

### C
| Terim | İngilizce | Ne demek? | İlk hafta |
|---|---|---|---|
| C4 modeli | C4 model | Yazılım mimarisini dört yakınlaştırma düzeyinde (sistem bağlamı, konteyner, bileşen, kod) çizme yöntemi. | 6 |
| Conway yasası | Conway's law | Bir sistemin yapısının, onu yapan ekiplerin iletişim yapısını yansıttığını söyleyen gözlem. | 6 |

### Ç
| Terim | İngilizce | Ne demek? | İlk hafta |
|---|---|---|---|
| Çalışma zamanı | runtime | Programın gerçekten çalıştığı an ve ortam; derleme zamanının karşıtı. | 4 |
| Çıkarım motoru | inference engine | Model ağırlıklarını GPU ya da CPU belleğine yükleyip istekleri sıraya koyan, toplu işleyen ve token üreten sunucu yazılımı (vLLM, llama.cpp gibi). | 8 |

### D
| Terim | İngilizce | Ne demek? | İlk hafta |
|---|---|---|---|
| Dağıtık monolit | distributed monolith | Ayrı servislere bölünmüş ama birlikte değişmek ve birlikte dağıtılmak zorunda kalan sistem. | 6 |
| Dağıtık sistem | distributed system | Ağ üzerinden haberleşen birden çok makinede çalışan sistem. | 6 |
| Dağıtım | deployment | Yazılımın çalışacağı ortama kurulup kullanıma açılması. | 3 |
| Danışma süreci | advice process | Herkesin karar verebildiği, ama önce etkilenenlere ve uzmanlara danışmak zorunda olduğu karar yöntemi. | 10 |
| Dayanıklılık | durability | Onaylanmış bir yazmanın çökme ya da elektrik kesintisinden sonra da kaybolmaması. | 11 |
| Değerlendirici | evaluator, judge | Başka bir modelin ya da ajanın çıktısını puanlayan model ya da program. | 1 |
| Değerlendirme | evaluation | Bir AI sisteminin çıktı kalitesini tekrarlanabilir ölçütlerle ölçme işi. Bu işi oluşturan tekrarlanabilir testlerin her birine eval denir (bkz. Eval). | 8 |
| Depolama motoru | storage engine | Veritabanının veriyi diske nasıl yazıp nasıl okuyacağını belirleyen iç bileşeni. | 11 |
| Devir notu | handoff | Uzun bir işi bir oturumdan ötekine ya da bir ajandan ötekine aktaran kısa özet. | 3 |
| Devre kesici | circuit breaker | Sürekli hata veren bir servise yapılan çağrıları bir süre durdurarak sistemin geri kalanını koruyan desen. | 9 |
| Domain (iş alanı) | domain | Yazılımın hizmet ettiği işin kendi dünyası: nesneleri, kuralları, rolleri ve kelimeleri. | 6 |
| Domain Storytelling | domain storytelling | İş uzmanının anlattığı somut bir olayı aynı anda resimle çizerek iş sürecini modelleme tekniği. | 3 |
| Döngüsel bağımlılık | dependency cycle | İki ya da daha çok parçanın doğrudan ya da dolaylı yoldan birbirine bağımlı olması. | 4 |

### E
| Terim | İngilizce | Ne demek? | İlk hafta |
|---|---|---|---|
| Ekip anlaşması | team agreement | Ekibin nasıl çalışacağını (inceleme, AI kullanımı, toplantı) yazıya döktüğü ortak kurallar. | 10 |
| Embedding (anlam vektörü) | embedding | Bir metnin anlamını sayılarla temsil eden vektör; anlamca yakın metinler birbirine yakın vektörler alır. | 8 |
| Eşleme | mapping | Bir sınırdan geçen veriyi bir modelin biçiminden ötekinin biçimine dönüştürmek. | 9 |
| Eval (değerlendirme testi) | eval | Bir modelin ya da prompt'un belirli bir görevde ne kadar iyi olduğunu ölçen tekrarlanabilir test; değerlendirme işinin yapı taşıdır (bkz. Değerlendirme). | 8 |

### F
| Terim | İngilizce | Ne demek? | İlk hafta |
|---|---|---|---|
| Fonksiyonel gereksinim | functional requirement | Sistemin ne yapması gerektiğini anlatan gereksinim. | 5 |
| Fonksiyonel olmayan gereksinim | nonfunctional requirement | Sistemin nasıl çalışması gerektiğini (hız, güvenlik, ölçek) anlatan gereksinim; mimari karakteristiklerin diğer adı. | 5 |
| Framework (çatı) | framework | Uygulamanın iskeletini veren ve senin kodunu kendi akışı içinde çağıran hazır yapı. | 9 |

### G
| Terim | İngilizce | Ne demek? | İlk hafta |
|---|---|---|---|
| Gecikme | latency | Bir isteğin gönderilmesiyle cevabın gelmesi arasında geçen süre. | 7 |
| Geri getirme pratiği | retrieval practice | Öğrendiğini tekrar okumak yerine hafızadan çağırarak pekiştirme yöntemi. | 6 |
| Gözlemlenebilirlik | observability | Bir sistemin iç durumunu log, metrik ve izlerden dışarıdan anlayabilme yeteneği. | 8 |
| Guardrail (koruma kuralı) | guardrail | Ajanın ya da modelin yanlış bir şey yapmasını mekanik olarak engelleyen kural ya da denetim. | 4 |
| Guide (yol gösterici) | guide | Ajanın davranışını iş başlamadan önce yönlendiren talimat, kural ya da örnek. | 1 |
| Güven sınırı | trust boundary | İki tarafın güven düzeyinin değiştiği çizgi; doğrulama bu çizginin üstünde yapılır. | 4 |
| Güvenilirlik | reliability | Sistemin hatalara ve arızalara rağmen doğru çalışmayı sürdürmesi. | 11 |

### H
| Terim | İngilizce | Ne demek? | İlk hafta |
|---|---|---|---|
| Halüsinasyon (uydurma) | hallucination | Modelin akıcı ama yanlış ya da hiçbir kaynağa dayanmayan bilgi üretmesi. | 7 |
| Harness (koşum takımı) | harness | Modelin etrafına kurulan ortamın tamamı: talimatlar, araçlar, testler ve kontroller. | 1 |
| Hash (özet değeri) | hash | Bir veriden üretilen, sabit uzunlukta ve veriyi temsil eden kısa değer. | 11 |
| Her yerde geçerli dil | ubiquitous language | İş uzmanlarının ve geliştiricilerin bir sınır içinde aynı terimleri aynı anlamla kullandığı, kodda da yaşayan dil. | 6 |
| Hexagonal mimari | hexagonal architecture | İş mantığını merkeze koyup dış dünyaya port ve adaptörlerle bağlayan mimari. | 9 |
| Hız sınırı | rate limit | Belirli bir sürede yapılabilecek istek sayısına konan üst sınır. | 5 |

### I ve İ
| Terim | İngilizce | Ne demek? | İlk hafta |
|---|---|---|---|
| İdempotent (tekrar güvenli) | idempotent | Aynı işlem birden çok kez çalıştırılsa da sonucun tek bir çalıştırmadaki gibi kalması. | 3 |
| İnce ayar | fine-tuning | Hazır bir modeli kendi verinle ek eğitimden geçirip davranışını değiştirmek. | 7 |
| İnceleme döngüsü | review loop | Üretilen işin bir inceleyici tarafından kontrol edilip düzeltilmesinin tekrar eden adımı. | 3 |
| İnceleyici ajan | reviewer agent | Başka bir ajanın işini bağımsız gözle denetleyen ajan. | 3 |
| İndeks | index | Veritabanında aramayı hızlandırmak için verinin yanında tutulan ek yapı. | 11 |
| İnsan onay noktası | human in the loop | Otomatik bir akışın kritik bir adımında insanın onayını bekleyen durak. | 7 |
| İskele | scaffolding | Modelin işini kolaylaştırmak için etrafına kurulan geçici yapı: şablon, yardımcı araç, kontrol. | 1 |
| İstemci | client | Bir servise istek gönderen taraf: tarayıcı, mobil uygulama ya da başka bir servis. | 2 |
| İş hacmi | throughput | Bir sistemin birim zamanda işleyebildiği iş miktarı. | 6 |
| İzin listesi | allowlist | Yalnız açıkça izin verilen değerlerin, komutların ya da adreslerin kabul edildiği liste. | 4 |
| İzleme | tracing | Bir isteğin servisler arasındaki yolculuğunu adım adım kaydetmek. | 6 |

### K
| Terim | İngilizce | Ne demek? | İlk hafta |
|---|---|---|---|
| Kabul kriteri | acceptance criteria | Bir işin bitmiş sayılması için sağlaması gereken, test edilebilir koşullar. | 3 |
| Kademeli açma | progressive disclosure | Bilgiyi baştan yığmak yerine gerektiği anda vermek. | 2 |
| Kapsam sınırı | scope boundary | Bir işte nelere dokunulacağını ve nelere dokunulmayacağını belirleyen çizgi. | 3 |
| Katman | layer | Kodun sorumluluğa göre ayrıldığı yatay dilim: veri erişimi, iş mantığı, web gibi. | 4 |
| Katmanlı mimari | layered architecture | Kodu üst üste dizilmiş katmanlara ayıran ve her katmanın yalnız altındakini çağırdığı mimari. | 6 |
| Kayıt sistemi | system of record | Bir verinin doğru ve yetkili kopyasının tutulduğu ana kaynak. | 2 |
| Kaynağa dayandırma | grounding | Modelin cevabını kendi hafızasına değil, verilen belgelere dayandırması. | 7 |
| Kimlik doğrulama | authentication | Karşıdaki kişinin ya da sistemin gerçekten iddia ettiği kişi olup olmadığını denetlemek. | 4 |
| Kod incelemesi | code review | Bir değişikliğin birleştirilmeden önce başka biri tarafından okunup değerlendirilmesi. | 12 |
| Konsensüs | consensus | Bir grubun herkesin onayıyla karar vermesi; dağıtık sistemlerde düğümlerin tek bir değerde anlaşması. | 10 |
| Kullanılabilirlik | availability | Sistemin istenince çalışır durumda olması; çökme ya da bakım anında da hizmet verebilmesi. | 5 |
| KV önbelleği | KV cache | Modelin daha önce işlediği her token için sakladığı ara sonuçlar; bağlam uzadıkça ve kullanıcı arttıkça GPU belleğini en çok tüketen kalem. | 8 |

### L
| Terim | İngilizce | Ne demek? | İlk hafta |
|---|---|---|---|
| Linter (kod denetleyici) | linter | Kodu çalıştırmadan okuyup kural dışı yazımı ve olası hataları bulan program. | 4 |
| LLM (büyük dil modeli) | large language model | Çok büyük metin verisiyle eğitilmiş, metin okuyup metin üreten model. | 4 |

### M
| Terim | İngilizce | Ne demek? | İlk hafta |
|---|---|---|---|
| MCP | Model Context Protocol | Bir AI istemcisinin dış araçlara ve verilere standart bir yolla bağlanmasını sağlayan protokol. | 4 |
| Migration (veritabanı şema değişikliği) | migration | Veritabanı şemasını kontrollü ve sürümlü biçimde değiştiren adım. | 9 |
| Mikroservis | microservice | Kendi verisine sahip, ayrı ayrı dağıtılabilen küçük servislerden biri. | 6 |
| Mimari karakteristik | architecture characteristic | Sistemin işlevinden bağımsız nitelikleri: performans, ölçeklenebilirlik, güvenlik gibi. | 5 |
| Mimari stil | architecture style | Bir sistemin parçalarının genel düzeni ve iletişim biçimi: katmanlı, mikroservis, olay güdümlü gibi. | 6 |
| Model kademeleme | model cascading | İşi önce ucuz bir modelle denemek, gerekirse daha güçlü modele geçmek. | 8 |
| Modül | module | Birlikte çalışan kodun, sınırı belli tek bir birim olarak gruplanması. | 5 |
| Modüler monolit | modular monolith | Tek parça dağıtılan ama içinde net modül sınırları olan uygulama. | 6 |
| MoE (uzman karışımı) | mixture of experts | Her token için modelin yalnız bir kısmının (seçilen uzmanların) çalıştığı mimari; bellek toplam, hız etkin parametreye göre hesaplanır. | 8 |
| Monolit | monolith | Tamamı tek bir parça olarak paketlenip yayına alınan uygulama. | 6 |

### N
| Terim | İngilizce | Ne demek? | İlk hafta |
|---|---|---|---|
| Nicemleme | quantization | Model ağırlıklarını daha az bitle (8 ya da 4 bit) saklayarak belleği küçültmek ve üretimi hızlandırmak; bedeli ölçülmesi gereken kalite kaybıdır. | 8 |
| Nihai tutarlılık | eventual consistency | Verinin bir süre farklı kopyalarda farklı görünebilmesi, ama sonunda aynılaşması. | 6 |

### O ve Ö
| Terim | İngilizce | Ne demek? | İlk hafta |
|---|---|---|---|
| OLTP ve OLAP | online transaction processing, online analytical processing | Kısa ve sık okuma-yazma işlerine (OLTP) karşı büyük veri üzerinde toplu analiz sorgularına (OLAP) yönelik iki iş yükü türü. | 11 |
| Ödünleşim | trade-off | Bir şeyi kazanırken başka bir şeyden bilerek vazgeçmek. | 5 |
| Ölçeklenebilirlik | scalability | Yük arttığında sistemin kaynak ekleyerek başarımını koruyabilmesi. | 5 |
| Önbellek | cache | Sık kullanılan veriyi daha hızlı erişilen bir yerde geçici olarak tutan katman. | 2 |
| Örtük bilgi | tribal knowledge | Hiçbir yerde yazılı olmayan, yalnız ekipteki kişilerin aklında duran bilgi. | 1 |
| Öz-denetim | self-review | Bir ajanın ya da kişinin kendi işini teslim etmeden önce kontrol etmesi. | 3 |

### P
| Terim | İngilizce | Ne demek? | İlk hafta |
|---|---|---|---|
| Plan modu | plan mode | Ajanın kod değiştirmeden önce yalnız okuyup bir plan çıkardığı çalışma biçimi. | 3 |
| Port ve adaptör | port, adapter | Port, iş mantığının dış dünyayla konuştuğu arayüzdür; adaptör o arayüzü belirli bir teknolojiyle gerçekleştirir. | 9 |
| Prefill ve decode | prefill, decode | Bir isteğin iki aşaması: prompt'un tek seferde işlendiği, hesap gücüyle sınırlı prefill ve token'ların tek tek üretildiği, bellek bant genişliğiyle sınırlı decode. | 8 |
| Prompt | prompt | Modele yazılan ve ondan ne istendiğini anlatan metin. | 1 |
| Prompt enjeksiyonu | prompt injection | Modelin okuduğu metne gizlenmiş talimatla modelin asıl talimatlarını ele geçirme saldırısı. | 4 |

### R
| Terim | İngilizce | Ne demek? | İlk hafta |
|---|---|---|---|
| RAG | retrieval-augmented generation | Cevap üretmeden önce ilgili belgeleri bulup modelin bağlamına koyma yöntemi. | 7 |
| Replikasyon | replication | Aynı verinin birden çok makinede kopyasını tutmak. | 11 |
| Replikasyon gecikmesi | replication lag | Bir yazmanın ana kopyaya ulaşmasıyla diğer kopyalara ulaşması arasında geçen süre. | 11 |
| Rubrik | rubric | Bir çıktının hangi ölçütlere göre ve nasıl puanlanacağını yazan değerlendirme tablosu. | 8 |

### S
| Terim | İngilizce | Ne demek? | İlk hafta |
|---|---|---|---|
| Saga | saga | Birden çok servise yayılan bir işi, her adımın bir geri alma adımı olduğu küçük işlemlere bölen desen. | 6 |
| Sahte uygulama | fake | Testte gerçek bağımlılığın yerine konan, basit ama çalışan bellek içi gerçekleştirme. | 9 |
| Sandbox (yalıtılmış çalışma ortamı) | sandbox | Bir programın ya da ajanın sistemin geri kalanına zarar veremeyeceği biçimde sınırlandığı ortam. | 4 |
| Sapma | drift | Belgenin, kuralın ya da modelin zamanla gerçeklikten ya da koddan uzaklaşması. | 2 |
| Sensor (sensör) | sensor | Ajanın yaptığı işi sonradan ölçen ve geri bildirim veren parça: test, derleyici, linter gibi. | 1 |
| Sıcak nokta | hot spot | Yükün orantısız biçimde tek bir bölüme ya da düğüme yığılması. | 11 |
| Sıcaklık | temperature | Model çıktısının ne kadar rastgele ya da ne kadar tutarlı olacağını ayarlayan parametre. | 7 |
| Sıkıştırma | compaction | Uzayan bir konuşmanın ya da kaydın, önemli kısmı korunarak kısaltılması. | 3 |
| Sınırlı bağlam | bounded context | Bir modelin ve dilinin tutarlı ve tek anlamlı olduğu açık sınır. | 6 |
| Sır | secret | Parola, API anahtarı ya da token gibi gizli kalması gereken değer. | 4 |
| Sır taraması | secret scanning | Kodda ve geçmişte yanlışlıkla bırakılmış sırları arayan otomatik denetim. | 4 |
| SLO (hizmet düzeyi hedefi) | service level objective | Bir servisin ölçülebilir bir nitelikte (örneğin gecikme) tutturmayı hedeflediği değer. | 8 |
| Sökülebilirlik | rippability | Bir parçanın, gereksiz kaldığında sistemin geri kalanını bozmadan kolayca çıkarılabilmesi. | 1 |
| Spec (spesifikasyon) | spec, specification | Bir işin hedefini, bağlamını, kısıtlarını ve bitiş ölçütünü yazan tarif. | 3 |
| Suçsuz değerlendirme | blameless postmortem | Bir olaydan sonra suçlu aramadan neyin neden olduğunu ve sistemin nasıl düzeltileceğini inceleyen toplantı. | 12 |
| Sürekli toplu işleme | continuous batching | Çıkarım motorunun biten isteği her adımda çıkarıp bekleyeni bir sonraki adımda katması; GPU daha dolu çalışır. | 8 |

### T
| Terim | İngilizce | Ne demek? | İlk hafta |
|---|---|---|---|
| Talimat şişmesi | instruction bloat | Kural dosyasının sürekli büyüyüp sonunda ajanın kuralları göremez hâle gelmesi. | 2 |
| Tek doğruluk kaynağı | single source of truth | Bir bilginin tek yetkili ve güncel tutulduğu yer. | 2 |
| Teknik borç | technical debt | Bugün kestirme bir çözüm seçildiği için ileride ödenecek ek düzeltme işi. | 2 |
| Teknoloji radarı | technology radar | Bir ekibin araç ve teknolojileri benimse (adopt), dene (trial), araştır (assess) ve dikkat (caution; eski adıyla beklet, hold) halkalarına yerleştirdiği harita. | 10 |
| Temel model | foundation model | Çok geniş veriyle eğitilip pek çok farklı işe uyarlanabilen büyük model. | 7 |
| Token | token | Modelin metni işlerken kullandığı küçük parça; ücret ve bağlam sınırı token ile ölçülür. | 7 |
| Tokenizer | tokenizer | Metni modelin gördüğü token'lara bölen parça; her model ailesinin kendi tokenizer'ı vardır ve aynı Türkçe metin farklı tokenizer'larda farklı sayıda token tutar. | 8 |
| Toplu işleme | batch processing | Veriyi geldikçe değil, birikince büyük parçalar hâlinde işlemek. | 8 |
| Transaction (işlem bütünlüğü) | transaction | Birden çok veri işleminin ya hep birlikte ya da hiç gerçekleşmemesini sağlayan birim. | 11 |
| TTFT (ilk token süresi) | time to first token | İstek gönderildikten sonra modelin ilk token'ı üretmesine kadar geçen süre. | 8 |
| Türetilmiş veri | derived data | Başka bir veriden hesaplanıp istenirse yeniden üretilebilen veri: önbellek, indeks, rapor gibi. | 11 |

### U ve Ü
| Terim | İngilizce | Ne demek? | İlk hafta |
|---|---|---|---|
| Uygunluk fonksiyonu | fitness function | Bir mimari niteliğin korunup korunmadığını otomatik olarak ölçen test ya da denetim. | 5 |
| Uyum | cohesion | Bir modülün içindeki parçaların aynı amaca ne kadar hizmet ettiği. | 5 |
| Üretici | generator | İşi üreten model ya da ajan; çoğu zaman bir değerlendiriciyle birlikte çalışır. | 1 |
| Üretken zorlanma | productive struggle | Öğrencinin cevaba hemen ulaşmadan, öğrenmeyi derinleştiren ölçülü bir zorlukla uğraşması. | 12 |

### V
| Terim | İngilizce | Ne demek? | İlk hafta |
|---|---|---|---|
| Vektör arama | vector search | Embedding'leri karşılaştırarak anlamca en yakın metinleri bulma. | 8 |

### Y
| Terim | İngilizce | Ne demek? | İlk hafta |
|---|---|---|---|
| Yanlılık | bias | Bir modelin ya da değerlendiricinin sonucu sistemli olarak tek bir yöne çekmesi. | 1 |
| Yaşayan belge | living document | İş ilerledikçe güncellenmeye devam eden, bir kez yazılıp bırakılmayan belge. | 3 |
| Yazılım mimarisi | software architecture | Bir sistemin, değiştirmesi pahalı olan temel yapısı ve kararları. | 5 |
| Yedeğe geçiş | failover | Ana sunucu çöktüğünde işi bir yedeğin devralması. | 11 |
| Yedek yol | fallback | Asıl yol başarısız olduğunda devreye giren ikinci yol. | 8 |
| Yeniden deneme | retry | Başarısız olan bir isteği bir süre bekleyip tekrar göndermek. | 6 |
| Yetkilendirme | authorization | Kimliği doğrulanmış birinin belirli bir işi yapmaya izni olup olmadığını denetlemek. | 4 |
| Yozlaşma önleyici katman | anticorruption layer | Dış bir sistemin modelini kendi modeline çevirerek kendi dilini koruyan ara katman. | 6 |
| Yönetişim | governance | Kararların kim tarafından, hangi kurallarla ve nasıl denetlenerek alınacağını belirleyen düzen. | 10 |
| Yük taşıyan | load-bearing | Kaldırıldığında sistemin bozulacağı, gerçekten iş gören parça ya da karar. | 1 |
| Yürüyen iskelet | walking skeleton | Uçtan uca çalışan ama en ince hâliyle kurulmuş ilk sürüm. | 9 |
| Yüzdelik dilim | percentile | Ölçümlerin belirli bir oranının altında kaldığı değer; örneğin p99, isteklerin yüzde 99'unun altında kaldığı gecikmedir. | 11 |

## Kaynak ve lisans
Bu liste **özgün Türkçe başvuru metnidir, çeviri değildir.** Terim biçimleri `docs/yazim-kilavuzu.md` §3'teki
tabloya, hafta numaraları `content/hafta-01` ile `content/hafta-12` arasındaki derslerin 2026-12-02
tarihli durumuna göre belirlendi. Ek okuma metinlerinde açıklanan birkaç terim için (alt-domain, bağlam
haritası, büyük çamur topu, devre kesici, Domain Storytelling, gözlemlenebilirlik, güven sınırı, her yerde
geçerli dil, izin listesi, prompt enjeksiyonu, saga, sandbox, sınırlı bağlam, yozlaşma önleyici katman)
hafta, ilgili metnin bağlı olduğu haftadır:
[`ddd-stratejik-tasarim.md`](ddd-stratejik-tasarim.md), [`domain-storytelling.md`](domain-storytelling.md),
[`tehdit-modelleme-stride.md`](tehdit-modelleme-stride.md),
[`mikroservis-monolit-hatalar.md`](mikroservis-monolit-hatalar.md),
[`evals-llm-observability.md`](evals-llm-observability.md),
[`temel-secure-coding.md`](temel-secure-coding.md),
[`ajan-sandbox-izolasyonu.md`](ajan-sandbox-izolasyonu.md),
[`arac-cagrisi-guvenilirligi.md`](arac-cagrisi-guvenilirligi.md). Bir terimin ayrıntısı için ilgili
haftanın dersine ve kaynak metnine bak.
