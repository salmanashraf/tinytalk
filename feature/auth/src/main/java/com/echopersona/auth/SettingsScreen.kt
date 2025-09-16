package com.echopersona.auth

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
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
import com.sa.chat.core.data.billing.SubscriptionManager
import com.sa.network.chat.core.navigation.AppComposeNavigator
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.math.RoundingMode

@Composable
fun SettingsScreen(
    navigator: AppComposeNavigator<String>
) {
	val context = LocalContext.current
	val scope = rememberCoroutineScope()
	var isLoggingOut by remember { mutableStateOf(false) }
    var showPremiumDialog by remember { mutableStateOf(false) }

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
            .verticalScroll(rememberScrollState())
    ) {
//        // --- Premium ---
//        SectionHeader("Premium", large = true)
        val ctx = LocalContext.current
//        val isSubscribed by SubscriptionManager.isSubscribed.collectAsState(initial = SubscriptionManager.isSubscribedNow(ctx))
//        if (isSubscribed) {
//            ListItem(
//                leadingContent = { Icon(Icons.Default.CheckCircle, contentDescription = null) },
//                headlineContent = { Text("Premium active") },
//                supportingContent = { Text("Thanks for supporting the app!") }
//            )
//            Divider()
//        } else {
//            Text(
//                "Upgrade to remove ads and limits.\nCancel anytime.",
//                style = MaterialTheme.typography.titleMedium
//            )
//            Spacer(Modifier.height(12.dp))
//            SettingsCard {
//                Column(modifier = Modifier.padding(vertical = 12.dp)) {
//                    Button(
//                        onClick = { showPremiumDialog = true },
//                        modifier = Modifier
//                            .fillMaxWidth()
//                            .height(56.dp),
//                        shape = RoundedCornerShape(28.dp)
//                    ) {
//                        Icon(Icons.Default.Star, contentDescription = null)
//                        Spacer(Modifier.width(8.dp))
//                        Text("Get Premium")
//                    }
//                    Spacer(Modifier.height(8.dp))
//                    Text(
//                        "Unlimited messages",
//                        style = MaterialTheme.typography.bodyMedium,
//                        color = MaterialTheme.colorScheme.onSurfaceVariant,
//                        modifier = Modifier.align(Alignment.CenterHorizontally)
//                    )
//                    Spacer(Modifier.height(12.dp))
//                    Divider()
//                    SimpleRow(
//                        icon = { Icon(Icons.Default.Refresh, contentDescription = null) },
//                        title = "Restore purchases",
//                        onClick = {
//                            scope.launch {
//                                SubscriptionManager.queryActiveSubscriptions(ctx)
//                            }
//                        }
//                    )
//                }
//            }
//            Divider()
//        }

        @OptIn(ExperimentalMaterial3Api::class)
        if (showPremiumDialog) {
            val baseMonthly = remember { BigDecimal("4.49") }
            val sixMonthSubtotal = remember { baseMonthly.multiply(BigDecimal(6)) }
            val yearlySubtotal = remember { baseMonthly.multiply(BigDecimal(12)) }
            // Discounts: 10% for 6 months, 20% for yearly
            val sixMonthDiscount = remember { BigDecimal("0.10") }
            val yearlyDiscount = remember { BigDecimal("0.20") }
            val sixMonthTotal = remember {
                sixMonthSubtotal.multiply(BigDecimal.ONE.subtract(sixMonthDiscount))
                    .setScale(2, RoundingMode.HALF_UP)
            }
            val yearlyTotal = remember {
                yearlySubtotal.multiply(BigDecimal.ONE.subtract(yearlyDiscount))
                    .setScale(2, RoundingMode.HALF_UP)
            }

            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = { showPremiumDialog = false },
                sheetState = sheetState
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Choose your plan", style = MaterialTheme.typography.titleLarge)
                    Text("Cancel anytime. Prices in USD.", style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(4.dp))

                    // Monthly
                    ListItem(
                        headlineContent = { Text("Monthly") },
                        supportingContent = { Text("$${baseMonthly.setScale(2, RoundingMode.HALF_UP)} / month") },
                        trailingContent = {
                            FilledTonalButton(onClick = {
                                (ctx as? android.app.Activity)?.let { act ->
                                    SubscriptionManager.launchSubscriptionPurchase(act, com.sa.chat.core.data.BuildConfig.SUB_MONTHLY_ID)
                                    showPremiumDialog = false
                                }
                            }) { Text("Select") }
                        }
                    )
                    Divider()

                    // 6 Months with discount
                    ListItem(
                        headlineContent = { Text("6 Months") },
                        supportingContent = { Text("$${sixMonthTotal} (save ${sixMonthDiscount.multiply(BigDecimal(100)).toInt()}%)") },
                        trailingContent = {
                            FilledTonalButton(onClick = {
                                (ctx as? android.app.Activity)?.let { act ->
                                    SubscriptionManager.launchSubscriptionPurchase(act, com.sa.chat.core.data.BuildConfig.SUB_6MONTH_ID)
                                    showPremiumDialog = false
                                }
                            }) { Text("Select") }
                        }
                    )
                    Divider()

                    // Yearly with discount + Best value badge
                    ListItem(
                        headlineContent = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("12 Months")
                                Spacer(Modifier.width(8.dp))
                                BestValueBadge()
                            }
                        },
                        supportingContent = { Text("$${yearlyTotal} (save ${yearlyDiscount.multiply(BigDecimal(100)).toInt()}%)") },
                        trailingContent = {
                            Button(onClick = {
                                (ctx as? android.app.Activity)?.let { act ->
                                    SubscriptionManager.launchSubscriptionPurchase(act, com.sa.chat.core.data.BuildConfig.SUB_YEARLY_ID)
                                    showPremiumDialog = false
                                }
                            }) { Text("Select") }
                        }
                    )

                    Spacer(Modifier.height(16.dp))
                }
            }
        }

        // --- App info (About) ---
        SectionHeader("General")
        SettingsCard {
            SimpleRow(
                icon = { Icon(Icons.Default.Info, contentDescription = null) },
                title = "About",
                subtitle = appVersion(context),
                onClick = { /* could navigate to an About screen later */ }
            )
        }

		// --- Support ---
		Spacer(Modifier.height(12.dp))
		SectionHeader("Support")
        SettingsCard {
            SimpleRow(
                icon = { Icon(Icons.Default.Email, contentDescription = null) },
                title = "Email Us",
                onClick = { openEmail(context) }
            )
            Divider()
            SimpleRow(
                icon = { Icon(Icons.Default.Star, contentDescription = null) },
                title = "Rate App",
                onClick = { rateApp(context) }
            )
            Divider()
            SimpleRow(
                icon = { Icon(Icons.Default.Share, contentDescription = null) },
                title = "Share app",
                onClick = { shareApp(context) }
            )
        }

		// --- Legal ---
		Spacer(Modifier.height(12.dp))
		SectionHeader("Legal")
        SettingsCard {
            SimpleRow(
                icon = { Icon(Icons.Default.CheckCircle, contentDescription = null) },
                title = "Terms & Conditions",
                onClick = { navigator.navigate("terms") }
            )
        }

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
private fun SectionHeader(text: String, large: Boolean = false) {
    val style = if (large) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.titleLarge
    Text(
        text = text,
        style = style.copy(fontWeight = FontWeight.SemiBold),
        modifier = Modifier.padding(vertical = if (large) 8.dp else 6.dp)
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

@Composable
private fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        tonalElevation = 1.dp,
        shadowElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 8.dp)) {
            content()
        }
    }
}

@Composable
private fun SimpleRow(
    icon: @Composable () -> Unit,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit
) {
    ListItem(
        leadingContent = icon,
        headlineContent = { Text(title) },
        supportingContent = { subtitle?.let { Text(it) } },
        trailingContent = { Icon(Icons.Filled.KeyboardArrowRight, contentDescription = null) },
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    )
}

@Composable
private fun BestValueBadge() {
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(
            "Best value",
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
