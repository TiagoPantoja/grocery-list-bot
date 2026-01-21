package com.example.demo.infrastructure.database

import com.example.demo.core.domain.model.ShoppingList
import com.example.demo.core.domain.repository.ShoppingListRepository
import com.example.demo.infrastructure.database.jpa.SpringDataShoppingListRepository
import com.example.demo.infrastructure.database.mapper.ShoppingListMapper

import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional

@Component
class JpaShoppingListRepository(
    private val springDataRepository: SpringDataShoppingListRepository,
    private val mapper: ShoppingListMapper
) : ShoppingListRepository {

    override fun findByFamilyId(familyId: String): ShoppingList? {
        return springDataRepository.findByFamilyId(familyId)?.let { mapper.toDomain(it) }
    }

    @Transactional
    override fun save(shoppingList: ShoppingList): ShoppingList {
        val entity = mapper.toEntity(shoppingList)

        entity.items.forEach { it.list = entity }

        val savedEntity = springDataRepository.saveAndFlush(entity)
        return mapper.toDomain(savedEntity)
    }

    @Transactional
    override fun deleteByFamilyId(familyId: String) {
        springDataRepository.deleteByFamilyId(familyId)
    }
}