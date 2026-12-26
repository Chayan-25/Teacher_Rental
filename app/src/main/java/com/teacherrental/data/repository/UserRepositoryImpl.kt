package com.teacherrental.data.repository

import com.teacherrental.core.common.AppResult
import com.teacherrental.core.common.ErrorHandler
import com.teacherrental.data.dto.UserDto
import com.teacherrental.data.mapper.toDomain
import com.teacherrental.data.mapper.toDto
import com.teacherrental.data.remote.FirestoreDataSource
import com.teacherrental.di.FirebaseModule
import com.teacherrental.domain.model.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Handles reading/writing user profiles in Firestore (`users/{uid}`).
 */
class UserRepositoryImpl(
    private val firestoreDataSource: FirestoreDataSource? = null
) {
    fun observeUsers(): Flow<List<User>> {
        val ds = firestoreDataSource ?: return InMemoryDataStore.users
        return ds.observeCollection(FirebaseModule.Collections.USERS, UserDto::class.java)
            .map { list -> list.map { it.toDomain() } }
    }

    suspend fun getUser(uid: String): User? {
        val ds = firestoreDataSource
            ?: return InMemoryDataStore.users.value.firstOrNull { it.uid == uid }
        return runCatching {
            ds.getDocument(FirebaseModule.Collections.USERS, uid, UserDto::class.java)?.toDomain()
        }.getOrNull()
    }

    suspend fun saveUser(user: User): AppResult<Unit> {
        val ds = firestoreDataSource ?: run {
            InMemoryDataStore.users.value = listOf(user) +
                InMemoryDataStore.users.value.filterNot { it.uid == user.uid }
            return AppResult.Success(Unit)
        }
        return try {
            ds.setDocument(FirebaseModule.Collections.USERS, user.uid, user.toDto(), merge = true)
            AppResult.Success(Unit)
        } catch (t: Throwable) {
            AppResult.Error(ErrorHandler.toMessage(t), t)
        }
    }
}
