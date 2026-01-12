package com.tinytalk.world.feature.kids.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tinytalk.world.feature.kids.model.VoiceStyle

@Composable
fun KidsSettingsScreen(
    viewModel: KidsSettingsViewModel = hiltViewModel()
) {
    val settings by viewModel.voiceSettings.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text(
            text = "Voice Settings",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
        )

        Text(
            text = "Choose a voice",
            style = MaterialTheme.typography.titleMedium
        )

        VoiceStyle.values().forEach { style ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = settings.style == style,
                    onClick = { viewModel.setVoiceStyle(style) }
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = style.label)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Voice speed",
            style = MaterialTheme.typography.titleMedium
        )

        Slider(
            value = settings.speechRate,
            onValueChange = { viewModel.setSpeechRate(it) },
            valueRange = 0.6f..1.2f,
            steps = 5
        )
        Text(
            text = "${"%.2f".format(settings.speechRate)}x",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Text(
            text = "Note: Voice options depend on your device. If a voice isn't available, TinyTalk will still adjust pitch and speed.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
