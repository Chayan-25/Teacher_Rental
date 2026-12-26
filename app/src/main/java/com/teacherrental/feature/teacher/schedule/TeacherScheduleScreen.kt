package com.teacherrental.feature.teacher.schedule

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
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
import com.teacherrental.core.ui.components.FullWidthAppButton
import com.teacherrental.core.ui.theme.AvailableGreen
import com.teacherrental.core.ui.theme.BorderLight
import com.teacherrental.core.ui.theme.SurfaceCardLight
import com.teacherrental.di.AppModule
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TeacherScheduleScreen(onBack: () -> Unit) {
    val currentUser by AppModule.authRepository.currentUser.collectAsState()
    val teachers by AppModule.teacherRepository.teachers.collectAsState()
    val teacher = teachers.firstOrNull { it.uid == currentUser?.uid }
    val scope = rememberCoroutineScope()

    val allSlots = listOf("09:00 AM", "11:00 AM", "01:00 PM", "03:00 PM", "05:30 PM", "07:00 PM", "08:30 PM")
    var selectedSlots by remember(teacher?.uid) {
        mutableStateOf(teacher?.availableSlots?.toSet() ?: setOf("09:00 AM", "05:30 PM"))
    }
    var isAvailable by remember(teacher?.uid) { mutableStateOf(teacher?.isAvailable ?: true) }
    var holidayInput by remember { mutableStateOf("") }
    var holidays by remember(teacher?.uid) { mutableStateOf(teacher?.holidays ?: emptyList()) }
    var savedNote by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text("Availability & Holidays", style = MaterialTheme.typography.headlineMedium)
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (teacher == null) {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceCardLight),
                border = BorderStroke(1.dp, BorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("Profile Pending Verification", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Submit your teacher application and wait for admin approval before managing your live schedule.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            return@Column
        }

        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceCardLight),
            border = BorderStroke(1.dp, BorderLight),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Accepting New Bookings", style = MaterialTheme.typography.titleMedium)
                        Text("Visible to students searching tutors", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = isAvailable, onCheckedChange = { isAvailable = it })
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text("Active Time Slots", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    allSlots.forEach { slot ->
                        FilterChip(
                            selected = slot in selectedSlots,
                            onClick = {
                                selectedSlots = if (slot in selectedSlots) selectedSlots - slot else selectedSlots + slot
                            },
                            label = { Text(slot) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text("Holidays & Blocked Dates", style = MaterialTheme.typography.labelLarge)
                Spacer(modifier = Modifier.height(6.dp))
                if (holidays.isEmpty()) {
                    Text(
                        "No blocked dates yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    holidays.forEach { h ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("• $h", style = MaterialTheme.typography.bodyMedium)
                            IconButton(onClick = { holidays = holidays - h }) {
                                Icon(Icons.Outlined.Close, contentDescription = "Remove holiday")
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = holidayInput,
                        onValueChange = { holidayInput = it },
                        label = { Text("Add holiday (e.g. Jan 01)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(onClick = {
                        if (holidayInput.isNotBlank()) {
                            holidays = holidays + holidayInput.trim()
                            holidayInput = ""
                        }
                    }) {
                        Text("Add")
                    }
                }

                if (savedNote != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(savedNote.orEmpty(), color = AvailableGreen, style = MaterialTheme.typography.bodyMedium)
                }

                Spacer(modifier = Modifier.height(16.dp))
                FullWidthAppButton(
                    text = "Save Schedule",
                    onClick = {
                        scope.launch {
                            teacher?.let {
                                AppModule.teacherRepository.updateTeacherAvailability(
                                    teacherId = it.uid,
                                    slots = selectedSlots.toList(),
                                    holidays = holidays,
                                    isAvailable = isAvailable
                                )
                                savedNote = "Schedule & holiday preferences updated."
                            } ?: run {
                                savedNote = "Submit your teacher application to activate schedule management."
                            }
                        }
                    }
                )
            }
        }
    }
}
