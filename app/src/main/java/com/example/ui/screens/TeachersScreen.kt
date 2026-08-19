package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.TeacherEntity
import com.example.ui.components.ConfirmDialog
import com.example.ui.components.StatusBadge
import com.example.ui.viewmodel.ActivePrintDocument
import com.example.ui.viewmodel.SchoolViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeachersScreen(
    viewModel: SchoolViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val teachers by viewModel.teachers.collectAsState()
    val settings by viewModel.settings.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var teacherToEdit by remember { mutableStateOf<TeacherEntity?>(null) }
    var isFormOpen by remember { mutableStateOf(false) }
    var teacherToDelete by remember { mutableStateOf<TeacherEntity?>(null) }

    val filteredTeachers = remember(teachers, searchQuery) {
        teachers.filter { teacher ->
            searchQuery.isBlank() ||
                teacher.name.contains(searchQuery, ignoreCase = true) ||
                teacher.empId.contains(searchQuery, ignoreCase = true) ||
                teacher.designation.contains(searchQuery, ignoreCase = true) ||
                teacher.subjectsHandled.contains(searchQuery, ignoreCase = true)
        }
    }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    teacherToEdit = null
                    isFormOpen = true
                },
                containerColor = Color(0xFF1E3A8A),
                contentColor = Color.White,
                shape = RoundedCornerShape(14.dp),
                icon = { Icon(Icons.Default.PersonAdd, contentDescription = "Add Faculty") },
                text = { Text("Add Faculty", fontWeight = FontWeight.Bold) }
            )
        },
        containerColor = Color(0xFFF8FAFC)
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(14.dp))

            // Search Filter Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search faculty by name, employee ID, designation, subject...", fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFF64748B)) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear", tint = Color(0xFF64748B))
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = Color(0xFFF8FAFC),
                        focusedContainerColor = Color.White,
                        unfocusedBorderColor = Color(0xFFE2E8F0),
                        focusedBorderColor = Color(0xFF2563EB)
                    )
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Faculty Members: ${filteredTeachers.size}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color(0xFF0F172A)
                )
                Text(
                    text = "IB NE Khaldoon Academic Staff",
                    fontSize = 12.sp,
                    color = Color(0xFF64748B)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (filteredTeachers.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.Groups,
                            contentDescription = null,
                            modifier = Modifier.size(54.dp),
                            tint = Color(0xFFCBD5E1)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("No faculty records found", color = Color(0xFF64748B), fontSize = 14.sp)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 88.dp)
                ) {
                    items(filteredTeachers, key = { it.id }) { teacher ->
                        TeacherCardItem(
                            teacher = teacher,
                            currencySymbol = settings.currencySymbol,
                            onEdit = {
                                teacherToEdit = teacher
                                isFormOpen = true
                            },
                            onDelete = { teacherToDelete = teacher },
                            onPrintAppointment = {
                                viewModel.openPrintDocument(
                                    ActivePrintDocument.TeacherAppointment(teacher = teacher, settings = settings)
                                )
                            },
                            onCall = { triggerPhoneCall(context, teacher.phone) },
                            onWhatsApp = { triggerWhatsApp(context, teacher.phone) }
                        )
                    }
                }
            }
        }
    }

    if (isFormOpen) {
        TeacherFormDialog(
            teacher = teacherToEdit,
            onDismiss = { isFormOpen = false },
            onSave = { newOrUpdated ->
                viewModel.saveTeacher(newOrUpdated)
                isFormOpen = false
            }
        )
    }

    if (teacherToDelete != null) {
        ConfirmDialog(
            title = "Delete Faculty Profile?",
            message = "Are you sure you want to remove ${teacherToDelete!!.name} (${teacherToDelete!!.designation})? This will archive their staff profile.",
            confirmLabel = "Delete",
            onConfirm = {
                viewModel.deleteTeacher(teacherToDelete!!)
                teacherToDelete = null
            },
            onDismiss = { teacherToDelete = null }
        )
    }
}

