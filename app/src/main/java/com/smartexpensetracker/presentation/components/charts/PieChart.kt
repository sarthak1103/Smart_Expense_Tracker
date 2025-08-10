package com.smartexpensetracker.presentation.components.charts

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.smartexpensetracker.presentation.states.CategoryTotal
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Custom pie chart component for displaying category-wise expense breakdown
 */
@Composable
fun PieChart(
    data: List<CategoryTotal>,
    modifier: Modifier = Modifier
) {
    // Animation for pie chart
    var animationPlayed by remember { mutableStateOf(false) }
    val animationProgress by animateFloatAsState(
        targetValue = if (animationPlayed) 1f else 0f,
        animationSpec = tween(durationMillis = 1200),
        label = "PieChart Animation"
    )
    
    LaunchedEffect(data) {
        animationPlayed = true
    }
    
    if (data.isEmpty()) {
        EmptyPieChartState(modifier = modifier)
        return
    }
    
    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Category Breakdown",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Pie Chart
                Box(
                    modifier = Modifier
                        .size(150.dp)
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(
                        modifier = Modifier.size(120.dp)
                    ) {
                        drawPieChart(
                            data = data,
                            animationProgress = animationProgress
                        )
                    }
                }
                
                // Legend
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    data.forEach { categoryTotal ->
                        CategoryLegendItem(
                            categoryTotal = categoryTotal,
                            color = getCategoryColor(categoryTotal.category.name)
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawPieChart(
    data: List<CategoryTotal>,
    animationProgress: Float
) {
    val total = data.sumOf { it.amount.toDouble() }
    if (total <= 0) return
    
    val center = Offset(size.width / 2, size.height / 2)
    val radius = min(size.width, size.height) / 2.5f
    
    var startAngle = -90f // Start from top
    
    data.forEachIndexed { index, categoryTotal ->
        val sweepAngle = (categoryTotal.amount / total * 360f * animationProgress).toFloat()
        val color = getCategoryColor(categoryTotal.category.name)
        
        // Draw pie slice
        drawArc(
            color = color,
            startAngle = startAngle,
            sweepAngle = sweepAngle,
            useCenter = true,
            topLeft = Offset(center.x - radius, center.y - radius),
            size = Size(radius * 2, radius * 2)
        )
        
        // Draw border
        drawArc(
            color = Color.White,
            startAngle = startAngle,
            sweepAngle = sweepAngle,
            useCenter = true,
            topLeft = Offset(center.x - radius, center.y - radius),
            size = Size(radius * 2, radius * 2),
            style = Stroke(width = 2.dp.toPx())
        )
        
        startAngle += sweepAngle
    }
    
    // Draw center circle for donut effect
    drawCircle(
        color = Color.White,
        radius = radius * 0.4f,
        center = center
    )
}

@Composable
private fun CategoryLegendItem(
    categoryTotal: CategoryTotal,
    color: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Color indicator
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(color)
        )
        
        // Category info
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "${categoryTotal.category.emoji} ${categoryTotal.category.displayName}",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "${categoryTotal.getFormattedAmount()} (${categoryTotal.getFormattedPercentage()})",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun EmptyPieChartState(modifier: Modifier = Modifier) {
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
                    text = "🥧",
                    style = MaterialTheme.typography.displayMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "No category data",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * Returns a color for the given category name
 */
private fun getCategoryColor(categoryName: String): Color {
    return when (categoryName) {
        "STAFF" -> Color(0xFF2196F3) // Blue
        "TRAVEL" -> Color(0xFF4CAF50) // Green
        "FOOD" -> Color(0xFFFF9800) // Orange
        "UTILITY" -> Color(0xFF9C27B0) // Purple
        else -> Color(0xFF607D8B) // Blue Grey
    }
}
