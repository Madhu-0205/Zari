package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ai.AiChatMessage
import com.example.core.localizedCopy
import com.example.data.model.CatalogData
import com.example.data.model.Garment
import com.example.data.model.GarmentCategory
import com.example.data.model.OutfitSource
import com.example.data.model.SavedOutfit
import com.example.data.model.UserProfile
import com.example.domain.OutfitEngine
import com.example.ui.MainViewModel
import com.example.ui.UiState
import com.example.ui.components.EditorialBannerCard
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.EditorialSelectableChip
import com.example.ui.components.EditorialTagPill
import com.example.ui.components.GarmentVisualThumbnail
import com.example.ui.components.ProductEditorialCard
import com.example.ui.theme.EditorialEyebrowStyle
import com.example.ui.theme.LocalAtelierTokens

private data class QuickPromptSuggestion(val label: String, val prompt: String)

private data class AiOccasionOption(val tagKey: String, val label: String)

private val aiOccasionOptions = listOf(
    AiOccasionOption("all", "All"),
    AiOccasionOption("festive", "Festive & Puja"),
    AiOccasionOption("wedding", "Wedding & Sangeet"),
    AiOccasionOption("indowestern", "Indo-Western"),
    AiOccasionOption("regional", "Regional Tradition"),
    AiOccasionOption("office", "Office & Interview"),
    AiOccasionOption("travel", "Travel & Monsoon"),
    AiOccasionOption("casual", "Casual & Campus")
)

