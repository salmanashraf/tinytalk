package com.echopersona.auth

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth

@Composable
fun ProfileScreen(onLogout: () -> Unit) {
	val user = FirebaseAuth.getInstance().currentUser

	Scaffold(
		topBar = {
			TopAppBar(title = { Text("Profile") })
		}
	) { padding ->
		Column(
			modifier = Modifier
				.padding(padding)
				.fillMaxSize()
				.padding(24.dp),
			verticalArrangement = Arrangement.Center,
			horizontalAlignment = Alignment.CenterHorizontally
		) {
			Text("Signed in as:", style = MaterialTheme.typography.bodyLarge)
			Spacer(modifier = Modifier.height(8.dp))
			Text(user?.email ?: "Anonymous", style = MaterialTheme.typography.titleMedium)

			Spacer(modifier = Modifier.height(32.dp))

			Button(onClick = {
				FirebaseAuth.getInstance().signOut()
				onLogout()
			}) {
				Text("Logout")
			}
		}
	}
}