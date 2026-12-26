/**
 * belge-sayim.mjs testleri. Her test geçici dizinde kendi sahte deposunu kurar; gerçek deponun sayılarına bağlı değildir.
 * Çalıştır: node --test tools/belge-sayim.test.mjs
 */
import assert from "node:assert/strict";
import { spawnSync } from "node:child_process";
import { copyFileSync, mkdirSync, mkdtempSync, rmSync, symlinkSync, writeFileSync } from "node:fs";
import { tmpdir } from "node:os";
import { dirname, join } from "node:path";
import { test } from "node:test";
import { fileURLToPath, pathToFileURL } from "node:url";

import { sayimYap } from "./belge-sayim.mjs";

const BETIK = fileURLToPath(new URL("./belge-sayim.mjs", import.meta.url));
const BOS_SAYIM = { adrSon: 0, temelKonu: 0, promptSablon: 0, kaynakMetin: 0 };

function sahteDepo(t, dosyalar = []) {
  const kok = mkdtempSync(join(tmpdir(), "belge-sayim-"));
  t.after(() => rmSync(kok, { recursive: true, force: true }));
  for (const yol of dosyalar) {
    mkdirSync(dirname(join(kok, yol)), { recursive: true });
    writeFileSync(join(kok, yol), "deneme\n");
  }
  return kok;
}

/** Betiği sahte deponun tools/ dizinine koyar; böylece kök olarak sahte depoyu görür. */
function betikliDepo(t, dosyalar) {
  const kok = sahteDepo(t, [...dosyalar, "tools/yer-tutucu.txt"]);
  const betik = join(kok, "tools", "belge-sayim.mjs");
  copyFileSync(BETIK, betik);
  return { kok, betik };
}

function nodeCalistir(...argumanlar) {
  return spawnSync(process.execPath, argumanlar, { encoding: "utf8", cwd: tmpdir() });
}

test("adrSon en büyük numaradır, dosya sayısı değildir", (t) => {
  const kok = sahteDepo(t, ["docs/adr/0001-ilk.md", "docs/adr/0002-ikinci.md", "docs/adr/0012-atlamali.md"]);
  assert.equal(sayimYap(kok).adrSon, 12);
});

test("adrSon kalıba uymayan adları saymaz", (t) => {
  const kok = sahteDepo(t, [
    "docs/adr/0003-gecerli.md",
    "docs/adr/README.md",
    "docs/adr/sablon-0099.md",
    "docs/adr/098-uc-haneli.md",
    "docs/adr/00097-bes-haneli.md",
    "docs/adr/0096.md",
    "docs/adr/0095-baska-uzanti.txt",
    "docs/adr/0094-yedek.md.bak",
    "docs/adr/eski/0093-alt-dizinde.md",
    "docs/adr/0092-dizin.md/not.txt",
  ]);
  assert.equal(sayimYap(kok).adrSon, 3);
});

test("adr dizininde numaralı dosya yoksa adrSon 0 olur", (t) => {
  assert.equal(sayimYap(sahteDepo(t, ["docs/adr/README.md"])).adrSon, 0);
});

test("temelKonu alt dizinlerdeki konuları her derinlikte sayar", (t) => {
  const kok = sahteDepo(t, [
    "content/temeller/kokte.md",
    "content/temeller/01-alan/01-konu.md",
    "content/temeller/01-alan/02-konu.md",
    "content/temeller/02-alan/bolum/derin/01-konu.md",
  ]);
  assert.equal(sayimYap(kok).temelKonu, 4);
});

test("temelKonu alan.md dosyalarını ve .md olmayanları saymaz", (t) => {
  const kok = sahteDepo(t, [
    "content/temeller/alan.md",
    "content/temeller/01-alan/alan.md",
    "content/temeller/01-alan/01-konu.md",
    "content/temeller/01-alan/baska-alan.md",
    "content/temeller/01-alan/sekil.svg",
    "content/temeller/01-alan/taslak.md.bak",
    "content/temeller/01-alan/md",
    "content/temeller/02-dizin.md/not.txt",
  ]);
  assert.equal(sayimYap(kok).temelKonu, 2);
});

test("promptSablon yalnız prompts dizininin kendisindeki .st dosyalarını sayar", (t) => {
  const kok = sahteDepo(t, [
    "prompts/sohbet.st",
    "prompts/quiz.st",
    "prompts/README.md",
    "prompts/eski.st.bak",
    "prompts/arsiv/eski.st",
    "prompts/dizin.st/not.txt",
  ]);
  assert.equal(sayimYap(kok).promptSablon, 2);
});

test("kaynakMetin yalnız kaynaklar dizininin kendisindeki .md dosyalarını sayar", (t) => {
  const kok = sahteDepo(t, [
    "content/kaynaklar/bir.md",
    "content/kaynaklar/iki.md",
    "content/kaynaklar/uc.md",
    "content/kaynaklar/sekil.png",
    "content/kaynaklar/arsiv/eski.md",
    "content/baska.md",
  ]);
  assert.equal(sayimYap(kok).kaynakMetin, 3);
});

test("eksik dizinlerin sayısı 0 olur", (t) => {
  assert.deepEqual(sayimYap(sahteDepo(t)), BOS_SAYIM);
});

test("bir dizin eksikken ötekiler yine sayılır", (t) => {
  const kok = sahteDepo(t, ["docs/adr/0007-karar.md", "prompts/sohbet.st"]);
  assert.deepEqual(sayimYap(kok), { ...BOS_SAYIM, adrSon: 7, promptSablon: 1 });
});

test("eksik dizin dışındaki okuma hatası gizlenmez", (t) => {
  // Dizin beklenen yerde düz dosya var: 0 dönmek yanlış sayıyı doğru gösterirdi.
  assert.throws(() => sayimYap(sahteDepo(t, ["prompts"])), { code: "ENOTDIR" });
});

test("doğrudan çalıştırılınca kökün sayımını tek satır JSON yazar ve 0 ile çıkar", (t) => {
  const { betik } = betikliDepo(t, [
    "docs/adr/0004-karar.md",
    "content/temeller/01-alan/01-konu.md",
    "content/temeller/01-alan/02-konu.md",
    "prompts/sohbet.st",
    "content/kaynaklar/bir.md",
  ]);
  const sonuc = nodeCalistir(betik);
  assert.equal(sonuc.status, 0, sonuc.stderr);
  assert.equal(sonuc.stderr, "");
  assert.equal(sonuc.stdout, '{"adrSon":4,"temelKonu":2,"promptSablon":1,"kaynakMetin":1}\n');
});

test("sembolik bağ üzerinden çalıştırılınca da yazar", (t) => {
  const { kok, betik } = betikliDepo(t, ["docs/adr/0004-karar.md"]);
  const bag = join(kok, "bag.mjs");
  symlinkSync(betik, bag);
  const sonuc = nodeCalistir(bag);
  assert.equal(sonuc.status, 0, sonuc.stderr);
  assert.deepEqual(JSON.parse(sonuc.stdout), { ...BOS_SAYIM, adrSon: 4 });
});

test("içe aktarılınca hiçbir şey yazmaz", (t) => {
  const { kok, betik } = betikliDepo(t, ["docs/adr/0004-karar.md"]);
  const aktaran = join(kok, "aktaran.mjs");
  writeFileSync(aktaran, `import ${JSON.stringify(pathToFileURL(betik).href)};\n`);
  const sonuc = nodeCalistir(aktaran);
  assert.equal(sonuc.status, 0, sonuc.stderr);
  assert.equal(sonuc.stdout + sonuc.stderr, "");
});
