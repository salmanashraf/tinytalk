
package com.echopersona.persona

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.FilterChip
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
import com.echopersona.persona.design.PersonaCard
import com.sa.network.chat.core.model.Channel
import com.sa.network.chat.core.model.PersonaGalleryWrapper
import com.sa.network.chat.core.navigation.AppComposeNavigator
import kotlinx.serialization.json.Json
import java.io.InputStream
import java.net.URLEncoder
import androidx.compose.foundation.lazy.items as lazyItems
import com.sa.network.chat.core.designsystem.ads.AdBanner
import com.sa.network.chat.core.designsystem.ads.InterstitialController

@Composable
fun PersonaGalleryScreen(navigator: AppComposeNavigator<String>) {
    val context = LocalContext.current
    val fullList = remember { loadPersonasFromAssets(context) }
    var selectedCategory by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }
    val viewModel: PersonaViewModel = hiltViewModel()
    val channels by viewModel.channels.collectAsState()

    // Trigger once to load & resolve URLs
    LaunchedEffect(Unit) {
        viewModel.loadChannels(fullList)
    }

    val categories = remember(fullList) {
        listOf("All") + fullList.map { it.category }.distinct()
    }

    val filteredList = remember(channels, selectedCategory, searchQuery) {
        channels.filter {
            (selectedCategory == "All" || it.category == selectedCategory) &&
                    (it.name.contains(searchQuery, true) || it.description.contains(searchQuery, true))
        }
    }

    // Interstitial for persona -> messages
    val interstitial = remember { InterstitialController(context) }
    LaunchedEffect(Unit) { interstitial.preload() }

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
            items(filteredList) { channel ->
                PersonaCard(viewModel.firebaseBaseUrl, channel = channel) {
                    val encoded = URLEncoder.encode(Json.encodeToString(Channel.serializer(), channel), "UTF-8")
                    val route = "messages/${channel.id}/$encoded"
                    (context as? android.app.Activity)?.let { act ->
                        interstitial.maybeShow(act, frequency = 5) { navigator.navigate(route) }
                    } ?: navigator.navigate(route)
                }
            }
        }

        // Ad banner at bottom (hidden if subscribed)
        AdBanner(modifier = Modifier.fillMaxWidth())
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
