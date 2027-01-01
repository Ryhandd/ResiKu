package com.ryhandd.resiku.ui

import android.Manifest
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import com.ryhandd.resiku.R
import com.ryhandd.resiku.core.CekJob
import com.ryhandd.resiku.core.Hasil
import com.ryhandd.resiku.core.Notif
import com.ryhandd.resiku.core.Shipment
import com.ryhandd.resiku.core.Store
import com.ryhandd.resiku.core.Waktu
import com.ryhandd.resiku.core.resiValid
import com.ryhandd.resiku.widget.ResiWidget
import java.util.Collections

class MainActivity : BaseActivity() {
    private lateinit var store: Store
    private lateinit var heroBox: LinearLayout
    private lateinit var alatBox: LinearLayout
    private lateinit var chipBox: LinearLayout
    private lateinit var listBox: LinearLayout
    private lateinit var backdrop: View
    private lateinit var scroll: ScrollView
    private lateinit var input: EditText
    private lateinit var cari: EditText
    private lateinit var indikator: TextView
    private lateinit var aksiBtn: TextView
    private lateinit var bar: LinearLayout
    private val checking: MutableSet<String> = Collections.synchronizedSet(HashSet())
    private val main = Handler(Looper.getMainLooper())
    private var selesaiTerbuka = false
    private var insetBawah = 0
    private var kueri = ""
    private var saring = 0 // 0 semua, 1 aktif, 2 diterima, 3 masalah
    private var menyegarkan = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        store = Store(this)
        edgeToEdge()
        bangunLayar()
        aturIkonSistem(statusTerang = temaGelap(), navTerang = !temaGelap())
        gambarUlang()
        CekJob.jadwalkan(this)
        mintaIzinNotif()
    }

    private fun mintaIzinNotif() {
        if (Build.VERSION.SDK_INT >= 33 && !Notif.diizinkan(this) && store.notif && !store.notifDitanya) {
            store.notifDitanya = true
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 11)
        }
    }

    private fun bangunLayar() {
        val root = FrameLayout(this).apply { setBackgroundColor(getColor(R.color.rk_win)) }
        backdrop = View(this).apply { setBackgroundColor(getColor(R.color.rk_pri)) }
        root.addView(backdrop, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, Ui.dp(this, 320), Gravity.TOP))

        scroll = TarikScrollView(this) { cekSemuaManual() }.apply {
            isFillViewport = true
            clipToPadding = false
            overScrollMode = View.OVER_SCROLL_NEVER
        }
        val kolom = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        heroBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(getColor(R.color.rk_pri))
        }
        alatBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(Ui.dp(this@MainActivity, 16), Ui.dp(this@MainActivity, 4), Ui.dp(this@MainActivity, 16), 0)
        }
        cari = Ui.field(this, getString(R.string.cari_resi)).apply {
            inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
            imeOptions = EditorInfo.IME_ACTION_SEARCH
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
                override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
                override fun afterTextChanged(s: Editable?) {
                    kueri = s?.toString() ?: ""
                    gambarDaftarSaja()
                }
            })
        }
        alatBox.addView(cari)
        val gulirChip = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            clipToPadding = false
            setPadding(0, Ui.dp(this@MainActivity, 10), 0, Ui.dp(this@MainActivity, 10))
        }
        chipBox = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        gulirChip.addView(chipBox)
        alatBox.addView(gulirChip)
        indikator = Ui.text(this, getString(R.string.menyegarkan), 13f, R.color.rk_pri, medium = true).apply {
            setPadding(0, 0, 0, Ui.dp(this@MainActivity, 10))
            visibility = View.GONE
        }
        alatBox.addView(indikator)
        listBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(Ui.dp(this@MainActivity, 16), 0, Ui.dp(this@MainActivity, 16), Ui.dp(this@MainActivity, 8))
        }
        kolom.addView(heroBox)
        kolom.addView(alatBox)
        kolom.addView(listBox)
        scroll.addView(kolom)
        root.addView(scroll, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT))

        // bilah bawah: kolom resi + tombol tempel/cek
        bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(getColor(R.color.rk_win))
            elevation = Ui.dp(this@MainActivity, 6).toFloat()
        }
        input = Ui.field(this, getString(R.string.nomor_resi)).apply {
            inputType = android.text.InputType.TYPE_CLASS_TEXT or
                android.text.InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS or
                android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
            imeOptions = EditorInfo.IME_ACTION_DONE
            setOnEditorActionListener { _, actionId, _ ->
                if (actionId == EditorInfo.IME_ACTION_DONE) {
                    kirim()
                    true
                } else false
            }
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
                override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
                override fun afterTextChanged(s: Editable?) = perbaruiTombol()
            })
        }
        aksiBtn = Ui.pill(this, getString(R.string.tempel), true) {
            if (input.text.isBlank()) tempel() else kirim()
        }
        bar.addView(input, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
            marginEnd = Ui.dp(this@MainActivity, 10)
        })
        bar.addView(aksiBtn)
        root.addView(bar, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM))

        setContentView(root)
        Ui.insets(root) { l, t, r, b ->
            insetBawah = b
            heroBox.setPadding(Ui.dp(this, 16), t + Ui.dp(this, 8), Ui.dp(this, 16), Ui.dp(this, 24))
            bar.setPadding(Ui.dp(this, 16) + l, Ui.dp(this, 10), Ui.dp(this, 16) + r, Ui.dp(this, 10) + b)
            alatBox.setPadding(Ui.dp(this, 16) + l, Ui.dp(this, 4), Ui.dp(this, 16) + r, 0)
            listBox.setPadding(Ui.dp(this, 16) + l, 0, Ui.dp(this, 16) + r, Ui.dp(this, 96) + b)
        }
        perbaruiTombol()
    }

    override fun onResume() {
        super.onResume()
        gambarUlang()
        cekYangBasi()
    }

    private fun perbaruiTombol() {
        if (!::aksiBtn.isInitialized) return
        aksiBtn.text = getString(if (input.text.isBlank()) R.string.tempel else R.string.cek)
    }

    private fun toast(s: CharSequence) = Toast.makeText(this, s, Toast.LENGTH_SHORT).show()

    private fun tempel() {
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val teks = cm.primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.coerceToText(this)?.toString()
        if (teks.isNullOrBlank()) {
            toast(getString(R.string.resi_tidak_valid))
            return
        }
        val m = Regex("[A-Za-z0-9-]{6,40}").find(teks)?.takeIf { it.value.any(Char::isLetterOrDigit) }
        if (m == null) {
            toast(getString(R.string.resi_tidak_valid))
            return
        }
        input.setText(m.value.uppercase())
        input.setSelection(input.text.length)
    }

    private fun kirim() {
        val resi = input.text.toString().trim().uppercase()
        if (!resiValid(resi)) {
            toast(getString(R.string.resi_tidak_valid))
            return
        }
        if (!store.add(resi)) {
            toast(getString(R.string.resi_duplikat))
            return
        }
        input.text.clear()
        toast(getString(R.string.resi_baru))
        gambarUlang()
        cek(resi, true)
    }

    /** Cek semua resi aktif yang belum dicek atau sudah lewat 5 menit. */
    private fun cekYangBasi() {
        val kini = System.currentTimeMillis()
        for (s in store.list()) {
            if (!s.active) continue
            if (kini - s.checkedAt > 5 * 60_000L) cek(s.resi, false)
        }
    }

    private fun cek(resi: String, suara: Boolean) {
        if (!checking.add(resi)) return
        val base = store.apiBase
        if (base.isBlank()) {
            checking.remove(resi)
            store.setResult(resi, null, getString(R.string.belum_diatur))
            gambarUlang()
            toast(getString(R.string.belum_diatur))
            return
        }
        gambarUlang()
        Thread {
            val r = CekJob.cekSatu(applicationContext, resi)
            main.post {
                checking.remove(resi)
                if (checking.isEmpty()) menyegarkan = false
                gambarUlang()
                ResiWidget.perlu(applicationContext)
                if (r is Hasil.Gagal) {
                    val pesan = if (r.belumDiatur) getString(R.string.belum_diatur)
                    else getString(R.string.galat_umum, r.pesan)
                    if (suara || !r.belumDiatur) toast(pesan)
                }
            }
        }.start()
    }

    /** Cek ulang semua resi aktif sekarang juga (tarik ke bawah / tombol segarkan). */
    private fun cekSemuaManual() {
        val aktif = store.list().filter { it.active }
        if (aktif.isEmpty()) {
            if (store.list().isEmpty()) toast(getString(R.string.belum_ada_resi)) else toast(getString(R.string.sudah_terbaru))
            return
        }
        menyegarkan = true
        var mulai = 0
        for (s in aktif) {
            if (checking.add(s.resi)) {
                mulai++
                Thread {
                    val r = CekJob.cekSatu(applicationContext, s.resi)
                    main.post {
                        checking.remove(s.resi)
                        if (checking.isEmpty()) menyegarkan = false
                        gambarUlang()
                        ResiWidget.perlu(applicationContext)
                        if (r is Hasil.Gagal && (r.belumDiatur || aktif.size == 1)) {
                            val pesan = if (r.belumDiatur) getString(R.string.belum_diatur)
                            else getString(R.string.galat_umum, r.pesan)
                            toast(pesan)
                        }
                    }
                }.start()
            }
        }
        if (mulai > 0) {
            toast(getString(R.string.menyegarkan))
            gambarUlang()
        }
    }

    // ---- tampilan ----

    private fun gambarUlang() {
        if (isFinishing || isDestroyed) return
        val list = store.list()
        val utama = store.utama(list)
        gambarHero(utama)
        gambarChip()
        alatBox.visibility = if (list.isEmpty()) View.GONE else View.VISIBLE
        indikator.visibility = if (menyegarkan) View.VISIBLE else View.GONE
        gambarDaftar(list, utama)

        val jumlahHero = if (utama != null) 300 else 180
        (backdrop.layoutParams as FrameLayout.LayoutParams).height = Ui.dp(this, jumlahHero)
    }

    private fun gambarDaftarSaja() {
        if (isFinishing || isDestroyed || !::listBox.isInitialized) return
        val list = store.list()
        gambarDaftar(list, store.utama(list))
    }

    private fun gambarChip() {
        chipBox.removeAllViews()
        val pilihan = intArrayOf(R.string.filter_semua, R.string.filter_aktif, R.string.filter_diterima, R.string.filter_masalah)
        for (i in pilihan.indices) {
            val t = Ui.pill(this, getString(pilihan[i]), saring == i) {
                if (saring != i) {
                    saring = i
                    gambarChip()
                    gambarDaftarSaja()
                    scroll.smoothScrollTo(0, 0)
                }
            }
            chipBox.addView(t, LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                marginEnd = Ui.dp(this@MainActivity, 8)
            })
        }
    }

    private fun cocok(s: Shipment, q: String): Boolean {
        if (q.isEmpty()) return true
        return s.label.contains(q, true) || s.resi.contains(q, true) || (s.track?.courier?.contains(q, true) == true) || (s.track?.city?.contains(q, true) == true)
    }

    private fun cocokSaring(s: Shipment): Boolean = when (saring) {
        1 -> s.active
        2 -> s.track?.delivered == true
        3 -> s.track?.failed == true || s.error != null
        else -> true
    }

    private fun gambarHero(utama: Shipment?) {
        heroBox.removeAllViews()

        val atas = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        atas.addView(Ui.text(this, getString(R.string.app_name), 26f, R.color.rk_onpri, medium = true))
        atas.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f))
        if (utama != null) {
            atas.addView(Ui.iconButton(this, R.drawable.ic_ulang, getString(R.string.cek_semua), getColor(R.color.rk_onpri)) {
                cekSemuaManual()
            })
        }
        atas.addView(Ui.iconButton(this, R.drawable.ic_setelan, getString(R.string.setelan), getColor(R.color.rk_onpri)) {
            startActivity(Intent(this@MainActivity, SettingsActivity::class.java))
        })
        heroBox.addView(atas)

        if (utama == null) {
            heroBox.addView(Ui.text(this, getString(R.string.judul_kosong), 24f, R.color.rk_onpri, medium = true).apply {
                setPadding(0, Ui.dp(this@MainActivity, 20), 0, 0)
            })
            heroBox.addView(Ui.text(this, getString(R.string.sub_kosong), 15f, R.color.rk_onpri).apply {
                alpha = 0.85f
                setPadding(0, Ui.dp(this@MainActivity, 6), 0, 0)
            })
            return
        }

        val wadah = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, Ui.dp(this@MainActivity, 20), 0, 0)
            isClickable = true
            setOnClickListener { bukaDetail(utama) }
        }
        wadah.addView(Ui.text(this, utama.label, 16f, R.color.rk_onpri).apply { alpha = 0.85f })
        val t = utama.track
        val status = when {
            checking.contains(utama.resi) && t == null -> getString(R.string.sedang_cek)
            else -> Ui.status(this, t)
        }
        val statusView = Ui.text(this, status, 32f, R.color.rk_onpri, medium = true).apply {
            setPadding(0, Ui.dp(this@MainActivity, 2), 0, 0)
        }
        if (t != null) statusView.maxLines = 2
        wadah.addView(statusView)

        val sub = when {
            t != null -> Ui.ringkas(this, t)
            utama.error != null -> utama.error ?: ""
            checking.contains(utama.resi) -> utama.resi
            else -> getString(R.string.belum_dicek)
        }
        if (sub.isNotBlank()) {
            wadah.addView(Ui.text(this, sub, 16f, R.color.rk_onpri).apply {
                alpha = 0.85f
                setPadding(0, Ui.dp(this@MainActivity, 4), 0, 0)
            })
        }

        if (t != null) {
            val jalur = JalurView(this).apply {
                di = t.stage
                gagal = t.failed
                gaya = Jalur.gayaBlok(this@MainActivity)
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(this@MainActivity, 76)).apply {
                    topMargin = Ui.dp(this@MainActivity, 14)
                }
            }
            wadah.addView(jalur)
            val ujung = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            ujung.addView(Ui.text(this, t.sender.ifBlank { t.destination }.ifBlank { getString(R.string.asal) }, 14f, R.color.rk_onpri).apply {
                alpha = 0.8f
                maxLines = 1
                isSingleLine = true
                ellipsize = android.text.TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            ujung.addView(Ui.text(this, getString(R.string.rumah), 14f, R.color.rk_onpri).apply {
                alpha = 0.8f
                gravity = Gravity.END
            })
            wadah.addView(ujung)
        }
        heroBox.addView(wadah)
    }

    private fun bukaDetail(s: Shipment) {
        startActivity(Intent(this, DetailActivity::class.java).putExtra(DetailActivity.EXTRA_RESI, s.resi))
    }

    private fun gambarDaftar(list: List<Shipment>, utama: Shipment?) {
        listBox.removeAllViews()
        val q = kueri.trim()
        if (q.isNotEmpty() || saring != 0) {
            val cocokList = list.filter { cocok(it, q) && cocokSaring(it) }
            if (cocokList.isEmpty()) {
                listBox.addView(Ui.text(this, getString(R.string.tidak_cocok), 15f, R.color.rk_text2).apply {
                    setPadding(0, Ui.dp(this@MainActivity, 20), 0, Ui.dp(this@MainActivity, 20))
                })
            } else {
                var pertama = true
                for (s in cocokList) {
                    if (!pertama) listBox.addView(pemisah())
                    pertama = false
                    listBox.addView(baris(s))
                }
            }
            return
        }
        val aktif = list.filter { it.active && it.resi != utama?.resi }
        var pertama = true
        for (s in aktif) {
            if (!pertama) listBox.addView(pemisah())
            pertama = false
            listBox.addView(baris(s))
        }

        val selesai = list.filter { !it.active }
        if (selesai.isNotEmpty()) {
            val kaki = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(Ui.dp(this@MainActivity, 4), Ui.dp(this@MainActivity, 14), Ui.dp(this@MainActivity, 4), Ui.dp(this@MainActivity, 14))
                isClickable = true
                setOnClickListener {
                    selesaiTerbuka = !selesaiTerbuka
                    gambarUlang()
                }
            }
            kaki.addView(Ui.text(this, getString(R.string.selesai_paket, selesai.size), 14f, R.color.rk_text2, medium = true),
                LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            val panah = ImageView(this).apply {
                setImageResource(R.drawable.ic_bawah)
                imageTintList = android.content.res.ColorStateList.valueOf(getColor(R.color.rk_text2))
                rotation = if (selesaiTerbuka) 180f else 0f
            }
            kaki.addView(panah, LinearLayout.LayoutParams(Ui.dp(this, 20), Ui.dp(this, 20)))
            listBox.addView(kaki)
            if (selesaiTerbuka) {
                var p = true
                for (s in selesai) {
                    if (!p) listBox.addView(pemisah())
                    p = false
                    listBox.addView(baris(s))
                }
            }
        }
    }

    private fun pemisah(): View = View(this).apply {
        setBackgroundColor(getColor(R.color.rk_line))
        alpha = 0.55f
        layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(this@MainActivity, 1)).apply {
            marginStart = Ui.dp(this@MainActivity, 4)
        }
    }

    private fun baris(s: Shipment): View {
        val t = s.track
        val cek = checking.contains(s.resi)
        val baris = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, Ui.dp(this@MainActivity, 12), 0, Ui.dp(this@MainActivity, 12))
            isClickable = true
            val tv = TypedValue()
            if (theme.resolveAttribute(android.R.attr.selectableItemBackground, tv, true) && tv.resourceId != 0) {
                background = getDrawable(tv.resourceId)
            }
            setOnClickListener { bukaDetail(s) }
        }
        val baris1 = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        baris1.addView(Ui.text(this, s.label, 14f, R.color.rk_text2), LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        val waktu = t?.let { Waktu.parse(it.lastUpdate) } ?: s.checkedAt.takeIf { it > 0 }
        if (waktu != null) baris1.addView(Ui.text(this, Waktu.jamDanTanggal(waktu), 12f, R.color.rk_dim))
        baris.addView(baris1)

        val status = when {
            cek && t == null -> getString(R.string.sedang_cek)
            t == null && s.checkedAt == 0L -> getString(R.string.belum_dicek)
            else -> Ui.status(this, t)
        }
        val warnaStatus = if (t?.failed == true) getColor(R.color.rk_err) else getColor(R.color.rk_text)
        baris.addView(Ui.textWarna(this, status, 20f, warnaStatus, medium = true).apply {
            setPadding(0, Ui.dp(this@MainActivity, 1), 0, 0)
        })

        val subKiri = when {
            t != null -> t.city
            s.error != null -> s.error ?: ""
            else -> s.resi
        }
        val baris3 = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        baris3.addView(Ui.text(this, subKiri, if (t == null && s.error != null) 13f else 16f, if (t == null && s.error != null) R.color.rk_dim else R.color.rk_text2).apply {
            maxLines = 2
        }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        baris.addView(baris3, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
            topMargin = Ui.dp(this@MainActivity, 2)
        })

        if (t != null) {
            val jalur = JalurView(this).apply {
                di = t.stage
                gagal = t.failed
                kecil = true
                gaya = Jalur.gayaBiasa(this@MainActivity)
            }
            baris.addView(jalur, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(this@MainActivity, 34)).apply {
                topMargin = Ui.dp(this@MainActivity, 8)
            })
        }
        return baris
    }
}
