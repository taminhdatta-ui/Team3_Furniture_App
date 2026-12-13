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

class WarehouseActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                WarehouseScreen(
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
fun WarehouseScreen(onLogout: () -> Unit) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0=Outbound, 1=Inventory, 2=Issues
    var issueOrderNum by remember { mutableStateOf<String?>(null) }
    val green = Color(0xFF146C53)

    if (issueOrderNum != null) {
        var desc by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { issueOrderNum = null },
            title = { Text("Report Warehouse Issue ($issueOrderNum)", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Describe missing or damaged item") },
                    minLines = 3
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (desc.isNotBlank()) {
                        AppRepository.reportWarehouseIssue(issueOrderNum!!, desc.trim())
                        Toast.makeText(context, "Warehouse issue recorded", Toast.LENGTH_SHORT).show()
                    }
                    issueOrderNum = null
                }) { Text("Submit", color = green, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { issueOrderNum = null }) { Text("Cancel") } }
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
                        Text("Warehouse Staff", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = green)
                        Text("Prepare, Export & Handover Orders", fontSize = 12.sp, color = Color(0xFF777777))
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
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Outbound", "Inventory", "Issues (${AppRepository.warehouseIssues.size})").forEachIndexed { idx, label ->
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
                label = "warehouseTab"
            ) { tab ->
                when (tab) {
                    0 -> LazyColumn(
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(AppRepository.orders, key = { it.orderNumber }) { order ->
                            Surface(shape = RoundedCornerShape(16.dp), color = Color.White, shadowElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(order.orderNumber, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        Text(order.status.label, color = green, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                    order.items.forEach {
                                        Text("• ${it.title} x${it.quantity}", fontSize = 12.sp, color = Color(0xFF555555))
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = {
                                                AppRepository.packAndExportOrder(order.orderNumber)
                                                Toast.makeText(context, "Packed & exported ${order.orderNumber}", Toast.LENGTH_SHORT).show()
                                            },
                                            enabled = !order.warehousePacked,
                                            colors = ButtonDefaults.buttonColors(containerColor = green),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                        ) {
                                            Text(if (order.warehousePacked) "Exported ✓" else "Pack & Export", fontSize = 11.sp)
                                        }
                                        Button(
                                            onClick = {
                                                AppRepository.handoverOrderToShipper(order.orderNumber)
                                                NotificationHelper.sendOrderNotification(
                                                    context,
                                                    "Order ${order.orderNumber} Shipping",
                                                    "Warehouse handed over package to courier."
                                                )
                                                Toast.makeText(context, "Handed over ${order.orderNumber}", Toast.LENGTH_SHORT).show()
                                            },
                                            enabled = !order.handedToShipper,
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2B6CB0)),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                        ) {
                                            Text(if (order.handedToShipper) "Handed Over ✓" else "Handover", fontSize = 11.sp)
                                        }
                                        OutlinedButton(
                                            onClick = { issueOrderNum = order.orderNumber },
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            Text("Issue", fontSize = 11.sp, color = Color(0xFFE53935))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    1 -> LazyColumn(
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(AppRepository.products, key = { it.id }) { p ->
                            Surface(shape = RoundedCornerShape(14.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(p.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Text(p.category, fontSize = 12.sp, color = Color(0xFF777777))
                                    }
                                    Text("Stock: ${p.stock} pcs", fontWeight = FontWeight.Bold, color = green, fontSize = 14.sp)
                                }
                            }
                        }
                    }

                    2 -> LazyColumn(
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(AppRepository.warehouseIssues, key = { it.id }) { issue ->
                            Surface(shape = RoundedCornerShape(14.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${issue.orderNumber} · ${issue.status}", fontWeight = FontWeight.Bold, color = if (issue.status == "Open") Color(0xFFE53935) else green)
                                        Text(issue.description, fontSize = 12.sp, color = Color(0xFF555555))
                                    }
                                    if (issue.status == "Open") {
                                        TextButton(onClick = { AppRepository.resolveWarehouseIssue(issue.id) }) {
                                            Text("Resolve", color = green, fontWeight = FontWeight.Bold)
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
