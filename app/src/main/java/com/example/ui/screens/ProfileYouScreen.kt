package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.core.AppLanguage
import com.example.core.AppThemeMode
import com.example.core.safeUserErrorMessage
import com.example.core.writeExportJsonToCacheFile
import com.example.data.model.Garment
import com.example.data.model.SavedOutfit
import com.example.data.model.UserProfile
import com.example.ui.MainViewModel
import com.example.ui.UiState
import com.example.ui.components.EditorialBannerCard
import com.example.ui.components.EditorialDialog
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.EditorialSelectableChip
import com.example.ui.components.EditorialTagPill
import com.example.ui.components.GarmentVisualThumbnail
import com.example.ui.components.formatInr
import com.example.ui.theme.BodoniModaFamily
import com.example.ui.theme.EditorialEyebrowStyle
import com.example.ui.theme.LocalAtelierTokens
import com.example.ui.theme.TabularNumericStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileYouScreen(
    viewModel: MainViewModel,
    onOpenAnalytics: () -> Unit,
    onOpenStyleStudio: () -> Unit,
    onOpenProduct: (String) -> Unit,
    onOpenLookbook: (String?) -> Unit = {},
    onOpenOutfitPreview: (String) -> Unit = {},
    onLinkGoogleAccount: (onError: (String) -> Unit, onCancelled: () -> Unit) -> Unit = { _, _ -> },
    onSignOutRequested: () -> Unit
) {
    val tokens = LocalAtelierTokens.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val profileUi by viewModel.profileState.collectAsStateWithLifecycle()
    val garmentsUi by viewModel.garmentsState.collectAsStateWithLifecycle()
    val outfitsUi by viewModel.outfitsState.collectAsStateWithLifecycle()
    val wishlistUi by viewModel.wishlistState.collectAsStateWithLifecycle()
    val analytics by viewModel.analyticsSummary.collectAsStateWithLifecycle()
    val banner by viewModel.statusBanner.collectAsStateWithLifecycle()

    val profile = (profileUi as? UiState.Success)?.data
    val garments = (garmentsUi as? UiState.Success)?.data.orEmpty()
    val outfits = (outfitsUi as? UiState.Success)?.data.orEmpty()
    val wishlist = (wishlistUi as? UiState.Success)?.data.orEmpty()

    var showEditDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var isLinkingGoogle by remember { mutableStateOf(false) }

    val displayName = profile?.preferredName?.takeIf { it.isNotBlank() } ?: "Zari Member"
    val initials = remember(displayName) {
        displayName.split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifBlank { "Z" }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 820.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            if (banner != null) {
                item(key = "you_banner") {
                    EditorialBannerCard(message = banner.orEmpty(), onDismiss = viewModel::clearBanner)
                }
            }

            // Compact Personal Identity Header
            item(key = "you_identity") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.large)
                        .border(1.dp, tokens.goldHairlineBorder, MaterialTheme.shapes.large)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(tokens.zariGoldContainer)
                                .border(1.5.dp, tokens.zariGold, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = initials,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = BodoniModaFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = tokens.onZariGoldContainer
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = displayName,
                                    style = MaterialTheme.typography.displaySmall,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                EditorialTagPill(
                                    text = if (viewModel.isGuest) "GUEST" else "SYNCED",
                                    containerColor = if (viewModel.isGuest) MaterialTheme.colorScheme.surfaceContainer else MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = if (viewModel.isGuest) MaterialTheme.colorScheme.onSurfaceVariant else tokens.cobaltAccent
                                )
                            }
                            Text(
                                text = "${profile?.climateCity ?: "Bengaluru"} · ${profile?.presentationPreference ?: "Gender-Inclusive"} · ${profile?.spendingTier ?: "Balanced"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = { showEditDialog = true }) {
                            Icon(
                                Icons.Outlined.Tune,
                                contentDescription = "Edit style profile and sizes",
                                tint = tokens.cobaltAccent
                            )
                        }
                    }

                    if (!profile?.aesthetics.isNullOrEmpty()) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            profile.aesthetics.forEach { EditorialTagPill(text = it) }
                        }
                    }

                    HorizontalDivider(thickness = 0.75.dp, color = tokens.hairlineBorder)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ProfileStatCell("WARDROBE", "${analytics.totalGarments}", Modifier.weight(1f))
                        VerticalDivider(modifier = Modifier.height(34.dp), thickness = 0.75.dp, color = tokens.hairlineBorder)
                        ProfileStatCell("LOOKBOOK", "${outfits.size}", Modifier.weight(1f).padding(start = 12.dp))
                        VerticalDivider(modifier = Modifier.height(34.dp), thickness = 0.75.dp, color = tokens.hairlineBorder)
                        ProfileStatCell("TRACKED", "${wishlist.size}", Modifier.weight(1f).padding(start = 12.dp))
                    }
                }
            }

            // Compact Google Sign-In Prompt for Guest Sessions
            if (viewModel.isGuest) {
                item(key = "you_guest_sync") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.medium)
                            .border(1.dp, tokens.cobaltAccent.copy(alpha = 0.55f), MaterialTheme.shapes.medium)
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Outlined.CloudUpload,
                                contentDescription = null,
                                tint = tokens.cobaltAccent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("Sync with Google", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                            Text(
                                "Back up garments & lookbook",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Button(
                            onClick = {
                                if (!isLinkingGoogle) {
                                    isLinkingGoogle = true
                                    onLinkGoogleAccount(
                                        { err ->
                                            isLinkingGoogle = false
                                            viewModel.showBanner(err)
                                        },
                                        {
                                            isLinkingGoogle = false
                                            viewModel.showBanner("Google Sign-In cancelled.")
                                        }
                                    )
                                }
                            },
                            enabled = !isLinkingGoogle,
                            contentPadding = PaddingValues(horizontal = 14.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("guest_sync_google_btn"),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Text(if (isLinkingGoogle) "Linking..." else "Sign In", maxLines = 1)
                        }
                    }
                }
            }

            // Style Insights Visual Destination Card
            item(key = "you_style_insights") {
                val insightGarments = remember(garments) { garments.take(3) }
                Surface(
                    onClick = onOpenAnalytics,
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.75.dp, tokens.hairlineBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_analytics_btn")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (insightGarments.isNotEmpty()) {
                            Row(horizontalArrangement = Arrangement.spacedBy((-8).dp)) {
                                insightGarments.forEach { g ->
                                    GarmentVisualThumbnail(
                                        garment = g,
                                        modifier = Modifier.size(width = 36.dp, height = 46.dp),
                                        cornerRadius = 8.dp
                                    )
                                }
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Outlined.BarChart, contentDescription = null, tint = tokens.cobaltAccent)
                            }
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("STYLE INSIGHTS", style = EditorialEyebrowStyle, color = tokens.vermilionCampaign)
                            Text("Wardrobe Analytics", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                            Text(
                                text = if (analytics.averageCostPerWearInr > 0) {
                                    "Avg ${formatInr(analytics.averageCostPerWearInr)}/wear · ${analytics.readyToWearCount} ready"
                                } else {
                                    "Wear balance, cost-per-wear & color breakdown"
                                },
                                style = MaterialTheme.typography.bodySmall.merge(TabularNumericStyle),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                            contentDescription = "Open Style Insights",
                            tint = tokens.cobaltAccent
                        )
                    }
                }
            }

            // Lookbook Visual Destination
            item(key = "you_lookbook") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    EditorialSectionHeader(
                        eyebrow = "LOOKBOOK",
                        title = "Saved Outfits (${outfits.size})",
                        actionLabel = "Style Studio",
                        onActionClick = onOpenStyleStudio
                    )
                    Surface(
                        onClick = { onOpenLookbook(null) },
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(0.75.dp, tokens.goldHairlineBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_open_lookbook_btn")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_lookbook_chanderi),
                                contentDescription = "Zari Editorial Lookbook",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(width = 48.dp, height = 60.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .border(0.75.dp, tokens.goldHairlineBorder, RoundedCornerShape(8.dp))
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.AutoStories,
                                        contentDescription = null,
                                        tint = tokens.zariGold,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "ARTISAN MONOGRAPH",
                                        style = EditorialEyebrowStyle,
                                        color = tokens.zariGold
                                    )
                                }
                                Text(
                                    text = "Open Editorial Lookbook Gallery",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Inspect 5 regional craft plates with zoom & share",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                                contentDescription = "Open Editorial Lookbook Gallery",
                                tint = tokens.zariGold
                            )
                        }
                    }
                    if (outfits.isEmpty()) {
                        Surface(
                            onClick = onOpenStyleStudio,
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(0.75.dp, tokens.hairlineBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = tokens.cobaltAccent)
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "Start your Lookbook",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Save looks from Today HQ or compose in Style Studio.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = null, tint = tokens.cobaltAccent)
                            }
                        }
                    } else {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(outfits, key = { it.id }) { outfit ->
                                SavedLookbookCard(
                                    outfit = outfit,
                                    garments = garments,
                                    onToggleFavorite = { viewModel.toggleOutfitFavorite(outfit) },
                                    onPreviewOutfit = {
                                        viewModel.openOutfitPreview(outfit)
                                        onOpenOutfitPreview(outfit.id)
                                    },
                                    onOpenInStudio = {
                                        viewModel.setStudioDraft(outfit.garmentIds, outfit.title, outfit.occasion)
                                        onOpenStyleStudio()
                                    },
                                    onDelete = { viewModel.deleteOutfit(outfit.id) }
                                )
                            }
                        }
                    }
                }
            }

            // Tracked Wishlist Items
            if (wishlist.isNotEmpty()) {
                item(key = "you_wishlist") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        EditorialSectionHeader(
                            eyebrow = "SMART TRACKING",
                            title = "Wishlist & Alerts (${wishlist.size})"
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.medium)
                                .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.medium)
                        ) {
                            wishlist.forEachIndexed { idx, entry ->
                                if (idx > 0) {
                                    HorizontalDivider(thickness = 0.75.dp, color = tokens.hairlineBorder)
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onOpenProduct(entry.productId) }
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Outlined.NotificationsActive,
                                        contentDescription = "Price alert",
                                        tint = if (entry.alertEnabled) tokens.cobaltAccent else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = entry.productName,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${entry.brand} · Now ${formatInr(entry.currentBestPriceInr)} · Target ${formatInr(entry.targetPriceInr)}",
                                            style = MaterialTheme.typography.bodySmall.merge(TabularNumericStyle),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    TextButton(
                                        onClick = { viewModel.removeWishlistEntry(entry.id) },
                                        colors = ButtonDefaults.textButtonColors(contentColor = tokens.cobaltAccent)
                                    ) {
                                        Text("Remove")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Account Preferences
            item(key = "you_preferences") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.large)
                        .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.large)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text("ACCOUNT PREFERENCES", style = EditorialEyebrowStyle, color = tokens.vermilionCampaign)

                    Text("Theme", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppThemeMode.entries.forEach { mode ->
                            EditorialSelectableChip(
                                label = mode.label,
                                selected = prefs.themeMode == mode,
                                onClick = { viewModel.setThemeMode(mode) }
                            )
                        }
                    }

                    Text("Language", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppLanguage.entries.forEach { lang ->
                            EditorialSelectableChip(
                                label = lang.nativeLabel,
                                selected = prefs.language == lang,
                                onClick = { viewModel.setLanguage(lang) }
                            )
                        }
                    }

                    HorizontalDivider(thickness = 0.75.dp, color = tokens.hairlineBorder)

                    PreferenceSwitchRow(
                        title = "Reduced Motion",
                        subtitle = "Minimizes decorative motion and transitions",
                        checked = prefs.reducedMotion,
                        onCheckedChange = viewModel::setReducedMotion
                    )
                    PreferenceSwitchRow(
                        title = "AI Photo Recognition Consent",
                        subtitle = "Allow sending selected garment photos to Gemini for auto-tagging",
                        checked = prefs.aiPhotoConsent,
                        onCheckedChange = viewModel::setAiPhotoConsent
                    )
                    PreferenceSwitchRow(
                        title = "Daily Outfit Brief Reminder",
                        subtitle = "Morning styling nudge preference",
                        checked = prefs.dailyReminderEnabled,
                        onCheckedChange = viewModel::setDailyReminder
                    )
                    PreferenceSwitchRow(
                        title = "Screen Privacy Lock",
                        subtitle = "Blocks screenshots & hides wardrobe previews in app switcher",
                        checked = prefs.privacyScreenShield,
                        onCheckedChange = viewModel::setPrivacyScreenShield
                    )
                }
            }

            // Privacy & Account Navigation Rows
            item(key = "you_privacy_account") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.large)
                        .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.large)
                ) {
                    Text(
                        text = "PRIVACY & ACCOUNT",
                        style = EditorialEyebrowStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp)
                    )
                    SettingsNavigationRow(
                        icon = Icons.Outlined.Tune,
                        title = "Sizes & Fit Measurements",
                        subtitle = "Update preferred name, climate city & sizing",
                        onClick = { showEditDialog = true }
                    )
                    HorizontalDivider(thickness = 0.75.dp, color = tokens.hairlineBorder, modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsNavigationRow(
                        icon = Icons.Outlined.Download,
                        title = "Export Archive & Data (JSON)",
                        subtitle = "Download or share your full wardrobe archive",
                        modifier = Modifier.testTag("export_data_btn"),
                        onClick = {
                            scope.launch {
                                viewModel.exportAllDataJson()
                                    .onSuccess { json ->
                                        runCatching {
                                            val exportUri = withContext(Dispatchers.IO) {
                                                writeExportJsonToCacheFile(context, json)
                                            }
                                            val share = Intent(Intent.ACTION_SEND).apply {
                                                type = "application/json"
                                                putExtra(Intent.EXTRA_SUBJECT, "Zari Wardrobe Export")
                                                putExtra(Intent.EXTRA_STREAM, exportUri)
                                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                            }
                                            context.startActivity(Intent.createChooser(share, "Export Zari Data"))
                                        }.onFailure { err ->
                                            viewModel.showBanner(safeUserErrorMessage(err, "Unable to launch export share sheet."))
                                        }
                                    }
                                    .onFailure { err ->
                                        viewModel.showBanner(safeUserErrorMessage(err, "Export failed."))
                                    }
                            }
                        }
                    )
                    HorizontalDivider(thickness = 0.75.dp, color = tokens.hairlineBorder, modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsNavigationRow(
                        icon = Icons.Outlined.PrivacyTip,
                        title = "Privacy, AI & Affiliate Disclosures",
                        subtitle = "Data ownership, Gemini consent & catalog disclosures",
                        onClick = { showPrivacyDialog = true }
                    )
                    HorizontalDivider(thickness = 0.75.dp, color = tokens.hairlineBorder, modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsNavigationRow(
                        icon = Icons.AutoMirrored.Outlined.Logout,
                        title = if (viewModel.isGuest) "Exit Guest Preview" else "Sign Out",
                        subtitle = if (viewModel.isGuest) "Return to welcome screen" else "Switch Google account",
                        modifier = Modifier.testTag("sign_out_btn"),
                        onClick = onSignOutRequested
                    )
                    HorizontalDivider(thickness = 0.75.dp, color = tokens.hairlineBorder, modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsNavigationRow(
                        icon = Icons.Outlined.DeleteForever,
                        title = "Delete Wardrobe & Account Data",
                        subtitle = "Permanently remove all saved items & outfits",
                        tint = tokens.vermilionCampaign,
                        modifier = Modifier.testTag("delete_account_btn"),
                        onClick = { showDeleteConfirm = true }
                    )
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }

    if (showEditDialog) {
        EditProfileMeasurementsDialog(
            initial = profile,
            onDismiss = { showEditDialog = false },
            onSave = { updated ->
                viewModel.saveProfile(updated.copy(onboardingCompleted = true)) {
                    showEditDialog = false
                }
            }
        )
    }

    if (showDeleteConfirm) {
        EditorialDialog(
            onDismissRequest = { showDeleteConfirm = false },
            eyebrow = "PERMANENT ACTION",
            title = "Delete all Zari data?",
            useCampaignAccent = true,
            confirmAction = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        scope.launch {
                            viewModel.deleteAccountData()
                                .onSuccess { onSignOutRequested() }
                                .onFailure { viewModel.showBanner(safeUserErrorMessage(it, "Delete failed.")) }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = tokens.vermilionCampaign,
                        contentColor = Color.White
                    ),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("Delete Everything")
                }
            },
            dismissAction = {
                OutlinedButton(
                    onClick = { showDeleteConfirm = false },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = tokens.cobaltAccent),
                    border = BorderStroke(1.dp, tokens.hairlineBorder),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("Cancel")
                }
            }
        ) {
            Text(
                text = "This permanently removes your wardrobe items, saved outfits, planner entries, tracked wishlist, and style profile.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    if (showPrivacyDialog) {
        EditorialDialog(
            onDismissRequest = { showPrivacyDialog = false },
            eyebrow = "TRANSPARENCY & CONSENT",
            title = "Privacy & Disclosures",
            confirmAction = {
                Button(
                    onClick = { showPrivacyDialog = false },
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("Close")
                }
            }
        ) {
            Text(
                text = "• Your wardrobe, outfits, and profile belong solely to your signed-in account under owner-only Firestore security rules.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "• Offline wardrobe snapshots and local encryption keys are protected with AES-256 encryption via EncryptedSharedPreferences and an encrypted Room database.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "• Zari AI sends garment attributes or selected photos to Gemini only when you invoke styling or photo auto-tagging.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "• Marketplace listings are curated demo catalog references with external affiliate links; no checkout occurs in-app.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SettingsNavigationRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color? = null
) {
    val tokens = LocalAtelierTokens.current
    val resolvedTint = tint ?: tokens.cobaltAccent
    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, contentDescription = null, tint = resolvedTint, modifier = Modifier.size(20.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = tint ?: MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun ProfileStatCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAtelierTokens.current
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = EditorialEyebrowStyle, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium.merge(TabularNumericStyle),
            color = tokens.cobaltAccent
        )
    }
}

@Composable
private fun SavedLookbookCard(
    outfit: SavedOutfit,
    garments: List<Garment>,
    onToggleFavorite: () -> Unit,
    onPreviewOutfit: () -> Unit,
    onOpenInStudio: () -> Unit,
    onDelete: () -> Unit
) {
    val tokens = LocalAtelierTokens.current
    val resolvedGarments = remember(outfit.garmentIds, garments) {
        outfit.garmentIds.mapNotNull { id -> garments.firstOrNull { it.id == id } }.take(3)
    }
    Column(
        modifier = Modifier
            .width(248.dp)
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surface)
            .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.medium)
            .clickable(onClick = onOpenInStudio)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            EditorialTagPill(text = outfit.occasion)
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = if (outfit.favorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "Favorite outfit",
                    tint = if (outfit.favorite) tokens.vermilionCampaign else MaterialTheme.colorScheme.onSurface
                )
            }
        }
        if (resolvedGarments.isNotEmpty()) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                resolvedGarments.forEach { g ->
                    GarmentVisualThumbnail(
                        garment = g,
                        modifier = Modifier.size(width = 62.dp, height = 74.dp),
                        cornerRadius = 8.dp
                    )
                }
            }
        }
        Text(
            text = outfit.title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = "${outfit.garmentIds.size} pieces · ${outfit.source.replace('_', ' ')}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            TextButton(
                onClick = onPreviewOutfit,
                colors = ButtonDefaults.textButtonColors(contentColor = tokens.zariGold),
                modifier = Modifier.testTag("profile_preview_outfit_${outfit.id}")
            ) { Text("Preview", maxLines = 1) }
            TextButton(
                onClick = onOpenInStudio,
                colors = ButtonDefaults.textButtonColors(contentColor = tokens.cobaltAccent)
            ) { Text("Studio", maxLines = 1) }
            TextButton(onClick = onDelete) { Text("Remove", color = tokens.vermilionCampaign, maxLines = 1) }
        }
    }
}

