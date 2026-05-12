package com.kaushalya.karnataka.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kaushalya.karnataka.ui.theme.LocalAppLanguage
import com.kaushalya.karnataka.ui.viewmodel.CustomerDashboardViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerDashboardScreen(
    onLogout: () -> Unit,
    onWorkerClick: (String) -> Unit,
    onScanQr: () -> Unit,
    onToggleTheme: () -> Unit,
    isDarkTheme: Boolean,
    viewModel: CustomerDashboardViewModel = hiltViewModel()
) {
    val lang         = LocalAppLanguage.current
    val userName     by viewModel.sessionUserName.collectAsStateWithLifecycle(null)
    var showMenu     by remember { mutableStateOf(false) }
    var showEditProfile   by remember { mutableStateOf(false) }
    var showChangePass    by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = if (lang.isKannada) "ಕುಶಲಕರ್ಮಿ ಹುಡುಕಿ" else "Find Artisans",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        userName?.let {
                            Text(
                                text = if (lang.isKannada) "ಸ್ವಾಗತ, $it" else "Welcome, $it",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                    }
                },
                actions = {
                    // QR scan
                    IconButton(onClick = onScanQr) {
                        Icon(Icons.Filled.QrCodeScanner, contentDescription = "Scan QR")
                    }
                    // Profile menu
                    Box {
                        IconButton(onClick = { showMenu = true }) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = userName?.firstOrNull()?.uppercase() ?: "C",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }
                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false }
                        ) {
                            // User info header
                            Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                                Text(
                                    text = userName ?: "",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (lang.isKannada) "ಗ್ರಾಹಕ" else "Customer",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                            HorizontalDivider()
                            ProfileMenuItem(
                                icon = Icons.Outlined.Person,
                                label = if (lang.isKannada) "ಪ್ರೊಫೈಲ್ ಸಂಪಾದಿಸಿ" else "Edit Profile",
                                onClick = { showMenu = false; showEditProfile = true }
                            )
                            ProfileMenuItem(
                                icon = Icons.Outlined.Lock,
                                label = if (lang.isKannada) "ಪಾಸ್‌ವರ್ಡ್ ಬದಲಿಸಿ" else "Change Password",
                                onClick = { showMenu = false; showChangePass = true }
                            )
                            ProfileMenuItem(
                                icon = if (isDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                                label = if (isDarkTheme)
                                    (if (lang.isKannada) "ಬೆಳಕಿನ ಮೋಡ್" else "Light Mode")
                                else
                                    (if (lang.isKannada) "ಕತ್ತಲೆ ಮೋಡ್" else "Dark Mode"),
                                onClick = { showMenu = false; onToggleTheme() }
                            )
                            HorizontalDivider()
                            ProfileMenuItem(
                                icon = Icons.Filled.Logout,
                                label = if (lang.isKannada) "ಲಾಗ್ ಔಟ್" else "Logout",
                                tint = MaterialTheme.colorScheme.error,
                                onClick = { showMenu = false; onLogout() }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        CustomerHomeTab(
            modifier      = Modifier.padding(padding),
            isKannada     = lang.isKannada,
            onWorkerClick = onWorkerClick
        )
    }

    // Edit Profile sheet
    if (showEditProfile) {
        CustomerEditProfileSheet(
            isKannada  = lang.isKannada,
            userName   = userName ?: "",
            onDismiss  = { showEditProfile = false }
        )
    }

    // Change Password sheet
    if (showChangePass) {
        CustomerChangePasswordSheet(
            isKannada = lang.isKannada,
            onDismiss = { showChangePass = false }
        )
    }
}

@Composable
private fun ProfileMenuItem(
    icon: ImageVector,
    label: String,
    tint: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit
) {
    DropdownMenuItem(
        text = {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, Modifier.size(16.dp), tint = tint)
                Text(label, color = tint, fontSize = 14.sp)
            }
        },
        onClick = onClick
    )
}
