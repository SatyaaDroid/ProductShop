package com.code.productshop.ui.screen.search

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.code.productshop.ui.components.EmptyState
import com.code.productshop.ui.components.ErrorState
import com.code.productshop.ui.components.GradientTopAppBar
import com.code.productshop.ui.components.LoadingState
import com.code.productshop.ui.components.ProductCard
import com.code.productshop.ui.components.SearchBarRow
import com.code.productshop.ui.theme.LocalProductShopGradients

@Composable
fun SearchRouteScreen(
    onNavigateToProduct: (Int) -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is SearchEffect.NavigateToProduct -> onNavigateToProduct(effect.productId)
                SearchEffect.NavigateBack -> onNavigateBack()
            }
        }
    }

    SearchScreen(
        state = state,
        onIntent = viewModel::onIntent,
    )
}

@Composable
fun SearchScreen(
    state: SearchUiState,
    onIntent: (SearchIntent) -> Unit,
) {
    val gradients = LocalProductShopGradients.current

    Scaffold(
        containerColor = Color.Transparent,
        modifier = Modifier
            .fillMaxSize()
            .background(gradients.screenBackground),
        topBar = {
            GradientTopAppBar(
                title = {
                    Text(
                        text = "Search",
                        fontWeight = FontWeight.Bold,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { onIntent(SearchIntent.BackClicked) }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                SearchBarRow(
                    query = state.query,
                    onQueryChange = { onIntent(SearchIntent.QueryChanged(it)) },
                    onSearchClick = { onIntent(SearchIntent.SearchSubmitted) },
                    onClearClick = { onIntent(SearchIntent.ClearQuery) },
                )
                if (state.validationError != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = state.validationError,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }

            when {
                state.isLoading -> LoadingState()
                state.errorMessage != null -> ErrorState(
                    message = state.errorMessage,
                    onRetry = { onIntent(SearchIntent.Retry) },
                )
                !state.hasSearched -> EmptyState(
                    title = "Find what you're looking for",
                    subtitle = "Enter a keyword above and tap Search.",
                )
                state.results.isEmpty() -> EmptyState(
                    title = "No matching products",
                    subtitle = "We couldn't find any products matching \"${state.submittedQuery}\".",
                )
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item(key = "results_count") {
                        val countLabel = if (state.results.size == 1) "1 result" else "${state.results.size} results"
                        Text(
                            text = "$countLabel for \"${state.submittedQuery}\"",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    items(state.results, key = { it.id }) { product ->
                        ProductCard(
                            product = product,
                            onClick = { onIntent(SearchIntent.ProductClicked(product.id)) },
                        )
                    }
                }
            }
        }
    }
}
