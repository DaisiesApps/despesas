package ch.daisiesapps.despesas.data.validators

sealed interface Validation<out T>
data class Valid<T>(val value: T) : Validation<T>
data class Invalid(val message: String) : Validation<Nothing>

fun validateAmount(v: String): Validation<Double> {
    val d = v.replace(',', '.').toDoubleOrNull()
    return when {
        d == null -> Invalid("Amount invalid")
        d < 0 -> Invalid("Amount must be positive")
        else -> Valid(d)
    }
}

fun validateCategory(c: String?): Validation<String> {
    return when {
        c == null -> Invalid("Category required")
        else -> Valid(c)
    }
}