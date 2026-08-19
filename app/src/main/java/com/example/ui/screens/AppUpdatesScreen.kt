package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppUpdateEntity
import com.example.data.model.UserRole
import com.example.ui.theme.LocalThemePreset
import com.example.ui.viewmodel.SchoolViewModel

@Composable
fun AppUpdatesScreen(
    viewModel: SchoolViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val theme = LocalThemePreset.current
    val currentUser by viewModel.currentUser.collectAsState()
    val updates by viewModel.appUpdates.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val isPrincipal = currentUser?.role == UserRole.PRINCIPAL

    var showPublishDialog by remember { mutableStateOf(false) }
    var showSetLinkDialog by remember { mutableStateOf(false) }
    var showHowToDialog by remember { mutableStateOf(false) }
    var updateToDelete by remember { mutableStateOf<AppUpdateEntity?>(null) }
    var isCheckingUpdates by remember { mutableStateOf(false) }

    val latestUpdate = updates.firstOrNull()
    val rawApkUrl = (latestUpdate?.apkDownloadUrl?.ifBlank { settings.apkDownloadUrl } ?: settings.apkDownloadUrl).trim()
    val isLinkValid = rawApkUrl.isNotEmpty() && (rawApkUrl.startsWith("http://") || rawApkUrl.startsWith("https://")) && !rawApkUrl.contains("run.app")

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Direct 1-Tap APK Update Center Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = theme.cardBackground),
                border = androidx.compose.foundation.BorderStroke(1.5.dp, theme.cardBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFF15803D),
                            modifier = Modifier.size(52.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.DownloadForOffline,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Direct APK Update Station",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = theme.fontColorPrimary
                            )
                            Text(
                                text = "1-Click wireless download for mobile phones",
                                fontSize = 12.sp,
                                color = theme.fontColorMuted
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Version comparison box
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFF1F5F9),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("CURRENT APP", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF64748B))
                                Text("I.K.S.I v2.5.0", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                            }

                            VerticalDivider(modifier = Modifier.height(28.dp), color = Color(0xFFCBD5E1))

                            Column(horizontalAlignment = Alignment.End) {
                                Text("LATEST CLOUD BUILD", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF15803D))
                                Text(latestUpdate?.versionTag ?: "v2.5.0", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF15803D))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 1-Click APK Download Button
                    Button(
                        onClick = {
                            if (isLinkValid) {
                                try {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(rawApkUrl))
                                    context.startActivity(intent)
                                    Toast.makeText(context, "Opening APK Download Link...", Toast.LENGTH_SHORT).show()
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Error: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                                }
                            } else {
                                if (isPrincipal) {
                                    showSetLinkDialog = true
                                } else {
                                    showHowToDialog = true
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF15803D)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            if (isLinkValid) "Download Latest APK (براہِ راست ڈاؤنلوڈ)" else "Download APK / Setup Cloud Link",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Share via WhatsApp Button
                        OutlinedButton(
                            onClick = {
                                try {
                                    val msg = if (isLinkValid) {
                                        "🏫 *I.K.S.I School App Update*\n\nPlease download and install the latest official APK version of I.K.S.I App on your mobile phone from this link:\n$rawApkUrl"
                                    } else {
                                        "🏫 *I.K.S.I School App Update (v2.5.0)*\n\nPlease contact Principal Office to get the latest I.K.S.I APK update link."
                                    }
                                    val sendIntent = Intent().apply {
                                        action = Intent.ACTION_SEND
                                        putExtra(Intent.EXTRA_TEXT, msg)
                                        type = "text/plain"
                                    }
                                    context.startActivity(Intent.createChooser(sendIntent, "Share APK Link via"))
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Cannot open share menu", Toast.LENGTH_SHORT).show()
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("WhatsApp", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                        }

                        // Set / Change Link button (Principal) or How-to Guide
                        FilledTonalButton(
                            onClick = {
                                if (isPrincipal) {
                                    showSetLinkDialog = true
                                } else {
                                    showHowToDialog = true
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(if (isPrincipal) Icons.Default.Link else Icons.Default.HelpOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isPrincipal) "Set APK Link" else "Update Guide", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // Action for Principal to broadcast new update
        if (isPrincipal) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = theme.cardBackground),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, theme.primaryColor.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "📢 Broadcast New App Release",
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = theme.fontColorPrimary
                                )
                                Text(
                                    text = "Send instant update alert & APK link to all phones",
                                    fontSize = 11.5.sp,
                                    color = theme.fontColorMuted
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = { showPublishDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = theme.primaryColor),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.Campaign, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Broadcast", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Section Title: Release History
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Release Notes & Announcements (${updates.size})",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = theme.fontColorPrimary
                )
            }
        }

        if (updates.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No updates broadcasted yet.",
                        fontSize = 13.sp,
                        color = theme.fontColorMuted
                    )
                }
            }
        } else {
            items(updates, key = { it.id }) { update ->
                AppUpdateCard(
                    update = update,
                    isPrincipal = isPrincipal,
                    onDelete = { updateToDelete = update },
                    onShowBanner = { viewModel.acknowledgeAppUpdate(update.id) }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(40.dp))
        }
    }

    // Dialog: Set APK Download Link (Principal)
    if (showSetLinkDialog) {
        SetApkLinkDialog(
            currentUrl = settings.apkDownloadUrl,
            onDismiss = { showSetLinkDialog = false },
            onSave = { newUrl ->
                viewModel.setApkDownloadUrl(newUrl)
                showSetLinkDialog = false
            }
        )
    }

    // Dialog: How to Update Guide
    if (showHowToDialog) {
        HowToUpdateGuideDialog(onDismiss = { showHowToDialog = false })
    }

    // Dialog: Broadcast New Update
    if (showPublishDialog) {
        PublishUpdateDialog(
            defaultApkUrl = settings.apkDownloadUrl,
            onDismiss = { showPublishDialog = false },
            onPublish = { tag, title, notes, importance, isMandatory, apkUrl ->
                viewModel.publishAppUpdate(tag, title, notes, importance, isMandatory, apkUrl)
                showPublishDialog = false
            }
        )
    }

    // Dialog: Confirm Delete
    updateToDelete?.let { update ->
        AlertDialog(
            onDismissRequest = { updateToDelete = null },
            title = { Text("Delete Update Notice?") },
            text = { Text("Are you sure you want to remove the broadcast for '${update.title}'?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteAppUpdate(update)
                        updateToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { updateToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun SetApkLinkDialog(
    currentUrl: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var urlInput by remember { mutableStateOf(currentUrl) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Set Direct Cloud APK Link",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFEFF6FF),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFBFDBFE)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "💡 How to enable 1-Click APK update for everyone:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = Color(0xFF1E40AF)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "1. Download the APK file from Google AI Studio top bar (⬇️ / Settings -> Download APK).\n2. Upload it to your Google Drive / MediaFire.\n3. Make link 'Anyone with link can view/download'.\n4. Paste the link below and click Save!",
                            fontSize = 11.5.sp,
                            lineHeight = 16.sp,
                            color = Color(0xFF1E3A8A)
                        )
                    }
                }

                OutlinedTextField(
                    value = urlInput,
                    onValueChange = { urlInput = it },
                    label = { Text("Google Drive / Cloud APK Share Link") },
                    placeholder = { Text("https://drive.google.com/file/d/...") },
                    singleLine = false,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(urlInput.trim()) }
            ) {
                Text("Save Link")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun HowToUpdateGuideDialog(
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "How to Update I.K.S.I App",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFF8FAFC),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "📱 2 Easy Ways to Get Latest Version:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color(0xFF0F172A)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "• Method 1 (Direct Download from Studio):\nIn Google AI Studio on your computer/mobile browser, click the Download (⬇️) icon in the top header and select 'Download APK'.\n\n• Method 2 (WhatsApp Share Link):\nPrincipal can send the direct Google Drive APK download link on WhatsApp for 1-tap installation.",
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            color = Color(0xFF334155)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Got it")
            }
        }
    )
}

@Composable
private fun AppUpdateCard(
    update: AppUpdateEntity,
    isPrincipal: Boolean,
    onDelete: () -> Unit,
    onShowBanner: () -> Unit
) {
    val theme = LocalThemePreset.current
    val context = LocalContext.current
    val rawUrl = update.apkDownloadUrl.trim()
    val isLinkValid = rawUrl.isNotEmpty() && (rawUrl.startsWith("http://") || rawUrl.startsWith("https://")) && !rawUrl.contains("run.app")

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = theme.cardBackground),
        border = androidx.compose.foundation.BorderStroke(1.dp, theme.cardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = theme.primaryColor.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = update.versionTag,
                            color = theme.primaryColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = update.broadcastDate,
                        fontSize = 11.5.sp,
                        color = theme.fontColorMuted
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = when (update.importance) {
                        "CRITICAL" -> Color(0xFFFEE2E2)
                        "HIGH" -> Color(0xFFFFEDD5)
                        else -> Color(0xFFEFF6FF)
                    }
                ) {
                    Text(
                        text = update.importance,
                        color = when (update.importance) {
                            "CRITICAL" -> Color(0xFFB91C1C)
                            "HIGH" -> Color(0xFFC2410C)
                            else -> Color(0xFF1D4ED8)
                        },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = update.title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = theme.fontColorPrimary
            )

            Spacer(modifier = Modifier.height(6.dp))

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0xFFF8FAFC)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = update.releaseNotes,
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp,
                        color = Color(0xFF334155)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Published by: ${update.publishedBy}",
                    fontSize = 11.sp,
                    color = theme.fontColorMuted
                )

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (isLinkValid) {
                        FilledTonalButton(
                            onClick = {
                                try {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(rawUrl))
                                    context.startActivity(intent)
                                } catch (_: Exception) {}
                            },
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Get APK", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (isPrincipal) {
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                Icons.Default.DeleteOutline,
                                contentDescription = "Delete broadcast",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PublishUpdateDialog(
    defaultApkUrl: String,
    onDismiss: () -> Unit,
    onPublish: (tag: String, title: String, notes: String, importance: String, isMandatory: Boolean, apkUrl: String) -> Unit
) {
    var versionTag by remember { mutableStateOf("v2.6.0") }
    var title by remember { mutableStateOf("") }
    var releaseNotes by remember { mutableStateOf("") }
    var importance by remember { mutableStateOf("HIGH") }
    var isMandatory by remember { mutableStateOf(false) }
    var apkUrl by remember { mutableStateOf(defaultApkUrl) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Broadcast New App Update",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = versionTag,
                    onValueChange = { versionTag = it },
                    label = { Text("Version Tag (e.g. v2.6.0)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Update Headline / Title *") },
                    placeholder = { Text("e.g. New Timetable & Homework Diary Update") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = releaseNotes,
                    onValueChange = { releaseNotes = it },
                    label = { Text("Release Notes & Changelog *") },
                    placeholder = { Text("• Direct 1-click APK download enabled\n• Student & Teacher portal improvements") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = apkUrl,
                    onValueChange = { apkUrl = it },
                    label = { Text("Google Drive / Direct APK URL (Optional)") },
                    placeholder = { Text("https://drive.google.com/file/d/...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Priority Level:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = importance == "NORMAL",
                        onClick = { importance = "NORMAL" },
                        label = { Text("Normal", fontSize = 11.sp) },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = importance == "HIGH",
                        onClick = { importance = "HIGH" },
                        label = { Text("High", fontSize = 11.sp) },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = importance == "CRITICAL",
                        onClick = { importance = "CRITICAL" },
                        label = { Text("Critical", fontSize = 11.sp) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotEmpty() && releaseNotes.isNotEmpty()) {
                        onPublish(versionTag, title, releaseNotes, importance, isMandatory, apkUrl)
                    }
                },
                enabled = title.isNotEmpty() && releaseNotes.isNotEmpty()
            ) {
                Text("Broadcast to Devices")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
