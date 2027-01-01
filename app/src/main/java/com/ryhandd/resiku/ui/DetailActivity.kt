package com.ryhandd.resiku.ui

import android.app.AlertDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.InputType
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import com.ryhandd.resiku.R
import com.ryhandd.resiku.core.Api
import com.ryhandd.resiku.core.CekJob
import com.ryhandd.resiku.core.Event
import com.ryhandd.resiku.core.Hasil
import com.ryhandd.resiku.core.Shipment
import com.ryhandd.resiku.core.Store
import com.ryhandd.resiku.core.Waktu
import com.ryhandd.resiku.widget.ResiWidget
import java.util.Collections

class DetailActivity : BaseActivity() {
    private lateinit var store: Store
    private lateinit var resi: String
    private lateinit var heroBox: LinearLayout
    private lateinit var bodyBox: LinearLayout
    private lateinit var bar: LinearLayout
    private lateinit var scroll: ScrollView
    private val checking: MutableSet<String> = Collections.synchronizedSet(HashSet())
    private val main = Handler(Looper.getMainLooper())
    private var sudahCekOtomatis = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        store = Store(this)
        resi = intent.getStringExtra(EXTRA_RESI)?.uppercase() ?: ""
        if (resi.isBlank() || store.find(resi) == null) {
            finish()
            return
        }
        edgeToEdge()
        bangunLayar()
        aturIkonSistem(statusTerang = temaGelap(), navTerang = !temaGelap())
        gambarUlang()
    }

    override fun onResume() {
        super.onResume()
        gambarUlang()
        val s = store.find(resi) ?: return
        if (!sudahCekOtomatis && s.active && System.currentTimeMillis() - s.checkedAt > 60_000L) {
            sudahCekOtomatis = true
            cek(false)
        }
    }

    private fun bangunLayar() {
        val root = FrameLayout(this).apply { setBackgroundColor(getColor(R.color.rk_win)) }
        val backdrop = View(this).apply { setBackgroundColor(getColor(R.color.rk_pri)) }
        root.addView(backdrop, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, Ui.dp(this, 260), Gravity.TOP))
        scroll = ScrollView(this).apply {
            isFillViewport = true
            clipToPadding = false
            overScrollMode = View.OVER_SCROLL_NEVER
        }
        val kolom = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        heroBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(getColor(R.color.rk_pri))
        }
        bodyBox = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        kolom.addView(heroBox)
        kolom.addView(bodyBox)
        scroll.addView(kolom)
        root.addView(scroll, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT))

        bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(getColor(R.color.rk_win))
            elevation = Ui.dp(this@DetailActivity, 6).toFloat()
        }
        val cekBtn = Ui.pill(this, getString(R.string.cek_sekarang), true) { cek(true) }
        bar.addView(cekBtn, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        bar.addView(Ui.iconButton(this, R.drawable.ic_salin, getString(R.string.salin), getColor(R.color.rk_pri)) { salin() })
        bar.addView(Ui.iconButton(this, R.drawable.ic_situs, getString(R.string.situs), getColor(R.color.rk_pri)) { bukaSitus() })
        bar.addView(Ui.iconButton(this, R.drawable.ic_bagikan, getString(R.string.bagikan), getColor(R.color.rk_pri)) { bagikan() })
        root.addView(bar, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM))
        setContentView(root)

        Ui.insets(root) { l, t, r, b ->
            heroBox.setPadding(Ui.dp(this, 8) + l, t + Ui.dp(this, 4), Ui.dp(this, 20) + r, Ui.dp(this, 20))
            bar.setPadding(Ui.dp(this, 20) + l, Ui.dp(this, 10), Ui.dp(this, 12) + r, Ui.dp(this, 10) + b)
            bodyBox.setPadding(Ui.dp(this, 20) + l, Ui.dp(this, 16), Ui.dp(this, 20) + r, Ui.dp(this, 96) + b)
        }
    }

    private fun toast(s: CharSequence) = Toast.makeText(this, s, Toast.LENGTH_SHORT).show()

    private fun cek(manual: Boolean) {
        if (!checking.add(resi)) return
        val base = store.apiBase
        if (base.isBlank()) {
            checking.remove(resi)
            toast(getString(R.string.belum_diatur))
            return
        }
        if (manual) toast(getString(R.string.sedang_cek))
        gambarUlang()
        Thread {
            val r = CekJob.cekSatu(applicationContext, resi)
            main.post {
                checking.remove(resi)
                if (isFinishing || isDestroyed) return@post
                if (r is Hasil.Gagal) {
                    toast(if (r.belumDiatur) getString(R.string.belum_diatur) else getString(R.string.galat_umum, r.pesan))
                }
                gambarUlang()
                ResiWidget.perlu(applicationContext)
            }
        }.start()
    }

    private fun salin() {
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("resi", resi))
        toast(getString(R.string.disalin))
    }

    private fun bukaSitus() {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(getString(R.string.url_cekresi) + resi)))
        } catch (_: Exception) {
            toast(getString(R.string.galat_umum, "tidak ada browser"))
        }
    }

    private fun bagikan() {
        val s = store.find(resi)
        val kurir = s?.track?.courier.orEmpty()
        val teks = getString(R.string.bagikan_teks, kurir, resi, getString(R.string.url_cekresi) + resi).replace("  ", " ")
        val i = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, teks)
        }
        try {
            startActivity(Intent.createChooser(i, getString(R.string.bagikan)))
        } catch (_: Exception) {
        }
    }

    // ---- tampilan ----

    private fun gambarUlang() {
        val s = store.find(resi) ?: run { finish(); return }
        gambarHero(s)
        gambarIsi(s)
    }

    private fun gambarHero(s: Shipment) {
        heroBox.removeAllViews()
        val atas = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        atas.addView(Ui.iconButton(this, R.drawable.ic_kembali, getString(R.string.kembali), getColor(R.color.rk_onpri)) { finish() })
        atas.addView(Ui.text(this, s.label, 18f, R.color.rk_onpri, medium = true).apply {
            maxLines = 1
            ellipsize = android.text.TextUtils.TruncateAt.END
        }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
            marginStart = Ui.dp(this@DetailActivity, 4)
        })
        atas.addView(Ui.iconButton(this, R.drawable.ic_ubah, getString(R.string.ubah), getColor(R.color.rk_onpri)) { dialogUbah(s) })
        heroBox.addView(atas)

        val t = s.track
        val isi = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, Ui.dp(this@DetailActivity, 4), 0, 0)
        }
        val rail = JalurVertView(this).apply {
            di = t?.stage ?: 0
            gagal = t?.failed == true
            gaya = Jalur.gayaBlok(this@DetailActivity)
        }
        isi.addView(rail, LinearLayout.LayoutParams(Ui.dp(this, 64), Ui.dp(this, 196)))

        val kanan = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(Ui.dp(this@DetailActivity, 8), Ui.dp(this@DetailActivity, 4), 0, 0)
        }
        kanan.addView(Ui.text(this, getString(R.string.tujuan), 13f, R.color.rk_onpri).apply { alpha = 0.8f })
        val status = when {
            checking.contains(resi) && t == null -> getString(R.string.sedang_cek)
            else -> Ui.status(this, t)
        }
        kanan.addView(Ui.text(this, status, 30f, R.color.rk_onpri, medium = true).apply {
            setPadding(0, Ui.dp(this@DetailActivity, 18), 0, 0)
            maxLines = 3
        })
        val sub = when {
            t != null -> Ui.ringkas(this, t)
            s.error != null -> s.error ?: ""
            checking.contains(resi) -> ""
            else -> getString(R.string.belum_dicek)
        }
        if (sub.isNotBlank()) {
            kanan.addView(Ui.text(this, sub, 16f, R.color.rk_onpri).apply {
                alpha = 0.85f
                setPadding(0, Ui.dp(this@DetailActivity, 10), 0, 0)
            })
        }
        isi.addView(kanan, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        heroBox.addView(isi)
    }

    private fun gambarIsi(s: Shipment) {
        bodyBox.removeAllViews()
        val t = s.track

        bodyBox.addView(Ui.text(this, resi, 20f, R.color.rk_text, medium = true).apply {
            setTextIsSelectable(true)
        })
        val info = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, Ui.dp(this@DetailActivity, 4), 0, 0)
        }
        info.addView(Ui.text(this, t?.courier.orEmpty().ifBlank { "" }, 15f, R.color.rk_text2),
            LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        val dicek = t?.checkedAt?.let { Waktu.parseIso(it) } ?: s.checkedAt.takeIf { it > 0 }
        if (dicek != null) info.addView(Ui.text(this, getString(R.string.dicek, Waktu.jamDanTanggal(dicek)), 13f, R.color.rk_dim))
        bodyBox.addView(info)

        if (t == null) {
            val pesan = s.error ?: if (checking.contains(resi)) getString(R.string.sedang_cek) else getString(R.string.belum_dicek)
            bodyBox.addView(Ui.text(this, pesan, 15f, R.color.rk_text2).apply {
                setPadding(0, Ui.dp(this@DetailActivity, 20), 0, 0)
            })
            return
        }
        if (t.history.isEmpty()) {
            bodyBox.addView(Ui.text(this, t.status.ifBlank { getString(R.string.st_none) }, 15f, R.color.rk_text2).apply {
                setPadding(0, Ui.dp(this@DetailActivity, 20), 0, 0)
            })
            return
        }

        val den = resources.displayMetrics.density
        val railW = Ui.dp(this, 32)
        var pertama = true
        for ((judul, kejadian) in Waktu.kelompok(t.history)) {
            val label = Ui.text(this, judul, 14f, R.color.rk_text2, medium = true)
            bodyBox.addView(label, LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                topMargin = Ui.dp(this@DetailActivity, if (pertama) 22 else 20)
                bottomMargin = Ui.dp(this@DetailActivity, 4)
            })
            pertama = false
            for ((idx, e) in kejadian.withIndex()) {
                bodyBox.addView(barisKejadian(e, railW, den, idx == kejadian.lastIndex))
            }
        }
    }

    private fun barisKejadian(e: Event, railW: Int, den: Float, terakhir: Boolean): View {
        val baris = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val rail = object : View(this) {
            override fun onDraw(canvas: android.graphics.Canvas) {
                super.onDraw(canvas)
                val cx = railW / 2f
                val cy = Ui.dp(context, 10).toFloat()
                val p = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
                if (e.key) {
                    p.style = android.graphics.Paint.Style.STROKE
                    p.strokeWidth = 2f * den
                    p.color = getColor(R.color.rk_pri)
                    canvas.drawCircle(cx, cy, 7f * den, p)
                    p.style = android.graphics.Paint.Style.FILL
                    canvas.drawCircle(cx, cy, 2.5f * den, p)
                } else {
                    p.style = android.graphics.Paint.Style.FILL
                    p.color = getColor(R.color.rk_line)
                    canvas.drawRoundRect(cx - 1f * den, cy - 5f * den, cx + 1f * den, cy + 5f * den, den, den, p)
                }
            }
        }
        baris.addView(rail, LinearLayout.LayoutParams(railW, LinearLayout.LayoutParams.MATCH_PARENT))

        val kolom = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 0, 0, Ui.dp(this@DetailActivity, 16))
        }
        val atas = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val judul = Ui.text(this, e.description.ifBlank { "-" }, 15f, if (e.key) R.color.rk_text else R.color.rk_text2, medium = e.key)
        atas.addView(judul, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        val jam = Waktu.parse(e.time)?.let { Waktu.jam(it) } ?: e.time
        atas.addView(Ui.text(this, jam, 12f, R.color.rk_dim).apply {
            setPadding(Ui.dp(this@DetailActivity, 10), Ui.dp(this@DetailActivity, 3), 0, 0)
        })
        kolom.addView(atas)
        val kota = Ui.kotaDari(e.description)
        if (kota.isNotBlank() && kota != e.description) {
            kolom.addView(Ui.text(this, kota, 13f, R.color.rk_dim).apply {
                setPadding(0, Ui.dp(this@DetailActivity, 3), 0, 0)
            })
        }
        baris.addView(kolom, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        return baris
    }

    // ---- ubah / hapus ----

    private fun dialogUbah(s: Shipment) {
        val kotak = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(Ui.dp(this@DetailActivity, 20), Ui.dp(this@DetailActivity, 8), Ui.dp(this@DetailActivity, 20), 0)
        }
        val nama = Ui.field(this, getString(R.string.nama_panggilan)).apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS
            setText(s.name)
        }
        kotak.addView(nama)
        val hapus = Ui.text(this, getString(R.string.hapus_resi), 15f, R.color.rk_err, medium = true).apply {
            setPadding(0, Ui.dp(this@DetailActivity, 18), 0, Ui.dp(this@DetailActivity, 8))
            isClickable = true
            setOnClickListener { dialogHapus(s) }
        }
        kotak.addView(hapus)
        AlertDialog.Builder(this)
            .setTitle(R.string.judul_ubah)
            .setView(kotak)
            .setPositiveButton(R.string.simpan) { _, _ ->
                store.rename(resi, nama.text.toString())
                gambarUlang()
                ResiWidget.perlu(applicationContext)
            }
            .setNegativeButton(R.string.batal, null)
            .show()
    }

    private fun dialogHapus(s: Shipment) {
        AlertDialog.Builder(this)
            .setMessage(getString(R.string.yakin_hapus, s.resi))
            .setPositiveButton(R.string.ya_hapus) { _, _ ->
                store.remove(resi)
                ResiWidget.perlu(applicationContext)
                toast(getString(R.string.terhapus, s.label))
                finish()
            }
            .setNegativeButton(R.string.batal, null)
            .show()
    }

    companion object {
        const val EXTRA_RESI = "resi"
    }
}
