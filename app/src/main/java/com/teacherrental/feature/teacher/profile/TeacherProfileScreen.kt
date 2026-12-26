package com.teacherrental.feature.teacher.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.teacherrental.core.ui.components.AppButton
import com.teacherrental.core.ui.components.FullWidthAppButton
import com.teacherrental.core.ui.theme.BorderLight
import com.teacherrental.core.ui.theme.SurfaceCardLight
import com.teacherrental.core.ui.theme.WarningAmber
import com.teacherrental.di.AppModule
import kotlinx.coroutines.launch

@Composable
fun TeacherProfileScreen(onOpenAccountSettings: () -> Unit) {
    val currentUser by AppModule.authRepository.currentUser.collectAsState()
    val teachers by AppModule.teacherRepository.teachers.collectAsState()
    val teacher = teachers.firstOrNull { it.uid == currentUser?.uid }
    val scope = rememberCoroutineScope()

    var bio by remember(teacher?.uid) { mutableStateOf(teacher?.bio.orEmpty()) }
    var subjectsText by remember(teacher?.uid) { mutableStateOf(teacher?.subjects?.joinToString(", ").orEmpty()) }
    var classesText by remember(teacher?.uid) { mutableStateOf(teacher?.classesTaught?.joinToString(", ").orEmpty()) }
    var languagesText by remember(teacher?.uid) { mutableStateOf(teacher?.languages?.joinToString(", ").orEmpty()) }
    var locationText by remember(teacher?.uid) { mutableStateOf(teacher?.location.orEmpty()) }
    var hourlyRateText by remember(teacher?.uid) { mutableStateOf(teacher?.hourlyRate?.toString() ?: "45") }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(18.dp)
    ) {
        Text("Teacher Profile", style = MaterialTheme.typography.headlineLarge)
        Spacer(modifier = Modifier.height(12.dp))

        if (teacher == null) {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceCardLight),
                border = BorderStroke(1.dp, BorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("No Verified Teacher Profile Yet", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Once your teacher application is approved, your public teaching profile will appear here for editing.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            AppButton(
                text = "Account & Notifications",
                onClick = onOpenAccountSettings,
                outlined = true,
                modifier = Modifier.fillMaxWidth()
            )
            return@Column
        }

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = WarningAmber.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Note: Changing your subjects triggers admin re-verification.",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(12.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceCardLight),
            border = BorderStroke(1.dp, BorderLight),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it },
                    label = { Text("Teaching Bio") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = subjectsText,
                    onValueChange = { subjectsText = it },
                    label = { Text("Subjects (comma separated)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = classesText,
                    onValueChange = { classesText = it },
                    label = { Text("Classes / Levels (comma separated)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = languagesText,
                    onValueChange = { languagesText = it },
                    label = { Text("Languages (comma separated)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = locationText,
                    onValueChange = { locationText = it },
                    label = { Text("Location (or Remote)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = hourlyRateText,
                    onValueChange = { hourlyRateText = it },
                    label = { Text("Hourly Rate (₹)") },
                    modifier = Modifier.fillMaxWidth()
                )

                if (statusMessage != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(statusMessage.orEmpty(), color = MaterialTheme.colorScheme.primary)
                }

                Spacer(modifier = Modifier.height(14.dp))
                FullWidthAppButton(
                    text = "Save Profile Changes",
                    onClick = {
                        scope.launch {
                            teacher?.let { current ->
                                val parsedSubjects = subjectsText.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                                val parsedClasses = classesText.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                                val parsedLangs = languagesText.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                                val subjectsChanged = parsedSubjects != current.subjects
                                AppModule.teacherRepository.updateTeacherProfile(
                                    teacherId = current.uid,
                                    bio = bio,
                                    subjects = parsedSubjects.ifEmpty { current.subjects },
                                    classesTaught = parsedClasses.ifEmpty { current.classesTaught },
                                    languages = parsedLangs.ifEmpty { current.languages },
                                    hourlyRate = hourlyRateText.toDoubleOrNull() ?: current.hourlyRate,
                                    requiresReverification = subjectsChanged,
                                    location = locationText.trim()
                                )
                                statusMessage = if (subjectsChanged) {
                                    "Profile saved. Subject changes sent for re-verification."
                                } else {
                                    "Profile updated."
                                }
                            }
                        }
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        AppButton(
            text = "Account & Notifications",
            onClick = onOpenAccountSettings,
            outlined = true,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
