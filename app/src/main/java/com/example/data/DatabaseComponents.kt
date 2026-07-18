package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

// --- ENTITIES ---

@Entity(tableName = "products")
data class Product(
    @PrimaryKey val id: Int,
    val name: String,
    val category: String,
    val price: Double,
    val originalPrice: Double,
    val discount: Int,
    val rating: Float,
    val reviewsCount: Int,
    val deliveryInfo: String,
    val description: String,
    val specJson: String,
    val isFavorite: Boolean = false,
    val imageResName: String = ""
)

@Entity(tableName = "cart_items")
data class CartItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val productId: Int,
    val quantity: Int
)

@Entity(tableName = "order_items")
data class OrderItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val productId: Int,
    val quantity: Int,
    val orderDate: Long,
    val status: String, // "Заказ принят", "Собирается роботом", "Передан курьеру-дрону", "Прибыл в пункт выдачи"
    val progress: Float // 0.0 to 1.0
)

// --- DAO ---

@Dao
interface ProductDao {
    @Query("SELECT * FROM products ORDER BY id ASC")
    fun getAllProducts(): Flow<List<Product>>

    @Query("SELECT * FROM products WHERE id = :id")
    fun getProductById(id: Int): Flow<Product?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProducts(products: List<Product>)

    @Update
    suspend fun updateProduct(product: Product)

    @Query("SELECT * FROM cart_items")
    fun getCartItems(): Flow<List<CartItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCartItem(cartItem: CartItem)

    @Update
    suspend fun updateCartItem(cartItem: CartItem)

    @Delete
    suspend fun deleteCartItem(cartItem: CartItem)

    @Query("DELETE FROM cart_items")
    suspend fun clearCart()

    @Query("SELECT * FROM order_items ORDER BY orderDate DESC")
    fun getOrderItems(): Flow<List<OrderItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(orderItem: OrderItem)

    @Update
    suspend fun updateOrder(orderItem: OrderItem)

    @Query("DELETE FROM order_items")
    suspend fun clearOrders()
}

// --- DATABASE ---

