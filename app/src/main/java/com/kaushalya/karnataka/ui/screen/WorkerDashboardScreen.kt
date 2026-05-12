package com.kaushalya.karnataka.ui.screen

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kaushalya.karnataka.ui.theme.LocalAppLanguage
import com.kaushalya.karnataka.ui.viewmodel.DashboardTab
import com.kaushalya.karnataka.ui.viewmodel.WorkerDashboardViewModel

private data class NavItem(
    val tab: DashboardTab,
    val labelEn: String,
    val labelKn: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val navItems = listOf(
    NavItem(DashboardTab.HOME,     "Home",     "ಮುಖಪುಟ",  Icons.Filled.Dashboard,  Icons.Outlined.Dashboard),
    NavItem(DashboardTab.SERVICES, "Services", "ಸೇವೆಗಳು",  Icons.Filled.Work,       Icons.Outlined.Work),
    NavItem(DashboardTab.PROFILE,  "Profile",  "ಪ್ರೊಫೈಲ್", Icons.Filled.Person,     Icons.Outlined.Person),
    NavItem(DashboardTab.AI,       "AI Tools", "AI ಸಾಧನ",  Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkerDashboardScreen(
    workerId: String,
    onLogout: () -> Unit,
    onNavigateToProfile: (String) -> Unit,
    viewModel: WorkerDashboardViewModel = hiltViewModel()
) {
    val lang       = LocalAppLanguage.current
    val uiState    by viewModel.uiState.collectAsStateWithLifecycle()
    val worker     by viewModel.worker.collectAsStateWithLifecycle()
    val services   by viewModel.serviceCards.collectAsStateWithLifecycle()
    val reviews    by viewModel.reviews.collectAsStateWithLifecycle()
    val editing    by viewModel.editingService.collectAsStateWithLifecycle()

    LaunchedEffect(workerId) { viewModel.loadWorker(workerId) }

    // Success snackbar
    val snackHost = remember { SnackbarHostState() }
    LaunchedEffect(uiState.saveSuccess) {
        if (uiState.saveSuccess) {
            snackHost.showSnackbar(if (lang.isKannada) "ಉಳಿಸಲಾಗಿದೆ ✓" else "Saved successfully ✓")
            viewModel.clearSuccess()
        }
    }
    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            snackHost.showSnackbar(it)
            viewModel.clearError()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackHost) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = if (lang.isKannada) "ಕಾರ್ಮಿಕ ಡ್ಯಾಶ್‌ಬೋರ್ಡ್" else "Worker Dashboard",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        worker?.let {
                            Text(
                                text = if (lang.isKannada && it.nameKannada.isNotBlank())
                                    it.nameKannada else it.name,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                    }
                },
                actions = {
                    // QR button
                    IconButton(onClick = { viewModel.generateQr() }) {
                        Icon(Icons.Filled.QrCode2, contentDescription = "QR Code",
                            tint = MaterialTheme.colorScheme.primary)
                    }
                    // Backup
                    IconButton(onClick = { viewModel.createBackup() }) {
                        Icon(Icons.Outlined.CloudUpload, contentDescription = "Backup")
                    }
                    // Logout
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Filled.Logout, contentDescription = "Logout",
                            tint = MaterialTheme.colorScheme.error)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            NavigationBar(tonalElevation = 4.dp) {
                navItems.forEach { item ->
                    val selected = uiState.activeTab == item.tab
                    NavigationBarItem(
                        selected = selected,
                        onClick  = { viewModel.setTab(item.tab) },
                        icon = {
                            Icon(
                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.labelEn
                            )
                        },
                        label = {
                            Text(
                                text = if (lang.isKannada) item.labelKn else item.labelEn,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    )
                }
            }
        }
    ) { padding ->
        AnimatedContent(
            targetState = uiState.activeTab,
            transitionSpec = {
                val direction = if (targetState.ordinal > initialState.ordinal) 1 else -1
                (slideInHorizontally(tween(260)) { it * direction / 3 } + fadeIn(tween(260)))
                    .togetherWith(slideOutHorizontally(tween(200)) { -it * direction / 3 } + fadeOut(tween(200)))
            },
            label = "dashboard_tab",
            modifier = Modifier.padding(padding)
        ) { tab ->
            when (tab) {
                DashboardTab.HOME -> DashboardHomeTab(
                    worker   = worker,
                    services = services,
                    reviews  = reviews,
                    isKannada = lang.isKannada,
                    onAddService  = { viewModel.startNewService() },
                    onViewProfile = { worker?.let { onNavigateToProfile(it.id) } },
                    onTabChange   = { viewModel.setTab(it) }
                )
                DashboardTab.SERVICES -> DashboardServicesTab(
                    services  = services,
                    worker    = worker,
                    editing   = editing,
                    isKannada = lang.isKannada,
                    isSaving  = uiState.isSaving,
                    onNew     = { viewModel.startNewService() },
                    onEdit    = { viewModel.startEditService(it) },
                    onDelete  = { viewModel.deleteService(it) },
                    onSave    = { viewModel.saveService(it) },
                    onCancel  = { viewModel.cancelEditService() }
                )
                DashboardTab.PROFILE -> DashboardProfileTab(
                    worker    = worker,
                    isKannada = lang.isKannada,
                    isSaving  = uiState.isSaving,
                    onSave    = { viewModel.saveWorkerProfile(it) },
                    onAddSkill    = { viewModel.addSkill(it) },
                    onRemoveSkill = { viewModel.removeSkill(it) },
                    onPhotoAdded  = { viewModel.addPhoto(it) },
                    onImagePicked = { viewModel.updateProfileImage(it) }
                )
                DashboardTab.AI -> DashboardAiTab(
                    worker    = worker,
                    services  = services,
                    isKannada = lang.isKannada,
                    onApplyBio        = { newBio -> worker?.let { viewModel.saveWorkerProfile(it.copy(bio = newBio)) } },
                    onApplyBioKannada = { newBio -> worker?.let { viewModel.saveWorkerProfile(it.copy(bioKannada = newBio)) } },
                    onApplySkills     = { tags -> worker?.let { viewModel.saveWorkerProfile(it.copy(skills = it.skills + tags)) } },
                    onApplyDescription = { serviceId, desc, isKn ->
                        val svc = services.find { it.id == serviceId } ?: return@DashboardAiTab
                        val updated = if (isKn) svc.copy(descriptionKannada = desc, isAiGenerated = true)
                                      else svc.copy(description = desc, isAiGenerated = true)
                        viewModel.saveService(updated)
                    }
                )
            }
        }
    }
}
