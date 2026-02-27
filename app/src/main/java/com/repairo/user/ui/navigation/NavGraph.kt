package com.repairo.user.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.repairo.user.ui.components.BottomNavBar
import com.repairo.user.ui.screens.auth.*
import com.repairo.user.ui.screens.chat.ChatScreen
import com.repairo.user.ui.screens.history.HistoryScreen
import com.repairo.user.ui.screens.home.HomeScreen
import com.repairo.user.ui.screens.profile.*

sealed class Screen(val route: String) {
    object RoleSelection : Screen("role_selection")
    object Login : Screen("login")
    object CarOwnerSignup : Screen("signup/owner")
    object RepairShopSignup : Screen("signup/shop")
    object OtpVerify : Screen("otp/{email}/{role}") {
        fun createRoute(email: String, role: String) =
            "otp/${java.net.URLEncoder.encode(email, "UTF-8")}/$role"
    }
    object ShopDocumentUpload : Screen("shop/documents")
    object PendingApproval : Screen("pending_approval")
    object Home : Screen("home")
    object Chat : Screen("chat")
    object History : Screen("history")
    object Profile : Screen("profile")
    object EditProfile : Screen("profile/edit")
    object ChangePassword : Screen("profile/password")
    object LeadCreate : Screen("lead/create")
    object LeadDetail : Screen("lead/{leadId}") {
        fun createRoute(leadId: String) = "lead/$leadId"
    }
    object OfferList : Screen("offers/{leadId}") {
        fun createRoute(leadId: String) = "offers/$leadId"
    }
    object ShopDetail : Screen("shop/{shopId}") {
        fun createRoute(shopId: String) = "shop/$shopId"
    }
    object Payment : Screen("payment/{offerId}") {
        fun createRoute(offerId: String) = "payment/$offerId"
    }
    object ChatDetail : Screen("chat/{chatId}") {
        fun createRoute(chatId: String) = "chat/$chatId"
    }
}

val bottomNavRoutes = listOf(
    Screen.Home.route,
    Screen.Chat.route,
    Screen.History.route,
    Screen.Profile.route
)

@Composable
fun NavGraph(startDestination: StartDestination = StartDestination.ROLE_SELECTION) {
    val navController = rememberNavController()
    val currentBackStack by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStack?.destination?.route
    val showBottomNav = currentRoute in bottomNavRoutes

    val start = when (startDestination) {
        StartDestination.HOME -> Screen.Home.route
        StartDestination.PENDING -> Screen.PendingApproval.route
        StartDestination.ROLE_SELECTION -> Screen.RoleSelection.route
    }

    Scaffold(
        bottomBar = { if (showBottomNav) BottomNavBar(navController) }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = start,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.RoleSelection.route) {
                RoleSelectionScreen(
                    onSelectOwner = { navController.navigate(Screen.CarOwnerSignup.route) },
                    onSelectShop = { navController.navigate(Screen.RepairShopSignup.route) },
                    onNavigateToLogin = { navController.navigate(Screen.Login.route) }
                )
            }

            composable(Screen.Login.route) {
                LoginScreen(
                    onLoginSuccess = { role, status ->
                        val destination = if (status == "PENDING" && role == "SHOP")
                            Screen.PendingApproval.route
                        else Screen.Home.route
                        navController.navigate(destination) {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    onNavigateToRegister = { navController.navigate(Screen.RoleSelection.route) }
                )
            }

            composable(Screen.CarOwnerSignup.route) {
                CarOwnerSignupScreen(
                    onSignupSuccess = { email ->
                        navController.navigate(Screen.OtpVerify.createRoute(email, "OWNER"))
                    },
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.RepairShopSignup.route) {
                RepairShopSignupScreen(
                    onSignupSuccess = { email ->
                        navController.navigate(Screen.OtpVerify.createRoute(email, "SHOP"))
                    },
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.OtpVerify.route,
                arguments = listOf(
                    navArgument("email") { type = NavType.StringType },
                    navArgument("role") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val email = java.net.URLDecoder.decode(
                    backStackEntry.arguments?.getString("email") ?: "", "UTF-8")
                val role = backStackEntry.arguments?.getString("role") ?: "OWNER"
                OtpVerificationScreen(
                    email = email,
                    onVerifySuccess = { verifiedRole, status ->
                        when {
                            verifiedRole == "SHOP" && status == "PENDING" ->
                                navController.navigate(Screen.ShopDocumentUpload.route) {
                                    popUpTo(Screen.RoleSelection.route)
                                }
                            else ->
                                navController.navigate(Screen.Home.route) {
                                    popUpTo(0) { inclusive = true }
                                }
                        }
                    },
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.ShopDocumentUpload.route) {
                ShopDocumentUploadScreen(
                    onAllUploaded = {
                        navController.navigate(Screen.PendingApproval.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.PendingApproval.route) {
                PendingApprovalScreen(
                    onLogout = {
                        navController.navigate(Screen.RoleSelection.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    onApproved = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }

            composable(Screen.Home.route) { HomeScreen() }
            composable(Screen.Chat.route) { ChatScreen() }
            composable(Screen.History.route) { HistoryScreen() }

            composable(Screen.Profile.route) {
                ProfileScreen(
                    onLogout = {
                        navController.navigate(Screen.RoleSelection.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    onNavigateToEditProfile = {
                        navController.navigate(Screen.EditProfile.route)
                    },
                    onNavigateToChangePassword = {
                        navController.navigate(Screen.ChangePassword.route)
                    }
                )
            }

            composable(Screen.EditProfile.route) {
                EditProfileScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.ChangePassword.route) {
                ChangePasswordScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}