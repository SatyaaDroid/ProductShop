package com.code.productshop.data.mapper

import com.code.productshop.data.remote.dto.CategoryProductsDto
import com.code.productshop.data.remote.dto.ProductDto
import com.code.productshop.data.remote.dto.RatingDto
import com.code.productshop.domain.model.EnquiryRequest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ProductMappersTest {

    @Test
    fun `ProductDto maps all fields to domain Product`() {
        val dto = ProductDto(
            id = 7,
            title = "Gold Ring",
            description = "Solid gold ring",
            price = 199.5,
            category = "jewelery",
            imageUrl = "https://example.com/ring.jpg",
            rating = RatingDto(rate = 4.8, count = 42),
        )

        val product = dto.toDomain()

        assertEquals(7, product.id)
        assertEquals("Gold Ring", product.title)
        assertEquals("Solid gold ring", product.description)
        assertEquals(199.5, product.price, 0.0)
        assertEquals("jewelery", product.category)
        assertEquals("https://example.com/ring.jpg", product.imageUrl)
        assertEquals(4.8, product.rating.rate, 0.0)
        assertEquals(42, product.rating.count)
    }

    @Test
    fun `CategoryProductsDto preserves topRated and others order`() {
        val p1 = ProductDto(1, "A", "Desc A", 10.0, "electronics", "u1", RatingDto(4.9, 10))
        val p2 = ProductDto(2, "B", "Desc B", 20.0, "electronics", "u2", RatingDto(3.5, 5))
        val dto = CategoryProductsDto(
            category = "electronics",
            topRated = listOf(p1),
            others = listOf(p2),
        )

        val domain = dto.toDomain()

        assertEquals("electronics", domain.category)
        assertEquals(listOf(1), domain.topRated.map { it.id })
        assertEquals(listOf(2), domain.others.map { it.id })
    }

    @Test
    fun `EnquiryRequest trims fields and strips blank optional values`() {
        val request = EnquiryRequest(
            productId = 3,
            name = "  Jane Doe  ",
            email = "  jane@example.com ",
            phone = "   ",
            message = "",
        )

        val dto = request.toDto()

        assertEquals(3, dto.productId)
        assertEquals("Jane Doe", dto.name)
        assertEquals("jane@example.com", dto.email)
        assertNull(dto.phone)
        assertNull(dto.message)
    }
}
