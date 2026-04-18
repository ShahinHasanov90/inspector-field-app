package io.shahinhasanov.inspector.data.repository

import com.google.common.truth.Truth.assertThat
import io.shahinhasanov.inspector.data.local.FindingDao
import io.shahinhasanov.inspector.data.local.FindingEntity
import io.shahinhasanov.inspector.data.local.InspectionDao
import io.shahinhasanov.inspector.data.local.InspectionEntity
import io.shahinhasanov.inspector.data.model.Finding
import io.shahinhasanov.inspector.data.model.FindingType
import io.shahinhasanov.inspector.data.model.InspectionStatus
import io.shahinhasanov.inspector.data.remote.InspectionDto
import io.shahinhasanov.inspector.data.remote.InspectionSubmitDto
import io.shahinhasanov.inspector.data.remote.InspectorApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Test

class InspectionRepositoryTest {

    private class FakeInspectionDao(initial: List<InspectionEntity> = emptyList()) : InspectionDao {
        val store = MutableStateFlow(initial.associateBy { it.id }.toMutableMap())

        override fun observeAll(): Flow<List<InspectionEntity>> =
            store.map { it.values.toList() }

        override fun observeById(id: String): Flow<InspectionEntity?> =
            store.map { it[id] }

        override suspend fun findById(id: String): InspectionEntity? = store.value[id]

        override suspend fun pendingSync(): List<InspectionEntity> =
            store.value.values.filter { it.pendingSync }

        override suspend fun upsert(entity: InspectionEntity) {
            val next = store.value.toMutableMap()
            next[entity.id] = entity
            store.value = next
        }

        override suspend fun upsertAll(entities: List<InspectionEntity>) {
            val next = store.value.toMutableMap()
            entities.forEach { next[it.id] = it }
            store.value = next
        }

        override suspend fun updateStatus(id: String, status: String) {
            val existing = store.value[id] ?: return
            upsert(existing.copy(status = status, pendingSync = true))
        }

        override suspend fun markSynced(id: String) {
            val existing = store.value[id] ?: return
            upsert(existing.copy(pendingSync = false))
        }

        override suspend fun clear() {
            store.value = mutableMapOf()
        }
    }

    private class FakeFindingDao(initial: List<FindingEntity> = emptyList()) : FindingDao {
        val store = MutableStateFlow(initial.associateBy { it.id }.toMutableMap())

        override fun observeByInspection(inspectionId: String): Flow<List<FindingEntity>> =
            store.map { list -> list.values.filter { it.inspectionId == inspectionId } }

        override suspend fun findByInspection(inspectionId: String): List<FindingEntity> =
            store.value.values.filter { it.inspectionId == inspectionId }

        override suspend fun upsert(entity: FindingEntity) {
            val next = store.value.toMutableMap()
            next[entity.id] = entity
            store.value = next
        }

        override suspend fun delete(id: String) {
            val next = store.value.toMutableMap()
            next.remove(id)
            store.value = next
        }
    }

    private class FakeApi(
        var remote: List<InspectionDto> = emptyList()
    ) : InspectorApi {
        val submitted = mutableListOf<InspectionSubmitDto>()

        override suspend fun listForToday(assignedTo: String): List<InspectionDto> = remote

        override suspend fun submit(payload: InspectionSubmitDto) {
            submitted += payload
        }
    }

    private fun entity(id: String, status: InspectionStatus, pending: Boolean = false) =
        InspectionEntity(
            id = id,
            declarationReference = "D-$id",
            containerNumber = "C-$id",
            priority = 1,
            assignedTo = "user-1",
            location = "Zone A",
            scheduledFor = 0L,
            status = status.name,
            pendingSync = pending
        )

    @Test
    fun `start moves pending to in progress and marks pending sync`() = runTest {
        val dao = FakeInspectionDao(listOf(entity("x", InspectionStatus.Pending)))
        val repo = InspectionRepository(dao, FakeFindingDao(), FakeApi())

        repo.start("x")

        val updated = dao.findById("x")!!
        assertThat(updated.status).isEqualTo(InspectionStatus.InProgress.name)
        assertThat(updated.pendingSync).isTrue()
    }

    @Test
    fun `complete rejects non-terminal outcomes`() = runTest {
        val dao = FakeInspectionDao(listOf(entity("x", InspectionStatus.InProgress)))
        val repo = InspectionRepository(dao, FakeFindingDao(), FakeApi())

        var threw = false
        try {
            repo.complete("x", InspectionStatus.Pending)
        } catch (_: IllegalArgumentException) {
            threw = true
        }

        assertThat(threw).isTrue()
    }

    @Test
    fun `complete writes terminal status and flags for sync`() = runTest {
        val dao = FakeInspectionDao(listOf(entity("x", InspectionStatus.InProgress)))
        val repo = InspectionRepository(dao, FakeFindingDao(), FakeApi())

        repo.complete("x", InspectionStatus.Cleared)

        val updated = dao.findById("x")!!
        assertThat(updated.status).isEqualTo(InspectionStatus.Cleared.name)
        assertThat(updated.pendingSync).isTrue()
    }

    @Test
    fun `saveFinding persists and marks parent inspection for sync`() = runTest {
        val dao = FakeInspectionDao(listOf(entity("x", InspectionStatus.InProgress)))
        val findingDao = FakeFindingDao()
        val repo = InspectionRepository(dao, findingDao, FakeApi())

        val finding = Finding(
            id = "f-1",
            inspectionId = "x",
            hsCode = "8471",
            quantity = 3,
            photoUri = null,
            notes = "Shrink wrap cut",
            findingType = FindingType.Damage,
            createdAt = 100L
        )
        repo.saveFinding(finding)

        assertThat(findingDao.store.value).containsKey("f-1")
        assertThat(dao.findById("x")!!.pendingSync).isTrue()
    }

    @Test
    fun `syncPending pushes flagged rows and clears the flag`() = runTest {
        val dao = FakeInspectionDao(
            listOf(
                entity("a", InspectionStatus.Cleared, pending = true),
                entity("b", InspectionStatus.InProgress, pending = false)
            )
        )
        val api = FakeApi()
        val repo = InspectionRepository(dao, FakeFindingDao(), api)

        val pushed = repo.syncPending()

        assertThat(pushed).isEqualTo(1)
        assertThat(api.submitted).hasSize(1)
        assertThat(api.submitted.first().inspection.id).isEqualTo("a")
        assertThat(dao.findById("a")!!.pendingSync).isFalse()
        assertThat(dao.findById("b")!!.pendingSync).isFalse()
    }
}
