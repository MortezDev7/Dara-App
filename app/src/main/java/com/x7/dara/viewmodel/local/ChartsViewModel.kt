package com.x7.dara.viewmodel.local

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.x7.dara.model.database.transaction.TransactionEntity
import com.x7.dara.model.database.transaction.TransactionType
import com.x7.dara.repository.local.TransactionDaoRepository
import com.x7.dara.ui.components.ui.charts.ChartGroup
import com.x7.dara.ui.components.ui.charts.ChartSeries
import com.x7.dara.ui.state.DataUiState
import com.x7.dara.utils.PersianDateUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.util.Calendar
import javax.inject.Inject

enum class ChartsPeriod {
    YEAR,
    MONTH,
    WEEK,
    DAY
}

enum class ChartsTab {
    GENERAL,
    EXPENSE,
    INCOME
}


data class ChartsUiState(
    val transactionsState: DataUiState<List<TransactionEntity>> =
        DataUiState(isLoading = true),
    val selectedTab: ChartsTab = ChartsTab.GENERAL,
    val selectedPeriod: ChartsPeriod = ChartsPeriod.MONTH,
    val selectedYear: Int =
        PersianDateUtils.fromMillis(System.currentTimeMillis()).year,
    val referenceMillis: Long = System.currentTimeMillis()
)

