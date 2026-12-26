package com.teacherrental.feature.teacher.earnings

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.teacherrental.core.ui.components.FullWidthAppButton
import com.teacherrental.core.ui.theme.AvailableGreen
import com.teacherrental.core.ui.theme.BorderLight
import com.teacherrental.core.ui.theme.PrimaryBlue
import com.teacherrental.core.ui.theme.SurfaceCardLight
import com.teacherrental.core.utils.DateUtils
import com.teacherrental.di.AppModule
import com.teacherrental.domain.model.PaymentStatus
import kotlinx.coroutines.launch

@Composable
fun TeacherEarningsScreen() {
    val allPayments by AppModule.bookingRepository.payments.collectAsState()
    val allPayouts by AppModule.bookingRepository.payoutRequests.collectAsState()
    val currentUser by AppModule.authRepository.currentUser.collectAsState()
    val scope = rememberCoroutineScope()

    val myPayments = allPayments.filter {
        it.teacherId == currentUser?.uid || it.teacherName.equals(currentUser?.name, ignoreCase = true)
    }
    val myPayouts = allPayouts.filter { it.teacherId == currentUser?.uid }

    val gross = myPayments.filter { it.status == PaymentStatus.PAID }.sumOf { it.amount }
    val commission = myPayments.filter { it.status == PaymentStatus.PAID }.sumOf { it.commission }
    val net = myPayments.filter { it.status == PaymentStatus.PAID }.sumOf { it.teacherNet }

    var payoutAmountInput by remember(net) { mutableStateOf(if (net > 0) net.toString() else "") }
    var payoutMessage by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(18.dp)
    ) {
        Text("Earnings & Payouts", style = MaterialTheme.typography.headlineLarge)
        Spacer(modifier = Modifier.height(14.dp))

        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceCardLight),
            border = BorderStroke(1.dp, BorderLight),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("EARNINGS SUMMARY", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(10.dp))
                SummaryRow("Gross Session Revenue", DateUtils.formatCurrency(gross))
                SummaryRow("Platform Commission", "-${DateUtils.formatCurrency(commission)}")
                SummaryRow("Net Teacher Earnings", DateUtils.formatCurrency(net), highlight = true)
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = payoutAmountInput,
                    onValueChange = {
                        payoutAmountInput = it
                        payoutMessage = null
                        isError = false
                    },
                    label = { Text("Payout Amount (₹)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                FullWidthAppButton(
                    text = "Request Payout",
                    onClick = {
                        val amount = payoutAmountInput.toDoubleOrNull() ?: 0.0
                        if (amount <= 0.0) {
                            isError = true
                            payoutMessage = "Enter a valid payout amount greater than ₹0."
                            return@FullWidthAppButton
                        }
                        if (amount > net && net > 0) {
                            isError = true
                            payoutMessage = "Requested amount exceeds available net earnings."
                            return@FullWidthAppButton
                        }
                        val user = currentUser
                        if (user == null) {
                            isError = true
                            payoutMessage = "Please sign in to request a payout."
                            return@FullWidthAppButton
                        }
                        scope.launch {
                            AppModule.bookingRepository.requestPayout(
                                teacherId = user.uid,
                                teacherName = user.name,
                                amount = amount
                            )
                            isError = false
                            payoutMessage = "Payout request of ${DateUtils.formatCurrency(amount)} submitted."
                        }
                    }
                )
                if (payoutMessage != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        payoutMessage.orEmpty(),
                        color = if (isError) MaterialTheme.colorScheme.error else AvailableGreen,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("Commission Breakdown", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        if (myPayments.isEmpty()) {
            Text("No completed payments yet.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            myPayments.forEach { pay ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SurfaceCardLight,
                    border = BorderStroke(1.dp, BorderLight),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(pay.studentName, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${pay.createdAt} • Fee: ${DateUtils.formatCurrency(pay.commission)} • ${pay.status.name}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(DateUtils.formatCurrency(pay.teacherNet), fontWeight = FontWeight.Bold, color = AvailableGreen)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("Payout History", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        if (myPayouts.isEmpty()) {
            Text("No payout requests yet.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            myPayouts.forEach { po ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SurfaceCardLight,
                    border = BorderStroke(1.dp, BorderLight),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(po.teacherName, style = MaterialTheme.typography.titleMedium)
                            Text("Requested: ${po.requestedAt}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(DateUtils.formatCurrency(po.amount), fontWeight = FontWeight.Bold, color = PrimaryBlue)
                            Text(po.status.name, style = MaterialTheme.typography.labelSmall, color = AvailableGreen)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String, highlight: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = if (highlight) AvailableGreen else MaterialTheme.colorScheme.onSurface
        )
    }
}
