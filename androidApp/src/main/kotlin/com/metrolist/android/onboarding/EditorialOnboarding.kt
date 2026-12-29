package com.metrolist.android.onboarding

import android.provider.Settings as AndroidSettings
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.SubcomposeAsyncImage
import com.metrolist.android.R
import com.metrolist.android.ui.component.Material3SettingsGroup
import com.metrolist.android.ui.component.Material3SettingsItem
import com.metrolist.android.ui.screens.IosSpinner
import com.metrolist.shared.BuildConfig as SharedBuildConfig
import com.metrolist.shared.api.lastfm.LastFM
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.action_login
import com.metrolist.shared.generated.resources.back
import com.metrolist.shared.generated.resources.continue_action
import com.metrolist.shared.generated.resources.migrated
import com.metrolist.shared.generated.resources.onboarding_account_picture
import com.metrolist.shared.generated.resources.onboarding_continue_without_migration
import com.metrolist.shared.generated.resources.onboarding_crash_reports_description
import com.metrolist.shared.generated.resources.onboarding_crash_reports_title
import com.metrolist.shared.generated.resources.onboarding_language_lyrics_description
import com.metrolist.shared.generated.resources.onboarding_library_migrated_description
import com.metrolist.shared.generated.resources.onboarding_library_migrated_title
import com.metrolist.shared.generated.resources.onboarding_migrate_library
import com.metrolist.shared.generated.resources.onboarding_migration_complete_description
import com.metrolist.shared.generated.resources.onboarding_migration_complete_title
import com.metrolist.shared.generated.resources.onboarding_migration_description
import com.metrolist.shared.generated.resources.onboarding_migration_recovery_description
import com.metrolist.shared.generated.resources.onboarding_migration_title
import com.metrolist.shared.generated.resources.onboarding_no_saved_accounts
import com.metrolist.shared.generated.resources.onboarding_notifications_description
import com.metrolist.shared.generated.resources.onboarding_notifications_title
import com.metrolist.shared.generated.resources.onboarding_restore_backup
import com.metrolist.shared.generated.resources.onboarding_settings_hint
import com.metrolist.shared.generated.resources.ready_to_migrate
import com.metrolist.shared.generated.resources.settings_localization
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.state.GlobalYouTube
import com.metrolist.shared.state.GlobalYouTubeRepository
import com.metrolist.shared.ui.LocalIsTv
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.utils.PowerSaver
import org.jetbrains.compose.resources.stringResource

private const val PrivacyPolicyUrl = "https://metrolist.cc/privacy"

// Ganti di sini kalau resource logo Donnify bernama lain.
private val DonnifyLogo = R.drawable.splash_d

private val ButtonShape = RoundedCornerShape(14.dp)
private val CardShape = RoundedCornerShape(20.dp)

internal data class OnboardingUiState(
    val step: DonnifyStep,
    val stepIndex: Int,
    val stepCount: Int,
    val hasPendingMigration: Boolean,
    val migrationDone: Boolean,
    val isWorking: Boolean,
    val error: String?,
    val notificationsOn: Boolean,
    val showCrashReports: Boolean,
    val sendCrashReports: Boolean,
    val signedIn: Boolean,
    val accounts: List<OnboardingAccount>,
)

@Composable
internal fun OnboardingContent(
    state: OnboardingUiState,
    preferences: @Composable () -> Unit,
    onBack: () -> Unit,
    onNext: () -> Unit,
    onMigrate: () -> Unit,
    onStartFresh: () -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onToggleCrashReports: (Boolean) -> Unit,
    onStart: () -> Unit,
    onLogin: () -> Unit,
    onRestore: () -> Unit,
) {
    val isTv = LocalIsTv.current
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(isTv, state.step, state.isWorking) {
        if (isTv && !state.isWorking) {
            withFrameNanos { }
            focusRequester.requestFocus()
        }
    }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Box(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing), contentAlignment = Alignment.TopCenter) {
            AnimatedContent(
                targetState = state,
                contentKey = { it.step },
                transitionSpec = {
                    val direction = if (targetState.stepIndex >= initialState.stepIndex) 1 else -1
                    (slideInHorizontally(tween(280)) { direction * it / 5 } + fadeIn(tween(220))) togetherWith
                        (slideOutHorizontally(tween(220)) { -direction * it / 5 } + fadeOut(tween(150)))
                },
                modifier = Modifier.widthIn(max = 480.dp).fillMaxSize(),
                label = "donnifyStep",
            ) { page ->
                val primary =
                    if (isTv && page.step == state.step) Modifier.focusRequester(focusRequester) else Modifier
                when (page.step) {
                    DonnifyStep.WELCOME -> WelcomePage(page, primary, onNext, onLogin, onRestore)
                    DonnifyStep.MIGRATION -> MigrationPage(page, primary, onBack, onNext, onMigrate, onStartFresh)
                    DonnifyStep.SETUP ->
                        SetupPage(page, primary, preferences, onBack, onNext, onToggleNotifications, onToggleCrashReports)
                    DonnifyStep.READY -> ReadyPage(page, primary, onBack, onStart, onLogin, onRestore)
                }
            }
        }
    }
}

