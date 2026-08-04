package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.dao.AttendanceDao
import com.example.data.dao.LeaveRequestDao
import com.example.data.dao.PermissionRequestDao
import com.example.data.dao.WorkerDao
import com.example.data.models.AttendanceRecord
import com.example.data.models.LeaveRequest
import com.example.data.models.PermissionRequest
import com.example.data.models.Worker

@Database(
    entities = [Worker::class, LeaveRequest::class, PermissionRequest::class, AttendanceRecord::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun workerDao(): WorkerDao
    abstract fun leaveRequestDao(): LeaveRequestDao
    abstract fun permissionRequestDao(): PermissionRequestDao
    abstract fun attendanceDao(): AttendanceDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "store_staff_database"
                ).fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
