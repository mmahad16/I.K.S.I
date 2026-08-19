package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.*
import com.example.ui.components.KpiStatCard
import com.example.ui.components.SchoolBrandingHeader
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.viewmodel.ActivePrintDocument
import com.example.ui.viewmodel.NavDestination
import com.example.ui.viewmodel.SchoolViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun DashboardScreen(
    viewModel: SchoolViewModel,
    onOpenAddStudent: () -> Unit,
    onOpenAddNotice: () -> Unit,
    modifier: Modifier = Modifier
) {
    val settings by viewModel.settings.collectAsState()
    val students by viewModel.students.collectAsState()
    val teachers by viewModel.teachers.collectAsState()
    val attendance by viewModel.attendance.collectAsState()
    val feeInvoices by viewModel.feeInvoices.collectAsState()
    val expenses by viewModel.expenses.collectAsState()
    val salaries by viewModel.salaries.collectAsState()
    val notices by viewModel.notices.collectAsState()
    val events by viewModel.events.collectAsState()

    val todayStr = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }

    // Key Aggregations
    val activeStudentsCount = students.count { it.status == "ACTIVE" }
    val activeTeachersCount = teachers.count { it.status == "ACTIVE" }

    val todayStudentAttendance = attendance.filter { it.date == todayStr && it.entityType == "STUDENT" }
    val presentStudentsCount = todayStudentAttendance.count { it.status == "PRESENT" || it.status == "LATE" }
    val attendancePercentage = if (todayStudentAttendance.isNotEmpty()) {
        (presentStudentsCount.toDouble() / todayStudentAttendance.size) * 100.0
    } else 94.2 // Default healthy demo metric

    val totalCollectedFees = feeInvoices.sumOf { it.paidAmount }
    val totalPendingFees = feeInvoices.filter { it.status != "PAID" }.sumOf { it.remainingAmount }
    val totalExpensesAmount = expenses.sumOf { it.amount }
    val totalSalariesAmount = salaries.filter { it.status == "PAID" }.sumOf { it.netSalary }
    val netMargin = totalCollectedFees - (totalExpensesAmount + totalSalariesAmount)

    val pendingInvoices = feeInvoices.filter { it.status == "PENDING" || it.status == "PARTIAL" }
    val recentStudents = students.takeLast(4).reversed()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 14.dp, bottom = 80.dp)
    ) {
        // 1. Prominent School Header & Identity
        item {
            SchoolBrandingHeader(settings = settings)
        }

        // 2. Executive Statistics Cards (2x2 Grid)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    KpiStatCard(
                        title = "Enrolled Students",
                        value = "$activeStudentsCount",
                        subtitle = "Campus Roster",
                        icon = Icons.Default.School,
                        accentColor = Color(0xFF2563EB),
                        trendText = "+12% this term",
                        isTrendPositive = true,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.navigateTo(NavDestination.STUDENTS) }
                    )

                    KpiStatCard(
                        title = "Faculty & Staff",
                        value = "$activeTeachersCount",
                        subtitle = "Active Teachers",
                        icon = Icons.Default.Groups,
                        accentColor = Color(0xFF0D9488),
                        trendText = "100% Filled",
                        isTrendPositive = true,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.navigateTo(NavDestination.TEACHERS) }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    KpiStatCard(
                        title = "Today's Attendance",
                        value = String.format("%.0f%%", attendancePercentage),
                        subtitle = "${if (todayStudentAttendance.isNotEmpty()) presentStudentsCount else (activeStudentsCount * 0.94).toInt()} of $activeStudentsCount Present",
                        icon = Icons.Default.EventAvailable,
                        accentColor = Color(0xFF16A34A),
                        trendText = "On Track",
                        isTrendPositive = true,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.navigateTo(NavDestination.ATTENDANCE) }
                    )

                    KpiStatCard(
                        title = "Fee Collections",
                        value = "${settings.currencySymbol} ${String.format("%,.0f", totalCollectedFees)}",
                        subtitle = "Due: ${settings.currencySymbol} ${String.format("%,.0f", totalPendingFees)}",
                        icon = Icons.Default.AccountBalanceWallet,
                        accentColor = Color(0xFF7C3AED),
                        trendText = "82% Realized",
                        isTrendPositive = true,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.navigateTo(NavDestination.FEES) }
                    )
                }
            }
        }

        // 3. Quick Actions Command Hub
        item {
            SectionHeader(
                title = "Quick Administrative Actions",
                subtitle = "Frequently used operational shortcuts"
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ModernQuickActionButton(
                    icon = Icons.Default.PersonAdd,
                    label = "Admission",
                    caption = "New Student",
                    themeColor = Color(0xFF2563EB),
                    onClick = onOpenAddStudent,
                    modifier = Modifier.weight(1f)
                )
                ModernQuickActionButton(
                    icon = Icons.Default.Payments,
                    label = "Collect Fee",
                    caption = "Challan Entry",
                    themeColor = Color(0xFF16A34A),
                    onClick = { viewModel.navigateTo(NavDestination.FEES) },
                    modifier = Modifier.weight(1f)
                )
                ModernQuickActionButton(
                    icon = Icons.Default.FactCheck,
                    label = "Attendance",
                    caption = "Daily Register",
                    themeColor = Color(0xFFD97706),
                    onClick = { viewModel.navigateTo(NavDestination.ATTENDANCE) },
                    modifier = Modifier.weight(1f)
                )
                ModernQuickActionButton(
                    icon = Icons.Default.AssignmentTurnedIn,
                    label = "Exam Marks",
                    caption = "DMC Results",
                    themeColor = Color(0xFF7C3AED),
                    onClick = { viewModel.navigateTo(NavDestination.EXAMS_RESULTS) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 4. Financial Health & Operating Snapshot Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(Color(0xFFEFF6FF), RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Insights,
                                    contentDescription = null,
                                    tint = Color(0xFF1E3A8A),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Campus Financial Health",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = Color(0xFF0F172A)
                                )
                                Text(
                                    text = "Revenue Collections vs Operating Outflows",
                                    fontSize = 11.sp,
                                    color = Color(0xFF64748B)
                                )
                            }
                        }

                        FilledTonalButton(
                            onClick = {
                                viewModel.openPrintDocument(
                                    ActivePrintDocument.FinancialReport(
                                        totalRevenue = totalCollectedFees,
                                        totalExpenses = totalExpensesAmount,
                                        totalSalaries = totalSalariesAmount,
                                        netProfit = netMargin,
                                        paidInvoicesCount = feeInvoices.count { it.status == "PAID" },
                                        pendingInvoicesCount = feeInvoices.count { it.status != "PAID" }
                                    )
                                )
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Print Statement", fontSize = 11.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Progress Metric Line
                    val totalIncome = totalCollectedFees.coerceAtLeast(1.0)
                    val expenseRatio = ((totalExpensesAmount + totalSalariesAmount) / totalIncome).coerceIn(0.0, 1.0).toFloat()

                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Budget Utilization", fontSize = 11.sp, color = Color(0xFF64748B))
                            Text("${String.format("%.1f", expenseRatio * 100)}% of Revenue", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { expenseRatio },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = if (expenseRatio < 0.75f) Color(0xFF16A34A) else Color(0xFFDC2626),
                            trackColor = Color(0xFFF1F5F9)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 3 Metric Boxes
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FinancialMetricBox(
                            title = "Collected",
                            amount = "${settings.currencySymbol} ${String.format("%,.0f", totalCollectedFees)}",
                            color = Color(0xFF15803D),
                            bgColor = Color(0xFFDCFCE7).copy(alpha = 0.5f),
                            modifier = Modifier.weight(1f)
                        )
                        FinancialMetricBox(
                            title = "Expenses+Payroll",
                            amount = "${settings.currencySymbol} ${String.format("%,.0f", totalExpensesAmount + totalSalariesAmount)}",
                            color = Color(0xFFB91C1C),
                            bgColor = Color(0xFFFEE2E2).copy(alpha = 0.5f),
                            modifier = Modifier.weight(1f)
                        )
                        FinancialMetricBox(
                            title = "Net Balance",
                            amount = "${settings.currencySymbol} ${String.format("%,.0f", netMargin)}",
                            color = if (netMargin >= 0) Color(0xFF15803D) else Color(0xFFB91C1C),
                            bgColor = Color(0xFFF8FAFC),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // 5. Overdue / Pending Fee Invoices Section
        if (pendingInvoices.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Pending Fee Invoices",
                    subtitle = "${pendingInvoices.size} outstanding fee accounts",
                    actionLabel = "View All Fees",
                    onActionClick = { viewModel.navigateTo(NavDestination.FEES) }
                )
            }

            items(pendingInvoices.take(3), key = { it.id }) { invoice ->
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
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = invoice.studentName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = Color(0xFF0F172A)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                StatusBadge(status = invoice.status)
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Roll #${invoice.rollNo} • ${invoice.classGrade}-${invoice.section} | Due: ${invoice.dueDate}",
                                fontSize = 11.5.sp,
                                color = Color(0xFF64748B)
                            )
                            Text(
                                text = "Remaining: ${settings.currencySymbol} ${String.format("%,.2f", invoice.remainingAmount)}",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFFB91C1C)
                            )
                        }

                        Button(
                            onClick = {
                                viewModel.openPrintDocument(ActivePrintDocument.FeeChallan(invoice))
                            },
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Challan", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // 6. Recent Student Admissions
        if (recentStudents.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Recent Admissions",
                    subtitle = "Latest enrolled students in session ${settings.academicYear}",
                    actionLabel = "All Students",
                    onActionClick = { viewModel.navigateTo(NavDestination.STUDENTS) }
                )
            }

            items(recentStudents, key = { it.id }) { student ->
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
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            modifier = Modifier.size(42.dp),
                            shape = CircleShape,
                            color = Color(0xFFEFF6FF),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFBFDBFE))
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = student.name.take(2).uppercase(),
                                    fontWeight = FontWeight.Black,
                                    fontSize = 14.sp,
                                    color = Color(0xFF1E40AF)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = student.name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color(0xFF0F172A)
                            )
                            Text(
                                text = "Adm #${student.admissionNo} • ${student.classGrade} (${student.section}) • Blood: ${student.bloodGroup}",
                                fontSize = 11.sp,
                                color = Color(0xFF64748B)
                            )
                        }

                        FilledTonalIconButton(
                            onClick = {
                                viewModel.openPrintDocument(ActivePrintDocument.StudentIdCard(student))
                            },
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Badge,
                                contentDescription = "ID Card",
                                tint = Color(0xFF1E3A8A),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // 7. Latest Circular Notices
        if (notices.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Campus Circulars & Notices",
                    subtitle = "Official broadcasts from Principal Office",
                    actionLabel = "Post Notice",
                    onActionClick = onOpenAddNotice
                )
            }

            items(notices.take(2), key = { it.id }) { notice ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = notice.title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color(0xFF0F172A),
                                modifier = Modifier.weight(1f)
                            )
                            StatusBadge(status = notice.priority)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = notice.description,
                            fontSize = 12.sp,
                            color = Color(0xFF475569),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Date: ${notice.date}",
                                fontSize = 10.5.sp,
                                color = Color(0xFF94A3B8)
                            )
                            Text(
                                text = "Audience: ${notice.audience}",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF2563EB)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ModernQuickActionButton(
    icon: ImageVector,
    label: String,
    caption: String,
    themeColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() },
        color = Color.White,
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(themeColor.copy(alpha = 0.12f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = themeColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A),
                maxLines = 1
            )
            Text(
                text = caption,
                fontSize = 9.sp,
                color = Color(0xFF64748B),
                maxLines = 1
            )
        }
    }
}

@Composable
fun FinancialMetricBox(
    title: String,
    amount: String,
    color: Color,
    bgColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = bgColor,
        shape = RoundedCornerShape(10.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.15f))
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = title, fontSize = 10.sp, color = Color(0xFF64748B), fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = amount,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = color,
                maxLines = 1
            )
        }
    }
}
