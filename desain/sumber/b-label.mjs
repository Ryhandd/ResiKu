import { papan, hp, statusBar, tombolIkon, ikon, t, barcode } from "./dasar.mjs";

const RESI = "SPXID012345678901"; // nomor contoh
const G = "2px solid var(--text)";
const besar = (s, isi, x = "") => `<div class="k" style="font-size:${s}px;line-height:1;${x}">${isi}</div>`;
const status = (s, isi, tanda, warna = "inherit") => `<div class="baris" style="gap:${s * 0.25}px;color:${warna}">${ikon(tanda, s * 0.9, 2.6)}<div class="k" style="font-size:${s}px;line-height:1.08">${isi}</div></div>`;

const baris = (kode, nama, st, tanda, ket, tahap, salah) => `<div class="baris" style="border-bottom:${G};height:92px;align-items:stretch">
  <div style="flex:1;padding:0 16px;display:flex;flex-direction:column;justify-content:center;gap:3px">${status(26, st, tanda, salah ? "var(--err)" : "inherit")}${t(16, ket)}${t(14, nama, "color:var(--text2)")}</div>
  <div style="width:92px;border-left:${G};display:flex;flex-direction:column;justify-content:center;align-items:center;gap:6px">${besar(38, kode)}${t(14, `Tahap ${tahap}`, "color:var(--text2);line-height:1")}</div></div>`;

const utama = hp(`${statusBar()}<div class="baris" style="height:48px;padding:0 4px 0 16px;justify-content:space-between;border-bottom:${G}">${besar(24, "ResiKu")}${tombolIkon("setelan")}</div>
  <div style="background:var(--pri);color:var(--onpri);border-bottom:${G}">
    <div style="padding:16px 16px 14px;border-bottom:2px solid var(--onpri)"><div class="baris" style="justify-content:space-between;align-items:flex-start">${besar(46, "Lagi diantar<br>ke rumahmu", "letter-spacing:-.5px")}${ikon("rumah", 40, 2.4)}</div></div>
    <div class="baris" style="align-items:stretch;height:84px"><div style="flex:1;padding:0 16px;display:flex;flex-direction:column;justify-content:center;gap:4px">${t(16, "Manado, berangkat 13.40")}${t(16, "Sepatu futsal")}</div>
    <div style="width:92px;border-left:2px solid var(--onpri);display:flex;flex-direction:column;justify-content:center;align-items:center;gap:6px">${besar(38, "MDC")}${t(14, "Tahap 5/6", "line-height:1")}</div></div></div>
  ${baris("MDC", "Buku kalkulus", "Gagal diantar", "galat", "Manado 10.52", "5/6", true)}
  ${baris("MDC", "Kabel USB-C", "Sampai di kotamu", "kota", "Manado 11.30", "4/6")}
  ${baris("UPG", "Casing HP", "Di jalan", "jalan", "Makassar 09.12", "3/6")}
  <div class="baris" style="padding:12px 16px;justify-content:space-between">${t(16, "Selesai, 6 paket")}${ikon("bawah")}</div>
  <div class="bawah" style="background:var(--win)"><div class="baris" style="height:56px;border:${G};padding-left:14px;justify-content:space-between">${t(16, "Nomor resi", "color:var(--text2)")}
  <div class="baris" style="height:100%;padding:0 18px 0 14px;gap:8px;background:var(--text);color:var(--win);font-size:16px;font-weight:500">${ikon("tempel", 20)}Tempel</div></div></div>`);

const sel = (judul, kode, kota, x = "") => `<div style="flex:1;padding:8px 12px 10px;${x}"><div class="baris" style="justify-content:space-between">${t(14, judul, "color:var(--text2)")}${t(14, kota)}</div>${besar(64, kode, "margin-top:2px;letter-spacing:-1px")}</div>`;
const catatan = (jam, judul, kota, akhir) => `<div class="baris" style="height:32px;${akhir ? "" : "border-bottom:1px solid var(--line)"}">${t(14, jam, "width:56px;padding-left:12px")}${t(14, judul, "flex:1;font-weight:500")}${t(14, kota, "color:var(--text2);padding-right:12px")}</div>`;
const hari = (s) => `<div style="background:var(--surf2);padding:4px 12px">${t(14, s, "font-weight:500")}</div>`;

