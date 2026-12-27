package com.sequelglass.app

import android.app.Application
import com.sequelglass.app.data.repository.MediaRepositoryImpl
import com.sequelglass.app.notifications.ReleaseCheckWorker
import com.sequelglass.app.notifications.ReleaseNotificationHelper

class SequelGlassApp : Application() {
    lateinit var repository: MediaRepositoryImpl
        private set

    override fun onCreate() {
        super.onCreate()
        repository = MediaRepositoryImpl.getInstance(this)
        ReleaseNotificationHelper.createChannel(this)
        ReleaseCheckWorker.scheduleDaily(this)
    }
}
