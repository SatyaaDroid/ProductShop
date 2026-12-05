package com.code.productshop.ui.screen.home

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.code.productshop.ui.components.EmptyState
import com.code.productshop.ui.components.ErrorState
import com.code.productshop.ui.components.GradientTopAppBar
import com.code.productshop.ui.components.LoadingState
import com.code.productshop.ui.components.ProductCard
import com.code.productshop.ui.components.SearchBarRow
import com.code.productshop.ui.components.formatCategoryLabel
import com.code.productshop.ui.theme.BrandGold
import com.code.productshop.ui.theme.LocalProductShopGradients

@Composable
fun HomeRouteScreen(
    onNavigateToCategory: (String) -> Unit,
    onNavigateToSearch: (String) -> Unit,
    onNavigateToProduct: (Int) -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is HomeEffect.NavigateToCategory -> onNavigateToCategory(effect.category)
                is HomeEffect.NavigateToSearch -> onNavigateToSearch(effect.query)
                is HomeEffect.NavigateToProduct -> onNavigateToProduct(effect.productId)
            }
        }
    }

    HomeScreen(
        state = state,
        onIntent = viewModel::onIntent,
    )
}

@Composable
fun HomeScreen(
    state: HomeUiState,
    onIntent: (HomeIntent) -> Unit,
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
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.Bold)) {
                                append("Product")
                            }
                            withStyle(SpanStyle(color = BrandGold, fontWeight = FontWeight.Bold)) {
                                append("Shop")
                            }
                        },
                    )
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
                    query = state.searchQuery,
                    onQueryChange = { onIntent(HomeIntent.SearchQueryChanged(it)) },
                    onSearchClick = { onIntent(HomeIntent.SearchSubmitted) },
                    onClearClick = { onIntent(HomeIntent.ClearSearchQuery) },
                )
                if (state.searchError != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = state.searchError,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }

            when {
                state.isLoading -> LoadingState()
                state.errorMessage != null -> ErrorState(
                    message = state.errorMessage,
                    onRetry = { onIntent(HomeIntent.Retry) },
                )
                else -> HomeContent(
                    state = state,
                    onIntent = onIntent,
                )
            }
        }
    }
}

@Composable
private fun HomeContent(
    state: HomeUiState,
    onIntent: (HomeIntent) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (state.categories.isNotEmpty()) {
            item(key = "categories_header") {
                Text(
                    text = "Categories",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp),
                )
            }
            item(key = "categories_row") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(state.categories, key = { it }) { category ->
                        FilterChip(
                            selected = false,
                            onClick = { onIntent(HomeIntent.CategoryClicked(category)) },
                            label = {
                                Text(
                                    text = formatCategoryLabel(category),
                                    fontWeight = FontWeight.Medium,
                                )
                            },
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                labelColor = MaterialTheme.colorScheme.primary,
                            ),
                        )
                    }
                }
            }
        }

        item(key = "featured_header") {
            Text(
                text = "Top Rated Products",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 4.dp),
            )
        }

        if (state.featuredProducts.isEmpty()) {
            item(key = "featured_empty") {
                EmptyState(
                    title = "No featured products available",
                    subtitle = "Pull or retry later to see our top rated picks.",
                )
            }
        } else {
            items(state.featuredProducts, key = { it.id }) { product ->
                ProductCard(
                    product = product,
                    onClick = { onIntent(HomeIntent.ProductClicked(product.id)) },
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
        }
    }
}
