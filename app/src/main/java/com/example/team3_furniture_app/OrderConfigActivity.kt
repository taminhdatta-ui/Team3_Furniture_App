package com.example.team3_furniture_app

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

class OrderConfigActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val order = AppRepository.latestOrder ?: AppRepository.orders.first()
        setContent {
            MaterialTheme {
                OrderSuccessScreen(
                    order = order,
                    onClose = { finish() },
                    onViewOrder = {
                        startActivity(Intent(this, MyOrderActivity::class.java))
                        finish()
                    },
                    onContinueShopping = {
                        startActivity(
                            Intent(this, HomeActivity::class.java).apply {
                                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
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
fun OrderSuccessScreen(
    order: Order,
    onClose: () -> Unit,
    onViewOrder: () -> Unit,
    onContinueShopping: () -> Unit
) {
    val context = LocalContext.current
    val green = Color(0xFF146C53)
    val bg = Color(0xFFEBECE8)

    Scaffold(
        containerColor = bg,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Spacer(modifier = Modifier.size(40.dp))
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Text("Order confirmation", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = green)
                }
                Surface(
                    onClick = onClose,
                    shape = CircleShape,
                    color = Color.White,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color(0xFF222222), modifier = Modifier.size(18.dp))
                    }
                }
            }
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(bg)
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Button(
                    onClick = onViewOrder,
                    colors = ButtonDefaults.buttonColors(containerColor = green),
                    shape = RoundedCornerShape(28.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text("View My Order  →", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Continue Shopping",
                    color = green,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clickable { onContinueShopping() }
                        .padding(6.dp)
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFD6EDE4)),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(green),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text("Order Placed Successfully!", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = green)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Thank you for your purchase. Your order has been received.",
                        fontSize = 13.sp,
                        color = Color(0xFF777777),
                        textAlign = TextAlign.Center
                    )
                }
            }

            item {
                Surface(shape = RoundedCornerShape(16.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Order Number", fontSize = 12.sp, color = Color(0xFF888888))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(order.orderNumber, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF222222))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_copy),
                                        contentDescription = "Copy",
                                        tint = Color(0xFF777777),
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clickable {
                                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                cm.setPrimaryClip(ClipData.newPlainText("Order", order.orderNumber))
                                                Toast.makeText(context, "Copied ${order.orderNumber}", Toast.LENGTH_SHORT).show()
                                            }
                                    )
                                }
                                Text(order.dateTime, fontSize = 12.sp, color = Color(0xFF888888))
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFDFF3EB))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text("• Order Confirmed", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = green)
                            }
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = Color(0xFFEEEEEE))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(painter = painterResource(id = R.drawable.ic_wallet), contentDescription = null, tint = green, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(order.paymentMethod, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF222222))
                                Text("Delivery to ${order.shippingAddress}", fontSize = 12.sp, color = Color(0xFF888888))
                            }
                        }
                    }
                }
            }

            items(order.items) { item ->
                Surface(shape = RoundedCornerShape(16.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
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
                            Text(String.format(Locale.US, "$%.0f", item.price), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF222222))
                        }
                        Text("Qty: ${item.quantity}", fontSize = 12.sp, color = Color(0xFF888888))
                    }
                }
            }

            item {
                Surface(shape = RoundedCornerShape(16.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Payment Summary", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = green)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Subtotal", color = Color(0xFF888888), fontSize = 13.sp)
                            Text(String.format(Locale.US, "$%.2f", order.subtotal), color = Color(0xFF222222), fontSize = 13.sp)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Standard shipping", color = Color(0xFF888888), fontSize = 13.sp)
                            Text(String.format(Locale.US, "$%.2f", order.shippingFee), color = Color(0xFFD98245), fontSize = 13.sp)
                        }
                        if (order.discount > 0) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Discount", color = Color(0xFF888888), fontSize = 13.sp)
                                Text(String.format(Locale.US, "-$%.2f", order.discount), color = green, fontSize = 13.sp)
                            }
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = Color(0xFFEEEEEE))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Total Payment", color = green, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text(String.format(Locale.US, "$%.2f", order.total), color = green, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
