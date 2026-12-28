/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.shared.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.shared.BuildConfig
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.about_banner
import com.metrolist.shared.generated.resources.about_logo
import com.metrolist.shared.generated.resources.about_play_favorite_song
import com.metrolist.shared.generated.resources.about_supported_by
import com.metrolist.shared.generated.resources.app_name
import com.metrolist.shared.generated.resources.back
import com.metrolist.shared.generated.resources.build_type_debug
import com.metrolist.shared.generated.resources.build_type_release
import com.metrolist.shared.generated.resources.devmode_already_active
import com.metrolist.shared.generated.resources.devtools_enabled
import com.metrolist.shared.generated.resources.metro_easter_egg_disabled
import com.metrolist.shared.generated.resources.metro_easter_egg_enabled
import com.metrolist.shared.generated.resources.play
import com.metrolist.shared.generated.resources.stands_with_palestine
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.settings.SliderStyle
import com.metrolist.shared.ui.components.images.AsyncImage
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.utils.getAppArchitecture
import com.metrolist.shared.ui.utils.supportsNativeBlur
import com.metrolist.shared.ui.utils.toPolygonShape
import com.metrolist.shared.ui.utils.verticalScrollWithDrag
import com.metrolist.shared.ui.utils.setText
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(
    logo: Painter,
    modifier: Modifier = Modifier,
    appName: String = "",
    version: String = BuildConfig.APP_VERSION,
    architecture: String = remember { getAppArchitecture().uppercase() },
    isDebug: Boolean = BuildConfig.DEBUG,
    colorScheme: ColorScheme = MaterialTheme.colorScheme,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    bottomInset: Dp = 0.dp,
    onNavigateBack: (() -> Unit)? = null,
    onOpenCommunityLink: ((AboutCommunityLink) -> Unit)? = null,
    onDevtoolsUnlocked: () -> Unit = {},
    onPlayFavoriteSong: ((videoId: String) -> Unit)? = null,
) {
    var logoClickCount by rememberSaveable { mutableIntStateOf(0) }
    var showClickCount by rememberSaveable { mutableIntStateOf(0) }
    var devtoolsUnlocked by remember { mutableStateOf(Settings.shared.devtoolsUnlocked) }
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val text = rememberAboutScreenText()
    val devtoolsEnabledMessage = stringResource(Res.string.devtools_enabled)
    val devmodeAlreadyActiveMessage = stringResource(Res.string.devmode_already_active)
    val metroEnabledMessage = stringResource(Res.string.metro_easter_egg_enabled)
    val metroDisabledMessage = stringResource(Res.string.metro_easter_egg_disabled)
    val playFavoriteMessage = stringResource(Res.string.about_play_favorite_song)
    val playLabel = stringResource(Res.string.play)
    val uriHandler = LocalUriHandler.current
    val clipboard = LocalClipboard.current
    var selectedContributor by remember { mutableStateOf<AboutContributor?>(null) }
    val openCommunityLink =
        onOpenCommunityLink ?: { link: AboutCommunityLink ->
            val _ = runCatching { uriHandler.openUri(link.url) }
            Unit
        }

    val onContributorLongClick: ((AboutContributor) -> Unit)? =
        onPlayFavoriteSong?.let { play ->
            { contributor ->
                contributor.favoriteSongVideoId?.let { videoId ->
                    coroutineScope.launch {
                        snackbarHostState.currentSnackbarData?.dismiss()
                        if (snackbarHostState.showSnackbar(playFavoriteMessage, playLabel) == SnackbarResult.ActionPerformed) play(videoId)
                    }
                }
            }
        }

    fun handleShowProfileClick(): Boolean {
        if (++showClickCount >= 7) {
            showClickCount = 0
            val enableMetro = Settings.shared.sliderStyle != SliderStyle.METRO
            Settings.shared.sliderStyle = if (enableMetro) SliderStyle.METRO else SliderStyle.DEFAULT
            Settings.shared.metroEasterEggUnlocked = true
            selectedContributor = null
            coroutineScope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(if (enableMetro) metroEnabledMessage else metroDisabledMessage)
            }
            return true
        }
        return false
    }

    fun handleLogoClick() {
        if (devtoolsUnlocked) {
            coroutineScope.launch { snackbarHostState.showSnackbar(devmodeAlreadyActiveMessage) }
        } else if (++logoClickCount >= 3) {
            logoClickCount = 0
            devtoolsUnlocked = true
            Settings.shared.devtoolsUnlocked = true
            onDevtoolsUnlocked()
            coroutineScope.launch { snackbarHostState.showSnackbar(devtoolsEnabledMessage) }
        }
    }

    val contentLayer = rememberGraphicsLayer()
    var contentOrigin by remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier =
            modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(aboutPalette.background)),
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .onGloballyPositioned { contentOrigin = it.positionInRoot() }
                    .drawWithContent {
                        contentLayer.record { this@drawWithContent.drawContent() }
                        drawLayer(contentLayer)
                    },
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .verticalScrollWithDrag(rememberScrollState())
                        .then(if (onNavigateBack != null) Modifier.statusBarsPadding() else Modifier)
                        .padding(contentPadding)
                        .padding(top = if (onNavigateBack != null) 56.dp else 0.dp)
                        .padding(bottom = bottomInset),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                AppHeaderCard(
                    appName = appName,
                    version = version,
                    architecture = architecture,
                    isDebug = isDebug,
                    onLogoClick = ::handleLogoClick,
                )

                DonnifyCommunitySection(
                    onDiscord = {
                        if (DONNIFY_DISCORD_USER_ID.isNotBlank()) {
                            openCommunityLink(
                                AboutCommunityLink(
                                    AboutCommunityLinkKind.DISCORD,
                                    "https://discord.com/users/$DONNIFY_DISCORD_USER_ID",
                                ),
                            )
                        } else {
                            coroutineScope.launch {
                                clipboard.setText(DONNIFY_DISCORD_USERNAME)
                                snackbarHostState.currentSnackbarData?.dismiss()
                                snackbarHostState.showSnackbar("Username Discord disalin: $DONNIFY_DISCORD_USERNAME")
                            }
                        }
                    },
                    onInstagram = { openCommunityLink(AboutCommunityLink(AboutCommunityLinkKind.TELEGRAM, DONNIFY_INSTAGRAM_URL)) },
                    onGithub = { openCommunityLink(AboutCommunityLink(AboutCommunityLinkKind.REPOSITORY, DONNIFY_GITHUB_URL)) },
                )

                CollaboratorsList(
                    contributors = listOf(AboutContributors.lead, AboutContributors.mahira),
                    text = text,
                    title = text.creatorSection,
                    onContributorClick = { selectedContributor = it },
                    onContributorLongClick = null,
                )

                CollaboratorsList(
                    contributors = listOf(AboutContributors.claude, AboutContributors.gemini, AboutContributors.deepseek),
                    text = text,
                    title = stringResource(Res.string.about_supported_by),
                    onContributorClick = { selectedContributor = it },
                    onContributorLongClick = null,
                )

                BiasSection()

                Text(
                    text = "Berbasis Metrolist oleh Mo Agamy dan kontributor",
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                    color = aboutPalette.textSecondary,
                    modifier = Modifier.fillMaxWidth(),
                )

                Text(
                    text = text.licenseDescription,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = aboutPalette.textSecondary,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.medium)
                            .clickable(role = Role.Button, onClickLabel = text.license) { openCommunityLink(aboutLicenseLink) }
                            .padding(16.dp),
                )

                Text(
                    text = stringResource(Res.string.stands_with_palestine),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = aboutPalette.textSecondary,
                )
            }
        }

        if (onNavigateBack != null) {
            AboutTopBar(
                title = text.title,
                onBack = onNavigateBack,
                contentLayer = contentLayer,
                contentOrigin = contentOrigin,
                modifier = Modifier.align(Alignment.TopCenter),
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = bottomInset),
        )
    }

    selectedContributor?.let { contributor ->
        AuthorInfoSheet(
            contributor = contributor,
            colorScheme = colorScheme,
            onDismiss = { selectedContributor = null },
            onOpenUrl = { url -> val _ = runCatching { uriHandler.openUri(url) } },
            onProfileClick =
                if (isShowProfile(contributor)) {
                    { handleShowProfileClick() }
                } else {
                    null
                },
        )
    }
}

