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
import com.example.data.model.ExpenseEntity
import com.example.data.model.NoticeEntity
import com.example.data.model.SchoolEventEntity
import com.example.ui.components.ConfirmDialog
import com.example.ui.components.StatusBadge
import com.example.ui.viewmodel.SchoolViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun NoticesEventsExpensesScreen(
    viewModel: SchoolViewModel,
    initialTab: Int = 0,
    modifier: Modifier = Modifier
) {
    val notices by viewModel.notices.collectAsState()
    val events by viewModel.events.collectAsState()
    val expenses by viewModel.expenses.collectAsState()
    val settings by viewModel.settings.collectAsState()

    var selectedTabIndex by remember { mutableIntStateOf(initialTab) }
    val tabs = listOf("Notice Board", "Academic Events", "Expenses")

    var isNoticeFormOpen by remember { mutableStateOf(false) }
    var noticeToDelete by remember { mutableStateOf<NoticeEntity?>(null) }

    var isEventFormOpen by remember { mutableStateOf(false) }
    var eventToDelete by remember { mutableStateOf<SchoolEventEntity?>(null) }

    var isExpenseFormOpen by remember { mutableStateOf(false) }
    var expenseToDelete by remember { mutableStateOf<ExpenseEntity?>(null) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    when (selectedTabIndex) {
                        0 -> isNoticeFormOpen = true
                        1 -> isEventFormOpen = true
                        2 -> isExpenseFormOpen = true
                    }
                },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add", tint = Color.White)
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

            TabRow(selectedTabIndex = selectedTabIndex) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        text = { Text(title, fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            when (selectedTabIndex) {
                0 -> {
                    // Notices
                    if (notices.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No notices posted. Tap + to broadcast.", color = MaterialTheme.colorScheme.outline)
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 80.dp)
                        ) {
                            items(notices, key = { it.id }) { notice ->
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
                                            Text(notice.title, fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.weight(1f))
                                            StatusBadge(status = notice.priority)
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(notice.description, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("Date: ${notice.date} • By: ${notice.author} (${notice.audience})", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                                            IconButton(onClick = { noticeToDelete = notice }) {
                                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    // Academic Events
                    if (events.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No events scheduled.", color = MaterialTheme.colorScheme.outline)
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 80.dp)
                        ) {
                            items(events, key = { it.id }) { event ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(event.title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF1E3A8A))
                                                StatusBadge(status = event.category)
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(event.description, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text("Schedule: ${event.startDate} to ${event.endDate}", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                                        }
                                        IconButton(onClick = { eventToDelete = event }) {
                                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    // Expenses
                    val totalExp = expenses.sumOf { it.amount }
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 80.dp)
                    ) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFFEE2E2))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Total Operational Expenses", fontWeight = FontWeight.Bold, color = Color(0xFFB91C1C))
                                    Text(
                                        "${settings.currencySymbol} ${String.format("%.2f", totalExp)}",
                                        fontWeight = FontWeight.Black,
                                        color = Color(0xFFB91C1C)
                                    )
                                }
                            }
                        }

                        items(expenses, key = { it.id }) { expense ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(expense.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Text("Voucher: #${expense.voucherNo} • Category: ${expense.category}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("Ref: ${expense.receiptRef} • Date: ${expense.date} (${expense.paymentMethod})", fontSize = 10.sp, color = MaterialTheme.colorScheme.outline)
                                        Text(
                                            "${settings.currencySymbol} ${String.format("%.2f", expense.amount)}",
                                            fontWeight = FontWeight.Black,
                                            fontSize = 14.sp,
                                            color = Color(0xFFB91C1C)
                                        )
                                    }
                                    IconButton(onClick = { expenseToDelete = expense }) {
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

    // Add Notice Dialog
    if (isNoticeFormOpen) {
        AddNoticeDialog(
            onDismiss = { isNoticeFormOpen = false },
            onSave = { newNotice ->
                viewModel.saveNotice(newNotice)
                isNoticeFormOpen = false
            }
        )
    }

    // Add Event Dialog
    if (isEventFormOpen) {
        AddEventDialog(
            onDismiss = { isEventFormOpen = false },
            onSave = { newEvent ->
                viewModel.saveEvent(newEvent)
                isEventFormOpen = false
            }
        )
    }

    // Add Expense Dialog
    if (isExpenseFormOpen) {
        AddExpenseDialog(
            currency = settings.currencySymbol,
            onDismiss = { isExpenseFormOpen = false },
            onSave = { newExpense ->
                viewModel.saveExpense(newExpense)
                isExpenseFormOpen = false
            }
        )
    }

    if (noticeToDelete != null) {
        ConfirmDialog(
            title = "Delete Notice?",
            message = "Remove notice '${noticeToDelete!!.title}'?",
            confirmLabel = "Delete",
            onConfirm = {
                viewModel.deleteNotice(noticeToDelete!!)
                noticeToDelete = null
            },
            onDismiss = { noticeToDelete = null }
        )
    }

    if (eventToDelete != null) {
        ConfirmDialog(
            title = "Delete Event?",
            message = "Remove event '${eventToDelete!!.title}'?",
            confirmLabel = "Delete",
            onConfirm = {
                viewModel.deleteEvent(eventToDelete!!)
                eventToDelete = null
            },
            onDismiss = { eventToDelete = null }
        )
    }

    if (expenseToDelete != null) {
        ConfirmDialog(
            title = "Delete Expense Voucher?",
            message = "Remove expense voucher #${expenseToDelete!!.voucherNo}?",
            confirmLabel = "Delete",
            onConfirm = {
                viewModel.deleteExpense(expenseToDelete!!)
                expenseToDelete = null
            },
            onDismiss = { expenseToDelete = null }
        )
    }
}

@Composable
fun AddNoticeDialog(
    onDismiss: () -> Unit,
    onSave: (NoticeEntity) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf("IMPORTANT") }
    var audience by remember { mutableStateOf("ALL") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp), shape = RoundedCornerShape(16.dp)) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Broadcast Circular Notice", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title *") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Notice Description *") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = priority, onValueChange = { priority = it }, label = { Text("Priority (URGENT/IMPORTANT)") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = audience, onValueChange = { audience = it }, label = { Text("Audience") }, modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = {
                        if (title.isNotBlank()) {
                            onSave(
                                NoticeEntity(
                                    id = "not_${System.currentTimeMillis()}",
                                    title = title,
                                    description = description,
                                    date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()),
                                    audience = audience,
                                    priority = priority,
                                    author = "Principal Office"
                                )
                            )
                        }
                    }) { Text("Post Notice") }
                }
            }
        }
    }
}

