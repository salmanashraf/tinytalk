
package com.tinytalk.world.persona

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.tinytalk.world.persona.design.PersonaCard
import com.sa.network.chat.core.designsystem.ads.AdBanner
import com.sa.network.chat.core.model.Channel
import com.sa.network.chat.core.model.PersonaGalleryWrapper
import com.sa.network.chat.core.navigation.AppComposeNavigator
import kotlinx.serialization.json.Json
import java.io.InputStream
import java.net.URLEncoder
import androidx.compose.foundation.lazy.items as lazyItems

@Composable
fun PersonaGalleryScreen(navigator: AppComposeNavigator<String>) {
    val context = LocalContext.current
    val fullList = remember { loadPersonasFromAssets(context) }
    var selectedCategory by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }
    val viewModel: PersonaViewModel = hiltViewModel()
    val channels by viewModel.channels.collectAsState()
    val myChannels by viewModel.myChannels.collectAsState()

    // Trigger once to load & resolve URLs and user's personas
    LaunchedEffect(Unit) {
        viewModel.loadChannels(fullList)
        val user = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
        if (user != null && !user.isAnonymous) {
            viewModel.loadMine()
        }
    }

    // Refresh Mine when the tab is selected
    LaunchedEffect(selectedCategory) {
        val user = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
        if (selectedCategory == "Mine" && user != null && !user.isAnonymous) {
            viewModel.loadMine()
        }
    }

    val categories = remember(fullList, myChannels, selectedCategory) {
        val base = mutableListOf("All")
        val user = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
        if (user != null && !user.isAnonymous) base.add("Mine")
        base + fullList.map { it.category }.distinct()
    }

    val filteredList = remember(channels, myChannels, selectedCategory, searchQuery) {
        val base = when (selectedCategory) {
            "Mine" -> myChannels
            // Include user's personas in "All" as well
            "All" -> (channels + myChannels).distinctBy { it.id }
            else -> channels.filter { it.category == selectedCategory }
        }
        base.filter {
            it.name.contains(searchQuery, true) || it.description.contains(searchQuery, true)
        }
    }

    var longPressed by remember { mutableStateOf<Channel?>(null) }
    var confirmDelete by remember { mutableStateOf<Channel?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = { Text("Search personas...") },
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .padding(12.dp)
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(vertical = 8.dp)
        ) {
            lazyItems(categories) { category ->
                FilterChip(
                    selected = selectedCategory == category,
                    onClick = { selectedCategory = category },
                    label = { Text(category) }
                )
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (selectedCategory == "Mine" && filteredList.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Column(modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)) {
                        Text("No personas yet")
                        androidx.compose.material3.Button(onClick = { navigator.navigate("create_persona") },
                            modifier = Modifier.padding(top = 8.dp)) {
                            Text("Create Persona")
                        }
                    }
                }
            }
            items(filteredList) { channel ->
                val openChat: () -> Unit = {
                    val encoded = URLEncoder.encode(Json.encodeToString(Channel.serializer(), channel), "UTF-8")
                    val route = "messages/0/$encoded"
                    navigator.navigate(route)
                }
                val editClick: (() -> Unit)? = if (selectedCategory == "Mine") {
                    { navigator.navigate("edit_persona/${channel.id}") }
                } else null

                PersonaCard(
                    baseUrl = viewModel.firebaseBaseUrl,
                    channel = channel,
                    onClick = openChat,
                    onEditClick = editClick,
                    onLongClick = if (selectedCategory == "Mine") {
                        { longPressed = channel }
                    } else null
                )
            }
        }

        // Ad banner at bottom (hidden if subscribed)
        AdBanner(modifier = Modifier.fillMaxWidth())
    }

    // Action dialog on long-press
    longPressed?.let { ch ->
        AlertDialog(
            onDismissRequest = { longPressed = null },
            title = { Text("Choose action") },
            confirmButton = {
                TextButton(onClick = {
                    longPressed = null
                    navigator.navigate("edit_persona/${ch.id}")
                }) { Text("Edit") }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = { longPressed = null }) { Text("Cancel") }
                    Spacer(Modifier.width(8.dp))
                    TextButton(onClick = {
                        longPressed = null
                        confirmDelete = ch
                    }) { Text("Delete") }
                }
            },
            text = { Text("Edit or delete this persona?") }
        )
    }

    // Confirm delete dialog
    confirmDelete?.let { ch ->
        AlertDialog(
            onDismissRequest = { confirmDelete = null },
            title = { Text("Delete Persona?") },
            text = { Text("This will permanently remove ${ch.name}.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = null
                    viewModel.deletePersona(ch.id)
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = null }) { Text("Cancel") }
            }
        )
    }
}

fun loadPersonasFromAssets(context: Context): List<Channel> {
    return try {
        val inputStream: InputStream = context.assets.open("persona_gallery.json")
        val jsonString = inputStream.bufferedReader().use { it.readText() }
        val wrapper = Json.decodeFromString<PersonaGalleryWrapper>(jsonString)
        wrapper.personas
    } catch (e: Exception) {
        e.printStackTrace()
        emptyList()
    }
}
