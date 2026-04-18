package io.shahinhasanov.inspector.data.model

data class Inspection(
    val id: String,
    val declarationReference: String,
    val containerNumber: String,
    val priority: Int,
    val assignedTo: String,
    val location: String,
    val scheduledFor: Long,
    val status: InspectionStatus,
    val pendingSync: Boolean = false
)
