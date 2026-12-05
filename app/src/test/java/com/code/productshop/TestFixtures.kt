package com.code.productshop

import com.code.productshop.domain.model.Product
import com.code.productshop.domain.model.Rating

object TestFixtures {
    fun sampleProduct(
        id: Int = 1,
        title: String = "Fjallraven Backpack",
        description: String = "Durable everyday backpack.",
        price: Double = 109.95,
        category: String = "men's clothing",
        imageUrl: String = "https://example.com/1.png",
        rate: Double = 4.6,
        count: Int = 120,
    ): Product = Product(
        id = id,
        title = title,
        description = description,
        price = price,
        category = category,
        imageUrl = imageUrl,
        rating = Rating(rate = rate, count = count),
    )
}
