package com.example.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class UserRole(val label: String) {
    MANAGER("Manager"),
    SUPERVISOR("Supervisor"),
    WORKER("Worker")
}

enum class RequestStatus(val label: String) {
    PENDING("Pending"),
    APPROVED("Approved"),
    REJECTED("Rejected")
}

@Entity(tableName = "workers")
data class Worker(
    @PrimaryKey val id: String, // e.g., "WRK101"
    val name: String,
    val role: String, // MANAGER, SUPERVISOR, WORKER
    val department: String, // "Apparel", "Electronics", "Grocery", "Home", "Customer Service"
    val salary: Double,
    val totalDaysWorked: Int,
    val currentMonthDaysWorked: Int,
    val addressProofType: String, // "Aadhaar Card", "Passport", "Utility Bill", "Driving License"
    val addressProofDocNo: String,
    val addressDetails: String,
    val phone: String,
    val joiningDate: String,
    val pinCode: String = "1234"
)

@Entity(tableName = "leave_requests")
data class LeaveRequest(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val workerId: String,
    val workerName: String,
    val department: String,
    val isSingleDate: Boolean,
    val startDate: String, // YYYY-MM-DD
    val endDate: String,   // YYYY-MM-DD
    val reason: String,
    val status: String = RequestStatus.PENDING.name,
    val reviewedBy: String? = null,
    val reviewNote: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "permission_requests")
data class PermissionRequest(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val workerId: String,
    val workerName: String,
    val department: String,
    val date: String,     // YYYY-MM-DD
    val fromTime: String, // "09:30 AM"
    val toTime: String,   // "11:30 AM"
    val reason: String,
    val status: String = RequestStatus.PENDING.name,
    val reviewedBy: String? = null,
    val reviewNote: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "attendance_records")
data class AttendanceRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val workerId: String,
    val workerName: String,
    val department: String,
    val date: String,
    val checkInTime: String,
    val checkOutTime: String? = null,
    val status: String = "PRESENT" // PRESENT, ABSENT, HALF_DAY, ON_LEAVE
)
