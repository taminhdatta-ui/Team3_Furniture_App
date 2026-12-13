package com.example.team3_furniture_app

import android.content.Context
import android.content.SharedPreferences
import androidx.annotation.DrawableRes
import androidx.compose.runtime.mutableStateListOf
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class ProductModelType {
    ARMCHAIR,
    SOFA,
    TABLE,
    CUPBOARD,
    ROCKING_CHAIR
}

data class ProductColorOption(
    val name: String,
    val hex: String
)

data class Product(
    val id: Int,
    val name: String,
    val subtitle: String,
    val category: String,
    val price: Double,
    val rating: Double,
    val reviewCountText: String,
    val description: String,
    val materialInfo: String,
    @param:DrawableRes val imageRes: Int,
    val colors: List<ProductColorOption>,
    val modelType: ProductModelType,
    val sketchfabUid: String = "81e5f89b5fc749328604ef4f3f931cfc",
    val glbAsset: String = "sofa_chair.glb",
    val stock: Int = 25,
    val isNew: Boolean = false,
    val isBestSeller: Boolean = false
)

data class CartItem(
    val id: Int,
    val productId: Int,
    val title: String,
    val subtitle: String,
    val colorName: String,
    val price: Double,
    @param:DrawableRes val imageRes: Int,
    val quantity: Int,
    val isChecked: Boolean
)

enum class OrderStatus(val label: String) {
    PENDING("Pending"),
    CONFIRMED("Confirmed"),
    SHIPPING("Shipping"),
    DELIVERED("Delivered"),
    CANCELLED("Cancelled")
}

data class OrderItemSnapshot(
    val title: String,
    val subtitle: String,
    val price: Double,
    val quantity: Int,
    @DrawableRes val imageRes: Int
)

data class Order(
    val orderNumber: String,
    val dateTime: String,
    val status: OrderStatus,
    val paymentMethod: String,
    val shippingAddress: String,
    val items: List<OrderItemSnapshot>,
    val subtotal: Double,
    val shippingFee: Double,
    val discount: Double,
    val warehousePacked: Boolean = false,
    val handedToShipper: Boolean = false,
    val assignedShipper: String = "Brooklyn Simmons",
    val codCollected: Boolean = false,
    val deliveryNote: String = ""
) {
    val total: Double get() = (subtotal + shippingFee - discount).coerceAtLeast(0.0)
}

data class ReviewItem(
    val id: Int,
    val author: String,
    val date: String,
    val rating: Int,
    val comment: String
)

data class ChatMessage(
    val id: Int,
    val text: String,
    val isFromUser: Boolean,
    val timestamp: String,
    val attachedProductId: Int? = null
)

data class ShippingAddress(
    val fullName: String,
    val phone: String,
    val line1: String,
    val line2: String,
    val label: String = "Nhà riêng"
)

enum class UserRole(val label: String) {
    GUEST("Guest"),
    CUSTOMER("Customer"),
    ADMIN("Admin"),
    WAREHOUSE("Warehouse Staff"),
    OWNER("Store Owner"),
    DELIVERY("Delivery Courier")
}

data class AppUser(
    val id: Int,
    val fullName: String,
    val email: String,
    val password: String,
    val role: UserRole,
    val phone: String = "+1 (415) 555-0128",
    val address: String = "124 Oak Street, Apt 4B",
    val city: String = "San Francisco, CA",
    val dateOfBirth: String = "15 May 1998",
    val gender: String = "Female",
    val membershipTier: String = "Gold Member",
    val totalSpent: Double = 0.0,
    val joinedDate: String = "10 Jan 2026",
    val isLocked: Boolean = false
)

data class PromoCode(
    val code: String,
    val discountAmount: Double,
    val description: String,
    val isActive: Boolean = true
)

data class WarehouseIssue(
    val id: Int,
    val orderNumber: String,
    val description: String,
    val status: String,
    val reportedAt: String
)

object AppRepository {

