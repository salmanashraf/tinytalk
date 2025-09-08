package com.sa.network.chat.core.model

import androidx.annotation.Keep

@Keep
@kotlinx.serialization.Serializable
data class PersonaGalleryWrapper(
	val personas: List<Channel>
)