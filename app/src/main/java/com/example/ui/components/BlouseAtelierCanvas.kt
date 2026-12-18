package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.BlouseAtelierSelection
import com.example.data.model.BlouseCutStyle
import com.example.data.model.BlouseTextureStyle
import com.example.data.model.EmbroideryMotifStyle
import com.example.data.model.HandloomBorderPattern
import com.example.ui.theme.EditorialEyebrowStyle
import com.example.ui.theme.LocalAtelierTokens
import com.example.ui.theme.TabularNumericStyle

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BlouseAtelierPreviewCard(
    selection: BlouseAtelierSelection,
    aiDesignTitle: String?,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAtelierTokens.current
    val blouseColor = Color(selection.color.hex)
    val sareePrimary = Color(selection.weave.primaryColorHex)
    val sareeZari = Color(selection.weave.zariAccentHex)
    val borderTone = Color(selection.border.borderToneHex)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.large)
            .border(1.dp, tokens.goldHairlineBorder, MaterialTheme.shapes.large)
            .padding(14.dp)
            .testTag("blouse_atelier_preview_card"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "LIVE BESPOKE COUTURE PREVIEW",
                    style = EditorialEyebrowStyle,
                    color = tokens.zariGold
                )
                Text(
                    text = aiDesignTitle?.takeIf { it.isNotBlank() }
                        ?: "${selection.color.name} ${selection.fabric.name}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            EditorialTagPill(
                text = "MATCH ${selection.harmonyScore}%",
                containerColor = tokens.zariGoldContainer,
                contentColor = tokens.onZariGoldContainer,
                modifier = Modifier.testTag("blouse_harmony_badge")
            )
        }

        // Tactile Saree Weave + Custom Blouse Silhouette Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(236.dp)
                .clip(MaterialTheme.shapes.medium)
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color(0xFF17161B),
                            Color(0xFF232029)
                        )
                    )
                )
                .border(0.75.dp, tokens.goldHairlineBorder, MaterialTheme.shapes.medium)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // 1. Saree Pallu Drape Swatch sweeping diagonally from bottom-left behind the blouse
                val sareePath = Path().apply {
                    moveTo(0f, h * 0.14f)
                    lineTo(w * 0.34f, 0f)
                    lineTo(w * 0.50f, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(
                    path = sareePath,
                    brush = Brush.linearGradient(
                        colors = listOf(sareePrimary, sareePrimary.copy(alpha = 0.85f)),
                        start = Offset(0f, 0f),
                        end = Offset(w * 0.45f, h)
                    )
                )
                // Woven zari ribs across the saree swatch
                for (i in 1..6) {
                    val yOff = h * (i * 0.14f)
                    drawLine(
                        color = sareeZari.copy(alpha = 0.32f),
                        start = Offset(0f, yOff),
                        end = Offset(w * 0.38f, yOff - h * 0.08f),
                        strokeWidth = 2f
                    )
                }
                // Gold Zari edge along saree swatch border
                drawLine(
                    color = sareeZari,
                    start = Offset(w * 0.33f, 0f),
                    end = Offset(w * 0.49f, h),
                    strokeWidth = 6f
                )
                drawLine(
                    color = sareeZari.copy(alpha = 0.55f),
                    start = Offset(w * 0.305f, 0f),
                    end = Offset(w * 0.465f, h),
                    strokeWidth = 2f
                )

                // 2. Blouse Silhouette Geometry centered right of saree drape
                val cx = w * 0.62f
                val topY = h * 0.15f
                val waistY = h * 0.78f
                val waistHalf = w * 0.155f
                val shoulderHalf = w * 0.165f
                val hasSleeves = selection.cut != BlouseCutStyle.SLEEVELESS_MODERN
                val sleeveLenX = when (selection.cut) {
                    BlouseCutStyle.BOAT_THREE_QUARTER -> w * 0.145f
                    BlouseCutStyle.SLEEVELESS_MODERN -> 0f
                    else -> w * 0.115f
                }
                val sleeveDropY = when (selection.cut) {
                    BlouseCutStyle.BOAT_THREE_QUARTER -> h * 0.44f
                    BlouseCutStyle.SWEETHEART_DORI -> h * 0.32f
                    else -> h * 0.37f
                }
                val neckDropY = when (selection.cut) {
                    BlouseCutStyle.HIGH_COLLAR -> topY + h * 0.03f
                    BlouseCutStyle.BOAT_THREE_QUARTER -> topY + h * 0.08f
                    BlouseCutStyle.SWEETHEART_DORI -> topY + h * 0.21f
                    BlouseCutStyle.SLEEVELESS_MODERN -> topY + h * 0.16f
                    BlouseCutStyle.ELBOW_PRINCESS -> topY + h * 0.17f
                }
                val neckHalf = when (selection.cut) {
                    BlouseCutStyle.BOAT_THREE_QUARTER -> w * 0.105f
                    BlouseCutStyle.HIGH_COLLAR -> w * 0.055f
                    else -> w * 0.075f
                }

                val bodicePath = Path().apply {
                    moveTo(cx - neckHalf, topY)
                    // Neckline curve
                    if (selection.cut == BlouseCutStyle.SWEETHEART_DORI) {
                        quadraticTo(cx - neckHalf * 0.45f, neckDropY * 0.9f, cx, neckDropY)
                        quadraticTo(cx + neckHalf * 0.45f, neckDropY * 0.9f, cx + neckHalf, topY)
                    } else if (selection.cut == BlouseCutStyle.SLEEVELESS_MODERN) {
                        lineTo(cx - neckHalf * 0.9f, neckDropY)
                        lineTo(cx + neckHalf * 0.9f, neckDropY)
                        lineTo(cx + neckHalf, topY)
                    } else {
                        quadraticTo(cx, neckDropY + h * 0.04f, cx + neckHalf, topY)
                    }
                    // Right shoulder & sleeve
                    lineTo(cx + shoulderHalf, topY + h * 0.03f)
                    if (hasSleeves) {
                        lineTo(cx + shoulderHalf + sleeveLenX, topY + sleeveDropY * 0.62f)
                        lineTo(cx + shoulderHalf + sleeveLenX * 0.72f, topY + sleeveDropY)
                        lineTo(cx + shoulderHalf * 0.96f, topY + h * 0.28f)
                    } else {
                        quadraticTo(cx + shoulderHalf * 0.88f, topY + h * 0.18f, cx + waistHalf * 1.04f, topY + h * 0.27f)
                    }
                    // Right waist
                    lineTo(cx + waistHalf, waistY)
                    // Hem curve
                    quadraticTo(cx, waistY + h * 0.03f, cx - waistHalf, waistY)
                    // Left waist
                    if (hasSleeves) {
                        lineTo(cx - shoulderHalf * 0.96f, topY + h * 0.28f)
                        lineTo(cx - shoulderHalf - sleeveLenX * 0.72f, topY + sleeveDropY)
                        lineTo(cx - shoulderHalf - sleeveLenX, topY + sleeveDropY * 0.62f)
                    } else {
                        lineTo(cx - waistHalf * 1.04f, topY + h * 0.27f)
                        quadraticTo(cx - shoulderHalf * 0.88f, topY + h * 0.18f, cx - shoulderHalf, topY + h * 0.03f)
                    }
                    lineTo(cx - shoulderHalf, topY + h * 0.03f)
                    close()
                }

                // Soft shadow glow behind bodice
                drawPath(
                    path = bodicePath,
                    color = borderTone.copy(alpha = 0.18f),
                    style = Stroke(width = 10f, join = StrokeJoin.Round)
                )

                // Fill bodice with selected Fabric Texture + Dye Color
                val fabricHighlight = Color.White.copy(
                    alpha = when (selection.fabric.textureStyle) {
                        BlouseTextureStyle.KATAN_LUSTRE -> 0.22f
                        BlouseTextureStyle.CHANDERI_SHEER -> 0.18f
                        BlouseTextureStyle.BROCADE_JACQUARD -> 0.15f
                        else -> 0.09f
                    }
                )
                drawPath(
                    path = bodicePath,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            blouseColor.copy(alpha = 0.96f),
                            Color(
                                red = (blouseColor.red + fabricHighlight.red * fabricHighlight.alpha).coerceIn(0f, 1f),
                                green = (blouseColor.green + fabricHighlight.green * fabricHighlight.alpha).coerceIn(0f, 1f),
                                blue = (blouseColor.blue + fabricHighlight.blue * fabricHighlight.alpha).coerceIn(0f, 1f),
                                alpha = 1f
                            ),
                            blouseColor
                        ),
                        start = Offset(cx - shoulderHalf, topY),
                        end = Offset(cx + shoulderHalf, waistY)
                    )
                )

                // Texture surface details (slub, butti, khun checks, brocade trellis)
                drawFabricTextureOverlay(
                    style = selection.fabric.textureStyle,
                    cx = cx,
                    topY = topY + h * 0.18f,
                    waistY = waistY - h * 0.08f,
                    halfW = waistHalf * 0.85f,
                    accent = borderTone
                )

                // High Collar band if Bandhgala cut
                if (selection.cut == BlouseCutStyle.HIGH_COLLAR) {
                    drawRect(
                        color = borderTone.copy(alpha = 0.9f),
                        topLeft = Offset(cx - neckHalf, topY - h * 0.04f),
                        size = Size(neckHalf * 2f, h * 0.055f)
                    )
                }

                // 3. Handloom Border Trim on Sleeve Cuffs & Waistband
                drawHandloomBorderTrim(
                    pattern = selection.border.pattern,
                    borderColor = borderTone,
                    sareeAccent = sareeZari,
                    cx = cx,
                    waistY = waistY,
                    waistHalf = waistHalf,
                    hasSleeves = hasSleeves,
                    leftCuffStart = Offset(cx - shoulderHalf - sleeveLenX, topY + sleeveDropY * 0.62f),
                    leftCuffEnd = Offset(cx - shoulderHalf - sleeveLenX * 0.72f, topY + sleeveDropY),
                    rightCuffStart = Offset(cx + shoulderHalf + sleeveLenX, topY + sleeveDropY * 0.62f),
                    rightCuffEnd = Offset(cx + shoulderHalf + sleeveLenX * 0.72f, topY + sleeveDropY)
                )

                // 4. Regional Embroidery Motif across Neckline Yoke & Center Placket
                drawEmbroideryMotifOverlay(
                    motifStyle = selection.embroidery.motifStyle,
                    embroideryColor = sareeZari,
                    secondaryColor = borderTone,
                    cx = cx,
                    neckBottomY = neckDropY,
                    waistY = waistY,
                    neckHalf = neckHalf
                )

                // Bodice outline & princess darts
                drawPath(
                    path = bodicePath,
                    color = borderTone.copy(alpha = 0.85f),
                    style = Stroke(width = 2.2f, join = StrokeJoin.Round)
                )
                drawLine(
                    color = Color.White.copy(alpha = 0.24f),
                    start = Offset(cx - waistHalf * 0.48f, topY + h * 0.28f),
                    end = Offset(cx - waistHalf * 0.40f, waistY - h * 0.06f),
                    strokeWidth = 1.6f
                )
                drawLine(
                    color = Color.White.copy(alpha = 0.24f),
                    start = Offset(cx + waistHalf * 0.48f, topY + h * 0.28f),
                    end = Offset(cx + waistHalf * 0.40f, waistY - h * 0.06f),
                    strokeWidth = 1.6f
                )
            }

            // Paired Regional Saree Thumbnail Badge top-left
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
                    .background(Color(0xFF121116).copy(alpha = 0.84f), RoundedCornerShape(10.dp))
                    .border(0.75.dp, tokens.goldHairlineBorder, RoundedCornerShape(10.dp))
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Image(
                    painter = painterResource(id = selection.weave.imageRes),
                    contentDescription = "${selection.weave.name} swatch",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .border(0.5.dp, tokens.zariGoldShimmer, RoundedCornerShape(6.dp))
                )
                Column {
                    Text(
                        text = selection.weave.stateCluster.uppercase(),
                        style = EditorialEyebrowStyle,
                        color = tokens.zariGoldShimmer
                    )
                    Text(
                        text = selection.weave.name,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFFF8F6F0),
                        maxLines = 1
                    )
                }
            }

            // Bottom Atelier Cost & Artisan Timing Badge
            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
                    .background(Color(0xFF121116).copy(alpha = 0.86f), RoundedCornerShape(8.dp))
                    .border(0.75.dp, tokens.goldHairlineBorder, RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(blouseColor)
                        .border(0.75.dp, tokens.zariGoldShimmer, CircleShape)
                )
                Text(
                    text = "${formatInr(selection.estimatedCostInr)} · ${selection.estimatedArtisanDays}d craft",
                    style = MaterialTheme.typography.labelMedium.merge(TabularNumericStyle),
                    color = Color(0xFFF8F6F0)
                )
            }
        }

        // Compatibility Callout Pills
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                color = if (selection.isHandloomBorderMatch) tokens.ecoContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                shape = RoundedCornerShape(50),
                border = BorderStroke(0.75.dp, if (selection.isHandloomBorderMatch) tokens.ecoAccent.copy(alpha = 0.4f) else tokens.hairlineBorder)
            ) {
                Text(
                    text = if (selection.isHandloomBorderMatch) "Authentic Border Pair" else "Experimental Border Mix",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selection.isHandloomBorderMatch) tokens.onEcoContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
            EditorialTagPill(
                text = selection.cut.label,
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                contentColor = MaterialTheme.colorScheme.onSurface
            )
            EditorialTagPill(
                text = selection.embroidery.name,
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                contentColor = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

private fun DrawScope.drawFabricTextureOverlay(
    style: BlouseTextureStyle,
    cx: Float,
    topY: Float,
    waistY: Float,
    halfW: Float,
    accent: Color
) {
    when (style) {
        BlouseTextureStyle.RAW_SLUB -> {
            for (row in 0..7) {
                val y = topY + (waistY - topY) * (row / 8f)
                drawLine(
                    color = Color.White.copy(alpha = 0.14f),
                    start = Offset(cx - halfW * 0.72f, y),
                    end = Offset(cx + halfW * 0.72f, y),
                    strokeWidth = 1.4f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 9f), row * 4f)
                )
            }
        }
        BlouseTextureStyle.KATAN_LUSTRE -> {
            drawLine(
                color = Color.White.copy(alpha = 0.18f),
                start = Offset(cx - halfW * 0.5f, topY),
                end = Offset(cx + halfW * 0.35f, waistY),
                strokeWidth = 22f
            )
        }
        BlouseTextureStyle.CHANDERI_SHEER -> {
            for (r in 1..4) {
                val y = topY + (waistY - topY) * (r / 5f)
                for (c in -2..2) {
                    val x = cx + c * (halfW * 0.36f)
                    drawCircle(color = accent.copy(alpha = 0.45f), radius = 2.6f, center = Offset(x, y))
                }
            }
        }
        BlouseTextureStyle.BROCADE_JACQUARD -> {
            for (r in 1..4) {
                val y = topY + (waistY - topY) * (r / 5f)
                for (c in -2..2) {
                    val x = cx + c * (halfW * 0.38f)
                    val d = Path().apply {
                        moveTo(x, y - 6f)
                        lineTo(x + 6f, y)
                        lineTo(x, y + 6f)
                        lineTo(x - 6f, y)
                        close()
                    }
                    drawPath(d, color = accent.copy(alpha = 0.36f), style = Stroke(width = 1.4f))
                }
            }
        }
        BlouseTextureStyle.KHUN_GEOMETRIC -> {
            for (c in -3..3) {
                val x = cx + c * (halfW * 0.28f)
                drawLine(
                    color = accent.copy(alpha = 0.26f),
                    start = Offset(x, topY),
                    end = Offset(x, waistY),
                    strokeWidth = 1.5f
                )
            }
            for (r in 0..5) {
                val y = topY + (waistY - topY) * (r / 5f)
                drawLine(
                    color = accent.copy(alpha = 0.24f),
                    start = Offset(cx - halfW * 0.85f, y),
                    end = Offset(cx + halfW * 0.85f, y),
                    strokeWidth = 1.5f
                )
            }
        }
        BlouseTextureStyle.HANDLOOM_WEAVE -> {
            for (r in 0..6) {
                val y = topY + (waistY - topY) * (r / 6f)
                drawLine(
                    color = Color.White.copy(alpha = 0.12f),
                    start = Offset(cx - halfW * 0.8f, y),
                    end = Offset(cx + halfW * 0.8f, y),
                    strokeWidth = 1f
                )
            }
        }
    }
}

