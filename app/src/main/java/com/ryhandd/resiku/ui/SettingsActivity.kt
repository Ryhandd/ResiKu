package com.ryhandd.resiku.ui

import android.app.AlertDialog
import android.content.res.ColorStateList
import android.os.Build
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
import android.widget.RadioButton
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import com.ryhandd.resiku.BuildConfig
import com.ryhandd.resiku.R
import com.ryhandd.resiku.core.Api
import com.ryhandd.resiku.core.Hasil
import com.ryhandd.resiku.core.Notif
import com.ryhandd.resiku.core.Store
import com.ryhandd.resiku.widget.JENIS_22
import com.ryhandd.resiku.widget.JENIS_41
import com.ryhandd.resiku.widget.JENIS_42
import com.ryhandd.resiku.widget.ResiWidget

class SettingsActivity : BaseActivity() {
    private lateinit var store: Store
    private lateinit var serverField: EditText
    private val main = Handler(Looper.getMainLooper())
    private var siapRadio = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        store = Store(this)
        edgeToEdge()

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(getColor(R.color.rk_win))
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(Ui.dp(this@SettingsActivity, 8), 0, Ui.dp(this@SettingsActivity, 16), 0)
        }
        header.addView(Ui.iconButton(this, R.drawable.ic_kembali, getString(R.string.kembali), getColor(R.color.rk_text)) { finish() })
        header.addView(Ui.text(this, getString(R.string.judul_setelan), 24f, R.color.rk_text, medium = true))
        root.addView(header, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(this, 64)))

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            overScrollMode = View.OVER_SCROLL_NEVER
        }
        val isi = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(Ui.dp(this@SettingsActivity, 20), Ui.dp(this@SettingsActivity, 4), Ui.dp(this@SettingsActivity, 20), Ui.dp(this@SettingsActivity, 32))
        }
        scroll.addView(isi)
        root.addView(scroll, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))
        setContentView(root)
        aturIkonSistem(statusTerang = !temaGelap(), navTerang = !temaGelap())

        Ui.insets(root) { l, t, r, b ->
            header.setPadding(Ui.dp(this, 8) + l, t, Ui.dp(this, 16) + r, 0)
            isi.setPadding(Ui.dp(this, 20) + l, Ui.dp(this, 4), Ui.dp(this, 20) + r, Ui.dp(this, 32) + b)
        }

        // ---- Server ----
        isi.addView(judul(getString(R.string.server)))
        isi.addView(Ui.text(this, getString(R.string.server_alamat), 14f, R.color.rk_text2).apply {
            setPadding(0, Ui.dp(this@SettingsActivity, 10), 0, Ui.dp(this@SettingsActivity, 6))
        })
        serverField = Ui.field(this, "https://resiku.namamu.workers.dev").apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI
            setText(store.apiBase)
        }
        isi.addView(serverField)
        isi.addView(Ui.text(this, getString(R.string.server_bantuan), 13f, R.color.rk_dim).apply {
            setPadding(0, Ui.dp(this@SettingsActivity, 8), 0, Ui.dp(this@SettingsActivity, 12))
        })
        val tombolServer = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val tes = Ui.pill(this, getString(R.string.server_tes), false) { tesServer() }
        val simpan = Ui.pill(this, getString(R.string.simpan), true) { simpanServer() }
        tombolServer.addView(tes, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
            marginEnd = Ui.dp(this@SettingsActivity, 10)
        })
        tombolServer.addView(simpan, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        isi.addView(tombolServer)

        // ---- Tampilan ----
        isi.addView(Ui.spacer(this, 0, Ui.dp(this, 26)))
        isi.addView(judul(getString(R.string.tampilan)))
        isi.addView(Ui.text(this, getString(R.string.tema), 14f, R.color.rk_text2).apply {
            setPadding(0, Ui.dp(this@SettingsActivity, 10), 0, Ui.dp(this@SettingsActivity, 6))
        })
        val pilihan = listOf(R.string.tema_hp, R.string.tema_terang, R.string.tema_gelap)
        val radio = arrayOfNulls<RadioButton>(pilihan.size)
        siapRadio = false
        for (i in pilihan.indices) {
            val rb = RadioButton(this).apply {
                text = getString(pilihan[i])
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
                setTextColor(getColor(R.color.rk_text))
                buttonTintList = ColorStateList.valueOf(getColor(R.color.rk_pri))
                minHeight = Ui.dp(this@SettingsActivity, 48)
                isChecked = store.theme == i
                setPadding(Ui.dp(this@SettingsActivity, 4), 0, 0, 0)
                setOnClickListener { pilihTema(i) }
            }
            radio[i] = rb
            isi.addView(rb)
        }
        siapRadio = true

        // ---- Notifikasi ----
        isi.addView(Ui.spacer(this, 0, Ui.dp(this, 20)))
        isi.addView(judul(getString(R.string.notif_judul)))
        val sw = Switch(this).apply {
            text = getString(R.string.notif_status)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
            setTextColor(getColor(R.color.rk_text))
            thumbTintList = ColorStateList.valueOf(getColor(R.color.rk_pri))
            minHeight = Ui.dp(this@SettingsActivity, 48)
            isChecked = store.notif
            setOnCheckedChangeListener { _, on -> ubahNotif(on) }
        }
        isi.addView(sw)
        isi.addView(Ui.text(this, getString(R.string.notif_bantuan), 13f, R.color.rk_dim).apply {
            setPadding(0, Ui.dp(this@SettingsActivity, 4), 0, 0)
        })

        // ---- Widget ----
        isi.addView(Ui.spacer(this, 0, Ui.dp(this, 20)))
        isi.addView(judul(getString(R.string.widget_judul)))
        isi.addView(Ui.text(this, getString(R.string.widget_bantuan), 13f, R.color.rk_dim).apply {
            setPadding(0, Ui.dp(this@SettingsActivity, 6), 0, Ui.dp(this@SettingsActivity, 10))
        })
        val barisWidget = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        for ((j, label) in listOf(JENIS_42 to "4×2", JENIS_41 to "4×1", JENIS_22 to "2×2")) {
            val p = Ui.pill(this, label, false) { pratinjauWidget(j) }
            barisWidget.addView(p, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginEnd = if (j != JENIS_22) Ui.dp(this@SettingsActivity, 8) else 0
            })
        }
        isi.addView(barisWidget)

        // ---- Data ----
        isi.addView(Ui.spacer(this, 0, Ui.dp(this, 20)))
        isi.addView(judul(getString(R.string.data)))
        val hapus = Ui.pill(this, getString(R.string.hapus_selesai), false) {
            AlertDialog.Builder(this)
                .setMessage(R.string.hapus_selesai_yakin)
                .setPositiveButton(R.string.ya_hapus) { _, _ ->
                    val sisa = store.list().count { it.active }
                    val semua = store.list().size
                    store.removeDelivered()
                    ResiWidget.perlu(applicationContext)
                    toast(getString(R.string.terhapus, "${semua - sisa} resi"))
                }
                .setNegativeButton(R.string.batal, null)
                .show()
        }
        isi.addView(hapus, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
            topMargin = Ui.dp(this@SettingsActivity, 10)
        })

        // ---- Tentang ----
        isi.addView(Ui.spacer(this, 0, Ui.dp(this, 26)))
        isi.addView(judul(getString(R.string.tentang)))
        isi.addView(Ui.text(this, getString(R.string.tentang_teks, BuildConfig.VERSION_NAME), 14f, R.color.rk_text2).apply {
            setPadding(0, Ui.dp(this@SettingsActivity, 10), 0, 0)
        })
    }

    private fun judul(s: String): TextView =
        Ui.text(this, s, 14f, R.color.rk_text2, medium = true)

    private fun toast(s: CharSequence) = Toast.makeText(this, s, Toast.LENGTH_SHORT).show()

    private fun ubahNotif(on: Boolean) {
        store.notif = on
        if (on && Build.VERSION.SDK_INT >= 33 && !Notif.diizinkan(this)) {
            requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 12)
        }
    }

    private fun pratinjauWidget(jenis: Int) {
        val v = ResiWidget.pratinjau(this, jenis) ?: return
        val (wDp, hDp) = when (jenis) {
            JENIS_41 -> 320 to 74
            JENIS_22 -> 150 to 150
            else -> 320 to 150
        }
        val lebar = minOf(wDp, resources.configuration.screenWidthDp - 80).coerceAtLeast(100)
        val bingkai = FrameLayout(this).apply {
            setBackgroundColor(getColor(R.color.rk_surf))
            val p = Ui.dp(this@SettingsActivity, 16)
            setPadding(p, p, p, p)
            addView(v, FrameLayout.LayoutParams(Ui.dp(context, lebar), Ui.dp(context, hDp)))
        }
        AlertDialog.Builder(this).setTitle(R.string.widget_judul).setView(bingkai)
            .setPositiveButton(android.R.string.ok, null).show()
    }

    private fun pilihTema(i: Int) {
        if (!siapRadio) return
        if (store.theme == i) return
        store.theme = i
        ResiWidget.perlu(applicationContext)
        recreate()
    }

    private fun simpanServer() {
        val v = serverField.text.toString().trim().trimEnd('/')
        if (v.isNotEmpty() && !v.startsWith("http://") && !v.startsWith("https://")) {
            toast(getString(R.string.galat_umum, "alamat harus diawali http:// atau https://"))
            return
        }
        store.apiBase = v
        toast(getString(if (v.isEmpty()) R.string.server_kosong else R.string.server_simpan))
    }

    private fun tesServer() {
        val v = serverField.text.toString().trim().trimEnd('/')
        if (v.isEmpty()) {
            toast(getString(R.string.server_kosong))
            return
        }
        toast(getString(R.string.sedang_cek))
        Thread {
            val r = Api.health(v)
            main.post {
                if (isFinishing || isDestroyed) return@post
                when (r) {
                    is Hasil.Ok -> {
                        store.apiBase = v
                        toast(getString(R.string.server_ok))
                    }
                    is Hasil.Gagal -> toast(getString(R.string.galat_umum, r.pesan))
                }
            }
        }.start()
    }
}
