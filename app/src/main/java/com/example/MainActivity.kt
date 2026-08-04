package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.models.UserRole
import com.example.data.models.Worker
import com.example.ui.StoreViewModel
import com.example.ui.components.StoreHeaderBar
import com.example.ui.components.WorkerAddEditDialog
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ManagerScreen
import com.example.ui.screens.SupervisorScreen
import com.example.ui.screens.WorkerProfileScreen
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: StoreViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                StoreStaffApp(viewModel = viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoreStaffApp(viewModel: StoreViewModel) {
    val isLoggedIn by viewModel.isLoggedIn.collectAsStateWithLifecycle()
    val authErrorMessage by viewModel.authErrorMessage.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val currentRole by viewModel.currentRole.collectAsStateWithLifecycle()
    val allWorkers by viewModel.allWorkers.collectAsStateWithLifecycle()
    val leaveRequests by viewModel.allLeaveRequests.collectAsStateWithLifecycle()
    val permissionRequests by viewModel.allPermissionRequests.collectAsStateWithLifecycle()
    val attendanceRecords by viewModel.allAttendanceRecords.collectAsStateWithLifecycle()
    val selectedDeptFilter by viewModel.selectedDeptFilter.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()

    var showWorkerDialog by remember { mutableStateOf(false) }
    var workerToEdit by remember { mutableStateOf<Worker?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    if (!isLoggedIn || currentUser == null) {
        AuthScreen(
            onLogin = { id, pin ->
                viewModel.login(id, pin) { success, err ->
                    if (success) {
                        scope.launch { snackbarHostState.showSnackbar("Welcome back!") }
                    }
                }
            },
            onSignUp = { worker, pin ->
                viewModel.registerWorkerAndLogin(worker, pin) { success, err ->
                    if (success) {
                        scope.launch { snackbarHostState.showSnackbar("Registration successful! Welcome to Grand Market Store.") }
                    }
                }
            },
            errorMessage = authErrorMessage
        )
    } else {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                StoreHeaderBar(
                    currentUser = currentUser,
                    currentRole = currentRole,
                    onLogout = {
                        viewModel.logout()
                        scope.launch { snackbarHostState.showSnackbar("Logged out successfully") }
                    }
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (currentRole) {
                    UserRole.WORKER -> {
                        WorkerProfileScreen(
                            worker = currentUser,
                            leaveRequests = leaveRequests,
                            permissionRequests = permissionRequests,
                            onSubmitLeave = { isSingleDate, startDate, endDate, reason ->
                                viewModel.submitLeaveRequest(isSingleDate, startDate, endDate, reason)
                                scope.launch { snackbarHostState.showSnackbar("Leave request submitted successfully!") }
                            },
                            onSubmitPermission = { date, fromTime, toTime, reason ->
                                viewModel.submitPermissionRequest(date, fromTime, toTime, reason)
                                scope.launch { snackbarHostState.showSnackbar("Permission request submitted successfully!") }
                            }
                        )
                    }

                    UserRole.SUPERVISOR -> {
                        SupervisorScreen(
                            supervisorWorker = currentUser,
                            allWorkers = allWorkers,
                            leaveRequests = leaveRequests,
                            permissionRequests = permissionRequests,
                            attendanceRecords = attendanceRecords,
                            selectedDeptFilter = selectedDeptFilter,
                            onSelectDeptFilter = { dept -> viewModel.setSelectedDeptFilter(dept) },
                            onReviewLeave = { id, approved, note ->
                                viewModel.reviewLeaveRequest(id, approved, note)
                                scope.launch {
                                    val statusStr = if (approved) "Approved" else "Rejected"
                                    snackbarHostState.showSnackbar("Leave request $statusStr")
                                }
                            },
                            onReviewPermission = { id, approved, note ->
                                viewModel.reviewPermissionRequest(id, approved, note)
                                scope.launch {
                                    val statusStr = if (approved) "Approved" else "Rejected"
                                    snackbarHostState.showSnackbar("Permission request $statusStr")
                                }
                            },
                            onMarkAttendance = { workerId ->
                                viewModel.markWorkerAttendance(workerId)
                                scope.launch { snackbarHostState.showSnackbar("Logged shift attendance (+1 Day Worked)") }
                            }
                        )
                    }

                    UserRole.MANAGER -> {
                        ManagerScreen(
                            managerWorker = currentUser,
                            allWorkers = allWorkers,
                            leaveRequests = leaveRequests,
                            permissionRequests = permissionRequests,
                            attendanceRecords = attendanceRecords,
                            selectedDeptFilter = selectedDeptFilter,
                            searchQuery = searchQuery,
                            onSelectDeptFilter = { dept -> viewModel.setSelectedDeptFilter(dept) },
                            onSetSearchQuery = { q -> viewModel.setSearchQuery(q) },
                            onAddWorkerClick = {
                                workerToEdit = null
                                showWorkerDialog = true
                            },
                            onEditWorkerClick = { worker ->
                                workerToEdit = worker
                                showWorkerDialog = true
                            },
                            onDeleteWorkerClick = { worker ->
                                viewModel.deleteWorker(worker)
                                scope.launch { snackbarHostState.showSnackbar("Deleted worker ${worker.name}") }
                            },
                            onReviewLeave = { id, approved, note ->
                                viewModel.reviewLeaveRequest(id, approved, note)
                                scope.launch {
                                    val statusStr = if (approved) "Approved" else "Rejected"
                                    snackbarHostState.showSnackbar("Leave request $statusStr")
                                }
                            },
                            onReviewPermission = { id, approved, note ->
                                viewModel.reviewPermissionRequest(id, approved, note)
                                scope.launch {
                                    val statusStr = if (approved) "Approved" else "Rejected"
                                    snackbarHostState.showSnackbar("Permission request $statusStr")
                                }
                            },
                            onMarkAttendance = { workerId ->
                                viewModel.markWorkerAttendance(workerId)
                                scope.launch { snackbarHostState.showSnackbar("Logged shift attendance (+1 Day Worked)") }
                            }
                        )
                    }
                }

                // Dialog for Manager to Add/Edit Worker
                if (showWorkerDialog) {
                    WorkerAddEditDialog(
                        workerToEdit = workerToEdit,
                        onDismiss = { showWorkerDialog = false },
                        onSave = { updatedWorker ->
                            viewModel.saveWorker(updatedWorker)
                            showWorkerDialog = false
                            scope.launch { snackbarHostState.showSnackbar("Saved worker ${updatedWorker.name}") }
                        }
                    )
                }
            }
        }
    }
}
