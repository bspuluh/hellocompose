package com.example.ch09.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

// Buka URL di browser. Jika tidak ada aplikasi yang bisa membukanya, beri tahu pengguna.
fun Context.openUrl(url: String) {
    try {
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(this, "Tidak ada browser untuk membuka tautan ini", Toast.LENGTH_SHORT).show()
    }
}
