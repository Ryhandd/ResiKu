package com.ryhandd.resiku.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import com.ryhandd.resiku.R
import kotlin.math.min

/** Warna untuk menggambar jalur. */
data class JalurGaya(
    val primer: Int,
    val redup: Int,
    val latar: Int,
    val simbol: Int,
    val err: Int,
)

/**
 * Penggambar jalur 6 tahap (0 resi dibuat … 5 diterima) gaya desain "Jalur".
 * Dipakai oleh JalurView (layar) dan bitmap widget.
 */
object Jalur {
    private val rumah = floatArrayOf(
        3.5f, 11f, 12f, 4f, 12f, 4f, 20.5f, 11f,
        6f, 9.5f, 6f, 20f, 6f, 20f, 18f, 20f, 18f, 20f, 18f, 9.5f,
    )
    private val panah = floatArrayOf(5f, 12f, 19f, 12f, 13f, 6f, 19f, 12f, 13f, 18f, 19f, 12f)
    private val kota = floatArrayOf(
        3f, 21f, 21f, 21f, 6f, 21f, 6f, 5f, 6f, 5f, 13f, 3f, 13f, 3f, 13f, 21f,
        13f, 9f, 18f, 11f, 18f, 11f, 18f, 21f,
    )

    fun gambar(c: Canvas, w: Float, h: Float, di: Int, gagal: Boolean, g: JalurGaya, density: Float, kecil: Boolean) {
        if (w <= 0f || h <= 0f) return
        val tahap = di.coerceIn(0, 5)
        val r = if (kecil) 4.5f * density else 12f * density
        val tebal = if (kecil) 2.5f * density else 4f * density
        val tipis = if (kecil) 1.5f * density else 2.5f * density
        val pad = r + 4f * density
        val y = h / 2f
        val x0 = pad
        val x1 = w - pad
        val langkah = (x1 - x0) / 5f
        fun xs(i: Int) = x0 + langkah * i

        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND }

        // garis antar tahap
        for (i in 0 until 5) {
            val a = xs(i) + r * if (i == tahap) 0.55f else 0.2f
            val b = xs(i + 1) - if (i + 1 == tahap) r * 0.55f else 0f
            if (i < tahap) {
                p.color = g.primer
                p.strokeWidth = tebal
                p.pathEffect = null
                p.strokeCap = Paint.Cap.ROUND
            } else if (gagal) {
                p.color = if (i == tahap) g.err else g.redup
                p.strokeWidth = tipis
                p.pathEffect = DashPathEffect(floatArrayOf(3f * density, 3f * density), 0f)
                p.strokeCap = Paint.Cap.BUTT
            } else {
                p.color = g.redup
                p.strokeWidth = tipis
                p.pathEffect = null
                p.strokeCap = Paint.Cap.ROUND
            }
            c.drawLine(a, y, b, y, p)
        }
        p.pathEffect = null

        // tahap yang sudah lewat: palang tebal
        for (i in 0 until tahap) {
            p.color = g.primer
            p.strokeWidth = tebal + (if (kecil) 1.5f else 2.5f) * density
            p.strokeCap = Paint.Cap.ROUND
            val t = (if (kecil) 3.5f else 5f) * density
            c.drawLine(xs(i), y - t, xs(i), y + t, p)
        }

        // tahap yang belum: titik kecil samar
        for (i in tahap + 1 until 5) {
            p.color = g.redup
            p.strokeWidth = (if (kecil) 1.2f else 1.8f) * density
            p.strokeCap = Paint.Cap.ROUND
            val t = (if (kecil) 1.8f else 2.5f) * density
            c.drawLine(xs(i), y - t, xs(i), y + t, p)
        }

        // ujung tujuan: rumah (kalau belum sampai)
        if (tahap < 5) {
            gambarIkon(c, rumah, xs(5), y, r * 1.5f, g.redup, if (kecil) 1.4f * density else 1.8f * density)
        }

        // simpul tahap sekarang
        val cx = xs(tahap)
        val warnaIsi = if (gagal) g.err else g.primer
        val pFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL; color = g.latar }
        c.drawCircle(cx, y, r + 3f * density, pFill)
        pFill.color = warnaIsi
        c.drawCircle(cx, y, r, pFill)
        val ikon = when {
            gagal -> floatArrayOf(12f, 6f, 12f, 15f, 12f, 19f, 12f, 19.01f)
            tahap == 5 -> rumah
            tahap >= 3 -> kota
            else -> panah
        }
        gambarIkon(c, ikon, cx, y, r * 1.25f, g.simbol, if (kecil) 1.4f * density else 2f * density)
    }

    fun gambarIkon(c: Canvas, titik: FloatArray, cx: Float, cy: Float, ukuran: Float, warna: Int, tebal: Float) {
        val s = ukuran / 24f
        val ox = cx - 12f * s
        val oy = cy - 12f * s
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = warna
            strokeWidth = tebal
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        var i = 0
        while (i + 3 < titik.size) {
            c.drawLine(ox + titik[i] * s, oy + titik[i + 1] * s, ox + titik[i + 2] * s, oy + titik[i + 3] * s, p)
            i += 4
        }
    }

    /** Bitmap jalur untuk RemoteViews widget. */
    fun bitmap(wPx: Int, hPx: Int, di: Int, gagal: Boolean, g: JalurGaya): Bitmap {
        val bmp = Bitmap.createBitmap(wPx.coerceAtLeast(1), hPx.coerceAtLeast(1), Bitmap.Config.ARGB_8888)
        gambar(Canvas(bmp), bmp.width.toFloat(), bmp.height.toFloat(), di, gagal, g, 1f, true)
        return bmp
    }

    fun gayaBiasa(ctx: Context): JalurGaya = JalurGaya(
        primer = ctx.getColor(R.color.rk_pri),
        redup = ctx.getColor(R.color.rk_line),
        latar = ctx.getColor(R.color.rk_win),
        simbol = ctx.getColor(R.color.rk_onpri),
        err = ctx.getColor(R.color.rk_err),
    )

    /** Warna di atas latar primer (hero). */
    fun gayaBlok(ctx: Context): JalurGaya = JalurGaya(
        primer = ctx.getColor(R.color.rk_onpri),
        redup = ctx.getColor(R.color.rk_pridim),
        latar = ctx.getColor(R.color.rk_pri),
        simbol = ctx.getColor(R.color.rk_pri),
        err = ctx.getColor(R.color.rk_err),
    )

}

