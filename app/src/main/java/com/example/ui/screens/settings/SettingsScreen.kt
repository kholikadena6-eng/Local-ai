package com.example.ui.screens.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen() {
    var temperature by remember { mutableStateOf(0.7f) }
    var systemPrompt by remember { mutableStateOf("You are Kholi AI, a helpful and concise local AI assistant. Provide safe and accurate answers.") }
    var enableTTS by remember { mutableStateOf(true) }
    var selectedVoice by remember { mutableStateOf("af_bella (American Female)") }
    var showVoiceSheet by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AI Settings", fontWeight = FontWeight.Bold) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            SystemPromptSection(systemPrompt) { systemPrompt = it }
            GenerationSettings(temperature) { temperature = it }
            VoiceSettings(
                enableTTS = enableTTS,
                onEnableTTSChange = { enableTTS = it },
                selectedVoice = selectedVoice,
                onVoiceClick = { showVoiceSheet = true }
            )
        }
    }

    if (showVoiceSheet) {
        VoiceSelectionSheet(
            selectedVoice = selectedVoice,
            onVoiceSelected = {
                selectedVoice = it
                showVoiceSheet = false
            },
            onDismiss = { showVoiceSheet = false }
        )
    }
}

@Composable
fun SystemPromptSection(prompt: String, onPromptChange: (String) -> Unit) {
    Column {
        Text("System Prompt", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = prompt,
            onValueChange = onPromptChange,
            modifier = Modifier.fillMaxWidth(),
            minLines = 3,
            maxLines = 6
        )
    }
}

@Composable
fun GenerationSettings(temperature: Float, onTemperatureChange: (Float) -> Unit) {
    Column {
        Text("Generation", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(16.dp))
        
        Text("Temperature: ${String.format("%.2f", temperature)}")
        Slider(
            value = temperature,
            onValueChange = onTemperatureChange,
            valueRange = 0f..2f
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Max Tokens")
                Text("2048", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Button(onClick = { /* TODO */ }) {
                Text("Change")
            }
        }
    }
}

@Composable
fun VoiceSettings(
    enableTTS: Boolean,
    onEnableTTSChange: (Boolean) -> Unit,
    selectedVoice: String,
    onVoiceClick: () -> Unit
) {
    Column {
        Text("Voice & Speech", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(8.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Offline TTS")
                Text("Kokoro TTS Engine", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(
                checked = enableTTS,
                onCheckedChange = onEnableTTSChange
            )
        }

        if (enableTTS) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onVoiceClick)
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Active Voice Profile")
                    Text(selectedVoice, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
                Icon(Icons.Default.KeyboardArrowRight, contentDescription = "Select Voice")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceSelectionSheet(
    selectedVoice: String,
    onVoiceSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val voices = listOf(
        "af_bella (American Female)",
        "af_sarah (American Female)",
        "am_adam (American Male)",
        "am_michael (American Male)",
        "bf_emma (British Female)",
        "bm_george (British Male)"
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp)
        ) {
            Text(
                "Select Voice Profile",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
            )

            LazyColumn {
                items(voices) { voice ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onVoiceSelected(voice) }
                            .padding(horizontal = 24.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(voice, style = MaterialTheme.typography.bodyLarge)
                        if (voice == selectedVoice) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Selected",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}
