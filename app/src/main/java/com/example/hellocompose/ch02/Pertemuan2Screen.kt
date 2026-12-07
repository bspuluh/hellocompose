package com.example.hellocompose.ch02

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.hellocompose.ui.theme.HelloComposeTheme

@Composable
fun Pertemuan2Screen(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Latihan Collections", style = MaterialTheme.typography.headlineSmall)
            MahasiswaSection()

            HorizontalDivider()

            Text("Coroutine Demo", style = MaterialTheme.typography.headlineSmall)
            DownloaderScreen()
        }
    }
}

@Composable
fun MahasiswaSection() {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            "Semua mahasiswa (${daftarMahasiswa.size}):",
            style = MaterialTheme.typography.titleSmall
        )
        daftarMahasiswa.forEach { Text("${it.nim} · ${it.nama} · ${it.ipk}") }

        Text(
            "IPK >= 3.5, urut nama:",
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.padding(top = 8.dp)
        )
        // when exhaustive: tidak perlu else karena Hasil adalah sealed interface
        when (val hasil = cariCumlaude(daftarMahasiswa)) {
            is Hasil.Success -> hasil.data.forEach { Text("${it.nama}: ${it.ipk}") }
            is Hasil.Error -> Text(hasil.message, color = MaterialTheme.colorScheme.error)
        }
    }
}

@Preview(name = "Light Mode", showBackground = true)
@Preview(name = "Dark Mode", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun Pertemuan2ScreenPreview() {
    HelloComposeTheme {
        Pertemuan2Screen()
    }
}
