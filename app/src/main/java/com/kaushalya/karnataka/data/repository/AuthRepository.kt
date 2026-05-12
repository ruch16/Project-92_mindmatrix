package com.kaushalya.karnataka.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.kaushalya.karnataka.data.db.dao.UserDao
import com.kaushalya.karnataka.data.db.entity.AppUser
import com.kaushalya.karnataka.data.db.entity.UserRole
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import javax.inject.Inject
import javax.inject.Singleton

sealed class AuthResult {
    data class Success(val user: AppUser) : AuthResult()
    data class Error(val message: String) : AuthResult()
}

@Singleton
class AuthRepository @Inject constructor(
    private val userDao: UserDao,
    private val dataStore: DataStore<Preferences>
) {
    companion object {
        val KEY_USER_ID   = stringPreferencesKey("session_user_id")
        val KEY_USER_ROLE = stringPreferencesKey("session_user_role")
        val KEY_USER_NAME = stringPreferencesKey("session_user_name")
    }

    // ── Session ───────────────────────────────────────────────

    val sessionUserId: Flow<String?> = dataStore.data.map { it[KEY_USER_ID] }
    val sessionRole: Flow<UserRole?> = dataStore.data.map {
        it[KEY_USER_ROLE]?.let { r -> runCatching { UserRole.valueOf(r) }.getOrNull() }
    }
    val sessionUserName: Flow<String?> = dataStore.data.map { it[KEY_USER_NAME] }

    suspend fun saveSession(user: AppUser) {
        dataStore.edit {
            it[KEY_USER_ID]   = user.id
            it[KEY_USER_ROLE] = user.role.name
            it[KEY_USER_NAME] = user.name
        }
    }

    suspend fun clearSession() {
        dataStore.edit {
            it.remove(KEY_USER_ID)
            it.remove(KEY_USER_ROLE)
            it.remove(KEY_USER_NAME)
        }
    }

    // ── Sign Up ───────────────────────────────────────────────

    suspend fun signUp(
        name: String,
        email: String,
        phone: String,
        password: String,
        role: UserRole
    ): AuthResult {
        // Check duplicates
        if (userDao.emailExists(email) > 0)
            return AuthResult.Error("An account with this email already exists")
        if (userDao.phoneExists(phone) > 0)
            return AuthResult.Error("An account with this phone number already exists")

        val user = AppUser(
            name         = name.trim(),
            email        = email.trim().lowercase(),
            phone        = phone.trim(),
            passwordHash = hash(password),
            role         = role
        )
        return try {
            userDao.insert(user)
            saveSession(user)
            AuthResult.Success(user)
        } catch (e: Exception) {
            AuthResult.Error("Sign up failed: ${e.message}")
        }
    }

    // ── Login ─────────────────────────────────────────────────

    suspend fun login(email: String, password: String, role: UserRole): AuthResult {
        val user = userDao.login(
            email = email.trim().lowercase(),
            hash  = hash(password),
            role  = role
        )
        return if (user != null) {
            saveSession(user)
            AuthResult.Success(user)
        } else {
            AuthResult.Error("Incorrect email or password")
        }
    }

    suspend fun getUserById(id: String): AppUser? = userDao.findById(id)

    suspend fun linkWorkerProfile(userId: String, workerId: String) =
        userDao.linkWorkerProfile(userId, workerId)

    // ── SHA-256 hash (no plain-text passwords stored) ─────────
    private fun hash(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
