package ch.daisiesapps.despesas.ui.expense.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ch.daisiesapps.despesas.R
import ch.daisiesapps.despesas.data.repository.ExpenseRepository
import ch.daisiesapps.despesas.data.repository.SettingsRepository
import ch.daisiesapps.despesas.model.Category
import ch.daisiesapps.despesas.model.Expense
import ch.daisiesapps.despesas.model.ExpenseWithCategory
import ch.daisiesapps.despesas.ui.common.UiText
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.YearMonth

sealed interface ExpenseListEvent {
    data class DeleteRequested(val expense: Expense) : ExpenseListEvent
    data class ToggleRead(val id: String) : ExpenseListEvent
    data object DeleteConfirmed : ExpenseListEvent
    data object DeleteCancelled : ExpenseListEvent
    data object ErrorDismissed : ExpenseListEvent
    data object PreviousMonth : ExpenseListEvent
    data object NextMonth : ExpenseListEvent
}

data class CategoryTotal(val category: Category?, val amountCents: Long)

data class ExpenseListUiState(
    val month: YearMonth = YearMonth.now(),
    val unread: List<ExpenseWithCategory> = emptyList(),
    val read: List<ExpenseWithCategory> = emptyList(),
    val currency: String = SettingsRepository.DEFAULT_CURRENCY,
    val toDelete: Expense? = null,
    val error: UiText? = null,
    val isLoading: Boolean = true,

    val totalCents: Long = 0,
    val count: Int = 0,
    val breakdown: List<CategoryTotal> = emptyList()
) {
    val isEmpty: Boolean get() = unread.isEmpty() && read.isEmpty()
}

class ExpenseListViewModel(
    private val expenseRepository: ExpenseRepository,
    settingsRepository: SettingsRepository
) : ViewModel() {
    private val selectedMonth = MutableStateFlow(YearMonth.now())

    private data class Local(
        val toDelete: Expense? = null,
        val error: UiText? = null
    )

    private val local = MutableStateFlow(Local())

    @OptIn(ExperimentalCoroutinesApi::class)
    private val items: Flow<List<ExpenseWithCategory>> =
        selectedMonth.flatMapLatest { month ->
            expenseRepository.observeExpensesForMonth(month)
        }

    val state: StateFlow<ExpenseListUiState> = combine(
        selectedMonth,
        items,
        local,
        settingsRepository.observeCurrency()
    ) { month, items, l, currency ->
        val (read, unread) = items.partition { it.expense.isRead }
        val breakdown = items
            .groupBy { it.category?.id }
            .map { (_, group) ->
                CategoryTotal(group.first().category, group.sumOf { it.expense.amountCents })
            }
            .sortedByDescending { it.amountCents }

        ExpenseListUiState(
            month = month,
            unread = unread,
            read = read,
            currency = currency,
            totalCents = items.sumOf { it.expense.amountCents },
            count = items.size,
            breakdown = breakdown,
            toDelete = l.toDelete,
            error = l.error,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ExpenseListUiState()
    )

    fun onEvent(event: ExpenseListEvent) {
        when (event) {
            is ExpenseListEvent.DeleteRequested -> local.update { it.copy(toDelete = event.expense) }
            is ExpenseListEvent.ToggleRead -> toggleRead(event.id)

            ExpenseListEvent.DeleteCancelled -> local.update { it.copy(toDelete = null) }
            ExpenseListEvent.DeleteConfirmed -> confirmDelete()
            ExpenseListEvent.ErrorDismissed -> local.update { it.copy(error = null) }
            ExpenseListEvent.NextMonth -> selectedMonth.update { it.plusMonths(1) }
            ExpenseListEvent.PreviousMonth -> selectedMonth.update { it.minusMonths(1) }
        }
    }

    private fun confirmDelete() {
        val target = local.value.toDelete ?: return
        local.update { it.copy(toDelete = null) }

        viewModelScope.launch {
            try {
                expenseRepository.delete(target)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                local.update { it.copy(error = UiText.Res(R.string.error_delete_failed)) }
            }
        }
    }

    private fun toggleRead(id: String) {
        viewModelScope.launch {
            try {
                expenseRepository.toggleRead(id)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                local.update { it.copy(error = UiText.Res(R.string.error_action_failed)) }
            }
        }
    }
}