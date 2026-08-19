package com.example.ui.components

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.*
import com.example.ui.viewmodel.ActivePrintDocument

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrintableDocumentViewer(
    activeDoc: ActivePrintDocument,
    settings: SchoolSettingsEntity,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = when (activeDoc) {
                                is ActivePrintDocument.FeeChallan -> "Print Fee Challan (3-Copy)"
                                is ActivePrintDocument.PaymentReceipt -> "Print Official Payment Receipt"
                                is ActivePrintDocument.StudentIdCard -> "Print Student ID Card"
                                is ActivePrintDocument.TeacherAppointment -> "Print Faculty Appointment Letter"
                                is ActivePrintDocument.DmcResultCard -> "Print Examination DMC"
                                is ActivePrintDocument.SalarySlip -> "Print Faculty Payslip"
                                is ActivePrintDocument.CredentialsSlip -> "Print Login Credentials Slip"
                                is ActivePrintDocument.FinancialReport -> "Print Financial Statement"
                            },
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Close")
                        }
                    },
                    actions = {
                        IconButton(onClick = {
                            shareDocumentText(context, activeDoc, settings)
                        }) {
                            Icon(Icons.Default.Share, contentDescription = "Share Document")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(Color(0xFFE2E8F0))
                    .verticalScroll(rememberScrollState()),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    when (activeDoc) {
                        is ActivePrintDocument.FeeChallan -> {
                            FeeChallanPrintLayout(invoice = activeDoc.invoice, settings = settings)
                        }
                        is ActivePrintDocument.PaymentReceipt -> {
                            FeeReceiptPrintLayout(invoice = activeDoc.invoice, settings = settings)
                        }
                        is ActivePrintDocument.StudentIdCard -> {
                            StudentIdCardPrintLayout(student = activeDoc.student, settings = settings)
                        }
                        is ActivePrintDocument.TeacherAppointment -> {
                            TeacherAppointmentPrintLayout(teacher = activeDoc.teacher, settings = settings)
                        }
                        is ActivePrintDocument.DmcResultCard -> {
                            DmcResultCardPrintLayout(
                                student = activeDoc.student,
                                term = activeDoc.term,
                                marks = activeDoc.marks,
                                settings = settings
                            )
                        }
                        is ActivePrintDocument.SalarySlip -> {
                            SalarySlipPrintLayout(salary = activeDoc.salary, settings = settings)
                        }
                        is ActivePrintDocument.CredentialsSlip -> {
                            CredentialsSlipPrintLayout(account = activeDoc.account, settings = settings)
                        }
                        is ActivePrintDocument.FinancialReport -> {
                            FinancialReportPrintLayout(report = activeDoc, settings = settings)
                        }
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------
// 1. THREE-PART PRINTABLE FEE CHALLAN
// ----------------------------------------------------
@Composable
fun FeeChallanPrintLayout(
    invoice: FeeInvoiceEntity,
    settings: SchoolSettingsEntity
) {
    val copies = listOf("BANK COPY", "SCHOOL COPY", "STUDENT COPY")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(8.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        copies.forEachIndexed { index, copyTitle ->
            SingleChallanCopy(copyTitle = copyTitle, invoice = invoice, settings = settings)
            if (index < copies.size - 1) {
                Divider(
                    color = Color.LightGray,
                    thickness = 1.dp,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
fun SingleChallanCopy(
    copyTitle: String,
    invoice: FeeInvoiceEntity,
    settings: SchoolSettingsEntity
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFF1E3A8A), RoundedCornerShape(6.dp))
            .padding(12.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = settings.schoolName,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color(0xFF1E3A8A)
                )
                Text(
                    text = "Reg: ${settings.registrationNo} | ${settings.phone}",
                    fontSize = 9.sp,
                    color = Color.DarkGray
                )
            }
            Surface(
                color = Color(0xFF1E3A8A),
                shape = RoundedCornerShape(4.dp)
            ) {
                Text(
                    text = copyTitle,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Challan Details
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFF8FAFC), RoundedCornerShape(4.dp))
                .padding(6.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("Challan No: ${invoice.invoiceNo}", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                Text("Student: ${invoice.studentName} (Roll: ${invoice.rollNo})", fontSize = 10.sp)
                Text("Class: ${invoice.classGrade} - ${invoice.section}", fontSize = 10.sp)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("Month: ${invoice.monthYear}", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                Text("Due Date: ${invoice.dueDate}", fontSize = 10.sp, color = Color(0xFFB91C1C))
                Text("Status: ${invoice.status}", fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Fee Breakdown Table
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(0.5.dp, Color.LightGray)
        ) {
            FeeRowItem("Tuition Fee", invoice.tuitionFee, settings.currencySymbol)
            if (invoice.transportFee > 0) FeeRowItem("Transport Fee", invoice.transportFee, settings.currencySymbol)
            if (invoice.examFee > 0) FeeRowItem("Exam & Assessment Fee", invoice.examFee, settings.currencySymbol)
            if (invoice.labFee > 0) FeeRowItem("Science / IT Lab Fee", invoice.labFee, settings.currencySymbol)
            if (invoice.admissionFee > 0) FeeRowItem("Admission / Annual Charges", invoice.admissionFee, settings.currencySymbol)
            if (invoice.fine > 0) FeeRowItem("Late Payment Surcharge", invoice.fine, settings.currencySymbol)
            if (invoice.discount > 0) FeeRowItem("Scholarship / Concession (-)", -invoice.discount, settings.currencySymbol)

            Divider(color = Color.DarkGray, thickness = 1.dp)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFEFF6FF))
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("TOTAL PAYABLE", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF1E3A8A))
                Text(
                    "${settings.currencySymbol} ${String.format("%.2f", invoice.totalAmount)}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    color = Color(0xFF1E3A8A)
                )
            }
            if (invoice.paidAmount > 0) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Paid Amount", fontSize = 10.sp, color = Color(0xFF15803D))
                    Text(
                        "${settings.currencySymbol} ${String.format("%.2f", invoice.paidAmount)}",
                        fontSize = 10.sp,
                        color = Color(0xFF15803D),
                        fontFamily = FontFamily.Monospace
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Remaining Balance", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFFB91C1C))
                    Text(
                        "${settings.currencySymbol} ${String.format("%.2f", invoice.remainingAmount)}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFB91C1C),
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Barcode & Stamp Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            BarcodeSimulation(code = invoice.invoiceNo)

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .width(90.dp)
                        .height(35.dp)
                        .border(1.dp, Color.Gray, RoundedCornerShape(4.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Bank / Cashier Stamp", fontSize = 8.sp, color = Color.Gray, textAlign = TextAlign.Center)
                }
                Text("Authorized Signature", fontSize = 8.sp, color = Color.DarkGray)
            }
        }
    }
}

@Composable
fun FeeRowItem(label: String, amount: Double, currency: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 10.sp, color = Color.DarkGray)
        Text(
            "$currency ${String.format("%.2f", amount)}",
            fontSize = 10.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Medium
        )
    }
}

// ----------------------------------------------------
// 2. PRINTABLE STUDENT ID CARD
// ----------------------------------------------------
@Composable
fun StudentIdCardPrintLayout(
    student: StudentEntity,
    settings: SchoolSettingsEntity
) {
    Column(
        modifier = Modifier
            .widthIn(max = 360.dp)
            .background(Color.White, RoundedCornerShape(12.dp))
            .border(2.dp, Color(0xFF1E3A8A), RoundedCornerShape(12.dp))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // ID Card Header
        Text(
            text = settings.schoolName.uppercase(),
            fontWeight = FontWeight.Black,
            fontSize = 14.sp,
            color = Color(0xFF1E3A8A),
            textAlign = TextAlign.Center
        )
        Text(
            text = "STUDENT IDENTITY CARD",
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = Color(0xFFD97706),
            letterSpacing = 1.sp
        )
        Text(
            text = "Session: ${settings.academicYear}",
            fontSize = 9.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Student Photo Placeholder & Badges
        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(CircleShape)
                .background(Color(0xFFEFF6FF))
                .border(2.dp, Color(0xFF2563EB), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = "Student Photo",
                tint = Color(0xFF2563EB),
                modifier = Modifier.size(48.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = student.name,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = Color(0xFF0F172A)
        )
        Text(
            text = "${student.classGrade} - Section ${student.section}",
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            color = Color(0xFF2563EB)
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Details Grid
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFF8FAFC), RoundedCornerShape(8.dp))
                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(8.dp))
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            IdCardDetailRow("Roll Number", student.rollNo)
            IdCardDetailRow("Admission No", student.admissionNo)
            IdCardDetailRow("Father's Name", student.fatherName)
            IdCardDetailRow("Blood Group", student.bloodGroup)
            IdCardDetailRow("Emergency Phone", student.emergencyContact)
            IdCardDetailRow("Address", student.address)
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Barcode & Principal Signature
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            BarcodeSimulation(code = student.admissionNo)

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .width(80.dp)
                        .height(1.dp)
                        .background(Color.DarkGray)
                )
                Text("Principal Signature", fontSize = 9.sp, color = Color.DarkGray)
            }
        }
    }
}