@HiltViewModel
class ChartsViewModel @Inject constructor(
    private val repository: TransactionDaoRepository
) : ViewModel() {

    private val selectedTab =
        MutableStateFlow(ChartsTab.GENERAL)

    private val selectedPeriod =
        MutableStateFlow(ChartsPeriod.MONTH)

    private val selectedYear = MutableStateFlow(
        PersianDateUtils.fromMillis(
            System.currentTimeMillis()
        ).year
    )

    private val referenceMillis =
        MutableStateFlow(System.currentTimeMillis())

    private val transactionsState:
            StateFlow<DataUiState<List<TransactionEntity>>> =
        repository.getAll()
            .map { transactions ->
                DataUiState(
                    isLoading = false,
                    data = transactions
                )
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = DataUiState(isLoading = true)
            )

    val uiState: StateFlow<ChartsUiState> =
        combine(
            transactionsState,
            selectedTab,
            selectedPeriod,
            selectedYear,
            referenceMillis
        ) { transactions, tab, period, year, reference ->
            ChartsUiState(
                transactionsState = transactions,
                selectedTab = tab,
                selectedPeriod = period,
                selectedYear = year,
                referenceMillis = reference
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ChartsUiState()
        )

    fun selectTab(tab: ChartsTab) {
        selectedTab.value = tab
    }

    fun selectPeriod(period: ChartsPeriod) {
        selectedPeriod.value = period
    }


    fun selectGroup(groupIndex: Int, groupLabel: String) {
        val current = PersianDateUtils.fromMillis(referenceMillis.value)

        when (selectedPeriod.value) {
            ChartsPeriod.YEAR -> {
                val year = groupLabel.toIntOrNull() ?: return
                setPersianDate(year, current.month, current.day)
            }

            ChartsPeriod.MONTH -> {
                setPersianDate(
                    selectedYear.value,
                    groupIndex + 1,
                    current.day
                )
            }

            ChartsPeriod.WEEK -> {
                val date = PersianDateUtils.fromMillis(
                    referenceMillis.value
                )

                val startDay = groupIndex.coerceAtLeast(0) * 7 + 1

                setPersianDate(
                    date.year,
                    date.month,
                    startDay.coerceAtMost(
                        PersianDateUtils.daysInMonth(date.year, date.month)
                    )
                )
            }

            ChartsPeriod.DAY -> {
                setPersianDate(
                    current.year,
                    current.month,
                    groupIndex + 1
                )
            }
        }
    }

    private fun setPersianDate(year: Int, month: Int, day: Int) {
        val safeDay = day.coerceIn(
            1,
            PersianDateUtils.daysInMonth(year, month)
        )

        referenceMillis.value = PersianDateUtils.persianToMillis(
            year,
            month,
            safeDay
        )

        selectedYear.value = year
    }

    fun movePeriod(direction: Int) {
        if (direction == 0) return

        when (selectedPeriod.value) {
            ChartsPeriod.YEAR -> {
            }

            ChartsPeriod.MONTH -> {
                moveToAdjacentPersianMonth(direction)
            }

            ChartsPeriod.WEEK -> {
                moveByDays(direction * 7)
            }

            ChartsPeriod.DAY -> {
                moveByDays(direction)
            }
        }
    }

    private fun moveByDays(days: Int) {
        if (days == 0) return

        val calendar = Calendar.getInstance().apply {
            timeInMillis = referenceMillis.value
            add(Calendar.DAY_OF_MONTH, days)
        }

        referenceMillis.value = calendar.timeInMillis
        selectedYear.value =
            PersianDateUtils.fromMillis(
                referenceMillis.value
            ).year
    }

    private fun moveToAdjacentPersianMonth(direction: Int) {
        val current = PersianDateUtils.fromMillis(
            referenceMillis.value
        )

        val absoluteMonth =
            current.year * 12 + (current.month - 1) + direction

        val targetYear = Math.floorDiv(absoluteMonth, 12)
        val targetMonth = Math.floorMod(absoluteMonth, 12) + 1

        setPersianDate(targetYear, targetMonth, current.day)
    }

    fun visibleSeries(tab: ChartsTab): List<ChartSeries> {
        return when (tab) {
            ChartsTab.GENERAL -> listOf(
                ChartSeries.Income,
                ChartSeries.Expense
            )

            ChartsTab.EXPENSE -> listOf(ChartSeries.Expense)

            ChartsTab.INCOME -> listOf(ChartSeries.Income)
        }
    }

    fun buildGroups(
        transactions: List<TransactionEntity>,
        period: ChartsPeriod,
        year: Int,
        reference: Long
    ): List<ChartGroup> {
        val validTransactions = transactions.filter {
            it.type == TransactionType.INCOME ||
                    it.type == TransactionType.EXPENSE
        }

        return when (period) {
            ChartsPeriod.YEAR ->
                buildYearGroups(validTransactions, year)

            ChartsPeriod.MONTH ->
                buildMonthGroups(validTransactions, year)

            ChartsPeriod.WEEK ->
                buildWeekGroups(validTransactions, reference)

            ChartsPeriod.DAY ->
                buildDayGroups(validTransactions, reference)
        }
    }

    fun targetGroupIndex(
        groups: List<ChartGroup>,
        period: ChartsPeriod,
        year: Int,
        reference: Long
    ): Int? {
        if (groups.isEmpty()) return null

        val date = PersianDateUtils.fromMillis(reference)

        return when (period) {
            ChartsPeriod.YEAR -> {
                groups.indexOfFirst {
                    it.label == year.toString()
                }.takeIf { it >= 0 }
            }

            ChartsPeriod.MONTH -> {
                (date.month - 1).takeIf {
                    it in groups.indices
                }
            }

            ChartsPeriod.WEEK -> {
                ((date.day - 1) / 7).takeIf {
                    it in groups.indices
                }
            }

            ChartsPeriod.DAY -> {
                (date.day - 1).takeIf {
                    it in groups.indices
                }
            }
        }
    }

    fun monthLabel(reference: Long): String {
        val date = PersianDateUtils.fromMillis(reference)

        return "${PersianDateUtils.monthName(date.month)} ${date.year}"
    }

    fun dayLabel(reference: Long): String {
        val date = PersianDateUtils.fromMillis(reference)

        return "${date.day} ${PersianDateUtils.monthName(date.month)} ${date.year}"
    }

    private fun buildYearGroups(
        transactions: List<TransactionEntity>,
        selectedYear: Int
    ): List<ChartGroup> {
        val years = (
                transactions.map {
                    PersianDateUtils.fromMillis(it.date).year
                } + selectedYear
                ).distinct().sorted()

        return years.map { year ->
            groupForRange(
                label = year.toString(),
                transactions = transactions,
                startMillis = PersianDateUtils.persianToMillis(
                    year, 1, 1
                ),
                endMillis = PersianDateUtils.persianToMillis(
                    year + 1, 1, 1
                )
            )
        }
    }

    private fun buildMonthGroups(
        transactions: List<TransactionEntity>,
        year: Int
    ): List<ChartGroup> {
        return (1..12).map { month ->
            val start = PersianDateUtils.persianToMillis(
                year, month, 1
            )

            val end = if (month == 12) {
                PersianDateUtils.persianToMillis(
                    year + 1, 1, 1
                )
            } else {
                PersianDateUtils.persianToMillis(
                    year, month + 1, 1
                )
            }

            groupForRange(
                label = PersianDateUtils.monthName(month),
                transactions = transactions,
                startMillis = start,
                endMillis = end
            )
        }
    }

    private fun buildWeekGroups(
        transactions: List<TransactionEntity>,
        reference: Long
    ): List<ChartGroup> {
        val date = PersianDateUtils.fromMillis(reference)

        val daysInMonth = PersianDateUtils.daysInMonth(
            date.year,
            date.month
        )

        return (1..daysInMonth step 7).map { startDay ->
            val endDay = minOf(startDay + 6, daysInMonth)

            val startMillis = PersianDateUtils.persianToMillis(
                date.year,
                date.month,
                startDay
            )

            val endMillis = if (endDay == daysInMonth) {
                if (date.month == 12) {
                    PersianDateUtils.persianToMillis(
                        date.year + 1,
                        1,
                        1
                    )
                } else {
                    PersianDateUtils.persianToMillis(
                        date.year,
                        date.month + 1,
                        1
                    )
                }
            } else {
                PersianDateUtils.persianToMillis(
                    date.year,
                    date.month,
                    endDay + 1
                )
            }

            groupForRange(
                label = "$startDay تا $endDay ${PersianDateUtils.monthName(date.month)}",
                transactions = transactions,
                startMillis = startMillis,
                endMillis = endMillis
            )
        }
    }

    private fun buildDayGroups(
        transactions: List<TransactionEntity>,
        reference: Long
    ): List<ChartGroup> {
        val date = PersianDateUtils.fromMillis(reference)

        val daysInMonth = PersianDateUtils.daysInMonth(
            date.year,
            date.month
        )

        return (1..daysInMonth).map { day ->
            val start = PersianDateUtils.persianToMillis(
                date.year,
                date.month,
                day
            )

            val end = if (day == daysInMonth) {
                if (date.month == 12) {
                    PersianDateUtils.persianToMillis(
                        date.year + 1, 1, 1
                    )
                } else {
                    PersianDateUtils.persianToMillis(
                        date.year, date.month + 1, 1
                    )
                }
            } else {
                PersianDateUtils.persianToMillis(
                    date.year,
                    date.month,
                    day + 1
                )
            }

            groupForRange(
                label = day.toString(),
                transactions = transactions,
                startMillis = start,
                endMillis = end
            )
        }
    }

    private fun groupForRange(
        label: String,
        transactions: List<TransactionEntity>,
        startMillis: Long,
        endMillis: Long
    ): ChartGroup {
        val rangeTransactions = transactions.filter {
            it.date >= startMillis && it.date < endMillis
        }

        val income = rangeTransactions
            .asSequence()
            .filter { it.type == TransactionType.INCOME }
            .sumOf { it.amount }

        val expense = rangeTransactions
            .asSequence()
            .filter { it.type == TransactionType.EXPENSE }
            .sumOf { it.amount }

        return ChartGroup(
            label = label,
            values = mapOf(
                ChartSeries.Income to income,
                ChartSeries.Expense to expense
            )
        )
    }

    fun resetToToday() {
        val today = System.currentTimeMillis()

        referenceMillis.value = today
        selectedYear.value = PersianDateUtils.fromMillis(today).year
    }
}