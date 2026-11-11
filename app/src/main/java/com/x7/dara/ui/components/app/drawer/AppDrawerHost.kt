package com.x7.dara.ui.components.app.drawer

import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.x7.dara.R
import com.x7.dara.utils.drawer.DrawerItem
import kotlinx.coroutines.launch

@Composable
fun AppDrawerHost(
    navController: NavHostController,
    content: @Composable (openDrawer: () -> Unit) -> Unit
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val items = remember {
        listOf(
            DrawerItem("حساب‌ها", "accountsScreen", R.drawable.profile_filled),
            DrawerItem("دارایی", "assetScreen", R.drawable.wallet_filled),
            DrawerItem("نمودار", "chartScreen", R.drawable.chart_filled)
        )
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            AppDrawerContent(
                items = items,
                currentRoute = currentRoute,
                onItemClick = { item ->
                    scope.launch { drawerState.close() }
                    navController.navigate(item.route)
                }
            )
        }
    ) {
        content { scope.launch { drawerState.open() } }
    }
}