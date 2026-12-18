package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.core.ZariImageLoader
import com.example.data.model.Garment
import com.example.data.model.GarmentCategory
import com.example.data.model.WearStyleCategory
import com.example.domain.OutfitEngine
import com.example.ui.MainViewModel
import com.example.ui.RecognitionUiState
import com.example.ui.UiState
import com.example.ui.components.EditorialSelectableChip
import com.example.ui.components.EditorialTagPill
import com.example.ui.components.EditorialTopBar
import com.example.ui.theme.EditorialEyebrowStyle
import com.example.ui.theme.LocalAtelierTokens
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.roundToInt

private val colorSwatches = listOf(
    "Warm Ivory" to 0xFFF4F0E8L,
    "Deep Ink" to 0xFF111114L,
    "Cobalt" to 0xFF3045DEL,
    "Vermilion" to 0xFFD94835L,
    "Crimson Silk" to 0xFF9E1F28L,
    "Emerald" to 0xFF1E5B45L,
    "Midnight Navy" to 0xFF1F2D42L,
    "Terracotta" to 0xFFB8543AL,
    "Blush Rose" to 0xFFD89CA4L,
    "Marigold" to 0xFFD69428L,
    "Champagne" to 0xFFD9C6A5L,
    "Heritage Olive" to 0xFF2E473BL,
    "Cognac Brown" to 0xFF6B3E26L,
    "Slate Grey" to 0xFF666672L
)

private fun matchColorHex(rawColor: String): Long {
    val exact = colorSwatches.firstOrNull { (label, _) -> label.equals(rawColor.trim(), ignoreCase = true) }
    if (exact != null) return exact.second
    val lower = rawColor.lowercase()
    return when {
        "ivory" in lower || "white" in lower || "cream" in lower -> 0xFFF4F0E8L
        "black" in lower || "ink" in lower || "charcoal" in lower -> 0xFF111114L
        "cobalt" in lower || "royal blue" in lower -> 0xFF3045DEL
        "navy" in lower || "indigo" in lower || "blue" in lower -> 0xFF1F2D42L
        "crimson" in lower || "maroon" in lower || "wine" in lower -> 0xFF9E1F28L
        "red" in lower || "vermilion" in lower || "coral" in lower -> 0xFFD94835L
        "emerald" in lower || "green" in lower || "sage" in lower -> 0xFF1E5B45L
        "olive" in lower || "khaki" in lower -> 0xFF2E473BL
        "pink" in lower || "rose" in lower || "blush" in lower -> 0xFFD89CA4L
        "yellow" in lower || "mustard" in lower || "gold" in lower || "marigold" in lower -> 0xFFD69428L
        "beige" in lower || "champagne" in lower || "tan" in lower -> 0xFFD9C6A5L
        "brown" in lower || "cognac" in lower -> 0xFF6B3E26L
        else -> 0xFF666672L
    }
}

private data class GarmentPreset(
    val chipLabel: String,
    val defaultName: String,
    val category: String,
    val subcategory: String,
    val fabric: String,
    val fit: String,
    val care: String,
    val occasions: Set<String>,
    val seasons: Set<String>
)

