package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.RotateLeft
import androidx.compose.material.icons.automirrored.outlined.RotateRight
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.FlipToFront
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.ZoomIn
import androidx.compose.material.icons.outlined.ZoomOut
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.data.model.Garment
import com.example.data.model.OutfitSource
import com.example.data.model.SavedOutfit
import com.example.domain.OutfitEngine
import com.example.ui.theme.EditorialEyebrowStyle
import com.example.ui.theme.LocalAtelierTokens
import com.example.ui.theme.TabularNumericStyle
import kotlin.math.roundToInt

enum class StudioBoardBackdrop(val id: String, val label: String) {
    ATELIER_PAPER("paper", "Atelier Paper"),
    SLATE_FOLIO("slate", "Slate Folio"),
    WARM_LINEN("linen", "Warm Linen")
}

data class StudioCanvasTransform(
    val xFrac: Float,
    val yFrac: Float,
    val scale: Float = 1f,
    val rotationDeg: Float = 0f,
    val zOrder: Int = 0
)

fun defaultStudioTransform(slotName: String, fallbackIndex: Int = 0): StudioCanvasTransform = when (slotName) {
    "TOP_OR_KURTA" -> StudioCanvasTransform(xFrac = 0.05f, yFrac = 0.07f, scale = 1.08f, rotationDeg = -2.5f, zOrder = 3)
    "LAYER" -> StudioCanvasTransform(xFrac = 0.54f, yFrac = 0.06f, scale = 0.98f, rotationDeg = 3.0f, zOrder = 2)
    "BOTTOM" -> StudioCanvasTransform(xFrac = 0.14f, yFrac = 0.48f, scale = 1.00f, rotationDeg = 1.5f, zOrder = 1)
    "FOOTWEAR" -> StudioCanvasTransform(xFrac = 0.58f, yFrac = 0.52f, scale = 0.88f, rotationDeg = -3.5f, zOrder = 4)
    "ACCESSORY" -> StudioCanvasTransform(xFrac = 0.36f, yFrac = 0.28f, scale = 0.84f, rotationDeg = 4.0f, zOrder = 5)
    else -> {
        val col = fallbackIndex % 2
        val row = fallbackIndex / 2
        StudioCanvasTransform(
            xFrac = if (col == 0) 0.08f else 0.52f,
            yFrac = (0.08f + row * 0.36f).coerceIn(0.05f, 0.72f),
            scale = 0.95f,
            rotationDeg = if (col == 0) -2f else 2f,
            zOrder = fallbackIndex + 1
        )
    }
}

