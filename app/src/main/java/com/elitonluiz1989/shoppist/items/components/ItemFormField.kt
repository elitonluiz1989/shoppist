package com.elitonluiz1989.shoppist.items.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.elitonluiz1989.shoppist.R
import com.elitonluiz1989.shoppist.shared.components.TextResource
import com.elitonluiz1989.shoppist.ui.theme.ShoppistTheme

@Composable
fun ItemFormField(
    value: String,
    onValueChange: (String) -> Unit,
    onFocusChanged: () -> Unit,
    @StringRes label: Int,
    keyboardOptions: KeyboardOptions,
    modifier: Modifier = Modifier,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = true,
    textStyle: TextStyle = TextStyle(),
    isError: Boolean = false,
    visualTransformation: VisualTransformation = VisualTransformation.None
) {
    val resolvedTextStyle = MaterialTheme.typography.bodyLarge
        .merge(textStyle)
        .copy(color = MaterialTheme.colorScheme.primary)

    TextField(
        value = value,
        onValueChange = onValueChange,
        label = {
            TextResource(
                id = label,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        singleLine = singleLine,
        shape = RoundedCornerShape(8.dp),
        textStyle = resolvedTextStyle,
        colors = TextFieldDefaults.colors(
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent,
            focusedTextColor = MaterialTheme.colorScheme.primary,
            cursorColor = MaterialTheme.colorScheme.primary,
            focusedLabelColor = MaterialTheme.colorScheme.primary,
            unfocusedLabelColor = MaterialTheme.colorScheme.primary,
            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f)
        ),
        isError = isError,
        visualTransformation = visualTransformation,
        modifier = modifier
            .heightIn(min = 56.dp)
            .onFocusChanged {
                if (it.isFocused) {
                    onFocusChanged()
                }
            }
    )
}

@Preview(showBackground = true)
@Composable
fun ItemFormFieldPreview() {
    ShoppistTheme(dynamicColor = false) {
        ItemFormField(
            value = "Item 001",
            onValueChange = {},
            onFocusChanged = {},
            label = R.string.items_screen_form_name,
            keyboardOptions = KeyboardOptions.Default,
        )
    }
}
