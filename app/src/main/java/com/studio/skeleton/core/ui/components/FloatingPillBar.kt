package com.studio.skeleton.core.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import com.studio.skeleton.core.navigation.AppDestination
import com.studio.skeleton.core.ui.haptics.rememberAppHaptics
import com.studio.skeleton.core.ui.motion.AppMotion
import com.studio.skeleton.core.ui.theme.LocalBorderAlpha
import com.studio.skeleton.core.ui.theme.LocalReducedMotion

@Composable
fun FloatingPillBar(
    destinations: List<AppDestination>,
    currentDestination: NavDestination?,
    onDestinationSelected: (AppDestination) -> Unit,
    modifier: Modifier = Modifier,
    onDestinationReselected: (AppDestination) -> Unit = {},
) {
    if (destinations.isEmpty()) return

    val haptics = rememberAppHaptics()
    val borderAlpha = LocalBorderAlpha.current
    val isAmoled = MaterialTheme.colorScheme.background.luminance() < 0.05f

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .testTag("floating_pill_bar"),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainer,
            contentColor = MaterialTheme.colorScheme.onSurface,
            border = BorderStroke(
                width = 1.dp,
                color = if (isAmoled) {
                    Color.White.copy(alpha = if (borderAlpha > 0.3f) 0.22f else 0.09f)
                } else {
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = borderAlpha)
                },
            ),
            shadowElevation = if (isAmoled) 0.dp else 6.dp,
        ) {
            Row(
                modifier = Modifier
                    .selectableGroup()
                    .padding(horizontal = 6.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                destinations.forEach { destination ->
                    val selected = currentDestination
                        ?.hierarchy
                        ?.any { it.hasRoute(destination::class) } == true

                    FloatingPillItem(
                        destination = destination,
                        selected = selected,
                        isAmoled = isAmoled,
                        onClick = {
                            haptics.tap()
                            if (selected) {
                                onDestinationReselected(destination)
                            } else {
                                onDestinationSelected(destination)
                            }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun FloatingPillItem(
    destination: AppDestination,
    selected: Boolean,
    isAmoled: Boolean,
    onClick: () -> Unit,
) {
    val reducedMotion = LocalReducedMotion.current
    val containerColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary.copy(alpha = if (isAmoled) 0.14f else 0.12f)
        } else {
            Color.Transparent
        },
        animationSpec = AppMotion.criticallyDampedSpec(reducedMotion),
        label = "pill_item_container",
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary.copy(alpha = if (isAmoled) 0.28f else 0.20f)
        } else {
            Color.Transparent
        },
        animationSpec = AppMotion.criticallyDampedSpec(reducedMotion),
        label = "pill_item_border",
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (isAmoled) 0.68f else 0.78f)
        },
        animationSpec = AppMotion.criticallyDampedSpec(reducedMotion),
        label = "pill_item_content",
    )
    val iconScale by animateFloatAsState(
        targetValue = if (selected) 1.08f else 1.0f,
        animationSpec = if (reducedMotion) {
            snap()
        } else {
            spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMedium,
            )
        },
        label = "pill_item_icon_scale",
    )
    val interactionSource = remember { MutableInteractionSource() }

    Row(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(CircleShape)
            .background(containerColor)
            .border(width = 1.dp, color = borderColor, shape = CircleShape)
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.Tab,
                interactionSource = interactionSource,
                indication = ripple(bounded = true),
            )
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag(destination.testTag),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier
                .size(22.dp)
                .graphicsLayer {
                    scaleX = iconScale
                    scaleY = iconScale
                },
        )
        Text(
            text = stringResource(destination.labelResId),
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            ),
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
