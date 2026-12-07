package com.example.hellocompose.ch04

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.hellocompose.ui.theme.HelloComposeTheme

private const val BERAT_AWAL = 60f
private const val TINGGI_AWAL = 165f

// Warna per kategori diambil dari token tema, jadi ikut light/dark mode
@Composable
fun warnaKategori(kategori: KategoriBmi): Color = when (kategori) {
    KategoriBmi.KURUS -> MaterialTheme.colorScheme.tertiary
    KategoriBmi.NORMAL -> MaterialTheme.colorScheme.primary
    KategoriBmi.GEMUK -> MaterialTheme.colorScheme.secondary
    KategoriBmi.OBESITAS -> MaterialTheme.colorScheme.error
}

@Composable
fun BmiScreen(modifier: Modifier = Modifier) {
    // rememberSaveable: nilai tetap ada saat layar diputar
    var berat by rememberSaveable { mutableFloatStateOf(BERAT_AWAL) }
    var tinggi by rememberSaveable { mutableFloatStateOf(TINGGI_AWAL) }
    var showResult by rememberSaveable { mutableStateOf(false) }

    // derivedStateOf: hanya dihitung ulang saat berat/tinggi berubah
    val bmi by remember { derivedStateOf { hitungBmi(berat, tinggi) } }
    val kategori by remember { derivedStateOf { kategoriBmi(bmi) } }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Kalkulator BMI", style = MaterialTheme.typography.headlineSmall)

        Text("Berat: ${berat.toInt()} kg", style = MaterialTheme.typography.bodyLarge)
        Slider(
            value = berat,
            onValueChange = { berat = it },
            valueRange = 30f..150f,
            steps = 119
        )

        Text("Tinggi: ${tinggi.toInt()} cm", style = MaterialTheme.typography.bodyLarge)
        Slider(
            value = tinggi,
            onValueChange = { tinggi = it },
            valueRange = 100f..220f,
            steps = 119
        )

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = { showResult = true }) { Text("Hitung") }
            OutlinedButton(onClick = {
                berat = BERAT_AWAL
                tinggi = TINGGI_AWAL
                showResult = false
            }) { Text("Reset") }
        }

        AnimatedVisibility(
            visible = showResult,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            HasilBmi(bmi = bmi, kategori = kategori)
        }

        TabelInterpretasiBmi(kategoriAktif = if (showResult) kategori else null)
    }
}

@Composable
fun HasilBmi(bmi: Float, kategori: KategoriBmi) {
    val warna = warnaKategori(kategori)
    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("BMI kamu", style = MaterialTheme.typography.labelLarge)
            Text(
                "%.1f".format(bmi),
                style = MaterialTheme.typography.displaySmall,
                color = warna
            )
            Text(
                kategori.label,
                style = MaterialTheme.typography.titleLarge,
                color = warna
            )
        }
    }
}

@Composable
fun TabelInterpretasiBmi(kategoriAktif: KategoriBmi?) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            "Tabel Interpretasi BMI",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        BarisTabel("Kategori", "Rentang BMI", tebal = true, sorot = null)
        KategoriBmi.entries.forEach { k ->
            BarisTabel(
                kiri = k.label,
                kanan = k.rentang,
                tebal = k == kategoriAktif,
                warnaTeks = warnaKategori(k),
                // Baris kategori hasil saat ini diberi latar agar mudah dilihat
                sorot = if (k == kategoriAktif) warnaKategori(k).copy(alpha = 0.15f) else null
            )
        }
    }
}

@Composable
private fun BarisTabel(
    kiri: String,
    kanan: String,
    tebal: Boolean,
    sorot: Color?,
    warnaTeks: Color = MaterialTheme.colorScheme.onSurface
) {
    val berat = if (tebal) FontWeight.Bold else FontWeight.Normal
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(sorot ?: Color.Transparent, RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(kiri, color = warnaTeks, fontWeight = berat, modifier = Modifier.weight(1f))
        Text(kanan, fontWeight = berat, modifier = Modifier.weight(1f))
    }
}

@Preview(name = "Light Mode", showBackground = true)
@Preview(name = "Dark Mode", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun BmiScreenPreview() {
    HelloComposeTheme {
        Surface(color = MaterialTheme.colorScheme.background) { BmiScreen() }
    }
}
