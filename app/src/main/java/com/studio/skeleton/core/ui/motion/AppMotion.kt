package com.studio.skeleton.core.ui.motion

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.navigation.NavBackStackEntry
import kotlin.math.roundToInt

/**
 * Centralized motion tokens for smooth, restrained spatial continuity (~250-350ms settle),
 * with Reduced Motion support collapsing transitions to instant fades / snaps.
 */
object AppMotion {
    const val DampingRatioCriticallyDamped: Float = Spring.DampingRatioNoBouncy
    const val DampingRatioSubtleSettle: Float = 0.85f
    const val StiffnessStandard: Float = Spring.StiffnessMediumLow
    const val SharedAxisSlideFraction: Float = 0.08f

    fun <T> criticallyDampedSpring(
        stiffness: Float = StiffnessStandard,
        visibilityThreshold: T? = null,
    ): SpringSpec<T> = spring(
        dampingRatio = DampingRatioCriticallyDamped,
        stiffness = stiffness,
        visibilityThreshold = visibilityThreshold,
    )

    fun <T> subtleSpring(
        stiffness: Float = StiffnessStandard,
        visibilityThreshold: T? = null,
    ): SpringSpec<T> = spring(
        dampingRatio = DampingRatioSubtleSettle,
        stiffness = stiffness,
        visibilityThreshold = visibilityThreshold,
    )

    fun <T> spatialSpec(
        reducedMotion: Boolean,
        stiffness: Float = StiffnessStandard,
        visibilityThreshold: T? = null,
    ): FiniteAnimationSpec<T> = if (reducedMotion) {
        snap()
    } else {
        subtleSpring(stiffness = stiffness, visibilityThreshold = visibilityThreshold)
    }

    fun <T> criticallyDampedSpec(
        reducedMotion: Boolean,
        stiffness: Float = StiffnessStandard,
        visibilityThreshold: T? = null,
    ): FiniteAnimationSpec<T> = if (reducedMotion) {
        snap()
    } else {
        criticallyDampedSpring(stiffness = stiffness, visibilityThreshold = visibilityThreshold)
    }

    val offsetSpec: FiniteAnimationSpec<IntOffset> = spring(
        dampingRatio = DampingRatioCriticallyDamped,
        stiffness = StiffnessStandard,
        visibilityThreshold = IntOffset.VisibilityThreshold,
    )

    val fadeSpec: FiniteAnimationSpec<Float> = spring(
        dampingRatio = DampingRatioCriticallyDamped,
        stiffness = StiffnessStandard,
    )

    val contentSizeSpec: FiniteAnimationSpec<IntSize> = spring(
        dampingRatio = DampingRatioSubtleSettle,
        stiffness = StiffnessStandard,
        visibilityThreshold = IntSize.VisibilityThreshold,
    )

    fun contentSizeSpec(reducedMotion: Boolean): FiniteAnimationSpec<IntSize> =
        if (reducedMotion) snap() else contentSizeSpec

    private val instantEnter: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
        fadeIn(animationSpec = tween(durationMillis = 0))
    }

    private val instantExit: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
        fadeOut(animationSpec = tween(durationMillis = 0))
    }

    val enterTransition: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
        slideInHorizontally(animationSpec = offsetSpec) { fullWidth ->
            (fullWidth * SharedAxisSlideFraction).roundToInt()
        } + fadeIn(animationSpec = fadeSpec)
    }

    val exitTransition: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
        slideOutHorizontally(animationSpec = offsetSpec) { fullWidth ->
            -(fullWidth * SharedAxisSlideFraction).roundToInt()
        } + fadeOut(animationSpec = fadeSpec)
    }

    val popEnterTransition: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
        slideInHorizontally(animationSpec = offsetSpec) { fullWidth ->
            -(fullWidth * SharedAxisSlideFraction).roundToInt()
        } + fadeIn(animationSpec = fadeSpec)
    }

    val popExitTransition: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
        slideOutHorizontally(animationSpec = offsetSpec) { fullWidth ->
            (fullWidth * SharedAxisSlideFraction).roundToInt()
        } + fadeOut(animationSpec = fadeSpec)
    }

    fun enterTransition(
        reducedMotion: Boolean,
    ): AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition =
        if (reducedMotion) instantEnter else enterTransition

    fun exitTransition(
        reducedMotion: Boolean,
    ): AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition =
        if (reducedMotion) instantExit else exitTransition

    fun popEnterTransition(
        reducedMotion: Boolean,
    ): AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition =
        if (reducedMotion) instantEnter else popEnterTransition

    fun popExitTransition(
        reducedMotion: Boolean,
    ): AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition =
        if (reducedMotion) instantExit else popExitTransition
}
