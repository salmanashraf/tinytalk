package com.echopersona.persona

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import io.getstream.ai.chat.core.model.Channel
import io.getstream.ai.chat.core.model.Persona
import io.getstream.ai.chat.core.navigation.AppComposeNavigator
import kotlinx.serialization.json.Json
import java.net.URLEncoder

@Composable
fun CreatePersonaScreen(
    navigator: AppComposeNavigator<String>,
    viewModel: PersonaViewModel = hiltViewModel()
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var personality by remember { mutableStateOf("") }
    var greeting by remember { mutableStateOf("") }

    Column(modifier = Modifier
        .fillMaxSize()
        .padding(16.dp)) {

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Name") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Description") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = personality,
            onValueChange = { personality = it },
            label = { Text("Personality Traits") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = greeting,
            onValueChange = { greeting = it },
            label = { Text("Initial Greeting") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                val persona = Persona(
                    name = name,
                    description = description,
                    personality = personality,
                    greeting = greeting
                )
                viewModel.savePersona(persona)

                val channel = Channel(
                    id = persona.id,
                    name = persona.name,
                    description = persona.description,
                    greeting = persona.greeting
                )

                val encoded = URLEncoder.encode(Json.encodeToString(channel), "UTF-8")
                navigator.navigate("messages/0/$encoded")
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Create Persona")
        }
    }
}
