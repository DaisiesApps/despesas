package ch.daisiesapps.despesas.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ch.daisiesapps.despesas.R
import ch.daisiesapps.despesas.ui.common.colors
import ch.daisiesapps.despesas.ui.common.formatAmount
import ch.daisiesapps.despesas.ui.common.label
import ch.daisiesapps.despesas.ui.expense.list.CategoryTotal

private const val MAX_CATEGORIES = 4

private data class Segment(val label: String, val amountCents: Long, val color: Color)

@Composable
fun MonthSummary(
    totalCents: Long,
    currency: String,
    breakdown: List<CategoryTotal>,
    modifier: Modifier = Modifier
) {
    // breakdown is already sorted by amount (descending) in the ViewModel
    val top = breakdown
        .mapNotNull { t -> t.category?.let { it to t.amountCents } }
        .take(MAX_CATEGORIES)
    val othersCents = totalCents - top.sumOf { it.second }

    val segments = buildList {
        top.forEach { (category, amount) ->
            add(Segment(category.label.asString(), amount, category.color.colors().content))
        }
        if (othersCents > 0) {
            add(
                Segment(
                    stringResource(R.string.summary_others),
                    othersCents,
                    MaterialTheme.colorScheme.outline
                )
            )
        }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        )
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = stringResource(R.string.summary_month_total),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = formatAmount(currency, totalCents),
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.SemiBold,
            )

            if (segments.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .padding(top = 16.dp)
                        .fillMaxWidth()
                        .height(12.dp)
                        .clip(CircleShape),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    segments.forEach { segment ->
                        Box(
                            modifier = Modifier
                                .weight(segment.amountCents.toFloat())
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(segment.color)
                        )
                    }
                }

                FlowRow(
                    modifier = Modifier.padding(top = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    segments.forEach { segment ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(segment.color)
                            )
                            Text(
                                text = segment.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(start = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
