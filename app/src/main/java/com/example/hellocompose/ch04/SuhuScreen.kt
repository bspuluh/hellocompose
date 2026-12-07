package com.example.hellocompose.ch04

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.hellocompose.ui.theme.HelloComposeTheme

@Composable
fun SuhuScreen(modifier: Modifier = Modifier) {
    // Single source of truth: hanya simpan field yang terakhir diketik + teksnya
    var skalaSumber by rememberSaveable { mutableStateOf(Skala.CELSIUS) }
    var teksSumber by rememberSaveable { mutableStateOf("") }

    // derivedStateOf: nilai Celsius dihitung dari input, lalu dipakai semua field
    val celsius by remember {
        derivedStateOf { parseAngka(teksSumber)?.let { keCelsius(it, skalaSumber) } }
    }
    val pesanError by remember {
        derivedStateOf {
            when {
                teksSumber.isBlank() -> null
                parseAngka(teksSumber) == null -> "Masukkan angka yang valid"
                celsius!! < NOL_MUTLAK_CELSIUS -> "Di bawah nol mutlak (0 K)"
                else -> null
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Konversi Suhu", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Isi salah satu kolom, kolom lain terisi otomatis.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Skala.entries.forEach { skala ->
            val adalahSumber = skala == skalaSumber
            // Field sumber menampilkan teks apa adanya; field lain menampilkan hasil konversi
            val nilaiTampil = when {
                adalahSumber -> teksSumber
                pesanError != null -> ""
                else -> celsius?.let { formatAngka(dariCelsius(it, skala)) } ?: ""
            }
            OutlinedTextField(
                value = nilaiTampil,
                onValueChange = { baru ->
                    skalaSumber = skala
                    teksSumber = baru
                },
                label = { Text("${skala.label} (${skala.simbol})") },
                isError = adalahSumber && pesanError != null,
                supportingText = {
                    if (adalahSumber && pesanError != null) {
                        Text(pesanError!!, color = MaterialTheme.colorScheme.error)
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Preview(name = "Light Mode", showBackground = true)
@Preview(name = "Dark Mode", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun SuhuScreenPreview() {
    HelloComposeTheme {
        Surface(color = MaterialTheme.colorScheme.background) { SuhuScreen() }
    }
}