    val users = mutableStateListOf(
        AppUser(
            id = 1,
            fullName = "D.Kaphy LiLy",
            email = "kaphylily369@gmail.com",
            password = "123456",
            role = UserRole.CUSTOMER,
            phone = "+84 912 345 678",
            address = "48 Nguyen Hue, District 1",
            city = "Ho Chi Minh City",
            dateOfBirth = "14 Aug 1999",
            gender = "Female",
            membershipTier = "Gold Member",
            totalSpent = 824.0,
            joinedDate = "12 Jan 2026"
        ),
        AppUser(
            id = 2,
            fullName = "Admin Store",
            email = "admin@nordic.com",
            password = "admin123",
            role = UserRole.ADMIN,
            phone = "+1 (415) 555-0199",
            address = "Nordic HQ, 500 Market St",
            city = "San Francisco, CA",
            dateOfBirth = "01 Jan 1990",
            gender = "Male",
            membershipTier = "Admin",
            totalSpent = 0.0,
            joinedDate = "01 Jan 2025"
        ),
        AppUser(
            id = 3,
            fullName = "Emma Wilson",
            email = "emma.wilson@gmail.com",
            password = "123456",
            role = UserRole.CUSTOMER,
            phone = "+1 (415) 555-0128",
            address = "124 Oak Street, Apt 4B",
            city = "San Francisco, CA",
            dateOfBirth = "22 Mar 1996",
            gender = "Female",
            membershipTier = "Platinum Member",
            totalSpent = 1240.0,
            joinedDate = "05 Feb 2026"
        ),
        AppUser(
            id = 4,
            fullName = "Oliver Jensen",
            email = "oliver.jensen@nordic.dk",
            password = "123456",
            role = UserRole.CUSTOMER,
            phone = "+45 20 12 34 56",
            address = "28 Bredgade Street",
            city = "Copenhagen",
            dateOfBirth = "09 Nov 1994",
            gender = "Male",
            membershipTier = "Silver Member",
            totalSpent = 420.0,
            joinedDate = "19 Mar 2026"
        ),
        AppUser(
            id = 5,
            fullName = "Sophie Martin",
            email = "sophie.martin@mail.com",
            password = "123456",
            role = UserRole.CUSTOMER,
            phone = "+33 6 12 34 56 78",
            address = "15 Rue de Rivoli",
            city = "Paris",
            dateOfBirth = "30 Jul 1997",
            gender = "Female",
            membershipTier = "Gold Member",
            totalSpent = 685.0,
            joinedDate = "02 Apr 2026"
        ),
        AppUser(
            id = 6,
            fullName = "Chủ Shop Nordic",
            email = "owner@nordic.com",
            password = "123456",
            role = UserRole.OWNER,
            phone = "+84 901 222 333",
            address = "101 Le Loi, District 1",
            city = "Ho Chi Minh City",
            membershipTier = "Store Owner",
            joinedDate = "01 Jan 2025"
        ),
        AppUser(
            id = 7,
            fullName = "Nhân Viên Kho",
            email = "warehouse@nordic.com",
            password = "123456",
            role = UserRole.WAREHOUSE,
            phone = "+84 902 444 555",
            address = "Warehouse B2, Thu Duc",
            city = "Ho Chi Minh City",
            membershipTier = "Warehouse Staff",
            joinedDate = "15 Feb 2025"
        ),
        AppUser(
            id = 8,
            fullName = "Brooklyn Simmons",
            email = "shipper@nordic.com",
            password = "123456",
            role = UserRole.DELIVERY,
            phone = "+1 (415) 555-0142",
            address = "Hub District 1",
            city = "Ho Chi Minh City",
            membershipTier = "Delivery Courier",
            joinedDate = "01 Mar 2025"
        )
    )

    val promoCodes = mutableStateListOf(
        PromoCode("SAVE10", 10.0, "$10 off on all orders", true),
        PromoCode("NORDIC10", 10.0, "$10 welcome discount", true),
        PromoCode("VIP20", 20.0, "$20 off for VIP orders", true)
    )

    val warehouseIssues = mutableStateListOf(
        WarehouseIssue(1, "#NP10196", "Minor scratch check on table edge before packing", "Resolved", "02 Oct 2026")
    )

    var currentUser: AppUser? = null

