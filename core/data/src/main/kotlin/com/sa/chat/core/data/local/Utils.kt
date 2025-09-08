package com.sa.chat.core.data.local

import com.google.firebase.auth.FirebaseAuth

fun getCurrentUserId(): String {
	val user = FirebaseAuth.getInstance().currentUser
	return user?.uid ?: error("User not authenticated. Please call signInAnonymously() first.")
}

