package ch.daisiesapps.despesas.ui.settings

import java.util.Currency

val supportedCurrencies = listOf(
    "CHF", "EUR", "USD", "GBP", "CAD", "AUD",
    "JPY", "CNY", "SEK", "NOK", "DKK", "PLN",
)

fun currencyDisplayName(code: String): String =
    runCatching { Currency.getInstance(code).displayName }.getOrDefault(code)