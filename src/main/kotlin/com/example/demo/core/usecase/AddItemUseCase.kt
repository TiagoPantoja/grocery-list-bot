package com.example.demo.core.usecase

import com.example.demo.core.domain.model.ShoppingItem
import com.example.demo.core.domain.model.ShoppingList
import com.example.demo.core.domain.repository.ShoppingListRepository

import jakarta.transaction.Transactional

import org.springframework.stereotype.Service

@Service
class AddItemUseCase(private val repository: ShoppingListRepository) {
    @Transactional
    fun execute(familyId: String, name: String, quantity: String) {
        val list = repository.findByFamilyId(familyId) ?: ShoppingList(familyId = familyId)

        list.items.add(ShoppingItem(name = name, quantity = quantity))

        repository.save(list)
    }
}