@Composable
fun IdCardDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 10.sp, color = Color.Gray)
        Text(
            text = value,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF1E293B)
        )
    }
}

// ----------------------------------------------------
// 3. PRINTABLE DETAILED MARKS CERTIFICATE (DMC)
// ----------------------------------------------------
@Composable
fun DmcResultCardPrintLayout(
    student: StudentEntity,
    term: ExamTermEntity,
    marks: List<ExamMarkEntity>,
    settings: SchoolSettingsEntity
) {
    val totalObtained = marks.sumOf { it.totalMarks }
    val totalMax = marks.sumOf { it.maxMarks }.coerceAtLeast(1.0)
    val percentage = (totalObtained / totalMax) * 100.0

    val overallGrade = when {
        percentage >= settings.gradeAPlusThreshold -> "A+"
        percentage >= settings.gradeAThreshold -> "A"
        percentage >= settings.gradeBThreshold -> "B"
        percentage >= settings.gradeCThreshold -> "C"
        percentage >= settings.gradeDThreshold -> "D"
        else -> "FAIL"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(8.dp))
            .border(2.dp, Color(0xFF1E3A8A), RoundedCornerShape(8.dp))
            .padding(16.dp)
    ) {
        FormalPrintHeader(
            settings = settings,
            documentTitle = "DETAILED MARKS CERTIFICATE (DMC)"
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Student & Exam Meta Info
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFF1F5F9), RoundedCornerShape(6.dp))
                .padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("Candidate: ${student.name}", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Text("Father's Name: ${student.fatherName}", fontSize = 10.sp)
                Text("Roll No: ${student.rollNo} | Adm No: ${student.admissionNo}", fontSize = 10.sp)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("Exam: ${term.title}", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF1E3A8A))
                Text("Class: ${student.classGrade} (${student.section})", fontSize = 10.sp)
                Text("Session: ${settings.academicYear}", fontSize = 10.sp)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Marks Table Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF1E3A8A))
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            Text("Subject", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 10.sp, modifier = Modifier.weight(2f))
            Text("Theory", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 10.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
            Text("Prac", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 10.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
            Text("Total", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 10.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
            Text("Max", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 10.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
            Text("Grade", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 10.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
        }

        // Marks Rows
        marks.forEachIndexed { index, mark ->
            val bg = if (index % 2 == 0) Color.White else Color(0xFFF8FAFC)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(bg)
                    .padding(horizontal = 8.dp, vertical = 5.dp)
            ) {
                Text(mark.subjectTitle, fontSize = 10.sp, modifier = Modifier.weight(2f), fontWeight = FontWeight.Medium)
                Text(mark.theoryMarks.toString(), fontSize = 10.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                Text(mark.practicalMarks.toString(), fontSize = 10.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                Text(mark.totalMarks.toString(), fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                Text(mark.maxMarks.toString(), fontSize = 10.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                Text(mark.grade, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2563EB), modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
            }
            Divider(color = Color.LightGray, thickness = 0.5.dp)
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Summary Results Box
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFEFF6FF), RoundedCornerShape(6.dp))
                .border(1.dp, Color(0xFF93C5FD), RoundedCornerShape(6.dp))
                .padding(10.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Obtained Marks", fontSize = 10.sp, color = Color.Gray)
                Text("${totalObtained.toInt()} / ${totalMax.toInt()}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Percentage", fontSize = 10.sp, color = Color.Gray)
                Text(String.format("%.1f%%", percentage), fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF15803D))
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Final Grade", fontSize = 10.sp, color = Color.Gray)
                Text(overallGrade, fontWeight = FontWeight.Black, fontSize = 16.sp, color = Color(0xFF1E3A8A))
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Result Status", fontSize = 10.sp, color = Color.Gray)
                Text(if (overallGrade != "FAIL") "PASSED" else "NEEDS RE-APPEAR", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = if (overallGrade != "FAIL") Color(0xFF15803D) else Color(0xFFB91C1C))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Signatures
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(modifier = Modifier.width(90.dp).height(1.dp).background(Color.DarkGray))
                Text("Class Teacher", fontSize = 9.sp, color = Color.DarkGray)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(modifier = Modifier.width(90.dp).height(1.dp).background(Color.DarkGray))
                Text("Exam Controller", fontSize = 9.sp, color = Color.DarkGray)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(modifier = Modifier.width(90.dp).height(1.dp).background(Color.DarkGray))
                Text("Principal Stamp", fontSize = 9.sp, color = Color.DarkGray)
            }
        }
    }
}

// ----------------------------------------------------
// 4. PRINTABLE FACULTY SALARY PAYSLIP
// ----------------------------------------------------
@Composable
fun SalarySlipPrintLayout(
    salary: SalaryRecordEntity,
    settings: SchoolSettingsEntity
) {
    val totalAllowances = salary.medicalAllowance + salary.transportAllowance + salary.houseRentAllowance
    val totalDeductions = salary.taxDeduction + salary.leaveDeduction
    val grossSalary = salary.basicPay + totalAllowances

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(8.dp))
            .border(2.dp, Color(0xFF1E3A8A), RoundedCornerShape(8.dp))
            .padding(16.dp)
    ) {
        FormalPrintHeader(
            settings = settings,
            documentTitle = "STAFF SALARY PAYSLIP"
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Employee Info
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFF8FAFC), RoundedCornerShape(6.dp))
                .padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("Payslip No: ${salary.payslipNo}", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                Text("Employee: ${salary.teacherName}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Text("Designation: ${salary.designation}", fontSize = 10.sp)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("Month: ${salary.monthYear}", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color(0xFF1E3A8A))
                Text("Status: ${salary.status}", fontSize = 10.sp, color = Color(0xFF15803D), fontWeight = FontWeight.Bold)
                Text("Payment Date: ${salary.paymentDate}", fontSize = 10.sp)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Earnings vs Deductions Grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Earnings Column
            Column(
                modifier = Modifier
                    .weight(1f)
                    .border(1.dp, Color.LightGray, RoundedCornerShape(4.dp))
            ) {
                Surface(
                    color = Color(0xFF1E3A8A),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "EARNINGS",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(6.dp),
                        textAlign = TextAlign.Center
                    )
                }
                SalaryLineItem("Basic Pay", salary.basicPay, settings.currencySymbol)
                SalaryLineItem("Medical Allowance", salary.medicalAllowance, settings.currencySymbol)
                SalaryLineItem("Transport Allowance", salary.transportAllowance, settings.currencySymbol)
                SalaryLineItem("House Rent (HRA)", salary.houseRentAllowance, settings.currencySymbol)
                Divider(color = Color.DarkGray)
                SalaryLineItem("Gross Salary", grossSalary, settings.currencySymbol, isBold = true)
            }

            // Deductions Column
            Column(
                modifier = Modifier
                    .weight(1f)
                    .border(1.dp, Color.LightGray, RoundedCornerShape(4.dp))
            ) {
                Surface(
                    color = Color(0xFFB91C1C),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "DEDUCTIONS",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(6.dp),
                        textAlign = TextAlign.Center
                    )
                }
                SalaryLineItem("Income Tax", salary.taxDeduction, settings.currencySymbol)
                SalaryLineItem("Leave Deduction", salary.leaveDeduction, settings.currencySymbol)
                Spacer(modifier = Modifier.height(40.dp))
                Divider(color = Color.DarkGray)
                SalaryLineItem("Total Deductions", totalDeductions, settings.currencySymbol, isBold = true)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Net Pay Banner
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFEFF6FF), RoundedCornerShape(6.dp))
                .padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("NET SALARY PAYABLE", fontWeight = FontWeight.Black, fontSize = 13.sp, color = Color(0xFF1E3A8A))
            Text(
                "${settings.currencySymbol} ${String.format("%.2f", salary.netSalary)}",
                fontWeight = FontWeight.Black,
                fontSize = 16.sp,
                fontFamily = FontFamily.Monospace,
                color = Color(0xFF15803D)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Signatures
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(modifier = Modifier.width(90.dp).height(1.dp).background(Color.DarkGray))
                Text("Employee Signature", fontSize = 9.sp, color = Color.DarkGray)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(modifier = Modifier.width(90.dp).height(1.dp).background(Color.DarkGray))
                Text("Accounts Officer", fontSize = 9.sp, color = Color.DarkGray)
            }
        }
    }
}

