package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.BpDatabase
import com.example.data.BpRepository
import com.example.data.BpUiEvent
import com.example.data.BpViewModel
import com.example.data.BpViewModelFactory
import com.example.ui.components.BpTopBar
import com.example.ui.navigation.BpNavRoutes
import com.example.ui.navigation.bpBottomNavItems
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.BookingsScreen
import com.example.ui.screens.BusinessScreen
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StoreScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.theme.BPv5Theme
import com.example.ui.theme.LocalBpExtendedColors

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color(0xFF101A2A).toArgb()),
            navigationBarStyle = SystemBarStyle.dark(Color(0xFF101A2A).toArgb())
        )

        val db = BpDatabase.getInstance(applicationContext)
        val repository = BpRepository(db.bpDao())

        setContent {
            val viewModel: BpViewModel = viewModel(factory = BpViewModelFactory(repository))
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            BPv5Theme(darkTheme = uiState.darkTheme) {
                BpAppShell(viewModel = viewModel, uiState = uiState)
            }
        }
    }
}

@Composable
private fun BpAppShell(
    viewModel: BpViewModel,
    uiState: com.example.data.BpUiState
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val ext = LocalBpExtendedColors.current

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: BpNavRoutes.HOME

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is BpUiEvent.ShowMessage -> snackbarHostState.showSnackbar(event.message)
                is BpUiEvent.ShareText -> {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, event.title)
                        putExtra(Intent.EXTRA_TEXT, event.text)
                    }
                    context.startActivity(Intent.createChooser(shareIntent, event.title))
                }
                BpUiEvent.NavigateHome -> navigateToTab(BpNavRoutes.HOME)
            }
        }
    }

    val isSecondaryScreen = currentRoute == BpNavRoutes.STORE || currentRoute == BpNavRoutes.ACCOUNT
    val titleOverride = when (currentRoute) {
        BpNavRoutes.STORE -> stringResource(R.string.store_title)
        BpNavRoutes.ACCOUNT -> stringResource(R.string.account_title)
        else -> null
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                BpTopBar(
                    isAccountActive = uiState.activeAccount != null,
                    onStatusClick = { navController.navigate(BpNavRoutes.ACCOUNT) { launchSingleTop = true } },
                    showBackButton = isSecondaryScreen,
                    onBackClick = { navController.popBackStack() },
                    titleOverride = titleOverride
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = ext.headerBg,
                        tonalElevation = 0.dp,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        bpBottomNavItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = stringResource(item.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(item.labelRes),
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Clip
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag(item.testTag)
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
                if (useRail) {
                    NavigationRail(
                        containerColor = ext.headerBg,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        bpBottomNavItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = stringResource(item.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(item.labelRes),
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = BpNavRoutes.HOME,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        composable(BpNavRoutes.HOME) {
                            HomeScreen(
                                uiState = uiState,
                                onNavigate = { route ->
                                    if (bpBottomNavItems.any { it.route == route }) {
                                        navigateToTab(route)
                                    } else {
                                        navController.navigate(route) { launchSingleTop = true }
                                    }
                                }
                            )
                        }
                        composable(BpNavRoutes.BUSINESS) {
                            BusinessScreen(
                                profile = uiState.businessProfile,
                                productCount = uiState.products.size,
                                onSave = viewModel::saveBusinessProfile,
                                onShare = viewModel::shareBusinessProfile,
                                buildShareText = viewModel::getBusinessShareText,
                                onCopied = {
                                    val msg = "Business details copied to clipboard."
                                    // Trigger snackbar directly via launcher scope or repository event
                                    android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_SHORT).show()
                                },
                                onOpenStore = {
                                    navController.navigate(BpNavRoutes.STORE) { launchSingleTop = true }
                                }
                            )
                        }
                        composable(BpNavRoutes.BOOKINGS) {
                            BookingsScreen(
                                bookings = uiState.bookings,
                                onAddBooking = viewModel::addBooking,
                                onCycleStatus = viewModel::cycleBookingStatus,
                                onDeleteBooking = viewModel::deleteBooking
                            )
                        }
                        composable(BpNavRoutes.STORE) {
                            StoreScreen(
                                products = uiState.products,
                                onAddProduct = viewModel::addProduct,
                                onDeleteProduct = viewModel::deleteProduct,
                                onShareProduct = { product ->
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_SUBJECT, product.name)
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            buildString {
                                                appendLine(product.name)
                                                appendLine(product.price)
                                                if (product.description.isNotBlank()) append(product.description)
                                            }.trim()
                                        )
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, product.name))
                                }
                            )
                        }
                        composable(BpNavRoutes.CHAT) {
                            ChatScreen(
                                posts = uiState.posts,
                                onPublishPost = viewModel::publishPost,
                                onToggleLike = viewModel::togglePostLike,
                                onDeletePost = viewModel::deletePost
                            )
                        }
                        composable(BpNavRoutes.WALLET) {
                            WalletScreen(
                                requests = uiState.walletRequests,
                                onSubmitRequest = viewModel::submitWalletRequest,
                                onDeleteRequest = viewModel::deleteWalletRequest
                            )
                        }
                        composable(BpNavRoutes.ACCOUNT) {
                            AccountScreen(
                                activeAccount = uiState.activeAccount,
                                onRegister = viewModel::registerAccount,
                                onSignIn = viewModel::signInLocal,
                                onSignOut = viewModel::signOut
                            )
                        }
                        composable(BpNavRoutes.SETTINGS) {
                            SettingsScreen(
                                darkTheme = uiState.darkTheme,
                                onToggleTheme = viewModel::toggleTheme,
                                onExportData = viewModel::exportAllData,
                                onClearAllData = viewModel::clearAllDemoData
                            )
                        }
                    }
                }
            }
        }
    }
}
