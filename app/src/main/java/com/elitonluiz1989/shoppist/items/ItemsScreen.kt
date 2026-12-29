package com.elitonluiz1989.shoppist.items

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowInsetsControllerCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.elitonluiz1989.domain.Item
import com.elitonluiz1989.shoppist.R
import com.elitonluiz1989.shoppist.items.components.ItemForm
import com.elitonluiz1989.shoppist.items.components.ItemsList
import com.elitonluiz1989.shoppist.items.components.ItemsTotalBar
import com.elitonluiz1989.shoppist.shared.components.Loading
import com.elitonluiz1989.shoppist.shared.isLargeFontScale
import com.elitonluiz1989.shoppist.ui.theme.BrandNavy
import com.elitonluiz1989.shoppist.ui.theme.ShoppistTheme

@Composable
fun ItemsScreen() {
    val viewModel: ItemViewModel = hiltViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    ItemContent(
        state = state,
        onEvent = viewModel::onEvent,
        snackbarHostState = snackbarHostState
    )

    if (!LocalView.current.isInEditMode) {
        val view = LocalView.current

        SideEffect {
            val window = (view.context as android.app.Activity).window
            val insetsController = WindowInsetsControllerCompat(window, view)

            insetsController.isAppearanceLightStatusBars = false
            insetsController.isAppearanceLightNavigationBars = false
        }
    }
}

@PreviewFontScale
@Composable
fun ItemsScreenPreview() {
    val state = ItemState(
        form = ItemFormData(name = "Item", quantity = "1", price = ""),
        items = listOf(
            Item(id = 1, name = "Café Arábica Torrado 500g", quantity = 2, price = 2575, isChecked = false),
            Item(id = 2, name = "Leite Integral 1L", quantity = 3, price = 549, isChecked = false),
            Item(id = 3, name = "Pão Francês", quantity = 1, price = 850, isChecked = true)
        )
    )

    ShoppistTheme(dynamicColor = false) {
        ItemContent(
            state = state,
            onEvent = {},
            snackbarHostState = SnackbarHostState()
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ItemContent(
    state: ItemState,
    onEvent: (ItemEvent) -> Unit,
    snackbarHostState: SnackbarHostState,
) {
    val isLargeFont = isLargeFontScale()
    val configuration = LocalConfiguration.current
    val density = LocalDensity.current
    var containerHeightDp by remember(configuration.screenHeightDp) {
        mutableStateOf(configuration.screenHeightDp.dp)
    }
    var menuExpanded by remember { mutableStateOf(false) }
    var showClearAllDialog by remember { mutableStateOf(false) }

    val hasItems = state.items.isNotEmpty()
    val hasCheckedItems = state.items.any { it.isChecked }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.ShoppingCart,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                actions = {
                    if (hasItems) {
                        Box {
                            IconButton(onClick = { menuExpanded = true }) {
                                Icon(
                                    imageVector = Icons.Filled.MoreVert,
                                    contentDescription = stringResource(R.string.items_screen_more_options),
                                    tint = Color.White
                                )
                            }

                            DropdownMenu(
                                expanded = menuExpanded,
                                onDismissRequest = { menuExpanded = false }
                            ) {
                                if (hasCheckedItems) {
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.items_screen_clear_checked)) },
                                        onClick = {
                                            menuExpanded = false
                                            onEvent(ItemEvent.ClearChecked)
                                        }
                                    )
                                }

                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = stringResource(R.string.items_screen_clear_all),
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        showClearAllDialog = true
                                    }
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BrandNavy,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        },
        bottomBar = {
            ItemsTotalBar(state = state)
        },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        val constrainFormHeight = isLargeFont || containerHeightDp < 500.dp
        val formContainerModifier = if (constrainFormHeight) {
            Modifier
                .fillMaxWidth()
                .heightIn(max = containerHeightDp * 0.55f)
                .verticalScroll(rememberScrollState())
        } else {
            Modifier.fillMaxWidth()
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .onSizeChanged { size ->
                    if (size.height > 0) {
                        containerHeightDp = with(density) { size.height.toDp() }
                    }
                }
        ) {
            Box(modifier = formContainerModifier) {
                ItemForm(
                    state = state,
                    onEvent = onEvent
                )
            }

            if (state.error != null) {
                Text(
                    text = stringResource(id = state.error),
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp, horizontal = 16.dp)
                        .semantics { liveRegion = LiveRegionMode.Polite }
                )
            }

            if (state.isLoading) {
                Loading(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
            } else {
                ItemsList(
                    state = state,
                    onEvent = onEvent,
                    snackbarHostState = snackbarHostState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
            }
        }
    }

    if (showClearAllDialog) {
        AlertDialog(
            onDismissRequest = { showClearAllDialog = false },
            title = { Text(stringResource(R.string.items_screen_clear_all_title)) },
            text = { Text(stringResource(R.string.items_screen_clear_all_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearAllDialog = false
                        onEvent(ItemEvent.ClearAll)
                    }
                ) {
                    Text(
                        text = stringResource(R.string.items_screen_clear_confirm),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearAllDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}
