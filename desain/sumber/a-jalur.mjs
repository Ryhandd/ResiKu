import { papan, hp, statusBar, tombolIkon, ikon, ikonDi, t } from "./dasar.mjs";

/** Garis enam perhentian. [di] = perhentian paket sekarang (0-5). Yang sudah lewat tebal, sisanya tipis, ujungnya palang rumah. */
function jalur({ w, x0 = 28, x1 = w - 28, h = 28, di, r = 5, R = 12, tebal = 6, warna = "var(--pri)", sisa = "var(--dim)", latar = "var(--win)", simbol, isi = latar, putus = false }) {
  const y = h / 2, x = (i) => x0 + ((x1 - x0) * i) / 5, akhir = x(5);
  let s = `<line x1="${x(di)}" x2="${akhir}" y1="${y}" y2="${y}" stroke="${sisa}" stroke-width="2" ${putus ? 'stroke-dasharray="2 5"' : ""}/>
    <line x1="0" x2="${x(di)}" y1="${y}" y2="${y}" stroke="${warna}" stroke-width="${tebal}"/>`;
  for (let i = 0; i < 5; i++) {
    if (i < di) s += `<circle cx="${x(i)}" cy="${y}" r="${r}" fill="${latar}" stroke="${warna}" stroke-width="${Math.max(2, tebal / 2)}"/>`;
    else if (i > di) s += `<circle cx="${x(i)}" cy="${y}" r="${r - 1}" fill="${latar}" stroke="${sisa}" stroke-width="2"/>`;
  }
  s += `<rect x="${akhir - 2}" y="${y - r - 4}" width="4" height="${(r + 4) * 2}" rx="1" fill="${sisa}"/>`;
  s += `<circle cx="${x(di)}" cy="${y}" r="${R + 3}" fill="${latar}"/><circle cx="${x(di)}" cy="${y}" r="${R}" fill="${warna}"/>`;
  if (simbol) s += ikonDi(simbol, x(di), y, R * 1.35, isi, 2.8);
  return `<svg width="${w}" height="${h}" style="display:block">${s}</svg>`;
}
const diBlok = { warna: "var(--onpri)", sisa: "var(--pridim)", latar: "var(--pri)", simbol: "rumah" };

const kolomResi = `<div class="bawah" style="background:var(--win)"><div class="baris" style="height:56px;border-radius:28px;background:var(--surf);padding:4px 4px 4px 20px;justify-content:space-between">
  ${t(16, "Nomor resi", "color:var(--text2)")}<div class="baris" style="height:48px;border-radius:24px;padding:0 20px 0 16px;gap:8px;background:var(--pric);color:var(--onpric);font-size:16px;font-weight:500">${ikon("tempel", 20)}Tempel</div></div></div>`;

const baris = (nama, status, kota, jam, opt) => `<div style="padding:14px 0 8px"><div class="baris" style="padding:0 16px;justify-content:space-between;align-items:flex-end">
  <div>${t(14, nama, "color:var(--text2)")}${t(20, status, `font-weight:500;color:${opt.salah ? "var(--err)" : "var(--text)"}`)}</div>
  <div style="text-align:right">${t(16, kota)}${t(14, jam, "color:var(--text2)")}</div></div>
  <div style="margin-top:6px">${jalur({ w: 360, ...opt })}</div></div>`;

const utama = hp(`<div style="background:var(--pri);color:var(--onpri);padding-bottom:18px">${statusBar("var(--onpri)")}
  <div class="baris" style="height:48px;padding:0 4px 0 16px;justify-content:space-between">${t(16, "ResiKu", "font-weight:500")}${tombolIkon("setelan")}</div>
  <div style="padding:10px 16px 0">${t(16, "Sepatu futsal")}${t(32, "Lagi diantar<br>ke rumahmu", "font-weight:500;letter-spacing:-.3px;margin:2px 0 6px")}${t(16, "Manado, berangkat 13.40")}</div>
  <div style="margin-top:18px">${jalur({ w: 360, h: 36, di: 4, r: 6, R: 15, tebal: 8, ...diBlok })}</div>
  <div class="baris" style="padding:4px 16px 0;justify-content:space-between">${t(14, "Jakarta")}${t(14, "Rumah")}</div></div>
  ${baris("Buku kalkulus", "Gagal diantar", "Manado", "10.52", { di: 4, warna: "var(--err)", simbol: "masalah", putus: true, salah: true })}
  ${baris("Kabel USB-C", "Sampai di kotamu", "Manado", "11.30", { di: 3, simbol: "kota" })}
  ${baris("Casing HP", "Di jalan", "Makassar", "09.12", { di: 2, simbol: "jalan" })}
  <div class="baris" style="padding:12px 16px;justify-content:space-between;color:var(--text2)">${t(16, "Selesai, 6 paket")}${ikon("bawah")}</div>${kolomResi}`);

