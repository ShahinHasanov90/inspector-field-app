package io.shahinhasanov.inspector.ui.queue

import com.google.common.truth.Truth.assertThat
import io.shahinhasanov.inspector.data.model.Inspection
import io.shahinhasanov.inspector.data.model.InspectionStatus
import org.junit.Test

class QueueViewModelTest {

    private fun sample(
        id: String,
        status: InspectionStatus,
        priority: Int = 1
    ): Inspection = Inspection(
        id = id,
        declarationReference = "DECL-$id",
        containerNumber = "CONT-$id",
        priority = priority,
        assignedTo = "inspector-7",
        location = "Zone A",
        scheduledFor = 0L,
        status = status
    )

    @Test
    fun `applyFilter returns everything when filter is All`() {
        val items = listOf(
            sample("a", InspectionStatus.Pending),
            sample("b", InspectionStatus.InProgress),
            sample("c", InspectionStatus.Cleared)
        )

        val result = QueueViewModel.applyFilter(items, QueueFilter.All)

        assertThat(result).hasSize(3)
        assertThat(result.map { it.id }).containsExactly("a", "b", "c").inOrder()
    }

    @Test
    fun `applyFilter keeps only Pending when Pending is active`() {
        val items = listOf(
            sample("a", InspectionStatus.Pending),
            sample("b", InspectionStatus.InProgress),
            sample("c", InspectionStatus.Pending),
            sample("d", InspectionStatus.Seized)
        )

        val result = QueueViewModel.applyFilter(items, QueueFilter.Pending)

        assertThat(result.map { it.id }).containsExactly("a", "c").inOrder()
        assertThat(result.all { it.status == InspectionStatus.Pending }).isTrue()
    }

    @Test
    fun `applyFilter keeps only InProgress when InProgress is active`() {
        val items = listOf(
            sample("a", InspectionStatus.Pending),
            sample("b", InspectionStatus.InProgress),
            sample("c", InspectionStatus.InProgress),
            sample("d", InspectionStatus.Cleared)
        )

        val result = QueueViewModel.applyFilter(items, QueueFilter.InProgress)

        assertThat(result.map { it.id }).containsExactly("b", "c").inOrder()
    }

    @Test
    fun `applyFilter returns empty list when no items match`() {
        val items = listOf(
            sample("a", InspectionStatus.Cleared),
            sample("b", InspectionStatus.Seized)
        )

        val result = QueueViewModel.applyFilter(items, QueueFilter.Pending)

        assertThat(result).isEmpty()
    }
}
