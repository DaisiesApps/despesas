package ch.daisiesapps.despesas.data.validators

import androidx.annotation.StringRes
import ch.daisiesapps.despesas.R
import ch.daisiesapps.despesas.ui.UiText

sealed interface Validation<out T>
data class Valid<T>(val value: T) : Validation<T>
data class Invalid(val message: UiText) : Validation<Nothing>

fun validateAmount(v: String): Validation<Double> {
    val d = v.replace(',', '.').toDoubleOrNull()
    return when {
        d == null -> Invalid(UiText.Res(R.string.amount_required))
        d < 0 -> Invalid(UiText.Res(R.string.amount_must_be_positive))
        else -> Valid(d)
    }
}

fun validateCategory(c: String?): Validation<String> {
    return when {
        c == null -> Invalid(UiText.Res(R.string.category_required))
        else -> Valid(c)
    }
}