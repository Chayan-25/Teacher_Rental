package com.teacherrental.feature.teacher.application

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.AddLink
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.teacherrental.core.ui.components.FullWidthAppButton
import com.teacherrental.core.ui.theme.AvailableGreen
import com.teacherrental.core.ui.theme.BorderLight
import com.teacherrental.core.ui.theme.ErrorRose
import com.teacherrental.core.ui.theme.PrimaryBlue
import com.teacherrental.core.ui.theme.SurfaceCardLight
import com.teacherrental.domain.model.ApplicationStatus

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TeacherApplicationScreen(
    onBack: () -> Unit,
    viewModel: ApplicationViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val user by viewModel.currentUser.collectAsState()
    val applications by viewModel.existingApplications.collectAsState()

    val existingApp = applications.firstOrNull { it.uid == user?.uid }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text("Teacher Application", style = MaterialTheme.typography.headlineMedium)
        }

        if (existingApp != null) {
            val statusColor = when (existingApp.status) {
                ApplicationStatus.APPROVED -> AvailableGreen
                ApplicationStatus.REJECTED, ApplicationStatus.SUSPENDED -> ErrorRose
                ApplicationStatus.PENDING -> PrimaryBlue
            }
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = statusColor.copy(alpha = 0.1f),
                border = BorderStroke(1.dp, statusColor.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        "Current Application Status: ${existingApp.status.name}",
                        style = MaterialTheme.typography.labelLarge,
                        color = statusColor
                    )
                    Text(
                        "Submitted: ${existingApp.submittedAt} • ${existingApp.documents.size} document link(s)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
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
                    value = state.qualifications,
                    onValueChange = viewModel::onQualificationsChanged,
                    label = { Text("Qualifications & Experience") },
                    placeholder = { Text("e.g., M.Sc. Physics, 5 yrs teaching experience") },
                    minLines = 2,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))
                Text("Subjects", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    viewModel.subjectOptions.forEach { subj ->
                        FilterChip(
                            selected = subj in state.selectedSubjects,
                            onClick = { viewModel.toggleSubject(subj) },
                            label = { Text(subj) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text("Classes / Levels", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    viewModel.classOptions.forEach { cls ->
                        FilterChip(
                            selected = cls in state.selectedClasses,
                            onClick = { viewModel.toggleClass(cls) },
                            label = { Text(cls) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text("Teaching Languages", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    viewModel.languageOptions.forEach { lang ->
                        FilterChip(
                            selected = lang in state.selectedLanguages,
                            onClick = { viewModel.toggleLanguage(lang) },
                            label = { Text(lang) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = state.hourlyRate,
                    onValueChange = viewModel::onHourlyRateChanged,
                    label = { Text("Hourly Teaching Price (₹)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))
                Text("Verification Document Links (Google Drive)", style = MaterialTheme.typography.labelLarge)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Upload your degree certificate & ID to Google Drive, set sharing to \"Anyone with the link can view\", and paste the link below.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                if (state.uploadedDocs.isNotEmpty()) {
                    state.uploadedDocs.forEach { doc ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Outlined.Link, contentDescription = null, tint = PrimaryBlue)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = doc,
                                style = MaterialTheme.typography.bodyMedium,
                                color = PrimaryBlue,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { viewModel.removeDocument(doc) }) {
                                Icon(Icons.Outlined.Close, contentDescription = "Remove link")
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }
                OutlinedTextField(
                    value = state.documentLinkInput,
                    onValueChange = viewModel::onDocumentLinkChanged,
                    label = { Text("Google Drive / Document URL") },
                    placeholder = { Text("https://drive.google.com/file/d/...") },
                    leadingIcon = { Icon(Icons.Outlined.Link, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = viewModel::addDocumentLink,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Outlined.AddLink, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add Link")
                }

                if (state.message != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (state.isError) MaterialTheme.colorScheme.error.copy(alpha = 0.1f)
                        else PrimaryBlue.copy(alpha = 0.1f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = state.message.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (state.isError) MaterialTheme.colorScheme.error else PrimaryBlue,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                FullWidthAppButton(
                    text = "Submit for Verification",
                    onClick = viewModel::submitApplication,
                    isLoading = state.isSubmitting
                )
            }
        }
    }
}