private val quickGarmentPresets = listOf(
    GarmentPreset(
        chipLabel = "Banarasi / Silk Saree",
        defaultName = "Handloom Zari Border Saree",
        category = GarmentCategory.SETS.label,
        subcategory = "Saree & Blouse",
        fabric = "Katan Silk",
        fit = "Classic Drape",
        care = "Dry clean only · Store in muslin",
        occasions = setOf("Wedding", "Festive"),
        seasons = setOf("Festive", "All-Season")
    ),
    GarmentPreset(
        chipLabel = "Chanderi Kurta",
        defaultName = "Handwoven Straight Kurta",
        category = GarmentCategory.ETHNIC.label,
        subcategory = "Straight Kurta",
        fabric = "Chanderi Cotton Silk",
        fit = "Tailored",
        care = "Gentle hand wash cold",
        occasions = setOf("Festive", "Work", "Everyday"),
        seasons = setOf("All-Season", "Summer")
    ),
    GarmentPreset(
        chipLabel = "Anarkali / Lehenga",
        defaultName = "Flared Chanderi Anarkali Set",
        category = GarmentCategory.SETS.label,
        subcategory = "Anarkali Set",
        fabric = "Chanderi Silk",
        fit = "Flared",
        care = "Dry clean only",
        occasions = setOf("Wedding", "Festive"),
        seasons = setOf("Festive", "Winter")
    ),
    GarmentPreset(
        chipLabel = "Jutti / Loafers",
        defaultName = "Handcrafted Leather Jutti",
        category = GarmentCategory.FOOTWEAR.label,
        subcategory = "Jutti / Loafers",
        fabric = "Full-Grain Leather",
        fit = "True to Size",
        care = "Wipe clean & store in dust bag",
        occasions = setOf("Festive", "Wedding", "Everyday"),
        seasons = setOf("All-Season")
    ),
    GarmentPreset(
        chipLabel = "Jhumkas / Clutch / Watch",
        defaultName = "Antique Gold Jhumkas & Silk Potli",
        category = GarmentCategory.ACCESSORIES.label,
        subcategory = "Jewelry & Bag",
        fabric = "Brass & Handloom Silk",
        fit = "One Size",
        care = "Keep dry in velvet pouch",
        occasions = setOf("Festive", "Wedding", "Everyday"),
        seasons = setOf("All-Season")
    ),
    GarmentPreset(
        chipLabel = "Palazzo / Trousers",
        defaultName = "Pleated Wide-Leg Trousers",
        category = GarmentCategory.BOTTOMS.label,
        subcategory = "Palazzo / Trousers",
        fabric = "Wool-Tencel Blend",
        fit = "Relaxed Tapered",
        care = "Steam & dry clean",
        occasions = setOf("Festive", "Work", "Interview", "Travel"),
        seasons = setOf("All-Season", "Winter")
    ),
    GarmentPreset(
        chipLabel = "Bandhgala / Blazer",
        defaultName = "Raw Silk Nehru Bandhgala",
        category = GarmentCategory.OUTERWEAR.label,
        subcategory = "Bandhgala Jacket",
        fabric = "Tussar Raw Silk",
        fit = "Structured",
        care = "Dry clean only",
        occasions = setOf("Wedding", "Festive", "Work"),
        seasons = setOf("All-Season", "Winter")
    ),
    GarmentPreset(
        chipLabel = "Midi / Slip Dress",
        defaultName = "Satin Bias-Cut Midi Dress",
        category = GarmentCategory.SETS.label,
        subcategory = "Midi Dress",
        fabric = "Silk Satin",
        fit = "Bias Fluid",
        care = "Dry clean or cold hand wash",
        occasions = setOf("Dinner", "Festive", "Evening"),
        seasons = setOf("All-Season", "Summer")
    ),
    GarmentPreset(
        chipLabel = "Poplin / Mandarin Top",
        defaultName = "Crisp Cotton Poplin Shirt",
        category = GarmentCategory.TOPS.label,
        subcategory = "Button-Down Shirt",
        fabric = "Giza Cotton",
        fit = "Tailored",
        care = "Machine wash cold",
        occasions = setOf("Work", "Interview", "Everyday"),
        seasons = setOf("All-Season")
    ),
    GarmentPreset(
        chipLabel = "Evening Co-ord",
        defaultName = "Relaxed Linen Co-ord Set",
        category = GarmentCategory.SETS.label,
        subcategory = "Co-ord Set",
        fabric = "European Linen",
        fit = "Relaxed",
        care = "Machine wash cold gentle",
        occasions = setOf("Travel", "Everyday", "Work"),
        seasons = setOf("Summer", "All-Season")
    )
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddGarmentScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit,
    initialCategory: String? = null
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val tokens = LocalAtelierTokens.current
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val recognitionState by viewModel.recognitionState.collectAsStateWithLifecycle()
    val garmentsUi by viewModel.garmentsState.collectAsStateWithLifecycle()
    val existingGarments = (garmentsUi as? UiState.Success)?.data.orEmpty()

    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    var pendingCaptureFile by remember { mutableStateOf<File?>(null) }
    var cleanStudioFrame by remember { mutableStateOf(true) }
    var isProcessingPhoto by remember { mutableStateOf(false) }

    val resolvedInitialCategory = remember(initialCategory) {
        val raw = initialCategory?.trim()
        if (raw.isNullOrBlank()) {
            GarmentCategory.ETHNIC.label
        } else {
            GarmentCategory.entries.firstOrNull {
                it.label.equals(raw, ignoreCase = true) || it.name.equals(raw, ignoreCase = true)
            }?.label ?: GarmentCategory.ETHNIC.label
        }
    }

    var name by remember { mutableStateOf("") }
    var category by remember(resolvedInitialCategory) { mutableStateOf(resolvedInitialCategory) }
    var subcategory by remember { mutableStateOf("") }
    var colorName by remember { mutableStateOf("Warm Ivory") }
    var colorHex by remember { mutableLongStateOf(0xFFF4F0E8L) }
    var fabric by remember { mutableStateOf("Cotton") }
    var pattern by remember { mutableStateOf("Solid") }
    var fit by remember { mutableStateOf("Regular") }
    var brand by remember { mutableStateOf("") }
    var selectedOccasions by remember(resolvedInitialCategory) {
        mutableStateOf(
            if (resolvedInitialCategory == GarmentCategory.ETHNIC.label || resolvedInitialCategory == GarmentCategory.SETS.label) {
                setOf("Festive", "Wedding", "Everyday")
            } else {
                setOf("Everyday", "Work")
            }
        )
    }
    var selectedSeasons by remember { mutableStateOf(setOf("All-Season")) }
    var condition by remember { mutableStateOf("Great") }
    var careInstructions by remember { mutableStateOf("Gentle wash cold") }
    var priceText by remember { mutableStateOf("") }
    var purchaseDate by remember { mutableStateOf("") }
    var aiConfidence by remember { mutableStateOf(0.0) }
    var validationError by remember { mutableStateOf<String?>(null) }
    var permissionNotice by remember { mutableStateOf<String?>(null) }
    var selectedPresetLabel by remember { mutableStateOf<String?>(null) }
    var lastPresetDefaultName by remember { mutableStateOf<String?>(null) }
    var selectedWearStyleOverride by remember { mutableStateOf<WearStyleCategory?>(null) }

    LaunchedEffect(recognitionState) {
        if (recognitionState is RecognitionUiState.Recognized) {
            val r = (recognitionState as RecognitionUiState.Recognized).result
            if (name.isBlank() || name == lastPresetDefaultName) name = r.name
            category = r.category
            subcategory = r.subcategory
            colorName = r.color
            colorHex = matchColorHex(r.color)
            fabric = r.fabric
            pattern = r.pattern
            fit = r.fit
            if (r.occasions.isNotEmpty()) selectedOccasions = r.occasions.toSet()
            if (r.seasons.isNotEmpty()) selectedSeasons = r.seasons.toSet()
            careInstructions = r.careInstructions
            aiConfidence = r.confidence
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            pendingCaptureFile?.delete()
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isProcessingPhoto = true
                val saved = withContext(Dispatchers.IO) { copyAndCompressImageToInternal(context, uri) }
                if (saved != null) {
                    imageUri = saved
                    permissionNotice = null
                } else {
                    permissionNotice = "Unable to safely process selected photo. Please try another image."
                }
                isProcessingPhoto = false
                viewModel.resetRecognition()
            }
        }
    }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val capture = pendingCameraUri
        val tempFile = pendingCaptureFile
        pendingCameraUri = null
        pendingCaptureFile = null
        if (success && capture != null) {
            scope.launch {
                isProcessingPhoto = true
                val saved = withContext(Dispatchers.IO) {
                    val compressed = copyAndCompressImageToInternal(context, capture)
                    tempFile?.delete()
                    compressed
                }
                if (saved != null) {
                    imageUri = saved
                    permissionNotice = null
                } else {
                    permissionNotice = "Unable to safely process captured photo. Please try again."
                }
                isProcessingPhoto = false
                viewModel.resetRecognition()
            }
        } else {
            tempFile?.delete()
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val (captureFile, captureUri) = createCaptureTarget(context)
            pendingCaptureFile = captureFile
            pendingCameraUri = captureUri
            takePictureLauncher.launch(captureUri)
        } else {
            permissionNotice = "Camera permission denied. Use the Gallery picker to select a photo with zero storage permissions."
        }
    }

    val duplicateMatch = remember(name, colorName, existingGarments) {
        if (name.isBlank()) null
        else existingGarments.firstOrNull {
            it.name.equals(name.trim(), ignoreCase = true) && it.color.equals(colorName.trim(), ignoreCase = true)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            EditorialTopBar(
                eyebrow = "NEW ARCHIVE PIECE",
                title = "Add to Wardrobe",
                onBack = onBack,
                backTestTag = "add_garment_back_btn"
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 700.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    EditorialTagPill(
                        text = if (imageUri != null) "01 PHOTO ✓" else "01 PHOTO",
                        containerColor = if (imageUri != null) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                        contentColor = if (imageUri != null) tokens.cobaltAccent else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    EditorialTagPill(
                        text = if (recognitionState is RecognitionUiState.Recognized) "02 AI TAG ✓" else "02 AI TAG",
                        containerColor = if (recognitionState is RecognitionUiState.Recognized) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                        contentColor = if (recognitionState is RecognitionUiState.Recognized) tokens.cobaltAccent else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    EditorialTagPill(
                        text = if (name.isNotBlank()) "03 DETAILS ✓" else "03 DETAILS",
                        containerColor = if (name.isNotBlank()) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                        contentColor = if (name.isNotBlank()) tokens.cobaltAccent else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "QUICK DRESS & GARMENT TEMPLATES",
                        style = EditorialEyebrowStyle,
                        color = tokens.vermilionCampaign
                    )
                    val orderedPresets = remember(initialCategory) {
                        if (initialCategory.isNullOrBlank()) quickGarmentPresets
                        else quickGarmentPresets.sortedByDescending { it.category.equals(initialCategory, ignoreCase = true) }
                    }
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.testTag("add_garment_presets_row")
                    ) {
                        items(orderedPresets, key = { it.chipLabel }) { preset ->
                            EditorialSelectableChip(
                                label = preset.chipLabel,
                                selected = selectedPresetLabel == preset.chipLabel,
                                onClick = {
                                    selectedPresetLabel = preset.chipLabel
                                    if (name.isBlank() || name == lastPresetDefaultName) {
                                        name = preset.defaultName
                                    }
                                    lastPresetDefaultName = preset.defaultName
                                    category = preset.category
                                    subcategory = preset.subcategory
                                    fabric = preset.fabric
                                    fit = preset.fit
                                    careInstructions = preset.care
                                    selectedOccasions = preset.occasions
                                    selectedSeasons = preset.seasons
                                    selectedWearStyleOverride = null
                                    validationError = null
                                }
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.large)
                        .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.large)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (isProcessingPhoto) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(MaterialTheme.shapes.medium)
                                .background(MaterialTheme.colorScheme.surfaceContainerLow),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(modifier = Modifier.size(26.dp), strokeWidth = 2.dp)
                                Spacer(Modifier.height(8.dp))
                                Text("Optimizing studio image...", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    } else if (imageUri != null) {
                        AsyncImage(
                            model = ImageRequest.Builder(context).data(imageUri).size(900).crossfade(true).build(),
                            imageLoader = ZariImageLoader.get(context),
                            contentDescription = "Captured garment preview",
                            contentScale = if (cleanStudioFrame) ContentScale.Fit else ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .clip(MaterialTheme.shapes.medium)
                                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Clean Studio Matte Frame", style = MaterialTheme.typography.bodyMedium)
                            Switch(checked = cleanStudioFrame, onCheckedChange = { cleanStudioFrame = it })
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(152.dp)
                                .clip(MaterialTheme.shapes.medium)
                                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                                .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.medium)
                                .padding(horizontal = 20.dp, vertical = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.CameraAlt,
                                        contentDescription = null,
                                        tint = tokens.cobaltAccent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Text(
                                    text = "GARMENT PHOTO STUDIO",
                                    style = EditorialEyebrowStyle,
                                    color = tokens.vermilionCampaign,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "Capture with camera or select via Android Photo Picker",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = {
                                permissionNotice = null
                                val granted = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.CAMERA
                                ) == PackageManager.PERMISSION_GRANTED
                                if (granted) {
                                    val (captureFile, uri) = createCaptureTarget(context)
                                    pendingCaptureFile = captureFile
                                    pendingCameraUri = uri
                                    takePictureLauncher.launch(uri)
                                } else {
                                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                }
                            },
                            colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(contentColor = tokens.cobaltAccent),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("capture_camera_btn"),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Icon(Icons.Outlined.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Camera")
                        }
                        OutlinedButton(
                            onClick = {
                                permissionNotice = null
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(contentColor = tokens.cobaltAccent),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("pick_photo_btn"),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Icon(Icons.Outlined.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Gallery")
                        }
                    }

                    if (permissionNotice != null) {
                        Text(
                            text = permissionNotice.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = tokens.vermilionCampaign
                        )
                    }

                    if (imageUri != null) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceContainerLow, MaterialTheme.shapes.medium)
                                .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.medium)
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("AI Garment Tagging Consent", style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "Allow Gemini via Firebase AI Logic to inspect this garment photo and suggest fabric, color & category tags.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = prefs.aiPhotoConsent,
                                    onCheckedChange = viewModel::setAiPhotoConsent
                                )
                            }
                            Button(
                                onClick = {
                                    val target = imageUri ?: return@Button
                                    scope.launch {
                                        val bmp = withContext(Dispatchers.IO) { loadDownsampledBitmapFromUri(context, target, 1024) }
                                        if (bmp != null) {
                                            viewModel.analyzeGarmentBitmap(bmp)
                                        }
                                    }
                                },
                                enabled = prefs.aiPhotoConsent && recognitionState !is RecognitionUiState.Analyzing,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("analyze_garment_ai_btn"),
                                shape = MaterialTheme.shapes.medium
                            ) {
                                if (recognitionState is RecognitionUiState.Analyzing) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text("Analyzing with Gemini...")
                                } else {
                                    Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Auto-Tag with Zari AI")
                                }
                            }

                            when (val rState = recognitionState) {
                                is RecognitionUiState.Recognized -> {
                                    val pct = (rState.result.confidence * 100).roundToInt()
                                    Text(
                                        text = "AI tags applied (honest confidence: $pct%). Verify and edit below.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = tokens.cobaltAccent
                                    )
                                }
                                is RecognitionUiState.Failed -> {
                                    Text(
                                        text = rState.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = tokens.vermilionCampaign
                                    )
                                }
                                else -> Unit
                            }
                        }
                    }
                }

                if (duplicateMatch != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(tokens.vermilionContainer, MaterialTheme.shapes.medium)
                            .border(0.75.dp, tokens.vermilionCampaign.copy(alpha = 0.5f), MaterialTheme.shapes.medium)
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = tokens.onVermilionContainer)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Possible duplicate: \"${duplicateMatch.name}\" (${duplicateMatch.color}) is already in your archive.",
                            style = MaterialTheme.typography.bodySmall,
                            color = tokens.onVermilionContainer
                        )
                    }
                }

                HorizontalDivider(thickness = 0.75.dp, color = tokens.hairlineBorder)

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(100); validationError = null },
                    label = { Text("Garment Name *") },
                    placeholder = { Text("e.g. Ivory Chanderi Kurta") },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("garment_name_input")
                )

                Text("Category", style = MaterialTheme.typography.titleMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GarmentCategory.entries.forEach { cat ->
                        EditorialSelectableChip(
                            label = cat.label,
                            selected = category == cat.label,
                            onClick = { category = cat.label },
                            modifier = Modifier.testTag("add_garment_cat_${cat.name.lowercase()}")
                        )
                    }
                }

                val effectiveWearStyle = remember(
                    selectedWearStyleOverride,
                    name,
                    category,
                    subcategory,
                    fabric,
                    brand,
                    selectedOccasions
                ) {
                    selectedWearStyleOverride ?: WearStyleCategory.classify(
                        Garment(
                            name = name,
                            category = category,
                            subcategory = subcategory,
                            fabric = fabric,
                            brand = brand,
                            occasions = selectedOccasions.toList()
                        )
                    )
                }

                Text("Wear Style", style = MaterialTheme.typography.titleMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WearStyleCategory.entries.forEach { style ->
                        EditorialSelectableChip(
                            label = "${style.label} Wear",
                            selected = effectiveWearStyle == style,
                            onClick = { selectedWearStyleOverride = style },
                            modifier = Modifier.testTag("add_garment_style_${style.name.lowercase()}")
                        )
                    }
                }

                Text("Color Swatch", style = MaterialTheme.typography.titleMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    colorSwatches.forEach { (label, hex) ->
                        val selected = colorName == label
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (selected) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surface
                                )
                                .border(
                                    width = if (selected) 1.5.dp else 0.75.dp,
                                    color = if (selected) tokens.cobaltAccent else tokens.hairlineBorder,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable {
                                    colorName = label
                                    colorHex = hex
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(Color(hex.toInt()))
                                    .border(0.75.dp, MaterialTheme.colorScheme.outline, CircleShape)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(label, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = subcategory,
                        onValueChange = { subcategory = it },
                        label = { Text("Subcategory") },
                        placeholder = { Text("Kurta / Sneaker") },
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = fabric,
                        onValueChange = { fabric = it },
                        label = { Text("Fabric") },
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = pattern,
                        onValueChange = { pattern = it },
                        label = { Text("Pattern") },
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = fit,
                        onValueChange = { fit = it },
                        label = { Text("Fit") },
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = brand,
                        onValueChange = { brand = it },
                        label = { Text("Brand") },
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it.filter { ch -> ch.isDigit() }.take(8) },
                        label = { Text("Price (₹ INR)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.weight(1f)
                    )
                }

                Text("Occasions", style = MaterialTheme.typography.titleMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Everyday", "Work", "College", "Festive", "Wedding", "Travel", "Interview").forEach { occ ->
                        EditorialSelectableChip(
                            label = occ,
                            selected = occ in selectedOccasions,
                            onClick = {
                                selectedOccasions = if (occ in selectedOccasions) selectedOccasions - occ else selectedOccasions + occ
                            }
                        )
                    }
                }

                Text("Seasons", style = MaterialTheme.typography.titleMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("All-Season", "Summer", "Monsoon", "Winter", "Festive").forEach { sea ->
                        EditorialSelectableChip(
                            label = sea,
                            selected = sea in selectedSeasons,
                            onClick = {
                                selectedSeasons = if (sea in selectedSeasons) selectedSeasons - sea else selectedSeasons + sea
                            }
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = condition,
                        onValueChange = { condition = it },
                        label = { Text("Condition") },
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = purchaseDate,
                        onValueChange = { purchaseDate = it },
                        label = { Text("Purchased (YYYY-MM)") },
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = careInstructions,
                    onValueChange = { careInstructions = it },
                    label = { Text("Care Instructions") },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                )

                val previewDraft = remember(name, category, subcategory, colorName, colorHex, fabric, selectedOccasions) {
                    Garment(
                        id = "draft_preview",
                        name = name.ifBlank { subcategory.ifBlank { category } },
                        category = category,
                        subcategory = subcategory,
                        color = colorName,
                        colorHex = colorHex,
                        fabric = fabric,
                        occasions = selectedOccasions.toList()
                    )
                }
                val previewPairings = remember(previewDraft, existingGarments) {
                    OutfitEngine.outfitsForGarment(previewDraft, existingGarments)
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.medium)
                        .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.medium)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "DIGITAL WARDROBE IMPACT",
                        style = EditorialEyebrowStyle,
                        color = tokens.cobaltAccent
                    )
                    Text(
                        text = if (previewPairings.isNotEmpty()) {
                            "Unlocks ${previewPairings.size} instant outfit look(s) with your existing pieces (e.g., ${previewPairings.first().title})."
                        } else {
                            "Saves directly into your Digital Wardrobe for Today HQ, Style Studio, and Zari AI."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (validationError != null) {
                    Text(
                        text = validationError.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = tokens.vermilionCampaign
                    )
                }

                Button(
                    onClick = {
                        if (name.trim().isBlank()) {
                            validationError = "Please enter a garment name before saving."
                            return@Button
                        }
                        val styleTags = setOf("ethnic", "ethnic wear", "western", "western wear", "fusion", "indo-western", "indowestern")
                        val cleanedOccasions = selectedOccasions.filterNot { it.trim().lowercase() in styleTags }
                        val garmentOccasions = (listOf(effectiveWearStyle.label) + cleanedOccasions).distinct().take(10)
                        val garment = Garment(
                            name = name.trim(),
                            category = category,
                            subcategory = subcategory.trim(),
                            color = colorName.trim(),
                            colorHex = colorHex,
                            fabric = fabric.trim(),
                            pattern = pattern.trim(),
                            fit = fit.trim(),
                            brand = brand.trim(),
                            occasions = garmentOccasions,
                            seasons = selectedSeasons.toList(),
                            condition = condition.trim(),
                            careInstructions = careInstructions.trim(),
                            priceInr = priceText.toLongOrNull() ?: 0L,
                            purchaseDate = purchaseDate.trim(),
                            imageUri = imageUri?.toString().orEmpty(),
                            aiConfidence = aiConfidence
                        )
                        viewModel.addGarment(garment) {
                            onBack()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("save_garment_button"),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text("Save to Wardrobe")
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

private fun createCaptureTarget(context: Context): Pair<File, Uri> {
    val dir = File(context.cacheDir, "captures").apply { mkdirs() }
    val file = File(dir, "garment_${System.currentTimeMillis()}.jpg")
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    return file to uri
}

private fun copyAndCompressImageToInternal(context: Context, sourceUri: Uri): Uri? {
    return try {
        val rawBitmap = loadDownsampledBitmapFromUri(context, sourceUri, maxDim = 1280) ?: return null
        val maxDim = 1280
        val scaled = if (rawBitmap.width > maxDim || rawBitmap.height > maxDim) {
            val ratio = maxDim.toFloat() / maxOf(rawBitmap.width, rawBitmap.height).toFloat()
            Bitmap.createScaledBitmap(
                rawBitmap,
                (rawBitmap.width * ratio).toInt().coerceAtLeast(1),
                (rawBitmap.height * ratio).toInt().coerceAtLeast(1),
                true
            )
        } else rawBitmap

        val dir = File(context.filesDir, "wardrobe").apply { mkdirs() }
        val outFile = File(dir, "g_${System.currentTimeMillis()}.jpg")
        FileOutputStream(outFile).use { fos ->
            scaled.compress(Bitmap.CompressFormat.JPEG, 86, fos)
        }
        Uri.fromFile(outFile)
    } catch (_: Exception) {
        null
    }
}

private fun loadDownsampledBitmapFromUri(context: Context, uri: Uri, maxDim: Int): Bitmap? {
    return try {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, bounds)
        }
        var sampleSize = 1
        while ((bounds.outWidth / sampleSize) > maxDim * 2 || (bounds.outHeight / sampleSize) > maxDim * 2) {
            sampleSize *= 2
        }
        val opts = BitmapFactory.Options().apply { inSampleSize = sampleSize.coerceAtLeast(1) }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, opts)
        }
    } catch (_: Exception) {
        null
    }
}
