package com.example.androidapp.presentation.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.androidapp.data.printer.PrinterService
import com.example.androidapp.domain.repository.AuthRepository
import com.example.androidapp.domain.repository.OrganizationRepository
import com.example.androidapp.domain.repository.ParkingRepository
import com.example.androidapp.domain.repository.ShiftRepository
import com.example.androidapp.presentation.history.HistoryScreen
import com.example.androidapp.presentation.history.HistoryViewModel
import com.example.androidapp.presentation.login.LoginScreen
import com.example.androidapp.presentation.login.LoginViewModel
import com.example.androidapp.presentation.operation.OperationScreen
import com.example.androidapp.presentation.operation.OperationViewModel
import com.example.androidapp.presentation.shift.CloseShiftScreen
import com.example.androidapp.presentation.shift.CloseShiftViewModel
import com.example.androidapp.presentation.shift.OpenShiftScreen
import com.example.androidapp.presentation.shift.OpenShiftViewModel
import kotlinx.coroutines.launch
import androidx.compose.runtime.LaunchedEffect

private enum class AppScreen { LOGIN, OPEN_SHIFT, MAIN, CLOSE_SHIFT }

private sealed class Destination(val route: String, val title: String, val icon: ImageVector) {
    data object Operations : Destination("operations", "Vehículos",      Icons.Filled.SwapHoriz)
    data object History    : Destination("history",    "Historial",      Icons.AutoMirrored.Filled.List)
}

private val destinations = listOf(Destination.Operations, Destination.History)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation(
    repository: ParkingRepository,
    authRepository: AuthRepository,
    shiftRepository: ShiftRepository,
    printerService: PrinterService,
    organizationRepository: OrganizationRepository,
) {
    val loginViewModel: LoginViewModel = viewModel(
        factory = LoginViewModel.provideFactory(authRepository)
    )
    var screen by remember { mutableStateOf(AppScreen.LOGIN) }
    val scope = rememberCoroutineScope()

    when (screen) {
        AppScreen.LOGIN -> {
            LoginScreen(
                viewModel    = loginViewModel,
                onLoginSuccess = {
                    scope.launch {
                        val hasShift = shiftRepository.getActiveShiftOnce() != null
                        screen = if (hasShift) AppScreen.MAIN else AppScreen.OPEN_SHIFT
                    }
                },
            )
        }

        AppScreen.OPEN_SHIFT -> {
            OpenShiftScreen(
                viewModel    = viewModel(factory = OpenShiftViewModel.provideFactory(shiftRepository, authRepository)),
                onShiftOpened = { screen = AppScreen.MAIN },
            )
        }

        AppScreen.CLOSE_SHIFT -> {
            CloseShiftScreen(
                viewModel    = viewModel(factory = CloseShiftViewModel.provideFactory(shiftRepository, printerService)),
                onShiftClosed = {
                    scope.launch {
                        loginViewModel.logoutUseCase()
                        loginViewModel.resetState()
                        screen = AppScreen.LOGIN
                    }
                },
            )
        }

        AppScreen.MAIN -> {
            val navController  = rememberNavController()
            val backStackEntry by navController.currentBackStackEntryAsState()
            val screenTitle    = destinations.find { it.route == backStackEntry?.destination?.route }?.title ?: "Terminal POS"

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                topBar = {
                    TopAppBar(
                        title = {
                            Text(
                                text  = screenTitle,
                                style = MaterialTheme.typography.titleMedium,
                            )
                        },
                        actions = {
                            IconButton(
                                onClick = {
                                    scope.launch {
                                        val hasShift = shiftRepository.getActiveShiftOnce() != null
                                        screen = if (hasShift) AppScreen.CLOSE_SHIFT else {
                                            loginViewModel.logoutUseCase()
                                            loginViewModel.resetState()
                                            AppScreen.LOGIN
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector        = Icons.AutoMirrored.Filled.Logout,
                                    contentDescription = "Logout",
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor      = MaterialTheme.colorScheme.surface,
                            titleContentColor   = MaterialTheme.colorScheme.onSurface,
                            actionIconContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        ),
                    )
                },
                bottomBar = {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        val currentDestination = backStackEntry?.destination
                        destinations.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick  = {
                                    navController.navigate(dest.route) {
                                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                        launchSingleTop = true
                                        restoreState    = true
                                    }
                                },
                                icon   = { Icon(dest.icon, contentDescription = dest.title) },
                                label  = { Text(dest.title) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor   = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor   = MaterialTheme.colorScheme.onPrimaryContainer,
                                    indicatorColor      = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                            )
                        }
                    }
                },
            ) { innerPadding ->
                NavHost(
                    navController    = navController,
                    startDestination = Destination.Operations.route,
                    modifier         = Modifier.padding(innerPadding),
                ) {
                    composable(Destination.Operations.route) {
                        OperationScreen(
                            viewModel = viewModel(
                                factory = OperationViewModel.provideFactory(
                                    repository           = repository,
                                    printer              = printerService,
                                    orgRepository        = organizationRepository,
                                    authRepository       = authRepository,
                                )
                            )
                        )
                    }
                    composable(Destination.History.route) {
                        HistoryScreen(viewModel = viewModel(factory = HistoryViewModel.provideFactory(repository)))
                    }
                }
            }
        }
    }
}
