package com.example.moneyleakai.data.auth

import android.app.Activity
import android.content.Context
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.tasks.await

data class GoogleAccountProfile(
    val name: String,
    val email: String
)

@Singleton
class GoogleAuthService @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    private val firebaseAuth: FirebaseAuth
        get() = FirebaseAuth.getInstance()

    suspend fun signIn(activity: Activity): GoogleAccountProfile {
        val webClientId = resolveWebClientId()
        if (webClientId.isBlank()) {
            throw GoogleSignInConfigException(
                "Google Sign-In needs google-services.json with a web client ID."
            )
        }

        val idToken = requestGoogleIdToken(
            activity = activity,
            webClientId = webClientId,
            filterByAuthorizedAccounts = true
        ) ?: requestGoogleIdToken(
            activity = activity,
            webClientId = webClientId,
            filterByAuthorizedAccounts = false
        )

        val credential = GoogleAuthProvider.getCredential(idToken, null)
        val result = firebaseAuth.signInWithCredential(credential).await()
        val user = result.user ?: throw GoogleSignInException("Google sign-in did not return a user.")

        return GoogleAccountProfile(
            name = user.displayName.orEmpty().ifBlank { user.email.orEmpty().substringBefore("@") },
            email = user.email.orEmpty()
        )
    }

    suspend fun signOut() {
        runCatching {
            firebaseAuth.signOut()
        }
        runCatching {
            CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
        }
    }

    private suspend fun requestGoogleIdToken(
        activity: Activity,
        webClientId: String,
        filterByAuthorizedAccounts: Boolean
    ): String? {
        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(filterByAuthorizedAccounts)
            .setServerClientId(webClientId)
            .setAutoSelectEnabled(filterByAuthorizedAccounts)
            .build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        val credential = try {
            CredentialManager.create(context).getCredential(
                context = activity,
                request = request
            ).credential
        } catch (error: GetCredentialCancellationException) {
            throw GoogleSignInException("Google sign-in was cancelled.")
        } catch (error: GetCredentialException) {
            if (filterByAuthorizedAccounts) {
                return null
            }
            throw GoogleSignInException(error.message ?: "Unable to open Google sign-in.")
        }

        val googleCredential = GoogleIdTokenCredential.createFrom(credential.data)
        return googleCredential.idToken
    }

    private fun resolveWebClientId(): String {
        val resourceId = context.resources.getIdentifier(
            "default_web_client_id",
            "string",
            context.packageName
        )
        return if (resourceId == 0) "" else context.getString(resourceId)
    }
}

class GoogleSignInConfigException(message: String) : Exception(message)

class GoogleSignInException(message: String) : Exception(message)
