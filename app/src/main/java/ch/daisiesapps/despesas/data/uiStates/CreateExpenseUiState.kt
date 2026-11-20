package ch.daisiesapps.despesas.data.uiStates

import ch.daisiesapps.despesas.data.models.Category
import ch.daisiesapps.despesas.data.states.FieldState

data class CreateExpenseUiState(
    val amount: FieldState<String> = FieldState(""),
    val category: FieldState<String?> = FieldState(null),
    val description: FieldState<String> = FieldState(""),

    val categories: List<Category> = emptyList(),

    val isSaving: Boolean = false,
    val saveError: String? = null,
) {
    val selectedCategory: Category?
        get() = categories.firstOrNull { it.id == category.value }

    //val canSubmit: Boolean get() = !isSaving && amount.value.isNotBlank()
}