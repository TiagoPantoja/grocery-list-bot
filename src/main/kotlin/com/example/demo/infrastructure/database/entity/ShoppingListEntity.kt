package com.example.demo.infrastructure.database.entity

import jakarta.persistence.*

import java.math.BigDecimal

@Entity
@Table(name = "shopping_lists")
class ShoppingListEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @Column(nullable = false)
    var familyId: String = "",

    @OneToMany(
        mappedBy = "list",
        cascade = [CascadeType.ALL],
        orphanRemoval = true,
        fetch = FetchType.EAGER
    )
    var items: MutableList<ItemEntity> = mutableListOf()
)

@Entity
@Table(name = "items")
class ItemEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    var name: String = "",
    var quantity: String = "",

    var purchased: Boolean = false,

    var price: BigDecimal? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "list_id")
    var list: ShoppingListEntity? = null
)