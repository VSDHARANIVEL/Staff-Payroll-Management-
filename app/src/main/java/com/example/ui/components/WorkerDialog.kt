package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.WorkHistory
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.models.UserRole
import com.example.data.models.Worker
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkerAddEditDialog(
    workerToEdit: Worker?,
    onDismiss: () -> Unit,
    onSave: (Worker) -> Unit
) {
    val isEdit = workerToEdit != null
    val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    var id by remember { mutableStateOf(workerToEdit?.id ?: "WRK${(100..999).random()}") }
    var name by remember { mutableStateOf(workerToEdit?.name ?: "") }
    var role by remember { mutableStateOf(workerToEdit?.role ?: UserRole.WORKER.name) }
    var department by remember { mutableStateOf(workerToEdit?.department ?: "Apparel & Fashion") }
    var salaryStr by remember { mutableStateOf(workerToEdit?.salary?.toInt()?.toString() ?: "32000") }
    var totalDaysStr by remember { mutableStateOf(workerToEdit?.totalDaysWorked?.toString() ?: "0") }
    var monthDaysStr by remember { mutableStateOf(workerToEdit?.currentMonthDaysWorked?.toString() ?: "0") }
    var addressProofType by remember { mutableStateOf(workerToEdit?.addressProofType ?: "Aadhaar / National ID Card") }
    var addressProofDocNo by remember { mutableStateOf(workerToEdit?.addressProofDocNo ?: "") }
    var addressDetails by remember { mutableStateOf(workerToEdit?.addressDetails ?: "") }
    var phone by remember { mutableStateOf(workerToEdit?.phone ?: "+1 (555) 012-3456") }
    var joiningDate by remember { mutableStateOf(workerToEdit?.joiningDate ?: dateFormat.format(Date())) }

    var expandedRole by remember { mutableStateOf(false) }
    var expandedDept by remember { mutableStateOf(false) }
    var expandedProofType by remember { mutableStateOf(false) }

    val roles = listOf(UserRole.WORKER.name, UserRole.SUPERVISOR.name, UserRole.MANAGER.name)
    val departments = listOf("Apparel & Fashion", "Electronics & Appliances", "Grocery & Bakery", "Home & Living", "Customer Service", "Store Management")
    val proofTypes = listOf("Aadhaar / National ID Card", "Passport", "Utility Bill", "Driving License", "Voter ID Card")

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = if (isEdit) "Edit Store Worker Profile" else "Add New Store Worker",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Worker ID & Name
                OutlinedTextField(
                    value = id,
                    onValueChange = { id = it },
                    label = { Text("Worker ID Code") },
                    enabled = !isEdit,
                    leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full Name") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Role Selector
                ExposedDropdownMenuBox(
                    expanded = expandedRole,
                    onExpandedChange = { expandedRole = !expandedRole }
                ) {
                    OutlinedTextField(
                        value = role,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Access Role") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedRole) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedRole,
                        onDismissRequest = { expandedRole = false }
                    ) {
                        roles.forEach { r ->
                            DropdownMenuItem(
                                text = { Text(r) },
                                onClick = {
                                    role = r
                                    expandedRole = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Department Selector
                ExposedDropdownMenuBox(
                    expanded = expandedDept,
                    onExpandedChange = { expandedDept = !expandedDept }
                ) {
                    OutlinedTextField(
                        value = department,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Store Department") },
                        leadingIcon = { Icon(Icons.Default.Business, contentDescription = null) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDept) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedDept,
                        onDismissRequest = { expandedDept = false }
                    ) {
                        departments.forEach { d ->
                            DropdownMenuItem(
                                text = { Text(d) },
                                onClick = {
                                    department = d
                                    expandedDept = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = salaryStr,
                    onValueChange = { salaryStr = it },
                    label = { Text("Monthly Salary ($)") },
                    leadingIcon = { Icon(Icons.Default.CurrencyExchange, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = totalDaysStr,
                        onValueChange = { totalDaysStr = it },
                        label = { Text("Total Days Worked") },
                        leadingIcon = { Icon(Icons.Default.WorkHistory, contentDescription = null) },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = monthDaysStr,
                        onValueChange = { monthDaysStr = it },
                        label = { Text("Month Worked Days") },
                        leadingIcon = { Icon(Icons.Default.CalendarMonth, contentDescription = null) },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Address Proof Section
                ExposedDropdownMenuBox(
                    expanded = expandedProofType,
                    onExpandedChange = { expandedProofType = !expandedProofType }
                ) {
                    OutlinedTextField(
                        value = addressProofType,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Address Proof Document Type") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedProofType) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedProofType,
                        onDismissRequest = { expandedProofType = false }
                    ) {
                        proofTypes.forEach { pt ->
                            DropdownMenuItem(
                                text = { Text(pt) },
                                onClick = {
                                    addressProofType = pt
                                    expandedProofType = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = addressProofDocNo,
                    onValueChange = { addressProofDocNo = it },
                    label = { Text("Document ID / Serial No.") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = addressDetails,
                    onValueChange = { addressDetails = it },
                    label = { Text("Full Residential Address") },
                    leadingIcon = { Icon(Icons.Default.Home, contentDescription = null) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone Number") },
                    leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Button(
                        onClick = {
                            if (name.isNotBlank() && id.isNotBlank()) {
                                val newWorker = Worker(
                                    id = id.trim(),
                                    name = name.trim(),
                                    role = role,
                                    department = department,
                                    salary = salaryStr.toDoubleOrNull() ?: 30000.0,
                                    totalDaysWorked = totalDaysStr.toIntOrNull() ?: 0,
                                    currentMonthDaysWorked = monthDaysStr.toIntOrNull() ?: 0,
                                    addressProofType = addressProofType,
                                    addressProofDocNo = addressProofDocNo.ifBlank { "NID-1029-3811" },
                                    addressDetails = addressDetails.ifBlank { "12 Store Plaza, Main Market" },
                                    phone = phone,
                                    joiningDate = joiningDate
                                )
                                onSave(newWorker)
                            }
                        },
                        enabled = name.isNotBlank() && id.isNotBlank()
                    ) {
                        Text("Save Worker Profile")
                    }
                }
            }
        }
    }
}
