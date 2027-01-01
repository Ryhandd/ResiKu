// Ubah hasil mentah sumber (cekresi) jadi bentuk yang dipakai aplikasi.
// Tahap perjalanan paket (stage): 0 Resi dibuat, 1 Diambil kurir, 2 Di jalan,
// 3 Sampai di kotamu, 4 Lagi diantar, 5 Diterima. Semua aturan teks ada di sini,
// jadi kalau kurir ganti istilah cukup update Worker tanpa rilis ulang aplikasi.

// Urut dari tahap paling akhir. Pola pertama yang cocok menang.
const RULES = [
  [5, /delivered|terkirim|telah diterima|sudah diterima|sampai tujuan|diterima oleh|received by \[|signed|berhasil diantar|diterima penerima|sukses diterima|tiba di alamat penerima/i],
  [4, /out for delivery|sedang (di)?(antar|kirim)|dengan kurir|dibawa kurir|courier is delivering|menuju alamat|delivering|akan diantar|lagi diantar|gagal diantar|di ?antar(?!.*gagal)/i],
  [3, /destination hub|arrived at (the )?destination|tiba di (gudang )?(tujuan|kotamu|kota tujuan)|sampai di (gudang )?(tujuan|kotamu|kota tujuan)|inbound at destination|tiba di hub tujuan|sampai di hub|inbound.*(destination|tujuan)/i],
  [1, /diambil|pick ?up|dijemput|received by (jne|jnt|kurir|counter)|diterima (oleh )?(kurir|counter)|drop ?off|tiba di (counter|agen)|received at (counter|origin|branch)|shipment received|paket diterima/i],
  [0, /resi dibuat|order created|shipment created|pesanan dibuat|booking|data (resi )?(diterima|masuk)|awb created|created/i],
  [2, /in ?transit|transit|berangkat|departed|shipped|dikirim|on process|dalam pengiriman|arrived at|tiba di|received at|sorting|inbound|outbound|gateway|diserahkan ke|diteruskan|proses|manifest|menuju/i],
];

const FAILED = /gagal|failed|tidak (ada )?orang|penerima tidak|alamat tidak ditemukan|return to sender|retur|dikembalikan|refused|menolak|tidak dapat diantar|lokasi tidak ditemukan/i;

/** Tahap dari satu teks peristiwa, atau -1 kalau tidak cocok pola apa pun. */
export function stageOf(text) {
  const t = String(text || "");
  for (const [stage, re] of RULES) if (re.test(t)) return stage;
  return -1;
}

/** Ambil nama kota dari bracket / kalimat, kalau ada. */
export function cityOf(text) {
  const t = String(text || "");
  const bracket = t.match(/\[([^\]]+)\]/);
  if (bracket) {
    const parts = bracket[1].split("|").map((s) => s.trim()).filter(Boolean);
    const last = parts[parts.length - 1] || "";
    // buang potongan yang cuma tanggal
    const city = last.replace(/\d{1,2}[-/ ]\w+[-/ ]\d{2,4}.*$/, "").replace(/[,|\s]+$/, "").trim();
    if (city && !/^\d{1,2}[-/]\d/.test(city)) return city;
    if (parts.length && /^\d{1,2}[-/]/.test(parts[0])) {
      const alt = parts.filter((p) => !/^\d{1,2}[-/ ]/.test(p) && !/^\d{1,2}[:.]\d{2}/.test(p));
      if (alt.length) return alt[alt.length - 1];
    }
  }
  const m = t.match(/\b(?:di|at|from|to)\s+([A-Z][a-zA-Z ']+?)(?:[,.\])]|$)/);
  return m ? m[1].trim() : "";
}

/** Ringkas perjalanan paket: stage tertinggi, gagal atau tidak, kota terakhir. */
export function normalize(raw, now = new Date()) {
  const history = Array.isArray(raw.history) ? raw.history.filter((e) => e && e.description) : [];
  const stages = history.map((e) => stageOf(e.description));

  let maxStage = stageOf(`${raw.status || ""}`);
  for (const s of stages) if (s > maxStage) maxStage = s;

  const latest = history[0] || {};
  const latestStage = stages[0] ?? -1;
  const latestText = `${latest.description || ""} ${raw.status || ""} ${raw.lastUpdate || ""}`;
  const failed = !(latestStage === 5 || maxStage === 5) && FAILED.test(latestText);
  if (maxStage < 0) maxStage = 0;

  // tandai peristiwa yang menaikkan tahap (dibaca dari yang terlama ke terbaru)
  const keys = new Array(history.length).fill(false);
  let running = -1;
  for (let i = history.length - 1; i >= 0; i--) {
    const s = stages[i];
    if (s > running) {
      keys[i] = true;
      running = s;
    }
  }
  if (history.length && !keys[history.length - 1]) keys[history.length - 1] = true;

  const outHistory = history.map((e, i) => ({
    time: String(e.time || ""),
    description: String(e.description || ""),
    stage: stages[i],
    key: keys[i],
  }));

  return {
    courier: String(raw.courier || ""),
    trackingNumber: String(raw.trackingNumber || ""),
    status: String(raw.status || ""),
    stage: maxStage,
    failed,
    city: cityOf(latest.description || raw.lastUpdate || ""),
    lastUpdate: String(raw.lastUpdate || latest.description || ""),
    shippedAt: String(raw.shippedAt || ""),
    sender: String(raw.sender || ""),
    destination: String(raw.destination || ""),
    checkedAt: now.toISOString(),
    history: outHistory,
  };
}
