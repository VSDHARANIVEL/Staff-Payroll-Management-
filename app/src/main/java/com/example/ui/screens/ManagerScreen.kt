package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HowToReg
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SupervisorAccount
import androidx.compose.material.icons.filled.WorkHistory
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.models.AttendanceRecord
import com.example.data.models.LeaveRequest
import com.example.data.models.PermissionRequest
import com.example.data.models.RequestStatus
import com.example.data.models.Worker
import com.example.ui.components.RoleBadge
import com.example.ui.theme.ManagerBadge
import java.text.NumberFormat
import java.util.Locale

@Composable
fun ManagerScreen(
    managerWorker: Worker?,
    allWorkers: List<Worker>,
    leaveRequests: List<LeaveRequest>,
    permissionRequests: List<PermissionRequest>,
    attendanceRecords: List<AttendanceRecord>,
    selectedDeptFilter: String,
    searchQuery: String,
    onSelectDeptFilter: (String) -> Unit,
    onSetSearchQuery: (String) -> Unit,
    onAddWorkerClick: () -> Unit,
    onEditWorkerClick: (Worker) -> Unit,
    onDeleteWorkerClick: (Worker) -> Unit,
    onReviewLeave: (id: Int, approved: Boolean, note: String?) -> Unit,
    onReviewPermission: (id: Int, approved: Boolean, note: String?) -> Unit,
    onMarkAttendance: (workerId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(0) } // 0: Overview & Stats, 1: Workers Directory (CRUD), 2: Master Approvals, 3: Attendance Logs

    val departments = listOf("All", "Apparel & Fashion", "Electronics & Appliances", "Grocery & Bakery", "Home & Living")

    val filteredWorkers = allWorkers.filter { worker ->
        val matchesDept = selectedDeptFilter == "All" || worker.department == selectedDeptFilter
        val matchesSearch = searchQuery.isBlank() ||
                worker.name.contains(searchQuery, ignoreCase = true) ||
                worker.id.contains(searchQuery, ignoreCase = true) ||
                worker.department.contains(searchQuery, ignoreCase = true)
        matchesDept && matchesSearch
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Overview") },
                    icon = { Icon(Icons.Default.Security, contentDescription = null) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Workers (${filteredWorkers.size})") },
                    icon = { Icon(Icons.Default.ManageAccounts, contentDescription = null) }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = {
                        val pendingCount = leaveRequests.count { it.status == RequestStatus.PENDING.name } +
                                permissionRequests.count { it.status == RequestStatus.PENDING.name }
                        Text("Approvals ($pendingCount)")
                    },
                    icon = { Icon(Icons.Default.SupervisorAccount, contentDescription = null) }
                )
                Tab(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    text = { Text("Attendance") },
                    icon = { Icon(Icons.Default.HowToReg, contentDescription = null) }
                )
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                when (selectedTab) {
                    0 -> {
                        item { StoreHeroBannerCard() }
                        item { ManagerControlOverview(allWorkers = allWorkers, leaveRequests = leaveRequests, permissionRequests = permissionRequests) }
                    }
                    1 -> {
                        item {
                            // Search and Department Filter Bar
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = searchQuery,
                                    onValueChange = onSetSearchQuery,
                                    placeholder = { Text("Search worker by Name, ID, or Dept...") },
                                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                    modifier = Modifier.fillMaxWidth()
                                )

                                ScrollableTabRow(
                                    selectedTabIndex = departments.indexOf(selectedDeptFilter).coerceAtLeast(0),
                                    edgePadding = 0.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    departments.forEach { dept ->
                                        Tab(
                                            selected = dept == selectedDeptFilter,
                                            onClick = { onSelectDeptFilter(dept) },
                                            text = { Text(dept, fontWeight = if (dept == selectedDeptFilter) FontWeight.Bold else FontWeight.Normal) }
                                        )
                                    }
                                }
                            }
                        }

                        items(filteredWorkers) { worker ->
                            ManagerWorkerControlCard(
                                worker = worker,
                                onEdit = { onEditWorkerClick(worker) },
                                onDelete = { onDeleteWorkerClick(worker) },
                                onMarkAttendance = { onMarkAttendance(worker.id) }
                            )
                        }
                    }
                    2 -> {
                        item {
                            Text(
                                text = "Master Permission Approvals Control",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = ManagerBadge
                            )
                        }
                        val pendingPermissions = permissionRequests.filter { it.status == RequestStatus.PENDING.name }
                        if (pendingPermissions.isEmpty()) {
                            item { EmptyPendingCard("No pending permission requests") }
                        } else {
                            items(pendingPermissions) { perm ->
                                SupervisorPermissionReviewCard(permission = perm, onReview = onReviewPermission)
                            }
                        }

                        item {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Master Leave Applications Control",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = ManagerBadge
                            )
                        }
                        val pendingLeaves = leaveRequests.filter { it.status == RequestStatus.PENDING.name }
                        if (pendingLeaves.isEmpty()) {
                            item { EmptyPendingCard("No pending leave applications") }
                        } else {
                            items(pendingLeaves) { leave ->
                                SupervisorLeaveReviewCard(leave = leave, onReview = onReviewLeave)
                            }
                        }
                    }
                    3 -> {
                        item {
                            Text(
                                text = "Store Master Attendance Logs",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        items(attendanceRecords) { log ->
                            AttendanceRecordCard(record = log)
                        }
                    }
                }
            }
        }

        // FAB to Add New Worker in Manager mode
        if (selectedTab == 1) {
            FloatingActionButton(
                onClick = onAddWorkerClick,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(24.dp)
            ) {
                Row(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Icon(Icons.Default.PersonAdd, contentDescription = "Add Worker")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Add Worker", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun StoreHeroBannerCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(140.dp)) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_banner_1785748841942),
                contentDescription = "Store Banner",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f))
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
            ) {
                Text(
                    text = "Store Master Control Panel",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Full access to worker details, salaries, address proofs & leave approvals",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
        }
    }
}

