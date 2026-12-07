package com.example.hellocompose.ch03

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.hellocompose.ch02.Mahasiswa
import com.example.hellocompose.ui.theme.HelloComposeTheme

// Data 10 mahasiswa (data class Mahasiswa dipakai ulang dari Pertemuan 2)
val daftarStudent = listOf(
    Mahasiswa("22001", "Ali Rahman", 3.85),
    Mahasiswa("22002", "Budi Santoso", 3.20),
    Mahasiswa("22003", "Cici Lestari", 3.91),
    Mahasiswa("22004", "Dian Pratama", 2.75),
    Mahasiswa("22005", "Eka Putri", 3.62),
    Mahasiswa("22006", "Fajar Nugroho", 3.05),
    Mahasiswa("22007", "Gita Maharani", 3.48),
    Mahasiswa("22008", "Hadi Wijaya", 2.90),
    Mahasiswa("22009", "Intan Sari", 3.77),
    Mahasiswa("22010", "Joko Susilo", 3.33),
)

// Kategori IPK, dipisah dari UI supaya mudah dites
enum class KategoriIpk { CUMLAUDE, SANGAT_MEMUASKAN, MEMUASKAN }

fun kategoriIpk(ipk: Double): KategoriIpk = when {
    ipk >= 3.5 -> KategoriIpk.CUMLAUDE
    ipk >= 3.0 -> KategoriIpk.SANGAT_MEMUASKAN
    else -> KategoriIpk.MEMUASKAN
}

// Warna diambil dari token tema (bukan hardcode), jadi ikut light/dark mode
@Composable
fun warnaIpk(ipk: Double): Color = when (kategoriIpk(ipk)) {
    KategoriIpk.CUMLAUDE -> MaterialTheme.colorScheme.primary
    KategoriIpk.SANGAT_MEMUASKAN -> MaterialTheme.colorScheme.tertiary
    KategoriIpk.MEMUASKAN -> MaterialTheme.colorScheme.error
}

@Composable
fun StudentListScreen(
    students: List<Mahasiswa>,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Header
        item {
            Text(
                "Daftar Mahasiswa",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }
        // key = nim: identitas unik tiap item untuk rekonsiliasi saat list berubah
        items(students, key = { it.nim }) { student ->
            StudentCard(student)
        }
        // Footer
        item {
            Text(
                "Total: ${students.size} mahasiswa",
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
fun StudentCard(student: Mahasiswa, modifier: Modifier = Modifier) {
    ElevatedCard(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(student.nama, style = MaterialTheme.typography.bodyLarge)
                Text(
                    student.nim,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                "%.2f".format(student.ipk),
                style = MaterialTheme.typography.titleMedium,
                color = warnaIpk(student.ipk)
            )
        }
    }
}

@Preview(name = "Light Mode", showBackground = true)
@Preview(name = "Dark Mode", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun StudentListScreenPreview() {
    HelloComposeTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            StudentListScreen(students = daftarStudent)
        }
    }
}

@Preview(name = "Card Light", showBackground = true)
@Preview(name = "Card Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun StudentCardPreview() {
    HelloComposeTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            StudentCard(daftarStudent.first(), modifier = Modifier.padding(16.dp))
        }
    }
}
