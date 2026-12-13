package com.example.team3_furniture_app

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import kotlinx.coroutines.launch
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

class HomeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                MainTabShell(
                    onProductClick = { product ->
                        startActivity(
                            Intent(this, ProductDetailActivity::class.java).apply {
                                putExtra(ProductDetailActivity.EXTRA_PRODUCT_ID, product.id)
                            }
                        )
                    },
                    onOpenScan = {
                        startActivity(
                            Intent(this, ArProgressActivity::class.java).apply {
                                putExtra(ArProgressActivity.EXTRA_PRODUCT_ID, 1)
                            }
                        )
                    },
                    onOpenCart = {
                        startActivity(Intent(this, CartActivity::class.java))
                    },
                    onOpenOrderHistory = {
                        startActivity(Intent(this, MyOrderActivity::class.java))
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
fun MainTabShell(
    onProductClick: (Product) -> Unit,
    onOpenScan: () -> Unit,
    onOpenCart: () -> Unit,
    onOpenOrderHistory: () -> Unit,
    onLogout: () -> Unit
) {
    var activeTab by remember { mutableStateOf("Home") }
    val cartCount = AppRepository.cartItems.sumOf { if (it.isChecked) it.quantity else 0 }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        containerColor = Color(0xFFF4F4F6),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            FurnitureBottomBar(
                selectedTab = activeTab,
                cartCount = cartCount,
                onHome = { activeTab = "Home" },
                onLike = { activeTab = "Like" },
                onScan = onOpenScan,
                onCart = onOpenCart,
                onProfile = { activeTab = "Profile" }
            )
        }
    ) { innerPadding ->
        // Smooth Crossfade between Home, Like, and Profile with ZERO Activity recreation flicker
        Crossfade(
            targetState = activeTab,
            animationSpec = tween(durationMillis = 220),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            label = "tabCrossfade"
        ) { tab ->
            when (tab) {
                "Home" -> HomeTabContent(
                    onProductClick = onProductClick,
                    onAvatarClick = { activeTab = "Profile" },
                    onOpenScan = onOpenScan,
                    onShowUndoSnackbar = { msg, onUndo ->
                        scope.launch {
                            snackbarHostState.currentSnackbarData?.dismiss()
                            val res = snackbarHostState.showSnackbar(
                                message = msg,
                                actionLabel = "Undo",
                                duration = SnackbarDuration.Short
                            )
                            if (res == SnackbarResult.ActionPerformed) onUndo()
                        }
                    }
                )
                "Like" -> FavoritesTabContent(
                    onBack = { activeTab = "Home" },
                    onProductClick = onProductClick
                )
                "Profile" -> ProfileTabContent(
                    onOpenOrderHistory = onOpenOrderHistory,
                    onLogout = onLogout
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeTabContent(
    onProductClick: (Product) -> Unit,
    onAvatarClick: () -> Unit,
    onOpenScan: () -> Unit,
    onShowUndoSnackbar: (String, () -> Unit) -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var showFilterSheet by remember { mutableStateOf(false) }
    var maxPrice by remember { mutableFloatStateOf(600f) }
    var minRating by remember { mutableDoubleStateOf(0.0) }
    var sortOption by remember { mutableStateOf("Featured") }

    val categories = listOf("All", "Chairs", "Sofas", "Tables", "Cupboards")

    val filteredProducts = remember(searchQuery, selectedCategory, maxPrice, minRating, sortOption, AppRepository.products.size) {
        val base = AppRepository.products.filter { product ->
            val matchesCategory = selectedCategory == "All" || product.category == selectedCategory
            val q = searchQuery.trim().lowercase(Locale.getDefault())
            val matchesQuery = q.isEmpty() ||
                product.name.lowercase(Locale.getDefault()).contains(q) ||
                product.subtitle.lowercase(Locale.getDefault()).contains(q) ||
                product.category.lowercase(Locale.getDefault()).contains(q)
            val matchesPrice = product.price <= maxPrice
            val matchesRating = product.rating >= minRating
            matchesCategory && matchesQuery && matchesPrice && matchesRating
        }
        when (sortOption) {
            "Price ↑" -> base.sortedBy { it.price }
            "Price ↓" -> base.sortedByDescending { it.price }
            "Top Rated" -> base.sortedByDescending { it.rating }
            else -> base
        }
    }

    if (showFilterSheet) {
        ModalBottomSheet(
            onDismissRequest = { showFilterSheet = false },
            containerColor = Color.White
        ) {
            Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)) {
                Text("Advanced Filters", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B4D3E))
                Spacer(modifier = Modifier.height(14.dp))
                Text("Max Price: $${maxPrice.toInt()}", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Slider(
                    value = maxPrice,
                    onValueChange = { maxPrice = it },
                    valueRange = 45f..600f,
                    colors = SliderDefaults.colors(thumbColor = Color(0xFF1B4D3E), activeTrackColor = Color(0xFF1B4D3E))
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text("Minimum Rating", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0.0 to "All", 4.5 to "4.5★+", 4.8 to "4.8★+").forEach { (r, lbl) ->
                        FilterChip(selected = minRating == r, onClick = { minRating = r }, label = { Text(lbl, fontSize = 12.sp) })
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text("Sort By", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    listOf("Featured", "Price ↑", "Price ↓", "Top Rated").forEach { s ->
                        FilterChip(selected = sortOption == s, onClick = { sortOption = s }, label = { Text(s, fontSize = 12.sp) })
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { showFilterSheet = false },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B4D3E)),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Apply (${filteredProducts.size} items)", color = Color.White, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(18.dp))
            }
        }
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp)
    ) {
        // Header with real user portrait avatar -> opens Profile
        item(span = { GridItemSpan(2) }) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Discover The Best\nFurniture",
                    color = Color(0xFF1B4D3E),
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 32.sp,
                    modifier = Modifier.weight(1f)
                )
                Image(
                    painter = painterResource(id = R.drawable.user_avatar),
                    contentDescription = "Profile",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable { onAvatarClick() }
                )
            }
        }

        // Search Bar
        item(span = { GridItemSpan(2) }) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = Color(0xFF888888),
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = "Search for furniture...",
                            color = Color(0xFFAAAAAA),
                            fontSize = 15.sp
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        textStyle = TextStyle(color = Color(0xFF111111), fontSize = 15.sp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (searchQuery.isNotEmpty()) {
                    Text(
                        text = "Clear",
                        color = Color(0xFF1B4D3E),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier
                            .clickable { searchQuery = "" }
                            .padding(horizontal = 6.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .padding(start = 6.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFE3F3ED))
                        .clickable { showFilterSheet = true }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text("Filter", color = Color(0xFF1B4D3E), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Promo Banner Slider
        item(span = { GridItemSpan(2) }) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PromoBannerCard(
                    title = "Nordic Autumn Sale",
                    subtitle = "Use code VIP20 for $20 off",
                    badge = "-20% OFF",
                    colors = listOf(Color(0xFF146C53), Color(0xFF22B583)),
                    onClick = { Toast.makeText(context, "Apply code VIP20 at checkout!", Toast.LENGTH_SHORT).show() }
                )
                PromoBannerCard(
                    title = "3D & AR Home Preview",
                    subtitle = "Rotate 360° in real time",
                    badge = "3D LIVE",
                    colors = listOf(Color(0xFF2B6CB0), Color(0xFF4299E1)),
                    onClick = onOpenScan
                )
            }
        }

        // Categories
        item(span = { GridItemSpan(2) }) {
            Column {
                Text(
                    text = "Categories",
                    color = Color(0xFF111111),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    categories.forEach { cat ->
                        val selected = cat == selectedCategory
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(22.dp))
                                .background(if (selected) Color(0xFF1B4D3E) else Color.White)
                                .clickable { selectedCategory = cat }
                                .padding(horizontal = 20.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = cat,
                                color = if (selected) Color.White else Color(0xFF555555),
                                fontSize = 14.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        // Section Title
        item(span = { GridItemSpan(2) }) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (selectedCategory == "All") "Featured Collection" else selectedCategory,
                    color = Color(0xFF111111),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${filteredProducts.size} items",
                    color = Color(0xFF777777),
                    fontSize = 13.sp
                )
            }
        }

        // Product Cards
        items(filteredProducts, key = { it.id }) { product ->
            val isFav = AppRepository.favoriteIds.contains(product.id)
            ProductGridCard(
                product = product,
                isFavorite = isFav,
                onClick = { onProductClick(product) },
                onToggleFavorite = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    val added = AppRepository.toggleFavorite(product.id)
                    if (!added) {
                        onShowUndoSnackbar("Removed ${product.name} from Favorites") {
                            AppRepository.toggleFavorite(product.id)
                        }
                    }
                },
                onAddClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    AppRepository.addToCart(product)
                    Toast.makeText(context, "Added ${product.name} to Cart", Toast.LENGTH_SHORT).show()
                }
            )
        }
    }
}

@Composable
private fun FavoritesTabContent(
    onBack: () -> Unit,
    onProductClick: (Product) -> Unit
) {
    val context = LocalContext.current
    val favorites = AppRepository.favoriteIds.mapNotNull { id ->
        AppRepository.products.firstOrNull { it.id == id }
    }
    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF3F5F3))) {
        Surface(color = Color.White, shadowElevation = 2.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(onClick = onBack, shape = CircleShape, color = Color(0xFFF4F4F4), modifier = Modifier.size(40.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(painter = painterResource(id = R.drawable.ic_back_chevron), contentDescription = "Back", tint = Color(0xFF222222), modifier = Modifier.size(18.dp))
                    }
                }
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Text("Favorites", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B4D3E))
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFE3F3ED))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text("${favorites.size} items", color = Color(0xFF106F55), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (favorites.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("♥", fontSize = 42.sp, color = Color(0xFFCCCCCC))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("No favorite items yet", color = Color(0xFF777777), fontSize = 15.sp, fontWeight = FontWeight.Medium)
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(favorites, key = { it.id }) { product ->
                    Surface(
                        onClick = { onProductClick(product) },
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White,
                        shadowElevation = 3.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(145.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xFFF7F8F7))
                            ) {
                                Image(
                                    painter = painterResource(id = product.imageRes),
                                    contentDescription = product.name,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.fillMaxSize().padding(10.dp)
                                )
                                IconButton(
                                    onClick = { AppRepository.toggleFavorite(product.id) },
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(6.dp)
                                        .size(30.dp)
                                        .background(Color.White.copy(alpha = 0.92f), CircleShape)
                                ) {
                                    Icon(Icons.Default.Favorite, contentDescription = "Remove", tint = Color(0xFF106F55), modifier = Modifier.size(16.dp))
                                }
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(8.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFFFFF8E1))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text("★ ${product.rating}", color = Color(0xFFD98200), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(product.name, color = Color(0xFF1E1E1E), fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(product.subtitle, color = Color(0xFF8E8E93), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(String.format(Locale.US, "$%.0f", product.price), color = Color(0xFFE68A45), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF1B4D3E))
                                        .clickable {
                                            AppRepository.addToCart(product)
                                            Toast.makeText(context, "Added ${product.name} to Cart", Toast.LENGTH_SHORT).show()
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "Add", tint = Color.White, modifier = Modifier.size(16.dp))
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
private fun ProfileTabContent(
    onOpenOrderHistory: () -> Unit,
    onLogout: () -> Unit
) {
    // Reuse ProfileScreen without its own bottom bar
    ProfileScreen(
        onOpenHome = {},
        onOpenFavorites = {},
        onOpenScan = {},
        onOpenCart = {},
        onOpenOrderHistory = onOpenOrderHistory,
        onLogout = onLogout,
        showBottomBar = false
    )
}

@Composable
private fun PromoBannerCard(
    title: String,
    subtitle: String,
    badge: String,
    colors: List<Color>,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .width(265.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.horizontalGradient(colors))
            .clickable { onClick() }
            .padding(16.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.White.copy(alpha = 0.22f))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(badge, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(title, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = Color.White.copy(alpha = 0.9f), fontSize = 12.sp)
        }
    }
}

@Composable
fun ProductGridCard(
    product: Product,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onAddClick: () -> Unit
) {
    val heartScale by animateFloatAsState(
        targetValue = if (isFavorite) 1.15f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "heartScale"
    )

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(145.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFF6F6F6))
            ) {
                Image(
                    painter = painterResource(id = product.imageRes),
                    contentDescription = product.name,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(10.dp)
                )
                if (product.isNew) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFE53935))
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text("NEW", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .size(30.dp)
                        .scale(heartScale)
                        .background(Color.White.copy(alpha = 0.9f), CircleShape)
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = if (isFavorite) Color(0xFF106F55) else Color(0xFF666666),
                        modifier = Modifier.size(16.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFFFF8E1))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "★ ${product.rating}",
                        color = Color(0xFFD98200),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = product.name,
                color = Color(0xFF111111),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = product.subtitle,
                color = Color(0xFF888888),
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = String.format(Locale.US, "$%.0f", product.price),
                    color = Color(0xFF1B4D3E),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF1B4D3E))
                        .clickable { onAddClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add to Cart",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun FurnitureBottomBar(
    selectedTab: String,
    cartCount: Int,
    onHome: () -> Unit,
    onLike: () -> Unit,
    onScan: () -> Unit,
    onCart: () -> Unit,
    onProfile: () -> Unit
) {
    Surface(
        color = Color.White,
        shadowElevation = 10.dp,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(64.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomBarItem(
                label = "Home",
                icon = if (selectedTab == "Home") Icons.Filled.Home else Icons.Outlined.Home,
                selected = selectedTab == "Home",
                onClick = onHome,
                modifier = Modifier.weight(1f)
            )
            BottomBarItem(
                label = "Like",
                icon = if (selectedTab == "Like") Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                selected = selectedTab == "Like",
                onClick = onLike,
                modifier = Modifier.weight(1f)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable { onScan() },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_cube_3d),
                    contentDescription = "3D / AR",
                    tint = Color(0xFF106F55),
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text("3D / AR", fontSize = 11.sp, color = Color(0xFF106F55), fontWeight = FontWeight.Medium)
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable { onCart() },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box {
                        Icon(
                            imageVector = if (selectedTab == "Cart") Icons.Filled.ShoppingCart else Icons.Outlined.ShoppingCart,
                            contentDescription = "Cart",
                            tint = if (selectedTab == "Cart") Color(0xFF106F55) else Color(0xFF888888),
                            modifier = Modifier.size(22.dp)
                        )
                        if (cartCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = 6.dp, y = (-4).dp)
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFE53935)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (cartCount > 9) "9+" else "$cartCount",
                                    color = Color.White,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        "Cart",
                        fontSize = 11.sp,
                        color = if (selectedTab == "Cart") Color(0xFF106F55) else Color(0xFF888888)
                    )
                }
            }
            BottomBarItem(
                label = "Profile",
                icon = if (selectedTab == "Profile") Icons.Filled.Person else Icons.Outlined.Person,
                selected = selectedTab == "Profile",
                onClick = onProfile,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun BottomBarItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tint = if (selected) Color(0xFF106F55) else Color(0xFF888888)
    Column(
        modifier = modifier
            .fillMaxHeight()
            .clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(imageVector = icon, contentDescription = label, tint = tint, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            color = tint,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
    }
}
