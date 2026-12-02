package com.studio.skeleton.core.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.studio.skeleton.R
import com.studio.skeleton.core.ui.haptics.rememberAppHaptics
import com.studio.skeleton.core.ui.theme.AppTheme
import com.studio.skeleton.core.ui.theme.ThemeMode

private val CardShape = RoundedCornerShape(24.dp)
private val ShimmerCardShape = RoundedCornerShape(20.dp)
private val BadgeShape = RoundedCornerShape(16.dp)
private val PillShape = RoundedCornerShape(100)
private const val BorderAlpha = 0.25f

@Composable
fun LoadingShimmer(
    modifier: Modifier = Modifier,
    itemCount: Int = 3,
) {
    val loadingDescription = stringResource(R.string.state_loading_description)
    val transition = rememberInfiniteTransition(label = "loading_shimmer")
    val progress by transition.animateFloat(
        initialValue = -1f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 1250,
                easing = FastOutSlowInEasing,
            ),
            repeatMode = RepeatMode.Restart,
        ),
        label = "shimmer_progress",
    )

    val baseTone = MaterialTheme.colorScheme.surfaceContainerHigh
    val highlightTone = MaterialTheme.colorScheme.surfaceContainerHighest
    val shimmerBrush = Brush.linearGradient(
        colors = listOf(
            baseTone.copy(alpha = 0.65f),
            highlightTone,
            baseTone.copy(alpha = 0.65f),
        ),
        start = Offset(x = progress * 480f, y = 0f),
        end = Offset(x = (progress + 1f) * 480f, y = 240f),
    )

    val borderStroke = BorderStroke(
        width = 1.dp,
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = BorderAlpha),
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .semantics { contentDescription = loadingDescription }
            .testTag("loading_shimmer"),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        repeat(itemCount.coerceAtLeast(1)) { index ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = ShimmerCardShape,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = borderStroke,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(BadgeShape)
                                .background(shimmerBrush),
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(if (index % 2 == 0) 0.68f else 0.56f)
                                    .height(14.dp)
                                    .clip(PillShape)
                                    .background(shimmerBrush),
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(if (index % 2 == 0) 0.44f else 0.38f)
                                    .height(10.dp)
                                    .clip(PillShape)
                                    .background(shimmerBrush),
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(if (index % 2 == 0) 0.88f else 0.76f)
                            .height(10.dp)
                            .clip(PillShape)
                            .background(shimmerBrush),
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyStateView(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    icon: ImageVector = DefaultEmptyIcon,
) {
    val haptics = rememberAppHaptics()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 24.dp)
            .testTag("empty_state_view"),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 480.dp),
            shape = CardShape,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = BorderAlpha),
            ),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                StateIconBadge(
                    icon = icon,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )

                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )

                if (!actionLabel.isNullOrBlank() && onAction != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    FilledTonalButton(
                        onClick = {
                            haptics.tap()
                            onAction()
                        },
                        shape = PillShape,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("empty_state_action_button"),
                    ) {
                        Text(text = actionLabel)
                    }
                }
            }
        }
    }
}

@Composable
fun ErrorStateView(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    title: String = stringResource(R.string.state_error_title),
    retryLabel: String = stringResource(R.string.state_error_retry),
    icon: ImageVector = DefaultErrorIcon,
) {
    val haptics = rememberAppHaptics()
    val resolvedMessage = message.ifBlank {
        stringResource(R.string.state_error_fallback_message)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 24.dp)
            .testTag("error_state_view"),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 480.dp),
            shape = CardShape,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = BorderAlpha),
            ),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                StateIconBadge(
                    icon = icon,
                    containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.75f),
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )

                Text(
                    text = resolvedMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {
                        haptics.tap()
                        onRetry()
                    },
                    shape = PillShape,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("error_state_retry_button"),
                ) {
                    Text(text = retryLabel)
                }
            }
        }
    }
}

@Composable
private fun StateIconBadge(
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
) {
    Surface(
        modifier = Modifier.size(56.dp),
        shape = CircleShape,
        color = containerColor,
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = BorderAlpha),
        ),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(26.dp),
            )
        }
    }
}

private val DefaultEmptyIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "DefaultEmptyTray",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(19f, 3f)
            horizontalLineTo(5f)
            curveTo(3.9f, 3f, 3f, 3.9f, 3f, 5f)
            verticalLineTo(19f)
            curveTo(3f, 20.1f, 3.9f, 21f, 5f, 21f)
            horizontalLineTo(19f)
            curveTo(20.1f, 21f, 21f, 20.1f, 21f, 19f)
            verticalLineTo(5f)
            curveTo(21f, 3.9f, 20.1f, 3f, 19f, 3f)
            close()
            moveTo(19f, 5f)
            verticalLineTo(14f)
            horizontalLineTo(15.44f)
            curveTo(15.06f, 14f, 14.72f, 14.21f, 14.55f, 14.55f)
            lineTo(13.82f, 16f)
            horizontalLineTo(10.18f)
            lineTo(9.45f, 14.55f)
            curveTo(9.28f, 14.21f, 8.94f, 14f, 8.56f, 14f)
            horizontalLineTo(5f)
            verticalLineTo(5f)
            horizontalLineTo(19f)
            close()
            moveTo(5f, 19f)
            verticalLineTo(16f)
            horizontalLineTo(7.94f)
            lineTo(8.66f, 17.45f)
            curveTo(8.83f, 17.79f, 9.17f, 18f, 9.56f, 18f)
            horizontalLineTo(14.44f)
            curveTo(14.82f, 18f, 15.16f, 17.79f, 15.34f, 17.45f)
            lineTo(16.06f, 16f)
            horizontalLineTo(19f)
            verticalLineTo(19f)
            horizontalLineTo(5f)
            close()
        }
    }.build()
}

private val DefaultErrorIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "DefaultErrorOutline",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(12f, 2f)
            curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
            reflectiveCurveTo(6.48f, 22f, 12f, 22f)
            reflectiveCurveTo(22f, 17.52f, 22f, 12f)
            reflectiveCurveTo(17.52f, 2f, 12f, 2f)
            close()
            moveTo(12f, 20f)
            curveTo(7.59f, 20f, 4f, 16.41f, 4f, 12f)
            reflectiveCurveTo(7.59f, 4f, 12f, 4f)
            reflectiveCurveTo(20f, 7.59f, 20f, 12f)
            reflectiveCurveTo(16.41f, 20f, 12f, 20f)
            close()
        }
        path(fill = SolidColor(Color.Black)) {
            moveTo(11f, 7f)
            horizontalLineTo(13f)
            verticalLineTo(13f)
            horizontalLineTo(11f)
            close()
        }
        path(fill = SolidColor(Color.Black)) {
            moveTo(11f, 15f)
            horizontalLineTo(13f)
            verticalLineTo(17f)
            horizontalLineTo(11f)
            close()
        }
    }.build()
}

@Preview(showBackground = true, name = "Loading Shimmer - AMOLED")
@Composable
private fun LoadingShimmerAmoledPreview() {
    AppTheme(themeMode = ThemeMode.AMOLED_DARK, useDynamicColor = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            LoadingShimmer()
        }
    }
}

@Preview(showBackground = true, name = "Error State - AMOLED")
@Composable
private fun ErrorStateAmoledPreview() {
    AppTheme(themeMode = ThemeMode.AMOLED_DARK, useDynamicColor = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            ErrorStateView(
                message = stringResource(R.string.state_error_fallback_message),
                onRetry = {},
            )
        }
    }
}
