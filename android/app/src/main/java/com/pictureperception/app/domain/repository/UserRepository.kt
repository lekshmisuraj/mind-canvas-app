package com.pictureperception.app.domain.repository

import com.pictureperception.app.domain.model.User
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    suspend fun getCurrentUser(): User?
    suspend fun updateUser(user: User): Result<Unit>
    fun observeCurrentUser(): Flow<User?>
    suspend fun logout(): Result<Unit>
}