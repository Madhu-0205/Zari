package com.example.data.repository

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.R
import com.example.core.generateAuthNoncePair
import com.example.core.safeUserErrorMessage
import com.example.core.validateGoogleIdTokenClaims
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

private const val AUTH_TAG = "Auth"

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

suspend fun validateRestoredSession(credentialManager: CredentialManager): Boolean {
    val user = Firebase.auth.currentUser ?: return false
    if (user.uid.isBlank() || user.isAnonymous) {
        clearInvalidSession(credentialManager)
        return false
    }
    return try {
        user.getIdToken(true).await()
        user.reload().await()
        val refreshed = Firebase.auth.currentUser
        refreshed != null && refreshed.uid.isNotBlank() && !refreshed.isAnonymous
    } catch (e: CancellationException) {
        throw e
    } catch (e: FirebaseAuthInvalidUserException) {
        Log.w(AUTH_TAG, "Restored session user is no longer valid (${e.errorCode}); signing out.")
        clearInvalidSession(credentialManager)
        false
    } catch (e: FirebaseAuthInvalidCredentialsException) {
        Log.w(AUTH_TAG, "Restored session credentials are invalid/revoked (${e.errorCode}); signing out.")
        clearInvalidSession(credentialManager)
        false
    } catch (_: FirebaseNetworkException) {
        // Offline launch: preserve cached Firebase session while offline
        true
    } catch (e: Exception) {
        val msg = e.message.orEmpty()
        if (msg.contains("USER_DISABLED", true) ||
            msg.contains("TOKEN_EXPIRED", true) ||
            msg.contains("INVALID_REFRESH_TOKEN", true) ||
            msg.contains("USER_NOT_FOUND", true)
        ) {
            Log.w(AUTH_TAG, "Restored session invalidated by auth backend; clearing session.")
            clearInvalidSession(credentialManager)
            false
        } else {
            // Preserve session on transient connectivity issues
            true
        }
    }
}

private suspend fun clearInvalidSession(credentialManager: CredentialManager) {
    withContext(NonCancellable) {
        try {
            credentialManager.clearCredentialState(ClearCredentialStateRequest())
        } catch (e: Exception) {
            Log.w(AUTH_TAG, "Failed to clear stale credential state: ${e.message}")
        } finally {
            Firebase.auth.signOut()
        }
    }
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope
) {
    val activity = context.findActivity()
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        null
    }

    scope.launch {
        if (Firebase.auth.currentUser != null) {
            if (validateRestoredSession(credentialManager)) {
                onAuthSuccess()
                return@launch
            }
        }
        if (activity == null || clientId.isNullOrBlank()) {
            onUnauthenticated()
            return@launch
        }
        val (_, hashedNonce) = generateAuthNoncePair()
        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(true)
            .setServerClientId(clientId)
            .setAutoSelectEnabled(true)
            .setNonce(hashedNonce)
            .build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                val check = validateGoogleIdTokenClaims(
                    idToken = token,
                    expectedAudience = clientId,
                    expectedHashedNonce = hashedNonce
                )
                if (!check.isValid) {
                    Log.w(AUTH_TAG, "Rejected Google ID token during auto sign-in: ${check.failureReason}")
                    onUnauthenticated()
                    return@launch
                }
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                val signedIn = Firebase.auth.currentUser
                if (signedIn != null && !signedIn.isAnonymous) {
                    onAuthSuccess()
                } else {
                    onUnauthenticated()
                }
            } else {
                onUnauthenticated()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            onUnauthenticated()
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
) {
    val activity = context.findActivity() ?: run {
        onAuthError("Unable to launch Google Sign-In without an Activity context.")
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onAuthError("Google Sign-In configuration missing: default_web_client_id not found.")
        return
    }
    val (_, hashedNonce) = generateAuthNoncePair()
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId)
        .setNonce(hashedNonce)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()

    scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                val check = validateGoogleIdTokenClaims(
                    idToken = token,
                    expectedAudience = clientId,
                    expectedHashedNonce = hashedNonce
                )
                if (!check.isValid) {
                    Log.w(AUTH_TAG, "Rejected Google ID token on sign-in: ${check.failureReason}")
                    onAuthError(check.failureReason ?: "Invalid Google Sign-In token.")
                    return@launch
                }
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                val signedIn = Firebase.auth.currentUser
                if (signedIn != null && !signedIn.isAnonymous) {
                    onAuthSuccess()
                } else {
                    clearInvalidSession(credentialManager)
                    onAuthError("Sign-in succeeded without a verified Google account session.")
                }
            } else {
                onAuthError("Unexpected credential type returned.")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w(AUTH_TAG, "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            onAuthCancelled()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(AUTH_TAG, "Google Sign-In failed", e)
            onAuthError(safeUserErrorMessage(e, "Google Sign-In failed. Please try again."))
        }
    }
}

fun signOut(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w(AUTH_TAG, "Failed to clear credential state: ${e.message}")
            } finally {
                Firebase.auth.signOut()
                onSignOutComplete()
            }
        }
    }
}
