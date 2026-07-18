package com.example.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.Product
import com.example.ui.WbViewModel
import com.example.ui.components.GlassCard
import com.example.ui.components.HoloBadge
import com.example.ui.theme.*

@Composable
fun ProfileScreen(
    viewModel: WbViewModel
) {
    val state by viewModel.state.collectAsState()
    val favorites = state.products.filter { it.isFavorite }

    var arFittingGlobalEnabled by remember { mutableStateOf(true) }
    var ecoDeliveryDefault by remember { mutableStateOf(state.selectedDroneDelivery) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WbCosmicBlack)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 90.dp)
    ) {
        // --- PROFIL HEADER CARD ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        listOf(WbDarkPurple, Color.Transparent)
                    )
                )
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(modifier = Modifier.height(20.dp))
                // Avatar
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(110.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_ar_avatar),
                        contentDescription = "Avatar",
                        modifier = Modifier
                            .size(100.dp)
                            .clip(CircleShape)
                            .border(2.dp, WbNeonBlue, CircleShape),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 6.dp)
                            .background(WbNeonPurple, CircleShape)
                            .border(1.dp, Color.White, CircleShape)
                            .padding(6.dp)
                    ) {
                        Icon(Icons.Default.Verified, contentDescription = "Verified", tint = Color.White, modifier = Modifier.size(14.dp))
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Алексей Спутник-1",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.5.sp
                )

                Text(
                    text = "ID: 2035-777-KSM",
                    color = Color.White.copy(alpha = 0.4f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                HoloBadge(text = "WB FUTURE CLUB PLATINUM", color = WbNeonPurple)
            }
        }

        // --- STATS BOARD ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatsBox(
                label = "Баланс коинов",
                value = "☤ ${state.bonusBalance}",
                color = WbGoldAccent,
                modifier = Modifier.weight(1f)
            )
            StatsBox(
                label = "Клубная Скидка",
                value = "15% Premium",
                color = WbNeonBlue,
                modifier = Modifier.weight(1f)
            )
        }

        // --- PREMIUM BANNER ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(
                    brush = Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.06f),
                            Color.White.copy(alpha = 0.01f)
                        )
                    )
                )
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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = WbGoldAccent, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ПОДПИСКА WILDBERRIES PREMIUM", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    Text("Активна до 12.08.2036 • Все дроны летят бесплатно!", color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
                }
                HoloBadge(text = "АКТИВНО", color = WbGreenEco)
            }
        }

        // --- DYNAMIC AI CONFIGURATIONS ---
        Text(
            text = "ЦИФРОВЫЕ НАСТРОЙКИ",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = WbNeonPurple,
            modifier = Modifier.padding(start = 20.dp, top = 10.dp, bottom = 10.dp),
            letterSpacing = 0.5.sp
        )

        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Config 1
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null, tint = WbNeonBlue, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Интегрировать AR-примерку", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("Запуск камеры при просмотре одежды", color = Color.White.copy(alpha = 0.5f), fontSize = 11.sp)
                        }
                    }
                    Switch(
                        checked = arFittingGlobalEnabled,
                        onCheckedChange = { arFittingGlobalEnabled = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = WbNeonBlue)
                    )
                }

                Divider(color = Color.White.copy(alpha = 0.05f))

                // Config 2
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Eco, contentDescription = null, tint = WbGreenEco, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Авто-выбор Эко-Дронов", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("Экологическая чистая доставка по умолчанию", color = Color.White.copy(alpha = 0.5f), fontSize = 11.sp)
                        }
                    }
                    Switch(
                        checked = ecoDeliveryDefault,
                        onCheckedChange = {
                            ecoDeliveryDefault = it
                            viewModel.toggleDroneDelivery(it)
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = WbGreenEco)
                    )
                }
            }
        }

        // --- FAVORITES SECTIONS ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, top = 24.dp, end = 20.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "МОЙ СПИСОК ЖЕЛАНИЙ (ИЗБРАННОЕ)",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                letterSpacing = 0.5.sp
            )
            HoloBadge(text = "${favorites.size} ТОВАРОВ", color = WbHoloMagenta)
        }

        if (favorites.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Добавьте товары в избранное, нажав на ❤️ в карточке товара",
                    color = Color.White.copy(alpha = 0.4f),
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 32.dp),
                    textAlign = TextAlign.Center
                )
            }
        } else {
            // Horizontal scrolling favorites
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                favorites.forEach { product ->
                    ProductItemCard(
                        product = product,
                        viewModel = viewModel,
                        modifier = Modifier.width(170.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun StatsBox(
    label: String,
    value: String,
    color: Color,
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
            .padding(14.dp)
    ) {
        Column {
            Text(text = label, color = Color.White.copy(alpha = 0.5f), fontSize = 11.sp, fontWeight = FontWeight.Medium)
            Text(text = value, color = color, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
        }
    }
}
