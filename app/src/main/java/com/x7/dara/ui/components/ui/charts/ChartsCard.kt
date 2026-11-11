package com.x7.dara.ui.components.ui.charts

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.x7.dara.ui.theme.SurfacePrimary
import com.x7.dara.ui.theme.TextPrimary
import java.text.NumberFormat
import java.util.Locale

@Composable
fun ChartsCard(
    periodTitles: List<String>,
    selectedPeriod: Int,
    onPeriodChange: (Int) -> Unit,
    groups: List<ChartGroup>,
    series: List<ChartSeries>,
    yearLabel: String,
    targetGroupIndex: Int? = null,
    scrollKey: String = "",
    onGroupSelect: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var selectedBar by remember(groups, series) {
        mutableStateOf<Pair<Int, ChartSeries>?>(null)
    }

    val selectedGroupIndex = selectedBar?.first
    val selectedSeries = selectedBar?.second

    val selectedGroup = selectedGroupIndex?.let { index ->
        groups.getOrNull(index)
    }

    val selectedAmount = if (
        selectedGroup != null && selectedSeries != null
    ) {
        selectedGroup.values[selectedSeries] ?: 0L
    } else {
        null
    }

    val numberFormat = remember {
        NumberFormat.getNumberInstance(Locale("fa", "IR"))
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = SurfacePrimary
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ScrollableTextTabs(
                titles = periodTitles,
                selectedIndex = selectedPeriod,
                onSelect = onPeriodChange
            )

            Text(
                text = yearLabel,
                color = TextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )

            GroupedBarChart(
                groups = groups,
                series = series,
                modifier = Modifier.fillMaxWidth(),
                selectedBar = selectedBar,
                targetGroupIndex = targetGroupIndex,
                scrollKey = scrollKey,
                onBarClick = { groupIndex, chartSeries, _ ->
                    selectedBar = groupIndex to chartSeries
                    // به صفحه خبر می‌دهد تا برچسب‌های بالا هم عوض شوند
                    onGroupSelect(groupIndex)
                }
            )

            // راهنما همیشه درست زیر چارت است و با انتخاب میله جابه‌جا نمی‌شود
            ChartLegend(
                series = series,
                modifier = Modifier.fillMaxWidth()
            )

            // ارتفاع این بخش ثابت است تا با انتخاب میله، چیدمان نپرد
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
            ) {
                if (selectedGroup != null && selectedSeries != null) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                selectedSeries.color.copy(alpha = 0.08f)
                            )
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Spacer(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(selectedSeries.color)
                                    .height(10.dp)
                                    .fillMaxWidth(0.025f)
                            )

                            Text(
                                text = "${selectedSeries.title} • ${selectedGroup.label}",
                                color = TextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Text(
                            text = numberFormat.format(selectedAmount ?: 0L),
                            color = TextPrimary,
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "مبلغ به واحد پول ثبت‌شده در اپ",
                            color = TextPrimary.copy(alpha = 0.7f),
                            fontSize = 11.sp
                        )
                    }
                } else {
                    Text(
                        text = "برای مشاهده مبلغ دقیق، یکی از ستون‌ها را لمس کن.",
                        color = TextPrimary.copy(alpha = 0.7f),
                        fontSize = 12.sp,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        }
    }
}