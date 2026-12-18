package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CenterFocusStrong
import androidx.compose.material.icons.outlined.ZoomIn
import androidx.compose.material.icons.outlined.ZoomOut
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.ui.theme.EditorialEyebrowStyle
import com.example.ui.theme.LocalAtelierTokens
import com.example.ui.theme.TabularNumericStyle
import kotlin.math.abs

/**
 * Interactive exhibition plate supporting smooth pinch-to-zoom, double-tap loupe toggle (1x <-> 2.5x),
 * bounded pan when zoomed, and crisp accessible zoom buttons. When at 1.0x, single-finger horizontal
 * swipes pass cleanly through to the parent HorizontalPager.
 */
@Composable
fun ZoomableEditorialPlate(
    @DrawableRes imageRes: Int,
    contentDescription: String,
    spreadNumber: String,
    isActivePage: Boolean,
    scale: Float,
    onScaleChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    showBottomScrim: Boolean = true
) {
    val tokens = LocalAtelierTokens.current
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }
    var currentSize = remember { IntSize.Zero }

    LaunchedEffect(isActivePage) {
        if (!isActivePage && scale != 1f) {
            onScaleChange(1f)
            offsetX = 0f
            offsetY = 0f
        }
    }

    LaunchedEffect(scale) {
        if (scale <= 1.01f) {
            offsetX = 0f
            offsetY = 0f
        }
    }

    val animatedScale by animateFloatAsState(
        targetValue = scale,
        animationSpec = tween(durationMillis = if (tokens.reducedMotion) 0 else 160),
        label = "lookbook_zoom_scale"
    )

    val plateShape = RoundedCornerShape(14.dp)

    Box(
        modifier = modifier
            .clip(plateShape)
            .clipToBounds()
            .background(Color(0xFF0E0E12))
            .border(
                width = if (scale > 1.05f) 1.25.dp else 0.75.dp,
                color = if (scale > 1.05f) tokens.zariGold else tokens.goldHairlineBorder,
                shape = plateShape
            )
            .onSizeChanged { measured ->
                currentSize = measured
            }
            .pointerInput(isActivePage, scale) {
                if (!isActivePage) return@pointerInput
                detectTapGestures(
                    onDoubleTap = { tapOffset ->
                        if (scale > 1.15f) {
                            onScaleChange(1f)
                            offsetX = 0f
                            offsetY = 0f
                        } else {
                            val target = 2.5f
                            val maxDx = (currentSize.width * (target - 1f)) / 2f
                            val maxDy = (currentSize.height * (target - 1f)) / 2f
                            val relX = (currentSize.width / 2f - tapOffset.x) * (target - 1f)
                            val relY = (currentSize.height / 2f - tapOffset.y) * (target - 1f)
                            onScaleChange(target)
                            offsetX = relX.coerceIn(-maxDx, maxDx)
                            offsetY = relY.coerceIn(-maxDy, maxDy)
                        }
                    }
                )
            }
            .pointerInput(isActivePage) {
                if (!isActivePage) return@pointerInput
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    var gestureScale = scale
                    var curX = offsetX
                    var curY = offsetY
                    do {
                        val event = awaitPointerEvent()
                        val pointerCount = event.changes.count { it.pressed }
                        val zoomChange = event.calculateZoom()
                        val panChange = event.calculatePan()
                        val isPinching = pointerCount >= 2 || abs(zoomChange - 1f) > 0.01f
                        val isZoomedPan = gestureScale > 1.04f && (abs(panChange.x) > 0.5f || abs(panChange.y) > 0.5f)

                        if (isPinching || isZoomedPan) {
                            val updatedScale = (gestureScale * zoomChange).coerceIn(1f, 3.5f)
                            gestureScale = updatedScale
                            onScaleChange(updatedScale)

                            if (updatedScale > 1.02f) {
                                val maxX = (currentSize.width * (updatedScale - 1f)) / 2f
                                val maxY = (currentSize.height * (updatedScale - 1f)) / 2f
                                val centroid = event.calculateCentroid(useCurrent = false)
                                val zoomShift = if (zoomChange != 1f && centroid != Offset.Unspecified) {
                                    Offset(
                                        (currentSize.width / 2f - centroid.x) * (zoomChange - 1f),
                                        (currentSize.height / 2f - centroid.y) * (zoomChange - 1f)
                                    )
                                } else Offset.Zero
                                curX = (curX * zoomChange + panChange.x + zoomShift.x).coerceIn(-maxX, maxX)
                                curY = (curY * zoomChange + panChange.y + zoomShift.y).coerceIn(-maxY, maxY)
                                offsetX = curX
                                offsetY = curY
                            } else {
                                curX = 0f
                                curY = 0f
                                offsetX = 0f
                                offsetY = 0f
                            }

                            event.changes.forEach { change ->
                                if (change.positionChanged()) change.consume()
                            }
                        }
                    } while (event.changes.any { it.pressed })
                }
            }
    ) {
        Image(
            painter = painterResource(id = imageRes),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = animatedScale
                    scaleY = animatedScale
                    translationX = if (animatedScale > 1.01f) offsetX else 0f
                    translationY = if (animatedScale > 1.01f) offsetY else 0f
                }
        )

        if (showBottomScrim && scale <= 1.05f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color(0xFF09090C).copy(alpha = 0.16f),
                            0.55f to Color.Transparent,
                            0.84f to Color(0xFF09090C).copy(alpha = 0.56f),
                            1.0f to Color(0xFF09090C).copy(alpha = 0.82f)
                        )
                    )
            )
        }

        // Top-left folio marker
        Surface(
            color = Color(0xFF0E0E12).copy(alpha = 0.78f),
            shape = RoundedCornerShape(4.dp),
            border = BorderStroke(0.75.dp, tokens.goldHairlineBorder),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp)
        ) {
            Text(
                text = "FOLIO $spreadNumber",
                style = EditorialEyebrowStyle.merge(TabularNumericStyle),
                color = tokens.zariGoldShimmer,
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
            )
        }

        // Top-right accessible loupe zoom deck (48.dp targets)
        Surface(
            color = Color(0xFF0E0E12).copy(alpha = 0.82f),
            shape = RoundedCornerShape(50),
            border = BorderStroke(0.75.dp, tokens.goldHairlineBorder),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                IconButton(
                    onClick = {
                        val next = (scale - 0.75f).coerceAtLeast(1f)
                        onScaleChange(next)
                    },
                    enabled = scale > 1.05f,
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .testTag("lookbook_zoom_out_btn")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ZoomOut,
                        contentDescription = "Zoom out editorial spread",
                        tint = if (scale > 1.05f) Color(0xFFF9F6F0) else Color(0xFF7D7B86),
                        modifier = Modifier.size(18.dp)
                    )
                }

                Text(
                    text = String.format(java.util.Locale.US, "%.1f×", scale),
                    style = MaterialTheme.typography.labelMedium.merge(TabularNumericStyle),
                    color = tokens.zariGoldShimmer,
                    modifier = Modifier
                        .padding(horizontal = 2.dp)
                        .testTag("lookbook_zoom_level")
                )

                IconButton(
                    onClick = {
                        val next = (scale + 0.75f).coerceAtMost(3.5f)
                        onScaleChange(next)
                    },
                    enabled = scale < 3.45f,
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .testTag("lookbook_zoom_in_btn")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ZoomIn,
                        contentDescription = "Zoom in editorial spread",
                        tint = if (scale < 3.45f) Color(0xFFF9F6F0) else Color(0xFF7D7B86),
                        modifier = Modifier.size(18.dp)
                    )
                }

                AnimatedVisibility(
                    visible = scale > 1.05f,
                    enter = fadeIn(tween(150)),
                    exit = fadeOut(tween(120))
                ) {
                    IconButton(
                        onClick = {
                            onScaleChange(1f)
                            offsetX = 0f
                            offsetY = 0f
                        },
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .testTag("lookbook_zoom_reset_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CenterFocusStrong,
                            contentDescription = "Reset zoom to 1x",
                            tint = tokens.zariGoldShimmer,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
