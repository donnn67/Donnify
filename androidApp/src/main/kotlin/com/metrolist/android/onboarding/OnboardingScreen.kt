package com.metrolist.android.onboarding

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.metrolist.android.extensions.findActivity
import com.metrolist.android.locale.AppLocale
import com.metrolist.android.locale.rememberAppLanguageChoices
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.brand_discord
import com.metrolist.shared.generated.resources.brand_google
import com.metrolist.shared.generated.resources.brand_lastfm
import com.metrolist.shared.generated.resources.onboarding_migration_failed
import com.metrolist.shared.generated.resources.onboarding_notifications_denied
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.icons.MetrolistIconsBrand
import com.metrolist.shared.ui.onboarding.OnboardingPage
import com.metrolist.shared.ui.onboarding.OnboardingPreferences
import com.metrolist.shared.ui.settings.SettingsHostChoice
import com.metrolist.shared.ui.settings.SettingsPageId
import com.metrolist.shared.ui.settings.SettingsPlatform
import com.metrolist.shared.ui.settings.SharedSettingsHost
import com.metrolist.shared.utils.isCrashReportingAvailable
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun OnboardingScreen(
    migration: LegacyInstallMigration,
    onComplete: (sendCrashReports: Boolean, destination: OnboardingDestination) -> Unit,
    hasLegacyInstallationOverride: Boolean? = null,
) {
    val languages = rememberAppLanguageChoices()
    val context = LocalContext.current
    val hasLegacyInstallation =
        rememberSaveable {
            hasLegacyInstallationOverride ?: migration.hasLegacyInstallation()
        }
    var libraryStartedFresh by rememberSaveable { mutableStateOf(false) }
    var migrationDone by rememberSaveable { mutableStateOf(false) }
    val steps =
        remember(hasLegacyInstallation, libraryStartedFresh) {
            buildList {
                add(DonnifyStep.WELCOME)
                if (hasLegacyInstallation && !libraryStartedFresh) add(DonnifyStep.MIGRATION)
                add(DonnifyStep.SETUP)
                add(DonnifyStep.READY)
            }
        }
    var currentStepName by rememberSaveable { mutableStateOf(DonnifyStep.WELCOME.name) }
    var sendCrashReports by rememberSaveable { mutableStateOf(false) }
    var startingFresh by rememberSaveable { mutableStateOf(false) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    var notificationsOn by
        rememberSaveable {
            val permitted =
                Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                    PackageManager.PERMISSION_GRANTED
            mutableStateOf(permitted && Settings.shared.updateNotifications)
        }
    val scope = rememberCoroutineScope()
    val migrationInProgress by migration.operationInProgress.collectAsState()
    val migrationResult by migration.operationResult.collectAsState()

    val stepIndex = steps.indexOfFirst { it.name == currentStepName }.coerceAtLeast(0)
    val step = steps[stepIndex]

    fun goTo(index: Int) {
        error = null
        currentStepName = steps[index.coerceIn(0, steps.lastIndex)].name
    }

    fun finishWith(destination: OnboardingDestination) {
        onComplete(sendCrashReports, destination)
    }

    val notificationsDenied = stringResource(Res.string.onboarding_notifications_denied)
    val notificationsLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            Settings.shared.updateNotifications = granted
            notificationsOn = granted
            error = if (granted) null else notificationsDenied
        }

    fun toggleNotifications(enabled: Boolean) {
        error = null
        if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationsLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            Settings.shared.updateNotifications = enabled
            notificationsOn = enabled
        }
    }

    val migrationFailed = stringResource(Res.string.onboarding_migration_failed)
    LaunchedEffect(step, migrationResult, migrationInProgress) {
        val result = migrationResult ?: return@LaunchedEffect
        if (step != DonnifyStep.MIGRATION || migrationInProgress) return@LaunchedEffect
        migration.clearResult()
        result
            .onSuccess {
                error = null
                if (startingFresh) {
                    libraryStartedFresh = true
                    currentStepName = DonnifyStep.SETUP.name
                } else {
                    migrationDone = true
                }
            }.onFailure { error = migrationFailed }
    }

    BackHandler(enabled = stepIndex > 0 && !migrationInProgress) { goTo(stepIndex - 1) }
    BackHandler(enabled = migrationInProgress) {}

    OnboardingContent(
        state =
            OnboardingUiState(
                step = step,
                stepIndex = stepIndex,
                stepCount = steps.size,
                hasPendingMigration = DonnifyStep.MIGRATION in steps && !migrationDone,
                migrationDone = migrationDone,
                isWorking = migrationInProgress,
                error = error,
                notificationsOn = notificationsOn,
                showCrashReports = isCrashReportingAvailable(),
                sendCrashReports = sendCrashReports,
                signedIn = Settings.shared.innerTubeCookie.isNotBlank(),
                accounts = savedAccounts(),
            ),
        preferences = {
            OnboardingPreferences(
                page = OnboardingPage.LANGUAGE_LYRICS,
                host =
                    SharedSettingsHost(
                        platform = SettingsPlatform.ANDROID,
                        onClose = {},
                        availablePages = setOf(SettingsPageId.LYRICS_AI_TRANSLATION, SettingsPageId.LYRICS_ROMANIZATION),
                        hostChoices = mapOf(SettingsHostChoice.APP_LANGUAGE to languages),
                        onHostChoiceSelected = { _, selected ->
                            Settings.shared.appLanguage = selected
                            AppLocale.applySelection(context, selected)
                            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) context.findActivity()?.recreate()
                        },
                    ),
            )
        },
        onBack = { goTo(stepIndex - 1) },
        onNext = {
            // Menyimpan pilihan notifikasi walau toggle tidak disentuh.
            if (step == DonnifyStep.SETUP) Settings.shared.updateNotifications = notificationsOn
            goTo(stepIndex + 1)
        },
        onMigrate = {
            startingFresh = false
            migration.clearResult()
            error = null
            scope.launch { migration.migrate() }
        },
        onStartFresh = {
            startingFresh = true
            error = null
            migration.clearResult()
            scope.launch { migration.startFresh() }
        },
        onToggleNotifications = ::toggleNotifications,
        onToggleCrashReports = { sendCrashReports = it },
        onStart = { finishWith(OnboardingDestination.HOME) },
        onLogin = { finishWith(OnboardingDestination.LOGIN) },
        onRestore = { finishWith(OnboardingDestination.BACKUP_RESTORE) },
    )
}

