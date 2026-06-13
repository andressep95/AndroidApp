package com.example.androidapp.domain.repository

import com.example.androidapp.domain.model.Session

interface AuthRepository {
    suspend fun login(username: String, password: String): Result<Session>
    suspend fun logout()
    fun getCurrentSession(): Session?
}
