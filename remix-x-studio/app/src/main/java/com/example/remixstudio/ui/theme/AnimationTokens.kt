package com.example.remixstudio.ui.theme

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp

/**
 * StudioAnimationTokens
 *
 * Centralized UI Animation and Motion Design tokens for X Studio Universal Content OS.
 * Provides unified standard transition durations, easing curves (FastOutSlowIn, EaseOutBack,
 * EaseInOutCubic), spring dynamics, scale behaviors, and interactive modifiers for project
 * list cards and studio UI components.
 */
object StudioAnimationTokens {

    // ==========================================
    // 1. STANDARD TRANSITION DURATIONS (in ms)
    // ==========================================

    /** Ultra-fast micro-interaction duration (e.g. checkmarks, haptic feedback triggers) */
    const val DurationInstant = 75

    /** Fast state transitions (e.g. icon swaps, badge updates, chip selections) */
    const val DurationFast = 150

    /** Standard normal duration for UI state changes (buttons, list item collapses) */
    const val DurationNormal = 300

    /** Medium duration for panel sliding, bottom sheets, and expansion transitions */
    const val DurationMedium = 450

    /** Long duration for modal dialogs, route transitions, and full-screen reveals */
    const val DurationLong = 600

    /** Cinematic duration for hero banners, AI generation reveals, and video timeline scrubbing */
    const val DurationCinematic = 850

    /** Extended atmospheric narrative reveal duration */
    const val DurationHeroReveal = 1200


    // ==========================================
    // 2. EASING CURVES & BEZIERS
    // ==========================================

    /** Material Design 3 FastOutSlowIn standard deceleration (recommended for elements entering viewport) */
    val FastOutSlowIn: Easing = FastOutSlowInEasing

    /** Material Design 3 LinearOutSlowIn deceleration curve */
    val LinearOutSlowIn: Easing = LinearOutSlowInEasing

    /** Material Design 3 FastOutLinearIn acceleration curve (for disappearing elements) */
    val FastOutLinearIn: Easing = FastOutLinearInEasing

    /** Architectural smooth cubic curve (CubicBezier 0.65, 0, 0.35, 1) */
    val EaseInOutCubic: Easing = CubicBezierEasing(0.65f, 0f, 0.35f, 1f)

    /** Overshoot bounce curve for playful interactive card elevation and bookmark toggles */
    val EaseOutBack: Easing = CubicBezierEasing(0.34f, 1.56f, 0.64f, 1f)

    /** Deep cinematic curve for Persian typography crossfades */
    val EaseInOutQuart: Easing = CubicBezierEasing(0.77f, 0f, 0.175f, 1f)


    // ==========================================
    // 3. SPRING DYNAMICS & SPECS
    // ==========================================

    /** Gentle spring with smooth decay (no overshoot) for content reorganizations */
    val SpringGentle: SpringSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMediumLow
    )

    /** Snappy spring for quick responsive feedback on buttons and toggles */
    val SpringSnappy: SpringSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioLowBouncy,
        stiffness = Spring.StiffnessMedium
    )

    /** Bouncy spring with subtle overshoot for cards, badges, and status stars */
    val SpringBouncy: SpringSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessLow
    )

    /** Standard spring for lazy list item placement animation */
    val SpringItemPlacement: SpringSpec<IntOffset> = spring(
        dampingRatio = Spring.DampingRatioLowBouncy,
        stiffness = Spring.StiffnessMediumLow
    )


    // ==========================================
    // 4. SCALE BEHAVIORS FOR PROJECT CARDS
    // ==========================================

    /** Normal resting scale */
    const val CardRestScale = 1.0f

    /** Scale applied when a project card is actively pressed by user (tactile depth) */
    const val CardPressScale = 0.97f

    /** Scale applied when a project card is hovered (desktop/tablet cursor focus) */
    const val CardHoverScale = 1.02f

    /** Scale applied when dragging or reordering project cards */
    const val CardDragScale = 1.04f


    // ==========================================
    // 5. ELEVATION & BORDER TOKENS
    // ==========================================

    val CardRestElevation: Dp = 2.dp
    val CardHoverElevation: Dp = 8.dp
    val CardPressElevation: Dp = 1.dp
    val CardActiveBorderWidth: Dp = 1.5.dp


    // ==========================================
    // 6. STANDARD ENTER / EXIT TRANSITIONS
    // ==========================================

    /** Standard project list card entry animation (fade + vertical expand with gentle spring) */
    val ProjectCardEnterTransition: EnterTransition =
        fadeIn(animationSpec = tween(durationMillis = DurationNormal, easing = LinearOutSlowIn)) +
                expandVertically(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )

    /** Standard project list card exit animation (fade + vertical shrink) */
    val ProjectCardExitTransition: ExitTransition =
        fadeOut(animationSpec = tween(durationMillis = DurationFast, easing = FastOutLinearIn)) +
                shrinkVertically(
                    animationSpec = tween(
                        durationMillis = DurationNormal,
                        easing = FastOutSlowIn
                    )
                )

    /** Studio modal & bottom sheet entry animation */
    val ModalEnterTransition: EnterTransition =
        fadeIn(animationSpec = tween(DurationNormal)) +
                scaleIn(
                    initialScale = 0.92f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )

    /** Studio modal & bottom sheet exit animation */
    val ModalExitTransition: ExitTransition =
        fadeOut(animationSpec = tween(DurationFast)) +
                scaleOut(targetScale = 0.95f)

    /** Tween specification helpers */
    fun <T> normalTween(delayMillis: Int = 0): TweenSpec<T> =
        tween(durationMillis = DurationNormal, delayMillis = delayMillis, easing = FastOutSlowIn)

    fun <T> fastTween(delayMillis: Int = 0): TweenSpec<T> =
        tween(durationMillis = DurationFast, delayMillis = delayMillis, easing = FastOutSlowIn)

    fun <T> cinematicTween(delayMillis: Int = 0): TweenSpec<T> =
        tween(durationMillis = DurationCinematic, delayMillis = delayMillis, easing = EaseInOutCubic)
}

/**
 * Modifier extension: Applies tactile scale animation when the Composable is pressed.
 */
fun Modifier.interactiveProjectCardScale(
    pressScale: Float = StudioAnimationTokens.CardPressScale,
    interactionSource: MutableInteractionSource? = null
): Modifier = composed {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val isPressed by source.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressScale else StudioAnimationTokens.CardRestScale,
        animationSpec = StudioAnimationTokens.SpringSnappy,
        label = "ProjectCardScaleAnimation"
    )

    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Modifier extension: Adds click handler with bouncy scale interaction.
 */
fun Modifier.bouncyClickable(
    enabled: Boolean = true,
    pressScale: Float = StudioAnimationTokens.CardPressScale,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    this
        .interactiveProjectCardScale(pressScale = pressScale, interactionSource = interactionSource)
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled,
            onClick = onClick
        )
}
