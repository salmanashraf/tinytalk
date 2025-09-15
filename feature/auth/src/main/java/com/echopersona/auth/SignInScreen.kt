package com.echopersona.auth

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.SignInButton
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.CommonStatusCodes
import com.google.firebase.auth.*
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@Composable
fun SignInScreen(
	onLoginSuccess: () -> Unit,
) {
	val context = LocalContext.current
	val prefs = remember { context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE) }
	val isReturning by remember { mutableStateOf(prefs.getBoolean("ever_signed_in", false)) }
	val auth = remember { FirebaseAuth.getInstance() }
	val scope = rememberCoroutineScope()
	var isLoading by remember { mutableStateOf(false) }

	// GoogleSignIn client (MUST use Web client id)
	val signInClient = remember {
		val opts = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
			.requestIdToken(context.getString(R.string.default_web_client_id))
			.requestEmail()
			.build()
		GoogleSignIn.getClient(context, opts)
	}

	val googleLauncher = rememberLauncherForActivityResult(
		ActivityResultContracts.StartActivityForResult()
	) { result ->
		val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
		scope.launch {
			try {
				val account = task.getResult(ApiException::class.java)
				val idToken = account.idToken
				if (idToken.isNullOrBlank()) {
					isLoading = false
					Toast.makeText(context, "Missing ID token. Check your client ID / SHA.", Toast.LENGTH_LONG).show()
					return@launch
				}

				val credential = GoogleAuthProvider.getCredential(idToken, null)
				val wasAnon = auth.currentUser?.isAnonymous == true
				val oldUid = auth.currentUser?.uid

				// ---- Preload guest data (so we can restore after sign-in if UID changes) ----
				var cachedMessages: Any? = null
				var cachedChannels: Any? = null
				if (wasAnon && !oldUid.isNullOrEmpty()) {
					val db = FirebaseDatabase.getInstance().reference
					cachedMessages = db.child("messages").child(oldUid).get().await().value
					cachedChannels = db.child("channels").child(oldUid).get().await().value
				}

				if (wasAnon) {
					// Try to LINK first (keeps same UID, history stays)
					try {
						auth.currentUser!!.linkWithCredential(credential).await()
						// same UID — done
                        finish(context, prefs, onLoginSuccess) { isLoading = false }
                        return@launch
					} catch (ex: Exception) {
						// If collision, fall back to sign-in with Google (new UID), then restore cached guest data
						if (ex is FirebaseAuthUserCollisionException) {
							val signInRes = auth.signInWithCredential(credential).await()
							val newUid = signInRes.user?.uid
							if (!newUid.isNullOrEmpty() && newUid != oldUid) {
								val db = FirebaseDatabase.getInstance().reference
								// Restore cached data under new UID (no deletes in dev)
								@Suppress("UNCHECKED_CAST")
								(cachedMessages as? Map<String, Any?>)?.let {
									db.child("messages").child(newUid).updateChildren(it).await()
								}
								@Suppress("UNCHECKED_CAST")
								(cachedChannels as? Map<String, Any?>)?.let {
									db.child("channels").child(newUid).updateChildren(it).await()
								}
							}
                            finish(context, prefs, onLoginSuccess) { isLoading = false }
                            return@launch
						} else {
							isLoading = false
							Toast.makeText(context, "Login failed: ${ex.message}", Toast.LENGTH_SHORT).show()
							Log.e("SignIn", "Link failed", ex)
							return@launch
						}
					}
				} else {
					// Already non-anon — normal sign-in
                auth.signInWithCredential(credential).await()
                finish(context, prefs, onLoginSuccess) { isLoading = false }
				}
			} catch (e: ApiException) {
				isLoading = false
				val msg = when (e.statusCode) {
					CommonStatusCodes.CANCELED, CommonStatusCodes.ERROR, 12501 -> "Canceled"
					CommonStatusCodes.NETWORK_ERROR, 7 -> "Network error"
					10 /* DEVELOPER_ERROR */ -> "Developer error (check SHA & client ID)"
					12500 /* Sign in failed */ -> "Sign in failed (Play services/config)"
					else -> "Google Sign-In failed (${e.statusCode})"
				}
				Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
				Log.e("SignIn", "ApiException code=${e.statusCode}", e)
			} catch (e: Exception) {
				isLoading = false
				Toast.makeText(context, "Google Sign-In failed: ${e.message}", Toast.LENGTH_SHORT).show()
				Log.e("SignIn", "Unhandled sign-in error", e)
			}
		}
	}

	Column(
		modifier = Modifier
			.fillMaxSize()
			.padding(horizontal = 24.dp)
			.verticalScroll(rememberScrollState()),
	) {
		Spacer(Modifier.height(12.dp))

		Text(
			"EchoPersona",
			style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold)
		)
		Text(
			if (isReturning) "Sign in to sync your chats" else "Create your free account",
			style = MaterialTheme.typography.bodyMedium,
			color = MaterialTheme.colorScheme.onSurfaceVariant
		)

		Spacer(Modifier.height(20.dp))

		if (!isReturning) {
			KeyPoints(
				"Sync chats across devices",
				"Back up settings & personas",
				"Unlock personalized features"
			)
			Spacer(Modifier.height(12.dp))
		}

		Spacer(Modifier.weight(1f, fill = true))

		// Official Google button
		AndroidView(
			modifier = Modifier
				.fillMaxWidth()
				.height(48.dp),
			factory = { ctx ->
				SignInButton(ctx).apply {
					setSize(SignInButton.SIZE_WIDE)
					setColorScheme(SignInButton.COLOR_LIGHT)
					setOnClickListener {
						isLoading = true
						googleLauncher.launch(signInClient.signInIntent)
					}
				}
			}
		)

		TextButton(
			onClick = {
				val user = auth.currentUser
				if (user == null) {
					isLoading = true
                auth.signInAnonymously()
                    .addOnSuccessListener {
                        prefs.edit().putBoolean("ever_signed_in", true).apply()
                        obtainAuthRepository(context).upsertCurrentUser(context)
                        onLoginSuccess()
                    }
                    .addOnFailureListener {
                        Toast.makeText(context, "Guest sign-in failed: ${it.message}", Toast.LENGTH_SHORT).show()
                    }
                    .addOnCompleteListener { isLoading = false }
				} else {
					onLoginSuccess()
				}
			},
			modifier = Modifier.align(Alignment.CenterHorizontally)
		) {
			Text("Continue as guest")
		}

		Divider()
		Row(
			modifier = Modifier
				.fillMaxWidth()
				.padding(vertical = 4.dp),
			horizontalArrangement = Arrangement.SpaceBetween
		) {
			TextButton(onClick = { /* navigate to settings if desired */ }) { Text("About") }
			TextButton(onClick = { AuthUtils.launchSupportEmail(context) }) { Text("Email us") }
		}

		Text(
			"By continuing, you agree to our Terms & Privacy.",
			style = MaterialTheme.typography.bodySmall,
			color = MaterialTheme.colorScheme.onSurfaceVariant,
			modifier = Modifier.padding(bottom = 16.dp)
		)
	}

	if (isLoading) {
		Box(
			Modifier
				.fillMaxSize()
				.background(MaterialTheme.colorScheme.surface.copy(alpha = 0.3f)),
			contentAlignment = Alignment.Center
		) {
			CircularProgressIndicator()
		}
	}
}

private fun finish(
    context: Context,
    prefs: android.content.SharedPreferences,
    onLoginSuccess: () -> Unit,
    onDone: () -> Unit
) {
    prefs.edit().putBoolean("ever_signed_in", true).apply()
    obtainAuthRepository(context).upsertCurrentUser(context)
    onDone()
    onLoginSuccess()
}

@Composable
private fun KeyPoints(vararg items: String) {
	Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
		items.forEach { txt ->
			Row(verticalAlignment = Alignment.CenterVertically) {
				Box(
					modifier = Modifier
						.size(6.dp)
						.background(MaterialTheme.colorScheme.primary, CircleShape)
				)
				Spacer(Modifier.width(8.dp))
				Text(txt, style = MaterialTheme.typography.bodyMedium)
			}
		}
	}
}
