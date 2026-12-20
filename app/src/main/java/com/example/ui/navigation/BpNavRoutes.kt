package com.example.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R

object BpNavRoutes {
    const val HOME = "home"
    const val BUSINESS = "business"
    const val BOOKINGS = "bookings"
    const val STORE = "store"
    const val CHAT = "chat"
    const val WALLET = "wallet"
    const val ACCOUNT = "account"
    const val SETTINGS = "settings"
}

data class BpBottomNavItem(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

val bpBottomNavItems = listOf(
    BpBottomNavItem(
        route = BpNavRoutes.HOME,
        labelRes = R.string.nav_home,
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_home"
    ),
    BpBottomNavItem(
        route = BpNavRoutes.BUSINESS,
        labelRes = R.string.nav_business,
        selectedIcon = Icons.Filled.Storefront,
        unselectedIcon = Icons.Outlined.Storefront,
        testTag = "nav_business"
    ),
    BpBottomNavItem(
        route = BpNavRoutes.BOOKINGS,
        labelRes = R.string.nav_bookings,
        selectedIcon = Icons.Filled.EventAvailable,
        unselectedIcon = Icons.Outlined.EventAvailable,
        testTag = "nav_bookings"
    ),
    BpBottomNavItem(
        route = BpNavRoutes.CHAT,
        labelRes = R.string.nav_chat,
        selectedIcon = Icons.Filled.ChatBubble,
        unselectedIcon = Icons.Outlined.ChatBubbleOutline,
        testTag = "nav_chat"
    ),
    BpBottomNavItem(
        route = BpNavRoutes.WALLET,
        labelRes = R.string.nav_wallet,
        selectedIcon = Icons.Filled.AccountBalanceWallet,
        unselectedIcon = Icons.Outlined.AccountBalanceWallet,
        testTag = "nav_wallet"
    ),
    BpBottomNavItem(
        route = BpNavRoutes.SETTINGS,
        labelRes = R.string.nav_settings,
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings,
        testTag = "nav_settings"
    )
)
