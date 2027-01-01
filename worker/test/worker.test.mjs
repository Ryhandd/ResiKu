import test from "node:test";
import assert from "node:assert/strict";
import fs from "node:fs";
import { parseResult } from "../src/cekresi.js";
import { stageOf, cityOf, normalize } from "../src/normalize.js";
import worker from "../src/index.js";

const html = fs.readFileSync(new URL("./fixtures/cekresi-jnt.html", import.meta.url), "utf8");

test("parseResult membaca halaman hasil cekresi", () => {
  const r = parseResult(html);
  assert.equal(r.courier, "J&T Express");
  assert.equal(r.trackingNumber, "JP4277832672");
  assert.equal(r.status, "On Process");
  assert.equal(r.history.length, 1);
  assert.equal(r.history[0].time, "27 Oct 2026 13:30");
  assert.match(r.history[0].description, /Nomor telepon salah/);
});

test("parseResult null untuk halaman tanpa data", () => {
  assert.equal(parseResult("<html><body>Resi tidak ditemukan</body></html>"), null);
});

test("stageOf mengenali tahap tiap kalimat", () => {
  assert.equal(stageOf("Resi dibuat"), 0);
  assert.equal(stageOf("Paket diambil kurir"), 1);
  assert.equal(stageOf("Arrived at sorting center [Jakarta]"), 2);
  assert.equal(stageOf("Tiba di gudang tujuan"), 3);
  assert.equal(stageOf("Out for delivery [Bandung]"), 4);
  assert.equal(stageOf("Delivered to [Budi | Bandung]"), 5);
  assert.equal(stageOf("halo dunia"), -1);
});

test("normalize: delivered menang atas status lama dan tahap naik ditandai", () => {
  const n = normalize({
    courier: "JNE Express",
    trackingNumber: "CGK1",
    status: "ON PROCESS",
    history: [
      { time: "04-12-2026 13:42", description: "Delivered to [Budi | 04-12-2026 13:42 | Bandung]" },
      { time: "03-12-2026 16:48", description: "Arrived at destination hub [Bandung]" },
      { time: "02-12-2026 10:14", description: "Package picked up by courier [Jakarta]" },
    ],
  });
  assert.equal(n.stage, 5);
  assert.equal(n.failed, false);
  assert.equal(n.city, "Bandung");
  assert.deepEqual(n.history.map((e) => e.key), [true, true, true]);
});

test("normalize: gagal diantar", () => {
  const n = normalize({
    courier: "SPX",
    trackingNumber: "X1",
    status: "On Process",
    history: [{ time: "1", description: "Gagal diantar, penerima tidak di tempat" }],
  });
  assert.equal(n.failed, true);
  assert.equal(n.stage, 4);
});

test("cityOf ambil kota dari bracket", () => {
  assert.equal(cityOf("Out for delivery [Bandung, Coblong]"), "Bandung, Coblong");
  assert.equal(cityOf("Delivered to [Budi | 04-12-2026 13:42 | Bandung]"), "Bandung");
  assert.equal(cityOf("tanpa kota"), "");
});

test("worker: validasi nomor dan health", async () => {
  const bad = await worker.fetch(new Request("https://x/api/track/ab"));
  assert.equal(bad.status, 400);
  const strip = await worker.fetch(new Request("https://x/api/track/------"));
  assert.equal(strip.status, 400);
  const ok = await worker.fetch(new Request("https://x/api/health"));
  assert.equal(ok.status, 200);
  const body = await ok.json();
  assert.equal(body.ok, true);
  const opt = await worker.fetch(new Request("https://x/api/track/JP4277832672", { method: "OPTIONS" }));
  assert.equal(opt.status, 204);
});
