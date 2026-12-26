package com.teacherrental.feature.admin.bookings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.teacherrental.core.utils.DateUtils
import com.teacherrental.di.AppModule
import com.teacherrental.domain.model.BookingStatus
import kotlinx.coroutines.launch

@Composable
fun ManageBookingsScreen(onBack: () -> Unit) {
    val bookings by AppModule.bookingRepository.bookings.collectAsState()
    val scope = rememberCoroutineScope()
    var filter by remember { mutableStateOf<BookingStatus?>(null) }

    val filtered = if (filter == null) bookings else bookings.filter { it.status == filter }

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
            Text("Booking Management", style = MaterialTheme.typography.headlineMedium, color = AdminPalette.TextPrimary)
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(selected = filter == null, onClick = { filter = null }, label = { Text("All") })
            BookingStatus.entries.forEach { st ->
                FilterChip(
                    selected = filter == st,
                    onClick = { filter = st },
                    label = { Text(st.name.lowercase().replaceFirstChar { it.uppercase() }) }
                )
            }
        }

        if (filtered.isEmpty()) {
            Text("No bookings found for this status.", color = AdminPalette.TextSecondary, modifier = Modifier.padding(top = 20.dp))
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(filtered, key = { it.bookingId }) { bk ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = AdminPalette.Card),
                        border = BorderStroke(1.dp, AdminPalette.Border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${bk.studentName} → ${bk.teacherName}", style = MaterialTheme.typography.titleMedium, color = AdminPalette.TextPrimary)
                                Text(bk.status.name, style = MaterialTheme.typography.labelSmall, color = AdminPalette.ChartBlue)
                            }
                            Text(
                                "${bk.subject} • ${bk.date} ${bk.time} • ${DateUtils.formatCurrency(bk.totalAmount)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = AdminPalette.TextSecondary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(onClick = {
                                    scope.launch { AppModule.bookingRepository.updateBookingStatus(bk.bookingId, BookingStatus.CONFIRMED) }
                                }) {
                                    Text("Confirm", color = SuccessEmerald)
                                }
                                TextButton(onClick = {
                                    scope.launch { AppModule.bookingRepository.updateBookingStatus(bk.bookingId, BookingStatus.COMPLETED) }
                                }) {
                                    Text("Complete", color = AdminPalette.ChartBlue)
                                }
                                TextButton(onClick = {
                                    scope.launch { AppModule.bookingRepository.updateBookingStatus(bk.bookingId, BookingStatus.DISPUTED) }
                                }) {
                                    Text("Dispute", color = AdminPalette.ChartAmber)
                                }
                                TextButton(onClick = {
                                    scope.launch { AppModule.bookingRepository.updateBookingStatus(bk.bookingId, BookingStatus.CANCELLED) }
                                }) {
                                    Text("Cancel", color = ErrorRose)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
