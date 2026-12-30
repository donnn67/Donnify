package com.metrolist.shared.ui.glass

import com.metrolist.shared.ui.theme.WinterAccent
import com.metrolist.shared.ui.theme.WinterHairline
import com.metrolist.shared.ui.theme.WinterSurface
import com.metrolist.shared.ui.components.LocalPlayerAppColorScheme
import com.metrolist.shared.ui.theme.SakuraBlushMilk
import com.metrolist.shared.ui.theme.SakuraRoseFrost
import com.metrolist.shared.ui.utils.PowerSaver
import com.metrolist.shared.settings.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.composed
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.shared.ui.utils.renderEffectBlurSupported

/** Holds a recording of the screen content that glass surfaces blur behind themselves. */
class GlassBackdrop(
    val layer: GraphicsLayer,
) {
    var origin by mutableStateOf(Offset.Zero)
    var isRecording: Boolean = false
}

val LocalGlassBackdrop = staticCompositionLocalOf<GlassBackdrop?> { null }

@Composable
fun rememberGlassBackdrop(): GlassBackdrop {
    val layer = rememberGraphicsLayer()
    return remember(layer) { GlassBackdrop(layer) }
}

/** Marks the content that glass surfaces should blur. Put it on the main screen content only. */
fun Modifier.glassSource(backdrop: GlassBackdrop?): Modifier =
    if (backdrop == null) {
        this
    } else {
        this
            .onGloballyPositioned { backdrop.origin = it.positionInRoot() }
            .drawWithContent {
                backdrop.isRecording = true
                try {
                    backdrop.layer.record { this@drawWithContent.drawContent() }
                } finally {
                    backdrop.isRecording = false
                }
                drawLayer(backdrop.layer)
            }
    }

/** Scales the requested blur down so the backdrop stays readable through the glass. */
private const val BlurClarity = 0.80f

/** Gives the blurred backdrop back some of the colour that blurring washes out. */
private val GlassSaturation = ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(1.35f) })

/** Rim for both themes: white highlight on top; light theme darkens toward the bottom. */
private fun rimBrush(
    light: Boolean,
    scale: Float,
): Brush {
    fun white(alpha: Float) = Color.White.copy(alpha = (alpha * scale).coerceIn(0f, 1f))

    fun black(alpha: Float) = Color.Black.copy(alpha = (alpha * scale).coerceIn(0f, 1f))
    return if (light) {
        Brush.verticalGradient(0f to white(0.95f), 0.3f to black(0.08f), 1f to black(0.16f))
    } else {
        Brush.verticalGradient(0f to white(0.34f), 0.5f to white(0.07f), 1f to white(0.16f))
    }
}

/**
 * Soft shadow drawn only outside [shape], so it never darkens the translucent glass itself.
 * Must come before clip in the modifier chain.
 */
private fun Modifier.softShadow(
    shape: Shape,
    enabled: Boolean,
): Modifier =
    if (!enabled) {
        this
    } else {
        drawWithCache {
            val outline = shape.createOutline(size, layoutDirection, this)
            val path = Path().apply { addOutline(outline) }
            val strokes = List(6) { Stroke(width = ((it + 1) * 2).dp.toPx()) }
            val drop = 2.dp.toPx()
            val color = Color.Black.copy(alpha = 0.018f)
            onDrawBehind {
                clipPath(path, ClipOp.Difference) {
                    translate(top = drop) {
                        strokes.forEach { drawOutline(outline, color, style = it) }
                    }
                }
            }
        }
    }

