package com.nuvio.app.design

import com.nuvio.app.core.ui.nuvioBackground
import android.app.Application
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.os.Looper
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import com.nuvio.app.core.ui.FloatingNavigationBar
import com.nuvio.app.core.ui.FloatingNavigationItem
import com.nuvio.app.core.ui.NuvioPosterCard
import com.nuvio.app.core.ui.NuvioShelfSection
import com.nuvio.app.core.ui.NuvioTheme
import com.nuvio.app.features.home.MetaPreview
import com.nuvio.app.features.details.MetaDetails
import com.nuvio.app.features.details.components.DetailActions
import com.nuvio.app.features.details.components.DetailHero
import com.nuvio.app.features.player.PlayerControlsShell
import com.nuvio.app.features.player.PlayerLayoutMetrics
import com.nuvio.app.features.player.PlayerPlaybackSnapshot
import com.nuvio.app.features.player.PlayerResizeMode
import com.nuvio.app.features.home.components.HomeHeroSection
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import kotlin.random.Random

/**
 * Renders real Nuvio+ screens with generated artwork so the redesign can be inspected without a device.
 * Output: composeApp/build/design-shots/<name>.png. Not an assertion test.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], application = Application::class, qualifiers = "w411dp-h891dp-xhdpi")
class DesignShotsTest {
    @get:Rule val compose = createComposeRule()

    private val outDir = File(System.getProperty("user.dir"), "build/design-shots").apply { mkdirs() }

    // Render either visual style: NUVIO_SHOT_STYLE=ascii writes *-ascii.png beside the cinematic shots.
    private val style = com.nuvio.app.core.ui.NuvioVisualStyle.fromKey(System.getenv("NUVIO_SHOT_STYLE"))
    private val suffix = if (style == com.nuvio.app.core.ui.NuvioVisualStyle.ASCII) "-ascii" else ""

    @Test fun home() {
        val items = (0 until 5).map { sampleMeta(it) }
        shot("home") {
            Box(Modifier.fillMaxSize().nuvioBackground(com.nuvio.app.core.ui.NuvioAtmosphere.Home)) {
                HomeHeroSection(items = items, viewportHeight = 891.dp, onItemClick = {})
                Dock(Modifier.align(Alignment.BottomCenter))
            }
        }
    }

    @Test fun details() {
        val meta = MetaDetails(
            id = "tt1",
            type = "movie",
            name = "Salt & Ember",
            background = art("backdrop1", 1280, 720, 8),
            description = "Two estranged sisters return to the salt flats where their father vanished.",
            releaseInfo = "2021",
            genres = listOf("Drama", "Mystery", "Thriller"),
        )
        shot("details") {
            Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                DetailHero(meta = meta)
                Box(Modifier.padding(horizontal = 22.dp, vertical = 14.dp)) {
                    DetailActions(
                        playLabel = "Play",
                        playEnabled = true,
                        isSaved = true,
                        isWatched = false,
                        isTablet = false,
                        shuffleEnabled = false,
                        onPlayClick = {},
                        onPlayLongClick = null,
                        onShuffleClick = null,
                        onWatchedClick = {},
                        onSaveClick = {},
                        onSaveLongClick = null,
                    )
                }
            }
        }
    }

    @Config(qualifiers = "w891dp-h411dp-xhdpi")
    @Test fun player() {
        val frame = art("frame", 1600, 900, 5)
        shot("player") {
            Box(Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Color.Black)) {
                coil3.compose.AsyncImage(
                    model = frame,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                )
                PlayerControlsShell(
                    title = "Northern Lights",
                    streamTitle = "1080p WEB-DL",
                    providerName = "Addon",
                    seasonNumber = 1,
                    episodeNumber = 4,
                    episodeTitle = "The Long Polar Night",
                    playbackSnapshot = PlayerPlaybackSnapshot(
                        isLoading = false,
                        isPlaying = false,
                        durationMs = 52 * 60_000L,
                        positionMs = 19 * 60_000L,
                        bufferedPositionMs = 27 * 60_000L,
                    ),
                    displayedPositionMs = 19 * 60_000L,
                    metrics = PlayerLayoutMetrics.fromWidth(891.dp),
                    resizeMode = PlayerResizeMode.entries.first(),
                    isLocked = false,
                    releaseInfo = "2024",
                    onNextEpisodeClick = {},
                    onLockToggle = {},
                    onBack = {},
                    onPartyClick = {},
                    onTogglePlayback = {},
                    onSeekBack = {},
                    onSeekForward = {},
                    onResizeModeClick = {},
                    onSpeedClick = {},
                    onSubtitleClick = {},
                    onAudioClick = {},
                    onSourcesClick = {},
                    onEpisodesClick = {},
                    onScrubChange = {},
                    onScrubFinished = {},
                    horizontalSafePadding = 0.dp,
                )
            }
        }
    }

    @Test fun brandAndSettings() {
        shot("settings") {
            Column(
                Modifier.fillMaxSize().nuvioBackground(com.nuvio.app.core.ui.NuvioAtmosphere.Settings).padding(20.dp),
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(22.dp),
            ) {
                com.nuvio.app.features.settings.AppBrandWordmark(Modifier.height(44.dp))
                com.nuvio.app.core.ui.NuvioScreenHeader(title = "Settings", includeStatusBarPadding = false)
                com.nuvio.app.core.ui.NuvioInputField(
                    value = "",
                    onValueChange = {},
                    placeholder = "Search movies, series, people",
                    leadingContent = { androidx.compose.material3.Icon(Icons.Rounded.Search, null) },
                )
                com.nuvio.app.features.settings.SettingsSection(title = "Playback", isTablet = false) {
                    com.nuvio.app.features.settings.SettingsGroup(isTablet = false) {
                        com.nuvio.app.features.settings.SettingsNavigationRow(
                            title = "Player",
                            description = "Engine, subtitles and audio defaults",
                            icon = Icons.Rounded.VideoLibrary,
                            isTablet = false,
                            onClick = {},
                        )
                        com.nuvio.app.features.settings.SettingsGroupDivider(isTablet = false)
                        com.nuvio.app.features.settings.SettingsSwitchRow(
                            title = "Autoplay next episode",
                            description = "Start the next episode when credits roll",
                            checked = true,
                            isTablet = false,
                            onCheckedChange = {},
                        )
                    }
                }
                com.nuvio.app.core.ui.NuvioPrimaryButton(text = "Continue")
            }
        }
    }

    @Test fun intro() {
        com.nuvio.app.NuvioIntroSession.started = false
        compose.mainClock.autoAdvance = false
        compose.setContent {
            NuvioTheme(visualStyle = style) {
                Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                    androidx.compose.material3.Text("Home", Modifier.padding(40.dp), color = MaterialTheme.colorScheme.onBackground)
                    com.nuvio.app.NuvioIntroHost()
                }
            }
        }
        // Let fonts settle before sampling the sequence.
        repeat(20) {
            Thread.sleep(50)
            shadowOf(Looper.getMainLooper()).idle()
            compose.mainClock.advanceTimeByFrame()
        }
        val frames = mutableListOf<Bitmap>()
        var elapsed = 0L
        for (at in listOf(300L, 800L, 1250L, 1900L, 2300L, 2550L)) {
            compose.mainClock.advanceTimeBy(at - elapsed)
            elapsed = at
            shadowOf(Looper.getMainLooper()).idle()
            frames += compose.onRoot().captureToImage().asAndroidBitmap()
        }
        val w = frames[0].width / 3
        val h = frames[0].height / 3
        val sheet = Bitmap.createBitmap(w * 3, h * 2, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(sheet)
        frames.forEachIndexed { i, frame ->
            canvas.drawBitmap(Bitmap.createScaledBitmap(frame, w, h, true), (i % 3 * w).toFloat(), (i / 3 * h).toFloat(), null)
        }
        File(outDir, "intro$suffix.png").outputStream().use { sheet.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test fun browse() {
        val items = (0 until 5).map { sampleMeta(it) }
        shot("browse") {
            Column(
                Modifier.fillMaxSize().nuvioBackground(com.nuvio.app.core.ui.NuvioAtmosphere.Home).padding(top = 48.dp),
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(28.dp),
            ) {
                NuvioShelfSection(
                    title = "Tonight's premieres",
                    entries = items,
                    rowContentPadding = PaddingValues(horizontal = 20.dp),
                    headerHorizontalPadding = 20.dp,
                    itemSpacing = 14.dp,
                    onViewAllClick = {},
                    snapToItems = true,
                ) { meta ->
                    com.nuvio.app.features.home.components.HomeFeatureCard(
                        item = meta,
                        width = 337.dp,
                        isWatched = false,
                        onClick = {},
                        onLongClick = null,
                    )
                }
                NuvioShelfSection(
                    title = "Trending this week",
                    entries = items.reversed(),
                    rowContentPadding = PaddingValues(horizontal = 20.dp),
                    headerHorizontalPadding = 20.dp,
                    onViewAllClick = {},
                ) { meta ->
                    NuvioPosterCard(title = meta.name, imageUrl = meta.poster, detailLine = meta.releaseInfo, onClick = {})
                }
            }
            Box(Modifier.fillMaxSize()) { Dock(Modifier.align(Alignment.BottomCenter)) }
        }
    }

    @Config(qualifiers = "w891dp-h411dp-xhdpi")
    @Test fun subtitles() {
        val frame = art("frame", 1600, 900, 5)
        shot("menu-subtitles") {
            Box(Modifier.fillMaxSize()) {
                coil3.compose.AsyncImage(
                    model = frame,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                )
                com.nuvio.app.features.player.SubtitleModal(
                    visible = true,
                    subtitleTracks = listOf(
                        com.nuvio.app.features.player.SubtitleTrack(0, "s0", "English", "en"),
                        com.nuvio.app.features.player.SubtitleTrack(1, "s1", "English SDH", "en"),
                        com.nuvio.app.features.player.SubtitleTrack(2, "s2", "Français", "fr"),
                        com.nuvio.app.features.player.SubtitleTrack(3, "s3", "Deutsch", "de"),
                    ),
                    selectedSubtitleIndex = 0,
                    addonSubtitles = emptyList(),
                    selectedAddonSubtitleId = null,
                    isLoadingAddonSubtitles = false,
                    preferredSubtitleLanguage = "en",
                    secondaryPreferredSubtitleLanguage = null,
                    subtitleStyle = com.nuvio.app.features.player.SubtitleStyleState(),
                    subtitleDelayMs = 0,
                    selectedAddonSubtitle = null,
                    subtitleAutoSyncState = com.nuvio.app.features.player.SubtitleAutoSyncUiState(),
                    onBuiltInTrackSelected = {},
                    onAddonSubtitleSelected = {},
                    onFetchAddonSubtitles = {},
                    onStyleChanged = {},
                    onSubtitleDelayChanged = {},
                    onSubtitleDelayReset = {},
                    onAutoSyncCapture = {},
                    onAutoSyncCueSelected = {},
                    onAutoSyncReload = {},
                    onDismiss = {},
                )
            }
        }
    }

    @Config(qualifiers = "w891dp-h411dp-xhdpi")
    @Test fun audio() {
        val frame = art("frame", 1600, 900, 5)
        shot("menu-audio") {
            Box(Modifier.fillMaxSize()) {
                coil3.compose.AsyncImage(
                    model = frame,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                )
                com.nuvio.app.features.player.AudioTrackModal(
                    visible = true,
                    audioTracks = listOf(
                        com.nuvio.app.features.player.AudioTrack(0, "a0", "English 5.1", "en"),
                        com.nuvio.app.features.player.AudioTrack(1, "a1", "English Stereo", "en"),
                        com.nuvio.app.features.player.AudioTrack(2, "a2", "Español", "es"),
                    ),
                    selectedIndex = 0,
                    onTrackSelected = {},
                    onDismiss = {},
                    showAudioDelay = true,
                    audioDelayMs = 120,
                )
            }
        }
    }

    @Test fun appearance() {
        com.nuvio.app.features.settings.ThemeSettingsStorage.initialize(
            androidx.test.core.app.ApplicationProvider.getApplicationContext(),
        )
        com.nuvio.app.features.settings.ThemeSettingsRepository.setVisualStyle(style)
        shot("appearance") {
            Column(
                Modifier.fillMaxSize().nuvioBackground(com.nuvio.app.core.ui.NuvioAtmosphere.Settings).padding(20.dp),
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(22.dp),
            ) {
                com.nuvio.app.core.ui.NuvioScreenHeader(title = "Appearance", includeStatusBarPadding = false)
                com.nuvio.app.features.settings.SettingsSection(title = "DISPLAY", isTablet = false) {
                    com.nuvio.app.features.settings.SettingsGroup(isTablet = false) {
                        com.nuvio.app.features.settings.SettingsSwitchRow(
                            title = "AMOLED black",
                            description = "Pure black backgrounds",
                            checked = false,
                            isTablet = false,
                            onCheckedChange = {},
                        )
                    }
                }
                com.nuvio.app.features.settings.SettingsSection(title = "NUVIO+", isTablet = false) {
                    com.nuvio.app.features.settings.NuvioPlusStyleCard(isTablet = false)
                }
            }
        }
    }

    @Test fun profiles() {
        val field = com.nuvio.app.features.profiles.ProfileRepository::class.java.getDeclaredField("_state")
        field.isAccessible = true
        @Suppress("UNCHECKED_CAST")
        val state = field.get(com.nuvio.app.features.profiles.ProfileRepository)
            as kotlinx.coroutines.flow.MutableStateFlow<com.nuvio.app.features.profiles.ProfileState>
        val profiles = listOf("Alex", "Sam", "Jordan", "Kids").mapIndexed { index, name ->
            com.nuvio.app.features.profiles.NuvioProfile(
                profileIndex = index + 1,
                name = name,
                avatarColorHex = listOf("#7F93AE", "#C9A27E", "#8FB5A5", "#B48EAD")[index],
                pinEnabled = index == 1,
            )
        }
        state.value = com.nuvio.app.features.profiles.ProfileState(profiles = profiles, activeProfile = profiles[0], isLoaded = true)
        shot("profiles") {
            com.nuvio.app.features.profiles.ProfileSelectionScreen(
                onProfileSelected = {},
                onEditProfile = {},
                onAddProfile = {},
                activeProfileIndex = 1,
            )
        }
    }

    @Composable
    private fun Dock(modifier: Modifier) {
        FloatingNavigationBar(
            items = listOf(
                FloatingNavigationItem("Home", true, {}, icon = Icons.Rounded.Home),
                FloatingNavigationItem("Search", false, {}, icon = Icons.Rounded.Search),
                FloatingNavigationItem("Library", false, {}, icon = Icons.Rounded.VideoLibrary),
                FloatingNavigationItem("Settings", false, {}, icon = Icons.Rounded.Settings),
            ),
            modifier = modifier,
        )
    }

    private fun shot(name: String, content: @Composable () -> Unit) {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            NuvioTheme(visualStyle = style) {
                // Same dock inset the tabs host provides in the app, so bottom chrome lays out truthfully.
                androidx.compose.runtime.CompositionLocalProvider(
                    com.nuvio.app.core.ui.LocalNuvioBottomNavigationOverlayPadding provides 72.dp,
                ) { content() }
            }
        }
        // Let Coil decode the generated artwork and entrance animations settle.
        repeat(30) {
            Thread.sleep(60)
            shadowOf(Looper.getMainLooper()).idle()
            compose.mainClock.advanceTimeBy(100)
        }
        val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
        File(outDir, "$name$suffix.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun sampleMeta(i: Int) = MetaPreview(
        id = "tt$i",
        type = if (i % 2 == 0) "movie" else "series",
        name = listOf("The Quiet Hour", "Salt & Ember", "Northern Lights", "A Glass Harbor", "Midnight Atlas")[i],
        poster = art("poster$i", 400, 600, i),
        banner = art("backdrop$i", 1280, 720, i + 7),
        description = "A cartographer chasing a vanished island finds the map was drawn for her.",
        releaseInfo = (2019 + i).toString(),
        imdbRating = "7.${4 + i}",
        genres = listOf("Drama", "Mystery"),
        runtime = "${100 + i * 9} min",
    )

    /** A moody gradient "still": deep base, a warm or cool light source and a horizon band. */
    private fun art(name: String, w: Int, h: Int, seed: Int): String {
        val file = File(outDir, "art/$name.png")
        if (file.exists()) return file.absolutePath
        file.parentFile!!.mkdirs()
        val rnd = Random(seed)
        val palettes = listOf(
            intArrayOf(0xFF0B1A2A.toInt(), 0xFF1F4E6B.toInt(), 0xFFE7A15A.toInt()),
            intArrayOf(0xFF1A0E14.toInt(), 0xFF5B2333.toInt(), 0xFFF0C27B.toInt()),
            intArrayOf(0xFF0E1510.toInt(), 0xFF2E5A44.toInt(), 0xFFCFE3B5.toInt()),
            intArrayOf(0xFF120F1F.toInt(), 0xFF3A3170.toInt(), 0xFFF2A7C3.toInt()),
        )
        val p = palettes[seed % palettes.size]
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.shader = LinearGradient(0f, 0f, 0f, h.toFloat(), p[1], p[0], Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), paint)
        val cx = w * (0.3f + rnd.nextFloat() * 0.4f)
        val cy = h * (0.25f + rnd.nextFloat() * 0.2f)
        paint.shader = RadialGradient(cx, cy, maxOf(w, h) * 0.55f, intArrayOf(p[2], 0x00000000), null, Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), paint)
        paint.shader = null
        paint.color = p[0]
        val horizon = h * 0.68f
        c.drawRect(0f, horizon, w.toFloat(), h.toFloat(), paint)
        paint.color = 0xFF000000.toInt()
        paint.alpha = 150
        c.drawCircle(cx + w * 0.12f, horizon, h * 0.09f, paint)
        file.outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        return file.absolutePath
    }
}
