/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.shared.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.about
import com.metrolist.shared.generated.resources.about_ai_partner_role
import com.metrolist.shared.generated.resources.about_bias_1
import com.metrolist.shared.generated.resources.about_bias_2
import com.metrolist.shared.generated.resources.about_bias_3
import com.metrolist.shared.generated.resources.about_bias_4
import com.metrolist.shared.generated.resources.about_bias_5
import com.metrolist.shared.generated.resources.about_claude
import com.metrolist.shared.generated.resources.about_dony
import com.metrolist.shared.generated.resources.about_gemini
import com.metrolist.shared.generated.resources.about_mahira
import com.metrolist.shared.generated.resources.brand_discord
import com.metrolist.shared.generated.resources.brand_github
import com.metrolist.shared.generated.resources.brand_instagram
import com.metrolist.shared.generated.resources.brand_telegram
import com.metrolist.shared.generated.resources.credits_android_designer
import com.metrolist.shared.generated.resources.credits_android_developer
import com.metrolist.shared.generated.resources.credits_android_lead
import com.metrolist.shared.generated.resources.credits_collaborators_section
import com.metrolist.shared.generated.resources.credits_creator
import com.metrolist.shared.generated.resources.credits_creator_section
import com.metrolist.shared.generated.resources.credits_desktop_developer
import com.metrolist.shared.generated.resources.credits_desktop_lead
import com.metrolist.shared.generated.resources.credits_leads_section
import com.metrolist.shared.generated.resources.credits_license_desc
import com.metrolist.shared.generated.resources.credits_license_name
import com.metrolist.shared.generated.resources.credits_lyrics_ui_services
import com.metrolist.shared.generated.resources.credits_macos_developer
import com.metrolist.shared.generated.resources.credits_multiplatform_developer
import com.metrolist.shared.generated.resources.credits_wearos_designer
import com.metrolist.shared.generated.resources.credits_windows_developer
import com.metrolist.shared.generated.resources.discord_rpc_title
import com.metrolist.shared.generated.resources.open_github_profile
import com.metrolist.shared.generated.resources.open_website
import com.metrolist.shared.generated.resources.sponsor_developer
import com.metrolist.shared.ui.components.ModalBottomSheet
import com.metrolist.shared.ui.components.PlayerMenuAction
import com.metrolist.shared.ui.components.PlayerMenuPrimaryActions
import com.metrolist.shared.ui.components.images.AsyncImage
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.icons.MetrolistIconsBrand
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource as sharedStringResource

internal data class AboutPalette(
    val background: List<Color>,
    val textPrimary: Color,
    val textSecondary: Color,
    val card: Color,
    val cardBorder: Color,
    val divider: Color,
    val isDark: Boolean,
)

private val AboutDark =
    AboutPalette(
        background = listOf(Color(0xFF050505), Color(0xFF050505)),
        textPrimary = Color(0xFFF5F5F5),
        textSecondary = Color(0xFFA3A3A3),
        card = Color.White.copy(alpha = 0.07f),
        cardBorder = Color.White.copy(alpha = 0.10f),
        divider = Color.White.copy(alpha = 0.08f),
        isDark = true,
    )

private val AboutLight =
    AboutPalette(
        background = listOf(Color(0xFFF7F7F9), Color(0xFFF2F2F5)),
        textPrimary = Color(0xFF111111),
        textSecondary = Color(0xFF66666C),
        card = Color.White,
        cardBorder = Color.Black.copy(alpha = 0.06f),
        divider = Color.Black.copy(alpha = 0.08f),
        isDark = false,
    )

private val AboutSakura =
    AboutLight.copy(
        background = listOf(Color(0xFFFFDCE7), Color(0xFFFFF0F4), Color(0xFFFFF8FA)),
        textSecondary = Color(0xFF7A5C66),
        card = Color.White.copy(alpha = 0.72f),
        cardBorder = Color.White.copy(alpha = 0.90f),
        divider = Color(0xFF8E4957).copy(alpha = 0.12f),
    )

internal val aboutPalette: AboutPalette
    @Composable
    @ReadOnlyComposable
    get() {
        val scheme = MaterialTheme.colorScheme
        val primary = scheme.primary
        return when {
            scheme.surface.luminance() < 0.5f -> AboutDark
            // A pink primary (more red than blue, more blue than green) means Sakura.
            primary.red > primary.blue && primary.blue > primary.green + 0.02f -> AboutSakura
            else -> AboutLight
        }
    }

