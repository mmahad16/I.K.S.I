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
import com.example.data.model.SchoolClassEntity
import com.example.data.model.SubjectEntity
import com.example.ui.components.ConfirmDialog
import com.example.ui.viewmodel.SchoolViewModel

@Composable
fun ClassesSubjectsScreen(
    viewModel: SchoolViewModel,
    modifier: Modifier = Modifier
) {
    val classes by viewModel.classes.collectAsState()
    val subjects by viewModel.subjects.collectAsState()
    val teachers by viewModel.teachers.collectAsState()

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf("Classes & Sections", "Subject Allocations")

    var classToEdit by remember { mutableStateOf<SchoolClassEntity?>(null) }
    var isClassFormOpen by remember { mutableStateOf(false) }
    var classToDelete by remember { mutableStateOf<SchoolClassEntity?>(null) }

    var subjectToEdit by remember { mutableStateOf<SubjectEntity?>(null) }
    var isSubjectFormOpen by remember { mutableStateOf(false) }
    var subjectToDelete by remember { mutableStateOf<SubjectEntity?>(null) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (selectedTabIndex == 0) {
                        classToEdit = null
                        isClassFormOpen = true
                    } else {
                        subjectToEdit = null
                        isSubjectFormOpen = true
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
                        text = { Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (selectedTabIndex == 0) {
                // Classes List
                if (classes.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No classes configured. Tap + to add.", color = MaterialTheme.colorScheme.outline)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 80.dp)
                    ) {
                        items(classes, key = { it.id }) { schoolClass ->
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
                                        Text(
                                            text = "${schoolClass.gradeName} - Section ${schoolClass.section}",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = Color(0xFF1E3A8A)
                                        )
                                        Text(
                                            text = "Room: ${schoolClass.roomNo} • Capacity: ${schoolClass.capacity} Students",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        if (schoolClass.classTeacherName.isNotBlank()) {
                                            Text(
                                                text = "Class Incharge: ${schoolClass.classTeacherName}",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color(0xFF2563EB)
                                            )
                                        }
                                    }
                                    Row {
                                        IconButton(onClick = {
                                            classToEdit = schoolClass
                                            isClassFormOpen = true
                                        }) {
                                            Icon(Icons.Default.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.primary)
                                        }
                                        IconButton(onClick = { classToDelete = schoolClass }) {
                                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Subjects List
                if (subjects.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No subjects registered. Tap + to add.", color = MaterialTheme.colorScheme.outline)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 80.dp)
                    ) {
                        items(subjects, key = { it.id }) { subject ->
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
                                        Text(
                                            text = "${subject.title} (${subject.code})",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "For: ${subject.classGrade} • Weekly Periods: ${subject.weeklyPeriods} • Credits: ${subject.creditHours}",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "Marks: Pass ${subject.passingMarks} / Total ${subject.totalMarks} • Teacher: ${subject.teacherName}",
                                            fontSize = 11.sp,
                                            color = Color(0xFF2563EB),
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                    Row {
                                        IconButton(onClick = {
                                            subjectToEdit = subject
                                            isSubjectFormOpen = true
                                        }) {
                                            Icon(Icons.Default.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.primary)
                                        }
                                        IconButton(onClick = { subjectToDelete = subject }) {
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
    }

    // Class Form Dialog
    if (isClassFormOpen) {
        ClassFormDialog(
            schoolClass = classToEdit,
            teachers = teachers.map { it.name },
            onDismiss = { isClassFormOpen = false },
            onSave = { updated ->
                viewModel.saveClass(updated)
                isClassFormOpen = false
            }
        )
    }

    // Subject Form Dialog
    if (isSubjectFormOpen) {
        SubjectFormDialog(
            subject = subjectToEdit,
            teachers = teachers.map { it.name },
            classes = classes.map { it.gradeName }.distinct(),
            onDismiss = { isSubjectFormOpen = false },
            onSave = { updated ->
                viewModel.saveSubject(updated)
                isSubjectFormOpen = false
            }
        )
    }

    if (classToDelete != null) {
        ConfirmDialog(
            title = "Delete Class?",
            message = "Are you sure you want to remove ${classToDelete!!.gradeName} - Section ${classToDelete!!.section}?",
            confirmLabel = "Delete",
            onConfirm = {
                viewModel.deleteClass(classToDelete!!)
                classToDelete = null
            },
            onDismiss = { classToDelete = null }
        )
    }

    if (subjectToDelete != null) {
        ConfirmDialog(
            title = "Delete Subject?",
            message = "Are you sure you want to remove ${subjectToDelete!!.title} (${subjectToDelete!!.code})?",
            confirmLabel = "Delete",
            onConfirm = {
                viewModel.deleteSubject(subjectToDelete!!)
                subjectToDelete = null
            },
            onDismiss = { subjectToDelete = null }
        )
    }
}

@Composable
fun ClassFormDialog(
    schoolClass: SchoolClassEntity?,
    teachers: List<String>,
    onDismiss: () -> Unit,
    onSave: (SchoolClassEntity) -> Unit
) {
    var gradeName by remember { mutableStateOf(schoolClass?.gradeName ?: "Grade 10") }
    var section by remember { mutableStateOf(schoolClass?.section ?: "A") }
    var roomNo by remember { mutableStateOf(schoolClass?.roomNo ?: "Room 101") }
    var capacity by remember { mutableStateOf(schoolClass?.capacity?.toString() ?: "40") }
    var classTeacherName by remember { mutableStateOf(schoolClass?.classTeacherName ?: "") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (schoolClass == null) "Add New Class" else "Edit Class",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                OutlinedTextField(
                    value = gradeName,
                    onValueChange = { gradeName = it },
                    label = { Text("Grade / Class Name (e.g. Grade 10)") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = section,
                        onValueChange = { section = it },
                        label = { Text("Section (A, B, C)") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = roomNo,
                        onValueChange = { roomNo = it },
                        label = { Text("Room No") },
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = capacity,
                    onValueChange = { capacity = it },
                    label = { Text("Student Capacity") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = classTeacherName,
                    onValueChange = { classTeacherName = it },
                    label = { Text("Class Teacher Incharge") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = {
                        if (gradeName.isNotBlank() && section.isNotBlank()) {
                            onSave(
                                SchoolClassEntity(
                                    id = schoolClass?.id ?: "cls_${System.currentTimeMillis()}",
                                    gradeName = gradeName,
                                    section = section,
                                    roomNo = roomNo,
                                    capacity = capacity.toIntOrNull() ?: 40,
                                    classTeacherName = classTeacherName
                                )
                            )
                        }
                    }) {
                        Text("Save Class")
                    }
                }
            }
        }
    }
}

@Composable
fun SubjectFormDialog(
    subject: SubjectEntity?,
    teachers: List<String>,
    classes: List<String>,
    onDismiss: () -> Unit,
    onSave: (SubjectEntity) -> Unit
) {
    var title by remember { mutableStateOf(subject?.title ?: "") }
    var code by remember { mutableStateOf(subject?.code ?: "SUB-101") }
    var classGrade by remember { mutableStateOf(subject?.classGrade ?: if (classes.isNotEmpty()) classes.first() else "Grade 10") }
    var creditHours by remember { mutableStateOf(subject?.creditHours?.toString() ?: "4") }
    var weeklyPeriods by remember { mutableStateOf(subject?.weeklyPeriods?.toString() ?: "5") }
    var passingMarks by remember { mutableStateOf(subject?.passingMarks?.toString() ?: "33") }
    var totalMarks by remember { mutableStateOf(subject?.totalMarks?.toString() ?: "100") }
    var teacherName by remember { mutableStateOf(subject?.teacherName ?: "") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.padding(20.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (subject == null) "Add Subject Allocation" else "Edit Subject",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Subject Title *") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = code,
                        onValueChange = { code = it },
                        label = { Text("Subject Code") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = classGrade,
                        onValueChange = { classGrade = it },
                        label = { Text("Target Class") },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = weeklyPeriods,
                        onValueChange = { weeklyPeriods = it },
                        label = { Text("Weekly Periods") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = creditHours,
                        onValueChange = { creditHours = it },
                        label = { Text("Credit Hours") },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = passingMarks,
                        onValueChange = { passingMarks = it },
                        label = { Text("Passing Marks") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = totalMarks,
                        onValueChange = { totalMarks = it },
                        label = { Text("Total Marks") },
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = teacherName,
                    onValueChange = { teacherName = it },
                    label = { Text("Assigned Teacher") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = {
                        if (title.isNotBlank()) {
                            onSave(
                                SubjectEntity(
                                    id = subject?.id ?: "sub_${System.currentTimeMillis()}",
                                    title = title,
                                    code = code,
                                    classGrade = classGrade,
                                    creditHours = creditHours.toIntOrNull() ?: 3,
                                    weeklyPeriods = weeklyPeriods.toIntOrNull() ?: 5,
                                    passingMarks = passingMarks.toIntOrNull() ?: 33,
                                    totalMarks = totalMarks.toIntOrNull() ?: 100,
                                    teacherName = teacherName
                                )
                            )
                        }
                    }) {
                        Text("Save Subject")
                    }
                }
            }
        }
    }
}
