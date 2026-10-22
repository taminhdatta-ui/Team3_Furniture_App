package com.example.nordicfurniture.data

enum class Category(val label: String) {
    CHAIRS("Chairs"),
    CUPBOARDS("Cupboards"),
    TABLES("Tables"),
    LAMP("Lamp")
}

data class Product(
    val id: Int,
    val name: String,
    val subtitle: String,
    val category: Category,
    val price: Double,
    val rating: Double,
    val imageRes: Int
)