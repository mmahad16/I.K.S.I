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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.FeeInvoiceEntity
import com.example.data.model.StudentEntity
import com.example.ui.components.ConfirmDialog
import com.example.ui.components.StatusBadge
import com.example.ui.viewmodel.ActivePrintDocument
import com.example.ui.viewmodel.SchoolViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeesScreen(
    viewModel: SchoolViewModel,
    modifier: Modifier = Modifier
) {
    val feeInvoices by viewModel.feeInvoices.collectAsState()
    val students by viewModel.students.collectAsState()
    val settings by viewModel.settings.collectAsState()

    var selectedStatusFilter by remember { mutableStateOf("ALL") }
    var searchQuery by remember { mutableStateOf("") }

    var invoiceToCollect by remember { mutableStateOf<FeeInvoiceEntity?>(null) }
    var isNewInvoiceOpen by remember { mutableStateOf(false) }
    var invoiceToDelete by remember { mutableStateOf<FeeInvoiceEntity?>(null) }

    val statusTabs = listOf("ALL", "PENDING", "PARTIAL", "PAID")

    val filteredInvoices = remember(feeInvoices, selectedStatusFilter, searchQuery) {
        feeInvoices.filter { invoice ->
            (selectedStatusFilter == "ALL" || invoice.status == selectedStatusFilter) &&
            (searchQuery.isBlank() ||
                invoice.invoiceNo.contains(searchQuery, ignoreCase = true) ||
                invoice.studentName.contains(searchQuery, ignoreCase = true) ||
                invoice.rollNo.contains(searchQuery, ignoreCase = true) ||
                invoice.classGrade.contains(searchQuery, ignoreCase = true))
        }
    }

    val totalCollected = feeInvoices.sumOf { it.paidAmount }
    val totalOutstanding = feeInvoices.filter { it.status != "PAID" }.sumOf { it.remainingAmount }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { isNewInvoiceOpen = true },
                containerColor = Color(0xFF1E3A8A),
                contentColor = Color.White,
                shape = RoundedCornerShape(14.dp),
                icon = { Icon(Icons.Default.AddCard, contentDescription = "Create Invoice") },
                text = { Text("Generate Invoice", fontWeight = FontWeight.Bold) }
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

            // Summary Header Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Fee Realization", fontSize = 11.sp, color = Color(0xFF64748B), fontWeight = FontWeight.Medium)
                        Text(
                            "${settings.currencySymbol} ${String.format("%,.0f", totalCollected)}",
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            color = Color(0xFF15803D)
                        )
                        Text("Total Collected", fontSize = 10.sp, color = Color(0xFF16A34A))
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text("Outstanding Due", fontSize = 11.sp, color = Color(0xFF64748B), fontWeight = FontWeight.Medium)
                        Text(
                            "${settings.currencySymbol} ${String.format("%,.0f", totalOutstanding)}",
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            color = Color(0xFFB91C1C)
                        )
                        Text("${feeInvoices.count { it.status != "PAID" }} Unsettled Challans", fontSize = 10.sp, color = Color(0xFFDC2626))
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Search Bar & Filter Chips
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search by Challan #, student name, roll no...", fontSize = 13.sp) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFF64748B)) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear", tint = Color(0xFF64748B))
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = Color(0xFFF8FAFC),
                            focusedContainerColor = Color.White,
                            unfocusedBorderColor = Color(0xFFE2E8F0),
                            focusedBorderColor = Color(0xFF2563EB)
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        statusTabs.forEach { tab ->
                            val isSelected = selectedStatusFilter == tab
                            val count = if (tab == "ALL") feeInvoices.size else feeInvoices.count { it.status == tab }
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedStatusFilter = tab },
                                label = { Text("$tab ($count)", fontSize = 11.5.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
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

            Spacer(modifier = Modifier.height(12.dp))

            if (filteredInvoices.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.ReceiptLong, contentDescription = null, modifier = Modifier.size(54.dp), tint = Color(0xFFCBD5E1))
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("No fee invoices found", color = Color(0xFF64748B), fontSize = 14.sp)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 88.dp)
                ) {
                    items(filteredInvoices, key = { it.id }) { invoice ->
                        FeeInvoiceCardItem(
                            invoice = invoice,
                            currencySymbol = settings.currencySymbol,
                            onCollectPayment = { invoiceToCollect = invoice },
                            onPrintChallan = {
                                viewModel.openPrintDocument(ActivePrintDocument.FeeChallan(invoice))
                            },
                            onPrintReceipt = {
                                viewModel.openPrintDocument(ActivePrintDocument.PaymentReceipt(invoice))
                            },
                            onDelete = { invoiceToDelete = invoice }
                        )
                    }
                }
            }
        }
    }

    if (invoiceToCollect != null) {
        CollectPaymentDialog(
            invoice = invoiceToCollect!!,
            currencySymbol = settings.currencySymbol,
            onDismiss = { invoiceToCollect = null },
            onConfirmPayment = { paidNow, method, notes ->
                viewModel.recordFeePayment(invoiceToCollect!!, paidNow, method, notes)
                invoiceToCollect = null
            }
        )
    }

    if (isNewInvoiceOpen) {
        CreateInvoiceDialog(
            students = students,
            onDismiss = { isNewInvoiceOpen = false },
            onSave = { newInvoice ->
                viewModel.saveFeeInvoice(newInvoice)
                isNewInvoiceOpen = false
            }
        )
    }

    if (invoiceToDelete != null) {
        ConfirmDialog(
            title = "Cancel & Delete Invoice?",
            message = "Are you sure you want to delete invoice ${invoiceToDelete!!.invoiceNo} for ${invoiceToDelete!!.studentName}?",
            confirmLabel = "Delete Invoice",
            onConfirm = {
                viewModel.deleteFeeInvoice(invoiceToDelete!!)
                invoiceToDelete = null
            },
            onDismiss = { invoiceToDelete = null }
        )
    }
}

