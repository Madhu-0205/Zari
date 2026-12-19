package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.SurfaceTexture
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Build
import android.os.SystemClock
import android.view.Surface
import android.view.TextureView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.ui.theme.LocalAtelierTokens
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.sin

private val ZariObsidianSurface = Color(0xFF06080E)
private val ZariSapphireMist = Color(0xFF1D4F91)
private val ZariChampagneGlow = Color(0xFFE7C882)
private const val INTRO_VIDEO_FALLBACK_TIMEOUT_MS = 11_500L
private const val DEFAULT_INTRO_ASPECT_RATIO = 848f / 642f
private const val AMBIENT_SAMPLE_WIDTH = 64
private const val AMBIENT_SAMPLE_HEIGHT = 48
private const val AMBIENT_SAMPLE_INTERVAL_MS = 75L

private data class AmbientMote(
    val xFraction: Float,
    val yFraction: Float,
    val radiusDp: Float,
    val phase: Float,
    val isGold: Boolean,
    val baseAlpha: Float
)

private val IntroAmbientMotes = listOf(
    AmbientMote(0.14f, 0.10f, 1.8f, 0.1f, true, 0.50f),
    AmbientMote(0.32f, 0.07f, 1.2f, 1.4f, false, 0.42f),
    AmbientMote(0.58f, 0.12f, 2.0f, 2.6f, true, 0.46f),
    AmbientMote(0.79f, 0.08f, 1.4f, 0.8f, false, 0.40f),
    AmbientMote(0.88f, 0.18f, 1.6f, 3.3f, true, 0.36f),
    AmbientMote(0.22f, 0.21f, 1.3f, 4.1f, false, 0.32f),
    AmbientMote(0.12f, 0.82f, 1.7f, 2.1f, true, 0.42f),
    AmbientMote(0.29f, 0.90f, 1.3f, 0.5f, false, 0.38f),
    AmbientMote(0.49f, 0.86f, 2.1f, 3.8f, true, 0.50f),
    AmbientMote(0.68f, 0.93f, 1.5f, 1.9f, true, 0.44f),
    AmbientMote(0.86f, 0.84f, 1.4f, 4.6f, false, 0.36f),
    AmbientMote(0.74f, 0.78f, 1.2f, 2.9f, true, 0.34f)
)

/**
 * Full-screen edge-to-edge brand intro playing the Zari animated logo video (`R.raw.zari_logo_intro`).
 * The entire screen displays a continuous live blurred video canvas with a feathered elliptical
 * cutout mask on top of the sharp foreground edges so ONLY the animated `ZARI` logo, golden hanger,
 * and tagline appear crystal-clear—with zero visible 4:3 rectangle or seam.
 * Uses a single [TextureView] + [MediaPlayer] so Compose transitions stay smooth and emulator-safe.
 */
