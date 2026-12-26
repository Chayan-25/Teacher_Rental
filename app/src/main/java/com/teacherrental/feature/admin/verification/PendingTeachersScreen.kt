package com.teacherrental.feature.admin.verification

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.teacherrental.core.ui.theme.AdminPalette
import com.teacherrental.core.utils.DateUtils
import com.teacherrental.domain.model.ApplicationStatus

@Composable
fun PendingTeachersScreen(
    onReviewApplication: (String) -> Unit,
    onBack: () -> Unit,
    viewModel: VerificationViewModel = viewModel()
) {
    val applications by viewModel.applications.collectAsState()
    var statusFilter by remember { mutableStateOf<ApplicationStatus?>(null) }
    val filtered = if (statusFilter == null) applications else applications.filter { it.status == statusFilter }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AdminPalette.Background)
            .padding(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = AdminPalette.TextPrimary)
            }
            Text("Teacher Verification", style = MaterialTheme.typography.headlineMedium, color = AdminPalette.TextPrimary)
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(selected = statusFilter == null, onClick = { statusFilter = null }, label = { Text("All") })
            ApplicationStatus.entries.forEach { st ->
                FilterChip(
                    selected = statusFilter == st,
                    onClick = { statusFilter = st },
                    label = { Text(st.name.lowercase().replaceFirstChar { it.uppercase() }) }
                )
            }
        }

        if (filtered.isEmpty()) {
            Text(
                "No teacher applications in this category.",
                color = AdminPalette.TextSecondary,
                modifier = Modifier.padding(top = 20.dp)
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(filtered, key = { it.uid }) { app ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onReviewApplication(app.uid) },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = AdminPalette.Card),
                        border = BorderStroke(1.dp, AdminPalette.Border)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(app.applicantName, style = MaterialTheme.typography.titleMedium, color = AdminPalette.TextPrimary)
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = AdminPalette.AccentBlue.copy(alpha = 0.2f)
                                ) {
                                    Text(
                                        text = app.status.name,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AdminPalette.ChartBlue,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(app.qualifications, style = MaterialTheme.typography.bodyMedium, color = AdminPalette.TextSecondary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${app.subjects.joinToString(", ")} • ${DateUtils.formatHourlyRate(app.hourlyRate)} • ${app.documents.size} docs",
                                style = MaterialTheme.typography.labelSmall,
                                color = AdminPalette.ChartGreen
                            )
                        }
                    }
                }
            }
        }
    }
}
