package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.PromoBannerEntity
import com.example.data.local.PromoPlacement
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CyberGold
import com.example.ui.theme.CyberGoldContainer
import com.example.ui.theme.CyanTactical
import com.example.ui.theme.EmberOrange
import com.example.ui.theme.EmberOrangeBright
import com.example.ui.theme.EmberOrangeContainer
import com.example.ui.theme.InkDark
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonEmeraldContainer
import com.example.ui.theme.SlateOutline
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SlateSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.PromoBannerImage
import com.example.util.encodePickedImageToBase64
import com.example.util.observeTapSound
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private data class AdActionOption(
    val key: String,
    val label: String
)

private val adActionOptions = listOf(
    AdActionOption("matches", "Matches"),
    AdActionOption("live", "Live"),
    AdActionOption("refer", "Refer & Earn"),
    AdActionOption("payments", "Wallet"),
    AdActionOption("support", "Support"),
    AdActionOption("url", "External Ad Link"),
    AdActionOption("none", "View Only")
)

private fun placementDisplayLabel(placement: String): String = when (placement) {
    PromoPlacement.WELCOME -> "Welcome Popup (Login)"
    PromoPlacement.BOTH -> "Welcome + Home Slider"
    else -> "Home Auto Slider"
}

private fun actionDisplayLabel(actionKey: String): String =
    adActionOptions.firstOrNull { it.key == actionKey }?.label ?: "Matches"

