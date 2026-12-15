package com.seonjin.nagumo

import android.content.Context
import android.content.Intent
import androidx.work.Worker
import androidx.work.WorkerParameters
import kotlin.random.Random

class ProactiveMessageWorker(
    private val appContext: Context,
    workerParams: WorkerParameters
) : Worker(appContext, workerParams) {

    override fun doWork(): Result {
        // Trigger roughly 35% of periodic checks to keep timing unpredictable like a real boyfriend
        if (Random.nextInt(100) < 35) {
            appContext.sendBroadcast(Intent(appContext, ProactiveAlarmReceiver::class.java))
        }
        return Result.success()
    }
}