@Composable
internal fun Modifier.aboutGlassPanel(shape: Shape = RoundedCornerShape(22.dp)): Modifier {
    val palette = aboutPalette
    return clip(shape)
        .background(palette.card, shape)
        .border(1.dp, palette.cardBorder, shape)
}

@Composable
fun rememberAboutScreenText(): AboutScreenText =
    AboutScreenText(
        title = sharedStringResource(Res.string.about),
        creatorSection = sharedStringResource(Res.string.credits_creator_section),
        leadsSection = sharedStringResource(Res.string.credits_leads_section),
        collaborators = sharedStringResource(Res.string.credits_collaborators_section),
        creatorRole = sharedStringResource(Res.string.credits_creator),
        aiAssistantRole = sharedStringResource(Res.string.about_ai_partner_role),
        androidLeadRole = sharedStringResource(Res.string.credits_android_lead),
        desktopLeadRole = sharedStringResource(Res.string.credits_desktop_lead),
        discordRichPresenceRole = sharedStringResource(Res.string.discord_rpc_title),
        androidDevelopmentRole = sharedStringResource(Res.string.credits_android_developer),
        desktopDevelopmentRole = sharedStringResource(Res.string.credits_desktop_developer),
        multiplatformDevelopmentRole = sharedStringResource(Res.string.credits_multiplatform_developer),
        macosDevelopmentRole = sharedStringResource(Res.string.credits_macos_developer),
        windowsDevelopmentRole = sharedStringResource(Res.string.credits_windows_developer),
        lyricsUiServicesRole = sharedStringResource(Res.string.credits_lyrics_ui_services),
        androidDesignerRole = sharedStringResource(Res.string.credits_android_designer),
        wearOsDesignerRole = sharedStringResource(Res.string.credits_wearos_designer),
        discord = sharedStringResource(Res.string.brand_discord),
        telegram = sharedStringResource(Res.string.brand_telegram),
        github = sharedStringResource(Res.string.brand_github),
        license = sharedStringResource(Res.string.credits_license_name),
        licenseDescription = sharedStringResource(Res.string.credits_license_desc),
    )

enum class AboutContributorRole {
    CREATOR,
    ANDROID_LEAD,
    DESKTOP_LEAD,
    DISCORD_RICH_PRESENCE,
    ANDROID_DEVELOPMENT,
    DESKTOP_DEVELOPMENT,
    MULTIPLATFORM_DEVELOPMENT,
    MACOS_DEVELOPMENT,
    WINDOWS_DEVELOPMENT,
    LYRICS_UI_SERVICES,
    ANDROID_DESIGNER,
    WEAROS_DESIGNER,
    IDEA_CONCEPT,
    AI_ASSISTANT,
}

enum class AboutAvatarShape {
    COOKIE_4_SIDED,
    COOKIE_6_SIDED,
    COOKIE_9_SIDED,
    BURST,
    PUFFY_DIAMOND,
    SUNNY,
    GEM,
}

data class AboutContributor(
    val name: String,
    val role: AboutContributorRole,
    val githubHandle: String? = null,
    val websiteUrl: String? = null,
    val sponsorUrl: String? = null,
    val avatarShape: AboutAvatarShape,
    val customAvatarUrl: String? = null,
    val favoriteSongVideoId: String? = null,
    val avatarRes: DrawableResource? = null,
    val showInitials: Boolean = false,
    val subtitle: String? = null,
    val description: String? = null,
) {
    val avatarUrl: String =
        if (showInitials) "" else customAvatarUrl
            ?: githubHandle?.let { "https://github.com/$it.png" }
            ?: if (avatarRes != null) "" else error("Contributor $name needs a GitHub handle, customAvatarUrl or avatarRes")
    val githubUrl: String? = githubHandle?.let { "https://github.com/$it" }
}

object AboutContributors {
    val lead: AboutContributor =
        AboutContributor(
            name = "Dony",
            role = AboutContributorRole.CREATOR,
            githubHandle = DONNIFY_GITHUB_HANDLE,
            avatarShape = AboutAvatarShape.COOKIE_9_SIDED,
            showInitials = true,
        )

    val mahira: AboutContributor =
        AboutContributor(
            name = "Mahira",
            role = AboutContributorRole.IDEA_CONCEPT,
            avatarShape = AboutAvatarShape.COOKIE_6_SIDED,
            showInitials = true,
        )

