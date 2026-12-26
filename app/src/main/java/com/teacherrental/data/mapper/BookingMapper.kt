package com.teacherrental.data.mapper

import com.teacherrental.data.dto.BookingDto
import com.teacherrental.data.dto.PaymentDto
import com.teacherrental.data.dto.PayoutRequestDto
import com.teacherrental.domain.model.Booking
import com.teacherrental.domain.model.BookingStatus
import com.teacherrental.domain.model.Payment
import com.teacherrental.domain.model.PaymentStatus
import com.teacherrental.domain.model.PayoutRequest
import com.teacherrental.domain.model.PayoutStatus

fun BookingDto.toDomain(): Booking = Booking(
    bookingId = bookingId,
    studentId = studentId,
    studentName = studentName,
    teacherId = teacherId,
    teacherName = teacherName,
    subject = subject,
    date = date,
    time = time,
    durationHours = durationHours,
    totalAmount = totalAmount,
    status = runCatching { BookingStatus.valueOf(status) }.getOrDefault(BookingStatus.PENDING),
    meetingLink = meetingLink,
    studentRated = studentRated
)

fun Booking.toDto(): BookingDto = BookingDto(
    bookingId = bookingId,
    studentId = studentId,
    studentName = studentName,
    teacherId = teacherId,
    teacherName = teacherName,
    subject = subject,
    date = date,
    time = time,
    durationHours = durationHours,
    totalAmount = totalAmount,
    status = status.name,
    meetingLink = meetingLink,
    studentRated = studentRated
)

fun PaymentDto.toDomain(): Payment = Payment(
    paymentId = paymentId,
    bookingId = bookingId,
    studentName = studentName,
    teacherName = teacherName,
    amount = amount,
    commission = commission,
    teacherNet = teacherNet,
    status = runCatching { PaymentStatus.valueOf(status) }.getOrDefault(PaymentStatus.PENDING),
    createdAt = createdAt,
    teacherId = teacherId,
    studentId = studentId,
    gatewayOrderId = gatewayOrderId,
    gatewayPaymentId = gatewayPaymentId
)

fun Payment.toDto(): PaymentDto = PaymentDto(
    paymentId = paymentId,
    bookingId = bookingId,
    studentId = studentId,
    studentName = studentName,
    teacherId = teacherId,
    teacherName = teacherName,
    amount = amount,
    commission = commission,
    teacherNet = teacherNet,
    status = status.name,
    createdAt = createdAt,
    gatewayOrderId = gatewayOrderId,
    gatewayPaymentId = gatewayPaymentId
)

fun PayoutRequestDto.toDomain(): PayoutRequest = PayoutRequest(
    payoutId = payoutId,
    teacherId = teacherId,
    teacherName = teacherName,
    amount = amount,
    status = runCatching { PayoutStatus.valueOf(status) }.getOrDefault(PayoutStatus.REQUESTED),
    requestedAt = requestedAt
)

fun PayoutRequest.toDto(): PayoutRequestDto = PayoutRequestDto(
    payoutId = payoutId,
    teacherId = teacherId,
    teacherName = teacherName,
    amount = amount,
    status = status.name,
    requestedAt = requestedAt
)
