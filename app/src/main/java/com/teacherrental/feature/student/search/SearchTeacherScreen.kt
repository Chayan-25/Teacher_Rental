package com.teacherrental.feature.student.search

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.teacherrental.core.ui.components.TeacherCard
import com.teacherrental.core.ui.components.UserAvatarBadge
import com.teacherrental.core.ui.theme.BorderLight
import com.teacherrental.core.ui.theme.SurfaceCardLight
import com.teacherrental.core.utils.DateUtils

@Composable
fun SearchTeacherScreen(
    onSelectTeacher: (String) -> Unit,
    viewModel: SearchViewModel = viewModel()
) {
    val user by viewModel.currentUser.collectAsState()
    val filter by viewModel.filter.collectAsState()
    val teachers by viewModel.results.collectAsState()
    val subjectOptions by viewModel.subjectOptions.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        // Header matching Find a Tutor reference
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Find a Tutor",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            UserAvatarBadge(initials = user?.initials ?: "ST", size = 44)
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "I AM LOOKING FOR",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(6.dp))

        OutlinedTextField(
            value = filter.query,
            onValueChange = viewModel::onQueryChanged,
            placeholder = { Text("Enter teacher's name or subject") },
            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
            trailingIcon = {
                if (filter.query.isNotEmpty()) {
                    IconButton(onClick = { viewModel.onQueryChanged("") }) {
                        Icon(Icons.Outlined.Close, contentDescription = "Clear search")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = SurfaceCardLight,
                unfocusedContainerColor = SurfaceCardLight,
                unfocusedBorderColor = BorderLight
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Subject chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            subjectOptions.forEach { subj ->
                FilterChip(
                    selected = filter.selectedSubject == subj,
                    onClick = { viewModel.onSubjectSelected(subj) },
                    label = { Text(subj) }
                )
            }
        }

        // Class & Location chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            viewModel.classOptions.forEach { cls ->
                FilterChip(
                    selected = filter.selectedClass == cls,
                    onClick = { viewModel.onClassSelected(cls) },
                    label = { Text(cls) }
                )
            }
            viewModel.locationOptions.drop(1).forEach { loc ->
                FilterChip(
                    selected = filter.selectedLocation == loc,
                    onClick = {
                        viewModel.onLocationSelected(if (filter.selectedLocation == loc) "All" else loc)
                    },
                    label = { Text(loc) }
                )
            }
        }

        // Hourly price slider
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Max rate: ${DateUtils.formatHourlyRate(filter.maxPrice)}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "${teachers.size} tutors found",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Slider(
            value = filter.maxPrice.toFloat(),
            onValueChange = { viewModel.onMaxPriceChanged(it.toDouble()) },
            valueRange = 100f..2000f
        )

        Spacer(modifier = Modifier.height(4.dp))

        if (teachers.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 40.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "No tutors match your filters",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Try broadening your search or clearing active filters.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(onClick = {
                    viewModel.onQueryChanged("")
                    viewModel.onSubjectSelected("All")
                    viewModel.onClassSelected("All")
                    viewModel.onLocationSelected("All")
                    viewModel.onMaxPriceChanged(2000.0)
                }) {
                    Text("Clear Filters")
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(teachers, key = { it.uid }) { teacher ->
                    TeacherCard(
                        teacher = teacher,
                        onClick = { onSelectTeacher(teacher.uid) }
                    )
                }
            }
        }
    }
}