@Composable
fun ManagerControlOverview(
    allWorkers: List<Worker>,
    leaveRequests: List<LeaveRequest>,
    permissionRequests: List<PermissionRequest>
) {
    val totalWorkers = allWorkers.size
    val totalSalary = allWorkers.sumOf { it.salary }
    val totalDaysWorkedAll = allWorkers.sumOf { it.totalDaysWorked }
    val pendingApprovals = leaveRequests.count { it.status == RequestStatus.PENDING.name } +
            permissionRequests.count { it.status == RequestStatus.PENDING.name }

    val currencyFormatter = NumberFormat.getCurrencyInstance(Locale.US)

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Store Operations & Payroll Summary",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    title = "Total Staff",
                    value = "$totalWorkers Workers",
                    icon = Icons.Default.People,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Total Payroll",
                    value = currencyFormatter.format(totalSalary),
                    icon = Icons.Default.CurrencyExchange,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    title = "Days Worked (Store)",
                    value = "$totalDaysWorkedAll Days",
                    icon = Icons.Default.WorkHistory,
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Pending Approvals",
                    value = "$pendingApprovals Requests",
                    icon = Icons.Default.SupervisorAccount,
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun ManagerWorkerControlCard(
    worker: Worker,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onMarkAttendance: () -> Unit
) {
    val currencyFormatter = NumberFormat.getCurrencyInstance(Locale.US)

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(ManagerBadge),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = worker.name.take(1),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = worker.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "ID: ${worker.id} • ${worker.department}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit Worker", tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete Worker", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Divider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "Salary", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(text = currencyFormatter.format(worker.salary), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                }
                Column {
                    Text(text = "Total Worked", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(text = "${worker.totalDaysWorked} Days", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
                Column {
                    Text(text = "Current Month", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(text = "${worker.currentMonthDaysWorked} Days", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Address Proof (${worker.addressProofType}): ${worker.addressProofDocNo}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Address: ${worker.addressDetails}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = onMarkAttendance,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Icon(Icons.Default.HowToReg, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Log Shift Attendance (+1 Day Worked)")
            }
        }
    }
}
