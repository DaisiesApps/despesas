package ch.daisiesapps.despesas.ui.expense.create

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ch.daisiesapps.despesas.R
import ch.daisiesapps.despesas.ui.common.UiText

/** Large, centered, frameless amount field with the currency above it. */
@Composable
fun AmountInput(
    value: String,
    onValueChange: (String) -> Unit,
    currency: String,
    error: UiText?,
    focusRequester: FocusRequester,
    modifier: Modifier = Modifier,
) {
    var focused by remember { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme
    val textStyle = MaterialTheme.typography.displayMedium.copy(
        fontWeight = FontWeight.SemiBold,
        textAlign = TextAlign.Center,
        color = colors.onSurface,
    )
    val underlineColor = when {
        error != null -> colors.error
        focused -> colors.primary
        else -> colors.outlineVariant
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = currency,
            style = MaterialTheme.typography.titleMedium,
            color = colors.onSurfaceVariant,
        )

        TextField(
            value = value,
            onValueChange = onValueChange,
            textStyle = textStyle,
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal,
                imeAction = ImeAction.Next,
            ),
            placeholder = {
                Text(
                    text = stringResource(R.string.amount_placeholder),
                    style = textStyle.copy(color = colors.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            // Frameless: no container, no indicator (we draw our own short underline)
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                errorContainerColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                errorIndicatorColor = Color.Transparent,
                cursorColor = colors.primary,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusRequester)
                .onFocusChanged { focused = it.isFocused },
        )

        HorizontalDivider(
            modifier = Modifier
                .padding(top = 4.dp)
                .width(160.dp),
            thickness = 2.dp,
            color = underlineColor,
        )

        // Always reserve the line so the form doesn't jump when an error appears
        Text(
            text = error?.asString() ?: " ",
            style = MaterialTheme.typography.bodySmall,
            color = colors.error,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}
