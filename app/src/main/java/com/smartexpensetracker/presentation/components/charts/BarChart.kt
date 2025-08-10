package com.smartexpensetracker.presentation.components.charts

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smartexpensetracker.presentation.states.DailyTotal
import java.time.format.DateTimeFormatter

/**
 * Custom bar chart component for displaying daily expense totals
 */
@Composable
fun BarChart(
    data: List<DailyTotal>,
    modifier: Modifier = Modifier,
    barColor: Color = MaterialTheme.colorScheme.primary,
    backgroundColor: Color = MaterialTheme.colorScheme.surfaceVariant
) {
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current
    
    // Animation for bars
    var animationPlayed by remember { mutableStateOf(false) }
    val animationProgress by animateFloatAsState(
        targetValue = if (animationPlayed) 1f else 0f,
        animationSpec = tween(durationMillis = 1000),
        label = "BarChart Animation"
    )
    
    LaunchedEffect(data) {
        animationPlayed = true
    }
    
    if (data.isEmpty()) {
        EmptyChartState(modifier = modifier)
        return
    }
    
    val maxAmount = data.maxOfOrNull { it.amount } ?: 0.0
    
    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Daily Spending Trend",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            ) {
                drawBarChart(
                    data = data,
                    maxAmount = maxAmount,
                    barColor = barColor,
                    backgroundColor = backgroundColor,
                    animationProgress = animationProgress,
                    textMeasurer = textMeasurer,
                    density = density
                )
            }
        }
    }
}

private fun DrawScope.drawBarChart(
    data: List<DailyTotal>,
    maxAmount: Double,
    barColor: Color,
    backgroundColor: Color,
    animationProgress: Float,
    textMeasurer: androidx.compose.ui.text.TextMeasurer,
    density: androidx.compose.ui.unit.Density
) {
    val canvasWidth = size.width
    val canvasHeight = size.height
    val barWidth = canvasWidth / data.size * 0.7f
    val spacing = canvasWidth / data.size * 0.3f
    
    // Chart area (leaving space for labels)
    val chartHeight = canvasHeight * 0.8f
    val labelHeight = canvasHeight * 0.2f
    
    data.forEachIndexed { index, dailyTotal ->
        val barHeight = if (maxAmount > 0) {
            (dailyTotal.amount / maxAmount * chartHeight * animationProgress).toFloat()
        } else 0f
        
        val x = index * (barWidth + spacing) + spacing / 2
        val y = chartHeight - barHeight
        
        // Draw bar background
        drawRoundRect(
            color = backgroundColor,
            topLeft = Offset(x, 0f),
            size = Size(barWidth, chartHeight),
            cornerRadius = CornerRadius(8.dp.toPx())
        )
        
        // Draw animated bar
        if (barHeight > 0) {
            drawRoundRect(
                color = barColor,
                topLeft = Offset(x, y),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(8.dp.toPx())
            )
        }
        
        // Draw amount label on top of bar
        if (dailyTotal.amount > 0 && animationProgress > 0.5f) {
            val amountText = "₹${String.format("%.0f", dailyTotal.amount)}"
            val textLayoutResult = textMeasurer.measure(
                text = amountText,
                style = TextStyle(
                    fontSize = 10.sp,
                    color = barColor
                )
            )
            
            drawText(
                textLayoutResult = textLayoutResult,
                topLeft = Offset(
                    x = x + barWidth / 2 - textLayoutResult.size.width / 2,
                    y = y - textLayoutResult.size.height - 4.dp.toPx()
                )
            )
        }
        
        // Draw date label at bottom
        val dateText = dailyTotal.date.format(DateTimeFormatter.ofPattern("MM/dd"))
        val dateLayoutResult = textMeasurer.measure(
            text = dateText,
            style = TextStyle(
                fontSize = 10.sp,
                color = Color.Gray
            )
        )
        
        drawText(
            textLayoutResult = dateLayoutResult,
            topLeft = Offset(
                x = x + barWidth / 2 - dateLayoutResult.size.width / 2,
                y = chartHeight + 8.dp.toPx()
            )
        )
    }
}

@Composable
private fun EmptyChartState(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "📊",
                    style = MaterialTheme.typography.displayMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "No data available",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
