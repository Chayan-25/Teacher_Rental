package com.teacherrental.feature.admin.verification

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.teacherrental.di.AppModule
import com.teacherrental.domain.model.TeacherApplication
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class VerificationViewModel : ViewModel() {
    val applications: StateFlow<List<TeacherApplication>> = AppModule.adminRepository.applications

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    fun approve(uid: String) {
        viewModelScope.launch {
            AppModule.verifyTeacherUseCase.approve(uid)
            _actionMessage.value = "Teacher verified and published to marketplace."
        }
    }

    fun reject(uid: String) {
        viewModelScope.launch {
            AppModule.verifyTeacherUseCase.reject(uid)
            _actionMessage.value = "Application rejected."
        }
    }

    fun suspend(uid: String) {
        viewModelScope.launch {
            AppModule.verifyTeacherUseCase.suspend(uid)
            _actionMessage.value = "Teacher suspended."
        }
    }
}
