package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.Product
import com.example.ui.WbViewModel
import com.example.ui.components.HoloBadge
import com.example.ui.components.InteractiveThreeDViewer
import com.example.ui.components.NeonButton
import com.example.ui.theme.*
import kotlin.math.roundToInt

@Composable
fun ArFittingDialog(
    product: Product,
    viewModel: WbViewModel,
    onClose: () -> Unit
) {
    var offsetX by remember { mutableStateOf(0f) }
    var offsetY by remember { mutableStateOf(100f) }
    var scale by remember { mutableStateOf(1.0f) }
    var rotation by remember { mutableStateOf(0f) }

    val infiniteTransition = rememberInfiniteTransition(label = "arPulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            // Live-Avatar Background (Simulating front camera view with futuristic avatar overlay)
            Image(
                painter = painterResource(id = R.drawable.img_ar_avatar),
                contentDescription = "AR User Mesh",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            // Scanning Grid/Hologram Overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        // Drawing scanning grid line
                        val yPos = (System.currentTimeMillis() % 4000) / 4000f * size.height
                        drawLine(
                            brush = Brush.horizontalGradient(
                                colors = listOf(Color.Transparent, WbNeonBlue, Color.Transparent)
                            ),
                            start = androidx.compose.ui.geometry.Offset(0f, yPos),
                            end = androidx.compose.ui.geometry.Offset(size.width, yPos),
                            strokeWidth = 3f
                        )
                    }
            )

            // Holographic instruction top badge
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 40.dp, start = 20.dp, end = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                HoloBadge(text = "AR-ПРИМЕРКА АКТИВНА", color = WbNeonBlue)
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .background(Color.Black.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Двумя пальцами: масштабируй. Одним пальцем: двигай товар.",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Interactive Holographic Product Mesh overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, zoom, rotate ->
                            scale *= zoom
                            rotation += rotate
                            offsetX += pan.x
                            offsetY += pan.y
                        }
                    }
            ) {
                // Interactive product 3D projection or vector representer
                Box(
                    modifier = Modifier
                        .size(300.dp)
                        .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
                        .graphicsLayer(
                            scaleX = scale,
                            scaleY = scale,
                            rotationZ = rotation
                        )
                        .border(1.dp, WbNeonBlue.copy(alpha = pulseAlpha), RoundedCornerShape(16.dp))
                        .background(WbNeonPurple.copy(alpha = 0.15f), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    InteractiveThreeDViewer(
                        product = product,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // Close button
            IconButton(
                onClick = onClose,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(16.dp)
                    .background(Color.Black.copy(alpha = 0.6f), CircleShape)
            ) {
                Icon(Icons.Default.Close, contentDescription = "Закрыть", tint = Color.White)
            }

            // AR Controls at the bottom
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(
                        brush = Brush.verticalGradient(
                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.9f))
                        )
                    )
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = product.name,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Идеальная посадка: 98.4% (рекомендация WB AI)",
                    color = WbGreenEco,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            offsetX = 0f
                            offsetY = 100f
                            scale = 1.0f
                            rotation = 0f
                        },
                        modifier = Modifier
                            .background(Color.White.copy(alpha = 0.1f), CircleShape)
                            .size(50.dp)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Сброс", tint = Color.White)
                    }

                    Button(
                        onClick = {
                            viewModel.addToCart(product.id)
                            onClose()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = WbNeonPurple),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .height(50.dp)
                            .width(180.dp)
                    ) {
                        Text("Добавить в корзину", fontWeight = FontWeight.Bold)
                    }

                    IconButton(
                        onClick = { /* Simulated snap */ },
                        modifier = Modifier
                            .background(Color.White.copy(alpha = 0.1f), CircleShape)
                            .size(50.dp)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = "Поделиться", tint = Color.White)
                    }
                }
            }
        }
    }
}
