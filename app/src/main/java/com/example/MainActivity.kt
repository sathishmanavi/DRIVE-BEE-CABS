package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.Map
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.WhatsAppHelper
import com.example.ui.components.BookingConfirmationDialog
import com.example.ui.components.DriveBeeHeader
import com.example.ui.screens.BookingScreen
import com.example.ui.screens.MapScreen
import com.example.ui.screens.RewardsAndTripsScreen
import com.example.ui.screens.TariffScreen
import com.example.ui.theme.DriveBeeCabsTheme
import com.example.ui.theme.NavyMidnight
import com.example.ui.theme.PearlWhite
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SilverMuted
import com.example.ui.theme.SoftIceSurface
import com.example.viewmodel.BookingViewModel

private sealed class DriveBeeRoute(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    data object Book : DriveBeeRoute(
        route = "book",
        label = "Book Ride",
        selectedIcon = Icons.Filled.DirectionsCar,
        unselectedIcon = Icons.Outlined.DirectionsCar
    )

    data object Map : DriveBeeRoute(
        route = "map",
        label = "Map",
        selectedIcon = Icons.Filled.Map,
        unselectedIcon = Icons.Outlined.Map
    )

    data object Tariff : DriveBeeRoute(
        route = "tariff",
        label = "Tariff",
        selectedIcon = Icons.Filled.LocalOffer,
        unselectedIcon = Icons.Outlined.LocalOffer
    )

    data object Rewards : DriveBeeRoute(
        route = "rewards",
        label = "Rewards",
        selectedIcon = Icons.Filled.CardGiftcard,
        unselectedIcon = Icons.Outlined.CardGiftcard
    )
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DriveBeeCabsTheme {
                DriveBeeCabsApp()
            }
        }
    }
}

@Composable
fun DriveBeeCabsApp(
    viewModel: BookingViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: DriveBeeRoute.Book.route
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    val destinations = remember {
        listOf(
            DriveBeeRoute.Book,
            DriveBeeRoute.Map,
            DriveBeeRoute.Tariff,
            DriveBeeRoute.Rewards
        )
    }

    fun navigateTo(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    LaunchedEffect(uiState.statusBannerMessage) {
        val message = uiState.statusBannerMessage
        if (!message.isNullOrBlank()) {
            snackbarHostState.showSnackbar(message)
            viewModel.clearStatusBanner()
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = PearlWhite,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                DriveBeeHeader(
                    walletBalanceInr = uiState.referralWallet.walletBalanceInr,
                    onWalletClick = { navigateTo(DriveBeeRoute.Rewards.route) },
                    modifier = Modifier.statusBarsPadding()
                )
            },
            bottomBar = {
                if (!useNavigationRail) {
                    NavigationBar(
                        containerColor = PureWhite,
                        tonalElevation = 8.dp
                    ) {
                        destinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTo(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = dest.label,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = PureWhite,
                                    selectedTextColor = NavyMidnight,
                                    indicatorColor = NavyMidnight,
                                    unselectedIconColor = SilverMuted,
                                    unselectedTextColor = SilverMuted
                                ),
                                modifier = Modifier.testTag("nav_${dest.route}")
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
                if (useNavigationRail) {
                    NavigationRail(
                        containerColor = PureWhite
                    ) {
                        destinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTo(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = PureWhite,
                                    selectedTextColor = NavyMidnight,
                                    indicatorColor = NavyMidnight,
                                    unselectedIconColor = SilverMuted,
                                    unselectedTextColor = SilverMuted
                                )
                            )
                        }
                    }
                }

                Column(modifier = Modifier.fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = DriveBeeRoute.Book.route,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        composable(DriveBeeRoute.Book.route) {
                            BookingScreen(
                                uiState = uiState,
                                viewModel = viewModel,
                                onExpandMap = { navigateTo(DriveBeeRoute.Map.route) },
                                onOpenRewards = { navigateTo(DriveBeeRoute.Rewards.route) }
                            )
                        }
                        composable(DriveBeeRoute.Map.route) {
                            MapScreen(
                                uiState = uiState,
                                viewModel = viewModel,
                                onApplyRouteToBooking = { navigateTo(DriveBeeRoute.Book.route) }
                            )
                        }
                        composable(DriveBeeRoute.Tariff.route) {
                            TariffScreen(
                                uiState = uiState,
                                onSelectCarAndBook = { car ->
                                    viewModel.onCarSelected(car)
                                    navigateTo(DriveBeeRoute.Book.route)
                                }
                            )
                        }
                        composable(DriveBeeRoute.Rewards.route) {
                            RewardsAndTripsScreen(
                                uiState = uiState,
                                viewModel = viewModel
                            )
                        }
                    }
                }
            }
        }
    }

    val confirmed = uiState.latestConfirmedBooking
    if (confirmed != null) {
        BookingConfirmationDialog(
            booking = confirmed,
            onSendWhatsApp = {
                WhatsAppHelper.sendBookingToWhatsApp(context, confirmed)
            },
            onOpenMapRoute = {
                WhatsAppHelper.openExternalMapRoute(
                    context = context,
                    pickupLat = confirmed.pickupLat,
                    pickupLng = confirmed.pickupLng,
                    dropLat = confirmed.dropLat,
                    dropLng = confirmed.dropLng,
                    dropLabel = confirmed.dropLocation
                )
            },
            onDismiss = { viewModel.dismissConfirmedBookingSheet() }
        )
    }
}