    val products = mutableStateListOf(
        Product(
            id = 1,
            name = "Modern Chair",
            subtitle = "Dusty blue · Walnut",
            category = "Chairs",
            price = 185.0,
            rating = 4.8,
            reviewCountText = "2.3k Review",
            description = "Simple & elegant shape makes it very suitable for those who want a minimalist room. Designed with ergonomic lumbar support and solid walnut legs.",
            materialInfo = "Upholstery: High-density breathable linen blend.\nFrame: Kiln-dried solid American walnut with matte oil finish.\nDimensions: 76cm H × 64cm W × 62cm D.",
            imageRes = R.drawable.blue_white_chair,
            colors = listOf(
                ProductColorOption("Dusty Blue", "#8AB2B8"),
                ProductColorOption("Ash Gray", "#8E9094"),
                ProductColorOption("Terracotta Red", "#D93832")
            ),
            modelType = ProductModelType.ARMCHAIR,
            sketchfabUid = "f26063c8ca6a438d9e328b28434d1c44",
            isNew = true,
            isBestSeller = true
        ),
        Product(
            id = 2,
            name = "Minimalist Chair",
            subtitle = "Light gray · Natural oak",
            category = "Chairs",
            price = 175.0,
            rating = 4.8,
            reviewCountText = "1.4k Review",
            description = "Scandinavian molded shell armchair with gently curved armrests and tapered natural oak legs. Effortlessly complements dining rooms and reading corners.",
            materialInfo = "Shell: Matte polypropylene with soft wool-felt seat pad.\nLegs: FSC-certified European white oak.\nDimensions: 78cm H × 58cm W × 55cm D.",
            imageRes = R.drawable.mikado_side_chair,
            colors = listOf(
                ProductColorOption("Soft Gray", "#C6C9CE"),
                ProductColorOption("Charcoal", "#4A4D52"),
                ProductColorOption("Sand Beige", "#D8CBB8")
            ),
            modelType = ProductModelType.ARMCHAIR,
            sketchfabUid = "81e5f89b5fc749328604ef4f3f931cfc",
            isNew = true,
            isBestSeller = true
        ),
        Product(
            id = 3,
            name = "Mustard Lounge Chair",
            subtitle = "Lounge · Mustard",
            category = "Chairs",
            price = 199.0,
            rating = 4.9,
            reviewCountText = "980 Review",
            description = "Warm mustard lounge chair with sculpted high backrest and solid teak frame. Built for long reading sessions and statement living spaces.",
            materialInfo = "Fabric: Stain-resistant Belgian velvet.\nFrame: Solid plantation teak wood.\nDimensions: 84cm H × 68cm W × 74cm D.",
            imageRes = R.drawable.yellow_chair,
            colors = listOf(
                ProductColorOption("Mustard", "#D99B26"),
                ProductColorOption("Forest Green", "#235342"),
                ProductColorOption("Warm Gray", "#7A7D82")
            ),
            modelType = ProductModelType.ARMCHAIR,
            sketchfabUid = "8bd8b3cda5bb465f9e6cb3d298c3f1ad",
            isNew = false,
            isBestSeller = true
        ),
        Product(
            id = 4,
            name = "Modern Green Chair",
            subtitle = "Armchair · Forest green",
            category = "Chairs",
            price = 149.0,
            rating = 4.7,
            reviewCountText = "640 Review",
            description = "Deep forest-green woven fabric armchair with wraparound back and tapered oak legs. Brings calm Nordic warmth to any corner.",
            materialInfo = "Fabric: Heavyweight bouclé weave.\nLegs: Natural solid oak.\nDimensions: 75cm H × 63cm W × 60cm D.",
            imageRes = R.drawable.green_armchair,
            colors = listOf(
                ProductColorOption("Forest Green", "#235342"),
                ProductColorOption("Charcoal", "#3A3D40"),
                ProductColorOption("Cream", "#E4DFD5")
            ),
            modelType = ProductModelType.ARMCHAIR,
            sketchfabUid = "fd52559484894f279e5dde7368ca5685",
            isNew = true
        ),
        Product(
            id = 5,
            name = "Wooden Rocking Chair",
            subtitle = "Rocking chair · Natural oak",
            category = "Chairs",
            price = 220.0,
            rating = 4.9,
            reviewCountText = "510 Review",
            description = "Handcrafted natural oak rocking chair with plush removable cushions. Smooth, balanced rocker curve for nursery or living room relaxation.",
            materialInfo = "Frame: Solid European oak.\nCushion: Organic cotton canvas over memory foam.\nDimensions: 92cm H × 65cm W × 85cm D.",
            imageRes = R.drawable.wooden_rocking_chair,
            colors = listOf(
                ProductColorOption("Natural Oak", "#C69C6D"),
                ProductColorOption("Walnut", "#6E4B32")
            ),
            modelType = ProductModelType.ROCKING_CHAIR,
            sketchfabUid = "6479a1900b614b59b26784c3a7922eb3"
        ),
        Product(
            id = 6,
            name = "Black Accent Chair",
            subtitle = "Dining · Matte black",
            category = "Chairs",
            price = 135.0,
            rating = 4.6,
            reviewCountText = "430 Review",
            description = "Architectural matte-black ash dining chair with steam-bent backrest and contoured seat.",
            materialInfo = "Wood: Ebonized solid ash.\nFinish: Water-based satin lacquer.\nDimensions: 77cm H × 54cm W × 51cm D.",
            imageRes = R.drawable.black_chair,
            colors = listOf(
                ProductColorOption("Matte Black", "#222426"),
                ProductColorOption("Natural Ash", "#D2BA9A")
            ),
            modelType = ProductModelType.ARMCHAIR,
            sketchfabUid = "1a1df1a1e4c545bdb776ffac7984fc3b"
        ),
        Product(
            id = 7,
            name = "Modern Sofa",
            subtitle = "3-Seater · Soft gray",
            category = "Sofas",
            price = 549.0,
            rating = 4.9,
            reviewCountText = "1.8k Review",
            description = "Spacious 3-seater Nordic sofa in soft dove-gray linen with pocket-spring cushions and solid oak legs.",
            materialInfo = "Upholstery: Easy-clean performance linen.\nFrame: Solid birch & oak.\nDimensions: 82cm H × 210cm W × 88cm D.",
            imageRes = R.drawable.modern_sofa,
            colors = listOf(
                ProductColorOption("Soft Gray", "#B7BCC2"),
                ProductColorOption("Forest Green", "#235342"),
                ProductColorOption("Warm Beige", "#D5C8B8")
            ),
            modelType = ProductModelType.SOFA,
            sketchfabUid = "3b13e1398db94a3893f4ea6f8f792237",
            isNew = true,
            isBestSeller = true
        ),
        Product(
            id = 8,
            name = "Nordic Oak Table",
            subtitle = "Dining table · Natural oak",
            category = "Tables",
            price = 420.0,
            rating = 4.8,
            reviewCountText = "720 Review",
            description = "Minimalist Scandinavian dining table crafted from solid oak with beveled edges and splayed legs.",
            materialInfo = "Top & Legs: 100% solid white oak with natural matte oil.\nSeats: 4 to 6 people.\nDimensions: 75cm H × 160cm W × 90cm D.",
            imageRes = R.drawable.nordic_table,
            colors = listOf(
                ProductColorOption("Natural Oak", "#C69C6D"),
                ProductColorOption("Smoked Walnut", "#6A4C36")
            ),
            modelType = ProductModelType.TABLE,
            sketchfabUid = "e1c738f5b7474bc98d809a07b7da4ca3",
            isNew = true
        ),
        Product(
            id = 9,
            name = "Nordic Oak Cupboard",
            subtitle = "Sideboard · 4-Door oak",
            category = "Cupboards",
            price = 389.0,
            rating = 4.7,
            reviewCountText = "390 Review",
            description = "Four-door Scandinavian sideboard with soft-close hinges, adjustable interior shelves, and recessed minimalist pulls.",
            materialInfo = "Body: Solid oak & oak veneer over birch plywood.\nHardware: Soft-close European hinges.\nDimensions: 78cm H × 150cm W × 45cm D.",
            imageRes = R.drawable.wooden_cupboard,
            colors = listOf(
                ProductColorOption("Natural Oak", "#C69C6D"),
                ProductColorOption("Matte White", "#EAEAEA")
            ),
            modelType = ProductModelType.CUPBOARD,
            sketchfabUid = "61275205fe084208887d74876919aac6"
        ),
        Product(
            id = 10,
            name = "Cover Chair",
            subtitle = "Scandinavian · Natural oak",
            category = "Chairs",
            price = 165.0,
            rating = 4.9,
            reviewCountText = "820 Review",
            description = "Iconic Scandinavian Cover Chair with curved oak veneer backrest and folded armrests. Lightweight, stackable, and crafted for modern dining.",
            materialInfo = "Frame: Solid European oak.\nBackrest & Seat: Form-pressed oak veneer.\nDimensions: 76cm H × 56cm W × 46cm D.",
            imageRes = R.drawable.cover_chair,
            colors = listOf(
                ProductColorOption("Natural Oak", "#C69C6D"),
                ProductColorOption("Smoked Oak", "#6A4C36"),
                ProductColorOption("Matte Black", "#222426")
            ),
            modelType = ProductModelType.ARMCHAIR,
            glbAsset = "cover_chair.glb",
            isNew = true,
            isBestSeller = true
        ),
        Product(
            id = 11,
            name = "Round Lounge Chair",
            subtitle = "Swivel · Mustard & Table",
            category = "Chairs",
            price = 340.0,
            rating = 4.9,
            reviewCountText = "1.1k Review",
            description = "Cozy round swivel lounge chair with three plush cushions and an integrated swivel side tray table for coffee or books.",
            materialInfo = "Upholstery: Soft mustard chenille fabric.\nSide Table: Matte charcoal ash with chrome arm.\nDimensions: 80cm H × 110cm W × 105cm D.",
            imageRes = R.drawable.lounge_chair,
            colors = listOf(
                ProductColorOption("Mustard", "#D9A836"),
                ProductColorOption("Forest Green", "#235342"),
                ProductColorOption("Warm Gray", "#7A7D82")
            ),
            modelType = ProductModelType.ARMCHAIR,
            glbAsset = "lounge_chair.glb",
            isNew = true
        ),
        Product(
            id = 12,
            name = "High Top Table Set",
            subtitle = "Bar Table & 4 Stools",
            category = "Tables",
            price = 520.0,
            rating = 4.8,
            reviewCountText = "470 Review",
            description = "Industrial-Scandinavian high-top bar dining table with four matching black steel-frame bar stools. Ideal for kitchen islands and cafés.",
            materialInfo = "Top: Brushed oak plank.\nFrame: Powder-coated matte black steel.\nIncludes: 1 High Table + 4 Bar Stools.",
            imageRes = R.drawable.high_top_table,
            colors = listOf(
                ProductColorOption("Ash Gray", "#8C8279"),
                ProductColorOption("Natural Oak", "#C69C6D")
            ),
            modelType = ProductModelType.TABLE,
            glbAsset = "high_top_table_with_chairs.glb",
            isNew = true
        ),
        Product(
            id = 13,
            name = "Plastic Table & Stools",
            subtitle = "Table & 4 Plastic Stools",
            category = "Tables",
            price = 45.0,
            rating = 4.9,
            reviewCountText = "3.4k Review",
            description = "Durable Vietnamese street-style molded plastic table and 4 stackable stools. Lightweight, easy to clean, great for balconies and patios.",
            materialInfo = "Material: Heavy-duty virgin PP plastic.\nIncludes: 1 Red Square Table + 4 Stools (Red & Sky Blue).",
            imageRes = R.drawable.plastic_table_chair,
            colors = listOf(
                ProductColorOption("Red", "#E53935"),
                ProductColorOption("Sky Blue", "#8AB2E8")
            ),
            modelType = ProductModelType.TABLE,
            glbAsset = "table_chair_plastic.glb",
            isNew = true,
            isBestSeller = true
        )
    )