@Composable
private fun savedAccounts(): List<OnboardingAccount> {
    val google = stringResource(Res.string.brand_google)
    val lastFm = stringResource(Res.string.brand_lastfm)
    val discord = stringResource(Res.string.brand_discord)
    return buildList {
        if (
            Settings.shared.accountName.isNotBlank() ||
            Settings.shared.accountEmail.isNotBlank() ||
            Settings.shared.accountThumbnail.isNotBlank()
        ) {
            add(
                OnboardingAccount(
                    service = google,
                    displayName = Settings.shared.accountName.ifBlank { Settings.shared.accountEmail },
                    imageUrl = Settings.shared.accountThumbnail.ifBlank { null },
                    fallbackIcon = MetrolistIcons.Outlined.AccountCircle,
                    fetchGoogleImage = true,
                ),
            )
        }
        if (Settings.shared.lastFmUsername.isNotBlank() || Settings.shared.lastFmSession.isNotBlank()) {
            add(
                OnboardingAccount(
                    service = lastFm,
                    displayName = Settings.shared.lastFmUsername.ifBlank { lastFm },
                    imageUrl = null,
                    fallbackIcon = MetrolistIconsBrand.LastFm,
                    fetchLastFmImage = true,
                ),
            )
        }
        if (
            Settings.shared.discordName.isNotBlank() ||
            Settings.shared.discordUsername.isNotBlank() ||
            Settings.shared.discordAvatar.isNotBlank()
        ) {
            add(
                OnboardingAccount(
                    service = discord,
                    displayName = Settings.shared.discordName.ifBlank { Settings.shared.discordUsername },
                    imageUrl = Settings.shared.discordAvatar.ifBlank { null },
                    fallbackIcon = MetrolistIconsBrand.Discord,
                ),
            )
        }
    }
}
