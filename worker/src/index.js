// ResiKu API Worker. Aplikasi Android cukup memanggil GET /api/track/<resi>.
// Parser sumber ada di cekresi.js, aturan tahap pengiriman ada di normalize.js.
import { trackCekresi } from "./cekresi.js";
import { normalize } from "./normalize.js";

const RESI = /^[A-Za-z0-9-]{6,40}$/;
const adaHurufAngka = (s) => /[A-Za-z0-9]/.test(s);

const json = (body, status = 200) =>
  new Response(JSON.stringify(body), {
    status,
    headers: {
      "Content-Type": "application/json; charset=utf-8",
      "Access-Control-Allow-Origin": "*",
      "Access-Control-Allow-Methods": "GET, OPTIONS",
      "Access-Control-Allow-Headers": "Content-Type",
      "Cache-Control": "no-store",
    },
  });

async function handleTrack(resi) {
  const nomor = String(resi || "").trim().toUpperCase();
  if (!RESI.test(nomor) || !adaHurufAngka(nomor)) return json({ ok: false, error: "Nomor resi tidak valid" }, 400);
  try {
    const raw = await trackCekresi(nomor);
    if (!raw) return json({ ok: false, error: "Resi tidak ditemukan" }, 404);
    return json({ ok: true, data: normalize(raw) });
  } catch (e) {
    return json({ ok: false, error: `Sumber tidak bisa dihubungi: ${e?.message || e}` }, 502);
  }
}

export default {
  async fetch(request) {
    const url = new URL(request.url);
    if (request.method === "OPTIONS") {
      return new Response(null, {
        status: 204,
        headers: {
          "Access-Control-Allow-Origin": "*",
          "Access-Control-Allow-Methods": "GET, OPTIONS",
          "Access-Control-Allow-Headers": "Content-Type",
        },
      });
    }
    if (request.method !== "GET") return json({ ok: false, error: "Method tidak didukung" }, 405);

    if (url.pathname === "/api/health") {
      return json({ ok: true, service: "resiku", time: new Date().toISOString() });
    }
    const m = url.pathname.match(/^\/api\/track\/([^/]+)$/);
    if (m) return handleTrack(decodeURIComponent(m[1]));
    if (url.pathname === "/api/track") return handleTrack(url.searchParams.get("resi"));

    return json(
      {
        ok: true,
        service: "ResiKu API",
        endpoints: { track: "/api/track/<nomor resi>", health: "/api/health" },
      },
      200,
    );
  },
};
