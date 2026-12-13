package com.medlabel.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.room.Room
import com.medlabel.app.Graph
import com.medlabel.app.data.AppDatabase

sealed class Screen(val route: String) {
    object Schedule : Screen("schedule")
    object Scanner : Screen("scanner")
}

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()
    val context = LocalContext.current.applicationContext
    val database = remember {
        Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "medlabel.db"
        ).build()
    }
    val scheduleViewModel: ScheduleViewModel = viewModel(
        factory = ScheduleViewModel.factory(dao = Graph.database.medicationsDao())
    )

    NavHost(navController = navController, startDestination = Screen.Schedule.route) {
        composable(Screen.Schedule.route) {
            ScheduleRoute(
                viewModel = scheduleViewModel,
                onNavigateToScanner = { navController.navigate(Screen.Scanner.route) }
            )
        }
        composable(Screen.Scanner.route) {
            ScannerScreen(
                onNavigateBack = { navController.popBackStack() },
                onMedicationSaved = { newEntry ->
                    scheduleViewModel.addMedication(
                        medicationName = newEntry.medicationName,
                        dosage = newEntry.dosage,
                        scheduledTime = newEntry.instructions
                    )
                    navController.popBackStack()
                }
            )
        }
    }
}