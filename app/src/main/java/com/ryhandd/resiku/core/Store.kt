package com.ryhandd.resiku.core

import android.content.Context
import com.ryhandd.resiku.BuildConfig
import org.json.JSONArray
import org.json.JSONObject

/** Satu resi yang disimpan pengguna. */
data class Shipment(
    val resi: String,
    var name: String,
    val addedAt: Long,
    var checkedAt: Long,
    var track: Track?,
    var error: String?,
) {
    val label: String get() = name.ifBlank { resi }
    val active: Boolean get() = track?.delivered != true

    fun toJson(): JSONObject = JSONObject()
        .apply {
            put("resi", resi)
            put("name", name)
            put("addedAt", addedAt)
            put("checkedAt", checkedAt)
            if (track != null) put("track", track!!.toJson())
            if (error != null) put("error", error)
        }

    companion object {
        fun fromJson(o: JSONObject): Shipment = Shipment(
            resi = o.optString("resi"),
            name = o.optString("name", ""),
            addedAt = o.optLong("addedAt", 0),
            checkedAt = o.optLong("checkedAt", 0),
            track = o.optJSONObject("track")?.let { Track.fromJson(it) },
            error = if (o.has("error") && !o.isNull("error")) o.optString("error") else null,
        )
    }
}

/** Penyimpanan lokal: daftar resi + setelan. */
class Store(ctx: Context) {
    private val app = ctx.applicationContext
    private val sp = app.getSharedPreferences("resiku", Context.MODE_PRIVATE)

    var apiBase: String
        get() = sp.getString("api_base", null) ?: BuildConfig.API_BASE
        set(v) = sp.edit().putString("api_base", v.trim().trimEnd('/')).apply()

    /** 0 ikuti HP, 1 terang, 2 gelap. */
    var theme: Int
        get() = sp.getInt("theme", 0)
        set(v) = sp.edit().putInt("theme", v).apply()

    /** Beri notifikasi kalau status paket berubah. */
    var notif: Boolean
        get() = sp.getBoolean("notif", true)
        set(v) = sp.edit().putBoolean("notif", v).apply()

    /** Sudah pernah minta izin notifikasi? */
    var notifDitanya: Boolean
        get() = sp.getBoolean("notif_ditanya", false)
        set(v) = sp.edit().putBoolean("notif_ditanya", v).apply()

    fun apiBaseSaved(): Boolean = apiBase.isNotBlank()

    @Synchronized
    fun list(): MutableList<Shipment> {
        val out = ArrayList<Shipment>()
        try {
            val a = JSONArray(sp.getString("shipments", "[]"))
            for (i in 0 until a.length()) {
                val o = a.optJSONObject(i) ?: continue
                val s = Shipment.fromJson(o)
                if (s.resi.isNotBlank()) out.add(s)
            }
        } catch (_: Exception) {
        }
        out.sortByDescending { it.addedAt }
        return out
    }

    @Synchronized
    private fun save(list: List<Shipment>) {
        val a = JSONArray()
        for (s in list) a.put(s.toJson())
        sp.edit().putString("shipments", a.toString()).apply()
    }

    @Synchronized
    fun add(resi: String, name: String = ""): Boolean {
        val key = resi.trim().uppercase()
        val l = list()
        if (l.any { it.resi.equals(key, ignoreCase = true) }) return false
        l.add(0, Shipment(resi = key, name = name.trim(), addedAt = System.currentTimeMillis(), checkedAt = 0, track = null, error = null))
        save(l)
        return true
    }

    @Synchronized
    fun find(resi: String): Shipment? = list().firstOrNull { it.resi.equals(resi, ignoreCase = true) }

    @Synchronized
    fun remove(resi: String) {
        save(list().filterNot { it.resi.equals(resi, ignoreCase = true) })
    }

    @Synchronized
    fun rename(resi: String, name: String) {
        val l = list()
        l.firstOrNull { it.resi.equals(resi, ignoreCase = true) }?.name = name.trim()
        save(l)
    }

    @Synchronized
    fun removeDelivered() {
        save(list().filter { it.active })
    }

    @Synchronized
    fun setResult(resi: String, track: Track?, error: String?) {
        val l = list()
        val s = l.firstOrNull { it.resi.equals(resi, ignoreCase = true) } ?: return
        if (track != null) {
            s.track = track
            s.error = null
        } else if (error != null) {
            s.error = error
        }
        s.checkedAt = System.currentTimeMillis()
        save(l)
    }

    /** Resi yang tampil sebagai hero: yang aktif paling atas, kalau tidak ada, yang terbaru. */
    fun utama(list: List<Shipment> = list()): Shipment? = list.firstOrNull { it.active } ?: list.firstOrNull()
}
