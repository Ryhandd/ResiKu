package com.ryhandd.resiku.core

import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/** Satu kejadian perjalanan paket. */
data class Event(val time: String, val description: String, val stage: Int, val key: Boolean)

/**
 * Data paket yang sudah dirapikan oleh Worker.
 * stage: 0 resi dibuat, 1 diambil kurir, 2 di jalan, 3 sampai di kotamu, 4 lagi diantar, 5 diterima.
 */
data class Track(
    val courier: String,
    val trackingNumber: String,
    val status: String,
    val stage: Int,
    val failed: Boolean,
    val city: String,
    val lastUpdate: String,
    val shippedAt: String,
    val sender: String,
    val destination: String,
    val checkedAt: String,
    val history: List<Event>,
) {
    val delivered: Boolean get() = stage >= 5 && !failed

    fun toJson(): JSONObject {
        val h = JSONArray()
        for (e in history) {
            h.put(
                JSONObject()
                    .put("time", e.time)
                    .put("description", e.description)
                    .put("stage", e.stage)
                    .put("key", e.key)
            )
        }
        return JSONObject()
            .put("courier", courier)
            .put("trackingNumber", trackingNumber)
            .put("status", status)
            .put("stage", stage)
            .put("failed", failed)
            .put("city", city)
            .put("lastUpdate", lastUpdate)
            .put("shippedAt", shippedAt)
            .put("sender", sender)
            .put("destination", destination)
            .put("checkedAt", checkedAt)
            .put("history", h)
    }

    companion object {
        fun fromJson(o: JSONObject): Track {
            val h = o.optJSONArray("history")
            val list = ArrayList<Event>()
            if (h != null) {
                for (i in 0 until h.length()) {
                    val e = h.optJSONObject(i) ?: continue
                    list.add(
                        Event(
                            time = e.optString("time", ""),
                            description = e.optString("description", ""),
                            stage = e.optInt("stage", 2),
                            key = e.optBoolean("key", false),
                        )
                    )
                }
            }
            return Track(
                courier = o.optString("courier", ""),
                trackingNumber = o.optString("trackingNumber", ""),
                status = o.optString("status", ""),
                stage = o.optInt("stage", 0).coerceIn(0, 5),
                failed = o.optBoolean("failed", false),
                city = o.optString("city", ""),
                lastUpdate = o.optString("lastUpdate", ""),
                shippedAt = o.optString("shippedAt", ""),
                sender = o.optString("sender", ""),
                destination = o.optString("destination", ""),
                checkedAt = o.optString("checkedAt", ""),
                history = list,
            )
        }
    }
}

/** Alat bantu waktu. Semua waktu kejadian dari kurir dianggap waktu lokal HP. */
object Waktu {
    private val POLA = arrayOf(
        "dd MMM yyyy HH:mm",
        "dd MMM yyyy HH:mm:ss",
        "dd MMM yyyy, HH:mm",
        "dd MMM yyyy HH.mm",
        "yyyy-MM-dd HH:mm:ss",
        "yyyy-MM-dd HH:mm",
        "yyyy-MM-dd'T'HH:mm:ss",
        "dd-MM-yyyy HH:mm:ss",
        "dd-MM-yyyy HH:mm",
        "dd/MM/yyyy HH:mm:ss",
        "dd/MM/yyyy HH:mm",
        "dd-MM-yyyy",
        "yyyy-MM-dd",
        "dd/MM/yyyy",
        "dd MMM yyyy",
    )
    private val BULAN = mapOf(
        "jan" to 1, "feb" to 2, "mar" to 3, "apr" to 4, "may" to 5, "mei" to 5, "jun" to 6,
        "jul" to 7, "aug" to 8, "agu" to 8, "agt" to 8, "sep" to 9, "oct" to 10, "okt" to 10,
        "nov" to 11, "dec" to 12, "des" to 12,
    )

    /** Ubah teks waktu dari kurir jadi epoch ms (waktu lokal), atau null kalau tak dikenali. */
    fun parse(s: String?): Long? {
        if (s.isNullOrBlank()) return null
        val t = s.trim().replace(Regex("\\s+"), " ").replace("WIB", "").replace("WITA", "").replace("WIT", "").trim()
        for (p in POLA) {
            try {
                val f = SimpleDateFormat(p, Locale.US)
                f.isLenient = false
                val d = f.parse(t)
                if (d != null) return d.time
            } catch (_: Exception) {
            }
        }
        // "27 Okt 2026 13:30" / "27 Oct 2026 13:30" / "02 Des 2026 10:14"
        val m = Regex("^(\\d{1,2})[\\s-]+([A-Za-z]{3,})[\\s-]+(\\d{4})(?:[ ,]+(\\d{1,2})[:.](\\d{2})(?::(\\d{2}))?)?$").find(t)
        if (m != null) {
            val bln = BULAN[m.groupValues[2].lowercase().take(3)]
            if (bln != null) {
                val c = Calendar.getInstance()
                c.clear()
                c.set(
                    m.groupValues[3].toInt(), bln - 1, m.groupValues[1].toInt(),
                    m.groupValues[4].ifEmpty { "0" }.toInt(),
                    m.groupValues[5].ifEmpty { "0" }.toInt(),
                    m.groupValues[6].ifEmpty { "0" }.toInt(),
                )
                return c.timeInMillis
            }
        }
        return null
    }

