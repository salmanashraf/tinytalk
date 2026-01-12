package com.tinytalk.world.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import com.sa.chat.core.data.billing.SubscriptionManager
import com.sa.chat.core.data.firebase.RemoteConfigManager
import com.sa.chat.core.data.local.DailyLimitManager

@Composable
fun ProfileScreen(onLogout: () -> Unit) {
    val context = LocalContext.current
    val user = FirebaseAuth.getInstance().currentUser
    val isAnon = user?.isAnonymous == true
    val isSubscribed = remember { SubscriptionManager.isSubscribedNow(context) }
    val daysRemaining = remember { SubscriptionManager.getSubscriptionDaysRemaining(context) }
    val rc = remember { RemoteConfigManager(context) }
    val baseDaily = remember { rc.getDailyMessageLimit().coerceAtLeast(0) }
    val usedToday = remember(user?.uid, baseDaily) {
        user?.uid?.let { DailyLimitManager.getUsed(context, it) } ?: 0
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Signed in as:", style = MaterialTheme.typography.bodyLarge)
        Text(user?.email ?: "Anonymous", style = MaterialTheme.typography.titleMedium)

        // Daily usage summary
        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Daily Usage", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Text("Messages sent today: $usedToday")
                Text(
                    "Daily limit: " + when {
                        isAnon -> "Login required"
                        isSubscribed -> "Unlimited"
                        else -> baseDaily.toString()
                    }
                )
            }
        }

        // Subscription summary
        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Subscription", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                if (isSubscribed) {
                    Text("Status: Active")
                    Text("Days remaining in current period: ${daysRemaining ?: "—"}")
                } else {
                    Text("Status: Not subscribed")
                }
            }
        }
    }
}

