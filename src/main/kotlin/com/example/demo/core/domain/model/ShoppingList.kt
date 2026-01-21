package com.example.demo.core.domain.model

import java.math.BigDecimal
import java.math.RoundingMode

data class ShoppingList(
    val id: Long? = null,
    val familyId: String,
    val items: MutableList<ShoppingItem> = mutableListOf()
) {
    fun calculateTotal(): BigDecimal = items
        .filter { it.isPurchased }
        .mapNotNull { it.price }
        .fold(BigDecimal.ZERO, BigDecimal::add)

    fun splitValue(peopleCount: Int): BigDecimal {
        val divisor = if (peopleCount <= 0) 1 else peopleCount
        return calculateTotal().divide(BigDecimal(divisor), 2, RoundingMode.HALF_UP)
    }
}