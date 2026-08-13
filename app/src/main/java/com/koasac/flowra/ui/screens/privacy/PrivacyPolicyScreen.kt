package com.koasac.flowra.ui.screens.privacy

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
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.VisibilityOff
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
fun PrivacyPolicyScreen(onBack: () -> Unit) {
    GradientBackground {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding(),
        ) {
            // Top bar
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
                    text = "Privacy Policy",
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
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color.White.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.PrivacyTip,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                        Spacer(Modifier.height(18.dp))
                        Text(
                            text = "Your data stays with you.",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Flowra is built to be private by design. " +
                                "We don't collect, transmit, or store anything you put into the app — " +
                                "because the app simply doesn't talk to the internet.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.White.copy(alpha = 0.92f),
                        )
                    }
                }

                Spacer(Modifier.height(24.dp))

                // Quick-glance cards
                Text(
                    text = "At a glance",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(12.dp))

                PolicyCard(
                    icon = Icons.Outlined.VisibilityOff,
                    title = "No data collection",
                    body = "Flowra has no servers, no accounts, and no telemetry. We can't see what you write " +
                        "because we never receive it.",
                )
                Spacer(Modifier.height(12.dp))
                PolicyCard(
                    icon = Icons.Outlined.PhoneAndroid,
                    title = "Fully offline",
                    body = "All your tasks live in a private database on your device. The app never " +
                        "requests INTERNET permission — it cannot connect to the network even if asked.",
                )
                Spacer(Modifier.height(12.dp))
                PolicyCard(
                    icon = Icons.Outlined.CloudOff,
                    title = "No third parties",
                    body = "There are no analytics SDKs, no ad networks, no crash reporters, and no " +
                        "cloud sync. Your day is yours alone.",
                )
                Spacer(Modifier.height(12.dp))
                PolicyCard(
                    icon = Icons.Outlined.Shield,
                    title = "You're in control",
                    body = "Uninstalling Flowra removes everything. There is no copy anywhere else, " +
                        "because there never was.",
                )

                Spacer(Modifier.height(28.dp))

                // Detailed sections
                PolicySection(
                    title = "What information Flowra collects",
                    body = "None. Flowra does not request, collect, transmit, or store any personal " +
                        "information about you. The app does not ask for your name, email, location, " +
                        "contacts, calendar, microphone, camera, photos, or any other personal data. " +
                        "There is no sign-up and no login.",
                )

                PolicySection(
                    title = "What stays on your device",
                    body = "The tasks you create — their titles, descriptions, categories, due dates, " +
                        "and completion status — are stored in a local Room database (flowra_database). " +
                        "Your theme preference and last-used filter are stored in a small local " +
                        "preferences file (flowra_prefs). Both are sandboxed inside the app's private " +
                        "storage area and are not readable by other apps.",
                )

                PolicySection(
                    title = "Permissions",
                    body = "Flowra declares no Android permissions at all. It does not have INTERNET " +
                        "access. It cannot read storage, contacts, location, calendar, microphone, " +
                        "camera, or anything else outside of its own private sandbox.",
                )

                PolicySection(
                    title = "Backups",
                    body = "Android may include the app's private data in Google's automatic backup " +
                        "system on your behalf (this is a system-level feature controlled by you in " +
                        "Settings → System → Backup). Flowra does not run its own backup service.",
                )

                PolicySection(
                    title = "Children's privacy",
                    body = "Because Flowra collects no data of any kind, it is safe for users of any age. " +
                        "It contains no advertising and no third-party content.",
                )

                PolicySection(
                    title = "Changes to this policy",
                    body = "If we ever change how Flowra works in a way that affects this policy, the " +
                        "updated policy will be included in the next version of the app, and the " +
                        "effective date below will be updated.",
                )

                PolicySection(
                    title = "Contact",
                    body = "Questions or concerns about this policy can be sent to the developer at " +
                        "koasac.dev@gmail.com.",
                )

                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Effective date: January 1, 2025",
                    style = MaterialTheme.typography.bodySmall,
                    color = FlowraTheme.extras.onSurfaceMuted,
                )
                Spacer(Modifier.height(32.dp))
            }
        }
    }
}

@Composable
private fun PolicyCard(icon: ImageVector, title: String, body: String) {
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

@Composable
private fun PolicySection(title: String, body: String) {
    Column(modifier = Modifier.padding(bottom = 20.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = body,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
        )
    }
}
