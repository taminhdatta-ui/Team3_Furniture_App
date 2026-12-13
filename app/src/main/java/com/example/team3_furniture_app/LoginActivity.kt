package com.example.team3_furniture_app

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

class LoginActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                LoginScreen(
                    onLoginSuccess = { user ->
                        val target = when (user.role) {
                            UserRole.ADMIN -> AdminDashboardActivity::class.java
                            UserRole.OWNER -> OwnerDashboardActivity::class.java
                            UserRole.WAREHOUSE -> WarehouseActivity::class.java
                            UserRole.DELIVERY -> DeliveryActivity::class.java
                            UserRole.CUSTOMER, UserRole.GUEST -> HomeActivity::class.java
                        }
                        startActivity(Intent(this, target))
                        finish()
                    },
                    onGuestLogin = {
                        AppRepository.loginAsGuest()
                        startActivity(Intent(this, HomeActivity::class.java))
                        finish()
                    },
                    onGoRegister = {
                        startActivity(Intent(this, RegisterActivity::class.java))
                    }
                )
            }
        }
    }
}

@Composable
fun LoginScreen(
    onLoginSuccess: (AppUser) -> Unit,
    onGuestLogin: () -> Unit,
    onGoRegister: () -> Unit
) {
    val context = LocalContext.current
    var email by remember { mutableStateOf("kaphylily369@gmail.com") }
    var password by remember { mutableStateOf("123456") }
    val green = Color(0xFF146C53)

    // Animated furniture slideshow background with Ken Burns zoom/pan
    val bgImages = remember {
        listOf(
            R.drawable.background,
            R.drawable.modern_sofa,
            R.drawable.lounge_chair,
            R.drawable.nordic_table
        )
    }
    var bgIndex by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(3600L)
            bgIndex = (bgIndex + 1) % bgImages.size
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "kenBurns")
    val kenBurnsScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.14f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )
    val kenBurnsOffsetX by infiniteTransition.animateFloat(
        initialValue = -18f,
        targetValue = 18f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "offsetX"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // Animated furniture background
        Crossfade(
            targetState = bgImages[bgIndex],
            animationSpec = tween(durationMillis = 1000),
            label = "bgCrossfade"
        ) { imgRes ->
            Image(
                painter = painterResource(id = imgRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = kenBurnsScale
                        scaleY = kenBurnsScale
                        translationX = kenBurnsOffsetX
                    }
            )
        }

        // Soft emerald-dark gradient scrim for crisp legibility
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xAA0C2E24),
                            Color(0x99113B2F),
                            Color(0xCC0A221B)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Welcome Back",
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Sign in to Nordic Furniture Store",
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.White.copy(alpha = 0.94f),
                shadowElevation = 8.dp
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .clip(RoundedCornerShape(26.dp))
                            .background(
                                Brush.horizontalGradient(listOf(Color(0xFF1F7A65), Color(0xFF34D399)))
                            )
                            .clickable {
                                val existing = AppRepository.users.firstOrNull { it.email.equals(email.trim(), ignoreCase = true) }
                                if (existing != null && existing.isLocked) {
                                    Toast.makeText(context, "This account has been locked by Admin!", Toast.LENGTH_SHORT).show()
                                } else {
                                    val user = AppRepository.login(email, password)
                                    if (user != null) {
                                        onLoginSuccess(user)
                                    } else {
                                        Toast.makeText(context, "Invalid email or password!", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Sign In", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = onGuestLogin,
                        shape = RoundedCornerShape(26.dp),
                        modifier = Modifier.fillMaxWidth().height(46.dp)
                    ) {
                        Text("Continue as Guest", color = green, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }

                    HorizontalDivider(color = Color(0xFFEEEEEE))
                    Text(
                        text = "Quick Demo Roles:",
                        color = Color(0xFF777777),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                    ) {
                        val demos = listOf(
                            Triple("Customer", "kaphylily369@gmail.com", "123456"),
                            Triple("Store Owner", "owner@nordic.com", "123456"),
                            Triple("Admin", "admin@nordic.com", "admin123"),
                            Triple("Warehouse", "warehouse@nordic.com", "123456"),
                            Triple("Courier", "shipper@nordic.com", "123456")
                        )
                        demos.forEach { (label, e, p) ->
                            OutlinedButton(
                                onClick = { email = e; password = p },
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(label, color = green, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Text("Don't have an account? ", color = Color.White.copy(alpha = 0.88f), fontSize = 14.sp)
                Text(
                    text = "Sign Up",
                    color = Color(0xFF4ADE80),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onGoRegister() }
                )
            }
        }
    }
}
