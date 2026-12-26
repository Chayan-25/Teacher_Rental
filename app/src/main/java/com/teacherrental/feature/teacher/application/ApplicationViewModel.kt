package com.teacherrental.feature.teacher.application

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.teacherrental.core.common.AppResult
import com.teacherrental.core.utils.ValidationUtils
import com.teacherrental.di.AppModule
import com.teacherrental.domain.model.ApplicationStatus
import com.teacherrental.domain.model.TeacherApplication
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TeacherApplicationUiState(
    val qualifications: String = "",
    val selectedSubjects: Set<String> = setOf("Maths"),
    val selectedClasses: Set<String> = setOf("Class 10"),
    val selectedLanguages: Set<String> = setOf("English"),
    val hourlyRate: String = "500",
    val documentLinkInput: String = "",
    val uploadedDocs: List<String> = emptyList(),
    val message: String? = null,
    val isError: Boolean = false,
    val isSubmitting: Boolean = false
)

class ApplicationViewModel : ViewModel() {
    val existingApplications = AppModule.adminRepository.applications
    val currentUser = AppModule.authRepository.currentUser

    private val _uiState = MutableStateFlow(TeacherApplicationUiState())
    val uiState: StateFlow<TeacherApplicationUiState> = _uiState.asStateFlow()

    val subjectOptions = listOf("Maths", "Physics", "Chemistry", "Biology", "Computers", "English")
    val classOptions = listOf("Class 6", "Class 8", "Class 10", "Class 12", "College")
    val languageOptions = listOf("English", "Hindi", "Spanish", "French")

    fun onQualificationsChanged(value: String) = _uiState.update { it.copy(qualifications = value, message = null, isError = false) }
    fun onHourlyRateChanged(value: String) = _uiState.update { it.copy(hourlyRate = value, message = null, isError = false) }
    fun onDocumentLinkChanged(value: String) = _uiState.update { it.copy(documentLinkInput = value, message = null, isError = false) }

    fun toggleSubject(subj: String) = _uiState.update {
        val next = if (subj in it.selectedSubjects) it.selectedSubjects - subj else it.selectedSubjects + subj
        it.copy(selectedSubjects = next)
    }

    fun toggleClass(cls: String) = _uiState.update {
        val next = if (cls in it.selectedClasses) it.selectedClasses - cls else it.selectedClasses + cls
        it.copy(selectedClasses = next)
    }

    fun toggleLanguage(lang: String) = _uiState.update {
        val next = if (lang in it.selectedLanguages) it.selectedLanguages - lang else it.selectedLanguages + lang
        it.copy(selectedLanguages = next)
    }

    fun addDocumentLink() {
        val raw = _uiState.value.documentLinkInput.trim()
        if (raw.isBlank()) {
            _uiState.update { it.copy(message = "Paste a Google Drive or document link first.", isError = true) }
            return
        }
        if (!ValidationUtils.isValidDocumentLink(raw)) {
            _uiState.update { it.copy(message = "Enter a valid link starting with https://", isError = true) }
            return
        }
        if (raw in _uiState.value.uploadedDocs) {
            _uiState.update { it.copy(documentLinkInput = "", message = "Link already added.", isError = false) }
            return
        }
        _uiState.update {
            it.copy(
                uploadedDocs = it.uploadedDocs + raw,
                documentLinkInput = "",
                message = "Document link added.",
                isError = false
            )
        }
    }

    fun removeDocument(doc: String) = _uiState.update {
        it.copy(uploadedDocs = it.uploadedDocs - doc)
    }

    fun submitApplication() {
        val user = AppModule.authRepository.currentUser.value
        val s = _uiState.value
        val rate = s.hourlyRate.toDoubleOrNull() ?: 0.0
        val pendingLink = s.documentLinkInput.trim()
        val finalDocs = buildList {
            addAll(s.uploadedDocs)
            if (pendingLink.isNotBlank() && ValidationUtils.isValidDocumentLink(pendingLink) && pendingLink !in s.uploadedDocs) {
                add(pendingLink)
            }
        }
        if (pendingLink.isNotBlank() && !ValidationUtils.isValidDocumentLink(pendingLink)) {
            _uiState.update { it.copy(message = "Document link must start with https://", isError = true) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, message = null, isError = false) }
            val app = TeacherApplication(
                uid = user?.uid ?: "app_${System.currentTimeMillis()}",
                applicantName = user?.name ?: "Teacher Applicant",
                email = user?.email ?: "applicant@teacherrental.com",
                qualifications = s.qualifications,
                subjects = s.selectedSubjects.toList(),
                classesTaught = s.selectedClasses.toList(),
                languages = s.selectedLanguages.toList(),
                hourlyRate = rate,
                documents = finalDocs,
                status = ApplicationStatus.PENDING,
                submittedAt = "Just now"
            )
            val result = AppModule.applyTeacherUseCase(app)
            _uiState.update {
                when (result) {
                    is AppResult.Success -> it.copy(
                        isSubmitting = false,
                        uploadedDocs = finalDocs,
                        documentLinkInput = "",
                        message = "Application submitted! Admin will review your profile shortly.",
                        isError = false
                    )
                    is AppResult.Error -> it.copy(isSubmitting = false, message = result.message, isError = true)
                    AppResult.Loading -> it
                }
            }
        }
    }
}
