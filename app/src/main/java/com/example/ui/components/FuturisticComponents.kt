package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Product
import com.example.ui.theme.*
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    borderGlowColor: Color = WbNeonPurple.copy(alpha = 0.5f),
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.07f),
                        Color.White.copy(alpha = 0.02f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.2f),
                        borderGlowColor.copy(alpha = 0.1f),
                        Color.White.copy(alpha = 0.02f)
                    )
                ),
                shape = RoundedCornerShape(24.dp)
            )
            .padding(16.dp),
        content = content
    )
}

@Composable
fun NeonButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = WbNeonPurple,
    enabled: Boolean = true
) {
    val infiniteTransition = rememberInfiniteTransition(label = "buttonGlow")
    val glowIntensity by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowIntensity"
    )

    Button(
        onClick = onClick,
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = color,
            contentColor = Color.White,
            disabledContainerColor = Color.Gray.copy(alpha = 0.3f),
            disabledContentColor = Color.White.copy(alpha = 0.5f)
        ),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .shadow(
                elevation = if (enabled) (8.dp * glowIntensity) else 0.dp,
                shape = RoundedCornerShape(16.dp),
                ambientColor = color,
                spotColor = color
            )
            .border(
                width = 1.dp,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.4f),
                        color.copy(alpha = 0.2f)
                    )
                ),
                shape = RoundedCornerShape(16.dp)
            ),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp)
    ) {
        Text(
            text = text,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            letterSpacing = 1.sp
        )
    }
}

@Composable
fun HoloBadge(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = WbHoloMagenta
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.2f))
            .border(1.dp, color.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            color = color,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp
        )
    }
}

@Composable
fun InteractiveThreeDViewer(
    product: Product,
    modifier: Modifier = Modifier
) {
    var rotationAngleX by remember { mutableStateOf(0f) }
    var rotationAngleY by remember { mutableStateOf(0f) }

    val infiniteTransition = rememberInfiniteTransition(label = "autoRotation")
    val autoAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "autoAngle"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(280.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(WbDarkPurple.copy(alpha = 0.6f))
            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(24.dp))
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    rotationAngleX += dragAmount.x * 0.5f
                    rotationAngleY += dragAmount.y * 0.5f
                }
            },
        contentAlignment = Alignment.Center
    ) {
        val angleX = rotationAngleX + autoAngle
        val angleY = rotationAngleY

        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val centerX = width / 2
            val centerY = height / 2
            val radius = size.minDimension / 4

            // Draw radial tech grid
            drawCircle(
                color = WbNeonBlue.copy(alpha = 0.1f),
                radius = radius * 1.5f,
                style = Stroke(width = 1.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f))
            )

            drawCircle(
                color = WbNeonPurple.copy(alpha = 0.05f),
                radius = radius * 2f,
                style = Stroke(width = 1.dp.toPx())
            )

            // Dynamic holographic visual representation based on product ID
            when (product.id) {
                1, 3 -> { // Hoodie / Jacket (Symmetrical 3D Hexagon grid representation)
                    drawWireframeHexagon(centerX, centerY, radius, angleX, angleY)
                }
                2, 10 -> { // Sneakers / Scooter (Futuristic Geometric Pod representation)
                    drawWireframePod(centerX, centerY, radius, angleX, angleY)
                }
                4, 7 -> { // Projector / VR Helmet (Spherical Cyber Sphere)
                    drawWireframeSphere(centerX, centerY, radius, angleX, angleY)
                }
                8 -> { // Samovar (Classic futuristic cylinder-samovar cone wireframe)
                    drawWireframeSamovar(centerX, centerY, radius, angleX, angleY)
                }
                else -> { // Default smart geometric wireframe box
                    drawWireframeCube(centerX, centerY, radius, angleX, angleY)
                }
            }
        }

        // Prompt overlay
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(12.dp)
                .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(
                text = "⚡ Проведи для вращения 3D-модели",
                color = WbNeonBlue,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }

        // Holographic status indicator
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .background(WbNeonBlue, RoundedCornerShape(3.dp))
                        .drawBehind {
                            drawCircle(WbNeonBlue.copy(alpha = 0.4f), radius = 10f)
                        }
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "3D HOLO PROJ-ON",
                    color = WbNeonBlue.copy(alpha = 0.8f),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}