/** Frosted glass: blurred backdrop, soft light tint and a thin bright rim. */
@Composable
fun Modifier.glass(
    shape: Shape,
    blurRadius: Dp = Settings.shared.glassBlurRadius.dp,
    tint: Color = Color.White.copy(alpha = Settings.shared.glassTintStrength),
): Modifier {
    val sakura = Settings.shared.sakuraThemeEnabled
    val snow = Settings.shared.isSnowTheme
    val light = MaterialTheme.colorScheme.surface.luminance() > 0.5f
    val underlay = MaterialTheme.colorScheme.surface
    val lightFill = if (sakura) SakuraBlushMilk else Color.White
    val glassTint =
        when {
            sakura -> SakuraBlushMilk.copy(alpha = tint.alpha)
            snow -> WinterAccent.copy(alpha = tint.alpha * 0.4f)
            else -> tint
        }
    val backdrop = LocalGlassBackdrop.current
    val blurLayer = rememberGraphicsLayer()
    var position by remember { mutableStateOf(Offset.Zero) }
    val radiusPx = with(LocalDensity.current) { blurRadius.toPx() } * BlurClarity
    val blurEffect = remember(radiusPx) { if (radiusPx > 0f) BlurEffect(radiusPx, radiusPx, TileMode.Clamp) else null }
    val canBlur = backdrop != null && renderEffectBlurSupported && Settings.shared.perfGlassBlur && !PowerSaver.reduceEffects && blurEffect != null
    if (!Settings.shared.liquidGlass) {
        return this
            .clip(shape)
            .background(
                when {
                    snow -> WinterSurface.copy(alpha = 0.86f)
                    sakura -> SakuraBlushMilk
                    else -> MaterialTheme.colorScheme.surfaceContainer
                },
            ).then(if (snow) Modifier.border(0.75.dp, WinterHairline, shape) else Modifier)
    }
    return this
        .onGloballyPositioned { position = it.positionInRoot() }
        .softShadow(shape, light)
        .clip(shape)
        .drawWithContent {
            val width = size.width.toInt()
            val height = size.height.toInt()
            if (canBlur && backdrop != null && blurEffect != null && width > 0 && height > 0 && !backdrop.isRecording) {
                blurLayer.renderEffect = blurEffect
                blurLayer.colorFilter = GlassSaturation
                blurLayer.record(size = IntSize(width, height)) {
                    translate(left = backdrop.origin.x - position.x, top = backdrop.origin.y - position.y) {
                        drawLayer(backdrop.layer)
                    }
                }
                drawRect(underlay)
                drawLayer(blurLayer)
                drawRect(
                    when {
                        snow -> WinterSurface.copy(alpha = 0.72f)
                        light -> lightFill.copy(alpha = 0.68f)
                        else -> Color.Black.copy(alpha = 0.22f)
                    },
                )
            } else {
                drawRect(
                    if (light) {
                        if (sakura) Color(0xE6FFF9FB) else Color(0xE6F2F2F7)
                    } else if (snow) {
                        WinterSurface.copy(alpha = 0.92f)
                    } else {
                        Color(0xE61C1C1E)
                    },
                )
            }
            val topBoost = if (light) 1.2f else 0.9f
            drawRect(
                Brush.verticalGradient(
                    listOf(
                        glassTint.copy(alpha = (glassTint.alpha * topBoost).coerceIn(0f, 1f)),
                        glassTint.copy(alpha = glassTint.alpha * 0.25f),
                    ),
                ),
            )
            // A whisper of shade at the bottom edge gives light glass some depth.
            if (light) drawRect(Brush.verticalGradient(0.6f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.04f)))
            drawContent()
            // Rim scaled by the user's rim strength setting.
            if (snow) {
                drawOutline(shape.createOutline(size, layoutDirection, this), WinterHairline, style = Stroke(width = 1.5.dp.toPx()))
            } else {
                drawOutline(
                    outline = shape.createOutline(size, layoutDirection, this),
                    brush = rimBrush(light, Settings.shared.glassRimStrength.coerceIn(0f, 2f)),
                    style = Stroke(width = 1.5.dp.toPx()),
                )
            }
        }
}

/**
 * Always-on frosted panel for popups: it blurs whatever the surrounding [glassSource] recorded,
 * regardless of the Liquid Glass switch, and keeps a dark tint so white text stays readable.
 */
