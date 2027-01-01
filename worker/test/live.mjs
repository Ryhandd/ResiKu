// Uji langsung ke cekresi.com lewat handler Worker. Jalankan: node worker/test/live.mjs <resi...>
import worker from "../src/index.js";

const numbers = process.argv.slice(2);
if (!numbers.length) numbers.push("JP4277832672");
for (const n of numbers) {
  const res = await worker.fetch(new Request("https://x/api/track/" + n));
  const j = await res.json();
  if (j.ok) {
    const d = j.data;
    console.log(res.status, n, d.courier, "| stage", d.stage, d.failed ? "GAGAL" : "", "| kota:", d.city, "| riwayat:", d.history.length, "|", d.status);
  } else {
    console.log(res.status, n, j.error);
  }
}
