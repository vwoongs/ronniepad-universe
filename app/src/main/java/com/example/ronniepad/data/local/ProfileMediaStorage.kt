package com.example.ronniepad.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.File
import java.io.FileOutputStream

object ProfileMediaStorage {
    private const val DIR_NAME = "profile_media"
    private const val TAG = "ProfileMediaStorage"

    fun copyPickerUriToInternal(context: Context, uri: Uri, prefix: String): String? {
        return try {
            val dir = File(context.filesDir, DIR_NAME).apply { if (!exists()) mkdirs() }
            val fileName = "${prefix}_${System.currentTimeMillis()}.jpg"
            val dest = File(dir, fileName)
            context.contentResolver.openInputStream(uri)?.use { input ->
                val raw = BitmapFactory.decodeStream(input) ?: return null
                val maxDim = when (prefix) {
                    "app_bg" -> 1440
                    "banner" -> 1080
                    "journal" -> 960
                    else -> 512
                }
                val scaled = scaleBitmapIfNeeded(raw, maxDim)
                FileOutputStream(dest).use { out ->
                    scaled.compress(Bitmap.CompressFormat.JPEG, 88, out)
                }
                if (scaled !== raw) scaled.recycle()
                raw.recycle()
            } ?: return null
            fileName
        } catch (e: Exception) {
            Log.e(TAG, "Failed saving picked media", e)
            null
        }
    }

    fun loadLocalBitmap(context: Context, fileName: String): ImageBitmap? {
        if (fileName.isBlank()) return null
        val safeName = File(fileName).name
        val file = File(File(context.filesDir, DIR_NAME), safeName)
        if (!file.exists()) return null
        return try {
            BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap()
        } catch (e: Exception) {
            Log.w(TAG, "Failed decoding local image: $safeName", e)
            null
        }
    }

    private fun scaleBitmapIfNeeded(bitmap: Bitmap, maxDim: Int): Bitmap {
        val w = bitmap.width
        val h = bitmap.height
        if (w <= maxDim && h <= maxDim) return bitmap
        val ratio = if (w >= h) maxDim.toFloat() / w else maxDim.toFloat() / h
        return Bitmap.createScaledBitmap(
            bitmap,
            (w * ratio).toInt().coerceAtLeast(1),
            (h * ratio).toInt().coerceAtLeast(1),
            true
        )
    }
}
