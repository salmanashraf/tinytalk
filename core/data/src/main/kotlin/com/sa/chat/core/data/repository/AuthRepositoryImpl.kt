package com.sa.chat.core.data.repository

import android.content.Context
import android.os.Build
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ServerValue
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor() : AuthRepository {

    override fun upsertCurrentUser(context: Context) {
        val user = FirebaseAuth.getInstance().currentUser ?: return
        val uid = user.uid
        val provider = when {
            user.isAnonymous -> "anonymous"
            else -> user.providerData.lastOrNull()?.providerId ?: "firebase"
        }

        val appVersion = try {
            val pInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            pInfo.versionName ?: ""
        } catch (_: Exception) { "" }

        val locale = runCatching { Locale.getDefault().toLanguageTag() }.getOrDefault("")
        val model = Build.MODEL ?: ""
        val manufacturer = Build.MANUFACTURER ?: ""
        val os = Build.VERSION.RELEASE ?: ""

        val ref = FirebaseDatabase.getInstance().reference.child("users").child(uid)
        val data = hashMapOf<String, Any?>(
            "email" to (user.email ?: ""),
            "name" to (user.displayName ?: ""),
            "photoUrl" to (user.photoUrl?.toString() ?: ""),
            "provider" to provider,
            "lastSeen" to ServerValue.TIMESTAMP,
            "locale" to locale,
            "appVersion" to appVersion,
            "deviceModel" to model,
            "deviceManufacturer" to manufacturer,
            "osVersion" to os
        )
        ref.updateChildren(data)
        ref.child("createdAt").get().addOnSuccessListener { snap ->
            if (!snap.exists()) ref.child("createdAt").setValue(ServerValue.TIMESTAMP)
        }
    }
}

