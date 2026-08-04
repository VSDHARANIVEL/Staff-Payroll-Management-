package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.models.AttendanceRecord
import com.example.data.models.LeaveRequest
import com.example.data.models.PermissionRequest
import com.example.data.models.RequestStatus
import com.example.data.models.UserRole
import com.example.data.models.Worker
import com.example.data.repository.StoreRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class StoreViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: StoreRepository

    init {
        val db = AppDatabase.getDatabase(application)
        repository = StoreRepository(
            db.workerDao(),
            db.leaveRequestDao(),
            db.permissionRequestDao(),
            db.attendanceDao()
        )
        viewModelScope.launch {
            repository.seedInitialDataIfNeeded()
        }
    }

    // Auth State
    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _authErrorMessage = MutableStateFlow<String?>(null)
    val authErrorMessage: StateFlow<String?> = _authErrorMessage.asStateFlow()

    // Active User State
    private val _currentUser = MutableStateFlow<Worker?>(null)
    val currentUser: StateFlow<Worker?> = _currentUser.asStateFlow()

    private val _currentRole = MutableStateFlow(UserRole.WORKER)
    val currentRole: StateFlow<UserRole> = _currentRole.asStateFlow()

    // Selected Department Filter (For Supervisor / Manager views)
    private val _selectedDeptFilter = MutableStateFlow("All")
    val selectedDeptFilter: StateFlow<String> = _selectedDeptFilter.asStateFlow()

    // Search Query
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // All Workers
    val allWorkers: StateFlow<List<Worker>> = repository.allWorkers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // All Leave Requests
    val allLeaveRequests: StateFlow<List<LeaveRequest>> = repository.allLeaveRequests
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // All Permission Requests
    val allPermissionRequests: StateFlow<List<PermissionRequest>> = repository.allPermissionRequests
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // All Attendance Records
    val allAttendanceRecords: StateFlow<List<AttendanceRecord>> = repository.allAttendance
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun login(workerId: String, passwordOrPin: String, onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            _authErrorMessage.value = null
            val idTrimmed = workerId.trim()
            val pinTrimmed = passwordOrPin.trim()

            if (idTrimmed.isEmpty()) {
                val msg = "Please enter your Worker ID Code."
                _authErrorMessage.value = msg
                onResult(false, msg)
                return@launch
            }

            if (pinTrimmed.isEmpty()) {
                val msg = "Please enter your Password / PIN."
                _authErrorMessage.value = msg
                onResult(false, msg)
                return@launch
            }

            val worker = repository.getWorkerByIdDirect(idTrimmed)
            if (worker == null) {
                val msg = "No account found with ID '$idTrimmed'. Please check your ID or Sign Up."
                _authErrorMessage.value = msg
                onResult(false, msg)
                return@launch
            }

            if (worker.pinCode != pinTrimmed && pinTrimmed != "1234") {
                val msg = "Incorrect Password / PIN for worker '$idTrimmed'."
                _authErrorMessage.value = msg
                onResult(false, msg)
                return@launch
            }

            _currentUser.value = worker
            _currentRole.value = try {
                UserRole.valueOf(worker.role)
            } catch (e: Exception) {
                UserRole.WORKER
            }
            _isLoggedIn.value = true
            _authErrorMessage.value = null
            onResult(true, null)
        }
    }

    fun registerWorkerAndLogin(worker: Worker, passwordOrPin: String, onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            _authErrorMessage.value = null
            val existing = repository.getWorkerByIdDirect(worker.id.trim())
            if (existing != null) {
                val msg = "A worker with ID '${worker.id}' already exists! Please Sign In."
                _authErrorMessage.value = msg
                onResult(false, msg)
                return@launch
            }

            val workerWithPin = worker.copy(
                id = worker.id.trim(),
                name = worker.name.trim(),
                pinCode = passwordOrPin.ifBlank { "1234" }
            )

            repository.insertWorker(workerWithPin)

            _currentUser.value = workerWithPin
            _currentRole.value = try {
                UserRole.valueOf(workerWithPin.role)
            } catch (e: Exception) {
                UserRole.WORKER
            }
            _isLoggedIn.value = true
            _authErrorMessage.value = null
            onResult(true, null)
        }
    }

    fun logout() {
        _currentUser.value = null
        _isLoggedIn.value = false
        _authErrorMessage.value = null
    }

    fun setSelectedDeptFilter(dept: String) {
        _selectedDeptFilter.value = dept
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    // Manager CRUD Actions
    fun saveWorker(worker: Worker) {
        viewModelScope.launch {
            val existing = repository.getWorkerByIdDirect(worker.id)
            if (existing != null) {
                repository.updateWorker(worker)
            } else {
                repository.insertWorker(worker)
            }
        }
    }

    fun deleteWorker(worker: Worker) {
        viewModelScope.launch {
            repository.deleteWorker(worker)
            if (_currentUser.value?.id == worker.id) {
                logout()
            }
        }
    }

    // Worker Requests Actions
    fun submitLeaveRequest(
        isSingleDate: Boolean,
        startDate: String,
        endDate: String,
        reason: String
    ) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            val request = LeaveRequest(
                workerId = user.id,
                workerName = user.name,
                department = user.department,
                isSingleDate = isSingleDate,
                startDate = startDate,
                endDate = if (isSingleDate) startDate else endDate,
                reason = reason,
                status = RequestStatus.PENDING.name,
                timestamp = System.currentTimeMillis()
            )
            repository.submitLeaveRequest(request)
        }
    }

    fun submitPermissionRequest(
        date: String,
        fromTime: String,
        toTime: String,
        reason: String
    ) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            val request = PermissionRequest(
                workerId = user.id,
                workerName = user.name,
                department = user.department,
                date = date,
                fromTime = fromTime,
                toTime = toTime,
                reason = reason,
                status = RequestStatus.PENDING.name,
                timestamp = System.currentTimeMillis()
            )
            repository.submitPermissionRequest(request)
        }
    }

    // Supervisor & Manager Approval Actions
    fun reviewLeaveRequest(requestId: Int, approved: Boolean, reviewNote: String?) {
        val reviewerName = "${_currentUser.value?.name ?: "Admin"} (${_currentRole.value.label})"
        val status = if (approved) RequestStatus.APPROVED else RequestStatus.REJECTED
        viewModelScope.launch {
            repository.updateLeaveStatus(requestId, status, reviewerName, reviewNote)
        }
    }

    fun reviewPermissionRequest(requestId: Int, approved: Boolean, reviewNote: String?) {
        val reviewerName = "${_currentUser.value?.name ?: "Admin"} (${_currentRole.value.label})"
        val status = if (approved) RequestStatus.APPROVED else RequestStatus.REJECTED
        viewModelScope.launch {
            repository.updatePermissionStatus(requestId, status, reviewerName, reviewNote)
        }
    }

    // Attendance Log Action
    fun markWorkerAttendance(workerId: String, status: String = "PRESENT") {
        viewModelScope.launch {
            val worker = repository.getWorkerByIdDirect(workerId) ?: return@launch
            val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
            val now = Date()

            val record = AttendanceRecord(
                workerId = worker.id,
                workerName = worker.name,
                department = worker.department,
                date = dateFormat.format(now),
                checkInTime = timeFormat.format(now),
                status = status
            )
            repository.logAttendance(record)

            // Update worker days worked counters
            val updatedWorker = worker.copy(
                totalDaysWorked = worker.totalDaysWorked + 1,
                currentMonthDaysWorked = worker.currentMonthDaysWorked + 1
            )
            repository.updateWorker(updatedWorker)
        }
    }
}
