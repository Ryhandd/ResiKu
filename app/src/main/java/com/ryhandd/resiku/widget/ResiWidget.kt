package com.ryhandd.resiku.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.RemoteViews
import com.ryhandd.resiku.R
import com.ryhandd.resiku.core.CekJob
import com.ryhandd.resiku.core.Shipment
import com.ryhandd.resiku.core.Store
import com.ryhandd.resiku.core.Waktu
import com.ryhandd.resiku.ui.DetailActivity
import com.ryhandd.resiku.ui.Jalur
import com.ryhandd.resiku.ui.JalurGaya
import com.ryhandd.resiku.ui.MainActivity
import com.ryhandd.resiku.ui.Tema
import com.ryhandd.resiku.ui.Ui

const val JENIS_42 = 42
const val JENIS_41 = 41
const val JENIS_22 = 22

/** Pintasan untuk activity: perbarui semua widget. */
object ResiWidget {
    fun perlu(ctx: Context) = ResiWidgetBase.perlu(ctx)
    fun pratinjau(ctx: Context, jenis: Int): View? = ResiWidgetBase.pratinjau(ctx, jenis)
}

class ResiWidget42 : ResiWidgetBase(JENIS_42)
class ResiWidget41 : ResiWidgetBase(JENIS_41)
class ResiWidget22 : ResiWidgetBase(JENIS_22)

