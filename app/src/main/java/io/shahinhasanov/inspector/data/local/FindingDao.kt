package io.shahinhasanov.inspector.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FindingDao {

    @Query("SELECT * FROM finding WHERE inspectionId = :inspectionId ORDER BY createdAt DESC")
    fun observeByInspection(inspectionId: String): Flow<List<FindingEntity>>

    @Query("SELECT * FROM finding WHERE inspectionId = :inspectionId")
    suspend fun findByInspection(inspectionId: String): List<FindingEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: FindingEntity)

    @Query("DELETE FROM finding WHERE id = :id")
    suspend fun delete(id: String)
}
