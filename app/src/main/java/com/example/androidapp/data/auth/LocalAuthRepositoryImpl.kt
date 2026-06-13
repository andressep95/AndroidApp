package com.example.androidapp.data.auth

import com.example.androidapp.data.local.dao.UserDao
import com.example.androidapp.domain.model.Session
import com.example.androidapp.domain.model.UserRole
import com.example.androidapp.domain.repository.AuthRepository
import java.security.MessageDigest
import java.util.UUID

class LocalAuthRepositoryImpl(
    private val userDao: UserDao,
    private val sessionStore: SessionStore,
) : AuthRepository {

    override suspend fun login(username: String, password: String): Result<Session> {
        val user = userDao.findByUsername(username.trim())
            ?: return Result.failure(Exception("Invalid credentials"))

        if (user.passwordHash != hashPassword(password)) {
            return Result.failure(Exception("Invalid credentials"))
        }

        val role = runCatching { UserRole.valueOf(user.role) }.getOrNull()
            ?: return Result.failure(Exception("Unknown role"))

        val session = Session(
            userId = user.id,
            username = user.username,
            role = role,
            token = UUID.randomUUID().toString(),
            branchId = user.branchId,
        )
        sessionStore.save(session)
        return Result.success(session)
    }

    override suspend fun logout() {
        sessionStore.clear()
    }

    override fun getCurrentSession(): Session? = sessionStore.load()

    companion object {
        private const val SALT = "pos_tuu_v1"

        fun hashPassword(raw: String): String {
            val digest = MessageDigest.getInstance("SHA-256")
            return digest.digest("$SALT$raw".toByteArray())
                .joinToString("") { "%02x".format(it) }
        }
    }
}
