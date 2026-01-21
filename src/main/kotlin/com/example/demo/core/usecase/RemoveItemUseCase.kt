package com.example.demo.core.usecase

import com.example.demo.core.domain.repository.ShoppingListRepository

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class RemoveItemUseCase(private val repository: ShoppingListRepository) {

    @Transactional
    fun execute(familyId: String, itemName: String) {
        val list = repository.findByFamilyId(familyId)
            ?: throw Exception("Lista não encontrada.")

        val removed = list.items.removeIf { it.name.equals(itemName, ignoreCase = true) }

        if (!removed) {
            throw Exception("Item '$itemName' não encontrado na lista.")
        }

        repository.save(list)
    }
}