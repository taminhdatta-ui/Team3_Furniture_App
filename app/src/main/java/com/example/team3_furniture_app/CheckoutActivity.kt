package com.example.team3_furniture_app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

class CheckoutActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                CheckoutScreen(
                    onBack = { finish() },
                    onPlaceCodOrder = {
                        val order = AppRepository.placeOrder(paymentMethod = "Cash on Delivery (COD)", discount = 0.0)
                        NotificationHelper.sendOrderNotification(
                            this,
                            "Order Placed ${order.orderNumber}",
                            "Your COD order ($${order.total.toInt()}) is being prepared."
                        )
                        startActivity(Intent(this, OrderConfigActivity::class.java))
                        finish()
                    },
                    onProceedToOnlinePayment = { methodLabel ->
                        startActivity(
                            Intent(this, PaymentActivity::class.java).apply {
                                putExtra(PaymentActivity.EXTRA_PAYMENT_METHOD, methodLabel)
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
fun CheckoutScreen(
    onBack: () -> Unit,
    onPlaceCodOrder: () -> Unit,
    onProceedToOnlinePayment: (String) -> Unit
) {
    val selectedItems = remember { AppRepository.getSelectedCartItems() }
    val subtotal = remember(selectedItems) { selectedItems.sumOf { it.price * it.quantity } }
    val shippingFee = 15.0
    val total = subtotal + shippingFee

    var address by remember { mutableStateOf(AppRepository.shippingAddress) }
    var showAddressDialog by remember { mutableStateOf(false) }
    var selectedMethod by remember { mutableIntStateOf(0) } // 0=COD, 1=Bank Transfer, 2=E-wallet

    val green = Color(0xFF146C53)
    val bg = Color(0xFFEBECE8)

    if (showAddressDialog) {
        var label by remember { mutableStateOf("Home") }
        var name by remember { mutableStateOf(address.fullName) }
        var phone by remember { mutableStateOf(address.phone) }
        var line1 by remember { mutableStateOf(address.line1) }
        var line2 by remember { mutableStateOf(address.line2) }
        AlertDialog(
            onDismissRequest = { showAddressDialog = false },
            title = { Text("Select or Add Address", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppRepository.savedAddresses.forEach { saved ->
                        Surface(
                            onClick = {
                                address = saved
                                AppRepository.selectSavedAddress(saved)
                                showAddressDialog = false
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = if (saved == address) Color(0xFFE3F3ED) else Color(0xFFF6F6F6),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("${saved.label} · ${saved.fullName}", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = green)
                                Text("${saved.line1}, ${saved.line2}", fontSize = 11.sp, color = Color(0xFF555555))
                            }
                        }
                    }
                    HorizontalDivider()
                    OutlinedTextField(value = label, onValueChange = { label = it }, label = { Text("Label (e.g. Home)") }, singleLine = true)
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, singleLine = true)
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, singleLine = true)
                    OutlinedTextField(value = line1, onValueChange = { line1 = it }, label = { Text("Street Address") }, singleLine = true)
                    OutlinedTextField(value = line2, onValueChange = { line2 = it }, label = { Text("City / Zip") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val updated = ShippingAddress(name, phone, line1, line2, label.ifBlank { "Home" })
                    address = updated
                    AppRepository.addSavedAddress(updated)
                    showAddressDialog = false
                }) { Text("Add New", color = green, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showAddressDialog = false }) { Text("Close") }
            }
        )
    }

    Scaffold(
        containerColor = bg,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = onBack,
                        shape = CircleShape,
                        color = Color.White,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_back_chevron),
                                contentDescription = "Back",
                                tint = Color(0xFF222222),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        Text("Checkout", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = green)
                    }
                    Spacer(modifier = Modifier.size(40.dp))
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Cart", color = Color(0xFF777777), fontSize = 13.sp)
                    Text("   >   ", color = Color(0xFF888888), fontSize = 13.sp)
                    Text("Shipping", color = Color(0xFF777777), fontSize = 13.sp)
                    Text("   >   ", color = Color(0xFF888888), fontSize = 13.sp)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(green)
                            .padding(horizontal = 14.dp, vertical = 5.dp)
                    ) {
                        Text("Payment", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        bottomBar = {
            Surface(color = Color.White, shadowElevation = 10.dp) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                ) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Subtotal · ${selectedItems.sumOf { it.quantity }} items", color = Color(0xFF888888), fontSize = 13.sp)
                        Text(String.format(Locale.US, "$%.2f", subtotal), color = Color(0xFF222222), fontSize = 13.sp)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Standard shipping", color = Color(0xFF888888), fontSize = 13.sp)
                        Text(String.format(Locale.US, "$%.2f", shippingFee), color = Color(0xFFD98245), fontSize = 13.sp)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Total to pay", color = green, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text(String.format(Locale.US, "$%.2f", total), color = green, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = {
                            when (selectedMethod) {
                                0 -> onPlaceCodOrder()
                                1 -> onProceedToOnlinePayment("Credit/Debit Card")
                                else -> onProceedToOnlinePayment("PayPal")
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = green),
                        shape = RoundedCornerShape(28.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Text(
                            text = if (selectedMethod == 0) "Place Order - Pay on Delivery  →" else "Proceed to Payment  →",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Order Summary", color = green, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("${selectedItems.size} items", color = Color(0xFF888888), fontSize = 12.sp)
                }
            }

            items(selectedItems, key = { it.id }) { item ->
                Surface(shape = RoundedCornerShape(16.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = item.imageRes),
                            contentDescription = item.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFE6E6E6))
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF222222))
                            Text(item.subtitle, fontSize = 12.sp, color = Color(0xFF888888))
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(String.format(Locale.US, "$%.0f", item.price * item.quantity), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF222222))
                            Text("Qty: ${item.quantity}", fontSize = 12.sp, color = Color(0xFF888888))
                        }
                    }
                }
            }

            // Shipping Address
            item {
                Surface(shape = RoundedCornerShape(16.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_location),
                                    contentDescription = null,
                                    tint = green,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Shipping Address", color = green, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                            Text(
                                text = "Change",
                                color = green,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.clickable { showAddressDialog = true }
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(address.fullName, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF222222))
                            Text(address.phone, fontSize = 12.sp, color = Color(0xFF777777))
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(address.line1, fontSize = 13.sp, color = Color(0xFF666666))
                        Text(address.line2, fontSize = 13.sp, color = Color(0xFF666666))
                    }
                }
            }

            // Payment Methods
            item {
                Text("Payment Method", color = green, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }

            item {
                PaymentMethodOptionCard(
                    iconRes = R.drawable.ic_wallet,
                    title = "Cash on Delivery (COD)",
                    subtitle = "Pay when your furniture arrives",
                    selected = selectedMethod == 0,
                    onClick = { selectedMethod = 0 }
                )
                Spacer(modifier = Modifier.height(10.dp))
                PaymentMethodOptionCard(
                    iconRes = R.drawable.ic_bank,
                    title = "Bank Transfer / Card",
                    subtitle = "Pay securely with Credit/Debit card",
                    selected = selectedMethod == 1,
                    onClick = { selectedMethod = 1 }
                )
                Spacer(modifier = Modifier.height(10.dp))
                PaymentMethodOptionCard(
                    iconRes = R.drawable.ic_wallet,
                    title = "E-wallet (Apple Pay / PayPal)",
                    subtitle = "Fast, secure digital payment",
                    selected = selectedMethod == 2,
                    onClick = { selectedMethod = 2 }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun PaymentMethodOptionCard(
    iconRes: Int,
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val green = Color(0xFF146C53)
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (selected) Modifier.border(1.5.dp, green, RoundedCornerShape(16.dp))
                else Modifier
            )
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                tint = if (selected) green else Color(0xFF666666),
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (selected) green else Color(0xFF222222)
                )
                Text(subtitle, fontSize = 12.sp, color = Color(0xFF888888))
            }
            RadioButton(
                selected = selected,
                onClick = onClick,
                colors = RadioButtonDefaults.colors(selectedColor = green)
            )
        }
    }
}