@Composable
fun ZariLogoIntroOverlay(
    visible: Boolean,
    reducedMotion: Boolean,
    onIntroFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAtelierTokens.current
    val currentOnFinished by rememberUpdatedState(onIntroFinished)
    val isRobolectric = remember { Build.FINGERPRINT.equals("robolectric", ignoreCase = true) }

    LaunchedEffect(visible, reducedMotion, isRobolectric) {
        if (!visible) return@LaunchedEffect
        if (reducedMotion || isRobolectric) {
            currentOnFinished()
            return@LaunchedEffect
        }
        delay(INTRO_VIDEO_FALLBACK_TIMEOUT_MS)
        currentOnFinished()
    }

    AnimatedVisibility(
        visible = visible && !reducedMotion && !isRobolectric,
        enter = fadeIn(tween(180)),
        exit = fadeOut(tween(420)),
        modifier = modifier
    ) {
        var videoAspectRatio by remember { mutableFloatStateOf(DEFAULT_INTRO_ASPECT_RATIO) }
        var firstFrameReady by remember { mutableStateOf(false) }
        var mediaPlayerRef by remember { mutableStateOf<MediaPlayer?>(null) }
        var surfaceRef by remember { mutableStateOf<Surface?>(null) }

        // Double-buffered downsampled bitmap capturing live frame colors for seamless full-bleed blur.
        // 64x48 bilinear upscaling produces silky natural blur on ALL API levels; API 31+ adds Gaussian blur.
        val ambientBuffers = remember {
            Array(2) {
                Bitmap.createBitmap(
                    AMBIENT_SAMPLE_WIDTH,
                    AMBIENT_SAMPLE_HEIGHT,
                    Bitmap.Config.ARGB_8888
                )
            }
        }
        val ambientImageBitmaps = remember {
            arrayOf(ambientBuffers[0].asImageBitmap(), ambientBuffers[1].asImageBitmap())
        }
        var activeBufferIndex by remember { mutableIntStateOf(0) }
        var ambientFrameVersion by remember { mutableIntStateOf(0) }
        var lastSampleTimeMs by remember { mutableLongStateOf(0L) }

        val shimmerTransition = rememberInfiniteTransition(label = "zari_intro_atmosphere")
        val driftPhase by shimmerTransition.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 6_400, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "zari_intro_drift"
        )

        DisposableEffect(Unit) {
            onDispose {
                runCatching { mediaPlayerRef?.stop() }
                runCatching { mediaPlayerRef?.release() }
                mediaPlayerRef = null
                runCatching { surfaceRef?.release() }
                surfaceRef = null
                ambientBuffers.forEach { bmp ->
                    runCatching { if (!bmp.isRecycled) bmp.recycle() }
                }
            }
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .clipToBounds()
                .background(ZariObsidianSurface)
                .testTag("zari_logo_intro_overlay")
        ) {
            val containerRatio = if (maxHeight > 0.dp) maxWidth / maxHeight else DEFAULT_INTRO_ASPECT_RATIO
            val safeVideoRatio = videoAspectRatio.coerceIn(0.6f, 2.4f)

            val cropToFillLandscape = containerRatio >= safeVideoRatio && (containerRatio / safeVideoRatio) <= 1.48f
            val useFullHeight = containerRatio >= safeVideoRatio && !cropToFillLandscape
            val fgWidth = if (useFullHeight) maxHeight * safeVideoRatio else maxWidth
            val fgHeight = if (useFullHeight) maxHeight else maxWidth / safeVideoRatio

            val ambientBitmap: ImageBitmap? = if (ambientFrameVersion > 0) {
                ambientImageBitmaps[activeBufferIndex]
            } else {
                null
            }
            val blurModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                Modifier.blur(radius = 28.dp)
            } else {
                Modifier
            }

            // Layer 1: Continuous full-screen blurred live video canvas (zero black letterbox bars).
            FullBleedBlurredFrame(
                ambientBitmap = ambientBitmap,
                blurModifier = blurModifier,
                modifier = Modifier.fillMaxSize()
            )

            // Layer 2: Foreground sharp video centered for the ZARI wordmark & tagline spotlight cutout.
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .requiredSize(width = fgWidth, height = fgHeight),
                contentAlignment = Alignment.Center
            ) {
                AndroidView(
                    factory = { ctx ->
                        TextureView(ctx).apply {
                            isOpaque = true
                            surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                                override fun onSurfaceTextureAvailable(
                                    surfaceTexture: SurfaceTexture,
                                    width: Int,
                                    height: Int
                                ) {
                                    val renderSurface = Surface(surfaceTexture).also { surfaceRef = it }
                                    val player = MediaPlayer()
                                    mediaPlayerRef = player
                                    runCatching {
                                        player.setSurface(renderSurface)
                                        player.setAudioAttributes(
                                            AudioAttributes.Builder()
                                                .setUsage(AudioAttributes.USAGE_MEDIA)
                                                .setContentType(AudioAttributes.CONTENT_TYPE_MOVIE)
                                                .build()
                                        )
                                        player.setVolume(0f, 0f)
                                        player.isLooping = false
                                        ctx.resources.openRawResourceFd(R.raw.zari_logo_intro).use { afd ->
                                            player.setDataSource(
                                                afd.fileDescriptor,
                                                afd.startOffset,
                                                afd.length
                                            )
                                        }
                                        player.setOnVideoSizeChangedListener { _, vw, vh ->
                                            if (vw > 0 && vh > 0) {
                                                videoAspectRatio = vw.toFloat() / vh.toFloat()
                                            }
                                        }
                                        player.setOnInfoListener { _, what, _ ->
                                            if (what == MediaPlayer.MEDIA_INFO_VIDEO_RENDERING_START) {
                                                firstFrameReady = true
                                            }
                                            false
                                        }
                                        player.setOnPreparedListener { mp ->
                                            if (mp.videoWidth > 0 && mp.videoHeight > 0) {
                                                videoAspectRatio = mp.videoWidth.toFloat() / mp.videoHeight.toFloat()
                                            }
                                            mp.start()
                                        }
                                        player.setOnCompletionListener {
                                            currentOnFinished()
                                        }
                                        player.setOnErrorListener { _, _, _ ->
                                            currentOnFinished()
                                            true
                                        }
                                        player.prepareAsync()
                                    }.onFailure {
                                        runCatching { player.release() }
                                        mediaPlayerRef = null
                                        currentOnFinished()
                                    }
                                }

                                override fun onSurfaceTextureSizeChanged(
                                    surfaceTexture: SurfaceTexture,
                                    width: Int,
                                    height: Int
                                ) = Unit

                                override fun onSurfaceTextureDestroyed(surfaceTexture: SurfaceTexture): Boolean {
                                    runCatching { mediaPlayerRef?.stop() }
                                    runCatching { mediaPlayerRef?.release() }
                                    mediaPlayerRef = null
                                    runCatching { surfaceRef?.release() }
                                    surfaceRef = null
                                    return true
                                }

                                override fun onSurfaceTextureUpdated(surfaceTexture: SurfaceTexture) {
                                    if (!firstFrameReady) {
                                        firstFrameReady = true
                                    }
                                    val now = SystemClock.elapsedRealtime()
                                    if (now - lastSampleTimeMs >= AMBIENT_SAMPLE_INTERVAL_MS && isAvailable) {
                                        lastSampleTimeMs = now
                                        val nextIndex = 1 - activeBufferIndex
                                        val target = ambientBuffers[nextIndex]
                                        if (!target.isRecycled) {
                                            runCatching {
                                                getBitmap(target)
                                                activeBufferIndex = nextIndex
                                                ambientFrameVersion++
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )

                // Sharp poster lockup displayed seamlessly until frame 1 finishes rendering.
                if (!firstFrameReady) {
                    Image(
                        painter = painterResource(id = R.drawable.img_zari_logo_lockup),
                        contentDescription = stringResource(R.string.zari_logo_cd),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .background(ZariObsidianSurface)
                    )
                }
            }

            // Layer 3: Full-screen blurred video overlay WITH feathered dual-oval DstOut cutout mask.
            // Applied purely to Compose Image (never to TextureView), so the 4:3 edges dissolve 100% into
            // the live full-screen blur on every GPU & emulator—ONLY the ZARI logo & name remain sharp!
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                    .drawWithContent {
                        drawContent()
                        val w = size.width
                        val h = size.height
                        val fgWPx = fgWidth.toPx()
                        val fgHPx = fgHeight.toPx()
                        val cx = w * 0.5f
                        val cy = h * 0.5f

                        // Cutout 1: Wide soft ellipse strictly framing the golden hanger & ZARI wordmark.
                        // Fades smoothly to 100% blurred before reaching top/bottom 4:3 video boundaries.
                        val logoCenter = Offset(cx, cy - fgHPx * 0.04f)
                        val logoBaseR = fgHPx * 0.36f
                        val logoScaleX = (fgWPx * 0.52f) / logoBaseR.coerceAtLeast(1f)
                        scale(scaleX = logoScaleX, scaleY = 1f, pivot = logoCenter) {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colorStops = arrayOf(
                                        0.0f to Color.Black,
                                        0.56f to Color.Black,
                                        0.80f to Color.Black.copy(alpha = 0.55f),
                                        1.0f to Color.Transparent
                                    ),
                                    center = logoCenter,
                                    radius = logoBaseR
                                ),
                                radius = logoBaseR,
                                center = logoCenter,
                                blendMode = BlendMode.DstOut
                            )
                        }

                        // Cutout 2: Wide feathered capsule preserving both tagline lines 100% crisp.
                        val taglineCenter = Offset(cx, cy + fgHPx * 0.295f)
                        val taglineBaseR = fgHPx * 0.165f
                        val taglineScaleX = (fgWPx * 0.54f) / taglineBaseR.coerceAtLeast(1f)
                        scale(scaleX = taglineScaleX, scaleY = 1f, pivot = taglineCenter) {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colorStops = arrayOf(
                                        0.0f to Color.Black,
                                        0.62f to Color.Black,
                                        0.85f to Color.Black.copy(alpha = 0.52f),
                                        1.0f to Color.Transparent
                                    ),
                                    center = taglineCenter,
                                    radius = taglineBaseR
                                ),
                                radius = taglineBaseR,
                                center = taglineCenter,
                                blendMode = BlendMode.DstOut
                            )
                        }
                    }
            ) {
                FullBleedBlurredFrame(
                    ambientBitmap = ambientBitmap,
                    blurModifier = blurModifier,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Layer 4: Delicate drifting sapphire & champagne zari embers floating gently in the blurred zones.
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val pulse = 0.5f + 0.5f * sin(driftPhase)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(ZariSapphireMist.copy(alpha = 0.10f + 0.05f * pulse), Color.Transparent),
                        center = Offset(w * 0.28f, h * 0.15f),
                        radius = w * 0.65f
                    ),
                    center = Offset(w * 0.28f, h * 0.15f),
                    radius = w * 0.65f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(ZariChampagneGlow.copy(alpha = 0.07f + 0.04f * (1f - pulse)), Color.Transparent),
                        center = Offset(w * 0.72f, h * 0.85f),
                        radius = w * 0.60f
                    ),
                    center = Offset(w * 0.72f, h * 0.85f),
                    radius = w * 0.60f
                )
                IntroAmbientMotes.forEach { mote ->
                    val shimmer = 0.35f + 0.65f * ((sin(driftPhase + mote.phase) + 1f) * 0.5f)
                    val dy = sin(driftPhase * 0.5f + mote.phase) * 8.dp.toPx()
                    drawCircle(
                        color = (if (mote.isGold) ZariChampagneGlow else Color(0xFF7CB7FF))
                            .copy(alpha = mote.baseAlpha * shimmer),
                        radius = mote.radiusDp.dp.toPx(),
                        center = Offset(w * mote.xFraction, h * mote.yFraction + dy)
                    )
                }
            }

            // Soft full-screen skip control inset cleanly away from camera cutouts and status bar.
            Surface(
                onClick = {
                    runCatching { mediaPlayerRef?.stop() }
                    currentOnFinished()
                },
                shape = RoundedCornerShape(50),
                color = ZariObsidianSurface.copy(alpha = 0.72f),
                border = BorderStroke(0.75.dp, tokens.goldHairlineBorder),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 18.dp, vertical = 12.dp)
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .testTag("intro_skip_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = stringResource(R.string.skip_intro),
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFFF4EFE6)
                    )
                    Icon(
                        imageVector = Icons.Outlined.SkipNext,
                        contentDescription = stringResource(R.string.skip_intro_cd),
                        tint = tokens.zariGold,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FullBleedBlurredFrame(
    ambientBitmap: ImageBitmap?,
    blurModifier: Modifier,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.background(ZariObsidianSurface)
    ) {
        if (ambientBitmap != null) {
            Image(
                bitmap = ambientBitmap,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                filterQuality = FilterQuality.High,
                modifier = Modifier
                    .fillMaxSize()
                    .then(blurModifier)
                    .alpha(0.95f)
            )
        } else {
            Image(
                painter = painterResource(id = R.drawable.img_zari_logo_lockup),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .then(blurModifier)
                    .alpha(0.85f)
            )
        }
    }
}

/**
 * Full Zari lockup splash screen shown during auth bootstrap or guest-to-cloud migration.
 */
@Composable
fun ZariBrandLoadingScreen(
    statusMessage: String? = null,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAtelierTokens.current
    Surface(
        modifier = modifier
            .fillMaxSize()
            .testTag("zari_brand_loading_screen"),
        color = ZariObsidianSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_zari_logo_lockup),
                contentDescription = stringResource(R.string.zari_logo_cd),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 360.dp)
                    .aspectRatio(1200f / 855f)
            )
            Spacer(Modifier.height(24.dp))
            CircularProgressIndicator(
                modifier = Modifier.size(28.dp),
                color = tokens.zariGold,
                strokeWidth = 2.5.dp
            )
            if (!statusMessage.isNullOrBlank()) {
                Spacer(Modifier.height(14.dp))
                Text(
                    text = statusMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFE6DFD3)
                )
            }
        }
    }
}
