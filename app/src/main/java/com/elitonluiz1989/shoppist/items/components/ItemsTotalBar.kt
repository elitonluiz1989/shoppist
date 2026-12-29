package com.elitonluiz1989.shoppist.items.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.unit.dp
import com.elitonluiz1989.domain.Item
import com.elitonluiz1989.shoppist.R
import com.elitonluiz1989.shoppist.items.ItemState
import com.elitonluiz1989.shoppist.shared.currencyFormatter
import com.elitonluiz1989.shoppist.shared.getCurrentLocale
import com.elitonluiz1989.shoppist.shared.isLargeFontScale
import com.elitonluiz1989.shoppist.ui.theme.BrandNavy
import com.elitonluiz1989.shoppist.ui.theme.ShoppistTheme

@Composable
fun ItemsTotalBar(
    state: ItemState,
    modifier: Modifier = Modifier
) {
    val total = state.items.sumOf { it.total }
    val checkedCount = state.items.count { it.isChecked }
    val checkedTotal = state.items.filter { it.isChecked }.sumOf { it.total }
    val locale = getCurrentLocale()
    val totalFormatted = currencyFormatter(total.toString(), locale)
    val checkedTotalFormatted = currencyFormatter(checkedTotal.toString(), locale)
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
        val innerModifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .semantics(mergeDescendants = true) {}
            .padding(horizontal = 20.dp, vertical = 14.dp)

        if (isLargeFont) {
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = innerModifier
            ) {
                Text(
                    text = countLabel,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.8f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (showInCartSubtotal) {
                    Text(
                        text = "${stringResource(R.string.items_screen_in_cart_total)}: $checkedTotalFormatted",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFeatureSettings = "tnum"
                        ),
                        color = Color.White.copy(alpha = 0.85f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Text(
                    text = "${stringResource(R.string.items_screen_total)}: $totalFormatted",
                    style = MaterialTheme.typography.titleLarge.copy(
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
                modifier = innerModifier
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
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(0.dp)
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

@PreviewFontScale
@Composable
fun ItemsTotalBarPreview() {
    ShoppistTheme(dynamicColor = false) {
        ItemsTotalBar(
            state = ItemState(
                items = listOf(
                    Item(id = 1, name = "Café", quantity = 2, price = 2575, isChecked = true),
                    Item(id = 2, name = "Leite", quantity = 1, price = 1000, isChecked = false)
                )
            )
        )
    }
}
