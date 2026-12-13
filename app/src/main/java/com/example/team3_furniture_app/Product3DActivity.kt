package com.example.team3_furniture_app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import java.util.Locale

class Product3DActivity : ComponentActivity() {

    companion object {
        const val EXTRA_PRODUCT_ID = "extra_product_id"
        const val EXTRA_COLOR_HEX = "extra_color_hex"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val productId = intent.getIntExtra(EXTRA_PRODUCT_ID, 1)
        val product = AppRepository.getProductById(productId)
        val initialHex = intent.getStringExtra(EXTRA_COLOR_HEX)
            ?: product.colors.firstOrNull()?.hex
            ?: "#8AB2B8"

        setContent {
            MaterialTheme {
                Product3DScreen(
                    product = product,
                    initialColorHex = initialHex,
                    onBack = { finish() },
                    onAddToCart = { colorName ->
                        AppRepository.addToCart(product, colorName, 1)
                        startActivity(Intent(this, CartActivity::class.java))
                    }
                )
            }
        }
    }
}

@Composable
fun Product3DScreen(
    product: Product,
    initialColorHex: String,
    onBack: () -> Unit,
    onAddToCart: (String) -> Unit
) {
    val context = LocalContext.current
    var selectedHex by remember { mutableStateOf(initialColorHex) }
    var selectedColorName by remember {
        mutableStateOf(product.colors.firstOrNull { it.hex == initialColorHex }?.name ?: "Default")
    }
    var useOriginalMaterial by remember { mutableStateOf(true) }
    var autoRotate by remember { mutableStateOf(true) }
    var zoomDistance by remember { mutableFloatStateOf(4.6f) }
    var arCameraEnabled by remember { mutableStateOf(false) }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            arCameraEnabled = true
        } else {
            Toast.makeText(context, "Camera permission is required for AR view", Toast.LENGTH_SHORT).show()
        }
    }

    val tintColor = remember(selectedHex, useOriginalMaterial) {
        if (useOriginalMaterial) null else Color(android.graphics.Color.parseColor(selectedHex))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFEBECE9))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        if (arCameraEnabled) {
            ArCameraPreview(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 135.dp)
            )
        }

        // Key by arCameraEnabled so GLSurfaceView recreates with translucent EGL config when AR is toggled
        key(arCameraEnabled) {
            GlbModelView(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 135.dp),
                assetName = product.glbAsset,
                autoRotate = autoRotate,
                zoomDistance = zoomDistance,
                selectedColor = tintColor,
                transparentBackground = arCameraEnabled
            )
        }

        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                onClick = onBack,
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.94f),
                shadowElevation = 3.dp,
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_back_chevron),
                        contentDescription = "Back",
                        tint = Color(0xFF104035),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White.copy(alpha = 0.94f),
                shadowElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = product.name,
                        color = Color(0xFF104035),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (arCameraEnabled) "AR Camera Live · Drag to place" else "360° OpenGL 3D (.glb)",
                        color = Color(0xFF00A88F),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Surface(
                onClick = {
                    if (arCameraEnabled) {
                        arCameraEnabled = false
                    } else {
                        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
                        if (granted) arCameraEnabled = true
                        else cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                },
                shape = RoundedCornerShape(18.dp),
                color = if (arCameraEnabled) Color(0xFF106F55) else Color.White.copy(alpha = 0.94f),
                shadowElevation = 3.dp
            ) {
                Text(
                    text = if (arCameraEnabled) "Studio" else "AR Cam",
                    color = if (arCameraEnabled) Color.White else Color(0xFF104035),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                )
            }
        }

        // Bottom Controls Card
        Surface(
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            color = Color.White,
            shadowElevation = 10.dp,
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Color:",
                            color = Color(0xFF104035),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        product.colors.forEach { option ->
                            val parsed = Color(android.graphics.Color.parseColor(option.hex))
                            val isSelected = !useOriginalMaterial && option.hex == selectedHex
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(parsed)
                                    .then(
                                        if (isSelected) Modifier.border(2.5.dp, Color(0xFF104035), CircleShape)
                                        else Modifier
                                    )
                                    .clickable {
                                        useOriginalMaterial = false
                                        selectedHex = option.hex
                                        selectedColorName = option.name
                                    }
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = { zoomDistance = (zoomDistance - 0.35f).coerceAtLeast(1.8f) },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Text("+", fontSize = 16.sp, color = Color(0xFF104035))
                        }
                        OutlinedButton(
                            onClick = { zoomDistance = (zoomDistance + 0.35f).coerceAtMost(5.8f) },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Text("-", fontSize = 16.sp, color = Color(0xFF104035))
                        }
                        OutlinedButton(
                            onClick = { autoRotate = !autoRotate },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Text(
                                if (autoRotate) "Pause" else "Spin",
                                fontSize = 12.sp,
                                color = Color(0xFF106F55)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = {
                        Toast.makeText(context, "Added ${product.name} ($selectedColorName)", Toast.LENGTH_SHORT).show()
                        onAddToCart(selectedColorName)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF106F55)),
                    shape = RoundedCornerShape(28.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text(
                        text = String.format(Locale.US, "Add to Cart  |  $%.0f", product.price),
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun ArCameraPreview(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val lifecycleOwner = context as androidx.lifecycle.LifecycleOwner
    AndroidView(
        factory = { ctx ->
            val previewView = PreviewView(ctx)
            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
            cameraProviderFuture.addListener({
                runCatching {
                    val cameraProvider = cameraProviderFuture.get()
                    val preview = Preview.Builder().build().also {
                        it.surfaceProvider = previewView.surfaceProvider
                    }
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview
                    )
                }
            }, ContextCompat.getMainExecutor(ctx))
            previewView
        },
        modifier = modifier
    )
}
