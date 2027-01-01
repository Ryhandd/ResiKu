package com.ryhandd.resiku.ui

import android.content.Context
import android.view.MotionEvent
import android.widget.ScrollView

/** ScrollView yang memanggil [onTarik] saat pengguna menarik ke bawah di posisi paling atas. */
class TarikScrollView(ctx: Context, private val onTarik: () -> Unit) : ScrollView(ctx) {
    private var y0 = 0f
    private var siap = false
    private var sudah = false

    override fun onInterceptTouchEvent(ev: MotionEvent): Boolean {
        when (ev.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                y0 = ev.rawY
                siap = true
                sudah = false
            }
            MotionEvent.ACTION_MOVE -> {
                if (siap && !sudah && scrollY == 0 && ev.rawY - y0 > Ui.dp(context, 90)) {
                    sudah = true
                    siap = false
                    onTarik()
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                siap = false
            }
        }
        return super.onInterceptTouchEvent(ev)
    }
}
