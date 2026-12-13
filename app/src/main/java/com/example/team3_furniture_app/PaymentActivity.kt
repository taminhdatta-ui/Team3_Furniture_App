package com.example.team3_furniture_app

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

class PaymentActivity : ComponentActivity() {

    companion object {
        const val EXTRA_PAYMENT_METHOD = "extra_payment_method"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val initialMethod = intent.getStringExtra(EXTRA_PAYMENT_METHOD) ?: "Credit/Debit Card"
        setContent {
            MaterialTheme {
                PaymentScreen(
                    initialMethod = initialMethod,
                    onBack = { finish() },
                    onPaySuccess = { method, discount ->
                        val order = AppRepository.placeOrder(paymentMethod = method, discount = discount)
                        NotificationHelper.sendOrderNotification(
                            this,
                            "Payment Confirmed ${order.orderNumber}",
                            "Order $${order.total.toInt()} via $method has been confirmed."
                        )
                        startActivity(Intent(this, OrderConfigActivity::class.java))
                        finish()
                    }
                )
            }
        }
    }
}

@Composable
fun PaymentScreen(
    initialMethod: String,
    onBack: () -> Unit,
    onPaySuccess: (String, Double) -> Unit
) {
    val context = LocalContext.current
    val selectedItems = remember { AppRepository.getSelectedCartItems() }
    val subtotal = remember(selectedItems) { selectedItems.sumOf { it.price * it.quantity } }
    val shippingFee = 15.0

    var selectedMethod by remember { mutableStateOf(initialMethod) }
    var promoCode by remember { mutableStateOf("") }
    var discount by remember { mutableDoubleStateOf(10.0) }
    val total = (subtotal + shippingFee - discount).coerceAtLeast(0.0)

    val green = Color(0xFF146C53)

    Scaffold(
        containerColor = Color(0xFFF0F6F3),
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_back_chevron),
                        contentDescription = "Back",
                        tint = Color(0xFF222222),
                        modifier = Modifier.size(18.dp)
                    )
                }
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Text("Payment", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Color(0xFF222222))
                }
                Spacer(modifier = Modifier.size(48.dp))
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
        ) {
            // Virtual Credit Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(185.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF137961), Color(0xFF0A3D31))
                        )
                    )
                    .padding(22.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Personal Account", color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
                    Row {
                        Box(modifier = Modifier.size(22.dp).clip(CircleShape).background(Color(0xFFEB001B)))
                        Box(modifier = Modifier.offset(x = (-8).dp).size(22.dp).clip(CircleShape).background(Color(0xFFF79E1B).copy(alpha = 0.9f)))
                    }
                }

                Text(
                    text = "••••  ••••  ••••  4589",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.align(Alignment.CenterStart)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("MARCUS HIGGINS", color = Color.White.copy(alpha = 0.9f), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    Text("08/28", color = Color.White.copy(alpha = 0.9f), fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(22.dp))
            Text("Choose Payment Method", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF222222))
            Spacer(modifier = Modifier.height(10.dp))

            listOf("Credit/Debit Card", "Apple Pay", "PayPal").forEach { method ->
                val isSelected = selectedMethod == method
                Surface(
                    onClick = { selectedMethod = method },
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .then(
                            if (isSelected) Modifier.border(1.5.dp, Color(0xFF26A67D), RoundedCornerShape(14.dp))
                            else Modifier
                        )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = method,
                            fontSize = 14.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) green else Color(0xFF222222),
                            modifier = Modifier.weight(1f)
                        )
                        RadioButton(
                            selected = isSelected,
                            onClick = { selectedMethod = method },
                            colors = RadioButtonDefaults.colors(selectedColor = green)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            Text("Promo Code", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF222222))
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White)
                    .padding(start = 16.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    if (promoCode.isEmpty()) {
                        Text("Enter promo code (e.g. SAVE10)", color = Color(0xFFAAAAAA), fontSize = 13.sp)
                    }
                    BasicTextField(
                        value = promoCode,
                        onValueChange = { promoCode = it },
                        singleLine = true,
                        textStyle = TextStyle(color = Color(0xFF222222), fontSize = 14.sp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Button(
                    onClick = {
                        val code = promoCode.trim().uppercase(Locale.US)
                        if (code == "SAVE10" || code == "NORDIC10") {
                            discount = 10.0
                            Toast.makeText(context, "Promo applied: -$10.00", Toast.LENGTH_SHORT).show()
                        } else if (code == "VIP20") {
                            discount = 20.0
                            Toast.makeText(context, "Promo applied: -$20.00", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "Try SAVE10 or VIP20", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = green),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp)
                ) {
                    Text("Apply", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Surface(shape = RoundedCornerShape(16.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Subtotal", color = Color(0xFF888888), fontSize = 13.sp)
                        Text(String.format(Locale.US, "$%.2f", subtotal), color = Color(0xFF222222), fontSize = 13.sp)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Standard shipping", color = Color(0xFF888888), fontSize = 13.sp)
                        Text(String.format(Locale.US, "$%.2f", shippingFee), color = Color(0xFF222222), fontSize = 13.sp)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Discount", color = Color(0xFF888888), fontSize = 13.sp)
                        Text(String.format(Locale.US, "-$%.2f", discount), color = green, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = Color(0xFFEEEEEE))
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Total", color = Color(0xFF222222), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text(String.format(Locale.US, "$%.2f", total), color = green, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = { onPaySuccess(selectedMethod, discount) },
                colors = ButtonDefaults.buttonColors(containerColor = green),
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_lock),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = String.format(Locale.US, "Pay $%.2f  →", total),
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Your payment is secure and encrypted",
                color = Color(0xFF888888),
                fontSize = 11.sp,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
