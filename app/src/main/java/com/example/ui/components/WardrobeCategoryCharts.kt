package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Celebration
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.CategoryWearFestiveMetric
import com.example.ui.theme.EditorialEyebrowStyle
import com.example.ui.theme.LocalAtelierTokens
import com.example.ui.theme.TabularNumericStyle
import kotlin.math.hypot
import kotlin.math.roundToInt

enum class CategoryChartMode(val label: String, val testTag: String) {
    GROUPED_BARS("Grouped Bars", "chart_mode_grouped"),
    FESTIVE_MATRIX("Wear × Festive", "chart_mode_matrix"),
    STACKED_WEAR("Wear Split", "chart_mode_stacked")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoryWearFestiveBreakdownCard(
    metrics: List<CategoryWearFestiveMetric>,
    modifier: Modifier = Modifier,
    inspectActionLabel: String = "Filter Closet",
    onSelectCategory: ((String) -> Unit)? = null
) {
    val tokens = LocalAtelierTokens.current
    var mode by remember { mutableStateOf(CategoryChartMode.GROUPED_BARS) }
    var selectedIdx by remember(metrics.size) { mutableIntStateOf(0) }
    val safeIdx = selectedIdx.coerceIn(0, (metrics.size - 1).coerceAtLeast(0))

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.large)
            .border(0.75.dp, tokens.goldHairlineBorder, MaterialTheme.shapes.large)
            .padding(16.dp)
            .testTag("category_wear_festive_chart_card"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = "CATEGORY ANALYTICS",
                    style = EditorialEyebrowStyle,
                    color = tokens.zariGold
                )
                Text(
                    text = "Wear Frequency & Festive Suitability",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Tap any category bar or point to inspect wear rotation and Indian festive readiness.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            EditorialTagPill(
                text = "${metrics.size} CATS",
                containerColor = tokens.zariGoldContainer,
                contentColor = tokens.onZariGoldContainer
            )
        }

        if (metrics.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceContainerLow, MaterialTheme.shapes.medium)
                    .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.medium)
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.BarChart,
                    contentDescription = null,
                    modifier = Modifier.size(28.dp),
                    tint = tokens.zariGold
                )
                Text(
                    text = "No category metrics yet",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Add garments to your wardrobe archive to plot wear frequency against festive suitability.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            return@Column
        }

        // Chart Mode Switcher (48.dp touch targets)
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.testTag("chart_mode_switcher")
        ) {
            itemsIndexed(CategoryChartMode.entries) { _, itemMode ->
                EditorialSelectableChip(
                    label = itemMode.label,
                    selected = mode == itemMode,
                    onClick = { mode = itemMode },
                    modifier = Modifier.testTag(itemMode.testTag)
                )
            }
        }

        // Main Interactive Chart Canvas
        AnimatedContent(
            targetState = mode,
            label = "category_chart_mode"
        ) { activeMode ->
            when (activeMode) {
                CategoryChartMode.GROUPED_BARS -> {
                    GroupedWearFestiveBarChart(
                        metrics = metrics,
                        selectedIndex = safeIdx,
                        onSelectIndex = { selectedIdx = it }
                    )
                }
                CategoryChartMode.FESTIVE_MATRIX -> {
                    WearFestiveQuadrantMatrixChart(
                        metrics = metrics,
                        selectedIndex = safeIdx,
                        onSelectIndex = { selectedIdx = it }
                    )
                }
                CategoryChartMode.STACKED_WEAR -> {
                    StackedWearFestiveBreakdownChart(
                        metrics = metrics,
                        selectedIndex = safeIdx,
                        onSelectIndex = { selectedIdx = it }
                    )
                }
            }
        }

        // Recharts-style Legend Row
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            ChartLegendSwatch(
                color = tokens.cobaltAccent,
                label = if (mode == CategoryChartMode.STACKED_WEAR) "Everyday Wears" else "Wear Frequency Index"
            )
            ChartLegendSwatch(
                color = tokens.zariGold,
                label = if (mode == CategoryChartMode.STACKED_WEAR) "Festive-Ready Wears" else "Festive Suitability %"
            )
            if (mode == CategoryChartMode.STACKED_WEAR) {
                ChartLegendSwatch(
                    color = tokens.vermilionCampaign.copy(alpha = 0.55f),
                    label = "Unworn Reserve"
                )
            }
        }

        // Accessible Category Selector Pills (ensures TalkBack + easy tap selection)
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.testTag("chart_category_selector_row")
        ) {
            itemsIndexed(metrics, key = { _, m -> m.category }) { index, metric ->
                val isSelected = index == safeIdx
                Surface(
                    onClick = { selectedIdx = index },
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(
                        width = if (isSelected) 1.25.dp else 0.75.dp,
                        color = if (isSelected) tokens.cobaltAccent else tokens.hairlineBorder
                    ),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("chart_cat_chip_${metric.shortLabel.lowercase().replace(".", "")}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = metric.shortLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${metric.festiveSuitabilityScore}%",
                            style = MaterialTheme.typography.labelSmall.merge(TabularNumericStyle),
                            color = if (isSelected) tokens.cobaltAccent else tokens.zariGold
                        )
                    }
                }
            }
        }

        // Recharts-style Interactive Tooltip Card
        val selected = metrics[safeIdx]
        CategoryMetricTooltipPanel(
            metric = selected,
            inspectActionLabel = inspectActionLabel,
            onInspectCategory = onSelectCategory?.let { cb -> { cb(selected.category) } }
        )
    }
}

