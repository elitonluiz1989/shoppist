package com.elitonluiz1989.shoppist.items.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.unit.dp
import com.elitonluiz1989.shoppist.R
import com.elitonluiz1989.shoppist.items.ItemEvent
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

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .padding(vertical = 8.dp, horizontal = 6.dp)
            .fillMaxWidth()
    ) {
        ItemFormField(
            value = state.form.name,
            onValueChange = { onEvent(ItemEvent.UpdateName(it)) },
            onFocusChanged = { onEvent(ItemEvent.MarkFormAsTouched) },
            label = R.string.items_screen_form_name,
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Next
            ),
            isError = state.form.nameInvalid,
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
                        },
                        modifier = Modifier.weight(0.32f)
                    )

                    PriceField(
                        state = state,
                        onEvent = onEvent,
                        closeKeyboard = ::closeKeyboard,
                        modifier = Modifier
                            .weight(0.68f)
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
                        },
                        modifier = Modifier.weight(0.38f)
                    )

                    PriceField(
                        state = state,
                        onEvent = onEvent,
                        closeKeyboard = ::closeKeyboard,
                        modifier = Modifier.weight(0.62f)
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
        textStyle = TextStyle(textAlign = TextAlign.End),
        isError = state.form.priceInvalid,
        visualTransformation = CurrencyVisualTransformation(),
        modifier = modifier
    )
}

@PreviewFontScale
@Composable
fun ItemFormPreview() {
    ShoppistTheme(dynamicColor = false) {
        val state = ItemState()

        ItemForm(
            state = state,
            onEvent = {}
        )
    }
}
