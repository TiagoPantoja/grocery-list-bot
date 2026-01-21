package com.example.demo.presentation.controller

import com.example.demo.core.usecase.AddItemUseCase
import com.example.demo.core.usecase.GetShoppingListUseCase
import com.example.demo.presentation.dto.AddItemRequest
import com.example.demo.presentation.dto.ShoppingListResponse
import com.example.demo.presentation.dto.ItemResponse

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/shopping-lists")
class ShoppingListController(
    private val addItemUseCase: AddItemUseCase,
    private val getShoppingListUseCase: GetShoppingListUseCase
) {

    @GetMapping("/{familyId}")
    fun getList(@PathVariable familyId: String): ResponseEntity<ShoppingListResponse> {
        val domainList = getShoppingListUseCase.execute(familyId)

        val response = ShoppingListResponse(
            familyId = domainList.familyId,
            totalAmount = domainList.calculateTotal(),
            items = domainList.items.map {
                ItemResponse(it.name, it.quantity, it.isPurchased, it.price)
            }
        )

        return ResponseEntity.ok(response)
    }

    @PostMapping("/{familyId}/items")
    fun addItem(
        @PathVariable familyId: String,
        @RequestBody request: AddItemRequest
    ): ResponseEntity<Unit> {
        addItemUseCase.execute(familyId, request.name, request.quantity)
        return ResponseEntity.status(201).build()
    }
}