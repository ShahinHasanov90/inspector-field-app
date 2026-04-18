package io.shahinhasanov.inspector.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import io.shahinhasanov.inspector.data.model.Finding
import io.shahinhasanov.inspector.data.model.FindingType

@Entity(
    tableName = "finding",
    foreignKeys = [
        ForeignKey(
            entity = InspectionEntity::class,
            parentColumns = ["id"],
            childColumns = ["inspectionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("inspectionId")]
)
data class FindingEntity(
    @PrimaryKey val id: String,
    val inspectionId: String,
    val hsCode: String?,
    val quantity: Int?,
    val photoUri: String?,
    val notes: String,
    val findingType: String,
    val createdAt: Long
) {
    fun toDomain(): Finding = Finding(
        id = id,
        inspectionId = inspectionId,
        hsCode = hsCode,
        quantity = quantity,
        photoUri = photoUri,
        notes = notes,
        findingType = FindingType.valueOf(findingType),
        createdAt = createdAt
    )

    companion object {
        fun fromDomain(model: Finding): FindingEntity = FindingEntity(
            id = model.id,
            inspectionId = model.inspectionId,
            hsCode = model.hsCode,
            quantity = model.quantity,
            photoUri = model.photoUri,
            notes = model.notes,
            findingType = model.findingType.name,
            createdAt = model.createdAt
        )
    }
}
