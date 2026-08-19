package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AttendanceEntity
import com.example.ui.components.StatusBadge
import com.example.ui.viewmodel.SchoolViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceScreen(
    viewModel: SchoolViewModel,
    modifier: Modifier = Modifier
) {
    val attendanceRecords by viewModel.attendance.collectAsState()
    val students by viewModel.students.collectAsState()
    val teachers by viewModel.teachers.collectAsState()
    val classes by viewModel.classes.collectAsState()

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf("Student Daily Register", "Faculty & Staff Attendance")

    var selectedDate by remember {
        mutableStateOf(SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()))
    }
    var selectedClassGrade by remember { mutableStateOf("Grade 10") }
    var selectedSection by remember { mutableStateOf("A") }

    val classList = remember(classes) {
        classes.map { it.gradeName }.distinct().ifEmpty { listOf("Grade 10", "Grade 9", "Grade 8", "Grade 7", "Grade 6") }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(14.dp))

        // Modern Segmented Tabs
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = Color.White,
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0))
        ) {
            Row(modifier = Modifier.padding(4.dp)) {
                tabs.forEachIndexed { index, title ->
                    val isSelected = selectedTabIndex == index
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { selectedTabIndex = index },
                        color = if (isSelected) Color(0xFF1E3A8A) else Color.Transparent
                    ) {
                        Text(
                            text = title,
                            color = if (isSelected) Color.White else Color(0xFF64748B),
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 12.sp,
                            modifier = Modifier
                                .padding(vertical = 10.dp)
                                .wrapContentWidth(Alignment.CenterHorizontally)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Date and Filter Controls Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = selectedDate,
                        onValueChange = { selectedDate = it },
                        label = { Text("Register Date", fontSize = 12.sp) },
                        leadingIcon = { Icon(Icons.Default.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        modifier = Modifier.weight(1.1f),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp)
                    )

                    if (selectedTabIndex == 0) {
                        OutlinedTextField(
                            value = selectedSection,
                            onValueChange = { selectedSection = it },
                            label = { Text("Sec", fontSize = 12.sp) },
                            modifier = Modifier.weight(0.5f),
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp)
                        )
                    }
                }

                if (selectedTabIndex == 0) {
                    Spacer(modifier = Modifier.height(10.dp))
                    // Class Selector Horizontal Chip Group
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        classList.forEach { grade ->
                            val isSelected = selectedClassGrade == grade
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedClassGrade = grade },
                                label = { Text(grade, fontSize = 11.5.sp) },
                                shape = RoundedCornerShape(8.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(0xFFEFF6FF),
                                    selectedLabelColor = Color(0xFF1E3A8A)
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = if (isSelected) Color(0xFF3B82F6) else Color(0xFFCBD5E1)
                                )
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        when (selectedTabIndex) {
            0 -> {
                // Student Attendance Register
                val targetStudents = students.filter {
                    it.classGrade == selectedClassGrade && (selectedSection.isBlank() || it.section == selectedSection)
                }

                val currentAttRecords = attendanceRecords.filter {
                    it.date == selectedDate && it.entityType == "STUDENT"
                }

                // Summary Row
                val presentCount = currentAttRecords.count { it.status == "PRESENT" || it.status == "LATE" }
                val absentCount = currentAttRecords.count { it.status == "ABSENT" }
                val leaveCount = currentAttRecords.count { it.status == "LEAVE" }
                val totalCount = targetStudents.size
                val rate = if (totalCount > 0) (presentCount.toDouble() / totalCount) * 100 else 0.0

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            AttendanceMetricItem("Present", "$presentCount", Color(0xFF15803D))
                            AttendanceMetricItem("Absent", "$absentCount", Color(0xFFB91C1C))
                            AttendanceMetricItem("Leave", "$leaveCount", Color(0xFFD97706))
                        }

                        Surface(
                            color = Color(0xFFEFF6FF),
                            shape = RoundedCornerShape(8.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFBFDBFE))
                        ) {
                            Text(
                                text = "Rate: ${String.format("%.0f%%", rate)}",
                                color = Color(0xFF1E40AF),
                                fontWeight = FontWeight.Black,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Bulk Quick Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            targetStudents.forEach { std ->
                                viewModel.markAttendance(
                                    date = selectedDate,
                                    entityType = "STUDENT",
                                    entityId = std.id,
                                    entityName = std.name,
                                    classGrade = std.classGrade,
                                    section = std.section,
                                    status = "PRESENT"
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        Icon(Icons.Default.DoneAll, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("All Present", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = {
                            targetStudents.forEach { std ->
                                viewModel.markAttendance(
                                    date = selectedDate,
                                    entityType = "STUDENT",
                                    entityId = std.id,
                                    entityName = std.name,
                                    classGrade = std.classGrade,
                                    section = std.section,
                                    status = "ABSENT"
                                )
                            }
                        },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        Icon(Icons.Default.Clear, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color(0xFFDC2626))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("All Absent", fontSize = 12.sp, color = Color(0xFFDC2626), fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (targetStudents.isEmpty()) {
                    Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                        Text("No students found in $selectedClassGrade ($selectedSection)", color = Color(0xFF64748B))
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 80.dp)
                    ) {
                        items(targetStudents, key = { it.id }) { student ->
                            val record = currentAttRecords.find { it.entityId == student.id }
                            val currentStatus = record?.status ?: "PRESENT"

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = student.name,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = Color(0xFF0F172A)
                                        )
                                        Text(
                                            text = "Roll #${student.rollNo} • Phone: ${student.guardianPhone}",
                                            fontSize = 11.sp,
                                            color = Color(0xFF64748B)
                                        )
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        ModernAttendanceChip(
                                            label = "P",
                                            isSelected = currentStatus == "PRESENT",
                                            activeColor = Color(0xFF16A34A),
                                            onClick = {
                                                viewModel.markAttendance(
                                                    date = selectedDate,
                                                    entityType = "STUDENT",
                                                    entityId = student.id,
                                                    entityName = student.name,
                                                    classGrade = student.classGrade,
                                                    section = student.section,
                                                    status = "PRESENT"
                                                )
                                            }
                                        )
                                        ModernAttendanceChip(
                                            label = "A",
                                            isSelected = currentStatus == "ABSENT",
                                            activeColor = Color(0xFFDC2626),
                                            onClick = {
                                                viewModel.markAttendance(
                                                    date = selectedDate,
                                                    entityType = "STUDENT",
                                                    entityId = student.id,
                                                    entityName = student.name,
                                                    classGrade = student.classGrade,
                                                    section = student.section,
                                                    status = "ABSENT"
                                                )
                                            }
                                        )
                                        ModernAttendanceChip(
                                            label = "L",
                                            isSelected = currentStatus == "LEAVE",
                                            activeColor = Color(0xFFD97706),
                                            onClick = {
                                                viewModel.markAttendance(
                                                    date = selectedDate,
                                                    entityType = "STUDENT",
                                                    entityId = student.id,
                                                    entityName = student.name,
                                                    classGrade = student.classGrade,
                                                    section = student.section,
                                                    status = "LEAVE"
                                                )
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            1 -> {
                // Staff Attendance Register
                val currentStaffRecords = attendanceRecords.filter {
                    it.date == selectedDate && it.entityType == "TEACHER"
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(teachers, key = { it.id }) { teacher ->
                        val record = currentStaffRecords.find { it.entityId == teacher.id }
                        val currentStatus = record?.status ?: "PRESENT"

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = teacher.name,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = Color(0xFF0F172A)
                                    )
                                    Text(
                                        text = "${teacher.designation} • Emp #${teacher.empId}",
                                        fontSize = 11.5.sp,
                                        color = Color(0xFF64748B)
                                    )
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    ModernAttendanceChip(
                                        label = "Present",
                                        isSelected = currentStatus == "PRESENT",
                                        activeColor = Color(0xFF16A34A),
                                        onClick = {
                                            viewModel.markAttendance(
                                                date = selectedDate,
                                                entityType = "TEACHER",
                                                entityId = teacher.id,
                                                entityName = teacher.name,
                                                classGrade = teacher.assignedClass,
                                                section = "",
                                                status = "PRESENT"
                                            )
                                        }
                                    )
                                    ModernAttendanceChip(
                                        label = "Leave",
                                        isSelected = currentStatus == "LEAVE",
                                        activeColor = Color(0xFFD97706),
                                        onClick = {
                                            viewModel.markAttendance(
                                                date = selectedDate,
                                                entityType = "TEACHER",
                                                entityId = teacher.id,
                                                entityName = teacher.name,
                                                classGrade = teacher.assignedClass,
                                                section = "",
                                                status = "LEAVE"
                                            )
                                        }
                                    )
                                    ModernAttendanceChip(
                                        label = "Absent",
                                        isSelected = currentStatus == "ABSENT",
                                        activeColor = Color(0xFFDC2626),
                                        onClick = {
                                            viewModel.markAttendance(
                                                date = selectedDate,
                                                entityType = "TEACHER",
                                                entityId = teacher.id,
                                                entityName = teacher.name,
                                                classGrade = teacher.assignedClass,
                                                section = "",
                                                status = "ABSENT"
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AttendanceMetricItem(label: String, count: String, color: Color) {
    Column {
        Text(text = label, fontSize = 10.5.sp, color = Color(0xFF64748B))
        Text(text = count, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = color)
    }
}

@Composable
fun ModernAttendanceChip(
    label: String,
    isSelected: Boolean,
    activeColor: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() },
        color = if (isSelected) activeColor else Color(0xFFF1F5F9),
        border = if (isSelected) null else androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0))
    ) {
        Text(
            text = label,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            color = if (isSelected) Color.White else Color(0xFF475569),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}
