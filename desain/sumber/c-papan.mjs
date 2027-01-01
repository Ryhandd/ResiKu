import { papan, hp, statusBar, tombolIkon, ikon, t } from "./dasar.mjs";

/** Satu baris huruf balik. Tiap huruf satu keping dengan belahan di tengah, sel kosong tetap digambar. */
function keping(teks, n, { w, h, s, nyala, salah, ikon: ik, ujung, celah = 2 }) {
  const bg = nyala ? "var(--pri)" : "var(--surf2)", fg = nyala ? "var(--onpri)" : salah ? "var(--err)" : "var(--text)";
  const sel = [...teks.padEnd(n)].map((c) => c.trim());
  if (ik) sel.unshift(ikon(ik, s * 0.95, 3));
  if (ujung) sel[n - 1] = ikon(ujung, s * 0.95, 2.8);
  return `<div style="display:flex;gap:${celah}px">${sel.map((c) => `<div style="width:${w}px;height:${h}px;border-radius:3px;background:${bg};color:${fg};font-size:${s}px;font-weight:700;display:grid;place-items:center;position:relative;line-height:1">${c}
    <i style="position:absolute;left:0;right:0;top:${h / 2 - 0.5}px;height:1px;background:var(--belah)"></i></div>`).join("")}</div>`;
}

const baris = (nama, st, ket, ik, salah) => `<div style="padding:12px 16px 14px;border-top:1px solid var(--line)"><div class="baris" style="justify-content:space-between;margin-bottom:8px">${t(16, nama)}${t(16, ket, "color:var(--text2)")}</div>
  ${keping(st, 13, { w: 21.5, h: 34, s: 19, salah, ikon: ik })}</div>`;

const utama = hp(`${statusBar()}<div class="baris" style="height:48px;padding:0 4px 0 16px;justify-content:space-between">${t(16, "ResiKu", "font-weight:500")}${tombolIkon("setelan")}</div>
  <div style="padding:16px 16px 24px"><div class="baris" style="justify-content:space-between;margin-bottom:12px">${t(16, "Sepatu futsal", "font-weight:500")}${t(16, "Manado 13.40")}</div>
  ${keping("LAGI DIANTAR", 12, { w: 25.5, h: 46, s: 27, nyala: 1 })}<div style="height:4px"></div>${keping("KE RUMAHMU", 12, { w: 25.5, h: 46, s: 27, nyala: 1, ujung: "rumah" })}</div>
  ${baris("Buku kalkulus", "GAGAL DIANTAR", "Manado 10.52", "masalah", true)}
  ${baris("Kabel USB-C", "SAMPAI KOTAMU", "Manado 11.30", "kota")}
  ${baris("Casing HP", "DI JALAN", "Makassar 09.12", "jalan")}
  <div class="baris" style="padding:14px 16px;justify-content:space-between;border-top:1px solid var(--line);color:var(--text2)">${t(16, "Selesai, 6 paket")}${ikon("bawah")}</div>
  <div class="bawah" style="background:var(--win)"><div class="baris" style="height:56px;border-radius:8px;background:var(--surf);padding:4px 4px 4px 16px;justify-content:space-between">${t(16, "Nomor resi", "color:var(--text2)")}
  <div class="baris" style="height:48px;border-radius:5px;padding:0 18px 0 14px;gap:8px;background:var(--pric);color:var(--onpric);font-size:16px;font-weight:500">${ikon("tempel", 20)}Tempel</div></div></div>`);

