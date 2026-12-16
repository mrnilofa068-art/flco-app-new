package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.Paint
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.util.Base64
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.ui.theme.CyberGold
import com.example.ui.theme.FalcoCrimson
import com.example.ui.theme.ProBadgeBlack
import com.example.ui.theme.ProBadgeGold
import com.example.ui.theme.ProBadgeGoldBright
import com.example.ui.theme.ProBadgeGoldDeep
import com.example.ui.theme.ProBadgeRed
import com.example.ui.theme.ProBadgeRedDark
import com.example.ui.theme.SlateOutline
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SlateSurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.io.ByteArrayOutputStream
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Compact circular FALCO PRO badge styled like Free Fire competitive profile badges:
 * crimson-red, obsidian-black, and metallic gold ring with prominent "PRO" center & "FALCO" label.
 */
@Composable
fun FalcoProBadge(
    modifier: Modifier = Modifier,
    size: Dp = 20.dp
) {
    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "FALCO PRO Badge" }
    ) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f
        val r = min(w, h) / 2f

        // 1. Metallic golden outer rim
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(ProBadgeGoldBright, ProBadgeGold, ProBadgeGoldDeep, ProBadgeGoldBright),
                start = Offset(0f, 0f),
                end = Offset(w, h)
            ),
            radius = r,
            center = Offset(cx, cy)
        )

        // 2. Obsidian black inner collar
        drawCircle(
            color = ProBadgeBlack,
            radius = r * 0.88f,
            center = Offset(cx, cy)
        )

        // 3. Crimson radial arena shield core
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(ProBadgeRed, ProBadgeRedDark),
                center = Offset(cx, cy * 0.85f),
                radius = r * 0.78f
            ),
            radius = r * 0.76f,
            center = Offset(cx, cy)
        )

        // 4. Thin inner gold hairline ring
        drawCircle(
            color = ProBadgeGold.copy(alpha = 0.9f),
            radius = r * 0.74f,
            center = Offset(cx, cy),
            style = Stroke(width = max(1f, r * 0.06f))
        )

        // 5. Lower obsidian crescent ribbon for "FALCO"
        drawArc(
            color = ProBadgeBlack,
            startAngle = 22f,
            sweepAngle = 136f,
            useCenter = false,
            topLeft = Offset(cx - r * 0.72f, cy - r * 0.72f),
            size = Size(r * 1.44f, r * 1.44f),
            style = Stroke(width = r * 0.34f, cap = StrokeCap.Butt)
        )

        // 6. Top golden mini-wing accent
        val wingRadius = r * 0.56f
        val wingPath = Path().apply {
            moveTo(cx - r * 0.24f, cy - wingRadius * 0.78f)
            lineTo(cx, cy - wingRadius * 1.02f)
            lineTo(cx + r * 0.24f, cy - wingRadius * 0.78f)
        }
        drawPath(
            path = wingPath,
            color = ProBadgeGoldBright,
            style = Stroke(width = max(1.2f, r * 0.08f), cap = StrokeCap.Round)
        )

        // Side sparkle ticks
        for (angleDeg in listOf(-155.0, -25.0)) {
            val rad = Math.toRadians(angleDeg)
            val tx = cx + (r * 0.82f * cos(rad)).toFloat()
            val ty = cy + (r * 0.82f * sin(rad)).toFloat()
            drawCircle(
                color = ProBadgeGoldBright,
                radius = max(1f, r * 0.055f),
                center = Offset(tx, ty)
            )
        }

        // 7. Native crisp typography for "PRO" (center) and "FALCO" (bottom)
        val nativeCanvas = drawContext.canvas.nativeCanvas
        val proPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE
            textAlign = Paint.Align.CENTER
            textSize = r * 0.64f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            setShadowLayer(max(1f, r * 0.09f), 0f, max(0.5f, r * 0.05f), ProBadgeBlack.toArgb())
        }
        val proBaseline = cy + (proPaint.textSize * 0.22f)
        nativeCanvas.drawText("PRO", cx, proBaseline, proPaint)

        val falcoPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ProBadgeGoldBright.toArgb()
            textAlign = Paint.Align.CENTER
            textSize = r * 0.29f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            letterSpacing = 0.08f
        }
        val falcoBaseline = cy + r * 0.64f
        nativeCanvas.drawText("FALCO", cx, falcoBaseline, falcoPaint)
    }
}

