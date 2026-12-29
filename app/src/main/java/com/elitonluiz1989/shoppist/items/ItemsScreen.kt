package com.elitonluiz1989.shoppist.items

import android.content.Intent
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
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
import com.elitonluiz1989.domain.ShoppingList
import com.elitonluiz1989.domain.UnitType
import com.elitonluiz1989.shoppist.R
import com.elitonluiz1989.shoppist.items.components.BudgetDialog
import com.elitonluiz1989.shoppist.items.components.ClearAllConfirmDialog
import com.elitonluiz1989.shoppist.items.components.ItemForm
import com.elitonluiz1989.shoppist.items.components.ItemsList
import com.elitonluiz1989.shoppist.items.components.ItemsTotalBar
import com.elitonluiz1989.shoppist.items.components.ListNameDialog
import com.elitonluiz1989.shoppist.items.components.ListsBottomSheet
import com.elitonluiz1989.shoppist.shared.components.Loading
import com.elitonluiz1989.shoppist.shared.formatShareableList
import com.elitonluiz1989.shoppist.shared.getCurrentLocale
import com.elitonluiz1989.shoppist.shared.isLargeFontScale
import com.elitonluiz1989.shoppist.ui.theme.BrandNavy
import com.elitonluiz1989.shoppist.ui.theme.ShoppistTheme
import kotlinx.coroutines.launch

