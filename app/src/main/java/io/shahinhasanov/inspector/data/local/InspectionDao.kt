package io.shahinhasanov.inspector.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface InspectionDao {

    @Query("SELECT * FROM inspection ORDER BY priority DESC, scheduledFor ASC")
    fun observeAll(): Flow<List<InspectionEntity>>

    @Query("SELECT * FROM inspection WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<InspectionEntity?>

    @Query("SELECT * FROM inspection WHERE id = :id LIMIT 1")
    suspend fun findById(id: String): InspectionEntity?

    @Query("SELECT * FROM inspection WHERE pendingSync = 1")
    suspend fun pendingSync(): List<InspectionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: InspectionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<InspectionEntity>)

    @Query("UPDATE inspection SET status = :status, pendingSync = 1 WHERE id = :id")
    suspend fun updateStatus(id: String, status: String)

    @Query("UPDATE inspection SET pendingSync = 0 WHERE id = :id")
    suspend fun markSynced(id: String)

    @Query("DELETE FROM inspection")
    suspend fun clear()
}
