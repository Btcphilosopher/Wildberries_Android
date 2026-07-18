package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.WbViewModel
import com.example.ui.components.HoloBadge
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.*

class MainActivity : ComponentActivity() {
    private val viewModel: WbViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainLayout(viewModel)
            }
        }
    }
}

@Composable
fun MainLayout(viewModel: WbViewModel) {
    val state by viewModel.state.collectAsState()
    var selectedTab by remember { mutableStateOf(0) }
    var showAiAssistantDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WbCosmicBlack)
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            bottomBar = {
                // Futuristic Glass Bottom Navigation
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.verticalGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.9f))
                            )
                        )
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(100.dp))
                            .background(
                                brush = Brush.verticalGradient(
                                    listOf(
                                        Color.White.copy(alpha = 0.08f),
                                        Color.White.copy(alpha = 0.02f)
                                    )
                                )
                            )
                            .border(
                                width = 1.dp,
                                brush = Brush.verticalGradient(
                                    listOf(
                                        Color.White.copy(alpha = 0.18f),
                                        Color.White.copy(alpha = 0.03f)
                                    )
                                ),
                                shape = RoundedCornerShape(100.dp)
                            )
                            .padding(vertical = 12.dp, horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BottomNavItem(
                            icon = if (selectedTab == 0) Icons.Default.Home else Icons.Outlined.Home,
                            label = "Главная",
                            isSelected = selectedTab == 0,
                            onClick = { selectedTab = 0; showAiAssistantDialog = false },
                            testTag = "tab_home"
                        )
                        BottomNavItem(
                            icon = if (selectedTab == 1) Icons.Default.GridView else Icons.Outlined.GridView,
                            label = "Каталог",
                            isSelected = selectedTab == 1,
                            onClick = { selectedTab = 1; showAiAssistantDialog = false },
                            testTag = "tab_catalog"
                        )
                        BottomNavItem(
                            icon = if (selectedTab == 2) Icons.Default.ShoppingCart else Icons.Outlined.ShoppingCart,
                            label = "Корзина",
                            isSelected = selectedTab == 2,
                            onClick = { selectedTab = 2; showAiAssistantDialog = false },
                            badgeCount = if (state.cartItems.isNotEmpty()) state.cartItems.sumOf { it.quantity } else 0,
                            testTag = "tab_cart"
                        )
                        BottomNavItem(
                            icon = if (selectedTab == 3) Icons.Default.RocketLaunch else Icons.Outlined.RocketLaunch,
                            label = "Заказы",
                            isSelected = selectedTab == 3,
                            onClick = { selectedTab = 3; showAiAssistantDialog = false },
                            badgeCount = state.orderItems.filter { it.progress < 1.0f }.size,
                            testTag = "tab_logistics"
                        )
                        BottomNavItem(
                            icon = if (selectedTab == 4) Icons.Default.Person else Icons.Outlined.Person,
                            label = "Профиль",
                            isSelected = selectedTab == 4,
                            onClick = { selectedTab = 4; showAiAssistantDialog = false },
                            testTag = "tab_profile"
                        )
                    }
                }
            },
            floatingActionButton = {
                // Floating AI Assistant Button
                IconButton(
                    onClick = { showAiAssistantDialog = !showAiAssistantDialog },
                    modifier = Modifier
                        .padding(bottom = 74.dp, end = 4.dp)
                        .size(54.dp)
                        .background(
                            brush = Brush.linearGradient(listOf(WbNeonPurple, WbNeonBlue)),
                            shape = CircleShape
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.5f), CircleShape)
                        .drawBehind {
                            drawCircle(
                                brush = Brush.radialGradient(listOf(WbNeonBlue.copy(alpha = 0.4f), Color.Transparent)),
                                radius = size.minDimension * 0.8f
                            )
                        }
                        .testTag("floating_ai_assistant_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "WB AI Помощник",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = innerPadding.calculateTopPadding()) // Support edge-to-edge
            ) {
                // Navigating screens inside AnimatedVisibility
                AnimatedVisibility(
                    visible = selectedTab == 0 && !showAiAssistantDialog,
                    enter = fadeIn(tween(300)) + slideInVertically(tween(300)),
                    exit = fadeOut(tween(300))
                ) {
                    HomeScreen(
                        viewModel = viewModel,
                        onNavigateToCatalog = { selectedTab = 1 },
                        onNavigateToAi = { showAiAssistantDialog = true }
                    )
                }

                AnimatedVisibility(
                    visible = selectedTab == 1 && !showAiAssistantDialog,
                    enter = fadeIn(tween(300)) + slideInVertically(tween(300)),
                    exit = fadeOut(tween(300))
                ) {
                    CatalogScreen(viewModel = viewModel)
                }

                AnimatedVisibility(
                    visible = selectedTab == 2 && !showAiAssistantDialog,
                    enter = fadeIn(tween(300)) + slideInVertically(tween(300)),
                    exit = fadeOut(tween(300))
                ) {
                    CartScreen(
                        viewModel = viewModel,
                        onNavigateToLogistics = { selectedTab = 3 }
                    )
                }

                AnimatedVisibility(
                    visible = selectedTab == 3 && !showAiAssistantDialog,
                    enter = fadeIn(tween(300)) + slideInVertically(tween(300)),
                    exit = fadeOut(tween(300))
                ) {
                    LogisticsScreen(viewModel = viewModel)
                }

                AnimatedVisibility(
                    visible = selectedTab == 4 && !showAiAssistantDialog,
                    enter = fadeIn(tween(300)) + slideInVertically(tween(300)),
                    exit = fadeOut(tween(300))
                ) {
                    ProfileScreen(viewModel = viewModel)
                }

                // AI Assistant Full Overlay Dialog-like screen
                AnimatedVisibility(
                    visible = showAiAssistantDialog,
                    enter = slideInVertically(initialOffsetY = { it }, animationSpec = tween(400)) + fadeIn(),
                    exit = slideOutVertically(targetOffsetY = { it }, animationSpec = tween(400)) + fadeOut()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(WbCosmicBlack)
                    ) {
                        AiScreen(viewModel = viewModel)

                        // Close dialog floating header button
                        IconButton(
                            onClick = { showAiAssistantDialog = false },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 16.dp, end = 16.dp)
                                .background(Color.White.copy(alpha = 0.1f), CircleShape)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Закрыть AI", tint = Color.White)
                        }
                    }
                }
            }
        }

        // --- PRODUCT DETAIL SHEET DIALOG ---
        state.selectedProduct?.let { product ->
            ProductDetailDialog(
                product = product,
                viewModel = viewModel,
                onClose = { viewModel.selectProduct(null) }
            )
        }

        // --- AR FITTING DIALOG ---
        if (state.isArFittingEnabled) {
            state.arFittedProduct?.let { product ->
                ArFittingDialog(
                    product = product,
                    viewModel = viewModel,
                    onClose = { viewModel.stopArFitting() }
                )
            }
        }
    }
}

@Composable
fun BottomNavItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    badgeCount: Int = 0,
    testTag: String = ""
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .testTag(testTag)
            .clickable { onClick() }
            .padding(horizontal = 8.dp)
            .width(60.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isSelected) WbNeonBlue else Color.White.copy(alpha = 0.6f),
                modifier = Modifier.size(24.dp)
            )

            // Dynamic badge
            if (badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .offset(x = 10.dp, y = (-10).dp)
                        .background(WbHoloMagenta, CircleShape)
                        .border(1.dp, Color.White, CircleShape)
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = badgeCount.toString(),
                        color = Color.White,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) WbNeonBlue else Color.White.copy(alpha = 0.5f)
        )
    }
}
