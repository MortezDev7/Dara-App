package com.x7.dara.ui.components.ui.charts

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.x7.dara.ui.theme.TextPrimary
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.ln
import kotlin.math.roundToInt

private val MinBarHeight = 4.dp
private val LabelAreaHeight = 30.dp
private val CellSpacing = 8.dp
private val SidePadding = 8.dp

private const val VISIBLE_CELLS = 4

private const val ADAPTIVE_SCALE_THRESHOLD = 20.0

private const val ADAPTIVE_COMPRESSION = 0.35

private fun compactAmount(
    value: Long,
    format: NumberFormat
): String {
    val (number, unit) = when {
        value >= 1_000_000_000L ->
            value / 1_000_000_000.0 to "میلیارد"

        value >= 1_000_000L ->
            value / 1_000_000.0 to "میلیون"

        value >= 1_000L ->
            value / 1_000.0 to "هزار"

        else -> value.toDouble() to ""
    }

    val formatted = format.format(number)

    return if (unit.isEmpty()) {
        formatted
    } else {
        "$formatted\n$unit"
    }
}

private fun adaptiveBarFraction(
    value: Long,
    maxValue: Long,
    medianPositiveValue: Double
): Float {
    if (value <= 0L || maxValue <= 0L) {
        return 0f
    }

    val ratio = (
            value.toDouble() / maxValue.toDouble()
            ).coerceIn(0.0, 1.0)

    if (ratio >= 1.0 || medianPositiveValue <= 0.0) {
        return ratio.toFloat()
    }

    val distributionRatio =
        maxValue.toDouble() / medianPositiveValue

    if (distributionRatio <= ADAPTIVE_SCALE_THRESHOLD) {
        return ratio.toFloat()
    }

    val excess = ln(
        distributionRatio / ADAPTIVE_SCALE_THRESHOLD
    ).coerceAtLeast(0.0)

    val compression = (
            ADAPTIVE_COMPRESSION * excess /
                    (1.0 + excess)
            ).coerceIn(0.0, ADAPTIVE_COMPRESSION)

    val compressedRatio = ln(1.0 + ratio * 9.0) / ln(10.0)

    return (
            ratio * (1.0 - compression) +
                    compressedRatio * compression
            ).coerceIn(0.0, 1.0).toFloat()
}

