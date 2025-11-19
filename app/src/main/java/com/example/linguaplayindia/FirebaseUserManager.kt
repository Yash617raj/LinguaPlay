package com.example.linguaplayindia.auth

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

object FirebaseUserManager {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseDatabase.getInstance().reference

    val currentUser get() = auth.currentUser

    fun saveUserToRealtimeDb(
        name: String,
        email: String,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val uid = currentUser?.uid ?: return

        val data = mapOf(
            "uid" to uid,
            "name" to name,
            "email" to email,
            "createdAt" to System.currentTimeMillis()
        )

        db.child("users")
            .child(uid)
            .setValue(data)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { ex -> onFailure(ex) }
    }

    fun logout() {
        auth.signOut()
    }
}
