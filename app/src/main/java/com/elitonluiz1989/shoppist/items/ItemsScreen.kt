package com.elitonluiz1989.shoppist.items

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowInsetsControllerCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.elitonluiz1989.domain.Item
import com.elitonluiz1989.shoppist.items.components.ItemForm
import com.elitonluiz1989.shoppist.items.components.ItemsList
import com.elitonluiz1989.shoppist.items.components.ItemsTotalBar
import com.elitonluiz1989.shoppist.shared.components.Loading
import com.elitonluiz1989.shoppist.shared.isLargeFontScale
import com.elitonluiz1989.shoppist.ui.theme.ShoppistTheme

private val AccessibleErrorColor = Color(0xFFFFB4AB)

@Composable
fun ItemsScreen(
    snackbarHostState: SnackbarHostState,
    paddingValues: PaddingValues,
) {
    val viewModel: ItemViewModel = hiltViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()

    ItemContent(
        state,
        viewModel::onEvent,
        snackbarHostState,
        paddingValues
    )

    if (!LocalView.current.isInEditMode) {
        val view = LocalView.current

        SideEffect {
            val window = (view.context as android.app.Activity).window
            val insetsController = WindowInsetsControllerCompat(window, view)

            insetsController.isAppearanceLightStatusBars = false
        }
    }
}

@PreviewFontScale
@Composable
fun ItemsScreenPreview() {
    val state = ItemState(
        items = listOf(
            Item(id = 1, name = "Café Arábica Torrado 500g", quantity = 2, price = 2575),
            Item(id = 2, name = "Leite Integral 1L", quantity = 1, price = 1000)
        )
    )

    ShoppistTheme(dynamicColor = false) {
        Surface(
            color = MaterialTheme.colorScheme.background,
            modifier = Modifier.fillMaxSize()
        ) {
            ItemContent(
                state = state,
                onEvent = {},
                snackbarHostState = SnackbarHostState(),
                paddingValues = PaddingValues(16.dp)
            )
        }
    }
}

@Composable
private fun ItemContent(
    state: ItemState,
    onEvent: (ItemEvent) -> Unit,
    snackbarHostState: SnackbarHostState,
    paddingValues: PaddingValues,
) {
    val isLargeFont = isLargeFontScale()
    val configuration = LocalConfiguration.current
    val density = LocalDensity.current
    var containerHeightDp by remember(configuration.screenHeightDp) {
        mutableStateOf(configuration.screenHeightDp.dp)
    }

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
            .padding(paddingValues)
            .padding(horizontal = 2.dp)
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
                color = AccessibleErrorColor,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp, horizontal = 8.dp)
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

        ItemsTotalBar(state = state)
    }
}
