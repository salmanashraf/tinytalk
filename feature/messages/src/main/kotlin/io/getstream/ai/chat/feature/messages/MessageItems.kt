package io.getstream.ai.chat.feature.messages

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import dev.jeziellago.compose.markdowntext.MarkdownText
import io.getstream.ai.chat.core.designsystem.theme.AIChatTheme
import io.getstream.ai.chat.core.model.Message


@Composable
internal fun BotMessageItem(message: Message) {
	Box(
		modifier = Modifier
			.fillMaxWidth()
			.padding(bottom = 12.dp),
		contentAlignment = Alignment.CenterStart,
	) {
		Row {
			Image(
				modifier = Modifier
					.clip(CircleShape)
					.size(42.dp),
				painter = painterResource(io.getstream.ai.chat.core.designsystem.R.drawable.ic_gemini),
				contentDescription = null,
			)

			Spacer(modifier = Modifier.width(8.dp))

			SelectionContainer {
				Text(
					text = message.message, // fallback plain text
					style = TextStyle(color = Color.White),
					modifier = Modifier
						.background(
							color = AIChatTheme.colors.primary,
							shape = RoundedCornerShape(12.dp).copy(bottomStart = CornerSize(0.dp)),
						)
						.padding(12.dp),
				)
			}

		}
	}
}

@Composable
internal fun UserMessageItem(message: Message) {
	Box(
		modifier = Modifier
			.fillMaxWidth()
			.padding(bottom = 12.dp),
		contentAlignment = Alignment.CenterEnd,
	) {
		SelectionContainer {
			Text(
				modifier = Modifier
					.background(
						color = AIChatTheme.colors.tertiary,
						shape = RoundedCornerShape(12.dp).copy(bottomEnd = CornerSize(0.dp)),
					)
					.padding(12.dp),
				text = message.message,
				color = Color.White,
			)
		}
	}
}
