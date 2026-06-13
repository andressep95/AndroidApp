package com.example.androidapp.domain.usecase

import com.example.androidapp.domain.model.Session
import com.example.androidapp.domain.repository.AuthRepository

class LoginUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke(username: String, password: String): Result<Session> =
        authRepository.login(username, password)
}
