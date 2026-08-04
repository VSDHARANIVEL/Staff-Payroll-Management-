package com.example.data.repository

import com.example.data.dao.AttendanceDao
import com.example.data.dao.LeaveRequestDao
import com.example.data.dao.PermissionRequestDao
import com.example.data.dao.WorkerDao
import com.example.data.models.AttendanceRecord
import com.example.data.models.LeaveRequest
import com.example.data.models.PermissionRequest
import com.example.data.models.RequestStatus
import com.example.data.models.UserRole
import com.example.data.models.Worker
import kotlinx.coroutines.flow.Flow

class StoreRepository(
    private val workerDao: WorkerDao,
    private val leaveRequestDao: LeaveRequestDao,
    private val permissionRequestDao: PermissionRequestDao,
    private val attendanceDao: AttendanceDao
) {
    // Workers
    val allWorkers: Flow<List<Worker>> = workerDao.getAllWorkers()

    fun getWorkerById(id: String): Flow<Worker?> = workerDao.getWorkerById(id)

    suspend fun getWorkerByIdDirect(id: String): Worker? = workerDao.getWorkerByIdDirect(id)

    fun getWorkersByDept(department: String): Flow<List<Worker>> =
        workerDao.getWorkersByDepartment(department)

    suspend fun insertWorker(worker: Worker) = workerDao.insertWorker(worker)

    suspend fun updateWorker(worker: Worker) = workerDao.updateWorker(worker)

    suspend fun deleteWorker(worker: Worker) = workerDao.deleteWorker(worker)

    // Leave Requests
    val allLeaveRequests: Flow<List<LeaveRequest>> = leaveRequestDao.getAllLeaveRequests()

    fun getLeaveRequestsForWorker(workerId: String): Flow<List<LeaveRequest>> =
        leaveRequestDao.getLeaveRequestsForWorker(workerId)

    fun getLeaveRequestsForDept(dept: String): Flow<List<LeaveRequest>> =
        leaveRequestDao.getLeaveRequestsForDept(dept)

    suspend fun submitLeaveRequest(request: LeaveRequest) =
        leaveRequestDao.insertLeaveRequest(request)

    suspend fun updateLeaveStatus(id: Int, status: RequestStatus, reviewer: String, note: String?) =
        leaveRequestDao.updateStatus(id, status.name, reviewer, note)

    // Permission Requests
    val allPermissionRequests: Flow<List<PermissionRequest>> =
        permissionRequestDao.getAllPermissionRequests()

    fun getPermissionRequestsForWorker(workerId: String): Flow<List<PermissionRequest>> =
        permissionRequestDao.getPermissionRequestsForWorker(workerId)

    fun getPermissionRequestsForDept(dept: String): Flow<List<PermissionRequest>> =
        permissionRequestDao.getPermissionRequestsForDept(dept)

    suspend fun submitPermissionRequest(request: PermissionRequest) =
        permissionRequestDao.insertPermissionRequest(request)

    suspend fun updatePermissionStatus(
        id: Int,
        status: RequestStatus,
        reviewer: String,
        note: String?
    ) = permissionRequestDao.updateStatus(id, status.name, reviewer, note)

    // Attendance
    val allAttendance: Flow<List<AttendanceRecord>> = attendanceDao.getAllAttendance()

    fun getAttendanceForWorker(workerId: String): Flow<List<AttendanceRecord>> =
        attendanceDao.getAttendanceForWorker(workerId)

    fun getAttendanceForDept(dept: String): Flow<List<AttendanceRecord>> =
        attendanceDao.getAttendanceForDept(dept)

    suspend fun logAttendance(record: AttendanceRecord) =
        attendanceDao.insertAttendance(record)

    // Initial Data Seeding
    suspend fun seedInitialDataIfNeeded() {
        if (workerDao.getWorkerCount() == 0) {
            val sampleWorkers = listOf(
                Worker(
                    id = "MGR301",
                    name = "Robert Sterling",
                    role = UserRole.MANAGER.name,
                    department = "Store Management",
                    salary = 85000.0,
                    totalDaysWorked = 620,
                    currentMonthDaysWorked = 22,
                    addressProofType = "Passport",
                    addressProofDocNo = "PST-8890214",
                    addressDetails = "742 Evergreen Terrace, Plaza Heights, Suite 500",
                    phone = "+1 (555) 019-2831",
                    joiningDate = "2021-03-15",
                    pinCode = "1234"
                ),
                Worker(
                    id = "SUP201",
                    name = "Sarah Jenkins",
                    role = UserRole.SUPERVISOR.name,
                    department = "Apparel & Fashion",
                    salary = 52000.0,
                    totalDaysWorked = 410,
                    currentMonthDaysWorked = 20,
                    addressProofType = "Aadhaar / National ID Card",
                    addressProofDocNo = "NID-9921-4412",
                    addressDetails = "128 Oak Avenue, Department District, Apt 3B",
                    phone = "+1 (555) 014-9921",
                    joiningDate = "2022-06-01",
                    pinCode = "1234"
                ),
                Worker(
                    id = "SUP202",
                    name = "David Vance",
                    role = UserRole.SUPERVISOR.name,
                    department = "Electronics & Appliances",
                    salary = 54000.0,
                    totalDaysWorked = 380,
                    currentMonthDaysWorked = 21,
                    addressProofType = "Driving License",
                    addressProofDocNo = "DL-6612-901",
                    addressDetails = "404 Tech Lane, Cyber Park, Metro City",
                    phone = "+1 (555) 017-3312",
                    joiningDate = "2022-09-10",
                    pinCode = "1234"
                ),
                Worker(
                    id = "WRK101",
                    name = "Alex Rivera",
                    role = UserRole.WORKER.name,
                    department = "Apparel & Fashion",
                    salary = 32000.0,
                    totalDaysWorked = 215,
                    currentMonthDaysWorked = 18,
                    addressProofType = "Utility Bill",
                    addressProofDocNo = "UB-2024-9912",
                    addressDetails = "55 Meadow Street, Retail Row, Flat 12",
                    phone = "+1 (555) 012-7741",
                    joiningDate = "2023-02-14",
                    pinCode = "1234"
                ),
                Worker(
                    id = "WRK102",
                    name = "Maria Chen",
                    role = UserRole.WORKER.name,
                    department = "Apparel & Fashion",
                    salary = 33500.0,
                    totalDaysWorked = 290,
                    currentMonthDaysWorked = 19,
                    addressProofType = "Aadhaar / National ID Card",
                    addressProofDocNo = "NID-1102-8831",
                    addressDetails = "89 Silk Road, Fashion Arcade, Block B",
                    phone = "+1 (555) 018-4422",
                    joiningDate = "2022-11-20",
                    pinCode = "1234"
                ),
                Worker(
                    id = "WRK103",
                    name = "James Wilson",
                    role = UserRole.WORKER.name,
                    department = "Electronics & Appliances",
                    salary = 34000.0,
                    totalDaysWorked = 180,
                    currentMonthDaysWorked = 17,
                    addressProofType = "Passport",
                    addressProofDocNo = "PST-1192834",
                    addressDetails = "310 Circuit Way, Innovation Hub, House 7",
                    phone = "+1 (555) 013-6619",
                    joiningDate = "2023-07-05",
                    pinCode = "1234"
                ),
                Worker(
                    id = "WRK104",
                    name = "Priya Sharma",
                    role = UserRole.WORKER.name,
                    department = "Grocery & Bakery",
                    salary = 31000.0,
                    totalDaysWorked = 150,
                    currentMonthDaysWorked = 18,
                    addressProofType = "Aadhaar / National ID Card",
                    addressProofDocNo = "NID-5541-0021",
                    addressDetails = "12 Green Valley Street, Fresh Market Zone",
                    phone = "+1 (555) 011-8833",
                    joiningDate = "2023-09-01",
                    pinCode = "1234"
                )
            )
            workerDao.insertWorkers(sampleWorkers)

            // Seed Sample Leave Requests
            val sampleLeaves = listOf(
                LeaveRequest(
                    workerId = "WRK101",
                    workerName = "Alex Rivera",
                    department = "Apparel & Fashion",
                    isSingleDate = false,
                    startDate = "2026-08-10",
                    endDate = "2026-08-12",
                    reason = "Family wedding event in hometown",
                    status = RequestStatus.PENDING.name,
                    timestamp = System.currentTimeMillis() - 86400000L
                ),
                LeaveRequest(
                    workerId = "WRK102",
                    workerName = "Maria Chen",
                    department = "Apparel & Fashion",
                    isSingleDate = true,
                    startDate = "2026-08-05",
                    endDate = "2026-08-05",
                    reason = "Medical checkup appointment",
                    status = RequestStatus.APPROVED.name,
                    reviewedBy = "Sarah Jenkins (Supervisor)",
                    reviewNote = "Approved. Ensure coverage for shift.",
                    timestamp = System.currentTimeMillis() - 172800000L
                )
            )
            sampleLeaves.forEach { leaveRequestDao.insertLeaveRequest(it) }

            // Seed Sample Permission Requests
            val samplePermissions = listOf(
                PermissionRequest(
                    workerId = "WRK101",
                    workerName = "Alex Rivera",
                    department = "Apparel & Fashion",
                    date = "2026-08-06",
                    fromTime = "10:00 AM",
                    toTime = "12:00 PM",
                    reason = "Government ID renewal office visit",
                    status = RequestStatus.PENDING.name,
                    timestamp = System.currentTimeMillis() - 43200000L
                ),
                PermissionRequest(
                    workerId = "WRK103",
                    workerName = "James Wilson",
                    department = "Electronics & Appliances",
                    date = "2026-08-04",
                    fromTime = "02:30 PM",
                    toTime = "04:30 PM",
                    reason = "Bank loan paperwork submission",
                    status = RequestStatus.APPROVED.name,
                    reviewedBy = "David Vance (Supervisor)",
                    reviewNote = "Approved for 2 hours.",
                    timestamp = System.currentTimeMillis() - 259200000L
                )
            )
            samplePermissions.forEach { permissionRequestDao.insertPermissionRequest(it) }

            // Seed Attendance Records
            val sampleAttendance = listOf(
                AttendanceRecord(
                    workerId = "WRK101",
                    workerName = "Alex Rivera",
                    department = "Apparel & Fashion",
                    date = "2026-08-02",
                    checkInTime = "08:55 AM",
                    checkOutTime = "05:05 PM",
                    status = "PRESENT"
                ),
                AttendanceRecord(
                    workerId = "WRK102",
                    workerName = "Maria Chen",
                    department = "Apparel & Fashion",
                    date = "2026-08-02",
                    checkInTime = "09:02 AM",
                    checkOutTime = "05:00 PM",
                    status = "PRESENT"
                ),
                AttendanceRecord(
                    workerId = "WRK103",
                    workerName = "James Wilson",
                    department = "Electronics & Appliances",
                    date = "2026-08-02",
                    checkInTime = "09:15 AM",
                    checkOutTime = "05:10 PM",
                    status = "PRESENT"
                )
            )
            attendanceDao.insertAttendanceList(sampleAttendance)
        }
    }
}
