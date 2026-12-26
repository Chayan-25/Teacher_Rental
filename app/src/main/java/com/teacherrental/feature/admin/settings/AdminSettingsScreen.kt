package com.teacherrental.feature.admin.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.teacherrental.core.ui.theme.AdminPalette
import com.teacherrental.core.ui.theme.ErrorRose
import com.teacherrental.core.ui.theme.SuccessEmerald
import com.teacherrental.di.AppModule
import kotlinx.coroutines.launch

@Composable
fun AdminSettingsScreen(onBack: () -> Unit) {
    val settings by AppModule.adminRepository.settings.collectAsState()
    val subjects by AppModule.adminRepository.subjects.collectAsState()
    val scope = rememberCoroutineScope()

    var brokerageText by remember(settings.brokeragePercent) { mutableStateOf(settings.brokeragePercent.toString()) }
    var cancelHoursText by remember(settings.cancellationPolicyHours) { mutableStateOf(settings.cancellationPolicyHours.toString()) }
    var autoApproveUpdates by remember(settings.autoApproveVerifiedUpdates) { mutableStateOf(settings.autoApproveVerifiedUpdates) }
    var newSubjectName by remember { mutableStateOf("") }
    var newSubjectCategory by remember { mutableStateOf("STEM") }
    var announcementTitle by remember { mutableStateOf("") }
    var announcementMsg by remember { mutableStateOf("") }
    var feedback by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AdminPalette.Background)
            .verticalScroll(rememberScrollState())
            .padding(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = AdminPalette.TextPrimary)
            }
            Text("Platform Settings", style = MaterialTheme.typography.headlineMedium, color = AdminPalette.TextPrimary)
        }

        if (feedback != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                feedback.orEmpty(),
                color = if (isError) ErrorRose else SuccessEmerald,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Brokerage & Policies
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = AdminPalette.Card),
            border = BorderStroke(1.dp, AdminPalette.Border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Brokerage & Policies", style = MaterialTheme.typography.titleMedium, color = AdminPalette.TextPrimary)
                OutlinedTextField(
                    value = brokerageText,
                    onValueChange = { brokerageText = it },
                    label = { Text("Brokerage Percentage (%)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = cancelHoursText,
                    onValueChange = { cancelHoursText = it },
                    label = { Text("Free Cancellation Window (hours)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Auto-approve verified teacher edits",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AdminPalette.TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(checked = autoApproveUpdates, onCheckedChange = { autoApproveUpdates = it })
                }
                Button(
                    onClick = {
                        val brokerage = brokerageText.toDoubleOrNull()
                        val cancelHrs = cancelHoursText.toIntOrNull()
                        if (brokerage == null || brokerage !in 0.0..50.0) {
                            isError = true
                            feedback = "Enter a valid brokerage percentage between 0 and 50."
                            return@Button
                        }
                        if (cancelHrs == null || cancelHrs !in 1..168) {
                            isError = true
                            feedback = "Cancellation window must be between 1 and 168 hours."
                            return@Button
                        }
                        scope.launch {
                            AppModule.adminRepository.updateSettings(
                                settings.copy(
                                    brokeragePercent = brokerage,
                                    cancellationPolicyHours = cancelHrs,
                                    autoApproveVerifiedUpdates = autoApproveUpdates
                                )
                            )
                            isError = false
                            feedback = "Platform settings saved (${brokerage}% brokerage, ${cancelHrs}h cancel window)."
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Save Policies")
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Manage Subjects
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = AdminPalette.Card),
            border = BorderStroke(1.dp, AdminPalette.Border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Subjects Catalog", style = MaterialTheme.typography.titleMedium, color = AdminPalette.TextPrimary)
                subjects.forEach { subj ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${subj.name} (${subj.category})", color = AdminPalette.TextPrimary)
                        IconButton(onClick = {
                            scope.launch { AppModule.adminRepository.removeSubject(subj.subjectId) }
                        }) {
                            Icon(Icons.Outlined.Delete, contentDescription = "Remove", tint = ErrorRose)
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newSubjectName,
                        onValueChange = { newSubjectName = it },
                        label = { Text("New Subject") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = newSubjectCategory,
                        onValueChange = { newSubjectCategory = it },
                        label = { Text("Category") },
                        modifier = Modifier.weight(0.8f)
                    )
                }
                OutlinedButton(onClick = {
                    if (newSubjectName.isBlank()) {
                        isError = true
                        feedback = "Enter a subject name first."
                        return@OutlinedButton
                    }
                    scope.launch {
                        AppModule.adminRepository.addSubject(newSubjectName, newSubjectCategory)
                        newSubjectName = ""
                        isError = false
                        feedback = "Subject added."
                    }
                }) {
                    Text("Add Subject")
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Send Announcement
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = AdminPalette.Card),
            border = BorderStroke(1.dp, AdminPalette.Border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Send Announcement", style = MaterialTheme.typography.titleMedium, color = AdminPalette.TextPrimary)
                OutlinedTextField(
                    value = announcementTitle,
                    onValueChange = { announcementTitle = it },
                    label = { Text("Title") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = announcementMsg,
                    onValueChange = { announcementMsg = it },
                    label = { Text("Message") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        if (announcementTitle.isBlank() || announcementMsg.isBlank()) {
                            isError = true
                            feedback = "Announcement title and message cannot be empty."
                            return@Button
                        }
                        scope.launch {
                            AppModule.adminRepository.sendAnnouncement(announcementTitle, announcementMsg)
                            announcementTitle = ""
                            announcementMsg = ""
                            isError = false
                            feedback = "Announcement broadcast to all users."
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Broadcast Notification")
                }
            }
        }
    }
}
