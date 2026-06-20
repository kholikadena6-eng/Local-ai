package com.example.ui.screens.models

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class ModelItem(
    val name: String,
    val size: String,
    val isDownloaded: Boolean,
    val tpsResult: Double? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModelsScreen() {
    var searchQuery by remember { mutableStateOf("") }
    var allModels by remember {
        mutableStateOf(
            listOf(
                ModelItem("Llama-3-8B-Instruct-Q4.gguf", "4.7 GB", true),
                ModelItem("Phi-3-Mini-4K-Instruct-q4.gguf", "2.4 GB", false),
                ModelItem("Mistral-7B-Instruct-v0.2.Q4_K_M.gguf", "4.1 GB", false),
                ModelItem("Gemma-2b-it-q4.gguf", "1.6 GB", false),
                ModelItem("Qwen1.5-1.8B-Chat-Q4_K_M.gguf", "1.2 GB", false),
                ModelItem("Qwen1.5-7B-Chat-Q4_K_M.gguf", "4.4 GB", false),
                ModelItem("TinyLlama-1.1B-Chat-v1.0.Q4_K_M.gguf", "680 MB", false),
                ModelItem("Llama-2-7b-chat.Q4_K_M.gguf", "4.1 GB", false),
                ModelItem("stablelm-zephyr-3b.q4_k_m.gguf", "1.7 GB", false),
                ModelItem("openchat-3.5-0106.Q4_K_M.gguf", "4.4 GB", false),
                ModelItem("neural-chat-7b-v3-1.Q4_K_M.gguf", "4.1 GB", false),
                ModelItem("starling-lm-7b-alpha.Q4_K_M.gguf", "4.4 GB", false),
                ModelItem("yi-34b-chat.Q4_K_M.gguf", "20.2 GB", false)
            )
        )
    }
    
    val models = allModels.filter { it.name.contains(searchQuery, ignoreCase = true) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Model Library", fontWeight = FontWeight.Bold) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                placeholder = { Text("Search Hugging Face...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true
            )

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(models) { model ->
                    ModelCard(
                        model = model,
                        onUpdateTps = { tps ->
                            allModels = allModels.map { 
                                if (it.name == model.name) it.copy(tpsResult = tps) else it 
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ModelCard(model: ModelItem, onUpdateTps: (Double) -> Unit) {
    val coroutineScope = rememberCoroutineScope()
    var isTesting by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(model.name, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(model.size, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    
                    if (model.tpsResult != null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Speed,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                String.format("%.1f tokens/sec", model.tpsResult),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.End
            ) {
                if (model.isDownloaded) {
                    OutlinedButton(
                        onClick = {
                            isTesting = true
                            coroutineScope.launch {
                                // Simulate generating 100 tokens
                                delay(2000) 
                                val simulatedTps = 15.0 + Math.random() * 18.0
                                onUpdateTps(simulatedTps)
                                isTesting = false
                            }
                        },
                        enabled = !isTesting,
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        if (isTesting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Testing...")
                        } else {
                            Text("Benchmark Speed")
                        }
                    }
                    Button(onClick = { /* TODO: Set Active */ }) {
                        Text("Active")
                    }
                } else {
                    FilledTonalButton(onClick = { /* TODO: Download */ }) {
                        Icon(Icons.Default.Download, contentDescription = "Download", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Download")
                    }
                }
            }
        }
    }
}
