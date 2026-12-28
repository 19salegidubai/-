package com.example.ui.navigation

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.ShoppingBasket
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.ShoppingBasket
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.domain.model.Basket
import com.example.domain.model.BasketItem
import com.example.domain.model.Expense
import com.example.domain.model.ThemeMode
import com.example.ui.localization.AppStrings
import com.example.ui.localization.stringsFor
import com.example.ui.screens.BasketDetailScreen
import com.example.ui.screens.BasketFormSheet
import com.example.ui.screens.BasketItemFormSheet
import com.example.ui.screens.BasketsScreen
import com.example.ui.screens.ExpenseFormSheet
import com.example.ui.screens.ExpensesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PinLockScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.SetBudgetDialog
import com.example.ui.screens.SetupPinDialog
import com.example.ui.screens.SubscriptionSheet
import com.example.ui.theme.SabadchiTheme
import com.example.ui.viewmodel.SabadchiViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

object SabadchiRoutes {
    const val HOME = "home"
    const val BASKETS = "baskets"
    const val BASKET_DETAIL = "basket_detail/{basketId}"
    const val EXPENSES = "expenses"
    const val REPORTS = "reports"
    const val PROFILE = "profile"

    fun basketDetail(id: Long): String = "basket_detail/$id"
}

private data class NavDestination(
    val route: String,
    val label: (AppStrings) -> String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val topDestinations = listOf(
    NavDestination(
        route = SabadchiRoutes.HOME,
        label = { it.navHome },
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_home"
    ),
    NavDestination(
        route = SabadchiRoutes.BASKETS,
        label = { it.navBaskets },
        selectedIcon = Icons.Rounded.ShoppingBasket,
        unselectedIcon = Icons.Outlined.ShoppingBasket,
        testTag = "nav_baskets"
    ),
    NavDestination(
        route = SabadchiRoutes.EXPENSES,
        label = { it.navExpenses },
        selectedIcon = Icons.Rounded.ReceiptLong,
        unselectedIcon = Icons.Outlined.ReceiptLong,
        testTag = "nav_expenses"
    ),
    NavDestination(
        route = SabadchiRoutes.REPORTS,
        label = { it.navReports },
        selectedIcon = Icons.Rounded.BarChart,
        unselectedIcon = Icons.Outlined.BarChart,
        testTag = "nav_reports"
    ),
    NavDestination(
        route = SabadchiRoutes.PROFILE,
        label = { it.navProfile },
        selectedIcon = Icons.Rounded.Person,
        unselectedIcon = Icons.Outlined.Person,
        testTag = "nav_profile"
    )
)

@Composable
fun SabadchiApp(viewModel: SabadchiViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val pinError by viewModel.pinError.collectAsStateWithLifecycle()
    val settings = uiState.settings
    val s = stringsFor(settings.language)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val darkTheme = when (settings.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val layoutDirection = if (settings.language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    // Modal sheets & dialog states
    var showBasketForm by remember { mutableStateOf(false) }
    var editingBasket by remember { mutableStateOf<Basket?>(null) }

    var activeBasketIdForNewItem by remember { mutableStateOf<Long?>(null) }
    var editingBasketItem by remember { mutableStateOf<BasketItem?>(null) }

    var showExpenseForm by remember { mutableStateOf(false) }
    var editingExpense by remember { mutableStateOf<Expense?>(null) }

    var showBudgetDialog by remember { mutableStateOf(false) }
    var showSetupPinDialog by remember { mutableStateOf(false) }
    var showSubscriptionSheet by remember { mutableStateOf(false) }

    // SAF JSON Backup / Restore Launchers (zero broad storage permissions)
    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val success = withContext(Dispatchers.IO) {
                    runCatching {
                        val json = viewModel.buildBackupJson()
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(json.toByteArray(Charsets.UTF_8))
                        } ?: error("Output stream null")
                    }.isSuccess
                }
                viewModel.notifyBackupExportResult(success)
            }
        }
    }

    val importBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val json = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)
                            ?.use { it.readText() }
                    }.getOrNull()
                }
                if (json != null) {
                    viewModel.importBackupJson(json)
                } else {
                    viewModel.notifyBackupExportResult(false)
                }
            }
        }
    }

    // Collect toast/snackbar notifications
    LaunchedEffect(viewModel) {
        viewModel.toastMessage.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    fun shareText(text: String, chooserTitle: String) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, text)
            type = "text/plain"
        }
        val chooser = Intent.createChooser(sendIntent, chooserTitle)
        runCatching { context.startActivity(chooser) }
    }

    SabadchiTheme(darkTheme = darkTheme) {
        CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
                return@CompositionLocalProvider
            }

            if (settings.pinLockEnabled && !uiState.isUnlocked) {
                PinLockScreen(
                    language = settings.language,
                    hasError = pinError,
                    onPinEntered = { viewModel.verifyPin(it) },
                    onClearError = { viewModel.clearPinError() }
                )
                return@CompositionLocalProvider
            }

            val navController = rememberNavController()
            val backStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = backStackEntry?.destination?.route
            val showTopBarNav = currentRoute in topDestinations.map { it.route }

            fun navigateToTab(route: String) {
                navController.navigate(route) {
                    popUpTo(SabadchiRoutes.HOME) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useRail = maxWidth >= 600.dp

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = MaterialTheme.colorScheme.background,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    bottomBar = {
                        if (showTopBarNav && !useRail) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                tonalElevation = 4.dp
                            ) {
                                topDestinations.forEach { dest ->
                                    val selected = currentRoute == dest.route
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateToTab(dest.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = dest.label(s)
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = dest.label(s),
                                                style = MaterialTheme.typography.labelSmall,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                        ),
                                        modifier = Modifier.testTag(dest.testTag)
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (showTopBarNav && useRail) {
                            NavigationRail(
                                containerColor = MaterialTheme.colorScheme.surface
                            ) {
                                topDestinations.forEach { dest ->
                                    val selected = currentRoute == dest.route
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { navigateToTab(dest.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = dest.label(s)
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = dest.label(s),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                        ),
                                        modifier = Modifier.testTag(dest.testTag)
                                    )
                                }
                            }
                        }

                        NavHost(
                            navController = navController,
                            startDestination = SabadchiRoutes.HOME,
                            modifier = Modifier.weight(1f)
                        ) {
                            composable(SabadchiRoutes.HOME) {
                                HomeScreen(
                                    uiState = uiState,
                                    onCreateBasketClick = {
                                        editingBasket = null
                                        showBasketForm = true
                                    },
                                    onAddExpenseClick = {
                                        editingExpense = null
                                        showExpenseForm = true
                                    },
                                    onEditBudgetClick = { showBudgetDialog = true },
                                    onOpenBasket = { basketId ->
                                        navController.navigate(SabadchiRoutes.basketDetail(basketId))
                                    },
                                    onNavigateToBaskets = { navigateToTab(SabadchiRoutes.BASKETS) },
                                    onNavigateToReports = { navigateToTab(SabadchiRoutes.REPORTS) },
                                    onDismissOnboarding = { viewModel.dismissOnboarding() }
                                )
                            }

                            composable(SabadchiRoutes.BASKETS) {
                                BasketsScreen(
                                    uiState = uiState,
                                    onCreateBasketClick = {
                                        editingBasket = null
                                        showBasketForm = true
                                    },
                                    onEditBasketClick = { basket ->
                                        editingBasket = basket
                                        showBasketForm = true
                                    },
                                    onOpenBasket = { basketId ->
                                        navController.navigate(SabadchiRoutes.basketDetail(basketId))
                                    },
                                    onDuplicateBasket = { viewModel.duplicateBasket(it) },
                                    onShareBasket = { summary ->
                                        shareText(
                                            viewModel.buildShareBasketText(summary),
                                            s.shareBasketTitle
                                        )
                                    },
                                    onDeleteBasket = { viewModel.deleteBasket(it) }
                                )
                            }

                            composable(
                                route = SabadchiRoutes.BASKET_DETAIL,
                                arguments = listOf(navArgument("basketId") { type = NavType.LongType })
                            ) { entry ->
                                val basketId = entry.arguments?.getLong("basketId") ?: 0L
                                BasketDetailScreen(
                                    basketId = basketId,
                                    uiState = uiState,
                                    onBack = { navController.popBackStack() },
                                    onAddItemClick = { id ->
                                        editingBasketItem = null
                                        activeBasketIdForNewItem = id
                                    },
                                    onEditItemClick = { item ->
                                        activeBasketIdForNewItem = item.basketId
                                        editingBasketItem = item
                                    },
                                    onEditBasketClick = { basket ->
                                        editingBasket = basket
                                        showBasketForm = true
                                    },
                                    onTogglePurchased = { bId, iId, purchased ->
                                        viewModel.toggleBasketItemPurchased(bId, iId, purchased)
                                    },
                                    onDeleteItem = { bId, iId ->
                                        viewModel.deleteBasketItem(bId, iId)
                                    },
                                    onDeleteBasket = { bId ->
                                        viewModel.deleteBasket(bId) {
                                            navController.popBackStack()
                                        }
                                    },
                                    onDuplicateBasket = { viewModel.duplicateBasket(it) },
                                    onShareBasket = { summary ->
                                        shareText(
                                            viewModel.buildShareBasketText(summary),
                                            s.shareBasketTitle
                                        )
                                    },
                                    onLogAsExpense = { viewModel.logBasketAsExpense(it) }
                                )
                            }

                            composable(SabadchiRoutes.EXPENSES) {
                                ExpensesScreen(
                                    uiState = uiState,
                                    onAddExpenseClick = {
                                        editingExpense = null
                                        showExpenseForm = true
                                    },
                                    onEditExpenseClick = { expense ->
                                        editingExpense = expense
                                        showExpenseForm = true
                                    },
                                    onDeleteExpense = { viewModel.deleteExpense(it) }
                                )
                            }

                            composable(SabadchiRoutes.REPORTS) {
                                ReportsScreen(
                                    uiState = uiState,
                                    onSelectMonth = { viewModel.selectReportMonth(it) },
                                    onAddExpenseClick = {
                                        editingExpense = null
                                        showExpenseForm = true
                                    },
                                    onOpenSubscription = { showSubscriptionSheet = true }
                                )
                            }

                            composable(SabadchiRoutes.PROFILE) {
                                ProfileScreen(
                                    uiState = uiState,
                                    onLanguageChange = { viewModel.setLanguage(it) },
                                    onThemeChange = { viewModel.setThemeMode(it) },
                                    onCurrencyChange = { viewModel.setCurrencyUnit(it) },
                                    onBudgetAlertToggle = { viewModel.setBudgetAlertEnabled(it) },
                                    onShoppingReminderToggle = { viewModel.setShoppingReminderEnabled(it) },
                                    onExportBackupClick = {
                                        exportBackupLauncher.launch("sabadchi_backup.json")
                                    },
                                    onImportBackupClick = {
                                        importBackupLauncher.launch(arrayOf("application/json", "*/*"))
                                    },
                                    onTogglePinClick = { enable ->
                                        if (enable) {
                                            showSetupPinDialog = true
                                        } else {
                                            viewModel.disablePin()
                                        }
                                    },
                                    onChangePinClick = { showSetupPinDialog = true },
                                    onOpenSubscription = { showSubscriptionSheet = true }
                                )
                            }
                        }
                    }
                }
            }

            // Sheets & Dialogs
            if (showBasketForm) {
                BasketFormSheet(
                    existingBasket = editingBasket,
                    currencyUnit = settings.currencyUnit,
                    language = settings.language,
                    onSave = { name, store, note, estBudget ->
                        val existing = editingBasket
                        if (existing == null) {
                            viewModel.createBasket(name, store, note, estBudget) { newId ->
                                navController.navigate(SabadchiRoutes.basketDetail(newId))
                            }
                        } else {
                            viewModel.updateBasket(
                                existing.copy(
                                    name = name,
                                    storeName = store,
                                    note = note,
                                    estimatedBudgetToman = estBudget
                                )
                            )
                        }
                        showBasketForm = false
                        editingBasket = null
                    },
                    onDismiss = {
                        showBasketForm = false
                        editingBasket = null
                    }
                )
            }

            val basketIdForItem = activeBasketIdForNewItem
            if (basketIdForItem != null) {
                BasketItemFormSheet(
                    existingItem = editingBasketItem,
                    currencyUnit = settings.currencyUnit,
                    language = settings.language,
                    onSave = { name, qty, unitPrice ->
                        val existing = editingBasketItem
                        if (existing == null) {
                            viewModel.addBasketItem(basketIdForItem, name, qty, unitPrice)
                        } else {
                            viewModel.updateBasketItem(
                                existing.copy(
                                    name = name,
                                    quantity = qty,
                                    unitPriceToman = unitPrice
                                )
                            )
                        }
                        activeBasketIdForNewItem = null
                        editingBasketItem = null
                    },
                    onDismiss = {
                        activeBasketIdForNewItem = null
                        editingBasketItem = null
                    }
                )
            }

            if (showExpenseForm) {
                ExpenseFormSheet(
                    existingExpense = editingExpense,
                    currencyUnit = settings.currencyUnit,
                    language = settings.language,
                    onSave = { title, amountToman, cat, dateMs, note ->
                        val existing = editingExpense
                        if (existing == null) {
                            viewModel.addExpense(title, amountToman, cat, dateMs, note)
                        } else {
                            viewModel.updateExpense(
                                existing.copy(
                                    title = title,
                                    amountToman = amountToman,
                                    category = cat,
                                    dateMillis = dateMs,
                                    note = note
                                )
                            )
                        }
                        showExpenseForm = false
                        editingExpense = null
                    },
                    onDismiss = {
                        showExpenseForm = false
                        editingExpense = null
                    }
                )
            }

            if (showBudgetDialog) {
                SetBudgetDialog(
                    currentBudgetToman = settings.monthlyBudgetToman,
                    currencyUnit = settings.currencyUnit,
                    language = settings.language,
                    onSave = { amountToman ->
                        viewModel.setMonthlyBudgetToman(amountToman)
                        showBudgetDialog = false
                    },
                    onDismiss = { showBudgetDialog = false }
                )
            }

            if (showSetupPinDialog) {
                SetupPinDialog(
                    language = settings.language,
                    onSavePin = { pin ->
                        viewModel.setPin(pin)
                        showSetupPinDialog = false
                    },
                    onDismiss = { showSetupPinDialog = false }
                )
            }

            if (showSubscriptionSheet) {
                SubscriptionSheet(
                    isPremium = settings.isPremium,
                    language = settings.language,
                    onSetPremium = { enabled ->
                        viewModel.setPremium(enabled)
                        showSubscriptionSheet = false
                    },
                    onDismiss = { showSubscriptionSheet = false }
                )
            }
        }
    }
}
