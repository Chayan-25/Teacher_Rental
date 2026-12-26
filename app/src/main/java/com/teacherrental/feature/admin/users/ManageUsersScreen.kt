package com.teacherrental.feature.admin.users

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
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.unit.dp
import com.teacherrental.core.ui.theme.AdminPalette
import com.teacherrental.core.ui.theme.ErrorRose
import com.teacherrental.core.ui.theme.SuccessEmerald
import com.teacherrental.di.AppModule
import com.teacherrental.domain.model.AccountStatus
import com.teacherrental.domain.model.UserRole
import kotlinx.coroutines.launch

@Composable
fun ManageUsersScreen(onBack: () -> Unit) {
    val users by AppModule.adminRepository.users.collectAsState()
    val scope = rememberCoroutineScope()
    var roleFilter by remember { mutableStateOf<UserRole?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    val filtered = users.filter { user ->
        val matchesRole = roleFilter == null || user.role == roleFilter
        val q = searchQuery.trim().lowercase()
        val matchesQuery = q.isEmpty() ||
            user.name.lowercase().contains(q) ||
            user.email.lowercase().contains(q)
        matchesRole && matchesQuery
    }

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
            Text("Manage Users", style = MaterialTheme.typography.headlineMedium, color = AdminPalette.TextPrimary)
        }

        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search name or email") },
            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(selected = roleFilter == null, onClick = { roleFilter = null }, label = { Text("All") })
            FilterChip(selected = roleFilter == UserRole.STUDENT, onClick = { roleFilter = UserRole.STUDENT }, label = { Text("Students") })
            FilterChip(selected = roleFilter == UserRole.TEACHER, onClick = { roleFilter = UserRole.TEACHER }, label = { Text("Teachers") })
            FilterChip(selected = roleFilter == UserRole.ADMIN, onClick = { roleFilter = UserRole.ADMIN }, label = { Text("Admins") })
        }

        if (filtered.isEmpty()) {
            Text("No users match your search.", color = AdminPalette.TextSecondary, modifier = Modifier.padding(top = 20.dp))
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(filtered, key = { it.uid }) { user ->
                    val isSuspended = user.status == AccountStatus.SUSPENDED
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = AdminPalette.Card),
                        border = BorderStroke(1.dp, AdminPalette.Border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(user.name, style = MaterialTheme.typography.titleMedium, color = AdminPalette.TextPrimary)
                                Text("${user.role.name} • ${user.email}", style = MaterialTheme.typography.bodyMedium, color = AdminPalette.TextSecondary)
                                Text(
                                    text = user.status.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSuspended) ErrorRose else SuccessEmerald
                                )
                            }
                            if (user.role != UserRole.ADMIN) {
                                OutlinedButton(onClick = {
                                    scope.launch {
                                        AppModule.adminRepository.updateUserStatus(
                                            uid = user.uid,
                                            status = if (isSuspended) AccountStatus.ACTIVE else AccountStatus.SUSPENDED
                                        )
                                    }
                                }) {
                                    Text(
                                        text = if (isSuspended) "Activate" else "Suspend",
                                        color = if (isSuspended) SuccessEmerald else ErrorRose
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
