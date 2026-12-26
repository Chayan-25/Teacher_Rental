package com.teacherrental.feature.student.booking

import android.app.Activity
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.teacherrental.core.ui.components.AvailabilityPill
import com.teacherrental.core.ui.components.BookingChatDialog
import com.teacherrental.core.ui.components.FullWidthAppButton
import com.teacherrental.core.ui.components.UserAvatarBadge
import com.teacherrental.core.ui.theme.AvailableGreen
import com.teacherrental.core.ui.theme.BorderLight
import com.teacherrental.core.ui.theme.PriceCoral
import com.teacherrental.core.ui.theme.PrimaryBlue
import com.teacherrental.core.ui.theme.SurfaceCardLight
import com.teacherrental.core.ui.theme.WarningAmber
import com.teacherrental.core.utils.DateUtils
import com.teacherrental.domain.model.Booking
import com.teacherrental.domain.model.BookingStatus
import com.teacherrental.domain.model.Teacher

@Composable
fun BookingScreen(
    initialTeacherId: String?,
    onBack: (() -> Unit)?,
    viewModel: BookingViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val allBookings by viewModel.bookings.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val teacher = initialTeacherId?.let { viewModel.getTeacher(it) }
    val context = LocalContext.current

    var rateDialogBooking by remember { mutableStateOf<Booking?>(null) }
    var rescheduleBooking by remember { mutableStateOf<Booking?>(null) }
    var reportTeacherName by remember { mutableStateOf<String?>(null) }
    var joinedMeetingLink by remember { mutableStateOf<String?>(null) }
    var chatBooking by remember { mutableStateOf<Booking?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            }
            Text(
                text = if (teacher != null) "Tutor Profile & Booking" else "My Classes",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        if (state.feedbackMessage != null) {
            val feedbackColor = if (state.isFeedbackError) MaterialTheme.colorScheme.error else AvailableGreen
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = feedbackColor.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, feedbackColor.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = state.feedbackMessage.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = viewModel::clearFeedback) {
                        Text("OK")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (teacher != null) {
            TeacherBookingContent(
                teacher = teacher,
                viewModel = viewModel,
                onReportClick = { reportTeacherName = teacher.name }
            )
            Spacer(modifier = Modifier.height(20.dp))
        }

        // Student's Upcoming & Previous Classes
        var selectedTab by remember { mutableIntStateOf(0) }
        TabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Upcoming") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Previous") })
        }
        Spacer(modifier = Modifier.height(12.dp))

        val filteredBookings = if (selectedTab == 0) {
            allBookings.filter { it.status == BookingStatus.PENDING || it.status == BookingStatus.CONFIRMED }
        } else {
            allBookings.filter { it.status == BookingStatus.COMPLETED || it.status == BookingStatus.CANCELLED || it.status == BookingStatus.REJECTED }
        }

        if (filteredBookings.isEmpty()) {
            Text(
                text = if (selectedTab == 0) "No upcoming sessions yet." else "No past classes yet.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 16.dp)
            )
        } else {
            filteredBookings.forEach { booking ->
                StudentBookingCard(
                    booking = booking,
                    onJoinClass = { joinedMeetingLink = booking.meetingLink ?: "https://meet.jit.si/TeacherRental-${booking.bookingId}" },
                    onChat = { chatBooking = booking },
                    onCancel = { viewModel.cancelBooking(booking.bookingId) },
                    onReschedule = { rescheduleBooking = booking },
                    onRate = { rateDialogBooking = booking },
                    onReport = { reportTeacherName = booking.teacherName }
                )
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }

    // Rate Teacher Dialog
    rateDialogBooking?.let { target ->
        var rating by remember { mutableFloatStateOf(5f) }
        var comment by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { rateDialogBooking = null },
            title = { Text("Rate ${target.teacherName}") },
            text = {
                Column {
                    Text("Rating: ${rating.toInt()} / 5 stars")
                    Slider(
                        value = rating,
                        onValueChange = { rating = it },
                        valueRange = 1f..5f,
                        steps = 3
                    )
                    OutlinedTextField(
                        value = comment,
                        onValueChange = { comment = it },
                        label = { Text("Share your feedback") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.rateTeacher(target, rating, comment)
                    rateDialogBooking = null
                }) { Text("Submit") }
            },
            dismissButton = {
                TextButton(onClick = { rateDialogBooking = null }) { Text("Cancel") }
            }
        )
    }

    // Report Teacher Dialog
    reportTeacherName?.let { targetName ->
        var reason by remember { mutableStateOf("Inappropriate behavior") }
        var details by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { reportTeacherName = null },
            title = { Text("Report $targetName") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = reason,
                        onValueChange = { reason = it },
                        label = { Text("Reason") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = details,
                        onValueChange = { details = it },
                        label = { Text("Details") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.reportTeacher(targetName, reason, details)
                    reportTeacherName = null
                }) { Text("Submit Report") }
            },
            dismissButton = {
                TextButton(onClick = { reportTeacherName = null }) { Text("Cancel") }
            }
        )
    }

    // Reschedule Booking Dialog
    rescheduleBooking?.let { target ->
        val matchedTeacher = viewModel.getTeacher(target.teacherId)
        val dateChoices = matchedTeacher?.availableDates?.takeIf { it.isNotEmpty() }
            ?: listOf("Today", "Tomorrow", "Fri, Dec 12", "Sat, Dec 13", "Sun, Dec 14")
        val timeChoices = matchedTeacher?.availableSlots?.takeIf { it.isNotEmpty() }
            ?: listOf("09:00 AM", "11:00 AM", "03:00 PM", "04:00 PM", "05:30 PM", "07:00 PM")
        var newDate by remember { mutableStateOf(dateChoices.first()) }
        var newTime by remember { mutableStateOf(timeChoices.first()) }
        AlertDialog(
            onDismissRequest = { rescheduleBooking = null },
            title = { Text("Reschedule ${target.subject}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Free reschedule/cancel window: ${settings.cancellationPolicyHours}h before class.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text("Select new date", style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        dateChoices.forEach { d ->
                            FilterChip(selected = newDate == d, onClick = { newDate = d }, label = { Text(d) })
                        }
                    }
                    Text("Select new time slot", style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        timeChoices.forEach { t ->
                            FilterChip(selected = newTime == t, onClick = { newTime = t }, label = { Text(t) })
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.rescheduleBooking(target.bookingId, newDate, newTime)
                    rescheduleBooking = null
                }) { Text("Confirm Reschedule") }
            },
            dismissButton = {
                TextButton(onClick = { rescheduleBooking = null }) { Text("Cancel") }
            }
        )
    }

    // Join Online Class Dialog
    joinedMeetingLink?.let { link ->
        AlertDialog(
            onDismissRequest = { joinedMeetingLink = null },
            title = { Text("Live Classroom Ready") },
            text = { Text("Open this video classroom (Jitsi Meet / teacher link) in your browser:\n$link") },
            confirmButton = {
                TextButton(onClick = {
                    runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link)))
                    }
                    joinedMeetingLink = null
                }) { Text("Join Video Call") }
            },
            dismissButton = {
                TextButton(onClick = { joinedMeetingLink = null }) { Text("Close") }
            }
        )
    }

    // In-App Real-Time Booking Chat Dialog
    chatBooking?.let { target ->
        val user = currentUser
        BookingChatDialog(
            booking = target,
            currentUserId = user?.uid ?: target.studentId,
            currentUserName = user?.name ?: target.studentName,
            currentUserRole = "STUDENT",
            onDismiss = { chatBooking = null }
        )
    }

    // Demo Payment Checkout Dialog (used when no paid external Razorpay backend is configured)
    state.checkoutTeacher?.let { checkoutTeacher ->
        val subject = state.selectedSubject.ifBlank { checkoutTeacher.subjects.firstOrNull() ?: "General" }
        val date = state.selectedDate.ifBlank { checkoutTeacher.availableDates.firstOrNull() ?: "Today" }
        val time = state.selectedTime.ifBlank { checkoutTeacher.availableSlots.firstOrNull() ?: "05:30 PM" }
        val totalCost = checkoutTeacher.hourlyRate * state.selectedDuration
        var selectedMethod by remember { mutableStateOf("UPI") }
        val methods = listOf(
            "UPI" to Icons.Outlined.Payments,
            "Credit / Debit Card" to Icons.Outlined.CreditCard,
            "Netbanking" to Icons.Outlined.AccountBalance
        )

        AlertDialog(
            onDismissRequest = { if (!state.isSubmitting) viewModel.dismissCheckout() },
            title = {
                Column {
                    Text("Checkout")
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = WarningAmber.copy(alpha = 0.18f)
                    ) {
                        Text(
                            text = "Demo Mode — no real money charged",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("$subject with ${checkoutTeacher.name}", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "$date at $time • ${state.selectedDuration} hr",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    HorizontalDivider()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Total Payable", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            DateUtils.formatCurrency(totalCost),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = PrimaryBlue
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Select Payment Method", style = MaterialTheme.typography.labelLarge)
                    methods.forEach { (label, icon) ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (selectedMethod == label) PrimaryBlue.copy(alpha = 0.09f) else SurfaceCardLight,
                            border = BorderStroke(1.dp, if (selectedMethod == label) PrimaryBlue else BorderLight),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = selectedMethod == label,
                                    onClick = { selectedMethod = label }
                                )
                                Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp), tint = PrimaryBlue)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(label, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !state.isSubmitting,
                    onClick = { viewModel.confirmDemoCheckout(checkoutTeacher, selectedMethod) }
                ) {
                    Text(if (state.isSubmitting) "Processing..." else "Pay ${DateUtils.formatCurrency(totalCost)}")
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !state.isSubmitting,
                    onClick = viewModel::dismissCheckout
                ) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun TeacherBookingContent(
    teacher: Teacher,
    viewModel: BookingViewModel,
    onReportClick: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val activity = context as? Activity
    val reviews = remember(teacher.uid) { viewModel.getReviews(teacher.uid) }
    val selectedSubject = state.selectedSubject.ifBlank { teacher.subjects.firstOrNull().orEmpty() }
    val selectedDate = state.selectedDate.ifBlank { teacher.availableDates.firstOrNull().orEmpty() }
    val selectedTime = state.selectedTime.ifBlank { teacher.availableSlots.firstOrNull().orEmpty() }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCardLight),
        border = BorderStroke(1.dp, BorderLight),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                UserAvatarBadge(initials = teacher.initials, size = 56)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(teacher.name, style = MaterialTheme.typography.titleLarge)
                        if (teacher.verified) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.Filled.Verified, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(18.dp))
                        }
                    }
                    Text(teacher.qualifications, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        AvailabilityPill(isAvailable = teacher.isAvailable)
                        Text(DateUtils.formatHourlyRate(teacher.hourlyRate), color = PriceCoral, fontWeight = FontWeight.Bold)
                    }
                }
                IconButton(onClick = onReportClick) {
                    Icon(Icons.Outlined.Flag, contentDescription = "Report teacher", tint = MaterialTheme.colorScheme.error)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(teacher.bio, style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Languages: ${teacher.languages.joinToString(", ")} • Classes: ${teacher.classesTaught.joinToString(", ")}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(14.dp))
            Text("Subject", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                teacher.subjects.forEach { subj ->
                    FilterChip(
                        selected = selectedSubject == subj,
                        onClick = { viewModel.selectSubject(subj) },
                        label = { Text(subj) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text("Available Dates", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                teacher.availableDates.forEach { date ->
                    FilterChip(
                        selected = selectedDate == date,
                        onClick = { viewModel.selectDate(date) },
                        label = { Text(date) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text("Time Slots", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                teacher.availableSlots.forEach { slot ->
                    FilterChip(
                        selected = selectedTime == slot,
                        onClick = { viewModel.selectTime(slot) },
                        label = { Text(slot) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text("Session Duration", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(1.0, 1.5, 2.0).forEach { hrs ->
                    FilterChip(
                        selected = state.selectedDuration == hrs,
                        onClick = { viewModel.selectDuration(hrs) },
                        label = { Text("$hrs hr") }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            val totalCost = teacher.hourlyRate * state.selectedDuration
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = PrimaryBlue.copy(alpha = 0.08f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${DateUtils.formatHourlyRate(teacher.hourlyRate)} × ${state.selectedDuration} hr",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = DateUtils.formatCurrency(totalCost),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = PrimaryBlue
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            FullWidthAppButton(
                text = "Book & Pay ${DateUtils.formatCurrency(totalCost)}",
                onClick = { viewModel.bookTeacher(activity, teacher) },
                enabled = teacher.isAvailable,
                isLoading = state.isSubmitting
            )

            if (reviews.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                Text("Student Reviews (${reviews.size})", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(6.dp))
                reviews.forEach { rev ->
                    Row(
                        modifier = Modifier.padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Star, contentDescription = null, tint = WarningAmber, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${rev.studentName}: ${rev.comment}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StudentBookingCard(
    booking: Booking,
    onJoinClass: () -> Unit,
    onChat: () -> Unit,
    onCancel: () -> Unit,
    onReschedule: () -> Unit,
    onRate: () -> Unit,
    onReport: () -> Unit
) {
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
                Column(modifier = Modifier.weight(1f)) {
                    Text("${booking.subject} • ${booking.teacherName}", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "${booking.date} at ${booking.time} (${booking.durationHours} hr) • ${DateUtils.formatCurrency(booking.totalAmount)}",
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

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(onClick = onChat, shape = RoundedCornerShape(10.dp)) {
                    Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Chat")
                }
                if (booking.status == BookingStatus.CONFIRMED) {
                    OutlinedButton(onClick = onJoinClass, shape = RoundedCornerShape(10.dp)) {
                        Icon(Icons.Outlined.Videocam, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Join Class")
                    }
                }
                if (booking.status == BookingStatus.PENDING || booking.status == BookingStatus.CONFIRMED) {
                    OutlinedButton(onClick = onReschedule, shape = RoundedCornerShape(10.dp)) {
                        Text("Reschedule")
                    }
                    TextButton(onClick = onCancel) {
                        Text("Cancel", color = MaterialTheme.colorScheme.error)
                    }
                }
                if (booking.status == BookingStatus.COMPLETED && !booking.studentRated) {
                    OutlinedButton(onClick = onRate, shape = RoundedCornerShape(10.dp)) {
                        Text("Rate Tutor")
                    }
                }
                TextButton(onClick = onReport) {
                    Text("Report")
                }
            }
        }
    }
}
