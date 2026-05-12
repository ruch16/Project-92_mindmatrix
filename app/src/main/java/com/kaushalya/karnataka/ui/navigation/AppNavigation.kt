package com.kaushalya.karnataka.ui.navigation

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.*
import androidx.navigation.compose.*
import com.journeyapps.barcodescanner.ScanContract
import com.kaushalya.karnataka.data.db.entity.TradeCategory
import com.kaushalya.karnataka.data.db.entity.UserRole
import com.kaushalya.karnataka.ui.screen.*
import com.kaushalya.karnataka.ui.viewmodel.AuthViewModel
import com.kaushalya.karnataka.ui.viewmodel.LandingViewModel
import com.kaushalya.karnataka.util.QrScannerUtil

object Routes {
    const val LANDING             = "landing"
    const val WORKER_AUTH         = "worker_auth"
    const val CUSTOMER_AUTH       = "customer_auth"
    const val WORKER_DASHBOARD    = "worker_dashboard/{workerId}"
    const val WORKER_LIST         = "worker_list"
    const val WORKER_PROFILE      = "worker_profile/{workerId}"
    const val WORKER_PUBLIC       = "worker_public/{workerId}"
    const val ADD_SERVICE         = "add_service/{workerId}?serviceId={serviceId}&trade={trade}"
    const val CUSTOMER_DASHBOARD  = "customer_dashboard"
    const val REGISTER            = "register"

