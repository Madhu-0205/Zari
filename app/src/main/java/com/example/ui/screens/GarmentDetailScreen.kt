package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.LocalLaundryService
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Unarchive
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.OutfitEngine
import com.example.domain.SustainabilityEngine
import com.example.ui.MainViewModel
import com.example.ui.UiState
import com.example.ui.components.EditorialDialog
import com.example.ui.components.EditorialEmptyState
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.EditorialTagPill
import com.example.ui.components.EditorialTopBar
import com.example.ui.components.GarmentVisualThumbnail
import com.example.ui.components.OutfitCompositionStrip
import com.example.ui.components.SustainabilityBadgePill
import com.example.ui.components.SustainabilityScorecard
import com.example.ui.components.formatInr
import com.example.ui.theme.EditorialEyebrowStyle
import com.example.ui.theme.LocalAtelierTokens
import com.example.ui.theme.TabularNumericStyle
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun GarmentDetailScreen(
    garmentId: String,
    viewModel: MainViewModel,
    onBack: () -> Unit,
    onOpenStyleStudio: () -> Unit
) {
    BackHandler(onBack = onBack)

    val tokens = LocalAtelierTokens.current
    val haptics = LocalHapticFeedback.current
    val garmentsUi by viewModel.garmentsState.collectAsStateWithLifecycle()
    val allGarments = (garmentsUi as? UiState.Success)?.data.orEmpty()
    val garment = allGarments.firstOrNull { it.id == garmentId }

    var showDeleteConfirm by remember { mutableStateOf(false) }
    var isEditing by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            EditorialTopBar(
                eyebrow = garment?.category ?: "ARCHIVE RECORD",
                title = garment?.name ?: "Garment",
                onBack = onBack,
                actions = {
                    if (garment != null) {
                        IconButton(onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.toggleFavorite(garment)
                        }) {
                            Icon(
                                imageVector = if (garment.favorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = "Toggle favorite",
                                tint = if (garment.favorite) tokens.vermilionCampaign else MaterialTheme.colorScheme.onSurface
                            )
                        }
                        IconButton(onClick = { isEditing = !isEditing }) {
                            Icon(Icons.Outlined.Edit, contentDescription = "Edit garment")
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        if (garment == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                EditorialEmptyState(
                    eyebrow = "ARCHIVE RECORD",
                    title = "Garment not found",
                    subtitle = "This piece may have been deleted or removed from your archive.",
                    primaryLabel = "Back to Wardrobe",
                    onPrimaryClick = onBack,
                    modifier = Modifier.widthIn(max = 480.dp)
                )
            }
            return@Scaffold
        }

        var editName by remember(garment) { mutableStateOf(garment.name) }
        var editFabric by remember(garment) { mutableStateOf(garment.fabric) }
        var editBrand by remember(garment) { mutableStateOf(garment.brand) }
        var editCare by remember(garment) { mutableStateOf(garment.careInstructions) }

        val cpw = if (garment.priceInr > 0 && garment.wearCount > 0) {
            formatInr(garment.priceInr / garment.wearCount)
        } else if (garment.priceInr > 0) {
            formatInr(garment.priceInr)
        } else {
            "—"
        }

        val generatedLooks = remember(garment, allGarments) {
            OutfitEngine.outfitsForGarment(garment, allGarments)
        }
        val ecoRating = remember(garment) {
            SustainabilityEngine.evaluateGarment(garment)
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                GarmentVisualThumbnail(
                    garment = garment,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(308.dp),
                    cornerRadius = 14.dp,
                    decodeSizePx = 960
                )

                if (isEditing) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.large)
                            .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.large)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Edit Garment Details", style = MaterialTheme.typography.titleMedium)
                        OutlinedTextField(
                            value = editName,
                            onValueChange = { editName = it },
                            label = { Text("Name") },
                            singleLine = true,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = editFabric,
                            onValueChange = { editFabric = it },
                            label = { Text("Fabric") },
                            singleLine = true,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = editBrand,
                            onValueChange = { editBrand = it },
                            label = { Text("Brand") },
                            singleLine = true,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = editCare,
                            onValueChange = { editCare = it },
                            label = { Text("Care Instructions") },
                            singleLine = true,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = { isEditing = false },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = tokens.cobaltAccent),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = MaterialTheme.shapes.medium
                            ) {
                                Text("Cancel")
                            }
                            Button(
                                onClick = {
                                    viewModel.updateGarment(
                                        garment.copy(
                                            name = editName.trim().ifBlank { garment.name },
                                            fabric = editFabric.trim(),
                                            brand = editBrand.trim(),
                                            careInstructions = editCare.trim()
                                        )
                                    ) {
                                        isEditing = false
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = MaterialTheme.shapes.medium
                            ) {
                                Text("Save Changes")
                            }
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = garment.brand.ifBlank { garment.category }.uppercase(),
                            style = EditorialEyebrowStyle,
                            color = tokens.vermilionCampaign
                        )
                        Text(garment.name, style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.onBackground)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            EditorialTagPill(text = garment.category)
                            EditorialTagPill(
                                text = garment.color,
                                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            )
                            if (garment.fabric.isNotBlank()) {
                                EditorialTagPill(
                                    text = garment.fabric,
                                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                    contentColor = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            if (garment.inLaundry) {
                                EditorialTagPill(
                                    text = "IN LAUNDRY",
                                    containerColor = tokens.vermilionCampaign,
                                    contentColor = Color.White
                                )
                            }
                            if (garment.aiConfidence > 0.0) {
                                EditorialTagPill(text = "AI ${(garment.aiConfidence * 100).roundToInt()}%")
                            }
                            SustainabilityBadgePill(rating = ecoRating)
                        }
                    }
                }

                // Architectural Wear & Cost-Per-Wear Ledger
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.medium)
                        .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.medium)
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("WEARS LOGGED", style = EditorialEyebrowStyle, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${garment.wearCount}", style = MaterialTheme.typography.headlineMedium.merge(TabularNumericStyle))
                        Text(garment.lastWornDate.ifBlank { "Not logged yet" }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    VerticalDivider(modifier = Modifier.height(48.dp), thickness = 0.75.dp, color = tokens.hairlineBorder)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text("COST PER WEAR", style = EditorialEyebrowStyle, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(cpw, style = MaterialTheme.typography.headlineMedium.merge(TabularNumericStyle), color = tokens.cobaltAccent)
                        Text(if (garment.priceInr > 0) "Paid ${formatInr(garment.priceInr)}" else "Price not set", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                SustainabilityScorecard(
                    rating = ecoRating,
                    eyebrow = "WARDROBE ECO RATING",
                    testTagPrefix = "garment"
                )

                // Quick actions
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.logGarmentWear(garment)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("garment_log_wear_btn"),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Icon(Icons.Outlined.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Log Wear (+1)")
                    }
                    FilledTonalButton(
                        onClick = { viewModel.toggleLaundry(garment) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("garment_laundry_btn"),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Icon(Icons.Outlined.LocalLaundryService, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (garment.inLaundry) "Mark Clean" else "To Laundry")
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = {
                            viewModel.setStudioDraft(listOf(garment.id), "${garment.name} Look", garment.occasions.firstOrNull())
                            onOpenStyleStudio()
                        },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = tokens.cobaltAccent),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Icon(Icons.Outlined.Palette, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Style in Studio")
                    }
                    OutlinedButton(
                        onClick = { viewModel.toggleArchive(garment) },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = tokens.cobaltAccent),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Icon(
                            if (garment.archived) Icons.Outlined.Unarchive else Icons.Outlined.Archive,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(if (garment.archived) "Restore" else "Archive")
                    }
                }

                // Outfits Featuring This Piece
                if (generatedLooks.isNotEmpty()) {
                    EditorialSectionHeader(
                        eyebrow = "STYLING PAIRINGS",
                        title = "Outfits featuring this piece"
                    )
                    generatedLooks.forEach { look ->
                        val items = look.garmentIds.mapNotNull { id -> allGarments.firstOrNull { it.id == id } }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.medium)
                                .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.medium)
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = look.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.weight(1f)
                                )
                                EditorialTagPill(text = look.occasion)
                            }
                            OutfitCompositionStrip(
                                garments = items,
                                onItemClick = {}
                            )
                            OutlinedButton(
                                onClick = {
                                    viewModel.setStudioDraft(look.garmentIds, look.title, look.occasion)
                                    onOpenStyleStudio()
                                },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = tokens.cobaltAccent),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                shape = MaterialTheme.shapes.medium
                            ) {
                                Text("Open Pairing in Style Studio")
                            }
                        }
                    }
                }

                // Hairline Metadata & Care Sheet
                EditorialSectionHeader(
                    eyebrow = "SPECIFICATIONS & CARE",
                    title = "Garment archive record"
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    DetailRow("Fit & Pattern", "${garment.fit.ifBlank { "Regular" }} · ${garment.pattern.ifBlank { "Solid" }}")
                    HorizontalDivider(thickness = 0.75.dp, color = tokens.hairlineBorder)
                    DetailRow("Occasions", garment.occasions.joinToString().ifBlank { "Everyday" })
                    HorizontalDivider(thickness = 0.75.dp, color = tokens.hairlineBorder)
                    DetailRow("Seasons", garment.seasons.joinToString().ifBlank { "All-Season" })
                    HorizontalDivider(thickness = 0.75.dp, color = tokens.hairlineBorder)
                    DetailRow("Condition", garment.condition.ifBlank { "Great" })
                    HorizontalDivider(thickness = 0.75.dp, color = tokens.hairlineBorder)
                    DetailRow("Care Guide", garment.careInstructions.ifBlank { "Standard care" })
                }

                OutlinedButton(
                    onClick = { showDeleteConfirm = true },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = tokens.vermilionCampaign),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("garment_delete_btn"),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Icon(Icons.Outlined.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Delete Garment")
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }

    if (showDeleteConfirm && garment != null) {
        EditorialDialog(
            onDismissRequest = { showDeleteConfirm = false },
            eyebrow = "REMOVE PIECE",
            title = "Delete \"${garment.name}\"?",
            useCampaignAccent = true,
            confirmAction = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        viewModel.deleteGarment(garment.id) { onBack() }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = tokens.vermilionCampaign,
                        contentColor = Color.White
                    ),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("Delete")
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
                text = "This permanently removes the garment from your digital archive and lookbook pairings.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(12.dp))
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}
