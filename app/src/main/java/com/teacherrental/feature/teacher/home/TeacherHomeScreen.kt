package com.teacherrental.feature.teacher.home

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AssignmentInd
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.teacherrental.core.ui.components.UserAvatarBadge
import com.teacherrental.core.ui.theme.AvailableGreen
import com.teacherrental.core.ui.theme.BorderLight
import com.teacherrental.core.ui.theme.PrimaryBlue
import com.teacherrental.core.ui.theme.SurfaceCardLight
import com.teacherrental.core.utils.DateUtils
import com.teacherrental.domain.model.BookingStatus

@Composable
fun TeacherHomeScreen(
    onOpenApplication: () -> Unit,
    onOpenSchedule: () -> Unit,
    onOpenBookings: () -> Unit,
    onOpenEarnings: () -> Unit,
    onOpenProfile: () -> Unit,
    viewModel: TeacherHomeViewModel = viewModel()
) {
    val user by viewModel.currentUser.collectAsState()
    val bookings by viewModel.bookings.collectAsState()
    val payments by viewModel.payments.collectAsState()
    val notifications by viewModel.notifications.collectAsState()

    val pendingRequests = bookings.filter { it.teacherId == user?.uid && it.status == BookingStatus.PENDING }
    val upcomingClasses = bookings.filter { it.teacherId == user?.uid && it.status == BookingStatus.CONFIRMED }
    val netEarnings = payments.filter { it.teacherId == user?.uid || it.teacherName.equals(user?.name, ignoreCase = true) }.sumOf { it.teacherNet }
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Teacher Studio", style = MaterialTheme.typography.headlineLarge)
                Text(
                    "Welcome, ${user?.name ?: "Educator"}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            UserAvatarBadge(
                initials = user?.initials ?: "TC",
                size = 44,
                modifier = Modifier.clickable(onClick = onOpenProfile)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // KPI Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TeacherKpiCard("Pending", "${pendingRequests.size}", Modifier.weight(1f))
            TeacherKpiCard("Upcoming", "${upcomingClasses.size}", Modifier.weight(1f))
            TeacherKpiCard("Net Earned", DateUtils.formatCurrency(netEarnings), Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Quick Tools Grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            QuickToolChip("Availability", Icons.Outlined.EventAvailable, onOpenSchedule, Modifier.weight(1f))
            QuickToolChip("Apply / Docs", Icons.Outlined.AssignmentInd, onOpenApplication, Modifier.weight(1f))
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            QuickToolChip("All Bookings", Icons.Outlined.CalendarToday, onOpenBookings, Modifier.weight(1f))
            QuickToolChip("Payouts", Icons.Outlined.Payments, onOpenEarnings, Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text("Incoming Booking Requests", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        if (pendingRequests.isEmpty()) {
            Text("No pending requests.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            pendingRequests.forEach { bk ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceCardLight),
                    border = BorderStroke(1.dp, BorderLight),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("${bk.studentName} • ${bk.subject}", style = MaterialTheme.typography.titleMedium)
                        Text("${bk.date} at ${bk.time} (${bk.durationHours} hr)", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { viewModel.acceptBooking(bk.bookingId) }) {
                                Text("Accept", color = AvailableGreen)
                            }
                            TextButton(onClick = { viewModel.rejectBooking(bk.bookingId) }) {
                                Text("Reject", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Text("Upcoming Classes", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        if (upcomingClasses.isEmpty()) {
            Text("No confirmed upcoming classes yet.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            upcomingClasses.take(3).forEach { bk ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceCardLight),
                    border = BorderStroke(1.dp, BorderLight),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${bk.studentName} • ${bk.subject}", style = MaterialTheme.typography.titleMedium)
                            Text("${bk.date} at ${bk.time}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (!bk.meetingLink.isNullOrBlank()) {
                            OutlinedButton(onClick = {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(bk.meetingLink)))
                                }
                            }) {
                                Text("Join")
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Text("Notifications", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        val myNotes = notifications.filter { it.userId == "all" || it.userId == user?.uid }.take(2)
        if (myNotes.isEmpty()) {
            Text("No new notifications.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            myNotes.forEach { note ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SurfaceCardLight,
                border = BorderStroke(1.dp, BorderLight),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Notifications, contentDescription = null, tint = PrimaryBlue)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(note.title, style = MaterialTheme.typography.labelLarge)
                        Text(note.message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        }
    }
}

@Composable
private fun TeacherKpiCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCardLight),
        border = BorderStroke(1.dp, BorderLight)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = PrimaryBlue)
        }
    }
}

@Composable
private fun QuickToolChip(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = SurfaceCardLight,
        border = BorderStroke(1.dp, BorderLight)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = PrimaryBlue)
            Spacer(modifier = Modifier.width(8.dp))
            Text(label, style = MaterialTheme.typography.labelLarge)
        }
    }
}