    fun parseIso(s: String?): Long? {
        if (s.isNullOrBlank()) return null
        return try {
            java.time.OffsetDateTime.parse(s).toInstant().toEpochMilli()
        } catch (_: Exception) {
            try {
                java.time.Instant.parse(s).toEpochMilli()
            } catch (_: Exception) {
                parse(s)
            }
        }
    }

    fun jam(ms: Long): String = SimpleDateFormat("HH.mm", Locale.getDefault()).format(Date(ms))

    fun jamDanTanggal(ms: Long, now: Long = System.currentTimeMillis()): String {
        val a = Calendar.getInstance().apply { timeInMillis = ms }
        val b = Calendar.getInstance().apply { timeInMillis = now }
        val sameYear = a.get(Calendar.YEAR) == b.get(Calendar.YEAR)
        val sameDay = sameYear && a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)
        return when {
            sameDay -> jam(ms)
            sameYear -> SimpleDateFormat("d MMM, HH.mm", Locale.getDefault()).format(Date(ms))
            else -> SimpleDateFormat("d MMM yyyy, HH.mm", Locale.getDefault()).format(Date(ms))
        }
    }

    /** Label judul hari untuk timeline: "Hari ini", "Kemarin", atau tanggal. */
    fun hari(ms: Long, now: Long = System.currentTimeMillis()): String {
        val a = Calendar.getInstance().apply { timeInMillis = ms }
        val b = Calendar.getInstance().apply { timeInMillis = now }
        val hariIni = a.get(Calendar.YEAR) == b.get(Calendar.YEAR) && a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)
        val kem = Calendar.getInstance().apply { timeInMillis = now; add(Calendar.DAY_OF_YEAR, -1) }
        val kemarin = a.get(Calendar.YEAR) == kem.get(Calendar.YEAR) && a.get(Calendar.DAY_OF_YEAR) == kem.get(Calendar.DAY_OF_YEAR)
        val pola = if (a.get(Calendar.YEAR) == b.get(Calendar.YEAR)) "EEEE, d MMM" else "EEEE, d MMM yyyy"
        return when {
            hariIni -> "Hari ini"
            kemarin -> "Kemarin"
            else -> SimpleDateFormat(pola, Locale("id", "ID")).format(Date(ms))
        }
    }

    fun kunciHari(ms: Long): String =
        SimpleDateFormat("yyyyMMdd", Locale.US).format(Date(ms))

    /**
     * Kelompokkan riwayat per hari, terbaru di atas. Yang waktunya tak dikenali
     * masuk kelompok "Lainnya" di paling bawah.
     */
    fun kelompok(history: List<Event>, now: Long = System.currentTimeMillis()): List<Pair<String, List<Event>>> {
        val urut = history.sortedByDescending { parse(it.time) ?: Long.MIN_VALUE }
        val peta = LinkedHashMap<String, MutableList<Event>>()
        for (e in urut) {
            val ms = parse(e.time)
            val k = if (ms == null) "?" else kunciHari(ms)
            peta.getOrPut(k) { ArrayList() }.add(e)
        }
        return peta.map { (k, v) ->
            val label = if (k == "?") "Lainnya" else hari(parse(v[0].time)!!, now)
            label to v
        }
    }

    fun iso(ms: Long): String =
        java.time.Instant.ofEpochMilli(ms).toString()
}

/** Ringkasan status untuk ditampilkan. */
object Status {
    const val RESI_DIBUAT = 0
    const val DIAMBIL = 1
    const val DI_JALAN = 2
    const val SAMPAI_KOTA = 3
    const val DIANTAR = 4
    const val DITERIMA = 5

    /** Tahap (0..5) untuk menampilkan jalur. Paket gagal tetap di tahapnya. */
    fun tahap(t: Track): Int = t.stage.coerceIn(0, 5)

    fun selesai(t: Track?): Boolean = t != null && t.delivered
}

val RESI_REGEX = Regex("^[A-Za-z0-9-]{6,40}$")

fun resiValid(s: String): Boolean = RESI_REGEX.matches(s.trim()) && s.trim().any { it.isLetterOrDigit() }
