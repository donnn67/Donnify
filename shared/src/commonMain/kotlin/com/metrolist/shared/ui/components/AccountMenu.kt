@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.shared.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import com.metrolist.shared.settings.Settings
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.metrolist.shared.BuildConfig
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.account_login_with_token
import com.metrolist.shared.generated.resources.account_logout_confirm
import com.metrolist.shared.generated.resources.account_logout_message
import com.metrolist.shared.generated.resources.account_menu_license
import com.metrolist.shared.generated.resources.account_sign_in
import com.metrolist.shared.generated.resources.account_user_icon
import com.metrolist.shared.generated.resources.action_logout
import com.metrolist.shared.generated.resources.cancel
import com.metrolist.shared.generated.resources.integrations
import com.metrolist.shared.generated.resources.listen_together
import com.metrolist.shared.generated.resources.menu_history
import com.metrolist.shared.generated.resources.settings
import com.metrolist.shared.generated.resources.statistics
import com.metrolist.shared.generated.resources.switch_youtube_channel
import com.metrolist.shared.ui.components.AlertDialog
import com.metrolist.shared.ui.components.images.AsyncImage
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.navigation.navigationPopupSource
import com.metrolist.shared.ui.utils.rememberCopyAppDiagnostics
import com.metrolist.shared.ui.utils.verticalScrollWithDrag
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Duration.Companion.milliseconds
import androidx.compose.ui.window.Popup as PlatformPopup

@Composable
fun AccountMenu(
    isSignedIn: Boolean,
    accountName: String?,
    accountSubtitle: String?,
    accountImageUrl: String?,
    onDismiss: () -> Unit,
    onSignIn: () -> Unit,
    onTokenLogin: () -> Unit,
    onSwitchChannel: () -> Unit,
    onNavigateToStatistics: (() -> Unit)? = null,
    onNavigateToIntegrations: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onLogout: (onSuccess: () -> Unit) -> Unit,
    onNavigateToHistory: (() -> Unit)? = null,
    isLoggingOut: Boolean = false,
    showStatistics: Boolean = true,
    showIntegrations: Boolean = true,
    alignToAnchorEnd: Boolean = false,
    menuMaxWidth: Dp = 360.dp,
    initialFocusRequester: FocusRequester? = null,
    focusModifier: @Composable (Shape) -> Modifier = { Modifier },
    afterMenuContent: (@Composable ColumnScope.((() -> Unit) -> Unit) -> Unit)? = null,
    headerAvatar: (@Composable () -> Unit)? = null,
) {
    val dismissal = remember { AccountMenuDismissal() }
    val density = LocalDensity.current
    val windowSize = LocalWindowInfo.current.containerSize
    val popupSpacing = with(density) { 4.dp.roundToPx() }
    val windowWidth = with(density) { windowSize.width.toDp() }
    val windowHeight = with(density) { windowSize.height.toDp() }
    val menuWidth = (windowWidth - 16.dp).coerceAtMost(menuMaxWidth)
    val maxMenuHeight = (windowHeight - 64.dp).coerceIn(240.dp, 640.dp)
    val popupPositionProvider =
        remember(popupSpacing, alignToAnchorEnd) {
            object : PopupPositionProvider {
                override fun calculatePosition(
                    anchorBounds: IntRect,
                    windowSize: IntSize,
                    layoutDirection: LayoutDirection,
                    popupContentSize: IntSize,
                ): IntOffset {
                    val anchorToRight =
                        if (alignToAnchorEnd) {
                            layoutDirection == LayoutDirection.Ltr
                        } else {
                            layoutDirection == LayoutDirection.Rtl
                        }
                    val desiredX =
                        if (anchorToRight) {
                            anchorBounds.right - popupContentSize.width
                        } else {
                            anchorBounds.left
                        }
                    val belowAnchor = anchorBounds.bottom + popupSpacing
                    val aboveAnchor = anchorBounds.top - popupSpacing - popupContentSize.height
                    val desiredY =
                        if (belowAnchor + popupContentSize.height <= windowSize.height) {
                            belowAnchor
                        } else {
                            aboveAnchor
                        }
                    return IntOffset(
                        desiredX.coerceIn(0, (windowSize.width - popupContentSize.width).coerceAtLeast(0)),
                        desiredY.coerceIn(0, (windowSize.height - popupContentSize.height).coerceAtLeast(0)),
                    )
                }
            }
        }

    val animateDismiss = { dismissal.dismiss() }
    val menuContent: @Composable () -> Unit = {
        AccountMenuContainer(
            modifier =
                Modifier
                    .width(menuWidth)
                    .heightIn(max = maxMenuHeight),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
            AccountMenuContent(
                isSignedIn = isSignedIn,
                accountName = accountName,
                accountSubtitle = accountSubtitle,
                accountImageUrl = accountImageUrl,
                onDismiss = dismissal::dismiss,
                onSignIn = onSignIn,
                onTokenLogin = onTokenLogin,
                onSwitchChannel = onSwitchChannel,
                onNavigateToStatistics = onNavigateToStatistics,
                onNavigateToIntegrations = onNavigateToIntegrations,
                onNavigateToSettings = onNavigateToSettings,
                onNavigateToHistory = onNavigateToHistory,
                onLogout = { onLogout(animateDismiss) },
                isLoggingOut = isLoggingOut,
                showStatistics = showStatistics,
                showIntegrations = showIntegrations,
                modifier = Modifier.padding(14.dp),
                initialFocusRequester = initialFocusRequester,
                focusModifier = focusModifier,
                afterMenuContent = afterMenuContent,
                headerAvatar = headerAvatar,
            )
        }
    }
    PopupVisibility(dismissal.visible, onHidden = { dismissal.finish(onDismiss) }) {
        val interactive = checkNotNull(LocalPopupSession.current).state.acceptsInput
        val dismissRequest = { if (interactive && !isLoggingOut) animateDismiss() }
        AccountMenuScrim(visible = dismissal.visible, onClick = dismissRequest)
        Popup(
            popupPositionProvider = popupPositionProvider,
            onDismissRequest = dismissRequest,
            properties = PopupProperties(focusable = true),
            content = menuContent,
        )
    }
}

