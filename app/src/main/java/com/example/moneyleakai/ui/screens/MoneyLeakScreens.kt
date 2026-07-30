package com.example.moneyleakai.ui.screens

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.moneyleakai.feature.auth.presentation.LoginScreen
import com.example.moneyleakai.feature.auth.presentation.LoginViewModel
import com.example.moneyleakai.feature.budget.presentation.AddBudgetScreen
import com.example.moneyleakai.feature.budget.presentation.BudgetScreen
import com.example.moneyleakai.feature.category.presentation.CategoryListScreen
import com.example.moneyleakai.feature.dashboard.presentation.DashboardScreen
import com.example.moneyleakai.feature.expense.presentation.AddExpenseScreen
import com.example.moneyleakai.feature.expense.presentation.ExpenseListScreen
import com.example.moneyleakai.feature.insight.presentation.MonthlyInsightScreen
import com.example.moneyleakai.feature.privacy.presentation.PrivacyControlsScreen
import com.example.moneyleakai.feature.settings.presentation.SettingsScreen
import com.example.moneyleakai.ui.components.MoneyLeakCard
import com.example.moneyleakai.ui.components.ProfileAvatar
import com.example.moneyleakai.ui.theme.MotionTokens
import com.example.moneyleakai.ui.theme.spacing

/**
 * Top-level navigation destinations. [showInBottomBar] doubles as "is this a top-level tab" -
 * only tab destinations get the bottom nav bar and the branded top bar; everything else (forms,
 * detail screens) gets a contextual back-arrow top bar instead, so a full-screen "Add expense"
 * form no longer awkwardly shows five bottom tabs underneath it (a bug in the previous version).
 */