// 3D Canvas Wireframe helper functions using basic projection math
private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawWireframeCube(
    cx: Float, cy: Float, r: Float, ax: Float, ay: Float
) {
    val points = listOf(
        Triple(-1f, -1f, -1f), Triple(1f, -1f, -1f), Triple(1f, 1f, -1f), Triple(-1f, 1f, -1f),
        Triple(-1f, -1f, 1f), Triple(1f, -1f, 1f), Triple(1f, 1f, 1f), Triple(-1f, 1f, 1f)
    )

    val edges = listOf(
        Pair(0, 1), Pair(1, 2), Pair(2, 3), Pair(3, 0),
        Pair(4, 5), Pair(5, 6), Pair(6, 7), Pair(7, 4),
        Pair(0, 4), Pair(1, 5), Pair(2, 6), Pair(3, 7)
    )

    val projected = projectPoints(points, r, ax, ay, cx, cy)

    edges.forEach { (start, end) ->
        val p1 = projected[start]
        val p2 = projected[end]
        drawLine(
            brush = Brush.linearGradient(listOf(WbNeonBlue, WbNeonPurple)),
            start = p1,
            end = p2,
            strokeWidth = 2f
        )
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawWireframeSphere(
    cx: Float, cy: Float, r: Float, ax: Float, ay: Float
) {
    val rings = 6
    val segments = 12
    val points = mutableListOf<Triple<Float, Float, Float>>()
    val edges = mutableListOf<Pair<Int, Int>>()

    for (ring in 0..rings) {
        val lat = Math.PI * ring / rings - Math.PI / 2
        val cosLat = cos(lat).toFloat()
        val sinLat = sin(lat).toFloat()
        for (seg in 0 until segments) {
            val lon = 2 * Math.PI * seg / segments
            val cosLon = cos(lon).toFloat()
            val sinLon = sin(lon).toFloat()
            points.add(Triple(cosLat * cosLon, sinLat, cosLat * sinLon))
            
            // Connect to next segment in the ring
            val nextSeg = (seg + 1) % segments
            edges.add(Pair(ring * segments + seg, ring * segments + nextSeg))

            // Connect to previous ring
            if (ring > 0) {
                edges.add(Pair(ring * segments + seg, (ring - 1) * segments + seg))
            }
        }
    }

    val projected = projectPoints(points, r, ax, ay, cx, cy)
    edges.forEach { (start, end) ->
        if (start < projected.size && end < projected.size) {
            drawLine(
                color = WbNeonBlue.copy(alpha = 0.5f),
                start = projected[start],
                end = projected[end],
                strokeWidth = 1.5f
            )
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawWireframeHexagon(
    cx: Float, cy: Float, r: Float, ax: Float, ay: Float
) {
    val points = mutableListOf<Triple<Float, Float, Float>>()
    val edges = mutableListOf<Pair<Int, Int>>()

    // Generate two hexagon rings representing high tech hoodie/clothing structure
    for (layer in listOf(-1.2f, 0f, 1.2f)) {
        val baseIndex = points.size
        for (i in 0 until 6) {
            val angle = 2 * Math.PI * i / 6
            val cosA = cos(angle).toFloat()
            val sinA = sin(angle).toFloat()
            points.add(Triple(cosA * 1.1f, layer, sinA * 1.1f))
            
            edges.add(Pair(baseIndex + i, baseIndex + (i + 1) % 6))
        }
    }

    // Connect layer lines
    for (i in 0 until 6) {
        edges.add(Pair(i, i + 6))
        edges.add(Pair(i + 6, i + 12))
    }

    val projected = projectPoints(points, r, ax, ay, cx, cy)
    edges.forEach { (start, end) ->
        drawLine(
            brush = Brush.linearGradient(listOf(WbNeonPurple, WbHoloMagenta)),
            start = projected[start],
            end = projected[end],
            strokeWidth = 2f
        )
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawWireframePod(
    cx: Float, cy: Float, r: Float, ax: Float, ay: Float
) {
    // Elegant streamlined pod representing smart shoe / scooter
    val points = listOf(
        Triple(-1.5f, -0.3f, 0f), Triple(1.5f, -0.1f, 0f), // sole tip and heel
        Triple(-1f, 0.4f, 0.5f), Triple(-1f, 0.4f, -0.5f),
        Triple(0.5f, 0.6f, 0.4f), Triple(0.5f, 0.6f, -0.4f),
        Triple(1.2f, 0.1f, 0.2f), Triple(1.2f, 0.1f, -0.2f)
    )

    val edges = listOf(
        Pair(0, 2), Pair(0, 3), Pair(2, 4), Pair(3, 5),
        Pair(4, 6), Pair(5, 7), Pair(6, 1), Pair(7, 1),
        Pair(2, 3), Pair(4, 5), Pair(6, 7), Pair(0, 1)
    )

    val projected = projectPoints(points, r, ax, ay, cx, cy)
    edges.forEach { (start, end) ->
        drawLine(
            color = WbNeonBlue,
            start = projected[start],
            end = projected[end],
            strokeWidth = 2.5f
        )
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawWireframeSamovar(
    cx: Float, cy: Float, r: Float, ax: Float, ay: Float
) {
    // Futuristic samovar wireframe
    val points = mutableListOf<Triple<Float, Float, Float>>()
    val edges = mutableListOf<Pair<Int, Int>>()

    // Generate concentric rings stacked vertically
    val ringsConfig = listOf(
        Pair(-1.2f, 0.5f), // bottom base
        Pair(-0.8f, 0.4f), // bottom bottleneck
        Pair(-0.4f, 0.9f), // body wide 1
        Pair(0.2f, 0.9f),  // body wide 2
        Pair(0.6f, 0.7f),  // shoulder
        Pair(1.0f, 0.5f),  // neck
        Pair(1.2f, 0.6f)   // top crown
    )

    ringsConfig.forEachIndexed { ringIndex, (layerY, ringRadius) ->
        val baseIndex = points.size
        for (i in 0 until 8) {
            val angle = 2 * Math.PI * i / 8
            val cosA = cos(angle).toFloat()
            val sinA = sin(angle).toFloat()
            points.add(Triple(cosA * ringRadius, layerY, sinA * ringRadius))
            edges.add(Pair(baseIndex + i, baseIndex + (i + 1) % 8))

            // Connect vertically to previous ring
            if (ringIndex > 0) {
                edges.add(Pair(baseIndex + i, baseIndex - 8 + i))
            }
        }
    }

    val projected = projectPoints(points, r, ax, ay, cx, cy)
    edges.forEach { (start, end) ->
        drawLine(
            brush = Brush.linearGradient(listOf(WbNeonPurple, WbGoldAccent)),
            start = projected[start],
            end = projected[end],
            strokeWidth = 1.8f
        )
    }
}

private fun projectPoints(
    points: List<Triple<Float, Float, Float>>,
    r: Float,
    ax: Float,
    ay: Float,
    cx: Float,
    cy: Float
): List<Offset> {
    val radX = Math.toRadians(ax.toDouble())
    val radY = Math.toRadians(ay.toDouble())

    val cosX = cos(radX).toFloat()
    val sinX = sin(radX).toFloat()
    val cosY = cos(radY).toFloat()
    val sinY = sin(radY).toFloat()

    return points.map { (x, y, z) ->
        // Rotate Y axis
        val x1 = x * cosY - z * sinY
        val z1 = x * sinY + z * cosY

        // Rotate X axis
        val y2 = y * cosX - z1 * sinX
        val z2 = y * sinX + z1 * cosX

        // Simple perspective projection
        val scale = 2.5f / (2.5f + z2 * 0.4f)
        Offset(
            x = cx + x1 * r * scale,
            y = cy - y2 * r * scale
        )
    }
}

@Composable
fun LogisticsHoloMap(
    progress: Float,
    statusText: String,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "mapPulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(WbDarkPurple.copy(alpha = 0.5f))
            .border(1.dp, WbNeonBlue.copy(alpha = 0.2f), RoundedCornerShape(24.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Draw holographic blueprint background lines
            for (i in 0 until 10) {
                drawLine(
                    color = WbNeonBlue.copy(alpha = 0.03f),
                    start = Offset(0f, h * i / 10),
                    end = Offset(w, h * i / 10),
                    strokeWidth = 1f
                )
                drawLine(
                    color = WbNeonBlue.copy(alpha = 0.03f),
                    start = Offset(w * i / 10, 0f),
                    end = Offset(w * i / 10, h),
                    strokeWidth = 1f
                )
            }

            // Draw high tech Russia warehouse network route:
            // Warehouse 1 (Kazan Orbit Hub) -> Warehouse 2 (Moscow Digital Central) -> Destination (User Orbit Pod)
            val p1 = Offset(w * 0.15f, h * 0.65f) // Kazan Node
            val p2 = Offset(w * 0.50f, h * 0.35f) // Moscow Hub
            val p3 = Offset(w * 0.85f, h * 0.55f) // User Node

            // Path curves
            val path = Path().apply {
                moveTo(p1.x, p1.y)
                quadraticTo(w * 0.3f, h * 0.3f, p2.x, p2.y)
                quadraticTo(w * 0.7f, h * 0.6f, p3.x, p3.y)
            }

            // Draw full route path
            drawPath(
                path = path,
                color = WbNeonBlue.copy(alpha = 0.15f),
                style = Stroke(width = 3.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 10f), 0f))
            )

            // Current drone flight path
            val pathMeasure = android.graphics.PathMeasure().apply {
                setPath(path.asAndroidPath(), false)
            }
            val totalLength = pathMeasure.length
            val currentLength = totalLength * progress
            val pos = floatArrayOf(0f, 0f)
            val tan = floatArrayOf(0f, 0f)
            pathMeasure.getPosTan(currentLength, pos, tan)

            val currentDronePos = Offset(pos[0], pos[1])

            // Draw traveled path
            val traveledPath = Path()
            val partialPathMeasure = android.graphics.Path()
            pathMeasure.getSegment(0f, currentLength, partialPathMeasure, true)
            drawPath(
                path = partialPathMeasure.asComposePath(),
                color = WbNeonPurple,
                style = Stroke(width = 4.dp.toPx())
            )

            // Draw Hubs
            // Kazan Orbit Hub
            drawCircle(color = WbNeonBlue.copy(alpha = 0.4f), radius = 10f, center = p1)
            drawCircle(color = WbNeonBlue.copy(alpha = 0.1f * pulse), radius = 24f * pulse, center = p1)
            
            // Moscow Hub
            drawCircle(color = WbNeonBlue.copy(alpha = 0.4f), radius = 12f, center = p2)
            drawCircle(color = WbNeonBlue.copy(alpha = 0.1f * pulse), radius = 30f * pulse, center = p2)

            // User Node (Destination)
            drawCircle(color = WbHoloMagenta.copy(alpha = 0.6f), radius = 10f, center = p3)
            drawCircle(color = WbHoloMagenta.copy(alpha = 0.15f * pulse), radius = 26f * pulse, center = p3)

            // Drone Indicator
            drawCircle(
                brush = Brush.radialGradient(listOf(WbNeonBlue, Color.Transparent)),
                radius = 20f,
                center = currentDronePos
            )
            drawCircle(
                color = Color.White,
                radius = 6f,
                center = currentDronePos
            )

            // Tech labels
            // Hub 1
            drawContextText("КАЗАНЬ-ХАБ", p1.x - 40f, p1.y + 25f, WbNeonBlue)
            // Hub 2
            drawContextText("МСК-ЦЕНТР", p2.x - 35f, p2.y - 25f, WbNeonBlue)
            // Destination
            drawContextText("ТВОЯ ОРБИТА", p3.x - 40f, p3.y + 25f, WbHoloMagenta)
        }

        // Animated Info Overlay
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp)
                .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(if (progress < 1f) WbGreenEco else WbNeonBlue, RoundedCornerShape(4.dp))
                    .drawBehind {
                        drawCircle(
                            if (progress < 1f) WbGreenEco else WbNeonBlue,
                            radius = 8f * pulse
                        )
                    }
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "ЛОГИСТИЧЕСКИЙ ДРОН: ${(progress * 100).toInt()}%",
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
        }
    }
}

// Draw basic text on canvas
private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawContextText(
    text: String, x: Float, y: Float, color: Color
) {
    // Draw basic dots or mini indicator to stand for labels for simplicity & zero crash risk
    drawCircle(color = color.copy(alpha = 0.7f), radius = 3f, center = Offset(x + 20f, y - 10f))
}