    val claude: AboutContributor =
        AboutContributor(
            name = "Claude",
            role = AboutContributorRole.AI_ASSISTANT,
            avatarShape = AboutAvatarShape.SUNNY,
            avatarRes = Res.drawable.about_claude,
            subtitle = "Desain UI, Animasi & Polish",
            description =
                "Merancang tampilan antarmuka bergaya iOS, Liquid Glass, animasi transisi (seperti Genie Effect), " +
                    "serta perapian komponen visual di Donnify.",
        )

    val gemini: AboutContributor =
        AboutContributor(
            name = "Gemini",
            role = AboutContributorRole.AI_ASSISTANT,
            avatarShape = AboutAvatarShape.GEM,
            avatarRes = Res.drawable.about_gemini,
            subtitle = "Arah Konsep, Review & Debug",
            description =
                "Membantu menentukan arah desain dan UX, mengevaluasi hasil tampilan, melacak penyebab " +
                    "bug/force close, serta memandu perbaikan build CI.",
        )

    val deepseek: AboutContributor =
        AboutContributor(
            name = "DeepSeek",
            role = AboutContributorRole.AI_ASSISTANT,
            avatarShape = AboutAvatarShape.GEM,
            showInitials = true,
            subtitle = "Coding & Refactor via OpenCode",
            description =
                "Membantu eksekusi kode harian, refactor cepat, perbaikan string terjemahan (i18n), " +
                    "dan penyesuaian logika lewat alur kerja OpenCode di Termux.",
        )

    val leads: List<AboutContributor> =
        listOf(
            AboutContributor(
                name = "Nyx",
                role = AboutContributorRole.ANDROID_LEAD,
                githubHandle = "nyxiereal",
                websiteUrl = "https://nyx.meowery.eu",
                sponsorUrl = "https://github.com/sponsors/nyxiereal",
                avatarShape = AboutAvatarShape.COOKIE_9_SIDED,
            ),
            AboutContributor(
                name = "Lamp",
                role = AboutContributorRole.DESKTOP_LEAD,
                githubHandle = "l6t9",
                websiteUrl = "https://lampu.dev",
                sponsorUrl = "https://github.com/sponsors/l6t9",
                avatarShape = AboutAvatarShape.COOKIE_9_SIDED,
            ),
            AboutContributor(
                name = "Adriel O'Connel",
                role = AboutContributorRole.MULTIPLATFORM_DEVELOPMENT,
                githubHandle = "adrielGGmotion",
                sponsorUrl = "https://github.com/sponsors/adrielGGmotion",
                avatarShape = AboutAvatarShape.COOKIE_4_SIDED,
                favoriteSongVideoId = "m2zUrruKjDQ",
            ),
        )

    val collaborators: List<AboutContributor> =
        listOf(
            AboutContributor(
                name = "Show",
                role = AboutContributorRole.ANDROID_DESIGNER,
                githubHandle = "showtc",
                avatarShape = AboutAvatarShape.COOKIE_6_SIDED,
            ),
            AboutContributor(
                name = "Ibra Al Tabian",
                role = AboutContributorRole.LYRICS_UI_SERVICES,
                githubHandle = "ibratabian17",
                sponsorUrl = "https://ko-fi.com/ibratabian17",
                avatarShape = AboutAvatarShape.SUNNY,
            ),
            AboutContributor(
                name = "Ismail Tiryaki",
                role = AboutContributorRole.MULTIPLATFORM_DEVELOPMENT,
                githubHandle = "isotjs",
                websiteUrl = "https://ismailtiryaki.dev",
                avatarShape = AboutAvatarShape.GEM,
                favoriteSongVideoId = "NdAYM9Voudg",
            ),
            AboutContributor(
                name = "Alessio Attilio",
                role = AboutContributorRole.MULTIPLATFORM_DEVELOPMENT,
                githubHandle = "kairosci",
                websiteUrl = "https://kairosci.vercel.app",
                sponsorUrl = "https://github.com/sponsors/kairosci",
                avatarShape = AboutAvatarShape.COOKIE_6_SIDED,
            ),
            AboutContributor(
                name = "Applxcake",
                role = AboutContributorRole.MACOS_DEVELOPMENT,
                githubHandle = "applxcake",
                sponsorUrl = "https://github.com/sponsors/applxcake",
                avatarShape = AboutAvatarShape.PUFFY_DIAMOND,
            ),
            AboutContributor(
                name = "AlexxBytes",
                role = AboutContributorRole.DESKTOP_DEVELOPMENT,
                githubHandle = "alexxbytes",
                sponsorUrl = "https://github.com/sponsors/alexxbytes",
                avatarShape = AboutAvatarShape.COOKIE_4_SIDED,
            ),
            AboutContributor(
                name = "Tryfle",
                role = AboutContributorRole.MACOS_DEVELOPMENT,
                githubHandle = "Tryflle",
                avatarShape = AboutAvatarShape.BURST,
            ),
        ).sortedBy { it.name.lowercase() }

