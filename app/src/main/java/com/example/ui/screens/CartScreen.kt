package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import com.example.data.CartItem
import com.example.data.Product
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.WbViewModel
import com.example.ui.components.GlassCard
import com.example.ui.components.HoloBadge
import com.example.ui.components.NeonButton
import com.example.ui.theme.*

@Composable
fun CartScreen(
    viewModel: WbViewModel,
    onNavigateToLogistics: () -> Unit
) {
    val state by viewModel.state.collectAsState()

    // Match cart items with product details
    val cartProducts = remember(state.cartItems, state.products) {
        state.cartItems.mapNotNull { item ->
            val product = state.products.find { it.id == item.productId }
            if (product != null) Pair(item, product) else null
        }
    }

    val totalPrice = remember(cartProducts) {
        cartProducts.sumOf { (item, product) -> product.price * item.quantity }
    }
    val totalOriginalPrice = remember(cartProducts) {
        cartProducts.sumOf { (item, product) -> product.originalPrice * item.quantity }
    }
    val totalDiscount = totalOriginalPrice - totalPrice

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WbCosmicBlack)
            .padding(bottom = 90.dp)
    ) {
        // --- TITLE HEADER ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, top = 20.dp, end = 20.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "КОРЗИНА",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Безопасная оплата в один клик через WB-Pay",
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.5f)
                )
            }
            HoloBadge(text = "WB PAY ACTIVE", color = WbGreenEco)
        }

        if (cartProducts.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.ShoppingCart,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.2f),
                        modifier = Modifier.size(80.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Ваша корзина будущего пуста",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Добавьте товары в каталоге, чтобы заказать их доставку дроном",
                        color = Color.White.copy(alpha = 0.5f),
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 32.dp)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Cart Items List
                items(cartProducts) { (item, product) ->
                    CartItemRow(item = item, product = product, viewModel = viewModel)
                }

                // Delivery Method Section
                item {
                    Spacer(modifier = Modifier.height(10.dp))
                    GlassCard(borderGlowColor = WbGreenEco) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Rocket, contentDescription = null, tint = WbGreenEco, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Зелёная экспресс-доставка",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                }
                                Text(
                                    text = "Доставка бесшумными электро-дронами Wildberries. Нулевой углеродный след.",
                                    color = Color.White.copy(alpha = 0.6f),
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                            Switch(
                                checked = state.selectedDroneDelivery,
                                onCheckedChange = { viewModel.toggleDroneDelivery(it) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = WbGreenEco,
                                    checkedTrackColor = WbGreenEco.copy(alpha = 0.3f)
                                )
                            )
                        }
                    }
                }

                // Pickup Point Info
                item {
                    GlassCard(borderGlowColor = WbNeonBlue) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = WbNeonBlue)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Пункт выдачи Будущего №42",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = "Москва, Пресненская наб., д. 12 (Башня Федерация Orbita-3)",
                                    color = Color.White.copy(alpha = 0.5f),
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }

                // Pricing details
                item {
                    GlassCard {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "ДЕТАЛИ ОПЛАТЫ",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = WbNeonPurple,
                                letterSpacing = 0.5.sp
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = "Стоимость товаров", color = Color.White.copy(alpha = 0.6f), fontSize = 13.sp)
                                Text(text = "${totalOriginalPrice.toInt()} ₽", color = Color.White, fontSize = 13.sp)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = "Инновационная скидка", color = Color.White.copy(alpha = 0.6f), fontSize = 13.sp)
                                Text(text = "-${totalDiscount.toInt()} ₽", color = WbHoloMagenta, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = "Доставка дроном", color = Color.White.copy(alpha = 0.6f), fontSize = 13.sp)
                                Text(
                                    text = if (state.selectedDroneDelivery) "БЕСПЛАТНО" else "150 ₽",
                                    color = WbGreenEco,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Divider(color = Color.White.copy(alpha = 0.05f), modifier = Modifier.padding(vertical = 4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = "ИТОГО К ОПЛАТЕ", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                                Text(
                                    text = "${totalPrice.toInt()} ₽",
                                    color = WbNeonBlue,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }

            // Checkout trigger bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(WbDarkPurple)
                    .border(1.dp, Color.White.copy(alpha = 0.05f))
                    .padding(16.dp)
            ) {
                NeonButton(
                    text = "ПОКУПКА В ОДИН КЛИК",
                    onClick = {
                        viewModel.checkoutCart()
                        onNavigateToLogistics()
                    },
                    color = WbNeonPurple,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("one_click_checkout_button")
                )
            }
        }
    }
}

@Composable
fun CartItemRow(
    item: CartItem,
    product: Product,
    viewModel: WbViewModel
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.16f),
                        Color.White.copy(alpha = 0.03f)
                    )
                ),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Left Abstract Product Shape representing futuristic icon
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(WbLightGlass),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Inventory2,
                    contentDescription = null,
                    tint = WbNeonBlue,
                    modifier = Modifier.size(24.dp)
                )
            }

            // Details
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = product.name,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${product.price.toInt()} ₽",
                        color = WbNeonBlue,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${product.originalPrice.toInt()} ₽",
                        color = Color.White.copy(alpha = 0.3f),
                        fontSize = 11.sp,
                        textDecoration = TextDecoration.LineThrough
                    )
                }
            }

            // Quantity selectors
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                IconButton(
                    onClick = { viewModel.updateCartQuantity(product.id, item.quantity - 1) },
                    modifier = Modifier
                        .size(28.dp)
                        .background(WbLightGlass, CircleShape)
                        .border(1.dp, Color.White.copy(alpha = 0.1f), CircleShape)
                        .testTag("decrease_quantity_btn_${product.id}")
                ) {
                    Icon(Icons.Default.Remove, contentDescription = "Меньше", tint = Color.White, modifier = Modifier.size(12.dp))
                }

                Text(
                    text = "${item.quantity}",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )

                IconButton(
                    onClick = { viewModel.updateCartQuantity(product.id, item.quantity + 1) },
                    modifier = Modifier
                        .size(28.dp)
                        .background(WbNeonPurple, CircleShape)
                        .testTag("increase_quantity_btn_${product.id}")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Больше", tint = Color.White, modifier = Modifier.size(12.dp))
                }
            }
        }
    }
}
