package io.shahinhasanov.inspector.data.model

data class Finding(
    val id: String,
    val inspectionId: String,
    val hsCode: String?,
    val quantity: Int?,
    val photoUri: String?,
    val notes: String,
    val findingType: FindingType,
    val createdAt: Long
)
