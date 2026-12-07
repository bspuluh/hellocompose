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
import androidx.compose.material3.Button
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.hellocompose.ui.theme.HelloComposeTheme

@Composable
fun RegistrasiScreen(modifier: Modifier = Modifier) {
    var nama by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var konfirmasi by rememberSaveable { mutableStateOf("") }
    var pesanSukses by rememberSaveable { mutableStateOf<String?>(null) }

    // derivedStateOf: Submit aktif hanya jika SEMUA field valid
    val bisaSubmit by remember {
        derivedStateOf { formValid(nama, email, password, konfirmasi) }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Form Registrasi", style = MaterialTheme.typography.headlineSmall)

        // Error baru ditampilkan setelah field mulai diisi, supaya form kosong tidak langsung merah
        FieldInput(
            nilai = nama,
            onNilaiBerubah = { nama = it; pesanSukses = null },
            label = "Nama",
            error = if (nama.isNotEmpty()) errorNama(nama) else null,
            keyboardType = KeyboardType.Text
        )
        FieldInput(
            nilai = email,
            onNilaiBerubah = { email = it; pesanSukses = null },
            label = "Email",
            error = if (email.isNotEmpty()) errorEmail(email) else null,
            keyboardType = KeyboardType.Email
        )
        FieldInput(
            nilai = password,
            onNilaiBerubah = { password = it; pesanSukses = null },
            label = "Password",
            error = if (password.isNotEmpty()) errorPassword(password) else null,
            keyboardType = KeyboardType.Password,
            rahasia = true
        )
        FieldInput(
            nilai = konfirmasi,
            onNilaiBerubah = { konfirmasi = it; pesanSukses = null },
            label = "Konfirmasi Password",
            error = if (konfirmasi.isNotEmpty()) errorKonfirmasi(password, konfirmasi) else null,
            keyboardType = KeyboardType.Password,
            rahasia = true,
            imeAction = ImeAction.Done
        )

        Button(
            onClick = { pesanSukses = "Registrasi berhasil. Selamat datang, ${nama.trim()}!" },
            enabled = bisaSubmit,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Submit") }

        pesanSukses?.let {
            Text(it, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

// Komponen stateless (state di-hoist ke RegistrasiScreen): state turun, event naik
@Composable
private fun FieldInput(
    nilai: String,
    onNilaiBerubah: (String) -> Unit,
    label: String,
    error: String?,
    keyboardType: KeyboardType,
    rahasia: Boolean = false,
    imeAction: ImeAction = ImeAction.Next
) {
    OutlinedTextField(
        value = nilai,
        onValueChange = onNilaiBerubah,
        label = { Text(label) },
        isError = error != null,
        supportingText = { if (error != null) Text(error, color = MaterialTheme.colorScheme.error) },
        singleLine = true,
        visualTransformation = if (rahasia) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
        modifier = Modifier.fillMaxWidth()
    )
}

@Preview(name = "Light Mode", showBackground = true)
@Preview(name = "Dark Mode", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun RegistrasiScreenPreview() {
    HelloComposeTheme {
        Surface(color = MaterialTheme.colorScheme.background) { RegistrasiScreen() }
    }
}
