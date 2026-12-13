package com.example.team3_furniture_app

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File
import java.util.Locale

class OwnerDashboardActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                OwnerDashboardScreen(
                    onLogout = {
                        AppRepository.logout()
                        startActivity(
                            Intent(this, LoginActivity::class.java).apply {
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                            }
                        )
                        finish()
                    }
                )
            }
        }
    }
}

@Composable
fun OwnerDashboardScreen(onLogout: () -> Unit) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0=Revenue, 1=Products, 2=Promos, 3=Orders
    var showAddProductDialog by remember { mutableStateOf(false) }
    var editingProduct by remember { mutableStateOf<Product?>(null) }
    var showAddPromoDialog by remember { mutableStateOf(false) }
    var editingPromo by remember { mutableStateOf<PromoCode?>(null) }
    var detailOrder by remember { mutableStateOf<Order?>(null) }

    val green = Color(0xFF146C53)
    val totalRevenue = AppRepository.orders.sumOf { it.total }

    if (showAddProductDialog) {
        var name by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Chairs") }
        var priceText by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddProductDialog = false },
            title = { Text("Add Furniture Product", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Product Name") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        listOf("Chairs", "Sofas", "Tables", "Cupboards").forEach { cat ->
                            FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat, fontSize = 11.sp) })
                        }
                    }
                    OutlinedTextField(value = priceText, onValueChange = { priceText = it }, label = { Text("Price ($)") }, singleLine = true)
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, maxLines = 2)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val price = priceText.toDoubleOrNull()
                    if (name.isNotBlank() && price != null && price > 0) {
                        AppRepository.addProduct(name.trim(), category, price, desc)
                        Toast.makeText(context, "Added $name", Toast.LENGTH_SHORT).show()
                        showAddProductDialog = false
                    }
                }) { Text("Add", color = green, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { showAddProductDialog = false }) { Text("Cancel") } }
        )
    }

    if (editingProduct != null) {
        val prod = editingProduct!!
        var name by remember(prod.id) { mutableStateOf(prod.name) }
        var category by remember(prod.id) { mutableStateOf(prod.category) }
        var priceText by remember(prod.id) { mutableStateOf(prod.price.toInt().toString()) }
        var stockText by remember(prod.id) { mutableStateOf(prod.stock.toString()) }
        var desc by remember(prod.id) { mutableStateOf(prod.description) }
        AlertDialog(
            onDismissRequest = { editingProduct = null },
            title = { Text("Edit Product", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Product Name") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        listOf("Chairs", "Sofas", "Tables", "Cupboards").forEach { cat ->
                            FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat, fontSize = 11.sp) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = priceText, onValueChange = { priceText = it }, label = { Text("Price ($)") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = stockText, onValueChange = { stockText = it }, label = { Text("Stock") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, maxLines = 2)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val price = priceText.toDoubleOrNull() ?: prod.price
                    val stock = stockText.toIntOrNull() ?: prod.stock
                    AppRepository.updateProduct(prod.id, name.trim(), category, price, stock, desc.trim())
                    Toast.makeText(context, "Updated ${name.trim()}", Toast.LENGTH_SHORT).show()
                    editingProduct = null
                }) { Text("Save", color = green, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { editingProduct = null }) { Text("Cancel") } }
        )
    }

    if (showAddPromoDialog) {
        var code by remember { mutableStateOf("") }
        var amount by remember { mutableStateOf("15") }
        var desc by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddPromoDialog = false },
            title = { Text("Create Promo Code", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("Code (e.g. SALE15)") }, singleLine = true)
                    OutlinedTextField(value = amount, onValueChange = { amount = it }, label = { Text("Discount ($)") }, singleLine = true)
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val amt = amount.toDoubleOrNull() ?: 10.0
                    if (code.isNotBlank()) {
                        AppRepository.addPromoCode(code, amt, desc.ifBlank { "Special discount" })
                        Toast.makeText(context, "Promo code added", Toast.LENGTH_SHORT).show()
                        showAddPromoDialog = false
                    }
                }) { Text("Create", color = green, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { showAddPromoDialog = false }) { Text("Cancel") } }
        )
    }

    if (editingPromo != null) {
        val pr = editingPromo!!
        var code by remember(pr.code) { mutableStateOf(pr.code) }
        var amount by remember(pr.code) { mutableStateOf(pr.discountAmount.toInt().toString()) }
        var desc by remember(pr.code) { mutableStateOf(pr.description) }
        AlertDialog(
            onDismissRequest = { editingPromo = null },
            title = { Text("Edit Promo Code", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("Promo Code") }, singleLine = true)
                    OutlinedTextField(value = amount, onValueChange = { amount = it }, label = { Text("Discount ($)") }, singleLine = true)
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val amt = amount.toDoubleOrNull() ?: pr.discountAmount
                    if (code.isNotBlank()) {
                        AppRepository.updatePromoCode(pr.code, code, amt, desc.ifBlank { pr.description })
                        Toast.makeText(context, "Promo updated", Toast.LENGTH_SHORT).show()
                        editingPromo = null
                    }
                }) { Text("Save", color = green, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { editingPromo = null }) { Text("Cancel") } }
        )
    }

    if (detailOrder != null) {
        val ord = detailOrder!!
        AlertDialog(
            onDismissRequest = { detailOrder = null },
            title = { Text("Order ${ord.orderNumber}", fontWeight = FontWeight.Bold, color = green) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Date: ${ord.dateTime}", fontSize = 12.sp, color = Color(0xFF666666))
                    Text("Status: ${ord.status.label}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = green)
                    Text("Payment: ${ord.paymentMethod}", fontSize = 12.sp)
                    Text("Address: ${ord.shippingAddress}", fontSize = 12.sp)
                    Text("Courier: ${ord.assignedShipper}", fontSize = 12.sp)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Text("Items:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    ord.items.forEach { item ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = item.imageRes),
                                contentDescription = item.title,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(36.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFFF6F6F6))
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.title, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                Text("${item.subtitle} · Qty: ${item.quantity}", fontSize = 11.sp, color = Color(0xFF777777))
                            }
                            Text(String.format(Locale.US, "$%.2f", item.price * item.quantity), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Subtotal", fontSize = 12.sp, color = Color(0xFF777777))
                        Text(String.format(Locale.US, "$%.2f", ord.subtotal), fontSize = 12.sp)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Shipping", fontSize = 12.sp, color = Color(0xFF777777))
                        Text(String.format(Locale.US, "$%.2f", ord.shippingFee), fontSize = 12.sp)
                    }
                    if (ord.discount > 0) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Discount", fontSize = 12.sp, color = Color(0xFF777777))
                            Text(String.format(Locale.US, "-$%.2f", ord.discount), fontSize = 12.sp, color = green)
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text(String.format(Locale.US, "$%.2f", ord.total), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = green)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { detailOrder = null }) { Text("Close", color = green, fontWeight = FontWeight.Bold) }
            }
        )
    }

    Scaffold(
        containerColor = Color(0xFFF3F5F3),
        topBar = {
            Surface(color = Color.White, shadowElevation = 2.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Store Owner · Business Portal", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = green)
                        Text("Products, Promos, Orders & Analytics", fontSize = 12.sp, color = Color(0xFF777777))
                    }
                    TextButton(onClick = onLogout) {
                        Text("Log Out", color = Color(0xFFE53935), fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        floatingActionButton = {
            if (selectedTab == 1 || selectedTab == 2) {
                FloatingActionButton(
                    onClick = { if (selectedTab == 1) showAddProductDialog = true else showAddPromoDialog = true },
                    containerColor = green,
                    contentColor = Color.White
                ) { Icon(Icons.Default.Add, contentDescription = "Add") }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Revenue", "Products & Stock", "Promotions", "Orders").forEachIndexed { idx, label ->
                    val active = selectedTab == idx
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (active) green else Color.White)
                            .clickable { selectedTab = idx }
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Text(label, color = if (active) Color.White else Color(0xFF555555), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Crossfade(
                targetState = selectedTab,
                animationSpec = tween(220),
                label = "ownerTab"
            ) { tab ->
                when (tab) {
                    0 -> {
                        var startAnim by remember { mutableStateOf(false) }
                        LaunchedEffect(Unit) { startAnim = true }
                        val animProgress by animateFloatAsState(
                            targetValue = if (startAnim) 1f else 0f,
                            animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
                            label = "revenueCountUp"
                        )
                        val targetRevenue = totalRevenue + 2450.0
                        val targetOrders = AppRepository.orders.size + 18

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                                OwnerStatCard(
                                    "Total Revenue",
                                    String.format(Locale.US, "$%,.2f", targetRevenue * animProgress),
                                    green,
                                    Modifier.weight(1f)
                                )
                                OwnerStatCard(
                                    "Total Orders",
                                    "${(targetOrders * animProgress).toInt()}",
                                    Color(0xFFD98245),
                                    Modifier.weight(1f)
                                )
                            }
                            OwnerRevenueChart(green, animProgress)
                            OwnerCategoryTable(green, animProgress)

                            Button(
                                onClick = {
                                    val csv = buildString {
                                        appendLine("OrderNumber,Date,Status,PaymentMethod,Subtotal,Shipping,Discount,Total")
                                        AppRepository.orders.forEach { o ->
                                            appendLine("${o.orderNumber},\"${o.dateTime}\",${o.status.label},\"${o.paymentMethod}\",${o.subtotal},${o.shippingFee},${o.discount},${o.total}")
                                        }
                                    }
                                    val outFile = File(context.filesDir, "nordic_revenue_report.csv")
                                    outFile.writeText(csv)
                                    Toast.makeText(context, "Exported: ${outFile.name}", Toast.LENGTH_SHORT).show()
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_SUBJECT, "Nordic Furniture Revenue Report (CSV)")
                                        putExtra(Intent.EXTRA_TEXT, csv)
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "Export Revenue Report (CSV)"))
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = green),
                                shape = RoundedCornerShape(24.dp),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Text("Export Revenue Report (CSV)", color = Color.White, fontWeight = FontWeight.Bold)
                            }

                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }

                    1 -> {
                        LazyColumn(
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(AppRepository.products, key = { it.id }) { p ->
                                Surface(shape = RoundedCornerShape(16.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Image(
                                            painter = painterResource(id = p.imageRes),
                                            contentDescription = p.name,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier.size(54.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFFF6F6F6))
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(p.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            Text("${p.category} · $${p.price.toInt()} · Stock: ${p.stock}", color = Color(0xFF666666), fontSize = 12.sp)
                                        }
                                        IconButton(onClick = { editingProduct = p }) {
                                            Icon(Icons.Default.Edit, contentDescription = "Edit", tint = green)
                                        }
                                        IconButton(onClick = { AppRepository.deleteProduct(p.id) }) {
                                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFE53935))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    2 -> {
                        LazyColumn(
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(AppRepository.promoCodes, key = { it.code }) { promo ->
                                Surface(shape = RoundedCornerShape(16.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("${promo.code} (-$${promo.discountAmount.toInt()})", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = green)
                                            Text(promo.description, fontSize = 12.sp, color = Color(0xFF777777))
                                        }
                                        IconButton(onClick = { editingPromo = promo }) {
                                            Icon(Icons.Default.Edit, contentDescription = "Edit Promo", tint = green)
                                        }
                                        IconButton(onClick = {
                                            AppRepository.deletePromoCode(promo.code)
                                            Toast.makeText(context, "Deleted ${promo.code}", Toast.LENGTH_SHORT).show()
                                        }) {
                                            Icon(Icons.Default.Delete, contentDescription = "Delete Promo", tint = Color(0xFFE53935))
                                        }
                                        Switch(checked = promo.isActive, onCheckedChange = { AppRepository.togglePromoActive(promo.code) })
                                    }
                                }
                            }
                        }
                    }

                    3 -> {
                        LazyColumn(
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(AppRepository.orders, key = { it.orderNumber }) { order ->
                                Surface(
                                    onClick = { detailOrder = order },
                                    shape = RoundedCornerShape(16.dp),
                                    color = Color.White,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text(order.orderNumber, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                            Text(String.format(Locale.US, "$%.2f", order.total), color = green, fontWeight = FontWeight.Bold)
                                        }
                                        Text("${order.items.size} item(s) · ${order.paymentMethod}", fontSize = 12.sp, color = Color(0xFF777777))
                                        Text("Shipper: ${order.assignedShipper}", fontSize = 11.sp, color = Color(0xFF888888))
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                listOf(OrderStatus.CONFIRMED, OrderStatus.SHIPPING, OrderStatus.DELIVERED).forEach { s ->
                                                    FilterChip(
                                                        selected = order.status == s,
                                                        onClick = { AppRepository.updateOrderStatus(order.orderNumber, s) },
                                                        label = { Text(s.label, fontSize = 10.sp) }
                                                    )
                                                }
                                            }
                                            Text(
                                                text = "Details →",
                                                color = green,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.clickable { detailOrder = order }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OwnerRevenueChart(green: Color, animProgress: Float) {
    val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    val values = listOf(320f, 480f, 290f, 610f, 740f, 890f, 540f)
    Surface(shape = RoundedCornerShape(18.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Weekly Revenue Chart", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text("+${String.format(Locale.US, "%.1f", 18.4f * animProgress)}%", color = green, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            Spacer(modifier = Modifier.height(14.dp))
            Canvas(modifier = Modifier.fillMaxWidth().height(140.dp)) {
                val slotWidth = size.width / values.size
                val barWidth = slotWidth * 0.46f
                values.forEachIndexed { idx, v ->
                    val bh = (v / 950f) * size.height * animProgress
                    drawRoundRect(
                        color = if (idx == 5) Color(0xFF22B583) else green,
                        topLeft = Offset(idx * slotWidth + (slotWidth - barWidth) / 2f, size.height - bh),
                        size = Size(barWidth, bh),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth()) {
                days.forEachIndexed { idx, d ->
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(d, fontSize = 11.sp, color = Color(0xFF666666))
                        Text("$${(values[idx] * animProgress).toInt()}", fontSize = 10.sp, color = green, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun OwnerCategoryTable(green: Color, animProgress: Float) {
    val rows = listOf(
        Triple("Chairs", 14, 1420.0 to 0.44f),
        Triple("Sofas", 6, 1098.0 to 0.34f),
        Triple("Tables", 3, 420.0 to 0.13f),
        Triple("Cupboards", 2, 316.0 to 0.09f)
    )
    Surface(shape = RoundedCornerShape(18.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Revenue by Category", fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(10.dp))
            rows.forEach { (cat, ordCount, revPair) ->
                Column(modifier = Modifier.padding(vertical = 6.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(cat, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Text("${(ordCount * animProgress).toInt()} orders", fontSize = 12.sp, color = Color(0xFF777777))
                        Text(String.format(Locale.US, "$%,.2f", revPair.first * animProgress), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = green)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)).background(Color(0xFFEEEEEE))) {
                        Box(Modifier.fillMaxHeight().fillMaxWidth(revPair.second * animProgress).clip(RoundedCornerShape(3.dp)).background(green))
                    }
                }
            }
        }
    }
}

@Composable
private fun OwnerStatCard(title: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Surface(shape = RoundedCornerShape(18.dp), color = Color.White, modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, color = Color(0xFF777777), fontSize = 12.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, color = accent, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
    }
}
