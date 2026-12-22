package rw.ijisho.umuhinzi.data.repository

import android.content.Context
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class DiagnosisExecutor(context: Context) {

    private val repository = DiagnosisRepository(context)

    private val executor: ExecutorService =
        Executors.newSingleThreadExecutor()

    fun save(
        record: rw.ijisho.umuhinzi.domain.model.DiagnosisRecord,
        onComplete: (Long) -> Unit
    ) {
        executor.execute {
            val id = repository.save(record)
            android.os.Handler(
                android.os.Looper.getMainLooper()
            ).post {
                onComplete(id)
            }
        }
    }

    fun getAll(
        onComplete: (List<rw.ijisho.umuhinzi.domain.model.DiagnosisRecord>) -> Unit
    ) {
        executor.execute {
            val records = repository.getAll()
            android.os.Handler(
                android.os.Looper.getMainLooper()
            ).post {
                onComplete(records)
            }
        }
    }

    fun shutdown() {
        executor.shutdown()
    }
}
