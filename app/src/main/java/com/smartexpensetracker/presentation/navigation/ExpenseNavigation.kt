package com.smartexpensetracker.presentation.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.smartexpensetracker.presentation.screens.entry.ExpenseEntryScreen
import com.smartexpensetracker.presentation.screens.list.ExpenseListScreen
import com.smartexpensetracker.presentation.screens.reports.ExpenseReportScreen

/**
 * Main navigation component for the Expense Tracker app
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseNavigation() {
    val navController = rememberNavController()
    
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Smart Expense Tracker") }
            )
        },
        bottomBar = {
            ExpenseBottomNavigation(
                navController = navController,
                onNavigateToRoute = { route ->
                    navController.navigate(route) {
                        // Pop up to the start destination of the graph to
                        // avoid building up a large stack of destinations
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        // Avoid multiple copies of the same destination when
                        // reselecting the same item
                        launchSingleTop = true
                        // Restore state when reselecting a previously selected item
                        restoreState = true
                    }
                }
            )
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.ExpenseEntry.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.ExpenseEntry.route) {
                ExpenseEntryScreen()
            }
            
            composable(Screen.ExpenseList.route) {
                ExpenseListScreen(
                    onEditExpense = { expense ->
                        // Navigate to entry screen with expense data
                        navController.navigate(Screen.ExpenseEntry.route)
                    }
                )
            }
            
            composable(Screen.ExpenseReports.route) {
                ExpenseReportScreen()
            }
        }
    }
}

@Composable
private fun ExpenseBottomNavigation(
    navController: androidx.navigation.NavController,
    onNavigateToRoute: (String) -> Unit
) {
    val screens = listOf(
        Screen.ExpenseEntry,
        Screen.ExpenseList,
        Screen.ExpenseReports
    )
    
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    
    NavigationBar {
        screens.forEach { screen ->
            NavigationBarItem(
                icon = { 
                    Icon(
                        imageVector = screen.icon,
                        contentDescription = screen.label
                    ) 
                },
                label = { Text(screen.label) },
                selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                onClick = { onNavigateToRoute(screen.route) }
            )
        }
    }
}

@Composable
private fun ReportsPlaceholderScreen() {
    // Placeholder for reports screen - we'll implement this later
    androidx.compose.foundation.layout.Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = androidx.compose.ui.Alignment.Center
    ) {
        androidx.compose.foundation.layout.Column(
            horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
        ) {
            Text(
                text = "📊",
                style = MaterialTheme.typography.displayLarge
            )
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Reports Screen",
                style = MaterialTheme.typography.headlineSmall
            )
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Coming soon...",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Sealed class representing different screens in the app
 */
sealed class Screen(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    object ExpenseEntry : Screen("expense_entry", "Add", Icons.Default.Add)
    object ExpenseList : Screen("expense_list", "List", Icons.AutoMirrored.Filled.List)
    object ExpenseReports : Screen("expense_reports", "Reports", Icons.Default.Analytics)
}
