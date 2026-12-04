package ch.daisiesapps.despesas.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalConfiguration
import java.math.BigDecimal
import java.util.Locale

private const val CENTS_SCALE = 2

fun centsToDecimal(cents: Long): BigDecimal = BigDecimal.valueOf(cents, CENTS_SCALE)

fun formatAmount(currency: String, cents: Long, locale: Locale): String =
    String.format(locale, "%s %,.2f", currency, centsToDecimal(cents))

@Composable
@ReadOnlyComposable
fun formatAmount(currency: String, cents: Long): String =
    formatAmount(currency, cents, LocalConfiguration.current.locales[0])