    fun workerDashboard(id: String)  = "worker_dashboard/$id"
    fun workerProfile(id: String)    = "worker_profile/$id"
    fun workerPublic(id: String)     = "worker_public/$id"
    fun addService(
        workerId: String,
        serviceId: String? = null,
        trade: String = TradeCategory.OTHER.name
    ) = "add_service/$workerId?serviceId=${serviceId ?: ""}&trade=$trade"
}

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    landingViewModel: LandingViewModel = hiltViewModel(),
    authViewModel: AuthViewModel = hiltViewModel()
) {
    val navController = rememberNavController()
    val isDarkTheme by landingViewModel.isDarkTheme.collectAsStateWithLifecycle()
    val isKannada   by landingViewModel.isKannada.collectAsStateWithLifecycle()
    val sessionUserId by authViewModel.sessionUserId.collectAsStateWithLifecycle(null)
    val sessionRole   by authViewModel.sessionRole.collectAsStateWithLifecycle(null)

    val qrLauncher = rememberLauncherForActivityResult(ScanContract()) { result ->
        QrScannerUtil.parseWorkerIdFromScan(result.contents)?.let { wId ->
            navController.navigate(Routes.workerPublic(wId)) { launchSingleTop = true }
        }
    }

    // Auto-navigate on session restore
    LaunchedEffect(sessionUserId, sessionRole) {
        val dest = navController.currentDestination?.route
        val authScreens = listOf(Routes.LANDING, Routes.WORKER_AUTH, Routes.CUSTOMER_AUTH)
        if (sessionUserId != null && sessionRole != null && dest in authScreens) {
            when (sessionRole) {
                UserRole.WORKER   -> navController.navigate(Routes.WORKER_LIST) {
                    popUpTo(Routes.LANDING) { inclusive = true }
                }
                UserRole.CUSTOMER -> navController.navigate(Routes.CUSTOMER_DASHBOARD) {
                    popUpTo(Routes.LANDING) { inclusive = true }
                }
                null -> Unit
            }
        }
    }

    val slideEnter  = slideInHorizontally(tween(300)) { it / 4 } + fadeIn(tween(300))
    val slideExit   = slideOutHorizontally(tween(280)) { -it / 4 } + fadeOut(tween(220))
    val slidePopEnter = slideInHorizontally(tween(300)) { -it / 4 } + fadeIn(tween(300))
    val slidePopExit  = slideOutHorizontally(tween(280)) { it / 4 } + fadeOut(tween(220))
    val fadeEnter   = fadeIn(tween(380)) + slideInVertically(tween(380)) { it / 8 }
    val fadeExit    = fadeOut(tween(280)) + slideOutVertically(tween(280)) { it / 8 }

    NavHost(
        navController       = navController,
        startDestination    = Routes.LANDING,
        modifier            = modifier,
        enterTransition     = { slideEnter },
        exitTransition      = { slideExit },
        popEnterTransition  = { slidePopEnter },
        popExitTransition   = { slidePopExit }
    ) {

        // ── Landing ───────────────────────────────────────────
        composable(Routes.LANDING) {
            LandingScreen(
                isDarkTheme      = isDarkTheme,
                onToggleTheme    = landingViewModel::toggleDarkMode,
                isKannada        = isKannada,
                onToggleLanguage = landingViewModel::toggleLanguage,
                onWorkerEntry    = { navController.navigate(Routes.WORKER_AUTH) },
                onCustomerEntry  = { navController.navigate(Routes.CUSTOMER_AUTH) },
                onScanQr         = { qrLauncher.launch(QrScannerUtil.buildOptions()) }
            )
        }

        // ── Worker Auth ───────────────────────────────────────
        composable(
            route = Routes.WORKER_AUTH,
            enterTransition  = { fadeEnter },
            popExitTransition = { fadeExit }
        ) {
            WorkerAuthScreen(
                onAuthSuccess  = { workerId ->
                    val dest = if (workerId != null) Routes.workerDashboard(workerId)
                               else Routes.WORKER_LIST
                    navController.navigate(dest) {
                        popUpTo(Routes.LANDING) { inclusive = false }
                    }
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // ── Customer Auth ─────────────────────────────────────
        composable(
            route = Routes.CUSTOMER_AUTH,
            enterTransition  = { fadeEnter },
            popExitTransition = { fadeExit }
        ) {
            CustomerAuthScreen(
                onAuthSuccess  = {
                    navController.navigate(Routes.CUSTOMER_DASHBOARD) {
                        popUpTo(Routes.LANDING) { inclusive = false }
                    }
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // ── Worker Dashboard ──────────────────────────────────
        composable(
            route = Routes.WORKER_DASHBOARD,
            arguments = listOf(navArgument("workerId") { type = NavType.StringType })
        ) { back ->
            val workerId = back.arguments?.getString("workerId") ?: return@composable
            WorkerDashboardScreen(
                workerId = workerId,
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Routes.LANDING) { popUpTo(0) { inclusive = true } }
                },
                onNavigateToProfile = { wId ->
                    navController.navigate(Routes.workerProfile(wId))
                }
            )
        }

        // ── Worker List (after login, no linked profile) ──────
        composable(Routes.WORKER_LIST) {
            WorkerListScreen(
                isKannada      = isKannada,
                onWorkerClick  = { id -> navController.navigate(Routes.workerDashboard(id)) },
                onAddWorker    = { navController.navigate(Routes.REGISTER) },
                onNavigateBack = {
                    authViewModel.logout()
                    navController.navigate(Routes.LANDING) { popUpTo(0) { inclusive = true } }
                }
            )
        }

        // ── Worker Profile (private — from dashboard) ─────────
        composable(
            route = Routes.WORKER_PROFILE,
            arguments = listOf(navArgument("workerId") { type = NavType.StringType }),
            deepLinks = listOf(navDeepLink { uriPattern = "kaushalya://worker/{workerId}" })
        ) { back ->
            val workerId = back.arguments?.getString("workerId") ?: return@composable
            WorkerProfileScreen(
                workerId       = workerId,
                onNavigateBack = { navController.popBackStack() },
                onAddService   = { wId -> navController.navigate(Routes.addService(wId)) },
                onEditService  = { sid -> navController.navigate(Routes.addService(workerId, sid)) }
            )
        }

        // ── Worker Public Profile (for customers) ─────────────
        composable(
            route = Routes.WORKER_PUBLIC,
            arguments = listOf(navArgument("workerId") { type = NavType.StringType })
        ) { back ->
            val workerId = back.arguments?.getString("workerId") ?: return@composable
            WorkerPublicProfileScreen(
                workerId       = workerId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // ── Add / Edit Service ────────────────────────────────
        composable(
            route = Routes.ADD_SERVICE,
            arguments = listOf(
                navArgument("workerId")  { type = NavType.StringType },
                navArgument("serviceId") { type = NavType.StringType; defaultValue = "" },
                navArgument("trade")     { type = NavType.StringType; defaultValue = TradeCategory.OTHER.name }
            )
        ) { back ->
            val workerId  = back.arguments?.getString("workerId") ?: return@composable
            val serviceId = back.arguments?.getString("serviceId")?.takeIf { it.isNotBlank() }
            val trade     = runCatching {
                TradeCategory.valueOf(back.arguments?.getString("trade") ?: "OTHER")
            }.getOrDefault(TradeCategory.OTHER)
            AddServiceScreen(
                workerId       = workerId,
                serviceCardId  = serviceId,
                tradeCategory  = trade,
                onNavigateBack = { navController.popBackStack() },
                onSaved        = { navController.popBackStack() }
            )
        }

        // ── Customer Dashboard ────────────────────────────────
        composable(Routes.CUSTOMER_DASHBOARD) {
            CustomerDashboardScreen(
                isDarkTheme  = isDarkTheme,
                onToggleTheme = landingViewModel::toggleDarkMode,
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Routes.LANDING) { popUpTo(0) { inclusive = true } }
                },
                onWorkerClick = { id -> navController.navigate(Routes.workerPublic(id)) },
                onScanQr = { qrLauncher.launch(QrScannerUtil.buildOptions()) }
            )
        }

        // ── Register Worker ───────────────────────────────────
        composable(Routes.REGISTER) {
            RegisterWorkerScreen(
                isKannada      = isKannada,
                onRegistered   = { workerId ->
                    navController.navigate(Routes.workerDashboard(workerId)) {
                        popUpTo(Routes.WORKER_LIST)
                    }
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
