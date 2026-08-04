package com.example.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.models.AttendanceRecord
import com.example.data.models.LeaveRequest
import com.example.data.models.PermissionRequest
import com.example.data.models.Worker
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkerDao {
    @Query("SELECT * FROM workers ORDER BY id ASC")
    fun getAllWorkers(): Flow<List<Worker>>

    @Query("SELECT * FROM workers WHERE id = :workerId")
    fun getWorkerById(workerId: String): Flow<Worker?>

    @Query("SELECT * FROM workers WHERE id = :workerId LIMIT 1")
    suspend fun getWorkerByIdDirect(workerId: String): Worker?

    @Query("SELECT * FROM workers WHERE department = :department ORDER BY id ASC")
    fun getWorkersByDepartment(department: String): Flow<List<Worker>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorker(worker: Worker)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkers(workers: List<Worker>)

    @Update
    suspend fun updateWorker(worker: Worker)

    @Delete
    suspend fun deleteWorker(worker: Worker)

    @Query("SELECT COUNT(*) FROM workers")
    suspend fun getWorkerCount(): Int
}

@Dao
interface LeaveRequestDao {
    @Query("SELECT * FROM leave_requests ORDER BY timestamp DESC")
    fun getAllLeaveRequests(): Flow<List<LeaveRequest>>

    @Query("SELECT * FROM leave_requests WHERE workerId = :workerId ORDER BY timestamp DESC")
    fun getLeaveRequestsForWorker(workerId: String): Flow<List<LeaveRequest>>

    @Query("SELECT * FROM leave_requests WHERE department = :dept ORDER BY timestamp DESC")
    fun getLeaveRequestsForDept(dept: String): Flow<List<LeaveRequest>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLeaveRequest(request: LeaveRequest)

    @Query("UPDATE leave_requests SET status = :status, reviewedBy = :reviewedBy, reviewNote = :note WHERE id = :id")
    suspend fun updateStatus(id: Int, status: String, reviewedBy: String, note: String?)
}

@Dao
interface PermissionRequestDao {
    @Query("SELECT * FROM permission_requests ORDER BY timestamp DESC")
    fun getAllPermissionRequests(): Flow<List<PermissionRequest>>

    @Query("SELECT * FROM permission_requests WHERE workerId = :workerId ORDER BY timestamp DESC")
    fun getPermissionRequestsForWorker(workerId: String): Flow<List<PermissionRequest>>

    @Query("SELECT * FROM permission_requests WHERE department = :dept ORDER BY timestamp DESC")
    fun getPermissionRequestsForDept(dept: String): Flow<List<PermissionRequest>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPermissionRequest(request: PermissionRequest)

    @Query("UPDATE permission_requests SET status = :status, reviewedBy = :reviewedBy, reviewNote = :note WHERE id = :id")
    suspend fun updateStatus(id: Int, status: String, reviewedBy: String, note: String?)
}

@Dao
interface AttendanceDao {
    @Query("SELECT * FROM attendance_records ORDER BY date DESC, id DESC")
    fun getAllAttendance(): Flow<List<AttendanceRecord>>

    @Query("SELECT * FROM attendance_records WHERE workerId = :workerId ORDER BY date DESC")
    fun getAttendanceForWorker(workerId: String): Flow<List<AttendanceRecord>>

    @Query("SELECT * FROM attendance_records WHERE department = :dept ORDER BY date DESC")
    fun getAttendanceForDept(dept: String): Flow<List<AttendanceRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendance(record: AttendanceRecord)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendanceList(records: List<AttendanceRecord>)
}
