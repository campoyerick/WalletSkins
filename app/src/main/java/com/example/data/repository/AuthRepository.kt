package com.example.data.repository

import android.content.Context
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.example.BuildConfig
import com.example.data.model.Account
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await

/**
 * Every visitor gets an anonymous account so their designs persist immediately. Signing in with Google
 * links that account (keeping its data) and unlocks publishing to the community.
 */
class AuthRepository(private val auth: FirebaseAuth = FirebaseAuth.getInstance()) {

    private val _account = MutableStateFlow(auth.currentUser?.toAccount())
    val account: StateFlow<Account?> = _account.asStateFlow()

    private val listener = FirebaseAuth.AuthStateListener { _account.value = it.currentUser?.toAccount() }

    init {
        auth.addAuthStateListener(listener)
    }

    fun close() = auth.removeAuthStateListener(listener)

    suspend fun ensureSignedIn(): Account {
        val user = auth.currentUser ?: auth.signInAnonymously().await().user
            ?: error("Anonymous sign-in returned no user")
        return user.toAccount().also { _account.value = it }
    }

    /**
     * Shows the Google account picker. Returns false when the user dismissed it.
     * [activityContext] must be an Activity context (Credential Manager shows UI).
     */
    suspend fun signInWithGoogle(activityContext: Context): Boolean {
        val option = GetSignInWithGoogleOption.Builder(BuildConfig.GOOGLE_WEB_CLIENT_ID).build()
        val request = GetCredentialRequest.Builder().addCredentialOption(option).build()
        val credential = try {
            CredentialManager.create(activityContext).getCredential(activityContext, request).credential
        } catch (e: androidx.credentials.exceptions.GetCredentialCancellationException) {
            return false
        }
        if (credential !is CustomCredential ||
            credential.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            error("Unexpected credential type: ${credential.type}")
        }
        val google = GoogleIdTokenCredential.createFrom(credential.data)
        val firebaseCredential = GoogleAuthProvider.getCredential(google.idToken, null)

        val current = auth.currentUser
        val user = if (current != null && current.isAnonymous) {
            try {
                current.linkWithCredential(firebaseCredential).await().user
            } catch (e: FirebaseAuthUserCollisionException) {
                // This Google account already has a WalletSkins account: switch to it. Guest data stays behind.
                Log.i(TAG, "Google account already linked elsewhere; signing in to existing account")
                auth.signInWithCredential(firebaseCredential).await().user
            }
        } else {
            auth.signInWithCredential(firebaseCredential).await().user
        } ?: error("Google sign-in returned no user")

        if (user.displayName.isNullOrBlank() && !google.displayName.isNullOrBlank()) {
            user.updateProfile(UserProfileChangeRequest.Builder().setDisplayName(google.displayName).build()).await()
        }
        // Refresh so the ID token carries the verified email that firestore.rules check for publishing.
        user.getIdToken(true).await()
        _account.value = user.toAccount()
        return true
    }

    /** Signs out and immediately starts a fresh guest session. */
    suspend fun signOut(context: Context): Account {
        auth.signOut()
        runCatching { CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest()) }
            .onFailure { Log.w(TAG, "clearCredentialState failed", it) }
        return ensureSignedIn()
    }

    private fun FirebaseUser.toAccount() = Account(
        uid = uid,
        displayName = displayName,
        email = email,
        isAnonymous = isAnonymous
    )

    private companion object {
        const val TAG = "AuthRepository"
    }
}
