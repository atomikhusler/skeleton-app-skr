package com.studio.skeleton.core.ui.motion

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.navigation.NavBackStackEntry
import kotlin.math.roundToInt

/**
 * Centralized motion tokens for smooth, restrained spatial continuity (~250-350ms settle).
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
}
