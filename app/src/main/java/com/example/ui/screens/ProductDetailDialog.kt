package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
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
import org.json.JSONObject

@Composable
fun ProductDetailDialog(
    product: Product,
    viewModel: WbViewModel,
    onClose: () -> Unit
) {
    val state by viewModel.state.collectAsState()

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(WbCosmicBlack.copy(alpha = 0.95f))
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 80.dp)
            ) {
                // Header image or interactive 3D model
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp)
                    ) {
                        InteractiveThreeDViewer(
                            product = product,
                            modifier = Modifier.fillMaxSize()
                        )

                        // Close Button
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(16.dp)
                                .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Закрыть", tint = Color.White)
                        }

                        // Favorite Button
                        val isFav = state.products.find { it.id == product.id }?.isFavorite == true
                        IconButton(
                            onClick = { viewModel.toggleFavorite(product.id) },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(16.dp)
                                .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                                .testTag("favorite_button_${product.id}")
                        ) {
                            Icon(
                                imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Избранное",
                                tint = if (isFav) WbHoloMagenta else Color.White
                            )
                        }
                    }
                }

                // Main Info
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            HoloBadge(text = "СКИДКА ${product.discount}%")
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Star, contentDescription = "Рейтинг", tint = WbGoldAccent, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${product.rating} (${product.reviewsCount} отзывов)",
                                    color = Color.White.copy(alpha = 0.7f),
                                    fontSize = 13.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = product.name,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "${product.price.toInt()} ₽",
                                fontSize = 28.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = WbNeonBlue
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "${product.originalPrice.toInt()} ₽",
                                fontSize = 18.sp,
                                textDecoration = TextDecoration.LineThrough,
                                color = Color.White.copy(alpha = 0.4f)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "⚡ ${product.deliveryInfo}",
                            color = WbGreenEco,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        // AR Fitting Trigger if applicable
                        if (product.category in listOf("Женщинам", "Мужчинам", "Технологии", "Спорт")) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        brush = Brush.linearGradient(
                                            listOf(WbNeonPurple.copy(alpha = 0.3f), WbNeonBlue.copy(alpha = 0.1f))
                                        )
                                    )
                                    .border(1.dp, WbNeonBlue.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                                    .clickable { viewModel.startArFitting(product) }
                                    .padding(16.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column {
                                        Text(
                                            text = "🕶️ Голографическая AR-примерка",
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        )
                                        Text(
                                            text = "Примерь товар прямо сейчас в 3D",
                                            color = Color.White.copy(alpha = 0.6f),
                                            fontSize = 11.sp
                                        )
                                    }
                                    HoloBadge(text = "AR LIVE", color = WbNeonBlue)
                                }
                            }
                            Spacer(modifier = Modifier.height(20.dp))
                        }

                        // Description
                        Text(
                            text = "ОПИСАНИЕ ТОВАРА",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = WbNeonPurple,
                            letterSpacing = 1.sp
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = product.description,
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 14.sp,
                            lineHeight = 22.sp
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        // Specifications / Characteristics
                        Text(
                            text = "ХАРАКТЕРИСТИКИ БУДУЩЕГО",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = WbNeonPurple,
                            letterSpacing = 1.sp
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Parse the JSON specs
                        val specsMap = remember(product.specJson) {
                            try {
                                val json = JSONObject(product.specJson)
                                val keys = json.keys()
                                val map = mutableMapOf<String, String>()
                                while (keys.hasNext()) {
                                    val key = keys.next()
                                    map[key] = json.getString(key)
                                }
                                map
                            } catch (e: Exception) {
                                emptyMap()
                            }
                        }

                        specsMap.forEach { (key, value) ->
                            Column(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(text = key, color = Color.White.copy(alpha = 0.5f), fontSize = 13.sp)
                                    Text(text = value, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                }
                                Divider(color = Color.White.copy(alpha = 0.05f), modifier = Modifier.padding(top = 6.dp))
                            }
                        }
                    }
                }
            }

            // Bottom Sticky Buttons Bar (Купить сейчас / Добавить в корзину)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(WbDarkPurple)
                    .border(1.dp, Color.White.copy(alpha = 0.05f))
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = {
                            viewModel.addToCart(product.id)
                            viewModel.checkoutCart()
                            onClose()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = WbNeonBlue),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("buy_now_button")
                    ) {
                        Text("Купить сейчас", fontWeight = FontWeight.Bold, color = Color.Black)
                    }

                    NeonButton(
                        text = "В корзину",
                        onClick = {
                            viewModel.addToCart(product.id)
                        },
                        color = WbNeonPurple,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("add_to_cart_detail_button")
                    )
                }
            }
        }
    }
}
