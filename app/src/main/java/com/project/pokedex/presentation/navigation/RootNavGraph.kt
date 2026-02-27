package com.project.pokedex.presentation.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.project.pokedex.presentation.auth.LoginScreen
import com.project.pokedex.presentation.auth.RegisterScreen
import com.project.pokedex.presentation.detail.PokemonDetailScreen
import com.project.pokedex.presentation.home.HomeScreen
import com.project.pokedex.presentation.profile.ProfileScreen
import com.project.pokedex.presentation.splash.SplashScreen

object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val MAIN = "main"
    const val DETAIL = "detail/{name}"
}

@Composable
fun RootNavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH
    ) {
        composable(Routes.SPLASH) {
            SplashScreen(navController = navController)
        }
        composable(Routes.LOGIN) {
            LoginScreen(
                onNavigateToRegister = {
                    navController.navigate(Routes.REGISTER)
                },
                onLoginSuccess = {
                    navController.navigate(Routes.MAIN) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.REGISTER) {
            RegisterScreen(
                onNavigateBack = { navController.popBackStack() },
                onRegisterSuccess = {
                    navController.navigate(Routes.MAIN) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.MAIN) {
            MainTabHost(
                onPokemonClick = { name ->
                    navController.navigate("detail/$name")
                },
                onLogout = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.MAIN) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.DETAIL) { backStackEntry ->
            val name = backStackEntry.arguments?.getString("name").orEmpty()
            PokemonDetailScreen(
                pokemonName = name,
                onBack = { navController.popBackStack() }
            )
        }
    }
}

sealed class BottomTab(val route: String, val title: String) {
    data object Home : BottomTab("home", "Home")
    data object Profile : BottomTab("profile", "Profile")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainTabHost(
    onPokemonClick: (String) -> Unit,
    onLogout: () -> Unit,
) {
    val tabs = listOf(BottomTab.Home, BottomTab.Profile)
    val innerNavController = rememberNavController()
    val backStackEntry by innerNavController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: BottomTab.Home.route

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = when (currentRoute) {
                            BottomTab.Profile.route -> "Profile"
                            else -> "Home"
                        }
                    )
                }
            )
        },
        bottomBar = {
            androidx.compose.material3.NavigationBar {
                tabs.forEach { tab ->
                    val selected = currentRoute == tab.route
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            if (!selected) {
                                innerNavController.navigate(tab.route) {
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        label = { Text(tab.title) },
                        icon = {}
                    )
                }
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = innerNavController,
            startDestination = BottomTab.Home.route,
            modifier = Modifier.padding(paddingValues)
        ) {
            composable(BottomTab.Home.route) {
                HomeScreen(onPokemonClick = onPokemonClick)
            }
            composable(BottomTab.Profile.route) {
                ProfileScreen(onLogout = onLogout)
            }
        }
    }
}
