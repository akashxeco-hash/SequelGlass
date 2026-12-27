package com.sequelglass.app.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.sequelglass.app.core.util.DateUtils
import com.sequelglass.app.data.mock.MockMediaData
import com.sequelglass.app.data.repository.MediaRepositoryImpl
import java.util.concurrent.TimeUnit

/**
 * WorkManager background worker that checks saved movies, series, games, and books
 * once daily and triggers release-day notifications.
 */
class ReleaseCheckWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val isTest = inputData.getBoolean(KEY_IS_TEST, false)
        ReleaseNotificationHelper.createChannel(applicationContext)

        val repository = MediaRepositoryImpl.getInstance(applicationContext)
        val upcoming = repository.getReleasingSoonForNotifications()

        if (upcoming.isNotEmpty()) {
            upcoming.forEach { item ->
                val label = DateUtils.formatCountdown(item.releaseDate)
                ReleaseNotificationHelper.showReleaseNotification(applicationContext, item, label)
            }
        } else if (isTest) {
            val sample = MockMediaData.seedMediaItems().first { it.isUpcoming }
            ReleaseNotificationHelper.showReleaseNotification(
                applicationContext,
                sample,
                DateUtils.formatCountdown(sample.releaseDate)
            )
        }
        return Result.success()
    }

    companion object {
        private const val UNIQUE_WORK_NAME = "sequel_daily_release_check"
        private const val KEY_IS_TEST = "is_test"

        fun scheduleDaily(context: Context) {
            val request = PeriodicWorkRequestBuilder<ReleaseCheckWorker>(24, TimeUnit.HOURS)
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                UNIQUE_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }

        fun enqueueImmediateTest(context: Context) {
            val request = OneTimeWorkRequestBuilder<ReleaseCheckWorker>()
                .setInputData(androidx.work.workDataOf(KEY_IS_TEST to true))
                .build()
            WorkManager.getInstance(context).enqueue(request)
        }
    }
}
