package com.example.androidapp.data.auth

import android.content.Context
import com.example.androidapp.domain.model.Session
import com.example.androidapp.domain.model.UserRole

private const val PREFS_NAME = "auth_session"
private const val KEY_USER_ID = "user_id"
private const val KEY_USERNAME = "username"
private const val KEY_ROLE = "role"
private const val KEY_TOKEN = "token"
private const val KEY_BRANCH_ID = "branch_id"

class SessionStore(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun save(session: Session) {
        prefs.edit()
            .putLong(KEY_USER_ID, session.userId)
            .putString(KEY_USERNAME, session.username)
            .putString(KEY_ROLE, session.role.name)
            .putString(KEY_TOKEN, session.token)
            .putLong(KEY_BRANCH_ID, session.branchId)
            .apply()
    }

    fun clear() {
        prefs.edit().clear().apply()
    }

    fun load(): Session? {
        val token = prefs.getString(KEY_TOKEN, null) ?: return null
        val username = prefs.getString(KEY_USERNAME, null) ?: return null
        val roleStr = prefs.getString(KEY_ROLE, null) ?: return null
        val userId = prefs.getLong(KEY_USER_ID, -1L)
        val branchId = prefs.getLong(KEY_BRANCH_ID, 1L)
        if (userId == -1L) return null
        val role = runCatching { UserRole.valueOf(roleStr) }.getOrNull() ?: return null
        return Session(userId = userId, username = username, role = role, token = token, branchId = branchId)
    }
}
