package com.ryhandd.resiku.core

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import com.ryhandd.resiku.R
import com.ryhandd.resiku.ui.DetailActivity
import com.ryhandd.resiku.ui.Tema
import com.ryhandd.resiku.ui.Ui

/** Notifikasi perubahan status paket. */
object Notif {
    const val KANAL = "status_paket"

    fun pastikanKanal(ctx: Context) {
        val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        if (nm.getNotificationChannel(KANAL) == null) {
            val ch = NotificationChannel(KANAL, ctx.getString(R.string.notif_kanal), NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = ctx.getString(R.string.notif_bantuan)
            }
            nm.createNotificationChannel(ch)
        }
    }

    fun diizinkan(ctx: Context): Boolean {
        if (Build.VERSION.SDK_INT >= 33) {
            return ctx.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        }
        val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        return nm?.areNotificationsEnabled() ?: true
    }

    fun beritahu(ctx: Context, s: Shipment) {
        if (!diizinkan(ctx)) return
        pastikanKanal(ctx)
        val tema = Tema.terapkan(ctx)
        val t = s.track
        val status = Ui.status(tema, t)
        val isi = when {
            t != null -> Ui.ringkas(tema, t).ifBlank { t.status }.ifBlank { s.resi }
            s.error != null -> s.error ?: ""
            else -> s.resi
        }.ifBlank { s.resi }
        val buka = Intent(ctx, DetailActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            .putExtra(DetailActivity.EXTRA_RESI, s.resi)
        val pi = PendingIntent.getActivity(
            ctx, s.resi.hashCode(), buka,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val n = Notification.Builder(ctx, KANAL)
            .setSmallIcon(R.drawable.ic_jalan)
            .setContentTitle(ctx.getString(R.string.notif_judul_baris, s.label, status))
            .setContentText(isi)
            .setStyle(Notification.BigTextStyle().bigText(isi))
            .setContentIntent(pi)
            .setAutoCancel(true)
            .setOnlyAlertOnce(false)
            .build()
        val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        try {
            nm.notify(s.resi.hashCode(), n)
        } catch (_: SecurityException) {
        }
    }
}
