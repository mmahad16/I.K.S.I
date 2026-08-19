package com.example.ui.screens

import androidx.compose.foundation.background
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
import com.example.data.model.BookEntity
import com.example.data.model.BorrowRecordEntity
import com.example.data.model.TransportRouteEntity
import com.example.ui.components.*
import com.example.ui.viewmodel.SchoolViewModel

@Composable
fun LibraryTransportParentsScreen(
    viewModel: SchoolViewModel,
    initialTab: Int = 0,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val books by viewModel.books.collectAsState()
    val borrowRecords by viewModel.borrowRecords.collectAsState()
    val transportRoutes by viewModel.transportRoutes.collectAsState()
    val students by viewModel.students.collectAsState()
    val settings by viewModel.settings.collectAsState()

    var selectedTabIndex by remember { mutableIntStateOf(initialTab) }
    val tabs = listOf("Library", "Transport", "Parents Directory")

    // Library State
    var isBookFormOpen by remember { mutableStateOf(false) }
    var bookToIssue by remember { mutableStateOf<BookEntity?>(null) }
    var bookToDelete by remember { mutableStateOf<BookEntity?>(null) }

    // Transport State
    var isRouteFormOpen by remember { mutableStateOf(false) }
    var routeToEdit by remember { mutableStateOf<TransportRouteEntity?>(null) }
    var routeToDelete by remember { mutableStateOf<TransportRouteEntity?>(null) }

    Scaffold(
        floatingActionButton = {
            if (selectedTabIndex == 0) {
                FloatingActionButton(
                    onClick = { isBookFormOpen = true },
                    containerColor = MaterialTheme.colorScheme.primary
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Book", tint = Color.White)
                }
            } else if (selectedTabIndex == 1) {
                FloatingActionButton(
                    onClick = {
                        routeToEdit = null
                        isRouteFormOpen = true
                    },
                    containerColor = MaterialTheme.colorScheme.primary
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Route", tint = Color.White)
                }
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
                    // Library Catalog
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 80.dp)
                    ) {
                        item {
                            Text("Active Issued Books (${borrowRecords.count { it.status == "ISSUED" }})", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }

                        items(borrowRecords.filter { it.status == "ISSUED" }) { record ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF6FF))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(record.bookTitle, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text("Issued to: ${record.borrowerName} • Due: ${record.dueDate}", fontSize = 11.sp)
                                    }
                                    Button(
                                        onClick = { viewModel.returnBook(record) },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text("Return", fontSize = 11.sp)
                                    }
                                }
                            }
                        }

                        item {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Book Catalog (${books.size})", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }

                        items(books, key = { it.id }) { book ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(book.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            Text("By ${book.author} • Category: ${book.category}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text("Shelf: ${book.rackLocation} • ISBN: ${book.isbn}", fontSize = 10.sp, color = MaterialTheme.colorScheme.outline)
                                        }
                                        StatusBadge(status = if (book.availableCopies > 0) "${book.availableCopies}/${book.totalCopies} Available" else "OUT_OF_STOCK")
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Button(
                                            onClick = { bookToIssue = book },
                                            enabled = book.availableCopies > 0,
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                        ) {
                                            Text("Issue Book", fontSize = 11.sp)
                                        }
                                        IconButton(onClick = { bookToDelete = book }) {
                                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    // Transport Routes
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 80.dp)
                    ) {
                        items(transportRoutes, key = { it.id }) { route ->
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
                                        Text(route.routeName, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF1E3A8A))
                                        StatusBadge(status = "ACTIVE")
                                    }
                                    Text("Vehicle: ${route.vehicleNo} • Assigned: ${route.totalAssignedStudents} students", fontSize = 12.sp)
                                    Text("Driver: ${route.driverName} • Contact: ${route.driverPhone}", fontSize = 12.sp, color = Color(0xFF2563EB))
                                    Text("Stops: ${route.stopList}", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                                    Text("Monthly Route Fee: ${settings.currencySymbol} ${route.monthlyFee}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF15803D))

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        FilledTonalButton(
                                            onClick = { triggerPhoneCall(context, route.driverPhone) },
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Call Driver", fontSize = 11.sp)
                                        }
                                        Row {
                                            IconButton(onClick = {
                                                routeToEdit = route
                                                isRouteFormOpen = true
                                            }) {
                                                Icon(Icons.Default.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.primary)
                                            }
                                            IconButton(onClick = { routeToDelete = route }) {
                                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    // Parents Directory
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 80.dp)
                    ) {
                        items(students, key = { it.id }) { student ->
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
                                        Text(student.fatherName, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        Text("Parent / Guardian of: ${student.name} (${student.classGrade})", fontSize = 12.sp, color = Color(0xFF2563EB))
                                        Text("Contact: ${student.guardianPhone}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                        Text("Address: ${student.address}", fontSize = 10.sp, color = MaterialTheme.colorScheme.outline)
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        IconButton(onClick = { triggerPhoneCall(context, student.guardianPhone) }) {
                                            Icon(Icons.Default.Phone, contentDescription = "Call", tint = Color(0xFF16A34A))
                                        }
                                        IconButton(onClick = { triggerWhatsApp(context, student.guardianPhone) }) {
                                            Icon(Icons.Default.Chat, contentDescription = "WhatsApp", tint = Color(0xFF2563EB))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Add Book Dialog
    if (isBookFormOpen) {
        AddBookDialog(
            onDismiss = { isBookFormOpen = false },
            onSave = { newBook ->
                viewModel.saveBook(newBook)
                isBookFormOpen = false
            }
        )
    }

    // Issue Book Dialog
    if (bookToIssue != null) {
        IssueBookDialog(
            book = bookToIssue!!,
            students = students,
            onDismiss = { bookToIssue = null },
            onConfirmIssue = { borrowerName, dueDate ->
                viewModel.issueBook(bookToIssue!!, "STUDENT", "std_demo", borrowerName, dueDate)
                bookToIssue = null
            }
        )
    }

    // Add / Edit Transport Route Dialog
    if (isRouteFormOpen) {
        TransportRouteDialog(
            route = routeToEdit,
            currency = settings.currencySymbol,
            onDismiss = { isRouteFormOpen = false },
            onSave = { updatedRoute ->
                viewModel.saveTransportRoute(updatedRoute)
                isRouteFormOpen = false
            }
        )
    }

    if (bookToDelete != null) {
        ConfirmDialog(
            title = "Delete Book?",
            message = "Are you sure you want to remove '${bookToDelete!!.title}'?",
            confirmLabel = "Delete",
            onConfirm = {
                viewModel.deleteBook(bookToDelete!!)
                bookToDelete = null
            },
            onDismiss = { bookToDelete = null }
        )
    }

    if (routeToDelete != null) {
        ConfirmDialog(
            title = "Delete Route?",
            message = "Are you sure you want to remove route '${routeToDelete!!.routeName}'?",
            confirmLabel = "Delete",
            onConfirm = {
                viewModel.deleteTransportRoute(routeToDelete!!)
                routeToDelete = null
            },
            onDismiss = { routeToDelete = null }
        )
    }
}

@Composable
fun AddBookDialog(
    onDismiss: () -> Unit,
    onSave: (BookEntity) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var author by remember { mutableStateOf("") }
    var isbn by remember { mutableStateOf("978-01-") }
    var category by remember { mutableStateOf("Science & Technology") }
    var copies by remember { mutableStateOf("5") }
    var rack by remember { mutableStateOf("Shelf B-3") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp), shape = RoundedCornerShape(16.dp)) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Add Book to Library Catalog", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Book Title *") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = author, onValueChange = { author = it }, label = { Text("Author *") }, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = copies, onValueChange = { copies = it }, label = { Text("Copies") }, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = rack, onValueChange = { rack = it }, label = { Text("Rack / Shelf Location") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = {
                        val c = copies.toIntOrNull() ?: 1
                        if (title.isNotBlank()) {
                            onSave(BookEntity("bk_${System.currentTimeMillis()}", title, author, isbn, category, c, c, rack))
                        }
                    }) { Text("Add Book") }
                }
            }
        }
    }
}

@Composable
fun IssueBookDialog(
    book: BookEntity,
    students: List<com.example.data.model.StudentEntity>,
    onDismiss: () -> Unit,
    onConfirmIssue: (String, String) -> Unit
) {
    var borrowerName by remember { mutableStateOf(students.firstOrNull()?.name ?: "Zubair Khan") }
    var dueDate by remember { mutableStateOf("2026-08-30") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp), shape = RoundedCornerShape(16.dp)) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Issue Book", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("Issuing '${book.title}' (${book.availableCopies} available)", fontSize = 12.sp, color = Color(0xFF2563EB))
                OutlinedTextField(value = borrowerName, onValueChange = { borrowerName = it }, label = { Text("Borrower Name (Student/Staff)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = dueDate, onValueChange = { dueDate = it }, label = { Text("Due Date") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = { onConfirmIssue(borrowerName, dueDate) }) { Text("Confirm Issue") }
                }
            }
        }
    }
}

