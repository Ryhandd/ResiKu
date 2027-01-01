package com.ryhandd.resiku.ui

import android.app.Activity
import android.content.Context
import android.content.res.ColorStateList
import android.content.res.Configuration
import android.graphics.Typeface
import android.os.Build
import android.text.InputType
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.WindowInsets
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.ryhandd.resiku.R
import com.ryhandd.resiku.core.Track

/** Terapkan pilihan tema (0 ikuti HP, 1 terang, 2 gelap) ke Context. */
object Tema {
    fun terapkan(base: Context): Context {
        val mode = base.getSharedPreferences("resiku", Context.MODE_PRIVATE).getInt("theme", 0)
        if (mode == 0) return base
        val cfg = Configuration(base.resources.configuration)
        val night = if (mode == 2) Configuration.UI_MODE_NIGHT_YES else Configuration.UI_MODE_NIGHT_NO
        cfg.uiMode = (cfg.uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or night
        return base.createConfigurationContext(cfg)
    }
}

/** Alat bantu tampilan, mengikuti gaya desain "Jalur". */
object Ui {
    fun dp(ctx: Context, v: Number): Int =
        (v.toFloat() * ctx.resources.displayMetrics.density + 0.5f).toInt()

    fun text(
        ctx: Context, s: CharSequence, sizeSp: Float = 14f,
        colorRes: Int = R.color.rk_text, medium: Boolean = false,
    ): TextView = TextView(ctx).apply {
        text = s
        setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp)
        setTextColor(ctx.getColor(colorRes))
        typeface = Typeface.create(if (medium) "sans-serif-medium" else "sans-serif", Typeface.NORMAL)
        includeFontPadding = false
        setLineSpacing(0f, 1.15f)
    }

    fun textWarna(ctx: Context, s: CharSequence, sizeSp: Float, color: Int, medium: Boolean = false): TextView =
        text(ctx, s, sizeSp, R.color.rk_text, medium).apply { setTextColor(color) }

    /** Tombol kapsul: isi (filled) atau tonal. Tinggi minimal 48dp. */
    fun pill(ctx: Context, label: CharSequence, filled: Boolean, onClick: () -> Unit): TextView =
        TextView(ctx).apply {
            text = label
            gravity = Gravity.CENTER
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            includeFontPadding = false
            setTextColor(ctx.getColor(if (filled) R.color.rk_onpri else R.color.rk_pri))
            background = ctx.getDrawable(if (filled) R.drawable.bg_filled else R.drawable.bg_field)
            minHeight = dp(ctx, 48)
            minimumHeight = dp(ctx, 48)
            val h = dp(ctx, 20)
            setPadding(h, dp(ctx, 12), h, dp(ctx, 12))
            isClickable = true
            isFocusable = true
            setOnClickListener { onClick() }
        }