private fun DrawScope.drawHandloomBorderTrim(
    pattern: HandloomBorderPattern,
    borderColor: Color,
    sareeAccent: Color,
    cx: Float,
    waistY: Float,
    waistHalf: Float,
    hasSleeves: Boolean,
    leftCuffStart: Offset,
    leftCuffEnd: Offset,
    rightCuffStart: Offset,
    rightCuffEnd: Offset
) {
    val trimWidth = when (pattern) {
        HandloomBorderPattern.CONCEALED_PIPING -> 3.5f
        HandloomBorderPattern.DUAL_TISSUE_STRIPE -> 8f
        else -> 10f
    }

    // Waist hem border band
    drawLine(
        color = borderColor,
        start = Offset(cx - waistHalf * 0.96f, waistY - 4f),
        end = Offset(cx + waistHalf * 0.96f, waistY - 4f),
        strokeWidth = trimWidth * 0.6f,
        cap = StrokeCap.Round
    )

    if (pattern == HandloomBorderPattern.TEMPLE_GOPURAM) {
        val steps = 7
        for (i in 0 until steps) {
            val sx = (cx - waistHalf * 0.85f) + (waistHalf * 1.7f) * (i / steps.toFloat())
            val mx = sx + (waistHalf * 1.7f) / (steps * 2f)
            val ex = sx + (waistHalf * 1.7f) / steps
            val tri = Path().apply {
                moveTo(sx, waistY - 6f)
                lineTo(mx, waistY - 17f)
                lineTo(ex, waistY - 6f)
                close()
            }
            drawPath(tri, color = sareeAccent)
        }
    }

    if (!hasSleeves) return

    // Left & Right Sleeve Cuff Handloom Bands
    listOf(leftCuffStart to leftCuffEnd, rightCuffStart to rightCuffEnd).forEach { (start, end) ->
        drawLine(
            color = borderColor,
            start = start,
            end = end,
            strokeWidth = trimWidth,
            cap = StrokeCap.Round
        )
        if (pattern == HandloomBorderPattern.DUAL_TISSUE_STRIPE) {
            drawLine(
                color = sareeAccent,
                start = Offset(start.x, start.y - 7f),
                end = Offset(end.x, end.y - 7f),
                strokeWidth = 3f,
                cap = StrokeCap.Round
            )
        } else if (pattern == HandloomBorderPattern.PEACOCK_LOTUS || pattern == HandloomBorderPattern.MEENAKARI_FLORAL) {
            for (i in 1..3) {
                val t = i / 4f
                val px = start.x + (end.x - start.x) * t
                val py = start.y + (end.y - start.y) * t
                drawCircle(color = Color(0xFF174A38L), radius = 3.5f, center = Offset(px, py))
                drawCircle(color = sareeAccent, radius = 1.6f, center = Offset(px, py))
            }
        } else if (pattern == HandloomBorderPattern.KALKA_PAISLEY) {
            for (i in 1..3) {
                val t = i / 4f
                val px = start.x + (end.x - start.x) * t
                val py = start.y + (end.y - start.y) * t - 5f
                drawCircle(color = borderColor, radius = 3.2f, center = Offset(px, py))
            }
        }
    }
}

