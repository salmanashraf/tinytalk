package com.tinytalk.world.feature.kids.data

import android.content.Context
import androidx.annotation.VisibleForTesting
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import javax.inject.Inject
import com.tinytalk.world.feature.kids.model.KidsDua
import com.tinytalk.world.feature.kids.model.KidsQa
import com.tinytalk.world.feature.kids.model.KidsStory

interface KidsContentRepository {
    suspend fun findDua(query: String): KidsDua?
    suspend fun findStory(query: String): KidsStory?
    suspend fun findQa(query: String): KidsQa?
}

class AssetKidsContentRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val json: Json
) : KidsContentRepository {
    private val mutex = Mutex()
    private var cached: KidsContentData? = null

    override suspend fun findDua(query: String): KidsDua? {
        val data = ensureLoaded()
        return matchByKeyword(query, data.duas) { it.keywords }
    }

    override suspend fun findStory(query: String): KidsStory? {
        val data = ensureLoaded()
        return matchByKeyword(query, data.stories) { it.keywords }
    }

    override suspend fun findQa(query: String): KidsQa? {
        val data = ensureLoaded()
        return matchByKeyword(query, data.qas) { it.keywords }
    }

    private suspend fun ensureLoaded(): KidsContentData = mutex.withLock {
        cached ?: load().also { cached = it }
    }

    @VisibleForTesting
    internal suspend fun load(): KidsContentData = withContext(Dispatchers.IO) {
        val assetManager = context.assets
        val duasText = assetManager.open("duas.json").bufferedReader().use { it.readText() }
        val storiesText = assetManager.open("stories_short.json").bufferedReader().use { it.readText() }
        val qaText = assetManager.open("qa_basics.json").bufferedReader().use { it.readText() }

        KidsContentData(
            duas = json.decodeFromString(ListSerializer(KidsDua.serializer()), duasText),
            stories = json.decodeFromString(ListSerializer(KidsStory.serializer()), storiesText),
            qas = json.decodeFromString(ListSerializer(KidsQa.serializer()), qaText)
        )
    }

    private fun <T> matchByKeyword(
        query: String,
        items: List<T>,
        keywords: (T) -> List<String>
    ): T? {
        val normalized = query.lowercase()
        return items.firstOrNull { item ->
            keywords(item).any { keyword -> normalized.contains(keyword.lowercase()) }
        }
    }

    internal data class KidsContentData(
        val duas: List<KidsDua>,
        val stories: List<KidsStory>,
        val qas: List<KidsQa>
    )
}
