package com.example.data.firebase

import android.content.Context
import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

object FirebaseManager {

    private const val TAG = "FirebaseManager"

    private var firestoreInstance: FirebaseFirestore? = null

    fun getFirestore(context: Context): FirebaseFirestore {

        firestoreInstance?.let {
            return it
        }

        return try {

            val db = FirebaseFirestore.getInstance()

            firestoreInstance = db

            Log.d(
                TAG,
                "Default Firestore initialized successfully"
            )

            db

        } catch (e: Exception) {

            Log.e(
                TAG,
                "Firestore initialization failed",
                e
            )

            throw e
        }
    }

    val auth: FirebaseAuth
        get() = FirebaseAuth.getInstance()
}