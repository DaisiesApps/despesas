package ch.daisiesapps.despesas.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import ch.daisiesapps.despesas.R

@Preview(widthDp = 360, heightDp = 400)
@Composable
private fun PopupScreenPreview() {
    PopupScreen({ }, { _, _, _ -> })
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PopupScreen(
    onDismiss: () -> Unit,
    onConfirmation: (category: String, amount: Double, description: String) -> Unit
) {
    val categoryPlaceholder = stringResource(R.string.dialog_placeholder)

    data class CategoryItem(val id: Int, val name: String, val icon: ImageVector)

    // TODO - Get from prefs
    val categories = listOf(
        CategoryItem(1, stringResource(R.string.category_food), Icons.Default.ShoppingCart),
        CategoryItem(2, stringResource(R.string.category_transport), Icons.Default.DirectionsCar),
        CategoryItem(3, stringResource(R.string.category_leisure), Icons.Default.SportsEsports),
        CategoryItem(4, stringResource(R.string.category_health), Icons.Default.LocalHospital)
    )

    var amount by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf(categoryPlaceholder) }
    var selectedIcon by remember { mutableStateOf(Icons.Default.Category) }

    val amountValue: Double = amount.replace(',', '.').toDoubleOrNull() ?: 0.0
    val isAmountValid = amountValue > 0.0

    val isCategoryValid = selectedCategory != categoryPlaceholder
    val isFormValid = isCategoryValid && isAmountValid

    // TODO - get currency from settings
    val currency = "CHF"
    val decimalRegex = "^\\d*[.,]?\\d{0,2}$"

    Dialog(onDismissRequest = { onDismiss() }) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight(),
            shape = RoundedCornerShape(16.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.Start,
            ) {
                Text(
                    text = stringResource(R.string.dialog_description),
                    modifier = Modifier.padding(
                        start = 16.dp,
                        top = 16.dp,
                        end = 16.dp,
                        bottom = 16.dp
                    )
                )

                OutlinedTextField(
                    modifier = Modifier
                        .padding(
                            start = 16.dp,
                            top = 0.dp,
                            end = 16.dp,
                            bottom = 16.dp
                        )
                        .fillMaxWidth(),
                    value = amount,
                    onValueChange = { newValue ->
                        val regex = Regex(decimalRegex)
                        if (newValue.isEmpty() || newValue.matches(regex)) {
                            amount = newValue
                        }
                    },
                    label = { Text(stringResource(R.string.dialog_amount_label)) },
                    leadingIcon = {
                        Icon(Icons.Default.CurrencyRupee, contentDescription = null)
                    },
                    trailingIcon = {
                        Text(
                            text = currency,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )

                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded },
                    modifier = Modifier.padding(
                        start = 16.dp,
                        top = 0.dp,
                        end = 16.dp,
                        bottom = 16.dp
                    )
                ) {
                    OutlinedTextField(
                        value = selectedCategory,
                        onValueChange = {},
                        label = { Text(stringResource(R.string.dialog_category_label)) },
                        singleLine = true,
                        readOnly = true,
                        leadingIcon = {
                            Icon(
                                imageVector = selectedIcon,
                                contentDescription = null
                            )
                        },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )

                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        categories.forEach { category ->
                            DropdownMenuItem(
                                text = { Text(category.name) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = category.icon,
                                        contentDescription = null
                                    )
                                },
                                onClick = {
                                    selectedCategory = category.name
                                    selectedIcon = category.icon
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    modifier = Modifier
                        .padding(
                            start = 16.dp,
                            top = 0.dp,
                            end = 16.dp,
                            bottom = 16.dp
                        )
                        .fillMaxWidth(),
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(stringResource(R.string.dialog_description_label)) },
                    leadingIcon = {
                        Icon(Icons.Default.Edit, contentDescription = null)
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                    singleLine = true
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                ) {
                    TextButton(
                        onClick = { onDismiss() },
                        modifier = Modifier.padding(8.dp),
                    ) {
                        Text(stringResource(R.string.dialog_dismiss))
                    }
                    TextButton(
                        onClick = { onConfirmation(selectedCategory, amountValue, description) },
                        enabled = isFormValid,
                        modifier = Modifier.padding(8.dp),
                    ) {
                        Text(stringResource(R.string.dialog_confirm))
                    }
                }
            }
        }
    }
}