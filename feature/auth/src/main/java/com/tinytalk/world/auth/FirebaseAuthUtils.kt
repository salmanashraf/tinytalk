package com.tinytalk.world.auth

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.google.android.gms.auth.api.identity.BeginSignInRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.auth.api.identity.SignInClient
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider

@Composable
fun rememberFirebaseAuthLauncher(
	onAuthComplete: () -> Unit,
	onAuthError: (Exception?) -> Unit
): FirebaseAuthLauncher {
	val context = LocalContext.current
	val oneTapClient = remember { Identity.getSignInClient(context) }
	val auth = FirebaseAuth.getInstance()

	val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
		try {
			val credential = oneTapClient.getSignInCredentialFromIntent(result.data)
			val idToken = credential.googleIdToken
			if (idToken != null) {
				val firebaseCredential = GoogleAuthProvider.getCredential(idToken, null)
				auth.signInWithCredential(firebaseCredential)
					.addOnCompleteListener { signInTask ->
						if (signInTask.isSuccessful) {
							onAuthComplete()
						} else {
							onAuthError(signInTask.exception)
						}
					}
			} else {
				onAuthError(Exception("No ID token found"))
			}
		} catch (e: Exception) {
			onAuthError(e)
		}
	}

	return remember {
		FirebaseAuthLauncher(oneTapClient, context as Activity, launcher)
	}
}

class FirebaseAuthLauncher(
	private val oneTapClient: SignInClient,
	private val activity: Activity,
	private val launcher: ActivityResultLauncher<IntentSenderRequest>
) {
	fun launch() {
		val signInRequest = BeginSignInRequest.builder()
			.setGoogleIdTokenRequestOptions(
				BeginSignInRequest.GoogleIdTokenRequestOptions.builder()
					.setSupported(true)
					.setServerClientId("YOUR_WEB_CLIENT_ID_HERE")
					.setFilterByAuthorizedAccounts(false)
					.build()
			)
			.build()

		oneTapClient.beginSignIn(signInRequest)
			.addOnSuccessListener { result ->
				val intentSenderRequest = IntentSenderRequest.Builder(result.pendingIntent.intentSender).build()
				launcher.launch(intentSenderRequest)
			}
			.addOnFailureListener { e ->
				e.printStackTrace()
			}
	}
}
