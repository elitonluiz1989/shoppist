package com.elitonluiz1989.shoppist.items.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.elitonluiz1989.shoppist.R
import com.elitonluiz1989.shoppist.items.ItemEvent
import com.elitonluiz1989.shoppist.items.ItemState

@Composable
fun ItemsList(
    state: ItemState,
    onEvent: (ItemEvent) -> Unit,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    if (state.items.isEmpty()) {
        EmptyItemsList(modifier = modifier)
        return
    }

    val listState = rememberLazyListState()
    val haptics = LocalHapticFeedback.current
    val activeItems = remember(state.items) { state.items.filter { !it.isChecked } }
    val checkedItems = remember(state.items) { state.items.filter { it.isChecked } }
    var previousCount by remember { mutableIntStateOf(state.items.size) }

    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        items(
            items = activeItems,
            key = { item -> item.id },
        ) { item ->
            ItemRow(
                snackbarHostState = snackbarHostState,
                haptics = haptics,
                onEvent = onEvent,
                item = item,
                isEditing = state.form.idValid && state.form.id == item.id,
                modifier = Modifier.animateItem()
            )
        }

        if (checkedItems.isNotEmpty()) {
            item(key = "in_cart_section_header") {
                Text(
                    text = stringResource(R.string.items_screen_in_cart_section, checkedItems.size),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            top = if (activeItems.isNotEmpty()) 8.dp else 0.dp,
                            bottom = 2.dp,
                            start = 4.dp
                        )
                        .semantics { heading() }
                        .animateItem()
                )
            }

            items(
                items = checkedItems,
                key = { item -> item.id },
            ) { item ->
                ItemRow(
                    snackbarHostState = snackbarHostState,
                    haptics = haptics,
                    onEvent = onEvent,
                    item = item,
                    isEditing = state.form.idValid && state.form.id == item.id,
                    modifier = Modifier.animateItem()
                )
            }
        }
    }

    LaunchedEffect(state.items.size) {
        if (state.items.size > previousCount && activeItems.isNotEmpty()) {
            listState.animateScrollToItem(activeItems.lastIndex)
        }
        previousCount = state.items.size
    }
}

@Composable
private fun EmptyItemsList(modifier: Modifier = Modifier) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 32.dp, vertical = 24.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer)
        ) {
            Icon(
                imageVector = Icons.Outlined.ShoppingCart,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(34.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(R.string.items_screen_empty_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = stringResource(R.string.items_screen_empty_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