@Composable
fun TransportRouteDialog(
    route: TransportRouteEntity?,
    currency: String,
    onDismiss: () -> Unit,
    onSave: (TransportRouteEntity) -> Unit
) {
    var routeName by remember { mutableStateOf(route?.routeName ?: "") }
    var vehicleNo by remember { mutableStateOf(route?.vehicleNo ?: "BUS-") }
    var driverName by remember { mutableStateOf(route?.driverName ?: "") }
    var driverPhone by remember { mutableStateOf(route?.driverPhone ?: "") }
    var stopList by remember { mutableStateOf(route?.stopList ?: "") }
    var monthlyFee by remember { mutableStateOf(route?.monthlyFee?.toString() ?: "3000") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp), shape = RoundedCornerShape(16.dp)) {
            Column(modifier = Modifier.padding(20.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(if (route == null) "Add Transport Route" else "Edit Route", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                OutlinedTextField(value = routeName, onValueChange = { routeName = it }, label = { Text("Route Name *") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = vehicleNo, onValueChange = { vehicleNo = it }, label = { Text("Vehicle #") }, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = driverName, onValueChange = { driverName = it }, label = { Text("Driver Name") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = driverPhone, onValueChange = { driverPhone = it }, label = { Text("Driver Phone") }, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = stopList, onValueChange = { stopList = it }, label = { Text("Route Stops (comma separated)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = monthlyFee, onValueChange = { monthlyFee = it }, label = { Text("Monthly Fee ($currency)") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = {
                        if (routeName.isNotBlank()) {
                            onSave(
                                TransportRouteEntity(
                                    id = route?.id ?: "tr_${System.currentTimeMillis()}",
                                    routeName = routeName,
                                    vehicleNo = vehicleNo,
                                    driverName = driverName,
                                    driverPhone = driverPhone,
                                    monthlyFee = monthlyFee.toDoubleOrNull() ?: 3000.0,
                                    stopList = stopList,
                                    totalAssignedStudents = route?.totalAssignedStudents ?: 15
                                )
                            )
                        }
                    }) { Text("Save Route") }
                }
            }
        }
    }
}
