package com.example.team3_furniture_app

import android.os.Bundle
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

class ReviewActivity : ComponentActivity() {

    companion object {
        const val EXTRA_PRODUCT_ID = "extra_product_id"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val productId = intent.getIntExtra(EXTRA_PRODUCT_ID, 1)
        val product = AppRepository.getProductById(productId)
        setContent {
            MaterialTheme {
                ReviewScreen(product = product, onBack = { finish() })
            }
        }
    }
}

@Composable
fun ReviewScreen(product: Product, onBack: () -> Unit) {
    val reviews = AppRepository.reviews
    var showWriteDialog by remember { mutableStateOf(false) }
    var sortHighest by remember { mutableStateOf(false) }

    val green = Color(0xFF146C53)
    val bg = Color(0xFFEBECE8)

    val displayedReviews = remember(reviews.size, sortHighest) {
        if (sortHighest) reviews.sortedByDescending { it.rating } else reviews.toList()
    }

    if (showWriteDialog) {
        var author by remember { mutableStateOf(AppRepository.currentUser?.fullName ?: "Emma Wilson") }
        var comment by remember { mutableStateOf("") }
        var rating by remember { mutableIntStateOf(5) }
        AlertDialog(
            onDismissRequest = { showWriteDialog = false },
            title = { Text("Write a Review", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = author, onValueChange = { author = it }, label = { Text("Your Name") }, singleLine = true)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Rating: ", fontSize = 14.sp)
                        (1..5).forEach { star ->
                            Text(
                                text = if (star <= rating) "★" else "☆",
                                color = Color(0xFFF5A623),
                                fontSize = 24.sp,
                                modifier = Modifier
                                    .clickable { rating = star }
                                    .padding(horizontal = 2.dp)
                            )
                        }
                    }
                    OutlinedTextField(
                        value = comment,
                        onValueChange = { comment = it },
                        label = { Text("Your experience") },
                        minLines = 3
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (comment.isNotBlank()) {
                        AppRepository.addReview(author, rating, comment.trim())
                    }
                    showWriteDialog = false
                }) { Text("Submit", color = green, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showWriteDialog = false }) { Text("Cancel") }
            }
        )
    }

    Scaffold(
        containerColor = bg,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(onClick = onBack, shape = CircleShape, color = Color(0xFFF4F4F4), modifier = Modifier.size(38.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(painter = painterResource(id = R.drawable.ic_back_chevron), contentDescription = "Back", tint = Color(0xFF222222), modifier = Modifier.size(18.dp))
                        }
                    }
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        Text("Reviews", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF222222))
                    }
                    Spacer(modifier = Modifier.size(38.dp))
                }

                // Product summary strip matching Image 2
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFEBECE8))
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = product.imageRes),
                        contentDescription = product.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(product.name, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = green)
                        Text("${product.category} · Customer reviews", fontSize = 12.sp, color = Color(0xFF888888))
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
            contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp)
        ) {
            // Rating summary card with 5-star breakdown bars
            item {
                Surface(shape = RoundedCornerShape(18.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            horizontalAlignment = Alignment.Start,
                            modifier = Modifier.padding(end = 18.dp)
                        ) {
                            Text("4.6", fontSize = 34.sp, fontWeight = FontWeight.Bold, color = Color(0xFF222222))
                            Text("★★★★★", color = Color(0xFFF5A623), fontSize = 16.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Based on ${reviews.size + 124} reviews", fontSize = 11.sp, color = Color(0xFF888888))
                        }

                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            val bars = listOf(
                                Triple(5, 0.72f, 90),
                                Triple(4, 0.24f, 29),
                                Triple(3, 0.08f, 7),
                                Triple(2, 0.03f, 1),
                                Triple(1, 0.03f, 1)
                            )
                            bars.forEach { (star, fraction, count) ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("$star ★", fontSize = 11.sp, color = Color(0xFF666666), modifier = Modifier.width(24.dp))
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(3.dp))
                                            .background(Color(0xFFE8ECE9))
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxHeight()
                                                .fillMaxWidth(fraction)
                                                .clip(RoundedCornerShape(3.dp))
                                                .background(green)
                                        )
                                    }
                                    Text("$count", fontSize = 11.sp, color = Color(0xFF888888), modifier = Modifier.width(24.dp), textAlign = androidx.compose.ui.text.style.TextAlign.End)
                                }
                            }
                        }
                    }
                }
            }

            // Full-width Write a Review button
            item {
                Button(
                    onClick = { showWriteDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = green),
                    shape = RoundedCornerShape(26.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Write a Review", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Header row: Customer reviews / Most recent v
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Customer reviews", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF222222))
                    Text(
                        text = if (sortHighest) "Highest rated ▾" else "Most recent ▾",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = green,
                        modifier = Modifier.clickable { sortHighest = !sortHighest }
                    )
                }
            }

            items(displayedReviews, key = { it.id }) { rev ->
                Surface(shape = RoundedCornerShape(16.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFDFF3EB)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(rev.author.take(1).uppercase(), color = green, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(rev.author, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF222222))
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Box(
                                            modifier = Modifier
                                                .size(14.dp)
                                                .clip(CircleShape)
                                                .background(green),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(10.dp))
                                        }
                                    }
                                    Text("★".repeat(rev.rating), color = Color(0xFFF5A623), fontSize = 13.sp)
                                }
                            }
                            Text(rev.date, fontSize = 11.sp, color = Color(0xFF888888))
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(rev.comment, fontSize = 13.sp, color = Color(0xFF555555), lineHeight = 19.sp)
                    }
                }
            }
        }
    }
}
