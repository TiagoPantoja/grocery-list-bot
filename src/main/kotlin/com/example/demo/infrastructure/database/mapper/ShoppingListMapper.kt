package com.example.demo.infrastructure.database.mapper

import com.example.demo.core.domain.model.ShoppingList
import com.example.demo.core.domain.model.ShoppingItem
import com.example.demo.infrastructure.database.entity.ShoppingListEntity
import com.example.demo.infrastructure.database.entity.ItemEntity

import org.mapstruct.Mapper
import org.mapstruct.Mapping

@Mapper(componentModel = "spring")
interface ShoppingListMapper {

    fun toDomain(entity: ShoppingListEntity): ShoppingList
    fun toEntity(domain: ShoppingList): ShoppingListEntity

    @Mapping(target = "isPurchased", source = "purchased")
    fun toItemDomain(entity: ItemEntity): ShoppingItem

    @Mapping(target = "purchased", source = "purchased")
    @Mapping(target = "list", ignore = true)
    fun toItemEntity(domain: ShoppingItem): ItemEntity
}