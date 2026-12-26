package com.teacherrental.feature.admin.payments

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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.teacherrental.core.ui.theme.AdminPalette
import com.teacherrental.core.ui.theme.ErrorRose
import com.teacherrental.core.ui.theme.SuccessEmerald
import com.teacherrental.core.utils.DateUtils
import com.teacherrental.di.AppModule
import com.teacherrental.domain.model.PaymentStatus
import com.teacherrental.domain.model.PayoutStatus
import kotlinx.coroutines.launch

@Composable
fun ManagePaymentsScreen(onBack: () -> Unit) {
    val payments by AppModule.bookingRepository.payments.collectAsState()
    val payouts by AppModule.bookingRepository.payoutRequests.collectAsState()
    val scope = rememberCoroutineScope()

    val totalGross = payments.filter { it.status == PaymentStatus.PAID }.sumOf { it.amount }
    val totalCommission = payments.filter { it.status == PaymentStatus.PAID }.sumOf { it.commission }
    val pendingPayouts = payouts.filter { it.status != PayoutStatus.PAID }.sumOf { it.amount }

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
            Text("Payments & Teacher Payouts", style = MaterialTheme.typography.headlineMedium, color = AdminPalette.TextPrimary)
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PayKpi("Gross", DateUtils.formatCurrency(totalGross), AdminPalette.ChartBlue, Modifier.weight(1f))
            PayKpi("Commission", DateUtils.formatCurrency(totalCommission), SuccessEmerald, Modifier.weight(1f))
            PayKpi("Payout Due", DateUtils.formatCurrency(pendingPayouts), AdminPalette.ChartAmber, Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(14.dp))
        Text("Student Payments & Commission", style = MaterialTheme.typography.titleMedium, color = AdminPalette.TextPrimary)
        Spacer(modifier = Modifier.height(8.dp))

        if (payments.isEmpty()) {
            Text(
                "No payments recorded yet.",
                style = MaterialTheme.typography.bodyMedium,
                color = AdminPalette.TextSecondary,
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }
        payments.forEach { pay ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = AdminPalette.Card),
                border = BorderStroke(1.dp, AdminPalette.Border),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${pay.studentName} → ${pay.teacherName}", style = MaterialTheme.typography.titleMedium, color = AdminPalette.TextPrimary)
                        Text(pay.status.name, style = MaterialTheme.typography.labelSmall, color = AdminPalette.ChartBlue)
                    }
                    Text(
                        "Gross: ${DateUtils.formatCurrency(pay.amount)} • Commission: ${DateUtils.formatCurrency(pay.commission)} • Net: ${DateUtils.formatCurrency(pay.teacherNet)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AdminPalette.TextSecondary
                    )
                    if (pay.gatewayPaymentId.isNotBlank()) {
                        Text(
                            "Razorpay ID: ${pay.gatewayPaymentId}",
                            style = MaterialTheme.typography.labelSmall,
                            color = AdminPalette.TextSecondary
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (pay.status == PaymentStatus.PENDING) {
                            OutlinedButton(onClick = {
                                scope.launch { AppModule.adminRepository.updatePaymentStatus(pay.paymentId, PaymentStatus.PAID) }
                            }) {
                                Text("Mark Paid", color = SuccessEmerald)
                            }
                        }
                        if (pay.status != PaymentStatus.REFUNDED) {
                            OutlinedButton(onClick = {
                                scope.launch { AppModule.adminRepository.updatePaymentStatus(pay.paymentId, PaymentStatus.REFUNDED) }
                            }) {
                                Text("Issue Refund", color = ErrorRose)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Text("Teacher Payout Requests", style = MaterialTheme.typography.titleMedium, color = AdminPalette.TextPrimary)
        Spacer(modifier = Modifier.height(8.dp))

        if (payouts.isEmpty()) {
            Text(
                "No payout requests pending.",
                style = MaterialTheme.typography.bodyMedium,
                color = AdminPalette.TextSecondary
            )
        }
        payouts.forEach { po ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = AdminPalette.Card),
                border = BorderStroke(1.dp, AdminPalette.Border),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(po.teacherName, style = MaterialTheme.typography.titleMedium, color = AdminPalette.TextPrimary)
                        Text("${DateUtils.formatCurrency(po.amount)} • ${po.status.name}", style = MaterialTheme.typography.bodyMedium, color = AdminPalette.TextSecondary)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (po.status == PayoutStatus.REQUESTED) {
                            TextButton(onClick = {
                                scope.launch { AppModule.adminRepository.updatePayoutStatus(po.payoutId, PayoutStatus.PROCESSING) }
                            }) {
                                Text("Process", color = AdminPalette.ChartAmber)
                            }
                        }
                        if (po.status != PayoutStatus.PAID) {
                            OutlinedButton(onClick = {
                                scope.launch { AppModule.adminRepository.updatePayoutStatus(po.payoutId, PayoutStatus.PAID) }
                            }) {
                                Text("Pay", color = SuccessEmerald)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PayKpi(label: String, value: String, color: androidx.compose.ui.graphics.Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = AdminPalette.Card),
        border = BorderStroke(1.dp, AdminPalette.Border)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = AdminPalette.TextSecondary)
            Text(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = color)
        }
    }
}