@Composable
private fun GroupedWearFestiveBarChart(
    metrics: List<CategoryWearFestiveMetric>,
    selectedIndex: Int,
    onSelectIndex: (Int) -> Unit
) {
    val tokens = LocalAtelierTokens.current
    val gridColor = tokens.hairlineBorder
    val axisLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val surfaceHighlight = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f)
    val wearBarColor = tokens.cobaltAccent
    val festiveBarColor = tokens.zariGold
    val textMeasurer = rememberTextMeasurer()

    val animProgress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 260f),
        label = "grouped_bars_reveal"
    )
    val axisStyle = remember(axisLabelColor) {
        TextStyle(
            color = axisLabelColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium
        )
    }
    val selectedLabelStyle = remember(wearBarColor) {
        TextStyle(
            color = wearBarColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(228.dp)
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.medium)
            .padding(top = 12.dp, bottom = 8.dp, start = 8.dp, end = 12.dp)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .testTag("grouped_wear_festive_canvas")
                .pointerInput(metrics) {
                    detectTapGestures { tapOffset ->
                        val leftPad = 32.dp.toPx()
                        val plotWidth = (size.width - leftPad).coerceAtLeast(1f)
                        if (metrics.isNotEmpty() && tapOffset.x >= leftPad) {
                            val slotW = plotWidth / metrics.size.toFloat()
                            val tapped = ((tapOffset.x - leftPad) / slotW).toInt()
                                .coerceIn(0, metrics.size - 1)
                            onSelectIndex(tapped)
                        }
                    }
                }
        ) {
            val leftPad = 32.dp.toPx()
            val topPad = 8.dp.toPx()
            val bottomPad = 24.dp.toPx()
            val plotWidth = (size.width - leftPad).coerceAtLeast(1f)
            val plotHeight = (size.height - topPad - bottomPad).coerceAtLeast(1f)

            val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
            val ticks = listOf(0, 25, 50, 75, 100)
            ticks.forEach { tick ->
                val y = topPad + plotHeight * (1f - tick / 100f)
                drawLine(
                    color = gridColor,
                    start = Offset(leftPad, y),
                    end = Offset(size.width, y),
                    strokeWidth = if (tick == 0) 1.5f else 1f,
                    pathEffect = if (tick == 0) null else dashEffect
                )
                val labelLayout = textMeasurer.measure("$tick", style = axisStyle)
                drawText(
                    textLayoutResult = labelLayout,
                    topLeft = Offset(
                        x = (leftPad - labelLayout.size.width - 6.dp.toPx()).coerceAtLeast(0f),
                        y = (y - labelLayout.size.height / 2f).coerceAtLeast(0f)
                    )
                )
            }

            val slotWidth = plotWidth / metrics.size.coerceAtLeast(1).toFloat()
            val pairGap = 3.dp.toPx()
            val barWidth = ((slotWidth * 0.66f - pairGap) / 2f).coerceIn(6.dp.toPx(), 18.dp.toPx())
            val corner = CornerRadius(4.dp.toPx(), 4.dp.toPx())

            metrics.forEachIndexed { idx, item ->
                val slotStart = leftPad + idx * slotWidth
                val slotCenter = slotStart + slotWidth / 2f

                if (idx == selectedIndex) {
                    drawRoundRect(
                        color = surfaceHighlight,
                        topLeft = Offset(slotStart + 2.dp.toPx(), topPad),
                        size = Size((slotWidth - 4.dp.toPx()).coerceAtLeast(1f), plotHeight),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )
                }

                val wearFrac = (item.wearFrequencyIndex / 100f).coerceIn(0f, 1f) * animProgress
                val festiveFrac = (item.festiveSuitabilityScore / 100f).coerceIn(0f, 1f) * animProgress

                val wearBarH = (plotHeight * wearFrac).coerceAtLeast(if (item.totalWears > 0) 4.dp.toPx() else 2.dp.toPx())
                val festiveBarH = (plotHeight * festiveFrac).coerceAtLeast(4.dp.toPx())

                val wearLeft = slotCenter - pairGap / 2f - barWidth
                val festiveLeft = slotCenter + pairGap / 2f

                drawRoundRect(
                    color = if (idx == selectedIndex) wearBarColor else wearBarColor.copy(alpha = 0.78f),
                    topLeft = Offset(wearLeft, topPad + plotHeight - wearBarH),
                    size = Size(barWidth, wearBarH),
                    cornerRadius = corner
                )
                drawRoundRect(
                    color = if (idx == selectedIndex) festiveBarColor else festiveBarColor.copy(alpha = 0.78f),
                    topLeft = Offset(festiveLeft, topPad + plotHeight - festiveBarH),
                    size = Size(barWidth, festiveBarH),
                    cornerRadius = corner
                )

                val xLabel = textMeasurer.measure(
                    text = item.shortLabel,
                    style = if (idx == selectedIndex) selectedLabelStyle else axisStyle
                )
                drawText(
                    textLayoutResult = xLabel,
                    topLeft = Offset(
                        x = (slotCenter - xLabel.size.width / 2f).coerceIn(leftPad, size.width - xLabel.size.width),
                        y = topPad + plotHeight + 6.dp.toPx()
                    )
                )
            }
        }
    }
}

