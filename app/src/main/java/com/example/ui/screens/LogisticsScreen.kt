package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.OrderItem
import com.example.ui.WbViewModel
import com.example.ui.components.GlassCard
import com.example.ui.components.HoloBadge
import com.example.ui.components.LogisticsHoloMap
import com.example.ui.components.NeonButton
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun LogisticsScreen(
    viewModel: WbViewModel
) {
    val state by viewModel.state.collectAsState()
    val activeOrders = state.orderItems.filter { it.progress < 1.0f }
    val historicalOrders = state.orderItems.filter { it.progress >= 1.0f }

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
                    text = "ЛОГИСТИКА БУДУЩЕГО",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Синхронное отслеживание космического флота дронов",
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.5f)
                )
            }
            HoloBadge(text = "DRONE-SHIELD ON", color = WbNeonBlue)
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Live Holographic Tracking Map (Visible if there's an active order, or showing default route)
            item {
                val progress = activeOrders.firstOrNull()?.progress ?: 1.0f
                val statusText = activeOrders.firstOrNull()?.status ?: "Полеты дронов стабильны"
                LogisticsHoloMap(progress = progress, statusText = statusText)
            }

            // Tech Hub stats
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    WarehouseStatCard(title = "Склады", value = "100% Автоном", icon = Icons.Default.PrecisionManufacturing, modifier = Modifier.weight(1f))
                    WarehouseStatCard(title = "Сортировщики", value = "940 Роботов", icon = Icons.Default.SmartToy, modifier = Modifier.weight(1f))
                    WarehouseStatCard(title = "Дроны-курьеры", value = "12 В небе", icon = Icons.Default.RocketLaunch, modifier = Modifier.weight(1f))
                }
            }

            // Active Orders Tracker
            item {
                Text(
                    text = "АКТИВНЫЕ ДОСТАВКИ ДРОНАМИ",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = WbNeonPurple,
                    letterSpacing = 0.5.sp
                )
            }

            if (activeOrders.isEmpty()) {
                item {
                    GlassCard {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.TaskAlt, contentDescription = null, tint = WbNeonBlue.copy(alpha = 0.3f), modifier = Modifier.size(36.dp))
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Все дроны на базе",
                                    color = Color.White.copy(alpha = 0.8f),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "Оформи заказ в корзине, чтобы запустить новый дрон-доставщик!",
                                    color = Color.White.copy(alpha = 0.5f),
                                    fontSize = 11.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }
                    }
                }
            } else {
                items(activeOrders) { order ->
                    val product = state.products.find { it.id == order.productId }
                    if (product != null) {
                        ActiveOrderCard(order = order, product = product)
                    }
                }
            }

            // History Header
            if (historicalOrders.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "ИСТОРИЯ ОРБИТАЛЬНЫХ ДОСТАВОК",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White.copy(alpha = 0.6f),
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = "Очистить",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = WbHoloMagenta,
                            modifier = Modifier
                                .clickable { viewModel.clearHistory() }
                                .testTag("clear_history_button")
                        )
                    }
                }

                items(historicalOrders) { order ->
                    val product = state.products.find { it.id == order.productId }
                    if (product != null) {
                        HistoricalOrderRow(order = order, product = product)
                    }
                }
            }
        }
    }
}

@Composable
fun WarehouseStatCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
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
            .padding(10.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Icon(icon, contentDescription = null, tint = WbNeonBlue, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = title, color = Color.White.copy(alpha = 0.5f), fontSize = 10.sp, fontWeight = FontWeight.Medium)
            Text(text = value, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 2.dp))
        }
    }
}

@Composable
fun ActiveOrderCard(
    order: OrderItem,
    product: com.example.data.Product
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.18f),
                        WbNeonPurple.copy(alpha = 0.25f),
                        Color.White.copy(alpha = 0.03f)
                    )
                ),
                shape = RoundedCornerShape(20.dp)
            )
            .padding(16.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = "ЗАКАЗ №2035-${order.id}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(text = product.name, color = WbNeonBlue, fontSize = 12.sp, maxLines = 1)
                }
                HoloBadge(text = order.status, color = when(order.status) {
                    "Заказ принят" -> WbNeonBlue
                    "Собирается роботом" -> WbNeonPurple
                    else -> WbGreenEco
                })
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Dynamic progression indicator line
            LinearProgressIndicator(
                progress = order.progress,
                color = WbNeonPurple,
                trackColor = Color.White.copy(alpha = 0.05f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Дрон доставит: ПВЗ №42",
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.5f)
                )
                Text(
                    text = "Высота: 25м | Ср. скор: 120 км/ч",
                    fontSize = 10.sp,
                    color = WbNeonBlue,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun HistoricalOrderRow(
    order: OrderItem,
    product: com.example.data.Product
) {
    val dateString = remember(order.orderDate) {
        val sdf = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
        sdf.format(Date(order.orderDate))
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.03f))
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.12f),
                        Color.White.copy(alpha = 0.02f)
                    )
                ),
                shape = RoundedCornerShape(14.dp)
            )
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = product.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1)
                Text(text = "Доставлено дроном • $dateString", color = Color.White.copy(alpha = 0.4f), fontSize = 10.sp)
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${(product.price * order.quantity).toInt()} ₽",
                    color = WbNeonBlue,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(Icons.Default.CheckCircle, contentDescription = "Выполнено", tint = WbGreenEco, modifier = Modifier.size(16.dp))
            }
        }
    }
}