/** Kerangka halaman: header opsional, isi yang bisa digulir, aksi menempel di bawah. */
@Composable
private fun PageFrame(
    state: OnboardingUiState,
    onBack: (() -> Unit)?,
    actions: @Composable ColumnScope.() -> Unit,
    centered: Boolean = false,
    body: @Composable ColumnScope.() -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    Column(Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
        if (onBack != null) {
            Box(Modifier.fillMaxWidth().height(56.dp)) {
                TextButton(onClick = onBack, enabled = !state.isWorking, modifier = Modifier.align(Alignment.CenterStart)) {
                    Text(stringResource(Res.string.back))
                }
                Row(Modifier.align(Alignment.CenterEnd), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(state.stepCount - 1) { index ->
                        Box(
                            Modifier
                                .size(width = if (index == state.stepIndex - 1) 18.dp else 6.dp, height = 6.dp)
                                .background(
                                    if (index == state.stepIndex - 1) scheme.primary else scheme.outlineVariant,
                                    CircleShape,
                                ),
                        )
                    }
                }
            }
        }
        Column(
            modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = if (centered) Arrangement.Center else Arrangement.Top,
            content = body,
        )
        Column(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            state.error?.let {
                Text(it, color = scheme.error, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
            }
            actions()
        }
    }
}

@Composable
private fun Heading(
    title: String,
    description: String,
    align: TextAlign = TextAlign.Start,
) {
    Text(
        title,
        style = MaterialTheme.typography.headlineLarge,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.5).sp,
        color = MaterialTheme.colorScheme.onBackground,
        textAlign = align,
        modifier = Modifier.fillMaxWidth(),
    )
    Text(
        description,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = align,
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 24.dp),
    )
}

@Composable
private fun PrimaryButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Button(onClick = onClick, enabled = enabled, shape = ButtonShape, modifier = modifier.fillMaxWidth().heightIn(min = 54.dp)) {
        Text(label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun WelcomePage(
    state: OnboardingUiState,
    primaryModifier: Modifier,
    onNext: () -> Unit,
    onLogin: () -> Unit,
    onRestore: () -> Unit,
) {
    val uriHandler = LocalUriHandler.current
    PageFrame(
        state = state,
        onBack = null,
        centered = true,
        actions = {
            PrimaryButton("Get started", onNext, primaryModifier)
            // Disembunyikan jika masih ada data lama, supaya migrasi tidak terlewat.
            if (!state.hasPendingMigration) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = onRestore) { Text(stringResource(Res.string.onboarding_restore_backup)) }
                    if (!state.signedIn) {
                        TextButton(onClick = onLogin) { Text(stringResource(Res.string.action_login)) }
                    }
                }
            }
            TextButton(onClick = { uriHandler.openUri(PrivacyPolicyUrl) }) {
                Text(
                    "Privacy policy",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
    ) {
        AnimatedDonnifyLogo()
        Text(
            "Donnify",
            style = MaterialTheme.typography.displayMedium,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-1.5).sp,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(top = 24.dp),
        )
        Text(
            "Your music, your way.",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}

@Composable
private fun rememberReduceMotion(): Boolean {
    val context = LocalContext.current
    val systemAnimatorScale =
        remember(context) {
            runCatching {
                AndroidSettings.Global.getFloat(
                    context.contentResolver,
                    AndroidSettings.Global.ANIMATOR_DURATION_SCALE,
                    1f,
                )
            }.getOrDefault(1f)
        }
    return systemAnimatorScale == 0f || PowerSaver.reduceEffects
}

@Composable
private fun AnimatedDonnifyLogo() {
    val reduceMotion = rememberReduceMotion()
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    val scale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.78f,
        animationSpec =
            if (reduceMotion) {
                snap()
            } else {
                spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow)
            },
        label = "welcomeLogoScale",
    )
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec =
            if (reduceMotion) {
                snap()
            } else {
                tween(durationMillis = 520, easing = FastOutSlowInEasing)
            },
        label = "welcomeLogoAlpha",
    )
    val lift by animateDpAsState(
        targetValue = if (visible) 0.dp else 16.dp,
        animationSpec =
            if (reduceMotion) {
                snap()
            } else {
                spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow)
            },
        label = "welcomeLogoLift",
    )
    val liftPx = with(LocalDensity.current) { lift.toPx() }
    Box(modifier = Modifier.size(176.dp), contentAlignment = Alignment.Center) {
        if (reduceMotion) {
            WelcomeLogoGlow(progress = 0.5f, modifier = Modifier.fillMaxSize())
        } else {
            val transition = rememberInfiniteTransition(label = "welcomeLogoGlow")
            val breathe by transition.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec =
                    infiniteRepeatable(
                        animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse,
                    ),
                label = "welcomeLogoBreathe",
            )
            WelcomeLogoGlow(progress = breathe, modifier = Modifier.fillMaxSize())
        }
        Image(
            painter = painterResource(DonnifyLogo),
            contentDescription = null,
            modifier =
                Modifier
                    .size(128.dp)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        this.alpha = alpha
                        translationY = liftPx
                    },
        )
    }
}

