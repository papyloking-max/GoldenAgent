package com.goldenagent.app.presentation.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.goldenagent.app.presentation.screens.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    Scaffold(
        bottomBar = {
            val currentRoute = navController.currentBackStackEntryFlow.collectAsState(initial = null).value?.destination?.route
            if (currentRoute != Routes.Splash && currentRoute != Routes.Login) {
                NavigationBar {
                    listOf(
                        Routes.Dashboard to "Home",
                        Routes.Chat to "Chat",
                        Routes.Workspace to "Workspace",
                        Routes.Terminal to "Terminal",
                        Routes.Settings to "Settings"
                    ).forEach { (route, label) ->
                        NavigationBarItem(
                            selected = currentRoute == route,
                            onClick = { if (currentRoute != route) navController.navigate(route) { launchSingleTop = true } },
                            icon = {},
                            label = { Text(label) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(navController, startDestination = Routes.Splash, modifier = Modifier.padding(padding)) {
            composable(Routes.Splash) { SplashScreen { navController.navigate(Routes.Dashboard) { popUpTo(Routes.Splash) { inclusive = true } } } }
            composable(Routes.Login) { LoginScreen { navController.navigate(Routes.Dashboard) } }
            composable(Routes.Dashboard) { DashboardScreen(navController) }
            composable(Routes.Chat) { ChatScreen() }
            composable(Routes.Workspace) { WorkspaceScreen() }
            composable(Routes.Terminal) { TerminalScreen() }
            composable(Routes.Github) { GithubScreen() }
            composable(Routes.Models) { ModelsScreen() }
            composable(Routes.Plugins) { PluginsScreen() }
            composable(Routes.Mcp) { McpScreen() }
            composable(Routes.Memory) { MemoryScreen() }
            composable(Routes.Settings) { SettingsScreen(navController) }
            composable(Routes.Logs) { LogsScreen() }
            composable(Routes.Downloads) { DownloadsScreen() }
        }
    }
}
