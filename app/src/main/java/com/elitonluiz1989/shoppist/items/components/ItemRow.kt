package com.elitonluiz1989.shoppist.items.components

import ItemRowCurrencyText
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons.Default
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxState
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.unit.dp
import com.elitonluiz1989.domain.Item
import com.elitonluiz1989.shoppist.R
import com.elitonluiz1989.shoppist.items.ItemEvent
import com.elitonluiz1989.shoppist.shared.isLargeFontScale
import com.elitonluiz1989.shoppist.ui.theme.ShoppistTheme

@Composable
fun ItemRow(
    snackbarHostState: SnackbarHostState,
    haptics: HapticFeedback,
    onEvent: (ItemEvent) -> Unit,
    item: Item,
) {
    val snackbarMessage = stringResource(R.string.items_screen_item_removed)
    val snackbarActionLabel = stringResource(R.string.items_screen_item_removed_undo)
    var itemPendingToRemove by remember { mutableStateOf<Item?>(null) }
    var itemIsVisible by remember(item.id) { mutableStateOf(true) }

    fun requestRemove() {
        if (itemIsVisible) {
            itemPendingToRemove = item
            itemIsVisible = false
            onEvent(ItemEvent.reset)
        }
    }

    val dismissBoxState = rememberSwipeToDismissBoxState(
        confirmValueChange = {
            if (it == SwipeToDismissBoxValue.EndToStart) {
                requestRemove()
            }

            false
        }
    )

    LaunchedEffect(itemPendingToRemove) {
        itemPendingToRemove?.let { currentItemToRemove ->
            val result = snackbarHostState.showSnackbar(
                message = snackbarMessage,
                actionLabel = snackbarActionLabel,
                duration = SnackbarDuration.Short
            )

            if (result == SnackbarResult.ActionPerformed) {
                itemIsVisible = true
            } else {
                onEvent(ItemEvent.Delete(currentItemToRemove))
            }

            itemPendingToRemove = null
        }
    }

    LaunchedEffect(itemIsVisible, dismissBoxState.currentValue) {
        if (itemIsVisible && dismissBoxState.currentValue != SwipeToDismissBoxValue.Settled) {
            dismissBoxState.reset()
        }
    }

    Column {
        if (itemIsVisible) {
            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
            )
        }

        AnimatedVisibility(
            visible = itemIsVisible,
            exit = shrinkVertically() + fadeOut()
        ) {
            SwipeToDismissBox(
                state = dismissBoxState,
                backgroundContent = {
                    ItemRowBackground(dismissBoxState)
                },
                content = {
                    ItemRowContent(
                        item = item,
                        haptics = haptics,
                        onEvent = onEvent,
                        onRequestDelete = ::requestRemove
                    )
                }
            )
        }
    }
}

@Composable
private fun ItemRowBackground(dismissBoxState: SwipeToDismissBoxState) {
    val color = when (dismissBoxState.dismissDirection) {
        SwipeToDismissBoxValue.EndToStart -> Color.Red
        else -> Color.Transparent
    }

    Box(
        contentAlignment = Alignment.CenterEnd,
        modifier = Modifier
            .fillMaxSize()
            .background(color, RoundedCornerShape(8.dp))
            .padding(16.dp),
    ) {
        Icon(
            imageVector = Default.Delete,
            contentDescription = stringResource(R.string.delete),
            tint = Color.White
        )
    }
}

@Composable
private fun ItemRowContent(
    item: Item,
    haptics: HapticFeedback,
    onEvent: (ItemEvent) -> Unit,
    onRequestDelete: () -> Unit,
) {
    val isLargeFont = isLargeFontScale()
    val editActionLabel = stringResource(R.string.items_screen_item_edit_action)
    val deleteActionLabel = stringResource(R.string.items_screen_item_delete_action)

    val containerModifier = Modifier
        .fillMaxWidth()
        .defaultMinSize(minHeight = 48.dp)
        .background(MaterialTheme.colorScheme.secondary, RoundedCornerShape(8.dp))
        .border(1.dp, MaterialTheme.colorScheme.tertiary, MaterialTheme.shapes.small)
        .combinedClickable(
            onClick = { },
            onLongClickLabel = editActionLabel,
            onLongClick = {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onEvent(ItemEvent.UpdateForm(item))
            },
            onDoubleClick = {
                onEvent(ItemEvent.UpdateForm(item))
            }
        )
        .semantics(mergeDescendants = true) {
            customActions = listOf(
                CustomAccessibilityAction(editActionLabel) {
                    onEvent(ItemEvent.UpdateForm(item))
                    true
                },
                CustomAccessibilityAction(deleteActionLabel) {
                    onRequestDelete()
                    true
                }
            )
        }
        .padding(16.dp)

    if (isLargeFont) {
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = containerModifier
        ) {
            ItemRowText(
                text = item.name,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )

            if (item.total > 0) {
                ItemRowCurrencyText(
                    text = item.total.toString(),
                    textAlign = TextAlign.End,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    softWrap = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    } else {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = containerModifier
        ) {
            ItemRowText(
                text = item.name,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            if (item.total > 0) {
                ItemRowCurrencyText(
                    text = item.total.toString(),
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

@PreviewFontScale
@Composable
fun ItemRowPreview() {
    ShoppistTheme(dynamicColor = false) {
        ItemRowContent(
            item = Item(
                id = 1,
                name = "Café Arábica Torrado Especial 500g",
                quantity = 2,
                price = 2575
            ),
            haptics = androidx.compose.ui.platform.LocalHapticFeedback.current,
            onEvent = {},
            onRequestDelete = {}
        )
    }
}
