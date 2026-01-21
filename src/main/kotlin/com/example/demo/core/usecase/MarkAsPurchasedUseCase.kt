package com.example.demo.core.usecase

import com.example.demo.core.domain.repository.ShoppingListRepository

import org.springframework.stereotype.Service

import java.math.BigDecimal

@Service
class MarkAsPurchasedUseCase(private val repository: ShoppingListRepository) {

    fun execute(familyId: String, itemName: String, price: BigDecimal) {
        val list = repository.findByFamilyId(familyId)
            ?: throw NoSuchElementException("Lista não encontrada para esta família")

        val item = list.items.find { it.name.equals(itemName, ignoreCase = true) }
            ?: throw NoSuchElementException("Item $itemName não encontrado na lista")

        item.isPurchased = true
        item.price = price

        repository.save(list)
    }
}