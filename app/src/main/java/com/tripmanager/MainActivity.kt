package com.tripmanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.tripmanager.presentation.auth.LoginScreen
import com.tripmanager.presentation.auth.RegisterScreen
import com.tripmanager.presentation.theme.TripManagerTheme
import com.tripmanager.presentation.home.HomeScreen
import com.tripmanager.presentation.trip.CreateTripScreen
import com.tripmanager.presentation.trip.TripDetailScreen
import com.tripmanager.presentation.profile.ProfileScreen
import androidx.navigation.NavType
import androidx.navigation.navArgument
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TripManagerTheme {
                Surface {
                    TripManagerAppNavigation()
                }
            }
        }
    }
}

@Composable
fun TripManagerAppNavigation() {
    val navController = rememberNavController()
    
    NavHost(navController = navController, startDestination = "login") {
        composable("login") {
            LoginScreen(
                viewModel = hiltViewModel(),
                onNavigateToRegister = { navController.navigate("register") },
                onLoginSuccess = { 
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }
        composable("register") {
            RegisterScreen(
                viewModel = hiltViewModel(),
                onNavigateToLogin = { navController.popBackStack() },
                onRegisterSuccess = {
                    navController.navigate("home") {
                        popUpTo("register") { inclusive = true }
                    }
                }
            )
        }
        composable("home") {
            HomeScreen(
                viewModel = hiltViewModel(),
                onCreateTrip = { 
                    navController.navigate("create_trip")
                },
                onTripClick = { tripId ->
                    navController.navigate("trip_detail/$tripId")
                },
                onProfileClick = {
                    navController.navigate("profile")
                }
            )
        }
        composable(
            route = "create_trip?tripId={tripId}",
            arguments = listOf(
                navArgument("tripId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) {
            CreateTripScreen(
                viewModel = hiltViewModel(),
                onNavigateBack = { navController.popBackStack() },
                onTripCreated = { navController.popBackStack() }
            )
        }
        composable(
            route = "trip_detail/{tripId}",
            arguments = listOf(navArgument("tripId") { type = NavType.StringType })
        ) {
            TripDetailScreen(
                viewModel = hiltViewModel(),
                onNavigateBack = { navController.popBackStack() },
                onEditTrip = { tripId ->
                    navController.navigate("create_trip?tripId=$tripId")
                }
            )
        }
        composable("profile") {
            ProfileScreen(
                viewModel = hiltViewModel(),
                onNavigateBack = { navController.popBackStack() },
                onLogout = {
                    navController.navigate("login") {
                        popUpTo("home") { inclusive = true }
                    }
                }
            )
        }
    }
}
