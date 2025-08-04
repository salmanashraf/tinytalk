package io.getstream.ai.chat.core.navigation.types

import android.net.Uri
import android.os.Bundle
import androidx.navigation.NavType
import io.getstream.ai.chat.core.model.Channel
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

object ChannelNavType : NavType<Channel?>(isNullableAllowed = true) {

  private val json = Json

  override fun get(bundle: Bundle, key: String): Channel? {
    val stringValue = bundle.getString(key) ?: return null
    val component = json.decodeFromString<Channel>(stringValue)
    return component
  }

  override fun put(bundle: Bundle, key: String, value: Channel?) {
    val stringValue = json.encodeToString(value)
    bundle.putString(key, stringValue)
  }

  override fun serializeAsValue(value: Channel?): String {
    // Serialized values must always be Uri encoded
    return Uri.encode(Json.encodeToString(value))
  }

  override fun parseValue(value: String): Channel? {
    // Navigation takes care of decoding the string
    // before passing it to parseValue()
    return Json.decodeFromString<Channel?>(value)
  }
}