@Composable
fun Modifier.glassPanel(
    shape: Shape,
    blurRadius: Dp = 36.dp,
): Modifier {
    val snow = Settings.shared.isSnowTheme
    val backdrop = LocalGlassBackdrop.current
    val blurLayer = rememberGraphicsLayer()
    var position by remember { mutableStateOf(Offset.Zero) }
    val radiusPx = with(LocalDensity.current) { blurRadius.toPx() }
    val blurEffect = remember(radiusPx) { if (radiusPx > 0f) BlurEffect(radiusPx, radiusPx, TileMode.Clamp) else null }
    val canBlur = backdrop != null && renderEffectBlurSupported && Settings.shared.perfGlassBlur && !PowerSaver.reduceEffects && blurEffect != null
    return this
        .onGloballyPositioned { position = it.positionInRoot() }
        .clip(shape)
        .drawWithContent {
            val width = size.width.toInt()
            val height = size.height.toInt()
            if (canBlur && backdrop != null && blurEffect != null && width > 0 && height > 0 && !backdrop.isRecording) {
                blurLayer.renderEffect = blurEffect
                blurLayer.record(size = IntSize(width, height)) {
                    translate(left = backdrop.origin.x - position.x, top = backdrop.origin.y - position.y) {
                        drawLayer(backdrop.layer)
                    }
                }
                drawLayer(blurLayer)
                drawRect(if (snow) WinterSurface.copy(alpha = 0.78f) else Color.Black.copy(alpha = 0.38f))
            } else {
                drawRect(if (snow) WinterSurface.copy(alpha = 0.94f) else Color(0xE61C1C1E))
            }
            drawRect(
                Brush.verticalGradient(
                    if (snow) {
                        listOf(WinterAccent.copy(alpha = 0.12f), WinterAccent.copy(alpha = 0.02f))
                    } else {
                        listOf(Color.White.copy(alpha = 0.14f), Color.White.copy(alpha = 0.03f))
                    },
                ),
            )
            drawContent()
            val panelRimScale = Settings.shared.glassRimStrength.coerceIn(0f, 2f)
            if (snow) {
                drawOutline(
                    outline = shape.createOutline(size, layoutDirection, this),
                    color = WinterAccent.copy(alpha = (0.14f * panelRimScale).coerceIn(0f, 0.5f)),
                    style = Stroke(width = 1.2.dp.toPx()),
                )
            } else {
                drawOutline(
                    outline = shape.createOutline(size, layoutDirection, this),
                    brush =
                        Brush.linearGradient(
                            colors =
                                listOf(
                                    Color.White.copy(alpha = (0.55f * panelRimScale).coerceIn(0f, 1f)),
                                    Color.White.copy(alpha = (0.06f * panelRimScale).coerceIn(0f, 1f)),
                                    Color.White.copy(alpha = (0.30f * panelRimScale).coerceIn(0f, 1f)),
                                ),
                            start = Offset.Zero,
                            end = Offset(size.width, size.height),
                        ),
                    style = Stroke(width = 1.2.dp.toPx()),
                )
            }
        }
}

/**
 * Lens bubble: a glass drop that samples the backdrop with the same blur as [glass] and has a
 * bright specular rim. Meant for the selected item of the floating navigation bar, drawn on top
 * of a frosted [glass] surface. It samples the backdrop 1:1 so labels behind it stay evenly
 * blurred instead of showing a sharp, offset copy.
 */
