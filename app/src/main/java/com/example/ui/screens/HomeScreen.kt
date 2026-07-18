package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.window.Dialog
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.Product
import com.example.ui.WbViewModel
import com.example.ui.components.GlassCard
import com.example.ui.components.HoloBadge
import com.example.ui.components.NeonButton
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: WbViewModel,
    onNavigateToCatalog: () -> Unit,
    onNavigateToAi: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    var showVoiceSearchDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WbCosmicBlack)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 90.dp) // Avoid overlap with bottom nav
    ) {
        // --- TOP HEADER ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(WbDarkPurple, Color.Transparent)
                    )
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, top = 24.dp, end = 20.dp, bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
            // WB 3D Logo
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "WILDBERRIES",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    letterSpacing = 1.sp,
                    modifier = Modifier.drawBehind {
                        val h = this.size.height
                        val w = this.size.width
                        // Subtle future underline glow
                        drawLine(
                            brush = Brush.horizontalGradient(listOf(WbNeonPurple, WbNeonBlue)),
                            start = androidx.compose.ui.geometry.Offset(0f, h + 6f),
                            end = androidx.compose.ui.geometry.Offset(w, h + 6f),
                            strokeWidth = 3f
                        )
                    }
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "35",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = WbNeonBlue,
                    modifier = Modifier
                        .background(WbNeonBlue.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }

            // User Info & Bonus points
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Bonus Badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(WbLightGlass)
                        .border(1.dp, WbGoldAccent.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "☤", color = WbGoldAccent, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${state.bonusBalance}",
                            color = WbGoldAccent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Avatar
                Image(
                    painter = painterResource(id = R.drawable.img_ar_avatar),
                    contentDescription = "Профиль",
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .border(1.dp, WbNeonBlue, CircleShape),
                    contentScale = ContentScale.Crop
                )
            }
        }
    }

        // --- SEARCH PANEL ---
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Column {
                Text(
                    text = "ЧТО ИЩЕТЕ СЕГОДНЯ?",
                    fontSize = 10.sp,
                    color = WbNeonBlue,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = { viewModel.setSearchQuery(it) },
                    placeholder = { Text("Поиск одежды, гаджетов, самоваров...", color = Color.White.copy(alpha = 0.4f), fontSize = 13.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_search_input"),
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Поиск", tint = Color.White.copy(alpha = 0.6f)) },
                    trailingIcon = {
                        Row(modifier = Modifier.padding(end = 8.dp)) {
                            IconButton(
                                onClick = { showVoiceSearchDialog = true },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Default.Mic, contentDescription = "Голосовой поиск", tint = WbNeonPurple)
                            }
                            IconButton(
                                onClick = onNavigateToAi,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = "AI-поиск", tint = WbNeonBlue)
                            }
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedContainerColor = Color.Black.copy(alpha = 0.4f),
                        unfocusedContainerColor = Color.Black.copy(alpha = 0.4f),
                        focusedBorderColor = WbNeonPurple,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.1f)
                    ),
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true
                )
            }
        }

        // --- HERO BANNER ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .height(180.dp)
                .clip(RoundedCornerShape(24.dp))
                .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(24.dp))
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_banner),
                contentDescription = "Wildberries Будущего Banner",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            // Gradient Overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f))
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
            ) {
                HoloBadge(text = "WILDBERRIES БУДУЩЕГО")
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Миллионы товаров. Один цифровой мир.",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(WbNeonPurple)
                            .clickable { onNavigateToCatalog() }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("Начать покупки", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(WbLightGlass)
                            .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                            .clickable { onNavigateToAi() }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("Спросить WB AI", color = WbNeonBlue, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // --- QUICK CATEGORIES ---
        Text(
            text = "БЫСТРЫЙ ДОСТУП",
            fontSize = 11.sp,
            color = Color.White.copy(alpha = 0.5f),
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 20.dp, top = 10.dp, bottom = 8.dp),
            letterSpacing = 1.sp
        )

        val categoriesList = listOf("Все", "Женщинам", "Мужчинам", "Детям", "Красота", "Дом", "Электроника", "Спорт", "Технологии", "Премиум")
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(categoriesList.size) { index ->
                val category = categoriesList[index]
                val isActive = state.activeCategory == category
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isActive) WbNeonPurple else WbLightGlass)
                        .border(
                            width = 1.dp,
                            color = if (isActive) WbNeonPurple else Color.White.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable { viewModel.setCategory(category) }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = category,
                        color = if (isActive) Color.White else Color.White.copy(alpha = 0.8f),
                        fontSize = 13.sp,
                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }

        // --- PRODUCT GRID: PERSONAL WORLD ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, top = 24.dp, bottom = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "ВАШ ПЕРСОНАЛЬНЫЙ МИР",
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                letterSpacing = 0.5.sp
            )
            Text(
                text = "Всего: ${state.searchResults.size}",
                fontSize = 11.sp,
                color = WbNeonBlue,
                fontWeight = FontWeight.Bold
            )
        }

        // Displaying search results as nice horizontal-scrolling / grid items
        if (state.searchResults.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(40.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Товары будущего не найдены. Попробуй изменить категорию.",
                    color = Color.White.copy(alpha = 0.5f),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        } else {
            // Build simple grid cells
            val items = state.searchResults
            val chunked = items.chunked(2)
            chunked.forEach { rowItems ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowItems.forEach { product ->
                        ProductItemCard(
                            product = product,
                            viewModel = viewModel,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowItems.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    // --- VOICE SEARCH DIALOG ---
    if (showVoiceSearchDialog) {
        Dialog(onDismissRequest = { showVoiceSearchDialog = false }) {
            Box(
                modifier = Modifier
                    .width(300.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(WbDarkPurple)
                    .border(1.dp, WbNeonPurple.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    HoloBadge(text = "ГОЛОСОВОЙ ИИ", color = WbNeonBlue)
                    Spacer(modifier = Modifier.height(20.dp))
                    // Pulsing voice indicator
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .background(WbNeonPurple.copy(alpha = 0.2f), CircleShape)
                            .border(1.dp, WbNeonPurple, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Mic,
                            contentDescription = "Mic",
                            tint = Color.White,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = "Слушаю вас...",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Скажите: «Найди умный самовар»",
                        color = Color.White.copy(alpha = 0.5f),
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = {
                            viewModel.setSearchQuery("Самовар")
                            showVoiceSearchDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = WbNeonBlue),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Симулировать ввод", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun ProductItemCard(
    product: Product,
    viewModel: WbViewModel,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.05f)
        ),
        shape = RoundedCornerShape(24.dp),
        modifier = modifier
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.16f),
                        Color.White.copy(alpha = 0.03f)
                    )
                ),
                shape = RoundedCornerShape(24.dp)
            )
            .clickable { viewModel.selectProduct(product) }
    ) {
        Column(
            modifier = Modifier.padding(10.dp)
        ) {
            // Dynamic futuristic vector thumbnail or visual pattern in place of real photos
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                when (product.id % 3) {
                                    0 -> WbNeonPurple.copy(alpha = 0.3f)
                                    1 -> WbNeonBlue.copy(alpha = 0.3f)
                                    else -> WbHoloMagenta.copy(alpha = 0.3f)
                                },
                                WbCosmicBlack
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Drawing dynamic abstract shape corresponding to the product
                Canvas(modifier = Modifier.size(60.dp)) {
                    val r = this.size.minDimension / 2
                    val cx = this.size.width / 2
                    val cy = this.size.height / 2
                    drawCircle(
                        color = WbNeonBlue.copy(alpha = 0.15f),
                        radius = r * 1.3f,
                        style = Stroke(width = 1.dp.toPx())
                    )
                    drawCircle(
                        color = WbNeonPurple.copy(alpha = 0.3f),
                        radius = r,
                        style = Stroke(width = 2.dp.toPx())
                    )
                    // Draw nice gear or star inside
                    for (i in 0 until 8) {
                        val angle = 2 * Math.PI * i / 8
                        val x = cx + Math.cos(angle).toFloat() * r
                        val y = cy + Math.sin(angle).toFloat() * r
                        drawLine(
                            color = WbNeonBlue,
                            start = androidx.compose.ui.geometry.Offset(cx, cy),
                            end = androidx.compose.ui.geometry.Offset(x, y),
                            strokeWidth = 2f
                        )
                    }
                }

                // Promo Badge
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                        .background(WbHoloMagenta, RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "-${product.discount}%",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Category overlay icon
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                        .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                        .padding(4.dp)
                ) {
                    Icon(
                        imageVector = when (product.category) {
                            "Женщинам", "Мужчинам" -> Icons.Default.Checkroom
                            "Дом" -> Icons.Default.Home
                            "Красота" -> Icons.Default.Face
                            "Технологии", "Электроника" -> Icons.Default.Memory
                            "Спорт" -> Icons.Default.DirectionsBike
                            else -> Icons.Default.RocketLaunch
                        },
                        contentDescription = null,
                        tint = WbNeonBlue,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Text info
            Text(
                text = product.name,
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Rating
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Star, contentDescription = "Star", tint = WbGoldAccent, modifier = Modifier.size(12.dp))
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = "${product.rating}",
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Prices and action
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "${product.price.toInt()} ₽",
                        color = WbNeonBlue,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "${product.originalPrice.toInt()} ₽",
                        color = Color.White.copy(alpha = 0.3f),
                        fontSize = 11.sp,
                        textDecoration = TextDecoration.LineThrough
                    )
                }

                // Add to cart mini action button
                IconButton(
                    onClick = { viewModel.addToCart(product.id) },
                    modifier = Modifier
                        .size(32.dp)
                        .background(WbNeonPurple, CircleShape)
                        .testTag("add_to_cart_btn_${product.id}")
                ) {
                    Icon(
                        Icons.Default.AddShoppingCart,
                        contentDescription = "Добавить",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}
