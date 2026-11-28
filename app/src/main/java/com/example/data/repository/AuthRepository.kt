
package com.example.data.repository

import android.content.Context
import android.util.Log
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.R
import com.example.data.firebase.FirebaseManager
import com.example.data.model.UserAccount
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class AuthRepository(private val context: Context) {

    private val TAG = "AuthRepository"
    private val auth: FirebaseAuth = FirebaseManager.auth
    private val credentialManager = CredentialManager.create(context)

    private val _currentUserAccount = MutableStateFlow<UserAccount?>(null)
    val currentUserAccount: StateFlow<UserAccount?> =
        _currentUserAccount.asStateFlow()

    init {
        val currentFbUser: FirebaseUser? = auth.currentUser

        if (currentFbUser != null) {
            CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                loadExistingAccount(currentFbUser)
            }
        }
    }

    private suspend fun loadExistingAccount(firebaseUser: FirebaseUser) {
        try {
            val db = FirebaseManager.getFirestore(context)

            val adminDoc = db.collection("admins")
                .document(firebaseUser.uid)
                .get()
                .await()

            if (adminDoc.exists()) {
                _currentUserAccount.value = UserAccount(
                    uid = firebaseUser.uid,
                    fullName = adminDoc.getString("name")
                        ?: adminDoc.getString("fullName")
                        ?: "Admin",
                    email = firebaseUser.email ?: "",
                    role = "admin"
                )
            } else {
                val profile = fetchUserProfile(firebaseUser.uid)

                _currentUserAccount.value = profile ?: UserAccount(
                    uid = firebaseUser.uid,
                    fullName = firebaseUser.displayName ?: "Citizen User",
                    email = firebaseUser.email ?: "",
                    phone = firebaseUser.phoneNumber ?: "",
                    role = "user"
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Could not load existing account", e)
        }
    }

    suspend fun signInWithGoogle(): Result<UserAccount> {
        return try {
            val webClientId =
                context.getString(R.string.default_web_client_id)

            val googleOption =
                GetSignInWithGoogleOption.Builder(webClientId).build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleOption)
                .build()

            val result = credentialManager.getCredential(
                context = context,
                request = request
            )

            val credential = result.credential

            if (credential is CustomCredential &&
                credential.type ==
                GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleCredential =
                    GoogleIdTokenCredential.createFrom(credential.data)

                val authCredential = GoogleAuthProvider.getCredential(
                    googleCredential.idToken,
                    null
                )

                val authResult =
                    auth.signInWithCredential(authCredential).await()

                val fbUser = authResult.user
                    ?: throw IllegalStateException("Firebase user is null")

                val account = checkAndCreateUserInFirestore(
                    uid = fbUser.uid,
                    name = fbUser.displayName ?: "Citizen User",
                    email = fbUser.email ?: "",
                    phone = fbUser.phoneNumber ?: ""
                ).copy(role = "user")

                _currentUserAccount.value = account
                Result.success(account)

            } else {
                Result.failure(
                    IllegalStateException("Unsupported credential type")
                )
            }

        } catch (e: GetCredentialCancellationException) {
            Log.w(TAG, "Google Sign-In cancelled")
            Result.failure(e)

        } catch (e: Exception) {
            Log.e(TAG, "Google Sign-In failed", e)
            Result.failure(e)
        }
    }

    suspend fun registerWithEmail(
        name: String,
        email: String,
        phone: String,
        pass: String,
        isAdminRole: Boolean = false
    ): Result<UserAccount> {

        return try {
            val authResult =
                auth.createUserWithEmailAndPassword(email, pass).await()

            val fbUser = authResult.user
                ?: throw IllegalStateException("User creation failed")

            val account = UserAccount(
                uid = fbUser.uid,
                fullName = name,
                email = email,
                phone = phone,
                role = "user",
                createdAt = System.currentTimeMillis()
            )

            saveUserToFirestore(account)

            _currentUserAccount.value = account
            Result.success(account)

        } catch (e: Exception) {
            Log.e(TAG, "Register with email failed", e)
            Result.failure(e)
        }
    }

    // Normal User and Admin Login
    suspend fun loginWithEmail(
        email: String,
        pass: String
    ): Result<UserAccount> {

        return try {

            // Step 1: Firebase Authentication
            val authResult = auth
                .signInWithEmailAndPassword(email.trim(), pass)
                .await()

            val fbUser = authResult.user
                ?: throw IllegalStateException("Firebase login failed")

            // Step 2: Connect Firestore
            val db = FirebaseManager.getFirestore(context)
            db.enableNetwork().await()

            // Step 3: Check Admin Collection
            val adminDoc = db.collection("admins")
                .document(fbUser.uid)
                .get()
                .await()

            // Step 4: Get User Profile
            val profile = fetchUserProfile(fbUser.uid)

            // Step 5: Create User Account
            val account = UserAccount(
                uid = fbUser.uid,

                fullName = if (adminDoc.exists()) {
                    adminDoc.getString("name")
                        ?: adminDoc.getString("fullName")
                        ?: "Admin"
                } else {
                    profile?.fullName
                        ?: fbUser.displayName
                        ?: email.substringBefore("@")
                },

                email = fbUser.email ?: email,

                phone = profile?.phone
                    ?: fbUser.phoneNumber
                    ?: "",

                role = if (adminDoc.exists()) {
                    "admin"
                } else {
                    "user"
                }
            )

            // Step 6: Save Current User
            _currentUserAccount.value = account

            Log.d(TAG, "Login successful")
            Log.d(TAG, "User Role: ${account.role}")

            Result.success(account)

        } catch (e: Exception) {

            Log.e(TAG, "Email Login Failed", e)

            Result.failure(e)
        }
    }





    // Separate Admin Login

    suspend fun checkAndCreateUserInFirestore(
        uid: String,
        name: String,
        email: String,
        phone: String
    ): UserAccount {

        val existing = fetchUserProfile(uid)

        if (existing != null) {
            return existing.copy(role = "user")
        }

        val newAccount = UserAccount(
            uid = uid,
            fullName = name,
            email = email,
            phone = phone,
            role = "user",
            createdAt = System.currentTimeMillis()
        )

        saveUserToFirestore(newAccount)
        return newAccount
    }

    private suspend fun saveUserToFirestore(user: UserAccount) {
        try {
            val db = FirebaseManager.getFirestore(context)

            val data = mapOf(
                "uid" to user.uid,
                "fullName" to user.fullName,
                "email" to user.email,
                "phone" to user.phone,
                "role" to "user",
                "profileImage" to user.profileImage,
                "createdAt" to com.google.firebase.Timestamp.now()
            )

            db.collection("users")
                .document(user.uid)
                .set(data)
                .await()

            Log.d(TAG, "User profile saved")

        } catch (e: Exception) {
            Log.w(TAG, "Could not save user profile", e)
        }
    }

    suspend fun fetchUserProfile(uid: String): UserAccount? {
        return try {
            val db = FirebaseManager.getFirestore(context)

            val doc = db.collection("users")
                .document(uid)
                .get()
                .await()

            if (doc.exists()) {
                UserAccount(
                    uid = doc.getString("uid") ?: uid,
                    fullName = doc.getString("fullName")
                        ?: "Citizen User",
                    email = doc.getString("email") ?: "",
                    phone = doc.getString("phone") ?: "",
                    role = "user",
                    profileImage = doc.getString("profileImage") ?: ""
                )
            } else {
                null
            }

        } catch (e: Exception) {
            Log.w(TAG, "Error fetching user profile", e)
            null
        }
    }

    fun switchRoleForDemo(newRole: String) {
        val current = _currentUserAccount.value ?: UserAccount(
            fullName = if (newRole == "admin")
                "Admin Supervisor" else "Citizen Reporter",
            email = if (newRole == "admin")
                "admin@streetfix.gov" else "citizen@streetfix.org",
            role = newRole
        )

        val updated = current.copy(
            role = newRole,
            fullName = if (newRole == "admin" &&
                current.fullName.contains("Citizen")
            ) "Admin Supervisor" else current.fullName
        )

        _currentUserAccount.value = updated
    }

    fun signOut() {
        try {
            auth.signOut()
        } catch (e: Exception) {
            Log.w(TAG, "Error during signOut", e)
        }

        _currentUserAccount.value = null
    }

    val isUserLoggedIn: Boolean
        get() = auth.currentUser != null ||
                _currentUserAccount.value != null
}