/** View jalur vertikal untuk layar detail: tujuan di atas, titik sekarang di posisinya. */
class JalurVertView @JvmOverloads constructor(
    ctx: Context, attrs: AttributeSet? = null,
) : View(ctx, attrs) {
    var di: Int = 0
        set(v) {
            field = v.coerceIn(0, 5)
            invalidate()
        }
    var gagal: Boolean = false
        set(v) {
            field = v
            invalidate()
        }
    var gaya: JalurGaya = Jalur.gayaBlok(ctx)
        set(v) {
            field = v
            invalidate()
        }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return
        val den = resources.displayMetrics.density
        val r = 12f * den
        val x = w / 2f
        val pad = r + 5f * den
        val atas = pad
        val bawah = h - pad
        val langkah = (bawah - atas) / 5f
        fun y(i: Int) = atas + (5 - i) * langkah
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND }

        for (i in 1..5) {
            // ruas antara tahap i dan i-1
            val ya = y(i) + if (i == di) r * 0.6f else 0f
            val yb = y(i - 1) - if (i - 1 == di) r * 0.6f else 0f
            if (yb <= ya) continue
            if (i <= di) {
                p.color = gaya.primer
                p.strokeWidth = 4f * den
                p.pathEffect = null
                p.strokeCap = Paint.Cap.ROUND
            } else if (gagal) {
                p.color = if (i - 1 == di) gaya.err else gaya.redup
                p.strokeWidth = 2.5f * den
                p.pathEffect = DashPathEffect(floatArrayOf(4f * den, 4f * den), 0f)
                p.strokeCap = Paint.Cap.BUTT
            } else {
                p.color = gaya.redup
                p.strokeWidth = 2.5f * den
                p.pathEffect = null
                p.strokeCap = Paint.Cap.ROUND
            }
            canvas.drawLine(x, ya, x, yb, p)
        }
        p.pathEffect = null

        // palang tahap lain
        for (i in 0..5) {
            if (i == di) continue
            p.color = if (i < di) gaya.primer else gaya.redup
            p.strokeWidth = (if (i < di) 5f else 2f) * den
            p.strokeCap = Paint.Cap.ROUND
            canvas.drawLine(x, y(i) - 2.5f * den, x, y(i) + 2.5f * den, p)
        }

        // tujuan (rumah) di atas kalau belum sampai
        if (di < 5) {
            Jalur.gambarIkon(canvas, floatArrayOf(
                3.5f, 11f, 12f, 4f, 12f, 4f, 20.5f, 11f,
                6f, 9.5f, 6f, 20f, 6f, 20f, 18f, 20f, 18f, 20f, 18f, 9.5f,
            ), x, y(5), r * 1.5f, gaya.redup, 1.8f * den)
        }

        // simpul sekarang
        val cy = y(di)
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL; color = gaya.latar }
        canvas.drawCircle(x, cy, r + 3f * den, fill)
        fill.color = if (gagal) gaya.err else gaya.primer
        canvas.drawCircle(x, cy, r, fill)
        val ikon = when {
            gagal -> floatArrayOf(12f, 6f, 12f, 15f, 12f, 19f, 12f, 19.01f)
            di == 5 -> floatArrayOf(
                3.5f, 11f, 12f, 4f, 12f, 4f, 20.5f, 11f,
                6f, 9.5f, 6f, 20f, 6f, 20f, 18f, 20f, 18f, 20f, 18f, 9.5f,
            )
            di >= 3 -> floatArrayOf(
                3f, 21f, 21f, 21f, 6f, 21f, 6f, 5f, 6f, 5f, 13f, 3f, 13f, 3f, 13f, 21f,
                13f, 9f, 18f, 11f, 18f, 11f, 18f, 21f,
            )
            else -> floatArrayOf(5f, 12f, 19f, 12f, 13f, 6f, 19f, 12f, 13f, 18f, 19f, 12f)
        }
        Jalur.gambarIkon(canvas, ikon, x, cy, r * 1.25f, gaya.simbol, 2f * den)
    }
}

/** View jalur horizontal. */
class JalurView @JvmOverloads constructor(
    ctx: Context, attrs: AttributeSet? = null,
) : View(ctx, attrs) {
    var di: Int = 0
        set(v) {
            field = v
            invalidate()
        }
    var gagal: Boolean = false
        set(v) {
            field = v
            invalidate()
        }
    var kecil: Boolean = false
    var gaya: JalurGaya = Jalur.gayaBiasa(ctx)
        set(v) {
            field = v
            invalidate()
        }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        Jalur.gambar(canvas, width.toFloat(), height.toFloat(), di, gagal, gaya, resources.displayMetrics.density, kecil)
    }
}
