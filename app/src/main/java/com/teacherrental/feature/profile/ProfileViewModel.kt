package com.teacherrental.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.teacherrental.core.common.AppResult
import com.teacherrental.di.AppModule
import com.teacherrental.di.FirebaseModule
import com.teacherrental.domain.model.NotificationItem
import com.teacherrental.domain.model.User
import com.teacherrental.domain.model.UserRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProfileViewModel : ViewModel() {
    val currentUser: StateFlow<User?> = AppModule.authRepository.currentUser
    val notifications: StateFlow<List<NotificationItem>> = AppModule.adminRepository.notifications
    val isFirebaseConnected: StateFlow<Boolean> = FirebaseModule.isConfigured

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    fun updateProfile(name: String, phone: String) {
        if (name.trim().length < 2) {
            _statusMessage.value = "Name must be at least 2 characters."
            return
        }
        viewModelScope.launch {
            when (val res = AppModule.authRepository.updateProfile(name, phone)) {
                is AppResult.Success -> _statusMessage.value = "Profile updated."
                is AppResult.Error -> _statusMessage.value = res.message
                AppResult.Loading -> Unit
            }
        }
    }

    fun markRead(notificationId: String) {
        viewModelScope.launch {
            AppModule.adminRepository.markNotificationRead(notificationId)
        }
    }

    fun markAllRead(ids: List<String>) {
        viewModelScope.launch {
            ids.forEach { AppModule.adminRepository.markNotificationRead(it) }
        }
    }

    fun clearMessage() {
        _statusMessage.value = null
    }

    fun switchRole(role: UserRole) {
        AppModule.authRepository.switchDemoRole(role)
    }

    fun logout() {
        AppModule.authRepository.logout()
    }
}
