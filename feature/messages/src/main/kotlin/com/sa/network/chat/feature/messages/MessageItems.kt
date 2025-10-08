package com.sa.network.chat.feature.messages

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.echopersona.chat.core.designsystem.R
import com.sa.network.chat.core.designsystem.theme.AIChatTheme
import com.sa.network.chat.core.model.Message


@Composable
internal fun BotMessageItem(
    message: Message,
    fontSize: TextUnit = 16.sp,
    imageUrl: String,
    onAvatarClick: () -> Unit,
) {
	Box(
		modifier = Modifier
			.fillMaxWidth()
			.padding(bottom = 12.dp),
		contentAlignment = Alignment.CenterStart,
	) {
        Row {
            AsyncImage(
            model = imageUrl,
            contentDescription = "${message.isBot} avatar",
            modifier = Modifier
                .clip(CircleShape)
                .size(42.dp)
                .clickable { onAvatarClick() },
            contentScale = androidx.compose.ui.layout.ContentScale.FillHeight,
            alignment = Alignment.Center,
            placeholder = painterResource(R.drawable.placeholder),
            error = painterResource(R.drawable.placeholder)
        )

			Spacer(modifier = Modifier.width(8.dp))

            SelectionContainer {
                Text(
                    text = message.message, // fallback plain text
                    fontSize = fontSize,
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
internal fun UserMessageItem(message: Message, fontSize: TextUnit = 16.sp) {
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
                fontSize = fontSize,
                color = Color.White,
            )
        }
    }
}
