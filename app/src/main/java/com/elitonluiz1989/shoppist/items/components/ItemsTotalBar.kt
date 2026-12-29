package com.elitonluiz1989.shoppist.items.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.unit.dp
import com.elitonluiz1989.domain.Item
import com.elitonluiz1989.domain.ShoppingList
import com.elitonluiz1989.shoppist.R
import com.elitonluiz1989.shoppist.items.ItemState
import com.elitonluiz1989.shoppist.shared.currencyFormatter
import com.elitonluiz1989.shoppist.shared.getCurrentLocale
import com.elitonluiz1989.shoppist.shared.isLargeFontScale
import com.elitonluiz1989.shoppist.ui.theme.BrandBlueLight
import com.elitonluiz1989.shoppist.ui.theme.BrandNavy
import com.elitonluiz1989.shoppist.ui.theme.ShoppistTheme
import kotlin.math.abs

private val BudgetWarningColor = Color(0xFFFBBF24)
private val BudgetOverColor = Color(0xFFFCA5A5)

@Composable
fun ItemsTotalBar(
    state: ItemState,
    modifier: Modifier = Modifier,
    onBudgetClick: () -> Unit = {}
) {
    val total = state.totalCents
    val checkedCount = state.items.count { it.isChecked }
    val checkedTotal = state.checkedTotalCents
    val budget = state.currentBudgetCents
    val locale = getCurrentLocale()
    val totalFormatted = currencyFormatter(total, locale)
    val checkedTotalFormatted = currencyFormatter(checkedTotal, locale)
    val isLargeFont = isLargeFontScale()

    val countLabel = when {
        checkedCount > 0 -> stringResource(
            R.string.items_screen_cart_progress,
            checkedCount,
            state.items.size
        )

        state.items.size == 1 -> stringResource(
            R.string.items_screen_item_count_one,
            state.items.size
        )

        else -> stringResource(
            R.string.items_screen_item_count_other,
            state.items.size
        )
    }

    val showInCartSubtotal = checkedCount > 0 && checkedTotal > 0 && checkedTotal != total

    Surface(
        color = BrandNavy,
        contentColor = Color.White,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        shadowElevation = 8.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(if (isLargeFont) 6.dp else 10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = if (isLargeFont) 10.dp else 14.dp)
        ) {
            if (budget != null && budget > 0L) {
                BudgetProgressSection(
                    totalCents = total,
                    budgetCents = budget,
                    locale = locale,
                    isLargeFont = isLargeFont,
                    onClick = onBudgetClick
                )
            }

            val summaryModifier = Modifier
                .fillMaxWidth()
                .semantics(mergeDescendants = true) {}

            if (isLargeFont) {
                val metaLine = if (showInCartSubtotal) {
                    "$countLabel · ${stringResource(R.string.items_screen_in_cart_total)}: $checkedTotalFormatted"
                } else {
                    countLabel
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = summaryModifier
                ) {
                    Text(
                        text = metaLine,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFeatureSettings = "tnum"
                        ),
                        color = Color.White.copy(alpha = 0.82f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = "${stringResource(R.string.items_screen_total)}: $totalFormatted",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFeatureSettings = "tnum"
                        ),
                        color = Color.White,
                        textAlign = TextAlign.End,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = summaryModifier
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 12.dp)
                    ) {
                        Text(
                            text = countLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White.copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        if (showInCartSubtotal) {
                            Text(
                                text = "${stringResource(R.string.items_screen_in_cart_total)}: $checkedTotalFormatted",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFeatureSettings = "tnum"
                                ),
                                color = Color.White.copy(alpha = 0.78f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = stringResource(R.string.items_screen_total),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.78f),
                            maxLines = 1
                        )

                        Text(
                            text = totalFormatted,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFeatureSettings = "tnum"
                            ),
                            color = Color.White,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BudgetProgressSection(
    totalCents: Long,
    budgetCents: Long,
    locale: java.util.Locale,
    isLargeFont: Boolean,
    onClick: () -> Unit
) {
    val ratio = totalCents.toFloat() / budgetCents.toFloat()
    val progress = ratio.coerceIn(0f, 1f)
    val diff = budgetCents - totalCents
    val indicatorColor = when {
        ratio > 1f -> BudgetOverColor
        ratio >= 0.8f -> BudgetWarningColor
        else -> BrandBlueLight
    }

    val budgetFormatted = currencyFormatter(budgetCents, locale)
    val statusText = if (diff >= 0L) {
        stringResource(R.string.items_screen_budget_remaining, currencyFormatter(diff, locale))
    } else {
        stringResource(R.string.items_screen_budget_over, currencyFormatter(abs(diff), locale))
    }
    val budgetLabel = "${stringResource(R.string.items_screen_budget)}: $budgetFormatted"

    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .semantics(mergeDescendants = true) {}
            .padding(vertical = 2.dp)
    ) {
        if (isLargeFont) {
            Text(
                text = budgetLabel,
                style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                color = Color.White.copy(alpha = 0.82f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = statusText,
                style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                color = indicatorColor,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        } else {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = budgetLabel,
                    style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                    color = Color.White.copy(alpha = 0.82f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = statusText,
                    style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                    color = indicatorColor,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }

        LinearProgressIndicator(
            progress = { progress },
            color = indicatorColor,
            trackColor = Color.White.copy(alpha = 0.2f),
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
        )
    }
}

@PreviewFontScale
@Composable
fun ItemsTotalBarPreview() {
    ShoppistTheme(dynamicColor = false) {
        ItemsTotalBar(
            state = ItemState(
                lists = listOf(ShoppingList(id = 1, name = "Mercado", budgetCents = 10000)),
                selectedListId = 1,
                items = listOf(
                    Item(id = 1, name = "Café", quantity = 2, price = 2575, isChecked = true),
                    Item(id = 2, name = "Leite", quantity = 1, price = 3500, isChecked = false)
                )
            )
        )
    }
}
