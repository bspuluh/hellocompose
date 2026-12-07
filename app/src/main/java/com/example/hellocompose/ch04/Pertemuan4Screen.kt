package com.example.hellocompose.ch04

import android.content.res.Configuration
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.hellocompose.ui.theme.HelloComposeTheme

// Layar utama Pertemuan 4: tab BMI, Suhu, dan Registrasi
@Composable
fun Pertemuan4Screen(modifier: Modifier = Modifier) {
    var tabTerpilih by rememberSaveable { mutableIntStateOf(0) }
    val judulTab = listOf("BMI", "Suhu", "Registrasi")

    Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            PrimaryTabRow(selectedTabIndex = tabTerpilih) {
                judulTab.forEachIndexed { index, judul ->
                    Tab(
                        selected = tabTerpilih == index,
                        onClick = { tabTerpilih = index },
                        text = { Text(judul) }
                    )
                }
            }
            Surface(color = MaterialTheme.colorScheme.background) {
                when (tabTerpilih) {
                    0 -> BmiScreen()
                    1 -> SuhuScreen()
                    else -> RegistrasiScreen()
                }
            }
        }
    }
}

@Preview(name = "Light Mode", showBackground = true)
@Preview(name = "Dark Mode", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun Pertemuan4ScreenPreview() {
    HelloComposeTheme { Pertemuan4Screen() }
}
