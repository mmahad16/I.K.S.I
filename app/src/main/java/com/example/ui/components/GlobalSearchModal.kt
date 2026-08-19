package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.*
import com.example.ui.viewmodel.ActivePrintDocument
import com.example.ui.viewmodel.NavDestination
import com.example.ui.viewmodel.SchoolViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlobalSearchModal(
    viewModel: SchoolViewModel,
    onDismiss: () -> Unit
) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val students by viewModel.students.collectAsState()
    val teachers by viewModel.teachers.collectAsState()
    val invoices by viewModel.feeInvoices.collectAsState()
    val books by viewModel.books.collectAsState()
    val notices by viewModel.notices.collectAsState()
    val settings by viewModel.settings.collectAsState()

    val filteredStudents = remember(searchQuery, students) {
        if (searchQuery.isBlank()) emptyList()
        else students.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
            it.rollNo.contains(searchQuery, ignoreCase = true) ||
            it.admissionNo.contains(searchQuery, ignoreCase = true) ||
            it.classGrade.contains(searchQuery, ignoreCase = true)
        }
    }

    val filteredTeachers = remember(searchQuery, teachers) {
        if (searchQuery.isBlank()) emptyList()
        else teachers.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
            it.empId.contains(searchQuery, ignoreCase = true) ||
            it.designation.contains(searchQuery, ignoreCase = true) ||
            it.subjectsHandled.contains(searchQuery, ignoreCase = true)
        }
    }

    val filteredInvoices = remember(searchQuery, invoices) {
        if (searchQuery.isBlank()) emptyList()
        else invoices.filter {
            it.invoiceNo.contains(searchQuery, ignoreCase = true) ||
            it.studentName.contains(searchQuery, ignoreCase = true) ||
            it.rollNo.contains(searchQuery, ignoreCase = true)
        }
    }

    val filteredBooks = remember(searchQuery, books) {
        if (searchQuery.isBlank()) emptyList()
        else books.filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
            it.author.contains(searchQuery, ignoreCase = true) ||
            it.isbn.contains(searchQuery, ignoreCase = true)
        }
    }

    val filteredNotices = remember(searchQuery, notices) {
        if (searchQuery.isBlank()) emptyList()
        else notices.filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
            it.description.contains(searchQuery, ignoreCase = true)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.background,
            tonalElevation = 6.dp
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                // Search Bar Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.updateSearchQuery(it) },
                        placeholder = { Text("Search students, teachers, invoices, books, notices...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear")
                                }
                            }
                        },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (searchQuery.isBlank()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.Search,
                                contentDescription = null,
                                modifier = Modifier.size(64.dp),
                                tint = MaterialTheme.colorScheme.outline
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Type any keyword to search institute records instantly",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 14.sp
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Students Result Group
                        if (filteredStudents.isNotEmpty()) {
                            item {
                                SearchCategoryHeader("Students (${filteredStudents.size})", Icons.Default.School)
                            }
                            items(filteredStudents) { student ->
                                SearchResultCard(
                                    title = student.name,
                                    subtitle = "Roll ${student.rollNo} | ${student.classGrade}-${student.section} | Adm ${student.admissionNo}",
                                    badge = student.status,
                                    onClick = {
                                        viewModel.openPrintDocument(ActivePrintDocument.StudentIdCard(student))
                                        onDismiss()
                                    }
                                )
                            }
                        }

                        // Teachers Result Group
                        if (filteredTeachers.isNotEmpty()) {
                            item {
                                SearchCategoryHeader("Faculty & Teachers (${filteredTeachers.size})", Icons.Default.Person)
                            }
                            items(filteredTeachers) { teacher ->
                                SearchResultCard(
                                    title = teacher.name,
                                    subtitle = "${teacher.designation} | ID: ${teacher.empId} | Phone: ${teacher.phone}",
                                    badge = teacher.status,
                                    onClick = {
                                        viewModel.navigateTo(NavDestination.TEACHERS)
                                        onDismiss()
                                    }
                                )
                            }
                        }

                        // Fee Invoices Result Group
                        if (filteredInvoices.isNotEmpty()) {
                            item {
                                SearchCategoryHeader("Fee Invoices (${filteredInvoices.size})", Icons.Default.Receipt)
                            }
                            items(filteredInvoices) { invoice ->
                                SearchResultCard(
                                    title = "${invoice.invoiceNo} - ${invoice.studentName}",
                                    subtitle = "${invoice.monthYear} | Total: ${settings.currencySymbol} ${invoice.totalAmount}",
                                    badge = invoice.status,
                                    onClick = {
                                        viewModel.openPrintDocument(ActivePrintDocument.FeeChallan(invoice))
                                        onDismiss()
                                    }
                                )
                            }
                        }

                        // Books Result Group
                        if (filteredBooks.isNotEmpty()) {
                            item {
                                SearchCategoryHeader("Library Books (${filteredBooks.size})", Icons.Default.MenuBook)
                            }
                            items(filteredBooks) { book ->
                                SearchResultCard(
                                    title = book.title,
                                    subtitle = "By ${book.author} | Shelf: ${book.rackLocation}",
                                    badge = "${book.availableCopies}/${book.totalCopies} Available",
                                    onClick = {
                                        viewModel.navigateTo(NavDestination.LIBRARY)
                                        onDismiss()
                                    }
                                )
                            }
                        }

                        // Notices Result Group
                        if (filteredNotices.isNotEmpty()) {
                            item {
                                SearchCategoryHeader("Circulars & Notices (${filteredNotices.size})", Icons.Default.Campaign)
                            }
                            items(filteredNotices) { notice ->
                                SearchResultCard(
                                    title = notice.title,
                                    subtitle = "${notice.date} | Audience: ${notice.audience}",
                                    badge = notice.priority,
                                    onClick = {
                                        viewModel.navigateTo(NavDestination.NOTICES_EVENTS)
                                        onDismiss()
                                    }
                                )
                            }
                        }

                        if (filteredStudents.isEmpty() && filteredTeachers.isEmpty() &&
                            filteredInvoices.isEmpty() && filteredBooks.isEmpty() && filteredNotices.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(32.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("No matching records found for '$searchQuery'")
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
fun SearchCategoryHeader(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = title,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
fun SearchResultCard(
    title: String,
    subtitle: String,
    badge: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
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
                Text(text = title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(text = subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            StatusBadge(status = badge)
        }
    }
}
