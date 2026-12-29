package com.elitonluiz1989.shoppist.items.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.unit.dp
import com.elitonluiz1989.shoppist.R
import com.elitonluiz1989.shoppist.items.ItemEvent
import com.elitonluiz1989.shoppist.items.ItemFormData
import com.elitonluiz1989.shoppist.items.ItemState
import com.elitonluiz1989.shoppist.shared.CurrencyVisualTransformation
import com.elitonluiz1989.shoppist.shared.FontScaleTier
import com.elitonluiz1989.shoppist.shared.rememberFontScaleTier
import com.elitonluiz1989.shoppist.ui.theme.ShoppistTheme

@Composable
fun ItemForm(
    state: ItemState,
    onEvent: (ItemEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val fontScaleTier = rememberFontScaleTier()
    val density = LocalDensity.current
    var priceFieldHeightPx by remember(density.fontScale) { mutableIntStateOf(0) }

    fun closeKeyboard() {
        keyboardController?.hide()
        focusManager.clearFocus()
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (state.form.idValid) 1.5.dp else 1.dp,
            color = if (state.form.idValid) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        ),
        shadowElevation = 2.dp,
        modifier = modifier
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth()
        ) {
            AnimatedVisibility(visible = state.form.idValid) {
                EditModeBanner(
                    onCancel = {
                        closeKeyboard()
                        onEvent(ItemEvent.reset)
                    }
                )
            }

            ItemFormField(
                value = state.form.name,
                onValueChange = { onEvent(ItemEvent.UpdateName(it)) },
                onFocusChanged = { onEvent(ItemEvent.MarkFormAsTouched) },
                label = R.string.items_screen_form_name,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Next
                ),
                isError = state.form.nameInvalid,
                showClearButton = true,
                modifier = Modifier.fillMaxWidth()
            )

            when (fontScaleTier) {
                FontScaleTier.Normal -> {
                    val buttonMinHeight = maxOf(56.dp, with(density) { priceFieldHeightPx.toDp() })

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        ItemFormPicker(
                            label = R.string.items_screen_form_quantity,
                            value = state.form.quantity,
                            onValueChange = {
                                closeKeyboard()
                                onEvent(ItemEvent.UpdateQuantity(it))
                            }
                        )

                        PriceField(
                            state = state,
                            onEvent = onEvent,
                            closeKeyboard = ::closeKeyboard,
                            modifier = Modifier
                                .weight(1f)
                                .onSizeChanged { priceFieldHeightPx = it.height }
                        )

                        ItemFormButton(
                            state = state,
                            onEvent = onEvent,
                            closeKeyboard = ::closeKeyboard,
                            modifier = Modifier.heightIn(min = buttonMinHeight)
                        )
                    }
                }

                FontScaleTier.Large -> {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        ItemFormPicker(
                            label = R.string.items_screen_form_quantity,
                            value = state.form.quantity,
                            onValueChange = {
                                closeKeyboard()
                                onEvent(ItemEvent.UpdateQuantity(it))
                            }
                        )

                        PriceField(
                            state = state,
                            onEvent = onEvent,
                            closeKeyboard = ::closeKeyboard,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    ItemFormButton(
                        state = state,
                        onEvent = onEvent,
                        closeKeyboard = ::closeKeyboard,
                        showLabel = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                FontScaleTier.ExtraLarge -> {
                    ItemFormPicker(
                        label = R.string.items_screen_form_quantity,
                        value = state.form.quantity,
                        onValueChange = {
                            closeKeyboard()
                            onEvent(ItemEvent.UpdateQuantity(it))
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    PriceField(
                        state = state,
                        onEvent = onEvent,
                        closeKeyboard = ::closeKeyboard,
                        modifier = Modifier.fillMaxWidth()
                    )

                    ItemFormButton(
                        state = state,
                        onEvent = onEvent,
                        closeKeyboard = ::closeKeyboard,
                        showLabel = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun EditModeBanner(
    onCancel: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 4.dp, top = 2.dp, bottom = 2.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.items_screen_editing_item),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(onClick = onCancel) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = stringResource(R.string.items_screen_cancel_edit),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

@Composable
private fun PriceField(
    state: ItemState,
    onEvent: (ItemEvent) -> Unit,
    closeKeyboard: () -> Unit,
    modifier: Modifier = Modifier
) {
    ItemFormField(
        value = state.form.price,
        onValueChange = { onEvent(ItemEvent.UpdatePrice(it)) },
        onFocusChanged = { onEvent(ItemEvent.MarkFormAsTouched) },
        label = R.string.items_screen_form_price,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number,
            imeAction = ImeAction.Done
        ),
        keyboardActions = KeyboardActions(
            onDone = {
                onEvent(ItemEvent.Submit)
                closeKeyboard()
            }
        ),
        textStyle = TextStyle(
            textAlign = TextAlign.End,
            fontFeatureSettings = "tnum"
        ),
        isError = state.form.priceInvalid,
        visualTransformation = CurrencyVisualTransformation(),
        modifier = modifier
    )
}

@PreviewFontScale
@Composable
fun ItemFormPreview() {
    ShoppistTheme(dynamicColor = false) {
        ItemForm(
            state = ItemState(
                form = ItemFormData(name = "Item", quantity = "2", price = "1590")
            ),
            onEvent = {}
        )
    }
}
