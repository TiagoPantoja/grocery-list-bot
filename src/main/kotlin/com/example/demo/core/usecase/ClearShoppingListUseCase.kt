package com.example.demo.core.usecase

import com.example.demo.core.domain.repository.ShoppingListRepository

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class ClearShoppingListUseCase(private val repository: ShoppingListRepository) {

    @Transactional
    fun execute(familyId: String) {
        repository.deleteByFamilyId(familyId)
    }
}