/** Penerima widget ResiKu: 4×2, 4×1, 2×2. */
abstract class ResiWidgetBase(private val jenis: Int) : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext
        if (intent.action == ACTION_REFRESH) {
            val pending = goAsync()
            Thread {
                try {
                    val store = Store(app)
                    val u = store.utama()
                    if (u != null && u.active) {
                        CekJob.cekSatu(app, u.resi)
                    }
                } catch (_: Exception) {
                } finally {
                    main.post {
                        try {
                            perbarui(app, jenis)
                        } finally {
                            pending.finish()
                        }
                    }
                }
            }.start()
            return
        }
        perbarui(app, jenis)
    }

    companion object {
        const val ACTION_REFRESH = "com.ryhandd.resiku.action.WIDGET_REFRESH"
        private val main = Handler(Looper.getMainLooper())

        private fun kelas(jenis: Int): Class<*> = when (jenis) {
            JENIS_41 -> ResiWidget41::class.java
            JENIS_22 -> ResiWidget22::class.java
            else -> ResiWidget42::class.java
        }

        private fun layout(jenis: Int): Int = when (jenis) {
            JENIS_41 -> R.layout.widget_41
            JENIS_22 -> R.layout.widget_22
            else -> R.layout.widget_42
        }

        /** Perbarui semua ukuran widget (dipanggil setelah data berubah). */
        fun perlu(ctx: Context) {
            val app = ctx.applicationContext
            for (j in intArrayOf(JENIS_42, JENIS_41, JENIS_22)) {
                try {
                    perbarui(app, j)
                } catch (_: Exception) {
                }
            }
        }

        fun perbarui(ctx: Context, jenis: Int) {
            val mgr = AppWidgetManager.getInstance(ctx) ?: return
            val ids = try {
                mgr.getAppWidgetIds(ComponentName(ctx, kelas(jenis)))
            } catch (_: Exception) {
                return
            }
            if (ids.isEmpty()) return
            val store = Store(ctx)
            val list = store.list()
            val utama = store.utama(list)
            for (id in ids) {
                try {
                    val opsi = mgr.getAppWidgetOptions(id)
                    val wDp = opsi.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 250).coerceAtLeast(80)
                    val hDp = opsi.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 110).coerceAtLeast(40)
                    mgr.updateAppWidget(id, bangun(ctx, jenis, wDp, hDp, list, utama))
                } catch (_: Exception) {
                }
            }
        }

        /** Render pratinjau widget di dalam aplikasi (untuk layar Setelan). */
        fun pratinjau(ctx: Context, jenis: Int): View? {
            val (wDp, hDp) = when (jenis) {
                JENIS_41 -> 320 to 74
                JENIS_22 -> 150 to 150
                else -> 320 to 150
            }
            return try {
                val store = Store(ctx)
                val list = store.list()
                bangun(ctx, jenis, wDp, hDp, list, store.utama(list)).apply(ctx, android.widget.FrameLayout(ctx))
            } catch (_: Exception) {
                null
            }
        }

        private fun bangun(
            ctx: Context, jenis: Int, wDp: Int, hDp: Int,
            list: List<Shipment>, utama: Shipment?,
        ): RemoteViews {
            val tema = Tema.terapkan(ctx)
            val cText = tema.getColor(R.color.rk_text)
            val cText2 = tema.getColor(R.color.rk_text2)
            val cDim = tema.getColor(R.color.rk_dim)
            val cErr = tema.getColor(R.color.rk_err)
            val cWin = tema.getColor(R.color.rk_win)
            val cLine = tema.getColor(R.color.rk_line)
            val cPri = tema.getColor(R.color.rk_pri)
            val cOnPri = tema.getColor(R.color.rk_onpri)
            val den = ctx.resources.displayMetrics.density
            val rv = RemoteViews(tema.packageName, layout(jenis))

            // latar bulat sesuai tema pilihan pengguna
            val bw = Ui.dp(ctx, if (jenis == JENIS_22) 200 else 400)
            val bh = Ui.dp(ctx, if (jenis == JENIS_41) 110 else 200)
            rv.setImageViewBitmap(R.id.widget_latar, latar(bw, bh, cWin, cLine, 22f * den))

            val gaya = JalurGaya(primer = cPri, redup = cLine, latar = cWin, simbol = cOnPri, err = cErr)

            if (utama == null) {
                rv.setViewVisibility(R.id.widget_utama, View.GONE)
                rv.setViewVisibility(R.id.widget_kosong, View.VISIBLE)
                rv.setTextColor(R.id.widget_kosong, cText2)
                val buka = Intent(ctx, MainActivity::class.java)
                rv.setOnClickPendingIntent(
                    R.id.widget_akar,
                    PendingIntent.getActivity(ctx, jenis, buka, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
                )
                rv.setOnClickPendingIntent(R.id.widget_ulang, pendingUlang(ctx, jenis))
                return rv
            }

            rv.setViewVisibility(R.id.widget_utama, View.VISIBLE)
            rv.setViewVisibility(R.id.widget_kosong, View.GONE)

            val t = utama.track
            val dicek = utama.checkedAt.takeIf { it > 0 }
            rv.setTextViewText(R.id.widget_nama, utama.label)
            rv.setTextColor(R.id.widget_nama, cText2)
            rv.setTextViewText(R.id.widget_status, Ui.status(tema, t))
            rv.setTextColor(R.id.widget_status, if (t?.failed == true) cErr else cText)
            val sub = when {
                t != null -> Ui.ringkas(tema, t).ifBlank { t.status }.ifBlank { utama.resi }
                utama.error != null -> utama.error ?: ""
                else -> utama.resi
            }
            rv.setTextViewText(R.id.widget_sub, sub)
            rv.setTextColor(R.id.widget_sub, cText2)
            rv.setTextViewText(R.id.widget_waktu, if (dicek != null) "Dicek " + Waktu.jamDanTanggal(dicek) else "")
            rv.setTextColor(R.id.widget_waktu, cDim)
            rv.setInt(R.id.widget_ulang, "setColorFilter", cDim)
            rv.setOnClickPendingIntent(R.id.widget_ulang, pendingUlang(ctx, jenis))

            val buka = Intent(ctx, if (utama.track != null) DetailActivity::class.java else MainActivity::class.java)
                .putExtra(DetailActivity.EXTRA_RESI, utama.resi)
            rv.setOnClickPendingIntent(
                R.id.widget_akar,
                PendingIntent.getActivity(ctx, jenis, buka, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            )

            if (t == null) {
                rv.setViewVisibility(R.id.widget_jalur, View.GONE)
                rv.setViewVisibility(R.id.widget_baris, View.GONE)
                return rv
            }
            rv.setViewVisibility(R.id.widget_jalur, View.VISIBLE)
            when (jenis) {
                JENIS_42 -> {
                    val w = Ui.dp(ctx, (wDp - 30).coerceAtLeast(60))
                    rv.setImageViewBitmap(R.id.widget_jalur, Jalur.bitmap(w, Ui.dp(ctx, 24), t.stage, t.failed, gaya))
                    val lain = list.filter { it.active && it.resi != utama.resi && it.track != null }.take(2)
                    rv.removeAllViews(R.id.widget_baris)
                    if (lain.isEmpty()) {
                        rv.setViewVisibility(R.id.widget_baris, View.GONE)
                    } else {
                        rv.setViewVisibility(R.id.widget_baris, View.VISIBLE)
                        for (s in lain) {
                            val row = RemoteViews(tema.packageName, R.layout.widget_row_small)
                            row.setTextViewText(R.id.row_nama, s.label)
                            row.setTextColor(R.id.row_nama, cText2)
                            val st = s.track!!
                            row.setImageViewBitmap(R.id.row_jalur, Jalur.bitmap(Ui.dp(ctx, 76), Ui.dp(ctx, 16), st.stage, st.failed, gaya))
                            rv.addView(R.id.widget_baris, row)
                        }
                    }
                }
                JENIS_41 -> {
                    rv.setImageViewBitmap(R.id.widget_jalur, Jalur.bitmap(Ui.dp(ctx, 96), Ui.dp(ctx, 22), t.stage, t.failed, gaya))
                }
                else -> {
                    val w = Ui.dp(ctx, (wDp - 24).coerceAtLeast(40))
                    val h = Ui.dp(ctx, (hDp - 96).coerceIn(22, 60))
                    rv.setImageViewBitmap(R.id.widget_jalur, Jalur.bitmap(w, h, t.stage, t.failed, gaya))
                }
            }
            return rv
        }

        private fun pendingUlang(ctx: Context, jenis: Int): PendingIntent =
            PendingIntent.getBroadcast(
                ctx, 100 + jenis,
                Intent(ctx, kelas(jenis)).setAction(ACTION_REFRESH),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )

        private fun latar(w: Int, h: Int, isi: Int, garis: Int, radius: Float): Bitmap {
            val bmp = Bitmap.createBitmap(w.coerceAtLeast(1), h.coerceAtLeast(1), Bitmap.Config.ARGB_8888)
            val d = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = radius
                setColor(isi)
                setStroke(2, garis)
            }
            d.setBounds(0, 0, bmp.width, bmp.height)
            d.draw(Canvas(bmp))
            return bmp
        }
    }
}
