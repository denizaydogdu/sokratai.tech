#!/usr/bin/env node
// Belgelerdeki sayıları depodaki gerçek sayılarla karşılaştırır.
// README.md, ARCHITECTURE.md ve AGENTS.md satırlarında dört türü tanır:
//   adr        : 'adr/' geçen satırda '(0001–NNNN)' aralığının sonu      -> sayim.adrSon
//   temel-konu : 'N konu'                                                 -> sayim.temelKonu
//   prompt     : 'N prompt şablonu'                                       -> sayim.promptSablon
//   kaynak     : 'N Türkçe çalışma metni' ve 'content/kaynaklar/' geçen
//                satırda 'N Markdown metin' (sayı ** ile sarılı olabilir)  -> sayim.kaynakMetin
// Uyuşmayan her eşleşme için '<dosya>:<satir> <tur>: belgede <x>, depoda <y>' yazar.
// Çıkış kodu: uyuşmazlık olsa da 0; --kati verilmiş ve uyuşmazlık varsa 1.
// Kullanım: node tools/belge-denetle.mjs [--kati]
// Yalnız Node standart kütüphanesi; belge-sayim.mjs yalnız doğrudan çalıştırılınca yüklenir.

import { readFileSync, existsSync } from 'node:fs';
import { dirname, join, resolve } from 'node:path';
import { fileURLToPath, pathToFileURL } from 'node:url';

export const BELGELER = ['README.md', 'ARCHITECTURE.md', 'AGENTS.md'];

// Sayının başka bir sayının parçası olmaması için (ör. '1.245 konu' içindeki 245).
const SAYI_ONU = '(?<![\\d.,])';
// İfadenin bir kelimenin başı olmaması için (ör. '3 konuşma' bir konu sayısı değildir).
const KELIME_SONU = '(?![\\p{L}\\d])';

const KURALLAR = [
  {
    tur: 'adr',
    alan: 'adrSon',
    satirSarti: (satir) => satir.includes('adr/'),
    desen: new RegExp('\\(0001\\u2013(\\d{4})\\)', 'gu'),
  },
  {
    tur: 'temel-konu',
    alan: 'temelKonu',
    satirSarti: () => true,
    desen: new RegExp(`${SAYI_ONU}(\\d+)(?:\\*\\*)? konu${KELIME_SONU}`, 'gu'),
  },
  {
    tur: 'prompt',
    alan: 'promptSablon',
    satirSarti: () => true,
    desen: new RegExp(`${SAYI_ONU}(\\d+)(?:\\*\\*)? prompt şablonu${KELIME_SONU}`, 'gu'),
  },
  {
    tur: 'kaynak',
    alan: 'kaynakMetin',
    satirSarti: () => true,
    desen: new RegExp(`${SAYI_ONU}(\\d+)(?:\\*\\*)? Türkçe çalışma metni${KELIME_SONU}`, 'gu'),
  },
  {
    tur: 'kaynak',
    alan: 'kaynakMetin',
    satirSarti: (satir) => satir.includes('content/kaynaklar/'),
    desen: new RegExp(`${SAYI_ONU}(\\d+)(?:\\*\\*)? Markdown metin${KELIME_SONU}`, 'gu'),
  },
];

/**
 * Saf işlev: belgelerdeki sayıları sayımla karşılaştırır.
 * @param {{adrSon:number, temelKonu:number, promptSablon:number, kaynakMetin:number}} sayim
 * @param {{dosya:string, metin:string}[]} belgeler dosya köke göreli (ör. README.md)
 * @returns {{dosya:string, satir:number, tur:string, belgede:number, depoda:number}[]}
 */
export function uyusmazliklar(sayim, belgeler) {
  const sonuc = [];
  for (const { dosya, metin } of belgeler) {
    const satirlar = String(metin).split(/\r?\n/);
    satirlar.forEach((satirMetni, i) => {
      const bulunanlar = [];
      for (const kural of KURALLAR) {
        if (!kural.satirSarti(satirMetni)) continue;
        for (const eslesme of satirMetni.matchAll(kural.desen)) {
          const belgede = Number.parseInt(eslesme[1], 10);
          const depoda = sayim[kural.alan];
          if (belgede !== depoda) {
            bulunanlar.push({ konum: eslesme.index, kayit: { dosya, satir: i + 1, tur: kural.tur, belgede, depoda } });
          }
        }
      }
      bulunanlar.sort((a, b) => a.konum - b.konum);
      for (const { kayit } of bulunanlar) sonuc.push(kayit);
    });
  }
  return sonuc;
}

/** Bir uyuşmazlık kaydını çıktı satırına çevirir. */
export function satirYaz(u) {
  return `${u.dosya}:${u.satir} ${u.tur}: belgede ${u.belgede}, depoda ${u.depoda}`;
}

/**
 * Belgeleri okur, karşılaştırır, uyuşmazlıkları yazar ve çıkış kodunu döner.
 * @param {{argv:string[], kok:string, sayimYap:(kok:string)=>object, yaz:(satir:string)=>void}} p
 * @returns {Promise<number>}
 */
export async function calistir({ argv, kok, sayimYap, yaz }) {
  const kati = argv.includes('--kati');
  const sayim = sayimYap(kok);
  const belgeler = [];
  for (const dosya of BELGELER) {
    const yol = join(kok, dosya);
    if (!existsSync(yol)) continue;
    belgeler.push({ dosya, metin: readFileSync(yol, 'utf8') });
  }
  const bulunan = uyusmazliklar(sayim, belgeler);
  for (const u of bulunan) yaz(satirYaz(u));
  return kati && bulunan.length > 0 ? 1 : 0;
}

const buDosya = fileURLToPath(import.meta.url);
if (process.argv[1] && pathToFileURL(resolve(process.argv[1])).href === pathToFileURL(buDosya).href) {
  const { sayimYap } = await import('./belge-sayim.mjs');
  const kok = resolve(dirname(buDosya), '..');
  process.exitCode = await calistir({
    argv: process.argv.slice(2),
    kok,
    sayimYap,
    yaz: (satir) => process.stdout.write(`${satir}\n`),
  });
}
