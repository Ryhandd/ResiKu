// Bagian yang sama untuk semua arah desain: palet Material You, ikon, bingkai HP, dan papan gambar.

// ---- warna ----
// Android menyusun warna tema dari satu rona dengan tingkat terang (tone) 0-100. Tone sama dengan L* di CIELAB.
function lch(L, C, h) {
  const hex = (c) => {
    const a = c * Math.cos((h * Math.PI) / 180), b = c * Math.sin((h * Math.PI) / 180);
    const fy = (L + 16) / 116, fx = fy + a / 500, fz = fy - b / 200;
    const inv = (t) => (t ** 3 > 0.008856 ? t ** 3 : (116 * t - 16) / 903.3);
    const X = 0.95047 * inv(fx), Y = inv(fy), Z = 1.08883 * inv(fz);
    return [
      3.2404542 * X - 1.5371385 * Y - 0.4985314 * Z,
      -0.969266 * X + 1.8760108 * Y + 0.041556 * Z,
      0.0556434 * X - 0.2040259 * Y + 1.0572252 * Z,
    ].map((v) => (v <= 0.0031308 ? 12.92 * v : 1.055 * v ** (1 / 2.4) - 0.055));
  };
  let c = C, rgb = hex(c);
  while (c > 0 && rgb.some((v) => v < -0.002 || v > 1.002)) rgb = hex((c -= 1));
  return "#" + rgb.map((v) => Math.round(Math.min(1, Math.max(0, v)) * 255).toString(16).padStart(2, "0")).join("");
}

export function palet(h, gelap) {
  const p = (t) => lch(t, 25, h), w = (t) => lch(t, 11, h), n = (t) => lch(t, 3, h), v = (t) => lch(t, 7, h), e = (t) => lch(t, t > 85 ? 12 : 62, 32);
  return gelap
    ? { win: n(6), surf: n(12), surf2: n(20), text: n(92), text2: v(80), dim: v(58), line: v(30), pri: p(80), onpri: p(15), pridim: p(38), pric: p(28), onpric: p(90), err: e(78), wall: w(20), cap: v(85) }
    : { win: n(98), surf: n(94), surf2: n(89), text: n(10), text2: v(32), dim: v(50), line: v(82), pri: p(38), onpri: p(99), pridim: p(80), pric: p(90), onpric: p(14), err: e(40), wall: w(84), cap: v(25) };
}

const kontras = (a, b) => {
  const Y = (x) => [1, 3, 5].map((i) => parseInt(x.slice(i, i + 2), 16) / 255).map((c) => (c <= 0.04045 ? c / 12.92 : ((c + 0.055) / 1.055) ** 2.4)).reduce((s, c, i) => s + c * [0.2126, 0.7152, 0.0722][i], 0);
  const [x, y] = [Y(a), Y(b)].sort((m, n) => n - m);
  return (x + 0.05) / (y + 0.05);
};
/** Pasangan yang dipakai di gambar, dengan batas minimalnya. */
export function cekKontras(h) {
  const out = [];
  for (const g of [false, true]) {
    const c = palet(h, g);
    for (const [a, b, min] of [["text", "win", 4.5], ["text2", "win", 4.5], ["text2", "surf", 4.5], ["text", "surf2", 4.5], ["onpri", "pri", 4.5], ["onpric", "pric", 4.5], ["err", "win", 4.5], ["err", "surf", 4.5], ["err", "surf2", 4.5], ["dim", "win", 3], ["dim", "surf", 3], ["pridim", "pri", 3], ["pri", "win", 3], ["pri", "surf", 3]]) {
      const k = kontras(c[a], c[b]);
      out.push({ mode: g ? "gelap" : "terang", pasangan: `${a}/${b}`, k: +k.toFixed(2), lolos: k >= min });
    }
  }
  return out;
}

