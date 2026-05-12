package com.tripmanager.domain.repository

import com.tripmanager.domain.model.User
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val currentUser: Flow<User?>
    
    suspend fun login(email: String, pass: String): Result<User>
    suspend fun register(email: String, pass: String, name: String): Result<User>
    suspend fun logout()
    suspend fun forgotPassword(email: String): Result<Unit>
}