private fun quickPromptsForOccasion(occasion: String): List<QuickPromptSuggestion> = when (occasion) {
    "Festive & Puja" -> listOf(
        QuickPromptSuggestion("Puja kurta edit", "Style a breathable handloom kurta or saree look for morning Puja using my clean archive, and tell me what is missing."),
        QuickPromptSuggestion("Festive layering", "Layer my Ethnic wear with a bandhgala or dupatta for an evening festive gathering."),
        QuickPromptSuggestion("Jutti & silver accent", "Suggest festive footwear and accessories to elevate my clean ethnic pieces, and flag any missing items."),
        QuickPromptSuggestion("Smart Buy check", "Which festive catalog piece complements my existing archive best?")
    )
    "Wedding & Sangeet" -> listOf(
        QuickPromptSuggestion("Sangeet evening", "Build a polished Sangeet outfit from my wardrobe with effortless movement, plus note missing pieces."),
        QuickPromptSuggestion("Haldi sunlight look", "Compose a bright daytime Haldi look suited for Indian humidity from my clean pieces."),
        QuickPromptSuggestion("Reception tailoring", "Style a formal Indian reception look balancing heritage craft and sharp structure."),
        QuickPromptSuggestion("Wedding guest gap", "Compare catalog pieces that upgrade my wedding guest rotation")
    )
    "Indo-Western" -> listOf(
        QuickPromptSuggestion("Kurta + tailored cut", "Style an Indo-Western fusion outfit mixing ethnic craft with structured pieces from my closet."),
        QuickPromptSuggestion("Bandhgala over tee", "Layer a bandhgala or overshirt cleanly for a contemporary dinner look."),
        QuickPromptSuggestion("Fusion missing check", "What pieces are missing to unlock more Indo-Western looks from my wardrobe?"),
        QuickPromptSuggestion("Smart Buy fusion", "Which fusion piece in Discover pairs across both ethnic and western items I own?")
    )
    "Regional Tradition" -> listOf(
        QuickPromptSuggestion("Banarasi & Chanderi", "Suggest a North or Central Indian Chanderi / Banarasi inspired look from my available clothes and what is missing."),
        QuickPromptSuggestion("Kanjeevaram & South", "How can I assemble a South Indian temple-gold / Kasavu inspired outfit from my closet, and what pieces do I lack?"),
        QuickPromptSuggestion("Punjabi & Garba Festive", "Build a Punjabi Sangeet or Gujarati Garba inspired look from my wardrobe and name missing items.")
    )
    "Office & Interview" -> listOf(
        QuickPromptSuggestion("Executive crisp", "Build a breathable office outfit from my clean wardrobe."),
        QuickPromptSuggestion("Mandarin smart casual", "Combine Indian handloom tailoring with smart trousers for work."),
        QuickPromptSuggestion("Client presentation", "Give me a confident, understated look for a formal meeting."),
        QuickPromptSuggestion("3-day workweek", "Plan 3 cohesive work outfits with minimal repeats from my wardrobe.")
    )
    "Travel & Monsoon" -> listOf(
        QuickPromptSuggestion("3-day capsule pack", "Build a compact 3-day Indian travel packing edit from my clean wardrobe."),
        QuickPromptSuggestion("Monsoon breathable", "Recommend a quick-dry, monsoon-friendly outfit from my clean archive."),
        QuickPromptSuggestion("Airport to dinner", "Give me a versatile travel look that transitions smoothly to dinner.")
    )
    "Casual & Campus" -> listOf(
        QuickPromptSuggestion("Effortless daily", "What comfortable Indian or western everyday outfit should I wear today?"),
        QuickPromptSuggestion("Handloom relaxed", "Style my khadi or cotton pieces for a relaxed coffee or campus afternoon."),
        QuickPromptSuggestion("Re-wear unworn gem", "Build a fresh casual outfit around my least-worn garment.")
    )
    else -> listOf(
        QuickPromptSuggestion("Wear today", "Suggest an Indian-first outfit for today using my clean wardrobe, and tell me what pieces are missing."),
        QuickPromptSuggestion("What is missing?", "Audit my available wardrobe across dresses, tops, bottoms, footwear & accessories and list what is missing."),
        QuickPromptSuggestion("Wedding look", "Help me dress for a wedding & sangeet from my closet."),
        QuickPromptSuggestion("Indo-Western", "Style ethnic wear in a contemporary Indo-Western way."),
        QuickPromptSuggestion("Puja heritage", "Create a breathable festive puja outfit from my archive."),
        QuickPromptSuggestion("Smart Buy check", "Which catalog item improves my wardrobe most?")
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiSaathiScreen(
    viewModel: MainViewModel,
    onOpenStyleStudio: () -> Unit,
    onOpenWardrobe: () -> Unit,
    onOpenProduct: (String) -> Unit = {},
    onOpenAddGarment: (String?) -> Unit = { onOpenWardrobe() },
    onOpenDiscover: () -> Unit = {}
) {
    val tokens = LocalAtelierTokens.current
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val copy = localizedCopy(prefs.language)
    val messages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val isStreaming by viewModel.isAiStreaming.collectAsStateWithLifecycle()
    val cooldownSeconds by viewModel.aiCooldownSeconds.collectAsStateWithLifecycle()
    val selectedOccasion by viewModel.selectedAiOccasion.collectAsStateWithLifecycle()
    val garmentsUi by viewModel.garmentsState.collectAsStateWithLifecycle()
    val profileUi by viewModel.profileState.collectAsStateWithLifecycle()
    val gapReport by viewModel.wardrobeGapReport.collectAsStateWithLifecycle()
    val banner by viewModel.statusBanner.collectAsStateWithLifecycle()

    val garments = (garmentsUi as? UiState.Success)?.data.orEmpty()
    val profile = (profileUi as? UiState.Success)?.data
    val cleanCount = remember(garments) { garments.count { !it.archived && !it.inLaundry } }
    val climateLabel = remember(profile) { profile?.climateCity?.ifBlank { "Bengaluru" } ?: "Bengaluru" }
    val quickPrompts = remember(selectedOccasion) { quickPromptsForOccasion(selectedOccasion) }
    val listState = rememberLazyListState()
    var input by remember { mutableStateOf("") }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 820.dp)
                .fillMaxSize()
        ) {
            if (banner != null) {
                EditorialBannerCard(
                    message = banner.orEmpty(),
                    onDismiss = viewModel::clearBanner,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                )
            }

            Column(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EditorialSectionHeader(
                    eyebrow = "ZARI COUTURE STYLIST · GEMINI AI",
                    title = copy.navAiSaathi,
                    actionLabel = "Closet ($cleanCount ready)",
                    onActionClick = onOpenWardrobe,
                    useCampaignAccent = true
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        EditorialTagPill(text = climateLabel.uppercase())
                        EditorialTagPill(text = "CLEAN ARCHIVE ONLY")
                        if (cooldownSeconds > 0) {
                            EditorialTagPill(
                                text = "COOLDOWN ${cooldownSeconds}S",
                                containerColor = tokens.vermilionContainer,
                                contentColor = tokens.onVermilionContainer
                            )
                        }
                    }
                    if (messages.size > 1) {
                        TextButton(
                            onClick = viewModel::resetAiChat,
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .testTag("ai_reset_chat_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.RestartAlt,
                                contentDescription = "Start new styling chat",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("New Chat", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.testTag("ai_occasion_filter_row")
            ) {
                items(aiOccasionOptions, key = { it.tagKey }) { occ ->
                    EditorialSelectableChip(
                        label = occ.label,
                        selected = selectedOccasion == occ.label,
                        onClick = { viewModel.selectAiOccasion(occ.label) },
                        modifier = Modifier.testTag("ai_occasion_chip_${occ.tagKey}")
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(quickPrompts, key = { "${selectedOccasion}_${it.label}" }) { item ->
                    EditorialSelectableChip(
                        label = item.label,
                        selected = false,
                        onClick = {
                            if (!isStreaming && cooldownSeconds == 0) {
                                viewModel.sendAiSaathiMessage(item.prompt, selectedOccasion = selectedOccasion)
                            }
                        },
                        modifier = Modifier.testTag("ai_prompt_chip")
                    )
                }
            }

            // Wardrobe Coverage & Missing-Piece Assistant Bar
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(0.75.dp, tokens.hairlineBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .testTag("ai_wardrobe_gaps_strip")
            ) {
                if (cleanCount < 2) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Add dresses, kurtas, bottoms, footwear & accessories in Wardrobe so Zari can style complete outfits.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        TextButton(
                            onClick = { onOpenAddGarment(GarmentCategory.ETHNIC.label) },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        ) {
                            Text("Add Pieces")
                        }
                    }
                } else {
                    val topGap = gapReport.missingItems.firstOrNull()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = if (topGap != null) "WARDROBE GAPS DETECTED" else "COMPLETE ARCHIVE",
                                style = EditorialEyebrowStyle,
                                color = if (topGap != null) tokens.vermilionCampaign else tokens.zariGold
                            )
                            Text(
                                text = gapReport.headline,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (topGap != null) {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                                TextButton(
                                    onClick = { onOpenAddGarment(topGap.category.label) },
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("ai_add_missing_btn")
                                ) {
                                    Text("+ ${topGap.category.label}", maxLines = 1)
                                }
                            }
                        } else {
                            TextButton(
                                onClick = onOpenDiscover,
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                            ) {
                                Text("Discover")
                            }
                        }
                    }
                }
            }

            HorizontalDivider(thickness = 0.75.dp, color = tokens.hairlineBorder)

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                itemsIndexed(messages, key = { _, m -> m.id }) { idx, msg ->
                    val isLastAssistant = !msg.isUser && idx == messages.lastIndex
                    ChatBubble(
                        message = msg,
                        garments = garments,
                        profile = profile,
                        isStreaming = isStreaming && isLastAssistant,
                        showFollowUps = isLastAssistant && !isStreaming,
                        cooldownSeconds = cooldownSeconds,
                        onSaveOutfit = { outfit -> viewModel.saveOutfit(outfit) },
                        onOpenInStudio = { ids, title, occasion ->
                            viewModel.setStudioDraft(ids, title, occasion)
                            onOpenStyleStudio()
                        },
                        onSwapRequest = {
                            if (!isStreaming && cooldownSeconds == 0) {
                                viewModel.sendAiSaathiMessage(
                                    promptText = "Keep the vibe of \"${msg.suggestedOutfitTitle ?: "that look"}\" but swap one piece using only my clean wardrobe.",
                                    selectedOccasion = selectedOccasion
                                )
                            }
                        },
                        onFollowUpClick = { prompt ->
                            if (!isStreaming && cooldownSeconds == 0) {
                                viewModel.sendAiSaathiMessage(prompt, selectedOccasion = selectedOccasion)
                            }
                        },
                        onOpenProduct = onOpenProduct,
                        onAddMissingPiece = { missingLabel ->
                            val matchedCat = GarmentCategory.entries.firstOrNull {
                                missingLabel.contains(it.label, ignoreCase = true) ||
                                    missingLabel.contains(it.name, ignoreCase = true)
                            }?.label
                            onOpenAddGarment(matchedCat)
                        },
                        onOpenDiscover = onOpenDiscover,
                        onRetry = {
                            if (!isStreaming && cooldownSeconds == 0) viewModel.retryLastAiMessage()
                        },
                        onStop = viewModel::cancelAiStreaming
                    )
                }
            }

            HorizontalDivider(thickness = 0.75.dp, color = tokens.hairlineBorder)
            Surface(color = MaterialTheme.colorScheme.surface) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = input,
                        onValueChange = { input = it.take(600) },
                        placeholder = {
                            Text(
                                text = when {
                                    cooldownSeconds > 0 -> "Quota guard active · Ready in ${cooldownSeconds}s..."
                                    selectedOccasion == "All" -> "Ask about looks, Indian weddings, packing..."
                                    else -> "Ask about $selectedOccasion outfits..."
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        maxLines = 3,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.background,
                            unfocusedContainerColor = MaterialTheme.colorScheme.background,
                            focusedBorderColor = tokens.cobaltAccent,
                            unfocusedBorderColor = tokens.hairlineBorder
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ai_saathi_input")
                    )
                    FilledIconButton(
                        onClick = {
                            if (isStreaming) {
                                viewModel.cancelAiStreaming()
                            } else {
                                val text = input.trim()
                                if (text.isNotEmpty() && cooldownSeconds == 0) {
                                    input = ""
                                    viewModel.sendAiSaathiMessage(text, selectedOccasion = selectedOccasion)
                                }
                            }
                        },
                        enabled = isStreaming || (input.isNotBlank() && cooldownSeconds == 0),
                        colors = if (isStreaming) {
                            IconButtonDefaults.filledIconButtonColors(
                                containerColor = tokens.vermilionContainer,
                                contentColor = tokens.onVermilionContainer
                            )
                        } else {
                            IconButtonDefaults.filledIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                                disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("ai_saathi_send_btn")
                    ) {
                        if (isStreaming) {
                            Icon(
                                imageVector = Icons.Outlined.Stop,
                                contentDescription = "Stop generating"
                            )
                        } else {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Send to Zari"
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChatBubble(
    message: AiChatMessage,
    garments: List<Garment>,
    profile: UserProfile?,
    isStreaming: Boolean,
    showFollowUps: Boolean,
    cooldownSeconds: Int,
    onSaveOutfit: (SavedOutfit) -> Unit,
    onOpenInStudio: (List<String>, String?, String?) -> Unit,
    onSwapRequest: () -> Unit,
    onFollowUpClick: (String) -> Unit,
    onOpenProduct: (String) -> Unit,
    onAddMissingPiece: (String) -> Unit,
    onOpenDiscover: () -> Unit,
    onRetry: () -> Unit,
    onStop: () -> Unit
) {
    val tokens = LocalAtelierTokens.current
    val containerColor = when {
        message.isUser -> MaterialTheme.colorScheme.primary
        message.isError -> tokens.vermilionContainer
        else -> MaterialTheme.colorScheme.surface
    }
    val contentColor = when {
        message.isUser -> MaterialTheme.colorScheme.onPrimary
        message.isError -> tokens.onVermilionContainer
        else -> MaterialTheme.colorScheme.onSurface
    }
    val bubbleShape = RoundedCornerShape(
        topStart = 14.dp,
        topEnd = 14.dp,
        bottomStart = if (message.isUser) 14.dp else 4.dp,
        bottomEnd = if (message.isUser) 4.dp else 14.dp
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (message.isUser) Alignment.End else Alignment.Start
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .background(containerColor, bubbleShape)
                .then(
                    if (message.isUser) Modifier
                    else Modifier.border(0.75.dp, tokens.hairlineBorder, bubbleShape)
                )
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (!message.isUser) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp),
                            tint = if (message.isError) contentColor else tokens.zariGold
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (message.isError) {
                                "ZARI AI · CONNECTION NOTICE"
                            } else if (!message.occasionTag.isNullOrBlank()) {
                                "ZARI AI · ${message.occasionTag.uppercase()}"
                            } else {
                                "ZARI AI · ATELIER"
                            },
                            style = EditorialEyebrowStyle,
                            color = if (message.isError) contentColor else tokens.zariGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (isStreaming) {
                        OutlinedButton(
                            onClick = onStop,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = tokens.cobaltAccent),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Outlined.Stop, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Stop")
                        }
                    }
                }
            } else if (!message.occasionTag.isNullOrBlank()) {
                Text(
                    text = message.occasionTag.uppercase(),
                    style = EditorialEyebrowStyle,
                    color = contentColor.copy(alpha = 0.8f)
                )
            }

            if (message.text.isBlank() && isStreaming) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = if (!message.occasionTag.isNullOrBlank()) {
                            "Curating ${message.occasionTag} look from your clean archive..."
                        } else {
                            "Composing look from your clean archive..."
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            } else {
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = contentColor
                )
            }

            val suggestedGarments = remember(message.suggestedGarmentIds, garments) {
                message.suggestedGarmentIds.mapNotNull { id -> garments.firstOrNull { it.id == id } }
            }

            if (suggestedGarments.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceContainerLow, MaterialTheme.shapes.medium)
                        .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.medium)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = message.suggestedOutfitTitle ?: "Curated Wardrobe Look",
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.weight(1f)
                        )
                        EditorialTagPill(text = message.suggestedOccasion ?: message.occasionTag ?: "Styled")
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(suggestedGarments, key = { it.id }) { g ->
                            Column(modifier = Modifier.width(78.dp)) {
                                GarmentVisualThumbnail(
                                    garment = g,
                                    modifier = Modifier.size(78.dp),
                                    cornerRadius = 10.dp
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = g.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                onSaveOutfit(
                                    SavedOutfit(
                                        title = (message.suggestedOutfitTitle ?: "Zari Look").take(100),
                                        occasion = (message.suggestedOccasion ?: message.occasionTag ?: "Styled").take(50),
                                        garmentIds = suggestedGarments.map { it.id }.take(15),
                                        explanation = message.text.take(400),
                                        source = OutfitSource.AI_SAATHI.wireValue
                                    )
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Icon(Icons.Outlined.BookmarkAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Save", maxLines = 1)
                        }
                        FilledTonalButton(
                            onClick = {
                                onOpenInStudio(
                                    suggestedGarments.map { it.id },
                                    message.suggestedOutfitTitle,
                                    message.suggestedOccasion ?: message.occasionTag
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Icon(Icons.Outlined.Palette, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Studio", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onSwapRequest,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = tokens.cobaltAccent),
                            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Icon(Icons.Outlined.Refresh, contentDescription = "Swap a piece", modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            val compareProduct = remember(message.compareProductId) {
                message.compareProductId?.let { cid -> CatalogData.products.firstOrNull { it.id == cid } }
            }
            if (compareProduct != null) {
                val analysis = remember(compareProduct, garments, profile) {
                    OutfitEngine.analyzeSmartBuy(compareProduct, garments, profile)
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceContainerLow, MaterialTheme.shapes.medium)
                        .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.medium)
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "SMART BUY COMPARISON",
                        style = EditorialEyebrowStyle,
                        color = tokens.vermilionCampaign,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    ProductEditorialCard(
                        analysis = analysis,
                        onClick = { onOpenProduct(compareProduct.id) }
                    )
                }
            }

            if (message.missingPieces.isNotEmpty() && !message.isError) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(tokens.vermilionContainer.copy(alpha = 0.45f), MaterialTheme.shapes.medium)
                        .border(0.75.dp, tokens.vermilionCampaign.copy(alpha = 0.4f), MaterialTheme.shapes.medium)
                        .padding(12.dp)
                        .testTag("ai_missing_pieces_card"),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "MISSING TO COMPLETE THIS LOOK",
                        style = EditorialEyebrowStyle,
                        color = tokens.vermilionCampaign
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        message.missingPieces.forEach { missing ->
                            EditorialTagPill(
                                text = missing,
                                containerColor = MaterialTheme.colorScheme.surface,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onAddMissingPiece(message.missingPieces.first()) },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = tokens.cobaltAccent),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("ai_bubble_add_missing_btn"),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Add to Closet", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onOpenDiscover,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = tokens.zariGold),
                            border = BorderStroke(0.75.dp, tokens.goldHairlineBorder),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("ai_bubble_discover_btn"),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Icon(Icons.Outlined.Explore, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Discover", maxLines = 1)
                        }
                    }
                }
            }

            if (message.isError || message.text == "Generation stopped.") {
                OutlinedButton(
                    onClick = onRetry,
                    enabled = cooldownSeconds == 0,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = tokens.cobaltAccent),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("ai_retry_btn"),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (cooldownSeconds > 0) "Retry (${cooldownSeconds}s)" else "Retry Request")
                }
            }

            if (showFollowUps && message.suggestedFollowUps.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    message.suggestedFollowUps.forEach { followUp ->
                        EditorialSelectableChip(
                            label = followUp,
                            selected = false,
                            onClick = { onFollowUpClick(followUp) }
                        )
                    }
                }
            }
        }
    }
}