@Composable
fun ItemsScreen() {
    val viewModel: ItemViewModel = hiltViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val view = LocalView.current

    DisposableEffect(view, state.keepScreenOn) {
        val previous = view.keepScreenOn
        view.keepScreenOn = state.keepScreenOn
        onDispose {
            view.keepScreenOn = previous
        }
    }

    ItemContent(
        state = state,
        onEvent = viewModel::onEvent,
        snackbarHostState = snackbarHostState
    )

    if (!view.isInEditMode) {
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
        lists = listOf(ShoppingList(id = 1, name = "Mercado", budgetCents = 15000)),
        selectedListId = 1,
        form = ItemFormData(name = "Item", quantity = "1", price = ""),
        items = listOf(
            Item(id = 1, name = "Café Arábica Torrado 500g", quantity = 2, price = 2575, isChecked = false),
            Item(id = 2, name = "Picanha Bovina", quantity = 1, price = 6990, unitType = UnitType.KILOGRAM, weightGrams = 650, isChecked = false),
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
    val context = LocalContext.current
    val locale = getCurrentLocale()
    val coroutineScope = rememberCoroutineScope()

    var containerHeightDp by remember(configuration.screenHeightDp) {
        mutableStateOf(configuration.screenHeightDp.dp)
    }
    var isSearchActive by remember { mutableStateOf(false) }
    var menuExpanded by remember { mutableStateOf(false) }
    var showClearAllDialog by remember { mutableStateOf(false) }
    var showBudgetDialog by remember { mutableStateOf(false) }
    var showListsSheet by remember { mutableStateOf(false) }
    var showCreateListDialog by remember { mutableStateOf(false) }
    var listToRename by remember { mutableStateOf<ShoppingList?>(null) }

    val hasItems = state.items.isNotEmpty()
    val hasCheckedItems = state.items.any { it.isChecked }
    val currentListName = state.currentList?.name ?: stringResource(R.string.app_name)
    val itemRemovedMessage = stringResource(R.string.items_screen_item_removed)
    val undoLabel = stringResource(R.string.items_screen_item_removed_undo)
    val totalLabel = stringResource(R.string.items_screen_total)
    val shareTitle = stringResource(R.string.items_screen_share)

    fun handleDeleteItem(item: Item) {
        onEvent(ItemEvent.Delete(item))
        coroutineScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = itemRemovedMessage,
                actionLabel = undoLabel,
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                onEvent(ItemEvent.Restore(item))
            }
        }
    }

    fun shareCurrentList() {
        val shareText = formatShareableList(
            listName = currentListName,
            items = state.items,
            totalLabel = totalLabel,
            locale = locale
        )
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, currentListName)
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        context.startActivity(Intent.createChooser(sendIntent, shareTitle))
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    if (isSearchActive) {
                        BasicTextField(
                            value = state.searchQuery,
                            onValueChange = { onEvent(ItemEvent.UpdateSearchQuery(it)) },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color.White),
                            cursorBrush = SolidColor(Color.White),
                            decorationBox = { innerTextField ->
                                Box(contentAlignment = Alignment.CenterStart) {
                                    if (state.searchQuery.isEmpty()) {
                                        Text(
                                            text = stringResource(R.string.items_screen_search),
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = Color.White.copy(alpha = 0.7f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    innerTextField()
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(
                                    onClickLabel = stringResource(R.string.items_screen_lists_select),
                                    onClick = { showListsSheet = true }
                                )
                                .padding(horizontal = 4.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ShoppingCart,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = currentListName,
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Icon(
                                imageVector = Icons.Filled.ArrowDropDown,
                                contentDescription = stringResource(R.string.items_screen_lists_select),
                                tint = Color.White
                            )
                        }
                    }
                },
                actions = {
                    if (isSearchActive) {
                        IconButton(
                            onClick = {
                                onEvent(ItemEvent.UpdateSearchQuery(""))
                                isSearchActive = false
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = stringResource(R.string.items_screen_close_search),
                                tint = Color.White
                            )
                        }
                    } else {
                        if (hasItems) {
                            IconButton(onClick = { isSearchActive = true }) {
                                Icon(
                                    imageVector = Icons.Filled.Search,
                                    contentDescription = stringResource(R.string.items_screen_search),
                                    tint = Color.White
                                )
                            }
                        }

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
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.items_screen_budget_set)) },
                                    onClick = {
                                        menuExpanded = false
                                        showBudgetDialog = true
                                    }
                                )

                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.items_screen_keep_screen_on)) },
                                    trailingIcon = if (state.keepScreenOn) {
                                        {
                                            Icon(
                                                imageVector = Icons.Filled.Check,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    } else {
                                        null
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        onEvent(ItemEvent.ToggleKeepScreenOn(!state.keepScreenOn))
                                    }
                                )

                                if (hasItems) {
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.items_screen_share)) },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Filled.Share,
                                                contentDescription = null
                                            )
                                        },
                                        onClick = {
                                            menuExpanded = false
                                            shareCurrentList()
                                        }
                                    )

                                    HorizontalDivider()

                                    SortMenuOption(
                                        label = stringResource(R.string.items_screen_sort_recent),
                                        selected = state.sortOrder == ItemSortOrder.RECENT,
                                        onClick = {
                                            menuExpanded = false
                                            onEvent(ItemEvent.UpdateSortOrder(ItemSortOrder.RECENT))
                                        }
                                    )

                                    SortMenuOption(
                                        label = stringResource(R.string.items_screen_sort_name),
                                        selected = state.sortOrder == ItemSortOrder.NAME,
                                        onClick = {
                                            menuExpanded = false
                                            onEvent(ItemEvent.UpdateSortOrder(ItemSortOrder.NAME))
                                        }
                                    )

                                    SortMenuOption(
                                        label = stringResource(R.string.items_screen_sort_highest_price),
                                        selected = state.sortOrder == ItemSortOrder.HIGHEST_PRICE,
                                        onClick = {
                                            menuExpanded = false
                                            onEvent(ItemEvent.UpdateSortOrder(ItemSortOrder.HIGHEST_PRICE))
                                        }
                                    )

                                    HorizontalDivider()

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
            ItemsTotalBar(
                state = state,
                onBudgetClick = { showBudgetDialog = true }
            )
        },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        val constrainFormHeight = isLargeFont || containerHeightDp < 500.dp
        val maxFormFraction = if (isLargeFont) 0.44f else 0.55f
        val formContainerModifier = if (constrainFormHeight) {
            Modifier
                .fillMaxWidth()
                .heightIn(max = containerHeightDp * maxFormFraction)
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
                    onDeleteItem = ::handleDeleteItem,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
            }
        }
    }

    if (showClearAllDialog) {
        ClearAllConfirmDialog(
            onDismiss = { showClearAllDialog = false },
            onConfirm = { onEvent(ItemEvent.ClearAll) }
        )
    }

    if (showBudgetDialog) {
        BudgetDialog(
            currentBudgetCents = state.currentBudgetCents,
            onDismiss = { showBudgetDialog = false },
            onSave = { onEvent(ItemEvent.UpdateBudget(it)) }
        )
    }

    if (showListsSheet) {
        ListsBottomSheet(
            lists = state.lists,
            selectedListId = state.selectedListId,
            onDismiss = { showListsSheet = false },
            onSelectList = { onEvent(ItemEvent.SelectList(it)) },
            onCreateListClick = {
                showListsSheet = false
                showCreateListDialog = true
            },
            onRenameListClick = { list ->
                showListsSheet = false
                listToRename = list
            },
            onDeleteList = { list ->
                onEvent(ItemEvent.DeleteList(list.id))
            }
        )
    }

    if (showCreateListDialog) {
        ListNameDialog(
            title = stringResource(R.string.items_screen_lists_new),
            confirmLabel = stringResource(R.string.create),
            onDismiss = { showCreateListDialog = false },
            onConfirm = { onEvent(ItemEvent.CreateList(it)) }
        )
    }

    listToRename?.let { list ->
        ListNameDialog(
            title = stringResource(R.string.items_screen_lists_rename),
            confirmLabel = stringResource(R.string.save),
            initialName = list.name,
            onDismiss = { listToRename = null },
            onConfirm = { newName -> onEvent(ItemEvent.RenameList(list.id, newName)) }
        )
    }
}

@Composable
private fun SortMenuOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    DropdownMenuItem(
        text = { Text(label) },
        trailingIcon = if (selected) {
            {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        } else {
            null
        },
        onClick = onClick
    )
}