@Composable
fun SalaryLineItem(label: String, amount: Double, currency: String, isBold: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 10.sp, fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal)
        Text(
            "$currency ${String.format("%.2f", amount)}",
            fontSize = 10.sp,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
            fontFamily = FontFamily.Monospace
        )
    }
}

// ----------------------------------------------------
// 5. PRINTABLE FINANCIAL STATEMENT REPORT
// ----------------------------------------------------
@Composable
fun FinancialReportPrintLayout(
    report: ActivePrintDocument.FinancialReport,
    settings: SchoolSettingsEntity
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(8.dp))
            .border(2.dp, Color(0xFF1E3A8A), RoundedCornerShape(8.dp))
            .padding(16.dp)
    ) {
        FormalPrintHeader(
            settings = settings,
            documentTitle = "EXECUTIVE FINANCIAL STATEMENT"
        )

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FinancialStatLine("Total Fee Revenue Collected", report.totalRevenue, settings.currencySymbol, Color(0xFF15803D))
                FinancialStatLine("Operational Campus Expenses", report.totalExpenses, settings.currencySymbol, Color(0xFFB91C1C))
                FinancialStatLine("Faculty & Staff Payroll", report.totalSalaries, settings.currencySymbol, Color(0xFFB91C1C))

                Divider(thickness = 1.dp, color = Color.Gray)

                FinancialStatLine(
                    "Net Operating Margin (Surplus / Deficit)",
                    report.netProfit,
                    settings.currencySymbol,
                    if (report.netProfit >= 0) Color(0xFF15803D) else Color(0xFFB91C1C),
                    isBold = true
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Settled Invoices", fontSize = 11.sp, color = Color.Gray)
                Text("${report.paidInvoicesCount}", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF15803D))
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Pending Invoices", fontSize = 11.sp, color = Color.Gray)
                Text("${report.pendingInvoicesCount}", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFFB91C1C))
            }
        }
    }
}

