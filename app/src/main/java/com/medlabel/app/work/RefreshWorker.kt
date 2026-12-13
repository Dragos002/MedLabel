package com.medlabel.app.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.medlabel.app.Graph
import com.medlabel.app.showSyncNotification

class RefreshWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = try {
        Graph.repository.refresh()
        showSyncNotification(applicationContext)
        Result.success()
    } catch (e: Exception) {
        Result.retry()
    }
}