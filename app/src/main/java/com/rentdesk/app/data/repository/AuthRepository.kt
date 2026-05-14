package com.rentdesk.app.data.repository

import com.rentdesk.app.network.AppwriteClient
import io.appwrite.ID
import io.appwrite.models.User

class AuthRepository {

    private val account = AppwriteClient.getAccount()

    // ── Register a new user ──────────────────────────────────────────────
    suspend fun registerUser(
        name: String,
        email: String,
        password: String
    ): Result<User<Map<String, Any>>> = runCatching {
        account.create(
            userId    = ID.unique(),
            email     = email,
            password  = password,
            name      = name
        )
    }

    // ── Login ────────────────────────────────────────────────────────────
    suspend fun login(
        email: String,
        password: String
    ): Result<Unit> = runCatching {
        account.createEmailPasswordSession(email, password)
    }

    // ── Get current logged-in user ───────────────────────────────────────
    suspend fun getCurrentUser(): Result<User<Map<String, Any>>> = runCatching {
        account.get()
    }

    // ── Logout ───────────────────────────────────────────────────────────
    suspend fun logout(): Result<Unit> = runCatching {
        account.deleteSession("current")
    }
}