@Database(entities = [Product::class, CartItem::class, OrderItem::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "wildberries_future_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

// --- REPOSITORY ---

class ProductRepository(private val productDao: ProductDao) {
    val allProducts: Flow<List<Product>> = productDao.getAllProducts()
    val cartItems: Flow<List<CartItem>> = productDao.getCartItems()
    val orderItems: Flow<List<OrderItem>> = productDao.getOrderItems()

    fun getProductById(id: Int): Flow<Product?> = productDao.getProductById(id)

    suspend fun updateProduct(product: Product) = productDao.updateProduct(product)

    suspend fun toggleFavorite(productId: Int) {
        val products = allProducts.first()
        val product = products.find { it.id == productId }
        if (product != null) {
            productDao.updateProduct(product.copy(isFavorite = !product.isFavorite))
        }
    }

    suspend fun addToCart(productId: Int, quantity: Int = 1) {
        val currentCart = cartItems.first()
        val existing = currentCart.find { it.productId == productId }
        if (existing != null) {
            productDao.updateCartItem(existing.copy(quantity = existing.quantity + quantity))
        } else {
            productDao.insertCartItem(CartItem(productId = productId, quantity = quantity))
        }
    }

    suspend fun updateCartQuantity(productId: Int, quantity: Int) {
        val currentCart = cartItems.first()
        val existing = currentCart.find { it.productId == productId }
        if (existing != null) {
            if (quantity <= 0) {
                productDao.deleteCartItem(existing)
            } else {
                productDao.updateCartItem(existing.copy(quantity = quantity))
            }
        }
    }

    suspend fun removeFromCart(productId: Int) {
        val currentCart = cartItems.first()
        val existing = currentCart.find { it.productId == productId }
        if (existing != null) {
            productDao.deleteCartItem(existing)
        }
    }

    suspend fun checkout(selectedItems: List<CartItem>) {
        val time = System.currentTimeMillis()
        selectedItems.forEach { item ->
            productDao.insertOrder(
                OrderItem(
                    productId = item.productId,
                    quantity = item.quantity,
                    orderDate = time,
                    status = "Заказ принят",
                    progress = 0.1f
                )
            )
        }
        productDao.clearCart()
    }

    suspend fun clearOrders() = productDao.clearOrders()

    suspend fun updateOrderStatus(orderId: Int, status: String, progress: Float) {
        // Need to find and update order status
        val orders = orderItems.first()
        val order = orders.find { it.id == orderId }
        if (order != null) {
            productDao.updateOrder(order.copy(status = status, progress = progress))
        }
    }

    suspend fun prepopulateIfEmpty() {
        val existing = allProducts.first()
        if (existing.isEmpty()) {
            val defaultProducts = listOf(
                Product(
                    id = 1,
                    name = "Космо-Худи СИБИРЬ-9",
                    category = "Женщинам",
                    price = 8900.0,
                    originalPrice = 14500.0,
                    discount = 38,
                    rating = 4.9f,
                    reviewsCount = 238,
                    deliveryInfo = "Доставка дроном завтра в 10:00",
                    description = "Утеплённое оверсайз-худи премиум-класса, созданное для суровых сибирских зим и космических путешествий. Оснащено интегрированными графеновыми нагревательными элементами с интеллектуальной регулировкой температуры через мобильное приложение. На груди расположена светящаяся неоновая вышивка с гербом Сибирского Космофлота. Ткань на основе нановолокон обладает водоотталкивающим эффектом и полностью ветронепроницаема.",
                    specJson = "{\"Материал\":\"Графеновое нановолокно 85%, органический хлопок 15%\",\"Климат-контроль\":\"Автоматический, от -40°C до +15°C\",\"Питание\":\"Встроенный гибкий аккумулятор, до 12 часов тепла\",\"Стирка\":\"Разрешена машинная био-очистка\"}",
                    imageResName = "hoodie"
                ),
                Product(
                    id = 2,
                    name = "Нейро-Кроссовки WB-Pulse",
                    category = "Мужчинам",
                    price = 12400.0,
                    originalPrice = 19900.0,
                    discount = 37,
                    rating = 4.8f,
                    reviewsCount = 512,
                    deliveryInfo = "Доставка дроном сегодня за 2 часа",
                    description = "Умная обувь нового поколения со встроенными нейро-сенсорами движения. Кроссовки автоматически подстраивают жесткость подошвы под ваш тип ходьбы или бега, снижая нагрузку на суставы. Функция автошнуровки активируется при обувании. Подошва содержит светящиеся гелиевые трубки, пульсирующие в такт вашему пульсу. Доступно 16 миллионов оттенков подсветки в приложении.",
                    specJson = "{\"Автошнуровка\":\"Да, сенсорная система WB-Fit\",\"Подсветка\":\"LED Holographic Sync, 16.7 млн цветов\",\"Датчики\":\"Шагомер, пульсометр, анализатор пронации стопы\",\"Вес\":\"240 грамм\"}",
                    imageResName = "sneakers"
                ),
                Product(
                    id = 3,
                    name = "Умная Куртка МСК-2035",
                    category = "Технологии",
                    price = 24900.0,
                    originalPrice = 35000.0,
                    discount = 28,
                    rating = 5.0f,
                    reviewsCount = 89,
                    deliveryInfo = "Доставка дроном завтра в 12:00",
                    description = "Технологичный дождевик-парка с гибким OLED-экраном на левом рукаве. Экран синхронизируется с вашим смартфоном и отображает карту московского транспорта будущего, входящие уведомления и статус ваших заказов Wildberries. Ткань мембранного типа «Тайга-Шелл» защищает от любых погодных аномалий. В капюшон встроены костные наушники с шумоподавлением.",
                    specJson = "{\"Дисплей\":\"Flexible OLED 4.2 дюйма\",\"Защита от влаги\":\"IPX8 (выдерживает штормовой ливень)\",\"Аудио\":\"Костная проводимость звука, Bluetooth 5.4\",\"Материал мембраны\":\"Тайга-Шелл 2035\"}",
                    imageResName = "jacket"
                ),
                Product(
                    id = 4,
                    name = "Голографический Проектор МИР",
                    category = "Дом",
                    price = 15300.0,
                    originalPrice = 22000.0,
                    discount = 30,
                    rating = 4.7f,
                    reviewsCount = 145,
                    deliveryInfo = "Доставка дроном сегодня за 3 часа",
                    description = "Портативный проектор квантовых голограмм отечественной разработки. Способен проецировать высокодетализированные 3D-объекты прямо в воздух без использования экранов. Идеально подходит для создания интерактивных футуристических обоев, просмотра космических фильмов или проведения рабочих совещаний с голографическим присутствием коллег.",
                    specJson = "{\"Разрешение голограммы\":\"8K Ultra-Holo\",\"Яркость\":\"4500 люмен\",\"Интеграция с умным домом\":\"Алиса, Салют, WB AI\",\"Размер проекции\":\"До 5 метров по диагонали\"}",
                    imageResName = "projector"
                ),
                Product(
                    id = 5,
                    name = "Био-Крем Заря-Космос",
                    category = "Красота",
                    price = 3200.0,
                    originalPrice = 5800.0,
                    discount = 44,
                    rating = 4.9f,
                    reviewsCount = 310,
                    deliveryInfo = "Доставка завтра в ПВЗ",
                    description = "Революционный омолаживающий крем, разработанный совместно с Институтом Космической Медицины РФ. Содержит био-экстракты сибирских трав-эндемиков, выращенных на орбитальной станции Салют-21. Защищает кожу от вредного электромагнитного излучения гаджетов, радиации, синего света экранов и экстремального холода. Восстанавливает клетки на молекулярном уровне.",
                    specJson = "{\"Объем\":\"50 мл\",\"Состав\":\"Клетки сибирского кедра, липосомы, экстракт радиолы розовой\",\"Тип кожи\":\"Для всех типов, гипоаллергенный\",\"Производство\":\"Космодром Восточный БиоЛаб\"}",
                    imageResName = "cream"
                ),
                Product(
                    id = 6,
                    name = "Дрон-пылесос Спутник-Лада",
                    category = "Дом",
                    price = 18900.0,
                    originalPrice = 28000.0,
                    discount = 32,
                    rating = 4.6f,
                    reviewsCount = 422,
                    deliveryInfo = "Доставка дроном завтра в 09:00",
                    description = "Уникальный парящий робот-пылесос с антигравитационной подушкой. Способен проводить как стандартную уборку пола, так и летать вдоль стен и потолка, очищая люстры, верхние полки шкафов и гардины от пыли. Работает бесшумно. Оснащен лидаром сверхточного сканирования пространства и голосовым управлением от WB AI.",
                    specJson = "{\"Высота полета\":\"До 3.5 метров\",\"Мощность всасывания\":\"7500 Па\",\"Навигация\":\"3D-Лидар + AI камера\",\"Автономность\":\"До 90 минут полета\"}",
                    imageResName = "drone"
                ),
                Product(
                    id = 7,
                    name = "Нейро-Шлем Тайга-VR",
                    category = "Электроника",
                    price = 45000.0,
                    originalPrice = 65000.0,
                    discount = 30,
                    rating = 5.0f,
                    reviewsCount = 45,
                    deliveryInfo = "Доставка дроном завтра в 11:00",
                    description = "Премиальный шлем виртуальной реальности, выполненный в потрясающем корпусе из титана и сибирского мореного кедра. Поддерживает прямое нейро-моделирование ощущений (вибрация, тепловой отклик на висках). Разрешение экранов 16K на каждый глаз гарантирует полную неотличимость виртуального мира от реального.",
                    specJson = "{\"Разрешение\":\"16K Micro-OLED\",\"Угол обзора\":\"140 градусов\",\"Интерфейс\":\"Прямой нейро-коннект WB-Mind 1.0\",\"Материалы\":\"Титан ВТ20, Мореный кедр\"}",
                    imageResName = "vr"
                ),
                Product(
                    id = 8,
                    name = "Умный Самовар Термо-Нео",
                    category = "Премиум",
                    price = 35000.0,
                    originalPrice = 50000.0,
                    discount = 30,
                    rating = 4.9f,
                    reviewsCount = 74,
                    deliveryInfo = "Доставка дроном сегодня за 1 час",
                    description = "Коллаборация вековых традиций Тулы и квантовых технологий Сколково. Самовар будущего нагревает воду за 15 секунд с помощью микроволнового лазера. Корпус покрыт графеновым напылением, сохраняющим воду горячей до 48 часов без дополнительного подогрева. Оборудован сенсорным экраном с рецептами чайных церемоний со всей Евразии и встроенной неоновой колонкой.",
                    specJson = "{\"Объем\":\"4 литра\",\"Скорость нагрева\":\"15 секунд до 100°C\",\"Управление\":\"Голосовое, сенсорный OLED дисплей\",\"Музыка\":\"Встроенный сабвуфер 25 Вт\"}",
                    imageResName = "samovar"
                ),
                Product(
                    id = 9,
                    name = "Детский Кибер-Конструктор Чебурашка-AI",
                    category = "Детям",
                    price = 5400.0,
                    originalPrice = 8500.0,
                    discount = 36,
                    rating = 4.8f,
                    reviewsCount = 119,
                    deliveryInfo = "Доставка завтра в ПВЗ",
                    description = "Роботизированный конструктор для юных инженеров будущего. Позволяет собрать собственного интерактивного Чебурашку с искусственным интеллектом. Готовый робот умеет ходить, распознавать лицо ребенка, общаться на русском языке, помогать с уроками математики и программирования, а также рассказывать сказки, генерируемые на лету через нейросеть.",
                    specJson = "{\"Количество деталей\":\"150 сенсорных модулей\",\"ИИ Модуль\":\"Голосовой процессор WB-SmartKids\",\"Аккумулятор\":\"До 8 часов активной игры\",\"Язык программирования\":\"Scratch-3D, Python-WB\"}",
                    imageResName = "toy"
                ),
                Product(
                    id = 10,
                    name = "Эко-Самокат Волга-Лайт",
                    category = "Спорт",
                    price = 29900.0,
                    originalPrice = 45000.0,
                    discount = 33,
                    rating = 4.7f,
                    reviewsCount = 186,
                    deliveryInfo = "Доставка дроном завтра в 15:00",
                    description = "Легкий складной электросамокат для городских джунглей будущего. Рама изготовлена из авиационного углепластика. Вместо колес используется инновационная магнитная левитационная подвеска WB-Glide, обеспечивающая идеально гладкую езду без вибраций даже на брусчатке. Запас хода составляет 200 километров благодаря твердотельным литий-металлическом батареям.",
                    specJson = "{\"Максимальная скорость\":\"25 км/ч (программное ограничение)\",\"Запас хода\":\"До 200 км\",\"Тип подвески\":\"Магнитная левитация\",\"Вес\":\"9.8 кг\"}",
                    imageResName = "scooter"
                )
            )
            productDao.insertProducts(defaultProducts)
        }
    }
}
