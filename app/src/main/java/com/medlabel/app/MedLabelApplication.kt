package com.medlabel.app

import android.app.Application
import com.medlabel.app.work.Sync

class MedLabelApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        Graph.init(this)
        Sync.schedule(this)
    }
}