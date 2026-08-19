package com.example.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.ui.components.*
import com.example.ui.viewmodel.ActivePrintDocument
import com.example.ui.viewmodel.SchoolViewModel

@Composable
fun ReportsScreen(
    viewModel: SchoolViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val settings by viewModel.settings.collectAsState()
    val students by viewModel.students.collectAsState()
    val teachers by viewModel.teachers.collectAsState()
    val feeInvoices by viewModel.feeInvoices.collectAsState()
    val expenses by viewModel.expenses.collectAsState()
    val salaries by viewModel.salaries.collectAsState()
    val examMarks by viewModel.examMarks.collectAsState()
    val attendance by viewModel.attendance.collectAsState()

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf("Financial Statement", "Attendance Analytics", "Academic Results")

    // Calculations
    val totalRevenue = feeInvoices.sumOf { it.paidAmount }
    val totalExpenses = expenses.sumOf { it.amount }
    val totalSalaries = salaries.filter { it.status == "PAID" }.sumOf { it.netSalary }
    val netMargin = totalRevenue - (totalExpenses + totalSalaries)
    val totalInvoicesCount = feeInvoices.size
    val paidInvoicesCount = feeInvoices.count { it.status == "PAID" }
    val collectionRate = if (totalInvoicesCount > 0) (paidInvoicesCount.toDouble() / totalInvoicesCount) * 100.0 else 0.0

    val studentAtt = attendance.filter { it.entityType == "STUDENT" }
    val overallStudentAttRate = if (studentAtt.isNotEmpty()) {
        (studentAtt.count { it.status == "PRESENT" || it.status == "LATE" }.toDouble() / studentAtt.size) * 100.0
    } else 0.0

    val passMarksCount = examMarks.count { it.grade != "FAIL" }
    val totalMarksCount = examMarks.size
    val academicPassRate = if (totalMarksCount > 0) (passMarksCount.toDouble() / totalMarksCount) * 100.0 else 0.0

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        TabRow(selectedTabIndex = selectedTabIndex) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTabIndex == index,
                    onClick = { selectedTabIndex = index },
                    text = { Text(title, fontWeight = FontWeight.Bold, fontSize = 11.sp) }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        when (selectedTabIndex) {
            0 -> {
                // Financial Reports
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Income & Expenditure", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Button(
                                        onClick = {
                                            viewModel.openPrintDocument(
                                                ActivePrintDocument.FinancialReport(
                                                    totalRevenue = totalRevenue,
                                                    totalExpenses = totalExpenses,
                                                    totalSalaries = totalSalaries,
                                                    netProfit = netMargin,
                                                    paidInvoicesCount = paidInvoicesCount,
                                                    pendingInvoicesCount = feeInvoices.count { it.status != "PAID" }
                                                )
                                            )
                                        },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Print Report", fontSize = 11.sp)
                                    }
                                }

                                Divider(color = MaterialTheme.colorScheme.outlineVariant)

                                ReportItemRow("Total Fee Inflow", totalRevenue, settings.currencySymbol, Color(0xFF15803D))
                                ReportItemRow("Operating Campus Expenses", totalExpenses, settings.currencySymbol, Color(0xFFB91C1C))
                                ReportItemRow("Faculty Payroll Outflow", totalSalaries, settings.currencySymbol, Color(0xFFB91C1C))

                                Divider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline)

                                ReportItemRow(
                                    label = "Net Operating Surplus",
                                    amount = netMargin,
                                    currency = settings.currencySymbol,
                                    color = if (netMargin >= 0) Color(0xFF15803D) else Color(0xFFB91C1C),
                                    isBold = true
                                )
                            }
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            KpiCard(
                                title = "Collection Rate",
                                value = String.format("%.0f%%", collectionRate),
                                subtitle = "$paidInvoicesCount / $totalInvoicesCount Invoices",
                                icon = Icons.Default.ReceiptLong,
                                iconBgColor = Color(0xFFEFF6FF),
                                iconColor = Color(0xFF2563EB),
                                modifier = Modifier.weight(1f)
                            )
                            KpiCard(
                                title = "Outstanding",
                                value = "${settings.currencySymbol} ${String.format("%.0f", feeInvoices.filter { it.status != "PAID" }.sumOf { it.remainingAmount })}",
                                subtitle = "Unpaid Dues",
                                icon = Icons.Default.Warning,
                                iconBgColor = Color(0xFFFEE2E2),
                                iconColor = Color(0xFFB91C1C),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            1 -> {
                // Attendance Analytics
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Student Attendance Efficiency", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text("Overall System Rate: ${String.format("%.1f%%", overallStudentAttRate)}", fontSize = 13.sp, color = Color(0xFF15803D), fontWeight = FontWeight.Bold)

                                LinearProgressIndicator(
                                    progress = { (overallStudentAttRate / 100.0).toFloat().coerceIn(0f, 1f) },
                                    modifier = Modifier.fillMaxWidth().height(10.dp),
                                    color = Color(0xFF15803D),
                                    trackColor = Color(0xFFDCFCE7)
                                )

                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Total Records Logged: ${studentAtt.size}", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                            }
                        }
                    }
                }
            }

            2 -> {
                // Academic Analytics
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Academic Pass Performance", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text("Overall Success Rate: ${String.format("%.1f%%", academicPassRate)}", fontSize = 13.sp, color = Color(0xFF2563EB), fontWeight = FontWeight.Bold)

                                LinearProgressIndicator(
                                    progress = { (academicPassRate / 100.0).toFloat().coerceIn(0f, 1f) },
                                    modifier = Modifier.fillMaxWidth().height(10.dp),
                                    color = Color(0xFF2563EB),
                                    trackColor = Color(0xFFEFF6FF)
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("A+ Grade: ${examMarks.count { it.grade == "A+" }}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF15803D))
                                    Text("A Grade: ${examMarks.count { it.grade == "A" }}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2563EB))
                                    Text("B Grade: ${examMarks.count { it.grade == "B" }}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD97706))
                                    Text("Fail: ${examMarks.count { it.grade == "FAIL" }}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFB91C1C))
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
fun ReportItemRow(label: String, amount: Double, currency: String, color: Color, isBold: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 13.sp, fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal)
        Text(
            "$currency ${String.format("%.2f", amount)}",
            fontSize = 13.sp,
            fontWeight = if (isBold) FontWeight.Black else FontWeight.SemiBold,
            color = color
        )
    }
}