@Composable
fun PlayerProfileAvatar(
    profileImageBase64: String,
    fallbackName: String,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    showProBadge: Boolean = false,
    badgeSize: Dp = (size.value * 0.42f).coerceIn(16f, 26f).dp,
    accentColor: Color = FalcoCrimson,
    @DrawableRes fallbackDrawableRes: Int? = null,
    borderColor: Color = ProBadgeGold.copy(alpha = 0.7f)
) {
    val decodedBitmap = remember(profileImageBase64) {
        decodeBase64ImageBitmap(profileImageBase64)
    }
    val initials = remember(fallbackName) {
        fallbackName.trim()
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifBlank { "FL" }
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(accentColor.copy(alpha = 0.2f))
                .border(
                    width = if (showProBadge) 2.dp else 1.2.dp,
                    color = if (showProBadge) ProBadgeGold else borderColor,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            when {
                decodedBitmap != null -> {
                    Image(
                        bitmap = decodedBitmap,
                        contentDescription = "$fallbackName profile picture",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                fallbackDrawableRes != null -> {
                    Image(
                        painter = painterResource(id = fallbackDrawableRes),
                        contentDescription = "$fallbackName avatar",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                else -> {
                    Text(
                        text = initials,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = (size.value * 0.34f).coerceIn(10f, 26f).sp,
                            fontWeight = FontWeight.Black
                        ),
                        color = TextPrimary,
                        maxLines = 1
                    )
                }
            }
        }

        if (showProBadge) {
            FalcoProBadge(
                size = badgeSize,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 2.dp, y = 2.dp)
            )
        }
    }
}

@Composable
fun PlayerNameWithProBadge(
    name: String,
    proBadgeEnabled: Boolean,
    modifier: Modifier = Modifier,
    textColor: Color = TextPrimary,
    textStyle: androidx.compose.ui.text.TextStyle = MaterialTheme.typography.titleSmall,
    badgeSize: Dp = 18.dp
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = name,
            style = textStyle,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false)
        )
        if (proBadgeEnabled) {
            FalcoProBadge(size = badgeSize)
        }
    }
}

@Composable
fun TeamCrestEmblem(
    teamShortName: String,
    teamLogoUrl: String,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp
) {
    val monogram = teamShortName.trim().uppercase().take(4).ifBlank { "TEAM" }
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(12.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(ProBadgeRedDark, ProBadgeBlack)
                )
            )
            .border(1.2.dp, ProBadgeGold.copy(alpha = 0.8f), RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (teamLogoUrl.isNotBlank()) {
            val context = LocalContext.current
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(teamLogoUrl.trim())
                    .crossfade(true)
                    .build(),
                contentDescription = "$monogram team logo",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = monogram,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Black,
                    fontSize = (size.value * 0.25f).coerceIn(8f, 13f).sp,
                    letterSpacing = 0.4.sp
                ),
                color = ProBadgeGoldBright,
                maxLines = 1
            )
        }
    }
}

fun decodeUriToEditableBitmap(context: Context, uri: Uri): Result<Bitmap> {
    return runCatching {
        val resolver = context.contentResolver
        val raw = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(resolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                val w = info.size.width
                val h = info.size.height
                val maxSide = max(w, h)
                if (maxSide > 1080) {
                    val ratio = 1080f / maxSide.toFloat()
                    decoder.setTargetSize(
                        max(1, (w * ratio).roundToInt()),
                        max(1, (h * ratio).roundToInt())
                    )
                }
            }
        } else {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
                ?: error("Could not open selected image.")
            var sampleSize = 1
            while (bounds.outWidth / sampleSize > 1200 || bounds.outHeight / sampleSize > 1200) {
                sampleSize *= 2
            }
            val opts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
                ?: error("Could not decode selected image.")
        }
        if (raw.width <= 0 || raw.height <= 0) {
            error("Selected image has invalid dimensions.")
        }
        raw
    }
}

fun cropAndEncodeAvatarBitmap(
    sourceBitmap: Bitmap,
    offsetXFraction: Float,
    offsetYFraction: Float,
    zoom: Float
): Result<String> {
    return runCatching {
        val bw = sourceBitmap.width.toFloat()
        val bh = sourceBitmap.height.toFloat()
        val baseSquare = min(bw, bh)
        val clampedZoom = zoom.coerceIn(1f, 3.5f)
        val cropSide = (baseSquare / clampedZoom).coerceAtLeast(16f)

        val maxShiftX = ((bw - cropSide) / 2f).coerceAtLeast(0f)
        val maxShiftY = ((bh - cropSide) / 2f).coerceAtLeast(0f)

        val centerX = (bw / 2f) - (offsetXFraction.coerceIn(-1f, 1f) * maxShiftX)
        val centerY = (bh / 2f) - (offsetYFraction.coerceIn(-1f, 1f) * maxShiftY)

        val left = (centerX - cropSide / 2f).coerceIn(0f, (bw - cropSide).coerceAtLeast(0f)).roundToInt()
        val top = (centerY - cropSide / 2f).coerceIn(0f, (bh - cropSide).coerceAtLeast(0f)).roundToInt()
        val sideInt = cropSide.roundToInt().coerceAtMost(min(sourceBitmap.width - left, sourceBitmap.height - top)).coerceAtLeast(1)

        val cropped = Bitmap.createBitmap(sourceBitmap, left, top, sideInt, sideInt)
        val scaled = if (cropped.width != 256 || cropped.height != 256) {
            Bitmap.createScaledBitmap(cropped, 256, 256, true).also {
                if (it !== cropped) cropped.recycle()
            }
        } else {
            cropped
        }

        val baos = ByteArrayOutputStream()
        var quality = 86
        var compressed: ByteArray
        do {
            baos.reset()
            scaled.compress(Bitmap.CompressFormat.JPEG, quality, baos)
            compressed = baos.toByteArray()
            quality -= 10
        } while (compressed.size > 110_000 && quality >= 36)

        scaled.recycle()
        if (compressed.size > 140_000) {
            error("Cropped image exceeds size limit.")
        }
        Base64.encodeToString(compressed, Base64.NO_WRAP)
    }
}