enum class MoneyLeakDestination(
    val route: String,
    val title: String,
    val shortLabel: String,
    val icon: ImageVector,
    val showInBottomBar: Boolean = true
) {
    Login("login", "Welcome", "Login", Icons.Filled.Home, showInBottomBar = false),
    Dashboard("dashboard", "Home", "Home", Icons.Filled.Home),
    AddExpense("add_expense", "Add expense", "Add", Icons.AutoMirrored.Filled.ReceiptLong, showInBottomBar = false),
    EditExpense("edit_expense/{expenseId}", "Edit expense", "Add", Icons.AutoMirrored.Filled.ReceiptLong, showInBottomBar = false),
    ExpenseList("expense_list", "Transactions", "Activity", Icons.AutoMirrored.Filled.ReceiptLong),
    Budget("budget", "Budget", "Budget", Icons.Filled.AccountBalanceWallet),
    AddBudget("add_budget", "Create budget", "Budget", Icons.Filled.AccountBalanceWallet, showInBottomBar = false),
    CategoryList("category_list", "Categories", "Categories", Icons.Filled.AccountBalanceWallet, showInBottomBar = false),
    MonthlyInsight("monthly_insight", "Insights", "Insights", Icons.Filled.Insights),
    Settings("settings", "Settings", "Settings", Icons.Filled.Settings),
    PrivacyControls("privacy_controls", "Privacy and data", "Privacy", Icons.Filled.Settings, showInBottomBar = false)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoneyLeakApp(
    sessionViewModel: LoginViewModel = hiltViewModel()
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val sessionUiState by sessionViewModel.uiState.collectAsStateWithLifecycle()
    val destination = MoneyLeakDestination.entries.firstOrNull { it.route == currentRoute?.substringBefore("?") }
    val isTopLevelDestination = destination?.showInBottomBar == true

    // Deleting/losing the local profile mid-session drops the user straight back to Login.
    LaunchedEffect(sessionUiState.isSignedIn, currentRoute) {
        if (!sessionUiState.isSignedIn &&
            currentRoute != null &&
            currentRoute != MoneyLeakDestination.Login.route
        ) {
            navController.navigate(MoneyLeakDestination.Login.route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    inclusive = true
                }
                launchSingleTop = true
            }
        }
    }

    Scaffold(
        topBar = {
            when {
                destination == null || destination == MoneyLeakDestination.Login -> Unit
                isTopLevelDestination -> MoneyLeakTopBar(
                    title = destination.title,
                    profileName = sessionUiState.settings.name,
                    profilePhotoPath = sessionUiState.settings.profilePhotoUri
                )
                else -> MoneyLeakDetailTopBar(
                    title = destination.title,
                    onBackClick = { navController.popBackStack() }
                )
            }
        },
        bottomBar = {
            if (isTopLevelDestination) {
                MoneyLeakBottomBar(
                    currentDestination = destination,
                    onDestinationSelected = { item ->
                        navController.navigate(item.route) {
                            popUpTo(MoneyLeakDestination.Dashboard.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
        ) {
            NavHost(
                navController = navController,
                startDestination = MoneyLeakDestination.Login.route,
                enterTransition = { moneyLeakEnterTransition() },
                exitTransition = { moneyLeakExitTransition() },
                popEnterTransition = { moneyLeakPopEnterTransition() },
                popExitTransition = { moneyLeakPopExitTransition() }
            ) {
                composable(MoneyLeakDestination.Login.route) {
                    LoginScreen(
                        onSignedIn = {
                            navController.navigate(MoneyLeakDestination.Dashboard.route) {
                                popUpTo(MoneyLeakDestination.Login.route) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    )
                }
                composable(MoneyLeakDestination.Dashboard.route) {
                    DashboardScreen(
                        onCategoryClick = { category ->
                            val encoded = java.net.URLEncoder.encode(category, "UTF-8")
                            navController.navigate("expense_list?category=$encoded")
                        }
                    )
                }
                composable(MoneyLeakDestination.AddExpense.route) {
                    AddExpenseScreen(
                        onExpenseSaved = {
                            navController.navigate(MoneyLeakDestination.ExpenseList.route) {
                                popUpTo(MoneyLeakDestination.AddExpense.route) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    )
                }
                composable(MoneyLeakDestination.EditExpense.route) {
                    AddExpenseScreen(onExpenseSaved = { navController.popBackStack() })
                }
                composable(
                    route = "expense_list?category={category}",
                    arguments = listOf(
                        navArgument("category") {
                            type = NavType.StringType
                            nullable = true
                            defaultValue = null
                        }
                    )
                ) {
                    ExpenseListScreen(
                        onAddExpenseClick = { navController.navigate(MoneyLeakDestination.AddExpense.route) },
                        onEditExpenseClick = { expenseId -> navController.navigate("edit_expense/$expenseId") }
                    )
                }
                composable(MoneyLeakDestination.Budget.route) {
                    BudgetScreen(
                        onAddBudgetClick = { navController.navigate(MoneyLeakDestination.AddBudget.route) },
                        onCategoryListClick = { navController.navigate(MoneyLeakDestination.CategoryList.route) }
                    )
                }
                composable(MoneyLeakDestination.AddBudget.route) {
                    AddBudgetScreen(onBudgetSaved = { navController.popBackStack() })
                }
                composable(MoneyLeakDestination.CategoryList.route) { CategoryListScreen() }
                composable(MoneyLeakDestination.MonthlyInsight.route) { MonthlyInsightScreen() }
                composable(MoneyLeakDestination.Settings.route) {
                    SettingsScreen(
                        onManageCategoriesClick = { navController.navigate(MoneyLeakDestination.CategoryList.route) },
                        onPrivacyControlsClick = { navController.navigate(MoneyLeakDestination.PrivacyControls.route) }
                    )
                }
                composable(MoneyLeakDestination.PrivacyControls.route) {
                    PrivacyControlsScreen()
                }
            }
        }
    }
}

/** Subtle cross-fade + slide, matching M3 "shared axis" guidance for forward navigation. */
private fun AnimatedContentTransitionScope<NavBackStackEntry>.moneyLeakEnterTransition() =
    fadeIn(tween(MotionTokens.DURATION_MEDIUM)) +
        slideIntoContainer(
            towards = AnimatedContentTransitionScope.SlideDirection.Start,
            animationSpec = tween(MotionTokens.DURATION_MEDIUM, easing = MotionTokens.EmphasizedEasing),
            initialOffset = { fullWidth -> fullWidth / 8 }
        )

private fun AnimatedContentTransitionScope<NavBackStackEntry>.moneyLeakExitTransition() =
    fadeOut(tween(MotionTokens.DURATION_SHORT))

private fun AnimatedContentTransitionScope<NavBackStackEntry>.moneyLeakPopEnterTransition() =
    fadeIn(tween(MotionTokens.DURATION_MEDIUM))

private fun AnimatedContentTransitionScope<NavBackStackEntry>.moneyLeakPopExitTransition() =
    fadeOut(tween(MotionTokens.DURATION_SHORT)) +
        slideOutOfContainer(
            towards = AnimatedContentTransitionScope.SlideDirection.End,
            animationSpec = tween(MotionTokens.DURATION_SHORT),
            targetOffset = { fullWidth -> fullWidth / 8 }
        )

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MoneyLeakTopBar(title: String, profileName: String, profilePhotoPath: String?) {
    TopAppBar(
        title = {
            Text(text = title, fontWeight = FontWeight.Bold)
        },
        actions = {
            ProfileAvatar(
                profileName = profileName,
                photoPath = profilePhotoPath,
                size = 34,
                modifier = Modifier.padding(end = MaterialTheme.spacing.sm)
            )
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            scrolledContainerColor = MaterialTheme.colorScheme.surface
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MoneyLeakDetailTopBar(title: String, onBackClick: () -> Unit) {
    TopAppBar(
        title = { Text(text = title, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        navigationIcon = {
            IconButton(onClick = onBackClick) {
                Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
    )
}

@Composable
private fun MoneyLeakBottomBar(
    currentDestination: MoneyLeakDestination?,
    onDestinationSelected: (MoneyLeakDestination) -> Unit
) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
        MoneyLeakDestination.entries.filter { it.showInBottomBar }.forEach { item ->
            NavigationBarItem(
                selected = item == currentDestination,
                onClick = { onDestinationSelected(item) },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.title,
                        modifier = Modifier.size(22.dp)
                    )
                },
                label = {
                    Text(text = item.shortLabel, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            )
        }
    }
}

