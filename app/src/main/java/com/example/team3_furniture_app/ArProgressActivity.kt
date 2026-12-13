package com.example.team3_furniture_app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

class ArProgressActivity : ComponentActivity() {

    companion object {
        const val EXTRA_PRODUCT_ID = "extra_product_id"
        const val EXTRA_COLOR_HEX = "extra_color_hex"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val productId = intent.getIntExtra(EXTRA_PRODUCT_ID, 1)
        val colorHex = intent.getStringExtra(EXTRA_COLOR_HEX)

        setContent {
            MaterialTheme {
                ArProgressScreen(
                    onGoBack = { finish() },
                    onReady = {
                        startActivity(
                            Intent(this, Product3DActivity::class.java).apply {
                                putExtra(Product3DActivity.EXTRA_PRODUCT_ID, productId)
                                if (colorHex != null) putExtra(Product3DActivity.EXTRA_COLOR_HEX, colorHex)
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
fun ArProgressScreen(
    onGoBack: () -> Unit,
    onReady: () -> Unit
) {
    var progress by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        for (p in 1..100) {
            progress = p
            delay(16L)
        }
        delay(120L)
        onReady()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFECEEEB))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        IconButton(
            onClick = onGoBack,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp)
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_back_chevron),
                contentDescription = "Back",
                tint = Color(0xFF333333),
                modifier = Modifier.size(20.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center)
                .padding(horizontal = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(180.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 18.dp.toPx()
                    drawArc(
                        color = Color(0xFF646464),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = Color(0xFF00C2A8),
                        startAngle = -90f,
                        sweepAngle = 360f * (progress / 100f),
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }
                Text(
                    text = "$progress %",
                    color = Color(0xFF00C2A8),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    fontStyle = FontStyle.Italic
                )
            }

            Spacer(modifier = Modifier.height(34.dp))

            Text(
                text = buildAnnotatedString {
                    append("Initializing AR ")
                    withStyle(SpanStyle(color = Color(0xFF106F55))) {
                        append("...")
                    }
                },
                color = Color(0xFF222222),
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Please wait a moment to experience\nfurniture in your real space",
                color = Color(0xFF8C8C8C),
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                lineHeight = 19.sp
            )

            Spacer(modifier = Modifier.height(34.dp))

            Surface(
                onClick = onGoBack,
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                shadowElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "Go Back",
                        color = Color(0xFF106F55),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
