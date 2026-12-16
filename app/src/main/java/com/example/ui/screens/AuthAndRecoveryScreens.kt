package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CyanTactical
import com.example.ui.theme.CyberGold
import com.example.ui.theme.CyberGoldContainer
import com.example.ui.theme.EmberOrange
import com.example.ui.theme.EmberOrangeBright
import com.example.ui.theme.EmberOrangeContainer
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SlateOutline
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SlateSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.observeTapSound

@Composable
fun AuthScreen(
    isBusy: Boolean,
    authError: String?,
    signedInEmail: String?,
    openHiddenConsoleInitially: Boolean = false,
    onClearError: () -> Unit,
    onPlayerGoogleSignIn: () -> Unit,
    onCancelSignIn: () -> Unit = {},
    onHiddenConsoleSignInAndUnlock: (String) -> Unit,
    onHiddenConsoleSwitchGoogle: () -> Unit
) {
    var showHiddenConsoleDialog by rememberSaveable { mutableStateOf(openHiddenConsoleInitially) }
    var secretTapCount by remember { mutableIntStateOf(0) }
    var lastSecretTapMs by remember { mutableLongStateOf(0L) }

    LaunchedEffect(openHiddenConsoleInitially) {
        if (openHiddenConsoleInitially) {
            showHiddenConsoleDialog = true
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        // Atmospheric Esports Backdrop with subtle tactical diagonals & center glow
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF140709),
                        ObsidianBg,
                        Color(0xFF0A0507)
                    )
                )
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        EmberOrange.copy(alpha = 0.28f),
                        CrimsonAlert.copy(alpha = 0.12f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.30f),
                    radius = size.minDimension * 0.72f
                ),
                center = Offset(size.width * 0.5f, size.height * 0.30f),
                radius = size.minDimension * 0.72f
            )
            // Subtle tactical accent lines
            drawLine(
                color = CyberGold.copy(alpha = 0.08f),
                start = Offset(0f, size.height * 0.18f),
                end = Offset(size.width * 0.35f, 0f),
                strokeWidth = 2.dp.toPx()
            )
            drawLine(
                color = EmberOrange.copy(alpha = 0.10f),
                start = Offset(size.width * 0.65f, size.height),
                end = Offset(size.width, size.height * 0.80f),
                strokeWidth = 2.dp.toPx()
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Brand Eyebrow Pill (also discreet 5-tap trigger)
            Surface(
                color = EmberOrangeContainer.copy(alpha = 0.85f),
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, CyberGold.copy(alpha = 0.45f)),
                modifier = Modifier
                    .padding(top = 8.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        val now = System.currentTimeMillis()
                        secretTapCount = if (now - lastSecretTapMs <= 2500L) secretTapCount + 1 else 1
                        lastSecretTapMs = now
                        if (secretTapCount >= 5) {
                            secretTapCount = 0
                            onClearError()
                            showHiddenConsoleDialog = true
                        }
                    }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = null,
                        tint = CyberGold,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "FREE FIRE ESPORTS ARENA",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = CyberGold,
                        letterSpacing = 1.2.sp
                    )
                }
            }

            // Centerpiece Falco Logo Emblem & Unique Typography
            Column(
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth()
                    .padding(vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Soft Glow Ring + App Logo
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(164.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(160.dp)
                            .clip(RoundedCornerShape(36.dp))
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        CyberGold.copy(alpha = 0.25f),
                                        EmberOrange.copy(alpha = 0.14f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                    Image(
                        painter = painterResource(id = R.drawable.ic_falco_app_logo),
                        contentDescription = "FLCO Tournament Logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(134.dp)
                            .clip(RoundedCornerShape(30.dp))
                            .border(
                                width = 2.dp,
                                brush = Brush.linearGradient(
                                    colors = listOf(CyberGold, EmberOrange, CrimsonAlert)
                                ),
                                shape = RoundedCornerShape(30.dp)
                            )
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "FLCO TOURNAMENT",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary,
                    letterSpacing = 1.5.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .width(72.dp)
                        .height(3.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(EmberOrange, CyberGold, EmberOrange)
                            )
                        )
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "গেম খেলো, টুর্নামেন্ট জেতো, পুরস্কার নাও",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = CyberGold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "প্রতিদিন কাস্টম রুম ম্যাচ • লাইভ স্কোর ও তাৎক্ষণিক পেমেন্ট",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf("SOLO", "DUO", "SQUAD", "CS 4v4").forEach { tag ->
                        Surface(
                            color = SlateSurface.copy(alpha = 0.85f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, SlateOutline.copy(alpha = 0.8f))
                        ) {
                            Text(
                                text = tag,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = CyanTactical,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            // Bottom Action Dock with Continue with Google Button
            Column(
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AuthErrorBanner(if (showHiddenConsoleDialog) null else authError)

                Button(
                    onClick = onPlayerGoogleSignIn,
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = EmberOrange),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("google_signin_button")
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = TextPrimary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color.White),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "G",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp,
                                color = Color(0xFFDB4437)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Continue with Google",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }
                }

                AnimatedVisibility(visible = isBusy) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Google অ্যাকাউন্টে কানেক্ট হচ্ছে...",
                            style = MaterialTheme.typography.labelMedium,
                            color = CyberGold
                        )
                        TextButton(
                            onClick = onCancelSignIn,
                            modifier = Modifier.testTag("google_signin_reset_button")
                        ) {
                            Text("Cancel / Retry", color = EmberOrangeBright)
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.SportsEsports,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "১ ট্যাপে নিরাপদ গুগল লগইন • কোনো পাসওয়ার্ডের ঝামেলা নেই",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }

    if (showHiddenConsoleDialog) {
        HiddenConsoleDialog(
            isBusy = isBusy,
            authError = authError,
            signedInEmail = signedInEmail,
            onClearError = onClearError,
            onVerifyAndUnlock = { keyInput ->
                onHiddenConsoleSignInAndUnlock(keyInput)
            },
            onSwitchGoogle = onHiddenConsoleSwitchGoogle,
            onDismiss = {
                onClearError()
                showHiddenConsoleDialog = false
            }
        )
    }
}

@Composable
private fun AuthErrorBanner(errorMessage: String?) {
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    AnimatedVisibility(visible = !errorMessage.isNullOrBlank()) {
        Surface(
            color = CrimsonContainer,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.7f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = "Error",
                    tint = CrimsonAlert,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = errorMessage.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(errorMessage.orEmpty()))
                        Toast.makeText(context, "Copied", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy error",
                        tint = CyberGold,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun HiddenConsoleDialog(
    isBusy: Boolean,
    authError: String?,
    signedInEmail: String?,
    onClearError: () -> Unit,
    onVerifyAndUnlock: (String) -> Unit,
    onSwitchGoogle: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    var securityKey by rememberSaveable { mutableStateOf("") }
    var showKey by remember { mutableStateOf(false) }
    val keyboard = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    fun submit() {
        keyboard?.hide()
        focusManager.clearFocus()
        onVerifyAndUnlock(securityKey)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.observeTapSound(),
        containerColor = SlateSurface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(EmberOrangeContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Lock, contentDescription = null, tint = EmberOrangeBright, modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text("System Console", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    Text(
                        text = "Authorized Gmail + security key required",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (!signedInEmail.isNullOrBlank()) {
                    Surface(
                        color = SlateSurfaceElevated,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, SlateOutline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("SIGNED IN GMAIL", style = MaterialTheme.typography.labelSmall, color = CyberGold)
                                Text(signedInEmail, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                            }
                            if (onSwitchGoogle != null) {
                                OutlinedButton(
                                    onClick = onSwitchGoogle,
                                    border = BorderStroke(1.dp, SlateOutline),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Switch", color = CyberGold)
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = securityKey,
                    onValueChange = {
                        securityKey = it.replace("\r", "").replace("\n", "").take(24)
                        onClearError()
                    },
                    label = { Text("Security Key", maxLines = 1) },
                    leadingIcon = { Icon(Icons.Default.Shield, contentDescription = null, tint = EmberOrange) },
                    trailingIcon = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            PasteIconButton(
                                onPaste = { pasted ->
                                    securityKey = pasted.replace("\r", "").replace("\n", "").trim().take(24)
                                    onClearError()
                                },
                                contentDescription = "Paste Security Key"
                            )
                            IconButton(onClick = { showKey = !showKey }) {
                                Icon(
                                    imageVector = if (showKey) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Toggle key visibility",
                                    tint = TextSecondary
                                )
                            }
                        }
                    },
                    visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { submit() }),
                    supportingText = {
                        Text(
                            text = if (signedInEmail.isNullOrBlank()) {
                                "Verified operator Gmail will be confirmed via Google."
                            } else {
                                "Updates apply live across all connected devices."
                            },
                            color = TextMuted
                        )
                    },
                    singleLine = true,
                    colors = flcoFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("hidden_console_key_input")
                )

                AuthErrorBanner(authError)
            }
        },
        confirmButton = {
            Button(
                onClick = { submit() },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = EmberOrange),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("hidden_console_submit_button")
            ) {
                if (isBusy) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = TextPrimary, strokeWidth = 2.dp)
                } else {
                    Text(
                        text = if (signedInEmail.isNullOrBlank()) "Continue with Google" else "Unlock Console",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}

@Composable
fun flcoFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = EmberOrange,
    unfocusedBorderColor = SlateOutline,
    focusedLabelColor = EmberOrangeBright,
    unfocusedLabelColor = TextSecondary,
    cursorColor = EmberOrangeBright,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedContainerColor = SlateSurfaceElevated,
    unfocusedContainerColor = SlateSurfaceElevated
)
