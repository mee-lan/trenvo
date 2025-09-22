package com.example.fitness.data

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import com.google.android.gms.auth.api.identity.BeginSignInRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.auth.api.identity.SignInClient
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider

const val REQ_ONE_TAP = 1001

class Auth(private val context: Context) {

    private val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance()
    private val oneTapClient: SignInClient = Identity.getSignInClient(context)


    private val signInRequest: BeginSignInRequest = BeginSignInRequest.builder()
        .setGoogleIdTokenRequestOptions(
            BeginSignInRequest.GoogleIdTokenRequestOptions.builder()
                .setSupported(true)
                .setServerClientId(context.getString(com.example.fitness.R.string.default_web_client_id))
                .setFilterByAuthorizedAccounts(false)
                .build()
        )
        .build()

    /**
     * Launch Google One Tap Sign-In
     */
    fun startGoogleSignIn(
        activity: Activity,
        launcher: ActivityResultLauncher<IntentSenderRequest>,
        onFailure: (Exception) -> Unit
    ) {
        oneTapClient.beginSignIn(signInRequest)
            .addOnSuccessListener { result ->
                val intentSenderRequest = IntentSenderRequest.Builder(result.pendingIntent).build()
                launcher.launch(intentSenderRequest)
            }
            .addOnFailureListener { e ->
                Log.e("Auth", "One Tap Sign-In failed: ${e.localizedMessage}")
                onFailure(e)
            }
    }

    /**
     * Handle the result returned from One Tap
     */
    fun handleSignInResult(
        data: Intent?,
        onSuccess: (userId: String?) -> Unit,
        onError: (Exception) -> Unit
    ) {

        try {
            val credential = oneTapClient.getSignInCredentialFromIntent(data)
            val idToken = credential.googleIdToken
//            Log.d("ID_TOKEN", "handleSignInResult ${idToken}: ")

            if (idToken != null) {
                val firebaseCredential = GoogleAuthProvider.getCredential(idToken, null)

                firebaseAuth.signInWithCredential(firebaseCredential)
                    .addOnSuccessListener {

                        onSuccess(firebaseAuth.currentUser?.uid)
                    }
                    .addOnFailureListener { e -> onError(e) }
            } else {
                onError(Exception("No ID token found"))
            }
        } catch (e: Exception) {
            onError(e)
        }
    }

    fun signOut(onComplete: () -> Unit = {}) {
        firebaseAuth.signOut()
        oneTapClient.signOut().addOnCompleteListener { onComplete() }
    }
}