@Composable
fun FeeInvoiceCardItem(
    invoice: FeeInvoiceEntity,
    currencySymbol: String,
    onCollectPayment: () -> Unit,
    onPrintChallan: () -> Unit,
    onPrintReceipt: () -> Unit,
    onDelete: () -> Unit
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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = invoice.studentName,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Color(0xFF0F172A)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        StatusBadge(status = invoice.status)
                    }
                    Text(
                        text = "Roll #${invoice.rollNo} • ${invoice.classGrade} (${invoice.section}) • Due: ${invoice.dueDate}",
                        fontSize = 11.5.sp,
                        color = Color(0xFF64748B)
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "$currencySymbol ${String.format("%,.0f", invoice.totalAmount)}",
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        color = Color(0xFF0F172A)
                    )
                    if (invoice.remainingAmount > 0) {
                        Text(
                            text = "Due: $currencySymbol ${String.format("%,.0f", invoice.remainingAmount)}",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFB91C1C)
                        )
                    } else {
                        Text("Fully Settled", fontSize = 10.5.sp, color = Color(0xFF15803D), fontWeight = FontWeight.Bold)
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
                        onClick = onPrintChallan,
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = Color(0xFFEFF6FF),
                            contentColor = Color(0xFF1E3A8A)
                        )
                    ) {
                        Icon(Icons.Default.Receipt, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("3-Part Challan", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    if (invoice.paidAmount > 0) {
                        FilledTonalButton(
                            onClick = onPrintReceipt,
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = Color(0xFFDCFCE7),
                                contentColor = Color(0xFF15803D)
                            )
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Receipt", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (invoice.status != "PAID") {
                        Button(
                            onClick = onCollectPayment,
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A))
                        ) {
                            Text("Receive Fee", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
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
fun CollectPaymentDialog(
    invoice: FeeInvoiceEntity,
    currencySymbol: String,
    onDismiss: () -> Unit,
    onConfirmPayment: (Double, String, String) -> Unit
) {
    var amountToPay by remember { mutableStateOf(invoice.remainingAmount.toString()) }
    var paymentMethod by remember { mutableStateOf("Cash") }
    var notes by remember { mutableStateOf("") }

    val methods = listOf("Cash", "Bank Transfer", "Online EasyPaisa/JazzCash")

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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Collect Fee Payment",
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp,
                    color = Color(0xFF0F172A)
                )

                Text(
                    text = "${invoice.studentName} (${invoice.classGrade}-${invoice.section}) • Challan #${invoice.invoiceNo}",
                    fontSize = 12.sp,
                    color = Color(0xFF64748B)
                )

                HorizontalDivider(color = Color(0xFFE2E8F0))

                Surface(
                    color = Color(0xFFEFF6FF),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Remaining Balance Due", fontSize = 11.sp, color = Color(0xFF1E40AF))
                        Text(
                            "$currencySymbol ${String.format("%,.2f", invoice.remainingAmount)}",
                            fontWeight = FontWeight.Black,
                            fontSize = 20.sp,
                            color = Color(0xFF1E3A8A)
                        )
                    }
                }

                OutlinedTextField(
                    value = amountToPay,
                    onValueChange = { amountToPay = it },
                    label = { Text("Receiving Amount ($currencySymbol) *") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )

                Text("Payment Method", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    methods.forEach { m ->
                        val isSelected = paymentMethod == m
                        FilterChip(
                            selected = isSelected,
                            onClick = { paymentMethod = m },
                            label = { Text(m, fontSize = 11.sp) },
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Receipt / Bank Ref / Notes") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )

                Spacer(modifier = Modifier.height(6.dp))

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
                            val amt = amountToPay.toDoubleOrNull() ?: 0.0
                            if (amt > 0) {
                                onConfirmPayment(amt, paymentMethod, notes)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Confirm & Issue Receipt", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun CreateInvoiceDialog(
    students: List<StudentEntity>,
    onDismiss: () -> Unit,
    onSave: (FeeInvoiceEntity) -> Unit
) {
    var selectedStudent by remember { mutableStateOf(students.firstOrNull()) }
    var monthYear by remember { mutableStateOf("August 2026") }
    var dueDate by remember { mutableStateOf("2026-08-15") }
    var tuitionFee by remember { mutableStateOf("4500") }
    var transportFee by remember { mutableStateOf("0") }
    var examFee by remember { mutableStateOf("0") }
    var labFee by remember { mutableStateOf("0") }
    var admissionFee by remember { mutableStateOf("0") }
    var discount by remember { mutableStateOf("0") }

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
                    text = "Generate Fee Challan",
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp,
                    color = Color(0xFF0F172A)
                )

                HorizontalDivider(color = Color(0xFFE2E8F0))

                Text("Select Student Roster Entry", fontSize = 12.sp, fontWeight = FontWeight.Bold)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    students.take(8).forEach { std ->
                        val isSelected = selectedStudent?.id == std.id
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedStudent = std },
                            label = { Text("${std.name} (${std.rollNo})", fontSize = 11.sp) },
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = monthYear,
                        onValueChange = { monthYear = it },
                        label = { Text("Billing Month") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = dueDate,
                        onValueChange = { dueDate = it },
                        label = { Text("Due Date") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    )
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = tuitionFee,
                        onValueChange = { tuitionFee = it },
                        label = { Text("Tuition Fee") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = transportFee,
                        onValueChange = { transportFee = it },
                        label = { Text("Transport Fee") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    )
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = examFee,
                        onValueChange = { examFee = it },
                        label = { Text("Exam Fee") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = discount,
                        onValueChange = { discount = it },
                        label = { Text("Discount / Concession") },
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
                            selectedStudent?.let { std ->
                                val invoice = FeeInvoiceEntity(
                                    id = "inv_${UUID.randomUUID()}",
                                    invoiceNo = "CHL-2026-${(1000..9999).random()}",
                                    studentId = std.id,
                                    studentName = std.name,
                                    rollNo = std.rollNo,
                                    classGrade = std.classGrade,
                                    section = std.section,
                                    monthYear = monthYear,
                                    dueDate = dueDate,
                                    tuitionFee = tuitionFee.toDoubleOrNull() ?: 4500.0,
                                    transportFee = transportFee.toDoubleOrNull() ?: 0.0,
                                    examFee = examFee.toDoubleOrNull() ?: 0.0,
                                    labFee = labFee.toDoubleOrNull() ?: 0.0,
                                    admissionFee = admissionFee.toDoubleOrNull() ?: 0.0,
                                    discount = discount.toDoubleOrNull() ?: 0.0,
                                    status = "PENDING"
                                )
                                onSave(invoice)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E3A8A)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Generate Challan", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
