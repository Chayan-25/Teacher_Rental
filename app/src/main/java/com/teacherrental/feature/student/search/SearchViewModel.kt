package com.teacherrental.feature.student.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.teacherrental.di.AppModule
import com.teacherrental.domain.model.Teacher
import com.teacherrental.domain.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

data class SearchFilterState(
    val query: String = "",
    val selectedSubject: String = "All",
    val selectedClass: String = "All",
    val selectedLocation: String = "All",
    val maxPrice: Double = 2000.0
)

class SearchViewModel : ViewModel() {
    val currentUser: StateFlow<User?> = AppModule.authRepository.currentUser

    private val _filter = MutableStateFlow(SearchFilterState())
    val filter: StateFlow<SearchFilterState> = _filter.asStateFlow()

    val subjectOptions: StateFlow<List<String>> = AppModule.adminRepository.subjects
        .map { list ->
            val dynamic = list.map { it.name }.distinct()
            listOf("All") + dynamic.ifEmpty { listOf("Maths", "Science", "Biology", "Chemistry", "Computers", "English") }
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            listOf("All", "Maths", "Science", "Biology", "Chemistry", "Computers", "English")
        )

    val classOptions = listOf("All", "Class 8", "Class 9", "Class 10", "Class 11", "Class 12", "NEET")
    val locationOptions = listOf("All", "Bengaluru", "Mumbai", "Delhi", "Pune", "Remote")

    val results: StateFlow<List<Teacher>> = combine(
        AppModule.teacherRepository.teachers,
        _filter
    ) { _, f ->
        AppModule.searchTeachersUseCase(
            query = f.query,
            subject = f.selectedSubject,
            classLevel = f.selectedClass,
            location = f.selectedLocation,
            maxHourlyRate = f.maxPrice
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun onQueryChanged(value: String) = _filter.update { it.copy(query = value) }
    fun onSubjectSelected(value: String) = _filter.update { it.copy(selectedSubject = value) }
    fun onClassSelected(value: String) = _filter.update { it.copy(selectedClass = value) }
    fun onLocationSelected(value: String) = _filter.update { it.copy(selectedLocation = value) }
    fun onMaxPriceChanged(value: Double) = _filter.update { it.copy(maxPrice = value) }
}