@Composable
fun TeacherCardItem(
    teacher: TeacherEntity,
    currencySymbol: String,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onPrintAppointment: () -> Unit,
    onCall: () -> Unit,
    onWhatsApp: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(46.dp),
                    shape = CircleShape,
                    color = Color(0xFFF0FDF4),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFBBF7D0))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = teacher.name.take(2).uppercase(),
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp,
                            color = Color(0xFF16A34A)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(teacher.name, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF0F172A))
                        StatusBadge(status = teacher.status)
                    }
                    Text(
                        text = "${teacher.designation} • Emp #${teacher.empId}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF2563EB)
                    )
                    Text(
                        text = "Qualification: ${teacher.qualification}",
                        fontSize = 11.sp,
                        color = Color(0xFF64748B)
                    )
                    if (teacher.subjectsHandled.isNotBlank()) {
                        Text(
                            text = "Subjects: ${teacher.subjectsHandled} | Class: ${teacher.assignedClass}",
                            fontSize = 11.sp,
                            color = Color(0xFF0D9488)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = Color(0xFFF1F5F9), thickness = 1.dp)
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilledTonalButton(
                        onClick = onPrintAppointment,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = Color(0xFFEFF6FF),
                            contentColor = Color(0xFF1E3A8A)
                        )
                    ) {
                        Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Letter", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    FilledTonalIconButton(
                        onClick = onCall,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(Icons.Default.Phone, contentDescription = "Call", tint = Color(0xFF16A34A), modifier = Modifier.size(16.dp))
                    }

                    FilledTonalIconButton(
                        onClick = onWhatsApp,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(Icons.Default.Chat, contentDescription = "WhatsApp", tint = Color(0xFF059669), modifier = Modifier.size(16.dp))
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Color(0xFF2563EB), modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFDC2626), modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun TeacherFormDialog(
    teacher: TeacherEntity?,
    onDismiss: () -> Unit,
    onSave: (TeacherEntity) -> Unit
) {
    var name by remember { mutableStateOf(teacher?.name ?: "") }
    var empId by remember { mutableStateOf(teacher?.empId ?: "EMP-${(100..999).random()}") }
    var designation by remember { mutableStateOf(teacher?.designation ?: "Senior Faculty") }
    var qualification by remember { mutableStateOf(teacher?.qualification ?: "M.Sc, B.Ed") }
    var phone by remember { mutableStateOf(teacher?.phone ?: "") }
    var email by remember { mutableStateOf(teacher?.email ?: "") }
    var salaryTier by remember { mutableStateOf(teacher?.salaryTier?.toString() ?: "60000") }
    var assignedClass by remember { mutableStateOf(teacher?.assignedClass ?: "Grade 10-A") }
    var subjectsHandled by remember { mutableStateOf(teacher?.subjectsHandled ?: "Mathematics, Physics") }
    var status by remember { mutableStateOf(teacher?.status ?: "ACTIVE") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 20.dp),
            shape = RoundedCornerShape(18.dp),
            color = Color.White,
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCBD5E1))
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (teacher == null) "New Faculty Profile" else "Edit Faculty Profile",
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp,
                    color = Color(0xFF0F172A)
                )

                HorizontalDivider(color = Color(0xFFE2E8F0))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Faculty Full Name *") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = empId,
                        onValueChange = { empId = it },
                        label = { Text("Employee ID") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = designation,
                        onValueChange = { designation = it },
                        label = { Text("Designation") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    )
                }

                OutlinedTextField(
                    value = qualification,
                    onValueChange = { qualification = it },
                    label = { Text("Academic Qualification") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Phone No *") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = salaryTier,
                        onValueChange = { salaryTier = it },
                        label = { Text("Base Salary") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    )
                }

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Official Email") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = assignedClass,
                        onValueChange = { assignedClass = it },
                        label = { Text("Assigned Class") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = subjectsHandled,
                        onValueChange = { subjectsHandled = it },
                        label = { Text("Subjects Handled") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(onClick = onDismiss, shape = RoundedCornerShape(10.dp)) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (name.isNotBlank() && phone.isNotBlank()) {
                                val item = teacher?.copy(
                                    name = name,
                                    empId = empId,
                                    designation = designation,
                                    qualification = qualification,
                                    phone = phone,
                                    email = email,
                                    salaryTier = salaryTier.toDoubleOrNull() ?: 60000.0,
                                    assignedClass = assignedClass,
                                    subjectsHandled = subjectsHandled,
                                    status = status
                                ) ?: TeacherEntity(
                                    id = "tch_${java.util.UUID.randomUUID()}",
                                    empId = empId,
                                    name = name,
                                    designation = designation,
                                    qualification = qualification,
                                    phone = phone,
                                    email = email,
                                    joiningDate = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date()),
                                    salaryTier = salaryTier.toDoubleOrNull() ?: 60000.0,
                                    assignedClass = assignedClass,
                                    subjectsHandled = subjectsHandled,
                                    status = status
                                )
                                onSave(item)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E3A8A)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Save Faculty Profile", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

private fun triggerPhoneCall(context: Context, phoneNumber: String) {
    try {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phoneNumber"))
        context.startActivity(intent)
    } catch (_: Exception) {}
}

private fun triggerWhatsApp(context: Context, phoneNumber: String) {
    try {
        val cleanNumber = phoneNumber.replace(Regex("[^0-9]"), "")
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$cleanNumber"))
        context.startActivity(intent)
    } catch (_: Exception) {}
}
