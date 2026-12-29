package com.elitonluiz1989.shoppist.items.components

import ItemRowCurrencyText
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxState
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.unit.dp
import com.elitonluiz1989.domain.Item
import com.elitonluiz1989.shoppist.R
import com.elitonluiz1989.shoppist.items.ItemEvent
import com.elitonluiz1989.shoppist.shared.currencyFormatter
import com.elitonluiz1989.shoppist.shared.getCurrentLocale
import com.elitonluiz1989.shoppist.shared.isLargeFontScale
import com.elitonluiz1989.shoppist.ui.theme.ShoppistTheme

@Composable
fun ItemRow(
    snackbarHostState: SnackbarHostState,
    haptics: HapticFeedback,
    onEvent: (ItemEvent) -> Unit,
    item: Item,
    isEditing: Boolean = false,
    modifier: Modifier = Modifier
) {
    val snackbarMessage = stringResource(R.string.items_screen_item_removed)
    val snackbarActionLabel = stringResource(R.string.items_screen_item_removed_undo)
    var itemPendingToRemove by remember { mutableStateOf<Item?>(null) }
    var itemIsVisible by remember(item.id) { mutableStateOf(true) }

    fun requestRemove() {
        if (itemIsVisible) {
            itemPendingToRemove = item
            itemIsVisible = false
            if (isEditing) {
                onEvent(ItemEvent.reset)
            }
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

    AnimatedVisibility(
        visible = itemIsVisible,
        exit = shrinkVertically() + fadeOut(),
        modifier = modifier
    ) {
        SwipeToDismissBox(
            state = dismissBoxState,
            enableDismissFromStartToEnd = false,
            backgroundContent = {
                ItemRowBackground(dismissBoxState)
            },
            content = {
                ItemRowContent(
                    item = item,
                    isEditing = isEditing,
                    haptics = haptics,
                    onEvent = onEvent,
                    onRequestDelete = ::requestRemove
                )
            }
        )
    }
}

@Composable
private fun ItemRowBackground(dismissBoxState: SwipeToDismissBoxState) {
    val isSwipingToDelete = dismissBoxState.targetValue == SwipeToDismissBoxValue.EndToStart ||
        dismissBoxState.dismissDirection == SwipeToDismissBoxValue.EndToStart
    val backgroundColor by animateColorAsState(
        targetValue = if (isSwipingToDelete) MaterialTheme.colorScheme.error else Color.Transparent,
        label = "swipeBackgroundColor"
    )
    val iconScale by animateFloatAsState(
        targetValue = if (dismissBoxState.targetValue == SwipeToDismissBoxValue.EndToStart) 1.15f else 0.9f,
        label = "swipeIconScale"
    )

    Box(
        contentAlignment = Alignment.CenterEnd,
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor, RoundedCornerShape(14.dp))
            .padding(horizontal = 20.dp),
    ) {
        if (isSwipingToDelete) {
            Icon(
                imageVector = Icons.Filled.Delete,
                contentDescription = stringResource(R.string.delete),
                tint = MaterialTheme.colorScheme.onError,
                modifier = Modifier.scale(iconScale)
            )
        }
    }
}

@Composable
private fun ItemRowContent(
    item: Item,
    isEditing: Boolean,
    haptics: HapticFeedback,
    onEvent: (ItemEvent) -> Unit,
    onRequestDelete: () -> Unit,
) {
    val isLargeFont = isLargeFontScale()
    val editActionLabel = stringResource(R.string.items_screen_item_edit_action)
    val deleteActionLabel = stringResource(R.string.items_screen_item_delete_action)
    val toggleCheckLabel = stringResource(R.string.items_screen_toggle_check_action)
    val locale = getCurrentLocale()

    val subtitle = when {
        item.quantity > 1 && item.price > 0 -> stringResource(
            R.string.items_screen_item_unit_price,
            item.quantity.toInt(),
            currencyFormatter(item.price.toString(), locale)
        )

        item.quantity > 1 -> stringResource(
            R.string.items_screen_item_unit_only,
            item.quantity.toInt()
        )

        else -> null
    }

    val containerColor = when {
        isEditing -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
        item.isChecked -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
        else -> MaterialTheme.colorScheme.surface
    }
    val borderColor = when {
        isEditing -> MaterialTheme.colorScheme.primary
        item.isChecked -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
        else -> MaterialTheme.colorScheme.outlineVariant
    }
    val titleColor = if (item.isChecked) {
        MaterialTheme.colorScheme.onSurfaceVariant
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val priceColor = if (item.isChecked) {
        MaterialTheme.colorScheme.onSurfaceVariant
    } else {
        MaterialTheme.colorScheme.primary
    }
    val textDecoration = if (item.isChecked) TextDecoration.LineThrough else null

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        border = BorderStroke(if (isEditing) 1.5.dp else 1.dp, borderColor),
        shadowElevation = if (item.isChecked) 0.dp else 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        val cardModifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .combinedClickable(
                onClickLabel = toggleCheckLabel,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onEvent(ItemEvent.ToggleChecked(item))
                },
                onLongClickLabel = editActionLabel,
                onLongClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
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
            .padding(start = 4.dp, end = 4.dp, top = 8.dp, bottom = 8.dp)

        if (isLargeFont) {
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = cardModifier
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = item.isChecked,
                        onCheckedChange = null,
                        colors = CheckboxDefaults.colors(
                            checkedColor = MaterialTheme.colorScheme.primary,
                            uncheckedColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )

                    Column(
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp)
                    ) {
                        ItemRowText(
                            text = item.name,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis,
                            color = titleColor,
                            textDecoration = textDecoration,
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (subtitle != null) {
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFeatureSettings = "tnum"
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp)
                ) {
                    if (item.total > 0) {
                        ItemRowCurrencyText(
                            text = item.total.toString(),
                            textAlign = TextAlign.End,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            softWrap = true,
                            color = priceColor,
                            textDecoration = textDecoration,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    IconButton(onClick = { onEvent(ItemEvent.UpdateForm(item)) }) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = "$editActionLabel: ${item.name}",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = cardModifier
            ) {
                Checkbox(
                    checked = item.isChecked,
                    onCheckedChange = null,
                    colors = CheckboxDefaults.colors(
                        checkedColor = MaterialTheme.colorScheme.primary,
                        uncheckedColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                ) {
                    ItemRowText(
                        text = item.name,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        color = titleColor,
                        textDecoration = textDecoration
                    )

                    if (subtitle != null) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFeatureSettings = "tnum"
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (item.total > 0) {
                    ItemRowCurrencyText(
                        text = item.total.toString(),
                        textAlign = TextAlign.End,
                        maxLines = 1,
                        softWrap = false,
                        color = priceColor,
                        textDecoration = textDecoration
                    )
                }

                IconButton(onClick = { onEvent(ItemEvent.UpdateForm(item)) }) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = "$editActionLabel: ${item.name}",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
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
                price = 2575,
                isChecked = false
            ),
            isEditing = false,
            haptics = LocalHapticFeedback.current,
            onEvent = {},
            onRequestDelete = {}
        )
    }
}
