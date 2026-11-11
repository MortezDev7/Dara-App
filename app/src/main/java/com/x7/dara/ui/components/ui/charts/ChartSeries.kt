
package com.x7.dara.ui.components.ui.charts

import androidx.compose.ui.graphics.Color
import com.x7.dara.ui.theme.BrandPrimary
import com.x7.dara.ui.theme.BrandSecondary
import com.x7.dara.ui.theme.WarningPrimary

enum class ChartSeries(
    val title: String,
    val color: Color
) {
    Income(
        title = "درآمد",
        color = BrandSecondary
    ),
    Expense(
        title = "هزینه‌ها",
        color = WarningPrimary
    )
}

data class ChartGroup(
    val label: String,
    val values: Map<ChartSeries, Long> = emptyMap()
)