@Composable
fun AdminPromoAdsTab(
    promoBanners: List<PromoBannerEntity>,
    onSavePromoBanner: (String?, String, String, String, String, String, String, String, String, Boolean, Int) -> Unit,
    onTogglePromoBannerActive: (String, Boolean) -> Unit,
    onDeletePromoBanner: (String) -> Unit
) {
    var editorTarget by remember { mutableStateOf<PromoBannerEntity?>(null) }
    var showCreateEditor by remember { mutableStateOf(false) }
    var deleteConfirmTarget by remember { mutableStateOf<PromoBannerEntity?>(null) }
    var filterPlacement by remember { mutableStateOf("ALL") }

    val activeCount = remember(promoBanners) { promoBanners.count { it.active } }
    val welcomeCount = remember(promoBanners) {
        promoBanners.count { it.active && (it.placement == PromoPlacement.WELCOME || it.placement == PromoPlacement.BOTH) }
    }
    val homeCount = remember(promoBanners) {
        promoBanners.count { it.active && (it.placement == PromoPlacement.HOME || it.placement == PromoPlacement.BOTH) }
    }

    val filteredBanners = remember(promoBanners, filterPlacement) {
        when (filterPlacement) {
            PromoPlacement.WELCOME -> promoBanners.filter {
                it.placement == PromoPlacement.WELCOME || it.placement == PromoPlacement.BOTH
            }
            PromoPlacement.HOME -> promoBanners.filter {
                it.placement == PromoPlacement.HOME || it.placement == PromoPlacement.BOTH
            }
            else -> promoBanners
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricBox("TOTAL", "${promoBanners.size}", CyanTactical, Modifier.weight(1f))
                MetricBox("ACTIVE", "$activeCount", NeonEmerald, Modifier.weight(1f))
                MetricBox("WELCOME", "$welcomeCount", CyberGold, Modifier.weight(1f))
                MetricBox("HOME", "$homeCount", EmberOrangeBright, Modifier.weight(1f))
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, CyberGold.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            color = CyberGoldContainer,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Campaign,
                                contentDescription = "Ads & Banners",
                                tint = CyberGold,
                                modifier = Modifier.padding(8.dp).size(22.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Ads & Promo Sliders Manager",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "Upload images from your gallery or paste image URLs for the Login Welcome Popup & Home Auto-Slider.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }

                    Button(
                        onClick = { showCreateEditor = true },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberGold, contentColor = InkDark),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("admin_launch_ad_button")
                    ) {
                        Icon(Icons.Default.AddPhotoAlternate, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Add Image / Launch New Ad", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "ALL" to "All (${promoBanners.size})",
                    PromoPlacement.WELCOME to "Welcome Popup",
                    PromoPlacement.HOME to "Home Slider"
                ).forEach { (key, label) ->
                    val selected = filterPlacement == key
                    FilterChip(
                        selected = selected,
                        onClick = { filterPlacement = key },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmberOrangeContainer,
                            selectedLabelColor = CyberGold
                        )
                    )
                }
            }
        }

        if (filteredBanners.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SlateSurfaceElevated),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, SlateOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Image,
                            contentDescription = null,
                            tint = CyberGold,
                            modifier = Modifier.size(34.dp)
                        )
                        Text(
                            text = "No Custom Ads Added Yet",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "Default FLCO banners are currently showing. Tap \"Add Image / Launch New Ad\" above to publish your own photos or sponsored ads live.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        } else {
            items(filteredBanners, key = { it.id }) { banner ->
                AdminPromoBannerItemCard(
                    banner = banner,
                    onToggleActive = { nextActive ->
                        onTogglePromoBannerActive(banner.id, nextActive)
                    },
                    onEdit = { editorTarget = banner },
                    onDelete = { deleteConfirmTarget = banner }
                )
            }
        }
    }

    if (showCreateEditor) {
        val nextSortOrder = remember(promoBanners) {
            (promoBanners.maxOfOrNull { it.sortOrder } ?: 0) + 1
        }
        CreateOrEditPromoAdDialog(
            initial = null,
            defaultSortOrder = nextSortOrder,
            onDismiss = { showCreateEditor = false },
            onSave = { placement, title, subtitle, cta, action, actionUrl, imgUrl, imgB64, active, order ->
                onSavePromoBanner(null, placement, title, subtitle, cta, action, actionUrl, imgUrl, imgB64, active, order)
                showCreateEditor = false
            }
        )
    }

    editorTarget?.let { existing ->
        CreateOrEditPromoAdDialog(
            initial = existing,
            defaultSortOrder = existing.sortOrder,
            onDismiss = { editorTarget = null },
            onSave = { placement, title, subtitle, cta, action, actionUrl, imgUrl, imgB64, active, order ->
                onSavePromoBanner(existing.id, placement, title, subtitle, cta, action, actionUrl, imgUrl, imgB64, active, order)
                editorTarget = null
            }
        )
    }

    deleteConfirmTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteConfirmTarget = null },
            modifier = Modifier.observeTapSound(),
            containerColor = SlateSurface,
            title = { Text("Delete Ad Banner?", color = TextPrimary) },
            text = {
                Text(
                    text = "Remove \"${target.title.ifBlank { placementDisplayLabel(target.placement) }}\"? Players will stop seeing this banner immediately.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeletePromoBanner(target.id)
                        deleteConfirmTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonAlert, contentColor = TextPrimary)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteConfirmTarget = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun AdminPromoBannerItemCard(
    banner: PromoBannerEntity,
    onToggleActive: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, if (banner.active) NeonEmerald.copy(alpha = 0.55f) else SlateOutline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(136.dp)
                    .clip(RoundedCornerShape(12.dp))
            ) {
                PromoBannerImage(
                    imageBase64 = banner.imageBase64,
                    imageUrl = banner.imageUrl,
                    fallbackRes = R.drawable.img_hero_arena_1796888545911,
                    contentDescription = banner.title.ifBlank { "Ad Banner Preview" },
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Surface(
                    color = if (banner.active) NeonEmeraldContainer else CrimsonContainer,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = if (banner.active) "LIVE" else "PAUSED",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (banner.active) NeonEmerald else CrimsonAlert,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Surface(
                    color = CyberGoldContainer,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                ) {
                    Text(
                        text = "#${banner.sortOrder} • ${placementDisplayLabel(banner.placement)}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = CyberGold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = banner.title.ifBlank { "(Image-Only Poster Ad)" },
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (banner.subtitle.isNotBlank()) {
                        Text(
                            text = banner.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = buildString {
                            append("Tap: ${actionDisplayLabel(banner.targetAction)}")
                            if (banner.targetAction == "url" && banner.actionUrl.isNotBlank()) {
                                append(" (${banner.actionUrl.take(28)})")
                            }
                            if (banner.ctaLabel.isNotBlank()) {
                                append(" • CTA: ${banner.ctaLabel}")
                            }
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = CyanTactical,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(
                        checked = banner.active,
                        onCheckedChange = onToggleActive,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = InkDark,
                            checkedTrackColor = NeonEmerald
                        )
                    )
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit Ad", tint = CyberGold)
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete Ad", tint = CrimsonAlert)
                    }
                }
            }
        }
    }
}

@Composable
private fun CreateOrEditPromoAdDialog(
    initial: PromoBannerEntity?,
    defaultSortOrder: Int,
    onDismiss: () -> Unit,
    onSave: (
        placement: String,
        title: String,
        subtitle: String,
        ctaLabel: String,
        targetAction: String,
        actionUrl: String,
        imageUrl: String,
        imageBase64: String,
        active: Boolean,
        sortOrder: Int
    ) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var placement by remember(initial) { mutableStateOf(initial?.placement ?: PromoPlacement.HOME) }
    var title by remember(initial) { mutableStateOf(initial?.title ?: "") }
    var subtitle by remember(initial) { mutableStateOf(initial?.subtitle ?: "") }
    var ctaLabel by remember(initial) { mutableStateOf(initial?.ctaLabel ?: "") }
    var targetAction by remember(initial) { mutableStateOf(initial?.targetAction ?: "matches") }
    var actionUrl by remember(initial) { mutableStateOf(initial?.actionUrl ?: "") }
    var imageUrl by remember(initial) { mutableStateOf(initial?.imageUrl ?: "") }
    var imageBase64 by remember(initial) { mutableStateOf(initial?.imageBase64 ?: "") }
    var active by remember(initial) { mutableStateOf(initial?.active ?: true) }
    var sortOrderText by remember(initial) { mutableStateOf((initial?.sortOrder ?: defaultSortOrder).coerceAtLeast(1).toString()) }
    var isProcessingImage by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            isProcessingImage = true
            localError = null
            scope.launch {
                val encoded = withContext(Dispatchers.IO) {
                    encodePickedImageToBase64(context, uri)
                }
                isProcessingImage = false
                encoded
                    .onSuccess { b64 ->
                        imageBase64 = b64
                    }
                    .onFailure { err ->
                        localError = err.message ?: "Could not process selected photo."
                    }
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.observeTapSound(),
        containerColor = SlateSurface,
        title = {
            Text(
                text = if (initial == null) "Launch Ad / Banner" else "Edit Ad / Banner",
                color = TextPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("1. WHERE TO SHOW THIS AD", style = MaterialTheme.typography.labelSmall, color = CyberGold)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        PromoPlacement.WELCOME to "Welcome Popup",
                        PromoPlacement.HOME to "Home Slider",
                        PromoPlacement.BOTH to "Both Places"
                    ).forEach { (key, label) ->
                        FilterChip(
                            selected = placement == key,
                            onClick = { placement = key },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmberOrangeContainer,
                                selectedLabelColor = CyberGold
                            )
                        )
                    }
                }

                Text("2. AD IMAGE (GALLERY PHOTO OR URL)", style = MaterialTheme.typography.labelSmall, color = CyberGold)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(12.dp))
                ) {
                    PromoBannerImage(
                        imageBase64 = imageBase64,
                        imageUrl = imageUrl,
                        fallbackRes = R.drawable.img_hero_arena_1796888545911,
                        contentDescription = "Banner Preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    if (isProcessingImage) {
                        Surface(
                            color = InkDark.copy(alpha = 0.72f),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = CyberGold)
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        enabled = !isProcessingImage,
                        colors = ButtonDefaults.buttonColors(containerColor = CyberGold, contentColor = InkDark),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("admin_ad_pick_image_button")
                    ) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (imageBase64.isNotBlank()) "Change Photo" else "Pick Photo",
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (imageBase64.isNotBlank()) {
                        OutlinedButton(
                            onClick = { imageBase64 = "" },
                            border = BorderStroke(1.dp, CrimsonAlert),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Clear", color = CrimsonAlert)
                        }
                    }
                }

                OutlinedTextField(
                    value = imageUrl,
                    onValueChange = {
                        imageUrl = it.take(500)
                        localError = null
                    },
                    label = { Text("Or Image URL (Optional https://...)") },
                    leadingIcon = { Icon(Icons.Default.Link, contentDescription = null, tint = CyanTactical) },
                    trailingIcon = {
                        PasteIconButton(onPaste = {
                            imageUrl = it.trim().take(500)
                            localError = null
                        })
                    },
                    singleLine = true,
                    colors = flcoFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                Text("3. OPTIONAL TEXT & CLICK ACTION", style = MaterialTheme.typography.labelSmall, color = CyberGold)
                Text(
                    text = "Tip: Leave Headline & Description blank if your photo already has poster text.",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(80) },
                    label = { Text("Headline (Optional)") },
                    singleLine = true,
                    colors = flcoFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = subtitle,
                    onValueChange = { subtitle = it.take(180) },
                    label = { Text("Description (Optional)") },
                    maxLines = 2,
                    colors = flcoFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = ctaLabel,
                    onValueChange = { ctaLabel = it.take(40) },
                    label = { Text("Button / Ribbon Label (Optional)") },
                    singleLine = true,
                    colors = flcoFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                Text("ON TAP ACTION", style = MaterialTheme.typography.labelSmall, color = CyanTactical)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    adActionOptions.forEach { opt ->
                        FilterChip(
                            selected = targetAction == opt.key,
                            onClick = {
                                targetAction = opt.key
                                localError = null
                            },
                            label = { Text(opt.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CyberGoldContainer,
                                selectedLabelColor = CyberGold
                            )
                        )
                    }
                }

                if (targetAction == "url") {
                    OutlinedTextField(
                        value = actionUrl,
                        onValueChange = {
                            actionUrl = it.take(500)
                            localError = null
                        },
                        label = { Text("External Ad Link (https://...)") },
                        trailingIcon = {
                            PasteIconButton(onPaste = {
                                actionUrl = it.trim().take(500)
                                localError = null
                            })
                        },
                        singleLine = true,
                        colors = flcoFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = sortOrderText,
                        onValueChange = { sortOrderText = it.filter { ch -> ch.isDigit() }.take(3) },
                        label = { Text("Order") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = flcoFieldColors(),
                        modifier = Modifier.width(100.dp)
                    )
                    Surface(
                        color = SlateSurfaceElevated,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, SlateOutline),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Launch Active", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                            Switch(
                                checked = active,
                                onCheckedChange = { active = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = InkDark,
                                    checkedTrackColor = NeonEmerald
                                )
                            )
                        }
                    }
                }

                localError?.let { err ->
                    Text(err, style = MaterialTheme.typography.labelMedium, color = CrimsonAlert)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleanImgUrl = imageUrl.trim()
                    val cleanActionUrl = actionUrl.trim()
                    val parsedOrder = sortOrderText.toIntOrNull()?.coerceIn(1, 999) ?: 1
                    when {
                        imageBase64.isBlank() && cleanImgUrl.isBlank() -> {
                            localError = "Pick an image from gallery or paste an image URL."
                        }
                        cleanImgUrl.isNotBlank() &&
                            !cleanImgUrl.startsWith("https://", ignoreCase = true) &&
                            !cleanImgUrl.startsWith("http://", ignoreCase = true) -> {
                            localError = "Image URL must start with https:// or http://"
                        }
                        targetAction == "url" && cleanActionUrl.isBlank() -> {
                            localError = "Enter the external Ad Link URL."
                        }
                        else -> onSave(
                            placement,
                            title.trim(),
                            subtitle.trim(),
                            ctaLabel.trim(),
                            targetAction,
                            cleanActionUrl,
                            cleanImgUrl,
                            imageBase64,
                            active,
                            parsedOrder
                        )
                    }
                },
                enabled = !isProcessingImage,
                colors = ButtonDefaults.buttonColors(containerColor = EmberOrange),
                modifier = Modifier.testTag("admin_ad_save_button")
            ) {
                Text(if (initial == null) "Launch Ad" else "Save Ad")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}
