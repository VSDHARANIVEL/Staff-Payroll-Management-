package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.HowToReg
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.models.UserRole
import com.example.data.models.Worker
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(
    onLogin: (workerId: String, passwordOrPin: String) -> Unit,
    onSignUp: (worker: Worker, passwordOrPin: String) -> Unit,
    errorMessage: String?,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(0) } // 0: Sign In, 1: Sign Up

    // Sign In state
    var signInId by remember { mutableStateOf("") }
    var signInPassword by remember { mutableStateOf("") }
    var showSignInPassword by remember { mutableStateOf(false) }

    // Sign Up state
    var signUpName by remember { mutableStateOf("") }
    var signUpId by remember { mutableStateOf("WRK${(100..999).random()}") }
    var signUpRole by remember { mutableStateOf(UserRole.WORKER.name) }
    var signUpDept by remember { mutableStateOf("Apparel & Fashion") }
    var signUpSalary by remember { mutableStateOf("32000") }
    var signUpPassword by remember { mutableStateOf("") }
    var signUpConfirmPassword by remember { mutableStateOf("") }
    var showSignUpPassword by remember { mutableStateOf(false) }
    var signUpProofType by remember { mutableStateOf("Aadhaar / National ID Card") }
    var signUpProofDocNo by remember { mutableStateOf("") }
    var signUpAddress by remember { mutableStateOf("") }
    var signUpPhone by remember { mutableStateOf("+1 (555) 012-3456") }

    var expandedRole by remember { mutableStateOf(false) }
    var expandedDept by remember { mutableStateOf(false) }
    var expandedProofType by remember { mutableStateOf(false) }

    var localValidationError by remember { mutableStateOf<String?>(null) }

    val roles = listOf(UserRole.WORKER.name, UserRole.SUPERVISOR.name, UserRole.MANAGER.name)
    val departments = listOf("Apparel & Fashion", "Electronics & Appliances", "Grocery & Bakery", "Home & Living", "Customer Service", "Store Management")
    val proofTypes = listOf("Aadhaar / National ID Card", "Passport", "Utility Bill", "Driving License", "Voter ID Card")

    Box(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Header Hero Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_banner_1785748841942),
                    contentDescription = "Store Banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.55f))
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Storefront,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Store Staff & Operations Portal",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Authentication & Access Management",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }

            // Authentication Tabs
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                TabRow(selectedTabIndex = selectedTab) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = {
                            selectedTab = 0
                            localValidationError = null
                        },
                        text = { Text("Sign In", fontWeight = FontWeight.Bold) },
                        icon = { Icon(Icons.Default.Login, contentDescription = null) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = {
                            selectedTab = 1
                            localValidationError = null
                        },
                        text = { Text("Sign Up (New)", fontWeight = FontWeight.Bold) },
                        icon = { Icon(Icons.Default.PersonAdd, contentDescription = null) }
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val activeError = localValidationError ?: errorMessage
                if (!activeError.isNullOrBlank()) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(14.dp)
                        ) {
                            Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = activeError,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }

                if (selectedTab == 0) {
                    // SIGN IN FORM
                    ElevatedCard(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                text = "Sign In to Your Account",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )

                            OutlinedTextField(
                                value = signInId,
                                onValueChange = { signInId = it },
                                label = { Text("Worker ID Code (e.g. WRK101)") },
                                leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = signInPassword,
                                onValueChange = { signInPassword = it },
                                label = { Text("Password / PIN") },
                                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                                trailingIcon = {
                                    IconButton(onClick = { showSignInPassword = !showSignInPassword }) {
                                        Icon(
                                            imageVector = if (showSignInPassword) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                            contentDescription = null
                                        )
                                    }
                                },
                                visualTransformation = if (showSignInPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Button(
                                onClick = {
                                    localValidationError = null
                                    if (signInId.isBlank()) {
                                        localValidationError = "Please enter your Worker ID Code."
                                    } else if (signInPassword.isBlank()) {
                                        localValidationError = "Please enter your Password / PIN."
                                    } else {
                                        onLogin(signInId.trim(), signInPassword.trim())
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                            ) {
                                Icon(Icons.Default.Login, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Sign In", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Quick Demo Credentials Card
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Quick Demo Credentials (Default Password/PIN: 1234)",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilterChip(
                                    selected = signInId == "MGR301",
                                    onClick = {
                                        signInId = "MGR301"
                                        signInPassword = "1234"
                                    },
                                    label = { Text("Manager (MGR301)") },
                                    modifier = Modifier.weight(1f)
                                )
                                FilterChip(
                                    selected = signInId == "SUP201",
                                    onClick = {
                                        signInId = "SUP201"
                                        signInPassword = "1234"
                                    },
                                    label = { Text("Supervisor (SUP201)") },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilterChip(
                                    selected = signInId == "WRK101",
                                    onClick = {
                                        signInId = "WRK101"
                                        signInPassword = "1234"
                                    },
                                    label = { Text("Worker (WRK101)") },
                                    modifier = Modifier.weight(1f)
                                )
                                FilterChip(
                                    selected = signInId == "WRK102",
                                    onClick = {
                                        signInId = "WRK102"
                                        signInPassword = "1234"
                                    },
                                    label = { Text("Worker (WRK102)") },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                } else {
                    // SIGN UP FORM
                    ElevatedCard(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "First Time Registration (Sign Up)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )

                            OutlinedTextField(
                                value = signUpName,
                                onValueChange = { signUpName = it },
                                label = { Text("Full Name *") },
                                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = signUpId,
                                onValueChange = { signUpId = it },
                                label = { Text("Worker ID Code *") },
                                leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            // Role Selection Dropdown
                            ExposedDropdownMenuBox(
                                expanded = expandedRole,
                                onExpandedChange = { expandedRole = !expandedRole }
                            ) {
                                OutlinedTextField(
                                    value = signUpRole,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Account Role *") },
                                    leadingIcon = { Icon(Icons.Default.Key, contentDescription = null) },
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
                                                signUpRole = r
                                                expandedRole = false
                                            }
                                        )
                                    }
                                }
                            }

                            // Department Selection Dropdown
                            ExposedDropdownMenuBox(
                                expanded = expandedDept,
                                onExpandedChange = { expandedDept = !expandedDept }
                            ) {
                                OutlinedTextField(
                                    value = signUpDept,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Store Department *") },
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
                                                signUpDept = d
                                                expandedDept = false
                                            }
                                        )
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = signUpSalary,
                                onValueChange = { signUpSalary = it },
                                label = { Text("Monthly Salary ($)") },
                                leadingIcon = { Icon(Icons.Default.CurrencyExchange, contentDescription = null) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = signUpPassword,
                                onValueChange = { signUpPassword = it },
                                label = { Text("Create Password / PIN *") },
                                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                                trailingIcon = {
                                    IconButton(onClick = { showSignUpPassword = !showSignUpPassword }) {
                                        Icon(
                                            imageVector = if (showSignUpPassword) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                            contentDescription = null
                                        )
                                    }
                                },
                                visualTransformation = if (showSignUpPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = signUpConfirmPassword,
                                onValueChange = { signUpConfirmPassword = it },
                                label = { Text("Confirm Password / PIN *") },
                                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                                visualTransformation = if (showSignUpPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            // Address Proof Dropdown
                            ExposedDropdownMenuBox(
                                expanded = expandedProofType,
                                onExpandedChange = { expandedProofType = !expandedProofType }
                            ) {
                                OutlinedTextField(
                                    value = signUpProofType,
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
                                                signUpProofType = pt
                                                expandedProofType = false
                                            }
                                        )
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = signUpProofDocNo,
                                onValueChange = { signUpProofDocNo = it },
                                label = { Text("Document ID / Serial No.") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = signUpAddress,
                                onValueChange = { signUpAddress = it },
                                label = { Text("Full Residential Address") },
                                leadingIcon = { Icon(Icons.Default.Home, contentDescription = null) },
                                minLines = 2,
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = signUpPhone,
                                onValueChange = { signUpPhone = it },
                                label = { Text("Phone Number") },
                                leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Button(
                                onClick = {
                                    localValidationError = null
                                    when {
                                        signUpName.isBlank() -> localValidationError = "Please enter your Full Name."
                                        signUpId.isBlank() -> localValidationError = "Please specify a Worker ID Code."
                                        signUpPassword.isBlank() -> localValidationError = "Please create a Password / PIN."
                                        signUpPassword != signUpConfirmPassword -> localValidationError = "Passwords do not match."
                                        else -> {
                                            val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                                            val newWorker = Worker(
                                                id = signUpId.trim(),
                                                name = signUpName.trim(),
                                                role = signUpRole,
                                                department = signUpDept,
                                                salary = signUpSalary.toDoubleOrNull() ?: 32000.0,
                                                totalDaysWorked = 0,
                                                currentMonthDaysWorked = 0,
                                                addressProofType = signUpProofType,
                                                addressProofDocNo = signUpProofDocNo.ifBlank { "NID-1002-3841" },
                                                addressDetails = signUpAddress.ifBlank { "Store Residence Quarters" },
                                                phone = signUpPhone,
                                                joiningDate = dateFormat.format(Date()),
                                                pinCode = signUpPassword.trim()
                                            )
                                            onSignUp(newWorker, signUpPassword.trim())
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                            ) {
                                Icon(Icons.Default.HowToReg, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Complete Registration & Sign In", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
