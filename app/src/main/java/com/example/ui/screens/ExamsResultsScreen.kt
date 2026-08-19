package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.*
import com.example.ui.components.ConfirmDialog
import com.example.ui.components.StatusBadge
import com.example.ui.viewmodel.ActivePrintDocument
import com.example.ui.viewmodel.SchoolViewModel

@Composable
fun ExamsResultsScreen(
    viewModel: SchoolViewModel,
    modifier: Modifier = Modifier
) {
    val examTerms by viewModel.examTerms.collectAsState()
    val examMarks by viewModel.examMarks.collectAsState()
    val students by viewModel.students.collectAsState()
    val subjects by viewModel.subjects.collectAsState()
    val classes by viewModel.classes.collectAsState()
    val settings by viewModel.settings.collectAsState()

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf("Exam Terms", "Marks Entry", "DMC Result Cards")

    var isTermFormOpen by remember { mutableStateOf(false) }
    var termToEdit by remember { mutableStateOf<ExamTermEntity?>(null) }
    var termToDelete by remember { mutableStateOf<ExamTermEntity?>(null) }

    // Marks Entry Filters
    var selectedTermForMarks by remember { mutableStateOf(examTerms.firstOrNull()) }
    var selectedClassForMarks by remember { mutableStateOf("Grade 10") }
    var selectedSubjectForMarks by remember { mutableStateOf(subjects.firstOrNull()) }

    // DMC Tab Filters
    var selectedStudentForDmc by remember { mutableStateOf(students.firstOrNull()) }
    var selectedTermForDmc by remember { mutableStateOf(examTerms.firstOrNull()) }

    Scaffold(
        floatingActionButton = {
            if (selectedTabIndex == 0) {
                FloatingActionButton(
                    onClick = {
                        termToEdit = null
                        isTermFormOpen = true
                    },
                    containerColor = MaterialTheme.colorScheme.primary
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Exam Term", tint = Color.White)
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
                    // Exam Terms Tab
                    if (examTerms.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No exam terms found. Tap + to create.", color = MaterialTheme.colorScheme.outline)
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 80.dp)
                        ) {
                            items(examTerms, key = { it.id }) { term ->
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
                                                Text(term.title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF1E3A8A))
                                                StatusBadge(status = term.status)
                                            }
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text("Academic Year: ${term.academicYear} • Starts: ${term.startDate} to ${term.endDate}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Row {
                                            IconButton(onClick = {
                                                termToEdit = term
                                                isTermFormOpen = true
                                            }) {
                                                Icon(Icons.Default.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.primary)
                                            }
                                            IconButton(onClick = { termToDelete = term }) {
                                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    // Marks Entry Tab
                    val targetStudents = students.filter { it.classGrade == selectedClassForMarks }
                    val currentTerm = selectedTermForMarks ?: examTerms.firstOrNull()
                    val currentSub = selectedSubjectForMarks ?: subjects.firstOrNull()

                    Column(modifier = Modifier.fillMaxSize()) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Select Exam Term & Subject:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    examTerms.take(3).forEach { t ->
                                        FilterChip(
                                            selected = (currentTerm?.id == t.id),
                                            onClick = { selectedTermForMarks = t },
                                            label = { Text(t.title.take(12), fontSize = 11.sp) }
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        if (targetStudents.isEmpty() || currentTerm == null || currentSub == null) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text("Ensure students and subjects are available.", color = MaterialTheme.colorScheme.outline)
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                contentPadding = PaddingValues(bottom = 80.dp)
                            ) {
                                items(targetStudents, key = { it.id }) { std ->
                                    val existingMark = examMarks.find {
                                        it.studentId == std.id &&
                                        it.examTermId == currentTerm.id &&
                                        it.subjectTitle == currentSub.title
                                    }

                                    MarksEntryRow(
                                        student = std,
                                        subject = currentSub,
                                        term = currentTerm,
                                        existingMark = existingMark,
                                        settings = settings,
                                        onSaveMark = { mark -> viewModel.saveExamMark(mark) }
                                    )
                                }
                            }
                        }
                    }
                }

                2 -> {
                    // DMC Result Cards Tab
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Select Candidate for DMC Generation:", fontWeight = FontWeight.Bold, fontSize = 14.sp)

                        students.take(8).forEach { std ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedStudentForDmc = std },
                                shape = RoundedCornerShape(10.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (selectedStudentForDmc?.id == std.id) Color(0xFFEFF6FF) else MaterialTheme.colorScheme.surface
                                ),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(std.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Text("Roll #${std.rollNo} • ${std.classGrade} (${std.section})", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                                    }
                                    RadioButton(
                                        selected = selectedStudentForDmc?.id == std.id,
                                        onClick = { selectedStudentForDmc = std }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        val targetStudent = selectedStudentForDmc ?: students.firstOrNull()
                        val targetTerm = selectedTermForDmc ?: examTerms.firstOrNull()

                        if (targetStudent != null && targetTerm != null) {
                            val candidateMarks = examMarks.filter {
                                (it.studentId == targetStudent.id || it.rollNo == targetStudent.rollNo) &&
                                it.examTermId == targetTerm.id
                            }

                            Button(
                                onClick = {
                                    viewModel.openPrintDocument(
                                        ActivePrintDocument.DmcResultCard(
                                            student = targetStudent,
                                            term = targetTerm,
                                            marks = candidateMarks
                                        )
                                    )
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Print, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Generate Official DMC Result Card")
                            }
                        }
                    }
                }
            }
        }
    }

    if (isTermFormOpen) {
        ExamTermFormDialog(
            term = termToEdit,
            onDismiss = { isTermFormOpen = false },
            onSave = { newTerm ->
                viewModel.saveExamTerm(newTerm)
                isTermFormOpen = false
            }
        )
    }

    if (termToDelete != null) {
        ConfirmDialog(
            title = "Delete Exam Term?",
            message = "Are you sure you want to delete ${termToDelete!!.title}?",
            confirmLabel = "Delete",
            onConfirm = {
                viewModel.deleteExamTerm(termToDelete!!)
                termToDelete = null
            },
            onDismiss = { termToDelete = null }
        )
    }
}

@Composable
fun MarksEntryRow(
    student: StudentEntity,
    subject: SubjectEntity,
    term: ExamTermEntity,
    existingMark: ExamMarkEntity?,
    settings: SchoolSettingsEntity,
    onSaveMark: (ExamMarkEntity) -> Unit
) {
    var theoryInput by remember(existingMark) { mutableStateOf(existingMark?.theoryMarks?.toString() ?: "75") }
    var practicalInput by remember(existingMark) { mutableStateOf(existingMark?.practicalMarks?.toString() ?: "18") }

    val theoryVal = theoryInput.toDoubleOrNull() ?: 0.0
    val practicalVal = practicalInput.toDoubleOrNull() ?: 0.0
    val totalVal = theoryVal + practicalVal
    val maxVal = subject.totalMarks.toDouble().coerceAtLeast(100.0)
    val pct = (totalVal / maxVal) * 100.0

    val grade = when {
        pct >= settings.gradeAPlusThreshold -> "A+"
        pct >= settings.gradeAThreshold -> "A"
        pct >= settings.gradeBThreshold -> "B"
        pct >= settings.gradeCThreshold -> "C"
        pct >= settings.gradeDThreshold -> "D"
        else -> "FAIL"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1.5f)) {
                Text(student.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text("Roll #${student.rollNo} • ${subject.title}", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                Text("Grade: $grade (${String.format("%.0f%%", pct)})", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = if (grade != "FAIL") Color(0xFF15803D) else Color(0xFFB91C1C))
            }

            Row(
                modifier = Modifier.weight(2f),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = theoryInput,
                    onValueChange = {
                        theoryInput = it
                        val t = it.toDoubleOrNull() ?: 0.0
                        val p = practicalInput.toDoubleOrNull() ?: 0.0
                        val tot = t + p
                        val pCent = (tot / maxVal) * 100.0
                        val g = when {
                            pCent >= settings.gradeAPlusThreshold -> "A+"
                            pCent >= settings.gradeAThreshold -> "A"
                            pCent >= settings.gradeBThreshold -> "B"
                            pCent >= settings.gradeCThreshold -> "C"
                            pCent >= settings.gradeDThreshold -> "D"
                            else -> "FAIL"
                        }
                        onSaveMark(
                            ExamMarkEntity(
                                id = "mark_${student.id}_${term.id}_${subject.id}",
                                examTermId = term.id,
                                studentId = student.id,
                                studentName = student.name,
                                rollNo = student.rollNo,
                                classGrade = student.classGrade,
                                section = student.section,
                                subjectTitle = subject.title,
                                subjectCode = subject.code,
                                theoryMarks = t,
                                practicalMarks = p,
                                totalMarks = tot,
                                maxMarks = maxVal,
                                grade = g,
                                remarks = "Good"
                            )
                        )
                    },
                    label = { Text("Theory", fontSize = 10.sp) },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )

                OutlinedTextField(
                    value = practicalInput,
                    onValueChange = {
                        practicalInput = it
                        val t = theoryInput.toDoubleOrNull() ?: 0.0
                        val p = it.toDoubleOrNull() ?: 0.0
                        val tot = t + p
                        val pCent = (tot / maxVal) * 100.0
                        val g = when {
                            pCent >= settings.gradeAPlusThreshold -> "A+"
                            pCent >= settings.gradeAThreshold -> "A"
                            pCent >= settings.gradeBThreshold -> "B"
                            pCent >= settings.gradeCThreshold -> "C"
                            pCent >= settings.gradeDThreshold -> "D"
                            else -> "FAIL"
                        }
                        onSaveMark(
                            ExamMarkEntity(
                                id = "mark_${student.id}_${term.id}_${subject.id}",
                                examTermId = term.id,
                                studentId = student.id,
                                studentName = student.name,
                                rollNo = student.rollNo,
                                classGrade = student.classGrade,
                                section = student.section,
                                subjectTitle = subject.title,
                                subjectCode = subject.code,
                                theoryMarks = t,
                                practicalMarks = p,
                                totalMarks = tot,
                                maxMarks = maxVal,
                                grade = g,
                                remarks = "Good"
                            )
                        )
                    },
                    label = { Text("Prac", fontSize = 10.sp) },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }
        }
    }
}

@Composable
fun ExamTermFormDialog(
    term: ExamTermEntity?,
    onDismiss: () -> Unit,
    onSave: (ExamTermEntity) -> Unit
) {
    var title by remember { mutableStateOf(term?.title ?: "Annual Examination 2026") }
    var academicYear by remember { mutableStateOf(term?.academicYear ?: "2026-2027") }
    var startDate by remember { mutableStateOf(term?.startDate ?: "2026-09-01") }
    var endDate by remember { mutableStateOf(term?.endDate ?: "2026-09-15") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (term == null) "Create Exam Term" else "Edit Exam Term",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Term Title *") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = academicYear,
                    onValueChange = { academicYear = it },
                    label = { Text("Academic Year") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = startDate,
                        onValueChange = { startDate = it },
                        label = { Text("Start Date") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = endDate,
                        onValueChange = { endDate = it },
                        label = { Text("End Date") },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = {
                        if (title.isNotBlank()) {
                            onSave(
                                ExamTermEntity(
                                    id = term?.id ?: "term_${System.currentTimeMillis()}",
                                    title = title,
                                    academicYear = academicYear,
                                    startDate = startDate,
                                    endDate = endDate,
                                    status = "UPCOMING"
                                )
                            )
                        }
                    }) {
                        Text("Save Term")
                    }
                }
            }
        }
    }
}
