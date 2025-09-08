package com.echopersona.auth

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.net.toUri
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await

object AuthUtils {

	/**
	 * Full sign-out:
	 * - Google One Tap (Identity API)
	 * - Legacy GoogleSignIn client
	 * - FirebaseAuth
	 * Then it signs user back in anonymously so the app remains usable.
	 */

	suspend fun signOutToAnonymous(context: Context, defaultWebClientId: String): Boolean {
		val auth = FirebaseAuth.getInstance()

		// If the user is Google-authenticated, clear both One Tap and legacy clients
		val googleLinked =
			auth.currentUser?.providerData?.any { it.providerId.contains("google") } == true
		if (googleLinked) {
			runCatching { Identity.getSignInClient(context).signOut().await() }
			val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
				.requestIdToken(defaultWebClientId)
				.requestEmail()
				.build()
			val googleClient = GoogleSignIn.getClient(context, gso)
			runCatching { googleClient.signOut().await() }
		}

		// Firebase sign-out, then anonymous sign-in (keeps app usable)
		runCatching { auth.signOut() }
		return runCatching { auth.signInAnonymously().await() }
			.getOrNull()?.user != null
	}

	fun openEmail(context: Context) {
		val intent = Intent(Intent.ACTION_SENDTO).apply {
			data = Uri.parse("mailto:support@echopersona.app")
			putExtra(Intent.EXTRA_SUBJECT, "EchoPersona Android Support")
		}
		context.startActivity(Intent.createChooser(intent, "Email us"))
	}

	fun rateApp(context: Context) {
		val uri = Uri.parse("market://details?id=${context.packageName}")
		val goToMarket = Intent(Intent.ACTION_VIEW, uri).apply {
			addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY or Intent.FLAG_ACTIVITY_NEW_DOCUMENT or Intent.FLAG_ACTIVITY_MULTIPLE_TASK)
		}
		try {
			context.startActivity(goToMarket)
		} catch (_: ActivityNotFoundException) {
			context.startActivity(
				Intent(
					Intent.ACTION_VIEW,
					Uri.parse("https://play.google.com/store/apps/details?id=${context.packageName}")
				)
			)
		}
	}

	fun shareApp(context: Context) {
		val i = Intent(Intent.ACTION_SEND).apply {
			type = "text/plain"
			putExtra(
				Intent.EXTRA_TEXT,
				"Check out EchoPersona: https://play.google.com/store/apps/details?id=${context.packageName}"
			)
		}
		context.startActivity(Intent.createChooser(i, "Share via"))
	}

	fun appVersion(context: Context): String = try {
		val pInfo = context.packageManager.getPackageInfo(context.packageName, 0)
		pInfo.versionName ?: "—"
	} catch (_: Exception) {
		"—"
	}

	fun launchSupportEmail(context: Context, to: String = "support@echopersona.app") {
		val intent = Intent(Intent.ACTION_SENDTO).apply {
			data = "mailto:$to".toUri()
			putExtra(Intent.EXTRA_SUBJECT, "EchoPersona Android Support")
		}
		context.startActivity(Intent.createChooser(intent, "Email us"))
	}
}