@Composable
fun FinancialStatLine(label: String, amount: Double, currency: String, color: Color, isBold: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 12.sp, fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal)
        Text(
            "$currency ${String.format("%.2f", amount)}",
            fontSize = 12.sp,
            fontWeight = if (isBold) FontWeight.Black else FontWeight.SemiBold,
            color = color,
            fontFamily = FontFamily.Monospace
        )
    }
}

@Composable
fun FeeReceiptPrintLayout(
    invoice: FeeInvoiceEntity,
    settings: SchoolSettingsEntity
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 500.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(Color(0xFF1E3A8A), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.School, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = settings.schoolName,
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        color = Color(0xFF1E3A8A)
                    )
                    Text(
                        text = settings.tagline,
                        fontSize = 10.sp,
                        color = Color(0xFF64748B)
                    )
                    Text(
                        text = "Official Fee Payment Receipt",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF15803D)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = Color(0xFFE2E8F0))
            Spacer(modifier = Modifier.height(10.dp))

            IdCardDetailRow("Receipt / Challan #", invoice.invoiceNo)
            IdCardDetailRow("Student Name", invoice.studentName)
            IdCardDetailRow("Roll Number", invoice.rollNo)
            IdCardDetailRow("Class & Section", "${invoice.classGrade} (${invoice.section})")
            IdCardDetailRow("Billing Month", invoice.monthYear)
            IdCardDetailRow("Payment Date", invoice.paymentDate.ifBlank { "Verified Today" })
            IdCardDetailRow("Payment Mode", invoice.paymentMethod.ifBlank { "Cash at Accounts" })

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                color = Color(0xFFF0FDF4),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, Color(0xFFBBF7D0)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("AMOUNT RECEIVED", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF166534))
                    Text(
                        "${settings.currencySymbol} ${String.format("%,.2f", invoice.paidAmount)}",
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        color = Color(0xFF15803D)
                    )
                }
            }

            if (invoice.remainingAmount > 0) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Remaining Balance Due", fontSize = 11.5.sp, color = Color(0xFFDC2626))
                    Text("${settings.currencySymbol} ${String.format("%,.2f", invoice.remainingAmount)}", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFFDC2626))
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(modifier = Modifier.width(100.dp).height(1.dp).background(Color(0xFF94A3B8)))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Accounts Officer", fontSize = 10.sp, color = Color(0xFF64748B))
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(modifier = Modifier.width(100.dp).height(1.dp).background(Color(0xFF94A3B8)))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Principal / Stamp", fontSize = 10.sp, color = Color(0xFF64748B))
                }
            }
        }
    }
}

