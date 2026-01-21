package com.example.demo.core.usecase

import com.example.demo.core.domain.repository.ShoppingListRepository

import org.springframework.stereotype.Service

import java.math.BigDecimal

@Service
class SplitBillUseCase(private val repository: ShoppingListRepository) {

    data class BillSummary(
        val total: BigDecimal,
        val perPerson: BigDecimal,
        val itemsCount: Int
    )

    fun execute(familyId: String, peopleCount: Int): BillSummary {
        val list = repository.findByFamilyId(familyId)
            ?: throw NoSuchElementException("Nenhuma lista ativa encontrada.")

        val total = list.calculateTotal()
        val perPerson = list.splitValue(peopleCount)
        val purchasedCount = list.items.count { it.isPurchased }

        return BillSummary(total, perPerson, purchasedCount)
    }
}