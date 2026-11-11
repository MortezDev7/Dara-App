package com.x7.dara.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.x7.dara.model.database.account.AccountEntity
import com.x7.dara.ui.components.ui.account.AccountItem
import com.x7.dara.ui.components.app.AddButton
import com.x7.dara.ui.components.app.header.AppHeader
import com.x7.dara.ui.components.app.header.HeaderBackButton
import com.x7.dara.ui.components.app.header.HeaderScaffold
import com.x7.dara.ui.components.app.header.HeaderTitle
import com.x7.dara.ui.theme.SurfaceSecondary
import com.x7.dara.ui.theme.TextPrimary
import com.x7.dara.ui.theme.TextSecondary
import com.x7.dara.ui.theme.Typography
import com.x7.dara.utils.money.MoneyUtils.formatAmount
import com.x7.dara.viewmodel.local.AccountViewModel
import com.x7.dara.viewmodel.local.TransferViewModel

@Composable
fun AccountsScreen(
    navController: NavController,
    vm: AccountViewModel = hiltViewModel(),
) {

    val density = LocalDensity.current
    val bottomInset = with(density) {
        WindowInsets.navigationBars.getBottom(this).toDp()
    }

    val state by vm.uiState.collectAsStateWithLifecycle()

    val accounts = state.data.orEmpty()

    val totalBalance = accounts.sumOf {
        it.balance
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceSecondary)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            HeaderScaffold(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                overlap = 40.dp,
                header = { overlap ->
                    AppHeader(
                        height = 80.dp,
                        overlap = overlap,
                        navigationIcon = {
                            HeaderBackButton {
                                navController.popBackStack()
                            }
                        },
                        title = {
                            HeaderTitle(text = "حساب ها")
                        }
                    )
                }
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxSize()
                ) {
                    Spacer(Modifier.height(60.dp))

                    Text(
                        text = "موجودی کل",
                        style = Typography.titleLarge,
                        color = TextSecondary,
                        fontWeight = FontWeight.Bold,
                    )

                    Spacer(Modifier.height(12.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            totalBalance.formatAmount(),
                            style = MaterialTheme.typography.displayMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )

                        Spacer(Modifier.width(7.dp))

                        Text(
                            text = "ریال",
                            style = Typography.titleMedium,
                            color = TextSecondary,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    Spacer(Modifier.height(15.dp))

                    Column(
                        Modifier
                            .padding(start = 12.dp, end = 12.dp, bottom = 14.dp,)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        accounts.forEach { account ->
                            AccountItem(account) {

                            }
                        }
                    }
                }

            }

            AddButton(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding((bottomInset - 10.dp).coerceAtLeast(20.dp)),
                onClick = {
                    navController.navigate("addAccountScreen")
                })
        }
    }
}
