package com.example.nordicfurniture.data

import com.example.nordicfurniture.R

object SampleData {

    val products: List<Product> = listOf(
        // 4 sản phẩm trong màn Favorites
        Product(1, "Mustard Lounge Chair", "Lounge · Mustard", Category.CHAIRS, 199.0, 4.9, R.drawable.chair_mustard),
        Product(2, "Modern Green Chair", "Armchair · Forest green", Category.CHAIRS, 149.0, 4.7, R.drawable.chair_green),
        Product(3, "Wooden Rocking Chair", "Rocking chair · Natural oak", Category.CHAIRS, 220.0, 4.8, R.drawable.chair_rocking),
        Product(4, "Gray Minimalist Chair", "Armchair · Soft gray", Category.CHAIRS, 175.0, 4.6, R.drawable.chair_gray),
        // 4 sản phẩm trong màn Search
        Product(5, "Ergonomic Chair", "Gaming", Category.CHAIRS, 160.0, 4.8, R.drawable.chair_gaming_black),
        Product(6, "Ergonomic Chair", "Gaming", Category.CHAIRS, 160.0, 4.8, R.drawable.chair_gaming_mesh),
        Product(7, "Ergonomic Chair", "Gaming", Category.CHAIRS, 160.0, 4.8, R.drawable.chair_gaming_pink),
        Product(8, "Ergonomic Chair", "Gaming", Category.CHAIRS, 160.0, 4.8, R.drawable.chair_gaming_red),
        // 7 sản phẩm thêm mới
        Product(9, "Scandinavian Dining Chair", "Dining · Birch", Category.CHAIRS, 89.0, 4.5, R.drawable.chair_dining),
        Product(10, "Nordic Oak Cupboard", "Storage · Oak", Category.CUPBOARDS, 320.0, 4.7, R.drawable.cupboard_oak),
        Product(11, "Walnut Sideboard", "Storage · Walnut", Category.CUPBOARDS, 410.0, 4.9, R.drawable.sideboard_walnut),
        Product(12, "Round Dining Table", "Dining · White oak", Category.TABLES, 280.0, 4.6, R.drawable.table_round),
        Product(13, "Glass Coffee Table", "Living room · Glass", Category.TABLES, 190.0, 4.4, R.drawable.table_glass),
        Product(14, "Arc Floor Lamp", "Floor lamp · Brass", Category.LAMP, 85.0, 4.8, R.drawable.lamp_floor),
        Product(15, "Ceramic Desk Lamp", "Desk lamp · White", Category.LAMP, 45.0, 4.3, R.drawable.lamp_desk)
    )
}

/** Lưu danh sách yêu thích dùng chung cho cả app (trong bộ nhớ) */
object FavoritesStore {
    private val ids = linkedSetOf(1, 2, 3, 4)

    fun isFavorite(id: Int): Boolean = ids.contains(id)

    fun toggle(id: Int) {
        if (!ids.remove(id)) ids.add(id)
    }

    fun getFavorites(): List<Product> = SampleData.products.filter { ids.contains(it.id) }
}