package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import com.example.data.model.TimetableSlotEntity
import com.example.ui.components.ConfirmDialog
import com.example.ui.viewmodel.SchoolViewModel

@Composable
fun TimetableScreen(
    viewModel: SchoolViewModel,
    modifier: Modifier = Modifier
) {
    val timetable by viewModel.timetable.collectAsState()
    val classes by viewModel.classes.collectAsState()
    val subjects by viewModel.subjects.collectAsState()
    val teachers by viewModel.teachers.collectAsState()

    var selectedDay by remember { mutableStateOf("Monday") }
    var selectedClass by remember { mutableStateOf("Grade 10") }
    var selectedSection by remember { mutableStateOf("A") }

    var isFormOpen by remember { mutableStateOf(false) }
    var slotToEdit by remember { mutableStateOf<TimetableSlotEntity?>(null) }
    var slotToDelete by remember { mutableStateOf<TimetableSlotEntity?>(null) }

    val days = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")
    val classGrades = remember(classes) {
        classes.map { it.gradeName }.distinct().ifEmpty { listOf("Grade 10", "Grade 9", "Grade 8") }
    }

    val filteredSlots = remember(timetable, selectedDay, selectedClass, selectedSection) {
        timetable.filter { slot: TimetableSlotEntity ->
            slot.dayOfWeek.equals(selectedDay, ignoreCase = true) &&
            slot.classGrade == selectedClass &&
            slot.section == selectedSection
        }.sortedBy { slot: TimetableSlotEntity -> slot.periodNo }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    slotToEdit = null
                    isFormOpen = true
                },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Timetable Slot", tint = Color.White)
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

            // Day Selector Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                days.forEach { day ->
                    FilterChip(
                        selected = selectedDay == day,
                        onClick = { selectedDay = day },
                        label = { Text(day, fontWeight = FontWeight.SemiBold, fontSize = 12.sp) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Class Selector Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                classGrades.forEach { cls ->
                    FilterChip(
                        selected = selectedClass == cls,
                        onClick = { selectedClass = cls },
                        label = { Text("$cls (Sec $selectedSection)", fontSize = 11.sp) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Schedule for $selectedDay ($selectedClass-$selectedSection)",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (filteredSlots.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No periods scheduled for $selectedDay. Tap + to add.", color = MaterialTheme.colorScheme.outline)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(filteredSlots, key = { it.id }) { slot ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        color = Color(0xFF1E3A8A),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text("P${slot.periodNo}", color = Color.White, fontWeight = FontWeight.Black, fontSize = 14.sp)
                                            Text(slot.timeSlot.take(5), color = Color(0xFF93C5FD), fontSize = 9.sp)
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column {
                                        Text(slot.subjectTitle, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        Text("Teacher: ${slot.teacherName}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("${slot.timeSlot} • ${slot.roomNo}", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                                    }
                                }

                                Row {
                                    IconButton(onClick = {
                                        slotToEdit = slot
                                        isFormOpen = true
                                    }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.primary)
                                    }
                                    IconButton(onClick = { slotToDelete = slot }) {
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

    if (isFormOpen) {
        TimetableSlotDialog(
            slot = slotToEdit,
            defaultDay = selectedDay,
            defaultClass = selectedClass,
            defaultSection = selectedSection,
            subjects = subjects.map { it.title },
            teachers = teachers.map { it.name },
            onDismiss = { isFormOpen = false },
            onSave = { newSlot ->
                viewModel.saveTimetableSlot(newSlot)
                isFormOpen = false
            }
        )
    }

    if (slotToDelete != null) {
        ConfirmDialog(
            title = "Delete Period?",
            message = "Remove Period ${slotToDelete!!.periodNo} (${slotToDelete!!.subjectTitle})?",
            confirmLabel = "Delete",
            onConfirm = {
                viewModel.deleteTimetableSlot(slotToDelete!!)
                slotToDelete = null
            },
            onDismiss = { slotToDelete = null }
        )
    }
}

@Composable
fun TimetableSlotDialog(
    slot: TimetableSlotEntity?,
    defaultDay: String,
    defaultClass: String,
    defaultSection: String,
    subjects: List<String>,
    teachers: List<String>,
    onDismiss: () -> Unit,
    onSave: (TimetableSlotEntity) -> Unit
) {
    var dayOfWeek by remember { mutableStateOf(slot?.dayOfWeek ?: defaultDay) }
    var classGrade by remember { mutableStateOf(slot?.classGrade ?: defaultClass) }
    var section by remember { mutableStateOf(slot?.section ?: defaultSection) }
    var subjectTitle by remember { mutableStateOf(slot?.subjectTitle ?: if (subjects.isNotEmpty()) subjects.first() else "Mathematics") }
    var teacherName by remember { mutableStateOf(slot?.teacherName ?: if (teachers.isNotEmpty()) teachers.first() else "") }
    var periodNo by remember { mutableStateOf(slot?.periodNo?.toString() ?: "1") }
    var timeSlot by remember { mutableStateOf(slot?.timeSlot ?: "08:30 - 09:15") }
    var roomNo by remember { mutableStateOf(slot?.roomNo ?: "Room 101") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (slot == null) "Add Timetable Slot" else "Edit Timetable Slot",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = dayOfWeek,
                        onValueChange = { dayOfWeek = it },
                        label = { Text("Day of Week") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = periodNo,
                        onValueChange = { periodNo = it },
                        label = { Text("Period #") },
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = subjectTitle,
                    onValueChange = { subjectTitle = it },
                    label = { Text("Subject Title *") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = teacherName,
                    onValueChange = { teacherName = it },
                    label = { Text("Teacher Name") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = timeSlot,
                    onValueChange = { timeSlot = it },
                    label = { Text("Time Slot (e.g. 08:30 - 09:15)") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = roomNo,
                    onValueChange = { roomNo = it },
                    label = { Text("Room No") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = {
                        if (subjectTitle.isNotBlank()) {
                            onSave(
                                TimetableSlotEntity(
                                    id = slot?.id ?: "tt_${System.currentTimeMillis()}",
                                    classGrade = classGrade,
                                    section = section,
                                    dayOfWeek = dayOfWeek,
                                    periodNo = periodNo.toIntOrNull() ?: 1,
                                    timeSlot = timeSlot,
                                    subjectTitle = subjectTitle,
                                    teacherName = teacherName,
                                    roomNo = roomNo
                                )
                            )
                        }
                    }) {
                        Text("Save Slot")
                    }
                }
            }
        }
    }
}