    val all: List<AboutContributor> = listOf(lead) + leads + collaborators
}

const val DONNIFY_GITHUB_HANDLE = "donnn67"
const val DONNIFY_GITHUB_URL = "https://github.com/donnn67"
const val DONNIFY_INSTAGRAM_URL = "https://instagram.com/donyzuikejeh"
const val DONNIFY_DISCORD_USERNAME = "dontdonkenow"

// Isi dengan Discord User ID kamu (angka) supaya tombol Discord langsung buka profil.
// Kalau kosong, tombol Discord menyalin username ke clipboard.
const val DONNIFY_DISCORD_USER_ID = "804693731403497492"

enum class AboutCommunityLinkKind {
    DISCORD,
    TELEGRAM,
    REPOSITORY,
    LICENSE,
}

data class AboutCommunityLink(
    val kind: AboutCommunityLinkKind,
    val url: String,
)

val aboutCommunityLinks: List<AboutCommunityLink> =
    listOf(
        AboutCommunityLink(AboutCommunityLinkKind.DISCORD, "https://discord.com/invite/zrdbeRG2Mt"),
        AboutCommunityLink(AboutCommunityLinkKind.TELEGRAM, "https://t.me/metrolistapp"),
        AboutCommunityLink(AboutCommunityLinkKind.REPOSITORY, "https://github.com/MetrolistGroup/Metrolist"),
    )

val aboutLicenseLink: AboutCommunityLink =
    AboutCommunityLink(AboutCommunityLinkKind.LICENSE, "https://github.com/MetrolistGroup/Metrolist/blob/main/LICENSE")

data class AboutScreenText(
    val title: String,
    val creatorSection: String,
    val leadsSection: String,
    val collaborators: String,
    val creatorRole: String,
    val aiAssistantRole: String,
    val androidLeadRole: String,
    val desktopLeadRole: String,
    val discordRichPresenceRole: String,
    val androidDevelopmentRole: String,
    val desktopDevelopmentRole: String,
    val multiplatformDevelopmentRole: String,
    val macosDevelopmentRole: String,
    val windowsDevelopmentRole: String,
    val lyricsUiServicesRole: String,
    val androidDesignerRole: String,
    val wearOsDesignerRole: String,
    val discord: String,
    val telegram: String,
    val github: String,
    val license: String,
    val licenseDescription: String,
) {
    fun roleLabel(role: AboutContributorRole): String =
        when (role) {
            AboutContributorRole.CREATOR -> creatorRole
            AboutContributorRole.ANDROID_LEAD -> androidLeadRole
            AboutContributorRole.DESKTOP_LEAD -> desktopLeadRole
            AboutContributorRole.DISCORD_RICH_PRESENCE -> discordRichPresenceRole
            AboutContributorRole.ANDROID_DEVELOPMENT -> androidDevelopmentRole
            AboutContributorRole.DESKTOP_DEVELOPMENT -> desktopDevelopmentRole
            AboutContributorRole.MULTIPLATFORM_DEVELOPMENT -> multiplatformDevelopmentRole
            AboutContributorRole.MACOS_DEVELOPMENT -> macosDevelopmentRole
            AboutContributorRole.WINDOWS_DEVELOPMENT -> windowsDevelopmentRole
            AboutContributorRole.LYRICS_UI_SERVICES -> lyricsUiServicesRole
            AboutContributorRole.ANDROID_DESIGNER -> androidDesignerRole
            AboutContributorRole.WEAROS_DESIGNER -> wearOsDesignerRole
            AboutContributorRole.IDEA_CONCEPT -> "Ide & Konsep"
            AboutContributorRole.AI_ASSISTANT -> aiAssistantRole
        }

    fun communityLabel(kind: AboutCommunityLinkKind): String =
        when (kind) {
            AboutCommunityLinkKind.DISCORD -> discord
            AboutCommunityLinkKind.TELEGRAM -> telegram
            AboutCommunityLinkKind.REPOSITORY -> github
            AboutCommunityLinkKind.LICENSE -> license
        }
}

