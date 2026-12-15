package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import coil.request.ImageRequest
import java.io.ByteArrayOutputStream
import kotlin.math.max
import kotlin.math.roundToInt

fun encodePickedImageToBase64(context: Context, uri: Uri): Result<String> {
    return runCatching {
        val resolver = context.contentResolver

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, bounds)
        } ?: error("Could not read selected image.")

        val srcWidth = bounds.outWidth
        val srcHeight = bounds.outHeight
        if (srcWidth <= 0 || srcHeight <= 0) {
            error("Selected file is not a valid image.")
        }

        val maxW = 960
        val maxH = 540
        var sampleSize = 1
        while ((srcWidth / sampleSize) > maxW * 2 || (srcHeight / sampleSize) > maxH * 2) {
            sampleSize *= 2
        }

        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val rawBitmap = resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        } ?: error("Could not decode selected image.")

        val scale = minOf(
            maxW.toFloat() / rawBitmap.width.toFloat(),
            maxH.toFloat() / rawBitmap.height.toFloat(),
            1f
        )
        val finalBitmap = if (scale < 0.99f) {
            val targetW = max(1, (rawBitmap.width * scale).roundToInt())
            val targetH = max(1, (rawBitmap.height * scale).roundToInt())
            Bitmap.createScaledBitmap(rawBitmap, targetW, targetH, true).also {
                if (it !== rawBitmap) rawBitmap.recycle()
            }
        } else {
            rawBitmap
        }

        val baos = ByteArrayOutputStream()
        var quality = 84
        var compressed: ByteArray
        do {
            baos.reset()
            finalBitmap.compress(Bitmap.CompressFormat.JPEG, quality, baos)
            compressed = baos.toByteArray()
            quality -= 10
        } while (compressed.size > 210_000 && quality >= 34)

        finalBitmap.recycle()
        if (compressed.size > 280_000) {
            error("Image is too large even after compression. Please pick a smaller image.")
        }
        Base64.encodeToString(compressed, Base64.NO_WRAP)
    }
}

fun decodeBase64ImageBitmap(base64: String): ImageBitmap? {
    if (base64.isBlank()) return null
    return runCatching {
        val bytes = Base64.decode(base64, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
    }.getOrNull()
}

@Composable
fun PromoBannerImage(
    imageBase64: String,
    imageUrl: String,
    @DrawableRes fallbackRes: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val decodedBitmap = remember(imageBase64) {
        decodeBase64ImageBitmap(imageBase64)
    }

    when {
        decodedBitmap != null -> {
            Image(
                bitmap = decodedBitmap,
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = modifier
            )
        }
        imageUrl.isNotBlank() -> {
            val context = LocalContext.current
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(imageUrl.trim())
                    .crossfade(true)
                    .build(),
                placeholder = painterResource(id = fallbackRes),
                error = painterResource(id = fallbackRes),
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = modifier
            )
        }
        else -> {
            Image(
                painter = painterResource(id = fallbackRes),
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = modifier
            )
        }
    }
}

fun openExternalAdUrl(context: Context, rawUrl: String) {
    val trimmed = rawUrl.trim()
    if (trimmed.isEmpty()) return
    val normalized = if (
        trimmed.startsWith("http://", ignoreCase = true) ||
        trimmed.startsWith("https://", ignoreCase = true)
    ) {
        trimmed
    } else {
        "https://$trimmed"
    }
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(normalized)))
    }.onFailure {
        Toast.makeText(context, "Could not open link.", Toast.LENGTH_SHORT).show()
    }
}
