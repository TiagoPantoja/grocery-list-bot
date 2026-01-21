package com.example.demo.core.usecase

import com.example.demo.core.domain.model.ShoppingList
import com.example.demo.core.domain.repository.ShoppingListRepository

import org.springframework.stereotype.Service

@Service
class GetShoppingListUseCase(private val repository: ShoppingListRepository) {

    fun execute(familyId: String): ShoppingList {
        return repository.findByFamilyId(familyId)
            ?: throw NoSuchElementException("Nenhuma lista encontrada para este grupo.")
    }
}