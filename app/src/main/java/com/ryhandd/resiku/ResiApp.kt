package com.ryhandd.resiku

import android.app.Application
import com.ryhandd.resiku.core.CekJob
import com.ryhandd.resiku.core.Notif

class ResiApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Notif.pastikanKanal(this)
        CekJob.jadwalkan(this)
    }
}