@Composable
fun AddEventDialog(
    onDismiss: () -> Unit,
    onSave: (SchoolEventEntity) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var startDate by remember { mutableStateOf("2026-09-01") }
    var endDate by remember { mutableStateOf("2026-09-02") }
    var category by remember { mutableStateOf("EXAM") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp), shape = RoundedCornerShape(16.dp)) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Schedule Academic Event", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Event Title *") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = startDate, onValueChange = { startDate = it }, label = { Text("Start Date") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = endDate, onValueChange = { endDate = it }, label = { Text("End Date") }, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Event Category (HOLIDAY/EXAM/SPORTS/PTM)") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = {
                        if (title.isNotBlank()) {
                            onSave(
                                SchoolEventEntity(
                                    id = "ev_${System.currentTimeMillis()}",
                                    title = title,
                                    description = description,
                                    startDate = startDate,
                                    endDate = endDate,
                                    category = category
                                )
                            )
                        }
                    }) { Text("Save Event") }
                }
            }
        }
    }
}

@Composable
fun AddExpenseDialog(
    currency: String,
    onDismiss: () -> Unit,
    onSave: (ExpenseEntity) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("UTILITY") }
    var amount by remember { mutableStateOf("") }
    var paymentMethod by remember { mutableStateOf("Cash") }
    var receiptRef by remember { mutableStateOf("REC-") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp), shape = RoundedCornerShape(16.dp)) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Record Expense Voucher", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Expense Title *") }, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = amount, onValueChange = { amount = it }, label = { Text("Amount ($currency) *") }, modifier = Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = paymentMethod, onValueChange = { paymentMethod = it }, label = { Text("Payment Method") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = receiptRef, onValueChange = { receiptRef = it }, label = { Text("Receipt Ref #") }, modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = {
                        val amt = amount.toDoubleOrNull() ?: 0.0
                        if (title.isNotBlank() && amt > 0) {
                            onSave(
                                ExpenseEntity(
                                    id = "exp_${System.currentTimeMillis()}",
                                    voucherNo = "EXP-${(1000..9999).random()}",
                                    category = category,
                                    title = title,
                                    amount = amt,
                                    date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()),
                                    paymentMethod = paymentMethod,
                                    receiptRef = receiptRef,
                                    notes = ""
                                )
                            )
                        }
                    }) { Text("Record Expense") }
                }
            }
        }
    }
}
