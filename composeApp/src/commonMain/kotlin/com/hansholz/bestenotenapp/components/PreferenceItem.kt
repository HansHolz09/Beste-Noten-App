package com.hansholz.bestenotenapp.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateRectAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hansholz.bestenotenapp.components.enhanced.EnhancedAnimatedContent

enum class PreferencePosition {
    Single,
    Top,
    Middle,
    Bottom,
}

@Composable
fun PreferencePosition.preferenceShape(): CornerBasedShape =
    when (this) {
        PreferencePosition.Single -> {
            MaterialTheme.shapes.large
        }

        PreferencePosition.Top -> {
            MaterialTheme.shapes.large.copy(
                bottomStart = MaterialTheme.shapes.extraSmall.bottomStart,
                bottomEnd = MaterialTheme.shapes.extraSmall.bottomEnd,
            )
        }

        PreferencePosition.Bottom -> {
            MaterialTheme.shapes.large.copy(
                topStart = MaterialTheme.shapes.extraSmall.topStart,
                topEnd = MaterialTheme.shapes.extraSmall.topEnd,
            )
        }

        PreferencePosition.Middle -> {
            MaterialTheme.shapes.extraSmall
        }
    }

@Composable
fun PreferenceItem(
    title: CharSequence,
    subtitle: String? = null,
    icon: Any? = null,
    iconContentDescription: String? = null,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    onIconClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    textModifier: Modifier = Modifier,
    backgroundColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
    iconTint: Color = LocalContentColor.current,
    titleMaxLines: Int = 4,
    position: PreferencePosition = PreferencePosition.Single,
    bottomContent: @Composable (() -> Unit)? = null,
    leadingContent: @Composable (() -> Unit)? = null,
    trailingContent: @Composable (() -> Unit)? = null,
) {
    val targetShape = position.preferenceShape()
    val density = LocalDensity.current
    val referenceSize = Size(100f, 100f)
    val corners by animateRectAsState(
        Rect(
            left = targetShape.topStart.toPx(referenceSize, density),
            top = targetShape.topEnd.toPx(referenceSize, density),
            right = targetShape.bottomEnd.toPx(referenceSize, density),
            bottom = targetShape.bottomStart.toPx(referenceSize, density),
        ),
    )
    val shape = remember(corners) { RoundedCornerShape(corners.left, corners.top, corners.right, corners.bottom) }
    val animatedEnabled by animateFloatAsState(if (enabled) 1f else 0.5f)

    Surface(
        modifier =
            modifier
                .alpha(animatedEnabled)
                .fillMaxWidth()
                .clip(shape)
                .then(
                    if (onClick != null) {
                        Modifier.clickable(enabled = enabled) { onClick() }
                    } else {
                        Modifier
                    },
                ),
        color = backgroundColor.copy(0.7f),
        shape = shape,
    ) {
        Column {
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                when (icon) {
                    is ImageVector -> {
                        Icon(
                            imageVector = icon,
                            contentDescription = iconContentDescription,
                            tint = iconTint,
                            modifier =
                                Modifier
                                    .size(24.dp)
                                    .then(
                                        if (onIconClick != null) {
                                            Modifier.clickable(
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = null,
                                                onClick = onIconClick,
                                            )
                                        } else {
                                            Modifier
                                        },
                                    ),
                        )
                    }

                    is Painter -> {
                        Icon(
                            painter = icon,
                            contentDescription = iconContentDescription,
                            tint = iconTint,
                            modifier =
                                Modifier
                                    .size(24.dp)
                                    .then(
                                        if (onIconClick != null) {
                                            Modifier.clickable(
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = null,
                                                onClick = onIconClick,
                                            )
                                        } else {
                                            Modifier
                                        },
                                    ),
                        )
                    }

                    else -> {}
                }

                leadingContent?.invoke()

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = title as? AnnotatedString ?: AnnotatedString(title.toString()),
                        modifier = textModifier,
                        style = MaterialTheme.typography.bodyLarge,
                        maxLines = titleMaxLines,
                        overflow = TextOverflow.Ellipsis,
                    )

                    if (subtitle != null) {
                        EnhancedAnimatedContent(
                            targetState = subtitle,
                            transitionSpec = { fadeIn().togetherWith(fadeOut()) },
                        ) { subtitle ->
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                trailingContent?.invoke()
            }
            bottomContent?.invoke()
        }
    }
}
