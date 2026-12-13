package com.example.team3_furniture_app

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class ProfileActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                ProfileScreen(
                    onOpenHome = {
                        startActivity(Intent(this, HomeActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                        })
                        finish()
                    },
                    onOpenFavorites = {
                        startActivity(Intent(this, FavoritesActivity::class.java))
                        finish()
                    },
                    onOpenScan = {
                        startActivity(Intent(this, ArProgressActivity::class.java))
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
fun ProfileScreen(
    onOpenHome: () -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenScan: () -> Unit,
    onOpenCart: () -> Unit,
    onOpenOrderHistory: () -> Unit,
    onLogout: () -> Unit,
    showBottomBar: Boolean = true
) {
    val context = LocalContext.current
    val user = AppRepository.currentUser
    val displayName = user?.fullName ?: "D.Kaphy LiLy"
    val displayEmail = user?.email ?: "kaphylily369@gmail.com"
    val cartCount = AppRepository.cartItems.sumOf { if (it.isChecked) it.quantity else 0 }

    var infoDialogTitle by remember { mutableStateOf<String?>(null) }
    var infoDialogBody by remember { mutableStateOf("") }
    var showEditProfile by remember { mutableStateOf(false) }

    if (showEditProfile) {
        var editName by remember { mutableStateOf(displayName) }
        var editPhone by remember { mutableStateOf(user?.phone ?: "") }
        var editAddress by remember { mutableStateOf(user?.address ?: "") }
        var editCity by remember { mutableStateOf(user?.city ?: "") }
        AlertDialog(
            onDismissRequest = { showEditProfile = false },
            title = { Text("Edit Profile", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = editName, onValueChange = { editName = it }, label = { Text("Full Name") }, singleLine = true)
                    OutlinedTextField(value = editPhone, onValueChange = { editPhone = it }, label = { Text("Phone") }, singleLine = true)
                    OutlinedTextField(value = editAddress, onValueChange = { editAddress = it }, label = { Text("Address") }, singleLine = true)
                    OutlinedTextField(value = editCity, onValueChange = { editCity = it }, label = { Text("City") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    AppRepository.updateProfile(editName, editPhone, editAddress, editCity)
                    Toast.makeText(context, "Profile updated!", Toast.LENGTH_SHORT).show()
                    showEditProfile = false
                }) { Text("Save", color = Color(0xFF146C53), fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showEditProfile = false }) { Text("Cancel") }
            }
        )
    }

    if (infoDialogTitle != null) {
        AlertDialog(
            onDismissRequest = { infoDialogTitle = null },
            title = { Text(infoDialogTitle ?: "", fontWeight = FontWeight.Bold) },
            text = { Text(infoDialogBody) },
            confirmButton = {
                TextButton(onClick = { infoDialogTitle = null }) {
                    Text("OK", color = Color(0xFF146C53), fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    val green = Color(0xFF1B4D3E)

    Scaffold(
        containerColor = Color.White,
        bottomBar = {
            if (showBottomBar) {
                FurnitureBottomBar(
                    selectedTab = "Profile",
                    cartCount = cartCount,
                    onHome = onOpenHome,
                    onLike = onOpenFavorites,
                    onScan = onOpenScan,
                    onCart = onOpenCart,
                    onProfile = {}
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "My Profile",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = green
            )

            Spacer(modifier = Modifier.height(22.dp))

            // Avatar + camera badge
            Box(contentAlignment = Alignment.BottomEnd) {
                Image(
                    painter = painterResource(id = R.drawable.user_avatar),
                    contentDescription = displayName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(86.dp)
                        .clip(CircleShape)
                )
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF146C53)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_camera),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(displayName, fontSize = 19.sp, fontWeight = FontWeight.Bold, color = green)
            Spacer(modifier = Modifier.height(2.dp))
            Text(displayEmail, fontSize = 12.sp, color = Color(0xFF999999))
            if (user != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text("${user.phone} · ${user.city}", fontSize = 11.sp, color = Color(0xFF777777))
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFE3F3ED))
                        .padding(horizontal = 10.dp, vertical = 3.dp)
                ) {
                    Text(user.membershipTier, color = Color(0xFF146C53), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            // Account section
            Text(
                text = "Account",
                fontSize = 13.sp,
                color = Color(0xFF999999),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))

            ProfileMenuRow(
                iconRes = R.drawable.ic_settings,
                iconBg = Color(0xFFEAEAEA),
                iconTint = Color(0xFF444444),
                title = "Settings (Edit Profile)",
                onClick = { showEditProfile = true }
            )
            ProfileMenuRow(
                iconRes = R.drawable.ic_notification,
                iconBg = Color(0xFFD6F5F5),
                iconTint = Color(0xFF00A8A8),
                title = "Notifications",
                onClick = { Toast.makeText(context, "Notifications enabled", Toast.LENGTH_SHORT).show() }
            )
            ProfileMenuRow(
                iconRes = R.drawable.ic_clock,
                iconBg = Color(0xFFFDE6CC),
                iconTint = Color(0xFFE68A2E),
                title = "Order History",
                onClick = onOpenOrderHistory
            )

            Spacer(modifier = Modifier.height(18.dp))

            // General section
            Text(
                text = "General",
                fontSize = 13.sp,
                color = Color(0xFF999999),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))

            ProfileMenuRow(
                iconRes = R.drawable.ic_lock,
                iconBg = Color(0xFFD8EBFF),
                iconTint = Color(0xFF2B7FFF),
                title = "Privacy & Policy",
                onClick = {
                    infoDialogTitle = "Privacy & Policy"
                    infoDialogBody = "Nordic Furniture Store protects your personal information and order history with end-to-end encryption."
                }
            )
            ProfileMenuRow(
                iconRes = R.drawable.ic_info,
                iconBg = Color(0xFFFFF5CC),
                iconTint = Color(0xFFD9A300),
                title = "Terms & Conditions",
                onClick = {
                    infoDialogTitle = "Terms & Conditions"
                    infoDialogBody = "All furniture orders include a 30-day return guarantee and 2-year wood frame warranty."
                }
            )
            ProfileMenuRow(
                iconRes = R.drawable.ic_logout,
                iconBg = Color(0xFFFFDCDC),
                iconTint = Color(0xFFE53935),
                title = "Log Out",
                onClick = onLogout
            )
        }
    }
}

@Composable
private fun ProfileMenuRow(
    iconRes: Int,
    iconBg: Color,
    iconTint: Color,
    title: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = title,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF1B4D3E),
            modifier = Modifier.weight(1f)
        )
        Icon(
            painter = painterResource(id = R.drawable.ic_chevron_right),
            contentDescription = null,
            tint = Color(0xFF666666),
            modifier = Modifier.size(16.dp)
        )
    }
}
