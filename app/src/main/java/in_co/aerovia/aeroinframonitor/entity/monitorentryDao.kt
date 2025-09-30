package in_co.aerovia.aeroinframonitor.entity

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MonitorDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: MonitorEntry)

    @Delete
    suspend fun delete(entry: MonitorEntry)

    @Query("SELECT * FROM monitor_entries ORDER BY id ASC")
    fun getAllEntries(): Flow<List<MonitorEntry>>

    @Update
    suspend fun update(entry: MonitorEntry)
}