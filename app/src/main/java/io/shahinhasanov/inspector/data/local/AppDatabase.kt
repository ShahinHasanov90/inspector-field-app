package io.shahinhasanov.inspector.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [InspectionEntity::class, FindingEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun inspectionDao(): InspectionDao
    abstract fun findingDao(): FindingDao
}
