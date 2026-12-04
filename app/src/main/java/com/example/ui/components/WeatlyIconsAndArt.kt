package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.repository.WeatherVisualKind
import com.example.model.GarmentVisualType
import com.example.ui.theme.WeatlyOutlineArt
import com.example.ui.theme.WeatlyTextPrimary
import com.example.ui.theme.WeatlyTextSecondary
import com.example.ui.theme.WeatlyTextTertiary
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun LocationHeader(
    cityName: String,
    subtitle: String? = null,
    isGpsLocation: Boolean = false,
    onLocationClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .clip(MaterialTheme.shapes.medium)
                .clickable(onClick = onLocationClick)
                .minimumInteractiveComponentSize()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .testTag("location_header_button"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Filled.NearMe,
                contentDescription = stringResource(R.string.cd_current_location),
                tint = if (isGpsLocation) WeatlyTextPrimary else WeatlyTextSecondary,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = cityName.uppercase(),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.6.sp
                ),
                color = WeatlyTextPrimary
            )
        }
        if (!subtitle.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = WeatlyTextSecondary
            )
        }
    }
}

@Composable
fun BottomMenuTrigger(
    onMenuClick: () -> Unit,
    pageCount: Int = 0,
    currentPage: Int = 0,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(bottom = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (pageCount > 1) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 2.dp)
            ) {
                repeat(pageCount) { idx ->
                    val active = idx == currentPage
                    Box(
                        modifier = Modifier
                            .size(if (active) 5.dp else 4.dp)
                            .clip(CircleShape)
                            .background(if (active) WeatlyTextPrimary else WeatlyTextTertiary)
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(CircleShape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onMenuClick
                )
                .padding(horizontal = 24.dp, vertical = 10.dp)
                .testTag("bottom_menu_trigger"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.MoreHoriz,
                contentDescription = stringResource(R.string.cd_navigation_menu),
                tint = WeatlyTextPrimary,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}

@Composable
fun WeatherHeroIllustration(
    visualKind: WeatherVisualKind,
    modifier: Modifier = Modifier,
    strokeColor: Color = WeatlyOutlineArt
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(
            width = (w * 0.022f).coerceIn(4f, 9f),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )

        when (visualKind) {
            WeatherVisualKind.CLEAR_DAY -> {
                drawMinimalSun(
                    center = Offset(w * 0.5f, h * 0.5f),
                    radius = w * 0.22f,
                    color = strokeColor,
                    stroke = stroke
                )
            }
            WeatherVisualKind.CLEAR_NIGHT -> {
                drawMinimalMoon(
                    center = Offset(w * 0.5f, h * 0.5f),
                    radius = w * 0.26f,
                    color = strokeColor,
                    stroke = stroke
                )
            }
            WeatherVisualKind.PARTLY_CLOUDY -> {
                drawMinimalSun(
                    center = Offset(w * 0.34f, h * 0.34f),
                    radius = w * 0.14f,
                    color = strokeColor,
                    stroke = stroke
                )
                drawMinimalCloud(w, h, Offset(w * 0.06f, h * 0.10f), 0.85f, strokeColor, stroke)
            }
            WeatherVisualKind.CLOUDY -> {
                drawMinimalCloud(w, h, Offset.Zero, 1.0f, strokeColor, stroke)
            }
            WeatherVisualKind.FOG -> {
                drawMinimalCloud(w, h, Offset(0f, -h * 0.08f), 0.85f, strokeColor, stroke)
                val lineY1 = h * 0.74f
                val lineY2 = h * 0.85f
                drawLine(strokeColor, Offset(w * 0.20f, lineY1), Offset(w * 0.80f, lineY1), stroke.width, StrokeCap.Round)
                drawLine(strokeColor, Offset(w * 0.28f, lineY2), Offset(w * 0.72f, lineY2), stroke.width, StrokeCap.Round)
            }
            WeatherVisualKind.DRIZZLE, WeatherVisualKind.RAIN -> {
                drawMinimalCloud(w, h, Offset(0f, -h * 0.10f), 0.88f, strokeColor, stroke)
                val drops = if (visualKind == WeatherVisualKind.RAIN) listOf(0.32f, 0.50f, 0.68f) else listOf(0.38f, 0.58f)
                drops.forEach { xFrac ->
                    val start = Offset(w * xFrac, h * 0.70f)
                    val end = Offset(w * xFrac - w * 0.05f, h * 0.86f)
                    drawLine(strokeColor, start, end, stroke.width, StrokeCap.Round)
                }
            }
            WeatherVisualKind.SNOW -> {
                drawMinimalCloud(w, h, Offset(0f, -h * 0.10f), 0.88f, strokeColor, stroke)
                val flakes = listOf(0.34f, 0.52f, 0.70f)
                flakes.forEachIndexed { idx, xFrac ->
                    val cy = if (idx % 2 == 0) h * 0.76f else h * 0.84f
                    drawCircle(strokeColor, radius = stroke.width * 0.65f, center = Offset(w * xFrac, cy))
                }
            }
            WeatherVisualKind.THUNDERSTORM -> {
                drawMinimalCloud(w, h, Offset(0f, -h * 0.10f), 0.88f, strokeColor, stroke)
                val bolt = Path().apply {
                    moveTo(w * 0.54f, h * 0.66f)
                    lineTo(w * 0.44f, h * 0.78f)
                    lineTo(w * 0.54f, h * 0.78f)
                    lineTo(w * 0.45f, h * 0.92f)
                }
                drawPath(bolt, strokeColor, style = stroke)
            }
        }
    }
}

private fun DrawScope.drawMinimalCloud(
    w: Float,
    h: Float,
    offset: Offset,
    scale: Float,
    color: Color,
    stroke: Stroke
) {
    val cx = w * 0.5f + offset.x
    val cy = h * 0.52f + offset.y
    val cw = w * 0.82f * scale
    val ch = h * 0.56f * scale
    val left = cx - cw / 2f
    val top = cy - ch / 2f

    // Sculpted continuous outline cloud inspired by the reference screenshot
    val path = Path().apply {
        moveTo(left + cw * 0.24f, top + ch * 0.88f)
        cubicTo(
            left + cw * 0.03f, top + ch * 0.88f,
            left + cw * 0.02f, top + ch * 0.42f,
            left + cw * 0.24f, top + ch * 0.40f
        )
        cubicTo(
            left + cw * 0.22f, top + ch * 0.10f,
            left + cw * 0.64f, top + ch * 0.04f,
            left + cw * 0.74f, top + ch * 0.28f
        )
        cubicTo(
            left + cw * 0.98f, top + ch * 0.28f,
            left + cw * 1.00f, top + ch * 0.88f,
            left + cw * 0.74f, top + ch * 0.88f
        )
        close()
    }
    drawPath(path, color, style = stroke)

    // Subtle internal curl on bottom-right lobe matching the bespoke reference outline
    val innerCurl = Path().apply {
        moveTo(left + cw * 0.54f, top + ch * 0.86f)
        cubicTo(
            left + cw * 0.52f, top + ch * 0.50f,
            left + cw * 0.82f, top + ch * 0.48f,
            left + cw * 0.86f, top + ch * 0.70f
        )
    }
    drawPath(innerCurl, color, style = stroke)
}

private fun DrawScope.drawMinimalSun(
    center: Offset,
    radius: Float,
    color: Color,
    stroke: Stroke
) {
    drawCircle(color, radius = radius, center = center, style = stroke)
    for (i in 0 until 8) {
        val angle = (i * 45.0) * PI / 180.0
        val inner = Offset(
            center.x + (radius * 1.38f * cos(angle)).toFloat(),
            center.y + (radius * 1.38f * sin(angle)).toFloat()
        )
        val outer = Offset(
            center.x + (radius * 1.72f * cos(angle)).toFloat(),
            center.y + (radius * 1.72f * sin(angle)).toFloat()
        )
        drawLine(color, inner, outer, stroke.width, StrokeCap.Round)
    }
}

private fun DrawScope.drawMinimalMoon(
    center: Offset,
    radius: Float,
    color: Color,
    stroke: Stroke
) {
    val path = Path().apply {
        addArc(
            oval = androidx.compose.ui.geometry.Rect(
                center.x - radius,
                center.y - radius,
                center.x + radius,
                center.y + radius
            ),
            startAngleDegrees = -45f,
            sweepAngleDegrees = 235f
        )
        cubicTo(
            center.x - radius * 0.1f, center.y + radius * 0.35f,
            center.x + radius * 0.2f, center.y - radius * 0.15f,
            center.x + radius * 0.707f, center.y - radius * 0.707f
        )
    }
    drawPath(path, color, style = stroke)
}

@Composable
fun OutfitGarmentIllustration(
    type: GarmentVisualType,
    modifier: Modifier = Modifier,
    color: Color = WeatlyTextPrimary
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(
            width = (w * 0.022f).coerceIn(4f, 6.5f),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )

        when (type) {
            GarmentVisualType.TURTLENECK_SWEATER,
            GarmentVisualType.LONG_SLEEVE_SHIRT -> {
                // Collar
                val collar = Path().apply {
                    if (type == GarmentVisualType.TURTLENECK_SWEATER) {
                        addRoundRect(
                            androidx.compose.ui.geometry.RoundRect(
                                left = w * 0.39f, top = h * 0.06f,
                                right = w * 0.61f, bottom = h * 0.19f,
                                cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
                            )
                        )
                    } else {
                        moveTo(w * 0.37f, h * 0.15f)
                        quadraticTo(w * 0.50f, h * 0.24f, w * 0.63f, h * 0.15f)
                    }
                }
                drawPath(collar, color, style = stroke)
                if (type == GarmentVisualType.TURTLENECK_SWEATER) {
                    drawLine(color, Offset(w * 0.44f, h * 0.09f), Offset(w * 0.44f, h * 0.16f), stroke.width * 0.75f, StrokeCap.Round)
                    drawLine(color, Offset(w * 0.50f, h * 0.09f), Offset(w * 0.50f, h * 0.16f), stroke.width * 0.75f, StrokeCap.Round)
                    drawLine(color, Offset(w * 0.56f, h * 0.09f), Offset(w * 0.56f, h * 0.16f), stroke.width * 0.75f, StrokeCap.Round)
                }

                // Sweater body & sleeves
                val body = Path().apply {
                    moveTo(w * 0.39f, h * 0.17f)
                    lineTo(w * 0.20f, h * 0.24f)
                    quadraticTo(w * 0.15f, h * 0.26f, w * 0.14f, h * 0.33f)
                    lineTo(w * 0.09f, h * 0.78f)
                    lineTo(w * 0.21f, h * 0.79f)
                    lineTo(w * 0.26f, h * 0.40f)
                    lineTo(w * 0.26f, h * 0.87f)
                    quadraticTo(w * 0.50f, h * 0.90f, w * 0.74f, h * 0.87f)
                    lineTo(w * 0.74f, h * 0.40f)
                    lineTo(w * 0.79f, h * 0.79f)
                    lineTo(w * 0.91f, h * 0.78f)
                    lineTo(w * 0.86f, h * 0.33f)
                    quadraticTo(w * 0.85f, h * 0.26f, w * 0.80f, h * 0.24f)
                    lineTo(w * 0.61f, h * 0.17f)
                }
                drawPath(body, color, style = stroke)

                // Ribbed hem & cuffs
                drawLine(color, Offset(w * 0.26f, h * 0.80f), Offset(w * 0.74f, h * 0.80f), stroke.width * 0.8f, StrokeCap.Round)
                drawLine(color, Offset(w * 0.10f, h * 0.72f), Offset(w * 0.21f, h * 0.73f), stroke.width * 0.8f, StrokeCap.Round)
                drawLine(color, Offset(w * 0.79f, h * 0.73f), Offset(w * 0.90f, h * 0.72f), stroke.width * 0.8f, StrokeCap.Round)
            }
            GarmentVisualType.HEAVY_PARKA,
            GarmentVisualType.RAIN_SHELL,
            GarmentVisualType.LIGHT_JACKET -> {
                // Hood / Collar
                val hood = Path().apply {
                    moveTo(w * 0.36f, h * 0.18f)
                    cubicTo(w * 0.36f, h * 0.06f, w * 0.64f, h * 0.06f, w * 0.64f, h * 0.18f)
                }
                drawPath(hood, color, style = stroke)
                val jacket = Path().apply {
                    moveTo(w * 0.36f, h * 0.18f)
                    lineTo(w * 0.18f, h * 0.25f)
                    lineTo(w * 0.09f, h * 0.77f)
                    lineTo(w * 0.21f, h * 0.79f)
                    lineTo(w * 0.26f, h * 0.41f)
                    lineTo(w * 0.26f, h * 0.88f)
                    lineTo(w * 0.74f, h * 0.88f)
                    lineTo(w * 0.74f, h * 0.41f)
                    lineTo(w * 0.79f, h * 0.79f)
                    lineTo(w * 0.91f, h * 0.77f)
                    lineTo(w * 0.82f, h * 0.25f)
                    lineTo(w * 0.64f, h * 0.18f)
                    close()
                }
                drawPath(jacket, color, style = stroke)
                // Center zipper line
                drawLine(color, Offset(w * 0.50f, h * 0.19f), Offset(w * 0.50f, h * 0.88f), stroke.width * 0.8f, StrokeCap.Round)
                if (type == GarmentVisualType.HEAVY_PARKA) {
                    drawLine(color, Offset(w * 0.28f, h * 0.46f), Offset(w * 0.72f, h * 0.46f), stroke.width * 0.65f, StrokeCap.Round)
                    drawLine(color, Offset(w * 0.28f, h * 0.66f), Offset(w * 0.72f, h * 0.66f), stroke.width * 0.65f, StrokeCap.Round)
                }
            }
            GarmentVisualType.LIGHT_TEE -> {
                val tee = Path().apply {
                    moveTo(w * 0.37f, h * 0.16f)
                    quadraticTo(w * 0.50f, h * 0.25f, w * 0.63f, h * 0.16f)
                    lineTo(w * 0.86f, h * 0.26f)
                    lineTo(w * 0.92f, h * 0.45f)
                    lineTo(w * 0.77f, h * 0.50f)
                    lineTo(w * 0.74f, h * 0.39f)
                    lineTo(w * 0.74f, h * 0.87f)
                    lineTo(w * 0.26f, h * 0.87f)
                    lineTo(w * 0.26f, h * 0.39f)
                    lineTo(w * 0.23f, h * 0.50f)
                    lineTo(w * 0.08f, h * 0.45f)
                    lineTo(w * 0.14f, h * 0.26f)
                    close()
                }
                drawPath(tee, color, style = stroke)
            }
        }
    }
}

@Composable
fun FabricGlyphIcon(
    badgeId: String,
    modifier: Modifier = Modifier,
    color: Color = WeatlyTextPrimary
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = 3.2f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        when (badgeId) {
            "wool" -> {
                // Scalloped wool seal
                drawCircle(color, radius = w * 0.38f, center = Offset(w * 0.5f, h * 0.5f), style = stroke)
                drawCircle(color, radius = w * 0.18f, center = Offset(w * 0.5f, h * 0.46f), style = stroke)
                drawLine(color, Offset(w * 0.36f, h * 0.68f), Offset(w * 0.64f, h * 0.68f), stroke.width, StrokeCap.Round)
            }
            "knit", "shell" -> {
                drawRoundRect(
                    color = color,
                    topLeft = Offset(w * 0.16f, h * 0.22f),
                    size = Size(w * 0.36f, h * 0.56f),
                    cornerRadius = CornerRadius(4f, 4f),
                    style = stroke
                )
                drawCircle(color, radius = w * 0.18f, center = Offset(w * 0.70f, h * 0.56f), style = stroke)
            }
            else -> {
                // Yarn ball / thermal weave
                drawCircle(color, radius = w * 0.36f, center = Offset(w * 0.5f, h * 0.5f), style = stroke)
                drawLine(color, Offset(w * 0.22f, h * 0.40f), Offset(w * 0.74f, h * 0.68f), stroke.width, StrokeCap.Round)
                drawLine(color, Offset(w * 0.28f, h * 0.26f), Offset(w * 0.78f, h * 0.52f), stroke.width, StrokeCap.Round)
                drawLine(color, Offset(w * 0.50f, h * 0.86f), Offset(w * 0.86f, h * 0.86f), stroke.width, StrokeCap.Round)
            }
        }
    }
}