@Composable
fun TeacherAppointmentPrintLayout(
    teacher: TeacherEntity,
    settings: SchoolSettingsEntity
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            // Letterhead
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = settings.schoolName,
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp,
                    color = Color(0xFF1E3A8A),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = settings.tagline,
                    fontSize = 11.sp,
                    color = Color(0xFF64748B),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Registration: ${settings.registrationNo} • Phone: ${settings.phone}",
                    fontSize = 10.sp,
                    color = Color(0xFF94A3B8)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = Color(0xFF1E3A8A), thickness = 2.dp)
            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Ref: INK/HR/2026-${teacher.empId}", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text("Date: ${teacher.joiningDate}", fontSize = 11.sp)
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "OFFICIAL LETTER OF APPOINTMENT",
                fontWeight = FontWeight.Black,
                fontSize = 14.sp,
                color = Color(0xFF0F172A),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Dear ${teacher.name},\n\nWe are pleased to offer you the position of ${teacher.designation} at ${settings.schoolName}. You will be assigned to handle academic courses in ${teacher.subjectsHandled} for ${teacher.assignedClass}.\n\nYour monthly gross remuneration is set at ${settings.currencySymbol} ${String.format("%,.0f", teacher.salaryTier)} along with standard academic and medical allowances.\n\nWe welcome you to our faculty team and look forward to your dedication towards maintaining the academic excellence of our institute.",
                fontSize = 12.5.sp,
                lineHeight = 20.sp,
                color = Color(0xFF334155)
            )

            Spacer(modifier = Modifier.height(30.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(modifier = Modifier.width(120.dp).height(1.dp).background(Color(0xFF0F172A)))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Appointee Signature", fontSize = 10.sp, color = Color(0xFF64748B))
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(modifier = Modifier.width(120.dp).height(1.dp).background(Color(0xFF0F172A)))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Director / Principal", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E3A8A))
                }
            }
        }
    }
}

