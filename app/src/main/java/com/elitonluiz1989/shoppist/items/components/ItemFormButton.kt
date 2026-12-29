package com.elitonluiz1989.shoppist.items.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.elitonluiz1989.shoppist.R
import com.elitonluiz1989.shoppist.items.ItemEvent
import com.elitonluiz1989.shoppist.items.ItemState
import com.elitonluiz1989.shoppist.ui.theme.ShoppistTheme
import com.elitonluiz1989.shoppist.ui.theme.background

@Composable
fun ItemFormButton(
    state: ItemState,
    onEvent: (ItemEvent) -> Unit,
    closeKeyboard: () -> Unit,
    modifier: Modifier = Modifier,
    showLabel: Boolean = false
) {
    val icon = handleIcon(state)
    val labelRes = handleContentDescription(state)
    val labelText = stringResource(labelRes)

    Button(
        shape = RoundedCornerShape(5.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.White,
            contentColor = background
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        onClick = {
            onEvent(ItemEvent.Submit)
            closeKeyboard()
        },
        modifier = modifier.heightIn(min = 56.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = if (showLabel) null else labelText
        )
        if (showLabel) {
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = labelText,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ItemFormButtonPreview() {
    ShoppistTheme(dynamicColor = false) {
        val state = ItemState()

        ItemFormButton(
            state = state,
            onEvent = {},
            closeKeyboard = {}
        )
    }
}

@Composable
private fun handleIcon(state: ItemState): ImageVector {
    return if (state.form.idValid) Icons.Filled.Done
    else Icons.Filled.Add
}

@Composable
private fun handleContentDescription(state: ItemState): Int {
    return if (state.form.idValid) R.string.update
    else R.string.add
}
