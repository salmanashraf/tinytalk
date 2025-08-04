
package com.echopersona.persona

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items as lazyItems
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import io.getstream.ai.chat.core.model.Channel
import io.getstream.ai.chat.core.navigation.AppComposeNavigator
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import java.io.InputStream
import java.net.URLEncoder

@Composable
fun PersonaGalleryScreen(navigator: AppComposeNavigator<String>) {
    val context = LocalContext.current
    val fullList = remember { loadPersonasFromAssets(context) }
    var selectedCategory by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }

    val categories = remember(fullList) {
        listOf("All") + fullList.map { it.category }.distinct()
    }

    val filteredList = remember(fullList, selectedCategory, searchQuery) {
        fullList.filter {
            (selectedCategory == "All" || it.category == selectedCategory) &&
            (it.name.contains(searchQuery, true) || it.description.contains(searchQuery, true))
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = { Text("Search personas...") },
            modifier = Modifier
                .fillMaxWidth()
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
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(filteredList) { channel ->
                PersonaCard(channel = channel) {
                    val encoded = URLEncoder.encode(Json.encodeToString(Channel.serializer(), channel), "UTF-8")
                    navigator.navigate("messages/${channel.id}/$encoded")
                }
            }
        }
    }
}

fun loadPersonasFromAssets(context: Context): List<Channel> {
    return try {
        val inputStream: InputStream = context.assets.open("persona_gallery_characters.json")
        val jsonString = inputStream.bufferedReader().use { it.readText() }
        Json.decodeFromString(jsonString)
    } catch (e: Exception) {
        emptyList()
    }
}

@Composable
fun PersonaCard(channel: Channel, onClick: () -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .padding(4.dp)
            .fillMaxWidth()
            .height(240.dp)
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {
        Column {
            AsyncImage(
                model = channel.avatarUrl ?: "",
                contentDescription = channel.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .height(140.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
                placeholder = painterResource(io.getstream.ai.chat.core.designsystem.R.drawable.placeholder),
                error = painterResource(io.getstream.ai.chat.core.designsystem.R.drawable.placeholder)
            )

            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = channel.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = channel.description,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
