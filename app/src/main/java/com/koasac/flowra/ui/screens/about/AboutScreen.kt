package com.koasac.flowra.ui.screens.about

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.koasac.flowra.ui.components.GradientBackground
import com.koasac.flowra.ui.theme.FlowraTheme

@Composable
fun AboutScreen(onBack: () -> Unit) {
    GradientBackground {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(FlowraTheme.extras.cardElevated)
                        .clickable(onClick = onBack),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "About",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
            ) {
                // Hero
                Box(
                    Modifier
                        .fillMaxWidth()
                        .shadow(
                            elevation = if (FlowraTheme.extras.isDark) 8.dp else 16.dp,
                            shape = RoundedCornerShape(28.dp),
                            spotColor = Color(0xFF6D5DF6).copy(alpha = 0.35f),
                            ambientColor = Color(0xFF6D5DF6).copy(alpha = 0.20f),
                        )
                        .clip(RoundedCornerShape(28.dp))
                        .background(brush = FlowraTheme.extras.brandBrush)
                        .padding(horizontal = 24.dp, vertical = 28.dp),
                ) {
                    Column {
                        Text(
                            text = "Flowra",
                            style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Flow through your day.",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White.copy(alpha = 0.9f),
                        )
                        Spacer(Modifier.height(20.dp))
                        Text(
                            text = "Version 1.0.0",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.85f),
                        )
                    }
                }

                Spacer(Modifier.height(24.dp))

                Text(
                    text = "Our story",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Flowra was built on a simple belief: the tools you use every day should feel calm, " +
                        "intentional, and respect your time. We've all installed a productivity app that promised " +
                        "to organize our lives — and ended up adding noise instead of clarity.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "So we set out to make something quieter. A task manager that captures what you need to " +
                        "do, gets out of the way, and works completely on your device. No accounts. No sync. " +
                        "No notifications begging for attention. Just your day, organized.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                Spacer(Modifier.height(28.dp))

                Text(
                    text = "What we stand for",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(12.dp))

                ValueCard(
                    icon = Icons.Outlined.Lock,
                    title = "Privacy by design",
                    body = "Flowra requests zero permissions and never connects to the internet. Your tasks " +
                        "stay on your device — always.",
                )
                Spacer(Modifier.height(12.dp))
                ValueCard(
                    icon = Icons.Outlined.Bolt,
                    title = "Fast and focused",
                    body = "Lightweight, instant, and built with modern Android frameworks so it feels at home " +
                        "on any device.",
                )
                Spacer(Modifier.height(12.dp))
                ValueCard(
                    icon = Icons.Outlined.SelfImprovement,
                    title = "Calm by default",
                    body = "No streaks, no badges, no nudges. Just a clear list and the satisfying feeling of " +
                        "ticking things off.",
                )

                Spacer(Modifier.height(28.dp))

                Text(
                    text = "Made by Koasac",
                    style = MaterialTheme.typography.bodyMedium,
                    color = FlowraTheme.extras.onSurfaceMuted,
                )
                Text(
                    text = "© 2025 Koasac. All rights reserved.",
                    style = MaterialTheme.typography.bodySmall,
                    color = FlowraTheme.extras.onSurfaceMuted,
                )
                Spacer(Modifier.height(32.dp))
            }
        }
    }
}

@Composable
private fun ValueCard(icon: ImageVector, title: String, body: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (FlowraTheme.extras.isDark) 0.dp else 4.dp,
                shape = RoundedCornerShape(20.dp),
                spotColor = Color(0xFF6D5DF6).copy(alpha = 0.08f),
                ambientColor = Color(0xFF6D5DF6).copy(alpha = 0.05f),
            )
            .clip(RoundedCornerShape(20.dp))
            .background(FlowraTheme.extras.cardElevated)
            .padding(18.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp),
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = FlowraTheme.extras.onSurfaceMuted,
            )
        }
    }
}
