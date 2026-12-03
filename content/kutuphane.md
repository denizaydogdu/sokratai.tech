---
baslik: "Mimarın Kütüphanesi"
aciklama: "Yazılım mimarının bilmesi gereken ana konular tek yerde: temeller, mimari stiller, veri ve dağıtık sistemler, teslimat ve güvenlik."
---

<!--
Mimarın Kütüphanesi grup kataloğu (Faz 16). Biçim:
  ## <kod> | <Ad>
  bir paragraf açıklama
Dosya sırası grup sırasıdır. Kod yalnız küçük harf, rakam ve kısa çizgi içerir ve benzersizdir.
Bir metni kütüphaneye eklemek için metnin frontmatter'ına tek satır yazılır: kutuphane: <kod>
Katalogda olmayan bir kod kullanan metin uygulamanın açılışını durdurur (yazım hatası canlıya çıkmaz).
Bu açıklama ilk grup başlığından önce olduğu için yayımlanmaz.
-->

## temeller | Temeller

Mimari kararlar kodun üstüne kurulur. Kod okunmuyorsa, değişince kırılıyorsa ya da testsiz kalmışsa en iyi diyagram
da işe yaramaz. Bu grupta SOLID ilkeleri, temiz kod, tasarım kalıpları (design patterns) ve test disiplini var;
programın Türkçe ve İngilizce terimlerini bir arada veren terim sözlüğü de burada.

## mimari-stiller | Mimari stiller ve API tasarımı

Sistemi parçalara nasıl böleceğin ve parçaların birbiriyle nasıl konuşacağı, sonradan değiştirmesi en pahalı
kararlardır. Bu grupta monolit ile mikroservis arasındaki seçim, alan odaklı tasarımın (Domain-Driven Design, DDD)
sınırları ve servisler arasındaki sözleşmeyi kuran API tasarımı (REST, gRPC, önce sözleşme) anlatılıyor.

## veri-dagitik | Veri ve dağıtık sistemler

Tek bir veritabanı ve tek bir sunucu varken kolay olan işler, veri birden çok makineye dağılınca zorlaşır: aynı
istek iki kez gelebilir, mesajlar sırasız ulaşabilir, iki servis aynı anda farklı veriyi görebilir. Bu grup veri
tutarlılığını, olay akışını (event streaming) ve büyük ölçekli bir sistemi tasarlarken sorulacak soruları ele alıyor.

## teslimat-isletim | Teslimat ve işletim

Kod yazıldığında iş bitmez; derlenip test edilmesi, canlıya güvenle çıkması ve orada izlenmesi gerekir. Bu grupta
teslimat hattı (CI/CD), gözlemlenebilirlik (observability), konteyner orkestrasyonu ve bulut sağlayıcılarının
sunduğu temel hizmetler var.

## guvenlik | Güvenlik

Güvenlik açığı çoğu zaman tasarımda başlar: kimsenin "burada ne ters gidebilir?" diye sormadığı bir veri akışında.
Bu grup güvenli kod yazmanın temel kurallarını ve tehdit modellemeyi (STRIDE) anlatıyor; AI ile geliştirirken ortaya
çıkan yeni riskler de dahil.
