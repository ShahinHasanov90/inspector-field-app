package io.shahinhasanov.inspector.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class InspectionDto(
    @SerialName("id") val id: String,
    @SerialName("declaration_reference") val declarationReference: String,
    @SerialName("container_number") val containerNumber: String,
    @SerialName("priority") val priority: Int,
    @SerialName("assigned_to") val assignedTo: String,
    @SerialName("location") val location: String,
    @SerialName("scheduled_for") val scheduledFor: Long,
    @SerialName("status") val status: String
)

@Serializable
data class FindingDto(
    @SerialName("id") val id: String,
    @SerialName("inspection_id") val inspectionId: String,
    @SerialName("hs_code") val hsCode: String? = null,
    @SerialName("quantity") val quantity: Int? = null,
    @SerialName("photo_uri") val photoUri: String? = null,
    @SerialName("notes") val notes: String,
    @SerialName("finding_type") val findingType: String,
    @SerialName("created_at") val createdAt: Long
)

@Serializable
data class InspectionSubmitDto(
    @SerialName("inspection") val inspection: InspectionDto,
    @SerialName("findings") val findings: List<FindingDto>
)