const catatan = (jam, kota, judul) => `<div class="baris" style="height:36px;padding:0 16px">${t(16, jam, "width:64px;font-weight:500")}${t(16, kota, "width:92px;color:var(--text2)")}${t(16, judul, "flex:1;white-space:nowrap")}</div>`;
const hari = (s) => `<div style="padding:10px 16px 2px;border-top:1px solid var(--line);margin-top:6px">${t(14, s, "color:var(--text2);font-weight:500")}</div>`;
const label = (s) => t(14, s, "color:var(--text2);margin-bottom:6px");
const detail = hp(`${statusBar()}<div class="baris" style="height:48px;padding:0 4px">${tombolIkon("kembali")}${t(16, "Sepatu futsal", "font-weight:500;flex:1")}${tombolIkon("ubah", "currentColor", 22)}</div>
  <div style="padding:16px 16px 0">${keping("LAGI DIANTAR", 12, { w: 25.5, h: 50, s: 28, nyala: 1 })}<div style="height:4px"></div>${keping("KE RUMAHMU", 12, { w: 25.5, h: 50, s: 28, nyala: 1, ujung: "rumah" })}
  <div class="baris" style="gap:20px;margin-top:20px"><div>${label("Kota")}${keping("MANADO", 8, { w: 20, h: 32, s: 18 })}</div><div>${label("Berangkat")}${keping("13.40", 5, { w: 20, h: 32, s: 18 })}</div></div>
  <div class="baris" style="justify-content:space-between;margin:20px 0 8px;color:var(--text2)">${t(14, "SPXID012345678901")}${t(14, "Dicek 14.05")}</div></div>
  ${hari("Hari ini")}${catatan("11.05", "Manado", "Sampai di kotamu")}
  ${hari("Kemarin, 24 Desember")}${catatan("22.10", "Makassar", "Berangkat ke Manado")}${catatan("19.30", "Makassar", "Tiba di tempat transit")}
  ${hari("Rabu, 23 Desember")}${catatan("20.15", "Jakarta", "Di jalan")}${catatan("16.02", "Jakarta", "Diambil kurir")}
  <div class="bawah baris" style="background:var(--win);justify-content:space-between;padding:10px 12px 8px 16px"><div class="baris" style="height:48px;border-radius:8px;padding:0 16px 0 14px;gap:8px;font-size:16px;font-weight:500;background:var(--pri);color:var(--onpri)">${ikon("ulang", 20)}Cek sekarang</div>
  ${[["salin", "Salin"], ["situs", "Situs"], ["bagikan", "Bagikan"]].map(([i, s]) => `<div style="width:52px;height:48px;display:flex;flex-direction:column;align-items:center;justify-content:center;gap:4px">${ikon(i, 22)}<span style="font-size:12px;line-height:14px">${s}</span></div>`).join("")}</div>`);

const kecil = (nama, st, salah) => `<div class="baris" style="justify-content:space-between;height:26px">${t(14, nama)}${keping(st, 13, { w: 13, h: 20, s: 12, celah: 1, salah, ikon: salah ? "masalah" : "jalan" })}</div>`;
const w42 = `<div style="padding:4px 12px 0 16px"><div class="baris" style="height:44px;margin-right:-10px;justify-content:space-between">${t(14, "Sepatu futsal, Manado 13.40", "font-weight:500")}<div class="baris">${t(12, "Dicek 14.05", "color:var(--text2);margin-right:-6px")}${tombolIkon("ulang", "currentColor", 20)}</div></div>
  <div style="margin-bottom:11px">${keping("LAGI DIANTAR", 12, { w: 21, h: 40, s: 23, nyala: 1, ikon: "rumah" })}</div>${kecil("Buku kalkulus", "GAGAL DIANTAR", true)}${kecil("Casing HP", "DI JALAN")}</div>`;
const w41 = `<div class="baris" style="height:100%;padding-left:16px;justify-content:space-between"><div>${keping("LAGI DIANTAR", 12, { w: 18, h: 34, s: 19, nyala: 1, ikon: "rumah" })}
  <div class="baris" style="margin-top:6px;justify-content:space-between">${t(12, "Sepatu futsal, Manado 13.40")}${t(12, "Dicek 14.05", "color:var(--text2)")}</div></div>${tombolIkon("ulang", "currentColor", 20)}</div>`;
const w22 = `<div style="padding:14px 0 0 14px">${t(14, "Casing HP")}<div style="position:absolute;right:2px;top:0">${tombolIkon("ulang", "currentColor", 20)}</div>
  <div style="margin-top:16px">${keping("DI", 6, { w: 20, h: 30, s: 18, ujung: "jalan" })}<div style="height:3px"></div>${keping("JALAN", 6, { w: 20, h: 30, s: 18 })}</div>${t(14, "Makassar 09.12", "margin-top:8px")}${t(12, "Dicek 14.05", "color:var(--text2)")}</div>`;

export default papan({
  huruf: "C", nama: "Papan keberangkatan", rona: 225,
  ide: "Satu paket satu baris seperti papan bandara. Hurufnya berbalik satu per satu saat status berubah.",
  css: `section{--belah:color-mix(in srgb,var(--win) 38%,transparent)}`,
  layar: () => ({ utama, detail, w42, w41, w22, cap22: "Widget 2×2, paket biasa" }),
});