@Composable
internal fun AccountMenuContent(
    isSignedIn: Boolean,
    accountName: String?,
    accountSubtitle: String?,
    accountImageUrl: String?,
    onDismiss: (() -> Unit) -> Unit,
    onSignIn: () -> Unit,
    onTokenLogin: () -> Unit,
    onSwitchChannel: () -> Unit,
    onNavigateToStatistics: (() -> Unit)? = null,
    onNavigateToIntegrations: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onLogout: () -> Unit,
    onNavigateToHistory: (() -> Unit)? = null,
    isLoggingOut: Boolean = false,
    showStatistics: Boolean = true,
    showIntegrations: Boolean = true,
    modifier: Modifier = Modifier,
    initialFocusRequester: FocusRequester? = null,
    focusModifier: @Composable (Shape) -> Modifier = { Modifier },
    afterMenuContent: (@Composable ColumnScope.((() -> Unit) -> Unit) -> Unit)? = null,
    headerAvatar: (@Composable () -> Unit)? = null,
) {
    val colorScheme = MaterialTheme.colorScheme
    var showLogoutDialog by remember { mutableStateOf(false) }
    val copyDiagnostics = rememberCopyAppDiagnostics(isSignedIn = isSignedIn)

    Column(
        modifier = Modifier.verticalScrollWithDrag(rememberScrollState()).then(modifier),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        AccountMenuHeader(
            modifier = Modifier.expressiveEntrance(0),
            isSignedIn = isSignedIn,
            accountName = accountName,
            accountSubtitle = accountSubtitle,
            accountImageUrl = accountImageUrl,
            onClick = { onDismiss(if (isSignedIn) onNavigateToSettings else onSignIn) },
            onAvatarClick = { onDismiss(if (isSignedIn) onSwitchChannel else onSignIn) },
            onTokenClick = { onDismiss(onTokenLogin) },
            onLogout = { showLogoutDialog = true },
            isLoggingOut = isLoggingOut,
            initialFocusRequester = initialFocusRequester,
            focusModifier = focusModifier,
            headerAvatar = headerAvatar,
        )

        val items =
            buildList {
                if (onNavigateToHistory != null) {
                    add(
                        AccountMenuItem(stringResource(Res.string.menu_history), MetrolistIcons.Filled.MusicHistory) {
                            onDismiss(onNavigateToHistory)
                        },
                    )
                }
                if (showStatistics && onNavigateToStatistics != null) {
                    add(
                        AccountMenuItem(stringResource(Res.string.statistics), MetrolistIcons.Filled.SsidChart) {
                            onDismiss(onNavigateToStatistics)
                        },
                    )
                }
                if (showIntegrations) {
                    add(
                        AccountMenuItem(stringResource(Res.string.integrations), MetrolistIcons.Outlined.Api) {
                            onDismiss(onNavigateToIntegrations)
                        },
                    )
                }
                add(
                    AccountMenuItem(stringResource(Res.string.settings), MetrolistIcons.Outlined.Settings) {
                        onDismiss(onNavigateToSettings)
                    },
                )
            }
        AccountMenuList(items, focusModifier, Modifier.expressiveEntrance(2))

        afterMenuContent?.invoke(this, onDismiss)

        Text(
            "Donnify v${BuildConfig.APP_VERSION} \u00B7 ${stringResource(Res.string.account_menu_license)}",
            modifier =
                Modifier
                    .fillMaxWidth()
                    .expressiveEntrance(4)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(role = Role.Button, onClick = copyDiagnostics)
                    .padding(vertical = 8.dp),
            style = MaterialTheme.typography.labelSmall,
            color = colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
            textAlign = TextAlign.Center,
        )
    }

    PopupVisibility(visible = showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text(stringResource(Res.string.account_logout_confirm)) },
            text = { Text(stringResource(Res.string.account_logout_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    },
                    shapes = ButtonDefaults.shapes(),
                ) {
                    Text(stringResource(Res.string.action_logout), color = colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }, shapes = ButtonDefaults.shapes()) {
                    Text(stringResource(Res.string.cancel))
                }
            },
        )
    }
}

