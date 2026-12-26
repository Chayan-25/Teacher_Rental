package com.teacherrental.feature.admin.verification

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.teacherrental.core.ui.theme.AdminPalette
import com.teacherrental.core.ui.theme.ErrorRose
import com.teacherrental.core.ui.theme.SuccessEmerald
import com.teacherrental.core.utils.DateUtils

@Composable
fun TeacherReviewScreen(
    applicationUid: String,
    onBack: () -> Unit,
    viewModel: VerificationViewModel = viewModel()
) {
    val applications by viewModel.applications.collectAsState()
    val message by viewModel.actionMessage.collectAsState()
    val context = LocalContext.current
    val app = applications.firstOrNull { it.uid == applicationUid }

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
            Text("Application Review", style = MaterialTheme.typography.headlineMedium, color = AdminPalette.TextPrimary)
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (app == null) {
            Text("Application not found.", color = AdminPalette.TextSecondary)
            return@Column
        }

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = AdminPalette.Card),
            border = BorderStroke(1.dp, AdminPalette.Border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(app.applicantName, style = MaterialTheme.typography.titleLarge, color = AdminPalette.TextPrimary)
                Text(app.email, style = MaterialTheme.typography.bodyMedium, color = AdminPalette.TextSecondary)
                Text("Status: ${app.status.name}", style = MaterialTheme.typography.labelLarge, color = AdminPalette.ChartBlue)
                Text("Qualifications: ${app.qualifications}", style = MaterialTheme.typography.bodyLarge, color = AdminPalette.TextPrimary)
                Text("Subjects: ${app.subjects.joinToString(", ")}", style = MaterialTheme.typography.bodyMedium, color = AdminPalette.TextSecondary)
                Text("Classes: ${app.classesTaught.joinToString(", ")}", style = MaterialTheme.typography.bodyMedium, color = AdminPalette.TextSecondary)
                Text("Languages: ${app.languages.joinToString(", ")}", style = MaterialTheme.typography.bodyMedium, color = AdminPalette.TextSecondary)
                Text("Requested Rate: ${DateUtils.formatHourlyRate(app.hourlyRate)}", style = MaterialTheme.typography.titleMedium, color = SuccessEmerald)

                Spacer(modifier = Modifier.height(6.dp))
                Text("Submitted Document Links:", style = MaterialTheme.typography.labelLarge, color = AdminPalette.TextPrimary)
                if (app.documents.isEmpty()) {
                    Text(
                        "No document links provided.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AdminPalette.TextSecondary
                    )
                } else {
                    app.documents.forEach { doc ->
                        val isUrl = doc.startsWith("http://", ignoreCase = true) || doc.startsWith("https://", ignoreCase = true)
                        Text(
                            text = "• $doc",
                            style = MaterialTheme.typography.bodyMedium,
                            color = AdminPalette.ChartBlue,
                            textDecoration = if (isUrl) TextDecoration.Underline else TextDecoration.None,
                            modifier = if (isUrl) {
                                Modifier.clickable {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(doc)))
                                    }
                                }
                            } else Modifier
                        )
                    }
                }

                if (message != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(message.orEmpty(), color = SuccessEmerald, style = MaterialTheme.typography.bodyMedium)
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { viewModel.approve(app.uid) },
                        colors = ButtonDefaults.buttonColors(containerColor = SuccessEmerald),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Approve")
                    }
                    OutlinedButton(
                        onClick = { viewModel.reject(app.uid) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Reject", color = ErrorRose)
                    }
                }
                OutlinedButton(
                    onClick = { viewModel.suspend(app.uid) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Suspend Teacher", color = AdminPalette.ChartAmber)
                }
            }
        }
    }
}
