package com.tinytalk.world.persona

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.AlertDialog
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil3.compose.AsyncImage
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.storage.storage
import com.sa.network.chat.core.navigation.AppComposeNavigator
import com.sa.network.chat.core.model.Channel
import com.sa.network.chat.core.model.Persona
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.serialization.json.Json
import java.net.URLEncoder
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.TextRange
import com.google.firebase.Firebase
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.analytics
import com.google.firebase.analytics.logEvent
import com.sa.chat.core.data.billing.SubscriptionManager

@Composable
fun CreatePersonaScreen(
    navigator: AppComposeNavigator<String>,
    viewModel: PersonaViewModel = hiltViewModel(),
    personaId: String? = null,
) {
    val user = FirebaseAuth.getInstance().currentUser
    if (user == null || user.isAnonymous) {
        LaunchedEffect(Unit) { navigator.navigate("login") }
        return
    }

    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var avatarUri by remember { mutableStateOf<Uri?>(null) }
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf(TextFieldValue("")) }
    var defaultForAll by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    val descFocusRequester = remember { FocusRequester() }

    val nameLimit = 20
    val descriptionLimit = 750
    val nameOver = name.length > nameLimit
    val descOver = description.text.length > descriptionLimit
    val valid = name.isNotBlank() && description.text.isNotBlank() && !nameOver && !descOver

    val pickImageLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) avatarUri = uri }

    // Load persona to edit
    val editing by viewModel.editing.collectAsState()
    LaunchedEffect(personaId) {
        if (personaId != null) viewModel.loadPersona(personaId)
    }
    LaunchedEffect(editing) {
        editing?.let { p ->
            name = p.name
            description = TextFieldValue(p.description, selection = TextRange(p.description.length))
            // Show existing avatar by URL in AsyncImage (kept via avatarPath below)
        }
    }

    Scaffold(snackbarHost = { SnackbarHost(hostState = snackbarHostState) }) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = if (personaId == null) "Persona" else "Edit Persona",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(Modifier.height(16.dp))

            // Avatar picker
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable { pickImageLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                contentAlignment = Alignment.Center
            ) {
                if (avatarUri != null) {
                    AsyncImage(
                        model = avatarUri,
                        contentDescription = "Avatar",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize().clip(CircleShape)
                    )
                } else if (editing?.avatarUrl != null) {
                    AsyncImage(
                        model = editing?.avatarUrl,
                        contentDescription = "Avatar",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize().clip(CircleShape)
                    )
                }

                // Edit icon badge
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.secondaryContainer)
                        .border(2.dp, MaterialTheme.colorScheme.background, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.material3.Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = "Edit avatar",
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            // Name
            OutlinedTextField(
                value = name,
                onValueChange = { name = if (it.length <= nameLimit) it else it.take(nameLimit) },
                label = { Text("Name") },
                placeholder = { Text("Name your persona") },
                singleLine = true,
                supportingText = {
                    Text(
                        text = "${name.length}/$nameLimit",
                        color = if (nameOver) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(16.dp))

            // Description
            OutlinedTextField(
                value = description,
                onValueChange = { new ->
                    val t = if (new.text.length <= descriptionLimit) new.text else new.text.take(descriptionLimit)
                    // Preserve cursor at the end when truncating
                    description = TextFieldValue(t, selection = TextRange(t.length))
                },
                label = { Text("Description") },
                placeholder = {
                    Text(
                        "Describe background details of what you want\nCharacters to remember about you",
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                supportingText = {
                    Text(
                        text = "${description.text.length}/$descriptionLimit",
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .focusRequester(descFocusRequester)
            )

            Spacer(Modifier.height(12.dp))

            // Suggestion chips (one line, horizontally scrollable)
            val suggestions = listOf(
                "Gender",
                "Setting",
                "Bio",
                "Family & Friends",
                "Opinions",
                "Hopes & Goals",
                "Species",
                "Appearance",
                "Background & Love",
                "Ability & Power",
                "Interests"
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
                suggestions.forEach { label ->
                    AssistChip(
                        onClick = {
                            val snippet = "$label: "
                            val current = description.text
                            val headers = suggestions.map { "$it: " }
                            val idx = current.indexOf(snippet)
                            var newText = current
                            var newCursor: Int

                            if (idx >= 0) {
                                // Jump cursor to end of this section (before next header), otherwise end of text
                                val searchStart = (idx + snippet.length).coerceAtMost(current.length)
                                val nextHeaderIndex = headers
                                    .mapNotNull { h ->
                                        val i = current.indexOf("\n$h", startIndex = searchStart)
                                        if (i >= 0) i else null
                                    }
                                    .minOrNull() ?: -1
                                newCursor = if (nextHeaderIndex >= 0) {
                                    // Place caret just before the next header, trimming a trailing newline if present
                                    (nextHeaderIndex - 1).coerceAtLeast(searchStart)
                                } else {
                                    current.length
                                }
                            } else {
                                // Insert a new section header with a blank line separation if there is existing text
                                val sep = if (current.isBlank()) "" else "\n"
                                newText = (current + sep + snippet)
                                if (newText.length > descriptionLimit) newText = newText.take(descriptionLimit)
                                newCursor = newText.length
                            }

                            description = TextFieldValue(newText, selection = TextRange(newCursor))
                            // Move focus into description field
                            descFocusRequester.requestFocus()
                        },
                        label = { Text("+  $label") }
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Upsell row
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { navigator.navigate("settings") }) {
                    Text("Upgrade")
                }
                Text(" to 3x your description limit")
            }

            Spacer(Modifier.height(8.dp))

            // Default for all chats
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = defaultForAll, onCheckedChange = { defaultForAll = it })
                Spacer(Modifier.width(8.dp))
                Text("Default for all chats")
            }

            Spacer(Modifier.height(20.dp))

            Button(
                onClick = {
                    scope.launch {
                        isSaving = true
                        try {
                            // Enforce persona creation cap for free users (max 5)
                            val isSubscribed = SubscriptionManager.isSubscribedNow(context)
                            val existing = viewModel.getPersonaCount()
                            if (!isSubscribed && existing >= 5) {
                                snackbarHostState.showSnackbar("Free users can create up to 5 personas. Upgrade for unlimited.")
                                navigator.navigate("settings")
                                return@launch
                            }
                            // Build Persona and optional avatar upload
                            var avatarUrl: String? = null
                            val uid = user.uid
                            val baseId = editing?.id
                            val persona = Persona(
                                id = baseId ?: java.util.UUID.randomUUID().toString(),
                                name = name.trim(),
                                description = description.text.trim(),
                                personality = editing?.personality ?: "Friendly and helpful",
                                greeting = editing?.greeting ?: "",
                                avatarUrl = editing?.avatarUrl
                            )
                            avatarUri?.let { uri ->
                                val path = "user_avatars/$uid/${persona.id}.jpg"
                                val upload = Firebase.storage.reference.child(path).putFile(uri)
                                upload.await()
                                avatarUrl = Firebase.storage.reference.child(path).downloadUrl.await().toString()
                            }

                            val finalPersona = persona.copy(avatarUrl = avatarUrl ?: persona.avatarUrl)
                            viewModel.savePersona(finalPersona)
                            kotlin.runCatching {
                                Firebase.analytics.logEvent(FirebaseAnalytics.Event.JOIN_GROUP) {
                                    param(FirebaseAnalytics.Param.CHARACTER, persona.name)
                                    param(FirebaseAnalytics.Param.SCREEN_CLASS, "SavePersona")
                                }
                            }
                            if (defaultForAll) {
                                val prefs = context.getSharedPreferences("app_prefs", android.content.Context.MODE_PRIVATE)
                                prefs.edit().putString("default_persona_id", finalPersona.id).apply()
                            }

                            // Navigate into messages with a Channel mirroring the persona
                            val channel = Channel(
                                id = finalPersona.id,
                                name = finalPersona.name,
                                description = finalPersona.description,
                                greeting = "Hi! I'm ${finalPersona.name}.\n\n${finalPersona.description}",
                                avatarPath = finalPersona.avatarUrl,
                                avatarPathLowRes = finalPersona.avatarUrl,
                                category = "Mine"
                            )
                            val encoded = URLEncoder.encode(Json.encodeToString(Channel.serializer(), channel), "UTF-8")
                            snackbarHostState.showSnackbar("Persona saved")
                            navigator.navigate("messages/0/$encoded")
                        } catch (e: Exception) {
                            snackbarHostState.showSnackbar("Failed to save: ${e.message ?: "Unknown"}")
                        } finally {
                            isSaving = false
                        }
                    }
                },
                enabled = valid && !isSaving,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isSaving) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Saving…")
                    }
                } else {
                    Text(if (personaId == null) "Save Changes" else "Save")
                }
            }

            if (editing != null) {
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = { showDeleteConfirm = true }) {
                    Text("Delete Persona")
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Persona?") },
            text = { Text("This will permanently remove this persona.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirm = false
                    scope.launch {
                        editing?.let {
                            viewModel.deletePersona(it.id)
                            snackbarHostState.showSnackbar("Persona deleted")
                            navigator.navigate("persona_gallery")
                        }
                    }
                }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") } }
        )
    }
}
