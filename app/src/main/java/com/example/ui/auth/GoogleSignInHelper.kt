package com.example.ui.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.MutableContextWrapper
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import java.security.MessageDigest
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.GetCredentialProviderConfigurationException
import androidx.credentials.exceptions.GetCredentialUnsupportedException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

private fun resolveWebClientId(context: Context): String? {
    return runCatching { context.getString(R.string.default_web_client_id) }
        .getOrNull()
        ?.takeIf { it.isNotBlank() }
}

@Suppress("DEPRECATION")
private fun getAppSigningSha1(context: Context): String? = runCatching {
    val pkg = context.packageName
    val pm = context.packageManager
    val sigBytes = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        val info = pm.getPackageInfo(pkg, PackageManager.GET_SIGNING_CERTIFICATES)
        info.signingInfo?.apkContentsSigners?.firstOrNull()?.toByteArray()
    } else {
        val info = pm.getPackageInfo(pkg, PackageManager.GET_SIGNATURES)
        info.signatures?.firstOrNull()?.toByteArray()
    } ?: return null
    val digest = MessageDigest.getInstance("SHA-1").digest(sigBytes)
    digest.joinToString(":") { "%02X".format(it) }
}.getOrNull()

private const val REGISTERED_DEBUG_SHA1 = "9A:F6:2C:C1:68:05:E7:4E:E4:FE:73:1C:59:7D:E0:61:D9:08:52:A4"

private fun buildSha1MismatchNoticeIfApplicable(context: Context): String? {
    val sha1 = getAppSigningSha1(context) ?: return null
    return if (!sha1.equals(REGISTERED_DEBUG_SHA1, ignoreCase = true)) {
        "এই APK-এর SHA-1 কী Firebase-এ যোগ করা নেই, তাই Google লগইন সম্পন্ন হচ্ছে না।\nApp SHA-1: $sha1\nসমাধান: Firebase Console (falco-c3260)-এ এই SHA-1 যোগ করুন অথবা Debug APK বিল্ড করুন।"
    } else {
        null
    }
}

