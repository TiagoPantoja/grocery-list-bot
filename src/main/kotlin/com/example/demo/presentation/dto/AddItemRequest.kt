package com.example.demo.presentation.dto

import jakarta.validation.constraints.NotBlank

data class AddItemRequest(
    @field:NotBlank(message = "O nome do item é obrigatório")
    val name: String,

    @field:NotBlank(message = "A quantidade é obrigatória")
    val quantity: String
)