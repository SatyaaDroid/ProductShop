package com.code.productshop.domain.usecase

import com.code.productshop.domain.model.Product
import com.code.productshop.domain.repository.ProductRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import javax.inject.Inject

data class HomeCatalog(
    val featuredProducts: List<Product>,
    val categories: List<String>,
)

class GetHomeCatalogUseCase @Inject constructor(
    private val repository: ProductRepository,
) {
    suspend operator fun invoke(): Result<HomeCatalog> = coroutineScope {
        val featuredDeferred = async { repository.getFeaturedProducts() }
        val categoriesDeferred = async { repository.getCategories() }

        val featuredResult = featuredDeferred.await()
        val categoriesResult = categoriesDeferred.await()

        featuredResult.map { featuredProducts ->
            HomeCatalog(
                featuredProducts = featuredProducts,
                categories = categoriesResult.getOrDefault(emptyList()),
            )
        }
    }
}