private fun isShowProfile(contributor: AboutContributor): Boolean =
    contributor.githubHandle.equals("showtc", ignoreCase = true) ||
        contributor.name.equals("Show", ignoreCase = true)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AboutTopBar(
    title: String,
    onBack: () -> Unit,
    contentLayer: GraphicsLayer,
    contentOrigin: Offset,
    modifier: Modifier = Modifier,
) {
    val blurLayer = rememberGraphicsLayer()
    var topBarOrigin by remember { mutableStateOf(Offset.Zero) }
    val blurRadiusPx = with(LocalDensity.current) { 24.dp.toPx() }
    val blurEffect = remember(blurRadiusPx) { BlurEffect(blurRadiusPx, blurRadiusPx, TileMode.Clamp) }
    val canBlur = supportsNativeBlur()
    val palette = aboutPalette
    val barColor = palette.background.first()

    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .onGloballyPositioned { topBarOrigin = it.positionInRoot() }
                .drawWithContent {
                    val width = size.width.toInt()
                    val height = size.height.toInt()
                    if (canBlur && width > 0 && height > 0) {
                        blurLayer.renderEffect = blurEffect
                        blurLayer.record(size = IntSize(width, height)) {
                            translate(
                                left = contentOrigin.x - topBarOrigin.x,
                                top = contentOrigin.y - topBarOrigin.y,
                            ) {
                                drawLayer(contentLayer)
                            }
                        }
                        // Opaque base first, so sharp content doesn't show through on light themes.
                        drawRect(barColor)
                        drawLayer(blurLayer)
                        drawRect(barColor.copy(alpha = 0.35f))
                    } else {
                        drawRect(barColor)
                    }
                    drawContent()
                }
                .windowInsetsPadding(TopAppBarDefaults.windowInsets)
                .height(56.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack, shapes = IconButtonDefaults.shapes()) {
                Icon(
                    imageVector = MetrolistIcons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(Res.string.back),
                    tint = palette.textPrimary,
                )
            }
            Text(
                text = title,
                color = aboutPalette.textPrimary,
                fontSize = 18.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = 4.dp),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun contributorShape(contributor: AboutContributor): Shape =
    when (contributor.avatarShape) {
        AboutAvatarShape.COOKIE_4_SIDED -> MaterialShapes.Cookie4Sided.toPolygonShape()
        AboutAvatarShape.COOKIE_6_SIDED -> MaterialShapes.Cookie6Sided.toPolygonShape()
        AboutAvatarShape.COOKIE_9_SIDED -> MaterialShapes.Cookie9Sided.toPolygonShape()
        AboutAvatarShape.BURST -> MaterialShapes.Cookie12Sided.toPolygonShape()
        AboutAvatarShape.PUFFY_DIAMOND -> MaterialShapes.Cookie4Sided.toPolygonShape()
        AboutAvatarShape.SUNNY -> MaterialShapes.Cookie9Sided.toPolygonShape()
        AboutAvatarShape.GEM -> MaterialShapes.Cookie12Sided.toPolygonShape()
    }

@Composable
private fun AppHeaderCard(
    appName: String,
    version: String,
    architecture: String,
    isDebug: Boolean,
    onLogoClick: () -> Unit,
) {
    val heroShape = RoundedCornerShape(28.dp)
    val saturationFilter =
        remember {
            ColorFilter.colorMatrix(
                ColorMatrix().apply { setToSaturation(0.2f) },
            )
        }
    val buildType = stringResource(if (isDebug) Res.string.build_type_debug else Res.string.build_type_release)
    val displayName = appName.ifBlank { stringResource(Res.string.app_name) }

    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(240.dp)
                .clip(heroShape)
                .background(Color(0xFF141414)),
    ) {
        Image(
            painter = painterResource(Res.drawable.about_banner),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = Alignment.CenterEnd,
            colorFilter = saturationFilter,
            modifier = Modifier.matchParentSize(),
        )
        Box(
            modifier =
                Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colorStops =
                                arrayOf(
                                    0f to Color.Black.copy(alpha = 0.10f),
                                    0.5f to Color.Black.copy(alpha = 0.25f),
                                    1f to Color.Black.copy(alpha = 0.85f),
                                ),
                        ),
                    ),
        )
        Box(
            modifier =
                Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colorStops =
                                arrayOf(
                                    0f to Color.Black.copy(alpha = 0.40f),
                                    1f to Color.Transparent,
                                ),
                        ),
                    ),
        )
        Row(
            modifier =
                Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val logoShape = RoundedCornerShape(18.dp)
            Image(
                painter = painterResource(Res.drawable.about_logo),
                contentDescription = stringResource(Res.string.app_name),
                contentScale = ContentScale.Crop,
                modifier =
                    Modifier
                        .size(64.dp)
                        .clip(logoShape)
                        .clickable(onClick = onLogoClick)
                        .border(1.dp, Color.White.copy(alpha = 0.15f), logoShape),
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = displayName,
                    color = Color.White,
                    fontSize = 26.sp,
                    lineHeight = 30.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "$version · $architecture · $buildType",
                    color = Color.White.copy(alpha = 0.75f),
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun ContributorAvatar(
    contributor: AboutContributor,
    size: Dp,
) {
    val isDark = aboutPalette.isDark
    Box(
        modifier =
            Modifier
                .size(size)
                .clip(CircleShape)
                .background(if (isDark) Color.White.copy(alpha = 0.10f) else Color(0xFF111111)),
        contentAlignment = Alignment.Center,
    ) {
        if (contributor.showInitials) {
            Text(
                text = contributor.name.take(1).uppercase(),
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
            )
        } else if (contributor.avatarRes != null) {
            Image(
                painter = painterResource(contributor.avatarRes),
                contentDescription = contributor.name,
                contentScale = ContentScale.Fit,
                colorFilter = ColorFilter.tint(Color.White),
                modifier = Modifier.fillMaxSize().padding(6.dp),
            )
        } else {
            AsyncImage(
                url = contributor.avatarUrl,
                contentDescription = contributor.name,
                shape = CircleShape,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
private fun CollaboratorsList(
    contributors: List<AboutContributor>,
    text: AboutScreenText,
    onContributorClick: (AboutContributor) -> Unit,
    onContributorLongClick: ((AboutContributor) -> Unit)?,
    title: String? = text.collaborators,
) {
    Column(Modifier.fillMaxWidth()) {
        title?.let {
            Text(
                text = it,
                color = aboutPalette.textSecondary,
                fontSize = 13.sp,
                lineHeight = 16.sp,
                fontWeight = FontWeight.Medium,
                modifier =
                    Modifier
                        .padding(bottom = 10.dp)
                        .semantics { heading() },
            )
        }
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .aboutGlassPanel(RoundedCornerShape(22.dp)),
        ) {
            contributors.forEachIndexed { index, contributor ->
                if (index > 0) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .padding(start = 68.dp)
                            .height(1.dp)
                            .background(aboutPalette.divider),
                    )
                }
                val longClick =
                    onContributorLongClick
                        ?.takeIf { contributor.favoriteSongVideoId != null }
                        ?.let { callback -> { callback(contributor) } }
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(68.dp)
                            .combinedClickable(
                                onLongClick = longClick,
                                onClick = { onContributorClick(contributor) },
                            ).padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ContributorAvatar(contributor = contributor, size = 42.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = contributor.name,
                            color = aboutPalette.textPrimary,
                            fontSize = 16.sp,
                            lineHeight = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text =
                                contributor.subtitle ?: text.roleLabel(contributor.role),
                            color = aboutPalette.textSecondary,
                            fontSize = 13.sp,
                            lineHeight = 16.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Icon(
                        imageVector = MetrolistIcons.Outlined.ChevronRight,
                        contentDescription = null,
                        tint = aboutPalette.textSecondary.copy(alpha = 0.55f),
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}
