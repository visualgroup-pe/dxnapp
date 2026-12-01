package pe.confluencia.dxnbody.data.remote

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import pe.confluencia.dxnbody.DxnBodyApp
import java.util.concurrent.TimeUnit

/** Actualiza el catálogo cuando hay conexión a internet (cada 12 h o bajo demanda). */
class CatalogSyncWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val container = (applicationContext as DxnBodyApp).container
        if (container.settings.current().catalogUrl.isBlank()) return Result.success()
        return runCatching { container.catalogSync.syncFromRemote() }
            .fold(onSuccess = { Result.success() }, onFailure = {
                container.settings.setSyncResult(System.currentTimeMillis(), "Error: ${it.message}")
                if (runAttemptCount < 3) Result.retry() else Result.failure()
            })
    }

    companion object {
        private const val PERIODIC = "catalog-sync"
        private const val NOW = "catalog-sync-now"
        private val constraints = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()

        fun schedule(context: Context) {
            val req = PeriodicWorkRequestBuilder<CatalogSyncWorker>(12, TimeUnit.HOURS).setConstraints(constraints).build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(PERIODIC, ExistingPeriodicWorkPolicy.KEEP, req)
        }

        fun syncNow(context: Context) {
            val req = OneTimeWorkRequestBuilder<CatalogSyncWorker>().setConstraints(constraints).build()
            WorkManager.getInstance(context).enqueueUniqueWork(NOW, ExistingWorkPolicy.REPLACE, req)
        }
    }
}
