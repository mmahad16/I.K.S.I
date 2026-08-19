package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.SalaryRecordEntity
import com.example.data.model.TeacherEntity
import com.example.ui.components.ConfirmDialog
import com.example.ui.components.StatusBadge
import com.example.ui.viewmodel.ActivePrintDocument
import com.example.ui.viewmodel.SchoolViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun SalaryPayrollScreen(
    viewModel: SchoolViewModel,
    modifier: Modifier = Modifier
) {
    val salaries by viewModel.salaries.collectAsState()
    val teachers by viewModel.teachers.collectAsState()
    val settings by viewModel.settings.collectAsState()

    var isGenerateOpen by remember { mutableStateOf(false) }
    var salaryToDelete by remember { mutableStateOf<SalaryRecordEntity?>(null) }

    val totalPayrollDisbursed = salaries.filter { it.status == "PAID" }.sumOf { it.netSalary }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { isGenerateOpen = true },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Generate Payslip", tint = Color.White)
            }
        }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // Payroll Summary Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Disbursed Payroll", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                        Text(
                            "${settings.currencySymbol} ${String.format("%.2f", totalPayrollDisbursed)}",
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp,
                            color = Color(0xFF15803D)
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Active Faculty Payslips", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                        Text(
                            "${salaries.size} Staff",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Staff Salary Register",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (salaries.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No payslips generated yet. Tap + to generate.", color = MaterialTheme.colorScheme.outline)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(salaries, key = { it.id }) { salary ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(salary.teacherName, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        Text("${salary.designation} • ${salary.monthYear}", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                                    }
                                    StatusBadge(status = salary.status)
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFFF8FAFC), RoundedCornerShape(6.dp))
                                        .padding(8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text("Basic Pay", fontSize = 10.sp, color = Color.Gray)
                                        Text("${settings.currencySymbol} ${salary.basicPay.toInt()}", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                    }
                                    Column {
                                        Text("Allowances", fontSize = 10.sp, color = Color.Gray)
                                        Text("+${settings.currencySymbol} ${(salary.medicalAllowance + salary.transportAllowance + salary.houseRentAllowance).toInt()}", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = Color(0xFF15803D))
                                    }
                                    Column {
                                        Text("Deductions", fontSize = 10.sp, color = Color.Gray)
                                        Text("-${settings.currencySymbol} ${(salary.taxDeduction + salary.leaveDeduction).toInt()}", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = Color(0xFFB91C1C))
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("Net Salary", fontSize = 10.sp, color = Color.Gray)
                                        Text("${settings.currencySymbol} ${salary.netSalary.toInt()}", fontWeight = FontWeight.Black, fontSize = 13.sp, color = Color(0xFF1E3A8A))
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Button(
                                        onClick = {
                                            viewModel.openPrintDocument(ActivePrintDocument.SalarySlip(salary))
                                        },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Print Payslip", fontSize = 11.sp)
                                    }

                                    IconButton(onClick = { salaryToDelete = salary }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (isGenerateOpen) {
        GeneratePayslipDialog(
            teachers = teachers,
            currency = settings.currencySymbol,
            onDismiss = { isGenerateOpen = false },
            onSave = { newSalary ->
                viewModel.saveSalary(newSalary)
                isGenerateOpen = false
            }
        )
    }

    if (salaryToDelete != null) {
        ConfirmDialog(
            title = "Delete Salary Record?",
            message = "Remove payslip #${salaryToDelete!!.payslipNo} for ${salaryToDelete!!.teacherName}?",
            confirmLabel = "Delete",
            onConfirm = {
                viewModel.deleteSalary(salaryToDelete!!)
                salaryToDelete = null
            },
            onDismiss = { salaryToDelete = null }
        )
    }
}

@Composable
fun GeneratePayslipDialog(
    teachers: List<TeacherEntity>,
    currency: String,
    onDismiss: () -> Unit,
    onSave: (SalaryRecordEntity) -> Unit
) {
    var selectedTeacher by remember { mutableStateOf(teachers.firstOrNull()) }
    var monthYear by remember { mutableStateOf("August 2026") }
    var basicPay by remember(selectedTeacher) { mutableStateOf(selectedTeacher?.salaryTier?.toString() ?: "60000") }
    var medicalAllowance by remember { mutableStateOf("4000") }
    var transportAllowance by remember { mutableStateOf("3000") }
    var houseRentAllowance by remember { mutableStateOf("8000") }
    var taxDeduction by remember { mutableStateOf("2500") }
    var leaveDeduction by remember { mutableStateOf("0") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp), shape = RoundedCornerShape(16.dp)) {
            Column(modifier = Modifier.padding(20.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Generate Faculty Payslip", fontWeight = FontWeight.Bold, fontSize = 16.sp)

                if (teachers.isNotEmpty()) {
                    Text("Select Faculty Member:", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    teachers.take(4).forEach { t ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedTeacher?.id == t.id,
                                onClick = { selectedTeacher = t }
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("${t.name} (${t.designation})", fontSize = 12.sp)
                        }
                    }
                }

                OutlinedTextField(value = monthYear, onValueChange = { monthYear = it }, label = { Text("Salary Month") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = basicPay, onValueChange = { basicPay = it }, label = { Text("Basic Pay ($currency)") }, modifier = Modifier.fillMaxWidth())

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = medicalAllowance, onValueChange = { medicalAllowance = it }, label = { Text("Medical Allowance") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = transportAllowance, onValueChange = { transportAllowance = it }, label = { Text("Transport Allowance") }, modifier = Modifier.weight(1f))
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = houseRentAllowance, onValueChange = { houseRentAllowance = it }, label = { Text("House Rent (HRA)") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = taxDeduction, onValueChange = { taxDeduction = it }, label = { Text("Income Tax") }, modifier = Modifier.weight(1f))
                }

                OutlinedTextField(value = leaveDeduction, onValueChange = { leaveDeduction = it }, label = { Text("Unpaid Leave Deduction") }, modifier = Modifier.fillMaxWidth())

                Spacer(modifier = Modifier.height(10.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = {
                        val t = selectedTeacher
                        if (t != null) {
                            val bp = basicPay.toDoubleOrNull() ?: 0.0
                            val med = medicalAllowance.toDoubleOrNull() ?: 0.0
                            val tr = transportAllowance.toDoubleOrNull() ?: 0.0
                            val hra = houseRentAllowance.toDoubleOrNull() ?: 0.0
                            val tax = taxDeduction.toDoubleOrNull() ?: 0.0
                            val lvd = leaveDeduction.toDoubleOrNull() ?: 0.0
                            val net = bp + med + tr + hra - tax - lvd

                            onSave(
                                SalaryRecordEntity(
                                    id = "sal_${System.currentTimeMillis()}",
                                    payslipNo = "PS-${(1000..9999).random()}",
                                    teacherId = t.id,
                                    teacherName = t.name,
                                    designation = t.designation,
                                    monthYear = monthYear,
                                    basicPay = bp,
                                    medicalAllowance = med,
                                    transportAllowance = tr,
                                    houseRentAllowance = hra,
                                    taxDeduction = tax,
                                    leaveDeduction = lvd,
                                    netSalary = net,
                                    paymentDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()),
                                    status = "PAID"
                                )
                            )
                        }
                    }) { Text("Issue Payslip") }
                }
            }
        }
    }
}
