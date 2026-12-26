package com.teacherrental.feature.student.home

import androidx.lifecycle.ViewModel
import com.teacherrental.di.AppModule
import com.teacherrental.domain.model.Booking
import com.teacherrental.domain.model.NotificationItem
import com.teacherrental.domain.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class SubjectPerformance(
    val subject: String,
    val latestScore: String,
    val deltaText: String,
    val syllabusPercent: Int,
    val currentTopic: String,
    val points: List<Pair<String, Float>>
)

class StudentHomeViewModel : ViewModel() {
    val currentUser: StateFlow<User?> = AppModule.authRepository.currentUser
    val bookings: StateFlow<List<Booking>> = AppModule.bookingRepository.bookings
    val notifications: StateFlow<List<NotificationItem>> = AppModule.adminRepository.notifications

    private val subjectData = mapOf(
        "Biology" to SubjectPerformance(
            subject = "Biology",
            latestScore = "36/40",
            deltaText = "+5 from previous",
            syllabusPercent = 83,
            currentTopic = "Life Processes by Mr. James Blunt",
            points = listOf("Jul" to 28f, "Aug" to 35f, "Sep" to 31f, "Oct" to 36f, "Nov" to 36f, "Dec" to 34f)
        ),
        "Maths" to SubjectPerformance(
            subject = "Maths",
            latestScore = "38/40",
            deltaText = "+3 from previous",
            syllabusPercent = 90,
            currentTopic = "Differential Calculus by Digory Kirke",
            points = listOf("Jul" to 30f, "Aug" to 32f, "Sep" to 34f, "Oct" to 35f, "Nov" to 37f, "Dec" to 38f)
        ),
        "Computers" to SubjectPerformance(
            subject = "Computers",
            latestScore = "39/40",
            deltaText = "+4 from previous",
            syllabusPercent = 76,
            currentTopic = "Graphs & Trees by Christina Sanders",
            points = listOf("Jul" to 31f, "Aug" to 33f, "Sep" to 35f, "Oct" to 36f, "Nov" to 38f, "Dec" to 39f)
        )
    )

    private val _selectedSubject = MutableStateFlow(subjectData.getValue("Biology"))
    val selectedSubject: StateFlow<SubjectPerformance> = _selectedSubject.asStateFlow()

    val availableSubjects = subjectData.keys.toList()

    fun selectSubject(subject: String) {
        subjectData[subject]?.let { _selectedSubject.value = it }
    }
}
