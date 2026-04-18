package io.shahinhasanov.inspector.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import io.shahinhasanov.inspector.data.model.Inspection
import io.shahinhasanov.inspector.data.model.InspectionStatus

@Entity(tableName = "inspection")
data class InspectionEntity(
    @PrimaryKey val id: String,
    val declarationReference: String,
    val containerNumber: String,
    val priority: Int,
    val assignedTo: String,
    val location: String,
    val scheduledFor: Long,
    val status: String,
    val pendingSync: Boolean
) {
    fun toDomain(): Inspection = Inspection(
        id = id,
        declarationReference = declarationReference,
        containerNumber = containerNumber,
        priority = priority,
        assignedTo = assignedTo,
        location = location,
        scheduledFor = scheduledFor,
        status = InspectionStatus.valueOf(status),
        pendingSync = pendingSync
    )

    companion object {
        fun fromDomain(model: Inspection): InspectionEntity = InspectionEntity(
            id = model.id,
            declarationReference = model.declarationReference,
            containerNumber = model.containerNumber,
            priority = model.priority,
            assignedTo = model.assignedTo,
            location = model.location,
            scheduledFor = model.scheduledFor,
            status = model.status.name,
            pendingSync = model.pendingSync
        )
    }
}
