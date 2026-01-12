package com.tinytalk.world.feature.kids.ui

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.navigation.compose.hiltViewModel
import com.tinytalk.world.feature.kids.model.KidsMode
import com.tinytalk.world.feature.kids.model.KidsTalkStatus
import com.tinytalk.world.feature.kids.model.KidsTalkUiState

@Composable
fun KidsTalkScreen(
    viewModel: KidsTalkViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.startListening()
        } else {
            viewModel.setError("Please enable the microphone to talk.")
        }
    }

    val onHoldStart = {
        val permission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        )
        if (permission == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            viewModel.startListening()
        } else {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    val onHoldStop = {
        viewModel.stopListening()
    }

    KidsTalkContent(
        state = state,
        onModeSelected = viewModel::setMode,
        onHoldStart = onHoldStart,
        onHoldStop = onHoldStop,
        onRepeat = viewModel::repeatLast,
        onSave = viewModel::saveLast
    )
}

@Composable
private fun KidsTalkContent(
    state: KidsTalkUiState,
    onModeSelected: (KidsMode) -> Unit,
    onHoldStart: () -> Unit,
    onHoldStop: () -> Unit,
    onRepeat: () -> Unit,
    onSave: () -> Unit
) {
    val mascotTransition = rememberInfiniteTransition(label = "mascotPulse")
    val basePulse by mascotTransition.animateFloat(
        initialValue = 0.98f,
        targetValue = 1.02f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mascotPulseValue"
    )
    val pulse = basePulse * if (state.status == KidsTalkStatus.LISTENING) 1.06f else 1f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            contentPadding = PaddingValues(top = 20.dp, bottom = 6.dp)
        ) {
            item {
                Text(
                    text = statusHeadline(state.status),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
            item { Spacer(modifier = Modifier.height(6.dp)) }
            item {
                Text(
                    text = "I'm your TinyTalk buddy 💛",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
            item { MascotBubble(state.status, pulse) }
            item { Spacer(modifier = Modifier.height(14.dp)) }
            item {
                Text(
                    text = "Press and hold to talk",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            item { Spacer(modifier = Modifier.height(10.dp)) }

            item {
                HoldToTalkButton(
                    state = state,
                    onHoldStart = onHoldStart,
                    onHoldStop = onHoldStop
                )
            }

            item { Spacer(modifier = Modifier.height(18.dp)) }

            val showResponse = state.assistantText.isNotBlank() || state.status == KidsTalkStatus.SPEAKING
            if (showResponse) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = state.assistantText.ifBlank { "…" },
                            modifier = Modifier.padding(18.dp),
                            style = MaterialTheme.typography.titleMedium.copy(
                                lineHeight = 24.sp
                            )
                        )
                    }
                }
            }

            state.lastDua?.let { dua ->
                item { Spacer(modifier = Modifier.height(12.dp)) }
                item {
                    KidsDuaCard(dua.arabic, dua.transliteration, dua.meaning)
                }
            }

            state.errorMessage?.let {
                item { Spacer(modifier = Modifier.height(10.dp)) }
                item {
                    Text(
                        text = "Oops! I didn’t hear you 😊 Try again a little louder.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(bottom = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                FilledTonalButton(onClick = onRepeat, enabled = state.assistantText.isNotBlank()) {
                    Text("🔁 Repeat")
                }
                FilledTonalButton(onClick = onSave, enabled = state.assistantText.isNotBlank()) {
                    Text("⭐ Save")
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            ModeChips(state.mode, onModeSelected)
        }
    }
}

@Composable
private fun HoldToTalkButton(
    state: KidsTalkUiState,
    onHoldStart: () -> Unit,
    onHoldStop: () -> Unit
) {
    val ringTransition = rememberInfiniteTransition(label = "ringPulse")
    val ringScale by ringTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ringScale"
    )
    val ringAlpha by ringTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ringAlpha"
    )
    val scale by animateFloatAsState(
        targetValue = if (state.isListening) 1.1f else 1f,
        label = "holdScale"
    )
    val buttonLabel = when (state.status) {
        KidsTalkStatus.LISTENING -> "TALKING…"
        KidsTalkStatus.THINKING, KidsTalkStatus.TRANSCRIBING -> "WAIT…"
        else -> "HOLD"
    }

    Box(
        modifier = Modifier.size(200.dp),
        contentAlignment = Alignment.Center
    ) {
        if (state.status == KidsTalkStatus.LISTENING) {
            Box(
                modifier = Modifier
                    .size(200.dp)
                    .scale(ringScale)
                    .background(
                        MaterialTheme.colorScheme.primary.copy(alpha = ringAlpha),
                        CircleShape
                    )
            )
        }
        Box(
            modifier = Modifier
                .size(180.dp)
                .scale(scale)
                .background(MaterialTheme.colorScheme.primary, CircleShape)
                .border(4.dp, MaterialTheme.colorScheme.onPrimary, CircleShape)
                .pointerInput(Unit) {
                    detectTapGestures(
                        onPress = {
                            onHoldStart()
                            try {
                                awaitRelease()
                            } finally {
                                onHoldStop()
                            }
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = buttonLabel,
                color = MaterialTheme.colorScheme.onPrimary,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold)
            )
        }
    }
}

@Composable
private fun MascotBubble(status: KidsTalkStatus, pulse: Float) {
    val color = when (status) {
        KidsTalkStatus.LISTENING -> MaterialTheme.colorScheme.secondaryContainer
        KidsTalkStatus.THINKING -> MaterialTheme.colorScheme.tertiaryContainer
        KidsTalkStatus.SPEAKING -> MaterialTheme.colorScheme.primaryContainer
        KidsTalkStatus.ERROR -> MaterialTheme.colorScheme.tertiaryContainer
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val emoji = when (status) {
        KidsTalkStatus.LISTENING -> "\uD83E\uDD9C"
        KidsTalkStatus.THINKING -> "\uD83E\uDD14"
        KidsTalkStatus.SPEAKING -> "\uD83D\uDDE3\uFE0F"
        KidsTalkStatus.ERROR -> "\uD83D\uDE05"
        else -> "\uD83D\uDE0A"
    }

    Box(
        modifier = Modifier
            .size(120.dp)
            .scale(pulse)
            .background(color, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(text = emoji, fontSize = 48.sp)
    }
}

@Composable
private fun ModeChips(selected: KidsMode, onModeSelected: (KidsMode) -> Unit) {
    val items = listOf(
        KidsMode.DUAS to "🌙",
        KidsMode.STORIES to "📖",
        KidsMode.MANNERS to "🌸",
        KidsMode.RAMADAN to "🕌",
        KidsMode.QA to "❓"
    )
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items.forEach { (mode, emoji) ->
            item {
                val isSelected = mode == selected
                val container = if (isSelected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.surfaceVariant
                }
                val content = if (isSelected) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
                Surface(
                    onClick = { onModeSelected(mode) },
                    shape = RoundedCornerShape(20.dp),
                    color = container,
                    tonalElevation = 1.dp,
                    border = if (isSelected) null else androidx.compose.foundation.BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(text = emoji, fontSize = 16.sp)
                        Text(
                            text = mode.label,
                            color = content,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KidsDuaCard(arabic: String, transliteration: String, meaning: String) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = arabic, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = transliteration, style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = meaning, style = MaterialTheme.typography.bodySmall)
        }
    }
}

private fun statusHeadline(status: KidsTalkStatus): String {
    return when (status) {
        KidsTalkStatus.IDLE -> "Tap and talk to me! 🎤"
        KidsTalkStatus.LISTENING -> "I'm listening… 👂"
        KidsTalkStatus.TRANSCRIBING -> "Got it! ✨"
        KidsTalkStatus.THINKING -> "Hmm… 🤔"
        KidsTalkStatus.SPEAKING -> "Listen! 🎶"
        KidsTalkStatus.ERROR -> "Oops! Try again 😊"
    }
}

@Preview(showBackground = true)
@Composable
private fun KidsTalkPreview() {
    KidsTalkContent(
        state = KidsTalkUiState(assistantText = "Hello!", status = KidsTalkStatus.IDLE),
        onModeSelected = {},
        onHoldStart = {},
        onHoldStop = {},
        onRepeat = {},
        onSave = {}
    )
}
