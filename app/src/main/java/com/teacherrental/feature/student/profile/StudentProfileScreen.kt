package com.teacherrental.feature.student.profile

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.teacherrental.core.ui.components.FullWidthAppButton
import com.teacherrental.core.ui.components.UserAvatarBadge
import com.teacherrental.core.ui.theme.BorderLight
import com.teacherrental.core.ui.theme.PrimaryBlue
import com.teacherrental.core.ui.theme.SurfaceCardLight
import com.teacherrental.di.AppModule
import com.teacherrental.domain.model.BookingStatus

@Composable
fun StudentProfileScreen(
    onOpenFullProfile: () -> Unit
) {
    val user by AppModule.authRepository.currentUser.collectAsState()
    val bookings by AppModule.bookingRepository.bookings.collectAsState()
    val reviews by AppModule.teacherRepository.reviews.collectAsState()
    val notifications by AppModule.adminRepository.notifications.collectAsState()

    val myBookings = bookings.filter { it.studentId == user?.uid }
    val upcoming = myBookings.count { it.status == BookingStatus.PENDING || it.status == BookingStatus.CONFIRMED }
    val completed = myBookings.count { it.status == BookingStatus.COMPLETED }
    val myReviews = reviews.count { it.studentId == user?.uid }
    val unreadNotes = notifications.count { !it.isRead && (it.userId == "all" || it.userId == user?.uid) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text(
            text = "Student Profile",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceCardLight),
            border = BorderStroke(1.dp, BorderLight)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                UserAvatarBadge(initials = user?.initials ?: "ST", size = 56)
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(user?.name ?: "Student", style = MaterialTheme.typography.titleLarge)
                    Text(
                        user?.email.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (!user?.phone.isNullOrBlank()) {
                        Text(
                            user?.phone.orEmpty(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ProfileStatCard("Upcoming", "$upcoming", Modifier.weight(1f))
            ProfileStatCard("Completed", "$completed", Modifier.weight(1f))
            ProfileStatCard("Reviews", "$myReviews", Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(16.dp))
        FullWidthAppButton(
            text = if (unreadNotes > 0) "Account & Notifications ($unreadNotes new)" else "Edit Profile & Notifications",
            onClick = onOpenFullProfile
        )

        Spacer(modifier = Modifier.height(10.dp))
        OutlinedButton(
            onClick = { AppModule.authRepository.logout() },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Sign Out", color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
private fun ProfileStatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCardLight),
        border = BorderStroke(1.dp, BorderLight)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold), color = PrimaryBlue)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
