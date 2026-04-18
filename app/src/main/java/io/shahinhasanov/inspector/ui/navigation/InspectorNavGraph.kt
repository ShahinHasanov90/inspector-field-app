package io.shahinhasanov.inspector.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import io.shahinhasanov.inspector.ui.findings.FindingsEditorScreen
import io.shahinhasanov.inspector.ui.inspection.InspectionScreen
import io.shahinhasanov.inspector.ui.queue.QueueScreen
import io.shahinhasanov.inspector.ui.scanner.ScannerScreen

object InspectorRoutes {
    const val Queue = "queue"
    const val Inspection = "inspection/{id}"
    const val Scanner = "scanner"
    const val Findings = "findings/{inspectionId}"

    fun inspection(id: String) = "inspection/$id"
    fun findings(inspectionId: String) = "findings/$inspectionId"
}

const val SCANNED_VALUE_KEY = "scanned_value"

@Composable
fun InspectorNavGraph(navController: NavHostController) {
    NavHost(navController = navController, startDestination = InspectorRoutes.Queue) {

        composable(InspectorRoutes.Queue) {
            QueueScreen(
                onOpen = { id -> navController.navigate(InspectorRoutes.inspection(id)) }
            )
        }

        composable(
            route = InspectorRoutes.Inspection,
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) { backStack ->
            val scanned = navController.currentBackStackEntry
                ?.savedStateHandle
                ?.get<String>(SCANNED_VALUE_KEY)
            LaunchedEffect(scanned) {
                if (scanned != null) {
                    navController.currentBackStackEntry
                        ?.savedStateHandle
                        ?.remove<String>(SCANNED_VALUE_KEY)
                }
            }
            InspectionScreen(
                onScan = { navController.navigate(InspectorRoutes.Scanner) },
                onAddFinding = {
                    val id = backStack.arguments?.getString("id") ?: return@InspectionScreen
                    navController.navigate(InspectorRoutes.findings(id))
                },
                onBack = { navController.popBackStack() },
                scannedValue = scanned
            )
        }

        composable(InspectorRoutes.Scanner) {
            ScannerScreen(
                onResult = { value ->
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set(SCANNED_VALUE_KEY, value)
                    navController.popBackStack()
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = InspectorRoutes.Findings,
            arguments = listOf(navArgument("inspectionId") { type = NavType.StringType })
        ) {
            FindingsEditorScreen(
                onDone = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }
    }
}
