package com.rabia.bitkisagligi

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rabia.bitkisagligi.ui.PlantViewModel
import com.rabia.bitkisagligi.ui.Screen
import com.rabia.bitkisagligi.ui.screens.AddPlantScreen
import com.rabia.bitkisagligi.ui.screens.DashboardScreen
import com.rabia.bitkisagligi.ui.screens.PlantDetailScreen
import com.rabia.bitkisagligi.ui.theme.BitkiSagligiTheme
import com.rabia.bitkisagligi.work.Notifications
import com.rabia.bitkisagligi.work.WateringWorker

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        Notifications.createChannel(this)
        WateringWorker.schedulePeriodic(this)   // 15 dk'da bir arka plan kontrolü

        setContent {
            BitkiSagligiTheme {
                NotificationPermissionRequest()
                BitkiApp()
            }
        }
    }
}

@Composable
private fun NotificationPermissionRequest() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* izin verilmezse bildirim gösterilmez, uygulama çalışmaya devam eder */ }
    LaunchedEffect(Unit) { launcher.launch(Manifest.permission.POST_NOTIFICATIONS) }
}

@Composable
fun BitkiApp(vm: PlantViewModel = viewModel()) {
    val screen by vm.screen.collectAsState()
    val plants by vm.plants.collectAsState()
    val analysis by vm.analysis.collectAsState()

    // Ana ekran dışındayken geri tuşu ana ekrana döner
    BackHandler(enabled = screen != Screen.Dashboard) { vm.open(Screen.Dashboard) }

    when (val s = screen) {
        Screen.Dashboard -> DashboardScreen(
            plants = plants,
            onPlantClick = { vm.open(Screen.Detail(it.id)) },
            onAddClick = { vm.open(Screen.AddPlant) },
            onCheckReminders = { vm.checkRemindersNow() }
        )

        Screen.AddPlant -> AddPlantScreen(
            onSave = { name, species, interval -> vm.addPlant(name, species, interval) },
            onBack = { vm.open(Screen.Dashboard) }
        )

        is Screen.Detail -> {
            val plantFlow = remember(s.plantId) { vm.plant(s.plantId) }
            val checksFlow = remember(s.plantId) { vm.checks(s.plantId) }
            val plant by plantFlow.collectAsState(initial = null)
            val checks by checksFlow.collectAsState(initial = emptyList())
            plant?.let { p ->
                PlantDetailScreen(
                    plant = p,
                    checks = checks,
                    analysis = analysis,
                    onAnalyze = { bitmap -> vm.analyze(p, bitmap) },
                    onWater = { vm.water(p) },
                    onDelete = { vm.delete(p) },
                    onBack = { vm.open(Screen.Dashboard) }
                )
            }
        }
    }
}
