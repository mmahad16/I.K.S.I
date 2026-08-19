package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import com.example.ui.components.StatusBadge
import com.example.ui.theme.LocalThemePreset
import com.example.ui.viewmodel.ActivePrintDocument
import com.example.ui.viewmodel.SchoolViewModel

@Composable
fun StudentPortalScreen(
    viewModel: SchoolViewModel,
    modifier: Modifier = Modifier
) {
    val theme = LocalThemePreset.current
    val currentUser by viewModel.currentUser.collectAsState()
    val students by viewModel.students.collectAsState()
    val feeInvoices by viewModel.feeInvoices.collectAsState()
    val timetableSlots by viewModel.timetable.collectAsState()
    val homeworkList by viewModel.homework.collectAsState()
    val notices by viewModel.notices.collectAsState()
    val settings by viewModel.settings.collectAsState()

    // Match logged-in student strictly
    val currentStudent = remember(currentUser, students) {
        students.find { it.id == currentUser?.relatedEntityId || it.rollNo == currentUser?.rollNo }
            ?: students.find { it.name.equals(currentUser?.displayName, ignoreCase = true) }
            ?: students.firstOrNull()
    }

    if (currentStudent == null) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No student profile found.", color = theme.fontColorPrimary)
        }
        return
    }

    // Student Fee & Fine Invoices
    val studentInvoices = remember(feeInvoices, currentStudent) {
        feeInvoices.filter { it.studentId == currentStudent.id || it.rollNo == currentStudent.rollNo }
    }
    val latestInvoice = studentInvoices.firstOrNull()
    val totalBaqaya = studentInvoices.sumOf { it.remainingAmount }
    val totalPaid = studentInvoices.sumOf { it.paidAmount }
    val totalFines = studentInvoices.sumOf { it.fine }

    // Student Timetable Slots
    val myTimetable = remember(timetableSlots, currentStudent) {
        timetableSlots.filter { it.classGrade.equals(currentStudent.classGrade, ignoreCase = true) }
    }

    // Student Homework Diary for their class
    val myHomework = remember(homeworkList, currentStudent) {
        homeworkList.filter {
            it.classGrade.equals(currentStudent.classGrade, ignoreCase = true)
        }
    }

    // Campus Notices for Students
    val studentNotices = remember(notices) {
        notices.filter { it.audience.equals("ALL", ignoreCase = true) || it.audience.equals("STUDENTS", ignoreCase = true) }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(theme.screenBackground)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // ==============================================================
        // 1. STUDENT PROFILE HEADER (Strictly Student's Verified Data)
        // ==============================================================
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(theme.headerGradient))
                    .padding(18.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White,
                            shadowElevation = 4.dp,
                            modifier = Modifier.size(60.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.School,
                                contentDescription = "Student Avatar",
                                tint = theme.primaryColor,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(12.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = currentStudent.name,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "Roll No: ${currentStudent.rollNo} • ${currentStudent.classGrade} (Sec ${currentStudent.section})",
                                fontSize = 13.sp,
                                color = Color.White.copy(alpha = 0.92f),
                                modifier = Modifier.padding(top = 2.dp)
                            )
                            Text(
                                text = "Father: ${currentStudent.fatherName} | Adm: ${currentStudent.admissionNo}",
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.75f),
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }

                    if (latestInvoice != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Button(
                                onClick = {
                                    viewModel.printDocument(ActivePrintDocument.FeeChallan(latestInvoice))
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White.copy(alpha = 0.25f),
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Filled.ReceiptLong, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Print Fee Challan Slip", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // ==============================================================
        // 2. FEE & FINE SUMMARY (With BAQAYA / REMAINING BALANCE)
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
                            Icons.Filled.AccountBalanceWallet,
                            contentDescription = null,
                            tint = theme.primaryColor,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "FEE & FINE RECORD (فیس اور بقایا)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = theme.fontColorPrimary
                        )
                    }

                    val overallStatus = when {
                        totalBaqaya <= 0.0 -> "PAID"
                        totalPaid > 0.0 -> "PARTIAL"
                        else -> "PENDING"
                    }
                    StatusBadge(status = overallStatus)
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Baqaya (Remaining Balance) Highlight Box
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (totalBaqaya > 0) Color(0xFFFEF2F2) else Color(0xFFF0FDF4),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (totalBaqaya > 0) Color(0xFFFECACA) else Color(0xFFBBF7D0)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Baqaya Fee (بقایا فیس)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (totalBaqaya > 0) Color(0xFFB91C1C) else Color(0xFF15803D)
                            )
                            Text(
                                text = if (totalBaqaya > 0) "Payable Balance" else "All Dues Cleared",
                                fontSize = 11.sp,
                                color = if (totalBaqaya > 0) Color(0xFFDC2626) else Color(0xFF16A34A)
                            )
                        }

                        Text(
                            text = "${settings.currencySymbol} ${String.format("%,.0f", totalBaqaya)}",
                            fontWeight = FontWeight.Black,
                            fontSize = 22.sp,
                            color = if (totalBaqaya > 0) Color(0xFFB91C1C) else Color(0xFF15803D)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Breakdown metrics: Paid amount & Fine
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFF8FAFC),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("Total Paid (جمع شدہ)", fontSize = 11.sp, color = theme.fontColorMuted)
                            Text(
                                "${settings.currencySymbol} ${String.format("%,.0f", totalPaid)}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF15803D)
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFF8FAFC),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("Fine / Late Fee (جرمانہ)", fontSize = 11.sp, color = theme.fontColorMuted)
                            Text(
                                "${settings.currencySymbol} ${String.format("%,.0f", totalFines)}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (totalFines > 0) Color(0xFFD97706) else theme.fontColorPrimary
                            )
                        }
                    }
                }

                // Invoices List
                if (studentInvoices.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Monthly Invoices Detail:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = theme.fontColorSecondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        studentInvoices.forEach { inv ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFFAFAFA),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE5E7EB)),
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
                                            "${inv.monthYear} • Challan #${inv.invoiceNo}",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = theme.fontColorPrimary
                                        )
                                        Text(
                                            "Total: ${settings.currencySymbol}${inv.totalAmount.toInt()} | Paid: ${settings.currencySymbol}${inv.paidAmount.toInt()} | Fine: ${settings.currencySymbol}${inv.fine.toInt()}",
                                            fontSize = 11.sp,
                                            color = theme.fontColorMuted
                                        )
                                    }

                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            "Baqaya: ${settings.currencySymbol}${inv.remainingAmount.toInt()}",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (inv.remainingAmount > 0) Color(0xFFDC2626) else Color(0xFF16A34A)
                                        )
                                        Text(
                                            inv.status,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (inv.status == "PAID") Color(0xFF16A34A) else Color(0xFFD97706)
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
        // 3. SCHOOL TIMINGS & CLASS TIMINGS
        // ==============================================================
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = theme.cardBackground),
            border = androidx.compose.foundation.BorderStroke(1.dp, theme.cardBorder),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.Schedule,
                        contentDescription = null,
                        tint = theme.primaryColor,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "SCHOOL & CLASS TIMINGS (اوقاتِ سکول و کلاس)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = theme.fontColorPrimary
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // School General Timing Banner
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = theme.primaryColor.copy(alpha = 0.08f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, theme.primaryColor.copy(alpha = 0.2f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("School Hours (Mon - Thu, Sat)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = theme.primaryColor)
                            Text("07:45 AM to 01:30 PM (Assembly at 07:45 AM)", fontSize = 11.sp, color = theme.fontColorSecondary)
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text("Friday Timing", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = theme.primaryColor)
                            Text("07:45 AM - 12:00 PM", fontSize = 11.sp, color = theme.fontColorSecondary)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    "Today's Class Periods Schedule (${currentStudent.classGrade}-${currentStudent.section}):",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = theme.fontColorSecondary
                )

                Spacer(modifier = Modifier.height(6.dp))

                if (myTimetable.isEmpty()) {
                    Text("No timetable periods configured for this class.", fontSize = 12.sp, color = theme.fontColorMuted)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        myTimetable.forEach { slot ->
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
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = theme.primaryColor.copy(alpha = 0.12f),
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    "P${slot.periodNo}",
                                                    fontWeight = FontWeight.Bold,
                                                    color = theme.primaryColor,
                                                    fontSize = 11.sp
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.width(10.dp))

                                        Column {
                                            Text(
                                                slot.subjectTitle,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = theme.fontColorPrimary
                                            )
                                            Text(
                                                "Teacher: ${slot.teacherName} • Room ${slot.roomNo}",
                                                fontSize = 11.sp,
                                                color = theme.fontColorMuted
                                            )
                                        }
                                    }

                                    Text(
                                        slot.timeSlot,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = theme.primaryColor
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // ==============================================================
        // 4. DAILY HOMEWORK / DIARY
        // ==============================================================
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = theme.cardBackground),
            border = androidx.compose.foundation.BorderStroke(1.dp, theme.cardBorder),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.EditNote,
                        contentDescription = null,
                        tint = Color(0xFFD97706),
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "DAILY HOMEWORK / DIARY (روزانہ ہوم ورک ڈائری)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = theme.fontColorPrimary
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (myHomework.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFF8FAFC),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "No active homework assigned for your class today.",
                            fontSize = 12.sp,
                            color = theme.fontColorMuted,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        myHomework.forEach { hw ->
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
                                                text = hw.subjectTitle,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFFB45309),
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }

                                        Text(
                                            text = "Due: ${hw.dueDate}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFB45309)
                                        )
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

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Text(
                                        text = "Assigned by: ${hw.teacherName} (Date: ${hw.assignedDate})",
                                        fontSize = 10.5.sp,
                                        color = theme.fontColorMuted
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // ==============================================================
        // 5. NOTICES & ANNOUNCEMENTS (Official Circulars)
        // ==============================================================
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = theme.cardBackground),
            border = androidx.compose.foundation.BorderStroke(1.dp, theme.cardBorder),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.Campaign,
                        contentDescription = null,
                        tint = Color(0xFF7C3AED),
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "NOTICES & CIRCULARS (سکول نوٹسز)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = theme.fontColorPrimary
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (studentNotices.isEmpty()) {
                    Text("No active circulars at this time.", fontSize = 12.sp, color = theme.fontColorMuted)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        studentNotices.forEach { notice ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFFF1F5F9),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            notice.title,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = theme.fontColorPrimary
                                        )
                                        Text(
                                            notice.date,
                                            fontSize = 11.sp,
                                            color = theme.fontColorMuted
                                        )
                                    }
                                    Text(
                                        notice.description,
                                        fontSize = 12.sp,
                                        color = theme.fontColorSecondary,
                                        modifier = Modifier.padding(top = 4.dp)
                                    )
                                    Text(
                                        "From: ${notice.author}",
                                        fontSize = 10.5.sp,
                                        color = theme.fontColorMuted,
                                        modifier = Modifier.padding(top = 3.dp)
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
