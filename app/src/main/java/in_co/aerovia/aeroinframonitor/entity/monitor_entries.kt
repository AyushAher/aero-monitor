package in_co.aerovia.aeroinframonitor.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "monitor_entries")
data class MonitorEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val ip: String,
    val url: String,
    var status: String = "Unknown" // Online / Offline / Unknown
)