@Composable
private fun WearFestiveQuadrantMatrixChart(
    metrics: List<CategoryWearFestiveMetric>,
    selectedIndex: Int,
    onSelectIndex: (Int) -> Unit
) {
    val tokens = LocalAtelierTokens.current
    val gridColor = tokens.hairlineBorder
    val axisLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val surfaceColor = MaterialTheme.colorScheme.surface
    val cobalt = tokens.cobaltAccent
    val gold = tokens.zariGold
    val vermilion = tokens.vermilionCampaign
    val textMeasurer = rememberTextMeasurer()

    val axisStyle = remember(axisLabelColor) {
        TextStyle(color = axisLabelColor, fontSize = 9.5.sp, fontWeight = FontWeight.Medium)
    }
    val bubbleLabelStyle = remember(MaterialTheme.colorScheme.onSurface) {
        TextStyle(color = axisLabelColor, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(228.dp)
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.medium)
            .padding(12.dp)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .testTag("wear_festive_matrix_canvas")
                .pointerInput(metrics) {
                    detectTapGestures { tap ->
                        val leftPad = 32.dp.toPx()
                        val topPad = 14.dp.toPx()
                        val bottomPad = 24.dp.toPx()
                        val rightPad = 14.dp.toPx()
                        val plotW = (size.width - leftPad - rightPad).coerceAtLeast(1f)
                        val plotH = (size.height - topPad - bottomPad).coerceAtLeast(1f)
                        var bestIdx = selectedIndex
                        var bestDist = Float.MAX_VALUE
                        metrics.forEachIndexed { idx, m ->
                            val cx = leftPad + (m.wearFrequencyIndex / 100f) * plotW
                            val cy = topPad + (1f - m.festiveSuitabilityScore / 100f) * plotH
                            val dist = hypot(tap.x - cx, tap.y - cy)
                            if (dist < bestDist) {
                                bestDist = dist
                                bestIdx = idx
                            }
                        }
                        if (bestDist <= 54.dp.toPx()) {
                            onSelectIndex(bestIdx)
                        }
                    }
                }
        ) {
            val leftPad = 32.dp.toPx()
            val topPad = 14.dp.toPx()
            val bottomPad = 24.dp.toPx()
            val rightPad = 14.dp.toPx()
            val plotW = (size.width - leftPad - rightPad).coerceAtLeast(1f)
            val plotH = (size.height - topPad - bottomPad).coerceAtLeast(1f)
            val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)

            // Outer axes
            drawRect(
                color = gridColor,
                topLeft = Offset(leftPad, topPad),
                size = Size(plotW, plotH),
                style = Stroke(width = 1.2f)
            )
            // Midpoint 50/50 quadrant lines
            val midX = leftPad + plotW * 0.5f
            val midY = topPad + plotH * 0.5f
            drawLine(gridColor, Offset(midX, topPad), Offset(midX, topPad + plotH), strokeWidth = 1f, pathEffect = dash)
            drawLine(gridColor, Offset(leftPad, midY), Offset(leftPad + plotW, midY), strokeWidth = 1f, pathEffect = dash)

            // Quadrant captions
            val qTopLeft = textMeasurer.measure("FESTIVE GEMS", style = axisStyle)
            val qTopRight = textMeasurer.measure("STAR ROTATION", style = axisStyle)
            val qBotLeft = textMeasurer.measure("UNDER-STYLED", style = axisStyle)
            val qBotRight = textMeasurer.measure("DAILY CORE", style = axisStyle)
            drawText(qTopLeft, topLeft = Offset(leftPad + 6.dp.toPx(), topPad + 4.dp.toPx()))
            drawText(qTopRight, topLeft = Offset(leftPad + plotW - qTopRight.size.width - 6.dp.toPx(), topPad + 4.dp.toPx()))
            drawText(qBotLeft, topLeft = Offset(leftPad + 6.dp.toPx(), topPad + plotH - qBotLeft.size.height - 4.dp.toPx()))
            drawText(qBotRight, topLeft = Offset(leftPad + plotW - qBotRight.size.width - 6.dp.toPx(), topPad + plotH - qBotRight.size.height - 4.dp.toPx()))

            // Axis captions
            val xAxisLabel = textMeasurer.measure("Wear Frequency Index →", style = axisStyle)
            drawText(
                xAxisLabel,
                topLeft = Offset(leftPad + (plotW - xAxisLabel.size.width) / 2f, topPad + plotH + 6.dp.toPx())
            )
            val y100 = textMeasurer.measure("100%", style = axisStyle)
            val y50 = textMeasurer.measure("50%", style = axisStyle)
            val y0 = textMeasurer.measure("0%", style = axisStyle)
            drawText(y100, topLeft = Offset(0f, topPad))
            drawText(y50, topLeft = Offset(4.dp.toPx(), midY - y50.size.height / 2f))
            drawText(y0, topLeft = Offset(8.dp.toPx(), topPad + plotH - y0.size.height))

            val maxItems = metrics.maxOfOrNull { it.itemCount }?.coerceAtLeast(1) ?: 1
            metrics.forEachIndexed { idx, m ->
                val cx = leftPad + (m.wearFrequencyIndex / 100f) * plotW
                val cy = topPad + (1f - m.festiveSuitabilityScore / 100f) * plotH
                val radius = (8.dp.toPx() + (m.itemCount.toFloat() / maxItems.toFloat()) * 10.dp.toPx())
                val bubbleColor = when {
                    m.festiveSuitabilityScore >= 60 -> gold
                    m.wearFrequencyIndex >= 50 -> cobalt
                    else -> vermilion
                }
                val isSelected = idx == selectedIndex
                if (isSelected) {
                    drawCircle(
                        color = bubbleColor.copy(alpha = 0.22f),
                        radius = radius + 7.dp.toPx(),
                        center = Offset(cx, cy)
                    )
                }
                drawCircle(
                    color = bubbleColor.copy(alpha = if (isSelected) 0.96f else 0.72f),
                    radius = radius,
                    center = Offset(cx, cy)
                )
                drawCircle(
                    color = surfaceColor,
                    radius = radius,
                    center = Offset(cx, cy),
                    style = Stroke(width = if (isSelected) 2.5f else 1.2f)
                )
                val lbl = textMeasurer.measure(m.shortLabel, style = bubbleLabelStyle)
                drawText(
                    lbl,
                    topLeft = Offset(
                        x = (cx - lbl.size.width / 2f).coerceIn(leftPad, leftPad + plotW - lbl.size.width),
                        y = (cy + radius + 2.dp.toPx()).coerceAtMost(topPad + plotH - lbl.size.height)
                    )
                )
            }
        }
    }
}

