package com.teacherrental.feature.admin.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.ReportProblem
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.teacherrental.core.ui.components.DistributionPieChart
import com.teacherrental.core.ui.components.DualActivityLineChart
import com.teacherrental.core.ui.components.PieSlice
import com.teacherrental.core.ui.components.UserAvatarBadge
import com.teacherrental.core.ui.theme.AdminPalette
import com.teacherrental.core.ui.theme.SuccessEmerald
import com.teacherrental.core.utils.DateUtils
import com.teacherrental.domain.model.ApplicationStatus
import com.teacherrental.domain.model.PaymentStatus
import com.teacherrental.domain.model.ReportStatus

@Composable
fun AdminDashboardScreen(
    onOpenVerifications: () -> Unit,
    onOpenUsers: () -> Unit,
    onOpenBookings: () -> Unit,
    onOpenPayments: () -> Unit,
    onOpenReports: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAccount: () -> Unit,
    viewModel: AdminViewModel = viewModel()
) {
    val users by viewModel.users.collectAsState()
    val teachers by viewModel.teachers.collectAsState()
    val bookings by viewModel.bookings.collectAsState()
    val payments by viewModel.payments.collectAsState()
    val applications by viewModel.applications.collectAsState()
    val reports by viewModel.reports.collectAsState()
    val auditLogs by viewModel.auditLogs.collectAsState()
    val currentUser by com.teacherrental.di.AppModule.authRepository.currentUser.collectAsState()

    val pendingApps = applications.count { it.status == ApplicationStatus.PENDING }
    val openReports = reports.count { it.status != ReportStatus.RESOLVED }
    val totalRevenue = payments.filter { it.status == PaymentStatus.PAID }.sumOf { it.amount }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AdminPalette.Background)
            .verticalScroll(rememberScrollState())
            .padding(18.dp)
    ) {
        // Header matching Admin Panel mockup
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(AdminPalette.AccentBlue.copy(alpha = 0.2f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.Shield, contentDescription = null, tint = AdminPalette.AccentBlue)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Dashboard Overview",
                        style = MaterialTheme.typography.headlineMedium,
                        color = AdminPalette.TextPrimary
                    )
                    Text(
                        text = "Monitor platform performance & operations",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AdminPalette.TextSecondary
                    )
                }
            }
            UserAvatarBadge(
                initials = currentUser?.initials ?: "AD",
                size = 40,
                modifier = Modifier.clickable(onClick = onOpenAccount)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 2x2 KPI Cards (clickable shortcuts)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AdminKpiCard("Total Users", "${users.size}", "+12.5% this week", SuccessEmerald, Modifier.weight(1f).clickable(onClick = onOpenUsers))
            AdminKpiCard("Verified Teachers", "${teachers.count { it.verified }}", "+8.2% this week", SuccessEmerald, Modifier.weight(1f).clickable(onClick = onOpenVerifications))
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AdminKpiCard("Total Bookings", "${bookings.size}", "$pendingApps pending verify", AdminPalette.ChartAmber, Modifier.weight(1f).clickable(onClick = onOpenBookings))
            AdminKpiCard("Gross Revenue", DateUtils.formatCurrency(totalRevenue), "+23.1% this week", SuccessEmerald, Modifier.weight(1f).clickable(onClick = onOpenPayments))
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Activity Overview dual-line chart card
        AdminDarkCard(title = "Activity Overview", subtitle = "Weekly sessions and platform bookings") {
            DualActivityLineChart(
                data = viewModel.weeklyActivity,
                primaryColor = AdminPalette.ChartBlue,
                secondaryColor = AdminPalette.ChartGreen,
                gridColor = AdminPalette.Border,
                labelColor = AdminPalette.TextSecondary
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Performance / Subject Distribution pie chart card (computed dynamically from bookings)
        AdminDarkCard(title = "Subject Demand Distribution", subtitle = "Bookings breakdown by subject") {
            val palette = listOf(AdminPalette.ChartBlue, AdminPalette.ChartGreen, AdminPalette.ChartAmber, AdminPalette.ChartRed)
            val grouped = bookings.groupingBy { it.subject }.eachCount()
            val slices = if (grouped.isEmpty()) {
                listOf(
                    PieSlice("STEM", 45f, AdminPalette.ChartBlue),
                    PieSlice("Languages", 30f, AdminPalette.ChartGreen),
                    PieSlice("Coding", 15f, AdminPalette.ChartAmber),
                    PieSlice("Other", 10f, AdminPalette.ChartRed)
                )
            } else {
                val total = grouped.values.sum().coerceAtLeast(1)
                grouped.entries
                    .sortedByDescending { it.value }
                    .take(4)
                    .mapIndexed { idx, (subject, count) ->
                        PieSlice(subject, (count * 100f) / total, palette[idx % palette.size])
                    }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                DistributionPieChart(slices = slices)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    slices.forEach { s ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(s.color)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${s.label} ${s.percent.toInt()}%",
                                style = MaterialTheme.typography.bodyMedium,
                                color = AdminPalette.TextPrimary
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Admin Operations Navigation Tiles
        Text(
            text = "Management Modules",
            style = MaterialTheme.typography.titleMedium,
            color = AdminPalette.TextPrimary
        )
        Spacer(modifier = Modifier.height(10.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AdminActionTile("Verify Teachers", "$pendingApps pending", Icons.Outlined.VerifiedUser, onOpenVerifications, Modifier.weight(1f))
            AdminActionTile("Manage Users", "${users.size} accounts", Icons.Outlined.Groups, onOpenUsers, Modifier.weight(1f))
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AdminActionTile("Bookings", "${bookings.size} total", Icons.Outlined.CalendarMonth, onOpenBookings, Modifier.weight(1f))
            AdminActionTile("Payments & Payouts", "${payments.size} records", Icons.Outlined.Payments, onOpenPayments, Modifier.weight(1f))
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AdminActionTile("Reports", "$openReports open", Icons.Outlined.ReportProblem, onOpenReports, Modifier.weight(1f))
            AdminActionTile("Settings & Subjects", "Commission & rules", Icons.Outlined.Settings, onOpenSettings, Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Recent Activity (Audit Logs)
        AdminDarkCard(title = "Recent Activity", subtitle = "Latest system events and admin actions") {
            if (auditLogs.isEmpty()) {
                Text(
                    "No recent admin activity yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = AdminPalette.TextSecondary
                )
            } else {
                auditLogs.take(4).forEach { log ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(log.action, style = MaterialTheme.typography.bodyLarge, color = AdminPalette.TextPrimary)
                            Text("${log.target} • ${log.actor}", style = MaterialTheme.typography.bodyMedium, color = AdminPalette.TextSecondary)
                        }
                        Text(log.timestamp, style = MaterialTheme.typography.labelSmall, color = AdminPalette.TextSecondary)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminKpiCard(
    title: String,
    value: String,
    trend: String,
    trendColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = AdminPalette.Card),
        border = BorderStroke(1.dp, AdminPalette.Border)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, color = AdminPalette.TextSecondary)
            Spacer(modifier = Modifier.height(6.dp))
            Text(value, style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold), color = AdminPalette.TextPrimary)
            Spacer(modifier = Modifier.height(4.dp))
            Text(trend, style = MaterialTheme.typography.labelSmall, color = trendColor)
        }
    }
}

@Composable
private fun AdminDarkCard(
    title: String,
    subtitle: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = AdminPalette.Card),
        border = BorderStroke(1.dp, AdminPalette.Border)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = AdminPalette.TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = AdminPalette.TextSecondary)
            Spacer(modifier = Modifier.height(14.dp))
            content()
        }
    }
}

@Composable
private fun AdminActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = AdminPalette.Card,
        border = BorderStroke(1.dp, AdminPalette.Border)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = AdminPalette.AccentBlue)
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(title, style = MaterialTheme.typography.labelLarge, color = AdminPalette.TextPrimary)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = AdminPalette.TextSecondary)
            }
        }
    }
}
