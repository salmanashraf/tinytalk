package com.tinytalk.world.persona.data

import android.net.Uri
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.storage.storage
import kotlinx.coroutines.tasks.await

suspend fun getImageUrl(path: String): String? {
	return try {
		val ref = Firebase.storage.reference.child(path) // no encode!
		ref.downloadUrl.await().toString()
	} catch (e: Exception) {
		Log.d("TinyTalk", "Error getting image URL: ${e.message}")
		null
	}
}