@Composable
fun GroupedBarChart(
    groups: List<ChartGroup>,
    series: List<ChartSeries>,
    modifier: Modifier = Modifier,
    barsHeight: Dp = 160.dp,
    barWidth: Dp = 16.dp,
    barGap: Dp = 4.dp,
    selectedBar: Pair<Int, ChartSeries>? = null,
    targetGroupIndex: Int? = null,
    scrollKey: String = "",
    onBarClick: (Int, ChartSeries, Long) -> Unit = { _, _, _ -> }
) {
    if (groups.isEmpty() || series.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "داده‌ای برای نمایش وجود ندارد",
                color = TextPrimary,
                fontSize = 13.sp
            )
        }
        return
    }

    val positiveValues = groups.flatMap { group ->
        series.mapNotNull { item ->
            (group.values[item] ?: 0L)
                .takeIf { it > 0L }
        }
    }.sorted()

    val maxValue = positiveValues.lastOrNull() ?: 0L

    val medianPositiveValue = when {
        positiveValues.isEmpty() -> 0.0

        positiveValues.size % 2 == 1 ->
            positiveValues[positiveValues.size / 2].toDouble()

        else -> {
            val middle = positiveValues.size / 2
            positiveValues[middle - 1].toDouble() / 2.0 +
                    positiveValues[middle].toDouble() / 2.0
        }
    }

    val amountFormat = remember {
        NumberFormat.getNumberInstance(Locale("fa", "IR")).apply {
            maximumFractionDigits = 1
            minimumFractionDigits = 0
        }
    }

    val maxBarHeight = (barsHeight - LabelAreaHeight)
        .coerceAtLeast(40.dp)

    val scrollState = rememberScrollState()
    val density = LocalDensity.current

    val requesters = remember(groups.size) {
        List(groups.size) { BringIntoViewRequester() }
    }

    BoxWithConstraints(
        modifier = modifier.fillMaxWidth()
    ) {
        val viewportWidth = (maxWidth - SidePadding * 2)
            .coerceAtLeast(0.dp)

        val cellWidth = (
                viewportWidth -
                        CellSpacing * (VISIBLE_CELLS - 1)
                ) / VISIBLE_CELLS

        val stridePx = with(density) {
            (cellWidth + CellSpacing).toPx()
        }

        val cellPx = with(density) {
            cellWidth.toPx()
        }

        val viewportPx = with(density) {
            viewportWidth.toPx()
        }

        LaunchedEffect(
            scrollKey,
            targetGroupIndex,
            groups.size,
            viewportPx
        ) {
            val target = targetGroupIndex
                ?.coerceIn(0, groups.lastIndex)
                ?: return@LaunchedEffect

            withFrameNanos { }
            withFrameNanos { }

            val maxScroll = scrollState.maxValue

            val firstVisible = (
                    target - (VISIBLE_CELLS - 1)
                    ).coerceAtLeast(0)

            val desiredScroll = (
                    firstVisible * stridePx
                    ).roundToInt().coerceIn(0, maxScroll)

            scrollState.scrollTo(desiredScroll)

            withFrameNanos { }

            val itemStart = (target * stridePx).roundToInt()
            val itemEnd = itemStart + cellPx.roundToInt()
            val viewStart = scrollState.value
            val viewEnd = viewStart + viewportPx.roundToInt()

            when {
                itemStart < viewStart -> {
                    scrollState.animateScrollTo(
                        itemStart.coerceIn(0, scrollState.maxValue)
                    )
                }

                itemEnd > viewEnd -> {
                    scrollState.animateScrollTo(
                        (itemEnd - viewportPx.roundToInt())
                            .coerceIn(0, scrollState.maxValue)
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(scrollState)
                .padding(
                    horizontal = SidePadding,
                    vertical = 12.dp
                ),
            horizontalArrangement = Arrangement.spacedBy(CellSpacing),
            verticalAlignment = Alignment.Bottom
        ) {
            groups.forEachIndexed { groupIndex, group ->
                val isTarget = groupIndex == targetGroupIndex

                Column(
                    modifier = Modifier
                        .width(cellWidth)
                        .clip(RoundedCornerShape(12.dp))
                        .bringIntoViewRequester(requesters[groupIndex])
                        .padding(
                            horizontal = 2.dp,
                            vertical = 6.dp
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(barsHeight),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        series.forEachIndexed { seriesIndex, item ->
                            if (seriesIndex > 0) {
                                Spacer(Modifier.width(barGap))
                            }

                            val value = (
                                    group.values[item] ?: 0L
                                    ).coerceAtLeast(0L)

                            val fraction = adaptiveBarFraction(
                                value = value,
                                maxValue = maxValue,
                                medianPositiveValue = medianPositiveValue
                            )

                            val animatedFraction by animateFloatAsState(
                                targetValue = fraction,
                                label = "barHeight-$groupIndex-$seriesIndex"
                            )

                            val isSelected = selectedBar?.let { selection ->
                                selection.first == groupIndex &&
                                        selection.second == item
                            } ?: false

                            val barHeight = if (value > 0L) {
                                (maxBarHeight * animatedFraction)
                                    .coerceAtLeast(MinBarHeight)
                                    .coerceAtMost(maxBarHeight)
                            } else {
                                0.dp
                            }

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(barsHeight)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (isSelected) {
                                            item.color.copy(alpha = 0.12f)
                                        } else {
                                            Color.Transparent
                                        }
                                    )
                                    .clickable {
                                        onBarClick(
                                            groupIndex,
                                            item,
                                            value
                                        )
                                    },
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom
                            ) {
                                if (value > 0L) {
                                    Text(
                                        text = compactAmount(
                                            value,
                                            amountFormat
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(LabelAreaHeight),
                                        color = if (isSelected) {
                                            item.color
                                        } else {
                                            TextPrimary.copy(alpha = 0.8f)
                                        },
                                        fontSize = 9.sp,
                                        lineHeight = 11.sp,
                                        fontWeight = if (isSelected) {
                                            FontWeight.SemiBold
                                        } else {
                                            FontWeight.Normal
                                        },
                                        textAlign = TextAlign.Center,
                                        maxLines = 2
                                    )

                                    Spacer(Modifier.height(3.dp))

                                    Box(
                                        modifier = Modifier
                                            .width(barWidth)
                                            .height(barHeight)
                                            .clip(
                                                RoundedCornerShape(
                                                    topStart = 5.dp,
                                                    topEnd = 5.dp,
                                                    bottomStart = 2.dp,
                                                    bottomEnd = 2.dp
                                                )
                                            )
                                            .background(
                                                if (isSelected) {
                                                    item.color
                                                } else {
                                                    item.color.copy(alpha = 0.82f)
                                                }
                                            )
                                    )
                                }
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(TextPrimary.copy(alpha = 0.12f))
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = group.label,
                        color = if (isTarget) {
                            series.firstOrNull()?.color ?: TextPrimary
                        } else {
                            TextPrimary
                        },
                        fontSize = 11.sp,
                        fontWeight = if (
                            isTarget || selectedBar?.first == groupIndex
                        ) {
                            FontWeight.SemiBold
                        } else {
                            FontWeight.Normal
                        },
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
