package com.koasac.flowra.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.koasac.flowra.ui.theme.FlowraTheme

/**
 * Round, animated completion toggle. The visual element here is the *task
 * status* — the check inside is functional UI, not the app's brand mark.
 */
@Composable
fun AnimatedCheckbox(
    checked: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    size: androidx.compose.ui.unit.Dp = 28.dp,
) {
    val targetScale by animateFloatAsState(
        targetValue = if (checked) 1f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "checkScale",
    )
    val interaction = remember { MutableInteractionSource() }
    val fillBrush: Brush = FlowraTheme.extras.brandBrush
    Box(
        modifier = modifier
            .size(size)
            .scale(targetScale)
            .clickable(
                interactionSource = interaction,
                indication = ripple(bounded = false, radius = size / 2 + 6.dp),
                onClick = onToggle,
            ),
        contentAlignment = Alignment.Center,
    ) {
        // outer ring (unchecked state)
        AnimatedVisibility(
            visible = !checked,
            enter = fadeIn(tween(120)) + scaleIn(initialScale = 0.7f),
            exit = fadeOut(tween(120)) + scaleOut(targetScale = 0.7f),
        ) {
            Box(
                Modifier
                    .size(size)
                    .border(
                        width = 2.dp,
                        color = FlowraTheme.extras.onSurfaceMuted.copy(alpha = 0.55f),
                        shape = CircleShape,
                    ),
            )
        }
        // filled circle (checked state)
        AnimatedVisibility(
            visible = checked,
            enter = scaleIn(
                initialScale = 0.2f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium,
                ),
            ) + fadeIn(tween(120)),
            exit = scaleOut(targetScale = 0.6f) + fadeOut(tween(100)),
        ) {
            Box(
                Modifier
                    .size(size)
                    .background(fillBrush, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "Completed",
                    tint = Color.White,
                    modifier = Modifier.size(size * 0.6f),
                )
            }
        }
    }
}