@Composable
fun Modifier.glassLens(
    shape: Shape,
    blurRadius: Dp = Settings.shared.glassBlurRadius.dp,
): Modifier {
    val sakura = Settings.shared.sakuraThemeEnabled
    val snow = Settings.shared.isSnowTheme
    val light = MaterialTheme.colorScheme.surface.luminance() > 0.5f
    val backdrop = LocalGlassBackdrop.current
    val lensLayer = rememberGraphicsLayer()
    var position by remember { mutableStateOf(Offset.Zero) }
    val radiusPx = with(LocalDensity.current) { blurRadius.toPx() } * BlurClarity
    val blurEffect = remember(radiusPx) { if (radiusPx > 0f) BlurEffect(radiusPx, radiusPx, TileMode.Clamp) else null }
    val canBlur =
        backdrop != null &&
            renderEffectBlurSupported &&
            Settings.shared.perfGlassLens &&
            Settings.shared.perfGlassBlur &&
            !PowerSaver.reduceEffects &&
            blurEffect != null
    if (!Settings.shared.liquidGlass) {
        return this.clip(shape).background(
            when {
                snow -> WinterSurface.copy(alpha = 0.86f)
                sakura -> SakuraRoseFrost
                else -> MaterialTheme.colorScheme.secondaryContainer
            },
        )
    }
    return this
        .onGloballyPositioned { position = it.positionInRoot() }
        .clip(shape)
        .drawWithContent {
            val width = size.width.toInt()
            val height = size.height.toInt()
            if (canBlur && backdrop != null && blurEffect != null && width > 0 && height > 0 && !backdrop.isRecording) {
                lensLayer.renderEffect = blurEffect
                lensLayer.colorFilter = GlassSaturation
                lensLayer.record(size = IntSize(width, height)) {
                    translate(left = backdrop.origin.x - position.x, top = backdrop.origin.y - position.y) {
                        drawLayer(backdrop.layer)
                    }
                }
                drawLayer(lensLayer)
                when {
                    snow -> drawRect(WinterSurface.copy(alpha = 0.72f))
                    sakura -> drawRect(SakuraRoseFrost.copy(alpha = 0.58f))
                    else -> drawRect(if (light) Color.White.copy(alpha = 0.22f) else Color.Black.copy(alpha = 0.10f))
                }
            } else {
                when {
                    snow -> drawRect(WinterSurface.copy(alpha = 0.86f))
                    sakura -> drawRect(SakuraRoseFrost.copy(alpha = 0.72f))
                    else -> drawRect(if (light) Color.Black.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.20f))
                }
            }
            // Light pools at the top edge and thins out at the bottom, which gives the drop its volume.
            drawRect(
                Brush.verticalGradient(
                    when {
                        snow -> {
                            listOf(
                                WinterAccent.copy(alpha = 0.24f),
                                WinterAccent.copy(alpha = 0.04f),
                                WinterAccent.copy(alpha = 0.14f),
                            )
                        }
                        sakura -> {
                            listOf(
                                Color.White.copy(alpha = 0.38f),
                                SakuraRoseFrost.copy(alpha = 0.14f),
                                SakuraBlushMilk.copy(alpha = 0.32f),
                            )
                        }
                        else -> {
                            listOf(
                                Color.White.copy(alpha = 0.24f),
                                Color.Transparent,
                                Color.White.copy(alpha = 0.08f),
                            )
                        }
                    },
                ),
            )
            // Theme-aware rim so the lens keeps its edge on light and dark bars.
            if (snow) {
                drawOutline(
                    outline = shape.createOutline(size, layoutDirection, this),
                    color = WinterHairline,
                    style = Stroke(width = 1.5.dp.toPx()),
                )
            } else {
                drawOutline(
                    outline = shape.createOutline(size, layoutDirection, this),
                    brush = rimBrush(light, if (light) 1.2f else 2f),
                    style = Stroke(width = 1.5.dp.toPx()),
                )
            }
            drawContent()
        }
}

/**
 * iOS-like type scale on top of the app's own typography: semibold titles and the tracking values
 * Apple uses per size. Pass a different [family] to change the typeface (see [IosFontFamily]).
 */
fun Typography.iosStyle(family: FontFamily = IosFontFamily): Typography =
    copy(
        displayLarge = displayLarge.ios(family, 0.37f, FontWeight.Bold),
        displayMedium = displayMedium.ios(family, 0.37f, FontWeight.Bold),
        displaySmall = displaySmall.ios(family, 0.37f, FontWeight.Bold),
        headlineLarge = headlineLarge.ios(family, 0.37f, FontWeight.Bold),
        headlineMedium = headlineMedium.ios(family, 0.36f, FontWeight.Bold),
        headlineSmall = headlineSmall.ios(family, 0.35f, FontWeight.Bold),
        titleLarge = titleLarge.ios(family, 0.35f, FontWeight.SemiBold),
        titleMedium = titleMedium.ios(family, -0.41f, FontWeight.SemiBold),
        titleSmall = titleSmall.ios(family, -0.24f, FontWeight.SemiBold),
        bodyLarge = bodyLarge.ios(family, -0.41f, FontWeight.Normal),
        bodyMedium = bodyMedium.ios(family, -0.24f, FontWeight.Normal),
        bodySmall = bodySmall.ios(family, -0.08f, FontWeight.Normal),
        labelLarge = labelLarge.ios(family, -0.24f, FontWeight.Medium),
        labelMedium = labelMedium.ios(family, 0f, FontWeight.Medium),
        labelSmall = labelSmall.ios(family, 0.06f, FontWeight.Medium),
    )

/**
 * Typeface used by [iosStyle]. SF Pro is licensed for Apple platforms only, so this is the system sans
 * until an open alternative such as Inter is bundled and assigned here.
 */
