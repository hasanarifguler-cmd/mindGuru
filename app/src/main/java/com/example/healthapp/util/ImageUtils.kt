package com.example.healthapp.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import java.io.ByteArrayOutputStream
import androidx.core.graphics.scale

// Seçilen fotoğrafı 400 px genişliğe küçültüp JPEG %70 Base64 metnine çevirir.
// Firestore belge sınırı (1 MB) aşılmasın diye küçültme şarttır.
fun uriToBase64(context: Context, uri: Uri, maxWidth: Int = 400): String? = try {
    val original = context.contentResolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it)
    } ?: return null

    val scale = if (original.width > maxWidth) maxWidth.toFloat() / original.width else 1f
    val resized =
        original.scale((original.width * scale).toInt(), (original.height * scale).toInt())
    val out = ByteArrayOutputStream()
    resized.compress(Bitmap.CompressFormat.JPEG, 70, out)
    Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
} catch (e: Exception) {
    null
}