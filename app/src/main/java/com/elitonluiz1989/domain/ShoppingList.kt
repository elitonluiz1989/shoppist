package com.elitonluiz1989.domain

data class ShoppingList(
    val id: Long = 0,
    val name: String,
    val budgetCents: Long? = null
)
