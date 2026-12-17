package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.UserProfile
import com.example.ui.components.EditorialSelectableChip
import com.example.ui.components.EditorialTagPill
import com.example.ui.theme.EditorialEyebrowStyle
import com.example.ui.theme.LocalAtelierTokens
import com.example.ui.theme.TabularNumericStyle

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    initialProfile: UserProfile?,
    defaultDisplayName: String,
    onSaveProfile: (UserProfile, seedStarter: Boolean) -> Unit,
    onSkip: (UserProfile) -> Unit
) {
    val tokens = LocalAtelierTokens.current
    var step by remember { mutableIntStateOf(0) }
    var preferredName by remember {
        mutableStateOf(
            initialProfile?.preferredName?.takeIf { it.isNotBlank() && it != "Guest" }
                ?: defaultDisplayName.ifBlank { "Friend" }
        )
    }
    var presentation by remember { mutableStateOf(initialProfile?.presentationPreference ?: "Gender-Inclusive") }
    var climateCity by remember { mutableStateOf(initialProfile?.climateCity ?: "Bengaluru") }
    var selectedAesthetics by remember {
        mutableStateOf(initialProfile?.aesthetics?.toSet() ?: setOf("Minimalist", "Indo-Western"))
    }
    var selectedCategories by remember {
        mutableStateOf(initialProfile?.categories?.toSet() ?: setOf("Tops", "Bottoms", "Ethnic", "Footwear"))
    }
    var selectedOccasions by remember {
        mutableStateOf(initialProfile?.occasions?.toSet() ?: setOf("Work", "Festive", "Travel"))
    }
    var lifestyle by remember { mutableStateOf(initialProfile?.lifestyle ?: "Creative & Tech Professional") }
    var spendingTier by remember { mutableStateOf(initialProfile?.spendingTier ?: "Balanced") }
    var sizeTop by remember { mutableStateOf(initialProfile?.sizeTop ?: "") }
    var sizeBottom by remember { mutableStateOf(initialProfile?.sizeBottom ?: "") }
    var sizeFootwear by remember { mutableStateOf(initialProfile?.sizeFootwear ?: "") }
    var journey by remember { mutableStateOf(initialProfile?.initialJourney ?: "Style my existing clothes") }
    var seedStarter by remember { mutableStateOf(true) }

    if (step > 0) {
        BackHandler { step -= 1 }
    }

    fun buildProfile(completed: Boolean): UserProfile = UserProfile(
        userId = initialProfile?.userId.orEmpty(),
        preferredName = preferredName.trim().ifBlank { "StyleSaathi Member" },
        presentationPreference = presentation,
        aesthetics = selectedAesthetics.toList(),
        categories = selectedCategories.toList(),
        lifestyle = lifestyle,
        occasions = selectedOccasions.toList(),
        climateCity = climateCity.trim().ifBlank { "Bengaluru" },
        preferredBrands = listOf("Nicobar", "Comet", "Fabindia", "Andamen"),
        spendingTier = spendingTier,
        stylingGoals = listOf("Maximize existing wardrobe", "Smart gap shopping"),
        sizeTop = sizeTop.trim(),
        sizeBottom = sizeBottom.trim(),
        sizeFootwear = sizeFootwear.trim(),
        initialJourney = journey,
        onboardingCompleted = completed
    )

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 22.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(modifier = Modifier.widthIn(max = 600.dp).fillMaxSize()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(14.dp)
                                .height(2.dp)
                                .background(tokens.vermilionCampaign)
                        )
                        Text(
                            text = "ATELIER BRIEF · 0${step + 1} / 04",
                            style = EditorialEyebrowStyle.merge(TabularNumericStyle),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    TextButton(
                        onClick = { onSkip(buildProfile(completed = true)) },
                        colors = androidx.compose.material3.ButtonDefaults.textButtonColors(contentColor = tokens.cobaltAccent),
                        modifier = Modifier.testTag("onboarding_skip_button")
                    ) {
                        Text("Skip Setup")
                    }
                }

                // 4-Segment Architectural Progress Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    repeat(4) { idx ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(3.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(
                                    if (idx <= step) tokens.cobaltAccent
                                    else tokens.hairlineBorder
                                )
                        )
                    }
                }

                Spacer(Modifier.height(22.dp))

                AnimatedContent(
                    targetState = step,
                    transitionSpec = {
                        val dur = if (tokens.reducedMotion) 0 else 200
                        fadeIn(tween(dur)) togetherWith fadeOut(tween(dur))
                    },
                    label = "onboarding_step",
                    modifier = Modifier.weight(1f)
                ) { activeStep ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        when (activeStep) {
                            0 -> {
                                Text(
                                    text = "Tailored to your climate and wardrobe.",
                                    style = MaterialTheme.typography.displayMedium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = "Inclusive by design: no body measurements or personal photos are ever required. Everything below is optional.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                OutlinedTextField(
                                    value = preferredName,
                                    onValueChange = { preferredName = it },
                                    label = { Text("What should we call you?") },
                                    singleLine = true,
                                    shape = MaterialTheme.shapes.medium,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("onboarding_name_input")
                                )
                                HorizontalDivider(thickness = 0.75.dp, color = tokens.hairlineBorder)
                                Text("Fashion Perspective (Optional)", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf("Gender-Inclusive", "Menswear", "Womenswear", "Fluid").forEach { opt ->
                                        EditorialSelectableChip(
                                            label = opt,
                                            selected = presentation == opt,
                                            onClick = { presentation = opt }
                                        )
                                    }
                                }
                                Text("Primary City & Climate", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf("Bengaluru", "Mumbai", "Delhi NCR", "Hyderabad", "Chennai", "Jaipur").forEach { city ->
                                        EditorialSelectableChip(
                                            label = city,
                                            selected = climateCity == city,
                                            onClick = { climateCity = city }
                                        )
                                    }
                                }
                            }

                            1 -> {
                                Text(
                                    text = "Define your visual signatures.",
                                    style = MaterialTheme.typography.displayMedium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text("Aesthetic Directions", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(
                                        "Minimalist", "Heritage Ethnic", "Indo-Western",
                                        "Streetwear", "Quiet Luxury", "Executive", "Sustainable"
                                    ).forEach { aes ->
                                        EditorialSelectableChip(
                                            label = aes,
                                            selected = aes in selectedAesthetics,
                                            onClick = {
                                                selectedAesthetics = if (aes in selectedAesthetics) {
                                                    selectedAesthetics - aes
                                                } else {
                                                    selectedAesthetics + aes
                                                }
                                            }
                                        )
                                    }
                                }
                                HorizontalDivider(thickness = 0.75.dp, color = tokens.hairlineBorder)
                                Text("Core Wardrobe Pillars", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf("Tops", "Bottoms", "Ethnic", "Outerwear", "Footwear", "Accessories", "Dresses & Sets").forEach { cat ->
                                        EditorialSelectableChip(
                                            label = cat,
                                            selected = cat in selectedCategories,
                                            onClick = {
                                                selectedCategories = if (cat in selectedCategories) {
                                                    selectedCategories - cat
                                                } else {
                                                    selectedCategories + cat
                                                }
                                            }
                                        )
                                    }
                                }
                            }

                            2 -> {
                                Text(
                                    text = "Your weekly rhythm and comfort tier.",
                                    style = MaterialTheme.typography.displayMedium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text("Key Occasions", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf("Work", "College", "Wedding", "Festive", "Travel", "Casual", "Interview").forEach { occ ->
                                        EditorialSelectableChip(
                                            label = occ,
                                            selected = occ in selectedOccasions,
                                            onClick = {
                                                selectedOccasions = if (occ in selectedOccasions) {
                                                    selectedOccasions - occ
                                                } else {
                                                    selectedOccasions + occ
                                                }
                                            }
                                        )
                                    }
                                }
                                OutlinedTextField(
                                    value = lifestyle,
                                    onValueChange = { lifestyle = it },
                                    label = { Text("Daily Context / Role (Optional)") },
                                    singleLine = true,
                                    shape = MaterialTheme.shapes.medium,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                HorizontalDivider(thickness = 0.75.dp, color = tokens.hairlineBorder)
                                Text("Spending Comfort", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf("Value-Focused", "Balanced", "Investment Luxury").forEach { tier ->
                                        EditorialSelectableChip(
                                            label = tier,
                                            selected = spendingTier == tier,
                                            onClick = { spendingTier = tier }
                                        )
                                    }
                                }
                            }

                            3 -> {
                                Text(
                                    text = "Choose where you begin.",
                                    style = MaterialTheme.typography.displayMedium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                listOf(
                                    "Style my existing clothes" to "Instant daily looks & AI Saathi styling from your closet.",
                                    "Build my digital wardrobe" to "Photograph or pick garments to unlock analytics.",
                                    "Explore fashion inspiration" to "Browse curated Indian & global stories with Smart Buy checks."
                                ).forEachIndexed { idx, (title, subtitle) ->
                                    val isSelected = journey == title
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(MaterialTheme.shapes.medium)
                                            .background(MaterialTheme.colorScheme.surface)
                                            .border(
                                                width = if (isSelected) 1.5.dp else 0.75.dp,
                                                color = if (isSelected) tokens.cobaltAccent else tokens.hairlineBorder,
                                                shape = MaterialTheme.shapes.medium
                                            )
                                            .clickable { journey = title }
                                            .padding(16.dp),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        EditorialTagPill(
                                            text = "0${idx + 1}",
                                            containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
                                            contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Column {
                                            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                                            Spacer(Modifier.height(3.dp))
                                            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }

                                Text("Voluntary Fit Labels (Optional)", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = sizeTop,
                                        onValueChange = { sizeTop = it },
                                        label = { Text("Top") },
                                        placeholder = { Text("M") },
                                        singleLine = true,
                                        shape = MaterialTheme.shapes.medium,
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = sizeBottom,
                                        onValueChange = { sizeBottom = it },
                                        label = { Text("Bottom") },
                                        placeholder = { Text("32") },
                                        singleLine = true,
                                        shape = MaterialTheme.shapes.medium,
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = sizeFootwear,
                                        onValueChange = { sizeFootwear = it },
                                        label = { Text("Shoe") },
                                        placeholder = { Text("UK 9") },
                                        singleLine = true,
                                        shape = MaterialTheme.shapes.medium,
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.medium)
                                        .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.medium)
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            "Include 6-piece starter capsule",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            "Pre-loads editable Indian & contemporary staples so Today HQ works immediately.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Switch(checked = seedStarter, onCheckedChange = { seedStarter = it })
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                HorizontalDivider(thickness = 0.75.dp, color = tokens.hairlineBorder)
                Spacer(Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (step > 0) {
                        OutlinedButton(
                            onClick = { step -= 1 },
                            colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(contentColor = tokens.cobaltAccent),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Text("Back")
                        }
                    }
                    Button(
                        onClick = {
                            if (step < 3) {
                                step += 1
                            } else {
                                onSaveProfile(buildProfile(completed = true), seedStarter)
                            }
                        },
                        modifier = Modifier
                            .weight(1.5f)
                            .height(50.dp)
                            .testTag("onboarding_next_button"),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Text(if (step < 3) "Continue" else "Enter StyleSaathi")
                    }
                }
            }
        }
    }
}