const detail = hp(`${statusBar()}<div class="baris" style="height:48px;padding:0 4px">${tombolIkon("kembali")}${t(16, "Sepatu futsal", "font-weight:500;flex:1")}${tombolIkon("ubah", "currentColor", 22)}</div>
  <div style="margin:0 12px;border:${G}">
    <div style="background:var(--pri);color:var(--onpri);padding:14px 12px 12px;border-bottom:${G}"><div class="baris" style="justify-content:space-between;align-items:flex-start">${besar(40, "Lagi diantar<br>ke rumahmu")}<div style="display:flex;flex-direction:column;align-items:flex-end;gap:8px">${ikon("rumah", 34, 2.4)}${t(14, "Tahap 5/6", "line-height:1")}</div></div>${t(16, "Manado, berangkat 13.40", "margin-top:6px")}</div>
    <div class="baris" style="align-items:stretch;border-bottom:${G}">${sel("Dari", "CGK", "Jakarta", `border-right:${G}`)}${sel("Ke", "MDC", "Manado")}</div>
    <div style="border-bottom:${G};background:#fff;color:#000;padding:12px 0 8px;display:flex;flex-direction:column;align-items:center">${barcode(RESI, 1.5, 60)}${t(14, RESI, "letter-spacing:2px;margin-top:4px")}</div>
    <div class="baris" style="border-bottom:${G};padding:6px 12px;justify-content:space-between">${t(14, "SPX")}${t(14, "Dicek 14.05")}</div>
    ${hari("Hari ini")}${catatan("11.05", "Sampai di kotamu", "Manado", 1)}
    ${hari("Kemarin, 24 Desember")}${catatan("22.10", "Berangkat ke Manado", "Makassar")}${catatan("19.30", "Tiba di tempat transit", "Makassar", 1)}
    ${hari("Rabu, 23 Desember")}${catatan("20.15", "Di jalan", "Jakarta", 1)}</div>
  <div class="bawah baris" style="background:var(--win);justify-content:space-between;padding:10px 12px 8px"><div class="baris" style="height:48px;padding:0 16px 0 14px;gap:8px;font-size:16px;font-weight:500;background:var(--text);color:var(--win)">${ikon("ulang", 20)}Cek sekarang</div>
  ${[["salin", "Salin"], ["situs", "Situs"], ["bagikan", "Bagikan"]].map(([i, s]) => `<div style="width:52px;height:48px;display:flex;flex-direction:column;align-items:center;justify-content:center;gap:4px">${ikon(i, 22)}<span style="font-size:12px;line-height:14px">${s}</span></div>`).join("")}</div>`);

const g = "2px solid currentColor";
const kecil = (kode, nama, st, salah, atas) => `<div class="baris" style="height:32px;align-items:stretch;${atas ? "border-bottom:1px solid var(--dim)" : ""}">
  <div class="baris" style="flex:1;padding:0 12px 0 16px;justify-content:space-between">${t(14, nama)}<div class="baris" style="gap:4px;font-size:14px;font-weight:500;${salah ? "color:var(--err)" : ""}">${ikon(salah ? "galat" : "jalan", 15, 2.6)}${st}</div></div><div style="width:92px;border-left:${G};display:grid;place-items:center">${besar(20, kode)}</div></div>`;
const w42 = `<div style="background:var(--pri);color:var(--onpri);height:102px;display:flex;border-bottom:${G}"><div style="flex:1;padding:13px 0 0 16px;position:relative">${status(28, "Lagi diantar", "rumah")}${t(14, "Manado 13.40, Sepatu futsal", "margin-top:5px")}${t(12, "Dicek 14.05", "margin-top:4px")}<div style="position:absolute;right:2px;bottom:2px">${tombolIkon("ulang", "currentColor", 20)}</div></div>
  <div style="width:92px;border-left:${g};display:grid;place-items:center">${besar(44, "MDC")}</div></div>
  ${kecil("MDC", "Buku kalkulus", "Gagal diantar", true, true)}${kecil("UPG", "Casing HP", "Di jalan")}`;
const w41 = `<div style="background:var(--pri);color:var(--onpri);height:100%;display:flex"><div style="flex:1;padding-left:16px;display:flex;flex-direction:column;justify-content:center">${status(24, "Lagi diantar", "rumah")}${t(13, "Manado 13.40, Sepatu futsal", "margin-top:3px;white-space:nowrap")}${t(12, "Dicek 14.05")}</div><div style="align-self:center">${tombolIkon("ulang", "currentColor", 20)}</div>
  <div style="width:88px;border-left:${g};display:grid;place-items:center;padding-right:4px">${besar(40, "MDC")}</div></div>`;
const w22 = `<div style="padding:14px 16px;height:100%;display:flex;flex-direction:column">${t(14, "Kemeja batik")}
  <div style="flex:1;display:grid;place-items:center"><div style="transform:rotate(-7deg);border:3px solid var(--pri);border-radius:6px;color:var(--pri);padding:8px 10px 6px;text-align:center">${besar(25, "DITERIMA")}${t(12, "24 Des 16.20", "font-weight:500;margin-top:2px")}</div></div>
  ${t(12, "Dicek 16.31", "color:var(--text2)")}</div>`;

export default papan({
  huruf: "B", nama: "Label resi", rona: 225,
  ide: "Seperti label pengiriman: hitam putih, kode kota besar, barcode yang bisa discan, stempel saat diterima.",
  css: `.k{font-family:Bahnschrift;font-stretch:75%;font-weight:700}`,
  layar: () => ({ utama, detail, w42, w41, w22, cap22: "Widget 2×2, sudah diterima" }),
});
