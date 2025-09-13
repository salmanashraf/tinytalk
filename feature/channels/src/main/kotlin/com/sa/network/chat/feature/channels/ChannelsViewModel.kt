/*
 * Designed and developed by 2024 skydoves (Jaewoong Eum)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.sa.network.chat.feature.channels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sa.chat.core.data.firebase.RemoteConfigManager
import dagger.hilt.android.lifecycle.HiltViewModel
import com.sa.chat.core.data.repository.ChannelsRepository
import com.sa.network.chat.core.model.Channel
import java.net.URLDecoder
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChannelsViewModel @Inject constructor(
  private val channelsRepository: ChannelsRepository,
  private val remoteConfigManager: RemoteConfigManager,
) : ViewModel() {

  val firebaseBaseUrl: String get() = remoteConfigManager.getFirebaseUrl()
  private var didUpgrade = false

  val channels: StateFlow<List<Channel>> = channelsRepository.fetchChannels()
    .mapLatest { result -> result.getOrNull() }
    .filterNotNull()
    .map { snapshot ->
      snapshot.channels.values.sortedByDescending { it.lastUsedAt }
    }
    .onEach { list ->
      if (!didUpgrade && list.isNotEmpty()) {
        didUpgrade = true
        viewModelScope.launch {
          list.forEach { ch ->
            val p = ch.avatarPathLowRes?.takeIf { it.isNotBlank() } ?: ch.avatarPath
            if (!p.isNullOrBlank() && p.startsWith("http")) {
              parseFirebaseStoragePath(p)?.let { raw ->
                channelsRepository.addChannel(
                  ch.copy(avatarPathLowRes = raw, avatarPath = raw)
                )
              }
            }
          }
        }
      }
    }

    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

}

sealed interface ChannelsEvent {

  data object CreateChannel : ChannelsEvent
}

private fun parseFirebaseStoragePath(downloadUrl: String): String? {
  // Expected: https://firebasestorage.googleapis.com/v0/b/<bucket>/o/<path-encoded>?...
  val marker = "/o/"
  val idx = downloadUrl.indexOf(marker)
  if (idx == -1) return null
  val start = idx + marker.length
  val end = downloadUrl.indexOf('?', start).let { if (it == -1) downloadUrl.length else it }
  val encoded = downloadUrl.substring(start, end)
  return kotlin.runCatching { URLDecoder.decode(encoded, "UTF-8") }.getOrNull()
}
