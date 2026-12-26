package com.teacherrental.data.mapper

import com.teacherrental.data.dto.ApplicationDto
import com.teacherrental.data.dto.ReviewDto
import com.teacherrental.data.dto.TeacherDto
import com.teacherrental.domain.model.ApplicationStatus
import com.teacherrental.domain.model.Review
import com.teacherrental.domain.model.Teacher
import com.teacherrental.domain.model.TeacherApplication

fun TeacherDto.toDomain(): Teacher = Teacher(
    uid = uid,
    name = name,
    bio = bio,
    subjects = subjects,
    classesTaught = classesTaught,
    languages = languages,
    location = location,
    hourlyRate = hourlyRate,
    rating = rating,
    reviewCount = reviewCount,
    verified = verified,
    isAvailable = isAvailable,
    qualifications = qualifications,
    availableDates = availableDates,
    availableSlots = availableSlots,
    holidays = holidays
)

fun Teacher.toDto(): TeacherDto = TeacherDto(
    uid = uid,
    name = name,
    bio = bio,
    subjects = subjects,
    classesTaught = classesTaught,
    languages = languages,
    location = location,
    hourlyRate = hourlyRate,
    rating = rating,
    reviewCount = reviewCount,
    verified = verified,
    isAvailable = isAvailable,
    qualifications = qualifications,
    availableDates = availableDates,
    availableSlots = availableSlots,
    holidays = holidays
)

fun ReviewDto.toDomain(): Review = Review(
    reviewId = reviewId,
    studentId = studentId,
    studentName = studentName,
    teacherId = teacherId,
    rating = rating,
    comment = comment,
    createdAt = createdAt
)

fun Review.toDto(): ReviewDto = ReviewDto(
    reviewId = reviewId,
    studentId = studentId,
    studentName = studentName,
    teacherId = teacherId,
    rating = rating,
    comment = comment,
    createdAt = createdAt
)

fun ApplicationDto.toDomain(): TeacherApplication = TeacherApplication(
    uid = uid,
    applicantName = applicantName,
    email = email,
    qualifications = qualifications,
    subjects = subjects,
    classesTaught = classesTaught,
    languages = languages,
    hourlyRate = hourlyRate,
    documents = documents,
    status = runCatching { ApplicationStatus.valueOf(status) }.getOrDefault(ApplicationStatus.PENDING),
    submittedAt = submittedAt
)

fun TeacherApplication.toDto(): ApplicationDto = ApplicationDto(
    uid = uid,
    applicantName = applicantName,
    email = email,
    qualifications = qualifications,
    subjects = subjects,
    classesTaught = classesTaught,
    languages = languages,
    hourlyRate = hourlyRate,
    documents = documents,
    status = status.name,
    submittedAt = submittedAt
)
