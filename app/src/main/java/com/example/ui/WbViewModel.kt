package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    object Loading : UiState<Nothing>
    data class Success<out T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class ChatMessage(
    val id: String,
    val sender: String, // "user" or "ai"
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class AppState(
    val products: List<Product> = emptyList(),
    val cartItems: List<CartItem> = emptyList(),
    val orderItems: List<OrderItem> = emptyList(),
    val searchResults: List<Product> = emptyList(),
    val chatMessages: List<ChatMessage> = listOf(
        ChatMessage(
            id = "welcome",
            sender = "ai",
            text = "Приветствую в 2035 году! 🌌 Я твой персональный цифровой разум Wildberries — WB AI. Я могу подобрать высокотехнологичную одежду, настроить квантовый самовар или рассчитать доставку межпланетным дроном. Что мы ищем сегодня?"
        )
    ),
    val activeCategory: String = "Все",
    val searchQuery: String = "",
    val isSearching: Boolean = false,
    val isAiResponding: Boolean = false,
    val selectedProduct: Product? = null,
    val bonusBalance: Int = 7500,
    val isArFittingEnabled: Boolean = false,
    val arFittedProduct: Product? = null,
    val selectedDroneDelivery: Boolean = true // Eco green delivery
)

class WbViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val repository = ProductRepository(database.productDao())

    private val _state = MutableStateFlow(AppState())
    val state: StateFlow<AppState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            // First prepopulate
            repository.prepopulateIfEmpty()
            
            // Observe items from database
            combine(
                repository.allProducts,
                repository.cartItems,
                repository.orderItems
            ) { products, cart, orders ->
                Triple(products, cart, orders)
            }.collect { (products, cart, orders) ->
                _state.update { current ->
                    current.copy(
                        products = products,
                        cartItems = cart,
                        orderItems = orders,
                        searchResults = if (current.searchQuery.isEmpty()) {
                            if (current.activeCategory == "Все") products
                            else products.filter { it.category == current.activeCategory }
                        } else {
                            filterProducts(products, current.searchQuery, current.activeCategory)
                        }
                    )
                }
            }
        }

        // Start active orders simulator
        startOrderSimulator()
    }

    private fun filterProducts(products: List<Product>, query: String, category: String): List<Product> {
        val filteredByCategory = if (category == "Все") products else products.filter { it.category == category }
        if (query.isEmpty()) return filteredByCategory
        return filteredByCategory.filter { 
            it.name.lowercase().contains(query.lowercase()) || 
            it.description.lowercase().contains(query.lowercase()) 
        }
    }

    fun setCategory(category: String) {
        _state.update { current ->
            val updatedCategory = if (current.activeCategory == category) "Все" else category
            current.copy(
                activeCategory = updatedCategory,
                searchResults = filterProducts(current.products, current.searchQuery, updatedCategory)
            )
        }
    }

    fun setSearchQuery(query: String) {
        _state.update { current ->
            current.copy(
                searchQuery = query,
                isSearching = query.isNotEmpty(),
                searchResults = filterProducts(current.products, query, current.activeCategory)
            )
        }
    }

    fun toggleFavorite(productId: Int) {
        viewModelScope.launch {
            repository.toggleFavorite(productId)
        }
    }

    fun addToCart(productId: Int) {
        viewModelScope.launch {
            repository.addToCart(productId)
        }
    }

    fun updateCartQuantity(productId: Int, quantity: Int) {
        viewModelScope.launch {
            repository.updateCartQuantity(productId, quantity)
        }
    }

    fun selectProduct(product: Product?) {
        _state.update { it.copy(selectedProduct = product) }
    }

    fun toggleDroneDelivery(enabled: Boolean) {
        _state.update { it.copy(selectedDroneDelivery = enabled) }
    }

    fun checkoutCart() {
        viewModelScope.launch {
            val cart = _state.value.cartItems
            if (cart.isNotEmpty()) {
                repository.checkout(cart)
                // Deduct or award bonuses
                _state.update { it.copy(bonusBalance = it.bonusBalance + 250) }
            }
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearOrders()
        }
    }

    fun startArFitting(product: Product) {
        _state.update { it.copy(isArFittingEnabled = true, arFittedProduct = product) }
    }

    fun stopArFitting() {
        _state.update { it.copy(isArFittingEnabled = false, arFittedProduct = null) }
    }

    // AI Chat Bot
    fun sendChatMessage(text: String) {
        if (text.trim().isEmpty()) return
        
        val userMsg = ChatMessage(
            id = System.currentTimeMillis().toString() + "_user",
            sender = "user",
            text = text
        )
        
        _state.update { current ->
            current.copy(
                chatMessages = current.chatMessages + userMsg,
                isAiResponding = true
            )
        }

        viewModelScope.launch {
            val answer = WbAiAssistant.askGemini(text)
            
            val aiMsg = ChatMessage(
                id = System.currentTimeMillis().toString() + "_ai",
                sender = "ai",
                text = answer
            )
            
            _state.update { current ->
                current.copy(
                    chatMessages = current.chatMessages + aiMsg,
                    isAiResponding = false
                )
            }
        }
    }

    private fun startOrderSimulator() {
        viewModelScope.launch {
            while (true) {
                delay(5000) // tick every 5 seconds
                val orders = _state.value.orderItems
                val activeOrders = orders.filter { it.progress < 1.0f }
                
                for (order in activeOrders) {
                    val nextProgress = order.progress + 0.15f
                    val (newStatus, finalProgress) = when {
                        nextProgress >= 1.0f -> Pair("Прибыл в пункт выдачи", 1.0f)
                        nextProgress >= 0.7f -> Pair("Передан курьеру-дрону", nextProgress)
                        nextProgress >= 0.4f -> Pair("Собирается роботом", nextProgress)
                        else -> Pair("Заказ принят", nextProgress)
                    }
                    repository.updateOrderStatus(order.id, newStatus, finalProgress)
                }
            }
        }
    }
}