    val favoriteIds = mutableStateListOf(3, 4, 5, 2)

    val cartItems = mutableStateListOf(
        CartItem(1, 3, "Mustard Lounge Chair", "Mustard · Walnut", "Mustard", 80.0, R.drawable.yellow_chair, 1, true),
        CartItem(2, 2, "Minimalist Chair", "Light gray · Natural oak", "Soft Gray", 175.0, R.drawable.mikado_side_chair, 1, true),
        CartItem(3, 6, "Black Accent Chair", "Matte black · Ash", "Matte Black", 80.0, R.drawable.black_chair, 0, false)
    )

    val savedAddresses = mutableStateListOf(
        ShippingAddress("Emma Wilson", "+1 (415) 555-0128", "124 Oak Street, Apt 4B", "San Francisco, CA 94102", "Home"),
        ShippingAddress("D.Kaphy LiLy", "+84 912 345 678", "48 Nguyen Hue, District 1", "Ho Chi Minh City", "Office")
    )

    var shippingAddress = savedAddresses.first()

    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        prefs = context.applicationContext.getSharedPreferences("nordic_furniture_store", Context.MODE_PRIVATE)
        loadPersistedState()
    }

    private fun saveState() {
        val p = prefs ?: return
        val editor = p.edit()
        editor.putString("favorites", JSONArray(favoriteIds.toList()).toString())
        val cartArr = JSONArray()
        cartItems.forEach { c ->
            cartArr.put(JSONObject().apply {
                put("id", c.id)
                put("productId", c.productId)
                put("title", c.title)
                put("subtitle", c.subtitle)
                put("colorName", c.colorName)
                put("price", c.price)
                put("imageRes", c.imageRes)
                put("quantity", c.quantity)
                put("isChecked", c.isChecked)
            })
        }
        editor.putString("cart", cartArr.toString())

        val addrArr = JSONArray()
        savedAddresses.forEach { a ->
            addrArr.put(JSONObject().apply {
                put("fullName", a.fullName)
                put("phone", a.phone)
                put("line1", a.line1)
                put("line2", a.line2)
                put("label", a.label)
            })
        }
        editor.putString("addresses", addrArr.toString())
        editor.putString("current_user_email", currentUser?.email ?: "")
        editor.apply()
    }

    private fun loadPersistedState() {
        val p = prefs ?: return
        p.getString("favorites", null)?.let { raw ->
            runCatching {
                val arr = JSONArray(raw)
                favoriteIds.clear()
                for (i in 0 until arr.length()) favoriteIds.add(arr.getInt(i))
            }
        }
        p.getString("cart", null)?.let { raw ->
            runCatching {
                val arr = JSONArray(raw)
                cartItems.clear()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    cartItems.add(
                        CartItem(
                            id = o.getInt("id"),
                            productId = o.getInt("productId"),
                            title = o.getString("title"),
                            subtitle = o.getString("subtitle"),
                            colorName = o.getString("colorName"),
                            price = o.getDouble("price"),
                            imageRes = o.getInt("imageRes"),
                            quantity = o.getInt("quantity"),
                            isChecked = o.getBoolean("isChecked")
                        )
                    )
                }
            }
        }
        p.getString("addresses", null)?.let { raw ->
            runCatching {
                val arr = JSONArray(raw)
                if (arr.length() > 0) {
                    savedAddresses.clear()
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        savedAddresses.add(
                            ShippingAddress(
                                fullName = o.getString("fullName"),
                                phone = o.getString("phone"),
                                line1 = o.getString("line1"),
                                line2 = o.getString("line2"),
                                label = o.optString("label", "Nhà riêng")
                            )
                        )
                    }
                    shippingAddress = savedAddresses.first()
                }
            }
        }
        val email = p.getString("current_user_email", "") ?: ""
        if (email.isNotBlank()) {
            currentUser = users.firstOrNull { it.email.equals(email, ignoreCase = true) && !it.isLocked }
        }
    }

    val orders = mutableStateListOf(
        Order(
            orderNumber = "#NP10258",
            dateTime = "11 Oct 2026 · 09:41",
            status = OrderStatus.SHIPPING,
            paymentMethod = "Cash on Delivery (COD)",
            shippingAddress = "124 Oak Street, Apt 4B, San Francisco, CA 94102",
            items = listOf(
                OrderItemSnapshot("Modern Chair", "Dusty blue · Walnut", 80.0, 1, R.drawable.yellow_chair),
                OrderItemSnapshot("Minimalist Chair", "Light gray · Natural oak", 175.0, 1, R.drawable.mikado_side_chair)
            ),
            subtotal = 255.0,
            shippingFee = 15.0,
            discount = 0.0
        ),
        Order(
            orderNumber = "#NP10196",
            dateTime = "02 Oct 2026 · 14:20",
            status = OrderStatus.DELIVERED,
            paymentMethod = "Credit/Debit Card",
            shippingAddress = "124 Oak Street, Apt 4B, San Francisco, CA 94102",
            items = listOf(
                OrderItemSnapshot("Modern Sofa", "3-Seater · Soft gray", 549.0, 1, R.drawable.modern_sofa)
            ),
            subtotal = 549.0,
            shippingFee = 15.0,
            discount = 10.0
        )
    )

    var latestOrder: Order? = orders.firstOrNull()

    val reviews = mutableStateListOf(
        ReviewItem(1, "Emma Wilson", "Oct 8, 2026", 5, "The perfect chair for my reading corner. The fabric is soft, and the wooden legs feel really sturdy. Beautiful, simple design."),
        ReviewItem(2, "Oliver Jensen", "Oct 5, 2026", 5, "Looks just as lovely in person. Easy to assemble and surprisingly comfortable — it fits right into our living room."),
        ReviewItem(3, "Sophie Martin", "Oct 2, 2026", 4, "Love the clean lines and muted colour. The seat gives great support, and every detail feels beautifully made."),
        ReviewItem(4, "Noah Berg", "Sep 28, 2026", 5, "A thoughtful finishing touch for our home. The chair arrived carefully packed, and the quality exceeded my expectations.")
    )

    val chatMessages = mutableStateListOf(
        ChatMessage(1, "Hello! Welcome to Nordic Furniture Store. How can I help you today?", false, "10:30 AM"),
        ChatMessage(2, "Hi, I'd like to know more about the Modern Sofa.", true, "10:31 AM"),
        ChatMessage(3, "Of course! The sofa is available in several colors, and we offer home delivery.", false, "10:32 AM", attachedProductId = 7),
        ChatMessage(4, "Can I see the gray version?", true, "10:33 AM · Read ✓✓"),
        ChatMessage(5, "Yes, the gray version is available. I can help you place an order whenever you're ready.", false, "10:34 AM")
    )

    private var nextCartId = 10
    private var nextOrderNum = 10259
    private var nextReviewId = 10
    private var nextChatId = 10

    fun getProductById(id: Int): Product =
        products.firstOrNull { it.id == id } ?: products.first()

    fun isFavorite(productId: Int): Boolean = favoriteIds.contains(productId)

    fun toggleFavorite(productId: Int): Boolean {
        val added = if (favoriteIds.contains(productId)) {
            favoriteIds.remove(productId)
            false
        } else {
            favoriteIds.add(0, productId)
            true
        }
        saveState()
        return added
    }

    fun getFavoriteProducts(): List<Product> =
        favoriteIds.mapNotNull { id -> products.firstOrNull { it.id == id } }

    fun addSavedAddress(addr: ShippingAddress) {
        savedAddresses.add(0, addr)
        shippingAddress = addr
        saveState()
    }

    fun selectSavedAddress(addr: ShippingAddress) {
        shippingAddress = addr
        saveState()
    }

    fun addToCart(product: Product, colorName: String = product.colors.firstOrNull()?.name ?: "Default", quantity: Int = 1) {
        val existingIndex = cartItems.indexOfFirst { it.productId == product.id && it.colorName == colorName }
        if (existingIndex >= 0) {
            val existing = cartItems[existingIndex]
            cartItems[existingIndex] = existing.copy(
                quantity = existing.quantity + quantity,
                isChecked = true
            )
        } else {
            cartItems.add(
                0,
                CartItem(
                    id = nextCartId++,
                    productId = product.id,
                    title = product.name,
                    subtitle = "$colorName · ${product.category}",
                    colorName = colorName,
                    price = product.price,
                    imageRes = product.imageRes,
                    quantity = quantity,
                    isChecked = true
                )
            )
        }
        saveState()
    }

    fun getSelectedCartItems(): List<CartItem> =
        cartItems.filter { it.isChecked && it.quantity > 0 }

    fun getCartTotalCount(): Int =
        cartItems.sumOf { if (it.isChecked) it.quantity else 0 }

    fun placeOrder(paymentMethod: String, discount: Double = 0.0): Order {
        val selected = getSelectedCartItems().ifEmpty {
            listOf(
                CartItem(
                    id = nextCartId++,
                    productId = 1,
                    title = "Modern Chair",
                    subtitle = "Dusty blue · Walnut",
                    colorName = "Dusty Blue",
                    price = 185.0,
                    imageRes = R.drawable.blue_white_chair,
                    quantity = 1,
                    isChecked = true
                )
            )
        }
        val subtotal = selected.sumOf { it.price * it.quantity }
        val shipping = 15.0
        val now = SimpleDateFormat("dd MMM yyyy · HH:mm", Locale.US).format(Date())
        val order = Order(
            orderNumber = "#NP${nextOrderNum++}",
            dateTime = now,
            status = OrderStatus.CONFIRMED,
            paymentMethod = paymentMethod,
            shippingAddress = "${shippingAddress.line1}, ${shippingAddress.line2}",
            items = selected.map {
                OrderItemSnapshot(
                    title = it.title,
                    subtitle = it.subtitle,
                    price = it.price,
                    quantity = it.quantity,
                    imageRes = it.imageRes
                )
            },
            subtotal = subtotal,
            shippingFee = shipping,
            discount = discount
        )
        orders.add(0, order)
        latestOrder = order
        cartItems.removeAll { it.isChecked && it.quantity > 0 }
        saveState()
        return order
    }

    fun addReview(author: String, rating: Int, comment: String) {
        val today = SimpleDateFormat("MMM d, yyyy", Locale.US).format(Date())
        reviews.add(0, ReviewItem(nextReviewId++, author.ifBlank { "Guest User" }, today, rating, comment))
    }

    fun addChatMessage(text: String, isFromUser: Boolean, attachedProductId: Int? = null): ChatMessage {
        val time = SimpleDateFormat("hh:mm a", Locale.US).format(Date())
        val msg = ChatMessage(nextChatId++, text, isFromUser, time, attachedProductId)
        chatMessages.add(msg)
        return msg
    }

    fun login(email: String, password: String): AppUser? {
        val found = users.firstOrNull {
            it.email.equals(email.trim(), ignoreCase = true) && it.password == password && !it.isLocked
        }
        if (found != null) {
            currentUser = found
            saveState()
        }
        return found
    }

    fun isGuestMode(): Boolean = currentUser == null || currentUser?.role == UserRole.GUEST

    fun loginAsGuest() {
        currentUser = AppUser(
            id = 0,
            fullName = "Khách vãng lai",
            email = "guest@nordic.com",
            password = "",
            role = UserRole.GUEST,
            membershipTier = "Guest"
        )
    }

    fun updateProfile(fullName: String, phone: String, address: String, city: String) {
        val u = currentUser ?: return
        val updated = u.copy(
            fullName = fullName.ifBlank { u.fullName },
            phone = phone.ifBlank { u.phone },
            address = address.ifBlank { u.address },
            city = city.ifBlank { u.city }
        )
        currentUser = updated
        val idx = users.indexOfFirst { it.id == u.id }
        if (idx >= 0) users[idx] = updated
    }

    fun cancelOrder(orderNumber: String): Boolean {
        val idx = orders.indexOfFirst { it.orderNumber == orderNumber }
        if (idx >= 0) {
            val ord = orders[idx]
            if (ord.status == OrderStatus.PENDING || ord.status == OrderStatus.CONFIRMED) {
                orders[idx] = ord.copy(status = OrderStatus.CANCELLED)
                return true
            }
        }
        return false
    }

    fun toggleUserLock(userId: Int) {
        val idx = users.indexOfFirst { it.id == userId }
        if (idx >= 0) {
            users[idx] = users[idx].copy(isLocked = !users[idx].isLocked)
        }
    }

    fun updateUserRole(userId: Int, newRole: UserRole) {
        val idx = users.indexOfFirst { it.id == userId }
        if (idx >= 0) {
            users[idx] = users[idx].copy(role = newRole)
        }
    }

    fun togglePromoActive(code: String) {
        val idx = promoCodes.indexOfFirst { it.code == code }
        if (idx >= 0) {
            promoCodes[idx] = promoCodes[idx].copy(isActive = !promoCodes[idx].isActive)
        }
    }

    fun addPromoCode(code: String, amount: Double, desc: String) {
        promoCodes.add(0, PromoCode(code.trim().uppercase(Locale.US), amount, desc, true))
    }

    fun updatePromoCode(oldCode: String, newCode: String, amount: Double, desc: String) {
        val idx = promoCodes.indexOfFirst { it.code == oldCode }
        if (idx >= 0) {
            promoCodes[idx] = promoCodes[idx].copy(
                code = newCode.trim().uppercase(Locale.US),
                discountAmount = amount,
                description = desc
            )
        }
    }

    fun deletePromoCode(code: String) {
        promoCodes.removeAll { it.code == code }
    }

    fun packAndExportOrder(orderNumber: String) {
        val idx = orders.indexOfFirst { it.orderNumber == orderNumber }
        if (idx >= 0) {
            val ord = orders[idx]
            if (!ord.warehousePacked) {
                ord.items.forEach { snap ->
                    val pIdx = products.indexOfFirst { it.name == snap.title }
                    if (pIdx >= 0) {
                        val p = products[pIdx]
                        products[pIdx] = p.copy(stock = (p.stock - snap.quantity).coerceAtLeast(0))
                    }
                }
                orders[idx] = ord.copy(warehousePacked = true)
            }
        }
    }

    fun handoverOrderToShipper(orderNumber: String) {
        val idx = orders.indexOfFirst { it.orderNumber == orderNumber }
        if (idx >= 0) {
            orders[idx] = orders[idx].copy(
                warehousePacked = true,
                handedToShipper = true,
                status = OrderStatus.SHIPPING
            )
        }
    }

    fun reportWarehouseIssue(orderNumber: String, description: String) {
        val today = SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date())
        val nextId = (warehouseIssues.maxOfOrNull { it.id } ?: 0) + 1
        warehouseIssues.add(0, WarehouseIssue(nextId, orderNumber, description, "Open", today))
    }

    fun resolveWarehouseIssue(issueId: Int) {
        val idx = warehouseIssues.indexOfFirst { it.id == issueId }
        if (idx >= 0) {
            warehouseIssues[idx] = warehouseIssues[idx].copy(status = "Resolved")
        }
    }

    fun completeDelivery(orderNumber: String, codCollected: Boolean, note: String = "Delivered to customer") {
        val idx = orders.indexOfFirst { it.orderNumber == orderNumber }
        if (idx >= 0) {
            orders[idx] = orders[idx].copy(
                status = OrderStatus.DELIVERED,
                codCollected = codCollected,
                deliveryNote = note
            )
        }
    }

    fun failDelivery(orderNumber: String, reason: String) {
        val idx = orders.indexOfFirst { it.orderNumber == orderNumber }
        if (idx >= 0) {
            orders[idx] = orders[idx].copy(
                status = OrderStatus.PENDING,
                deliveryNote = "Delivery failed: $reason"
            )
        }
    }

    fun register(
        fullName: String,
        email: String,
        password: String,
        phone: String = "+84 900 000 000",
        address: String = "124 Oak Street",
        city: String = "Ho Chi Minh City"
    ): AppUser? {
        val cleanEmail = email.trim()
        if (users.any { it.email.equals(cleanEmail, ignoreCase = true) }) {
            return null
        }
        val today = SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date())
        val newUser = AppUser(
            id = (users.maxOfOrNull { it.id } ?: 0) + 1,
            fullName = fullName.trim(),
            email = cleanEmail,
            password = password,
            role = UserRole.CUSTOMER,
            phone = phone.ifBlank { "+84 900 000 000" },
            address = address.ifBlank { "124 Oak Street" },
            city = city.ifBlank { "Ho Chi Minh City" },
            membershipTier = "New Member",
            totalSpent = 0.0,
            joinedDate = today
        )
        users.add(newUser)
        currentUser = newUser
        return newUser
    }

    fun logout() {
        currentUser = null
        saveState()
    }

    fun addProduct(name: String, category: String, price: Double, description: String) {
        val nextId = (products.maxOfOrNull { it.id } ?: 0) + 1
        val imageRes = when (category) {
            "Sofas" -> R.drawable.modern_sofa
            "Tables" -> R.drawable.nordic_table
            "Cupboards" -> R.drawable.wooden_cupboard
            else -> R.drawable.green_armchair
        }
        val modelType = when (category) {
            "Sofas" -> ProductModelType.SOFA
            "Tables" -> ProductModelType.TABLE
            "Cupboards" -> ProductModelType.CUPBOARD
            else -> ProductModelType.ARMCHAIR
        }
        products.add(
            0,
            Product(
                id = nextId,
                name = name,
                subtitle = "$category · Nordic Edition",
                category = category,
                price = price,
                rating = 4.9,
                reviewCountText = "New",
                description = description.ifBlank { "Minimalist Scandinavian furniture crafted with solid oak." },
                materialInfo = "Solid European oak & premium fabric upholstery.",
                imageRes = imageRes,
                colors = listOf(
                    ProductColorOption("Forest Green", "#235342"),
                    ProductColorOption("Soft Gray", "#B7BCC2"),
                    ProductColorOption("Mustard", "#D99B26")
                ),
                modelType = modelType,
                isNew = true
            )
        )
    }

    fun updateProductPrice(productId: Int, newPrice: Double) {
        val idx = products.indexOfFirst { it.id == productId }
        if (idx >= 0) {
            products[idx] = products[idx].copy(price = newPrice)
        }
    }

    fun updateProduct(
        productId: Int,
        name: String,
        category: String,
        price: Double,
        stock: Int,
        description: String
    ) {
        val idx = products.indexOfFirst { it.id == productId }
        if (idx >= 0) {
            val old = products[idx]
            products[idx] = old.copy(
                name = name.ifBlank { old.name },
                category = category,
                price = price,
                stock = stock.coerceAtLeast(0),
                description = description.ifBlank { old.description }
            )
        }
    }

    fun deleteProduct(productId: Int) {
        products.removeAll { it.id == productId }
    }

    fun updateOrderStatus(orderNumber: String, newStatus: OrderStatus) {
        val idx = orders.indexOfFirst { it.orderNumber == orderNumber }
        if (idx >= 0) {
            orders[idx] = orders[idx].copy(status = newStatus)
        }
    }
}
