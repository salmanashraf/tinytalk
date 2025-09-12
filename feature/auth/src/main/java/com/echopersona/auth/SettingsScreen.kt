package com.echopersona.auth

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.echopersona.auth.AuthUtils.appVersion
import com.echopersona.auth.AuthUtils.openEmail
import com.echopersona.auth.AuthUtils.rateApp
import com.echopersona.auth.AuthUtils.shareApp
import com.echopersona.auth.AuthUtils.signOutToAnonymous
import com.google.firebase.auth.FirebaseAuth
import com.sa.network.chat.core.navigation.AppComposeNavigator
import kotlinx.coroutines.launch
import com.sa.chat.core.data.billing.SubscriptionManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.collectAsState

@Composable
fun SettingsScreen(
    navigator: AppComposeNavigator<String>
) {
	val context = LocalContext.current
	val scope = rememberCoroutineScope()
	var isLoggingOut by remember { mutableStateOf(false) }

	// --- Auth state (real user vs anonymous) ---
    val auth = remember { FirebaseAuth.getInstance() }
    var isLoggedIn by remember { mutableStateOf(auth.currentUser?.isAnonymous == false) }
	DisposableEffect(Unit) {
		val listener = FirebaseAuth.AuthStateListener { fb ->
			isLoggedIn = fb.currentUser?.isAnonymous == false
		}
		auth.addAuthStateListener(listener)
		onDispose { auth.removeAuthStateListener(listener) }
	}

	// Optional: use CompositionLocal to navigate without a callback
    val nav = /* LocalAppNavController.current */ null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        // --- Premium ---
        SectionHeader("Premium")
        val ctx = LocalContext.current
        val isSubscribed by SubscriptionManager.isSubscribed.collectAsState(initial = SubscriptionManager.isSubscribedNow(ctx))
        if (isSubscribed) {
            ListItem(
                leadingContent = { Icon(Icons.Default.CheckCircle, contentDescription = null) },
                headlineContent = { Text("Premium active") },
                supportingContent = { Text("Thanks for supporting the app!") }
            )
            Divider()
        } else {
            Text("Upgrade to remove ads and limits.")
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Button(onClick = {
                    (ctx as? android.app.Activity)?.let { act ->
                        SubscriptionManager.launchSubscriptionPurchase(act, com.sa.chat.core.data.BuildConfig.SUB_MONTHLY_ID)
                    }
                }) { Text("Monthly") }

                Button(onClick = {
                    (ctx as? android.app.Activity)?.let { act ->
                        SubscriptionManager.launchSubscriptionPurchase(act, com.sa.chat.core.data.BuildConfig.SUB_6MONTH_ID)
                    }
                }) { Text("6 Months") }

                Button(onClick = {
                    (ctx as? android.app.Activity)?.let { act ->
                        SubscriptionManager.launchSubscriptionPurchase(act, com.sa.chat.core.data.BuildConfig.SUB_YEARLY_ID)
                    }
                }) { Text("Yearly") }
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = { 
                // Triggers query + updates flow/persisted state
                scope.launch {
                    SubscriptionManager.queryActiveSubscriptions(ctx)
                }
            }) { Text("Restore purchases") }
            Divider()
        }

        // --- App info (About) ---
        SectionHeader("General")
        ListItem(
			leadingContent = { Icon(Icons.Default.Info, contentDescription = null) },
			headlineContent = { Text("About this app") },
			supportingContent = { Text(appVersion(context)) },
		)
		Divider()

		// --- Support ---
		Spacer(Modifier.height(12.dp))
		SectionHeader("Support")
		SettingsRow(
			icon = { Icon(Icons.Default.Email, contentDescription = null) },
			title = "Email us",
			onClick = { openEmail(context) }
		)
		SettingsRow(
			icon = { Icon(Icons.Default.Star, contentDescription = null) },
			title = "Rate this app",
			onClick = { rateApp(context) }
		)
		SettingsRow(
			icon = { Icon(Icons.Default.Share, contentDescription = null) },
			title = "Share app",
			onClick = { shareApp(context) }
		)

		// --- Legal ---
		Spacer(Modifier.height(12.dp))
		SectionHeader("Legal")
		SettingsRow(
			icon = { Icon(Icons.Default.CheckCircle, contentDescription = null) },
			title = "Terms & Conditions",
			onClick = {navigator.navigate("terms")}
		)

		// --- Account ---
		Spacer(Modifier.height(24.dp))
		SectionHeader("Account")

		// Centered primary action
		Row(
			modifier = Modifier.fillMaxWidth(),
			horizontalArrangement = Arrangement.Center
		) {
			val label = if (isLoggedIn) "Logout" else "Sign in"

			Button(
				onClick = {
					if (isLoggedIn) {
						if (!isLoggingOut) {
							isLoggingOut = true
							scope.launch {
								// Your existing helper clears Google + Firebase, then anonymous
								val ok = signOutToAnonymous(
									context = context,
									defaultWebClientId = context.getString(R.string.default_web_client_id)
								)
								isLoggingOut = false
								navigator.navigate("login")
							}
						}
					} else {
						navigator.navigate("login")
					}
				},
				enabled = !isLoggingOut,
				colors = if (isLoggedIn)
					ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
				else
					ButtonDefaults.buttonColors() // primary
			) {
				if (isLoggedIn) {
					Icon(Icons.Default.ExitToApp, contentDescription = null)
					Spacer(Modifier.width(8.dp))
				}
				Text(if (isLoggingOut) "Please wait…" else label)
			}
		}
	}
}

@Composable
private fun SectionHeader(text: String) {
	Text(
		text = text,
		style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
		modifier = Modifier.padding(vertical = 6.dp)
	)
}

@Composable
private fun SettingsRow(
	icon: @Composable () -> Unit,
	title: String,
	subtitle: String? = null,
	onClick: () -> Unit
) {
	ListItem(
		leadingContent = icon,
		headlineContent = { Text(title) },
		supportingContent = { subtitle?.let { Text(it) } },
		modifier = Modifier
			.fillMaxWidth()
			.clickable(onClick = onClick)
	)
	Divider()
}
