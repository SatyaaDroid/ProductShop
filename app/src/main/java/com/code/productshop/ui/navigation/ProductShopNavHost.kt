package com.code.productshop.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.code.productshop.ui.screen.category.CategoryRouteScreen
import com.code.productshop.ui.screen.detail.ProductDetailRouteScreen
import com.code.productshop.ui.screen.enquiry.EnquiryRouteScreen
import com.code.productshop.ui.screen.home.HomeRouteScreen
import com.code.productshop.ui.screen.search.SearchRouteScreen

@Composable
fun ProductShopNavHost(
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = HomeRoute,
    ) {
        composable<HomeRoute> {
            HomeRouteScreen(
                onNavigateToCategory = { category ->
                    navController.navigate(CategoryRoute(category))
                },
                onNavigateToSearch = { query ->
                    navController.navigate(SearchRoute(initialQuery = query))
                },
                onNavigateToProduct = { productId ->
                    navController.navigate(ProductDetailRoute(productId))
                },
            )
        }

        composable<CategoryRoute> {
            CategoryRouteScreen(
                onNavigateToProduct = { productId ->
                    navController.navigate(ProductDetailRoute(productId))
                },
                onNavigateBack = { navController.navigateUp() },
            )
        }

        composable<SearchRoute> {
            SearchRouteScreen(
                onNavigateToProduct = { productId ->
                    navController.navigate(ProductDetailRoute(productId))
                },
                onNavigateBack = { navController.navigateUp() },
            )
        }

        composable<ProductDetailRoute> {
            ProductDetailRouteScreen(
                onNavigateToEnquiry = { productId, productTitle ->
                    navController.navigate(
                        EnquiryRoute(
                            productId = productId,
                            productTitle = productTitle,
                        ),
                    )
                },
                onNavigateBack = { navController.navigateUp() },
            )
        }

        composable<EnquiryRoute> {
            EnquiryRouteScreen(
                onNavigateBack = { navController.navigateUp() },
            )
        }
    }
}
