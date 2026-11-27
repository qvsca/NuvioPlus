package com.nuvio.app.features.profiles

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.nuvio.app.core.ui.AsciiCaption
import com.nuvio.app.core.ui.LocalVerticalBarPadding
import com.nuvio.app.core.ui.NuvioBackButton
import com.nuvio.app.core.ui.NuvioToastHost
import com.nuvio.app.core.ui.asciiFrame
import com.nuvio.app.core.ui.isAscii
import com.nuvio.app.core.ui.nuvio
import com.nuvio.app.core.ui.nuvioGlass
import com.nuvio.app.core.ui.nuvioTypeScale
import com.nuvio.app.features.settings.MemberBrandWordmark
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import nuvio.composeapp.generated.resources.*
import org.jetbrains.compose.resources.stringResource

private val CardWidth = 148.dp
private val TileSize = 108.dp

/** How long the chosen card holds its lit state before the hand-off into the app begins. */
private const val SelectionHoldMillis = 240L

@Composable
fun ProfileSelectionScreen(
    onProfileSelected: (NuvioProfile) -> Unit,
    onEditProfile: (NuvioProfile) -> Unit,
    onAddProfile: () -> Unit,
    onBack: (() -> Unit)? = null,
    interactionEnabled: Boolean = true,
    activeProfileIndex: Int? = null,
    contentVisible: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val profileState by ProfileRepository.state.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var pinDialogProfile by remember { mutableStateOf<NuvioProfile?>(null) }
    var isEditMode by remember { mutableStateOf(false) }
    // The profile being entered: lit while the others recede, then handed to the gate.
    var choosingIndex by remember { mutableStateOf<Int?>(null) }

    val enter = remember { Animatable(0f) }
    val chooseSelected: (NuvioProfile) -> Unit = { profile ->
        choosingIndex = profile.profileIndex
        scope.launch {
            delay(SelectionHoldMillis)
            onProfileSelected(profile)
        }
    }
    val onProfileClick: (NuvioProfile) -> Unit = { profile ->
        if (interactionEnabled && choosingIndex == null) {
            routeProfileSelection(
                profile = profile,
                isEditMode = isEditMode,
                activeProfileIndex = activeProfileIndex,
                onEditProfile = onEditProfile,
                onActiveProfileSelected = { scope.launch { showAlreadyActiveProfileToast(it) } },
                onPinRequired = { pinDialogProfile = it },
                onProfileSelected = chooseSelected,
            )
        }
    }

    LaunchedEffect(Unit) {
        AvatarRepository.refreshAvatars()
    }
    LaunchedEffect(Unit) {
        enter.animateTo(1f, tween(520, easing = MaterialTheme_emphasized))
    }
    // Returning to the picker (e.g. switching profiles again) clears any finished selection.
    LaunchedEffect(contentVisible) {
        if (contentVisible) choosingIndex = null
    }
    // If the gate does not take the hand-off (it was already busy), release the picker again.
    LaunchedEffect(choosingIndex) {
        if (choosingIndex == null) return@LaunchedEffect
        delay(SelectionHoldMillis + 2500L)
        if (contentVisible) choosingIndex = null
    }

    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val backgroundProfile = profileState.activeProfile ?: profileState.profiles.firstOrNull()
    val tokens = MaterialTheme.nuvio
    val ascii = MaterialTheme.isAscii

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isTabletLayout = maxWidth >= 768.dp
        ProfileBackgroundBackdrop(
            profile = backgroundProfile,
            modifier = Modifier.fillMaxSize(),
        )

        AnimatedVisibility(
            visible = contentVisible,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(220)),
            modifier = Modifier.fillMaxSize(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = statusBarTop)
                    .then(if (isTabletLayout) Modifier else Modifier.verticalScroll(rememberScrollState()))
                    .padding(horizontal = 24.dp),
                verticalArrangement = if (isTabletLayout) Arrangement.Center else Arrangement.Top,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(modifier = Modifier.height(if (isTabletLayout) 0.dp else 72.dp))

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.graphicsLayer {
                        alpha = enter.value
                        translationY = (1f - enter.value) * 16.dp.toPx()
                    },
                ) {
                    MemberBrandWordmark(height = if (isTabletLayout) 34.dp else 28.dp)
                    Spacer(modifier = Modifier.height(if (isTabletLayout) 28.dp else 36.dp))
                    AsciiCaption(
                        text = stringResource(Res.string.profile_manage_profiles),
                        modifier = Modifier.padding(bottom = 8.dp),
                    )
                    Text(
                        text = stringResource(Res.string.profile_who_is_watching),
                        style = MaterialTheme.nuvioTypeScale.titleLg.copy(
                            fontSize = 30.sp,
                            lineHeight = 36.sp,
                            letterSpacing = (-0.6).sp,
                        ),
                        color = tokens.colors.textPrimary,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )
                }

                Spacer(modifier = Modifier.height(if (isTabletLayout) 36.dp else 44.dp))

                val profiles = profileState.profiles
                val items = profiles.size + if (isEditMode && profiles.size < MAX_PROFILES) 1 else 0
                val card: @Composable (Int) -> Unit = { currentIndex ->
                    if (currentIndex < profiles.size) {
                        val profile = profiles[currentIndex]
                        ProfileCard(
                            profile = profile,
                            isEditMode = isEditMode,
                            isActive = profile.profileIndex == activeProfileIndex,
                            choosingIndex = choosingIndex,
                            order = currentIndex,
                            enabled = interactionEnabled,
                            onClick = { onProfileClick(profile) },
                        )
                    } else {
                        AddProfileCard(
                            order = currentIndex,
                            enabled = interactionEnabled,
                            dimmed = choosingIndex != null,
                            onClick = onAddProfile,
                        )
                    }
                }

                if (isTabletLayout) {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(18.dp),
                        ) {
                            for (currentIndex in 0 until items) card(currentIndex)
                        }
                    }
                } else {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        for (rowStart in 0 until items step 2) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                card(rowStart)
                                if (rowStart + 1 < items) card(rowStart + 1) else if (items > 1) Spacer(Modifier.width(CardWidth))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(if (isTabletLayout) 32.dp else 40.dp))

                ManageProfilesButton(
                    editing = isEditMode,
                    enabled = interactionEnabled && choosingIndex == null,
                    onClick = { isEditMode = !isEditMode },
                    modifier = Modifier.graphicsLayer { alpha = enter.value * if (choosingIndex != null) 0f else 1f },
                )

                Spacer(modifier = Modifier.height(if (isTabletLayout) 0.dp else 40.dp))
            }
        }

        if (onBack != null && interactionEnabled && contentVisible) {
            NuvioBackButton(
                onClick = onBack,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(LocalVerticalBarPadding.current)
                    .padding(start = 16.dp, top = statusBarTop + 8.dp),
            )
        }

        NuvioToastHost(modifier = Modifier.align(Alignment.TopCenter))
    }

    pinDialogProfile?.let { profile ->
        PinEntryDialog(
            profileName = profile.name,
            onVerify = { pin -> ProfileRepository.verifyPin(profile.profileIndex, pin) },
            onVerified = {
                pinDialogProfile = null
                if (interactionEnabled && profile.profileIndex != activeProfileIndex) {
                    chooseSelected(profile)
                }
            },
            onDismiss = { pinDialogProfile = null },
        )
    }
}

