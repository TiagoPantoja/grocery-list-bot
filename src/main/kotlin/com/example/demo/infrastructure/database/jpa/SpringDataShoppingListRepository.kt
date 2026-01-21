package com.example.demo.infrastructure.database.jpa

import com.example.demo.infrastructure.database.entity.ShoppingListEntity

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface SpringDataShoppingListRepository : JpaRepository<ShoppingListEntity, Long> {
    fun findByFamilyId(familyId: String): ShoppingListEntity?

    fun deleteByFamilyId(familyId: String)
}