package com.example.ch12.data.photo

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import com.example.ch12.util.PROFILE_PHOTO_QUALITY
import com.example.ch12.util.PROFILE_PHOTO_SIZE
import com.example.ch12.util.calculateInSampleSize
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.InputStream
import javax.inject.Inject

// Foto 4000x3000 -> JPEG persegi 400x400, sekitar 30-60 KB
class AndroidImageCompressor @Inject constructor(
    @ApplicationContext private val context: Context
) : ImageCompressor {

    // Decode dan kompres JPEG adalah kerja CPU + I/O: jangan di main thread
    override suspend fun compress(uri: String): CompressedImage = withContext(Dispatchers.Default) {
        val source = Uri.parse(uri)

        // T4.2 langkah 1: baca ukurannya saja, tanpa memuat piksel ke memori
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        open(source).use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            throw ImageDecodeException("Berkas yang dipilih bukan gambar.")
        }

        // Langkah 2: dekode versi yang sudah diperkecil (stream BARU).
        // Foto 4000x3000 -> inSampleSize 4 -> 1000x750: ~3 MB, bukan ~46 MB.
        val options = BitmapFactory.Options().apply {
            inSampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, PROFILE_PHOTO_SIZE)
        }
        val sampled = open(source).use { BitmapFactory.decodeStream(it, null, options) }
            ?: throw ImageDecodeException("Gambar tidak dapat didekode.")

        // Langkah 3: perkecil hingga sisi terpanjang 400 px dan putar sesuai EXIF.
        // TODO [T6.2] (Tantangan, belum dikerjakan) pakai centerSquare(...) agar hasilnya persegi.
        val side = maxOf(sampled.width, sampled.height)
        val matrix = Matrix().apply {
            val scale = minOf(1f, PROFILE_PHOTO_SIZE.toFloat() / side)
            postScale(scale, scale)
            postRotate(readRotation(source).toFloat())
        }
        val result = Bitmap.createBitmap(sampled, 0, 0, sampled.width, sampled.height, matrix, true)

        // Langkah 4: JPEG kualitas 80
        val bytes = ByteArrayOutputStream().use { out ->
            result.compress(Bitmap.CompressFormat.JPEG, PROFILE_PHOTO_QUALITY, out)
            out.toByteArray()
        }

        // Langkah 5: lepas memori bitmap segera
        val width = result.width
        val height = result.height
        if (result !== sampled) sampled.recycle()
        result.recycle()
        CompressedImage(bytes, bounds.outWidth, bounds.outHeight, width, height)
    }

    // content:// (Photo Picker) maupun file:// (CameraX) dibuka lewat ContentResolver
    private fun open(uri: Uri): InputStream =
        context.contentResolver.openInputStream(uri)
            ?: throw ImageDecodeException("Gambar tidak dapat dibuka.")

    // Kamera menyimpan piksel apa adanya + tag orientasi. BitmapFactory
    // mengabaikan tag itu, sehingga tanpa ini foto potret bisa tampil miring.
    private fun readRotation(uri: Uri): Int = runCatching {
        open(uri).use { ExifInterface(it).rotationDegrees }
    }.getOrDefault(0)
}
