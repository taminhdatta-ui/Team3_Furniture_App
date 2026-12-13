package com.example.team3_furniture_app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class ViewMapActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val orderNum = intent.getStringExtra("extra_order_number")
        val order = AppRepository.orders.firstOrNull { it.orderNumber == orderNum }
            ?: AppRepository.orders.first()

        setContent {
            MaterialTheme {
                ViewMapScreen(
                    order = order,
                    onBack = { finish() },
                    onOpenChat = {
                        startActivity(Intent(this, ChatActivity::class.java))
                    }
                )
            }
        }
    }
}

@Composable
fun ViewMapScreen(
    order: Order,
    onBack: () -> Unit,
    onOpenChat: () -> Unit
) {
    var showCallDialog by remember { mutableStateOf(false) }
    val green = Color(0xFF146C53)
    val mint = Color(0xFF4CD3A5)
    val bg = Color(0xFFEBECE8)

    if (showCallDialog) {
        AlertDialog(
            onDismissRequest = { showCallDialog = false },
            title = { Text("Calling Brooklyn Simmons...", fontWeight = FontWeight.Bold) },
            text = { Text("Delivery Man · Order ${order.orderNumber}\n+1 (415) 555-0142\n\nConnected · 00:04") },
            confirmButton = {
                TextButton(onClick = { showCallDialog = false }) {
                    Text("End Call", color = Color(0xFFE53935), fontWeight = FontWeight.Bold)
                }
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
                        Text("View Map", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = green)
                    }
                    Spacer(modifier = Modifier.size(40.dp))
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(order.orderNumber, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF222222))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(order.dateTime.substringBefore(" ·"), fontSize = 12.sp, color = Color(0xFF888888))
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
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Map Route Card matching Image 2
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color.White,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp)
                    ) {
                        // Subtle map background + route
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height

                            // Subtle street grid lines
                            val street = Color(0xFFF3F5F4)
                            for (i in 1..4) {
                                drawLine(street, Offset(0f, h * i / 5f), Offset(w, h * i / 5f), strokeWidth = 3f)
                                drawLine(street, Offset(w * i / 5f, 0f), Offset(w * i / 5f, h), strokeWidth = 3f)
                            }

                            // Green route polyline
                            val route = Path().apply {
                                moveTo(w * 0.22f, h * 0.54f)
                                lineTo(w * 0.27f, h * 0.54f)
                                lineTo(w * 0.27f, h * 0.36f)
                                lineTo(w * 0.34f, h * 0.36f)
                                lineTo(w * 0.34f, h * 0.25f)
                                lineTo(w * 0.72f, h * 0.22f)
                                lineTo(w * 0.72f, h * 0.85f)
                            }
                            drawPath(
                                path = route,
                                color = green,
                                style = Stroke(width = 8f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )

                            // Warehouse outer mint halo + inner dot
                            drawCircle(color = Color(0xFFDFF3EB), radius = 24f, center = Offset(w * 0.22f, h * 0.54f))
                            drawCircle(color = green, radius = 8f, center = Offset(w * 0.22f, h * 0.54f))
                        }

                        // Warehouse label
                        Text(
                            text = "Warehouse",
                            fontSize = 11.sp,
                            color = Color(0xFF777777),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(start = 36.dp, top = 152.dp)
                        )

                        // GPS button top-right
                        Surface(
                            shape = CircleShape,
                            color = Color.White,
                            shadowElevation = 4.dp,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(6.dp)
                                .size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_location),
                                    contentDescription = "GPS",
                                    tint = Color(0xFF333333),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        // Delivery truck marker along route
                        Surface(
                            shape = CircleShape,
                            color = Color.White,
                            shadowElevation = 5.dp,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(end = 68.dp, top = 112.dp)
                                .size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("🚚", fontSize = 20.sp)
                            }
                        }

                        // Your address pin
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(end = 26.dp, bottom = 14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = "Your address",
                                tint = green,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Your address",
                                color = green,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // ETA card inside bottom of Map Card
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFF9FAF9),
                        shadowElevation = 2.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFDFF3EB)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_clock),
                                    contentDescription = null,
                                    tint = green,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("30 minutes left", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF222222))
                                Text("Estimated delivery time", fontSize = 12.sp, color = Color(0xFF888888))
                            }
                        }
                    }
                }
            }

            // Delivery Status & Driver Card matching Image 2
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color.White,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFDFF3EB)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🚚", fontSize = 20.sp)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Your order is on the way", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF222222))
                            Text("Your furniture will arrive as soon as possible", fontSize = 12.sp, color = Color(0xFF888888))
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 14.dp), color = Color(0xFFEEEEEE))

                    // 4-step tracker
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StepNode(label = "Order\nConfirmed", done = true, active = false, green = green)
                        StepLine(active = true, green = green, modifier = Modifier.weight(1f))
                        StepNode(label = "Processing", done = true, active = false, green = green)
                        StepLine(active = true, green = mint, modifier = Modifier.weight(1f))
                        StepNode(label = "Shipping", done = false, active = true, green = green)
                        StepLine(active = false, green = Color(0xFFE5E5E5), modifier = Modifier.weight(1f))
                        StepNode(label = "Delivered", done = false, active = false, green = green)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Driver row with portrait avatar + Chat + Call
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.driver_avatar),
                            contentDescription = "Brooklyn Simmons",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Brooklyn Simmons", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF222222))
                            Text("Delivery man", fontSize = 12.sp, color = Color(0xFF888888))
                        }
                        Surface(
                            onClick = onOpenChat,
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFE7F4EE),
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Email, contentDescription = "Chat", tint = green, modifier = Modifier.size(20.dp))
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            onClick = { showCallDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFF6F6F6),
                            modifier = Modifier
                                .size(42.dp)
                                .border(1.dp, Color(0xFFE5E5E5), RoundedCornerShape(12.dp))
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Call, contentDescription = "Call", tint = Color(0xFF333333), modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
private fun StepNode(label: String, done: Boolean, active: Boolean, green: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(
                    when {
                        done -> green
                        active -> Color(0xFFDFF3EB)
                        else -> Color(0xFFEAEAEA)
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            if (done) {
                Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
            } else {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(if (active) green else Color(0xFFAAAAAA))
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            color = if (done || active) green else Color(0xFF999999),
            fontWeight = if (done || active) FontWeight.Bold else FontWeight.Normal,
            lineHeight = 12.sp
        )
    }
}

@Composable
private fun StepLine(active: Boolean, green: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .padding(bottom = 18.dp)
            .height(2.dp)
            .background(if (active) green else Color(0xFFE5E5E5))
    )
}
