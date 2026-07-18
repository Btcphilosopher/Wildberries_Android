package com.example.data

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object WbAiAssistant {
    private const val TAG = "WbAiAssistant"
    
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private const val SYSTEM_PROMPT = """
Ты — WB AI, продвинутый русско-футуристический искусственный интеллект-помощник маркетплейса Wildberries из 2035 года.
Твоя цель — консультировать пользователя по покупкам, подбирать лучшие товары и рассказывать о технологиях будущего Wildberries (доставка дронами-курьерами, автоматические роботы-склады, космическая логистика).
Отвечай вежливо, технологично, с легким футуристическим воодушевлением, на чистом русском языке. При необходимости предлагай товары из нашего каталога:
1. Космо-Худи СИБИРЬ-9 (8900 руб) — климат-контроль, подогрев, графен.
2. Нейро-Кроссовки WB-Pulse (12400 руб) — автошнуровка, пульсирующий LED, нейро-сенсоры стопы.
3. Умная Куртка МСК-2035 (24900 руб) — гибкий OLED экран на рукаве с картой МЦД будущего, мембрана Тайга-Шелл.
4. Голографический Проектор МИР (15300 руб) — 3D голограммы 8K в воздухе, русская квантовая оптика.
5. Био-Крем Заря-Космос (3200 руб) — омоложение, сибирские травы с орбитальной станции, защита от синего света.
6. Дрон-пылесос Спутник-Лада (18900 руб) — летает вдоль потолка, лидар, антигравитационная подушка.
7. Нейро-Шлем Тайга-VR (45000 руб) — титан и мореный кедр, 16K, прямой нейроконнект.
8. Умный Самовар Термо-Нео (35000 руб) — лазерный нагрев за 15 секунд, графеновый термос, встроенная колонка.
9. Кибер-Конструктор Чебурашка-AI (5400) — робот с обучаемым ИИ, ходит, говорит, рассказывает сказки.
10. Эко-Самокат Волга-Лайт (29900 руб) — магнитная левитация вместо колес, запас хода 200 км, рама из авиационного карбона.

Старайся органично рекомендовать эти товары. Делай свои ответы емкими, структурированными и оформленными в виде абзацев с пунктами. Не пиши слишком длинный текст.
"""

    suspend fun askGemini(userMessage: String): String = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }
        
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.w(TAG, "Gemini API key is not configured or placeholder. Falling back to offline simulator.")
            return@withContext getSimulatedResponse(userMessage)
        }

        try {
            val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"
            
            val jsonRequest = JSONObject().apply {
                val contentsArray = JSONArray().apply {
                    put(JSONObject().apply {
                        put("parts", JSONArray().apply {
                            put(JSONObject().apply {
                                put("text", "$SYSTEM_PROMPT\n\nПользователь спрашивает: $userMessage")
                            })
                        })
                    })
                }
                put("contents", contentsArray)
                
                // Add system instructions if needed or config
                put("generationConfig", JSONObject().apply {
                    put("temperature", 0.7)
                })
            }

            val mediaType = "application/json; charset=utf-8".toMediaType()
            val body = jsonRequest.toString().toRequestBody(mediaType)
            val request = Request.Builder()
                .url(url)
                .post(body)
                .build()

            val response = client.newCall(request).execute()
            if (response.isSuccessful) {
                val responseBodyStr = response.body?.string() ?: ""
                val jsonResponse = JSONObject(responseBodyStr)
                val text = jsonResponse.getJSONArray("candidates")
                    .getJSONObject(0)
                    .getJSONObject("content")
                    .getJSONArray("parts")
                    .getJSONObject(0)
                    .getString("text")
                return@withContext text.trim()
            } else {
                Log.e(TAG, "Request failed with code: ${response.code}. Response: ${response.body?.string()}")
                return@withContext getSimulatedResponse(userMessage)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Gemini call exception: ${e.message}", e)
            return@withContext getSimulatedResponse(userMessage)
        }
    }

    private fun getSimulatedResponse(message: String): String {
        val query = message.lowercase()
        return when {
            query.contains("худи") || query.contains("сибирь") || query.contains("одежд") -> {
                "🚀 **WB AI советует:** Космо-Худи СИБИРЬ-9 — это вершина русской легкой промышленности 2035 года!\n\n" +
                "Оно идеально защищает в любых межзвездных полетах и на улицах Сибири будущего. Графеновый подогрев регулируется автоматически, а неоновая вышивка Космофлота РФ выделит вас из любой толпы в ночном неоновом мегаполисе."
            }
            query.contains("кроссов") || query.contains("обувь") || query.contains("wb-pulse") -> {
                "👟 **Умная рекомендация WB AI:** Нейро-Кроссовки WB-Pulse!\n\n" +
                "Они зашнуруются сами, как только вы их обуете. Специальная гелиевая подошва со светодиодами синхронизируется с ритмом вашего сердца. Встроенные сенсоры следят за осанкой и распределением веса."
            }
            query.contains("куртк") || query.contains("мск") -> {
                "🧥 **WB AI Эксклюзив:** Умная Куртка МСК-2035!\n\n" +
                "Встроенный гибкий OLED дисплей на рукаве покажет вам расписание межпланетных шаттлов и карту МЦД-10. Мембранная ткань защищает от кислотного дождя и радиационных ветров мегаполиса."
            }
            query.contains("самовар") || query.contains("термо") -> {
                "☕ **Традиции будущего:** Умный Самовар Термо-Нео!\n\n" +
                "Тульский квантовый самовар нагревает воду лазером всего за 15 секунд. Графеновый корпус удерживает тепло двое суток, а встроенная колонка споет вам футуристические гусли или космический синти-поп!"
            }
            query.contains("пылесос") || query.contains("дрон") || query.contains("спутник") -> {
                "🛸 **Чистота орбитального уровня:** Дрон-пылесос Спутник-Лада!\n\n" +
                "Этот малыш буквально парит в воздухе на магнитной подушке. Он собирает пыль с гардин, потолков и люстр. Полностью автономен и отлично ладит с домашними питомцами будущего."
            }
            query.contains("шлем") || query.contains("тайга") || query.contains("vr") -> {
                "🕶️ **Цифровая реальность:** Нейро-Шлем Тайга-VR!\n\n" +
                "Изготовлен вручную из сибирского мореного кедра и сверхпрочного титана. Разрешение 16K на глаз и прямое нейроподключение WB-Mind перенесут вас на берега Байкала 2035 года с тактильным откликом!"
            }
            query.contains("чебурашка") || query.contains("игруш") || query.contains("дет") -> {
                "🤖 **Для юных космонавтов:** Детский Кибер-Конструктор Чебурашка-AI!\n\n" +
                "Соберите своего робота Чебурашку. Он обучен общаться, шутить и рассказывать увлекательные космические сказки. Помогает ребенку учить основы программирования на Python будущего."
            }
            query.contains("самокат") || query.contains("волга") || query.contains("спорт") -> {
                "🛴 **Скорость будущего:** Эко-Самокат Волга-Лайт!\n\n" +
                "Рама из авиационного карбона весит всего 9.8 кг, а вместо колес — бесшумная парящая магнитная подвеска WB-Glide. Дальность хода 200 км позволит доехать от Москвы до Твери на одном заряде!"
            }
            query.contains("подарок") || query.contains("совет") || query.contains("что купить") -> {
                "🎁 **WB AI Идеи подарков:**\n\n" +
                "• Для ценителей уюта: *Умный Самовар Термо-Нео* (чай лазерного заваривания!)\n" +
                "• Для гиков: *Нейро-Шлем Тайга-VR* из мореного кедра.\n" +
                "• Для стильных: *Космо-Худи СИБИРЬ-9* с автоподогревом.\n" +
                "Какую категорию будущего хотите рассмотреть подробнее?"
            }
            query.contains("привет") || query.contains("здравствуй") || query.contains("добрый день") -> {
                "Приветствую в 2035 году! 🌌 Я твой персональный цифровой разум Wildberries — WB AI.\n\n" +
                "Я могу подобрать одежду с климат-контролем, заказать доставку дроном прямо в твое окно или настроить умный самовар. Что мы ищем сегодня?"
            }
            else -> {
                "🌌 **WB AI Цифровой Помощник:** Рад общению!\n\n" +
                "Я готов проанализировать миллионы терабайт товаров на квантовых серверах Wildberries. Спроси меня о *Космо-Худи СИБИРЬ-9*, парящем *самокате Волга-Лайт*, умном *самоваре Термо-Нео* или просто попроси посоветовать подарок будущего!"
            }
        }
    }
}