// ---- ikon, satu keluarga: garis 2, ujung bulat ----
const P = {
  setelan: '<path d="M4 7h9M19 7h1M4 17h1M11 17h9"/><circle cx="16" cy="7" r="3"/><circle cx="8" cy="17" r="3"/>',
  ulang: '<path d="M21 12a9 9 0 1 1-9-9c2.5 0 4.9 1 6.7 2.7L21 8"/><path d="M21 3v5h-5"/>',
  tempel: '<rect x="8" y="2.5" width="8" height="4" rx="1"/><path d="M16 4.5h2a2 2 0 0 1 2 2v13a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2v-13a2 2 0 0 1 2-2h2"/>',
  salin: '<rect x="9" y="9" width="12" height="12" rx="2"/><path d="M5 15H4a1 1 0 0 1-1-1V4a1 1 0 0 1 1-1h10a1 1 0 0 1 1 1v1"/>',
  situs: '<path d="M15 3h6v6M10 14 21 3M18 13v6a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2h6"/>',
  bagikan: '<circle cx="18" cy="5" r="3"/><circle cx="6" cy="12" r="3"/><circle cx="18" cy="19" r="3"/><path d="m8.6 13.5 6.8 4M15.4 6.5l-6.8 4"/>',
  rumah: '<path d="M3.5 11 12 4l8.5 7M6 9.5V20h12V9.5"/>',
  jalan: '<path d="M5 12h14M13 6l6 6-6 6"/>',
  kota: '<path d="M3 21h18M6 21V5l7-2v18M13 9l5 2v10"/>',
  masalah: '<path d="M12 5v9M12 19v.01"/>',
  galat: '<circle cx="12" cy="12" r="9.5"/><path d="M12 7v6M12 16.8v.01"/>',
  cek: '<path d="m5 12.5 4.5 4.5L19 7.5"/>',
  kembali: '<path d="M19 12H5M11 6l-6 6 6 6"/>',
  ubah: '<path d="M4 20h4L19.5 8.500l-4-4L4 16zM13 7l4 4"/>',
  bawah: '<path d="m6 9 6 6 6-6"/>',
};
export const ikon = (n, s = 24, w = 2) =>
  `<svg width="${s}" height="${s}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="${w}" stroke-linecap="round" stroke-linejoin="round" style="flex:none;display:block">${P[n]}</svg>`;
export const ikonDi = (n, cx, cy, s, warna, w = 2.4) =>
  `<g transform="translate(${cx - s / 2} ${cy - s / 2}) scale(${s / 24})" fill="none" stroke="${warna}" stroke-width="${w}" stroke-linecap="round" stroke-linejoin="round">${P[n]}</g>`;

// ---- barcode Code 128 asli (huruf memakai set B, deret angka memakai set C) ----
const C128 = "212222 222122 222221 121223 121322 131222 122213 122312 132212 221213 221312 231212 112232 122132 122231 113222 123122 123221 223211 221132 221231 213212 223112 312131 311222 321122 321221 312212 322112 322211 212123 212321 232121 111323 131123 131321 112313 132113 132311 211313 231113 231311 112133 112331 132131 113123 113321 133121 313121 211331 231131 213113 213311 213131 311123 311321 331121 312113 312311 332111 314111 221411 431111 111224 111422 121124 121421 141122 141221 112214 112412 122114 122411 142112 142211 241211 221114 413111 241112 134111 111242 121142 121241 114212 124112 124211 411212 421112 421211 212141 214121 412121 111143 111341 131141 114113 114311 411113 411311 113141 114131 311141 411131 211412 211214 211232 2331112".split(" ");
export function barcode(teks, modul, tinggi) {
  const [, huruf, angka] = teks.match(/^([A-Z]*)((?:\d\d)*)$/);
  const kode = [104, ...[...huruf].map((c) => c.charCodeAt(0) - 32), 99, ...angka.match(/../g).map(Number)];
  kode.push(kode.reduce((s, k, i) => s + k * Math.max(1, i), 0) % 103, 106);
  let x = 0, batang = "";
  for (const k of kode) [...C128[k]].forEach((w, i) => { if (i % 2 === 0) batang += `<rect x="${x * modul}" width="${w * modul}" height="${tinggi}"/>`; x += +w; });
  return `<svg width="${x * modul}" height="${tinggi}" fill="#000" shape-rendering="crispEdges" style="display:block">${batang}</svg>`;
}