private fun isExplicitUserCancellation(message: String?): Boolean {
    val clean = message?.trim().orEmpty()
    if (clean.isEmpty()) return true
    val lower = clean.lowercase()
    return lower.contains("activity is cancelled by the user") ||
        lower == "user canceled" ||
        lower == "user cancelled" ||
        lower.contains("canceled by user") ||
        lower.contains("cancelled by user")
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope
) {
    if (Firebase.auth.currentUser != null) {
        onAuthSuccess()
        return
    }
    val activity = context.findActivity() ?: run {
        onUnauthenticated()
        return
    }
    val clientId = resolveWebClientId(context) ?: run {
        onUnauthenticated()
        return
    }
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()

    val mutableActivityContext = MutableContextWrapper(activity)
    scope.launch {
        try {
            withTimeout(10_000L) {
                val cred = credentialManager.getCredential(mutableActivityContext, request).credential
                if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                    Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                    onAuthSuccess()
                } else {
                    onUnauthenticated()
                }
            }
        } catch (_: TimeoutCancellationException) {
            onUnauthenticated()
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
    onAuthSuccess: (FirebaseUser?) -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
): Job? {
    val activity = context.findActivity() ?: run {
        onAuthError("Unable to launch Google Sign-In without an Activity context")
        return null
    }
    val clientId = resolveWebClientId(context) ?: run {
        onAuthError("Google Sign-In configuration missing: add app/google-services.json and rebuild.")
        return null
    }

    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val primaryRequest = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()

    val mutableActivityContext = MutableContextWrapper(activity)
    return scope.launch {
        try {
            val cred = try {
                withTimeout(90_000L) {
                    credentialManager.getCredential(mutableActivityContext, primaryRequest).credential
                }
            } catch (timeoutErr: TimeoutCancellationException) {
                throw IllegalStateException(
                    "Google account picker timed out. Make sure a Google account & Play Services are active on this device, then try again.",
                    timeoutErr
                )
            } catch (primaryErr: Exception) {
                if (primaryErr is NoCredentialException ||
                    primaryErr is GetCredentialUnsupportedException ||
                    primaryErr is GetCredentialProviderConfigurationException
                ) {
                    Log.w("Auth", "Primary Google Sign-In option failed (${primaryErr.javaClass.simpleName}), retrying with GetGoogleIdOption", primaryErr)
                    val fallbackOption = GetGoogleIdOption.Builder()
                        .setFilterByAuthorizedAccounts(false)
                        .setServerClientId(clientId)
                        .setAutoSelectEnabled(false)
                        .build()
                    val fallbackRequest = GetCredentialRequest.Builder()
                        .addCredentialOption(fallbackOption)
                        .build()
                    try {
                        withTimeout(90_000L) {
                            credentialManager.getCredential(mutableActivityContext, fallbackRequest).credential
                        }
                    } catch (timeoutErr: TimeoutCancellationException) {
                        throw IllegalStateException(
                            "Google account picker timed out. Make sure a Google account & Play Services are active on this device, then try again.",
                            timeoutErr
                        )
                    }
                } else {
                    throw primaryErr
                }
            }

            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                val authResult = try {
                    withTimeout(30_000L) {
                        Firebase.auth
                            .signInWithCredential(GoogleAuthProvider.getCredential(token, null))
                            .await()
                    }
                } catch (timeoutErr: TimeoutCancellationException) {
                    throw IllegalStateException(
                        "Firebase authentication timed out. Check your internet connection and try again.",
                        timeoutErr
                    )
                }
                onAuthSuccess(authResult.user)
            } else {
                onAuthError("Unexpected Google credential type")
            }
        } catch (e: TimeoutCancellationException) {
            Log.e("Auth", "Google Sign-In timed out", e)
            onAuthError("Google Sign-In timed out. Check your internet connection & Google Play Services, then try again.")
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            val shaMismatch = buildSha1MismatchNoticeIfApplicable(context)
            val msg = e.errorMessage?.toString()?.takeIf { it.isNotBlank() } ?: e.message.orEmpty()
            if (shaMismatch != null) {
                onAuthError(shaMismatch)
            } else if (isExplicitUserCancellation(msg)) {
                onAuthCancelled()
            } else {
                val sha1 = getAppSigningSha1(context)
                val shaHint = if (!sha1.isNullOrBlank()) "\nApp SHA-1: $sha1" else ""
                onAuthError("Google Sign-In rejected: $msg$shaHint")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: NoCredentialException) {
            Log.e("Auth", "No Google credentials available", e)
            val shaMismatch = buildSha1MismatchNoticeIfApplicable(context)
            if (shaMismatch != null) {
                onAuthError(shaMismatch)
            } else {
                val sha1 = getAppSigningSha1(context)
                val shaHint = if (!sha1.isNullOrBlank()) "\nApp SHA-1: $sha1" else ""
                onAuthError("Google credential not available or SHA-1 mismatch in Firebase.$shaHint")
            }
        } catch (e: GetCredentialException) {
            Log.e("Auth", "Credential Manager error: ${e.type} - ${e.message}", e)
            val shaMismatch = buildSha1MismatchNoticeIfApplicable(context)
            if (shaMismatch != null) {
                onAuthError(shaMismatch)
            } else {
                val detail = e.errorMessage?.toString()?.takeIf { it.isNotBlank() }
                    ?: e.localizedMessage
                    ?: "Google Sign-In failed."
                val sha1 = getAppSigningSha1(context)
                val shaHint = if (!sha1.isNullOrBlank()) "\nApp SHA-1: $sha1" else ""
                onAuthError("$detail$shaHint")
            }
        } catch (e: Exception) {
            Log.e("Auth", "Google Sign-In failed", e)
            onAuthError(e.localizedMessage ?: "Google Sign-In failed. Please try again.")
        }
    }
}

fun signOutFromGoogle(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w("Auth", "Failed to clear credential state: ${e.message}")
            } finally {
                Firebase.auth.signOut()
                onSignOutComplete()
            }
        }
    }
}