@Composable
internal fun CommunitySection(
    text: AboutScreenText,
    onOpenLink: (AboutCommunityLink) -> Unit,
) {
    PlayerMenuPrimaryActions(
        actions =
            aboutCommunityLinks.map { link ->
                PlayerMenuAction(
                    icon =
                        when (link.kind) {
                            AboutCommunityLinkKind.DISCORD -> MetrolistIconsBrand.Discord
                            AboutCommunityLinkKind.TELEGRAM -> MetrolistIconsBrand.Telegram
                            AboutCommunityLinkKind.REPOSITORY -> MetrolistIconsBrand.Github
                            AboutCommunityLinkKind.LICENSE -> MetrolistIcons.Outlined.Info
                        },
                    title = text.communityLabel(link.kind),
                    onClick = { onOpenLink(link) },
                )
            },
    )
}

private val AboutInk = Color(0xFF111111)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthorInfoSheet(
    contributor: AboutContributor,
    colorScheme: ColorScheme,
    onDismiss: () -> Unit,
    onOpenUrl: (String) -> Unit,
    onProfileClick: (() -> Unit)? = null,
) {
    val roleLabel =
        when (contributor.role) {
            AboutContributorRole.CREATOR -> sharedStringResource(Res.string.credits_creator)
            AboutContributorRole.ANDROID_LEAD -> sharedStringResource(Res.string.credits_android_lead)
            AboutContributorRole.DESKTOP_LEAD -> sharedStringResource(Res.string.credits_desktop_lead)
            AboutContributorRole.DISCORD_RICH_PRESENCE -> sharedStringResource(Res.string.discord_rpc_title)
            AboutContributorRole.ANDROID_DEVELOPMENT -> sharedStringResource(Res.string.credits_android_developer)
            AboutContributorRole.DESKTOP_DEVELOPMENT -> sharedStringResource(Res.string.credits_desktop_developer)
            AboutContributorRole.MULTIPLATFORM_DEVELOPMENT -> sharedStringResource(Res.string.credits_multiplatform_developer)
            AboutContributorRole.MACOS_DEVELOPMENT -> sharedStringResource(Res.string.credits_macos_developer)
            AboutContributorRole.WINDOWS_DEVELOPMENT -> sharedStringResource(Res.string.credits_windows_developer)
            AboutContributorRole.LYRICS_UI_SERVICES -> sharedStringResource(Res.string.credits_lyrics_ui_services)
            AboutContributorRole.ANDROID_DESIGNER -> sharedStringResource(Res.string.credits_android_designer)
            AboutContributorRole.WEAROS_DESIGNER -> sharedStringResource(Res.string.credits_wearos_designer)
            AboutContributorRole.IDEA_CONCEPT -> "Ide & Konsep"
            AboutContributorRole.AI_ASSISTANT -> sharedStringResource(Res.string.about_ai_partner_role)
        }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colorScheme.surfaceContainerLow,
        dragHandle = { BottomSheetDefaults.DragHandle() },
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(containerColor = colorScheme.surfaceContainerLow),
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .clickable(enabled = onProfileClick != null) { onProfileClick?.invoke() },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    val avatarShape = CircleShape
                    val sheetIsDark = colorScheme.surfaceContainerLow.luminance() < 0.5f
                    if (contributor.showInitials) {
                        AboutInitials(contributor.name, Modifier.size(72.dp).clip(avatarShape), colorScheme)
                    } else if (contributor.avatarRes != null) {
                        Image(
                            painter = painterResource(contributor.avatarRes),
                            contentDescription = contributor.name,
                            contentScale = ContentScale.Fit,
                            colorFilter = ColorFilter.tint(if (sheetIsDark) AboutInk else Color.White),
                            modifier =
                                Modifier
                                    .size(72.dp)
                                    .background(if (sheetIsDark) Color.White else AboutInk, avatarShape)
                                    .padding(16.dp),
                        )
                    } else {
                        AsyncImage(
                            url = contributor.avatarUrl,
                            modifier = Modifier.size(72.dp).clip(avatarShape),
                            contentDescription = contributor.name,
                            shape = avatarShape,
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = contributor.name,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = contributor.subtitle ?: roleLabel,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colorScheme.onSurfaceVariant,
                        )
                    }
                }

                contributor.description?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colorScheme.onSurfaceVariant,
                    )
                }

                contributor.websiteUrl?.let { url ->
                    Surface(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .clickable { onOpenUrl(url) },
                        shape = MaterialTheme.shapes.medium,
                        color = colorScheme.tertiaryContainer,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = MetrolistIcons.Outlined.Language,
                                contentDescription = null,
                                tint = colorScheme.onTertiaryContainer,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = sharedStringResource(Res.string.open_website),
                                color = colorScheme.onTertiaryContainer,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                }

                contributor.githubUrl?.let { url ->
                    Surface(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .clickable { onOpenUrl(url) },
                        shape = MaterialTheme.shapes.medium,
                        color = colorScheme.primaryContainer,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = MetrolistIconsBrand.Github,
                                contentDescription = null,
                                tint = colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = sharedStringResource(Res.string.open_github_profile),
                                color = colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                }

                contributor.sponsorUrl?.let { url ->
                    Surface(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .clickable { onOpenUrl(url) },
                        shape = MaterialTheme.shapes.medium,
                        color = colorScheme.secondaryContainer,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            if (url.contains("buymeacoffee.com", ignoreCase = true)) {
                                Icon(
                                    imageVector = MetrolistIconsBrand.BuyMeACoffee,
                                    contentDescription = null,
                                    tint = colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                            Text(
                                text = sharedStringResource(Res.string.sponsor_developer),
                                color = colorScheme.onSecondaryContainer,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun DonnifyCommunitySection(
    onDiscord: () -> Unit,
    onInstagram: () -> Unit,
    onGithub: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(76.dp)
                .aboutGlassPanel(RoundedCornerShape(22.dp)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CommunityAction(
            icon = MetrolistIconsBrand.Discord,
            label = sharedStringResource(Res.string.brand_discord),
            onClick = onDiscord,
        )
        CommunityDivider()
        CommunityAction(
            icon = MetrolistIconsBrand.Instagram,
            label = sharedStringResource(Res.string.brand_instagram),
            onClick = onInstagram,
        )
        CommunityDivider()
        CommunityAction(
            icon = MetrolistIconsBrand.Github,
            label = sharedStringResource(Res.string.brand_github),
            onClick = onGithub,
        )
    }
}

@Composable
private fun RowScope.CommunityAction(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    Column(
        modifier =
            Modifier
                .weight(1f)
                .fillMaxHeight()
                .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = aboutPalette.textPrimary,
            modifier = Modifier.size(24.dp),
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            color = aboutPalette.textPrimary,
            fontSize = 12.sp,
            lineHeight = 14.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun CommunityDivider() {
    Box(
        Modifier
            .width(1.dp)
            .height(36.dp)
            .background(aboutPalette.divider),
    )
}

private data class AboutBias(
    val name: String,
    val photo: DrawableResource,
)

private val aboutBiases: List<AboutBias> =
    listOf(
        AboutBias("Carmen", Res.drawable.about_bias_1),
        AboutBias("Jiwoo", Res.drawable.about_bias_2),
        AboutBias("Ian", Res.drawable.about_bias_3),
        AboutBias("Stella", Res.drawable.about_bias_4),
        AboutBias("Yeon", Res.drawable.about_bias_5),
    )

@Composable
internal fun BiasSection() {
    Column(Modifier.fillMaxWidth()) {
        Text(
            text = "Top 5 Bias King Maha Raja Dony",
            style = MaterialTheme.typography.labelMedium,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = aboutPalette.textSecondary,
            modifier = Modifier.padding(bottom = 10.dp),
        )
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .aboutGlassPanel(RoundedCornerShape(22.dp)),
        ) {
            aboutBiases.forEachIndexed { index, bias ->
                if (index > 0) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp)
                            .height(1.dp)
                            .background(aboutPalette.divider),
                    )
                }
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(58.dp)
                            .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "#${index + 1}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = aboutPalette.textSecondary,
                        modifier = Modifier.width(28.dp),
                    )
                    Image(
                        painter = painterResource(bias.photo),
                        contentDescription = bias.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(36.dp).clip(CircleShape),
                    )
                    Text(
                        text = bias.name,
                        style = MaterialTheme.typography.bodyLarge,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = aboutPalette.textPrimary,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
internal fun AboutInitials(
    name: String,
    modifier: Modifier,
    colorScheme: ColorScheme,
) {
    val isDark = colorScheme.surfaceContainerLow.luminance() < 0.5f
    androidx.compose.foundation.layout.Box(
        modifier = modifier.background(if (isDark) Color.White else AboutInk),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = name.take(1).uppercase(),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = if (isDark) AboutInk else Color.White,
        )
    }
}
