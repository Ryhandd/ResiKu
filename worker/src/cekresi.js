// Sumber data: cekresi.com. Alur & tanda tangan request sama seperti halaman mereka sendiri.
import cipher from "./cipher.js";

const BROWSER =
  "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0 Mobile Safari/537.36";

/** Tanda tangani nomor resi seperti halaman cekresi.com. Hasilnya sudah URL-encoded. */
export function signNumber(number) {
  const signed = cipher.MDX.goinstring(
    number,
    cipher.jun.Des.parse("79540e250fdb16afac03e19c46dbdeb3"),
    { ii: cipher.jun.Des.parse("eb2bb9425e81ffa942522e4414e95bd0") },
  ).rabbittext.toString(cipher.jun.Text21);
  return encodeURIComponent(signed);
}

const decode = (s) =>
  s
    .replace(/<[^>]*>/g, " ")
    .replace(/&nbsp;/g, " ")
    .replace(/&amp;/g, "&")
    .replace(/&lt;/g, "<")
    .replace(/&gt;/g, ">")
    .replace(/&#039;|&#39;/g, "'")
    .replace(/&quot;/g, '"')
    .replace(/\s+/g, " ")
    .trim();

function attr(html, name) {
  const m = html.match(new RegExp(`<input[^>]*name=["']${name}["'][^>]*>`, "i"));
  if (!m) return undefined;
  const v = m[0].match(/value=["']([^"']*)["']/i);
  return v ? v[1] : undefined;
}

async function getFormTokens(number) {
  const res = await fetch(`https://cekresi.com/?noresi=${encodeURIComponent(number)}`, {
    headers: { "User-Agent": BROWSER },
  });
  if (!res.ok) throw new Error(`cekresi.com answered ${res.status}`);
  const html = await res.text();
  return { viewstate: attr(html, "viewstate"), secretKey: attr(html, "secret_key") };
}

function cellAfter(html, label) {
  // <tr><td>label</td><td>:</td><td>nilai</td></tr>
  const m = html.match(
    new RegExp(`<td[^>]*>\\s*${label}\\s*</td>[\\s\\S]{0,80}?<td[^>]*>[\\s\\S]*?</td>\\s*<td[^>]*>([\\s\\S]*?)</td>`, "i"),
  );
  return m ? decode(m[1]) : "";
}

/** Baca halaman hasil cekresi.com jadi objek, atau null kalau tidak ada data. */
export function parseResult(html) {
  const strongs = html.match(/class=["']alert alert-success["'][\s\S]*?<\/div>/i)?.[0] ?? "";
  const strong = [...strongs.matchAll(/<strong[^>]*>([\s\S]*?)<\/strong>/gi)].map((m) => decode(m[1]));
  const status = html.match(/id=["']status_resi["'][^>]*>([\s\S]*?)<\//i);
  const lastPos = html.match(/id=["']last_position["'][^>]*>([\s\S]*?)<\//i);

  const histBlock = html.match(/id=["']collapseTwo["'][\s\S]*?<\/table>/i)?.[0] ?? "";
  const history = [];
  for (const row of histBlock.matchAll(/<tr[^>]*>([\s\S]*?)<\/tr>/gi)) {
    const tds = [...row[1].matchAll(/<td[^>]*>([\s\S]*?)<\/td>/gi)].map((m) => decode(m[1]));
    if (tds.length >= 2 && tds[0] && tds[1] && tds[0] !== "Tanggal") {
      history.push({ time: tds[0], description: tds[1] });
    }
  }

  const tracking = {
    courier: strong[1] ?? "",
    trackingNumber: strong[2] ?? "",
    status: status ? decode(status[1]) : decode(strong[3] ?? ""),
    shippedAt: cellAfter(html, "Dikirim tanggal"),
    sender: cellAfter(html, "Dikirim oleh"),
    destination: cellAfter(html, "Dikirim ke"),
    lastUpdate: lastPos ? decode(lastPos[1]) : "",
    history,
  };
  if (!tracking.trackingNumber && history.length === 0) return null;
  // Halaman kadang cuma berisi "resi tidak ditemukan" tanpa history
  if (history.length === 0 && /tidak ditemukan|not found|tidak ada/i.test(tracking.status + lastPos?.[1])) return null;
  return tracking;
}

export async function trackCekresi(number) {
  const { viewstate, secretKey } = await getFormTokens(number);
  if (!viewstate || !secretKey) throw new Error("cekresi.com changed its page; tokens not found");
  const body = new URLSearchParams({ viewstate, secret_key: secretKey, e: "JET", noresi: number });
  const res = await fetch(
    "https://apa2.cekresi.com/cekresi/resi/initialize.php?ui=dad9643acec71f85853608db54345ada&p=1&w=chfj6h",
    {
      method: "POST",
      headers: {
        "User-Agent": BROWSER,
        "Content-Type": "application/x-www-form-urlencoded; charset=UTF-8",
        Origin: "https://cekresi.com",
        Referer: "https://cekresi.com/",
      },
      body: `${body}&timers=${signNumber(number)}`,
    },
  );
  if (!res.ok) throw new Error(`cekresi.com answered ${res.status}`);
  return parseResult(await res.text());
}
