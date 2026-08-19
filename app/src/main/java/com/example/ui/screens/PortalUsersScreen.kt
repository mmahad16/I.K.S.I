package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PortalUserAccountEntity
import com.example.data.model.StudentEntity
import com.example.data.model.TeacherEntity
import com.example.ui.viewmodel.SchoolViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PortalUsersScreen(
    viewModel: SchoolViewModel,
    modifier: Modifier = Modifier
) {
    val accounts by viewModel.userAccounts.collectAsState()
    val students by viewModel.students.collectAsState()
    val teachers by viewModel.teachers.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedRoleFilter by remember { mutableStateOf("ALL") } // "ALL", "STUDENT", "TEACHER", "PRINCIPAL"
    
    var showCreateDialog by remember { mutableStateOf(false) }
    var editingAccountForPassword by remember { mutableStateOf<PortalUserAccountEntity?>(null) }
    var accountToDelete by remember { mutableStateOf<PortalUserAccountEntity?>(null) }
    var showBulkGenerateDialog by remember { mutableStateOf(false) }

    val filteredAccounts = remember(accounts, searchQuery, selectedRoleFilter) {
        accounts.filter { acc ->
            val matchesRole = when (selectedRoleFilter) {
                "ALL" -> true
                else -> acc.role.equals(selectedRoleFilter, ignoreCase = true)
            }
            val query = searchQuery.trim().lowercase()
            val matchesQuery = query.isEmpty() ||
                acc.displayName.lowercase().contains(query) ||
                acc.username.lowercase().contains(query) ||
                acc.rollOrEmpId.lowercase().contains(query) ||
                acc.phone.lowercase().contains(query) ||
                acc.gradeSection.lowercase().contains(query)

            matchesRole && matchesQuery
        }
    }

    val totalCount = accounts.size
    val activeCount = accounts.count { it.status == "ACTIVE" }
    val studentCount = accounts.count { it.role.equals("STUDENT", ignoreCase = true) }
    val teacherCount = accounts.count { it.role.equals("TEACHER", ignoreCase = true) }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showCreateDialog = true },
                icon = { Icon(Icons.Default.PersonAdd, contentDescription = null) },
                text = { Text("Create User ID") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header Info Banner
            item {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.AdminPanelSettings,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Principal Control Center",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "Manage logins, assign passwords & print credential slips for Teachers and Students.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }

            // Stats Metrics Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetricMiniCard(
                        title = "Total Users",
                        value = totalCount.toString(),
                        subtitle = "$activeCount Active",
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                    MetricMiniCard(
                        title = "Students",
                        value = studentCount.toString(),
                        subtitle = "Roll No Logins",
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                    MetricMiniCard(
                        title = "Faculty",
                        value = teacherCount.toString(),
                        subtitle = "Emp ID Logins",
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Quick Auto-Generate Bar
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "⚡ Quick Actions",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Auto-sync accounts with student/faculty roster",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(
                            onClick = { showBulkGenerateDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.AutoFixHigh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Auto-Generate", fontSize = 12.sp)
                        }
                    }
                }
            }

            // Search and Role Filter
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search by Name, Roll No, User ID, Phone...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
            }

            // Role Filter Chips
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedRoleFilter == "ALL",
                        onClick = { selectedRoleFilter = "ALL" },
                        label = { Text("All (${accounts.size})") }
                    )
                    FilterChip(
                        selected = selectedRoleFilter == "STUDENT",
                        onClick = { selectedRoleFilter = "STUDENT" },
                        label = { Text("Students ($studentCount)") },
                        leadingIcon = { Icon(Icons.Default.School, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                    FilterChip(
                        selected = selectedRoleFilter == "TEACHER",
                        onClick = { selectedRoleFilter = "TEACHER" },
                        label = { Text("Teachers ($teacherCount)") },
                        leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                    FilterChip(
                        selected = selectedRoleFilter == "PRINCIPAL",
                        onClick = { selectedRoleFilter = "PRINCIPAL" },
                        label = { Text("Admin") },
                        leadingIcon = { Icon(Icons.Default.Shield, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                }
            }

            // User Accounts List
            if (filteredAccounts.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Outlined.PersonOff,
                                contentDescription = null,
                                modifier = Modifier.size(54.dp),
                                tint = MaterialTheme.colorScheme.outline
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "No user credentials match your search",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                }
            } else {
                items(filteredAccounts, key = { it.id }) { account ->
                    UserAccountCard(
                        account = account,
                        onEditPassword = { editingAccountForPassword = account },
                        onToggleStatus = { viewModel.toggleUserStatus(account) },
                        onPrintSlip = { viewModel.printCredentialsSlip(account) },
                        onDelete = { accountToDelete = account }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }

    // Dialog: Create User Account
    if (showCreateDialog) {
        CreateUserAccountDialog(
            students = students,
            teachers = teachers,
            onDismiss = { showCreateDialog = false },
            onSave = { newAccount ->
                viewModel.saveUserAccount(newAccount)
                showCreateDialog = false
            }
        )
    }

    // Dialog: Edit / Reset Password
    editingAccountForPassword?.let { account ->
        EditPasswordDialog(
            account = account,
            onDismiss = { editingAccountForPassword = null },
            onSave = { newPass ->
                viewModel.updateUserPassword(account.id, newPass)
                editingAccountForPassword = null
            }
        )
    }

    // Dialog: Confirm Delete
    accountToDelete?.let { account ->
        AlertDialog(
            onDismissRequest = { accountToDelete = null },
            icon = { Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            title = { Text("Delete Login Credentials?") },
            text = { Text("Are you sure you want to delete portal access for ${account.displayName} (${account.username})? They will no longer be able to log in.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteUserAccount(account)
                        accountToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete Account")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { accountToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Dialog: Bulk Generate
    if (showBulkGenerateDialog) {
        BulkGenerateAccountsDialog(
            studentCount = students.size,
            teacherCount = teachers.size,
            onDismiss = { showBulkGenerateDialog = false },
            onGenerateStudents = { pass ->
                viewModel.bulkGenerateStudentAccounts(pass)
                showBulkGenerateDialog = false
            },
            onGenerateTeachers = { pass ->
                viewModel.bulkGenerateTeacherAccounts(pass)
                showBulkGenerateDialog = false
            }
        )
    }
}

@Composable
private fun MetricMiniCard(
    title: String,
    value: String,
    subtitle: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = containerColor),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp)
        ) {
            Text(title, style = MaterialTheme.typography.labelSmall, color = contentColor.copy(alpha = 0.8f))
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = contentColor)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, fontSize = 10.sp, color = contentColor.copy(alpha = 0.8f))
        }
    }
}

@Composable
private fun UserAccountCard(
    account: PortalUserAccountEntity,
    onEditPassword: () -> Unit,
    onToggleStatus: () -> Unit,
    onPrintSlip: () -> Unit,
    onDelete: () -> Unit
) {
    var showPassword by remember { mutableStateOf(false) }

    val roleColor = when (account.role.uppercase()) {
        "PRINCIPAL" -> MaterialTheme.colorScheme.primary
        "TEACHER" -> MaterialTheme.colorScheme.secondary
        else -> MaterialTheme.colorScheme.tertiary
    }

    val isSuspended = account.status.equals("SUSPENDED", ignoreCase = true)

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSuspended) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f) else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Role Avatar
                Surface(
                    shape = CircleShape,
                    color = roleColor.copy(alpha = 0.15f),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, roleColor),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = when (account.role.uppercase()) {
                                "PRINCIPAL" -> Icons.Default.Shield
                                "TEACHER" -> Icons.Default.Badge
                                else -> Icons.Default.School
                            },
                            contentDescription = null,
                            tint = roleColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = account.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = if (isSuspended) Color(0xFFEF4444).copy(alpha = 0.15f) else Color(0xFF10B981).copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = if (isSuspended) "SUSPENDED" else "ACTIVE",
                                color = if (isSuspended) Color(0xFFDC2626) else Color(0xFF059669),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Text(
                        text = "${account.role} • ${account.gradeSection.ifEmpty { "General" }}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(10.dp))

            // Credentials Details Box
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Login User ID / Roll No:",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = account.username,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Assigned Password:",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (showPassword) account.password else "••••••••",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = FontFamily.Monospace
                            )
                            IconButton(
                                onClick = { showPassword = !showPassword },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Toggle password visibility",
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.outline
                                )
                            }
                        }
                    }

                    if (account.phone.isNotEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Registered Phone:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(account.phone, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Print / Share Credentials Slip
                OutlinedButton(
                    onClick = onPrintSlip,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Slip", fontSize = 12.sp)
                }

                Spacer(modifier = Modifier.width(6.dp))

                // Reset Password
                Button(
                    onClick = onEditPassword,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Default.Key, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Change Pass", fontSize = 12.sp)
                }

                Spacer(modifier = Modifier.width(6.dp))

                // Toggle Active / Suspend
                IconButton(
                    onClick = onToggleStatus,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = if (isSuspended) Icons.Default.CheckCircle else Icons.Default.Block,
                        contentDescription = if (isSuspended) "Activate" else "Suspend",
                        tint = if (isSuspended) Color(0xFF10B981) else Color(0xFFF59E0B),
                        modifier = Modifier.size(20.dp)
                    )
                }

                if (!account.role.equals("PRINCIPAL", ignoreCase = true)) {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            Icons.Default.DeleteOutline,
                            contentDescription = "Delete",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateUserAccountDialog(
    students: List<StudentEntity>,
    teachers: List<TeacherEntity>,
    onDismiss: () -> Unit,
    onSave: (PortalUserAccountEntity) -> Unit
) {
    var role by remember { mutableStateOf("STUDENT") }
    var selectedStudent by remember { mutableStateOf<StudentEntity?>(null) }
    var selectedTeacher by remember { mutableStateOf<TeacherEntity?>(null) }

    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("123456") }
    var displayName by remember { mutableStateOf("") }
    var gradeSection by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Create Portal User & Password",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Role Selector
                Text("Select Portal Role:", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = role == "STUDENT",
                        onClick = {
                            role = "STUDENT"
                            password = "student123"
                        },
                        label = { Text("Student") },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = role == "TEACHER",
                        onClick = {
                            role = "TEACHER"
                            password = "teacher123"
                        },
                        label = { Text("Teacher") },
                        modifier = Modifier.weight(1f)
                    )
                }

                // Quick Select from Roster
                if (role == "STUDENT" && students.isNotEmpty()) {
                    var expanded by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded }
                    ) {
                        OutlinedTextField(
                            value = selectedStudent?.let { "${it.name} (Roll #${it.rollNo})" } ?: "Select from Enrolled Students...",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Link Existing Student") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            students.forEach { std ->
                                DropdownMenuItem(
                                    text = { Text("${std.name} — Roll #${std.rollNo} (${std.classGrade}-${std.section})") },
                                    onClick = {
                                        selectedStudent = std
                                        displayName = std.name
                                        username = std.rollNo
                                        gradeSection = "${std.classGrade}-${std.section}"
                                        phone = std.guardianPhone
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                } else if (role == "TEACHER" && teachers.isNotEmpty()) {
                    var expanded by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded }
                    ) {
                        OutlinedTextField(
                            value = selectedTeacher?.let { "${it.name} (${it.empId})" } ?: "Select from Faculty List...",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Link Existing Teacher") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            teachers.forEach { tch ->
                                DropdownMenuItem(
                                    text = { Text("${tch.name} — ${tch.empId} (${tch.designation})") },
                                    onClick = {
                                        selectedTeacher = tch
                                        displayName = tch.name
                                        username = tch.empId
                                        gradeSection = tch.assignedClass
                                        phone = tch.phone
                                        email = tch.email
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it },
                    label = { Text("Full Name *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Login User ID / Roll No / Emp ID *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Assign Password *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = gradeSection,
                        onValueChange = { gradeSection = it },
                        label = { Text("Class / Grade") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Phone") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (username.isNotEmpty() && displayName.isNotEmpty() && password.isNotEmpty()) {
                        val newAccount = PortalUserAccountEntity(
                            id = "usr_${System.currentTimeMillis()}",
                            username = username.trim(),
                            password = password.trim(),
                            role = role,
                            displayName = displayName.trim(),
                            relatedEntityId = if (role == "STUDENT") selectedStudent?.id ?: "" else selectedTeacher?.id ?: "",
                            rollOrEmpId = username.trim(),
                            gradeSection = gradeSection.trim(),
                            phone = phone.trim(),
                            email = email.trim(),
                            status = "ACTIVE",
                            createdDate = "2026-08-18",
                            notes = notes.trim()
                        )
                        onSave(newAccount)
                    }
                },
                enabled = username.isNotEmpty() && displayName.isNotEmpty() && password.isNotEmpty()
            ) {
                Text("Create Account")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun EditPasswordDialog(
    account: PortalUserAccountEntity,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var newPassword by remember { mutableStateOf(account.password) }
    var showPass by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.Key, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
        title = { Text("Change Password") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Assign a new login password for ${account.displayName} (${account.username}).",
                    style = MaterialTheme.typography.bodySmall
                )
                OutlinedTextField(
                    value = newPassword,
                    onValueChange = { newPassword = it },
                    label = { Text("New Password *") },
                    trailingIcon = {
                        IconButton(onClick = { showPass = !showPass }) {
                            Icon(
                                if (showPass) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = null
                            )
                        }
                    },
                    visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(newPassword) },
                enabled = newPassword.trim().isNotEmpty()
            ) {
                Text("Save Password")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun BulkGenerateAccountsDialog(
    studentCount: Int,
    teacherCount: Int,
    onDismiss: () -> Unit,
    onGenerateStudents: (String) -> Unit,
    onGenerateTeachers: (String) -> Unit
) {
    var defaultStudentPass by remember { mutableStateOf("student123") }
    var defaultTeacherPass by remember { mutableStateOf("teacher123") }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
        title = { Text("Auto-Generate Portal Credentials") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    text = "Quickly create login IDs and passwords for all registered students and faculty members who don't have accounts yet.",
                    style = MaterialTheme.typography.bodySmall
                )

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("1. Students ($studentCount enrolled)", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                        Text("• Username: Student Roll No (e.g. 101, 102)\n• Default Password:", style = MaterialTheme.typography.bodySmall)
                        OutlinedTextField(
                            value = defaultStudentPass,
                            onValueChange = { defaultStudentPass = it },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Button(
                            onClick = { onGenerateStudents(defaultStudentPass) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Text("Generate Student Accounts")
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("2. Faculty Teachers ($teacherCount faculty)", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                        Text("• Username: Employee ID (e.g. EMP-101)\n• Default Password:", style = MaterialTheme.typography.bodySmall)
                        OutlinedTextField(
                            value = defaultTeacherPass,
                            onValueChange = { defaultTeacherPass = it },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Button(
                            onClick = { onGenerateTeachers(defaultTeacherPass) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                        ) {
                            Text("Generate Teacher Accounts")
                        }
                    }
                }
            }
        },
        confirmButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}
