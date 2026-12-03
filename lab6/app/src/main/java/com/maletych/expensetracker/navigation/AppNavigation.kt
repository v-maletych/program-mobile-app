package com.maletych.expensetracker.navigation

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import com.maletych.expensetracker.workers.NotificationHelper
import com.maletych.expensetracker.workers.ReminderScheduler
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
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.maletych.expensetracker.ExpenseTrackerApp
import com.maletych.expensetracker.model.ExpenseCategory
import com.maletych.expensetracker.ui.screens.*
import com.maletych.expensetracker.ui.viewmodel.ExpenseViewModel
import com.maletych.expensetracker.ui.viewmodel.HistoryViewModel
import com.maletych.expensetracker.ui.viewmodel.HomeViewModel
import com.maletych.expensetracker.model.CurrencyConverter
import kotlin.reflect.typeOf

private const val ANIM_MS = 350

/** Пункт нижньої навігації (згенеровано AI). */
private data class BottomTab(val label: String, val icon: ImageVector, val route: Any)

private val bottomTabs = listOf(
    BottomTab("Огляд", Icons.Filled.AccountBalanceWallet, HomeRoute),
    BottomTab("Аналітика", Icons.Filled.PieChart, AnalyticsRoute),
    BottomTab("Курси", Icons.Filled.CurrencyExchange, RatesRoute)
)

@Composable
fun AppNavigation(
    openAddExpenseOnUnlock: Boolean = false,
    expenseViewModel: ExpenseViewModel = viewModel(factory = ExpenseViewModel.Factory),
    homeViewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory)
) {
    val context = LocalContext.current
    val secureStorage = (context.applicationContext as ExpenseTrackerApp)
        .container.secureStorage

    // Android 13+: runtime-запит дозволу POST_NOTIFICATIONS
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* результат не обов'язковий: без дозволу сповіщення просто не показуються */ }
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !NotificationHelper.canNotify(context)
        ) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
    val isCreatePin = remember { !secureStorage.hasPin() }
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination
    val showBottomBar = bottomTabs.any { tab -> destination?.hasRoute(tab.route::class) == true }
    // Lifecycle-aware спостереження за Flow з Room
    val homeState by homeViewModel.uiState.collectAsStateWithLifecycle()
    val rates by homeViewModel.rates.collectAsStateWithLifecycle()
    val sync by homeViewModel.sync.collectAsStateWithLifecycle()
    val monthlyTotals by expenseViewModel.monthlyTotals.collectAsStateWithLifecycle()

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
            startDestination = PinRoute,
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
            composable<PinRoute> {
                PinScreen(
                    isCreateMode = isCreatePin,
                    onSubmit = { pin ->
                        val ok = if (isCreatePin) {
                            secureStorage.savePin(pin); true
                        } else {
                            secureStorage.verifyPin(pin)
                        }
                        if (ok) {
                            navController.navigate(HomeRoute) {
                                popUpTo(PinRoute) { inclusive = true }
                            }
                            // Deep link зі сповіщення: одразу на екран нової витрати
                            if (openAddExpenseOnUnlock) navController.navigate(AddExpenseRoute())
                        }
                        ok
                    }
                )
            }

            // Вкладки нижньої навігації перемикаються плавним fade
            composable<HomeRoute>(
                enterTransition = { fadeIn(tween(ANIM_MS)) },
                exitTransition = { fadeOut(tween(ANIM_MS)) }
            ) {
                HomeScreen(
                    state = homeState,
                    onAddExpense = { navController.navigate(AddExpenseRoute()) },
                    onOpenHistory = { navController.navigate(ExpenseHistoryRoute()) },
                    onExpenseClick = { navController.navigate(ExpenseDetailsRoute(it.toArg())) },
                    onRefresh = homeViewModel::refreshRates,
                    onBudgetChange = homeViewModel::setMonthlyBudget,
                    extraActions = {
                        // Тестова кнопка: OneTimeWorkRequest -> сповіщення
                        IconButton(onClick = { ReminderScheduler.runNow(context) }) {
                            Icon(Icons.Filled.NotificationsActive, contentDescription = "Тестове нагадування")
                        }
                    }
                )
            }

            composable<AnalyticsRoute>(
                enterTransition = { fadeIn(tween(ANIM_MS)) },
                exitTransition = { fadeOut(tween(ANIM_MS)) }
            ) {
                AnalyticsScreen(
                    totals = monthlyTotals,
                    onCategoryClick = { navController.navigate(ExpenseHistoryRoute(it.name)) }
                )
            }

            composable<RatesRoute>(
                enterTransition = { fadeIn(tween(ANIM_MS)) },
                exitTransition = { fadeOut(tween(ANIM_MS)) }
            ) {
                RatesScreen(rates = rates, sync = sync, onRefresh = homeViewModel::refreshRates)
            }

            composable<AddExpenseRoute> { entry ->
                val route: AddExpenseRoute = entry.toRoute()
                AddExpenseScreen(
                    preselectedCategory = ExpenseCategory.fromName(route.preselectedCategory),
                    rates = CurrencyConverter.ratesMap(rates),
                    onSave = { amountUah, category, note, currency, original ->
                        expenseViewModel.addExpense(amountUah, category, note, currency, original)
                        navController.popBackStack()
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable<ExpenseHistoryRoute> { entry ->
                val route: ExpenseHistoryRoute = entry.toRoute()
                val category = ExpenseCategory.fromName(route.category)
                // ViewModel прив'язана до цього запису back stack (свій фільтр і сторінки)
                val historyViewModel: HistoryViewModel =
                    viewModel(factory = HistoryViewModel.factory(category))
                val historyState by historyViewModel.state.collectAsStateWithLifecycle()
                ExpenseHistoryScreen(
                    category = category,
                    state = historyState,
                    onLoadMore = historyViewModel::loadNextPage,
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
