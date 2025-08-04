package com.echopersona.chat.ui

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth

@Composable
fun SplashScreen(
	onNavigateNext: () -> Unit
) {
	val context = LocalContext.current
	val auth = FirebaseAuth.getInstance()

	// Run side-effect to trigger sign-in
	LaunchedEffect(Unit) {
		if (auth.currentUser == null) {
			auth.signInAnonymously()
				.addOnSuccessListener {
					onNavigateNext()
				}
				.addOnFailureListener {
					Toast.makeText(context, "Failed to authenticate", Toast.LENGTH_SHORT).show()
				}
		} else {
			onNavigateNext()
		}
	}

	// UI
	Box(
		modifier = Modifier
			.fillMaxSize()
			.background(MaterialTheme.colorScheme.background),
		contentAlignment = Alignment.Center
	) {
		Column(horizontalAlignment = Alignment.CenterHorizontally) {
			CircularProgressIndicator()
			Spacer(modifier = Modifier.height(12.dp))
			Text("Loading EchoPersona...", style = MaterialTheme.typography.bodyLarge)
		}
	}
}
