// Pakai: node desain/sumber/gambar.mjs [a b c]   Hasilnya PNG di folder desain.
import { createRequire } from "node:module";
import { cekKontras } from "./dasar.mjs";

const { chromium } = createRequire("D:/Rayhand/Projek/Pixzy/package.json")("playwright-core");
const semua = { a: "a-jalur", b: "b-label", c: "c-papan" };
const pilih = process.argv.slice(2).length ? process.argv.slice(2) : Object.keys(semua);

const gagal = cekKontras(225).filter((k) => !k.lolos);
console.log(gagal.length ? "KONTRAS KURANG " + JSON.stringify(gagal) : "kontras: semua pasangan lolos");

const browser = await chromium.launch({ channel: "msedge", args: ["--disable-gpu", "--disable-extensions"] });
const page = await browser.newPage({ viewport: { width: 880, height: 1200 }, deviceScaleFactor: 2 });
for (const k of pilih) {
  const { default: html } = await import(`./${semua[k]}.mjs`);
  await page.setContent(html);
  await page.evaluate(() => document.fonts.ready);
  // Teks yang keluar dari wadahnya atau terpotong.
  const luber = await page.evaluate(() => [...document.querySelectorAll(".hp *, .w *")].filter((e) => {
    if (e.closest("svg") || !e.childNodes.length) return false;
    const r = e.getBoundingClientRect(), p = e.closest(".hp, .w").getBoundingClientRect();
    return r.right > p.right + 0.5 || r.bottom > p.bottom + 0.5 || e.scrollWidth > e.clientWidth + 1;
  }).map((e) => e.textContent.trim().slice(0, 40)));
  await page.screenshot({ path: `desain/${semua[k]}.png`, fullPage: true });
  console.log(k, luber.length ? "LUBER " + JSON.stringify([...new Set(luber)]) : "rapi");
}
await browser.close();