@Composable
private fun AccountMenuScrim(
    visible: Boolean,
    onClick: () -> Unit,
) {
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(visible) { shown = visible }
    val alpha by animateFloatAsState(
        if (shown) 0.32f else 0f,
        MaterialTheme.motionScheme.fastEffectsSpec(),
        label = "accountMenuScrim",
    )
    val color = MaterialTheme.colorScheme.scrim
    PlatformPopup(popupPositionProvider = FullWindowPosition, properties = PopupProperties(focusable = false)) {
        Box(
            Modifier
                .fillMaxSize()
                .drawBehind { drawRect(color.copy(alpha = alpha)) }
                .focusProperties { canFocus = false }
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick),
        )
    }
}

private object FullWindowPosition : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ) = IntOffset.Zero
}

private class AccountMenuItem(
    val title: String,
    val icon: ImageVector,
    val onClick: () -> Unit,
)

/** Translucent fill that reads on light, dark and Sakura surfaces. */
@Composable
private fun accountCardColor(): Color =
    if (Settings.shared.sakuraThemeEnabled) {
        Color.White.copy(alpha = 0.78f)
    } else {
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)
    }

@Composable
private fun AccountMenuList(
    items: List<AccountMenuItem>,
    focusModifier: @Composable (Shape) -> Modifier,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(accountCardColor())) {
        items.forEachIndexed { index, item ->
            if (index > 0) {
                HorizontalDivider(
                    modifier = Modifier.padding(start = 46.dp),
                    thickness = 0.5.dp,
                    color = colorScheme.outlineVariant,
                )
            }
            val rowShape =
                RoundedCornerShape(
                    topStart = if (index == 0) 16.dp else 0.dp,
                    topEnd = if (index == 0) 16.dp else 0.dp,
                    bottomStart = if (index == items.lastIndex) 16.dp else 0.dp,
                    bottomEnd = if (index == items.lastIndex) 16.dp else 0.dp,
                )
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .then(focusModifier(rowShape))
                        .clip(rowShape)
                        .clickable(role = Role.Button, onClick = item.onClick)
                        .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(item.icon, contentDescription = null, tint = colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
                Text(item.title, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge, color = colorScheme.onSurface)
                Chevron(colorScheme.onSurfaceVariant.copy(alpha = 0.55f))
            }
        }
    }
}

