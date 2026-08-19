package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.*
import com.example.ui.components.*
import com.example.ui.theme.LocalThemePreset
import com.example.ui.viewmodel.ActivePrintDocument
import com.example.ui.viewmodel.NavDestination
import com.example.ui.viewmodel.SchoolViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherPortalScreen(
    viewModel: SchoolViewModel,
    modifier: Modifier = Modifier
) {
    val theme = LocalThemePreset.current
    val currentUser by viewModel.currentUser.collectAsState()
    val teachers by viewModel.teachers.collectAsState()
    val students by viewModel.students.collectAsState()
    val feeInvoices by viewModel.feeInvoices.collectAsState()
    val timetableSlots by viewModel.timetable.collectAsState()
    val homeworkList by viewModel.homework.collectAsState()
    val salaries by viewModel.salaries.collectAsState()
    val notices by viewModel.notices.collectAsState()
    val settings by viewModel.settings.collectAsState()

    // Find current logged in teacher strictly by ID or username
    val currentTeacher = remember(currentUser, teachers) {
        teachers.find { it.id == currentUser?.relatedEntityId || it.empId.equals(currentUser?.empId, ignoreCase = true) || it.empId.equals(currentUser?.username, ignoreCase = true) }
            ?: teachers.find { it.name.equals(currentUser?.displayName, ignoreCase = true) }
            ?: teachers.firstOrNull()
    }

    // Homework posting dialog state
    var showAddHomeworkDialog by remember { mutableStateOf(false) }
    var hwSubject by remember { mutableStateOf("") }
    var hwTitle by remember { mutableStateOf("") }
    var hwDescription by remember { mutableStateOf("") }
    var hwDueDate by remember { mutableStateOf("") }

    if (currentTeacher == null) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No faculty instructor record found.", color = theme.fontColorPrimary)
        }
        return
    }

    // Filter students for assigned class
    val classStudents = remember(students, currentTeacher) {
        if (currentTeacher.assignedClass.isNotEmpty()) {
            val parts = currentTeacher.assignedClass.split("-")
            val grade = parts.getOrNull(0)?.trim() ?: ""
            val section = parts.getOrNull(1)?.trim() ?: ""
            students.filter { it.classGrade.equals(grade, ignoreCase = true) && (section.isEmpty() || it.section.equals(section, ignoreCase = true)) }
        } else {
            students.take(10)
        }
    }

    // Filter fee invoices for assigned class students
    val classStudentIds = remember(classStudents) { classStudents.map { it.id }.toSet() }
    val classInvoices = remember(feeInvoices, classStudentIds) {
        feeInvoices.filter { classStudentIds.contains(it.studentId) || classStudents.any { s -> s.rollNo == it.rollNo } }
    }
    val totalClassBaqaya = remember(classInvoices) { classInvoices.sumOf { it.remainingAmount } }
    val totalClassPaid = remember(classInvoices) { classInvoices.sumOf { it.paidAmount } }

    // Teacher's timetable slots
    val mySlots = remember(timetableSlots, currentTeacher) {
        timetableSlots.filter { it.teacherName.contains(currentTeacher.name, ignoreCase = true) }
    }

    // Teacher's posted homework
    val myClassHomework = remember(homeworkList, currentTeacher) {
        if (currentTeacher.assignedClass.isNotEmpty()) {
            val grade = currentTeacher.assignedClass.substringBefore("-").trim()
            homeworkList.filter { it.classGrade.equals(grade, ignoreCase = true) }
        } else {
            homeworkList
        }
    }

    // Teacher's latest salary record
    val myLatestSalary = remember(salaries, currentTeacher) {
        salaries.find { it.teacherId == currentTeacher.id || it.teacherName.contains(currentTeacher.name, ignoreCase = true) }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(theme.screenBackground)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Teacher Hero Profile Banner
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(theme.headerGradient))
                    .padding(20.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White,
                            shadowElevation = 6.dp,
                            modifier = Modifier.size(64.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Person,
                                contentDescription = "Teacher Avatar",
                                tint = theme.primaryColor,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(12.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = currentTeacher.name,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "${currentTeacher.designation} • ${currentTeacher.empId}",
                                fontSize = 13.sp,
                                color = Color.White.copy(alpha = 0.9f),
                                modifier = Modifier.padding(top = 2.dp)
                            )
                            Text(
                                text = "Assigned Class: ${currentTeacher.assignedClass.ifEmpty { "General Staff" }} • ${currentTeacher.qualification}",
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.75f),
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Quick Faculty Action Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                viewModel.navigateTo(NavDestination.ATTENDANCE)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = theme.primaryColor
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.EventAvailable, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Mark Attendance", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                viewModel.navigateTo(NavDestination.EXAMS_RESULTS)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White.copy(alpha = 0.2f),
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.EditNote, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Enter Marks", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        if (myLatestSalary != null) {
                            Button(
                                onClick = {
                                    viewModel.printDocument(ActivePrintDocument.SalarySlip(myLatestSalary))
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White.copy(alpha = 0.2f),
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.Receipt, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("My Payslip", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Faculty Metrics KPI Cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            KpiCard(
                title = "Assigned Class",
                value = if (currentTeacher.assignedClass.isNotEmpty()) currentTeacher.assignedClass else "General",
                subtitle = "${classStudents.size} Enrolled Students",
                icon = Icons.Filled.School,
                iconBgColor = theme.primaryColor.copy(alpha = 0.12f),
                iconColor = theme.primaryColor,
                modifier = Modifier.weight(1f)
            )

            KpiCard(
                title = "Class Baqaya Fee",
                value = "${settings.currencySymbol} ${String.format("%,.0f", totalClassBaqaya)}",
                subtitle = "Paid: ${settings.currencySymbol}${String.format("%,.0f", totalClassPaid)}",
                icon = Icons.Filled.AccountBalanceWallet,
                iconBgColor = if (totalClassBaqaya > 0) Color(0xFFFEE2E2) else Color(0xFFDCFCE7),
                iconColor = if (totalClassBaqaya > 0) Color(0xFFDC2626) else Color(0xFF16A34A),
                modifier = Modifier.weight(1f)
            )
        }

        // ==============================================================
        // CLASS FEE STATUS & REMAINING DUES (BAQAYA)
        // ==============================================================
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = theme.cardBackground),
            border = androidx.compose.foundation.BorderStroke(1.dp, theme.cardBorder),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.MonetizationOn,
                            contentDescription = null,
                            tint = theme.primaryColor,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "CLASS FEE & BAQAYA STATUS (فیس و بقایا جات)",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = theme.fontColorPrimary
                        )
                    }

                    Button(
                        onClick = { viewModel.navigateTo(NavDestination.FEES) },
                        colors = ButtonDefaults.buttonColors(containerColor = theme.primaryColor),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("Fee Portal", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (classStudents.isEmpty()) {
                    Text("No students enrolled in this class.", fontSize = 12.sp, color = theme.fontColorMuted)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        classStudents.forEach { std ->
                            val stdInvoices = feeInvoices.filter { it.studentId == std.id || it.rollNo == std.rollNo }
                            val stdBaqaya = stdInvoices.sumOf { it.remainingAmount }
                            val stdPaid = stdInvoices.sumOf { it.paidAmount }

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFF8FAFC),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            "Roll #${std.rollNo}: ${std.name}",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = theme.fontColorPrimary
                                        )
                                        Text(
                                            "Paid: ${settings.currencySymbol}${stdPaid.toInt()} • Guardian: ${std.guardianPhone}",
                                            fontSize = 11.sp,
                                            color = theme.fontColorMuted
                                        )
                                    }

                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            "Baqaya: ${settings.currencySymbol}${stdBaqaya.toInt()}",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (stdBaqaya > 0) Color(0xFFDC2626) else Color(0xFF16A34A)
                                        )
                                        Text(
                                            if (stdBaqaya > 0) "Dues Pending" else "Cleared",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (stdBaqaya > 0) Color(0xFFDC2626) else Color(0xFF16A34A)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // ==============================================================
        // DAILY HOMEWORK DIARY MANAGEMENT (Teacher can Assign / Delete)
        // ==============================================================
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = theme.cardBackground),
            border = androidx.compose.foundation.BorderStroke(1.dp, theme.cardBorder),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.EditNote,
                            contentDescription = null,
                            tint = Color(0xFFD97706),
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "DAILY HOMEWORK DIARY (ڈائری ہوم ورک)",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = theme.fontColorPrimary
                        )
                    }

                    Button(
                        onClick = {
                            val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                            hwDueDate = todayStr
                            showAddHomeworkDialog = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706)),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Post Homework", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (myClassHomework.isEmpty()) {
                    Text(
                        "No homework entries posted for this class yet.",
                        fontSize = 12.sp,
                        color = theme.fontColorMuted
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        myClassHomework.forEach { hw ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFFFFFBEB),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFDE68A)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = Color(0xFFD97706).copy(alpha = 0.15f)
                                        ) {
                                            Text(
                                                text = "${hw.classGrade}-${hw.section} • ${hw.subjectTitle}",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFFB45309),
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }

                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = "Due: ${hw.dueDate}",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFFB45309)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            IconButton(
                                                onClick = { viewModel.deleteHomework(hw) },
                                                modifier = Modifier.size(24.dp)
                                            ) {
                                                Icon(
                                                    Icons.Outlined.Delete,
                                                    contentDescription = "Delete Homework",
                                                    tint = Color(0xFFDC2626),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Text(
                                        text = hw.title,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = theme.fontColorPrimary
                                    )

                                    Text(
                                        text = hw.description,
                                        fontSize = 12.sp,
                                        color = theme.fontColorSecondary,
                                        modifier = Modifier.padding(top = 3.dp)
                                    )

                                    Text(
                                        text = "By: ${hw.teacherName} (Assigned: ${hw.assignedDate})",
                                        fontSize = 10.5.sp,
                                        color = theme.fontColorMuted,
                                        modifier = Modifier.padding(top = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Add Homework Dialog
    if (showAddHomeworkDialog) {
        val gradeParts = currentTeacher.assignedClass.split("-")
        val defaultGrade = gradeParts.getOrNull(0)?.trim() ?: "Grade 10"
        val defaultSection = gradeParts.getOrNull(1)?.trim() ?: "A"

        AlertDialog(
            onDismissRequest = { showAddHomeworkDialog = false },
            title = {
                Text("Assign Homework (${currentTeacher.assignedClass})", fontWeight = FontWeight.Bold, color = theme.fontColorPrimary)
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = hwSubject,
                        onValueChange = { hwSubject = it },
                        label = { Text("Subject (e.g. Mathematics, English)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = hwTitle,
                        onValueChange = { hwTitle = it },
                        label = { Text("Homework Title / Chapter / Topic") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = hwDescription,
                        onValueChange = { hwDescription = it },
                        label = { Text("Instructions / Exercises to complete") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3
                    )

                    OutlinedTextField(
                        value = hwDueDate,
                        onValueChange = { hwDueDate = it },
                        label = { Text("Submission Due Date (YYYY-MM-DD)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (hwSubject.isNotBlank() && hwTitle.isNotBlank()) {
                            val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                            val newHw = HomeworkEntity(
                                id = "hw_${System.currentTimeMillis()}",
                                classGrade = defaultGrade,
                                section = defaultSection,
                                subjectTitle = hwSubject.trim(),
                                assignedDate = todayStr,
                                dueDate = hwDueDate.ifBlank { todayStr },
                                title = hwTitle.trim(),
                                description = hwDescription.trim(),
                                teacherName = currentTeacher.name
                            )
                            viewModel.saveHomework(newHw)
                            showAddHomeworkDialog = false
                            hwSubject = ""
                            hwTitle = ""
                            hwDescription = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = theme.primaryColor)
                ) {
                    Text("Post Homework")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddHomeworkDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
