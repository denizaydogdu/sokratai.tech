# v1 (borç #7, 2026-12-16): kitap-notu-isle etiket ya da kavram alanını boş döndürdüğünde TEK düzeltme çağrısı.
Bir kitap notunun özeti aşağıda. Bu not 12 haftalık programın hangi haftalarıyla konuşuyor, hangi kavramları taşıyor?

## 12 haftalık program başlıkları
{program_basliklari}

## Kurallar (YALNIZCA geçerli JSON döndür):
{
  "etiketler": [ilgili hafta numaraları, ör. 2, 5; en az 1, en çok 4; yalnız 1 ile 12 arası],
  "anahtar_kavramlar": ["özette geçen kavram adları; en az 1"]
}
- Etiketleri içerik benzerliğine göre seç: özet hangi haftaların dersleriyle konuşuyorsa o.
- Emin olamıyorsan en yakın tek haftayı yaz; boş dizi döndürme.

## Kitap
{kitap}

## Not özeti
{ozet}