@Composable
private fun Chevron(color: Color) {
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Canvas(Modifier.size(width = 7.dp, height = 12.dp)) {
        val start = if (rtl) size.width else 0f
        val tip = Offset(if (rtl) 0f else size.width, size.height / 2f)
        val stroke = 1.6.dp.toPx()
        drawLine(color, Offset(start, 0f), tip, stroke, StrokeCap.Round)
        drawLine(color, tip, Offset(start, size.height), stroke, StrokeCap.Round)
    }
}

@Composable
private fun AccountMenuHeader(
    isSignedIn: Boolean,
    accountName: String?,
    accountSubtitle: String?,
    accountImageUrl: String?,
    onClick: () -> Unit,
    onAvatarClick: () -> Unit,
    onTokenClick: () -> Unit,
    onLogout: () -> Unit,
    isLoggingOut: Boolean,
    initialFocusRequester: FocusRequester?,
    focusModifier: @Composable (Shape) -> Modifier,
    modifier: Modifier = Modifier,
    headerAvatar: (@Composable () -> Unit)? = null,
) {
    val colorScheme = MaterialTheme.colorScheme
    val rowShape = RoundedCornerShape(16.dp)
    val title =
        if (isSignedIn) {
            accountName?.takeIf { it.isNotBlank() } ?: stringResource(Res.string.account_user_icon)
        } else {
            stringResource(Res.string.account_sign_in)
        }
    val subtitle = accountSubtitle?.takeIf { isSignedIn && it.isNotBlank() }
    val avatarAction = stringResource(if (isSignedIn) Res.string.switch_youtube_channel else Res.string.account_sign_in)
    val avatarDescription = stringResource(Res.string.account_user_icon)
    val tokenLabel = if (isSignedIn) "Tokens" else stringResource(Res.string.account_login_with_token)

    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .then(focusModifier(rowShape))
                .clip(rowShape)
                .clickable(onClick = onClick)
                .padding(horizontal = 6.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        val hasCustomAvatar = headerAvatar != null
        Box(
            modifier =
                Modifier
                    .size(if (hasCustomAvatar) 72.dp else 52.dp)
                    .then(initialFocusRequester?.let { Modifier.focusRequester(it) } ?: Modifier)
                    .then(focusModifier(CircleShape))
                    .then(
                        if (hasCustomAvatar) {
                            Modifier
                        } else {
                            Modifier
                                .clip(CircleShape)
                                .background(colorScheme.onSurface.copy(alpha = 0.08f))
                        },
                    )
                    .clickable(role = Role.Button, onClickLabel = avatarAction, onClick = onAvatarClick)
                    .semantics { contentDescription = avatarDescription },
            contentAlignment = Alignment.Center,
        ) {
            if (headerAvatar != null) {
                headerAvatar()
            } else if (isSignedIn && !accountImageUrl.isNullOrBlank()) {
                AsyncImage(url = accountImageUrl, modifier = Modifier.fillMaxSize(), shape = CircleShape)
            } else {
                Icon(
                    MetrolistIcons.Outlined.AccountCircle,
                    contentDescription = null,
                    tint = colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(30.dp),
                )
            }
        }
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            subtitle?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            val chipShape = CircleShape
            Row(
                modifier =
                    Modifier
                        .padding(top = 6.dp)
                        .then(focusModifier(chipShape))
                        .clip(chipShape)
                        .background(accountCardColor())
                        .border(0.5.dp, colorScheme.outlineVariant, chipShape)
                        .clickable(role = Role.Button, onClick = onTokenClick)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Icon(
                    MetrolistIcons.Outlined.Token,
                    contentDescription = null,
                    tint = colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(13.dp),
                )
                Text(tokenLabel, style = MaterialTheme.typography.labelMedium, color = colorScheme.onSurfaceVariant)
            }
        }
        if (isSignedIn) {
            IconButton(
                onClick = onLogout,
                enabled = !isLoggingOut,
                modifier = Modifier.size(40.dp).then(focusModifier(CircleShape)).navigationPopupSource(),
                shapes = IconButtonDefaults.shapes(),
            ) {
                Icon(
                    MetrolistIcons.AutoMirrored.Outlined.Logout,
                    contentDescription = stringResource(Res.string.action_logout),
                    tint = colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}
