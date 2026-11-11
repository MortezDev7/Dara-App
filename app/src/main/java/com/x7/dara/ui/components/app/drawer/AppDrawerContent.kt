package com.x7.dara.ui.components.app.drawer

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.x7.dara.ui.theme.BrandPrimary
import com.x7.dara.ui.theme.SurfacePrimary
import com.x7.dara.ui.theme.SurfaceSecondary
import com.x7.dara.utils.drawer.DrawerItem

private val DrawerTextColor = Color(0xFF0F172A)

@Composable
fun AppDrawerContent(
    items: List<DrawerItem>,
    currentRoute: String?,
    onItemClick: (DrawerItem) -> Unit,
) {
    val statusBarHeight = WindowInsets.statusBars
        .asPaddingValues()
        .calculateTopPadding()

    ModalDrawerSheet(
        drawerContainerColor = SurfacePrimary,
        drawerShape = RectangleShape,
        modifier = Modifier
            .width(280.dp)
            .padding(top = statusBarHeight),
        windowInsets = WindowInsets(0)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "به دارا خوش آمدید!",
                color = BrandPrimary,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = 18.dp,
                        end = 18.dp,
                        top = 15.dp,
                        bottom = 15.dp
                    )
            )

            HorizontalDivider(
                thickness = 2.dp,
                color = SurfaceSecondary
            )

            androidx.compose.foundation.layout.Spacer(
                modifier = Modifier.height(15.dp)
            )

            items.forEach { item ->
                NavigationDrawerItem(
                    label = {
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.Black,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    icon = {
                        Icon(
                            modifier = Modifier.size(20.dp),
                            painter = painterResource(item.icon),
                            contentDescription = null
                        )
                    },
                    selected = item.route == currentRoute,
                    onClick = { onItemClick(item) },
                    modifier = Modifier.padding(vertical = 2.dp),
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = BrandPrimary.copy(alpha = 0.1f),
                        selectedIconColor = BrandPrimary,
                        selectedTextColor = BrandPrimary,
                        unselectedContainerColor = Color.Transparent,
                        unselectedIconColor = BrandPrimary,
                        unselectedTextColor = DrawerTextColor
                    )
                )
            }
        }
    }
}