val IosFontFamily: FontFamily = FontFamily.SansSerif

private fun TextStyle.ios(
    family: FontFamily,
    tracking: Float,
    weight: FontWeight,
): TextStyle = copy(fontFamily = fontFamily?.takeIf { it != FontFamily.Default } ?: family, letterSpacing = tracking.sp, fontWeight = weight)

/**
 * iOS material without backdrop sampling: translucent fill, soft light at the top and a thin rim.
 * For bars and cards that live inside the scrolling content, where [glass] would sample its own screen.
 */
fun Modifier.iosMaterial(
    shape: Shape,
    fill: Color = Color.Unspecified,
): Modifier =
    composed {
        val snow = Settings.shared.isSnowTheme
        val light = MaterialTheme.colorScheme.surface.luminance() > 0.5f
        val base =
            when {
                snow -> WinterSurface.copy(alpha = 0.72f)
                fill != Color.Unspecified -> fill
                light -> Color.White.copy(alpha = 0.72f)
                else -> Color(0xFF2C2C2E).copy(alpha = 0.72f)
            }
        val sheen =
            if (snow) {
                Modifier.background(
                    Brush.verticalGradient(
                        listOf(WinterAccent.copy(alpha = 0.12f), Color.Transparent, WinterAccent.copy(alpha = 0.04f)),
                    ),
                    shape,
                )
            } else {
                Modifier
            }
        if (Settings.shared.liquidGlass) {
            softShadow(shape, light && !snow).clip(shape).background(base, shape).then(sheen).glassRim(shape)
        } else {
            clip(shape)
                .background(
                    if (snow) WinterSurface.copy(alpha = 0.86f) else MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape,
                ).then(sheen)
                .glassRim(shape)
        }
    }

/** Thin bright rim that follows the light or dark theme. */
fun Modifier.glassRim(shape: Shape): Modifier =
    composed {
        val snow = Settings.shared.isSnowTheme
        val rim = Settings.shared.glassRimStrength.coerceIn(0f, 2f)
        if (snow) {
            return@composed border(1.dp, WinterAccent.copy(alpha = (0.14f * rim).coerceIn(0f, 0.5f)), shape)
        }
        val light = MaterialTheme.colorScheme.surface.luminance() > 0.5f
        if (!Settings.shared.liquidGlass) return@composed Modifier
        border(1.dp, rimBrush(light, rim), shape)
    }

fun ColorScheme.iosGlassDark(): ColorScheme =
    copy(
        primary = Color.White,
        onPrimary = Color.Black,
        primaryContainer = Color(0xFF2C2C2E),
        onPrimaryContainer = Color.White,
        secondary = Color(0xFFE5E5EA),
        onSecondary = Color.Black,
        secondaryContainer = Color(0xFF2C2C2E),
        onSecondaryContainer = Color.White,
        tertiary = Color(0xFFE5E5EA),
        onTertiary = Color.Black,
        tertiaryContainer = Color(0xFF2C2C2E),
        onTertiaryContainer = Color.White,
        background = Color.Black,
        onBackground = Color.White,
        surface = Color.Black,
        onSurface = Color.White,
        surfaceVariant = Color(0xFF1C1C1E),
        onSurfaceVariant = Color(0xFFAEAEB2),
        surfaceDim = Color.Black,
        surfaceBright = Color(0xFF2C2C2E),
        surfaceContainerLowest = Color.Black,
        surfaceContainerLow = Color(0xFF0B0B0D),
        surfaceContainer = Color(0xFF141416),
        surfaceContainerHigh = Color(0xFF1C1C1E),
        surfaceContainerHighest = Color(0xFF2C2C2E),
        outline = Color(0xFF636366),
        outlineVariant = Color(0xFF2C2C2E),
        surfaceTint = Color.White,
    )

/** Light and Sakura player top glass is clear with a white tint and dark content; Dark uses a black tint. */
@Composable
private fun playerTopGlassIsLight(): Boolean {
    val appColorScheme = LocalPlayerAppColorScheme.current ?: MaterialTheme.colorScheme
    return Settings.shared.sakuraThemeEnabled || appColorScheme.surface.luminance() > 0.5f
}