private val MaterialTheme_emphasized = com.nuvio.app.core.ui.NuvioTokens.Motion.emphasized

/** Staggered arrival: each card rises 12dp and fades in, 60ms after the previous one. */
@Composable
private fun rememberArrival(order: Int): Animatable<Float, *> {
    val arrival = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(120L + order * 60L)
        arrival.animateTo(1f, tween(420, easing = MaterialTheme_emphasized))
    }
    return arrival
}

@Composable
private fun tileShape(): Shape = if (MaterialTheme.isAscii) RoundedCornerShape(6.dp) else RoundedCornerShape(30.dp)

@Composable
private fun ProfileCard(
    profile: NuvioProfile,
    isEditMode: Boolean,
    isActive: Boolean,
    choosingIndex: Int?,
    order: Int,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val tokens = MaterialTheme.nuvio
    val ascii = MaterialTheme.isAscii
    val avatarColor = remember(profile.avatarColorHex) { parseHexColor(profile.avatarColorHex) }
    val avatars by AvatarRepository.avatars.collectAsStateWithLifecycle()
    val avatarItem = remember(profile.avatarId, avatars) {
        profile.avatarId?.let { id -> avatars.find { it.id == id } }
    }
    val avatarImageUrl = remember(profile.avatarUrl, avatarItem) { profileAvatarImageUrl(profile, avatarItem) }

    val arrival = rememberArrival(order)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val chosen = choosingIndex == profile.profileIndex
    val receding = choosingIndex != null && !chosen

    // Small, damped movements only: press dips to 0.97, the chosen card settles at 1.03.
    val scale by animateFloatAsState(
        targetValue = when {
            chosen -> 1.03f
            isPressed -> 0.97f
            receding -> 0.96f
            else -> 1f
        },
        animationSpec = spring(dampingRatio = 0.9f, stiffness = 520f),
        label = "profile_card_scale",
    )
    val dim by animateFloatAsState(
        targetValue = if (receding) 0.28f else 1f,
        animationSpec = tween(200),
        label = "profile_card_dim",
    )
    val ringColor by animateColorAsState(
        targetValue = when {
            chosen -> if (ascii) tokens.colors.accent else tokens.colors.textPrimary
            isPressed -> if (ascii) tokens.colors.accent.copy(alpha = 0.6f) else Color.White.copy(alpha = 0.35f)
            else -> Color.Transparent
        },
        animationSpec = tween(160),
        label = "profile_card_ring",
    )
    val shape = tileShape()

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(CardWidth)
            .graphicsLayer {
                alpha = arrival.value * dim
                translationY = (1f - arrival.value) * 12.dp.toPx()
                scaleX = scale
                scaleY = scale
            }
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .padding(vertical = 6.dp),
    ) {
        Box(modifier = Modifier.size(TileSize + 12.dp), contentAlignment = Alignment.Center) {
            // Selection ring sits 4dp outside the tile so it never covers artwork.
            Box(
                Modifier
                    .size(TileSize + 10.dp)
                    .border(2.dp, ringColor, if (ascii) RoundedCornerShape(8.dp) else RoundedCornerShape(34.dp)),
            )
            Box(
                modifier = Modifier
                    .size(TileSize)
                    .nuvioGlass(shape)
                    .asciiFrame(arm = 9.dp),
                contentAlignment = Alignment.Center,
            ) {
                val tileFill = avatarItem?.bgColor?.let { parseHexColor(it) }
                    ?: avatarColor.copy(alpha = if (avatarImageUrl != null) 1f else 0.16f)
                Box(Modifier.matchParentSize().clip(shape).background(tileFill))
                when {
                    avatarImageUrl != null -> AsyncImage(
                        model = avatarImageUrl,
                        contentDescription = avatarItem?.displayName ?: profile.name,
                        modifier = Modifier.matchParentSize().clip(shape),
                        contentScale = ContentScale.Crop,
                    )
                    profile.name.isNotBlank() -> Text(
                        text = profile.name.take(1).uppercase(),
                        style = MaterialTheme.nuvioTypeScale.displaySm.copy(fontSize = 40.sp, lineHeight = 44.sp),
                        color = avatarColor,
                    )
                    else -> Icon(
                        imageVector = Icons.Rounded.Person,
                        contentDescription = null,
                        tint = avatarColor,
                        modifier = Modifier.size(44.dp),
                    )
                }
            }

            when {
                isEditMode -> CornerBadge(Icons.Rounded.Edit, filled = true, modifier = Modifier.align(Alignment.BottomEnd))
                profile.pinEnabled -> CornerBadge(Icons.Rounded.Lock, filled = false, modifier = Modifier.align(Alignment.BottomEnd))
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            if (isActive) {
                Box(
                    Modifier
                        .padding(end = 6.dp)
                        .size(6.dp)
                        .clip(if (ascii) RoundedCornerShape(1.dp) else CircleShape)
                        .background(tokens.colors.accent),
                )
            }
            Text(
                text = profile.name.ifBlank { stringResource(Res.string.profile_label_number, profile.profileIndex) },
                style = MaterialTheme.nuvioTypeScale.bodyLg,
                color = if (chosen) tokens.colors.textPrimary else tokens.colors.textSecondary,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun CornerBadge(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    filled: Boolean,
    modifier: Modifier = Modifier,
) {
    val tokens = MaterialTheme.nuvio
    val ascii = MaterialTheme.isAscii
    val shape = if (ascii) RoundedCornerShape(4.dp) else CircleShape
    Box(
        modifier = modifier
            .size(30.dp)
            .clip(shape)
            .background(if (filled) tokens.colors.accent else tokens.surfaces.panelRaised)
            .border(2.dp, tokens.colors.background, shape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (filled) tokens.colors.onAccent else tokens.colors.textSecondary,
            modifier = Modifier.size(14.dp),
        )
    }
}

@Composable
private fun AddProfileCard(
    order: Int,
    enabled: Boolean,
    dimmed: Boolean,
    onClick: () -> Unit,
) {
    val tokens = MaterialTheme.nuvio
    val arrival = rememberArrival(order)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = 0.9f, stiffness = 520f),
        label = "add_profile_scale",
    )
    val shape = tileShape()

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(CardWidth)
            .graphicsLayer {
                alpha = arrival.value * if (dimmed) 0.28f else 1f
                translationY = (1f - arrival.value) * 12.dp.toPx()
                scaleX = scale
                scaleY = scale
            }
            .clickable(
                enabled = enabled && !dimmed,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .padding(vertical = 6.dp),
    ) {
        Box(modifier = Modifier.size(TileSize + 12.dp), contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(TileSize)
                    .nuvioGlass(shape)
                    .asciiFrame(arm = 9.dp),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    tint = tokens.colors.textSecondary,
                    modifier = Modifier.size(34.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = stringResource(Res.string.compose_profile_add_profile),
            style = MaterialTheme.nuvioTypeScale.bodyLg,
            color = tokens.colors.textMuted,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun ManageProfilesButton(
    editing: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = MaterialTheme.nuvio
    val shape = tokens.shapes.button
    Row(
        modifier = modifier
            .nuvioGlass(shape, tint = if (editing) tokens.surfaces.selectedFill else null)
            .clip(shape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            imageVector = if (editing) Icons.Rounded.Check else Icons.Rounded.Edit,
            contentDescription = null,
            tint = if (editing) tokens.colors.accent else tokens.colors.textSecondary,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = if (editing) stringResource(Res.string.action_done) else stringResource(Res.string.profile_manage_profiles),
            style = MaterialTheme.nuvioTypeScale.bodyMd,
            color = if (editing) tokens.colors.textPrimary else tokens.colors.textSecondary,
            fontWeight = FontWeight.SemiBold,
        )
    }
}
