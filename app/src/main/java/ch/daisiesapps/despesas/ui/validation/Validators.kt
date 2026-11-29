package ch.daisiesapps.despesas.ui.validation

import ch.daisiesapps.despesas.R
import ch.daisiesapps.despesas.ui.common.UiText
import java.math.BigDecimal

sealed interface Validation<out T>
data class Valid<T>(val value: T) : Validation<T>
data class Invalid(val message: UiText) : Validation<Nothing>

private const val MAX_DECIMALS = 2
private val amountInputRegex = Regex("^\\d*[.,]?\\d{0,$MAX_DECIMALS}$")

fun isValidAmountInput(text: String): Boolean = amountInputRegex.matches(text)

// validation/AmountRules.kt
fun formatAmountInput(amount: Double): String =
    BigDecimal.valueOf(amount).stripTrailingZeros().toPlainString()

fun validateAmount(value: String): Validation<Double> {
    val d = value.replace(',', '.').toDoubleOrNull()
    return when {
        d == null -> Invalid(UiText.Res(R.string.amount_required))
        d < 0 -> Invalid(UiText.Res(R.string.amount_must_be_positive))
        else -> Valid(d)
    }
}

fun validateCategory(id: String?): Validation<String> {
    return when {
        id == null -> Invalid(UiText.Res(R.string.category_required))
        else -> Valid(id)
    }
}