@Composable
private fun StackedWearFestiveBreakdownChart(
    metrics: List<CategoryWearFestiveMetric>,
    selectedIndex: Int,
    onSelectIndex: (Int) -> Unit
) {
    val tokens = LocalAtelierTokens.current
    val maxTotal = metrics.maxOfOrNull { it.totalWears + it.unwornCount }?.coerceAtLeast(1L) ?: 1L

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.medium)
            .padding(12.dp)
            .testTag("stacked_wear_festive_panel"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        metrics.forEachIndexed { idx, metric ->
            val isSelected = idx == selectedIndex
            Surface(
                onClick = { onSelectIndex(idx) },
                shape = RoundedCornerShape(10.dp),
                color = if (isSelected) MaterialTheme.colorScheme.surface else Color.Transparent,
                border = if (isSelected) BorderStroke(1.dp, tokens.cobaltAccent) else null,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${metric.category} (${metric.itemCount} pcs)",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${metric.totalWears} wears · ${metric.festiveSuitabilityScore}% festive",
                            style = MaterialTheme.typography.labelSmall.merge(TabularNumericStyle),
                            color = tokens.cobaltAccent
                        )
                    }
                    val totalSpan = (metric.festiveWears + metric.everydayWears + metric.unwornCount).toFloat().coerceAtLeast(1f)
                    val trackWidthFraction = ((metric.totalWears + metric.unwornCount).toFloat() / maxTotal.toFloat()).coerceIn(0.18f, 1f)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth(trackWidthFraction)
                            .height(12.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                    ) {
                        if (metric.festiveWears > 0L) {
                            Box(
                                modifier = Modifier
                                    .weight((metric.festiveWears.toFloat() / totalSpan).coerceAtLeast(0.05f))
                                    .height(12.dp)
                                    .background(tokens.zariGold)
                            )
                        }
                        if (metric.everydayWears > 0L) {
                            Box(
                                modifier = Modifier
                                    .weight((metric.everydayWears.toFloat() / totalSpan).coerceAtLeast(0.05f))
                                    .height(12.dp)
                                    .background(tokens.cobaltAccent)
                            )
                        }
                        if (metric.unwornCount > 0) {
                            Box(
                                modifier = Modifier
                                    .weight((metric.unwornCount.toFloat() / totalSpan).coerceAtLeast(0.05f))
                                    .height(12.dp)
                                    .background(tokens.vermilionCampaign.copy(alpha = 0.55f))
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryMetricTooltipPanel(
    metric: CategoryWearFestiveMetric,
    inspectActionLabel: String,
    onInspectCategory: (() -> Unit)?
) {
    val tokens = LocalAtelierTokens.current
    val avgLabel = remember(metric.averageWears) {
        val rounded = (metric.averageWears * 10f).roundToInt() / 10f
        if (rounded % 1f == 0f) "${rounded.toInt()}" else "$rounded"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerLow, MaterialTheme.shapes.medium)
            .border(0.75.dp, tokens.goldHairlineBorder, MaterialTheme.shapes.medium)
            .padding(14.dp)
            .testTag("chart_tooltip_card"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "${metric.category.uppercase()} · ${metric.itemCount} PIECE(S)",
                    style = EditorialEyebrowStyle,
                    color = tokens.cobaltAccent
                )
                metric.highlightPieceName?.let { topName ->
                    Text(
                        text = "Anchor piece: $topName",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (onInspectCategory != null) {
                Surface(
                    onClick = onInspectCategory,
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.75.dp, tokens.hairlineBorder),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("chart_tooltip_filter_btn")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = inspectActionLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = tokens.cobaltAccent
                        )
                    }
                }
            }
        }

        HorizontalDivider(thickness = 0.75.dp, color = tokens.hairlineBorder)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Outlined.Insights, contentDescription = null, modifier = Modifier.size(15.dp), tint = tokens.cobaltAccent)
                    Text("WEAR FREQUENCY", style = EditorialEyebrowStyle, color = tokens.cobaltAccent)
                }
                Text(
                    text = "$avgLabel avg · ${metric.totalWears} total",
                    style = MaterialTheme.typography.titleSmall.merge(TabularNumericStyle),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${metric.wearTierLabel} · ${metric.unwornCount} unworn",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Outlined.Celebration, contentDescription = null, modifier = Modifier.size(15.dp), tint = tokens.zariGold)
                    Text("FESTIVE FIT", style = EditorialEyebrowStyle, color = tokens.zariGold)
                }
                Text(
                    text = "${metric.festiveSuitabilityScore}% score",
                    style = MaterialTheme.typography.titleSmall.merge(TabularNumericStyle),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${metric.festiveTierLabel} · ${metric.festiveReadyCount}/${metric.itemCount} ready",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ChartLegendSwatch(
    color: Color,
    label: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(color, CircleShape)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun WardrobeWearFestivePreviewCard(
    metrics: List<CategoryWearFestiveMetric>,
    onOpenAnalytics: () -> Unit,
    onSelectCategory: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (metrics.isEmpty()) return
    val tokens = LocalAtelierTokens.current
    val topFestive = remember(metrics) { metrics.maxByOrNull { it.festiveSuitabilityScore } }
    val topWorn = remember(metrics) { metrics.maxByOrNull { it.averageWears } }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.large)
            .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.large)
            .padding(14.dp)
            .testTag("wardrobe_wear_festive_preview_card"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "WEAR FREQUENCY & FESTIVE INDEX",
                    style = EditorialEyebrowStyle,
                    color = tokens.cobaltAccent
                )
                Text(
                    text = buildString {
                        topWorn?.let { append("Most worn: ${it.shortLabel}") }
                        if (topWorn != null && topFestive != null) append(" · ")
                        topFestive?.let { append("Festive peak: ${it.shortLabel} (${it.festiveSuitabilityScore}%)") }
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                onClick = onOpenAnalytics,
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                border = BorderStroke(0.75.dp, tokens.cobaltAccent.copy(alpha = 0.35f)),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("wardrobe_open_charts_btn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp),
                        tint = tokens.cobaltAccent
                    )
                    Text(
                        text = "Full Charts",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        // Compact Interactive Category Mini-Bars
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.testTag("wardrobe_mini_chart_row")
        ) {
            itemsIndexed(metrics, key = { _, m -> m.category }) { _, metric ->
                Surface(
                    onClick = { onSelectCategory(metric.category) },
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(0.75.dp, tokens.hairlineBorder),
                    modifier = Modifier
                        .width(104.dp)
                        .defaultMinSize(minHeight = 76.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = metric.shortLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                            Text(
                                text = "${metric.totalWears}w",
                                style = MaterialTheme.typography.labelSmall.merge(TabularNumericStyle),
                                color = tokens.cobaltAccent
                            )
                        }
                        // Dual mini horizontal meters: Wear Frequency + Festive Suitability
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth((metric.wearFrequencyIndex / 100f).coerceIn(0.06f, 1f))
                                        .height(5.dp)
                                        .background(tokens.cobaltAccent)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth((metric.festiveSuitabilityScore / 100f).coerceIn(0.06f, 1f))
                                        .height(5.dp)
                                        .background(tokens.zariGold)
                                )
                            }
                        }
                        Text(
                            text = "${metric.festiveSuitabilityScore}% festive",
                            style = MaterialTheme.typography.labelSmall.merge(TabularNumericStyle),
                            color = tokens.zariGold,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
