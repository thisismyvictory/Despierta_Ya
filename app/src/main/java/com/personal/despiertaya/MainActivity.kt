package com.personal.despiertaya

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.personal.despiertaya.ui.editor.AlarmEditorScreen
import com.personal.despiertaya.ui.home.HomeScreen
import com.personal.despiertaya.ui.home.HomeViewModel
import com.personal.despiertaya.ui.settings.SettingsScreen
import com.personal.despiertaya.ui.theme.DespiertaYaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val homeViewModel: HomeViewModel = viewModel()
            val accentPalette by homeViewModel.accentPalette.collectAsState()

            DespiertaYaTheme(accentColor = accentPalette.color) {
                val navController = rememberNavController()

                NavHost(
                    navController = navController,
                    startDestination = "home"
                ) {
                    composable("home") {
                        HomeScreen(
                            viewModel = homeViewModel,
                            onAddAlarm = { navController.navigate("editor/0") },
                            onEditAlarm = { id -> navController.navigate("editor/$id") },
                            onOpenSettings = { navController.navigate("settings") }
                        )
                    }
                    composable(
                        route = "editor/{alarmId}",
                        arguments = listOf(navArgument("alarmId") { type = NavType.LongType })
                    ) { backStackEntry ->
                        val alarmId = backStackEntry.arguments?.getLong("alarmId") ?: 0L
                        AlarmEditorScreen(
                            alarmId = alarmId,
                            viewModel = homeViewModel,
                            onBack = { navController.popBackStack() },
                            onOpenSettings = { navController.navigate("settings") }
                        )
                    }
                    composable("settings") {
                        SettingsScreen(
                            viewModel = homeViewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
