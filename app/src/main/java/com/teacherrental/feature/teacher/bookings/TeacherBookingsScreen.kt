package com.teacherrental.feature.teacher.bookings

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.teacherrental.core.ui.components.BookingChatDialog
import com.teacherrental.core.ui.theme.AvailableGreen
import com.teacherrental.core.ui.theme.BorderLight
import com.teacherrental.core.ui.theme.PrimaryBlue
import com.teacherrental.core.ui.theme.SurfaceCardLight
import com.teacherrental.core.utils.DateUtils
import com.teacherrental.core.utils.ValidationUtils
import com.teacherrental.di.AppModule
import com.teacherrental.domain.model.Booking
import com.teacherrental.domain.model.BookingStatus
import kotlinx.coroutines.launch

@Composable
fun TeacherBookingsScreen() {
    val currentUser by AppModule.authRepository.currentUser.collectAsState()
    val allBookings by AppModule.bookingRepository.bookings.collectAsState()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var statusFilter by remember { mutableStateOf<BookingStatus?>(null) }
    var chatBooking by remember { mutableStateOf<Booking?>(null) }
    var customLinkBooking by remember { mutableStateOf<Booking?>(null) }

    val teacherBookings = allBookings.filter { it.teacherId == currentUser?.uid }
    val displayed = if (statusFilter == null) teacherBookings else teacherBookings.filter { it.status == statusFilter }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(18.dp)
    ) {
        Text("Manage Bookings", style = MaterialTheme.typography.headlineLarge)
        Text(
            "Accept requests, generate meeting links, and track classes",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(selected = statusFilter == null, onClick = { statusFilter = null }, label = { Text("All") })
            FilterChip(selected = statusFilter == BookingStatus.PENDING, onClick = { statusFilter = BookingStatus.PENDING }, label = { Text("Pending") })
            FilterChip(selected = statusFilter == BookingStatus.CONFIRMED, onClick = { statusFilter = BookingStatus.CONFIRMED }, label = { Text("Confirmed") })
            FilterChip(selected = statusFilter == BookingStatus.COMPLETED, onClick = { statusFilter = BookingStatus.COMPLETED }, label = { Text("Completed") })
        }

        if (displayed.isEmpty()) {
            Text(
                "No bookings match this filter yet.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 20.dp)
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(displayed, key = { it.bookingId }) { booking ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceCardLight),
                        border = BorderStroke(1.dp, BorderLight),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("${booking.studentName} • ${booking.subject}", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "${booking.date} at ${booking.time} • ${DateUtils.formatCurrency(booking.totalAmount)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = PrimaryBlue.copy(alpha = 0.12f)
                                ) {
                                    Text(
                                        text = booking.status.name,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = PrimaryBlue,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            if (!booking.meetingLink.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Meeting Link: ${booking.meetingLink}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AvailableGreen
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(onClick = { chatBooking = booking }) {
                                    Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Chat")
                                }
                                if (booking.status == BookingStatus.PENDING) {
                                    OutlinedButton(onClick = {
                                        scope.launch { AppModule.bookingRepository.updateBookingStatus(booking.bookingId, BookingStatus.CONFIRMED) }
                                    }) {
                                        Text("Accept", color = AvailableGreen)
                                    }
                                    TextButton(onClick = {
                                        scope.launch { AppModule.bookingRepository.updateBookingStatus(booking.bookingId, BookingStatus.REJECTED) }
                                    }) {
                                        Text("Reject", color = MaterialTheme.colorScheme.error)
                                    }
                                }
                                if (booking.status == BookingStatus.CONFIRMED) {
                                    OutlinedButton(onClick = {
                                        scope.launch { AppModule.bookingRepository.generateMeetingLink(booking.bookingId) }
                                    }) {
                                        Icon(Icons.Outlined.Link, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("New Jitsi Link")
                                    }
                                    OutlinedButton(onClick = { customLinkBooking = booking }) {
                                        Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Paste Link")
                                    }
                                    if (!booking.meetingLink.isNullOrBlank()) {
                                        OutlinedButton(onClick = {
                                            runCatching {
                                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(booking.meetingLink)))
                                            }
                                        }) {
                                            Icon(Icons.Outlined.Videocam, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Start")
                                        }
                                    }
                                    TextButton(onClick = {
                                        scope.launch { AppModule.bookingRepository.updateBookingStatus(booking.bookingId, BookingStatus.COMPLETED) }
                                    }) {
                                        Text("Complete")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // In-App Real-Time Booking Chat Dialog
    chatBooking?.let { target ->
        BookingChatDialog(
            booking = target,
            currentUserId = currentUser?.uid ?: target.teacherId,
            currentUserName = currentUser?.name ?: target.teacherName,
            currentUserRole = "TEACHER",
            onDismiss = { chatBooking = null }
        )
    }

    // Paste custom Google Meet / Zoom / Jitsi Link Dialog
    customLinkBooking?.let { target ->
        var linkInput by remember { mutableStateOf(target.meetingLink.orEmpty()) }
        var linkError by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { customLinkBooking = null },
            title = { Text("Set Class Video Link") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Paste your Google Meet, Zoom, or Jitsi Meet URL so the student can join live.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = linkInput,
                        onValueChange = {
                            linkInput = it
                            linkError = null
                        },
                        label = { Text("Meeting URL") },
                        placeholder = { Text("https://meet.google.com/...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (linkError != null) {
                        Text(linkError.orEmpty(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (!ValidationUtils.isValidDocumentLink(linkInput)) {
                        linkError = "Enter a valid URL starting with https://"
                        return@TextButton
                    }
                    scope.launch {
                        AppModule.bookingRepository.setMeetingLink(target.bookingId, linkInput)
                    }
                    customLinkBooking = null
                }) { Text("Save Link") }
            },
            dismissButton = {
                TextButton(onClick = { customLinkBooking = null }) { Text("Cancel") }
            }
        )
    }
}