// ----------------------------------------------------
// DOCUMENT SHARE HELPER (Text Format for print/share)
// ----------------------------------------------------
fun shareDocumentText(context: Context, doc: ActivePrintDocument, settings: SchoolSettingsEntity) {
    val text = when (doc) {
        is ActivePrintDocument.FeeChallan -> {
            """
            ==============================================
            ${settings.schoolName} - FEE CHALLAN
            Challan No: ${doc.invoice.invoiceNo}
            Student: ${doc.invoice.studentName} (Roll: ${doc.invoice.rollNo})
            Class: ${doc.invoice.classGrade} - ${doc.invoice.section}
            Month: ${doc.invoice.monthYear} | Due: ${doc.invoice.dueDate}
            ----------------------------------------------
            Tuition Fee: ${settings.currencySymbol} ${doc.invoice.tuitionFee}
            Transport Fee: ${settings.currencySymbol} ${doc.invoice.transportFee}
            Exam Fee: ${settings.currencySymbol} ${doc.invoice.examFee}
            Lab Fee: ${settings.currencySymbol} ${doc.invoice.labFee}
            Concession: -${settings.currencySymbol} ${doc.invoice.discount}
            Late Fine: ${settings.currencySymbol} ${doc.invoice.fine}
            ----------------------------------------------
            NET PAYABLE: ${settings.currencySymbol} ${doc.invoice.totalAmount}
            Paid Amount: ${settings.currencySymbol} ${doc.invoice.paidAmount}
            Remaining Balance: ${settings.currencySymbol} ${doc.invoice.remainingAmount}
            Status: ${doc.invoice.status}
            ==============================================
            """.trimIndent()
        }
        is ActivePrintDocument.PaymentReceipt -> {
            """
            ==============================================
            ${settings.schoolName} - OFFICIAL FEE RECEIPT
            Receipt No: ${doc.invoice.invoiceNo}
            Student: ${doc.invoice.studentName} (Roll: ${doc.invoice.rollNo})
            Class: ${doc.invoice.classGrade} (${doc.invoice.section})
            Month: ${doc.invoice.monthYear}
            Amount Received: ${settings.currencySymbol} ${doc.invoice.paidAmount}
            Payment Date: ${doc.invoice.paymentDate}
            Status: ${doc.invoice.status}
            ==============================================
            """.trimIndent()
        }
        is ActivePrintDocument.StudentIdCard -> {
            """
            ==============================================
            ${settings.schoolName} - STUDENT ID CARD
            Name: ${doc.student.name}
            Roll No: ${doc.student.rollNo} | Adm No: ${doc.student.admissionNo}
            Class: ${doc.student.classGrade} (${doc.student.section})
            Father: ${doc.student.fatherName}
            Blood Group: ${doc.student.bloodGroup}
            Emergency Contact: ${doc.student.emergencyContact}
            Address: ${doc.student.address}
            Session: ${settings.academicYear}
            ==============================================
            """.trimIndent()
        }
        is ActivePrintDocument.TeacherAppointment -> {
            """
            ==============================================
            ${settings.schoolName} - APPOINTMENT LETTER
            Faculty: ${doc.teacher.name} (${doc.teacher.empId})
            Designation: ${doc.teacher.designation}
            Courses: ${doc.teacher.subjectsHandled}
            Class: ${doc.teacher.assignedClass}
            Remuneration: ${settings.currencySymbol} ${doc.teacher.salaryTier}
            Joining Date: ${doc.teacher.joiningDate}
            ==============================================
            """.trimIndent()
        }
        is ActivePrintDocument.DmcResultCard -> {
            val totalObt = doc.marks.sumOf { it.totalMarks }
            val totalMax = doc.marks.sumOf { it.maxMarks }.coerceAtLeast(1.0)
            val pct = (totalObt / totalMax) * 100.0
            """
            ==============================================
            ${settings.schoolName} - EXAMINATION DMC
            Exam: ${doc.term.title}
            Student: ${doc.student.name} (Roll: ${doc.student.rollNo})
            Class: ${doc.student.classGrade} (${doc.student.section})
            ----------------------------------------------
            ${doc.marks.joinToString("\n") { "${it.subjectTitle}: ${it.totalMarks}/${it.maxMarks} (Grade: ${it.grade})" }}
            ----------------------------------------------
            Total: $totalObt / $totalMax (${String.format("%.1f%%", pct)})
            ==============================================
            """.trimIndent()
        }
        is ActivePrintDocument.SalarySlip -> {
            """
            ==============================================
            ${settings.schoolName} - SALARY PAYSLIP
            Payslip No: ${doc.salary.payslipNo}
            Faculty: ${doc.salary.teacherName} (${doc.salary.designation})
            Month: ${doc.salary.monthYear}
            ----------------------------------------------
            Basic Pay: ${settings.currencySymbol} ${doc.salary.basicPay}
            Medical: ${settings.currencySymbol} ${doc.salary.medicalAllowance}
            Transport: ${settings.currencySymbol} ${doc.salary.transportAllowance}
            HRA: ${settings.currencySymbol} ${doc.salary.houseRentAllowance}
            Tax: -${settings.currencySymbol} ${doc.salary.taxDeduction}
            Leaves: -${settings.currencySymbol} ${doc.salary.leaveDeduction}
            ----------------------------------------------
            NET SALARY: ${settings.currencySymbol} ${doc.salary.netSalary}
            Status: ${doc.salary.status}
            ==============================================
            """.trimIndent()
        }
        is ActivePrintDocument.CredentialsSlip -> {
            """
            ==============================================
            ${settings.schoolName}
            PORTAL LOGIN CREDENTIALS SLIP
            ==============================================
            Name: ${doc.account.displayName}
            Role: ${doc.account.role}
            Class / Department: ${doc.account.gradeSection}
            ----------------------------------------------
            LOGIN USER ID / ROLL NO: ${doc.account.username}
            ASSIGNED PASSWORD: ${doc.account.password}
            ----------------------------------------------
            Issued By: Principal / IT Administration
            Date: ${doc.account.createdDate}
            Status: ${doc.account.status}
            
            * Instructions: Keep this credential slip confidential.
            * For portal support, contact the administrative office.
            ==============================================
            """.trimIndent()
        }
        is ActivePrintDocument.FinancialReport -> {
            """
            ==============================================
            ${settings.schoolName} - FINANCIAL STATEMENT
            Total Fee Collected: ${settings.currencySymbol} ${doc.totalRevenue}
            Operating Expenses: ${settings.currencySymbol} ${doc.totalExpenses}
            Staff Salaries: ${settings.currencySymbol} ${doc.totalSalaries}
            ----------------------------------------------
            NET MARGIN: ${settings.currencySymbol} ${doc.netProfit}
            Settled Invoices: ${doc.paidInvoicesCount}
            Pending Invoices: ${doc.pendingInvoicesCount}
            ==============================================
            """.trimIndent()
        }
    }

    val sendIntent: Intent = Intent().apply {
        action = Intent.ACTION_SEND
        putExtra(Intent.EXTRA_TEXT, text)
        type = "text/plain"
    }
    val shareIntent = Intent.createChooser(sendIntent, "Export / Share Document")
    context.startActivity(shareIntent)
}

