// ============================================================
// ui/screen/LandingScreen.kt
// ============================================================
package com.kaushalya.karnataka.ui.screen

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kaushalya.karnataka.ui.theme.KarnatakaGold
import com.kaushalya.karnataka.ui.theme.LocalAppLanguage

/**
 * Landing screen with:
 *  - Animated Karnataka-inspired header
 *  - Worker / Customer entry cards
 *  - Dark / Light mode toggle
 *  - Kannada / English language toggle
 *  - QR Scanner shortcut (for Customer entry)
 */
@Composable
fun LandingScreen(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    isKannada: Boolean,
    onToggleLanguage: () -> Unit,
    onWorkerEntry: () -> Unit,
    onCustomerEntry: () -> Unit,
    onScanQr: () -> Unit
) {
    val lang = LocalAppLanguage.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primaryContainer,
                        MaterialTheme.colorScheme.background
                    )
                )
            )
    ) {
        // ── Top Toolbar ───────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Government emblem placeholder
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("🏛", fontSize = 20.sp)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // Language toggle
                LanguageToggleChip(
                    isKannada = isKannada,
                    onToggle = onToggleLanguage
                )
                // Theme toggle
                IconButton(onClick = onToggleTheme) {
                    Icon(
                        imageVector = if (isDarkTheme) Icons.Outlined.LightMode
                                      else             Icons.Outlined.DarkMode,
                        contentDescription = "Toggle theme",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // ── Header ────────────────────────────────────────
            AnimatedHeader(isKannada = isKannada)

            Spacer(modifier = Modifier.height(48.dp))

            // ── Entry Cards ───────────────────────────────────
            Text(
                text = if (isKannada) "ನೀವು ಯಾರು?" else "I am a…",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Worker card
                EntryCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.Construction,
                    title = if (isKannada) "ಕಾರ್ಮಿಕ" else "Worker",
                    subtitle = if (isKannada) "ನಿಮ್ಮ ಪ್ರೊಫೈಲ್ ನಿರ್ಮಿಸಿ" else "Build your profile",
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    onClick = onWorkerEntry
                )

                // Customer card
                EntryCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.Search,
                    title = if (isKannada) "ಗ್ರಾಹಕ" else "Customer",
                    subtitle = if (isKannada) "ಕುಶಲಕರ್ಮಿ ಹುಡುಕಿ" else "Find an artisan",
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    onClick = onCustomerEntry
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // ── QR Scan shortcut ──────────────────────────────
            OutlinedButton(
                onClick = onScanQr,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Icon(
                    imageVector = Icons.Filled.QrCodeScanner,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isKannada) "QR ಕೋಡ್ ಸ್ಕ್ಯಾನ್ ಮಾಡಿ"
                           else           "Scan a Worker's QR Code",
                    style = MaterialTheme.typography.labelLarge
                )
            }

            Spacer(modifier = Modifier.height(40.dp))

            // ── Footer ────────────────────────────────────────
            Text(
                text = if (isKannada)
                    "ಕರ್ನಾಟಕ ಸರ್ಕಾರದ ಕೌಶಲ್ಯ ಅಭಿವೃದ್ಧಿ ಉಪಕ್ರಮ"
                else
                    "Karnataka Skill Development Initiative",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                textAlign = TextAlign.Center
            )
        }
    }
}

// ── Sub-composables ───────────────────────────────────────────

@Composable
private fun AnimatedHeader(isKannada: Boolean) {
    val infiniteTransition = rememberInfiniteTransition(label = "header_glow")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue  = 0.9f,
        animationSpec = infiniteRepeatable(
            animation  = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        // App logo area
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            KarnatakaGold.copy(alpha = glowAlpha),
                            KarnatakaGold.copy(alpha = 0.1f)
                        )
                    )
                )
                .border(2.dp, KarnatakaGold.copy(alpha = 0.6f), CircleShape)
        ) {
            Text("✋", fontSize = 42.sp)
        }

        Spacer(modifier = Modifier.height(20.dp))

        AnimatedContent(
            targetState = isKannada,
            transitionSpec = {
                fadeIn(tween(300)) togetherWith fadeOut(tween(200))
            },
            label = "title_lang"
        ) { kannada ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (kannada) "ಕೌಶಲ್ಯ ಕರ್ನಾಟಕ" else "Kaushalya Karnataka",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (kannada) "ಕುಶಲಕರ್ಮಿಗಳ ಡಿಜಿಟಲ್ ಗುರುತು"
                           else          "Digital Identity for Artisans",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun EntryCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    title: String,
    subtitle: String,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit
) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "card_scale"
    )

    Card(
        modifier = modifier
            .height(160.dp)
            .shadow(
                elevation = if (pressed) 2.dp else 8.dp,
                shape = RoundedCornerShape(20.dp)
            )
            .clickable {
                pressed = true
                onClick()
            },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = contentColor,
                modifier = Modifier.size(40.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = contentColor,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = contentColor.copy(alpha = 0.75f),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun LanguageToggleChip(
    isKannada: Boolean,
    onToggle: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.clickable(onClick = onToggle)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "A",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (!isKannada) FontWeight.Bold else FontWeight.Normal,
                color = if (!isKannada) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Divider(
                modifier = Modifier
                    .height(14.dp)
                    .width(1.dp),
                color = MaterialTheme.colorScheme.outline
            )
            Text(
                text = "ಕ",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (isKannada) FontWeight.Bold else FontWeight.Normal,
                color = if (isKannada) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
