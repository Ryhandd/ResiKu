package com.ryhandd.resiku.core

import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/** Hasil panggilan ke Worker. */
sealed class Hasil<out T> {
    data class Ok<T>(val value: T) : Hasil<T>()
    data class Gagal(val pesan: String, val tidakDitemukan: Boolean = false, val belumDiatur: Boolean = false) : Hasil<Nothing>()
}

/**
 * Semua akses jaringan lewat Worker scraper (Cloudflare Worker).
 * Tidak menyentuh situs kurir langsung; kalau parser rusak cukup perbarui Worker.
 */
object Api {
    private const val CONNECT_MS = 10_000
    private const val READ_MS = 25_000

    fun track(base: String, resi: String): Hasil<Track> {
        val b = base.trim().trimEnd('/')
        if (b.isEmpty()) return Hasil.Gagal("belum diatur", belumDiatur = true)
        if (!b.startsWith("http://") && !b.startsWith("https://")) return Hasil.Gagal("Alamat server harus diawali http:// atau https://")
        val enc = URLEncoder.encode(resi.trim(), "UTF-8")
        return when (val r = get("$b/api/track/$enc")) {
            is Resp.Jaringan -> Hasil.Gagal(r.pesan)
            is Resp.Http -> {
                if (r.code == 200) {
                    try {
                        val o = JSONObject(r.body)
                        val data = o.optJSONObject("data")
                        if (data != null) Hasil.Ok(Track.fromJson(data))
                        else Hasil.Gagal(pesanDari(r.body) ?: "Balasan server tidak dikenali")
                    } catch (e: Exception) {
                        Hasil.Gagal("Balasan server tidak dikenali")
                    }
                } else {
                    Hasil.Gagal(pesanDari(r.body) ?: "Server membalas ${r.code}", tidakDitemukan = r.code == 404)
                }
            }
        }
    }

    fun health(base: String): Hasil<Unit> {
        val b = base.trim().trimEnd('/')
        if (b.isEmpty()) return Hasil.Gagal("belum diatur", belumDiatur = true)
        if (!b.startsWith("http://") && !b.startsWith("https://")) return Hasil.Gagal("Alamat server harus diawali http:// atau https://")
        return when (val r = get("$b/api/health")) {
            is Resp.Jaringan -> Hasil.Gagal(r.pesan)
            is Resp.Http -> {
                if (r.code == 200 && r.body.contains("\"ok\"")) Hasil.Ok(Unit)
                else Hasil.Gagal(pesanDari(r.body) ?: "Server membalas ${r.code}")
            }
        }
    }

    private fun pesanDari(body: String): String? = try {
        JSONObject(body).optString("error", "").ifBlank { null }
    } catch (_: Exception) {
        null
    }

    private sealed class Resp {
        data class Http(val code: Int, val body: String) : Resp()
        data class Jaringan(val pesan: String) : Resp()
    }

    private fun get(url: String): Resp {
        var c: HttpURLConnection? = null
        try {
            c = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = CONNECT_MS
                readTimeout = READ_MS
                setRequestProperty("Accept", "application/json")
                setRequestProperty("User-Agent", "ResiKu-Android")
                instanceFollowRedirects = true
            }
            val code = c.responseCode
            val stream = if (code in 200..299) c.inputStream else c.errorStream
            val body = stream?.use { s ->
                BufferedReader(InputStreamReader(s, Charsets.UTF_8)).use { it.readText() }
            } ?: ""
            return Resp.Http(code, body)
        } catch (e: Exception) {
            return Resp.Jaringan(e.message ?: e.javaClass.simpleName)
        } finally {
            c?.disconnect()
        }
    }
}
