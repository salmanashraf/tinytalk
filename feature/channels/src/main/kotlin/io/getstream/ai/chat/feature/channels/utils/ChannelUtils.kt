package io.getstream.ai.chat.feature.channels.utils

fun getRelativeTime(timestamp: Long): String {
	val now = System.currentTimeMillis()
	val diff = now - timestamp

	val minutes = diff / 60000
	val hours = minutes / 60
	val days = hours / 24

	return when {
		days > 0 -> "${days}d ago"
		hours > 0 -> "${hours}h ago"
		minutes > 0 -> "${minutes}m ago"
		else -> "Just now"
	}
}
