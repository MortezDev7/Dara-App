package com.x7.dara.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.x7.dara.MainActivity
import com.x7.dara.ui.components.app.header.AppHeader
import com.x7.dara.ui.components.app.header.AppTabs
import com.x7.dara.ui.components.app.header.HeaderScaffold
import com.x7.dara.ui.components.app.header.HeaderTitle
import com.x7.dara.ui.components.ui.charts.ChartsCard
import com.x7.dara.ui.theme.SurfaceSecondary
import com.x7.dara.viewmodel.local.ChartsPeriod
import com.x7.dara.viewmodel.local.ChartsTab
import com.x7.dara.viewmodel.local.ChartsViewModel

private val periodTitles = listOf(
    "بر اساس سال",
    "بر اساس ماه",
    "بر اساس هفته",
    "بر اساس روز"
)

@Composable
fun ChartScreen(
    navController: NavController,
    viewModel: ChartsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    val transactions = state.transactionsState.data.orEmpty()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.resetToToday()
    }

    val groups = viewModel.buildGroups(
        transactions = transactions,
        period = state.selectedPeriod,
        year = state.selectedYear,
        reference = state.referenceMillis
    )

    val series = viewModel.visibleSeries(state.selectedTab)

    val targetIndex = viewModel.targetGroupIndex(
        groups = groups,
        period = state.selectedPeriod,
        year = state.selectedYear,
        reference = state.referenceMillis
    )

    val chartScrollKey =
        "${state.selectedPeriod}_${state.selectedYear}_${state.referenceMillis}"

    val periodIndex = when (state.selectedPeriod) {
        ChartsPeriod.YEAR -> 0
        ChartsPeriod.MONTH -> 1
        ChartsPeriod.WEEK -> 2
        ChartsPeriod.DAY -> 3
    }

    val periodLabel = when (state.selectedPeriod) {
        ChartsPeriod.YEAR -> state.selectedYear.toString()

        ChartsPeriod.MONTH -> viewModel.monthLabel(state.referenceMillis)

        ChartsPeriod.WEEK -> viewModel.monthLabel(state.referenceMillis)

        ChartsPeriod.DAY -> viewModel.dayLabel(state.referenceMillis)
    }

    HeaderScaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceSecondary),
        overlap = 20.dp,
        header = { overlap ->
            AppHeader(
                height = 140.dp,
                overlap = overlap,
                title = {
                    HeaderTitle("نمودارها")
                }
            ) {
                Spacer(Modifier.height(8.dp))

                AppTabs(
                    boxWidth = 120.dp,
                    firstTitle = "عمومی",
                    secondTitle = "هزینه‌ها",
                    thirdTitle = "درآمد",
                    selectedIndex = when (state.selectedTab) {
                        ChartsTab.GENERAL -> 0
                        ChartsTab.EXPENSE -> 1
                        ChartsTab.INCOME -> 2
                    },
                    onSelect = { index ->
                        viewModel.selectTab(
                            when (index) {
                                1 -> ChartsTab.EXPENSE
                                2 -> ChartsTab.INCOME
                                else -> ChartsTab.GENERAL
                            }
                        )
                    }
                )
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { viewModel.movePeriod(-1) }
                ) {
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "بازه قبلی"
                    )
                }

                Text(text = periodLabel)

                IconButton(
                    onClick = { viewModel.movePeriod(1) }
                ) {
                    Icon(
                        imageVector = Icons.Default.ChevronLeft,
                        contentDescription = "بازه بعدی"
                    )
                }
            }

            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
            ) {
                if (state.transactionsState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                } else {
                    ChartsCard(
                        periodTitles = periodTitles,
                        selectedPeriod = periodIndex,
                        targetGroupIndex = targetIndex,
                        scrollKey = chartScrollKey,
                        onPeriodChange = { index ->
                            viewModel.selectPeriod(
                                when (index) {
                                    0 -> ChartsPeriod.YEAR
                                    2 -> ChartsPeriod.WEEK
                                    3 -> ChartsPeriod.DAY
                                    else -> ChartsPeriod.MONTH
                                }
                            )
                        },
                        groups = groups,
                        series = series,
                        yearLabel = periodLabel,
                        onGroupSelect = { index ->
                            viewModel.selectGroup(
                                groupIndex = index,
                                groupLabel = groups.getOrNull(index)?.label.orEmpty()
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}