@Composable
fun ProfileAvatarCropDialog(
    sourceBitmap: Bitmap,
    hasExistingAvatar: Boolean,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onRemoveExisting: () -> Unit,
    onConfirmCroppedBase64: (String) -> Unit
) {
    val imageBitmap = remember(sourceBitmap) { sourceBitmap.asImageBitmap() }
    var zoom by remember { mutableFloatStateOf(1f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }
    var viewportSize by remember { mutableStateOf(IntSize(1, 1)) }
    var cropError by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .widthIn(max = 460.dp),
            shape = RoundedCornerShape(22.dp),
            color = SlateSurface,
            border = androidx.compose.foundation.BorderStroke(1.dp, SlateOutline.copy(alpha = 0.7f))
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Crop & Preview Avatar",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Drag to align inside the circle and adjust zoom",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    IconButton(onClick = { if (!isSaving) onDismiss() }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close cropper", tint = TextSecondary)
                    }
                }

                // Interactive circular cropper viewport
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(ProBadgeBlack)
                        .onSizeChanged { viewportSize = it }
                        .pointerInput(zoom) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                val maxDrag = (min(viewportSize.width, viewportSize.height) * 0.45f) * zoom
                                offsetX = (offsetX + dragAmount.x).coerceIn(-maxDrag, maxDrag)
                                offsetY = (offsetY + dragAmount.y).coerceIn(-maxDrag, maxDrag)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        bitmap = imageBitmap,
                        contentDescription = "Avatar crop preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(
                                scaleX = zoom,
                                scaleY = zoom,
                                translationX = offsetX,
                                translationY = offsetY
                            )
                    )

                    // Circular guide mask
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val side = min(size.width, size.height)
                        val r = side * 0.44f
                        val cx = size.width / 2f
                        val cy = size.height / 2f

                        drawCircle(
                            color = ProBadgeGoldBright,
                            radius = r,
                            center = Offset(cx, cy),
                            style = Stroke(width = 3.dp.toPx())
                        )
                        drawCircle(
                            color = Color.Black.copy(alpha = 0.45f),
                            radius = side * 0.72f,
                            center = Offset(cx, cy),
                            style = Stroke(width = side * 0.56f)
                        )
                    }
                }

                // Zoom Slider + Reset
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.ZoomIn, contentDescription = "Zoom", tint = CyberGold, modifier = Modifier.size(20.dp))
                    Slider(
                        value = zoom,
                        onValueChange = { zoom = it },
                        valueRange = 1f..3.2f,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("avatar_zoom_slider"),
                        colors = SliderDefaults.colors(
                            thumbColor = CyberGold,
                            activeTrackColor = FalcoCrimson
                        )
                    )
                    IconButton(
                        onClick = {
                            zoom = 1f
                            offsetX = 0f
                            offsetY = 0f
                        }
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Reset crop", tint = TextSecondary)
                    }
                }

                if (cropError != null) {
                    Text(
                        text = cropError.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = FalcoCrimson
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (hasExistingAvatar) {
                        OutlinedButton(
                            onClick = onRemoveExisting,
                            enabled = !isSaving,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("remove_avatar_in_crop_button"),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = FalcoCrimson)
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Remove")
                        }
                    } else {
                        OutlinedButton(
                            onClick = onDismiss,
                            enabled = !isSaving,
                            modifier = Modifier.height(48.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary)
                        ) {
                            Text("Cancel")
                        }
                    }

                    Button(
                        onClick = {
                            val normDenom = (min(viewportSize.width, viewportSize.height) * 0.45f * zoom).coerceAtLeast(1f)
                            val fx = (offsetX / normDenom).coerceIn(-1f, 1f)
                            val fy = (offsetY / normDenom).coerceIn(-1f, 1f)
                            cropAndEncodeAvatarBitmap(
                                sourceBitmap = sourceBitmap,
                                offsetXFraction = fx,
                                offsetYFraction = fy,
                                zoom = zoom
                            ).onSuccess { base64 ->
                                cropError = null
                                onConfirmCroppedBase64(base64)
                            }.onFailure { err ->
                                cropError = err.message ?: "Failed to process image."
                            }
                        },
                        enabled = !isSaving,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("save_cropped_avatar_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = FalcoCrimson,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isSaving) "Saving..." else "Save Avatar", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
