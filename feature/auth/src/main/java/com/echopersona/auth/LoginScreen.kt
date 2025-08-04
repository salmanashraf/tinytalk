package com.echopersona.auth

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.database.FirebaseDatabase

@Composable
fun LoginScreen(
	onLoginSuccess: () -> Unit,
	modifier: Modifier = Modifier
) {
	val context = LocalContext.current
	val auth = remember { FirebaseAuth.getInstance() }

	val launcher = rememberLauncherForActivityResult(
		contract = ActivityResultContracts.StartActivityForResult()
	) { result ->
		val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
		try {
			val account = task.getResult(ApiException::class.java)
			val credential = GoogleAuthProvider.getCredential(account.idToken, null)

			val handleSuccess: () -> Unit = {
				val user = auth.currentUser
				if (user != null) {
					val userInfo = mapOf(
						"uid" to user.uid,
						"name" to user.displayName,
						"email" to user.email,
						"photoUrl" to user.photoUrl?.toString(),
						"createdAt" to System.currentTimeMillis()
					)
					FirebaseDatabase.getInstance()
						.getReference("users")
						.child(user.uid)
						.setValue(userInfo)

					onLoginSuccess()
				}
			}

			val current = FirebaseAuth.getInstance().currentUser
			if (current?.isAnonymous == true) {
				current.linkWithCredential(credential)
					.addOnCompleteListener { task ->
						if (task.isSuccessful) {
							handleSuccess()
						} else {
							auth.signInWithCredential(credential)
								.addOnSuccessListener { handleSuccess() }
								.addOnFailureListener {
									Toast.makeText(context, "Login failed: ${it.message}", Toast.LENGTH_SHORT).show()
								}
						}
					}
			} else {
				auth.signInWithCredential(credential)
					.addOnSuccessListener { handleSuccess() }
					.addOnFailureListener {
						Toast.makeText(context, "Login failed: ${it.message}", Toast.LENGTH_SHORT).show()
					}
			}
		} catch (e: Exception) {
			Toast.makeText(context, "Google Sign-In failed: ${e.message}", Toast.LENGTH_SHORT).show()
		}
	}

	val signInClient = remember {
		val options = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
			.requestIdToken(context.getString(R.string.default_web_client_id)) // from strings.xml
			.requestEmail()
			.build()

		GoogleSignIn.getClient(context, options)
	}

	Column(
		modifier = modifier
			.fillMaxSize()
			.padding(24.dp),
		verticalArrangement = Arrangement.Center,
		horizontalAlignment = Alignment.CenterHorizontally
	) {
		Text(
			text = "Welcome to EchoPersona",
			style = MaterialTheme.typography.headlineSmall
		)
		Spacer(modifier = Modifier.height(16.dp))
		Text(
			text = "Sign in to continue chatting with your favorite AI personas.",
			style = MaterialTheme.typography.bodyMedium
		)
		Spacer(modifier = Modifier.height(32.dp))
		Button(
			onClick = {
				val signInIntent = signInClient.signInIntent
				launcher.launch(signInIntent)
			},
			shape = MaterialTheme.shapes.large,
			colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
		) {
			Icon(Icons.Default.AccountCircle, contentDescription = null)
			Spacer(modifier = Modifier.width(8.dp))
			Text("Sign in with Google")
		}
	}
}
