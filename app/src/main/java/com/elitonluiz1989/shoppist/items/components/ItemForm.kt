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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SuggestionChip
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.unit.dp
import com.elitonluiz1989.domain.ItemSuggestion
import com.elitonluiz1989.domain.UnitType
import com.elitonluiz1989.shoppist.R
import com.elitonluiz1989.shoppist.items.ItemEvent
import com.elitonluiz1989.shoppist.items.ItemFormData
import com.elitonluiz1989.shoppist.items.ItemState
import com.elitonluiz1989.shoppist.shared.CurrencyVisualTransformation
import com.elitonluiz1989.shoppist.shared.FontScaleTier
import com.elitonluiz1989.shoppist.shared.WeightVisualTransformation
import com.elitonluiz1989.shoppist.shared.currencyFormatter
import com.elitonluiz1989.shoppist.shared.getCurrentLocale
import com.elitonluiz1989.shoppist.shared.rememberFontScaleTier
import com.elitonluiz1989.shoppist.ui.theme.ShoppistTheme
import java.util.Locale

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
    val locale = getCurrentLocale()
    val currencyTransformation = remember(locale) { CurrencyVisualTransformation(locale) }
    val weightTransformation = remember(locale) { WeightVisualTransformation(locale) }
    var priceFieldHeightPx by remember(density.fontScale) { mutableIntStateOf(0) }
    val suggestions = state.matchingSuggestions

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
                        onEvent(ItemEvent.Reset)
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

            AnimatedVisibility(visible = suggestions.isNotEmpty()) {
                SuggestionsRow(
                    suggestions = suggestions,
                    locale = locale,
                    onSelect = { onEvent(ItemEvent.ApplySuggestion(it)) }
                )
            }

            UnitTypeRow(
                selectedUnitType = state.form.unitType,
                onSelectUnitType = { onEvent(ItemEvent.UpdateUnitType(it)) }
            )

            when (fontScaleTier) {
                FontScaleTier.Normal -> {
                    val buttonMinHeight = maxOf(56.dp, with(density) { priceFieldHeightPx.toDp() })

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        QuantityOrWeightInput(
                            state = state,
                            onEvent = onEvent,
                            weightTransformation = weightTransformation,
                            closeKeyboard = ::closeKeyboard,
                            modifier = if (state.form.unitType == UnitType.KILOGRAM) {
                                Modifier.weight(0.46f)
                            } else {
                                Modifier
                            }
                        )

                        PriceField(
                            state = state,
                            onEvent = onEvent,
                            currencyTransformation = currencyTransformation,
                            closeKeyboard = ::closeKeyboard,
                            modifier = Modifier
                                .weight(if (state.form.unitType == UnitType.KILOGRAM) 0.54f else 1f)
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
                        QuantityOrWeightInput(
                            state = state,
                            onEvent = onEvent,
                            weightTransformation = weightTransformation,
                            closeKeyboard = ::closeKeyboard,
                            modifier = if (state.form.unitType == UnitType.KILOGRAM) {
                                Modifier.weight(0.48f)
                            } else {
                                Modifier
                            }
                        )

                        PriceField(
                            state = state,
                            onEvent = onEvent,
                            currencyTransformation = currencyTransformation,
                            closeKeyboard = ::closeKeyboard,
                            modifier = Modifier.weight(
                                if (state.form.unitType == UnitType.KILOGRAM) 0.52f else 1f
                            )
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
                    QuantityOrWeightInput(
                        state = state,
                        onEvent = onEvent,
                        weightTransformation = weightTransformation,
                        closeKeyboard = ::closeKeyboard,
                        modifier = Modifier.fillMaxWidth()
                    )

                    PriceField(
                        state = state,
                        onEvent = onEvent,
                        currencyTransformation = currencyTransformation,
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
private fun UnitTypeRow(
    selectedUnitType: UnitType,
    onSelectUnitType: (UnitType) -> Unit
) {
    val groupLabel = stringResource(R.string.items_screen_unit_type_label)

    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = groupLabel }
    ) {
        FilterChip(
            selected = selectedUnitType == UnitType.UNIT,
            onClick = { onSelectUnitType(UnitType.UNIT) },
            label = {
                Text(
                    text = stringResource(R.string.items_screen_unit_un),
                    style = MaterialTheme.typography.labelLarge
                )
            },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        )

        FilterChip(
            selected = selectedUnitType == UnitType.KILOGRAM,
            onClick = { onSelectUnitType(UnitType.KILOGRAM) },
            label = {
                Text(
                    text = stringResource(R.string.items_screen_unit_kg),
                    style = MaterialTheme.typography.labelLarge
                )
            },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        )
    }
}

@Composable
private fun SuggestionsRow(
    suggestions: List<ItemSuggestion>,
    locale: Locale,
    onSelect: (ItemSuggestion) -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(
            items = suggestions,
            key = { it.name.lowercase(Locale.ROOT) }
        ) { suggestion ->
            val label = if (suggestion.lastPrice > 0) {
                "${suggestion.name} · ${currencyFormatter(suggestion.lastPrice.toLong(), locale)}"
            } else {
                suggestion.name
            }

            SuggestionChip(
                onClick = { onSelect(suggestion) },
                label = {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFeatureSettings = "tnum"
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            )
        }
    }
}

@Composable
private fun QuantityOrWeightInput(
    state: ItemState,
    onEvent: (ItemEvent) -> Unit,
    weightTransformation: WeightVisualTransformation,
    closeKeyboard: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (state.form.unitType) {
        UnitType.UNIT -> {
            ItemFormPicker(
                label = R.string.items_screen_form_quantity,
                value = state.form.quantity,
                onValueChange = {
                    closeKeyboard()
                    onEvent(ItemEvent.UpdateQuantity(it))
                },
                modifier = modifier
            )
        }

        UnitType.KILOGRAM -> {
            ItemFormField(
                value = state.form.weightGrams,
                onValueChange = { onEvent(ItemEvent.UpdateWeightGrams(it)) },
                onFocusChanged = { onEvent(ItemEvent.MarkFormAsTouched) },
                label = R.string.items_screen_form_weight,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next
                ),
                textStyle = TextStyle(
                    textAlign = TextAlign.End,
                    fontFeatureSettings = "tnum"
                ),
                isError = state.form.weightInvalid,
                visualTransformation = weightTransformation,
                modifier = modifier
            )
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
    currencyTransformation: CurrencyVisualTransformation,
    closeKeyboard: () -> Unit,
    modifier: Modifier = Modifier
) {
    val labelRes = if (state.form.unitType == UnitType.KILOGRAM) {
        R.string.items_screen_form_price_per_kg
    } else {
        R.string.items_screen_form_price
    }

    ItemFormField(
        value = state.form.price,
        onValueChange = { onEvent(ItemEvent.UpdatePrice(it)) },
        onFocusChanged = { onEvent(ItemEvent.MarkFormAsTouched) },
        label = labelRes,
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
        visualTransformation = currencyTransformation,
        modifier = modifier
    )
}

@PreviewFontScale
@Composable
fun ItemFormPreview() {
    ShoppistTheme(dynamicColor = false) {
        ItemForm(
            state = ItemState(
                form = ItemFormData(name = "Caf", quantity = "2", price = "1590"),
                suggestions = listOf(
                    ItemSuggestion("Café Arábica 500g", 2575),
                    ItemSuggestion("Café Solúvel", 1290)
                )
            ),
            onEvent = {}
        )
    }
}
