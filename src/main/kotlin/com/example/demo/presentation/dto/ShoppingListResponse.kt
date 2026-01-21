package com.example.demo.presentation.dto

import java.math.BigDecimal

data class ShoppingListResponse(
    val familyId: String,
    val items: List<ItemResponse>,
    val totalAmount: BigDecimal
)

data class ItemResponse(
    val name: String,
    val quantity: String,
    val isPurchased: Boolean,
    val price: BigDecimal?
)