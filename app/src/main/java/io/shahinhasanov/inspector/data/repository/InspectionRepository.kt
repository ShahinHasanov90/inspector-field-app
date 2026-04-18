package io.shahinhasanov.inspector.data.repository

import io.shahinhasanov.inspector.data.local.FindingDao
import io.shahinhasanov.inspector.data.local.FindingEntity
import io.shahinhasanov.inspector.data.local.InspectionDao
import io.shahinhasanov.inspector.data.local.InspectionEntity
import io.shahinhasanov.inspector.data.model.Finding
import io.shahinhasanov.inspector.data.model.Inspection
import io.shahinhasanov.inspector.data.model.InspectionStatus
import io.shahinhasanov.inspector.data.remote.FindingDto
import io.shahinhasanov.inspector.data.remote.InspectionDto
import io.shahinhasanov.inspector.data.remote.InspectionSubmitDto
import io.shahinhasanov.inspector.data.remote.InspectorApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InspectionRepository @Inject constructor(
    private val inspectionDao: InspectionDao,
    private val findingDao: FindingDao,
    private val api: InspectorApi
) {

    fun observeQueue(): Flow<List<Inspection>> =
        inspectionDao.observeAll().map { list -> list.map { it.toDomain() } }

    fun observeInspection(id: String): Flow<Inspection?> =
        inspectionDao.observeById(id).map { it?.toDomain() }

    fun observeFindings(inspectionId: String): Flow<List<Finding>> =
        findingDao.observeByInspection(inspectionId).map { list -> list.map { it.toDomain() } }

    suspend fun start(id: String) {
        val current = inspectionDao.findById(id) ?: return
        if (current.status == InspectionStatus.Pending.name) {
            inspectionDao.updateStatus(id, InspectionStatus.InProgress.name)
        }
    }

    suspend fun complete(id: String, outcome: InspectionStatus) {
        require(outcome.isTerminal) { "Outcome must be Cleared, Held, or Seized" }
        inspectionDao.updateStatus(id, outcome.name)
    }

    suspend fun saveFinding(finding: Finding) {
        findingDao.upsert(FindingEntity.fromDomain(finding))
        val current = inspectionDao.findById(finding.inspectionId)
        if (current != null && !current.pendingSync) {
            inspectionDao.upsert(current.copy(pendingSync = true))
        }
    }

    suspend fun refreshFromRemote(assignedTo: String) {
        val remote = api.listForToday(assignedTo)
        inspectionDao.upsertAll(remote.map { it.toEntity() })
    }

    suspend fun syncPending(): Int {
        val pending = inspectionDao.pendingSync()
        var pushed = 0
        pending.forEach { entity ->
            val findings = findingDao.findByInspection(entity.id)
            val payload = InspectionSubmitDto(
                inspection = entity.toDto(),
                findings = findings.map { it.toDto() }
            )
            api.submit(payload)
            inspectionDao.markSynced(entity.id)
            pushed++
        }
        return pushed
    }

    private fun InspectionDto.toEntity(): InspectionEntity = InspectionEntity(
        id = id,
        declarationReference = declarationReference,
        containerNumber = containerNumber,
        priority = priority,
        assignedTo = assignedTo,
        location = location,
        scheduledFor = scheduledFor,
        status = status,
        pendingSync = false
    )

    private fun InspectionEntity.toDto(): InspectionDto = InspectionDto(
        id = id,
        declarationReference = declarationReference,
        containerNumber = containerNumber,
        priority = priority,
        assignedTo = assignedTo,
        location = location,
        scheduledFor = scheduledFor,
        status = status
    )

    private fun FindingEntity.toDto(): FindingDto = FindingDto(
        id = id,
        inspectionId = inspectionId,
        hsCode = hsCode,
        quantity = quantity,
        photoUri = photoUri,
        notes = notes,
        findingType = findingType,
        createdAt = createdAt
    )
}