private fun DrawScope.drawEmbroideryMotifOverlay(
    motifStyle: EmbroideryMotifStyle,
    embroideryColor: Color,
    secondaryColor: Color,
    cx: Float,
    neckBottomY: Float,
    waistY: Float,
    neckHalf: Float
) {
    when (motifStyle) {
        EmbroideryMotifStyle.MINIMAL_SELVEDGE -> Unit
        EmbroideryMotifStyle.ZARDOZI_COIL -> {
            val arcPath = Path().apply {
                moveTo(cx - neckHalf * 1.15f, neckBottomY - 12f)
                quadraticTo(cx, neckBottomY + 26f, cx + neckHalf * 1.15f, neckBottomY - 12f)
            }
            drawPath(arcPath, color = embroideryColor, style = Stroke(width = 4f, cap = StrokeCap.Round))
            for (i in -3..3) {
                val x = cx + i * (neckHalf * 0.34f)
                val y = neckBottomY + (14f - kotlin.math.abs(i) * 4f)
                drawCircle(color = secondaryColor, radius = 3.5f, center = Offset(x, y))
            }
        }
        EmbroideryMotifStyle.AARI_MAGGAM -> {
            for (i in -4..4) {
                val x = cx + i * (neckHalf * 0.28f)
                val y = neckBottomY + (18f - kotlin.math.abs(i) * 4.5f)
                drawCircle(color = Color.White.copy(alpha = 0.85f), radius = 2.8f, center = Offset(x, y))
                drawCircle(color = embroideryColor, radius = 4.6f, center = Offset(x, y), style = Stroke(width = 1.5f))
            }
        }
        EmbroideryMotifStyle.KASUTI_GEOMETRIC -> {
            val midY = (neckBottomY + waistY) * 0.52f
            for (k in -1..1) {
                val x = cx + k * (neckHalf * 0.72f)
                val diamond = Path().apply {
                    moveTo(x, midY - 10f)
                    lineTo(x + 9f, midY)
                    lineTo(x, midY + 10f)
                    lineTo(x - 9f, midY)
                    close()
                }
                drawPath(diamond, color = embroideryColor, style = Stroke(width = 2.4f))
                drawCircle(color = secondaryColor, radius = 2.4f, center = Offset(x, midY))
            }
        }
        EmbroideryMotifStyle.KANTHA_STITCH -> {
            val arc1 = Path().apply {
                moveTo(cx - neckHalf * 1.1f, neckBottomY - 6f)
                quadraticTo(cx, neckBottomY + 22f, cx + neckHalf * 1.1f, neckBottomY - 6f)
            }
            val arc2 = Path().apply {
                moveTo(cx - neckHalf * 1.25f, neckBottomY + 6f)
                quadraticTo(cx, neckBottomY + 34f, cx + neckHalf * 1.25f, neckBottomY + 6f)
            }
            val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
            drawPath(arc1, color = Color.White.copy(alpha = 0.85f), style = Stroke(width = 2.4f, pathEffect = dash))
            drawPath(arc2, color = embroideryColor, style = Stroke(width = 2.4f, pathEffect = dash))
        }
        EmbroideryMotifStyle.GOTA_PATTI -> {
            for (i in -3..3) {
                val x = cx + i * (neckHalf * 0.38f)
                val y = neckBottomY + (16f - kotlin.math.abs(i) * 4f)
                val petal = Path().apply {
                    moveTo(x, y - 7f)
                    lineTo(x + 5f, y)
                    lineTo(x, y + 7f)
                    lineTo(x - 5f, y)
                    close()
                }
                drawPath(petal, color = embroideryColor)
            }
        }
    }
}
