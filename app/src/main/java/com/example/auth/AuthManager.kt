package com.example.auth

import com.google.firebase.auth.FirebaseAuth

object AuthManager {
    private val auth: FirebaseAuth? by lazy {
        try {
            FirebaseAuth.getInstance()
        } catch (e: Exception) {
            null
        }
    }

    fun isUserLoggedIn(): Boolean {
        return try {
            auth?.currentUser != null
        } catch (e: Exception) {
            false
        }
    }

    fun getCurrentUser() = try {
        auth?.currentUser
    } catch (e: Exception) {
        null
    }

    fun signOut() {
        try {
            auth?.signOut()
        } catch (e: Exception) {
            // ignore
        }
    }
}

