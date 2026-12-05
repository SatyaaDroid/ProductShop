package com.code.productshop.ui.screen.category

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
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
import com.code.productshop.ui.components.formatCategoryLabel
import com.code.productshop.ui.theme.LocalProductShopGradients

@Composable
fun CategoryRouteScreen(
    onNavigateToProduct: (Int) -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: CategoryViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is CategoryEffect.NavigateToProduct -> onNavigateToProduct(effect.productId)
                CategoryEffect.NavigateBack -> onNavigateBack()
            }
        }
    }

    CategoryScreen(
        state = state,
        onIntent = viewModel::onIntent,
    )
}

@Composable
fun CategoryScreen(
    state: CategoryUiState,
    onIntent: (CategoryIntent) -> Unit,
) {
    val displayTitle = formatCategoryLabel(state.category)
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
                        text = displayTitle,
                        fontWeight = FontWeight.Bold,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { onIntent(CategoryIntent.BackClicked) }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        when {
            state.isLoading -> LoadingState(modifier = Modifier.padding(innerPadding))
            state.errorMessage != null -> ErrorState(
                message = state.errorMessage,
                onRetry = { onIntent(CategoryIntent.Retry) },
                modifier = Modifier.padding(innerPadding),
            )
            state.topRated.isEmpty() && state.others.isEmpty() -> EmptyState(
                title = "No products found",
                subtitle = "There are currently no products in $displayTitle.",
                modifier = Modifier.padding(innerPadding),
            )
            else -> LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (state.topRated.isNotEmpty()) {
                    item(key = "top_rated_header") {
                        Text(
                            text = "Top Rated",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                    items(state.topRated, key = { "top_${it.id}" }) { product ->
                        ProductCard(
                            product = product,
                            onClick = { onIntent(CategoryIntent.ProductClicked(product.id)) },
                        )
                    }
                }

                if (state.others.isNotEmpty()) {
                    item(key = "others_header") {
                        Text(
                            text = "More in $displayTitle",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                    items(state.others, key = { "other_${it.id}" }) { product ->
                        ProductCard(
                            product = product,
                            onClick = { onIntent(CategoryIntent.ProductClicked(product.id)) },
                        )
                    }
                }
            }
        }
    }
}
