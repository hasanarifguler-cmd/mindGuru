package com.example.healthapp.ui.navigation


import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.healthapp.ui.screens.adminScreens.OrderManageScreen
import com.example.healthapp.ui.screens.adminScreens.ProductManageScreen
import com.example.healthapp.ui.screens.adminScreens.UserManageScreen
import com.example.healthapp.ui.screens.userScreens.CartOrderScreen
import com.example.healthapp.ui.screens.userScreens.HomeContent
import com.example.healthapp.ui.screens.userScreens.LoginScreen
import com.example.healthapp.ui.screens.userScreens.RegisterScreen
import com.example.healthapp.ui.screens.userScreens.ResetPasswordScreen
import com.example.healthapp.ui.screens.userScreens.HomePageScreen
import com.example.healthapp.ui.screens.userScreens.MealScreen
import com.example.healthapp.ui.screens.userScreens.ProductDetailScreen
import com.example.healthapp.ui.screens.userScreens.ProfileSettingsScreen
import com.example.healthapp.ui.screens.userScreens.RoutinesScreen
import com.example.healthapp.ui.screens.userScreens.StoreScreen
import okhttp3.Route

@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Routes.LOGIN
    ) {
        composable(Routes.LOGIN) { LoginScreen(navController) }
        composable(Routes.REGISTER) { RegisterScreen(navController) }
        composable(Routes.RESET_PASSWORD) { ResetPasswordScreen(navController) }
        composable  (Routes.TODAY ) { HomePageScreen() }
        composable ( Routes.PROFILE ){ ProfileSettingsScreen(navController) }
        composable  (Routes.ROUTINES){ RoutinesScreen() }
        composable(Routes.STORE) { StoreScreen(navController) }
        composable(
            route = Routes.PRODUCT_DETAIL,
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) {
            ProductDetailScreen(navController)
        }
        composable (Routes.CART){ CartOrderScreen(navController) }
        composable (Routes.MEAL){ MealScreen() }
        composable(Routes.ADMIN_USERS) { UserManageScreen() }
        composable (Routes.ADMIN_PRODUCTS){ ProductManageScreen() }
        composable (Routes.ADMIN_ORDERS){ OrderManageScreen() }

    }
}