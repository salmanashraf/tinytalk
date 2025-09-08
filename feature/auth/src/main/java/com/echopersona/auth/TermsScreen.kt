package com.echopersona.auth

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun TermsScreen() {
	Column(
		modifier = Modifier
			.fillMaxSize()
			.padding(horizontal = 20.dp, vertical = 16.dp)
			.verticalScroll(rememberScrollState()),
		verticalArrangement = Arrangement.spacedBy(12.dp)
	) {
		Text("Terms & Conditions", style = MaterialTheme.typography.headlineSmall)

		Section("1. Acceptance of Terms") {
			"By using EchoPersona, you agree to these Terms and our Privacy practices. If you do not agree, please do not use the app."
		}
		Section("2. Account & Access") {
			"You may sign in with Google or use the app as a guest. You’re responsible for actions taken under your account."
		}
		Section("3. Content & Usage") {
			"Do not upload illegal or harmful content. We may restrict features to prevent abuse."
		}
		Section("4. Subscriptions & Limits") {
			"Certain features may be limited or paid in the future. Any billing terms will be shown before purchase."
		}
		Section("5. Data") {
			"We store minimal data required to operate features like chats and settings sync. See Privacy for details."
		}
		Section("6. Changes") {
			"We may update these Terms from time to time. Continued use means you accept the updated Terms."
		}
		Section("7. Contact") {
			"Questions? Email support@echopersona.app"
		}

		Spacer(Modifier.height(24.dp))
		Text(
			"Last updated: 2025-08-17",
			style = MaterialTheme.typography.bodySmall,
			color = MaterialTheme.colorScheme.onSurfaceVariant
		)
		Spacer(Modifier.height(32.dp))
	}
}

@Composable
private fun Section(title: String, body: () -> String) {
	Text(title, style = MaterialTheme.typography.titleMedium)
	Text(body(), style = MaterialTheme.typography.bodyMedium)
}
