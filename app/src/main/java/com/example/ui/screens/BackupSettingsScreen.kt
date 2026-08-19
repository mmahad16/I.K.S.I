package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.SchoolSettingsEntity
import com.example.ui.components.ConfirmDialog
import com.example.ui.viewmodel.SchoolViewModel
import kotlinx.coroutines.launch

@Composable
fun BackupSettingsScreen(
    viewModel: SchoolViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val settings by viewModel.settings.collectAsState()

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf("Institute Profile", "Backup & Restore")

    // Institute Form State
    var schoolName by remember(settings) { mutableStateOf(settings.schoolName) }
    var tagline by remember(settings) { mutableStateOf(settings.tagline) }
    var registrationNo by remember(settings) { mutableStateOf(settings.registrationNo) }
    var phone by remember(settings) { mutableStateOf(settings.phone) }
    var email by remember(settings) { mutableStateOf(settings.email) }
    var address by remember(settings) { mutableStateOf(settings.address) }
    var currencySymbol by remember(settings) { mutableStateOf(settings.currencySymbol) }
    var academicYear by remember(settings) { mutableStateOf(settings.academicYear) }
    var gradeAPlusThreshold by remember(settings) { mutableStateOf(settings.gradeAPlusThreshold.toString()) }
    var gradeAThreshold by remember(settings) { mutableStateOf(settings.gradeAThreshold.toString()) }
    var gradeBThreshold by remember(settings) { mutableStateOf(settings.gradeBThreshold.toString()) }
    var gradeCThreshold by remember(settings) { mutableStateOf(settings.gradeCThreshold.toString()) }
    var gradeDThreshold by remember(settings) { mutableStateOf(settings.gradeDThreshold.toString()) }

    var isRestoreDialogOpen by remember { mutableStateOf(false) }
    var isResetConfirmOpen by remember { mutableStateOf(false) }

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
                    text = { Text(title, fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        when (selectedTabIndex) {
            0 -> {
                // Institute Profile Form
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("General Institute Configuration", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.primary)

                    OutlinedTextField(
                        value = schoolName,
                        onValueChange = { schoolName = it },
                        label = { Text("School Name *") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = tagline,
                        onValueChange = { tagline = it },
                        label = { Text("Motto / Tagline") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = registrationNo,
                            onValueChange = { registrationNo = it },
                            label = { Text("Registration #") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = academicYear,
                            onValueChange = { academicYear = it },
                            label = { Text("Academic Year") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("Phone Contact") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Official Email") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        label = { Text("Campus Address") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = currencySymbol,
                        onValueChange = { currencySymbol = it },
                        label = { Text("Currency Symbol (e.g. Rs, $, €)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Examination Grading Criteria (% Thresholds)", fontWeight = FontWeight.Bold, fontSize = 13.sp)

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(value = gradeAPlusThreshold, onValueChange = { gradeAPlusThreshold = it }, label = { Text("A+ (%)") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = gradeAThreshold, onValueChange = { gradeAThreshold = it }, label = { Text("A (%)") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = gradeBThreshold, onValueChange = { gradeBThreshold = it }, label = { Text("B (%)") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = gradeCThreshold, onValueChange = { gradeCThreshold = it }, label = { Text("C (%)") }, modifier = Modifier.weight(1f))
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = {
                            val updated = settings.copy(
                                schoolName = schoolName,
                                tagline = tagline,
                                registrationNo = registrationNo,
                                phone = phone,
                                email = email,
                                address = address,
                                currencySymbol = currencySymbol,
                                academicYear = academicYear,
                                gradeAPlusThreshold = gradeAPlusThreshold.toIntOrNull() ?: 90,
                                gradeAThreshold = gradeAThreshold.toIntOrNull() ?: 80,
                                gradeBThreshold = gradeBThreshold.toIntOrNull() ?: 70,
                                gradeCThreshold = gradeCThreshold.toIntOrNull() ?: 60,
                                gradeDThreshold = gradeDThreshold.toIntOrNull() ?: 50
                            )
                            viewModel.saveSettings(updated)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save Institute Profile")
                    }

                    Spacer(modifier = Modifier.height(80.dp))
                }
            }

            1 -> {
                // Backup & Restore
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CloudDownload, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Export Full System Backup", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            }
                            Text(
                                "Create an encrypted, portable JSON snapshot of all students, faculty, fee invoices, examination records, library books, and operating expenses.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        coroutineScope.launch {
                                            val json = viewModel.getBackupJson()
                                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            val clip = ClipData.newPlainText("EduManage Backup", json)
                                            clipboard.setPrimaryClip(clip)
                                            viewModel.showMessage("Backup copied to clipboard (${json.length} bytes)")
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Copy JSON", fontSize = 12.sp)
                                }

                                FilledTonalButton(
                                    onClick = {
                                        coroutineScope.launch {
                                            val json = viewModel.getBackupJson()
                                            val intent = Intent().apply {
                                                action = Intent.ACTION_SEND
                                                putExtra(Intent.EXTRA_TEXT, json)
                                                type = "application/json"
                                            }
                                            context.startActivity(Intent.createChooser(intent, "Export EduManage Backup"))
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Share File", fontSize = 12.sp)
                                }
                            }
                        }
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CloudUpload, contentDescription = null, tint = Color(0xFF16A34A))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Restore Database from Backup", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            }
                            Text(
                                "Paste any previously exported EduManage JSON backup to restore complete school records.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Button(
                                onClick = { isRestoreDialogOpen = true },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Restore, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Paste & Restore JSON Backup")
                            }
                        }
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2))
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFB91C1C))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Factory Reset Database", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFFB91C1C))
                            }
                            Text(
                                "Reset the application to the default starter dataset with pre-seeded students, faculty, fee invoices, and exam results.",
                                fontSize = 12.sp,
                                color = Color(0xFF991B1B)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedButton(
                                onClick = { isResetConfirmOpen = true },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFB91C1C)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Reset to Initial Demo Data")
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(80.dp))
                }
            }
        }
    }

    if (isRestoreDialogOpen) {
        RestoreJsonDialog(
            onDismiss = { isRestoreDialogOpen = false },
            onRestore = { json ->
                coroutineScope.launch {
                    viewModel.restoreFromJson(json)
                    isRestoreDialogOpen = false
                }
            }
        )
    }

    if (isResetConfirmOpen) {
        ConfirmDialog(
            title = "Factory Reset Database?",
            message = "This will overwrite all current changes and reset the database to the rich initial demo dataset.",
            confirmLabel = "Reset Database",
            onConfirm = {
                viewModel.factoryReset()
                isResetConfirmOpen = false
            },
            onDismiss = { isResetConfirmOpen = false }
        )
    }
}

@Composable
fun RestoreJsonDialog(
    onDismiss: () -> Unit,
    onRestore: (String) -> Unit
) {
    var jsonInput by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp), shape = RoundedCornerShape(16.dp)) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Restore Database", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("Paste your exported JSON backup below:", fontSize = 12.sp, color = Color.Gray)
                OutlinedTextField(
                    value = jsonInput,
                    onValueChange = { jsonInput = it },
                    label = { Text("Backup JSON String") },
                    modifier = Modifier.fillMaxWidth().height(160.dp),
                    maxLines = 8
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (jsonInput.isNotBlank()) {
                                onRestore(jsonInput.trim())
                            }
                        },
                        enabled = jsonInput.isNotBlank()
                    ) {
                        Text("Restore Now")
                    }
                }
            }
        }
    }
}
