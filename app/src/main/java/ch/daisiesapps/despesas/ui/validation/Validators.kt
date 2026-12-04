package ch.daisiesapps.despesas.ui.validation

import ch.daisiesapps.despesas.R
import ch.daisiesapps.despesas.ui.common.UiText
import ch.daisiesapps.despesas.ui.common.centsToDecimal

sealed interface Validation<out T>
data class Valid<T>(val value: T) : Validation<T>
data class Invalid(val message: UiText) : Validation<Nothing>

private const val MAX_DECIMALS = 2
private val amountInputRegex = Regex("^\\d*[.,]?\\d{0,$MAX_DECIMALS}$")

fun isValidAmountInput(text: String): Boolean = amountInputRegex.matches(text)

/** Formats an amount in cents for the text field (e.g. 1250 -> "12.5", 1000 -> "10"). */
fun formatAmountInput(cents: Long): String =
    centsToDecimal(cents).stripTrailingZeros().toPlainString()

/** Parses the text field into an amount in cents. */
fun validateAmount(value: String): Validation<Long> {
    val cents = value.replace(',', '.').toBigDecimalOrNull()
        ?.movePointRight(MAX_DECIMALS)
        ?.runCatching { longValueExact() }
        ?.getOrNull()
    return when {
        cents == null -> Invalid(UiText.Res(R.string.amount_required))
        cents <= 0 -> Invalid(UiText.Res(R.string.amount_must_be_positive))
        else -> Valid(cents)
    }
}

fun validateCategory(id: String?): Validation<String> =
    if (id == null) Invalid(UiText.Res(R.string.category_required)) else Valid(id)