@Composable
private fun WelcomeLogoGlow(
    progress: Float,
    modifier: Modifier = Modifier,
) {
    val primary = MaterialTheme.colorScheme.primary
    val tertiary = MaterialTheme.colorScheme.tertiary
    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val baseRadius = size.minDimension * 0.36f
        val pulseRadius = baseRadius * (1f + 0.05f * progress)
        drawCircle(
            brush =
                Brush.radialGradient(
                    colors =
                        listOf(
                            primary.copy(alpha = 0.15f + 0.06f * progress),
                            tertiary.copy(alpha = 0.05f + 0.03f * progress),
                            Color.Transparent,
                        ),
                    center = center,
                    radius = pulseRadius * 1.55f,
                ),
            radius = pulseRadius * 1.55f,
            center = center,
        )
        drawCircle(
            color = primary.copy(alpha = 0.14f + 0.08f * progress),
            radius = pulseRadius * 1.06f,
            center = center,
            style = Stroke(width = 1.25.dp.toPx()),
        )
    }
}

@Composable
private fun MigrationPage(
    state: OnboardingUiState,
    primaryModifier: Modifier,
    onBack: () -> Unit,
    onNext: () -> Unit,
    onMigrate: () -> Unit,
    onStartFresh: () -> Unit,
) {
    val done = state.migrationDone
    val noAccounts = state.accounts.isEmpty()
    PageFrame(
        state = state,
        onBack = onBack,
        actions = {
            PrimaryButton(
                label = stringResource(if (done) Res.string.continue_action else Res.string.onboarding_migrate_library),
                onClick = if (done) onNext else onMigrate,
                modifier = primaryModifier,
                enabled = !state.isWorking,
            )
            if (!done && state.error != null) {
                TextButton(onClick = onStartFresh, enabled = !state.isWorking) {
                    Text(stringResource(Res.string.onboarding_continue_without_migration))
                }
            }
        },
    ) {
        Heading(
            title =
                stringResource(
                    when {
                        !done -> Res.string.onboarding_migration_title
                        noAccounts -> Res.string.onboarding_library_migrated_title
                        else -> Res.string.onboarding_migration_complete_title
                    },
                ),
            description =
                stringResource(
                    when {
                        !done && state.error != null -> Res.string.onboarding_migration_recovery_description
                        !done -> Res.string.onboarding_migration_description
                        noAccounts -> Res.string.onboarding_library_migrated_description
                        else -> Res.string.onboarding_migration_complete_description
                    },
                ),
        )
        MigratedAccountsCard(state.accounts, migrated = done)
        if (state.isWorking) IosSpinner(Modifier.padding(top = 24.dp))
    }
}

@Composable
private fun SetupPage(
    state: OnboardingUiState,
    primaryModifier: Modifier,
    preferences: @Composable () -> Unit,
    onBack: () -> Unit,
    onNext: () -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onToggleCrashReports: (Boolean) -> Unit,
) {
    PageFrame(
        state = state,
        onBack = onBack,
        actions = { PrimaryButton(stringResource(Res.string.continue_action), onNext, primaryModifier) },
    ) {
        Heading("Quick setup", "You can change all of this later in Settings.")
        ToneCard {
            SwitchRow(
                icon = MetrolistIcons.Outlined.NotificationsNone,
                title = stringResource(Res.string.onboarding_notifications_title),
                description = stringResource(Res.string.onboarding_notifications_description),
                checked = state.notificationsOn,
                onCheckedChange = onToggleNotifications,
            )
            if (state.showCrashReports) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SwitchRow(
                    icon = MetrolistIcons.Outlined.Security,
                    title = stringResource(Res.string.onboarding_crash_reports_title),
                    description = stringResource(Res.string.onboarding_crash_reports_description),
                    checked = state.sendCrashReports,
                    onCheckedChange = onToggleCrashReports,
                )
            }
        }
        Text(
            stringResource(Res.string.settings_localization),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.fillMaxWidth().padding(top = 28.dp),
        )
        Text(
            stringResource(Res.string.onboarding_language_lyrics_description),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 12.dp),
        )
        preferences()
    }
}