    fun iconButton(ctx: Context, iconRes: Int, desc: String, tintColor: Int, onClick: () -> Unit): ImageButton =
        ImageButton(ctx).apply {
            layoutParams = LinearLayout.LayoutParams(dp(ctx, 48), dp(ctx, 48))
            background = TypedValue().let { tv ->
                ctx.theme.resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, tv, true)
                if (tv.resourceId != 0) ctx.getDrawable(tv.resourceId) else null
            }
            setImageResource(iconRes)
            imageTintList = ColorStateList.valueOf(tintColor)
            scaleType = ImageView.ScaleType.CENTER_INSIDE
            setPadding(dp(ctx, 12), dp(ctx, 12), dp(ctx, 12), dp(ctx, 12))
            contentDescription = desc
            setOnClickListener { onClick() }
        }

    fun field(ctx: Context, hint: CharSequence = ""): EditText =
        EditText(ctx).apply {
            this.hint = hint
            background = ctx.getDrawable(R.drawable.bg_field)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
            setTextColor(ctx.getColor(R.color.rk_text))
            setHintTextColor(ctx.getColor(R.color.rk_dim))
            val h = dp(ctx, 16)
            setPadding(h, dp(ctx, 12), h, dp(ctx, 12))
            minHeight = dp(ctx, 52)
            isSingleLine = true
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
            includeFontPadding = false
        }

    fun spacer(ctx: Context, w: Int = 0, h: Int = 0): View = View(ctx).apply {
        layoutParams = LinearLayout.LayoutParams(w, h)
    }

    fun lp(w: Int, h: Int, top: Int = 0, bottom: Int = 0, start: Int = 0, end: Int = 0): LinearLayout.LayoutParams =
        LinearLayout.LayoutParams(w, h).apply {
            topMargin = top
            bottomMargin = bottom
            marginStart = start
            marginEnd = end
        }

    // ---- teks status ----

    fun status(ctx: Context, t: Track?): String = when {
        t == null -> ctx.getString(R.string.st_none)
        t.failed -> ctx.getString(R.string.st_fail)
        else -> ctx.getString(
            when (t.stage) {
                0 -> R.string.st0
                1 -> R.string.st1
                2 -> R.string.st2
                3 -> R.string.st3
                4 -> R.string.st4
                else -> R.string.st5
            }
        )
    }

    fun tahap(ctx: Context, i: Int): String = ctx.getString(
        when (i) {
            0 -> R.string.tahap0
            1 -> R.string.tahap1
            2 -> R.string.tahap2
            3 -> R.string.tahap3
            4 -> R.string.tahap4
            else -> R.string.tahap5
        }
    )

    /** Baris kota + waktu terakhir dari sebuah Track: "Manado · 14.05". */
    fun ringkas(ctx: Context, t: Track): String {
        val waktu = com.ryhandd.resiku.core.Waktu.parse(t.lastUpdate)?.let { com.ryhandd.resiku.core.Waktu.jamDanTanggal(it) } ?: ""
        return listOf(t.city, waktu).filter { it.isNotBlank() }.joinToString(" · ")
    }

    /** Terapkan inset sistem ke view: l,t,r,b. */
    fun insets(v: View, block: (l: Int, t: Int, r: Int, b: Int) -> Unit) {
        v.setOnApplyWindowInsetsListener { _, ins ->
            if (Build.VERSION.SDK_INT >= 30) {
                val i = ins.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout())
                block(i.left, i.top, i.right, i.bottom)
            } else {
                @Suppress("DEPRECATION")
                block(ins.systemWindowInsetLeft, ins.systemWindowInsetTop, ins.systemWindowInsetRight, ins.systemWindowInsetBottom)
            }
            ins
        }
        v.requestApplyInsets()
    }

    /** Ambil kota dari teks kejadian (sama seperti normalize.js di Worker). */
    fun kotaDari(teks: String): String {
        val t = teks.substringBefore(" — ").trim()
        val kurung = Regex("\\[([^\\]]+)]").findAll(t).lastOrNull()?.groupValues?.get(1)?.trim()
        if (!kurung.isNullOrBlank()) {
            val bersih = kurung.replace(Regex("(?i)^(kota|kab\\.?|kabupaten|kec\\.?|kecamatan|kel\\.?|kelurahan)\\s+"), "").trim()
            if (bersih.isNotEmpty() && bersih.length <= 40) return bersih
        }
        Regex("(?i)\\b(?:di|at|from|to)\\s+(?:kota\\s+|kabupaten\\s+|kab\\.\\s+)?([A-Z][A-Za-z'.]+(?:\\s+[A-Z][A-Za-z'.]+){0,2})")
            .findAll(t).lastOrNull()?.groupValues?.get(1)?.let { return it.trim() }
        return ""
    }
}

/** Activity dasar: tema pilihan pengguna + konten di belakang status bar. */
abstract class BaseActivity : Activity() {
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(Tema.terapkan(newBase))
    }

    protected fun edgeToEdge() {
        if (Build.VERSION.SDK_INT >= 30) {
            window.setDecorFitsSystemWindows(false)
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
        }
    }

    /** Latar status bar / navigation bar terang = true → ikon gelap. */
    protected fun aturIkonSistem(statusTerang: Boolean, navTerang: Boolean) {
        if (Build.VERSION.SDK_INT >= 30) {
            val c = window.insetsController ?: return
            val s = android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
            val n = android.view.WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
            c.setSystemBarsAppearance(if (statusTerang) s else 0, s)
            c.setSystemBarsAppearance(if (navTerang) n else 0, n)
        } else {
            @Suppress("DEPRECATION")
            val v = window.decorView
            var vis = v.systemUiVisibility
            vis = if (statusTerang) vis or View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
            else vis and View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR.inv()
            if (Build.VERSION.SDK_INT >= 26) {
                vis = if (navTerang) vis or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
                else vis and View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR.inv()
            }
            v.systemUiVisibility = vis
        }
    }

    protected fun temaGelap(): Boolean =
        (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
}
