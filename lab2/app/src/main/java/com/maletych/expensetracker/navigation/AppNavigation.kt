package com.maletych.expensetracker.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.maletych.expensetracker.data.InMemoryExpenseStore
import com.maletych.expensetracker.model.ExpenseCategory
import com.maletych.expensetracker.model.ExpenseStats
import com.maletych.expensetracker.ui.screens.*
import kotlin.reflect.typeOf

private const val ANIM_MS = 350

/** Пункт нижньої навігації (згенеровано AI). */
private data class BottomTab(val label: String, val icon: ImageVector, val route: Any)

private val bottomTabs = listOf(
    BottomTab("Огляд", Icons.Filled.AccountBalanceWallet, HomeRoute),
    BottomTab("Аналітика", Icons.Filled.PieChart, AnalyticsRoute)
)

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination
    val showBottomBar = bottomTabs.any { tab -> destination?.hasRoute(tab.route::class) == true }
    val expenses = InMemoryExpenseStore.expenses

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomTabs.forEach { tab ->
                        NavigationBarItem(
                            selected = destination?.hasRoute(tab.route::class) == true,
                            onClick = {
                                navController.navigate(tab.route) {
                                    // Не накопичуємо копії вкладок у back stack
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = HomeRoute,
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
                // Споживаємо лише нижній відступ (BottomBar), верхній обробляє TopAppBar екрана
                .consumeWindowInsets(PaddingValues(bottom = innerPadding.calculateBottomPadding())),
            // Анімації за замовчуванням: Slide-in справа при переході вперед
            enterTransition = {
                slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(ANIM_MS))
            },
            exitTransition = {
                slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(ANIM_MS))
            },
            popEnterTransition = {
                slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(ANIM_MS))
            },
            popExitTransition = {
                slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(ANIM_MS))
            }
        ) {
            // Вкладки нижньої навігації перемикаються плавним fade
            composable<HomeRoute>(
                enterTransition = { fadeIn(tween(ANIM_MS)) },
                exitTransition = { fadeOut(tween(ANIM_MS)) }
            ) {
                HomeScreen(
                    expenses = expenses,
                    onAddExpense = { navController.navigate(AddExpenseRoute()) },
                    onOpenHistory = { category ->
                        navController.navigate(ExpenseHistoryRoute(category = category?.name))
                    },
                    onExpenseClick = { navController.navigate(ExpenseDetailsRoute(it.toArg())) }
                )
            }

            composable<AnalyticsRoute>(
                enterTransition = { fadeIn(tween(ANIM_MS)) },
                exitTransition = { fadeOut(tween(ANIM_MS)) }
            ) {
                AnalyticsScreen(
                    totals = ExpenseStats.totalsByCategory(ExpenseStats.thisMonth(expenses)),
                    onCategoryClick = { navController.navigate(ExpenseHistoryRoute(it.name)) }
                )
            }

            composable<AddExpenseRoute> { entry ->
                val route: AddExpenseRoute = entry.toRoute()
                AddExpenseScreen(
                    preselectedCategory = ExpenseCategory.fromName(route.preselectedCategory),
                    onSave = { amount, category, note ->
                        InMemoryExpenseStore.add(amount, category, note)
                        navController.popBackStack()
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable<ExpenseHistoryRoute> { entry ->
                val route: ExpenseHistoryRoute = entry.toRoute()
                val category = ExpenseCategory.fromName(route.category)
                ExpenseHistoryScreen(
                    category = category,
                    expenses = expenses.filter { category == null || it.category == category },
                    onExpenseClick = { navController.navigate(ExpenseDetailsRoute(it.toArg())) },
                    onBack = { navController.popBackStack() }
                )
            }

            composable<ExpenseDetailsRoute>(
                typeMap = mapOf(typeOf<ExpenseArg>() to ExpenseArgNavType)
            ) { entry ->
                val route: ExpenseDetailsRoute = entry.toRoute()
                ExpenseDetailsScreen(
                    expense = route.expense.toExpense(),
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