// Garis tegak di detail: satu garis dari ujung bawah riwayat sampai ke palang rumah.
const X = 36;
const catatan = (judul, kota, jam, tahap, awal) => `<div style="position:relative;height:${tahap ? 50 : 46}px;padding:3px 16px 0 68px">
  <svg width="72" height="50" style="position:absolute;left:0;top:0">${awal ? `<rect x="${X - 6}" y="14" width="12" height="40" fill="var(--win)"/>` : ""}${tahap
    ? `<circle cx="${X}" cy="14" r="7" fill="var(--win)" stroke="var(--pri)" stroke-width="4"/>`
    : `<rect x="${X}" y="12" width="12" height="4" rx="2" fill="var(--pri)"/>`}</svg>
  <div class="baris" style="justify-content:space-between">${t(16, judul, tahap ? "font-weight:500" : "")}${t(14, jam, "color:var(--text2)")}</div>${t(14, kota, "color:var(--text2)")}</div>`;
const hari = (s) => `<div style="padding:8px 16px 6px 68px">${t(14, s, "font-weight:500;color:var(--pri)")}</div>`;
const aksi = (gayaUtama, gayaLain = "") => `<div class="bawah baris" style="background:var(--win);justify-content:space-between;padding:10px 12px 8px 16px">
  <div class="baris" style="height:48px;padding:0 18px 0 14px;gap:8px;font-size:16px;font-weight:500;${gayaUtama}">${ikon("ulang", 20)}Cek sekarang</div>
  ${[["salin", "Salin"], ["situs", "Situs"], ["bagikan", "Bagikan"]].map(([i, s]) => `<div style="width:52px;height:48px;display:flex;flex-direction:column;align-items:center;justify-content:center;gap:4px;color:var(--text);${gayaLain}">${ikon(i, 22)}<span style="font-size:12px;line-height:14px">${s}</span></div>`).join("")}</div>`;

const detail = hp(`<div style="background:var(--pri);color:var(--onpri);position:relative;height:256px">${statusBar("var(--onpri)")}
  <div class="baris" style="height:48px;padding:0 4px">${tombolIkon("kembali")}${t(16, "Sepatu futsal", "font-weight:500;flex:1")}${tombolIkon("ubah", "currentColor", 22)}</div>
  <svg width="72" height="170" style="position:absolute;left:0;top:86px"><line x1="${X}" x2="${X}" y1="18" y2="70" stroke="var(--pridim)" stroke-width="2"/><rect x="${X - 9}" y="16" width="18" height="4" rx="1" fill="var(--pridim)"/>
    <line x1="${X}" x2="${X}" y1="70" y2="170" stroke="var(--onpri)" stroke-width="8"/><circle cx="${X}" cy="70" r="19" fill="var(--pri)"/><circle cx="${X}" cy="70" r="16" fill="var(--onpri)"/>${ikonDi("rumah", X, 70, 20, "var(--pri)", 2.6)}</svg>
  <div style="position:absolute;left:68px;right:16px;top:95px">${t(14, "Diterima")}</div>
  <div style="position:absolute;left:68px;right:16px;top:134px">${t(32, "Lagi diantar<br>ke rumahmu", "font-weight:500;letter-spacing:-.3px")}${t(16, "Manado, berangkat 13.40", "margin-top:6px")}</div></div>
  <div style="position:relative"><i style="position:absolute;left:${X - 4}px;top:0;width:8px;height:424px;background:var(--pri)"></i>
  <div class="baris" style="position:relative;padding:12px 16px 6px 68px;justify-content:space-between;color:var(--text2)">${t(14, "SPXID012345678901")}${t(14, "Dicek 14.05")}</div>
  <div style="position:relative">${hari("Hari ini")}${catatan("Sampai di kotamu", "Gudang Manado", "11.05", 1)}
  ${hari("Kemarin, 24 Desember")}${catatan("Berangkat ke Manado", "Makassar", "22.10")}${catatan("Tiba di tempat transit", "Makassar", "19.30")}
  ${hari("Rabu, 23 Desember")}${catatan("Di jalan", "Jakarta", "20.15", 1)}${catatan("Diambil kurir", "Jakarta", "16.02", 1)}${catatan("Resi dibuat", "Jakarta", "14.20", 1, 1)}</div></div>
  ${aksi("border-radius:24px;background:var(--pri);color:var(--onpri)")}`);