@Composable
fun CredentialsSlipPrintLayout(
    account: PortalUserAccountEntity,
    settings: SchoolSettingsEntity
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 500.dp),
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        shadowElevation = 6.dp,
        border = BorderStroke(2.dp, Color(0xFF1E3A8A))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF1E3A8A),
                    modifier = Modifier.size(54.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Default.School,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = settings.schoolName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF1E3A8A)
                    )
                    Text(
                        text = settings.tagline.ifEmpty { "Excellence in Education" },
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 11.sp,
                        color = Color(0xFF64748B)
                    )
                    Text(
                        text = settings.address,
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 10.sp,
                        color = Color(0xFF94A3B8)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Surface(
                shape = RoundedCornerShape(6.dp),
                color = Color(0xFF1E3A8A),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "PORTAL LOGIN CREDENTIALS SLIP",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // User Info Table
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0xFFF8FAFC),
                border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Account Holder:", fontSize = 12.sp, color = Color(0xFF64748B))
                        Text(account.displayName, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Portal Role:", fontSize = 12.sp, color = Color(0xFF64748B))
                        Text(account.role.uppercase(), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E3A8A))
                    }
                    if (account.gradeSection.isNotEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Class / Section:", fontSize = 12.sp, color = Color(0xFF64748B))
                            Text(account.gradeSection, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                    if (account.phone.isNotEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Registered Phone:", fontSize = 12.sp, color = Color(0xFF64748B))
                            Text(account.phone, fontSize = 12.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Highlighted Credentials Box
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFFFEF3C7),
                border = BorderStroke(1.5.dp, Color(0xFFF59E0B)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "🔒 CONFIDENTIAL LOGIN CREDENTIALS",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF92400E)
                    )

                    HorizontalDivider(color = Color(0xFFFCD34D))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("LOGIN USER ID / ROLL NO:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF78350F))
                        Text(
                            text = account.username,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                            color = Color(0xFF1E3A8A)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("LOGIN PASSWORD:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF78350F))
                        Text(
                            text = account.password,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                            color = Color(0xFFDC2626)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Instructions Box
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0xFFF1F5F9),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Important Guidelines:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF334155))
                    Text("1. Open the Oxford Model High School app on your Android smartphone.", fontSize = 10.sp, color = Color(0xFF64748B))
                    Text("2. Select your designated portal (Student or Teacher) from the login screen.", fontSize = 10.sp, color = Color(0xFF64748B))
                    Text("3. Enter your User ID / Roll Number and Password as printed above.", fontSize = 10.sp, color = Color(0xFF64748B))
                    Text("4. Do not share your password with unauthorized individuals.", fontSize = 10.sp, color = Color(0xFF64748B))
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Signature & Seal Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Issued On: ${account.createdDate}", fontSize = 10.sp, color = Color(0xFF94A3B8))
                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Authorized IT Incharge", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF475569))
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Official Seal", fontSize = 10.sp, color = Color(0xFF94A3B8))
                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Principal Signature", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E3A8A))
                }
            }
        }
    }
}

