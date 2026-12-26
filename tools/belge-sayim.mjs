#!/usr/bin/env node
/**
 * Depodaki gerçek sayıları çıkarır: son karar kaydı numarası, Yazılım Temelleri konu sayısı,
 * prompt şablonu sayısı, Türkçe çalışma metni sayısı. Belgelerle karşılaştırmayı belge-denetle.mjs yapar.
 *
 * Kullanım: node tools/belge-sayim.mjs   (depo kökünün sayımını tek satır JSON olarak yazar)
 */
import { existsSync, readdirSync, realpathSync } from "node:fs";
import { dirname, join } from "node:path";
import { fileURLToPath } from "node:url";

const ADR_ADI = /^(\d{4})-.*\.md$/;

/** Dizinin girdileri; dizin yoksa boş liste. Başka hatalar (izin gibi) gizlenmez, yoksa sayı sessizce yanlış çıkar. */
function girdiler(dizin) {
  try {
    return readdirSync(dizin, { withFileTypes: true });
  } catch (hata) {
    if (hata.code === "ENOENT") return [];
    throw hata;
  }
}

/** Dizinin doğrudan içindeki dosyaların adları (alt dizinlere inmez). */
function dosyaAdlari(dizin) {
  return girdiler(dizin).filter((girdi) => girdi.isFile()).map((girdi) => girdi.name);
}

function konuSay(dizin) {
  let toplam = 0;
  for (const girdi of girdiler(dizin)) {
    if (girdi.isDirectory()) toplam += konuSay(join(dizin, girdi.name));
    else if (girdi.isFile() && girdi.name.endsWith(".md") && girdi.name !== "alan.md") toplam++;
  }
  return toplam;
}

/**
 * @param {string} kok depo kökünün mutlak yolu
 * @returns {{adrSon: number, temelKonu: number, promptSablon: number, kaynakMetin: number}}
 */
export function sayimYap(kok) {
  const adrNumaralari = dosyaAdlari(join(kok, "docs", "adr")).map((ad) => Number(ADR_ADI.exec(ad)?.[1] ?? 0));
  return {
    adrSon: Math.max(0, ...adrNumaralari),
    temelKonu: konuSay(join(kok, "content", "temeller")),
    promptSablon: dosyaAdlari(join(kok, "prompts")).filter((ad) => ad.endsWith(".st")).length,
    kaynakMetin: dosyaAdlari(join(kok, "content", "kaynaklar")).filter((ad) => ad.endsWith(".md")).length,
  };
}

// import.meta.url sembolik bağları çözülmüş yoldur; argv[1] de çözülmezse bağ üzerinden çalıştırınca çıktı boş kalır.
const buDosya = fileURLToPath(import.meta.url);
const calistirilan = process.argv[1];
if (calistirilan && existsSync(calistirilan) && realpathSync(calistirilan) === realpathSync(buDosya)) {
  console.log(JSON.stringify(sayimYap(join(dirname(buDosya), ".."))));
}
