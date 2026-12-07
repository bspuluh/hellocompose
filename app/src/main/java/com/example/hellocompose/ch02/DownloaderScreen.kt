package com.example.hellocompose.ch02

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Coroutine Demo (Pertemuan 2, section 2.10)
@Composable
fun DownloaderScreen(modifier: Modifier = Modifier) {
    var progress by remember { mutableFloatStateOf(0f) }
    var status by remember { mutableStateOf("Siap") }
    // Scope ikut lifecycle Composable: kalau layar ditutup, coroutine ikut dibatalkan
    val scope = rememberCoroutineScope()
    var job: Job? by remember { mutableStateOf(null) }
    var sedangUnduh by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = "$status (${(progress * 100).toInt()}%)",
            style = MaterialTheme.typography.bodyLarge
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = {
                    progress = 0f
                    status = "Mengunduh..."
                    sedangUnduh = true
                    job = scope.launch {
                        for (i in 1..100) {
                            delay(50) // cancellable suspension point
                            progress = i / 100f
                        }
                        status = "Selesai"
                        sedangUnduh = false
                    }
                },
                enabled = !sedangUnduh
            ) { Text("Unduh") }

            OutlinedButton(
                onClick = {
                    job?.cancel()
                    status = "Dibatalkan"
                    sedangUnduh = false
                },
                enabled = sedangUnduh
            ) { Text("Batal") }
        }
    }
}
