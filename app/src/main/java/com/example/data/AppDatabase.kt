package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface DeviceDao {
  @Query("SELECT * FROM devices ORDER BY CASE powerStatus WHEN 'OFF' THEN 0 WHEN 'UNKNOWN' THEN 1 ELSE 2 END, COALESCE(lastReplyAt, lastSentAt, createdAt) DESC")
  fun observeAllDevices(): Flow<List<DeviceEntity>>

  @Query("SELECT * FROM devices WHERE id = :id LIMIT 1")
  fun observeDeviceById(id: Long): Flow<DeviceEntity?>

  @Query("SELECT * FROM devices WHERE id = :id LIMIT 1")
  suspend fun getDeviceById(id: Long): DeviceEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertDevice(device: DeviceEntity): Long

  @Update
  suspend fun updateDevice(device: DeviceEntity)

  @Delete
  suspend fun deleteDevice(device: DeviceEntity)

  @Query("UPDATE devices SET lastSentAt = :timestamp WHERE id = :deviceId")
  suspend fun markCommandSent(deviceId: Long, timestamp: Long)

  @Query(
    "UPDATE devices SET powerStatus = :status, lastReplyText = :replyText, lastReplyAt = :timestamp WHERE id = :deviceId"
  )
  suspend fun updateDeviceStatusFromReply(
    deviceId: Long,
    status: String,
    replyText: String,
    timestamp: Long,
  )
}

@Dao
interface PowerLogDao {
  @Query("SELECT * FROM power_logs ORDER BY timestamp DESC")
  fun observeAllLogs(): Flow<List<PowerLogEntity>>

  @Query("SELECT * FROM power_logs WHERE deviceId = :deviceId ORDER BY timestamp DESC")
  fun observeLogsForDevice(deviceId: Long): Flow<List<PowerLogEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertLog(log: PowerLogEntity): Long

  @Query("DELETE FROM power_logs WHERE id = :id")
  suspend fun deleteLogById(id: Long)

  @Query("DELETE FROM power_logs")
  suspend fun clearAllLogs()
}

@Database(
  entities = [DeviceEntity::class, PowerLogEntity::class],
  version = 1,
  exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
  abstract fun deviceDao(): DeviceDao
  abstract fun powerLogDao(): PowerLogDao

  companion object {
    @Volatile private var INSTANCE: AppDatabase? = null

    fun getInstance(context: Context): AppDatabase {
      return INSTANCE
        ?: synchronized(this) {
          INSTANCE
            ?: Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "power_monitor_offline.db",
              )
              .build()
              .also { INSTANCE = it }
        }
    }
  }
}
