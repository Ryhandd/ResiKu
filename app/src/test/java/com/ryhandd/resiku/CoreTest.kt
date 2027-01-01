package com.ryhandd.resiku

import com.ryhandd.resiku.core.Event
import com.ryhandd.resiku.core.Track
import com.ryhandd.resiku.core.Waktu
import com.ryhandd.resiku.core.resiValid
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class CoreTest {

    @Test
    fun resiValid_terimaYangWajar() {
        assertTrue(resiValid("JP4277832672"))
        assertTrue(resiValid("TJE1552766682341"))
        assertFalse(resiValid("abc"))
        assertFalse(resiValid("JP 427 783"))
        assertTrue(resiValid("JP-4277832672"))
        assertTrue(resiValid("JNAP-0061460488"))
        assertFalse(resiValid("------"))
        assertFalse(resiValid("A".repeat(41)))
        assertFalse(resiValid(""))
    }

    @Test
    fun parseWaktu_beberapaFormat() {
        val a = Waktu.parse("27 Oct 2026 13:30")
        val b = Waktu.parse("27 Okt 2026 13:30")
        assertNotNull(a)
        assertEquals(a, b)
        val c = Calendar.getInstance().apply { timeInMillis = a!! }
        assertEquals(2026, c.get(Calendar.YEAR))
        assertEquals(Calendar.OCTOBER, c.get(Calendar.MONTH))
        assertEquals(27, c.get(Calendar.DAY_OF_MONTH))
        assertEquals(13, c.get(Calendar.HOUR_OF_DAY))
        assertEquals(30, c.get(Calendar.MINUTE))

        assertNotNull(Waktu.parse("02-12-2026 10:14"))
        assertNotNull(Waktu.parse("2026-12-02 10:14:00"))
        assertNotNull(Waktu.parse("2026-12-02 10:14"))
        assertNotNull(Waktu.parse("02/12/2026 10:14"))
        assertNotNull(Waktu.parse("2 Des 2026 08:05"))
        assertNull(Waktu.parse(""))
        assertNull(Waktu.parse("bukan waktu"))
    }

    @Test
    fun parseTanggalTanpaJam_mulaiTengahMalam() {
        val ms = Waktu.parse("02-12-2026")!!
        val c = Calendar.getInstance().apply { timeInMillis = ms }
        assertEquals(0, c.get(Calendar.HOUR_OF_DAY))
        assertEquals(0, c.get(Calendar.MINUTE))
    }

    @Test
    fun kelompok_pisahPerHariTerbaruDiAtas() {
        val now = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 2, 15, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val h = listOf(
            Event("01-12-2026 08:00", "Diambil kurir", 1, false),
            Event("02-12-2026 09:00", "Tiba di hub Jakarta", 2, false),
            Event("02-12-2026 13:40", "Lagi diantar", 4, true),
            Event("30-11-2026 20:00", "Resi dibuat", 0, true),
        )
        val k = Waktu.kelompok(h, now)
        assertEquals(3, k.size)
        assertEquals("Hari ini", k[0].first)
        assertEquals(2, k[0].second.size)
        assertEquals("Lagi diantar", k[0].second[0].description)
        assertEquals("Kemarin", k[1].first)
        assertEquals(1, k[1].second.size)
        assertEquals(1, k[2].second.size)
    }

    @Test
    fun trackDariJson_worker() {
        val o = JSONObject(
            """{"ok":true,"data":{"courier":"J&T Express","trackingNumber":"JP4277832672","status":"On Process",
            "stage":2,"failed":false,"city":"Jakarta","lastUpdate":"27 Oct 2026 13:30","shippedAt":"","sender":"",
            "destination":"","checkedAt":"2026-12-02T07:05:00.000Z","history":[
            {"time":"27 Oct 2026 13:30","description":"Shipment process is being delayed","stage":2,"key":true}]}}"""
        ).getJSONObject("data")
        val t = Track.fromJson(o)
        assertEquals("J&T Express", t.courier)
        assertEquals(2, t.stage)
        assertFalse(t.failed)
        assertFalse(t.delivered)
        assertEquals(1, t.history.size)
        assertTrue(t.history[0].key)
        assertNotNull(Waktu.parseIso(t.checkedAt))
    }

    @Test
    fun trackGagal_bukanSelesai() {
        val t = Track("JNE", "X", "Gagal antar", 4, true, "", "", "", "", "", "", emptyList())
        assertFalse(t.delivered)
        val selesai = t.copy(failed = false, stage = 5)
        assertTrue(selesai.delivered)
    }

    @Test
    fun jsonBolakBalik() {
        val t = Track("JNE", "TJE1552766682341", "Diterima", 5, false, "Manado", "02-12-2026 10:14", "", "Jakarta", "Manado", "2026-12-02T07:05:00Z",
            listOf(Event("02-12-2026 10:14", "Diterima oleh penerima", 5, true)))
        val b = Track.fromJson(t.toJson())
        assertEquals(t, b)
    }

    @Test
    fun kotaDari_teksKurir() {
        assertEquals("Jakarta", com.ryhandd.resiku.ui.Ui.kotaDari("Tiba di hub [Jakarta]"))
        assertEquals("Manado", com.ryhandd.resiku.ui.Ui.kotaDari("Parcel arrived at Tujuan [Manado]"))
        assertEquals("Manado", com.ryhandd.resiku.ui.Ui.kotaDari("Parcel delivered to Manado"))
    }

    @Test
    fun berubah_kirimNotifSaatAdaPerubahan() {
        val a = Track("JNE", "X", "On Process", 2, false, "", "", "", "", "", "", emptyList())
        val b = a.copy(stage = 3, status = "Delivered")
        assertTrue(com.ryhandd.resiku.core.CekJob.berubah(a, b))
        assertFalse(com.ryhandd.resiku.core.CekJob.berubah(a, a.copy()))
        assertFalse(com.ryhandd.resiku.core.CekJob.berubah(null, null))
        assertTrue(com.ryhandd.resiku.core.CekJob.berubah(null, a))
        assertTrue(com.ryhandd.resiku.core.CekJob.berubah(a, null))
        assertTrue(com.ryhandd.resiku.core.CekJob.berubah(a, a.copy(failed = true)))
    }
}
