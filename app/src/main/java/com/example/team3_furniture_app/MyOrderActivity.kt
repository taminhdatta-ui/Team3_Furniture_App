package com.example.team3_furniture_app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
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

class MyOrderActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                MyOrdersScreen(
                    onBack = { finish() },
                    onViewMap = { order ->
                        startActivity(
                            Intent(this, ViewMapActivity::class.java).apply {
                                putExtra("extra_order_number", order.orderNumber)
                            }
                        )
                    }
                )
            }
        }
    }
}

@Composable
fun MyOrdersScreen(
    onBack: () -> Unit,
    onViewMap: (Order) -> Unit
) {
    val tabs = listOf("All", "Pending", "Confirmed", "Shipping", "Delivered", "Cancelled")
    var selectedTab by remember { mutableStateOf("All") }
    var showSearch by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }

    val filteredOrders = AppRepository.orders.filter { order ->
        val tabMatch = selectedTab == "All" || order.status.label == selectedTab
        val q = query.trim().lowercase(Locale.US)
        val searchMatch = q.isEmpty() ||
            order.orderNumber.lowercase(Locale.US).contains(q) ||
            order.items.any { it.title.lowercase(Locale.US).contains(q) }
        tabMatch && searchMatch
    }

    val green = Color(0xFF146C53)
    val bg = Color(0xFFEBECE8)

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
                        Text("My Orders", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = green)
                    }
                    Surface(
                        onClick = { showSearch = !showSearch },
                        shape = CircleShape,
                        color = Color.White,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Search, contentDescription = "Search", tint = Color(0xFF222222), modifier = Modifier.size(20.dp))
                        }
                    }
                }

                if (showSearch) {
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text("Search order # or product...") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White, RoundedCornerShape(14.dp))
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    tabs.forEach { tab ->
                        val active = tab == selectedTab
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(18.dp))
                                .background(if (active) green else Color.White)
                                .clickable { selectedTab = tab }
                                .padding(horizontal = 14.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = tab,
                                color = if (active) Color.White else Color(0xFF555555),
                                fontSize = 13.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                            )
                        }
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
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Your orders", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = green)
                    Text("Newest first", fontSize = 12.sp, color = Color(0xFF888888))
                }
            }

            items(filteredOrders, key = { it.orderNumber }) { order ->
                Surface(shape = RoundedCornerShape(18.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Order ${order.orderNumber}", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF222222))
                                Text(order.dateTime, fontSize = 12.sp, color = Color(0xFF888888))
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFDFF3EB))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text("• ${order.status.label}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = green)
                            }
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = Color(0xFFEEEEEE))

                        order.items.forEach { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Image(
                                    painter = painterResource(id = item.imageRes),
                                    contentDescription = item.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFFE6E6E6))
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF222222))
                                    Text(item.subtitle, fontSize = 11.sp, color = Color(0xFF888888))
                                }
                                Text(
                                    text = String.format(Locale.US, "$%.0f", item.price * item.quantity),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF222222)
                                )
                            }
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = Color(0xFFEEEEEE))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Total items: ${order.items.sumOf { it.quantity }}", fontSize = 12.sp, color = Color(0xFF888888))
                                Text(
                                    text = String.format(Locale.US, "$%.2f", order.total),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = green
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (order.status == OrderStatus.PENDING || order.status == OrderStatus.CONFIRMED) {
                                    OutlinedButton(
                                        onClick = { AppRepository.cancelOrder(order.orderNumber) },
                                        shape = RoundedCornerShape(20.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                                    ) {
                                        Text("Cancel", color = Color(0xFFE53935), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Button(
                                    onClick = { onViewMap(order) },
                                    colors = ButtonDefaults.buttonColors(containerColor = green),
                                    shape = RoundedCornerShape(20.dp),
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                                ) {
                                    Text("View Map", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
