package com.teacherrental.data.repository

import com.teacherrental.core.common.AppResult
import com.teacherrental.core.common.ErrorHandler
import com.teacherrental.data.dto.PaymentDto
import com.teacherrental.data.dto.PayoutRequestDto
import com.teacherrental.data.mapper.toDomain
import com.teacherrental.data.mapper.toDto
import com.teacherrental.data.remote.FirestoreDataSource
import com.teacherrental.di.FirebaseModule
import com.teacherrental.domain.model.Payment
import com.teacherrental.domain.model.PayoutRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Handles reading/writing payments (`payments/{paymentId}`) and teacher payouts (`payouts/{payoutId}`).
 */
class PaymentRepositoryImpl(
    private val firestoreDataSource: FirestoreDataSource? = null
) {
    fun observePayments(): Flow<List<Payment>> {
        val ds = firestoreDataSource ?: return InMemoryDataStore.payments
        return ds.observeCollection(FirebaseModule.Collections.PAYMENTS, PaymentDto::class.java)
            .map { list -> list.map { it.toDomain() } }
    }

    fun observePayouts(): Flow<List<PayoutRequest>> {
        val ds = firestoreDataSource ?: return InMemoryDataStore.payoutRequests
        return ds.observeCollection(FirebaseModule.Collections.PAYOUTS, PayoutRequestDto::class.java)
            .map { list -> list.map { it.toDomain() } }
    }

    suspend fun recordPayment(payment: Payment): AppResult<Unit> {
        val ds = firestoreDataSource ?: run {
            InMemoryDataStore.payments.value = listOf(payment) + InMemoryDataStore.payments.value
            return AppResult.Success(Unit)
        }
        return try {
            ds.setDocument(FirebaseModule.Collections.PAYMENTS, payment.paymentId, payment.toDto())
            AppResult.Success(Unit)
        } catch (t: Throwable) {
            AppResult.Error(ErrorHandler.toMessage(t), t)
        }
    }

    suspend fun recordPayout(payout: PayoutRequest): AppResult<Unit> {
        val ds = firestoreDataSource ?: run {
            InMemoryDataStore.payoutRequests.value = listOf(payout) + InMemoryDataStore.payoutRequests.value
            return AppResult.Success(Unit)
        }
        return try {
            ds.setDocument(FirebaseModule.Collections.PAYOUTS, payout.payoutId, payout.toDto())
            AppResult.Success(Unit)
        } catch (t: Throwable) {
            AppResult.Error(ErrorHandler.toMessage(t), t)
        }
    }
}
