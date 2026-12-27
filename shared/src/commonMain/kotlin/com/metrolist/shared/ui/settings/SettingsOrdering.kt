package com.metrolist.shared.ui.settings

private val miscGroupIds = setOf("misc", "device")

internal fun List<SettingsGroupRegistration>.prioritized(page: SettingsPageId): List<SettingsGroupRegistration> {
    val groupOrder =
        when (page) {
            SettingsPageId.APPEARANCE -> {
                listOf(
                    "subpages",
                    "iosGlass",
                    "theme",
                    "themeColors",
                    "themeStyle",
                    "themeReset",
                    "playerAppearance",
                    "displayDensity",
                    "listAppearance",
                    "displayAdvanced",
                    "tabs",
                    "gestures",
                    "navigationAdvanced",
                    "desktopLayouts",
                    "desktopMiniplayer",
                    "libraryGrid",
                )
            }

            SettingsPageId.PLAYER -> {
                listOf("subpages", "audio", "sound", "video", "cast", "queue", "advanced", "device")
            }

            SettingsPageId.LYRICS -> {
                listOf("behavior", "subpages", "advanced", "display", "accessibility", "alignment")
            }

            SettingsPageId.CONTENT -> {
                listOf("youtubeAccount", "localization", "subpages", "filtering", "homeSections", "autoPlaylists", "artistSources")
            }

            SettingsPageId.PRIVACY -> {
                listOf("history", "blocklists", "diagnostics")
            }

            SettingsPageId.PLAYER_STYLE -> {
                listOf("layout", "background", "progress", "advanced")
            }

            SettingsPageId.PLAYER_ARTWORK -> {
                listOf("animatedCovers", "advanced")
            }

            else -> {
                emptyList()
            }
        }
    return sortedWith(
        compareBy(
            { it.id in miscGroupIds },
            { groupOrder.indexOf(it.id).takeIf { index -> index >= 0 } ?: Int.MAX_VALUE },
        ),
    ).map { group ->
        val itemOrder =
            when (page to group.id) {
                SettingsPageId.APPEARANCE to "theme", SettingsPageId.APPEARANCE_THEME to "theme" -> {
                    listOf(
                        "themePreview",
                        "themeMode",
                        "neutralTheme",
                        "matugen",
                        "materialYou",
                        "themeColor",
                        "dynamicTheme",
                        "paletteStyle",
                        "themeGlow",
                        "fonts",
                        "appIcon",
                        "resetAppearance",
                    )
                }

                SettingsPageId.APPEARANCE to "tabs", SettingsPageId.APPEARANCE_NAVIGATION to "tabs" -> {
                    listOf(
                        "defaultOpenTab",
                        "showHomeTab",
                        "showSearchTab",
                        "showLibraryTab",
                        "floatingNavigation",
                        "floatingTopBar",
                        "slimNavigation",
                        "forceBottomNavBar",
                        "voiceSearch",
                    )
                }

                SettingsPageId.APPEARANCE to "displayAdvanced", SettingsPageId.APPEARANCE_DISPLAY to "displayAdvanced" -> {
                    listOf("androidRefreshRate", "enableLandscapeScaling")
                }

                SettingsPageId.APPEARANCE to "navigationAdvanced",
                SettingsPageId.APPEARANCE_NAVIGATION to "navigationAdvanced",
                -> {
                    listOf("forceBottomNavBar", "swipeSensitivity")
                }

                SettingsPageId.PLAYER to "audio" -> {
                    listOf(
                        "audioQuality",
                        "seekDuration",
                        "playbackSpeed",
                        "sponsorBlockEnabled",
                        "skipSilence",
                        "skipSilenceInstant",
                        "autoSkipOnError",
                        "keepPausedOnSongChange",
                        "playbackPitch",
                        "varispeed",
                        "audioTrackPlaybackParams",
                    )
                }

                SettingsPageId.PLAYER to "advanced" -> {
                    listOf(
                        "sponsorBlockEnabled",
                        "keepPausedOnSongChange",
                        "autoSkipOnError",
                        "seekDuration",
                        "seekExtraSeconds",
                        "varispeed",
                        "audioTrackPlaybackParams",
                        "replaceSystemPreviousWithLike",
                        "pauseOnMute",
                    )
                }

                SettingsPageId.PLAYER to "queue", SettingsPageId.PLAYER_QUEUE to "queue" -> {
                    listOf(
                        "autoLoadMore",
                        "classicRecommendations",
                        "autoDownloadOnLike",
                        "autoDownloadSavedCollections",
                        "persistentQueue",
                        "resumeOnOpenMode",
                        "rememberShuffleRepeat",
                        "persistentShuffle",
                        "legacyShuffle",
                        "preventDuplicates",
                    )
                }

                SettingsPageId.CONTENT to "localization" -> {
                    listOf("appLanguage", "contentLanguage", "contentCountry")
                }

                SettingsPageId.CONTENT to "filtering", SettingsPageId.CONTENT_FILTERS to "filtering" -> {
                    listOf(
                        "hideExplicit",
                        "hideVideoSongs",
                        "hideNonMusicalVideos",
                        "hidePodcasts",
                        "hidePlaylistRecommendations",
                        "blockAiArtists",
                        "hideShortSongs",
                        "minimumDuration",
                        "explicitOnly",
                    )
                }

                SettingsPageId.LYRICS to "behavior" -> {
                    listOf("showLyricsOnPlayer", "activeLyricsAboveArtwork", "hideStatusBar")
                }

                SettingsPageId.LYRICS to "advanced" -> {
                    listOf("globalLyricsOffset", "sources")
                }

                SettingsPageId.LYRICS to "display", SettingsPageId.LYRICS_DISPLAY to "display" -> {
                    listOf(
                        "lyricsTextSize",
                        "lyricsColor",
                        "lyricsAnimation",
                        "lyricsAlwaysShowBackgroundLines",
                        "lyricsLineSpacing",
                        "subtitleTextSize",
                    )
                }

                SettingsPageId.LYRICS to "accessibility", SettingsPageId.LYRICS_DISPLAY to "accessibility" -> {
                    listOf("lyricsActiveByRealTiming", "lyricsProgressiveBlur", "lyricsPlusLighter")
                }

                SettingsPageId.PRIVACY to "history" -> {
                    listOf(
                        "pauseListenHistory",
                        "pauseSearchHistory",
                        "hideRecentSearches",
                        "clearSearchHistory",
                        "blockScreenshots",
                        "historyPlaylists",
                        "historyDuration",
                        "queueOfflineHistory",
                    )
                }

                SettingsPageId.FONTS to "fonts" -> {
                    listOf("importFont", "resetFont")
                }

                SettingsPageId.PLAYER_STYLE to "layout" -> {
                    listOf(
                        "playerType",
                        "playerActionsAtBottom",
                        "playerThumbnailStyle",
                        "monochromePlayerControls",
                        "immersivePlayer",
                        "musicVideoPlaybackEnabled",
                        "showPlayerVideoButton",
                        "musicVideoQuality",
                    )
                }

                SettingsPageId.PLAYER_STYLE to "advanced" -> {
                    listOf("roundedPlayButton")
                }

                SettingsPageId.PLAYER_ARTWORK to "advanced" -> {
                    listOf(
                        "canvasContentOrder",
                        "youtubeCanvasQuality",
                        "youtubeCanvasMode",
                        "appleMusicArtistImages",
                        "appleMusicArtistVideos",
                        "appleMusicArtistVideoResolution",
                    )
                }

                SettingsPageId.LYRICS_AI_TRANSLATION to "runtime" -> {
                    listOf(
                        "translationEnabled",
                        "targetLanguage",
                        "activationMode",
                        "translationMode",
                    )
                }

                else -> {
                    emptyList()
                }
            }
        group.copy(items = group.items.sortedBy { itemOrder.indexOf(it.id).takeIf { index -> index >= 0 } ?: Int.MAX_VALUE })
    }
}
