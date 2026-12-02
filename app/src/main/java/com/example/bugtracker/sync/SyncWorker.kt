
package com.example.bugtracker.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.bugtracker.AppContainer
import java.io.IOException

class SyncWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            val repository = AppContainer.repository

            repository.syncIssues()

            Result.success()

        } catch (e: IOException) {

            if (runAttemptCount < 5) {
                Result.retry()
            } else {
                Result.failure()
            }

        } catch (e: IllegalStateException) {

            if (runAttemptCount < 5) {
                Result.retry()
            } else {
                Result.failure()
            }
        }
    }
}
