package com.example.team3_furniture_app

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import java.util.Locale

class ProductDetailActivity : ComponentActivity() {

    companion object {
        const val EXTRA_PRODUCT_ID = "extra_product_id"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val productId = intent.getIntExtra(EXTRA_PRODUCT_ID, 1)
        val product = AppRepository.getProductById(productId)

        setContent {
            MaterialTheme {
                ProductDetailScreen(
                    product = product,
                    onBack = { finish() },
                    onOpen3DFull = { colorHex ->
                        startActivity(
                            Intent(this, ArProgressActivity::class.java).apply {
                                putExtra(ArProgressActivity.EXTRA_PRODUCT_ID, product.id)
                                putExtra(ArProgressActivity.EXTRA_COLOR_HEX, colorHex)
                            }
                        )
                    },
                    onOpenReview = {
                        startActivity(
                            Intent(this, ReviewActivity::class.java).apply {
                                putExtra(ReviewActivity.EXTRA_PRODUCT_ID, product.id)
                            }
                        )
                    },
                    onAddedToCart = {
                        startActivity(Intent(this, CartActivity::class.java))
                    }
                )
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun ProductDetailScreen(
    product: Product,
    onBack: () -> Unit,
    onOpen3DFull: (String) -> Unit,
    onOpenReview: () -> Unit,
    onAddedToCart: () -> Unit
) {
    val context = LocalContext.current
    var quantity by remember { mutableIntStateOf(1) }
    var selectedColorIndex by remember { mutableIntStateOf(0) }
    var activeTab by remember { mutableStateOf("Overview") }
    var expandedDesc by remember { mutableStateOf(false) }
    var isFavorite by remember { mutableStateOf(AppRepository.isFavorite(product.id)) }
    var useReal3D by remember { mutableStateOf(false) }
    var targetRotationY by remember { mutableFloatStateOf(0f) }

    val animatedRotationY by animateFloatAsState(
        targetValue = targetRotationY,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "rot360"
    )
    val heartScale by animateFloatAsState(
        targetValue = if (isFavorite) 1.2f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "favScale"
    )

    val green = Color(0xFF146C53)
    val selectedColor = product.colors.getOrNull(selectedColorIndex) ?: ProductColorOption("Default", "#8AB2B8")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFEBECE8))
    ) {
        // Top Showcase Area (with proper statusBarsPadding)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.47f)
                .statusBarsPadding()
        ) {
            // Product Image (360° drag) OR Native OpenGL ES 2.0 GLB 3D Model
            if (useReal3D) {
                GlbModelView(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 56.dp, bottom = 36.dp),
                    assetName = product.glbAsset,
                    autoRotate = true,
                    zoomDistance = 4.5f
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectHorizontalDragGestures(
                                onDragEnd = { targetRotationY = 0f },
                                onDragCancel = { targetRotationY = 0f },
                                onHorizontalDrag = { change, dragAmount ->
                                    change.consume()
                                    targetRotationY = (targetRotationY + dragAmount * 0.5f).coerceIn(-65f, 65f)
                                }
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    // Subtle 360° ellipse track at bottom
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth(0.68f)
                            .height(54.dp)
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 14.dp)
                    ) {
                        drawArc(
                            color = Color(0xFF666666),
                            startAngle = 10f,
                            sweepAngle = 160f,
                            useCenter = false,
                            style = Stroke(width = 3f, cap = StrokeCap.Round)
                        )
                    }

                    Image(
                        painter = painterResource(id = product.imageRes),
                        contentDescription = product.name,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 44.dp, vertical = 48.dp)
                            .graphicsLayer {
                                rotationY = animatedRotationY
                                cameraDistance = 12f * density
                            }
                    )
                }
            }

            // Top Action Bar (safe below status bar)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onBack,
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 2.dp,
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

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        onClick = {
                            isFavorite = AppRepository.toggleFavorite(product.id)
                            Toast.makeText(
                                context,
                                if (isFavorite) "Saved to Favorites" else "Removed from Favorites",
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        shape = CircleShape,
                        color = Color.White,
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .size(40.dp)
                            .scale(heartScale)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Favorite",
                                tint = if (isFavorite) Color(0xFFE53935) else Color(0xFF222222),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Surface(
                        onClick = {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    "Check out ${product.name} ($${product.price.toInt()}) at Nordic Furniture Store!"
                                )
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Share Furniture"))
                        },
                        shape = CircleShape,
                        color = Color.White,
                        shadowElevation = 2.dp,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Share, contentDescription = "Share", tint = Color(0xFF222222), modifier = Modifier.size(18.dp))
                        }
                    }

                    Surface(
                        onClick = { onOpen3DFull(selectedColor.hex) },
                        shape = CircleShape,
                        color = Color.White,
                        shadowElevation = 2.dp,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_cube_3d),
                                contentDescription = "3D View",
                                tint = green,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // 360° / 3D Switch Pill at bottom center of showcase
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 10.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.White.copy(alpha = 0.94f))
                    .padding(horizontal = 4.dp, vertical = 3.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (!useReal3D) green else Color.Transparent)
                        .clickable { useReal3D = false }
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "360° Photo",
                        color = if (!useReal3D) Color.White else Color(0xFF555555),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (useReal3D) green else Color.Transparent)
                        .clickable { useReal3D = true }
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "3D Model (.glb)",
                        color = if (useReal3D) Color.White else Color(0xFF555555),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Bottom White Details Sheet (fills to bottom with navigationBarsPadding)
        Surface(
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = Color.White,
            shadowElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.53f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 20.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                ) {
                    // Name & Price
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = product.name,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1B4D3E),
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFF111111))) {
                                    append(String.format(Locale.US, "$%.0f", product.price))
                                }
                                withStyle(SpanStyle(fontSize = 13.sp, color = Color(0xFF999999))) {
                                    append(".00")
                                }
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Rating
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("★", color = Color(0xFFF5A623), fontSize = 16.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${product.rating} (${product.reviewCountText})",
                            color = Color(0xFF888888),
                            fontSize = 13.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Color swatches + Quantity +/-
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("Color", color = Color(0xFF1B4D3E), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            product.colors.forEachIndexed { idx, opt ->
                                val parsed = Color(android.graphics.Color.parseColor(opt.hex))
                                val selected = idx == selectedColorIndex
                                val swatchScale by animateFloatAsState(
                                    targetValue = if (selected) 1.18f else 1.0f,
                                    label = "swatchScale"
                                )
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .scale(swatchScale)
                                        .clip(CircleShape)
                                        .background(parsed)
                                        .then(
                                            if (selected) Modifier.border(2.dp, Color(0xFF1B4D3E), CircleShape)
                                            else Modifier
                                        )
                                        .clickable { selectedColorIndex = idx }
                                )
                            }
                        }

                        // Clean - 1 + Quantity Pill
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color(0xFFF4F4F4))
                                .border(1.dp, Color(0xFF333333), RoundedCornerShape(20.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "−",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF222222),
                                modifier = Modifier
                                    .clickable { if (quantity > 1) quantity-- }
                                    .padding(horizontal = 6.dp)
                            )
                            Text(
                                text = "$quantity",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF111111),
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                            Text(
                                text = "+",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF222222),
                                modifier = Modifier
                                    .clickable { if (quantity < 20) quantity++ }
                                    .padding(horizontal = 6.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Tabs: Overview / Material / Review
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf("Overview" to "Over view", "Material" to "Material", "Review" to "Review").forEach { (key, label) ->
                            val selected = activeTab == key
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) Color(0xFF111111) else Color(0xFFDCDCDC))
                                    .clickable {
                                        if (key == "Review") onOpenReview()
                                        else activeTab = key
                                    }
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = label,
                                    color = if (selected) Color.White else Color(0xFF444444),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text("About Product", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF111111))
                    Spacer(modifier = Modifier.height(6.dp))

                    AnimatedContent(
                        targetState = activeTab,
                        transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(180)) },
                        label = "tabContent"
                    ) { tab ->
                        val bodyText = if (tab == "Overview") product.description else product.materialInfo
                        Column(modifier = Modifier.animateContentSize()) {
                            Text(
                                text = bodyText,
                                color = Color(0xFF777777),
                                fontSize = 13.sp,
                                lineHeight = 19.sp,
                                maxLines = if (expandedDesc) 10 else 3
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (expandedDesc) "Show Less" else "Read More",
                                color = green,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable { expandedDesc = !expandedDesc }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Gradient Add to Cart Button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(
                            Brush.horizontalGradient(listOf(Color(0xFF1F7A65), Color(0xFF34D399)))
                        )
                        .clickable {
                            AppRepository.addToCart(product, selectedColor.name, quantity)
                            Toast.makeText(context, "Added ${product.name} to Cart", Toast.LENGTH_SHORT).show()
                            onAddedToCart()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = String.format(Locale.US, "Add to Cart  |  $%.0f", product.price * quantity),
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