/** Content color paired with [playerTopGlass] and [playerTopLens]. */
@Composable
fun playerTopContentColor(): Color = if (playerTopGlassIsLight()) Color(0xFF1C1C1E) else Color.White

/**
 * Clear glass that tints whatever is already drawn under it, so the artwork shows through.
 * It must not sample [LocalGlassBackdrop]: that records the screen behind the player, not the artwork.
 */
@Composable
private fun Modifier.playerTopGlassSurface(
    shape: Shape,
    selectedLens: Boolean,
): Modifier {
    val snow = Settings.shared.isSnowTheme
    val light = !snow && playerTopGlassIsLight()
    // Neutral in Light and Sakura: no theme colour, so no pink cast on the glass.
    val tint =
        when {
            snow -> WinterSurface.copy(alpha = if (selectedLens) 0.66f else 0.48f)
            light -> Color.White.copy(alpha = if (selectedLens) 0.82f else 0.62f)
            else -> Color.Black.copy(alpha = if (selectedLens) 0.20f else 0.38f)
        }
    return this
        .softShadow(shape, light)
        .clip(shape)
        .drawWithContent {
            val outline = shape.createOutline(size, layoutDirection, this)
            val rimScale = Settings.shared.glassRimStrength.coerceIn(0f, 2f)

            fun white(alpha: Float) = Color.White.copy(alpha = (alpha * rimScale).coerceIn(0f, 1f))
            drawRect(tint)
            if (snow) {
                if (selectedLens) drawRect(WinterAccent.copy(alpha = 0.12f))
                drawRect(
                    Brush.verticalGradient(
                        0f to WinterAccent.copy(alpha = if (selectedLens) 0.20f else 0.13f),
                        0.4f to Color.Transparent,
                        0.78f to Color.Transparent,
                        1f to WinterSurface.copy(alpha = 0.18f),
                    ),
                )
            } else {
                if (selectedLens && !light) drawRect(Color.White.copy(alpha = 0.16f))
                // Curved-glass volume: light enters at the top and bounces off the bottom lip.
                drawRect(
                    Brush.verticalGradient(
                        0f to Color.White.copy(alpha = if (light) 0.40f else 0.16f),
                        0.35f to Color.Transparent,
                        0.75f to Color.Transparent,
                        1f to Color.White.copy(alpha = if (light) 0.28f else 0.10f),
                    ),
                )
                // Wide faint stroke reads as glass thickness, the thin one as the specular edge.
                drawOutline(outline = outline, color = white(if (light) 0.18f else 0.07f), style = Stroke(width = 5.dp.toPx()))
            }
            drawContent()
            if (snow) {
                drawOutline(
                    outline = outline,
                    brush =
                        Brush.linearGradient(
                            0f to WinterAccent.copy(alpha = 0.30f),
                            0.45f to WinterHairline,
                            1f to WinterAccent.copy(alpha = 0.20f),
                            start = Offset.Zero,
                            end = Offset(size.width, size.height),
                        ),
                    style = Stroke(width = 1.2.dp.toPx()),
                )
                drawOutline(outline = outline, color = WinterHairline, style = Stroke(width = 0.5.dp.toPx()))
            } else {
                drawOutline(
                    outline = outline,
                    brush =
                        Brush.linearGradient(
                            0f to white(if (light) 1f else 0.70f),
                            0.4f to white(0.08f),
                            0.65f to white(0.08f),
                            1f to white(if (light) 0.80f else 0.40f),
                            start = Offset.Zero,
                            end = Offset(size.width, size.height),
                        ),
                    style = Stroke(width = 1.5.dp.toPx()),
                )
                // Neutral hairline keeps the white glass readable over pale artwork.
                if (light) drawOutline(outline = outline, color = Color.Black.copy(alpha = 0.07f), style = Stroke(width = 0.5.dp.toPx()))
            }
        }
}

/** Frosted look for small round buttons in the player top bar, matching the app's light or dark glass. */
@Composable
fun Modifier.playerTopGlass(shape: Shape): Modifier = playerTopGlassSurface(shape, selectedLens = false)

/** Selected-item bubble for the player's Audio / Video pill, matching the app's light or dark glass. */
@Composable
fun Modifier.playerTopLens(shape: Shape): Modifier = playerTopGlassSurface(shape, selectedLens = true)
