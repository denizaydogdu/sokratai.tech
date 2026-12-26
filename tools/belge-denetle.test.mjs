// tools/belge-denetle.mjs testleri (node:test). Sahte sayım ve geçici dizin kullanır;
// belge-sayim.mjs olmadan geçer. Çalıştır: node --test tools/belge-denetle.test.mjs
import { test } from 'node:test';
import assert from 'node:assert/strict';
import { mkdtempSync, writeFileSync, rmSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { join } from 'node:path';

import { uyusmazliklar, satirYaz, calistir } from './belge-denetle.mjs';

const KISA_CIZGI = '–';

// Depodan alınan örnek satırlar (README.md 25, 104, 264, 744, 1260, 1267; AGENTS.md 70).
const README_25 = '**49 Türkçe çalışma metni** ve **8 kategoride 65 alıştırmalı bir Prompt Atölyesi**.';
const README_104 = '- `content/kaynaklar/` altında **34** Markdown metin vardır: İngilizce kaynakların Türkçe çalışma';
const README_264 = '  Yazılım Testi; 245 konu). Konu sayfasında anlatım ve dört şıklı sorular; doğru cevap ve açıklama';
const README_744 = '├── kaynaklar/                 # 49 Türkçe çalışma metni';
const README_1260 = '├── prompts/                   # 12 prompt şablonu (*.st)';
const README_1267 = `│   ├── adr/                   # Mimari karar kayıtları (0001${KISA_CIZGI}0018)`;
const AGENTS_70 = `- Mimari: ARCHITECTURE.md · Kararlar: docs/adr/ (0001${KISA_CIZGI}0025) · Planlar: docs/exec-plans/ (tamamlananlar: completed/, Faz 0${KISA_CIZGI}24)`;

// Belgelerle birebir uyan sayım (README örneklerine göre; 104 hariç, o 34 der).
const UYAN = { adrSon: 18, temelKonu: 245, promptSablon: 12, kaynakMetin: 49 };

function tek(metin, sayim, dosya = 'README.md') {
  return uyusmazliklar(sayim, [{ dosya, metin }]);
}

test('adr: aralığın sonu uyuyorsa yazmaz, uymuyorsa yazar', () => {
  assert.deepEqual(tek(README_1267, { ...UYAN, adrSon: 18 }), []);
  assert.deepEqual(tek(README_1267, { ...UYAN, adrSon: 26 }), [
    { dosya: 'README.md', satir: 1, tur: 'adr', belgede: 18, depoda: 26 },
  ]);
  // AGENTS.md 70: 'Faz 0–24' adr sayılmaz, yalnız (0001–0025).
  assert.deepEqual(tek(AGENTS_70, { ...UYAN, adrSon: 25 }, 'AGENTS.md'), []);
  assert.deepEqual(tek(AGENTS_70, { ...UYAN, adrSon: 26 }, 'AGENTS.md'), [
    { dosya: 'AGENTS.md', satir: 1, tur: 'adr', belgede: 25, depoda: 26 },
  ]);
});

test('adr: satırda adr/ yoksa aralık sayılmaz', () => {
  assert.deepEqual(tek(`Kararlar (0001${KISA_CIZGI}0018)`, { ...UYAN, adrSon: 26 }), []);
});

test('temel-konu: N konu', () => {
  assert.deepEqual(tek(README_264, UYAN), []);
  assert.deepEqual(tek(README_264, { ...UYAN, temelKonu: 250 }), [
    { dosya: 'README.md', satir: 1, tur: 'temel-konu', belgede: 245, depoda: 250 },
  ]);
  // 'konu' başka bir kelimenin başıysa sayılmaz.
  assert.deepEqual(tek('3 konuşma yapıldı', { ...UYAN, temelKonu: 250 }), []);
});

test('prompt: N prompt şablonu', () => {
  assert.deepEqual(tek(README_1260, UYAN), []);
  assert.deepEqual(tek(README_1260, { ...UYAN, promptSablon: 13 }), [
    { dosya: 'README.md', satir: 1, tur: 'prompt', belgede: 12, depoda: 13 },
  ]);
});

test('kaynak: N Türkçe çalışma metni (** ile sarılı ya da düz)', () => {
  assert.deepEqual(tek(README_25, UYAN), []);
  assert.deepEqual(tek(README_744, UYAN), []);
  assert.deepEqual(tek(README_25, { ...UYAN, kaynakMetin: 50 }), [
    { dosya: 'README.md', satir: 1, tur: 'kaynak', belgede: 49, depoda: 50 },
  ]);
  assert.deepEqual(tek(README_744, { ...UYAN, kaynakMetin: 50 }), [
    { dosya: 'README.md', satir: 1, tur: 'kaynak', belgede: 49, depoda: 50 },
  ]);
});

test('kaynak: content/kaynaklar/ satırında N Markdown metin (sayı ** ile sarılı)', () => {
  assert.deepEqual(tek(README_104, { ...UYAN, kaynakMetin: 34 }), []);
  assert.deepEqual(tek(README_104, UYAN), [
    { dosya: 'README.md', satir: 1, tur: 'kaynak', belgede: 34, depoda: 49 },
  ]);
  // content/kaynaklar/ geçmeyen satırda 'Markdown metin' sayılmaz.
  assert.deepEqual(tek('Toplam **34** Markdown metin', UYAN), []);
});

test('başka sayılara dokunmaz', () => {
  const metin = [
    '5 adet örnek var.',
    '8 kategoride 65 alıştırma',
    'Faz 0' + KISA_CIZGI + '24 tamamlandı',
    'docs/adr/ altında 26 karar var',
  ].join('\n');
  assert.deepEqual(tek(metin, { adrSon: 1, temelKonu: 1, promptSablon: 1, kaynakMetin: 1 }), []);
});

test('satır numarası 1 tabanlı ve çok belgede doğru', () => {
  const readme = ['# Başlık', '', README_25, 'ara satır', README_1260].join('\n');
  const mimari = ['ilk', README_264].join('\r\n');
  const sayim = { adrSon: 26, temelKonu: 300, promptSablon: 14, kaynakMetin: 50 };
  assert.deepEqual(
    uyusmazliklar(sayim, [
      { dosya: 'README.md', metin: readme },
      { dosya: 'ARCHITECTURE.md', metin: mimari },
      { dosya: 'AGENTS.md', metin: ['a', 'b', AGENTS_70].join('\n') },
    ]),
    [
      { dosya: 'README.md', satir: 3, tur: 'kaynak', belgede: 49, depoda: 50 },
      { dosya: 'README.md', satir: 5, tur: 'prompt', belgede: 12, depoda: 14 },
      { dosya: 'ARCHITECTURE.md', satir: 2, tur: 'temel-konu', belgede: 245, depoda: 300 },
      { dosya: 'AGENTS.md', satir: 3, tur: 'adr', belgede: 25, depoda: 26 },
    ],
  );
});

test('çıktı biçimi: sayılar başta sıfırsız', () => {
  const [u] = tek(README_1267, { ...UYAN, adrSon: 26 });
  assert.equal(satirYaz(u), 'README.md:1 adr: belgede 18, depoda 26');
});

function geciciKok(dosyalar) {
  const kok = mkdtempSync(join(tmpdir(), 'belge-denetle-'));
  for (const [ad, metin] of Object.entries(dosyalar)) writeFileSync(join(kok, ad), metin, 'utf8');
  return kok;
}

async function kos(kok, argv, sayim) {
  const satirlar = [];
  let verilenKok;
  const kod = await calistir({
    argv,
    kok,
    sayimYap: (k) => {
      verilenKok = k;
      return sayim;
    },
    yaz: (s) => satirlar.push(s),
  });
  return { kod, satirlar, verilenKok };
}

test('calistir: geçici dizinde belgeleri okur, uyuşmazlıkta 0 döner', async (t) => {
  const kok = geciciKok({
    'README.md': ['giriş', README_25, README_1267].join('\n'),
    'ARCHITECTURE.md': README_1260,
    'AGENTS.md': ['x', AGENTS_70].join('\n'),
  });
  t.after(() => rmSync(kok, { recursive: true, force: true }));
  const sayim = { adrSon: 26, temelKonu: 245, promptSablon: 12, kaynakMetin: 49 };
  const { kod, satirlar, verilenKok } = await kos(kok, [], sayim);
  assert.equal(kod, 0);
  assert.equal(verilenKok, kok);
  assert.deepEqual(satirlar, [
    'README.md:3 adr: belgede 18, depoda 26',
    'AGENTS.md:2 adr: belgede 25, depoda 26',
  ]);
});

test('calistir --kati: uyuşmazlık varsa 1, yoksa 0', async (t) => {
  const kok = geciciKok({ 'README.md': README_1260 });
  t.after(() => rmSync(kok, { recursive: true, force: true }));

  const uymayan = await kos(kok, ['--kati'], { ...UYAN, promptSablon: 13 });
  assert.equal(uymayan.kod, 1);
  assert.deepEqual(uymayan.satirlar, ['README.md:1 prompt: belgede 12, depoda 13']);

  const uyan = await kos(kok, ['--kati'], UYAN);
  assert.equal(uyan.kod, 0);
  assert.deepEqual(uyan.satirlar, []);
});

test('calistir: eksik belge atlanır', async (t) => {
  const kok = geciciKok({});
  t.after(() => rmSync(kok, { recursive: true, force: true }));
  const { kod, satirlar } = await kos(kok, ['--kati'], UYAN);
  assert.equal(kod, 0);
  assert.deepEqual(satirlar, []);
});
