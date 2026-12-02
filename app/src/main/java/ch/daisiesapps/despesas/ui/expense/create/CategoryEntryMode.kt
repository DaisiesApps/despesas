package ch.daisiesapps.despesas.ui.expense.create

enum class CategoryEntryMode(
    val compactWhenSelected: Boolean,
    val openPickerOnStart: Boolean
) {
    Browse(compactWhenSelected = false, openPickerOnStart = false),
    Preset(compactWhenSelected = true, openPickerOnStart = false),
    PickFirst(compactWhenSelected = true, openPickerOnStart = true),
}