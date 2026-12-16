package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.RegistrationEntity
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.util.FlcoSoundEffects
import com.example.util.observeTapSound
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class ConfettiSpec(
    val angleDeg: Float,
    val distanceFactor: Float,
    val sizeDp: Float,
    val rotationDeg: Float,
    val color: Color,
    val isCircle: Boolean
)

@Composable
fun GameJoinedSuccessDialog(
    registration: RegistrationEntity,
    onDismiss: () -> Unit
) {
    val badgeScale = remember(registration.id) { Animatable(0.45f) }
    val confettiBurst = remember(registration.id) { Animatable(0.15f) }

    LaunchedEffect(registration.id) {
        FlcoSoundEffects.playSuccess()
        launch {
            badgeScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
        launch {
            confettiBurst.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing)
            )
        }
        delay(2800L)
        onDismiss()
    }

    val confettiSpecs = remember {
        val palette = listOf(
            Color(0xFF00BFA5),
            Color(0xFF26A69A),
            Color(0xFF4DD0E1),
            Color(0xFF1DE9B6),
            Color(0xFF80CBC4)
        )
        List(26) { index ->
            ConfettiSpec(
                angleDeg = (index * 360f / 26f) + ((index % 3) * 7f),
                distanceFactor = 0.58f + ((index % 5) * 0.10f),
                sizeDp = 4f + (index % 4) * 1.6f,
                rotationDeg = (index * 37f) % 360f,
                color = palette[index % palette.size],
                isCircle = index % 3 == 0
            )
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .observeTapSound()
                .background(Color.Black.copy(alpha = 0.55f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(horizontal = 28.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(24.dp),
                shadowElevation = 18.dp,
                modifier = Modifier
                    .widthIn(max = 330.dp)
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss
                    )
                    .testTag("game_joined_success_dialog")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 30.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // Celebratory Confetti Burst + Teal Checkmark Badge
                    Box(
                        modifier = Modifier.size(144.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val center = Offset(size.width / 2f, size.height / 2f)
                            val maxRadius = size.minDimension / 2f
                            val progress = confettiBurst.value

                            // Decorative curved celebration arcs
                            drawArc(
                                color = Color(0xFF1DE9B6).copy(alpha = 0.85f),
                                startAngle = -110f,
                                sweepAngle = 65f,
                                useCenter = false,
                                topLeft = Offset(center.x - maxRadius * 0.58f, center.y - maxRadius * 0.58f),
                                size = Size(maxRadius * 1.16f, maxRadius * 1.16f),
                                style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = Color(0xFF4DD0E1).copy(alpha = 0.85f),
                                startAngle = 75f,
                                sweepAngle = 55f,
                                useCenter = false,
                                topLeft = Offset(center.x - maxRadius * 0.58f, center.y - maxRadius * 0.58f),
                                size = Size(maxRadius * 1.16f, maxRadius * 1.16f),
                                style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                            )

                            confettiSpecs.forEach { spec ->
                                val rad = spec.angleDeg * (PI / 180.0)
                                val dist = maxRadius * spec.distanceFactor * progress
                                val px = center.x + (cos(rad) * dist).toFloat()
                                val py = center.y + (sin(rad) * dist).toFloat()
                                val sPx = spec.sizeDp.dp.toPx()

                                if (spec.isCircle) {
                                    drawCircle(
                                        color = spec.color,
                                        radius = sPx * 0.5f,
                                        center = Offset(px, py)
                                    )
                                } else {
                                    rotate(degrees = spec.rotationDeg + (progress * 45f), pivot = Offset(px, py)) {
                                        drawRect(
                                            color = spec.color,
                                            topLeft = Offset(px - sPx * 0.55f, py - sPx * 0.35f),
                                            size = Size(sPx * 1.1f, sPx * 0.7f)
                                        )
                                    }
                                }
                            }
                        }

                        // Soft outer ring + solid teal inner circle + white check
                        Box(
                            modifier = Modifier
                                .scale(badgeScale.value)
                                .size(84.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF009688).copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(62.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF00897B)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Success",
                                    tint = Color.White,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Success!",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E242B),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Game joined successfully!",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color(0xFF4B535E),
                        textAlign = TextAlign.Center
                    )

                    if (registration.teamShortName.isNotBlank() || registration.teamFullName.isNotBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            color = Color(0xFFFFF8E1),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "[${registration.teamShortName}] ${registration.teamFullName}".trim(),
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFFB45309),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                    }

                    if (registration.slotNumber > 0) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            color = Color(0xFFE0F2F1),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = if (registration.teamSize > 1) {
                                    "Team Slot #${registration.slotNumber} • ${registration.teamSize} Players"
                                } else {
                                    "Slot #${registration.slotNumber}"
                                },
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFF00695C),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
