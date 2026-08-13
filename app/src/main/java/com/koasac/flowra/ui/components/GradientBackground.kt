package com.koasac.flowra.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.koasac.flowra.ui.theme.FlowraTheme

/** Full-bleed gradient background used by every primary screen. */
@Composable
fun GradientBackground(content: @Composable () -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .background(FlowraTheme.extras.backgroundBrush),
    ) {
        content()
    }
}