@Composable
private fun PreferenceSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.width(12.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun EditProfileMeasurementsDialog(
    initial: UserProfile?,
    onDismiss: () -> Unit,
    onSave: (UserProfile) -> Unit
) {
    val tokens = LocalAtelierTokens.current
    var name by remember(initial) { mutableStateOf(initial?.preferredName ?: "") }
    var city by remember(initial) { mutableStateOf(initial?.climateCity ?: "Bengaluru") }
    var top by remember(initial) { mutableStateOf(initial?.sizeTop ?: "") }
    var bottom by remember(initial) { mutableStateOf(initial?.sizeBottom ?: "") }
    var shoe by remember(initial) { mutableStateOf(initial?.sizeFootwear ?: "") }

    EditorialDialog(
        onDismissRequest = onDismiss,
        eyebrow = "ATELIER PROFILE",
        title = "Profile & Voluntary Fit",
        confirmAction = {
            Button(
                onClick = {
                    onSave(
                        (initial ?: UserProfile()).copy(
                            preferredName = name.trim().ifBlank { "Zari Member" },
                            climateCity = city.trim().ifBlank { "Bengaluru" },
                            sizeTop = top.trim(),
                            sizeBottom = bottom.trim(),
                            sizeFootwear = shoe.trim()
                        )
                    )
                },
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.height(48.dp)
            ) {
                Text("Save Profile")
            }
        },
        dismissAction = {
            OutlinedButton(
                onClick = onDismiss,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = tokens.cobaltAccent),
                border = BorderStroke(1.dp, tokens.hairlineBorder),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.height(48.dp)
            ) {
                Text("Cancel")
            }
        }
    ) {
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Preferred Name") },
            singleLine = true,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = city,
            onValueChange = { city = it },
            label = { Text("City / Climate") },
            singleLine = true,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth()
        )
        Text("VOLUNTARY SIZING", style = EditorialEyebrowStyle, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = top,
                onValueChange = { top = it },
                label = { Text("Top") },
                placeholder = { Text("M") },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = bottom,
                onValueChange = { bottom = it },
                label = { Text("Bottom") },
                placeholder = { Text("32") },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.weight(1f)
            )
        }
        OutlinedTextField(
            value = shoe,
            onValueChange = { shoe = it },
            label = { Text("Footwear Size") },
            placeholder = { Text("UK 9") },
            singleLine = true,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
