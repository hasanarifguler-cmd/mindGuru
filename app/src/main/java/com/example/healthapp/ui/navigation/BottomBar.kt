package com.example.healthapp.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState

data class BottomItem(val route: String, val label: String, val icon: ImageVector)

val bottomItems = listOf(
    BottomItem(Routes.TODAY, "Bugün", Icons.Default.Home),
    BottomItem(Routes.ROUTINES, "Rutin", Icons.Default.CheckCircle),
    BottomItem(Routes.MEAL, "Beslenme", Icons.Default.Favorite),
    BottomItem(Routes.STORE, "Mağaza", Icons.Default.ShoppingCart),
    BottomItem(Routes.PROFILE, "Profil", Icons.Default.Person)
)
val adminItems = listOf(
    BottomItem(Routes.ADMIN_PRODUCTS, "Ürünler", Icons.Default.ShoppingCart),
    BottomItem(Routes.ADMIN_USERS, "Kullanıcılar", Icons.Default.Person),
    BottomItem(Routes.ADMIN_ORDERS, "Siparişler", Icons.AutoMirrored.Filled.List),
    BottomItem(Routes.PROFILE, "Profil", Icons.Default.Settings)
)

val userRoutes = bottomItems.map { it.route }
val adminRoutes = adminItems.map { it.route }
val bottomRoutes =(userRoutes+adminRoutes).toSet()
@Composable
fun BottomBar(navController: NavController, isAdmin: Boolean) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    BottomBarContent(
        items = if (isAdmin) adminItems else bottomItems,
        currentRoute = currentRoute,
        onItemClick = { route ->
            navController.navigate(route) {
                popUpTo(navController.graph.startDestinationId) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
    )
}

@Composable
fun BottomBarContent(
    items: List<BottomItem>,
    currentRoute: String?,
    onItemClick: (String) -> Unit
) {
    NavigationBar {
        items.forEach { item ->
            NavigationBarItem(
                selected = currentRoute == item.route,
                onClick = { onItemClick(item.route) },
                icon = { Icon(item.icon, contentDescription = item.label) },
                label = { Text(item.label) }
            )
        }
    }
}