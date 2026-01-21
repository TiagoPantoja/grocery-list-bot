package com.example.demo.core.domain.repository

import com.example.demo.core.domain.model.ShoppingList

interface ShoppingListRepository {
    fun findByFamilyId(familyId: String): ShoppingList?
    fun save(shoppingList: ShoppingList): ShoppingList
    fun deleteByFamilyId(familyId: String)
}