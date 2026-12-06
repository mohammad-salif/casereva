package com.example.firebase

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import org.json.JSONObject

enum class OperationType {
    CREATE,
    UPDATE,
    DELETE,
    GET,
    LIST,
    WRITE
}

object FirestoreErrorHandler {
    private const val TAG = "AtelierFirestoreError"

    fun handleFirestoreError(
        error: Throwable,
        operationType: OperationType,
        path: String?
    ) {
        val currentUser = FirebaseAuth.getInstance().currentUser
        val payload = JSONObject().apply {
            put("error", error.message ?: error.toString())
            put("operationType", operationType.name.lowercase())
            put("path", path ?: "")
            put("authInfo", JSONObject().apply {
                put("userId", currentUser?.uid ?: "")
                put("email", currentUser?.email ?: "")
                put("emailVerified", currentUser?.isEmailVerified ?: false)
            })
        }
        Log.e(TAG, "Firestore Error: $payload", error)
    }
}
