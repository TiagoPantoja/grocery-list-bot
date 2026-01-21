package com.example.demo.core.domain.model

import java.math.BigDecimal

data class ShoppingItem(
    val id: Long? = null,
    val name: String,
    val quantity: String,
    var isPurchased: Boolean = false,
    var price: BigDecimal? = null
)