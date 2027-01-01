package com.ryhandd.resiku.core

import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import com.ryhandd.resiku.widget.ResiWidget

/**
 * Cek berkala resi aktif (minimal tiap 15 menit) walaupun aplikasi tidak dibuka.
 * Kalau status berubah, kirim notifikasi; widget juga diperbarui.
 */
class CekJob : JobService() {
    override fun onStartJob(params: JobParameters): Boolean {
        val app = applicationContext
        Thread {
            try {
                cekBasi(app)
            } catch (_: Exception) {
            } finally {
                jobFinished(params, false)
            }
        }.start()
        return true
    }

    override fun onStopJob(params: JobParameters): Boolean = false

    companion object {
        private const val ID = 7871

        /** Selang antar cek berkala. Android membulatkan ke minimal 15 menit. */
        const val SELANG_MS = 15 * 60_000L

        /** Resi yang baru dicek lebih cepat dari ini tidak dicek lagi oleh job. */
        private const val SEGAR_MS = 10 * 60_000L

        fun jadwalkan(ctx: Context) {
            val app = ctx.applicationContext
            val jm = app.getSystemService(Context.JOB_SCHEDULER_SERVICE) as? JobScheduler ?: return
            if (jm.getPendingJob(ID) != null) return
            val info = JobInfo.Builder(ID, ComponentName(app, CekJob::class.java))
                .setPeriodic(SELANG_MS)
                .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                .setPersisted(true)
                .build()
            try {
                jm.schedule(info)
            } catch (_: Exception) {
            }
        }

        /** True kalau status paket berubah dibanding sebelumnya. */
        fun berubah(a: Track?, b: Track?): Boolean {
            if (a == null && b == null) return false
            if (a == null || b == null) return true
            return a.stage != b.stage || a.failed != b.failed || a.status != b.status
        }

        /** Cek satu resi, simpan hasilnya, dan beri notifikasi kalau status berubah. */
        fun cekSatu(ctx: Context, resi: String): Hasil<Track> {
            val store = Store(ctx)
            val s = store.find(resi) ?: return Hasil.Gagal("Resi tidak ada di daftar")
            val sebelum = s.track
            val r = Api.track(store.apiBase, resi)
            when (r) {
                is Hasil.Ok -> {
                    store.setResult(resi, r.value, null)
                    if (store.notif && berubah(sebelum, r.value)) {
                        Notif.beritahu(ctx, store.find(resi) ?: s)
                    }
                }
                is Hasil.Gagal -> store.setResult(resi, null, r.pesan)
            }
            return r
        }

        /** Cek semua resi aktif yang sudah basi. */
        fun cekBasi(ctx: Context) {
            CekJob.jadwalkan(ctx)
            val store = Store(ctx)
            val kini = System.currentTimeMillis()
            var adaPerubahan = false
            for (s in store.list()) {
                if (!s.active) continue
                if (kini - s.checkedAt < SEGAR_MS) continue
                cekSatu(ctx, s.resi)
                adaPerubahan = true
            }
            if (adaPerubahan) {
                ResiWidget.perlu(ctx)
            }
        }
    }
}
