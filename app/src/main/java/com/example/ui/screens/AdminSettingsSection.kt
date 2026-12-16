package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Password
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.AdminConfig
import com.example.data.local.AppSettings
import com.example.data.local.PromoBannerEntity
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyberGold
import com.example.ui.theme.CyanTactical
import com.example.ui.theme.EmberOrange
import com.example.ui.theme.InkDark
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
internal fun AdminControlSettingsTab(
    promoBanners: List<PromoBannerEntity>,
    appSettings: AppSettings,
    adminConfig: AdminConfig,
    subTab: Int,
    onSubTabChange: (Int) -> Unit,
    onSavePromoBanner: (String?, String, String, String, String, String, String, String, String, Boolean, Int) -> Unit,
    onTogglePromoBannerActive: (String, Boolean) -> Unit,
    onDeletePromoBanner: (String) -> Unit,
    onSaveAppSettings: (String, String, String, String, String) -> Unit,
    onOpenChangeAdminCredentials: () -> Unit,
    onExitToPlayerPanel: () -> Unit,
    onSignOut: () -> Unit,
    showSegmentedHeader: Boolean = true
) {
    val activeAdsCount = remember(promoBanners) { promoBanners.count { it.active } }

    var supportTelegram by remember(appSettings.supportTelegram) { mutableStateOf(appSettings.supportTelegram) }
    var supportWhatsapp by remember(appSettings.supportWhatsapp) { mutableStateOf(appSettings.supportWhatsapp) }
    var supportPhone by remember(appSettings.supportPhone) { mutableStateOf(appSettings.supportPhone) }
    var depositVideoUrl by remember(appSettings.depositVideoUrl) { mutableStateOf(appSettings.depositVideoUrl) }
    var giftVideoUrl by remember(appSettings.giftVideoUrl) { mutableStateOf(appSettings.giftVideoUrl) }

    Column(modifier = Modifier.fillMaxSize()) {
        if (showSegmentedHeader) {
            Box(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 4.dp)) {
                AdminSegmentedBar(
                    items = listOf(
                        AdminSegmentItem("Promo Ads", activeAdsCount, CyberGold),
                        AdminSegmentItem("Support", null, CyanTactical),
                        AdminSegmentItem("Security", null, CrimsonAlert)
                    ),
                    selectedIndex = subTab,
                    onSelect = onSubTabChange
                )
            }
        }

        when (subTab) {
            1 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = SlateSurface),
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, CyanTactical.copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.SupportAgent, contentDescription = null, tint = CyanTactical, modifier = Modifier.size(22.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text("Support & Video Guide Links", style = MaterialTheme.typography.titleLarge, color = CyanTactical)
                                        Text(
                                            "Players see these links in Customer Support and the Bengali Tutorial Guides.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextSecondary
                                        )
                                    }
                                }
                                OutlinedTextField(
                                    value = supportTelegram,
                                    onValueChange = { supportTelegram = it.replace("\r", "").replace("\n", "") },
                                    label = { Text("Telegram Support Link / @Username") },
                                    singleLine = true,
                                    colors = flcoFieldColors(),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = supportWhatsapp,
                                    onValueChange = { supportWhatsapp = it.replace("\r", "").replace("\n", "") },
                                    label = { Text("WhatsApp Support Number or URL") },
                                    singleLine = true,
                                    colors = flcoFieldColors(),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = supportPhone,
                                    onValueChange = { supportPhone = it.replace("\r", "").replace("\n", "") },
                                    label = { Text("Helpline Phone Number") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    singleLine = true,
                                    colors = flcoFieldColors(),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = depositVideoUrl,
                                    onValueChange = { depositVideoUrl = it.replace("\r", "").replace("\n", "") },
                                    label = { Text("Deposit Guide Video URL (YouTube)") },
                                    singleLine = true,
                                    colors = flcoFieldColors(),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = giftVideoUrl,
                                    onValueChange = { giftVideoUrl = it.replace("\r", "").replace("\n", "") },
                                    label = { Text("Gift Guide Video URL (YouTube)") },
                                    singleLine = true,
                                    colors = flcoFieldColors(),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Button(
                                    onClick = {
                                        onSaveAppSettings(
                                            supportTelegram,
                                            supportWhatsapp,
                                            supportPhone,
                                            depositVideoUrl,
                                            giftVideoUrl
                                        )
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = CyanTactical, contentColor = InkDark),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth().height(48.dp)
                                ) {
                                    Text("Save Support & Guide Settings", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = SlateSurface),
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, EmberOrange.copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Shield, contentDescription = null, tint = CyberGold, modifier = Modifier.size(22.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text("Admin Access & Security", style = MaterialTheme.typography.titleLarge, color = CyberGold)
                                        Text(
                                            text = "Authorized Email: ${adminConfig.adminEmail}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextPrimary
                                        )
                                    }
                                }
                                Text(
                                    text = "Update your authorized Admin Gmail and security password, return to the Player Panel, or sign out of your Google session.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                                Button(
                                    onClick = onOpenChangeAdminCredentials,
                                    colors = ButtonDefaults.buttonColors(containerColor = EmberOrange),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("open_change_admin_pass_button")
                                ) {
                                    Icon(Icons.Default.Password, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Change Admin Email / Password", fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = onExitToPlayerPanel,
                                    border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.7f)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth().height(48.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = NeonEmerald, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Switch to Player Panel (Stay Logged In)", color = NeonEmerald, fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = onSignOut,
                                    border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.75f)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth().height(48.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = CrimsonAlert, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Sign Out Google Account", color = CrimsonAlert, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                AdminPromoAdsTab(
                    promoBanners = promoBanners,
                    onSavePromoBanner = onSavePromoBanner,
                    onTogglePromoBannerActive = onTogglePromoBannerActive,
                    onDeletePromoBanner = onDeletePromoBanner
                )
            }
        }
    }
}
