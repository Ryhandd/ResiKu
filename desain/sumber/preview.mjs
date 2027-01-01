// Pratinjau ringkas untuk README: widget 4×2, 4×1, dan 2×2 dalam mode terang dan gelap berdampingan.
// Pakai: node desain/sumber/preview.mjs   Hasilnya docs/preview.png
import { createRequire } from "node:module";
import { palet } from "./dasar.mjs";
import { w42, w41, w22 } from "./a-jalur.mjs";

const { chromium } = createRequire("D:/Rayhand/Projek/Pixzy/package.json")("playwright-core");

const panel = (gelap) => {
  const c = palet(225, gelap);
  const gaya = Object.entries(c).map(([k, v]) => `--${k}:${v}`).join(";");
  return `<div class="panel" style="${gaya}">
    <div class="cap">${gelap ? "Mode gelap" : "Mode terang"}</div>
    <div class="baris" style="align-items:flex-start;gap:16px">
      <div><div class="w" style="width:328px;height:168px">${w42}</div><div style="height:12px"></div><div class="w" style="width:328px;height:80px">${w41}</div></div>
      <div><div class="w" style="width:160px;height:168px">${w22}</div></div>
    </div></div>`;
};

const html = `<!doctype html><meta charset="utf-8"><style>
*{box-sizing:border-box;margin:0}
@font-face{font-family:R;src:local("Roboto"),local("Roboto-Regular");font-weight:400}
@font-face{font-family:R;src:local("Roboto Medium"),local("Roboto-Medium");font-weight:500}
@font-face{font-family:R;src:local("Roboto Bold"),local("Roboto-Bold");font-weight:700}
body{display:flex;gap:20px;padding:20px;width:max-content;background:#fff;font-family:R,Roboto,sans-serif;font-variant-numeric:tabular-nums}
.panel{padding:18px 20px 22px;border-radius:24px;background:var(--wall);color:var(--text)}
.cap{font-size:15px;font-weight:500;color:var(--cap);margin-bottom:12px}
.baris{display:flex;align-items:center}
.w{border-radius:26px;overflow:hidden;position:relative;background:var(--surf)}
</style>${panel(false)}${panel(true)}`;

const browser = await chromium.launch({ channel: "msedge", args: ["--disable-gpu", "--disable-extensions"] });
const page = await browser.newPage({ viewport: { width: 1000, height: 400 }, deviceScaleFactor: 1.5 });
await page.setContent(html);
await page.evaluate(() => document.fonts.ready);
await page.locator("body").screenshot({ path: "docs/preview.png" });
await browser.close();
console.log("docs/preview.png ditulis");
