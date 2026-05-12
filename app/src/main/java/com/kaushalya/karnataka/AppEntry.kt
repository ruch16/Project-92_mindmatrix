package com.kaushalya.karnataka

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kaushalya.karnataka.data.DummyDataSeeder
import com.kaushalya.karnataka.ui.navigation.AppNavHost
import com.kaushalya.karnataka.ui.theme.AppLanguage
import com.kaushalya.karnataka.ui.theme.KaushalyaTheme
import com.kaushalya.karnataka.ui.viewmodel.LandingViewModel
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class KaushalyaApp : Application()

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var dummyDataSeeder: DummyDataSeeder

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Seed dummy workers once on first launch (runs in background)
        CoroutineScope(Dispatchers.IO).launch {
            dummyDataSeeder.seedIfNeeded()
        }

        enableEdgeToEdge()
        setContent {
            val vm: LandingViewModel = hiltViewModel()
            val isDark    by vm.isDarkTheme.collectAsStateWithLifecycle()
            val isKannada by vm.isKannada.collectAsStateWithLifecycle()

            KaushalyaTheme(
                darkTheme = isDark,
                language  = AppLanguage(isKannada = isKannada)
            ) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppNavHost()
                }
            }
        }
    }
}