// ---- teks ----
export const t = (s, isi, x = "") => `<div style="font-size:${s}px;line-height:${s >= 26 ? 1.16 : 1.3};${x}">${isi}</div>`;

// ---- bingkai ----
export const statusBar = (warna = "var(--text)") => `<div style="height:32px;padding:0 20px;display:flex;align-items:center;justify-content:space-between;color:${warna};font-size:13px;font-weight:500"><span>14.07</span>
<svg width="38" height="12" viewBox="0 0 38 12" fill="currentColor"><path d="M0 12 12 0v12z"/><rect x="18" y="1" width="17" height="10" rx="2.500"/><rect x="36" y="4" width="2" height="4" rx="1"/></svg></div>`;
export const navBar = `<div style="position:absolute;left:0;right:0;bottom:8px;display:flex;justify-content:center"><i style="width:108px;height:4px;border-radius:2px;background:var(--text)"></i></div>`;
export const hp = (isi, latar = "var(--win)") => `<div class="hp" style="background:${latar}">${isi}${navBar}</div>`;
export const tombolIkon = (n, warna = "currentColor", s = 24) => `<div style="width:48px;height:48px;display:grid;place-items:center;color:${warna};flex:none">${ikon(n, s)}</div>`;

export function papan({ huruf, nama, ide, rona, css = "", layar }) {
  const bagian = (gelap) => {
    const c = palet(rona, gelap);
    const l = layar(gelap);
    const cap = (s) => `<div class="cap">${s}</div>`;
    return `<section style="${Object.entries(c).map(([k, v]) => `--${k}:${v}`).join(";")};background:var(--wall);color:var(--text)">
      <h2>${gelap ? "Mode gelap" : "Mode terang"}</h2>
      <div class="dua"><div>${cap("Layar utama")}${l.utama}</div><div>${cap("Detail paket")}${l.detail}</div></div>
      <div class="dua" style="margin-top:32px"><div style="padding-left:16px">${cap("Widget 4×2")}<div class="w" style="width:328px;height:168px">${l.w42}</div>
      <div style="height:20px"></div>${cap("Widget 4×1")}<div class="w" style="width:328px;height:80px">${l.w41}</div></div>
      <div>${cap(l.cap22)}<div class="w" style="width:160px;height:168px">${l.w22}</div></div></div></section>`;
  };
  return `<!doctype html><meta charset="utf-8"><style>
  *{box-sizing:border-box;margin:0}
  @font-face{font-family:R;src:local("Roboto"),local("Roboto-Regular");font-weight:400}
  @font-face{font-family:R;src:local("Roboto Medium"),local("Roboto-Medium");font-weight:500}
  @font-face{font-family:R;src:local("Roboto Bold"),local("Roboto-Bold");font-weight:700}
  body{width:880px;font-family:R,Roboto,sans-serif;font-variant-numeric:tabular-nums;background:#fff;color:#16191a;-webkit-font-smoothing:antialiased}
  header{padding:44px 60px 40px;display:flex;gap:28px;align-items:center}
  header b{font-size:104px;line-height:.8;font-weight:700;width:84px}
  header h1{font-size:44px;font-weight:700;line-height:1.1;letter-spacing:-.5px}
  header p{font-size:21px;line-height:1.4;margin-top:6px;color:#3c4346}
  section{padding:36px 60px 52px}
  h2{font-size:24px;font-weight:700;color:var(--cap);margin-bottom:20px}
  .cap{font-size:17px;font-weight:500;color:var(--cap);margin-bottom:10px}
  .dua{display:grid;grid-template-columns:360px 360px;gap:40px}
  .hp{width:360px;height:806px;border-radius:30px;overflow:hidden;position:relative}
  .w{border-radius:26px;overflow:hidden;position:relative;background:var(--surf)}
  .bawah{position:absolute;left:0;right:0;bottom:24px;padding:12px 16px}
  .ell{white-space:nowrap;overflow:hidden;text-overflow:ellipsis}
  .baris{display:flex;align-items:center}
  ${css}</style><header><b>${huruf}</b><div><h1>${nama}</h1><p>${ide}</p></div></header>${bagian(false)}${bagian(true)}`;
}
