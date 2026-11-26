package ch.daisiesapps.despesas.ui.components

import androidx.annotation.StringRes
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource

@Composable
fun SupportingText(@StringRes error: Int?) {
    Text(text = if (error != null) stringResource(error) else " ")
}