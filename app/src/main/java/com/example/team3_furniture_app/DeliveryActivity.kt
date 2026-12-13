package com.example.team3_furniture_app

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

class DeliveryActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                DeliveryScreen(
                    onOpenMap = { order ->
                        startActivity(
                            Intent(this, ViewMapActivity::class.java).apply {
                                putExtra("extra_order_number", order.orderNumber)
                            }
                        )
                    },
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
fun DeliveryScreen(
    onOpenMap: (Order) -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0=Active, 1=History
    var failOrderNum by remember { mutableStateOf<String?>(null) }
    val green = Color(0xFF146C53)

    val activeOrders = AppRepository.orders.filter { it.status != OrderStatus.DELIVERED && it.status != OrderStatus.CANCELLED }
    val historyOrders = AppRepository.orders.filter { it.status == OrderStatus.DELIVERED || it.status == OrderStatus.CANCELLED }

    if (failOrderNum != null) {
        var reason by remember { mutableStateOf("Customer requested reschedule") }
        AlertDialog(
            onDismissRequest = { failOrderNum = null },
            title = { Text("Delivery Failed ($failOrderNum)", fontWeight = FontWeight.Bold) },
            text = { OutlinedTextField(value = reason, onValueChange = { reason = it }, label = { Text("Reason") }) },
            confirmButton = {
                TextButton(onClick = {
                    AppRepository.failDelivery(failOrderNum!!, reason)
                    Toast.makeText(context, "Delivery status updated", Toast.LENGTH_SHORT).show()
                    failOrderNum = null
                }) { Text("Confirm", color = Color(0xFFE53935), fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { failOrderNum = null }) { Text("Cancel") } }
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
                        Text("Delivery Courier", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = green)
                        Text("Assigned Orders, Delivery & COD", fontSize = 12.sp, color = Color(0xFF777777))
                    }
                    TextButton(onClick = onLogout) {
                        Text("Log Out", color = Color(0xFFE53935), fontWeight = FontWeight.Bold)
                    }
                }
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
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf("Active (${activeOrders.size})", "History (${historyOrders.size})").forEachIndexed { idx, label ->
                    val active = selectedTab == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (active) green else Color.White)
                            .clickable { selectedTab = idx }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(label, color = if (active) Color.White else Color(0xFF555555), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Crossfade(
                targetState = selectedTab,
                animationSpec = tween(220),
                label = "deliveryTab"
            ) { tab ->
                val list = if (tab == 0) activeOrders else historyOrders
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(list, key = { it.orderNumber }) { order ->
                        Surface(shape = RoundedCornerShape(16.dp), color = Color.White, shadowElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(order.orderNumber, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    Text(order.status.label, color = green, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                                Text("Address: ${order.shippingAddress}", fontSize = 12.sp, color = Color(0xFF555555))
                                val isCod = order.paymentMethod.contains("COD", ignoreCase = true)
                                Text(
                                    text = if (isCod) String.format(Locale.US, "Collect COD: $%.2f", order.total) else "Paid Online",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isCod) Color(0xFFD98245) else green
                                )
                                if (order.deliveryNote.isNotBlank()) {
                                    Text("Note: ${order.deliveryNote}", fontSize = 11.sp, color = Color(0xFF777777))
                                }
                                if (tab == 0) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = {
                                                AppRepository.completeDelivery(order.orderNumber, codCollected = isCod)
                                                NotificationHelper.sendOrderNotification(
                                                    context,
                                                    "Delivered ${order.orderNumber}",
                                                    "Your furniture order has been delivered!"
                                                )
                                                Toast.makeText(context, "Delivered ${order.orderNumber}!", Toast.LENGTH_SHORT).show()
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = green),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                        ) {
                                            Text(if (isCod) "Deliver & COD" else "Mark Delivered", fontSize = 11.sp)
                                        }
                                        OutlinedButton(
                                            onClick = { failOrderNum = order.orderNumber },
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            Text("Failed", fontSize = 11.sp, color = Color(0xFFE53935))
                                        }
                                        OutlinedButton(
                                            onClick = { onOpenMap(order) },
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            Text("Map", fontSize = 11.sp, color = green)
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