const kecil = (nama, status, opt, salah, tanda = "jalan") => `<div class="baris" style="height:28px;padding:0 16px;gap:10px">${t(14, nama, "width:92px")}
  ${jalur({ w: 76, x0: 6, x1: 72, h: 16, r: 2.5, R: 5, tebal: 3, latar: "var(--surf)", ...opt })}<div class="baris" style="flex:1;justify-content:flex-end;gap:4px;font-size:14px;font-weight:500;white-space:nowrap;${salah ? "color:var(--err)" : ""}">${ikon(salah ? "galat" : tanda, 15, 2.6)}${status}</div></div>`;

const w42 = `<div style="background:var(--pri);color:var(--onpri);height:102px;position:relative"><div style="padding:12px 0 0 16px">${t(22, "Lagi diantar", "font-weight:500")}
  <div class="baris" style="padding-right:16px;justify-content:space-between;margin-top:1px">${t(14, "Sepatu futsal, Manado 13.40")}</div></div>
  <div style="position:absolute;right:4px;top:2px" class="baris">${t(12, "Dicek 14.05")}${tombolIkon("ulang", "currentColor", 20)}</div>
  <div style="position:absolute;left:0;bottom:6px">${jalur({ w: 328, x0: 24, x1: 306, h: 28, di: 4, r: 4.5, R: 11, tebal: 6, ...diBlok })}</div></div>
  <div style="padding-top:5px">${kecil("Buku kalkulus", "Gagal diantar", { di: 4, warna: "var(--err)" }, true)}${kecil("Casing HP", "Di jalan", { di: 2 })}</div>`;
const w41 = `<div style="background:var(--pri);color:var(--onpri);height:100%;position:relative"><div style="padding:8px 0 0 16px">${t(20, "Lagi diantar", "font-weight:500;line-height:24px")}${t(13, "Sepatu futsal, Manado 13.40", "line-height:17px")}</div>
  <div style="position:absolute;right:4px;top:0" class="baris">${t(12, "Dicek 14.05")}${tombolIkon("ulang", "currentColor", 20)}</div>
  <div style="position:absolute;left:0;bottom:4px">${jalur({ w: 328, x0: 24, x1: 306, h: 22, di: 4, r: 4, R: 9, tebal: 5, ...diBlok })}</div></div>`;
const w22 = `<div style="padding:14px 0 0 16px">${t(14, "Casing HP", "color:var(--text2)")}<div style="position:absolute;right:2px;top:0">${tombolIkon("ulang", "var(--text)", 20)}</div>
  ${t(24, "Di jalan", "font-weight:500;margin-top:14px")}${t(14, "Makassar 09.12", "margin-top:2px")}</div>
  <div style="position:absolute;left:0;bottom:34px">${jalur({ w: 160, x0: 18, x1: 142, h: 24, di: 2, r: 3.5, R: 9, tebal: 5, latar: "var(--surf)", simbol: "jalan" })}</div>
  <div style="position:absolute;left:16px;bottom:12px">${t(12, "Dicek 14.05", "color:var(--text2)")}</div>`;

export { w42, w41, w22 };

export default papan({
  huruf: "A", nama: "Jalur", rona: 225,
  ide: "Perjalanan paket digambar seperti jalur kereta. Makin ke kanan, makin dekat rumah.",
  layar: () => ({ utama, detail, w42, w41, w22, cap22: "Widget 2×2, paket biasa" }),
});