@Composable
private fun ToneCard(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = CardShape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        // Garis tipis menjaga kartu tetap terlihat di tema Pure Black.
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(content = content)
    }
}

@Composable
private fun SwitchRow(
    icon: ImageVector,
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
                .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = scheme.primary, modifier = Modifier.size(24.dp))
        Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = scheme.onSurface)
            Text(description, style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = null)
    }
}

@Composable
private fun ReadyPage(
    state: OnboardingUiState,
    primaryModifier: Modifier,
    onBack: () -> Unit,
    onStart: () -> Unit,
    onLogin: () -> Unit,
    onRestore: () -> Unit,
) {
    PageFrame(
        state = state,
        onBack = onBack,
        centered = true,
        actions = {
            if (state.signedIn) {
                PrimaryButton("Start listening", onStart, primaryModifier)
            } else {
                PrimaryButton("Log in with Google", onLogin, primaryModifier)
                OutlinedButton(onClick = onStart, shape = ButtonShape, modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp)) {
                    Text("Start listening", style = MaterialTheme.typography.titleMedium)
                }
            }
            TextButton(onClick = onRestore) { Text(stringResource(Res.string.onboarding_restore_backup)) }
        },
    ) {
        Image(painterResource(DonnifyLogo), contentDescription = null, modifier = Modifier.size(88.dp))
        Spacer(Modifier.height(24.dp))
        Heading("Ready to listen", stringResource(Res.string.onboarding_settings_hint), TextAlign.Center)
    }
}

@Composable
private fun MigratedAccountsCard(
    accounts: List<OnboardingAccount>,
    migrated: Boolean,
) {
    Box(Modifier.fillMaxWidth()) {
        Material3SettingsGroup(
            items =
                if (accounts.isEmpty()) {
                    listOf(
                        Material3SettingsItem(
                            icon = MetrolistIcons.Filled.Info,
                            title = { Text(stringResource(Res.string.onboarding_no_saved_accounts)) },
                        ),
                    )
                } else {
                    accounts.map { account ->
                        Material3SettingsItem(
                            leadingContent = { OnboardingAccountAvatar(account, migrated) },
                            title = { Text(account.displayName, maxLines = 1) },
                            description = { Text(account.service) },
                        )
                    }
                },
            horizontalPadding = 0.dp,
        )
    }
}

@Composable
private fun OnboardingAccountAvatar(
    account: OnboardingAccount,
    migrated: Boolean,
) {
    val resolvedImage by
        produceState(account.imageUrl, account.service, account.displayName) {
            if (value.isNullOrBlank() && account.fetchGoogleImage && Settings.shared.innerTubeCookie.isNotBlank()) {
                GlobalYouTube.updateCookie(Settings.shared.innerTubeCookie)
                value = GlobalYouTubeRepository.instance.getAccountInfo()?.thumbnailUrl
                if (!value.isNullOrBlank()) Settings.shared.accountThumbnail = value.orEmpty()
            }
            if (value.isNullOrBlank() && account.fetchLastFmImage && SharedBuildConfig.LASTFM_API_KEY.isNotBlank()) {
                value =
                    LastFM
                        .getUserInfo(GlobalYouTube.client, account.displayName, SharedBuildConfig.LASTFM_API_KEY)
                        .getOrNull()
                        ?.image
                        ?.lastOrNull { it.url.isNotBlank() }
                        ?.url
            }
        }
    Box(Modifier.size(54.dp)) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHighest,
            modifier = Modifier.size(50.dp).align(Alignment.Center),
        ) {
            if (resolvedImage.isNullOrBlank()) {
                Icon(account.fallbackIcon, contentDescription = null, modifier = Modifier.padding(13.dp))
            } else {
                SubcomposeAsyncImage(
                    model = resolvedImage,
                    contentDescription = stringResource(Res.string.onboarding_account_picture, account.service),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    loading = { Icon(account.fallbackIcon, contentDescription = null, modifier = Modifier.padding(13.dp)) },
                    error = { Icon(account.fallbackIcon, contentDescription = null, modifier = Modifier.padding(13.dp)) },
                )
            }
        }
        Surface(
            shape = CircleShape,
            color = if (migrated) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer,
            contentColor = if (migrated) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.size(21.dp).align(Alignment.BottomEnd),
        ) {
            Icon(
                if (migrated) MetrolistIcons.Filled.Check else MetrolistIcons.Filled.Info,
                contentDescription = stringResource(if (migrated) Res.string.migrated else Res.string.ready_to_migrate),
                modifier = Modifier.padding(4.dp),
            )
        }
    }
}
