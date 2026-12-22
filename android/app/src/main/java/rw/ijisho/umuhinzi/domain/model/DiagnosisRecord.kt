package rw.ijisho.umuhinzi.domain.model

data class DiagnosisRecord(
    val id: Long = 0,
    val imagePath: String,
    val crop: String = "unknown",
    val disease: String = "unknown",
    val confidence: Float? = null,
    val status: String = STATUS_PENDING,
    val createdAt: Long = System.currentTimeMillis(),
    val notes: String = ""
) {
    companion object {
        const val STATUS_PENDING = "pending"
        const val STATUS_COMPLETED = "completed"
        const val STATUS_INCONCLUSIVE = "inconclusive"
        const val STATUS_FAILED = "failed"
    }
}