@Composable
fun InteractiveCollageCanvas(
    pieces: List<Pair<String, Garment>>,
    transforms: Map<String, StudioCanvasTransform>,
    selectedGarmentId: String?,
    backdrop: StudioBoardBackdrop,
    onSelectPiece: (Garment) -> Unit,
    onMovePiece: (garmentId: String, newXFrac: Float, newYFrac: Float) -> Unit,
    onScalePiece: (garmentId: String, delta: Float) -> Unit,
    onTiltPiece: (garmentId: String, deltaDeg: Float) -> Unit,
    onBringToFront: (garmentId: String) -> Unit,
    onSwapPiece: (Garment) -> Unit,
    onRemovePiece: (Garment) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAtelierTokens.current
    val backdropColor = when (backdrop) {
        StudioBoardBackdrop.ATELIER_PAPER -> MaterialTheme.colorScheme.surfaceContainerLowest
        StudioBoardBackdrop.SLATE_FOLIO -> MaterialTheme.colorScheme.surfaceContainerHigh
        StudioBoardBackdrop.WARM_LINEN -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
    }
    val gridLineColor = tokens.hairlineBorder.copy(alpha = 0.55f)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(316.dp)
                .clip(MaterialTheme.shapes.medium)
                .background(backdropColor)
                .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.medium)
                .testTag("studio_collage_canvas")
        ) {
            val density = LocalDensity.current
            val cardWidthDp = 112.dp
            val cardHeightDp = 136.dp
            val canvasWidthPx = with(density) { maxWidth.toPx() }
            val canvasHeightPx = with(density) { maxHeight.toPx() }
            val cardWidthPx = with(density) { cardWidthDp.toPx() }
            val cardHeightPx = with(density) { cardHeightDp.toPx() }
            val usableWidthPx = (canvasWidthPx - cardWidthPx).coerceAtLeast(1f)
            val usableHeightPx = (canvasHeightPx - cardHeightPx).coerceAtLeast(1f)

            Canvas(modifier = Modifier.fillMaxSize()) {
                val cols = 4
                val rows = 4
                for (i in 1 until cols) {
                    val x = size.width * (i / cols.toFloat())
                    drawLine(
                        color = gridLineColor,
                        start = Offset(x, 0f),
                        end = Offset(x, size.height),
                        strokeWidth = 1f
                    )
                }
                for (j in 1 until rows) {
                    val y = size.height * (j / rows.toFloat())
                    drawLine(
                        color = gridLineColor,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1f
                    )
                }
            }

            if (pieces.isEmpty()) {
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "EMPTY COLLAGE CANVAS",
                        style = EditorialEyebrowStyle,
                        color = tokens.cobaltAccent
                    )
                    Text(
                        text = "Tap any garment from the Mix & Match tray below or tap Remix to compose your board.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                val sortedPieces = pieces.sortedBy { (_, garment) ->
                    transforms[garment.id]?.zOrder ?: 0
                }
                sortedPieces.forEachIndexed { idx, (slotLabel, garment) ->
                    val transform = transforms[garment.id] ?: defaultStudioTransform(slotLabel, idx)
                    val currentTransform by rememberUpdatedState(transform)
                    val isSelected = garment.id == selectedGarmentId
                    val offsetX = (transform.xFrac.coerceIn(0f, 1f) * usableWidthPx).roundToInt()
                    val offsetY = (transform.yFrac.coerceIn(0f, 1f) * usableHeightPx).roundToInt()

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 0.75.dp,
                            color = if (isSelected) tokens.cobaltAccent else tokens.hairlineBorder
                        ),
                        modifier = Modifier
                            .offset { IntOffset(offsetX, offsetY) }
                            .zIndex(transform.zOrder.toFloat() + if (isSelected) 50f else 0f)
                            .size(width = cardWidthDp, height = cardHeightDp)
                            .graphicsLayer {
                                scaleX = transform.scale
                                scaleY = transform.scale
                                rotationZ = transform.rotationDeg
                            }
                            .shadow(
                                elevation = if (isSelected) 8.dp else 3.dp,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .pointerInput(garment.id, usableWidthPx, usableHeightPx) {
                                detectDragGestures(
                                    onDragStart = { onSelectPiece(garment) },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        val nextX = (currentTransform.xFrac + dragAmount.x / usableWidthPx)
                                            .coerceIn(0f, 1f)
                                        val nextY = (currentTransform.yFrac + dragAmount.y / usableHeightPx)
                                            .coerceIn(0f, 1f)
                                        onMovePiece(garment.id, nextX, nextY)
                                    }
                                )
                            }
                            .clickable { onSelectPiece(garment) }
                            .testTag("studio_canvas_piece_${garment.id}")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                            ) {
                                GarmentVisualThumbnail(
                                    garment = garment,
                                    modifier = Modifier.fillMaxSize(),
                                    cornerRadius = 7.dp
                                )
                                Surface(
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
                                    shape = RoundedCornerShape(4.dp),
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(4.dp)
                                ) {
                                    Text(
                                        text = garment.wearStyleCategory().label.take(3).uppercase(),
                                        style = MaterialTheme.typography.labelSmall.merge(TabularNumericStyle),
                                        color = tokens.cobaltAccent,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                    )
                                }
                            }
                            Text(
                                text = garment.name,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        val activePiece = pieces.firstOrNull { it.second.id == selectedGarmentId }?.second
            ?: pieces.firstOrNull()?.second
        if (activePiece != null) {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(0.75.dp, tokens.hairlineBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("studio_canvas_toolbar")
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "SELECTED · ${activePiece.name}",
                            style = EditorialEyebrowStyle,
                            color = tokens.cobaltAccent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${activePiece.color} · Drag to arrange",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { onScalePiece(activePiece.id, -0.08f) },
                            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        ) {
                            Icon(Icons.Outlined.ZoomOut, contentDescription = "Shrink piece", modifier = Modifier.size(18.dp))
                        }
                        IconButton(
                            onClick = { onScalePiece(activePiece.id, 0.08f) },
                            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        ) {
                            Icon(Icons.Outlined.ZoomIn, contentDescription = "Enlarge piece", modifier = Modifier.size(18.dp))
                        }
                        IconButton(
                            onClick = { onTiltPiece(activePiece.id, -4f) },
                            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Outlined.RotateLeft, contentDescription = "Tilt left", modifier = Modifier.size(18.dp))
                        }
                        IconButton(
                            onClick = { onTiltPiece(activePiece.id, 4f) },
                            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Outlined.RotateRight, contentDescription = "Tilt right", modifier = Modifier.size(18.dp))
                        }
                        IconButton(
                            onClick = { onBringToFront(activePiece.id) },
                            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        ) {
                            Icon(Icons.Outlined.FlipToFront, contentDescription = "Bring to front", modifier = Modifier.size(18.dp))
                        }
                        IconButton(
                            onClick = { onSwapPiece(activePiece) },
                            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        ) {
                            Icon(Icons.Outlined.SwapHoriz, contentDescription = "Swap piece", tint = tokens.cobaltAccent, modifier = Modifier.size(18.dp))
                        }
                        IconButton(
                            onClick = { onRemovePiece(activePiece) },
                            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        ) {
                            Icon(Icons.Outlined.Close, contentDescription = "Remove piece", tint = tokens.vermilionCampaign, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SavedOutfitBoardCard(
    outfit: SavedOutfit,
    garments: List<Garment>,
    onLoadToCanvas: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAtelierTokens.current
    val resolvedGarments = outfit.garmentIds.mapNotNull { gid -> garments.firstOrNull { it.id == gid } }
    val sourceLabel = when (OutfitSource.fromWire(outfit.source)) {
        OutfitSource.STYLE_STUDIO -> "STUDIO BOARD"
        OutfitSource.AI_SAATHI -> "AI SAATHI"
        OutfitSource.TODAY_ENGINE -> "CURATED"
    }

    Surface(
        onClick = onLoadToCanvas,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.75.dp, tokens.hairlineBorder),
        modifier = modifier
            .width(232.dp)
            .testTag("studio_saved_board_${outfit.id}")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                EditorialTagPill(text = sourceLabel)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    ) {
                        Icon(
                            imageVector = if (outfit.favorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = if (outfit.favorite) "Unfavorite board" else "Favorite board",
                            tint = if (outfit.favorite) tokens.vermilionCampaign else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "Delete outfit board",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            if (resolvedGarments.isNotEmpty()) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    items(resolvedGarments.take(4), key = { "${outfit.id}_${it.id}" }) { g ->
                        GarmentVisualThumbnail(
                            garment = g,
                            modifier = Modifier.size(56.dp),
                            cornerRadius = 8.dp
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerLow),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${outfit.garmentIds.size} pieces",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                val estTotal = remember(resolvedGarments) {
                    OutfitEngine.estimateOutfitMarketplaceCost(resolvedGarments).totalEstimatedInr
                }
                Text(
                    text = outfit.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = buildString {
                        append(outfit.occasion)
                        append(" · ")
                        append("${resolvedGarments.size.coerceAtLeast(outfit.garmentIds.size)} pcs")
                        if (estTotal > 0L) append(" · Est. ${formatInr(estTotal)}")
                    },
                    style = MaterialTheme.typography.bodySmall.merge(TabularNumericStyle),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (resolvedGarments.isNotEmpty()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    resolvedGarments.take(4).forEach { g ->
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(Color(g.colorHex))
                                .border(0.5.dp, tokens.hairlineBorder, CircleShape)
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    TextButton(
                        onClick = onLoadToCanvas,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("studio_load_board_${outfit.id}")
                    ) {
                        Text("Load Board", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}
